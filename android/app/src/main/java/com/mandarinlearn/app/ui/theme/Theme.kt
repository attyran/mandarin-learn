package com.mandarinlearn.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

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
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = true
                isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = InkAndPaperColorScheme,
        typography = InkAndPaperTypography,
        content = content
    )
}
