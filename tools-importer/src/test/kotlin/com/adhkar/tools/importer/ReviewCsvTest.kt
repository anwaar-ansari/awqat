package com.adhkar.tools.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewCsvTest {

    private fun entry(
        id: String,
        window: String = "waking",
        category: String = "WAKING",
        variant: String = "",
    ) = SeedEntry(
        id = id,
        window = window,
        category = category,
        arabic = "arabic-$id",
        transliteration = "translit-$id",
        translation = "translation, with \"quotes\"\nand a newline",
        repeatCount = 1,
        source = "Hisn al-Muslim 1 · OpenDua $id",
        variant = variant,
    )

    private fun sheetRows(seed: SeedFile): MutableList<MutableList<String>> =
        ReviewCsv.parse(ReviewCsv.sheet(seed)).map { it.toMutableList() }.toMutableList()

    private fun render(rows: List<List<String>>): String =
        rows.joinToString("\n") { r -> r.joinToString(",") { ReviewCsv.escape(it) } }

    private fun MutableList<MutableList<String>>.edit(id: String, vararg values: Pair<String, String>) {
        val row = first { it[0] == id }
        values.forEach { (column, value) -> row[ReviewCsv.HEADER.indexOf(column)] = value }
    }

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
        assertEquals(0, result.duplicatesCreated)
    }

    @Test
    fun `apply sets review columns and leaves text untouched`() {
        val seed = SeedFile(
            1,
            SeedSource("test", "v1"),
            listOf(entry("e1"), entry("e2", window = "none", category = "PENDING_REVIEW_SPLIT")),
        )
        val rows = sheetRows(seed)
        rows.edit(
            "e1",
            "repeat_count" to "3",
            "verified" to "true",
            "essential" to "true",
            "grading" to "Sahih (agreed upon)",
            "virtue_note" to "Why: virtue note",
        )
        rows.edit("e2", "verified" to "true", "window_override" to "fajr_morning", "category_override" to "MORNING")

        val result = ReviewCsv.apply(seed, render(rows))
        assertTrue(result.problems.toString(), result.problems.isEmpty())

        val e1 = result.seed.entries.first { it.id == "e1" }
        assertEquals(3, e1.repeatCount)
        assertTrue(e1.verified)
        assertTrue(e1.essential)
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
        assertEquals(1, result.categoryMoves) // only e2 changed category
        assertEquals(0, result.duplicatesCreated)
    }

    @Test
    fun `multi-window override duplicates the entry into both prayer windows`() {
        val seed = SeedFile(1, SeedSource("test", "v1"), listOf(entry("m1", window = "none", category = "PENDING_REVIEW_SPLIT")))
        val rows = sheetRows(seed)
        rows.edit(
            "m1",
            "verified" to "true",
            "essential" to "true",
            "window_override" to "fajr_morning|asr_evening",
            "category_override" to "MORNING|EVENING",
        )
        val result = ReviewCsv.apply(seed, render(rows))
        assertTrue(result.problems.toString(), result.problems.isEmpty())
        assertEquals(1, result.duplicatesCreated)
        assertEquals(2, result.seed.entries.size)

        val morning = result.seed.entries.first { it.id == "m1" }
        val evening = result.seed.entries.first { it.id == "m1-asr_evening" }
        assertEquals("fajr_morning", morning.window)
        assertEquals("MORNING", morning.category)
        assertEquals("asr_evening", evening.window)
        assertEquals("EVENING", evening.category)
        assertTrue(morning.verified && evening.verified)
        assertTrue(morning.essential && evening.essential)
        assertEquals(morning.arabic, evening.arabic)
        assertEquals(morning.audioPath, evening.audioPath)
        assertEquals(morning.sortOrder, evening.sortOrder)
    }

    @Test
    fun `invalid values are reported and do not corrupt the seed`() {
        val seed = SeedFile(1, SeedSource("test", "v1"), listOf(entry("e1")))
        val rows = sheetRows(seed)
        rows.edit(
            "e1",
            "repeat_count" to "zero",
            "verified" to "maybe",
            "essential" to "sometimes",
            "window_override" to "not_a_window",
            "category_override" to "bad category!",
        )
        val csv = render(rows) + "\nmissing-id,waking,WAKING,,x,1,false,false,,,,,\n"
        val result = ReviewCsv.apply(seed, csv)
        assertEquals(6, result.problems.size)
        assertEquals(seed.entries, result.seed.entries)
        assertTrue(result.problems.any { it.contains("repeat_count") })
        assertTrue(result.problems.any { it.contains("verified") })
        assertTrue(result.problems.any { it.contains("essential") })
        assertTrue(result.problems.any { it.contains("window_override") })
        assertTrue(result.problems.any { it.contains("category_override") })
        assertTrue(result.problems.any { it.contains("unknown id") })
        assertFalse(result.problems.any { it.contains("NullPointer") })
    }
}
