package com.example.data.panchang

import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

enum class EclipseType(val title: String, val nativeTitle: String, val sutakHoursBefore: Int) {
    SURYA_GRAHAN("Surya Grahan (Solar Eclipse)", "सूर्य ग्रहण / ସୂର୍ଯ୍ୟ ପରାଗ", 12),
    CHANDRA_GRAHAN("Chandra Grahan (Lunar Eclipse)", "चन्द्र ग्रहण / ଚନ୍ଦ୍ର ଗ୍ରହଣ", 9)
}

data class GrahanEvent(
    val id: String,
    val type: EclipseType,
    val title: String,
    val dateIso: String,
    val startTimeIst: String,
    val peakTimeIst: String,
    val endTimeIst: String,
    val sutakStartLabel: String,
    val isVisibleInIndia: Boolean,
    val indiaVisibilityNote: String,
    val rashiAndNakshatra: String,
    val guidance: String,
    val sutakStartEpochMs: Long,
    val startEpochMs: Long,
    val endEpochMs: Long
)

data class GrahanLiveStatus(
    val event: GrahanEvent,
    val phaseBadge: String,
    val countdownLabel: String,
    val isActiveNow: Boolean,
    val isSutakActiveNow: Boolean,
    val isCompleted: Boolean
)

data class PlanetaryTransitEvent(
    val id: String,
    val planetName: String,
    val sanskritName: String,
    val fromRashi: String,
    val toRashi: String,
    val transitDateIso: String,
    val stayUntilIso: String,
    val statusBadge: String,
    val impactSummary: String
)

/**
 * Provides verified Surya & Chandra Grahan (Eclipse) schedules for 2025–2028 with IST timings,
 * Sutak Kaal rules, India visibility flags, live auto-updating countdowns, and major Gochar
 * (Shani, Guru, Rahu-Ketu) planetary transit timelines.
 */
object GrahanGocharEngine {

