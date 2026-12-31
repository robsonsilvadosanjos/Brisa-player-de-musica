package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MusicTrack
import com.example.model.Playlist
import com.example.ui.components.BrisaTrackRowCard
import com.example.ui.theme.LocalBrisaColors
import com.example.viewmodel.BrisaPlayerUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsScreen(
    uiState: BrisaPlayerUiState,
    onBack: () -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    onCreatePlaylist: (String, String, Boolean) -> Unit,
    onToggleTrackInPlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onPlayTrack: (MusicTrack) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val brisa = LocalBrisaColors.current

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingPlaylistId by remember { mutableStateOf<String?>(null) }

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
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    color = brisa.frostedFill,
                    border = BorderStroke(1.dp, brisa.frostedBorder),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("playlists_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Voltar",
                                tint = brisa.greenAccent
                            )
                        }

                        Text(
                            text = "Playlists e biblioteca",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = brisa.inkPrimary,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = { showCreateDialog = true },
                            modifier = Modifier.testTag("create_playlist_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Nova playlist",
                                tint = brisa.orangeAccent
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Suas playlists",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = brisa.inkPrimary
                )
            }

            items(
                items = uiState.playlists,
                key = { it.id }
            ) { playlist ->
                val accent = if (playlist.isOrange) brisa.orangeAccent else brisa.greenAccent
                val fill = if (playlist.isOrange) brisa.orangePanelFill else brisa.greenPanelFill
                val border = if (playlist.isOrange) brisa.orangePanelBorder else brisa.greenPanelBorder

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { editingPlaylistId = playlist.id },
                    shape = RoundedCornerShape(24.dp),
                    color = fill,
                    border = BorderStroke(1.2.dp, border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QueueMusic,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = playlist.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val libraryIds = remember(uiState.libraryTracks) {
                                uiState.libraryTracks.map { it.id }.toSet()
                            }
                            val trackCount = playlist.trackIds.count { it in libraryIds }
                            val countText = if (trackCount == 1) "1 faixa" else "$trackCount faixas"
                            Text(
                                text = "$countText • ${playlist.description}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = brisa.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onPlayPlaylist(playlist) }) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Tocar playlist",
                                tint = accent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        if (playlist.id != "pl_favoritas") {
                            IconButton(onClick = { onDeletePlaylist(playlist.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Excluir playlist",
                                    tint = brisa.inkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Todas as músicas (${uiState.libraryTracks.size})",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = brisa.inkPrimary
                )
            }

            items(
                items = uiState.libraryTracks,
                key = { "lib_${it.id}" }
            ) { track ->
                BrisaTrackRowCard(
                    track = track,
                    isActive = track.id == uiState.currentTrack?.id,
                    isPlaying = uiState.isPlaying,
                    onPlayClick = { onPlayTrack(track) }
                )
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var useOrange by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = brisa.frostedFill,
            title = {
                Text("Nova playlist", color = brisa.inkPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome da playlist") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Descrição (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (!useOrange) brisa.greenPanelFill else brisa.frostedFill,
                            border = BorderStroke(1.dp, brisa.greenPanelBorder),
                            onClick = { useOrange = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Painel verde", color = brisa.greenAccent)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (useOrange) brisa.orangePanelFill else brisa.frostedFill,
                            border = BorderStroke(1.dp, brisa.orangePanelBorder),
                            onClick = { useOrange = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Painel pêssego", color = brisa.orangeAccent)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onCreatePlaylist(name, desc, useOrange)
                        showCreateDialog = false
                    }
                ) {
                    Text("Criar", color = if (name.isNotBlank()) brisa.greenAccent else brisa.inkSecondary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancelar", color = brisa.inkSecondary)
                }
            }
        )
    }

    val editingPlaylist = uiState.playlists.firstOrNull { it.id == editingPlaylistId }
    if (editingPlaylist != null) {
        ModalBottomSheet(
            onDismissRequest = { editingPlaylistId = null },
            containerColor = brisa.frostedFill
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Gerenciar: ${editingPlaylist.name}",
                    style = MaterialTheme.typography.titleLarge,
                    color = brisa.inkPrimary
                )
                Text(
                    text = "Toque nas músicas para incluir ou remover da playlist",
                    style = MaterialTheme.typography.bodyMedium,
                    color = brisa.inkSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(
                        items = uiState.libraryTracks,
                        key = { "sheet_${it.id}" }
                    ) { track ->
                        val included = track.id in editingPlaylist.trackIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onToggleTrackInPlaylist(editingPlaylist.id, track.id) }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (included) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (included) brisa.greenAccent else brisa.inkSecondary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = brisa.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = brisa.inkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))
            }
        }
    }
}
