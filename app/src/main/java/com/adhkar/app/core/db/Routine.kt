package com.adhkar.app.core.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * A custom routine: a named, ordered list of entries for regular readers.
 * On-device only.
 */
@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long,
)

@Entity(tableName = "routine_items", primaryKeys = ["routineId", "entryId"])
data class RoutineItemEntity(
    val routineId: Long,
    val entryId: String,
    val position: Int,
)

data class RoutineSummary(
    val id: Long,
    val name: String,
    val entryCount: Int,
)

@Dao
interface RoutineDao {

    @Query(
        "SELECT r.id AS id, r.name AS name, " +
            "(SELECT COUNT(*) FROM routine_items i WHERE i.routineId = r.id) AS entryCount " +
            "FROM routines r ORDER BY r.createdAt DESC",
    )
    fun observeRoutinesWithCount(): Flow<List<RoutineSummary>>

    @Query("SELECT * FROM routines ORDER BY createdAt DESC")
    fun observeRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines WHERE id = :routineId")
    fun observeRoutine(routineId: Long): Flow<RoutineEntity?>

    @Insert
    suspend fun insertRoutine(routine: RoutineEntity): Long

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutineRow(routineId: Long)

    @Query("DELETE FROM routine_items WHERE routineId = :routineId")
    suspend fun deleteAllItems(routineId: Long)

    @Query("SELECT * FROM routine_items WHERE routineId = :routineId ORDER BY position")
    fun observeItems(routineId: Long): Flow<List<RoutineItemEntity>>

    @Query("SELECT * FROM routine_items WHERE routineId = :routineId ORDER BY position")
    suspend fun itemsOnce(routineId: Long): List<RoutineItemEntity>

    @Query("SELECT entryId FROM routine_items WHERE routineId = :routineId")
    fun observeItemIds(routineId: Long): Flow<List<String>>

    @Query("SELECT IFNULL(MAX(position), -1) FROM routine_items WHERE routineId = :routineId")
    suspend fun maxPosition(routineId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItem(item: RoutineItemEntity)

    @Query("DELETE FROM routine_items WHERE routineId = :routineId AND entryId = :entryId")
    suspend fun deleteItem(routineId: Long, entryId: String)

    @Query("UPDATE routine_items SET position = :position WHERE routineId = :routineId AND entryId = :entryId")
    suspend fun setPosition(routineId: Long, entryId: String, position: Int)

    /** Entries of a routine in order, filtered to what this build may show. */
    @Query(
        "SELECT a.* FROM adhkar_entries a INNER JOIN routine_items i ON a.id = i.entryId " +
            "WHERE i.routineId = :routineId AND (:includeUnverified OR a.verified = 1) " +
            "ORDER BY i.position",
    )
    fun observeRoutineEntries(routineId: Long, includeUnverified: Boolean): Flow<List<AdhkarEntryEntity>>

    @Transaction
    suspend fun addEntry(routineId: Long, entryId: String) {
        insertItem(RoutineItemEntity(routineId, entryId, maxPosition(routineId) + 1))
    }

    /** Swaps the item with its neighbour: delta = -1 moves up, +1 moves down. */
    @Transaction
    suspend fun moveItem(routineId: Long, entryId: String, delta: Int) {
        val items = itemsOnce(routineId)
        val index = items.indexOfFirst { it.entryId == entryId }
        val targetIndex = index + delta
        if (index < 0 || targetIndex !in items.indices) return
        val current = items[index]
        val other = items[targetIndex]
        setPosition(routineId, current.entryId, other.position)
        setPosition(routineId, other.entryId, current.position)
    }

    @Transaction
    suspend fun deleteRoutine(routineId: Long) {
        deleteAllItems(routineId)
        deleteRoutineRow(routineId)
    }
}
