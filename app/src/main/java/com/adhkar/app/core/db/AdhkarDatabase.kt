package com.adhkar.app.core.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AdhkarEntryEntity::class,
        SeedMetaEntity::class,
        FavoriteEntity::class,
        RoutineEntity::class,
        RoutineItemEntity::class,
        PathProgressEntity::class,
        PrivateDuaEntity::class,
        CompletionEntity::class,
    ],
    version = 6,
    exportSchema = true,
)
abstract class AdhkarDatabase : RoomDatabase() {
    abstract fun adhkarDao(): AdhkarDao
    abstract fun seedMetaDao(): SeedMetaDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun routineDao(): RoutineDao
    abstract fun pathProgressDao(): PathProgressDao
    abstract fun privateDuaDao(): PrivateDuaDao
    abstract fun completionDao(): CompletionDao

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

        /** v5 adds word meanings, custom routines and 30-day path progress. */
        val MIGRATION_4_5: Migration = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE adhkar_entries ADD COLUMN wordMeanings TEXT NOT NULL DEFAULT ''",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `routines` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `routine_items` (" +
                        "`routineId` INTEGER NOT NULL, `entryId` TEXT NOT NULL, " +
                        "`position` INTEGER NOT NULL, PRIMARY KEY(`routineId`, `entryId`))",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `path_progress` (" +
                        "`day` INTEGER NOT NULL, `completedAt` INTEGER NOT NULL, PRIMARY KEY(`day`))",
                )
            }
        }

        /** v6 adds private duas and the private completion log. */
        val MIGRATION_5_6: Migration = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `private_duas` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, " +
                        "`text` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `completions` (" +
                        "`day` TEXT NOT NULL, `entryId` TEXT NOT NULL, `completedAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`day`, `entryId`))",
                )
            }
        }
    }
}
