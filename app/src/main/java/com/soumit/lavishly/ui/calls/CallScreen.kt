package com.soumit.lavishly.ui.calls

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.soumit.lavishly.data.calls.ActiveCallState
import com.soumit.lavishly.data.calls.CallStatus
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.ui.components.hapticClickable
import java.io.File

@Composable
fun CallOverlayScreen(
    callState: ActiveCallState,
    onAccept: () -> Unit,
    onEndOrDecline: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val avatarColor = Color(callState.peerAvatarColorHex)
    val pulseTransition = rememberInfiniteTransition(label = "callPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulseScale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.36f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0E1B2A),
            avatarColor.copy(alpha = 0.45f),
            Color(0xFF09121D)
        )
    )

    val showRingPulse = callState.status == CallStatus.DIALING ||
        callState.status == CallStatus.RINGING ||
        callState.status == CallStatus.EXCHANGING_KEYS

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top security & encryption fingerprint badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color(0xFF81E6D9),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (callState.isVideo) "End-to-End Encrypted Video Call" else "End-to-End Encrypted Call",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }

                if (callState.verificationEmojis.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = callState.verificationEmojis.joinToString("  "),
                                fontSize = 22.sp
                            )
                            Text(
                                text = "Encryption key matches if same on peer screen",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Center peer avatar, name & live status
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (showRingPulse) {
                        Box(
                            modifier = Modifier
                                .size(142.dp)
                                .scale(pulseScale)
                                .alpha(pulseAlpha)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }

                    val avatarFile = callState.peerAvatarPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
                    Surface(
                        modifier = Modifier.size(118.dp),
                        shape = CircleShape,
                        color = avatarColor,
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (avatarFile != null) {
                                AsyncImage(
                                    model = avatarFile,
                                    contentDescription = callState.peerName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = callState.peerInitials,
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = callState.peerName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (callState.status == CallStatus.CONNECTED) {
                            ChatMessage.formatDuration(callState.durationSeconds)
                        } else {
                            callState.statusDetail
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (callState.status == CallStatus.CONNECTED) {
                            Color(0xFF81E6D9)
                        } else {
                            Color.White.copy(alpha = 0.82f)
                        }
                    )
                }
            }

            // Bottom call controls inside frosted glass capsule
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(32.dp),
                color = Color.White.copy(alpha = 0.11f),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.18f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    if (!callState.isOutgoing && callState.status == CallStatus.RINGING) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CallRoundAction(
                                icon = Icons.Rounded.CallEnd,
                                label = "Decline",
                                containerColor = Color(0xFFE53935),
                                contentColor = Color.White,
                                buttonSizeDp = 68,
                                onClick = onEndOrDecline
                            )
                            CallRoundAction(
                                icon = Icons.Rounded.Call,
                                label = "Accept",
                                containerColor = Color(0xFF2E7D32),
                                contentColor = Color.White,
                                buttonSizeDp = 68,
                                onClick = onAccept
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CallRoundAction(
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                label = "Speaker",
                                containerColor = if (callState.isSpeakerOn) Color.White else Color.White.copy(alpha = 0.16f),
                                contentColor = if (callState.isSpeakerOn) Color(0xFF0E1B2A) else Color.White,
                                onClick = onToggleSpeaker
                            )
                            CallRoundAction(
                                icon = if (callState.isLocalVideoEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                                label = if (callState.isLocalVideoEnabled) "Video On" else "Video Off",
                                containerColor = if (callState.isLocalVideoEnabled) Color.White else Color.White.copy(alpha = 0.16f),
                                contentColor = if (callState.isLocalVideoEnabled) Color(0xFF0E1B2A) else Color.White,
                                onClick = onToggleVideo
                            )
                            CallRoundAction(
                                icon = if (callState.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                label = if (callState.isMuted) "Unmute" else "Mute",
                                containerColor = if (callState.isMuted) Color.White else Color.White.copy(alpha = 0.16f),
                                contentColor = if (callState.isMuted) Color(0xFF0E1B2A) else Color.White,
                                onClick = onToggleMute
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        CallRoundAction(
                            icon = Icons.Rounded.CallEnd,
                            label = "End Call",
                            containerColor = Color(0xFFE53935),
                            contentColor = Color.White,
                            buttonSizeDp = 68,
                            onClick = onEndOrDecline
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CallRoundAction(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    buttonSizeDp: Int = 58,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(buttonSizeDp.dp)
                .clip(CircleShape)
                .hapticClickable(onClick = onClick),
            shape = CircleShape,
            color = containerColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.88f)
        )
    }
}
