package com.example.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.FilledTonalButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ads.AdMobConfig
import com.example.ads.AdMobFormat
import com.example.ads.BharatAdsManager
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/**
 * Anchored adaptive Banner Ad slot docked cleanly with visual separation above the bottom bar.
 * Collapses smoothly to 0.dp while loading or if offline so there is never an empty blank gap.
 */
@Composable
fun AdaptiveBannerAdSlot(
    modifier: Modifier = Modifier
) {
    if (LocalInspectionMode.current) return
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val adStatus by BharatAdsManager.status.collectAsStateWithLifecycle()
    var isAdLoaded by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admob_adaptive_banner_slot")
    ) {
        val availableWidthDp = maxWidth.value.toInt().coerceAtLeast(320)
        val bannerAdView = remember(availableWidthDp, adStatus.isSdkInitialized) {
            if (!adStatus.isSdkInitialized) {
                null
            } else {
                runCatching {
                    AdView(context).apply {
                        adUnitId = AdMobConfig.resolveUnitId(AdMobFormat.BANNER)
                        setAdSize(
                            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                                context,
                                availableWidthDp
                            )
                        )
                        adListener = object : AdListener() {
                            override fun onAdLoaded() {
                                isAdLoaded = true
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                isAdLoaded = false
                            }
                        }
                        loadAd(AdRequest.Builder().build())
                    }
                }.getOrNull()
            }
        }

        DisposableEffect(bannerAdView, lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> bannerAdView?.resume()
                    Lifecycle.Event.ON_PAUSE -> bannerAdView?.pause()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                bannerAdView?.destroy()
            }
        }

        if (bannerAdView != null) {
            AnimatedVisibility(visible = isAdLoaded) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        AndroidView(
                            factory = { bannerAdView },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Material 3 styled Native Advanced Ad card for scrollable feeds (Calendar & Festivals).
 * Includes mandatory AdMob "Ad" attribution badge and collapses cleanly when unfilled/offline.
 */
@Composable
fun NativeAdFeedCard(
    modifier: Modifier = Modifier
) {
    if (LocalInspectionMode.current) return
    val context = LocalContext.current
    val adStatus by BharatAdsManager.status.collectAsStateWithLifecycle()
    var loadedNativeAd by remember { mutableStateOf<NativeAd?>(null) }

    LaunchedEffect(adStatus.isSdkInitialized) {
        if (adStatus.isSdkInitialized && loadedNativeAd == null) {
            BharatAdsManager.loadNativeAd(
                context = context,
                onLoaded = { nativeAd ->
                    loadedNativeAd?.destroy()
                    loadedNativeAd = nativeAd
                },
                onFailed = { /* Collapse cleanly */ }
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            loadedNativeAd?.destroy()
            loadedNativeAd = null
        }
    }

    val nativeAd = loadedNativeAd ?: return

    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLowest.toArgb()
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val primaryColor = MaterialTheme.colorScheme.primary.toArgb()
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary.toArgb()
    val badgeBgColor = MaterialTheme.colorScheme.tertiaryContainer.toArgb()
    val badgeFgColor = MaterialTheme.colorScheme.onTertiaryContainer.toArgb()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admob_native_feed_card")
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx ->
                buildNativeAdView(
                    context = ctx,
                    nativeAd = nativeAd,
                    surfaceColor = surfaceColor,
                    onSurfaceColor = onSurfaceColor,
                    onSurfaceVariantColor = onSurfaceVariantColor,
                    primaryColor = primaryColor,
                    onPrimaryColor = onPrimaryColor,
                    badgeBgColor = badgeBgColor,
                    badgeFgColor = badgeFgColor
                )
            },
            update = { adView ->
                adView.setNativeAd(nativeAd)
            }
        )
    }
}

