package com.xenon.vpn.screens

import android.content.Intent
import android.net.VpnService
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.R
import com.xenon.vpn.data.Api
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.BottomNav
import com.xenon.vpn.ui.LiveTrafficChartCard
import com.xenon.vpn.ui.VpnRealTimeStatusIndicator
import com.xenon.vpn.ui.XenonTheme
import com.xenon.vpn.vpn.XenonVpnService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale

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
    var checkingPing by remember { mutableStateOf(false) }

    // Live Speed & History for Real-Time Traffic Graph
    var downSpeedBps by remember { mutableStateOf(0L) }
    var upSpeedBps by remember { mutableStateOf(0L) }
    var downHistory by remember { mutableStateOf(List(16) { 0f }) }
    var upHistory by remember { mutableStateOf(List(16) { 0f }) }

    // Fetch Servers and Saved Selection
    LaunchedEffect(Unit) {
        try {
            val token = prefs.getToken() ?: return@LaunchedEffect
            val j = Api.listServers(token)
            val arr = j.getJSONArray("servers")
            val list = (0 until arr.length()).map { arr.getJSONObject(it) }
            servers = list
            val saved = prefs.getSelectedServer()
            selected = list.find { it.optString("id") == saved } ?: list.firstOrNull()
        } catch (e: Exception) {
            err = e.message ?: ""
        }
    }

    // Fetch Public IP
    LaunchedEffect(status) {
        try {
            publicIp = withContext(Dispatchers.IO) {
                val c = OkHttpClient()
                val r = c.newCall(Request.Builder().url("https://api.ipify.org?format=json").build()).execute()
                val txt = r.body?.string() ?: ""
                r.close()
                try {
                    JSONObject(txt).optString("ip", "--")
                } catch (_: Exception) {
                    txt.take(15).ifBlank { "--" }
                }
            }
        } catch (_: Exception) {
            publicIp = "--"
        }
    }

    // Real-time VPN Service Status & Telemetry
    LaunchedEffect(Unit) {
        launch {
            XenonVpnService.statusFlow.collect { newStatus ->
                status = newStatus
            }
        }
        var lastRx = XenonVpnService.rxBytes.get()
        var lastTx = XenonVpnService.txBytes.get()
        while (true) {
            status = XenonVpnService.currentStatus
            val curRx = XenonVpnService.rxBytes.get()
            val curTx = XenonVpnService.txBytes.get()
            rx = curRx
            tx = curTx
            dur = if (XenonVpnService.startTimeMs > 0 && status == "CONNECTED") {
                (System.currentTimeMillis() - XenonVpnService.startTimeMs) / 1000
            } else {
                0
            }

            // Calculate instantaneous speeds per second
            val speedRx = (curRx - lastRx).coerceAtLeast(0L)
            val speedTx = (curTx - lastTx).coerceAtLeast(0L)
            lastRx = curRx
            lastTx = curTx

            if (status == "CONNECTED") {
                downSpeedBps = speedRx
                upSpeedBps = speedTx
                downHistory = (downHistory.drop(1) + (speedRx / 1024f).coerceAtLeast(0.5f))
                upHistory = (upHistory.drop(1) + (speedTx / 1024f).coerceAtLeast(0.5f))
            } else {
                downSpeedBps = 0L
                upSpeedBps = 0L
                downHistory = (downHistory.drop(1) + 0f)
                upHistory = (upHistory.drop(1) + 0f)
            }

            delay(1000)
        }
    }

    // Measure Ping Real-Time
    LaunchedEffect(selected) {
        val s = selected ?: return@LaunchedEffect
        checkingPing = true
        ping = "-- ms"
        val host = s.optString("host", "")
        if (host.isEmpty()) {
            checkingPing = false
            return@LaunchedEffect
        }
        withContext(Dispatchers.IO) {
            while (true) {
                try {
                    val p = Runtime.getRuntime().exec(arrayOf("ping", "-c", "1", "-w", "1", host))
                    p.waitFor()
                    val reader = java.io.BufferedReader(java.io.InputStreamReader(p.inputStream))
                    var timeMs: String? = null
                    var line: String? = reader.readLine()
                    while (line != null) {
                        val match = Regex("time=([0-9.]+)").find(line)
                        if (match != null) {
                            timeMs = match.groupValues[1]
                            break
                        }
                        line = reader.readLine()
                    }
                    ping = if (timeMs != null) "${timeMs.toFloat().toInt()} ms" else "Timeout"
                } catch (e: Exception) {
                    ping = "Err"
                }
                checkingPing = false
                kotlinx.coroutines.delay(2000)
            }
        }
    }

    val isConnected = status == "CONNECTED"
    val isConnecting = status == "CONNECTING"

    // Pulse Animation for Connect Button
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isConnected || isConnecting) 1.08f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = if (isConnected) 0.5f else 0.2f,
        targetValue = if (isConnected) 0.05f else 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Scaffold(
        containerColor = XenonTheme.Bg,
        bottomBar = {
            BottomNav("home") { nav.navigate(it) }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Brand & PRO Status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = Color(0x33000000))
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_xenon_logo),
                            contentDescription = "Logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "XENON VPN",
                            color = XenonTheme.Text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            letterSpacing = 0.5.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isConnected) XenonTheme.Green
                                        else if (isConnecting) XenonTheme.Gold
                                        else XenonTheme.Dim
                                    )
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isConnected) "Connected" else if (isConnecting) "Connecting" else "Disconnected",
                                color = if (isConnected) XenonTheme.Green else if (isConnecting) XenonTheme.Gold else XenonTheme.Dim,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }


            }

            Spacer(Modifier.height(14.dp))

            // Real-time Material 3 VPN Tunnel Status Indicator
            VpnRealTimeStatusIndicator(
                status = status,
                serverName = selected?.optString("name"),
                protocol = selected?.optString("mode", "v2ray"),
                ping = ping,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Spacer(Modifier.height(10.dp))

            // Main Connect Orb Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer Pulse Ring 1
                Box(
                    modifier = Modifier
                        .size(250.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            if (isConnected) XenonTheme.Green.copy(alpha = pulseAlpha)
                            else if (isConnecting) Color.White.copy(alpha = pulseAlpha)
                            else Color(0x1AFFFFFF)
                        )
                )

                // Outer Pulse Ring 2 (Radar Border)
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            brush = Brush.radialGradient(
                                listOf(
                                    if (isConnected) XenonTheme.Green.copy(alpha = 0.8f)
                                    else if (isConnecting) Color.White.copy(alpha = 0.8f)
                                    else Color(0x33FFFFFF),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Main Touch Power Button
                val buttonBrush = if (isConnected) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF10B981),
                            Color(0xFF047857),
                            Color(0xFF064E3B)
                        )
                    )
                } else if (isConnecting) {
                    Brush.linearGradient(listOf(Color(0xFF3F3F46), Color(0xFF27272A), Color(0xFF52525B)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF262626), Color(0xFF141414), Color(0xFF1F1F1F)))
                }

                val hours = dur / 3600
                val mins = (dur % 3600) / 60
                val secs = dur % 60
                val timeStr = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, mins, secs)

                Box(
                    modifier = Modifier
                        .size(185.dp)
                        .shadow(
                            elevation = if (isConnected) 20.dp else 10.dp,
                            shape = CircleShape,
                            spotColor = if (isConnected) XenonTheme.Green else Color(0x66000000)
                        )
                        .clip(CircleShape)
                        .background(buttonBrush)
                        .border(
                            width = 2.5.dp,
                            brush = Brush.verticalGradient(
                                if (isConnected) listOf(Color(0xFF6EE7B7), Color(0xFF059669))
                                else if (isConnecting) listOf(Color(0xFFE4E4E7), Color(0xFF71717A))
                                else listOf(Color(0xFF52525B), Color(0xFF27272A))
                            ),
                            shape = CircleShape
                        )
                        .clickable {
                            err = ""
                            if (isConnected) {
                                ctx.startService(Intent(ctx, XenonVpnService::class.java).apply {
                                    action = XenonVpnService.ACTION_DISCONNECT
                                })
                            } else {
                                val sel = selected
                                if (sel == null) {
                                    err = "กรุณาเลือกเซิร์ฟเวอร์ก่อนเชื่อมต่อ"
                                    return@clickable
                                }
                                val prep = VpnService.prepare(ctx)
                                if (prep != null) {
                                    try {
                                        ctx.startActivity(prep.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                                    } catch (_: Exception) {}
                                    err = "กรุณากดอนุญาต VPN ในหน้าต่างระบบแล้วกดเชื่อมต่ออีกครั้ง"
                                    return@clickable
                                }
                                scope.launch {
                                    val batterySaver = prefs.getBatterySaver()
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
                                        putExtra("batterySaver", batterySaver)
                                    }
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                        ctx.startForegroundService(intent)
                                    } else {
                                        ctx.startService(intent)
                                    }
                                }
                            }
                        }
                        .testTag("vpn_power_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isConnected) {
                        // Connected State with Prominent Center Timer Display
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Secured",
                                    tint = Color(0xFFA7F3D0),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Connected",
                                    color = Color(0xFFA7F3D0),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(Modifier.height(4.dp))

                            // Large Real-time Clock in Center of Orb
                            Text(
                                text = timeStr,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )

                            Spacer(Modifier.height(6.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0x33000000),
                                border = androidx.compose.foundation.BorderStroke(0.8.dp, Color(0x4DFFFFFF))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PowerSettingsNew,
                                        contentDescription = "Disconnect",
                                        tint = Color.White.copy(alpha = 0.9f),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = "แตะเพื่อตัด",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    } else {
                        // Disconnected / Connecting State
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.PowerSettingsNew,
                                contentDescription = "VPN Connect Power",
                                tint = if (isConnecting) Color.White else Color(0xFFA1A1AA),
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isConnecting) "Connecting" else "Disconnected",
                                color = if (isConnecting) Color.White else Color(0xFFD4D4D8),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Prominent Real-time Connection Duration Centerpiece Dashboard Card
            AnimatedVisibility(
                visible = isConnected,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val hours = dur / 3600
                val mins = (dur % 3600) / 60
                val secs = dur % 60
                val isBlink = (dur % 2L) == 0L

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = XenonTheme.CardStrong,
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.2.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                XenonTheme.Green.copy(alpha = 0.6f),
                                XenonTheme.BorderLight,
                                XenonTheme.Green.copy(alpha = 0.6f)
                            )
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .testTag("connection_duration_dashboard_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title Header with pulsing live indicator
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(XenonTheme.Green)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "ACTIVE SESSION DURATION",
                                    color = XenonTheme.Green,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0x3322C55E)
                            ) {
                                Text(
                                    text = "⚡ ENCRYPTED",
                                    color = Color(0xFF86EFAC),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Large Digital 3-Block Segmented Clock HUD (Hours : Minutes : Seconds)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Hours Block
                            TimeSegmentBlock(
                                value = String.format(Locale.getDefault(), "%02d", hours),
                                unit = "HRS"
                            )

                            Text(
                                text = ":",
                                color = if (isBlink) XenonTheme.Green else XenonTheme.Green.copy(alpha = 0.25f),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )

                            // Minutes Block
                            TimeSegmentBlock(
                                value = String.format(Locale.getDefault(), "%02d", mins),
                                unit = "MINS"
                            )

                            Text(
                                text = ":",
                                color = if (isBlink) XenonTheme.Green else XenonTheme.Green.copy(alpha = 0.25f),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )

                            // Seconds Block (Active Glow)
                            TimeSegmentBlock(
                                value = String.format(Locale.getDefault(), "%02d", secs),
                                unit = "SECS",
                                isHighlight = true
                            )
                        }
                    }
                }
            }

            // Error Message Alert
            AnimatedVisibility(visible = err.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0x26FF3366),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x66FF3366)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = Color(0xFFFF5277),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = err,
                            color = Color(0xFFFF8DA1),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Active Server Selector Card
            val sel = selected
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { nav.navigate("servers") }
                    .testTag("select_server_card"),
                shape = RoundedCornerShape(18.dp),
                color = XenonTheme.CardStrong,
                border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF222222)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sel?.optString("flag") ?: "🌐",
                            fontSize = 22.sp
                        )
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = sel?.optString("name") ?: "เลือกเซิร์ฟเวอร์",
                                color = XenonTheme.Text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (sel != null) {
                                val carrier = detectServerCarrier(sel, 0)
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = carrier.bgColor,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, carrier.borderColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SignalCellularAlt,
                                            contentDescription = null,
                                            tint = carrier.color,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Spacer(Modifier.width(2.dp))
                                        Text(
                                            text = carrier.shortName,
                                            color = carrier.color,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(
                                text = (sel?.optString("mode") ?: "WireGuard").uppercase(),
                                color = XenonTheme.Text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            val hostDisplay = if (sel != null) {
                                val h = sel.optString("host", "")
                                if (h.isNotEmpty()) h else sel.optString("server", "Auto Fast Node")
                            } else "Auto Fast Node"
                            Text(
                                text = " • $hostDisplay",
                                color = XenonTheme.Dim,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }

                    // Ping Latency Tag
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isConnected) XenonTheme.Green.copy(alpha = 0.15f) else XenonTheme.CardLight,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isConnected) XenonTheme.Green.copy(alpha = 0.4f) else XenonTheme.Border
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isConnected) XenonTheme.Green else XenonTheme.Dim)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = ping,
                                color = if (isConnected) XenonTheme.Green else XenonTheme.Text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Change Server",
                        tint = XenonTheme.Dim,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Real-Time Speed & Traffic Metrics (2 Columns)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Download
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = XenonTheme.Card,
                    border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (XenonTheme.colors.isDark) Color(0x22FFFFFF) else Color(0x1A0F172A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = "Download",
                                    tint = XenonTheme.Text,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ดาวน์โหลด",
                                color = XenonTheme.Dim,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = formatBytes(rx),
                            color = XenonTheme.Text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isConnected) "กำลังรับส่งข้อมูล..." else "รอการเชื่อมต่อ",
                            color = XenonTheme.Dim,
                            fontSize = 10.sp
                        )
                    }
                }

                // Upload
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = XenonTheme.Card,
                    border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x2222C55E)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = "Upload",
                                    tint = XenonTheme.Green,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "อัปโหลด",
                                color = XenonTheme.Dim,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = formatBytes(tx),
                            color = XenonTheme.Text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isConnected) "การเชื่อมต่อเสถียร" else "รอการเชื่อมต่อ",
                            color = XenonTheme.Dim,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.getDefault(), "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format(Locale.getDefault(), "%.2f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.getDefault(), "%.2f GB", gb)
}

@Composable
private fun TimeSegmentBlock(
    value: String,
    unit: String,
    isHighlight: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isHighlight) Color(0x3322C55E) else XenonTheme.Card,
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = if (isHighlight) XenonTheme.Green else XenonTheme.Border
            ),
            modifier = Modifier
                .width(62.dp)
                .height(48.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = value,
                    color = if (isHighlight) XenonTheme.Green else XenonTheme.Text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = unit,
            color = if (isHighlight) XenonTheme.Green else XenonTheme.Dim,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

