package com.example.ethiospot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.*

/**
 * 2. Reusable CategoryCard & CategoryPill Component
 * Available in:
 * - Vertical Card (Ideal for home exploration grids)
 * - Compact Pill (Ideal for horizontal scrolling category strips)
 */
@Composable
fun EthioSpotCategoryCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
    isSelected: Boolean = false,
    iconTint: Color = BrandGreenLight,
    iconBackground: Color = BrandGreenContainer,
    isDark: Boolean = true,
    cardWidth: Dp = 76.dp
) {
    val containerBg = if (isSelected) {
        if (isDark) Color(0x668CE4A8) else BrandGreenContainer
    } else {
        if (isDark) Color(0x66183327) else Color.White
    }

    val border = if (isSelected) {
        EthioSpotBorders.glowing(isDark)
    } else {
        EthioSpotBorders.subtle(isDark)
    }

    Column(
        modifier = modifier
            .width(cardWidth)
            .clickable { onClick() }
            .testTag("category_card_${title.lowercase().replace(' ', '_')}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Frosted Square Card with rounded corners (like mockup category cards)
        Surface(
            modifier = Modifier
                .size(62.dp)
                .clip(EthioSpotShapes.medium)
                .border(border.width, border.brush, EthioSpotShapes.medium),
            shape = EthioSpotShapes.medium,
            color = containerBg
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "$title icon",
                    tint = if (isSelected) (if (isDark) Color(0xFF0C2419) else BrandGreen) else (if (isDark) BrandGreenLight else BrandGreen),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.5.sp,
            color = if (isSelected) {
                if (isDark) BrandGreenLight else BrandGreen
            } else {
                if (isDark) TextSecondaryDark else TextSecondaryLight
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Compact Pill Category for Quick Filter Strips
 */
@Composable
fun EthioSpotCategoryPill(
    title: String,
    icon: ImageVector?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = false
) {
    Surface(
        modifier = modifier
            .height(EthioSpotTouchTargets.chipHeight)
            .clip(EthioSpotShapes.pill)
            .clickable { onClick() }
            .testTag("category_pill_${title.lowercase().replace(' ', '_')}"),
        shape = EthioSpotShapes.pill,
        color = if (isSelected) {
            if (isDark) BrandGreenLight else BrandGreen
        } else {
            if (isDark) CardDark else Color.White
        },
        border = if (isSelected) null else EthioSpotBorders.subtle(isDark),
        shadowElevation = if (isSelected) 3.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else (if (isDark) BrandGreenLight else BrandGreen),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else (if (isDark) TextPrimaryDark else TextPrimaryLight)
            )
        }
    }
}
