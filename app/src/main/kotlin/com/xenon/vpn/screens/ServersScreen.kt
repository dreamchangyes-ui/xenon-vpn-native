package com.xenon.vpn.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
fun ServersScreen(prefs: Prefs, nav: NavController) {
    var servers by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var err by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        selected = prefs.getSelectedServer()
        try {
            val token = prefs.getToken() ?: throw Exception("no token")
            val j = Api.listServers(token)
            val arr = j.getJSONArray("servers")
            servers = (0 until arr.length()).map { arr.getJSONObject(it) }
        } catch (e: Exception) { err = e.message ?: "" } finally { loading = false }
    }
    Box(modifier = Modifier.fillMaxSize().background(XenonTheme.Bg)) {
        Column(modifier = Modifier.fillMaxSize().padding(bottom = 90.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(XenonTheme.Card).clickable { nav.popBackStack() }, contentAlignment = Alignment.Center) { Text("‹", color = Color.White, fontSize = 22.sp) }
                Text("เซิร์ฟเวอร์", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.weight(1f).wrapContentWidth(Alignment.CenterHorizontally))
                Spacer(Modifier.width(36.dp))
            }
            if (loading) Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) { Text("กำลังโหลด...", color = XenonTheme.Dim) }
            if (err.isNotEmpty()) Text(err, color = Color(0xFFFF7A8A), modifier = Modifier.padding(16.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(servers) { s ->
                    val id = s.optString("id"); val isSel = id == selected
                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(if (isSel) XenonTheme.Cyan.copy(0.12f) else XenonTheme.Card).border(1.dp, if (isSel) XenonTheme.Cyan.copy(0.5f) else XenonTheme.Border.copy(0.16f), RoundedCornerShape(16.dp)).clickable {
                        scope.launch { prefs.setSelectedServer(id); nav.popBackStack() }
                    }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF18223A)), contentAlignment = Alignment.Center) { Text(s.optString("flag", "🌐"), fontSize = 20.sp) }
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(s.optString("name"), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text("${s.optString("host", s.optString("server", ""))} • ${s.optString("mode")}", color = XenonTheme.Dim, fontSize = 12.sp)
                        }
                        if (isSel) Text("✓", color = XenonTheme.Cyan, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
        Box(modifier = Modifier.align(Alignment.BottomCenter)) { BottomNav("servers") { nav.navigate(it) } }
    }
}
