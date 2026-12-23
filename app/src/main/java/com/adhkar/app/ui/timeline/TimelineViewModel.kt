package com.adhkar.app.ui.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adhkar.app.core.db.CompletionEntity
import com.adhkar.app.core.db.PrivateDuaEntity
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.prayer.PrayerProviderFactory
import com.adhkar.app.core.settings.DisplayPrefs
import com.adhkar.app.core.settings.LocationMode
import com.adhkar.app.core.settings.LocationPref
import com.adhkar.app.core.settings.ReadingMode
import com.adhkar.app.core.settings.SettingsRepository
import com.adhkar.app.core.timeline.WindowEngine
import com.adhkar.app.data.AdhkarRepository
import com.adhkar.app.data.PrivateDuaRepository
import com.adhkar.app.data.ProgressRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class WindowChip(
    val window: AdhkarWindow,
    val label: String,
    val count: Int,
    val isCurrent: Boolean,
)

data class TimelineUiState(
    val loading: Boolean = true,
    val hasLocation: Boolean = false,
    val locationLabel: String? = null,
    val currentWindow: AdhkarWindow? = null,
    val currentWindowLabel: String = "Choose a city to begin",
    val currentWindowTimeLabel: String = "",
    val selectedWindow: AdhkarWindow? = null,
    val selectedWindowLabel: String = "",
    val isViewingNow: Boolean = true,
    val readingMode: ReadingMode = ReadingMode.ESSENTIAL,
    val familyMode: Boolean = false,
    val showTransliteration: Boolean = true,
    val showTranslation: Boolean = true,
    /** Entries visible for the selected window in the active reading mode. */
    val entries: List<AdhkarEntry> = emptyList(),
    /** How many entries the selected window has when nothing is filtered. */
    val fullCountForSelected: Int = 0,
    val chips: List<WindowChip> = emptyList(),
    /** Tap counter progress per entry id (0..repeatCount). */
    val counts: Map<String, Int> = emptyMap(),
    val favouriteIds: Set<String> = emptySet(),
    val estimated: Boolean = false,
    val showUnverifiedBanner: Boolean = false,
    // Personal surfaces.
    val privateDuaCount: Int = 0,
    val privateDuaPreview: String? = null,
    /** True after a prayer begins (first 45 min) and in the last third of night. */
    val showPrivateDuasCard: Boolean = false,
    val todayCompletedCount: Int = 0,
    /** True in the evening window when something was completed today. */
    val showRecapCard: Boolean = false,
)

