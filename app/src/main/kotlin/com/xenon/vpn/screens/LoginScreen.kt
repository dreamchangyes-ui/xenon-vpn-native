package com.xenon.vpn.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.R
import com.xenon.vpn.data.Api
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.XenonTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LoginScreen(prefs: Prefs, nav: NavController) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showWelcome by remember { mutableStateOf(false) }
    var welcomeUsername by remember { mutableStateOf("") }
    var showBanned by remember { mutableStateOf(false) }
    var bannedReason by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = XenonTheme.Bg,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Section: Language indicator & App Logo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Subtle Language / Region Header
                    Row(
                        modifier = Modifier.padding(bottom = 28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ภาษาไทย",
                            color = XenonTheme.Dim,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Select Language",
                            tint = XenonTheme.Dim,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Clean Modern App Icon & Branding
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .shadow(12.dp, RoundedCornerShape(22.dp), spotColor = Color(0x40000000))
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_xenon_logo),
                            contentDescription = "Xenon VPN Logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Xenon VPN",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(Modifier.height(32.dp))

                    // Input Fields Section
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = user,
                            onValueChange = {
                                user = it
                                if (err.isNotEmpty()) err = ""
                            },
                            placeholder = {
                                Text("ชื่อผู้ใช้ หรือ อีเมล", color = XenonTheme.Dim)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_username_field"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = XenonTheme.Border,
                                focusedContainerColor = XenonTheme.Card,
                                unfocusedContainerColor = XenonTheme.Card,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = pass,
                            onValueChange = {
                                pass = it
                                if (err.isNotEmpty()) err = ""
                            },
                            placeholder = {
                                Text("รหัสผ่าน", color = XenonTheme.Dim)
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPass = !showPass }) {
                                    Icon(
                                        imageVector = if (showPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showPass) "ซ่อนรหัสผ่าน" else "แสดงรหัสผ่าน",
                                        tint = XenonTheme.Dim
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_field"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = XenonTheme.Border,
                                focusedContainerColor = XenonTheme.Card,
                                unfocusedContainerColor = XenonTheme.Card,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        // Error Alert Banner
                        AnimatedVisibility(
                            visible = err.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0x26FF3366),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x66FF3366)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = Color(0xFFFF5277),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = err,
                                        color = Color(0xFFFF8DA1),
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Primary Login Button
                        Button(
                            onClick = {
                                if (user.isBlank() || pass.isBlank()) {
                                    err = "กรุณากรอกชื่อผู้ใช้และรหัสผ่าน"
                                    return@Button
                                }
                                loading = true
                                err = ""
                                focusManager.clearFocus()
                                scope.launch {
                                    try {
                                        val j = Api.login(user.trim(), pass)
                                        val token = j.getString("token")
                                        val userObj = j.getJSONObject("user")
                                        
                                        val isBanned = userObj.optString("status") == "banned" || 
                                                       userObj.optString("status") == "suspended" || 
                                                       userObj.optBoolean("banned", false) || 
                                                       userObj.optBoolean("isBanned", false) ||
                                                       userObj.optInt("banned", 0) == 1
                                                       
                                        if (isBanned) {
                                            bannedReason = userObj.optString("banReason", "บัญชีนี้ถูกระงับการใช้งานเนื่องจากละเมิดนโยบาย")
                                            showBanned = true
                                            loading = false
                                        } else {
                                            prefs.saveToken(token)
                                            prefs.saveUserJson(userObj.toString())
                                            welcomeUsername = userObj.optString("username", user.trim())
                                            showWelcome = true
                                        }
                                    } catch (e: Exception) {
                                        val errorMsg = e.message ?: "ชื่อผู้ใช้หรือรหัสผ่านไม่ถูกต้อง"
                                        val isBannedError = errorMsg.contains("ban", ignoreCase = true) || 
                                                            errorMsg.contains("แบน") || 
                                                            errorMsg.contains("ระงับ") ||
                                                            errorMsg.contains("suspend", ignoreCase = true)
                                        if (isBannedError) {
                                            bannedReason = errorMsg
                                            showBanned = true
                                        } else {
                                            err = errorMsg
                                        }
                                        loading = false
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("login_button"),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            enabled = !loading && !showWelcome
                        ) {
                            if (loading && !showWelcome) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.Black,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "เข้าสู่ระบบ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Forgot Password / Help Link
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { nav.navigate("recovery") }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "ลืมรหัสผ่านใช่หรือไม่?",
                                color = Color(0xFFD4D4D8),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Bottom Section: Create Account & Footer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Divider or OR
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = XenonTheme.Border
                        )
                        Text(
                            text = "หรือ",
                            color = XenonTheme.Dim,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = XenonTheme.Border
                        )
                    }

                    // Professional "Create new account" button (monochrome outlined button at bottom)
                    OutlinedButton(
                        onClick = { nav.navigate("register") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("register_button"),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF52525B)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        enabled = !showWelcome
                    ) {
                        Text(
                            text = "สร้างบัญชีใหม่",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Professional Footer
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = XenonTheme.Dim.copy(alpha = 0.6f),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Xenon Security Network • v1.0",
                            color = XenonTheme.Dim.copy(alpha = 0.6f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Welcome Celebration Animation Overlay
        AnimatedVisibility(
            visible = showWelcome,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            WelcomeLoginOverlay(
                username = welcomeUsername,
                onFinished = {
                    nav.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // Banned Overlay
        AnimatedVisibility(
            visible = showBanned,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            BannedLoginOverlay(
                reason = bannedReason,
                onDismiss = { showBanned = false }
            )
        }
    }

    // Help Dialog for account recovery
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = {
                Text(
                    text = "กู้คืนบัญชีผู้ใช้",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "หากคุณลืมรหัสผ่าน สามารถใช้รหัสกู้คืน 6 หลักที่ได้รับตอนสมัครสมาชิก หรือติดต่อผู้ดูแลระบบเพื่อรีเซ็ตรหัสผ่าน",
                    color = XenonTheme.Text,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("ตกลง", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = XenonTheme.CardStrong,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

/**
 * Animated Welcome Screen Overlay with celebration burst, halo orbits, and smooth progress transition
 */
@Composable
fun WelcomeLoginOverlay(
    username: String,
    onFinished: () -> Unit
) {
    val scaleAnim = remember { Animatable(0.3f) }
    val alphaAnim = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "welcome_orbit")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    LaunchedEffect(Unit) {
        // Start entrance animations
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(400)
            )
        }
        launch {
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(1600, easing = FastOutSlowInEasing)
            )
        }
        delay(1800)
        onFinished()
    }

    val greenColor = XenonTheme.Green
    val isDark = XenonTheme.colors.isDark

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xF209090B) else Color(0xE60F172A))
            .clickable(enabled = false) {}, // Scrim interceptor
        contentAlignment = Alignment.Center
    ) {
        // Animated Canvas for particle burst and rotating rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer dashed rotating orbit
            drawCircle(
                color = Color(0x33FFFFFF),
                radius = 120.dp.toPx(),
                center = center,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 20f), rotation)
                )
            )

            // Expanding celebratory particles
            val particleCount = 12
            val radiusDistance = (75.dp + (45.dp * progressAnim.value)).toPx()
            for (i in 0 until particleCount) {
                val angle = (i * (360f / particleCount) + (rotation * 0.5f)) * (Math.PI / 180f)
                val px = center.x + (radiusDistance * cos(angle)).toFloat()
                val py = center.y + (radiusDistance * sin(angle)).toFloat()
                val particleAlpha = (1f - progressAnim.value).coerceIn(0f, 1f) * 0.8f

                drawCircle(
                    color = if (i % 2 == 0) Color.White.copy(alpha = particleAlpha) else greenColor.copy(alpha = particleAlpha),
                    radius = (2.5f + (i % 3)),
                    center = Offset(px, py)
                )
            }
        }

        // Central Welcome Content Card
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value)
                .padding(32.dp)
        ) {
            // Animated Avatar Container with glowing rings
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .scale(pulseScale),
                contentAlignment = Alignment.Center
            ) {
                // Glow Backdrop
                Box(
                    modifier = Modifier
                        .size(105.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0x40FFFFFF), Color.Transparent)
                            )
                        )
                )

                // Avatar Box
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF18181B),
                    border = androidx.compose.foundation.BorderStroke(
                        2.dp,
                        Brush.linearGradient(
                            listOf(Color.White, Color(0xFF52525B))
                        )
                    ),
                    modifier = Modifier
                        .size(86.dp)
                        .shadow(16.dp, CircleShape, spotColor = Color(0x80000000))
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (username.isNotBlank()) {
                            Text(
                                text = username.take(1).uppercase(),
                                color = Color.White,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                }

                // Checkmark Floating Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-4).dp, y = (-4).dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(XenonTheme.Green)
                        .border(2.dp, Color(0xFF09090B), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Success",
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Welcome Text
            Text(
                text = "ยินดีต้อนรับกลับมา!",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp
            )

            Spacer(Modifier.height(6.dp))

            // User identity badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0x33FFFFFF),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x40FFFFFF))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AlternateEmail,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (username.isNotBlank()) username else "User",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "VIP PRO",
                        color = XenonTheme.Green,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "กำลังเริ่มต้นการเข้ารหัสความปลอดภัย...",
                color = Color(0xFFA1A1AA),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            // Smooth Progress Indicator
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF27272A))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progressAnim.value)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF71717A), Color.White)
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun BannedLoginOverlay(
    reason: String,
    onDismiss: () -> Unit
) {
    val scaleAnim = remember { Animatable(0.3f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(400)
            )
        }
    }

    val isDark = XenonTheme.colors.isDark

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xF209090B) else Color(0xE60F172A))
            .clickable(enabled = false) {}, 
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value)
                .padding(32.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF3F0000),
                border = androidx.compose.foundation.BorderStroke(2.dp, XenonTheme.Red),
                modifier = Modifier
                    .size(100.dp)
                    .shadow(16.dp, CircleShape, spotColor = XenonTheme.Red)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = "Banned",
                        tint = XenonTheme.Red,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "บัญชีถูกระงับการใช้งาน",
                color = XenonTheme.Red,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = reason,
                color = Color(0xFFA1A1AA),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = XenonTheme.Red,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth(0.6f).height(48.dp)
            ) {
                Text("ตกลง", fontWeight = FontWeight.Bold)
            }
        }
    }
}
