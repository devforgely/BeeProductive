package com.devforgely.beeproductive.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.devforgely.beeproductive.data.local.dao.HiveDao
import com.devforgely.beeproductive.data.local.entity.BeeProfileEntity
import com.devforgely.beeproductive.data.local.entity.CycleEntity
import com.devforgely.beeproductive.data.local.entity.FocusGrantEntity
import com.devforgely.beeproductive.data.local.entity.ForageEntity
import com.devforgely.beeproductive.data.local.entity.HabitEntity
import com.devforgely.beeproductive.data.local.entity.HabitLogEntity
import com.devforgely.beeproductive.data.local.entity.HoneyLedgerEntryEntity
import com.devforgely.beeproductive.data.local.entity.OwnedCosmeticEntity
import com.devforgely.beeproductive.data.local.entity.StreakRepairEntity

@Database(
    entities = [
        BeeProfileEntity::class,
        CycleEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        HoneyLedgerEntryEntity::class,
        ForageEntity::class,
        OwnedCosmeticEntity::class,
        StreakRepairEntity::class,
        FocusGrantEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun hiveDao(): HiveDao
}
