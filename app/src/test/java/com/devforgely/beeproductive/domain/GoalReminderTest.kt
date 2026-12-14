package com.devforgely.beeproductive.domain

import com.devforgely.beeproductive.domain.model.HabitRepeat
import com.devforgely.beeproductive.domain.model.HabitTimeSlot
import com.devforgely.beeproductive.domain.model.nextReminderAt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class GoalReminderTest {
    private val zone = ZoneId.of("UTC")
    private val day = LocalDate.of(2026, 12, 14)

    @Test
    fun oneOffUsesTodaysSlotWhenItIsStillAhead() {
        val now = at(day, 7, 30)
        val next = nextReminderAt(day, HabitTimeSlot.START_OF_DAY, HabitRepeat.NONE, false, now)
        assertEquals(at(day, 8, 0), next)
    }

    @Test
    fun oneOffDoesNotFireAfterTheSlotHasPassed() {
        val now = at(day, 9, 0)
        val next = nextReminderAt(day, HabitTimeSlot.START_OF_DAY, HabitRepeat.NONE, false, now)
        assertNull(next)
    }

    @Test
    fun dailyMovesToTomorrowAfterTodaysSlot() {
        val now = at(day, 9, 0)
        val next = nextReminderAt(day, HabitTimeSlot.START_OF_DAY, HabitRepeat.DAILY, false, now)
        assertEquals(at(day.plusDays(1), 8, 0), next)
    }

    @Test
    fun weeklyWaitsForTheMatchingWeekday() {
        val monday = LocalDate.of(2026, 12, 14)
        val tuesday = monday.plusDays(1)
        val next = nextReminderAt(
            scheduledDate = monday,
            timeSlot = HabitTimeSlot.MIDDAY,
            repeat = HabitRepeat.WEEKLY,
            keepUntilComplete = false,
            now = at(tuesday, 10, 0),
        )
        assertEquals(at(monday.plusDays(7), 12, 0), next)
    }

    @Test
    fun keepUntilCompleteKeepsDailyNudgesAfterTheOriginalDate() {
        val now = at(day.plusDays(2), 10, 0)
        val next = nextReminderAt(day, HabitTimeSlot.MIDDAY, HabitRepeat.NONE, true, now)
        assertEquals(at(day.plusDays(2), 12, 0), next)
    }

    @Test
    fun doesNotRemindBeforeTheScheduledDate() {
        val now = at(day.minusDays(1), 10, 0)
        val next = nextReminderAt(day, HabitTimeSlot.MIDDAY, HabitRepeat.DAILY, false, now)
        assertEquals(at(day, 12, 0), next)
    }

    @Test
    fun monthlyWaitsForTheNextMatchingDay() {
        val now = at(day.plusDays(1), 10, 0)
        val next = nextReminderAt(day, HabitTimeSlot.MIDDAY, HabitRepeat.MONTHLY, false, now)
        assertEquals(at(day.plusMonths(1), 12, 0), next)
    }

    private fun at(date: LocalDate, hour: Int, minute: Int): ZonedDateTime {
        return ZonedDateTime.of(date, LocalTime.of(hour, minute), zone)
    }
}
