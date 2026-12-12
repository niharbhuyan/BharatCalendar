package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

enum class VratCategory(
    val id: String,
    val title: String,
    val fastingRulesSummary: String,
    val sattvicAaharaHint: String,
    val ritualSteps: List<String>
) {
    EKADASHI(
        id = "ekadashi",
        title = "Ekadashi Vrat",
        fastingRulesSummary = "Avoid grains, rice, and pulses from sunrise till Dwadashi Parana window next morning.",
        sattvicAaharaHint = "Phalahar: fruits, roasted makhana, sabudana khichdi, milk, rock salt (Sendha Namak).",
        ritualSteps = listOf(
            "Morning Sankalp & Tulsi Jal offering before sunrise",
            "Vishnu Sahasranama or 'Om Namo Bhagavate Vasudevaya' Japa (108x)",
            "Evening Lamp (Diya) & Ekadashi Vrat Katha reading",
            "Break fast with Tulsi water during Dwadashi Parana Muhurat"
        )
    ),
    PRADOSH(
        id = "pradosh",
        title = "Pradosh Vrat",
        fastingRulesSummary = "Observe fast till sunset Trayodashi Pradosh Kaal; worship Lord Shiva & Parvati.",
        sattvicAaharaHint = "Fruits, milk, herbal tea during day; light sattvic meal after Pradosh Puja.",
        ritualSteps = listOf(
            "Sankalp at dawn with clean white/light attire",
            "Sandhya (Sunset) Shiva Abhishek with Belpatra & panchamrit",
            "Pradosh Vrat Katha & Maha Mrityunjaya Mantra",
            "Parana after sunset Pradosh Kaal Aarti"
        )
    ),
    SANKASHTI_CHATURTHI(
        id = "sankashti",
        title = "Sankashti Chaturthi",
        fastingRulesSummary = "Fast from morning until Chandrodaya (Moonrise) Arghya offering to Lord Ganesha.",
        sattvicAaharaHint = "Fruits, til-gul ladoo/modak prasad, peanuts, root vegetables after Chandra Darshan.",
        ritualSteps = listOf(
            "Morning Ganapati Atharvashirsha & Durva grass offering",
            "Avoid grains till Moonrise in evening",
            "Offer milk-water Arghya upon seeing Moonrise",
            "Consume Modak/Til Prasad after Puja"
        )
    ),
    PURNIMA(
        id = "purnima",
        title = "Purnima Vrat",
        fastingRulesSummary = "Full Moon sacred fast for Satyanarayan Katha, charity, and evening Chandra Arghya.",
        sattvicAaharaHint = "Fruits, panchamrit, sheera/suji prasad & dairy; sattvic vegetarian dinner after Moonrise.",
        ritualSteps = listOf(
            "Morning holy bath (Snan) & charity/Daan",
            "Satyanarayan Puja / Gayatri mantra contemplation",
            "Evening Moonrise Arghya & deep-daan",
            "Parana with Satyanarayan Prasad"
        )
    ),
    AMAVASYA(
        id = "amavasya",
        title = "Amavasya Tarpan",
        fastingRulesSummary = "New Moon ancestral remembrance (Pitru Tarpan), sesame-water offering, and sattvic restraint.",
        sattvicAaharaHint = "Simple sattvic meal after noon Tarpan & cow/bird feeding.",
        ritualSteps = listOf(
            "Morning sesame-water Pitru Tarpan facing South",
            "Light Peepal tree mustard-oil diya",
            "Daan of food/grains to needy & birds",
            "Conclude silent evening prayer"
        )
    ),
    KARWA_CHAUTH(
        id = "karwa_chauth",
        title = "Karwa Chauth Vrat",
        fastingRulesSummary = "Nirjala dawn-to-moonrise fast beginning with pre-dawn Sargi and concluding at Moonrise.",
        sattvicAaharaHint = "Pre-sunrise Sargi (feni, dry fruits, milk); break fast after Chandra Arghya.",
        ritualSteps = listOf(
            "Pre-dawn Sargi before Brahma Muhurta ends",
            "Evening Karwa Mata Katha & Thali exchange",
            "Chandra Darshan through sieve & Arghya",
            "Sip water & prasad upon breaking fast"
        )
    ),
    NAVRATRI(
        id = "navratri",
        title = "Navratri / Devi Vrat",
        fastingRulesSummary = "Nine-night Shakti worship with sattvic Phalahar, Durga Saptashati, and Kanya Pujan.",
        sattvicAaharaHint = "Kuttu/Singhara flour, samak rice, fruits, curd, sendha namak without onion/garlic.",
        ritualSteps = listOf(
            "Kalash Sthapana & Akhand Jyot maintenance",
            "Daily Devi Kavach / Durga Chalisa path",
            "Evening Aarti & Bhog offering",
            "Kanya Pujan & Parana on Ashtami/Navami/Dashami"
        )
    )
}

