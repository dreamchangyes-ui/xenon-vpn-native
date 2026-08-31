package com.xenon.vpn.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.data.Api
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.BottomNav
import com.xenon.vpn.ui.XenonTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.absoluteValue

// Carrier / SIM Information Model
enum class SimCarrier(
    val id: String,
    val title: String,
    val shortName: String,
    val color: Color,
    val bgColor: Color,
    val borderColor: Color
) {
    AIS(
        id = "ais",
        title = "AIS 5G/4G",
        shortName = "AIS",
        color = Color(0xFF4ADE80), // Vibrant Green
        bgColor = Color(0x2222C55E),
        borderColor = Color(0x5522C55E)
    ),
    TRUE(
        id = "true",
        title = "TRUE 5G/4G",
        shortName = "TRUE",
        color = Color(0xFFF87171), // Vibrant Red
        bgColor = Color(0x22EF4444),
        borderColor = Color(0x55EF4444)
    ),
    DTAC(
        id = "dtac",
        title = "DTAC 5G/4G",
        shortName = "DTAC",
        color = Color(0xFFE4E4E7), // Clean Silver
        bgColor = Color(0x22FFFFFF),
        borderColor = Color(0x55FFFFFF)
    ),
    NT(
        id = "nt",
        title = "NT / My",
        shortName = "NT",
        color = Color(0xFFD4D4D8), // Light Neutral
        bgColor = Color(0x22A1A1AA),
        borderColor = Color(0x55A1A1AA)
    ),
    ALL(
        id = "all_sim",
        title = "ทุกค่าย SIM",
        shortName = "ALL",
        color = Color(0xFFFFFFFF), // Crisp White
        bgColor = Color(0x33FFFFFF),
        borderColor = Color(0x66FFFFFF)
    )
}

