package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.holidays.IndianState
import com.example.data.local.GuestCalendarStore
import com.example.localization.IndianLanguageRegistry
import java.util.Calendar

/**
 * Play-policy-compliant local AlarmManager scheduler and BroadcastReceiver for:
 * - Daily Vedic Panchang morning briefings
 * - Local Sunrise (Suryodaya) & Sunset (Suryast / Sandhya) alerts
 * - Festival Fast (Vrat) & eve-before preparation reminders (Ekadashi, Pradosh,
 *   Sankashti, Purnima, Amavasya, Karwa Chauth, Navratri)
 *
 * Uses AlarmManager.setExactAndAllowWhileIdle only when already permitted on the device
 * (API < 31 or AlarmManager.canScheduleExactAlarms() == true), and cleanly falls back to
 * setAndAllowWhileIdle otherwise. No restricted USE_EXACT_ALARM permission is requested.
 */
class PanchangAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        val action = intent?.action ?: return
        if (action != PanchangAlarmScheduler.ACTION_FIRE_PANCHANG_ALARM) return

        val typeId = intent.getStringExtra(PanchangAlarmScheduler.EXTRA_ALARM_TYPE).orEmpty()
        val title = intent.getStringExtra(PanchangAlarmScheduler.EXTRA_TITLE).orEmpty()
        val body = intent.getStringExtra(PanchangAlarmScheduler.EXTRA_BODY).orEmpty()
        val bigText = intent.getStringExtra(PanchangAlarmScheduler.EXTRA_BIG_TEXT).orEmpty()
        val dateIso = intent.getStringExtra(PanchangAlarmScheduler.EXTRA_DATE_ISO)
        val openTab = intent.getStringExtra(PanchangAlarmScheduler.EXTRA_OPEN_TAB)
            ?: FestivalNotificationHelper.TAB_PANJIKA

        val alarmType = PanchangAlarmType.entries.firstOrNull { it.id == typeId }
            ?: PanchangAlarmType.DAILY_PANCHANG

        if (title.isNotBlank() && body.isNotBlank()) {
            FestivalNotificationHelper.postPanchangAlarmNotification(
                context = appContext,
                alarmType = alarmType,
                title = title,
                body = body,
                bigTextBody = bigText.ifBlank { body },
                dateIso = dateIso,
                openTab = openTab
            )
        }

        // Automatically chain the next occurrence (tomorrow's sunrise/sunset/panchang or next vrat).
        PanchangAlarmScheduler.rescheduleAllAlarms(appContext)
    }
}

object PanchangAlarmScheduler {
    private const val TAG = "PanchangAlarmScheduler"
    const val ACTION_FIRE_PANCHANG_ALARM = "com.example.notifications.ACTION_FIRE_PANCHANG_ALARM"
    const val EXTRA_ALARM_TYPE = "extra_panchang_alarm_type"
    const val EXTRA_TITLE = "extra_panchang_alarm_title"
    const val EXTRA_BODY = "extra_panchang_alarm_body"
    const val EXTRA_BIG_TEXT = "extra_panchang_alarm_big_text"
    const val EXTRA_DATE_ISO = "extra_panchang_alarm_date_iso"
    const val EXTRA_OPEN_TAB = "extra_panchang_alarm_open_tab"

    /**
     * Computes and registers all enabled local alarms in Android [AlarmManager].
     * Cancels stale alarms for any disabled category.
     * Returns the list of scheduled alarms for live UI display.
     */
    fun rescheduleAllAlarms(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): List<ScheduledPanchangAlarm> {
        val appContext = context.applicationContext
        val store = GuestCalendarStore(appContext)
        val prefs = store.getPanchangAlarmPreferences()
        val language = IndianLanguageRegistry.byCode(store.getLanguageCode())
        var state = IndianState.fromCode(store.getStateCode())
        val anchor = store.getSavedLocationAnchor()
        if (state == IndianState.ALL_INDIA && anchor != null) {
            IndianState.resolveFromIndianCoordinates(anchor.latitude, anchor.longitude)?.let {
                state = it
            }
        }
        val savedLat = anchor?.latitude
        val savedLon = anchor?.longitude
        val locationLabel = anchor?.locality

        FestivalNotificationHelper.createNotificationChannel(appContext, language.code)

        val alarms = PanchangAlarmEngine.computeUpcomingAlarms(
            nowMillis = nowMillis,
            prefs = prefs,
            language = language,
            state = state,
            latitude = savedLat,
            longitude = savedLon,
            locationLabel = locationLabel
        )

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        if (alarmManager == null) {
            Log.w(TAG, "AlarmManager unavailable; returning computed schedule only")
            return alarms
        }

        // First cancel all known alarm request codes so disabled toggles take effect immediately.
        cancelAllAlarms(appContext)

        alarms.forEach { alarm ->
            scheduleAlarm(appContext, alarmManager, alarm)
        }
        return alarms
    }

