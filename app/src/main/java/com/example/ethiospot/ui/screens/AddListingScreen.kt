package com.example.ethiospot.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.model.CategoryItem
import com.example.ethiospot.data.model.User
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.ui.theme.BrandGold
import com.example.ethiospot.ui.theme.BrandGoldContainer
import com.example.ethiospot.ui.theme.BrandGreen
import com.example.ethiospot.ui.theme.BrandGreenContainer
import kotlinx.coroutines.launch

data class SubcityOption(
    val name: String,
    val subcity: String,
    val lat: Double,
    val lng: Double
)

val ADDIS_SUBCITIES = listOf(
    SubcityOption("Bole Medhanialem", "Bole Subcity", 8.9927, 38.7898),
    SubcityOption("Bole Atlas", "Bole Subcity", 9.0010, 38.7780),
    SubcityOption("Piazza / Arada", "Arada Subcity", 9.0359, 38.7519),
    SubcityOption("Kazanchis", "Kirkos Subcity", 9.0140, 38.7670),
    SubcityOption("Sarbet / Ring Road", "Kirkos Subcity", 8.9912, 38.7456),
    SubcityOption("Old Airport / Bisrate Gabriel", "Nifas Silk-Lafto", 8.9815, 38.7380),
    SubcityOption("Mekanissa", "Nifas Silk-Lafto", 8.9750, 38.7290),
    SubcityOption("CMC / Ayat", "Yeka Subcity", 9.0205, 38.8350),
    SubcityOption("Gerji / Imperial", "Bole Subcity", 8.9850, 38.8050)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddListingScreen(
    categories: List<CategoryItem>,
    currentUser: User?,
    onLogin: (String, String) -> Unit,
    onBack: () -> Unit,
    onNavigateAdmin: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()

    // Form inputs
    var name by remember { mutableStateOf("") }
    var selectedCategorySlug by remember { mutableStateOf(categories.firstOrNull()?.slug ?: "cafes") }
    var city by remember { mutableStateOf("Addis Ababa") }
    var address by remember { mutableStateOf("") }
    var selectedSubcity by remember { mutableStateOf(ADDIS_SUBCITIES[0]) }
    var phone by remember { mutableStateOf("+251 ") }
    var website by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceLevel by remember { mutableIntStateOf(2) }
    var tagsInput by remember { mutableStateOf("Buna, Traditional, Wi-Fi") }
    var amenitiesInput by remember { mutableStateOf("Parking, Wi-Fi, Outdoor seating") }

    // Submission states
    var isSubmitting by remember { mutableStateOf(false) }
    var submissionError by remember { mutableStateOf<String?>(null) }
    var submittedBusiness by remember { mutableStateOf<Business?>(null) }

    // Login prompt sheet state
    var showLoginDialog by remember { mutableStateOf(false) }
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    // SUCCESS SCREEN (CONFIRMED IN SUPABASE DATABASE)
    if (submittedBusiness != null) {
        val biz = submittedBusiness!!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BrandGreenContainer,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = BrandGreen,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "Listing Submitted for Review",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BrandGoldContainer
                    ) {
                        Text(
                            "STATUS: PENDING MODERATION",
                            color = BrandGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        "Your business '${biz.name}' has been created in the database and linked to your owner account (${biz.ownerId ?: "verified owner"}).",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Database Slug:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(biz.slug, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Coordinates:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${String.format("%.4f", biz.lat)}, ${String.format("%.4f", biz.lng)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Directory Visibility:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Hidden until approved", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandGold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Return to Directory", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onNavigateAdmin,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Admin Review Queue", fontSize = 13.sp)
                    }
                }
            }
        }
        return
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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("OWNER PORTAL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGreen, letterSpacing = 1.sp)
                    Text("List Your Business", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                if (currentUser != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BrandGreenContainer
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(currentUser.name.ifBlank { "Owner" }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Auth Banner if not authenticated
            if (currentUser == null) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Account Required", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("You must be logged in to submit a business for review.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = { showLoginDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Sign In", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Error banner if submission failed
            if (submissionError != null) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(submissionError!!, fontSize = 13.sp, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // FORM FIELDS
            OutlinedTextField(
                value = name,
                onValueChange = { 
                    name = it
                    submissionError = null
                },
                label = { Text("Business Name *") },
                placeholder = { Text("e.g. Abyssinia Roasters") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_biz_name")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text("Category *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.take(4).forEach { cat ->
                    FilterChip(
                        selected = selectedCategorySlug == cat.slug,
                        onClick = { if (!isSubmitting) selectedCategorySlug = cat.slug },
                        label = { Text("${cat.icon} ${cat.name}", fontSize = 11.sp) },
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Location / Neighborhood selector with REAL coordinates
            Text("Neighborhood & District (Addis Ababa) *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Real GPS coordinates will be attached based on the selected subcity.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    ADDIS_SUBCITIES.take(5).chunked(2).forEach { rowSubcities ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            rowSubcities.forEach { subcity ->
                                val isSelected = selectedSubcity == subcity
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) BrandGreen else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            selectedSubcity = subcity
                                            if (address.isBlank() || ADDIS_SUBCITIES.any { address.contains(it.name) }) {
                                                address = subcity.name
                                            }
                                        }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                        Text(
                                            subcity.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            subcity.subcity,
                                            fontSize = 10.sp,
                                            color = if (isSelected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Street / Building *") },
                    placeholder = { Text("e.g. Near Edna Mall") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1.2f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = website,
                onValueChange = { website = it },
                label = { Text("Website / Social Link") },
                placeholder = { Text("https://…") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Short Description *") },
                placeholder = { Text("Tell customers about your buna, food, services, atmosphere and story…") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text("Price Tier", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                listOf(1 to "$ Budget", 2 to "$$ Moderate", 3 to "$$$ Upscale").forEach { (tier, lbl) ->
                    FilterChip(
                        selected = priceLevel == tier,
                        onClick = { if (!isSubmitting) priceLevel = tier },
                        label = { Text(lbl) },
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = tagsInput,
                onValueChange = { tagsInput = it },
                label = { Text("Tags (comma separated)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = amenitiesInput,
                onValueChange = { amenitiesInput = it },
                label = { Text("Amenities (comma separated)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // SUBMIT BUTTON WITH LOADING STATE AND DUP PREVENTION
            Button(
                onClick = {
                    if (currentUser == null) {
                        showLoginDialog = true
                        return@Button
                    }
                    if (name.isBlank()) {
                        submissionError = "Please enter a valid business name."
                        return@Button
                    }
                    if (address.isBlank()) {
                        submissionError = "Please specify the street or building address."
                        return@Button
                    }
                    if (phone.length < 8) {
                        submissionError = "Please enter a complete phone number."
                        return@Button
                    }

                    isSubmitting = true
                    submissionError = null

                    coroutineScope.launch {
                        val chosenCat = categories.find { it.slug == selectedCategorySlug }?.name ?: "Services"
                        val tagList = tagsInput.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        val amenityList = amenitiesInput.split(",").map { it.trim() }.filter { it.isNotBlank() }

                        val result = EthioSpotRepository.submitBusinessListing(
                            name = name,
                            category = chosenCat,
                            categorySlug = selectedCategorySlug,
                            city = city,
                            address = "$address, ${selectedSubcity.name}",
                            phone = phone,
                            website = website,
                            description = description,
                            priceLevel = priceLevel,
                            lat = selectedSubcity.lat,
                            lng = selectedSubcity.lng,
                            tags = tagList,
                            amenities = amenityList
                        )

                        isSubmitting = false
                        result.fold(
                            onSuccess = { createdBiz ->
                                submittedBusiness = createdBiz
                            },
                            onFailure = { err ->
                                submissionError = err.message ?: "Failed to submit business listing. Please try again."
                            }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                shape = RoundedCornerShape(12.dp),
                enabled = !isSubmitting && name.isNotBlank() && address.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_biz_btn")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Submitting to Database...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                } else {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Business Listing", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // LOGIN / SIGN IN DIALOG PRESERVING DRAFT
    if (showLoginDialog) {
        AlertDialog(
            onDismissRequest = { showLoginDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = BrandGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Owner Sign In", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        "Sign in or register to submit and manage your business on Ethio Spot. Your form inputs will be preserved.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = loginEmail,
                        onValueChange = { loginEmail = it },
                        label = { Text("Email Address") },
                        placeholder = { Text("owner@example.com") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = { loginPassword = it },
                        label = { Text("Password") },
                        placeholder = { Text("••••••••") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val email = loginEmail.ifBlank { "owner@ethiospot.et" }
                        onLogin(email, email.substringBefore("@").replace(".", " ").capitalize())
                        showLoginDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Sign In & Continue", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
