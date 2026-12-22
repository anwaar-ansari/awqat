package com.adhkar.app.core.timeline

import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.prayer.DayPrayerTimes
import com.adhkar.app.core.prayer.TimesProvider
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** One window and its [start, end) instant range. */
data class WindowSpan(
    val window: AdhkarWindow,
    val start: Instant,
    val end: Instant,
)

/** The eight windows covering one local day (starting at the last third). */
data class WindowCycle(
    val date: LocalDate,
    val spans: List<WindowSpan>,
    val estimated: Boolean,
) {
    fun spanAt(at: Instant): WindowSpan? =
        spans.firstOrNull { !it.start.isAfter(at) && it.end.isAfter(at) }
}

data class WindowAt(
    val window: AdhkarWindow,
    val span: WindowSpan?,
    val estimated: Boolean,
)

/**
 * Maps an instant to a place on the adhkar timeline. Pure and injectable:
 * every input (times, zone, clock reading) is a parameter, so the whole
 * engine is unit-testable on the JVM, including past-midnight, DST and
 * timezone-change cases.
 *
 * Window boundaries, anchored to prayer times for the local date:
 *  - NIGHT_LAST_THIRD  [lastThird(prev day), fajr)
 *  - WAKING            [fajr, sunrise + 15m)
 *  - FAJR_MORNING      [sunrise + 15m, min(sunrise + grace + 2h, dhuhr - 30m))
 *  - DUHA_DAYWORK      [morning end, dhuhr)
 *  - DHUHR_MEALS       [dhuhr, asr)
 *  - ASR_EVENING       [asr, maghrib)
 *  - MAGHRIB_HOME      [maghrib, isha)
 *  - ISHA_SLEEP        [isha, lastThird(next day))
 *
 * The cycle for a date starts at that date's last-third-of-night start, so
 * instants after midnight but before the last third (00:00..~01:30) resolve
 * to the previous day's ISHA_SLEEP span, never to WAKING.
 */
class WindowEngine {

    fun dayWindows(date: LocalDate, zone: ZoneId, times: TimesProvider): WindowCycle {
        val previous = times.timesFor(date.minusDays(1), zone)
        val today = times.timesFor(date, zone)
        val next = times.timesFor(date.plusDays(1), zone)

        val allValid = previous.valid && today.valid && next.valid
        val cycle = buildCycle(
            date,
            if (allValid) previous else fallbackTimes(date.minusDays(1), zone),
            if (allValid) today else fallbackTimes(date, zone),
            if (allValid) next else fallbackTimes(date.plusDays(1), zone),
        )
        return WindowCycle(cycle.date, cycle.spans, estimated = !allValid || cycle.estimated)
    }

    fun windowAt(at: Instant, zone: ZoneId, times: TimesProvider): WindowAt {
        val date = at.atZone(zone).toLocalDate()
        val cycle = dayWindows(date, zone, times)
        cycle.spanAt(at)?.let { return WindowAt(it.window, it, cycle.estimated) }

        // Past midnight before today's last third: belongs to yesterday's
        // ISHA_SLEEP span (which ends at today's last-third start).
        val yesterday = dayWindows(date.minusDays(1), zone, times)
        yesterday.spanAt(at)?.let { return WindowAt(it.window, it, yesterday.estimated) }

        // Defensive fallback; every span list covers a full cycle so this
        // should be unreachable.
        val first = cycle.spans.first()
        return WindowAt(first.window, first, cycle.estimated)
    }

    private fun buildCycle(
        date: LocalDate,
        previous: DayPrayerTimes,
        today: DayPrayerTimes,
        next: DayPrayerTimes,
    ): WindowCycle {
        val boundaries = mutableListOf<Instant>()
        var clamped = false

        fun push(boundary: Instant) {
            val last = boundaries.lastOrNull()
            val enforced = if (last != null && !boundary.isAfter(last.plusMillis(MIN_SPAN_MILLIS))) {
                clamped = true
                last.plusMillis(MIN_SPAN_MILLIS)
            } else {
                boundary
            }
            boundaries.add(enforced)
        }

        push(lastThirdStart(previous.maghrib, today.fajr)) // NIGHT_LAST_THIRD start
        push(today.fajr)                                    // WAKING start
        push(today.sunrise.plus(WAKING_GRACE))             // FAJR_MORNING start
        push(morningEnd(today))                            // DUHA_DAYWORK start
        push(today.dhuhr)                                   // DHUHR_MEALS start
        push(today.asr)                                    // ASR_EVENING start
        push(today.maghrib)                                 // MAGHRIB_HOME start
        push(today.isha)                                   // ISHA_SLEEP start
        push(lastThirdStart(today.maghrib, next.fajr))     // ISHA_SLEEP end

        val windows = listOf(
            AdhkarWindow.NIGHT_LAST_THIRD,
            AdhkarWindow.WAKING,
            AdhkarWindow.FAJR_MORNING,
            AdhkarWindow.DUHA_DAYWORK,
            AdhkarWindow.DHUHR_MEALS,
            AdhkarWindow.ASR_EVENING,
            AdhkarWindow.MAGHRIB_HOME,
            AdhkarWindow.ISHA_SLEEP,
        )
        val spans = windows.mapIndexed { index, window ->
            WindowSpan(window, boundaries[index], boundaries[index + 1])
        }
        return WindowCycle(date, spans, estimated = clamped)
    }

    private fun morningEnd(today: DayPrayerTimes): Instant {
        val fromSunrise = today.sunrise.plus(WAKING_GRACE).plus(MORNING_LENGTH)
        val fromDhuhr = today.dhuhr.minus(Duration.ofMinutes(30))
        return minOf(fromSunrise, fromDhuhr)
    }

    /** Night = Maghrib (previous evening) to Fajr; last third ends at Fajr. */
    private fun lastThirdStart(maghribPrevious: Instant, fajr: Instant): Instant {
        val night = Duration.between(maghribPrevious, fajr)
        return fajr.minus(night.dividedBy(3))
    }

    /** Fixed wall-clock approximation, clearly flagged as estimated. */
    private fun fallbackTimes(date: LocalDate, zone: ZoneId): DayPrayerTimes {
        fun at(hour: Int, minute: Int): Instant =
            date.atTime(hour, minute).atZone(zone).toInstant()
        return DayPrayerTimes(
            fajr = at(5, 15),
            sunrise = at(6, 45),
            dhuhr = at(12, 15),
            asr = at(15, 45),
            maghrib = at(18, 15),
            isha = at(19, 45),
            valid = true,
        )
    }

    companion object {
        private val WAKING_GRACE = Duration.ofMinutes(15)
        private val MORNING_LENGTH = Duration.ofHours(2)
        private const val MIN_SPAN_MILLIS = 60_000L
    }
}
