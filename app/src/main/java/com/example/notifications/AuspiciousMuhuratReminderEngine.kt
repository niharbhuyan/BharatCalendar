package com.example.notifications

import com.example.data.holidays.AuspiciousDateCategory
import com.example.data.holidays.AuspiciousDatesDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangTimingKind
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.ShubhMuhurtaCalculatorEngine
import com.example.localization.IndianLanguageRegistry
import java.util.Calendar
import kotlin.math.roundToInt

enum class MuhuratReminderType(val label: String) {
    DAILY_WINDOW("Daily Shubh Window"),
    AUSPICIOUS_DATE("Auspicious Vedic Date"),
    CEREMONY_MUHURAT("Shubh Ceremony Muhurat")
}

data class UpcomingMuhuratReminder(
    val id: String,
    val type: MuhuratReminderType,
    val title: String,
    val subtitle: String,
    val dateIso: String,
    val daysUntil: Int,
    val timeWindow: String,
    val tithiAndNakshatra: String,
    val guidance: String,
    val ceremony: MuhuratCeremony? = null,
    val priorityScore: Int = 75
)

/**
 * Computes upcoming local auspicious Muhurat reminders by combining:
 * 1) Today's intraday Abhijit Muhurat & Amrit Kaal timings (location-anchored),
 * 2) Upcoming traditional auspicious Vedic dates (Ekadashi, Purnima, Pradosh, Sankranti,
 *    Guru/Ravi Pushya Siddha Yoga, Akshaya Tritiya, etc.), and
 * 3) Upcoming high-grade Shubh ceremony Muhurats (Vivah, Griha Pravesh, Business Launch, etc.).
 */
object AuspiciousMuhuratReminderEngine {

    val DEFAULT_ALERT_CEREMONIES: Set<MuhuratCeremony> = setOf(
        MuhuratCeremony.VIVAH,
        MuhuratCeremony.GRIHA_PRAVESH,
        MuhuratCeremony.BUSINESS_LAUNCH
    )

