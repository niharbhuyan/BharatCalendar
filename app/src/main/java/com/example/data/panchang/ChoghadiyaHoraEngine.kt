package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import java.util.Calendar
import kotlin.math.roundToInt

enum class AuspiciousnessLevel(
    val label: String,
    val shortLabel: String,
    val scoreFloor: Int
) {
    PEAK_SHUBH("Peak Auspicious (Ati Shubh)", "Peak Shubh", 80),
    SHUBH("Auspicious (Shubh)", "Shubh", 60),
    NEUTRAL("Moderate / Mixed", "Moderate", 40),
    ASHUBH("Avoid / Caution (Ashubh)", "Caution", 0)
}

enum class DailyPlanningActivity(
    val id: String,
    val label: String,
    val preferredChoghadiyas: Set<ChoghadiyaNature>,
    val preferredPlanets: Set<Navagraha>
) {
    ALL(
        id = "all",
        label = "All Tasks",
        preferredChoghadiyas = setOf(ChoghadiyaNature.AMRIT, ChoghadiyaNature.SHUBH, ChoghadiyaNature.LABH, ChoghadiyaNature.CHAR),
        preferredPlanets = setOf(Navagraha.GURU, Navagraha.SHUKRA, Navagraha.BUDHA, Navagraha.CHANDRA, Navagraha.SURYA)
    ),
    WORK_BUSINESS(
        id = "work",
        label = "Work & Business",
        preferredChoghadiyas = setOf(ChoghadiyaNature.LABH, ChoghadiyaNature.AMRIT, ChoghadiyaNature.SHUBH),
        preferredPlanets = setOf(Navagraha.BUDHA, Navagraha.GURU, Navagraha.SURYA)
    ),
    FINANCE(
        id = "finance",
        label = "Finance & Deals",
        preferredChoghadiyas = setOf(ChoghadiyaNature.LABH, ChoghadiyaNature.AMRIT),
        preferredPlanets = setOf(Navagraha.GURU, Navagraha.BUDHA, Navagraha.SHUKRA)
    ),
    TRAVEL(
        id = "travel",
        label = "Travel & Commute",
        preferredChoghadiyas = setOf(ChoghadiyaNature.CHAR, ChoghadiyaNature.AMRIT, ChoghadiyaNature.SHUBH),
        preferredPlanets = setOf(Navagraha.CHANDRA, Navagraha.SHUKRA, Navagraha.BUDHA)
    ),
    PUJA_SPIRITUAL(
        id = "puja",
        label = "Puja & Spiritual",
        preferredChoghadiyas = setOf(ChoghadiyaNature.AMRIT, ChoghadiyaNature.SHUBH),
        preferredPlanets = setOf(Navagraha.GURU, Navagraha.SURYA, Navagraha.CHANDRA)
    ),
    STUDY_CREATIVE(
        id = "study",
        label = "Study & Creative",
        preferredChoghadiyas = setOf(ChoghadiyaNature.LABH, ChoghadiyaNature.SHUBH, ChoghadiyaNature.AMRIT),
        preferredPlanets = setOf(Navagraha.BUDHA, Navagraha.GURU, Navagraha.SHUKRA)
    ),
    HEALTH_WELLNESS(
        id = "health",
        label = "Health & Fitness",
        preferredChoghadiyas = setOf(ChoghadiyaNature.AMRIT, ChoghadiyaNature.CHAR, ChoghadiyaNature.SHUBH),
        preferredPlanets = setOf(Navagraha.SURYA, Navagraha.MANGALA, Navagraha.CHANDRA)
    )
}

data class DetailedChoghadiyaSlot(
    val indexOneBased: Int,
    val isDaytime: Boolean,
    val name: String,
    val nature: ChoghadiyaNature,
    val rulingPlanet: Navagraha,
    val gowriName: String,
    val startMinutesFromMidnight: Int,
    val endMinutesFromMidnight: Int,
    val timeWindowLabel: String,
    val durationMinutes: Int,
    val overlapsRahuKaal: Boolean,
    val specialCautionTag: String?,
    val recommendedFor: String,
    val isCurrentActive: Boolean,
    val activeProgressFraction: Float,
    val remainingMinutes: Int
)

data class PlanetaryHoraSlot(
    val hourIndexOneBased: Int,
    val isDaytime: Boolean,
    val planet: Navagraha,
    val sanskritHoraTitle: String,
    val auspiciousness: AuspiciousnessLevel,
    val startMinutesFromMidnight: Int,
    val endMinutesFromMidnight: Int,
    val timeWindowLabel: String,
    val durationMinutes: Int,
    val bestActivities: String,
    val cautionNote: String,
    val isCurrentActive: Boolean,
    val activeProgressFraction: Float,
    val remainingMinutes: Int
)

data class HourlyAuspiciousnessSlot(
    val hour24: Int,
    val hourRangeLabel: String,
    val score: Int,
    val level: AuspiciousnessLevel,
    val primaryChoghadiya: DetailedChoghadiyaSlot,
    val primaryHora: PlanetaryHoraSlot,
    val overlapsRahuKaal: Boolean,
    val overlapsAbhijit: Boolean,
    val isDaytimeHour: Boolean,
    val isCurrentHour: Boolean,
    val plannerTip: String
)

data class MuhuratTimingWindow(
    val id: String,
    val title: String,
    val subtitle: String,
    val isAuspicious: Boolean,
    val isDaytime: Boolean,
    val startMinutesFromMidnight: Int,
    val endMinutesFromMidnight: Int,
    val timeWindowLabel: String,
    val guidance: String
)

data class ChoghadiyaTimeLookupResult(
    val queryMinuteOfDay: Int,
    val formattedQueryTime: String,
    val isDaytime: Boolean,
    val choghadiya: DetailedChoghadiyaSlot,
    val hora: PlanetaryHoraSlot,
    val overlappingMuhurats: List<MuhuratTimingWindow>,
    val isRecommended: Boolean,
    val verdictTitle: String,
    val verdictSummary: String
)

