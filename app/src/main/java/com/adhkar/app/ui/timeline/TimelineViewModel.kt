package com.adhkar.app.ui.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.prayer.PrayerProviderFactory
import com.adhkar.app.core.settings.LocationMode
import com.adhkar.app.core.settings.LocationPref
import com.adhkar.app.core.settings.SettingsRepository
import com.adhkar.app.core.timeline.WindowAt
import com.adhkar.app.core.timeline.WindowEngine
import com.adhkar.app.data.AdhkarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.format.DateTimeFormatter

data class WindowRow(
    val window: AdhkarWindow,
    val label: String,
    val entryCount: Int,
    val isCurrent: Boolean,
    val timeLabel: String,
)

data class TimelineUiState(
    val loading: Boolean = true,
    val currentWindow: AdhkarWindow? = null,
    val currentWindowTimeLabel: String = "",
    val rows: List<WindowRow> = emptyList(),
    val estimated: Boolean = false,
    val locationLabel: String? = null,
    val showUnverifiedBanner: Boolean = false,
)

class TimelineViewModel(
    private val engine: WindowEngine,
    adhkarRepository: AdhkarRepository,
    private val settingsRepository: SettingsRepository,
    private val prayerProviderFactory: PrayerProviderFactory,
    private val clock: Clock,
    private val includeUnverified: Boolean,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimelineUiState())
    val uiState: StateFlow<TimelineUiState> = _uiState.asStateFlow()

    private var lastInput: Pair<LocationPref, List<AdhkarEntry>>? = null

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.locationFlow,
                adhkarRepository.observeAll(),
            ) { location, entries -> location to entries }
                .collect { input ->
                    lastInput = input
                    rebuild(input.first, input.second)
                }
        }
    }

    /** Recomputes "now" (called when the screen resumes). */
    fun refresh() {
        lastInput?.let { rebuild(it.first, it.second) }
    }

    private fun rebuild(location: LocationPref, entries: List<AdhkarEntry>) {
        val counts = entries.groupingBy { it.window }.eachCount()
        val banner = includeUnverified && entries.any { !it.verified }

        if (!location.isUsable || location.latitude == null || location.longitude == null) {
            _uiState.update { state ->
                state.copy(
                    loading = false,
                    locationLabel = null,
                    currentWindow = null,
                    currentWindowTimeLabel = "",
                    estimated = false,
                    rows = plainRows(counts, current = null),
                    showUnverifiedBanner = banner,
                )
            }
            return
        }

        val zone = location.resolvedZone
        val provider = prayerProviderFactory.providerFor(location.latitude, location.longitude)
        val now = clock.instant()
        val at: WindowAt = engine.windowAt(now, zone, provider)
        val cycle = engine.dayWindows(now.atZone(zone).toLocalDate(), zone, provider)
        val formatter = DateTimeFormatter.ofPattern("HH:mm").withZone(zone)
        val spanByWindow = cycle.spans.associateBy { it.window }

        val rows = AdhkarWindow.timelineOrder.map { window ->
            val span = spanByWindow[window]
            WindowRow(
                window = window,
                label = window.label,
                entryCount = counts[window] ?: 0,
                isCurrent = window == at.window,
                timeLabel = span?.let { formatter.format(it.start) + " – " + formatter.format(it.end) } ?: "",
            )
        }

        _uiState.update { state ->
            state.copy(
                loading = false,
                currentWindow = at.window,
                currentWindowTimeLabel = at.span
                    ?.let { formatter.format(it.start) + " – " + formatter.format(it.end) } ?: "",
                rows = rows,
                estimated = at.estimated,
                locationLabel = if (location.mode == LocationMode.DEVICE) {
                    "Device location"
                } else {
                    location.cityName
                },
                showUnverifiedBanner = banner,
            )
        }
    }

    private fun plainRows(counts: Map<AdhkarWindow, Int>, current: AdhkarWindow?): List<WindowRow> =
        AdhkarWindow.timelineOrder.map { window ->
            WindowRow(
                window = window,
                label = window.label,
                entryCount = counts[window] ?: 0,
                isCurrent = window == current,
                timeLabel = "",
            )
        }
}
