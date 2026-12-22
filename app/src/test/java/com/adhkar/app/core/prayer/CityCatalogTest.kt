package com.adhkar.app.core.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class CityCatalogTest {

    @Test
    fun `catalog has a usable size`() {
        assertTrue("expected at least 50 cities", CityCatalog.cities.size >= 50)
    }

    @Test
    fun `city names are unique`() {
        val names = CityCatalog.cities.map { it.name }
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun `all zone ids are valid`() {
        CityCatalog.cities.forEach { city ->
            // Throws if the id is not a real IANA zone.
            ZoneId.of(city.zoneId)
        }
    }

    @Test
    fun `coordinates are within range`() {
        CityCatalog.cities.forEach { city ->
            assertTrue(city.latitude in -90.0..90.0)
            assertTrue(city.longitude in -180.0..180.0)
        }
    }
}
