package com.example.data.repository

import com.example.data.local.AchievementEntity
import com.example.data.local.ActivityDefinitionEntity
import com.example.data.local.DailyLogEntryEntity
import com.example.data.local.DailyNoteEntity
import com.example.data.local.EscapeDao
import com.example.data.local.MissionCompletionEntity
import com.example.data.local.MissionDefinitionEntity
import com.example.data.local.NoFapEventEntity
import com.example.data.local.SeedDefaults
import com.example.data.local.StreakRecordEntity
import com.example.data.local.UserSettingsEntity
import com.example.data.local.WeeklyRewardEntity
import com.example.domain.DateUtil
import com.example.domain.GameCatalog
import com.example.domain.GameEngine
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

sealed interface ToggleResult {
    data class Completed(val pointsAwarded: Int, val title: String, val isNegative: Boolean) : ToggleResult
    data class Removed(val title: String, val isNegative: Boolean) : ToggleResult
    data class AlreadyClaimed(val title: String) : ToggleResult
}

data class RelapseResult(
    val trackType: String,
    val previousStreakDays: Int,
    val newStartDateKey: String
)

class EscapeRepository(private val dao: EscapeDao) {

    val activities: Flow<List<ActivityDefinitionEntity>> = dao.observeActivities()
    val allLogs: Flow<List<DailyLogEntryEntity>> = dao.observeAllLogs()
    val dailyNotes: Flow<List<DailyNoteEntity>> = dao.observeAllDailyNotes()
    val missions: Flow<List<MissionDefinitionEntity>> = dao.observeMissions()
    val missionCompletions: Flow<List<MissionCompletionEntity>> = dao.observeMissionCompletions()
    val noFapEvents: Flow<List<NoFapEventEntity>> = dao.observeNoFapEvents()
    val streakRecords: Flow<List<StreakRecordEntity>> = dao.observeStreakRecords()
    val achievements: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val weeklyRewards: Flow<List<WeeklyRewardEntity>> = dao.observeWeeklyRewards()
    val settings: Flow<UserSettingsEntity?> = dao.observeSettings()

    suspend fun ensureSeeded() {
        val currentSettings = dao.getSettingsOnce()
        if (currentSettings == null) {
            dao.upsertSettings(SeedDefaults.defaultSettings())
        }
        if (dao.getAllActivitiesOnce().isEmpty()) {
            dao.upsertActivities(SeedDefaults.defaultActivities())
        }
        if (dao.getAllMissionsOnce().isEmpty()) {
            dao.upsertMissions(SeedDefaults.defaultMissions())
        }
    }

    /**
     * Toggles a daily scorecard activity. Enforces unique (dateKey, activityId) so points
     * can never be claimed twice for the same task on the same day.
     */
    suspend fun toggleActivity(
        dateKey: String,
        activity: ActivityDefinitionEntity,
        note: String = ""
    ): ToggleResult {
        val existing = dao.getLogByDateAndActivity(dateKey, activity.id)
        return if (existing != null) {
            dao.deleteLogById(existing.id)
            ToggleResult.Removed(activity.title, activity.isNegative)
        } else {
            val rowId = dao.insertLogIgnore(
                DailyLogEntryEntity(
                    dateKey = dateKey,
                    activityId = activity.id,
                    titleSnapshot = activity.title,
                    pointsSnapshot = activity.points,
                    isNegative = activity.isNegative,
                    note = note.trim()
                )
            )
            if (rowId == -1L) {
                ToggleResult.AlreadyClaimed(activity.title)
            } else {
                ToggleResult.Completed(activity.points, activity.title, activity.isNegative)
            }
        }
    }

