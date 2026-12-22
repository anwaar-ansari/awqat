package com.adhkar.app.ui.favourites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.data.AdhkarRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavouritesUiState(
    val entries: List<AdhkarEntry> = emptyList(),
    val favouriteIds: Set<String> = emptySet(),
)

class FavouritesViewModel(private val repository: AdhkarRepository) : ViewModel() {

    val uiState: StateFlow<FavouritesUiState> = combine(
        repository.observeFavoriteEntries(),
        repository.observeFavoriteIds(),
    ) { entries, ids ->
        FavouritesUiState(entries = entries, favouriteIds = ids)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavouritesUiState())

    fun remove(entryId: String) {
        viewModelScope.launch { repository.removeFavorite(entryId) }
    }
}
