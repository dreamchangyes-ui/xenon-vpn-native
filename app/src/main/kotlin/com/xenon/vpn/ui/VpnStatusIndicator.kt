package com.xenon.vpn.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Material 3 Real-Time VPN Status Indicator
 * Dynamically updates based on the current VPN tunnel state (Connected, Disconnected, Connecting)
 * with full Light & Dark mode support.
 */
@Composable
fun VpnRealTimeStatusIndicator(
    status: String,
    serverName: String? = null,
    protocol: String? = null,
    ping: String? = null,
    modifier: Modifier = Modifier
) {
    val isConnected = status.equals("CONNECTED", ignoreCase = true)
    val isConnecting = status.equals("CONNECTING", ignoreCase = true)
    val isDark = XenonTheme.colors.isDark

    // Pulsing Animation for Live Indicator Dot
    val infiniteTransition = rememberInfiniteTransition(label = "status_beacon")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isConnected) 1.4f else if (isConnecting) 1.6f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isConnecting) 800 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = if (isConnected || isConnecting) 0.6f else 0.0f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isConnecting) 800 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    // Material 3 Card Container with dynamic border and glow
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vpn_realtime_status_indicator"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = when {
                isConnected -> if (isDark) Color(0xFF101C14) else Color(0xFFECFDF5)
                isConnecting -> if (isDark) Color(0xFF1E1A12) else Color(0xFFFEF3C7)
                else -> if (isDark) Color(0xFF141416) else Color(0xFFFFFFFF)
            }
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = if (isConnected) 3.dp else 1.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    brush = when {
                        isConnected -> Brush.horizontalGradient(
                            listOf(
                                XenonTheme.Green.copy(alpha = if (isDark) 0.6f else 0.4f),
                                Color(0x3322C55E),
                                XenonTheme.Green.copy(alpha = if (isDark) 0.6f else 0.4f)
                            )
                        )
                        isConnecting -> Brush.horizontalGradient(
                            listOf(
                                XenonTheme.Gold.copy(alpha = if (isDark) 0.6f else 0.4f),
                                Color(0x33FBBF24),
                                XenonTheme.Gold.copy(alpha = if (isDark) 0.6f else 0.4f)
                            )
                        )
                        else -> Brush.horizontalGradient(
                            listOf(
                                XenonTheme.Border,
                                XenonTheme.BorderLight.copy(alpha = 0.5f),
                                XenonTheme.Border
                            )
                        )
                    },
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            AnimatedContent(
                targetState = status,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) + slideInVertically { height -> height / 2 } togetherWith
                            fadeOut(animationSpec = tween(250)) + slideOutVertically { height -> -height / 2 }
                },
                label = "status_content_transition"
            ) { targetStatus ->
                when (targetStatus.uppercase()) {
                    "CONNECTED" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Live Pulsing Status Beacon
                                Box(
                                    modifier = Modifier.size(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .scale(pulseScale)
                                            .clip(CircleShape)
                                            .background(XenonTheme.Green.copy(alpha = pulseAlpha))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(XenonTheme.Green)
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "CONNECTED",
                                            color = XenonTheme.Green,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp,
                                            letterSpacing = 0.6.sp,
                                            modifier = Modifier.testTag("status_text")
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "• ปลอดภัย",
                                            color = if (isDark) Color(0xFF86EFAC) else Color(0xFF15803D),
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Text(
                                        text = buildString {
                                            if (!serverName.isNullOrBlank()) append(serverName) else append("อุโมงค์เข้ารหัสส่วนตัว")
                                            if (!protocol.isNullOrBlank()) append(" • ").append(protocol.uppercase())
                                        },
                                        color = XenonTheme.Dim,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            }

                            // Material 3 Secured Chip Badge
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isDark) Color(0x3322C55E) else Color(0x2216A34A),
                                border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Green.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Secured",
                                        tint = XenonTheme.Green,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = ping?.ifBlank { "ACTIVE" } ?: "ACTIVE",
                                        color = XenonTheme.Green,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    "CONNECTING" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Animated Material 3 Circular Progress Indicator
                                Box(
                                    modifier = Modifier.size(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = XenonTheme.Gold,
                                        strokeWidth = 2.2.dp,
                                        trackColor = Color(0x33FBBF24)
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "CONNECTING",
                                            color = XenonTheme.Gold,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp,
                                            letterSpacing = 0.6.sp,
                                            modifier = Modifier.testTag("status_text")
                                        )
                                    }
                                    Text(
                                        text = "กำลังสร้างอุโมงค์ VPN & ตรวจสอบ Handshake...",
                                        color = if (isDark) Color(0xFFFDE68A) else Color(0xFFB45309),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            }

                            // Material 3 Status Badge
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isDark) Color(0x26FBBF24) else Color(0x22FBBF24),
                                border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Gold.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = "Connecting",
                                        tint = XenonTheme.Gold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "TUNNEL",
                                        color = XenonTheme.Gold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    else -> { // DISCONNECTED or Other
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Standby Dot
                                Box(
                                    modifier = Modifier.size(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(XenonTheme.Dim)
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "DISCONNECTED",
                                            color = XenonTheme.Text,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            letterSpacing = 0.5.sp,
                                            modifier = Modifier.testTag("status_text")
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "• ไม่ได้เชื่อมต่อ",
                                            color = XenonTheme.Dim,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Text(
                                        text = "IP จริงของคุณกำลังเปิดเผย • แตะปุ่มเพื่อเริ่มเชื่อมต่อ",
                                        color = XenonTheme.Dim,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            }

                            // Material 3 Unprotected Badge
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isDark) Color(0x1AFFFFFF) else Color(0xFFF1F5F9),
                                border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ShieldMoon,
                                        contentDescription = "Unprotected",
                                        tint = XenonTheme.Dim,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "OFFLINE",
                                        color = XenonTheme.Dim,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
