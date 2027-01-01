package com.example.widget

import android.content.Context
import com.example.data.holidays.AuspiciousDatesDatabase
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangTimingKind
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.data.local.GuestCalendarStore
import com.example.data.panchang.ChoghadiyaHoraEngine
import com.example.data.panchang.PanchakBhadraGandmoolEngine
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalizationFramework
import java.util.Calendar
import kotlin.math.roundToInt

/**
 * Immutable snapshot of today's key Panchang details rendered on the home screen widget
 * and in-app widget preview, including live Hora, Panchak/Bhadra caution dot, and Rahu/Day progress.
 */
data class PanchangWidgetSnapshot(
    val dateIso: String,
    val title: String,
    val masaLabel: String,
    val dateAndLocationLine: String,
    val tithiLabel: String,
    val tithiValue: String,
    val pakshaValue: String,
    val nakshatraLabel: String,
    val nakshatraValue: String,
    val sunTimesLine: String,
    val yogaKaranaLine: String,
    val todayFestivalLine: String?,
    val abhijitMuhuratLine: String = "",
    val rahuKaalLine: String = "",
    val upcomingBannerLine: String? = null,
    val isFestivalToday: Boolean = false,
    val sunriseLine: String = "",
    val sunsetLine: String = "",
    val moonPhaseLine: String = "",
    val horaBadgeText: String = "",
    val panchakBhadraBadgeText: String = "",
    val isCautionActive: Boolean = false,
    val liveProgressPercent: Int = 50,
    val liveProgressLabel: String = ""
)

object PanchangWidgetData {

