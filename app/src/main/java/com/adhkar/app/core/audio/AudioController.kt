package com.adhkar.app.core.audio

import android.content.Context
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AudioState(
    val entryId: String? = null,
    val audioPath: String? = null,
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val speed: Float = 1.0f,
    val loop: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val error: String? = null,
    /** True once the current track reached its natural end (drives auto-advance). */
    val completed: Boolean = false,
)

/**
 * Plays one bundled recitation at a time from assets/audio/...
 * Supports slower playback (1×, 0.75×, 0.5×) and looping for memorisation.
 * Single-player semantics: starting another entry replaces the current one.
 */
class AudioController(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(AudioState())
    val state: StateFlow<AudioState> = _state.asStateFlow()

    private var player: MediaPlayer? = null
    private var loadJob: Job? = null
    private var ticker: Job? = null

    /** Play/pause the given entry; switches tracks when another entry is active. */
    fun toggle(entryId: String, audioPath: String) {
        val current = _state.value
        if (current.entryId == entryId) {
            val mp = player
            when {
                mp == null && current.isPreparing -> return
                mp == null -> load(entryId, audioPath) // retry after an error
                current.isPlaying -> pause()
                else -> start()
            }
        } else {
            load(entryId, audioPath)
        }
    }

    fun pause() {
        val mp = player ?: return
        runCatching { mp.pause() }
        stopTicker()
        _state.update { it.copy(isPlaying = false) }
    }

    /** Stop playback and clear the active entry. */
    fun stop() {
        loadJob?.cancel()
        loadJob = null
        releasePlayer()
        _state.update {
            it.copy(
                entryId = null,
                audioPath = null,
                isPlaying = false,
                isPreparing = false,
                positionMs = 0,
                durationMs = 0,
                error = null,
                completed = false,
            )
        }
    }

    fun setSpeed(speed: Float) {
        _state.update { it.copy(speed = speed) }
        if (_state.value.isPlaying) applySpeedToPlayer(speed)
    }

    fun cycleSpeed() {
        val next = when (_state.value.speed) {
            1.0f -> 0.75f
            0.75f -> 0.5f
            else -> 1.0f
        }
        setSpeed(next)
    }

    fun setLoop(loop: Boolean) {
        _state.update { it.copy(loop = loop) }
        player?.let { runCatching { it.isLooping = loop } }
    }

    fun toggleLoop() {
        setLoop(!_state.value.loop)
    }

    private fun load(entryId: String, audioPath: String) {
        loadJob?.cancel()
        releasePlayer()
        _state.update {
            it.copy(
                entryId = entryId,
                audioPath = audioPath,
                isPlaying = false,
                isPreparing = true,
                positionMs = 0,
                durationMs = 0,
                error = null,
                completed = false,
            )
        }
        loadJob = scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val mp = MediaPlayer()
                    try {
                        appContext.assets.openFd(audioPath).use { afd ->
                            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        }
                        mp.prepare()
                        mp
                    } catch (t: Throwable) {
                        runCatching { mp.release() }
                        throw t
                    }
                }
            }
            result.onSuccess { mp ->
                if (_state.value.entryId != entryId) {
                    runCatching { mp.release() }
                    return@launch
                }
                player = mp
                runCatching { mp.isLooping = _state.value.loop }
                mp.setOnCompletionListener {
                    stopTicker()
                    _state.update {
                        it.copy(isPlaying = false, positionMs = it.durationMs, completed = true)
                    }
                }
                mp.setOnErrorListener { _, _, _ ->
                    stopTicker()
                    _state.update { it.copy(isPlaying = false, error = "Playback failed") }
                    true
                }
                _state.update { it.copy(isPreparing = false, durationMs = runCatching { mp.duration }.getOrDefault(0)) }
                start()
            }.onFailure {
                if (_state.value.entryId == entryId) {
                    _state.update {
                        it.copy(isPreparing = false, isPlaying = false, error = "Audio unavailable")
                    }
                }
            }
        }
    }

    private fun start() {
        val mp = player ?: return
        val started = runCatching {
            mp.isLooping = _state.value.loop
            mp.playbackParams = mp.playbackParams.setSpeed(_state.value.speed).setPitch(1.0f)
            mp.start()
        }
        if (started.isSuccess) {
            _state.update { it.copy(isPlaying = true, error = null, completed = false) }
            startTicker()
        } else {
            _state.update { it.copy(isPlaying = false, error = "Audio unavailable") }
        }
    }

    private fun applySpeedToPlayer(speed: Float) {
        val mp = player ?: return
        runCatching { mp.playbackParams = mp.playbackParams.setSpeed(speed).setPitch(1.0f) }
    }

    private fun startTicker() {
        stopTicker()
        ticker = scope.launch {
            while (isActive) {
                val mp = player
                if (mp != null) {
                    val position = runCatching { mp.currentPosition }.getOrDefault(0)
                    val duration = runCatching { mp.duration }.getOrDefault(0)
                    _state.update { it.copy(positionMs = position, durationMs = duration) }
                }
                delay(400)
            }
        }
    }

    private fun stopTicker() {
        ticker?.cancel()
        ticker = null
    }

    private fun releasePlayer() {
        stopTicker()
        player?.let { mp ->
            runCatching { mp.stop() }
            runCatching { mp.release() }
        }
        player = null
    }
}