enum class VratLiveStatus(val badgeText: String) {
    PARANA_WINDOW_OPEN("Parana Open Now"),
    ACTIVE_FAST_TODAY("Fast Active Today"),
    UPCOMING_SOON("Upcoming Soon"),
    SCHEDULED("Scheduled")
}

data class TrackedVratWindow(
    val id: String,
    val trackerKey: String,
    val category: VratCategory,
    val title: String,
    val dateIso: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val pakshaAndMasa: String,
    val fastStartMillis: Long,
    val paranaOrMoonriseMillis: Long,
    val paranaWindowEndMillis: Long,
    val paranaWindowLabel: String,
    val sunriseLabel: String,
    val moonriseOrSunsetLabel: String,
    val countdownTitle: String,
    val remainingMillis: Long,
    val formattedCountdown: String,
    val liveStatus: VratLiveStatus,
    val daysFromToday: Int
)

/**
 * Pure-Kotlin Vrat & Parana Countdown engine scanning daily Panchang timings, computing
 * fast-breaking windows (Dwadashi Parana after sunrise for Ekadashi, Pradosh Sunset for Trayodashi,
 * Chandra Udaya/Moonrise for Sankashti/Purnima/Karwa Chauth), and live second-accurate countdowns.
 */
object VratParanaTrackerEngine {

    fun buildUpcomingSchedule(
        fromYear: Int,
        fromMonth: Int,
        fromDay: Int,
        daysToScan: Int = 75,
        nowMillis: Long = System.currentTimeMillis(),
        language: IndianLanguage = IndianLanguageRegistry.byCode("en"),
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null
    ): List<TrackedVratWindow> {
        val results = mutableListOf<TrackedVratWindow>()
        val scanCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, fromYear)
            set(Calendar.MONTH, fromMonth - 1)
            set(Calendar.DAY_OF_MONTH, fromDay)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStartMillis = scanCal.timeInMillis
        val seenIds = hashSetOf<String>()

        for (offset in -1..daysToScan) {
            val dayCal = (scanCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) }
            val y = dayCal.get(Calendar.YEAR)
            val m = dayCal.get(Calendar.MONTH) + 1
            val d = dayCal.get(Calendar.DAY_OF_MONTH)
            val p = PanchangEngine.computeForDate(
                year = y,
                monthOneBased = m,
                day = d,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude
            )

            val category: VratCategory? = when {
                p.tithiIndex == 10 || p.tithiIndex == 25 -> VratCategory.EKADASHI
                p.tithiIndex == 12 || p.tithiIndex == 27 -> VratCategory.PRADOSH
                p.tithiIndex == 18 -> {
                    val isKarwa = m == 10 || m == 11 && p.hinduMasaName.contains("Kartik", ignoreCase = true)
                    if (isKarwa) VratCategory.KARWA_CHAUTH else VratCategory.SANKASHTI_CHATURTHI
                }
                p.tithiIndex == 14 -> VratCategory.PURNIMA
                p.tithiIndex == 29 -> VratCategory.AMAVASYA
                m in listOf(3, 4, 9, 10) && p.tithiIndex in 0..8 -> VratCategory.NAVRATRI
                else -> null
            }

