package com.awqat.app.data

import com.awqat.app.core.db.AwqatDao
import com.awqat.app.core.db.FavoriteDao
import com.awqat.app.core.db.FavoriteEntity
import com.awqat.app.core.db.toDomain
import com.awqat.app.core.model.AwqatEntry
import com.awqat.app.core.model.AwqatWindow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Content access. Release builds are constructed with
 * includeUnverified = false, so only verified entries ever surface there.
 */
class AwqatRepository(
    private val dao: AwqatDao,
    private val favoriteDao: FavoriteDao,
    private val includeUnverified: Boolean,
) {
    fun observeAll(): Flow<List<AwqatEntry>> =
        dao.observeAll(includeUnverified).map { list -> list.map { it.toDomain() } }

    fun observeWindow(window: AwqatWindow): Flow<List<AwqatEntry>> =
        dao.observeWindow(window.id, includeUnverified).map { list -> list.map { it.toDomain() } }

    /** Single entry by id; null when missing or not visible in this build type. */
    fun observeEntry(id: String): Flow<AwqatEntry?> =
        dao.observeEntry(id).map { entity ->
            entity?.takeIf { includeUnverified || it.verified }?.toDomain()
        }

    fun observeFavoriteIds(): Flow<Set<String>> =
        favoriteDao.observeIds().map { it.toSet() }

    fun observeFavoriteEntries(): Flow<List<AwqatEntry>> =
        favoriteDao.observeFavoriteEntries(includeUnverified).map { list -> list.map { it.toDomain() } }

    suspend fun addFavorite(entryId: String) {
        favoriteDao.insert(FavoriteEntity(entryId = entryId, createdAt = System.currentTimeMillis()))
    }

    suspend fun removeFavorite(entryId: String) {
        favoriteDao.delete(entryId)
    }
}
