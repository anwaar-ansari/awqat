package com.adhkar.app.core.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AdhkarEntryEntity::class, SeedMetaEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AdhkarDatabase : RoomDatabase() {
    abstract fun adhkarDao(): AdhkarDao
    abstract fun seedMetaDao(): SeedMetaDao

    companion object {
        const val NAME = "adhkar.db"
    }
}
