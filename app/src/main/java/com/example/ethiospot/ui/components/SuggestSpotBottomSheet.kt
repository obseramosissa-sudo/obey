package com.example.ethiospot.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.model.CategoryItem
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val POPULAR_NEIGHBORHOODS = listOf(
    "Bole Medhanialem",
    "Bole Atlas",
    "Bole Rwanda",
    "Kazanchis",
    "Piazza Historical Quarter",
    "Sarbet / Old Airport",
    "Bisrate Gabriel",
    "CMC / Ayat",
    "Gerji",
    "Mekanissa",
    "Mexico Square",
    "Arat Kilo",
    "Meskel Flower",
    "Hawassa Lake View",
    "Bahir Dar Lake Shore",
    "Bishoftu Crater Lakes"
)

val POPULAR_ETHIO_AMENITIES = listOf(
    "Fresh Buna Ceremony",
    "Fast Wi-Fi",
    "Outdoor Seating",
    "Live Ethio-Jazz / Music",
    "Telebirr Accepted",
    "CBE Birr Accepted",
    "Spacious Parking",
    "Fasting / Vegan Menu",
    "Wheelchair Accessible",
    "Takeaway Available"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SuggestSpotBottomSheet(
    categories: List<CategoryItem>,
    onDismiss: () -> Unit,
    onSuccess: (Business) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Form states
    var spotName by remember { mutableStateOf("") }
    var selectedCategorySlug by remember { mutableStateOf(categories.firstOrNull()?.slug ?: "cafes") }
    var selectedCity by remember { mutableStateOf("Addis Ababa") }
    var selectedNeighborhood by remember { mutableStateOf(POPULAR_NEIGHBORHOODS[0]) }
    var customNeighborhood by remember { mutableStateOf("") }
    var landmarkAddress by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var priceLevel by remember { mutableIntStateOf(2) }
    var recommendationReason by remember { mutableStateOf("") }
    val selectedAmenities = remember { mutableStateListOf<String>("Fresh Buna Ceremony", "Telebirr Accepted") }
    var submitterName by remember { mutableStateOf("") }

    // Submission states
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var submittedSpot by remember { mutableStateOf<Business?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier
            .fillMaxHeight(0.92f)
            .testTag("suggest_spot_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BrandGreenContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddLocationAlt,
                            contentDescription = null,
                            tint = BrandGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Suggest a Spot",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Add an authentic Ethiopian place to the directory",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            sheetState.hide()
                            onDismiss()
                        }
                    },
                    modifier = Modifier.testTag("close_suggest_sheet_btn")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            if (submittedSpot != null) {
                // SUCCESS VIEW
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(BrandGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = BrandGreen,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Spot Suggested Successfully!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Thank you for spotlighting \"${submittedSpot?.name}\"! It has been added to our pending directory queue for review.",
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandGreenContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = BrandGreen)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = submittedSpot?.name ?: "",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = OnBrandGreenContainer
                                )
                                Text(
                                    text = "${submittedSpot?.category} • ${submittedSpot?.address}",
                                    fontSize = 12.sp,
                                    color = OnBrandGreenContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                submittedSpot = null
                                spotName = ""
                                landmarkAddress = ""
                                phoneNumber = ""
                                recommendationReason = ""
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("suggest_another_spot_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Suggest Another")
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    sheetState.hide()
                                    onDismiss()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("done_suggest_spot_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Done")
                        }
                    }
                }
            } else {
                // FORM VIEW
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(vertical = 12.dp)
                ) {
                    if (errorMessage != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = errorMessage!!,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }

                    // 1. Spot Name
                    Text(
                        text = "Spot / Business Name *",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = spotName,
                        onValueChange = {
                            spotName = it
                            errorMessage = null
                        },
                        placeholder = { Text("e.g. Arsho Buna House, Habesha Art Craft") },
                        leadingIcon = {
                            Icon(Icons.Filled.Store, contentDescription = null, tint = BrandGreen)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("suggest_spot_name_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Category Selection
                    Text(
                        text = "Category *",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.forEach { cat ->
                            val isSelected = selectedCategorySlug == cat.slug
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategorySlug = cat.slug },
                                label = { Text("${cat.icon} ${cat.name}", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandGreen,
                                    selectedLabelColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Location (City & Subcity/Neighborhood)
                    Text(
                        text = "Neighborhood / Area *",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        POPULAR_NEIGHBORHOODS.take(8).forEach { hood ->
                            val isSelected = selectedNeighborhood == hood
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedNeighborhood = hood
                                    customNeighborhood = ""
                                },
                                label = { Text(hood, fontSize = 11.sp) },
                                shape = RoundedCornerShape(10.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customNeighborhood,
                        onValueChange = {
                            customNeighborhood = it
                            if (it.isNotBlank()) selectedNeighborhood = it
                        },
                        placeholder = { Text("Or enter custom neighborhood / district…") },
                        leadingIcon = {
                            Icon(Icons.Filled.LocationCity, contentDescription = null, tint = BrandGreen)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("suggest_custom_neighborhood_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Specific Landmark / Street Address
                    Text(
                        text = "Address & Nearby Landmark *",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = landmarkAddress,
                        onValueChange = {
                            landmarkAddress = it
                            errorMessage = null
                        },
                        placeholder = { Text("e.g. Next to Edna Mall, behind Medhanialem Mall") },
                        leadingIcon = {
                            Icon(Icons.Filled.Place, contentDescription = null, tint = BrandGreen)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("suggest_landmark_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 5. Price Range
                    Text(
                        text = "Price Tier",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            1 to "$ (Budget / Affordable)",
                            2 to "$$ (Moderate / Standard)",
                            3 to "$$$ (Premium / Upscale)"
                        ).forEach { (tier, label) ->
                            val isSelected = priceLevel == tier
                            FilterChip(
                                selected = isSelected,
                                onClick = { priceLevel = tier },
                                label = { Text(label, fontSize = 11.5.sp) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandGreen,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 6. Phone / Contact (Optional)
                    Text(
                        text = "Phone Number (Optional)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        placeholder = { Text("+251 91 123 4567") },
                        leadingIcon = {
                            Icon(Icons.Filled.Phone, contentDescription = null, tint = BrandGreen)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("suggest_phone_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 7. Spot Highlights & Amenities
                    Text(
                        text = "Highlights & Features",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        POPULAR_ETHIO_AMENITIES.forEach { amenity ->
                            val isSelected = selectedAmenities.contains(amenity)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) selectedAmenities.remove(amenity)
                                    else selectedAmenities.add(amenity)
                                },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                } else null,
                                label = { Text(amenity, fontSize = 11.5.sp) },
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 8. Why do you recommend this spot?
                    Text(
                        text = "Why do you recommend this spot? (Description)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = recommendationReason,
                        onValueChange = { recommendationReason = it },
                        placeholder = { Text("Tell the community what makes this spot special, best dishes, buna quality, or vibe…") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("suggest_description_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 9. Your Name (Optional for attribution)
                    Text(
                        text = "Your Name or Handle (Optional)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = submitterName,
                        onValueChange = { submitterName = it },
                        placeholder = { Text("e.g. Almaz, Yohannes, or Anonymous Local") },
                        leadingIcon = {
                            Icon(Icons.Filled.PersonOutline, contentDescription = null, tint = BrandGreen)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("suggest_submitter_input")
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Submit Button
                    Button(
                        onClick = {
                            if (spotName.trim().isBlank()) {
                                errorMessage = "Please enter the spot or business name"
                                return@Button
                            }
                            if (landmarkAddress.trim().isBlank()) {
                                errorMessage = "Please enter an address or nearby landmark"
                                return@Button
                            }

                            isSubmitting = true
                            errorMessage = null

                            coroutineScope.launch {
                                delay(400) // smooth feel
                                val category = categories.find { it.slug == selectedCategorySlug }?.name ?: "Cafés & Coffee"
                                val neighborhood = customNeighborhood.ifBlank { selectedNeighborhood }
                                val fullAddress = "$landmarkAddress, $neighborhood, $selectedCity"

                                val result = EthioSpotRepository.addPendingListing(
                                    name = spotName.trim(),
                                    category = category,
                                    categorySlug = selectedCategorySlug,
                                    city = selectedCity,
                                    address = fullAddress,
                                    phone = phoneNumber.trim().ifBlank { "+251 11 000 0000" },
                                    website = "https://ethiospot.com",
                                    description = recommendationReason.trim().ifBlank {
                                        "Community recommended spot in $neighborhood known for authentic local hospitality."
                                    },
                                    priceLevel = priceLevel,
                                    lat = 9.005401 + (Math.random() - 0.5) * 0.02,
                                    lng = 38.763611 + (Math.random() - 0.5) * 0.02,
                                    tags = listOf("Community Suggestion", selectedCategorySlug, neighborhood),
                                    amenities = selectedAmenities.toList(),
                                    user = null
                                )

                                isSubmitting = false
                                result.onSuccess { biz ->
                                    submittedSpot = biz
                                    onSuccess(biz)
                                }.onFailure { err ->
                                    errorMessage = err.message ?: "Failed to submit spot"
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_suggest_spot_btn")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Submitting Suggestion...", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Submit Spot Suggestion", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                }
            }
        }
    }
}
