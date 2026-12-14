package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val XenoDarkColorScheme = darkColorScheme(
    primary = LavenderAccent,
    onPrimary = ObsidianBg,
    primaryContainer = LavenderContainer,
    onPrimaryContainer = LavenderBright,
    secondary = SlateSecondary,
    onSecondary = ObsidianBg,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = SilverText,
    tertiary = EmeraldOnline,
    onTertiary = ObsidianBg,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldOnline,
    error = CrimsonStop,
    onError = SilverText,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonStop,
    background = ObsidianBg,
    onBackground = SilverText,
    surface = CardSurface,
    onSurface = SilverText,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = SlateSecondary,
    outline = CardBorder,
    outlineVariant = CardBorderSubtle
)

val XenoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun XenoModzzTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = XenoDarkColorScheme,
        typography = XenoTypography,
        shapes = XenoShapes,
        content = content
    )
}
