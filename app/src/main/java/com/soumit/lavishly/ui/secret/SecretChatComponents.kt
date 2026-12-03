package com.soumit.lavishly.ui.secret

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NoPhotography
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.soumit.lavishly.data.chats.ContactItem
import com.soumit.lavishly.ui.theme.LavishlyTheme

val SecretEmerald = Color(0xFF059669)
val SecretEmeraldSoft = Color(0xFF10B981)

fun formatTimerLabel(seconds: Int): String = when (seconds) {
    0 -> "Off"
    5 -> "5s"
    15 -> "15s"
    30 -> "30s"
    60 -> "1m"
    else -> "${seconds}s"
}

fun defaultKeyHexForChat(chatId: String): String {
    val hexChars = "0123456789ABCDEF"
    val sb = StringBuilder(64)
    var hash = chatId.hashCode() * 31 + 0x5A3C9E17
    for (i in 0 until 64) {
        hash = hash * 1664525 + 1013904223 + i * 17
        val idx = (hash ushr 24) and 0xF
        sb.append(hexChars[idx])
    }
    return sb.toString()
}

@Composable
fun EncryptionKeyIdenticonGrid(
    keyHex: String,
    modifier: Modifier = Modifier,
    gridSize: Dp = 176.dp
) {
    val palette = remember {
        listOf(
            Color(0xFF0F172A),
            Color(0xFF006494),
            Color(0xFF10B981),
            Color(0xFFE2E8F0)
        )
    }

    val cells = remember(keyHex) {
        val normalized = keyHex.ifBlank { defaultKeyHexForChat("lavishly") }
        IntArray(16 * 16) { index ->
            val row = index / 16
            val col = index % 16
            val mirroredCol = if (col >= 8) 15 - col else col
            val bitIndex = (row * 8 + mirroredCol) % normalized.length
            val nibble = normalized[bitIndex].digitToIntOrNull(16) ?: 0
            (nibble + row + mirroredCol) % 4
        }
    }

    Surface(
        modifier = modifier.size(gridSize),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0F172A),
        border = BorderStroke(2.dp, SecretEmeraldSoft.copy(alpha = 0.55f)),
        shadowElevation = 4.dp
    ) {
        Canvas(
            modifier = Modifier
                .size(gridSize)
                .padding(10.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            val cellW = size.width / 16f
            val cellH = size.height / 16f
            for (r in 0 until 16) {
                for (c in 0 until 16) {
                    val colorIndex = cells[r * 16 + c]
                    drawRect(
                        color = palette[colorIndex],
                        topLeft = Offset(c * cellW, r * cellH),
                        size = Size(cellW + 0.5f, cellH + 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
fun SecretChatSecurityBanner(
    selfDestructSeconds: Int,
    screenshotAlert: String?,
    onOpenKeySheet: () -> Unit,
    onOpenTimerSheet: () -> Unit,
    onDismissAlert: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = SecretEmeraldSoft.copy(alpha = 0.12f),
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenKeySheet),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SecretEmeraldSoft.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Encryption key",
                            tint = SecretEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "E2E • Screen Guard",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = SecretEmerald
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenTimerSheet),
                    shape = RoundedCornerShape(50),
                    color = if (selfDestructSeconds > 0) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Self-destruct timer",
                            tint = if (selfDestructSeconds > 0) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Timer: ${formatTimerLabel(selfDestructSeconds)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selfDestructSeconds > 0) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = !screenshotAlert.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = screenshotAlert.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    IconButton(
                        onClick = onDismissAlert,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncryptionKeyIdenticonSheet(
    peerName: String,
    keyHex: String,
    onSimulateScreenshotAttempt: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val groupedHex = remember(keyHex) {
        keyHex.chunked(4).chunked(4).joinToString("\n") { it.joinToString("  ") }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EnhancedEncryption,
                    contentDescription = null,
                    tint = SecretEmerald
                )
                Text(
                    text = "Encryption Key",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            EncryptionKeyIdenticonGrid(keyHex = keyHex)

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = groupedHex,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Text(
                text = "This visualization represents the end-to-end key shared exclusively between your device and $peerName. Compare it with $peerName's screen to verify zero interception.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SecretEmeraldSoft.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NoPhotography,
                        contentDescription = null,
                        tint = SecretEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "FLAG_SECURE active: Screenshots & message forwarding are blocked.",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecretEmerald
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        onSimulateScreenshotAttempt()
                        onDismiss()
                    }
                ) {
                    Text("Test Capture Alert")
                }
                TextButton(onClick = onDismiss) {
                    Text("Done")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelfDestructTimerSheet(
    currentSeconds: Int,
    onSelectTimer: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val options = remember {
        listOf(
            0 to "Off — Keep messages on device",
            5 to "5 seconds — Ultra rapid burn",
            15 to "15 seconds — Recommended",
            30 to "30 seconds — Short preview",
            60 to "1 minute — Standard ephemeral"
        )
    }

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Self-Destruct Timer",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "New messages sent in this secret chat automatically burn and vanish when the countdown expires.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(2.dp))

            options.forEach { (seconds, label) ->
                val selected = seconds == currentSeconds
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTimer(seconds) },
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
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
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
fun SecretChatContactPickerContent(
    contacts: List<ContactItem>,
    onSelectContact: (ContactItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = SecretEmerald
            )
            Text(
                text = "New Secret Chat",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SecretEmeraldSoft.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, SecretEmeraldSoft.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Secret chats include:",
                    style = MaterialTheme.typography.labelLarge,
                    color = SecretEmerald,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "• End-to-end device-only encryption & visual identicon\n• Self-destructing message timers (5s to 1m)\n• Forwarding & screenshot protection (FLAG_SECURE)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = "Choose a contact",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        contacts.forEach { contact ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectContact(contact) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = Color(contact.avatarColorHex)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(contact.initials, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Column {
                            Text(
                                text = contact.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = contact.statusText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Start Secret Chat",
                        tint = SecretEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SecretIdenticonPreview() {
    LavishlyTheme(dynamicColor = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SecretChatSecurityBanner(
                selfDestructSeconds = 15,
                screenshotAlert = "Screenshot attempt blocked by FLAG_SECURE",
                onOpenKeySheet = {},
                onOpenTimerSheet = {},
                onDismissAlert = {}
            )
            EncryptionKeyIdenticonGrid(
                keyHex = "9A4F12C8E03B7D55118A44F90E2B6C7D3A1F8E40B29C6D117E5A3F084C2D9B1E"
            )
            Spacer(modifier = Modifier.width(1.dp))
        }
    }
}
