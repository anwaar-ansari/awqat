package com.awqat.app.core.search

import com.awqat.app.core.model.AwqatEntry
import java.text.Normalizer

/**
 * Search normalisation tuned for adhkar text:
 *  - Arabic: removes harakat/diacritics and tatweel, folds alef/hamza
 *    variants, ى -> ي and ة -> ه so a plain keyboard query matches the
 *    fully vocalised Uthmani-style text;
 *  - Latin: lowercases and drops accents (ḥ -> h, ā -> a, ...) so
 *    "alhamdu" matches "Al-ḥamdu";
 *  - Compact comparison ignores spaces, hyphens and punctuation, so
 *    "alhamdu" also matches "Al-ḥamdu", and "subhanallah" matches
 *    "Subḥāna llāhi..." as people naturally type it.
 */
object SearchText {

    private val COMBINING_MARKS = Regex("\\p{M}+")
    private val WHITESPACE = Regex("\\s+")

    fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
        val stripped = decomposed
            .replace(COMBINING_MARKS, "")
            .replace("\u0640", "") // tatweel
        val folded = buildString(stripped.length) {
            for (ch in stripped) {
                append(
                    when (ch) {
                        '\u0649' -> '\u064A' // ى -> ي
                        '\u0629' -> '\u0647' // ة -> ه
                        else -> ch
                    },
                )
            }
        }
        return folded.replace(WHITESPACE, " ").trim()
    }

    /** Letters and digits only — blind to spaces, hyphens and punctuation. */
    fun compact(normalized: String): String = buildString(normalized.length) {
        for (ch in normalized) {
            if (ch.isLetterOrDigit()) append(ch)
        }
    }

    fun matches(entry: AwqatEntry, query: String): Boolean {
        val q = normalize(query)
        if (q.isEmpty()) return false
        val compactQuery = compact(q)
        val useCompact = compactQuery.length >= 3
        return fieldsOf(entry).any { field ->
            val normalized = normalize(field)
            normalized.contains(q) || (useCompact && compact(normalized).contains(compactQuery))
        }
    }

    private fun fieldsOf(entry: AwqatEntry): List<String> = listOf(
        entry.translation,
        entry.transliteration,
        entry.arabic,
        entry.category,
        entry.source,
    )
}
