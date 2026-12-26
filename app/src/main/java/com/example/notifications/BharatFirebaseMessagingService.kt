package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.local.GuestCalendarStore
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.localization.IndianLanguageRegistry
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.util.Calendar

/**
 * Firebase Cloud Messaging (FCM) service receiving remote push alerts for festival reminders,
 * daily Panchang updates (Tithi, Nakshatra, Abhijit Muhurat, Rahu Kaal), and auspicious timings.
 */
class BharatFirebaseMessagingService : FirebaseMessagingService() {

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onNewToken(token: String) {
        @Suppress("DEPRECATION")
        super.onNewToken(token)
        handleTokenRefresh(token)
    }

    override fun onRegistered(registrationToken: String) {
        super.onRegistered(registrationToken)
        handleTokenRefresh(registrationToken)
    }

    private fun handleTokenRefresh(token: String) {
        Log.d(TAG, "FCM registration token refreshed")
        val store = GuestCalendarStore(applicationContext)
        store.saveFcmToken(token)
        FestivalNotificationHelper.createNotificationChannel(applicationContext)
        PushTopicSubscriptionManager.syncSubscriptions(applicationContext)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val store = GuestCalendarStore(applicationContext)
        if (!store.getFcmPushEnabled()) return

        val data = message.data
        val alertType = data["type"]?.lowercase().orEmpty()
        val route = FestivalNotificationHelper.resolveFcmChannelAndRoute(
            alertType = alertType,
            explicitChannelId = data["channel_id"],
            explicitOpenTab = data["open_tab"]
        )

        // Respect per-channel user notification preferences
        if (route.channelId == FestivalNotificationHelper.CHANNEL_ID && !store.getNotificationsEnabled()) {
            return
        }
        if (route.channelId == FestivalNotificationHelper.DAILY_PANCHANG_CHANNEL_ID &&
            !store.getDailyPanchangNotificationsEnabled()
        ) {
            return
        }
        if ((route.channelId == FestivalNotificationHelper.AUSPICIOUS_MUHURAT_CHANNEL_ID ||
                route.channelId == FestivalNotificationHelper.TIMED_AUSPICIOUS_PUSH_CHANNEL_ID) &&
            !store.getMuhuratNotificationsEnabled()
        ) {
            return
        }

        val incomingTitle = message.notification?.title ?: data["title"]
        val incomingBody = message.notification?.body ?: data["body"] ?: data["message"]
        var resolvedDateIso = data["date_iso"]

        val (title, body) = if (!incomingTitle.isNullOrBlank() && !incomingBody.isNullOrBlank()) {
            incomingTitle to incomingBody
        } else {
            buildLocalizedFallbackPayload(
                store = store,
                channelId = route.channelId,
                incomingTitle = incomingTitle,
                incomingBody = incomingBody,
                onResolvedDateIso = { iso ->
                    if (resolvedDateIso.isNullOrBlank()) resolvedDateIso = iso
                }
            )
        }

        FestivalNotificationHelper.postRemotePushNotification(
            context = applicationContext,
            title = title,
            body = body,
            channelId = route.channelId,
            dateIso = resolvedDateIso,
            openTab = route.openTab
        )
    }

