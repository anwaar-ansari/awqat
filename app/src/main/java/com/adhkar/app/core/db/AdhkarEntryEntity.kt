package com.adhkar.app.core.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow

@Entity(tableName = "adhkar_entries")
data class AdhkarEntryEntity(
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
)

fun AdhkarEntryEntity.toDomain(): AdhkarEntry = AdhkarEntry(
    id = id,
    window = AdhkarWindow.fromId(window) ?: AdhkarWindow.NONE,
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
)

fun AdhkarEntry.toEntity(): AdhkarEntryEntity = AdhkarEntryEntity(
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
)
