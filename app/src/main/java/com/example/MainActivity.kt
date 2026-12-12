package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ads.BharatAdsManager
import com.example.data.firebase.configureAppCheck
import com.example.data.local.GuestCalendarStore
import com.example.localization.I18nLocaleManager
import com.example.notifications.FestivalNotificationHelper
import com.example.ui.BharatCalendarApp
import com.example.ui.theme.BharatCalendarTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var pendingFestivalDateIso by mutableStateOf<String?>(null)
    private var pendingDeepLinkTab by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE any other initialization, UI, or ViewModels
        configureAppCheck(this, intent)

        // Restore persisted Locale without replacing Activity's base ContextImpl via
        // createConfigurationContext (which breaks PhoneWindow content container resolution
        // during Android 13+ LocaleManager activity relaunches).
        GuestCalendarStore.readEffectiveLanguageCode(this)?.let { persistedLang ->
            Locale.setDefault(I18nLocaleManager.localeFor(persistedLang))
        }

        // STEP 2: Capture notification deep-link if present
        pendingFestivalDateIso = intent?.getStringExtra(FestivalNotificationHelper.EXTRA_FESTIVAL_DATE_ISO)
        pendingDeepLinkTab = intent?.getStringExtra(FestivalNotificationHelper.EXTRA_OPEN_TAB)

        // STEP 3: Enable edge-to-edge display and render Bharat Calendar immediately
        enableEdgeToEdge()
        setContent {
            BharatCalendarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BharatCalendarApp(
                        deepLinkDateIso = pendingFestivalDateIso,
                        deepLinkTab = pendingDeepLinkTab,
                        onDeepLinkHandled = {
                            pendingFestivalDateIso = null
                            pendingDeepLinkTab = null
                        }
                    )
                }
            }
        }

        // STEP 4: Defer non-critical channel setup & Google AdMob UMP consent IPC until after first frame
        window.decorView.post {
            if (!isFinishing && !isDestroyed) {
                FestivalNotificationHelper.createNotificationChannel(this)
                BharatAdsManager.initializeWithConsent(this)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        BharatAdsManager.onActivityResumed(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasExtra("FIREBASE_APPCHECK_DEBUG_TOKEN")) {
            configureAppCheck(this, intent)
        }
        intent.getStringExtra(FestivalNotificationHelper.EXTRA_FESTIVAL_DATE_ISO)?.let { dateIso ->
            pendingFestivalDateIso = dateIso
            pendingDeepLinkTab = intent.getStringExtra(FestivalNotificationHelper.EXTRA_OPEN_TAB)
        }
    }
}
