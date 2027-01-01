package com.example.notifications

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.holidays.IndianState
import com.example.data.local.GuestCalendarStore
import com.example.data.odia.OdiaCalendarStore
import com.example.data.odia.OdiaCalendarSyncService
import com.example.data.panchang.AppAutoSyncStore
import com.example.data.panchang.UniversalCalendarSyncService
import com.example.localization.IndianLanguageRegistry
import com.example.widget.PanchangAppWidgetProvider
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Daily background WorkManager task keeping the entire Bharat Calendar app automatically updated:
 * - Refreshes live Panchang & regional Panjika observances in the active Indian language + state
 * - Syncs all 8 Odia Panjika editions when stale
 * - Re-checks regional festival alerts
 */
class AppDailyAutoSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val autoSyncStore = AppAutoSyncStore(applicationContext)
        val guestStore = GuestCalendarStore(applicationContext)
        val odiaStore = OdiaCalendarStore(applicationContext)

        val currentState = autoSyncStore.currentState()
        if (!currentState.autoUpdateEnabled && !inputData.getBoolean(KEY_FORCE_RUN, false)) {
            return Result.success()
        }

        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val todayIso = "%04d-%02d-%02d".format(year, month, day)

        val language = IndianLanguageRegistry.byCode(guestStore.getLanguageCode())
        val state = IndianState.fromCode(guestStore.getStateCode())

        val universalService = UniversalCalendarSyncService()
        val universalResult = universalService.fetchDailyPanjikaSnapshot(
            todayIso = todayIso,
            year = year,
            monthOneBased = month,
            day = day,
            language = language,
            state = state,
            isBackgroundAutoSync = true
        )

        universalResult.fold(
            onSuccess = { snapshot ->
                autoSyncStore.saveDailySnapshot(
                    snapshot = snapshot,
                    statusMessage = "Auto-updated daily (${language.nativeName} · $todayIso)"
                )
            },
            onFailure = { err ->
                Log.w(TAG, "Daily regional Panjika sync deferred: ${err.message}")
                autoSyncStore.recordDailySyncStatus(
                    "Built-in astronomical Panchang & calendar active ($todayIso)"
                )
            }
        )

        // Also keep Odia Panjika calendars refreshed daily if enabled
        if (odiaStore.currentState().autoUpdateEnabled) {
            val odiaSync = OdiaCalendarSyncService()
            val edition = odiaStore.currentState().selectedEdition
            odiaSync.fetchLiveOdiaUpdates(
                year = year,
                monthOneBased = month,
                activeEdition = edition,
                isBackgroundAutoSync = true
            ).onSuccess { (summary, notes) ->
                odiaStore.saveLiveSyncResult(
                    notes = notes,
                    syncedEpochMs = System.currentTimeMillis(),
                    statusMessage = "Daily auto-sync (${edition.odiaName}): $summary"
                )
            }
        }

        // Automatically refresh daily Horoscope (Rashifal) for the user's active Rashi & language
        val horoscopeStore = com.example.data.panchang.HoroscopeAutoStore(applicationContext)
        val rashiIdx = guestStore.getUserRashiIndex()
        if (horoscopeStore.currentState().autoUpdateEnabled &&
            horoscopeStore.isSnapshotStale(todayIso, rashiIdx, language.code)
        ) {
            val dailyReport = com.example.data.panchang.VedicHoroscopeEngine.computeHoroscope(
                rashi = com.example.data.panchang.VedicRashi.byIndex(rashiIdx),
                period = com.example.data.panchang.HoroscopePeriod.DAILY,
                year = year,
                monthOneBased = month,
                day = day,
                language = language,
                state = state
            )
            com.example.data.panchang.HoroscopeLiveSyncService()
                .fetchLiveHoroscopeSnapshot(
                    report = dailyReport,
                    language = language,
                    isBackgroundAutoSync = true
                )
                .onSuccess { snapshot ->
                    horoscopeStore.saveSnapshot(
                        snapshot = snapshot,
                        statusMessage = "Auto-updated daily (${dailyReport.rashi.sanskritName} · $todayIso)"
                    )
                }
        }

        val anchor = guestStore.getSavedLocationAnchor()
        WatchBridgeNotificationHelper.syncForTodayInBackground(
            context = applicationContext,
            languageCode = language.code,
            stateCode = state.code,
            latitude = anchor?.latitude,
            longitude = anchor?.longitude
        )

        // Automatically compute daily Panchak, Bhadra, Tarabala & Chandrabala overlay + Aarti match + Lunar Tithi reminders
        val todayHolidays = com.example.data.holidays.HolidayDatabase.holidaysForDate(year, month, day, state)
        val personalScore = com.example.data.panchang.PersonalizedDayScoreEngine.computeForDate(
            year = year,
            monthOneBased = month,
            day = day,
            userRashi = com.example.data.panchang.VedicRashi.byIndex(rashiIdx),
            userNakshatraIndex = guestStore.getUserNakshatraIndex(),
            language = language,
            state = state,
            latitude = anchor?.latitude,
            longitude = anchor?.longitude
        )
        val recommendedTrack = com.example.data.panchang.DevotionalAartiEngine.recommendedTrackForDate(
            year = year,
            monthOneBased = month,
            day = day,
            todayHolidays = todayHolidays
        )
        val resolvedAnniversaries = com.example.data.panchang.LunarAnniversaryEngine.resolveAllSorted(
            records = guestStore.lunarAnniversariesFlow.value,
            fromYear = year,
            fromMonth = month,
            fromDay = day,
            language = language,
            state = state,
            latitude = anchor?.latitude,
            longitude = anchor?.longitude
        )
        val smartStore = com.example.data.panchang.SmartFeaturesAutoStore(applicationContext)
        val nextLunarAlert = resolvedAnniversaries.firstOrNull {
            it.daysUntil in 0..it.record.reminderLeadDays.coerceAtLeast(0)
        }
        if (nextLunarAlert != null &&
            !smartStore.wasLunarAlertDispatchedToday(todayIso) &&
            guestStore.getNotificationsEnabled() &&
            FestivalNotificationHelper.hasNotificationPermission(applicationContext)
        ) {
            val dayLabel = when (nextLunarAlert.daysUntil) {
                0 -> "Today"
                1 -> "Tomorrow"
                else -> "In ${nextLunarAlert.daysUntil} days"
            }
            val personSuffix = nextLunarAlert.record.personName.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
            FestivalNotificationHelper.postRemotePushNotification(
                context = applicationContext,
                title = "Lunar Tithi Reminder ($dayLabel): ${nextLunarAlert.record.title}$personSuffix",
                body = "${nextLunarAlert.masaLabel} · ${nextLunarAlert.pakshaLabel} ${nextLunarAlert.tithiLabel} (${nextLunarAlert.nextDateIso})",
                channelId = FestivalNotificationHelper.EVENT_CHANNEL_ID,
                dateIso = nextLunarAlert.nextDateIso,
                openTab = FestivalNotificationHelper.TAB_CALENDAR
            )
            smartStore.markLunarAlertDispatched(todayIso)
        }
        val nextSummary = resolvedAnniversaries.firstOrNull()?.let {
            "${it.record.title} (${it.tithiLabel}) · ${it.nextDateIso}"
        }.orEmpty()

        // Panchak, Bhadra & Gandmool daily auto-scan & notification
        val cautionReport = com.example.data.panchang.PanchakBhadraGandmoolEngine.computeReport(
            startYear = year,
            startMonthOneBased = month,
            startDay = day,
            daysToScan = 14,
            language = language,
            state = state,
            latitude = anchor?.latitude,
            longitude = anchor?.longitude
        )
        val hasTodayCaution = cautionReport.todayPanchak != null ||
            cautionReport.todayBhadra?.isPrithviLoka == true ||
            cautionReport.todayGandmool != null
        if (hasTodayCaution &&
            guestStore.getPanchakBhadraAlertsEnabled() &&
            !smartStore.wasCautionAlertDispatchedToday(todayIso) &&
            guestStore.getNotificationsEnabled() &&
            FestivalNotificationHelper.hasNotificationPermission(applicationContext)
        ) {
            val detail = listOfNotNull(
                cautionReport.todayPanchak?.let { "${it.panchakType} (${it.nakshatraName})" },
                cautionReport.todayBhadra?.let { "Bhadra ${it.bhadraStartIst}–${it.bhadraEndIst} (${it.lokaName})" },
                cautionReport.todayGandmool?.let { "Gandmool ${it.nakshatraName} Pada ${it.pada}" }
            ).joinToString(" · ")
            FestivalNotificationHelper.postRemotePushNotification(
                context = applicationContext,
                title = "Panchak / Bhadra Caution ($todayIso)",
                body = detail,
                channelId = FestivalNotificationHelper.DAILY_PANCHANG_CHANNEL_ID,
                dateIso = todayIso,
                openTab = FestivalNotificationHelper.TAB_CALENDAR
            )
            smartStore.markCautionAlertDispatched(todayIso)
        }

        // Pitru Paksha / Sarva Pitru Amavasya auto-check & Shraddha reminder
        val pitruSchedule = com.example.data.panchang.ShraddhaPitruPakshaEngine.computeScheduleForYear(
            targetYear = year,
            referenceYear = year,
            referenceMonthOneBased = month,
            referenceDay = day,
            language = language,
            state = state,
            latitude = anchor?.latitude,
            longitude = anchor?.longitude
        )
        val pitruSummary = if (pitruSchedule.isCurrentlyActive) {
            val todayShraddha = pitruSchedule.mahalayaDays.firstOrNull { it.dateIso == todayIso }
            "Pitru Paksha Active · ${todayShraddha?.specialObservanceTitle ?: "Tarpan & Aparahna Kaal"}"
        } else {
            "Pitru Paksha ${pitruSchedule.startDateIso} – ${pitruSchedule.endDateIso}"
        }
        if ((pitruSchedule.isCurrentlyActive || pitruSchedule.daysUntilStart in 0..3) &&
            !smartStore.wasPitruAlertDispatchedToday(todayIso) &&
            guestStore.getNotificationsEnabled() &&
            FestivalNotificationHelper.hasNotificationPermission(applicationContext)
        ) {
            FestivalNotificationHelper.postRemotePushNotification(
                context = applicationContext,
                title = if (pitruSchedule.isCurrentlyActive) "Pitru Paksha Shraddha Today" else "Pitru Paksha Starts Soon",
                body = pitruSummary,
                channelId = FestivalNotificationHelper.EVENT_CHANNEL_ID,
                dateIso = todayIso,
                openTab = FestivalNotificationHelper.TAB_CALENDAR
            )
            smartStore.markPitruAlertDispatched(todayIso)
        }

        // Roll over daily quiz state for today's date automatically
        guestStore.rolloverQuizDateIfNeeded(todayIso)

        smartStore.saveDailyAutoUpdate(
            dateIso = todayIso,
            personalScoreReport = personalScore,
            recommendedTrack = recommendedTrack,
            nextLunarAlertSummary = nextSummary,
            cautionHeadline = cautionReport.todayHeadlineBadge,
            pitruPakshaSummary = pitruSummary,
            dailyQuizSyncedIso = todayIso
        )

        val vratPrefs = com.example.data.local.VratTrackerStore(applicationContext).currentState()
        if (vratPrefs.autoSyncRemindersEnabled) {
            MuhuratAlertScheduler.syncPeriodicSchedule(applicationContext, true)
        }
        AuspiciousTimingPushScheduler.syncAllTimedPushes(applicationContext)
        PushTopicSubscriptionManager.syncSubscriptions(applicationContext)

        PanchangAppWidgetProvider.refreshAllWidgets(applicationContext)
        return Result.success()
    }

    companion object {
        const val KEY_FORCE_RUN = "force_daily_app_sync"
        private const val TAG = "AppDailyAutoSyncWorker"
    }
}

object AppDailyAutoSyncScheduler {
    private const val DAILY_SYNC_WORK_NAME = "bharat_full_app_daily_auto_sync"
    private const val IMMEDIATE_SYNC_WORK_NAME = "bharat_full_app_immediate_sync"

    fun syncDailySchedule(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!enabled) {
            workManager.cancelUniqueWork(DAILY_SYNC_WORK_NAME)
            return
        }
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<AppDailyAutoSyncWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .addTag("bharat_daily_auto_update")
            .build()

        workManager.enqueueUniquePeriodicWork(
            DAILY_SYNC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun triggerImmediateSync(context: Context) {
        val request = OneTimeWorkRequestBuilder<AppDailyAutoSyncWorker>()
            .setInputData(androidx.work.workDataOf(AppDailyAutoSyncWorker.KEY_FORCE_RUN to true))
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            IMMEDIATE_SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
