package com.example.voice

import com.example.data.firebase.EventCategory
import com.example.localization.I18nLocaleManager
import java.util.Calendar
import java.util.Locale

data class ParsedVoiceEventCommand(
    val rawTranscript: String,
    val title: String,
    val dateIso: String,
    val timeLabel: String?,
    val category: EventCategory,
    val notes: String?,
    val reminderEnabled: Boolean,
    val reminderLeadDays: Int,
    val detectedLanguageCode: String,
    val matchedSummary: String
)

data class VoiceSamplePrompt(
    val label: String,
    val commandText: String,
    val languageCode: String
)

/**
 * Pure-Kotlin multilingual natural language parser for converting spoken or typed voice commands
 * into structured [CalendarEvent] parameters across English, Hindi, Tamil, Telugu, Bengali,
 * Marathi, Gujarati, Kannada, Malayalam, Punjabi, Odia, and other supported Indian languages.
 */
object VoiceEventCommandParser {

    private val indicDigitMaps: List<Pair<Char, Char>> = listOf(
        '०' to '0', '१' to '1', '२' to '2', '३' to '3', '४' to '4', '५' to '5', '६' to '6', '७' to '7', '८' to '8', '९' to '9',
        '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4', '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9',
        '౦' to '0', '౧' to '1', '౨' to '2', '౩' to '3', '౪' to '4', '౫' to '5', '౬' to '6', '౭' to '7', '౮' to '8', '౯' to '9',
        '௦' to '0', '௧' to '1', '௨' to '2', '௩' to '3', '௪' to '4', '௫' to '5', '௬' to '6', '௭' to '7', '௮' to '8', '௯' to '9',
        '૦' to '0', '૧' to '1', '૨' to '2', '૩' to '3', '૪' to '4', '૫' to '5', '૬' to '6', '૭' to '7', '૮' to '8', '૯' to '9',
        '೦' to '0', '೧' to '1', '೨' to '2', '೩' to '3', '೪' to '4', '೫' to '5', '೬' to '6', '೭' to '7', '೮' to '8', '೯' to '9',
        '൦' to '0', '൧' to '1', '൨' to '2', '൩' to '3', '൪' to '4', '൫' to '5', '൬' to '6', '൭' to '7', '൮' to '8', '൯' to '9',
        '੦' to '0', '੧' to '1', '੨' to '2', '੩' to '3', '੪' to '4', '੫' to '5', '੬' to '6', '੭' to '7', '੮' to '8', '੯' to '9',
        '୦' to '0', '୧' to '1', '୨' to '2', '୩' to '3', '୪' to '4', '୫' to '5', '୬' to '6', '୭' to '7', '୮' to '8', '୯' to '9',
        '۰' to '0', '۱' to '1', '۲' to '2', '۳' to '3', '۴' to '4', '۵' to '5', '۶' to '6', '۷' to '7', '۸' to '8', '۹' to '9'
    )

    private val monthNameToNumber: Map<String, Int> = mapOf(
        // English
        "january" to 1, "jan" to 1, "february" to 2, "feb" to 2, "march" to 3, "mar" to 3,
        "april" to 4, "apr" to 4, "may" to 5, "june" to 6, "jun" to 6,
        "july" to 7, "jul" to 7, "august" to 8, "aug" to 8, "september" to 9, "sep" to 9, "sept" to 9,
        "october" to 10, "oct" to 10, "november" to 11, "nov" to 11, "december" to 12, "dec" to 12,
        // Hindi & Marathi
        "जनवरी" to 1, "जानेवारी" to 1, "फरवरी" to 2, "फेब्रुवारी" to 2, "मार्च" to 3,
        "अप्रैल" to 4, "एप्रिल" to 4, "मई" to 5, "मे" to 5, "जून" to 6,
        "जुलाई" to 7, "जुलै" to 7, "अगस्त" to 8, "ऑगस्ट" to 8, "सितंबर" to 9, "सप्टेंबर" to 9,
        "अक्टूबर" to 10, "ऑक्टोबर" to 10, "नवंबर" to 11, "नोव्हेंबर" to 11, "दिसंबर" to 12, "डिसेंबर" to 12,
        // Bengali
        "জানুয়ারি" to 1, "ফেব্রুয়ারি" to 2, "মার্চ" to 3, "এপ্রিল" to 4, "মে" to 5, "জুন" to 6,
        "জুলাই" to 7, "আগস্ট" to 8, "সেপ্টেম্বর" to 9, "অক্টোবর" to 10, "নভেম্বর" to 11, "ডিসেম্বর" to 12,
        // Tamil
        "ஜனவரி" to 1, "பிப்ரவரி" to 2, "மார்ச்" to 3, "ஏப்ரல்" to 4, "மே" to 5, "ஜூன்" to 6,
        "ஜூலை" to 7, "ஆகஸ்ட்" to 8, "செப்டம்பர்" to 9, "அக்டோபர்" to 10, "நவம்பர்" to 11, "டிசம்பர்" to 12,
        // Telugu
        "జనవరి" to 1, "ఫిబ్రవరి" to 2, "మార్చి" to 3, "ఏప్రిల్" to 4, "మే" to 5, "జూన్" to 6,
        "జులై" to 7, "ఆగస్టు" to 8, "సెప్టెంబర్" to 9, "అక్టోబర్" to 10, "నవంబర్" to 11, "డిసెంబర్" to 12
    )

