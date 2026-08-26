package com.example.ethiospot.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.R
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.model.CategoryItem
import com.example.ethiospot.data.model.CollectionItem
import com.example.ethiospot.ui.components.BusinessCard
import com.example.ethiospot.ui.components.EthioSpotBrandLogo
import com.example.ethiospot.ui.components.EthioSpotHeroRadar
import com.example.ethiospot.ui.components.EthioSpotPinLogo
import com.example.ethiospot.ui.theme.*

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
    var selectedNavTab by remember { mutableStateOf("Home") }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showCategoriesModal by remember { mutableStateOf(false) }

    val featuredBusinesses = remember(businesses) { businesses.filter { it.featured } }

    val popularCategoryCards = listOf(
        PopularCategory("restaurants", "Restaurants", Icons.Filled.Restaurant, "128+"),
        PopularCategory("hotels", "Hotels", Icons.Filled.Hotel, "41+"),
        PopularCategory("shopping", "Shops", Icons.Filled.ShoppingBag, "74+"),
        PopularCategory("services", "Services", Icons.Filled.Build, "63+"),
        PopularCategory("health", "Health", Icons.Filled.LocalHospital, "38+"),
        PopularCategory("all", "More", Icons.Filled.MoreHoriz, "All")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TOP NAVIGATION HEADER (Matching the Web / App Navigation Bar in Design Mockup)
        item {
            Surface(
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Brand Logo
                        EthioSpotBrandLogo(
                            isDark = false,
                            showTagline = false,
                            pinSize = 34.dp,
                            titleFontSize = 20.sp,
                            modifier = Modifier.clickable { selectedNavTab = "Home" }
                        )

                        // Persistent Search Bar
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .width(200.dp)
                                .height(40.dp)
                        ) {
                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        "Search...",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = "Search",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { onNavigateDirectory(searchQuery) }),
                                modifier = Modifier
                                    .fillMaxWidth()
                            )
                        }

                        // Top Nav Links (Scrollable or Row for responsive layout)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            val navTabs = listOf("Home", "Explore", "Categories", "For Business", "About")
                            navTabs.forEach { tab ->
                                val isSelected = selectedNavTab == tab
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clickable {
                                            selectedNavTab = tab
                                            when (tab) {
                                                "Explore" -> onNavigateDirectory("")
                                                "Categories" -> showCategoriesModal = true
                                                "For Business" -> onNavigateAddListing()
                                                "About" -> showAboutDialog = true
                                                "Home" -> {}
                                            }
                                        }
                                        .padding(vertical = 4.dp, horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = tab,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) BrandGreen else TextSecondaryLight
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    // Active green underline
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .width(18.dp)
                                                .height(2.dp)
                                                .clip(RoundedCornerShape(1.dp))
                                                .background(BrandGreen)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                }
                            }
                        }

                        // "List Your Business" Green Pill Button
                        Button(
                            onClick = onNavigateAddListing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("nav_list_business_btn")
                        ) {
                            Text(
                                text = "List Your Business",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // HERO SECTION (Find Local Businesses. Support Local. Grow Together.)
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFF8FAF8),
                                Color(0xFFF1F7F2),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                val isWide = maxWidth > 720.dp

                if (isWide) {
                    // Side-by-Side 2-Column Responsive Layout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(28.dp)
                    ) {
                        // Left Column: Headline, Search, Categories
                        Column(modifier = Modifier.weight(1.1f)) {
                            HeroContentBlock(
                                searchQuery = searchQuery,
                                onSearchQueryChange = { searchQuery = it },
                                onSearch = { onNavigateDirectory(searchQuery) },
                                onNearMe = { onNavigateDirectory("") },
                                popularCategoryCards = popularCategoryCards,
                                onSelectCategory = {
                                    if (it == "all") showCategoriesModal = true
                                    else onSelectCategory(it)
                                }
                            )
                        }

                        // Right Column: Interactive Radar Hero Graphic
                        Box(
                            modifier = Modifier.weight(0.9f),
                            contentAlignment = Alignment.Center
                        ) {
                            EthioSpotHeroRadar(
                                modifier = Modifier.fillMaxWidth(),
                                onPinClick = { onSelectCategory(it) }
                            )
                        }
                    }
                } else {
                    // Mobile Vertical Stacked Layout
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HeroContentBlock(
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            onSearch = { onNavigateDirectory(searchQuery) },
                            onNearMe = { onNavigateDirectory("") },
                            popularCategoryCards = popularCategoryCards,
                            onSelectCategory = {
                                if (it == "all") showCategoriesModal = true
                                else onSelectCategory(it)
                            }
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Interactive Hero Radar Graphic
                        EthioSpotHeroRadar(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(270.dp),
                            onPinClick = { onSelectCategory(it) }
                        )
                    }
                }
            }
        }

        // BRAND WORKFLOW BANNER (FIND • FILTER • CONNECT • GROW)
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF072F18)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    EthioSpotBrandLogo(
                        isDark = true,
                        showTagline = true,
                        pinSize = 34.dp,
                        titleFontSize = 19.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val workflowSteps = listOf(
                        WorkflowStep("FIND BUSINESSES", "Nearby and beyond", Icons.Filled.Storefront),
                        WorkflowStep("FILTER & DISCOVER", "By category & rating", Icons.Filled.Tune),
                        WorkflowStep("CONNECT & ENGAGE", "Direct phone & map directions", Icons.Filled.Forum),
                        WorkflowStep("SUPPORT & GROW", "Empowering local businesses", Icons.Filled.TrendingUp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        workflowSteps.forEach { step ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .border(1.dp, BrandGold.copy(alpha = 0.5f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = step.icon,
                                        contentDescription = step.title,
                                        tint = BrandGold,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = step.title,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 11.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = step.subtitle,
                                    fontSize = 7.5.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 9.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // FEATURED VERIFIED BUSINESSES THIS WEEK
        item {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "HANDPICKED SPOTS",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandGreen,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Featured This Week",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryLight
                        )
                    }
                    TextButton(onClick = { onNavigateDirectory("") }) {
                        Text("View all", color = BrandGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = BrandGreen)
                    }
                }
            }
        }

        items(featuredBusinesses) { biz ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                BusinessCard(
                    business = biz,
                    isSaved = savedIds.contains(biz.id),
                    onToggleSave = { onToggleSave(biz.id) },
                    onClick = { onSelectBusiness(biz.id) }
                )
            }
        }

        // CURATED GUIDES & COLLECTIONS
        item {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) {
                Text(
                    text = "CURATED GUIDES",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandGreen,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Featured Collections",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryLight
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(collections) { col ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .width(240.dp)
                                .clickable { onSelectCollection(col.slug) },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = col.coverRes),
                                        contentDescription = col.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                                )
                                            )
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .align(Alignment.BottomStart),
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Black.copy(alpha = 0.70f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = BrandGold, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${col.businessIds.size} places", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = col.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = col.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondaryLight,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // VALUE PROPOSITION FOOTER
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0D1B2A),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "WHY ETHIO SPOT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandGold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The Trusted Ethiopian Directory",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val valueProps = listOf(
                        ValueProp("Locate", "Find businesses near you", Icons.Filled.MyLocation),
                        ValueProp("Discover", "Explore by category, location & rating", Icons.Filled.Search),
                        ValueProp("Connect", "Call, message or get directions", Icons.Filled.PhoneInTalk),
                        ValueProp("Trust", "Verified listings & real reviews", Icons.Filled.Verified),
                        ValueProp("Grow", "More visibility for local businesses", Icons.Filled.AutoGraph)
                    )

                    valueProps.forEach { prop ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(BrandGreen.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = prop.icon,
                                    contentDescription = prop.title,
                                    tint = BrandGreenLight,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = prop.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = prop.desc,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // FOR BUSINESS OWNERS CALL-TO-ACTION
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandGreenDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "FOR OWNERS",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Put your business on the map.",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Free listing, verified badge, customer analytics, and direct inquiries.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onNavigateAddListing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandGold,
                                contentColor = TextPrimaryLight
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("List Your Business", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onNavigateAdmin,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Admin Hub")
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // ABOUT DIALOG
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EthioSpotPinLogo(size = 28.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("About Ethio Spot", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Ethio Spot is Ethiopia's premier local business discovery and verified directory platform. Our mission is to connect consumers with authentic, high-quality Ethiopian businesses while helping local operators thrive and grow.",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = TextSecondaryLight
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "• 100% Ethical Data Governance\n• Verified Business Badges\n• Real Community Reviews\n• Multi-language Support",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = TextPrimaryLight,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = BrandGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // CATEGORIES MODAL
    if (showCategoriesModal) {
        AlertDialog(
            onDismissRequest = { showCategoriesModal = false },
            title = {
                Text("All Categories", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 350.dp)
                ) {
                    categories.forEach { cat ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showCategoriesModal = false
                                    onSelectCategory(cat.slug)
                                }
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF8FAFC)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = cat.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${cat.count}+ places",
                                    fontSize = 11.sp,
                                    color = TextSecondaryLight
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoriesModal = false }) {
                    Text("Done", color = BrandGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

/**
 * Reusable Hero Content Block: Headline, Subtitle, Search + Near Me, and 6 Popular Category Cards
 */
@Composable
private fun HeroContentBlock(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onNearMe: () -> Unit,
    popularCategoryCards: List<PopularCategory>,
    onSelectCategory: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Hero Headline matching exact typography & styling:
        // Find Local Businesses.
        // Support Local.
        // Grow Together. (in BrandGreen)
        Text(
            text = buildAnnotatedString {
                append("Find Local Businesses.\nSupport Local.\n")
                withStyle(SpanStyle(color = Color(0xFF0F7A3A), fontWeight = FontWeight.Black)) {
                    append("Grow Together.")
                }
            },
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 36.sp,
            color = Color(0xFF0F172A),
            letterSpacing = (-0.5).sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Hero Subtitle
        Text(
            text = "Ethio Spot helps you discover trusted businesses around you and connect with the best Ethiopia has to offer.",
            fontSize = 14.sp,
            color = Color(0xFF64748B),
            lineHeight = 21.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Hero Search & "Near me" Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // White Search Input with Magnifying Glass
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                ) {
                    TextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                "Search for businesses or services…",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_search_input")
                    )
                    IconButton(
                        onClick = onSearch,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = Color(0xFF0F7A3A),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // Green Pill Button "[📍 Near me]"
            Button(
                onClick = onNearMe,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0F7A3A),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                modifier = Modifier.testTag("hero_near_me_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Near me",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // POPULAR CATEGORIES SECTION
        Text(
            text = "Popular Categories",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 6 Clean Rounded White Cards with thin border and green icons:
        // Restaurants, Hotels, Shops, Services, Health, More
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(popularCategoryCards) { cat ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 1.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .width(74.dp)
                        .height(76.dp)
                        .clickable { onSelectCategory(cat.slug) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Icon(
                            imageVector = cat.icon,
                            contentDescription = cat.name,
                            tint = Color(0xFF0F7A3A),
                            modifier = Modifier.size(23.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = cat.name,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF334155),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private data class PopularCategory(
    val slug: String,
    val name: String,
    val icon: ImageVector,
    val count: String
)

private data class WorkflowStep(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

private data class ValueProp(
    val title: String,
    val desc: String,
    val icon: ImageVector
)
