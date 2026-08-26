package com.example.ethiospot.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.R
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.data.supabase.SupabaseClient
import com.example.ethiospot.ui.theme.BrandGold
import com.example.ethiospot.ui.theme.BrandGreen
import com.example.ethiospot.ui.theme.BrandGreenContainer
import com.example.ethiospot.ui.theme.OnBrandGreenContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A SearchBar UI component that queries the Supabase 'businesses' table based on user input,
 * filtering by name or category, and displays the results in a LazyColumn below.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessSearchBar(
    modifier: Modifier = Modifier,
    initialQuery: String = "",
    placeholderText: String = "Search businesses by name or category...",
    savedBusinessIds: Set<String> = emptySet(),
    onToggleSave: ((String) -> Unit)? = null,
    onBusinessClick: (Business) -> Unit
) {
    var searchQuery by remember { mutableStateOf(initialQuery) }
    var selectedCategorySlug by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<Business>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }

    val categories = remember { EthioSpotRepository.categories }
    val isSupabaseConfigured = remember { SupabaseClient.isConfigured }

    // Live search debouncing & Supabase query execution
    LaunchedEffect(searchQuery, selectedCategorySlug) {
        val q = searchQuery.trim()
        val cat = selectedCategorySlug

        if (q.isEmpty() && cat == null) {
            isLoading = false
            searchResults = EthioSpotRepository.businesses.value
            hasSearched = false
            return@LaunchedEffect
        }

        isLoading = true
        hasSearched = true
        // Debounce typing to avoid excessive network requests
        if (q.isNotEmpty()) {
            delay(300)
        }

        val results = EthioSpotRepository.searchBusinessesInSupabase(
            query = q,
            categorySlug = cat
        )
        searchResults = results
        isLoading = false
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("supabase_business_search_component")
    ) {
        // Search Input Header Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            tonalElevation = 1.dp
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Outlined Search Input Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_bar_input"),
                    placeholder = {
                        Text(
                            text = placeholderText,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search icon",
                            tint = BrandGreen
                        )
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .padding(2.dp),
                                    strokeWidth = 2.dp,
                                    color = BrandGreen
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandGreen,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategorySlug == null,
                            onClick = { selectedCategorySlug = null },
                            label = { Text("All Categories", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandGreen,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategorySlug == cat.slug,
                            onClick = {
                                selectedCategorySlug = if (selectedCategorySlug == cat.slug) null else cat.slug
                            },
                            label = { Text("${cat.icon} ${cat.name}", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandGreen,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Status & Results Count Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (hasSearched) "${searchResults.size} businesses found" else "All Listings (${searchResults.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Supabase backend status pill
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isSupabaseConfigured) BrandGreenContainer else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(if (isSupabaseConfigured) BrandGreen else BrandGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSupabaseConfigured) "Supabase Live" else "Local Directory",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = if (isSupabaseConfigured) OnBrandGreenContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Results in LazyColumn
        if (searchResults.isEmpty() && !isLoading) {
            // Empty State
            EmptyStateView(
                icon = Icons.Filled.SearchOff,
                title = "No businesses match your search",
                message = "Try searching by name or category, or reset your filters to see more listings.",
                onAction = if (searchQuery.isNotEmpty() || selectedCategorySlug != null) {
                    {
                        searchQuery = ""
                        selectedCategorySlug = null
                    }
                } else null,
                actionLabel = "Reset Search & Filters"
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_results_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(
                    items = searchResults,
                    key = { it.id }
                ) { business ->
                    SearchResultBusinessItem(
                        business = business,
                        isSaved = savedBusinessIds.contains(business.id),
                        onToggleSave = { onToggleSave?.invoke(business.id) },
                        onClick = { onBusinessClick(business) }
                    )
                }
            }
        }
    }
}

/**
 * Individual business search result card item with rich Ethiopian metadata.
 */
@Composable
fun SearchResultBusinessItem(
    business: Business,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("search_result_item_${business.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail Image
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Image(
                    painter = painterResource(id = business.imageRes),
                    contentDescription = business.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (business.verified) {
                    Surface(
                        shape = CircleShape,
                        color = BrandGreen,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(18.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Verified",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Information Column
            Column(modifier = Modifier.weight(1f)) {
                // Category Pill with distinct icon & Open/Closed badge
                val catVisuals = getCategoryVisuals(business.category, business.subcategory, business.categorySlug)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = catVisuals.icon,
                            contentDescription = null,
                            tint = catVisuals.color,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = business.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = catVisuals.color,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        )
                    }

                    OpenClosedBadge(business = business, isCompact = true)
                }

                // Business Name
                Text(
                    text = business.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Subcity & City Location
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${business.subCity ?: "Bole"}, ${business.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Rating, Price & Live Hours
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = BrandGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format("%.1f", business.rating),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (business.reviews > 0) {
                            Text(
                                text = " (${business.reviews})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "•",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )

                    val status = getBusinessOperatingStatus(business)
                    Text(
                        text = status.scheduleSubtitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            // Save / Bookmark Icon Button
            IconButton(
                onClick = onToggleSave,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("bookmark_button_${business.id}")
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isSaved) "Remove from saved" else "Save business",
                    tint = if (isSaved) BrandGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
