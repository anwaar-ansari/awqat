package com.awqat.app.ui.timeline

import android.content.Context
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.awqat.app.AppContainer
import com.awqat.app.core.audio.AudioController
import com.awqat.app.core.audio.AudioState
import com.awqat.app.core.model.AwqatWindow
import com.awqat.app.core.settings.ReadingMode
import com.awqat.app.core.share.DuaCardSharer
import com.awqat.app.core.situational.SituationalSet
import com.awqat.app.ui.audio.audioStateFor
import com.awqat.app.ui.components.ArrowLink
import com.awqat.app.ui.components.Kicker
import com.awqat.app.ui.components.Sparkles
import com.awqat.app.ui.shortWindowLabel
import com.awqat.app.ui.theme.SkyBackdrop
import com.awqat.app.ui.theme.skySpecFor
import com.awqat.app.ui.theme.textColor
import kotlinx.coroutines.launch
import java.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    container: AppContainer,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
    onOpenTasbih: () -> Unit = {},
    onOpenRoutines: () -> Unit = {},
    onOpenPrivateDuas: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenSituation: (SituationalSet) -> Unit = {},
    onOpenCommute: () -> Unit = {},
    onOpenHandsFree: () -> Unit = {},
    onOpenMasjid: () -> Unit = {},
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
                if (!state.loading) ChooseCityCard(onOpenSettings)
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

        ExtendedFloatingActionButton(
            onClick = { showSituations = true },
            shape = RoundedCornerShape(50),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 14.dp),
        ) {
            Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Situations", style = MaterialTheme.typography.labelLarge)
        }
    }

    if (showSituations) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSituations = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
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
            Column(Modifier.padding(start = 22.dp, end = 22.dp, top = 2.dp, bottom = 10.dp)) {
                Kicker("Explore")
                Text("Where are you right now?", style = MaterialTheme.typography.titleLarge)
            }
        }
        items(SituationalSet.entries, key = { it.id }) { set ->
            SheetRow(
                icon = iconFor(set),
                title = set.title,
                subtitle = set.subtitle,
                onClick = {
                    onDismiss()
                    onOpenSituation(set)
                },
            )
        }
        item {
            HorizontalDivider(Modifier.padding(horizontal = 22.dp, vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                "MODES",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.8.sp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 22.dp, top = 4.dp, bottom = 4.dp),
            )
        }
        item {
            SheetRow(
                icon = Icons.Filled.DirectionsCar,
                title = "Commute mode",
                subtitle = "Large text; recitation plays and moves on by itself",
                onClick = {
                    onDismiss()
                    onOpenCommute()
                },
            )
        }
        item {
            SheetRow(
                icon = Icons.Filled.Headphones,
                title = "Hands-free listening",
                subtitle = "An auto-advancing queue of the recorded duas for this window",
                onClick = {
                    onDismiss()
                    onOpenHandsFree()
                },
            )
        }
        item {
            SheetRow(
                icon = Icons.Filled.VolumeOff,
                title = "Masjid mode",
                subtitle = "Silence audio and pause reminders while you are in the masjid",
                onClick = {
                    onDismiss()
                    onOpenMasjid()
                },
            )
        }
    }
}

@Composable
private fun SheetRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    ListItem(
        leadingContent = {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
        },
        headlineContent = { Text(title, style = MaterialTheme.typography.titleMedium) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .clickable(onClick = onClick),
    )
}

private fun iconFor(set: SituationalSet): ImageVector = when (set) {
    SituationalSet.TRAVEL -> Icons.Filled.FlightTakeoff
    SituationalSet.RAIN -> Icons.Filled.WaterDrop
    SituationalSet.ILLNESS -> Icons.Filled.Healing
    SituationalSet.ANXIETY -> Icons.Filled.Spa
    SituationalSet.EXAMS -> Icons.Filled.School
    SituationalSet.TWO_MINUTES -> Icons.Filled.Timer
    SituationalSet.RAMADAN -> Icons.Filled.NightsStay
    SituationalSet.FRIDAY -> Icons.Filled.Star
    SituationalSet.DHUL_HIJJAH -> Icons.Filled.WbSunny
    SituationalSet.HAJJ_UMRAH -> Icons.Filled.Public
    SituationalSet.NO_SALAH -> Icons.Filled.Replay
}

