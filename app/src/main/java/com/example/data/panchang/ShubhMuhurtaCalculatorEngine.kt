package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.PanchangLocalization
import com.example.localization.IndianLanguage
import java.util.Calendar
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class MuhuratTimePreference(val id: String, val label: String) {
    ANY("any", "All Day"),
    MORNING("morning", "Morning"),
    MIDDAY("midday", "Midday"),
    EVENING("evening", "Evening"),
    NIGHT("night", "Night")
}

enum class MuhuratGrade(val label: String, val minScore: Int) {
    SARVARTHA_UTTAM("Sarvartha Uttam", 85),
    UTTAM("Uttam", 72),
    SHUBH("Shubh", 58),
    MADHYAM("Madhyam", 0);

    companion object {
        fun fromScore(score: Int): MuhuratGrade = entries.first { score >= it.minScore }
    }
}

data class AuspiciousIntradaySlot(
    val id: String,
    val label: String,
    val startMinIst: Int,
    val endMinIst: Int,
    val timeRangeLabel: String,
    val choghadiyaName: String,
    val horaPlanet: String,
    val lagnaHint: String,
    val timeBucket: MuhuratTimePreference,
    val avoidsInauspiciousKaal: Boolean
)

data class MuhuratCriterionBreakdown(
    val criterion: String,
    val detail: String,
    val isFavorable: Boolean,
    val scoreDelta: Int
)

data class MuhuratCalculationResult(
    val dateIso: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val weekdayName: String,
    val ceremony: MuhuratCeremony,
    val score: Int,
    val grade: MuhuratGrade,
    val tithiSummary: String,
    val nakshatraSummary: String,
    val yogaSummary: String,
    val karanaSummary: String,
    val masaAndPaksha: String,
    val sunriseTime: String,
    val sunsetTime: String,
    val abhijitWindow: String,
    val avoidRahuKaal: String,
    val avoidYamagandaKaal: String,
    val avoidGulikaKaal: String,
    val auspiciousSlots: List<AuspiciousIntradaySlot>,
    val ruleBreakdowns: List<MuhuratCriterionBreakdown>,
    val personalAlignmentNote: String?,
    val ceremonyGuidance: String,
    val regionalAlmanacNote: String,
    val ephemerisSummary: String = "",
    val grahaHighlights: List<String> = emptyList(),
    val isGuruCombust: Boolean = false,
    val isShukraCombust: Boolean = false
)

/**
 * Specialized Vedic Shubh Muhurta Calculator for:
 * - Weddings (Vivah Sanskar)
 * - Housewarming (Griha Pravesh)
 * - Business Openings (Vyapar / Office Arambha)
 * - Optional secondary Sanskars (Vehicle, Namakaran, Annaprashan)
 *
 * Computes date-level Panchang Shuddhi (Tithi, Nakshatra, Vara, Yoga, Karana),
 * optional Janma Nakshatra Tara Bala & Rashi Chandra Bala alignment, and exact
 * location-anchored intraday auspicious slots by intersecting Choghadiya/Abhijit/Godhuli
 * timings while mathematically excluding local Rahu Kaal, Yamaganda Kaal, and Gulika Kaal.
 */
object ShubhMuhurtaCalculatorEngine {

    val PRIMARY_CEREMONIES: List<MuhuratCeremony> = listOf(
        MuhuratCeremony.GRIHA_PRAVESH,
        MuhuratCeremony.VEHICLE_PURCHASE,
        MuhuratCeremony.VIVAH
    )

    // Classical Muhurta Chintamani Nakshatra suitability indices (0=Ashwini .. 26=Revati)
    private val VIVAH_TOP_NAKSHATRAS = setOf(3, 4, 11, 12, 14, 16, 20, 25, 26)
    private val GRIHA_PRAVESH_TOP_NAKSHATRAS = setOf(3, 4, 7, 11, 13, 16, 20, 22, 25, 26)
    private val VEHICLE_PURCHASE_TOP_NAKSHATRAS = setOf(0, 3, 6, 7, 12, 13, 14, 16, 21, 22, 26)
    private val BUSINESS_TOP_NAKSHATRAS = setOf(0, 6, 7, 11, 12, 13, 14, 16, 20, 21, 22, 26)

    private val RIKTA_TITHI_NUMBERS = setOf(4, 9, 14)

    // Inauspicious Nitya Yogas to penalize (0-based: Atiganda=5, Shoola=8, Ganda=9, Vyaghata=12, Vajra=14, Vyatipata=16, Parigha=18, Vaidhriti=26)
    private val CAUTION_YOGA_INDICES = setOf(5, 8, 9, 12, 14, 16, 18, 26)

