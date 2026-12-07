package com.devforgely.beeproductive.domain.model

import java.time.LocalDate

data class HabitLogMark(
    val habitId: Long,
    val day: LocalDate,
    val completed: Boolean,
)

data class RepairPlan(
    val day: LocalDate,
    val honey: Int,
)

data class RepairApplication(
    val logs: List<HabitLogMark>,
    val repairedDays: List<LocalDate>,
)

object StreakCalculator {
    fun current(
        today: LocalDate,
        goalDays: Set<LocalDate>,
        repairedDays: Set<LocalDate>,
    ): Int {
        val met = goalDays + repairedDays
        var cursor = if (today in met) today else today.minusDays(1)
        if (cursor !in met) return 0
        var streak = 0
        while (cursor in met) {
            streak += 1
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun longest(days: Set<LocalDate>): Int {
        if (days.isEmpty()) return 0
        val sorted = days.sorted()
        var best = 1
        var run = 1
        for (index in 1 until sorted.size) {
            val gap = java.time.temporal.ChronoUnit.DAYS.between(sorted[index - 1], sorted[index])
            if (gap == 1L) {
                run += 1
                if (run > best) best = run
            } else if (gap > 1L) {
                run = 1
            }
        }
        return best
    }
}

object StreakRepair {
    fun plan(
        today: LocalDate,
        goalDays: Set<LocalDate>,
        repairedDays: Set<LocalDate>,
        alreadyRepairedThisStage: Boolean,
    ): RepairPlan? {
        if (alreadyRepairedThisStage) return null
        val yesterday = today.minusDays(1)
        if (yesterday in goalDays || yesterday in repairedDays) return null
        return RepairPlan(day = yesterday, honey = HoneyRules.REPAIR_HONEY)
    }

    fun apply(logs: List<HabitLogMark>, plan: RepairPlan): RepairApplication {
        return RepairApplication(
            logs = logs,
            repairedDays = listOf(plan.day),
        )
    }
}
