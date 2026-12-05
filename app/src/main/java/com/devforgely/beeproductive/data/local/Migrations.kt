package com.devforgely.beeproductive.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `bee_profile_new` (
                `id` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `personality` TEXT NOT NULL,
                `outfitId` TEXT,
                `themeId` TEXT,
                `wallpaperId` TEXT,
                `flooringId` TEXT,
                `bedId` TEXT,
                `doorId` TEXT,
                `windowId` TEXT,
                `lightId` TEXT,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO `bee_profile_new` (
                `id`, `name`, `personality`, `outfitId`, `themeId`, `wallpaperId`, `flooringId`,
                `bedId`, `doorId`, `windowId`, `lightId`
            )
            SELECT
                `id`, `name`, `personality`, `outfitId`, `themeId`, `wallpaperId`, `flooringId`,
                CASE WHEN `decorationId` LIKE 'furniture/bed/%' THEN `decorationId` END,
                CASE WHEN `decorationId` LIKE 'furniture/door/%' THEN `decorationId` END,
                CASE WHEN `decorationId` LIKE 'furniture/window/%' THEN `decorationId` END,
                CASE WHEN `decorationId` LIKE 'furniture/light/%' THEN `decorationId` END
            FROM `bee_profile`
            """.trimIndent(),
        )
        db.execSQL("DROP TABLE `bee_profile`")
        db.execSQL("ALTER TABLE `bee_profile_new` RENAME TO `bee_profile`")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `bee_profile_new` (
                `id` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `personality` TEXT NOT NULL,
                `outfitId` TEXT,
                `wallpaperId` TEXT,
                `flooringId` TEXT,
                `bedId` TEXT,
                `doorId` TEXT,
                `windowId` TEXT,
                `lightId` TEXT,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO `bee_profile_new` (
                `id`, `name`, `personality`, `outfitId`, `wallpaperId`, `flooringId`,
                `bedId`, `doorId`, `windowId`, `lightId`
            )
            SELECT
                `id`, `name`, `personality`, `outfitId`, `wallpaperId`, `flooringId`,
                `bedId`, `doorId`, `windowId`, `lightId`
            FROM `bee_profile`
            """.trimIndent(),
        )
        db.execSQL("DROP TABLE `bee_profile`")
        db.execSQL("ALTER TABLE `bee_profile_new` RENAME TO `bee_profile`")
        db.execSQL("DELETE FROM `owned_cosmetics` WHERE `cosmeticId` LIKE 'theme_%'")
    }
}