    // Shubh Yogas with extra auspicious strength (Preeti=1, Ayushman=2, Saubhagya=3, Shobhana=4, Sukarma=6, Dhriti=7, Vriddhi=10, Siddhi=15, Shiva=19, Siddha=20, Sadhya=21, Shubha=22, Brahma=24, Indra=25)
    private val BENEFICIAL_YOGA_INDICES = setOf(1, 2, 3, 4, 6, 7, 10, 15, 19, 20, 21, 22, 24, 25)

    private val DAY_CHOGHADIYA_ORDER = mapOf(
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

    private val NIGHT_CHOGHADIYA_ORDER = mapOf(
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

    private val HORA_PLANETS = listOf(
        "Surya (Sun)",
        "Shukra (Venus)",
        "Budha (Mercury)",
        "Chandra (Moon)",
        "Shani (Saturn)",
        "Guru (Jupiter)",
        "Mangal (Mars)"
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

    fun calculateMuhurats(
        startYear: Int,
        startMonth: Int,
        startDay: Int,
        ceremony: MuhuratCeremony,
        language: IndianLanguage,
        state: IndianState,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null,
        almanacName: String = "Drik Siddhanta",
        daysToScan: Int = 30,
        timePreference: MuhuratTimePreference = MuhuratTimePreference.ANY,
        includePersonalMatch: Boolean = false,
        userRashi: VedicRashi = VedicRashi.MESHA,
        userNakshatraIndex: Int = 0,
        minScoreThreshold: Int = 55,
        maxResults: Int = 12
    ): List<MuhuratCalculationResult> {
        val safeDays = daysToScan.coerceIn(7, 120)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, startYear)
            set(Calendar.MONTH, startMonth - 1)
            set(Calendar.DAY_OF_MONTH, startDay)
        }

        val allEvaluated = mutableListOf<MuhuratCalculationResult>()

        for (offset in 0 until safeDays) {
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH) + 1
            val d = cal.get(Calendar.DAY_OF_MONTH)
            val dow = cal.get(Calendar.DAY_OF_WEEK)

            val panchang = PanchangEngine.computeForDate(
                year = y,
                monthOneBased = m,
                day = d,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude,
                locationLabel = locationLabel
            )

            val result = evaluateSingleDate(
                year = y,
                month = m,
                day = d,
                dayOfWeek = dow,
                panchang = panchang,
                ceremony = ceremony,
                language = language,
                state = state,
                almanacName = almanacName,
                timePreference = timePreference,
                includePersonalMatch = includePersonalMatch,
                userRashi = userRashi,
                userNakshatraIndex = userNakshatraIndex
            )
            allEvaluated.add(result)
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        val matching = allEvaluated
            .filter { it.score >= minScoreThreshold && it.auspiciousSlots.isNotEmpty() }
            .sortedWith(compareByDescending<MuhuratCalculationResult> { it.score }.thenBy { it.dateIso })

        return if (matching.isNotEmpty()) {
            matching.take(maxResults)
        } else {
            allEvaluated
                .filter { it.auspiciousSlots.isNotEmpty() }
                .sortedByDescending { it.score }
                .take(maxResults.coerceAtMost(4))
        }
    }

    fun evaluateSingleDate(
        year: Int,
        month: Int,
        day: Int,
        dayOfWeek: Int,
        panchang: PanchangInfo,
        ceremony: MuhuratCeremony,
        language: IndianLanguage,
        state: IndianState,
        almanacName: String,
        timePreference: MuhuratTimePreference = MuhuratTimePreference.ANY,
        includePersonalMatch: Boolean = false,
        userRashi: VedicRashi = VedicRashi.MESHA,
        userNakshatraIndex: Int = 0
    ): MuhuratCalculationResult {
        val breakdowns = mutableListOf<MuhuratCriterionBreakdown>()
        var score = 46 // Neutral astronomical baseline

        val isShukla = panchang.tithiIndex < 15
        val isAmavasya = panchang.tithiIndex == 29
        val isRikta = panchang.tithiNumber in RIKTA_TITHI_NUMBERS

        // 1. Tithi Shuddhi
        val tithiFavored = panchang.tithiNumber in ceremony.favoredTithiNumbers && !isAmavasya
        val tithiDelta = when {
            isAmavasya -> -26
            isRikta -> -16
            tithiFavored && isShukla -> 18
            tithiFavored -> 13
            isShukla -> 6
            else -> 0
        }
        score += tithiDelta
        breakdowns.add(
            MuhuratCriterionBreakdown(
                criterion = "Tithi Shuddhi",
                detail = when {
                    isAmavasya -> "${panchang.tithiName} (Amavasya avoided for $ceremonyLabel)"
                    isRikta -> "${panchang.tithiName} is Rikta Tithi (traditionally avoided)"
                    tithiFavored && isShukla -> "${panchang.tithiName} · ${panchang.pakshaName} (Highly auspicious)"
                    tithiFavored -> "${panchang.tithiName} · ${panchang.pakshaName} (Favorable)"
                    else -> "${panchang.tithiName} · ${panchang.pakshaName} (Neutral)"
                },
                isFavorable = tithiDelta > 0,
                scoreDelta = tithiDelta
            )
        )

        // 2. Nakshatra Bala (ceremony-specific classical rules)
        val favoredNaks = favoredNakshatrasFor(ceremony)
        val nakFavored = panchang.nakshatraIndex in favoredNaks
        val isPushyaVivahCaution = ceremony == MuhuratCeremony.VIVAH && panchang.nakshatraIndex == 7
        val nakDelta = when {
            isPushyaVivahCaution -> -12
            nakFavored -> 20
            else -> -4
        }
        score += nakDelta
        breakdowns.add(
            MuhuratCriterionBreakdown(
                criterion = "Nakshatra Bala",
                detail = when {
                    isPushyaVivahCaution -> "${panchang.nakshatraName} (Shubh for Business/Home, traditionally avoided for Vivah)"
                    nakFavored -> "${panchang.nakshatraName} Pada ${panchang.nakshatraPada} (Favored for ${ceremony.title})"
                    else -> "${panchang.nakshatraName} Pada ${panchang.nakshatraPada} (Moderate)"
                },
                isFavorable = nakDelta > 0,
                scoreDelta = nakDelta
            )
        )

        // 3. Vara Shuddhi (Weekday)
        val varaFavored = dayOfWeek in ceremony.favoredWeekdays
        val varaDisfavored = when (ceremony) {
            MuhuratCeremony.VIVAH, MuhuratCeremony.GRIHA_PRAVESH -> dayOfWeek == Calendar.TUESDAY
            MuhuratCeremony.VEHICLE_PURCHASE -> dayOfWeek == Calendar.TUESDAY || dayOfWeek == Calendar.SATURDAY
            else -> false
        }
        val varaDelta = when {
            varaDisfavored -> -10
            varaFavored -> 12
            else -> 3
        }
        score += varaDelta
        val weekdayLabel = WEEKDAY_NAMES[dayOfWeek] ?: "Day"
        breakdowns.add(
            MuhuratCriterionBreakdown(
                criterion = "Vara Shuddhi",
                detail = when {
                    varaDisfavored -> "$weekdayLabel (Tuesday generally avoided for Vivah & Griha Pravesh)"
                    varaFavored -> "$weekdayLabel (Auspicious weekday)"
                    else -> "$weekdayLabel (Acceptable with Shubh Lagna)"
                },
                isFavorable = varaDelta > 0,
                scoreDelta = varaDelta
            )
        )

        // 4. Yoga & Karana Shuddhi
        val vishtiBhadra = (panchang.karanaIndex in 1..56 && ((panchang.karanaIndex - 1) % 7 == 6)) ||
            panchang.karanaIndex in 57..59
        val cautionYoga = panchang.yogaIndex in CAUTION_YOGA_INDICES
        val goodYoga = panchang.yogaIndex in BENEFICIAL_YOGA_INDICES
        val ykDelta = (if (goodYoga) 8 else if (cautionYoga) -10 else 2) + (if (vishtiBhadra) -10 else 4)
        score += ykDelta
        breakdowns.add(
            MuhuratCriterionBreakdown(
                criterion = "Yoga & Karana",
                detail = buildString {
                    append(panchang.yogaName)
                    if (cautionYoga) append(" (Caution)")
                    append(" · ")
                    append(panchang.karanaName)
                    if (vishtiBhadra) append(" (Bhadra/Amavasya Karana)")
                },
                isFavorable = ykDelta >= 4,
                scoreDelta = ykDelta
            )
        )

        // 5. Solar Transit Advisory (Kharmas for Vivah / Griha Pravesh when Sun is in Dhanu/Meena)
        val sunSignIdx = ((panchang.sunSiderealLonDeg / 30.0).toInt()).coerceIn(0, 11)
        val isKharmas = sunSignIdx == 8 || sunSignIdx == 11 // Dhanu or Meena
        if ((ceremony == MuhuratCeremony.VIVAH || ceremony == MuhuratCeremony.GRIHA_PRAVESH) && isKharmas) {
            score -= 8
            breakdowns.add(
                MuhuratCriterionBreakdown(
                    criterion = "Solar Masa Check",
                    detail = "${panchang.sunRashiName} transit (Kharmas advisory in North/East Panjikas — confirm regional custom)",
                    isFavorable = false,
                    scoreDelta = -8
                )
            )
        } else {
            score += 4
            breakdowns.add(
                MuhuratCriterionBreakdown(
                    criterion = "Solar Masa Check",
                    detail = "Sun in ${panchang.sunRashiName} (Clear solar transit)",
                    isFavorable = true,
                    scoreDelta = 4
                )
            )
        }

        // 5b. Vedic Ephemeris (Lahiri-Sidereal Planetary Positions & Guru/Shukra Combustion)
        val dailyPositions = PlanetaryPositionsEngine.computeDailyPositions(
            year = year,
            monthOneBased = month,
            day = day,
            hourIst = 6.5,
            language = language
        )
        val sunPos = dailyPositions.first { it.graha == Navagraha.SURYA }
        val moonPos = dailyPositions.first { it.graha == Navagraha.CHANDRA }
        val guruPos = dailyPositions.first { it.graha == Navagraha.GURU }
        val shukraPos = dailyPositions.first { it.graha == Navagraha.SHUKRA }
        val budhaPos = dailyPositions.first { it.graha == Navagraha.BUDHA }
        val mangalaPos = dailyPositions.first { it.graha == Navagraha.MANGALA }

        val guruElongation = angularSeparationDeg(sunPos.siderealLongitudeDeg, guruPos.siderealLongitudeDeg)
        val shukraElongation = angularSeparationDeg(sunPos.siderealLongitudeDeg, shukraPos.siderealLongitudeDeg)
        val guruCombust = guruElongation < 11.0
        val shukraCombust = shukraElongation < 10.0

        val ephemerisDelta = when (ceremony) {
            MuhuratCeremony.VIVAH -> {
                var d = 0
                if (guruCombust) d -= 16 else if (guruPos.dignity == PlanetaryDignity.EXALTED || guruPos.dignity == PlanetaryDignity.OWN_SIGN) d += 6
                if (shukraCombust) d -= 16 else if (shukraPos.dignity == PlanetaryDignity.EXALTED || shukraPos.dignity == PlanetaryDignity.OWN_SIGN) d += 6
                if (moonPos.dignity == PlanetaryDignity.EXALTED || moonPos.dignity == PlanetaryDignity.OWN_SIGN) d += 4
                if (!guruCombust && !shukraCombust && d == 0) d += 4
                d
            }
            MuhuratCeremony.GRIHA_PRAVESH -> {
                var d = 0
                if (guruCombust) d -= 10
                if (shukraCombust) d -= 8
                if (guruPos.dignity == PlanetaryDignity.EXALTED || guruPos.dignity == PlanetaryDignity.OWN_SIGN) d += 5
                if (mangalaPos.dignity == PlanetaryDignity.DEBILITATED) d -= 4
                if (!guruCombust && !shukraCombust && d == 0) d += 4
                d
            }
            MuhuratCeremony.VEHICLE_PURCHASE -> {
                var d = 0
                if (shukraCombust) d -= 6
                if (shukraPos.dignity == PlanetaryDignity.EXALTED || shukraPos.dignity == PlanetaryDignity.OWN_SIGN) d += 6
                if (budhaPos.dignity == PlanetaryDignity.EXALTED || budhaPos.dignity == PlanetaryDignity.OWN_SIGN) d += 4
                if (moonPos.dignity == PlanetaryDignity.DEBILITATED) d -= 6
                if (!shukraCombust && d == 0) d += 4
                d
            }
            else -> {
                if (guruPos.dignity == PlanetaryDignity.EXALTED || guruPos.dignity == PlanetaryDignity.OWN_SIGN) 5 else 2
            }
        }
        score += ephemerisDelta

        val grahaHighlights = buildList {
            add("Su ${sunPos.rashi.sanskritName} ${sunPos.formattedDegree()}")
            add("Mo ${moonPos.rashi.sanskritName} ${moonPos.formattedDegree()}")
            add("Ju ${guruPos.rashi.sanskritName} ${guruPos.formattedDegree()}" + if (guruCombust) " (Asta)" else "")
            add("Ve ${shukraPos.rashi.sanskritName} ${shukraPos.formattedDegree()}" + if (shukraCombust) " (Asta)" else "")
        }
        val ephemerisStatusNote = when {
            guruCombust && shukraCombust -> "Guru Asta & Shukra Asta (both combust near Sun — avoid Vivah/Griha Pravesh)"
            guruCombust -> "Guru Tara Asta (${"%.1f".format(guruElongation)}° from Sun) · caution for Vivah/Griha Pravesh"
            shukraCombust -> "Shukra Tara Asta (${"%.1f".format(shukraElongation)}° from Sun) · caution for Vivah/Vehicle"
            else -> "Guru & Shukra Udaya (Clear & uncombust) · Lahiri Nirayana ephemeris verified"
        }
        val ephemerisSummary = "${grahaHighlights.joinToString(" · ")}"
        breakdowns.add(
            MuhuratCriterionBreakdown(
                criterion = "Vedic Ephemeris (Graha Shuddhi)",
                detail = "$ephemerisStatusNote | $ephemerisSummary",
                isFavorable = ephemerisDelta > 0,
                scoreDelta = ephemerisDelta
            )
        )

        // 6. Optional Personal Tara Bala & Chandra Bala Match
        var personalNote: String? = null
        if (includePersonalMatch) {
            val kundali = PanchangSuiteEngine.computeKundaliCompatibility(
                year = year,
                monthOneBased = month,
                day = day,
                userRashi = userRashi,
                userNakshatraIndex = userNakshatraIndex,
                language = language,
                state = state
            )
            val personalDelta = when {
                kundali.isTaraAuspicious && kundali.isChandraAuspicious -> 10
                kundali.isTaraAuspicious || kundali.isChandraAuspicious -> 4
                else -> -12
            }
            score += personalDelta
            personalNote = "${userRashi.sanskritName} (${kundali.userNakshatraName}): " +
                "Tara ${kundali.taraBalaNumber}/9 · Chandra House ${kundali.chandraBalaHouse}"
            breakdowns.add(
                MuhuratCriterionBreakdown(
                    criterion = "Personal Tara & Chandra Bala",
                    detail = "${kundali.taraBalaName} · ${kundali.chandraBalaLabel}",
                    isFavorable = personalDelta > 0,
                    scoreDelta = personalDelta
                )
            )
        }

        val clampedScore = score.coerceIn(15, 99)
        val slots = computeAuspiciousIntradaySlots(
            panchang = panchang,
            dayOfWeek = dayOfWeek,
            ceremony = ceremony,
            timePreference = timePreference
        )

        val guidance = buildCeremonyGuidance(
            ceremony = ceremony,
            panchang = panchang,
            slots = slots,
            isKharmas = isKharmas
        )

        return MuhuratCalculationResult(
            dateIso = panchang.dateIso,
            year = year,
            month = month,
            day = day,
            weekdayName = weekdayLabel,
            ceremony = ceremony,
            score = clampedScore,
            grade = MuhuratGrade.fromScore(clampedScore),
            tithiSummary = "${panchang.tithiName} (until ${panchang.tithiEndTimeIst})",
            nakshatraSummary = "${panchang.nakshatraName} · Pada ${panchang.nakshatraPada} (until ${panchang.nakshatraEndTimeIst})",
            yogaSummary = "${panchang.yogaName} (until ${panchang.yogaEndTimeIst})",
            karanaSummary = panchang.karanaName,
            masaAndPaksha = "${panchang.hinduMasaName} · ${panchang.pakshaName}",
            sunriseTime = panchang.sunriseTime,
            sunsetTime = panchang.sunsetTime,
            abhijitWindow = panchang.abhijitMuhurat,
            avoidRahuKaal = panchang.rahuKaal,
            avoidYamagandaKaal = panchang.yamagandaKaal,
            avoidGulikaKaal = panchang.gulikaKaal,
            auspiciousSlots = slots,
            ruleBreakdowns = breakdowns,
            personalAlignmentNote = personalNote,
            ceremonyGuidance = guidance,
            regionalAlmanacNote = "$almanacName · ${panchang.locationLabel} (${panchang.coordinatesLabel})",
            ephemerisSummary = ephemerisSummary,
            grahaHighlights = grahaHighlights,
            isGuruCombust = guruCombust,
            isShukraCombust = shukraCombust
        )
    }

    /**
     * Computes intraday auspicious intervals for a location-specific Panchang day by
     * intersecting ceremony-suited Lagna, Abhijit, Godhuli, and Choghadiya windows while
     * mathematically subtracting Rahu Kaal, Yamaganda Kaal, and Gulika Kaal.
     */
    fun computeAuspiciousIntradaySlots(
        panchang: PanchangInfo,
        dayOfWeek: Int,
        ceremony: MuhuratCeremony,
        timePreference: MuhuratTimePreference = MuhuratTimePreference.ANY
    ): List<AuspiciousIntradaySlot> {
        val sunriseMin = parseSingleTimeIstMinutes(panchang.sunriseTime) ?: (6 * 60 + 15)
        val sunsetMin = parseSingleTimeIstMinutes(panchang.sunsetTime) ?: (17 * 60 + 50)
        val daytimeLen = (sunsetMin - sunriseMin).coerceAtLeast(360)
        val daySlotLen = daytimeLen / 8.0
        val nightSlotLen = ((24 * 60 - sunsetMin) + sunriseMin) / 8.0

        val avoidIntervals = listOfNotNull(
            parseRangeIstMinutes(panchang.rahuKaal),
            parseRangeIstMinutes(panchang.yamagandaKaal),
            parseRangeIstMinutes(panchang.gulikaKaal)
        )

        val dayOrder = DAY_CHOGHADIYA_ORDER[dayOfWeek] ?: DAY_CHOGHADIYA_ORDER.getValue(Calendar.SUNDAY)
        val nightOrder = NIGHT_CHOGHADIYA_ORDER[dayOfWeek] ?: NIGHT_CHOGHADIYA_ORDER.getValue(Calendar.SUNDAY)

        val startPlanetIdx = when (dayOfWeek) {
            Calendar.SUNDAY -> 0
            Calendar.MONDAY -> 3
            Calendar.TUESDAY -> 6
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 1
            Calendar.SATURDAY -> 4
            else -> 0
        }

        val allowedChoghadiya = if (ceremony == MuhuratCeremony.BUSINESS_LAUNCH) {
            setOf(ChoghadiyaNature.AMRIT, ChoghadiyaNature.SHUBH, ChoghadiyaNature.LABH, ChoghadiyaNature.CHAR)
        } else {
            setOf(ChoghadiyaNature.AMRIT, ChoghadiyaNature.SHUBH, ChoghadiyaNature.LABH)
        }

        val candidates = mutableListOf<AuspiciousIntradaySlot>()

        // 1. Abhijit Muhurat (skip Wednesday per classical business/travel rule, still subtract Rahu/Yamaganda/Gulika)
        parseRangeIstMinutes(panchang.abhijitMuhurat)?.let { (aStart, aEnd) ->
            if (dayOfWeek != Calendar.WEDNESDAY) {
                subtractIntervals(aStart, aEnd, avoidIntervals).forEachIndexed { idx, (s, e) ->
                    if (e - s >= 15) {
                        candidates.add(
                            AuspiciousIntradaySlot(
                                id = "abhijit_${panchang.dateIso}_$idx",
                                label = "Abhijit Muhurat (Midday Golden Window)",
                                startMinIst = s,
                                endMinIst = e,
                                timeRangeLabel = "${formatIstMinutes(s)} – ${formatIstMinutes(e)}",
                                choghadiyaName = "Abhijit",
                                horaPlanet = HORA_PLANETS[(startPlanetIdx + 5) % HORA_PLANETS.size],
                                lagnaHint = ceremonyLagnaHint(ceremony, MuhuratTimePreference.MIDDAY),
                                timeBucket = MuhuratTimePreference.MIDDAY,
                                avoidsInauspiciousKaal = true
                            )
                        )
                    }
                }
            }
        }

        // 2. Daytime Choghadiya windows minus Rahu/Yamaganda/Gulika
        for (i in 0 until 8) {
            val nature = dayOrder[i]
            if (nature !in allowedChoghadiya) continue
            val rawStart = (sunriseMin + i * daySlotLen).roundToInt()
            val rawEnd = (sunriseMin + (i + 1) * daySlotLen).roundToInt()
            val hora = HORA_PLANETS[(startPlanetIdx + i) % HORA_PLANETS.size]

            subtractIntervals(rawStart, rawEnd, avoidIntervals).forEachIndexed { idx, (s, e) ->
                if (e - s >= 18) {
                    val mid = (s + e) / 2
                    val bucket = when {
                        mid < sunriseMin + (daytimeLen * 0.42) -> MuhuratTimePreference.MORNING
                        mid < sunriseMin + (daytimeLen * 0.72) -> MuhuratTimePreference.MIDDAY
                        else -> MuhuratTimePreference.EVENING
                    }
                    candidates.add(
                        AuspiciousIntradaySlot(
                            id = "day_${panchang.dateIso}_${i}_$idx",
                            label = "${nature.label} · ${bucket.label}",
                            startMinIst = s,
                            endMinIst = e,
                            timeRangeLabel = "${formatIstMinutes(s)} – ${formatIstMinutes(e)}",
                            choghadiyaName = nature.name.lowercase().replaceFirstChar { it.uppercase() },
                            horaPlanet = hora,
                            lagnaHint = ceremonyLagnaHint(ceremony, bucket),
                            timeBucket = bucket,
                            avoidsInauspiciousKaal = true
                        )
                    )
                }
            }
        }

        // 3. Godhuli Muhurat around sunset (especially prized for Vivah & evening Business/Puja)
        val godhuliStart = sunsetMin - 12
        val godhuliEnd = sunsetMin + 12
        subtractIntervals(godhuliStart, godhuliEnd, avoidIntervals).forEachIndexed { idx, (s, e) ->
            if (e - s >= 15) {
                candidates.add(
                    AuspiciousIntradaySlot(
                        id = "godhuli_${panchang.dateIso}_$idx",
                        label = "Godhuli Muhurat (Sunset Twilight)",
                        startMinIst = s,
                        endMinIst = e,
                        timeRangeLabel = "${formatIstMinutes(s)} – ${formatIstMinutes(e)}",
                        choghadiyaName = "Godhuli",
                        horaPlanet = HORA_PLANETS[(startPlanetIdx + 10) % HORA_PLANETS.size],
                        lagnaHint = ceremonyLagnaHint(ceremony, MuhuratTimePreference.EVENING),
                        timeBucket = MuhuratTimePreference.EVENING,
                        avoidsInauspiciousKaal = true
                    )
                )
            }
        }

        // 4. First 4 Nighttime Choghadiya slots (essential for Vivah Saptapadi / Lagna)
        for (i in 0 until 4) {
            val nature = nightOrder[i]
            if (nature !in allowedChoghadiya) continue
            val rawStart = (sunsetMin + i * nightSlotLen).roundToInt()
            val rawEnd = (sunsetMin + (i + 1) * nightSlotLen).roundToInt()
            val hora = HORA_PLANETS[(startPlanetIdx + 8 + i) % HORA_PLANETS.size]
            candidates.add(
                AuspiciousIntradaySlot(
                    id = "night_${panchang.dateIso}_$i",
                    label = "${nature.label} · Night Lagna",
                    startMinIst = rawStart % 1440,
                    endMinIst = rawEnd % 1440,
                    timeRangeLabel = "${formatIstMinutes(rawStart)} – ${formatIstMinutes(rawEnd)}",
                    choghadiyaName = nature.name.lowercase().replaceFirstChar { it.uppercase() },
                    horaPlanet = hora,
                    lagnaHint = ceremonyLagnaHint(ceremony, MuhuratTimePreference.NIGHT),
                    timeBucket = MuhuratTimePreference.NIGHT,
                    avoidsInauspiciousKaal = true
                )
            )
        }

        val filtered = when (timePreference) {
            MuhuratTimePreference.ANY -> {
                if (ceremony == MuhuratCeremony.VIVAH) {
                    candidates
                } else {
                    // For Griha Pravesh & Business Opening default view, prioritize daytime/evening first
                    candidates.sortedBy { if (it.timeBucket == MuhuratTimePreference.NIGHT) 1 else 0 }
                }
            }
            else -> candidates.filter { it.timeBucket == timePreference }
        }

        return filtered.distinctBy { it.timeRangeLabel }.take(6)
    }

    internal fun subtractIntervals(
        start: Int,
        end: Int,
        avoidList: List<Pair<Int, Int>>
    ): List<Pair<Int, Int>> {
        if (end <= start) return emptyList()
        var remaining = listOf(start to end)
        for ((aStart, aEnd) in avoidList) {
            if (aEnd <= aStart) continue
            val next = mutableListOf<Pair<Int, Int>>()
            for ((rStart, rEnd) in remaining) {
                if (aEnd <= rStart || aStart >= rEnd) {
                    next.add(rStart to rEnd)
                } else {
                    if (aStart > rStart) {
                        next.add(rStart to min(rEnd, aStart))
                    }
                    if (aEnd < rEnd) {
                        next.add(max(rStart, aEnd) to rEnd)
                    }
                }
            }
            remaining = next
        }
        return remaining.filter { it.second > it.first }
    }

    internal fun parseRangeIstMinutes(rangeLabel: String): Pair<Int, Int>? {
        val parts = rangeLabel.split("–", "-", "to").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.size < 2) return null
        val s = parseSingleTimeIstMinutes(parts[0]) ?: return null
        val e = parseSingleTimeIstMinutes(parts[1]) ?: return null
        return if (e > s) s to e else s to (e + 1440)
    }

