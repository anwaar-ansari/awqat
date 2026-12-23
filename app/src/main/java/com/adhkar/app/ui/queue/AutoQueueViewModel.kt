package com.adhkar.app.ui.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.prayer.PrayerProviderFactory
import com.adhkar.app.core.settings.DisplayPrefs
import com.adhkar.app.core.settings.ReadingMode
import com.adhkar.app.core.settings.SettingsRepository
import com.adhkar.app.core.timeline.WindowEngine
import com.adhkar.app.data.AdhkarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock

enum class AutoQueueKind(val title: String, val subtitle: String) {
    COMMUTE("Commute mode", "Large text; the recitation plays and moves on by itself."),
    HANDS_FREE("Hands-free listening", "The recorded duas play one after another."),
}

data class AutoQueueUiState(
    val loading: Boolean = true,
    val queue: List<AdhkarEntry> = emptyList(),
    val favouriteIds: Set<String> = emptySet(),
    val display: DisplayPrefs = DisplayPrefs(),
    val fallback: Boolean = false,
    val sourceLabel: String = "",
)

/**
 * Builds the audio queue for commute / hands-free playback: the current
 * window's entries that have a bundled recording (in the active reading
 * mode). If none of them has audio, it falls back to the Essential picks
 * that do, so the queue is never dead.
 */
class AutoQueueViewModel(
    private val kind: AutoQueueKind,
    private val adhkarRepository: AdhkarRepository,
    settingsRepository: SettingsRepository,
    private val prayerProviderFactory: PrayerProviderFactory,
    private val engine: WindowEngine,
    private val clock: Clock,
) : ViewModel() {

    private data class Input(
        val entries: List<AdhkarEntry>,
        val currentWindow: AdhkarWindow?,
        val essentialOnly: Boolean,
        val display: DisplayPrefs,
        val favouriteIds: Set<String>,
    )

    private val _uiState = MutableStateFlow(
        AutoQueueUiState(sourceLabel = ""),
    )
    val uiState: StateFlow<AutoQueueUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                adhkarRepository.observeAll(),
                settingsRepository.locationFlow,
                settingsRepository.readingModeFlow,
                settingsRepository.displayPrefsFlow,
                adhkarRepository.observeFavoriteIds(),
            ) { entries, location, mode, display, favourites ->
                var window: AdhkarWindow? = null
                val latitude = location.latitude
                val longitude = location.longitude
                if (location.isUsable && latitude != null && longitude != null) {
                    window = engine.windowAt(
                        clock.instant(),
                        location.resolvedZone,
                        prayerProviderFactory.providerFor(latitude, longitude),
                    ).window
                }
                Input(entries, window, mode == ReadingMode.ESSENTIAL, display, favourites)
            }.collect { input ->
                val essentialOnly = input.essentialOnly
                var fallback = false
                var queue: List<AdhkarEntry> = if (input.currentWindow != null) {
                    input.entries
                        .filter { it.window == input.currentWindow && (!essentialOnly || it.essential) && it.audioPath != null }
                        .sortedBy { it.sortOrder }
                } else {
                    emptyList()
                }
                if (queue.isEmpty()) {
                    fallback = true
                    queue = input.entries
                        .filter { it.window in AdhkarWindow.timelineOrder && it.essential && it.audioPath != null }
                        .sortedBy { it.sortOrder }
                        .ifEmpty {
                            input.entries.filter { it.audioPath != null }.sortedBy { it.sortOrder }.take(10)
                        }
                }
                val label = if (!fallback && input.currentWindow != null) {
                    "${input.currentWindow.label} · ${if (essentialOnly) "Essential" else "Full"}"
                } else {
                    "Essential picks with recordings"
                }
                _uiState.update {
                    it.copy(
                        loading = false,
                        queue = queue,
                        favouriteIds = input.favouriteIds,
                        display = input.display,
                        fallback = fallback,
                        sourceLabel = label,
                    )
                }
            }
        }
    }

    fun toggleFavorite(entryId: String) {
        viewModelScope.launch {
            if (entryId in _uiState.value.favouriteIds) {
                adhkarRepository.removeFavorite(entryId)
            } else {
                adhkarRepository.addFavorite(entryId)
            }
        }
    }
}