            if (category == null) continue

            val key = "%04d-%02d-%02d_%s".format(y, m, d, category.id)
            if (!seenIds.add(key)) continue

            val sunriseMin = parseTimeStringToMinutes(p.sunriseTime, defaultMinutes = 365)
            val sunsetMin = parseTimeStringToMinutes(p.sunsetTime, defaultMinutes = 1095)
            val fastStartMillis = dayCal.timeInMillis + sunriseMin * 60_000L

            val (paranaMillis, paranaEndMillis, paranaLabel, targetEventLabel) = when (category) {
                VratCategory.EKADASHI -> {
                    // Next day morning after sunrise
                    val nextDay = (dayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
                    val nextP = PanchangEngine.computeForDate(
                        year = nextDay.get(Calendar.YEAR),
                        monthOneBased = nextDay.get(Calendar.MONTH) + 1,
                        day = nextDay.get(Calendar.DAY_OF_MONTH),
                        language = language,
                        state = state,
                        latitude = latitude,
                        longitude = longitude
                    )
                    val nextSunrise = parseTimeStringToMinutes(nextP.sunriseTime, 365)
                    val startMs = nextDay.timeInMillis + (nextSunrise + 10) * 60_000L
                    val endMs = startMs + 135 * 60_000L
                    val winLabel = "${formatClockFromMinutes(nextSunrise + 10)} – ${formatClockFromMinutes(nextSunrise + 145)} (Dwadashi)"
                    Quad(startMs, endMs, winLabel, formatClockFromMinutes(nextSunrise + 10))
                }
                VratCategory.SANKASHTI_CHATURTHI, VratCategory.KARWA_CHAUTH -> {
                    // Moonrise (~8:05 PM – 9:15 PM for Krishna Chaturthi)
                    val moonriseMin = (sunsetMin + 135).coerceAtMost(23 * 60 + 20)
                    val startMs = dayCal.timeInMillis + moonriseMin * 60_000L
                    val endMs = startMs + 90 * 60_000L
                    val label = formatClockFromMinutes(moonriseMin)
                    Quad(startMs, endMs, "After Moonrise ($label)", "Moonrise ~$label")
                }
                VratCategory.PRADOSH -> {
                    val startMs = dayCal.timeInMillis + sunsetMin * 60_000L
                    val endMs = startMs + 95 * 60_000L
                    Quad(startMs, endMs, "Pradosh Puja: ${p.sunsetTime} – ${formatClockFromMinutes(sunsetMin + 95)}", p.sunsetTime)
                }
                VratCategory.PURNIMA -> {
                    val moonriseMin = (sunsetMin - 8).coerceAtLeast(1040)
                    val startMs = dayCal.timeInMillis + moonriseMin * 60_000L
                    val endMs = startMs + 120 * 60_000L
                    val label = formatClockFromMinutes(moonriseMin)
                    Quad(startMs, endMs, "Chandra Darshan & Satyanarayan Parana ($label)", label)
                }
                VratCategory.AMAVASYA -> {
                    val noonMin = ((sunriseMin + sunsetMin) / 2)
                    val startMs = dayCal.timeInMillis + noonMin * 60_000L
                    val endMs = startMs + 180 * 60_000L
                    Quad(startMs, endMs, "Tarpan & Madhhyana (${formatClockFromMinutes(noonMin)})", p.sunsetTime)
                }
                VratCategory.NAVRATRI -> {
                    val startMs = dayCal.timeInMillis + sunsetMin * 60_000L
                    val endMs = startMs + 120 * 60_000L
                    Quad(startMs, endMs, "Evening Devi Aarti & Phalahar (${p.sunsetTime})", p.sunsetTime)
                }
            }

            // Skip past events whose Parana window closed > 3 hours ago
            if (paranaEndMillis + 3L * 3600_000L < nowMillis) continue

            val liveStatus = when {
                nowMillis in paranaMillis..paranaEndMillis -> VratLiveStatus.PARANA_WINDOW_OPEN
                nowMillis in fastStartMillis..paranaMillis -> VratLiveStatus.ACTIVE_FAST_TODAY
                offset <= 2 -> VratLiveStatus.UPCOMING_SOON
                else -> VratLiveStatus.SCHEDULED
            }

            val remainingMs = when (liveStatus) {
                VratLiveStatus.PARANA_WINDOW_OPEN -> (paranaEndMillis - nowMillis).coerceAtLeast(0L)
                VratLiveStatus.ACTIVE_FAST_TODAY -> (paranaMillis - nowMillis).coerceAtLeast(0L)
                else -> (fastStartMillis - nowMillis).coerceAtLeast(0L)
            }
            val countdownTitle = when (liveStatus) {
                VratLiveStatus.PARANA_WINDOW_OPEN -> "Parana Window Closes In"
                VratLiveStatus.ACTIVE_FAST_TODAY -> when (category) {
                    VratCategory.SANKASHTI_CHATURTHI, VratCategory.KARWA_CHAUTH, VratCategory.PURNIMA ->
                        "Countdown to Moonrise & Arghya"
                    VratCategory.EKADASHI -> "Countdown to Dwadashi Parana"
                    VratCategory.PRADOSH -> "Countdown to Pradosh Puja"
                    VratCategory.AMAVASYA -> "Tarpan Muhurat Window"
                    VratCategory.NAVRATRI -> "Countdown to Sandhya Aarti"
                }
                else -> "Fast Begins In"
            }

            val dayDiff = TimeUnit.MILLISECONDS.toDays(dayCal.timeInMillis - todayStartMillis).toInt()
            val title = buildSpecificVratTitle(category, p, m)

            results += TrackedVratWindow(
                id = key,
                trackerKey = key,
                category = category,
                title = title,
                dateIso = "%04d-%02d-%02d".format(y, m, d),
                year = y,
                month = m,
                day = d,
                pakshaAndMasa = "${p.hinduMasaName} · ${p.pakshaName}",
                fastStartMillis = fastStartMillis,
                paranaOrMoonriseMillis = paranaMillis,
                paranaWindowEndMillis = paranaEndMillis,
                paranaWindowLabel = paranaLabel,
                sunriseLabel = p.sunriseTime,
                moonriseOrSunsetLabel = targetEventLabel,
                countdownTitle = countdownTitle,
                remainingMillis = remainingMs,
                formattedCountdown = formatCountdownDuration(remainingMs),
                liveStatus = liveStatus,
                daysFromToday = dayDiff
            )
        }

