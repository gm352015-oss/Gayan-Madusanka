package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AchievementToastBanner
import com.example.ui.components.CelebrationOverlayDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.NoFapScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.LocalEscapeColors
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TheGreatEscapeTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.EscapeViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val viewModel: EscapeViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            TheGreatEscapeTheme(preset = state.themePreset) {
                GreatEscapeApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItem(AppTab.HOME, "HOME", Icons.Filled.Home, Icons.Outlined.Home),
    NavItem(AppTab.MISSIONS, "MISSIONS", Icons.Filled.Bolt, Icons.Outlined.Bolt),
    NavItem(AppTab.NOFAP, "NOFAP", Icons.Filled.Shield, Icons.Outlined.Shield),
    NavItem(AppTab.PROGRESS, "PROGRESS", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    NavItem(AppTab.PROFILE, "PROFILE", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
private fun GreatEscapeApp(viewModel: EscapeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val esc = LocalEscapeColors.current

    // Return to HOME from secondary tabs on system back
    BackHandler(enabled = state.activeTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    // Auto-dismiss transient toast banner after 3 seconds
    LaunchedEffect(state.statusBanner) {
        if (state.statusBanner != null) {
            delay(3000L)
            viewModel.dismissToast()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(esc.voidBg, esc.bg, esc.voidBg)
                )
            )
    ) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    Box {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = esc.cardBorder.copy(alpha = 0.65f),
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                        NavigationBar(
                            containerColor = esc.voidBg.copy(alpha = 0.96f),
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = state.activeTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = esc.accent,
                                        selectedTextColor = esc.accent,
                                        indicatorColor = esc.accentContainer,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${item.tab.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = esc.voidBg.copy(alpha = 0.96f),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = state.activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = esc.accent,
                                    selectedTextColor = esc.accent,
                                    indicatorColor = esc.accentContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("rail_${item.tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                        Crossfade(
                            targetState = state.activeTab,
                            animationSpec = tween(220),
                            label = "tab_crossfade"
                        ) { tab ->
                            when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    state = state,
                                    onNavigate = viewModel::selectTab,
                                    onToggleMute = viewModel::toggleGlobalMute
                                )
                                AppTab.MISSIONS -> MissionsScreen(
                                    state = state,
                                    onSelectDate = viewModel::selectDate,
                                    onToggleActivity = viewModel::toggleActivity,
                                    onLogPenalty = viewModel::logPenalty,
                                    onToggleMission = viewModel::toggleMission,
                                    onSaveActivity = viewModel::saveActivity,
                                    onDeleteActivity = viewModel::deleteActivity,
                                    onSaveMission = viewModel::saveMission,
                                    onDeleteMission = viewModel::deleteMission
                                )
                                AppTab.NOFAP -> NoFapScreen(
                                    state = state,
                                    onLogRelapseOrReset = viewModel::logNoFapRelapseOrReset
                                )
                                AppTab.PROGRESS -> ProgressScreen(
                                    state = state,
                                    onShiftMonth = viewModel::shiftCalendarMonth,
                                    onSaveDailyNote = viewModel::saveDailyNote,
                                    onUpdateWeeklyReward = viewModel::updateWeeklyRewardTitle,
                                    onClaimWeeklyReward = viewModel::claimWeeklyReward,
                                    onJumpToDate = { dk ->
                                        viewModel.selectDate(dk)
                                        viewModel.selectTab(AppTab.MISSIONS)
                                    }
                                )
                                AppTab.PROFILE -> ProfileScreen(
                                    state = state,
                                    onUpdateSettings = viewModel::updateSettings,
                                    onExportJson = viewModel::exportBackupJson,
                                    onImportJson = viewModel::importBackupJson,
                                    onClearBackupMessage = viewModel::clearBackupMessage,
                                    onResetAllData = viewModel::resetAllData
                                )
                            }
                        }
                    }

                    AchievementToastBanner(
                        toast = state.statusBanner,
                        onDismiss = viewModel::dismissToast,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .widthIn(max = 520.dp)
                    )
                }
            }
        }
    }

    state.activeOverlay?.let { event ->
        CelebrationOverlayDialog(
            event = event,
            onDismiss = viewModel::dismissOverlay
        )
    }
}
