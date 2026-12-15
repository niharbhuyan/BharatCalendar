package com.example.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Coordinates periodic daily WorkManager scheduling and on-demand checks for regional festival alerts.
 */
object FestivalAlertScheduler {
    const val UNIQUE_PERIODIC_WORK_NAME = "bharat_festival_alerts_periodic"
    const val UNIQUE_IMMEDIATE_WORK_NAME = "bharat_festival_alerts_immediate"

    fun syncPeriodicSchedule(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!enabled || !FestivalNotificationHelper.hasNotificationPermission(context)) {
            workManager.cancelUniqueWork(UNIQUE_PERIODIC_WORK_NAME)
            return
        }

        val initialDelayMs = DailyPanchangNotificationScheduler.computeInitialDelayMillis(
            now = java.util.Calendar.getInstance(),
            targetHourOfDay = 7,
            targetMinute = 30
        )

        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(false)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<FestivalAlertWorker>(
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

    fun triggerImmediateCheck(context: Context): UUID {
        val workManager = WorkManager.getInstance(context.applicationContext)
        val request = OneTimeWorkRequestBuilder<FestivalAlertWorker>()
            .setInputData(workDataOf(FestivalAlertWorker.KEY_IS_IMMEDIATE_CHECK to true))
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
            WorkInfo.State.SUCCEEDED -> info.outputData.getString(FestivalAlertWorker.KEY_SUMMARY)
            WorkInfo.State.FAILED -> "Festival alert check failed."
            else -> null
        }
    }
}
