package com.ailo.langile.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AiloColorScheme = lightColorScheme(
    primary = Green800,
    onPrimary = White,
    primaryContainer = Mint2,
    onPrimaryContainer = GreenDeep,
    secondary = Coral,
    onSecondary = White,
    secondaryContainer = CoralMist,
    onSecondaryContainer = CoralDark,
    tertiary = Blue,
    onTertiary = White,
    tertiaryContainer = BlueMist,
    onTertiaryContainer = Blue,
    background = Cream,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = Mist,
    onSurfaceVariant = Muted,
    outline = Line,
    outlineVariant = LineSoft,
)

private val AiloShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(11.dp),
    medium = RoundedCornerShape(15.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun AiloTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AiloColorScheme,
        typography = AiloTypography,
        shapes = AiloShapes,
        content = content,
    )
}
