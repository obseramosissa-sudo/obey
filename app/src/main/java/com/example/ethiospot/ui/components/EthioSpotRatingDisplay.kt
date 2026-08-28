package com.example.ethiospot.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.*

/**
 * 4. Reusable EthioSpot RatingDisplay Component
 * Available in:
 * - Compact Pill (Ideal for cards & list items)
 * - Detailed Star Bar (Ideal for Business Detail pages)
 */
@Composable
fun EthioSpotRatingDisplay(
    rating: Double,
    modifier: Modifier = Modifier,
    reviewsCount: Int? = null,
    showCountText: Boolean = true,
    starSize: Dp = 14.dp,
    isDark: Boolean = false
) {
    Surface(
        modifier = modifier.testTag("rating_display_${String.format("%.1f", rating)}"),
        shape = EthioSpotShapes.pill,
        color = if (isDark) BrandGoldContainerDark else BrandGoldContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Rating $rating stars",
                tint = BrandGoldDark,
                modifier = Modifier.size(starSize)
            )
            Spacer(modifier = Modifier.width(3.5.dp))
            Text(
                text = String.format("%.1f", rating),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (isDark) OnBrandGoldContainerDark else OnBrandGoldContainer
            )
            if (reviewsCount != null && showCountText) {
                Text(
                    text = " ($reviewsCount)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = (if (isDark) OnBrandGoldContainerDark else OnBrandGoldContainer).copy(alpha = 0.8f)
                )
            }
        }
    }
}

/**
 * Interactive / Detailed 5-Star Indicator for Reviews
 */
@Composable
fun EthioSpotStarRatingBar(
    rating: Double,
    modifier: Modifier = Modifier,
    maxStars: Int = 5,
    starSize: Dp = 18.dp,
    tint: Color = BrandGoldDark
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val starIcon = when {
                rating >= i -> Icons.Filled.Star
                rating >= i - 0.5 -> Icons.Filled.StarHalf
                else -> Icons.Outlined.StarBorder
            }
            Icon(
                imageVector = starIcon,
                contentDescription = null,
                tint = if (rating >= i - 0.5) tint else Color.Gray.copy(alpha = 0.4f),
                modifier = Modifier.size(starSize)
            )
            if (i < maxStars) {
                Spacer(modifier = Modifier.width(2.dp))
            }
        }
    }
}
