package com.example.ethiospot.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = BrandGreenLight,
    onPrimary = Color(0xFF0A2016),
    primaryContainer = BrandGreenContainerLight,
    onPrimaryContainer = OnBrandGreenContainerLight,
    secondary = BrandGold,
    onSecondary = Color(0xFF261900),
    tertiary = BrandMintPill,
    onTertiary = OnBrandMintPill,
    background = SurfaceLight,
    onBackground = TextPrimaryLight,
    surface = CardLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFE8F2EC),
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight,
    error = StatusError,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandGreenLight,
    onPrimary = Color(0xFF061A10),
    primaryContainer = BrandGreenContainerDark,
    onPrimaryContainer = OnBrandGreenContainerDark,
    secondary = BrandGold,
    onSecondary = Color(0xFF261900),
    secondaryContainer = BrandGoldContainerDark,
    onSecondaryContainer = OnBrandGoldContainerDark,
    tertiary = BrandMintPill,
    onTertiary = OnBrandMintPill,
    tertiaryContainer = BrandGreenContainerDark,
    onTertiaryContainer = OnBrandGreenContainerDark,
    background = SurfaceDark,
    onBackground = TextPrimaryDark,
    surface = CardDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardDarkElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark,
    error = StatusError,
    onError = Color.White
)

@Composable
fun EthioSpotTheme(
    darkTheme: Boolean = true, // Default to dark forest glassmorphism
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = SurfaceDark.toArgb()
            window.navigationBarColor = SurfaceDark.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EthioSpotTypography,
        content = content
    )
}
