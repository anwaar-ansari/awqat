package com.adhkar.tools.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowMappingTest {

    @Test
    fun `every mapping key is a slug-style string`() {
        WindowMapping.mapping.keys.forEach { slug ->
            assertTrue("bad slug: $slug", slug.matches(Regex("[a-z0-9-]+")))
        }
    }

    @Test
    fun `timeline mappings only use known window ids`() {
        WindowMapping.mapping.values.filterIsInstance<Mapping.ToWindow>().forEach { m ->
            assertTrue(
                "unknown window id ${m.windowId}",
                m.windowId in WindowMapping.timelineWindowIds,
            )
        }
    }

    @Test
    fun `core timeline collections map to the expected windows`() {
        assertEquals(Mapping.ToWindow("waking", "WAKING"), WindowMapping.decisionFor("when-you-wake-up"))
        assertEquals(Mapping.ToWindow("isha_sleep", "SLEEP"), WindowMapping.decisionFor("before-sleeping"))
        assertEquals(Mapping.ToWindow("night_last_third", "ISTIGHFAR"), WindowMapping.decisionFor("repentance-and-seeking-forgiveness"))
        assertEquals(Mapping.ToWindow("maghrib_home", "CHILDREN"), WindowMapping.decisionFor("seek-allahs-protection-for-children"))
    }

    @Test
    fun `morning and evening is flagged ambiguous, not mapped`() {
        val decision = WindowMapping.decisionFor("morning-and-evening")
        assertTrue(decision is Mapping.Ambiguous)
    }

    @Test
    fun `unknown slugs are reported, never silently dropped`() {
        val decision = WindowMapping.decisionFor("some-future-collection")
        assertTrue(decision is Mapping.Unknown)
    }

    @Test
    fun `collection slug detection handles exact and suffixed entry slugs`() {
        val known = WindowMapping.mapping.keys.toList()
        assertEquals("when-you-wake-up", collectionSlugFor("when-you-wake-up-3", known))
        assertEquals("going-to-the-mosque", collectionSlugFor("going-to-the-mosque", known))
        assertEquals("when-leaving-the-home", collectionSlugFor("when-leaving-the-home-1", known))
        assertEquals(null, collectionSlugFor("a-slug-from-the-future-1", known))
        assertEquals(null, collectionSlugFor("", known))
    }

    @Test
    fun `essential proposal only picks slugs from timeline-mapped collections`() {
        WindowMapping.essentialSlugs.forEach { slug ->
            val stem = slug.replace(Regex("-\\d+$"), "")
            val decision = WindowMapping.decisionFor(stem)
            assertTrue("essential slug $slug is not in a timeline window", decision is Mapping.ToWindow)
        }
    }

    @Test
    fun `all catalogue stem patterns resolve through the mapping`() {
        // Longest-match guard: "before-performing-ablution" must not resolve
        // via a shorter slug that happens to be a prefix.
        val known = listOf("ablution", "before-performing-ablution")
        assertEquals(
            "before-performing-ablution",
            collectionSlugFor("before-performing-ablution-1", known),
        )
    }
}
