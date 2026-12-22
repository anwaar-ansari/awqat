package com.adhkar.app.core.db.seed

import android.content.Context
import androidx.room.withTransaction
import com.adhkar.app.core.db.AdhkarDatabase
import com.adhkar.app.core.db.SeedMetaEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads the bundled seed asset into Room on first run (or when the seed
 * version changes). Re-seeding replaces the entries table inside a
 * transaction so the DB is never half-imported.
 */
class SeedLoader(
    private val context: Context,
    private val database: AdhkarDatabase,
) {
    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            val text = context.assets.open(SEED_ASSET)
                .bufferedReader()
                .use { it.readText() }
            val seed = SeedParser.parse(text)

            val dao = database.adhkarDao()
            val storedSourceVersion = database.seedMetaDao().get(KEY_SOURCE_VERSION)
            val storedSchemaVersion = database.seedMetaDao().get(KEY_SCHEMA_VERSION)
            val current = storedSourceVersion == seed.source.version &&
                storedSchemaVersion == seed.schemaVersion.toString() &&
                dao.countEntries() > 0

            if (!current) {
                database.withTransaction {
                    dao.clearEntries()
                    dao.upsertAll(seed.entries.map { it.toEntity() })
                    database.seedMetaDao().put(SeedMetaEntity(KEY_SOURCE_VERSION, seed.source.version))
                    database.seedMetaDao().put(SeedMetaEntity(KEY_SCHEMA_VERSION, seed.schemaVersion.toString()))
                }
            }
        }
    }

    companion object {
        private const val SEED_ASSET = "seed/adhkar_seed.json"
        internal const val KEY_SOURCE_VERSION = "seed_source_version"
        internal const val KEY_SCHEMA_VERSION = "seed_schema_version"
    }
}
