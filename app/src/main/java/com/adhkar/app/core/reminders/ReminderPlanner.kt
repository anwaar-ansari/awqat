package com.adhkar.app.core.reminders

import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.prayer.TimesProvider
import com.adhkar.app.core.timeline.WindowEngine
import java.time.Instant
import java.time.ZoneId

data class UpcomingReminder(val window: AdhkarWindow, val at: Instant)

/**
 * Pure reminder planning: which enabled window begins next, anchored to
 * prayer times (same engine as the timeline, so reminders never drift from
 * what the app shows). Testable on the JVM with synthetic providers.
 */
class ReminderPlanner(private val engine: WindowEngine = WindowEngine()) {

    fun upcoming(
        now: Instant,
        zone: ZoneId,
        times: TimesProvider,
        enabledWindows: Set<AdhkarWindow>,
        limit: Int = 1,
    ): List<UpcomingReminder> {
        if (enabledWindows.isEmpty() || limit <= 0) return emptyList()
        val today = now.atZone(zone).toLocalDate()
        val found = ArrayList<UpcomingReminder>()
        // Three cycles cover "now" through the day after tomorrow, enough for
        // every enabled window to have a future start.
        for (offset in 0L..2L) {
            val cycle = engine.dayWindows(today.plusDays(offset), zone, times)
            cycle.spans.forEach { span ->
                if (span.window in enabledWindows && span.start.isAfter(now)) {
                    found.add(UpcomingReminder(span.window, span.start))
                }
            }
        }
        return found.sortedBy { it.at }.take(limit)
    }

    fun next(
        now: Instant,
        zone: ZoneId,
        times: TimesProvider,
        enabledWindows: Set<AdhkarWindow>,
    ): UpcomingReminder? = upcoming(now, zone, times, enabledWindows, limit = 1).firstOrNull()
}
