package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AudioFileScanner
import com.example.model.MusicTrack
import com.example.model.RepeatMode
import com.example.model.TrackAccentStyle
import com.example.ui.theme.LocalBrisaColors
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun BrisaHeroPlayerCard(
    track: MusicTrack?,
    albumArt: Bitmap?,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    isShuffleEnabled: Boolean,
    repeatMode: RepeatMode,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (MusicTrack) -> Unit,
    onDiscClick: (() -> Unit)? = null,
    overrideIsOrange: Boolean? = null,
    modifier: Modifier = Modifier
) {
    val brisa = LocalBrisaColors.current
    val isOrange = overrideIsOrange ?: (track?.accentStyle == TrackAccentStyle.ORANGE)
    val primaryAccent = if (isOrange) brisa.orangeAccent else brisa.greenAccent
    val panelFill = if (isOrange) brisa.orangePanelFill else brisa.greenPanelFill
    val panelInner = if (isOrange) brisa.orangePanelInner else brisa.greenPanelInner
    val panelBorder = if (isOrange) brisa.orangePanelBorder else brisa.greenPanelBorder

    val safeDuration = durationMs.coerceAtLeast(1L)
    var isScrubbing by remember(track?.id) { mutableStateOf(false) }
    var scrubFraction by remember(track?.id) { mutableFloatStateOf(0f) }
    val displayFraction = if (isScrubbing) {
        scrubFraction
    } else {
        (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    }
    val displayPosMs = if (isScrubbing) (scrubFraction * safeDuration).toLong() else positionMs

    val primaryOnAccent = if (brisa.isDark) {
        if (isOrange) Color(0xFF331800) else Color(0xFF182904)
    } else {
        Color.White
    }

    val discRadialBrush = remember(primaryAccent) {
        Brush.radialGradient(
            colors = listOf(
                primaryAccent.copy(alpha = 0.20f),
                Color.Transparent
            )
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = panelFill,
        border = BorderStroke(1.3.dp, panelBorder),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val discModifier = Modifier
                .size(204.dp)
                .clip(CircleShape)
                .background(panelInner)
                .background(discRadialBrush)
                .border(2.dp, panelBorder, CircleShape)
                .let { base ->
                    if (onDiscClick != null) base.clickable(onClick = onDiscClick) else base
                }

            Box(
                modifier = discModifier,
                contentAlignment = Alignment.Center
            ) {
                if (albumArt != null) {
                    Image(
                        bitmap = albumArt.asImageBitmap(),
                        contentDescription = track?.title?.let { "Capa de $it" } ?: "Capa da música",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    HeroVinylDiscCanvas(
                        isPlaying = isPlaying,
                        greenAccent = brisa.greenAccent,
                        orangeAccent = brisa.orangeAccent,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = CircleShape,
                        color = primaryAccent,
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = primaryOnAccent,
                                modifier = Modifier.size(31.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live animated spectrum waveform (reads phase strictly inside draw scope)
            HeroSpectrumWaveformCanvas(
                isPlaying = isPlaying,
                displayFraction = displayFraction,
                primaryAccent = primaryAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .let { colMod ->
                            if (onDiscClick != null) colMod.clickable(onClick = onDiscClick) else colMod
                        }
                ) {
                    Text(
                        text = track?.title ?: "Nenhuma faixa selecionada",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 22.sp
                        ),
                        color = brisa.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (track != null) "${track.artist} • ${track.album}" else "Escolha uma música",
                        style = MaterialTheme.typography.bodyMedium,
                        color = brisa.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (track != null) {
                    IconButton(
                        onClick = { onToggleFavorite(track) },
                        modifier = Modifier.testTag("favorite_button")
                    ) {
                        Icon(
                            imageVector = if (track.isFavorite) {
                                Icons.Rounded.Favorite
                            } else {
                                Icons.Rounded.FavoriteBorder
                            },
                            contentDescription = if (track.isFavorite) {
                                "Remover dos favoritos"
                            } else {
                                "Adicionar aos favoritos"
                            },
                            tint = if (track.isFavorite) brisa.orangeAccent else brisa.inkSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Seekbar
            Slider(
                value = displayFraction,
                onValueChange = { value ->
                    isScrubbing = true
                    scrubFraction = value
                },
                onValueChangeFinished = {
                    onSeekTo((scrubFraction * safeDuration).toLong())
                    isScrubbing = false
                },
                enabled = track != null && durationMs > 0L,
                colors = SliderDefaults.colors(
                    thumbColor = primaryAccent,
                    activeTrackColor = primaryAccent,
                    inactiveTrackColor = primaryAccent.copy(alpha = 0.22f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("seek_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = AudioFileScanner.formatDuration(displayPosMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = brisa.inkSecondary
                )
                Text(
                    text = track?.formatBadge ?: "ÁUDIO",
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryAccent
                )
                Text(
                    text = AudioFileScanner.formatDuration(safeDuration),
                    style = MaterialTheme.typography.labelSmall,
                    color = brisa.inkSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier.testTag("shuffle_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Ordem aleatória",
                        tint = if (isShuffleEnabled) primaryAccent else brisa.inkSecondary
                    )
                }

                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(R.string.cd_previous),
                        tint = brisa.inkPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Surface(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    color = primaryAccent,
                    tonalElevation = 0.dp,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .size(66.dp)
                        .testTag("play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded.PlayArrow
                            },
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = primaryOnAccent,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.cd_next),
                        tint = brisa.inkPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                IconButton(
                    onClick = onCycleRepeat,
                    modifier = Modifier.testTag("repeat_button")
                ) {
                    Icon(
                        imageVector = if (repeatMode == RepeatMode.ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        },
                        contentDescription = when (repeatMode) {
                            RepeatMode.ALL -> "Repetir tudo"
                            RepeatMode.ONE -> "Repetir faixa"
                            RepeatMode.OFF -> "Repetição desativada"
                        },
                        tint = if (repeatMode != RepeatMode.OFF) {
                            primaryAccent
                        } else {
                            brisa.inkSecondary
                        }
                    )
                }
            }
        }
    }
}

private val VINYL_RING_RATIOS = floatArrayOf(0.42f, 0.34f, 0.26f, 0.18f)

@Composable
private fun HeroVinylDiscCanvas(
    isPlaying: Boolean,
    greenAccent: Color,
    orangeAccent: Color,
    modifier: Modifier = Modifier
) {
    val angleState = if (isPlaying) {
        val infiniteTransition = rememberInfiniteTransition(label = "heroVinyl")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = AnimRepeatMode.Restart
            ),
            label = "vinylAngle"
        )
    } else {
        null
    }

    Canvas(modifier = modifier) {
        val angle = angleState?.value ?: 0f
        rotate(angle) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val greenRing = greenAccent.copy(alpha = 0.22f)
            val orangeRing = orangeAccent.copy(alpha = 0.20f)
            val ringStroke = Stroke(width = 2.2.dp.toPx())
            VINYL_RING_RATIOS.forEachIndexed { idx, r ->
                drawCircle(
                    color = if (idx % 2 == 0) greenRing else orangeRing,
                    radius = size.minDimension * r,
                    center = center,
                    style = ringStroke
                )
            }
            drawArc(
                color = Color.White.copy(alpha = 0.45f),
                startAngle = -55f,
                sweepAngle = 45f,
                useCenter = false,
                topLeft = Offset(size.width * 0.14f, size.height * 0.14f),
                size = Size(size.width * 0.72f, size.height * 0.72f),
                style = Stroke(width = 4.dp.toPx())
            )
        }
    }
}

@Composable
private fun HeroSpectrumWaveformCanvas(
    isPlaying: Boolean,
    displayFraction: Float,
    primaryAccent: Color,
    modifier: Modifier = Modifier
) {
    val phaseState = if (isPlaying) {
        val infiniteTransition = rememberInfiniteTransition(label = "heroWave")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = LinearEasing),
                repeatMode = AnimRepeatMode.Restart
            ),
            label = "wavePhase"
        )
    } else {
        null
    }

    Canvas(modifier = modifier) {
        val wavePhase = phaseState?.value ?: 0f
        val barCount = 28
        val spacing = size.width / barCount
        val barWidth = spacing * 0.48f
        val inactiveColor = primaryAccent.copy(alpha = 0.26f)
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)
        for (i in 0 until barCount) {
            val norm = i.toFloat() / barCount
            val amplitude = if (isPlaying) {
                0.28f + 0.68f * abs(sin(wavePhase + i * 0.55f))
            } else {
                0.22f + 0.25f * abs(sin(i * 0.6f))
            }
            val barH = size.height * amplitude
            val top = (size.height - barH) / 2f
            drawRoundRect(
                color = if (norm <= displayFraction) primaryAccent else inactiveColor,
                topLeft = Offset(i * spacing + (spacing - barWidth) / 2f, top),
                size = Size(barWidth, barH),
                cornerRadius = radius
            )
        }
    }
}
