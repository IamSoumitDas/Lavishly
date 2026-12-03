package com.soumit.lavishly.ui.calls

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ScreenShare
import androidx.compose.material.icons.automirrored.rounded.StopScreenShare
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.soumit.lavishly.data.calls.ActiveCallSession
import com.soumit.lavishly.data.calls.AudioRoute
import com.soumit.lavishly.data.calls.CallStatus
import com.soumit.lavishly.ui.theme.LavishlyTheme
import kotlin.math.roundToInt

@Composable
fun CallRoute(
    uiState: CallUiState,
    viewModel: CallViewModel
) {
    val session = uiState.activeCall ?: return

    BackHandler {
        viewModel.minimizeCall()
    }

    CallScreen(
        session = session,
        isAudioRouteSheetOpen = uiState.isAudioRouteSheetOpen,
        isEncryptionDialogOpen = uiState.isEncryptionDialogOpen,
        onMinimize = viewModel::minimizeCall,
        onToggleMute = viewModel::toggleMute,
        onToggleVideo = viewModel::toggleVideo,
        onFlipCamera = viewModel::flipCamera,
        onToggleScreenShare = viewModel::toggleScreenShare,
        onOpenAudioRoute = viewModel::openAudioRouteSheet,
        onDismissAudioRoute = viewModel::dismissAudioRouteSheet,
        onSelectAudioRoute = viewModel::setAudioRoute,
        onOpenEncryption = viewModel::openEncryptionDialog,
        onDismissEncryption = viewModel::dismissEncryptionDialog,
        onEndCall = viewModel::endCall
    )
}

