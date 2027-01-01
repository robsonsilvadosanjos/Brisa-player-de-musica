package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AppThemeMode

@Immutable
data class BrisaExtendedColors(
    val isDark: Boolean,
    val bgTopLeft: Color,
    val bgCenter: Color,
    val bgRight: Color,
    val bgBottom: Color,
    val greenAccent: Color,
    val greenPanelFill: Color,
    val greenPanelInner: Color,
    val greenPanelBorder: Color,
    val orangeAccent: Color,
    val orangePanelFill: Color,
    val orangePanelInner: Color,
    val orangePanelBorder: Color,
    val frostedFill: Color,
    val frostedBorder: Color,
    val inkPrimary: Color,
    val inkSecondary: Color
)

private val LightExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = SageGlowTopLeft,
    bgCenter = CreamCenter,
    bgRight = PeachGlowRight,
    bgBottom = OliveGlowBottom,
    greenAccent = LeafGreen,
    greenPanelFill = LeafGreenSurface,
    greenPanelInner = LeafGreenInner,
    greenPanelBorder = LeafGreenBorder,
    orangeAccent = AmberOrange,
    orangePanelFill = AmberOrangeSurface,
    orangePanelInner = AmberOrangeInner,
    orangePanelBorder = AmberOrangeBorder,
    frostedFill = FrostedGlassFill,
    frostedBorder = FrostedGlassBorder,
    inkPrimary = InkCharcoal,
    inkSecondary = InkSecondary
)

private val DarkExtendedColors = BrisaExtendedColors(
    isDark = true,
    bgTopLeft = Color(0xFF1F3017),
    bgCenter = DarkBackgroundTop,
    bgRight = Color(0xFF332318),
    bgBottom = DarkBackgroundBottom,
    greenAccent = LeafGreenLight,
    greenPanelFill = DarkGreenSurface,
    greenPanelInner = DarkGreenInner,
    greenPanelBorder = DarkGreenBorder,
    orangeAccent = AmberOrangeLight,
    orangePanelFill = DarkOrangeSurface,
    orangePanelInner = DarkOrangeInner,
    orangePanelBorder = DarkOrangeBorder,
    frostedFill = DarkFrostedFill,
    frostedBorder = DarkFrostedBorder,
    inkPrimary = DarkInkPrimary,
    inkSecondary = DarkInkSecondary
)

private val AuroraExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = AuroraMint,
    bgCenter = AuroraBgCenter,
    bgRight = AuroraPeach,
    bgBottom = AuroraSky,
    greenAccent = AuroraMintAccent,
    greenPanelFill = AuroraMint,
    greenPanelInner = AuroraMintInner,
    greenPanelBorder = AuroraMintBorder,
    orangeAccent = AuroraPeachAccent,
    orangePanelFill = AuroraPeach,
    orangePanelInner = AuroraPeachInner,
    orangePanelBorder = AuroraPeachBorder,
    frostedFill = AuroraFrostedFill,
    frostedBorder = AuroraFrostedBorder,
    inkPrimary = AuroraInkPrimary,
    inkSecondary = AuroraInkSecondary
)

private val DeepBlueExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = DeepBluePowder,
    bgCenter = DeepBlueMist,
    bgRight = DeepBlueSlate,
    bgBottom = DeepBlueAqua,
    greenAccent = DeepBlueAquaAccent,
    greenPanelFill = DeepBlueAqua,
    greenPanelInner = DeepBlueAquaInner,
    greenPanelBorder = DeepBlueAquaBorder,
    orangeAccent = DeepBlueSlateAccent,
    orangePanelFill = DeepBlueSlate,
    orangePanelInner = DeepBlueSlateInner,
    orangePanelBorder = DeepBlueSlateBorder,
    frostedFill = DeepBlueIce,
    frostedBorder = DeepBlueSlate,
    inkPrimary = DeepBlueInkPrimary,
    inkSecondary = DeepBlueInkSecondary
)

private val WinterExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = WinterSteel,
    bgCenter = WinterSnow,
    bgRight = WinterLavenderBlue,
    bgBottom = WinterPeriwinkle,
    greenAccent = WinterAccentPrimary,
    greenPanelFill = WinterPeriwinkle,
    greenPanelInner = WinterInnerPrimary,
    greenPanelBorder = WinterBorderPrimary,
    orangeAccent = WinterAccentSecondary,
    orangePanelFill = WinterLavenderBlue,
    orangePanelInner = WinterInnerSecondary,
    orangePanelBorder = WinterBorderSecondary,
    frostedFill = WinterFrostedFill,
    frostedBorder = WinterFrostedBorder,
    inkPrimary = WinterInkPrimary,
    inkSecondary = WinterInkSecondary
)

