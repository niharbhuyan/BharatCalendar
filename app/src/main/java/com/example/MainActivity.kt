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
import com.example.notifications.FestivalNotificationHelper
import com.example.ui.BharatCalendarApp
import com.example.ui.theme.BharatCalendarTheme

class MainActivity : ComponentActivity() {
    private var pendingFestivalDateIso by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE Compose UI or ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Create festival notification channel & capture notification deep-link if present
        FestivalNotificationHelper.createNotificationChannel(this)
        pendingFestivalDateIso = intent?.getStringExtra(FestivalNotificationHelper.EXTRA_FESTIVAL_DATE_ISO)

        // STEP 2b: Initialize Google AdMob SDK & UMP consent asynchronously (non-blocking)
        BharatAdsManager.initializeWithConsent(this)

        // STEP 3: Enable edge-to-edge display and render Bharat Calendar
        enableEdgeToEdge()
        setContent {
            BharatCalendarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BharatCalendarApp(
                        deepLinkDateIso = pendingFestivalDateIso,
                        onDeepLinkHandled = { pendingFestivalDateIso = null }
                    )
                }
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
        intent.getStringExtra(FestivalNotificationHelper.EXTRA_FESTIVAL_DATE_ISO)?.let { dateIso ->
            pendingFestivalDateIso = dateIso
        }
    }
}
