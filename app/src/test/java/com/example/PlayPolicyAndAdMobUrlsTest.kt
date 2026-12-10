package com.example

import com.example.ads.AdMobConfig
import com.example.ads.PlayPolicyComplianceConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PlayPolicyAndAdMobUrlsTest {

    private fun resolveWorkspaceFile(relativeFromRepoRoot: String): File {
        val candidates = listOf(
            File(relativeFromRepoRoot),
            File("..", relativeFromRepoRoot)
        )
        return candidates.firstOrNull { it.exists() }
            ?: File(relativeFromRepoRoot)
    }

    @Test
    fun defaultGeneratedUrlsMatchCanonicalFirebaseHostingDomain() {
        val urls = PlayPolicyComplianceConfig.generateUrls()
        assertEquals("https://gen-lang-client-0354340513.web.app", urls.baseDomainUrl)
        assertEquals(
            "https://gen-lang-client-0354340513.web.app/",
            urls.developerWebsiteUrl
        )
        assertEquals(
            "https://sites.google.com/view/bharat-calendar-privacy",
            urls.privacyPolicyUrl
        )
        assertEquals(
            "https://sites.google.com/view/bharat-calendar-privacy#data-deletion",
            urls.dataDeletionUrl
        )
        assertEquals(
            "https://gen-lang-client-0354340513.web.app/app-ads.txt",
            urls.adMobAppAdsTxtUrl
        )
        assertEquals(AdMobConfig.APP_ADS_TXT_LINE, urls.appAdsTxtContent)
        assertEquals(AdMobConfig.APP_ID, urls.adMobAppId)
    }

    @Test
    fun admobDomainCheckFlagsAiStudioPreviewAndGoogleSitesDomains() {
        val aiStudioCheck = PlayPolicyComplianceConfig.checkDeveloperWebsiteForAdMob(
            "https://ais-dev-om5rsf22wxxclflaszhhtg-613265325843.asia-east1.run.app"
        )
        assertFalse(aiStudioCheck.isCompatible)
        assertTrue(aiStudioCheck.warningMessage?.contains("run.app") == true)

        val googleSitesCheck = PlayPolicyComplianceConfig.checkDeveloperWebsiteForAdMob(
            "https://sites.google.com/view/bharat-calendar-privacy"
        )
        assertFalse(googleSitesCheck.isCompatible)
        assertTrue(googleSitesCheck.warningMessage?.contains("Google Sites") == true)

        val firebaseCheck = PlayPolicyComplianceConfig.checkDeveloperWebsiteForAdMob(
            "https://gen-lang-client-0354340513.web.app"
        )
        assertTrue(firebaseCheck.isCompatible)
    }

    @Test
    fun customDomainNormalizationEnforcesHttpsAndStripsTrailingSlashes() {
        val fromBareDomain = PlayPolicyComplianceConfig.generateUrls("bharatcalendar.in/")
        assertEquals("https://bharatcalendar.in/privacy-policy.html", fromBareDomain.privacyPolicyUrl)
        assertEquals("https://bharatcalendar.in/app-ads.txt", fromBareDomain.adMobAppAdsTxtUrl)
        assertEquals("https://bharatcalendar.in/", fromBareDomain.developerWebsiteUrl)
        assertEquals(
            "https://bharatcalendar.in/privacy-policy.html#data-deletion",
            fromBareDomain.dataDeletionUrl
        )

        val fromGoogleSites = PlayPolicyComplianceConfig.generateUrls("https://sites.google.com/view/bharat-calendar-privacy/")
        assertEquals(
            "https://sites.google.com/view/bharat-calendar-privacy",
            fromGoogleSites.privacyPolicyUrl
        )
        assertEquals(
            "https://sites.google.com/view/bharat-calendar-privacy#data-deletion",
            fromGoogleSites.dataDeletionUrl
        )

        val fromHttp = PlayPolicyComplianceConfig.generateUrls("http://example.org///")
        assertEquals("https://example.org/privacy-policy.html", fromHttp.privacyPolicyUrl)
        assertEquals("https://example.org/app-ads.txt", fromHttp.adMobAppAdsTxtUrl)

        val fromBlank = PlayPolicyComplianceConfig.generateUrls("   ")
        assertEquals(
            PlayPolicyComplianceConfig.DEFAULT_HOSTING_BASE_URL,
            fromBlank.baseDomainUrl
        )
    }

    @Test
    fun appAdsTxtFilesExistAndMatchPublisherConfig() {
        val rootAppAds = resolveWorkspaceFile("app-ads.txt")
        val publicAppAds = resolveWorkspaceFile("public/app-ads.txt")

        assertTrue("Expected root app-ads.txt to exist", rootAppAds.exists())
        assertTrue("Expected public/app-ads.txt to exist", publicAppAds.exists())

        assertEquals(AdMobConfig.APP_ADS_TXT_LINE, rootAppAds.readText().trim())
        assertEquals(AdMobConfig.APP_ADS_TXT_LINE, publicAppAds.readText().trim())
    }

    @Test
    fun hostedAndBundledPrivacyPolicyContainRequiredPlayAndAdMobDisclosures() {
        val hostedPolicy = resolveWorkspaceFile("public/privacy-policy.html")
        val assetPolicy = resolveWorkspaceFile("app/src/main/assets/privacy_policy.html")
        val hostedIndex = resolveWorkspaceFile("public/index.html")

        assertTrue("Expected public/privacy-policy.html", hostedPolicy.exists())
        assertTrue("Expected app/src/main/assets/privacy_policy.html", assetPolicy.exists())
        assertTrue("Expected public/index.html", hostedIndex.exists())

        listOf(hostedPolicy.readText(), assetPolicy.readText()).forEach { html ->
            assertTrue(html.contains(PlayPolicyComplianceConfig.PACKAGE_NAME))
            assertTrue(html.contains(AdMobConfig.APP_ID))
            assertTrue(html.contains(AdMobConfig.PUBLISHER_ID))
            assertTrue(html.contains("AD_ID"))
            assertTrue(html.contains("id=\"data-deletion\""))
            assertTrue(html.contains(PlayPolicyComplianceConfig.DEVELOPER_EMAIL))
            assertTrue(html.contains("setTagForUnderAgeOfConsent(false)"))
        }

        val indexHtml = hostedIndex.readText()
        assertTrue(indexHtml.contains("/privacy-policy.html"))
        assertTrue(indexHtml.contains("/privacy-policy.html#data-deletion"))
        assertTrue(indexHtml.contains("/app-ads.txt"))
        assertTrue(indexHtml.contains(AdMobConfig.APP_ID))
    }

    @Test
    fun policySectionsCoverAllRequiredTopicsWithoutBlanks() {
        assertEquals(8, PlayPolicyComplianceConfig.policySections.size)
        PlayPolicyComplianceConfig.policySections.forEach { section ->
            assertFalse(section.title.isBlank())
            assertFalse(section.body.isBlank())
        }
        val combinedText = PlayPolicyComplianceConfig.policySections.joinToString("\n") { it.body }
        assertTrue(combinedText.contains(AdMobConfig.APP_ID))
        assertTrue(combinedText.contains(PlayPolicyComplianceConfig.DEVELOPER_EMAIL))
        assertTrue(combinedText.contains("AD_ID"))
    }
}