    suspend fun logPenaltyManually(
        dateKey: String,
        activity: ActivityDefinitionEntity,
        note: String
    ): ToggleResult {
        val existing = dao.getLogByDateAndActivity(dateKey, activity.id)
        if (existing != null) {
            dao.updateLogNote(existing.id, note.trim())
            return ToggleResult.AlreadyClaimed(activity.title)
        }
        val rowId = dao.insertLogIgnore(
            DailyLogEntryEntity(
                dateKey = dateKey,
                activityId = activity.id,
                titleSnapshot = activity.title,
                pointsSnapshot = activity.points,
                isNegative = true,
                note = note.trim()
            )
        )
        return if (rowId == -1L) {
            ToggleResult.AlreadyClaimed(activity.title)
        } else {
            ToggleResult.Completed(activity.points, activity.title, true)
        }
    }

    suspend fun deleteLogEntry(id: Long) {
        dao.deleteLogById(id)
    }

    suspend fun updateLogNote(id: Long, note: String) {
        dao.updateLogNote(id, note.trim())
    }

    suspend fun saveDailyNote(dateKey: String, noteText: String) {
        dao.upsertDailyNote(DailyNoteEntity(dateKey = dateKey, noteText = noteText.trim()))
    }

    suspend fun toggleMissionCompletion(dateKey: String, mission: MissionDefinitionEntity): Boolean {
        val existing = dao.getAllMissionCompletionsOnce()
            .any { it.dateKey == dateKey && it.missionId == mission.id }
        return if (existing) {
            dao.deleteMissionCompletion(dateKey, mission.id)
            // Keep linked scorecard entry synced only if user wants? Leave independent or sync cleanly:
            false
        } else {
            val inserted = dao.insertMissionCompletion(
                MissionCompletionEntity(
                    dateKey = dateKey,
                    missionId = mission.id,
                    rewardPointsSnapshot = mission.rewardPoints
                )
            )
            // If linked to an uncompleted scorecard activity, auto-claim it once (no duplicate).
            val linkedId = mission.linkedActivityId
            if (linkedId != null && inserted != -1L) {
                val act = dao.getAllActivitiesOnce().find { it.id == linkedId && !it.isNegative }
                if (act != null && dao.getLogByDateAndActivity(dateKey, act.id) == null) {
                    dao.insertLogIgnore(
                        DailyLogEntryEntity(
                            dateKey = dateKey,
                            activityId = act.id,
                            titleSnapshot = act.title,
                            pointsSnapshot = act.points,
                            isNegative = false,
                            note = "Completed via ${mission.codeLabel}"
                        )
                    )
                }
            }
            inserted != -1L
        }
    }

    suspend fun saveActivity(activity: ActivityDefinitionEntity) {
        dao.upsertActivity(activity)
    }

    suspend fun deleteActivity(id: String) {
        dao.deleteActivity(id)
    }

    suspend fun saveMission(mission: MissionDefinitionEntity) {
        dao.upsertMission(mission)
    }

    suspend fun deleteMission(id: String) {
        dao.deleteMission(id)
    }

    suspend fun updateSettings(transform: (UserSettingsEntity) -> UserSettingsEntity) {
        val current = dao.getSettingsOnce() ?: SeedDefaults.defaultSettings()
        dao.upsertSettings(transform(current))
    }

    suspend fun setWeeklyRewardTitle(weekKey: String, title: String) {
        val existing = dao.getWeeklyReward(weekKey)
        if (existing != null) {
            dao.upsertWeeklyReward(existing.copy(rewardTitle = title.trim()))
        } else {
            dao.upsertWeeklyReward(
                WeeklyRewardEntity(
                    weekKey = weekKey,
                    rewardTitle = title.trim(),
                    isUnlocked = false,
                    isClaimed = false
                )
            )
        }
    }

