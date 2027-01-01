package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.AmberOrange
import com.example.ui.theme.AmberOrangeSurface
import com.example.ui.theme.AuroraLavender
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.AuroraPeach
import com.example.ui.theme.AuroraSky
import com.example.ui.theme.AuroraTaupe
import com.example.ui.theme.CrystalAqua
import com.example.ui.theme.CrystalLilac
import com.example.ui.theme.CrystalOpal
import com.example.ui.theme.CrystalPearl
import com.example.ui.theme.CrystalSeafoam
import com.example.ui.theme.DeepBlueAqua
import com.example.ui.theme.DeepBlueIce
import com.example.ui.theme.DeepBlueMist
import com.example.ui.theme.DeepBluePowder
import com.example.ui.theme.DeepBlueSlate
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.LeafGreenSurface
import com.example.ui.theme.LocalBrisaColors
import com.example.ui.theme.SageGlowTopLeft
import com.example.ui.theme.SolarApricot
import com.example.ui.theme.SolarButter
import com.example.ui.theme.SolarCream
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarSunlight
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldFrost
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.EmeraldSea
import com.example.ui.theme.FreshMintDew
import com.example.ui.theme.FreshMintIce
import com.example.ui.theme.FreshMintLeaf
import com.example.ui.theme.FreshMintTeal
import com.example.ui.theme.FreshMintWhite
import com.example.ui.theme.LavenderCloud
import com.example.ui.theme.LavenderIris
import com.example.ui.theme.LavenderOrchid
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.LavenderThistle
import com.example.ui.theme.OceanCrystalCyan
import com.example.ui.theme.OceanCrystalDeep
import com.example.ui.theme.OceanCrystalIce
import com.example.ui.theme.OceanCrystalLagoon
import com.example.ui.theme.OceanCrystalMid
import com.example.ui.theme.SandBlush
import com.example.ui.theme.SandIvory
import com.example.ui.theme.SandLinen
import com.example.ui.theme.SandStone
import com.example.ui.theme.SandWarm
import com.example.ui.theme.WinterLavenderBlue
import com.example.ui.theme.WinterPeriwinkle
import com.example.ui.theme.WinterSilver
import com.example.ui.theme.WinterSnow
import com.example.ui.theme.WinterSteel
import com.example.viewmodel.BrisaPlayerUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: BrisaPlayerUiState,
    onBack: () -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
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
                                    .heightIn(min = 50.dp)
                                    .testTag("theme_option_${mode.name}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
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
                                            color = if (selected) brisa.greenAccent else brisa.inkPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val swatches = palettePreviewSwatches(mode)
                                    if (swatches.isNotEmpty()) {
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            swatches.forEach { swatch ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(swatch)
                                                        .border(
                                                            0.7.dp,
                                                            brisa.inkSecondary.copy(alpha = 0.30f),
                                                            CircleShape
                                                        )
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
                        SettingsActionRow(
                            title = "Repetição",
                            valueText = repeatLabel,
                            icon = Icons.Rounded.Repeat,
                            accentColor = brisa.greenAccent,
                            backgroundColor = brisa.greenPanelInner,
                            borderColor = brisa.greenPanelBorder,
                            onClick = onCycleRepeat
                        )

                        // Equalizer Quick Access Row
                        SettingsActionRow(
                            title = "Equalizador de 5 bandas",
                            valueText = if (uiState.equalizer.enabled) uiState.equalizer.presetName else "Desativado",
                            icon = null,
                            accentColor = brisa.orangeAccent,
                            backgroundColor = brisa.orangePanelInner,
                            borderColor = brisa.orangePanelBorder,
                            onClick = onOpenEqualizer
                        )

                        // Playback Notifications Permission Row
                        SettingsActionRow(
                            title = stringResource(R.string.settings_notifications_title),
                            valueText = stringResource(
                                if (notificationsEnabled) {
                                    R.string.settings_notifications_enabled
                                } else {
                                    R.string.settings_notifications_disabled
                                }
                            ),
                            icon = if (notificationsEnabled) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Rounded.NotificationsOff
                            },
                            accentColor = brisa.greenAccent,
                            backgroundColor = brisa.greenPanelInner,
                            borderColor = brisa.greenPanelBorder,
                            onClick = onRequestNotifications,
                            modifier = Modifier.testTag("settings_notifications_button")
                        )

                        // Background Battery Settings Shortcut Row
                        SettingsActionRow(
                            title = stringResource(R.string.settings_battery_title),
                            valueText = stringResource(R.string.settings_battery_action),
                            icon = Icons.Rounded.BatterySaver,
                            accentColor = brisa.orangeAccent,
                            backgroundColor = brisa.orangePanelInner,
                            borderColor = brisa.orangePanelBorder,
                            onClick = onOpenBatterySettings,
                            modifier = Modifier.testTag("settings_battery_button")
                        )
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

@Composable
private fun SettingsActionRow(
    title: String,
    valueText: String,
    icon: ImageVector?,
    accentColor: Color,
    backgroundColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brisa = LocalBrisaColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = brisa.inkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = accentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private fun palettePreviewSwatches(mode: AppThemeMode): List<Color> = when (mode) {
    AppThemeMode.PASTEL_LIGHT -> listOf(SageGlowTopLeft, LeafGreenSurface, LeafGreen, AmberOrangeSurface, AmberOrange)
    AppThemeMode.AURORA_PASTEL -> listOf(AuroraPeach, AuroraTaupe, AuroraLavender, AuroraMint, AuroraSky)
    AppThemeMode.AZUL_PROFUNDO_PASTEL -> listOf(DeepBlueAqua, DeepBluePowder, DeepBlueSlate, DeepBlueIce, DeepBlueMist)
    AppThemeMode.INVERNO_PASTEL -> listOf(WinterPeriwinkle, WinterSteel, WinterLavenderBlue, WinterSilver, WinterSnow)
    AppThemeMode.CRISTAL_PASTEL -> listOf(CrystalSeafoam, CrystalAqua, CrystalOpal, CrystalPearl, CrystalLilac)
    AppThemeMode.OCRE_SOLAR_PASTEL -> listOf(SolarButter, SolarApricot, SolarGold, SolarCream, SolarSunlight)
    AppThemeMode.OCEANO_CRISTAL_PASTEL -> listOf(OceanCrystalCyan, OceanCrystalLagoon, OceanCrystalDeep, OceanCrystalMid, OceanCrystalIce)
    AppThemeMode.AREIA_ORGANICA_PASTEL -> listOf(SandStone, SandWarm, SandLinen, SandBlush, SandIvory)
    AppThemeMode.LAVANDA_SUAVE_PASTEL -> listOf(LavenderSoft, LavenderThistle, LavenderOrchid, LavenderIris, LavenderCloud)
    AppThemeMode.MENTA_FRESCA_PASTEL -> listOf(FreshMintIce, FreshMintLeaf, FreshMintTeal, FreshMintDew, FreshMintWhite)
    AppThemeMode.ESMERALDA_PASTEL -> listOf(EmeraldMint, EmeraldSage, EmeraldSea, EmeraldDeep, EmeraldFrost)
}
