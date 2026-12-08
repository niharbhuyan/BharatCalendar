package com.example.ui.theme

import com.example.data.holidays.PanchangInfo
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class VedicDayPhase(
    val sanskritTitle: String,
    val englishSubtitle: String,
    val isNightSky: Boolean
) {
    BRAHMA_MUHURTA("Brahma Muhurta", "Sacred Pre-Dawn Stillness", true),
    PRATAH_DAWN("Pratah Sandhya", "Golden Sunrise Horizon", false),
    PURVAHNA_MORNING("Purvahna", "Radiant Morning", false),
    MADHYAHNA_MIDDAY("Madhyahna", "Solar Zenith · Peak Clarity", false),
    SANDHYA_DUSK("Sayahna Sandhya", "Twilight Aarti Hour", true),
    RATRI_NIGHT("Ratri · Chandra Kaal", "Starlit Lunar Sky", true)
}

data class CelestialLiveSnapshot(
    val phase: VedicDayPhase,
    val istMinuteOfDay: Int,
    val formattedIstClock: String,
    val sunriseMinute: Int,
    val sunsetMinute: Int,
    val celestialArcProgress: Float, // 0f..1f across active sky (Sun by day, Moon by night)
    val isDaylight: Boolean,
    val isAbhijitActiveNow: Boolean,
    val isRahuKaalActiveNow: Boolean,
    val liveMuhuratPill: String,
    val nextTransitionLabel: String
)

/**
 * Pure JVM astronomical UI atmosphere engine that computes live Vedic time-of-day phases,
 * real-time Sun/Moon sky arc progress between local sunrise and sunset, live Abhijit/Rahu Kaal
 * status, and countdown labels for automatic, zero-touch UI & theme updates.
 */
object CelestialAtmosphereEngine {

