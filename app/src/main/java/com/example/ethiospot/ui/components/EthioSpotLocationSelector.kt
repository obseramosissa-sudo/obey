package com.example.ethiospot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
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
import com.example.ethiospot.ui.theme.*

/**
 * 12. Reusable EthioSpot LocationSelector
 * Displays current active Ethiopian city / sub-city with quick dropdown or bottom sheet trigger.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EthioSpotLocationSelector(
    selectedCity: String,
    onCitySelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    availableCities: List<String> = listOf("All Ethiopia", "Addis Ababa", "Hawassa", "Bishoftu", "Bahir Dar", "Gondar", "Adama", "Mekelle", "Dire Dawa"),
    subCity: String? = null,
    isDark: Boolean = false,
    onCurrentLocationClick: (() -> Unit)? = null
) {
    var showSheet by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .clip(EthioSpotShapes.pill)
            .clickable { showSheet = true }
            .testTag("location_selector_trigger"),
        shape = EthioSpotShapes.pill,
        color = if (isDark) CardDarkElevated else Color(0xFFE8F5E9),
        border = EthioSpotBorders.subtle(isDark)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = if (isDark) BrandGreenLight else BrandGreen,
                modifier = Modifier.size(16.dp)
            )

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = if (subCity != null && subCity.isNotBlank()) "$selectedCity, $subCity" else selectedCity,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = if (isDark) OnBrandGreenContainerDark else OnBrandGreenContainer
            )

            Spacer(modifier = Modifier.width(2.dp))

            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Select Location",
                tint = if (isDark) BrandGreenLight else BrandGreen,
                modifier = Modifier.size(16.dp)
            )
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            containerColor = if (isDark) CardDark else Color.White,
            shape = EthioSpotShapes.extraLarge
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = EthioSpotSpacing.xl, vertical = EthioSpotSpacing.md)
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Region / City",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) TextPrimaryDark else TextPrimaryLight
                    )

                    if (onCurrentLocationClick != null) {
                        TextButton(
                            onClick = {
                                onCurrentLocationClick()
                                showSheet = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isDark) BrandGreenLight else BrandGreen
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Near Me",
                                color = if (isDark) BrandGreenLight else BrandGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(EthioSpotSpacing.base))

                availableCities.forEach { city ->
                    val isSelected = (city == "All Ethiopia" && selectedCity.isBlank()) || city.equals(selectedCity, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(EthioSpotShapes.medium)
                            .clickable {
                                onCitySelected(if (city == "All Ethiopia") "" else city)
                                showSheet = false
                            }
                            .testTag("location_city_option_${city.lowercase().replace(' ', '_')}"),
                        shape = EthioSpotShapes.medium,
                        color = if (isSelected) {
                            if (isDark) BrandGreenContainerDark else BrandGreenContainer
                        } else {
                            Color.Transparent
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = if (isSelected) (if (isDark) BrandGreenLight else BrandGreen) else (if (isDark) TextSecondaryDark else TextSecondaryLight),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = city,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 15.sp,
                                    color = if (isSelected) {
                                        if (isDark) OnBrandGreenContainerDark else OnBrandGreenContainer
                                    } else {
                                        if (isDark) TextPrimaryDark else TextPrimaryLight
                                    }
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = if (isDark) BrandGreenLight else BrandGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(EthioSpotSpacing.lg))
            }
        }
    }
}
