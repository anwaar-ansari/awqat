package com.adhkar.app.ui.timeline

import androidx.compose.ui.graphics.Color
import com.adhkar.app.core.db.seed.SeedParser
import com.adhkar.app.core.db.seed.toEntity
import com.adhkar.app.core.db.toDomain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.text.Normalizer

class NowCardLogicTest {

    @Test
    fun `memorise levels hide words in growing proportions`() {
        assertTrue(hiddenWordIndices(0, 8).isEmpty())
        assertEquals(setOf(3, 7), hiddenWordIndices(1, 8))            // 25%
        assertEquals(setOf(1, 3, 5, 7), hiddenWordIndices(2, 8))      // 50%
        assertEquals(setOf(1, 2, 3, 5, 6, 7), hiddenWordIndices(3, 8)) // 75%
        assertEquals((0 until 8).toSet(), hiddenWordIndices(4, 8))    // all
    }

    @Test
    fun `at least one word is hidden at every active level even for short texts`() {
        listOf(1, 2, 3).forEach { count ->
            (1..4).forEach { level ->
                val hidden = hiddenWordIndices(level, count)
                assertTrue("level $level count $count should hide something", hidden.isNotEmpty())
                assertTrue(hidden.all { it in 0 until count })
            }
        }
        assertTrue(hiddenWordIndices(2, 0).isEmpty())
    }

    @Test
    fun `masked words render as bullets and revealed words as the word`() {
        val words = listOf("one", "two", "three", "four")
        val hidden = setOf(1)
        val masked = buildArabicWordText(words, hidden, revealed = emptySet(), maskColor = Color.Red, maskBackground = Color.Gray)
        assertTrue(masked.text.contains("••••"))
        assertFalse(masked.text.contains("two"))
        assertEquals(4, masked.getStringAnnotations(0, masked.length).size)
        assertEquals(4, masked.text.split(" ").size)

        val revealed = buildArabicWordText(words, hidden, revealed = setOf(1), maskColor = Color.Red, maskBackground = Color.Gray)
        assertTrue(revealed.text.contains("two"))
        assertEquals("one two three four", revealed.text)
        assertFalse(revealed.text.contains("••••"))
    }

    @Test
    fun `word meaning lookup is exact first then normalised against seed words`() {
        val file = listOf(
            File("src/main/assets/seed/adhkar_seed.json"),
            File("app/src/main/assets/seed/adhkar_seed.json"),
        ).first { it.isFile }
        val entry = SeedParser.parse(file.readText()).entries.map { it.toEntity().toDomain() }.first()
        val word = entry.arabic.trim().split(Regex("\\s+")).first()
        val bareKey = Normalizer.normalize(word, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

        // Exact key.
        assertEquals("gloss", findWordMeaning(mapOf(word to "gloss"), word))
        // Key without diacritics still matches the vocalised word from the text.
        assertEquals("plain-gloss", findWordMeaning(mapOf(bareKey to "plain-gloss"), word))
        // Unknown word and empty map.
        assertNull(findWordMeaning(mapOf(word to "gloss"), "something-else-entirely"))
        assertNull(findWordMeaning(emptyMap(), word))
    }
}
