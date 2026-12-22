package com.adhkar.app.core.timeline

import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.prayer.DayPrayerTimes
import com.adhkar.app.core.prayer.TimesProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * WindowEngine tests. All inputs are synthetic, so the matrix covers the
 * hard cases: past midnight, last-third boundaries, timezone change and
 * DST — without touching the Adhan library or real locations.
 */
class WindowEngineTest {

    private val engine = WindowEngine()
    private val zone: ZoneId = ZoneId.of("Europe/London")
    private val date: LocalDate = LocalDate.of(2026, 6, 15)

    /** Same wall-clock times for every date, computed in the given zone. */
    private val synthetic: TimesProvider = TimesProvider { d, z ->
        fun at(hour: Int, minute: Int) = d.atTime(hour, minute).atZone(z).toInstant()
        DayPrayerTimes(
            fajr = at(3, 30),
            sunrise = at(4, 45),
            dhuhr = at(13, 5),
            asr = at(17, 15),
            maghrib = at(21, 20),
            isha = at(22, 45),
        )
    }

    private fun at(hour: Int, minute: Int): Instant =
        date.atTime(hour, minute).atZone(zone).toInstant()

    @Test
    fun `window through a normal day`() {
        assertEquals(AdhkarWindow.WAKING, engine.windowAt(at(3, 30), zone, synthetic).window)
        assertEquals(AdhkarWindow.WAKING, engine.windowAt(at(4, 0), zone, synthetic).window)
        assertEquals(AdhkarWindow.FAJR_MORNING, engine.windowAt(at(5, 0), zone, synthetic).window)
        assertEquals(AdhkarWindow.FAJR_MORNING, engine.windowAt(at(6, 59), zone, synthetic).window)
        assertEquals(AdhkarWindow.DUHA_DAYWORK, engine.windowAt(at(7, 0), zone, synthetic).window)
        assertEquals(AdhkarWindow.DUHA_DAYWORK, engine.windowAt(at(10, 0), zone, synthetic).window)
        assertEquals(AdhkarWindow.DHUHR_MEALS, engine.windowAt(at(13, 5), zone, synthetic).window)
        assertEquals(AdhkarWindow.ASR_EVENING, engine.windowAt(at(17, 15), zone, synthetic).window)
        assertEquals(AdhkarWindow.MAGHRIB_HOME, engine.windowAt(at(21, 20), zone, synthetic).window)
        assertEquals(AdhkarWindow.MAGHRIB_HOME, engine.windowAt(at(22, 0), zone, synthetic).window)
        assertEquals(AdhkarWindow.ISHA_SLEEP, engine.windowAt(at(22, 45), zone, synthetic).window)
        assertEquals(AdhkarWindow.ISHA_SLEEP, engine.windowAt(at(23, 30), zone, synthetic).window)
    }

    @Test
    fun `past midnight still belongs to the sleep window`() {
        assertEquals(AdhkarWindow.ISHA_SLEEP, engine.windowAt(at(0, 10), zone, synthetic).window)
        assertEquals(AdhkarWindow.ISHA_SLEEP, engine.windowAt(at(1, 0), zone, synthetic).window)
    }

    @Test
    fun `last third of night boundaries`() {
        val cycle = engine.dayWindows(date, zone, synthetic)
        val maghribYesterday = date.minusDays(1).atTime(21, 20).atZone(zone).toInstant()
        val fajrToday = date.atTime(3, 30).atZone(zone).toInstant()
        val expectedStart = fajrToday.minus(
            Duration.between(maghribYesterday, fajrToday).dividedBy(3),
        )

        val nightSpan = cycle.spans.first()
        assertEquals(AdhkarWindow.NIGHT_LAST_THIRD, nightSpan.window)
        assertEquals(expectedStart, nightSpan.start)

        // One second before the boundary: still yesterday's sleep window.
        assertEquals(
            AdhkarWindow.ISHA_SLEEP,
            engine.windowAt(expectedStart.minusSeconds(1), zone, synthetic).window,
        )
        // On the boundary: the last third has begun.
        assertEquals(
            AdhkarWindow.NIGHT_LAST_THIRD,
            engine.windowAt(expectedStart, zone, synthetic).window,
        )
        assertEquals(
            AdhkarWindow.NIGHT_LAST_THIRD,
            engine.windowAt(at(1, 30), zone, synthetic).window,
        )
    }

