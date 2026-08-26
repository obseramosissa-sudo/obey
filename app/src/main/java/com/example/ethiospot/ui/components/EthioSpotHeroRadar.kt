package com.example.ethiospot.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.BrandGold
import com.example.ethiospot.ui.theme.BrandGreen
import com.example.ethiospot.ui.theme.BrandGreenContainer
import com.example.ethiospot.ui.theme.BrandGreenLight

/**
 * Interactive Radar Map Hero Illustration matching the exact design:
 * - Concentric radar circles and grid lines
 * - Orbiting green category pin markers (Food, Shopping, Services, Health)
 * - Large centerpiece EthioSpot Location Pin with storefront & Ethiopian flag arc
 */
@Composable
fun EthioSpotHeroRadar(
    modifier: Modifier = Modifier,
    onPinClick: (String) -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val radarRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_sweep"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 280.dp, max = 380.dp)
            .clip(RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        // 1. Concentric Circles & Grid Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = size.minDimension * 0.46f

            // Background subtle grid lines
            val gridColor = Color(0xFFE2E8F0).copy(alpha = 0.5f)
            val stroke1 = Stroke(width = 1.2f)

            // Isometric / Perspective radial circles
            val rings = 4
            for (i in 1..rings) {
                val r = maxR * (i / rings.toFloat())
                drawCircle(
                    color = if (i == rings) BrandGreenLight.copy(alpha = 0.25f) else gridColor,
                    radius = r,
                    center = Offset(cx, cy),
                    style = stroke1
                )
            }

            // Crosshair guidelines
            drawLine(
                color = gridColor,
                start = Offset(cx - maxR, cy),
                end = Offset(cx + maxR, cy),
                strokeWidth = 1f
            )
            drawLine(
                color = gridColor,
                start = Offset(cx, cy - maxR),
                end = Offset(cx, cy + maxR),
                strokeWidth = 1f
            )

            // Diagonal perspective grid lines
            val d = maxR * 0.707f
            drawLine(
                color = gridColor.copy(alpha = 0.35f),
                start = Offset(cx - d, cy - d),
                end = Offset(cx + d, cy + d),
                strokeWidth = 1f
            )
            drawLine(
                color = gridColor.copy(alpha = 0.35f),
                start = Offset(cx - d, cy + d),
                end = Offset(cx + d, cy - d),
                strokeWidth = 1f
            )

            // Center pulsed green radar wave
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BrandGreenLight.copy(alpha = 0.25f),
                        BrandGreenLight.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = maxR * 0.55f * pulseScale
                ),
                radius = maxR * 0.55f * pulseScale,
                center = Offset(cx, cy)
            )

            // Center ground beacon oval
            drawOval(
                color = BrandGreen.copy(alpha = 0.35f),
                topLeft = Offset(cx - (maxR * 0.16f), cy + (maxR * 0.28f)),
                size = androidx.compose.ui.geometry.Size(maxR * 0.32f, maxR * 0.10f)
            )
        }

        // 2. Floating Orbiting Category Pin Markers (Surrounding the central pin)
        // Top Left: Food & Dining (Fork & Knife)
        FloatingCategoryPin(
            icon = Icons.Filled.Restaurant,
            label = "Food",
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = (-110).dp, y = (-50).dp)
                .clickable { onPinClick("restaurants") }
        )

        // Top Right: Shopping (Shopping Bag)
        FloatingCategoryPin(
            icon = Icons.Filled.ShoppingBag,
            label = "Shops",
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = 115.dp, y = (-65).dp)
                .clickable { onPinClick("shopping") }
        )

        // Bottom Left: Retail / Boutique
        FloatingCategoryPin(
            icon = Icons.Filled.ShoppingBag,
            label = "Boutique",
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = (-85).dp, y = 60.dp)
                .clickable { onPinClick("shopping") }
        )

        // Middle Right: Services / Tools (Wrench / Build)
        FloatingCategoryPin(
            icon = Icons.Filled.Build,
            label = "Services",
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = 100.dp, y = 20.dp)
                .clickable { onPinClick("services") }
        )

        // Bottom Right: Health & Medical (Local Hospital Cross)
        FloatingCategoryPin(
            icon = Icons.Filled.LocalHospital,
            label = "Health",
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = 90.dp, y = 95.dp)
                .clickable { onPinClick("health") }
        )

        // Top Center-Left: Secondary Small Marker
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = (-45).dp, y = (-105).dp)
        ) {
            MiniDotPin()
        }

        // 3. Centerpiece: Prominent Official EthioSpot Map Pin with Storefront & Drop Shadow
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-14).dp)
        ) {
            EthioSpotPinLogo(size = 110.dp)
        }
    }
}

/**
 * Green outlined / filled floating pin marker matching the UI design mockup
 */
@Composable
private fun FloatingCategoryPin(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            shadowElevation = 4.dp,
            border = androidx.compose.foundation.BorderStroke(1.5.dp, BrandGreenLight)
        ) {
            Box(
                modifier = Modifier.padding(7.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = BrandGreen,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        // Small pin point dot
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(BrandGreen)
        )
    }
}

@Composable
private fun MiniDotPin() {
    Surface(
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, BrandGreenLight)
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .padding(4.dp)
                .clip(CircleShape)
                .background(BrandGreen)
        )
    }
}
