package com.example.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.PanchangTimingKind
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.data.local.GuestCalendarStore
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalizationFramework
import com.example.widget.PanchangAppWidgetProvider
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Intraday auspicious Vedic timing windows supported for timed heads-up push notifications.
 */
enum class AuspiciousPushWindow(
    val id: String,
    val timingKind: PanchangTimingKind,
    val englishTitle: String,
    val shortChipLabel: String,
    val defaultEnabled: Boolean
) {
    ABHIJIT_MUHURAT(
        id = "abhijit_muhurat",
        timingKind = PanchangTimingKind.ABHIJIT_MUHURAT,
        englishTitle = "Abhijit Muhurat",
        shortChipLabel = "Abhijit Muhurat",
        defaultEnabled = true
    ),
    BRAHMA_MUHURTA(
        id = "brahma_muhurta",
        timingKind = PanchangTimingKind.BRAHMA_MUHURTA,
        englishTitle = "Brahma Muhurta",
        shortChipLabel = "Brahma Muhurta",
        defaultEnabled = true
    ),
    AMRIT_KAAL(
        id = "amrit_kaal",
        timingKind = PanchangTimingKind.AMRIT_KAAL,
        englishTitle = "Amrit Kaal",
        shortChipLabel = "Amrit Kaal",
        defaultEnabled = true
    ),
    VIJAY_MUHURAT(
        id = "vijay_muhurat",
        timingKind = PanchangTimingKind.VIJAY_MUHURAT,
        englishTitle = "Vijaya Muhurat",
        shortChipLabel = "Vijaya Muhurat",
        defaultEnabled = false
    ),
    GODHULI_MUHURAT(
        id = "godhuli_muhurat",
        timingKind = PanchangTimingKind.GODHULI_MUHURAT,
        englishTitle = "Godhuli Muhurat",
        shortChipLabel = "Godhuli Muhurat",
        defaultEnabled = false
    );

    fun extractRangeFrom(panchang: PanchangInfo): String = when (this) {
        ABHIJIT_MUHURAT -> panchang.abhijitMuhurat
        BRAHMA_MUHURTA -> panchang.brahmaMuhurta
        AMRIT_KAAL -> panchang.amritKaal
        VIJAY_MUHURAT -> panchang.vijayMuhurat
        GODHULI_MUHURAT -> panchang.godhuliMuhurat
    }

    companion object {
        val DEFAULT_ENABLED: Set<AuspiciousPushWindow> =
            entries.filter { it.defaultEnabled }.toSet()

        val LEAD_MINUTE_OPTIONS: List<Int> = listOf(0, 10, 15, 30)

        fun byId(id: String?): AuspiciousPushWindow? =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true) }
    }
}

data class ScheduledAuspiciousPush(
    val window: AuspiciousPushWindow,
    val localizedTitle: String,
    val timeRangeFormatted: String,
    val dateIso: String,
    val isToday: Boolean,
    val startEpochMs: Long,
    val endEpochMs: Long,
    val triggerEpochMs: Long,
    val leadMinutes: Int,
    val tithiAndNakshatra: String,
    val rahuKaalFormatted: String,
    val guidance: String,
    val locationLabel: String
) {
    fun delayMillisFrom(nowMillis: Long): Long =
        (triggerEpochMs - nowMillis).coerceAtLeast(0L)
}

data class TimedAuspiciousPushPayload(
    val uniqueKey: String,
    val title: String,
    val summaryLine: String,
    val bigTextBody: String,
    val dateIso: String
)

/**
 * Pure-Kotlin astronomical timing parser and push scheduler math engine.
 * Resolves exact local epoch timestamps for Abhijit Muhurat, Brahma Muhurta, Amrit Kaal,
 * Vijaya Muhurat, and Godhuli Muhurat using [PanchangEngine] for today and tomorrow.
 */
object AuspiciousTimingPushEngine {

