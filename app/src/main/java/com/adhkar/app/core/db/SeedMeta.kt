package com.adhkar.app.core.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert

/** Simple key/value table recording which seed version the DB holds. */
@Entity(tableName = "seed_meta")
data class SeedMetaEntity(
    @PrimaryKey val key: String,
    val value: String,
)

@Dao
interface SeedMetaDao {
    @Query("SELECT value FROM seed_meta WHERE `key` = :key")
    suspend fun get(key: String): String?

    @Upsert
    suspend fun put(meta: SeedMetaEntity)
}
