package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MusicTrack
import com.example.ui.components.BrisaHeroPlayerCard
import com.example.ui.components.BrisaTrackRowCard
import com.example.ui.theme.LocalBrisaColors
import com.example.viewmodel.BrisaPlayerUiState

private val NOW_PLAYING_SLEEP_OPTIONS = listOf(
    15 to "15m",
    30 to "30m",
    60 to "60m",
    90 to "90m"
)

@Composable
fun NowPlayingScreen(
    uiState: BrisaPlayerUiState,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (MusicTrack) -> Unit,
    onOpenEqualizer: () -> Unit,
    onSetSleepTimer: (Int?) -> Unit,
    onPlayTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val brisa = LocalBrisaColors.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Pill Bar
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
                            modifier = Modifier.testTag("now_playing_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Voltar",
                                tint = brisa.greenAccent
                            )
                        }

                        Text(
                            text = "Em reprodução",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = brisa.inkPrimary,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )

                        IconButton(
                            onClick = onOpenEqualizer,
                            modifier = Modifier.testTag("now_playing_eq_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = stringResource(R.string.chip_equalizer),
                                tint = brisa.orangeAccent
                            )
                        }
                    }
                }
            }

            // Frosted Vinyl / Album Art Panel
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
                    overrideIsOrange = true
                )
            }

            // Sleep timer card (header + Desligado on top, 15m/30m/60m/90m spaced evenly below)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = brisa.greenPanelFill,
                    border = BorderStroke(1.2.dp, brisa.greenPanelBorder),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = brisa.greenAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = uiState.sleepTimerRemainingSec?.let { sec ->
                                        val m = sec / 60
                                        val s = sec % 60
                                        "Desligar em %d:%02d".format(m, s)
                                    } ?: "Temporizador",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = brisa.inkPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            val offSelected = uiState.sleepTimerSelectedMinutes == null
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (offSelected) brisa.greenPanelInner else Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (offSelected) brisa.greenAccent else brisa.greenPanelBorder
                                ),
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                onClick = { onSetSleepTimer(null) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("sleep_timer_off")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Desligado",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (offSelected) brisa.greenAccent else brisa.inkSecondary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NOW_PLAYING_SLEEP_OPTIONS.forEach { (mins, label) ->
                                val selected = mins == uiState.sleepTimerSelectedMinutes
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) brisa.greenPanelInner else Color.Transparent,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) brisa.greenAccent else brisa.greenPanelBorder
                                    ),
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    onClick = { onSetSleepTimer(mins) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("sleep_timer_${mins}m")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) brisa.greenAccent else brisa.inkSecondary,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Up Next Queue
            item {
                Text(
                    text = "Na fila agora (${uiState.queue.size})",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                    color = brisa.inkPrimary,
                    modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                )
            }

            itemsIndexed(
                items = uiState.queue,
                key = { _, it -> "queue_${it.id}" }
            ) { index, item ->
                BrisaTrackRowCard(
                    track = item,
                    isActive = item.id == uiState.currentTrack?.id,
                    isPlaying = uiState.isPlaying,
                    onPlayClick = { onPlayTrack(item) },
                    overrideIsOrange = index % 2 == 0
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
