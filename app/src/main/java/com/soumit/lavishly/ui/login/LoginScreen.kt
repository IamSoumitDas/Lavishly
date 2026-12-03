package com.soumit.lavishly.ui.login

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soumit.lavishly.data.auth.AuthStep
import com.soumit.lavishly.data.auth.CodeDeliveryType
import com.soumit.lavishly.ui.login.components.CountryPickerBottomSheet
import com.soumit.lavishly.ui.login.components.LoginHeroCard
import com.soumit.lavishly.ui.login.components.OtpVerificationStep
import com.soumit.lavishly.ui.login.components.PhoneInputStep
import com.soumit.lavishly.ui.login.components.QrCodeStep
import com.soumit.lavishly.ui.login.components.RegistrationStep
import com.soumit.lavishly.ui.login.components.TwoFactorPasswordStep
import com.soumit.lavishly.ui.theme.LavishlyTheme

@Composable
fun LoginRoute(
    viewModel: LoginViewModel = viewModel(),
    onAuthenticated: (AuthStep.Authenticated) -> Unit = {},
    onSkipToHomePreview: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.authStep) {
        val authenticated = uiState.authStep as? AuthStep.Authenticated
        if (authenticated != null) {
            onAuthenticated(authenticated)
        }
    }

    LoginScreen(
        uiState = uiState,
        onPhoneNumberChange = viewModel::onPhoneNumberChanged,
        onOpenCountryPicker = viewModel::openCountryPicker,
        onDismissCountryPicker = viewModel::dismissCountryPicker,
        onCountrySearchQueryChange = viewModel::onCountrySearchQueryChanged,
        onCountrySelected = viewModel::onCountrySelected,
        onSubmitPhone = viewModel::submitPhoneNumber,
        onSwitchToQr = viewModel::switchToQrLogin,
        onRefreshQr = viewModel::refreshQrCode,
        onSimulateQrSignIn = viewModel::simulateQrSignIn,
        onSwitchToPhone = viewModel::switchToPhoneLogin,
        onOtpCodeChange = viewModel::onOtpCodeChanged,
        onSubmitOtp = { viewModel.submitOtpCode() },
        onResendOtp = viewModel::resendOtpCode,
        onPasswordChange = viewModel::onPasswordChanged,
        onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
        onSubmitPassword = viewModel::submitPassword,
        onFirstNameChange = viewModel::onFirstNameChanged,
        onLastNameChange = viewModel::onLastNameChanged,
        onAvatarColorSelect = viewModel::onAvatarColorSelected,
        onCompleteRegistration = viewModel::completeRegistration,
        onSignOut = viewModel::signOut,
        onProceedToChats = {
            (uiState.authStep as? AuthStep.Authenticated)?.let(onAuthenticated)
        },
        onSkipToHomePreview = onSkipToHomePreview,
        onOpenApiSetup = viewModel::openApiSetupDialog,
        onDismissApiSetup = viewModel::dismissApiSetupDialog,
        onApiIdChange = viewModel::onApiIdInputChanged,
        onApiHashChange = viewModel::onApiHashInputChanged,
        onSaveApiCredentials = viewModel::saveApiCredentials
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onPhoneNumberChange: (String) -> Unit,
    onOpenCountryPicker: () -> Unit,
    onDismissCountryPicker: () -> Unit,
    onCountrySearchQueryChange: (String) -> Unit,
    onCountrySelected: (com.soumit.lavishly.data.auth.CountryCode) -> Unit,
    onSubmitPhone: () -> Unit,
    onSwitchToQr: () -> Unit,
    onRefreshQr: () -> Unit,
    onSimulateQrSignIn: () -> Unit,
    onSwitchToPhone: () -> Unit,
    onOtpCodeChange: (String) -> Unit,
    onSubmitOtp: () -> Unit,
    onResendOtp: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmitPassword: () -> Unit,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onAvatarColorSelect: (Long) -> Unit,
    onCompleteRegistration: () -> Unit,
    onSignOut: () -> Unit,
    onProceedToChats: () -> Unit,
    onSkipToHomePreview: () -> Unit = {},
    onOpenApiSetup: () -> Unit = {},
    onDismissApiSetup: () -> Unit = {},
    onApiIdChange: (String) -> Unit = {},
    onApiHashChange: (String) -> Unit = {},
    onSaveApiCredentials: () -> Unit = {}
) {
    val canGoBack = uiState.authStep !is AuthStep.PhoneInput &&
        uiState.authStep !is AuthStep.Authenticated

    BackHandler(enabled = canGoBack) {
        onSwitchToPhone()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            if (canGoBack) {
                TopAppBar(
                    title = { Text("Lavishly") },
                    navigationIcon = {
                        IconButton(onClick = onSwitchToPhone) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to phone sign-in"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (!canGoBack) {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                LoginHeroCard(authStep = uiState.authStep)

                AnimatedContent(
                    targetState = uiState.authStep,
                    transitionSpec = {
                        (slideInHorizontally { it / 5 } + fadeIn())
                            .togetherWith(slideOutHorizontally { -it / 5 } + fadeOut())
                    },
                    contentKey = { it::class },
                    label = "loginStepTransition"
                ) { step ->
                    when (step) {
                        is AuthStep.PhoneInput -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (uiState.hasTelegramCredentials) {
                                    AssistChip(
                                        onClick = {},
                                        enabled = false,
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.VerifiedUser,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text("Live Telegram TDLib Connected") }
                                    )
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Key,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Demo OTP mode active. Connect your my.telegram.org keys to receive real OTPs.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TextButton(onClick = onOpenApiSetup) {
                                                Text("Connect")
                                            }
                                        }
                                    }
                                }
                                PhoneInputStep(
                                    selectedCountry = uiState.selectedCountry,
                                    phoneNumber = uiState.phoneNumber,
                                    isLoading = uiState.isLoading,
                                    errorMessage = uiState.errorMessage,
                                    onCountryClick = onOpenCountryPicker,
                                    onPhoneNumberChange = onPhoneNumberChange,
                                    onSubmit = onSubmitPhone,
                                    onSwitchToQr = onSwitchToQr
                                )
                                TextButton(onClick = onSkipToHomePreview) {
                                    Text("Preview Chats Home (Demo)")
                                }
                            }
                        }

                        is AuthStep.QrCodeWaiting -> {
                            QrCodeStep(
                                qrTokenUrl = step.qrTokenUrl,
                                secondsRemaining = uiState.qrSecondsRemaining,
                                isLoading = uiState.isLoading,
                                errorMessage = uiState.errorMessage,
                                onRefreshQr = onRefreshQr,
                                onSimulateScan = onSimulateQrSignIn,
                                onSwitchToPhone = onSwitchToPhone
                            )
                        }

                        is AuthStep.WaitCode -> {
                            OtpVerificationStep(
                                phoneNumber = step.phoneNumber,
                                otpCode = uiState.otpCode,
                                codeLength = step.codeLength,
                                resendSecondsRemaining = uiState.resendSecondsRemaining,
                                isLoading = uiState.isLoading,
                                errorMessage = uiState.errorMessage,
                                onOtpChange = onOtpCodeChange,
                                onSubmit = onSubmitOtp,
                                onResendCode = onResendOtp,
                                onEditPhone = onSwitchToPhone
                            )
                        }

                        is AuthStep.WaitPassword -> {
                            TwoFactorPasswordStep(
                                password = uiState.password,
                                isPasswordVisible = uiState.isPasswordVisible,
                                passwordHint = step.passwordHint,
                                recoveryEmailPattern = step.recoveryEmailPattern,
                                isLoading = uiState.isLoading,
                                errorMessage = uiState.errorMessage,
                                onPasswordChange = onPasswordChange,
                                onToggleVisibility = onTogglePasswordVisibility,
                                onSubmit = onSubmitPassword,
                                onBackToPhone = onSwitchToPhone
                            )
                        }

                        is AuthStep.WaitRegistration -> {
                            RegistrationStep(
                                firstName = uiState.firstName,
                                lastName = uiState.lastName,
                                initials = uiState.initials,
                                selectedAvatarColorHex = uiState.selectedAvatarColorHex,
                                termsSummary = step.termsSummary,
                                isLoading = uiState.isLoading,
                                errorMessage = uiState.errorMessage,
                                onFirstNameChange = onFirstNameChange,
                                onLastNameChange = onLastNameChange,
                                onAvatarColorSelect = onAvatarColorSelect,
                                onCompleteRegistration = onCompleteRegistration
                            )
                        }

                        is AuthStep.Authenticated -> {
                            AuthenticatedSuccessCard(
                                step = step,
                                onProceedToChats = onProceedToChats,
                                onSignOut = onSignOut
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (uiState.isCountrySheetVisible) {
        CountryPickerBottomSheet(
            countries = uiState.filteredCountries,
            selectedCountry = uiState.selectedCountry,
            searchQuery = uiState.countrySearchQuery,
            onSearchQueryChange = onCountrySearchQueryChange,
            onCountrySelected = onCountrySelected,
            onDismiss = onDismissCountryPicker
        )
    }

    if (uiState.isApiSetupDialogOpen) {
        AlertDialog(
            onDismissRequest = onDismissApiSetup,
            title = { Text("Connect Telegram API") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Enter your api_id and api_hash from my.telegram.org. They stay stored locally on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = uiState.apiIdInput,
                        onValueChange = onApiIdChange,
                        label = { Text("API ID") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.apiHashInput,
                        onValueChange = onApiHashChange,
                        label = { Text("API Hash") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!uiState.apiSetupError.isNullOrBlank()) {
                        Text(
                            text = uiState.apiSetupError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = onSaveApiCredentials) {
                    Text("Save & Connect")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissApiSetup) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AuthenticatedSuccessCard(
    step: AuthStep.Authenticated,
    onProceedToChats: () -> Unit,
    onSignOut: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = Color(step.avatarColorHex)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Text(
                text = "Signed in as ${step.userDisplayName}",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Connected! Opening your chats...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onProceedToChats,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Continue")
            }
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Sign Out & Test Again")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginPhonePreview() {
    LavishlyTheme(dynamicColor = false) {
        PreviewLoginState(
            LoginUiState(
                authStep = AuthStep.PhoneInput,
                phoneNumber = "202 555 0143"
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginQrPreview() {
    LavishlyTheme(dynamicColor = false) {
        PreviewLoginState(
            LoginUiState(
                authStep = AuthStep.QrCodeWaiting(
                    qrTokenUrl = "tg://login?token=lavishlydemo12345",
                    expiresInSeconds = 26
                ),
                qrSecondsRemaining = 26
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginOtpPreview() {
    LavishlyTheme(dynamicColor = false) {
        PreviewLoginState(
            LoginUiState(
                authStep = AuthStep.WaitCode(
                    phoneNumber = "+1 202 555 0143",
                    codeLength = 5,
                    deliveryType = CodeDeliveryType.TELEGRAM_APP
                ),
                otpCode = "123",
                resendSecondsRemaining = 42
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun Login2faPreview() {
    LavishlyTheme(dynamicColor = false) {
        PreviewLoginState(
            LoginUiState(
                authStep = AuthStep.WaitPassword(
                    phoneNumber = "+1 202 555 0143",
                    passwordHint = "lavish"
                ),
                password = "lav"
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginRegistrationPreview() {
    LavishlyTheme(dynamicColor = false) {
        PreviewLoginState(
            LoginUiState(
                authStep = AuthStep.WaitRegistration(
                    phoneNumber = "+1 202 555 0143"
                ),
                firstName = "Soumit",
                lastName = "Das"
            )
        )
    }
}

@Composable
private fun PreviewLoginState(state: LoginUiState) {
    LoginScreen(
        uiState = state,
        onPhoneNumberChange = {},
        onOpenCountryPicker = {},
        onDismissCountryPicker = {},
        onCountrySearchQueryChange = {},
        onCountrySelected = {},
        onSubmitPhone = {},
        onSwitchToQr = {},
        onRefreshQr = {},
        onSimulateQrSignIn = {},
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
