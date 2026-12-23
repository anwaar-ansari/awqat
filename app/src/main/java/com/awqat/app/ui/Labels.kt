package com.awqat.app.ui

import com.awqat.app.core.model.AwqatWindow

/** Compact window name for chips and list rows. */
fun shortWindowLabel(window: AwqatWindow): String = when (window) {
    AwqatWindow.WAKING -> "Waking"
    AwqatWindow.NIGHT_LAST_THIRD -> "Last third"
    AwqatWindow.FAJR_MORNING -> "Fajr & morning"
    AwqatWindow.DUHA_DAYWORK -> "Duha & day"
    AwqatWindow.DHUHR_MEALS -> "Dhuhr & meals"
    AwqatWindow.ASR_EVENING -> "Asr & evening"
    AwqatWindow.MAGHRIB_HOME -> "Maghrib & home"
    AwqatWindow.ISHA_SLEEP -> "Isha & sleep"
    AwqatWindow.NONE -> "Other"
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