class TimelineViewModel(
    private val engine: WindowEngine,
    private val adhkarRepository: AdhkarRepository,
    private val settingsRepository: SettingsRepository,
    private val prayerProviderFactory: PrayerProviderFactory,
    private val privateDuaRepository: PrivateDuaRepository,
    private val progressRepository: ProgressRepository,
    private val clock: Clock,
    private val includeUnverified: Boolean,
) : ViewModel() {

    private data class Input(
        val location: LocationPref,
        val mode: ReadingMode,
        val display: DisplayPrefs,
        val entries: List<AdhkarEntry>,
    )

    private val _uiState = MutableStateFlow(TimelineUiState())
    val uiState: StateFlow<TimelineUiState> = _uiState.asStateFlow()

    /** null = follow the current window; otherwise a pinned window id. */
    private val pinnedWindowId = MutableStateFlow<String?>(null)
    private val counts = MutableStateFlow<Map<String, Int>>(emptyMap())
    private var lastInput: Input? = null
    private var lastFamilyMode: Boolean = false
    private var lastPrivateDuas: List<PrivateDuaEntity> = emptyList()
    private var lastCompletions: List<CompletionEntity> = emptyList()
    private var lastZone: ZoneId = ZoneId.systemDefault()

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.locationFlow,
                settingsRepository.readingModeFlow,
                settingsRepository.displayPrefsFlow,
                adhkarRepository.observeAll(),
                pinnedWindowId,
            ) { location, mode, display, entries, _ ->
                Input(location, mode, display, entries)
            }.collect { input ->
                lastInput = input
                rebuild(input)
            }
        }
        viewModelScope.launch {
            counts.collect { map -> _uiState.update { it.copy(counts = map) } }
        }
        viewModelScope.launch {
            adhkarRepository.observeFavoriteIds().collect { ids ->
                _uiState.update { it.copy(favouriteIds = ids) }
            }
        }
        viewModelScope.launch {
            settingsRepository.familyModeFlow.collect { family ->
                lastFamilyMode = family
                lastInput?.let(::rebuild)
            }
        }
        viewModelScope.launch {
            privateDuaRepository.observeAll().collect { duas ->
                lastPrivateDuas = duas
                lastInput?.let(::rebuild)
            }
        }
        viewModelScope.launch {
            progressRepository.observeAll().collect { completions ->
                lastCompletions = completions
                lastInput?.let(::rebuild)
            }
        }
        // Keep "now" fresh while the screen is open.
        viewModelScope.launch {
            while (isActive) {
                delay(30_000)
                refresh()
            }
        }
    }

    /** Recomputes "now" (also called when the screen resumes). */
    fun refresh() {
        lastInput?.let(::rebuild)
    }

    fun selectWindow(window: AdhkarWindow) {
        val current = _uiState.value.currentWindow
        pinnedWindowId.value = if (window == current) null else window.id
    }

    fun followNow() {
        pinnedWindowId.value = null
    }

    fun setReadingMode(mode: ReadingMode) {
        viewModelScope.launch { settingsRepository.setReadingMode(mode) }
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

    fun onTapEntry(entry: AdhkarEntry) {
        val target = entry.repeatCount.coerceAtLeast(1)
        var justCompleted = false
        counts.update { map ->
            val current = map[entry.id] ?: 0
            if (current >= target) {
                map
            } else {
                val next = current + 1
                if (next >= target) justCompleted = true
                map + (entry.id to next)
            }
        }
        if (justCompleted) {
            viewModelScope.launch {
                progressRepository.logCompletion(LocalDate.now(lastZone), entry.id)
            }
        }
    }

    fun onResetEntry(entry: AdhkarEntry) {
        counts.update { it - entry.id }
    }

    private fun rebuild(input: Input) {
        val location = input.location
        val mode = input.mode
        val display = input.display
        val all = input.entries
        val family = lastFamilyMode
        val banner = includeUnverified && all.any { !it.verified }

        // Family mode reads only the Essential set, like a beginner's short list.
        fun visible(entries: List<AdhkarEntry>): List<AdhkarEntry> =
            if (family || mode == ReadingMode.ESSENTIAL) entries.filter { it.essential } else entries

        fun countFor(window: AdhkarWindow): Int = visible(all.filter { it.window == window }).size

        if (!location.isUsable || location.latitude == null || location.longitude == null) {
            _uiState.update { state ->
                state.copy(
                    loading = false,
                    hasLocation = false,
                    locationLabel = null,
                    currentWindow = null,
                    currentWindowLabel = "Choose a city to begin",
                    currentWindowTimeLabel = "",
                    selectedWindow = null,
                    selectedWindowLabel = "",
                    isViewingNow = true,
                    readingMode = mode,
                    familyMode = family,
                    showTransliteration = display.showTransliteration,
                    showTranslation = display.showTranslation,
                    entries = emptyList(),
                    fullCountForSelected = 0,
                    chips = AdhkarWindow.timelineOrder.map { w ->
                        WindowChip(w, w.label, countFor(w), isCurrent = false)
                    },
                    estimated = false,
                    showUnverifiedBanner = banner,
                    privateDuaCount = lastPrivateDuas.size,
                    privateDuaPreview = lastPrivateDuas.firstOrNull()?.let { it.text.ifBlank { it.title } },
                    showPrivateDuasCard = false,
                    todayCompletedCount = 0,
                    showRecapCard = false,
                )
            }
            return
        }

        val zone = location.resolvedZone
        lastZone = zone
        val provider = prayerProviderFactory.providerFor(location.latitude, location.longitude)
        val now = clock.instant()
        val at = engine.windowAt(now, zone, provider)
        val cycle = engine.dayWindows(now.atZone(zone).toLocalDate(), zone, provider)
        val formatter = DateTimeFormatter.ofPattern("HH:mm").withZone(zone)
        val timeByWindow = cycle.spans.associate { span ->
            span.window to (formatter.format(span.start) + " – " + formatter.format(span.end))
        }

        val current = at.window
        val pinned = pinnedWindowId.value?.let(AdhkarWindow::fromId)?.takeIf {
            it in AdhkarWindow.timelineOrder
        }
        val selected = pinned ?: current

        val selectedAll = all.filter { it.window == selected }
        val selectedVisible = visible(selectedAll).sortedBy { it.sortOrder }

        val today = now.atZone(zone).toLocalDate()
        val todayCount = lastCompletions.count { it.day == today.toString() }
        val minutesIntoWindow = at.span?.let { Duration.between(it.start, now).toMinutes() } ?: Long.MAX_VALUE
        val afterSalahOrLastThird = current == AdhkarWindow.NIGHT_LAST_THIRD || minutesIntoWindow in 0..45
        val showPrivate = lastPrivateDuas.isNotEmpty() && afterSalahOrLastThird
        val showRecap = todayCount > 0 && current == AdhkarWindow.ISHA_SLEEP

        _uiState.update { state ->
            state.copy(
                loading = false,
                hasLocation = true,
                locationLabel = if (location.mode == LocationMode.DEVICE) {
                    "Device location"
                } else {
                    location.cityName
                },
                currentWindow = current,
                currentWindowLabel = current.label,
                currentWindowTimeLabel = timeByWindow[current] ?: "",
                selectedWindow = selected,
                selectedWindowLabel = selected.label,
                isViewingNow = selected == current,
                readingMode = mode,
                familyMode = family,
                showTransliteration = display.showTransliteration,
                showTranslation = display.showTranslation,
                entries = selectedVisible,
                fullCountForSelected = selectedAll.size,
                chips = AdhkarWindow.timelineOrder.map { w ->
                    WindowChip(
                        window = w,
                        label = w.label,
                        count = countFor(w),
                        isCurrent = w == current,
                    )
                },
                estimated = at.estimated,
                showUnverifiedBanner = banner,
                privateDuaCount = lastPrivateDuas.size,
                privateDuaPreview = lastPrivateDuas.firstOrNull()?.let { it.text.ifBlank { it.title } },
                showPrivateDuasCard = showPrivate,
                todayCompletedCount = todayCount,
                showRecapCard = showRecap,
            )
        }
    }
}
