package com.awqat.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.awqat.app.core.model.AwqatEntry
import com.awqat.app.core.settings.DisplayPrefs
import com.awqat.app.core.settings.SettingsRepository
import com.awqat.app.data.AwqatRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EntryDetailUiState(
    val loading: Boolean = true,
    val entry: AwqatEntry? = null,
    val isFavorite: Boolean = false,
    val display: DisplayPrefs = DisplayPrefs(),
)

class EntryDetailViewModel(
    entryId: String,
    private val repository: AwqatRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<EntryDetailUiState> = combine(
        repository.observeEntry(entryId),
        repository.observeFavoriteIds(),
        settingsRepository.displayPrefsFlow,
    ) { entry, favourites, display ->
        EntryDetailUiState(
            loading = false,
            entry = entry,
            isFavorite = entry != null && entry.id in favourites,
            display = display,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EntryDetailUiState())

    fun toggleFavorite() {
        val state = uiState.value
        val entry = state.entry ?: return
        viewModelScope.launch {
            if (state.isFavorite) repository.removeFavorite(entry.id) else repository.addFavorite(entry.id)
        }
    }
}
