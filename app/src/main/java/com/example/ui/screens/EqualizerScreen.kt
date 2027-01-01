package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EqualizerPreset
import com.example.model.EqualizerState
import com.example.ui.theme.LocalBrisaColors
import java.util.Locale
import kotlin.math.roundToInt

private val PT_BR_LOCALE: Locale = Locale.forLanguageTag("pt-BR")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EqualizerScreen(
    equalizer: EqualizerState,
    onBack: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectPreset: (EqualizerPreset) -> Unit,
    onUpdateBand: (Int, Float) -> Unit,
    onUpdateBassBoost: (Int) -> Unit,
    bottomContentPadding: Dp,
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
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = bottomContentPadding + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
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
                            modifier = Modifier.testTag("eq_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Voltar",
                                tint = brisa.greenAccent
                            )
                        }

                        Text(
                            text = "Equalizador",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = brisa.inkPrimary,
                            modifier = Modifier.weight(1f)
                        )

                        Switch(
                            checked = equalizer.enabled,
                            onCheckedChange = onToggleEnabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (brisa.isDark) Color(0xFF182904) else Color.White,
                                checkedTrackColor = brisa.greenAccent
                            ),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("eq_enable_switch")
                        )
                    }
                }
            }

            // Presets
            item {
                Text(
                    text = "Perfis sonoros",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = brisa.inkPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EqualizerPreset.entries.forEachIndexed { idx, preset ->
                        val selected = equalizer.presetName == preset.displayName
                        val isOrange = idx % 2 == 1
                        val accent = if (isOrange) brisa.orangeAccent else brisa.greenAccent
                        val fill = if (selected) {
                            if (isOrange) brisa.orangePanelFill else brisa.greenPanelFill
                        } else {
                            brisa.frostedFill
                        }
                        val border = if (selected) {
                            if (isOrange) brisa.orangePanelBorder else brisa.greenPanelBorder
                        } else {
                            brisa.frostedBorder
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = fill,
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, border),
                            onClick = { onSelectPreset(preset) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = preset.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) accent else brisa.inkPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Live EQ curve + 5 bands frosted green panel
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = brisa.greenPanelFill,
                    border = BorderStroke(1.2.dp, brisa.greenPanelBorder),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = brisa.greenAccent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Curva de frequência (5 bandas)",
                                style = MaterialTheme.typography.titleMedium,
                                color = brisa.greenAccent
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Smooth EQ response curve canvas
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                        ) {
                            val midY = size.height / 2f
                            drawLine(
                                color = brisa.greenAccent.copy(alpha = 0.25f),
                                start = Offset(0f, midY),
                                end = Offset(size.width, midY),
                                strokeWidth = 1.5.dp.toPx()
                            )

                            val points = equalizer.bandLevelsDb.mapIndexed { idx, db ->
                                val x = if (equalizer.bandLevelsDb.size > 1) {
                                    (idx.toFloat() / (equalizer.bandLevelsDb.size - 1)) * size.width
                                } else size.width / 2f
                                val norm = ((db + 12f) / 24f).coerceIn(0f, 1f)
                                val y = size.height - norm * size.height
                                Offset(x, y)
                            }

                            if (points.size >= 2) {
                                val curvePath = Path().apply {
                                    moveTo(points.first().x, points.first().y)
                                    for (i in 0 until points.lastIndex) {
                                        val p0 = points[i]
                                        val p1 = points[i + 1]
                                        val cx = (p0.x + p1.x) / 2f
                                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                                    }
                                }
                                drawPath(
                                    path = curvePath,
                                    brush = Brush.horizontalGradient(
                                        listOf(brisa.greenAccent, brisa.orangeAccent)
                                    ),
                                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                                )
                                points.forEach { pt ->
                                    drawCircle(
                                        color = brisa.greenAccent,
                                        radius = 5.dp.toPx(),
                                        center = pt
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        equalizer.bandLabels.forEachIndexed { idx, label ->
                            val db = equalizer.bandLevelsDb.getOrElse(idx) { 0f }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = brisa.inkPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.width(62.dp)
                                )
                                Slider(
                                    value = db,
                                    onValueChange = { onUpdateBand(idx, it) },
                                    valueRange = -12f..12f,
                                    enabled = equalizer.enabled,
                                    colors = SliderDefaults.colors(
                                        thumbColor = brisa.greenAccent,
                                        activeTrackColor = brisa.greenAccent,
                                        inactiveTrackColor = brisa.greenAccent.copy(alpha = 0.2f)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                val displayDb = if (kotlin.math.abs(db) < 0.05f) 0f else db
                                Text(
                                    text = String.format(PT_BR_LOCALE, "%+.1f dB", displayDb),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = brisa.greenAccent,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.width(64.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bass Boost frosted orange panel
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = brisa.orangePanelFill,
                    border = BorderStroke(1.2.dp, brisa.orangePanelBorder),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Speaker,
                                    contentDescription = null,
                                    tint = brisa.orangeAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Reforço de graves",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = brisa.orangeAccent
                                )
                            }
                            Text(
                                text = "${(equalizer.bassBoostStrength / 10f).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = brisa.orangeAccent
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Slider(
                            value = equalizer.bassBoostStrength.toFloat(),
                            onValueChange = { onUpdateBassBoost(it.roundToInt()) },
                            valueRange = 0f..1000f,
                            enabled = equalizer.enabled,
                            colors = SliderDefaults.colors(
                                thumbColor = brisa.orangeAccent,
                                activeTrackColor = brisa.orangeAccent,
                                inactiveTrackColor = brisa.orangeAccent.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
