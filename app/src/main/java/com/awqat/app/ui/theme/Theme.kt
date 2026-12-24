package com.awqat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF8DEC9),
    onPrimaryContainer = Color(0xFF4A2511),
    secondary = Color(0xFF7A6A4E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF0E3CC),
    onSecondaryContainer = Color(0xFF3A2F1B),
    tertiary = GoldOchre,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF4E4B6),
    onTertiaryContainer = Color(0xFF4A3A00),
    background = Paper,
    onBackground = Ink,
    surface = PaperHigh,
    onSurface = Ink,
    surfaceVariant = SandDeep,
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFA8987F),
    outlineVariant = Color(0xFFE7D9C2),
    surfaceTint = Terracotta,
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    surfaceDim = Color(0xFFE9DDC9),
    surfaceBright = Color(0xFFFFFCF5),
    surfaceContainerLowest = Color(0xFFFFFEFA),
    surfaceContainerLow = Color(0xFFFBF4E8),
    surfaceContainer = Color(0xFFF8F0E1),
    surfaceContainerHigh = Color(0xFFF4EAD9),
    surfaceContainerHighest = Color(0xFFEFE4D1),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE7A77D),
    onPrimary = Color(0xFF3A1C0A),
    primaryContainer = Color(0xFF5C3620),
    onPrimaryContainer = Color(0xFFFFDCC7),
    secondary = Color(0xFFD8C7A9),
    onSecondary = Color(0xFF3A2F1B),
    secondaryContainer = Color(0xFF473B29),
    onSecondaryContainer = Color(0xFFF2E2C6),
    tertiary = Color(0xFFE9C65A),
    onTertiary = Color(0xFF3C2F00),
    tertiaryContainer = Color(0xFF4E3F10),
    onTertiaryContainer = Color(0xFFFFE9A8),
    background = NightInk,
    onBackground = Cream,
    surface = NightSurface,
    onSurface = Cream,
    surfaceVariant = NightVariant,
    onSurfaceVariant = CreamMuted,
    outline = Color(0xFF9C8E77),
    outlineVariant = Color(0xFF3E3320),
    surfaceTint = Color(0xFFE7A77D),
    inverseSurface = Cream,
    inverseOnSurface = NightInk,
    surfaceDim = Color(0xFF130C02),
    surfaceBright = Color(0xFF33291A),
    surfaceContainerLowest = Color(0xFF0E0902),
    surfaceContainerLow = Color(0xFF1A1208),
    surfaceContainer = Color(0xFF1F1609),
    surfaceContainerHigh = Color(0xFF261C0F),
    surfaceContainerHighest = Color(0xFF2E2213),
)

val AwqatShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun AwqatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AwqatTypography,
        shapes = AwqatShapes,
        content = content,
    )
}
