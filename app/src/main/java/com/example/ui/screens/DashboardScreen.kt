package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MusicTrack
import com.example.model.Playlist
import com.example.ui.components.BrisaHeroPlayerCard
import com.example.ui.components.BrisaOperationPanel
import com.example.ui.components.BrisaTopHeaderPill
import com.example.ui.components.PanelGlyphType
import com.example.ui.theme.LocalBrisaColors
import com.example.viewmodel.BrisaPlayerUiState

@Composable
fun DashboardScreen(
    uiState: BrisaPlayerUiState,
    onPickAudioFiles: () -> Unit,
    onPickMusicFolder: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenSettings: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (MusicTrack) -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val brisa = LocalBrisaColors.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = bottomContentPadding + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top frosted pill bar matching the screenshot
            item {
                BrisaTopHeaderPill(
                    title = stringResource(R.string.header_title)
                )
            }

            // Big Hero Player right where "selecione uma nova operação" was, above "abrir arquivos de áudio"
            item {
                BrisaHeroPlayerCard(
                    track = uiState.currentTrack,
                    albumArt = uiState.currentAlbumArt,
                    isPlaying = uiState.isPlaying,
                    positionMs = uiState.positionMs,
                    durationMs = uiState.durationMs,
                    isShuffleEnabled = uiState.isShuffleEnabled,
                    repeatMode = uiState.repeatMode,
                    onTogglePlayPause = onTogglePlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onSeekTo = onSeekTo,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                    onToggleFavorite = onToggleFavorite,
                    onDiscClick = onOpenNowPlaying,
                    overrideIsOrange = true,
                    modifier = Modifier.testTag("dashboard_hero_player")
                )
            }

            if (uiState.isScanning) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = brisa.greenAccent,
                        trackColor = brisa.greenPanelFill
                    )
                }
            }

            // Panel 1 (Green): Abrir arquivos de áudio
            item {
                BrisaOperationPanel(
                    label = stringResource(R.string.action_open_downloads),
                    glyphType = PanelGlyphType.AUDIO_FILES,
                    isOrange = false,
                    onClick = onPickAudioFiles,
                    modifier = Modifier.testTag("panel_pick_files")
                )
            }

            // Panel 2 (Orange): Escolher pasta de músicas
            item {
                BrisaOperationPanel(
                    label = stringResource(R.string.action_open_folder),
                    glyphType = PanelGlyphType.MUSIC_FOLDER,
                    isOrange = true,
                    onClick = onPickMusicFolder,
                    modifier = Modifier.testTag("panel_pick_folder")
                )
            }

            // Panel 3 (Green): Favoritas da Brisa
            item {
                val favPlaylist = uiState.playlists.firstOrNull { it.id == "pl_favoritas" }
                BrisaOperationPanel(
                    label = stringResource(R.string.action_favorites),
                    glyphType = PanelGlyphType.FAVORITES,
                    isOrange = false,
                    onClick = {
                        if (favPlaylist != null) {
                            onPlayPlaylist(favPlaylist)
                        } else {
                            onOpenPlaylists()
                        }
                    },
                    modifier = Modifier.testTag("panel_favorites")
                )
            }

            // Panel 4 (Orange): Playlists e Biblioteca
            item {
                BrisaOperationPanel(
                    label = stringResource(R.string.action_playlists),
                    glyphType = PanelGlyphType.PLAYLISTS,
                    isOrange = true,
                    onClick = onOpenPlaylists,
                    modifier = Modifier.testTag("panel_playlists")
                )
            }

            // Panel 5 (Green): Configurações
            item {
                BrisaOperationPanel(
                    label = stringResource(R.string.action_settings),
                    glyphType = PanelGlyphType.SETTINGS,
                    isOrange = false,
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("panel_settings")
                )
            }
        }
    }
}
