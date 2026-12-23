package com.adhkar.app.core.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.adhkar.app.core.prayer.PrayerProviderFactory
import com.adhkar.app.core.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.Clock

/**
 * Schedules ONE gentle alarm for the next enabled window start. When it
 * fires, ReminderReceiver shows the notification and calls [reschedule]
 * again for the following window. Inexact (setAndAllowWhileIdle) on
 * purpose: reminders need no exact-alarm permission and may arrive a few
 * minutes late, which suits "gentle reminders".
 */
class ReminderScheduler(
    context: Context,
    private val settingsRepository: SettingsRepository,
    private val planner: ReminderPlanner,
    private val prayerProviderFactory: PrayerProviderFactory,
    private val clock: Clock = Clock.systemUTC(),
) {
    private val appContext = context.applicationContext
    private val alarmManager =
        appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /** Cancels the pending alarm and, if reminders are on and a location is
     *  known, schedules the next upcoming enabled window. */
    suspend fun reschedule() {
        cancel()
        val reminders = settingsRepository.remindersFlow.first()
        val location = settingsRepository.locationFlow.first()
        val masjidMode = settingsRepository.masjidModeFlow.first()
        if (!reminders.enabled || !location.isUsable || masjidMode) return

        val latitude = location.latitude ?: return
        val longitude = location.longitude ?: return
        val next = planner.next(
            now = clock.instant(),
            zone = location.resolvedZone,
            times = prayerProviderFactory.providerFor(latitude, longitude),
            enabledWindows = reminders.windows,
        ) ?: return

        val intent = Intent(appContext, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_WINDOW, next.window.id)
            putExtra(EXTRA_AT_EPOCH_MS, next.at.toEpochMilli())
        }
        val pending = PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.at.toEpochMilli(), pending)
    }

    fun cancel() {
        val pending = PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE,
            Intent(appContext, ReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        alarmManager.cancel(pending)
        pending.cancel()
    }

    companion object {
        const val REQUEST_CODE = 4101
        const val EXTRA_WINDOW = "window_id"
        const val EXTRA_AT_EPOCH_MS = "at_epoch_ms"
    }
}
