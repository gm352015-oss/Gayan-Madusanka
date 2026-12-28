package com.example.domain

data class LevelSpec(
    val level: Int,
    val title: String,
    val minXp: Int,
    val badgeIcon: String,
    val tagline: String
)

data class StreakMilestone(
    val days: Int,
    val title: String,
    val subtitle: String,
    val iconKey: String
)

data class AchievementSpec(
    val id: String,
    val title: String,
    val description: String,
    val conditionText: String,
    val iconKey: String
)

object GameCatalog {

    val levels: List<LevelSpec> = listOf(
        LevelSpec(1, "Beginner", 0, "eco", "The first conscious step away from autopilot."),
        LevelSpec(2, "Awakening", 150, "bolt", "You notice your triggers before they steer you."),
        LevelSpec(3, "Focused", 380, "center_focus", "Deep work and Korean study become rhythmic."),
        LevelSpec(4, "Disciplined", 700, "shield", "Action leads; mood follows."),
        LevelSpec(5, "Consistent", 1120, "trending_up", "Small wins compound week after week."),
        LevelSpec(6, "Resilient", 1650, "fitness", "Setbacks become data points, never dead ends."),
        LevelSpec(7, "Strategic", 2300, "psychology", "Your environment is engineered for focus."),
        LevelSpec(8, "Elite", 3100, "diamond", "High standards feel natural and sustainable."),
        LevelSpec(9, "Master", 4100, "military_tech", "Calm command over attention and energy."),
        LevelSpec(10, "The Great Escape", 5300, "rocket", "Self-directed living, one day at a time.")
    )

    val noFapMilestones: List<StreakMilestone> = listOf(
        StreakMilestone(1, "The Beginning", "A clear personal commitment starts today.", "flag"),
        StreakMilestone(3, "First Challenge", "Early awareness of urges and routine cues.", "bolt"),
        StreakMilestone(7, "One Week Strong", "Seven consecutive days of practicing choice.", "shield"),
        StreakMilestone(14, "Two-Week Commitment", "Repeating alternative responses in real life.", "star"),
        StreakMilestone(21, "Building Consistency", "Three weeks of intentional self-monitoring.", "local_fire"),
        StreakMilestone(30, "One Month Milestone", "A full month of aligned daily decisions.", "workspace_premium"),
        StreakMilestone(45, "Stronger Habits", "Refining what actually supports your wellbeing.", "fitness"),
        StreakMilestone(60, "Discipline Builder", "Two months tracking triggers without shame.", "diamond"),
        StreakMilestone(90, "Long-Term Commitment", "Quarterly milestone of steady self-management.", "military_tech"),
        StreakMilestone(180, "Advanced Discipline", "Half a year honoring your personal boundaries.", "auto_awesome"),
        StreakMilestone(365, "One Year Achievement", "A full year of intentional living.", "rocket")
    )

    val achievements: List<AchievementSpec> = listOf(
        AchievementSpec(
            id = "early_riser",
            title = "Early Riser",
            description = "Started your mornings with intention and momentum.",
            conditionText = "Complete Morning Routine 7 times",
            iconKey = "wb_sunny"
        ),
        AchievementSpec(
            id = "korean_warrior",
            title = "Korean Warrior",
            description = "Built serious consistency in Korean language study.",
            conditionText = "Complete 30 Korean study sessions",
            iconKey = "translate"
        ),
        AchievementSpec(
            id = "focus_master",
            title = "Focus Master",
            description = "Trained sustained attention without distraction.",
            conditionText = "Complete 20 Deep Work sessions",
            iconKey = "center_focus"
        ),
        AchievementSpec(
            id = "digital_minimalist",
            title = "Digital Minimalist",
            description = "Kept unnecessary scrolling off your daily scorecard.",
            conditionText = "7 tracked days without phone distraction penalty",
            iconKey = "phonelink_off"
        ),
        AchievementSpec(
            id = "night_guardian",
            title = "Night Guardian",
            description = "Protected sleep hygiene and evening wind-down.",
            conditionText = "Complete Night Routine 7 times",
            iconKey = "nights_stay"
        ),
        AchievementSpec(
            id = "one_week_strong",
            title = "One Week Strong",
            description = "Reached 7 consecutive days on your NoFap commitment.",
            conditionText = "Reach a 7-day NoFap streak",
            iconKey = "shield"
        ),
        AchievementSpec(
            id = "thirty_day_resolve",
            title = "One Month Milestone",
            description = "Maintained your commitment for 30 consecutive days.",
            conditionText = "Reach a 30-day NoFap streak",
            iconKey = "workspace_premium"
        ),
        AchievementSpec(
            id = "weekly_champion",
            title = "Weekly Champion",
            description = "Conquered the 200+ net discipline point weekly target.",
            conditionText = "Hit 200+ net points in any week",
            iconKey = "emoji_events"
        ),
        AchievementSpec(
            id = "monthly_champion",
            title = "Monthly Champion",
            description = "Sustained elite discipline across four full weeks.",
            conditionText = "Reach 200+ net points in 4 different weeks",
            iconKey = "military_tech"
        ),
        AchievementSpec(
            id = "comeback_king",
            title = "Comeback King",
            description = "Learned from a setback and restarted cleanly.",
            conditionText = "Log 3+ clean days after a relapse/reset",
            iconKey = "replay"
        ),
        AchievementSpec(
            id = "consistency_master",
            title = "Consistency Master",
            description = "Completed all daily priorities again and again.",
            conditionText = "Log 'Completed all daily priorities' 14 times",
            iconKey = "verified"
        ),
        AchievementSpec(
            id = "first_steps",
            title = "First Signal",
            description = "Logged your very first discipline activity.",
            conditionText = "Complete 1 positive activity",
            iconKey = "flag"
        )
    )
}