    suspend fun unlockWeeklyRewardIfEligible(weekKey: String, defaultTitle: String) {
        val existing = dao.getWeeklyReward(weekKey)
        if (existing == null) {
            dao.upsertWeeklyReward(
                WeeklyRewardEntity(
                    weekKey = weekKey,
                    rewardTitle = defaultTitle,
                    isUnlocked = true,
                    isClaimed = false,
                    unlockedAt = System.currentTimeMillis()
                )
            )
        } else if (!existing.isUnlocked) {
            dao.upsertWeeklyReward(
                existing.copy(
                    isUnlocked = true,
                    unlockedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun claimWeeklyReward(weekKey: String) {
        val existing = dao.getWeeklyReward(weekKey) ?: return
        if (existing.isUnlocked) {
            dao.upsertWeeklyReward(existing.copy(isClaimed = true))
        }
    }

    /**
     * Logs a relapse or manual reset for a specific commitment track ("PORN" or "MO").
     * Preserves all historical streak records and achievements!
     */
    suspend fun logNoFapEvent(
        trackType: String, // "PORN" | "MO" | "BOTH"
        eventType: String, // "RELAPSE" | "RESET"
        triggerNote: String,
        dateKey: String = DateUtil.todayKey()
    ): RelapseResult {
        val settings = dao.getSettingsOnce() ?: SeedDefaults.defaultSettings(dateKey)
        val tomorrow = DateUtil.addDays(dateKey, 1)

        var prevStreak = 0
        var newPornStart = settings.pornStartDateKey
        var newMoStart = settings.moStartDateKey
        var bestPorn = settings.pornBestStreak
        var bestMo = settings.moBestStreak

        if (trackType == "PORN" || trackType == "BOTH") {
            prevStreak = DateUtil.streakDaysSince(settings.pornStartDateKey, dateKey)
            if (prevStreak > bestPorn) bestPorn = prevStreak
            if (prevStreak > 0) {
                dao.insertStreakRecord(
                    StreakRecordEntity(
                        trackType = "PORN",
                        startDateKey = settings.pornStartDateKey,
                        endDateKey = dateKey,
                        daysCount = prevStreak,
                        note = if (eventType == "RELAPSE") "Logged setback" else "Manual reset"
                    )
                )
            }
            newPornStart = tomorrow
        }

        if (trackType == "MO" || trackType == "BOTH") {
            val moPrev = DateUtil.streakDaysSince(settings.moStartDateKey, dateKey)
            if (trackType == "MO") prevStreak = moPrev
            if (moPrev > bestMo) bestMo = moPrev
            if (moPrev > 0) {
                dao.insertStreakRecord(
                    StreakRecordEntity(
                        trackType = "MO",
                        startDateKey = settings.moStartDateKey,
                        endDateKey = dateKey,
                        daysCount = moPrev,
                        note = if (eventType == "RELAPSE") "Logged setback" else "Manual reset"
                    )
                )
            }
            newMoStart = tomorrow
        }

        dao.insertNoFapEvent(
            NoFapEventEntity(
                dateKey = dateKey,
                trackType = trackType,
                eventType = eventType,
                triggerNote = triggerNote.trim(),
                previousStreakDays = prevStreak
            )
        )

        dao.upsertSettings(
            settings.copy(
                pornStartDateKey = newPornStart,
                moStartDateKey = newMoStart,
                pornBestStreak = bestPorn,
                moBestStreak = bestMo
            )
        )

        return RelapseResult(
            trackType = trackType,
            previousStreakDays = prevStreak,
            newStartDateKey = tomorrow
        )
    }

    /**
     * Checks all achievement unlock conditions and returns any newly unlocked achievement IDs.
     * Previously unlocked achievements are never removed.
     */
    suspend fun evaluateAndUnlockAchievements(todayKey: String = DateUtil.todayKey()): List<String> {
        val logs = dao.getAllLogsOnce()
        val settings = dao.getSettingsOnce() ?: SeedDefaults.defaultSettings(todayKey)
        val events = dao.getAllNoFapEventsOnce()
        val unlockedIds = dao.getAllAchievementsOnce().map { it.id }.toSet()

        val positiveLogs = logs.filter { !it.isNegative }
        val negativeLogs = logs.filter { it.isNegative }

        val morningCount = positiveLogs.count { it.activityId == "pos_morning_routine" }
        val nightCount = positiveLogs.count { it.activityId == "pos_night_routine" }
        val koreanCount = positiveLogs.count {
            it.activityId == "pos_korean_lesson" || it.activityId == "pos_korean_60"
        }
        val deepWorkCount = positiveLogs.count { it.activityId == "pos_deep_work" }
        val allPrioritiesCount = positiveLogs.count { it.activityId == "pos_all_priorities" }

        val trackedDays = logs.map { it.dateKey }.toSet()
        val phonePenaltyDays = negativeLogs.filter { it.activityId == "neg_phone" }.map { it.dateKey }.toSet()
        val cleanPhoneDays = trackedDays.count { it !in phonePenaltyDays }

        val pornStreak = maxOf(
            DateUtil.streakDaysSince(settings.pornStartDateKey, todayKey),
            settings.pornBestStreak
        )

        // Weeks reaching target
        val logsByWeek = logs.groupBy { DateUtil.weekKey(it.dateKey) }
        val championWeeks = logsByWeek.count { (_, weekLogs) ->
            val pos = weekLogs.filter { !it.isNegative }.sumOf { it.pointsSnapshot }
            val neg = weekLogs.filter { it.isNegative }.sumOf { it.pointsSnapshot }
            GameEngine.calculateNetScore(pos, neg) >= settings.weeklyTarget
        }

        val comebackUnlocked = events.any { it.eventType == "RELAPSE" || it.eventType == "RESET" } &&
            DateUtil.streakDaysSince(settings.pornStartDateKey, todayKey) >= 3

        val candidates = listOf(
            "first_steps" to (positiveLogs.isNotEmpty()),
            "early_riser" to (morningCount >= 7),
            "korean_warrior" to (koreanCount >= 30),
            "focus_master" to (deepWorkCount >= 20),
            "digital_minimalist" to (cleanPhoneDays >= 7),
            "night_guardian" to (nightCount >= 7),
            "one_week_strong" to (pornStreak >= 7),
            "thirty_day_resolve" to (pornStreak >= 30),
            "weekly_champion" to (championWeeks >= 1),
            "monthly_champion" to (championWeeks >= 4),
            "comeback_king" to comebackUnlocked,
            "consistency_master" to (allPrioritiesCount >= 14)
        )

        val newlyUnlocked = mutableListOf<String>()
        for ((id, meets) in candidates) {
            if (meets && id !in unlockedIds && GameCatalog.achievements.any { it.id == id }) {
                val res = dao.insertAchievementIgnore(AchievementEntity(id = id, unlockedDateKey = todayKey))
                if (res != -1L) {
                    newlyUnlocked.add(id)
                }
            }
        }
        return newlyUnlocked
    }

    /**
     * Exports complete local database to a portable JSON string for backup.
     */
    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("app", "THE_GREAT_ESCAPE")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val s = dao.getSettingsOnce() ?: SeedDefaults.defaultSettings()
        root.put("settings", JSONObject().apply {
            put("displayName", s.displayName)
            put("weeklyTarget", s.weeklyTarget)
            put("pornStartDateKey", s.pornStartDateKey)
            put("moStartDateKey", s.moStartDateKey)
            put("trackMasturbationSeparately", s.trackMasturbationSeparately)
            put("pornBestStreak", s.pornBestStreak)
            put("moBestStreak", s.moBestStreak)
            put("commitmentStatement", s.commitmentStatement)
            put("sleepTarget", s.sleepTarget)
            put("koreanTargetMinutes", s.koreanTargetMinutes)
            put("morningRoutineNote", s.morningRoutineNote)
            put("nightRoutineNote", s.nightRoutineNote)
            put("defaultWeeklyReward", s.defaultWeeklyReward)
            put("sfxEnabled", s.sfxEnabled)
            put("sfxVolume", s.sfxVolume.toDouble())
            put("ambientEnabled", s.ambientEnabled)
            put("ambientVolume", s.ambientVolume.toDouble())
            put("themePresetId", s.themePresetId)
            put("highestLevelCelebrated", s.highestLevelCelebrated)
            put("celebratedWeeksCsv", s.celebratedWeeksCsv)
            put("celebratedMilestonesCsv", s.celebratedMilestonesCsv)
        })

        root.put("activities", JSONArray().apply {
            dao.getAllActivitiesOnce().forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("title", a.title)
                    put("description", a.description)
                    put("points", a.points)
                    put("isNegative", a.isNegative)
                    put("category", a.category)
                    put("iconKey", a.iconKey)
                    put("isEnabled", a.isEnabled)
                    put("isDefault", a.isDefault)
                    put("sortOrder", a.sortOrder)
                })
            }
        })

        root.put("logs", JSONArray().apply {
            dao.getAllLogsOnce().forEach { l ->
                put(JSONObject().apply {
                    put("dateKey", l.dateKey)
                    put("activityId", l.activityId)
                    put("titleSnapshot", l.titleSnapshot)
                    put("pointsSnapshot", l.pointsSnapshot)
                    put("isNegative", l.isNegative)
                    put("note", l.note)
                    put("timestamp", l.timestamp)
                })
            }
        })

        root.put("dailyNotes", JSONArray().apply {
            dao.getAllDailyNotesOnce().forEach { n ->
                put(JSONObject().apply {
                    put("dateKey", n.dateKey)
                    put("noteText", n.noteText)
                    put("updatedAt", n.updatedAt)
                })
            }
        })

        root.put("missions", JSONArray().apply {
            dao.getAllMissionsOnce().forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("codeLabel", m.codeLabel)
                    put("title", m.title)
                    put("description", m.description)
                    put("rewardPoints", m.rewardPoints)
                    put("scheduleLabel", m.scheduleLabel)
                    put("linkedActivityId", m.linkedActivityId ?: JSONObject.NULL)
                    put("iconKey", m.iconKey)
                    put("sortOrder", m.sortOrder)
                    put("isEnabled", m.isEnabled)
                })
            }
        })

        root.put("missionCompletions", JSONArray().apply {
            dao.getAllMissionCompletionsOnce().forEach { mc ->
                put(JSONObject().apply {
                    put("dateKey", mc.dateKey)
                    put("missionId", mc.missionId)
                    put("rewardPointsSnapshot", mc.rewardPointsSnapshot)
                    put("timestamp", mc.timestamp)
                })
            }
        })

        root.put("noFapEvents", JSONArray().apply {
            dao.getAllNoFapEventsOnce().forEach { e ->
                put(JSONObject().apply {
                    put("dateKey", e.dateKey)
                    put("trackType", e.trackType)
                    put("eventType", e.eventType)
                    put("triggerNote", e.triggerNote)
                    put("previousStreakDays", e.previousStreakDays)
                    put("timestamp", e.timestamp)
                })
            }
        })

        root.put("streakRecords", JSONArray().apply {
            dao.getAllStreakRecordsOnce().forEach { r ->
                put(JSONObject().apply {
                    put("trackType", r.trackType)
                    put("startDateKey", r.startDateKey)
                    put("endDateKey", r.endDateKey)
                    put("daysCount", r.daysCount)
                    put("note", r.note)
                })
            }
        })

        root.put("achievements", JSONArray().apply {
            dao.getAllAchievementsOnce().forEach { ac ->
                put(JSONObject().apply {
                    put("id", ac.id)
                    put("unlockedDateKey", ac.unlockedDateKey)
                    put("unlockedAt", ac.unlockedAt)
                })
            }
        })

        root.put("weeklyRewards", JSONArray().apply {
            dao.getAllWeeklyRewardsOnce().forEach { wr ->
                put(JSONObject().apply {
                    put("weekKey", wr.weekKey)
                    put("rewardTitle", wr.rewardTitle)
                    put("isUnlocked", wr.isUnlocked)
                    put("isClaimed", wr.isClaimed)
                    put("unlockedAt", wr.unlockedAt ?: JSONObject.NULL)
                })
            }
        })

        return root.toString(2)
    }

    /**
     * Restores full backup from JSON with strict validation.
     */
    suspend fun importBackupJson(rawJson: String): Result<Int> {
        return runCatching {
            val root = JSONObject(rawJson)
            require(root.optString("app") == "THE_GREAT_ESCAPE") {
                "Invalid backup file format."
            }

            dao.clearLogs()
            dao.clearDailyNotes()
            dao.clearMissionCompletions()
            dao.clearNoFapEvents()
            dao.clearStreakRecords()
            dao.clearAchievements()
            dao.clearWeeklyRewards()
            dao.clearActivities()
            dao.clearMissions()

            val today = DateUtil.todayKey()
            root.optJSONObject("settings")?.let { s ->
                dao.upsertSettings(
                    UserSettingsEntity(
                        id = 1,
                        displayName = s.optString("displayName", "Commander"),
                        weeklyTarget = s.optInt("weeklyTarget", 200).coerceIn(50, 2000),
                        pornStartDateKey = s.optString("pornStartDateKey", today),
                        moStartDateKey = s.optString("moStartDateKey", today),
                        trackMasturbationSeparately = s.optBoolean("trackMasturbationSeparately", true),
                        pornBestStreak = s.optInt("pornBestStreak", 0),
                        moBestStreak = s.optInt("moBestStreak", 0),
                        commitmentStatement = s.optString("commitmentStatement", ""),
                        sleepTarget = s.optString("sleepTarget", "23:00"),
                        koreanTargetMinutes = s.optInt("koreanTargetMinutes", 60),
                        morningRoutineNote = s.optString("morningRoutineNote", ""),
                        nightRoutineNote = s.optString("nightRoutineNote", ""),
                        defaultWeeklyReward = s.optString("defaultWeeklyReward", "Watch a favorite movie"),
                        sfxEnabled = s.optBoolean("sfxEnabled", true),
                        sfxVolume = s.optDouble("sfxVolume", 0.6).toFloat().coerceIn(0f, 1f),
                        ambientEnabled = s.optBoolean("ambientEnabled", false),
                        ambientVolume = s.optDouble("ambientVolume", 0.25).toFloat().coerceIn(0f, 1f),
                        themePresetId = s.optString("themePresetId", "cyber_cyan"),
                        highestLevelCelebrated = s.optInt("highestLevelCelebrated", 1),
                        celebratedWeeksCsv = s.optString("celebratedWeeksCsv", ""),
                        celebratedMilestonesCsv = s.optString("celebratedMilestonesCsv", "")
                    )
                )
            } ?: dao.upsertSettings(SeedDefaults.defaultSettings(today))

            val activitiesArr = root.optJSONArray("activities")
            val acts = buildList {
                if (activitiesArr != null) {
                    for (i in 0 until activitiesArr.length()) {
                        val o = activitiesArr.getJSONObject(i)
                        add(
                            ActivityDefinitionEntity(
                                id = o.getString("id"),
                                title = o.getString("title"),
                                description = o.optString("description", ""),
                                points = o.getInt("points"),
                                isNegative = o.getBoolean("isNegative"),
                                category = o.optString("category", "General"),
                                iconKey = o.optString("iconKey", "star"),
                                isEnabled = o.optBoolean("isEnabled", true),
                                isDefault = o.optBoolean("isDefault", false),
                                sortOrder = o.optInt("sortOrder", i)
                            )
                        )
                    }
                }
            }
            dao.upsertActivities(if (acts.isNotEmpty()) acts else SeedDefaults.defaultActivities())

            var logCount = 0
            root.optJSONArray("logs")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    DailyLogEntryEntity(
                        dateKey = o.getString("dateKey"),
                        activityId = o.getString("activityId"),
                        titleSnapshot = o.optString("titleSnapshot", o.getString("activityId")),
                        pointsSnapshot = o.getInt("pointsSnapshot"),
                        isNegative = o.getBoolean("isNegative"),
                        note = o.optString("note", ""),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                }
                logCount = list.size
                dao.upsertLogs(list)
            }

            root.optJSONArray("dailyNotes")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    DailyNoteEntity(
                        dateKey = o.getString("dateKey"),
                        noteText = o.optString("noteText", ""),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                }
                dao.upsertDailyNotes(list)
            }

            val missionsArr = root.optJSONArray("missions")
            val missionsList = buildList {
                if (missionsArr != null) {
                    for (i in 0 until missionsArr.length()) {
                        val o = missionsArr.getJSONObject(i)
                        add(
                            MissionDefinitionEntity(
                                id = o.getString("id"),
                                codeLabel = o.optString("codeLabel", "MISSION"),
                                title = o.getString("title"),
                                description = o.optString("description", ""),
                                rewardPoints = o.optInt("rewardPoints", 10),
                                scheduleLabel = o.optString("scheduleLabel", "Daily"),
                                linkedActivityId = if (o.isNull("linkedActivityId")) null else o.optString("linkedActivityId"),
                                iconKey = o.optString("iconKey", "bolt"),
                                sortOrder = o.optInt("sortOrder", i),
                                isEnabled = o.optBoolean("isEnabled", true)
                            )
                        )
                    }
                }
            }
            dao.upsertMissions(if (missionsList.isNotEmpty()) missionsList else SeedDefaults.defaultMissions())

            root.optJSONArray("missionCompletions")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    MissionCompletionEntity(
                        dateKey = o.getString("dateKey"),
                        missionId = o.getString("missionId"),
                        rewardPointsSnapshot = o.optInt("rewardPointsSnapshot", 10),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                }
                dao.upsertMissionCompletions(list)
            }

            root.optJSONArray("noFapEvents")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    NoFapEventEntity(
                        dateKey = o.getString("dateKey"),
                        trackType = o.optString("trackType", "PORN"),
                        eventType = o.optString("eventType", "RESET"),
                        triggerNote = o.optString("triggerNote", ""),
                        previousStreakDays = o.optInt("previousStreakDays", 0),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                }
                dao.upsertNoFapEvents(list)
            }

            root.optJSONArray("streakRecords")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    StreakRecordEntity(
                        trackType = o.optString("trackType", "PORN"),
                        startDateKey = o.getString("startDateKey"),
                        endDateKey = o.getString("endDateKey"),
                        daysCount = o.optInt("daysCount", 0),
                        note = o.optString("note", "")
                    )
                }
                dao.upsertStreakRecords(list)
            }

            root.optJSONArray("achievements")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    AchievementEntity(
                        id = o.getString("id"),
                        unlockedDateKey = o.optString("unlockedDateKey", today),
                        unlockedAt = o.optLong("unlockedAt", System.currentTimeMillis())
                    )
                }
                dao.upsertAchievements(list)
            }

            root.optJSONArray("weeklyRewards")?.let { arr ->
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    WeeklyRewardEntity(
                        weekKey = o.getString("weekKey"),
                        rewardTitle = o.optString("rewardTitle", "Weekly reward"),
                        isUnlocked = o.optBoolean("isUnlocked", false),
                        isClaimed = o.optBoolean("isClaimed", false),
                        unlockedAt = if (o.isNull("unlockedAt")) null else o.optLong("unlockedAt")
                    )
                }
                dao.upsertWeeklyRewards(list)
            }

            logCount
        }
    }

    suspend fun resetAllData() {
        dao.clearLogs()
        dao.clearDailyNotes()
        dao.clearMissionCompletions()
        dao.clearNoFapEvents()
        dao.clearStreakRecords()
        dao.clearAchievements()
        dao.clearWeeklyRewards()
        dao.clearActivities()
        dao.clearMissions()
        dao.upsertSettings(SeedDefaults.defaultSettings())
        dao.upsertActivities(SeedDefaults.defaultActivities())
        dao.upsertMissions(SeedDefaults.defaultMissions())
    }
}
