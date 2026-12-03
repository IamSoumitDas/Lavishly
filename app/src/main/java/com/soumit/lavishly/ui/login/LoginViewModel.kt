package com.soumit.lavishly.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soumit.lavishly.data.auth.AuthRepository
import com.soumit.lavishly.data.auth.AuthStep
import com.soumit.lavishly.data.auth.CountryCode
import com.soumit.lavishly.data.auth.CountryCodes
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

data class LoginUiState(
    val authStep: AuthStep = AuthStep.PhoneInput,
    val selectedCountry: CountryCode = CountryCodes.defaultCountry,
    val phoneNumber: String = "",
    val otpCode: String = "",
    val emailAddress: String = "",
    val emailCode: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val firstName: String = "",
    val lastName: String = "",
    val selectedAvatarColorHex: Long = AVATAR_PALETTE.first(),
    val isCountrySheetVisible: Boolean = false,
    val countrySearchQuery: String = "",
    val filteredCountries: List<CountryCode> = CountryCodes.all,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val resendSecondsRemaining: Int = 0,
    val qrSecondsRemaining: Int = 30,
    val hasTelegramCredentials: Boolean = false,
    val isApiSetupDialogOpen: Boolean = false,
    val apiIdInput: String = "",
    val apiHashInput: String = "",
    val apiSetupError: String? = null
) {
    val fullPhoneNumber: String
        get() = "${selectedCountry.dialCode} ${phoneNumber.trim()}".trim()

    val initials: String
        get() = buildString {
            firstName.trim().firstOrNull()?.uppercaseChar()?.let(::append)
            lastName.trim().firstOrNull()?.uppercaseChar()?.let(::append)
        }.ifEmpty { "L" }

    companion object {
        val AVATAR_PALETTE = listOf(
            0xFF006494L,
            0xFF006B5EL,
            0xFF6750A4L,
            0xFFB3261EL,
            0xFF984061L,
            0xFF475D92L
        )
    }
}

