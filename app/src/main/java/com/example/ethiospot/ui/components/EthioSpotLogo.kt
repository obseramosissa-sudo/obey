package com.example.ethiospot.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.R
import com.example.ethiospot.ui.theme.*

/**
 * Ethio Spot official logo mark:
 * Location pin with green gradient body, Ethiopian flag top-right rainbow arc (Gold & Red),
 * white central badge with striped storefront shop and subtle cast shadow underneath.
 */
@Composable
fun EthioSpotPinLogo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // 0. Soft drop shadow under the pin tip
            val shadowWidth = w * 0.44f
            val shadowHeight = h * 0.08f
            drawOval(
                color = Color(0x33000000),
                topLeft = Offset((w - shadowWidth) / 2f, h * 0.90f),
                size = Size(shadowWidth, shadowHeight)
            )

            // 1. Draw Main Location Pin Body
            val cx = w / 2f
            val headRadius = w * 0.38f
            val cy = headRadius + (h * 0.06f)
            val tipY = h * 0.90f

            val pinPath = Path().apply {
                moveTo(cx, tipY)
                cubicTo(
                    cx - (headRadius * 0.72f), h * 0.62f,
                    cx - headRadius, cy + (headRadius * 0.42f),
                    cx - headRadius, cy
                )
                arcTo(
                    rect = Rect(
                        cx - headRadius,
                        cy - headRadius,
                        cx + headRadius,
                        cy + headRadius
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                cubicTo(
                    cx + headRadius, cy + (headRadius * 0.42f),
                    cx + (headRadius * 0.72f), h * 0.62f,
                    cx, tipY
                )
                close()
            }

            // Green Gradient for the Base Pin Body
            val greenBrush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF2E7D32),
                    Color(0xFF1B5E20),
                    Color(0xFF0F5A28)
                ),
                start = Offset(0f, 0f),
                end = Offset(w * 0.5f, h)
            )
            drawPath(path = pinPath, brush = greenBrush, style = Fill)

            // Top-right Ethiopian Flag Colored Accent Arc (Golden Yellow & Warm Red)
            // Golden Yellow Arc Segment
            val yellowArcPath = Path().apply {
                arcTo(
                    rect = Rect(cx - headRadius, cy - headRadius, cx + headRadius, cy + headRadius),
                    startAngleDegrees = 280f,
                    sweepAngleDegrees = 65f,
                    forceMoveTo = true
                )
            }
            drawPath(
                path = yellowArcPath,
                color = Color(0xFFFFA000),
                style = Stroke(width = headRadius * 0.52f)
            )

            // Red Arc Accent Segment
            val redArcPath = Path().apply {
                arcTo(
                    rect = Rect(cx - headRadius, cy - headRadius, cx + headRadius, cy + headRadius),
                    startAngleDegrees = 345f,
                    sweepAngleDegrees = 30f,
                    forceMoveTo = true
                )
            }
            drawPath(
                path = redArcPath,
                color = Color(0xFFE53935),
                style = Stroke(width = headRadius * 0.52f)
            )

            // 2. Crisp White Inner Circular Badge
            val badgeRadius = w * 0.22f
            drawCircle(
                color = Color.White,
                radius = badgeRadius,
                center = Offset(cx, cy)
            )

            // 3. Storefront Awning (Yellow/Gold & Amber Scalloped Roof)
            val shopTop = cy - (badgeRadius * 0.62f)
            val shopWidth = badgeRadius * 1.30f
            val shopLeft = cx - (shopWidth / 2f)
            val awningHeight = badgeRadius * 0.38f

            val stripes = 5
            val stripeWidth = shopWidth / stripes.toFloat()
            for (i in 0 until stripes) {
                val stripeColor = if (i % 2 == 0) Color(0xFFF59E0B) else Color(0xFFFCD34D)
                drawRoundRect(
                    color = stripeColor,
                    topLeft = Offset(shopLeft + (i * stripeWidth), shopTop),
                    size = Size(stripeWidth, awningHeight),
                    cornerRadius = CornerRadius(1f, 1f)
                )
                // Scalloped bottom edge
                drawCircle(
                    color = stripeColor,
                    radius = stripeWidth / 2f,
                    center = Offset(shopLeft + (i * stripeWidth) + (stripeWidth / 2f), shopTop + awningHeight)
                )
            }

            // 4. Storefront Building Body (Dark Slate / Navy Frame)
            val bodyTop = shopTop + awningHeight + 1.2f
            val bodyHeight = badgeRadius * 0.62f
            drawRoundRect(
                color = Color(0xFF1E293B),
                topLeft = Offset(shopLeft + (stripeWidth * 0.12f), bodyTop),
                size = Size(shopWidth * 0.90f, bodyHeight),
                cornerRadius = CornerRadius(1.5f, 1.5f)
            )

            // 5. Store Door and Mint Green Window
            val doorWidth = shopWidth * 0.24f
            val doorHeight = bodyHeight * 0.60f
            val doorLeft = shopLeft + (stripeWidth * 0.40f)
            val doorTop = bodyTop + bodyHeight - doorHeight

            drawRoundRect(
                color = Color(0xFF4ADE80),
                topLeft = Offset(doorLeft, doorTop),
                size = Size(doorWidth, doorHeight),
                cornerRadius = CornerRadius(1f, 1f)
            )

            val windowWidth = shopWidth * 0.36f
            val windowHeight = bodyHeight * 0.50f
            val windowLeft = shopLeft + (stripeWidth * 2.1f)
            val windowTop = bodyTop + (bodyHeight * 0.18f)

            drawRoundRect(
                color = Color(0xFF86EFAC),
                topLeft = Offset(windowLeft, windowTop),
                size = Size(windowWidth, windowHeight),
                cornerRadius = CornerRadius(1f, 1f)
            )
        }
    }
}

/**
 * Direct High-Resolution Logo Image Asset
 */
@Composable
fun EthioSpotLogoImage(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ethiospot_logo),
        contentDescription = "EthioSpot Logo",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.22f))
    )
}

/**
 * Full Ethio Spot Brand Header Logo with Wordmark & optional Tagline:
 * "Ethio Spot" + "FIND. CONNECT. GROW."
 */
@Composable
fun EthioSpotBrandLogo(
    modifier: Modifier = Modifier,
    isDark: Boolean = false,
    showTagline: Boolean = true,
    pinSize: Dp = 38.dp,
    titleFontSize: androidx.compose.ui.unit.TextUnit = 22.sp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        EthioSpotPinLogo(size = pinSize)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Ethio",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Black,
                    color = if (isDark) Color.White else TextPrimaryLight,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Spot",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Black,
                    color = BrandGreenLight,
                    letterSpacing = (-0.5).sp
                )
            }
            if (showTagline) {
                Text(
                    text = "FIND. CONNECT. GROW.",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White.copy(alpha = 0.7f) else TextSecondaryLight,
                    letterSpacing = 1.6.sp
                )
            }
        }
    }
}

/**
 * App Icon Card Preview (matching the exact squircle App Icon container from brand guide)
 */
@Composable
fun EthioSpotAppIconCard(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp
) {
    Surface(
        shape = RoundedCornerShape(size * 0.24f),
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            EthioSpotLogoImage(size = size)
        }
    }
}

