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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MusicTrack
import com.example.model.Playlist
import com.example.ui.components.BrisaTrackRowCard
import com.example.ui.theme.LocalBrisaColors
import com.example.viewmodel.BrisaPlayerUiState

private enum class TrackSortOrder(val label: String) {
    RECENT("Recentes"),
    TITLE("A–Z"),
    DURATION("Duração")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsScreen(
    uiState: BrisaPlayerUiState,
    onBack: () -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    onCreatePlaylist: (String, String, Boolean) -> Unit,
    onRenamePlaylist: (String, String, String) -> Unit = { _, _, _ -> },
    onToggleTrackInPlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onPlayTrack: (MusicTrack) -> Unit,
    onRemoveTrack: (MusicTrack) -> Unit = {},
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val brisa = LocalBrisaColors.current

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingPlaylistId by remember { mutableStateOf<String?>(null) }
    var playlistToDelete by remember { mutableStateOf<Playlist?>(null) }
    var playlistToRename by remember { mutableStateOf<Playlist?>(null) }
    var trackToRemove by remember { mutableStateOf<MusicTrack?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf(TrackSortOrder.RECENT) }

    val libraryIds = remember(uiState.libraryTracks) {
        uiState.libraryTracks.map { it.id }.toSet()
    }
    val filteredTracks = remember(uiState.libraryTracks, searchQuery, sortOrder) {
        val q = searchQuery.trim().lowercase()
        val matched = if (q.isEmpty()) {
            uiState.libraryTracks
        } else {
            uiState.libraryTracks.filter {
                it.title.lowercase().contains(q) ||
                    it.artist.lowercase().contains(q) ||
                    it.album.lowercase().contains(q)
            }
        }
        when (sortOrder) {
            TrackSortOrder.RECENT -> matched
            TrackSortOrder.TITLE -> matched.sortedBy { it.title.lowercase() }
            TrackSortOrder.DURATION -> matched.sortedByDescending { it.durationMs }
        }
    }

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
                    border = BorderStroke(1.2.dp, brisa.frostedBorder),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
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
                            text = stringResource(R.string.action_playlists),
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

            itemsIndexed(
                items = uiState.playlists,
                key = { _, it -> it.id }
            ) { index, playlist ->
                val isOrange = index % 2 == 1
                val accent = if (isOrange) brisa.orangeAccent else brisa.greenAccent
                val fill = if (isOrange) brisa.orangePanelFill else brisa.greenPanelFill
                val border = if (isOrange) brisa.orangePanelBorder else brisa.greenPanelBorder

                Surface(
                    onClick = { editingPlaylistId = playlist.id },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = fill,
                    border = BorderStroke(1.2.dp, border),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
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
                            IconButton(onClick = { playlistToDelete = playlist }) {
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
                    text = "Todas as músicas (${filteredTracks.size})",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = brisa.inkPrimary
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar por música, artista ou álbum") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = brisa.greenAccent
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Limpar busca",
                                        tint = brisa.inkSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrackSortOrder.entries.forEach { order ->
                            val selected = sortOrder == order
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) brisa.greenPanelFill else brisa.frostedFill,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) brisa.greenPanelBorder else brisa.frostedBorder
                                ),
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                onClick = { sortOrder = order },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sort_chip_${order.name}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = order.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) brisa.greenAccent else brisa.inkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filteredTracks.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = brisa.frostedFill,
                        border = BorderStroke(1.dp, brisa.frostedBorder),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Text(
                            text = if (searchQuery.isBlank()) {
                                "Nenhuma música na biblioteca ainda."
                            } else {
                                "Nenhuma música encontrada para \"${searchQuery.trim()}\"."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = brisa.inkSecondary,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = filteredTracks,
                    key = { _, it -> "lib_${it.id}" }
                ) { index, track ->
                    BrisaTrackRowCard(
                        track = track,
                        isActive = track.id == uiState.currentTrack?.id,
                        isPlaying = uiState.isPlaying,
                        onPlayClick = { onPlayTrack(track) },
                        onRemoveClick = if (track.rawResId == null) {
                            { trackToRemove = track }
                        } else {
                            null
                        },
                        overrideIsOrange = index % 2 == 1
                    )
                }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Gerenciar: ${editingPlaylist.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = brisa.inkPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (editingPlaylist.id != "pl_favoritas") {
                        IconButton(onClick = { playlistToRename = editingPlaylist }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Editar playlist",
                                tint = brisa.greenAccent
                            )
                        }
                    }
                }
                Text(
                    text = "Toque nas músicas para incluir ou remover da playlist",
                    style = MaterialTheme.typography.bodyMedium,
                    color = brisa.inkSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                val editingTrackIds = remember(editingPlaylist.trackIds) {
                    editingPlaylist.trackIds.toSet()
                }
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
                        val included = track.id in editingTrackIds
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

    val targetDeletePlaylist = playlistToDelete
    if (targetDeletePlaylist != null) {
        AlertDialog(
            onDismissRequest = { playlistToDelete = null },
            containerColor = brisa.frostedFill,
            title = { Text("Excluir playlist?", color = brisa.inkPrimary) },
            text = {
                Text(
                    text = "A playlist \"${targetDeletePlaylist.name}\" será removida. Suas músicas continuam na biblioteca.",
                    color = brisa.inkSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePlaylist(targetDeletePlaylist.id)
                        playlistToDelete = null
                    }
                ) {
                    Text("Excluir", color = brisa.orangeAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { playlistToDelete = null }) {
                    Text("Cancelar", color = brisa.inkSecondary)
                }
            }
        )
    }

    val targetRenamePlaylist = playlistToRename
    if (targetRenamePlaylist != null) {
        var newName by remember(targetRenamePlaylist.id) { mutableStateOf(targetRenamePlaylist.name) }
        var newDesc by remember(targetRenamePlaylist.id) { mutableStateOf(targetRenamePlaylist.description) }
        AlertDialog(
            onDismissRequest = { playlistToRename = null },
            containerColor = brisa.frostedFill,
            title = { Text("Editar playlist", color = brisa.inkPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Nome da playlist") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newDesc,
                        onValueChange = { newDesc = it },
                        label = { Text("Descrição") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newName.isNotBlank(),
                    onClick = {
                        onRenamePlaylist(targetRenamePlaylist.id, newName, newDesc)
                        playlistToRename = null
                    }
                ) {
                    Text("Salvar", color = if (newName.isNotBlank()) brisa.greenAccent else brisa.inkSecondary)
                }
            },
            dismissButton = {
                TextButton(onClick = { playlistToRename = null }) {
                    Text("Cancelar", color = brisa.inkSecondary)
                }
            }
        )
    }

    val targetRemoveTrack = trackToRemove
    if (targetRemoveTrack != null) {
        AlertDialog(
            onDismissRequest = { trackToRemove = null },
            containerColor = brisa.frostedFill,
            title = { Text("Remover da biblioteca?", color = brisa.inkPrimary) },
            text = {
                Text(
                    text = "\"${targetRemoveTrack.title}\" será removida do app e das playlists (o arquivo original no celular não é apagado).",
                    color = brisa.inkSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRemoveTrack(targetRemoveTrack)
                        trackToRemove = null
                    }
                ) {
                    Text("Remover", color = brisa.orangeAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { trackToRemove = null }) {
                    Text("Cancelar", color = brisa.inkSecondary)
                }
            }
        )
    }
}
