package com.adhkar.app.ui.path

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adhkar.app.AppContainer
import com.adhkar.app.core.share.DuaCardSharer
import com.adhkar.app.ui.audio.audioStateFor
import com.adhkar.app.ui.timeline.NowCard

/**
 * Beginner path: 30 days, one new dua a day. Days unlock nothing and
 * expire never; marking a day learned is a private note to yourself.
 */
@Composable
fun PathScreen(
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val viewModel: PathViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                PathViewModel(
                    adhkarRepository = container.adhkarRepository,
                    pathProgressRepository = container.pathProgressRepository,
                    progressRepository = container.progressRepository,
                    settingsRepository = container.settingsRepository,
                )
            }
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val audioState by container.audioController.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)) {
            Text("30-day path", style = MaterialTheme.typography.headlineSmall)
            Text(
                "One new dua a day, at your own pace. No streaks — come back whenever.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (state.days.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp),
            ) {
                items(state.days, key = { it.day }) { dayUi ->
                    val done = dayUi.day in state.completedDays
                    FilterChip(
                        selected = dayUi.day == state.selectedDay,
                        onClick = { viewModel.selectDay(dayUi.day) },
                        label = { Text("Day ${dayUi.day}") },
                        leadingIcon = if (done) {
                            {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = "Learned",
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        } else {
                            null
                        },
                    )
                }
            }
        }

        val entry = state.selectedEntry
        if (entry == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (state.loading) "" else "No path entries are available yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
            ) {
                NowCard(
                    entry = entry,
                    count = state.counts[entry.id] ?: 0,
                    hasNext = false,
                    showTransliteration = state.display.showTransliteration,
                    showTranslation = state.display.showTranslation,
                    isFavorite = entry.id in state.favouriteIds,
                    onToggleFavorite = { viewModel.toggleFavorite(entry.id) },
                    onShare = { DuaCardSharer.share(context, entry) },
                    audioState = audioStateFor(entry, audioState),
                    onAudioToggle = { entry.audioPath?.let { container.audioController.toggle(entry.id, it) } },
                    onAudioCycleSpeed = { container.audioController.cycleSpeed() },
                    onAudioToggleLoop = { container.audioController.toggleLoop() },
                    onTap = { viewModel.onTapEntry(entry) },
                    onReset = { viewModel.onResetEntry(entry) },
                    onNext = {},
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 4.dp),
                )
            }
        }

        if (state.days.isNotEmpty()) {
            val selectedDay = state.selectedDay
            val learned = selectedDay in state.completedDays
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    "Day $selectedDay of ${state.days.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (learned) {
                    OutlinedButton(onClick = { viewModel.toggleDayComplete(selectedDay) }) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Learned — undo", modifier = Modifier.padding(start = 6.dp))
                    }
                } else {
                    Button(onClick = { viewModel.toggleDayComplete(selectedDay) }) {
                        Text("Mark day learned")
                    }
                }
            }
        }
    }
}
