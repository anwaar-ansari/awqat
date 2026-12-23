package com.awqat.app.core.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.awqat.app.AwqatApplication

/**
 * Daily safety-net reschedule (fires when the alarm chain may have drifted:
 * timezone/DST changes while the app was not running, etc.).
 */
class ReminderRescheduleWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? AwqatApplication ?: return Result.success()
        app.container.reminderScheduler.reschedule()
        return Result.success()
    }
}
