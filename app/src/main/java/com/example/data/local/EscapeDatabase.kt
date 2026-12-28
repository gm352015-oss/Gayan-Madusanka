package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.domain.DateUtil

@Database(
    entities = [
        ActivityDefinitionEntity::class,
        DailyLogEntryEntity::class,
        DailyNoteEntity::class,
        MissionDefinitionEntity::class,
        MissionCompletionEntity::class,
        NoFapEventEntity::class,
        StreakRecordEntity::class,
        AchievementEntity::class,
        WeeklyRewardEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class EscapeDatabase : RoomDatabase() {
    abstract fun escapeDao(): EscapeDao

    companion object {
        @Volatile
        private var INSTANCE: EscapeDatabase? = null

        fun getInstance(context: Context): EscapeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EscapeDatabase::class.java,
                    "the_great_escape.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object SeedDefaults {

    fun defaultActivities(): List<ActivityDefinitionEntity> = listOf(
        // POSITIVE POINTS (exact scoring table from spec)
        ActivityDefinitionEntity("pos_transition", "Transition Ritual completed", "Reset between tasks or modes intentionally.", 10, false, "Routine", "swap", sortOrder = 1),
        ActivityDefinitionEntity("pos_korean_lesson", "Daily Korean Lesson completed", "Finish today's structured Korean lesson.", 20, false, "Korean", "translate", sortOrder = 2),
        ActivityDefinitionEntity("pos_timely_sleep", "Timely Sleep completed", "Lights out by your target sleep time.", 10, false, "Sleep", "bedtime", sortOrder = 3),
        ActivityDefinitionEntity("pos_pushups", "Morning Push-ups completed", "Activate your body early in the day.", 10, false, "Health", "fitness", sortOrder = 4),
        ActivityDefinitionEntity("pos_morning_routine", "Morning Routine completed", "Execute your full morning sequence.", 10, false, "Routine", "wb_sunny", sortOrder = 5),
        ActivityDefinitionEntity("pos_night_routine", "Night Routine completed", "Wind down cleanly with zero late scrolling.", 10, false, "Sleep", "nights_stay", sortOrder = 6),
        ActivityDefinitionEntity("pos_deep_work", "30 Minutes Deep Work", "Single-task focus block without switching.", 15, false, "Focus", "center_focus", sortOrder = 7),
        ActivityDefinitionEntity("pos_korean_60", "60 Minutes Focused Korean Study", "Extended immersion, vocab, or reading.", 15, false, "Korean", "menu_book", sortOrder = 8),
        ActivityDefinitionEntity("pos_no_phone_study", "No Phone During Study Session", "Phone placed out of reach while studying.", 10, false, "Digital", "phonelink_off", sortOrder = 9),
        ActivityDefinitionEntity("pos_exercise", "Physical Exercise", "Workout, run, walk, or mobility training.", 15, false, "Health", "directions_run", sortOrder = 10),
        ActivityDefinitionEntity("pos_journaling", "Journaling completed", "Reflect on thoughts, wins, and triggers.", 5, false, "Mind", "edit_note", sortOrder = 11),
        ActivityDefinitionEntity("pos_meditation", "Meditation completed", "Quiet breathwork or mindfulness practice.", 5, false, "Mind", "self_improvement", sortOrder = 12),
        ActivityDefinitionEntity("pos_sunday_review", "Sunday Weekly Review", "Audit scores, triggers, and next week plan.", 20, false, "Review", "event_note", sortOrder = 13),
        ActivityDefinitionEntity("pos_all_priorities", "Completed all daily priorities", "Cleared every core commitment for today.", 15, false, "Bonus", "verified", sortOrder = 14),

        // NEGATIVE POINTS (exact penalty table from spec)
        ActivityDefinitionEntity("neg_phone", "Unnecessary phone distraction", "Unplanned scrolling or checking loops.", 15, true, "Digital", "smartphone", sortOrder = 1),
        ActivityDefinitionEntity("neg_porn", "Pornography consumption", "Manual accountability entry — zero shame.", 20, true, "Habit", "visibility_off", sortOrder = 2),
        ActivityDefinitionEntity("neg_procrastination", "Avoidable procrastination", "Delaying a clear priority without cause.", 10, true, "Focus", "hourglass", sortOrder = 3),
        ActivityDefinitionEntity("neg_missed_korean", "Missing planned Korean study without a valid reason", "Skipped planned session without adjustment.", 10, true, "Korean", "translate", sortOrder = 4),
        ActivityDefinitionEntity("neg_late_scroll", "Staying up late because of unnecessary scrolling", "Missed sleep target due to screen time.", 10, true, "Sleep", "bedtime_off", sortOrder = 5)
    )

    fun defaultMissions(): List<MissionDefinitionEntity> = listOf(
        MissionDefinitionEntity(
            id = "mission_01",
            codeLabel = "MISSION 01",
            title = "MASTER YOUR MORNING",
            description = "Complete morning routine.",
            rewardPoints = 10,
            scheduleLabel = "Daily • Morning",
            linkedActivityId = "pos_morning_routine",
            iconKey = "wb_sunny",
            sortOrder = 1
        ),
        MissionDefinitionEntity(
            id = "mission_02",
            codeLabel = "MISSION 02",
            title = "KOREAN WARRIOR",
            description = "Study Korean for at least 30 minutes.",
            rewardPoints = 20,
            scheduleLabel = "Daily • Study",
            linkedActivityId = "pos_korean_lesson",
            iconKey = "translate",
            sortOrder = 2
        ),
        MissionDefinitionEntity(
            id = "mission_03",
            codeLabel = "MISSION 03",
            title = "DIGITAL CONTROL",
            description = "Avoid unnecessary phone scrolling during study time.",
            rewardPoints = 10,
            scheduleLabel = "Daily • Focus",
            linkedActivityId = "pos_no_phone_study",
            iconKey = "phonelink_off",
            sortOrder = 3
        ),
        MissionDefinitionEntity(
            id = "mission_04",
            codeLabel = "MISSION 04",
            title = "PHYSICAL DISCIPLINE",
            description = "Complete push-ups or exercise.",
            rewardPoints = 15,
            scheduleLabel = "Daily • Body",
            linkedActivityId = "pos_exercise",
            iconKey = "fitness",
            sortOrder = 4
        ),
        MissionDefinitionEntity(
            id = "mission_05",
            codeLabel = "MISSION 05",
            title = "NIGHT GUARDIAN",
            description = "Complete night routine and sleep on time.",
            rewardPoints = 10,
            scheduleLabel = "Daily • Night",
            linkedActivityId = "pos_night_routine",
            iconKey = "nights_stay",
            sortOrder = 5
        )
    )

    fun defaultSettings(todayKey: String = DateUtil.todayKey()): UserSettingsEntity {
        return UserSettingsEntity(
            id = 1,
            displayName = "Commander",
            weeklyTarget = 200,
            pornStartDateKey = todayKey,
            moStartDateKey = todayKey
        )
    }
}
