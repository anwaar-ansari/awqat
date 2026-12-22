package com.adhkar.app.core.reminders

import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.prayer.DayPrayerTimes
import com.adhkar.app.core.prayer.TimesProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class ReminderPlannerTest {

    private val planner = ReminderPlanner()
    private val zone: ZoneId = ZoneId.of("Europe/London")
    private val date: LocalDate = LocalDate.of(2026, 6, 15)
    private val allWindows: Set<AdhkarWindow> = AdhkarWindow.timelineOrder.toSet()

    /** Same wall-clock prayer times every day, computed in the given zone. */
    private val synthetic = TimesProvider { d, z ->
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

    private fun at(dayOffset: Long, hour: Int, minute: Int, second: Int = 0): Instant =
        date.plusDays(dayOffset).atTime(hour, minute, second).atZone(zone).toInstant()

    private fun lastThirdStart(dayOffset: Long): Instant {
        val maghribBefore = at(dayOffset - 1, 21, 20)
        val fajr = at(dayOffset, 3, 30)
        return fajr.minus(Duration.between(maghribBefore, fajr).dividedBy(3))
    }

    @Test
    fun `mid-morning next reminder is dhuhr and meals`() {
        val next = planner.next(at(0, 10, 0), zone, synthetic, allWindows)
        assertEquals(UpcomingReminder(AdhkarWindow.DHUHR_MEALS, at(0, 13, 5)), next)
    }

    @Test
    fun `past midnight next reminder is the last third of the night`() {
        val next = planner.next(at(0, 0, 10), zone, synthetic, allWindows)
        assertEquals(AdhkarWindow.NIGHT_LAST_THIRD, next?.window)
        assertEquals(lastThirdStart(0), next?.at)
    }

    @Test
    fun `disabled windows are skipped and tomorrow is considered`() {
        val enabled = setOf(AdhkarWindow.DUHA_DAYWORK)
        // 22:00: today's duha is past and waking/others are disabled -> tomorrow's duha (07:00).
        val next = planner.next(at(0, 22, 0), zone, synthetic, enabled)
        assertEquals(UpcomingReminder(AdhkarWindow.DUHA_DAYWORK, at(1, 7, 0)), next)
    }

    @Test
    fun `no enabled windows means no reminders`() {
        assertTrue(planner.upcoming(at(0, 10, 0), zone, synthetic, emptySet(), limit = 5).isEmpty())
        assertTrue(planner.upcoming(at(0, 10, 0), zone, synthetic, allWindows, limit = 0).isEmpty())
    }

    @Test
    fun `upcoming reminders are sorted across midnight and respect the limit`() {
        // 23:30 on the 15th: next three are on the 16th, in order.
        val list = planner.upcoming(at(0, 23, 30), zone, synthetic, allWindows, limit = 3)
        assertEquals(
            listOf(AdhkarWindow.NIGHT_LAST_THIRD, AdhkarWindow.WAKING, AdhkarWindow.FAJR_MORNING),
            list.map { it.window },
        )
        assertEquals(lastThirdStart(1), list[0].at)
        assertEquals(at(1, 3, 30), list[1].at)
        assertEquals(at(1, 5, 0), list[2].at) // sunrise 04:45 + 15 min grace
        assertTrue(list.zipWithNext().all { (a, b) -> a.at < b.at })
    }

    @Test
    fun `a window starting exactly now is not scheduled again`() {
        // Exactly at the Dhuhr window start: next is Asr and evening.
        val next = planner.next(at(0, 13, 5), zone, synthetic, allWindows)
        assertEquals(UpcomingReminder(AdhkarWindow.ASR_EVENING, at(0, 17, 15)), next)
    }

    @Test
    fun `after isha the next reminder is the last third`() {
        val next = planner.next(at(0, 22, 50), zone, synthetic, allWindows)
        assertEquals(AdhkarWindow.NIGHT_LAST_THIRD, next?.window)
        assertEquals(lastThirdStart(1), next?.at)
    }
}
