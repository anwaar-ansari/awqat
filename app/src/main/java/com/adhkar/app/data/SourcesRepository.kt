package com.adhkar.app.data

import android.content.Context
import com.adhkar.app.core.model.SourceInfo
import com.adhkar.app.core.model.SourceStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Serializable
private data class SourceJson(
    val id: String,
    val name: String,
    val url: String,
    val licence: String,
    val licenceUrl: String? = null,
    val version: String,
    val attribution: String,
    val audioCredit: String? = null,
    val changes: String? = null,
    val notice: String? = null,
    val status: String,
)

/** Reads sources.json from assets; the Sources screen renders it as-is. */
class SourcesRepository(private val context: Context) {

    suspend fun load(): List<SourceInfo> = withContext(Dispatchers.IO) {
        val text = context.assets.open("sources/sources.json")
            .bufferedReader()
            .use { it.readText() }
        val json = Json { ignoreUnknownKeys = true }
        json.decodeFromString(ListSerializer(SourceJson.serializer()), text)
            .map { s ->
                SourceInfo(
                    id = s.id,
                    name = s.name,
                    url = s.url,
                    licence = s.licence,
                    licenceUrl = s.licenceUrl,
                    version = s.version,
                    attribution = s.attribution,
                    audioCredit = s.audioCredit,
                    changes = s.changes,
                    notice = s.notice,
                    status = runCatching { SourceStatus.valueOf(s.status) }
                        .getOrDefault(SourceStatus.COMPARISON_ONLY),
                )
            }
    }
}
