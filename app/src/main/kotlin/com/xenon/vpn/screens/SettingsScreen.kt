package com.xenon.vpn.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.data.Api
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.XenonTheme

@Composable
fun SettingsScreen(prefs: Prefs, nav: NavController) {
    Column(modifier = Modifier.fillMaxSize().background(XenonTheme.Bg).padding(16.dp)) {
        Text("ตั้งค่า", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Spacer(Modifier.height(16.dp))
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(16.dp)).padding(16.dp)) {
            Text("Backend", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(Api.BASE, color = XenonTheme.Dim, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        }
        Spacer(Modifier.height(10.dp))
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(16.dp)).padding(16.dp)) {
            Text("เวอร์ชัน", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("XENON VPN 1.0-native • Kotlin • Compose • VpnService", color = XenonTheme.Dim, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
