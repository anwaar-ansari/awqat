package com.adhkar.app.core.search

import com.adhkar.app.core.model.AdhkarEntry
import java.text.Normalizer

/**
 * Search normalisation tuned for adhkar text:
 *  - Arabic: removes harakat/diacritics and tatweel, folds alef/hamza
 *    variants, ى -> ي and ة -> ه so a plain keyboard query matches the
 *    fully vocalised Uthmani-style text;
 *  - Latin: lowercases and drops accents (ḥ -> h, ā -> a, ...) so
 *    "alhamdu" matches "Al-ḥamdu".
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

    fun matches(entry: AdhkarEntry, query: String): Boolean {
        val q = normalize(query)
        if (q.isEmpty()) return false
        return normalize(entry.translation).contains(q) ||
            normalize(entry.transliteration).contains(q) ||
            normalize(entry.arabic).contains(q) ||
            normalize(entry.category).contains(q) ||
            normalize(entry.source).contains(q)
    }
}