    fun cancelAllAlarms(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        PanchangAlarmType.entries.forEach { type ->
            val intent = Intent(appContext, PanchangAlarmReceiver::class.java).apply {
                action = ACTION_FIRE_PANCHANG_ALARM
            }
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                type.requestCodeBase,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return false
        return runCatching { alarmManager.canScheduleExactAlarms() }.getOrDefault(false)
    }

    private fun scheduleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        alarm: ScheduledPanchangAlarm
    ) {
        val intent = Intent(context, PanchangAlarmReceiver::class.java).apply {
            action = ACTION_FIRE_PANCHANG_ALARM
            putExtra(EXTRA_ALARM_TYPE, alarm.type.id)
            putExtra(EXTRA_TITLE, alarm.title)
            putExtra(EXTRA_BODY, alarm.body)
            putExtra(EXTRA_BIG_TEXT, alarm.bigTextBody)
            putExtra(EXTRA_DATE_ISO, alarm.dateIso)
            putExtra(EXTRA_OPEN_TAB, alarm.openTab)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        runCatching {
            val useExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (useExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    alarm.triggerTimeMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    alarm.triggerTimeMillis,
                    pendingIntent
                )
            }
        }.onFailure { err ->
            Log.w(TAG, "Falling back to setAndAllowWhileIdle for ${alarm.type.id}: ${err.message}")
            runCatching {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    alarm.triggerTimeMillis,
                    pendingIntent
                )
            }
        }
    }

    /**
     * Immediately posts a realistic preview notification for the selected alarm type so users
     * can verify sound, channel styling, and localized content without waiting.
     */
    fun sendTestAlarmNotification(
        context: Context,
        type: PanchangAlarmType
    ): Boolean {
        val appContext = context.applicationContext
        val store = GuestCalendarStore(appContext)
        val language = IndianLanguageRegistry.byCode(store.getLanguageCode())
        var state = IndianState.fromCode(store.getStateCode())
        val anchor = store.getSavedLocationAnchor()
        if (state == IndianState.ALL_INDIA && anchor != null) {
            IndianState.resolveFromIndianCoordinates(anchor.latitude, anchor.longitude)?.let {
                state = it
            }
        }
        val nowMillis = System.currentTimeMillis()
        val prefs = PanchangAlarmPreferences(
            dailyPanchangEnabled = true,
            sunriseEnabled = true,
            sunsetEnabled = true,
            vratFastEnabled = true,
            vratEveningBeforeEnabled = true,
            pratahSandhyaEnabled = true,
            madhyahnaSandhyaEnabled = true,
            sayamSandhyaEnabled = true,
            ekadashiReminderEnabled = true,
            pradoshamReminderEnabled = true
        )
        val computed = PanchangAlarmEngine.computeUpcomingAlarms(
            nowMillis = nowMillis,
            prefs = prefs,
            language = language,
            state = state,
            latitude = anchor?.latitude,
            longitude = anchor?.longitude,
            locationLabel = anchor?.locality
        )
        val match = computed.firstOrNull { it.type == type }
        val cal = Calendar.getInstance()
        val fallbackDateIso = String.format(
            java.util.Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        return FestivalNotificationHelper.postPanchangAlarmNotification(
            context = appContext,
            alarmType = type,
            title = match?.title ?: "${type.label} Alert",
            body = match?.body ?: "Local Panchang alarm is active and ready.",
            bigTextBody = match?.bigTextBody ?: "Local Panchang & Vrat alarm is configured for ${state.displayName}.",
            dateIso = match?.dateIso ?: fallbackDateIso,
            openTab = match?.openTab ?: FestivalNotificationHelper.TAB_PANJIKA
        )
    }
}
