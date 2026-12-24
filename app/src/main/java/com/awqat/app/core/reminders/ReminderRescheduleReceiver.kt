package com.awqat.app.core.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.awqat.app.AwqatApplication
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
        // Only react to the system broadcasts we registered for (an explicit
        // action check avoids handling spoofed or unrelated intents).
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }
        val app = context.applicationContext as? AwqatApplication ?: return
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