    @Test
    fun `same instant, different timezone gives different window`() {
        // 23:30 in London on the 15th is 03:30 on the 16th in Karachi:
        // past midnight sleep there is already the waking boundary here.
        val instant = ZonedDateTime.of(2026, 6, 15, 23, 30, 0, 0, zone).toInstant()
        val karachi = ZoneId.of("Asia/Karachi")

        assertEquals(AdhkarWindow.ISHA_SLEEP, engine.windowAt(instant, zone, synthetic).window)
        assertEquals(AdhkarWindow.WAKING, engine.windowAt(instant, karachi, synthetic).window)
    }

    @Test
    fun `dst spring forward in london`() {
        // DST started 2026-03-29: 01:00 GMT jumped to 02:00 BST.
        val dstDate = LocalDate.of(2026, 3, 29)

        fun gmt(hour: Int, minute: Int): Instant =
            dstDate.atTime(hour, minute).atZone(ZoneId.of("GMT")).toInstant()

        // 00:30 GMT: before today's last-third start -> yesterday's sleep.
        assertEquals(
            AdhkarWindow.ISHA_SLEEP,
            engine.windowAt(gmt(0, 30), zone, synthetic).window,
        )
        // 02:00 GMT: inside today's last third (fajr is 03:30 BST = 02:30 GMT).
        assertEquals(
            AdhkarWindow.NIGHT_LAST_THIRD,
            engine.windowAt(gmt(2, 0), zone, synthetic).window,
        )
        // 03:00 GMT = 04:00 BST: after fajr, before sunrise + grace -> waking.
        assertEquals(
            AdhkarWindow.WAKING,
            engine.windowAt(gmt(3, 0), zone, synthetic).window,
        )
    }

    @Test
    fun `invalid prayer times fall back to estimated windows`() {
        val invalid: TimesProvider = TimesProvider { d, z ->
            fun at(hour: Int, minute: Int) = d.atTime(hour, minute).atZone(z).toInstant()
            DayPrayerTimes(
                // Fajr after sunrise: a degenerate calculation (extreme latitude).
                fajr = at(6, 30),
                sunrise = at(4, 45),
                dhuhr = at(13, 5),
                asr = at(17, 15),
                maghrib = at(21, 20),
                isha = at(22, 45),
                valid = false,
            )
        }

        val at = engine.windowAt(at(10, 0), zone, invalid)
        assertTrue(at.estimated)
        // Fallback times: fajr 05:15, morning ends 09:00 -> 10:00 is Duha.
        assertEquals(AdhkarWindow.DUHA_DAYWORK, at.window)

        val cycle = engine.dayWindows(date, zone, invalid)
        assertTrue(cycle.estimated)
        assertEquals(8, cycle.spans.size)
    }

    @Test
    fun `day spans are complete and strictly ordered`() {
        val cycle = engine.dayWindows(date, zone, synthetic)

        assertEquals(8, cycle.spans.size)
        assertFalse(cycle.estimated)
        assertEquals(AdhkarWindow.NIGHT_LAST_THIRD, cycle.spans.first().window)
        assertEquals(AdhkarWindow.ISHA_SLEEP, cycle.spans.last().window)

        cycle.spans.forEach { span ->
            assertTrue("span ${span.window} must be non-empty", span.end.isAfter(span.start))
        }
        cycle.spans.zipWithNext { a, b ->
            assertTrue("spans must be ordered", b.start.isAfter(a.start))
            assertTrue("spans must be contiguous", b.start == a.end)
        }
    }
}
