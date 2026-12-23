package com.adhkar.app.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.calendar.CalendarGrid
import com.adhkar.app.core.db.CompletionEntity
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.data.AdhkarRepository
import com.adhkar.app.data.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth

data class CalendarDayUi(
    val date: LocalDate,
    val inMonth: Boolean,
    val count: Int,
    val isToday: Boolean,
)

data class CalendarUiState(
    val loading: Boolean = true,
    val month: YearMonth = YearMonth.now(),
    val days: List<CalendarDayUi> = emptyList(),
    val selectedDay: LocalDate = LocalDate.now(),
    val selectedEntries: List<AdhkarEntry> = emptyList(),
    val todayCount: Int = 0,
    val monthTotal: Int = 0,
)

/**
 * Private progress calendar: a shaded dot for each day on which at least
 * one dua was completed, and a quiet recap for today / any selected day.
 * No streaks, scores or comparisons.
 */
class CalendarViewModel(
    progressRepository: ProgressRepository,
    adhkarRepository: AdhkarRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private data class Input(
        val completions: List<CompletionEntity>,
        val entries: List<AdhkarEntry>,
        val month: YearMonth,
        val selected: LocalDate?,
    )

    private val month = MutableStateFlow(YearMonth.now(clock))
    private val selected = MutableStateFlow<LocalDate?>(null)

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                progressRepository.observeAll(),
                adhkarRepository.observeAll(),
                month,
                selected,
            ) { completions, entries, monthValue, selectedValue ->
                Input(completions, entries, monthValue, selectedValue)
            }.collect { rebuild(it) }
        }
    }

    private fun rebuild(input: Input) {
        val today = LocalDate.now(clock)
        val counts = input.completions.groupBy { it.day }.mapValues { it.value.size }
        val cells = CalendarGrid.monthCells(input.month).map { date ->
            CalendarDayUi(
                date = date,
                inMonth = YearMonth.from(date) == input.month,
                count = counts[date.toString()] ?: 0,
                isToday = date == today,
            )
        }
        val selectedDay = input.selected ?: today
        val selectedEntries = input.completions
            .filter { it.day == selectedDay.toString() }
            .sortedBy { it.completedAt }
            .mapNotNull { completion -> input.entries.firstOrNull { it.id == completion.entryId } }
        val monthTotal = input.completions.count {
            runCatching { YearMonth.from(LocalDate.parse(it.day)) }.getOrNull() == input.month
        }
        _uiState.update {
            it.copy(
                loading = false,
                month = input.month,
                days = cells,
                selectedDay = selectedDay,
                selectedEntries = selectedEntries,
                todayCount = counts[today.toString()] ?: 0,
                monthTotal = monthTotal,
            )
        }
    }

    fun previousMonth() {
        month.update { it.minusMonths(1) }
    }

    fun nextMonth() {
        month.update { it.plusMonths(1) }
    }

    fun selectDay(date: LocalDate) {
        selected.value = date
    }
}
