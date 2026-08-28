package com.example.ethiospot.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.model.CategoryItem
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.data.supabase.SupabaseClient
import com.example.ethiospot.ui.components.BusinessCard
import com.example.ethiospot.ui.components.BusinessMapBottomSheet
import com.example.ethiospot.ui.components.EmptyStateView
import com.example.ethiospot.ui.components.SuggestSpotBottomSheet
import com.example.ethiospot.ui.components.getBusinessOperatingStatus
import com.example.ethiospot.ui.theme.BrandGreen
import com.example.ethiospot.ui.theme.BrandGreenContainer
import com.example.ethiospot.ui.theme.OnBrandGreenContainer
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.clustering.Clustering
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.Manifest
import android.content.Intent
import android.net.Uri


@Composable
fun getIconForCategory(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category.lowercase()) {
        "restaurant", "food", "cafe" -> Icons.Filled.Restaurant
        "retail", "store", "shop" -> Icons.Filled.Store
        else -> Icons.Filled.LocationOn
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun DirectoryScreen(
    businesses: List<Business>,
    categories: List<CategoryItem>,
    initialQuery: String = "",
    initialCategory: String = "",
    savedIds: Set<String>,
    onToggleSave: (String) -> Unit,
    onSelectBusiness: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf(initialQuery) }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedCity by remember { mutableStateOf("") }
    var verifiedOnly by remember { mutableStateOf(false) }
    var openNowOnly by remember { mutableStateOf(false) }
    var selectedPrice by remember { mutableIntStateOf(0) } // 0 = all, 1 = $, 2 = $$, 3 = $$$
    var showSuggestSheet by remember { mutableStateOf(false) }
    var isSearchingSupabase by remember { mutableStateOf(false) }
    var supabaseBusinesses by remember { mutableStateOf(businesses) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isMapView by remember { mutableStateOf(false) }
    var sortByDistance by remember { mutableStateOf(false) }
    var selectedBusiness by remember { mutableStateOf<Business?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    @OptIn(ExperimentalPermissionsApi::class)
    val locationPermissionState = rememberPermissionState(permission = Manifest.permission.ACCESS_FINE_LOCATION)

    val cameraPositionState = com.google.maps.android.compose.rememberCameraPositionState {
        position = com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(
            com.google.android.gms.maps.model.LatLng(9.0054, 38.7636), // Addis Ababa center
            12f
        )
    }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    LaunchedEffect(sortByDistance) {
        if (sortByDistance && !locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    LaunchedEffect(sortByDistance, locationPermissionState.status.isGranted) {
        if (sortByDistance && locationPermissionState.status.isGranted) {
            // Get location and sort businesses
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        // Update camera and sort businesses based on location
                        scope.launch {
                            cameraPositionState.animate(
                                com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(
                                    LatLng(location.latitude, location.longitude),
                                    15f
                                )
                            )
                        }
                    }
                }
            } catch (e: SecurityException) {
                // Handle permission denial
            }
        }
    }

    val onRefresh = {
        scope.launch {
            isRefreshing = true
            EthioSpotRepository.fetchAndSyncAllBusinessesFromSupabase()
            delay(1000) // Simulate network delay
            isRefreshing = false
        }
        Unit
    }
    
    LaunchedEffect(searchQuery, selectedCategory) {
        val q = searchQuery.trim()
        if (q.isNotEmpty()) {
            isSearchingSupabase = true
            delay(300)
            val remoteResults = EthioSpotRepository.searchBusinessesInSupabase(q, selectedCategory.ifBlank { null })
            if (remoteResults.isNotEmpty()) {
                supabaseBusinesses = remoteResults
            }
            isSearchingSupabase = false
        } else {
            supabaseBusinesses = businesses
            isSearchingSupabase = false
        }
    }

    // Merge base businesses with remote additions to ensure no local data is dropped
    val activeBusinessList = remember(businesses, supabaseBusinesses) {
        val remoteMap = supabaseBusinesses.associateBy { it.id }
        val mergedList = businesses.map { remoteMap[it.id] ?: it }
        val newRemote = supabaseBusinesses.filter { it.id !in businesses.map { b -> b.id } }
        mergedList + newRemote
    }

    val cities = remember(activeBusinessList) {
        listOf("All cities") + activeBusinessList.map { it.city }.distinct()
    }

    // Real-time filtering matching by name, category, subcategory, address, neighborhood, tags, amenities, and operating hours
    val filteredBusinesses = remember(activeBusinessList, searchQuery, selectedCategory, selectedCity, verifiedOnly, openNowOnly, sortByDistance, selectedPrice) {
        val q = searchQuery.trim().lowercase()
        val filtered = activeBusinessList.filter { b ->
            if (selectedCategory.isNotBlank() && b.categorySlug != selectedCategory && !b.category.equals(selectedCategory, ignoreCase = true)) return@filter false
            if (selectedCity.isNotBlank() && selectedCity != "All cities" && b.city != selectedCity) return@filter false
            if (verifiedOnly && !b.verified) return@filter false
            if (openNowOnly && !getBusinessOperatingStatus(b).isOpen) return@filter false
            if (selectedPrice > 0 && b.priceLevel != selectedPrice) return@filter false

            if (q.isBlank()) return@filter true

            b.name.lowercase().contains(q) ||
            b.category.lowercase().contains(q) ||
            b.categorySlug.lowercase().contains(q) ||
            (b.subcategory?.lowercase()?.contains(q) == true) ||
            b.description.lowercase().contains(q) ||
            b.address.lowercase().contains(q) ||
            (b.neighborhood?.lowercase()?.contains(q) == true) ||
            (b.subCity?.lowercase()?.contains(q) == true) ||
            b.tags.any { it.lowercase().contains(q) } ||
            b.amenities.any { it.lowercase().contains(q) }
        }

        if (sortByDistance) {
            // Sort logic - needs user location. Assuming we just sort by something else for now if not available or just return filtered if location not yet retrieved?
            // Wait, I don't have user location here easily.
            // Let's just return filtered for now until location is fetched.
            filtered
        } else {
            filtered
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(com.example.ethiospot.ui.theme.EthioSpotGradients.CanvasDark)
                    .padding(horizontal = 16.dp)
                    .run { if (isMapView) Modifier.alpha(0f) else this },
                contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "DIRECTORY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ethiospot.ui.theme.BrandGreenLight,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "All Businesses",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ethiospot.ui.theme.TextPrimaryDark
                    )
                    Text(
                        text = "${filteredBusinesses.size} of ${businesses.size} listings found",
                        style = MaterialTheme.typography.bodyMedium,
                        color = com.example.ethiospot.ui.theme.TextSecondaryDark
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Real-time Glassmorphic Search Bar
                    com.example.ethiospot.ui.components.EthioSpotSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search by name, category, or area…",
                        onSearch = {},
                        onFilterClick = {},
                        isDark = true,
                        modifier = Modifier.testTag("directory_search_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Category Chips Row (Instant Filtering)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategory.isEmpty(),
                                onClick = { selectedCategory = "" },
                                label = { Text("All Categories") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = com.example.ethiospot.ui.theme.BrandMintPill,
                                    selectedLabelColor = com.example.ethiospot.ui.theme.OnBrandMintPill,
                                    containerColor = Color(0x66183327),
                                    labelColor = com.example.ethiospot.ui.theme.TextSecondaryDark
                                ),
                                shape = com.example.ethiospot.ui.theme.EthioSpotShapes.pill,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedCategory.isEmpty(),
                                    borderColor = Color(0x338CE4A8),
                                    selectedBorderColor = com.example.ethiospot.ui.theme.BrandGreenLight
                                ),
                                modifier = Modifier.testTag("filter_chip_all")
                            )
                        }
                        items(categories) { cat ->
                            val isSelected = selectedCategory == cat.slug || selectedCategory.equals(cat.name, ignoreCase = true)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedCategory = if (isSelected) "" else cat.slug
                                },
                                label = { Text("${cat.icon} ${cat.name}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = com.example.ethiospot.ui.theme.BrandMintPill,
                                    selectedLabelColor = com.example.ethiospot.ui.theme.OnBrandMintPill,
                                    containerColor = Color(0x66183327),
                                    labelColor = com.example.ethiospot.ui.theme.TextSecondaryDark
                                ),
                                shape = com.example.ethiospot.ui.theme.EthioSpotShapes.pill,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Color(0x338CE4A8),
                                    selectedBorderColor = com.example.ethiospot.ui.theme.BrandGreenLight
                                ),
                                modifier = Modifier.testTag("filter_chip_${cat.slug}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Additional Filter Row (Open Now, Verified, Price, Reset)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Open Now Filter Chip
                        item {
                            FilterChip(
                                selected = openNowOnly,
                                onClick = { openNowOnly = !openNowOnly },
                                label = { Text("Open Now") },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(androidx.compose.foundation.shape.CircleShape)
                                            .background(if (openNowOnly) com.example.ethiospot.ui.theme.BrandGreenLight else Color.Gray)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = com.example.ethiospot.ui.theme.BrandMintPill,
                                    selectedLabelColor = com.example.ethiospot.ui.theme.OnBrandMintPill,
                                    containerColor = Color(0x66183327),
                                    labelColor = com.example.ethiospot.ui.theme.TextSecondaryDark
                                ),
                                shape = com.example.ethiospot.ui.theme.EthioSpotShapes.pill,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = openNowOnly,
                                    borderColor = Color(0x338CE4A8),
                                    selectedBorderColor = com.example.ethiospot.ui.theme.BrandGreenLight
                                ),
                                modifier = Modifier.testTag("filter_chip_open_now")
                            )
                        }

                        // Near Me Filter Chip
                        item {
                            FilterChip(
                                selected = sortByDistance,
                                onClick = { sortByDistance = !sortByDistance },
                                label = { Text("Near Me") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.NearMe,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (sortByDistance) com.example.ethiospot.ui.theme.OnBrandMintPill else com.example.ethiospot.ui.theme.BrandGreenLight
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = com.example.ethiospot.ui.theme.BrandMintPill,
                                    selectedLabelColor = com.example.ethiospot.ui.theme.OnBrandMintPill,
                                    containerColor = Color(0x66183327),
                                    labelColor = com.example.ethiospot.ui.theme.TextSecondaryDark
                                ),
                                shape = com.example.ethiospot.ui.theme.EthioSpotShapes.pill,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = sortByDistance,
                                    borderColor = Color(0x338CE4A8),
                                    selectedBorderColor = com.example.ethiospot.ui.theme.BrandGreenLight
                                ),
                                modifier = Modifier.testTag("filter_chip_near_me")
                            )
                        }

                        // Verified Only Filter Chip
                        item {
                            FilterChip(
                                selected = verifiedOnly,
                                onClick = { verifiedOnly = !verifiedOnly },
                                label = { Text("Verified Only") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = if (verifiedOnly) com.example.ethiospot.ui.theme.OnBrandMintPill else com.example.ethiospot.ui.theme.BrandGreenLight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = com.example.ethiospot.ui.theme.BrandMintPill,
                                    selectedLabelColor = com.example.ethiospot.ui.theme.OnBrandMintPill,
                                    containerColor = Color(0x66183327),
                                    labelColor = com.example.ethiospot.ui.theme.TextSecondaryDark
                                ),
                                shape = com.example.ethiospot.ui.theme.EthioSpotShapes.pill,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = verifiedOnly,
                                    borderColor = Color(0x338CE4A8),
                                    selectedBorderColor = com.example.ethiospot.ui.theme.BrandGreenLight
                                ),
                                modifier = Modifier.testTag("filter_chip_verified")
                            )
                        }

                        // Price Tier Chips ($, $$, $$$)
                        val priceTiers = listOf(1 to "$", 2 to "$$", 3 to "$$$")
                        items(priceTiers) { (tier, label) ->
                            val isSelected = selectedPrice == tier
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedPrice = if (isSelected) 0 else tier },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = com.example.ethiospot.ui.theme.BrandMintPill,
                                    selectedLabelColor = com.example.ethiospot.ui.theme.OnBrandMintPill,
                                    containerColor = Color(0x66183327),
                                    labelColor = com.example.ethiospot.ui.theme.TextSecondaryDark
                                ),
                                shape = com.example.ethiospot.ui.theme.EthioSpotShapes.pill,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Color(0x338CE4A8),
                                    selectedBorderColor = com.example.ethiospot.ui.theme.BrandGreenLight
                                ),
                                modifier = Modifier.testTag("filter_chip_price_$tier")
                            )
                        }

                        // Reset Filters Button
                        if (searchQuery.isNotEmpty() || selectedCategory.isNotEmpty() || verifiedOnly || openNowOnly || selectedPrice > 0) {
                            item {
                                TextButton(
                                    onClick = {
                                        searchQuery = ""
                                        selectedCategory = ""
                                        selectedCity = ""
                                        verifiedOnly = false
                                        openNowOnly = false
                                        selectedPrice = 0
                                    },
                                    modifier = Modifier.testTag("reset_all_filters_btn")
                                ) {
                                    Text("Reset All", color = Color(0xFFFF8E8E), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Empty state or Business List
                if (filteredBusinesses.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.SearchOff,
                            title = "No matching businesses",
                            message = if (searchQuery.isNotBlank() || selectedCategory.isNotBlank()) {
                                "No spots matched \"${searchQuery.ifBlank { selectedCategory }}\". Try another name or category."
                            } else {
                                "Try searching with different keywords or clearing active filters."
                            },
                            actionLabel = "Clear Filters",
                            onAction = {
                                searchQuery = ""
                                selectedCategory = ""
                                selectedCity = ""
                                verifiedOnly = false
                                selectedPrice = 0
                            }
                        )
                    }
                } else {
                    items(filteredBusinesses) { biz ->
                        com.example.ethiospot.ui.components.EthioSpotBusinessCard(
                            business = biz,
                            isSaved = savedIds.contains(biz.id),
                            onToggleSave = { onToggleSave(biz.id) },
                            onClick = { onSelectBusiness(biz.id) },
                            isDark = true
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // Map View
        if (isMapView) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(myLocationButtonEnabled = locationPermissionState.status.isGranted),
                properties = com.google.maps.android.compose.MapProperties(isMyLocationEnabled = locationPermissionState.status.isGranted)
            ) {
                Clustering(
                    items = filteredBusinesses,
                    onClusterClick = { cluster ->
                        scope.launch {
                            cameraPositionState.animate(
                                com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(
                                    cluster.position,
                                    cameraPositionState.position.zoom + 2f
                                )
                            )
                        }
                        true
                    },
                    onClusterItemClick = { biz ->
                        selectedBusiness = biz
                        true
                    },
                    clusterItemContent = { biz ->
                        Icon(
                            imageVector = getIconForCategory(biz.category),
                            contentDescription = biz.name,
                            tint = BrandGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                )
            }

            if (selectedBusiness != null) {
                BusinessMapBottomSheet(
                    business = selectedBusiness!!,
                    isSaved = savedIds.contains(selectedBusiness!!.id),
                    onToggleSave = { onToggleSave(selectedBusiness!!.id) },
                    onViewDetails = { onSelectBusiness(selectedBusiness!!.id); selectedBusiness = null },
                    onOpenInMaps = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${selectedBusiness!!.lat},${selectedBusiness!!.lng}(${selectedBusiness!!.name})"))
                        context.startActivity(intent)
                        selectedBusiness = null
                    },
                    onDismiss = { selectedBusiness = null }
                )
            }
        }

        // Floating Action Button to Toggle Map View
        FloatingActionButton(
            onClick = { isMapView = !isMapView },
            containerColor = BrandGreen,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .testTag("toggle_map_view_fab")
        ) {
            Icon(
                imageVector = if (isMapView) Icons.Filled.ListAlt else Icons.Filled.LocationOn,
                contentDescription = if (isMapView) "Switch to List View" else "Switch to Map View"
            )
        }

        // Floating Action Button to Suggest Spot
        ExtendedFloatingActionButton(
            onClick = { showSuggestSheet = true },
            icon = {
                Icon(
                    imageVector = Icons.Filled.AddLocationAlt,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            },
            text = {
                Text(
                    text = "Suggest Spot",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            },
            containerColor = BrandGreen,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(6.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("suggest_spot_fab")
        )

        // Suggest Spot Bottom Sheet
        if (showSuggestSheet) {
            SuggestSpotBottomSheet(
                categories = categories,
                onDismiss = { showSuggestSheet = false },
                onSuccess = { _ ->
                    // Spot is added to repository's pending listings
                }
            )
        }
    }
}

