package com.xenon.vpn.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xenon.vpn.ui.XenonTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: (String) -> Unit) {
    var goLogin by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(2400)
        onDone("login") // จะเช็ค token ใน MainActivity จริง
    }
    val pulse by rememberInfiniteTransition().animateFloat(initialValue = 1f, targetValue = 1.06f, animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse))
    Box(modifier = Modifier.fillMaxSize().background(XenonTheme.Bg), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(132.dp), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.fillMaxSize().clip(CircleShape).border(1.dp, XenonTheme.Cyan.copy(0.35f), CircleShape))
                Box(modifier = Modifier.size(78.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Color(0xFF1B3A66), Color(0xFF070B16)))).border(2.dp, Color(0xFF73C3FF).copy(0.8f), CircleShape), contentAlignment = Alignment.Center) {
                    Text("X", color = Color(0xFFBFE4FF), fontWeight = FontWeight.Black, fontSize = 30.sp)
                }
            }
            Spacer(Modifier.height(28.dp))
            Text("XENON", color = Color.White, fontWeight = FontWeight.Black, fontSize = 40.sp, letterSpacing = 6.sp)
            Text("V P N", color = Color(0xFF7FB8EE), fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 11.sp)
            Spacer(Modifier.height(18.dp))
            Box(modifier = Modifier.width(160.dp).height(3.dp).clip(CircleShape).background(Color.White.copy(0.1f))) {
                Box(modifier = Modifier.fillMaxHeight().width(60.dp).background(XenonTheme.Cyan))
            }
        }
    }
}
