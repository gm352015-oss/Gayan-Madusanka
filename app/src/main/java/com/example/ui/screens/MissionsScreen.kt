package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityDefinitionEntity
import com.example.data.local.MissionDefinitionEntity
import com.example.domain.DateUtil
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
import java.util.UUID

@Composable
fun MissionsScreen(
    state: EscapeUiState,
    onSelectDate: (String) -> Unit,
    onToggleActivity: (ActivityDefinitionEntity, String) -> Unit,
    onLogPenalty: (ActivityDefinitionEntity, String) -> Unit,
    onToggleMission: (MissionDefinitionEntity) -> Unit,
    onSaveActivity: (ActivityDefinitionEntity) -> Unit,
    onDeleteActivity: (String) -> Unit,
    onSaveMission: (MissionDefinitionEntity) -> Unit,
    onDeleteMission: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val esc = LocalEscapeColors.current
    var selectedSection by remember { mutableIntStateOf(0) } // 0=Scorecard+, 1=Missions, 2=Penalties
    var penaltyDialogActivity by remember { mutableStateOf<ActivityDefinitionEntity?>(null) }
    var editingMission by remember { mutableStateOf<MissionDefinitionEntity?>(null) }
    var showAddMission by remember { mutableStateOf(false) }
    var showAddActivity by remember { mutableStateOf(false) }
    var addActivityIsNeg by remember { mutableStateOf(false) }

    val positiveActivities = state.activities.filter { !it.isNegative && it.isEnabled }
    val negativeActivities = state.activities.filter { it.isNegative && it.isEnabled }
    val loggedActivityIds = state.selectedDayLogs.map { it.activityId }.toSet()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Daily Operations",
                title = "Missions & Scorecard",
                trailing = {
                    IconButton(
                        onClick = {
                            if (selectedSection == 1) showAddMission = true
                            else {
                                addActivityIsNeg = selectedSection == 2
                                showAddActivity = true
                            }
                        },
                        modifier = Modifier.testTag("add_mission_or_activity_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(esc.accentContainer)
                                .border(1.dp, esc.accent.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add custom item", tint = esc.accent)
                        }
                    }
                }
            )
        }

        // Date switcher (allows editing accidental entries on past dates too)
        item {
            GlassCard(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onSelectDate(DateUtil.addDays(state.selectedDateKey, -1)) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day", tint = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (state.selectedDateKey == state.todayKey) "TODAY" else DateUtil.dayOfWeekShort(state.selectedDateKey).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = esc.accent
                        )
                        Text(
                            text = DateUtil.formatReadableDate(state.selectedDateKey),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = DateUtil.addDays(state.selectedDateKey, 1)
                            if (DateUtil.daysBetween(next, state.todayKey) >= 0) onSelectDate(next)
                        },
                        enabled = state.selectedDateKey != state.todayKey
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next day",
                            tint = if (state.selectedDateKey != state.todayKey) TextPrimary else TextMuted
                        )
                    }
                }
            }
        }

        // Separate Positive / Negative / Net summary bar
        item {
            GlassCard(glowColor = esc.accent, contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ScoreColumn("POSITIVE", "+${state.selectedDaySummary.positivePoints}", esc.success)
                    ScoreColumn("PENALTIES", "-${state.selectedDaySummary.negativePoints}", esc.penalty)
                    ScoreColumn("NET SCORE", "${state.selectedDaySummary.netScore}", esc.accent)
                }
                Spacer(Modifier.height(10.dp))
                EscapeLinearProgress(
                    progress = state.selectedDaySummary.completionPercent / 100f,
                    height = 7.dp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Net Score = Positive − Penalties (minimum 0). Tap any completed item to undo or edit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        // Segmented Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(esc.glassSurface)
                    .border(1.dp, esc.cardBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SegmentTab(
                    title = "POSITIVE (${positiveActivities.size})",
                    selected = selectedSection == 0,
                    activeColor = esc.success,
                    onClick = { selectedSection = 0 },
                    modifier = Modifier.weight(1f).testTag("tab_positive_scorecard")
                )
                SegmentTab(
                    title = "MISSIONS (${state.missions.size})",
                    selected = selectedSection == 1,
                    activeColor = esc.accent,
                    onClick = { selectedSection = 1 },
                    modifier = Modifier.weight(1f).testTag("tab_daily_missions")
                )
                SegmentTab(
                    title = "PENALTY (${negativeActivities.size})",
                    selected = selectedSection == 2,
                    activeColor = esc.penalty,
                    onClick = { selectedSection = 2 },
                    modifier = Modifier.weight(1f).testTag("tab_penalties")
                )
            }
        }

        when (selectedSection) {
            0 -> {
                items(positiveActivities, key = { it.id }) { act ->
                    val isDone = act.id in loggedActivityIds
                    ScorecardItemRow(
                        title = act.title,
                        subtitle = act.description,
                        pointsLabel = "+${act.points}",
                        category = act.category,
                        iconKey = act.iconKey,
                        isCompleted = isDone,
                        isNegative = false,
                        isCustom = !act.isDefault,
                        onToggle = { onToggleActivity(act, "") },
                        onDelete = if (!act.isDefault) ({ onDeleteActivity(act.id) }) else null
                    )
                }
            }
            1 -> {
                items(state.missions, key = { it.id }) { mission ->
                    val isDone = mission.id in state.todayCompletedMissionIds
                    MissionBoardCard(
                        mission = mission,
                        isCompleted = isDone,
                        onToggle = { onToggleMission(mission) },
                        onEdit = { editingMission = mission }
                    )
                }
            }
            else -> {
                item {
                    Surface(
                        color = esc.warningContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, esc.warning.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = esc.warning, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Log setbacks manually for honest awareness — never self-hatred. Tap any logged entry to remove it.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
                items(negativeActivities, key = { it.id }) { act ->
                    val isLogged = act.id in loggedActivityIds
                    ScorecardItemRow(
                        title = act.title,
                        subtitle = act.description,
                        pointsLabel = "-${act.points}",
                        category = act.category,
                        iconKey = act.iconKey,
                        isCompleted = isLogged,
                        isNegative = true,
                        isCustom = !act.isDefault,
                        onToggle = {
                            if (isLogged) {
                                onToggleActivity(act, "")
                            } else {
                                penaltyDialogActivity = act
                            }
                        },
                        onDelete = if (!act.isDefault) ({ onDeleteActivity(act.id) }) else null
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    penaltyDialogActivity?.let { act ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { penaltyDialogActivity = null },
            containerColor = esc.surfaceHigh,
            title = { Text("Log Penalty (-${act.points} pts)", color = TextPrimary) },
            text = {
                Column {
                    Text(act.title, style = MaterialTheme.typography.titleMedium, color = esc.penalty)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Honest accountability builds awareness. Optionally note what triggered this so you can spot patterns.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Optional trigger note") },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLogPenalty(act, note)
                        penaltyDialogActivity = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = esc.penalty, contentColor = Color.White)
                ) {
                    Text("Record (-${act.points})")
                }
            },
            dismissButton = {
                TextButton(onClick = { penaltyDialogActivity = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showAddMission || editingMission != null) {
        MissionEditorDialog(
            initial = editingMission,
            onDismiss = {
                showAddMission = false
                editingMission = null
            },
            onSave = { m ->
                onSaveMission(m)
                showAddMission = false
                editingMission = null
            },
            onDelete = editingMission?.let { m ->
                {
                    onDeleteMission(m.id)
                    editingMission = null
                }
            }
        )
    }

    if (showAddActivity) {
        AddActivityDialog(
            isNegative = addActivityIsNeg,
            onDismiss = { showAddActivity = false },
            onSave = { act ->
                onSaveActivity(act)
                showAddActivity = false
            }
        )
    }
}

@Composable
private fun ScoreColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun SegmentTab(
    title: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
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
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) activeColor else TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ScorecardItemRow(
    title: String,
    subtitle: String,
    pointsLabel: String,
    category: String,
    iconKey: String,
    isCompleted: Boolean,
    isNegative: Boolean,
    isCustom: Boolean,
    onToggle: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val esc = LocalEscapeColors.current
    val tone = if (isNegative) esc.penalty else esc.success

    GlassCard(
        glowColor = if (isCompleted) tone else null,
        contentPadding = PaddingValues(14.dp),
        onClick = onToggle,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scorecard_item_${title.take(12).lowercase().replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isCompleted) tone.copy(alpha = 0.22f) else esc.surfaceHigh)
                    .border(
                        1.dp,
                        if (isCompleted) tone else esc.cardBorder,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompleted && !isNegative) Icons.Filled.Check else IconMapper.iconFor(iconKey),
                    contentDescription = title,
                    tint = if (isCompleted) tone else TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCompleted) tone else TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isCompleted) {
                        if (isNegative) "Logged today — tap to undo" else "Completed — tap to undo"
                    } else subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = tone.copy(alpha = if (isCompleted) 0.25f else 0.12f),
                    border = BorderStroke(1.dp, tone.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = pointsLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = tone,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(category.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            if (isCustom && onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete custom item", tint = TextMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun MissionBoardCard(
    mission: MissionDefinitionEntity,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {
    val esc = LocalEscapeColors.current
    val accent = if (isCompleted) esc.success else esc.accent

    GlassCard(
        glowColor = if (isCompleted) esc.success else esc.accent.copy(alpha = 0.4f),
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(mission.codeLabel, style = MaterialTheme.typography.labelSmall, color = accent)
                Spacer(Modifier.width(8.dp))
                Text("• ${mission.scheduleLabel}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Customize mission", tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.5.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Filled.Check else IconMapper.iconFor(mission.iconKey),
                    contentDescription = mission.title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(mission.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text(mission.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Surface(
                color = accent.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "+${mission.rewardPoints}",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        EscapeLinearProgress(progress = if (isCompleted) 1f else 0f, height = 6.dp, startColor = accent, endColor = esc.secondary)
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (isCompleted) "STATUS: COMPLETED" else "STATUS: READY TO CLAIM (tap card)",
            style = MaterialTheme.typography.labelSmall,
            color = if (isCompleted) esc.success else TextMuted
        )
    }
}

@Composable
private fun MissionEditorDialog(
    initial: MissionDefinitionEntity?,
    onDismiss: () -> Unit,
    onSave: (MissionDefinitionEntity) -> Unit,
    onDelete: (() -> Unit)?
) {
    val esc = LocalEscapeColors.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    var points by remember { mutableStateOf((initial?.rewardPoints ?: 15).toString()) }
    var schedule by remember { mutableStateOf(initial?.scheduleLabel ?: "Daily") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = esc.surfaceHigh,
        title = { Text(if (initial == null) "New Mission" else "Edit Mission", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Mission name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = points, onValueChange = { points = it.filter(Char::isDigit) }, label = { Text("Points") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    if (cleanTitle.isNotEmpty()) {
                        onSave(
                            MissionDefinitionEntity(
                                id = initial?.id ?: "mission_${UUID.randomUUID().toString().take(6)}",
                                codeLabel = initial?.codeLabel ?: "CUSTOM",
                                title = cleanTitle.uppercase(),
                                description = desc.trim().ifEmpty { "Daily discipline mission" },
                                rewardPoints = points.toIntOrNull()?.coerceIn(1, 200) ?: 10,
                                scheduleLabel = schedule.trim().ifEmpty { "Daily" },
                                linkedActivityId = initial?.linkedActivityId,
                                iconKey = initial?.iconKey ?: "bolt",
                                sortOrder = initial?.sortOrder ?: 99
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = esc.accent, contentColor = TextOnAccent)
            ) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Delete", color = esc.penalty) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
            }
        }
    )
}

@Composable
private fun AddActivityDialog(
    isNegative: Boolean,
    onDismiss: () -> Unit,
    onSave: (ActivityDefinitionEntity) -> Unit
) {
    val esc = LocalEscapeColors.current
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var points by remember { mutableStateOf(if (isNegative) "10" else "15") }
    var category by remember { mutableStateOf(if (isNegative) "Habit" else "Custom") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = esc.surfaceHigh,
        title = { Text(if (isNegative) "Add Penalty Behavior" else "Add Positive Activity", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Short description") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = points, onValueChange = { points = it.filter(Char::isDigit) }, label = { Text("Points") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = title.trim()
                    if (clean.isNotEmpty()) {
                        onSave(
                            ActivityDefinitionEntity(
                                id = "custom_${UUID.randomUUID().toString().take(8)}",
                                title = clean,
                                description = desc.trim().ifEmpty { if (isNegative) "Manual penalty" else "Custom positive habit" },
                                points = points.toIntOrNull()?.coerceIn(1, 200) ?: 10,
                                isNegative = isNegative,
                                category = category.trim().ifEmpty { "Custom" },
                                iconKey = if (isNegative) "smartphone" else "bolt",
                                isEnabled = true,
                                isDefault = false,
                                sortOrder = 99
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isNegative) esc.penalty else esc.success,
                    contentColor = if (isNegative) Color.White else TextOnAccent
                )
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
