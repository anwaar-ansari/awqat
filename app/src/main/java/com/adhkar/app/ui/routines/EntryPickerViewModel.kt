package com.adhkar.app.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.search.SearchText
import com.adhkar.app.data.AdhkarRepository
import com.adhkar.app.data.RoutineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EntryPickerUiState(
    val query: String = "",
    val results: List<AdhkarEntry> = emptyList(),
    val inRoutine: Set<String> = emptySet(),
    val routineName: String = "",
)

class EntryPickerViewModel(
    private val routineId: Long,
    private val routineRepository: RoutineRepository,
    private val adhkarRepository: AdhkarRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<EntryPickerUiState> = combine(
        query,
        adhkarRepository.observeAll(),
        routineRepository.observeItemIds(routineId),
        routineRepository.observeRoutine(routineId),
    ) { q, entries, inRoutine, routine ->
        val trimmed = q.trim()
        val filtered = if (trimmed.isEmpty()) entries else entries.filter { SearchText.matches(it, trimmed) }
        EntryPickerUiState(
            query = q,
            results = filtered.sortedWith(
                compareBy<AdhkarEntry>(
                    { AdhkarWindow.timelineOrder.indexOf(it.window).let { i -> if (i < 0) 99 else i } },
                    { it.sortOrder },
                ),
            ),
            inRoutine = inRoutine,
            routineName = routine?.name ?: "routine",
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EntryPickerUiState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun add(entryId: String) {
        viewModelScope.launch { routineRepository.addEntry(routineId, entryId) }
    }
}
