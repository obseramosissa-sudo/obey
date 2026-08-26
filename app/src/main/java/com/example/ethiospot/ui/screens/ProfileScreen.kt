package com.example.ethiospot.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.*
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.ui.theme.*

enum class ProfileTab(val label: String, val icon: ImageVector) {
    MY_BUSINESSES("My Spots", Icons.Filled.Storefront),
    SAVED("Saved", Icons.Filled.Bookmark),
    REVIEWS("Reviews", Icons.Filled.Star),
    REPORTS("Reports", Icons.Filled.Flag),
    SECURITY("Security", Icons.Filled.Lock)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onNavigateBusiness: (String) -> Unit,
    onNavigateBusinessEditor: (String) -> Unit,
    onNavigateAddListing: () -> Unit,
    onNavigateDashboard: () -> Unit,
    onNavigateAuth: () -> Unit,
    onNavigateAdmin: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentUser by EthioSpotRepository.currentUser.collectAsState()
    val allBusinesses by EthioSpotRepository.businesses.collectAsState()
    val pendingListings by EthioSpotRepository.pendingListings.collectAsState()
    val savedIds by EthioSpotRepository.savedIds.collectAsState()
    val allReviews by EthioSpotRepository.reviews.collectAsState()
    val allReports by EthioSpotRepository.reports.collectAsState()

