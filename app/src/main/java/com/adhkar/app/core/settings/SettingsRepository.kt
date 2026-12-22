package com.adhkar.app.core.settings

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.adhkar.app.core.prayer.City
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.time.ZoneId

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

enum class LocationMode { CITY, DEVICE }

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
    }

    val locationFlow: Flow<LocationPref> = context.settingsDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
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
}
