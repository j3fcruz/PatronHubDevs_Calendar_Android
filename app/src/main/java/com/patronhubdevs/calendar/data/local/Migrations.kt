package com.patronhubdevs.calendar.data.local

import androidx.room.migration.Migration

/**
 * Migration policy
 * ----------------
 *  - The database never uses fallbackToDestructiveMigration(): user data must survive upgrades.
 *  - Every schema change bumps [AppDatabase] `version` and adds one explicit [Migration] below.
 *  - Room exports each version's schema to app/schemas/. Commit those JSON files; they are the
 *    inputs for MigrationTestHelper tests (androidTest) that assert data survives each step.
 *
 * Version 1 is the initial schema, so there is nothing to migrate yet.
 */
object Migrations {
    val ALL: Array<Migration> = arrayOf(
        // MIGRATION_1_2,
    )
}
