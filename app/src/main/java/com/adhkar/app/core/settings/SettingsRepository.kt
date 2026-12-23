package com.adhkar.app.core.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.prayer.AsrMadhab
import com.adhkar.app.core.prayer.CalculationPref
import com.adhkar.app.core.prayer.City
import com.adhkar.app.core.prayer.PrayerCalculation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.time.ZoneId

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

enum class LocationMode { CITY, DEVICE }

/** Essential = short curated set for beginners; Full = every entry in the window. */
enum class ReadingMode { ESSENTIAL, FULL }

/**
 * Gentle reminders: a single quiet notification when a window begins.
 * Master switch plus per-window switches; default off until the user opts in.
 */
data class RemindersPref(
    val enabled: Boolean = false,
    val windows: Set<AdhkarWindow> = AdhkarWindow.timelineOrder.toSet(),
) {
    fun isOn(window: AdhkarWindow): Boolean = enabled && window in windows
}

/** What the reader shows alongside the Arabic. */
data class DisplayPrefs(
    val showTransliteration: Boolean = true,
    val showTranslation: Boolean = true,
)

/**
 * Resolved location preference. [isUsable] means prayer times can be
 * computed; the UI shows a "choose a city" state until then.
 */
data class LocationPref(
    val mode: LocationMode,
    val cityName: String?,
    val latitude: Double?,
    val longitude: Double?,
    val zoneId: String?,
) {
    val isUsable: Boolean
        get() = latitude != null && longitude != null &&
            (mode == LocationMode.DEVICE || zoneId != null)

    val resolvedZone: ZoneId
        get() = if (mode == LocationMode.DEVICE) {
            ZoneId.systemDefault()
        } else {
            zoneId?.let { ZoneId.of(it) } ?: ZoneId.systemDefault()
        }
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val MODE = stringPreferencesKey("location_mode")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val ZONE_ID = stringPreferencesKey("zone_id")

        val READING_MODE = stringPreferencesKey("reading_mode")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDERS_WINDOWS = stringPreferencesKey("reminders_windows")
        val SHOW_TRANSLITERATION = booleanPreferencesKey("show_transliteration")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val MASJID_MODE = booleanPreferencesKey("masjid_mode")
        val FAMILY_MODE = booleanPreferencesKey("family_mode")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_MADHAB = stringPreferencesKey("asr_madhab")
    }

    private val prefsFlow: Flow<androidx.datastore.preferences.core.Preferences> =
        context.settingsDataStore.data.catch { emit(emptyPreferences()) }

    val locationFlow: Flow<LocationPref> = prefsFlow.map { prefs ->
        LocationPref(
            mode = if (prefs[Keys.MODE] == LocationMode.DEVICE.name) {
                LocationMode.DEVICE
            } else {
                LocationMode.CITY
            },
            cityName = prefs[Keys.CITY_NAME],
            latitude = prefs[Keys.LATITUDE],
            longitude = prefs[Keys.LONGITUDE],
            zoneId = prefs[Keys.ZONE_ID],
        )
    }

    val readingModeFlow: Flow<ReadingMode> = prefsFlow.map { prefs ->
        if (prefs[Keys.READING_MODE] == ReadingMode.FULL.name) ReadingMode.FULL else ReadingMode.ESSENTIAL
    }

    val displayPrefsFlow: Flow<DisplayPrefs> = prefsFlow.map { prefs ->
        DisplayPrefs(
            showTransliteration = prefs[Keys.SHOW_TRANSLITERATION] ?: true,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
        )
    }

    /** Prayer time calculation method and Asr convention. */
    val calculationFlow: Flow<CalculationPref> = prefsFlow.map { prefs ->
        CalculationPref(
            method = PrayerCalculation.fromId(prefs[Keys.CALC_METHOD]),
            madhab = AsrMadhab.fromId(prefs[Keys.ASR_MADHAB]),
        )
    }

    /** Masjid (silent) mode: audio and reminders stay quiet while on. */
    val masjidModeFlow: Flow<Boolean> = prefsFlow.map { it[Keys.MASJID_MODE] ?: false }

    /** Family mode (children): Essential duas, large text, no technical footers. */
    val familyModeFlow: Flow<Boolean> = prefsFlow.map { it[Keys.FAMILY_MODE] ?: false }

    val remindersFlow: Flow<RemindersPref> = prefsFlow.map { prefs ->
        val stored = prefs[Keys.REMINDERS_WINDOWS]
        val windows = if (stored == null) {
            AdhkarWindow.timelineOrder.toSet()
        } else {
            stored.split(',')
                .mapNotNull { AdhkarWindow.fromId(it.trim()) }
                .toSet()
        }
        RemindersPref(
            enabled = prefs[Keys.REMINDERS_ENABLED] ?: false,
            windows = windows,
        )
    }

    suspend fun setCity(city: City) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.MODE] = LocationMode.CITY.name
            prefs[Keys.CITY_NAME] = city.name
            prefs[Keys.LATITUDE] = city.latitude
            prefs[Keys.LONGITUDE] = city.longitude
            prefs[Keys.ZONE_ID] = city.zoneId
        }
    }

    suspend fun setDeviceLocation(latitude: Double, longitude: Double) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.MODE] = LocationMode.DEVICE.name
            prefs.remove(Keys.CITY_NAME)
            prefs[Keys.LATITUDE] = latitude
            prefs[Keys.LONGITUDE] = longitude
        }
    }

    /** Back to "no location chosen yet". */
    suspend fun clearLocation() {
        context.settingsDataStore.edit { prefs ->
            prefs.remove(Keys.MODE)
            prefs.remove(Keys.CITY_NAME)
            prefs.remove(Keys.LATITUDE)
            prefs.remove(Keys.LONGITUDE)
            prefs.remove(Keys.ZONE_ID)
        }
    }

    suspend fun setReadingMode(mode: ReadingMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.READING_MODE] = mode.name
        }
    }

    suspend fun setShowTransliteration(show: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SHOW_TRANSLITERATION] = show
        }
    }

    suspend fun setShowTranslation(show: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SHOW_TRANSLATION] = show
        }
    }

    suspend fun setMasjidMode(on: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.MASJID_MODE] = on
        }
    }

    suspend fun setFamilyMode(on: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.FAMILY_MODE] = on
        }
    }

    suspend fun setCalculationMethod(method: PrayerCalculation) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CALC_METHOD] = method.id
        }
    }

    suspend fun setAsrMadhab(madhab: AsrMadhab) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ASR_MADHAB] = madhab.id
        }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.REMINDERS_ENABLED] = enabled
        }
    }

    suspend fun setReminderWindow(window: AdhkarWindow, enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            val stored = prefs[Keys.REMINDERS_WINDOWS]
            val current = if (stored == null) {
                AdhkarWindow.timelineOrder.toSet()
            } else {
                stored.split(',').mapNotNull { AdhkarWindow.fromId(it.trim()) }.toSet()
            }
            val updated = if (enabled) current + window else current - window
            prefs[Keys.REMINDERS_WINDOWS] = updated.joinToString(",") { it.id }
        }
    }
}
