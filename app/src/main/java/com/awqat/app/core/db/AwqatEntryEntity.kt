package com.awqat.app.core.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.awqat.app.core.model.AwqatEntry
import com.awqat.app.core.model.AwqatWindow
import kotlinx.serialization.json.Json

@Entity(tableName = "adhkar_entries")
data class AwqatEntryEntity(
    @PrimaryKey val id: String,
    val window: String,
    val category: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val repeatCount: Int,
    val virtueNote: String,
    val source: String,
    val grading: String,
    val audioPath: String?,
    val verified: Boolean,
    val sortOrder: Int,
    val essential: Boolean = false,
    val variant: String = "",
    /** JSON object of word -> gloss, empty string when none. */
    val wordMeanings: String = "",
)

private val wordMeaningsJson = Json { ignoreUnknownKeys = true }

private fun decodeWordMeanings(raw: String): Map<String, String> {
    if (raw.isBlank()) return emptyMap()
    return runCatching { wordMeaningsJson.decodeFromString<Map<String, String>>(raw) }
        .getOrDefault(emptyMap())
}

private fun encodeWordMeanings(map: Map<String, String>): String =
    if (map.isEmpty()) "" else wordMeaningsJson.encodeToString(map)

fun AwqatEntryEntity.toDomain(): AwqatEntry = AwqatEntry(
    id = id,
    window = AwqatWindow.fromId(window) ?: AwqatWindow.NONE,
    category = category,
    arabic = arabic,
    transliteration = transliteration,
    translation = translation,
    repeatCount = repeatCount,
    virtueNote = virtueNote,
    source = source,
    grading = grading,
    audioPath = audioPath,
    verified = verified,
    sortOrder = sortOrder,
    essential = essential,
    variant = variant,
    wordMeanings = decodeWordMeanings(wordMeanings),
)

fun AwqatEntry.toEntity(): AwqatEntryEntity = AwqatEntryEntity(
    id = id,
    window = window.id,
    category = category,
    arabic = arabic,
    transliteration = transliteration,
    translation = translation,
    repeatCount = repeatCount,
    virtueNote = virtueNote,
    source = source,
    grading = grading,
    audioPath = audioPath,
    verified = verified,
    sortOrder = sortOrder,
    essential = essential,
    variant = variant,
    wordMeanings = encodeWordMeanings(wordMeanings),
)
