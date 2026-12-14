package com.devforgely.beeproductive.ui.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CalendarMonthTest {
    @Test
    fun june2026StartsMondayAndJoinsAStreakRun() {
        val month = YearMonth.of(2026, 6)
        val marked = (1..11).map { month.atDay(it) }.toSet()
        val repaired = setOf(month.atDay(3))
        val today = LocalDate.of(2026, 6, 13)
        val cells = streakMonthDays(month, today, marked, repaired)
        assertEquals(35, cells.size)
        assertEquals(month.atDay(1), cells[0].date)
        val day1 = cells.first { it.date == month.atDay(1) }
        assertTrue(day1.marked)
        assertFalse(day1.joinLeft)
        assertTrue(day1.joinRight)
        val day3 = cells.first { it.date == month.atDay(3) }
        assertTrue(day3.marked)
        assertTrue(day3.repaired)
        assertTrue(day3.joinLeft)
        assertTrue(day3.joinRight)
        val day11 = cells.first { it.date == month.atDay(11) }
        assertTrue(day11.marked)
        assertTrue(day11.joinLeft)
        assertFalse(day11.joinRight)
        val day13 = cells.first { it.date == today }
        assertTrue(day13.isToday)
        assertFalse(day13.marked)
    }

    @Test
    fun otherMonthsKeepTheirOwnStreakDays() {
        val june = YearMonth.of(2026, 6)
        val july = YearMonth.of(2026, 7)
        val marked = setOf(
            june.atDay(30),
            july.atDay(1),
            july.atDay(2),
        )
        val juneCells = streakMonthDays(june, LocalDate.of(2026, 7, 10), marked, emptySet())
        val julyCells = streakMonthDays(july, LocalDate.of(2026, 7, 10), marked, emptySet())
        assertTrue(juneCells.first { it.date == june.atDay(30) }.marked)
        assertFalse(juneCells.first { it.date == june.atDay(29) }.marked)
        assertTrue(julyCells.first { it.date == july.atDay(1) }.marked)
        assertTrue(julyCells.first { it.date == july.atDay(2) }.marked)
        assertTrue(julyCells.first { it.date == july.atDay(1) }.joinRight)
        assertFalse(julyCells.first { it.date == july.atDay(3) }.marked)
    }
}
