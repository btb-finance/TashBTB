package com.btb.tash.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val TashColors = darkColorScheme(
    primary = Gold,
    onPrimary = CardBlack,
    primaryContainer = FeltGreenDark,
    onPrimaryContainer = GoldLight,
    secondary = GoldLight,
    onSecondary = CardBlack,
    background = FeltGreen,
    onBackground = CardWhite,
    surface = SurfaceDark,
    onSurface = CardWhite,
    surfaceVariant = FeltGreenDark,
    onSurfaceVariant = Cream,
    error = CardRed,
    onError = Color.White,
)

private val TashLightColors = lightColorScheme(
    primary = FeltGreenDark,
    onPrimary = Color.White,
    primaryContainer = GoldLight,
    onPrimaryContainer = CardBlack,
    secondary = Gold,
    background = Cream,
    onBackground = CardBlack,
    surface = CardWhite,
    onSurface = CardBlack,
    error = CardRed,
)

@Composable
fun TashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // The felt-table look is intentional, so we use the dark (green) scheme by default.
    val colorScheme = if (darkTheme) TashColors else TashColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = FeltGreenDark.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = TashTypography,
        content = content,
    )
}
