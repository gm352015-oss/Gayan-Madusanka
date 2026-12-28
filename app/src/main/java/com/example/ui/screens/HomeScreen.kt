package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.GameCatalog
import com.example.ui.components.AnimatedXpCounter
import com.example.ui.components.EscapeLinearProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.GlobalMuteButton
import com.example.ui.components.GlowingProgressRing
import com.example.ui.components.IconMapper
import com.example.ui.theme.LocalEscapeColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.EscapeUiState

@Composable
fun HomeScreen(
    state: EscapeUiState,
    onNavigate: (AppTab) -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esc = LocalEscapeColors.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_horizon_1798392401565)
    } else null
    val unlockedIds = state.unlockedAchievements.map { it.id }.toSet()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Hero Horizon Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(212.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_hero_horizon_1798392401565,
                contentDescription = "The Great Escape horizon",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                esc.voidBg.copy(alpha = 0.65f),
                                esc.bg.copy(alpha = 0.45f),
                                esc.bg
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WELCOME BACK, ${state.settings.displayName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = esc.accent,
                            letterSpacing = 1.4.sp
                        )
                        Text(
                            text = "THE GREAT ESCAPE",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    GlobalMuteButton(
                        isAudioOn = state.settings.sfxEnabled || state.settings.ambientEnabled,
                        onToggle = onToggleMute
                    )
                }

                // Level + XP Card strip inside hero
                GlassCard(
                    glowColor = esc.accent,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    onClick = { onNavigate(AppTab.PROGRESS) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(listOf(esc.accent, esc.secondary))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = IconMapper.iconFor(state.levelProgress.level.badgeIcon),
                                contentDescription = "Level badge",
                                tint = TextOnAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LVL ${state.levelProgress.level.level} • ${state.levelProgress.level.title.uppercase()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (state.levelProgress.nextLevel != null) {
                                        "${state.levelProgress.totalXp} XP"
                                    } else {
                                        "MAX • ${state.levelProgress.totalXp} XP"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = esc.accent
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            EscapeLinearProgress(progress = state.levelProgress.progressFraction, height = 7.dp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (state.levelProgress.nextLevel != null) {
                                    "${state.levelProgress.xpForNextLevel} XP to Level ${state.levelProgress.nextLevel.level} (${state.levelProgress.nextLevel.title})"
                                } else {
                                    "You reached the summit. Maintain the rhythm."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Central Animated Daily Completion Ring
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassCard(
                glowColor = esc.secondary,
                contentPadding = PaddingValues(vertical = 20.dp, horizontal = 18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TODAY'S MISSION COMPLETION",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    GlowingProgressRing(
                        progress = state.todaySummary.completionPercent / 100f,
                        size = 204.dp,
                        strokeWidth = 15.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AnimatedXpCounter(
                                value = state.todaySummary.completionPercent,
                                suffix = "%",
                                style = MaterialTheme.typography.displayLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "${state.todaySummary.completedCount} / ${state.todaySummary.totalActivePositiveTasks} tasks",
                                style = MaterialTheme.typography.labelMedium,
                                color = esc.accent
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                color = esc.successContainer,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, esc.success.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "NET ${state.todaySummary.netScore} PTS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = esc.success,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "\"${state.motivationalMessage}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MiniScorePill("EARNED", "+${state.todaySummary.positivePoints}", esc.success)
                        MiniScorePill("PENALTY", "-${state.todaySummary.negativePoints}", esc.penalty)
                        MiniScorePill("TOTAL PTS", "${state.totalDisciplinePoints}", esc.accent)
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onNavigate(AppTab.MISSIONS) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = esc.accent,
                            contentColor = TextOnAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_open_missions_button")
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("OPEN DAILY SCORECARD", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Weekly Target 200 Points Card
        GlassCard(
            glowColor = if (state.currentWeeklySummary.targetReached) esc.success else esc.accent,
            onClick = { onNavigate(AppTab.PROGRESS) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = if (state.currentWeeklySummary.targetReached) esc.success else esc.warning,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "WEEKLY TARGET",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                Text(
                    text = "${state.currentWeeklySummary.netScore} / ${state.currentWeeklySummary.targetPoints} PTS",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (state.currentWeeklySummary.targetReached) esc.success else esc.accent
                )
            }
            Spacer(Modifier.height(8.dp))
            EscapeLinearProgress(
                progress = state.currentWeeklySummary.progressFraction,
                startColor = if (state.currentWeeklySummary.targetReached) esc.success else esc.accent,
                endColor = if (state.currentWeeklySummary.targetReached) esc.accent else esc.secondary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (state.currentWeeklySummary.targetReached) {
                    "WEEKLY CHAMPION! Reward unlocked: ${state.currentWeekReward?.rewardTitle ?: state.settings.defaultWeeklyReward}"
                } else {
                    "${state.currentWeeklySummary.remainingToTarget} pts remaining • ${state.currentWeeklySummary.label}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (state.currentWeeklySummary.targetReached) esc.success else TextSecondary
            )
        }

        Spacer(Modifier.height(14.dp))

        // Key RPG Stats Grid (2x2)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardStatTile(
                label = "NOFAP STREAK",
                value = "DAY ${state.pornStreakDays.toString().padStart(2, '0')}",
                sub = "Pornography abstinence",
                icon = Icons.Filled.Shield,
                accent = esc.accent,
                onClick = { onNavigate(AppTab.NOFAP) },
                modifier = Modifier.weight(1f)
            )
            DashboardStatTile(
                label = "PERSONAL BEST",
                value = "${state.pornBestStreak}d",
                sub = "Longest streak record",
                icon = Icons.Filled.LocalFireDepartment,
                accent = esc.warning,
                onClick = { onNavigate(AppTab.NOFAP) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardStatTile(
                label = "THIS MONTH",
                value = "${state.daysCompletedThisMonth}d",
                sub = "Days with logged wins",
                icon = Icons.Filled.CalendarMonth,
                accent = esc.success,
                onClick = { onNavigate(AppTab.PROGRESS) },
                modifier = Modifier.weight(1f)
            )
            DashboardStatTile(
                label = "WEEKLY SCORE",
                value = "${state.currentWeeklySummary.netScore}",
                sub = "${state.currentWeeklySummary.completionPercent}% of goal",
                icon = Icons.Filled.TrendingUp,
                accent = esc.secondary,
                onClick = { onNavigate(AppTab.PROGRESS) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(20.dp))

        // Achievement Badges Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ACHIEVEMENT BADGES (${unlockedIds.size}/${GameCatalog.achievements.size})",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onNavigate(AppTab.PROGRESS) }
                    .padding(horizontal = 6.dp, vertical = 12.dp)
            ) {
                Text("View all", style = MaterialTheme.typography.labelSmall, color = esc.accent)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = esc.accent, modifier = Modifier.size(14.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GameCatalog.achievements.take(8).forEach { badge ->
                val unlocked = badge.id in unlockedIds
                val badgeAccent = if (unlocked) esc.accent else TextMuted
                Column(
                    modifier = Modifier
                        .width(84.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (unlocked) esc.accentContainer.copy(alpha = 0.65f) else esc.glassSurface)
                        .border(
                            1.dp,
                            if (unlocked) esc.accent.copy(alpha = 0.6f) else esc.cardBorder.copy(alpha = 0.45f),
                            RoundedCornerShape(16.dp)
                        )
                        .alpha(if (unlocked) 1f else 0.55f)
                        .clickable { onNavigate(AppTab.PROGRESS) }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (unlocked) esc.accent.copy(alpha = 0.2f) else esc.surfaceHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (unlocked) IconMapper.iconFor(badge.iconKey) else Icons.Filled.Lock,
                            contentDescription = badge.title,
                            tint = badgeAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = badge.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unlocked) TextPrimary else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Core Philosophy Footer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(esc.secondaryContainer.copy(alpha = 0.35f))
                .border(1.dp, esc.secondary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = esc.secondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Consistency over perfection. Every disciplined choice counts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun MiniScorePill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun DashboardStatTile(
    label: String,
    value: String,
    sub: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        glowColor = accent.copy(alpha = 0.5f),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(sub, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
