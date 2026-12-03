package com.soumit.lavishly.data.auth

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val authStep: StateFlow<AuthStep>

    suspend fun requestPhoneCode(fullPhoneNumber: String): Result<Unit>
    suspend fun requestQrCode(): Result<Unit>
    suspend fun refreshQrCode(): Result<Unit>
    suspend fun switchToPhoneLogin(): Result<Unit>
    suspend fun submitOtpCode(code: String): Result<Unit>
    suspend fun resendOtpCode(): Result<Unit>
    suspend fun submitEmailAddress(email: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Email verification not supported"))
    suspend fun submitEmailCode(code: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Email code verification not supported"))
    suspend fun submitPassword(password: String): Result<Unit>
    suspend fun completeRegistration(
        firstName: String,
        lastName: String,
        avatarColorHex: Long
    ): Result<Unit>

    suspend fun signOut(): Result<Unit>
}
