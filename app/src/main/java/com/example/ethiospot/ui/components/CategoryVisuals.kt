package com.example.ethiospot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.BrandGreen

data class CategoryVisualInfo(
    val icon: ImageVector,
    val color: Color,
    val containerColor: Color,
    val emoji: String
)

/**
 * Returns distinct Material icon, theme color, container background tint, and emoji for any Ethiopian business category or subcategory.
 */
fun getCategoryVisuals(
    category: String,
    subcategory: String? = null,
    categorySlug: String? = null
): CategoryVisualInfo {
    val key = "${category.lowercase()} ${subcategory?.lowercase().orEmpty()} ${categorySlug?.lowercase().orEmpty()}"

    return when {
        // Café & Coffee Roastery
        key.contains("cafe") || key.contains("café") || key.contains("coffee") || key.contains("buna") || key.contains("roaster") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.LocalCafe,
                color = Color(0xFF8D4925), // Warm Coffee Roastery Amber
                containerColor = Color(0xFFFBF1EB),
                emoji = "☕"
            )
        }
        // Traditional Ethiopian Food & Dining
        key.contains("traditional") || key.contains("injera") || key.contains("tibes") || key.contains("kitfo") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.DinnerDining,
                color = Color(0xFFC04A12),
                containerColor = Color(0xFFFDEEE6),
                emoji = "🍲"
            )
        }
        // Bakery & Pastries
        key.contains("bakery") || key.contains("pastry") || key.contains("cake") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.BakeryDining,
                color = Color(0xFFB06B17),
                containerColor = Color(0xFFFDF5E6),
                emoji = "🥐"
            )
        }
        // Fast Food / Burgers / Pizza
        key.contains("fast-food") || key.contains("fast food") || key.contains("burger") || key.contains("pizza") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.Fastfood,
                color = Color(0xFFD32F2F),
                containerColor = Color(0xFFFFEBEE),
                emoji = "🍔"
            )
        }
        // Restaurant / Food & Dining
        key.contains("restaurant") || key.contains("food") || key.contains("dining") || key.contains("bistro") || key.contains("kitchen") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.Restaurant,
                color = Color(0xFFD85A23), // Vibrant Culinary Orange
                containerColor = Color(0xFFFFF0E8),
                emoji = "🍽️"
            )
        }
        // Hotel / Resort / Lodge / Accommodation
        key.contains("hotel") || key.contains("resort") || key.contains("lodge") || key.contains("accommodation") || key.contains("guest") || key.contains("stay") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.Hotel,
                color = Color(0xFF1E5BB8), // Regal Hospitality Blue
                containerColor = Color(0xFFEDF4FF),
                emoji = "🏨"
            )
        }
        // Spa, Beauty, Salon & Wellness
        key.contains("spa") || key.contains("wellness") || key.contains("beauty") || key.contains("salon") || key.contains("massage") || key.contains("barber") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.Spa,
                color = Color(0xFFAD1457), // Rose / Wellness Magenta
                containerColor = Color(0xFFFCE4EC),
                emoji = "💆"
            )
        }
        // Shopping, Retail, Boutiques & Fashion
        key.contains("boutique") || key.contains("fashion") || key.contains("clothing") || key.contains("shopping") || key.contains("shop") || key.contains("store") || key.contains("market") || key.contains("retail") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.ShoppingBag,
                color = Color(0xFF6A1B9A), // Royal Retail Purple
                containerColor = Color(0xFFF3E5F5),
                emoji = "🛍️"
            )
        }
        // Professional Services / Legal / Architecture / Accounting / Office
        key.contains("legal") || key.contains("lawyer") || key.contains("advocate") || key.contains("court") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.Gavel,
                color = Color(0xFF37474F),
                containerColor = Color(0xFFECEFF1),
                emoji = "⚖️"
            )
        }
        key.contains("service") || key.contains("consultant") || key.contains("professional") || key.contains("accounting") || key.contains("engineer") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.BusinessCenter,
                color = Color(0xFF00695C), // Professional Teal
                containerColor = Color(0xFFE0F2F1),
                emoji = "💼"
            )
        }
        // Automotive / Auto Repair / Car Wash / Garage
        key.contains("auto") || key.contains("car") || key.contains("vehicle") || key.contains("garage") || key.contains("mechanic") || key.contains("wash") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.DirectionsCar,
                color = Color(0xFFE65100), // Automotive Amber-Orange
                containerColor = Color(0xFFFFF3E0),
                emoji = "🚗"
            )
        }
        // Healthcare / Hospital / Clinic / Pharmacy
        key.contains("health") || key.contains("hospital") || key.contains("clinic") || key.contains("medical") || key.contains("doctor") || key.contains("dental") || key.contains("diagnostic") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.LocalHospital,
                color = Color(0xFFC2185B), // Medical Ruby
                containerColor = Color(0xFFFCE4EC),
                emoji = "🩺"
            )
        }
        key.contains("pharmacy") || key.contains("drug") || key.contains("med") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.LocalPharmacy,
                color = Color(0xFF00897B),
                containerColor = Color(0xFFE0F2F1),
                emoji = "💊"
            )
        }
        // Education / School / University / Academy
        key.contains("education") || key.contains("school") || key.contains("college") || key.contains("university") || key.contains("academy") || key.contains("training") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.School,
                color = Color(0xFF0277BD), // Academy Cyan-Blue
                containerColor = Color(0xFFE1F5FE),
                emoji = "🎓"
            )
        }
        // Technology / Software / Electronics
        key.contains("tech") || key.contains("software") || key.contains("computer") || key.contains("it") || key.contains("digital") || key.contains("phone") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.Computer,
                color = Color(0xFF00838F), // Tech Cyan
                containerColor = Color(0xFFE0F7FA),
                emoji = "💻"
            )
        }
        // Art, Culture, Entertainment & Nightlife
        key.contains("art") || key.contains("gallery") || key.contains("museum") || key.contains("culture") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.Palette,
                color = Color(0xFF8E24AA),
                containerColor = Color(0xFFF3E5F5),
                emoji = "🎨"
            )
        }
        key.contains("nightlife") || key.contains("club") || key.contains("bar") || key.contains("lounge") || key.contains("entertainment") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.Nightlife,
                color = Color(0xFF9C27B0),
                containerColor = Color(0xFFF3E5F5),
                emoji = "🍸"
            )
        }
        // Sports, Gym & Fitness
        key.contains("gym") || key.contains("fitness") || key.contains("sport") || key.contains("stadium") || key.contains("workout") -> {
            CategoryVisualInfo(
                icon = Icons.Filled.FitnessCenter,
                color = Color(0xFF2E7D32), // Athletic Forest Green
                containerColor = Color(0xFFE8F5E9),
                emoji = "🏋️"
            )
        }
        // Default Local Business
        else -> {
            CategoryVisualInfo(
                icon = Icons.Filled.Storefront,
                color = BrandGreen,
                containerColor = Color(0xFFE8F5E9),
                emoji = "📍"
            )
        }
    }
}

