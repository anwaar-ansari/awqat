package com.adhkar.app.core.situational

import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow

/** The situational and seasonal sets reachable from the timeline's floating button. */
enum class SituationalSet(val id: String, val title: String, val subtitle: String) {
    TRAVEL("travel", "Travel", "Setting out, arriving, and the journey home"),
    RAIN("rain", "Rain & weather", "Wind, thunder, rain and the new moon"),
    ILLNESS("illness", "Illness", "Pain, visiting the sick and hardship"),
    ANXIETY("anxiety", "Anxiety & hardship", "Worry, grief, fear and difficulty"),
    EXAMS("exams", "Exams & decisions", "Seeking guidance (istikharah) and steadiness under worry"),
    TWO_MINUTES("two_minutes", "I have 2 minutes", "The shortest duas for the window you are in"),
    RAMADAN("ramadan", "Ramadan", "Suhoor, fasting, iftar and night prayer"),
    FRIDAY("friday", "Friday", "Salawat on the Prophet (peace be upon him)"),
    DHUL_HIJJAH("dhul_hijjah", "Dhul Hijjah", "Arafah, the sacrifice and the talbiyah"),
    HAJJ_UMRAH("hajj_umrah", "Hajj & Umrah", "From arrival to Safa and Marwah"),
    NO_SALAH("no_salah", "A day without salah", "Begin again with seeking forgiveness");

    companion object {
        fun fromId(id: String): SituationalSet? = entries.firstOrNull { it.id == id }
    }
}

data class SituationalSection(
    val title: String,
    val note: String? = null,
    val entries: List<AdhkarEntry>,
)

/**
 * Pure selection of existing seed entries for each situational/seasonal set.
 * Entries are only grouped and ordered (by dataset order); no text is
 * written, merged or altered here. Sets are assembled from the categories
 * the importer assigned.
 */
object SituationalPlanner {

    /** Dataset entry ids for the Dhul Hijjah set: Arafah, sacrifice, talbiyah. */
    private val DHUL_HIJJAH_IDS = setOf("entry-000237", "entry-000246", "entry-000233")

    fun sectionsFor(
        set: SituationalSet,
        entries: List<AdhkarEntry>,
        currentWindow: AdhkarWindow? = null,
        essentialOnly: Boolean = false,
    ): List<SituationalSection> {
        fun byCategory(vararg categories: String): List<AdhkarEntry> =
            entries.filter { it.category in categories }.sortedBy { it.sortOrder }

        val sections: List<SituationalSection> = when (set) {
            SituationalSet.TRAVEL -> listOf(
                SituationalSection("Travel", null, byCategory("TRAVEL")),
            )
            SituationalSet.RAIN -> listOf(
                SituationalSection("Wind, thunder, rain & the new moon", null, byCategory("WEATHER_NATURE")),
            )
            SituationalSet.ILLNESS -> listOf(
                SituationalSection("Illness & hardship", null, byCategory("ILLNESS_HARDSHIP")),
            )
            SituationalSet.ANXIETY -> listOf(
                SituationalSection("Worry, grief, fear & difficulty", null, byCategory("ANXIETY_HARDSHIP")),
            )
            SituationalSet.EXAMS -> listOf(
                SituationalSection(
                    "Seeking guidance — Istikharah",
                    "When a decision is in front of you.",
                    byCategory("DECISIONS"),
                ),
                SituationalSection(
                    "Steadiness under worry",
                    null,
                    byCategory("ANXIETY_HARDSHIP"),
                ),
            )
            SituationalSet.TWO_MINUTES -> {
                if (currentWindow == null) {
                    emptyList()
                } else {
                    val pool = entries
                        .filter { it.window == currentWindow && (!essentialOnly || it.essential) }
                    val shortest = pool
                        .sortedWith(compareBy({ it.arabic.length + it.translation.length }, { it.sortOrder }))
                        .take(3)
                        .sortedBy { it.sortOrder }
                    listOf(
                        SituationalSection(
                            "Short set · ${currentWindow.label}",
                            "The shortest duas for the window you are in, in reading order.",
                            shortest,
                        ),
                    )
                }
            }
            SituationalSet.RAMADAN -> listOf(
                SituationalSection("Suhoor", null, byCategory("BEFORE_EATING")),
                SituationalSection("While fasting & iftar", null, byCategory("RAMADAN_FASTING")),
                SituationalSection("Night prayer & witr", null, byCategory("WITR")),
            )
            SituationalSet.FRIDAY -> listOf(
                SituationalSection("Salawat on the Prophet (peace be upon him)", null, byCategory("SALAWAT")),
                SituationalSection(
                    "A note on Friday",
                    "Surah al-Kahf is Quran and is not part of the bundled Hisn al-Muslim duas, " +
                        "so its text is not included here. Read it from your mushaf.",
                    emptyList(),
                ),
                SituationalSection(
                    "Hour of acceptance",
                    "The bundled dataset has no specific entry for the hour of acceptance. " +
                        "Your own duas — and your private duas list — are the place to turn.",
                    emptyList(),
                ),
            )
            SituationalSet.DHUL_HIJJAH -> listOf(
                SituationalSection(
                    "Arafah, the sacrifice & the talbiyah",
                    null,
                    entries.filter { it.id in DHUL_HIJJAH_IDS }.sortedBy { it.sortOrder },
                ),
            )
            SituationalSet.HAJJ_UMRAH -> listOf(
                SituationalSection("Hajj & Umrah", "In the collection's reading order.", byCategory("HAJJ_UMRAH")),
            )
            SituationalSet.NO_SALAH -> listOf(
                SituationalSection(
                    "Turn back with forgiveness",
                    "If a prayer passed you by, begin again with seeking forgiveness.",
                    byCategory("ISTIGHFAR"),
                ),
            )
        }
        return sections.filter { it.entries.isNotEmpty() || it.note != null }
    }
}
