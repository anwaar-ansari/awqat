package com.adhkar.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adhkar.app.AppContainer
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.share.DuaCardSharer
import com.adhkar.app.ui.audio.audioStateFor
import com.adhkar.app.ui.humanizeLabel
import com.adhkar.app.ui.shortWindowLabel
import com.adhkar.app.ui.timeline.NowCard

@Composable
fun EntryDetailScreen(
    container: AppContainer,
    entryId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: EntryDetailViewModel = viewModel(
        key = "entry-detail-$entryId",
        factory = viewModelFactory {
            initializer {
                EntryDetailViewModel(
                    entryId = entryId,
                    repository = container.adhkarRepository,
                    settingsRepository = container.settingsRepository,
                )
            }
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val audioState by container.audioController.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var count by rememberSaveable(entryId) { mutableIntStateOf(0) }

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            val entry = state.entry
            Text(
                when {
                    entry == null -> "Dua"
                    entry.window != AdhkarWindow.NONE ->
                        "${shortWindowLabel(entry.window)} · ${humanizeLabel(entry.category)}"
                    else -> humanizeLabel(entry.category)
                },
                style = MaterialTheme.typography.titleMedium,
            )
        }

        val entry = state.entry
        when {
            entry != null -> {
                val target = entry.repeatCount.coerceAtLeast(1)
                NowCard(
                    entry = entry,
                    count = count,
                    hasNext = false,
                    showTransliteration = state.display.showTransliteration,
                    showTranslation = state.display.showTranslation,
                    isFavorite = state.isFavorite,
                    onToggleFavorite = { viewModel.toggleFavorite() },
                    onShare = { DuaCardSharer.share(context, entry) },
                    audioState = audioStateFor(entry, audioState),
                    onAudioToggle = { entry.audioPath?.let { container.audioController.toggle(entry.id, it) } },
                    onAudioCycleSpeed = { container.audioController.cycleSpeed() },
                    onAudioToggleLoop = { container.audioController.toggleLoop() },
                    onTap = { count = (count + 1).coerceAtMost(target) },
                    onReset = { count = 0 },
                    onNext = {},
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
            !state.loading -> Text(
                "This dua is not available.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(20.dp),
            )
        }
    }
}
