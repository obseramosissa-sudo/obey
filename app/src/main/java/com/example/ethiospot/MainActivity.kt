package com.example.ethiospot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.ui.screens.*
import com.example.ethiospot.ui.components.EthioSpotBrandLogo
import com.example.ethiospot.ui.theme.*

enum class Screen(val route: String, val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    DIRECTORY("directory", "Directory", Icons.Filled.Explore, Icons.Outlined.Explore),
    MAP("map", "Map", Icons.Filled.Map, Icons.Outlined.Map),
    SAVED("saved", "Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    DASHBOARD("dashboard", "Owner Hub", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    PROFILE("profile", "Profile", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkMode by EthioSpotRepository.isDarkMode.collectAsState()
            EthioSpotTheme(darkTheme = isDarkMode) {
                EthioSpotApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EthioSpotApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isDarkMode by EthioSpotRepository.isDarkMode.collectAsState()
    val businesses by EthioSpotRepository.businesses.collectAsState()
    val savedIds by EthioSpotRepository.savedIds.collectAsState()
    val reviews by EthioSpotRepository.reviews.collectAsState()
    val pendingListings by EthioSpotRepository.pendingListings.collectAsState()
    val reports by EthioSpotRepository.reports.collectAsState()
    val claimRequests by EthioSpotRepository.claimRequests.collectAsState()
    val importJobs by com.example.ethiospot.data.pipeline.ImportPipelineEngine.importJobs.collectAsState()
    val importedRecords by com.example.ethiospot.data.pipeline.ImportPipelineEngine.importedRecords.collectAsState()
    val currentUser by EthioSpotRepository.currentUser.collectAsState()

    var directoryQuery by remember { mutableStateOf("") }
    var directoryCategory by remember { mutableStateOf("") }

    val showBottomBar = currentRoute in Screen.values().map { it.route }

    Scaffold(
        topBar = {
            if (showBottomBar) {
                TopAppBar(
                    title = {
                        EthioSpotBrandLogo(
                            isDark = isDarkMode,
                            showTagline = true,
                            pinSize = 34.dp,
                            titleFontSize = 19.sp
                        )
                    },
                    actions = {
                        // Quick Dark / Night Mode Toggle
                        IconButton(
                            onClick = { EthioSpotRepository.toggleDarkMode() },
                            modifier = Modifier.testTag("topbar_theme_toggle_btn")
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = if (isDarkMode) "Switch to Light Theme" else "Switch to Dark / Night Theme",
                                tint = if (isDarkMode) BrandGold else BrandGreen
                            )
                        }

                        Button(
                            onClick = { navController.navigate("add_listing") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("header_list_business_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "List Business",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (currentUser?.role == "admin") {
                            IconButton(
                                onClick = { navController.navigate("admin") },
                                modifier = Modifier.testTag("admin_nav_btn")
                            ) {
                                Icon(Icons.Filled.Shield, contentDescription = "Admin", tint = BrandGoldDark)
                            }
                        }

                        // Profile / Avatar Button
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (currentUser != null) BrandGreen else MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.5.dp, BrandGold, CircleShape)
                                .clickable {
                                    if (currentUser != null) {
                                        navController.navigate("profile")
                                    } else {
                                        navController.navigate("auth")
                                    }
                                }
                                .testTag("profile_avatar_topbar_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (currentUser != null) {
                                Text(
                                    text = currentUser!!.avatarInitial,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            } else {
                                Icon(
                                    Icons.Outlined.Person,
                                    contentDescription = "Sign In",
                                    tint = if (isDarkMode) TextSecondaryDark else TextSecondaryLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    Screen.values().forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title
                                )
                            },
                            label = { Text(screen.title, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                            selected = selected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = if (isDarkMode) BrandGreenLight else BrandGreen,
                                selectedTextColor = if (isDarkMode) BrandGreenLight else BrandGreen,
                                indicatorColor = (if (isDarkMode) BrandGreenLight else BrandGreen).copy(alpha = 0.18f),
                                unselectedIconColor = if (isDarkMode) TextSecondaryDark else TextSecondaryLight,
                                unselectedTextColor = if (isDarkMode) TextSecondaryDark else TextSecondaryLight
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.HOME.route
            ) {
                // HOME SCREEN
                composable(Screen.HOME.route) {
                    HomeScreen(
                        businesses = businesses,
                        categories = EthioSpotRepository.categories,
                        collections = EthioSpotRepository.collections,
                        savedIds = savedIds,
                        onToggleSave = { EthioSpotRepository.toggleSave(it) },
                        onSelectBusiness = { bizId -> navController.navigate("business/$bizId") },
                        onSelectCategory = { catSlug ->
                            directoryCategory = catSlug
                            directoryQuery = ""
                            navController.navigate(Screen.DIRECTORY.route)
                        },
                        onSelectCollection = { colSlug -> navController.navigate("collection/$colSlug") },
                        onNavigateDirectory = { query ->
                            directoryQuery = query
                            directoryCategory = ""
                            navController.navigate(Screen.DIRECTORY.route)
                        },
                        onNavigateAddListing = { navController.navigate("add_listing") },
                        onNavigateAdmin = { navController.navigate("admin") }
                    )
                }

                // DIRECTORY SCREEN
                composable(Screen.DIRECTORY.route) {
                    DirectoryScreen(
                        businesses = businesses,
                        categories = EthioSpotRepository.categories,
                        initialQuery = directoryQuery,
                        initialCategory = directoryCategory,
                        savedIds = savedIds,
                        onToggleSave = { EthioSpotRepository.toggleSave(it) },
                        onSelectBusiness = { bizId -> navController.navigate("business/$bizId") }
                    )
                }

                // MAP SCREEN
                composable(Screen.MAP.route) {
                    MapScreen(
                        businesses = businesses,
                        categories = EthioSpotRepository.categories,
                        savedIds = savedIds,
                        onToggleSave = { EthioSpotRepository.toggleSave(it) },
                        onSelectBusiness = { bizId -> navController.navigate("business/$bizId") }
                    )
                }

                // SAVED SCREEN
                composable(Screen.SAVED.route) {
                    SavedScreen(
                        businesses = businesses,
                        savedIds = savedIds,
                        onToggleSave = { EthioSpotRepository.toggleSave(it) },
                        onSelectBusiness = { bizId -> navController.navigate("business/$bizId") },
                        onExplore = { navController.navigate(Screen.DIRECTORY.route) }
                    )
                }

                // DASHBOARD SCREEN
                composable(Screen.DASHBOARD.route) {
                    DashboardScreen(
                        analyticsList = EthioSpotRepository.analytics,
                        allBusinesses = businesses,
                        onNavigateAddListing = { navController.navigate("add_listing") },
                        onSelectBusiness = { bizId -> navController.navigate("business/$bizId") },
                        onNavigateBusinessEditor = { bizId -> navController.navigate("dashboard_business/$bizId") },
                        onNavigateAuth = { navController.navigate("auth") },
                        onNavigateProfile = { navController.navigate("profile") }
                    )
                }

                // PROFILE SCREEN
                composable(Screen.PROFILE.route) {
                    ProfileScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateBusiness = { bizId -> navController.navigate("business/$bizId") },
                        onNavigateBusinessEditor = { bizId -> navController.navigate("dashboard_business/$bizId") },
                        onNavigateAddListing = { navController.navigate("add_listing") },
                        onNavigateDashboard = { navController.navigate(Screen.DASHBOARD.route) },
                        onNavigateAuth = { navController.navigate("auth") },
                        onNavigateAdmin = { navController.navigate("admin") }
                    )
                }

                // AUTH SCREEN
                composable("auth") {
                    AuthScreen(
                        onAuthSuccess = { user ->
                            navController.popBackStack()
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                // BUSINESS EDITOR SCREEN (/dashboard/business/:id)
                composable("dashboard_business/{id}") { backStackEntry ->
                    val bizId = backStackEntry.arguments?.getString("id") ?: ""
                    BusinessEditorScreen(
                        businessId = bizId,
                        onNavigateBack = { navController.popBackStack() },
                        onPreviewLivePage = { id -> navController.navigate("business/$id") }
                    )
                }

                // BUSINESS DETAIL SCREEN (/business/:id)
                composable("business/{id}") { backStackEntry ->
                    val bizId = backStackEntry.arguments?.getString("id") ?: ""
                    val business = EthioSpotRepository.getBusiness(bizId)
                    if (business != null) {
                        val bizReviews = reviews.filter { it.businessId == bizId }
                        BusinessDetailScreen(
                            business = business,
                            reviews = bizReviews,
                            allBusinesses = businesses,
                            isSaved = EthioSpotRepository.isSaved(bizId),
                            onToggleSave = { EthioSpotRepository.toggleSave(bizId) },
                            onBack = { navController.popBackStack() },
                            onSelectBusiness = { nextId -> navController.navigate("business/$nextId") },
                            onAddReview = { author, rating, text, tags ->
                                EthioSpotRepository.addReview(bizId, author, rating, text, tags)
                            },
                            onUpvoteReview = { revId ->
                                EthioSpotRepository.upvoteReview(revId)
                            },
                            onReportBusiness = { reason, details ->
                                EthioSpotRepository.submitDataQualityReport(bizId, business.name, reason, details)
                            },
                            onClaimBusiness = { claimantName, claimantPhone, claimantEmail, claimantRole, method, proofNumber, notes, isOtpVerified ->
                                EthioSpotRepository.submitClaimRequest(
                                    businessId = bizId,
                                    businessName = business.name,
                                    claimantName = claimantName,
                                    claimantPhone = claimantPhone,
                                    claimantEmail = claimantEmail,
                                    claimantRole = claimantRole,
                                    verificationMethod = method,
                                    proofNumber = proofNumber,
                                    notes = notes,
                                    isOtpVerified = isOtpVerified
                                )
                            },
                            onNavigateAuth = {
                                navController.navigate("profile")
                            }
                        )
                    }
                }

                // COLLECTION DETAIL SCREEN
                composable("collection/{slug}") { backStackEntry ->
                    val slug = backStackEntry.arguments?.getString("slug") ?: ""
                    val col = EthioSpotRepository.collections.find { it.slug == slug }
                    if (col != null) {
                        CollectionDetailScreen(
                            collection = col,
                            allBusinesses = businesses,
                            savedIds = savedIds,
                            onToggleSave = { EthioSpotRepository.toggleSave(it) },
                            onBack = { navController.popBackStack() },
                            onSelectBusiness = { bizId -> navController.navigate("business/$bizId") }
                        )
                    }
                }

                // ADD LISTING SCREEN
                composable("add_listing") {
                    AddListingScreen(
                        categories = EthioSpotRepository.categories,
                        currentUser = currentUser,
                        onLogin = { email, name -> EthioSpotRepository.login(email, name) },
                        onBack = { navController.popBackStack() },
                        onNavigateAdmin = { navController.navigate("admin") }
                    )
                }

                // ADMIN SCREEN (Imports, Moderation, Claims, Pipeline)
                composable("admin") {
                    AdminScreen(
                        pendingBusinesses = pendingListings,
                        reports = reports,
                        claimRequests = claimRequests,
                        importJobs = importJobs,
                        importedRecords = importedRecords,
                        allBusinesses = businesses,
                        onApprovePending = { EthioSpotRepository.approvePendingListing(it) },
                        onRejectPending = { EthioSpotRepository.rejectPendingListing(it) },
                        onDismissReport = { EthioSpotRepository.dismissReport(it) },
                        onApproveClaim = { EthioSpotRepository.approveClaimRequest(it) },
                        onRejectClaim = { EthioSpotRepository.rejectClaimRequest(it) },
                        onRequestAdditionalClaimInfo = { claimId, feedback ->
                            EthioSpotRepository.requestAdditionalClaimInfo(claimId, feedback)
                        },
                        onApproveImportedRecord = { EthioSpotRepository.approveImportedRecord(it) },
                        onRejectImportedRecord = { EthioSpotRepository.rejectImportedRecord(it) },
                        onMergeDuplicate = { recId, targetId -> EthioSpotRepository.mergeImportedDuplicate(recId, targetId) },
                        onRunImportJob = { connectorId ->
                            com.example.ethiospot.data.pipeline.ImportPipelineEngine.runImportJob(connectorId, businesses)
                        }
                    )
                }
            }
        }
    }
}
