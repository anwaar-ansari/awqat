package com.adhkar.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.search.SearchText
import com.adhkar.app.data.AdhkarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val results: List<AdhkarEntry> = emptyList(),
    val totalEntries: Int = 0,
    val favouriteIds: Set<String> = emptySet(),
)

class SearchViewModel(private val repository: AdhkarRepository) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState> = combine(
        query,
        repository.observeAll(),
        repository.observeFavoriteIds(),
    ) { rawQuery, entries, favourites ->
        val trimmed = rawQuery.trim()
        val results = if (trimmed.isEmpty()) {
            emptyList()
        } else {
            entries
                .filter { SearchText.matches(it, trimmed) }
                .sortedWith(
                    compareBy<AdhkarEntry>(
                        { AdhkarWindow.timelineOrder.indexOf(it.window).let { i -> if (i < 0) 99 else i } },
                        { it.sortOrder },
                    ),
                )
        }
        SearchUiState(
            query = rawQuery,
            results = results,
            totalEntries = entries.size,
            favouriteIds = favourites,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun toggleFavorite(entryId: String) {
        viewModelScope.launch {
            val favourites = repository.observeFavoriteIds().first()
            if (entryId in favourites) repository.removeFavorite(entryId) else repository.addFavorite(entryId)
        }
    }
}
