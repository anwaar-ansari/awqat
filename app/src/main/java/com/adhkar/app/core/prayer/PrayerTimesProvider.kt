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

/** Creates [TimesProvider]s for a chosen location. */
class PrayerProviderFactory {
    fun providerFor(latitude: Double, longitude: Double): TimesProvider =
        AdhanPrayerTimesProvider(latitude, longitude)
}

/**
 * On-device prayer times via the Adhan Kotlin library (no network).
 * Defaults: Muslim World League, Shafi Asr, middle-of-the-night rule for
 * high latitudes. Method/Asr selection becomes a setting in a later phase.
 */
class AdhanPrayerTimesProvider(
    latitude: Double,
    longitude: Double,
) : TimesProvider {

    private val coordinates = Coordinates(latitude, longitude)

    private val parameters: CalculationParameters =
        CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters.copy(
            madhab = Madhab.SHAFI,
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