data class ChoghadiyaHoraDayReport(
    val dateIso: String,
    val year: Int,
    val monthOneBased: Int,
    val day: Int,
    val weekdayName: String,
    val weekdayLord: Navagraha,
    val locationLabel: String,
    val sunriseLabel: String,
    val sunsetLabel: String,
    val sunriseMinutes: Int,
    val sunsetMinutes: Int,
    val rahuKaalLabel: String,
    val yamagandaLabel: String,
    val gulikaKaalLabel: String,
    val abhijitLabel: String,
    val brahmaMuhuratLabel: String,
    val nishitaMuhuratLabel: String,
    val dayChoghadiyas: List<DetailedChoghadiyaSlot>,
    val nightChoghadiyas: List<DetailedChoghadiyaSlot>,
    val auspiciousMuhurats: List<MuhuratTimingWindow>,
    val inauspiciousMuhurats: List<MuhuratTimingWindow>,
    val dayHoras: List<PlanetaryHoraSlot>,
    val nightHoras: List<PlanetaryHoraSlot>,
    val hourlyPlanner: List<HourlyAuspiciousnessSlot>,
    val activeChoghadiya: DetailedChoghadiyaSlot?,
    val activeHora: PlanetaryHoraSlot?,
    val nextPeakWindow: HourlyAuspiciousnessSlot?
) {
    val allChoghadiyas: List<DetailedChoghadiyaSlot>
        get() = dayChoghadiyas + nightChoghadiyas

    val auspiciousChoghadiyaCount: Int
        get() = allChoghadiyas.count { it.nature.isAuspicious && !it.overlapsRahuKaal }

    val inauspiciousChoghadiyaCount: Int
        get() = allChoghadiyas.size - auspiciousChoghadiyaCount

    fun topWindowsFor(activity: DailyPlanningActivity, limit: Int = 4): List<HourlyAuspiciousnessSlot> {
        return hourlyPlanner
            .sortedByDescending { slot ->
                var weighted = slot.score
                if (slot.primaryChoghadiya.nature in activity.preferredChoghadiyas) weighted += 14
                if (slot.primaryHora.planet in activity.preferredPlanets) weighted += 12
                if (slot.overlapsRahuKaal) weighted -= 30
                if (slot.hour24 in 6..21) weighted += 8
                weighted
            }
            .take(limit)
            .sortedBy { it.hour24 }
    }

    /**
     * Evaluates any clock time (0..1439 minutes from midnight) against the exact Day/Night
     * Choghadiya slots, Planetary Hora, and Auspicious/Inauspicious Muhurat windows.
     */
    fun lookupAtClockMinute(clockMinuteOfDay: Int): ChoghadiyaTimeLookupResult {
        val safeMin = clockMinuteOfDay.coerceIn(0, 24 * 60 - 1)
        val vedicMin = if (safeMin < sunriseMinutes) safeMin + 24 * 60 else safeMin
        val isDay = safeMin in sunriseMinutes until sunsetMinutes

        val chog = allChoghadiyas.firstOrNull { vedicMin in it.startMinutesFromMidnight until it.endMinutesFromMidnight }
            ?: allChoghadiyas.last()
        val allHoras = dayHoras + nightHoras
        val hora = allHoras.firstOrNull { vedicMin in it.startMinutesFromMidnight until it.endMinutesFromMidnight }
            ?: allHoras.last()

        val allMuhurats = auspiciousMuhurats + inauspiciousMuhurats
        val matchingMuhurats = allMuhurats.filter { m ->
            val start = m.startMinutesFromMidnight
            val end = m.endMinutesFromMidnight
            vedicMin in start until end || safeMin in start until end
        }

        val hasInauspiciousMuhurat = matchingMuhurats.any { !it.isAuspicious }
        val hasAuspiciousMuhurat = matchingMuhurats.any { it.isAuspicious }
        val hasCautionTag = chog.specialCautionTag != null || chog.overlapsRahuKaal

        val isRecommended = (chog.nature.isAuspicious && !hasInauspiciousMuhurat && !chog.overlapsRahuKaal) ||
            (hasAuspiciousMuhurat && !hasInauspiciousMuhurat)

        val verdictTitle = when {
            hasInauspiciousMuhurat || chog.overlapsRahuKaal ->
                "Inauspicious Window (${matchingMuhurats.firstOrNull { !it.isAuspicious }?.title ?: "Rahu Kaal"})"
            chog.nature == ChoghadiyaNature.AMRIT || (hasAuspiciousMuhurat && chog.nature.isAuspicious) ->
                "Ati Shubh · Highly Auspicious (${chog.name})"
            chog.nature.isAuspicious && !hasCautionTag ->
                "Shubh · Auspicious (${chog.name} Choghadiya)"
            chog.nature.isAuspicious && hasCautionTag ->
                "Mixed · ${chog.name} with ${chog.specialCautionTag}"
            else ->
                "Ashubh · Avoid New Starts (${chog.name})"
        }

        val verdictSummary = buildString {
            append("${chog.name} (${if (chog.isDaytime) "Day" else "Night"} #${chog.indexOneBased}, ${chog.timeWindowLabel}) ")
            append("ruled by ${chog.rulingPlanet.sanskritName} with ${hora.planet.sanskritName} Hora. ")
            if (hasInauspiciousMuhurat) {
                val names = matchingMuhurats.filter { !it.isAuspicious }.joinToString(", ") { it.title }
                append("Overlaps $names — prefer routine work and postpone major new beginnings.")
            } else if (hasAuspiciousMuhurat) {
                val names = matchingMuhurats.filter { it.isAuspicious }.joinToString(", ") { it.title }
                append("Boosted by $names! ${chog.recommendedFor}.")
            } else {
                append(chog.recommendedFor)
            }
        }

        return ChoghadiyaTimeLookupResult(
            queryMinuteOfDay = safeMin,
            formattedQueryTime = ChoghadiyaHoraEngine.formatClockMinutes(safeMin),
            isDaytime = isDay,
            choghadiya = chog,
            hora = hora,
            overlappingMuhurats = matchingMuhurats,
            isRecommended = isRecommended,
            verdictTitle = verdictTitle,
            verdictSummary = verdictSummary
        )
    }
}

/**
 * Pure-Kotlin Vedic Choghadiya & 24-Hour Planetary Hora calculation engine.
 * Divides the exact location-aware Sunrise→Sunset day into 8 Choghadiyas and 12 Day Horas,
 * and Sunset→Next Sunrise into 8 Night Choghadiyas and 12 Night Horas using the classical
 * Chaldean/Surya Siddhanta planetary hour sequence.
 */
