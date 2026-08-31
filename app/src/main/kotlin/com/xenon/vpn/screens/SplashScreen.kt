package com.xenon.vpn.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xenon.vpn.R
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.XenonTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(prefs: Prefs, onDone: (String) -> Unit) {
    var animationStarted by remember { mutableStateOf(false) }
    var currentStatusText by remember { mutableStateOf("กำลังเริ่มต้นระบบความปลอดภัย...") }

    // Sequential timing sequence
    LaunchedEffect(Unit) {
        animationStarted = true
        val token = prefs.getToken()

        delay(400)
        currentStatusText = "🔐 เริ่มต้นอุโมงค์นิรภัยระดับทหาร..."
        delay(700)
        currentStatusText = "🛡️ ตรวจสอบโครงข่ายความปลอดภัย WireGuard..."
        delay(700)
        currentStatusText = "⚡ ระบบพร้อมเชื่อมต่อความเร็วสูงสุด..."
        delay(600)

        if (!token.isNullOrBlank()) {
            onDone("home")
        } else {
            onDone("login")
        }
    }

    // Infinite ambient animations
    val infiniteTransition = rememberInfiniteTransition(label = "splash_infinite")

    val outerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "outerRot"
    )

    val innerRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "innerRot"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulseScale"
    )

    val glowIntensity by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowIntensity"
    )

    // Entrance transitions
    val logoScale by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "logoAlpha"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(900, delayMillis = 300, easing = FastOutSlowInEasing),
        label = "contentAlpha"
    )

    val progressBarWidth by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0.05f,
        animationSpec = tween(2200, easing = FastOutSlowInEasing),
        label = "progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1E1E1E),
                        Color(0xFF121212),
                        Color(0xFF0A0A0A)
                    ),
                    radius = 1200f
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Futuristic Cyber Background Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerOffset = Offset(size.width / 2f, size.height / 2f - 60f)

            // Ambient background radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x22FFFFFF).copy(alpha = glowIntensity * 0.2f),
                        Color(0x11FFFFFF).copy(alpha = glowIntensity * 0.1f),
                        Color.Transparent
                    ),
                    center = centerOffset,
                    radius = 280.dp.toPx()
                ),
                center = centerOffset,
                radius = 280.dp.toPx()
            )

            // Outer Dashed Orbit Ring
            drawCircle(
                color = Color(0x33FFFFFF),
                center = centerOffset,
                radius = 110.dp.toPx(),
                style = Stroke(
                    width = 1.8.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), outerRotation)
                )
            )

            // Inner Segmented Orbit Ring
            drawCircle(
                color = Color(0x26FFFFFF),
                center = centerOffset,
                radius = 85.dp.toPx(),
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(35f, 25f), innerRotation)
                )
            )
        }

        // Main Center Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            // Animated Emblem Container
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .scale(logoScale * pulseScale)
                    .alpha(logoAlpha),
                contentAlignment = Alignment.Center
            ) {
                // Outer Orbit
                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .rotate(outerRotation)
                        .clip(CircleShape)
                        .border(
                            1.5.dp,
                            Brush.sweepGradient(
                                listOf(
                                    Color(0x00FFFFFF),
                                    Color(0xAAFFFFFF),
                                    Color(0x00FFFFFF),
                                    Color(0x66FFFFFF),
                                    Color(0x00FFFFFF)
                                )
                            ),
                            CircleShape
                        )
                )

                // 3D Glass Shield Icon Card
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .shadow(
                            elevation = 24.dp,
                            shape = RoundedCornerShape(28.dp),
                            spotColor = Color(0x66000000),
                            ambientColor = Color(0x40000000)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF262626),
                                    Color(0xFF141414)
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color(0x80FFFFFF),
                                    Color(0x33FFFFFF),
                                    Color(0x1AFFFFFF)
                                )
                            ),
                            shape = RoundedCornerShape(28.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_xenon_logo),
                        contentDescription = "Xenon VPN Icon",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(Modifier.height(36.dp))

            // Branding & Typography with Staggered Fade
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(contentAlpha)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "XENON",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 36.sp,
                        letterSpacing = 7.sp
                    )
                }

                Spacer(Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0x22FFFFFF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x40FFFFFF))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ULTRA SECURE VPN PROXY",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 2.5.sp
                        )
                    }
                }

                Spacer(Modifier.height(48.dp))

                // High-tech Loading Progress Line
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF262626))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressBarWidth)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF71717A),
                                        Color(0xFFE4E4E7),
                                        Color(0xFFFFFFFF)
                                    )
                                )
                            )
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Dynamic Status Text
                Text(
                    text = currentStatusText,
                    color = Color(0xFFA1A1AA),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Bottom Footer Version
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .alpha(contentAlpha)
        ) {
            Text(
                text = "v2.5.0 • WireGuard Protocol Enabled",
                color = Color(0x668E9BAE),
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
        }
    }
}
