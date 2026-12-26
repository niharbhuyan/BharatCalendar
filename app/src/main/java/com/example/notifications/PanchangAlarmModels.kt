package com.example.notifications

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.panchang.VratCategory
import com.example.data.panchang.VratParanaTrackerEngine
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class PanchangAlarmType(
    val id: String,
    val label: String,
    val requestCodeBase: Int
) {
    DAILY_PANCHANG("daily_panchang", "Daily Panchang Briefing", 7101),
    SUNRISE("sunrise", "Sunrise (Suryodaya)", 7201),
    SUNSET("sunset", "Sunset (Suryast / Sandhya)", 7301),
    FESTIVAL_FAST("festival_fast", "Festival Fast (Vrat)", 7401),
    FESTIVAL_FAST_EVE("festival_fast_eve", "Fast Prep (Eve Before)", 7501),
    PRATAH_SANDHYA("pratah_sandhya", "Pratah Sandhya Vandanam", 7601),
    MADHYAHNA_SANDHYA("madhyahna_sandhya", "Madhyahna Sandhya Vandanam", 7701),
    SAYAM_SANDHYA("sayam_sandhya", "Sayam Sandhya Vandanam", 7801),
    EKADASHI_VRAT("ekadashi_vrat", "Ekadashi Fast Reminder", 7901),
    PRADOSHAM_VRAT("pradosham_vrat", "Pradosham Vrat & Puja", 8001)
}

data class PanchangAlarmPreferences(
    val dailyPanchangEnabled: Boolean = true,
    val dailyPanchangHour: Int = 6,
    val dailyPanchangMinute: Int = 30,
    val sunriseEnabled: Boolean = true,
    val sunsetEnabled: Boolean = true,
    val sunLeadMinutes: Int = 10,
    val vratFastEnabled: Boolean = true,
    val vratEveningBeforeEnabled: Boolean = true,
    val vratEveningHour: Int = 20,
    val pratahSandhyaEnabled: Boolean = false,
    val madhyahnaSandhyaEnabled: Boolean = false,
    val sayamSandhyaEnabled: Boolean = false,
    val sandhyaLeadMinutes: Int = 24,
    val ekadashiReminderEnabled: Boolean = false,
    val ekadashiEveningBeforeEnabled: Boolean = true,
    val pradoshamReminderEnabled: Boolean = false,
    val pradoshamLeadMinutes: Int = 30
) {
    val hasAnyVedicCustomReminderEnabled: Boolean
        get() = pratahSandhyaEnabled || madhyahnaSandhyaEnabled || sayamSandhyaEnabled ||
            ekadashiReminderEnabled || pradoshamReminderEnabled

    companion object {
        val ALLOWED_LEAD_MINUTES = listOf(0, 10, 15, 30)
        val ALLOWED_SANDHYA_LEAD_MINUTES = listOf(0, 10, 15, 24, 30)
        val ALLOWED_PRADOSHAM_LEAD_MINUTES = listOf(0, 15, 30, 60)
        val ALLOWED_MORNING_HOURS = listOf(5, 6, 7, 8)
    }
}

data class DailySandhyaAndVratSchedule(
    val dateIso: String,
    val locationLabel: String,
    val sunriseLabel: String,
    val sunsetLabel: String,
    val pratahSandhyaWindow: String,
    val madhyahnaSandhyaWindow: String,
    val sayamSandhyaWindow: String,
    val nextEkadashiDateIso: String?,
    val nextEkadashiTitle: String?,
    val nextEkadashiParana: String?,
    val nextEkadashiDaysAway: Int?,
    val nextPradoshamDateIso: String?,
    val nextPradoshamTitle: String?,
    val nextPradoshamPujaWindow: String?,
    val nextPradoshamDaysAway: Int?
)

data class ScheduledPanchangAlarm(
    val type: PanchangAlarmType,
    val requestCode: Int,
    val triggerTimeMillis: Long,
    val title: String,
    val body: String,
    val bigTextBody: String,
    val dateIso: String,
    val timeLabel: String,
    val badgeLabel: String,
    val openTab: String
)

/**
 * Pure-Kotlin astronomical & festival alarm computation engine built on top of
 * [PanchangEngine] and [VratParanaTrackerEngine].
 *
 * Computes exact local AlarmManager trigger timestamps for:
 * 1. Daily Vedic Panchang morning briefing (Tithi, Nakshatra, Yoga, Rahu Kaal, Abhijit)
 * 2. Sunrise (Suryodaya) alert with configurable lead minutes
 * 3. Sunset (Suryast / Sandhya) alert with configurable lead minutes
 * 4. Upcoming Festival Fast / Vrat alerts (Ekadashi, Pradosh, Sankashti, Purnima, Amavasya,
 *    Karwa Chauth, Navratri) plus optional evening-before preparation reminder.
 */
object PanchangAlarmEngine {

    private val SINGLE_TIME_REGEX = Regex(
        pattern = "(\\d{1,2}):(\\d{2})\\s*(AM|PM)",
        option = RegexOption.IGNORE_CASE
    )

    private val IST_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    /**
     * Parses strings like "06:14 AM", "12:05 PM", "05:48 PM IST", or "12:15 AM" into
     * minutes past midnight [0, 1439]. Returns null for malformed input.
     */
    fun parseSingleTimeToMinutes(raw: String?): Int? {
        if (raw.isNullOrBlank()) return null
        val match = SINGLE_TIME_REGEX.find(raw.trim()) ?: return null
        val hour12 = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: return null
        val meridiem = match.groupValues[3].uppercase(Locale.US)
        if (hour12 !in 1..12 || minute !in 0..59) return null
        val hour24 = when {
            meridiem == "AM" && hour12 == 12 -> 0
            meridiem == "PM" && hour12 != 12 -> hour12 + 12
            else -> hour12
        }
        return hour24 * 60 + minute
    }

