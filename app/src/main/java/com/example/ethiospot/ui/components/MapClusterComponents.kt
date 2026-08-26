package com.example.ethiospot.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.ui.theme.BrandGold
import com.example.ethiospot.ui.theme.BrandGreen
import com.example.ethiospot.ui.theme.BrandGreenContainer
import com.example.ethiospot.ui.theme.OnBrandGreenContainer
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterItem
import kotlin.math.hypot

/**
 * Cluster item representing a single EthioSpot business on Google Maps.
 */
data class BusinessClusterItem(
    val business: Business,
    val isSelected: Boolean = false
) : ClusterItem {
    override fun getPosition(): LatLng = LatLng(business.lat, business.lng)
    override fun getTitle(): String = business.name
    override fun getSnippet(): String = "${business.category} • ★ %.1f (${business.reviews})".format(business.rating)
    override fun getZIndex(): Float = if (isSelected) 3.0f else 1.0f
}

/**
 * Custom cluster badge rendered on Google Maps clustering for dense clusters.
 */
@Composable
fun MapClusterBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    val sizeDp = when {
        count >= 50 -> 46.dp
        count >= 10 -> 40.dp
        else -> 36.dp
    }
    
    val badgeColor = when {
        count >= 50 -> Color(0xFF1B5E20) // Deep Emerald
        count >= 20 -> BrandGreen
        else -> Color(0xFF2E7D32)
    }

    Box(
        modifier = modifier
            .size(sizeDp)
            .shadow(8.dp, CircleShape, spotColor = Color(0xFF1B5E20).copy(alpha = 0.5f))
            .clip(CircleShape)
            .background(badgeColor)
            .border(2.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (count > 99) "99+" else count.toString(),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (count > 99) 11.sp else 13.sp,
                lineHeight = 14.sp
            )
            Text(
                text = "SPOTS",
                color = Color.White.copy(alpha = 0.85f),
                fontWeight = FontWeight.Bold,
                fontSize = 7.5.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}

/**
 * Custom single spot pin rendered on Google Maps clustering when individual spot is visible.
 */
@Composable
fun MapCustomMarkerPin(
    business: Business,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val categoryColor = getCategoryColorForPin(business.categorySlug)
    val pinSize = if (isSelected) 42.dp else 32.dp

    Box(
        modifier = modifier
            .size(pinSize)
            .shadow(if (isSelected) 10.dp else 5.dp, CircleShape)
            .clip(CircleShape)
            .background(if (isSelected) BrandGold else categoryColor)
            .border(if (isSelected) 2.5.dp else 1.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = when (business.categorySlug) {
                "cafes" -> Icons.Filled.Coffee
                "restaurants" -> Icons.Filled.Restaurant
                "hotels" -> Icons.Filled.Hotel
                "nightlife" -> Icons.Filled.Nightlife
                "attractions" -> Icons.Filled.Attractions
                "shopping" -> Icons.Filled.ShoppingBag
                else -> Icons.Filled.Place
            },
            contentDescription = business.name,
            tint = if (isSelected) Color(0xFF1B1C1D) else Color.White,
            modifier = Modifier.size(if (isSelected) 22.dp else 17.dp)
        )
    }
}

/**
 * Vector map cluster item representing one or more businesses grouped by proximity.
 */
data class VectorSpotCluster(
    val centerLat: Double,
    val centerLng: Double,
    val businesses: List<Business>
) {
    val isCluster: Boolean get() = businesses.size > 1
    val singleBusiness: Business? get() = if (businesses.size == 1) businesses.first() else null
}

/**
 * Proximity clustering algorithm for vector canvas radar map.
 */
fun clusterBusinessesForVector(
    businesses: List<Business>,
    scale: Float
): List<VectorSpotCluster> {
    if (scale >= 1.5f || businesses.isEmpty()) {
        return businesses.map { biz ->
            VectorSpotCluster(biz.lat, biz.lng, listOf(biz))
        }
    }

    val threshold = if (scale < 1.0f) 0.028 else 0.016
    val groups = mutableListOf<MutableList<Business>>()

    for (biz in businesses) {
        var added = false
        for (group in groups) {
            val avgLat = group.map { it.lat }.average()
            val avgLng = group.map { it.lng }.average()
            if (hypot(biz.lat - avgLat, biz.lng - avgLng) < threshold) {
                group.add(biz)
                added = true
                break
            }
        }
        if (!added) {
            groups.add(mutableListOf(biz))
        }
    }

    return groups.map { group ->
        VectorSpotCluster(
            centerLat = group.map { it.lat }.average(),
            centerLng = group.map { it.lng }.average(),
            businesses = group
        )
    }
}

fun getCategoryColorForPin(slug: String): Color {
    return when (slug) {
        "cafes" -> Color(0xFF8D6E63)        // Warm Coffee Mocha
        "restaurants" -> Color(0xFF2E7D32)  // Lush Emerald Green
        "hotels" -> Color(0xFF0288D1)       // Azure Blue
        "nightlife" -> Color(0xFF7B1FA2)    // Vibrant Purple
        "attractions" -> Color(0xFFF57C00)  // Golden Sunset Amber
        "shopping" -> Color(0xFFC2185B)     // Rose Pink
        else -> Color(0xFF455A64)           // Slate Grey
    }
}
