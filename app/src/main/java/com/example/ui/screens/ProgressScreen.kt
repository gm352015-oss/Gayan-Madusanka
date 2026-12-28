package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.DateUtil
import com.example.domain.DayPerformance
import com.example.domain.DayScoreSummary
import com.example.domain.GameCatalog
import com.example.ui.components.EscapeLinearProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.IconMapper
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalEscapeColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.EscapeUiState

@Composable
fun ProgressScreen(
    state: EscapeUiState,
    onShiftMonth: (Int) -> Unit,
    onSaveDailyNote: (String, String) -> Unit,
    onUpdateWeeklyReward: (String) -> Unit,
    onClaimWeeklyReward: () -> Unit,
    onJumpToDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val esc = LocalEscapeColors.current
    var inspectedDateKey by remember { mutableStateOf<String?>(null) }
    var showRewardDialog by remember { mutableStateOf(false) }
    var selectedWeekBarIdx by remember { mutableIntStateOf(-1) }
    var selectedMonthPointIdx by remember { mutableIntStateOf(-1) }

    val unlockedMap = remember(state.unlockedAchievements) {
        state.unlockedAchievements.associateBy { it.id }
    }
    val monthGrid = remember(state.calendarYear, state.calendarMonth) {
        DateUtil.monthGrid(state.calendarYear, state.calendarMonth)
    }
    val weekly = state.currentWeeklySummary
    val reward = state.currentWeekReward

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Analytics & Rewards",
                title = "Progress Hub"
            )
        }

        // Weekly 200+ Challenge & Custom Reward Card
        item {
            GlassCard(
                glowColor = if (weekly.targetReached) esc.success else esc.accent,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = if (weekly.targetReached) esc.success else esc.warning,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                if (weekly.targetReached) "WEEKLY CHAMPION!" else "WEEKLY CHALLENGE",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (weekly.targetReached) esc.success else esc.accent
                            )
                            Text(weekly.label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                    Text(
                        "${weekly.netScore}/${weekly.targetPoints}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (weekly.targetReached) esc.success else TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(10.dp))
                EscapeLinearProgress(
                    progress = weekly.progressFraction,
                    height = 10.dp,
                    startColor = if (weekly.targetReached) esc.success else esc.accent,
                    endColor = esc.secondary
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MiniMetric("+${weekly.positivePoints}", "POSITIVE", esc.success)
                    MiniMetric("-${weekly.negativePoints}", "PENALTY", esc.penalty)
                    MiniMetric("${weekly.remainingToTarget}", "REMAINING", esc.accent)
                    MiniMetric("${weekly.successfulDays}/7", "GOOD DAYS", esc.secondary)
                }

                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (weekly.targetReached) esc.successContainer else esc.surfaceHigh,
                    border = BorderStroke(
                        1.dp,
                        if (weekly.targetReached) esc.success.copy(alpha = 0.6f) else esc.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (weekly.targetReached) Icons.Filled.CardGiftcard else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (weekly.targetReached) esc.success else TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (weekly.targetReached) "REWARD UNLOCKED" else "WEEKLY REWARD (LOCKED)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (weekly.targetReached) esc.success else TextMuted
                            )
                            Text(
                                text = reward?.rewardTitle ?: state.settings.defaultWeeklyReward,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                        }
                        IconButton(onClick = { showRewardDialog = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit weekly reward", tint = esc.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (weekly.targetReached && reward?.isClaimed != true) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onClaimWeeklyReward,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = esc.success, contentColor = TextOnAccent),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("CLAIM WEEKLY REWARD", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Weekly Performance Bar Chart (with interactive tooltip)
        item {
            GlassCard(contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("WEEKLY PERFORMANCE", style = MaterialTheme.typography.labelMedium, color = esc.accent)
                    val tipDay = weekly.dailyScores.getOrNull(selectedWeekBarIdx)
                    Text(
                        text = if (tipDay != null) {
                            "${DateUtil.dayOfWeekShort(tipDay.dateKey)}: ${tipDay.netScore} pts (+${tipDay.positivePoints}/-${tipDay.negativePoints})"
                        } else "Tap a bar",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tipDay != null) TextPrimary else TextMuted
                    )
                }
                Spacer(Modifier.height(12.dp))
                WeeklyBarChart(
                    days = weekly.dailyScores,
                    selectedIdx = selectedWeekBarIdx,
                    onSelect = { selectedWeekBarIdx = it }
                )
            }
        }

        // Key Statistics Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChipCard(
                    title = "DAILY AVG",
                    value = "${state.dailyAverageScore} pts",
                    icon = Icons.Filled.EmojiEvents,
                    accent = esc.accent,
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    title = "KOREAN (MO)",
                    value = "${state.koreanStudySessionsThisMonth} sess.",
                    icon = Icons.Filled.Translate,
                    accent = esc.success,
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    title = "PHONE SLIPS",
                    value = "${state.phoneDistractionCountThisMonth}",
                    icon = Icons.Filled.PhoneAndroid,
                    accent = esc.penalty,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(contentPadding = PaddingValues(12.dp), modifier = Modifier.weight(1f)) {
                    Text("MOST CONSISTENT", style = MaterialTheme.typography.labelSmall, color = esc.success)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        state.mostConsistentHabit?.title ?: "Log habits to see",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    state.mostConsistentHabit?.let {
                        Text("${it.completions} completions", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
                GlassCard(contentPadding = PaddingValues(12.dp), modifier = Modifier.weight(1f)) {
                    Text("NEEDS ATTENTION", style = MaterialTheme.typography.labelSmall, color = esc.warning)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        state.mostMissedHabit?.title ?: "No data yet",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    state.mostMissedHabit?.let {
                        Text("${it.completions} completions", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }
        }

        // Monthly Discipline Trend Line Chart
        item {
            GlassCard(contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("MONTHLY TREND", style = MaterialTheme.typography.labelMedium, color = esc.secondary)
                    val pt = state.activeMonthlyTrend.getOrNull(selectedMonthPointIdx)
                    Text(
                        text = if (pt != null) "${DateUtil.formatShortDate(pt.dateKey)}: ${pt.netScore} pts" else DateUtil.yearMonthLabel(state.calendarYear, state.calendarMonth),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(10.dp))
                MonthlyLineChart(
                    points = state.activeMonthlyTrend,
                    onTapIndex = { selectedMonthPointIdx = it }
                )
            }
        }

        // Interactive Color-Coded Calendar
        item {
            GlassCard(contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onShiftMonth(-1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month", tint = TextPrimary)
                    }
                    Text(
                        DateUtil.yearMonthLabel(state.calendarYear, state.calendarMonth),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    IconButton(onClick = { onShiftMonth(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month", tint = TextPrimary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))

                monthGrid.chunked(7).forEach { weekRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weekRow.forEach { dk ->
                            if (dk == null) {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                            } else {
                                val summary = state.daySummariesMap[dk]
                                val cellColor = when (summary?.performance ?: DayPerformance.NO_DATA) {
                                    DayPerformance.EXCELLENT -> esc.success
                                    DayPerformance.GOOD -> esc.good
                                    DayPerformance.AVERAGE -> esc.warning
                                    DayPerformance.DIFFICULT -> esc.penalty
                                    DayPerformance.NO_DATA -> esc.cardBorder.copy(alpha = 0.35f)
                                }
                                val isToday = dk == state.todayKey
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(cellColor.copy(alpha = if (summary?.hasEntries == true) 0.34f else 0.16f))
                                        .border(
                                            width = if (isToday) 1.5.dp else 1.dp,
                                            color = if (isToday) esc.accent else cellColor.copy(alpha = 0.65f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { inspectedDateKey = dk },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = DateUtil.dayNumber(dk).toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isToday) esc.accent else TextPrimary
                                    )
                                }
                            }
                        }
                        repeat(7 - weekRow.size) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LegendDot("Excellent", esc.success)
                    LegendDot("Good", esc.good)
                    LegendDot("Average", esc.warning)
                    LegendDot("Difficult", esc.penalty)
                }
            }
        }

        // Achievements Gallery
        item {
            Text(
                "ACHIEVEMENTS & BADGES (${unlockedMap.size}/${GameCatalog.achievements.size})",
                style = MaterialTheme.typography.labelMedium,
                color = esc.accent,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        items(GameCatalog.achievements.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { spec ->
                    val unlockedEntity = unlockedMap[spec.id]
                    val unlocked = unlockedEntity != null
                    GlassCard(
                        glowColor = if (unlocked) esc.accent else null,
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (unlocked) 1f else 0.52f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (unlocked) esc.accent.copy(alpha = 0.2f) else esc.surfaceHigh)
                                .border(1.dp, if (unlocked) esc.accent else esc.cardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (unlocked) IconMapper.iconFor(spec.iconKey) else Icons.Filled.Lock,
                                contentDescription = spec.title,
                                tint = if (unlocked) esc.accent else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(spec.title, style = MaterialTheme.typography.titleSmall, color = if (unlocked) TextPrimary else TextMuted)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (unlocked) "Earned ${DateUtil.formatShortDate(unlockedEntity!!.unlockedDateKey)}" else spec.conditionText,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (unlocked) esc.success else TextMuted,
                            maxLines = 2
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    inspectedDateKey?.let { dk ->
        val dayLogs = state.allLogs.filter { it.dateKey == dk }
        val summary = state.daySummariesMap[dk]
        var noteText by remember(dk) { mutableStateOf(state.dailyNotesMap[dk] ?: "") }
        val noFapClean = state.noFapEvents.none { it.dateKey == dk && it.eventType == "RELAPSE" }

        AlertDialog(
            onDismissRequest = { inspectedDateKey = null },
            containerColor = esc.surfaceHigh,
            title = { Text(DateUtil.formatReadableDate(dk), color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Positive: +${summary?.positivePoints ?: 0}", color = esc.success, style = MaterialTheme.typography.labelLarge)
                        Text("Penalty: -${summary?.negativePoints ?: 0}", color = esc.penalty, style = MaterialTheme.typography.labelLarge)
                        Text("Net: ${summary?.netScore ?: 0}", color = esc.accent, style = MaterialTheme.typography.labelLarge)
                    }
                    Text(
                        "NoFap status: ${if (noFapClean) "Clean / No setback logged" else "Setback logged"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (noFapClean) esc.success else esc.warning
                    )
                    if (dayLogs.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            dayLogs.take(6).forEach { l ->
                                Text(
                                    "${if (l.isNegative) "−" else "+"}${l.pointsSnapshot}  ${l.titleSnapshot}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (l.isNegative) esc.penalty else TextPrimary
                                )
                            }
                            if (dayLogs.size > 6) {
                                Text("+${dayLogs.size - 6} more entries", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                    } else {
                        Text("No activities logged on this date.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Personal note") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveDailyNote(dk, noteText)
                        inspectedDateKey = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = esc.accent, contentColor = TextOnAccent)
                ) { Text("Save Note") }
            },
            dismissButton = {
                Row {
                    if (DateUtil.daysBetween(dk, state.todayKey) >= 0) {
                        TextButton(onClick = {
                            onJumpToDate(dk)
                            inspectedDateKey = null
                        }) { Text("Edit Day", color = esc.secondary) }
                    }
                    TextButton(onClick = { inspectedDateKey = null }) { Text("Close", color = TextSecondary) }
                }
            }
        )
    }

    if (showRewardDialog) {
        var rewardInput by remember { mutableStateOf(reward?.rewardTitle ?: state.settings.defaultWeeklyReward) }
        AlertDialog(
            onDismissRequest = { showRewardDialog = false },
            containerColor = esc.surfaceHigh,
            title = { Text("Customize Weekly Reward", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Pick a healthy, affordable reward unlocked only after reaching ${weekly.targetPoints}+ net points.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = rewardInput,
                        onValueChange = { rewardInput = it },
                        label = { Text("Reward") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (rewardInput.isNotBlank()) onUpdateWeeklyReward(rewardInput)
                        showRewardDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = esc.accent, contentColor = TextOnAccent)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRewardDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun WeeklyBarChart(
    days: List<DayScoreSummary>,
    selectedIdx: Int,
    onSelect: (Int) -> Unit
) {
    val esc = LocalEscapeColors.current
    val maxVal = (days.maxOfOrNull { it.netScore } ?: 0).coerceAtLeast(40)
    Row(
        modifier = Modifier.fillMaxWidth().height(128.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEachIndexed { idx, d ->
            val ratio = (d.netScore.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
            val isSel = idx == selectedIdx
            val barColor = when {
                isSel -> esc.accent
                d.netScore >= 50 -> esc.success
                d.netScore >= 25 -> esc.good
                d.netScore > 0 -> esc.warning
                else -> esc.cardBorder.copy(alpha = 0.4f)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(idx) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height((ratio * 92f).coerceAtLeast(6f).dp)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(
                                Brush.verticalGradient(listOf(barColor, barColor.copy(alpha = 0.45f)))
                            )
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    DateUtil.dayOfWeekShort(d.dateKey).take(1),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSel) esc.accent else TextMuted
                )
            }
        }
    }
}

@Composable
private fun MonthlyLineChart(
    points: List<DayScoreSummary>,
    onTapIndex: (Int) -> Unit
) {
    val esc = LocalEscapeColors.current
    if (points.isEmpty()) return
    val maxVal = (points.maxOfOrNull { it.netScore } ?: 0).coerceAtLeast(40)

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clickable { onTapIndex(points.indexOfLast { it.hasEntries }.coerceAtLeast(0)) }
        ) {
            val stepX = if (points.size > 1) size.width / (points.size - 1).toFloat() else size.width
            val path = Path()
            val fillPath = Path()

            points.forEachIndexed { i, p ->
                val x = i * stepX
                val y = size.height - ((p.netScore.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * (size.height - 16f)) - 8f
                if (i == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(size.width, size.height)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    listOf(esc.secondary.copy(alpha = 0.32f), Color.Transparent)
                )
            )
            drawPath(
                path = path,
                color = esc.secondary,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            points.forEachIndexed { i, p ->
                if (p.hasEntries) {
                    val x = i * stepX
                    val y = size.height - ((p.netScore.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * (size.height - 16f)) - 8f
                    drawCircle(color = esc.accent, radius = 4.dp.toPx(), center = Offset(x, y))
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Day 1", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text("Peak: $maxVal pts", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text("Day ${points.size}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}

@Composable
private fun MiniMetric(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun StatChipCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(contentPadding = PaddingValues(12.dp), modifier = modifier) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
        Text(title, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1)
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}
