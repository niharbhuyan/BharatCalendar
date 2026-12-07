package com.example.ads

import com.example.BuildConfig

enum class AdMobFormat(
    val displayName: String,
    val placementSummary: String,
    val productionUnitId: String,
    val debugTestUnitId: String
) {
    BANNER(
        displayName = "Adaptive Banner",
        placementSummary = "Docked cleanly above bottom navigation",
        productionUnitId = AdMobConfig.PROD_BANNER_UNIT_ID,
        debugTestUnitId = AdMobConfig.TEST_BANNER_UNIT_ID
    ),
    INTERSTITIAL(
        displayName = "Interstitial",
        placementSummary = "Cooldown-paced natural tab transitions (2+ min apart)",
        productionUnitId = AdMobConfig.PROD_INTERSTITIAL_UNIT_ID,
        debugTestUnitId = AdMobConfig.TEST_INTERSTITIAL_UNIT_ID
    ),
    REWARDED(
        displayName = "Rewarded Video",
        placementSummary = "Optional user-initiated support & bonus tools",
        productionUnitId = AdMobConfig.PROD_REWARDED_UNIT_ID,
        debugTestUnitId = AdMobConfig.TEST_REWARDED_UNIT_ID
    ),
    REWARDED_INTERSTITIAL(
        displayName = "Rewarded Interstitial",
        placementSummary = "Optional bonus unlock with clear preview",
        productionUnitId = AdMobConfig.PROD_REWARDED_INTERSTITIAL_UNIT_ID,
        debugTestUnitId = AdMobConfig.TEST_REWARDED_INTERSTITIAL_UNIT_ID
    ),
    NATIVE(
        displayName = "Native Advanced",
        placementSummary = "Blended Material 3 card inside scrollable feeds",
        productionUnitId = AdMobConfig.PROD_NATIVE_UNIT_ID,
        debugTestUnitId = AdMobConfig.TEST_NATIVE_UNIT_ID
    ),
    APP_OPEN(
        displayName = "App Open",
        placementSummary = "Foreground resume after extended idle (4+ hr cap)",
        productionUnitId = AdMobConfig.PROD_APP_OPEN_UNIT_ID,
        debugTestUnitId = AdMobConfig.TEST_APP_OPEN_UNIT_ID
    )
}

/**
 * Centralized Google AdMob publisher configuration for Bharat Calendar.
 *
 * - Production Release builds automatically serve the publisher's live AdMob App ID & 6 Ad Units.
 * - Debug builds automatically use Google's official sample test Ad Unit IDs to prevent accidental
 *   invalid-traffic policy strikes during emulator/local development.
 */
object AdMobConfig {
    const val APP_ID = "ca-app-pub-4880243637225183~3879669593"
    const val PUBLISHER_ID = "pub-4880243637225183"
    const val APP_ADS_TXT_LINE = "google.com, pub-4880243637225183, DIRECT, f08c47fec0942fa0"

    // Publisher production Ad Unit IDs (active automatically in Release builds)
    const val PROD_BANNER_UNIT_ID = "ca-app-pub-4880243637225183/1404328300"
    const val PROD_INTERSTITIAL_UNIT_ID = "ca-app-pub-4880243637225183/6314261247"
    const val PROD_REWARDED_UNIT_ID = "ca-app-pub-4880243637225183/5152001620"
    const val PROD_REWARDED_INTERSTITIAL_UNIT_ID = "ca-app-pub-4880243637225183/8067481561"
    const val PROD_NATIVE_UNIT_ID = "ca-app-pub-4880243637225183/2890021557"
    const val PROD_APP_OPEN_UNIT_ID = "ca-app-pub-4880243637225183/2086854582"

    // Official Google AdMob sample test Ad Unit IDs (used safely in Debug builds)
    const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    const val TEST_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    const val TEST_REWARDED_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/5354046379"
    const val TEST_NATIVE_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
    const val TEST_APP_OPEN_UNIT_ID = "ca-app-pub-3940256099942544/9257395921"

    // Play Policy–compliant ad frequency caps
    const val INTERSTITIAL_COOLDOWN_MS = 120_000L // At least 2 minutes between interstitials
    const val INTERSTITIAL_MIN_TAB_SWITCHES = 3
    const val APP_OPEN_COOLDOWN_MS = 4 * 60 * 60 * 1000L // 4 hours between app-open ads
    const val APP_OPEN_AD_EXPIRY_MS = 4 * 60 * 60 * 1000L // AdMob recommends <= 4 hours cache age

    fun resolveUnitId(
        format: AdMobFormat,
        isDebugBuild: Boolean = BuildConfig.DEBUG
    ): String {
        return if (isDebugBuild) format.debugTestUnitId else format.productionUnitId
    }

    fun canShowInterstitial(
        nowMs: Long,
        lastShownMs: Long,
        tabSwitchCount: Int
    ): Boolean {
        if (tabSwitchCount < INTERSTITIAL_MIN_TAB_SWITCHES) return false
        if (lastShownMs > 0L && (nowMs - lastShownMs) < INTERSTITIAL_COOLDOWN_MS) return false
        return true
    }

    fun canShowAppOpen(
        nowMs: Long,
        lastShownMs: Long,
        adLoadedAtMs: Long
    ): Boolean {
        if (adLoadedAtMs <= 0L) return false
        if ((nowMs - adLoadedAtMs) > APP_OPEN_AD_EXPIRY_MS) return false
        if (lastShownMs > 0L && (nowMs - lastShownMs) < APP_OPEN_COOLDOWN_MS) return false
        return true
    }
}
