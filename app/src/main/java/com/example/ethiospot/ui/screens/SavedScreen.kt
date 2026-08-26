package com.example.ethiospot.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.ui.components.BusinessCard
import com.example.ethiospot.ui.components.EmptyStateView
import com.example.ethiospot.ui.theme.BrandGold
import com.example.ethiospot.ui.theme.BrandGreen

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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Bookmark, contentDescription = null, tint = BrandGold, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("FAVORITES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGreen, letterSpacing = 1.sp)
                    Text("Saved Places", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }

            Text(
                text = "${savedBusinesses.size} spots bookmarked for quick access",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (savedBusinesses.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.Bookmark,
                    title = "Your Favorite Spots Await",
                    message = "You haven't saved any businesses yet. Explore the directory to find great places to bookmark for later.",
                    onAction = onExplore,
                    actionLabel = "Explore Directory"
                )
            }
        } else {
            items(savedBusinesses) { biz ->
                Box(modifier = Modifier.padding(vertical = 6.dp)) {
                    BusinessCard(
                        business = biz,
                        isSaved = true,
                        onToggleSave = { onToggleSave(biz.id) },
                        onClick = { onSelectBusiness(biz.id) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
