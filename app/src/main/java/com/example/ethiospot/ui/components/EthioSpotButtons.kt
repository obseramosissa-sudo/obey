package com.example.ethiospot.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.ui.theme.*

/**
 * 5. Reusable PrimaryButton - Signature Mint Glass Capsule (from Leafora UI mockup)
 * Features:
 * - Pale Mint background (#C6E7B9) with deep forest text (#0D251A)
 * - Trailing arrow icon
 * - Integrated CircularProgressIndicator loading state
 * - Strict >=48dp touch target accessibility
 */
@Composable
fun EthioSpotPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = Icons.AutoMirrored.Filled.ArrowForward,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    height: Dp = EthioSpotTouchTargets.buttonHeight,
    containerColor: Color = BrandMintPill,
    contentColor: Color = OnBrandMintPill,
    shape: RoundedCornerShape = EthioSpotShapes.pill,
    testTag: String = "primary_button"
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .shadow(
                elevation = if (enabled && !isLoading) 6.dp else 0.dp,
                shape = shape,
                spotColor = BrandGreenLight.copy(alpha = 0.4f)
            )
            .clip(shape)
            .clickable(enabled = enabled && !isLoading) { onClick() }
            .testTag(testTag),
        shape = shape,
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.4f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = EthioSpotSpacing.lg),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = contentColor,
                    strokeWidth = 2.5.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(EthioSpotSpacing.sm))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = contentColor
                    )
                    if (trailingIcon != null) {
                        Spacer(modifier = Modifier.width(EthioSpotSpacing.sm))
                        Icon(
                            imageVector = trailingIcon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 6. Reusable SecondaryButton - Frosted Glass Capsule
 * Features:
 * - Translucent forest glass background with soft glowing border
 * - Sage green text
 */
@Composable
fun EthioSpotSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isDark: Boolean = true,
    height: Dp = EthioSpotTouchTargets.buttonHeight,
    shape: RoundedCornerShape = EthioSpotShapes.pill,
    testTag: String = "secondary_button"
) {
    val borderColor = if (isDark) Color(0x668CE4A8) else BrandGreen.copy(alpha = 0.30f)
    val contentColor = if (isDark) BrandGreenLight else BrandGreen
    val surfaceColor = if (isDark) Color(0x66183327) else Color.White.copy(alpha = 0.85f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .clickable(enabled = enabled) { onClick() }
            .testTag(testTag),
        shape = shape,
        color = surfaceColor,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = EthioSpotSpacing.base),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(EthioSpotSpacing.sm))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                color = contentColor
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(EthioSpotSpacing.sm))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

