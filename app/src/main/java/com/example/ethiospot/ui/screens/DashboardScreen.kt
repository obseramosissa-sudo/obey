package com.example.ethiospot.ui.screens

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.model.ListingAnalytics
import com.example.ethiospot.data.model.ViewSource
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.ui.theme.*

@Composable
fun DashboardScreen(
    analyticsList: List<ListingAnalytics>,
    allBusinesses: List<Business>,
    onNavigateAddListing: () -> Unit,
    onSelectBusiness: (String) -> Unit,
    onNavigateBusinessEditor: (String) -> Unit = {},
    onNavigateAuth: () -> Unit = {},
    onNavigateProfile: () -> Unit = {}
) {
    val currentUser by EthioSpotRepository.currentUser.collectAsState()
    val pendingListings by EthioSpotRepository.pendingListings.collectAsState()

    val totalViews = analyticsList.sumOf { it.views }
    val totalSaves = analyticsList.sumOf { it.saves }
    val totalDirections = analyticsList.sumOf { it.directions }
    val totalCalls = analyticsList.sumOf { it.calls }

    val ownedBusinesses = remember(allBusinesses, pendingListings, currentUser) {
        val user = currentUser
        if (user != null) {
            val approved = allBusinesses.filter { it.ownerId == user.id || it.claimedByOwnerId == user.email }
            val pending = pendingListings.filter { it.ownerId == user.id }
            (approved + pending).distinctBy { it.id }
        } else {
            emptyList()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "OWNER DASHBOARD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandGreen,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Welcome, ${currentUser?.name ?: "Business Owner"} 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Manage your mini-websites and listing performance",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryLight
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onNavigateAddListing,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Spot", fontSize = 12.5.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4 KPI Cards Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    title = "Views",
                    value = "%,d".format(totalViews),
                    change = "+18.5%",
                    isPositive = true,
                    icon = Icons.Filled.Visibility,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Saves",
                    value = "%,d".format(totalSaves),
                    change = "+12.0%",
                    isPositive = true,
                    icon = Icons.Filled.Bookmark,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    title = "Directions",
                    value = "%,d".format(totalDirections),
                    change = "+9.2%",
                    isPositive = true,
                    icon = Icons.Filled.Directions,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Calls",
                    value = "%,d".format(totalCalls),
                    change = "+14.3%",
                    isPositive = true,
                    icon = Icons.Filled.Phone,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // My Managed Listings Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Business Profiles",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onNavigateProfile) {
                    Text("View All", color = BrandGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Managed listings cards
        if (ownedBusinesses.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.Storefront, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(40.dp))
                        Text("No active business linked yet", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "Create a listing or claim an existing spot to unlock the full mini-website builder, live hours editor, service menu, and customer offers.",
                            fontSize = 12.sp,
                            color = TextSecondaryLight,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onNavigateAddListing,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Create Listing")
                            }
                            OutlinedButton(
                                onClick = onNavigateProfile,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Claim Spot")
                            }
                        }
                    }
                }
            }
        } else {
            items(ownedBusinesses) { biz ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = biz.imageRes),
                                contentDescription = biz.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(biz.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (biz.verified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = BrandGreen, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text("${biz.category} · ${biz.subCity ?: biz.city}", fontSize = 12.sp, color = TextSecondaryLight)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = BorderLight)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSelectBusiness(biz.id) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Preview", fontSize = 12.5.sp)
                            }

                            Button(
                                onClick = { onNavigateBusinessEditor(biz.id) },
                                modifier = Modifier.weight(1.3f),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit Mini-Website", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Listing Performance & Growth",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Listing Performance Cards
        items(analyticsList) { a ->
            val business = allBusinesses.find { it.id == a.businessId }
            if (business != null) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(business.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("${business.category} · ${business.city}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TextButton(onClick = { onNavigateBusinessEditor(business.id) }) {
                                    Text("Edit", color = BrandGreen, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { onSelectBusiness(business.id) }) {
                                    Text("View", color = BrandGoldDark, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Stats & 12-week trend bars
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text("VIEWS", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                Text("%,d".format(a.views), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                Text("+${a.viewsChange}%", color = BrandGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Column {
                                Text("SAVES", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                Text("%,d".format(a.saves), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                Text("+${a.savesChange}%", color = BrandGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            // 12-week Sparkline
                            Column(horizontalAlignment = Alignment.End) {
                                Text("12-WK TREND", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.Bottom,
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    val maxTrend = a.trend.maxOrNull()?.coerceAtLeast(1) ?: 1
                                    a.trend.forEach { valPoint ->
                                        val heightFraction = (valPoint.toFloat() / maxTrend).coerceIn(0.15f, 1f)
                                        Box(
                                            modifier = Modifier
                                                .width(5.dp)
                                                .fillMaxHeight(heightFraction)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(BrandGreen)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(12.dp))

                        // Acquisition Sources Breakdown
                        Text("Where Views Came From", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))

                        val totalSourceViews = a.sources.values.sum().coerceAtLeast(1)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        ) {
                            Box(modifier = Modifier.weight((a.sources[ViewSource.SEARCH] ?: 0).toFloat() / totalSourceViews).fillMaxHeight().background(BrandGreen))
                            Box(modifier = Modifier.weight((a.sources[ViewSource.COLLECTIONS] ?: 0).toFloat() / totalSourceViews).fillMaxHeight().background(BrandGold))
                            Box(modifier = Modifier.weight((a.sources[ViewSource.CATEGORY] ?: 0).toFloat() / totalSourceViews).fillMaxHeight().background(BrandGreenLight))
                            Box(modifier = Modifier.weight((a.sources[ViewSource.DIRECT] ?: 0).toFloat() / totalSourceViews).fillMaxHeight().background(Color.Gray.copy(alpha = 0.5f)))
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Search: ${((a.sources[ViewSource.SEARCH] ?: 0) * 100 / totalSourceViews)}%", fontSize = 11.sp, color = BrandGreen, fontWeight = FontWeight.SemiBold)
                            Text("Collections: ${((a.sources[ViewSource.COLLECTIONS] ?: 0) * 100 / totalSourceViews)}%", fontSize = 11.sp, color = BrandGoldDark, fontWeight = FontWeight.SemiBold)
                            Text("Categories: ${((a.sources[ViewSource.CATEGORY] ?: 0) * 100 / totalSourceViews)}%", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Search Keywords
                        Text("Top Customer Search Terms", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        a.keywords.forEach { kw ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("• ${kw.term}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("${kw.count} searches (Rank #${kw.position})", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    change: String,
    isPositive: Boolean,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BrandGoldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = BrandGoldDark, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = change,
                    color = if (isPositive) BrandGreen else MaterialTheme.colorScheme.error,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
