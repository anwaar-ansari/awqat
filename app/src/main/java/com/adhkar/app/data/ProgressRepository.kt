package com.adhkar.app.data

import com.adhkar.app.core.db.CompletionDao
import com.adhkar.app.core.db.CompletionEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Private progress log for the quiet calendar and end-of-day recap. */
class ProgressRepository(private val dao: CompletionDao) {

    fun observeAll(): Flow<List<CompletionEntity>> = dao.observeAll()

    suspend fun logCompletion(day: LocalDate, entryId: String) {
        dao.insert(
            CompletionEntity(
                day = day.toString(),
                entryId = entryId,
                completedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun clear(day: LocalDate, entryId: String) {
        dao.delete(day.toString(), entryId)
    }
}
