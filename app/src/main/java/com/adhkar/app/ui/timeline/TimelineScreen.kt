package com.adhkar.app.ui.timeline

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adhkar.app.AppContainer
import com.adhkar.app.core.audio.AudioController
import com.adhkar.app.core.audio.AudioState
import com.adhkar.app.core.model.AdhkarWindow
import com.adhkar.app.core.settings.ReadingMode
import com.adhkar.app.core.share.DuaCardSharer
import com.adhkar.app.core.situational.SituationalSet
import com.adhkar.app.ui.audio.audioStateFor
import com.adhkar.app.ui.shortWindowLabel
import com.adhkar.app.ui.theme.skyGradientFor
import kotlinx.coroutines.launch
import java.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    container: AppContainer,
    onOpenSettings: () -> Unit = {},
    onOpenTasbih: () -> Unit = {},
    onOpenRoutines: () -> Unit = {},
    onOpenPrivateDuas: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenSituation: (SituationalSet) -> Unit = {},
    onOpenCommute: () -> Unit = {},
    onOpenHandsFree: () -> Unit = {},
    onOpenMasjid: () -> Unit = {},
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
                    privateDuaRepository = container.privateDuaRepository,
                    progressRepository = container.progressRepository,
                    clock = Clock.systemDefaultZone(),
                    includeUnverified = container.includeUnverified,
                )
            }
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val audioState by container.audioController.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showSituations by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(Modifier.fillMaxSize()) {
            TimelineHeader(state, onOpenTasbih, onOpenRoutines)
            if (!state.hasLocation) {
                ChooseCityCard(onOpenSettings)
            } else {
                if (state.familyMode) {
                    FamilyModeNote()
                } else {
                    ModeRow(state, onMode = viewModel::setReadingMode, onBackToNow = viewModel::followNow)
                }
                WindowChipsRow(state, onSelect = viewModel::selectWindow)
                if (state.showUnverifiedBanner) UnverifiedBanner()
                if (state.showPrivateDuasCard) {
                    PrivateDuasCard(
                        count = state.privateDuaCount,
                        preview = state.privateDuaPreview,
                        onClick = onOpenPrivateDuas,
                    )
                }
                if (state.showRecapCard) {
                    RecapCard(count = state.todayCompletedCount, onClick = onOpenCalendar)
                }
                NowPager(
                    state = state,
                    viewModel = viewModel,
                    audioState = audioState,
                    audioController = container.audioController,
                    context = context,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        FloatingActionButton(
            onClick = { showSituations = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(Icons.Filled.Explore, contentDescription = "Situational duas, seasons and modes")
        }
    }

    if (showSituations) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSituations = false },
            sheetState = sheetState,
        ) {
            SituationsSheet(
                onDismiss = { showSituations = false },
                onOpenSituation = onOpenSituation,
                onOpenCommute = onOpenCommute,
                onOpenHandsFree = onOpenHandsFree,
                onOpenMasjid = onOpenMasjid,
            )
        }
    }
}

@Composable
private fun SituationsSheet(
    onDismiss: () -> Unit,
    onOpenSituation: (SituationalSet) -> Unit,
    onOpenCommute: () -> Unit,
    onOpenHandsFree: () -> Unit,
    onOpenMasjid: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            Text(
                "Situations & seasons",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
            )
        }
        items(SituationalSet.entries, key = { it.id }) { set ->
            ListItem(
                headlineContent = { Text(set.title) },
                supportingContent = { Text(set.subtitle) },
                modifier = Modifier.clickable {
                    onDismiss()
                    onOpenSituation(set)
                },
            )
        }
        item {
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(
                "Modes",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 4.dp),
            )
        }
        item {
            ListItem(
                headlineContent = { Text("Commute mode") },
                supportingContent = { Text("Large text; recitation plays and moves on by itself") },
                modifier = Modifier.clickable {
                    onDismiss()
                    onOpenCommute()
                },
            )
        }
        item {
            ListItem(
                headlineContent = { Text("Hands-free listening") },
                supportingContent = { Text("An auto-advancing queue of the recorded duas for this window") },
                modifier = Modifier.clickable {
                    onDismiss()
                    onOpenHandsFree()
                },
            )
        }
        item {
            ListItem(
                headlineContent = { Text("Masjid mode") },
                supportingContent = { Text("Silence audio and pause reminders while you are in the masjid") },
                modifier = Modifier.clickable {
                    onDismiss()
                    onOpenMasjid()
                },
            )
        }
    }
}

