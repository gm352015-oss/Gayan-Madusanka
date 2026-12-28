package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EscapeDao {

    // Activities
    @Query("SELECT * FROM activity_definitions ORDER BY isNegative ASC, sortOrder ASC, title ASC")
    fun observeActivities(): Flow<List<ActivityDefinitionEntity>>

    @Query("SELECT * FROM activity_definitions ORDER BY isNegative ASC, sortOrder ASC")
    suspend fun getAllActivitiesOnce(): List<ActivityDefinitionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivities(items: List<ActivityDefinitionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivity(item: ActivityDefinitionEntity)

    @Query("DELETE FROM activity_definitions WHERE id = :id")
    suspend fun deleteActivity(id: String)

    // Daily Logs
    @Query("SELECT * FROM daily_log_entries ORDER BY dateKey DESC, timestamp DESC")
    fun observeAllLogs(): Flow<List<DailyLogEntryEntity>>

    @Query("SELECT * FROM daily_log_entries")
    suspend fun getAllLogsOnce(): List<DailyLogEntryEntity>

    @Query("SELECT * FROM daily_log_entries WHERE dateKey = :dateKey AND activityId = :activityId LIMIT 1")
    suspend fun getLogByDateAndActivity(dateKey: String, activityId: String): DailyLogEntryEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLogIgnore(entry: DailyLogEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLogs(entries: List<DailyLogEntryEntity>)

    @Query("DELETE FROM daily_log_entries WHERE id = :id")
    suspend fun deleteLogById(id: Long)

    @Query("DELETE FROM daily_log_entries WHERE dateKey = :dateKey AND activityId = :activityId")
    suspend fun deleteLogByDateAndActivity(dateKey: String, activityId: String)

    @Query("UPDATE daily_log_entries SET note = :note WHERE id = :id")
    suspend fun updateLogNote(id: Long, note: String)

    // Daily Notes
    @Query("SELECT * FROM daily_notes")
    fun observeAllDailyNotes(): Flow<List<DailyNoteEntity>>

    @Query("SELECT * FROM daily_notes")
    suspend fun getAllDailyNotesOnce(): List<DailyNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyNote(note: DailyNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyNotes(notes: List<DailyNoteEntity>)

    // Missions
    @Query("SELECT * FROM mission_definitions ORDER BY sortOrder ASC")
    fun observeMissions(): Flow<List<MissionDefinitionEntity>>

    @Query("SELECT * FROM mission_definitions ORDER BY sortOrder ASC")
    suspend fun getAllMissionsOnce(): List<MissionDefinitionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMission(mission: MissionDefinitionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissions(missions: List<MissionDefinitionEntity>)

    @Query("DELETE FROM mission_definitions WHERE id = :id")
    suspend fun deleteMission(id: String)

    @Query("SELECT * FROM mission_completions")
    fun observeMissionCompletions(): Flow<List<MissionCompletionEntity>>

    @Query("SELECT * FROM mission_completions")
    suspend fun getAllMissionCompletionsOnce(): List<MissionCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissionCompletion(completion: MissionCompletionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissionCompletions(items: List<MissionCompletionEntity>)

    @Query("DELETE FROM mission_completions WHERE dateKey = :dateKey AND missionId = :missionId")
    suspend fun deleteMissionCompletion(dateKey: String, missionId: String)

    // NoFap Events & Streak Records
    @Query("SELECT * FROM nofap_events ORDER BY timestamp DESC")
    fun observeNoFapEvents(): Flow<List<NoFapEventEntity>>

    @Query("SELECT * FROM nofap_events ORDER BY timestamp DESC")
    suspend fun getAllNoFapEventsOnce(): List<NoFapEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNoFapEvent(event: NoFapEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNoFapEvents(events: List<NoFapEventEntity>)

    @Query("SELECT * FROM streak_records ORDER BY daysCount DESC, endDateKey DESC")
    fun observeStreakRecords(): Flow<List<StreakRecordEntity>>

    @Query("SELECT * FROM streak_records")
    suspend fun getAllStreakRecordsOnce(): List<StreakRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreakRecord(record: StreakRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStreakRecords(records: List<StreakRecordEntity>)

    // Achievements
    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievementIgnore(achievement: AchievementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(items: List<AchievementEntity>)

    // Weekly Rewards
    @Query("SELECT * FROM weekly_rewards")
    fun observeWeeklyRewards(): Flow<List<WeeklyRewardEntity>>

    @Query("SELECT * FROM weekly_rewards")
    suspend fun getAllWeeklyRewardsOnce(): List<WeeklyRewardEntity>

    @Query("SELECT * FROM weekly_rewards WHERE weekKey = :weekKey LIMIT 1")
    suspend fun getWeeklyReward(weekKey: String): WeeklyRewardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyReward(reward: WeeklyRewardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyRewards(rewards: List<WeeklyRewardEntity>)

    // Settings
    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: UserSettingsEntity)

    @Update
    suspend fun updateSettings(settings: UserSettingsEntity)

    // Full Clear (for Reset / Import)
    @Query("DELETE FROM daily_log_entries")
    suspend fun clearLogs()

    @Query("DELETE FROM daily_notes")
    suspend fun clearDailyNotes()

    @Query("DELETE FROM mission_completions")
    suspend fun clearMissionCompletions()

    @Query("DELETE FROM nofap_events")
    suspend fun clearNoFapEvents()

    @Query("DELETE FROM streak_records")
    suspend fun clearStreakRecords()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM weekly_rewards")
    suspend fun clearWeeklyRewards()

    @Query("DELETE FROM activity_definitions")
    suspend fun clearActivities()

    @Query("DELETE FROM mission_definitions")
    suspend fun clearMissions()
}
