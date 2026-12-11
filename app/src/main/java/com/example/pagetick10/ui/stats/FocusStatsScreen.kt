package com.example.pagetick10.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagetick10.model.FocusMode
import com.example.pagetick10.model.FocusSession
import com.example.pagetick10.ui.menu.SubScreenTopBar
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

private val CardBg = Color(0xFF161619)
private val InnerCardBg = Color(0xFF1E1E22)
private val Emerald = Color(0xFF34D399)
private val Indigo = Color(0xFF818CF8)
private val Coral = Color(0xFFFB7185)
private val Amber = Color(0xFFF59E0B)
private val TagPalette = listOf(Emerald, Indigo, Amber, Coral, Color(0xFF38BDF8), Color(0xFFC084FC))

private enum class DistRange(val label: String) {
    DAY("按日"), WEEK("按周"), MONTH("按月")
}

private enum class TrendMetric(val label: String) {
    DURATION("时长"), COUNT("次数")
}

@Composable
fun FocusStatsScreen(
    sessions: List<FocusSession>,
    onBack: () -> Unit,
    onSeedSampleData: () -> Unit
) {
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now() }

    var weekOffset by remember { mutableIntStateOf(0) }
    var monthOffset by remember { mutableIntStateOf(0) }
    var yearOffset by remember { mutableIntStateOf(0) }
    var distRange by remember { mutableStateOf(DistRange.DAY) }
    var trendMetric by remember { mutableStateOf(TrendMetric.DURATION) }

    val datedSessions = remember(sessions) {
        sessions.map { s ->
            val startZdt = Instant.ofEpochMilli(s.startTimeMillis).atZone(zone)
            val endZdt = Instant.ofEpochMilli(s.endTimeMillis).atZone(zone)
            DatedSession(s, startZdt.toLocalDate(), startZdt.toLocalTime(), endZdt.toLocalTime())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B0D))
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        SubScreenTopBar(title = "专注记录", onBack = onBack)
        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (sessions.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1A2420))
                        .border(1.dp, Color(0x4434D399), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "暂无专注记录，可先体验示例统计数据",
                        color = Color(0xFFD1FAE5),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Emerald)
                            .clickable(onClick = onSeedSampleData)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("生成示例", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 1. WEEKLY STATS CARD
            WeeklyStatsCard(
                datedSessions = datedSessions,
                today = today,
                weekOffset = weekOffset,
                onWeekOffsetChange = { weekOffset = it }
            )

            // 2. FOCUS DURATION DISTRIBUTION CARD
            DistributionCard(
                datedSessions = datedSessions,
                today = today,
                range = distRange,
                onRangeChange = { distRange = it }
            )

            // 3. MONTHLY HEATMAP + 4 METRICS CARD
            MonthlyCalendarCard(
                datedSessions = datedSessions,
                today = today,
                monthOffset = monthOffset,
                onMonthOffsetChange = { monthOffset = it }
            )

            // 4. FOCUS TREND CARD
            TrendCard(
                datedSessions = datedSessions,
                today = today,
                metric = trendMetric,
                onMetricChange = { trendMetric = it }
            )

            // 5. ANNUAL OVERVIEW CARD
            AnnualStatsCard(
                datedSessions = datedSessions,
                targetYear = today.year + yearOffset,
                onPrevYear = { yearOffset -= 1 },
                onNextYear = { if (yearOffset < 0) yearOffset += 1 }
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

private data class DatedSession(
    val session: FocusSession,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime
)

@Composable
private fun WeeklyStatsCard(
    datedSessions: List<DatedSession>,
    today: LocalDate,
    weekOffset: Int,
    onWeekOffsetChange: (Int) -> Unit
) {
    val refDate = today.plusWeeks(weekOffset.toLong())
    val monday = refDate.with(DayOfWeek.MONDAY)
    val sunday = monday.plusDays(6)
    val weekNum = monday.get(WeekFields.of(Locale.CHINA).weekOfWeekBasedYear())

    val weekSessions = remember(datedSessions, monday) {
        datedSessions.filter { !it.date.isBefore(monday) && !it.date.isAfter(sunday) }
    }
    val totalSec = weekSessions.sumOf { it.session.durationSeconds }

    // Mon..Sun minutes
    val dayMinutes = remember(weekSessions, monday) {
        (0..6).map { offset ->
            val d = monday.plusDays(offset.toLong())
            weekSessions.filter { it.date == d }.sumOf { it.session.durationSeconds } / 60f
        }
    }
    val maxDayMin = (dayMinutes.maxOrNull() ?: 0f).coerceAtLeast(30f)

    // 24-hour distribution buckets (8 buckets of 3 hours)
    val hourBuckets = remember(weekSessions) {
        val buckets = FloatArray(8)
        weekSessions.forEach { ds ->
            val idx = (ds.startTime.hour / 3).coerceIn(0, 7)
            buckets[idx] += ds.session.durationSeconds / 60f
        }
        buckets.toList()
    }
    val maxBucket = (hourBuckets.maxOrNull() ?: 0f).coerceAtLeast(10f)

    val normalSec = weekSessions.filter { it.session.mode == FocusMode.NORMAL }.sumOf { it.session.durationSeconds }
    val scholarSec = weekSessions.filter { it.session.mode == FocusMode.SCHOLAR }.sumOf { it.session.durationSeconds }
    val pomodoroSec = weekSessions.filter { it.session.mode == FocusMode.POMODORO }.sumOf { it.session.durationSeconds }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("本周统计", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    "◀",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { onWeekOffsetChange(weekOffset - 1) }.padding(horizontal = 4.dp)
                )
                Text("${monday.year}年第${weekNum}周", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                Text(
                    "▶",
                    color = if (weekOffset < 0) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.2f),
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clickable(enabled = weekOffset < 0) { onWeekOffsetChange(weekOffset + 1) }
                        .padding(horizontal = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        DurationHeadline(totalSec)
        Spacer(modifier = Modifier.height(14.dp))

        // Mon-Sun Bar Chart
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
        ) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, 8f), Offset(size.width, 8f), pathEffect = dash)
            drawLine(Emerald.copy(alpha = 0.45f), Offset(0f, size.height - 6f), Offset(size.width, size.height - 6f), pathEffect = dash)

            val slotW = size.width / 7f
            val barW = slotW * 0.56f
            val maxH = size.height - 16f

            dayMinutes.forEachIndexed { idx, mins ->
                val left = idx * slotW + (slotW - barW) / 2f
                // Background slot bar
                drawRoundRect(
                    color = Color(0xFF26262B),
                    topLeft = Offset(left, 8f),
                    size = Size(barW, maxH),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                if (mins > 0f) {
                    val h = (mins / maxDayMin).coerceIn(0.06f, 1f) * maxH
                    val isToday = monday.plusDays(idx.toLong()) == today
                    drawRoundRect(
                        color = if (isToday) Emerald else Emerald.copy(alpha = 0.72f),
                        topLeft = Offset(left, 8f + maxH - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        val dayLabels = listOf("一", "二", "三", "四", "五", "六", "日")
        Row(modifier = Modifier.fillMaxWidth()) {
            dayLabels.forEachIndexed { idx, label ->
                val isToday = monday.plusDays(idx.toLong()) == today
                Text(
                    text = label,
                    color = if (isToday) Emerald else Color.White.copy(alpha = 0.55f),
                    fontSize = 11.sp,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 24h Distribution Curve
        Spacer(modifier = Modifier.height(14.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            val baseY = size.height - 6f
            drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, baseY), Offset(size.width, baseY))
            val stepX = size.width / (hourBuckets.size - 1)
            val path = Path()
            hourBuckets.forEachIndexed { i, v ->
                val x = i * stepX
                val y = baseY - (v / maxBucket).coerceIn(0f, 1f) * (size.height - 14f)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = Indigo,
                style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("0:00", "6:00", "12:00", "18:00").forEach {
                Text(it, color = Color.White.copy(alpha = 0.42f), fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.06f)))
        Spacer(modifier = Modifier.height(12.dp))

        // 3 Mode Totals
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ModeSummaryItem("普通模式", Indigo, normalSec)
            ModeSummaryItem("学霸模式", Emerald, scholarSec)
            ModeSummaryItem("番茄模式", Coral, pomodoroSec)
        }
    }
}

@Composable
private fun ModeSummaryItem(label: String, color: Color, seconds: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
            Text(label, color = Color.White.copy(alpha = 0.62f), fontSize = 11.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${seconds / 3600}时${(seconds % 3600) / 60}分",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun DistributionCard(
    datedSessions: List<DatedSession>,
    today: LocalDate,
    range: DistRange,
    onRangeChange: (DistRange) -> Unit
) {
    val fmt = remember { DateTimeFormatter.ofPattern("yyyy.MM.dd") }
    val (startDate, endDate) = when (range) {
        DistRange.DAY -> today to today
        DistRange.WEEK -> today.with(DayOfWeek.MONDAY) to today.with(DayOfWeek.SUNDAY)
        DistRange.MONTH -> today.withDayOfMonth(1) to today.withDayOfMonth(today.lengthOfMonth())
    }
    val filtered = remember(datedSessions, startDate, endDate) {
        datedSessions.filter { !it.date.isBefore(startDate) && !it.date.isAfter(endDate) }
    }
    val totalSec = filtered.sumOf { it.session.durationSeconds }
    val byTag = remember(filtered) {
        filtered.groupBy { it.session.tag }
            .mapValues { (_, list) -> list.sumOf { it.session.durationSeconds } }
            .entries
            .sortedByDescending { it.value }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("专注时长分布", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DistRange.entries.forEach { item ->
                    val active = item == range
                    Text(
                        text = item.label,
                        color = if (active) Emerald else Color.White.copy(alpha = 0.45f),
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.clickable { onRangeChange(item) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text("${startDate.format(fmt)} - ${endDate.format(fmt)}", color = Color.White.copy(alpha = 0.48f), fontSize = 11.sp)

        Spacer(modifier = Modifier.height(14.dp))

        // Donut Chart
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(128.dp)) {
                val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Butt)
                drawArc(
                    color = Color(0xFF26262B),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                if (totalSec > 0) {
                    var startAngle = -90f
                    byTag.forEachIndexed { idx, entry ->
                        val sweep = (entry.value.toFloat() / totalSec.toFloat()) * 360f
                        drawArc(
                            color = TagPalette[idx % TagPalette.size],
                            startAngle = startAngle,
                            sweepAngle = sweep.coerceAtLeast(2f),
                            useCenter = false,
                            style = stroke
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%02dh %02dm", totalSec / 3600, (totalSec % 3600) / 60),
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("总计时长", color = Color.White.copy(alpha = 0.45f), fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (byTag.isEmpty()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Emerald))
                    Text("默认 0%", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                }
                Text("0h 0m", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                byTag.forEachIndexed { idx, (tag, sec) ->
                    val pct = if (totalSec > 0) (sec * 100 / totalSec) else 0
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TagPalette[idx % TagPalette.size]))
                            Text("$tag $pct%", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                        }
                        Text("${sec / 3600}h ${(sec % 3600) / 60}m", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyCalendarCard(
    datedSessions: List<DatedSession>,
    today: LocalDate,
    monthOffset: Int,
    onMonthOffsetChange: (Int) -> Unit
) {
    val ym = YearMonth.from(today).plusMonths(monthOffset.toLong())
    val monthSessions = remember(datedSessions, ym) {
        datedSessions.filter { YearMonth.from(it.date) == ym }
    }

    val secondsByDay = remember(monthSessions) {
        monthSessions.groupBy { it.date.dayOfMonth }
            .mapValues { (_, list) -> list.sumOf { it.session.durationSeconds } }
    }

    val totalSec = monthSessions.sumOf { it.session.durationSeconds }
    val longestSec = monthSessions.maxOfOrNull { it.session.durationSeconds } ?: 0
    val earliest = monthSessions.minOfOrNull { it.startTime }
    val latest = monthSessions.maxOfOrNull { it.endTime }
    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm") }

    // Sunday = 0 .. Saturday = 6
    val firstDayOfWeekIndex = ym.atDay(1).dayOfWeek.value % 7
    val daysInMonth = ym.lengthOfMonth()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("本月专注情况", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "◀",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onMonthOffsetChange(monthOffset - 1) }.padding(4.dp)
                )
                Text("${ym.year}/${ym.monthValue.toString().padStart(2, '0')}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(
                    "▶",
                    color = if (monthOffset < 0) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.2f),
                    fontSize = 13.sp,
                    modifier = Modifier.clickable(enabled = monthOffset < 0) { onMonthOffsetChange(monthOffset + 1) }.padding(4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Weekday headers
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach {
                Text(it, color = Color.White.copy(alpha = 0.42f), fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Calendar grid rows
        val totalCells = firstDayOfWeekIndex + daysInMonth
        val rows = (totalCells + 6) / 7
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0 until 7) {
                        val day = r * 7 + c - firstDayOfWeekIndex + 1
                        if (day in 1..daysInMonth) {
                            val sec = secondsByDay[day] ?: 0
                            val bgColor = when {
                                sec >= 7200 -> Emerald.copy(alpha = 0.82f)
                                sec > 0 -> Amber.copy(alpha = 0.78f)
                                else -> Color.Transparent
                            }
                            val textColor = if (sec > 0) Color.Black else Color.White.copy(alpha = 0.72f)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    color = textColor,
                                    fontSize = 12.sp,
                                    fontWeight = if (sec > 0) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Legend
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(Color.White.copy(alpha = 0.25f), "无专注")
            Spacer(modifier = Modifier.width(16.dp))
            LegendDot(Amber, "2小时内")
            Spacer(modifier = Modifier.width(16.dp))
            LegendDot(Emerald, "2小时以上")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4 KPI Metric Cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("🧘", "${totalSec / 3600}h ${(totalSec % 3600) / 60}m", "累计专注", Modifier.weight(1f))
                MetricTile("⏱️", "${longestSec / 3600}h ${(longestSec % 3600) / 60}m", "最长一次", Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("☀️", earliest?.format(timeFmt) ?: "--:--", "最早开始", Modifier.weight(1f))
                MetricTile("🌙", latest?.format(timeFmt) ?: "--:--", "最晚结束", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Text(text, color = Color.White.copy(alpha = 0.58f), fontSize = 11.sp)
    }
}

@Composable
private fun MetricTile(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(InnerCardBg)
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 22.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
    }
}

@Composable
private fun TrendCard(
    datedSessions: List<DatedSession>,
    today: LocalDate,
    metric: TrendMetric,
    onMetricChange: (TrendMetric) -> Unit
) {
    val last10Days = remember(today) { (9 downTo 0).map { today.minusDays(it.toLong()) } }
    val values = remember(datedSessions, last10Days, metric) {
        last10Days.map { d ->
            val list = datedSessions.filter { it.date == d }
            if (metric == TrendMetric.DURATION) list.sumOf { it.session.durationSeconds } / 60f
            else list.size.toFloat()
        }
    }
    val maxVal = (values.maxOrNull() ?: 0f).coerceAtLeast(if (metric == TrendMetric.DURATION) 30f else 3f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("专注趋势", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TrendMetric.entries.forEach { m ->
                    val active = m == metric
                    Text(
                        text = m.label,
                        color = if (active) Emerald else Color.White.copy(alpha = 0.45f),
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.clickable { onMetricChange(m) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
        ) {
            val baseY = size.height - 10f
            drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, baseY), Offset(size.width, baseY))
            val stepX = size.width / (values.size - 1)
            val path = Path()
            values.forEachIndexed { idx, v ->
                val x = idx * stepX
                val y = baseY - (v / maxVal).coerceIn(0f, 1f) * (size.height - 22f)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = Emerald,
                style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            values.forEachIndexed { idx, v ->
                val x = idx * stepX
                val y = baseY - (v / maxVal).coerceIn(0f, 1f) * (size.height - 22f)
                drawCircle(color = Emerald, radius = if (idx == values.lastIndex) 7f else 4f, center = Offset(x, y))
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            last10Days.forEachIndexed { idx, d ->
                Text(
                    text = d.dayOfMonth.toString().padStart(2, '0'),
                    color = if (idx == last10Days.lastIndex) Emerald else Color.White.copy(alpha = 0.45f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun AnnualStatsCard(
    datedSessions: List<DatedSession>,
    targetYear: Int,
    onPrevYear: () -> Unit,
    onNextYear: () -> Unit
) {
    val yearSessions = remember(datedSessions, targetYear) {
        datedSessions.filter { it.date.year == targetYear }
    }
    val totalSec = yearSessions.sumOf { it.session.durationSeconds }
    val monthMins = remember(yearSessions) {
        (1..12).map { m ->
            yearSessions.filter { it.date.monthValue == m }.sumOf { it.session.durationSeconds } / 60f
        }
    }
    val maxMonthMin = (monthMins.maxOrNull() ?: 0f).coerceAtLeast(30f)
    val peakIdx = monthMins.indices.maxByOrNull { monthMins[it] } ?: -1

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("年度专注情况", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("◀", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, modifier = Modifier.clickable(onClick = onPrevYear).padding(4.dp))
                Text("${targetYear}年", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("▶", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, modifier = Modifier.clickable(onClick = onNextYear).padding(4.dp))
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        DurationHeadline(totalSec)
        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            val slotW = size.width / 12f
            val barW = slotW * 0.54f
            val maxH = size.height - 10f

            monthMins.forEachIndexed { idx, mins ->
                val left = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = Color(0xFF26262B),
                    topLeft = Offset(left, 4f),
                    size = Size(barW, maxH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                if (mins > 0f) {
                    val h = (mins / maxMonthMin).coerceIn(0.08f, 1f) * maxH
                    drawRoundRect(
                        color = if (idx == peakIdx) Color(0xFFD97706) else Color(0xFF52525B),
                        topLeft = Offset(left, 4f + maxH - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            (1..12).forEach { m ->
                Text(
                    text = m.toString().padStart(2, '0'),
                    color = Color.White.copy(alpha = 0.48f),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DurationHeadline(totalSeconds: Int) {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    Row(verticalAlignment = Alignment.Bottom) {
        Text("$hours", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(" 小时 ", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
        Text("$minutes", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(" 分钟", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
    }
}
