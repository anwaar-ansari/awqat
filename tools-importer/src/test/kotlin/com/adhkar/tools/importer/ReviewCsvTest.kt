package com.adhkar.tools.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewCsvTest {

    private fun entry(id: String, window: String = "waking", category: String = "WAKING") = SeedEntry(
        id = id,
        window = window,
        category = category,
        arabic = "arabic-$id",
        transliteration = "translit-$id",
        translation = "translation, with \"quotes\"\nand a newline",
        repeatCount = 1,
        source = "Hisn al-Muslim 1 · OpenDua $id",
    )

    @Test
    fun `csv escaping and parsing round-trip commas, quotes and newlines`() {
        val values = listOf("plain", "with, comma", "say \"hi\"", "line1\nline2", "crlf\r\nline")
        val csv = "id,text\n" + values.mapIndexed { i, v -> "$i,${ReviewCsv.escape(v)}" }.joinToString("\n")
        val rows = ReviewCsv.parse(csv)
        assertEquals(values.size + 1, rows.size)
        values.forEachIndexed { i, v -> assertEquals(v, rows[i + 1][1]) }
    }

    @Test
    fun `sheet round-trips through parser without changes`() {
        val seed = SeedFile(1, SeedSource("test", "v1"), listOf(entry("e1"), entry("e2")))
        val parsed = ReviewCsv.parse(ReviewCsv.sheet(seed))
        assertEquals(ReviewCsv.HEADER, parsed.first())
        assertEquals(3, parsed.size)
        val result = ReviewCsv.apply(seed, ReviewCsv.sheet(seed))
        assertEquals(seed.entries, result.seed.entries)
        assertTrue(result.problems.isEmpty())
        assertEquals(0, result.verifiedCount)
        assertEquals(0, result.repeatCountChanges)
    }

    @Test
    fun `apply sets review columns and leaves text untouched`() {
        val seed = SeedFile(1, SeedSource("test", "v1"), listOf(entry("e1"), entry("e2", window = "none", category = "PENDING_REVIEW_SPLIT")))
        val csv = ReviewCsv.sheet(seed)
            .replace("e1,waking,WAKING,,Hisn al-Muslim 1 · OpenDua e1,1,false,,,,",
                "e1,waking,WAKING,,Hisn al-Muslim 1 · OpenDua e1,3,true, \"Sahih (agreed upon)\",\"Why: virtue note\",,")
            .replace("e2,none,PENDING_REVIEW_SPLIT,,Hisn al-Muslim 1 · OpenDua e2,1,false,,,,",
                "e2,none,PENDING_REVIEW_SPLIT,,Hisn al-Muslim 1 · OpenDua e2,1,true,,,fajr_morning,MORNING")

        val result = ReviewCsv.apply(seed, csv)
        assertTrue(result.problems.toString(), result.problems.isEmpty())

        val e1 = result.seed.entries.first { it.id == "e1" }
        assertEquals(3, e1.repeatCount)
        assertTrue(e1.verified)
        assertEquals("Sahih (agreed upon)", e1.grading)
        assertEquals("Why: virtue note", e1.virtueNote)
        assertEquals("arabic-e1", e1.arabic)
        assertEquals("translit-e1", e1.transliteration)
        assertEquals(entry("e1").translation, e1.translation)

        val e2 = result.seed.entries.first { it.id == "e2" }
        assertEquals("fajr_morning", e2.window)
        assertEquals("MORNING", e2.category)
        assertTrue(e2.verified)

        assertEquals(2, result.verifiedCount)
        assertEquals(1, result.repeatCountChanges)
        assertEquals(1, result.windowMoves)
        assertEquals(1, result.categoryMoves)
    }

    @Test
    fun `invalid values are reported and do not corrupt the seed`() {
        val seed = SeedFile(1, SeedSource("test", "v1"), listOf(entry("e1")))
        val csv = ReviewCsv.sheet(seed).replace(
            "e1,waking,WAKING,,Hisn al-Muslim 1 · OpenDua e1,1,false,,,,",
            "e1,waking,WAKING,,Hisn al-Muslim 1 · OpenDua e1,zero,maybe,,,not_a_window,bad category!",
        ) + "\nmissing-id,waking,WAKING,,x,1,false,,,,\n"
        val result = ReviewCsv.apply(seed, csv)
        // Four bad values on e1 plus one unknown id row.
        assertEquals(5, result.problems.size)
        assertEquals(seed.entries, result.seed.entries)
        assertTrue(result.problems.any { it.contains("repeat_count") })
        assertTrue(result.problems.any { it.contains("verified") })
        assertTrue(result.problems.any { it.contains("window_override") })
        assertTrue(result.problems.any { it.contains("category_override") })
        assertTrue(result.problems.any { it.contains("unknown id") })
    }
}
