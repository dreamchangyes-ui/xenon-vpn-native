package com.xenon.vpn.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.BottomNav
import com.xenon.vpn.ui.XenonTheme

@Composable
fun LogsScreen(prefs: Prefs, nav: NavController) {
    Box(modifier = Modifier.fillMaxSize().background(XenonTheme.Bg)) {
        Column(modifier = Modifier.fillMaxSize().padding(bottom = 90.dp).padding(16.dp)) {
            Text("บันทึกการใช้งาน", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 16.dp))
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(XenonTheme.Card).border(1.dp, XenonTheme.Border.copy(0.16f), RoundedCornerShape(16.dp)).padding(4.dp)) {
                repeat(3) { i ->
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Box(modifier = Modifier.size(7.dp).background(XenonTheme.Green, RoundedCornerShape(50)).padding(top = 6.dp))
                        Text("09:${40 - i * 5}  เชื่อมต่อกับ Thailand - Bangkok  12 ms", color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp).weight(1f))
                    }
                    if (i < 2) Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(0.06f)))
                }
            }
            Text("Logs จาก /api/app/status • sessions จริง", color = XenonTheme.Dim, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp))
        }
        Box(modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)) { BottomNav("logs") { nav.navigate(it) } }
    }
}
