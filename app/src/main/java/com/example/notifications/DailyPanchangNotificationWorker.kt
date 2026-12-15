package com.example.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.local.GuestCalendarStore
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.localization.IndianLanguageRegistry
import com.example.widget.PanchangAppWidgetProvider
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Daily WorkManager task that computes and triggers a daily notification for the current day's
 * Panchang highlights (Tithi, Nakshatra, Yoga, Karana, Abhijit Muhurat, Rahu Kaal, Sunrise/Sunset,
 * and regional Panjika tradition) in the user's selected Indian language.
 */
class DailyPanchangNotificationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val store = GuestCalendarStore(applicationContext)
        val isImmediateTrigger = inputData.getBoolean(KEY_IS_IMMEDIATE_TRIGGER, false)
        val dailyEnabled = store.getDailyPanchangNotificationsEnabled()

        if (!dailyEnabled && !isImmediateTrigger) {
            return Result.success(
                workDataOf(
                    KEY_POSTED to false,
                    KEY_SUMMARY to "Daily Panchang notifications disabled"
                )
            )
        }

        if (!FestivalNotificationHelper.hasNotificationPermission(applicationContext)) {
            return Result.success(
                workDataOf(
                    KEY_POSTED to false,
                    KEY_SUMMARY to "Notification permission not granted"
                )
            )
        }

        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) + 1
        val day = now.get(Calendar.DAY_OF_MONTH)
        val todayIso = "%04d-%02d-%02d".format(year, month, day)

        // Prevent duplicate periodic notifications on the same calendar day unless manually triggered
        val lastNotifiedIso = store.getLastNotifiedPanchangDateIso()
        if (!isImmediateTrigger && lastNotifiedIso == todayIso) {
            return Result.success(
                workDataOf(
                    KEY_POSTED to false,
                    KEY_DATE_ISO to todayIso,
                    KEY_SUMMARY to "Already notified for today ($todayIso)"
                )
            )
        }

        val languageCode = store.getLanguageCode()
        val language = IndianLanguageRegistry.byCode(languageCode)
        val useNativeNumerals = store.getUseNativeNumerals()

        var activeState = IndianState.fromCode(store.getStateCode())
        val savedAnchor = store.getSavedLocationAnchor()
        if (activeState == IndianState.ALL_INDIA && savedAnchor != null) {
            IndianState.resolveFromIndianCoordinates(savedAnchor.latitude, savedAnchor.longitude)?.let {
                activeState = it
            }
        }

        val locationLabel = if (savedAnchor != null && !savedAnchor.locality.isNullOrBlank()) {
            "${savedAnchor.locality}, ${activeState.displayName}"
        } else {
            activeState.displayName
        }

        val offlineRepo = com.example.data.local.room.OfflinePanchangFestivalRepository.getInstance(applicationContext)
        val panchang = offlineRepo.getOrComputePanchang(
            year = year,
            monthOneBased = month,
            day = day,
            language = language,
            state = activeState,
            latitude = savedAnchor?.latitude,
            longitude = savedAnchor?.longitude,
            locationLabel = locationLabel,
            isGpsLocation = savedAnchor != null
        )

        val selectedAlmanacId = store.getSelectedPanjika(language.code)
        val activeAlmanac = RegionalPanjikaCatalog.resolveAlmanac(language.code, selectedAlmanacId)
        val yearHolidays = offlineRepo.getOrSeedFestivalsForStateAndYear(activeState, year)
        val todayHolidays = yearHolidays.filter { it.year == year && it.month == month && it.day == day }
            .ifEmpty { HolidayDatabase.holidaysForDate(year, month, day, activeState) }

        val content = FestivalNotificationHelper.formatDailyPanchangNotificationContent(
            year = year,
            monthOneBased = month,
            day = day,
            panchang = panchang,
            languageCode = language.code,
            useNativeNumerals = useNativeNumerals,
            almanacName = activeAlmanac.nativeName,
            todayFestivals = todayHolidays
        )

        val posted = FestivalNotificationHelper.postDailyPanchangNotification(
            context = applicationContext,
            content = content
        )

        if (posted) {
            store.setLastNotifiedPanchangDateIso(todayIso)
        }
        PanchangAppWidgetProvider.refreshAllWidgets(applicationContext)

        val summary = if (posted) {
            "Daily Panchang sent (${language.nativeName}): ${content.tithiHighlight} · ${content.nakshatraHighlight}"
        } else {
            "Unable to post Daily Panchang notification"
        }

        return Result.success(
            workDataOf(
                KEY_POSTED to posted,
                KEY_DATE_ISO to todayIso,
                KEY_TITHI to content.tithiHighlight,
                KEY_NAKSHATRA to content.nakshatraHighlight,
                KEY_SUMMARY to summary
            )
        )
    }

    companion object {
        const val KEY_IS_IMMEDIATE_TRIGGER = "is_immediate_panchang_trigger"
        const val KEY_POSTED = "panchang_notification_posted"
        const val KEY_DATE_ISO = "panchang_date_iso"
        const val KEY_TITHI = "panchang_tithi"
        const val KEY_NAKSHATRA = "panchang_nakshatra"
        const val KEY_SUMMARY = "panchang_notification_summary"
    }
}

