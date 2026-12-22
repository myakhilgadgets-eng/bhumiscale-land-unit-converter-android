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

@Immutable
data class BhumiColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceTop: Color,
    val surfaceMuted: Color,
    val surfaceSubtle: Color,
    val surfaceHeader: Color,
    val surfaceHighlight: Color,
    val rowHighlight: Color,
    val border: Color,
    val borderSubtle: Color,
    val borderInput: Color,
    val primaryButton: Color,
    val primaryAccent: Color,
    val resultText: Color,
    val resultBorder: Color,
    val onBackground: Color,
    val onSurfaceSecondary: Color,
    val onSurfaceTertiary: Color,
    val danger: Color,
    val chipActiveBg: Color,
    val chipActiveText: Color,
    val gridLine: Color,
    val benchmarkStroke: Color,
    val plotFill: Color,
    val plotStroke: Color
)

private val LightBhumiColors = BhumiColors(
    isDark = false,
    background = LightBackground,
    surface = LightSurface,
    surfaceTop = LightSurface.copy(alpha = 0.94f),
    surfaceMuted = LightSurfaceMuted,
    surfaceSubtle = LightSurfaceSubtle,
    surfaceHeader = LightSurfaceHeader,
    surfaceHighlight = LightSurfaceHighlight,
    rowHighlight = LightRowHighlight,
    border = LightBorder,
    borderSubtle = LightBorderSubtle,
    borderInput = LightBorderInput,
    primaryButton = LightPrimary,
    primaryAccent = LightPrimary,
    resultText = LightPrimaryText,
    resultBorder = LightPrimaryBorder,
    onBackground = LightOnBackground,
    onSurfaceSecondary = LightOnSurfaceSecondary,
    onSurfaceTertiary = LightOnSurfaceTertiary,
    danger = DangerLight,
    chipActiveBg = LightOnBackground,
    chipActiveText = Color.White,
    gridLine = Color(0xFFDDE5E0),
    benchmarkStroke = Color(0xFF6D7E76),
    plotFill = Color(0x330F6B4B),
    plotStroke = Color(0xFF0F6B4B)
)

private val DarkBhumiColors = BhumiColors(
    isDark = true,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceTop = DarkSurfaceTop.copy(alpha = 0.94f),
    surfaceMuted = DarkSurfaceMuted,
    surfaceSubtle = DarkSurfaceSubtle,
    surfaceHeader = DarkSurfaceHeader,
    surfaceHighlight = DarkSurfaceHighlight,
    rowHighlight = DarkRowHighlight,
    border = DarkBorder,
    borderSubtle = DarkBorderSubtle,
    borderInput = DarkBorderInput,
    primaryButton = DarkPrimary,
    primaryAccent = DarkPrimaryAccent,
    resultText = DarkPrimaryText,
    resultBorder = DarkPrimaryBorder,
    onBackground = DarkOnBackground,
    onSurfaceSecondary = DarkOnSurfaceSecondary,
    onSurfaceTertiary = DarkOnSurfaceTertiary,
    danger = DangerDark,
    chipActiveBg = DarkOnBackground,
    chipActiveText = DarkBackground,
    gridLine = Color(0xFF1E2C27),
    benchmarkStroke = Color(0xFF6D7F78),
    plotFill = Color(0x402BA378),
    plotStroke = Color(0xFF47C295)
)

val LocalBhumiColors = staticCompositionLocalOf { LightBhumiColors }

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightSurfaceHighlight,
    onPrimaryContainer = LightPrimaryText,
    secondary = LightSurfaceSubtle,
    onSecondary = LightOnBackground,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceSubtle,
    onSurfaceVariant = LightOnSurfaceSecondary,
    outline = LightBorder,
    outlineVariant = LightBorderSubtle,
    error = DangerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryAccent,
    onPrimary = DarkBackground,
    primaryContainer = DarkSurfaceHighlight,
    onPrimaryContainer = DarkPrimaryText,
    secondary = DarkSurfaceSubtle,
    onSecondary = DarkOnBackground,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceSubtle,
    onSurfaceVariant = DarkOnSurfaceSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorderSubtle,
    error = DangerDark
)

val BhumiShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

object BhumiTheme {
    val colors: BhumiColors
        @Composable get() = LocalBhumiColors.current
}

@Composable
fun BhumiScaleTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val extendedColors = if (darkTheme) DarkBhumiColors else LightBhumiColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalBhumiColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BhumiTypography,
            shapes = BhumiShapes,
            content = content
        )
    }
}
