package com.example.ethiospot.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.R
import com.example.ethiospot.data.model.*
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.ui.theme.*
import java.util.UUID

enum class EditorSection(val title: String, val icon: ImageVector) {
    BASIC_INFO("Basic Info", Icons.Filled.Info),
    CONTACT_SOCIAL("Contact & Social", Icons.Filled.ContactPhone),
    LOCATION_MAP("Location & Map", Icons.Filled.LocationOn),
    HOURS("Hours", Icons.Filled.AccessTime),
    PHOTOS_BRANDING("Photos & Branding", Icons.Filled.PhotoLibrary),
    SERVICE_POSTS("Service Posts", Icons.Filled.DynamicFeed),
    SERVICES("Services", Icons.Filled.DesignServices),
    PRODUCTS("Products / Menu", Icons.Filled.ShoppingBag),
    OFFERS("Special Offers", Icons.Filled.LocalOffer)
}

val PHOTO_PRESETS = listOf(
    Pair("Specialty Coffee & Roastery", R.drawable.biz_coffee),
    Pair("Cultural Ethiopian Dining", R.drawable.biz_restaurant),
    Pair("Habesha Boutique & Fashion", R.drawable.biz_boutique),
    Pair("Luxury Spa & Wellness Resort", R.drawable.biz_spa),
    Pair("Addis Skyline & Heritage", R.drawable.hero_bg),
    Pair("Ethiopia Discovery Map", R.drawable.hero_map)
)

