package com.devforgely.beeproductive.data.repository

import com.devforgely.beeproductive.data.local.dao.HiveDao
import com.devforgely.beeproductive.data.local.entity.BeeProfileEntity
import com.devforgely.beeproductive.data.local.entity.CycleEntity
import com.devforgely.beeproductive.data.local.entity.FocusGrantEntity
import com.devforgely.beeproductive.data.local.entity.ForageEntity
import com.devforgely.beeproductive.data.local.entity.HabitEntity
import com.devforgely.beeproductive.data.local.entity.HabitLogEntity
import com.devforgely.beeproductive.data.local.entity.HoneyLedgerEntryEntity
import com.devforgely.beeproductive.data.local.entity.MilestoneEntity
import com.devforgely.beeproductive.data.local.entity.MiniGoalEntity
import com.devforgely.beeproductive.data.local.entity.OwnedCosmeticEntity
import com.devforgely.beeproductive.data.local.entity.StreakRepairEntity
import com.devforgely.beeproductive.domain.model.BeePersonality
import com.devforgely.beeproductive.domain.model.BeeProfile
import com.devforgely.beeproductive.domain.model.Cosmetic
import com.devforgely.beeproductive.domain.model.CosmeticCatalog
import com.devforgely.beeproductive.domain.model.CosmeticKind
import com.devforgely.beeproductive.domain.model.CycleCalendar
import com.devforgely.beeproductive.domain.model.CycleStage
import com.devforgely.beeproductive.domain.model.CycleStatus
import com.devforgely.beeproductive.domain.model.CycleView
import com.devforgely.beeproductive.domain.model.ForageItem
import com.devforgely.beeproductive.domain.model.GoalCompletion
import com.devforgely.beeproductive.domain.model.GoalDraft
import com.devforgely.beeproductive.domain.model.HabitItem
import com.devforgely.beeproductive.domain.model.HabitRepeat
import com.devforgely.beeproductive.domain.model.dueOn
import com.devforgely.beeproductive.domain.model.HabitTimeSlot
import com.devforgely.beeproductive.domain.model.HiveSnapshot
import com.devforgely.beeproductive.domain.model.HoneyLedgerItem
import com.devforgely.beeproductive.domain.model.HoneyRules
import com.devforgely.beeproductive.domain.model.LifeArea
import com.devforgely.beeproductive.domain.model.LifeAreaIcons
import com.devforgely.beeproductive.domain.model.LifeAreaTemplate
import com.devforgely.beeproductive.domain.model.LifeAreaTemplates
import com.devforgely.beeproductive.domain.model.LogItem
import com.devforgely.beeproductive.domain.model.OnboardingDraft
import com.devforgely.beeproductive.domain.model.PlannedHabit
import com.devforgely.beeproductive.domain.model.RepairOutcome
import com.devforgely.beeproductive.domain.model.ShopOutcome
import com.devforgely.beeproductive.domain.model.StreakRepair
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HiveRepository @Inject constructor(
    private val dao: HiveDao,
    private val preferences: UserPreferencesRepository,
    private val notifications: NotificationRepository,
) {
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun observe(): Flow<HiveSnapshot> {
        val core = combine(
            dao.observeBee(),
            dao.observeActiveCycle(),
            dao.observeHoneyLedger(),
            dao.observeOwned(),
        ) { bee, cycle, honeyLedger, owned ->
            CoreHeader(bee, cycle, honeyLedger, owned.map { it.cosmeticId }.toSet())
        }
        return combine(
            core,
            dao.observeHiveStart(),
            dao.observeAllForages(),
        ) { coreHeader, hiveStart, forages ->
            Header(
                coreHeader.bee,
                coreHeader.cycle,
                coreHeader.honeyLedger,
                coreHeader.owned,
                hiveStart,
                forages,
            )
        }.flatMapLatest { header ->
            val today = LocalDate.now()
            val cycle = header.cycle
            if (cycle == null) {
                flowOf(header.toSnapshot(today))
            } else {
                combine(
                    dao.observeHabits(cycle.id),
                    dao.observeLogs(cycle.id),
                ) { habits, logs ->
                    CycleChunk(habits, logs)
                }.combine(
                    combine(
                        dao.observeRepairs(cycle.id),
                        dao.observeMilestones(cycle.id),
                    ) { repairs, milestones ->
                        ExtraChunk(repairs, milestones)
                    },
                ) { chunk, extra ->
                    header.toSnapshot(today, chunk, extra)
                }
            }
        }
    }

    suspend fun buildHive(draft: OnboardingDraft) {
        val today = LocalDate.now()
        preferences.setIdentity(draft.userName.trim(), draft.pronoun.trim())
        dao.upsertBee(
            BeeProfileEntity(
                name = draft.name.trim().ifBlank { "Clover" },
                personality = draft.personality.name,
                outfitId = null,
                wallpaperId = null,
                flooringId = null,
                bedId = null,
                doorId = null,
                windowId = null,
                lightId = null,
            ),
        )
        val cycleId = insertActiveCycle(
            northStar = draft.northStar,
            area = draft.area,
            tone = draft.tone,
            start = today,
        )
        val planned = draft.habits.ifEmpty {
            LifeAreaTemplates.forArea(draft.area).starterHabits.map { PlannedHabit(it, draft.area) }
        }
        insertHabits(cycleId, planned)
        insertGoals(cycleId, LifeAreaTemplates.forArea(draft.area), elevate = false)
        preferences.setOnboardingComplete()
        notifications.applySchedule()
    }

    suspend fun completeHabit(habitId: Long): GoalCompletion {
        val cycle = dao.activeCycle() ?: return GoalCompletion(saved = false)
        val today = LocalDate.now().toString()
        val entity = dao.habit(habitId) ?: return GoalCompletion(saved = false)
        val target = entity.timesPerDay.coerceAtLeast(1)
        val existing = dao.logFor(habitId, today)
        val current = existing?.completions ?: 0
        if (existing?.completed == true || current >= target) return GoalCompletion(saved = false)
        val next = current + 1
        val finished = next >= target
        dao.insertLog(
            HabitLogEntity(
                id = existing?.id ?: 0,
                habitId = habitId,
                cycleId = cycle.id,
                day = today,
                completed = finished,
                skipped = false,
                completions = next,
            ),
        )
        val ledgerId = if (finished) grant(cycle.id, today, HoneyRules.HABIT_HONEY, "habit") else 0
        val repeat = runCatching { HabitRepeat.valueOf(entity.repeat) }.getOrDefault(HabitRepeat.DAILY)
        if (finished && (entity.keepUntilComplete || repeat == HabitRepeat.NONE)) {
            dao.retireHabit(habitId)
        }
        notifications.syncGoalReminder(habitId)
        if (finished) {
            val area = runCatching { LifeArea.valueOf(entity.lifeArea) }.getOrNull()
            if (area != null) grantRoyalJellyIfEarned(cycle.id, area)
        }
        val snap = observe().first()
        val habit = snap.habits.firstOrNull { it.id == habitId }
        val due = snap.activeHabits.filter { it.dueOn(snap.today) }
        val areaGoals = due.filter { it.area == (habit?.area ?: due.firstOrNull()?.area) }
        val areaDone = finished && areaGoals.isNotEmpty() && areaGoals.all { it.doneToday }
        val dayDone = finished && due.isNotEmpty() && due.all { it.doneToday }
        return GoalCompletion(
            saved = true,
            honey = if (finished) HoneyRules.HABIT_HONEY else 0,
            cells = if (finished) 1 else 0,
            celebrate = areaDone || dayDone,
            ledgerId = ledgerId,
            finished = finished,
        )
    }

    suspend fun undoCompleteHabit(habitId: Long, ledgerId: Long = 0): Boolean {
        val cycle = dao.activeCycle() ?: return false
        val today = LocalDate.now().toString()
        val log = dao.logFor(habitId, today) ?: return false
        val finished = log.completed
        if (log.completions <= 1) {
            dao.deleteLog(habitId, today)
        } else {
            dao.insertLog(log.copy(completions = log.completions - 1, completed = false))
        }
        if (finished) {
            val removed = if (ledgerId > 0) dao.deleteLedgerEntry(ledgerId) else 0
            if (removed == 0) {
                dao.latestLedgerEntry(cycle.id, today, "habit", HoneyRules.HABIT_HONEY)?.let { entry ->
                    dao.deleteLedgerEntry(entry.id)
                }
            }
            dao.restoreHabit(habitId)
            notifications.syncGoalReminder(habitId)
            val habit = dao.habit(habitId)
            val area = habit?.let { runCatching { LifeArea.valueOf(it.lifeArea) }.getOrNull() }
            if (area != null) revokeRoyalJellyIfBroken(cycle.id, area)
        }
        return true
    }

    private suspend fun grantRoyalJellyIfEarned(cycleId: Long, area: LifeArea) {
        val snap = observe().first()
        val reason = HoneyRules.royalJellyReason(area, snap.weekMonday())
        val alreadyGranted = dao.ledgerByReason(cycleId, reason) != null
        if (!HoneyRules.shouldGrantRoyalJelly(snap.areaWeekDays(area), alreadyGranted)) return
        grant(cycleId, snap.today.toString(), HoneyRules.ROYAL_JELLY_HONEY, reason)
    }

    private suspend fun revokeRoyalJellyIfBroken(cycleId: Long, area: LifeArea) {
        val snap = observe().first()
        val reason = HoneyRules.royalJellyReason(area, snap.weekMonday())
        val granted = dao.ledgerByReason(cycleId, reason)
        if (!HoneyRules.shouldRevokeRoyalJelly(snap.areaWeekDays(area), granted != null)) return
        granted?.let { dao.deleteLedgerEntry(it.id) }
    }

    suspend fun saveGoal(habitId: Long, draft: GoalDraft): Boolean {
        val cleaned = draft.title.trim()
        if (cleaned.isEmpty()) return false
        val snap = observe().first()
        val cycle = snap.cycle ?: return false
        val times = draft.timesPerDay.coerceIn(1, 10)
        val date = draft.scheduledDate.toString()
        if (habitId <= 0) {
            val id = dao.insertHabit(
                HabitEntity(
                    cycleId = cycle.id,
                    title = cleaned,
                    description = draft.description.trim(),
                    lifeArea = draft.area.name,
                    active = true,
                    sortOrder = snap.habits.size,
                    timeSlot = draft.timeSlot.name,
                    repeat = draft.repeat.name,
                    scheduledDate = date,
                    notify = draft.notify,
                    keepUntilComplete = draft.keepUntilComplete,
                    timesPerDay = times,
                    iconKey = LifeAreaIcons.resolved(draft.area, draft.iconKey),
                ),
            )
            notifications.syncGoalReminder(id)
            return true
        }
        if (dao.habit(habitId) == null) return false
        dao.updateHabit(
            id = habitId,
            title = cleaned,
            description = draft.description.trim(),
            area = draft.area.name,
            timeSlot = draft.timeSlot.name,
            repeat = draft.repeat.name,
            scheduledDate = date,
            notify = draft.notify,
            keepUntilComplete = draft.keepUntilComplete,
            timesPerDay = times,
            iconKey = LifeAreaIcons.resolved(draft.area, draft.iconKey),
        )
        notifications.syncGoalReminder(habitId)
        return true
    }

    suspend fun setGoalOfDay(habitId: Long) {
        val cycle = dao.activeCycle() ?: return
        val today = LocalDate.now().toString()
        val current = observe().first().habits.firstOrNull { it.id == habitId } ?: return
        if (current.goalOfDay) {
            dao.setGoalDay(habitId, null)
        } else {
            dao.clearGoalDays(cycle.id)
            dao.setGoalDay(habitId, today)
        }
    }

    suspend fun skipHabit(habitId: Long): Boolean {
        val cycle = dao.activeCycle() ?: return false
        val today = LocalDate.now().toString()
        val existing = dao.logFor(habitId, today)
        if (existing?.completed == true) return false
        if (existing?.skipped == true) return true
        dao.insertLog(
            HabitLogEntity(
                habitId = habitId,
                cycleId = cycle.id,
                day = today,
                completed = false,
                skipped = true,
            ),
        )
        return true
    }

    suspend fun undoSkipHabit(habitId: Long): Boolean {
        val today = LocalDate.now().toString()
        val log = dao.logFor(habitId, today)
        if (log?.skipped != true) return false
        dao.deleteLog(habitId, today)
        return true
    }

    suspend fun snoozeHabit(habitId: Long): Long? {
        val previous = dao.habit(habitId)?.snoozeUntil
        val zone = ZoneId.systemDefault()
        val now = System.currentTimeMillis()
        val endOfDay = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
        val until = minOf(now + SNOOZE_MILLIS, endOfDay).coerceAtLeast(now)
        dao.setSnoozeUntil(habitId, until)
        return previous
    }

    suspend fun undoSnoozeHabit(habitId: Long, previousUntil: Long?) {
        dao.setSnoozeUntil(habitId, previousUntil)
    }

    suspend fun deleteHabit(habitId: Long): Boolean {
        dao.retireHabit(habitId)
        notifications.syncGoalReminder(habitId)
        return true
    }

    suspend fun restoreHabit(habitId: Long) {
        dao.restoreHabit(habitId)
        notifications.syncGoalReminder(habitId)
    }

    suspend fun reorderHabits(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id ->
            dao.updateHabitSort(id, index)
        }
    }

    suspend fun grantFocusBlock(): Boolean {
        val cycle = dao.activeCycle() ?: return false
        val today = LocalDate.now().toString()
        dao.insertFocusGrant(FocusGrantEntity(cycleId = cycle.id, day = today))
        grant(cycle.id, today, HoneyRules.FOCUS_HONEY, "focus")
        return true
    }

    suspend fun repairStreak(): RepairOutcome {
        val snap = observe().first()
        val cycle = snap.cycle ?: return RepairOutcome.NoCycle
        if (cycle.stage in snap.repairedStages) return RepairOutcome.AlreadyUsed
        val goal = snap.dailyGoal
        val goalDays = snap.logs
            .filter { it.completed }
            .groupBy { it.day }
            .filterValues { it.size >= goal }
            .keys
        val plan = StreakRepair.plan(
            today = snap.today,
            goalDays = goalDays,
            repairedDays = snap.repairedDays,
            alreadyRepairedThisStage = false,
        ) ?: return RepairOutcome.NothingToMend
        dao.insertRepair(
            StreakRepairEntity(
                cycleId = cycle.id,
                stage = cycle.stage.name,
                day = plan.day.toString(),
            ),
        )
        grant(cycle.id, plan.day.toString(), plan.honey, "repair")
        return RepairOutcome.Repaired
    }

    suspend fun buy(cosmeticId: String): ShopOutcome {
        val item = CosmeticCatalog.find(cosmeticId) ?: return ShopOutcome.Missing
        val snap = observe().first()
        val cycle = snap.cycle ?: return ShopOutcome.Missing
        if (item.starter || cosmeticId in snap.ownedIds) {
            equip(cosmeticId)
            return ShopOutcome.Purchased
        }
        if (snap.balance < item.honeyCost) return ShopOutcome.TooExpensive
        val today = snap.today.toString()
        dao.insertHoneyLedgerEntry(
            HoneyLedgerEntryEntity(
                cycleId = cycle.id,
                day = today,
                amount = -item.honeyCost,
                reason = "spend",
            ),
        )
        dao.insertOwned(OwnedCosmeticEntity(item.id, today))
        equip(item.id)
        return ShopOutcome.Purchased
    }

    suspend fun sell(cosmeticId: String): ShopOutcome {
        val item = CosmeticCatalog.find(cosmeticId) ?: return ShopOutcome.Missing
        if (item.starter) return ShopOutcome.Missing
        val cycle = dao.activeCycle() ?: return ShopOutcome.Missing
        if (dao.deleteOwned(item.id) == 0) return ShopOutcome.Missing
        dao.bee()?.let { dao.upsertBee(it.without(item)) }
        val refund = HoneyRules.resaleHoney(item.honeyCost)
        if (refund > 0) grant(cycle.id, LocalDate.now().toString(), refund, "sell")
        return ShopOutcome.Sold(refund)
    }

    suspend fun equip(cosmeticId: String) {
        val bee = dao.bee() ?: return
        val item = CosmeticCatalog.find(cosmeticId) ?: return
        val updated = when (item.kind) {
            CosmeticKind.OUTFIT -> bee.copy(outfitId = item.id)
            CosmeticKind.FURNITURE -> bee.withFurniture(item.id)
            CosmeticKind.WALLPAPER -> bee.copy(wallpaperId = item.id)
            CosmeticKind.FLOORING -> bee.copy(flooringId = item.id)
            CosmeticKind.TRAVEL -> bee
        }
        dao.upsertBee(updated)
    }

    private fun BeeProfileEntity.withFurniture(id: String): BeeProfileEntity = when {
        id.startsWith("furniture/bed/") -> copy(bedId = id)
        id.startsWith("furniture/door/") -> copy(doorId = id)
        id.startsWith("furniture/window/") -> copy(windowId = id)
        id.startsWith("furniture/light/") -> copy(lightId = id)
        else -> this
    }

    private fun BeeProfileEntity.without(item: Cosmetic): BeeProfileEntity = when (item.kind) {
        CosmeticKind.OUTFIT -> if (outfitId == item.id) copy(outfitId = null) else this
        CosmeticKind.WALLPAPER -> if (wallpaperId == item.id) copy(wallpaperId = null) else this
        CosmeticKind.FLOORING -> if (flooringId == item.id) copy(flooringId = null) else this
        CosmeticKind.FURNITURE -> withoutFurniture(item.id)
        CosmeticKind.TRAVEL -> this
    }

    private fun BeeProfileEntity.withoutFurniture(id: String): BeeProfileEntity = when {
        id.startsWith("furniture/bed/") && bedId == id -> copy(bedId = null)
        id.startsWith("furniture/door/") && doorId == id -> copy(doorId = null)
        id.startsWith("furniture/window/") && windowId == id -> copy(windowId = null)
        id.startsWith("furniture/light/") && lightId == id -> copy(lightId = null)
        else -> this
    }

    private suspend fun insertActiveCycle(
        northStar: String,
        area: LifeArea,
        tone: String,
        start: LocalDate,
    ): Long {
        return dao.insertCycle(
            CycleEntity(
                northStar = northStar.trim().ifBlank { LifeAreaTemplates.forArea(area).northStar },
                lifeArea = area.name,
                startDate = start.toString(),
                status = CycleStatus.ACTIVE.name,
                themeNote = tone,
                harvested = false,
            ),
        )
    }

    private suspend fun insertHabits(cycleId: Long, habits: List<PlannedHabit>): List<Long> {
        val used = mutableMapOf<LifeArea, Int>()
        return habits.mapIndexedNotNull { index, habit ->
            val cleaned = habit.title.trim()
            if (cleaned.isEmpty()) {
                null
            } else {
                val keys = LifeAreaIcons.keys(habit.area)
                val slot = used.getOrDefault(habit.area, 0)
                used[habit.area] = slot + 1
                dao.insertHabit(
                    HabitEntity(
                        cycleId = cycleId,
                        title = cleaned,
                        description = habit.description.ifBlank {
                            LifeAreaTemplates.forArea(habit.area).northStar
                        },
                        lifeArea = habit.area.name,
                        active = true,
                        sortOrder = index,
                        timeSlot = HabitTimeSlot.ANYTIME.name,
                        iconKey = keys[slot % keys.size],
                    ),
                )
            }
        }
    }

    private suspend fun insertGoals(cycleId: Long, template: LifeAreaTemplate, elevate: Boolean) {
        template.roadmap.forEach { (stage, titles) ->
            titles.forEach { title ->
                val label = if (elevate) "$title — higher flight" else title
                dao.insertGoal(
                    MiniGoalEntity(
                        cycleId = cycleId,
                        title = label,
                        stage = stage.name,
                        bloomed = false,
                        weekly = false,
                    ),
                )
            }
        }
    }

    private suspend fun grant(cycleId: Long, day: String, amount: Int, reason: String): Long {
        return dao.insertHoneyLedgerEntry(
            HoneyLedgerEntryEntity(
                cycleId = cycleId,
                day = day,
                amount = amount,
                reason = reason,
            ),
        )
    }

    suspend fun claimForage(): Boolean {
        val snapshot = observe().first()
        val cycle = snapshot.cycle ?: return false
        if (snapshot.forageClaimedToday) return false
        if (snapshot.energyShown < HoneyRules.ENERGY_CAP) return false
        dao.insertForage(
            ForageEntity(
                cycleId = cycle.id,
                day = snapshot.today.toString(),
                rewardKind = "energy",
                title = "Forage",
                body = "",
            ),
        )
        return true
    }
}

