package com.example.data.panchang

import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangInfo
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import java.util.Calendar

data class WatchComplicationSnapshot(
    val generatedEpochMs: Long,
    val dateIso: String,
    val shortDateLabel: String,
    val tithiBadge: String,
    val pakshaAndMasa: String,
    val nakshatraName: String,
    val sunWindow: String,
    val activeChoghadiyaSlot: String,
    val activeChoghadiyaAuspicious: Boolean,
    val nextAuspiciousLabel: String,
    val nextMuhuratCountdown: String,
    val abhijitWindow: String,
    val rahuKaalWindow: String,
    val todayVratOrFestival: String?,
    val watchTileBody: String
)

/**
 * Pure-Kotlin generator producing Wear OS complication payloads, Watch Tile summaries,
 * and wearable-bridged Panchang alert content synced automatically with the active locale and time.
 */
object WatchPanchangCompanionEngine {

    fun buildLiveSnapshot(
        year: Int,
        monthOneBased: Int,
        day: Int,
        nowHour24: Int,
        nowMinute: Int,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en"),
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null,
        nowEpochMs: Long = System.currentTimeMillis()
    ): WatchComplicationSnapshot {
        val panchang: PanchangInfo = PanchangEngine.computeForDate(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude
        )
        val choghadiyaSlots = PanchangSuiteEngine.computeChoghadiyaTimeline(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            currentMinutesOfDay = nowHour24 * 60 + nowMinute
        )
        val currentSlot = choghadiyaSlots.firstOrNull { it.isCurrentActive }
            ?: choghadiyaSlots.firstOrNull()

        val nowTotalMinutes = nowHour24 * 60 + nowMinute
        val nextAuspiciousSlot = choghadiyaSlots.firstOrNull {
            !it.isCurrentActive && it.nature.isAuspicious && it.startIstMinutes > nowTotalMinutes
        } ?: choghadiyaSlots.firstOrNull { it.nature.isAuspicious }

        val diffMin = if (nextAuspiciousSlot != null) {
            val raw = nextAuspiciousSlot.startIstMinutes - nowTotalMinutes
            if (raw >= 0) raw else raw + 1440
        } else {
            60
        }
        val countdownStr = if (diffMin >= 60) {
            "in ${diffMin / 60}h ${diffMin % 60}m"
        } else {
            "in ${diffMin}m"
        }

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val dowShort = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "Sun"
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            else -> "Sat"
        }
        val dateIso = "%04d-%02d-%02d".format(year, monthOneBased, day)
        val holidaysToday = HolidayDatabase.holidaysForDate(year, monthOneBased, day, state)
        val todayHighlight = holidaysToday.firstOrNull()?.localizedTitle(language.code)
            ?: when (panchang.tithiIndex) {
                10, 25 -> "Ekadashi Vrat Today"
                12, 27 -> "Pradosh Vrat Today"
                14 -> "Purnima Today"
                29 -> "Amavasya Today"
                else -> null
            }

        val chogText = if (currentSlot != null) {
            "${currentSlot.name} (${currentSlot.nature.label.substringBefore(" ")}) · ${currentSlot.horaPlanet}"
        } else {
            "Abhijit ${panchang.abhijitMuhurat}"
        }

        val tileBody = buildString {
            append("${panchang.tithiName} (${panchang.pakshaName}) · ${panchang.nakshatraName}")
            append("\n☀️ ${panchang.sunriseTime} – 🌇 ${panchang.sunsetTime}")
            append("\n✨ Abhijit: ${panchang.abhijitMuhurat} | ⚠️ Rahu: ${panchang.rahuKaal}")
            if (todayHighlight != null) {
                append("\n🎉 $todayHighlight")
            }
        }

        return WatchComplicationSnapshot(
            generatedEpochMs = nowEpochMs,
            dateIso = dateIso,
            shortDateLabel = "$dowShort %02d/%02d".format(day, monthOneBased),
            tithiBadge = "${panchang.tithiName} #${panchang.tithiNumber}",
            pakshaAndMasa = "${panchang.hinduMasaName} · ${panchang.pakshaName}",
            nakshatraName = "${panchang.nakshatraName} (Pada ${panchang.nakshatraPada})",
            sunWindow = "☀️ ${panchang.sunriseTime} · 🌇 ${panchang.sunsetTime}",
            activeChoghadiyaSlot = chogText,
            activeChoghadiyaAuspicious = currentSlot?.nature?.isAuspicious ?: true,
            nextAuspiciousLabel = nextAuspiciousSlot?.let {
                "${it.name} (${it.timeWindowLabel})"
            } ?: "Abhijit ${panchang.abhijitMuhurat}",
            nextMuhuratCountdown = countdownStr,
            abhijitWindow = panchang.abhijitMuhurat,
            rahuKaalWindow = panchang.rahuKaal,
            todayVratOrFestival = todayHighlight,
            watchTileBody = tileBody
        )
    }
}