    private val weekdayNameToCalendarDay: Map<String, Int> = mapOf(
        "sunday" to Calendar.SUNDAY, "sun" to Calendar.SUNDAY,
        "monday" to Calendar.MONDAY, "mon" to Calendar.MONDAY,
        "tuesday" to Calendar.TUESDAY, "tue" to Calendar.TUESDAY,
        "wednesday" to Calendar.WEDNESDAY, "wed" to Calendar.WEDNESDAY,
        "thursday" to Calendar.THURSDAY, "thu" to Calendar.THURSDAY,
        "friday" to Calendar.FRIDAY, "fri" to Calendar.FRIDAY,
        "saturday" to Calendar.SATURDAY, "sat" to Calendar.SATURDAY,
        // Hindi & Marathi
        "रविवार" to Calendar.SUNDAY, "इतवार" to Calendar.SUNDAY,
        "सोमवार" to Calendar.MONDAY,
        "मंगलवार" to Calendar.TUESDAY, "मंगळवार" to Calendar.TUESDAY,
        "बुधवार" to Calendar.WEDNESDAY,
        "गुरुवार" to Calendar.THURSDAY, "बृहस्पतिवार" to Calendar.THURSDAY,
        "शुक्रवार" to Calendar.FRIDAY,
        "शनिवार" to Calendar.SATURDAY,
        // Bengali
        "রবিবার" to Calendar.SUNDAY, "সোমবার" to Calendar.MONDAY, "মঙ্গলবার" to Calendar.TUESDAY,
        "বুধবার" to Calendar.WEDNESDAY, "বৃহস্পতিবার" to Calendar.THURSDAY, "শুক্রবার" to Calendar.FRIDAY,
        "শনিবার" to Calendar.SATURDAY,
        // Tamil
        "ஞாயிறு" to Calendar.SUNDAY, "ஞாயிற்றுக்கிழமை" to Calendar.SUNDAY,
        "திங்கள்" to Calendar.MONDAY, "செவ்வாய்" to Calendar.TUESDAY,
        "புதன்" to Calendar.WEDNESDAY, "வியாழன்" to Calendar.THURSDAY,
        "வெள்ளி" to Calendar.FRIDAY, "சனி" to Calendar.SATURDAY,
        // Telugu
        "ఆదివారం" to Calendar.SUNDAY, "సోమవారం" to Calendar.MONDAY, "మంగళవారం" to Calendar.TUESDAY,
        "బుధవారం" to Calendar.WEDNESDAY, "గురువారం" to Calendar.THURSDAY, "శుక్రవారం" to Calendar.FRIDAY,
        "శనివారం" to Calendar.SATURDAY
    )

    private val vratKeywords = listOf(
        "puja", "pooja", "aarti", "arti", "vrat", "fast", "ekadashi", "pradosh", "havan",
        "abhishek", "satsang", "kirtan", "temple", "mandir", "church", "mass", "mosque",
        "masjid", "namaaz", "namaz", "ardas", "gurudwara", "paath", "akhand path", "prayer",
        "पूजा", "आरती", "व्रत", "हवन", "मंदिर", "गुरुद्वारा", "प्रार्थना", "नमाज़",
        "பூஜை", "வழிபாடு", "விரதம்", "கோவில்",
        "పూజ", "వ్రతం", "ఆలయం",
        "পূজা", "পুজো", "ব্রত", "মন্দির", "মসজিদ",
        "व्रत", "देवदर्शन"
    )

