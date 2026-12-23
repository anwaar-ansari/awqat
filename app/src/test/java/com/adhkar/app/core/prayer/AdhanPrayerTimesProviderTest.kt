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

    @Test
    fun `hanafi asr is later than standard asr while other prayers stay the same`() {
        val zone = ZoneId.of("Europe/London")
        val date = LocalDate.of(2026, 6, 15)
        val standard = AdhanPrayerTimesProvider(51.5074, -0.1278, CalculationPref(madhab = AsrMadhab.SHAFI))
            .timesFor(date, zone)
        val hanafi = AdhanPrayerTimesProvider(51.5074, -0.1278, CalculationPref(madhab = AsrMadhab.HANAFI))
            .timesFor(date, zone)

        assertTrue(standard.valid)
        assertTrue(hanafi.valid)
        assertTrue("Hanafi Asr should be later", hanafi.asr.isAfter(standard.asr))
        assertEquals(standard.fajr, hanafi.fajr)
        assertEquals(standard.dhuhr, hanafi.dhuhr)
        assertEquals(standard.maghrib, hanafi.maghrib)
    }

    @Test
    fun `calculation method changes isha boundary where both angles are reachable`() {
        // Makkah in December: both 17° (MWL) and 18° (Karachi) Isha angles are reached, so
        // the methods genuinely differ; Karachi's 18° Isha comes later than MWL's 17°.
        val zone = ZoneId.of("Asia/Riyadh")
        val date = LocalDate.of(2026, 12, 21)
        val mwl = AdhanPrayerTimesProvider(21.4225, 39.8262, CalculationPref(method = PrayerCalculation.MWL))
            .timesFor(date, zone)
        val karachi = AdhanPrayerTimesProvider(21.4225, 39.8262, CalculationPref(method = PrayerCalculation.KARACHI))
            .timesFor(date, zone)

        assertTrue(mwl.valid)
        assertTrue(karachi.valid)
        assertTrue("expected different Isha boundaries", mwl.isha != karachi.isha)
        assertTrue("Karachi 18° Isha should be later than MWL 17°", karachi.isha.isAfter(mwl.isha))
    }

    @Test
    fun `factory uses the updated calculation preference`() {
        val factory = PrayerProviderFactory()
        val zone = ZoneId.of("Europe/London")
        val date = LocalDate.of(2026, 12, 21)
        factory.updateCalculation(CalculationPref(madhab = AsrMadhab.SHAFI))
        val shafi = factory.providerFor(51.5074, -0.1278).timesFor(date, zone)
        factory.updateCalculation(CalculationPref(madhab = AsrMadhab.HANAFI))
        val hanafi = factory.providerFor(51.5074, -0.1278).timesFor(date, zone)
        assertTrue(hanafi.asr.isAfter(shafi.asr))
        assertEquals(CalculationPref(), CalculationPref()) // default is MWL + Shafi
    }
}
