package com.devforgely.beeproductive.domain

import com.devforgely.beeproductive.domain.model.HiveSnapshot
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
}