object ChoghadiyaHoraEngine {

    // Classical Chaldean / Surya Siddhanta descending orbital speed order for Hora succession:
    // Saturn -> Jupiter -> Mars -> Sun -> Venus -> Mercury -> Moon
    private val HORA_SEQUENCE = listOf(
        Navagraha.SHANI,
        Navagraha.GURU,
        Navagraha.MANGALA,
        Navagraha.SURYA,
        Navagraha.SHUKRA,
        Navagraha.BUDHA,
        Navagraha.CHANDRA
    )

    private val WEEKDAY_LORD = mapOf(
        Calendar.SUNDAY to Navagraha.SURYA,
        Calendar.MONDAY to Navagraha.CHANDRA,
        Calendar.TUESDAY to Navagraha.MANGALA,
        Calendar.WEDNESDAY to Navagraha.BUDHA,
        Calendar.THURSDAY to Navagraha.GURU,
        Calendar.FRIDAY to Navagraha.SHUKRA,
        Calendar.SATURDAY to Navagraha.SHANI
    )

    private val WEEKDAY_NAMES = mapOf(
        Calendar.SUNDAY to "Sunday (Ravivara)",
        Calendar.MONDAY to "Monday (Somavara)",
        Calendar.TUESDAY to "Tuesday (Mangalavara)",
        Calendar.WEDNESDAY to "Wednesday (Budhavara)",
        Calendar.THURSDAY to "Thursday (Guruvara)",
        Calendar.FRIDAY to "Friday (Shukravara)",
        Calendar.SATURDAY to "Saturday (Shanivara)"
    )

    private val DAY_CHOGHADIYA_BY_WEEKDAY = mapOf(
        Calendar.SUNDAY to listOf(
            ChoghadiyaNature.UDVEG, ChoghadiyaNature.CHAR, ChoghadiyaNature.LABH, ChoghadiyaNature.AMRIT,
            ChoghadiyaNature.KAAL, ChoghadiyaNature.SHUBH, ChoghadiyaNature.ROG, ChoghadiyaNature.UDVEG
        ),
        Calendar.MONDAY to listOf(
            ChoghadiyaNature.AMRIT, ChoghadiyaNature.KAAL, ChoghadiyaNature.SHUBH, ChoghadiyaNature.ROG,
            ChoghadiyaNature.UDVEG, ChoghadiyaNature.CHAR, ChoghadiyaNature.LABH, ChoghadiyaNature.AMRIT
        ),
        Calendar.TUESDAY to listOf(
            ChoghadiyaNature.ROG, ChoghadiyaNature.UDVEG, ChoghadiyaNature.CHAR, ChoghadiyaNature.LABH,
            ChoghadiyaNature.AMRIT, ChoghadiyaNature.KAAL, ChoghadiyaNature.SHUBH, ChoghadiyaNature.ROG
        ),
        Calendar.WEDNESDAY to listOf(
            ChoghadiyaNature.LABH, ChoghadiyaNature.AMRIT, ChoghadiyaNature.KAAL, ChoghadiyaNature.SHUBH,
            ChoghadiyaNature.ROG, ChoghadiyaNature.UDVEG, ChoghadiyaNature.CHAR, ChoghadiyaNature.LABH
        ),
        Calendar.THURSDAY to listOf(
            ChoghadiyaNature.SHUBH, ChoghadiyaNature.ROG, ChoghadiyaNature.UDVEG, ChoghadiyaNature.CHAR,
            ChoghadiyaNature.LABH, ChoghadiyaNature.AMRIT, ChoghadiyaNature.KAAL, ChoghadiyaNature.SHUBH
        ),
        Calendar.FRIDAY to listOf(
            ChoghadiyaNature.CHAR, ChoghadiyaNature.LABH, ChoghadiyaNature.AMRIT, ChoghadiyaNature.KAAL,
            ChoghadiyaNature.SHUBH, ChoghadiyaNature.ROG, ChoghadiyaNature.UDVEG, ChoghadiyaNature.CHAR
        ),
        Calendar.SATURDAY to listOf(
            ChoghadiyaNature.KAAL, ChoghadiyaNature.SHUBH, ChoghadiyaNature.ROG, ChoghadiyaNature.UDVEG,
            ChoghadiyaNature.CHAR, ChoghadiyaNature.LABH, ChoghadiyaNature.AMRIT, ChoghadiyaNature.KAAL
        )
    )

    private val NIGHT_CHOGHADIYA_BY_WEEKDAY = mapOf(
        Calendar.SUNDAY to listOf(
            ChoghadiyaNature.SHUBH, ChoghadiyaNature.AMRIT, ChoghadiyaNature.CHAR, ChoghadiyaNature.ROG,
            ChoghadiyaNature.KAAL, ChoghadiyaNature.LABH, ChoghadiyaNature.UDVEG, ChoghadiyaNature.SHUBH
        ),
        Calendar.MONDAY to listOf(
            ChoghadiyaNature.CHAR, ChoghadiyaNature.ROG, ChoghadiyaNature.KAAL, ChoghadiyaNature.LABH,
            ChoghadiyaNature.UDVEG, ChoghadiyaNature.SHUBH, ChoghadiyaNature.AMRIT, ChoghadiyaNature.CHAR
        ),
        Calendar.TUESDAY to listOf(
            ChoghadiyaNature.KAAL, ChoghadiyaNature.LABH, ChoghadiyaNature.UDVEG, ChoghadiyaNature.SHUBH,
            ChoghadiyaNature.AMRIT, ChoghadiyaNature.CHAR, ChoghadiyaNature.ROG, ChoghadiyaNature.KAAL
        ),
        Calendar.WEDNESDAY to listOf(
            ChoghadiyaNature.UDVEG, ChoghadiyaNature.SHUBH, ChoghadiyaNature.AMRIT, ChoghadiyaNature.CHAR,
            ChoghadiyaNature.ROG, ChoghadiyaNature.KAAL, ChoghadiyaNature.LABH, ChoghadiyaNature.UDVEG
        ),
        Calendar.THURSDAY to listOf(
            ChoghadiyaNature.AMRIT, ChoghadiyaNature.CHAR, ChoghadiyaNature.ROG, ChoghadiyaNature.KAAL,
            ChoghadiyaNature.LABH, ChoghadiyaNature.UDVEG, ChoghadiyaNature.SHUBH, ChoghadiyaNature.AMRIT
        ),
        Calendar.FRIDAY to listOf(
            ChoghadiyaNature.ROG, ChoghadiyaNature.KAAL, ChoghadiyaNature.LABH, ChoghadiyaNature.UDVEG,
            ChoghadiyaNature.SHUBH, ChoghadiyaNature.AMRIT, ChoghadiyaNature.CHAR, ChoghadiyaNature.ROG
        ),
        Calendar.SATURDAY to listOf(
            ChoghadiyaNature.LABH, ChoghadiyaNature.UDVEG, ChoghadiyaNature.SHUBH, ChoghadiyaNature.AMRIT,
            ChoghadiyaNature.CHAR, ChoghadiyaNature.ROG, ChoghadiyaNature.KAAL, ChoghadiyaNature.LABH
        )
    )

