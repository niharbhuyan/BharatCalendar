package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.data.holidays.IndianState
import com.example.data.panchang.WatchComplicationSnapshot
import com.example.data.panchang.WatchPanchangCompanionEngine
import com.example.localization.IndianLanguageRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

data class WatchBridgePrefsState(
    val autoSyncEnabled: Boolean = true,
    val includeChoghadiyaAlerts: Boolean = true,
    val lastWatchSyncEpochMs: Long = 0L,
    val lastSyncedDateIso: String = "",
    val lastSyncedSummary: String = "Watch bridge active — ready to sync"
)

class WatchSyncStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _stateFlow = MutableStateFlow(readState())
    val stateFlow: StateFlow<WatchBridgePrefsState> = _stateFlow.asStateFlow()

    fun currentState(): WatchBridgePrefsState = _stateFlow.value

    fun setAutoSyncEnabled(enabled: Boolean): WatchBridgePrefsState {
        prefs.edit().putBoolean(KEY_AUTO_SYNC, enabled).apply()
        return refreshFlow()
    }

    fun setIncludeChoghadiyaAlerts(enabled: Boolean): WatchBridgePrefsState {
        prefs.edit().putBoolean(KEY_CHOGHADIYA_ALERTS, enabled).apply()
        return refreshFlow()
    }

    fun recordSynced(snapshot: WatchComplicationSnapshot, pushedToWearableNotification: Boolean): WatchBridgePrefsState {
        val status = if (pushedToWearableNotification) {
            "Synced to Watch Bridge · ${snapshot.tithiBadge}"
        } else {
            "Watch Tile prepared locally · ${snapshot.tithiBadge}"
        }
        prefs.edit()
            .putLong(KEY_LAST_SYNC_MS, snapshot.generatedEpochMs)
            .putString(KEY_LAST_SYNC_DATE, snapshot.dateIso)
            .putString(KEY_LAST_SYNC_SUMMARY, status)
            .apply()
        return refreshFlow()
    }

    private fun refreshFlow(): WatchBridgePrefsState {
        val next = readState()
        _stateFlow.value = next
        return next
    }

    private fun readState(): WatchBridgePrefsState = WatchBridgePrefsState(
        autoSyncEnabled = prefs.getBoolean(KEY_AUTO_SYNC, true),
        includeChoghadiyaAlerts = prefs.getBoolean(KEY_CHOGHADIYA_ALERTS, true),
        lastWatchSyncEpochMs = prefs.getLong(KEY_LAST_SYNC_MS, 0L),
        lastSyncedDateIso = prefs.getString(KEY_LAST_SYNC_DATE, "").orEmpty(),
        lastSyncedSummary = prefs.getString(KEY_LAST_SYNC_SUMMARY, "Watch bridge active — ready to sync").orEmpty()
    )

    companion object {
        private const val PREFS_NAME = "bharat_watch_bridge_prefs"
        private const val KEY_AUTO_SYNC = "watch_auto_sync_enabled"
        private const val KEY_CHOGHADIYA_ALERTS = "watch_choghadiya_alerts"
        private const val KEY_LAST_SYNC_MS = "watch_last_sync_ms"
        private const val KEY_LAST_SYNC_DATE = "watch_last_sync_date"
        private const val KEY_LAST_SYNC_SUMMARY = "watch_last_sync_summary"
    }
}

/**
 * Bridges Bharat Calendar live Tithi, Nakshatra, Choghadiya, and Muhurat summaries to paired
 * Wear OS / Android smartwatches via NotificationCompat.WearableExtender without requiring any
 * wearable-exclusive hardware manifest features.
 */
object WatchBridgeNotificationHelper {
    private const val CHANNEL_ID = "bharat_watch_companion_channel"
    private const val NOTIFICATION_ID = 77420

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Smartwatch Panchang Bridge",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Keeps paired Wear OS / smartwatches synced with today's Tithi, Choghadiya, and Muhurat countdowns."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun pushWatchComplicationNotification(
        context: Context,
        snapshot: WatchComplicationSnapshot
    ): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val wearableExtender = NotificationCompat.WearableExtender()
            .setContentIntentAvailableOffline(true)
            .addPage(
                NotificationCompat.Builder(context, CHANNEL_ID)
                    .setContentTitle("Choghadiya & Muhurat")
                    .setStyle(
                        NotificationCompat.BigTextStyle().bigText(
                            "Now: ${snapshot.activeChoghadiyaSlot}\n" +
                                "Next: ${snapshot.nextAuspiciousLabel} (${snapshot.nextMuhuratCountdown})\n" +
                                "Abhijit: ${snapshot.abhijitWindow}\n" +
                                "Rahu Kaal: ${snapshot.rahuKaalWindow}"
                        )
                    )
                    .build()
            )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(com.example.R.drawable.ic_notification_bharat)
            .setContentTitle("${snapshot.shortDateLabel} · ${snapshot.tithiBadge}")
            .setContentText("${snapshot.nakshatraName} · ${snapshot.activeChoghadiyaSlot}")
            .setStyle(NotificationCompat.BigTextStyle().bigText(snapshot.watchTileBody))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentPendingIntent)
            .extend(wearableExtender)

        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun syncForTodayInBackground(
        context: Context,
        languageCode: String,
        stateCode: String,
        latitude: Double? = null,
        longitude: Double? = null
    ) {
        val store = WatchSyncStore(context)
        val prefs = store.currentState()
        if (!prefs.autoSyncEnabled) return
        val cal = Calendar.getInstance()
        val snapshot = WatchPanchangCompanionEngine.buildLiveSnapshot(
            year = cal.get(Calendar.YEAR),
            monthOneBased = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            nowHour24 = cal.get(Calendar.HOUR_OF_DAY),
            nowMinute = cal.get(Calendar.MINUTE),
            language = IndianLanguageRegistry.byCode(languageCode),
            state = IndianState.fromCode(stateCode),
            latitude = latitude,
            longitude = longitude
        )
        val posted = pushWatchComplicationNotification(context, snapshot)
        store.recordSynced(snapshot, pushedToWearableNotification = posted)
    }
}