    fun formatHourMinuteLabel(hour24: Int, minute: Int): String {
        val safeHour = hour24.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val meridiem = if (safeHour >= 12) "PM" else "AM"
        val displayHour = when {
            safeHour == 0 -> 12
            safeHour > 12 -> safeHour - 12
            else -> safeHour
        }
        return String.format(Locale.US, "%d:%02d %s", displayHour, safeMinute, meridiem)
    }

    fun formatTriggerClockLabel(triggerTimeMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val sdf = SimpleDateFormat("EEE, d MMM · h:mm a", Locale.US)
        sdf.timeZone = timeZone
        return sdf.format(triggerTimeMillis)
    }

    fun computeUpcomingAlarms(
        nowMillis: Long = System.currentTimeMillis(),
        prefs: PanchangAlarmPreferences = PanchangAlarmPreferences(),
        language: IndianLanguage = IndianLanguageRegistry.byCode("en"),
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<ScheduledPanchangAlarm> {
        val results = mutableListOf<ScheduledPanchangAlarm>()
        val nowCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }

        val todayYear = nowCal.get(Calendar.YEAR)
        val todayMonth = nowCal.get(Calendar.MONTH) + 1
        val todayDay = nowCal.get(Calendar.DAY_OF_MONTH)

        val tomorrowCal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrowYear = tomorrowCal.get(Calendar.YEAR)
        val tomorrowMonth = tomorrowCal.get(Calendar.MONTH) + 1
        val tomorrowDay = tomorrowCal.get(Calendar.DAY_OF_MONTH)

        val todayPanchang = PanchangEngine.computeForDate(
            year = todayYear,
            monthOneBased = todayMonth,
            day = todayDay,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel
        )
        val tomorrowPanchang = PanchangEngine.computeForDate(
            year = tomorrowYear,
            monthOneBased = tomorrowMonth,
            day = tomorrowDay,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel
        )

        val langPlace = locationLabel?.takeIf { it.isNotBlank() } ?: state.displayName

        // 1. Daily Vedic Panchang morning briefing
        if (prefs.dailyPanchangEnabled) {
            val todayTrigger = calendarMillisAt(
                year = todayYear,
                monthOneBased = todayMonth,
                day = todayDay,
                hourOfDay = prefs.dailyPanchangHour.coerceIn(4, 21),
                minute = prefs.dailyPanchangMinute.coerceIn(0, 59),
                timeZone = timeZone
            )
            val useTomorrow = todayTrigger <= nowMillis + 30_000L
            val targetPanchang = if (useTomorrow) tomorrowPanchang else todayPanchang
            val triggerMillis = if (useTomorrow) {
                calendarMillisAt(
                    year = tomorrowYear,
                    monthOneBased = tomorrowMonth,
                    day = tomorrowDay,
                    hourOfDay = prefs.dailyPanchangHour.coerceIn(4, 21),
                    minute = prefs.dailyPanchangMinute.coerceIn(0, 59),
                    timeZone = timeZone
                )
            } else {
                todayTrigger
            }
            val title = localizedAlarmTitle(PanchangAlarmType.DAILY_PANCHANG, language.code, langPlace)
            val summary = "${targetPanchang.tithiName} · ${targetPanchang.nakshatraName}"
            val bigText = buildString {
                append("Tithi: ${targetPanchang.tithiName} (${targetPanchang.pakshaName})\n")
                append("Nakshatra: ${targetPanchang.nakshatraName}\n")
                append("Yoga: ${targetPanchang.yogaName} · Karana: ${targetPanchang.karanaName}\n")
                append("Sunrise: ${targetPanchang.sunriseTime} · Sunset: ${targetPanchang.sunsetTime}\n")
                append("Abhijit: ${targetPanchang.abhijitMuhurat}\n")
                append("Rahu Kaal: ${targetPanchang.rahuKaal}")
            }
            results.add(
                ScheduledPanchangAlarm(
                    type = PanchangAlarmType.DAILY_PANCHANG,
                    requestCode = PanchangAlarmType.DAILY_PANCHANG.requestCodeBase,
                    triggerTimeMillis = triggerMillis,
                    title = title,
                    body = summary,
                    bigTextBody = bigText,
                    dateIso = targetPanchang.dateIso,
                    timeLabel = formatTriggerClockLabel(triggerMillis, timeZone),
                    badgeLabel = if (useTomorrow) "Tomorrow" else "Today",
                    openTab = FestivalNotificationHelper.TAB_PANJIKA
                )
            )
        }

        val leadMinutes = prefs.sunLeadMinutes.coerceIn(0, 60)

        // 2. Sunrise (Suryodaya) alert
        if (prefs.sunriseEnabled) {
            val todaySunriseMin = parseSingleTimeToMinutes(todayPanchang.sunriseTime)
            val todaySunriseTrigger = todaySunriseMin?.let { min ->
                calendarMillisAt(todayYear, todayMonth, todayDay, (min - leadMinutes).coerceAtLeast(0) / 60, (min - leadMinutes).coerceAtLeast(0) % 60, timeZone)
            }
            val useTomorrow = todaySunriseTrigger == null || todaySunriseTrigger <= nowMillis + 30_000L
            val targetPanchang = if (useTomorrow) tomorrowPanchang else todayPanchang
            val targetMin = parseSingleTimeToMinutes(targetPanchang.sunriseTime) ?: (6 * 60 + 10)
            val adjustedMin = (targetMin - leadMinutes).coerceAtLeast(0)
            val targetY = if (useTomorrow) tomorrowYear else todayYear
            val targetM = if (useTomorrow) tomorrowMonth else todayMonth
            val targetD = if (useTomorrow) tomorrowDay else todayDay
            val triggerMillis = calendarMillisAt(targetY, targetM, targetD, adjustedMin / 60, adjustedMin % 60, timeZone)

            val leadText = if (leadMinutes > 0) "in $leadMinutes min" else "now"
            val title = localizedAlarmTitle(PanchangAlarmType.SUNRISE, language.code, langPlace)
            val body = "Suryodaya $leadText at ${targetPanchang.sunriseTime} · ${targetPanchang.tithiName}"
            val bigText = buildString {
                append("Sunrise (Suryodaya): ${targetPanchang.sunriseTime} ($langPlace)\n")
                append("Brahma Muhurta: ${targetPanchang.brahmaMuhurta}\n")
                append("Tithi: ${targetPanchang.tithiName} · Nakshatra: ${targetPanchang.nakshatraName}\n")
                append("Begin morning Surya Arghya & Sankalp.")
            }
            results.add(
                ScheduledPanchangAlarm(
                    type = PanchangAlarmType.SUNRISE,
                    requestCode = PanchangAlarmType.SUNRISE.requestCodeBase,
                    triggerTimeMillis = triggerMillis,
                    title = title,
                    body = body,
                    bigTextBody = bigText,
                    dateIso = targetPanchang.dateIso,
                    timeLabel = formatTriggerClockLabel(triggerMillis, timeZone),
                    badgeLabel = if (useTomorrow) "Tomorrow" else "Today",
                    openTab = FestivalNotificationHelper.TAB_PANJIKA
                )
            )
        }

        // 3. Sunset (Suryast / Sandhya) alert
        if (prefs.sunsetEnabled) {
            val todaySunsetMin = parseSingleTimeToMinutes(todayPanchang.sunsetTime)
            val todaySunsetTrigger = todaySunsetMin?.let { min ->
                calendarMillisAt(todayYear, todayMonth, todayDay, (min - leadMinutes).coerceAtLeast(0) / 60, (min - leadMinutes).coerceAtLeast(0) % 60, timeZone)
            }
            val useTomorrow = todaySunsetTrigger == null || todaySunsetTrigger <= nowMillis + 30_000L
            val targetPanchang = if (useTomorrow) tomorrowPanchang else todayPanchang
            val targetMin = parseSingleTimeToMinutes(targetPanchang.sunsetTime) ?: (18 * 60 + 10)
            val adjustedMin = (targetMin - leadMinutes).coerceAtLeast(0)
            val targetY = if (useTomorrow) tomorrowYear else todayYear
            val targetM = if (useTomorrow) tomorrowMonth else todayMonth
            val targetD = if (useTomorrow) tomorrowDay else todayDay
            val triggerMillis = calendarMillisAt(targetY, targetM, targetD, adjustedMin / 60, adjustedMin % 60, timeZone)

            val leadText = if (leadMinutes > 0) "in $leadMinutes min" else "now"
            val title = localizedAlarmTitle(PanchangAlarmType.SUNSET, language.code, langPlace)
            val body = "Suryast $leadText at ${targetPanchang.sunsetTime} · Sandhya Deepam"
            val bigText = buildString {
                append("Sunset (Suryast): ${targetPanchang.sunsetTime} ($langPlace)\n")
                append("Godhuli / Sandhya Muhurat: Evening Aarti & Deep Daan\n")
                append("Tithi: ${targetPanchang.tithiName} · Paksha: ${targetPanchang.pakshaName}")
            }
            results.add(
                ScheduledPanchangAlarm(
                    type = PanchangAlarmType.SUNSET,
                    requestCode = PanchangAlarmType.SUNSET.requestCodeBase,
                    triggerTimeMillis = triggerMillis,
                    title = title,
                    body = body,
                    bigTextBody = bigText,
                    dateIso = targetPanchang.dateIso,
                    timeLabel = formatTriggerClockLabel(triggerMillis, timeZone),
                    badgeLabel = if (useTomorrow) "Tomorrow" else "Today",
                    openTab = FestivalNotificationHelper.TAB_PANJIKA
                )
            )
        }

        // 3b. Daily Sandhya Vandanam (Pratah / Madhyahna / Sayam) anchored to local Sunrise & Sunset
        val sandhyaLead = prefs.sandhyaLeadMinutes.coerceIn(0, 60)

        if (prefs.pratahSandhyaEnabled) {
            val todaySr = parseSingleTimeToMinutes(todayPanchang.sunriseTime)
            val todayTrigger = todaySr?.let { sr ->
                val min = (sr - sandhyaLead).coerceAtLeast(0)
                calendarMillisAt(todayYear, todayMonth, todayDay, min / 60, min % 60, timeZone)
            }
            val useTomorrow = todayTrigger == null || todayTrigger <= nowMillis + 30_000L
            val tp = if (useTomorrow) tomorrowPanchang else todayPanchang
            val sr = parseSingleTimeToMinutes(tp.sunriseTime) ?: (6 * 60 + 10)
            val adjMin = (sr - sandhyaLead).coerceAtLeast(0)
            val ty = if (useTomorrow) tomorrowYear else todayYear
            val tm = if (useTomorrow) tomorrowMonth else todayMonth
            val td = if (useTomorrow) tomorrowDay else todayDay
            val triggerMillis = calendarMillisAt(ty, tm, td, adjMin / 60, adjMin % 60, timeZone)
            val startWin = formatClockMinutes12((sr - 24).coerceAtLeast(0))
            val endWin = formatClockMinutes12((sr + 24).coerceAtMost(1439))
            results.add(
                ScheduledPanchangAlarm(
                    type = PanchangAlarmType.PRATAH_SANDHYA,
                    requestCode = PanchangAlarmType.PRATAH_SANDHYA.requestCodeBase,
                    triggerTimeMillis = triggerMillis,
                    title = localizedAlarmTitle(PanchangAlarmType.PRATAH_SANDHYA, language.code, langPlace),
                    body = "Morning window: $startWin – $endWin · Sunrise ${tp.sunriseTime}",
                    bigTextBody = "Pratah Sandhya Vandanam for $langPlace\nOptimal window: $startWin – $endWin\nSuryodaya: ${tp.sunriseTime} · ${tp.tithiName}\nChant Gayatri Japa facing East with Surya Arghya.",
                    dateIso = tp.dateIso,
                    timeLabel = formatTriggerClockLabel(triggerMillis, timeZone),
                    badgeLabel = if (useTomorrow) "Tomorrow" else "Today",
                    openTab = FestivalNotificationHelper.TAB_PANJIKA
                )
            )
        }

        if (prefs.madhyahnaSandhyaEnabled) {
            val todaySr = parseSingleTimeToMinutes(todayPanchang.sunriseTime) ?: (6 * 60 + 10)
            val todaySs = parseSingleTimeToMinutes(todayPanchang.sunsetTime) ?: (18 * 60 + 10)
            val todayNoon = (todaySr + todaySs) / 2
            val todayTrigger = calendarMillisAt(todayYear, todayMonth, todayDay, (todayNoon - sandhyaLead).coerceAtLeast(0) / 60, (todayNoon - sandhyaLead).coerceAtLeast(0) % 60, timeZone)
            val useTomorrow = todayTrigger <= nowMillis + 30_000L
            val tp = if (useTomorrow) tomorrowPanchang else todayPanchang
            val sr = parseSingleTimeToMinutes(tp.sunriseTime) ?: (6 * 60 + 10)
            val ss = parseSingleTimeToMinutes(tp.sunsetTime) ?: (18 * 60 + 10)
            val noon = (sr + ss) / 2
            val adjMin = (noon - sandhyaLead).coerceAtLeast(0)
            val ty = if (useTomorrow) tomorrowYear else todayYear
            val tm = if (useTomorrow) tomorrowMonth else todayMonth
            val td = if (useTomorrow) tomorrowDay else todayDay
            val triggerMillis = calendarMillisAt(ty, tm, td, adjMin / 60, adjMin % 60, timeZone)
            val startWin = formatClockMinutes12((noon - 24).coerceAtLeast(0))
            val endWin = formatClockMinutes12((noon + 24).coerceAtMost(1439))
            results.add(
                ScheduledPanchangAlarm(
                    type = PanchangAlarmType.MADHYAHNA_SANDHYA,
                    requestCode = PanchangAlarmType.MADHYAHNA_SANDHYA.requestCodeBase,
                    triggerTimeMillis = triggerMillis,
                    title = localizedAlarmTitle(PanchangAlarmType.MADHYAHNA_SANDHYA, language.code, langPlace),
                    body = "Solar noon window: $startWin – $endWin · Abhijit ${tp.abhijitMuhurat}",
                    bigTextBody = "Madhyahna Sandhya Vandanam for $langPlace\nMidday window: $startWin – $endWin\nAbhijit Muhurat: ${tp.abhijitMuhurat}\nAvoid Rahu Kaal: ${tp.rahuKaal}",
                    dateIso = tp.dateIso,
                    timeLabel = formatTriggerClockLabel(triggerMillis, timeZone),
                    badgeLabel = if (useTomorrow) "Tomorrow" else "Today",
                    openTab = FestivalNotificationHelper.TAB_PANJIKA
                )
            )
        }

        if (prefs.sayamSandhyaEnabled) {
            val todaySs = parseSingleTimeToMinutes(todayPanchang.sunsetTime)
            val todayTrigger = todaySs?.let { ss ->
                val min = (ss - sandhyaLead).coerceAtLeast(0)
                calendarMillisAt(todayYear, todayMonth, todayDay, min / 60, min % 60, timeZone)
            }
            val useTomorrow = todayTrigger == null || todayTrigger <= nowMillis + 30_000L
            val tp = if (useTomorrow) tomorrowPanchang else todayPanchang
            val ss = parseSingleTimeToMinutes(tp.sunsetTime) ?: (18 * 60 + 10)
            val adjMin = (ss - sandhyaLead).coerceAtLeast(0)
            val ty = if (useTomorrow) tomorrowYear else todayYear
            val tm = if (useTomorrow) tomorrowMonth else todayMonth
            val td = if (useTomorrow) tomorrowDay else todayDay
            val triggerMillis = calendarMillisAt(ty, tm, td, adjMin / 60, adjMin % 60, timeZone)
            val startWin = formatClockMinutes12((ss - 24).coerceAtLeast(0))
            val endWin = formatClockMinutes12((ss + 24).coerceAtMost(1439))
            results.add(
                ScheduledPanchangAlarm(
                    type = PanchangAlarmType.SAYAM_SANDHYA,
                    requestCode = PanchangAlarmType.SAYAM_SANDHYA.requestCodeBase,
                    triggerTimeMillis = triggerMillis,
                    title = localizedAlarmTitle(PanchangAlarmType.SAYAM_SANDHYA, language.code, langPlace),
                    body = "Evening window: $startWin – $endWin · Sunset ${tp.sunsetTime}",
                    bigTextBody = "Sayam Sandhya Vandanam for $langPlace\nOptimal window: $startWin – $endWin\nSuryast: ${tp.sunsetTime} · ${tp.tithiName}\nFace West for evening Arghya, Gayatri Japa & Deepam.",
                    dateIso = tp.dateIso,
                    timeLabel = formatTriggerClockLabel(triggerMillis, timeZone),
                    badgeLabel = if (useTomorrow) "Tomorrow" else "Today",
                    openTab = FestivalNotificationHelper.TAB_PANJIKA
                )
            )
        }

        // Compute upcoming Vrat schedule once when any Vrat/Ekadashi/Pradosham reminder is enabled
        val needVratScan = prefs.vratFastEnabled || prefs.ekadashiReminderEnabled || prefs.pradoshamReminderEnabled
        val sharedUpcomingVrats = if (needVratScan) {
            VratParanaTrackerEngine.buildUpcomingSchedule(
                fromYear = todayYear,
                fromMonth = todayMonth,
                fromDay = todayDay,
                daysToScan = 45,
                nowMillis = nowMillis,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude
            )
        } else {
            emptyList()
        }

        // 3c. Dedicated Ekadashi Fast Reminder (with evening-before Dashami prep or morning-of Sankalp)
        if (prefs.ekadashiReminderEnabled) {
            val nextEkadashi = sharedUpcomingVrats.firstOrNull { vrat ->
                if (vrat.category != VratCategory.EKADASHI) return@firstOrNull false
                val targetCal = if (prefs.ekadashiEveningBeforeEnabled) {
                    Calendar.getInstance(timeZone).apply {
                        set(vrat.year, vrat.month - 1, vrat.day, prefs.vratEveningHour.coerceIn(17, 22), 0, 0)
                        set(Calendar.MILLISECOND, 0)
                        add(Calendar.DAY_OF_MONTH, -1)
                    }
                } else {
                    Calendar.getInstance(timeZone).apply {
                        set(vrat.year, vrat.month - 1, vrat.day, 5, 45, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                }
                targetCal.timeInMillis > nowMillis + 30_000L
            } ?: sharedUpcomingVrats.firstOrNull { vrat ->
                vrat.category == VratCategory.EKADASHI &&
                    calendarMillisAt(vrat.year, vrat.month, vrat.day, 5, 45, timeZone) > nowMillis + 30_000L
            }
            if (nextEkadashi != null) {
                val eveTrigger = Calendar.getInstance(timeZone).apply {
                    set(nextEkadashi.year, nextEkadashi.month - 1, nextEkadashi.day, prefs.vratEveningHour.coerceIn(17, 22), 0, 0)
                    set(Calendar.MILLISECOND, 0)
                    add(Calendar.DAY_OF_MONTH, -1)
                }.timeInMillis
                val morningTrigger = calendarMillisAt(nextEkadashi.year, nextEkadashi.month, nextEkadashi.day, 5, 45, timeZone)
                val useEve = prefs.ekadashiEveningBeforeEnabled && eveTrigger > nowMillis + 30_000L
                val triggerMillis = if (useEve) eveTrigger else morningTrigger
                results.add(
                    ScheduledPanchangAlarm(
                        type = PanchangAlarmType.EKADASHI_VRAT,
                        requestCode = PanchangAlarmType.EKADASHI_VRAT.requestCodeBase,
                        triggerTimeMillis = triggerMillis,
                        title = localizedAlarmTitle(PanchangAlarmType.EKADASHI_VRAT, language.code, nextEkadashi.title),
                        body = if (useEve) {
                            "Fast begins tomorrow sunrise · Parana: ${nextEkadashi.paranaWindowLabel}"
                        } else {
                            "${nextEkadashi.title} today · Parana: ${nextEkadashi.paranaWindowLabel}"
                        },
                        bigTextBody = "${nextEkadashi.title} (${nextEkadashi.pakshaAndMasa})\nLocation: $langPlace\n${nextEkadashi.category.fastingRulesSummary}\nSattvic Aahara: ${nextEkadashi.category.sattvicAaharaHint}\nParana Window: ${nextEkadashi.paranaWindowLabel}",
                        dateIso = nextEkadashi.dateIso,
                        timeLabel = formatTriggerClockLabel(triggerMillis, timeZone),
                        badgeLabel = if (useEve) "Ekadashi Eve" else vratBadgeLabel(nextEkadashi.category, nextEkadashi.daysFromToday),
                        openTab = FestivalNotificationHelper.TAB_FESTIVALS
                    )
                )
            }
        }

        // 3d. Dedicated Pradosham Vrat Reminder (anchored to local Sunset / Pradosh Kaal)
        if (prefs.pradoshamReminderEnabled) {
            val pradoshLead = prefs.pradoshamLeadMinutes.coerceIn(0, 120)
            val nextPradosh = sharedUpcomingVrats.firstOrNull { vrat ->
                if (vrat.category != VratCategory.PRADOSH) return@firstOrNull false
                val vp = PanchangEngine.computeForDate(
                    year = vrat.year,
                    monthOneBased = vrat.month,
                    day = vrat.day,
                    language = language,
                    state = state,
                    latitude = latitude,
                    longitude = longitude,
                    locationLabel = locationLabel
                )
                val ssMin = parseSingleTimeToMinutes(vp.sunsetTime) ?: (18 * 60 + 10)
                val triggerMin = (ssMin - pradoshLead).coerceAtLeast(0)
                calendarMillisAt(vrat.year, vrat.month, vrat.day, triggerMin / 60, triggerMin % 60, timeZone) > nowMillis + 30_000L
            }
            if (nextPradosh != null) {
                val vp = PanchangEngine.computeForDate(
                    year = nextPradosh.year,
                    monthOneBased = nextPradosh.month,
                    day = nextPradosh.day,
                    language = language,
                    state = state,
                    latitude = latitude,
                    longitude = longitude,
                    locationLabel = locationLabel
                )
                val ssMin = parseSingleTimeToMinutes(vp.sunsetTime) ?: (18 * 60 + 10)
                val triggerMin = (ssMin - pradoshLead).coerceAtLeast(0)
                val triggerMillis = calendarMillisAt(
                    nextPradosh.year,
                    nextPradosh.month,
                    nextPradosh.day,
                    triggerMin / 60,
                    triggerMin % 60,
                    timeZone
                )
                val pradoshEnd = formatClockMinutes12((ssMin + 144).coerceAtMost(1439))
                val leadText = if (pradoshLead > 0) "in $pradoshLead min" else "starting now"
                results.add(
                    ScheduledPanchangAlarm(
                        type = PanchangAlarmType.PRADOSHAM_VRAT,
                        requestCode = PanchangAlarmType.PRADOSHAM_VRAT.requestCodeBase,
                        triggerTimeMillis = triggerMillis,
                        title = localizedAlarmTitle(PanchangAlarmType.PRADOSHAM_VRAT, language.code, nextPradosh.title),
                        body = "Pradosh Kaal $leadText · ${vp.sunsetTime} – $pradoshEnd",
                        bigTextBody = "${nextPradosh.title} for $langPlace\nShiva Puja (Pradosh Kaal): ${vp.sunsetTime} – $pradoshEnd\n${nextPradosh.category.fastingRulesSummary}",
                        dateIso = nextPradosh.dateIso,
                        timeLabel = formatTriggerClockLabel(triggerMillis, timeZone),
                        badgeLabel = vratBadgeLabel(nextPradosh.category, nextPradosh.daysFromToday),
                        openTab = FestivalNotificationHelper.TAB_FESTIVALS
                    )
                )
            }
        }

        // 4. Festival Fast / Vrat alerts (next upcoming Ekadashi, Pradosh, Sankashti, Purnima, Amavasya, Navratri)
        if (prefs.vratFastEnabled) {
            val upcomingVrats = sharedUpcomingVrats

            // Morning-of Vrat alarm
            val nextMorningVrat = upcomingVrats.firstOrNull { vrat ->
                val trigger = calendarMillisAt(vrat.year, vrat.month, vrat.day, 6, 0, timeZone)
                trigger > nowMillis + 30_000L
            }
            if (nextMorningVrat != null) {
                val triggerMillis = calendarMillisAt(
                    nextMorningVrat.year,
                    nextMorningVrat.month,
                    nextMorningVrat.day,
                    6,
                    0,
                    timeZone
                )
                val title = localizedAlarmTitle(PanchangAlarmType.FESTIVAL_FAST, language.code, nextMorningVrat.title)
                val body = "${nextMorningVrat.title} today · ${nextMorningVrat.paranaWindowLabel}"
                val bigText = buildString {
                    append("${nextMorningVrat.title} (${nextMorningVrat.pakshaAndMasa})\n")
                    append("${nextMorningVrat.category.fastingRulesSummary}\n")
                    append("Sattvic Aahara: ${nextMorningVrat.category.sattvicAaharaHint}\n")
                    append("Parana / Puja: ${nextMorningVrat.paranaWindowLabel}")
                }
                results.add(
                    ScheduledPanchangAlarm(
                        type = PanchangAlarmType.FESTIVAL_FAST,
                        requestCode = PanchangAlarmType.FESTIVAL_FAST.requestCodeBase,
                        triggerTimeMillis = triggerMillis,
                        title = title,
                        body = body,
                        bigTextBody = bigText,
                        dateIso = nextMorningVrat.dateIso,
                        timeLabel = formatTriggerClockLabel(triggerMillis, timeZone),
                        badgeLabel = vratBadgeLabel(nextMorningVrat.category, nextMorningVrat.daysFromToday),
                        openTab = FestivalNotificationHelper.TAB_FESTIVALS
                    )
                )
            }

            // Evening-before preparation reminder
            if (prefs.vratEveningBeforeEnabled) {
                val eveningHour = prefs.vratEveningHour.coerceIn(17, 22)
                val nextEveVrat = upcomingVrats.firstOrNull { vrat ->
                    val eveCal = Calendar.getInstance(timeZone).apply {
                        set(Calendar.YEAR, vrat.year)
                        set(Calendar.MONTH, vrat.month - 1)
                        set(Calendar.DAY_OF_MONTH, vrat.day)
                        add(Calendar.DAY_OF_MONTH, -1)
                        set(Calendar.HOUR_OF_DAY, eveningHour)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    eveCal.timeInMillis > nowMillis + 30_000L
                }
                if (nextEveVrat != null) {
                    val eveCal = Calendar.getInstance(timeZone).apply {
                        set(Calendar.YEAR, nextEveVrat.year)
                        set(Calendar.MONTH, nextEveVrat.month - 1)
                        set(Calendar.DAY_OF_MONTH, nextEveVrat.day)
                        add(Calendar.DAY_OF_MONTH, -1)
                        set(Calendar.HOUR_OF_DAY, eveningHour)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val triggerMillis = eveCal.timeInMillis
                    val title = localizedAlarmTitle(PanchangAlarmType.FESTIVAL_FAST_EVE, language.code, nextEveVrat.title)
                    val body = "Prepare for ${nextEveVrat.title} tomorrow · ${nextEveVrat.dateIso}"
                    val bigText = buildString {
                        append("Tomorrow is ${nextEveVrat.title}.\n")
                        append("${nextEveVrat.category.fastingRulesSummary}\n")
                        append("Keep ready: ${nextEveVrat.category.sattvicAaharaHint}")
                    }
                    results.add(
                        ScheduledPanchangAlarm(
                            type = PanchangAlarmType.FESTIVAL_FAST_EVE,
                            requestCode = PanchangAlarmType.FESTIVAL_FAST_EVE.requestCodeBase,
                            triggerTimeMillis = triggerMillis,
                            title = title,
                            body = body,
                            bigTextBody = bigText,
                            dateIso = nextEveVrat.dateIso,
                            timeLabel = formatTriggerClockLabel(triggerMillis, timeZone),
                            badgeLabel = "Eve Prep",
                            openTab = FestivalNotificationHelper.TAB_FESTIVALS
                        )
                    )
                }
            }
        }

        return results.sortedBy { it.triggerTimeMillis }
    }

    private fun vratBadgeLabel(category: VratCategory, daysFromToday: Int): String =
        when (daysFromToday) {
            0 -> "Today"
            1 -> "Tomorrow"
            else -> "${category.title.substringBefore(" ")} · in ${daysFromToday}d"
        }

    private fun localizedAlarmTitle(
        type: PanchangAlarmType,
        languageCode: String,
        contextArg: String
    ): String {
        val code = languageCode.trim().lowercase(Locale.US).substringBefore('-').substringBefore('_')
        return when (type) {
            PanchangAlarmType.DAILY_PANCHANG -> when (code) {
                "hi" -> "दैनिक वैदिक पंचांग · $contextArg"
                "bn" -> "দৈনিক বৈদিক পঞ্জিকা · $contextArg"
                "te" -> "దైనిక వైదిక పంచాంగం · $contextArg"
                "mr" -> "दैनिक वैदिक पंचांग · $contextArg"
                "ta" -> "தினசரி வேத பஞ்சாங்கம் · $contextArg"
                "gu" -> "દૈનિક વૈદિક પંચાંગ · $contextArg"
                "kn" -> "ದೈನಂದಿನ ವೈದಿಕ ಪಂಚಾಂಗ · $contextArg"
                "or" -> "ଦୈନିକ ବୈଦିକ ପାଞ୍ଜି · $contextArg"
                else -> "Daily Vedic Panchang · $contextArg"
            }
            PanchangAlarmType.SUNRISE -> when (code) {
                "hi" -> "सूर्योदय (Sunrise) अलर्ट · $contextArg"
                "bn" -> "সূর্যোদয় (Sunrise) অ্যালার্ট · $contextArg"
                "te" -> "సూర్యోదయ (Sunrise) అలర్ట్ · $contextArg"
                "mr" -> "सूर्योदय (Sunrise) अलर्ट · $contextArg"
                "ta" -> "சூரிய உதய (Sunrise) அலர்ட் · $contextArg"
                "gu" -> "સૂર્યોદય (Sunrise) એલર્ટ · $contextArg"
                "kn" -> "ಸೂರ್ಯೋದಯ (Sunrise) ಎಚ್ಚರಿಕೆ · $contextArg"
                "or" -> "ସୂର୍ଯ୍ୟୋଦୟ (Sunrise) ଆଲର୍ଟ · $contextArg"
                else -> "Sunrise (Suryodaya) Alert · $contextArg"
            }
            PanchangAlarmType.SUNSET -> when (code) {
                "hi" -> "सूर्यास्त व संध्या अलर्ट · $contextArg"
                "bn" -> "সূর্যাস্ত ও সন্ধ্যা অ্যালার্ট · $contextArg"
                "te" -> "సూర్యాస్తమయ & సంధ్య అలర్ట్ · $contextArg"
                "mr" -> "सूर्यास्त व संध्या अलर्ट · $contextArg"
                "ta" -> "சூரிய அஸ்தமன & சந்தியா அலர்ட் · $contextArg"
                "gu" -> "સૂર્યાસ્ત અને સંધ્યા એલર્ટ · $contextArg"
                "kn" -> "ಸೂರ್ಯಾಸ್ತ ಮತ್ತು ಸಂಧ್ಯಾ ಎಚ್ಚರಿಕೆ · $contextArg"
                "or" -> "ସୂର୍ଯ୍ୟାସ୍ତ ଓ ସନ୍ଧ୍ୟା ଆଲର୍ଟ · $contextArg"
                else -> "Sunset & Sandhya Alert · $contextArg"
            }
            PanchangAlarmType.FESTIVAL_FAST -> when (code) {
                "hi" -> "व्रत एवं उपवास अनुस्मारक: $contextArg"
                "bn" -> "ব্রত ও উপবাস অনুস্মারক: $contextArg"
                "te" -> "వ్రతం & ఉపవాస రిమైండర్: $contextArg"
                "mr" -> "व्रत आणि उपवास स्मरणपत्र: $contextArg"
                "ta" -> "விரத நினைவூட்டல்: $contextArg"
                "gu" -> "વ્રત અને ઉપવાસ રિમાઇન્ડર: $contextArg"
                "kn" -> "ವ್ರತ ಮತ್ತು ಉಪವಾಸ ಜ್ಞಾಪನೆ: $contextArg"
                "or" -> "ବ୍ରତ ଓ ଉପବାସ ସ୍ମାରକୀ: $contextArg"
                else -> "Festival Fast (Vrat): $contextArg"
            }
            PanchangAlarmType.FESTIVAL_FAST_EVE -> when (code) {
                "hi" -> "कल का व्रत तैयारी: $contextArg"
                "bn" -> "আগামীকালের ব্রত প্রস্তুতি: $contextArg"
                "te" -> "రేపటి వ్రత సన్నాహం: $contextArg"
                "mr" -> "उद्याच्या व्रताची तयारी: $contextArg"
                "ta" -> "நாளைய விரத முன்னேற்பாடு: $contextArg"
                "gu" -> "આવતીકાલના વ્રતની તૈયારી: $contextArg"
                "kn" -> "ನಾಳೆಯ ವ್ರತ ಸಿದ್ಧತೆ: $contextArg"
                "or" -> "ଆସନ୍ତାକାଲିର ବ୍ରତ ପ୍ରସ୍ତୁତି: $contextArg"
                else -> "Tomorrow's Fast Prep: $contextArg"
            }
            PanchangAlarmType.PRATAH_SANDHYA -> when (code) {
                "hi" -> "प्रातः संध्या वंदन · $contextArg"
                "ta" -> "பிராத சந்தி வந்தனம் · $contextArg"
                "te" -> "ప్రాతః సంధ్యా వందనం · $contextArg"
                "or" -> "ପ୍ରାତଃ ସନ୍ଧ୍ୟା ବନ୍ଦନ · $contextArg"
                else -> "Pratah Sandhya Vandanam · $contextArg"
            }
            PanchangAlarmType.MADHYAHNA_SANDHYA -> when (code) {
                "hi" -> "मध्याह्न संध्या वंदन · $contextArg"
                "ta" -> "மாத்தியான சந்தி வந்தனம் · $contextArg"
                "te" -> "మధ్యాహ్న సంధ్యా వందనం · $contextArg"
                "or" -> "ମଧ୍ୟାହ୍ନ ସନ୍ଧ୍ୟା ବନ୍ଦନ · $contextArg"
                else -> "Madhyahna Sandhya Vandanam · $contextArg"
            }
            PanchangAlarmType.SAYAM_SANDHYA -> when (code) {
                "hi" -> "सायं संध्या वंदन · $contextArg"
                "ta" -> "சாயம் சந்தி வந்தனம் · $contextArg"
                "te" -> "సాయం సంధ్యా వందనం · $contextArg"
                "or" -> "ସାୟଂ ସନ୍ଧ୍ୟା ବନ୍ଦନ · $contextArg"
                else -> "Sayam Sandhya Vandanam · $contextArg"
            }
            PanchangAlarmType.EKADASHI_VRAT -> when (code) {
                "hi" -> "एकादशी व्रत: $contextArg"
                "ta" -> "ஏகாதசி விரதம்: $contextArg"
                "te" -> "ఏకాదశి వ్రతం: $contextArg"
                "or" -> "ଏକାଦଶୀ ବ୍ରତ: $contextArg"
                else -> "Ekadashi Fast: $contextArg"
            }
            PanchangAlarmType.PRADOSHAM_VRAT -> when (code) {
                "hi" -> "प्रदोष व्रत एवं पूजा: $contextArg"
                "ta" -> "பிரதோஷ விரதம்: $contextArg"
                "te" -> "ప్రదోష వ్రతం: $contextArg"
                "or" -> "ପ୍ରଦୋଷ ବ୍ରତ: $contextArg"
                else -> "Pradosham Vrat: $contextArg"
            }
        }
    }

    /**
     * Computes today's location-anchored Sandhya Vandanam windows (Pratah, Madhyahna, Sayam)
     * plus the next upcoming Ekadashi and Pradosham Vrat dates for live display & scheduling.
     */
    fun computeSandhyaAndVratSchedule(
        nowMillis: Long = System.currentTimeMillis(),
        language: IndianLanguage = IndianLanguageRegistry.byCode("en"),
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null,
        timeZone: TimeZone = TimeZone.getDefault()
    ): DailySandhyaAndVratSchedule {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val p = PanchangEngine.computeForDate(
            year = y,
            monthOneBased = m,
            day = d,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel
        )
        val sr = parseSingleTimeToMinutes(p.sunriseTime) ?: (6 * 60 + 10)
        val ss = parseSingleTimeToMinutes(p.sunsetTime) ?: (18 * 60 + 10)
        val noon = (sr + ss) / 2
        val vrats = VratParanaTrackerEngine.buildUpcomingSchedule(
            fromYear = y,
            fromMonth = m,
            fromDay = d,
            daysToScan = 45,
            nowMillis = nowMillis,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude
        )
        val nextEkadashi = vrats.firstOrNull { it.category == VratCategory.EKADASHI }
        val nextPradosh = vrats.firstOrNull { it.category == VratCategory.PRADOSH }
        val pradoshWin = nextPradosh?.let { pr ->
            val pp = PanchangEngine.computeForDate(
                year = pr.year,
                monthOneBased = pr.month,
                day = pr.day,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude,
                locationLabel = locationLabel
            )
            val pss = parseSingleTimeToMinutes(pp.sunsetTime) ?: ss
            "${pp.sunsetTime} – ${formatClockMinutes12((pss + 144).coerceAtMost(1439))}"
        }
        return DailySandhyaAndVratSchedule(
            dateIso = p.dateIso,
            locationLabel = p.locationLabel,
            sunriseLabel = p.sunriseTime,
            sunsetLabel = p.sunsetTime,
            pratahSandhyaWindow = "${formatClockMinutes12((sr - 24).coerceAtLeast(0))} – ${formatClockMinutes12((sr + 24).coerceAtMost(1439))}",
            madhyahnaSandhyaWindow = "${formatClockMinutes12((noon - 24).coerceAtLeast(0))} – ${formatClockMinutes12((noon + 24).coerceAtMost(1439))}",
            sayamSandhyaWindow = "${formatClockMinutes12((ss - 24).coerceAtLeast(0))} – ${formatClockMinutes12((ss + 24).coerceAtMost(1439))}",
            nextEkadashiDateIso = nextEkadashi?.dateIso,
            nextEkadashiTitle = nextEkadashi?.title,
            nextEkadashiParana = nextEkadashi?.paranaWindowLabel,
            nextEkadashiDaysAway = nextEkadashi?.daysFromToday,
            nextPradoshamDateIso = nextPradosh?.dateIso,
            nextPradoshamTitle = nextPradosh?.title,
            nextPradoshamPujaWindow = pradoshWin,
            nextPradoshamDaysAway = nextPradosh?.daysFromToday
        )
    }

    private fun formatClockMinutes12(totalMinutes: Int): String {
        val wrapped = ((totalMinutes % 1440) + 1440) % 1440
        val h24 = wrapped / 60
        val m = wrapped % 60
        return formatHourMinuteLabel(h24, m)
    }

    internal fun calendarMillisAt(
        year: Int,
        monthOneBased: Int,
        day: Int,
        hourOfDay: Int,
        minute: Int,
        timeZone: TimeZone = IST_TIME_ZONE
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, 31))
            set(Calendar.HOUR_OF_DAY, hourOfDay.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