    // Classical Rahu Kaal 1/8th daytime slot index (0-based) per weekday
    private val RAHU_KAAL_SLOT_INDEX = mapOf(
        Calendar.SUNDAY to 7,
        Calendar.MONDAY to 1,
        Calendar.TUESDAY to 6,
        Calendar.WEDNESDAY to 4,
        Calendar.THURSDAY to 5,
        Calendar.FRIDAY to 3,
        Calendar.SATURDAY to 2
    )

    // Classical Yamaganda Kaal 1/8th daytime slot index (0-based) per weekday
    private val YAMAGANDA_SLOT_INDEX = mapOf(
        Calendar.SUNDAY to 4,
        Calendar.MONDAY to 3,
        Calendar.TUESDAY to 2,
        Calendar.WEDNESDAY to 1,
        Calendar.THURSDAY to 0,
        Calendar.FRIDAY to 6,
        Calendar.SATURDAY to 5
    )

    // Classical Gulika Kaal 1/8th daytime slot index (0-based) per weekday
    private val GULIKA_SLOT_INDEX = mapOf(
        Calendar.SUNDAY to 6,
        Calendar.MONDAY to 5,
        Calendar.TUESDAY to 4,
        Calendar.WEDNESDAY to 3,
        Calendar.THURSDAY to 2,
        Calendar.FRIDAY to 1,
        Calendar.SATURDAY to 0
    )

    // Classical Vara Vela (weekday-specific caution slot among 8 daytime Choghadiyas, 0-based)
    private val VARA_VELA_SLOT_INDEX = mapOf(
        Calendar.SUNDAY to 3,
        Calendar.MONDAY to 6,
        Calendar.TUESDAY to 2,
        Calendar.WEDNESDAY to 5,
        Calendar.THURSDAY to 1,
        Calendar.FRIDAY to 4,
        Calendar.SATURDAY to 0
    )

    private val GOWRI_LABELS = listOf(
        "Uthi (Progress)", "Amirdha (Nectar)", "Rogam (Caution)", "Laabam (Gain)",
        "Dhanam (Wealth)", "Soolam (Obstacle)", "Visham (Avoid)", "Nallam (Favorable)"
    )