private data class CoreHeader(
    val bee: BeeProfileEntity?,
    val cycle: CycleEntity?,
    val honeyLedger: List<HoneyLedgerEntryEntity>,
    val owned: Set<String>,
)

private data class Header(
    val bee: BeeProfileEntity?,
    val cycle: CycleEntity?,
    val honeyLedger: List<HoneyLedgerEntryEntity>,
    val owned: Set<String>,
    val hiveStart: String?,
    val forages: List<ForageEntity>,
)

private data class CycleChunk(
    val habits: List<HabitEntity>,
    val logs: List<HabitLogEntity>,
)

private data class ExtraChunk(
    val repairs: List<StreakRepairEntity>,
    val milestones: List<MilestoneEntity>,
)

private const val SNOOZE_MILLIS = 60L * 60L * 1000L

private fun Header.toSnapshot(
    today: LocalDate,
    chunk: CycleChunk? = null,
    extra: ExtraChunk? = null,
): HiveSnapshot {
    val cycleView = cycle?.let { entity ->
        val start = LocalDate.parse(entity.startDate)
        val day = CycleCalendar.dayIndex(start, today)
        CycleView(
            id = entity.id,
            lifeArea = LifeArea.valueOf(entity.lifeArea),
            dayIndex = day,
            stage = CycleCalendar.stage(day),
        )
    }
    val logEntities = chunk?.logs.orEmpty()
    val todayKey = today.toString()
    val logs = logEntities.map {
        LogItem(it.habitId, LocalDate.parse(it.day), it.completed, it.id)
    }
    val todayLogs = logEntities.filter { it.day == todayKey }.associateBy { it.habitId }
    val skippedToday = todayLogs.values
        .filter { it.skipped && !it.completed }
        .map { it.habitId }
        .toSet()
    return HiveSnapshot(
        bee = bee?.let {
            BeeProfile(
                name = it.name,
                personality = BeePersonality.valueOf(it.personality),
                outfitId = it.outfitId,
                wallpaperId = it.wallpaperId,
                flooringId = it.flooringId,
                bedId = it.bedId,
                doorId = it.doorId,
                windowId = it.windowId,
                lightId = it.lightId,
            )
        },
        cycle = cycleView,
        habits = chunk?.habits.orEmpty().map {
            val fallback = cycleView?.lifeArea ?: LifeArea.MIND_FOCUS
            val area = runCatching { LifeArea.valueOf(it.lifeArea) }.getOrDefault(fallback)
            val times = it.timesPerDay.coerceAtLeast(1)
            val todayLog = todayLogs[it.id]
            val completions = when {
                todayLog == null -> 0
                todayLog.completed && todayLog.completions < times -> times
                else -> todayLog.completions
            }
            HabitItem(
                id = it.id,
                title = it.title,
                description = it.description,
                area = area,
                active = it.active,
                doneToday = todayLog?.completed == true || completions >= times,
                timeSlot = runCatching { HabitTimeSlot.valueOf(it.timeSlot) }
                    .getOrDefault(HabitTimeSlot.ANYTIME),
                goalOfDay = it.goalDay == todayKey,
                skippedToday = it.id in skippedToday,
                snoozeUntil = it.snoozeUntil,
                repeat = runCatching { HabitRepeat.valueOf(it.repeat) }.getOrDefault(HabitRepeat.DAILY),
                scheduledDate = it.scheduledDate?.let { day -> runCatching { LocalDate.parse(day) }.getOrNull() },
                notify = it.notify,
                keepUntilComplete = it.keepUntilComplete,
                timesPerDay = times,
                completionsToday = completions,
                iconKey = it.iconKey,
            )
        },
        forages = forages
            .filter { cycle == null || it.cycleId == cycle.id }
            .map { ForageItem(day = LocalDate.parse(it.day)) },
        honeyLedger = honeyLedger.map {
            HoneyLedgerItem(it.cycleId, LocalDate.parse(it.day), it.amount)
        },
        logs = logs,
        ownedIds = owned,
        repairedDays = extra?.repairs.orEmpty().map { LocalDate.parse(it.day) }.toSet(),
        repairedStages = extra?.repairs.orEmpty().map { CycleStage.valueOf(it.stage) }.toSet(),
        milestones = extra?.milestones.orEmpty().map { it.dayMark }.toSet(),
        today = today,
        hiveStartedOn = hiveStart?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
    )
}