@Composable
private fun TimelineHeader(
    state: TimelineUiState,
    onOpenTasbih: () -> Unit,
    onOpenRoutines: () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val window = state.currentWindow ?: AwqatWindow.ISHA_SLEEP
    val spec = remember(window, dark) { skySpecFor(window, dark) }
    val text = spec.textColor()

    SkyBackdrop(
        window = window,
        dark = dark,
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 22.dp, end = 18.dp, top = 10.dp, bottom = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✦", color = if (spec.lightText) Color(0xFFF3D48A) else MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Awqat",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Medium),
                        color = text,
                    )
                }
                Spacer(Modifier.weight(1f))
                HeaderPill(label = "Tasbih", icon = Icons.Filled.TouchApp, textColor = text, onClick = onOpenTasbih)
                Spacer(Modifier.width(8.dp))
                HeaderPill(label = "Routines", icon = Icons.AutoMirrored.Filled.List, textColor = text, onClick = onOpenRoutines)
            }

            Spacer(Modifier.weight(1f))

            state.locationLabel?.let {
                Text(
                    it,
                    color = text.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                Text(
                    "NOW",
                    color = text.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.6.sp, fontWeight = FontWeight.SemiBold),
                )
                if (state.currentWindowTimeLabel.isNotEmpty()) {
                    Text(
                        "   ${state.currentWindowTimeLabel}",
                        color = text.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.4.sp),
                    )
                }
            }
            Text(
                state.currentWindowLabel,
                color = text,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 42.sp,
                    lineHeight = 44.sp,
                    letterSpacing = (-0.4).sp,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(0.90f),
            )
            if (state.estimated) {
                Text(
                    "Estimated times — calculation fell back for this location",
                    color = text.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun HeaderPill(
    label: String,
    icon: ImageVector,
    textColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = textColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.18f)),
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
                modifier = Modifier.size(17.dp),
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
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SingleChoiceSegmentedButtonRow {
            SegmentedButton(
                selected = state.readingMode == ReadingMode.ESSENTIAL,
                onClick = { onMode(ReadingMode.ESSENTIAL) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colors.primary,
                    activeContentColor = colors.onPrimary,
                    inactiveContainerColor = colors.surface,
                    inactiveContentColor = colors.onSurfaceVariant,
                    inactiveBorderColor = colors.outlineVariant,
                ),
                label = { Text("Essential") },
            )
            SegmentedButton(
                selected = state.readingMode == ReadingMode.FULL,
                onClick = { onMode(ReadingMode.FULL) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colors.primary,
                    activeContentColor = colors.onPrimary,
                    inactiveContainerColor = colors.surface,
                    inactiveContentColor = colors.onSurfaceVariant,
                    inactiveBorderColor = colors.outlineVariant,
                ),
                label = { Text("Full") },
            )
        }
        Spacer(Modifier.weight(1f))
        if (!state.isViewingNow) {
            ArrowLink(text = "Back to now", onClick = onBackToNow)
        }
    }
}

@Composable
private fun FamilyModeNote() {
    Text(
        "Family mode · Essential duas, larger text · change it in Settings",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
    )
}

@Composable
private fun WindowChipsRow(state: TimelineUiState, onSelect: (AwqatWindow) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 4.dp),
    ) {
        items(state.chips, key = { it.window.id }) { chip ->
            val selected = chip.window == state.selectedWindow
            Surface(
                onClick = { onSelect(chip.window) },
                shape = RoundedCornerShape(50),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (chip.isCurrent && !selected) {
                        Box(
                            Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(shortWindowLabel(chip.window), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        chip.count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = (if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.8f),
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivateDuasCard(count: Int, preview: String?, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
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
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text("Open ?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun RecapCard(count: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Today's recap: $count ${if (count == 1) "dua" else "duas"} completed — a quiet note, not a score.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            Text("Calendar ?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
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

    Column(
        modifier
            .fillMaxWidth()
            .padding(bottom = 62.dp),
    ) {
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
                    .padding(vertical = 6.dp),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (entries.size in 2..10) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(entries.size) { index ->
                        Box(
                            Modifier
                                .size(if (index == pagerState.currentPage) 7.dp else 5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == pagerState.currentPage) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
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
        window == AwqatWindow.FAJR_MORNING || window == AwqatWindow.ASR_EVENING ->
            "The morning and evening adhkar are pending review before they can be split " +
                "into the Fajr and Asr windows."
        else ->
            "No reviewed entries for ${state.selectedWindowLabel} yet. Release builds " +
                "show only verified content."
    }

    Column(
        modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 70.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Kicker("This window", modifier = Modifier.weight(1f))
                    Sparkles(
                        modifier = Modifier.size(58.dp),
                        color = MaterialTheme.colorScheme.primary,
                        secondary = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f),
                    )
                }
                Text("Nothing here yet", style = MaterialTheme.typography.headlineSmall)
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (essentialEmptyButFullHasEntries) {
                    Button(onClick = onSwitchToFull, shape = RoundedCornerShape(50)) { Text("Switch to Full") }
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Kicker("Welcome")
            Text("Anchor your day to prayer times", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Choose your city (or use device location) in Settings and the timeline follows " +
                    "Fajr, Dhuhr, Asr, Maghrib and Isha where you are.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onOpenSettings, shape = RoundedCornerShape(50)) { Text("Open Settings") }
        }
    }
}

@Composable
private fun UnverifiedBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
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
                    "Some entries are unverified. Release builds show only verified entries.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
