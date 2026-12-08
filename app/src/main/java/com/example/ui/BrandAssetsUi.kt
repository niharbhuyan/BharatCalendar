package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R

/**
 * Official circular Bharat Calendar logo badge used consistently in the TopAppBar,
 * onboarding language picker, sign-in header, and Settings screen.
 */
@Composable
fun BharatBrandLogoBadge(
    size: Dp = 36.dp,
    borderWidth: Dp = 1.5.dp,
    contentDescription: String? = "Bharat Calendar logo",
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFF012154),
        border = BorderStroke(borderWidth, Color(0xFFE6B84C)),
        shadowElevation = 2.dp,
        modifier = modifier
            .size(size)
            .testTag("bharat_brand_logo_badge")
    ) {
        Image(
            painter = painterResource(id = R.drawable.bharat_calendar_emblem_round),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

/**
 * Subtle, non-interactive heritage watermark rendered behind app content across every tab.
 * Kept at ultra-low opacity (4.5% light / 6% dark) so foreground readability, WCAG contrast,
 * and touch interactions remain 100% crisp and compliant with Google Play UX guidelines.
 */
@Composable
fun BharatAmbientWatermarkLayer(
    modifier: Modifier = Modifier
) {
    val watermarkAlpha = if (isSystemInDarkTheme()) 0.06f else 0.045f
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("bharat_ambient_watermark"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.bharat_calendar_emblem_round),
            contentDescription = null, // Decorative ambient watermark
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(280.dp)
                .alpha(watermarkAlpha)
        )
    }
}

/**
 * Clean brand identity card displayed inside Settings showing the official Play-compliant
 * Bharat Calendar emblem, tagline, and app version.
 */
@Composable
fun BharatBrandIdentityCard(
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("bharat_brand_identity_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BharatBrandLogoBadge(
                size = 60.dp,
                borderWidth = 2.dp,
                contentDescription = "Bharat Calendar official emblem"
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Bharat Calendar",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Daily Vedic Panchang · 22+ Indian Languages",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
