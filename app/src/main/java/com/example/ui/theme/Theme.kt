package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NabodigontoLightColorScheme = lightColorScheme(
    primary = Paddy,
    onPrimary = Color.White,
    primaryContainer = PaddyLight,
    onPrimaryContainer = PaddyDark,

    secondary = Ink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE1E8EE),
    onSecondaryContainer = Ink,

    tertiary = Dawn,
    onTertiary = InkDeep,
    tertiaryContainer = DawnLight,
    onTertiaryContainer = DawnDark,

    background = Paper,
    onBackground = Ink,

    surface = CardSurface,
    onSurface = Ink,
    surfaceVariant = PaperElevated,
    onSurfaceVariant = InkMuted,

    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFBFB),
    surfaceContainer = PaperElevated,
    surfaceContainerHigh = Color(0xFFE4EBE8),
    surfaceContainerHighest = Color(0xFFDCE4E1),

    outline = Hairline,
    outlineVariant = Color(0xFFE6ECEA),

    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedLight,
    onErrorContainer = Color(0xFF8C2117),
)

// Keep brand identity intentional even if darkTheme requested; default is Paper light theme
private val NabodigontoDarkColorScheme = darkColorScheme(
    primary = Color(0xFF55A580),
    onPrimary = InkDeep,
    primaryContainer = PaddyDark,
    onPrimaryContainer = PaddyLight,

    secondary = Color(0xFFB5C7D8),
    onSecondary = InkDeep,
    secondaryContainer = InkSoft,
    onSecondaryContainer = Color(0xFFEAF0F5),

    tertiary = Dawn,
    onTertiary = InkDeep,
    tertiaryContainer = Color(0xFF54380A),
    onTertiaryContainer = DawnLight,

    background = InkDeep,
    onBackground = Color(0xFFEEF3F1),

    surface = Ink,
    onSurface = Color(0xFFEEF3F1),
    surfaceVariant = InkSoft,
    onSurfaceVariant = Color(0xFFB9C7D4),

    outline = Color(0xFF2C465E),
    outlineVariant = Color(0xFF20364B),

    error = Color(0xFFEF6C5E),
    onError = Color(0xFF420A05),
    errorContainer = Color(0xFF691A12),
    onErrorContainer = AlertRedLight
)

val NabodigontoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NabodigontoTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) NabodigontoDarkColorScheme else NabodigontoLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NabodigontoShapes,
        content = content
    )
}
