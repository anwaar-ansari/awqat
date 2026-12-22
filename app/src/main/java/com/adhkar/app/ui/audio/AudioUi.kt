package com.adhkar.app.ui.audio

import com.adhkar.app.core.audio.AudioState
import com.adhkar.app.core.model.AdhkarEntry

/**
 * Per-card view of the app-wide player state. Speed and loop are shared
 * preferences; play state and progress belong to the active entry only.
 */
data class CardAudioState(
    val available: Boolean = false,
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val speed: Float = 1.0f,
    val loop: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val error: String? = null,
)

fun audioStateFor(entry: AdhkarEntry, state: AudioState): CardAudioState {
    val active = state.entryId == entry.id
    return CardAudioState(
        available = entry.audioPath != null,
        isActive = active,
        isPlaying = active && state.isPlaying,
        isPreparing = active && state.isPreparing,
        speed = state.speed,
        loop = state.loop,
        positionMs = if (active) state.positionMs else 0,
        durationMs = if (active) state.durationMs else 0,
        error = if (active) state.error else null,
    )
}
