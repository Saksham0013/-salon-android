package com.saksham.salon.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LuxeLightColorScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Pearl,
    primaryContainer = ChampagneMuted,
    onPrimaryContainer = Ink,
    secondary = Clay,
    onSecondary = Pearl,
    secondaryContainer = ClayLight,
    onSecondaryContainer = Ink,
    tertiary = Moss,
    onTertiary = Pearl,
    tertiaryContainer = MossLight,
    onTertiaryContainer = Ink,
    background = Linen,
    onBackground = Ink,
    surface = Pearl,
    onSurface = Ink,
    surfaceVariant = Linen,
    onSurfaceVariant = Color(0xFF4A443C),
    outline = OutlineWarm,
    outlineVariant = Color(0x33D7B46A),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorCrimsonLight,
    onErrorContainer = ErrorCrimson
)

private val LuxeDarkColorScheme = darkColorScheme(
    primary = Champagne,
    onPrimary = Ink,
    primaryContainer = InkSoft,
    onPrimaryContainer = Champagne,
    secondary = Blush,
    onSecondary = Ink,
    secondaryContainer = Color(0xFF3A2E28),
    onSecondaryContainer = Pearl,
    tertiary = Moss,
    onTertiary = Pearl,
    background = Ink,
    onBackground = Pearl,
    surface = InkSoft,
    onSurface = Pearl,
    surfaceVariant = Color(0xFF2D2924),
    onSurfaceVariant = Color(0xFFD5CCC0),
    outline = Color(0x40D7B46A),
    outlineVariant = Color(0x26FFFAF4),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

@Composable
fun SalonTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LuxeDarkColorScheme else LuxeLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SalonTypography,
        shapes = SalonShapes,
        content = content
    )
}
