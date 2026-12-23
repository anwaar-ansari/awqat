package com.adhkar.app.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarGridTest {

    @Test
    fun `grid always has 42 consecutive dates starting on Monday`() {
        listOf(YearMonth.of(2026, 12), YearMonth.of(2026, 2), YearMonth.of(2028, 2), YearMonth.of(2026, 6)).forEach { month ->
            val cells = CalendarGrid.monthCells(month)
            assertEquals(42, cells.size)
            assertEquals(DayOfWeek.MONDAY, cells.first().dayOfWeek)
            cells.zipWithNext { a, b -> assertEquals(a.plusDays(1), b) }
            assertTrue(cells.containsAll((1..month.lengthOfMonth()).map { month.atDay(it) }))
        }
    }

    @Test
    fun `a month starting on Monday begins at day 1`() {
        // June 2026 starts on a Monday.
        val cells = CalendarGrid.monthCells(YearMonth.of(2026, 6))
        assertEquals(LocalDate.of(2026, 6, 1), cells.first())
    }

    @Test
    fun `a month starting on Sunday is padded by six leading days`() {
        // November 2026 starts on a Sunday.
        val cells = CalendarGrid.monthCells(YearMonth.of(2026, 11))
        assertEquals(LocalDate.of(2026, 10, 26), cells.first())
        assertEquals(LocalDate.of(2026, 11, 1), cells[6])
    }

    @Test
    fun `alternate first day of week is respected`() {
        val cells = CalendarGrid.monthCells(YearMonth.of(2026, 6), firstDayOfWeek = DayOfWeek.SUNDAY)
        assertEquals(DayOfWeek.SUNDAY, cells.first().dayOfWeek)
        assertEquals(LocalDate.of(2026, 5, 31), cells.first())
    }
}
