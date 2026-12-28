package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BedtimeOff
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PhonelinkErase
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector

object IconMapper {
    fun iconFor(key: String): ImageVector = when (key) {
        "swap" -> Icons.Filled.SwapHoriz
        "translate" -> Icons.Filled.Translate
        "bedtime" -> Icons.Filled.Bedtime
        "bedtime_off" -> Icons.Filled.BedtimeOff
        "fitness" -> Icons.Filled.FitnessCenter
        "wb_sunny" -> Icons.Filled.WbSunny
        "nights_stay" -> Icons.Filled.NightsStay
        "center_focus" -> Icons.Filled.CenterFocusStrong
        "menu_book" -> Icons.AutoMirrored.Filled.MenuBook
        "phonelink_off" -> Icons.Filled.PhonelinkErase
        "directions_run" -> Icons.AutoMirrored.Filled.DirectionsRun
        "edit_note" -> Icons.Filled.EditNote
        "self_improvement" -> Icons.Filled.SelfImprovement
        "event_note" -> Icons.Filled.EventNote
        "verified" -> Icons.Filled.Verified
        "smartphone" -> Icons.Filled.Smartphone
        "visibility_off" -> Icons.Filled.VisibilityOff
        "hourglass" -> Icons.Filled.HourglassBottom
        "flag" -> Icons.Filled.Flag
        "bolt" -> Icons.Filled.Bolt
        "shield" -> Icons.Filled.Shield
        "star" -> Icons.Filled.Star
        "local_fire" -> Icons.Filled.LocalFireDepartment
        "workspace_premium" -> Icons.Filled.WorkspacePremium
        "diamond" -> Icons.Filled.Diamond
        "military_tech" -> Icons.Filled.MilitaryTech
        "auto_awesome" -> Icons.Filled.AutoAwesome
        "rocket" -> Icons.Filled.RocketLaunch
        "emoji_events" -> Icons.Filled.EmojiEvents
        "replay" -> Icons.Filled.Replay
        "eco" -> Icons.Filled.Eco
        "trending_up" -> Icons.AutoMirrored.Filled.TrendingUp
        "psychology" -> Icons.Filled.Psychology
        else -> Icons.Filled.Bolt
    }
}
