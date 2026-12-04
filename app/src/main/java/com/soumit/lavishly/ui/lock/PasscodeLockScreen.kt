package com.soumit.lavishly.ui.lock

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.soumit.lavishly.ui.components.ExpressiveSubtitleTopBar
import com.soumit.lavishly.ui.components.ExpressiveTooltipIconButton
import com.soumit.lavishly.ui.components.hapticClickable
import com.soumit.lavishly.ui.components.performExpressiveHaptic
import com.soumit.lavishly.ui.components.rememberHapticOnClick
import com.soumit.lavishly.ui.theme.LocalHapticEnabled
import com.soumit.lavishly.ui.theme.LocalHapticIntensity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

enum class PasscodeMode {
    UNLOCK,
    CREATE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasscodeLockScreen(
    mode: PasscodeMode,
    expectedPin: String = "",
    biometricEnabled: Boolean = true,
    onUnlocked: () -> Unit = {},
    onPinCreated: (String) -> Unit = {},
    onCancelSetup: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onVerifyPin: ((String) -> Boolean)? = null
) {
    var enteredPin by remember(mode) { mutableStateOf("") }
    var firstStepPin by remember(mode) { mutableStateOf<String?>(null) }
    var errorMessage by remember(mode) { mutableStateOf<String?>(null) }
    var hasAutoPromptedBiometric by remember(mode) { mutableStateOf(false) }
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current
    val hapticIntensity = LocalHapticIntensity.current
    val context = LocalContext.current
    val fragmentActivity = remember(context) { context.findFragmentActivity() }

    val biometricAvailable = remember(context, fragmentActivity, biometricEnabled, mode) {
        if (mode != PasscodeMode.UNLOCK || !biometricEnabled || fragmentActivity == null) {
            false
        } else {
            runCatching {
                val manager = BiometricManager.from(context)
                manager.canAuthenticate(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.BIOMETRIC_WEAK
                ) == BiometricManager.BIOMETRIC_SUCCESS
            }.getOrDefault(false)
        }
    }

    fun triggerErrorShake(message: String) {
        errorMessage = message
        if (hapticEnabled) {
            performExpressiveHaptic(view, hapticIntensity)
        }
        scope.launch {
            val offsets = listOf(-18f, 18f, -12f, 12f, -6f, 6f, 0f)
            for (target in offsets) {
                shakeOffset.animateTo(target, animationSpec = tween(45))
            }
            delay(250.milliseconds)
            enteredPin = ""
        }
    }

    fun launchBiometricPrompt() {
        val activity = fragmentActivity
        if (activity == null || !biometricAvailable) {
            triggerErrorShake("Biometrics unavailable on this device.")
            return
        }
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    errorMessage = null
                    onUnlocked()
                }

                override fun onAuthenticationFailed() {
                    errorMessage = "Biometric not recognized. Try again."
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                        errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.ERROR_CANCELED
                    ) {
                        errorMessage = errString.toString()
                    }
                }
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Lavishly")
            .setSubtitle("Use your fingerprint or face to unlock")
            .setNegativeButtonText("Use Passcode")
            .build()
        prompt.authenticate(promptInfo)
    }

    LaunchedEffect(mode, biometricAvailable) {
        if (mode == PasscodeMode.UNLOCK && biometricAvailable && !hasAutoPromptedBiometric) {
            hasAutoPromptedBiometric = true
            launchBiometricPrompt()
        }
    }

    LaunchedEffect(enteredPin) {
        if (enteredPin.length == 4) {
            when (mode) {
                PasscodeMode.UNLOCK -> {
                    val isValid = onVerifyPin?.invoke(enteredPin)
                        ?: (expectedPin.isNotEmpty() && enteredPin == expectedPin)
                    if (isValid) {
                        onUnlocked()
                    } else {
                        triggerErrorShake("Incorrect passcode. Try again.")
                    }
                }

                PasscodeMode.CREATE -> {
                    val first = firstStepPin
                    if (first == null) {
                        delay(160)
                        firstStepPin = enteredPin
                        enteredPin = ""
                        errorMessage = null
                    } else if (enteredPin == first) {
                        delay(140)
                        onPinCreated(enteredPin)
                    } else {
                        firstStepPin = null
                        triggerErrorShake("Passcodes didn't match. Start over.")
                    }
                }
            }
        }
    }

    val title = when (mode) {
        PasscodeMode.UNLOCK -> "Lavishly Locked"
        PasscodeMode.CREATE -> if (firstStepPin == null) "Set a Passcode" else "Confirm Passcode"
    }
    val subtitle = when (mode) {
        PasscodeMode.UNLOCK -> "Enter your 4-digit passcode"
        PasscodeMode.CREATE -> if (firstStepPin == null) {
            "Choose a 4-digit PIN to protect your chats"
        } else {
            "Re-enter your 4-digit PIN to confirm"
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            ExpressiveSubtitleTopBar(
                title = "Lavishly",
                subtitle = if (mode == PasscodeMode.UNLOCK) "Security lock" else "Passcode setup",
                actions = {
                    if (mode == PasscodeMode.CREATE) {
                        ExpressiveTooltipIconButton(
                            tooltipText = "Cancel passcode setup",
                            onClick = onCancelSetup
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel passcode setup")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(68.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // 4-dot PIN indicator
                    Row(
                        modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { index ->
                            val filled = index < enteredPin.length
                            val dotColor by animateColorAsState(
                                targetValue = when {
                                    errorMessage != null -> MaterialTheme.colorScheme.error
                                    filled -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                                label = "pinDotColor"
                            )
                            val dotSize by animateDpAsState(
                                targetValue = if (filled) 17.dp else 13.dp,
                                label = "pinDotSize"
                            )
                            Box(
                                modifier = Modifier
                                    .size(dotSize)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }

                    Box(modifier = Modifier.height(22.dp), contentAlignment = Alignment.Center) {
                        errorMessage?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    // Keypad
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val rows = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9")
                        )
                        rows.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                                row.forEach { digit ->
                                    KeypadDigitButton(
                                        digit = digit,
                                        onClick = {
                                            if (enteredPin.length < 4) {
                                                errorMessage = null
                                                enteredPin += digit
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            if (mode == PasscodeMode.UNLOCK && biometricEnabled) {
                                KeypadActionButton(
                                    onClick = { launchBiometricPrompt() },
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Fingerprint,
                                        contentDescription = "Unlock with Biometrics",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.size(76.dp))
                            }

                            KeypadDigitButton(
                                digit = "0",
                                onClick = {
                                    if (enteredPin.length < 4) {
                                        errorMessage = null
                                        enteredPin += "0"
                                    }
                                }
                            )

                            KeypadActionButton(
                                onClick = {
                                    if (enteredPin.isNotEmpty()) {
                                        enteredPin = enteredPin.dropLast(1)
                                    }
                                },
                                containerColor = Color.Transparent
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = "Backspace",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    if (mode == PasscodeMode.UNLOCK) {
                        TextButton(onClick = rememberHapticOnClick(onSignOut)) {
                            Text("Forgot passcode? Sign out")
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

@Composable
private fun KeypadDigitButton(
    digit: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .hapticClickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun KeypadActionButton(
    onClick: () -> Unit,
    containerColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .hapticClickable(onClick = onClick),
        shape = CircleShape,
        color = containerColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
