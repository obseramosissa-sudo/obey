package com.example.ethiospot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.*

/**
 * 9. Reusable EthioSpot EmptyState Component
 * Displays an icon container, title, description, and an optional primary CTA button.
 */
@Composable
fun EthioSpotEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.SearchOff,
    actionButtonText: String? = null,
    onActionClick: (() -> Unit)? = null,
    isDark: Boolean = false,
    testTag: String = "empty_state_view"
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(EthioSpotSpacing.xl)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon Circle
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(if (isDark) CardDarkElevated else BrandGreenContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDark) BrandGreenLight else BrandGreen,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(EthioSpotSpacing.base))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = if (isDark) TextPrimaryDark else TextPrimaryLight,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(EthioSpotSpacing.xs))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDark) TextSecondaryDark else TextSecondaryLight,
            fontSize = 13.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = EthioSpotSpacing.base)
        )

        if (actionButtonText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(EthioSpotSpacing.lg))
            EthioSpotPrimaryButton(
                text = actionButtonText,
                onClick = onActionClick,
                modifier = Modifier.widthIn(max = 240.dp),
                height = EthioSpotTouchTargets.buttonHeightCompact,
                testTag = "empty_state_action_btn"
            )
        }
    }
}
