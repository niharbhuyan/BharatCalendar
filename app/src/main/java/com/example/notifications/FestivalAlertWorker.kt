package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.firebase.CalendarEvent
import com.example.data.firebase.CalendarRepository
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayVisibilityStore
import com.example.data.holidays.IndianState
import com.example.data.local.GuestCalendarStore
import com.example.localization.IndianLanguageRegistry
import com.example.widget.PanchangAppWidgetProvider
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.util.Calendar
import kotlin.math.roundToInt

/**
 * WorkManager worker that evaluates:
 * 1) Upcoming national and regional festivals against saved Indian state/location settings, AND
 * 2) Synced Firestore personal events (and guest events) that have per-event reminders enabled.
 */
class FestivalAlertWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = GuestCalendarStore(applicationContext)
        val isImmediateCheck = inputData.getBoolean(KEY_IS_IMMEDIATE_CHECK, false)
        val notificationsEnabled = store.getNotificationsEnabled()

        if (!notificationsEnabled && !isImmediateCheck) {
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
        if (activeState == IndianState.ALL_INDIA) {
            store.getSavedLocationAnchor()?.let { anchor ->
                IndianState.resolveFromIndianCoordinates(anchor.latitude, anchor.longitude)?.let {
                    activeState = it
                }
            }
        }

        val languageCode = store.getLanguageCode()
        val useNativeNumerals = store.getUseNativeNumerals()
        val leadDays = store.getNotificationLeadDays()
        val regionalOnly = store.getRegionalOnlyAlerts()
        val enabledReligions = store.getNotificationReligions()
        val enabledSignificances = store.getNotificationSignificances()
        val mutedHolidayKeys = store.getMutedHolidayAlertKeys()
        val hiddenKeys = HolidayVisibilityStore(applicationContext).stateFlow.value.hiddenHolidayKeys
        val now = Calendar.getInstance()

        // 1. Evaluate synced Firestore / local personal event reminders
        val personalEvents = loadEventsForReminders(store)
        val notifiedEventKeys = store.getNotifiedEventKeys()
        val newlyNotifiedEvents = mutableSetOf<String>()
        var sentEventCount = 0
        var firstEventTitle: String? = null
        var firstEventDaysUntil = 0

        for (evt in personalEvents) {
            if (!evt.reminderEnabled) continue
            val daysUntil = daysUntilIsoDate(evt.dateIso, now) ?: continue
            val maxWindow = evt.reminderLeadDays.coerceIn(0, 14)
            if (daysUntil !in 0..maxWindow) continue

            val phaseTag = if (daysUntil == 0) "day0" else "lead_$maxWindow"
            val dedupKey = "${evt.id}_${evt.dateIso}_$phaseTag"
            if (!isImmediateCheck && dedupKey in notifiedEventKeys) continue

            val posted = FestivalNotificationHelper.postPersonalEventReminder(
                context = applicationContext,
                event = evt,
                languageCode = languageCode,
                useNativeNumerals = useNativeNumerals,
                daysUntil = daysUntil
            )
            if (posted) {
                sentEventCount++
                newlyNotifiedEvents.add(dedupKey)
                if (firstEventTitle == null) {
                    firstEventTitle = evt.title
                    firstEventDaysUntil = daysUntil
                }
            }
            if (isImmediateCheck && sentEventCount >= 2) break
        }
        if (newlyNotifiedEvents.isNotEmpty() && !isImmediateCheck) {
            store.markEventRemindersNotified(newlyNotifiedEvents)
        }

        // 2. Evaluate regional & cultural festival alerts (Hindu, Islamic, Sikh, Christian, etc.)
        val upcomingInWindow = HolidayDatabase.upcomingHolidaysWithinDays(
            fromCalendar = now,
            withinDays = leadDays,
            state = activeState,
            regionalOnly = regionalOnly,
            enabledReligions = enabledReligions,
            enabledSignificances = enabledSignificances,
            mutedHolidayKeys = mutedHolidayKeys
        ).filterNot { it.holiday.canonicalPreferenceKey() in hiddenKeys }

        val candidates = if (upcomingInWindow.isNotEmpty()) {
            upcomingInWindow
        } else if (isImmediateCheck) {
            listOfNotNull(
                HolidayDatabase.upcomingHolidaysWithinDays(
                    fromCalendar = now,
                    withinDays = 365,
                    state = activeState,
                    regionalOnly = regionalOnly,
                    enabledReligions = enabledReligions,
                    enabledSignificances = enabledSignificances,
                    mutedHolidayKeys = mutedHolidayKeys
                ).firstOrNull { it.holiday.canonicalPreferenceKey() !in hiddenKeys }
            )
        } else {
            emptyList()
        }

        val notifiedFestivalKeys = store.getNotifiedFestivalKeys()
        val newlyNotifiedFestivals = mutableSetOf<String>()
        var sentFestivalCount = 0
        var firstNotifiedName: String? = null
        var firstDaysUntil = 0

        for (item in candidates) {
            val phaseTag = if (item.daysUntil == 0) "day0" else "lead"
            val dedupKey = "${item.holiday.id}_${activeState.code}_$phaseTag"
            if (!isImmediateCheck && dedupKey in notifiedFestivalKeys) {
                continue
            }

            val posted = FestivalNotificationHelper.postFestivalNotification(
                context = applicationContext,
                holiday = item.holiday,
                languageCode = languageCode,
                useNativeNumerals = useNativeNumerals,
                state = activeState,
                daysUntil = item.daysUntil
            )
            if (posted) {
                sentFestivalCount++
                newlyNotifiedFestivals.add(dedupKey)
                if (firstNotifiedName == null) {
                    firstNotifiedName = item.holiday.localizedTitle(languageCode)
                    firstDaysUntil = item.daysUntil
                }
            }
            if (isImmediateCheck && sentFestivalCount >= 2) break
        }

        if (newlyNotifiedFestivals.isNotEmpty() && !isImmediateCheck) {
            store.markFestivalsNotified(newlyNotifiedFestivals)
        }

        val totalSent = sentEventCount + sentFestivalCount
        val langName = IndianLanguageRegistry.byCode(languageCode).nativeName
        val summary = when {
            sentEventCount > 0 && sentFestivalCount > 0 ->
                "Sent $sentEventCount event reminder(s) & $sentFestivalCount festival alert(s) ($langName)"
            sentEventCount > 0 && firstEventTitle != null -> {
                val whenLabel = formatCountdown(firstEventDaysUntil)
                "Sent $sentEventCount event reminder(s) · Next: $firstEventTitle ($whenLabel)"
            }
            sentFestivalCount > 0 && firstNotifiedName != null -> {
                val whenLabel = formatCountdown(firstDaysUntil)
                "Sent $sentFestivalCount alert(s) for ${activeState.displayName} ($langName) · Next: $firstNotifiedName ($whenLabel)"
            }
            else ->
                "No new event reminders or festivals due in window"
        }

        PanchangAppWidgetProvider.refreshAllWidgets(applicationContext)

        return Result.success(
            workDataOf(
                KEY_NOTIFIED_COUNT to totalSent,
                KEY_SUMMARY to summary
            )
        )
    }

    private suspend fun loadEventsForReminders(store: GuestCalendarStore): List<CalendarEvent> {
        val uid = Firebase.auth.currentUser?.uid
        val guestEvents = store.getGuestEvents()
        if (uid.isNullOrBlank()) {
            return guestEvents
        }
        val repoResult = CalendarRepository(applicationContext).fetchEventsOnce(uid)
        val cloudEvents = repoResult.getOrElse {
            store.getCachedReminderEvents()
        }
        if (repoResult.isSuccess) {
            store.cacheSyncedEventsForReminders(cloudEvents)
        }
        return (cloudEvents + guestEvents).distinctBy { it.id }
    }

    private fun daysUntilIsoDate(dateIso: String, now: Calendar): Int? {
        val parts = dateIso.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null

        val todayMidnight = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val targetMidnight = Calendar.getInstance().apply {
            set(y, m - 1, d, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffDays = ((targetMidnight.timeInMillis - todayMidnight.timeInMillis).toDouble() / 86_400_000.0).roundToInt()
        return diffDays
    }

    private fun formatCountdown(daysUntil: Int): String = when (daysUntil) {
        0 -> "today"
        1 -> "tomorrow"
        else -> "in $daysUntil days"
    }

    companion object {
        const val KEY_IS_IMMEDIATE_CHECK = "is_immediate_check"
        const val KEY_NOTIFIED_COUNT = "notified_count"
        const val KEY_SUMMARY = "summary"
    }
}
