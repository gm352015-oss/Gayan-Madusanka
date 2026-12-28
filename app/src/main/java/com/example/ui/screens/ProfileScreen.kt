package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserSettingsEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AppThemePreset
import com.example.ui.theme.LocalEscapeColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.EscapeUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    state: EscapeUiState,
    onUpdateSettings: ((UserSettingsEntity) -> UserSettingsEntity) -> Unit,
    onExportJson: ((String) -> Unit) -> Unit,
    onImportJson: (String) -> Unit,
    onClearBackupMessage: () -> Unit,
    onResetAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esc = LocalEscapeColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = state.settings

    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var showGoalsDialog by remember { mutableStateOf(false) }
    var showResetConfirm1 by remember { mutableStateOf(false) }
    var showResetConfirm2 by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        if (uri != null && json != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }
            }
        }
        pendingExportJson = null
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (text != null) {
                    onImportJson(text)
                }
            }
        }
    }

    val avatarPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_avatar_operator_1798392400033)
    } else null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(eyebrow = "Identity & System", title = "Profile & Settings")

        // Operator Profile Card
        GlassCard(glowColor = esc.accent, contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = R.drawable.img_avatar_operator_1798392400033,
                    contentDescription = "Player avatar",
                    placeholder = avatarPreview,
                    error = avatarPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .border(2.dp, esc.accent, CircleShape)
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.displayName, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(
                        "Level ${state.levelProgress.level.level} • ${state.levelProgress.level.title}",
                        style = MaterialTheme.typography.labelLarge,
                        color = esc.accent
                    )
                    Text(
                        "${state.totalXp} Total XP • ${state.totalDaysTracked} days tracked",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { showGoalsDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = esc.accentContainer, contentColor = esc.accent),
                border = BorderStroke(1.dp, esc.accent.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("edit_goals_button")
            ) {
                Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("CUSTOMIZE NAME, GOALS & ROUTINES", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Personal Goals Summary
        GlassCard(contentPadding = PaddingValues(16.dp)) {
            Text("ACTIVE CONFIGURATION", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            ConfigRow("Weekly target", "${s.weeklyTarget} net pts")
            ConfigRow("Sleep target", s.sleepTarget)
            ConfigRow("Korean study target", "${s.koreanTargetMinutes} min / day")
            ConfigRow("NoFap start date", s.pornStartDateKey)
            ConfigRow("Weekly reward", s.defaultWeeklyReward)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Separate Masturbation Track", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text("Recommended for scientific clarity", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                Switch(
                    checked = s.trackMasturbationSeparately,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(trackMasturbationSeparately = checked) }
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = TextOnAccent, checkedTrackColor = esc.accent)
                )
            }
        }

        // Sound & Ambience Controls
        GlassCard(contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = esc.accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("AUDIO & AMBIENCE", style = MaterialTheme.typography.labelMedium, color = esc.accent)
            }
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Sound effects (XP, clicks, fanfare)", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Switch(
                    checked = s.sfxEnabled,
                    onCheckedChange = { en -> onUpdateSettings { it.copy(sfxEnabled = en) } },
                    colors = SwitchDefaults.colors(checkedThumbColor = TextOnAccent, checkedTrackColor = esc.accent)
                )
            }
            Slider(
                value = s.sfxVolume,
                onValueChange = { v -> onUpdateSettings { it.copy(sfxVolume = v) } },
                enabled = s.sfxEnabled,
                colors = SliderDefaults.colors(thumbColor = esc.accent, activeTrackColor = esc.accent)
            )

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = esc.secondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ambient synth drone (optional)", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
                Switch(
                    checked = s.ambientEnabled,
                    onCheckedChange = { en -> onUpdateSettings { it.copy(ambientEnabled = en) } },
                    colors = SwitchDefaults.colors(checkedThumbColor = TextPrimary, checkedTrackColor = esc.secondary)
                )
            }
            Slider(
                value = s.ambientVolume,
                onValueChange = { v -> onUpdateSettings { it.copy(ambientVolume = v) } },
                enabled = s.ambientEnabled,
                colors = SliderDefaults.colors(thumbColor = esc.secondary, activeTrackColor = esc.secondary)
            )
        }

        // Theme Presets
        GlassCard(contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Palette, contentDescription = null, tint = esc.secondary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("ACCENT THEME", style = MaterialTheme.typography.labelMedium, color = esc.secondary)
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppThemePreset.entries.forEach { preset ->
                    val selected = s.themePresetId == preset.id
                    val dotColor = when (preset) {
                        AppThemePreset.CYBER_CYAN -> Color(0xFF00E5FF)
                        AppThemePreset.STEALTH_TEAL -> Color(0xFF2DD4BF)
                        AppThemePreset.SOLAR_AMBER -> Color(0xFFF59E0B)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) dotColor.copy(alpha = 0.16f) else esc.surfaceHigh)
                            .border(1.dp, if (selected) dotColor else esc.cardBorder, RoundedCornerShape(12.dp))
                            .clickable { onUpdateSettings { it.copy(themePresetId = preset.id) } }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(dotColor))
                        Spacer(Modifier.height(6.dp))
                        Text(preset.label, style = MaterialTheme.typography.labelSmall, color = if (selected) dotColor else TextSecondary)
                    }
                }
            }
        }

        // Privacy-First Local JSON Backup
        GlassCard(contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Backup, contentDescription = null, tint = esc.success, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("LOCAL DATA & BACKUPS", style = MaterialTheme.typography.labelMedium, color = esc.success)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "All personal records remain stored strictly on this device. Export or restore a JSON backup anytime.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            state.backupMessage?.let { msg ->
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = esc.accentContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onClearBackupMessage() }
                ) {
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = esc.accent, modifier = Modifier.padding(10.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onExportJson { json ->
                            pendingExportJson = json
                            exportLauncher.launch("the_great_escape_backup.json")
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = esc.success, contentColor = TextOnAccent),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("export_backup_button")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export JSON", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, esc.accent.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("import_backup_button")
                ) {
                    Icon(Icons.Filled.Restore, contentDescription = null, tint = esc.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import", color = esc.accent, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Danger Zone Reset
        GlassCard(glowColor = esc.penalty.copy(alpha = 0.35f), contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = esc.penalty, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("RESET ALL HISTORY", style = MaterialTheme.typography.labelMedium, color = esc.penalty)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Clears all logs, streaks, badges, and notes. Requires two-step confirmation.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { showResetConfirm1 = true },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, esc.penalty.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_all_data_button")
            ) {
                Text("Reset Application Data", color = esc.penalty, style = MaterialTheme.typography.labelLarge)
            }
        }

        // Philosophy Quote
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = esc.surfaceHigh,
            border = BorderStroke(1.dp, esc.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "\"THE GREAT ESCAPE IS NOT ABOUT BECOMING PERFECT. IT IS ABOUT BECOMING MORE CONSISTENT, ONE DAY AT A TIME.\"",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier.padding(16.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
    }

    if (showGoalsDialog) {
        var name by remember { mutableStateOf(s.displayName) }
        var target by remember { mutableStateOf(s.weeklyTarget.toString()) }
        var sleep by remember { mutableStateOf(s.sleepTarget) }
        var korean by remember { mutableStateOf(s.koreanTargetMinutes.toString()) }
        var startDate by remember { mutableStateOf(s.pornStartDateKey) }
        var commitment by remember { mutableStateOf(s.commitmentStatement) }
        var morning by remember { mutableStateOf(s.morningRoutineNote) }
        var night by remember { mutableStateOf(s.nightRoutineNote) }
        var reward by remember { mutableStateOf(s.defaultWeeklyReward) }

        AlertDialog(
            onDismissRequest = { showGoalsDialog = false },
            containerColor = esc.surfaceHigh,
            title = { Text("Customize Profile & Goals", color = TextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = target, onValueChange = { target = it.filter(Char::isDigit) }, label = { Text("Weekly goal") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = korean, onValueChange = { korean = it.filter(Char::isDigit) }, label = { Text("Korean min") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = sleep, onValueChange = { sleep = it }, label = { Text("Sleep target") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start (yyyy-MM-dd)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = commitment, onValueChange = { commitment = it }, label = { Text("NoFap commitment") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = morning, onValueChange = { morning = it }, label = { Text("Morning routine") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = night, onValueChange = { night = it }, label = { Text("Night routine") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reward, onValueChange = { reward = it }, label = { Text("Default weekly reward") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSettings {
                            it.copy(
                                displayName = name.trim().ifEmpty { "Commander" },
                                weeklyTarget = target.toIntOrNull()?.coerceIn(50, 2000) ?: 200,
                                koreanTargetMinutes = korean.toIntOrNull()?.coerceIn(5, 360) ?: 60,
                                sleepTarget = sleep.trim().ifEmpty { "23:00" },
                                pornStartDateKey = if (Regex("\\d{4}-\\d{2}-\\d{2}").matches(startDate.trim())) startDate.trim() else it.pornStartDateKey,
                                commitmentStatement = commitment.trim(),
                                morningRoutineNote = morning.trim(),
                                nightRoutineNote = night.trim(),
                                defaultWeeklyReward = reward.trim().ifEmpty { it.defaultWeeklyReward }
                            )
                        }
                        showGoalsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = esc.accent, contentColor = TextOnAccent)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showGoalsDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    if (showResetConfirm1) {
        AlertDialog(
            onDismissRequest = { showResetConfirm1 = false },
            containerColor = esc.surfaceHigh,
            title = { Text("Are you sure?", color = esc.penalty) },
            text = { Text("This will delete all scores, streaks, badges, and notes stored on this device. Consider exporting a JSON backup first.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm1 = false
                        showResetConfirm2 = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = esc.penalty, contentColor = Color.White)
                ) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm1 = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    if (showResetConfirm2) {
        AlertDialog(
            onDismissRequest = { showResetConfirm2 = false },
            containerColor = esc.surfaceHigh,
            title = { Text("Final Confirmation", color = esc.penalty) },
            text = { Text("Permanently erase all local progress and start over from Level 1?", color = TextPrimary) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm2 = false
                        onResetAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = esc.penalty, contentColor = Color.White)
                ) { Text("Erase Everything") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm2 = false }) { Text("Keep My Data", color = esc.accent) }
            }
        )
    }
}

@Composable
private fun ConfigRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextPrimary, fontWeight = FontWeight.Medium)
    }
}
