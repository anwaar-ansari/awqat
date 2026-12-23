package com.adhkar.app.core.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Private progress log: which duas were completed on which local day.
 * Used only for the quiet calendar and end-of-day recap — no scores.
 * One row per (day, entry): completing the same dua again the same day
 * just refreshes the timestamp.
 */
@Entity(tableName = "completions", primaryKeys = ["day", "entryId"])
data class CompletionEntity(
    /** Local date in ISO form, yyyy-MM-dd. */
    val day: String,
    val entryId: String,
    val completedAt: Long,
)

@Dao
interface CompletionDao {

    @Query("SELECT * FROM completions ORDER BY completedAt DESC")
    fun observeAll(): Flow<List<CompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(completion: CompletionEntity)

    @Query("DELETE FROM completions WHERE day = :day AND entryId = :entryId")
    suspend fun delete(day: String, entryId: String)
}