@Composable
private fun TimelineHeader(
    state: TimelineUiState,
    onOpenTasbih: () -> Unit,
    onOpenRoutines: () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val gradient = skyGradientFor(state.currentWindow ?: AdhkarWindow.ISHA_SLEEP, dark)
    val textColor = if (dark) Color(0xFFF2F5FA) else Color(0xFF17263B)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(gradient)
            .height(180.dp),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 24.dp, end = 24.dp, bottom = 18.dp),
        ) {
            state.locationLabel?.let {
                Text(
                    it,
                    color = textColor.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Text(
                "NOW",
                color = textColor.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                state.currentWindowLabel,
                color = textColor,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HeaderPill(
                label = "Tasbih",
                icon = Icons.Filled.TouchApp,
                textColor = textColor,
                onClick = onOpenTasbih,
            )
            HeaderPill(
                label = "Routines",
                icon = Icons.AutoMirrored.Filled.List,
                textColor = textColor,
                onClick = onOpenRoutines,
            )
        }
    }
}

@Composable
private fun HeaderPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    textColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = textColor.copy(alpha = 0.14f),
        modifier = Modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(label, color = textColor, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ModeRow(
    state: TimelineUiState,
    onMode: (ReadingMode) -> Unit,
    onBackToNow: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SingleChoiceSegmentedButtonRow {
            SegmentedButton(
                selected = state.readingMode == ReadingMode.ESSENTIAL,
                onClick = { onMode(ReadingMode.ESSENTIAL) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                label = { Text("Essential") },
            )
            SegmentedButton(
                selected = state.readingMode == ReadingMode.FULL,
                onClick = { onMode(ReadingMode.FULL) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                label = { Text("Full") },
            )
        }
        Spacer(Modifier.weight(1f))
        if (!state.isViewingNow) {
            TextButton(onClick = onBackToNow) { Text("Back to now") }
        }
    }
}

@Composable
private fun FamilyModeNote() {
    Text(
        "Family mode: Essential duas with larger text. Change it in Settings.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

@Composable
private fun WindowChipsRow(state: TimelineUiState, onSelect: (AdhkarWindow) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(state.chips, key = { it.window.id }) { chip ->
            FilterChip(
                selected = chip.window == state.selectedWindow,
                onClick = { onSelect(chip.window) },
                label = { Text("${shortWindowLabel(chip.window)} · ${chip.count}") },
                leadingIcon = if (chip.isCurrent) {
                    {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun PrivateDuasCard(count: Int, preview: String?, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Your private duas · $count",
                    style = MaterialTheme.typography.titleSmall,
                )
                if (preview != null) {
                    Text(
                        preview,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text("Open", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun RecapCard(count: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Today's recap: $count ${if (count == 1) "dua" else "duas"} completed — a quiet note, not a score.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            Text("Calendar", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun NowPager(
    state: TimelineUiState,
    viewModel: TimelineViewModel,
    audioState: AudioState,
    audioController: AudioController,
    context: Context,
    modifier: Modifier = Modifier,
) {
    val entries = state.entries
    if (entries.isEmpty()) {
        EmptyWindowState(
            state = state,
            onSwitchToFull = { viewModel.setReadingMode(ReadingMode.FULL) },
            modifier = modifier,
        )
        return
    }

    val pagerState = rememberPagerState(pageCount = { entries.size })
    val scope = rememberCoroutineScope()
    LaunchedEffect(state.selectedWindow, state.readingMode, state.familyMode) {
        pagerState.scrollToPage(0)
    }

    Column(modifier.fillMaxWidth()) {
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
                count = state.counts[entry.id] ?: 0,
                hasNext = page < entries.lastIndex,
                largeText = state.familyMode,
                hideMeta = state.familyMode,
                showTransliteration = state.showTransliteration,
                showTranslation = state.showTranslation,
                isFavorite = entry.id in state.favouriteIds,
                onToggleFavorite = { viewModel.toggleFavorite(entry.id) },
                onShare = { DuaCardSharer.share(context, entry) },
                audioState = audioStateFor(entry, audioState),
                onAudioToggle = { entry.audioPath?.let { audioController.toggle(entry.id, it) } },
                onAudioCycleSpeed = { audioController.cycleSpeed() },
                onAudioToggleLoop = { audioController.toggleLoop() },
                onTap = { viewModel.onTapEntry(entry) },
                onReset = { viewModel.onResetEntry(entry) },
                onNext = { scope.launch { pagerState.animateScrollToPage(page + 1) } },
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
            horizontalArrangement = Arrangement.Center,
        ) {
            if (entries.size in 2..10) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(entries.size) { index ->
                        Box(
                            Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == pagerState.currentPage) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                    },
                                ),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
            }
            val suffix = if (entries.size > 1) " · swipe for next" else ""
            Text(
                "${pagerState.currentPage + 1} of ${entries.size}$suffix",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmptyWindowState(
    state: TimelineUiState,
    onSwitchToFull: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val window = state.selectedWindow
    val essentialEmptyButFullHasEntries =
        !state.familyMode && state.readingMode == ReadingMode.ESSENTIAL && state.fullCountForSelected > 0
    val message = when {
        essentialEmptyButFullHasEntries ->
            "No Essential picks for ${state.selectedWindowLabel} yet. Full mode has " +
                "${state.fullCountForSelected} ${if (state.fullCountForSelected == 1) "dua" else "duas"} " +
                "for this window."
        window == AdhkarWindow.FAJR_MORNING || window == AdhkarWindow.ASR_EVENING ->
            "The morning and evening adhkar are pending review before they can be split " +
                "into the Fajr and Asr windows."
        else ->
            "No reviewed entries for ${state.selectedWindowLabel} yet. Release builds " +
                "show only verified content."
    }

    Column(
        modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Nothing here yet", style = MaterialTheme.typography.titleMedium)
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (essentialEmptyButFullHasEntries) {
                    Button(onClick = onSwitchToFull) { Text("Switch to Full") }
                }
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
                "Choose your city (or use device location) in Settings and the timeline follows " +
                    "Fajr, Dhuhr, Asr, Maghrib and Isha where you are.",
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
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(Modifier.padding(start = 10.dp)) {
                Text("Unreviewed import (debug only)", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Entries imported from OpenDua are unverified pending scholar review of sources, " +
                        "gradings and virtue notes. Release builds show only verified entries.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