private fun buildNativeAdView(
    context: Context,
    nativeAd: NativeAd,
    surfaceColor: Int,
    onSurfaceColor: Int,
    onSurfaceVariantColor: Int,
    primaryColor: Int,
    onPrimaryColor: Int,
    badgeBgColor: Int,
    badgeFgColor: Int
): NativeAdView {
    val density = context.resources.displayMetrics.density
    fun dp(v: Int): Int = (v * density).toInt()

    val adView = NativeAdView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        setBackgroundColor(surfaceColor)
    }

    val root = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(12), dp(14), dp(12))
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val headerRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val adBadge = TextView(context).apply {
        setText(com.example.R.string.ad_badge_label)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        setTypeface(null, Typeface.BOLD)
        setTextColor(badgeFgColor)
        setPadding(dp(8), dp(2), dp(8), dp(2))
        background = GradientDrawable().apply {
            setColor(badgeBgColor)
            cornerRadius = dp(6).toFloat()
        }
    }
    headerRow.addView(adBadge)

    val advertiserView = TextView(context).apply {
        text = nativeAd.advertiser ?: context.getString(com.example.R.string.ad_sponsored_label)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        setTextColor(onSurfaceVariantColor)
        setPadding(dp(8), 0, 0, 0)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }
    headerRow.addView(advertiserView)
    root.addView(headerRow)

    val contentRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(8), 0, dp(8))
    }

    val iconView = ImageView(context).apply {
        layoutParams = LinearLayout.LayoutParams(dp(44), dp(44)).apply {
            marginEnd = dp(12)
        }
        scaleType = ImageView.ScaleType.CENTER_CROP
        if (nativeAd.icon != null) {
            setImageDrawable(nativeAd.icon?.drawable)
            visibility = android.view.View.VISIBLE
        } else {
            visibility = android.view.View.GONE
        }
    }
    contentRow.addView(iconView)

    val textCol = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    val headlineView = TextView(context).apply {
        text = nativeAd.headline.orEmpty()
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        setTypeface(null, Typeface.BOLD)
        setTextColor(onSurfaceColor)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    }
    textCol.addView(headlineView)

    val bodyView = TextView(context).apply {
        text = nativeAd.body.orEmpty()
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        setTextColor(onSurfaceVariantColor)
        setPadding(0, dp(3), 0, 0)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    }
    textCol.addView(bodyView)
    contentRow.addView(textCol)
    root.addView(contentRow)

    val ctaButton = Button(context).apply {
        text = nativeAd.callToAction ?: "Learn More"
        isAllCaps = false
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        setTypeface(null, Typeface.BOLD)
        setTextColor(onPrimaryColor)
        minHeight = dp(48)
        background = GradientDrawable().apply {
            setColor(primaryColor)
            cornerRadius = dp(12).toFloat()
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    root.addView(ctaButton)

    adView.addView(root)
    adView.headlineView = headlineView
    adView.bodyView = bodyView
    adView.callToActionView = ctaButton
    adView.iconView = iconView
    adView.advertiserView = advertiserView
    adView.setNativeAd(nativeAd)
    return adView
}

/**
 * Settings card summarizing AdMob configuration, app-ads.txt verification line,
 * optional user-initiated rewarded support, and UMP privacy consent preferences.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdMobSettingsCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val status by BharatAdsManager.status.collectAsStateWithLifecycle()

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admob_settings_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = "Google AdMob monetization",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Google AdMob & App Verification",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (status.isTestMode) {
                            "Debug Build · Safe Test Ads active (Live IDs activate in Release)"
                        } else {
                            "Release Build · Live Publisher Ad Units active"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (status.isSdkInitialized) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = if (status.isSdkInitialized) "SDK Ready" else "Starting",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "AdMob App ID",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = AdMobConfig.APP_ID,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Text(
                        text = "Configured Ad Units (${AdMobFormat.entries.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    AdMobFormat.entries.forEach { format ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = format.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = format.productionUnitId.substringAfter('/'),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "app-ads.txt (Host at your developer website root)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = AdMobConfig.APP_ADS_TXT_LINE,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                    )
                    Text(
                        text = "URL: ${com.example.ads.PlayPolicyComplianceConfig.generateUrls().adMobAppAdsTxtUrl}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Set your Play Console Developer Website to this public domain (never an ais-dev-*.run.app AI Studio preview URL or Google Sites page).",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(
                                ClipData.newPlainText("app-ads.txt", AdMobConfig.APP_ADS_TXT_LINE)
                            )
                            Toast.makeText(context, "Copied app-ads.txt entry", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("copy_app_ads_txt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Copy app-ads.txt")
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        val hostActivity = activity ?: return@FilledTonalButton
                        BharatAdsManager.showRewarded(
                            activity = hostActivity,
                            onRewardEarned = { amount, _ ->
                                Toast.makeText(
                                    context,
                                    "Thank you for supporting Bharat Calendar (+$amount)",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onUnavailable = {
                                BharatAdsManager.showRewardedInterstitial(
                                    activity = hostActivity,
                                    onRewardEarned = { amount, _ ->
                                        Toast.makeText(
                                            context,
                                            "Thank you for supporting Bharat Calendar (+$amount)",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onUnavailable = {
                                        Toast.makeText(
                                            context,
                                            "Loading next ad — please try again in a moment.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
                        )
                    },
                    modifier = Modifier.testTag("support_watch_rewarded_ad_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolunteerActivism,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (status.totalRewardsEarned > 0) {
                            "Support App (${status.totalRewardsEarned})"
                        } else {
                            "Support App (Optional Ad)"
                        }
                    )
                }

                OutlinedButton(
                    onClick = {
                        val hostActivity = activity ?: return@OutlinedButton
                        BharatAdsManager.showPrivacyOptionsForm(hostActivity) { msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("admob_privacy_options_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PrivacyTip,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Ad Privacy Options")
                }
            }
        }
    }
}