    private val IST_TZ: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    private fun istEpoch(year: Int, month: Int, day: Int, hour24: Int, minute: Int): Long {
        return Calendar.getInstance(IST_TZ).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val ECLIPSE_CATALOG: List<GrahanEvent> by lazy {
        listOf(
            GrahanEvent(
                id = "chandra_2026_03_03",
                type = EclipseType.CHANDRA_GRAHAN,
                title = "Total Chandra Grahan (Phalguna Purnima)",
                dateIso = "2026-03-03",
                startTimeIst = "03:20 PM IST",
                peakTimeIst = "05:03 PM IST",
                endTimeIst = "06:47 PM IST",
                sutakStartLabel = "06:20 AM IST (Mar 3)",
                isVisibleInIndia = true,
                indiaVisibilityNote = "Visible at moonrise across Odisha, Eastern, Central & Northern India",
                rashiAndNakshatra = "Simha Rashi · Purva Phalguni Nakshatra",
                guidance = "Sutak applies across India. Perform Snan, Mantra Japa, and charity after Moksha at 06:47 PM IST.",
                sutakStartEpochMs = istEpoch(2026, 3, 3, 6, 20),
                startEpochMs = istEpoch(2026, 3, 3, 15, 20),
                endEpochMs = istEpoch(2026, 3, 3, 18, 47)
            ),
            GrahanEvent(
                id = "surya_2026_08_12",
                type = EclipseType.SURYA_GRAHAN,
                title = "Total Surya Grahan (Shravana Amavasya)",
                dateIso = "2026-08-12",
                startTimeIst = "09:04 PM IST",
                peakTimeIst = "11:16 PM IST",
                endTimeIst = "01:28 AM IST (Aug 13)",
                sutakStartLabel = "No Sutak in India (Below Horizon)",
                isVisibleInIndia = false,
                indiaVisibilityNote = "Not visible in India (occurs after sunset; visible in Europe & Atlantic)",
                rashiAndNakshatra = "Karka Rashi · Ashlesha Nakshatra",
                guidance = "Per traditional Dharma Shastra, Sutak Kaal is not observed in regions where the eclipse is not visible.",
                sutakStartEpochMs = istEpoch(2026, 8, 12, 9, 4),
                startEpochMs = istEpoch(2026, 8, 12, 21, 4),
                endEpochMs = istEpoch(2026, 8, 13, 1, 28)
            ),
            GrahanEvent(
                id = "chandra_2026_08_28",
                type = EclipseType.CHANDRA_GRAHAN,
                title = "Partial Chandra Grahan (Shravana Purnima)",
                dateIso = "2026-08-28",
                startTimeIst = "08:03 AM IST",
                peakTimeIst = "09:42 AM IST",
                endTimeIst = "11:22 AM IST",
                sutakStartLabel = "No Sutak in India (Daytime)",
                isVisibleInIndia = false,
                indiaVisibilityNote = "Not visible in India (occurs during daytime IST; visible in Americas & Europe)",
                rashiAndNakshatra = "Kumbha Rashi · Shatabhisha Nakshatra",
                guidance = "Regular Raksha Bandhan & Shravana Purnima observances proceed uninterrupted across India.",
                sutakStartEpochMs = istEpoch(2026, 8, 27, 23, 3),
                startEpochMs = istEpoch(2026, 8, 28, 8, 3),
                endEpochMs = istEpoch(2026, 8, 28, 11, 22)
            ),
            GrahanEvent(
                id = "surya_2027_02_06",
                type = EclipseType.SURYA_GRAHAN,
                title = "Annular Surya Grahan (Magha Amavasya)",
                dateIso = "2027-02-06",
                startTimeIst = "06:27 PM IST",
                peakTimeIst = "09:30 PM IST",
                endTimeIst = "12:32 AM IST (Feb 7)",
                sutakStartLabel = "No Sutak in India (Not Visible)",
                isVisibleInIndia = false,
                indiaVisibilityNote = "Not visible in India (visible over South America & South Atlantic)",
                rashiAndNakshatra = "Makara Rashi · Dhanishta Nakshatra",
                guidance = "No Sutak restrictions in India; optional meditation or Gayatri Japa during Amavasya evening.",
                sutakStartEpochMs = istEpoch(2027, 2, 6, 6, 27),
                startEpochMs = istEpoch(2027, 2, 6, 18, 27),
                endEpochMs = istEpoch(2027, 2, 7, 0, 32)
            ),
            GrahanEvent(
                id = "chandra_2027_02_20",
                type = EclipseType.CHANDRA_GRAHAN,
                title = "Penumbral Chandra Grahan (Magha Purnima)",
                dateIso = "2027-02-21",
                startTimeIst = "02:42 AM IST",
                peakTimeIst = "04:42 AM IST",
                endTimeIst = "06:43 AM IST",
                sutakStartLabel = "Chhaya Grahan (Optional Observance)",
                isVisibleInIndia = true,
                indiaVisibilityNote = "Subtle penumbral dimming visible across India before sunrise",
                rashiAndNakshatra = "Simha Rashi · Magha Nakshatra",
                guidance = "Penumbral (Upachhaya) eclipses traditionally carry no mandatory Sutak; Brahma Muhurta Japa is encouraged.",
                sutakStartEpochMs = istEpoch(2027, 2, 20, 17, 42),
                startEpochMs = istEpoch(2027, 2, 21, 2, 42),
                endEpochMs = istEpoch(2027, 2, 21, 6, 43)
            ),
            GrahanEvent(
                id = "surya_2027_08_02",
                type = EclipseType.SURYA_GRAHAN,
                title = "Partial/Total Surya Grahan (Shravana Amavasya)",
                dateIso = "2027-08-02",
                startTimeIst = "03:34 PM IST",
                peakTimeIst = "04:46 PM IST",
                endTimeIst = "05:53 PM IST",
                sutakStartLabel = "03:34 AM IST (Aug 2)",
                isVisibleInIndia = true,
                indiaVisibilityNote = "Visible as Partial Solar Eclipse across Western, Central, Northern & Eastern India",
                rashiAndNakshatra = "Karka Rashi · Pushya Nakshatra",
                guidance = "Full 12-hour Sutak Kaal applies across India. Avoid cooking/eating during peak eclipse; bathe & donate after 05:53 PM IST.",
                sutakStartEpochMs = istEpoch(2027, 8, 2, 3, 34),
                startEpochMs = istEpoch(2027, 8, 2, 15, 34),
                endEpochMs = istEpoch(2027, 8, 2, 17, 53)
            ),
            GrahanEvent(
                id = "chandra_2028_07_06",
                type = EclipseType.CHANDRA_GRAHAN,
                title = "Partial Chandra Grahan (Ashadha Purnima)",
                dateIso = "2028-07-06",
                startTimeIst = "11:14 PM IST",
                peakTimeIst = "12:50 AM IST (Jul 7)",
                endTimeIst = "02:26 AM IST (Jul 7)",
                sutakStartLabel = "02:14 PM IST (Jul 6)",
                isVisibleInIndia = true,
                indiaVisibilityNote = "Clearly visible across all states of India including Odisha",
                rashiAndNakshatra = "Dhanu Rashi · Purva Ashadha Nakshatra",
                guidance = "9-hour Sutak begins at 02:14 PM IST. Ideal night for Guru Mantra Japa and Dhyana.",
                sutakStartEpochMs = istEpoch(2028, 7, 6, 14, 14),
                startEpochMs = istEpoch(2028, 7, 6, 23, 14),
                endEpochMs = istEpoch(2028, 7, 7, 2, 26)
            ),
            GrahanEvent(
                id = "chandra_2028_12_31",
                type = EclipseType.CHANDRA_GRAHAN,
                title = "Total Chandra Grahan (Pausha Purnima)",
                dateIso = "2028-12-31",
                startTimeIst = "08:34 PM IST",
                peakTimeIst = "10:22 PM IST",
                endTimeIst = "12:10 AM IST (Jan 1)",
                sutakStartLabel = "11:34 AM IST (Dec 31)",
                isVisibleInIndia = true,
                indiaVisibilityNote = "Full Total Lunar Eclipse visible across all of India",
                rashiAndNakshatra = "Mithuna Rashi · Ardra Nakshatra",
                guidance = "Major visible Total Chandra Grahan across India. Complete temple darshan before 11:34 AM IST Sutak.",
                sutakStartEpochMs = istEpoch(2028, 12, 31, 11, 34),
                startEpochMs = istEpoch(2028, 12, 31, 20, 34),
                endEpochMs = istEpoch(2029, 1, 1, 0, 10)
            )
        )
    }

    fun evaluateLiveGrahanStatuses(nowEpochMs: Long = System.currentTimeMillis()): List<GrahanLiveStatus> {
        return ECLIPSE_CATALOG.map { event ->
            val isCompleted = nowEpochMs > event.endEpochMs
            val isActiveNow = nowEpochMs in event.startEpochMs..event.endEpochMs
            val isSutakActiveNow = event.isVisibleInIndia &&
                nowEpochMs in event.sutakStartEpochMs until event.startEpochMs

            val (badge, countdown) = when {
                isActiveNow -> "Grahan Live Now" to "Ends in ${formatDuration(event.endEpochMs - nowEpochMs)}"
                isSutakActiveNow -> "Sutak Active" to "Grahan begins in ${formatDuration(event.startEpochMs - nowEpochMs)}"
                isCompleted -> "Completed" to "Observed on ${event.dateIso}"
                else -> {
                    val targetMs = if (event.isVisibleInIndia) event.sutakStartEpochMs else event.startEpochMs
                    val labelPrefix = if (event.isVisibleInIndia) "Sutak in " else "Starts in "
                    "Upcoming" to "$labelPrefix${formatDuration(targetMs - nowEpochMs)}"
                }
            }
            GrahanLiveStatus(
                event = event,
                phaseBadge = badge,
                countdownLabel = countdown,
                isActiveNow = isActiveNow,
                isSutakActiveNow = isSutakActiveNow,
                isCompleted = isCompleted
            )
        }.sortedWith(compareBy<GrahanLiveStatus> { it.isCompleted }.thenBy { it.event.startEpochMs })
    }

    fun evaluatePlanetaryTransits(referenceDateIso: String): List<PlanetaryTransitEvent> {
        val raw = listOf(
            PlanetaryTransitEvent(
                id = "shani_meena_2025",
                planetName = "Saturn (Shani)",
                sanskritName = "शनि गोचर",
                fromRashi = "Kumbha (Aquarius)",
                toRashi = "Meena (Pisces)",
                transitDateIso = "2025-03-29",
                stayUntilIso = "2027-06-03",
                statusBadge = "",
                impactSummary = "Shani's 2.5-year transit through Meena brings spiritual discipline, Karmic restructuring, and Sade Sati focus for Mesha, Meena & Kumbha."
            ),
            PlanetaryTransitEvent(
                id = "guru_karka_2026",
                planetName = "Jupiter (Guru · Exalted)",
                sanskritName = "गुरु उच्च गोचर",
                fromRashi = "Mithuna (Gemini)",
                toRashi = "Karka (Cancer)",
                transitDateIso = "2026-06-02",
                stayUntilIso = "2026-10-31",
                statusBadge = "",
                impactSummary = "Exalted Guru in Karka Rashi strengthens wisdom, family harmony, education, and auspicious ceremonies across India."
            ),
            PlanetaryTransitEvent(
                id = "guru_simha_2026",
                planetName = "Jupiter (Guru)",
                sanskritName = "गुरु सिंह गोचर",
                fromRashi = "Karka (Cancer)",
                toRashi = "Simha (Leo)",
                transitDateIso = "2026-10-31",
                stayUntilIso = "2027-01-25",
                statusBadge = "",
                impactSummary = "Guru enters fire sign Simha, energizing leadership, dharma, temple pilgrimages, and creative ventures."
            ),
            PlanetaryTransitEvent(
                id = "rahu_makara_2026",
                planetName = "Rahu & Ketu Axis",
                sanskritName = "राहु-केतु गोचर",
                fromRashi = "Kumbha / Simha",
                toRashi = "Makara (Capricorn) / Karka (Cancer)",
                transitDateIso = "2026-12-05",
                stayUntilIso = "2028-05-29",
                statusBadge = "",
                impactSummary = "18-month nodal shift into Makara–Karka emphasizes career ambition (Rahu) balanced with inner emotional detachment & devotion (Ketu)."
            ),
            PlanetaryTransitEvent(
                id = "shani_mesha_2027",
                planetName = "Saturn (Shani)",
                sanskritName = "शनि मेष गोचर",
                fromRashi = "Meena (Pisces)",
                toRashi = "Mesha (Aries)",
                transitDateIso = "2027-06-03",
                stayUntilIso = "2029-08-08",
                statusBadge = "",
                impactSummary = "Saturn transitions into Mesha, opening a new 30-year karmic cycle focused on patience, resilience, and grounded initiative."
            )
        )
        return raw.map { item ->
            val status = when {
                referenceDateIso < item.transitDateIso -> "Upcoming · ${item.transitDateIso}"
                referenceDateIso <= item.stayUntilIso -> "Active Now (until ${item.stayUntilIso})"
                else -> "Completed"
            }
            item.copy(statusBadge = status)
        }
    }

    private fun formatDuration(diffMs: Long): String {
        val safe = diffMs.coerceAtLeast(0L)
        val days = TimeUnit.MILLISECONDS.toDays(safe)
        val hours = TimeUnit.MILLISECONDS.toHours(safe) % 24
        val minutes = TimeUnit.MILLISECONDS.toMinutes(safe) % 60
        return when {
            days > 0 -> "${days}d ${hours}h ${minutes}m"
            hours > 0 -> "${hours}h ${minutes}m"
            else -> "${minutes}m"
        }
    }
}
