package com.example.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.MusicTrack

object PlaybackControlBridge {
    @Volatile
    var currentTrack: MusicTrack? = null

    @Volatile
    var currentAlbumArt: Bitmap? = null

    @Volatile
    var isPlaying: Boolean = false

    @Volatile
    var keepForeground: Boolean = false

    @Volatile
    var positionMs: Long = 0L

    @Volatile
    var onPlay: (() -> Unit)? = null

    @Volatile
    var onPause: (() -> Unit)? = null

    @Volatile
    var onTogglePlayPause: (() -> Unit)? = null

    @Volatile
    var onNext: (() -> Unit)? = null

    @Volatile
    var onPrevious: (() -> Unit)? = null

    @Volatile
    var onSeekTo: ((Long) -> Unit)? = null

    @Volatile
    var onStop: (() -> Unit)? = null
}

class BrisaPlaybackService : Service() {

    private var mediaSession: MediaSession? = null
    private var isInForeground: Boolean = false
    private var noisyReceiverRegistered: Boolean = false
    private var lastSourceArt: Bitmap? = null
    private var lastScaledArt: Bitmap? = null

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                if (PlaybackControlBridge.isPlaying) {
                    PlaybackControlBridge.onPause?.invoke()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        activeInstance = this
        isServiceRunning = true
        ensureNotificationChannel(this)
        registerNoisyReceiver()
        mediaSession = MediaSession(this, "BrisaMusicaSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    PlaybackControlBridge.onPlay?.invoke()
                }

                override fun onPause() {
                    PlaybackControlBridge.onPause?.invoke()
                }

                override fun onSkipToNext() {
                    PlaybackControlBridge.onNext?.invoke()
                }

                override fun onSkipToPrevious() {
                    PlaybackControlBridge.onPrevious?.invoke()
                }

                override fun onSeekTo(pos: Long) {
                    PlaybackControlBridge.onSeekTo?.invoke(pos.coerceAtLeast(0L))
                }

                override fun onStop() {
                    PlaybackControlBridge.onStop?.invoke()
                    stopPlaybackNotification()
                }
            })
            isActive = true
        }
    }

    private fun registerNoisyReceiver() {
        if (noisyReceiverRegistered) return
        try {
            val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            ContextCompat.registerReceiver(
                this,
                becomingNoisyReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            noisyReceiverRegistered = true
        } catch (_: Exception) {
        }
    }

    private fun unregisterNoisyReceiver() {
        if (!noisyReceiverRegistered) return
        try {
            unregisterReceiver(becomingNoisyReceiver)
        } catch (_: Exception) {
        }
        noisyReceiverRegistered = false
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE -> PlaybackControlBridge.onTogglePlayPause?.invoke()
            ACTION_PREV -> PlaybackControlBridge.onPrevious?.invoke()
            ACTION_NEXT -> PlaybackControlBridge.onNext?.invoke()
            ACTION_STOP -> {
                PlaybackControlBridge.onStop?.invoke()
                stopPlaybackNotification()
            }
            ACTION_SYNC, null -> updateNotificationAndState()
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        unregisterNoisyReceiver()
        if (activeInstance === this) activeInstance = null
        isInForeground = false
        isServiceRunning = false
        mediaSession?.isActive = false
        mediaSession?.release()
        mediaSession = null
        lastSourceArt = null
        lastScaledArt = null
    }

    private fun updateNotificationAndState() {
        val track = PlaybackControlBridge.currentTrack
        if (track == null) {
            stopPlaybackNotification()
            return
        }
        val playing = PlaybackControlBridge.isPlaying
        val keepFg = playing || PlaybackControlBridge.keepForeground
        val scaledArt = PlaybackControlBridge.currentAlbumArt?.let { scaleDownForNotification(it) }

        updateMediaSession(track, playing, scaledArt)
        val notification = buildNotification(track, playing, scaledArt)

        if (keepFg) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
                isInForeground = true
            } catch (_: Exception) {
                notifySilently(notification)
            }
        } else {
            if (isInForeground) {
                stopForeground(STOP_FOREGROUND_DETACH)
                isInForeground = false
            }
            notifySilently(notification)
        }
    }

    private fun scaleDownForNotification(bitmap: Bitmap, maxDim: Int = 256): Bitmap {
        if (lastSourceArt === bitmap) {
            lastScaledArt?.let { return it }
        }
        val largest = maxOf(bitmap.width, bitmap.height)
        val result = if (largest <= maxDim || largest <= 0) {
            bitmap
        } else {
            val ratio = maxDim.toFloat() / largest.toFloat()
            val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
            val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
            try {
                Bitmap.createScaledBitmap(bitmap, w, h, true)
            } catch (_: Exception) {
                bitmap
            }
        }
        lastSourceArt = bitmap
        lastScaledArt = result
        return result
    }

    private fun stopPlaybackNotification() {
        if (isInForeground) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            isInForeground = false
        } else {
            val nm = getSystemService(NotificationManager::class.java)
            nm?.cancel(NOTIFICATION_ID)
        }
        isServiceRunning = false
        stopSelf()
    }

    private fun notifySilently(notification: Notification) {
        try {
            val nm = getSystemService(NotificationManager::class.java)
            nm?.notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }

    private fun updateMediaSession(track: MusicTrack, playing: Boolean, art: Bitmap?) {
        val session = mediaSession ?: return
        val metadataBuilder = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, track.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, track.artist)
            .putString(MediaMetadata.METADATA_KEY_ALBUM, track.album)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, track.durationMs.coerceAtLeast(0L))
        if (art != null) {
            metadataBuilder.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art)
        }
        session.setMetadata(metadataBuilder.build())

        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_SEEK_TO or
            PlaybackState.ACTION_STOP

        val state = if (playing) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(
                    state,
                    PlaybackControlBridge.positionMs.coerceAtLeast(0L),
                    if (playing) 1f else 0f
                )
                .build()
        )
    }

    private fun refreshPlaybackPositionOnly(positionMs: Long, playing: Boolean) {
        val session = mediaSession ?: return
        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_SEEK_TO or
            PlaybackState.ACTION_STOP
        val state = if (playing) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(state, positionMs.coerceAtLeast(0L), if (playing) 1f else 0f)
                .build()
        )
    }

    private fun buildNotification(
        track: MusicTrack,
        playing: Boolean,
        art: Bitmap?
    ): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevAction = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_notif_prev),
            getString(R.string.cd_previous),
            servicePendingIntent(ACTION_PREV, 1)
        ).build()

        val playPauseAction = Notification.Action.Builder(
            Icon.createWithResource(
                this,
                if (playing) R.drawable.ic_notif_pause else R.drawable.ic_notif_play
            ),
            getString(if (playing) R.string.notif_action_pause else R.string.notif_action_play),
            servicePendingIntent(ACTION_TOGGLE, 2)
        ).build()

        val nextAction = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_notif_next),
            getString(R.string.cd_next),
            servicePendingIntent(ACTION_NEXT, 3)
        ).build()

        val closeAction = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_notif_close),
            getString(R.string.notif_action_close),
            servicePendingIntent(ACTION_STOP, 4)
        ).build()

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        val mediaStyle = Notification.MediaStyle()
            .setMediaSession(mediaSession?.sessionToken)
            .setShowActionsInCompactView(0, 1, 2)

        builder
            .setSmallIcon(R.drawable.ic_stat_music)
            .setContentTitle(track.title)
            .setContentText(track.artist)
            .setSubText(track.album)
            .setContentIntent(contentIntent)
            .setDeleteIntent(servicePendingIntent(ACTION_STOP, 5))
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setOngoing(playing)
            .setStyle(mediaStyle)
            .addAction(prevAction)
            .addAction(playPauseAction)
            .addAction(nextAction)
            .addAction(closeAction)

        if (art != null) {
            builder.setLargeIcon(art)
        }

        return builder.build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, BrisaPlaybackService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val CHANNEL_ID = "brisa_playback_channel"
        private const val NOTIFICATION_ID = 1001

        private const val ACTION_SYNC = "com.example.action.SYNC"
        private const val ACTION_TOGGLE = "com.example.action.TOGGLE"
        private const val ACTION_PREV = "com.example.action.PREV"
        private const val ACTION_NEXT = "com.example.action.NEXT"
        private const val ACTION_STOP = "com.example.action.STOP"

        @Volatile
        private var isServiceRunning: Boolean = false

        @Volatile
        private var activeInstance: BrisaPlaybackService? = null

        fun ensureNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(NotificationManager::class.java) ?: return
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.notif_channel_playback_name),
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = context.getString(R.string.notif_channel_playback_desc)
                        setShowBadge(false)
                        lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        }

        fun sync(
            context: Context,
            track: MusicTrack?,
            isPlaying: Boolean,
            albumArt: Bitmap?,
            keepForeground: Boolean = false,
            positionMs: Long = PlaybackControlBridge.positionMs
        ) {
            PlaybackControlBridge.currentTrack = track
            PlaybackControlBridge.isPlaying = isPlaying
            PlaybackControlBridge.keepForeground = keepForeground
            PlaybackControlBridge.currentAlbumArt = albumArt
            PlaybackControlBridge.positionMs = positionMs.coerceAtLeast(0L)

            if (track == null) {
                stop(context)
                return
            }

            val intent = Intent(context, BrisaPlaybackService::class.java).apply {
                action = ACTION_SYNC
            }

            if (isPlaying || (keepForeground && isServiceRunning)) {
                try {
                    isServiceRunning = true
                    ContextCompat.startForegroundService(context, intent)
                } catch (_: Exception) {
                    isServiceRunning = false
                }
            } else if (isServiceRunning) {
                try {
                    context.startService(intent)
                } catch (_: Exception) {
                }
            }
        }

        fun updatePosition(positionMs: Long, isPlaying: Boolean) {
            PlaybackControlBridge.positionMs = positionMs.coerceAtLeast(0L)
            activeInstance?.refreshPlaybackPositionOnly(positionMs, isPlaying)
        }

        fun stop(context: Context) {
            PlaybackControlBridge.isPlaying = false
            if (isServiceRunning) {
                try {
                    context.stopService(Intent(context, BrisaPlaybackService::class.java))
                } catch (_: Exception) {
                }
                isServiceRunning = false
            }
        }
    }
}
