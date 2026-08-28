package com.example.ethiospot.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.model.CategoryItem
import com.example.ethiospot.data.model.CollectionItem
import com.example.ethiospot.ui.components.*
import com.example.ethiospot.ui.theme.*

/**
 * HomeScreen - "What businesses can I find near me?"
 *
 * Organized strictly into:
 * 1. Location ("Near you" + Location selector + GPS ready indicator)
 * 2. Search (Prominent search bar: "Search businesses, services, or places")
 * 3. Categories (11 business categories: Restaurants, Cafes, Hotels, Shopping, Health, Beauty, Electronics, Services, Entertainment, Education, Automotive)
 * 4. Nearby Businesses (Realistic demo Ethiopian businesses with image, name, category, rating, reviews, distance, location, open/closed status)
 * 5. Popular Businesses (Top rated Ethiopian spots)
 */
@Composable
fun HomeScreen(
    businesses: List<Business>,
    categories: List<CategoryItem>,
    collections: List<CollectionItem>,
    savedIds: Set<String>,
    onToggleSave: (String) -> Unit,
    onSelectBusiness: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectCollection: (String) -> Unit,
    onNavigateDirectory: (query: String) -> Unit,
    onNavigateAddListing: () -> Unit,
    onNavigateAdmin: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedLocation by remember { mutableStateOf("Addis Ababa") }
    var selectedCategorySlug by remember { mutableStateOf("all") }
    var isSimulatedGpsActive by remember { mutableStateOf(true) }

    // 11 Specific business categories requested + "All" quick filter
    val categoryItems = remember {
        listOf(
            CategoryIconItem("all", "All", Icons.Filled.Explore),
            CategoryIconItem("restaurants", "Restaurants", Icons.Filled.Restaurant),
            CategoryIconItem("cafes", "Cafes", Icons.Filled.LocalCafe),
            CategoryIconItem("hotels", "Hotels", Icons.Filled.Hotel),
            CategoryIconItem("shopping", "Shopping", Icons.Filled.ShoppingBag),
            CategoryIconItem("health", "Health", Icons.Filled.LocalHospital),
            CategoryIconItem("beauty", "Beauty", Icons.Filled.Spa),
            CategoryIconItem("electronics", "Electronics", Icons.Filled.Devices),
            CategoryIconItem("services", "Services", Icons.Filled.Handyman),
            CategoryIconItem("entertainment", "Entertainment", Icons.Filled.Attractions),
            CategoryIconItem("education", "Education", Icons.Filled.School),
            CategoryIconItem("automotive", "Automotive", Icons.Filled.DirectionsCar)
        )
    }

    // Proximity-sorted businesses (Nearby)
    val nearbyBusinesses = remember(businesses, selectedCategorySlug) {
        val list = if (selectedCategorySlug == "all") businesses
        else businesses.filter { it.categorySlug.contains(selectedCategorySlug, ignoreCase = true) }
        list.sortedBy { it.distanceKm ?: 999.0 }
    }

    // Popular businesses (Highest rating / review volume)
    val popularBusinesses = remember(businesses) {
        businesses.sortedByDescending { it.rating * 1000 + it.reviews }.take(6)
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
            contentPadding = PaddingValues(top = 10.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ==========================================
            // 1. LOCATION SECTION ("Near you")
            // ==========================================
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(EthioSpotShapes.large)
                        .border(1.dp, Color(0x338CE4A8), EthioSpotShapes.large)
                        .testTag("home_location_section"),
                    shape = EthioSpotShapes.large,
                    color = Color(0x66163828)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // "Near you" Label with live GPS pulse
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(BrandGreenLight)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "NEAR YOU",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = BrandGreenLight
                                )
                            }

                            // GPS Auto-Detection Readiness Pill
                            Surface(
                                shape = EthioSpotShapes.pill,
                                color = Color(0x338CE4A8),
                                border = BorderStroke(0.8.dp, Color(0x558CE4A8)),
                                modifier = Modifier
                                    .clip(EthioSpotShapes.pill)
                                    .clickable { isSimulatedGpsActive = !isSimulatedGpsActive }
                                    .testTag("gps_status_indicator")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MyLocation,
                                        contentDescription = "GPS Status",
                                        tint = if (isSimulatedGpsActive) BrandGreenLight else BrandGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isSimulatedGpsActive) "GPS Ready" else "Manual Pin",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSimulatedGpsActive) BrandGreenLight else BrandGold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Interactive Location Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            EthioSpotLocationSelector(
                                selectedCity = selectedLocation,
                                onCitySelected = { selectedLocation = it.ifBlank { "Addis Ababa" } },
                                isDark = true,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "Sample Location",
                                fontSize = 11.sp,
                                color = TextSecondaryDark
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 2. PROMINENT SEARCH BAR
            // ==========================================
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    EthioSpotSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search businesses, services, or places",
                        onSearch = { onNavigateDirectory(searchQuery) },
                        onFilterClick = { onNavigateDirectory(searchQuery) },
                        isDark = true,
                        modifier = Modifier.testTag("home_prominent_search_bar")
                    )
                }
            }

            // ==========================================
            // 3. CATEGORIES SECTION (11 categories)
            // ==========================================
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    EthioSpotSectionHeader(
                        title = "Categories",
                        subtitle = "Explore local Ethiopian services & spots",
                        actionLabel = "View All",
                        onActionClick = { onNavigateDirectory("") },
                        isDark = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(categoryItems) { item ->
                            val isSelected = selectedCategorySlug == item.slug
                            EthioSpotCategoryCard(
                                title = item.title,
                                icon = item.icon,
                                isSelected = isSelected,
                                isDark = true,
                                cardWidth = 78.dp,
                                onClick = {
                                    selectedCategorySlug = item.slug
                                    if (item.slug != "all") {
                                        onSelectCategory(item.slug)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 4. NEARBY BUSINESSES SECTION
            // ==========================================
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Nearby Businesses",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                            Text(
                                text = "Sorted by closest distance in $selectedLocation",
                                fontSize = 12.sp,
                                color = TextSecondaryDark
                            )
                        }

                        Surface(
                            shape = EthioSpotShapes.pill,
                            color = Color(0x338CE4A8),
                            border = BorderStroke(0.8.dp, Color(0x448CE4A8))
                        ) {
                            Text(
                                text = "Demo Data",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandGreenLight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Render Nearby Businesses cards
            items(nearbyBusinesses.take(5)) { biz ->
                EthioSpotBusinessCard(
                    business = biz,
                    isSaved = savedIds.contains(biz.id),
                    onToggleSave = { onToggleSave(biz.id) },
                    onClick = { onSelectBusiness(biz.id) },
                    isDark = true,
                    distanceKm = biz.distanceKm ?: 0.8
                )
            }

            // ==========================================
            // 5. POPULAR BUSINESSES SECTION
            // ==========================================
            item {
                EthioSpotSectionHeader(
                    title = "Popular Businesses",
                    subtitle = "Highest rated & most recommended spots",
                    actionLabel = "See All",
                    onActionClick = { onNavigateDirectory("") },
                    isDark = true
                )
            }

            items(popularBusinesses) { biz ->
                EthioSpotBusinessCard(
                    business = biz,
                    isSaved = savedIds.contains(biz.id),
                    onToggleSave = { onToggleSave(biz.id) },
                    onClick = { onSelectBusiness(biz.id) },
                    isDark = true,
                    distanceKm = biz.distanceKm
                )
            }

            // ==========================================
            // 6. BUSINESS OWNER CALLOUT
            // ==========================================
            item {
                Surface(
                    shape = EthioSpotShapes.large,
                    color = Color(0x4D1A402D),
                    border = BorderStroke(1.dp, Color(0x408CE4A8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Own a Business in Ethiopia?",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Join over 1,200+ verified Ethiopian businesses and reach customers searching near them.",
                            fontSize = 12.sp,
                            color = TextSecondaryDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        EthioSpotPrimaryButton(
                            text = "List Your Spot for Free",
                            onClick = onNavigateAddListing,
                            testTag = "home_cta_list_business"
                        )
                    }
                }
            }
        }
    }
}

private data class CategoryIconItem(
    val slug: String,
    val title: String,
    val icon: ImageVector
)
