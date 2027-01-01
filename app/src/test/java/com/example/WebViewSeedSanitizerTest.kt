package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.ads.BharatAdsManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WebViewSeedSanitizerTest {

    @Test
    fun sanitizeStaleWebViewSeedFilesRemovesSeedFilesButPreservesOtherWebViewData() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val dataDir = context.dataDir
        val webViewDir = File(dataDir, "app_webview").apply { mkdirs() }
        val suffixDir = File(dataDir, "app_webview_ads").apply { mkdirs() }

        val seedFile = File(webViewDir, "variations_seed").apply { writeText("unsigned") }
        val newSeedFile = File(webViewDir, "variations_seed_new").apply { writeText("unsigned_new") }
        val stampFile = File(suffixDir, "variations_stamp").apply { writeText("12345") }
        val cookiesFile = File(webViewDir, "Cookies").apply { writeText("keep_me") }

        val deleted = BharatAdsManager.sanitizeStaleWebViewSeedFiles(context)

        assertEquals(3, deleted)
        assertFalse(seedFile.exists())
        assertFalse(newSeedFile.exists())
        assertFalse(stampFile.exists())
        assertTrue(cookiesFile.exists())
    }
}
