package com.example.ads

/**
 * Structured Google Play Policy, Privacy Policy, Data Deletion, and AdMob `app-ads.txt`
 * URL generator and compliance metadata for Bharat Calendar.
 */
data class PlayPolicySection(
    val title: String,
    val body: String
)

data class GeneratedPlayPolicyUrls(
    val baseDomainUrl: String,
    val developerWebsiteUrl: String,
    val privacyPolicyUrl: String,
    val dataDeletionUrl: String,
    val adMobAppAdsTxtUrl: String,
    val appAdsTxtContent: String,
    val adMobAppId: String
)

data class AdMobDomainCheck(
    val isCompatible: Boolean,
    val warningMessage: String? = null
)

object PlayPolicyComplianceConfig {
    const val APP_NAME = "Bharat Calendar"
    const val PACKAGE_NAME = "com.niharsales.bharatcalendar"
    const val DEVELOPER_EMAIL = "niharbhuyan@gmail.com"
    const val EFFECTIVE_DATE = "December 8, 2026"
    const val DEFAULT_HOSTING_BASE_URL = "https://gen-lang-client-0354340513.web.app"
    const val LIVE_PRIVACY_POLICY_URL = "https://sites.google.com/view/bharat-calendar-privacy"

    const val DEFAULT_GITHUB_PAGES_URL = "https://niharbhuyan.github.io"

