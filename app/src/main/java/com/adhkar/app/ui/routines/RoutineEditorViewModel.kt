package com.adhkar.app.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.data.RoutineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoutineEditorUiState(
    val loading: Boolean = true,
    val routineName: String = "",
    val entries: List<AdhkarEntry> = emptyList(),
)

class RoutineEditorViewModel(
    private val routineId: Long,
    private val repository: RoutineRepository,
) : ViewModel() {

    val uiState: StateFlow<RoutineEditorUiState> = combine(
        repository.observeRoutine(routineId),
        repository.observeEntries(routineId),
    ) { routine, entries ->
        RoutineEditorUiState(
            loading = false,
            routineName = routine?.name ?: "",
            entries = entries,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RoutineEditorUiState())

    fun moveUp(entryId: String) {
        viewModelScope.launch { repository.moveUp(routineId, entryId) }
    }

    fun moveDown(entryId: String) {
        viewModelScope.launch { repository.moveDown(routineId, entryId) }
    }

    fun remove(entryId: String) {
        viewModelScope.launch { repository.removeEntry(routineId, entryId) }
    }

    fun deleteRoutine(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteRoutine(routineId)
            onDone()
        }
    }
}
