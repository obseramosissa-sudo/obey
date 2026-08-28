package com.example.ethiospot.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Top-level Bottom Navigation Destinations for EthioSpot
 */
enum class BottomNavItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE("explore", "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    MAP("map", "Map", Icons.Filled.Map, Icons.Outlined.Map),
    FAVORITES("favorites", "Favorites", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    PROFILE("profile", "Profile", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle)
}

/**
 * Full application navigation routes
 */
object NavRoutes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val MAP = "map"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    
    // Sub-screens & Modals
    const val BUSINESS_DETAIL = "business/{id}"
    const val ADD_LISTING = "add_listing"
    const val ADMIN = "admin"
    const val AUTH = "auth"
    const val DASHBOARD = "dashboard"
    const val BUSINESS_EDITOR = "dashboard_business/{id}"
    const val COLLECTION_DETAIL = "collection/{slug}"
    
    fun businessDetail(id: String): String = "business/$id"
    fun businessEditor(id: String): String = "dashboard_business/$id"
    fun collectionDetail(slug: String): String = "collection/$slug"
}
