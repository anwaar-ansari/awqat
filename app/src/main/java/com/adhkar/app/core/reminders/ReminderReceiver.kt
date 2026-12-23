package com.adhkar.app.core.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adhkar.app.AdhkarApplication
import com.adhkar.app.core.model.AdhkarWindow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Fired by the AlarmManager alarm for a window start. Shows one quiet
 * notification (if that window is still enabled and the alarm is fresh),
 * then schedules the next enabled window.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? AdhkarApplication ?: return
        val window = AdhkarWindow.fromId(intent.getStringExtra(ReminderScheduler.EXTRA_WINDOW) ?: "")
            ?: return
        val scheduledAt = intent.getLongExtra(ReminderScheduler.EXTRA_AT_EPOCH_MS, 0L)
        val pending = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val container = app.container
                val reminders = container.settingsRepository.remindersFlow.first()
                val masjidMode = container.settingsRepository.masjidModeFlow.first()
                val fresh = scheduledAt == 0L || abs(System.currentTimeMillis() - scheduledAt) <= MAX_LATENESS_MS
                if (!masjidMode && reminders.isOn(window) && fresh) {
                    ReminderNotifications.showReminder(context, window)
                }
                if (!masjidMode) {
                    container.reminderScheduler.reschedule()
                }
            } finally {
                pending.finish()
            }
        }
    }

    private companion object {
        /** Skip notifications for alarms that arrive very late (e.g. after a long doze). */
        const val MAX_LATENESS_MS = 45 * 60_000L
    }
}
