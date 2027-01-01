package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import com.example.R
import com.example.data.AudioFileScanner
import com.example.model.MusicTrack
import com.example.model.TrackAccentStyle
import com.example.ui.theme.LocalBrisaColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BrisaPastelBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val brisa = LocalBrisaColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brisa.bgCenter)
            .drawBehind {
                // Top-left sage green atmospheric glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            brisa.bgTopLeft.copy(alpha = 0.92f),
                            brisa.bgTopLeft.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.12f, size.height * 0.14f),
                        radius = size.maxDimension * 0.56f
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.14f),
                    radius = size.maxDimension * 0.56f
                )

                // Mid-right warm peach atmospheric glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            brisa.bgRight.copy(alpha = 0.90f),
                            brisa.bgRight.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.44f),
                        radius = size.maxDimension * 0.58f
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.44f),
                    radius = size.maxDimension * 0.58f
                )

                // Bottom soft olive/mint bloom
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            brisa.bgBottom.copy(alpha = 0.85f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.32f, size.height * 0.92f),
                        radius = size.maxDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.32f, size.height * 0.92f),
                    radius = size.maxDimension * 0.55f
                )

                // Subtle acoustic ring watermarks matching the screenshot's faint background geometry
                val watermarkColor = if (brisa.isDark) {
                    Color.White.copy(alpha = 0.03f)
                } else {
                    Color.Black.copy(alpha = 0.025f)
                }
                drawCircle(
                    color = watermarkColor,
                    radius = size.width * 0.22f,
                    center = Offset(size.width * 0.82f, size.height * 0.26f),
                    style = Stroke(width = 22.dp.toPx())
                )
                drawCircle(
                    color = watermarkColor,
                    radius = size.width * 0.34f,
                    center = Offset(size.width * 0.72f, size.height * 0.16f),
                    style = Stroke(width = 16.dp.toPx())
                )
            }
    ) {
        content()
    }
}

