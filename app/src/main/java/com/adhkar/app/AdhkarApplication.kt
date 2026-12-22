package com.adhkar.app

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.adhkar.app.core.reminders.ReminderRescheduleWorker
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class AdhkarApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.applicationScope.launch {
            container.seedLoader.ensureSeeded()
            // Re-arm the reminder alarm on every process start (no-op when reminders are off).
            container.reminderScheduler.reschedule()
        }
        scheduleDailyReminderSafetyNet()
    }

    private fun scheduleDailyReminderSafetyNet() {
        val request = PeriodicWorkRequestBuilder<ReminderRescheduleWorker>(24, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            REMINDER_SAFETY_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    private companion object {
        const val REMINDER_SAFETY_WORK = "adhkar-reminder-reschedule"
    }
}
