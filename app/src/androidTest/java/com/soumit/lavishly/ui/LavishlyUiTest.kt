package com.soumit.lavishly.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soumit.lavishly.data.auth.AuthStep
import com.soumit.lavishly.ui.lock.PasscodeLockScreen
import com.soumit.lavishly.ui.lock.PasscodeMode
import com.soumit.lavishly.ui.login.LoginScreen
import com.soumit.lavishly.ui.login.LoginUiState
import com.soumit.lavishly.ui.theme.LavishlyTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LavishlyUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun passcodeLockScreen_unlocksOnlyOnVerifiedPin() {
        var unlocked = false
        composeRule.setContent {
            LavishlyTheme {
                PasscodeLockScreen(
                    mode = PasscodeMode.UNLOCK,
                    biometricEnabled = false,
                    onUnlocked = { unlocked = true },
                    onVerifyPin = { pin -> pin == "1234" }
                )
            }
        }

        composeRule.onNodeWithText("Lavishly Locked").assertIsDisplayed()

        // Enter wrong PIN 9999
        repeat(4) { composeRule.onNodeWithText("9").performClick() }
        composeRule.waitForIdle()
        assertTrue(!unlocked)

        // Enter valid PIN 1234
        composeRule.onNodeWithText("1").performClick()
        composeRule.onNodeWithText("2").performClick()
        composeRule.onNodeWithText("3").performClick()
        composeRule.onNodeWithText("4").performClick()
        composeRule.waitForIdle()

        assertTrue(unlocked)
    }

    @Test
    fun passcodeLockScreen_createModeRequiresConfirmationMatch() {
        var createdPin: String? = null
        composeRule.setContent {
            LavishlyTheme {
                PasscodeLockScreen(
                    mode = PasscodeMode.CREATE,
                    onPinCreated = { createdPin = it }
                )
            }
        }

        composeRule.onNodeWithText("Set a Passcode").assertIsDisplayed()
        listOf("2", "4", "6", "8").forEach {
            composeRule.onNodeWithText(it).performClick()
        }

        composeRule.waitUntil(timeoutMillis = 2_000) {
            runCatching {
                composeRule.onNodeWithText("Confirm Passcode").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        listOf("2", "4", "6", "8").forEach {
            composeRule.onNodeWithText(it).performClick()
        }

        composeRule.waitUntil(timeoutMillis = 2_000) { createdPin != null }
        assertEquals("2468", createdPin)
    }

    @Test
    fun loginScreen_rendersEmailVerificationStep() {
        composeRule.setContent {
            LavishlyTheme {
                LoginScreen(
                    uiState = LoginUiState(
                        authStep = AuthStep.WaitEmailAddress(phoneNumber = "+1 5550100")
                    ),
                    onPhoneNumberChange = {},
                    onOpenCountryPicker = {},
                    onDismissCountryPicker = {},
                    onCountrySearchQueryChange = {},
                    onCountrySelected = {},
                    onSubmitPhone = {},
                    onSwitchToQr = {},
                    onRefreshQr = {},
                    onSwitchToPhone = {},
                    onOtpCodeChange = {},
                    onSubmitOtp = {},
                    onResendOtp = {},
                    onPasswordChange = {},
                    onTogglePasswordVisibility = {},
                    onSubmitPassword = {},
                    onFirstNameChange = {},
                    onLastNameChange = {},
                    onAvatarColorSelect = {},
                    onCompleteRegistration = {},
                    onSignOut = {},
                    onProceedToChats = {}
                )
            }
        }

        composeRule.onNodeWithText("Add login email").assertIsDisplayed()
        composeRule.onNodeWithText("Send Email Code").assertIsDisplayed()
    }
}
