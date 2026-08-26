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
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = BrandGreenContainer,
    onPrimaryContainer = OnBrandGreenContainer,
    secondary = BrandGreenLight,
    onSecondary = Color.White,
    tertiary = BrandGold,
    onTertiary = TextPrimaryLight,
    tertiaryContainer = BrandGoldContainer,
    onTertiaryContainer = OnBrandGoldContainer,
    background = SurfaceLight,
    onBackground = TextPrimaryLight,
    surface = CardLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFF1F5F3),
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandGreenLight,
    onPrimary = Color(0xFF021B0A),
    primaryContainer = BrandGreenContainerDark,
    onPrimaryContainer = OnBrandGreenContainerDark,
    secondary = BrandGold,
    onSecondary = Color(0xFF261900),
    secondaryContainer = BrandGoldContainerDark,
    onSecondaryContainer = OnBrandGoldContainerDark,
    tertiary = BrandGold,
    onTertiary = Color(0xFF261900),
    tertiaryContainer = BrandGoldContainerDark,
    onTertiaryContainer = OnBrandGoldContainerDark,
    background = SurfaceDark,
    onBackground = TextPrimaryDark,
    surface = CardDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardDarkElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark
)

@Composable
fun EthioSpotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = if (darkTheme) SurfaceDark.toArgb() else BrandGreen.toArgb()
            window.navigationBarColor = if (darkTheme) SurfaceDark.toArgb() else Color.White.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EthioSpotTypography,
        content = content
    )
}
