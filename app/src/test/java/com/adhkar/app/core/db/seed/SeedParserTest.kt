package com.adhkar.app.core.db.seed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedParserTest {

    private val sample = """
        {
          "schemaVersion": 1,
          "source": { "id": "test", "version": "v1", "contentHash": "abc123" },
          "entries": [
            {
              "id": "T-001",
              "window": "waking",
              "category": "TEST",
              "arabic": "arabic-text",
              "transliteration": "translit-text",
              "translation": "translation-text",
              "repeatCount": 3,
              "virtueNote": "virtue",
              "source": "src",
              "grading": "grading",
              "audioPath": "audio/t-001.mp3",
              "verified": true,
              "sortOrder": 7,
              "unknownFutureField": "ignored"
            }
          ]
        }
    """.trimIndent()

    @Test
    fun `parses seed with unknown keys ignored`() {
        val seed = SeedParser.parse(sample)

        assertEquals(1, seed.schemaVersion)
        assertEquals("test", seed.source.id)
        assertEquals("abc123", seed.source.contentHash)

        val entry = seed.entries.single()
        assertEquals("T-001", entry.id)
        assertEquals(3, entry.repeatCount)
        assertEquals("audio/t-001.mp3", entry.audioPath)
        assertTrue(entry.verified)
        assertEquals(7, entry.sortOrder)
    }

    @Test
    fun `maps seed entry to room entity`() {
        val entity = SeedParser.parse(sample).entries.single().toEntity()

        assertEquals("T-001", entity.id)
        assertEquals("waking", entity.window)
        assertTrue(entity.verified)
        assertEquals("grading", entity.grading)
        assertFalse(entity.verified.not())
    }

    @Test
    fun `placeholder seed parses with defaults`() {
        val seed = SeedParser.parse(sample)
        val entry = seed.entries.single()
        // Defaults documented in the schema still apply when omitted.
        assertEquals(1, SeedParser.parse(entryJsonWithoutOptionalFields).entries.single().repeatCount)
    }

    private val entryJsonWithoutOptionalFields = """
        {
          "schemaVersion": 1,
          "source": { "id": "test", "version": "v1" },
          "entries": [
            {
              "id": "T-002",
              "window": "isha_sleep",
              "category": "TEST",
              "arabic": "arabic-text",
              "transliteration": "translit-text",
              "translation": "translation-text"
            }
          ]
        }
    """.trimIndent()
}