    fun normalizeBaseUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return DEFAULT_HOSTING_BASE_URL
        val withScheme = when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.removePrefix("http://").removePrefix("HTTP://")
            else -> "https://$trimmed"
        }
        val clean = withScheme.trimEnd('/')
        return if (clean == "https://" || clean == "http://") DEFAULT_HOSTING_BASE_URL else clean
    }

    private fun extractSchemeAndHost(baseUrl: String): String {
        val afterScheme = baseUrl.substringAfter("://", baseUrl)
        val host = afterScheme.substringBefore('/')
        return "https://$host"
    }

    private fun hasSubpath(baseUrl: String): Boolean {
        val afterScheme = baseUrl.substringAfter("://", baseUrl)
        return afterScheme.contains('/')
    }

    fun checkDeveloperWebsiteForAdMob(rawUrl: String): AdMobDomainCheck {
        val normalized = normalizeBaseUrl(rawUrl)
        val lower = rawUrl.trim().lowercase()
        val hostLower = normalized.substringAfter("://", "").substringBefore('/').lowercase()
        return when {
            lower.isEmpty() -> AdMobDomainCheck(
                isCompatible = false,
                warningMessage = "Enter a public HTTPS domain where /app-ads.txt is hosted."
            )
            lower.contains("ais-dev-") || lower.contains("ais-pre-") || lower.contains(".run.app") -> AdMobDomainCheck(
                isCompatible = false,
                warningMessage = "AI Studio preview URLs (*.run.app) require authentication and return HTML instead of app-ads.txt. Set your Google Play Developer Website to a public domain (such as GitHub Pages https://<username>.github.io/ or $DEFAULT_HOSTING_BASE_URL/ after deploying)."
            )
            lower.contains("sites.google.com") -> AdMobDomainCheck(
                isCompatible = false,
                warningMessage = "Google Sites URLs can host your Privacy Policy, but Google Sites does not serve root /app-ads.txt files for AdMob. Use GitHub Pages (https://<username>.github.io/) or a public root domain as your Play Developer Website."
            )
            hostLower == "github.com" || hostLower == "www.github.com" -> AdMobDomainCheck(
                isCompatible = false,
                warningMessage = "github.com repository URLs do not serve raw root /app-ads.txt. Enable GitHub Pages from docs/ in a <username>.github.io repository and use https://<username>.github.io/ instead."
            )
            hostLower.endsWith(".github.io") && hasSubpath(normalized) -> AdMobDomainCheck(
                isCompatible = false,
                warningMessage = "AdMob crawls app-ads.txt at the root domain ($hostLower/app-ads.txt), ignoring repo subpaths. Deploy docs/ in your root $hostLower repository or attach a custom domain."
            )
            else -> AdMobDomainCheck(isCompatible = true)
        }
    }

    fun generateUrls(customBaseUrl: String = DEFAULT_HOSTING_BASE_URL): GeneratedPlayPolicyUrls {
        val base = normalizeBaseUrl(customBaseUrl)
        val isGoogleSitesUrl = base.contains("sites.google.com/view/", ignoreCase = true)
        val isDefaultDomain = base.equals(DEFAULT_HOSTING_BASE_URL, ignoreCase = true)
        val rootDomain = extractSchemeAndHost(base)

        val resolvedPrivacyUrl = when {
            isGoogleSitesUrl -> base
            isDefaultDomain -> LIVE_PRIVACY_POLICY_URL
            else -> "$base/privacy-policy.html"
        }
        val resolvedDeveloperSiteUrl = when {
            isGoogleSitesUrl -> base
            isDefaultDomain -> "$DEFAULT_HOSTING_BASE_URL/"
            else -> "$base/"
        }

        return GeneratedPlayPolicyUrls(
            baseDomainUrl = base,
            developerWebsiteUrl = resolvedDeveloperSiteUrl,
            privacyPolicyUrl = resolvedPrivacyUrl,
            dataDeletionUrl = "$resolvedPrivacyUrl#data-deletion",
            adMobAppAdsTxtUrl = "$rootDomain/app-ads.txt",
            appAdsTxtContent = AdMobConfig.APP_ADS_TXT_LINE,
            adMobAppId = AdMobConfig.APP_ID
        )
    }

    val policySections: List<PlayPolicySection> = listOf(
        PlayPolicySection(
            title = "1. Overview & App Identity",
            body = "$APP_NAME ($PACKAGE_NAME) provides daily Vedic Panchang calculations, regional Indian holidays across all 28 states and 8 Union Territories, horoscopes, and AI-powered cultural Q&A. Core calendar and Panchang tools work locally without requiring an account."
        ),
        PlayPolicySection(
            title = "2. Google AdMob & Advertising ID (AD_ID)",
            body = "$APP_NAME uses Google Mobile Ads (AdMob App ID: ${AdMobConfig.APP_ID}) to display Adaptive Banner, Interstitial (minimum 2-minute cooldown), Rewarded (user-initiated), Rewarded Interstitial, Native Advanced, and App Open ads (4-hour cap, never on cold launch). AdMob may process your device's Google Advertising ID (AD_ID), IP address, and coarse diagnostics for ad delivery, frequency capping, and fraud prevention. Users in applicable regions (EEA, UK, Switzerland, US states) see Google's User Messaging Platform (UMP) consent prompt and can update choices anytime via Settings -> Ad Privacy Options."
        ),
        PlayPolicySection(
            title = "3. Location Data (Approximate & Precise)",
            body = "If you grant optional location permission (ACCESS_COARSE_LOCATION or ACCESS_FINE_LOCATION), coordinates are used strictly to compute accurate local sunrise, sunset, Tithi, Nakshatra, Yoga, Karana, and regional Indian state holidays. Location coordinates are never sold or shared with third-party data brokers."
        ),
        PlayPolicySection(
            title = "4. Optional Google Sign-In & Cloud Firestore Sync",
            body = "Signing in with Google via Jetpack Credential Manager is optional. When signed in, your Google Account identifier, display name, email, and any personal calendar events, reminders, or Sankalpa preferences you create are securely stored in Google Cloud Firestore under per-user security rules so only your authenticated account can read or write them."
        ),
        PlayPolicySection(
            title = "5. AI Features & Live Google Search Grounding",
            body = "When you submit prompts in the Cultural Q&A, Greeting Card Studio, or Live Festival & Muhurta Lookup, queries are processed through Firebase AI Logic (protected by Firebase App Check) and Google Search Grounding solely to generate your requested answer or artwork."
        ),
        PlayPolicySection(
            title = "6. Notifications & Zero Broad Storage Permissions",
            body = "Notification permission (POST_NOTIFICATIONS on Android 13+) is optional and used only for user-enabled festival alerts and daily Panchang highlights. Bharat Calendar follows Google Play Storage minimization and does not request broad media permissions (READ_EXTERNAL_STORAGE, READ_MEDIA_IMAGES, or READ_MEDIA_VIDEO)."
        ),
        PlayPolicySection(
            title = "7. Data Retention & Account/Data Deletion",
            body = "Local calendar data can be cleared anytime from Android App Settings or by signing out and deleting events in-app. To request complete deletion of your Cloud Firestore account records, email $DEVELOPER_EMAIL with subject 'Delete Bharat Calendar Data' and include your signed-in Google email address. Verified requests are completed within 30 days."
        ),
        PlayPolicySection(
            title = "8. Children's Privacy & Contact",
            body = "$APP_NAME is a general-audience utility and is not directed at children under 13 (or applicable age under local law), with UMP under-age-of-consent tagging disabled. Questions or privacy requests: $DEVELOPER_EMAIL."
        )
    )
}
