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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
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

    private data class PlaybackInternalState(
        val queue: List<MusicTrack> = emptyList(),
        val currentTrack: MusicTrack? = null,
        val currentAlbumArt: Bitmap? = null,
        val isPlaying: Boolean = false,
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
            _playbackState.update {
                it.copy(
                    durationMs = preparedDuration,
                    positionMs = preparedPos,
                    isPlaying = actuallyPlaying,
                    isPausedByTransientFocus = !actuallyPlaying && it.isPausedByTransientFocus
                )
            }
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
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    statusMessage = errorMsg
                )
            }
            stopPositionTicker()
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
        PlaybackControlBridge.onStop = { pausePlayback() }

        engine.setOnFocusLostListener { isTransient ->
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    isPausedByTransientFocus = isTransient
                )
            }
            stopPositionTicker()
        }
        engine.setOnFocusRegainedListener {
            _playbackState.update {
                it.copy(
                    isPlaying = true,
                    isPausedByTransientFocus = false
                )
            }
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
                        keepForeground = it.isPausedByTransientFocus
                    )
                }
                .distinctUntilChanged()
                .collect { snap ->
                    BrisaPlaybackService.sync(
                        getApplication(),
                        snap.track,
                        snap.isPlaying,
                        snap.albumArt,
                        keepForeground = snap.keepForeground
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
        _playbackState.update {
            it.copy(
                isPlaying = false,
                isPausedByTransientFocus = false
            )
        }
    }

    fun refreshNotification() {
        val pb = _playbackState.value
        BrisaPlaybackService.sync(
            getApplication(),
            pb.currentTrack,
            pb.isPlaying,
            pb.currentAlbumArt,
            keepForeground = pb.isPausedByTransientFocus
        )
    }

    private fun seedInitialLibraryIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            if (trackDao.countTracks() == 0) {
                val bundled = AudioFileScanner.getBundledTracks(getApplication())
                trackDao.upsertAll(bundled.map { TrackEntity.fromDomain(it) })
                _playbackState.update {
                    it.copy(
                        queue = bundled,
                        currentTrack = bundled.firstOrNull(),
                        durationMs = bundled.firstOrNull()?.durationMs ?: 0L
                    )
                }
            } else {
                val existing = trackDao.observeAllTracks().first().map { it.toDomain() }
                _playbackState.update { state ->
                    if (state.currentTrack == null) {
                        state.copy(
                            queue = existing,
                            currentTrack = existing.firstOrNull(),
                            durationMs = existing.firstOrNull()?.durationMs ?: 0L
                        )
                    } else {
                        state
                    }
                }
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

    fun playTrack(track: MusicTrack, customQueue: List<MusicTrack>? = null) {
        val pb = _playbackState.value
        val activeQueue = customQueue ?: pb.queue.ifEmpty { uiState.value.queue.ifEmpty { uiState.value.libraryTracks } }
        _playbackState.update {
            it.copy(
                queue = if (activeQueue.any { t -> t.id == track.id }) activeQueue else listOf(track) + activeQueue,
                currentTrack = track,
                positionMs = 0L,
                durationMs = track.durationMs,
                isPlaying = true,
                isPausedByTransientFocus = true
            )
        }
        engine.playTrack(track, autoPlay = true)
        loadAlbumArt(track)

        viewModelScope.launch(Dispatchers.IO) {
            trackDao.markPlayed(track.id, System.currentTimeMillis())
        }
    }

    fun togglePlayPause() {
        val pb = _playbackState.value
        val activeTrack = pb.currentTrack ?: pb.queue.firstOrNull() ?: uiState.value.libraryTracks.firstOrNull() ?: return

        if (pb.isPlaying) {
            pausePlayback()
        } else {
            if (pb.currentTrack?.id == activeTrack.id && engine.resume()) {
                _playbackState.update {
                    it.copy(
                        isPlaying = true,
                        isPausedByTransientFocus = false
                    )
                }
                startPositionTicker()
            } else if (engine.isAwaitingFocus()) {
                _playbackState.update { it.copy(isPausedByTransientFocus = true) }
            } else {
                playTrack(activeTrack)
            }
        }
    }

    fun skipNext() {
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
        playTrack(nextTrack, queue)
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
        engine.seekTo(clamped)
        _playbackState.update { it.copy(positionMs = clamped) }
    }

    fun toggleShuffle() {
        _playbackState.update { it.copy(isShuffleEnabled = !it.isShuffleEnabled) }
    }

    fun cycleRepeatMode() {
        val next = when (_playbackState.value.repeatMode) {
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
            RepeatMode.OFF -> RepeatMode.ALL
        }
        _playbackState.update { it.copy(repeatMode = next) }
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
                    _playbackState.update {
                        it.copy(
                            isPlaying = false,
                            isPausedByTransientFocus = false,
                            positionMs = 0L
                        )
                    }
                }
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
                trackDao.upsertAll(imported.map { TrackEntity.fromDomain(it) })
                val msg = if (imported.size == 1) {
                    "1 faixa adicionada à biblioteca"
                } else {
                    "${imported.size} faixas adicionadas à biblioteca"
                }
                _playbackState.update {
                    it.copy(
                        isScanning = false,
                        statusMessage = msg
                    )
                }
                playTrack(imported.first(), imported + uiState.value.libraryTracks)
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
                trackDao.upsertAll(scanned.map { TrackEntity.fromDomain(it) })
                val msg = if (scanned.size == 1) {
                    "1 música importada da pasta"
                } else {
                    "${scanned.size} músicas importadas da pasta"
                }
                _playbackState.update {
                    it.copy(
                        isScanning = false,
                        statusMessage = msg
                    )
                }
                playTrack(scanned.first(), scanned + uiState.value.libraryTracks)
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
            val favPlaylist = playlistDao.observePlaylists().first()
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
        viewModelScope.launch(Dispatchers.IO) {
            if (track.rawResId != null) {
                trackDao.markPlayed(track.id, 0L)
            } else {
                trackDao.deleteTrack(track.id)
                val allPlaylists = playlistDao.observePlaylists().first().map { it.toDomain() }
                allPlaylists.filter { track.id in it.trackIds }.forEach { playlist ->
                    val updated = playlist.copy(trackIds = playlist.trackIds.filterNot { it == track.id })
                    playlistDao.upsert(PlaylistEntity.fromDomain(updated))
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
                        sleepTimerRemainingSec = null,
                        sleepTimerSelectedMinutes = null,
                        statusMessage = "Temporizador encerrado — reprodução pausada"
                    )
                }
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
        viewModelScope.launch {
            val art = AudioFileScanner.extractAlbumArt(getApplication(), track)
            _playbackState.update { it.copy(currentAlbumArt = art) }
        }
    }

    private fun startPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = viewModelScope.launch {
            while (isActive) {
                if (engine.isPlaying()) {
                    _playbackState.update {
                        it.copy(
                            positionMs = engine.currentPositionMs(),
                            durationMs = engine.durationMs().takeIf { d -> d > 0L } ?: it.durationMs
                        )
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
        super.onCleared()
        stopPositionTicker()
        sleepTimerJob?.cancel()
        eqSaveJob?.cancel()
        PlaybackControlBridge.onTogglePlayPause = null
        PlaybackControlBridge.onPlay = null
        PlaybackControlBridge.onPause = null
        PlaybackControlBridge.onNext = null
        PlaybackControlBridge.onPrevious = null
        PlaybackControlBridge.onStop = null
        BrisaPlaybackService.stop(getApplication())
        engine.release()
    }
}
