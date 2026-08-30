package com.xenon.vpn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BottomNav(current: String, onNav: (String) -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(XenonTheme.CardStrong)
                .border(1.dp, XenonTheme.Border.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Bottom
        ) {
            NavItem("หน้าหลัก", Icons.Filled.Home, current == "home") { onNav("home") }
            NavItem("เซิร์ฟเวอร์", Icons.Filled.Language, current == "servers") { onNav("servers") }
            Box(modifier = Modifier.offset(y = (-16).dp).clip(CircleShape).background(Color(0xFF0A1120)).border(2.dp, XenonTheme.Cyan, CircleShape).size(50.dp).clickable { onNav("home") }, contentAlignment = Alignment.Center) {
                Text("X", color = XenonTheme.Cyan, fontWeight = FontWeight.Black, fontSize = 19.sp)
            }
            NavItem("บันทึก", Icons.Filled.Description, current == "logs") { onNav("logs") }
            NavItem("โปรไฟล์", Icons.Filled.Person, current == "profile") { onNav("profile") }
        }
    }
}

@Composable
private fun RowScope.NavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, active: Boolean, onClick: () -> Unit) {
    Column(modifier = Modifier.weight(1f).clickable { onClick() }.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = if (active) XenonTheme.Cyan else XenonTheme.Dim, modifier = Modifier.size(20.dp))
        Text(label, fontSize = 10.sp, color = if (active) XenonTheme.Cyan else XenonTheme.Dim, fontWeight = FontWeight.SemiBold)
    }
}
