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
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.local.GuestCalendarStore
import com.example.data.panchang.LunarAnniversaryEngine
import com.example.data.panchang.PersonalizedDayScoreEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguageRegistry
import com.example.notifications.FestivalNotificationHelper
import java.util.Calendar

/**
 * Home screen AppWidget listing upcoming Regional Festivals, Ekadashi/Vrats,
 * Lunar Tithi Anniversaries, and today's Personal Day Score.
 */
class FestivalMonthWidgetProvider : AppWidgetProvider() {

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
        const val ACTION_REFRESH = "com.example.widget.ACTION_REFRESH_FESTIVAL_MONTH_WIDGET"

        fun refreshWidgets(context: Context) {
            val appCtx = context.applicationContext
            val manager = AppWidgetManager.getInstance(appCtx)
            val component = ComponentName(appCtx, FestivalMonthWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                updateWidgets(appCtx, manager, ids)
            }
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, FestivalMonthWidgetProvider::class.java)
            val callback = PendingIntent.getBroadcast(
                context,
                9201,
                Intent(context, FestivalMonthWidgetProvider::class.java).apply { action = ACTION_REFRESH },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            return manager.requestPinAppWidget(provider, null, callback)
        }

        private fun updateWidgets(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val store = GuestCalendarStore(context)
            val language = IndianLanguageRegistry.byCode(store.getLanguageCode())
            val state = IndianState.fromCode(store.getStateCode())
            val useNative = store.getUseNativeNumerals()
            val anchor = store.getSavedLocationAnchor()

            val cal = Calendar.getInstance()
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1
            val day = cal.get(Calendar.DAY_OF_MONTH)
            val monthName = language.months.getOrElse((month - 1).coerceIn(0, 11)) { "" }

            val upcoming = HolidayDatabase.upcomingHolidaysWithinDays(
                fromCalendar = cal,
                withinDays = 45,
                state = state
            ).take(3)

            val anniversaries = LunarAnniversaryEngine.resolveAllSorted(
                records = store.lunarAnniversariesFlow.value,
                fromYear = year,
                fromMonth = month,
                fromDay = day,
                language = language,
                state = state,
                latitude = anchor?.latitude,
                longitude = anchor?.longitude
            )

            val personalScore = PersonalizedDayScoreEngine.computeForDate(
                year = year,
                monthOneBased = month,
                day = day,
                userRashi = VedicRashi.byIndex(store.getUserRashiIndex()),
                userNakshatraIndex = store.getUserNakshatraIndex(),
                language = language,
                state = state,
                latitude = anchor?.latitude,
                longitude = anchor?.longitude
            )

            val row1 = upcoming.getOrNull(0)?.let { item ->
                val rel = I18nFormatter.formatRelativeDays(item.daysUntil, language, useNative)
                "🪔 ${item.holiday.localizedTitle(language.code)} · ${item.holiday.day} $monthName ($rel)"
            } ?: "✨ Open Bharat Calendar to browse regional holidays"

            val row2 = upcoming.getOrNull(1)?.let { item ->
                val rel = I18nFormatter.formatRelativeDays(item.daysUntil, language, useNative)
                val m = language.months.getOrElse((item.holiday.month - 1).coerceIn(0, 11)) { "" }
                "🗓 ${item.holiday.localizedTitle(language.code)} · ${item.holiday.day} $m ($rel)"
            } ?: "🌙 Check Ekadashi, Purnima & Sankashti Vrats"

            val row3 = anniversaries.firstOrNull()?.let { ann ->
                val rel = I18nFormatter.formatRelativeDays(ann.daysUntil, language, useNative)
                "🎂 ${ann.record.title} (${ann.tithiLabel}) · $rel"
            } ?: upcoming.getOrNull(2)?.let { item ->
                val rel = I18nFormatter.formatRelativeDays(item.daysUntil, language, useNative)
                val m = language.months.getOrElse((item.holiday.month - 1).coerceIn(0, 11)) { "" }
                "⭐ ${item.holiday.localizedTitle(language.code)} · ${item.holiday.day} $m ($rel)"
            } ?: "🛕 Tip: Save Janma-Tithi or Shraddha reminders"

            val panchakSuffix = if (personalScore.panchak.isActive) " · ${personalScore.panchak.panchakType}" else ""
            val row4 = "⭐ Personal Score: ${personalScore.score}/100 (${personalScore.verdict.badgeText})$panchakSuffix"

            val todayIso = "%04d-%02d-%02d".format(year, month, day)
            ids.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_festival_month)
                views.setTextViewText(R.id.fest_widget_title, "$monthName Festivals & Vrats")
                views.setTextViewText(R.id.fest_widget_subtitle, "${state.displayName} · ${language.nativeName}")
                views.setTextViewText(R.id.fest_widget_row_1, row1)
                views.setTextViewText(R.id.fest_widget_row_2, row2)
                views.setTextViewText(R.id.fest_widget_row_3, row3)
                views.setTextViewText(R.id.fest_widget_row_4, row4)

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(FestivalNotificationHelper.EXTRA_FESTIVAL_DATE_ISO, todayIso)
                    putExtra(FestivalNotificationHelper.EXTRA_OPEN_TAB, FestivalNotificationHelper.TAB_FESTIVALS)
                }
                views.setOnClickPendingIntent(
                    R.id.fest_widget_root,
                    PendingIntent.getActivity(
                        context,
                        widgetId + 30_000,
                        openIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )

                val refreshIntent = Intent(context, FestivalMonthWidgetProvider::class.java).apply {
                    action = ACTION_REFRESH
                }
                views.setOnClickPendingIntent(
                    R.id.fest_widget_refresh_btn,
                    PendingIntent.getBroadcast(
                        context,
                        widgetId + 31_000,
                        refreshIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}