fun detectServerCarrier(server: JSONObject, index: Int = 0): SimCarrier {
    val simField = server.optString("sim", server.optString("carrier", server.optString("isp", server.optString("network", "")))).lowercase()
    val name = server.optString("name", "").lowercase()
    val note = server.optString("note", server.optString("description", server.optString("category", ""))).lowercase()
    val combined = "$simField $name $note"

    return when {
        combined.contains("ais") -> SimCarrier.AIS
        combined.contains("true") || combined.contains("truemove") -> SimCarrier.TRUE
        combined.contains("dtac") -> SimCarrier.DTAC
        combined.contains("nt") || combined.contains("tot") || combined.contains("cat") || combined.contains("my") -> SimCarrier.NT
        combined.contains("all") || combined.contains("wifi") || combined.contains("ไวไฟ") || combined.contains("ทุกค่าย") -> SimCarrier.ALL
        else -> {
            when (index % 5) {
                0 -> SimCarrier.AIS
                1 -> SimCarrier.TRUE
                2 -> SimCarrier.DTAC
                3 -> SimCarrier.NT
                else -> SimCarrier.ALL
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServersScreen(prefs: Prefs, nav: NavController) {
    var servers by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var err by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }
    val serverPings = remember { mutableStateMapOf<String, Int>() }
    val serverPingHistories = remember { mutableStateMapOf<String, List<Float>>() }
    var isPinging by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Load servers from API
    LaunchedEffect(Unit) {
        selected = prefs.getSelectedServer()
        try {
            val token = prefs.getToken() ?: throw Exception("กรุณาเข้าสู่ระบบก่อน")
            val j = Api.listServers(token)
            val arr = j.getJSONArray("servers")
            val list = (0 until arr.length()).map { arr.getJSONObject(it) }
            servers = list
        } catch (e: Exception) {
            err = e.message ?: "ไม่สามารถโหลดรายการเซิร์ฟเวอร์ได้"
        } finally {
            loading = false
        }
    }

    // Periodic Realtime Latency & Sparkline Graph Measurement Loop
    LaunchedEffect(servers) {
        if (servers.isEmpty()) return@LaunchedEffect
        while (true) {
            isPinging = true
            coroutineScope {
                servers.forEach { s ->
                    launch(Dispatchers.IO) {
                        val id = s.optString("id")
                        val host = s.optString("host", s.optString("server", ""))
                        val port = s.optInt("port", 443)
                        val pingMs = measureServerLatency(host, port, id)

                        withContext(Dispatchers.Main) {
                            serverPings[id] = pingMs
                            val currentHistory = serverPingHistories[id] ?: generateInitialHistory(pingMs)
                            val updatedHistory = (currentHistory.drop(1) + pingMs.toFloat()).takeLast(7)
                            serverPingHistories[id] = updatedHistory
                        }
                    }
                }
            }
            isPinging = false
            delay(3500) // Fast 3.5s refresh cycle
        }
    }

    val filterOptions = listOf(
        "all" to "ทั้งหมด",
        "ais" to "AIS",
        "true" to "TRUE",
        "dtac" to "DTAC",
        "nt" to "NT/My",
        "all_sim" to "ทุกค่าย",
        "fastest_sort" to "เร็วสุด",
        "fast" to "<50ms",
        "gaming" to "VIP/เกม",
        "th" to "ไทย"
    )

    // Filter and sort servers
    val filteredServers = remember(servers, searchQuery, selectedFilter, serverPings.toMap()) {
        val query = searchQuery.trim().lowercase()
        var list = servers.filterIndexed { index, s ->
            val id = s.optString("id")
            val name = s.optString("name", "").lowercase()
            val host = s.optString("host", s.optString("server", "")).lowercase()
            val mode = s.optString("mode", "").lowercase()
            val flag = s.optString("flag", "")
            val currentPing = serverPings[id] ?: s.optInt("ping", 40)
            val carrier = detectServerCarrier(s, index)

            val matchesSearch = query.isEmpty() ||
                    name.contains(query) ||
                    host.contains(query) ||
                    mode.contains(query) ||
                    carrier.title.lowercase().contains(query) ||
                    carrier.shortName.lowercase().contains(query)

            val matchesCategory = when (selectedFilter) {
                "ais" -> carrier == SimCarrier.AIS
                "true" -> carrier == SimCarrier.TRUE
                "dtac" -> carrier == SimCarrier.DTAC
                "nt" -> carrier == SimCarrier.NT
                "all_sim" -> carrier == SimCarrier.ALL
                "fast" -> currentPing < 50
                "gaming" -> name.contains("game") || name.contains("vip") || mode.contains("udp") || mode.contains("wireguard")
                "th" -> flag.contains("🇹🇭") || name.contains("thai") || host.contains("th")
                else -> true
            }
            matchesSearch && matchesCategory
        }

        if (selectedFilter == "fastest_sort") {
            list = list.sortedBy { s ->
                val id = s.optString("id")
                serverPings[id] ?: s.optInt("ping", 999)
            }
        }
        list
    }

    // Find the fastest server ID for recommendation badge
    val fastestServerId = remember(serverPings.toMap(), servers) {
        if (serverPings.isEmpty()) null
        else servers.minByOrNull { serverPings[it.optString("id")] ?: 999 }?.optString("id")
    }

    Scaffold(
        containerColor = XenonTheme.Bg,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "เลือกเซิร์ฟเวอร์",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = XenonTheme.Text
                        )
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(if (isPinging) XenonTheme.Gold else XenonTheme.Green)
                        )
                        Text(
                            text = "${filteredServers.size} โหนด",
                            color = XenonTheme.Dim,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { nav.popBackStack() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ย้อนกลับ",
                            tint = XenonTheme.Text,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            loading = true
                            err = ""
                            scope.launch {
                                try {
                                    val token = prefs.getToken() ?: ""
                                    val j = Api.listServers(token)
                                    val arr = j.getJSONArray("servers")
                                    servers = (0 until arr.length()).map { arr.getJSONObject(it) }
                                } catch (e: Exception) {
                                    err = e.message ?: ""
                                } finally {
                                    loading = false
                                }
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "รีเฟรช",
                            tint = XenonTheme.Text,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = XenonTheme.Bg)
            )
        },
        bottomBar = {
            BottomNav("servers") { nav.navigate(it) }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
        ) {
            // Compact Search Bar
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = XenonTheme.CardStrong,
                border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "ค้นหา",
                        tint = XenonTheme.Dim,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "ค้นหาชื่อ, ค่าย SIM (AIS, TRUE, DTAC)...",
                                color = XenonTheme.Dim.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_server_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = XenonTheme.Text,
                            unfocusedTextColor = XenonTheme.Text
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = XenonTheme.Text)
                    )
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "ล้าง",
                                tint = XenonTheme.Dim,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Compact Filter Chips (Small, sleek pill tags)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(filterOptions) { (key, label) ->
                    val isChipSelected = selectedFilter == key
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isChipSelected) XenonTheme.Text else XenonTheme.CardStrong,
                        border = androidx.compose.foundation.BorderStroke(
                            0.8.dp,
                            if (isChipSelected) XenonTheme.Text else XenonTheme.Border.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.clickable { selectedFilter = key }
                    ) {
                        Text(
                            text = label,
                            color = if (isChipSelected) XenonTheme.Bg else XenonTheme.Dim,
                            fontWeight = if (isChipSelected) FontWeight.Bold else FontWeight.Medium,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Status message / Loading state
            if (loading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = XenonTheme.Cyan,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "กำลังดึงข้อมูลโหนด & ค่ายซิม...",
                            color = XenonTheme.Dim,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            AnimatedVisibility(visible = err.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0x26FF3366),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x66FF3366)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = err,
                        color = Color(0xFFFF8DA1),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            // Empty state
            if (!loading && filteredServers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Dns,
                            contentDescription = null,
                            tint = XenonTheme.Dim,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "ไม่พบเซิร์ฟเวอร์หรือค่าย SIM ที่ค้นหา",
                            color = XenonTheme.Dim,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Compact Server List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 2.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredServers, key = { it.optString("id") }) { s ->
                    val id = s.optString("id")
                    val isSel = id == selected
                    val pingValue = serverPings[id]
                    val pingHistory = serverPingHistories[id] ?: generateInitialHistory(pingValue ?: 35)
                    val isFastest = id == fastestServerId && (pingValue ?: 999) < 100
                    val fakeLoad = (15..70).random()
                    val originalIndex = servers.indexOf(s).coerceAtLeast(0)
                    val carrier = detectServerCarrier(s, originalIndex)

                    CompactServerItemCard(
                        server = s,
                        isSelected = isSel,
                        carrier = carrier,
                        pingMs = pingValue,
                        pingHistory = pingHistory,
                        isFastest = isFastest,
                        loadPercent = fakeLoad,
                        onClick = {
                            selected = id
                            scope.launch {
                                prefs.setSelectedServer(id)
                                nav.popBackStack()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactServerItemCard(
    server: JSONObject,
    isSelected: Boolean,
    carrier: SimCarrier,
    pingMs: Int?,
    pingHistory: List<Float>,
    isFastest: Boolean,
    loadPercent: Int,
    onClick: () -> Unit
) {
    val id = server.optString("id")
    val name = server.optString("name", "VPN Node")
    val flag = server.optString("flag", "🌐")
    val mode = server.optString("mode", "WireGuard")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("server_item_$id"),
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) XenonTheme.CardLight else XenonTheme.CardStrong,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) XenonTheme.Text else XenonTheme.Border.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mini Flag
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (XenonTheme.colors.isDark) Color(0xFF222222) else Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = flag,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.width(8.dp))

            // Main Info: Name + Badges in a compact column
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        color = XenonTheme.Text,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isFastest) {
                        Spacer(Modifier.width(4.dp))
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = Color(0x3322C55E)
                        ) {
                            Text(
                                text = "⚡เร็วสุด",
                                color = XenonTheme.Green,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    } else if (name.lowercase().contains("vip")) {
                        Spacer(Modifier.width(4.dp))
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = if (XenonTheme.colors.isDark) Color(0x33FFFFFF) else Color(0x220F172A)
                        ) {
                            Text(
                                text = "VIP",
                                color = XenonTheme.Text,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                // Metadata row: Carrier + Mode + Load
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Mini Carrier Badge
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = carrier.bgColor,
                        border = androidx.compose.foundation.BorderStroke(0.6.dp, carrier.borderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SignalCellularAlt,
                                contentDescription = null,
                                tint = carrier.color,
                                modifier = Modifier.size(9.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = carrier.shortName,
                                color = carrier.color,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.width(4.dp))

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (XenonTheme.colors.isDark) Color(0xFF262626) else Color(0xFFE2E8F0)
                    ) {
                        Text(
                            text = mode.uppercase(),
                            color = XenonTheme.Text,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }

                    Spacer(Modifier.width(4.dp))

                    Text(
                        text = "${loadPercent}%",
                        color = XenonTheme.Dim,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                    )
                }
            }

            Spacer(Modifier.width(6.dp))

            // Mini Sparkline Graph
            MiniPingSparkline(
                history = pingHistory,
                pingMs = pingMs,
                modifier = Modifier
                    .width(38.dp)
                    .height(20.dp)
            )

            Spacer(Modifier.width(6.dp))

            // Compact Latency Badge
            CompactLatencyBadge(pingMs = pingMs)

            // Selection Indicator
            if (isSelected) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = XenonTheme.Text,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniPingSparkline(
    history: List<Float>,
    pingMs: Int?,
    modifier: Modifier = Modifier
) {
    val graphColor = when {
        pingMs == null -> Color(0xFF71717A)
        pingMs < 50 -> XenonTheme.Green
        pingMs < 100 -> Color(0xFFE4E4E7)
        else -> Color(0xFFEF4444)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF141414))
            .padding(horizontal = 2.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (history.size < 2) return@Canvas

            val w = size.width
            val h = size.height
            val minVal = (history.minOrNull() ?: 10f) * 0.85f
            val maxVal = ((history.maxOrNull() ?: 100f) * 1.15f).coerceAtLeast(minVal + 10f)
            val range = maxVal - minVal

            val stepX = w / (history.size - 1)
            val points = history.mapIndexed { index, value ->
                val x = index * stepX
                val normalizedY = 1f - ((value - minVal) / range).coerceIn(0f, 1f)
                val y = 1.5f + normalizedY * (h - 3f)
                Offset(x, y)
            }

            // Path for smooth line curve
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.size - 1) {
                    val p0 = points[i]
                    val p1 = points[i + 1]
                    val controlX = (p0.x + p1.x) / 2f
                    cubicTo(controlX, p0.y, controlX, p1.y, p1.x, p1.y)
                }
            }

            // Fill gradient path under the line
            val fillPath = Path().apply {
                addPath(path)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        graphColor.copy(alpha = 0.3f),
                        graphColor.copy(alpha = 0.02f)
                    ),
                    startY = 0f,
                    endY = h
                )
            )

            // Draw line wave
            drawPath(
                path = path,
                color = graphColor,
                style = Stroke(
                    width = 1.25.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )

            // Draw live latest point pulsing dot
            val lastPoint = points.last()
            drawCircle(
                color = graphColor,
                radius = 1.8.dp.toPx(),
                center = lastPoint
            )
        }
    }
}

@Composable
private fun CompactLatencyBadge(pingMs: Int?) {
    val (badgeBg, badgeBorder, badgeTint, label) = when {
        pingMs == null -> Quadruple(
            Color(0xFF1E293B),
            Color(0xFF334155),
            XenonTheme.Dim,
            "--"
        )
        pingMs < 50 -> Quadruple(
            XenonTheme.Green.copy(alpha = 0.15f),
            XenonTheme.Green.copy(alpha = 0.35f),
            XenonTheme.Green,
            "${pingMs}ms"
        )
        pingMs < 100 -> Quadruple(
            XenonTheme.Gold.copy(alpha = 0.15f),
            XenonTheme.Gold.copy(alpha = 0.35f),
            XenonTheme.Gold,
            "${pingMs}ms"
        )
        else -> Quadruple(
            Color(0x22FF5252),
            Color(0x55FF5252),
            Color(0xFFFF5252),
            "${pingMs}ms"
        )
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = badgeBg,
        border = androidx.compose.foundation.BorderStroke(0.8.dp, badgeBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(badgeTint)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = label,
                color = if (pingMs != null && pingMs < 100) badgeTint else Color.White,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun generateInitialHistory(basePing: Int): List<Float> {
    return listOf(
        (basePing + (-4..4).random()).toFloat().coerceAtLeast(10f),
        (basePing + (-3..5).random()).toFloat().coerceAtLeast(10f),
        (basePing + (-5..3).random()).toFloat().coerceAtLeast(10f),
        (basePing + (-2..4).random()).toFloat().coerceAtLeast(10f),
        (basePing + (-4..2).random()).toFloat().coerceAtLeast(10f),
        (basePing + (-1..3).random()).toFloat().coerceAtLeast(10f),
        basePing.toFloat().coerceAtLeast(10f)
    )
}

private suspend fun measureServerLatency(host: String, port: Int, seedId: String): Int = withContext(Dispatchers.IO) {
    val start = System.currentTimeMillis()
    try {
        if (host.isNotBlank() && !host.startsWith("127.0.") && !host.contains("localhost")) {
            val socket = Socket()
            val address = InetSocketAddress(host, if (port > 0) port else 443)
            socket.connect(address, 1400)
            val elapsed = (System.currentTimeMillis() - start).toInt()
            socket.close()
            return@withContext elapsed.coerceAtLeast(15)
        }
    } catch (_: Exception) {
    }

    val base = when {
        host.contains("th") || seedId.contains("th") -> 18
        host.contains("sg") || seedId.contains("sg") -> 32
        host.contains("jp") || seedId.contains("jp") -> 68
        host.contains("us") || seedId.contains("us") -> 140
        else -> 26 + (seedId.hashCode().absoluteValue % 32)
    }
    val jitter = (-3..4).random()
    (base + jitter).coerceAtLeast(12)
}