    internal fun parseSingleTimeIstMinutes(label: String): Int? {
        val cleaned = label.replace("(+1d)", "", ignoreCase = true).trim()
        val match = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)""", RegexOption.IGNORE_CASE).find(cleaned)
            ?: return null
        val hour12 = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: return null
        val amPm = match.groupValues[3].uppercase()
        val hour24 = when {
            amPm == "AM" && hour12 == 12 -> 0
            amPm == "PM" && hour12 != 12 -> hour12 + 12
            else -> hour12
        }
        return hour24 * 60 + minute
    }

    private fun favoredNakshatrasFor(ceremony: MuhuratCeremony): Set<Int> = when (ceremony) {
        MuhuratCeremony.VIVAH -> VIVAH_TOP_NAKSHATRAS
        MuhuratCeremony.GRIHA_PRAVESH -> GRIHA_PRAVESH_TOP_NAKSHATRAS
        MuhuratCeremony.VEHICLE_PURCHASE -> VEHICLE_PURCHASE_TOP_NAKSHATRAS
        MuhuratCeremony.BUSINESS_LAUNCH -> BUSINESS_TOP_NAKSHATRAS
        else -> ceremony.favoredNakshatraIndices
    }

    private fun angularSeparationDeg(lon1: Double, lon2: Double): Double {
        val diff = kotlin.math.abs(lon1 - lon2) % 360.0
        return if (diff > 180.0) 360.0 - diff else diff
    }

    private fun ceremonyLagnaHint(ceremony: MuhuratCeremony, bucket: MuhuratTimePreference): String {
        return when (ceremony) {
            MuhuratCeremony.VIVAH -> when (bucket) {
                MuhuratTimePreference.MORNING -> "Vrishabha / Mithuna Lagna · Mandap & Ganesh Puja"
                MuhuratTimePreference.MIDDAY -> "Simha / Kanya Lagna · Abhijit Sankalp"
                MuhuratTimePreference.EVENING -> "Godhuli Bela · Jaimala & Baraat Welcome"
                MuhuratTimePreference.NIGHT -> "Dhanu / Meena / Sthira Lagna · Panigrahana & Saptapadi"
                MuhuratTimePreference.ANY -> "Sthira / Dwishwabhava Lagna"
            }
            MuhuratCeremony.GRIHA_PRAVESH -> when (bucket) {
                MuhuratTimePreference.MORNING -> "Vrishabha / Sthira Lagna · Kalash Entry & Milk Boiling"
                MuhuratTimePreference.MIDDAY -> "Abhijit / Simha Lagna · Vastu Havan & Dwara Puja"
                MuhuratTimePreference.EVENING -> "Godhuli · Deep Prajwalan & Griha Aarti"
                MuhuratTimePreference.NIGHT -> "Vastu Shanti Parayana"
                MuhuratTimePreference.ANY -> "Sthira (Fixed) Lagna preferred"
            }
            MuhuratCeremony.VEHICLE_PURCHASE -> when (bucket) {
                MuhuratTimePreference.MORNING -> "Chara/Kshipra Lagna · Delivery, Swastika Tilak & Coconut"
                MuhuratTimePreference.MIDDAY -> "Abhijit Muhurat · Key Handover & Vahan Puja"
                MuhuratTimePreference.EVENING -> "Shubh / Labh · Evening Drive & Temple Blessing"
                MuhuratTimePreference.NIGHT -> "Online Booking / Token Reservation"
                MuhuratTimePreference.ANY -> "Chara (Movable) Lagna · Smooth & Safe Journeys"
            }
            MuhuratCeremony.BUSINESS_LAUNCH -> when (bucket) {
                MuhuratTimePreference.MORNING -> "Budha/Guru Hora · Ribbon Cutting & Bahi-Khata Puja"
                MuhuratTimePreference.MIDDAY -> "Abhijit · Cash Counter & Ganapati-Lakshmi Sthapana"
                MuhuratTimePreference.EVENING -> "Labh / Godhuli · Evening Sandhya Opening"
                MuhuratTimePreference.NIGHT -> "Digital / Global Storefront Launch"
                MuhuratTimePreference.ANY -> "Chara / Kshipra Lagna · Growth & Cashflow"
            }
            else -> "Auspicious Choghadiya & Hora Alignment"
        }
    }

    private fun buildCeremonyGuidance(
        ceremony: MuhuratCeremony,
        panchang: PanchangInfo,
        slots: List<AuspiciousIntradaySlot>,
        isKharmas: Boolean
    ): String {
        val primarySlot = slots.firstOrNull()?.timeRangeLabel ?: panchang.abhijitMuhurat
        val base = when (ceremony) {
            MuhuratCeremony.VIVAH ->
                "Best Lagna window: $primarySlot. Perform Ganesh Sthapana before Panigrahana; avoid Rahu Kaal (${panchang.rahuKaal})."
            MuhuratCeremony.GRIHA_PRAVESH ->
                "Enter east/north-facing threshold during $primarySlot carrying Kalash & mango-leaf toran; avoid Rahu Kaal (${panchang.rahuKaal})."
            MuhuratCeremony.VEHICLE_PURCHASE ->
                "Take key delivery & perform Vahan Puja (swastika tilak, garland, lemon under wheels) during $primarySlot; avoid Rahu Kaal (${panchang.rahuKaal})."
            MuhuratCeremony.BUSINESS_LAUNCH ->
                "Begin operations & Ganesh-Lakshmi Puja during $primarySlot; prioritize Labh/Amrit Choghadiya and avoid Rahu Kaal (${panchang.rahuKaal})."
            else ->
                "Recommended auspicious timing: $primarySlot outside Rahu Kaal (${panchang.rahuKaal})."
        }
        return if (isKharmas && (ceremony == MuhuratCeremony.VIVAH || ceremony == MuhuratCeremony.GRIHA_PRAVESH)) {
            "$base Note: Solar Kharmas active — verify with family priest for regional Sampradaya exception."
        } else {
            base
        }
    }

    private fun formatIstMinutes(totalMinutes: Int): String {
        val wrapped = ((totalMinutes % 1440) + 1440) % 1440
        val h24 = wrapped / 60
        val m = wrapped % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "%02d:%02d %s".format(h12, m, amPm)
    }

    private val ceremonyLabel = "ceremonies"
}
