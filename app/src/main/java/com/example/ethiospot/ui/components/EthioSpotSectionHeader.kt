package com.example.ethiospot.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.*

/**
 * 8. Reusable EthioSpot SectionHeader
 * Displays section title, optional subtitle, and interactive action button (e.g., "View All ->")
 */
@Composable
fun EthioSpotSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = "View All",
    onActionClick: (() -> Unit)? = null,
    isDark: Boolean = false,
    testTag: String = "section_header_${title.lowercase().replace(' ', '_')}"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = EthioSpotSpacing.screenHorizontal, vertical = EthioSpotSpacing.sm)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = if (isDark) TextPrimaryDark else TextPrimaryLight
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 12.5.sp,
                    color = if (isDark) TextSecondaryDark else TextSecondaryLight
                )
            }
        }

        if (actionLabel != null && onActionClick != null) {
            Row(
                modifier = Modifier
                    .clickable { onActionClick() }
                    .padding(start = EthioSpotSpacing.sm, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isDark) BrandGreenLight else BrandGreen
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = actionLabel,
                    tint = if (isDark) BrandGreenLight else BrandGreen,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
