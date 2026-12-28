package com.example

import com.example.domain.DateUtil
import com.example.domain.DayPerformance
import com.example.domain.GameCatalog
import com.example.domain.GameEngine
import com.example.domain.ScienceContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineUnitTest {

    @Test
    fun netScore_neverDropsBelowZero() {
        assertEquals(0, GameEngine.calculateNetScore(10, 45))
        assertEquals(0, GameEngine.calculateNetScore(0, 20))
        assertEquals(35, GameEngine.calculateNetScore(50, 15))
    }

    @Test
    fun levelProgression_respectsThresholds() {
        val lvl1 = GameEngine.computeLevel(0)
        assertEquals(1, lvl1.level.level)
        assertEquals("Beginner", lvl1.level.title)

        val lvl2 = GameEngine.computeLevel(150)
        assertEquals(2, lvl2.level.level)
        assertEquals("Awakening", lvl2.level.title)

        val lvl10 = GameEngine.computeLevel(9999)
        assertEquals(10, lvl10.level.level)
        assertEquals("The Great Escape", lvl10.level.title)
        assertEquals(1f, lvl10.progressFraction, 0.001f)
    }

    @Test
    fun dayClassification_matchesPerformanceBands() {
        assertEquals(DayPerformance.NO_DATA, GameEngine.classifyDay(false, 0, 0))
        assertEquals(DayPerformance.EXCELLENT, GameEngine.classifyDay(true, 75, 0))
        assertEquals(DayPerformance.GOOD, GameEngine.classifyDay(true, 45, 5))
        assertEquals(DayPerformance.AVERAGE, GameEngine.classifyDay(true, 20, 10))
        assertEquals(DayPerformance.DIFFICULT, GameEngine.classifyDay(true, 0, 20))
    }

    @Test
    fun dateUtil_handlesMonthAndYearBoundaries() {
        assertEquals("2027-01-01", DateUtil.addDays("2026-12-31", 1))
        assertEquals(7, DateUtil.streakDaysSince("2026-12-21", "2026-12-27"))
        assertEquals(1, DateUtil.streakDaysSince("2026-12-27", "2026-12-27"))
        assertEquals(0, DateUtil.streakDaysSince("2026-12-28", "2026-12-27"))

        val week = DateUtil.weekDateKeys("2026-12-27") // Sunday
        assertEquals(7, week.size)
        assertEquals("2026-12-21", week.first()) // Monday
        assertEquals("2026-12-27", week.last())  // Sunday
    }

    @Test
    fun scienceContent_andMilestones_areComplete() {
        assertEquals(9, ScienceContent.timeline.size)
        assertTrue(ScienceContent.DISCLAIMER.contains("not a medical treatment"))
        assertTrue(ScienceContent.references.isNotEmpty())
        assertEquals(11, GameCatalog.noFapMilestones.size)
        assertEquals(10, GameCatalog.levels.size)
    }
}