/**
 * Reusable Category Badge with distinct icon and styled pill background.
 */
@Composable
fun CategoryBadge(
    category: String,
    subcategory: String? = null,
    categorySlug: String? = null,
    modifier: Modifier = Modifier,
    showIcon: Boolean = true,
    isCompact: Boolean = false
) {
    val visuals = getCategoryVisuals(category, subcategory, categorySlug)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = visuals.containerColor
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                horizontal = if (isCompact) 6.dp else 9.dp,
                vertical = if (isCompact) 2.5.dp else 4.dp
            )
        ) {
            if (showIcon) {
                Icon(
                    imageVector = visuals.icon,
                    contentDescription = null,
                    tint = visuals.color,
                    modifier = Modifier.size(if (isCompact) 12.dp else 14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = category,
                color = visuals.color,
                fontWeight = FontWeight.Bold,
                fontSize = if (isCompact) 10.5.sp else 12.sp,
                letterSpacing = 0.2.sp
            )
        }
    }
}

/**
 * Circular Icon Avatar for Category item rows and search cards.
 */
@Composable
fun CategoryIconBadge(
    category: String,
    subcategory: String? = null,
    categorySlug: String? = null,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    iconSize: Dp = 18.dp
) {
    val visuals = getCategoryVisuals(category, subcategory, categorySlug)

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = visuals.containerColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = visuals.icon,
                contentDescription = category,
                tint = visuals.color,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
