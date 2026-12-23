package com.awqat.app.ui.path

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.awqat.app.AppContainer
import com.awqat.app.core.share.DuaCardSharer
import com.awqat.app.ui.audio.audioStateFor
import com.awqat.app.ui.timeline.NowCard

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
        Row(
            modifier = Modifier.padding(start = 20.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            com.awqat.app.ui.components.ScreenHeading(
                kicker = "30-day path",
                title = "A little every day",
                subtitle = "One new dua a day, at your own pace. No streaks — come back whenever.",
                modifier = Modifier.weight(1f),
            )
            com.awqat.app.ui.components.Sparkles(
                modifier = Modifier.size(62.dp),
                color = MaterialTheme.colorScheme.primary,
                secondary = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f),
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
                    val selected = dayUi.day == state.selectedDay
                    Surface(
                        onClick = { viewModel.selectDay(dayUi.day) },
                        shape = CircleShape,
                        color = when {
                            selected -> MaterialTheme.colorScheme.primary
                            done -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        },
                        contentColor = when {
                            selected -> MaterialTheme.colorScheme.onPrimary
                            done -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.semantics {
                            contentDescription = "Day ${dayUi.day}" + if (done) ", learned" else ""
                        },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(46.dp)) {
                            if (done) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Text("${dayUi.day}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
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
