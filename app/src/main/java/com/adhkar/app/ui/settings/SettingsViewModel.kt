package com.adhkar.app.ui.settings

import android.content.Context
import android.location.LocationManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.prayer.AsrMadhab
import com.adhkar.app.core.prayer.CalculationPref
import com.adhkar.app.core.prayer.PrayerCalculation
import com.adhkar.app.core.prayer.PrayerProviderFactory
import com.adhkar.app.core.reminders.ReminderScheduler
import com.adhkar.app.core.settings.DisplayPrefs
import com.adhkar.app.core.settings.LocationMode
import com.adhkar.app.core.settings.LocationPref
import com.adhkar.app.core.settings.ReadingMode
import com.adhkar.app.core.settings.RemindersPref
import com.adhkar.app.core.settings.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class SettingsUiState(
    val locationLabel: String? = null,
    val isDeviceMode: Boolean = false,
    val times: List<Pair<String, String>> = emptyList(),
    val readingMode: ReadingMode = ReadingMode.ESSENTIAL,
    val reminders: RemindersPref = RemindersPref(),
    val display: DisplayPrefs = DisplayPrefs(),
    val familyMode: Boolean = false,
    val calculation: CalculationPref = CalculationPref(),
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val prayerProviderFactory: PrayerProviderFactory,
    private val reminderScheduler: ReminderScheduler,
    private val clock: Clock,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private var currentCalculation = CalculationPref()
    private var lastLocation: LocationPref? = null
    private var lastMode: ReadingMode = ReadingMode.ESSENTIAL
    private var lastReminders: RemindersPref = RemindersPref()
    private var lastDisplay: DisplayPrefs = DisplayPrefs()
    private var lastFamily: Boolean = false

    init {
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(
                settingsRepository.locationFlow,
                settingsRepository.readingModeFlow,
                settingsRepository.remindersFlow,
                settingsRepository.displayPrefsFlow,
                settingsRepository.familyModeFlow,
            ) { location, mode, reminders, display, family ->
                SettingsBundle(location, mode, reminders, display, family)
            }.collect { bundle ->
                rebuild(bundle.location, bundle.mode, bundle.reminders, bundle.display, bundle.familyMode)
            }
        }
        viewModelScope.launch {
            settingsRepository.calculationFlow.collect { calc ->
                currentCalculation = calc
                val location = lastLocation
                if (location != null) {
                    rebuild(location, lastMode, lastReminders, lastDisplay, lastFamily)
                } else {
                    _state.update { it.copy(calculation = calc) }
                }
            }
        }
    }

    private data class SettingsBundle(
        val location: LocationPref,
        val mode: ReadingMode,
        val reminders: RemindersPref,
        val display: DisplayPrefs,
        val familyMode: Boolean,
    )

    fun setFamilyMode(on: Boolean) {
        viewModelScope.launch { settingsRepository.setFamilyMode(on) }
    }

    fun setReadingMode(mode: ReadingMode) {
        viewModelScope.launch { settingsRepository.setReadingMode(mode) }
    }

    fun setCalculationMethod(method: PrayerCalculation) {
        viewModelScope.launch {
            settingsRepository.setCalculationMethod(method)
            reminderScheduler.reschedule()
        }
    }

    fun setAsrMadhab(madhab: AsrMadhab) {
        viewModelScope.launch {
            settingsRepository.setAsrMadhab(madhab)
            reminderScheduler.reschedule()
        }
    }

    fun setShowTransliteration(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowTransliteration(show) }
    }

    fun setShowTranslation(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowTranslation(show) }
    }

    fun setCity(city: com.adhkar.app.core.prayer.City) {
        viewModelScope.launch {
            settingsRepository.setCity(city)
            reminderScheduler.reschedule()
        }
    }

    fun clearLocation() {
        viewModelScope.launch {
            settingsRepository.clearLocation()
            reminderScheduler.reschedule()
        }
    }

    /** Called after the coarse-location permission is granted. */
    fun useDeviceLocation(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val location = runCatching {
                val lm = context.getSystemService(LocationManager::class.java)
                    ?: return@launch
                lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
            }.getOrNull() ?: return@launch
            settingsRepository.setDeviceLocation(location.latitude, location.longitude)
            reminderScheduler.reschedule()
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRemindersEnabled(enabled)
            reminderScheduler.reschedule()
        }
    }

    fun setReminderWindow(window: AdhkarWindow, enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setReminderWindow(window, enabled)
            reminderScheduler.reschedule()
        }
    }

    private fun rebuild(
        location: LocationPref,
        mode: ReadingMode,
        reminders: RemindersPref,
        display: DisplayPrefs,
        familyMode: Boolean,
    ) {
        lastLocation = location
        lastMode = mode
        lastReminders = reminders
        lastDisplay = display
        lastFamily = familyMode

        if (!location.isUsable || location.latitude == null || location.longitude == null) {
            _state.update {
                it.copy(
                    locationLabel = null,
                    isDeviceMode = location.mode == LocationMode.DEVICE,
                    times = emptyList(),
                    readingMode = mode,
                    reminders = reminders,
                    display = display,
                    familyMode = familyMode,
                    calculation = currentCalculation,
                )
            }
            return
        }

        val zone = location.resolvedZone
        val times = prayerProviderFactory
            .providerFor(location.latitude, location.longitude, currentCalculation)
            .timesFor(LocalDate.now(zone), zone)
        val formatter = DateTimeFormatter.ofPattern("HH:mm").withZone(zone)

        _state.update {
            it.copy(
                locationLabel = if (location.mode == LocationMode.DEVICE) {
                    "Device location"
                } else {
                    location.cityName
                },
                isDeviceMode = location.mode == LocationMode.DEVICE,
                readingMode = mode,
                reminders = reminders,
                display = display,
                familyMode = familyMode,
                calculation = currentCalculation,
                times = listOf(
                    "Fajr" to formatter.format(times.fajr),
                    "Sunrise" to formatter.format(times.sunrise),
                    "Dhuhr" to formatter.format(times.dhuhr),
                    "Asr" to formatter.format(times.asr),
                    "Maghrib" to formatter.format(times.maghrib),
                    "Isha" to formatter.format(times.isha),
                ),
            )
        }
    }
}
