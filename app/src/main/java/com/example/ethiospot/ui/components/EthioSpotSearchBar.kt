package com.example.ethiospot.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.*

/**
 * 1. Reusable EthioSpot SearchBar
 * Features:
 * - Glassmorphic / clean elevated container
 * - Integrated Search icon
 * - Location context badge
 * - Clear text button
 * - Filter sheet / dialog trigger button (Tune icon)
 * - Accessible >=48dp touch targets
 */
@Composable
fun EthioSpotSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search spots, coffee, dining, spas...",
    locationContext: String? = null,
    onSearch: ((String) -> Unit)? = null,
    onFilterClick: (() -> Unit)? = null,
    onLocationClick: (() -> Unit)? = null,
    isDark: Boolean = true,
    autoFocus: Boolean = false
) {
    val focusManager = LocalFocusManager.current
    val surfaceColor = if (isDark) Color(0x99183327) else Color.White
    val borderColor = if (isDark) Color(0x408CE4A8) else BorderLight

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(EthioSpotTouchTargets.searchBarHeight)
            .shadow(
                elevation = if (isDark) 0.dp else 3.dp,
                shape = EthioSpotShapes.large,
                spotColor = BrandGreenLight.copy(alpha = 0.15f)
            )
            .clip(EthioSpotShapes.large)
            .border(1.dp, borderColor, EthioSpotShapes.large)
            .testTag("ethiospot_search_bar"),
        color = surfaceColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = EthioSpotSpacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Search Icon
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search icon",
                tint = if (isDark) BrandGreenLight else BrandGreen,
                modifier = Modifier.size(EthioSpotIconSizes.md)
            )

            Spacer(modifier = Modifier.width(EthioSpotSpacing.sm))

            // Optional Location Pill Context
            if (!locationContext.isNullOrBlank()) {
                Surface(
                    shape = EthioSpotShapes.pill,
                    color = if (isDark) Color(0x66224434) else BrandGreenContainer,
                    border = if (isDark) BorderStroke(1.dp, Color(0x408CE4A8)) else null,
                    modifier = Modifier
                        .padding(end = EthioSpotSpacing.xs)
                        .clip(EthioSpotShapes.pill)
                        .clickable(enabled = onLocationClick != null) { onLocationClick?.invoke() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "Location",
                            tint = if (isDark) BrandGreenLight else BrandGreen,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = locationContext,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFE4F8EA) else OnBrandGreenContainer
                        )
                    }
                }
            }

            // Input Field
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDark) TextSecondaryDark else TextSecondaryLight,
                        fontSize = 13.5.sp
                    )
                }

                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = PoppinsFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDark) TextPrimaryDark else TextPrimaryLight
                    ),
                    cursorBrush = SolidColor(if (isDark) BrandGreenLight else BrandGreen),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onSearch?.invoke(query)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_text_input")
                )
            }

            // Clear Button
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                IconButton(
                    onClick = {
                        onQueryChange("")
                        onSearch?.invoke("")
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("search_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = "Clear search",
                        tint = if (isDark) TextSecondaryDark else TextSecondaryLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Filter Action Trigger
            if (onFilterClick != null) {
                IconButton(
                    onClick = onFilterClick,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(EthioSpotShapes.small)
                        .background(if (isDark) Color(0x66224434) else Color(0xFFF1F5F3))
                        .border(1.dp, if (isDark) Color(0x408CE4A8) else BorderLight, EthioSpotShapes.small)
                        .testTag("search_filter_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Open Filters",
                        tint = if (isDark) BrandGreenLight else BrandGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