/**
 * Schedules the daily 24-hour periodic WorkManager job for Daily Panchang highlights (Tithi & Nakshatra)
 * aligned to the user's preferred morning notification hour, and supports immediate on-demand triggers.
 */
object DailyPanchangNotificationScheduler {
    const val UNIQUE_PERIODIC_WORK_NAME = "bharat_daily_panchang_highlights_periodic"
    const val UNIQUE_IMMEDIATE_WORK_NAME = "bharat_daily_panchang_highlights_immediate"

    /**
     * Computes the initial delay in milliseconds from [now] until the next occurrence of
     * [targetHourOfDay]:[targetMinute]. If the target time today has already passed, schedules for tomorrow.
     */
    fun computeInitialDelayMillis(
        now: Calendar,
        targetHourOfDay: Int,
        targetMinute: Int = 0
    ): Long {
        val safeHour = targetHourOfDay.coerceIn(0, 23)
        val safeMinute = targetMinute.coerceIn(0, 59)
        val target = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, safeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_MONTH, 1)
        }
        return (target.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
    }

    fun formatScheduleHourLabel(hourOfDay: Int): String {
        val safe = hourOfDay.coerceIn(0, 23)
        return when {
            safe == 0 -> "12:00 AM"
            safe < 12 -> "$safe:00 AM"
            safe == 12 -> "12:00 PM"
            else -> "${safe - 12}:00 PM"
        }
    }

    fun syncDailySchedule(
        context: Context,
        enabled: Boolean,
        targetHourOfDay: Int = 6
    ) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!enabled || !FestivalNotificationHelper.hasNotificationPermission(context)) {
            workManager.cancelUniqueWork(UNIQUE_PERIODIC_WORK_NAME)
            return
        }

        val initialDelayMs = computeInitialDelayMillis(
            now = Calendar.getInstance(),
            targetHourOfDay = targetHourOfDay
        )

        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(false)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<DailyPanchangNotificationWorker>(
            24,
            TimeUnit.HOURS
        )
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .setConstraints(constraints)
            .addTag(UNIQUE_PERIODIC_WORK_NAME)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            periodicRequest
        )
    }

    fun triggerImmediatePanchangNotification(context: Context): UUID {
        val workManager = WorkManager.getInstance(context.applicationContext)
        val request = OneTimeWorkRequestBuilder<DailyPanchangNotificationWorker>()
            .setInputData(workDataOf(DailyPanchangNotificationWorker.KEY_IS_IMMEDIATE_TRIGGER to true))
            .addTag(UNIQUE_IMMEDIATE_WORK_NAME)
            .build()

        workManager.enqueueUniqueWork(
            UNIQUE_IMMEDIATE_WORK_NAME,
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
            WorkInfo.State.SUCCEEDED -> info.outputData.getString(DailyPanchangNotificationWorker.KEY_SUMMARY)
            WorkInfo.State.FAILED -> "Daily Panchang notification check failed."
            else -> null
        }
    }
}
