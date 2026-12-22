package com.adhkar.app.data

import com.adhkar.app.core.db.PathProgressDao
import com.adhkar.app.core.db.PathProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Progress on the 30-day path: just which days were marked learned. */
class PathProgressRepository(private val dao: PathProgressDao) {

    fun observeCompletedDays(): Flow<Set<Int>> =
        dao.observeAll().map { list -> list.map { it.day }.toSet() }

    suspend fun markComplete(day: Int) {
        dao.markComplete(PathProgressEntity(day = day, completedAt = System.currentTimeMillis()))
    }

    suspend fun clearDay(day: Int) = dao.clearDay(day)
}
