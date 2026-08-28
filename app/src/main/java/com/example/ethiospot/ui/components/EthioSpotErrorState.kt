package com.example.ethiospot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.*

/**
 * 11. Reusable EthioSpot ErrorState Component
 * Displays a friendly error message and a retry action button.
 */
@Composable
fun EthioSpotErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Something went wrong",
    isDark: Boolean = false,
    testTag: String = "error_state_view"
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(EthioSpotSpacing.xl)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(StatusError.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = "Error icon",
                tint = StatusError,
                modifier = Modifier.size(32.dp)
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
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDark) TextSecondaryDark else TextSecondaryLight,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = EthioSpotSpacing.base)
        )

        Spacer(modifier = Modifier.height(EthioSpotSpacing.lg))

        EthioSpotPrimaryButton(
            text = "Try Again",
            onClick = onRetry,
            icon = Icons.Filled.Refresh,
            modifier = Modifier.widthIn(max = 200.dp),
            height = EthioSpotTouchTargets.buttonHeightCompact,
            testTag = "error_retry_button"
        )
    }
}
