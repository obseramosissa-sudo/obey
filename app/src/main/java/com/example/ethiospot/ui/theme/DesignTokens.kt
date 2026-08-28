package com.example.ethiospot.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * EthioSpot Comprehensive Design System Tokens
 * Defines spacing, corner radii, elevation, icon sizes, glassmorphism brushes, and card styles.
 */
object EthioSpotSpacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val base: Dp = 16.dp
    val lg: Dp = 20.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
    val xxxl: Dp = 40.dp
    val screenHorizontal: Dp = 16.dp
}

object EthioSpotRadii {
    val xs: Dp = 6.dp
    val sm: Dp = 10.dp
    val md: Dp = 16.dp
    val lg: Dp = 22.dp
    val xl: Dp = 28.dp
    val pill: Dp = 100.dp
}

object EthioSpotShapes {
    val small = RoundedCornerShape(EthioSpotRadii.sm)
    val medium = RoundedCornerShape(EthioSpotRadii.md)
    val large = RoundedCornerShape(EthioSpotRadii.lg)
    val extraLarge = RoundedCornerShape(EthioSpotRadii.xl)
    val circle = CircleShape
    val pill = RoundedCornerShape(EthioSpotRadii.pill)
}

object EthioSpotElevations {
    val none: Dp = 0.dp
    val low: Dp = 2.dp
    val medium: Dp = 4.dp
    val high: Dp = 8.dp
}

object EthioSpotIconSizes {
    val xs: Dp = 14.dp
    val sm: Dp = 18.dp
    val md: Dp = 22.dp
    val lg: Dp = 26.dp
    val xl: Dp = 32.dp
    val xxl: Dp = 48.dp
}

object EthioSpotTouchTargets {
    val minTouchTarget: Dp = 48.dp
    val buttonHeight: Dp = 52.dp
    val buttonHeightCompact: Dp = 40.dp
    val searchBarHeight: Dp = 54.dp
    val chipHeight: Dp = 38.dp
}

object EthioSpotGradients {
    val CanvasDark = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF132B20),
            Color(0xFF0E1E17),
            Color(0xFF08140E)
        )
    )

    val HeroForestCard = Brush.linearGradient(
        colors = listOf(
            Color(0xFF224A37),
            Color(0xFF173829),
            Color(0xFF0F281D)
        )
    )

    val FrostedCard = Brush.verticalGradient(
        colors = listOf(
            Color(0x99244E3B),
            Color(0xCC132D21)
        )
    )

    val PrimaryBrandGradient = Brush.linearGradient(
        colors = listOf(BrandGreenLight, Color(0xFF5ABF7C))
    )

    val MintCapsuleGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFFD4F1C7), Color(0xFFBBE5AD))
    )

    val PremiumGoldGradient = Brush.linearGradient(
        colors = listOf(BrandGold, BrandGoldDark)
    )

    val DarkGlassSurfaceGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xCC1A382B),
            Color(0xE610261C)
        )
    )

    val LightGlassSurfaceGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xF2FFFFFF),
            Color(0xFAF4F8F5)
        )
    )

    val ImageDarkOverlay = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            Color.Black.copy(alpha = 0.35f),
            Color.Black.copy(alpha = 0.85f)
        )
    )

    val LeafGlassGreenGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xEE1E4634),
            Color(0xF50F261B)
        )
    )
}

/**
 * Modern Glassmorphism & Translucent Border tokens
 */
object EthioSpotBorders {
    @Composable
    fun subtle(isDark: Boolean): BorderStroke {
        return BorderStroke(
            width = 1.dp,
            color = if (isDark) Color(0x338CE4A8) else BorderLight
        )
    }

    @Composable
    fun glass(isDark: Boolean): BorderStroke {
        return BorderStroke(
            width = 1.dp,
            color = if (isDark) Color(0x40FFFFFF) else BrandGreen.copy(alpha = 0.15f)
        )
    }

    @Composable
    fun glowing(isDark: Boolean): BorderStroke {
        return BorderStroke(
            width = 1.2.dp,
            color = if (isDark) Color(0x808CE4A8) else BrandGreenLight
        )
    }

    @Composable
    fun active(): BorderStroke {
        return BorderStroke(width = 1.5.dp, color = BrandGreenLight)
    }
}
