package com.xenon.vpn.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(prefs: Prefs, nav: NavController) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(modifier = Modifier.fillMaxSize().background(XenonTheme.Bg).padding(26.dp)) {
        Text("สร้างบัญชีใหม่", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, modifier = Modifier.padding(top = 28.dp))
        Text("สมัคร XENON VPN เพื่อใช้งานเซิร์ฟเวอร์พรีเมียม", color = XenonTheme.Dim, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("ชื่อผู้ใช้ a-z 0-9 _.- 3-24 ตัว") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = XenonTheme.Cyan))
        OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("รหัสผ่าน อย่างน้อย 6 ตัว") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = confirm, onValueChange = { confirm = it }, label = { Text("ยืนยันรหัสผ่าน") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = code, onValueChange = { code = it.filter { c -> c.isDigit() }.take(6) }, label = { Text("รหัสกู้คืน 6 หลัก") }, modifier = Modifier.fillMaxWidth())
        if (err.isNotEmpty()) Text(err, color = Color(0xFFFF7A8A), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            if (pass != confirm) { err = "รหัสผ่านไม่ตรงกัน"; return@Button }
            if (!Regex("""^\d{6}$""").matches(code)) { err = "รหัสกู้คืนต้องเป็นตัวเลข 6 หลัก"; return@Button }
            loading = true; scope.launch {
                try {
                    val j = Api.register(user.trim(), pass, confirm, code)
                    val token = j.getString("token"); prefs.saveToken(token); prefs.saveUserJson(j.getJSONObject("user").toString())
                    nav.navigate("home") { popUpTo("register") { inclusive = true } }
                } catch (e: Exception) { err = e.message ?: "สมัครไม่สำเร็จ" } finally { loading = false }
            }
        }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp), enabled = !loading) {
            Text(if (loading) "กำลังสมัคร..." else "สมัครสมาชิก", fontWeight = FontWeight.ExtraBold)
        }
        TextButton(onClick = { nav.popBackStack() }) { Text("มีบัญชีแล้ว? เข้าสู่ระบบ", color = XenonTheme.Cyan) }
    }
}
