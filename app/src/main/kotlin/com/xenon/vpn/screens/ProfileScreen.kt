package com.xenon.vpn.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.data.Api
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.BottomNav
import com.xenon.vpn.ui.XenonTheme
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(prefs: Prefs, nav: NavController) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var user by remember { mutableStateOf<JSONObject?>(null) }
    var err by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val themeMode by prefs.themeModeFlow.collectAsState(initial = "system")
    val isDark = XenonTheme.colors.isDark

    LaunchedEffect(Unit) {
        try {
            val token = prefs.getToken() ?: return@LaunchedEffect
            val j = Api.listServers(token)
            user = j.optJSONObject("me")
            if (user == null) {
                val uj = prefs.getUserJson()
                if (uj != null) user = JSONObject(uj)
            }
        } catch (e: Exception) {
            val uj = prefs.getUserJson()
            if (uj != null) user = JSONObject(uj)
            err = e.message ?: ""
        }
    }

    val username = user?.optString("username", "XenonUser") ?: "XenonUser"
    val plan = user?.optString("plan", "VIP Lifetime") ?: "VIP Lifetime"
    val quotaGb = user?.optDouble("quotaGb", 50.0) ?: 50.0
    val usedBytes = user?.optLong("usedBytes", 0L) ?: 0L
    val usedGb = usedBytes / (1024.0 * 1024.0 * 1024.0)
    val progress = if (quotaGb > 0) (usedGb / quotaGb).toFloat().coerceIn(0f, 1f) else 0f

    Scaffold(
        containerColor = XenonTheme.Bg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "โปรไฟล์และการตั้งค่า",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = XenonTheme.Text
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = XenonTheme.Bg)
            )
        },
        bottomBar = {
            BottomNav("profile") { nav.navigate(it) }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // User Header Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = XenonTheme.CardStrong,
                border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Avatar
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (isDark) listOf(Color(0xFF3F3F46), Color(0xFF18181B))
                                    else listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
                                )
                            )
                            .border(1.dp, XenonTheme.Border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = username.take(1).uppercase(),
                            color = XenonTheme.Text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = username,
                        color = XenonTheme.Text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    // Plan Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isDark) Color(0x22FFFFFF) else Color(0x150F172A),
                        border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = if (isDark) XenonTheme.Gold else Color(0xFFD97706),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = plan,
                                color = XenonTheme.Text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Status details (2 cards)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = XenonTheme.Card,
                            border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("สถานะบัญชี", color = XenonTheme.Dim, fontSize = 11.sp)
                                Spacer(Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(XenonTheme.Green)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("ปกติ (Active)", color = XenonTheme.Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = XenonTheme.Card,
                            border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("วันหมดอายุ", color = XenonTheme.Dim, fontSize = 11.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = user?.optString("expiresAt") ?: "ไม่มีวันหมดอายุ",
                                    color = XenonTheme.Text,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Theme & Appearance Switcher Section
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = XenonTheme.CardStrong,
                border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = XenonTheme.Text,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ธีมและการแสดงผล (Theme)",
                                color = XenonTheme.Text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Text(
                            text = when (themeMode) {
                                "light" -> "โหมดสว่าง"
                                "dark" -> "โหมดมืด"
                                else -> "ตามระบบ"
                            },
                            color = XenonTheme.Dim,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // 3-Segment Theme Mode Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(XenonTheme.Card)
                            .border(1.dp, XenonTheme.Border, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemeOptionButton(
                            title = "ตามระบบ",
                            icon = Icons.Rounded.BrightnessAuto,
                            isSelected = themeMode == "system",
                            modifier = Modifier.weight(1f),
                            onClick = { scope.launch { prefs.setThemeMode("system") } }
                        )

                        ThemeOptionButton(
                            title = "โหมดมืด",
                            icon = Icons.Rounded.DarkMode,
                            isSelected = themeMode == "dark",
                            modifier = Modifier.weight(1f),
                            onClick = { scope.launch { prefs.setThemeMode("dark") } }
                        )

                        ThemeOptionButton(
                            title = "โหมดสว่าง",
                            icon = Icons.Rounded.LightMode,
                            isSelected = themeMode == "light",
                            modifier = Modifier.weight(1f),
                            onClick = { scope.launch { prefs.setThemeMode("light") } }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Data Quota & Bandwidth Meter
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = XenonTheme.CardStrong,
                border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.DataUsage,
                                contentDescription = null,
                                tint = XenonTheme.Text,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ปริมาณการใช้อินเทอร์เน็ต",
                                color = XenonTheme.Text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f / %.0f GB", usedGb, quotaGb),
                            color = XenonTheme.Text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = XenonTheme.Text,
                        trackColor = XenonTheme.Border
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("ความเร็วไม่จำกัด (Unlimited Speed)", color = XenonTheme.Dim, fontSize = 11.sp)
                        Text("เหลือ ${String.format(Locale.getDefault(), "%.1f", quotaGb - usedGb)} GB", color = XenonTheme.Dim, fontSize = 11.sp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Settings Button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { nav.navigate("settings") },
                shape = RoundedCornerShape(18.dp),
                color = XenonTheme.CardStrong,
                border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = XenonTheme.CardLight,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = null,
                                    tint = XenonTheme.Text,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "การตั้งค่า (Settings)",
                                color = XenonTheme.Text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "ปรับแต่งการเชื่อมต่อ, แบตเตอรี่, ธีม",
                                color = XenonTheme.Dim,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Go to Settings",
                        tint = XenonTheme.Dim,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))

            // Logout Button
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("logout_button"),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x26FF3366),
                    contentColor = Color(0xFFFF5277)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x66FF3366))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "ออกจากระบบ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "ออกจากระบบ",
                    color = XenonTheme.Text,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "คุณแน่ใจหรือไม่ว่าต้องการออกจากระบบบัญชี Xenon VPN?",
                    color = XenonTheme.TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        scope.launch {
                            prefs.clear()
                            nav.navigate("login") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3366))
                ) {
                    Text("ออกจากระบบ", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("ยกเลิก", color = XenonTheme.Dim)
                }
            },
            containerColor = XenonTheme.CardStrong,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun ThemeOptionButton(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isDark = XenonTheme.colors.isDark

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isSelected) {
                    if (isDark) Color(0xFF27272A) else Color(0xFFFFFFFF)
                } else Color.Transparent
            )
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = if (isSelected) XenonTheme.Border else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) XenonTheme.Text else XenonTheme.Dim,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = title,
                color = if (isSelected) XenonTheme.Text else XenonTheme.Dim,
                fontSize = 11.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) XenonTheme.Text else XenonTheme.Dim,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(text = title, color = XenonTheme.Text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(text = subtitle, color = XenonTheme.Dim, fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = XenonTheme.Bg,
                checkedTrackColor = XenonTheme.Text,
                uncheckedThumbColor = XenonTheme.Dim,
                uncheckedTrackColor = XenonTheme.Border
            )
        )
    }
}