private val CrystalExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = CrystalAqua,
    bgCenter = CrystalPearl,
    bgRight = CrystalLilac,
    bgBottom = CrystalOpal,
    greenAccent = CrystalAquaAccent,
    greenPanelFill = CrystalSeafoam,
    greenPanelInner = CrystalAquaInner,
    greenPanelBorder = CrystalAquaBorder,
    orangeAccent = CrystalLilacAccent,
    orangePanelFill = CrystalLilac,
    orangePanelInner = CrystalLilacInner,
    orangePanelBorder = CrystalLilacBorder,
    frostedFill = CrystalOpal,
    frostedBorder = CrystalFrostedBorder,
    inkPrimary = CrystalInkPrimary,
    inkSecondary = CrystalInkSecondary
)

private val SolarExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = SolarButter,
    bgCenter = SolarSunlight,
    bgRight = SolarApricot,
    bgBottom = SolarCream,
    greenAccent = SolarOchreAccent,
    greenPanelFill = SolarCream,
    greenPanelInner = SolarOchreInner,
    greenPanelBorder = SolarOchreBorder,
    orangeAccent = SolarApricotAccent,
    orangePanelFill = SolarApricot,
    orangePanelInner = SolarApricotInner,
    orangePanelBorder = SolarApricotBorder,
    frostedFill = SolarFrostedFill,
    frostedBorder = SolarFrostedBorder,
    inkPrimary = SolarInkPrimary,
    inkSecondary = SolarInkSecondary
)

private val OceanCrystalExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = OceanCrystalCyan,
    bgCenter = OceanCrystalMist,
    bgRight = OceanCrystalDeep,
    bgBottom = OceanCrystalIce,
    greenAccent = OceanCrystalAccentPrimary,
    greenPanelFill = OceanCrystalIce,
    greenPanelInner = OceanCrystalInnerPrimary,
    greenPanelBorder = OceanCrystalBorderPrimary,
    orangeAccent = OceanCrystalAccentSecondary,
    orangePanelFill = OceanCrystalMid,
    orangePanelInner = OceanCrystalInnerSecondary,
    orangePanelBorder = OceanCrystalBorderSecondary,
    frostedFill = OceanCrystalFrostedFill,
    frostedBorder = OceanCrystalFrostedBorder,
    inkPrimary = OceanCrystalInkPrimary,
    inkSecondary = OceanCrystalInkSecondary
)

private val SandExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = SandWarm,
    bgCenter = SandIvory,
    bgRight = SandStone,
    bgBottom = SandLinen,
    greenAccent = SandAccentPrimary,
    greenPanelFill = SandBlush,
    greenPanelInner = SandInnerPrimary,
    greenPanelBorder = SandBorderPrimary,
    orangeAccent = SandAccentSecondary,
    orangePanelFill = SandWarm,
    orangePanelInner = SandInnerSecondary,
    orangePanelBorder = SandBorderSecondary,
    frostedFill = SandFrostedFill,
    frostedBorder = SandFrostedBorder,
    inkPrimary = SandInkPrimary,
    inkSecondary = SandInkSecondary
)

private val LavenderExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = LavenderSoft,
    bgCenter = LavenderCloud,
    bgRight = LavenderThistle,
    bgBottom = LavenderIris,
    greenAccent = LavenderAccentPrimary,
    greenPanelFill = LavenderSoft,
    greenPanelInner = LavenderInnerPrimary,
    greenPanelBorder = LavenderBorderPrimary,
    orangeAccent = LavenderAccentSecondary,
    orangePanelFill = LavenderThistle,
    orangePanelInner = LavenderInnerSecondary,
    orangePanelBorder = LavenderBorderSecondary,
    frostedFill = LavenderFrostedFill,
    frostedBorder = LavenderFrostedBorder,
    inkPrimary = LavenderInkPrimary,
    inkSecondary = LavenderInkSecondary
)

private val FreshMintExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = FreshMintLeaf,
    bgCenter = FreshMintWhite,
    bgRight = FreshMintIce,
    bgBottom = FreshMintTeal,
    greenAccent = FreshMintAccentPrimary,
    greenPanelFill = FreshMintLeaf,
    greenPanelInner = FreshMintInnerPrimary,
    greenPanelBorder = FreshMintBorderPrimary,
    orangeAccent = FreshMintAccentSecondary,
    orangePanelFill = FreshMintIce,
    orangePanelInner = FreshMintInnerSecondary,
    orangePanelBorder = FreshMintBorderSecondary,
    frostedFill = FreshMintDew,
    frostedBorder = FreshMintFrostedBorder,
    inkPrimary = FreshMintInkPrimary,
    inkSecondary = FreshMintInkSecondary
)

private val EmeraldExtendedColors = BrisaExtendedColors(
    isDark = false,
    bgTopLeft = EmeraldSage,
    bgCenter = EmeraldFrost,
    bgRight = EmeraldDeep,
    bgBottom = EmeraldMint,
    greenAccent = EmeraldAccentPrimary,
    greenPanelFill = EmeraldMint,
    greenPanelInner = EmeraldInnerPrimary,
    greenPanelBorder = EmeraldBorderPrimary,
    orangeAccent = EmeraldAccentSecondary,
    orangePanelFill = EmeraldSage,
    orangePanelInner = EmeraldInnerSecondary,
    orangePanelBorder = EmeraldBorderSecondary,
    frostedFill = EmeraldFrostedFill,
    frostedBorder = EmeraldFrostedBorder,
    inkPrimary = EmeraldInkPrimary,
    inkSecondary = EmeraldInkSecondary
)