        return results.sortedBy { it.fastStartMillis }.take(18)
    }

    fun recomputeCountdowns(
        items: List<TrackedVratWindow>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TrackedVratWindow> = items.map { item ->
        val liveStatus = when {
            nowMillis in item.paranaOrMoonriseMillis..item.paranaWindowEndMillis -> VratLiveStatus.PARANA_WINDOW_OPEN
            nowMillis in item.fastStartMillis..item.paranaOrMoonriseMillis -> VratLiveStatus.ACTIVE_FAST_TODAY
            item.daysFromToday <= 2 -> VratLiveStatus.UPCOMING_SOON
            else -> VratLiveStatus.SCHEDULED
        }
        val remaining = when (liveStatus) {
            VratLiveStatus.PARANA_WINDOW_OPEN -> (item.paranaWindowEndMillis - nowMillis).coerceAtLeast(0L)
            VratLiveStatus.ACTIVE_FAST_TODAY -> (item.paranaOrMoonriseMillis - nowMillis).coerceAtLeast(0L)
            else -> (item.fastStartMillis - nowMillis).coerceAtLeast(0L)
        }
        item.copy(
            liveStatus = liveStatus,
            remainingMillis = remaining,
            formattedCountdown = formatCountdownDuration(remaining)
        )
    }

    fun formatCountdownDuration(remainingMillis: Long): String {
        val totalSeconds = (remainingMillis.coerceAtLeast(0L) / 1000L)
        val days = totalSeconds / 86_400L
        val hours = (totalSeconds % 86_400L) / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L
        return if (days > 0) {
            "%dd %02dh %02dm".format(days, hours, minutes)
        } else {
            "%02d:%02d:%02d".format(hours, minutes, seconds)
        }
    }

    private fun buildSpecificVratTitle(
        category: VratCategory,
        panchang: com.example.data.holidays.PanchangInfo,
        month: Int
    ): String {
        val isShukla = panchang.tithiIndex < 15
        return when (category) {
            VratCategory.EKADASHI -> {
                val baseName = when {
                    month == 1 -> if (isShukla) "Putrada Ekadashi" else "Shattila Ekadashi"
                    month == 2 -> if (isShukla) "Jaya Ekadashi" else "Vijaya Ekadashi"
                    month == 3 -> if (isShukla) "Amalaki Ekadashi" else "Papamochani Ekadashi"
                    month == 4 -> if (isShukla) "Kamada Ekadashi" else "Varuthini Ekadashi"
                    month == 5 -> if (isShukla) "Mohini Ekadashi" else "Apara Ekadashi"
                    month == 6 -> if (isShukla) "Nirjala Ekadashi" else "Yogini Ekadashi"
                    month == 7 -> if (isShukla) "Devshayani Ekadashi" else "Kamika Ekadashi"
                    month == 8 -> if (isShukla) "Shravana Putrada Ekadashi" else "Aja Ekadashi"
                    month == 9 -> if (isShukla) "Parsva Ekadashi" else "Indira Ekadashi"
                    month == 10 -> if (isShukla) "Papankusha Ekadashi" else "Rama Ekadashi"
                    month == 11 -> if (isShukla) "Devutthana (Prabodhini) Ekadashi" else "Utpanna Ekadashi"
                    else -> if (isShukla) "Mokshada Ekadashi" else "Saphala Ekadashi"
                }
                baseName
            }
            VratCategory.PRADOSH -> "${panchang.varaName.ifBlank { "Shubh" }} Pradosh Vrat"
            VratCategory.SANKASHTI_CHATURTHI -> "${panchang.hinduMasaName} Sankashti Chaturthi"
            VratCategory.PURNIMA -> "${panchang.hinduMasaName} Purnima"
            VratCategory.AMAVASYA -> "${panchang.hinduMasaName} Amavasya"
            VratCategory.KARWA_CHAUTH -> "Karwa Chauth Vrat"
            VratCategory.NAVRATRI -> {
                val dayNum = (panchang.tithiIndex + 1).coerceIn(1, 9)
                val season = if (month <= 5) "Chaitra Navratri" else "Sharadiya Navratri"
                "$season · Day $dayNum"
            }
        }
    }

    private fun parseTimeStringToMinutes(raw: String, defaultMinutes: Int): Int {
        val cleaned = raw.trim().uppercase()
        val regex = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)?""")
        val match = regex.find(cleaned) ?: return defaultMinutes
        var hour = match.groupValues[1].toIntOrNull() ?: return defaultMinutes
        val minute = match.groupValues[2].toIntOrNull() ?: 0
        val amPm = match.groupValues[3]
        if (amPm == "PM" && hour < 12) hour += 12
        if (amPm == "AM" && hour == 12) hour = 0
        return (hour * 60 + minute).coerceIn(0, 1439)
    }

    private fun formatClockFromMinutes(totalMinutes: Int): String {
        val m = ((totalMinutes % 1440) + 1440) % 1440
        val h24 = m / 60
        val min = m % 60
        val suffix = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "%d:%02d %s".format(h12, min, suffix)
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
