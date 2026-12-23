package com.adhkar.app.core.db.seed

import com.adhkar.app.core.model.AdhkarWindow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards the bundled seed asset: it must parse, carry real (non-placeholder)
 * text imported from the approved source, and keep editorial metadata sane.
 */
class BundledSeedTest {

    private val seed: SeedFile by lazy {
        val candidates = listOf(
            File("src/main/assets/seed/adhkar_seed.json"),
            File("app/src/main/assets/seed/adhkar_seed.json"),
        )
        val file = candidates.firstOrNull { it.isFile }
            ?: error("Bundled seed asset not found from ${File(".").absolutePath}")
        SeedParser.parse(file.readText())
    }

    @Test
    fun `bundled seed comes from the pinned OpenDua import`() {
        assertEquals(1, seed.schemaVersion)
        assertEquals("opendua", seed.source.id)
        assertEquals("v0.0.5", seed.source.version)
        assertTrue(seed.entries.size in 200..300)
    }

    @Test
    fun `entry ids are unique and every window id is known`() {
        val ids = seed.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        seed.entries.forEach { entry ->
            assertTrue("unknown window ${entry.window}", AdhkarWindow.fromId(entry.window) != null)
            assertTrue("blank arabic in ${entry.id}", entry.arabic.isNotBlank())
            assertTrue("blank translation in ${entry.id}", entry.translation.isNotBlank())
            assertTrue("blank transliteration in ${entry.id}", entry.transliteration.isNotBlank())
            assertFalse("placeholder left in ${entry.id}", entry.arabic.contains("PLACEHOLDER"))
            assertTrue("repeat count must be >= 1 in ${entry.id}", entry.repeatCount >= 1)
        }
    }

    @Test
    fun `essential picks are a small set inside timeline windows only`() {
        val essential = seed.entries.filter { it.essential }
        assertTrue("expected a handful of essential entries", essential.size in 3..20)
        essential.forEach { entry ->
            assertTrue(
                "essential entry ${entry.id} is not in a timeline window",
                entry.window in AdhkarWindow.timelineOrder.map { it.id },
            )
        }
    }

    @Test
    fun `essential entries cover several timeline windows`() {
        val windows = seed.entries.filter { it.essential }.map { it.window }.toSet()
        assertTrue("expected essential picks in at least 5 timeline windows", windows.size >= 5)
    }

    @Test
    fun `every audio path points to a bundled asset file`() {
        val withAudio = seed.entries.filter { it.audioPath != null }
        assertTrue("expected the OpenDua recordings to be paired", withAudio.size >= 200)
        withAudio.forEach { entry ->
            val path = entry.audioPath!!
            assertTrue("unexpected audio path ${entry.id}: $path", path.startsWith("audio/hisn/v0.0.3/") && path.endsWith(".mp3"))
            val file = listOf(File("src/main/assets/$path"), File("app/src/main/assets/$path")).firstOrNull { it.isFile }
            assertTrue("missing audio asset for ${entry.id}: $path", file != null)
        }
    }

    @Test
    fun `variants have explicit labels and ids`() {
        val variants = seed.entries.filter { it.variant.isNotBlank() }
        assertTrue("expected contextual variants in the seed", variants.isNotEmpty())
        variants.forEach { entry ->
            assertTrue(
                "variant entry id ${entry.id} should carry its variant label",
                entry.id.contains(entry.variant),
            )
        }
    }

    @Test
    fun `morning and evening split fills both prayer windows and everything is verified`() {
        assertTrue("all entries are verified after owner sign-off", seed.entries.all { it.verified })

        val fajr = seed.entries.filter { it.window == "fajr_morning" }
        val asr = seed.entries.filter { it.window == "asr_evening" }
        assertEquals(24, fajr.size)
        assertEquals(24, asr.size)
        assertTrue(fajr.all { it.category == "MORNING" })
        assertTrue(asr.all { it.category == "EVENING" })

        // Standard (both-times) duas appear in both windows with distinct ids and identical text.
        val morningById = fajr.associateBy { it.id }
        val eveningDuplicates = asr.filter { it.id.endsWith("-asr_evening") }
        assertEquals(18, eveningDuplicates.size)
        eveningDuplicates.forEach { evening ->
            val morningId = evening.id.removeSuffix("-asr_evening")
            val morning = fajr.firstOrNull { it.id == morningId }
            assertNotNull("missing morning twin for ${evening.id}", morning)
            assertEquals(morning!!.arabic, evening.arabic)
            assertEquals(morning.translation, evening.translation)
            assertEquals(morning.audioPath, evening.audioPath)
        }
        assertTrue(morningById.keys.none { it in asr.map { e -> e.id } })

        // Every timeline window now has at least one Essential pick, and counts above 1 exist.
        val essentialWindows = seed.entries.filter { it.essential }.map { it.window }.toSet()
        assertTrue(essentialWindows.containsAll(AdhkarWindow.timelineOrder.map { it.id }))
        assertTrue(seed.entries.any { it.repeatCount > 1 })
    }
}
