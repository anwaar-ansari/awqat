package com.adhkar.app.core.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [AdhkarEntryEntity::class, SeedMetaEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class AdhkarDatabase : RoomDatabase() {
    abstract fun adhkarDao(): AdhkarDao
    abstract fun seedMetaDao(): SeedMetaDao

    companion object {
        const val NAME = "adhkar.db"

        /** v2 adds the `essential` flag (Essential reading mode). */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE adhkar_entries ADD COLUMN essential INTEGER NOT NULL DEFAULT 0",
                )
            }
        }
    }
}
