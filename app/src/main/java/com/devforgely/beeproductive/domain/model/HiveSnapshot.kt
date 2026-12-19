package com.devforgely.beeproductive.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

data class BeeProfile(
    val name: String,
    val personality: BeePersonality,
    val outfitId: String?,
    val wallpaperId: String? = null,
    val flooringId: String? = null,
    val bedId: String? = null,
    val doorId: String? = null,
    val windowId: String? = null,
    val lightId: String? = null,
) {
    /** Equipped pieces, with an empty slot counted as its starter. */
    fun shownCosmeticIds(): Set<String> = setOfNotNull(
        outfitId,
        wallpaperId ?: CosmeticCatalog.CreamWallpaper,
        flooringId ?: CosmeticCatalog.HoneyFlooring,
        bedId ?: CosmeticCatalog.FlowerBed,
        doorId ?: CosmeticCatalog.HiveDoor,
        windowId ?: CosmeticCatalog.HiveWindow,
        lightId ?: CosmeticCatalog.CeilingLight,
    )
}

data class CycleView(
    val id: Long,
    val lifeArea: LifeArea,
    val dayIndex: Int,
    val stage: CycleStage,
)

data class HabitItem(
    val id: Long,
    val title: String,
    val description: String,
    val area: LifeArea,
    val active: Boolean,
    val doneToday: Boolean,
    val timeSlot: HabitTimeSlot = HabitTimeSlot.ANYTIME,
    val goalOfDay: Boolean = false,
    val skippedToday: Boolean = false,
    val snoozeUntil: Long? = null,
    val repeat: HabitRepeat = HabitRepeat.DAILY,
    val scheduledDate: LocalDate? = null,
    val notify: Boolean = false,
    val keepUntilComplete: Boolean = false,
    val timesPerDay: Int = 1,
    val completionsToday: Int = 0,
    val iconKey: String? = null,
)

fun dueOn(
    repeat: HabitRepeat,
    scheduledDate: LocalDate?,
    keepUntilComplete: Boolean,
    today: LocalDate,
): Boolean {
    if (keepUntilComplete) return true
    val date = scheduledDate ?: today
    if (today.isBefore(date)) return false
    return when (repeat) {
        HabitRepeat.NONE -> date == today
        HabitRepeat.DAILY -> true
        HabitRepeat.WEEKLY -> date.dayOfWeek == today.dayOfWeek
        HabitRepeat.MONTHLY -> monthlyDue(date, today)
    }
}

private fun monthlyDue(start: LocalDate, today: LocalDate): Boolean {
    val lastDay = today.lengthOfMonth()
    return if (start.dayOfMonth <= lastDay) {
        today.dayOfMonth == start.dayOfMonth
    } else {
        today.dayOfMonth == lastDay
    }
}

fun HabitItem.dueOn(today: LocalDate): Boolean = dueOn(repeat, scheduledDate, keepUntilComplete, today)

data class GoalDraft(
    val title: String,
    val description: String,
    val area: LifeArea,
    val timeSlot: HabitTimeSlot,
    val scheduledDate: LocalDate,
    val repeat: HabitRepeat,
    val notify: Boolean,
    val keepUntilComplete: Boolean,
    val timesPerDay: Int,
    val iconKey: String? = null,
)

data class ForageItem(
    val day: LocalDate,
)

data class HoneyLedgerItem(
    val cycleId: Long,
    val day: LocalDate,
    val amount: Int,
)

data class LogItem(
    val habitId: Long,
    val day: LocalDate,
    val completed: Boolean,
    val id: Long = 0,
)

data class HiveCell(
    val habitId: Long,
    val day: LocalDate,
    val area: LifeArea,
)

val WEEKLY_MILESTONE_DAYS = listOf(1, 3, 5, 7)

