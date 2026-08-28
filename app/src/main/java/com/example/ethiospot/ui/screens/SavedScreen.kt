package com.example.ethiospot.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.ui.components.EthioSpotPrimaryButton
import com.example.ethiospot.ui.theme.*

/**
 * SavedScreen - Matching Screen 4 ("Cart / Saved" screen) of the glassmorphic mockup:
 * - Top Header: Back navigation, title "Saved Spots", count badge
 * - List of frosted glass cards with spot photo, title, category, rating, remove button
 * - Summary Breakdown Card (Total bookmarked spots, verified count, top rating)
 * - Mint Pill Action Button ("Explore More Spots")
 */
@Composable
fun SavedScreen(
    businesses: List<Business>,
    savedIds: Set<String>,
    onToggleSave: (String) -> Unit,
    onSelectBusiness: (String) -> Unit,
    onExplore: () -> Unit
) {
    val savedBusinesses = remember(businesses, savedIds) {
        businesses.filter { savedIds.contains(it.id) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EthioSpotGradients.CanvasDark)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0x33183327),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x408CE4A8)),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { onExplore() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = TextPrimaryDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Saved Spots",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                            Text(
                                text = "${savedBusinesses.size} places in your collection",
                                fontSize = 12.sp,
                                color = TextSecondaryDark
                            )
                        }
                    }

                    // Count Badge
                    Surface(
                        shape = EthioSpotShapes.pill,
                        color = Color(0x408CE4A8),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x668CE4A8))
                    ) {
                        Text(
                            text = "${savedBusinesses.size} items",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandGreenLight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (savedBusinesses.isEmpty()) {
                item {
                    Surface(
                        shape = EthioSpotShapes.large,
                        color = Color(0x66183327),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x338CE4A8)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x338CE4A8)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BookmarkBorder,
                                    contentDescription = null,
                                    tint = BrandGreenLight,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Your Collection is Empty",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Bookmark your favorite Ethiopian cafes, restaurants, and lounges to access them quickly anytime.",
                                fontSize = 13.sp,
                                color = TextSecondaryDark,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            EthioSpotPrimaryButton(
                                text = "Explore Ethiopia's Best",
                                onClick = onExplore,
                                testTag = "saved_empty_explore_btn"
                            )
                        }
                    }
                }
            } else {
                // Saved Items List (Mockup style cards with small photo & delete action)
                items(savedBusinesses) { biz ->
                    Surface(
                        shape = EthioSpotShapes.large,
                        color = Color(0x80183829),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x408CE4A8)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(EthioSpotShapes.large)
                            .clickable { onSelectBusiness(biz.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Thumbnail
                            Image(
                                painter = painterResource(id = biz.imageRes),
                                contentDescription = biz.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(EthioSpotShapes.medium)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            // Details
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = biz.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "${biz.category} • ${biz.subCity ?: biz.city}",
                                    fontSize = 12.sp,
                                    color = TextSecondaryDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = BrandGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "%.1f".format(biz.rating),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimaryDark
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "$".repeat(biz.priceLevel.coerceIn(1, 4)),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BrandGreenLight
                                    )
                                }
                            }

                            // Remove Button (Trash Icon)
                            IconButton(
                                onClick = { onToggleSave(biz.id) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x33FF6B6B))
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove",
                                    tint = Color(0xFFFF8E8E),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Summary Breakdown Card
                item {
                    Surface(
                        shape = EthioSpotShapes.large,
                        color = Color(0x66183327),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x408CE4A8)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Collection Summary",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Saved Spots", fontSize = 12.5.sp, color = TextSecondaryDark)
                                Text("${savedBusinesses.size}", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Verified Local Listings", fontSize = 12.5.sp, color = TextSecondaryDark)
                                Text("${savedBusinesses.count { !it.isUnclaimed }}", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = BrandGreenLight)
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            EthioSpotPrimaryButton(
                                text = "Discover More Spots",
                                onClick = onExplore,
                                testTag = "saved_discover_more_btn"
                            )
                        }
                    }
                }
            }
        }
    }
}
