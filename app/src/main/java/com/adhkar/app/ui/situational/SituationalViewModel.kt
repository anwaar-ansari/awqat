package com.adhkar.app.ui.situational

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.prayer.PrayerProviderFactory
import com.adhkar.app.core.settings.ReadingMode
import com.adhkar.app.core.settings.SettingsRepository
import com.adhkar.app.core.situational.SituationalPlanner
import com.adhkar.app.core.situational.SituationalSection
import com.adhkar.app.core.situational.SituationalSet
import com.adhkar.app.core.timeline.WindowEngine
import com.adhkar.app.data.AdhkarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock

data class SituationalUiState(
    val loading: Boolean = true,
    val title: String = "",
    val subtitle: String = "",
    val sections: List<SituationalSection> = emptyList(),
    val favouriteIds: Set<String> = emptySet(),
    val currentWindowLabel: String? = null,
    val hasLocation: Boolean = false,
    val needsWindow: Boolean = false,
)

class SituationalViewModel(
    setId: String,
    private val adhkarRepository: AdhkarRepository,
    settingsRepository: SettingsRepository,
    private val prayerProviderFactory: PrayerProviderFactory,
    private val engine: WindowEngine,
    private val clock: Clock,
) : ViewModel() {

    private val set = SituationalSet.fromId(setId) ?: SituationalSet.TRAVEL

    private data class Input(
        val entries: List<com.adhkar.app.core.model.AdhkarEntry>,
        val favouriteIds: Set<String>,
        val currentWindow: AdhkarWindow?,
        val hasLocation: Boolean,
        val essentialOnly: Boolean,
    )

    private val _uiState = MutableStateFlow(
        SituationalUiState(title = set.title, subtitle = set.subtitle, needsWindow = set == SituationalSet.TWO_MINUTES),
    )
    val uiState: StateFlow<SituationalUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                adhkarRepository.observeAll(),
                adhkarRepository.observeFavoriteIds(),
                settingsRepository.locationFlow,
                settingsRepository.readingModeFlow,
            ) { entries, favourites, location, mode ->
                var window: AdhkarWindow? = null
                var hasLocation = false
                val latitude = location.latitude
                val longitude = location.longitude
                if (location.isUsable && latitude != null && longitude != null) {
                    hasLocation = true
                    window = engine.windowAt(
                        clock.instant(),
                        location.resolvedZone,
                        prayerProviderFactory.providerFor(latitude, longitude),
                    ).window
                }
                Input(entries, favourites, window, hasLocation, mode == ReadingMode.ESSENTIAL)
            }.collect { input ->
                val sections = SituationalPlanner.sectionsFor(
                    set = set,
                    entries = input.entries,
                    currentWindow = input.currentWindow,
                    essentialOnly = input.essentialOnly,
                )
                _uiState.update {
                    it.copy(
                        loading = false,
                        sections = sections,
                        favouriteIds = input.favouriteIds,
                        currentWindowLabel = input.currentWindow?.label,
                        hasLocation = input.hasLocation,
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
