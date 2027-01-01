package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppThemeMode
import com.example.model.Playlist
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

            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !useDarkTheme
                controller.isAppearanceLightNavigationBars = !useDarkTheme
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
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var notificationsEnabled by remember {
        mutableStateOf(arePlaybackNotificationsEnabled(context))
    }
    var hasRequestedNotificationOnce by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted && arePlaybackNotificationsEnabled(context)
        if (notificationsEnabled) {
            viewModel.refreshNotification()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val enabledNow = arePlaybackNotificationsEnabled(context)
                notificationsEnabled = enabledNow
                if (enabledNow) {
                    viewModel.refreshNotification()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasRequestedNotificationOnce &&
            !isPostNotificationsGranted(context)
        ) {
            hasRequestedNotificationOnce = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val openOrRequestNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isPostNotificationsGranted(context)) {
            if (!hasRequestedNotificationOnce) {
                hasRequestedNotificationOnce = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                openAppNotificationSettings(context)
            }
        } else {
            openAppNotificationSettings(context)
        }
    }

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
                                onPickAudioFiles = {
                                    audioPickerLauncher.launch(arrayOf("audio/*", "application/ogg"))
                                },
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
                                onPlayPlaylist = { playlist -> viewModel.playPlaylist(playlist) },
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
                                onRenamePlaylist = { plId, name, desc ->
                                    viewModel.renamePlaylist(plId, name, desc)
                                },
                                onToggleTrackInPlaylist = { plId, trackId ->
                                    viewModel.toggleTrackInPlaylist(plId, trackId)
                                },
                                onDeletePlaylist = { plId -> viewModel.deletePlaylist(plId) },
                                onPlayTrack = { track -> viewModel.playTrack(track) },
                                onRemoveTrack = { track -> viewModel.removeTrackFromLibrary(track) },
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
                                notificationsEnabled = notificationsEnabled,
                                onRequestNotifications = openOrRequestNotifications,
                                onOpenBatterySettings = { openBatterySettings(context) },
                                bottomContentPadding = miniPlayerReserve
                            )
                        }
                    }
                }

                val activeMiniTrack = uiState.currentTrack
                if (showMiniPlayer && activeMiniTrack != null) {
                    val dur = uiState.durationMs.coerceAtLeast(1L)
                    val progress = uiState.positionMs.toFloat() / dur.toFloat()
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        BrisaMiniPlayerBar(
                            track = activeMiniTrack,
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

private fun isPostNotificationsGranted(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

private fun arePlaybackNotificationsEnabled(context: Context): Boolean {
    return isPostNotificationsGranted(context) &&
        NotificationManagerCompat.from(context).areNotificationsEnabled()
}

private fun openAppNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.fromParts("package", context.packageName, null)
        }
    }
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}

private fun openBatterySettings(context: Context) {
    val primaryIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val fallbackIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = android.net.Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(primaryIntent)
    } catch (_: Exception) {
        try {
            context.startActivity(fallbackIntent)
        } catch (_: Exception) {
        }
    }
}