    fun computeDayReport(
        year: Int,
        monthOneBased: Int,
        day: Int,
        state: IndianState = IndianState.DELHI,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en"),
        nowMinutesFromMidnight: Int? = null,
        isTodayDate: Boolean = false
    ): ChoghadiyaHoraDayReport {
        val panchang = PanchangEngine.computeForDate(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel
        )

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val weekday = cal.get(Calendar.DAY_OF_WEEK)
        val weekdayLord = WEEKDAY_LORD[weekday] ?: Navagraha.SURYA

        val sunriseMin = parseTimeToMinutes(panchang.sunriseTime, defaultMin = 6 * 60)
        val sunsetMin = parseTimeToMinutes(panchang.sunsetTime, defaultMin = 18 * 60 + 15)
        val nextSunriseMin = sunriseMin + 24 * 60
        val daySpan = (sunsetMin - sunriseMin).coerceAtLeast(360)
        val nightSpan = (nextSunriseMin - sunsetMin).coerceAtLeast(360)

        val rahuSlotIdx = RAHU_KAAL_SLOT_INDEX[weekday] ?: 4
        val rahuStart = sunriseMin + ((daySpan * rahuSlotIdx) / 8.0).roundToInt()
        val rahuEnd = sunriseMin + ((daySpan * (rahuSlotIdx + 1)) / 8.0).roundToInt()

        val yamaSlotIdx = YAMAGANDA_SLOT_INDEX[weekday] ?: 3
        val yamaStart = sunriseMin + ((daySpan * yamaSlotIdx) / 8.0).roundToInt()
        val yamaEnd = sunriseMin + ((daySpan * (yamaSlotIdx + 1)) / 8.0).roundToInt()

        val gulikaSlotIdx = GULIKA_SLOT_INDEX[weekday] ?: 5
        val gulikaStart = sunriseMin + ((daySpan * gulikaSlotIdx) / 8.0).roundToInt()
        val gulikaEnd = sunriseMin + ((daySpan * (gulikaSlotIdx + 1)) / 8.0).roundToInt()

        val varaVelaIdx = VARA_VELA_SLOT_INDEX[weekday] ?: 3

        val solarNoon = (sunriseMin + sunsetMin) / 2
        val abhijitHalf = (daySpan / 30.0).roundToInt().coerceIn(20, 28)
        val abhijitStart = solarNoon - abhijitHalf
        val abhijitEnd = solarNoon + abhijitHalf

        // Classical Brahma Muhurat: 2 Muhurats (96 min) to 1 Muhurat (48 min) before Sunrise
        val brahmaStart = (sunriseMin - 96).coerceAtLeast(0)
        val brahmaEnd = (sunriseMin - 48).coerceAtLeast(brahmaStart + 30)

        // Godhuli (Twilight) Muhurat around Sunset (-12 min to +12 min)
        val godhuliStart = sunsetMin - 12
        val godhuliEnd = sunsetMin + 12

        // Nishita Kaal (Auspicious Midnight Window): exact midpoint of night +/- 24 min
        val nightMidpoint = (sunsetMin + nextSunriseMin) / 2
        val nishitaStart = nightMidpoint - 24
        val nishitaEnd = nightMidpoint + 24

        val effectiveNowMin = if (isTodayDate) {
            nowMinutesFromMidnight ?: currentClockMinutes()
        } else {
            -1
        }
        // Handle post-midnight hours belonging to previous Vedic night (00:00..sunrise) for live lookup
        val normalizedNowForVedicDay = when {
            effectiveNowMin < 0 -> -1
            effectiveNowMin < sunriseMin -> effectiveNowMin + 24 * 60
            else -> effectiveNowMin
        }

        val dayOrder = DAY_CHOGHADIYA_BY_WEEKDAY[weekday] ?: DAY_CHOGHADIYA_BY_WEEKDAY.getValue(Calendar.SUNDAY)
        val nightOrder = NIGHT_CHOGHADIYA_BY_WEEKDAY[weekday] ?: NIGHT_CHOGHADIYA_BY_WEEKDAY.getValue(Calendar.SUNDAY)

        val dayChoghadiyas = dayOrder.mapIndexed { idx, nature ->
            val start = sunriseMin + ((daySpan * idx) / 8.0).roundToInt()
            val end = sunriseMin + ((daySpan * (idx + 1)) / 8.0).roundToInt()
            val cautionLabel = when {
                idx == rahuSlotIdx -> "Rahu Kaal"
                idx == varaVelaIdx -> "Vara Vela"
                nature == ChoghadiyaNature.KAAL -> "Kaal Vela"
                idx == yamaSlotIdx -> "Yamaganda"
                else -> null
            }
            buildDetailedChoghadiya(
                indexOneBased = idx + 1,
                isDaytime = true,
                nature = nature,
                gowriName = GOWRI_LABELS[(idx + weekday) % GOWRI_LABELS.size],
                startMin = start,
                endMin = end,
                rahuStart = rahuStart,
                rahuEnd = rahuEnd,
                specialCaution = cautionLabel,
                nowVedicMin = normalizedNowForVedicDay
            )
        }

        val nightChoghadiyas = nightOrder.mapIndexed { idx, nature ->
            val start = sunsetMin + ((nightSpan * idx) / 8.0).roundToInt()
            val end = sunsetMin + ((nightSpan * (idx + 1)) / 8.0).roundToInt()
            buildDetailedChoghadiya(
                indexOneBased = idx + 1,
                isDaytime = false,
                nature = nature,
                gowriName = GOWRI_LABELS[(idx + weekday + 3) % GOWRI_LABELS.size],
                startMin = start,
                endMin = end,
                rahuStart = -1,
                rahuEnd = -1,
                specialCaution = if (nature == ChoghadiyaNature.KAAL) "Kaal Ratri" else null,
                nowVedicMin = normalizedNowForVedicDay
            )
        }

        // Compute 12 Daytime Horas + 12 Nighttime Horas starting with weekdayLord in Chaldean order
        val startSeqIdx = HORA_SEQUENCE.indexOf(weekdayLord).coerceAtLeast(0)
        val dayHoras = (0 until 12).map { hIdx ->
            val planet = HORA_SEQUENCE[(startSeqIdx + hIdx) % HORA_SEQUENCE.size]
            val start = sunriseMin + ((daySpan * hIdx) / 12.0).roundToInt()
            val end = sunriseMin + ((daySpan * (hIdx + 1)) / 12.0).roundToInt()
            buildPlanetaryHora(
                hourIndexOneBased = hIdx + 1,
                isDaytime = true,
                planet = planet,
                startMin = start,
                endMin = end,
                nowVedicMin = normalizedNowForVedicDay
            )
        }

        val nightHoras = (0 until 12).map { hIdx ->
            val planet = HORA_SEQUENCE[(startSeqIdx + 12 + hIdx) % HORA_SEQUENCE.size]
            val start = sunsetMin + ((nightSpan * hIdx) / 12.0).roundToInt()
            val end = sunsetMin + ((nightSpan * (hIdx + 1)) / 12.0).roundToInt()
            buildPlanetaryHora(
                hourIndexOneBased = hIdx + 13,
                isDaytime = false,
                planet = planet,
                startMin = start,
                endMin = end,
                nowVedicMin = normalizedNowForVedicDay
            )
        }

        val allChoghadiyas = dayChoghadiyas + nightChoghadiyas
        val allHoras = dayHoras + nightHoras

        // Build 24 clock-hour slots (00:00..23:00) for daily planning
        val hourlyPlanner = (0 until 24).map { hour24 ->
            val hourMidMin = hour24 * 60 + 30
            val vedicQueryMin = if (hourMidMin < sunriseMin) hourMidMin + 24 * 60 else hourMidMin
            val chog = allChoghadiyas.firstOrNull { vedicQueryMin in it.startMinutesFromMidnight until it.endMinutesFromMidnight }
                ?: allChoghadiyas.last()
            val hora = allHoras.firstOrNull { vedicQueryMin in it.startMinutesFromMidnight until it.endMinutesFromMidnight }
                ?: allHoras.last()

            val hourStart = hour24 * 60
            val hourEnd = (hour24 + 1) * 60
            val overlapsRahu = rangesOverlap(hourStart, hourEnd, rahuStart, rahuEnd)
            val overlapsAbhijit = rangesOverlap(hourStart, hourEnd, abhijitStart, abhijitEnd)
            val isDayHour = hourMidMin in sunriseMin until sunsetMin

            val compositeScore = computeCompositeScore(
                choghadiya = chog.nature,
                horaAuspiciousness = hora.auspiciousness,
                overlapsRahuKaal = overlapsRahu,
                overlapsAbhijit = overlapsAbhijit
            )
            val level = when {
                compositeScore >= AuspiciousnessLevel.PEAK_SHUBH.scoreFloor -> AuspiciousnessLevel.PEAK_SHUBH
                compositeScore >= AuspiciousnessLevel.SHUBH.scoreFloor -> AuspiciousnessLevel.SHUBH
                compositeScore >= AuspiciousnessLevel.NEUTRAL.scoreFloor -> AuspiciousnessLevel.NEUTRAL
                else -> AuspiciousnessLevel.ASHUBH
            }

            val tip = buildHourlyPlannerTip(chog, hora, overlapsRahu, overlapsAbhijit)
            HourlyAuspiciousnessSlot(
                hour24 = hour24,
                hourRangeLabel = "${formatClockMinutes(hourStart)} – ${formatClockMinutes(hourEnd)}",
                score = compositeScore,
                level = level,
                primaryChoghadiya = chog,
                primaryHora = hora,
                overlapsRahuKaal = overlapsRahu,
                overlapsAbhijit = overlapsAbhijit,
                isDaytimeHour = isDayHour,
                isCurrentHour = isTodayDate && effectiveNowMin in hourStart until hourEnd,
                plannerTip = tip
            )
        }

        val activeChog = allChoghadiyas.firstOrNull { it.isCurrentActive }
        val activeHora = allHoras.firstOrNull { it.isCurrentActive }
        val currentHourIdx = if (isTodayDate && effectiveNowMin >= 0) effectiveNowMin / 60 else 6
        val nextPeak = hourlyPlanner.firstOrNull {
            it.hour24 >= currentHourIdx && it.level == AuspiciousnessLevel.PEAK_SHUBH
        } ?: hourlyPlanner.firstOrNull {
            it.hour24 >= currentHourIdx && it.level == AuspiciousnessLevel.SHUBH
        } ?: hourlyPlanner.maxByOrNull { it.score }

        val auspiciousMuhurats = listOf(
            MuhuratTimingWindow(
                id = "brahma_muhurat",
                title = "Brahma Muhurat",
                subtitle = "Pre-Sunrise Sacred Hour",
                isAuspicious = true,
                isDaytime = false,
                startMinutesFromMidnight = brahmaStart,
                endMinutesFromMidnight = brahmaEnd,
                timeWindowLabel = "${formatClockMinutes(brahmaStart)} – ${formatClockMinutes(brahmaEnd)}",
                guidance = "Best for meditation, study, yoga, Sankalp, and spiritual clarity."
            ),
            MuhuratTimingWindow(
                id = "abhijit_muhurat",
                title = "Abhijit Muhurat",
                subtitle = "Midday Sovereign Muhurat",
                isAuspicious = true,
                isDaytime = true,
                startMinutesFromMidnight = abhijitStart,
                endMinutesFromMidnight = abhijitEnd,
                timeWindowLabel = "${formatClockMinutes(abhijitStart)} – ${formatClockMinutes(abhijitEnd)}",
                guidance = "Universally victorious midday window for key launches, signing deals, and starting journeys."
            ),
            MuhuratTimingWindow(
                id = "godhuli_muhurat",
                title = "Godhuli Muhurat",
                subtitle = "Sunset Auspicious Twilight",
                isAuspicious = true,
                isDaytime = true,
                startMinutesFromMidnight = godhuliStart,
                endMinutesFromMidnight = godhuliEnd,
                timeWindowLabel = "${formatClockMinutes(godhuliStart)} – ${formatClockMinutes(godhuliEnd)}",
                guidance = "Harmonious twilight Muhurat for evening Aarti, Griha rituals, and peaceful family starts."
            ),
            MuhuratTimingWindow(
                id = "nishita_muhurat",
                title = "Nishita Kaal",
                subtitle = "Midnight Sacred Muhurat",
                isAuspicious = true,
                isDaytime = false,
                startMinutesFromMidnight = nishitaStart,
                endMinutesFromMidnight = nishitaEnd,
                timeWindowLabel = "${formatClockMinutes(nishitaStart)} – ${formatClockMinutes(nishitaEnd)}",
                guidance = "Auspicious midnight Muhurat for Devi/Shiva worship, Mantra Japa, and deep contemplation."
            )
        )

        val kaalRatriSlot = nightChoghadiyas.firstOrNull { it.nature == ChoghadiyaNature.KAAL }
        val inauspiciousMuhurats = buildList {
            add(
                MuhuratTimingWindow(
                    id = "rahu_kaal",
                    title = "Rahu Kaal",
                    subtitle = "Primary Daytime Avoid Window",
                    isAuspicious = false,
                    isDaytime = true,
                    startMinutesFromMidnight = rahuStart,
                    endMinutesFromMidnight = rahuEnd,
                    timeWindowLabel = "${formatClockMinutes(rahuStart)} – ${formatClockMinutes(rahuEnd)}",
                    guidance = "Avoid starting new ventures, travel departures, or financial agreements."
                )
            )
            add(
                MuhuratTimingWindow(
                    id = "yamaganda_kaal",
                    title = "Yamaganda Kaal",
                    subtitle = "Inauspicious Daytime Span",
                    isAuspicious = false,
                    isDaytime = true,
                    startMinutesFromMidnight = yamaStart,
                    endMinutesFromMidnight = yamaEnd,
                    timeWindowLabel = "${formatClockMinutes(yamaStart)} – ${formatClockMinutes(yamaEnd)}",
                    guidance = "Postpone auspicious ceremonies and major initiatives during this 1/8th daytime span."
                )
            )
            add(
                MuhuratTimingWindow(
                    id = "gulika_kaal",
                    title = "Gulika Kaal",
                    subtitle = "Saturn Caution Window",
                    isAuspicious = false,
                    isDaytime = true,
                    startMinutesFromMidnight = gulikaStart,
                    endMinutesFromMidnight = gulikaEnd,
                    timeWindowLabel = "${formatClockMinutes(gulikaStart)} – ${formatClockMinutes(gulikaEnd)}",
                    guidance = "Actions started in Gulika tend to repeat; avoid risky commitments or disputes."
                )
            )
            kaalRatriSlot?.let { kr ->
                add(
                    MuhuratTimingWindow(
                        id = "kaal_ratri",
                        title = "Kaal Ratri",
                        subtitle = "Nighttime Caution Choghadiya",
                        isAuspicious = false,
                        isDaytime = false,
                        startMinutesFromMidnight = kr.startMinutesFromMidnight,
                        endMinutesFromMidnight = kr.endMinutesFromMidnight,
                        timeWindowLabel = kr.timeWindowLabel,
                        guidance = "Avoid launching auspicious nighttime ceremonies during Kaal Choghadiya."
                    )
                )
            }
        }

        return ChoghadiyaHoraDayReport(
            dateIso = "%04d-%02d-%02d".format(year, monthOneBased, day),
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            weekdayName = WEEKDAY_NAMES[weekday] ?: "Day",
            weekdayLord = weekdayLord,
            locationLabel = panchang.locationLabel,
            sunriseLabel = panchang.sunriseTime,
            sunsetLabel = panchang.sunsetTime,
            sunriseMinutes = sunriseMin,
            sunsetMinutes = sunsetMin,
            rahuKaalLabel = "${formatClockMinutes(rahuStart)} – ${formatClockMinutes(rahuEnd)}",
            yamagandaLabel = "${formatClockMinutes(yamaStart)} – ${formatClockMinutes(yamaEnd)}",
            gulikaKaalLabel = "${formatClockMinutes(gulikaStart)} – ${formatClockMinutes(gulikaEnd)}",
            abhijitLabel = "${formatClockMinutes(abhijitStart)} – ${formatClockMinutes(abhijitEnd)}",
            brahmaMuhuratLabel = "${formatClockMinutes(brahmaStart)} – ${formatClockMinutes(brahmaEnd)}",
            nishitaMuhuratLabel = "${formatClockMinutes(nishitaStart)} – ${formatClockMinutes(nishitaEnd)}",
            dayChoghadiyas = dayChoghadiyas,
            nightChoghadiyas = nightChoghadiyas,
            auspiciousMuhurats = auspiciousMuhurats,
            inauspiciousMuhurats = inauspiciousMuhurats,
            dayHoras = dayHoras,
            nightHoras = nightHoras,
            hourlyPlanner = hourlyPlanner,
            activeChoghadiya = activeChog,
            activeHora = activeHora,
            nextPeakWindow = nextPeak
        )
    }

