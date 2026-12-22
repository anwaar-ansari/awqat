package com.adhkar.app.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.db.RoutineSummary
import com.adhkar.app.data.RoutineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoutinesUiState(
    val loading: Boolean = true,
    val routines: List<RoutineSummary> = emptyList(),
)

class RoutinesViewModel(private val repository: RoutineRepository) : ViewModel() {

    val uiState: StateFlow<RoutinesUiState> = repository.observeRoutineSummaries()
        .map { RoutinesUiState(loading = false, routines = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RoutinesUiState())

    suspend fun createRoutine(name: String): Long = repository.createRoutine(name)

    fun deleteRoutine(routineId: Long) {
        viewModelScope.launch { repository.deleteRoutine(routineId) }
    }
}
