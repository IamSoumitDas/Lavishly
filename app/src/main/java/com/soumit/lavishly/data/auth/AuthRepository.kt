package com.soumit.lavishly.data.auth

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

interface AuthRepository {
    val authStep: StateFlow<AuthStep>

    suspend fun requestPhoneCode(fullPhoneNumber: String): Result<Unit>
    suspend fun requestQrCode(): Result<Unit>
    suspend fun refreshQrCode(): Result<Unit>
    suspend fun confirmQrSignIn(): Result<Unit>
    suspend fun switchToPhoneLogin(): Result<Unit>
    suspend fun submitOtpCode(code: String): Result<Unit>
    suspend fun resendOtpCode(): Result<Unit>
    suspend fun submitPassword(password: String): Result<Unit>
    suspend fun completeRegistration(
        firstName: String,
        lastName: String,
        avatarColorHex: Long
    ): Result<Unit>

    suspend fun signOut(): Result<Unit>
}

/**
 * Simulated TDLib-style AuthRepository so every step of the login flow
 * can be exercised immediately. Replace this implementation with TDLib
 * AuthorizationState bindings when wiring the native Telegram client.
 */
class SimulatedTelegramAuthRepository : AuthRepository {

    private val _authStep = MutableStateFlow<AuthStep>(AuthStep.PhoneInput)
    override val authStep: StateFlow<AuthStep> = _authStep.asStateFlow()

    private var activePhoneNumber: String = ""

    override suspend fun requestPhoneCode(fullPhoneNumber: String): Result<Unit> {
        delay(450)
        val digits = fullPhoneNumber.filter { it.isDigit() }
        if (digits.length < 6) {
            return Result.failure(IllegalArgumentException("Please enter a valid phone number."))
        }
        activePhoneNumber = fullPhoneNumber
        _authStep.value = AuthStep.WaitCode(
            phoneNumber = fullPhoneNumber,
            codeLength = 5,
            deliveryType = CodeDeliveryType.TELEGRAM_APP,
            resendTimeoutSeconds = 60
        )
        return Result.success(Unit)
    }

    override suspend fun requestQrCode(): Result<Unit> {
        delay(250)
        _authStep.value = AuthStep.QrCodeWaiting(
            qrTokenUrl = generateQrToken(),
            expiresInSeconds = 30
        )
        return Result.success(Unit)
    }

    override suspend fun refreshQrCode(): Result<Unit> {
        delay(200)
        _authStep.value = AuthStep.QrCodeWaiting(
            qrTokenUrl = generateQrToken(),
            expiresInSeconds = 30
        )
        return Result.success(Unit)
    }

    override suspend fun confirmQrSignIn(): Result<Unit> {
        delay(350)
        _authStep.value = AuthStep.Authenticated(
            userDisplayName = "Soumit",
            phoneNumber = activePhoneNumber.ifBlank { "+1 202 555 0143" }
        )
        return Result.success(Unit)
    }

    override suspend fun switchToPhoneLogin(): Result<Unit> {
        _authStep.value = AuthStep.PhoneInput
        return Result.success(Unit)
    }

    override suspend fun submitOtpCode(code: String): Result<Unit> {
        delay(450)
        return when (code.trim()) {
            "12345" -> {
                _authStep.value = AuthStep.WaitPassword(
                    phoneNumber = activePhoneNumber,
                    passwordHint = "lavish",
                    hasRecoveryEmail = true,
                    recoveryEmailPattern = "s***t@gmail.com"
                )
                Result.success(Unit)
            }

            "00000" -> {
                _authStep.value = AuthStep.WaitRegistration(
                    phoneNumber = activePhoneNumber
                )
                Result.success(Unit)
            }

            "99999" -> {
                _authStep.value = AuthStep.Authenticated(
                    userDisplayName = "Soumit",
                    phoneNumber = activePhoneNumber
                )
                Result.success(Unit)
            }

            else -> Result.failure(
                IllegalArgumentException("Invalid code. Use 12345 (2FA), 00000 (Sign Up), or 99999 (Instant).")
            )
        }
    }

    override suspend fun resendOtpCode(): Result<Unit> {
        delay(350)
        val current = _authStep.value
        if (current is AuthStep.WaitCode) {
            _authStep.value = current.copy(
                deliveryType = CodeDeliveryType.SMS,
                resendTimeoutSeconds = 60
            )
        }
        return Result.success(Unit)
    }

    override suspend fun submitPassword(password: String): Result<Unit> {
        delay(450)
        return if (password == "lavish" || password == "1234") {
            _authStep.value = AuthStep.Authenticated(
                userDisplayName = "Soumit",
                phoneNumber = activePhoneNumber
            )
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Incorrect password. Hint: lavish"))
        }
    }

    override suspend fun completeRegistration(
        firstName: String,
        lastName: String,
        avatarColorHex: Long
    ): Result<Unit> {
        delay(450)
        val trimmedFirst = firstName.trim()
        if (trimmedFirst.isEmpty()) {
            return Result.failure(IllegalArgumentException("First name is required."))
        }
        val displayName = listOf(trimmedFirst, lastName.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
        _authStep.value = AuthStep.Authenticated(
            userDisplayName = displayName,
            phoneNumber = activePhoneNumber,
            avatarColorHex = avatarColorHex
        )
        return Result.success(Unit)
    }

    override suspend fun signOut(): Result<Unit> {
        _authStep.value = AuthStep.PhoneInput
        return Result.success(Unit)
    }

    private fun generateQrToken(): String =
        "tg://login?token=${UUID.randomUUID().toString().replace("-", "").take(22)}"
}
