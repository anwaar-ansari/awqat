package com.awqat.app.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.awqat.app.core.model.AwqatEntry
import com.awqat.app.core.settings.DisplayPrefs
import com.awqat.app.core.settings.SettingsRepository
import com.awqat.app.data.AwqatRepository
import com.awqat.app.data.RoutineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoutineReaderUiState(
    val routineName: String = "",
    val entries: List<AwqatEntry> = emptyList(),
    val favouriteIds: Set<String> = emptySet(),
    val display: DisplayPrefs = DisplayPrefs(),
)

/** Continuous one-tap reading of a custom routine. */
class RoutineReaderViewModel(
    routineId: Long,
    private val adhkarRepository: AwqatRepository,
    routineRepository: RoutineRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<RoutineReaderUiState> = combine(
        routineRepository.observeRoutine(routineId),
        routineRepository.observeEntries(routineId),
        adhkarRepository.observeFavoriteIds(),
        settingsRepository.displayPrefsFlow,
    ) { routine, entries, favourites, display ->
        RoutineReaderUiState(
            routineName = routine?.name ?: "Routine",
            entries = entries,
            favouriteIds = favourites,
            display = display,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RoutineReaderUiState())

    fun toggleFavorite(entryId: String) {
        viewModelScope.launch {
            if (entryId in uiState.value.favouriteIds) {
                adhkarRepository.removeFavorite(entryId)
            } else {
                adhkarRepository.addFavorite(entryId)
            }
        }
    }
}
