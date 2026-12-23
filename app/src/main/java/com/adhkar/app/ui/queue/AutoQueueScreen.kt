package com.adhkar.app.ui.queue

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adhkar.app.AppContainer
import com.adhkar.app.ui.audio.audioStateFor
import com.adhkar.app.ui.timeline.NowCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Clock

/**
 * Auto-advancing audio queue used by both Commute mode (large text) and
 * Hands-free listening. Playback starts on the current card, and when the
 * recording finishes the queue moves to the next card (optionally looping
 * the whole queue). Audio stops when the screen leaves composition.
 */
@Composable
fun AutoQueueScreen(
    container: AppContainer,
    kind: AutoQueueKind,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: AutoQueueViewModel = viewModel(
        key = "auto-queue-${kind.name}",
        factory = viewModelFactory {
            initializer {
                AutoQueueViewModel(
                    kind = kind,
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
    val audioState by container.audioController.state.collectAsStateWithLifecycle()
    var repeatAll by rememberSaveable(kind.name) { mutableStateOf(false) }

    // Auto-advance manages repetition itself; single-track looping is off here.
    LaunchedEffect(Unit) { container.audioController.setLoop(false) }
    DisposableEffect(Unit) {
        onDispose { container.audioController.stop() }
    }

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
                Text(kind.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    kind.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        val queue = state.queue
        if (queue.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (state.loading) "" else "No recorded duas are available for the queue yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }

        val pagerState = rememberPagerState(pageCount = { queue.size })
        val scope = rememberCoroutineScope()

        // Start the recording of whichever card is showing.
        LaunchedEffect(pagerState.currentPage, queue) {
            val entry = queue.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
            val path = entry.audioPath ?: return@LaunchedEffect
            if (container.audioController.state.value.entryId != entry.id) {
                container.audioController.toggle(entry.id, path)
            }
        }

        // Auto-advance when the recording finishes.
        val currentEntry = queue.getOrNull(pagerState.currentPage)
        LaunchedEffect(audioState.completed, audioState.entryId, pagerState.currentPage, repeatAll, queue) {
            if (!audioState.completed || audioState.entryId != currentEntry?.id) return@LaunchedEffect
            delay(1200)
            when {
                pagerState.currentPage < queue.lastIndex ->
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                repeatAll && queue.size > 1 ->
                    pagerState.animateScrollToPage(0)
                repeatAll -> {
                    // Single-item queue: replay it directly.
                    currentEntry?.let { e -> e.audioPath?.let { container.audioController.toggle(e.id, it) } }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = repeatAll,
                onClick = { repeatAll = !repeatAll },
                label = { Text("Repeat all") },
            )
            Text(
                state.sourceLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
        ) { page ->
            val entry = queue.getOrNull(page) ?: return@HorizontalPager
            NowCard(
                entry = entry,
                count = 0,
                hasNext = false,
                showCounter = false,
                largeText = kind == AutoQueueKind.COMMUTE,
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

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                    "${pagerState.currentPage + 1} of ${queue.size}",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = {
                        when {
                            pagerState.currentPage < queue.lastIndex ->
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            repeatAll && queue.size > 1 ->
                                scope.launch { pagerState.animateScrollToPage(0) }
                            repeatAll -> currentEntry?.let { e -> e.audioPath?.let { container.audioController.toggle(e.id, it) } }
                            else -> onBack()
                        }
                    },
                ) {
                    Text(
                        when {
                            pagerState.currentPage < queue.lastIndex -> "Next"
                            repeatAll -> "Restart"
                            else -> "Done"
                        },
                    )
                }
            }
            if (kind == AutoQueueKind.HANDS_FREE) {
                Text(
                    "Plays only recorded duas from the bundled seed. Ayat al-Kursi and the three Quls " +
                        "are not part of this dataset, so they are not queued; add them through an approved seed to include them.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                )
            } else {
                Box(Modifier.padding(bottom = 8.dp))
            }
        }
    }
}
