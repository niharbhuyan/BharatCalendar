package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalizationFramework
import kotlin.math.abs

data class DailyPanchangNotificationContent(
    val title: String,
    val summaryLine: String,
    val bigTextBody: String,
    val dateIso: String,
    val tithiHighlight: String,
    val nakshatraHighlight: String
)

data class FestivalNotificationContent(
    val title: String,
    val body: String,
    val bigTextBody: String,
    val religionLabel: String,
    val regionLabel: String
)

data class AuspiciousMuhuratNotificationContent(
    val title: String,
    val summaryLine: String,
    val bigTextBody: String,
    val dateIso: String,
    val reminderId: String,
    val timeWindow: String
)

object FestivalNotificationHelper {
    const val CHANNEL_ID = "bharat_regional_festivals_channel"
    const val EVENT_CHANNEL_ID = "bharat_personal_event_reminders_channel"
    const val DAILY_PANCHANG_CHANNEL_ID = "bharat_daily_panchang_channel"
    const val AUSPICIOUS_MUHURAT_CHANNEL_ID = "bharat_auspicious_muhurat_channel"
    const val EXTRA_FESTIVAL_DATE_ISO = "extra_festival_date_iso"
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val TAB_PANJIKA = "panjika"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val festivalChannel = NotificationChannel(
                CHANNEL_ID,
                "Upcoming Regional Festivals",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Festival and regional holiday reminders based on your saved Indian state and language."
            }
            val eventChannel = NotificationChannel(
                EVENT_CHANNEL_ID,
                "Personal Event Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Cross-device personal calendar event and puja reminders synced via Firestore."
            }
            val dailyPanchangChannel = NotificationChannel(
                DAILY_PANCHANG_CHANNEL_ID,
                "Daily Panchang Highlights (Tithi & Nakshatra)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily cultural timings notification featuring Tithi, Nakshatra, Yoga, Karana, Abhijit Muhurat, and Rahu Kaal."
            }
            val muhuratChannel = NotificationChannel(
                AUSPICIOUS_MUHURAT_CHANNEL_ID,
                "Auspicious Muhurat Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Local reminders for upcoming auspicious Muhurats, Ekadashi, Purnima, Siddha Yogas, and ceremony timings."
            }
            manager?.createNotificationChannel(festivalChannel)
            manager?.createNotificationChannel(eventChannel)
            manager?.createNotificationChannel(dailyPanchangChannel)
            manager?.createNotificationChannel(muhuratChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun formatDailyPanchangNotificationContent(
        year: Int,
        monthOneBased: Int,
        day: Int,
        panchang: PanchangInfo,
        languageCode: String,
        useNativeNumerals: Boolean,
        almanacName: String,
        todayFestivals: List<HolidayRecord> = emptyList()
    ): DailyPanchangNotificationContent {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val strings = LocalizationFramework.stringsFor(language.code)
        val dayStr = language.formatNumber(day, useNativeNumerals)
        val monthStr = language.months.getOrElse(monthOneBased - 1) { "" }
        val yearStr = language.formatNumber(year, useNativeNumerals)

        val tithiDisplay = "${panchang.tithiName} (${panchang.pakshaName})"
        val nakshatraDisplay = panchang.nakshatraName

        val title = "☀️ ${strings.panchangTitle} · $dayStr $monthStr $yearStr (${panchang.hinduMasaName})"
        val summaryLine =
            "${strings.tithiLabel}: $tithiDisplay · ${strings.nakshatraLabel}: $nakshatraDisplay · ${strings.muhuratLabel}: ${panchang.abhijitMuhurat}"

        val bigTextBody = buildString {
            appendLine("✨ ${strings.tithiLabel}: $tithiDisplay")
            appendLine("🌟 ${strings.nakshatraLabel}: $nakshatraDisplay")
            appendLine("🪐 ${strings.yogaLabel}: ${panchang.yogaName} · ${strings.karanaLabel}: ${panchang.karanaName}")
            appendLine("🕰️ ${strings.muhuratLabel}: ${panchang.abhijitMuhurat} · ${strings.rahuKaalLabel}: ${panchang.rahuKaal}")
            appendLine("🌅 ${strings.sunriseLabel}: ${panchang.sunriseTime} · ${strings.sunsetLabel}: ${panchang.sunsetTime}")
            if (todayFestivals.isNotEmpty()) {
                val festTitles = todayFestivals.take(2).joinToString(", ") { it.localizedTitle(language.code) }
                appendLine("🪔 Today: $festTitles")
            }
            append("📖 $almanacName · ${panchang.locationLabel}")
        }.trim()

        return DailyPanchangNotificationContent(
            title = title,
            summaryLine = summaryLine,
            bigTextBody = bigTextBody,
            dateIso = panchang.dateIso,
            tithiHighlight = tithiDisplay,
            nakshatraHighlight = nakshatraDisplay
        )
    }

    fun postDailyPanchangNotification(
        context: Context,
        content: DailyPanchangNotificationContent
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_FESTIVAL_DATE_ISO, content.dateIso)
        }
        val notificationId = 900_000 + (abs(content.dateIso.hashCode()) % 90_000)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, DAILY_PANCHANG_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(content.title)
            .setContentText(content.summaryLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.bigTextBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun formatFestivalNotificationContent(
        holiday: HolidayRecord,
        languageCode: String,
        useNativeNumerals: Boolean,
        state: IndianState,
        daysUntil: Int
    ): FestivalNotificationContent {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val strings = LocalizationFramework.stringsFor(language.code)
        val localizedTitle = holiday.localizedTitle(language.code)
        val countdownPrefix = I18nFormatter.formatRelativeDays(daysUntil, language, useNativeNumerals)
        val religionLabel = holiday.religion.localizedLabel(language.code)
        val regionLabel = if (holiday.isPanIndia()) {
            strings.allStates
        } else if (state != IndianState.ALL_INDIA && holiday.states.contains(state)) {
            state.displayName
        } else {
            holiday.states.joinToString(", ") { it.displayName }
        }
        val title = "$countdownPrefix: $localizedTitle"
        val body = "$religionLabel · $regionLabel — ${holiday.description}"
        val bigTextBody = "$religionLabel · $regionLabel (${holiday.tradition})\n${holiday.description}"
        return FestivalNotificationContent(
            title = title,
            body = body,
            bigTextBody = bigTextBody,
            religionLabel = religionLabel,
            regionLabel = regionLabel
        )
    }

    fun postFestivalNotification(
        context: Context,
        holiday: HolidayRecord,
        languageCode: String,
        useNativeNumerals: Boolean,
        state: IndianState,
        daysUntil: Int
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val content = formatFestivalNotificationContent(
            holiday = holiday,
            languageCode = languageCode,
            useNativeNumerals = useNativeNumerals,
            state = state,
            daysUntil = daysUntil
        )

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_FESTIVAL_DATE_ISO, holiday.dateIso())
        }
        val notificationId = abs(holiday.id.hashCode()).coerceAtLeast(1001)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(content.title)
            .setContentText(content.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.bigTextBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun postPersonalEventReminder(
        context: Context,
        event: com.example.data.firebase.CalendarEvent,
        languageCode: String,
        useNativeNumerals: Boolean,
        daysUntil: Int
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val language = IndianLanguageRegistry.byCode(languageCode)
        val countdownPrefix = I18nFormatter.formatRelativeDays(daysUntil, language, useNativeNumerals)
        val timeSegment = event.timeLabel?.takeIf { it.isNotBlank() }?.let { " at $it" } ?: ""
        val categoryLabel = event.parsedCategory().label
        val noteLine = event.notes?.takeIf { it.isNotBlank() }?.let { " — $it" } ?: ""

        val title = "Reminder ($countdownPrefix): ${event.title}"
        val body = "$categoryLabel · ${event.dateIso}$timeSegment$noteLine"

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_FESTIVAL_DATE_ISO, event.dateIso)
        }
        val notificationId = 500_000 + (abs(event.id.hashCode()) % 400_000)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, EVENT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun formatAuspiciousMuhuratNotificationContent(
        reminder: UpcomingMuhuratReminder,
        languageCode: String,
        useNativeNumerals: Boolean
    ): AuspiciousMuhuratNotificationContent {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val strings = LocalizationFramework.stringsFor(language.code)
        val countdown = I18nFormatter.formatRelativeDays(
            daysUntil = reminder.daysUntil,
            language = language,
            useNativeNumerals = useNativeNumerals
        )
        val title = "✨ $countdown · ${reminder.title}"
        val summaryLine = buildString {
            append(strings.muhuratLabel)
            append(": ")
            append(reminder.timeWindow)
            if (reminder.tithiAndNakshatra.isNotBlank()) {
                append(" · ")
                append(reminder.tithiAndNakshatra)
            }
        }
        val bigTextBody = buildString {
            appendLine("🕰️ ${strings.muhuratLabel}: ${reminder.timeWindow}")
            if (reminder.tithiAndNakshatra.isNotBlank()) {
                appendLine("🌙 ${reminder.tithiAndNakshatra}")
            }
            if (reminder.subtitle.isNotBlank()) {
                appendLine("📍 ${reminder.subtitle} (${reminder.dateIso})")
            }
            append("🪔 ${reminder.guidance}")
        }.trim()

        return AuspiciousMuhuratNotificationContent(
            title = title,
            summaryLine = summaryLine,
            bigTextBody = bigTextBody,
            dateIso = reminder.dateIso,
            reminderId = reminder.id,
            timeWindow = reminder.timeWindow
        )
    }

    fun postAuspiciousMuhuratNotification(
        context: Context,
        content: AuspiciousMuhuratNotificationContent
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_FESTIVAL_DATE_ISO, content.dateIso)
            putExtra(EXTRA_OPEN_TAB, TAB_PANJIKA)
        }
        val notificationId = 700_000 + (abs(content.reminderId.hashCode()) % 180_000)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, AUSPICIOUS_MUHURAT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(content.title)
            .setContentText(content.summaryLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.bigTextBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun decodeBrandLargeIcon(context: Context): Bitmap? {
        return runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.bharat_calendar_emblem_round)
        }.getOrNull()
    }
}
