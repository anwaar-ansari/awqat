package com.adhkar.app.core.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** Pure helpers for the private progress calendar. */
object CalendarGrid {

    /**
     * Six weeks (42 dates) covering [month], padded with neighbouring months
     * so every week row has seven cells. Weeks start on [firstDayOfWeek]
     * (Monday by default).
     */
    fun monthCells(month: YearMonth, firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY): List<LocalDate> {
        val first = month.atDay(1)
        val offset = (first.dayOfWeek.value - firstDayOfWeek.value + 7) % 7
        val start = first.minusDays(offset.toLong())
        return (0 until 42).map { start.plusDays(it.toLong()) }
    }
}
