package com.example.ethiospot.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.*

/**
 * 7. Reusable EthioSpot FilterChip
 * Clean modern pill chip for category, pricing, city, and status filtering.
 */
@Composable
fun EthioSpotFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    badgeCount: Int? = null,
    isDark: Boolean = false,
    testTag: String = "filter_chip_${label.lowercase().replace(' ', '_')}"
) {
    val containerColor = if (selected) {
        if (isDark) BrandGreenLight else BrandGreen
    } else {
        if (isDark) CardDarkElevated else Color.White
    }

    val contentColor = if (selected) {
        if (isDark) Color(0xFF021B0A) else Color.White
    } else {
        if (isDark) TextPrimaryDark else TextPrimaryLight
    }

    val border = if (selected) null else EthioSpotBorders.subtle(isDark)

    Surface(
        modifier = modifier
            .height(EthioSpotTouchTargets.chipHeight)
            .clip(EthioSpotShapes.pill)
            .clickable { onClick() }
            .testTag(testTag),
        shape = EthioSpotShapes.pill,
        color = containerColor,
        border = border,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isDark) BrandGreenLight else BrandGreen,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.5.sp,
                color = contentColor
            )

            if (badgeCount != null && badgeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = CircleShape,
                    color = if (selected) Color.White.copy(alpha = 0.25f) else (if (isDark) BrandGreenContainerDark else BrandGreenContainer)
                ) {
                    Text(
                        text = "$badgeCount",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) contentColor else (if (isDark) OnBrandGreenContainerDark else OnBrandGreenContainer),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}
