package com.example.player

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import com.example.data.AudioFileScanner
import com.example.model.EqualizerState
import com.example.model.MusicTrack
import kotlin.math.roundToInt

enum class ResumeResult {
    STARTED,
    DELAYED,
    FAILED,
    NOT_LOADED
}

class MusicPlayerEngine(
    private val context: Context,
    private val onPrepared: (durationMs: Long, positionMs: Long, isPlaying: Boolean) -> Unit,
    private val onCompletion: () -> Unit,
    private val onPlaybackError: (String) -> Unit
) {
    private var mediaPlayer: MediaPlayer? = null
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var currentEqState: EqualizerState = EqualizerState()
    private var isPrepared: Boolean = false
    private var playWhenPrepared: Boolean = true
    private var pendingSeekMs: Long? = null
    private var completionFiredForCurrent: Boolean = false

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private var resumeOnFocusGain: Boolean = false
    private var playbackDelayedByFocus: Boolean = false
    private var onFocusLostPause: ((isTransient: Boolean) -> Unit)? = null
    private var onFocusRegainedPlay: (() -> Unit)? = null

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                resumeOnFocusGain = false
                playbackDelayedByFocus = false
                if (isPlaying() || (playWhenPrepared && !isPrepared)) {
                    pauseInternal(clearTransientResume = true)
                    onFocusLostPause?.invoke(false)
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                val shouldResume = isPlaying() || (playWhenPrepared && !isPrepared)
                if (shouldResume) {
                    resumeOnFocusGain = true
                    pauseInternal(clearTransientResume = false)
                    onFocusLostPause?.invoke(true)
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                try {
                    mediaPlayer?.setVolume(0.35f, 0.35f)
                } catch (_: IllegalStateException) {
                }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                try {
                    mediaPlayer?.setVolume(1.0f, 1.0f)
                } catch (_: IllegalStateException) {
                }
                if (resumeOnFocusGain || playbackDelayedByFocus) {
                    resumeOnFocusGain = false
                    playbackDelayedByFocus = false
                    if (isPrepared && !isPlaying()) {
                        try {
                            mediaPlayer?.start()
                            onFocusRegainedPlay?.invoke()
                        } catch (_: IllegalStateException) {
                        }
                    } else if (!isPrepared) {
                        playWhenPrepared = true
                    }
                }
            }
        }
    }

    fun setOnFocusLostListener(listener: (isTransient: Boolean) -> Unit) {
        onFocusLostPause = listener
    }

    fun setOnFocusRegainedListener(listener: () -> Unit) {
        onFocusRegainedPlay = listener
    }

    fun playTrack(track: MusicTrack, autoPlay: Boolean = true, initialPositionMs: Long = 0L) {
        releasePlayerOnly()
        isPrepared = false
        playWhenPrepared = autoPlay
        pendingSeekMs = initialPositionMs.takeIf { it > 0L }
        completionFiredForCurrent = false
        resumeOnFocusGain = false
        playbackDelayedByFocus = false

        val player = MediaPlayer().apply {
            setWakeMode(context.applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            setOnPreparedListener { mp ->
                if (mediaPlayer !== mp) return@setOnPreparedListener
                isPrepared = true
                attachAudioEffects(mp.audioSessionId)
                val duration = try {
                    mp.duration.toLong().coerceAtLeast(track.durationMs).coerceAtLeast(0L)
                } catch (_: IllegalStateException) {
                    track.durationMs.coerceAtLeast(0L)
                }
                pendingSeekMs?.let { seekPos ->
                    try {
                        val safeSeek = if (duration > 0L) {
                            seekPos.coerceIn(0L, duration)
                        } else {
                            seekPos.coerceAtLeast(0L)
                        }
                        mp.seekTo(safeSeek.toInt())
                    } catch (_: IllegalStateException) {
                    }
                    pendingSeekMs = null
                }
                val started = if (playWhenPrepared) {
                    when (requestAudioFocusResult()) {
                        AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> {
                            try {
                                mp.setVolume(1.0f, 1.0f)
                                mp.start()
                                true
                            } catch (_: IllegalStateException) {
                                false
                            }
                        }
                        AudioManager.AUDIOFOCUS_REQUEST_DELAYED -> {
                            playbackDelayedByFocus = true
                            false
                        }
                        else -> false
                    }
                } else {
                    false
                }
                val safeCurrentPos = try {
                    mp.currentPosition.toLong().coerceAtLeast(0L)
                } catch (_: IllegalStateException) {
                    0L
                }
                onPrepared(duration, safeCurrentPos, started)
            }
            setOnCompletionListener { mp ->
                if (mediaPlayer === mp && isPrepared && !completionFiredForCurrent) {
                    completionFiredForCurrent = true
                    onCompletion()
                }
            }
            setOnErrorListener { mp, what, extra ->
                if (mediaPlayer === mp) {
                    cancelPendingFocus()
                    releasePlayerOnly()
                    onPlaybackError("Não foi possível reproduzir \"${track.title}\" (cód. $what/$extra)")
                }
                true
            }
        }

        try {
            val resolvedRawResId = if (track.rawResId != null) {
                AudioFileScanner.resolveBundledRawResId(track.id) ?: track.rawResId
            } else {
                null
            }
            if (resolvedRawResId != null) {
                context.resources.openRawResourceFd(resolvedRawResId).use { afd ->
                    player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
            } else {
                player.setDataSource(context, Uri.parse(track.uriString))
            }
            mediaPlayer = player
            player.prepareAsync()
        } catch (e: Exception) {
            cancelPendingFocus()
            player.release()
            mediaPlayer = null
            isPrepared = false
            onPlaybackError("Arquivo indisponível: ${track.title}")
        }
    }

    fun resume(): ResumeResult {
        val player = mediaPlayer ?: return ResumeResult.NOT_LOADED
        if (!isPrepared) {
            playWhenPrepared = true
            return ResumeResult.STARTED
        }
        return when (requestAudioFocusResult()) {
            AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> {
                resumeOnFocusGain = false
                playbackDelayedByFocus = false
                try {
                    player.setVolume(1.0f, 1.0f)
                    player.start()
                    ResumeResult.STARTED
                } catch (_: IllegalStateException) {
                    ResumeResult.FAILED
                }
            }
            AudioManager.AUDIOFOCUS_REQUEST_DELAYED -> {
                playbackDelayedByFocus = true
                ResumeResult.DELAYED
            }
            else -> ResumeResult.FAILED
        }
    }

    fun pause() {
        pauseInternal(clearTransientResume = true)
    }

    private fun pauseInternal(clearTransientResume: Boolean) {
        if (clearTransientResume) {
            resumeOnFocusGain = false
            playbackDelayedByFocus = false
        }
        playWhenPrepared = false
        if (!isPrepared) return
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (_: IllegalStateException) {
        }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceAtLeast(0L)
        if (!isPrepared) {
            pendingSeekMs = clamped
            return
        }
        try {
            mediaPlayer?.seekTo(clamped.toInt())
        } catch (_: IllegalStateException) {
        }
    }

    fun isPlaying(): Boolean {
        if (!isPrepared) return false
        return try {
            mediaPlayer?.isPlaying == true
        } catch (_: IllegalStateException) {
            false
        }
    }

    fun isAwaitingFocus(): Boolean = playbackDelayedByFocus || resumeOnFocusGain

    fun cancelPendingFocus() {
        resumeOnFocusGain = false
        playbackDelayedByFocus = false
        playWhenPrepared = false
    }

    fun currentPositionMs(): Long {
        if (!isPrepared) return pendingSeekMs ?: 0L
        return try {
            mediaPlayer?.currentPosition?.toLong()?.coerceAtLeast(0L) ?: 0L
        } catch (_: IllegalStateException) {
            0L
        }
    }

    fun durationMs(): Long {
        if (!isPrepared) return 0L
        return try {
            mediaPlayer?.duration?.toLong()?.coerceAtLeast(0L) ?: 0L
        } catch (_: IllegalStateException) {
            0L
        }
    }

    fun applyEqualizerState(state: EqualizerState) {
        currentEqState = state
        applyEffectsToSession()
    }

    private fun attachAudioEffects(sessionId: Int) {
        releaseEffectsOnly()
        try {
            equalizer = Equalizer(0, sessionId)
        } catch (_: Exception) {
            equalizer = null
        }
        try {
            bassBoost = BassBoost(0, sessionId)
        } catch (_: Exception) {
            bassBoost = null
        }
        applyEffectsToSession()
    }

    private fun applyEffectsToSession() {
        val state = currentEqState
        try {
            equalizer?.let { eq ->
                eq.enabled = state.enabled
                val bandCount = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minMb = range[0].toFloat()
                val maxMb = range[1].toFloat()
                for (i in 0 until bandCount) {
                    val db = state.bandLevelsDb.getOrElse(i) { 0f }
                    // Map -12..+12 dB UI range into device millibel range
                    val normalized = ((db + 12f) / 24f).coerceIn(0f, 1f)
                    val targetMb = (minMb + normalized * (maxMb - minMb)).roundToInt().toShort()
                    eq.setBandLevel(i.toShort(), targetMb)
                }
            }
        } catch (_: Exception) {
        }

        try {
            bassBoost?.let { boost ->
                boost.enabled = state.enabled && state.bassBoostStrength > 0
                if (boost.strengthSupported) {
                    boost.setStrength(state.bassBoostStrength.coerceIn(0, 1000).toShort())
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun requestAudioFocusResult(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAcceptsDelayedFocusGain(true)
                .setWillPauseWhenDucked(false)
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build().also { focusRequest = it }
            audioManager.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(focusChangeListener)
        }
    }

    private fun releaseEffectsOnly() {
        try {
            equalizer?.release()
        } catch (_: Exception) {
        }
        equalizer = null
        try {
            bassBoost?.release()
        } catch (_: Exception) {
        }
        bassBoost = null
    }

    private fun releasePlayerOnly() {
        isPrepared = false
        pendingSeekMs = null
        releaseEffectsOnly()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun release() {
        releasePlayerOnly()
        abandonAudioFocus()
    }
}
