package com.adhkar.app.core.prayer

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.CalculationParameters
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.HighLatitudeRule
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Prayer times for one local date, as absolute instants. */
data class DayPrayerTimes(
    val fajr: Instant,
    val sunrise: Instant,
    val dhuhr: Instant,
    val asr: Instant,
    val maghrib: Instant,
    val isha: Instant,
    /** False when the calculation degenerates (extreme latitude etc.);
     * callers should fall back and mark the timeline as estimated. */
    val valid: Boolean = true,
)

/** Supplies day prayer times. Implementations must be cheap and pure. */
fun interface TimesProvider {
    fun timesFor(date: LocalDate, zone: ZoneId): DayPrayerTimes
}

/** Calculation conventions offered in Settings (each maps to Adhan's method). */
enum class PrayerCalculation(val id: String, val label: String) {
    MWL("mwl", "Muslim World League"),
    EGYPTIAN("egyptian", "Egyptian General Authority"),
    KARACHI("karachi", "University of Islamic Sciences, Karachi"),
    UMM_AL_QURA("umm_al_qura", "Umm al-Qura (Makkah)"),
    DUBAI("dubai", "Dubai"),
    QATAR("qatar", "Qatar"),
    KUWAIT("kuwait", "Kuwait"),
    SINGAPORE("singapore", "Singapore"),
    NORTH_AMERICA("isna", "ISNA (North America)"),
    MOON_SIGHTING("moonsighting", "Moonsighting Committee"),
    TURKEY("turkey", "Diyanet (Türkiye)");

    val adhanMethod: CalculationMethod
        get() = when (this) {
            MWL -> CalculationMethod.MUSLIM_WORLD_LEAGUE
            EGYPTIAN -> CalculationMethod.EGYPTIAN
            KARACHI -> CalculationMethod.KARACHI
            UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA
            DUBAI -> CalculationMethod.DUBAI
            QATAR -> CalculationMethod.QATAR
            KUWAIT -> CalculationMethod.KUWAIT
            SINGAPORE -> CalculationMethod.SINGAPORE
            NORTH_AMERICA -> CalculationMethod.NORTH_AMERICA
            MOON_SIGHTING -> CalculationMethod.MOON_SIGHTING_COMMITTEE
            TURKEY -> CalculationMethod.TURKEY
        }

    companion object {
        fun fromId(id: String?): PrayerCalculation = entries.firstOrNull { it.id == id } ?: MWL
    }
}

/** Asr time convention: the majority (Shafi, Maliki, Hanbali) or Hanafi. */
enum class AsrMadhab(val id: String, val label: String) {
    SHAFI("shafi", "Standard (Shafi, Maliki, Hanbali)"),
    HANAFI("hanafi", "Hanafi");

    val adhanMadhab: Madhab
        get() = if (this == HANAFI) Madhab.HANAFI else Madhab.SHAFI

    companion object {
        fun fromId(id: String?): AsrMadhab = entries.firstOrNull { it.id == id } ?: SHAFI
    }
}

data class CalculationPref(
    val method: PrayerCalculation = PrayerCalculation.MWL,
    val madhab: AsrMadhab = AsrMadhab.SHAFI,
)

/** Creates [TimesProvider]s for a chosen location. */
class PrayerProviderFactory {
    @Volatile
    private var calculation: CalculationPref = CalculationPref()

    /** Called by the settings flow collector whenever calculation prefs change. */
    fun updateCalculation(pref: CalculationPref) {
        calculation = pref
    }

    fun providerFor(latitude: Double, longitude: Double): TimesProvider =
        AdhanPrayerTimesProvider(latitude, longitude, calculation)

    fun providerFor(latitude: Double, longitude: Double, pref: CalculationPref): TimesProvider =
        AdhanPrayerTimesProvider(latitude, longitude, pref)
}

/**
 * On-device prayer times via the Adhan Kotlin library (no network).
 * Defaults: Muslim World League, Shafi Asr, middle-of-the-night rule for
 * high latitudes. Method and Asr convention are selectable in Settings.
 */
class AdhanPrayerTimesProvider(
    latitude: Double,
    longitude: Double,
    calculation: CalculationPref = CalculationPref(),
) : TimesProvider {

    private val coordinates = Coordinates(latitude, longitude)

    private val parameters: CalculationParameters =
        calculation.method.adhanMethod.parameters.copy(
            madhab = calculation.madhab.adhanMadhab,
            highLatitudeRule = HighLatitudeRule.MIDDLE_OF_THE_NIGHT,
        )

    override fun timesFor(date: LocalDate, zone: ZoneId): DayPrayerTimes {
        val times = PrayerTimes(
            coordinates,
            DateComponents(date.year, date.monthValue, date.dayOfMonth),
            parameters,
        )
        return DayPrayerTimes(
            fajr = times.fajr.toJavaInstant(),
            sunrise = times.sunrise.toJavaInstant(),
            dhuhr = times.dhuhr.toJavaInstant(),
            asr = times.asr.toJavaInstant(),
            maghrib = times.maghrib.toJavaInstant(),
            isha = times.isha.toJavaInstant(),
            valid = timesAreOrdered(times),
        )
    }

    private fun timesAreOrdered(t: PrayerTimes): Boolean =
        t.fajr < t.sunrise &&
            t.sunrise < t.dhuhr &&
            t.dhuhr < t.asr &&
            t.asr < t.maghrib &&
            t.maghrib < t.isha

    private fun kotlin.time.Instant.toJavaInstant(): Instant =
        Instant.ofEpochMilli(toEpochMilliseconds())
}