@Composable
fun CallScreen(
    session: ActiveCallSession,
    isAudioRouteSheetOpen: Boolean,
    isEncryptionDialogOpen: Boolean,
    onMinimize: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleVideo: () -> Unit,
    onFlipCamera: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onOpenAudioRoute: () -> Unit,
    onDismissAudioRoute: () -> Unit,
    onSelectAudioRoute: (AudioRoute) -> Unit,
    onOpenEncryption: () -> Unit,
    onDismissEncryption: () -> Unit,
    onEndCall: () -> Unit
) {
    var pipOffsetX by remember(session.id) { mutableFloatStateOf(0f) }
    var pipOffsetY by remember(session.id) { mutableFloatStateOf(0f) }

    val statusLabel = when (session.status) {
        CallStatus.RINGING -> "Ringing..."
        CallStatus.CONNECTING -> "Exchanging encryption keys..."
        CallStatus.CONNECTED -> session.formattedDuration()
        CallStatus.ENDED -> "Call Ended"
    }

    val stageGradient = if (session.isVideoCall && session.status == CallStatus.CONNECTED) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A2233),
                Color(session.peerAvatarColorHex).copy(alpha = 0.72f),
                Color(0xFF0B141D)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0F1B26),
                Color(session.peerAvatarColorHex).copy(alpha = 0.45f),
                Color(0xFF0A0F14)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(stageGradient)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header: Minimize + E2E 4-Emoji Badge + Signal Bars
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onMinimize),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimize call",
                        tint = Color.White
                    )
                }
            }

            // 4-Emoji E2E Verification Pill
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenEncryption),
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Encrypted",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = session.encryptionEmojis.joinToString(" "),
                        fontSize = 15.sp
                    )
                }
            }

            SignalQualityBadge(bars = session.signalQualityBars)
        }

        // Center Stage: Peer Video Card or Pulsing Voice Avatar
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .padding(bottom = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (session.isVideoCall && session.status == CallStatus.CONNECTED) {
                RemoteVideoFeedCard(session = session)
            } else {
                PulsingCallAvatar(
                    initials = session.peerInitials,
                    avatarColorHex = session.peerAvatarColorHex,
                    isAnimating = session.status == CallStatus.RINGING || session.status == CallStatus.CONNECTING
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = session.peerName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (session.status == CallStatus.ENDED) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            Color.White.copy(alpha = 0.86f)
                        }
                    )
                    if (session.isMuted) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = "Muted",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // Draggable PiP Self-View Card
        AnimatedVisibility(
            visible = session.isCameraOn || session.isScreenSharing,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 76.dp, end = 16.dp)
        ) {
            Surface(
                modifier = Modifier
                    .offset { IntOffset(pipOffsetX.roundToInt(), pipOffsetY.roundToInt()) }
                    .size(width = 116.dp, height = 160.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            pipOffsetX = (pipOffsetX + dragAmount.x).coerceIn(-620f, 40f)
                            pipOffsetY = (pipOffsetY + dragAmount.y).coerceIn(-40f, 760f)
                        }
                    }
                    .clickable(onClick = onFlipCamera),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF1A2836),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF006494),
                                    Color(0xFF004B70)
                                )
                            )
                        )
                        .padding(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.38f),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = when {
                                session.isScreenSharing -> "Screen"
                                session.isFrontCamera -> "Front"
                                else -> "Rear"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = "You",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    Icon(
                        imageVector = Icons.Rounded.FlipCameraAndroid,
                        contentDescription = "Flip camera",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(18.dp)
                    )
                }
            }
        }

        // Bottom Expressive M3 Tonal Control Dock
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            shape = RoundedCornerShape(30.dp),
            color = Color(0xFF151C24).copy(alpha = 0.88f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CallDockActionButton(
                        icon = when (session.audioRoute) {
                            AudioRoute.SPEAKER -> Icons.AutoMirrored.Rounded.VolumeUp
                            AudioRoute.BLUETOOTH -> Icons.Rounded.BluetoothAudio
                            AudioRoute.EARPIECE -> Icons.Rounded.PhoneInTalk
                        },
                        label = when (session.audioRoute) {
                            AudioRoute.SPEAKER -> "Speaker"
                            AudioRoute.BLUETOOTH -> "Bluetooth"
                            AudioRoute.EARPIECE -> "Earpiece"
                        },
                        isActive = session.audioRoute != AudioRoute.EARPIECE,
                        onClick = onOpenAudioRoute
                    )

                    CallDockActionButton(
                        icon = if (session.isCameraOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        label = "Video",
                        isActive = session.isCameraOn,
                        onClick = onToggleVideo
                    )

                    if (session.isCameraOn) {
                        CallDockActionButton(
                            icon = Icons.Rounded.FlipCameraAndroid,
                            label = "Flip",
                            isActive = false,
                            onClick = onFlipCamera
                        )
                    } else {
                        CallDockActionButton(
                            icon = if (session.isScreenSharing) {
                                Icons.AutoMirrored.Rounded.StopScreenShare
                            } else {
                                Icons.AutoMirrored.Rounded.ScreenShare
                            },
                            label = if (session.isScreenSharing) "Stop Share" else "Share",
                            isActive = session.isScreenSharing,
                            onClick = onToggleScreenShare
                        )
                    }

                    CallDockActionButton(
                        icon = if (session.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        label = if (session.isMuted) "Unmute" else "Mute",
                        isActive = session.isMuted,
                        onClick = onToggleMute
                    )
                }

                // End Call Pill Button
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onEndCall),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFDC2626)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "End Call",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "End Call",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    if (isAudioRouteSheetOpen) {
        AudioRoutePickerSheet(
            selectedRoute = session.audioRoute,
            onDismiss = onDismissAudioRoute,
            onSelectRoute = onSelectAudioRoute
        )
    }

    if (isEncryptionDialogOpen) {
        EncryptionVerificationDialog(
            peerName = session.peerName,
            emojis = session.encryptionEmojis,
            onDismiss = onDismissEncryption
        )
    }
}

