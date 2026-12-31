package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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

@Immutable
data class BrisaExtendedColors(
    val isDark: Boolean,
    val bgTopLeft: Color,
    val bgCenter: Color,
    val bgRight: Color,
    val bgBottom: Color,
    val greenAccent: Color,
    val greenPanelFill: Color,
    val greenPanelBorder: Color,
    val orangeAccent: Color,
    val orangePanelFill: Color,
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
    greenPanelFill = LeafGreenSurface.copy(alpha = 0.80f),
    greenPanelBorder = LeafGreenBorder.copy(alpha = 0.72f),
    orangeAccent = AmberOrange,
    orangePanelFill = AmberOrangeSurface.copy(alpha = 0.84f),
    orangePanelBorder = AmberOrangeBorder.copy(alpha = 0.76f),
    frostedFill = FrostedGlassFill.copy(alpha = 0.76f),
    frostedBorder = FrostedGlassBorder.copy(alpha = 0.75f),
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
    greenPanelFill = DarkGreenSurface.copy(alpha = 0.85f),
    greenPanelBorder = LeafGreenLight.copy(alpha = 0.45f),
    orangeAccent = AmberOrangeLight,
    orangePanelFill = DarkOrangeSurface.copy(alpha = 0.85f),
    orangePanelBorder = AmberOrangeLight.copy(alpha = 0.45f),
    frostedFill = DarkFrostedFill.copy(alpha = 0.82f),
    frostedBorder = Color(0xFF3D4738),
    inkPrimary = DarkInkPrimary,
    inkSecondary = DarkInkSecondary
)

val LocalBrisaColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = LeafGreen,
    onPrimary = Color.White,
    primaryContainer = LeafGreenSurface,
    onPrimaryContainer = LeafGreenDark,
    secondary = AmberOrange,
    onSecondary = Color.White,
    secondaryContainer = AmberOrangeSurface,
    onSecondaryContainer = AmberOrangeDark,
    tertiary = LeafGreenLight,
    background = CreamCenter,
    onBackground = InkCharcoal,
    surface = FrostedGlassFill,
    onSurface = InkCharcoal,
    surfaceVariant = LeafGreenSurface,
    onSurfaceVariant = InkSecondary,
    outline = FrostedGlassBorder
)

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
    outline = Color(0xFF3D4738)
)

val BrisaShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun BrisaMusicaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalBrisaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BrisaTypography,
            shapes = BrisaShapes,
            content = content
        )
    }
}
