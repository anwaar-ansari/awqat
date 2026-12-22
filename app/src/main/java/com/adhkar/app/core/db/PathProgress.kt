package com.adhkar.app.core.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** One completed day of the 30-day path. Private, on-device only. */
@Entity(tableName = "path_progress")
data class PathProgressEntity(
    @PrimaryKey val day: Int,
    val completedAt: Long,
)

@Dao
interface PathProgressDao {

    @Query("SELECT * FROM path_progress ORDER BY day")
    fun observeAll(): Flow<List<PathProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markComplete(progress: PathProgressEntity)

    @Query("DELETE FROM path_progress WHERE day = :day")
    suspend fun clearDay(day: Int)

    @Query("DELETE FROM path_progress")
    suspend fun clearAll()
}
