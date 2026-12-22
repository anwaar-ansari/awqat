package com.adhkar.app.core.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** A favourited entry. Kept on-device only. */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val entryId: String,
    val createdAt: Long,
)

@Dao
interface FavoriteDao {

    @Query("SELECT entryId FROM favorites ORDER BY createdAt DESC")
    fun observeIds(): Flow<List<String>>

    @Query(
        "SELECT a.* FROM adhkar_entries a INNER JOIN favorites f ON a.id = f.entryId " +
            "WHERE (:includeUnverified OR a.verified = 1) " +
            "ORDER BY f.createdAt DESC",
    )
    fun observeFavoriteEntries(includeUnverified: Boolean): Flow<List<AdhkarEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE entryId = :entryId")
    suspend fun delete(entryId: String)
}
