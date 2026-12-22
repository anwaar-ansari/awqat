package com.adhkar.app.ui.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adhkar.app.AppContainer
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.ui.theme.skyGradientFor
import java.time.Clock

@Composable
fun TimelineScreen(
    container: AppContainer,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val viewModel: TimelineViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                TimelineViewModel(
                    engine = container.windowEngine,
                    adhkarRepository = container.adhkarRepository,
                    settingsRepository = container.settingsRepository,
                    prayerProviderFactory = container.prayerProviderFactory,
                    clock = Clock.systemDefaultZone(),
                    includeUnverified = container.includeUnverified,
                )
            }
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(state.currentWindow) {
        val index = state.rows.indexOfFirst { it.isCurrent }
        if (index >= 0) listState.animateScrollToItem(index)
    }

    Column(modifier.fillMaxSize()) {
        TimelineHeader(state)
        if (state.locationLabel == null) {
            ChooseCityCard(onOpenSettings)
        }
        if (state.showUnverifiedBanner) {
            UnverifiedBanner()
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
        ) {
            items(state.rows, key = { it.window }) { row ->
                WindowRowCard(row)
            }
        }
    }
}

@Composable
private fun TimelineHeader(state: TimelineUiState) {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val gradient = skyGradientFor(state.currentWindow ?: AdhkarWindow.ISHA_SLEEP, dark)
    val textColor = if (dark) Color(0xFFF2F5FA) else Color(0xFF17263B)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .background(gradient),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp),
        ) {
            state.locationLabel?.let {
                Text(it, color = textColor.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
            }
            Text(
                "NOW",
                color = textColor.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                state.currentWindow?.label ?: "Choose a city to begin",
                color = textColor,
                style = MaterialTheme.typography.headlineMedium,
            )
            if (state.currentWindowTimeLabel.isNotEmpty()) {
                Text(
                    state.currentWindowTimeLabel,
                    color = textColor.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (state.estimated) {
                Text(
                    "Estimated times — calculation fell back for this location",
                    color = textColor.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun ChooseCityCard(onOpenSettings: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Anchor your day to prayer times", style = MaterialTheme.typography.titleSmall)
            Text(
                "Choose your city (or use device location) in Settings and the timeline follows Fajr, Dhuhr, Asr, Maghrib and Isha where you are.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onOpenSettings) { Text("Open Settings") }
        }
    }
}

@Composable
private fun UnverifiedBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(Modifier.padding(start = 12.dp)) {
                Text("Placeholder content", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Debug builds show obvious placeholders until the approved OpenDua import lands. " +
                        "Release builds show only verified entries.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WindowRowCard(row: WindowRow) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (row.isCurrent) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(row.label, style = MaterialTheme.typography.titleMedium)
                if (row.timeLabel.isNotEmpty()) {
                    Text(
                        row.timeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    "${row.entryCount} duas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (row.isCurrent) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        "Now",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}
