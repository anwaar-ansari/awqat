package com.adhkar.app.core.path

import com.adhkar.app.core.db.seed.SeedParser
import com.adhkar.app.core.db.seed.toEntity
import com.adhkar.app.core.db.toDomain
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PathPlannerTest {

    private fun entry(
        id: String,
        window: AdhkarWindow,
        essential: Boolean = false,
        sortOrder: Int = 0,
    ) = AdhkarEntry(
        id = id,
        window = window,
        category = "TEST",
        arabic = "text-$id",
        transliteration = "t",
        translation = "t",
        repeatCount = 1,
        virtueNote = "",
        source = "test",
        grading = "",
        audioPath = null,
        verified = true,
        sortOrder = sortOrder,
        essential = essential,
    )

    @Test
    fun `essentials come first in timeline window order`() {
        val entries = listOf(
            entry("sleep-ess", AdhkarWindow.ISHA_SLEEP, essential = true, sortOrder = 50),
            entry("wake-ess-b", AdhkarWindow.WAKING, essential = true, sortOrder = 5),
            entry("wake-ess-a", AdhkarWindow.WAKING, essential = true, sortOrder = 2),
            entry("duha-ess", AdhkarWindow.DUHA_DAYWORK, essential = true, sortOrder = 10),
            entry("wake-plain", AdhkarWindow.WAKING, sortOrder = 3),
        )
        val ids = PathPlanner.plan(entries).map { it.id }
        assertEquals(listOf("wake-ess-a", "wake-ess-b", "duha-ess", "sleep-ess", "wake-plain"), ids)
    }

    @Test
    fun `plan is capped at 30 unique entries`() {
        val entries = (0 until 40).map { index ->
            entry(
                id = "e$index",
                window = AdhkarWindow.timelineOrder[index % AdhkarWindow.timelineOrder.size],
                essential = index < 5,
                sortOrder = index,
            )
        }
        val plan = PathPlanner.plan(entries)
        assertEquals(PathPlanner.PATH_LENGTH, plan.size)
        assertEquals(plan.size, plan.map { it.id }.toSet().size)
        assertTrue(plan.take(5).all { it.essential })
    }

    @Test
    fun `non-timeline entries only fill in when the timeline is short`() {
        val entries = listOf(
            entry("situational", AdhkarWindow.NONE, sortOrder = 0),
            entry("wake", AdhkarWindow.WAKING, sortOrder = 1),
        )
        val ids = PathPlanner.plan(entries).map { it.id }
        assertEquals(listOf("wake", "situational"), ids)
    }

    @Test
    fun `duplicate ids are never repeated`() {
        val wake = entry("wake", AdhkarWindow.WAKING, essential = true, sortOrder = 1)
        val plan = PathPlanner.plan(listOf(wake, wake.copy(sortOrder = 2)))
        assertEquals(listOf("wake"), plan.map { it.id })
    }

    @Test
    fun `bundled seed yields a 30-day timeline-only path starting with essentials`() {
        val file = listOf(
            File("src/main/assets/seed/adhkar_seed.json"),
            File("app/src/main/assets/seed/adhkar_seed.json"),
        ).first { it.isFile }
        val entries = SeedParser.parse(file.readText()).entries.map { it.toEntity().toDomain() }

        val plan = PathPlanner.plan(entries)
        assertEquals(30, plan.size)
        assertEquals(30, plan.map { it.id }.toSet().size)
        assertTrue("all path entries live on the timeline", plan.all { it.window in AdhkarWindow.timelineOrder })
        assertEquals(entries.count { it.essential && it.window in AdhkarWindow.timelineOrder }, plan.count { it.essential })
        assertTrue("essentials lead the path", plan.take(9).all { it.essential })
    }
}