    var selectedTab by remember { mutableStateOf(ProfileTab.MY_BUSINESSES) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showClaimModal by remember { mutableStateOf(false) }

    if (currentUser == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Profile & Account", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(SurfaceLight),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(BrandGreenContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(44.dp))
                        }

                        Text("Sign In to EthioSpot", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Sign in to manage your Ethiopian business profiles, track analytics, edit your mini-website, and view bookmarks.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryLight,
                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = onNavigateAuth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Sign In / Sign Up", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    } else {
        val user = currentUser!!

        val userBusinesses = remember(allBusinesses, pendingListings, user) {
            val approved = allBusinesses.filter { it.ownerId == user.id || it.claimedByOwnerId == user.email }
            val pending = pendingListings.filter { it.ownerId == user.id }
            (approved + pending).distinctBy { it.id }
        }

        val savedBusinesses = remember(allBusinesses, savedIds) {
            allBusinesses.filter { savedIds.contains(it.id) }
        }

        val userReviews = remember(allReviews, user) {
            allReviews.filter { it.authorId == user.id || it.author.equals(user.name, ignoreCase = true) }
        }

        // Edit Profile Dialog
        if (showEditProfileDialog) {
            var editName by remember { mutableStateOf(user.name) }
            var editPhone by remember { mutableStateOf(user.phone ?: "") }
            var editBio by remember { mutableStateOf(user.bio ?: "") }

            AlertDialog(
                onDismissRequest = { showEditProfileDialog = false },
                title = { Text("Edit Profile Details", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Full Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = editPhone,
                            onValueChange = { editPhone = it },
                            label = { Text("Contact Phone") },
                            placeholder = { Text("+251 91 123 4567") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = editBio,
                            onValueChange = { editBio = it },
                            label = { Text("Short Bio") },
                            placeholder = { Text("About yourself or your business leadership...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            maxLines = 3
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            EthioSpotRepository.updateUserProfile(editName, editPhone, editBio)
                            showEditProfileDialog = false
                            Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                    ) {
                        Text("Save Changes")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditProfileDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Change Password Dialog
        if (showChangePasswordDialog) {
            var oldPass by remember { mutableStateOf("") }
            var newPass by remember { mutableStateOf("") }
            var confirmNewPass by remember { mutableStateOf("") }
            var passError by remember { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = { showChangePasswordDialog = false },
                title = { Text("Change Password", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        passError?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                        }
                        OutlinedTextField(
                            value = oldPass,
                            onValueChange = { oldPass = it },
                            label = { Text("Current Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = newPass,
                            onValueChange = { newPass = it },
                            label = { Text("New Password (min 6 chars)") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = confirmNewPass,
                            onValueChange = { confirmNewPass = it },
                            label = { Text("Confirm New Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newPass != confirmNewPass) {
                                passError = "New passwords do not match."
                                return@Button
                            }
                            val res = EthioSpotRepository.changePassword(oldPass, newPass)
                            res.fold(
                                onSuccess = {
                                    showChangePasswordDialog = false
                                    Toast.makeText(context, "Password changed successfully!", Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { err ->
                                    passError = err.message ?: "Failed to update password."
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                    ) {
                        Text("Update Password")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showChangePasswordDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Claim Business Dialog
        if (showClaimModal) {
            var claimBizId by remember { mutableStateOf(allBusinesses.firstOrNull()?.id ?: "") }
            var claimantPhone by remember { mutableStateOf(user.phone ?: "") }
            var proofDocNumber by remember { mutableStateOf("") }
            var proofDocType by remember { mutableStateOf("Trade License / TIN Certificate") }
            var claimNotes by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showClaimModal = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = BrandGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Claim an Existing Business", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Select an existing directory listing to request official ownership and management privileges:", fontSize = 12.sp, color = TextSecondaryLight)

                        var expandedBizDropdown by remember { mutableStateOf(false) }
                        val selectedBizName = allBusinesses.find { it.id == claimBizId }?.name ?: "Select a business"

                        Box {
                            OutlinedButton(
                                onClick = { expandedBizDropdown = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(selectedBizName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            DropdownMenu(
                                expanded = expandedBizDropdown,
                                onDismissRequest = { expandedBizDropdown = false }
                            ) {
                                allBusinesses.take(15).forEach { b ->
                                    DropdownMenuItem(
                                        text = { Text("${b.name} (${b.category})") },
                                        onClick = {
                                            claimBizId = b.id
                                            expandedBizDropdown = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = claimantPhone,
                            onValueChange = { claimantPhone = it },
                            label = { Text("Owner Phone Number") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = proofDocNumber,
                            onValueChange = { proofDocNumber = it },
                            label = { Text("TIN / Trade License Number") },
                            placeholder = { Text("e.g. TIN-00192837") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = claimNotes,
                            onValueChange = { claimNotes = it },
                            label = { Text("Verification Notes") },
                            placeholder = { Text("Manager or founder details...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val bizName = allBusinesses.find { it.id == claimBizId }?.name ?: "Business"
                            EthioSpotRepository.submitClaimRequest(
                                businessId = claimBizId,
                                businessName = bizName,
                                claimantName = user.name,
                                claimantPhone = claimantPhone,
                                claimantEmail = user.email,
                                proofType = proofDocType,
                                proofNumber = proofDocNumber,
                                notes = claimNotes
                            )
                            showClaimModal = false
                            Toast.makeText(context, "Claim request submitted for admin review!", Toast.LENGTH_LONG).show()
                        },
                        enabled = claimBizId.isNotBlank() && claimantPhone.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                    ) {
                        Text("Submit Claim")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClaimModal = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Account Profile", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (user.role == "admin") {
                            IconButton(onClick = onNavigateAdmin) {
                                Icon(Icons.Filled.Shield, contentDescription = "Admin Portal", tint = BrandGoldDark)
                            }
                        }
                        IconButton(onClick = { showEditProfileDialog = true }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit Profile")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        ) { padding ->
            val isDarkMode by EthioSpotRepository.isDarkMode.collectAsState()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // Profile Card Header
                item {
                    Card(
                        shape = RoundedCornerShape(0.dp, 0.dp, 24.dp, 24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Avatar
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(CircleShape)
                                    .background(BrandGreen)
                                    .border(3.dp, BrandGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.avatarInitial,
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 36.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryLight
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Role & Member Since Chips
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when (user.role) {
                                        "admin" -> BrandGoldContainer
                                        "owner" -> BrandGreenContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = when (user.role) {
                                                "admin" -> Icons.Filled.Shield
                                                "owner" -> Icons.Filled.Storefront
                                                else -> Icons.Filled.Explore
                                            },
                                            contentDescription = null,
                                            tint = when (user.role) {
                                                "admin" -> BrandGoldDark
                                                "owner" -> BrandGreen
                                                else -> TextSecondaryLight
                                            },
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = when (user.role) {
                                                "admin" -> "Chief Platform Admin"
                                                "owner" -> "Verified Business Owner"
                                                else -> "Community Explorer"
                                            },
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (user.role) {
                                                "admin" -> BrandGoldDark
                                                "owner" -> BrandGreen
                                                else -> TextPrimaryLight
                                            }
                                        )
                                    }
                                }

                                Text(
                                    text = "Member since ${user.memberSince}",
                                    fontSize = 11.sp,
                                    color = TextSecondaryLight
                                )
                            }

                            if (!user.bio.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = user.bio!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondaryLight,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Quick Stats Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${userBusinesses.size}", fontWeight = FontWeight.Black, fontSize = 18.sp, color = BrandGreen)
                                    Text("Owned Spots", fontSize = 11.sp, color = TextSecondaryLight)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${savedBusinesses.size}", fontWeight = FontWeight.Black, fontSize = 18.sp, color = BrandGoldDark)
                                    Text("Saved", fontSize = 11.sp, color = TextSecondaryLight)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${userReviews.size}", fontWeight = FontWeight.Black, fontSize = 18.sp, color = TextPrimaryLight)
                                    Text("Reviews", fontSize = 11.sp, color = TextSecondaryLight)
                                }
                            }
                        }
                    }
                }

                // Scrollable Tab Row
                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ProfileTab.values()) { tab ->
                            FilterChip(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                label = { Text(tab.label, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp) },
                                leadingIcon = {
                                    Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandGreen,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Tab 1: My Businesses
                if (selectedTab == ProfileTab.MY_BUSINESSES) {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Managed Business Profiles (${userBusinesses.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TextButton(onClick = { showClaimModal = true }) {
                                        Text("Claim Spot", color = BrandGoldDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = onNavigateAddListing,
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add Spot", fontSize = 12.sp)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    if (userBusinesses.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Outlined.Storefront, contentDescription = null, tint = TextSecondaryLight, modifier = Modifier.size(48.dp))
                                    Text("No Businesses Linked Yet", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        "Create a new business profile or claim an existing directory spot to edit your professional mini-website, hours, services, and products.",
                                        fontSize = 12.5.sp,
                                        color = TextSecondaryLight,
                                        textAlign = TextAlign.Center
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = onNavigateAddListing,
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Add New Business")
                                        }
                                        OutlinedButton(
                                            onClick = { showClaimModal = true },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Claim Business")
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(userBusinesses) { biz ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(2.dp)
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
                                                .size(64.dp)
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

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = when (biz.status) {
                                                    "approved" -> BrandGreenContainer
                                                    "pending" -> BrandGoldContainer
                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                }
                                            ) {
                                                Text(
                                                    text = when (biz.status) {
                                                        "approved" -> "Live & Published"
                                                        "pending" -> "Pending Review"
                                                        else -> biz.status.replaceFirstChar { it.uppercase() }
                                                    },
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when (biz.status) {
                                                        "approved" -> OnBrandGreenContainer
                                                        "pending" -> OnBrandGoldContainer
                                                        else -> TextPrimaryLight
                                                    },
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = BorderLight)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = { onNavigateBusiness(biz.id) },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Public Page", fontSize = 12.sp)
                                        }

                                        Button(
                                            onClick = { onNavigateBusinessEditor(biz.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Edit Mini-Website", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 2: Saved Places
                if (selectedTab == ProfileTab.SAVED) {
                    if (savedBusinesses.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = TextSecondaryLight, modifier = Modifier.size(48.dp))
                                    Text("No Saved Places Yet", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Tap the bookmark icon on any spot to save it here for quick offline access.", fontSize = 12.5.sp, color = TextSecondaryLight, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    } else {
                        items(savedBusinesses) { biz ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .clickable { onNavigateBusiness(biz.id) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(1.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = biz.imageRes),
                                        contentDescription = biz.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(biz.name, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                        Text("${biz.category} · ${biz.subCity ?: biz.city}", fontSize = 12.sp, color = TextSecondaryLight)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text("${biz.rating} (${biz.reviews})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    IconButton(onClick = { EthioSpotRepository.toggleSave(biz.id) }) {
                                        Icon(Icons.Filled.Bookmark, contentDescription = "Remove bookmark", tint = BrandGold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 3: Reviews
                if (selectedTab == ProfileTab.REVIEWS) {
                    if (userReviews.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Outlined.RateReview, contentDescription = null, tint = TextSecondaryLight, modifier = Modifier.size(48.dp))
                                    Text("No Reviews Written Yet", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Share your authentic feedback on local spots to help other explorers across Ethiopia.", fontSize = 12.5.sp, color = TextSecondaryLight, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    } else {
                        items(userReviews) { rev ->
                            val biz = allBusinesses.find { it.id == rev.businessId }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(biz?.name ?: rev.businessName.ifBlank { "Business Review" }, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(rev.date, fontSize = 11.sp, color = TextSecondaryLight)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            repeat(5) { i ->
                                                Icon(
                                                    imageVector = if (i < rev.rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                                    contentDescription = null,
                                                    tint = BrandGold,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(rev.text, fontSize = 13.sp, lineHeight = 18.sp)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("👍 ${rev.helpful} found helpful", fontSize = 11.sp, color = TextSecondaryLight)
                                        TextButton(onClick = {
                                            EthioSpotRepository.deleteReview(rev.id)
                                            Toast.makeText(context, "Review deleted", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Text("Delete", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 4: Reports
                if (selectedTab == ProfileTab.REPORTS) {
                    if (allReports.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Outlined.Flag, contentDescription = null, tint = TextSecondaryLight, modifier = Modifier.size(48.dp))
                                    Text("No Moderation Reports", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("When you report incorrect business info or outdated hours, you can track the verification status here.", fontSize = 12.5.sp, color = TextSecondaryLight, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    } else {
                        items(allReports) { rep ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(rep.businessName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Surface(shape = RoundedCornerShape(6.dp), color = BrandGoldContainer) {
                                            Text("Under Audit", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = OnBrandGoldContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    Text("Issue: ${rep.reason.label}", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                    if (rep.details.isNotBlank()) {
                                        Text(rep.details, fontSize = 12.sp, color = TextSecondaryLight, modifier = Modifier.padding(top = 4.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 5: Security & Roles
                if (selectedTab == ProfileTab.SECURITY) {
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Dark Mode / Night Map Preferences Card
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isDarkMode) BrandGoldContainerDark else BrandGreenContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isDarkMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                                    contentDescription = null,
                                                    tint = if (isDarkMode) BrandGold else BrandGreen,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text("Dark Mode & Night Map", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                                Text(
                                                    if (isDarkMode) "Night map styling & dark UI enabled" else "Day map styling & light UI enabled",
                                                    fontSize = 11.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Switch(
                                            checked = isDarkMode,
                                            onCheckedChange = {
                                                EthioSpotRepository.toggleDarkMode()
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = BrandGreen,
                                                uncheckedThumbColor = Color.White,
                                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                                            )
                                        )
                                    }
                                }
                            }

                            // Role Card
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Security, contentDescription = null, tint = BrandGreen)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Backend-Enforced Role Privileges", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = when (user.role) {
                                            "admin" -> "Full system administrator access. Authorized to approve business listings, review claim proofs, merge duplicate records, and inspect pipeline ingestion jobs."
                                            "owner" -> "Verified business owner role. Authorized to manage and edit business profiles, update menus/services, create promo offers, and track owner analytics."
                                            else -> "Community explorer role. Authorized to bookmark spots, write reviews, and submit data corrections."
                                        },
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        color = TextSecondaryLight
                                    )
                                }
                            }

                            // Password Change Action Card
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Account Password", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("Last updated recently", fontSize = 11.5.sp, color = TextSecondaryLight)
                                        }
                                        OutlinedButton(
                                            onClick = { showChangePasswordDialog = true },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Change Password")
                                        }
                                    }
                                }
                            }

                            // Sign Out Button
                            Button(
                                onClick = {
                                    EthioSpotRepository.signOut()
                                    Toast.makeText(context, "Signed out successfully", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign Out of EthioSpot", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
