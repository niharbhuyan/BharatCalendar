package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.notifications.FestivalNotificationHelper

/**
 * Home screen AppWidget showing today's key Panchang details (Tithi, Nakshatra, Paksha,
 * Masa, Yoga, Karana, sunrise/sunset, and any active regional festival) without opening the app.
 */
class PanchangAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgetIds(context, appWidgetManager, appWidgetIds)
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

        fun refreshAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, PanchangAppWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                updateWidgetIds(appContext, manager, ids)
            }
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

        private fun updateWidgetIds(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val snapshot = PanchangWidgetData.buildSnapshotFromStore(context)
            appWidgetIds.forEach { widgetId ->
                val views = buildRemoteViews(context, snapshot, widgetId)
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }

        private fun buildRemoteViews(
            context: Context,
            snapshot: PanchangWidgetSnapshot,
            widgetId: Int
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_daily_panchang)
            views.setTextViewText(R.id.widget_title, snapshot.title)
            views.setTextViewText(R.id.widget_masa_pill, snapshot.masaLabel)
            views.setTextViewText(R.id.widget_date_location, snapshot.dateAndLocationLine)
            views.setTextViewText(R.id.widget_tithi_label, snapshot.tithiLabel)
            views.setTextViewText(R.id.widget_tithi_value, snapshot.tithiValue)
            views.setTextViewText(R.id.widget_paksha_value, snapshot.pakshaValue)
            views.setTextViewText(R.id.widget_nakshatra_label, snapshot.nakshatraLabel)
            views.setTextViewText(R.id.widget_nakshatra_value, snapshot.nakshatraValue)
            views.setTextViewText(R.id.widget_sun_times, snapshot.sunTimesLine)
            views.setTextViewText(R.id.widget_yoga_karana, snapshot.yogaKaranaLine)

            if (!snapshot.todayFestivalLine.isNullOrBlank()) {
                views.setViewVisibility(R.id.widget_festival_banner, View.VISIBLE)
                views.setTextViewText(R.id.widget_festival_banner, snapshot.todayFestivalLine)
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
