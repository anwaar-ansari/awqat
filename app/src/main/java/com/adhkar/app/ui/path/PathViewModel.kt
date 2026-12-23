package com.adhkar.app.ui.path

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.path.PathPlanner
import com.adhkar.app.core.settings.DisplayPrefs
import com.adhkar.app.core.settings.SettingsRepository
import com.adhkar.app.data.AdhkarRepository
import com.adhkar.app.data.PathProgressRepository
import com.adhkar.app.data.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PathDayUi(val day: Int, val entry: AdhkarEntry)

data class PathUiState(
    val loading: Boolean = true,
    val days: List<PathDayUi> = emptyList(),
    val completedDays: Set<Int> = emptySet(),
    val selectedDay: Int = 1,
    val selectedEntry: AdhkarEntry? = null,
    val favouriteIds: Set<String> = emptySet(),
    val display: DisplayPrefs = DisplayPrefs(),
    val counts: Map<String, Int> = emptyMap(),
)

/**
 * The 30-day path: one new dua a day (see PathPlanner). Progress is just a
 * set of days the reader marked learned — no streak pressure in either
 * direction.
 */
class PathViewModel(
    private val adhkarRepository: AdhkarRepository,
    private val pathProgressRepository: PathProgressRepository,
    private val progressRepository: ProgressRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val pinnedDay = MutableStateFlow<Int?>(null)
    private val counts = MutableStateFlow<Map<String, Int>>(emptyMap())

    private var lastEntries: List<AdhkarEntry> = emptyList()
    private var lastCompleted: Set<Int> = emptySet()
    private var lastDisplay: DisplayPrefs = DisplayPrefs()

    private val _uiState = MutableStateFlow(PathUiState())
    val uiState: StateFlow<PathUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                adhkarRepository.observeAll(),
                pathProgressRepository.observeCompletedDays(),
                settingsRepository.displayPrefsFlow,
                pinnedDay,
            ) { entries, completed, display, _ ->
                Triple(entries, completed, display)
            }.collect { (entries, completed, display) ->
                lastEntries = entries
                lastCompleted = completed
                lastDisplay = display
                rebuild()
            }
        }
        viewModelScope.launch {
            adhkarRepository.observeFavoriteIds().collect { ids ->
                _uiState.update { it.copy(favouriteIds = ids) }
            }
        }
        viewModelScope.launch {
            counts.collect { map -> _uiState.update { it.copy(counts = map) } }
        }
    }

    private fun rebuild() {
        val days = PathPlanner.plan(lastEntries).mapIndexed { index, entry ->
            PathDayUi(day = index + 1, entry = entry)
        }
        val maxDay = days.lastOrNull()?.day ?: 1
        val firstIncomplete = days.firstOrNull { it.day !in lastCompleted }?.day ?: maxDay
        val selected = (pinnedDay.value ?: firstIncomplete).coerceIn(1, maxDay)
        val entry = days.firstOrNull { it.day == selected }?.entry
        _uiState.update {
            it.copy(
                loading = false,
                days = days,
                completedDays = lastCompleted,
                selectedDay = selected,
                selectedEntry = entry,
                display = lastDisplay,
            )
        }
    }

    fun selectDay(day: Int) {
        pinnedDay.value = day
        rebuild()
    }

    fun toggleDayComplete(day: Int) {
        viewModelScope.launch {
            if (day in lastCompleted) {
                pathProgressRepository.clearDay(day)
            } else {
                pathProgressRepository.markComplete(day)
            }
        }
    }

    fun toggleFavorite(entryId: String) {
        viewModelScope.launch {
            if (entryId in _uiState.value.favouriteIds) {
                adhkarRepository.removeFavorite(entryId)
            } else {
                adhkarRepository.addFavorite(entryId)
            }
        }
    }

    fun onTapEntry(entry: AdhkarEntry) {
        val target = entry.repeatCount.coerceAtLeast(1)
        var justCompleted = false
        counts.update { map ->
            val current = map[entry.id] ?: 0
            if (current >= target) {
                map
            } else {
                val next = current + 1
                if (next >= target) justCompleted = true
                map + (entry.id to next)
            }
        }
        if (justCompleted) {
            viewModelScope.launch {
                progressRepository.logCompletion(java.time.LocalDate.now(), entry.id)
            }
        }
    }

    fun onResetEntry(entry: AdhkarEntry) {
        counts.update { it - entry.id }
    }
}
