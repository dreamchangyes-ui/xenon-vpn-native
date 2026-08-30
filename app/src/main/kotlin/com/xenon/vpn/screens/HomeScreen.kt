package com.xenon.vpn.screens

import android.content.Intent
import android.net.VpnService
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.data.Api
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.BottomNav
import com.xenon.vpn.ui.XenonTheme
import com.xenon.vpn.vpn.XenonVpnService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

@Composable
fun HomeScreen(prefs: Prefs, nav: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var servers by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var selected by remember { mutableStateOf<JSONObject?>(null) }
    var status by remember { mutableStateOf(XenonVpnService.currentStatus) }
    var rx by remember { mutableStateOf(0L) }
    var tx by remember { mutableStateOf(0L) }
    var dur by remember { mutableStateOf(0L) }
    var err by remember { mutableStateOf("") }
    var ping by remember { mutableStateOf("--") }
    var publicIp by remember { mutableStateOf("--") }

    LaunchedEffect(Unit) {
        try {
            val token = prefs.getToken() ?: return@LaunchedEffect
            val j = Api.listServers(token)
            val arr = j.getJSONArray("servers")
            val list = (0 until arr.length()).map { arr.getJSONObject(it) }
            servers = list
            val saved = prefs.getSelectedServer()
            selected = list.find { it.optString("id") == saved } ?: list.firstOrNull()
        } catch (e: Exception) { err = e.message ?: "" }
    }
    // ดึง IP จริงเมื่อเชื่อม/ไม่เชื่อม
    LaunchedEffect(status) {
        try {
            publicIp = withContext(Dispatchers.IO) {
                val c = OkHttpClient(); val r = c.newCall(Request.Builder().url("https://api.ipify.org?format=json").build()).execute()
                val txt = r.body?.string() ?: ""; r.close()
                try { JSONObject(txt).optString("ip", "--") } catch (_: Exception) { txt.take(15).ifBlank { "--" } }
            }
        } catch (_: Exception) { publicIp = "--" }
    }
    // poll status
    LaunchedEffect(Unit) {
        while (true) {
            status = XenonVpnService.currentStatus
            rx = XenonVpnService.rxBytes.get(); tx = XenonVpnService.txBytes.get()
            dur = if (XenonVpnService.startTimeMs > 0 && status == "CONNECTED") (System.currentTimeMillis() - XenonVpnService.startTimeMs) / 1000 else 0
            delay(1000)
        }
    }
    // ping
    LaunchedEffect(selected) {
        val s = selected ?: return@LaunchedEffect
        val start = System.currentTimeMillis()
        try { val token = prefs.getToken() ?: ""; Api.listServers(token); ping = "${System.currentTimeMillis() - start} ms" } catch (_: Exception) { ping = "--" }
    }

    val isConnected = status == "CONNECTED"
    val isConnecting = status == "CONNECTING"

    Box(modifier = Modifier.fillMaxSize().background(XenonTheme.Bg)) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 90.dp)) {
            // Header (ไม่มี statusbar 10:53 แล้ว)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 14.dp, start = 18.dp, end = 18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("≡", color = Color(0xFFD3E6FF), fontSize = 22.sp, modifier = Modifier.clickable { scope.launch { prefs.clear(); nav.navigate("login") { popUpTo("home") { inclusive = true } } } })
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("XENON", color = Color.White, fontWeight = FontWeight.Black, fontSize = 23.sp, letterSpacing = 2.5.sp); Text("V P N", color = Color(0xFF7FB8EE), fontSize = 9.sp, letterSpacing = 6.sp) }
                Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0x33FBBF24)).border(1.dp, Color(0xFFFBBF24).copy(0.45f), RoundedCornerShape(20.dp)).padding(horizontal = 13.dp, vertical = 7.dp)) { Text("PRO", color = XenonTheme.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) }
            }
            // stats — เพิ่มไอคอนสวยๆ + IP จริง
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(16.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(16.dp)).padding(13.dp)) {
                StatIcon(Icons.Filled.Bolt, "สถานะ", if (isConnected) "เชื่อมต่อแล้ว" else if (isConnecting) "กำลังเชื่อมต่อ" else "พร้อมใช้งาน", XenonTheme.Green)
                StatIcon(Icons.Filled.Shield, "ความปลอดภัย", "AES-256", XenonTheme.Cyan)
                StatIcon(Icons.Filled.Language, "IP จริง", publicIp, if (isConnected) XenonTheme.Green else Color.White)
                StatIcon(Icons.Filled.Speed, "ค่าหน่วง", ping, XenonTheme.Green)
            }
            // connect
            Box(modifier = Modifier.fillMaxWidth().height(380.dp), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.size(350.dp).clip(CircleShape).background(Color.Transparent))
                Box(modifier = Modifier.size(226.dp).clip(CircleShape).background(Color(0xFF152645)).border(2.dp, if (isConnected) XenonTheme.Green.copy(0.85f) else Color(0xFF73C3FF).copy(0.75f), CircleShape).clickable {
                    err = ""
                    if (isConnected) {
                        ctx.startService(Intent(ctx, XenonVpnService::class.java).apply { action = XenonVpnService.ACTION_DISCONNECT })
                    } else {
                        val sel = selected
                        if (sel == null) { err = "กรุณาเลือกเซิร์ฟเวอร์"; return@clickable }
                        // VPN permission
                        val prep = VpnService.prepare(ctx)
                        if (prep != null) {
                            // ต้องเปิด permission activity - สำหรับ compose เรียกผ่าน MainActivity
                            try { ctx.startActivity(prep.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }) } catch (_: Exception) {}
                            err = "กรุณาอนุญาต VPN แล้วกดอีกครั้ง"
                            return@clickable
                        }
                        val intent = Intent(ctx, XenonVpnService::class.java).apply {
                            action = XenonVpnService.ACTION_CONNECT
                            putExtra("serverId", sel.optString("id"))
                            putExtra("serverName", sel.optString("name"))
                            putExtra("protocol", sel.optString("mode", "v2ray"))
                            putExtra("link", sel.optString("link"))
                            putExtra("host", sel.optString("server", sel.optString("host")))
                            putExtra("port", sel.optInt("port", 443))
                            putExtra("user", sel.optString("user"))
                            putExtra("password", sel.optString("password"))
                            putExtra("config", sel.optString("link"))
                        }
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) ctx.startForegroundService(intent) else ctx.startService(intent)
                    }
                }, contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isConnected) "แตะเพื่อตัด" else if (isConnecting) "กำลังเชื่อมต่อ..." else "แตะเพื่อเชื่อมต่อ", color = Color(0xFFCFE4FF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(status, color = XenonTheme.Dim, fontSize = 12.sp, letterSpacing = 1.5.sp)
                    }
                }
                if (isConnecting) Box(modifier = Modifier.size(244.dp).clip(CircleShape).border(3.dp, XenonTheme.Cyan, CircleShape))
            }
            if (err.isNotEmpty()) Text(err, color = Color(0xFFFF7A8A), fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
            // server card
            val sel = selected
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(16.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(16.dp)).clickable { nav.navigate("servers") }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFFA51931)), contentAlignment = Alignment.Center) { Text(sel?.optString("flag") ?: "🌐", fontSize = 20.sp) }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(sel?.optString("name") ?: "เลือกเซิร์ฟเวอร์", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("${sel?.optString("mode") ?: "wireguard"} • ${sel?.optString("host", sel?.optString("server", "")) ?: ""}", color = XenonTheme.Gold, fontSize = 12.sp)
                }
                Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(XenonTheme.Green.copy(0.12f)).padding(horizontal = 10.dp, vertical = 6.dp)) { Text(ping, color = XenonTheme.Green, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold) }
            }
            // speeds
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SpeedCard(Icons.Filled.ArrowDownward, "ดาวน์โหลด", "${rx / 1024} KB", "${dur}s • RX", XenonTheme.Cyan)
                SpeedCard(Icons.Filled.ArrowUpward, "อัปโหลด", "${tx / 1024} KB", "TX • ${publicIp.take(12)}", XenonTheme.Green)
            }
            // ตกแต่งเพิ่ม: features สวยๆ
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Feature(Icons.Filled.Lock, "ความเป็นส่วนตัว", "ไม่บันทึกกิจกรรม")
                Feature(Icons.Filled.FlashOn, "ความเร็วสูง", "เสถียรทุกการเชื่อมต่อ")
                Feature(Icons.Filled.Public, "ปลดบล็อก", "ทั่วโลก")
                Feature(Icons.Filled.VerifiedUser, "ปลอดภัย 100%", "AES-256")
            }
            Spacer(Modifier.height(16.dp))
        }
        Box(modifier = Modifier.align(Alignment.BottomCenter)) { BottomNav("home") { nav.navigate(it) } }
    }
}

@Composable private fun RowScope.StatIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, color: Color?) {
    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = color ?: XenonTheme.Dim, modifier = Modifier.size(14.dp))
        Text(label, color = XenonTheme.Dim, fontSize = 10.sp, maxLines = 1)
        Text(value, color = color ?: Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, maxLines = 1)
    }
}
@Composable private fun RowScope.SpeedCard(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, sub: String, tint: Color) {
    Column(modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(16.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(6.dp)); Text(label, color = XenonTheme.Dim, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
        Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp, modifier = Modifier.padding(top = 4.dp))
        Text(sub, color = XenonTheme.Dim, fontSize = 11.sp)
    }
}
@Composable private fun RowScope.Feature(icon: androidx.compose.ui.graphics.vector.ImageVector, t1: String, t2: String) {
    Column(modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(14.dp)).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = XenonTheme.Cyan, modifier = Modifier.size(18.dp))
        Text(t1, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, maxLines = 1)
        Text(t2, color = XenonTheme.Dim, fontSize = 9.sp, maxLines = 1)
    }
}
