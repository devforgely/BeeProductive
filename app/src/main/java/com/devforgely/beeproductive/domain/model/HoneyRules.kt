package com.devforgely.beeproductive.domain.model

import java.time.LocalDate

object HoneyRules {
    const val HABIT_HONEY = 10
    const val FORAGE_HONEY = 5
    const val PLUS_FORAGE_BONUS = 5
    const val FOCUS_HONEY = 1
    const val FOCUS_BLOCK_MINUTES = 5
    const val ENERGY_CAP = 50
    const val REPAIR_HONEY = 8
    const val FREE_HABIT_CAP = 3
    const val CELL_CAPACITY = 10
    const val ROYAL_JELLY_HONEY = 50
    const val ROYAL_JELLY_WEEK_DAYS = 7

    fun royalJellyReason(area: LifeArea, monday: LocalDate): String =
        "royal_jelly:${area.name}:$monday"

    fun shouldGrantRoyalJelly(weekDays: Int, alreadyGranted: Boolean): Boolean =
        weekDays >= ROYAL_JELLY_WEEK_DAYS && !alreadyGranted

    fun shouldRevokeRoyalJelly(weekDays: Int, granted: Boolean): Boolean =
        granted && weekDays < ROYAL_JELLY_WEEK_DAYS

    fun dailyGoal(activeHabitCount: Int): Int = when {
        activeHabitCount <= 0 -> 0
        activeHabitCount < FREE_HABIT_CAP -> activeHabitCount
        else -> FREE_HABIT_CAP
    }

    fun goalMet(completedToday: Int, activeHabitCount: Int): Boolean {
        val goal = dailyGoal(activeHabitCount)
        return goal > 0 && completedToday >= goal
    }

    fun forageBonus(): Int = PLUS_FORAGE_BONUS

    fun cellsForHoney(honey: Int): Int = (honey.coerceAtLeast(0) / CELL_CAPACITY)

    fun resaleHoney(price: Int): Int = price.coerceAtLeast(0) / 2

    fun energyShown(todayHoney: Int, forageClaimedToday: Boolean): Int =
        if (forageClaimedToday) 0 else todayHoney.coerceAtLeast(0).coerceAtMost(ENERGY_CAP)
}