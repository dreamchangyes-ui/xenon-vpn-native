package com.xenon.vpn.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.data.Api
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.XenonTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class RecoveryStep {
    SEARCH_USER,
    ENTER_CODE_AND_RESET
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecoveryScreen(prefs: Prefs, nav: NavController) {
    var step by remember { mutableStateOf(RecoveryStep.SEARCH_USER) }
    var searchUser by remember { mutableStateOf("") }
    var foundUsername by remember { mutableStateOf<String?>(null) }
    
    // Step 2 inputs
    var code by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    var err by remember { mutableStateOf("") }
    var successMsg by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = XenonTheme.Bg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (step == RecoveryStep.SEARCH_USER) "ค้นหาบัญชีของคุณ" else "กู้คืนบัญชีผู้ใช้",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (step == RecoveryStep.ENTER_CODE_AND_RESET) {
                            step = RecoveryStep.SEARCH_USER
                            err = ""
                        } else {
                            nav.popBackStack()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ย้อนกลับ",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = XenonTheme.Bg
                )
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // STEP 1: SEARCH USER
                AnimatedVisibility(
                    visible = step == RecoveryStep.SEARCH_USER,
                    enter = fadeIn() + slideInHorizontally(),
                    exit = fadeOut() + slideOutHorizontally()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "ค้นหาบัญชีผู้ใช้",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ใส่ชื่อผู้ใช้ที่ต้องการกู้คืนเพื่อค้นหาบัญชีของคุณในระบบ",
                            color = XenonTheme.Dim,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                        )

                        // Search Input Field
                        OutlinedTextField(
                            value = searchUser,
                            onValueChange = {
                                searchUser = it
                                if (err.isNotEmpty()) err = ""
                                if (foundUsername != null) foundUsername = null
                            },
                            placeholder = { Text("ใส่ชื่อผู้ใช้ที่ต้องการกู้", color = XenonTheme.Dim) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.PersonSearch,
                                    contentDescription = "Search",
                                    tint = if (searchUser.isNotEmpty()) Color.White else XenonTheme.Dim
                                )
                            },
                            trailingIcon = {
                                if (searchUser.isNotEmpty()) {
                                    IconButton(onClick = {
                                        searchUser = ""
                                        foundUsername = null
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear",
                                            tint = XenonTheme.Dim
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    if (searchUser.isNotBlank()) {
                                        loading = true
                                        err = ""
                                        scope.launch {
                                            try {
                                                Api.findUser(searchUser.trim())
                                                foundUsername = searchUser.trim()
                                            } catch (e: Exception) {
                                                err = e.message ?: "ไม่พบบัญชีผู้ใช้นี้ในระบบ"
                                                foundUsername = null
                                            } finally {
                                                loading = false
                                            }
                                        }
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recovery_search_user_field"),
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

                        Spacer(Modifier.height(14.dp))

                        // Search Button
                        Button(
                            onClick = {
                                if (searchUser.isBlank()) {
                                    err = "กรุณากรอกชื่อผู้ใช้ที่ต้องการค้นหา"
                                    return@Button
                                }
                                loading = true
                                err = ""
                                focusManager.clearFocus()
                                scope.launch {
                                    try {
                                        Api.findUser(searchUser.trim())
                                        foundUsername = searchUser.trim()
                                    } catch (e: Exception) {
                                        err = e.message ?: "ไม่พบบัญชีผู้ใช้นี้ในระบบ"
                                        foundUsername = null
                                    } finally {
                                        loading = false
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("recovery_search_button"),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            enabled = !loading
                        ) {
                            if (loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.Black,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "ค้นหา",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        // Found Account Card Result
                        AnimatedVisibility(
                            visible = foundUsername != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            foundUsername?.let { username ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 24.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = XenonTheme.CardStrong),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x40FFFFFF))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(0xFF3F3F46), Color(0xFF18181B))
                                                    )
                                                )
                                                .border(1.dp, Color(0x40FFFFFF), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = username.take(1).uppercase(),
                                                color = Color.White,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(Modifier.height(10.dp))

                                        Text(
                                            text = username,
                                            color = Color.White,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = XenonTheme.Green,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "พบบัญชีในระบบ พร้อมกู้คืน",
                                                color = XenonTheme.Green,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        // Recover Button (กู้บัญชี)
                                        Button(
                                            onClick = {
                                                err = ""
                                                step = RecoveryStep.ENTER_CODE_AND_RESET
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("recover_account_button"),
                                            shape = RoundedCornerShape(24.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color.White,
                                                contentColor = Color.Black
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LockReset,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = "กู้บัญชี",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // STEP 2: ENTER 6-DIGIT CODE & RESET PASSWORD
                AnimatedVisibility(
                    visible = step == RecoveryStep.ENTER_CODE_AND_RESET,
                    enter = fadeIn() + slideInHorizontally(),
                    exit = fadeOut() + slideOutHorizontally()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "ยืนยันรหัสกู้คืน 6 หลัก",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "กรอกรหัสความปลอดภัย 6 หลักที่คุณได้รับตอนสมัครสมาชิกสำหรับบัญชี ${foundUsername ?: searchUser}",
                            color = XenonTheme.Dim,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                        )

                        // 6-digit Recovery Code Field
                        OutlinedTextField(
                            value = code,
                            onValueChange = {
                                code = it.filter { c -> c.isDigit() }.take(6)
                                if (err.isNotEmpty()) err = ""
                            },
                            placeholder = { Text("รหัสกู้คืน 6 หลัก (เช่น 123456)", color = XenonTheme.Dim) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Pin,
                                    contentDescription = "Code",
                                    tint = if (code.length == 6) XenonTheme.Green else if (code.isNotEmpty()) Color.White else XenonTheme.Dim
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recovery_code_input_field"),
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

                        Spacer(Modifier.height(14.dp))

                        // New Password Field
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                if (err.isNotEmpty()) err = ""
                            },
                            placeholder = { Text("รหัสผ่านใหม่ (อย่างน้อย 6 ตัวอักษร)", color = XenonTheme.Dim) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "New Password",
                                    tint = if (newPassword.isNotEmpty()) Color.White else XenonTheme.Dim
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPass = !showPass }) {
                                    Icon(
                                        imageVector = if (showPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        tint = XenonTheme.Dim
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recovery_new_password_field"),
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

                        Spacer(Modifier.height(14.dp))

                        // Confirm New Password Field
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                if (err.isNotEmpty()) err = ""
                            },
                            placeholder = { Text("ยืนยันรหัสผ่านใหม่อีกครั้ง", color = XenonTheme.Dim) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.LockReset,
                                    contentDescription = "Confirm New Password",
                                    tint = if (confirmPassword.isNotEmpty()) Color.White else XenonTheme.Dim
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showConfirm = !showConfirm }) {
                                    Icon(
                                        imageVector = if (showConfirm) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        tint = XenonTheme.Dim
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recovery_confirm_password_field"),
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

                        Spacer(Modifier.height(18.dp))

                        // Submit Button
                        Button(
                            onClick = {
                                val targetUser = foundUsername ?: searchUser
                                if (targetUser.isBlank() || code.isBlank() || newPassword.isBlank()) {
                                    err = "กรุณากรอกข้อมูลให้ครบถ้วน"
                                    return@Button
                                }
                                if (code.length != 6) {
                                    err = "รหัสกู้คืนต้องเป็นตัวเลข 6 หลัก"
                                    return@Button
                                }
                                if (newPassword.length < 6) {
                                    err = "รหัสผ่านใหม่ต้องมีความยาวอย่างน้อย 6 ตัวอักษร"
                                    return@Button
                                }
                                if (newPassword != confirmPassword) {
                                    err = "รหัสผ่านใหม่และยืนยันรหัสผ่านไม่ตรงกัน"
                                    return@Button
                                }
                                loading = true
                                err = ""
                                focusManager.clearFocus()
                                scope.launch {
                                    try {
                                        val j = Api.recoverPassword(targetUser.trim(), code, newPassword)
                                        successMsg = "กู้คืนรหัสผ่านสำเร็จ กำลังเข้าสู่ระบบ..."
                                        val token = j.optString("token")
                                        if (token.isNotEmpty()) {
                                            prefs.saveToken(token)
                                            j.optJSONObject("user")?.let { u ->
                                                prefs.saveUserJson(u.toString())
                                            }
                                            delay(1000)
                                            nav.navigate("home") {
                                                popUpTo("login") { inclusive = true }
                                            }
                                        } else {
                                            delay(1200)
                                            nav.popBackStack()
                                        }
                                    } catch (e: Exception) {
                                        err = e.message ?: "กู้คืนรหัสผ่านไม่สำเร็จ กรุณาตรวจสอบรหัส 6 หลัก"
                                    } finally {
                                        loading = false
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("submit_recovery_button"),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            enabled = !loading
                        ) {
                            if (loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.Black,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "ตั้งรหัสผ่านใหม่และเข้าสู่ระบบ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                // Error Message Alert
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
                            .padding(top = 16.dp)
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

                // Success Message Alert
                AnimatedVisibility(
                    visible = successMsg.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0x22FFFFFF),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x40FFFFFF)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = successMsg,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Bottom Navigation to Login
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedButton(
                    onClick = { nav.popBackStack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF52525B)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "ยกเลิก / กลับไปหน้าเข้าสู่ระบบ",
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