val LocalBrisaColors = staticCompositionLocalOf { LightExtendedColors }

private fun buildLightColorScheme(ext: BrisaExtendedColors) = lightColorScheme(
    primary = ext.greenAccent,
    onPrimary = Color.White,
    primaryContainer = ext.greenPanelFill,
    onPrimaryContainer = ext.inkPrimary,
    secondary = ext.orangeAccent,
    onSecondary = Color.White,
    secondaryContainer = ext.orangePanelFill,
    onSecondaryContainer = ext.inkPrimary,
    tertiary = ext.greenPanelBorder,
    background = ext.bgCenter,
    onBackground = ext.inkPrimary,
    surface = ext.frostedFill,
    onSurface = ext.inkPrimary,
    surfaceVariant = ext.greenPanelFill,
    onSurfaceVariant = ext.inkSecondary,
    outline = ext.frostedBorder
)

private val LightColorScheme = buildLightColorScheme(LightExtendedColors)
private val AuroraColorScheme = buildLightColorScheme(AuroraExtendedColors)
private val DeepBlueColorScheme = buildLightColorScheme(DeepBlueExtendedColors)
private val WinterColorScheme = buildLightColorScheme(WinterExtendedColors)
private val CrystalColorScheme = buildLightColorScheme(CrystalExtendedColors)
private val SolarColorScheme = buildLightColorScheme(SolarExtendedColors)
private val OceanCrystalColorScheme = buildLightColorScheme(OceanCrystalExtendedColors)
private val SandColorScheme = buildLightColorScheme(SandExtendedColors)
private val LavenderColorScheme = buildLightColorScheme(LavenderExtendedColors)
private val FreshMintColorScheme = buildLightColorScheme(FreshMintExtendedColors)
private val EmeraldColorScheme = buildLightColorScheme(EmeraldExtendedColors)

private val DarkColorScheme = darkColorScheme(
    primary = LeafGreenLight,
    onPrimary = Color(0xFF182904),
    primaryContainer = DarkGreenSurface,
    onPrimaryContainer = LeafGreenLight,
    secondary = AmberOrangeLight,
    onSecondary = Color(0xFF331800),
    secondaryContainer = DarkOrangeSurface,
    onSecondaryContainer = AmberOrangeLight,
    background = DarkBackgroundTop,
    onBackground = DarkInkPrimary,
    surface = DarkFrostedFill,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkGreenSurface,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkFrostedBorder
)

val BrisaShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun BrisaMusicaTheme(
    themeMode: AppThemeMode = AppThemeMode.PASTEL_LIGHT,
    content: @Composable () -> Unit
) {
    val extendedColors = when (themeMode) {
        AppThemeMode.PASTEL_LIGHT -> LightExtendedColors
        AppThemeMode.AURORA_PASTEL -> AuroraExtendedColors
        AppThemeMode.AZUL_PROFUNDO_PASTEL -> DeepBlueExtendedColors
        AppThemeMode.INVERNO_PASTEL -> WinterExtendedColors
        AppThemeMode.CRISTAL_PASTEL -> CrystalExtendedColors
        AppThemeMode.OCRE_SOLAR_PASTEL -> SolarExtendedColors
        AppThemeMode.OCEANO_CRISTAL_PASTEL -> OceanCrystalExtendedColors
        AppThemeMode.AREIA_ORGANICA_PASTEL -> SandExtendedColors
        AppThemeMode.LAVANDA_SUAVE_PASTEL -> LavenderExtendedColors
        AppThemeMode.MENTA_FRESCA_PASTEL -> FreshMintExtendedColors
        AppThemeMode.ESMERALDA_PASTEL -> EmeraldExtendedColors
    }
    val colorScheme = when (themeMode) {
        AppThemeMode.PASTEL_LIGHT -> LightColorScheme
        AppThemeMode.AURORA_PASTEL -> AuroraColorScheme
        AppThemeMode.AZUL_PROFUNDO_PASTEL -> DeepBlueColorScheme
        AppThemeMode.INVERNO_PASTEL -> WinterColorScheme
        AppThemeMode.CRISTAL_PASTEL -> CrystalColorScheme
        AppThemeMode.OCRE_SOLAR_PASTEL -> SolarColorScheme
        AppThemeMode.OCEANO_CRISTAL_PASTEL -> OceanCrystalColorScheme
        AppThemeMode.AREIA_ORGANICA_PASTEL -> SandColorScheme
        AppThemeMode.LAVANDA_SUAVE_PASTEL -> LavenderColorScheme
        AppThemeMode.MENTA_FRESCA_PASTEL -> FreshMintColorScheme
        AppThemeMode.ESMERALDA_PASTEL -> EmeraldColorScheme
    }

    CompositionLocalProvider(LocalBrisaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BrisaTypography,
            shapes = BrisaShapes,
            content = content
        )
    }
}