@Composable
fun BrisaTopHeaderPill(
    title: String,
    modifier: Modifier = Modifier
) {
    val brisa = LocalBrisaColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        color = brisa.frostedFill,
        border = BorderStroke(1.2.dp, brisa.frostedBorder),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrisaHeaderBrandGlyph(
                tint = brisa.greenAccent,
                accent = brisa.orangeAccent,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = brisa.greenAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BrisaHeaderBrandGlyph(
    tint: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // Isometric / hexagonal acoustic emblem inspired by the top bar icon
        val hex = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.86f, h * 0.30f)
            lineTo(w * 0.86f, h * 0.72f)
            lineTo(w * 0.50f, h * 0.92f)
            lineTo(w * 0.14f, h * 0.72f)
            lineTo(w * 0.14f, h * 0.30f)
            close()
        }
        drawPath(path = hex, color = tint.copy(alpha = 0.14f))
        drawPath(path = hex, color = tint, style = stroke)

        // Note stem & wave inside
        drawCircle(
            color = tint,
            radius = w * 0.11f,
            center = Offset(w * 0.43f, h * 0.62f)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.52f, h * 0.62f),
            end = Offset(w * 0.52f, h * 0.31f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accent,
            start = Offset(w * 0.52f, h * 0.31f),
            end = Offset(w * 0.69f, h * 0.39f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
    }
}

enum class PanelGlyphType {
    AUDIO_FILES,
    MUSIC_FOLDER,
    NOW_PLAYING,
    FAVORITES,
    PLAYLISTS,
    EQUALIZER,
    SETTINGS
}

@Composable
fun BrisaOperationPanel(
    label: String,
    glyphType: PanelGlyphType,
    isOrange: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null
) {
    val brisa = LocalBrisaColors.current
    val fill = if (isOrange) brisa.orangePanelFill else brisa.greenPanelFill
    val border = if (isOrange) brisa.orangePanelBorder else brisa.greenPanelBorder
    val accent = if (isOrange) brisa.orangeAccent else brisa.greenAccent

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = fill,
        border = BorderStroke(1.2.dp, border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PanelDuotoneGlyph(
                type = glyphType,
                color = accent,
                modifier = Modifier.size(52.dp)
            )

            Spacer(modifier = Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = accent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!badgeText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = brisa.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PanelDuotoneGlyph(
    type: PanelGlyphType,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val thinStroke = Stroke(width = w * 0.042f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (type) {
            PanelGlyphType.AUDIO_FILES -> {
                // Stylized acoustic card / vinyl sleeve with music note & arrow
                drawRoundRect(
                    color = color.copy(alpha = 0.10f),
                    topLeft = Offset(w * 0.12f, h * 0.24f),
                    size = Size(w * 0.76f, h * 0.62f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.12f, h * 0.24f),
                    size = Size(w * 0.76f, h * 0.62f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = stroke
                )
                // Top note badge
                drawCircle(
                    color = color,
                    radius = w * 0.09f,
                    center = Offset(w * 0.39f, h * 0.63f),
                    style = stroke
                )
                drawCircle(
                    color = color,
                    radius = w * 0.09f,
                    center = Offset(w * 0.64f, h * 0.57f),
                    style = stroke
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.48f, h * 0.63f),
                    end = Offset(w * 0.48f, h * 0.36f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.73f, h * 0.57f),
                    end = Offset(w * 0.73f, h * 0.32f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.48f, h * 0.36f),
                    end = Offset(w * 0.73f, h * 0.32f),
                    strokeWidth = w * 0.06f,
                    cap = StrokeCap.Round
                )
                // Plus / import spark on top-left
                drawLine(
                    color = color,
                    start = Offset(w * 0.28f, h * 0.13f),
                    end = Offset(w * 0.28f, h * 0.24f),
                    strokeWidth = w * 0.05f,
                    cap = StrokeCap.Round
                )
            }

            PanelGlyphType.MUSIC_FOLDER -> {
                // Outlined folder with acoustic bars inside
                val folderPath = Path().apply {
                    moveTo(w * 0.12f, h * 0.26f)
                    lineTo(w * 0.40f, h * 0.26f)
                    lineTo(w * 0.48f, h * 0.36f)
                    lineTo(w * 0.88f, h * 0.36f)
                    lineTo(w * 0.88f, h * 0.82f)
                    lineTo(w * 0.12f, h * 0.82f)
                    close()
                }
                drawPath(path = folderPath, color = color.copy(alpha = 0.10f))
                drawPath(path = folderPath, color = color, style = stroke)
                // Acoustic bars inside folder
                drawLine(color, Offset(w * 0.34f, h * 0.68f), Offset(w * 0.34f, h * 0.54f), w * 0.055f, StrokeCap.Round)
                drawLine(color, Offset(w * 0.50f, h * 0.70f), Offset(w * 0.50f, h * 0.47f), w * 0.055f, StrokeCap.Round)
                drawLine(color, Offset(w * 0.66f, h * 0.68f), Offset(w * 0.66f, h * 0.56f), w * 0.055f, StrokeCap.Round)
            }

            PanelGlyphType.NOW_PLAYING -> {
                // Vinyl / acoustic disc with soundwaves
                drawCircle(
                    color = color.copy(alpha = 0.10f),
                    radius = w * 0.37f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                drawCircle(
                    color = color,
                    radius = w * 0.37f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = stroke
                )
                drawCircle(
                    color = color,
                    radius = w * 0.11f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = thinStroke
                )
                // Play triangle or groove arc
                drawArc(
                    color = color,
                    startAngle = -35f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(w * 0.25f, h * 0.25f),
                    size = Size(w * 0.50f, h * 0.50f),
                    style = thinStroke
                )
                drawArc(
                    color = color,
                    startAngle = 145f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(w * 0.25f, h * 0.25f),
                    size = Size(w * 0.50f, h * 0.50f),
                    style = thinStroke
                )
            }

            PanelGlyphType.FAVORITES -> {
                // Heart glyph matching duotone style
                val heartPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.78f)
                    cubicTo(w * 0.50f, h * 0.78f, w * 0.20f, h * 0.54f, w * 0.20f, h * 0.36f)
                    cubicTo(w * 0.20f, h * 0.23f, w * 0.32f, h * 0.16f, w * 0.44f, h * 0.23f)
                    lineTo(w * 0.50f, h * 0.30f)
                    lineTo(w * 0.56f, h * 0.23f)
                    cubicTo(w * 0.68f, h * 0.16f, w * 0.80f, h * 0.23f, w * 0.80f, h * 0.36f)
                    cubicTo(w * 0.80f, h * 0.54f, w * 0.50f, h * 0.78f, w * 0.50f, h * 0.78f)
                    close()
                }
                drawPath(path = heartPath, color = color.copy(alpha = 0.15f))
                drawPath(path = heartPath, color = color, style = stroke)
            }

            PanelGlyphType.PLAYLISTS -> {
                drawRoundRect(
                    color = color.copy(alpha = 0.08f),
                    topLeft = Offset(w * 0.22f, h * 0.16f),
                    size = Size(w * 0.64f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.22f, h * 0.16f),
                    size = Size(w * 0.64f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    style = thinStroke
                )
                drawRoundRect(
                    color = color.copy(alpha = 0.14f),
                    topLeft = Offset(w * 0.14f, h * 0.30f),
                    size = Size(w * 0.66f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.14f, h * 0.30f),
                    size = Size(w * 0.66f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    style = stroke
                )
                // Three playlist lines
                drawLine(color, Offset(w * 0.27f, h * 0.47f), Offset(w * 0.66f, h * 0.47f), w * 0.05f, StrokeCap.Round)
                drawLine(color, Offset(w * 0.27f, h * 0.58f), Offset(w * 0.56f, h * 0.58f), w * 0.05f, StrokeCap.Round)
                drawLine(color, Offset(w * 0.27f, h * 0.69f), Offset(w * 0.62f, h * 0.69f), w * 0.05f, StrokeCap.Round)
            }

            PanelGlyphType.SETTINGS -> {
                // Classic 8-tooth settings gear matching the thick-line duotone aesthetic
                val cx = w * 0.50f
                val cy = h * 0.50f
                val rOuter = w * 0.39f
                val rInner = w * 0.28f
                val teeth = 8
                val step = (Math.PI * 2.0) / teeth
                val gearPath = Path().apply {
                    for (i in 0 until teeth) {
                        val baseAngle = i * step - Math.PI / 2.0
                        val a0 = baseAngle - step * 0.28
                        val a1 = baseAngle - step * 0.16
                        val a2 = baseAngle + step * 0.16
                        val a3 = baseAngle + step * 0.28

                        val p0x = cx + (rInner * cos(a0)).toFloat()
                        val p0y = cy + (rInner * sin(a0)).toFloat()
                        val p1x = cx + (rOuter * cos(a1)).toFloat()
                        val p1y = cy + (rOuter * sin(a1)).toFloat()
                        val p2x = cx + (rOuter * cos(a2)).toFloat()
                        val p2y = cy + (rOuter * sin(a2)).toFloat()
                        val p3x = cx + (rInner * cos(a3)).toFloat()
                        val p3y = cy + (rInner * sin(a3)).toFloat()

                        if (i == 0) moveTo(p0x, p0y) else lineTo(p0x, p0y)
                        lineTo(p1x, p1y)
                        lineTo(p2x, p2y)
                        lineTo(p3x, p3y)
                    }
                    close()
                }
                drawPath(path = gearPath, color = color.copy(alpha = 0.12f))
                drawPath(path = gearPath, color = color, style = stroke)
                drawCircle(
                    color = color,
                    radius = w * 0.13f,
                    center = Offset(cx, cy),
                    style = stroke
                )
            }

            PanelGlyphType.EQUALIZER -> {
                // Rounded sound console with 3 vertical equalizer faders matching the thick-line duotone style
                drawRoundRect(
                    color = color.copy(alpha = 0.10f),
                    topLeft = Offset(w * 0.14f, h * 0.16f),
                    size = Size(w * 0.72f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.14f, h * 0.16f),
                    size = Size(w * 0.72f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = stroke
                )
                // Three vertical fader rails & knobs
                val x1 = w * 0.32f
                val x2 = w * 0.50f
                val x3 = w * 0.68f
                drawLine(color, Offset(x1, h * 0.30f), Offset(x1, h * 0.70f), w * 0.05f, StrokeCap.Round)
                drawCircle(color = color, radius = w * 0.068f, center = Offset(x1, h * 0.40f))

                drawLine(color, Offset(x2, h * 0.30f), Offset(x2, h * 0.70f), w * 0.05f, StrokeCap.Round)
                drawCircle(color = color, radius = w * 0.068f, center = Offset(x2, h * 0.60f))

                drawLine(color, Offset(x3, h * 0.30f), Offset(x3, h * 0.70f), w * 0.05f, StrokeCap.Round)
                drawCircle(color = color, radius = w * 0.068f, center = Offset(x3, h * 0.45f))
            }
        }
    }
}

@Composable
fun BrisaCompactPillChip(
    label: String,
    isOrange: Boolean,
    icon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brisa = LocalBrisaColors.current
    val fill = if (isOrange) brisa.orangePanelFill else brisa.greenPanelFill
    val border = if (isOrange) brisa.orangePanelBorder else brisa.greenPanelBorder
    val accent = if (isOrange) brisa.orangeAccent else brisa.greenAccent

    Surface(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(16.dp),
        color = fill,
        border = BorderStroke(1.dp, border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BrisaTrackRowCard(
    track: MusicTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null,
    overrideIsOrange: Boolean? = null,
    modifier: Modifier = Modifier
) {
    val brisa = LocalBrisaColors.current
    val isOrange = overrideIsOrange ?: (track.accentStyle == TrackAccentStyle.ORANGE)
    val badgeAccent = if (isOrange) brisa.orangeAccent else brisa.greenAccent
    val badgeBorder = if (isOrange) brisa.orangePanelBorder else brisa.greenPanelBorder
    val badgeBg = if (isOrange) brisa.orangePanelInner else brisa.greenPanelInner
    val cardBg = if (isOrange) brisa.orangePanelFill else brisa.greenPanelFill

    val cardBorderColor by animateColorAsState(
        targetValue = if (isActive) badgeAccent else badgeBorder,
        label = "trackBorder"
    )

    Surface(
        onClick = onPlayClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(if (isActive) 1.6.dp else 1.1.dp, cardBorderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Format badge pill matching the "ZIP" pill in the screenshot
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg)
                    .border(1.dp, badgeBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = track.formatBadge.take(4),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = badgeAccent
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isActive && isPlaying) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = badgeAccent,
                            modifier = Modifier
                                .size(16.dp)
                                .padding(end = 4.dp)
                        )
                    }
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isActive) badgeAccent else brisa.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${track.artist} • ${AudioFileScanner.formatDuration(track.durationMs)} • ${track.sizeLabel}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = brisa.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onRemoveClick != null) {
                IconButton(onClick = onRemoveClick) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_remove),
                        tint = brisa.inkSecondary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            } else {
                IconButton(onClick = onPlayClick) {
                    Icon(
                        imageVector = if (isActive && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_pause),
                        tint = badgeAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BrisaMiniPlayerBar(
    track: MusicTrack,
    albumArt: Bitmap?,
    isPlaying: Boolean,
    progressFraction: Float,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brisa = LocalBrisaColors.current
    val isOrange = track.accentStyle == TrackAccentStyle.ORANGE
    val accent = if (isOrange) brisa.orangeAccent else brisa.greenAccent
    val border = if (isOrange) brisa.orangePanelBorder else brisa.greenPanelBorder

    Surface(
        onClick = onOpenNowPlaying,
        modifier = modifier
            .fillMaxWidth()
            .testTag("mini_player_bar"),
        shape = RoundedCornerShape(24.dp),
        color = brisa.frostedFill,
        border = BorderStroke(1.2.dp, border),
        tonalElevation = 0.dp,
        shadowElevation = 4.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.2.dp, accent.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (albumArt != null) {
                        Image(
                            bitmap = albumArt.asImageBitmap(),
                            contentDescription = track.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        MiniVinylDiscCanvas(
                            isPlaying = isPlaying,
                            accent = accent,
                            modifier = Modifier.fillMaxSize()
                        )
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = brisa.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = brisa.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier.testTag("mini_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_pause),
                        tint = accent,
                        modifier = Modifier.size(28.dp)
                    )
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("mini_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.cd_next),
                        tint = brisa.inkPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Delicate progress line along the bottom of the frosted pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accent)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun MiniVinylDiscCanvas(
    isPlaying: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val rotationState = if (isPlaying) {
        val infiniteTransition = rememberInfiniteTransition(label = "miniDisc")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "discRotation"
        )
    } else {
        null
    }

    Canvas(modifier = modifier) {
        rotate(rotationState?.value ?: 0f) {
            drawCircle(
                color = accent.copy(alpha = 0.25f),
                radius = size.minDimension * 0.34f,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = accent,
                radius = size.minDimension * 0.10f
            )
        }
    }
}
