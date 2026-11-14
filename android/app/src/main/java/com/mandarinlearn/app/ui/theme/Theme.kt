package com.mandarinlearn.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val InkAndPaperColorScheme = lightColorScheme(
    primary = VermilionSeal,
    onPrimary = Color.White,
    secondary = SecondaryInk,
    onSecondary = Color.White,
    background = PaperCreamBackground,
    onBackground = PrimaryInk,
    surface = PaperCardSurface,
    onSurface = PrimaryInk,
    surfaceVariant = PaperCreamBackground,
    onSurfaceVariant = SecondaryInk,
    outline = PaperBorder
)

@Composable
fun MandarinLearnTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = InkAndPaperColorScheme,
        typography = InkAndPaperTypography,
        content = content
    )
}
