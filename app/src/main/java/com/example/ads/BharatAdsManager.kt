package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AdMobRuntimeStatus(
    val isSdkInitialized: Boolean = false,
    val isTestMode: Boolean = BuildConfig.DEBUG,
    val isPrivacyOptionsRequired: Boolean = false,
    val interstitialReady: Boolean = false,
    val rewardedReady: Boolean = false,
    val rewardedInterstitialReady: Boolean = false,
    val appOpenReady: Boolean = false,
    val totalRewardsEarned: Int = 0
)

/**
 * Singleton Google Mobile Ads + UMP Consent manager coordinating all 6 AdMob ad formats
 * with Play-Policy–compliant pacing, background initialization, and graceful offline handling.
 */
object BharatAdsManager {
    private const val TAG = "BharatAdsManager"

    private val STALE_VARIATIONS_SEED_NAMES = setOf(
        "variations_seed",
        "variations_seed_new",
        "variations_stamp"
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sdkInitStarted = AtomicBoolean(false)
    private val isShowingFullScreenAd = AtomicBoolean(false)
    private val seedSanitized = AtomicBoolean(false)

    private val _status = MutableStateFlow(AdMobRuntimeStatus())
    val status: StateFlow<AdMobRuntimeStatus> = _status.asStateFlow()

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadedAtMs: Long = 0L

    private var lastInterstitialShownMs: Long = 0L
    private var lastAppOpenShownMs: Long = 0L
    private var tabSwitchCounter: Int = 0
    private var hasCompletedInitialResume: Boolean = false

    fun initializeWithConsent(activity: Activity) {
        val appContext = activity.applicationContext
        scope.launch {
            if (seedSanitized.compareAndSet(false, true)) {
                withContext(Dispatchers.IO) {
                    sanitizeStaleWebViewSeedFiles(appContext)
                }
            }
            if (activity.isFinishing || activity.isDestroyed) return@launch
            runUmpAndStartAds(activity, appContext)
        }
    }

    /**
     * Removes corrupted or unsigned Chromium WebView variations_seed files in the app's
     * dataDir before WebView-backed AdMob/UMP components initialize, preventing
     * `variations_seed_loader.cc: Seed missing signature` failures from stale seed caches.
     */
    internal fun sanitizeStaleWebViewSeedFiles(context: Context): Int {
        var deletedCount = 0
        runCatching {
            val dataDir = context.applicationContext?.dataDir ?: context.dataDir ?: return 0
            val webViewDirs = dataDir.listFiles { file ->
                file.isDirectory && (file.name == "app_webview" || file.name.startsWith("app_webview_"))
            }.orEmpty()

            webViewDirs.forEach { dir ->
                STALE_VARIATIONS_SEED_NAMES.forEach { seedName ->
                    val seedFile = File(dir, seedName)
                    if (seedFile.isFile && seedFile.delete()) {
                        deletedCount++
                    }
                }
            }
        }.onFailure { err ->
            Log.d(TAG, "Skipped WebView variations seed cleanup: ${err.message}")
        }
        return deletedCount
    }

    private fun runUmpAndStartAds(activity: Activity, appContext: Context) {
        runCatching {
            val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
            val params = ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
                .build()

            consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (formError != null) {
                            Log.w(TAG, "UMP consent form skipped/error: ${formError.message}")
                        }
                        updatePrivacyOptionsFlag(consentInformation)
                        if (consentInformation.canRequestAds()) {
                            startMobileAdsSdk(appContext)
                        }
                    }
                },
                { requestError ->
                    Log.w(TAG, "UMP consent update unavailable: ${requestError.message}")
                    updatePrivacyOptionsFlag(consentInformation)
                    startMobileAdsSdk(appContext)
                }
            )

