package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SouqLightColorScheme = lightColorScheme(
    primary = SouqTerracotta,
    onPrimary = SouqCreamLight,
    primaryContainer = SouqTerracottaSoft,
    onPrimaryContainer = SouqInk,
    secondary = SouqSage,
    onSecondary = SouqCreamLight,
    secondaryContainer = SouqSageSoft,
    onSecondaryContainer = SouqInk,
    tertiary = SouqHoney,
    onTertiary = SouqInk,
    tertiaryContainer = SouqHoneySoft,
    onTertiaryContainer = SouqInk,
    background = SouqCream,
    onBackground = SouqInk,
    surface = SouqCreamLight,
    onSurface = SouqInk,
    surfaceVariant = SouqParchment,
    onSurfaceVariant = SouqInkSoft,
    outline = SouqInk,
    outlineVariant = SouqInkFaint,
    error = SouqRose,
    onError = SouqCreamLight
)

val SouqShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SouqAlTarteebTheme(
    content: @Composable () -> Unit
) {
    // Always render in Arabic RTL layout across the entire game
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = SouqLightColorScheme,
            typography = SouqTypography,
            shapes = SouqShapes,
            content = content
        )
    }
}
