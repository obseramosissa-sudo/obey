package com.example.ethiospot.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ethiospot.R
import com.example.ethiospot.data.model.*
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.ui.components.CategoryBadge
import com.example.ethiospot.ui.components.EthioSpotPinLogo
import com.example.ethiospot.ui.components.OpenClosedBadge
import com.example.ethiospot.ui.components.getBusinessOperatingStatus
import com.example.ethiospot.ui.components.ReviewItem
import com.example.ethiospot.ui.components.WriteReviewDialog
import com.example.ethiospot.ui.theme.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessDetailScreen(
    business: Business,
    reviews: List<Review>,
    allBusinesses: List<Business>,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onBack: () -> Unit,
    onSelectBusiness: (String) -> Unit,
    onAddReview: (author: String, rating: Double, text: String, tags: List<String>) -> Unit,
    onUpvoteReview: (String) -> Unit,
    onReportBusiness: (ReportReason, String) -> Unit = { _, _ -> },
    onClaimBusiness: (
        claimantName: String,
        claimantPhone: String,
        claimantEmail: String,
        claimantRole: String,
        verificationMethod: VerificationMethod,
        proofNumber: String,
        notes: String,
        isOtpVerified: Boolean
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onNavigateAuth: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()
    val currentUser by EthioSpotRepository.currentUser.collectAsState()

    var showWriteReviewDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showClaimDialog by remember { mutableStateOf(false) }
    var showVerificationDialog by remember { mutableStateOf(false) }
    var showVerificationInfoDialog by remember { mutableStateOf(false) }
    var selectedPhotoRes by remember { mutableStateOf<Int?>(null) }
    var activeOfferForDialog by remember { mutableStateOf<BusinessOffer?>(null) }
    var activeServicePostForDialog by remember { mutableStateOf<ServicePost?>(null) }

    val similarSpots = remember(allBusinesses, business) {
        allBusinesses.filter {
            (it.categorySlug == business.categorySlug || it.subCity == business.subCity) && it.id != business.id
        }.take(5)
    }

    // Helper functions for real intent triggers
    fun launchDialer(phone: String) {
        try {
            val cleaned = phone.replace("[^0-9+]".toRegex(), "")
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open dialer for $phone", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchWhatsApp(rawNumber: String) {
        try {
            var number = rawNumber.replace("[^0-9]".toRegex(), "")
            if (number.startsWith("09") || number.startsWith("07")) {
                number = "251" + number.substring(1)
            } else if (number.startsWith("+251")) {
                number = number.replace("+", "")
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$number"))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "WhatsApp not available", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchWhatsAppServiceInquiry(rawNumber: String, post: ServicePost, businessName: String) {
        try {
            var number = rawNumber.replace("[^0-9]".toRegex(), "")
            if (number.startsWith("09") || number.startsWith("07")) {
                number = "251" + number.substring(1)
            } else if (number.startsWith("+251")) {
                number = number.replace("+", "")
            }
            val msg = "Hello $businessName! I found your service post '${post.serviceName}' (${post.price} ${post.currency}) on EthioSpot. I would like to make an inquiry / booking."
            val encodedMsg = Uri.encode(msg)
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$number?text=$encodedMsg"))
            context.startActivity(intent)
        } catch (e: Exception) {
            launchWhatsApp(rawNumber)
        }
    }

    fun launchDirections(lat: Double, lng: Double, label: String) {
        try {
            val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            context.startActivity(intent)
        } catch (e: Exception) {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }

    fun launchWebsite(url: String) {
        try {
            var formatted = url.trim()
            if (!formatted.startsWith("http://") && !formatted.startsWith("https://")) {
                formatted = "https://$formatted"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formatted))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open website link", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchEmail(email: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open email client", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchShare(name: String, category: String, city: String, subCity: String?) {
        try {
            val shareText = "$name — $category in ${subCity ?: ""}, $city | EthioSpot Business Discovery"
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Share $name")
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to share", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchShareServicePost(post: ServicePost, business: Business) {
        try {
            EthioSpotRepository.recordShareServicePost(business.id, post.id)
            val shareUrl = "https://ethiospot.et/post/${post.id}"
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Check out '${post.serviceName}' at ${business.name} on EthioSpot (Price: ${post.price} ${post.currency}): $shareUrl"
                )
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Share ${post.serviceName}")
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            clipboardManager.setText(AnnotatedString("https://ethiospot.et/post/${post.id}"))
            Toast.makeText(context, "Link copied: https://ethiospot.et/post/${post.id}", Toast.LENGTH_SHORT).show()
        }
    }

    fun handlePostCta(post: ServicePost, business: Business) {
        val waPhone = business.whatsapp ?: business.phone
        when (post.ctaType) {
            ServicePostCta.CALL -> launchDialer(business.phone)
            ServicePostCta.WHATSAPP -> launchWhatsAppServiceInquiry(waPhone, post, business.name)
            ServicePostCta.GET_DIRECTIONS -> launchDirections(business.lat, business.lng, business.name)
            ServicePostCta.GET_QUOTE -> launchWhatsAppServiceInquiry(waPhone, post, business.name)
            ServicePostCta.BOOK_NOW -> launchWhatsAppServiceInquiry(waPhone, post, business.name)
        }
    }

    // Fullscreen Photo Viewer Dialog
    selectedPhotoRes?.let { photoRes ->
        Dialog(onDismissRequest = { selectedPhotoRes = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = photoRes),
                        contentDescription = "Business photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { selectedPhotoRes = null },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Close Photo", color = Color.White)
                    }
                }
            }
        }
    }

    // Special Offer Claim Dialog
    activeOfferForDialog?.let { offer ->
        AlertDialog(
            onDismissRequest = { activeOfferForDialog = null },
            icon = {
                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = BrandGold, modifier = Modifier.size(32.dp))
            },
            title = {
                Text(
                    text = offer.title,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    offer.discountBadge?.let { badge ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BrandGoldContainer
                        ) {
                            Text(
                                text = badge,
                                color = OnBrandGoldContainer,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = offer.description,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    offer.code?.let { code ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(code))
                                    Toast.makeText(context, "Promo code copied: $code", Toast.LENGTH_SHORT).show()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("PROMO CODE", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                    Text(code, fontWeight = FontWeight.Black, fontSize = 16.sp, color = BrandGreen)
                                }
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy code", tint = BrandGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Text(
                        text = "Show this code when ordering or contacting the business.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val waPhone = business.whatsapp ?: business.phone
                        launchWhatsApp(waPhone)
                        activeOfferForDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Chat with Business")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeOfferForDialog = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Instagram-style Service Post Detail Modal Dialog
    activeServicePostForDialog?.let { post ->
        ServicePostDetailDialog(
            business = business,
            post = post,
            onDismiss = { activeServicePostForDialog = null },
            onLike = {
                EthioSpotRepository.toggleLikeServicePost(business.id, post.id)
                // keep local reference updated
                activeServicePostForDialog = post.copy(
                    isLiked = !post.isLiked,
                    likesCount = if (!post.isLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
                )
            },
            onSave = {
                EthioSpotRepository.toggleSaveServicePost(business.id, post.id)
                activeServicePostForDialog = post.copy(isSaved = !post.isSaved)
            },
            onShare = {
                launchShareServicePost(post, business)
            },
            onCta = {
                handlePostCta(post, business)
                activeServicePostForDialog = null
            }
        )
    }

    // EthioSpot Verification Transparency Dialog
    if (showVerificationDialog) {
        AlertDialog(
            onDismissRequest = { showVerificationDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "EthioSpot Verified Listing",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "This business has been verified by the EthioSpot directory team and officially certified through Ethiopia business credentials.",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = BorderLight)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Official business identity & location verified", fontSize = 12.5.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Active phone & contact channels confirmed", fontSize = 12.5.sp)
                        }
                        business.source?.let { src ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Provenance: ${src.sourceName}", fontSize = 12.5.sp)
                            }
                        }
                        business.lastVerifiedAt?.let { vDate ->
                            Text(
                                text = "Last audit: $vDate",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 24.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showVerificationDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Got it")
                }
            }
        )
    }

    // Report Incorrect Information Dialog
    if (showReportDialog) {
        var selectedReason by remember { mutableStateOf(ReportReason.WRONG_PHONE) }
        var reportDetails by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Report Incorrect Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Help keep EthioSpot accurate for everyone across Ethiopia. What needs updating?", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    ReportReason.values().forEach { reason ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedReason = reason }
                                .padding(vertical = 2.dp)
                        ) {
                            RadioButton(
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason },
                                colors = RadioButtonDefaults.colors(selectedColor = BrandGreen)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(reason.label, fontSize = 12.5.sp)
                        }
                    }

                    OutlinedTextField(
                        value = reportDetails,
                        onValueChange = { reportDetails = it },
                        label = { Text("Details or correct info") },
                        placeholder = { Text("e.g. New phone is 0911..., or moved to new floor") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportBusiness(selectedReason, reportDetails)
                        showReportDialog = false
                        Toast.makeText(context, "Thank you! Our Ethiopian curation team will verify this report.", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Submit Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Owner Claim & Verification Modal
    if (showClaimDialog) {
        ClaimBusinessVerificationModal(
            business = business,
            currentUser = currentUser,
            onDismiss = { showClaimDialog = false },
            onNavigateAuth = {
                showClaimDialog = false
                onNavigateAuth()
            },
            onSubmitClaim = { claimantName, claimantPhone, claimantEmail, claimantRole, method, proofNumber, notes, isOtpVerified ->
                onClaimBusiness(
                    claimantName,
                    claimantPhone,
                    claimantEmail,
                    claimantRole,
                    method,
                    proofNumber,
                    notes,
                    isOtpVerified
                )
                showClaimDialog = false
                if (isOtpVerified) {
                    Toast.makeText(context, "🎉 Ownership verified via SMS OTP! You can now manage this listing.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Claim request submitted! Our verification team will review your credentials.", Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    if (showVerificationInfoDialog) {
        VerificationInfoDialog(
            business = business,
            onDismiss = { showVerificationInfoDialog = false },
            onStartClaim = {
                showVerificationInfoDialog = false
                showClaimDialog = true
            }
        )
    }

    if (showWriteReviewDialog) {
        WriteReviewDialog(
            businessName = business.name,
            onDismiss = { showWriteReviewDialog = false },
            onSubmit = { author, rating, text, tags ->
                onAddReview(author, rating, text, tags)
                showWriteReviewDialog = false
                Toast.makeText(context, "Review published!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
    ) {
        val isWideScreen = maxWidth >= 760.dp

        Scaffold(
            bottomBar = {
                if (!isWideScreen) {
                    // Mobile Sticky Action Bar
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Primary Call Button
                            Button(
                                onClick = { launchDialer(business.phone) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sticky_call_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            // WhatsApp Button
                            Button(
                                onClick = {
                                    val wa = business.whatsapp ?: business.phone
                                    launchWhatsApp(wa)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sticky_whatsapp_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color.White)
                            }

                            // Directions Button
                            OutlinedButton(
                                onClick = { launchDirections(business.lat, business.lng, business.name) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sticky_map_btn"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(0.dp),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, BrandGreen)
                            ) {
                                Icon(Icons.Filled.Directions, contentDescription = "Directions", tint = BrandGreen, modifier = Modifier.size(20.dp))
                            }

                            // Save Bookmark Button
                            OutlinedButton(
                                onClick = onToggleSave,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sticky_save_btn"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(0.dp),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, if (isSaved) BrandGold else BorderLight)
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Save",
                                    tint = if (isSaved) BrandGold else TextSecondaryLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            if (isWideScreen) {
                // Desktop / Tablet 2-Column Layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Left Column (Main Business Showcase & Profile)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1.3f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        item {
                            EthioSpotHeroHeader(
                                business = business,
                                isSaved = isSaved,
                                onBack = onBack,
                                onToggleSave = onToggleSave,
                                onShare = { launchShare(business.name, business.category, business.city, business.subCity) },
                                onShowVerification = { showVerificationDialog = true },
                                onSelectPhoto = { selectedPhotoRes = it }
                            )
                        }

                        item {
                            EthioSpotActionButtonsRow(
                                business = business,
                                onCall = { launchDialer(business.phone) },
                                onWhatsApp = { launchWhatsApp(business.whatsapp ?: business.phone) },
                                onDirections = { launchDirections(business.lat, business.lng, business.name) },
                                onWebsite = { if (business.website.isNotBlank()) launchWebsite(business.website) },
                                onShare = { launchShare(business.name, business.category, business.city, business.subCity) },
                                isSaved = isSaved,
                                onToggleSave = onToggleSave
                            )
                        }

                        // Prominent Unclaimed Discovery & Claim Banner (Tablet)
                        if (business.isUnclaimed || business.claimState == ListingClaimState.CLAIM_REQUESTED) {
                            item {
                                UnclaimedBusinessClaimBanner(
                                    business = business,
                                    onClaim = { showClaimDialog = true },
                                    onLearnMore = { showVerificationInfoDialog = true }
                                )
                            }
                        }

                        item {
                            AboutBusinessSection(business = business)
                        }

                        if (business.detailedServices.isNotEmpty() || business.services.isNotEmpty()) {
                            item {
                                ServicesSection(business = business, onServiceInquire = { service ->
                                    val wa = business.whatsapp ?: business.phone
                                    launchWhatsApp(wa)
                                })
                            }
                        }

                        if (business.products.isNotEmpty()) {
                            item {
                                ProductsSection(
                                    products = business.products,
                                    onProductInquire = { prod ->
                                        val wa = business.whatsapp ?: business.phone
                                        launchWhatsApp(wa)
                                    }
                                )
                            }
                        }

                        if (business.offers.isNotEmpty()) {
                            item {
                                SpecialOffersSection(
                                    offers = business.offers,
                                    onClaimOffer = { activeOfferForDialog = it }
                                )
                            }
                        }

                        // Visual Service Posts (Instagram-style Social Feed/Grid)
                        if (business.servicePosts.any { !it.isHidden }) {
                            item {
                                ServicePostsFeedSection(
                                    business = business,
                                    posts = business.servicePosts.filter { !it.isHidden },
                                    onPostClick = { activeServicePostForDialog = it },
                                    onLikePost = { post ->
                                        EthioSpotRepository.toggleLikeServicePost(business.id, post.id)
                                    },
                                    onSavePost = { post ->
                                        EthioSpotRepository.toggleSaveServicePost(business.id, post.id)
                                    },
                                    onSharePost = { post ->
                                        launchShareServicePost(post, business)
                                    },
                                    onCtaClick = { post ->
                                        handlePostCta(post, business)
                                    }
                                )
                            }
                        }

                        if (business.menuItems.isNotEmpty()) {
                            item {
                                MenuHighlightSection(menuItems = business.menuItems)
                            }
                        }

                        if (business.photos.isNotEmpty()) {
                            item {
                                PhotoGallerySection(
                                    photos = business.photos,
                                    coverRes = business.imageRes,
                                    onPhotoClick = { selectedPhotoRes = it }
                                )
                            }
                        }

                        item {
                            CustomerReviewsSection(
                                business = business,
                                reviews = reviews,
                                onWriteReview = { showWriteReviewDialog = true },
                                onUpvote = onUpvoteReview
                            )
                        }

                        if (similarSpots.isNotEmpty()) {
                            item {
                                SimilarBusinessesSection(
                                    similarSpots = similarSpots,
                                    onSelectBusiness = onSelectBusiness
                                )
                            }
                        }
                    }

                    // Right Column (Sticky Quick Info Card: Hours, Map, Contact, Verification)
                    Column(
                        modifier = Modifier
                            .weight(0.7f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TodayInformationCard(business = business)

                        MiniLocationMapCard(
                            business = business,
                            onGetDirections = { launchDirections(business.lat, business.lng, business.name) }
                        )

                        ContactHubCard(
                            business = business,
                            onCall = { launchDialer(business.phone) },
                            onWhatsApp = { launchWhatsApp(business.whatsapp ?: business.phone) },
                            onWebsite = { launchWebsite(business.website) },
                            onEmail = { if (!business.email.isNullOrBlank()) launchEmail(business.email) }
                        )

                        OwnerManagementCard(
                            business = business,
                            onClaim = { showClaimDialog = true },
                            onReport = { showReportDialog = true }
                        )
                    }
                }
            } else {
                // Mobile Handheld Flow (Vertical Scroll with full sections)
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // 1. Hero Cover, Logo, Verification, Name, Rating & Sub-city
                    item {
                        EthioSpotHeroHeader(
                            business = business,
                            isSaved = isSaved,
                            onBack = onBack,
                            onToggleSave = onToggleSave,
                            onShare = { launchShare(business.name, business.category, business.city, business.subCity) },
                            onShowVerification = { showVerificationDialog = true },
                            onSelectPhoto = { selectedPhotoRes = it }
                        )
                    }

                    // 2. Primary & Secondary Actions Bar
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            EthioSpotActionButtonsRow(
                                business = business,
                                onCall = { launchDialer(business.phone) },
                                onWhatsApp = { launchWhatsApp(business.whatsapp ?: business.phone) },
                                onDirections = { launchDirections(business.lat, business.lng, business.name) },
                                onWebsite = { if (business.website.isNotBlank()) launchWebsite(business.website) },
                                onShare = { launchShare(business.name, business.category, business.city, business.subCity) },
                                isSaved = isSaved,
                                onToggleSave = onToggleSave
                            )
                        }
                    }

                    // 2b. Prominent Unclaimed Discovery & Claim Banner (Mobile)
                    if (business.isUnclaimed || business.claimState == ListingClaimState.CLAIM_REQUESTED) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                UnclaimedBusinessClaimBanner(
                                    business = business,
                                    onClaim = { showClaimDialog = true },
                                    onLearnMore = { showVerificationInfoDialog = true }
                                )
                            }
                        }
                    }

                    // 3. Special Offers (Prominent if active)
                    if (business.offers.isNotEmpty()) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                SpecialOffersSection(
                                    offers = business.offers,
                                    onClaimOffer = { activeOfferForDialog = it }
                                )
                            }
                        }
                    }

                    // 4. Visual Service Posts (Instagram-style Social Feed/Grid)
                    if (business.servicePosts.any { !it.isHidden }) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                ServicePostsFeedSection(
                                    business = business,
                                    posts = business.servicePosts.filter { !it.isHidden },
                                    onPostClick = { activeServicePostForDialog = it },
                                    onLikePost = { post ->
                                        EthioSpotRepository.toggleLikeServicePost(business.id, post.id)
                                    },
                                    onSavePost = { post ->
                                        EthioSpotRepository.toggleSaveServicePost(business.id, post.id)
                                    },
                                    onSharePost = { post ->
                                        launchShareServicePost(post, business)
                                    },
                                    onCtaClick = { post ->
                                        handlePostCta(post, business)
                                    }
                                )
                            }
                        }
                    }

                    // 5. About This Business
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            AboutBusinessSection(business = business)
                        }
                    }

                    // 5. What They Offer / Services
                    if (business.detailedServices.isNotEmpty() || business.services.isNotEmpty()) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                ServicesSection(business = business, onServiceInquire = {
                                    val wa = business.whatsapp ?: business.phone
                                    launchWhatsApp(wa)
                                })
                            }
                        }
                    }

                    // 6. Products Showcase (Digital Storefront)
                    if (business.products.isNotEmpty()) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                ProductsSection(
                                    products = business.products,
                                    onProductInquire = {
                                        val wa = business.whatsapp ?: business.phone
                                        launchWhatsApp(wa)
                                    }
                                )
                            }
                        }
                    }

                    // 7. Menu Highlights (If restaurant / café)
                    if (business.menuItems.isNotEmpty()) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                MenuHighlightSection(menuItems = business.menuItems)
                            }
                        }
                    }

                    // 8. Today's Hours & Weekly Schedule
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            TodayInformationCard(business = business)
                        }
                    }

                    // 9. Discover & Find Us (Mini Interactive Map)
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            MiniLocationMapCard(
                                business = business,
                                onGetDirections = { launchDirections(business.lat, business.lng, business.name) }
                            )
                        }
                    }

                    // 10. Photo Gallery
                    if (business.photos.isNotEmpty()) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                PhotoGallerySection(
                                    photos = business.photos,
                                    coverRes = business.imageRes,
                                    onPhotoClick = { selectedPhotoRes = it }
                                )
                            }
                        }
                    }

                    // 11. Customer Reviews
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            CustomerReviewsSection(
                                business = business,
                                reviews = reviews,
                                onWriteReview = { showWriteReviewDialog = true },
                                onUpvote = onUpvoteReview
                            )
                        }
                    }

                    // 12. Contact & Social Hub
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ContactHubCard(
                                business = business,
                                onCall = { launchDialer(business.phone) },
                                onWhatsApp = { launchWhatsApp(business.whatsapp ?: business.phone) },
                                onWebsite = { launchWebsite(business.website) },
                                onEmail = { if (!business.email.isNullOrBlank()) launchEmail(business.email) }
                            )
                        }
                    }

                    // 13. Owner Management & Data Quality
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            OwnerManagementCard(
                                business = business,
                                onClaim = { showClaimDialog = true },
                                onReport = { showReportDialog = true }
                            )
                        }
                    }

                    // 14. Similar Businesses & Explore Nearby
                    if (similarSpots.isNotEmpty()) {
                        item {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                SimilarBusinessesSection(
                                    similarSpots = similarSpots,
                                    onSelectBusiness = onSelectBusiness
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modern Visual Hero Section:
 * - High-res Cover Image
 * - Overlapping Business Profile Avatar / Logo Badge
 * - EthioSpot Verification Pill
 * - Display Business Name
 * - Tagline & Rating, Distance, Sub-city
 */
@Composable
private fun EthioSpotHeroHeader(
    business: Business,
    isSaved: Boolean,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    onShowVerification: () -> Unit,
    onSelectPhoto: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Cover Image Area with Floating Controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                Image(
                    painter = painterResource(id = business.imageRes),
                    contentDescription = business.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onSelectPhoto(business.imageRes) }
                )

                // Atmospheric Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.65f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.45f)
                                )
                            )
                        )
                )

                // Top Navigation Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(42.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .testTag("detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier
                                .size(42.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                .testTag("detail_share_btn")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share", tint = Color.White)
                        }

                        IconButton(
                            onClick = onToggleSave,
                            modifier = Modifier
                                .size(42.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                .testTag("detail_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Save",
                                tint = if (isSaved) BrandGold else Color.White
                            )
                        }
                    }
                }

                // Verification Badge (Top Left of bottom image)
                val (badgeText, badgeBg, badgeIcon) = when (business.claimState) {
                    ListingClaimState.CLAIMED, ListingClaimState.VERIFIED_OWNER ->
                        Triple("✓ Verified Owner", BrandGreen, Icons.Filled.Verified)
                    ListingClaimState.CLAIM_REQUESTED ->
                        Triple("⏳ Claim Under Review", Color(0xFFD97706), Icons.Filled.HourglassTop)
                    ListingClaimState.UNCLAIMED ->
                        Triple("📍 Unclaimed Discovered Listing", Color(0xFF334155), Icons.Outlined.Storefront)
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = badgeBg,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 12.dp)
                        .clickable { onShowVerification() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = badgeText,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            // Profile Overlap Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Column(modifier = Modifier.padding(top = 10.dp, bottom = 16.dp)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Business Logo / Avatar (Overlapping effect)
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White,
                            shadowElevation = 8.dp,
                            border = androidx.compose.foundation.BorderStroke(3.dp, Color.White),
                            modifier = Modifier
                                .offset(y = (-36).dp)
                                .size(72.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(BrandGreenContainer)
                            ) {
                                EthioSpotPinLogo(size = 38.dp)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Category & Status Chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = (-10).dp)
                        ) {
                            CategoryBadge(
                                category = business.category,
                                subcategory = business.subcategory,
                                categorySlug = business.categorySlug,
                                showIcon = true
                            )

                            OpenClosedBadge(
                                business = business,
                                showScheduleText = true
                            )

                            business.subcategory?.let { sub ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = sub,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Business Name in Display Style
                    Text(
                        text = business.name,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        ),
                        color = TextPrimaryLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-16).dp)
                    )

                    // Tagline / Punchy description
                    business.tagline?.let { tag ->
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryLight,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = (-12).dp)
                        )
                    }

                    // Key Meta: Rating • Reviews • Price • Location • Distance
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-6).dp)
                    ) {
                        // Rating Pill
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "%.1f".format(business.rating),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextPrimaryLight
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "(${business.reviews} reviews)",
                                fontSize = 12.sp,
                                color = TextSecondaryLight
                            )
                        }

                        Text("•", color = TextSecondaryLight)

                        // Location & Distance
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Place, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${business.subCity ?: business.neighborhood ?: ""}, ${business.city}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimaryLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        business.distanceKm?.let { dist ->
                            Text("•", color = TextSecondaryLight)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BrandGreenContainer
                            ) {
                                Text(
                                    text = "${dist} km away",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Primary & Secondary Action Buttons
 */
@Composable
private fun EthioSpotActionButtonsRow(
    business: Business,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onDirections: () -> Unit,
    onWebsite: () -> Unit,
    onShare: () -> Unit,
    isSaved: Boolean,
    onToggleSave: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Primary High-Visibility Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Call
                Button(
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("action_call_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                // WhatsApp
                Button(
                    onClick = onWhatsApp,
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                        .testTag("action_whatsapp_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                }

                // Directions
                Button(
                    onClick = onDirections,
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                        .testTag("action_directions_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGoldDark),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Directions, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Directions", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderLight)
            Spacer(modifier = Modifier.height(8.dp))

            // Secondary Actions Row (Website, Share, Save)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (business.website.isNotBlank()) {
                    TextButton(onClick = onWebsite) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Website", fontSize = 12.5.sp, color = BrandGreen, fontWeight = FontWeight.SemiBold)
                    }
                }

                TextButton(onClick = onShare) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = TextSecondaryLight, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", fontSize = 12.5.sp, color = TextPrimaryLight, fontWeight = FontWeight.SemiBold)
                }

                TextButton(onClick = onToggleSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isSaved) BrandGold else TextSecondaryLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSaved) "Saved" else "Save",
                        fontSize = 12.5.sp,
                        color = if (isSaved) BrandGoldDark else TextPrimaryLight,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * About This Business Section
 */
@Composable
private fun AboutBusinessSection(business: Business) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "About this business",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimaryLight
                )

                business.yearEstablished?.let { year ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "Est. $year",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = business.description,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = TextPrimaryLight,
                maxLines = if (isExpanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis
            )

            if (business.description.length > 220) {
                TextButton(
                    onClick = { isExpanded = !isExpanded },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = if (isExpanded) "Show less" else "Read full description",
                        color = BrandGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = BorderLight)
            Spacer(modifier = Modifier.height(14.dp))

            // Key Information Grid (Payment, Languages, Amenities)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Languages
                if (business.languages.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Translate, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Languages Spoken", fontSize = 12.sp, color = TextSecondaryLight, fontWeight = FontWeight.Medium)
                            Text(business.languages.joinToString(", "), fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryLight)
                        }
                    }
                }

                // Payment Methods
                if (business.paymentMethods.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Payment, contentDescription = null, tint = BrandGoldDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Accepted Payment Methods", fontSize = 12.sp, color = TextSecondaryLight, fontWeight = FontWeight.Medium)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                business.paymentMethods.forEach { method ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (method.contains("Telebirr") || method.contains("CBE")) BrandGreenContainer else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = method,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (method.contains("Telebirr") || method.contains("CBE")) BrandGreen else TextPrimaryLight,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Amenities & Accessibility
                if (business.amenities.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.CheckCircleOutline, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Amenities & Features", fontSize = 12.sp, color = TextSecondaryLight, fontWeight = FontWeight.Medium)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .fillMaxWidth()
                            ) {
                                business.amenities.take(4).forEach { amenity ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SurfaceLight,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                                    ) {
                                        Text(
                                            text = amenity,
                                            fontSize = 11.sp,
                                            color = TextPrimaryLight,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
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

/**
 * Services Section ("What They Offer")
 */
@Composable
private fun ServicesSection(
    business: Business,
    onServiceInquire: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MiscellaneousServices, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "What they offer",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimaryLight
                    )
                }
                Text(
                    text = "${business.detailedServices.size.takeIf { it > 0 } ?: business.services.size} services",
                    fontSize = 12.sp,
                    color = TextSecondaryLight
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (business.detailedServices.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    business.detailedServices.forEach { service ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceLight,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = service.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = TextPrimaryLight
                                    )
                                    service.description?.let { desc ->
                                        Text(
                                            text = desc,
                                            fontSize = 12.sp,
                                            color = TextSecondaryLight,
                                            lineHeight = 16.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                    service.duration?.let { dur ->
                                        Text(
                                            text = "⏱ $dur",
                                            fontSize = 11.sp,
                                            color = BrandGreen,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(horizontalAlignment = Alignment.End) {
                                    if (service.priceFrom != null && service.priceFrom > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = BrandGreenContainer
                                        ) {
                                            Text(
                                                text = "From ${service.priceFrom.toInt()} ${service.currency}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = BrandGreen,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = { onServiceInquire(service.name) },
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                                    ) {
                                        Text("Book / Inquire", fontSize = 11.5.sp, color = BrandGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Fallback to simple services list
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    business.services.forEach { serviceName ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceLight, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(serviceName, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = TextPrimaryLight)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Digital Storefront / Products Section
 */
@Composable
private fun ProductsSection(
    products: List<StoreProduct>,
    onProductInquire: (StoreProduct) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Products in stock",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimaryLight
                    )
                }
                Text("${products.size} available", fontSize = 12.sp, color = TextSecondaryLight)
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(products) { prod ->
                    Card(
                        modifier = Modifier
                            .width(200.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                    ) {
                        Column {
                            prod.imageRes?.let { img ->
                                Image(
                                    painter = painterResource(id = img),
                                    contentDescription = prod.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                )
                            }
                            Column(modifier = Modifier.padding(12.dp)) {
                                prod.category?.let { cat ->
                                    Text(cat.uppercase(), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                                }
                                Text(
                                    text = prod.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = TextPrimaryLight
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                prod.description?.let { desc ->
                                    Text(
                                        text = desc,
                                        fontSize = 11.5.sp,
                                        color = TextSecondaryLight,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${prod.price.toInt()} ${prod.currency}",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.5.sp,
                                        color = BrandGreen
                                    )
                                    Button(
                                        onClick = { onProductInquire(prod) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Order", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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

/**
 * Special Offers & Discounts Section
 */
@Composable
private fun SpecialOffersSection(
    offers: List<BusinessOffer>,
    onClaimOffer: (BusinessOffer) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        offers.forEach { offer ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BrandGoldContainer),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, BrandGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = OnBrandGoldContainer, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SPECIAL ETHIOSPOT OFFER",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = OnBrandGoldContainer,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = offer.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimaryLight
                        )
                        Text(
                            text = offer.description,
                            fontSize = 12.sp,
                            color = TextPrimaryLight.copy(alpha = 0.8f),
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Text(
                            text = offer.validUntil,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandGoldDark,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = { onClaimOffer(offer) },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(offer.ctaText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

/**
 * Menu Highlights Section
 */
@Composable
private fun MenuHighlightSection(menuItems: List<MenuItem>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.RestaurantMenu, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Signature Menu & Specialties", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimaryLight)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                menuItems.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceLight, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = TextPrimaryLight)
                            item.note?.let { note ->
                                Text(note, fontSize = 11.5.sp, color = TextSecondaryLight)
                            }
                        }
                        Text(
                            text = item.price,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            color = BrandGreen
                        )
                    }
                }
            }
        }
    }
}

/**
 * Today's Information & Weekly Hours Card
 */
@Composable
private fun TodayInformationCard(business: Business) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            val opStatus = getBusinessOperatingStatus(business)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccessTime, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Today's information",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimaryLight
                    )
                }

                // Real-time Open/Closed Badge with Live Indicator
                OpenClosedBadge(business = business, isCompact = false)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Today's hours highlight box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = opStatus.containerColor.copy(alpha = 0.4f),
                border = androidx.compose.foundation.BorderStroke(1.dp, opStatus.statusColor.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Today (${opStatus.todayDayName}) • ${opStatus.scheduleSubtitle}",
                            fontSize = 11.5.sp,
                            color = opStatus.statusColor,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = opStatus.todayScheduleText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimaryLight
                        )
                    }

                    TextButton(onClick = { isExpanded = !isExpanded }) {
                        Text(
                            text = if (isExpanded) "Hide week" else "Full week",
                            color = BrandGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = BrandGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Expandable Weekly Hours Table
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val days = if (business.hours.isNotEmpty()) business.hours else listOf(
                        BusinessHour("Mon", "08:00–20:00"),
                        BusinessHour("Tue", "08:00–20:00"),
                        BusinessHour("Wed", "08:00–20:00"),
                        BusinessHour("Thu", "08:00–20:00"),
                        BusinessHour("Fri", "08:00–20:00"),
                        BusinessHour("Sat", "09:00–18:00"),
                        BusinessHour("Sun", "Closed")
                    )

                    days.forEach { hour ->
                        val isToday = hour.day.equals(opStatus.todayDayName, ignoreCase = true) ||
                                (opStatus.todayDayName in listOf("Mon", "Tue", "Wed", "Thu", "Fri") && hour.day.contains("Mon–Fri")) ||
                                (opStatus.todayDayName in listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat") && hour.day.contains("Mon–Sat")) ||
                                hour.day.contains("Daily")

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isToday) opStatus.containerColor.copy(alpha = 0.5f) else Color.Transparent,
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isToday) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(opStatus.dotColor)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = hour.day,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isToday) opStatus.statusColor else TextPrimaryLight
                                )
                            }
                            Text(
                                text = hour.time,
                                fontSize = 12.5.sp,
                                color = if (isToday) opStatus.statusColor else TextSecondaryLight,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Mini Interactive Location Map Card (Find Us) with Google Maps SDK
 */
@Composable
private fun MiniLocationMapCard(
    business: Business,
    onGetDirections: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val businessLatLng = remember(business.lat, business.lng) {
        LatLng(
            if (business.lat != 0.0) business.lat else 9.0105,
            if (business.lng != 0.0) business.lng else 38.7612
        )
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(businessLatLng, 15f)
    }

    // Keep camera synced if business changes
    LaunchedEffect(businessLatLng) {
        cameraPositionState.position = CameraPosition.fromLatLngZoom(businessLatLng, 15f)
    }

    val isMapsKeyConfigured = remember {
        com.example.ethiospot.BuildConfig.MAPS_API_KEY.isNotBlank() && com.example.ethiospot.BuildConfig.MAPS_API_KEY != "null"
    }
    var zoomLevel by remember { mutableFloatStateOf(1f) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth().testTag("business_location_map_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Map, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Find us on Map", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimaryLight)
                }

                business.distanceKm?.let { d ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BrandGreenContainer
                    ) {
                        Text(
                            text = "📍 $d km away",
                            color = BrandGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mini Embedded Map (Google Map if Key available, Vector Canvas if offline)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
            ) {
                if (isMapsKeyConfigured) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = false,
                            compassEnabled = false,
                            myLocationButtonEnabled = false,
                            mapToolbarEnabled = true,
                            rotationGesturesEnabled = false,
                            scrollGesturesEnabled = true,
                            tiltGesturesEnabled = false,
                            zoomGesturesEnabled = true
                        ),
                        properties = MapProperties(
                            mapType = MapType.NORMAL,
                            isBuildingEnabled = true
                        )
                    ) {
                        val detailMarkerState = rememberMarkerState(position = businessLatLng)
                        LaunchedEffect(businessLatLng) {
                            detailMarkerState.position = businessLatLng
                        }
                        MarkerInfoWindowContent(
                            state = detailMarkerState,
                            title = business.name,
                            snippet = "${business.category} • ${business.address}",
                            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE),
                            onInfoWindowClick = {
                                onGetDirections()
                            },
                            content = {
                                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                    Text(business.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1B1C1D))
                                    Text("${business.category} • ${business.subCity ?: business.neighborhood ?: business.city}", fontSize = 11.sp, color = BrandGreen)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("📍 Tap for Turn-by-Turn Navigation ➔", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                                }
                            }
                        )
                    }
                } else {
                    // Stylized vector map canvas
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFE8F0E8))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Roads background
                            drawLine(Color(0xFFD0E1D4), Offset(0f, h * 0.4f), Offset(w, h * 0.45f), strokeWidth = 8f * zoomLevel)
                            drawLine(Color(0xFFD0E1D4), Offset(w * 0.35f, 0f), Offset(w * 0.45f, h), strokeWidth = 10f * zoomLevel)
                            drawLine(Color(0xFFD0E1D4), Offset(w * 0.1f, h * 0.8f), Offset(w * 0.9f, h * 0.2f), strokeWidth = 6f * zoomLevel)

                            // Sub-City landmark ring
                            drawCircle(BrandGreen.copy(alpha = 0.15f), radius = 45f * zoomLevel, center = Offset(w / 2f, h / 2f))
                        }

                        // Center Pin Badge
                        Box(
                            modifier = Modifier.align(Alignment.Center),
                            contentAlignment = Alignment.Center
                        ) {
                            EthioSpotPinLogo(size = 36.dp)
                        }
                    }
                }

                // Mini Zoom and Recenter Controls Overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (isMapsKeyConfigured) {
                                coroutineScope.launch {
                                    cameraPositionState.animate(CameraUpdateFactory.zoomIn(), 250)
                                }
                            } else {
                                if (zoomLevel < 1.6f) zoomLevel += 0.2f
                            }
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.White.copy(alpha = 0.95f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Zoom In", tint = TextPrimaryLight, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = {
                            if (isMapsKeyConfigured) {
                                coroutineScope.launch {
                                    cameraPositionState.animate(CameraUpdateFactory.zoomOut(), 250)
                                }
                            } else {
                                if (zoomLevel > 0.8f) zoomLevel -= 0.2f
                            }
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.White.copy(alpha = 0.95f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Zoom Out", tint = TextPrimaryLight, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = {
                            if (isMapsKeyConfigured) {
                                coroutineScope.launch {
                                    cameraPositionState.animate(
                                        CameraUpdateFactory.newLatLngZoom(businessLatLng, 15f),
                                        300
                                    )
                                }
                            } else {
                                zoomLevel = 1.0f
                            }
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .background(BrandGreen, RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Filled.MyLocation, contentDescription = "Recenter", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Address Details
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Place, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = business.address,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = TextPrimaryLight
                    )
                    Text(
                        text = "${business.subCity ?: ""}, ${business.city}, Ethiopia",
                        fontSize = 12.sp,
                        color = TextSecondaryLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onGetDirections,
                modifier = Modifier.fillMaxWidth().testTag("detail_get_directions_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Get Directions in Google Maps", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }
        }
    }
}

/**
 * Modern Photo Gallery Section
 */
@Composable
private fun PhotoGallerySection(
    photos: List<Int>,
    coverRes: Int,
    onPhotoClick: (Int) -> Unit
) {
    val allGallery = remember(photos, coverRes) {
        listOf(coverRes) + photos
    }.distinct()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Photo gallery", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimaryLight)
                }
                Text("${allGallery.size} photos", fontSize = 12.sp, color = TextSecondaryLight)
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(allGallery) { photoRes ->
                    Image(
                        painter = painterResource(id = photoRes),
                        contentDescription = "Business gallery",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 150.dp, height = 110.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onPhotoClick(photoRes) }
                    )
                }
            }
        }
    }
}

/**
 * Customer Reviews Section
 */
@Composable
private fun CustomerReviewsSection(
    business: Business,
    reviews: List<Review>,
    onWriteReview: () -> Unit,
    onUpvote: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.RateReview, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Customer reviews", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimaryLight)
                }

                Button(
                    onClick = onWriteReview,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text("Write a Review", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Score Breakdown Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Big Score Display
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(end = 18.dp)
                    ) {
                        Text(
                            text = "%.1f".format(business.rating),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = BrandGreen
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(5) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(13.dp))
                            }
                        }
                        Text(
                            text = "Based on ${business.reviews} reviews",
                            fontSize = 10.5.sp,
                            color = TextSecondaryLight,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    // Rating Distribution Bars
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        RatingBarRow(stars = 5, progress = 0.85f)
                        RatingBarRow(stars = 4, progress = 0.10f)
                        RatingBarRow(stars = 3, progress = 0.03f)
                        RatingBarRow(stars = 2, progress = 0.01f)
                        RatingBarRow(stars = 1, progress = 0.01f)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (reviews.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    reviews.forEach { review ->
                        ReviewItem(
                            review = review,
                            onUpvote = { onUpvote(review.id) }
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceLight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Text(
                        text = "Be the first to review this business.",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = TextSecondaryLight,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingBarRow(stars: Int, progress: Float) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("$stars★", fontSize = 10.sp, color = TextSecondaryLight, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .weight(1f)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = BrandGold,
            trackColor = BorderLight
        )
    }
}

/**
 * Contact & Communication Hub
 */
@Composable
private fun ContactHubCard(
    business: Business,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onWebsite: () -> Unit,
    onEmail: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Contact & social hub",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimaryLight
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Phone
                ContactRowItem(
                    icon = Icons.Filled.Phone,
                    title = "Phone",
                    value = business.phone,
                    onClick = onCall,
                    tint = BrandGreen
                )

                // WhatsApp
                val waNumber = business.whatsapp ?: business.phone
                ContactRowItem(
                    icon = Icons.Filled.Chat,
                    title = "WhatsApp",
                    value = waNumber,
                    onClick = onWhatsApp,
                    tint = Color(0xFF25D366)
                )

                // Email if present
                if (!business.email.isNullOrBlank()) {
                    ContactRowItem(
                        icon = Icons.Filled.Email,
                        title = "Email",
                        value = business.email,
                        onClick = onEmail,
                        tint = BrandGreen
                    )
                }

                // Website if present
                if (business.website.isNotBlank()) {
                    ContactRowItem(
                        icon = Icons.Filled.Language,
                        title = "Website",
                        value = business.website.removePrefix("https://").removePrefix("http://"),
                        onClick = onWebsite,
                        tint = BrandGreen
                    )
                }
            }

            // Social Channels
            if (business.socialLinks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderLight)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    business.socialLinks.forEach { (platform, handle) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceLight,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                Text(platform.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Black, color = BrandGreen)
                                Text(handle, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = TextPrimaryLight)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactRowItem(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceLight,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(title, fontSize = 10.5.sp, color = TextSecondaryLight, fontWeight = FontWeight.Medium)
                    Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryLight)
                }
            }
            Icon(Icons.Filled.ArrowOutward, contentDescription = null, tint = TextSecondaryLight, modifier = Modifier.size(16.dp))
        }
    }
}

/**
 * Owner Management & Community Reporting Section
 */
@Composable
private fun OwnerManagementCard(
    business: Business,
    onClaim: () -> Unit,
    onReport: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth().testTag("owner_management_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Provenance & Claim Header
            when (business.claimState) {
                ListingClaimState.CLAIMED, ListingClaimState.VERIFIED_OWNER -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Managed by verified owner", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = TextPrimaryLight)
                            Text("Official merchant presence on EthioSpot", fontSize = 11.5.sp, color = TextSecondaryLight)
                        }
                    }
                }
                ListingClaimState.CLAIM_REQUESTED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.HourglassTop, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Claim verification under review", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFB45309))
                                Text("Submitted documents are being reviewed by compliance.", fontSize = 11.sp, color = TextSecondaryLight)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BrandGoldContainer
                        ) {
                            Text("In Review", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = BrandGold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                ListingClaimState.UNCLAIMED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Is this your business?", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = TextPrimaryLight)
                            Text("Claim with Trade License / TIN or Phone SMS OTP.", fontSize = 11.5.sp, color = TextSecondaryLight)
                        }
                        Button(
                            onClick = onClaim,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(36.dp).testTag("claim_listing_btn")
                        ) {
                            Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Claim", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderLight)
            Spacer(modifier = Modifier.height(10.dp))

            // Community Accuracy Report Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "See inaccurate info or closed doors?",
                    fontSize = 11.5.sp,
                    color = TextSecondaryLight
                )
                TextButton(
                    onClick = onReport,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Outlined.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Report issue", color = MaterialTheme.colorScheme.error, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Similar Businesses / Explore Nearby
 */
@Composable
private fun SimilarBusinessesSection(
    similarSpots: List<Business>,
    onSelectBusiness: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            Text(
                text = "Explore nearby & similar spots",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimaryLight
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(similarSpots) { spot ->
                Card(
                    modifier = Modifier
                        .width(220.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectBusiness(spot.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = spot.imageRes),
                            contentDescription = spot.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(115.dp)
                        )
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(spot.category.uppercase(), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("%.1f".format(spot.rating), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(
                                text = spot.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = TextPrimaryLight,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Text(
                                text = "${spot.subCity ?: ""}, ${spot.city}",
                                fontSize = 11.5.sp,
                                color = TextSecondaryLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Visual Service Posts Section (Social Showcase Feed/Grid)
 */
@Composable
private fun ServicePostsFeedSection(
    business: Business,
    posts: List<ServicePost>,
    onPostClick: (ServicePost) -> Unit,
    onLikePost: (ServicePost) -> Unit,
    onSavePost: (ServicePost) -> Unit,
    onSharePost: (ServicePost) -> Unit,
    onCtaClick: (ServicePost) -> Unit
) {
    var isGridView by remember { mutableStateOf(false) }
    var selectedTagFilter by remember { mutableStateOf<String?>(null) }

    val allTags = remember(posts) {
        val tags = mutableSetOf<String>()
        posts.forEach { post ->
            tags.addAll(post.tags)
        }
        tags.toList()
    }

    val filteredPosts = remember(posts, selectedTagFilter) {
        if (selectedTagFilter == null) {
            // Sort with featured posts on top
            posts.sortedByDescending { it.isFeatured }
        } else {
            posts.filter { it.tags.contains(selectedTagFilter) || it.description.contains(selectedTagFilter!!) }
                .sortedByDescending { it.isFeatured }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section Header & View Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.DynamicFeed,
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Visual Service Showcase",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimaryLight
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BrandGreen.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${posts.size}",
                            color = BrandGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Grid / Feed Switcher
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(modifier = Modifier.padding(2.dp)) {
                        IconButton(
                            onClick = { isGridView = false },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Filled.ViewStream,
                                contentDescription = "Feed View",
                                tint = if (!isGridView) BrandGreen else TextSecondaryLight,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { isGridView = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Filled.GridView,
                                contentDescription = "Grid View",
                                tint = if (isGridView) BrandGreen else TextSecondaryLight,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Explore experiences, signature rituals, and service packages from ${business.name}.",
                fontSize = 12.sp,
                color = TextSecondaryLight
            )

            // Hashtag Quick Filters
            if (allTags.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedTagFilter == null,
                            onClick = { selectedTagFilter = null },
                            label = { Text("All", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(allTags) { tag ->
                        FilterChip(
                            selected = selectedTagFilter == tag,
                            onClick = { selectedTagFilter = if (selectedTagFilter == tag) null else tag },
                            label = { Text(tag, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (isGridView) {
                // 2-Column Visual Grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val chunked = filteredPosts.chunked(2)
                    chunked.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { post ->
                                Box(modifier = Modifier.weight(1f)) {
                                    ServicePostGridItem(
                                        business = business,
                                        post = post,
                                        onClick = { onPostClick(post) },
                                        onLike = { onLikePost(post) }
                                    )
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                // Social Media Feed Style Cards
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    filteredPosts.forEach { post ->
                        ServicePostCard(
                            business = business,
                            post = post,
                            onLike = { onLikePost(post) },
                            onSave = { onSavePost(post) },
                            onShare = { onSharePost(post) },
                            onCta = { onCtaClick(post) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Grid Tile for Service Post
 */
@Composable
private fun ServicePostGridItem(
    business: Business,
    post: ServicePost,
    onClick: () -> Unit,
    onLike: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        border = if (post.isFeatured) androidx.compose.foundation.BorderStroke(1.5.dp, BrandGold) else null
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Image(
                    painter = painterResource(id = post.imageRes ?: business.imageRes),
                    contentDescription = post.serviceName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Featured Star
                if (post.isFeatured) {
                    Surface(
                        color = BrandGold,
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            "⭐",
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                // Discount Badge
                post.discountBadge?.let { badge ->
                    Surface(
                        color = BrandGold,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            badge,
                            color = Color.Black,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                // Duration Overlay
                post.duration?.let { dur ->
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            dur,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = post.serviceName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${post.price} ${post.currency}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = BrandGreen
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.clickable { onLike() }
                    ) {
                        Icon(
                            if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (post.isLiked) Color(0xFFE53935) else TextSecondaryLight,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            "${post.likesCount}",
                            fontSize = 10.5.sp,
                            color = TextSecondaryLight
                        )
                    }
                }
            }
        }
    }
}

/**
 * Social Media Feed Style Card for Service Post (EthioSpot Branded)
 */
@Composable
private fun ServicePostCard(
    business: Business,
    post: ServicePost,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onCta: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var isLikedLocal by remember(post.isLiked) { mutableStateOf(post.isLiked) }
    var likesCountLocal by remember(post.likesCount) { mutableIntStateOf(post.likesCount) }
    var isSavedLocal by remember(post.isSaved) { mutableStateOf(post.isSaved) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = if (post.isFeatured) androidx.compose.foundation.BorderStroke(1.5.dp, BrandGold) else androidx.compose.foundation.BorderStroke(0.5.dp, BorderLight)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Post Author Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = BrandGreen,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                business.name.firstOrNull()?.toString() ?: "E",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = business.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TextPrimaryLight
                            )
                            if (business.verified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Filled.Verified,
                                    contentDescription = "Verified",
                                    tint = BrandGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Text(
                            text = "${post.createdAt} · Service Spotlight",
                            fontSize = 10.5.sp,
                            color = TextSecondaryLight
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (post.isFeatured) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = BrandGold
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⭐ Featured", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = TextSecondaryLight, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Post Hero Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(id = post.imageRes ?: business.imageRes),
                    contentDescription = post.serviceName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Top Overlays: Duration & Discount Ribbon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    post.duration?.let { dur ->
                        Surface(
                            color = Color.Black.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.AccessTime, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(dur, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    } ?: Spacer(modifier = Modifier.width(1.dp))

                    post.discountBadge?.let { discount ->
                        Surface(
                            color = BrandGold,
                            shape = RoundedCornerShape(6.dp),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = Color.Black, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(discount, color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Interactive Social Action Icons Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Like Action
                    IconButton(
                        onClick = {
                            isLikedLocal = !isLikedLocal
                            likesCountLocal = if (isLikedLocal) likesCountLocal + 1 else (likesCountLocal - 1).coerceAtLeast(0)
                            onLike()
                        }
                    ) {
                        Icon(
                            imageVector = if (isLikedLocal) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLikedLocal) Color(0xFFE53935) else TextPrimaryLight,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Direct CTA Quick Icon
                    IconButton(onClick = onCta) {
                        Icon(
                            imageVector = when (post.ctaType) {
                                ServicePostCta.CALL -> Icons.Filled.Phone
                                ServicePostCta.WHATSAPP -> Icons.Filled.Chat
                                ServicePostCta.GET_QUOTE -> Icons.Filled.RequestQuote
                                ServicePostCta.GET_DIRECTIONS -> Icons.Filled.Directions
                                else -> Icons.Filled.CalendarMonth
                            },
                            contentDescription = post.ctaType.label,
                            tint = BrandGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Share Action
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share",
                            tint = TextPrimaryLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Bookmark / Save Action
                IconButton(
                    onClick = {
                        isSavedLocal = !isSavedLocal
                        onSave()
                    }
                ) {
                    Icon(
                        imageVector = if (isSavedLocal) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (isSavedLocal) BrandGoldDark else TextPrimaryLight,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Post Details & Caption Area
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Social Proof Line
                Text(
                    text = "Liked by $likesCountLocal people · ${post.sharesCount} shares",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = TextPrimaryLight
                )

                // Service Name & Price Heading
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = post.serviceName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = TextPrimaryLight,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BrandGreen.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${post.price} ${post.currency}",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            color = BrandGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Description Caption
                Text(
                    text = post.description,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Shareable Deep Link
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            clipboardManager.setText(AnnotatedString("https://ethiospot.et/post/${post.id}"))
                            Toast.makeText(context, "Post link copied to clipboard!", Toast.LENGTH_SHORT).show()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Link, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(14.dp))
                            Text("ethiospot.et/post/${post.id}", fontSize = 11.sp, color = BrandGreen, fontWeight = FontWeight.Medium)
                        }
                        Text("Copy Link", fontSize = 10.sp, color = TextSecondaryLight, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Primary One-Touch CTA Button
                Button(
                    onClick = onCta,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (post.ctaType) {
                            ServicePostCta.WHATSAPP -> Color(0xFF25D366)
                            ServicePostCta.CALL -> BrandGreen
                            else -> BrandGreen
                        }
                    )
                ) {
                    Icon(
                        imageVector = when (post.ctaType) {
                            ServicePostCta.CALL -> Icons.Filled.Phone
                            ServicePostCta.WHATSAPP -> Icons.Filled.Chat
                            ServicePostCta.GET_QUOTE -> Icons.Filled.RequestQuote
                            ServicePostCta.GET_DIRECTIONS -> Icons.Filled.Directions
                            else -> Icons.Filled.CalendarMonth
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = post.ctaCustomText ?: post.ctaType.label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/**
 * Service Post Detail Dialog Modal
 */
@Composable
private fun ServicePostDetailDialog(
    business: Business,
    post: ServicePost,
    onDismiss: () -> Unit,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onCta: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Service Post",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                ServicePostCard(
                    business = business,
                    post = post,
                    onLike = onLike,
                    onSave = onSave,
                    onShare = onShare,
                    onCta = onCta
                )
            }
        }
    }
}

/**
 * Prominent Unclaimed Business Discovery & Claim Banner
 */
@Composable
private fun UnclaimedBusinessClaimBanner(
    business: Business,
    onClaim: () -> Unit,
    onLearnMore: () -> Unit
) {
    val isPendingReview = business.claimState == ListingClaimState.CLAIM_REQUESTED
    val sourceName = business.source?.sourceName ?: "Ethiopian Business Directory Index"
    val confidencePct = business.source?.confidenceScore ?: 90

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPendingReview) Color(0xFFFFFBEB) else Color(0xFFF0FDF4)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            if (isPendingReview) Color(0xFFFDE68A) else Color(0xFFBBF7D0)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("unclaimed_discovery_banner")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Provenance Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPendingReview) Color(0xFFFEF3C7) else Color(0xFFDCFCE7)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isPendingReview) Icons.Filled.HourglassTop else Icons.Filled.Storefront,
                            contentDescription = null,
                            tint = if (isPendingReview) Color(0xFFB45309) else BrandGreenDark,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPendingReview) "CLAIM UNDER AUDIT" else "DISCOVERED LISTING",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isPendingReview) Color(0xFFB45309) else BrandGreenDark
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.8f)
                ) {
                    Text(
                        text = "Confidence: $confidencePct%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondaryLight,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Headline & Description
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isPendingReview) "Ownership Claim In Progress" else "Is this your business?",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryLight
                )
                Text(
                    text = if (isPendingReview) {
                        "A verification claim for ${business.name} has been submitted and is currently being audited by EthioSpot compliance against regional registers."
                    } else {
                        "Claim this listing to update business information, photos, opening hours, showcase products, and post Instagram-style service updates."
                    },
                    fontSize = 12.5.sp,
                    color = TextSecondaryLight,
                    lineHeight = 17.sp
                )
                Text(
                    text = "Discovered via $sourceName · Source ID: ${business.source?.externalId ?: "ET-LEGIT-DIR"}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = BrandGreenDark
                )
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onLearnMore,
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(15.dp), tint = BrandGreenDark)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("How Claiming Works", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BrandGreenDark)
                }

                if (!isPendingReview) {
                    Button(
                        onClick = onClaim,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("claim_this_business_btn")
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Claim this Business", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Multi-method Business Claim & Verification Dialog Modal
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClaimBusinessVerificationModal(
    business: Business,
    currentUser: User?,
    onDismiss: () -> Unit,
    onNavigateAuth: () -> Unit,
    onSubmitClaim: (
        claimantName: String,
        claimantPhone: String,
        claimantEmail: String,
        claimantRole: String,
        method: VerificationMethod,
        proofNumber: String,
        notes: String,
        isOtpVerified: Boolean
    ) -> Unit
) {
    var claimantName by remember { mutableStateOf(currentUser?.name ?: "") }
    var claimantPhone by remember { mutableStateOf(currentUser?.phone ?: "") }
    var claimantEmail by remember { mutableStateOf(currentUser?.email ?: "") }
    var claimantRole by remember { mutableStateOf("Owner / Founder") }
    var selectedMethod by remember { mutableStateOf(VerificationMethod.TRADE_LICENSE_TIN) }
    var proofNumber by remember { mutableStateOf("") }
    var attachedDocumentName by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf("") }
    var termsAccepted by remember { mutableStateOf(false) }

    // SMS OTP Flow simulation
    var isSmsSent by remember { mutableStateOf(false) }
    var enteredOtp by remember { mutableStateOf("") }
    var simulatedSmsMessage by remember { mutableStateOf<String?>(null) }
    val isOtpVerified = selectedMethod == VerificationMethod.PHONE_SMS_OTP && (enteredOtp == "849201" || (enteredOtp.length == 6 && isSmsSent))

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = BrandGreenContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Security, contentDescription = null, tint = BrandGreenDark, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Claim & Verify Business", fontWeight = FontWeight.Bold, fontSize = 16.5.sp, color = TextPrimaryLight)
                            Text("Take ownership of ${business.name}", fontSize = 12.sp, color = TextSecondaryLight)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondaryLight)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = BorderLight)
                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Form Content
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Check if User is Authenticated
                    if (currentUser == null) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECACA))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Sign-in Required Before Claiming", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.error)
                                    }
                                    Text(
                                        "To prevent unauthorized claims and secure merchant access, you must be signed in with an EthioSpot account. Once verified, this business listing will be bound to your account profile.",
                                        fontSize = 12.sp,
                                        color = TextPrimaryLight,
                                        lineHeight = 16.sp
                                    )
                                    Button(
                                        onClick = onNavigateAuth,
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Sign In or Register Now", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        // User Profile Confirmation Card
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BrandGreenContainer.copy(alpha = 0.5f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BrandGreen.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = BrandGreenDark, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Authenticated Account", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = BrandGreenDark)
                                        Text("${currentUser.name} (${currentUser.email})", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                                    }
                                    Surface(shape = RoundedCornerShape(4.dp), color = BrandGreen) {
                                        Text("LOGGED IN", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            }
                        }

                        // Business Metadata Card
                        item {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Listing: ${business.name}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                    Text("Category: ${business.category} · ${business.subCity}, ${business.city}", fontSize = 12.sp, color = TextSecondaryLight)
                                    Text("Registered Contact: ${business.phone}", fontSize = 12.sp, color = BrandGreenDark, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        // Claimant Information
                        item {
                            Text("1. Claimant Credentials", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimaryLight)
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = claimantName,
                                onValueChange = { claimantName = it },
                                label = { Text("Your Full Legal Name") },
                                placeholder = { Text("e.g. Dawit Bekele") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = claimantRole,
                                onValueChange = { claimantRole = it },
                                label = { Text("Role at Business") },
                                placeholder = { Text("e.g. Owner, Managing Director, General Manager") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = claimantPhone,
                                    onValueChange = { claimantPhone = it },
                                    label = { Text("Contact Phone") },
                                    placeholder = { Text("0911223344") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                OutlinedTextField(
                                    value = claimantEmail,
                                    onValueChange = { claimantEmail = it },
                                    label = { Text("Official Email") },
                                    placeholder = { Text("name@biz.et") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }

                        // Verification Method Selection
                        item {
                            Text("2. Choose Verification Method", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimaryLight)
                            Spacer(modifier = Modifier.height(6.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                VerificationMethod.values().forEach { method ->
                                    val isSelected = selectedMethod == method
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) BrandGreenContainer else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, BrandGreen) else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedMethod = method }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { selectedMethod = method },
                                                colors = RadioButtonDefaults.colors(selectedColor = BrandGreen)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(method.label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimaryLight)
                                                    if (method == VerificationMethod.PHONE_SMS_OTP) {
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Surface(shape = RoundedCornerShape(4.dp), color = BrandGreen) {
                                                            Text("INSTANT", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                                        }
                                                    }
                                                }
                                                Text(method.description, fontSize = 11.5.sp, color = TextSecondaryLight)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Method-Specific Inputs
                        item {
                            Text("3. Verification Proof Details", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimaryLight)
                            Spacer(modifier = Modifier.height(6.dp))

                            when (selectedMethod) {
                                VerificationMethod.TRADE_LICENSE_TIN -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = proofNumber,
                                            onValueChange = { proofNumber = it },
                                            label = { Text("TIN or Commercial License Number") },
                                            placeholder = { Text("e.g. TIN-00482910") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp)
                                        )

                                        Button(
                                            onClick = {
                                                attachedDocumentName = "${business.slug}_trade_license_cert.pdf"
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (attachedDocumentName != null) BrandGreenContainer else MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = if (attachedDocumentName != null) BrandGreenDark else TextPrimaryLight
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (attachedDocumentName != null) "✓ Attached: $attachedDocumentName" else "Upload Scanned License / TIN PDF",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                VerificationMethod.PHONE_SMS_OTP -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "We will send an instant SMS verification code to the registered listing phone number: ${business.phone}",
                                            fontSize = 12.sp,
                                            color = TextSecondaryLight
                                        )

                                        Button(
                                            onClick = {
                                                isSmsSent = true
                                                simulatedSmsMessage = "EthioSpot SMS to ${business.phone}: Your verification OTP is 849201. Valid for 10 min."
                                                enteredOtp = "849201"
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isSmsSent) "Resend Code to ${business.phone}" else "Send SMS Verification Code",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        if (simulatedSmsMessage != null) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFEFF6FF),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(simulatedSmsMessage ?: "", fontSize = 11.5.sp, color = Color(0xFF1E40AF), fontWeight = FontWeight.Medium)
                                                }
                                            }
                                        }

                                        if (isSmsSent) {
                                            OutlinedTextField(
                                                value = enteredOtp,
                                                onValueChange = { enteredOtp = it },
                                                label = { Text("6-digit SMS OTP Code") },
                                                placeholder = { Text("e.g. 849201") },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp)
                                            )

                                            if (isOtpVerified) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = BrandGreenContainer
                                                ) {
                                                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BrandGreenDark, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("✓ Phone OTP Verified! Instant ownership will be granted.", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = BrandGreenDark)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                VerificationMethod.BUSINESS_EMAIL_DOMAIN -> {
                                    OutlinedTextField(
                                        value = proofNumber,
                                        onValueChange = { proofNumber = it },
                                        label = { Text("Corporate Domain Email") },
                                        placeholder = { Text("e.g. manager@company.et") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }

                                VerificationMethod.COMMERCIAL_LEASE_UTILITY -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = proofNumber,
                                            onValueChange = { proofNumber = it },
                                            label = { Text("Utility / Lease Account Reference") },
                                            placeholder = { Text("e.g. EEU-METER-99201") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        Button(
                                            onClick = { attachedDocumentName = "${business.slug}_utility_bill.pdf" },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = TextPrimaryLight),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (attachedDocumentName != null) "✓ Attached: $attachedDocumentName" else "Upload Lease / Stamped Bill", fontSize = 12.sp)
                                        }
                                    }
                                }

                                VerificationMethod.GOVERNMENT_ID_AUTHORIZATION -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = proofNumber,
                                            onValueChange = { proofNumber = it },
                                            label = { Text("National ID / Passport Number") },
                                            placeholder = { Text("e.g. ET-ID-884920") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        Button(
                                            onClick = { attachedDocumentName = "${business.slug}_owner_id_proxy.pdf" },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = TextPrimaryLight),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (attachedDocumentName != null) "✓ Attached: $attachedDocumentName" else "Upload ID / Proxy Letter", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        // Additional Notes
                        item {
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Additional Notes for Verification Team (Optional)") },
                                placeholder = { Text("e.g. Branch manager since 2022") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }

                        // Legal Owner Certification Checkbox
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { termsAccepted = !termsAccepted },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = termsAccepted,
                                    onCheckedChange = { termsAccepted = it },
                                    colors = CheckboxDefaults.colors(checkedColor = BrandGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "I certify that I am the authorized owner or legal representative of this business on EthioSpot.",
                                    fontSize = 11.5.sp,
                                    color = TextPrimaryLight,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderLight)
                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondaryLight)
                    }

                    if (currentUser != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        val isSubmitEnabled = claimantName.isNotBlank() && claimantPhone.isNotBlank() && termsAccepted &&
                                (selectedMethod != VerificationMethod.PHONE_SMS_OTP || isOtpVerified)

                        Button(
                            onClick = {
                                onSubmitClaim(
                                    claimantName,
                                    claimantPhone,
                                    claimantEmail,
                                    claimantRole,
                                    selectedMethod,
                                    if (selectedMethod == VerificationMethod.PHONE_SMS_OTP) "SMS-OTP-849201" else (proofNumber.ifBlank { attachedDocumentName ?: "DOC-ATTACHED" }),
                                    notes,
                                    isOtpVerified
                                )
                            },
                            enabled = isSubmitEnabled,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("submit_claim_request_btn")
                        ) {
                            Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isOtpVerified) "Complete Instant Claim" else "Submit Claim for Review",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Educational Dialog explaining how EthioSpot Business Discovery & Claim Verification Works
 */
@Composable
private fun VerificationInfoDialog(
    business: Business,
    onDismiss: () -> Unit,
    onStartClaim: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = BrandGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text("How Verification Works", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "EthioSpot maintains a trusted, accurate business directory across all Ethiopian regions through a transparent 4-stage lifecycle:",
                    fontSize = 12.5.sp,
                    color = TextPrimaryLight
                )

                // 4-stage lifecycle breakdown
                LifecycleStageRow(
                    step = "1",
                    title = "Discovery & Aggregation",
                    desc = "Listings discovered from official trade sources, public registries, and maps with confidence scoring."
                )
                LifecycleStageRow(
                    step = "2",
                    title = "Owner Claim Request",
                    desc = "Legitimate business owners initiate a claim with TIN, Trade License, or Phone SMS OTP."
                )
                LifecycleStageRow(
                    step = "3",
                    title = "Compliance Audit",
                    desc = "Our moderation team audits registration records and confirms identity within 24 hours."
                )
                LifecycleStageRow(
                    step = "4",
                    title = "Verified Owner Status",
                    desc = "Merchant gains full access to Service Posts, Special Offers, Products, Opening Hours, and analytics."
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onStartClaim,
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
            ) {
                Text("Start Claim Process")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun LifecycleStageRow(
    step: String,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = BrandGreenContainer,
            modifier = Modifier.size(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(step, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGreenDark)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = TextPrimaryLight)
            Text(desc, fontSize = 11.sp, color = TextSecondaryLight, lineHeight = 15.sp)
        }
    }
}
