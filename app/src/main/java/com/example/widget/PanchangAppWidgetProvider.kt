package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.notifications.FestivalNotificationHelper

/**
 * Home screen AppWidget showing today's key Panchang details (Tithi, Paksha, Nakshatra,
 * Masa, Yoga, Karana, sunrise/sunset, Abhijit Muhurat, Rahu Kaal, and any active regional
 * festival or upcoming auspicious highlight) without opening the app.
 */
class PanchangAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgetIds(context, appWidgetManager, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val snapshot = PanchangWidgetData.buildSnapshotFromStore(context)
        val minHeightDp = resolveMinHeightDp(newOptions)
        val views = buildRemoteViews(context, snapshot, appWidgetId, minHeightDp)
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        refreshAllWidgets(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action == ACTION_REFRESH_PANCHANG_WIDGET ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_LOCALE_CHANGED
        ) {
            refreshAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_REFRESH_PANCHANG_WIDGET = "com.example.widget.ACTION_REFRESH_PANCHANG_WIDGET"
        private const val COMPACT_HEIGHT_DP = 120
        private const val EXPANDED_HEIGHT_DP = 155
        private const val DEFAULT_HEIGHT_DP = 160

        fun refreshAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, PanchangAppWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                updateWidgetIds(appContext, manager, ids)
            }
            ChoghadiyaCountdownWidgetProvider.refreshWidgets(appContext)
            FestivalMonthWidgetProvider.refreshWidgets(appContext)
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val appWidgetManager = AppWidgetManager.getInstance(context)
            if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, PanchangAppWidgetProvider::class.java)
            val callbackIntent = Intent(context, PanchangAppWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_PANCHANG_WIDGET
            }
            val successCallback = PendingIntent.getBroadcast(
                context,
                9001,
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            return appWidgetManager.requestPinAppWidget(provider, null, successCallback)
        }

        private fun resolveMinHeightDp(options: Bundle?): Int {
            val height = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0) ?: 0
            return if (height > 0) height else DEFAULT_HEIGHT_DP
        }

        private fun updateWidgetIds(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val snapshot = PanchangWidgetData.buildSnapshotFromStore(context)
            appWidgetIds.forEach { widgetId ->
                val minHeightDp = resolveMinHeightDp(appWidgetManager.getAppWidgetOptions(widgetId))
                val views = buildRemoteViews(context, snapshot, widgetId, minHeightDp)
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }

        internal data class WidgetLayoutVisibility(
            val showTimingsRow: Boolean,
            val showYogaKarana: Boolean,
            val bannerText: String?
        )

        internal fun resolveLayoutVisibility(
            snapshot: PanchangWidgetSnapshot,
            minHeightDp: Int
        ): WidgetLayoutVisibility {
            val hasTimings = snapshot.abhijitMuhuratLine.isNotBlank() || snapshot.rahuKaalLine.isNotBlank()
            val isCompact = minHeightDp < COMPACT_HEIGHT_DP
            val bannerText = when {
                !snapshot.todayFestivalLine.isNullOrBlank() -> snapshot.upcomingBannerLine ?: snapshot.todayFestivalLine
                minHeightDp >= EXPANDED_HEIGHT_DP -> snapshot.upcomingBannerLine
                else -> null
            }
            return WidgetLayoutVisibility(
                showTimingsRow = hasTimings,
                showYogaKarana = !isCompact,
                bannerText = bannerText
            )
        }

        internal fun buildRemoteViews(
            context: Context,
            snapshot: PanchangWidgetSnapshot,
            widgetId: Int,
            minHeightDp: Int = DEFAULT_HEIGHT_DP
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_daily_panchang)
            val layoutState = resolveLayoutVisibility(snapshot, minHeightDp)

            views.setTextViewText(R.id.widget_title, snapshot.title)
            views.setTextViewText(R.id.widget_masa_pill, snapshot.masaLabel)
            views.setTextViewText(R.id.widget_date_location, snapshot.dateAndLocationLine)
            views.setTextViewText(R.id.widget_tithi_label, snapshot.tithiLabel)
            views.setTextViewText(R.id.widget_tithi_value, snapshot.tithiValue)
            views.setTextViewText(R.id.widget_paksha_value, snapshot.pakshaValue)
            views.setTextViewText(R.id.widget_nakshatra_label, snapshot.nakshatraLabel)
            views.setTextViewText(R.id.widget_nakshatra_value, snapshot.nakshatraValue)
            views.setTextViewText(
                R.id.widget_sun_times,
                snapshot.moonPhaseLine.ifBlank { snapshot.sunTimesLine }
            )
            if (snapshot.sunriseLine.isNotBlank() && snapshot.sunsetLine.isNotBlank()) {
                views.setTextViewText(R.id.widget_sunrise_time, snapshot.sunriseLine)
                views.setTextViewText(R.id.widget_sunset_time, snapshot.sunsetLine)
                views.setViewVisibility(R.id.widget_sunrise_sunset_row, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_sunrise_sunset_row, View.GONE)
            }
            views.setTextViewText(R.id.widget_yoga_karana, snapshot.yogaKaranaLine)

            if (snapshot.horaBadgeText.isNotBlank() || snapshot.panchakBhadraBadgeText.isNotBlank()) {
                views.setTextViewText(R.id.widget_hora_pill, snapshot.horaBadgeText)
                views.setTextViewText(R.id.widget_caution_pill, snapshot.panchakBhadraBadgeText)
                views.setInt(
                    R.id.widget_caution_pill,
                    "setBackgroundResource",
                    if (snapshot.isCautionActive) R.drawable.widget_rahu_bg else R.drawable.widget_muhurat_bg
                )
                views.setViewVisibility(
                    R.id.widget_status_pills_row,
                    if (layoutState.showYogaKarana) View.VISIBLE else View.GONE
                )
            } else {
                views.setViewVisibility(R.id.widget_status_pills_row, View.GONE)
            }

            if (snapshot.liveProgressLabel.isNotBlank()) {
                views.setTextViewText(R.id.widget_rahu_status_label, snapshot.liveProgressLabel)
                views.setProgressBar(R.id.widget_rahu_progress, 100, snapshot.liveProgressPercent, false)
                views.setViewVisibility(
                    R.id.widget_rahu_progress_row,
                    if (layoutState.showYogaKarana) View.VISIBLE else View.GONE
                )
            } else {
                views.setViewVisibility(R.id.widget_rahu_progress_row, View.GONE)
            }

            if (layoutState.showTimingsRow) {
                views.setTextViewText(R.id.widget_abhijit_muhurat, snapshot.abhijitMuhuratLine)
                views.setTextViewText(R.id.widget_rahu_kaal, snapshot.rahuKaalLine)
                views.setViewVisibility(R.id.widget_timings_row, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_timings_row, View.GONE)
            }

            // Responsive vertical density so compact 4x2 placements never clip text
            views.setViewVisibility(
                R.id.widget_yoga_karana,
                if (layoutState.showYogaKarana) View.VISIBLE else View.GONE
            )

            if (!layoutState.bannerText.isNullOrBlank()) {
                views.setViewVisibility(R.id.widget_festival_banner, View.VISIBLE)
                views.setTextViewText(R.id.widget_festival_banner, layoutState.bannerText)
            } else {
                views.setViewVisibility(R.id.widget_festival_banner, View.GONE)
            }

            // Open app on today's date when tapping anywhere on the widget
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(FestivalNotificationHelper.EXTRA_FESTIVAL_DATE_ISO, snapshot.dateIso)
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                widgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent)

            // Manual refresh action directly on the widget
            val refreshIntent = Intent(context, PanchangAppWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_PANCHANG_WIDGET
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(
                context,
                widgetId + 10_000,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPendingIntent)

            return views
        }
    }
}
