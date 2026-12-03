package com.soumit.lavishly.data.telegram

import com.soumit.lavishly.data.auth.AuthRepository
import com.soumit.lavishly.data.auth.AuthStep
import com.soumit.lavishly.data.auth.CodeDeliveryType
import dev.g000sha256.tdl.TdlResult
import dev.g000sha256.tdl.dto.AuthenticationCodeType
import dev.g000sha256.tdl.dto.AuthenticationCodeTypeCall
import dev.g000sha256.tdl.dto.AuthenticationCodeTypeFirebaseAndroid
import dev.g000sha256.tdl.dto.AuthenticationCodeTypeFirebaseIos
import dev.g000sha256.tdl.dto.AuthenticationCodeTypeFlashCall
import dev.g000sha256.tdl.dto.AuthenticationCodeTypeFragment
import dev.g000sha256.tdl.dto.AuthenticationCodeTypeMissedCall
import dev.g000sha256.tdl.dto.AuthenticationCodeTypeSms
import dev.g000sha256.tdl.dto.AuthenticationCodeTypeTelegramMessage
import dev.g000sha256.tdl.dto.AuthorizationState
import dev.g000sha256.tdl.dto.AuthorizationStateReady
import dev.g000sha256.tdl.dto.AuthorizationStateWaitCode
import dev.g000sha256.tdl.dto.AuthorizationStateWaitEmailAddress
import dev.g000sha256.tdl.dto.AuthorizationStateWaitEmailCode
import dev.g000sha256.tdl.dto.AuthorizationStateWaitOtherDeviceConfirmation
import dev.g000sha256.tdl.dto.AuthorizationStateWaitPassword
import dev.g000sha256.tdl.dto.AuthorizationStateWaitPhoneNumber
import dev.g000sha256.tdl.dto.AuthorizationStateWaitRegistration
import dev.g000sha256.tdl.dto.EmailAddressAuthenticationCode
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TdlibAuthRepository(
    private val tdlibManager: TdlibClientManager
) : AuthRepository {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, _ -> }
    )
    private val _authStep = MutableStateFlow<AuthStep>(AuthStep.PhoneInput)
    override val authStep: StateFlow<AuthStep> = _authStep.asStateFlow()

    @Volatile
    private var lastSubmittedPhone: String = ""

    init {
        scope.launch {
            tdlibManager.authorizationState.collect { state ->
                if (state != null) {
                    mapAndPublishState(state)
                }
            }
        }
    }

    override suspend fun requestPhoneCode(fullPhoneNumber: String): Result<Unit> {
        val digits = fullPhoneNumber.filter { it.isDigit() }
        if (digits.length < 6) {
            return Result.failure(IllegalArgumentException("Please enter a valid phone number."))
        }
        val normalized = "+$digits"
        lastSubmittedPhone = fullPhoneNumber

        val client = tdlibManager.awaitClientReadyForAuth()
            ?: return Result.failure(
                IllegalStateException(
                    tdlibManager.lastInitError.value
                        ?: "Telegram API credentials are not configured yet."
                )
            )

        if (tdlibManager.authorizationState.value is AuthorizationStateWaitOtherDeviceConfirmation) {
            tdlibManager.restartClient()
            val refreshedClient = tdlibManager.awaitClientReadyForAuth() ?: client
            return refreshedClient.setAuthenticationPhoneNumber(
                phoneNumber = normalized,
                settings = null
            ).toKotlinResult("Failed to send verification code.")
        }

        return client.setAuthenticationPhoneNumber(
            phoneNumber = normalized,
            settings = null
        ).toKotlinResult("Failed to send verification code.")
    }

    override suspend fun requestQrCode(): Result<Unit> {
        val client = tdlibManager.awaitClientReadyForAuth()
            ?: return Result.failure(
                IllegalStateException("Telegram API credentials are not configured yet.")
            )
        return client.requestQrCodeAuthentication(otherUserIds = longArrayOf())
            .toKotlinResult("Failed to request QR code login.")
    }

    override suspend fun refreshQrCode(): Result<Unit> = requestQrCode()

    override suspend fun switchToPhoneLogin(): Result<Unit> {
        val current = tdlibManager.authorizationState.value
        if (current is AuthorizationStateWaitOtherDeviceConfirmation ||
            current is AuthorizationStateWaitEmailAddress ||
            current is AuthorizationStateWaitEmailCode
        ) {
            tdlibManager.restartClient()
        }
        _authStep.value = AuthStep.PhoneInput
        return Result.success(Unit)
    }

    override suspend fun submitOtpCode(code: String): Result<Unit> {
        val client = tdlibManager.currentClientOrNull()
            ?: return Result.failure(IllegalStateException("Telegram client not initialized."))
        return client.checkAuthenticationCode(code = code.trim())
            .toKotlinResult("Invalid or expired verification code.")
    }

    override suspend fun resendOtpCode(): Result<Unit> {
        val client = tdlibManager.currentClientOrNull()
            ?: return Result.failure(IllegalStateException("Telegram client not initialized."))
        return client.resendAuthenticationCode(reason = null)
            .toKotlinResult("Unable to resend code right now.")
    }

    override suspend fun submitEmailAddress(email: String): Result<Unit> {
        val trimmed = email.trim()
        if (!trimmed.contains("@") || !trimmed.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        val client = tdlibManager.currentClientOrNull()
            ?: return Result.failure(IllegalStateException("Telegram client not initialized."))
        return client.setAuthenticationEmailAddress(emailAddress = trimmed)
            .toKotlinResult("Failed to send verification email.")
    }

    override suspend fun submitEmailCode(code: String): Result<Unit> {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter the verification code sent to your email."))
        }
        val client = tdlibManager.currentClientOrNull()
            ?: return Result.failure(IllegalStateException("Telegram client not initialized."))
        return client.checkAuthenticationEmailCode(
            code = EmailAddressAuthenticationCode(code = trimmed)
        ).toKotlinResult("Invalid or expired email verification code.")
    }

    override suspend fun submitPassword(password: String): Result<Unit> {
        val client = tdlibManager.currentClientOrNull()
            ?: return Result.failure(IllegalStateException("Telegram client not initialized."))
        return client.checkAuthenticationPassword(password = password)
            .toKotlinResult("Incorrect 2-Step Verification password.")
    }

    override suspend fun completeRegistration(
        firstName: String,
        lastName: String,
        avatarColorHex: Long
    ): Result<Unit> {
        val trimmedFirst = firstName.trim()
        if (trimmedFirst.isEmpty()) {
            return Result.failure(IllegalArgumentException("First name is required."))
        }
        val client = tdlibManager.currentClientOrNull()
            ?: return Result.failure(IllegalStateException("Telegram client not initialized."))
        return client.registerUser(
            firstName = trimmedFirst,
            lastName = lastName.trim(),
            disableNotification = false
        ).toKotlinResult("Failed to complete registration.")
    }

    override suspend fun signOut(): Result<Unit> {
        val client = tdlibManager.currentClientOrNull()
        _authStep.value = AuthStep.PhoneInput
        tdlibManager.clearSessionCaches()
        if (client == null) return Result.success(Unit)
        return client.logOut().toKotlinResult("Sign out failed.")
    }

    suspend fun syncProfileToServer(
        displayName: String,
        username: String,
        bio: String
    ): Result<Unit> {
        val client = tdlibManager.currentClientOrNull()
            ?: return Result.success(Unit)
        val parts = displayName.trim().split(Regex("\\s+"), limit = 2)
        val firstName = parts.firstOrNull().orEmpty().ifBlank { displayName.trim() }
        val lastName = parts.getOrNull(1).orEmpty()

        val nameRes = client.setName(firstName = firstName, lastName = lastName)
        if (nameRes is TdlResult.Failure) {
            return Result.failure(IllegalStateException(nameRes.message.ifBlank { "Failed to update display name." }))
        }
        val bioRes = client.setBio(bio = bio.trim())
        if (bioRes is TdlResult.Failure) {
            return Result.failure(IllegalStateException(bioRes.message.ifBlank { "Failed to update bio." }))
        }
        val cleanUsername = username.trim().removePrefix("@")
        val usernameRes = client.setUsername(username = cleanUsername)
        if (usernameRes is TdlResult.Failure) {
            return Result.failure(IllegalStateException(usernameRes.message.ifBlank { "Failed to update username." }))
        }
        return Result.success(Unit)
    }

    private suspend fun mapAndPublishState(state: AuthorizationState) {
        when (state) {
            is AuthorizationStateWaitPhoneNumber -> {
                _authStep.value = AuthStep.PhoneInput
            }

            is AuthorizationStateWaitOtherDeviceConfirmation -> {
                _authStep.value = AuthStep.QrCodeWaiting(
                    qrTokenUrl = state.link,
                    expiresInSeconds = 30
                )
            }

            is AuthorizationStateWaitCode -> {
                val info = state.codeInfo
                val (length, delivery) = extractCodeDetails(info.type)
                val displayPhone = info.phoneNumber.takeIf { it.isNotBlank() }?.let {
                    if (it.startsWith("+")) it else "+$it"
                } ?: lastSubmittedPhone
                _authStep.value = AuthStep.WaitCode(
                    phoneNumber = displayPhone,
                    codeLength = length,
                    deliveryType = delivery,
                    resendTimeoutSeconds = info.timeout.coerceAtLeast(0)
                )
            }

            is AuthorizationStateWaitEmailAddress -> {
                _authStep.value = AuthStep.WaitEmailAddress(
                    phoneNumber = lastSubmittedPhone,
                    allowAppleId = state.allowAppleId,
                    allowGoogleId = state.allowGoogleId
                )
            }

            is AuthorizationStateWaitEmailCode -> {
                _authStep.value = AuthStep.WaitEmailCode(
                    phoneNumber = lastSubmittedPhone,
                    emailPattern = state.codeInfo.emailAddressPattern,
                    codeLength = state.codeInfo.length.takeIf { it in 4..8 } ?: 6
                )
            }

            is AuthorizationStateWaitPassword -> {
                _authStep.value = AuthStep.WaitPassword(
                    phoneNumber = lastSubmittedPhone,
                    passwordHint = state.passwordHint,
                    hasRecoveryEmail = state.hasRecoveryEmailAddress,
                    recoveryEmailPattern = state.recoveryEmailAddressPattern.takeIf { it.isNotBlank() }
                )
            }

            is AuthorizationStateWaitRegistration -> {
                _authStep.value = AuthStep.WaitRegistration(
                    phoneNumber = lastSubmittedPhone,
                    termsSummary = state.termsOfService.text.text.ifBlank {
                        "By signing up, you agree to Telegram's Terms of Service."
                    }
                )
            }

            is AuthorizationStateReady -> {
                val client = tdlibManager.currentClientOrNull()
                val me = (client?.getMe() as? TdlResult.Success)?.result
                if (me != null) {
                    tdlibManager.usersCache[me.id] = me
                }
                val fullInfo = me?.let {
                    (client.getUserFullInfo(it.id) as? TdlResult.Success)?.result
                }
                val fullName = me?.let {
                    listOf(it.firstName, it.lastName)
                        .filter { part -> part.isNotBlank() }
                        .joinToString(" ")
                        .ifBlank { it.usernames?.editableUsername ?: "Telegram User" }
                } ?: "Telegram User"
                val phone = me?.phoneNumber?.takeIf { it.isNotBlank() }?.let {
                    if (it.startsWith("+")) it else "+$it"
                } ?: lastSubmittedPhone
                val username = me?.usernames?.editableUsername.orEmpty()
                val bio = fullInfo?.bio?.text.orEmpty()
                val avatarPath = me?.profilePhoto?.small?.let { small ->
                    tdlibManager.requestFileDownload(small, priority = 24)
                }
                _authStep.value = AuthStep.Authenticated(
                    userDisplayName = fullName,
                    phoneNumber = phone,
                    username = username,
                    bio = bio,
                    avatarPath = avatarPath
                )
            }

            else -> Unit
        }
    }

    private fun extractCodeDetails(type: AuthenticationCodeType): Pair<Int, CodeDeliveryType> {
        return when (type) {
            is AuthenticationCodeTypeTelegramMessage -> type.length.coerceIn(4, 8) to CodeDeliveryType.TELEGRAM_APP
            is AuthenticationCodeTypeSms -> type.length.coerceIn(4, 8) to CodeDeliveryType.SMS
            is AuthenticationCodeTypeCall -> type.length.coerceIn(4, 8) to CodeDeliveryType.CALL
            is AuthenticationCodeTypeFlashCall -> 5 to CodeDeliveryType.CALL
            is AuthenticationCodeTypeMissedCall -> type.length.coerceIn(4, 8) to CodeDeliveryType.CALL
            is AuthenticationCodeTypeFragment -> type.length.coerceIn(4, 8) to CodeDeliveryType.TELEGRAM_APP
            is AuthenticationCodeTypeFirebaseAndroid -> type.length.coerceIn(4, 8) to CodeDeliveryType.SMS
            is AuthenticationCodeTypeFirebaseIos -> type.length.coerceIn(4, 8) to CodeDeliveryType.SMS
            else -> 5 to CodeDeliveryType.TELEGRAM_APP
        }
    }

    private fun <T> TdlResult<T>.toKotlinResult(fallbackMessage: String): Result<Unit> {
        return when (this) {
            is TdlResult.Success -> Result.success(Unit)
            is TdlResult.Failure -> Result.failure(
                IllegalStateException(message.ifBlank { fallbackMessage })
            )
        }
    }
}
