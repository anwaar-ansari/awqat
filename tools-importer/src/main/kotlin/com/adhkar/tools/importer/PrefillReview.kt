package com.adhkar.tools.importer

import java.io.File

/**
 * One short standard morning/evening dua flagged Essential so both prayer
 * windows have a starter pick in Essential mode. The flag is copied to the
 * duplicated evening entry when the review is applied.
 */
private const val ESSENTIAL_STANDARD_ID = "entry-000091"

private val MORNING_EVENING_ID = Regex("^(entry-\\d+)(?:-(morning|evening))?$")

/**
 * Builds tools/output/review-sheet-prefilled.csv from the built seed plus
 * the cross-check data, under the owner's sign-off (2026-12-23) that every
 * imported entry is treated as verified:
 *
 *  - `verified` = true for every row;
 *  - `repeat_count` = the MIT DB `count` only where the OpenDua Arabic and the
 *    MIT text are identical after normalisation (near matches are left as-is
 *    and listed for a manual look);
 *  - the pending morning/evening chapter is split using OpenDua's own variant
 *    ids: morning -> fajr_morning/MORNING, evening -> asr_evening/EVENING,
 *    standard (recited at both times) -> fajr_morning|asr_evening with
 *    MORNING|EVENING (apply-review duplicates those rows into both windows);
 *  - one short standard dua is flagged `essential` for the Fajr/Asr windows.
 *
 * Gradings and virtue notes are left empty — the approved datasets do not
 * supply them (the MIT reference notes file is only a reading aid).
 */
fun runPrefillReview() {
    val root = projectRoot()
    val seed = buildSeedFromCatalogue(root)
    val data = loadCrossCheckData(root)
    val mit = data.mit
    val matchByKey = data.matches.associateBy { m ->
        m.od.entryId to m.od.variant.takeIf { it != "standard" }.orEmpty()
    }

    val rows = mutableListOf<List<String>>()
    val countOverrides = mutableListOf<String>()
    val nearLeft = mutableListOf<String>()
    var splitMorning = 0
    var splitEvening = 0
    var splitBoth = 0
    var essentialCount = 0

    seed.entries.forEach { e ->
        var repeat = e.repeatCount
        var windowOverride = ""
        var categoryOverride = ""

        if (e.category == "PENDING_REVIEW_SPLIT") {
            if (e.variant.isNotBlank() && e.variant != "morning" && e.variant != "evening") {
                error("Unexpected variant '${e.variant}' on morning/evening entry ${e.id}")
            }
            val m = MORNING_EVENING_ID.matchEntire(e.id)
            val baseId = m?.groupValues?.get(1) ?: e.id
            val variant = m?.groupValues?.get(2)?.ifEmpty { "" } ?: ""
            val match = matchByKey[baseId to variant]
            if (match != null) {
                val mitEntry = mit[match.mitIndex]
                if (match.identical && mitEntry.count > 1) {
                    repeat = mitEntry.count
                    countOverrides.add("${e.id} -> ${mitEntry.count} (MIT #${mitEntry.order})")
                } else if (!match.identical && match.near && mitEntry.count != e.repeatCount) {
                    nearLeft.add("${e.id}: MIT count ${mitEntry.count} (near match; left at ${e.repeatCount})")
                }
            }
            when (variant) {
                "morning" -> {
                    windowOverride = "fajr_morning"
                    categoryOverride = "MORNING"
                    splitMorning++
                }
                "evening" -> {
                    windowOverride = "asr_evening"
                    categoryOverride = "EVENING"
                    splitEvening++
                }
                else -> {
                    windowOverride = "fajr_morning|asr_evening"
                    categoryOverride = "MORNING|EVENING"
                    splitBoth++
                }
            }
        }

        val essential = e.essential || e.id == ESSENTIAL_STANDARD_ID
        if (essential) essentialCount++

        rows.add(
            listOf(
                e.id,
                e.window,
                e.category,
                e.variant,
                e.source,
                repeat.toString(),
                "true",
                essential.toString(),
                e.grading,
                e.virtueNote,
                windowOverride,
                categoryOverride,
            ),
        )
    }

    val out = File(root, "tools/output/review-sheet-prefilled.csv")
    out.parentFile.mkdirs()
    out.writeText(
        buildString {
            appendLine(ReviewCsv.HEADER.joinToString(","))
            rows.forEach { r -> appendLine(r.joinToString(",") { ReviewCsv.escape(it) }) }
        },
    )

    println("Prefilled review sheet: ${out.path} (${rows.size} rows)")
    println("Owner sign-off: verified = true for every entry.")
    println("Morning/evening split: $splitMorning morning rows -> fajr_morning, $splitEvening evening rows -> asr_evening, $splitBoth standard rows -> BOTH windows (duplicated on apply-review)")
    println("Essential picks: $essentialCount rows (includes $ESSENTIAL_STANDARD_ID for Fajr/Asr)")
    println("Repeat-count overrides from identical MIT matches (${countOverrides.size})${if (mit.isEmpty()) ":" else ":"}")
    countOverrides.forEach { println("  - $it") }
    if (nearLeft.isNotEmpty()) {
        println("Left for manual review (near match, count differs):")
        nearLeft.forEach { println("  - $it") }
    }
    println()
    println("Next: gradlew :tools-importer:run --args=\"apply-review tools/output/review-sheet-prefilled.csv\"")
}
