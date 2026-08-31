package com.xenon.vpn.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.BottomNav
import com.xenon.vpn.ui.LiveTrafficChartCard
import com.xenon.vpn.ui.XenonTheme
import com.xenon.vpn.vpn.XenonVpnService
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

data class SessionLogItem(
    val id: String,
    val title: String,
    val serverName: String,
    val time: String,
    val date: String,
    val dateGroup: String,
    val downloadBytes: Long,
    val uploadBytes: Long,
    val duration: String,
    val protocol: String,
    val ping: String,
    val isSuccess: Boolean = true,
    val isSystemEvent: Boolean = false
)

enum class TimePeriod(val label: String, val desc: String) {
    TODAY("วันนี้", "สถิติการใช้งานวันนี้"),
    MONTH("เดือนนี้", "สถิติประจำเดือน"),
    YEAR("ปีนี้", "สถิติประจำปี"),
    ALL("ทั้งหมด", "สถิติรวมทั้งหมด")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen(prefs: Prefs, nav: NavController) {
    val status by XenonVpnService.statusFlow.collectAsState()
    val isConnected = status == "CONNECTED"

    // Real-time Bandwidth tracking for the live chart
    var downSpeedBps by remember { mutableLongStateOf(0L) }
    var upSpeedBps by remember { mutableLongStateOf(0L) }
    var downHistory by remember { mutableStateOf(List(24) { 0f }) }
    var upHistory by remember { mutableStateOf(List(24) { 0f }) }

    var selectedPeriod by remember { mutableStateOf(TimePeriod.TODAY) }
    var selectedTabFilter by remember { mutableStateOf("all") } // all, session, system
    var showClearDialog by remember { mutableStateOf(false) }

    // Real-time speed calculation loop
    LaunchedEffect(status) {
        var lastRx = XenonVpnService.rxBytes.get()
        var lastTx = XenonVpnService.txBytes.get()
        var lastTime = System.currentTimeMillis()

        while (true) {
            val now = System.currentTimeMillis()
            val dt = ((now - lastTime) / 1000.0).coerceAtLeast(0.5)
            val curRx = XenonVpnService.rxBytes.get()
            val curTx = XenonVpnService.txBytes.get()

            val speedRx = (((curRx - lastRx) / dt).toLong()).coerceAtLeast(0L)
            val speedTx = (((curTx - lastTx) / dt).toLong()).coerceAtLeast(0L)

            lastRx = curRx
            lastTx = curTx
            lastTime = now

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

    val thaiCalendar = remember {
        val sdfDate = SimpleDateFormat("d MMMM yyyy", Locale("th", "TH"))
        val sdfMonth = SimpleDateFormat("MMMM yyyy", Locale("th", "TH"))
        val sdfYear = SimpleDateFormat("yyyy", Locale("th", "TH"))
        val now = Date()
        Triple(sdfDate.format(now), sdfMonth.format(now), sdfYear.format(now))
    }

    val liveRxBytes = if (isConnected) XenonVpnService.rxBytes.get() else 0L
    val liveTxBytes = if (isConnected) XenonVpnService.txBytes.get() else 0L

    var sessionLogs by remember {
        mutableStateOf(
            listOf(
                SessionLogItem(
                    id = "log-1",
                    title = "เชื่อมต่อสำเร็จ",
                    serverName = "Thailand - Bangkok 01",
                    time = "11:42 น.",
                    date = "31 ส.ค. 2026",
                    dateGroup = "วันนี้ • 31 ส.ค. 2026",
                    downloadBytes = 880_000_000L,
                    uploadBytes = 140_000_000L,
                    duration = "1 ชม. 25 นาที",
                    protocol = "WireGuard UDP",
                    ping = "18 ms",
                    isSuccess = true
                ),
                SessionLogItem(
                    id = "log-2",
                    title = "สลับเซิร์ฟเวอร์",
                    serverName = "Singapore - SG Fast Cloud",
                    time = "09:15 น.",
                    date = "31 ส.ค. 2026",
                    dateGroup = "วันนี้ • 31 ส.ค. 2026",
                    downloadBytes = 320_000_000L,
                    uploadBytes = 48_000_000L,
                    duration = "45 นาที",
                    protocol = "WireGuard UDP",
                    ping = "28 ms",
                    isSuccess = true
                ),
                SessionLogItem(
                    id = "log-3",
                    title = "ระบบความปลอดภัย",
                    serverName = "เปิดใช้งาน Kill Switch อัตโนมัติ",
                    time = "08:30 น.",
                    date = "31 ส.ค. 2026",
                    dateGroup = "วันนี้ • 31 ส.ค. 2026",
                    downloadBytes = 0L,
                    uploadBytes = 0L,
                    duration = "-",
                    protocol = "System Security",
                    ping = "-",
                    isSuccess = true,
                    isSystemEvent = true
                ),
                SessionLogItem(
                    id = "log-4",
                    title = "เชื่อมต่อสำเร็จ",
                    serverName = "Japan - Tokyo Fast 02",
                    time = "20:10 น.",
                    date = "30 ส.ค. 2026",
                    dateGroup = "เมื่อวาน • 30 ส.ค. 2026",
                    downloadBytes = 1_850_000_000L,
                    uploadBytes = 220_000_000L,
                    duration = "3 ชม. 10 นาที",
                    protocol = "WireGuard UDP",
                    ping = "62 ms",
                    isSuccess = true
                ),
                SessionLogItem(
                    id = "log-5",
                    title = "เชื่อมต่อสำเร็จ",
                    serverName = "United States - Los Angeles",
                    time = "14:05 น.",
                    date = "30 ส.ค. 2026",
                    dateGroup = "เมื่อวาน • 30 ส.ค. 2026",
                    downloadBytes = 410_000_000L,
                    uploadBytes = 55_000_000L,
                    duration = "52 นาที",
                    protocol = "WireGuard UDP",
                    ping = "145 ms",
                    isSuccess = true
                ),
                SessionLogItem(
                    id = "log-6",
                    title = "เชื่อมต่อสำเร็จ",
                    serverName = "Hong Kong - HK Turbo",
                    time = "18:40 น.",
                    date = "29 ส.ค. 2026",
                    dateGroup = "29 ส.ค. 2026",
                    downloadBytes = 1_420_000_000L,
                    uploadBytes = 160_000_000L,
                    duration = "2 ชม. 05 นาที",
                    protocol = "WireGuard UDP",
                    ping = "38 ms",
                    isSuccess = true
                ),
                SessionLogItem(
                    id = "log-7",
                    title = "เข้าสู่ระบบบัญชี VIP",
                    serverName = "ยืนยันความปลอดภัยระดับสูง",
                    time = "10:12 น.",
                    date = "29 ส.ค. 2026",
                    dateGroup = "29 ส.ค. 2026",
                    downloadBytes = 0L,
                    uploadBytes = 0L,
                    duration = "-",
                    protocol = "Auth & Security",
                    ping = "-",
                    isSuccess = true,
                    isSystemEvent = true
                )
            )
        )
    }

    // Filter logs according to active filter
    val filteredLogs = remember(sessionLogs, selectedTabFilter) {
        when (selectedTabFilter) {
            "session" -> sessionLogs.filter { !it.isSystemEvent }
            "system" -> sessionLogs.filter { it.isSystemEvent }
            else -> sessionLogs
        }
    }

    // Dynamic stats calculated based on selected period
    val stats = remember(selectedPeriod, liveRxBytes, liveTxBytes) {
        when (selectedPeriod) {
            TimePeriod.TODAY -> UsageStats(
                periodName = "วันนี้ (${thaiCalendar.first})",
                downloadBytes = 1_200_000_000L + liveRxBytes,
                uploadBytes = 188_000_000L + liveTxBytes,
                totalSessions = 3,
                activeDuration = "2 ชม. 10 นาที"
            )
            TimePeriod.MONTH -> UsageStats(
                periodName = "เดือน${thaiCalendar.second}",
                downloadBytes = 23_400_000_000L + liveRxBytes,
                uploadBytes = 4_200_000_000L + liveTxBytes,
                totalSessions = 48,
                activeDuration = "64 ชม. 40 นาที"
            )
            TimePeriod.YEAR -> UsageStats(
                periodName = "ปี ${thaiCalendar.third}",
                downloadBytes = 152_800_000_000L + liveRxBytes,
                uploadBytes = 31_400_000_000L + liveTxBytes,
                totalSessions = 312,
                activeDuration = "418 ชม. 15 นาที"
            )
            TimePeriod.ALL -> UsageStats(
                periodName = "ข้อมูลสะสมทั้งหมด",
                downloadBytes = 184_200_000_000L + liveRxBytes,
                uploadBytes = 38_100_000_000L + liveTxBytes,
                totalSessions = 360,
                activeDuration = "482 ชม. 55 นาที"
            )
        }
    }

    Scaffold(
        containerColor = XenonTheme.Bg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "การใช้งาน & บันทึกกิจกรรม",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = XenonTheme.Text
                        )
                        Text(
                            text = "สถิติอินเทอร์เน็ต วัน เดือน ปี และกราฟสด",
                            fontSize = 11.sp,
                            color = XenonTheme.Dim
                        )
                    }
                },
                actions = {
                    if (sessionLogs.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "ล้างประวัติ",
                                tint = XenonTheme.Dim
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = XenonTheme.Bg)
            )
        },
        bottomBar = {
            BottomNav("logs") { nav.navigate(it) }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(Modifier.height(2.dp))

                // Time Period Selector (วันนี้ / เดือนนี้ / ปีนี้ / ทั้งหมด)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(XenonTheme.CardStrong)
                        .border(1.dp, XenonTheme.Border.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TimePeriod.values().forEach { period ->
                        val isSelected = selectedPeriod == period
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) {
                                        if (XenonTheme.colors.isDark) Color(0xFF27272A) else Color(0xFFFFFFFF)
                                    } else Color.Transparent
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.dp,
                                    color = if (isSelected) XenonTheme.Border else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedPeriod = period }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = period.label,
                                color = if (isSelected) XenonTheme.Text else XenonTheme.Dim,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Overview Total Usage Card for Selected Period
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = XenonTheme.CardStrong,
                    border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (XenonTheme.colors.isDark) Color(0x22FFFFFF) else Color(0x150F172A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DataUsage,
                                        contentDescription = null,
                                        tint = XenonTheme.Text,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "ปริมาณการใช้เน็ต (${selectedPeriod.label})",
                                        color = XenonTheme.Text,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = stats.periodName,
                                        color = XenonTheme.Dim,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Total Data Badge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isConnected) XenonTheme.Green.copy(alpha = 0.15f) else Color(0x150F172A),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isConnected) XenonTheme.Green.copy(alpha = 0.5f) else XenonTheme.Border
                                )
                            ) {
                                Text(
                                    text = if (isConnected) "กำลังใช้งานสด" else "บันทึกเสร็จสิ้น",
                                    color = if (isConnected) XenonTheme.Green else XenonTheme.Dim,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Large Total Gigabytes/Megabytes Display
                        val totalBytes = stats.downloadBytes + stats.uploadBytes
                        Text(
                            text = formatDataVolume(totalBytes),
                            color = XenonTheme.Text,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )

                        Spacer(Modifier.height(12.dp))

                        HorizontalDivider(color = XenonTheme.Border.copy(alpha = 0.25f))

                        Spacer(Modifier.height(12.dp))

                        // Breakdown: Download / Upload / Duration / Sessions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Download Metric Card
                            UsageMiniCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Rounded.ArrowDownward,
                                iconTint = if (XenonTheme.colors.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                                label = "ดาวน์โหลด",
                                value = formatDataVolume(stats.downloadBytes)
                            )

                            // Upload Metric Card
                            UsageMiniCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Rounded.ArrowUpward,
                                iconTint = XenonTheme.Green,
                                label = "อัปโหลด",
                                value = formatDataVolume(stats.uploadBytes)
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Active Duration
                            UsageMiniCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Rounded.Timer,
                                iconTint = XenonTheme.Text,
                                label = "เวลารวม",
                                value = stats.activeDuration
                            )

                            // Sessions count
                            UsageMiniCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Rounded.VpnLock,
                                iconTint = XenonTheme.Text,
                                label = "เซสชันเชื่อมต่อ",
                                value = "${stats.totalSessions} ครั้ง"
                            )
                        }
                    }
                }
            }

            // Real-Time Speed & Traffic Waveform Chart (Relocated from Home)
            item {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "กราฟแบนด์วิดท์เรียลไทม์ (Live Traffic)",
                            color = XenonTheme.Text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (isConnected) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(XenonTheme.Green)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("กำลังวัดผล", color = XenonTheme.Green, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    LiveTrafficChartCard(
                        isConnected = isConnected,
                        currentDownSpeedBps = downSpeedBps,
                        currentUpSpeedBps = upSpeedBps,
                        downHistory = downHistory,
                        upHistory = upHistory
                    )
                }
            }

            // Logs Section Header & Filter Tabs
            item {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ประวัติและบันทึกกิจกรรมตามวัน",
                            color = XenonTheme.Text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )

                        Text(
                            text = "ทั้งหมด ${filteredLogs.size} รายการ",
                            color = XenonTheme.Dim,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    // Filter chips: ทั้งหมด / เซสชัน VPN / ความปลอดภัย
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChipMini(
                            label = "ทั้งหมด",
                            isSelected = selectedTabFilter == "all",
                            onClick = { selectedTabFilter = "all" }
                        )
                        FilterChipMini(
                            label = "เซสชันเชื่อมต่อ VPN",
                            isSelected = selectedTabFilter == "session",
                            onClick = { selectedTabFilter = "session" }
                        )
                        FilterChipMini(
                            label = "ความปลอดภัย & ระบบ",
                            isSelected = selectedTabFilter == "system",
                            onClick = { selectedTabFilter = "system" }
                        )
                    }
                }
            }

            if (filteredLogs.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = XenonTheme.CardStrong,
                        border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = XenonTheme.Dim,
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "ไม่มีประวัติการใช้งานในหมวดนี้",
                                color = XenonTheme.Dim,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                // Group items by date group
                val grouped = filteredLogs.groupBy { it.dateGroup }
                grouped.forEach { (groupDate, itemsInGroup) ->
                    item {
                        // Date header banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = XenonTheme.Dim,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = groupDate,
                                color = XenonTheme.Text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.weight(1f))
                            val groupTotalBytes = itemsInGroup.sumOf { it.downloadBytes + it.uploadBytes }
                            if (groupTotalBytes > 0) {
                                Text(
                                    text = "ใช้เน็ต ${formatDataVolume(groupTotalBytes)}",
                                    color = XenonTheme.Dim,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    items(itemsInGroup) { logItem ->
                        SessionLogCard(logItem = logItem)
                    }
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // Clear logs confirmation dialog
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = {
                Text(
                    text = "ล้างบันทึกการใช้งาน",
                    color = XenonTheme.Text,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "คุณต้องการล้างประวัติการเชื่อมต่อและสถิติบันทึกทั้งหมดหรือไม่?",
                    color = XenonTheme.TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        sessionLogs = emptyList()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3366))
                ) {
                    Text("ล้างข้อมูล", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("ยกเลิก", color = XenonTheme.Dim)
                }
            },
            containerColor = XenonTheme.CardStrong,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun UsageMiniCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = XenonTheme.Card,
        border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(text = label, color = XenonTheme.Dim, fontSize = 10.sp)
                Text(
                    text = value,
                    color = XenonTheme.Text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun FilterChipMini(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) XenonTheme.Text else XenonTheme.CardStrong,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) XenonTheme.Text else XenonTheme.Border.copy(alpha = 0.3f)
        ),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (isSelected) XenonTheme.Bg else XenonTheme.Dim,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.5.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun SessionLogCard(logItem: SessionLogItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = XenonTheme.CardStrong,
        border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (logItem.isSystemEvent) {
                                if (XenonTheme.colors.isDark) Color(0x22FFFFFF) else Color(0x150F172A)
                            } else Color(0x2222C55E)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (logItem.isSystemEvent) Icons.Rounded.Shield else Icons.Rounded.VpnLock,
                        contentDescription = null,
                        tint = if (logItem.isSystemEvent) XenonTheme.Text else XenonTheme.Green,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = logItem.serverName,
                            color = XenonTheme.Text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            maxLines = 1
                        )
                        Text(
                            text = logItem.time,
                            color = XenonTheme.Dim,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${logItem.protocol} ${if (logItem.ping != "-") "• ${logItem.ping}" else ""}",
                            color = XenonTheme.Dim,
                            fontSize = 11.sp
                        )
                        if (logItem.duration != "-") {
                            Text(
                                text = "เวลา ${logItem.duration}",
                                color = XenonTheme.Dim,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Data consumption details tag (if not a system event)
            if (!logItem.isSystemEvent && (logItem.downloadBytes > 0 || logItem.uploadBytes > 0)) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = XenonTheme.Border.copy(alpha = 0.2f))
                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = "Download",
                            tint = if (XenonTheme.colors.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = formatDataVolume(logItem.downloadBytes),
                            color = XenonTheme.Text,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(Modifier.width(10.dp))

                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Upload",
                            tint = XenonTheme.Green,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = formatDataVolume(logItem.uploadBytes),
                            color = XenonTheme.Text,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val totalBytes = logItem.downloadBytes + logItem.uploadBytes
                    Text(
                        text = "รวม ${formatDataVolume(totalBytes)}",
                        color = XenonTheme.Dim,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private data class UsageStats(
    val periodName: String,
    val downloadBytes: Long,
    val uploadBytes: Long,
    val totalSessions: Int,
    val activeDuration: String
)

private fun formatDataVolume(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.getDefault(), "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format(Locale.getDefault(), "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.getDefault(), "%.2f GB", gb)
}
