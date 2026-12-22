package com.adhkar.app.data

import com.adhkar.app.core.db.AdhkarDao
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
    private val includeUnverified: Boolean,
) {
    fun observeAll(): Flow<List<AdhkarEntry>> =
        dao.observeAll(includeUnverified).map { list -> list.map { it.toDomain() } }

    fun observeWindow(window: AdhkarWindow): Flow<List<AdhkarEntry>> =
        dao.observeWindow(window.id, includeUnverified).map { list -> list.map { it.toDomain() } }
}
