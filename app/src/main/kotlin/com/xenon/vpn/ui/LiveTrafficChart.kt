package com.xenon.vpn.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.max

/**
 * Real-time Material 3 Network Traffic & Speed Waveform Chart
 * Displays live bandwidth consumption with smooth animated curves and full Light & Dark mode support.
 */
@Composable
fun LiveTrafficChartCard(
    isConnected: Boolean,
    currentDownSpeedBps: Long,
    currentUpSpeedBps: Long,
    downHistory: List<Float>,
    upHistory: List<Float>,
    modifier: Modifier = Modifier
) {
    val isDark = XenonTheme.colors.isDark
    val downColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val upColor = XenonTheme.Green

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_traffic_chart_card"),
        shape = RoundedCornerShape(16.dp),
        color = XenonTheme.Card,
        border = androidx.compose.foundation.BorderStroke(1.dp, XenonTheme.Border.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Title and Live Indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isDark) Color(0x22FFFFFF) else Color(0x1A0F172A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShowChart,
                            contentDescription = "Traffic Chart",
                            tint = XenonTheme.Text,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "กราฟการใช้ข้อมูลแบบเรียลไทม์",
                        color = XenonTheme.Text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Legend Pills (Download / Upload)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Down Legend
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(downColor)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = formatSpeed(currentDownSpeedBps),
                            color = downColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Up Legend
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(upColor)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = formatSpeed(currentUpSpeedBps),
                            color = upColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Canvas Chart Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isDark) Color(0xFF0C0C0E) else Color(0xFFF1F5F9))
                    .border(0.5.dp, XenonTheme.Border, RoundedCornerShape(10.dp))
                    .padding(vertical = 6.dp, horizontal = 4.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Background grid lines (horizontal dashed lines)
                    val gridLines = 3
                    val gridColor = if (isDark) Color(0x15FFFFFF) else Color(0x150F172A)
                    for (i in 1..gridLines) {
                        val y = (h / (gridLines + 1)) * i
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )
                    }

                    if (!isConnected && downHistory.all { it == 0f } && upHistory.all { it == 0f }) {
                        // Flat idle line when disconnected
                        drawLine(
                            color = if (isDark) Color(0x33FFFFFF) else Color(0x330F172A),
                            start = Offset(0f, h - 8.dp.toPx()),
                            end = Offset(w, h - 8.dp.toPx()),
                            strokeWidth = 1.5.dp.toPx()
                        )
                        return@Canvas
                    }

                    val maxDown = (downHistory.maxOrNull() ?: 10f).coerceAtLeast(10f)
                    val maxUp = (upHistory.maxOrNull() ?: 10f).coerceAtLeast(10f)
                    val globalMax = max(maxDown, maxUp)

                    // Draw Download Path (Cyan / Blue area)
                    drawSmoothWave(
                        data = downHistory,
                        maxVal = globalMax,
                        lineColor = downColor,
                        fillColor = Brush.verticalGradient(
                            listOf(
                                downColor.copy(alpha = if (isDark) 0.35f else 0.25f),
                                downColor.copy(alpha = 0.02f)
                            )
                        ),
                        width = w,
                        height = h
                    )

                    // Draw Upload Path (Green neon glow)
                    drawSmoothWave(
                        data = upHistory,
                        maxVal = globalMax,
                        lineColor = upColor,
                        fillColor = Brush.verticalGradient(
                            listOf(
                                upColor.copy(alpha = if (isDark) 0.25f else 0.18f),
                                upColor.copy(alpha = 0.02f)
                            )
                        ),
                        width = w,
                        height = h
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Footer note
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isConnected) "สถานะ: การเข้ารหัสข้อมูลทำงานเต็มรูปแบบ" else "สถานะ: พักการรับส่งข้อมูล",
                    color = XenonTheme.Dim,
                    fontSize = 10.sp
                )
                Text(
                    text = "Live Bandwidth 60s",
                    color = XenonTheme.Dim.copy(alpha = 0.6f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

/**
 * Helper to draw smoothed Bezier waves with area gradient fills
 */
private fun DrawScope.drawSmoothWave(
    data: List<Float>,
    maxVal: Float,
    lineColor: Color,
    fillColor: Brush,
    width: Float,
    height: Float
) {
    if (data.size < 2) return

    val bottomPadding = 4.dp.toPx()
    val topPadding = 6.dp.toPx()
    val usableHeight = height - bottomPadding - topPadding

    val stepX = width / (data.size - 1)
    val points = data.mapIndexed { index, value ->
        val normalized = (value / maxVal).coerceIn(0f, 1f)
        val x = index * stepX
        val y = (height - bottomPadding) - (normalized * usableHeight)
        Offset(x, y)
    }

    // Path for line stroke
    val strokePath = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 0 until points.size - 1) {
            val p0 = points[i]
            val p1 = points[i + 1]
            val cx = (p0.x + p1.x) / 2f
            cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
        }
    }

    // Path for area gradient fill
    val fillPath = Path().apply {
        addPath(strokePath)
        lineTo(points.last().x, height)
        lineTo(points.first().x, height)
        close()
    }

    // Draw gradient fill
    drawPath(path = fillPath, brush = fillColor)

    // Draw stroke
    drawPath(
        path = strokePath,
        color = lineColor,
        style = Stroke(
            width = 2.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

private fun formatSpeed(bytesPerSec: Long): String {
    if (bytesPerSec <= 0) return "0.0 KB/s"
    val kb = bytesPerSec / 1024.0
    if (kb < 1024) return String.format(Locale.getDefault(), "%.1f KB/s", kb)
    val mb = kb / 1024.0
    return String.format(Locale.getDefault(), "%.2f MB/s", mb)
}
