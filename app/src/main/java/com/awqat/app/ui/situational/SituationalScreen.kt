package com.awqat.app.ui.situational

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.awqat.app.AppContainer
import com.awqat.app.core.situational.SituationalSet
import com.awqat.app.ui.common.EntryRow
import java.time.Clock

@Composable
fun SituationalScreen(
    container: AppContainer,
    setId: String,
    onBack: () -> Unit,
    onOpenEntry: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: SituationalViewModel = viewModel(
        key = "situational-$setId",
        factory = viewModelFactory {
            initializer {
                SituationalViewModel(
                    setId = setId,
                    adhkarRepository = container.adhkarRepository,
                    settingsRepository = container.settingsRepository,
                    prayerProviderFactory = container.prayerProviderFactory,
                    engine = container.windowEngine,
                    clock = Clock.systemDefaultZone(),
                )
            }
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(Modifier.weight(1f)) {
                Text(state.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    state.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.sections.isEmpty() && !state.loading) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        when {
                            state.needsWindow && !state.hasLocation -> "Choose a city to use this set"
                            else -> "Nothing here yet"
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        when {
                            state.needsWindow && !state.hasLocation ->
                                "“I have 2 minutes” shows the shortest duas of the window you are in right now, " +
                                    "so it needs your location. Choose a city in Settings."
                            else -> "No reviewed entries are available for this set yet. Release builds show only verified content."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                state.sections.forEach { section ->
                    val repeatsPageTitle = state.sections.size == 1 &&
                        section.title.equals(state.title, ignoreCase = true) &&
                        section.note == null
                    if (!repeatsPageTitle) {
                        item(key = "header-${section.title}") {
                            Column(Modifier.padding(top = 8.dp)) {
                                Text(section.title, style = MaterialTheme.typography.titleMedium)
                                section.note?.let { note ->
                                    Text(
                                        note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                    items(section.entries.size, key = { index -> "${section.title}-${section.entries[index].id}" }) { index ->
                        val entry = section.entries[index]
                        EntryRow(
                            entry = entry,
                            isFavorite = entry.id in state.favouriteIds,
                            onToggleFavorite = { viewModel.toggleFavorite(entry.id) },
                            onClick = { onOpenEntry(entry.id) },
                        )
                    }
                }
                item {
                    Text(
                        "Sets group existing entries from the bundled OpenDua seed; nothing is rewritten for them.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}
