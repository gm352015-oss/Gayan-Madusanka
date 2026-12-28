package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DateUtil
import com.example.domain.EvidenceLabel
import com.example.domain.GameCatalog
import com.example.domain.GameEngine
import com.example.domain.ScienceContent
import com.example.domain.ScienceTimelineEntry
import com.example.ui.components.EscapeLinearProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingProgressRing
import com.example.ui.components.IconMapper
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalEscapeColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.EscapeUiState

@Composable
fun NoFapScreen(
    state: EscapeUiState,
    onLogRelapseOrReset: (trackType: String, eventType: String, triggerNote: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val esc = LocalEscapeColors.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Tracker, 1 = Science Timeline
    var activeTrack by remember { mutableStateOf("PORN") } // "PORN" | "MO"
    var showEventDialog by remember { mutableStateOf<String?>(null) } // "RELAPSE" | "RESET"

    val streakDays = if (activeTrack == "PORN") state.pornStreakDays else state.moStreakDays
    val bestStreak = if (activeTrack == "PORN") state.pornBestStreak else state.moBestStreak
    val startDateKey = if (activeTrack == "PORN") state.settings.pornStartDateKey else state.settings.moStartDateKey
    val nextMilestone = GameEngine.nextMilestone(streakDays)
    val prevMilestone = GameEngine.currentMilestone(streakDays)
    val milestoneProgress = if (nextMilestone != null) {
        val base = prevMilestone?.days ?: 0
        ((streakDays - base).toFloat() / (nextMilestone.days - base).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    } else 1f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Habit Recovery",
                title = "NoFap Tracker"
            )
        }

        // Top Mode Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(esc.glassSurface)
                    .border(1.dp, esc.cardBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ModePill(
                    label = "TRACKER & MILESTONES",
                    icon = Icons.Filled.Shield,
                    selected = selectedTab == 0,
                    activeColor = esc.accent,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f).testTag("nofap_tab_tracker")
                )
                ModePill(
                    label = "SCIENCE TIMELINE",
                    icon = Icons.Filled.Science,
                    selected = selectedTab == 1,
                    activeColor = esc.secondary,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f).testTag("nofap_tab_science")
                )
            }
        }

        if (selectedTab == 0) {
            // Distinguish Pornography Abstinence vs Masturbation Abstinence
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Personal Commitment Track",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TrackSelectorCard(
                            title = "Pornography-Free",
                            subtitle = "Core focus",
                            days = state.pornStreakDays,
                            selected = activeTrack == "PORN",
                            accent = esc.accent,
                            onClick = { activeTrack = "PORN" },
                            modifier = Modifier.weight(1f)
                        )
                        if (state.settings.trackMasturbationSeparately) {
                            TrackSelectorCard(
                                title = "Masturbation-Free",
                                subtitle = "Optional track",
                                days = state.moStreakDays,
                                selected = activeTrack == "MO",
                                accent = esc.secondary,
                                onClick = { activeTrack = "MO" },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Text(
                        text = "Note: Pornography abstinence and masturbation abstinence are tracked separately because they are not scientifically or behaviorally identical.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            // Prominent DAY XX Ring Hero
            item {
                val trackAccent = if (activeTrack == "PORN") esc.accent else esc.secondary
                GlassCard(
                    glowColor = trackAccent,
                    contentPadding = PaddingValues(vertical = 22.dp, horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (activeTrack == "PORN") "PORNOGRAPHY ABSTINENCE" else "MASTURBATION ABSTINENCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = trackAccent,
                            letterSpacing = 1.4.sp
                        )
                        Spacer(Modifier.height(14.dp))
                        GlowingProgressRing(
                            progress = milestoneProgress,
                            size = 196.dp,
                            strokeWidth = 14.dp,
                            primaryColor = trackAccent,
                            secondaryColor = esc.success
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "DAY ${streakDays.toString().padStart(2, '0')}",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$streakDays ${if (streakDays == 1) "day" else "days"} of commitment",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MiniStreakStat("START DATE", DateUtil.formatShortDate(startDateKey), TextPrimary)
                            MiniStreakStat("BEST STREAK", "${bestStreak}d", esc.warning)
                            MiniStreakStat("TRACKED", "${state.totalDaysTracked}d", esc.success)
                        }

                        Spacer(Modifier.height(14.dp))
                        if (nextMilestone != null) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Next milestone: ${nextMilestone.title}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        "${nextMilestone.days - streakDays}d left",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = trackAccent
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                EscapeLinearProgress(progress = milestoneProgress, height = 7.dp, startColor = trackAccent, endColor = esc.success)
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showEventDialog = "RELAPSE" },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, esc.warning.copy(alpha = 0.65f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("nofap_log_relapse_button")
                            ) {
                                Text("Log Setback", color = esc.warning, style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { showEventDialog = "RESET" },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, esc.cardBorder),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("nofap_reset_button")
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reset", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Recent 14-day Mini Commitment Strip
            item {
                val recentKeys = remember(state.todayKey) { (13 downTo 0).map { DateUtil.addDays(state.todayKey, -it) } }
                val relapseDates = state.noFapEvents
                    .filter { it.trackType == activeTrack || it.trackType == "BOTH" }
                    .map { it.dateKey }.toSet()

                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    Text("LAST 14 DAYS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        recentKeys.forEach { dk ->
                            val isBeforeStart = DateUtil.daysBetween(startDateKey, dk) < 0
                            val isRelapse = dk in relapseDates
                            val color = when {
                                isRelapse -> esc.penalty
                                !isBeforeStart -> esc.success
                                else -> esc.cardBorder.copy(alpha = 0.45f)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(color.copy(alpha = if (isRelapse || !isBeforeStart) 0.85f else 0.35f))
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = DateUtil.dayNumber(dk).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (dk == state.todayKey) esc.accent else TextMuted,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }

            // Milestone Badges (all 11)
            item {
                Text(
                    "MOTIVATIONAL MILESTONES (not biological deadlines)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameCatalog.noFapMilestones.forEach { m ->
                        val unlocked = bestStreak >= m.days || streakDays >= m.days
                        Column(
                            modifier = Modifier
                                .width(116.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (unlocked) esc.accentContainer.copy(alpha = 0.7f) else esc.glassSurface)
                                .border(
                                    1.dp,
                                    if (unlocked) esc.accent.copy(alpha = 0.7f) else esc.cardBorder.copy(alpha = 0.5f),
                                    RoundedCornerShape(16.dp)
                                )
                                .alpha(if (unlocked) 1f else 0.52f)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) esc.accent.copy(alpha = 0.22f) else esc.surfaceHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (unlocked) IconMapper.iconFor(m.iconKey) else Icons.Filled.Lock,
                                    contentDescription = m.title,
                                    tint = if (unlocked) esc.accent else TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("DAY ${m.days}", style = MaterialTheme.typography.labelSmall, color = if (unlocked) esc.accent else TextMuted)
                            Text(
                                m.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (unlocked) TextPrimary else TextMuted,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // Historical Streak Records
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = esc.secondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("HISTORICAL STREAK RECORDS", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                }
            }
            if (state.streakRecords.isEmpty()) {
                item {
                    GlassCard(contentPadding = PaddingValues(16.dp)) {
                        Text(
                            "No archived streaks yet. Your active streak is preserved automatically if you ever log a setback or reset.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            } else {
                items(state.streakRecords, key = { it.id }) { rec ->
                    GlassCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${if (rec.trackType == "MO") "Masturbation" else "Pornography"} • ${rec.daysCount} days",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${DateUtil.formatShortDate(rec.startDateKey)} → ${DateUtil.formatShortDate(rec.endDateKey)} • ${rec.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = esc.secondary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Commitment Statement Footer
            item {
                GlassCard(glowColor = esc.secondary.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
                    Text("MY COMMITMENT", style = MaterialTheme.typography.labelSmall, color = esc.secondary)
                    Spacer(Modifier.height(4.dp))
                    Text(state.settings.commitmentStatement, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
            }
        } else {
            // SCIENCE & HABIT CHANGE TIMELINE
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "YOUR PROGRESS — SCIENCE & HABIT CHANGE",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = ScienceContent.MYTH_VS_FACT_SUMMARY,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Permanent Disclaimer
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = esc.warningContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, esc.warning.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = esc.warning, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("IMPORTANT DISCLAIMER", style = MaterialTheme.typography.labelSmall, color = esc.warning)
                            Spacer(Modifier.height(4.dp))
                            Text(ScienceContent.DISCLAIMER, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                }
            }

            items(ScienceContent.timeline, key = { it.dayRange }) { entry ->
                ScienceTimelineCard(
                    entry = entry,
                    isActiveStage = state.pornStreakDays >= entry.minDay
                )
            }

            // Research References
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = esc.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("CREDIBLE REFERENCES", style = MaterialTheme.typography.labelMedium, color = esc.accent)
                }
            }
            items(ScienceContent.references, key = { it.source }) { ref ->
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    Text(ref.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(2.dp))
                    Text(ref.source, style = MaterialTheme.typography.labelSmall, color = esc.accent)
                    Spacer(Modifier.height(4.dp))
                    Text(ref.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    showEventDialog?.let { eventType ->
        var triggerNote by remember { mutableStateOf("") }
        var resetBoth by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showEventDialog = null },
            containerColor = esc.surfaceHigh,
            title = {
                Text(
                    if (eventType == "RELAPSE") "Log Setback & Restart" else "Confirm Streak Reset",
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "A setback does not erase your progress. Historical streak records and all unlocked badges are preserved.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = triggerNote,
                        onValueChange = { triggerNote = it },
                        label = { Text("What triggered this? (optional)") },
                        placeholder = { Text("e.g., stress, boredom, late-night phone") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.settings.trackMasturbationSeparately) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { resetBoth = !resetBoth }
                                .padding(vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (resetBoth) esc.accent else Color.Transparent)
                                    .border(1.5.dp, esc.accent, RoundedCornerShape(5.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Also reset the other track", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val track = if (resetBoth) "BOTH" else activeTrack
                        onLogRelapseOrReset(track, eventType, triggerNote)
                        showEventDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = esc.warning, contentColor = TextOnAccent)
                ) {
                    Text("Confirm Restart")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEventDialog = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) activeColor.copy(alpha = 0.2f) else Color.Transparent)
            .border(
                if (selected) BorderStroke(1.dp, activeColor.copy(alpha = 0.65f))
                else BorderStroke(0.dp, Color.Transparent),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) activeColor else TextSecondary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) activeColor else TextSecondary,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun TrackSelectorCard(
    title: String,
    subtitle: String,
    days: Int,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        glowColor = if (selected) accent else null,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick,
        modifier = modifier
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = if (selected) accent else TextPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Spacer(Modifier.height(6.dp))
        Text("DAY ${days.toString().padStart(2, '0')}", style = MaterialTheme.typography.labelLarge, color = if (selected) accent else TextSecondary)
    }
}

@Composable
private fun MiniStreakStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun ScienceTimelineCard(entry: ScienceTimelineEntry, isActiveStage: Boolean) {
    val esc = LocalEscapeColors.current
    var expanded by remember { mutableStateOf(entry.minDay == 1) }
    val labelColor = when (entry.label) {
        EvidenceLabel.SUPPORTED -> esc.success
        EvidenceLabel.INDIVIDUAL -> esc.accent
        EvidenceLabel.NOT_ESTABLISHED -> esc.warning
    }

    GlassCard(
        glowColor = if (isActiveStage) labelColor.copy(alpha = 0.65f) else null,
        contentPadding = PaddingValues(14.dp),
        onClick = { expanded = !expanded }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(listOf(labelColor.copy(alpha = 0.25f), esc.surfaceHigh))
                        )
                        .border(1.dp, labelColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(entry.dayRange, style = MaterialTheme.typography.labelSmall, color = labelColor, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.focusArea, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(entry.label.text, style = MaterialTheme.typography.labelSmall, color = labelColor)
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = TextSecondary
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Possible progress: ${entry.possibleProgress}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                Text("Evidence status: ${entry.evidenceStatus}", style = MaterialTheme.typography.bodySmall, color = labelColor)
                Text(entry.explanation, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Surface(
                    color = esc.accentContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Practical step: ${entry.actionTip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = esc.accent,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