    private fun buildDetailedChoghadiya(
        indexOneBased: Int,
        isDaytime: Boolean,
        nature: ChoghadiyaNature,
        gowriName: String,
        startMin: Int,
        endMin: Int,
        rahuStart: Int,
        rahuEnd: Int,
        specialCaution: String?,
        nowVedicMin: Int
    ): DetailedChoghadiyaSlot {
        val duration = (endMin - startMin).coerceAtLeast(1)
        val isActive = nowVedicMin in startMin until endMin
        val progress = if (isActive) ((nowVedicMin - startMin).toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
        val remaining = if (isActive) (endMin - nowVedicMin).coerceAtLeast(0) else 0
        val overlapsRahu = rahuStart >= 0 && rangesOverlap(startMin, endMin, rahuStart, rahuEnd)

        return DetailedChoghadiyaSlot(
            indexOneBased = indexOneBased,
            isDaytime = isDaytime,
            name = choghadiyaDisplayName(nature),
            nature = nature,
            rulingPlanet = choghadiyaRuler(nature),
            gowriName = gowriName,
            startMinutesFromMidnight = startMin,
            endMinutesFromMidnight = endMin,
            timeWindowLabel = "${formatClockMinutes(startMin)} – ${formatClockMinutes(endMin)}",
            durationMinutes = duration,
            overlapsRahuKaal = overlapsRahu,
            specialCautionTag = specialCaution,
            recommendedFor = choghadiyaRecommendation(nature),
            isCurrentActive = isActive,
            activeProgressFraction = progress,
            remainingMinutes = remaining
        )
    }

    private fun buildPlanetaryHora(
        hourIndexOneBased: Int,
        isDaytime: Boolean,
        planet: Navagraha,
        startMin: Int,
        endMin: Int,
        nowVedicMin: Int
    ): PlanetaryHoraSlot {
        val duration = (endMin - startMin).coerceAtLeast(1)
        val isActive = nowVedicMin in startMin until endMin
        val progress = if (isActive) ((nowVedicMin - startMin).toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
        val remaining = if (isActive) (endMin - nowVedicMin).coerceAtLeast(0) else 0
        val (level, bestFor, caution) = horaAttributes(planet)

        return PlanetaryHoraSlot(
            hourIndexOneBased = hourIndexOneBased,
            isDaytime = isDaytime,
            planet = planet,
            sanskritHoraTitle = "${planet.sanskritName} Hora (${planet.englishName})",
            auspiciousness = level,
            startMinutesFromMidnight = startMin,
            endMinutesFromMidnight = endMin,
            timeWindowLabel = "${formatClockMinutes(startMin)} – ${formatClockMinutes(endMin)}",
            durationMinutes = duration,
            bestActivities = bestFor,
            cautionNote = caution,
            isCurrentActive = isActive,
            activeProgressFraction = progress,
            remainingMinutes = remaining
        )
    }

    private fun computeCompositeScore(
        choghadiya: ChoghadiyaNature,
        horaAuspiciousness: AuspiciousnessLevel,
        overlapsRahuKaal: Boolean,
        overlapsAbhijit: Boolean
    ): Int {
        val chogBase = when (choghadiya) {
            ChoghadiyaNature.AMRIT -> 62
            ChoghadiyaNature.SHUBH -> 55
            ChoghadiyaNature.LABH -> 52
            ChoghadiyaNature.CHAR -> 42
            ChoghadiyaNature.UDVEG -> 24
            ChoghadiyaNature.ROG -> 18
            ChoghadiyaNature.KAAL -> 14
        }
        val horaBonus = when (horaAuspiciousness) {
            AuspiciousnessLevel.PEAK_SHUBH -> 34
            AuspiciousnessLevel.SHUBH -> 26
            AuspiciousnessLevel.NEUTRAL -> 18
            AuspiciousnessLevel.ASHUBH -> 8
        }
        var total = chogBase + horaBonus
        if (overlapsAbhijit) total += 12
        if (overlapsRahuKaal) total -= 28
        return total.coerceIn(5, 100)
    }

    private fun buildHourlyPlannerTip(
        chog: DetailedChoghadiyaSlot,
        hora: PlanetaryHoraSlot,
        overlapsRahuKaal: Boolean,
        overlapsAbhijit: Boolean
    ): String = when {
        overlapsRahuKaal -> "Rahu Kaal overlap — focus on routine work; postpone major agreements or launches."
        overlapsAbhijit && chog.nature.isAuspicious -> "Abhijit Muhurat + ${chog.name} & ${hora.planet.sanskritName} Hora — prime daily window for key decisions."
        chog.nature == ChoghadiyaNature.AMRIT -> "${chog.name} + ${hora.planet.sanskritName} Hora — excellent for launches, Puja, finance & important calls."
        chog.nature == ChoghadiyaNature.LABH -> "${chog.name} + ${hora.planet.sanskritName} Hora — strong window for business, deals, study & productivity."
        chog.nature == ChoghadiyaNature.SHUBH -> "${chog.name} + ${hora.planet.sanskritName} Hora — auspicious for ceremonies, family plans & creative starts."
        chog.nature == ChoghadiyaNature.CHAR -> "${chog.name} + ${hora.planet.sanskritName} Hora — ideal for travel, errands, meetings & dynamic tasks."
        else -> "${chog.name} Choghadiya (${hora.planet.sanskritName} Hora) — better suited for quiet review, cleanup & maintenance."
    }

    private fun choghadiyaDisplayName(nature: ChoghadiyaNature): String = when (nature) {
        ChoghadiyaNature.AMRIT -> "Amrit"
        ChoghadiyaNature.SHUBH -> "Shubh"
        ChoghadiyaNature.LABH -> "Labh"
        ChoghadiyaNature.CHAR -> "Char"
        ChoghadiyaNature.UDVEG -> "Udveg"
        ChoghadiyaNature.KAAL -> "Kaal"
        ChoghadiyaNature.ROG -> "Rog"
    }

    private fun choghadiyaRuler(nature: ChoghadiyaNature): Navagraha = when (nature) {
        ChoghadiyaNature.AMRIT -> Navagraha.CHANDRA
        ChoghadiyaNature.SHUBH -> Navagraha.GURU
        ChoghadiyaNature.LABH -> Navagraha.BUDHA
        ChoghadiyaNature.CHAR -> Navagraha.SHUKRA
        ChoghadiyaNature.UDVEG -> Navagraha.SURYA
        ChoghadiyaNature.KAAL -> Navagraha.SHANI
        ChoghadiyaNature.ROG -> Navagraha.MANGALA
    }

    private fun choghadiyaRecommendation(nature: ChoghadiyaNature): String = when (nature) {
        ChoghadiyaNature.AMRIT -> "All auspicious work, Puja, launches, contracts & financial milestones"
        ChoghadiyaNature.SHUBH -> "Ceremonies, family decisions, education, spiritual practice & gifting"
        ChoghadiyaNature.LABH -> "Business expansion, investments, study, skill-building & client pitches"
        ChoghadiyaNature.CHAR -> "Travel, journeys, vehicle movement, errands & active outreach"
        ChoghadiyaNature.UDVEG -> "Government paperwork or routine chores; avoid high-stress launches"
        ChoghadiyaNature.KAAL -> "Wealth-storage tasks only; avoid starting new auspicious ventures"
        ChoghadiyaNature.ROG -> "Rest, quiet review, or conflict resolution; avoid major new beginnings"
    }

    private fun horaAttributes(planet: Navagraha): Triple<AuspiciousnessLevel, String, String> = when (planet) {
        Navagraha.GURU -> Triple(
            AuspiciousnessLevel.PEAK_SHUBH,
            "Education, finance, Vivah talks, mentoring, legal & spiritual rituals",
            "Universally benefic planetary hour"
        )
        Navagraha.SHUKRA -> Triple(
            AuspiciousnessLevel.PEAK_SHUBH,
            "Design, art, hospitality, shopping, travel, romance & celebrations",
            "Highly harmonious for relationships & aesthetics"
        )
        Navagraha.BUDHA -> Triple(
            AuspiciousnessLevel.SHUBH,
            "Accounting, writing, coding, negotiations, learning & trade",
            "Ideal for analytical & communication work"
        )
        Navagraha.CHANDRA -> Triple(
            AuspiciousnessLevel.SHUBH,
            "Short travel, family care, wellness, gardening & gentle creative work",
            "Great for nurturing & flexible routines"
        )
        Navagraha.SURYA -> Triple(
            AuspiciousnessLevel.NEUTRAL,
            "Leadership, government filings, authority meetings & bold visibility",
            "Strong for administrative tasks; avoid ego friction"
        )
        Navagraha.MANGALA -> Triple(
            AuspiciousnessLevel.ASHUBH,
            "Workouts, property inspection, engineering & decisive physical effort",
            "Avoid delicate negotiations or marriage talks"
        )
        Navagraha.SHANI -> Triple(
            AuspiciousnessLevel.ASHUBH,
            "Deep solitary focus, auditing, cleaning, repairs & long-term planning",
            "Avoid starting celebratory or fast-turnaround ventures"
        )
        else -> Triple(AuspiciousnessLevel.NEUTRAL, "Routine tasks", "Standard transit hour")
    }

    private fun rangesOverlap(aStart: Int, aEnd: Int, bStart: Int, bEnd: Int): Boolean =
        aStart < bEnd && bStart < aEnd

    private fun currentClockMinutes(): Int {
        val now = Calendar.getInstance()
        return now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    }

    internal fun parseTimeToMinutes(label: String, defaultMin: Int): Int {
        val cleaned = label.trim().uppercase()
        val match = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)?""").find(cleaned) ?: return defaultMin
        val rawHour = match.groupValues[1].toIntOrNull() ?: return defaultMin
        val minute = match.groupValues[2].toIntOrNull() ?: 0
        val meridiem = match.groupValues[3]
        val hour24 = when (meridiem) {
            "AM" -> if (rawHour == 12) 0 else rawHour
            "PM" -> if (rawHour == 12) 12 else rawHour + 12
            else -> rawHour
        }.coerceIn(0, 23)
        return hour24 * 60 + minute.coerceIn(0, 59)
    }

    internal fun formatClockMinutes(totalMinutes: Int): String {
        val wrapped = ((totalMinutes % (24 * 60)) + (24 * 60)) % (24 * 60)
        val h24 = wrapped / 60
        val min = wrapped % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "%02d:%02d %s".format(h12, min, amPm)
    }
}
