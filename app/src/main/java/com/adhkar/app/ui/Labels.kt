package com.adhkar.app.ui

import com.adhkar.app.core.model.AdhkarWindow

/** Compact window name for chips and list rows. */
fun shortWindowLabel(window: AdhkarWindow): String = when (window) {
    AdhkarWindow.WAKING -> "Waking"
    AdhkarWindow.NIGHT_LAST_THIRD -> "Last third"
    AdhkarWindow.FAJR_MORNING -> "Fajr & morning"
    AdhkarWindow.DUHA_DAYWORK -> "Duha & day"
    AdhkarWindow.DHUHR_MEALS -> "Dhuhr & meals"
    AdhkarWindow.ASR_EVENING -> "Asr & evening"
    AdhkarWindow.MAGHRIB_HOME -> "Maghrib & home"
    AdhkarWindow.ISHA_SLEEP -> "Isha & sleep"
    AdhkarWindow.NONE -> "Other"
}

/** "LEAVING_HOME" or "when-forgotten" -> "Leaving home" / "When forgotten". */
fun humanizeLabel(raw: String): String =
    raw.split('_', '-')
        .filter { it.isNotBlank() }
        .joinToString(" ") { part -> part.lowercase().replaceFirstChar { it.uppercase() } }

/** 1.0 -> "1×", 0.75 -> "0.75×", 0.5 -> "0.5×". */
fun formatSpeed(speed: Float): String {
    val label = when {
        speed == speed.toInt().toFloat() -> speed.toInt().toString()
        speed == 0.75f -> "0.75"
        else -> speed.toString().trimEnd('0').trimEnd('.')
    }
    return "$label×"
}
