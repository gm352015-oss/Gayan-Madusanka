package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.LocalEscapeColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CelebrationEvent
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    glowColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val esc = LocalEscapeColors.current
    val shape = RoundedCornerShape(20.dp)
    val borderBrush = if (glowColor != null) {
        Brush.linearGradient(
            listOf(glowColor.copy(alpha = 0.65f), esc.cardBorder.copy(alpha = 0.6f), esc.secondary.copy(alpha = 0.35f))
        )
    } else {
        Brush.linearGradient(
            listOf(esc.cardBorder.copy(alpha = 0.85f), esc.cardBorder.copy(alpha = 0.35f))
        )
    }

    val clickableMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        esc.surfaceHigh.copy(alpha = 0.88f),
                        esc.glassSurface.copy(alpha = 0.94f)
                    )
                )
            )
            .border(BorderStroke(1.dp, borderBrush), shape)
            .then(clickableMod)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun GlowingProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    strokeWidth: Dp = 14.dp,
    primaryColor: Color = LocalEscapeColors.current.accent,
    secondaryColor: Color = LocalEscapeColors.current.secondary,
    centerContent: @Composable () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 90f),
        label = "ring_progress"
    )
    val infinite = rememberInfiniteTransition(label = "ring_glow")
    val pulse by infinite.animateFloat(
        initialValue = 0.32f,
        targetValue = 0.60f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_pulse"
    )
    val trackColor = LocalEscapeColors.current.cardBorder.copy(alpha = 0.45f)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx + 6.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // Outer ambient glow
            if (animatedProgress > 0.01f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(primaryColor.copy(alpha = pulse * 0.45f), secondaryColor.copy(alpha = pulse * 0.45f), primaryColor.copy(alpha = pulse * 0.45f))),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx + 10.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Track ring
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Foreground gradient arc
            if (animatedProgress > 0.005f) {
                drawArc(
                    brush = Brush.linearGradient(
                        listOf(primaryColor, secondaryColor, primaryColor),
                        start = Offset(0f, 0f),
                        end = Offset(this.size.width, this.size.height)
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Leading glowing dot
                val angleRad = Math.toRadians((-90f + animatedProgress * 360f).toDouble())
                val radius = arcSize.width / 2f
                val cx = this.size.width / 2f + (radius * cos(angleRad)).toFloat()
                val cy = this.size.height / 2f + (radius * sin(angleRad)).toFloat()
                drawCircle(
                    color = Color.White,
                    radius = strokePx * 0.34f,
                    center = Offset(cx, cy)
                )
            }
        }
        centerContent()
    }
}

@Composable
fun AnimatedXpCounter(
    value: Int,
    suffix: String = "",
    prefix: String = "",
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = TextPrimary
) {
    val animated by animateIntAsState(
        targetValue = value,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "xp_counter"
    )
    Text(
        text = "$prefix$animated$suffix",
        style = style,
        color = color
    )
}

@Composable
fun EscapeLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    startColor: Color = LocalEscapeColors.current.accent,
    endColor: Color = LocalEscapeColors.current.secondary
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(480, easing = FastOutSlowInEasing),
        label = "linear_bar"
    )
    val esc = LocalEscapeColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(esc.cardBorder.copy(alpha = 0.55f))
    ) {
        if (animated > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(height)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(startColor, endColor)))
            )
        }
    }
}

@Composable
fun GlobalMuteButton(
    isAudioOn: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esc = LocalEscapeColors.current
    IconButton(
        onClick = onToggle,
        modifier = modifier.testTag("global_mute_button")
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isAudioOn) esc.accentContainer else esc.surfaceHigh)
                .border(1.dp, if (isAudioOn) esc.accent.copy(alpha = 0.5f) else esc.cardBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isAudioOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                contentDescription = if (isAudioOn) "Mute sound" else "Unmute sound",
                tint = if (isAudioOn) esc.accent else TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val esc = LocalEscapeColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = esc.accent,
                letterSpacing = 1.4.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun AchievementToastBanner(
    toast: CelebrationEvent.Toast?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esc = LocalEscapeColors.current
    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        toast?.let { t ->
            val accent = if (t.isPositive) esc.success else esc.warning
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = esc.surfaceHigh.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable(onClick = onDismiss)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (t.isPositive) Icons.Filled.CheckCircle else Icons.Filled.Info,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(t.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(t.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                    }
                }
            }
        }
    }
}

