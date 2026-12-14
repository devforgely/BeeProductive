package com.devforgely.beeproductive.domain

import com.devforgely.beeproductive.domain.model.HabitRepeat
import com.devforgely.beeproductive.domain.model.dueOn
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HabitRepeatTest {
    private val start = LocalDate.of(2026, 12, 14)

    @Test
    fun noneIsOnlyDueOnTheScheduledDay() {
        assertTrue(dueOn(HabitRepeat.NONE, start, false, start))
        assertFalse(dueOn(HabitRepeat.NONE, start, false, start.plusDays(1)))
        assertFalse(dueOn(HabitRepeat.NONE, start, false, start.minusDays(1)))
    }

    @Test
    fun dailyStartsOnTheScheduledDay() {
        assertFalse(dueOn(HabitRepeat.DAILY, start, false, start.minusDays(1)))
        assertTrue(dueOn(HabitRepeat.DAILY, start, false, start))
        assertTrue(dueOn(HabitRepeat.DAILY, start, false, start.plusDays(3)))
    }

    @Test
    fun weeklyMatchesTheWeekdayFromTheStartDate() {
        assertTrue(dueOn(HabitRepeat.WEEKLY, start, false, start))
        assertFalse(dueOn(HabitRepeat.WEEKLY, start, false, start.plusDays(1)))
        assertTrue(dueOn(HabitRepeat.WEEKLY, start, false, start.plusDays(7)))
        assertFalse(dueOn(HabitRepeat.WEEKLY, start, false, start.minusDays(7)))
    }

    @Test
    fun monthlyMatchesTheDayOfMonth() {
        assertTrue(dueOn(HabitRepeat.MONTHLY, start, false, start))
        assertFalse(dueOn(HabitRepeat.MONTHLY, start, false, start.plusDays(1)))
        assertTrue(dueOn(HabitRepeat.MONTHLY, start, false, start.plusMonths(1)))
        assertFalse(dueOn(HabitRepeat.MONTHLY, start, false, start.minusMonths(1)))
    }

    @Test
    fun monthlyClampsToTheLastDayWhenTheMonthIsShorter() {
        val late = LocalDate.of(2026, 1, 31)
        assertTrue(dueOn(HabitRepeat.MONTHLY, late, false, LocalDate.of(2026, 2, 28)))
        assertFalse(dueOn(HabitRepeat.MONTHLY, late, false, LocalDate.of(2026, 2, 27)))
        assertTrue(dueOn(HabitRepeat.MONTHLY, late, false, LocalDate.of(2026, 3, 31)))
    }
}
