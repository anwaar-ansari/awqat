package com.adhkar.app.ui.timeline

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adhkar.app.core.model.AdhkarEntry
import com.adhkar.app.ui.audio.CardAudioState
import com.adhkar.app.ui.formatSpeed
import com.adhkar.app.ui.humanizeLabel

/**
 * The "Now" card: one dua at a time. Swipe (the surrounding pager) to move
 * to the next entry; tap anywhere on the card to count repetitions.
 * Arabic is laid out right-to-left.
 */
@Composable
fun NowCard(
    entry: AdhkarEntry,
    count: Int,
    hasNext: Boolean,
    onTap: () -> Unit,
    onReset: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    showTransliteration: Boolean = true,
    showTranslation: Boolean = true,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    audioState: CardAudioState = CardAudioState(),
    onAudioToggle: () -> Unit = {},
    onAudioCycleSpeed: () -> Unit = {},
    onAudioToggleLoop: () -> Unit = {},
) {
    val target = entry.repeatCount.coerceAtLeast(1)
    val done = count >= target
    val haptics = LocalHapticFeedback.current
    var whyExpanded by rememberSaveable(entry.id) { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(entry.id) {
                    detectTapGestures(
                        onTap = {
                            if (!done) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onTap()
                        },
                    )
                }
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                ) {
                    Text(
                        humanizeLabel(entry.category),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (entry.variant.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                    ) {
                        Text(
                            humanizeLabel(entry.variant),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                if (target > 1) {
                    Text(
                        "×$target",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (onToggleFavorite != null) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from favourites" else "Add to favourites",
                            tint = if (isFavorite) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }

            // Arabic: large, right-aligned, RTL layout regardless of app locale.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = entry.arabic,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    style = TextStyle(
                        fontSize = 30.sp,
                        lineHeight = 54.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                )
            }

            if (showTransliteration && entry.transliteration.isNotBlank()) {
                Text(
                    text = entry.transliteration,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (showTranslation) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Text(
                    text = entry.translation,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 26.sp),
                )
            }

            if (audioState.available || audioState.error != null) {
                AudioRow(
                    audioState = audioState,
                    onToggle = onAudioToggle,
                    onCycleSpeed = onAudioCycleSpeed,
                    onToggleLoop = onAudioToggleLoop,
                )
            }

            if (entry.virtueNote.isNotBlank()) {
                TextButton(
                    onClick = { whyExpanded = !whyExpanded },
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text(if (whyExpanded) "Hide “Why say this?”" else "Why say this?")
                }
                if (whyExpanded) {
                    Text(
                        entry.virtueNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (done) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = when {
                                done -> "Complete ✓"
                                count > 0 -> "Counted $count of $target"
                                target > 1 -> "Tap the card to count · $target needed"
                                else -> "Tap the card to count"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        if (count > 0) {
                            TextButton(onClick = onReset) { Text("Reset") }
                        }
                    }
                    if (target > 1) {
                        LinearProgressIndicator(
                            progress = { count.coerceAtMost(target).toFloat() / target.toFloat() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (done && hasNext) {
                        Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                            Text("Next dua")
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (entry.source.isNotBlank()) {
                    Text(
                        "Source: ${entry.source}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    if (entry.grading.isNotBlank()) "Grading: ${entry.grading}" else "Grading: pending scholar review",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AudioRow(
    audioState: CardAudioState,
    onToggle: () -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleLoop: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onToggle, enabled = audioState.available && !audioState.isPreparing) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = when {
                            audioState.isPlaying -> "Pause recitation"
                            audioState.isPreparing -> "Loading recitation"
                            else -> "Play recitation"
                        },
                    )
                }
                Text(
                    text = when {
                        audioState.error != null -> audioState.error
                        audioState.isPreparing -> "Loading…"
                        audioState.isPlaying -> "Playing"
                        audioState.isActive -> "Paused"
                        else -> "Listen"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onCycleSpeed,
                    modifier = Modifier.semantics { contentDescription = "Playback speed ${formatSpeed(audioState.speed)}" },
                ) {
                    Text(formatSpeed(audioState.speed))
                }
                IconButton(onClick = onToggleLoop) {
                    Icon(
                        imageVector = Icons.Filled.Repeat,
                        contentDescription = if (audioState.loop) "Repeat on" else "Repeat off",
                        tint = if (audioState.loop) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
            if (audioState.isActive && audioState.durationMs > 0) {
                val fraction = (audioState.positionMs.toFloat() / audioState.durationMs.toFloat())
                    .coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .height(3.dp),
                )
            }
        }
    }
}
