package com.xenon.vpn.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WifiProtectedSetup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.data.Api
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.XenonTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(prefs: Prefs, nav: NavController) {
    val scope = rememberCoroutineScope()
    
    val isBatterySaverEnabled by prefs.batterySaverFlow.collectAsState(initial = false)
    val killSwitchEnabled by prefs.killSwitchFlow.collectAsState(initial = true)
    val autoConnectWifi by prefs.autoConnectWifiFlow.collectAsState(initial = false)
    val dynamicColorPref by prefs.dynamicColorFlow.collectAsState(initial = false)

    Scaffold(
        containerColor = XenonTheme.Bg,
        topBar = {
            TopAppBar(
                title = { Text("การตั้งค่า (Settings)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = XenonTheme.Text) },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = XenonTheme.Text)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = XenonTheme.Bg,
                    titleContentColor = XenonTheme.Text
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            
            // Toggles Container
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = XenonTheme.CardStrong,
                border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ทั่วไป",
                        color = XenonTheme.Text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    // Battery Saver
                    PreferenceToggleRow(
                        icon = Icons.Rounded.BatterySaver,
                        title = "Battery Saver",
                        subtitle = "จำกัดการใช้ข้อมูลเบื้องหลังเพื่อประหยัดแบตเตอรี่",
                        checked = isBatterySaverEnabled,
                        onCheckedChange = { scope.launch { prefs.setBatterySaver(it) } }
                    )
                    
                    HorizontalDivider(color = XenonTheme.Border.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Kill Switch
                    PreferenceToggleRow(
                        icon = Icons.Rounded.Security,
                        title = "Kill Switch",
                        subtitle = "ตัดการเชื่อมต่อทันทีเมื่อ VPN หลุด",
                        checked = killSwitchEnabled,
                        onCheckedChange = { scope.launch { prefs.setKillSwitch(it) } }
                    )
                    
                    HorizontalDivider(color = XenonTheme.Border.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Auto Connect on Wi-Fi
                    PreferenceToggleRow(
                        icon = Icons.Rounded.WifiProtectedSetup,
                        title = "เชื่อมต่ออัตโนมัติบน Wi-Fi",
                        subtitle = "เปิด VPN ทันทีเมื่อต่อ Wi-Fi สาธารณะ",
                        checked = autoConnectWifi,
                        onCheckedChange = { scope.launch { prefs.setAutoConnectWifi(it) } }
                    )
                    
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        HorizontalDivider(color = XenonTheme.Border.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))
                        
                        PreferenceToggleRow(
                            icon = Icons.Rounded.ColorLens,
                            title = "สีไดนามิก (Material You)",
                            subtitle = "ดึงสีของระบบปฏิบัติการ Android 12+",
                            checked = dynamicColorPref,
                            onCheckedChange = { scope.launch { prefs.setDynamicColor(it) } }
                        )
                    }
                }
            }
            
            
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
                Text(text = subtitle, color = XenonTheme.Dim, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = XenonTheme.Bg,
                checkedTrackColor = XenonTheme.Green,
                uncheckedThumbColor = XenonTheme.Dim,
                uncheckedTrackColor = XenonTheme.Border
            )
        )
    }
}
