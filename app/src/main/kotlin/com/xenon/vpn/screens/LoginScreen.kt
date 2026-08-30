package com.xenon.vpn.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.data.Api
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.XenonTheme
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(prefs: Prefs, nav: NavController) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(modifier = Modifier.fillMaxSize().background(XenonTheme.Bg).padding(26.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text("XENON", color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp, letterSpacing = 2.5.sp); Text("V P N", color = Color(0xFF7FB8EE), fontSize = 9.sp, letterSpacing = 6.sp) }
            Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0x33FBBF24)).border(1.dp, Color(0xFFFBBF24).copy(0.45f), RoundedCornerShape(20.dp)).padding(horizontal = 13.dp, vertical = 7.dp)) { Text("PRO", color = XenonTheme.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) }
        }
        Spacer(Modifier.height(26.dp))
        Box(modifier = Modifier.size(76.dp).clip(RoundedCornerShape(22.dp)).background(XenonTheme.Cyan.copy(0.18f)).border(1.dp, XenonTheme.Cyan.copy(0.4f), RoundedCornerShape(22.dp)))
        Text("ยินดีต้อนรับกลับ", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, modifier = Modifier.padding(top = 18.dp))
        Text("เข้าสู่ระบบเพื่อใช้งาน XENON VPN และปลดล็อกความเร็วระดับพรีเมียม", color = XenonTheme.Dim, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        Text("ชื่อผู้ใช้", color = XenonTheme.Dim, fontSize = 12.sp)
        OutlinedTextField(value = user, onValueChange = { user = it }, placeholder = { Text("ชื่อผู้ใช้ของคุณ") }, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(XenonTheme.Card), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = XenonTheme.Cyan, unfocusedBorderColor = XenonTheme.Border))
        Spacer(Modifier.height(12.dp))
        Text("รหัสผ่าน", color = XenonTheme.Dim, fontSize = 12.sp)
        OutlinedTextField(value = pass, onValueChange = { pass = it }, placeholder = { Text("รหัสผ่านของคุณ") }, visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), trailingIcon = { TextButton(onClick = { showPass = !showPass }) { Text(if (showPass) "ซ่อน" else "ดู") } }, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(XenonTheme.Card), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = XenonTheme.Cyan, unfocusedBorderColor = XenonTheme.Border))
        if (err.isNotEmpty()) Text(err, color = Color(0xFFFF7A8A), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            if (user.isBlank() || pass.isBlank()) { err = "กรุณากรอกชื่อผู้ใช้และรหัสผ่าน"; return@Button }
            loading = true; scope.launch {
                try {
                    val j = Api.login(user.trim(), pass)
                    val token = j.getString("token")
                    prefs.saveToken(token); prefs.saveUserJson(j.getJSONObject("user").toString())
                    nav.navigate("home") { popUpTo("login") { inclusive = true } }
                } catch (e: Exception) { err = e.message ?: "เข้าสู่ระบบไม่สำเร็จ" } finally { loading = false }
            }
        }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = XenonTheme.Cyan, contentColor = Color(0xFF04232B)), enabled = !loading) {
            Text(if (loading) "กำลังเข้าสู่ระบบ..." else "เข้าสู่ระบบ", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = { nav.navigate("register") }) { Text("สมัครสมาชิก", color = XenonTheme.Cyan) }
        Spacer(Modifier.weight(1f))
        Text("หลังบ้าน: ${Api.BASE}", color = XenonTheme.Dim, fontSize = 11.sp)
    }
}
