package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "activity_definitions")
data class ActivityDefinitionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val points: Int,
    val isNegative: Boolean,
    val category: String,
    val iconKey: String,
    val isEnabled: Boolean = true,
    val isDefault: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "daily_log_entries",
    indices = [Index(value = ["dateKey", "activityId"], unique = true)]
)
data class DailyLogEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: String,
    val activityId: String,
    val titleSnapshot: String,
    val pointsSnapshot: Int,
    val isNegative: Boolean,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_notes")
data class DailyNoteEntity(
    @PrimaryKey val dateKey: String,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mission_definitions")
data class MissionDefinitionEntity(
    @PrimaryKey val id: String,
    val codeLabel: String,
    val title: String,
    val description: String,
    val rewardPoints: Int,
    val scheduleLabel: String,
    val linkedActivityId: String? = null,
    val iconKey: String,
    val sortOrder: Int = 0,
    val isEnabled: Boolean = true
)

@Entity(
    tableName = "mission_completions",
    primaryKeys = ["dateKey", "missionId"]
)
data class MissionCompletionEntity(
    val dateKey: String,
    val missionId: String,
    val rewardPointsSnapshot: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "nofap_events")
data class NoFapEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: String,
    val trackType: String, // "PORN" or "MO" or "BOTH"
    val eventType: String, // "RELAPSE" or "RESET"
    val triggerNote: String = "",
    val previousStreakDays: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "streak_records")
data class StreakRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val trackType: String, // "PORN" or "MO"
    val startDateKey: String,
    val endDateKey: String,
    val daysCount: Int,
    val note: String = ""
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val unlockedDateKey: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weekly_rewards")
data class WeeklyRewardEntity(
    @PrimaryKey val weekKey: String,
    val rewardTitle: String,
    val isUnlocked: Boolean = false,
    val isClaimed: Boolean = false,
    val unlockedAt: Long? = null
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Commander",
    val weeklyTarget: Int = 200,
    val pornStartDateKey: String,
    val moStartDateKey: String,
    val trackMasturbationSeparately: Boolean = true,
    val pornBestStreak: Int = 0,
    val moBestStreak: Int = 0,
    val commitmentStatement: String = "Choosing clarity, intentional attention, and steady daily habits.",
    val sleepTarget: String = "23:00",
    val koreanTargetMinutes: Int = 60,
    val morningRoutineNote: String = "Hydrate, morning push-ups, review top 3 priorities.",
    val nightRoutineNote: String = "Phone off bed, 5-min journal, lights out on schedule.",
    val defaultWeeklyReward: String = "Watch a favorite movie guilt-free",
    val sfxEnabled: Boolean = true,
    val sfxVolume: Float = 0.6f,
    val ambientEnabled: Boolean = false,
    val ambientVolume: Float = 0.25f,
    val themePresetId: String = "cyber_cyan",
    val highestLevelCelebrated: Int = 1,
    val celebratedWeeksCsv: String = "",
    val celebratedMilestonesCsv: String = ""
)
