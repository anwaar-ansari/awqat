package com.adhkar.app.core.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AdhkarDao {

    /**
     * Release builds pass includeUnverified = false, so only verified
     * entries are ever shown there. Debug builds pass true so placeholder
     * and review-state entries can exercise the pipeline.
     */
    @Query(
        "SELECT * FROM adhkar_entries " +
            "WHERE (:includeUnverified OR verified = 1) " +
            "ORDER BY window, sortOrder",
    )
    fun observeAll(includeUnverified: Boolean): Flow<List<AdhkarEntryEntity>>

    @Query(
        "SELECT * FROM adhkar_entries " +
            "WHERE window = :window AND (:includeUnverified OR verified = 1) " +
            "ORDER BY sortOrder",
    )
    fun observeWindow(window: String, includeUnverified: Boolean): Flow<List<AdhkarEntryEntity>>

    @Query("SELECT * FROM adhkar_entries WHERE id = :id LIMIT 1")
    fun observeEntry(id: String): Flow<AdhkarEntryEntity?>

    @Query("SELECT COUNT(*) FROM adhkar_entries")
    suspend fun countEntries(): Int

    @Query("DELETE FROM adhkar_entries")
    suspend fun clearEntries()

    @Upsert
    suspend fun upsertAll(entries: List<AdhkarEntryEntity>)
}
