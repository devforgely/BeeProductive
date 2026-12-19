package com.devforgely.beeproductive.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.devforgely.beeproductive.data.local.entity.BeeProfileEntity
import com.devforgely.beeproductive.data.local.entity.CycleEntity
import com.devforgely.beeproductive.data.local.entity.FocusGrantEntity
import com.devforgely.beeproductive.data.local.entity.ForageEntity
import com.devforgely.beeproductive.data.local.entity.HabitEntity
import com.devforgely.beeproductive.data.local.entity.HabitLogEntity
import com.devforgely.beeproductive.data.local.entity.HoneyLedgerEntryEntity
import com.devforgely.beeproductive.data.local.entity.OwnedCosmeticEntity
import com.devforgely.beeproductive.data.local.entity.StreakRepairEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HiveDao {
    @Query("SELECT * FROM bee_profile WHERE id = 1")
    fun observeBee(): Flow<BeeProfileEntity?>

    @Query("SELECT * FROM bee_profile WHERE id = 1")
    suspend fun bee(): BeeProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBee(bee: BeeProfileEntity)

    @Query("SELECT * FROM cycles WHERE status = 'ACTIVE' ORDER BY id DESC LIMIT 1")
    fun observeActiveCycle(): Flow<CycleEntity?>

    @Query("SELECT * FROM cycles WHERE status = 'ACTIVE' ORDER BY id DESC LIMIT 1")
    suspend fun activeCycle(): CycleEntity?

    @Insert
    suspend fun insertCycle(cycle: CycleEntity): Long

    @Query("SELECT * FROM habits WHERE cycleId = :cycleId ORDER BY sortOrder, id")
    fun observeHabits(cycleId: Long): Flow<List<HabitEntity>>

    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun habit(id: Long): HabitEntity?

    @Query("SELECT * FROM habits WHERE active = 1 AND notify = 1")
    suspend fun notifyHabits(): List<HabitEntity>

    @Query(
        """
        UPDATE habits SET
            title = :title,
            description = :description,
            lifeArea = :area,
            timeSlot = :timeSlot,
            repeat = :repeat,
            scheduledDate = :scheduledDate,
            notify = :notify,
            keepUntilComplete = :keepUntilComplete,
            timesPerDay = :timesPerDay,
            iconKey = :iconKey
        WHERE id = :id
        """,
    )
    suspend fun updateHabit(
        id: Long,
        title: String,
        description: String,
        area: String,
        timeSlot: String,
        repeat: String,
        scheduledDate: String?,
        notify: Boolean,
        keepUntilComplete: Boolean,
        timesPerDay: Int,
        iconKey: String?,
    )

    @Query("UPDATE habits SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateHabitSort(id: Long, sortOrder: Int)

    @Query("UPDATE habits SET active = 0 WHERE id = :id")
    suspend fun retireHabit(id: Long)

    @Query("UPDATE habits SET active = 1 WHERE id = :id")
    suspend fun restoreHabit(id: Long)

    @Query("UPDATE habits SET goalDay = NULL WHERE cycleId = :cycleId")
    suspend fun clearGoalDays(cycleId: Long)

    @Query("UPDATE habits SET goalDay = :day WHERE id = :id")
    suspend fun setGoalDay(id: Long, day: String?)

    @Query("UPDATE habits SET snoozeUntil = :until WHERE id = :id")
    suspend fun setSnoozeUntil(id: Long, until: Long?)

    @Query("SELECT * FROM habit_logs WHERE cycleId = :cycleId")
    fun observeLogs(cycleId: Long): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND day = :day LIMIT 1")
    suspend fun logFor(habitId: Long, day: String): HabitLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND day = :day")
    suspend fun deleteLog(habitId: Long, day: String)

    @Query("SELECT * FROM honey_ledger")
    fun observeHoneyLedger(): Flow<List<HoneyLedgerEntryEntity>>

    @Insert
    suspend fun insertHoneyLedgerEntry(entry: HoneyLedgerEntryEntity): Long

    @Query("SELECT * FROM honey_ledger WHERE cycleId = :cycleId AND day = :day AND reason = :reason AND amount = :amount ORDER BY id DESC LIMIT 1")
    suspend fun latestLedgerEntry(cycleId: Long, day: String, reason: String, amount: Int): HoneyLedgerEntryEntity?

    @Query("SELECT * FROM honey_ledger WHERE cycleId = :cycleId AND reason = :reason LIMIT 1")
    suspend fun ledgerByReason(cycleId: Long, reason: String): HoneyLedgerEntryEntity?

    @Query("DELETE FROM honey_ledger WHERE id = :id")
    suspend fun deleteLedgerEntry(id: Long): Int

    @Query("SELECT * FROM forages ORDER BY id")
    fun observeAllForages(): Flow<List<ForageEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertForage(forage: ForageEntity)

    @Query("SELECT MIN(startDate) FROM cycles")
    fun observeHiveStart(): Flow<String?>

    @Query("SELECT * FROM owned_cosmetics")
    fun observeOwned(): Flow<List<OwnedCosmeticEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOwned(owned: OwnedCosmeticEntity)

    @Query("DELETE FROM owned_cosmetics WHERE cosmeticId = :cosmeticId")
    suspend fun deleteOwned(cosmeticId: String): Int

    @Query("SELECT * FROM streak_repairs WHERE cycleId = :cycleId")
    fun observeRepairs(cycleId: Long): Flow<List<StreakRepairEntity>>

    @Insert
    suspend fun insertRepair(repair: StreakRepairEntity)

    @Query("SELECT * FROM focus_grants WHERE cycleId = :cycleId AND day = :day LIMIT 1")
    suspend fun focusGrant(cycleId: Long, day: String): FocusGrantEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFocusGrant(grant: FocusGrantEntity)
}