    fun buildSnapshotFromStore(
        context: Context,
        calendar: Calendar = Calendar.getInstance()
    ): PanchangWidgetSnapshot {
        val store = GuestCalendarStore(context)
        val anchor = store.getSavedLocationAnchor()
        val nowMinIst = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        return buildSnapshotFor(
            year = calendar.get(Calendar.YEAR),
            monthOneBased = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH),
            dayOfWeekIndex = calendar.get(Calendar.DAY_OF_WEEK) - 1, // 0=Sunday..6=Saturday
            languageCode = store.getLanguageCode(),
            stateCode = store.getStateCode(),
            useNativeNumerals = store.getUseNativeNumerals(),
            latitude = anchor?.latitude,
            longitude = anchor?.longitude,
            locality = anchor?.locality,
            isGpsLocation = anchor != null,
            nowMinutesFromMidnight = nowMinIst
        )
    }

    fun buildSnapshotFor(
        year: Int,
        monthOneBased: Int,
        day: Int,
        dayOfWeekIndex: Int,
        languageCode: String,
        stateCode: String,
        useNativeNumerals: Boolean,
        latitude: Double? = null,
        longitude: Double? = null,
        locality: String? = null,
        isGpsLocation: Boolean = false,
        nowMinutesFromMidnight: Int = 9 * 60 + 30
    ): PanchangWidgetSnapshot {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val strings = LocalizationFramework.stringsFor(language.code)
        val state = IndianState.fromCode(stateCode)

        val resolvedLocation = locality?.takeIf { it.isNotBlank() }?.let {
            "$it, ${state.displayName}"
        } ?: state.displayName

        val panchang = PanchangEngine.computeForDate(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = resolvedLocation,
            isGpsLocation = isGpsLocation
        )

        val horaReport = ChoghadiyaHoraEngine.computeDayReport(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = resolvedLocation,
            language = language,
            nowMinutesFromMidnight = nowMinutesFromMidnight,
            isTodayDate = true
        )
        val activeChog = horaReport.activeChoghadiya ?: horaReport.dayChoghadiyas.firstOrNull()
        val activeHora = horaReport.activeHora ?: horaReport.dayHoras.firstOrNull()
        val horaBadge = if (activeHora != null && activeChog != null) {
            "🕒 ${activeHora.planet.sanskritName} Hora · ${activeChog.name}"
        } else {
            ""
        }

        val cautionReport = PanchakBhadraGandmoolEngine.computeReport(
            startYear = year,
            startMonthOneBased = monthOneBased,
            startDay = day,
            daysToScan = 7,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude
        )
        val isCaution = cautionReport.todayPanchak != null ||
            cautionReport.todayBhadra != null ||
            cautionReport.todayGandmool != null
        val cautionBadge = when {
            cautionReport.todayBhadra?.isPrithviLoka == true -> "⚠ Prithvi Bhadra"
            cautionReport.todayPanchak != null -> "⚠ ${cautionReport.todayPanchak.panchakType}"
            cautionReport.todayBhadra != null -> "⚠ Bhadra (${cautionReport.todayBhadra.bhadraEndIst})"
            cautionReport.todayGandmool != null -> "⚠ Gandmool (${cautionReport.todayGandmool.nakshatraName})"
            else -> "✨ Panchak/Bhadra Clear"
        }

        val rahuWindow = parseRangeMinutes(panchang.rahuKaal)
        val (progressPct, progressLabel) = when {
            rahuWindow != null && nowMinutesFromMidnight in rahuWindow.first..rahuWindow.second -> {
                val span = (rahuWindow.second - rahuWindow.first).coerceAtLeast(1)
                val pct = (((nowMinutesFromMidnight - rahuWindow.first).toFloat() / span) * 100f)
                    .roundToInt().coerceIn(2, 100)
                pct to language.formatDigitsInText("Rahu Live $pct%", useNativeNumerals)
            }
            activeChog != null -> {
                val pct = (activeChog.activeProgressFraction * 100f).roundToInt().coerceIn(5, 100)
                pct to language.formatDigitsInText("${activeChog.name} ${activeChog.remainingMinutes}m left", useNativeNumerals)
            }
            else -> panchang.tithiProgressPercent.coerceIn(5, 100) to language.formatDigitsInText(
                "Tithi ${panchang.tithiProgressPercent}%",
                useNativeNumerals
            )
        }

        val dayName = language.weekdaysShort.getOrElse(dayOfWeekIndex.coerceIn(0, 6)) { "" }
        val monthName = language.months.getOrElse((monthOneBased - 1).coerceIn(0, 11)) { "" }
        val formattedDay = language.formatNumber(day, useNativeNumerals)
        val formattedYear = language.formatNumber(year, useNativeNumerals)
        val formattedDate = if (dayName.isNotBlank()) {
            "$dayName, $formattedDay $monthName $formattedYear"
        } else {
            "$formattedDay $monthName $formattedYear"
        }

        val todayFestivals = HolidayDatabase.holidaysForDate(year, monthOneBased, day, state)
        val festivalLine = if (todayFestivals.isNotEmpty()) {
            todayFestivals.joinToString(" · ") { it.localizedTitle(language.code) }
        } else {
            null
        }

        val todayAuspicious = AuspiciousDatesDatabase.auspiciousDatesForDay(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            languageCode = language.code
        )

        val upcomingBanner = when {
            festivalLine != null -> "🪔 $festivalLine"
            todayAuspicious.isNotEmpty() -> {
                val top = todayAuspicious.first()
                "✨ ${top.localizedName}"
            }
            else -> {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, monthOneBased - 1)
                    set(Calendar.DAY_OF_MONTH, day)
                    set(Calendar.HOUR_OF_DAY, 6)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val nextFest = HolidayDatabase.upcomingHolidaysWithinDays(
                    fromCalendar = cal,
                    withinDays = 14,
                    state = state
                ).firstOrNull { it.daysUntil > 0 }
                if (nextFest != null) {
                    val countdown = I18nFormatter.formatRelativeDays(
                        daysUntil = nextFest.daysUntil,
                        language = language,
                        useNativeNumerals = useNativeNumerals
                    )
                    "🔔 ${nextFest.holiday.localizedTitle(language.code)} · $countdown"
                } else {
                    null
                }
            }
        }

        val abhijitLabel = TraditionalPanchangLocalization.timingTitle(
            code = language.code,
            kind = PanchangTimingKind.ABHIJIT_MUHURAT
        )
        val rahuLabel = TraditionalPanchangLocalization.timingTitle(
            code = language.code,
            kind = PanchangTimingKind.RAHU_KAAL
        )
        val formattedSunriseLine = language.formatDigitsInText(
            "☀ ${strings.sunriseLabel}: ${panchang.sunriseTime}",
            useNativeNumerals
        )
        val formattedSunsetLine = language.formatDigitsInText(
            "🌇 ${strings.sunsetLabel}: ${panchang.sunsetTime}",
            useNativeNumerals
        )
        val formattedMoonPhaseLine = if (panchang.moonPhaseName.isNotBlank()) {
            language.formatDigitsInText(
                "☾ ${panchang.moonPhaseName} · ${panchang.moonIlluminationPercent}%",
                useNativeNumerals
            )
        } else {
            ""
        }
        val formattedSunTimes = language.formatDigitsInText(
            "${panchang.sunriseTime} – ${panchang.sunsetTime}",
            useNativeNumerals
        )
        val formattedAbhijit = language.formatDigitsInText(
            "✨ $abhijitLabel: ${panchang.abhijitMuhurat}",
            useNativeNumerals
        )
        val formattedRahu = language.formatDigitsInText(
            "⚠ $rahuLabel: ${panchang.rahuKaal}",
            useNativeNumerals
        )

        return PanchangWidgetSnapshot(
            dateIso = panchang.dateIso,
            title = strings.panchangTitle,
            masaLabel = panchang.hinduMasaName,
            dateAndLocationLine = "$formattedDate · ${panchang.locationLabel}",
            tithiLabel = strings.tithiLabel,
            tithiValue = panchang.tithiName,
            pakshaValue = panchang.pakshaName,
            nakshatraLabel = strings.nakshatraLabel,
            nakshatraValue = panchang.nakshatraName,
            sunTimesLine = formattedSunTimes,
            yogaKaranaLine = "${strings.yogaLabel}: ${panchang.yogaName} · ${strings.karanaLabel}: ${panchang.karanaName}",
            todayFestivalLine = festivalLine,
            abhijitMuhuratLine = formattedAbhijit,
            rahuKaalLine = formattedRahu,
            upcomingBannerLine = upcomingBanner,
            isFestivalToday = festivalLine != null,
            sunriseLine = formattedSunriseLine,
            sunsetLine = formattedSunsetLine,
            moonPhaseLine = formattedMoonPhaseLine,
            horaBadgeText = horaBadge,
            panchakBhadraBadgeText = cautionBadge,
            isCautionActive = isCaution,
            liveProgressPercent = progressPct,
            liveProgressLabel = progressLabel
        )
    }

    private fun parseRangeMinutes(rangeLabel: String): Pair<Int, Int>? {
        val matches = Regex("(\\d{1,2}):(\\d{2})\\s*(AM|PM)?", RegexOption.IGNORE_CASE)
            .findAll(rangeLabel)
            .toList()
        if (matches.size < 2) return null
        fun toMin(m: MatchResult): Int {
            val hRaw = m.groupValues[1].toIntOrNull() ?: 0
            val min = m.groupValues[2].toIntOrNull() ?: 0
            val mer = m.groupValues[3].uppercase()
            val h24 = when {
                mer == "PM" && hRaw < 12 -> hRaw + 12
                mer == "AM" && hRaw == 12 -> 0
                else -> hRaw
            }
            return h24 * 60 + min
        }
        return toMin(matches[0]) to toMin(matches[1])
    }
}
