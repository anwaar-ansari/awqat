package com.adhkar.app.core.path

import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow

/**
 * Builds the 30-day beginner path (one new dua a day) from the imported
 * entries. Editorial rule, no text touched:
 *  1. the Essential picks first, in timeline order (window order, then
 *     reading order), so the first days cover every part of the day;
 *  2. then the remaining timeline entries in reading order;
 *  3. if the timeline has fewer than 30 entries, remaining reviewed entries
 *     fill the end.
 * Pure and deterministic, so the path is unit-testable.
 */
object PathPlanner {

    const val PATH_LENGTH = 30

    fun plan(entries: List<AdhkarEntry>): List<AdhkarEntry> {
        val timeline = entries.filter { it.window in AdhkarWindow.timelineOrder }
        val windowRank = AdhkarWindow.timelineOrder.withIndex().associate { it.value to it.index }

        val essentials = timeline
            .filter { it.essential }
            .sortedWith(compareBy({ windowRank[it.window] ?: Int.MAX_VALUE }, { it.sortOrder }))
        val rest = timeline
            .filterNot { it.essential }
            .sortedWith(compareBy({ windowRank[it.window] ?: Int.MAX_VALUE }, { it.sortOrder }))
        val filler = entries
            .filter { it.window !in AdhkarWindow.timelineOrder }
            .sortedBy { it.sortOrder }

        return (essentials + rest + filler)
            .distinctBy { it.id }
            .take(PATH_LENGTH)
    }
}
