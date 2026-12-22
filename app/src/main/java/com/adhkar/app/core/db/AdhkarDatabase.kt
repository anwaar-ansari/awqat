package com.adhkar.app.core.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [AdhkarEntryEntity::class, SeedMetaEntity::class, FavoriteEntity::class],
    version = 4,
    exportSchema = true,
)
abstract class AdhkarDatabase : RoomDatabase() {
    abstract fun adhkarDao(): AdhkarDao
    abstract fun seedMetaDao(): SeedMetaDao
    abstract fun favoriteDao(): FavoriteDao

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

        /** v3 adds the optional `variant` label (contextual variants). */
        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE adhkar_entries ADD COLUMN variant TEXT NOT NULL DEFAULT ''",
                )
            }
        }

        /** v4 adds the favourites table. */
        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favorites` (" +
                        "`entryId` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`entryId`))",
                )
            }
        }
    }
}
