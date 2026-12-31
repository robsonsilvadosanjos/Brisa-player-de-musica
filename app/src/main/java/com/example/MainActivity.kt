package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppThemeMode
import com.example.ui.components.BrisaMiniPlayerBar
import com.example.ui.components.BrisaPastelBackground
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BrisaMusicaTheme
import com.example.viewmodel.MusicPlayerViewModel
import com.example.viewmodel.PlayerDestination

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MusicPlayerViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val useDarkTheme = when (uiState.themeMode) {
                AppThemeMode.PASTEL_LIGHT -> false
                AppThemeMode.NIGHT_MOSS -> true
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            BrisaMusicaTheme(darkTheme = useDarkTheme) {
                BrisaPlayerAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun BrisaPlayerAppRoot(viewModel: MusicPlayerViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        viewModel.importAudioFiles(uris)
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        viewModel.importAudioFolder(treeUri)
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BrisaPastelBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            val showMiniPlayer = uiState.currentTrack != null &&
                uiState.currentDestination != PlayerDestination.NOW_PLAYING &&
                uiState.currentDestination != PlayerDestination.DASHBOARD
            val miniPlayerReserve = if (showMiniPlayer) 86.dp else 0.dp

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = uiState.currentDestination,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "destinationTransition"
                ) { destination ->
                    when (destination) {
                        PlayerDestination.DASHBOARD -> {
                            DashboardScreen(
                                uiState = uiState,
                                onPickAudioFiles = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                onPickMusicFolder = { folderPickerLauncher.launch(null) },
                                onOpenNowPlaying = { viewModel.navigateTo(PlayerDestination.NOW_PLAYING) },
                                onOpenPlaylists = { viewModel.navigateTo(PlayerDestination.PLAYLISTS) },
                                onOpenSettings = { viewModel.navigateTo(PlayerDestination.SETTINGS) },
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onNext = { viewModel.skipNext() },
                                onPrevious = { viewModel.skipPrevious() },
                                onSeekTo = { pos -> viewModel.seekTo(pos) },
                                onToggleShuffle = { viewModel.toggleShuffle() },
                                onCycleRepeat = { viewModel.cycleRepeatMode() },
                                onToggleFavorite = { track -> viewModel.toggleFavorite(track) },
                                bottomContentPadding = miniPlayerReserve
                            )
                        }

                        PlayerDestination.NOW_PLAYING -> {
                            NowPlayingScreen(
                                uiState = uiState,
                                onBack = { viewModel.navigateBack() },
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onNext = { viewModel.skipNext() },
                                onPrevious = { viewModel.skipPrevious() },
                                onSeekTo = { pos -> viewModel.seekTo(pos) },
                                onToggleShuffle = { viewModel.toggleShuffle() },
                                onCycleRepeat = { viewModel.cycleRepeatMode() },
                                onToggleFavorite = { track -> viewModel.toggleFavorite(track) },
                                onOpenEqualizer = { viewModel.navigateTo(PlayerDestination.EQUALIZER) },
                                onSetSleepTimer = { mins -> viewModel.setSleepTimer(mins) },
                                onPlayTrack = { track -> viewModel.playTrack(track) }
                            )
                        }

                        PlayerDestination.PLAYLISTS -> {
                            PlaylistsScreen(
                                uiState = uiState,
                                onBack = { viewModel.navigateBack() },
                                onPlayPlaylist = { playlist -> viewModel.playPlaylist(playlist) },
                                onCreatePlaylist = { name, desc, isOrange ->
                                    viewModel.createPlaylist(name, desc, isOrange)
                                },
                                onToggleTrackInPlaylist = { plId, trackId ->
                                    viewModel.toggleTrackInPlaylist(plId, trackId)
                                },
                                onDeletePlaylist = { plId -> viewModel.deletePlaylist(plId) },
                                onPlayTrack = { track -> viewModel.playTrack(track) },
                                bottomContentPadding = miniPlayerReserve
                            )
                        }

                        PlayerDestination.EQUALIZER -> {
                            EqualizerScreen(
                                equalizer = uiState.equalizer,
                                onBack = { viewModel.navigateBack() },
                                onToggleEnabled = { enabled -> viewModel.setEqualizerEnabled(enabled) },
                                onSelectPreset = { preset -> viewModel.selectEqualizerPreset(preset) },
                                onUpdateBand = { idx, db -> viewModel.updateEqualizerBand(idx, db) },
                                onUpdateBassBoost = { strength -> viewModel.updateBassBoost(strength) },
                                bottomContentPadding = miniPlayerReserve
                            )
                        }

                        PlayerDestination.SETTINGS -> {
                            SettingsScreen(
                                uiState = uiState,
                                onBack = { viewModel.navigateBack() },
                                onSelectThemeMode = { mode -> viewModel.setThemeMode(mode) },
                                onSetSleepTimer = { mins -> viewModel.setSleepTimer(mins) },
                                onToggleShuffle = { viewModel.toggleShuffle() },
                                onCycleRepeat = { viewModel.cycleRepeatMode() },
                                onOpenEqualizer = { viewModel.navigateTo(PlayerDestination.EQUALIZER) },
                                onOpenPlaylists = { viewModel.navigateTo(PlayerDestination.PLAYLISTS) },
                                onOpenNowPlaying = { viewModel.navigateTo(PlayerDestination.NOW_PLAYING) },
                                onPickAudioFiles = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                onPickMusicFolder = { folderPickerLauncher.launch(null) },
                                onClearRecentHistory = { viewModel.clearRecentHistory() },
                                bottomContentPadding = miniPlayerReserve
                            )
                        }
                    }
                }

                if (showMiniPlayer && uiState.currentTrack != null) {
                    val dur = uiState.durationMs.coerceAtLeast(1L)
                    val progress = uiState.positionMs.toFloat() / dur.toFloat()
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        BrisaMiniPlayerBar(
                            track = uiState.currentTrack!!,
                            albumArt = uiState.currentAlbumArt,
                            isPlaying = uiState.isPlaying,
                            progressFraction = progress,
                            onTogglePlayPause = { viewModel.togglePlayPause() },
                            onNext = { viewModel.skipNext() },
                            onOpenNowPlaying = { viewModel.navigateTo(PlayerDestination.NOW_PLAYING) }
                        )
                    }
                }
            }
        }
    }
}
