package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.local.AchievementEntity
import com.example.data.local.ActivityDefinitionEntity
import com.example.data.local.DailyLogEntryEntity
import com.example.data.local.DailyNoteEntity
import com.example.data.local.EscapeDatabase
import com.example.data.local.MissionCompletionEntity
import com.example.data.local.MissionDefinitionEntity
import com.example.data.local.NoFapEventEntity
import com.example.data.local.SeedDefaults
import com.example.data.local.StreakRecordEntity
import com.example.data.local.UserSettingsEntity
import com.example.data.local.WeeklyRewardEntity
import com.example.data.repository.EscapeRepository
import com.example.data.repository.ToggleResult
import com.example.domain.DateUtil
import com.example.domain.DayScoreSummary
import com.example.domain.GameCatalog
import com.example.domain.GameEngine
import com.example.domain.HabitStat
import com.example.domain.LevelProgress
import com.example.domain.LevelSpec
import com.example.domain.WeeklySummary
import com.example.ui.theme.AppThemePreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val route: String) {
    HOME("home"),
    MISSIONS("missions"),
    NOFAP("nofap"),
    PROGRESS("progress"),
    PROFILE("profile")
}

sealed interface CelebrationEvent {
    data class Toast(val title: String, val subtitle: String, val isPositive: Boolean = true) : CelebrationEvent
    data class LevelUp(val level: LevelSpec) : CelebrationEvent
    data class WeeklyChampion(val netScore: Int, val target: Int, val rewardTitle: String) : CelebrationEvent
    data class AchievementUnlocked(val title: String, val description: String, val iconKey: String) : CelebrationEvent
    data class StreakMilestone(val days: Int, val title: String, val subtitle: String) : CelebrationEvent
    data class RecoveryMessage(val previousStreakDays: Int, val trackLabel: String) : CelebrationEvent
}

data class EscapeUiState(
    val isLoading: Boolean = true,
    val todayKey: String = DateUtil.todayKey(),
    val selectedDateKey: String = DateUtil.todayKey(),
    val settings: UserSettingsEntity = SeedDefaults.defaultSettings(),
    val themePreset: AppThemePreset = AppThemePreset.CYBER_CYAN,
    val activities: List<ActivityDefinitionEntity> = emptyList(),
    val allLogs: List<DailyLogEntryEntity> = emptyList(),
    val selectedDayLogs: List<DailyLogEntryEntity> = emptyList(),
    val selectedDaySummary: DayScoreSummary = DayScoreSummary(
        dateKey = DateUtil.todayKey(),
        positivePoints = 0,
        negativePoints = 0,
        netScore = 0,
        completedCount = 0,
        totalActivePositiveTasks = 0,
        completionPercent = 0,
        penaltyCount = 0,
        performance = com.example.domain.DayPerformance.NO_DATA,
        hasEntries = false
    ),
    val todaySummary: DayScoreSummary = DayScoreSummary(
        dateKey = DateUtil.todayKey(),
        positivePoints = 0,
        negativePoints = 0,
        netScore = 0,
        completedCount = 0,
        totalActivePositiveTasks = 0,
        completionPercent = 0,
        penaltyCount = 0,
        performance = com.example.domain.DayPerformance.NO_DATA,
        hasEntries = false
    ),
    val totalXp: Int = 0,
    val totalDisciplinePoints: Int = 0,
    val levelProgress: LevelProgress = GameEngine.computeLevel(0),
    val currentWeeklySummary: WeeklySummary = WeeklySummary(
        mondayKey = DateUtil.startOfWeekKey(DateUtil.todayKey()),
        weekKey = DateUtil.weekKey(DateUtil.todayKey()),
        label = DateUtil.weekLabel(DateUtil.startOfWeekKey(DateUtil.todayKey())),
        targetPoints = 200,
        positivePoints = 0,
        negativePoints = 0,
        netScore = 0,
        remainingToTarget = 200,
        progressFraction = 0f,
        completionPercent = 0,
        successfulDays = 0,
        targetReached = false,
        dailyScores = emptyList()
    ),
    val currentWeekReward: WeeklyRewardEntity? = null,
    val missions: List<MissionDefinitionEntity> = emptyList(),
    val todayCompletedMissionIds: Set<String> = emptySet(),
    val pornStreakDays: Int = 1,
    val moStreakDays: Int = 1,
    val pornBestStreak: Int = 1,
    val moBestStreak: Int = 1,
    val totalDaysTracked: Int = 0,
    val daysCompletedThisMonth: Int = 0,
    val motivationalMessage: String = "Small victories. Every single day.",
    val noFapEvents: List<NoFapEventEntity> = emptyList(),
    val streakRecords: List<StreakRecordEntity> = emptyList(),
    val unlockedAchievements: List<AchievementEntity> = emptyList(),
    val dailyNotesMap: Map<String, String> = emptyMap(),
    val daySummariesMap: Map<String, DayScoreSummary> = emptyMap(),
    val dailyAverageScore: Int = 0,
    val koreanStudySessionsThisMonth: Int = 0,
    val phoneDistractionCountThisMonth: Int = 0,
    val mostConsistentHabit: HabitStat? = null,
    val mostMissedHabit: HabitStat? = null,
    val activeMonthlyTrend: List<DayScoreSummary> = emptyList(),
    val calendarYear: Int = DateUtil.currentYearMonth().first,
    val calendarMonth: Int = DateUtil.currentYearMonth().second,
    val activeTab: AppTab = AppTab.HOME,
    val activeOverlay: CelebrationEvent? = null,
    val statusBanner: CelebrationEvent.Toast? = null,
    val backupMessage: String? = null
)

class EscapeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = EscapeDatabase.getInstance(application)
    private val repository = EscapeRepository(database.escapeDao())
    val soundEngine = SoundEngine()

    private val _selectedDateKey = MutableStateFlow(DateUtil.todayKey())
    private val _activeTab = MutableStateFlow(AppTab.HOME)
    private val _calendarMonth = MutableStateFlow(DateUtil.currentYearMonth())
    private val _activeOverlay = MutableStateFlow<CelebrationEvent?>(null)
    private val _statusBanner = MutableStateFlow<CelebrationEvent.Toast?>(null)
    private val _backupMessage = MutableStateFlow<String?>(null)

    private val _uiExtra = combine(
        _selectedDateKey,
        _activeTab,
        _calendarMonth,
        _activeOverlay,
        _statusBanner
    ) { date, tab, calYm, overlay, banner ->
        ExtraUiState(date, tab, calYm, overlay, banner)
    }

    private data class ExtraUiState(
        val selectedDateKey: String,
        val activeTab: AppTab,
        val calendarYm: Pair<Int, Int>,
        val overlay: CelebrationEvent?,
        val banner: CelebrationEvent.Toast?
    )

    private data class DbBundle1(
        val settings: UserSettingsEntity?,
        val activities: List<ActivityDefinitionEntity>,
        val logs: List<DailyLogEntryEntity>,
        val missions: List<MissionDefinitionEntity>,
        val missionCompletions: List<MissionCompletionEntity>
    )

    private data class DbBundle2(
        val noFapEvents: List<NoFapEventEntity>,
        val streakRecords: List<StreakRecordEntity>,
        val achievements: List<AchievementEntity>,
        val weeklyRewards: List<WeeklyRewardEntity>,
        val dailyNotes: List<DailyNoteEntity>
    )

    private val dbBundle1 = combine(
        repository.settings,
        repository.activities,
        repository.allLogs,
        repository.missions,
        repository.missionCompletions
    ) { s, a, l, m, mc -> DbBundle1(s, a, l, m, mc) }

    private val dbBundle2 = combine(
        repository.noFapEvents,
        repository.streakRecords,
        repository.achievements,
        repository.weeklyRewards,
        repository.dailyNotes
    ) { nf, sr, ac, wr, dn -> DbBundle2(nf, sr, ac, wr, dn) }

    val uiState: StateFlow<EscapeUiState> = combine(
        dbBundle1,
        dbBundle2,
        _uiExtra,
        _backupMessage
    ) { b1, b2, extra, backupMsg ->
        val today = DateUtil.todayKey()
        val settings = b1.settings ?: SeedDefaults.defaultSettings(today)
        soundEngine.configure(
            sfxEnabled = settings.sfxEnabled,
            sfxVolume = settings.sfxVolume,
            ambientEnabled = settings.ambientEnabled,
            ambientVolume = settings.ambientVolume
        )

        val enabledPositiveActivities = b1.activities.filter { !it.isNegative && it.isEnabled }
        val totalPositiveCount = enabledPositiveActivities.size.coerceAtLeast(1)
        val logsByDate = b1.logs.groupBy { it.dateKey }

        fun summarizeDay(dateKey: String): DayScoreSummary {
            val dLogs = logsByDate[dateKey].orEmpty()
            val pos = dLogs.filter { !it.isNegative }.sumOf { it.pointsSnapshot }
            val neg = dLogs.filter { it.isNegative }.sumOf { it.pointsSnapshot }
            val net = GameEngine.calculateNetScore(pos, neg)
            val compCount = dLogs.count { !it.isNegative }
            val pct = ((compCount.toFloat() / totalPositiveCount.toFloat()) * 100f).toInt().coerceIn(0, 100)
            return DayScoreSummary(
                dateKey = dateKey,
                positivePoints = pos,
                negativePoints = neg,
                netScore = net,
                completedCount = compCount,
                totalActivePositiveTasks = enabledPositiveActivities.size,
                completionPercent = pct,
                penaltyCount = dLogs.count { it.isNegative },
                performance = GameEngine.classifyDay(dLogs.isNotEmpty(), net, neg),
                hasEntries = dLogs.isNotEmpty()
            )
        }

        val daySummariesMap = logsByDate.keys.associateWith { summarizeDay(it) }
        val todaySummary = summarizeDay(today)
        val selectedSummary = summarizeDay(extra.selectedDateKey)

        // XP strictly earned from positive activities so penalties never erase earned levels!
        val totalXp = b1.logs.filter { !it.isNegative }.sumOf { it.pointsSnapshot }
        val totalDisciplineNet = daySummariesMap.values.sumOf { it.netScore }
        val levelProgress = GameEngine.computeLevel(totalXp)

        // Weekly summary (Monday - Sunday)
        val monday = DateUtil.startOfWeekKey(today)
        val weekKeys = DateUtil.weekDateKeys(today)
        val weekDays = weekKeys.map { summarizeDay(it) }
        val weekPos = weekDays.sumOf { it.positivePoints }
        val weekNeg = weekDays.sumOf { it.negativePoints }
        val weekNet = GameEngine.calculateNetScore(weekPos, weekNeg)
        val weekTarget = settings.weeklyTarget.coerceAtLeast(1)
        val weekFraction = (weekNet.toFloat() / weekTarget.toFloat()).coerceIn(0f, 1f)
        val currentWeekKey = DateUtil.weekKey(today)
        val weeklySummary = WeeklySummary(
            mondayKey = monday,
            weekKey = currentWeekKey,
            label = DateUtil.weekLabel(monday),
            targetPoints = weekTarget,
            positivePoints = weekPos,
            negativePoints = weekNeg,
            netScore = weekNet,
            remainingToTarget = (weekTarget - weekNet).coerceAtLeast(0),
            progressFraction = weekFraction,
            completionPercent = (weekFraction * 100f).toInt(),
            successfulDays = weekDays.count { it.netScore >= 25 },
            targetReached = weekNet >= weekTarget,
            dailyScores = weekDays
        )

        val currentReward = b2.weeklyRewards.find { it.weekKey == currentWeekKey }
            ?: WeeklyRewardEntity(
                weekKey = currentWeekKey,
                rewardTitle = settings.defaultWeeklyReward,
                isUnlocked = weeklySummary.targetReached,
                isClaimed = false
            )

        // Streaks
        val pornStreak = DateUtil.streakDaysSince(settings.pornStartDateKey, today)
        val moStreak = DateUtil.streakDaysSince(settings.moStartDateKey, today)
        val pornBest = maxOf(settings.pornBestStreak, pornStreak)
        val moBest = maxOf(settings.moBestStreak, moStreak)

        // Month stats
        val currentMonthKey = DateUtil.monthKey(today)
        val daysCompletedThisMonth = daySummariesMap.values.count {
            DateUtil.monthKey(it.dateKey) == currentMonthKey && it.completedCount > 0
        }
        val monthDates = DateUtil.monthDateKeys(extra.calendarYm.first, extra.calendarYm.second)
        val monthlyTrend = monthDates.map { summarizeDay(it) }
        val trackedSummaries = daySummariesMap.values.filter { it.hasEntries }
        val avgScore = if (trackedSummaries.isNotEmpty()) {
            trackedSummaries.sumOf { it.netScore } / trackedSummaries.size
        } else 0

        val koreanCountMonth = b1.logs.count {
            !it.isNegative &&
                DateUtil.monthKey(it.dateKey) == currentMonthKey &&
                (it.activityId == "pos_korean_lesson" || it.activityId == "pos_korean_60")
        }
        val phoneCountMonth = b1.logs.count {
            it.isNegative &&
                DateUtil.monthKey(it.dateKey) == currentMonthKey &&
                it.activityId == "neg_phone"
        }

        val posCountsByActivity = enabledPositiveActivities.map { act ->
            HabitStat(
                activityId = act.id,
                title = act.title,
                completions = b1.logs.count { !it.isNegative && it.activityId == act.id },
                isNegative = false
            )
        }
        val mostConsistent = posCountsByActivity.filter { it.completions > 0 }.maxByOrNull { it.completions }
        val mostMissed = if (trackedSummaries.isNotEmpty()) {
            posCountsByActivity.minByOrNull { it.completions }
        } else null

        val completedMissionIdsToday = b1.missionCompletions
            .filter { it.dateKey == extra.selectedDateKey }
            .map { it.missionId }
            .toSet()

        val themePreset = AppThemePreset.entries.find { it.id == settings.themePresetId }
            ?: AppThemePreset.CYBER_CYAN

        EscapeUiState(
            isLoading = false,
            todayKey = today,
            selectedDateKey = extra.selectedDateKey,
            settings = settings,
            themePreset = themePreset,
            activities = b1.activities,
            allLogs = b1.logs,
            selectedDayLogs = logsByDate[extra.selectedDateKey].orEmpty(),
            selectedDaySummary = selectedSummary,
            todaySummary = todaySummary,
            totalXp = totalXp,
            totalDisciplinePoints = totalDisciplineNet,
            levelProgress = levelProgress,
            currentWeeklySummary = weeklySummary,
            currentWeekReward = currentReward,
            missions = b1.missions.filter { it.isEnabled },
            todayCompletedMissionIds = completedMissionIdsToday,
            pornStreakDays = pornStreak,
            moStreakDays = moStreak,
            pornBestStreak = pornBest,
            moBestStreak = moBest,
            totalDaysTracked = trackedSummaries.size,
            daysCompletedThisMonth = daysCompletedThisMonth,
            motivationalMessage = GameEngine.motivationalMessage(
                todaySummary.completionPercent,
                todaySummary.netScore,
                pornStreak
            ),
            noFapEvents = b2.noFapEvents,
            streakRecords = b2.streakRecords,
            unlockedAchievements = b2.achievements,
            dailyNotesMap = b2.dailyNotes.associate { it.dateKey to it.noteText },
            daySummariesMap = daySummariesMap,
            dailyAverageScore = avgScore,
            koreanStudySessionsThisMonth = koreanCountMonth,
            phoneDistractionCountThisMonth = phoneCountMonth,
            mostConsistentHabit = mostConsistent,
            mostMissedHabit = mostMissed,
            activeMonthlyTrend = monthlyTrend,
            calendarYear = extra.calendarYm.first,
            calendarMonth = extra.calendarYm.second,
            activeTab = extra.activeTab,
            activeOverlay = extra.overlay,
            statusBanner = extra.banner,
            backupMessage = backupMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EscapeUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            checkMilestonesAndAchievements(triggerCelebrations = false)
        }
    }

    fun selectTab(tab: AppTab) {
        soundEngine.playClick()
        _activeTab.value = tab
    }

    fun selectDate(dateKey: String) {
        soundEngine.playClick()
        _selectedDateKey.value = dateKey
    }

    fun shiftCalendarMonth(delta: Int) {
        soundEngine.playClick()
        val (y, m) = _calendarMonth.value
        _calendarMonth.value = DateUtil.shiftMonth(y, m, delta)
    }

    fun dismissOverlay() {
        soundEngine.playClick()
        _activeOverlay.value = null
    }

    fun dismissToast() {
        _statusBanner.value = null
    }

    fun clearBackupMessage() {
        _backupMessage.value = null
    }

    fun toggleActivity(activity: ActivityDefinitionEntity, note: String = "") {
        viewModelScope.launch {
            val dateKey = _selectedDateKey.value
            val prevLevel = uiState.value.levelProgress.level.level
            val prevWeekReached = uiState.value.currentWeeklySummary.targetReached

            when (val res = repository.toggleActivity(dateKey, activity, note)) {
                is ToggleResult.Completed -> {
                    if (res.isNegative) {
                        soundEngine.playUndo()
                        _statusBanner.value = CelebrationEvent.Toast(
                            title = "-${res.pointsAwarded} pts logged",
                            subtitle = "Accountability recorded: ${res.title}",
                            isPositive = false
                        )
                    } else {
                        soundEngine.playXpGain()
                        _statusBanner.value = CelebrationEvent.Toast(
                            title = "+${res.pointsAwarded} XP gained!",
                            subtitle = res.title,
                            isPositive = true
                        )
                    }
                    checkCelebrationsAfterChange(prevLevel, prevWeekReached)
                }
                is ToggleResult.Removed -> {
                    soundEngine.playUndo()
                    _statusBanner.value = CelebrationEvent.Toast(
                        title = "Entry removed",
                        subtitle = res.title,
                        isPositive = false
                    )
                }
                is ToggleResult.AlreadyClaimed -> {
                    _statusBanner.value = CelebrationEvent.Toast(
                        title = "Already logged today",
                        subtitle = "Duplicate claim prevented for ${res.title}",
                        isPositive = false
                    )
                }
            }
        }
    }

    fun logPenalty(activity: ActivityDefinitionEntity, note: String) {
        viewModelScope.launch {
            val dateKey = _selectedDateKey.value
            val res = repository.logPenaltyManually(dateKey, activity, note)
            soundEngine.playUndo()
            when (res) {
                is ToggleResult.Completed -> {
                    _statusBanner.value = CelebrationEvent.Toast(
                        title = "-${res.pointsAwarded} pts recorded",
                        subtitle = "Honesty helps you spot patterns. Reset and move forward.",
                        isPositive = false
                    )
                }
                else -> {
                    _statusBanner.value = CelebrationEvent.Toast(
                        title = "Note updated",
                        subtitle = activity.title,
                        isPositive = false
                    )
                }
            }
        }
    }

    fun deleteLogEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deleteLogEntry(entryId)
            soundEngine.playUndo()
            _statusBanner.value = CelebrationEvent.Toast("Entry removed", "Score recalculated", false)
        }
    }

    fun updateLogNote(entryId: Long, note: String) {
        viewModelScope.launch {
            repository.updateLogNote(entryId, note)
            soundEngine.playClick()
            _statusBanner.value = CelebrationEvent.Toast("Note saved", "Updated daily record", true)
        }
    }

    fun saveDailyNote(dateKey: String, noteText: String) {
        viewModelScope.launch {
            repository.saveDailyNote(dateKey, noteText)
            soundEngine.playClick()
            _statusBanner.value = CelebrationEvent.Toast("Reflection saved", DateUtil.formatShortDate(dateKey), true)
        }
    }

    fun toggleMission(mission: MissionDefinitionEntity) {
        viewModelScope.launch {
            val prevLevel = uiState.value.levelProgress.level.level
            val prevWeekReached = uiState.value.currentWeeklySummary.targetReached
            val completed = repository.toggleMissionCompletion(_selectedDateKey.value, mission)
            if (completed) {
                soundEngine.playMissionComplete()
                _statusBanner.value = CelebrationEvent.Toast(
                    title = "${mission.codeLabel} COMPLETE",
                    subtitle = "+${mission.rewardPoints} XP • ${mission.title}",
                    isPositive = true
                )
                checkCelebrationsAfterChange(prevLevel, prevWeekReached)
            } else {
                soundEngine.playUndo()
                _statusBanner.value = CelebrationEvent.Toast("Mission unchecked", mission.title, false)
            }
        }
    }

    fun saveMission(mission: MissionDefinitionEntity) {
        viewModelScope.launch {
            repository.saveMission(mission)
            soundEngine.playClick()
            _statusBanner.value = CelebrationEvent.Toast("Mission saved", mission.title, true)
        }
    }

    fun deleteMission(id: String) {
        viewModelScope.launch {
            repository.deleteMission(id)
            soundEngine.playUndo()
        }
    }

    fun saveActivity(activity: ActivityDefinitionEntity) {
        viewModelScope.launch {
            repository.saveActivity(activity)
            soundEngine.playClick()
            _statusBanner.value = CelebrationEvent.Toast("Activity saved", activity.title, true)
        }
    }

    fun deleteActivity(id: String) {
        viewModelScope.launch {
            repository.deleteActivity(id)
            soundEngine.playUndo()
        }
    }

    fun logNoFapRelapseOrReset(trackType: String, eventType: String, triggerNote: String) {
        viewModelScope.launch {
            val result = repository.logNoFapEvent(trackType, eventType, triggerNote)
            soundEngine.playUndo()
            val label = when (trackType) {
                "MO" -> "Masturbation abstinence streak"
                "BOTH" -> "Both streaks"
                else -> "Pornography abstinence streak"
            }
            _activeOverlay.value = CelebrationEvent.RecoveryMessage(
                previousStreakDays = result.previousStreakDays,
                trackLabel = label
            )
        }
    }

    fun updateWeeklyRewardTitle(title: String) {
        viewModelScope.launch {
            val weekKey = uiState.value.currentWeeklySummary.weekKey
            repository.setWeeklyRewardTitle(weekKey, title)
            repository.updateSettings { it.copy(defaultWeeklyReward = title.trim()) }
            soundEngine.playClick()
            _statusBanner.value = CelebrationEvent.Toast("Weekly reward updated", title.trim(), true)
        }
    }

    fun claimWeeklyReward() {
        viewModelScope.launch {
            val weekKey = uiState.value.currentWeeklySummary.weekKey
            repository.claimWeeklyReward(weekKey)
            soundEngine.playAchievementUnlock()
            _statusBanner.value = CelebrationEvent.Toast("Reward claimed!", "You earned this through consistency.", true)
        }
    }

    fun updateSettings(transform: (UserSettingsEntity) -> UserSettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(transform)
            checkMilestonesAndAchievements(triggerCelebrations = false)
        }
    }

    fun toggleGlobalMute() {
        viewModelScope.launch {
            val current = uiState.value.settings
            val nextMuteOff = !(current.sfxEnabled || current.ambientEnabled)
            repository.updateSettings {
                it.copy(
                    sfxEnabled = nextMuteOff,
                    ambientEnabled = if (!nextMuteOff) false else it.ambientEnabled
                )
            }
        }
    }

    fun exportBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportBackupJson()
            soundEngine.playClick()
            onReady(json)
            _backupMessage.value = "Backup exported successfully."
        }
    }

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(rawJson)
            result.onSuccess { count ->
                soundEngine.playAchievementUnlock()
                _backupMessage.value = "Backup restored ($count log entries loaded)."
            }.onFailure { err ->
                soundEngine.playUndo()
                _backupMessage.value = "Restore failed: ${err.message ?: "Invalid file"}"
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            soundEngine.playUndo()
            _selectedDateKey.value = DateUtil.todayKey()
            _activeOverlay.value = null
            _statusBanner.value = CelebrationEvent.Toast("Data reset", "Fresh start ready.", false)
        }
    }

    private suspend fun checkCelebrationsAfterChange(prevLevel: Int, prevWeekReached: Boolean) {
        // Wait briefly via direct DB evaluation through repository
        val newAchievements = repository.evaluateAndUnlockAchievements()
        val stateNow = uiState.value
        val curSettings = stateNow.settings
        val curLevel = stateNow.levelProgress.level
        val curWeek = stateNow.currentWeeklySummary

        // Check weekly champion celebration
        val celebratedWeeks = curSettings.celebratedWeeksCsv.split(",").filter { it.isNotBlank() }.toSet()
        if (curWeek.targetReached && curWeek.weekKey !in celebratedWeeks) {
            repository.unlockWeeklyRewardIfEligible(curWeek.weekKey, curSettings.defaultWeeklyReward)
            repository.updateSettings {
                it.copy(celebratedWeeksCsv = (celebratedWeeks + curWeek.weekKey).joinToString(","))
            }
            soundEngine.playWeeklyVictory()
            _activeOverlay.value = CelebrationEvent.WeeklyChampion(
                netScore = curWeek.netScore,
                target = curWeek.targetPoints,
                rewardTitle = stateNow.currentWeekReward?.rewardTitle ?: curSettings.defaultWeeklyReward
            )
            return
        }

        // Check level-up celebration
        if (curLevel.level > curSettings.highestLevelCelebrated && curLevel.level >= prevLevel) {
            repository.updateSettings { it.copy(highestLevelCelebrated = curLevel.level) }
            soundEngine.playLevelUp()
            _activeOverlay.value = CelebrationEvent.LevelUp(curLevel)
            return
        }

        // Check newly unlocked achievement
        val firstNew = newAchievements.firstOrNull()
        if (firstNew != null) {
            val spec = GameCatalog.achievements.find { it.id == firstNew }
            if (spec != null) {
                soundEngine.playAchievementUnlock()
                _activeOverlay.value = CelebrationEvent.AchievementUnlocked(
                    title = spec.title,
                    description = spec.description,
                    iconKey = spec.iconKey
                )
            }
        }
    }

    private suspend fun checkMilestonesAndAchievements(triggerCelebrations: Boolean) {
        repository.evaluateAndUnlockAchievements()
        val s = uiState.value
        val streak = s.pornStreakDays
        val milestone = GameEngine.currentMilestone(streak)
        if (triggerCelebrations && milestone != null) {
            val seen = s.settings.celebratedMilestonesCsv.split(",").filter { it.isNotBlank() }.toSet()
            val key = "${milestone.days}"
            if (key !in seen) {
                repository.updateSettings {
                    it.copy(celebratedMilestonesCsv = (seen + key).joinToString(","))
                }
                soundEngine.playAchievementUnlock()
                _activeOverlay.value = CelebrationEvent.StreakMilestone(
                    days = milestone.days,
                    title = milestone.title,
                    subtitle = milestone.subtitle
                )
            }
        }
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
