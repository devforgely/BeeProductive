package com.devforgely.beeproductive.domain

import com.devforgely.beeproductive.domain.model.CycleStage
import com.devforgely.beeproductive.domain.model.CycleView
import com.devforgely.beeproductive.domain.model.ForageItem
import com.devforgely.beeproductive.domain.model.HabitItem
import com.devforgely.beeproductive.domain.model.HiveSnapshot
import com.devforgely.beeproductive.domain.model.HoneyLedgerItem
import com.devforgely.beeproductive.domain.model.LifeArea
import com.devforgely.beeproductive.domain.model.LogItem
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class HiveSnapshotTest {
    private val today = LocalDate.of(2026, 12, 7)

    @Test
    fun daysInHiveIsZeroOnTheFirstDay() {
        val snapshot = HiveSnapshot(today = today, hiveStartedOn = today)
        assertEquals(0, snapshot.daysInHive)
    }

    @Test
    fun daysInHiveCountsCalendarDaysSinceTheHiveStarted() {
        val snapshot = HiveSnapshot(today = today, hiveStartedOn = today.minusDays(5))
        assertEquals(5, snapshot.daysInHive)
    }

    @Test
    fun daysInHiveIsZeroWhenTheHiveHasNotStarted() {
        assertEquals(0, HiveSnapshot(today = today).daysInHive)
    }

    @Test
    fun energyShownClearsAfterTodaysForageOnly() {
        val yesterday = today.minusDays(1)
        val cycle = CycleView(1L, LifeArea.HEALTH_ENERGY, 1, CycleStage.NECTAR_FLOW)
        val filling = HiveSnapshot(
            cycle = cycle,
            honeyLedger = listOf(HoneyLedgerItem(1L, today, 50)),
            forages = listOf(ForageItem(yesterday)),
            today = today,
        )
        assertEquals(50, filling.energyShown)
        assertEquals(1, filling.forages.size)
        val claimed = filling.copy(forages = filling.forages + ForageItem(today))
        assertEquals(0, claimed.energyShown)
        assertEquals(2, claimed.forages.size)
    }

    @Test
    fun goalMetDaysRequiresTheDailyGoal() {
        val habits = (1L..3L).map { habit(it) }
        val snapshot = HiveSnapshot(
            habits = habits,
            logs = listOf(
                LogItem(1, today, true),
                LogItem(2, today, true),
                LogItem(3, today, true),
                LogItem(1, today.minusDays(1), true),
            ),
            today = today,
        )
        assertEquals(setOf(today), snapshot.goalMetDays)
        assertEquals(setOf(today), snapshot.streakDays)
        assertEquals(1, snapshot.streak)
    }

    @Test
    fun areaWeekDaysCountUniqueDaysThisWeekAndIgnoreGaps() {
        val monday = LocalDate.of(2026, 12, 7)
        val wednesday = monday.plusDays(2)
        val snapshot = HiveSnapshot(
            habits = listOf(habit(1), habit(2, LifeArea.MIND_FOCUS)),
            logs = listOf(
                LogItem(1, monday, true),
                LogItem(1, wednesday, true),
                LogItem(2, wednesday, true),
            ),
            today = wednesday,
        )
        assertEquals(2, snapshot.areaWeekDays(LifeArea.HEALTH_ENERGY))
        assertEquals(1, snapshot.areaWeekDays(LifeArea.MIND_FOCUS))
        assertEquals(2, snapshot.areaWeekCompletions(LifeArea.HEALTH_ENERGY))
        assertEquals(1, snapshot.areaRun(LifeArea.HEALTH_ENERGY))
    }

    @Test
    fun hiveCellsFollowFinishedGoalsAndSpanFilters() {
        val monday = LocalDate.of(2026, 12, 7)
        val lastMonth = LocalDate.of(2026, 11, 30)
        val snapshot = HiveSnapshot(
            habits = listOf(habit(1), habit(2, LifeArea.WORK_GOALS)),
            logs = listOf(
                LogItem(1, lastMonth, true),
                LogItem(1, monday, true),
                LogItem(2, monday.plusDays(1), true),
                LogItem(2, monday.plusDays(1), false),
            ),
            today = monday.plusDays(2),
        )
        assertEquals(3, snapshot.hiveCells().size)
        assertEquals(2, snapshot.hiveCellsSince(monday).size)
        assertEquals(1, snapshot.hiveCellsSince(monday.withDayOfMonth(1)).count { it.area == LifeArea.WORK_GOALS })
        assertEquals(2, snapshot.areaCellCounts()[LifeArea.HEALTH_ENERGY])
        assertEquals(1, snapshot.areaCellCounts(monday)[LifeArea.WORK_GOALS])
    }

    @Test
    fun celebrationMajorityPrefersTheTopAreaThenTheLatestTie() {
        val snapshot = HiveSnapshot(
            habits = listOf(
                habit(1),
                habit(2),
                habit(3, LifeArea.MIND_FOCUS),
            ),
            logs = listOf(
                LogItem(1, today, true, 1),
                LogItem(2, today, true, 2),
                LogItem(3, today, true, 3),
            ),
            today = today,
        )
        assertEquals(LifeArea.HEALTH_ENERGY, snapshot.celebrationMajorityArea())
        assertEquals(3, snapshot.celebrationRoundCells())
        val tied = snapshot.copy(
            logs = listOf(
                LogItem(1, today, true, 1),
                LogItem(3, today, true, 4),
            ),
        )
        assertEquals(LifeArea.MIND_FOCUS, tied.celebrationMajorityArea())
        assertEquals(null, HiveSnapshot(today = today).celebrationMajorityArea())
    }

    @Test
    fun milestonesCountReachedWeeklyMarksAcrossQuestAreas() {
        val monday = LocalDate.of(2026, 12, 7)
        val snapshot = HiveSnapshot(
            habits = listOf(habit(1), habit(2, LifeArea.MIND_FOCUS)),
            logs = listOf(
                LogItem(1, monday, true),
                LogItem(1, monday.plusDays(1), true),
                LogItem(1, monday.plusDays(2), true),
                LogItem(2, monday, true),
            ),
            today = monday.plusDays(2),
        )
        assertEquals(3, snapshot.milestones)
    }

    @Test
    fun streakDaysIncludeRepairedDays() {
        val yesterday = today.minusDays(1)
        val snapshot = HiveSnapshot(
            habits = listOf(habit(1)),
            logs = listOf(LogItem(1, today, true)),
            repairedDays = setOf(yesterday),
            today = today,
        )
        assertEquals(setOf(today), snapshot.goalMetDays)
        assertEquals(setOf(today, yesterday), snapshot.streakDays)
        assertEquals(2, snapshot.streak)
    }

    private fun habit(id: Long, area: LifeArea = LifeArea.HEALTH_ENERGY) = HabitItem(
        id = id,
        title = "H$id",
        description = "",
        area = area,
        active = true,
        doneToday = false,
    )
}
