package com.awqat.app

import android.content.Context
import androidx.room.Room
import com.awqat.app.core.audio.AudioController
import com.awqat.app.core.db.AwqatDatabase
import com.awqat.app.core.db.seed.SeedLoader
import com.awqat.app.core.prayer.PrayerProviderFactory
import com.awqat.app.core.reminders.ReminderPlanner
import com.awqat.app.core.reminders.ReminderScheduler
import com.awqat.app.core.settings.SettingsRepository
import com.awqat.app.core.timeline.WindowEngine
import com.awqat.app.data.AwqatRepository
import com.awqat.app.data.PathProgressRepository
import com.awqat.app.data.PrivateDuaRepository
import com.awqat.app.data.ProgressRepository
import com.awqat.app.data.RoutineRepository
import com.awqat.app.data.SourcesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * Manual dependency container: no DI framework, everything explicit and
 * cheap to trace. Debug builds pass includeUnverified = true so the seed
 * pipeline is visible; release builds show only verified content.
 */
class AppContainer(context: Context) {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AwqatDatabase =
        Room.databaseBuilder(context, AwqatDatabase::class.java, AwqatDatabase.NAME)
            .addMigrations(
                AwqatDatabase.MIGRATION_1_2,
                AwqatDatabase.MIGRATION_2_3,
                AwqatDatabase.MIGRATION_3_4,
                AwqatDatabase.MIGRATION_4_5,
                AwqatDatabase.MIGRATION_5_6,
            )
            .build()

    val settingsRepository = SettingsRepository(context)
    val seedLoader = SeedLoader(context, database)

    val windowEngine = WindowEngine()
    val prayerProviderFactory = PrayerProviderFactory()
    val reminderPlanner = ReminderPlanner(windowEngine)

    init {
        // Keep the factory's calculation convention in sync with Settings.
        applicationScope.launch {
            settingsRepository.calculationFlow.collect { prayerProviderFactory.updateCalculation(it) }
        }
    }

    val reminderScheduler = ReminderScheduler(
        context.applicationContext,
        settingsRepository,
        reminderPlanner,
        prayerProviderFactory,
    )

    val includeUnverified = BuildConfig.DEBUG
    val adhkarRepository = AwqatRepository(database.adhkarDao(), database.favoriteDao(), includeUnverified)
    val routineRepository = RoutineRepository(database.routineDao(), includeUnverified)
    val pathProgressRepository = PathProgressRepository(database.pathProgressDao())
    val privateDuaRepository = PrivateDuaRepository(database.privateDuaDao())
    val progressRepository = ProgressRepository(database.completionDao())
    val sourcesRepository = SourcesRepository(context)
    val audioController = AudioController(context.applicationContext)
}