    private fun buildLocalizedFallbackPayload(
        store: GuestCalendarStore,
        channelId: String,
        incomingTitle: String?,
        incomingBody: String?,
        onResolvedDateIso: (String) -> Unit
    ): Pair<String, String> {
        val languageCode = store.getLanguageCode()
        val language = IndianLanguageRegistry.byCode(languageCode)
        val useNativeNumerals = store.getUseNativeNumerals()
        val anchor = store.getSavedLocationAnchor()
        var state = IndianState.fromCode(store.getStateCode())
        if (state == IndianState.ALL_INDIA && anchor != null) {
            IndianState.resolveFromIndianCoordinates(anchor.latitude, anchor.longitude)?.let {
                state = it
            }
        }

        return when (channelId) {
            FestivalNotificationHelper.DAILY_PANCHANG_CHANNEL_ID -> {
                val now = Calendar.getInstance()
                val year = now.get(Calendar.YEAR)
                val month = now.get(Calendar.MONTH) + 1
                val day = now.get(Calendar.DAY_OF_MONTH)
                val panchang = PanchangEngine.computeForDate(
                    year = year,
                    monthOneBased = month,
                    day = day,
                    language = language,
                    state = state,
                    latitude = anchor?.latitude,
                    longitude = anchor?.longitude,
                    locationLabel = anchor?.locality ?: state.displayName,
                    isGpsLocation = anchor != null
                )
                val almanac = RegionalPanjikaCatalog.resolveAlmanac(
                    language.code,
                    store.getSelectedPanjika(language.code)
                )
                val todayHolidays = HolidayDatabase.holidaysForDate(year, month, day, state)
                val formatted = FestivalNotificationHelper.formatDailyPanchangNotificationContent(
                    year = year,
                    monthOneBased = month,
                    day = day,
                    panchang = panchang,
                    languageCode = language.code,
                    useNativeNumerals = useNativeNumerals,
                    almanacName = almanac.nativeName,
                    todayFestivals = todayHolidays
                )
                onResolvedDateIso(formatted.dateIso)
                (incomingTitle?.takeIf { it.isNotBlank() } ?: formatted.title) to
                    (incomingBody?.takeIf { it.isNotBlank() } ?: formatted.bigTextBody)
            }

            FestivalNotificationHelper.CHANNEL_ID -> {
                val upcoming = HolidayDatabase.upcomingHolidaysWithinDays(
                    fromCalendar = Calendar.getInstance(),
                    withinDays = 30,
                    state = state,
                    regionalOnly = store.getRegionalOnlyAlerts(),
                    enabledReligions = store.getNotificationReligions()
                ).firstOrNull()
                if (upcoming != null) {
                    val formatted = FestivalNotificationHelper.formatFestivalNotificationContent(
                        holiday = upcoming.holiday,
                        languageCode = language.code,
                        useNativeNumerals = useNativeNumerals,
                        state = state,
                        daysUntil = upcoming.daysUntil
                    )
                    onResolvedDateIso(upcoming.holiday.dateIso())
                    (incomingTitle?.takeIf { it.isNotBlank() } ?: formatted.title) to
                        (incomingBody?.takeIf { it.isNotBlank() } ?: formatted.bigTextBody)
                } else {
                    (incomingTitle?.takeIf { it.isNotBlank() } ?: "🪔 Upcoming Festival Reminder") to
                        (incomingBody?.takeIf { it.isNotBlank() }
                            ?: "Open Bharat Calendar to explore upcoming festivals and regional holidays for ${state.displayName}.")
                }
            }

            else -> {
                val now = Calendar.getInstance()
                val year = now.get(Calendar.YEAR)
                val month = now.get(Calendar.MONTH) + 1
                val day = now.get(Calendar.DAY_OF_MONTH)
                val locationLabel = anchor?.locality ?: state.displayName
                val panchang = PanchangEngine.computeForDate(
                    year = year,
                    monthOneBased = month,
                    day = day,
                    language = language,
                    state = state,
                    latitude = anchor?.latitude,
                    longitude = anchor?.longitude,
                    locationLabel = locationLabel,
                    isGpsLocation = anchor != null
                )
                onResolvedDateIso(panchang.dateIso)
                val title = incomingTitle?.takeIf { it.isNotBlank() }
                    ?: "✨ Auspicious Muhurat · $locationLabel"
                val liveBody = buildString {
                    append("Abhijit Muhurat: ${panchang.abhijitMuhurat}")
                    if (panchang.amritKaal.isNotBlank()) append("\nAmrit Kaal: ${panchang.amritKaal}")
                    append("\nTithi: ${panchang.tithiName} · Nakshatra: ${panchang.nakshatraName}")
                    append("\nSunrise: ${panchang.sunriseTime} · Sunset: ${panchang.sunsetTime}")
                    append("\nAvoid Rahu Kaal: ${panchang.rahuKaal}")
                }
                val finalBody = incomingBody?.takeIf { it.isNotBlank() }
                    ?: language.formatDigitsInText(liveBody, useNativeNumerals)
                title to finalBody
            }
        }
    }

    companion object {
        private const val TAG = "BharatFcmService"
    }
}

/**
 * Computes and synchronizes Firebase Cloud Messaging topic subscriptions matching the user's
 * active Indian state, language, festival reminders, daily Panchang updates, and Muhurat settings.
 */
object PushTopicSubscriptionManager {
    private const val TAG = "PushTopicSync"

    const val TOPIC_ABHIJIT_MUHURAT = "bharat_abhijit_muhurat"
    const val TOPIC_AUSPICIOUS_TIMINGS = "bharat_auspicious_timings"
    const val TOPIC_FESTIVALS_ALL = "bharat_festivals_all"
    const val TOPIC_DAILY_PANCHANG = "bharat_daily_panchang"

    fun festivalsLanguageTopic(languageCode: String): String {
        val safe = sanitizeTopicSegment(languageCode).ifBlank { "en" }
        return "bharat_festivals_$safe"
    }

    fun dailyPanchangLanguageTopic(languageCode: String): String {
        val safe = sanitizeTopicSegment(languageCode).ifBlank { "en" }
        return "bharat_daily_panchang_$safe"
    }

    fun stateTopic(state: IndianState): String {
        val safe = sanitizeTopicSegment(state.code).ifBlank { "all_india" }
        return "bharat_state_$safe"
    }