    private val IST_TZ: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    fun currentIstMinuteOfDay(): Int {
        val cal = Calendar.getInstance(IST_TZ)
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun computeLiveSnapshot(
        panchang: PanchangInfo,
        istMinuteOfDay: Int = currentIstMinuteOfDay()
    ): CelestialLiveSnapshot {
        val safeMin = istMinuteOfDay.coerceIn(0, 1439)
        val sunriseMin = parseClockMinutes(panchang.sunriseTime, fallback = 6 * 60 + 15)
        val sunsetMin = parseClockMinutes(panchang.sunsetTime, fallback = 18 * 60 + 5)
            .coerceAtLeast(sunriseMin + 360)

        val isDaylight = safeMin in sunriseMin..sunsetMin
        val phase = when {
            safeMin in (sunriseMin - 96).coerceAtLeast(0) until sunriseMin -> VedicDayPhase.BRAHMA_MUHURTA
            safeMin in sunriseMin until (sunriseMin + 105) -> VedicDayPhase.PRATAH_DAWN
            safeMin in (sunriseMin + 105) until (sunriseMin + (sunsetMin - sunriseMin) * 45 / 100) -> VedicDayPhase.PURVAHNA_MORNING
            safeMin in (sunriseMin + (sunsetMin - sunriseMin) * 45 / 100) until (sunsetMin - 65) -> VedicDayPhase.MADHYAHNA_MIDDAY
            safeMin in (sunsetMin - 65)..(sunsetMin + 45) -> VedicDayPhase.SANDHYA_DUSK
            else -> VedicDayPhase.RATRI_NIGHT
        }

        val arcProgress = if (isDaylight) {
            ((safeMin - sunriseMin).toFloat() / (sunsetMin - sunriseMin).coerceAtLeast(1).toFloat())
                .coerceIn(0f, 1f)
        } else {
            val nightSpan = (1440 - sunsetMin + sunriseMin).coerceAtLeast(1)
            val elapsedNight = if (safeMin > sunsetMin) safeMin - sunsetMin else (1440 - sunsetMin) + safeMin
            (elapsedNight.toFloat() / nightSpan.toFloat()).coerceIn(0f, 1f)
        }

        val abhijitRange = parseTimeRangeMinutes(panchang.abhijitMuhurat)
        val rahuRange = parseTimeRangeMinutes(panchang.rahuKaal)
        val isAbhijitNow = abhijitRange != null && safeMin in abhijitRange.first..abhijitRange.second
        val isRahuNow = rahuRange != null && safeMin in rahuRange.first..rahuRange.second

        val liveMuhuratPill = when {
            isAbhijitNow -> "Abhijit Muhurat Live"
            isRahuNow -> "Rahu Kaal Active"
            phase == VedicDayPhase.BRAHMA_MUHURTA -> "Brahma Muhurta"
            phase == VedicDayPhase.SANDHYA_DUSK -> "Sandhya Aarti"
            isDaylight -> "Shubh Daylight"
            else -> "Lunar Transit"
        }

        val nextTransitionLabel = when {
            isAbhijitNow ->
                "Abhijit ends in ${formatDuration(abhijitRange.second - safeMin)}"
            isRahuNow ->
                "Rahu Kaal clears in ${formatDuration(rahuRange.second - safeMin)}"
            safeMin < sunriseMin ->
                "Sunrise in ${formatDuration(sunriseMin - safeMin)}"
            abhijitRange != null && safeMin < abhijitRange.first ->
                "Abhijit in ${formatDuration(abhijitRange.first - safeMin)}"
            safeMin < sunsetMin ->
                "Sunset in ${formatDuration(sunsetMin - safeMin)}"
            else ->
                "Next day rollover in ${formatDuration(1440 - safeMin)}"
        }

        return CelestialLiveSnapshot(
            phase = phase,
            istMinuteOfDay = safeMin,
            formattedIstClock = format12HourClock(safeMin),
            sunriseMinute = sunriseMin,
            sunsetMinute = sunsetMin,
            celestialArcProgress = arcProgress,
            isDaylight = isDaylight,
            isAbhijitActiveNow = isAbhijitNow,
            isRahuKaalActiveNow = isRahuNow,
            liveMuhuratPill = liveMuhuratPill,
            nextTransitionLabel = nextTransitionLabel
        )
    }

    fun parseTimeRangeMinutes(rangeLabel: String): Pair<Int, Int>? {
        val parts = rangeLabel.split("–", "-", "to").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.size < 2) return null
        val start = parseClockMinutes(parts[0], fallback = -1)
        val end = parseClockMinutes(parts[1], fallback = -1)
        if (start < 0 || end < 0 || end < start) return null
        return start to end
    }

    fun parseClockMinutes(clockText: String, fallback: Int): Int {
        val regex = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)?""", RegexOption.IGNORE_CASE)
        val match = regex.find(clockText) ?: return fallback
        val rawHour = match.groupValues[1].toIntOrNull() ?: return fallback
        val minute = match.groupValues[2].toIntOrNull() ?: return fallback
        val amPm = match.groupValues[3].uppercase(Locale.US)
        val hour24 = when (amPm) {
            "AM" -> if (rawHour == 12) 0 else rawHour
            "PM" -> if (rawHour == 12) 12 else rawHour + 12
            else -> rawHour
        }
        return (hour24.coerceIn(0, 23) * 60 + minute.coerceIn(0, 59)).coerceIn(0, 1439)
    }

    fun formatDuration(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(1)
        val hrs = safe / 60
        val mins = safe % 60
        return when {
            hrs > 0 && mins > 0 -> "${hrs}h ${mins}m"
            hrs > 0 -> "${hrs}h"
            else -> "${mins}m"
        }
    }

    fun format12HourClock(minuteOfDay: Int): String {
        val safe = minuteOfDay.coerceIn(0, 1439)
        val h24 = safe / 60
        val m = safe % 60
        val period = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%02d:%02d %s IST", h12, m, period)
    }
}
