package com.awqat.app.ui.favourites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.awqat.app.AppContainer
import com.awqat.app.ui.common.EntryRow

/** Favourites tab content, hosted by the Saved hub. */
@Composable
fun FavouritesContent(
    container: AppContainer,
    onOpenEntry: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: FavouritesViewModel = viewModel(
        factory = viewModelFactory {
            initializer { FavouritesViewModel(container.adhkarRepository) }
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.entries.isEmpty()) {
        Column(modifier) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("No favourites yet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Tap the heart on any dua in the timeline, search or a dua's page and it will wait for you here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(state.entries, key = { it.id }) { entry ->
                EntryRow(
                    entry = entry,
                    isFavorite = entry.id in state.favouriteIds,
                    onToggleFavorite = { viewModel.remove(entry.id) },
                    onClick = { onOpenEntry(entry.id) },
                )
            }
        }
    }
}
