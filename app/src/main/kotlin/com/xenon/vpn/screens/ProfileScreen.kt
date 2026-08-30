package com.xenon.vpn.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

@Composable
fun ProfileScreen(prefs: Prefs, nav: NavController) {
    var user by remember { mutableStateOf<JSONObject?>(null) }
    var err by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val token = prefs.getToken() ?: return@LaunchedEffect
            val j = Api.listServers(token)
            user = j.optJSONObject("me")
            if (user == null) {
                val uj = prefs.getUserJson(); if (uj != null) user = JSONObject(uj)
            }
        } catch (e: Exception) { err = e.message ?: "" }
    }
    val name = user?.optString("username", "--") ?: "--"
    val plan = user?.optString("plan", "Free") ?: "Free"
    val quota = user?.optDouble("quotaGb", 10.0) ?: 10.0
    val used = user?.optLong("usedBytes", 0) ?: 0
    Box(modifier = Modifier.fillMaxSize().background(XenonTheme.Bg)) {
        Column(modifier = Modifier.fillMaxSize().padding(bottom = 90.dp).padding(16.dp)) {
            Text("โปรไฟล์", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            if (err.isNotEmpty()) Text(err, color = Color(0xFFFF7A8A), fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(20.dp)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(XenonTheme.Cyan), contentAlignment = Alignment.Center) { Text(name.take(1).uppercase(), color = Color(0xFF04222A), fontWeight = FontWeight.Black, fontSize = 28.sp) }
                Text(name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.padding(top = 12.dp))
                Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0x33FBBF24)).border(1.dp, Color(0xFFFBBF24).copy(0.45f), RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 6.dp)) { Text(plan, color = XenonTheme.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(16.dp)).padding(14.dp)) { Column { Text("สถานะ", color = XenonTheme.Dim, fontSize = 11.sp); Text("Active", color = XenonTheme.Green, fontWeight = FontWeight.ExtraBold) } }
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(16.dp)).padding(14.dp)) { Column { Text("หมดอายุ", color = XenonTheme.Dim, fontSize = 11.sp); Text(user?.optString("expiresAt") ?: "ไม่จำกัด", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) } }
            }
            Spacer(Modifier.height(10.dp))
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(16.dp)).padding(16.dp)) {
                Text("การใช้งาน", color = XenonTheme.Dim, fontSize = 11.sp)
                Text("${used / 1024 / 1024} MB / $quota GB", color = Color.White, fontWeight = FontWeight.ExtraBold)
                LinearProgressIndicator(progress = (used.toFloat() / (quota * 1024 * 1024 * 1024).toFloat()).coerceIn(0f, 1f), modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).padding(top = 10.dp), color = XenonTheme.Cyan, trackColor = Color.White.copy(0.08f))
            }
            Spacer(Modifier.height(20.dp))
            Button(onClick = { scope.launch { prefs.clear(); nav.navigate("login") { popUpTo("profile") { inclusive = true } } } }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0x1FFF5A78), contentColor = Color(0xFFFF7A8A))) { Text("ออกจากระบบ", fontWeight = FontWeight.ExtraBold) }
        }
        Box(modifier = Modifier.align(Alignment.BottomCenter)) { BottomNav("profile") { nav.navigate(it) } }
    }
}
