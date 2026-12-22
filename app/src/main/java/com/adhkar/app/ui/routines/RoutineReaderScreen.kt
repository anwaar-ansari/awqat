package com.adhkar.app.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adhkar.app.AppContainer
import com.adhkar.app.ui.audio.audioStateFor
import com.adhkar.app.ui.timeline.NowCard
import kotlinx.coroutines.launch

/**
 * Continuous one-tap reading: each card is shown without the counter, and
 * a single "Next" button advances through the routine in order.
 */
@Composable
fun RoutineReaderScreen(
    container: AppContainer,
    routineId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: RoutineReaderViewModel = viewModel(
        key = "routine-reader-$routineId",
        factory = viewModelFactory {
            initializer {
                RoutineReaderViewModel(
                    routineId = routineId,
                    adhkarRepository = container.adhkarRepository,
                    routineRepository = container.routineRepository,
                    settingsRepository = container.settingsRepository,
                )
            }
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val audioState by container.audioController.state.collectAsStateWithLifecycle()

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
                Text(
                    state.routineName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (state.entries.isNotEmpty()) {
                    Text(
                        "${state.entries.size} ${if (state.entries.size == 1) "dua" else "duas"} · one tap each",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        val entries = state.entries
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "This routine has no duas yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }

        val pagerState = rememberPagerState(pageCount = { entries.size })
        val scope = rememberCoroutineScope()

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
        ) { page ->
            val entry = entries.getOrNull(page) ?: return@HorizontalPager
            NowCard(
                entry = entry,
                count = 0,
                hasNext = false,
                showCounter = false,
                showTransliteration = state.display.showTransliteration,
                showTranslation = state.display.showTranslation,
                isFavorite = entry.id in state.favouriteIds,
                onToggleFavorite = { viewModel.toggleFavorite(entry.id) },
                audioState = audioStateFor(entry, audioState),
                onAudioToggle = { entry.audioPath?.let { container.audioController.toggle(entry.id, it) } },
                onAudioCycleSpeed = { container.audioController.cycleSpeed() },
                onAudioToggleLoop = { container.audioController.toggleLoop() },
                onTap = {},
                onReset = {},
                onNext = {},
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 4.dp),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = {
                    scope.launch { pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0)) }
                },
                enabled = pagerState.currentPage > 0,
            ) {
                Text("Back")
            }
            Text(
                "${pagerState.currentPage + 1} of ${entries.size}",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = {
                    if (pagerState.currentPage < entries.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onBack()
                    }
                },
            ) {
                Text(if (pagerState.currentPage < entries.lastIndex) "Next" else "Finish")
            }
        }
    }
}
