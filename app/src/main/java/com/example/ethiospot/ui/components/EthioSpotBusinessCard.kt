package com.example.ethiospot.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.R
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.ui.theme.*

/**
 * 3. Reusable EthioSpot BusinessCard
 * Supports:
 * - Card Style (Featured / Grid Discovery view)
 * - Compact Horizontal Style (Directory List view)
 * With verified badges, price indicators, distance, and responsive sizing.
 */
@Composable
fun EthioSpotBusinessCard(
    business: Business,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = true,
    distanceKm: Double? = null
) {
    val borderColor = if (isDark) Color(0x408CE4A8) else BorderLight
    val containerBg = if (isDark) Color(0x99183327) else Color.White

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 0.dp else 2.dp,
                shape = EthioSpotShapes.large,
                spotColor = BrandGreenLight.copy(alpha = 0.10f)
            )
            .clip(EthioSpotShapes.large)
            .border(1.dp, borderColor, EthioSpotShapes.large)
            .clickable { onClick() }
            .testTag("business_card_${business.id}"),
        color = containerBg
    ) {
        Column {
            // Image Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                val fallbackDrawable = when {
                    business.imageRes != 0 -> business.imageRes
                    business.categorySlug.contains("cafe") || business.categorySlug.contains("coffee") -> R.drawable.biz_coffee
                    business.categorySlug.contains("restaurant") || business.categorySlug.contains("food") -> R.drawable.biz_restaurant
                    business.categorySlug.contains("shopping") || business.categorySlug.contains("boutique") -> R.drawable.biz_boutique
                    business.categorySlug.contains("health") || business.categorySlug.contains("spa") -> R.drawable.biz_spa
                    else -> R.drawable.biz_restaurant
                }

                Image(
                    painter = painterResource(id = fallbackDrawable),
                    contentDescription = business.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Dark gradient scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(EthioSpotGradients.ImageDarkOverlay)
                )

                // Top Floating Badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(EthioSpotSpacing.sm),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Category Chip
                        Surface(
                            shape = EthioSpotShapes.pill,
                            color = Color.Black.copy(alpha = 0.65f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = business.category,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        // Open / Closed Status Badge
                        Surface(
                            shape = EthioSpotShapes.pill,
                            color = if (business.isOpenNow) Color(0xDD0D3820) else Color(0xDD4A1515),
                            border = BorderStroke(0.8.dp, if (business.isOpenNow) BrandGreenLight.copy(alpha = 0.6f) else Color(0xFFFF8A80))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (business.isOpenNow) BrandGreenLight else Color(0xFFFF5252))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (business.isOpenNow) "Open now" else "Closed",
                                    color = if (business.isOpenNow) BrandGreenLight else Color(0xFFFFCDD2),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Save / Bookmark Icon Button
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            .testTag("save_business_btn_${business.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove from saved" else "Save spot",
                            tint = if (isSaved) BrandGold else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Bottom floating rating on image
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(EthioSpotSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EthioSpotRatingDisplay(
                        rating = business.rating,
                        reviewsCount = business.reviews,
                        isDark = true
                    )

                    if (business.verified) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = EthioSpotShapes.pill,
                            color = Color(0xCC1A4533),
                            border = BorderStroke(1.dp, BrandGreenLight.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = BrandGreenLight,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Verified",
                                    color = BrandGreenLight,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Card Body Info
            Column(modifier = Modifier.padding(EthioSpotSpacing.md)) {
                Text(
                    text = business.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextPrimaryDark else TextPrimaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                // Location / City / Neighborhood
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (isDark) BrandGreenLight else BrandGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = buildString {
                            append(business.city)
                            if (!business.subCity.isNullOrBlank()) append(" • ${business.subCity}")
                            if (!business.neighborhood.isNullOrBlank()) append(" • ${business.neighborhood}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    val effDistance = distanceKm ?: business.distanceKm
                    if (effDistance != null) {
                        Surface(
                            shape = EthioSpotShapes.pill,
                            color = if (isDark) Color(0x338CE4A8) else Color(0xFFE8F5E9)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = if (isDark) BrandGreenLight else BrandGreen,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${String.format("%.1f", effDistance)} km",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) BrandGreenLight else BrandGreen
                                )
                            }
                        }
                    }
                }

                // Price and Tags
                if (business.tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(EthioSpotSpacing.sm))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        business.tags.take(3).forEach { tag ->
                            Surface(
                                shape = EthioSpotShapes.small,
                                color = if (isDark) Color(0x66224434) else Color(0xFFF1F5F3),
                                border = if (isDark) BorderStroke(0.8.dp, Color(0x338CE4A8)) else null
                            ) {
                                Text(
                                    text = tag,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modern Compact Frosted Glass Discovery Card (matches "Best Sellers" cards in mockup)
 */
@Composable
fun EthioSpotGlassProductCard(
    business: Business,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = true,
    width: Dp = 120.dp
) {
    Surface(
        modifier = modifier
            .width(width)
            .clip(EthioSpotShapes.large)
            .border(1.dp, Color(0x408CE4A8), EthioSpotShapes.large)
            .clickable { onClick() }
            .testTag("glass_product_card_${business.id}"),
        color = Color(0x80183327),
        shape = EthioSpotShapes.large
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            // Image in rounded container with soft background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp)
                    .clip(EthioSpotShapes.medium)
                    .background(Color(0x400D2218))
            ) {
                val fallbackDrawable = when {
                    business.imageRes != 0 -> business.imageRes
                    business.categorySlug.contains("cafe") || business.categorySlug.contains("coffee") -> R.drawable.biz_coffee
                    business.categorySlug.contains("restaurant") || business.categorySlug.contains("food") -> R.drawable.biz_restaurant
                    business.categorySlug.contains("shopping") || business.categorySlug.contains("boutique") -> R.drawable.biz_boutique
                    business.categorySlug.contains("health") || business.categorySlug.contains("spa") -> R.drawable.biz_spa
                    else -> R.drawable.biz_restaurant
                }

                Image(
                    painter = painterResource(id = fallbackDrawable),
                    contentDescription = business.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = business.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = TextPrimaryDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$".repeat(business.priceLevel.coerceIn(1, 4)),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandGreenLight
                )

                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (isSaved) BrandGold else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
