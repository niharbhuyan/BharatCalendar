package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.holidays.IndianState
import com.example.data.local.GuestCalendarStore
import com.example.data.panchang.ChoghadiyaHoraEngine
import com.example.localization.IndianLanguageRegistry
import com.example.notifications.FestivalNotificationHelper
import java.util.Calendar

/**
 * Live Choghadiya & Rahu Kaal Countdown home screen AppWidget showing the active Day/Night
 * Choghadiya, Planetary Hora, remaining minutes countdown, next Shubh slot, and Rahu Kaal.
 */
class ChoghadiyaCountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action == ACTION_REFRESH ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_LOCALE_CHANGED
        ) {
            refreshWidgets(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.example.widget.ACTION_REFRESH_CHOGHADIYA_WIDGET"

        fun refreshWidgets(context: Context) {
            val appCtx = context.applicationContext
            val manager = AppWidgetManager.getInstance(appCtx)
            val component = ComponentName(appCtx, ChoghadiyaCountdownWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                updateWidgets(appCtx, manager, ids)
            }
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, ChoghadiyaCountdownWidgetProvider::class.java)
            val callback = PendingIntent.getBroadcast(
                context,
                9101,
                Intent(context, ChoghadiyaCountdownWidgetProvider::class.java).apply { action = ACTION_REFRESH },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            return manager.requestPinAppWidget(provider, null, callback)
        }

        private fun updateWidgets(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val store = GuestCalendarStore(context)
            val language = IndianLanguageRegistry.byCode(store.getLanguageCode())
            val state = IndianState.fromCode(store.getStateCode())
            val anchor = store.getSavedLocationAnchor()
            val cal = Calendar.getInstance()
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1
            val day = cal.get(Calendar.DAY_OF_MONTH)
            val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val locLabel = anchor?.locality?.takeIf { it.isNotBlank() }?.let { "$it, ${state.displayName}" }
                ?: state.displayName

            val report = ChoghadiyaHoraEngine.computeDayReport(
                year = year,
                monthOneBased = month,
                day = day,
                state = state,
                latitude = anchor?.latitude,
                longitude = anchor?.longitude,
                locationLabel = locLabel,
                language = language,
                nowMinutesFromMidnight = nowMin,
                isTodayDate = true
            )

            val activeChog = report.activeChoghadiya ?: report.dayChoghadiyas.first()
            val activeHora = report.activeHora ?: report.dayHoras.first()
            val isShubh = activeChog.nature.isAuspicious && !activeChog.overlapsRahuKaal
            val statusWord = if (isShubh) "Shubh" else "Ashubh"
            val remainingText = "${activeChog.remainingMinutes.coerceAtLeast(1)}m left"
            val nextPeak = report.allChoghadiyas.firstOrNull {
                it.startMinutesFromMidnight > activeChog.startMinutesFromMidnight &&
                    it.nature.isAuspicious && !it.overlapsRahuKaal
            }
            val nextPeakText = if (nextPeak != null) {
                "Next Shubh: ${nextPeak.name} (${nextPeak.timeWindowLabel.substringBefore(" –")})"
            } else {
                "Abhijit: ${report.abhijitLabel}"
            }

            ids.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_choghadiya_countdown)
                views.setTextViewText(
                    R.id.chog_widget_title,
                    if (activeChog.isDaytime) "Day Chogadiya Live" else "Night Chogadiya Live"
                )
                views.setTextViewText(R.id.chog_widget_location, report.locationLabel)
                views.setTextViewText(R.id.chog_widget_countdown_pill, remainingText)
                views.setTextViewText(R.id.chog_widget_active_name, "${activeChog.name} ($statusWord)")
                views.setTextViewText(
                    R.id.chog_widget_window,
                    "${activeChog.timeWindowLabel} · ${activeHora.planet.sanskritName} Hora"
                )
                views.setProgressBar(
                    R.id.chog_widget_progress,
                    100,
                    (activeChog.activeProgressFraction * 100f).toInt().coerceIn(4, 100),
                    false
                )
                views.setTextViewText(R.id.chog_widget_next_peak, nextPeakText)
                views.setTextViewText(R.id.chog_widget_rahu, "Rahu: ${report.rahuKaalLabel}")

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(FestivalNotificationHelper.EXTRA_FESTIVAL_DATE_ISO, report.dateIso)
                    putExtra(FestivalNotificationHelper.EXTRA_OPEN_TAB, FestivalNotificationHelper.TAB_CHOGHADIYA)
                }
                views.setOnClickPendingIntent(
                    R.id.chog_widget_root,
                    PendingIntent.getActivity(
                        context,
                        widgetId + 20_000,
                        openIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )

                val refreshIntent = Intent(context, ChoghadiyaCountdownWidgetProvider::class.java).apply {
                    action = ACTION_REFRESH
                }
                views.setOnClickPendingIntent(
                    R.id.chog_widget_refresh_btn,
                    PendingIntent.getBroadcast(
                        context,
                        widgetId + 21_000,
                        refreshIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}
