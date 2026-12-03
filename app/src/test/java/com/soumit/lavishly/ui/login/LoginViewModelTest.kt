package com.soumit.lavishly.ui.login

import com.soumit.lavishly.data.auth.AuthRepository
import com.soumit.lavishly.data.auth.AuthStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun submitPhoneNumber_rejectsShortInputWithError() = runTest {
        val repo = FakeAuthRepository()
        val vm = LoginViewModel(repo)
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        vm.onPhoneNumberChanged("123")
        vm.submitPhoneNumber()

        assertNotNull(vm.uiState.value.errorMessage)
        assertEquals(AuthStep.PhoneInput, vm.uiState.value.authStep)
        collectJob.cancel()
    }

    @Test
    fun phoneOtpEmailAndPasswordFlow_transitionsCorrectly() = runTest {
        val repo = FakeAuthRepository()
        val vm = LoginViewModel(repo)
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        vm.onPhoneNumberChanged("9876543210")
        vm.submitPhoneNumber()
        assertTrue(vm.uiState.value.authStep is AuthStep.WaitCode)

        // Auto-submits when 5 digits entered
        vm.onOtpCodeChanged("12345")
        assertTrue(vm.uiState.value.authStep is AuthStep.WaitEmailAddress)

        vm.onEmailAddressChanged("user@example.com")
        vm.submitEmailAddress()
        assertTrue(vm.uiState.value.authStep is AuthStep.WaitEmailCode)

        // Auto-submits when 6 digits entered
        vm.onEmailCodeChanged("654321")
        assertTrue(vm.uiState.value.authStep is AuthStep.WaitPassword)

        vm.onPasswordChanged("secret-cloud-pw")
        vm.submitPassword()
        val authed = vm.uiState.value.authStep as? AuthStep.Authenticated
        assertNotNull(authed)
        assertNull(vm.uiState.value.errorMessage)

        vm.signOut()
        assertEquals(AuthStep.PhoneInput, vm.uiState.value.authStep)
        assertEquals("", vm.uiState.value.phoneNumber)
        collectJob.cancel()
    }

    private class FakeAuthRepository : AuthRepository {
        private val _authStep = MutableStateFlow<AuthStep>(AuthStep.PhoneInput)
        override val authStep: StateFlow<AuthStep> = _authStep

        override suspend fun requestPhoneCode(fullPhoneNumber: String): Result<Unit> {
            _authStep.value = AuthStep.WaitCode(phoneNumber = fullPhoneNumber, codeLength = 5)
            return Result.success(Unit)
        }

        override suspend fun requestQrCode(): Result<Unit> {
            _authStep.value = AuthStep.QrCodeWaiting("tg://login?token=abc", 30)
            return Result.success(Unit)
        }

        override suspend fun refreshQrCode(): Result<Unit> = requestQrCode()

        override suspend fun switchToPhoneLogin(): Result<Unit> {
            _authStep.value = AuthStep.PhoneInput
            return Result.success(Unit)
        }

        override suspend fun submitOtpCode(code: String): Result<Unit> {
            _authStep.value = AuthStep.WaitEmailAddress(phoneNumber = "+1 9876543210")
            return Result.success(Unit)
        }

        override suspend fun resendOtpCode(): Result<Unit> = Result.success(Unit)

        override suspend fun submitEmailAddress(email: String): Result<Unit> {
            _authStep.value = AuthStep.WaitEmailCode(
                phoneNumber = "+1 9876543210",
                emailPattern = "u***@example.com",
                codeLength = 6
            )
            return Result.success(Unit)
        }

        override suspend fun submitEmailCode(code: String): Result<Unit> {
            _authStep.value = AuthStep.WaitPassword(
                phoneNumber = "+1 9876543210",
                passwordHint = "pet"
            )
            return Result.success(Unit)
        }

        override suspend fun submitPassword(password: String): Result<Unit> {
            _authStep.value = AuthStep.Authenticated(
                userDisplayName = "Soumit",
                phoneNumber = "+1 9876543210",
                username = "soumit",
                bio = "Android dev"
            )
            return Result.success(Unit)
        }

        override suspend fun completeRegistration(
            firstName: String,
            lastName: String,
            avatarColorHex: Long
        ): Result<Unit> = Result.success(Unit)

        override suspend fun signOut(): Result<Unit> {
            _authStep.value = AuthStep.PhoneInput
            return Result.success(Unit)
        }
    }
}
