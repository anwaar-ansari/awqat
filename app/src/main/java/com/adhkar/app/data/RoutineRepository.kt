package com.adhkar.app.data

import com.adhkar.app.core.db.RoutineDao
import com.adhkar.app.core.db.RoutineEntity
import com.adhkar.app.core.db.RoutineSummary
import com.adhkar.app.core.db.toDomain
import com.adhkar.app.core.model.AdhkarEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Custom routines: named, ordered lists of entries kept on-device. */
class RoutineRepository(
    private val dao: RoutineDao,
    private val includeUnverified: Boolean,
) {
    fun observeRoutines(): Flow<List<RoutineEntity>> = dao.observeRoutines()

    fun observeRoutineSummaries(): Flow<List<RoutineSummary>> = dao.observeRoutinesWithCount()

    fun observeRoutine(routineId: Long): Flow<RoutineEntity?> = dao.observeRoutine(routineId)

    fun observeItemIds(routineId: Long): Flow<Set<String>> =
        dao.observeItemIds(routineId).map { it.toSet() }

    fun observeEntries(routineId: Long): Flow<List<AdhkarEntry>> =
        dao.observeRoutineEntries(routineId, includeUnverified).map { list -> list.map { it.toDomain() } }

    suspend fun createRoutine(name: String): Long =
        dao.insertRoutine(RoutineEntity(name = name.trim(), createdAt = System.currentTimeMillis()))

    suspend fun deleteRoutine(routineId: Long) = dao.deleteRoutine(routineId)

    suspend fun addEntry(routineId: Long, entryId: String) = dao.addEntry(routineId, entryId)

    suspend fun removeEntry(routineId: Long, entryId: String) = dao.deleteItem(routineId, entryId)

    suspend fun moveUp(routineId: Long, entryId: String) = dao.moveItem(routineId, entryId, -1)

    suspend fun moveDown(routineId: Long, entryId: String) = dao.moveItem(routineId, entryId, +1)
}