            // If consent was already obtained on a prior session, initialize immediately without waiting.
            if (consentInformation.canRequestAds()) {
                updatePrivacyOptionsFlag(consentInformation)
                startMobileAdsSdk(appContext)
            }
        }.onFailure { err ->
            Log.w(TAG, "UMP initialization skipped; proceeding with MobileAds init", err)
            startMobileAdsSdk(appContext)
        }
    }

    private fun updatePrivacyOptionsFlag(consentInformation: ConsentInformation) {
        val required = consentInformation.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        _status.update { it.copy(isPrivacyOptionsRequired = required) }
    }

    fun showPrivacyOptionsForm(activity: Activity, onComplete: (String) -> Unit) {
        runCatching {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
                if (formError != null) {
                    onComplete("Privacy form not required in your region (${formError.message}).")
                } else {
                    onComplete("Ad privacy preferences updated.")
                }
            }
        }.onFailure {
            onComplete("Ad privacy preferences are managed automatically for your region.")
        }
    }

    private fun startMobileAdsSdk(appContext: Context) {
        if (!sdkInitStarted.compareAndSet(false, true)) return
        scope.launch(Dispatchers.IO) {
            runCatching {
                if (BuildConfig.DEBUG) {
                    val requestConfig = RequestConfiguration.Builder()
                        .setTestDeviceIds(listOf(AdRequest.DEVICE_ID_EMULATOR))
                        .build()
                    MobileAds.setRequestConfiguration(requestConfig)
                }
                MobileAds.initialize(appContext) {
                    scope.launch(Dispatchers.Main) {
                        _status.update { it.copy(isSdkInitialized = true) }
                        preloadInterstitial(appContext)
                        preloadRewarded(appContext)
                        preloadRewardedInterstitial(appContext)
                        preloadAppOpen(appContext)
                    }
                }
            }.onFailure { err ->
                Log.w(TAG, "MobileAds.initialize failed gracefully", err)
            }
        }
    }

    // -------------------------------------------------------------------------
    // 1. Interstitial Ad (cooldown-paced on natural tab switches)
    // -------------------------------------------------------------------------
    fun preloadInterstitial(context: Context) {
        val appContext = context.applicationContext
        if (interstitialAd != null) return
        val unitId = AdMobConfig.resolveUnitId(AdMobFormat.INTERSTITIAL)
        runCatching {
            InterstitialAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        _status.update { it.copy(interstitialReady = true) }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        _status.update { it.copy(interstitialReady = false) }
                        Log.d(TAG, "Interstitial unavailable: ${error.message}")
                    }
                }
            )
        }
    }

    fun onTabTransition(activity: Activity?) {
        tabSwitchCounter += 1
        if (activity == null) return
        val now = System.currentTimeMillis()
        if (!AdMobConfig.canShowInterstitial(now, lastInterstitialShownMs, tabSwitchCounter)) {
            if (interstitialAd == null && _status.value.isSdkInitialized) {
                preloadInterstitial(activity)
            }
            return
        }
        maybeShowInterstitial(activity)
    }

    fun maybeShowInterstitial(activity: Activity): Boolean {
        val ad = interstitialAd ?: run {
            preloadInterstitial(activity)
            return false
        }
        if (!isShowingFullScreenAd.compareAndSet(false, true)) return false

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastInterstitialShownMs = System.currentTimeMillis()
                tabSwitchCounter = 0
                interstitialAd = null
                _status.update { it.copy(interstitialReady = false) }
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd.set(false)
                preloadInterstitial(activity)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreenAd.set(false)
                interstitialAd = null
                _status.update { it.copy(interstitialReady = false) }
                preloadInterstitial(activity)
            }
        }
        ad.show(activity)
        return true
    }

    // -------------------------------------------------------------------------
    // 2. App Open Ad (on returning from background after 4+ hour cap; never on cold launch)
    // -------------------------------------------------------------------------
    fun preloadAppOpen(context: Context) {
        val appContext = context.applicationContext
        if (appOpenAd != null &&
            (System.currentTimeMillis() - appOpenLoadedAtMs) < AdMobConfig.APP_OPEN_AD_EXPIRY_MS
        ) {
            return
        }
        val unitId = AdMobConfig.resolveUnitId(AdMobFormat.APP_OPEN)
        runCatching {
            AppOpenAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        appOpenAd = ad
                        appOpenLoadedAtMs = System.currentTimeMillis()
                        _status.update { it.copy(appOpenReady = true) }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        appOpenAd = null
                        appOpenLoadedAtMs = 0L
                        _status.update { it.copy(appOpenReady = false) }
                        Log.d(TAG, "AppOpen unavailable: ${error.message}")
                    }
                }
            )
        }
    }

    fun onActivityResumed(activity: Activity) {
        // Never interrupt the user's very first cold launch
        if (!hasCompletedInitialResume) {
            hasCompletedInitialResume = true
            return
        }
        val now = System.currentTimeMillis()
        if (!AdMobConfig.canShowAppOpen(now, lastAppOpenShownMs, appOpenLoadedAtMs)) {
            if (_status.value.isSdkInitialized) preloadAppOpen(activity)
            return
        }
        val ad = appOpenAd ?: return
        if (!isShowingFullScreenAd.compareAndSet(false, true)) return

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastAppOpenShownMs = System.currentTimeMillis()
                appOpenAd = null
                appOpenLoadedAtMs = 0L
                _status.update { it.copy(appOpenReady = false) }
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd.set(false)
                preloadAppOpen(activity)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreenAd.set(false)
                appOpenAd = null
                appOpenLoadedAtMs = 0L
                _status.update { it.copy(appOpenReady = false) }
                preloadAppOpen(activity)
            }
        }
        ad.show(activity)
    }

    // -------------------------------------------------------------------------
    // 3. Rewarded Ad (optional user-initiated support / bonus)
    // -------------------------------------------------------------------------
    fun preloadRewarded(context: Context) {
        val appContext = context.applicationContext
        if (rewardedAd != null) return
        val unitId = AdMobConfig.resolveUnitId(AdMobFormat.REWARDED)
        runCatching {
            RewardedAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        _status.update { it.copy(rewardedReady = true) }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        _status.update { it.copy(rewardedReady = false) }
                        Log.d(TAG, "Rewarded unavailable: ${error.message}")
                    }
                }
            )
        }
    }

    fun showRewarded(
        activity: Activity,
        onRewardEarned: (amount: Int, type: String) -> Unit,
        onUnavailable: () -> Unit = {}
    ) {
        val ad = rewardedAd
        if (ad == null) {
            preloadRewarded(activity)
            onUnavailable()
            return
        }
        if (!isShowingFullScreenAd.compareAndSet(false, true)) return

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                rewardedAd = null
                _status.update { it.copy(rewardedReady = false) }
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd.set(false)
                preloadRewarded(activity)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreenAd.set(false)
                rewardedAd = null
                _status.update { it.copy(rewardedReady = false) }
                preloadRewarded(activity)
            }
        }
        ad.show(activity) { rewardItem ->
            _status.update { it.copy(totalRewardsEarned = it.totalRewardsEarned + 1) }
            onRewardEarned(rewardItem.amount, rewardItem.type)
        }
    }

    // -------------------------------------------------------------------------
    // 4. Rewarded Interstitial Ad (optional bonus unlock)
    // -------------------------------------------------------------------------
    fun preloadRewardedInterstitial(context: Context) {
        val appContext = context.applicationContext
        if (rewardedInterstitialAd != null) return
        val unitId = AdMobConfig.resolveUnitId(AdMobFormat.REWARDED_INTERSTITIAL)
        runCatching {
            RewardedInterstitialAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : RewardedInterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedInterstitialAd) {
                        rewardedInterstitialAd = ad
                        _status.update { it.copy(rewardedInterstitialReady = true) }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedInterstitialAd = null
                        _status.update { it.copy(rewardedInterstitialReady = false) }
                        Log.d(TAG, "RewardedInterstitial unavailable: ${error.message}")
                    }
                }
            )
        }
    }

    fun showRewardedInterstitial(
        activity: Activity,
        onRewardEarned: (amount: Int, type: String) -> Unit,
        onUnavailable: () -> Unit = {}
    ) {
        val ad = rewardedInterstitialAd
        if (ad == null) {
            preloadRewardedInterstitial(activity)
            onUnavailable()
            return
        }
        if (!isShowingFullScreenAd.compareAndSet(false, true)) return

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                rewardedInterstitialAd = null
                _status.update { it.copy(rewardedInterstitialReady = false) }
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd.set(false)
                preloadRewardedInterstitial(activity)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingFullScreenAd.set(false)
                rewardedInterstitialAd = null
                _status.update { it.copy(rewardedInterstitialReady = false) }
                preloadRewardedInterstitial(activity)
            }
        }
        ad.show(activity) { rewardItem ->
            _status.update { it.copy(totalRewardsEarned = it.totalRewardsEarned + 1) }
            onRewardEarned(rewardItem.amount, rewardItem.type)
        }
    }

    // -------------------------------------------------------------------------
    // 5. Native Advanced Ad loader (rendered via NativeAdCard in Compose)
    // -------------------------------------------------------------------------
    fun loadNativeAd(
        context: Context,
        onLoaded: (NativeAd) -> Unit,
        onFailed: () -> Unit = {}
    ) {
        val unitId = AdMobConfig.resolveUnitId(AdMobFormat.NATIVE)
        runCatching {
            val loader = AdLoader.Builder(context, unitId)
                .forNativeAd { nativeAd -> onLoaded(nativeAd) }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.d(TAG, "Native ad unavailable: ${error.message}")
                        onFailed()
                    }
                })
                .withNativeAdOptions(
                    NativeAdOptions.Builder()
                        .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                        .build()
                )
                .build()
            loader.loadAd(AdRequest.Builder().build())
        }.onFailure {
            onFailed()
        }
    }
}
