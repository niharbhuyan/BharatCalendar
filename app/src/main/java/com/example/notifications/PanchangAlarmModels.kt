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
    FESTIVAL_FAST_EVE("festival_fast_eve", "Fast Prep (Eve Before)", 7501)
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
    val vratEveningHour: Int = 20
) {
    companion object {
        val ALLOWED_LEAD_MINUTES = listOf(0, 10, 15, 30)
        val ALLOWED_MORNING_HOURS = listOf(5, 6, 7, 8)
    }
}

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

        // 4. Festival Fast / Vrat alerts (next upcoming Ekadashi, Pradosh, Sankashti, Purnima, Amavasya, Navratri)
        if (prefs.vratFastEnabled) {
            val upcomingVrats = VratParanaTrackerEngine.buildUpcomingSchedule(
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
        }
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