    private val festivalKeywords = listOf(
        "diwali", "deepavali", "holi", "eid", "bakrid", "muharram", "ramadan", "gurpurab",
        "baisakhi", "vaisakhi", "lohri", "christmas", "easter", "good friday", "pongal",
        "onam", "bihu", "durga puja", "navratri", "ganesh", "rakhi", "raksha bandhan",
        "janmashtami", "dussehra", "ugadi", "gudi padwa", "chhath", "festival", "utsav",
        "दिवाली", "दीपावली", "होली", "ईद", "गुरुपुरब", "क्रिसमस", "पोंगल", "बिहू", "ओणम", "नवरात्रि",
        "त्योहार", "पर्व", "தீபாவளி", "பொங்கல்", "रमजान", "பண்டிகை", "దీపావళి", "పండుగ",
        "দুর্গাপূজা", "ঈদ", "উৎসব", "दिवाळी", "सण"
    )

    private val familyKeywords = listOf(
        "family", "dinner", "lunch", "breakfast", "birthday", "anniversary", "wedding",
        "marriage", "vivah", "engagement", "housewarming", "griha pravesh", "party",
        "parents", "maa", "papa", "mom", "dad", "sister", "brother", "home",
        "परिवार", "जन्मदिन", "शादी", "विवाह", "गृह प्रवेश", "भोजन", "डिनर",
        "குடும்பம்", "பிறந்தநாள்", "திருமணம்",
        "కుటుంబం", "పుట్టినరోజు", "పెళ్లి",
        "পরিবার", "জন্মদিন", "বিয়ে", "কুশল",
        "कुटुंब", "वाढदिवस", "लग्न"
    )

    private val workKeywords = listOf(
        "meeting", "office", "work", "client", "call", "interview", "deadline", "project",
        "standup", "review", "sync", "presentation", "school", "exam", "college",
        "मीटिंग", "ऑफिस", "कार्यालय", "काम", "परीक्षा",
        "அலுவலகம்", "கூட்டம்",
        "ఆఫీసు", "మీటింగ్",
        "অফিস", "মিটিং", "কাজ",
        "ऑफिस", "बैठक"
    )

