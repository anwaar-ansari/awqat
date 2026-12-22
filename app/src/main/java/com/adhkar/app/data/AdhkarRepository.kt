package com.adhkar.app.data

import com.adhkar.app.core.db.AdhkarDao
import com.adhkar.app.core.db.FavoriteDao
import com.adhkar.app.core.db.FavoriteEntity
import com.adhkar.app.core.db.toDomain
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Content access. Release builds are constructed with
 * includeUnverified = false, so only verified entries ever surface there.
 */
class AdhkarRepository(
    private val dao: AdhkarDao,
    private val favoriteDao: FavoriteDao,
    private val includeUnverified: Boolean,
) {
    fun observeAll(): Flow<List<AdhkarEntry>> =
        dao.observeAll(includeUnverified).map { list -> list.map { it.toDomain() } }

    fun observeWindow(window: AdhkarWindow): Flow<List<AdhkarEntry>> =
        dao.observeWindow(window.id, includeUnverified).map { list -> list.map { it.toDomain() } }

    /** Single entry by id; null when missing or not visible in this build type. */
    fun observeEntry(id: String): Flow<AdhkarEntry?> =
        dao.observeEntry(id).map { entity ->
            entity?.takeIf { includeUnverified || it.verified }?.toDomain()
        }

    fun observeFavoriteIds(): Flow<Set<String>> =
        favoriteDao.observeIds().map { it.toSet() }

    fun observeFavoriteEntries(): Flow<List<AdhkarEntry>> =
        favoriteDao.observeFavoriteEntries(includeUnverified).map { list -> list.map { it.toDomain() } }

    suspend fun addFavorite(entryId: String) {
        favoriteDao.insert(FavoriteEntity(entryId = entryId, createdAt = System.currentTimeMillis()))
    }

    suspend fun removeFavorite(entryId: String) {
        favoriteDao.delete(entryId)
    }
}