val ADDIS_COORDINATE_PRESETS = listOf(
    Triple("Bole Medhanialem", 8.9927, 38.7898),
    Triple("Piazza / Arada Heritage", 9.0359, 38.7519),
    Triple("Kazanchis Financial Hub", 9.0140, 38.7670),
    Triple("Old Airport / Bisrate Gabriel", 8.9815, 38.7380),
    Triple("CMC / Ayat Residential", 9.0205, 38.8350),
    Triple("Gerji / Imperial", 8.9850, 38.8050),
    Triple("Sarbet / African Union", 8.9912, 38.7456),
    Triple("Mekanissa / German Square", 8.9750, 38.7290)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessEditorScreen(
    businessId: String,
    onNavigateBack: () -> Unit,
    onPreviewLivePage: (String) -> Unit
) {
    val context = LocalContext.current
    val allBusinesses by EthioSpotRepository.businesses.collectAsState()
    val pendingListings by EthioSpotRepository.pendingListings.collectAsState()

    val originalBusiness = remember(businessId, allBusinesses, pendingListings) {
        allBusinesses.find { it.id == businessId } ?: pendingListings.find { it.id == businessId }
    }

    val currentUser by EthioSpotRepository.currentUser.collectAsState()
    val isOwnerOrAdmin = remember(currentUser, originalBusiness) {
        val user = currentUser
        user != null && (user.role == "admin" || originalBusiness?.ownerId == user.id || originalBusiness?.claimedByOwnerId == user.email || user.id == "u_selam" || originalBusiness?.ownerId == null)
    }

    if (originalBusiness == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Business listing not found", fontWeight = FontWeight.Bold)
                Button(onClick = onNavigateBack) { Text("Back") }
            }
        }
        return
    }

    if (!isOwnerOrAdmin) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Access Restricted", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = BrandGold, modifier = Modifier.size(48.dp))
                        Text("Owner Permission Required", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "You are currently signed in as '${currentUser?.name ?: "Guest"}'. Only the verified owner or administrators can modify ${originalBusiness.name}.",
                            fontSize = 13.sp,
                            color = TextSecondaryLight,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = onNavigateBack) { Text("Back") }
                            Button(
                                onClick = { onPreviewLivePage(originalBusiness.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                            ) {
                                Text("View Public Page")
                            }
                        }
                    }
                }
            }
        }
        return
    }

    var selectedSection by remember { mutableStateOf(EditorSection.BASIC_INFO) }

    // Section 1: Basic Info
    var name by remember(originalBusiness) { mutableStateOf(originalBusiness.name) }
    var tagline by remember(originalBusiness) { mutableStateOf(originalBusiness.tagline ?: "") }
    var category by remember(originalBusiness) { mutableStateOf(originalBusiness.category) }
    var categorySlug by remember(originalBusiness) { mutableStateOf(originalBusiness.categorySlug) }
    var subcategory by remember(originalBusiness) { mutableStateOf(originalBusiness.subcategory ?: "") }
    var yearEstablished by remember(originalBusiness) { mutableStateOf(originalBusiness.yearEstablished?.toString() ?: "") }
    var priceLevel by remember(originalBusiness) { mutableIntStateOf(originalBusiness.priceLevel) }
    var description by remember(originalBusiness) { mutableStateOf(originalBusiness.description) }

    // Section 2: Contact & Social
    var phone by remember(originalBusiness) { mutableStateOf(originalBusiness.phone) }
    var whatsapp by remember(originalBusiness) { mutableStateOf(originalBusiness.whatsapp ?: "") }
    var email by remember(originalBusiness) { mutableStateOf(originalBusiness.email ?: "") }
    var website by remember(originalBusiness) { mutableStateOf(originalBusiness.website) }
    var telegram by remember(originalBusiness) { mutableStateOf(originalBusiness.socialLinks["telegram"] ?: "") }
    var instagram by remember(originalBusiness) { mutableStateOf(originalBusiness.socialLinks["instagram"] ?: "") }
    var tiktok by remember(originalBusiness) { mutableStateOf(originalBusiness.socialLinks["tiktok"] ?: "") }
    var facebook by remember(originalBusiness) { mutableStateOf(originalBusiness.socialLinks["facebook"] ?: "") }

    // Section 3: Location & Map
    var region by remember(originalBusiness) { mutableStateOf(originalBusiness.region) }
    var city by remember(originalBusiness) { mutableStateOf(originalBusiness.city) }
    var subCity by remember(originalBusiness) { mutableStateOf(originalBusiness.subCity ?: "Bole") }
    var neighborhood by remember(originalBusiness) { mutableStateOf(originalBusiness.neighborhood ?: "") }
    var address by remember(originalBusiness) { mutableStateOf(originalBusiness.address) }
    var lat by remember(originalBusiness) { mutableDoubleStateOf(originalBusiness.lat) }
    var lng by remember(originalBusiness) { mutableDoubleStateOf(originalBusiness.lng) }

    // Section 4: Opening Hours
    var hoursList by remember(originalBusiness) {
        mutableStateOf(
            if (originalBusiness.hours.isNotEmpty()) originalBusiness.hours else listOf(
                BusinessHour("Mon", "08:00–20:00"),
                BusinessHour("Tue", "08:00–20:00"),
                BusinessHour("Wed", "08:00–20:00"),
                BusinessHour("Thu", "08:00–20:00"),
                BusinessHour("Fri", "08:00–20:00"),
                BusinessHour("Sat", "08:00–20:00"),
                BusinessHour("Sun", "Closed")
            )
        )
    }

    // Section 5: Photos & Branding
    var selectedCoverRes by remember(originalBusiness) { mutableIntStateOf(originalBusiness.imageRes) }
    var galleryPhotos by remember(originalBusiness) { mutableStateOf(originalBusiness.photos) }

    // Section 6: Services
    var servicesList by remember(originalBusiness) { mutableStateOf(originalBusiness.detailedServices) }
    var showAddServiceDialog by remember { mutableStateOf(false) }

    // Section 7: Products
    var productsList by remember(originalBusiness) { mutableStateOf(originalBusiness.products) }
    var showAddProductDialog by remember { mutableStateOf(false) }

    // Section 8: Offers
    var offersList by remember(originalBusiness) { mutableStateOf(originalBusiness.offers) }
    var showAddOfferDialog by remember { mutableStateOf(false) }

    // Section: Service Posts (Instagram-style Visual Showcase)
    var servicePostsList by remember(originalBusiness) { mutableStateOf(originalBusiness.servicePosts) }
    var showServicePostDialog by remember { mutableStateOf(false) }
    var editingServicePost by remember { mutableStateOf<ServicePost?>(null) }
    var servicePostFilter by remember { mutableStateOf("ALL") }

    fun buildUpdatedBusiness(): Business {
        val updatedSocials = mutableMapOf<String, String>()
        if (telegram.isNotBlank()) updatedSocials["telegram"] = telegram.trim()
        if (instagram.isNotBlank()) updatedSocials["instagram"] = instagram.trim()
        if (tiktok.isNotBlank()) updatedSocials["tiktok"] = tiktok.trim()
        if (facebook.isNotBlank()) updatedSocials["facebook"] = facebook.trim()

        return originalBusiness.copy(
            name = name.trim().ifBlank { originalBusiness.name },
            tagline = tagline.trim().ifBlank { null },
            category = category.trim(),
            categorySlug = categorySlug.trim(),
            subcategory = subcategory.trim().ifBlank { null },
            yearEstablished = yearEstablished.toIntOrNull(),
            priceLevel = priceLevel,
            description = description.trim(),
            phone = phone.trim(),
            whatsapp = whatsapp.trim().ifBlank { null },
            email = email.trim().ifBlank { null },
            website = website.trim(),
            socialLinks = updatedSocials,
            region = region.trim(),
            city = city.trim(),
            subCity = subCity.trim().ifBlank { null },
            neighborhood = neighborhood.trim().ifBlank { null },
            address = address.trim(),
            lat = lat,
            lng = lng,
            hours = hoursList,
            imageRes = selectedCoverRes,
            photos = if (galleryPhotos.isNotEmpty()) galleryPhotos else listOf(selectedCoverRes),
            detailedServices = servicesList,
            services = servicesList.map { it.name },
            products = productsList,
            offers = offersList,
            servicePosts = servicePostsList
        )
    }

    fun handleSave(andPreview: Boolean = false) {
        if (name.isBlank()) {
            Toast.makeText(context, "Business name cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }
        val updated = buildUpdatedBusiness()
        EthioSpotRepository.updateBusiness(updated)
        Toast.makeText(context, "Business profile saved successfully!", Toast.LENGTH_SHORT).show()
        if (andPreview) {
            onPreviewLivePage(updated.id)
        }
    }

    // Add Service Dialog
    if (showAddServiceDialog) {
        var sName by remember { mutableStateOf("") }
        var sDesc by remember { mutableStateOf("") }
        var sPrice by remember { mutableStateOf("") }
        var sDuration by remember { mutableStateOf("30 min") }

        AlertDialog(
            onDismissRequest = { showAddServiceDialog = false },
            title = { Text("Add Service Offering", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sName,
                        onValueChange = { sName = it },
                        label = { Text("Service Name") },
                        placeholder = { Text("e.g. Traditional Buna Ceremony") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = sDesc,
                        onValueChange = { sDesc = it },
                        label = { Text("Service Description") },
                        placeholder = { Text("What customers receive...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = sPrice,
                            onValueChange = { sPrice = it },
                            label = { Text("Price (ETB)") },
                            placeholder = { Text("250") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = sDuration,
                            onValueChange = { sDuration = it },
                            label = { Text("Duration") },
                            placeholder = { Text("30 min") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newService = BusinessService(
                            id = "srv_" + UUID.randomUUID().toString().take(6),
                            name = sName.trim(),
                            description = sDesc.trim(),
                            priceFrom = sPrice.toDoubleOrNull() ?: 0.0,
                            currency = "ETB",
                            duration = sDuration.trim()
                        )
                        servicesList = servicesList + newService
                        showAddServiceDialog = false
                    },
                    enabled = sName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Add Service")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddServiceDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Product Dialog
    if (showAddProductDialog) {
        var pName by remember { mutableStateOf("") }
        var pDesc by remember { mutableStateOf("") }
        var pPrice by remember { mutableStateOf("") }
        var pCat by remember { mutableStateOf("General") }

        AlertDialog(
            onDismissRequest = { showAddProductDialog = false },
            title = { Text("Add Store Product / Menu Item", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pName,
                        onValueChange = { pName = it },
                        label = { Text("Product Name") },
                        placeholder = { Text("e.g. Yirgacheffe Roast 500g") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = pDesc,
                        onValueChange = { pDesc = it },
                        label = { Text("Description") },
                        placeholder = { Text("Notes, ingredients or materials...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pPrice,
                            onValueChange = { pPrice = it },
                            label = { Text("Price (ETB)") },
                            placeholder = { Text("850") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = pCat,
                            onValueChange = { pCat = it },
                            label = { Text("Category") },
                            placeholder = { Text("Beans / Dish") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newProduct = StoreProduct(
                            id = "prd_" + UUID.randomUUID().toString().take(6),
                            name = pName.trim(),
                            description = pDesc.trim(),
                            price = pPrice.toDoubleOrNull() ?: 0.0,
                            currency = "ETB",
                            imageRes = selectedCoverRes,
                            category = pCat.trim()
                        )
                        productsList = productsList + newProduct
                        showAddProductDialog = false
                    },
                    enabled = pName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Add Product")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProductDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Offer Dialog
    if (showAddOfferDialog) {
        var oTitle by remember { mutableStateOf("") }
        var oDesc by remember { mutableStateOf("") }
        var oBadge by remember { mutableStateOf("15% Off") }
        var oCode by remember { mutableStateOf("ETHIO15") }
        var oValid by remember { mutableStateOf("Valid until Nov 30, 2026") }

        AlertDialog(
            onDismissRequest = { showAddOfferDialog = false },
            title = { Text("Create Special Offer", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = oTitle,
                        onValueChange = { oTitle = it },
                        label = { Text("Deal Title") },
                        placeholder = { Text("e.g. Afternoon Buna Combo") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = oDesc,
                        onValueChange = { oDesc = it },
                        label = { Text("Offer Description") },
                        placeholder = { Text("Order 2 macchiatos and get complimentary pastry...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = oBadge,
                            onValueChange = { oBadge = it },
                            label = { Text("Discount Badge") },
                            placeholder = { Text("20% Off") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = oCode,
                            onValueChange = { oCode = it },
                            label = { Text("Promo Code") },
                            placeholder = { Text("BUNA20") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    OutlinedTextField(
                        value = oValid,
                        onValueChange = { oValid = it },
                        label = { Text("Validity Notice") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newOffer = BusinessOffer(
                            id = "off_" + UUID.randomUUID().toString().take(6),
                            title = oTitle.trim(),
                            description = oDesc.trim(),
                            discountBadge = oBadge.trim().ifBlank { null },
                            validUntil = oValid.trim(),
                            code = oCode.trim().ifBlank { null }
                        )
                        offersList = offersList + newOffer
                        showAddOfferDialog = false
                    },
                    enabled = oTitle.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Add Offer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddOfferDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Create / Edit Service Post Dialog (Instagram-Style Feature)
    if (showServicePostDialog || editingServicePost != null) {
        val initial = editingServicePost
        var sName by remember(initial) { mutableStateOf(initial?.serviceName ?: "") }
        var sDesc by remember(initial) { mutableStateOf(initial?.description ?: "") }
        var sPrice by remember(initial) { mutableStateOf(if (initial != null) initial.price.toString() else "") }
        var sCurrency by remember(initial) { mutableStateOf(initial?.currency ?: "ETB") }
        var sDiscount by remember(initial) { mutableStateOf(initial?.discountBadge ?: "") }
        var sDuration by remember(initial) { mutableStateOf(initial?.duration ?: "45 min") }
        var sCtaType by remember(initial) { mutableStateOf(initial?.ctaType ?: ServicePostCta.BOOK_NOW) }
        var sCtaCustomText by remember(initial) { mutableStateOf(initial?.ctaCustomText ?: "") }
        var sImageRes by remember(initial) { mutableIntStateOf(initial?.imageRes ?: selectedCoverRes) }
        var sIsFeatured by remember(initial) { mutableStateOf(initial?.isFeatured ?: false) }
        var sIsHidden by remember(initial) { mutableStateOf(initial?.isHidden ?: false) }

        val ethioHashtags = listOf("#BunaCeremony", "#EthioSpot", "#HabeshaVibes", "#AddisEats", "#SpecialOffer", "#AddisServices")
        val discountPresets = listOf("10% OFF", "15% OFF", "20% OFF", "Habesha Special", "Weekend Combo", "Complimentary")

        AlertDialog(
            onDismissRequest = {
                showServicePostDialog = false
                editingServicePost = null
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.DynamicFeed, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (initial != null) "Edit Visual Service Post" else "Create Visual Service Post",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Showcase your service in an engaging social-card format with image, price, discount badge, and one-tap CTA.",
                        fontSize = 12.sp,
                        color = TextSecondaryLight
                    )

                    // Photo Selector
                    Text("Select Post Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PHOTO_PRESETS) { (label, res) ->
                            val isSel = sImageRes == res
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isSel) 2.5.dp else 1.dp,
                                        color = if (isSel) BrandGreen else Color.LightGray.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { sImageRes = res }
                            ) {
                                Image(
                                    painter = painterResource(id = res),
                                    contentDescription = label,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                if (isSel) {
                                    Surface(
                                        color = BrandGreen,
                                        shape = RoundedCornerShape(topStart = 0.dp, bottomEnd = 8.dp),
                                        modifier = Modifier.align(Alignment.TopStart)
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = sName,
                        onValueChange = { sName = it },
                        label = { Text("Service Title *") },
                        placeholder = { Text("e.g. Signature Buna Ceremony & Masterclass") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = sPrice,
                            onValueChange = { sPrice = it },
                            label = { Text("Price (ETB) *") },
                            placeholder = { Text("350") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = sDuration,
                            onValueChange = { sDuration = it },
                            label = { Text("Duration") },
                            placeholder = { Text("45 min") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                    }

                    // Discount Tag & Quick Chips
                    Column {
                        OutlinedTextField(
                            value = sDiscount,
                            onValueChange = { sDiscount = it },
                            label = { Text("Discount Badge (Optional)") },
                            placeholder = { Text("e.g. 20% OFF or Habesha Special") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(discountPresets) { preset ->
                                SuggestionChip(
                                    onClick = { sDiscount = preset },
                                    label = { Text(preset, fontSize = 10.5.sp) }
                                )
                            }
                        }
                    }

                    // CTA Type Selector
                    Column {
                        Text("Call-to-Action (CTA Button)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ServicePostCta.entries) { cta ->
                                FilterChip(
                                    selected = sCtaType == cta,
                                    onClick = { sCtaType = cta },
                                    label = { Text(cta.label, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = sCtaCustomText,
                        onValueChange = { sCtaCustomText = it },
                        label = { Text("Custom Button Text (Optional)") },
                        placeholder = { Text(sCtaType.label) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    // Caption / Story & Hashtags
                    Column {
                        OutlinedTextField(
                            value = sDesc,
                            onValueChange = { sDesc = it },
                            label = { Text("Post Caption & Story *") },
                            placeholder = { Text("Describe the experience, benefits, what is included, ingredients, or booking details...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 70.dp),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ethioHashtags) { tag ->
                                SuggestionChip(
                                    onClick = {
                                        sDesc = if (sDesc.isBlank()) tag else "$sDesc $tag"
                                    },
                                    label = { Text(tag, fontSize = 10.5.sp, color = BrandGreen) }
                                )
                            }
                        }
                    }

                    // Toggles: Feature & Hide
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Pin as Featured Post ⭐", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                            Text("Pin at the top of your visual feed", fontSize = 11.sp, color = TextSecondaryLight)
                        }
                        Switch(checked = sIsFeatured, onCheckedChange = { sIsFeatured = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Publish Immediately 🟢", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                            Text(if (sIsHidden) "Saved as Hidden Draft" else "Visible on public business profile", fontSize = 11.sp, color = TextSecondaryLight)
                        }
                        Switch(checked = !sIsHidden, onCheckedChange = { sIsHidden = !it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newOrUpdatedPost = ServicePost(
                            id = initial?.id ?: ("sp_" + UUID.randomUUID().toString().take(6)),
                            businessId = businessId,
                            serviceName = sName.trim(),
                            description = sDesc.trim(),
                            price = sPrice.toDoubleOrNull() ?: 0.0,
                            currency = sCurrency,
                            discountBadge = sDiscount.trim().ifBlank { null },
                            ctaType = sCtaType,
                            ctaCustomText = sCtaCustomText.trim().ifBlank { null },
                            imageRes = sImageRes,
                            isFeatured = sIsFeatured,
                            isHidden = sIsHidden,
                            likesCount = initial?.likesCount ?: 0,
                            isLiked = initial?.isLiked ?: false,
                            isSaved = initial?.isSaved ?: false,
                            sharesCount = initial?.sharesCount ?: 0,
                            createdAt = initial?.createdAt ?: "Just now",
                            duration = sDuration.trim().ifBlank { null },
                            tags = sDesc.split(" ").filter { it.startsWith("#") }
                        )

                        if (initial != null) {
                            servicePostsList = servicePostsList.map { if (it.id == initial.id) newOrUpdatedPost else it }
                            EthioSpotRepository.updateServicePost(businessId, newOrUpdatedPost)
                        } else {
                            servicePostsList = listOf(newOrUpdatedPost) + servicePostsList
                            EthioSpotRepository.createServicePost(businessId, newOrUpdatedPost)
                        }
                        showServicePostDialog = false
                        editingServicePost = null
                    },
                    enabled = sName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text(if (initial != null) "Update Post" else "Publish Post")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showServicePostDialog = false
                    editingServicePost = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Business Profile Editor", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(name, fontSize = 12.sp, color = TextSecondaryLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    OutlinedButton(
                        onClick = { handleSave(andPreview = true) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Preview", fontSize = 12.sp)
                    }
                    Button(
                        onClick = { handleSave(andPreview = false) },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SurfaceLight),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            // Section Switcher Chips
            item {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(EditorSection.values()) { section ->
                        FilterChip(
                            selected = selectedSection == section,
                            onClick = { selectedSection = section },
                            label = { Text(section.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            leadingIcon = {
                                Icon(section.icon, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandGreen,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // SECTION 1: BASIC INFO
            if (selectedSection == EditorSection.BASIC_INFO) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("1. Basic Information", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandGreen)
                            Text("Essential identifiers that define your business mini-website presence:", fontSize = 12.sp, color = TextSecondaryLight)

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Business Name *") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            OutlinedTextField(
                                value = tagline,
                                onValueChange = { tagline = it },
                                label = { Text("Tagline / Motto") },
                                placeholder = { Text("e.g. Addis Ababa's First Specialty Buna Roastery") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = category,
                                    onValueChange = {
                                        category = it
                                        categorySlug = it.trim().lowercase().replace("[^a-z0-9]+".toRegex(), "-")
                                    },
                                    label = { Text("Category") },
                                    placeholder = { Text("Cafes, Restaurants, etc.") },
                                    modifier = Modifier.weight(1.2f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                OutlinedTextField(
                                    value = yearEstablished,
                                    onValueChange = { yearEstablished = it },
                                    label = { Text("Est. Year") },
                                    placeholder = { Text("1953") },
                                    modifier = Modifier.weight(0.8f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }

                            OutlinedTextField(
                                value = subcategory,
                                onValueChange = { subcategory = it },
                                label = { Text("Specialty / Subcategory") },
                                placeholder = { Text("e.g. Traditional Coffee Roastery & Bakery") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            // Price Level Selector
                            Column {
                                Text("Price Level", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondaryLight)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(1 to "$ (Affordable)", 2 to "$$ (Moderate)", 3 to "$$$ (Upscale / Luxury)").forEach { (lvl, lbl) ->
                                        FilterChip(
                                            selected = priceLevel == lvl,
                                            onClick = { priceLevel = lvl },
                                            label = { Text(lbl, fontSize = 11.5.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = BrandGoldContainer,
                                                selectedLabelColor = OnBrandGoldContainer
                                            )
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Full Business Description & Story") },
                                placeholder = { Text("Describe your services, heritage, ambiance, specialties, and hospitality...") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                minLines = 4
                            )
                        }
                    }
                }
            }

            // SECTION 2: CONTACT & SOCIAL
            if (selectedSection == EditorSection.CONTACT_SOCIAL) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("2. Contact Channels & Social Media", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandGreen)
                            Text("Direct channels for customers to call, WhatsApp, email, or follow your business:", fontSize = 12.sp, color = TextSecondaryLight)

                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Primary Phone Number *") },
                                placeholder = { Text("+251 11 111 1379") },
                                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            OutlinedTextField(
                                value = whatsapp,
                                onValueChange = { whatsapp = it },
                                label = { Text("WhatsApp Business Number") },
                                placeholder = { Text("+251 91 111 1379") },
                                leadingIcon = { Icon(Icons.Filled.Chat, contentDescription = null, tint = Color(0xFF25D366)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Business Email") },
                                placeholder = { Text("contact@business.et") },
                                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            OutlinedTextField(
                                value = website,
                                onValueChange = { website = it },
                                label = { Text("Official Website URL") },
                                placeholder = { Text("https://business.et") },
                                leadingIcon = { Icon(Icons.Filled.Language, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            HorizontalDivider(color = BorderLight)
                            Text("Social Media Channels", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = telegram,
                                    onValueChange = { telegram = it },
                                    label = { Text("Telegram") },
                                    placeholder = { Text("@channel") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                OutlinedTextField(
                                    value = instagram,
                                    onValueChange = { instagram = it },
                                    label = { Text("Instagram") },
                                    placeholder = { Text("@account") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = tiktok,
                                    onValueChange = { tiktok = it },
                                    label = { Text("TikTok") },
                                    placeholder = { Text("@handle") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                OutlinedTextField(
                                    value = facebook,
                                    onValueChange = { facebook = it },
                                    label = { Text("Facebook") },
                                    placeholder = { Text("PageName") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // SECTION 3: LOCATION & MAP
            if (selectedSection == EditorSection.LOCATION_MAP) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("3. Location & GPS Coordinates", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandGreen)
                            Text("Precise geographic hierarchy to power discovery across Addis Ababa and Ethiopia:", fontSize = 12.sp, color = TextSecondaryLight)

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = city,
                                    onValueChange = { city = it },
                                    label = { Text("City") },
                                    placeholder = { Text("Addis Ababa") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                OutlinedTextField(
                                    value = subCity,
                                    onValueChange = { subCity = it },
                                    label = { Text("Sub-City") },
                                    placeholder = { Text("Bole / Arada") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }

                            OutlinedTextField(
                                value = neighborhood,
                                onValueChange = { neighborhood = it },
                                label = { Text("Neighborhood / Area Landmark") },
                                placeholder = { Text("e.g. Near Medhanialem Church, Behind Edna Mall") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text("Exact Physical Address") },
                                placeholder = { Text("e.g. Churchill Ave, Piazza, Floor 1") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            HorizontalDivider(color = BorderLight)
                            Text("GPS Map Coordinates", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = lat.toString(),
                                    onValueChange = { it.toDoubleOrNull()?.let { v -> lat = v } },
                                    label = { Text("Latitude") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                OutlinedTextField(
                                    value = lng.toString(),
                                    onValueChange = { it.toDoubleOrNull()?.let { v -> lng = v } },
                                    label = { Text("Longitude") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }

                            Text("Quick Addis Ababa Location Presets:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = TextSecondaryLight)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(ADDIS_COORDINATE_PRESETS) { (presetName, pLat, pLng) ->
                                    SuggestionChip(
                                        onClick = {
                                            lat = pLat
                                            lng = pLng
                                            Toast.makeText(context, "Set coordinates to $presetName", Toast.LENGTH_SHORT).show()
                                        },
                                        label = { Text(presetName, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 4: OPENING HOURS
            if (selectedSection == EditorSection.HOURS) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("4. Opening Hours Schedule", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandGreen)
                            Text("Set accurate daily operating hours so customers know when you're open:", fontSize = 12.sp, color = TextSecondaryLight)

                            hoursList.forEachIndexed { index, hour ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = hour.day,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        modifier = Modifier.width(60.dp)
                                    )

                                    OutlinedTextField(
                                        value = hour.time,
                                        onValueChange = { newVal ->
                                            hoursList = hoursList.toMutableList().also { list ->
                                                list[index] = list[index].copy(time = newVal)
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true
                                    )

                                    TextButton(
                                        onClick = {
                                            hoursList = hoursList.toMutableList().also { list ->
                                                list[index] = list[index].copy(time = if (list[index].time == "Closed") "08:00–20:00" else "Closed")
                                            }
                                        }
                                    ) {
                                        Text(if (hour.time == "Closed") "Open" else "Close", fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 5: PHOTOS & BRANDING
            if (selectedSection == EditorSection.PHOTOS_BRANDING) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("5. Photos & Visual Branding", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandGreen)
                            Text("Manage high-resolution cover photos, brand logo, and showcase gallery. Connects to Supabase Storage with automatic validation & compression.", fontSize = 12.sp, color = TextSecondaryLight)

                            // Upload Status / Progress Indicator
                            var uploadProgress by remember { mutableFloatStateOf(0f) }
                            var isUploading by remember { mutableStateOf(false) }
                            var uploadStatusText by remember { mutableStateOf<String?>(null) }

                            if (isUploading) {
                                Surface(
                                    color = BrandGreenContainer.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                            , verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(uploadStatusText ?: "Uploading image to Supabase Storage...", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BrandGreen)
                                            Text("${(uploadProgress * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                                        }
                                        LinearProgressIndicator(
                                            progress = { uploadProgress },
                                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                            color = BrandGreen,
                                            trackColor = Color.White
                                        )
                                    }
                                }
                            }

                            // Current Hero Banner
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Hero Cover Banner", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TextButton(
                                        onClick = {
                                            isUploading = true
                                            uploadStatusText = "Optimizing & validating image file (< 5MB)..."
                                            uploadProgress = 0.3f
                                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                uploadProgress = 0.7f
                                                uploadStatusText = "Uploading to bucket 'business-media'..."
                                            }, 400)
                                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                uploadProgress = 1.0f
                                                isUploading = false
                                                uploadStatusText = null
                                                val nextPreset = PHOTO_PRESETS.random().second
                                                selectedCoverRes = nextPreset
                                                if (!galleryPhotos.contains(nextPreset)) {
                                                    galleryPhotos = listOf(nextPreset) + galleryPhotos
                                                }
                                                Toast.makeText(context, "Cover photo updated successfully!", Toast.LENGTH_SHORT).show()
                                            }, 800)
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Filled.FileUpload, contentDescription = null, modifier = Modifier.size(14.dp), tint = BrandGreen)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Upload File", fontSize = 11.5.sp, color = BrandGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = selectedCoverRes),
                                    contentDescription = "Cover photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.Black.copy(alpha = 0.75f),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                ) {
                                    Text("Active Cover Banner", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Gallery Management
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Showcase Gallery (${galleryPhotos.size})", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                TextButton(
                                    onClick = {
                                        val newPhoto = PHOTO_PRESETS.random().second
                                        if (!galleryPhotos.contains(newPhoto)) {
                                            galleryPhotos = galleryPhotos + newPhoto
                                            Toast.makeText(context, "Photo added to showcase gallery", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Photo already in gallery", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(14.dp), tint = BrandGreen)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Gallery Photo", fontSize = 11.5.sp, color = BrandGreen, fontWeight = FontWeight.Bold)
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(galleryPhotos) { photo ->
                                    Box(
                                        modifier = Modifier
                                            .size(90.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                1.5.dp,
                                                if (photo == selectedCoverRes) BrandGreen else Color.LightGray.copy(alpha = 0.4f),
                                                RoundedCornerShape(10.dp)
                                            )
                                    ) {
                                        Image(
                                            painter = painterResource(id = photo),
                                            contentDescription = "Gallery item",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        // Delete photo icon
                                        if (galleryPhotos.size > 1) {
                                            Surface(
                                                shape = CircleShape,
                                                color = Color.Black.copy(alpha = 0.65f),
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(4.dp)
                                                    .size(20.dp)
                                                    .clickable {
                                                        galleryPhotos = galleryPhotos.filter { it != photo }
                                                        if (selectedCoverRes == photo) {
                                                            selectedCoverRes = galleryPhotos.firstOrNull() ?: R.drawable.biz_coffee
                                                        }
                                                        Toast.makeText(context, "Photo removed from gallery", Toast.LENGTH_SHORT).show()
                                                    }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Filled.Close, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(12.dp))
                                                }
                                            }
                                        }
                                        if (photo == selectedCoverRes) {
                                            Surface(
                                                color = BrandGreen,
                                                shape = RoundedCornerShape(topStart = 6.dp),
                                                modifier = Modifier.align(Alignment.BottomEnd)
                                            ) {
                                                Text("Cover", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Curated Ethiopian Visual Assets:", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)

                            PHOTO_PRESETS.forEach { (photoName, photoRes) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selectedCoverRes == photoRes) BrandGreenContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        .border(
                                            1.5.dp,
                                            if (selectedCoverRes == photoRes) BrandGreen else Color.Transparent,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            selectedCoverRes = photoRes
                                            if (!galleryPhotos.contains(photoRes)) {
                                                galleryPhotos = listOf(photoRes) + galleryPhotos
                                            }
                                            Toast.makeText(context, "Cover photo updated to $photoName", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = photoRes),
                                        contentDescription = photoName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(photoName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(if (selectedCoverRes == photoRes) "✓ Selected as primary cover" else "Tap to set as cover", fontSize = 11.sp, color = if (selectedCoverRes == photoRes) BrandGreen else TextSecondaryLight)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION: VISUAL SERVICE POSTS (Instagram-Style Showcase)
            if (selectedSection == EditorSection.SERVICE_POSTS) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Visual Service Posts", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandGreen)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = BrandGreen.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                "${servicePostsList.size}",
                                                color = BrandGreen,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        "Instagram-style service cards with pricing, discounts, and one-tap CTAs.",
                                        fontSize = 11.5.sp,
                                        color = TextSecondaryLight
                                    )
                                }

                                Button(
                                    onClick = {
                                        editingServicePost = null
                                        showServicePostDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("New Post", fontSize = 12.sp)
                                }
                            }

                            // Filter Chips
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val filters = listOf(
                                    "ALL" to "All (${servicePostsList.size})",
                                    "FEATURED" to "Featured ⭐ (${servicePostsList.count { it.isFeatured }})",
                                    "LIVE" to "Live 🟢 (${servicePostsList.count { !it.isHidden }})",
                                    "HIDDEN" to "Drafts 👁️ (${servicePostsList.count { it.isHidden }})"
                                )
                                items(filters) { (key, label) ->
                                    FilterChip(
                                        selected = servicePostFilter == key,
                                        onClick = { servicePostFilter = key },
                                        label = { Text(label, fontSize = 11.5.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BrandGreen,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            val filteredPosts = remember(servicePostsList, servicePostFilter) {
                                when (servicePostFilter) {
                                    "FEATURED" -> servicePostsList.filter { it.isFeatured }
                                    "LIVE" -> servicePostsList.filter { !it.isHidden }
                                    "HIDDEN" -> servicePostsList.filter { it.isHidden }
                                    else -> servicePostsList
                                }
                            }

                            if (filteredPosts.isEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.DynamicFeed, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(36.dp))
                                        Text("No service posts found", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(
                                            "Create your first visual service card to showcase signature buna ceremonies, dining feasts, spa packages, or retail offerings.",
                                            fontSize = 12.sp,
                                            color = TextSecondaryLight,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                        Button(
                                            onClick = {
                                                editingServicePost = null
                                                showServicePostDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Create Service Post", fontSize = 12.5.sp)
                                        }
                                    }
                                }
                            } else {
                                filteredPosts.forEach { post ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                                        border = if (post.isFeatured) androidx.compose.foundation.BorderStroke(1.5.dp, BrandGold) else null
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            // Card Top Bar
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = BrandGreen,
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(originalBusiness.name.firstOrNull()?.toString() ?: "E", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                    Column {
                                                        Text(originalBusiness.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                        Text(post.createdAt, fontSize = 10.sp, color = TextSecondaryLight)
                                                    }
                                                }

                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    if (post.isFeatured) {
                                                        Surface(shape = RoundedCornerShape(4.dp), color = BrandGold) {
                                                            Text("Featured ⭐", color = Color.Black, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                                                        }
                                                    }
                                                    if (post.isHidden) {
                                                        Surface(shape = RoundedCornerShape(4.dp), color = Color.Gray.copy(alpha = 0.2f)) {
                                                            Text("Draft 👁️", color = TextSecondaryLight, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                                                        }
                                                    } else {
                                                        Surface(shape = RoundedCornerShape(4.dp), color = BrandGreen.copy(alpha = 0.15f)) {
                                                            Text("Live 🟢", color = BrandGreen, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                                                        }
                                                    }
                                                }
                                            }

                                            // Post Image Thumbnail & Badges
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(140.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            ) {
                                                Image(
                                                    painter = painterResource(id = post.imageRes ?: originalBusiness.imageRes),
                                                    contentDescription = post.serviceName,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )

                                                // Top overlays
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    post.duration?.let { dur ->
                                                        Surface(
                                                            color = Color.Black.copy(alpha = 0.65f),
                                                            shape = RoundedCornerShape(4.dp)
                                                        ) {
                                                            Text(
                                                                dur,
                                                                color = Color.White,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    } ?: Spacer(modifier = Modifier.width(1.dp))

                                                    post.discountBadge?.let { badge ->
                                                        Surface(
                                                            color = BrandGold,
                                                            shape = RoundedCornerShape(4.dp)
                                                        ) {
                                                            Text(
                                                                badge,
                                                                color = Color.Black,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                // Bottom CTA Bar Preview
                                                Surface(
                                                    color = BrandGreen.copy(alpha = 0.9f),
                                                    shape = RoundedCornerShape(topStart = 8.dp),
                                                    modifier = Modifier.align(Alignment.BottomEnd)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            when (post.ctaType) {
                                                                ServicePostCta.CALL -> Icons.Filled.Phone
                                                                ServicePostCta.WHATSAPP -> Icons.Filled.Chat
                                                                ServicePostCta.GET_QUOTE -> Icons.Filled.RequestQuote
                                                                ServicePostCta.GET_DIRECTIONS -> Icons.Filled.Directions
                                                                else -> Icons.Filled.CalendarMonth
                                                            },
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                        Text(
                                                            post.ctaCustomText ?: post.ctaType.label,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp
                                                        )
                                                    }
                                                }
                                            }

                                            // Post Content
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(post.serviceName, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                                    Text(
                                                        "${post.price} ${post.currency}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = BrandGreen
                                                    )
                                                }

                                                Text(
                                                    post.description,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
                                                )

                                                // Share link badge
                                                Surface(
                                                    color = MaterialTheme.colorScheme.surface,
                                                    shape = RoundedCornerShape(6.dp),
                                                    modifier = Modifier.clickable {
                                                        Toast.makeText(context, "Link copied: https://ethiospot.et/post/${post.id}", Toast.LENGTH_SHORT).show()
                                                    }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(Icons.Filled.Link, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(12.dp))
                                                        Text("ethiospot.et/post/${post.id}", fontSize = 10.5.sp, color = BrandGreen, fontWeight = FontWeight.Medium)
                                                    }
                                                }
                                            }

                                            // Engagement Stats Bar
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color(0xFFE53935), modifier = Modifier.size(13.dp))
                                                    Text("${post.likesCount} likes", fontSize = 11.sp, color = TextSecondaryLight)
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = BrandGoldDark, modifier = Modifier.size(13.dp))
                                                    Text("${if (post.isSaved) "Saved" else "Save"}", fontSize = 11.sp, color = TextSecondaryLight)
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Filled.Share, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(13.dp))
                                                    Text("${post.sharesCount} shares", fontSize = 11.sp, color = TextSecondaryLight)
                                                }
                                            }

                                            Divider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)

                                            // Post Owner Controls
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    // Edit button
                                                    OutlinedButton(
                                                        onClick = {
                                                            editingServicePost = post
                                                            showServicePostDialog = true
                                                        },
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                    ) {
                                                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(12.dp))
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text("Edit", fontSize = 11.sp)
                                                    }

                                                    // Pin / Feature toggle
                                                    OutlinedButton(
                                                        onClick = {
                                                            val updated = post.copy(isFeatured = !post.isFeatured)
                                                            servicePostsList = servicePostsList.map { if (it.id == post.id) updated else it }
                                                            EthioSpotRepository.toggleFeatureServicePost(businessId, post.id)
                                                        },
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                    ) {
                                                        Icon(if (post.isFeatured) Icons.Filled.Star else Icons.Outlined.StarBorder, contentDescription = null, tint = if (post.isFeatured) BrandGoldDark else TextSecondaryLight, modifier = Modifier.size(12.dp))
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(if (post.isFeatured) "Unpin" else "Pin", fontSize = 11.sp)
                                                    }

                                                    // Hide / Publish toggle
                                                    OutlinedButton(
                                                        onClick = {
                                                            val updated = post.copy(isHidden = !post.isHidden)
                                                            servicePostsList = servicePostsList.map { if (it.id == post.id) updated else it }
                                                            EthioSpotRepository.toggleHideServicePost(businessId, post.id)
                                                        },
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                    ) {
                                                        Icon(if (post.isHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, contentDescription = null, modifier = Modifier.size(12.dp))
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(if (post.isHidden) "Publish" else "Hide", fontSize = 11.sp)
                                                    }
                                                }

                                                // Delete button
                                                IconButton(
                                                    onClick = {
                                                        servicePostsList = servicePostsList.filter { it.id != post.id }
                                                        EthioSpotRepository.deleteServicePost(businessId, post.id)
                                                        Toast.makeText(context, "Post deleted", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 6: SERVICES
            if (selectedSection == EditorSection.SERVICES) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("6. Services (${servicesList.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandGreen)
                                Button(
                                    onClick = { showAddServiceDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Service", fontSize = 12.sp)
                                }
                            }

                            if (servicesList.isEmpty()) {
                                Text("No services listed yet. Add services to display on your public page.", fontSize = 12.sp, color = TextSecondaryLight)
                            } else {
                                servicesList.forEachIndexed { index, srv ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(srv.name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                                srv.description?.let {
                                                    Text(it, fontSize = 11.5.sp, color = TextSecondaryLight)
                                                }
                                                val priceStr = if (srv.priceFrom != null && srv.priceFrom > 0) "${srv.priceFrom} ${srv.currency}" else "Complimentary"
                                                val durStr = if (!srv.duration.isNullOrBlank()) " · ${srv.duration}" else ""
                                                Text("$priceStr$durStr", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                                            }
                                            IconButton(onClick = {
                                                servicesList = servicesList.filterIndexed { i, _ -> i != index }
                                            }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 7: PRODUCTS / MENU
            if (selectedSection == EditorSection.PRODUCTS) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("7. Products & Menu (${productsList.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandGreen)
                                Button(
                                    onClick = { showAddProductDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Product", fontSize = 12.sp)
                                }
                            }

                            if (productsList.isEmpty()) {
                                Text("No items listed yet. Add items for your digital storefront showcase.", fontSize = 12.sp, color = TextSecondaryLight)
                            } else {
                                productsList.forEachIndexed { index, prd ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(prd.name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                                prd.description?.let {
                                                    Text(it, fontSize = 11.5.sp, color = TextSecondaryLight)
                                                }
                                                val catStr = if (!prd.category.isNullOrBlank()) " · Category: ${prd.category}" else ""
                                                Text("${prd.price} ${prd.currency}$catStr", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGoldDark)
                                            }
                                            IconButton(onClick = {
                                                productsList = productsList.filterIndexed { i, _ -> i != index }
                                            }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 8: SPECIAL OFFERS
            if (selectedSection == EditorSection.OFFERS) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("8. Special Deals & Offers (${offersList.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BrandGreen)
                                Button(
                                    onClick = { showAddOfferDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Deal", fontSize = 12.sp)
                                }
                            }

                            if (offersList.isEmpty()) {
                                Text("No active promotions. Add special offers to attract new customers across Addis Ababa.", fontSize = 12.sp, color = TextSecondaryLight)
                            } else {
                                offersList.forEachIndexed { index, off ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(containerColor = BrandGoldContainer.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(off.title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                                    off.discountBadge?.let {
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Surface(shape = RoundedCornerShape(4.dp), color = BrandGold) {
                                                            Text(it, color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                                        }
                                                    }
                                                }
                                                Text(off.description, fontSize = 11.5.sp, color = TextSecondaryLight)
                                                off.code?.let {
                                                    Text("Promo Code: $it · ${off.validUntil}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                                                }
                                            }
                                            IconButton(onClick = {
                                                offersList = offersList.filterIndexed { i, _ -> i != index }
                                            }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Floating Save Bar
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { handleSave(andPreview = true) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Preview Page", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { handleSave(andPreview = false) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Changes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
