package com.adhkar.app.core.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

/** Smoke tests for the on-device Adhan-backed provider (pure JVM). */
class AdhanPrayerTimesProviderTest {

    @Test
    fun `london summer times are ordered and plausible`() {
        val zone = ZoneId.of("Europe/London")
        val times = AdhanPrayerTimesProvider(51.5074, -0.1278)
            .timesFor(LocalDate.of(2026, 6, 15), zone)

        assertTrue("valid flag", times.valid)
        assertTrue(times.fajr < times.sunrise)
        assertTrue(times.sunrise < times.dhuhr)
        assertTrue(times.dhuhr < times.asr)
        assertTrue(times.asr < times.maghrib)
        assertTrue(times.maghrib < times.isha)

        // Mid-June London: Maghrib is late evening local time.
        val maghribLocal = times.maghrib.atZone(zone)
        assertEquals(21, maghribLocal.hour)
        // Day length is around 16h40m in mid-June.
        val day = Duration.between(times.sunrise, times.maghrib)
        assertTrue(day.toMinutes() in 960..1040)
    }

    @Test
    fun `makkah winter times are ordered`() {
        val zone = ZoneId.of("Asia/Riyadh")
        val times = AdhanPrayerTimesProvider(21.4225, 39.8262)
            .timesFor(LocalDate.of(2026, 12, 21), zone)

        assertTrue(times.valid)
        assertTrue(times.fajr < times.sunrise)
        assertTrue(times.maghrib < times.isha)

        // Makkah in December: Fajr ~05:3x, Maghrib ~17:4x local.
        val fajrLocal = times.fajr.atZone(zone)
        val maghribLocal = times.maghrib.atZone(zone)
        assertEquals(5, fajrLocal.hour)
        assertEquals(17, maghribLocal.hour)
    }

    @Test
    fun `provider is deterministic for a given date and zone`() {
        val zone = ZoneId.of("Asia/Karachi")
        val provider = AdhanPrayerTimesProvider(24.8607, 67.0011)
        val a = provider.timesFor(LocalDate.of(2026, 3, 1), zone)
        val b = provider.timesFor(LocalDate.of(2026, 3, 1), zone)
        assertEquals(a, b)
    }
}
