package com.hafiz.quran.data.player

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlayerState(
    val isPlaying: Boolean = false,
    val currentSurahId: Int = 0,
    val currentSectionId: Int = 0,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val playbackSpeed: Float = 1f,
    val repeatCount: Int = 0,
    val currentRepeat: Int = 0,
    val error: String? = null
)

class AudioPlayerManager(private val context: Context) {

    private var exoPlayer: ExoPlayer? = null

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private var repeatTotal = 0
    private var currentRepeatCount = 0
    private var onSectionComplete: (() -> Unit)? = null

    private var serviceStarted = false

    private fun getOrCreatePlayer(): ExoPlayer {
        return exoPlayer ?: ExoPlayer.Builder(context).build().also { player ->
            exoPlayer = player
            player.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        handlePlaybackEnded()
                    }
                    updatePositionState()
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _playerState.value = _playerState.value.copy(isPlaying = isPlaying)
                    updatePositionState()
                }
            })
        }
    }

    /**
     * Start the MediaSessionService so that a media notification appears
     * with play/pause/skip controls when the app is in the background.
     */
    private fun ensureServiceStarted() {
        val player = exoPlayer ?: return
        // Share the player instance with the service via companion object
        AudioPlayerService.sharedPlayer = player
        val intent = Intent(context, AudioPlayerService::class.java)
        if (!serviceStarted) {
            // First time: start the foreground service
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            serviceStarted = true
        } else {
            // Subsequent plays: re-send start command so service picks up new player/session
            context.startService(intent)
        }
    }

    private fun stopService() {
        if (serviceStarted) {
            val intent = Intent(context, AudioPlayerService::class.java)
            context.stopService(intent)
            serviceStarted = false
        }
    }

    private fun updatePositionState() {
        exoPlayer?.let { player ->
            _playerState.value = _playerState.value.copy(
                currentPosition = player.currentPosition.coerceAtLeast(0L),
                duration = player.duration.coerceAtLeast(0L)
            )
        }
    }

    @OptIn(UnstableApi::class)
    fun play(
        surahId: Int,
        sectionId: Int,
        audioFileName: String,
        repeat: Int = 0,
        surahName: String? = null,
        sectionInfo: String? = null,
        onComplete: (() -> Unit)? = null
    ) {
        val player = getOrCreatePlayer()
        repeatTotal = repeat
        currentRepeatCount = 0
        onSectionComplete = onComplete

        // Try to load from raw resources first (for bundled audio)
        val resId = context.resources.getIdentifier(audioFileName, "raw", context.packageName)

        if (resId != 0) {
            val uri = RawResourceDataSource.buildRawResourceUri(resId)

            // Build MediaItem with metadata so the notification shows surah info
            val metadata = MediaMetadata.Builder()
                .setTitle(surahName ?: "Quran")
                .setArtist(sectionInfo ?: "Hafiz Quran")
                .setDisplayTitle(surahName ?: "Quran")
                .build()

            val mediaItem = MediaItem.Builder()
                .setUri(uri)
                .setMediaMetadata(metadata)
                .build()

            player.setMediaItem(mediaItem)
        } else {
            _playerState.value = _playerState.value.copy(
                error = "Audio file not found: $audioFileName",
                isPlaying = false
            )
            return
        }

        player.prepare()
        player.play()

        // Start service AFTER playback begins so Media3 can promote to foreground
        ensureServiceStarted()

        _playerState.value = _playerState.value.copy(
            currentSurahId = surahId,
            currentSectionId = sectionId,
            repeatCount = repeat,
            currentRepeat = 0,
            isPlaying = true,
            error = null
        )
    }

    private fun handlePlaybackEnded() {
        if (repeatTotal > 0 && currentRepeatCount < repeatTotal - 1) {
            currentRepeatCount++
            _playerState.value = _playerState.value.copy(currentRepeat = currentRepeatCount)
            exoPlayer?.seekTo(0)
            exoPlayer?.play()
        } else {
            _playerState.value = _playerState.value.copy(isPlaying = false)
            onSectionComplete?.invoke()
        }
    }

    fun togglePlayPause() {
        exoPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
            } else {
                player.play()
            }
        }
    }

    fun seekTo(position: Long) {
        exoPlayer?.seekTo(position)
        updatePositionState()
    }

    fun seekForward(ms: Long = 10_000) {
        exoPlayer?.let { player ->
            val newPos = (player.currentPosition + ms).coerceAtMost(player.duration)
            player.seekTo(newPos)
            updatePositionState()
        }
    }

    fun seekBackward(ms: Long = 10_000) {
        exoPlayer?.let { player ->
            val newPos = (player.currentPosition - ms).coerceAtLeast(0)
            player.seekTo(newPos)
            updatePositionState()
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        exoPlayer?.setPlaybackSpeed(speed)
        _playerState.value = _playerState.value.copy(playbackSpeed = speed)
    }

    fun setRepeatCount(count: Int) {
        repeatTotal = count
        _playerState.value = _playerState.value.copy(repeatCount = count)
    }

    fun getCurrentPosition(): Long = exoPlayer?.currentPosition ?: 0L

    fun getDuration(): Long = exoPlayer?.duration ?: 0L

    fun stop() {
        exoPlayer?.stop()
        _playerState.value = PlayerState()
        stopService()
    }

    fun release() {
        stopService()
        exoPlayer?.release()
        exoPlayer = null
        _playerState.value = PlayerState()
    }
}
