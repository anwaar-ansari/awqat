package com.awqat.app.ui.timeline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awqat.app.core.model.AwqatEntry
import com.awqat.app.core.search.SearchText
import com.awqat.app.ui.audio.CardAudioState
import com.awqat.app.ui.components.EyebrowPill
import com.awqat.app.ui.components.OrnamentDivider
import com.awqat.app.ui.formatSpeed
import com.awqat.app.ui.humanizeLabel
import com.awqat.app.ui.theme.ArabicSerif
import com.awqat.app.ui.theme.DisplaySerifItalic

private const val WORD_TAG = "awqat_word"
private const val MAX_MEMORISE_LEVEL = 4

/**
 * The "Now" card — an editorial page for one dua: Amiri Arabic with tappable
 * words (tap a word for its meaning, memorise mode hides words gradually),
 * Instrument Serif transliteration, a star ornament, the meaning, audio pill
 * and a circular count ring. Tap anywhere on the card to count.
 */
@Composable
fun NowCard(
    entry: AwqatEntry,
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
    showCounter: Boolean = true,
    largeText: Boolean = false,
    hideMeta: Boolean = false,
    onShare: (() -> Unit)? = null,
) {
    val target = entry.repeatCount.coerceAtLeast(1)
    val done = count >= target
    val haptics = LocalHapticFeedback.current
    var whyExpanded by rememberSaveable(entry.id) { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    // Word-by-word / memorise state.
    val words = remember(entry.arabic) {
        entry.arabic.split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    var memoriseLevel by rememberSaveable(entry.id) { mutableStateOf(0) }
    var revealed by remember(entry.id) { mutableStateOf(emptySet<Int>()) }
    var selectedWord by remember(entry.id) { mutableStateOf<String?>(null) }
    val hiddenIndices = remember(memoriseLevel, words) { hiddenWordIndices(memoriseLevel, words.size) }
    val stillHidden = hiddenIndices.count { it !in revealed }
    val maskColor = colors.primary
    val maskBackground = colors.primary.copy(alpha = 0.12f)
    val annotatedArabic = remember(words, hiddenIndices, revealed, maskColor, maskBackground) {
        buildArabicWordText(words, hiddenIndices, revealed, maskColor, maskBackground)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.8f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(entry.id, done) {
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
                .padding(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Eyebrow row: category, variant, repeat badge, share, heart ──
            Row(verticalAlignment = Alignment.CenterVertically) {
                EyebrowPill(humanizeLabel(entry.category))
                if (entry.variant.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    EyebrowPill(
                        humanizeLabel(entry.variant),
                        background = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    )
                }
                Spacer(Modifier.weight(1f))
                if (target > 1) {
                    Text(
                        "×$target",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.tertiary,
                    )
                }
                if (onShare != null) {
                    IconButton(onClick = onShare) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = "Share dua card",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
                if (onToggleFavorite != null) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from favourites" else "Add to favourites",
                            tint = if (isFavorite) colors.primary else colors.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            // ── Arabic in Amiri, right-to-left, tappable words ──
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
                Text(
                    text = annotatedArabic,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                        .pointerInput(annotatedArabic) {
                            detectTapGestures { position ->
                                val layout = layoutResult ?: return@detectTapGestures
                                if (annotatedArabic.isEmpty()) return@detectTapGestures
                                val offset = layout.getOffsetForPosition(position)
                                    .coerceIn(0, annotatedArabic.length - 1)
                                val annotation = annotatedArabic
                                    .getStringAnnotations(WORD_TAG, offset, offset + 1)
                                    .firstOrNull() ?: return@detectTapGestures
                                val index = annotation.item.toIntOrNull() ?: return@detectTapGestures
                                if (index in hiddenIndices && index !in revealed) {
                                    revealed = revealed + index
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                } else {
                                    selectedWord = words.getOrNull(index)
                                }
                            }
                        },
                    style = TextStyle(
                        fontFamily = ArabicSerif,
                        fontSize = if (largeText) 44.sp else 36.sp,
                        lineHeight = if (largeText) 84.sp else 68.sp,
                        fontWeight = FontWeight.Normal,
                        color = colors.onSurface,
                    ),
                    onTextLayout = { layoutResult = it },
                )
            }

            // ── Memorise control ──
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = {
                        memoriseLevel = (memoriseLevel + 1) % (MAX_MEMORISE_LEVEL + 1)
                        revealed = emptySet()
                    },
                    shape = RoundedCornerShape(50),
                    color = colors.surfaceVariant.copy(alpha = 0.7f),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.VisibilityOff,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            memoriseLabel(memoriseLevel),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurface,
                        )
                    }
                }
                if (memoriseLevel > 0 && words.isNotEmpty()) {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        if (stillHidden > 0) {
                            "$stillHidden of ${words.size} hidden"
                        } else {
                            "All words shown"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            // ── Transliteration in Instrument Serif Italic ──
            if (showTransliteration && entry.transliteration.isNotBlank()) {
                Text(
                    text = entry.transliteration,
                    style = TextStyle(
                        fontFamily = DisplaySerifItalic,
                        fontStyle = FontStyle.Italic,
                        fontSize = if (largeText) 22.sp else 19.sp,
                        lineHeight = if (largeText) 32.sp else 28.sp,
                        color = colors.onSurfaceVariant,
                    ),
                )
            }

            // ── Meaning, below the star ornament ──
            if (showTranslation) {
                OrnamentDivider()
                Text(
                    text = entry.translation,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = if (largeText) 21.sp else 17.sp,
                        lineHeight = if (largeText) 34.sp else 28.sp,
                    ),
                    color = colors.onSurface.copy(alpha = 0.92f),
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
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            if (showCounter) {
                CounterPanel(
                    count = count,
                    target = target,
                    done = done,
                    hasNext = hasNext,
                    onReset = onReset,
                    onNext = onNext,
                )
            }

            if (!hideMeta) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (entry.source.isNotBlank()) {
                        Text(
                            entry.source,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp),
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Text(
                        if (entry.grading.isNotBlank()) "Grading: ${entry.grading}" else "Grading: not supplied by the bundled source",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp),
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }

    val meaningWord = selectedWord
    if (meaningWord != null) {
        val gloss = findWordMeaning(entry.wordMeanings, meaningWord)
        AlertDialog(
            onDismissRequest = { selectedWord = null },
            shape = MaterialTheme.shapes.extraLarge,
            containerColor = colors.surface,
            confirmButton = {
                TextButton(onClick = { selectedWord = null }) { Text("Close") }
            },
            title = {
                Text(
                    meaningWord,
                    style = TextStyle(
                        fontFamily = ArabicSerif,
                        fontSize = 30.sp,
                        lineHeight = 48.sp,
                        color = colors.onSurface,
                    ),
                )
            },
            text = {
                Text(
                    gloss ?: "No word-by-word meaning has been supplied for this word yet. " +
                        "Meanings appear once an approved source is added to the seed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            },
        )
    }
}

@Composable
private fun CounterPanel(
    count: Int,
    target: Int,
    done: Boolean,
    hasNext: Boolean,
    onReset: () -> Unit,
    onNext: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fraction = count.coerceAtMost(target).toFloat() / target.toFloat()
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceVariant.copy(alpha = 0.62f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(58.dp)) {
                    CircularProgressIndicator(
                        progress = { if (done) 1f else fraction },
                        modifier = Modifier.size(58.dp),
                        strokeWidth = 4.dp,
                        color = if (done) colors.tertiary else colors.primary,
                        trackColor = colors.outlineVariant.copy(alpha = 0.7f),
                        strokeCap = StrokeCap.Round,
                    )
                    if (done) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = "Complete",
                            tint = colors.tertiary,
                            modifier = Modifier.size(24.dp),
                        )
                    } else {
                        Text(
                            count.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            color = colors.onSurface,
                        )
                    }
                }
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                ) {
                    Text(
                        text = when {
                            done -> "Complete"
                            count > 0 -> "Counted $count of $target"
                            else -> "Tap the card to count"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                    )
                    Text(
                        text = when {
                            done -> "Move on whenever you're ready."
                            target > 1 -> "$count of $target repetitions"
                            else -> "Tap once when you've recited it."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (count > 0) {
                    TextButton(onClick = onReset) {
                        Text("Reset", color = colors.onSurfaceVariant)
                    }
                }
            }
            if (done && hasNext) {
                Button(
                    onClick = onNext,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text("Next dua")
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

/** Words hidden at a memorise level: 25%, 50%, 75%, or all (level 4). */
internal fun hiddenWordIndices(level: Int, wordCount: Int): Set<Int> {
    if (level <= 0 || wordCount <= 0) return emptySet()
    val hidden = when (level) {
        1 -> (0 until wordCount).filter { it % 4 == 3 }
        2 -> (0 until wordCount).filter { it % 2 == 1 }
        3 -> (0 until wordCount).filter { it % 4 != 0 }
        else -> (0 until wordCount).toList()
    }.toMutableSet()
    if (hidden.isEmpty()) hidden.add(wordCount - 1)
    return hidden
}

internal fun memoriseLabel(level: Int): String = when (level) {
    0 -> "Memorise"
    1 -> "Memorise · light"
    2 -> "Memorise · half"
    3 -> "Memorise · strong"
    else -> "Memorise · all hidden"
}

/** Builds the tappable word-by-word Arabic string with masked (hidden) words. */
internal fun buildArabicWordText(
    words: List<String>,
    hidden: Set<Int>,
    revealed: Set<Int>,
    maskColor: Color,
    maskBackground: Color,
): AnnotatedString = buildAnnotatedString {
    words.forEachIndexed { index, word ->
        val masked = index in hidden && index !in revealed
        pushStringAnnotation(tag = WORD_TAG, annotation = index.toString())
        if (masked) {
            withStyle(SpanStyle(color = maskColor, background = maskBackground, letterSpacing = 2.sp)) {
                append("••••")
            }
        } else {
            append(word)
        }
        pop()
        if (index != words.lastIndex) append(" ")
    }
}

/** Looks up a word's gloss exactly first, then by normalised form. */
internal fun findWordMeaning(meanings: Map<String, String>, word: String): String? {
    if (meanings.isEmpty()) return null
    meanings[word]?.let { return it }
    val target = SearchText.normalize(word)
    return meanings.entries.firstOrNull { SearchText.normalize(it.key) == target }?.value
}

@Composable
private fun AudioRow(
    audioState: CardAudioState,
    onToggle: () -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleLoop: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggle,
                    enabled = audioState.available && !audioState.isPreparing,
                ) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = when {
                            audioState.isPlaying -> "Pause recitation"
                            audioState.isPreparing -> "Loading recitation"
                            else -> "Play recitation"
                        },
                        tint = colors.primary,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = when {
                            audioState.error != null -> audioState.error
                            audioState.isPreparing -> "Loading…"
                            audioState.isPlaying -> "Playing"
                            audioState.isActive -> "Paused"
                            else -> "Listen"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                    )
                    Text(
                        "Recitation",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Surface(
                    onClick = onCycleSpeed,
                    shape = RoundedCornerShape(50),
                    color = colors.surface,
                    modifier = Modifier.semantics {
                        contentDescription = "Playback speed ${formatSpeed(audioState.speed)}"
                    },
                ) {
                    Text(
                        formatSpeed(audioState.speed),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface,
                    )
                }
                IconButton(onClick = onToggleLoop) {
                    Icon(
                        imageVector = Icons.Filled.Repeat,
                        contentDescription = if (audioState.loop) "Repeat on" else "Repeat off",
                        tint = if (audioState.loop) colors.tertiary else colors.onSurfaceVariant,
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
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .height(3.dp),
                    color = colors.primary,
                    trackColor = colors.outlineVariant.copy(alpha = 0.6f),
                    strokeCap = StrokeCap.Round,
                )
            }
        }
    }
}