    fun findUpcomingAuspiciousMuhurats(
        fromCalendar: Calendar = Calendar.getInstance(),
        withinDays: Int = 3,
        languageCode: String = "en",
        state: IndianState = IndianState.ALL_INDIA,
        useNativeNumerals: Boolean = false,
        latitude: Double? = null,
        longitude: Double? = null,
        locality: String? = null,
        includeDailyWindows: Boolean = true,
        selectedCeremonies: Set<MuhuratCeremony> = DEFAULT_ALERT_CEREMONIES,
        maxResults: Int = 8
    ): List<UpcomingMuhuratReminder> {
        val safeDays = withinDays.coerceIn(0, 60)
        val language = IndianLanguageRegistry.byCode(languageCode)
        val year = fromCalendar.get(Calendar.YEAR)
        val month = fromCalendar.get(Calendar.MONTH) + 1
        val day = fromCalendar.get(Calendar.DAY_OF_MONTH)
        val resolvedLocation = locality?.takeIf { it.isNotBlank() }?.let {
            "$it, ${state.displayName}"
        } ?: state.displayName

        val todayMidnight = (fromCalendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val results = mutableListOf<UpcomingMuhuratReminder>()

        // 1. Today's daily auspicious windows (Abhijit Muhurat & Amrit Kaal)
        if (includeDailyWindows) {
            val todayPanchang = PanchangEngine.computeForDate(
                year = year,
                monthOneBased = month,
                day = day,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude,
                locationLabel = resolvedLocation,
                isGpsLocation = latitude != null && longitude != null
            )
            val tithiNak = "${todayPanchang.pakshaName} ${todayPanchang.tithiName} · ${todayPanchang.nakshatraName}"
            val abhijitTitle = TraditionalPanchangLocalization.timingTitle(
                code = language.code,
                kind = PanchangTimingKind.ABHIJIT_MUHURAT
            )
            val amritTitle = TraditionalPanchangLocalization.timingTitle(
                code = language.code,
                kind = PanchangTimingKind.AMRIT_KAAL
            )
            val abhijitWindow = language.formatDigitsInText(todayPanchang.abhijitMuhurat, useNativeNumerals)
            val amritWindow = language.formatDigitsInText(todayPanchang.amritKaal, useNativeNumerals)
            val rahuWindow = language.formatDigitsInText(todayPanchang.rahuKaal, useNativeNumerals)

            if (todayPanchang.abhijitMuhurat.isNotBlank()) {
                results.add(
                    UpcomingMuhuratReminder(
                        id = "daily_abhijit_${todayPanchang.dateIso}",
                        type = MuhuratReminderType.DAILY_WINDOW,
                        title = abhijitTitle,
                        subtitle = resolvedLocation,
                        dateIso = todayPanchang.dateIso,
                        daysUntil = 0,
                        timeWindow = abhijitWindow,
                        tithiAndNakshatra = tithiNak,
                        guidance = "Midday Shubh window for starting key tasks & prayers. Avoid Rahu Kaal ($rahuWindow).",
                        priorityScore = 82
                    )
                )
            }
            if (todayPanchang.amritKaal.isNotBlank()) {
                results.add(
                    UpcomingMuhuratReminder(
                        id = "daily_amrit_${todayPanchang.dateIso}",
                        type = MuhuratReminderType.DAILY_WINDOW,
                        title = amritTitle,
                        subtitle = resolvedLocation,
                        dateIso = todayPanchang.dateIso,
                        daysUntil = 0,
                        timeWindow = amritWindow,
                        tithiAndNakshatra = tithiNak,
                        guidance = "Nectar auspicious window for sankalp, puja, travel & new initiatives.",
                        priorityScore = 80
                    )
                )
            }
        }

        // 2. Upcoming traditional auspicious dates (Ekadashi, Purnima, Pradosh, Sankranti, Siddha Yogas)
        val endCal = (todayMidnight.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, safeDays) }
        val yearsToInspect = (year..endCal.get(Calendar.YEAR)).toSet()
        val auspiciousDates = yearsToInspect.flatMap { y ->
            AuspiciousDatesDatabase.auspiciousDatesForYear(y, language.code)
        }

        for (record in auspiciousDates) {
            // Focus reminders on high-value auspicious dates (skip Amavasya unless specifically needed)
            if (record.category == AuspiciousDateCategory.AMAVASYA) continue
            val daysUntil = daysBetween(todayMidnight, record.year, record.month, record.day)
            if (daysUntil !in 0..safeDays) continue

            val dayPanchang = PanchangEngine.computeForDate(
                year = record.year,
                monthOneBased = record.month,
                day = record.day,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude,
                locationLabel = resolvedLocation
            )
            val abhijitFormatted = language.formatDigitsInText(dayPanchang.abhijitMuhurat, useNativeNumerals)
            results.add(
                UpcomingMuhuratReminder(
                    id = "auspicious_${record.id}",
                    type = MuhuratReminderType.AUSPICIOUS_DATE,
                    title = record.localizedName,
                    subtitle = record.category.localizedLabel(language.code),
                    dateIso = record.dateIso(),
                    daysUntil = daysUntil,
                    timeWindow = abhijitFormatted,
                    tithiAndNakshatra = "${record.tithiSummary} · ${record.nakshatraSummary}",
                    guidance = record.auspiciousFor,
                    priorityScore = if (record.isGoldenSiddhaDay) 96 else 88
                )
            )
        }

        // 3. Upcoming high-grade Shubh Ceremony Muhurats (Vivah, Griha Pravesh, Business Launch, etc.)
        if (selectedCeremonies.isNotEmpty() && safeDays >= 0) {
            val scanSpan = safeDays.coerceAtLeast(7)
            for (ceremony in selectedCeremonies) {
                val calculated = ShubhMuhurtaCalculatorEngine.calculateMuhurats(
                    startYear = year,
                    startMonth = month,
                    startDay = day,
                    ceremony = ceremony,
                    language = language,
                    state = state,
                    latitude = latitude,
                    longitude = longitude,
                    locationLabel = resolvedLocation,
                    daysToScan = scanSpan,
                    minScoreThreshold = 70,
                    maxResults = 4
                )
                for (match in calculated) {
                    val daysUntil = daysBetween(todayMidnight, match.year, match.month, match.day)
                    if (daysUntil !in 0..safeDays) continue
                    val bestSlot = match.auspiciousSlots.firstOrNull()?.timeRangeLabel ?: match.abhijitWindow
                    val formattedWindow = language.formatDigitsInText(bestSlot, useNativeNumerals)
                    val localizedCeremonyTitle = if (language.code in setOf("hi", "mr", "ne", "sa", "mai", "kok", "doi")) {
                        "${ceremony.nativeHindiLabel} (${match.grade.label})"
                    } else {
                        "${ceremony.title} · ${match.grade.label}"
                    }
                    results.add(
                        UpcomingMuhuratReminder(
                            id = "ceremony_${ceremony.id}_${match.dateIso}",
                            type = MuhuratReminderType.CEREMONY_MUHURAT,
                            title = localizedCeremonyTitle,
                            subtitle = "${match.grade.label} (${match.score}/100)",
                            dateIso = match.dateIso,
                            daysUntil = daysUntil,
                            timeWindow = formattedWindow,
                            tithiAndNakshatra = "${match.tithiSummary} · ${match.nakshatraSummary}",
                            guidance = match.ceremonyGuidance,
                            ceremony = ceremony,
                            priorityScore = match.score
                        )
                    )
                }
            }
        }

        return results
            .distinctBy { it.id }
            .sortedWith(
                compareBy<UpcomingMuhuratReminder> { it.daysUntil }
                    .thenByDescending { it.priorityScore }
                    .thenBy { it.type.ordinal }
            )
            .take(maxResults.coerceAtLeast(1))
    }

    private fun daysBetween(todayMidnight: Calendar, year: Int, monthOneBased: Int, day: Int): Int {
        val target = Calendar.getInstance().apply {
            set(year, monthOneBased - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return ((target.timeInMillis - todayMidnight.timeInMillis).toDouble() / 86_400_000.0).roundToInt()
    }
}
