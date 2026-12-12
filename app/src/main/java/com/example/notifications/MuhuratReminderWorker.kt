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
import com.example.data.holidays.IndianState
import com.example.data.local.GuestCalendarStore
import com.example.localization.IndianLanguageRegistry
import com.example.widget.PanchangAppWidgetProvider
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * WorkManager worker that computes and dispatches local reminders for upcoming auspicious
 * Muhurats (today's Abhijit Muhurat / Amrit Kaal, Ekadashi, Purnima, Siddha Yogas, and
 * high-grade Vivah / Griha Pravesh / Business Launch Shubh Muhurats).
 */
class MuhuratReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = GuestCalendarStore(applicationContext)
        val isImmediateCheck = inputData.getBoolean(KEY_IS_IMMEDIATE_CHECK, false)
        val enabled = store.getMuhuratNotificationsEnabled()

        if (!enabled && !isImmediateCheck) {
            return Result.success(workDataOf(KEY_NOTIFIED_COUNT to 0))
        }

        if (!FestivalNotificationHelper.hasNotificationPermission(applicationContext)) {
            return Result.success(
                workDataOf(
                    KEY_NOTIFIED_COUNT to 0,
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
        val leadDays = store.getMuhuratNotificationLeadDays()
        val includeDaily = store.getMuhuratIncludeDailyWindows()
        val ceremonies = store.getMuhuratAlertCeremonies()
        val now = Calendar.getInstance()

        var candidates = AuspiciousMuhuratReminderEngine.findUpcomingAuspiciousMuhurats(
            fromCalendar = now,
            withinDays = leadDays,
            languageCode = languageCode,
            state = activeState,
            useNativeNumerals = useNativeNumerals,
            latitude = anchor?.latitude,
            longitude = anchor?.longitude,
            locality = anchor?.locality,
            includeDailyWindows = includeDaily,
            selectedCeremonies = ceremonies,
            maxResults = if (isImmediateCheck) 2 else 4
        )

        // When user taps "Check Muhurat Reminders Now", look further ahead if nothing is in the short window
        if (candidates.isEmpty() && isImmediateCheck) {
            candidates = AuspiciousMuhuratReminderEngine.findUpcomingAuspiciousMuhurats(
                fromCalendar = now,
                withinDays = 45,
                languageCode = languageCode,
                state = activeState,
                useNativeNumerals = useNativeNumerals,
                latitude = anchor?.latitude,
                longitude = anchor?.longitude,
                locality = anchor?.locality,
                includeDailyWindows = true,
                selectedCeremonies = ceremonies,
                maxResults = 2
            )
        }

        val notifiedKeys = store.getNotifiedMuhuratKeys()
        val newlyNotified = mutableSetOf<String>()
        var sentCount = 0
        var firstTitle: String? = null
        var firstWindow: String? = null

        for (reminder in candidates) {
            val phaseTag = if (reminder.daysUntil == 0) "day0" else "lead_$leadDays"
            val dedupKey = "${reminder.id}_${activeState.code}_$phaseTag"
            if (!isImmediateCheck && dedupKey in notifiedKeys) {
                continue
            }

            val content = FestivalNotificationHelper.formatAuspiciousMuhuratNotificationContent(
                reminder = reminder,
                languageCode = languageCode,
                useNativeNumerals = useNativeNumerals
            )
            val posted = FestivalNotificationHelper.postAuspiciousMuhuratNotification(
                context = applicationContext,
                content = content
            )
            if (posted) {
                sentCount++
                newlyNotified.add(dedupKey)
                if (firstTitle == null) {
                    firstTitle = reminder.title
                    firstWindow = reminder.timeWindow
                }
            }
            if (isImmediateCheck && sentCount >= 2) break
        }

        if (newlyNotified.isNotEmpty() && !isImmediateCheck) {
            store.markMuhuratsNotified(newlyNotified)
        }

        // Keep home screen Panchang widget fresh whenever the worker runs
        PanchangAppWidgetProvider.refreshAllWidgets(applicationContext)

        val langName = IndianLanguageRegistry.byCode(languageCode).nativeName
        val summary = if (sentCount > 0 && firstTitle != null) {
            "Sent $sentCount Muhurat reminder(s) ($langName) · $firstTitle (${firstWindow.orEmpty()})"
        } else {
            "No new auspicious Muhurat reminders due in window"
        }

        return Result.success(
            workDataOf(
                KEY_NOTIFIED_COUNT to sentCount,
                KEY_SUMMARY to summary
            )
        )
    }

    companion object {
        const val KEY_IS_IMMEDIATE_CHECK = "is_immediate_muhurat_check"
        const val KEY_NOTIFIED_COUNT = "muhurat_notified_count"
        const val KEY_SUMMARY = "muhurat_summary"
    }
}

/**
 * Coordinates periodic daily WorkManager scheduling and on-demand checks for local auspicious
 * Muhurat reminders (Play-policy compliant — uses WorkManager, no exact alarms).
 */
object MuhuratAlertScheduler {
    const val UNIQUE_PERIODIC_WORK_NAME = "bharat_auspicious_muhurat_alerts_periodic"
    const val UNIQUE_IMMEDIATE_WORK_NAME = "bharat_auspicious_muhurat_alerts_immediate"

    fun syncPeriodicSchedule(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!enabled || !FestivalNotificationHelper.hasNotificationPermission(context)) {
            workManager.cancelUniqueWork(UNIQUE_PERIODIC_WORK_NAME)
            return
        }

        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(false)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<MuhuratReminderWorker>(
            24,
            TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .addTag(UNIQUE_PERIODIC_WORK_NAME)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            periodicRequest
        )
    }

    fun triggerImmediateCheck(context: Context): UUID {
        val workManager = WorkManager.getInstance(context.applicationContext)
        val request = OneTimeWorkRequestBuilder<MuhuratReminderWorker>()
            .setInputData(workDataOf(MuhuratReminderWorker.KEY_IS_IMMEDIATE_CHECK to true))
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
            WorkInfo.State.SUCCEEDED -> info.outputData.getString(MuhuratReminderWorker.KEY_SUMMARY)
            WorkInfo.State.FAILED -> "Auspicious Muhurat reminder check failed."
            else -> null
        }
    }
}
