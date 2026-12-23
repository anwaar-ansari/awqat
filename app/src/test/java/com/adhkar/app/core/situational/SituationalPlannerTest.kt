package com.adhkar.app.core.situational

import com.adhkar.app.core.db.seed.SeedParser
import com.adhkar.app.core.db.seed.toEntity
import com.adhkar.app.core.db.toDomain
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SituationalPlannerTest {

    private val entries: List<AdhkarEntry> by lazy {
        val file = listOf(
            File("src/main/assets/seed/adhkar_seed.json"),
            File("app/src/main/assets/seed/adhkar_seed.json"),
        ).first { it.isFile }
        SeedParser.parse(file.readText()).entries.map { it.toEntity().toDomain() }
    }

    private fun allEntries(set: SituationalSet, window: AdhkarWindow? = null, essentialOnly: Boolean = false) =
        SituationalPlanner.sectionsFor(set, entries, window, essentialOnly).flatMap { it.entries }

    @Test
    fun `every non-window-dependent set resolves to reviewed entries or an explanatory note`() {
        SituationalSet.entries.filter { it != SituationalSet.TWO_MINUTES }.forEach { set ->
            val sections = SituationalPlanner.sectionsFor(set, entries)
            assertTrue("${set.id} should produce something", sections.isNotEmpty())
            sections.forEach { section ->
                assertTrue(
                    "${set.id}/${section.title} should have entries or a note",
                    section.entries.isNotEmpty() || section.note != null,
                )
            }
        }
    }

    @Test
    fun `travel, rain, illness and anxiety draw only from their categories`() {
        assertEquals(setOf("TRAVEL"), allEntries(SituationalSet.TRAVEL).map { it.category }.toSet())
        assertEquals(setOf("WEATHER_NATURE"), allEntries(SituationalSet.RAIN).map { it.category }.toSet())
        assertEquals(setOf("ILLNESS_HARDSHIP"), allEntries(SituationalSet.ILLNESS).map { it.category }.toSet())
        assertEquals(setOf("ANXIETY_HARDSHIP"), allEntries(SituationalSet.ANXIETY).map { it.category }.toSet())
        assertEquals(12, allEntries(SituationalSet.TRAVEL).size)
    }

    @Test
    fun `exams combines istikharah decisions first and worry second`() {
        val sections = SituationalPlanner.sectionsFor(SituationalSet.EXAMS, entries)
        assertEquals(2, sections.size)
        assertEquals("DECISIONS", sections[0].entries.first().category)
        assertTrue(sections[1].entries.all { it.category == "ANXIETY_HARDSHIP" })
        assertEquals(26, sections.sumOf { it.entries.size })
    }

    @Test
    fun `two minutes returns the three shortest entries for the current window`() {
        val window = AdhkarWindow.ISHA_SLEEP
        val full = allEntries(SituationalSet.TWO_MINUTES, window, essentialOnly = false)
        assertEquals(3, full.size)
        assertTrue(full.all { it.window == window })
        // Shortest by arabic + translation length among the window's pool.
        val pool = entries.filter { it.window == window }
        val shortestIds = pool
            .sortedWith(compareBy({ it.arabic.length + it.translation.length }, { it.sortOrder }))
            .take(3).map { it.id }.toSet()
        assertEquals(shortestIds, full.map { it.id }.toSet())

        val essentialOnly = allEntries(SituationalSet.TWO_MINUTES, window, essentialOnly = true)
        assertTrue(essentialOnly.isNotEmpty())
        assertTrue(essentialOnly.all { it.essential && it.window == window })
    }

    @Test
    fun `two minutes without a known window yields nothing`() {
        assertTrue(SituationalPlanner.sectionsFor(SituationalSet.TWO_MINUTES, entries, currentWindow = null).isEmpty())
    }

    @Test
    fun `ramadan offers suhoor, fasting and night-prayer sections`() {
        val sections = SituationalPlanner.sectionsFor(SituationalSet.RAMADAN, entries)
        assertEquals(listOf("Suhoor", "While fasting & iftar", "Night prayer & witr"), sections.map { it.title })
        assertEquals(setOf("BEFORE_EATING"), sections[0].entries.map { it.category }.toSet())
        assertEquals(setOf("RAMADAN_FASTING"), sections[1].entries.map { it.category }.toSet())
        assertEquals(setOf("WITR"), sections[2].entries.map { it.category }.toSet())
    }

    @Test
    fun `friday shows salawat entries and is honest about al-Kahf and the hour of acceptance`() {
        val sections = SituationalPlanner.sectionsFor(SituationalSet.FRIDAY, entries)
        assertEquals(3, sections.size)
        assertEquals(2, sections[0].entries.size)
        assertTrue(sections[0].entries.all { it.category == "SALAWAT" })
        assertTrue(sections[1].entries.isEmpty())
        assertTrue(sections[1].note!!.contains("al-Kahf"))
        assertTrue(sections[2].entries.isEmpty())
        assertTrue(sections[2].note!!.contains("hour of acceptance"))
        // No Quranic text is invented anywhere.
        assertTrue(entries.none { it.id.startsWith("quran") })
    }

    @Test
    fun `dhul hijjah picks Arafah, sacrifice and talbiyah`() {
        val picked = allEntries(SituationalSet.DHUL_HIJJAH)
        assertEquals(listOf("entry-000233", "entry-000237", "entry-000246"), picked.map { it.id })
        assertEquals(6, allEntries(SituationalSet.HAJJ_UMRAH).size)
    }

    @Test
    fun `no salah set surfaces the istighfar entry`() {
        val picked = allEntries(SituationalSet.NO_SALAH)
        assertEquals(1, picked.size)
        assertEquals("ISTIGHFAR", picked.single().category)
        assertFalse(picked.single().arabic.isBlank())
    }
}
