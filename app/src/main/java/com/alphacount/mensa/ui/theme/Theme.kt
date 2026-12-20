package com.alphacount.mensa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HighContrastLightScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = NavyOnPrimary,
    primaryContainer = NavyPrimaryContainer,
    onPrimaryContainer = NavyOnPrimaryContainer,
    secondary = OtherButtonBg,
    onSecondary = OtherButtonFg,
    tertiary = BisButtonBg,
    onTertiary = BisButtonFg,
    background = BackgroundLight,
    onBackground = InkDark,
    surface = SurfaceWhite,
    onSurface = InkDark,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkMuted,
    outline = BorderStrong,
    error = DangerRed
)

@Composable
fun AlphaCountMensaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HighContrastLightScheme,
        typography = MensaTypography,
        content = content
    )
}
