package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.AudioFileScanner
import com.example.data.BrisaDatabase
import com.example.data.PlayerPreferences
import com.example.data.PlaylistEntity
import com.example.data.TrackEntity
import com.example.model.AppThemeMode
import com.example.model.EqualizerPreset
import com.example.model.EqualizerState
import com.example.model.MusicTrack
import com.example.model.Playlist
import com.example.model.RepeatMode
import com.example.player.BrisaPlaybackService
import com.example.player.MusicPlayerEngine
import com.example.player.PlaybackControlBridge
import com.example.player.ResumeResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

enum class PlayerDestination {
    DASHBOARD,
    NOW_PLAYING,
    PLAYLISTS,
    EQUALIZER,
    SETTINGS
}

data class BrisaPlayerUiState(
    val currentDestination: PlayerDestination = PlayerDestination.DASHBOARD,
    val libraryTracks: List<MusicTrack> = emptyList(),
    val recentTracks: List<MusicTrack> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val queue: List<MusicTrack> = emptyList(),
    val currentTrack: MusicTrack? = null,
    val currentAlbumArt: Bitmap? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.ALL,
    val equalizer: EqualizerState = EqualizerState(),
    val themeMode: AppThemeMode = AppThemeMode.PASTEL_LIGHT,
    val sleepTimerRemainingSec: Int? = null,
    val sleepTimerSelectedMinutes: Int? = null,
    val isScanning: Boolean = false,
    val statusMessage: String? = null
)

class MusicPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val database: BrisaDatabase = Room.databaseBuilder(
        application,
        BrisaDatabase::class.java,
        "brisa_musica_db"
    ).build()

    private val trackDao = database.trackDao()
    private val playlistDao = database.playlistDao()
    private val preferences = PlayerPreferences(application)

    private val _playbackState = MutableStateFlow(PlaybackInternalState())
    private val _destination = MutableStateFlow(PlayerDestination.DASHBOARD)
    private val _liveEqualizer = MutableStateFlow<EqualizerState?>(null)
    private val destinationHistory = mutableListOf<PlayerDestination>()

    private var positionTickerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var eqSaveJob: Job? = null
    private var albumArtJob: Job? = null
    private var consecutiveErrors: Int = 0
    private var lastSavedPosTick: Int = 0
    private var pendingResumePositionMs: Long? = null

    private data class PlaybackInternalState(
        val queue: List<MusicTrack> = emptyList(),
        val currentTrack: MusicTrack? = null,
        val currentAlbumArt: Bitmap? = null,
        val isPlaying: Boolean = false,
        val isPreparing: Boolean = false,
        val isPausedByTransientFocus: Boolean = false,
        val positionMs: Long = 0L,
        val durationMs: Long = 0L,
        val isShuffleEnabled: Boolean = false,
        val repeatMode: RepeatMode = RepeatMode.ALL,
        val sleepTimerRemainingSec: Int? = null,
        val sleepTimerSelectedMinutes: Int? = null,
        val isScanning: Boolean = false,
        val statusMessage: String? = null
    )

    private val engine: MusicPlayerEngine = MusicPlayerEngine(
        context = application,
        onPrepared = { preparedDuration, preparedPos, actuallyPlaying ->
            consecutiveErrors = 0
            _playbackState.update {
                it.copy(
                    durationMs = preparedDuration,
                    positionMs = preparedPos,
                    isPlaying = actuallyPlaying,
                    isPreparing = false,
                    isPausedByTransientFocus = false
                )
            }
            BrisaPlaybackService.updatePosition(preparedPos, actuallyPlaying)
            if (actuallyPlaying) {
                startPositionTicker()
            } else {
                stopPositionTicker()
            }
        },
        onCompletion = {
            handleTrackCompleted()
        },
        onPlaybackError = { errorMsg ->
            stopPositionTicker()
            val pb = _playbackState.value
            val queueSize = pb.queue.size
            val canAutoSkip = queueSize > 1 && consecutiveErrors < (queueSize - 1).coerceAtMost(5)
            consecutiveErrors++
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    isPreparing = false,
                    isPausedByTransientFocus = false,
                    statusMessage = if (canAutoSkip) {
                        "$errorMsg — pulando para a próxima"
                    } else {
                        errorMsg
                    }
                )
            }
            if (canAutoSkip) {
                viewModelScope.launch {
                    delay(250L)
                    skipNextInternal(resetErrorCount = false)
                }
            }
        }
    )

    private val effectiveEqualizerFlow = combine(
        preferences.equalizerFlow,
        _liveEqualizer
    ) { persisted, live ->
        live ?: persisted
    }.distinctUntilChanged()

    val uiState: StateFlow<BrisaPlayerUiState> = combine(
        _destination,
        trackDao.observeAllTracks(),
        trackDao.observeRecentTracks(),
        playlistDao.observePlaylists(),
        effectiveEqualizerFlow,
        preferences.themeModeFlow,
        _playbackState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val destination = values[0] as PlayerDestination
        @Suppress("UNCHECKED_CAST")
        val allTrackEntities = values[1] as List<TrackEntity>
        @Suppress("UNCHECKED_CAST")
        val recentEntities = values[2] as List<TrackEntity>
        @Suppress("UNCHECKED_CAST")
        val playlistEntities = values[3] as List<PlaylistEntity>
        val eqState = values[4] as EqualizerState
        val themeMode = values[5] as AppThemeMode
        val pb = values[6] as PlaybackInternalState

        val tracks = allTrackEntities.map { it.toDomain() }
        val recents = recentEntities.map { it.toDomain() }
        val playlists = playlistEntities.map { it.toDomain() }

        // Keep queue and currentTrack synchronized with Room (favorites, deletions, metadata)
        val trackById = tracks.associateBy { it.id }
        val syncedQueue = if (pb.queue.isEmpty()) {
            tracks
        } else {
            pb.queue.mapNotNull { trackById[it.id] }.ifEmpty { tracks }
        }
        val syncedCurrent = pb.currentTrack?.let { trackById[it.id] ?: it }
            ?: syncedQueue.firstOrNull()
            ?: tracks.firstOrNull()

        BrisaPlayerUiState(
            currentDestination = destination,
            libraryTracks = tracks,
            recentTracks = recents,
            playlists = playlists,
            queue = syncedQueue,
            currentTrack = syncedCurrent,
            currentAlbumArt = pb.currentAlbumArt,
            isPlaying = pb.isPlaying,
            positionMs = pb.positionMs,
            durationMs = pb.durationMs.takeIf { it > 0L }
                ?: syncedCurrent?.durationMs ?: 0L,
            isShuffleEnabled = pb.isShuffleEnabled,
            repeatMode = pb.repeatMode,
            equalizer = eqState,
            themeMode = themeMode,
            sleepTimerRemainingSec = pb.sleepTimerRemainingSec,
            sleepTimerSelectedMinutes = pb.sleepTimerSelectedMinutes,
            isScanning = pb.isScanning,
            statusMessage = pb.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = BrisaPlayerUiState()
    )

    init {
        BrisaPlaybackService.ensureNotificationChannel(application)
        PlaybackControlBridge.onTogglePlayPause = { togglePlayPause() }
        PlaybackControlBridge.onPlay = {
            if (!_playbackState.value.isPlaying) togglePlayPause()
        }
        PlaybackControlBridge.onPause = { pausePlayback() }
        PlaybackControlBridge.onNext = { skipNext() }
        PlaybackControlBridge.onPrevious = { skipPrevious() }
        PlaybackControlBridge.onSeekTo = { pos -> seekTo(pos) }
        PlaybackControlBridge.onStop = { pausePlayback() }

        engine.setOnFocusLostListener { isTransient ->
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    isPausedByTransientFocus = isTransient
                )
            }
            BrisaPlaybackService.updatePosition(engine.currentPositionMs(), false)
            stopPositionTicker()
        }
        engine.setOnFocusRegainedListener {
            _playbackState.update {
                it.copy(
                    isPlaying = true,
                    isPausedByTransientFocus = false
                )
            }
            BrisaPlaybackService.updatePosition(engine.currentPositionMs(), true)
            startPositionTicker()
        }
        viewModelScope.launch {
            effectiveEqualizerFlow.collect { eqState ->
                engine.applyEqualizerState(eqState)
            }
        }
        viewModelScope.launch {
            _playbackState
                .map {
                    PlaybackNotifSnapshot(
                        track = it.currentTrack,
                        isPlaying = it.isPlaying,
                        albumArt = it.currentAlbumArt,
                        keepForeground = it.isPausedByTransientFocus || it.isPreparing
                    )
                }
                .distinctUntilChanged()
                .collect { snap ->
                    BrisaPlaybackService.sync(
                        getApplication(),
                        snap.track,
                        snap.isPlaying,
                        snap.albumArt,
                        keepForeground = snap.keepForeground,
                        positionMs = _playbackState.value.positionMs
                    )
                }
        }
        seedInitialLibraryIfNeeded()
    }

    private data class PlaybackNotifSnapshot(
        val track: MusicTrack?,
        val isPlaying: Boolean,
        val albumArt: Bitmap?,
        val keepForeground: Boolean
    )

    fun pausePlayback() {
        engine.pause()
        stopPositionTicker()
        val currentPos = engine.currentPositionMs()
        _playbackState.update {
            it.copy(
                isPlaying = false,
                isPreparing = false,
                isPausedByTransientFocus = false,
                positionMs = if (currentPos > 0L) currentPos else it.positionMs
            )
        }
        BrisaPlaybackService.updatePosition(_playbackState.value.positionMs, false)
        persistLastPlaybackState()
    }

    fun refreshNotification() {
        val pb = _playbackState.value
        BrisaPlaybackService.sync(
            getApplication(),
            pb.currentTrack,
            pb.isPlaying,
            pb.currentAlbumArt,
            keepForeground = pb.isPausedByTransientFocus || pb.isPreparing,
            positionMs = pb.positionMs
        )
    }

    private fun seedInitialLibraryIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            val savedPrefs = preferences.playbackPrefsFlow.first()
            val allTracks = if (trackDao.countTracks() == 0) {
                val bundled = AudioFileScanner.getBundledTracks(getApplication())
                trackDao.upsertAll(bundled.map { TrackEntity.fromDomain(it) })
                bundled
            } else {
                trackDao.getAllTracksOnce().map { it.toDomain() }
            }

            val restoredTrack = savedPrefs.lastTrackId
                ?.let { id -> allTracks.firstOrNull { it.id == id } }
                ?: allTracks.firstOrNull()
            val restoredPos = if (restoredTrack != null && restoredTrack.id == savedPrefs.lastTrackId) {
                savedPrefs.lastPositionMs.coerceIn(0L, restoredTrack.durationMs.coerceAtLeast(0L))
            } else {
                0L
            }

            _playbackState.update { state ->
                if (state.currentTrack == null) {
                    pendingResumePositionMs = restoredPos.takeIf { it > 0L }
                    state.copy(
                        queue = allTracks,
                        currentTrack = restoredTrack,
                        positionMs = restoredPos,
                        durationMs = restoredTrack?.durationMs ?: 0L,
                        isShuffleEnabled = savedPrefs.isShuffleEnabled,
                        repeatMode = savedPrefs.repeatMode
                    )
                } else {
                    state.copy(
                        isShuffleEnabled = savedPrefs.isShuffleEnabled,
                        repeatMode = savedPrefs.repeatMode
                    )
                }
            }
            if (restoredTrack != null && _playbackState.value.currentTrack?.id == restoredTrack.id) {
                loadAlbumArt(restoredTrack)
            }

            if (playlistDao.countPlaylists() == 0) {
                val defaults = AudioFileScanner.getDefaultPlaylists()
                playlistDao.upsertAll(defaults.map { PlaylistEntity.fromDomain(it) })
            }
        }
    }

    fun navigateTo(destination: PlayerDestination) {
        val current = _destination.value
        if (current != destination) {
            if (destination == PlayerDestination.DASHBOARD) {
                destinationHistory.clear()
            } else if (destinationHistory.lastOrNull() != current) {
                destinationHistory.add(current)
            }
            _destination.value = destination
        }
    }

    fun navigateBack() {
        val previous = destinationHistory.removeLastOrNull() ?: PlayerDestination.DASHBOARD
        _destination.value = previous
    }

    fun playTrack(
        track: MusicTrack,
        customQueue: List<MusicTrack>? = null,
        initialPositionMs: Long = 0L,
        resetErrorCount: Boolean = true
    ) {
        if (resetErrorCount) consecutiveErrors = 0
        pendingResumePositionMs = null
        val pb = _playbackState.value
        val activeQueue = customQueue ?: pb.queue.ifEmpty { uiState.value.queue.ifEmpty { uiState.value.libraryTracks } }
        val safeStartPos = initialPositionMs.coerceAtLeast(0L)
        _playbackState.update {
            it.copy(
                queue = if (activeQueue.any { t -> t.id == track.id }) activeQueue else listOf(track) + activeQueue,
                currentTrack = track,
                currentAlbumArt = if (it.currentTrack?.id == track.id) it.currentAlbumArt else null,
                positionMs = safeStartPos,
                durationMs = track.durationMs,
                isPlaying = true,
                isPreparing = true,
                isPausedByTransientFocus = false
            )
        }
        engine.playTrack(track, autoPlay = true, initialPositionMs = safeStartPos)
        loadAlbumArt(track)
        BrisaPlaybackService.updatePosition(safeStartPos, true)

        viewModelScope.launch(Dispatchers.IO) {
            trackDao.markPlayed(track.id, System.currentTimeMillis())
            preferences.saveLastPlayback(track.id, safeStartPos)
        }
    }

    fun togglePlayPause() {
        val pb = _playbackState.value
        val activeTrack = pb.currentTrack ?: pb.queue.firstOrNull() ?: uiState.value.libraryTracks.firstOrNull() ?: return

        if (pb.isPlaying) {
            pausePlayback()
        } else if (engine.isAwaitingFocus()) {
            engine.cancelPendingFocus()
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    isPreparing = false,
                    isPausedByTransientFocus = false
                )
            }
        } else {
            if (pb.currentTrack?.id == activeTrack.id) {
                when (engine.resume()) {
                    ResumeResult.STARTED -> {
                        _playbackState.update {
                            it.copy(
                                isPlaying = true,
                                isPausedByTransientFocus = false
                            )
                        }
                        BrisaPlaybackService.updatePosition(engine.currentPositionMs(), true)
                        startPositionTicker()
                    }
                    ResumeResult.DELAYED -> {
                        _playbackState.update {
                            it.copy(
                                isPlaying = false,
                                isPausedByTransientFocus = true
                            )
                        }
                    }
                    ResumeResult.FAILED -> {
                        _playbackState.update {
                            it.copy(
                                isPlaying = false,
                                isPausedByTransientFocus = false,
                                statusMessage = "Áudio ocupado por outro aplicativo"
                            )
                        }
                    }
                    ResumeResult.NOT_LOADED -> {
                        val startPos = pendingResumePositionMs
                            ?: pb.positionMs.takeIf { it > 0L && it < (pb.durationMs - 1500L) }
                            ?: 0L
                        playTrack(activeTrack, initialPositionMs = startPos)
                    }
                }
            } else {
                val startPos = pendingResumePositionMs
                    ?: pb.positionMs.takeIf { it > 0L && it < (pb.durationMs - 1500L) }
                    ?: 0L
                playTrack(activeTrack, initialPositionMs = startPos)
            }
        }
    }

    fun skipNext() {
        skipNextInternal(resetErrorCount = true)
    }

    private fun skipNextInternal(resetErrorCount: Boolean) {
        val pb = _playbackState.value
        val queue = pb.queue.ifEmpty { uiState.value.queue }
        if (queue.isEmpty()) return
        val current = pb.currentTrack ?: uiState.value.currentTrack
        val nextTrack = if (pb.isShuffleEnabled && queue.size > 1) {
            queue.filter { it.id != current?.id }.randomOrNull() ?: queue.first()
        } else {
            val currentIdx = queue.indexOfFirst { it.id == current?.id }
            val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % queue.size
            queue[nextIdx]
        }
        playTrack(nextTrack, queue, resetErrorCount = resetErrorCount)
    }

    fun skipPrevious() {
        if (engine.currentPositionMs() > 3500L) {
            seekTo(0L)
            return
        }
        val pb = _playbackState.value
        val queue = pb.queue.ifEmpty { uiState.value.queue }
        if (queue.isEmpty()) return
        val current = pb.currentTrack ?: uiState.value.currentTrack
        val currentIdx = queue.indexOfFirst { it.id == current?.id }
        val prevIdx = if (currentIdx <= 0) queue.lastIndex else currentIdx - 1
        playTrack(queue[prevIdx], queue)
    }

    fun seekTo(positionMs: Long) {
        val duration = _playbackState.value.durationMs.takeIf { it > 0L } ?: uiState.value.durationMs
        val clamped = if (duration > 0L) positionMs.coerceIn(0L, duration) else positionMs.coerceAtLeast(0L)
        pendingResumePositionMs = clamped
        engine.seekTo(clamped)
        _playbackState.update { it.copy(positionMs = clamped) }
        BrisaPlaybackService.updatePosition(clamped, _playbackState.value.isPlaying)
        persistLastPlaybackState()
    }

    fun toggleShuffle() {
        val newValue = !_playbackState.value.isShuffleEnabled
        _playbackState.update { it.copy(isShuffleEnabled = newValue) }
        viewModelScope.launch { preferences.saveShuffleEnabled(newValue) }
    }

    fun cycleRepeatMode() {
        val next = when (_playbackState.value.repeatMode) {
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
            RepeatMode.OFF -> RepeatMode.ALL
        }
        _playbackState.update { it.copy(repeatMode = next) }
        viewModelScope.launch { preferences.saveRepeatMode(next) }
    }

    private fun handleTrackCompleted() {
        val pb = _playbackState.value
        val queue = pb.queue.ifEmpty { uiState.value.queue }
        val current = pb.currentTrack

        when (pb.repeatMode) {
            RepeatMode.ONE -> {
                if (current != null) playTrack(current, queue)
            }
            RepeatMode.ALL -> {
                if (queue.isNotEmpty()) skipNext()
            }
            RepeatMode.OFF -> {
                val currentIdx = queue.indexOfFirst { it.id == current?.id }
                if (currentIdx in 0 until queue.lastIndex) {
                    playTrack(queue[currentIdx + 1], queue)
                } else {
                    stopPositionTicker()
                    pendingResumePositionMs = 0L
                    _playbackState.update {
                        it.copy(
                            isPlaying = false,
                            isPreparing = false,
                            isPausedByTransientFocus = false,
                            positionMs = 0L
                        )
                    }
                    BrisaPlaybackService.updatePosition(0L, false)
                    persistLastPlaybackState()
                }
            }
        }
    }

    private suspend fun mergeWithExistingMetadata(imported: List<MusicTrack>): List<MusicTrack> {
        val existingById = trackDao.getAllTracksOnce().associateBy { it.id }
        return imported.map { track ->
            val existing = existingById[track.id]
            if (existing != null) {
                track.copy(
                    isFavorite = existing.isFavorite,
                    lastPlayedAt = maxOf(existing.lastPlayedAt, track.lastPlayedAt)
                )
            } else {
                track
            }
        }
    }

    fun importAudioFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _playbackState.update { it.copy(isScanning = true) }
            val imported = AudioFileScanner.importAudioUris(
                context = getApplication(),
                uris = uris,
                sourceLabel = "Arquivos locais"
            )
            if (imported.isNotEmpty()) {
                val merged = mergeWithExistingMetadata(imported)
                trackDao.upsertAll(merged.map { TrackEntity.fromDomain(it) })
                val msg = if (merged.size == 1) {
                    "1 faixa adicionada à biblioteca"
                } else {
                    "${merged.size} faixas adicionadas à biblioteca"
                }
                _playbackState.update {
                    it.copy(
                        isScanning = false,
                        statusMessage = msg
                    )
                }
                playTrack(merged.first(), (merged + _playbackState.value.queue).distinctBy { it.id })
            } else {
                _playbackState.update {
                    it.copy(
                        isScanning = false,
                        statusMessage = "Nenhum arquivo de áudio válido encontrado"
                    )
                }
            }
        }
    }

    fun importAudioFolder(treeUri: Uri?) {
        if (treeUri == null) return
        viewModelScope.launch {
            _playbackState.update { it.copy(isScanning = true) }
            val scanned = AudioFileScanner.scanFolderTree(getApplication(), treeUri)
            if (scanned.isNotEmpty()) {
                val merged = mergeWithExistingMetadata(scanned)
                trackDao.upsertAll(merged.map { TrackEntity.fromDomain(it) })
                val msg = if (merged.size == 1) {
                    "1 música importada da pasta"
                } else {
                    "${merged.size} músicas importadas da pasta"
                }
                _playbackState.update {
                    it.copy(
                        isScanning = false,
                        statusMessage = msg
                    )
                }
                playTrack(merged.first(), (merged + _playbackState.value.queue).distinctBy { it.id })
            } else {
                _playbackState.update {
                    it.copy(
                        isScanning = false,
                        statusMessage = "Nenhuma música encontrada nesta pasta"
                    )
                }
            }
        }
    }

    fun toggleFavorite(track: MusicTrack) {
        val newFav = !track.isFavorite
        viewModelScope.launch(Dispatchers.IO) {
            trackDao.setFavorite(track.id, newFav)
            // Keep "Favoritas da Brisa" playlist synced
            val favPlaylist = playlistDao.getAllPlaylistsOnce()
                .map { it.toDomain() }
                .firstOrNull { it.id == "pl_favoritas" }
            if (favPlaylist != null) {
                val updatedIds = if (newFav) {
                    (favPlaylist.trackIds + track.id).distinct()
                } else {
                    favPlaylist.trackIds.filterNot { it == track.id }
                }
                playlistDao.upsert(PlaylistEntity.fromDomain(favPlaylist.copy(trackIds = updatedIds)))
            }
        }
        if (_playbackState.value.currentTrack?.id == track.id) {
            _playbackState.update {
                it.copy(currentTrack = track.copy(isFavorite = newFav))
            }
        }
    }

    fun clearRecentHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            trackDao.clearRecentHistory()
            _playbackState.update { it.copy(statusMessage = "Histórico recente limpo") }
        }
    }

    fun removeTrackFromLibrary(track: MusicTrack) {
        val wasCurrent = _playbackState.value.currentTrack?.id == track.id
        val updatedQueue = _playbackState.value.queue.filterNot { it.id == track.id }
        viewModelScope.launch(Dispatchers.IO) {
            if (track.rawResId != null) {
                trackDao.markPlayed(track.id, 0L)
            } else {
                trackDao.deleteTrack(track.id)
                val allPlaylists = playlistDao.getAllPlaylistsOnce().map { it.toDomain() }
                allPlaylists.filter { track.id in it.trackIds }.forEach { playlist ->
                    val updated = playlist.copy(trackIds = playlist.trackIds.filterNot { it == track.id })
                    playlistDao.upsert(PlaylistEntity.fromDomain(updated))
                }
                _playbackState.update {
                    it.copy(
                        queue = updatedQueue,
                        statusMessage = "\"${track.title}\" removida da biblioteca"
                    )
                }
                if (wasCurrent) {
                    viewModelScope.launch(Dispatchers.Main) {
                        val wasPlaying = _playbackState.value.isPlaying
                        pendingResumePositionMs = null
                        engine.pause()
                        stopPositionTicker()
                        val fallback = updatedQueue.firstOrNull()
                        if (fallback != null && wasPlaying) {
                            playTrack(fallback, updatedQueue)
                        } else {
                            _playbackState.update {
                                it.copy(
                                    currentTrack = fallback,
                                    currentAlbumArt = null,
                                    isPlaying = false,
                                    isPreparing = false,
                                    isPausedByTransientFocus = false,
                                    positionMs = 0L,
                                    durationMs = fallback?.durationMs ?: 0L
                                )
                            }
                            BrisaPlaybackService.updatePosition(0L, false)
                            persistLastPlaybackState()
                        }
                    }
                }
            }
        }
    }

    fun playPlaylist(playlist: Playlist) {
        val trackMap = uiState.value.libraryTracks.associateBy { it.id }
        val resolved = playlist.trackIds.mapNotNull { trackMap[it] }
        if (resolved.isNotEmpty()) {
            playTrack(resolved.first(), resolved)
            navigateTo(PlayerDestination.NOW_PLAYING)
        } else {
            _playbackState.update { it.copy(statusMessage = "Adicione músicas a \"${playlist.name}\" primeiro") }
        }
    }

    fun createPlaylist(name: String, description: String, isOrange: Boolean) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val newPlaylist = Playlist(
            id = "pl_${UUID.randomUUID().toString().take(8)}",
            name = trimmed,
            description = description.trim().ifEmpty { "Playlist personalizada" },
            trackIds = emptyList(),
            isOrange = isOrange
        )
        viewModelScope.launch(Dispatchers.IO) {
            playlistDao.upsert(PlaylistEntity.fromDomain(newPlaylist))
        }
    }

    fun renamePlaylist(playlistId: String, newName: String, newDescription: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val playlist = uiState.value.playlists.firstOrNull { it.id == playlistId } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            playlistDao.upsert(
                PlaylistEntity.fromDomain(
                    playlist.copy(
                        name = trimmed,
                        description = newDescription.trim().ifEmpty { playlist.description }
                    )
                )
            )
            _playbackState.update { it.copy(statusMessage = "Playlist atualizada") }
        }
    }

    fun toggleTrackInPlaylist(playlistId: String, trackId: String) {
        val playlist = uiState.value.playlists.firstOrNull { it.id == playlistId } ?: return
        val updated = if (trackId in playlist.trackIds) {
            playlist.trackIds - trackId
        } else {
            playlist.trackIds + trackId
        }
        viewModelScope.launch(Dispatchers.IO) {
            playlistDao.upsert(PlaylistEntity.fromDomain(playlist.copy(trackIds = updated)))
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            playlistDao.deletePlaylist(playlistId)
        }
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        val updated = uiState.value.equalizer.copy(enabled = enabled)
        applyAndPersistEqualizer(updated, immediate = true)
    }

    fun selectEqualizerPreset(preset: EqualizerPreset) {
        val updated = uiState.value.equalizer.copy(
            enabled = true,
            presetName = preset.displayName,
            bandLevelsDb = preset.bandsDb,
            bassBoostStrength = preset.bassBoost
        )
        applyAndPersistEqualizer(updated, immediate = true)
    }

    fun updateEqualizerBand(index: Int, levelDb: Float) {
        val current = _liveEqualizer.value ?: uiState.value.equalizer
        val mutableBands = current.bandLevelsDb.toMutableList()
        if (index in mutableBands.indices) {
            mutableBands[index] = levelDb.coerceIn(-12f, 12f)
            val updated = current.copy(
                enabled = true,
                presetName = "Personalizado",
                bandLevelsDb = mutableBands
            )
            applyAndPersistEqualizer(updated, immediate = false)
        }
    }

    fun updateBassBoost(strength: Int) {
        val current = _liveEqualizer.value ?: uiState.value.equalizer
        val updated = current.copy(
            enabled = true,
            presetName = "Personalizado",
            bassBoostStrength = strength.coerceIn(0, 1000)
        )
        applyAndPersistEqualizer(updated, immediate = false)
    }

    private fun applyAndPersistEqualizer(updated: EqualizerState, immediate: Boolean) {
        _liveEqualizer.value = updated
        eqSaveJob?.cancel()
        eqSaveJob = viewModelScope.launch {
            if (!immediate) delay(120L)
            preferences.saveEqualizer(updated)
        }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null || minutes <= 0) {
            _playbackState.update {
                it.copy(
                    sleepTimerRemainingSec = null,
                    sleepTimerSelectedMinutes = null
                )
            }
            return
        }
        var remaining = minutes * 60
        _playbackState.update {
            it.copy(
                sleepTimerRemainingSec = remaining,
                sleepTimerSelectedMinutes = minutes
            )
        }
        sleepTimerJob = viewModelScope.launch {
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining--
                _playbackState.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            if (isActive) {
                engine.pause()
                stopPositionTicker()
                _playbackState.update {
                    it.copy(
                        isPlaying = false,
                        isPausedByTransientFocus = false,
                        sleepTimerRemainingSec = null,
                        sleepTimerSelectedMinutes = null,
                        statusMessage = "Temporizador encerrado — reprodução pausada"
                    )
                }
                BrisaPlaybackService.updatePosition(engine.currentPositionMs(), false)
                persistLastPlaybackState()
            }
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferences.saveThemeMode(mode) }
    }

    fun clearStatusMessage() {
        _playbackState.update { it.copy(statusMessage = null) }
    }

    private fun loadAlbumArt(track: MusicTrack) {
        albumArtJob?.cancel()
        albumArtJob = viewModelScope.launch {
            val art = AudioFileScanner.extractAlbumArt(getApplication(), track)
            if (_playbackState.value.currentTrack?.id == track.id) {
                _playbackState.update { it.copy(currentAlbumArt = art) }
            }
        }
    }

    private fun persistLastPlaybackState() {
        val pb = _playbackState.value
        val trackId = pb.currentTrack?.id ?: return
        val pos = pb.positionMs
        viewModelScope.launch(Dispatchers.IO) {
            preferences.saveLastPlayback(trackId, pos)
        }
    }

    private fun startPositionTicker() {
        positionTickerJob?.cancel()
        lastSavedPosTick = 0
        positionTickerJob = viewModelScope.launch {
            while (isActive) {
                if (engine.isPlaying()) {
                    val pos = engine.currentPositionMs()
                    _playbackState.update {
                        it.copy(
                            positionMs = pos,
                            durationMs = engine.durationMs().takeIf { d -> d > 0L } ?: it.durationMs
                        )
                    }
                    lastSavedPosTick++
                    if (lastSavedPosTick % 4 == 0) {
                        BrisaPlaybackService.updatePosition(pos, true)
                    }
                    if (lastSavedPosTick % 12 == 0) {
                        persistLastPlaybackState()
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = null
    }

    override fun onCleared() {
        val pb = _playbackState.value
        val trackId = pb.currentTrack?.id
        val pos = pb.positionMs
        if (trackId != null) {
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                preferences.saveLastPlayback(trackId, pos)
            }
        }
        super.onCleared()
        stopPositionTicker()
        sleepTimerJob?.cancel()
        eqSaveJob?.cancel()
        albumArtJob?.cancel()
        PlaybackControlBridge.onTogglePlayPause = null
        PlaybackControlBridge.onPlay = null
        PlaybackControlBridge.onPause = null
        PlaybackControlBridge.onNext = null
        PlaybackControlBridge.onPrevious = null
        PlaybackControlBridge.onSeekTo = null
        PlaybackControlBridge.onStop = null
        BrisaPlaybackService.stop(getApplication())
        engine.release()
    }
}