@Composable
fun ActiveCallMiniBanner(
    session: ActiveCallSession,
    onExpand: () -> Unit,
    onToggleMute: () -> Unit,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse = rememberInfiniteTransition(label = "miniCallPulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "miniDot"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onExpand),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(Color(0xFF4ADE80))
                )
                Column {
                    Text(
                        text = "${session.peerName} • ${if (session.isVideoCall) "Video" else "Voice"}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = when (session.status) {
                            CallStatus.RINGING -> "Ringing... Tap to return"
                            CallStatus.CONNECTING -> "Connecting... Tap to return"
                            CallStatus.CONNECTED -> "${session.formattedDuration()} • Tap to return"
                            CallStatus.ENDED -> "Ended"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleMute) {
                    Icon(
                        imageVector = if (session.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = "Mute toggle",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                IconButton(onClick = onEndCall) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = "End call",
                        tint = Color(0xFFFFB4AB)
                    )
                }
            }
        }
    }
}

@Composable
private fun PulsingCallAvatar(
    initials: String,
    avatarColorHex: Long,
    isAnimating: Boolean
) {
    val transition = rememberInfiniteTransition(label = "ringPulse")
    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (isAnimating) 1.24f else 1.05f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "avatarRing"
    )

    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(144.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(Color(avatarColorHex).copy(alpha = 0.24f))
        )
        Surface(
            modifier = Modifier.size(116.dp),
            shape = CircleShape,
            color = Color(avatarColorHex),
            border = BorderStroke(3.dp, Color.White.copy(alpha = 0.45f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun RemoteVideoFeedCard(session: ActiveCallSession) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        shape = RoundedCornerShape(28.dp),
        color = Color(session.peerAvatarColorHex).copy(alpha = 0.55f),
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.25f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(session.peerAvatarColorHex).copy(alpha = 0.85f),
                            Color(0xFF102030)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.35f),
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Text(
                    text = "HD Video • End-to-End Encrypted",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .size(94.dp)
                    .align(Alignment.Center),
                shape = CircleShape,
                color = Color(session.peerAvatarColorHex),
                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.5f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = session.peerInitials,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SignalQualityBadge(bars: Int) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.5.dp)
        ) {
            for (i in 1..4) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height((5 + i * 3).dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (i <= bars) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.3f)
                        )
                )
            }
        }
    }
}

@Composable
private fun CallDockActionButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
            shape = CircleShape,
            color = if (isActive) Color.White else Color.White.copy(alpha = 0.15f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) Color(0xFF0F172A) else Color.White
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.88f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AudioRoutePickerSheet(
    selectedRoute: AudioRoute,
    onDismiss: () -> Unit,
    onSelectRoute: (AudioRoute) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "Audio Output", style = MaterialTheme.typography.titleLarge)
            AudioRoute.entries.forEach { route ->
                val selected = route == selectedRoute
                val icon = when (route) {
                    AudioRoute.EARPIECE -> Icons.Rounded.PhoneInTalk
                    AudioRoute.SPEAKER -> Icons.AutoMirrored.Rounded.VolumeUp
                    AudioRoute.BLUETOOTH -> Icons.Rounded.BluetoothAudio
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectRoute(route) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(imageVector = icon, contentDescription = null)
                            Text(text = route.label, style = MaterialTheme.typography.bodyLarge)
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EncryptionVerificationDialog(
    peerName: String,
    emojis: List<String>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = emojis.joinToString("   "),
                        fontSize = 30.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
                Text(
                    text = "This call is end-to-end encrypted",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "If these 4 emojis match the ones on $peerName's screen, this call is 100% secure.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Got it")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VideoCallPreview() {
    LavishlyTheme(dynamicColor = false) {
        CallScreen(
            session = ActiveCallSession(
                id = "c1",
                chatId = "maya",
                peerName = "Maya Lin",
                peerInitials = "ML",
                peerAvatarColorHex = 0xFF006B5EL,
                isVideoCall = true,
                status = CallStatus.CONNECTED,
                durationSeconds = 84,
                isCameraOn = true
            ),
            isAudioRouteSheetOpen = false,
            isEncryptionDialogOpen = false,
            onMinimize = {},
            onToggleMute = {},
            onToggleVideo = {},
            onFlipCamera = {},
            onToggleScreenShare = {},
            onOpenAudioRoute = {},
            onDismissAudioRoute = {},
            onSelectAudioRoute = {},
            onOpenEncryption = {},
            onDismissEncryption = {},
            onEndCall = {}
        )
    }
}
