package com.adhkar.app

import android.content.Context
import androidx.room.Room
import com.adhkar.app.core.audio.AudioController
import com.adhkar.app.core.db.AdhkarDatabase
import com.adhkar.app.core.db.seed.SeedLoader
import com.adhkar.app.core.prayer.PrayerProviderFactory
import com.adhkar.app.core.reminders.ReminderPlanner
import com.adhkar.app.core.reminders.ReminderScheduler
import com.adhkar.app.core.settings.SettingsRepository
import com.adhkar.app.core.timeline.WindowEngine
import com.adhkar.app.data.AdhkarRepository
import com.adhkar.app.data.PathProgressRepository
import com.adhkar.app.data.PrivateDuaRepository
import com.adhkar.app.data.ProgressRepository
import com.adhkar.app.data.RoutineRepository
import com.adhkar.app.data.SourcesRepository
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

    val database: AdhkarDatabase =
        Room.databaseBuilder(context, AdhkarDatabase::class.java, AdhkarDatabase.NAME)
            .addMigrations(
                AdhkarDatabase.MIGRATION_1_2,
                AdhkarDatabase.MIGRATION_2_3,
                AdhkarDatabase.MIGRATION_3_4,
                AdhkarDatabase.MIGRATION_4_5,
                AdhkarDatabase.MIGRATION_5_6,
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
    val adhkarRepository = AdhkarRepository(database.adhkarDao(), database.favoriteDao(), includeUnverified)
    val routineRepository = RoutineRepository(database.routineDao(), includeUnverified)
    val pathProgressRepository = PathProgressRepository(database.pathProgressDao())
    val privateDuaRepository = PrivateDuaRepository(database.privateDuaDao())
    val progressRepository = ProgressRepository(database.completionDao())
    val sourcesRepository = SourcesRepository(context)
    val audioController = AudioController(context.applicationContext)
}