    fun normalizeDigits(input: String): String {
        val map = indicDigitMaps.toMap()
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(map[ch] ?: ch)
        }
        return sb.toString()
    }

    fun samplePromptsForLanguage(languageCode: String): List<VoiceSamplePrompt> {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return listOfNotNull(
            when (code) {
                "hi" -> VoiceSamplePrompt(
                    label = "हिन्दी (पूजा)",
                    commandText = "कल सुबह 7 बजे दिवाली लक्ष्मी पूजा जोड़ें",
                    languageCode = "hi"
                )
                "ta" -> VoiceSamplePrompt(
                    label = "தமிழ் (பூஜை)",
                    commandText = "நாளை காலை 7 மணிக்கு பொங்கல் பூஜை சேர்",
                    languageCode = "ta"
                )
                "te" -> VoiceSamplePrompt(
                    label = "తెలుగు (పూజ)",
                    commandText = "రేపు ఉదయం 8 గంటలకు ఉగాది పూజ జతచేయి",
                    languageCode = "te"
                )
                "bn" -> VoiceSamplePrompt(
                    label = "বাংলা (উৎসব)",
                    commandText = "আগামীকাল সকাল ৮টায় দুর্গাপূজা অঞ্জলি যোগ করুন",
                    languageCode = "bn"
                )
                "mr" -> VoiceSamplePrompt(
                    label = "मराठी (सण)",
                    commandText = "उद्या सकाळी ७ वाजता गणेश पूजा जोडा",
                    languageCode = "mr"
                )
                else -> VoiceSamplePrompt(
                    label = "Morning Puja",
                    commandText = "Tomorrow at 7:30 AM Morning Aarti & Puja",
                    languageCode = "en"
                )
            },
            VoiceSamplePrompt(
                label = "Eid / Family",
                commandText = "Add Eid Family Feast on March 20 at 12:30 PM",
                languageCode = "en"
            ),
            VoiceSamplePrompt(
                label = "Gurpurab",
                commandText = "Remind me 2 days before Gurpurab Kirtan at 6 AM",
                languageCode = "en"
            ),
            VoiceSamplePrompt(
                label = "Christmas",
                commandText = "Add Christmas Midnight Mass on December 24 at 11 PM",
                languageCode = "en"
            )
        )
    }

    fun parse(
        rawTranscript: String,
        defaultDateIso: String,
        languageCode: String = "en",
        referenceCalendar: Calendar = Calendar.getInstance()
    ): ParsedVoiceEventCommand {
        val cleanedRaw = rawTranscript.trim()
        val normalized = normalizeDigits(cleanedRaw)
        val lower = normalized.lowercase(Locale.ROOT)
        val normalizedLang = I18nLocaleManager.normalizeLanguageCode(languageCode)

        val dateResolution = resolveDateIso(
            lower = lower,
            defaultDateIso = defaultDateIso,
            referenceCalendar = referenceCalendar
        )

        val timeResolution = resolveTimeLabel(lower)
        val category = inferCategory(lower)
        val reminderResolution = resolveReminder(lower)
        val title = extractCleanTitle(
            original = normalized,
            matchedSpans = dateResolution.matchedTokens + timeResolution.matchedTokens + reminderResolution.matchedTokens,
            category = category,
            languageCode = normalizedLang
        )

        val summaryParts = buildList {
            add("Date: ${dateResolution.dateIso}")
            timeResolution.timeLabel?.let { add("Time: $it") }
            add("Category: ${category.label}")
            if (reminderResolution.enabled) {
                val lead = if (reminderResolution.leadDays == 0) "same day" else "${reminderResolution.leadDays}d before"
                add("Reminder: $lead")
            } else {
                add("Reminder: off")
            }
        }

        return ParsedVoiceEventCommand(
            rawTranscript = cleanedRaw,
            title = title,
            dateIso = dateResolution.dateIso,
            timeLabel = timeResolution.timeLabel,
            category = category,
            notes = if (cleanedRaw.isNotBlank()) "Voice command: \"$cleanedRaw\"" else null,
            reminderEnabled = reminderResolution.enabled,
            reminderLeadDays = reminderResolution.leadDays,
            detectedLanguageCode = normalizedLang,
            matchedSummary = summaryParts.joinToString(" · ")
        )
    }

    private data class DateResolution(
        val dateIso: String,
        val matchedTokens: List<String>
    )

    private data class TimeResolution(
        val timeLabel: String?,
        val matchedTokens: List<String>
    )

    private data class ReminderResolution(
        val enabled: Boolean,
        val leadDays: Int,
        val matchedTokens: List<String>
    )

    private fun resolveDateIso(
        lower: String,
        defaultDateIso: String,
        referenceCalendar: Calendar
    ): DateResolution {
        val matched = mutableListOf<String>()

        // 1. Explicit ISO YYYY-MM-DD
        Regex("\\b(202[4-9])-(\\d{1,2})-(\\d{1,2})\\b").find(lower)?.let { m ->
            val y = m.groupValues[1].toInt()
            val mo = m.groupValues[2].toInt().coerceIn(1, 12)
            val d = m.groupValues[3].toInt().coerceIn(1, 31)
            matched.add(m.value)
            return DateResolution("%04d-%02d-%02d".format(y, mo, d), matched)
        }

        // 2. Numeric DD/MM/YYYY or DD-MM-YYYY
        Regex("\\b(\\d{1,2})[/-](\\d{1,2})(?:[/-](202[4-9]))?\\b").find(lower)?.let { m ->
            val d = m.groupValues[1].toIntOrNull() ?: 1
            val mo = m.groupValues[2].toIntOrNull() ?: 1
            val y = m.groupValues[3].toIntOrNull() ?: referenceCalendar.get(Calendar.YEAR)
            if (mo in 1..12 && d in 1..31) {
                matched.add(m.value)
                return DateResolution("%04d-%02d-%02d".format(y, mo, d), matched)
            }
        }

        // 3. Month Name + Day or Day + Month Name (supports English + Indic month names)
        val monthPattern = monthNameToNumber.keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }
        val dayFirstRegex = Regex("(?:on\\s+)?(\\d{1,2})(?:st|nd|rd|th)?\\s+(?:of\\s+)?($monthPattern)(?:\\s+(202[4-9]))?", RegexOption.IGNORE_CASE)
        dayFirstRegex.find(lower)?.let { m ->
            val d = m.groupValues[1].toInt().coerceIn(1, 31)
            val mo = monthNameToNumber[m.groupValues[2].lowercase(Locale.ROOT)] ?: 1
            val y = m.groupValues[3].toIntOrNull() ?: inferYearForMonthDay(mo, d, referenceCalendar)
            matched.add(m.value)
            return DateResolution("%04d-%02d-%02d".format(y, mo, d), matched)
        }
        val monthFirstRegex = Regex("(?:on\\s+)?($monthPattern)\\s+(\\d{1,2})(?:st|nd|rd|th)?(?:,?\\s+(202[4-9]))?", RegexOption.IGNORE_CASE)
        monthFirstRegex.find(lower)?.let { m ->
            val mo = monthNameToNumber[m.groupValues[1].lowercase(Locale.ROOT)] ?: 1
            val d = m.groupValues[2].toInt().coerceIn(1, 31)
            val y = m.groupValues[3].toIntOrNull() ?: inferYearForMonthDay(mo, d, referenceCalendar)
            matched.add(m.value)
            return DateResolution("%04d-%02d-%02d".format(y, mo, d), matched)
        }

        // 4. Relative words: day after tomorrow / tomorrow / today (across English + Hindi, Tamil, Telugu, Bengali, Marathi)
        val dayAfterMarkers = listOf("day after tomorrow", "parso", "परसों", "परवा", "நாளை மறுநாள்", "ఎల్లుండి", "পরশু")
        dayAfterMarkers.firstOrNull { lower.contains(it) }?.let { token ->
            matched.add(token)
            return DateResolution(formatCalendarOffset(referenceCalendar, 2), matched)
        }

        val tomorrowMarkers = listOf("tomorrow", "tmrw", "कल", "aaj ke baad", "நாளை", "రేపు", "আগামীকাল", "उद्या")
        tomorrowMarkers.firstOrNull { lower.contains(it) }?.let { token ->
            matched.add(token)
            return DateResolution(formatCalendarOffset(referenceCalendar, 1), matched)
        }

        val todayMarkers = listOf("today", "tonight", "aaj", "आज", "இன்று", "ఈరోజు", "আজ")
        todayMarkers.firstOrNull { lower.contains(it) }?.let { token ->
            matched.add(token)
            return DateResolution(formatCalendarOffset(referenceCalendar, 0), matched)
        }

        // 5. "in N days" / "N days from now" (ignore "N days before" reminder lead phrases)
        Regex("(?:in\\s+)?(\\d{1,2})\\s+(?:days|day|दिन|দিন|நாட்கள்|రోజులు)(?!\\s*(?:before|prior|earlier|पहले|पहिले|আগে|முன்|ముందు))\\b").find(lower)?.let { m ->
            val days = m.groupValues[1].toIntOrNull()?.coerceIn(0, 365) ?: 0
            matched.add(m.value)
            return DateResolution(formatCalendarOffset(referenceCalendar, days), matched)
        }

        // 6. Named weekday ("next Friday", "on Monday", "शुक्रवार", etc.)
        weekdayNameToCalendarDay.entries
            .sortedByDescending { it.key.length }
            .firstOrNull { (name, _) ->
                Regex("(^|\\s)(?:this\\s+|next\\s+|on\\s+)?${Regex.escape(name)}(\\s|$)").containsMatchIn(lower)
            }?.let { (name, targetDow) ->
                matched.add(name)
                val cal = referenceCalendar.clone() as Calendar
                val currentDow = cal.get(Calendar.DAY_OF_WEEK)
                var delta = (targetDow - currentDow + 7) % 7
                if (delta == 0) delta = 7
                cal.add(Calendar.DAY_OF_MONTH, delta)
                return DateResolution(formatCalendar(cal), matched)
            }

        return DateResolution(defaultDateIso, emptyList())
    }

    private fun resolveTimeLabel(lower: String): TimeResolution {
        val matched = mutableListOf<String>()

        // Explicit Indic/English morning/evening period cues
        val isMorningCue = listOf("morning", "am", "a.m.", "सुबह", "प्रातः", "सकाळी", "সকাল", "காலை", "ఉదయం")
            .any { lower.contains(it) }
        val isAfternoonCue = listOf("afternoon", "noon", "दोपहर", "दुपारी", "দুপুর", "மதியம்", "మధ్యాహ్నం")
            .any { lower.contains(it) }
        val isEveningOrNightCue = listOf("evening", "night", "pm", "p.m.", "शाम", "रात", "संध्या", "संध्याकाळी", "रात्री", "বিকাল", "সন্ধ্যা", "রাত", "மாலை", "இரவு", "సాయంత్రం", "రాత్రి")
            .any { lower.contains(it) }

        // 1. Match explicit HH:MM AM/PM or Indic time expressions like "सुबह 7 बजे", "7:30 pm", "18:30"
        val explicitRegex = Regex(
            "(?:at\\s+|को\\s+|पर\\s+)?(\\d{1,2})(?:[:.](\\d{2}))?\\s*(a\\.?m\\.?|p\\.?m\\.?|o'clock|बजे|वाजता|টায়|টার|টা|மணிக்கு|மணி|గంటలకు|గంటలు)?",
            RegexOption.IGNORE_CASE
        )

        val candidates = explicitRegex.findAll(lower).toList()
        for (match in candidates) {
            val rawHour = match.groupValues[1].toIntOrNull() ?: continue
            val rawMinute = match.groupValues[2].toIntOrNull() ?: 0
            val suffix = match.groupValues[3].lowercase(Locale.ROOT)
            val hasExplicitTimeSuffix = suffix.isNotBlank() ||
                match.value.trim().startsWith("at ") ||
                match.groupValues[2].isNotBlank()
            if (!hasExplicitTimeSuffix) continue
            if (rawHour !in 0..23 || rawMinute !in 0..59) continue

            matched.add(match.value)

            var hour24 = rawHour
            when {
                suffix.startsWith("p") -> {
                    if (hour24 in 1..11) hour24 += 12
                }
                suffix.startsWith("a") -> {
                    if (hour24 == 12) hour24 = 0
                }
                hour24 in 1..11 && isEveningOrNightCue -> {
                    hour24 += 12
                }
                hour24 in 1..6 && isAfternoonCue -> {
                    hour24 += 12
                }
            }
            return TimeResolution(formatTime12Hour(hour24, rawMinute), matched)
        }

        // 2. Named period shortcuts
        return when {
            lower.contains("midnight") -> TimeResolution("12:00 AM", listOf("midnight"))
            lower.contains("noon") -> TimeResolution("12:00 PM", listOf("noon"))
            lower.contains("sunrise") -> TimeResolution("06:00 AM", listOf("sunrise"))
            lower.contains("sunset") -> TimeResolution("06:15 PM", listOf("sunset"))
            isMorningCue -> TimeResolution("08:00 AM", emptyList())
            isAfternoonCue -> TimeResolution("02:00 PM", emptyList())
            isEveningOrNightCue -> TimeResolution("06:30 PM", emptyList())
            else -> TimeResolution(null, emptyList())
        }
    }

    private fun inferCategory(lower: String): EventCategory = when {
        listOf("durga puja", "দুর্গাপূজা", "দুর্গা পূজা", "দুর্গাপুজো", "दुर्गा पूजा").any { lower.contains(it) } -> EventCategory.FESTIVAL
        vratKeywords.any { lower.contains(it) } -> EventCategory.VRAT
        festivalKeywords.any { lower.contains(it) } -> EventCategory.FESTIVAL
        familyKeywords.any { lower.contains(it) } -> EventCategory.FAMILY
        workKeywords.any { lower.contains(it) } -> EventCategory.WORK
        else -> EventCategory.PERSONAL
    }

    private fun resolveReminder(lower: String): ReminderResolution {
        val matched = mutableListOf<String>()
        if (lower.contains("no reminder") || lower.contains("without reminder") || lower.contains("don't remind")) {
            return ReminderResolution(enabled = false, leadDays = 0, matchedTokens = listOf("no reminder", "without reminder"))
        }
        Regex("(\\d{1,2})\\s*(?:days?|d|दिन)\\s*(?:before|prior|earlier|पहले|पहिले|আগে|முன்|ముందు)").find(lower)?.let { m ->
            val days = m.groupValues[1].toIntOrNull()?.coerceIn(0, 14) ?: 1
            matched.add(m.value)
            return ReminderResolution(enabled = true, leadDays = days, matchedTokens = matched)
        }
        if (lower.contains("same day") || lower.contains("on the day")) {
            return ReminderResolution(enabled = true, leadDays = 0, matchedTokens = listOf("same day", "on the day"))
        }
        return ReminderResolution(enabled = true, leadDays = 1, matchedTokens = emptyList())
    }

    private fun extractCleanTitle(
        original: String,
        matchedSpans: List<String>,
        category: EventCategory,
        languageCode: String
    ): String {
        var text = original
        // Strip leading command phrases
        val leadPrefixes = listOf(
            "remind me to", "remind me about", "remind me for", "remind me",
            "set a reminder for", "set reminder for", "create an event for",
            "create event for", "create event", "schedule an event for", "schedule",
            "add an event for", "add event for", "add event", "add a", "add",
            "create", "new event"
        )
        for (prefix in leadPrefixes) {
            val regex = Regex("^\\s*${Regex.escape(prefix)}\\b[:,]?\\s*", RegexOption.IGNORE_CASE)
            text = text.replace(regex, " ")
        }
        // Remove matched date/time tokens cleanly
        matchedSpans.filter { it.isNotBlank() }.sortedByDescending { it.length }.forEach { span ->
            text = text.replace(span, " ", ignoreCase = true)
        }

        // Remove common trailing/standalone voice connector words
        val fillerRegex = Regex(
            "\\b(on|at|for|to|remind|reminder|event|calendar|please|tomorrow|today|morning|evening|afternoon|night|tonight)\\b",
            RegexOption.IGNORE_CASE
        )
        text = text.replace(fillerRegex, " ")

        val indicFillers = listOf(
            "जोड़ें", "जोड़ो", "लगाएं", "याद दिलाएं", "इवेंट", "रिमाइंडर",
            "सुबह", "शाम", "रात", "दोपहर", "को", "पर", "बजे",
            "जोडा", "वाजता", "सकाळी", "संध्याकाळी",
            "যোগ করুন", "সকাল", "বিকাল", "রাত", "টায়",
            "சேர்", "காலை", "மாலை", "மணிக்கு",
            "జతచేయి", "ఉదయం", "సాయంత్రం", "గంటలకు"
        )
        for (filler in indicFillers) {
            text = text.replace(filler, " ")
        }

        val cleaned = text
            .replace(Regex("[,.;:!?]+$"), "")
            .replace(Regex("^[,.;:!?\\s]+"), "")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
            .take(120)

        return if (cleaned.length >= 2) {
            cleaned.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        } else {
            val fallbackLabel = category.label
            if (languageCode == "en") "Voice $fallbackLabel Event" else original.trim().take(60).ifBlank { fallbackLabel }
        }
    }

    private fun inferYearForMonthDay(monthOneBased: Int, day: Int, ref: Calendar): Int {
        val currentYear = ref.get(Calendar.YEAR)
        val currentMonth = ref.get(Calendar.MONTH) + 1
        val currentDay = ref.get(Calendar.DAY_OF_MONTH)
        return if (monthOneBased < currentMonth || (monthOneBased == currentMonth && day < currentDay)) {
            (currentYear + 1).coerceAtMost(2027)
        } else {
            currentYear.coerceIn(2025, 2027)
        }
    }

    private fun formatCalendarOffset(base: Calendar, offsetDays: Int): String {
        val cal = (base.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offsetDays) }
        return formatCalendar(cal)
    }

    private fun formatCalendar(cal: Calendar): String =
        "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )

    private fun formatTime12Hour(hour24: Int, minute: Int): String {
        val isPm = hour24 >= 12
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "%02d:%02d %s".format(hour12, minute, if (isPm) "PM" else "AM")
    }
}