data class HiveSnapshot(
    val bee: BeeProfile? = null,
    val cycle: CycleView? = null,
    val habits: List<HabitItem> = emptyList(),
    val forages: List<ForageItem> = emptyList(),
    val honeyLedger: List<HoneyLedgerItem> = emptyList(),
    val logs: List<LogItem> = emptyList(),
    val ownedIds: Set<String> = emptySet(),
    val repairedDays: Set<LocalDate> = emptySet(),
    val repairedStages: Set<CycleStage> = emptySet(),
    val today: LocalDate = LocalDate.now(),
    val hiveStartedOn: LocalDate? = null,
) {
    val activeHabits: List<HabitItem> get() = habits.filter { it.active }
    val dailyGoal: Int get() = HoneyRules.dailyGoal(activeHabits.size)
    val balance: Int get() = honeyLedger.sumOf { it.amount }.coerceAtLeast(0)
    val earnedThisCycle: Int
        get() {
            val id = cycle?.id ?: return 0
            return honeyLedger.filter { it.cycleId == id && it.amount > 0 }.sumOf { it.amount }
        }
    val todayHoney: Int
        get() {
            val id = cycle?.id ?: return 0
            return honeyLedger.filter { it.cycleId == id && it.day == today }.sumOf { it.amount }.coerceAtLeast(0)
        }
    val cells: List<CellVisual>
        get() = cycle?.let { CombModel.cells(earnedThisCycle, it.stage) }.orEmpty()

    val goalMetDays: Set<LocalDate>
        get() = goalDays()

    val streakDays: Set<LocalDate>
        get() = goalDays() + repairedDays

    val streak: Int
        get() = StreakCalculator.current(today, goalDays(), repairedDays)

    val longestStreak: Int
        get() = StreakCalculator.longest(streakDays)

    val forageClaimedToday: Boolean get() = forages.any { it.day == today }

    val energyShown: Int get() = HoneyRules.energyShown(todayHoney, forageClaimedToday)

    val daysInHive: Int
        get() {
            val start = hiveStartedOn ?: return 0
            return ChronoUnit.DAYS.between(start, today).toInt().coerceAtLeast(0)
        }

    val questAreas: List<LifeArea>
        get() = LifeArea.entries.filter { area -> activeHabits.any { it.area == area } }

    fun habitsIn(area: LifeArea): List<HabitItem> = activeHabits.filter { it.area == area }

    fun completionsOn(area: LifeArea, day: LocalDate): Int {
        val ids = habits.filter { it.area == area }.map { it.id }.toSet()
        return logs.count { it.completed && it.day == day && it.habitId in ids }
    }

    fun areaRun(area: LifeArea): Int {
        val ids = habits.filter { it.area == area }.map { it.id }.toSet()
        val met = logs.filter { it.completed && it.habitId in ids }.map { it.day }.toSet()
        return StreakCalculator.current(today, met, emptySet())
    }

    fun weekMonday(): LocalDate = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun areaWeekGoalDays(): List<LocalDate> {
        val monday = weekMonday()
        return (0..6).map { monday.plusDays(it.toLong()) }
    }

    fun areaWeekDays(area: LifeArea): Int =
        areaWeekGoalDays().count { day -> !day.isAfter(today) && completionsOn(area, day) > 0 }

    val milestones: Int
        get() = questAreas.sumOf { area ->
            WEEKLY_MILESTONE_DAYS.count { day -> areaWeekDays(area) >= day }
        }

    fun areaWeekCompletions(area: LifeArea): Int =
        areaWeekGoalDays().filter { !it.isAfter(today) }.sumOf { completionsOn(area, it) }

    fun hiveCells(): List<HiveCell> {
        val areas = habits.associate { it.id to it.area }
        return logs
            .filter { it.completed && !it.day.isAfter(today) }
            .mapNotNull { log -> areas[log.habitId]?.let { HiveCell(log.habitId, log.day, it) } }
    }

    fun hiveCellsSince(start: LocalDate?): List<HiveCell> =
        hiveCells().filter { start == null || !it.day.isBefore(start) }

    fun areaCellCounts(start: LocalDate? = null): Map<LifeArea, Int> =
        hiveCellsSince(start).groupingBy { it.area }.eachCount()

    fun goalsDoneOn(day: LocalDate): Int = logs.count { it.completed && it.day == day }

    fun celebrationMajorityArea(): LifeArea? {
        val areas = habits.associate { it.id to it.area }
        val todayLogs = logs.filter { it.completed && it.day == today && it.habitId in areas }
        if (todayLogs.isEmpty()) return null
        val counts = todayLogs.groupingBy { areas.getValue(it.habitId) }.eachCount()
        val top = counts.values.maxOrNull() ?: return null
        val tied = counts.filterValues { it == top }.keys
        if (tied.size == 1) return tied.first()
        return todayLogs
            .filter { areas.getValue(it.habitId) in tied }
            .maxByOrNull { it.id }
            ?.let { areas.getValue(it.habitId) }
    }

    fun celebrationRoundCells(): Int = goalsDoneOn(today)

    val repairPlan: RepairPlan?
        get() {
            val current = cycle ?: return null
            return StreakRepair.plan(
                today = today,
                goalDays = goalDays(),
                repairedDays = repairedDays,
                alreadyRepairedThisStage = current.stage in repairedStages,
            )
        }

    private fun goalDays(): Set<LocalDate> {
        val goal = dailyGoal
        if (goal == 0) return emptySet()
        return logs
            .filter { it.completed }
            .groupBy { it.day }
            .filterValues { dayLogs -> dayLogs.size >= goal }
            .keys
    }
}

data class PlannedHabit(
    val title: String,
    val area: LifeArea,
    val description: String = "",
)

data class OnboardingDraft(
    val name: String,
    val personality: BeePersonality,
    val area: LifeArea,
    val tone: String,
    val northStar: String,
    val habits: List<PlannedHabit>,
    val userName: String,
    val pronoun: String,
)

data class GoalCompletion(
    val saved: Boolean,
    val honey: Int = 0,
    val cells: Int = 0,
    val celebrate: Boolean = false,
    val ledgerId: Long = 0,
    val finished: Boolean = false,
)

data class SupportOffer(
    val productId: String,
    val title: String,
    val blurb: String,
    val formattedPrice: String,
)

sealed interface OfferLoad {
    data object Loading : OfferLoad
    data class Ready(val tiers: List<SupportOffer>) : OfferLoad
    data class Unavailable(val message: String) : OfferLoad
}

sealed interface RepairOutcome {
    data object Repaired : RepairOutcome
    data object AlreadyUsed : RepairOutcome
    data object NothingToMend : RepairOutcome
    data object NoCycle : RepairOutcome
}

sealed interface ShopOutcome {
    data object Purchased : ShopOutcome
    data object TooExpensive : ShopOutcome
    data object Missing : ShopOutcome
    data class Sold(val honey: Int) : ShopOutcome
}
