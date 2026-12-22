package com.adhkar.app.core.model

/**
 * The daily adhkar timeline. Windows are anchored to prayer times (see
 * core/timeline/WindowEngine), never to fixed clock times.
 *
 * [NONE] holds situational and seasonal entries (travel, rain, illness,
 * Ramadan, Hajj...) that are reachable through the floating button set
 * rather than the day timeline.
 */
enum class AdhkarWindow(val id: String, val label: String) {
    WAKING("waking", "Waking"),
    NIGHT_LAST_THIRD("night_last_third", "Last third of night"),
    FAJR_MORNING("fajr_morning", "Fajr and morning"),
    DUHA_DAYWORK("duha_daywork", "Duha, leaving home, travel, work"),
    DHUHR_MEALS("dhuhr_meals", "Dhuhr and meals"),
    ASR_EVENING("asr_evening", "Asr and evening"),
    MAGHRIB_HOME("maghrib_home", "Maghrib, home and children"),
    ISHA_SLEEP("isha_sleep", "Isha, witr and sleep"),
    NONE("none", "Situational");

    companion object {
        /** Display order of the timeline, from waking to sleep. */
        val timelineOrder: List<AdhkarWindow> = listOf(
            WAKING,
            NIGHT_LAST_THIRD,
            FAJR_MORNING,
            DUHA_DAYWORK,
            DHUHR_MEALS,
            ASR_EVENING,
            MAGHRIB_HOME,
            ISHA_SLEEP,
        )

        fun fromId(id: String): AdhkarWindow? = entries.firstOrNull { it.id == id }
    }
}
