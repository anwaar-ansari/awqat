package com.adhkar.app.ui.settings

import android.content.Context
import android.location.LocationManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.prayer.PrayerProviderFactory
import com.adhkar.app.core.settings.LocationMode
import com.adhkar.app.core.settings.LocationPref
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
    val methodLabel: String = "Muslim World League · Shafi Asr",
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val prayerProviderFactory: PrayerProviderFactory,
    private val clock: Clock,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.locationFlow.collect { rebuild(it) }
        }
    }

    fun setCity(city: com.adhkar.app.core.prayer.City) {
        viewModelScope.launch { settingsRepository.setCity(city) }
    }

    fun clearLocation() {
        viewModelScope.launch { settingsRepository.clearLocation() }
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
        }
    }

    private fun rebuild(location: LocationPref) {
        if (!location.isUsable || location.latitude == null || location.longitude == null) {
            _state.update {
                it.copy(
                    locationLabel = null,
                    isDeviceMode = location.mode == LocationMode.DEVICE,
                    times = emptyList(),
                )
            }
            return
        }

        val zone = location.resolvedZone
        val times = prayerProviderFactory
            .providerFor(location.latitude, location.longitude)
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