private data class LoginDraftState(
    val selectedCountry: CountryCode = CountryCodes.defaultCountry,
    val phoneNumber: String = "",
    val otpCode: String = "",
    val emailAddress: String = "",
    val emailCode: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val firstName: String = "",
    val lastName: String = "",
    val selectedAvatarColorHex: Long = LoginUiState.AVATAR_PALETTE.first(),
    val isCountrySheetVisible: Boolean = false,
    val countrySearchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val resendSecondsRemaining: Int = 0,
    val qrSecondsRemaining: Int = 30,
    val isApiSetupDialogOpen: Boolean = false,
    val apiIdInput: String = "",
    val apiHashInput: String = "",
    val apiSetupError: String? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val hasCredentialsFlow: StateFlow<Boolean> = MutableStateFlow(false),
    private val onSaveTelegramCredentials: ((Int, String) -> Unit)? = null
) : ViewModel() {

    private val draft = MutableStateFlow(LoginDraftState())
    private var timerJob: Job? = null

    val uiState: StateFlow<LoginUiState> = combine(
        authRepository.authStep,
        draft,
        hasCredentialsFlow
    ) { step, d, hasCredentials ->
        val query = d.countrySearchQuery.trim().lowercase()
        val filtered = if (query.isEmpty()) {
            CountryCodes.all
        } else {
            CountryCodes.all.filter { country ->
                country.name.lowercase().contains(query) ||
                    country.dialCode.contains(query) ||
                    country.isoCode.lowercase().contains(query)
            }
        }
        LoginUiState(
            authStep = step,
            selectedCountry = d.selectedCountry,
            phoneNumber = d.phoneNumber,
            otpCode = d.otpCode,
            emailAddress = d.emailAddress,
            emailCode = d.emailCode,
            password = d.password,
            isPasswordVisible = d.isPasswordVisible,
            firstName = d.firstName,
            lastName = d.lastName,
            selectedAvatarColorHex = d.selectedAvatarColorHex,
            isCountrySheetVisible = d.isCountrySheetVisible,
            countrySearchQuery = d.countrySearchQuery,
            filteredCountries = filtered,
            isLoading = d.isLoading,
            errorMessage = d.errorMessage,
            resendSecondsRemaining = d.resendSecondsRemaining,
            qrSecondsRemaining = d.qrSecondsRemaining,
            hasTelegramCredentials = hasCredentials,
            isApiSetupDialogOpen = d.isApiSetupDialogOpen,
            apiIdInput = d.apiIdInput,
            apiHashInput = d.apiHashInput,
            apiSetupError = d.apiSetupError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LoginUiState(hasTelegramCredentials = hasCredentialsFlow.value)
    )

    init {
        viewModelScope.launch {
            authRepository.authStep.collect { step ->
                when (step) {
                    is AuthStep.WaitCode -> startResendTimer(step.resendTimeoutSeconds)
                    is AuthStep.QrCodeWaiting -> startQrTimer(step.expiresInSeconds)
                    else -> timerJob?.cancel()
                }
            }
        }
    }

    fun openApiSetupDialog() {
        draft.update { it.copy(isApiSetupDialogOpen = true, apiSetupError = null) }
    }

    fun dismissApiSetupDialog() {
        draft.update { it.copy(isApiSetupDialogOpen = false, apiSetupError = null) }
    }

    fun onApiIdInputChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(12)
        draft.update { it.copy(apiIdInput = digitsOnly, apiSetupError = null) }
    }

    fun onApiHashInputChanged(value: String) {
        draft.update { it.copy(apiHashInput = value.trim().take(64), apiSetupError = null) }
    }

    fun saveApiCredentials() {
        val apiId = draft.value.apiIdInput.trim().toIntOrNull()
        val apiHash = draft.value.apiHashInput.trim()
        if (apiId == null || apiId <= 0) {
            draft.update { it.copy(apiSetupError = "Enter a valid numeric api_id from my.telegram.org.") }
            return
        }
        if (apiHash.length < 16) {
            draft.update { it.copy(apiSetupError = "Enter the 32-character api_hash from my.telegram.org.") }
            return
        }
        runCatching {
            onSaveTelegramCredentials?.invoke(apiId, apiHash)
        }.onSuccess {
            draft.update {
                it.copy(
                    isApiSetupDialogOpen = false,
                    apiSetupError = null,
                    errorMessage = null
                )
            }
        }.onFailure { err ->
            draft.update { it.copy(apiSetupError = err.message ?: "Could not save credentials.") }
        }
    }

    fun onPhoneNumberChanged(input: String) {
        val cleaned = input.filter { it.isDigit() || it == ' ' || it == '-' }
        draft.update {
            it.copy(
                phoneNumber = cleaned.take(18),
                errorMessage = null
            )
        }
    }

    fun openCountryPicker() {
        draft.update { it.copy(isCountrySheetVisible = true, countrySearchQuery = "") }
    }

    fun dismissCountryPicker() {
        draft.update { it.copy(isCountrySheetVisible = false, countrySearchQuery = "") }
    }

    fun onCountrySearchQueryChanged(query: String) {
        draft.update { it.copy(countrySearchQuery = query) }
    }

    fun onCountrySelected(country: CountryCode) {
        draft.update {
            it.copy(
                selectedCountry = country,
                isCountrySheetVisible = false,
                countrySearchQuery = "",
                errorMessage = null
            )
        }
    }

    fun submitPhoneNumber() {
        val current = draft.value
        val fullPhone = "${current.selectedCountry.dialCode} ${current.phoneNumber.trim()}".trim()
        if (current.phoneNumber.count { it.isDigit() } < 6) {
            draft.update { it.copy(errorMessage = "Enter at least 6 digits for your phone number.") }
            return
        }
        viewModelScope.launch {
            draft.update { it.copy(isLoading = true, errorMessage = null, otpCode = "") }
            val result = authRepository.requestPhoneCode(fullPhone)
            draft.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun switchToQrLogin() {
        viewModelScope.launch {
            draft.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.requestQrCode()
            draft.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun refreshQrCode() {
        viewModelScope.launch {
            draft.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.refreshQrCode()
            draft.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun switchToPhoneLogin() {
        viewModelScope.launch {
            draft.update {
                it.copy(
                    otpCode = "",
                    emailAddress = "",
                    emailCode = "",
                    password = "",
                    errorMessage = null,
                    isLoading = false
                )
            }
            authRepository.switchToPhoneLogin()
        }
    }

    fun onEmailAddressChanged(email: String) {
        draft.update { it.copy(emailAddress = email.trim().take(120), errorMessage = null) }
    }

    fun submitEmailAddress() {
        val email = draft.value.emailAddress.trim()
        if (!email.contains("@") || !email.contains(".")) {
            draft.update { it.copy(errorMessage = "Please enter a valid email address.") }
            return
        }
        viewModelScope.launch {
            draft.update { it.copy(isLoading = true, errorMessage = null, emailCode = "") }
            val result = authRepository.submitEmailAddress(email)
            draft.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun onEmailCodeChanged(newCode: String) {
        val cleaned = newCode.filter { it.isDigit() }
        val targetLength = (authRepository.authStep.value as? AuthStep.WaitEmailCode)?.codeLength ?: 6
        val clamped = cleaned.take(targetLength)
        draft.update { it.copy(emailCode = clamped, errorMessage = null) }

        if (clamped.length == targetLength && !draft.value.isLoading) {
            submitEmailCode(clamped)
        }
    }

    fun submitEmailCode(codeOverride: String? = null) {
        val code = codeOverride ?: draft.value.emailCode
        val targetLength = (authRepository.authStep.value as? AuthStep.WaitEmailCode)?.codeLength ?: 6
        if (code.length < targetLength) {
            draft.update { it.copy(errorMessage = "Please enter the $targetLength-digit email code.") }
            return
        }
        viewModelScope.launch {
            draft.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.submitEmailCode(code)
            draft.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun onOtpCodeChanged(newCode: String) {
        val digitsOnly = newCode.filter { it.isDigit() }
        val targetLength = (authRepository.authStep.value as? AuthStep.WaitCode)?.codeLength ?: 5
        val clamped = digitsOnly.take(targetLength)
        draft.update { it.copy(otpCode = clamped, errorMessage = null) }

        if (clamped.length == targetLength && !draft.value.isLoading) {
            submitOtpCode(clamped)
        }
    }

    fun submitOtpCode(codeOverride: String? = null) {
        val code = codeOverride ?: draft.value.otpCode
        val targetLength = (authRepository.authStep.value as? AuthStep.WaitCode)?.codeLength ?: 5
        if (code.length < targetLength) {
            draft.update { it.copy(errorMessage = "Please enter the $targetLength-digit code.") }
            return
        }
        viewModelScope.launch {
            draft.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.submitOtpCode(code)
            draft.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun resendOtpCode() {
        if (draft.value.resendSecondsRemaining > 0) return
        viewModelScope.launch {
            draft.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.resendOtpCode()
            draft.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun onPasswordChanged(newPassword: String) {
        draft.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        draft.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun submitPassword() {
        val password = draft.value.password
        if (password.isEmpty()) {
            draft.update { it.copy(errorMessage = "Please enter your 2-Step Verification password.") }
            return
        }
        viewModelScope.launch {
            draft.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.submitPassword(password)
            draft.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun onFirstNameChanged(name: String) {
        draft.update { it.copy(firstName = name.take(40), errorMessage = null) }
    }

    fun onLastNameChanged(name: String) {
        draft.update { it.copy(lastName = name.take(40), errorMessage = null) }
    }

    fun onAvatarColorSelected(colorHex: Long) {
        draft.update { it.copy(selectedAvatarColorHex = colorHex) }
    }

    fun completeRegistration() {
        val current = draft.value
        if (current.firstName.trim().isEmpty()) {
            draft.update { it.copy(errorMessage = "First name is required.") }
            return
        }
        viewModelScope.launch {
            draft.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.completeRegistration(
                firstName = current.firstName,
                lastName = current.lastName,
                avatarColorHex = current.selectedAvatarColorHex
            )
            draft.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            draft.value = LoginDraftState()
            authRepository.signOut()
        }
    }

    private fun startResendTimer(seconds: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = seconds
            draft.update { it.copy(resendSecondsRemaining = remaining) }
            while (remaining > 0) {
                delay(1.seconds)
                remaining -= 1
                draft.update { it.copy(resendSecondsRemaining = remaining) }
            }
        }
    }

    private fun startQrTimer(seconds: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = seconds
            draft.update { it.copy(qrSecondsRemaining = remaining) }
            while (remaining > 0) {
                delay(1.seconds)
                remaining -= 1
                draft.update { it.copy(qrSecondsRemaining = remaining) }
            }
        }
    }
}
