package com.patronhubdevs.calendar.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migration policy
 * ----------------
 *  - The database never uses fallbackToDestructiveMigration(): user data must survive upgrades.
 *  - Every schema change bumps [AppDatabase] `version` and adds one explicit [Migration] below.
 *  - Room exports each version's schema to app/schemas/. Commit those JSON files; they are the
 *    inputs for MigrationTestHelper tests (androidTest) that assert data survives each step.
 */
object Migrations {
    /**
     * v1 -> v2: holiday dataset traceability. Existing `holiday_sources` could not hold the document
     * title, signing date or SHA-256, and `sync_state` could not hold the installed dataset hash/channel.
     * Only nullable columns are added, so every existing row (events, tasks, notes...) is untouched.
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE holiday_sources ADD COLUMN title TEXT")
            db.execSQL("ALTER TABLE holiday_sources ADD COLUMN signedDate TEXT")
            db.execSQL("ALTER TABLE holiday_sources ADD COLUMN sha256 TEXT")
            db.execSQL("ALTER TABLE holiday_sources ADD COLUMN retrievalMethod TEXT")
            db.execSQL("ALTER TABLE sync_state ADD COLUMN datasetSha256 TEXT")
            db.execSQL("ALTER TABLE sync_state ADD COLUMN datasetChannel TEXT")
        }
    }

    /** v2 -> v3: separate 'installed at' from 'last network check' in sync_state. Nullable column only. */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE sync_state ADD COLUMN datasetInstalledAt INTEGER")
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
}
