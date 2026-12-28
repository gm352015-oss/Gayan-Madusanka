package com.example.domain

import kotlin.math.max

enum class DayPerformance(val label: String) {
    EXCELLENT("Excellent"),
    GOOD("Good"),
    AVERAGE("Average"),
    DIFFICULT("Difficult"),
    NO_DATA("No Data")
}

data class LevelProgress(
    val level: LevelSpec,
    val nextLevel: LevelSpec?,
    val totalXp: Int,
    val xpIntoLevel: Int,
    val xpForNextLevel: Int,
    val progressFraction: Float
)

data class DayScoreSummary(
    val dateKey: String,
    val positivePoints: Int,
    val negativePoints: Int,
    val netScore: Int,
    val completedCount: Int,
    val totalActivePositiveTasks: Int,
    val completionPercent: Int,
    val penaltyCount: Int,
    val performance: DayPerformance,
    val hasEntries: Boolean
)

data class WeeklySummary(
    val mondayKey: String,
    val weekKey: String,
    val label: String,
    val targetPoints: Int,
    val positivePoints: Int,
    val negativePoints: Int,
    val netScore: Int,
    val remainingToTarget: Int,
    val progressFraction: Float,
    val completionPercent: Int,
    val successfulDays: Int,
    val targetReached: Boolean,
    val dailyScores: List<DayScoreSummary>
)

data class HabitStat(
    val activityId: String,
    val title: String,
    val completions: Int,
    val isNegative: Boolean
)

object GameEngine {

    /**
     * Net daily/weekly score can never drop below zero.
     */
    fun calculateNetScore(positivePoints: Int, negativePoints: Int): Int {
        return max(0, positivePoints - negativePoints)
    }

    fun computeLevel(totalXp: Int): LevelProgress {
        val safeXp = max(0, totalXp)
        val sorted = GameCatalog.levels
        val currentIdx = sorted.indexOfLast { safeXp >= it.minXp }.coerceAtLeast(0)
        val current = sorted[currentIdx]
        val next = sorted.getOrNull(currentIdx + 1)
        return if (next == null) {
            LevelProgress(
                level = current,
                nextLevel = null,
                totalXp = safeXp,
                xpIntoLevel = safeXp - current.minXp,
                xpForNextLevel = 0,
                progressFraction = 1f
            )
        } else {
            val span = (next.minXp - current.minXp).coerceAtLeast(1)
            val into = (safeXp - current.minXp).coerceAtLeast(0)
            LevelProgress(
                level = current,
                nextLevel = next,
                totalXp = safeXp,
                xpIntoLevel = into,
                xpForNextLevel = next.minXp - safeXp,
                progressFraction = (into.toFloat() / span.toFloat()).coerceIn(0f, 1f)
            )
        }
    }

    fun classifyDay(
        hasEntries: Boolean,
        netScore: Int,
        negativePoints: Int
    ): DayPerformance {
        if (!hasEntries) return DayPerformance.NO_DATA
        return when {
            netScore >= 70 -> DayPerformance.EXCELLENT
            netScore >= 40 -> DayPerformance.GOOD
            netScore >= 15 || (netScore > 0 && negativePoints < 20) -> DayPerformance.AVERAGE
            else -> DayPerformance.DIFFICULT
        }
    }

    fun motivationalMessage(completionPercent: Int, netScore: Int, streakDays: Int): String {
        return when {
            completionPercent >= 90 -> "Full command today. Protect your rest tonight and lock it in."
            completionPercent >= 65 -> "Strong momentum. One disciplined decision at a time."
            completionPercent >= 35 -> "Your future is built by the actions you repeat."
            netScore > 0 -> "Small victories. Every single day."
            streakDays >= 7 -> "Day $streakDays stays alive. Start with one quick win."
            else -> "Progress beats perfection. Pick one small task and begin."
        }
    }

    fun currentMilestone(streakDays: Int): StreakMilestone? {
        return GameCatalog.noFapMilestones.lastOrNull { streakDays >= it.days }
    }

    fun nextMilestone(streakDays: Int): StreakMilestone? {
        return GameCatalog.noFapMilestones.firstOrNull { streakDays < it.days }
    }
}
