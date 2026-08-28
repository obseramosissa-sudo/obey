package com.example.ethiospot.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.*

/**
 * 10. Reusable EthioSpot LoadingState
 * Provides:
 * - Shimmer skeleton card effect
 * - Centered Spinner with Brand message
 */
@Composable
fun EthioSpotLoadingState(
    modifier: Modifier = Modifier,
    message: String = "Finding top spots in Ethiopia...",
    isDark: Boolean = false,
    testTag: String = "loading_state_indicator"
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(EthioSpotSpacing.xxl)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(42.dp),
            color = if (isDark) BrandGreenLight else BrandGreen,
            strokeWidth = 3.5.dp
        )

        Spacer(modifier = Modifier.height(EthioSpotSpacing.md))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDark) TextSecondaryDark else TextSecondaryLight,
            fontSize = 13.5.sp
        )
    }
}

/**
 * Modern Skeleton Card with Shimmer
 */
@Composable
fun EthioSpotCardSkeleton(
    modifier: Modifier = Modifier,
    isDark: Boolean = false
) {
    val shimmerColors = if (isDark) {
        listOf(
            Color(0xFF1B2E44),
            Color(0xFF28415E),
            Color(0xFF1B2E44)
        )
    } else {
        listOf(
            Color(0xFFE5E7EB),
            Color(0xFFF3F4F6),
            Color(0xFFE5E7EB)
        )
    }

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_anim"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(EthioSpotShapes.large),
        shape = EthioSpotShapes.large,
        color = if (isDark) CardDark else Color.White
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(brush)
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(18.dp)
                        .clip(EthioSpotShapes.small)
                        .background(brush)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(14.dp)
                        .clip(EthioSpotShapes.small)
                        .background(brush)
                )
            }
        }
    }
}
