package com.adhkar.app.data

import com.adhkar.app.core.db.PrivateDuaDao
import com.adhkar.app.core.db.PrivateDuaEntity
import kotlinx.coroutines.flow.Flow

/** The reader's own private duas: people and needs they remember in dua. */
class PrivateDuaRepository(private val dao: PrivateDuaDao) {

    fun observeAll(): Flow<List<PrivateDuaEntity>> = dao.observeAll()

    suspend fun add(title: String, text: String) {
        dao.insert(
            PrivateDuaEntity(
                title = title.trim(),
                text = text.trim(),
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun delete(id: Long) = dao.delete(id)
}