    fun computeDesiredTopics(
        fcmEnabled: Boolean,
        festivalsEnabled: Boolean,
        muhuratEnabled: Boolean,
        enabledWindows: Set<AuspiciousPushWindow>,
        state: IndianState,
        languageCode: String,
        dailyPanchangEnabled: Boolean = true
    ): Set<String> {
        if (!fcmEnabled) return emptySet()
        val topics = mutableSetOf<String>()
        val safeState = sanitizeTopicSegment(state.code)
        val safeLang = sanitizeTopicSegment(languageCode)

        if (muhuratEnabled && enabledWindows.isNotEmpty()) {
            topics.add(TOPIC_AUSPICIOUS_TIMINGS)
            if (AuspiciousPushWindow.ABHIJIT_MUHURAT in enabledWindows) {
                topics.add(TOPIC_ABHIJIT_MUHURAT)
            }
        }
        if (festivalsEnabled) {
            topics.add(TOPIC_FESTIVALS_ALL)
            if (safeState.isNotBlank()) {
                topics.add("bharat_state_$safeState")
            }
            if (safeLang.isNotBlank()) {
                topics.add("bharat_festivals_$safeLang")
            }
        }
        if (dailyPanchangEnabled) {
            topics.add(TOPIC_DAILY_PANCHANG)
            if (safeLang.isNotBlank()) {
                topics.add("bharat_daily_panchang_$safeLang")
            }
            if (safeState.isNotBlank()) {
                topics.add("bharat_state_$safeState")
            }
        }
        if (topics.isNotEmpty() && safeLang.isNotBlank()) {
            topics.add("bharat_lang_$safeLang")
        }
        return topics
    }

    fun syncSubscriptions(context: Context): Set<String> {
        val appContext = context.applicationContext
        val store = GuestCalendarStore(appContext)
        FestivalNotificationHelper.createNotificationChannel(appContext)
        val desired = computeDesiredTopics(
            fcmEnabled = store.getFcmPushEnabled() && FestivalNotificationHelper.hasNotificationPermission(appContext),
            festivalsEnabled = store.getNotificationsEnabled(),
            muhuratEnabled = store.getMuhuratNotificationsEnabled(),
            enabledWindows = store.getEnabledAuspiciousPushWindows(),
            state = IndianState.fromCode(store.getStateCode()),
            languageCode = store.getLanguageCode(),
            dailyPanchangEnabled = store.getDailyPanchangNotificationsEnabled()
        )
        val previous = store.getSubscribedFcmTopics()

        val toSubscribe = desired - previous
        val toUnsubscribe = previous - desired

        runCatching {
            val messaging = FirebaseMessaging.getInstance()
            toSubscribe.forEach { topic ->
                messaging.subscribeToTopic(topic)
                    .addOnFailureListener { err -> Log.w(TAG, "FCM subscribe deferred ($topic): ${err.message}") }
            }
            toUnsubscribe.forEach { topic ->
                messaging.unsubscribeFromTopic(topic)
                    .addOnFailureListener { err -> Log.w(TAG, "FCM unsubscribe deferred ($topic): ${err.message}") }
            }
            if (desired.isNotEmpty() && store.getFcmToken().isNullOrBlank()) {
                @Suppress("DEPRECATION")
                messaging.token.addOnSuccessListener { token ->
                    if (!token.isNullOrBlank()) {
                        store.saveFcmToken(token)
                    }
                }
            }
        }.onFailure { err ->
            Log.w(TAG, "FCM topic sync skipped in current environment: ${err.message}")
        }

        store.saveSubscribedFcmTopics(desired)
        return desired
    }

    private fun sanitizeTopicSegment(raw: String): String =
        raw.lowercase().replace(Regex("[^a-z0-9_]"), "_").trim('_')
}

/**
 * Restores timed Abhijit Muhurat / Auspicious Timing pushes, Festival reminders, and Daily
 * Panchang schedules after device reboot, manual clock adjustment, timezone change, or app update.
 */
class PushRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in SUPPORTED_ACTIONS) return
        val appContext = context.applicationContext
        val store = GuestCalendarStore(appContext)

        FestivalNotificationHelper.createNotificationChannel(appContext)
        FestivalAlertScheduler.syncPeriodicSchedule(appContext, store.getNotificationsEnabled())
        MuhuratAlertScheduler.syncPeriodicSchedule(appContext, store.getMuhuratNotificationsEnabled())
        DailyPanchangNotificationScheduler.syncDailySchedule(
            context = appContext,
            enabled = store.getDailyPanchangNotificationsEnabled(),
            targetHourOfDay = store.getDailyPanchangNotificationHour()
        )
        AuspiciousTimingPushScheduler.syncAllTimedPushes(appContext)
        PanchangAlarmScheduler.rescheduleAllAlarms(appContext)
        PushTopicSubscriptionManager.syncSubscriptions(appContext)
    }

    companion object {
        private val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED
        )
    }
}
