package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AudioFileScanner
import com.example.model.AppThemeMode
import com.example.model.RepeatMode
import com.example.ui.components.BrisaOperationPanel
import com.example.ui.components.PanelGlyphType
import com.example.ui.theme.LocalBrisaColors
import com.example.viewmodel.BrisaPlayerUiState

private val SLEEP_TIMER_OPTIONS = listOf(
    null to "Desligado",
    15 to "15 min",
    30 to "30 min",
    60 to "60 min"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: BrisaPlayerUiState,
    onBack: () -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSetSleepTimer: (Int?) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenEqualizer: () -> Unit,
    notificationsEnabled: Boolean,
    onRequestNotifications: () -> Unit,
    onOpenBatterySettings: () -> Unit = {},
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
                            modifier = Modifier.testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Voltar",
                                tint = brisa.greenAccent
                            )
                        }

                        Text(
                            text = "Configurações",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = brisa.inkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Equalizador Big Card inside Configurações
            item {
                val eqSubtitle = if (uiState.equalizer.enabled) {
                    "Perfil: ${uiState.equalizer.presetName}"
                } else {
                    "Desativado"
                }
                BrisaOperationPanel(
                    label = stringResource(R.string.action_equalizer),
                    glyphType = PanelGlyphType.EQUALIZER,
                    isOrange = true,
                    badgeText = eqSubtitle,
                    onClick = onOpenEqualizer,
                    modifier = Modifier.testTag("settings_panel_equalizer")
                )
            }

            // Theme / Visual Panel Style (Green Frosted Card)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = brisa.greenPanelFill,
                    border = BorderStroke(1.2.dp, brisa.greenPanelBorder),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = brisa.greenAccent
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Aparência e cores do painel",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = brisa.greenAccent
                            )
                        }

                        AppThemeMode.entries.forEach { mode ->
                            val selected = uiState.themeMode == mode
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) brisa.greenPanelInner else Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) brisa.greenPanelBorder else brisa.frostedBorder
                                ),
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                onClick = { onSelectThemeMode(mode) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("theme_option_${mode.name}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (selected) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            Icons.Rounded.RadioButtonUnchecked
                                        },
                                        contentDescription = null,
                                        tint = if (selected) brisa.greenAccent else brisa.inkSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (selected) brisa.greenAccent else brisa.inkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Playback & Equalizer Settings (Orange Frosted Card)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = brisa.orangePanelFill,
                    border = BorderStroke(1.2.dp, brisa.orangePanelBorder),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = brisa.orangeAccent
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Reprodução e áudio",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = brisa.orangeAccent
                            )
                        }

                        // Shuffle Toggle Row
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
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    tint = brisa.inkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Modo aleatório",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = brisa.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = uiState.isShuffleEnabled,
                                onCheckedChange = { onToggleShuffle() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = if (brisa.isDark) Color(0xFF331800) else Color.White,
                                    checkedTrackColor = brisa.orangeAccent
                                )
                            )
                        }

                        // Repeat Cycle Row
                        val repeatLabel = when (uiState.repeatMode) {
                            RepeatMode.ALL -> "Repetir tudo"
                            RepeatMode.ONE -> "Repetir faixa"
                            RepeatMode.OFF -> "Desativado"
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = brisa.orangePanelInner,
                            border = BorderStroke(1.dp, brisa.orangePanelBorder),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            onClick = onCycleRepeat,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Repeat,
                                        contentDescription = null,
                                        tint = brisa.orangeAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Repetição",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = brisa.inkPrimary
                                    )
                                }
                                Text(
                                    text = repeatLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = brisa.orangeAccent
                                )
                            }
                        }

                        // Equalizer Quick Access Row
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = brisa.orangePanelInner,
                            border = BorderStroke(1.dp, brisa.orangePanelBorder),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            onClick = onOpenEqualizer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Equalizador de 5 bandas",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = brisa.inkPrimary
                                )
                                Text(
                                    text = if (uiState.equalizer.enabled) uiState.equalizer.presetName else "Desativado",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = brisa.orangeAccent
                                )
                            }
                        }

                        // Playback Notifications Permission Row
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (notificationsEnabled) brisa.greenPanelInner else brisa.orangePanelInner,
                            border = BorderStroke(
                                1.dp,
                                if (notificationsEnabled) brisa.greenPanelBorder else brisa.orangePanelBorder
                            ),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            onClick = onRequestNotifications,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("settings_notifications_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (notificationsEnabled) {
                                            Icons.Rounded.NotificationsActive
                                        } else {
                                            Icons.Rounded.NotificationsOff
                                        },
                                        contentDescription = null,
                                        tint = if (notificationsEnabled) brisa.greenAccent else brisa.orangeAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.settings_notifications_title),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = brisa.inkPrimary
                                    )
                                }
                                Text(
                                    text = stringResource(
                                        if (notificationsEnabled) {
                                            R.string.settings_notifications_enabled
                                        } else {
                                            R.string.settings_notifications_disabled
                                        }
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (notificationsEnabled) brisa.greenAccent else brisa.orangeAccent
                                )
                            }
                        }

                        // Background Battery Settings Shortcut Row
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = brisa.orangePanelInner,
                            border = BorderStroke(1.dp, brisa.orangePanelBorder),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            onClick = onOpenBatterySettings,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("settings_battery_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.BatterySaver,
                                        contentDescription = null,
                                        tint = brisa.orangeAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.settings_battery_title),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = brisa.inkPrimary
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.settings_battery_action),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = brisa.orangeAccent
                                )
                            }
                        }
                    }
                }
            }

            // Sleep Timer Card (Frosted Neutral)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = brisa.frostedFill,
                    border = BorderStroke(1.2.dp, brisa.frostedBorder),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = brisa.greenAccent
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Temporizador para desligar",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = brisa.inkPrimary
                                )
                            }
                            if (uiState.sleepTimerRemainingSec != null) {
                                val mins = uiState.sleepTimerRemainingSec / 60
                                val secs = uiState.sleepTimerRemainingSec % 60
                                Text(
                                    text = "%d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = brisa.greenAccent
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SLEEP_TIMER_OPTIONS.forEach { (mins, label) ->
                                val selected = mins == uiState.sleepTimerSelectedMinutes
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) brisa.greenPanelFill else Color.Transparent,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) brisa.greenPanelBorder else brisa.frostedBorder
                                    ),
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    onClick = { onSetSleepTimer(mins) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                            color = if (selected) brisa.greenAccent else brisa.inkSecondary,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 12 Formatos Suportados Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_supported_formats_card"),
                    shape = RoundedCornerShape(26.dp),
                    color = brisa.greenPanelFill,
                    border = BorderStroke(1.2.dp, brisa.greenPanelBorder),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LibraryMusic,
                                contentDescription = null,
                                tint = brisa.greenAccent
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Formatos de áudio suportados",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = brisa.greenAccent
                            )
                        }

                        Text(
                            text = "Reprodução nativa com extração automática de metadados, capa embutida e equalizador em tempo real.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = brisa.inkSecondary
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AudioFileScanner.SUPPORTED_FORMATS.forEachIndexed { idx, fmt ->
                                val isOrange = idx % 2 == 1
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isOrange) brisa.orangePanelFill else brisa.greenPanelInner,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isOrange) brisa.orangePanelBorder else brisa.greenPanelBorder
                                    ),
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp
                                ) {
                                    Text(
                                        text = fmt,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isOrange) brisa.orangeAccent else brisa.greenAccent,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
