package com.adhkar.app.core.model

/**
 * A single adhkar/dua entry.
 *
 * Content rules: the app never writes or completes Arabic text, hadith,
 * sources or gradings itself. Every field below is populated from an
 * approved seed import (OpenDua / user-supplied JSON) and shipped as-is.
 * `verified == false` entries are filtered out of release builds and are
 * only visible in debug builds for pipeline testing.
 */
data class AdhkarEntry(
    val id: String,
    val window: AdhkarWindow,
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
    /** Beginner-friendly short set (Essential reading mode); editorial, data-driven. */
    val essential: Boolean = false,
    /** Variant label when an entry has several contextual variants (e.g. "when-forgotten"); empty for standard. */
    val variant: String = "",
    /**
     * Optional word-by-word glosses (Arabic word -> short meaning) from the
     * approved seed. Empty until a word-meaning source is supplied; the app
     * never authors these itself.
     */
    val wordMeanings: Map<String, String> = emptyMap(),
)
