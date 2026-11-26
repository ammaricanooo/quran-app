package com.ammaricano.quran.service

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class LoopMode(val label: String) {
    OFF("Off"),
    SINGLE("1x"),
    REPEAT3("3x"),
    INFINITE("∞")
}

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val currentUrl: String? = null,
    val playbackSpeed: Float = 1.0f,
    val loopMode: LoopMode = LoopMode.OFF,
    val currentAyatIndex: Int? = null
)

class AudioPlayerManager(context: Context) {
    private val exoPlayer = ExoPlayer.Builder(context).build()

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private var repeatCounter = 0
    var onAyatEndedCallback: (() -> Unit)? = null

    private val speedOptions = listOf(1.0f, 1.25f, 1.5f, 2.0f, 0.75f)

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playbackState.value = _playbackState.value.copy(isPlaying = isPlaying)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    val state = _playbackState.value
                    when (state.loopMode) {
                        LoopMode.SINGLE -> {
                            _playbackState.value = state.copy(loopMode = LoopMode.OFF)
                            exoPlayer.seekTo(0)
                            exoPlayer.play()
                        }
                        LoopMode.REPEAT3 -> {
                            if (repeatCounter < 2) {
                                repeatCounter++
                                exoPlayer.seekTo(0)
                                exoPlayer.play()
                            } else {
                                repeatCounter = 0
                                _playbackState.value = state.copy(isPlaying = false)
                                onAyatEndedCallback?.invoke()
                            }
                        }
                        LoopMode.INFINITE -> {
                            exoPlayer.seekTo(0)
                            exoPlayer.play()
                        }
                        LoopMode.OFF -> {
                            repeatCounter = 0
                            _playbackState.value = state.copy(isPlaying = false)
                            onAyatEndedCallback?.invoke()
                        }
                    }
                }
            }
        })
    }

    fun playAudio(url: String, title: String, subtitle: String, ayatIndex: Int? = null) {
        if (_playbackState.value.currentUrl == url && exoPlayer.playbackState != Player.STATE_IDLE) {
            if (exoPlayer.isPlaying) {
                exoPlayer.pause()
            } else {
                exoPlayer.play()
            }
            return
        }

        repeatCounter = 0
        exoPlayer.stop()
        val mediaItem = MediaItem.fromUri(url)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.setPlaybackSpeed(_playbackState.value.playbackSpeed)
        exoPlayer.prepare()
        exoPlayer.play()

        _playbackState.value = _playbackState.value.copy(
            isPlaying = true,
            title = title,
            subtitle = subtitle,
            currentUrl = url,
            currentAyatIndex = ayatIndex
        )
    }

    fun cyclePlaybackSpeed() {
        val current = _playbackState.value.playbackSpeed
        val idx = speedOptions.indexOf(current)
        val next = speedOptions[(idx + 1) % speedOptions.size]
        exoPlayer.setPlaybackSpeed(next)
        _playbackState.value = _playbackState.value.copy(playbackSpeed = next)
    }

    fun cycleLoopMode() {
        val modes = LoopMode.entries
        val next = modes[(_playbackState.value.loopMode.ordinal + 1) % modes.size]
        repeatCounter = 0
        _playbackState.value = _playbackState.value.copy(loopMode = next)
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            exoPlayer.play()
        }
    }

    fun stop() {
        repeatCounter = 0
        exoPlayer.stop()
        onAyatEndedCallback = null
        _playbackState.value = AudioPlaybackState(
            playbackSpeed = _playbackState.value.playbackSpeed,
            loopMode = _playbackState.value.loopMode
        )
    }

    fun release() {
        exoPlayer.release()
    }
}
