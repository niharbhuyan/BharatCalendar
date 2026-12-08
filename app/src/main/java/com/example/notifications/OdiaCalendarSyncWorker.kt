package com.example.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.odia.OdiaCalendarStore
import com.example.data.odia.OdiaCalendarSyncService
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Background WorkManager worker that periodically refreshes Odia Panjika monthly highlights
 * across all Odia calendars (Kohinoor, Jagannath, Biraja, Radharaman, Bhagyadeep, Utkal).
 */
class OdiaCalendarSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = OdiaCalendarStore(applicationContext)
        val state = store.currentState()
        val forceSync = inputData.getBoolean(KEY_FORCE_SYNC, false)

        if (!state.autoUpdateEnabled && !forceSync) {
            return Result.success(workDataOf(KEY_STATUS to "Auto-update paused"))
        }

        store.setSyncing(true)
        val cal = Calendar.getInstance()
        val year = inputData.getInt(KEY_TARGET_YEAR, cal.get(Calendar.YEAR))
        val month = inputData.getInt(KEY_TARGET_MONTH, cal.get(Calendar.MONTH) + 1)

        val syncService = OdiaCalendarSyncService()
        val result = syncService.fetchLiveOdiaUpdates(
            year = year,
            monthOneBased = month,
            activeEdition = state.selectedEdition,
            isBackgroundAutoSync = !forceSync
        )

        return result.fold(
            onSuccess = { (summary, notes) ->
                val statusMsg = "Auto-updated (${state.selectedEdition.englishName}): $summary"
                store.saveLiveSyncResult(
                    notes = notes,
                    syncedEpochMs = System.currentTimeMillis(),
                    statusMessage = statusMsg
                )
                Result.success(workDataOf(KEY_STATUS to statusMsg, KEY_COUNT to notes.size))
            },
            onFailure = { err ->
                val errMsg = err.localizedMessage ?: "Live sync unavailable; using built-in Panjika."
                store.recordSyncFailure(errMsg)
                if (forceSync) Result.failure(workDataOf(KEY_STATUS to errMsg)) else Result.retry()
            }
        )
    }

    companion object {
        const val KEY_FORCE_SYNC = "force_sync"
        const val KEY_TARGET_YEAR = "target_year"
        const val KEY_TARGET_MONTH = "target_month"
        const val KEY_STATUS = "sync_status"
        const val KEY_COUNT = "synced_count"
    }
}

object OdiaCalendarSyncScheduler {
    const val UNIQUE_PERIODIC_SYNC_WORK = "bharat_odia_panjika_auto_sync"
    const val UNIQUE_IMMEDIATE_SYNC_WORK = "bharat_odia_panjika_immediate_sync"

    fun syncSchedule(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context.applicationContext)
        if (!enabled) {
            wm.cancelUniqueWork(UNIQUE_PERIODIC_SYNC_WORK)
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<OdiaCalendarSyncWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .addTag(UNIQUE_PERIODIC_SYNC_WORK)
            .build()

        wm.enqueueUniquePeriodicWork(
            UNIQUE_PERIODIC_SYNC_WORK,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun triggerImmediateSync(
        context: Context,
        year: Int,
        monthOneBased: Int
    ): UUID {
        val wm = WorkManager.getInstance(context.applicationContext)
        val request = OneTimeWorkRequestBuilder<OdiaCalendarSyncWorker>()
            .setInputData(
                workDataOf(
                    OdiaCalendarSyncWorker.KEY_FORCE_SYNC to true,
                    OdiaCalendarSyncWorker.KEY_TARGET_YEAR to year,
                    OdiaCalendarSyncWorker.KEY_TARGET_MONTH to monthOneBased
                )
            )
            .addTag(UNIQUE_IMMEDIATE_SYNC_WORK)
            .build()

        wm.enqueueUniqueWork(
            UNIQUE_IMMEDIATE_SYNC_WORK,
            ExistingWorkPolicy.REPLACE,
            request
        )
        return request.id
    }
}
