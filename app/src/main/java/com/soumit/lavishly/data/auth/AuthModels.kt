package com.soumit.lavishly.data.auth

enum class CodeDeliveryType {
    TELEGRAM_APP,
    SMS,
    CALL
}

sealed interface AuthStep {
    data object PhoneInput : AuthStep

    data class QrCodeWaiting(
        val qrTokenUrl: String,
        val expiresInSeconds: Int = 30
    ) : AuthStep

    data class WaitCode(
        val phoneNumber: String,
        val codeLength: Int = 5,
        val deliveryType: CodeDeliveryType = CodeDeliveryType.TELEGRAM_APP,
        val resendTimeoutSeconds: Int = 60
    ) : AuthStep

    data class WaitEmailAddress(
        val phoneNumber: String,
        val allowAppleId: Boolean = false,
        val allowGoogleId: Boolean = false
    ) : AuthStep

    data class WaitEmailCode(
        val phoneNumber: String,
        val emailPattern: String,
        val codeLength: Int = 6
    ) : AuthStep

    data class WaitPassword(
        val phoneNumber: String,
        val passwordHint: String,
        val hasRecoveryEmail: Boolean = true,
        val recoveryEmailPattern: String? = "s***t@gmail.com"
    ) : AuthStep

    data class WaitRegistration(
        val phoneNumber: String,
        val termsSummary: String = "By signing up, you agree to Telegram's Terms of Service."
    ) : AuthStep

    data class Authenticated(
        val userDisplayName: String,
        val phoneNumber: String,
        val avatarColorHex: Long = 0xFF006494,
        val username: String = "",
        val bio: String = "",
        val avatarPath: String? = null
    ) : AuthStep
}
