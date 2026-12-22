package com.adhkar.app.core.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adhkar.app.AdhkarApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Re-arms the reminder alarm when the clock, timezone or boot state changes
 * (reboot clears alarms). The alarm itself is closed after each fire, so
 * only system events need this safety net.
 */
class ReminderRescheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? AdhkarApplication ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.reminderScheduler.reschedule()
            } finally {
                pending.finish()
            }
        }
    }
}
