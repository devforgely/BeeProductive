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

    private fun habit(id: Long) = HabitItem(
        id = id,
        title = "H$id",
        description = "",
        area = LifeArea.HEALTH_ENERGY,
        active = true,
        doneToday = false,
    )
}
