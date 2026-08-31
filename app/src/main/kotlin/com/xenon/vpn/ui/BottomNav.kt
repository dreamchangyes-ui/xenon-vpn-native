package com.xenon.vpn.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BottomNav(current: String, onNav: (String) -> Unit) {
    val isDark = XenonTheme.colors.isDark

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        // Sleek Dynamic Glass Capsule Dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isDark) 12.dp else 6.dp,
                    shape = RoundedCornerShape(26.dp),
                    spotColor = if (isDark) Color(0x66000000) else Color(0x220F172A),
                    ambientColor = if (isDark) Color(0x33000000) else Color(0x1A0F172A)
                )
                .clip(RoundedCornerShape(26.dp))
                .background(
                    if (isDark) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xF0181818),
                                Color(0xF8101010)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xF8FFFFFF),
                                Color(0xF2F1F5F9)
                            )
                        )
                    }
                )
                .border(
                    width = 1.dp,
                    brush = if (isDark) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x40FFFFFF),
                                Color(0x1AFFFFFF),
                                Color(0x0DFFFFFF)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFE2E8F0),
                                Color(0xFFCBD5E1)
                            )
                        )
                    },
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModernNavTab(
                    label = "หน้าแรก",
                    icon = Icons.Rounded.Home,
                    isActive = current == "home",
                    tag = "nav_tab_home",
                    onClick = { if (current != "home") onNav("home") }
                )

                ModernNavTab(
                    label = "เซิร์ฟเวอร์",
                    icon = Icons.Rounded.Public,
                    isActive = current == "servers",
                    tag = "nav_tab_servers",
                    onClick = { if (current != "servers") onNav("servers") }
                )

                ModernNavTab(
                    label = "การใช้งาน",
                    icon = Icons.Rounded.DataUsage,
                    isActive = current == "logs",
                    tag = "nav_tab_logs",
                    onClick = { if (current != "logs") onNav("logs") }
                )

                ModernNavTab(
                    label = "โปรไฟล์",
                    icon = Icons.Rounded.AccountCircle,
                    isActive = current == "profile",
                    tag = "nav_tab_profile",
                    onClick = { if (current != "profile") onNav("profile") }
                )
            }
        }
    }
}

@Composable
private fun ModernNavTab(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isDark = XenonTheme.colors.isDark
    val activeColor = XenonTheme.Text
    val inactiveColor = XenonTheme.Dim

    val iconScale by animateFloatAsState(
        targetValue = if (isActive) 1.08f else 0.95f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "tabScale"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isActive) activeColor else inactiveColor,
        label = "tabColor"
    )

    val pillAlpha by animateFloatAsState(
        targetValue = if (isActive) 1.0f else 0.0f,
        label = "pillAlpha"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .background(
                if (isActive) {
                    if (isDark) Color(0x33FFFFFF) else Color(0x220F172A)
                } else Color.Transparent,
                shape = RoundedCornerShape(18.dp)
            )
            .border(
                width = if (isActive) 1.dp else 0.dp,
                color = if (isActive) {
                    if (isDark) Color(0x4DFFFFFF) else Color(0x330F172A)
                } else Color.Transparent,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.scale(iconScale),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.height(2.dp))

            Text(
                text = label,
                fontSize = 10.5.sp,
                color = contentColor,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                style = MaterialTheme.typography.labelSmall
            )

            // Minimalist Active Indicator Dash
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(width = 10.dp, height = 2.dp)
                    .clip(CircleShape)
                    .background(activeColor.copy(alpha = pillAlpha))
            )
        }
    }
}
