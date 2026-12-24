package com.awqat.app.core.search

import com.awqat.app.core.db.seed.SeedParser
import com.awqat.app.core.db.seed.toEntity
import com.awqat.app.core.db.toDomain
import com.awqat.app.core.model.AwqatEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.text.Normalizer

class SearchTextTest {

    private val entries: List<AwqatEntry> by lazy {
        val file = listOf(
            File("src/main/assets/seed/awqat_seed.json"),
            File("app/src/main/assets/seed/awqat_seed.json"),
        ).first { it.isFile }
        SeedParser.parse(file.readText()).entries.map { it.toEntity().toDomain() }
    }

    private fun stripMarks(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")

    @Test
    fun `latin accents and case are folded`() {
        assertEquals("al-hamdu li-llahi", SearchText.normalize("Al-Ḥamdu li-llāhi"))
        assertEquals("ab", SearchText.normalize("A\u0301B"))
    }

    @Test
    fun `arabic letter variants fold to their plain forms`() {
        // Single-letter checks: hamza-on-alef -> alef, alef maqsura -> ya, ta marbuta -> ha.
        assertEquals("\u0627", SearchText.normalize("\u0623"))
        assertEquals("\u064A", SearchText.normalize("\u0649"))
        assertEquals("\u0647", SearchText.normalize("\u0629"))
        // Diacritics and tatweel are dropped.
        assertEquals("abc", SearchText.normalize("a\u0640b\u064E\u0652c"))
    }

    @Test
    fun `query without diacritics matches fully vocalised arabic from the bundled seed`() {
        val entry = entries.first { it.arabic.length >= 12 && stripMarks(it.arabic) != it.arabic }
        val plainQuery = stripMarks(entry.arabic).take(10)
        assertTrue(
            "plain query '$plainQuery' should match entry ${entry.id}",
            SearchText.matches(entry, plainQuery),
        )
    }

    @Test
    fun `a word from the translation matches case-insensitively`() {
        val entry = entries.first { it.translation.split(' ').any { w -> w.length > 4 && w.all { c -> c.isLetter() } } }
        val word = entry.translation.split(' ').first { w -> w.length > 4 && w.all { c -> c.isLetter() } }
        assertTrue(SearchText.matches(entry, word.uppercase()))
        assertTrue(SearchText.matches(entry, word.lowercase()))
    }

    @Test
    fun `run-together latin queries match hyphenated or spaced transliteration`() {
        // Data-driven: the bundled waking dua transliteration is "Al-ḥamdu li-llāhi ...".
        val entry = entries.first { it.transliteration.startsWith("Al-") }
        assertTrue(SearchText.matches(entry, "alhamdu"))
        assertTrue(SearchText.matches(entry, "al-hamdu"))
        assertTrue(SearchText.matches(entry, "alhamdulillah"))
        // Generic: join the first two words of any multi-word transliteration
        // into one run-together query (dropping spaces/hyphens) and expect a match.
        val spaced = entries.first { it.transliteration.split(' ').size >= 4 }
        val firstTwoWords = spaced.transliteration.split(' ').take(2).joinToString(" ")
        val runTogetherQuery = Normalizer.normalize(firstTwoWords, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .filter { it.isLetterOrDigit() }
        assertTrue(runTogetherQuery.length >= 5)
        assertTrue(
            "run-together query '$runTogetherQuery' should match '${spaced.transliteration.take(30)}'",
            SearchText.matches(spaced, runTogetherQuery),
        )
    }

    @Test
    fun `empty query never matches and unrelated text is rejected`() {
        val entry = entries.first()
        assertFalse(SearchText.matches(entry, ""))
        assertFalse(SearchText.matches(entry, "   "))
        assertFalse(SearchText.matches(entry, "zzzzqqqqxxxx"))
    }
}