    private val TIME_TOKEN_REGEX = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)(\s*\(\+1d\))?""", RegexOption.IGNORE_CASE)

    /**
     * Parses a Panchang time range such as `"11:54 AM – 12:42 PM"` or `"11:20 PM – 12:56 AM (+1d)"`
     * into a `(startMinutesSinceMidnight, endMinutesSinceMidnight)` pair.
     */
    fun parseRangeToMinutes(rangeText: String): Pair<Int, Int>? {
        val matches = TIME_TOKEN_REGEX.findAll(rangeText).toList()
        if (matches.size < 2) return null
        val start = parseSingleTokenMinutes(matches[0]) ?: return null
        var end = parseSingleTokenMinutes(matches[1]) ?: return null
        if (end <= start) {
            end += 1440
        }
        return start to end
    }

    private fun parseSingleTokenMinutes(match: MatchResult): Int? {
        val hour12 = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: return null
        val amPm = match.groupValues[3].uppercase()
        val hasNextDayTag = match.groupValues[4].isNotBlank()
        if (hour12 !in 1..12 || minute !in 0..59) return null
        val hour24 = when {
            amPm == "AM" && hour12 == 12 -> 0
            amPm == "PM" && hour12 != 12 -> hour12 + 12
            else -> hour12
        }
        val base = hour24 * 60 + minute
        return if (hasNextDayTag) base + 1440 else base
    }

    /**
     * Computes the next upcoming [ScheduledAuspiciousPush] for every enabled window,
     * automatically rolling over to tomorrow if today's trigger moment has already passed.
     */
    fun buildUpcomingPushQueue(
        nowCalendar: Calendar = Calendar.getInstance(),
        enabledWindows: Set<AuspiciousPushWindow>,
        leadMinutes: Int = 15,
        languageCode: String = "en",
        state: IndianState = IndianState.ALL_INDIA,
        useNativeNumerals: Boolean = false,
        latitude: Double? = null,
        longitude: Double? = null,
        locality: String? = null
    ): List<ScheduledAuspiciousPush> {
        if (enabledWindows.isEmpty()) return emptyList()
        val safeLead = leadMinutes.coerceIn(0, 60)
        val language = IndianLanguageRegistry.byCode(languageCode)
        val nowMs = nowCalendar.timeInMillis
        val resolvedLocation = locality?.takeIf { it.isNotBlank() }?.let {
            "$it, ${state.displayName}"
        } ?: state.displayName

        val todayMidnight = (nowCalendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tomorrowMidnight = (todayMidnight.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }

        val todayPanchang = PanchangEngine.computeForDate(
            year = todayMidnight.get(Calendar.YEAR),
            monthOneBased = todayMidnight.get(Calendar.MONTH) + 1,
            day = todayMidnight.get(Calendar.DAY_OF_MONTH),
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = resolvedLocation,
            isGpsLocation = latitude != null && longitude != null
        )
        val tomorrowPanchang = PanchangEngine.computeForDate(
            year = tomorrowMidnight.get(Calendar.YEAR),
            monthOneBased = tomorrowMidnight.get(Calendar.MONTH) + 1,
            day = tomorrowMidnight.get(Calendar.DAY_OF_MONTH),
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = resolvedLocation,
            isGpsLocation = latitude != null && longitude != null
        )

        return enabledWindows.mapNotNull { window ->
            resolveNextOccurrence(
                window = window,
                nowMs = nowMs,
                todayMidnightMs = todayMidnight.timeInMillis,
                tomorrowMidnightMs = tomorrowMidnight.timeInMillis,
                todayPanchang = todayPanchang,
                tomorrowPanchang = tomorrowPanchang,
                leadMinutes = safeLead,
                languageCode = language.code,
                useNativeNumerals = useNativeNumerals,
                resolvedLocation = resolvedLocation
            )
        }.sortedBy { it.triggerEpochMs }
    }

    /**
     * Resolves today's specific window (for instant on-demand test push notifications,
     * even if today's window has already started or ended).
     */
    fun buildTodayWindowSnapshot(
        window: AuspiciousPushWindow,
        nowCalendar: Calendar = Calendar.getInstance(),
        leadMinutes: Int = 15,
        languageCode: String = "en",
        state: IndianState = IndianState.ALL_INDIA,
        useNativeNumerals: Boolean = false,
        latitude: Double? = null,
        longitude: Double? = null,
        locality: String? = null
    ): ScheduledAuspiciousPush {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val resolvedLocation = locality?.takeIf { it.isNotBlank() }?.let {
            "$it, ${state.displayName}"
        } ?: state.displayName
        val todayMidnight = (nowCalendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val panchang = PanchangEngine.computeForDate(
            year = todayMidnight.get(Calendar.YEAR),
            monthOneBased = todayMidnight.get(Calendar.MONTH) + 1,
            day = todayMidnight.get(Calendar.DAY_OF_MONTH),
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = resolvedLocation,
            isGpsLocation = latitude != null && longitude != null
        )
        val rawRange = window.extractRangeFrom(panchang)
        val (startMin, endMin) = parseRangeToMinutes(rawRange) ?: (720 to 768)
        val startMs = todayMidnight.timeInMillis + startMin * 60_000L
        val endMs = todayMidnight.timeInMillis + endMin * 60_000L
        val triggerMs = startMs - leadMinutes.coerceIn(0, 60) * 60_000L
        return createScheduledPush(
            window = window,
            panchang = panchang,
            isToday = true,
            startMs = startMs,
            endMs = endMs,
            triggerMs = triggerMs,
            leadMinutes = leadMinutes.coerceIn(0, 60),
            languageCode = language.code,
            useNativeNumerals = useNativeNumerals,
            resolvedLocation = resolvedLocation
        )
    }

    private fun resolveNextOccurrence(
        window: AuspiciousPushWindow,
        nowMs: Long,
        todayMidnightMs: Long,
        tomorrowMidnightMs: Long,
        todayPanchang: PanchangInfo,
        tomorrowPanchang: PanchangInfo,
        leadMinutes: Int,
        languageCode: String,
        useNativeNumerals: Boolean,
        resolvedLocation: String
    ): ScheduledAuspiciousPush? {
        val todayRange = window.extractRangeFrom(todayPanchang)
        val todayParsed = parseRangeToMinutes(todayRange)
        if (todayParsed != null) {
            val startMs = todayMidnightMs + todayParsed.first * 60_000L
            val endMs = todayMidnightMs + todayParsed.second * 60_000L
            val triggerMs = startMs - leadMinutes * 60_000L
            if (triggerMs > nowMs + 15_000L) {
                return createScheduledPush(
                    window = window,
                    panchang = todayPanchang,
                    isToday = true,
                    startMs = startMs,
                    endMs = endMs,
                    triggerMs = triggerMs,
                    leadMinutes = leadMinutes,
                    languageCode = languageCode,
                    useNativeNumerals = useNativeNumerals,
                    resolvedLocation = resolvedLocation
                )
            }
        }

        val tomorrowRange = window.extractRangeFrom(tomorrowPanchang)
        val tomorrowParsed = parseRangeToMinutes(tomorrowRange) ?: return null
        val tStartMs = tomorrowMidnightMs + tomorrowParsed.first * 60_000L
        val tEndMs = tomorrowMidnightMs + tomorrowParsed.second * 60_000L
        val tTriggerMs = tStartMs - leadMinutes * 60_000L
        return createScheduledPush(
            window = window,
            panchang = tomorrowPanchang,
            isToday = false,
            startMs = tStartMs,
            endMs = tEndMs,
            triggerMs = tTriggerMs,
            leadMinutes = leadMinutes,
            languageCode = languageCode,
            useNativeNumerals = useNativeNumerals,
            resolvedLocation = resolvedLocation
        )
    }

    private fun createScheduledPush(
        window: AuspiciousPushWindow,
        panchang: PanchangInfo,
        isToday: Boolean,
        startMs: Long,
        endMs: Long,
        triggerMs: Long,
        leadMinutes: Int,
        languageCode: String,
        useNativeNumerals: Boolean,
        resolvedLocation: String
    ): ScheduledAuspiciousPush {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val localizedTitle = TraditionalPanchangLocalization.timingTitle(language.code, window.timingKind)
        val guidance = TraditionalPanchangLocalization.timingGuidance(language.code, window.timingKind)
        val rawRange = window.extractRangeFrom(panchang)
        val formattedRange = language.formatDigitsInText(rawRange, useNativeNumerals)
        val formattedRahu = language.formatDigitsInText(panchang.rahuKaal, useNativeNumerals)
        val tithiNak = "${panchang.pakshaName} ${panchang.tithiName} · ${panchang.nakshatraName}"
        return ScheduledAuspiciousPush(
            window = window,
            localizedTitle = localizedTitle,
            timeRangeFormatted = formattedRange,
            dateIso = panchang.dateIso,
            isToday = isToday,
            startEpochMs = startMs,
            endEpochMs = endMs,
            triggerEpochMs = triggerMs,
            leadMinutes = leadMinutes,
            tithiAndNakshatra = tithiNak,
            rahuKaalFormatted = formattedRahu,
            guidance = guidance,
            locationLabel = resolvedLocation
        )
    }

    fun formatPushNotificationPayload(
        scheduled: ScheduledAuspiciousPush,
        languageCode: String,
        useNativeNumerals: Boolean,
        isTestTrigger: Boolean = false
    ): TimedAuspiciousPushPayload {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val strings = LocalizationFramework.stringsFor(language.code)
        val leadBadge = when {
            isTestTrigger -> "Today's Shubh Window"
            scheduled.leadMinutes <= 0 -> "Starting Now"
            else -> "Starts in ${language.formatNumber(scheduled.leadMinutes, useNativeNumerals)} min"
        }
        val title = "✨ ${scheduled.localizedTitle} · $leadBadge"
        val summaryLine = "${scheduled.timeRangeFormatted} · ${scheduled.tithiAndNakshatra}"
        val bigTextBody = buildString {
            appendLine("🕰️ ${scheduled.localizedTitle}: ${scheduled.timeRangeFormatted}")
            appendLine("🌙 ${scheduled.tithiAndNakshatra}")
            if (scheduled.rahuKaalFormatted.isNotBlank()) {
                appendLine("⚠️ ${strings.rahuKaalLabel}: ${scheduled.rahuKaalFormatted}")
            }
            appendLine("📍 ${scheduled.locationLabel} (${scheduled.dateIso})")
            append("🪔 ${scheduled.guidance}")
        }.trim()

        return TimedAuspiciousPushPayload(
            uniqueKey = "timed_${scheduled.window.id}_${scheduled.dateIso}",
            title = title,
            summaryLine = summaryLine,
            bigTextBody = bigTextBody,
            dateIso = scheduled.dateIso
        )
    }

    fun formatTriggerClockLabel(triggerEpochMs: Long, isToday: Boolean): String {
        val cal = Calendar.getInstance().apply { timeInMillis = triggerEpochMs }
        val h24 = cal.get(Calendar.HOUR_OF_DAY)
        val min = cal.get(Calendar.MINUTE)
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val dayPrefix = if (isToday) "Today" else "Tomorrow"
        return "$dayPrefix at %d:%02d %s".format(h12, min, amPm)
    }
}

/**
 * WorkManager worker executing a timed heads-up push notification right before an auspicious
 * Vedic window (such as Abhijit Muhurat, Brahma Muhurta, or Amrit Kaal) begins, then
 * automatically chaining the next day's timed alert.
 */
class AuspiciousTimingPushWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = GuestCalendarStore(applicationContext)
        val isImmediateTest = inputData.getBoolean(KEY_IS_IMMEDIATE_TEST, false)
        val windowId = inputData.getString(KEY_WINDOW_ID)
        val targetWindow = AuspiciousPushWindow.byId(windowId) ?: AuspiciousPushWindow.ABHIJIT_MUHURAT

        val muhuratEnabled = store.getMuhuratNotificationsEnabled()
        val enabledWindows = store.getEnabledAuspiciousPushWindows()

        if (!isImmediateTest && (!muhuratEnabled || targetWindow !in enabledWindows)) {
            return Result.success(workDataOf(KEY_POSTED to false))
        }

        if (!FestivalNotificationHelper.hasNotificationPermission(applicationContext)) {
            return Result.success(
                workDataOf(
                    KEY_POSTED to false,
                    KEY_SUMMARY to "Notification permission not granted"
                )
            )
        }

        var activeState = IndianState.fromCode(store.getStateCode())
        val anchor = store.getSavedLocationAnchor()
        if (activeState == IndianState.ALL_INDIA && anchor != null) {
            IndianState.resolveFromIndianCoordinates(anchor.latitude, anchor.longitude)?.let {
                activeState = it
            }
        }
        val languageCode = store.getLanguageCode()
        val useNativeNumerals = store.getUseNativeNumerals()
        val leadMinutes = store.getAuspiciousPushLeadMinutes()

        val scheduled = AuspiciousTimingPushEngine.buildTodayWindowSnapshot(
            window = targetWindow,
            nowCalendar = Calendar.getInstance(),
            leadMinutes = leadMinutes,
            languageCode = languageCode,
            state = activeState,
            useNativeNumerals = useNativeNumerals,
            latitude = anchor?.latitude,
            longitude = anchor?.longitude,
            locality = anchor?.locality
        )

        val payload = AuspiciousTimingPushEngine.formatPushNotificationPayload(
            scheduled = scheduled,
            languageCode = languageCode,
            useNativeNumerals = useNativeNumerals,
            isTestTrigger = isImmediateTest
        )

        val dedupKey = "${payload.uniqueKey}_lead$leadMinutes"
        val alreadySent = store.getNotifiedMuhuratKeys()
        var posted = false
        if (isImmediateTest || dedupKey !in alreadySent) {
            posted = FestivalNotificationHelper.postTimedAuspiciousPushNotification(
                context = applicationContext,
                title = payload.title,
                summaryLine = payload.summaryLine,
                bigTextBody = payload.bigTextBody,
                dateIso = payload.dateIso,
                uniqueKey = payload.uniqueKey,
                openTab = FestivalNotificationHelper.TAB_PANJIKA
            )
            if (posted && !isImmediateTest) {
                store.markMuhuratsNotified(setOf(dedupKey))
            }
        }

        // Automatically chain tomorrow's timed push alerts and keep home widget fresh
        if (!isImmediateTest) {
            AuspiciousTimingPushScheduler.syncAllTimedPushes(applicationContext)
        }
        PanchangAppWidgetProvider.refreshAllWidgets(applicationContext)

        val summary = if (posted) {
            "${scheduled.localizedTitle} push sent (${scheduled.timeRangeFormatted})"
        } else {
            "Push notification skipped or already delivered"
        }
        return Result.success(
            workDataOf(
                KEY_POSTED to posted,
                KEY_SUMMARY to summary
            )
        )
    }

    companion object {
        const val KEY_WINDOW_ID = "auspicious_push_window_id"
        const val KEY_IS_IMMEDIATE_TEST = "auspicious_push_is_immediate_test"
        const val KEY_POSTED = "auspicious_push_posted"
        const val KEY_SUMMARY = "auspicious_push_summary"
    }
}

/**
 * Play-policy compliant WorkManager scheduler that enqueues exact-delay intraday push alerts
 * for Abhijit Muhurat, Brahma Muhurta, Amrit Kaal, Vijaya Muhurat, and Godhuli Muhurat
 * (without requesting restricted exact-alarm permissions).
 */
object AuspiciousTimingPushScheduler {
    private const val WORK_PREFIX = "bharat_timed_auspicious_push_"
    private const val IMMEDIATE_TEST_WORK_NAME = "bharat_timed_auspicious_push_immediate_test"

    fun syncAllTimedPushes(context: Context): List<ScheduledAuspiciousPush> {
        val appContext = context.applicationContext
        val workManager = WorkManager.getInstance(appContext)
        val store = GuestCalendarStore(appContext)
        val enabled = store.getMuhuratNotificationsEnabled() && store.getMuhuratIncludeDailyWindows()
        val enabledWindows = store.getEnabledAuspiciousPushWindows()

        if (!enabled || !FestivalNotificationHelper.hasNotificationPermission(appContext) || enabledWindows.isEmpty()) {
            AuspiciousPushWindow.entries.forEach { window ->
                workManager.cancelUniqueWork(workNameFor(window))
            }
            return emptyList()
        }

        var activeState = IndianState.fromCode(store.getStateCode())
        val anchor = store.getSavedLocationAnchor()
        if (activeState == IndianState.ALL_INDIA && anchor != null) {
            IndianState.resolveFromIndianCoordinates(anchor.latitude, anchor.longitude)?.let {
                activeState = it
            }
        }

        val now = Calendar.getInstance()
        val queue = AuspiciousTimingPushEngine.buildUpcomingPushQueue(
            nowCalendar = now,
            enabledWindows = enabledWindows,
            leadMinutes = store.getAuspiciousPushLeadMinutes(),
            languageCode = store.getLanguageCode(),
            state = activeState,
            useNativeNumerals = store.getUseNativeNumerals(),
            latitude = anchor?.latitude,
            longitude = anchor?.longitude,
            locality = anchor?.locality
        )

        val scheduledWindows = queue.map { it.window }.toSet()
        AuspiciousPushWindow.entries.forEach { window ->
            if (window !in scheduledWindows) {
                workManager.cancelUniqueWork(workNameFor(window))
            }
        }

        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(false)
            .build()

        val nowMs = now.timeInMillis
        queue.forEach { item ->
            val delayMs = item.delayMillisFrom(nowMs).coerceAtLeast(30_000L)
            val request = OneTimeWorkRequestBuilder<AuspiciousTimingPushWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setConstraints(constraints)
                .setInputData(
                    workDataOf(
                        AuspiciousTimingPushWorker.KEY_WINDOW_ID to item.window.id,
                        AuspiciousTimingPushWorker.KEY_IS_IMMEDIATE_TEST to false
                    )
                )
                .addTag("bharat_timed_auspicious_push")
                .addTag(workNameFor(item.window))
                .build()

            workManager.enqueueUniqueWork(
                workNameFor(item.window),
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        return queue
    }

    fun triggerImmediateWindowPush(
        context: Context,
        window: AuspiciousPushWindow = AuspiciousPushWindow.ABHIJIT_MUHURAT
    ): UUID {
        val workManager = WorkManager.getInstance(context.applicationContext)
        val request = OneTimeWorkRequestBuilder<AuspiciousTimingPushWorker>()
            .setInputData(
                workDataOf(
                    AuspiciousTimingPushWorker.KEY_WINDOW_ID to window.id,
                    AuspiciousTimingPushWorker.KEY_IS_IMMEDIATE_TEST to true
                )
            )
            .addTag(IMMEDIATE_TEST_WORK_NAME)
            .build()

        workManager.enqueueUniqueWork(
            IMMEDIATE_TEST_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
        return request.id
    }

    fun observeImmediateWorkInfo(context: Context, workId: UUID) =
        WorkManager.getInstance(context.applicationContext).getWorkInfoByIdFlow(workId)

    fun workSummaryFrom(info: WorkInfo?): String? {
        if (info == null) return null
        return when (info.state) {
            WorkInfo.State.SUCCEEDED -> info.outputData.getString(AuspiciousTimingPushWorker.KEY_SUMMARY)
            WorkInfo.State.FAILED -> "Unable to send auspicious timing push notification."
            else -> null
        }
    }

    private fun workNameFor(window: AuspiciousPushWindow): String = "$WORK_PREFIX${window.id}"
}
