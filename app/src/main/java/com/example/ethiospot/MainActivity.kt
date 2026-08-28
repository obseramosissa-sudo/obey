package com.example.ethiospot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.navigation.BottomNavItem
import com.example.ethiospot.navigation.NavRoutes
import com.example.ethiospot.ui.components.EthioSpotBrandLogo
import com.example.ethiospot.ui.screens.*
import com.example.ethiospot.ui.theme.*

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

    var showNotificationSheet by remember { mutableStateOf(false) }

    val bottomNavRoutes = remember {
        BottomNavItem.values().map { it.route }.toSet() + setOf("directory", "saved")
    }
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        topBar = {
            if (showBottomBar) {
                Surface(
                    color = Color(0xCC163828),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x338CE4A8))
                ) {
                    TopAppBar(
                        title = {
                            EthioSpotBrandLogo(
                                isDark = true,
                                showTagline = true,
                                pinSize = 34.dp,
                                titleFontSize = 19.sp
                            )
                        },
                        actions = {
                            // Notification Icon with badge
                            Box(
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable { showNotificationSheet = true }
                                    .testTag("header_notifications_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = TextPrimaryDark,
                                    modifier = Modifier.size(22.dp)
                                )
                                // Active notification dot
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-6).dp, y = 6.dp)
                                        .clip(CircleShape)
                                        .background(BrandGold)
                                )
                            }

                            // List Business CTA Button
                            Surface(
                                shape = EthioSpotShapes.pill,
                                color = BrandMintPill,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .clickable { navController.navigate(NavRoutes.ADD_LISTING) }
                                    .testTag("header_list_business_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Add,
                                        contentDescription = null,
                                        tint = OnBrandMintPill,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "List Spot",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = OnBrandMintPill
                                    )
                                }
                            }

                            if (currentUser?.role == "admin") {
                                IconButton(
                                    onClick = { navController.navigate(NavRoutes.ADMIN) },
                                    modifier = Modifier.testTag("admin_nav_btn")
                                ) {
                                    Icon(Icons.Filled.Shield, contentDescription = "Admin", tint = BrandGold)
                                }
                            }

                            // Profile / Avatar Button
                            Box(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (currentUser != null) BrandGreenLight else Color(0x338CE4A8))
                                    .border(1.dp, BrandGreenLight, CircleShape)
                                    .clickable {
                                        if (currentUser != null) {
                                            navController.navigate(NavRoutes.PROFILE)
                                        } else {
                                            navController.navigate(NavRoutes.AUTH)
                                        }
                                    }
                                    .testTag("profile_avatar_topbar_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (currentUser != null) {
                                    Text(
                                        text = currentUser!!.avatarInitial,
                                        color = OnBrandMintPill,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                } else {
                                    Icon(
                                        Icons.Outlined.Person,
                                        contentDescription = "Sign In",
                                        tint = TextPrimaryDark,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                Surface(
                    color = Color(0xDD122A1E),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x338CE4A8))
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp
                    ) {
                        BottomNavItem.values().forEach { item ->
                            val selected = when (item) {
                                BottomNavItem.HOME -> currentRoute == NavRoutes.HOME
                                BottomNavItem.EXPLORE -> currentRoute == NavRoutes.EXPLORE || currentRoute == "directory"
                                BottomNavItem.MAP -> currentRoute == NavRoutes.MAP
                                BottomNavItem.FAVORITES -> currentRoute == NavRoutes.FAVORITES || currentRoute == "saved"
                                BottomNavItem.PROFILE -> currentRoute == NavRoutes.PROFILE
                            }

                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.title,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnBrandMintPill,
                                    selectedTextColor = BrandGreenLight,
                                    indicatorColor = BrandMintPill,
                                    unselectedIconColor = TextSecondaryDark,
                                    unselectedTextColor = TextSecondaryDark
                                )
                            )
                        }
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
                startDestination = NavRoutes.HOME
            ) {
                // 1. HOME SCREEN
                composable(NavRoutes.HOME) {
                    HomeScreen(
                        businesses = businesses,
                        categories = EthioSpotRepository.categories,
                        collections = EthioSpotRepository.collections,
                        savedIds = savedIds,
                        onToggleSave = { EthioSpotRepository.toggleSave(it) },
                        onSelectBusiness = { bizId -> navController.navigate(NavRoutes.businessDetail(bizId)) },
                        onSelectCategory = { catSlug ->
                            directoryCategory = catSlug
                            directoryQuery = ""
                            navController.navigate(NavRoutes.EXPLORE)
                        },
                        onSelectCollection = { colSlug -> navController.navigate(NavRoutes.collectionDetail(colSlug)) },
                        onNavigateDirectory = { query ->
                            directoryQuery = query
                            directoryCategory = ""
                            navController.navigate(NavRoutes.EXPLORE)
                        },
                        onNavigateAddListing = { navController.navigate(NavRoutes.ADD_LISTING) },
                        onNavigateAdmin = { navController.navigate(NavRoutes.ADMIN) }
                    )
                }

                // 2. EXPLORE / DIRECTORY SCREEN
                composable(NavRoutes.EXPLORE) {
                    DirectoryScreen(
                        businesses = businesses,
                        categories = EthioSpotRepository.categories,
                        initialQuery = directoryQuery,
                        initialCategory = directoryCategory,
                        savedIds = savedIds,
                        onToggleSave = { EthioSpotRepository.toggleSave(it) },
                        onSelectBusiness = { bizId -> navController.navigate(NavRoutes.businessDetail(bizId)) }
                    )
                }
                composable("directory") {
                    DirectoryScreen(
                        businesses = businesses,
                        categories = EthioSpotRepository.categories,
                        initialQuery = directoryQuery,
                        initialCategory = directoryCategory,
                        savedIds = savedIds,
                        onToggleSave = { EthioSpotRepository.toggleSave(it) },
                        onSelectBusiness = { bizId -> navController.navigate(NavRoutes.businessDetail(bizId)) }
                    )
                }

                // 3. MAP SCREEN (Supporting Discovery Feature)
                composable(NavRoutes.MAP) {
                    MapScreen(
                        businesses = businesses,
                        categories = EthioSpotRepository.categories,
                        savedIds = savedIds,
                        onToggleSave = { EthioSpotRepository.toggleSave(it) },
                        onSelectBusiness = { bizId -> navController.navigate(NavRoutes.businessDetail(bizId)) }
                    )
                }

                // 4. FAVORITES / SAVED SCREEN
                composable(NavRoutes.FAVORITES) {
                    SavedScreen(
                        businesses = businesses,
                        savedIds = savedIds,
                        onToggleSave = { EthioSpotRepository.toggleSave(it) },
                        onSelectBusiness = { bizId -> navController.navigate(NavRoutes.businessDetail(bizId)) },
                        onExplore = { navController.navigate(NavRoutes.EXPLORE) }
                    )
                }
                composable("saved") {
                    SavedScreen(
                        businesses = businesses,
                        savedIds = savedIds,
                        onToggleSave = { EthioSpotRepository.toggleSave(it) },
                        onSelectBusiness = { bizId -> navController.navigate(NavRoutes.businessDetail(bizId)) },
                        onExplore = { navController.navigate(NavRoutes.EXPLORE) }
                    )
                }

                // 5. PROFILE SCREEN
                composable(NavRoutes.PROFILE) {
                    ProfileScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateBusiness = { bizId -> navController.navigate(NavRoutes.businessDetail(bizId)) },
                        onNavigateBusinessEditor = { bizId -> navController.navigate(NavRoutes.businessEditor(bizId)) },
                        onNavigateAddListing = { navController.navigate(NavRoutes.ADD_LISTING) },
                        onNavigateDashboard = { navController.navigate(NavRoutes.DASHBOARD) },
                        onNavigateAuth = { navController.navigate(NavRoutes.AUTH) },
                        onNavigateAdmin = { navController.navigate(NavRoutes.ADMIN) }
                    )
                }

                // DASHBOARD SCREEN
                composable(NavRoutes.DASHBOARD) {
                    DashboardScreen(
                        analyticsList = EthioSpotRepository.analytics,
                        allBusinesses = businesses,
                        onNavigateAddListing = { navController.navigate(NavRoutes.ADD_LISTING) },
                        onSelectBusiness = { bizId -> navController.navigate(NavRoutes.businessDetail(bizId)) },
                        onNavigateBusinessEditor = { bizId -> navController.navigate(NavRoutes.businessEditor(bizId)) },
                        onNavigateAuth = { navController.navigate(NavRoutes.AUTH) },
                        onNavigateProfile = { navController.navigate(NavRoutes.PROFILE) }
                    )
                }

                // AUTH SCREEN
                composable(NavRoutes.AUTH) {
                    AuthScreen(
                        onAuthSuccess = { _ ->
                            navController.popBackStack()
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                // BUSINESS EDITOR SCREEN
                composable(NavRoutes.BUSINESS_EDITOR) { backStackEntry ->
                    val bizId = backStackEntry.arguments?.getString("id") ?: ""
                    BusinessEditorScreen(
                        businessId = bizId,
                        onNavigateBack = { navController.popBackStack() },
                        onPreviewLivePage = { id -> navController.navigate(NavRoutes.businessDetail(id)) }
                    )
                }

                // BUSINESS DETAIL SCREEN
                composable(NavRoutes.BUSINESS_DETAIL) { backStackEntry ->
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
                            onSelectBusiness = { nextId -> navController.navigate(NavRoutes.businessDetail(nextId)) },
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
                                navController.navigate(NavRoutes.PROFILE)
                            }
                        )
                    }
                }

                // COLLECTION DETAIL SCREEN
                composable(NavRoutes.COLLECTION_DETAIL) { backStackEntry ->
                    val slug = backStackEntry.arguments?.getString("slug") ?: ""
                    val col = EthioSpotRepository.collections.find { it.slug == slug }
                    if (col != null) {
                        CollectionDetailScreen(
                            collection = col,
                            allBusinesses = businesses,
                            savedIds = savedIds,
                            onToggleSave = { EthioSpotRepository.toggleSave(it) },
                            onBack = { navController.popBackStack() },
                            onSelectBusiness = { bizId -> navController.navigate(NavRoutes.businessDetail(bizId)) }
                        )
                    }
                }

                // ADD LISTING SCREEN
                composable(NavRoutes.ADD_LISTING) {
                    AddListingScreen(
                        categories = EthioSpotRepository.categories,
                        currentUser = currentUser,
                        onLogin = { email, name -> EthioSpotRepository.login(email, name) },
                        onBack = { navController.popBackStack() },
                        onNavigateAdmin = { navController.navigate(NavRoutes.ADMIN) }
                    )
                }

                // ADMIN SCREEN
                composable(NavRoutes.ADMIN) {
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

    if (showNotificationSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationSheet = false },
            containerColor = Color(0xFF142B20),
            shape = EthioSpotShapes.extraLarge
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = BrandGreenLight,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Notifications",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    }

                    Text(
                        text = "3 new",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandMintPill
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                listOf(
                    Triple("Welcome to EthioSpot! 🇪🇹", "Discover authentic local spots, cafes, restaurants & services across Ethiopia.", "Just now"),
                    Triple("New Cafe in Bole", "Tomoca Coffee Roasters added freshly updated single-origin buna roasts.", "1 hr ago"),
                    Triple("GPS Discovery Ready", "Find spots near you in Addis Ababa, Hawassa, Bishoftu, and Bahir Dar.", "3 hrs ago")
                ).forEach { (title, msg, time) ->
                    Surface(
                        shape = EthioSpotShapes.medium,
                        color = Color(0x66183829),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x338CE4A8)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimaryDark
                                )
                                Text(
                                    text = time,
                                    fontSize = 11.sp,
                                    color = TextSecondaryDark
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg,
                                fontSize = 12.5.sp,
                                color = TextSecondaryDark,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
