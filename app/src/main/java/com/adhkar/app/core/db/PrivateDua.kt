package com.adhkar.app.core.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * A private dua the reader wrote themselves — names of people and their
 * needs. Stored only on this device; never leaves it.
 */
@Entity(tableName = "private_duas")
data class PrivateDuaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val text: String,
    val createdAt: Long,
)

@Dao
interface PrivateDuaDao {

    @Query("SELECT * FROM private_duas ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PrivateDuaEntity>>

    @Insert
    suspend fun insert(dua: PrivateDuaEntity): Long

    @Query("DELETE FROM private_duas WHERE id = :id")
    suspend fun delete(id: Long)
}