@Composable
fun ConfettiBurstCanvas(modifier: Modifier = Modifier) {
    val anim = remember { Animatable(0f) }
    val particles = remember {
        val rng = Random(42)
        val palette = listOf(
            Color(0xFF00E5FF),
            Color(0xFF8B5CF6),
            Color(0xFF10B981),
            Color(0xFFF59E0B),
            Color(0xFFFFFFFF)
        )
        List(54) {
            ConfettiParticle(
                xRatio = rng.nextFloat(),
                speed = 0.7f + rng.nextFloat() * 0.9f,
                drift = (rng.nextFloat() - 0.5f) * 140f,
                size = 5f + rng.nextFloat() * 8f,
                color = palette[rng.nextInt(palette.size)]
            )
        }
    }
    LaunchedEffect(Unit) {
        anim.animateTo(1f, animationSpec = tween(2400, easing = LinearEasing))
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        val t = anim.value
        particles.forEach { p ->
            val y = (-0.1f + t * 1.25f * p.speed) * size.height
            val x = p.xRatio * size.width + sin(t * 9f + p.drift) * 28f
            val alpha = (1f - t).coerceIn(0f, 1f)
            drawCircle(
                color = p.color.copy(alpha = alpha),
                radius = p.size,
                center = Offset(x, y)
            )
        }
    }
}

private data class ConfettiParticle(
    val xRatio: Float,
    val speed: Float,
    val drift: Float,
    val size: Float,
    val color: Color
)

@Composable
fun CelebrationOverlayDialog(
    event: CelebrationEvent,
    onDismiss: () -> Unit
) {
    val esc = LocalEscapeColors.current
    Dialog(onDismissRequest = onDismiss) {
        Box(contentAlignment = Alignment.Center) {
            if (event is CelebrationEvent.WeeklyChampion || event is CelebrationEvent.LevelUp) {
                ConfettiBurstCanvas(modifier = Modifier.fillMaxWidth().height(380.dp))
            }
            AnimatedVisibility(visible = true, enter = scaleIn(spring()) + fadeIn()) {
                val (eyebrow, title, body, icon, accent, buttonLabel) = when (event) {
                    is CelebrationEvent.LevelUp -> OverlayCopy(
                        "LEVEL UP",
                        "LEVEL ${event.level.level} — ${event.level.title.uppercase()}",
                        event.level.tagline,
                        IconMapper.iconFor(event.level.badgeIcon),
                        esc.accent,
                        "KEEP CLIMBING"
                    )
                    is CelebrationEvent.WeeklyChampion -> OverlayCopy(
                        "WEEKLY CHAMPION",
                        "${event.netScore} / ${event.target} PTS",
                        "You hit your weekly discipline target! Unlocked reward: ${event.rewardTitle}",
                        Icons.Filled.EmojiEvents,
                        esc.success,
                        "CLAIM VICTORY"
                    )
                    is CelebrationEvent.AchievementUnlocked -> OverlayCopy(
                        "BADGE UNLOCKED",
                        event.title,
                        event.description,
                        IconMapper.iconFor(event.iconKey),
                        esc.secondary,
                        "AWESOME"
                    )
                    is CelebrationEvent.StreakMilestone -> OverlayCopy(
                        "MILESTONE REACHED",
                        "DAY ${event.days} — ${event.title}",
                        event.subtitle,
                        Icons.Filled.Shield,
                        esc.accent,
                        "ONWARD"
                    )
                    is CelebrationEvent.RecoveryMessage -> OverlayCopy(
                        "RESET & REFLECT",
                        "Fresh Start Logged",
                        "A setback does not erase your progress. Identify the trigger, learn from it, and restart. (${event.trackLabel} — previous streak: ${event.previousStreakDays} days preserved in history.)",
                        Icons.Filled.SelfImprovement,
                        esc.warning,
                        "START AGAIN"
                    )
                    is CelebrationEvent.Toast -> OverlayCopy(
                        "UPDATE", event.title, event.subtitle, Icons.Filled.RocketLaunch, esc.accent, "OK"
                    )
                }

                GlassCard(
                    glowColor = accent,
                    contentPadding = PaddingValues(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.16f))
                                .border(2.dp, accent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(38.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(eyebrow, style = MaterialTheme.typography.labelMedium, color = accent, letterSpacing = 1.6.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(22.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("celebration_dismiss_button")
                        ) {
                            Text(buttonLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private data class OverlayCopy(
    val eyebrow: String,
    val title: String,
    val body: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val accent: Color,
    val buttonLabel: String
)
