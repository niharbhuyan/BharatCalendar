package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

enum class DashakootaMatchStatus(val label: String) {
    UTTAM("Uttam (Excellent)"),
    MADHYAM("Madhyam (Moderate)"),
    ADHAM("Weak / Caution")
}

data class DashakootaPoruthamFactor(
    val id: String,
    val name: String,
    val sanskritName: String,
    val isMatched: Boolean,
    val isCritical: Boolean,
    val status: DashakootaMatchStatus,
    val partner1Detail: String,
    val partner2Detail: String,
    val explanation: String
)

data class DashakootaPoruthamReport(
    val factors: List<DashakootaPoruthamFactor>,
    val matchedCount: Int,
    val totalCount: Int,
    val criticalMatchedCount: Int,
    val criticalTotalCount: Int,
    val rajjuGroup1: String,
    val rajjuGroup2: String,
    val hasRajjuDosha: Boolean,
    val hasVedhaDosha: Boolean,
    val verdictLabel: String,
    val summary: String
)

enum class ManglikSeverity(val label: String) {
    NON_MANGLIK("Non-Manglik"),
    ANSHIK("Anshik (Mild) Manglik"),
    PURNA("Purna (High) Manglik"),
    UNAVAILABLE("Needs Birth Time")
}

data class IndividualManglikAnalysis(
    val partnerName: String,
    val hasBirthChart: Boolean,
    val marsHouseFromLagna: Int?,
    val marsHouseFromMoon: Int?,
    val marsRashiName: String,
    val isManglikFromLagna: Boolean,
    val isManglikFromMoon: Boolean,
    val severity: ManglikSeverity,
    val cancellationReasons: List<String>,
    val effectiveManglik: Boolean
)

data class CoupleManglikReport(
    val partner1: IndividualManglikAnalysis,
    val partner2: IndividualManglikAnalysis,
    val isMutualCancellation: Boolean,
    val isCompatible: Boolean,
    val verdictLabel: String,
    val guidance: String
)

enum class VedicElement(
    val sanskritName: String,
    val englishName: String
) {
    AGNI("Agni", "Fire"),
    PRITHVI("Prithvi", "Earth"),
    VAYU("Vayu", "Air"),
    JALA("Jala", "Water")
}

data class VimshottariDashaSnapshot(
    val birthNakshatraLord: String,
    val currentMahadashaLord: String,
    val currentPeriodYears: String,
    val remainingYearsInCurrent: Double
)

data class PlanetarySynastryInsight(
    val title: String,
    val scorePercent: Int,
    val partner1Value: String,
    val partner2Value: String,
    val statusLabel: String,
    val detail: String
)

data class CompatibilityDimensionScore(
    val id: String,
    val label: String,
    val shortAxisLabel: String,
    val scorePercent: Int,
    val insight: String
)

data class ComprehensiveVedicCompatibilityReport(
    val ashtakoota: KundliMilanMatchResult,
    val dashakoota: DashakootaPoruthamReport,
    val manglikReport: CoupleManglikReport,
    val partner1BirthChart: BirthChartResult?,
    val partner2BirthChart: BirthChartResult?,
    val partner1Element: VedicElement,
    val partner2Element: VedicElement,
    val elementHarmonySummary: String,
    val partner1Dasha: VimshottariDashaSnapshot?,
    val partner2Dasha: VimshottariDashaSnapshot?,
    val planetarySynastry: List<PlanetarySynastryInsight>,
    val dimensions: List<CompatibilityDimensionScore>,
    val compositeScorePercent: Int,
    val compositeVerdictHeadline: String,
    val classicalRemedies: List<String>
)

data class KundliSampleCouplePreset(
    val id: String,
    val label: String,
    val subtitle: String,
    val partner1: KundliPartnerProfile,
    val partner2: KundliPartnerProfile
)

/**
 * Pure-Kotlin classical Vedic Jyotish compatibility engine combining:
 * 1. North Indian 36-Guna Ashtakoota Milan ([KundliMatchingEngine])
 * 2. South Indian 10-Factor Dashakoota Porutham (including Rajju & Vedha)
 * 3. Manglik (Kuja) Dosha & classical Bhanga (cancellation) rules from Lagna & Moon charts
 * 4. Full Lahiri Sidereal Navagraha Birth Charts ([VedicKundaliEngine])
 * 5. Vimshottari Mahadasha active period & planetary synastry analysis
 * 6. Five-axis horoscope compatibility scoring & Panch-Tattva elemental balance
 */
object VedicKundliCompatibilityEngine {

    // 5 Classical Rajju groups for 27 Nakshatras:
    // 0=Pada (Foot), 1=Kati (Waist), 2=Nabhi (Navel), 3=Kantha (Neck), 4=Siro (Head)
    // Classical Aroha/Avaroha sequence:
    // 0,1,2,3,4, 3,2,1,0, 0,1,2,3,4, 3,2,1,0, 0,1,2,3,4, 3,2,1,0
    private val NAKSHATRA_RAJJU = intArrayOf(
        0, 1, 2, 3, 4, 3, 2, 1, 0, // Ashwini(0)..Ashlesha(8)
        0, 1, 2, 3, 4, 3, 2, 1, 0, // Magha(9)..Jyeshtha(17)
        0, 1, 2, 3, 4, 3, 2, 1, 0  // Mula(18)..Revati(26)
    )
    private val RAJJU_LABELS = listOf(
        "Pada (Foot)",
        "Kati (Waist)",
        "Nabhi (Navel)",
        "Kantha (Neck)",
        "Siro (Head)"
    )

    // 13 Classical Vedha (affliction) Nakshatra pairs (0-based indices)
    private val VEDHA_PAIRS = setOf(
        0 to 17, 17 to 0,   // Ashwini - Jyeshtha
        1 to 16, 16 to 1,   // Bharani - Anuradha
        2 to 15, 15 to 2,   // Krittika - Vishakha
        3 to 14, 14 to 3,   // Rohini - Swati
        4 to 22, 22 to 4,   // Mrigashira - Dhanishta (and Chitra)
        4 to 13, 13 to 4,   // Mrigashira - Chitra
        13 to 22, 22 to 13, // Chitra - Dhanishta
        5 to 21, 21 to 5,   // Ardra - Shravana
        6 to 20, 20 to 6,   // Punarvasu - Uttarashada
        7 to 19, 19 to 7,   // Pushya - Purvashada
        8 to 18, 18 to 8,   // Ashlesha - Mula
        9 to 26, 26 to 9,   // Magha - Revati
        10 to 25, 25 to 10, // Purva Phalguni - Uttara Bhadrapada
        11 to 24, 24 to 11, // Uttara Phalguni - Purva Bhadrapada
        12 to 23, 23 to 12  // Hasta - Shatabhisha
    )

    // Classical South Indian Rashi Vasya compatibility map (Rashi index -> attracted Rashi indices)
    private val SOUTH_VASYA_MAP = mapOf(
        0 to setOf(4, 7),         // Mesha -> Simha, Vrishchika
        1 to setOf(3, 6),         // Vrishabha -> Karka, Tula
        2 to setOf(5),            // Mithuna -> Kanya
        3 to setOf(7, 8),         // Karka -> Vrishchika, Dhanu
        4 to setOf(6),            // Simha -> Tula
        5 to setOf(2, 11),        // Kanya -> Mithuna, Meena
        6 to setOf(5, 9),         // Tula -> Kanya, Makara
        7 to setOf(3),            // Vrishchika -> Karka
        8 to setOf(11),           // Dhanu -> Meena
        9 to setOf(0, 10),        // Makara -> Mesha, Kumbha
        10 to setOf(0),           // Kumbha -> Mesha
        11 to setOf(9)            // Meena -> Makara
    )

    // Vimshottari Mahadasha sequence (9 lords, 120 years total)
    private data class DashaLordInfo(
        val name: String,
        val planetId: Int, // 0=Sun,1=Moon,2=Mars,3=Mercury,4=Jupiter,5=Venus,6=Saturn,7=Rahu,8=Ketu
        val years: Double
    )

    private val VIMSHOTTARI_SEQUENCE = listOf(
        DashaLordInfo("Ketu", 8, 7.0),
        DashaLordInfo("Shukra (Venus)", 5, 20.0),
        DashaLordInfo("Surya (Sun)", 0, 6.0),
        DashaLordInfo("Chandra (Moon)", 1, 10.0),
        DashaLordInfo("Mangala (Mars)", 2, 7.0),
        DashaLordInfo("Rahu", 7, 18.0),
        DashaLordInfo("Guru (Jupiter)", 4, 16.0),
        DashaLordInfo("Shani (Saturn)", 6, 19.0),
        DashaLordInfo("Budha (Mercury)", 3, 17.0)
    )

    // Parashara natural planetary friendship matrix (2=Friend, 1=Neutral, 0=Enemy)
    // Order: 0=Sun, 1=Moon, 2=Mars, 3=Mercury, 4=Jupiter, 5=Venus, 6=Saturn, 7=Rahu, 8=Ketu
    private val EXTENDED_GRAHA_RELATION = arrayOf(
        intArrayOf(2, 2, 2, 1, 2, 0, 0, 0, 1), // Sun
        intArrayOf(2, 2, 1, 2, 1, 1, 1, 0, 0), // Moon
        intArrayOf(2, 2, 2, 0, 2, 1, 1, 1, 2), // Mars
        intArrayOf(2, 0, 1, 2, 1, 2, 1, 2, 1), // Mercury
        intArrayOf(2, 2, 2, 0, 2, 0, 1, 1, 2), // Jupiter
        intArrayOf(0, 0, 1, 2, 1, 2, 2, 2, 1), // Venus
        intArrayOf(0, 0, 0, 2, 1, 2, 2, 2, 1), // Saturn
        intArrayOf(0, 0, 1, 2, 1, 2, 2, 2, 1), // Rahu
        intArrayOf(1, 0, 2, 1, 2, 1, 1, 1, 2)  // Ketu
    )

    // Rashi lord IDs aligned with EXTENDED_GRAHA_RELATION
    private val RASHI_LORD_ID = intArrayOf(2, 5, 3, 1, 0, 3, 5, 2, 4, 6, 6, 4)

    val SAMPLE_COUPLE_PRESETS: List<KundliSampleCouplePreset> = listOf(
        KundliSampleCouplePreset(
            id = "uttam_vivah",
            label = "Aarav & Ananya",
            subtitle = "High-harmony North/South match",
            partner1 = KundliPartnerProfile(
                name = "Ananya",
                inputMode = KundliInputMode.BIRTH_DETAILS,
                birthYear = 1996,
                birthMonth = 5,
                birthDay = 14,
                birthHour24 = 9,
                birthMinute = 30,
                birthPlace = "Jaipur",
                birthState = IndianState.RAJASTHAN
            ),
            partner2 = KundliPartnerProfile(
                name = "Aarav",
                inputMode = KundliInputMode.BIRTH_DETAILS,
                birthYear = 1994,
                birthMonth = 10,
                birthDay = 21,
                birthHour24 = 18,
                birthMinute = 15,
                birthPlace = "New Delhi",
                birthState = IndianState.DELHI
            )
        ),
        KundliSampleCouplePreset(
            id = "south_porutham",
            label = "Kavya & Karthik",
            subtitle = "Chennai–Bengaluru birth charts",
            partner1 = KundliPartnerProfile(
                name = "Kavya",
                inputMode = KundliInputMode.BIRTH_DETAILS,
                birthYear = 1997,
                birthMonth = 8,
                birthDay = 19,
                birthHour24 = 6,
                birthMinute = 45,
                birthPlace = "Chennai",
                birthState = IndianState.TAMIL_NADU
            ),
            partner2 = KundliPartnerProfile(
                name = "Karthik",
                inputMode = KundliInputMode.BIRTH_DETAILS,
                birthYear = 1995,
                birthMonth = 2,
                birthDay = 11,
                birthHour24 = 20,
                birthMinute = 10,
                birthPlace = "Bengaluru",
                birthState = IndianState.KARNATAKA
            )
        ),
        KundliSampleCouplePreset(
            id = "odia_east",
            label = "Subhashree & Biswajit",
            subtitle = "Bhubaneswar–Kolkata Jyotish charts",
            partner1 = KundliPartnerProfile(
                name = "Subhashree",
                inputMode = KundliInputMode.BIRTH_DETAILS,
                birthYear = 1998,
                birthMonth = 11,
                birthDay = 7,
                birthHour24 = 11,
                birthMinute = 20,
                birthPlace = "Bhubaneswar",
                birthState = IndianState.ODISHA
            ),
            partner2 = KundliPartnerProfile(
                name = "Biswajit",
                inputMode = KundliInputMode.BIRTH_DETAILS,
                birthYear = 1996,
                birthMonth = 4,
                birthDay = 26,
                birthHour24 = 15,
                birthMinute = 40,
                birthPlace = "Kolkata",
                birthState = IndianState.WEST_BENGAL
            )
        )
    )

    fun calculateComprehensiveMatch(
        partner1Profile: KundliPartnerProfile,
        partner2Profile: KundliPartnerProfile,
        relationType: CompatibilityRelationType = CompatibilityRelationType.MARRIAGE,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en"),
        referenceYear: Int = Calendar.getInstance().get(Calendar.YEAR)
    ): ComprehensiveVedicCompatibilityReport {
        val ashtakoota = KundliMatchingEngine.calculateAshtakootaMatch(
            partner1Profile = partner1Profile,
            partner2Profile = partner2Profile,
            relationType = relationType,
            language = language
        )

        val chart1 = computeOptionalBirthChart(partner1Profile, language)
        val chart2 = computeOptionalBirthChart(partner2Profile, language)

        val dashakoota = computeDashakootaPorutham(
            c1 = ashtakoota.partner1,
            c2 = ashtakoota.partner2,
            ashtakoota = ashtakoota
        )

        val manglik1 = evaluateManglikForChart(ashtakoota.partner1.displayName, chart1)
        val manglik2 = evaluateManglikForChart(ashtakoota.partner2.displayName, chart2)
        val coupleManglik = evaluateCoupleManglik(manglik1, manglik2)

        val elem1 = elementForRashi(ashtakoota.partner1.rashi.indexZeroBased)
        val elem2 = elementForRashi(ashtakoota.partner2.rashi.indexZeroBased)
        val (elemScore, elemSummary) = evaluateElementHarmony(elem1, elem2)

        val dasha1 = chart1?.let { computeVimshottariDasha(it, partner1Profile.birthYear, referenceYear) }
        val dasha2 = chart2?.let { computeVimshottariDasha(it, partner2Profile.birthYear, referenceYear) }

        val synastry = buildPlanetarySynastry(
            c1 = ashtakoota.partner1,
            c2 = ashtakoota.partner2,
            chart1 = chart1,
            chart2 = chart2,
            dasha1 = dasha1,
            dasha2 = dasha2,
            elem1 = elem1,
            elem2 = elem2,
            elemScore = elemScore
        )

        val dimensions = computeFiveDimensions(
            ashtakoota = ashtakoota,
            dashakoota = dashakoota,
            manglik = coupleManglik,
            synastry = synastry,
            elemScore = elemScore,
            relationType = relationType
        )

        val ashtakootaPct = ashtakoota.percentage
        val dashakootaPct = ((dashakoota.matchedCount.toDouble() / dashakoota.totalCount) * 100.0).roundToInt()
        val manglikBonus = when {
            !manglik1.hasBirthChart || !manglik2.hasBirthChart -> 75
            coupleManglik.isCompatible -> 92
            else -> 48
        }
        val synastryAvg = synastry.map { it.scorePercent }.average().takeIf { !it.isNaN() }?.roundToInt() ?: 70

        val compositeScore = when (relationType) {
            CompatibilityRelationType.MARRIAGE -> (
                ashtakootaPct * 0.45 +
                    dashakootaPct * 0.25 +
                    manglikBonus * 0.15 +
                    synastryAvg * 0.15
                ).roundToInt().coerceIn(5, 99)

            CompatibilityRelationType.LOVE -> (
                ashtakootaPct * 0.35 +
                    dashakootaPct * 0.20 +
                    synastryAvg * 0.30 +
                    elemScore * 0.15
                ).roundToInt().coerceIn(5, 99)

            CompatibilityRelationType.BUSINESS,
            CompatibilityRelationType.FRIENDSHIP -> (
                ashtakootaPct * 0.35 +
                    synastryAvg * 0.40 +
                    elemScore * 0.25
                ).roundToInt().coerceIn(5, 99)
        }

        val compositeHeadline = when {
            compositeScore >= 80 -> "Uttam Vedic Alignment ($compositeScore%)"
            compositeScore >= 65 -> "Shubh & Harmonious Match ($compositeScore%)"
            compositeScore >= 50 -> "Balanced & Workable Match ($compositeScore%)"
            else -> "Sensitive Chart Pairing ($compositeScore%)"
        }

        val remedies = buildClassicalRemedies(
            ashtakoota = ashtakoota,
            dashakoota = dashakoota,
            manglik = coupleManglik,
            elem1 = elem1,
            elem2 = elem2
        )

        return ComprehensiveVedicCompatibilityReport(
            ashtakoota = ashtakoota,
            dashakoota = dashakoota,
            manglikReport = coupleManglik,
            partner1BirthChart = chart1,
            partner2BirthChart = chart2,
            partner1Element = elem1,
            partner2Element = elem2,
            elementHarmonySummary = elemSummary,
            partner1Dasha = dasha1,
            partner2Dasha = dasha2,
            planetarySynastry = synastry,
            dimensions = dimensions,
            compositeScorePercent = compositeScore,
            compositeVerdictHeadline = compositeHeadline,
            classicalRemedies = remedies
        )
    }

    fun resolveCityPreset(profile: KundliPartnerProfile): VedicCityPreset {
        val placeQuery = profile.birthPlace.trim().lowercase()
        if (placeQuery.isNotBlank()) {
            val matched = VedicKundaliEngine.CITY_PRESETS.firstOrNull { preset ->
                preset.name.lowercase() == placeQuery || placeQuery.contains(preset.name.lowercase())
            }
            if (matched != null) return matched
        }
        val stateName = profile.birthState.displayName.lowercase()
        VedicKundaliEngine.CITY_PRESETS.firstOrNull { preset ->
            preset.state.lowercase() == stateName
        }?.let { return it }

        val (lat, lon) = stateCoordinates(profile.birthState)
        return VedicCityPreset(
            name = profile.birthPlace.trim().ifBlank { profile.birthState.displayName },
            state = profile.birthState.displayName,
            latitude = lat,
            longitude = lon
        )
    }

    private fun computeOptionalBirthChart(
        profile: KundliPartnerProfile,
        language: IndianLanguage
    ): BirthChartResult? {
        if (profile.inputMode != KundliInputMode.BIRTH_DETAILS) return null
        val city = resolveCityPreset(profile)
        return VedicKundaliEngine.computeBirthChart(
            personName = profile.name.trim().ifBlank { "Partner" },
            year = profile.birthYear.coerceIn(1930, 2030),
            monthOneBased = profile.birthMonth.coerceIn(1, 12),
            day = profile.birthDay.coerceIn(1, 31),
            hour24 = profile.birthHour24.coerceIn(0, 23),
            minute = profile.birthMinute.coerceIn(0, 59),
            city = city,
            language = language
        )
    }

    private fun computeDashakootaPorutham(
        c1: ResolvedKundliChart,
        c2: ResolvedKundliChart,
        ashtakoota: KundliMilanMatchResult
    ): DashakootaPoruthamReport {
        val n1 = c1.nakshatraIndex
        val n2 = c2.nakshatraIndex
        val r1 = c1.rashi.indexZeroBased
        val r2 = c2.rashi.indexZeroBased

        // Count from Partner 1 (Bride) to Partner 2 (Groom), 1..27
        val nakDistance = ((n2 - n1 + 27) % 27) + 1
        // Moon sign distance 1..12
        val rashiDistance = ((r2 - r1 + 12) % 12) + 1

        // 1. Dina Porutham (Critical): remainder mod 9 in {2,4,6,8,0} is auspicious (2,4,6,8,9)
        val dinaRem = nakDistance % 9
        val dinaMatch = dinaRem in setOf(2, 4, 6, 8, 0) || nakDistance == 27
        val dinaStatus = if (dinaMatch) DashakootaMatchStatus.UTTAM else DashakootaMatchStatus.ADHAM

        // 2. Gana Porutham (Critical): aligned with Ashtakoota Gana
        val ganaKoota = ashtakoota.kootas.first { it.id == "gana" }
        val ganaMatch = ganaKoota.earnedPoints >= 5.0
        val ganaStatus = when {
            ganaKoota.earnedPoints >= 6.0 -> DashakootaMatchStatus.UTTAM
            ganaKoota.earnedPoints >= 5.0 -> DashakootaMatchStatus.MADHYAM
            else -> DashakootaMatchStatus.ADHAM
        }

        // 3. Mahendra Porutham: distances 4, 7, 10, 13, 16, 19, 22, 25
        val mahendraSet = setOf(4, 7, 10, 13, 16, 19, 22, 25)
        val mahendraMatch = nakDistance in mahendraSet
        val mahendraStatus = if (mahendraMatch) DashakootaMatchStatus.UTTAM else DashakootaMatchStatus.MADHYAM

        // 4. Stree Deergha Porutham: distance > 13 (ideal) or >= 9 (moderate)
        val streeMatch = nakDistance > 13
        val streeStatus = when {
            nakDistance > 13 -> DashakootaMatchStatus.UTTAM
            nakDistance >= 9 -> DashakootaMatchStatus.MADHYAM
            else -> DashakootaMatchStatus.ADHAM
        }

        // 5. Yoni Porutham (Critical)
        val yoniKoota = ashtakoota.kootas.first { it.id == "yoni" }
        val yoniMatch = yoniKoota.earnedPoints >= 2.0
        val yoniStatus = when {
            yoniKoota.earnedPoints >= 3.0 -> DashakootaMatchStatus.UTTAM
            yoniKoota.earnedPoints >= 2.0 -> DashakootaMatchStatus.MADHYAM
            else -> DashakootaMatchStatus.ADHAM
        }

        // 6. Rashi Porutham (Critical): 1, 7, 9, 10, 11, 12 or > 6 (except 8)
        val rashiMatch = rashiDistance in setOf(1, 7, 9, 10, 11, 12)
        val rashiStatus = when {
            rashiDistance in setOf(1, 7, 9, 10, 11) -> DashakootaMatchStatus.UTTAM
            rashiDistance in setOf(3, 4, 12) -> DashakootaMatchStatus.MADHYAM
            else -> DashakootaMatchStatus.ADHAM
        }

        // 7. Rashi Adhipati (Planetary Lord Friendship)
        val maitriKoota = ashtakoota.kootas.first { it.id == "graha_maitri" }
        val adhipatiMatch = maitriKoota.earnedPoints >= 3.0
        val adhipatiStatus = when {
            maitriKoota.earnedPoints >= 4.0 -> DashakootaMatchStatus.UTTAM
            maitriKoota.earnedPoints >= 3.0 -> DashakootaMatchStatus.MADHYAM
            else -> DashakootaMatchStatus.ADHAM
        }

        // 8. Vasya Porutham (Mutual Attraction in South Indian matrix)
        val vasyaMatch = r1 == r2 ||
            (r2 in (SOUTH_VASYA_MAP[r1] ?: emptySet())) ||
            (r1 in (SOUTH_VASYA_MAP[r2] ?: emptySet()))
        val vasyaStatus = if (vasyaMatch) DashakootaMatchStatus.UTTAM else DashakootaMatchStatus.MADHYAM

        // 9. Rajju Porutham (Most Critical in South India): distinct Rajju groups
        val rajju1 = NAKSHATRA_RAJJU[n1]
        val rajju2 = NAKSHATRA_RAJJU[n2]
        val hasRajjuDosha = rajju1 == rajju2
        val rajjuMatch = !hasRajjuDosha
        val rajjuStatus = if (rajjuMatch) DashakootaMatchStatus.UTTAM else DashakootaMatchStatus.ADHAM

        // 10. Vedha Porutham (Affliction check): non-Vedha pair
        val hasVedhaDosha = (n1 to n2) in VEDHA_PAIRS
        val vedhaMatch = !hasVedhaDosha
        val vedhaStatus = if (vedhaMatch) DashakootaMatchStatus.UTTAM else DashakootaMatchStatus.ADHAM

        val factors = listOf(
            DashakootaPoruthamFactor(
                id = "dina",
                name = "Dina Porutham",
                sanskritName = "दिन / தினம்",
                isMatched = dinaMatch,
                isCritical = true,
                status = dinaStatus,
                partner1Detail = c1.nakshatraName,
                partner2Detail = "Star #$nakDistance",
                explanation = if (dinaMatch) {
                    "Auspicious 9-star cycle supporting daily health, peace, and domestic prosperity."
                } else {
                    "Sensitive star count ($nakDistance); strengthen with strong Rashi Adhipati and Rajju."
                }
            ),
            DashakootaPoruthamFactor(
                id = "gana_porutham",
                name = "Gana Porutham",
                sanskritName = "गण / கணம்",
                isMatched = ganaMatch,
                isCritical = true,
                status = ganaStatus,
                partner1Detail = c1.gana,
                partner2Detail = c2.gana,
                explanation = "Evaluates core temperament resonance between Deva, Manushya, and Rakshasa natures."
            ),
            DashakootaPoruthamFactor(
                id = "mahendra",
                name = "Mahendra Porutham",
                sanskritName = "महेंद्र / மகேந்திரம்",
                isMatched = mahendraMatch,
                isCritical = false,
                status = mahendraStatus,
                partner1Detail = c1.nakshatraName,
                partner2Detail = "Count $nakDistance",
                explanation = if (mahendraMatch) {
                    "Star distance ($nakDistance) blesses family growth, longevity, and abundance."
                } else {
                    "Secondary factor; non-match is generally acceptable when Rashi and Rajju are strong."
                }
            ),
            DashakootaPoruthamFactor(
                id = "stree_deergha",
                name = "Stree Deergha",
                sanskritName = "स्त्री दीर्घ / ஸ்திரீ தீர்க்கம்",
                isMatched = streeMatch,
                isCritical = false,
                status = streeStatus,
                partner1Detail = c1.nakshatraName,
                partner2Detail = "$nakDistance stars apart",
                explanation = if (streeMatch) {
                    "Span beyond 13 Nakshatras favors enduring well-being and household wealth."
                } else {
                    "Closer Nakshatra distance ($nakDistance); mitigated when Rashi Porutham is favorable."
                }
            ),
            DashakootaPoruthamFactor(
                id = "yoni_porutham",
                name = "Yoni Porutham",
                sanskritName = "योनि / யோனி",
                isMatched = yoniMatch,
                isCritical = true,
                status = yoniStatus,
                partner1Detail = c1.yoni,
                partner2Detail = c2.yoni,
                explanation = "Measures instinctive comfort, affection, and physical harmony."
            ),
            DashakootaPoruthamFactor(
                id = "rashi_porutham",
                name = "Rashi Porutham",
                sanskritName = "राशि / ராசி",
                isMatched = rashiMatch,
                isCritical = true,
                status = rashiStatus,
                partner1Detail = c1.rashi.sanskritName,
                partner2Detail = "${c2.rashi.sanskritName} ($rashiDistance)",
                explanation = "Checks Moon sign placement from Bride to Groom for emotional and lineage stability."
            ),
            DashakootaPoruthamFactor(
                id = "rashi_adhipati",
                name = "Rashi Adhipati",
                sanskritName = "राशि अधिपति / ராசி அதிபதி",
                isMatched = adhipatiMatch,
                isCritical = false,
                status = adhipatiStatus,
                partner1Detail = c1.rashiLord,
                partner2Detail = c2.rashiLord,
                explanation = "Planetary friendship between the two Moon sign rulers governs mutual respect."
            ),
            DashakootaPoruthamFactor(
                id = "vasya_porutham",
                name = "Vasya Porutham",
                sanskritName = "वश्य / வசியம்",
                isMatched = vasyaMatch,
                isCritical = false,
                status = vasyaStatus,
                partner1Detail = c1.rashi.sanskritName,
                partner2Detail = c2.rashi.sanskritName,
                explanation = if (vasyaMatch) {
                    "Classical Rashi attraction fosters deep devotion and natural warmth."
                } else {
                    "Neutral Vasya pairing; affection grows steadily through shared trust."
                }
            ),
            DashakootaPoruthamFactor(
                id = "rajju",
                name = "Rajju Porutham",
                sanskritName = "रज्जु / ரஜ்ஜு",
                isMatched = rajjuMatch,
                isCritical = true,
                status = rajjuStatus,
                partner1Detail = RAJJU_LABELS[rajju1],
                partner2Detail = RAJJU_LABELS[rajju2],
                explanation = if (rajjuMatch) {
                    "Distinct Rajju bands (${RAJJU_LABELS[rajju1]} × ${RAJJU_LABELS[rajju2]}) signify strong marital longevity."
                } else {
                    "Same ${RAJJU_LABELS[rajju1]} Rajju detected; classical South Indian tradition advises careful review."
                }
            ),
            DashakootaPoruthamFactor(
                id = "vedha",
                name = "Vedha Porutham",
                sanskritName = "वेध / வேதை",
                isMatched = vedhaMatch,
                isCritical = false,
                status = vedhaStatus,
                partner1Detail = c1.nakshatraName,
                partner2Detail = c2.nakshatraName,
                explanation = if (vedhaMatch) {
                    "No Nakshatra Vedha conflict — path is clear of classical star-pair friction."
                } else {
                    "Classical Vedha pair between ${c1.nakshatraName} and ${c2.nakshatraName}; review remedies."
                }
            )
        )

        val matchedCount = factors.count { it.isMatched }
        val criticalFactors = factors.filter { it.isCritical }
        val criticalMatched = criticalFactors.count { it.isMatched }

        val (verdictLabel, summary) = when {
            matchedCount >= 8 && !hasRajjuDosha && !hasVedhaDosha ->
                "Uttam Porutham ($matchedCount/10)" to "Highly auspicious South Indian Dashakoota alignment with clear Rajju & Vedha."
            matchedCount >= 6 && !hasRajjuDosha ->
                "Shubh Porutham ($matchedCount/10)" to "Good 10-Porutham compatibility ($criticalMatched/${criticalFactors.size} core Poruthams matched)."
            matchedCount >= 5 ->
                "Madhyam Porutham ($matchedCount/10)" to "Moderate Dashakoota score; review Rajju, Dina, and Rashi Adhipati strength."
            else ->
                "Low Porutham ($matchedCount/10)" to "Fewer than 5 Poruthams matched; check planetary synastry and consult a Jyotishi."
        }

        return DashakootaPoruthamReport(
            factors = factors,
            matchedCount = matchedCount,
            totalCount = factors.size,
            criticalMatchedCount = criticalMatched,
            criticalTotalCount = criticalFactors.size,
            rajjuGroup1 = RAJJU_LABELS[rajju1],
            rajjuGroup2 = RAJJU_LABELS[rajju2],
            hasRajjuDosha = hasRajjuDosha,
            hasVedhaDosha = hasVedhaDosha,
            verdictLabel = verdictLabel,
            summary = summary
        )
    }

    private fun evaluateManglikForChart(
        partnerName: String,
        chart: BirthChartResult?
    ): IndividualManglikAnalysis {
        if (chart == null) {
            return IndividualManglikAnalysis(
                partnerName = partnerName,
                hasBirthChart = false,
                marsHouseFromLagna = null,
                marsHouseFromMoon = null,
                marsRashiName = "Requires Birth Date & Time",
                isManglikFromLagna = false,
                isManglikFromMoon = false,
                severity = ManglikSeverity.UNAVAILABLE,
                cancellationReasons = emptyList(),
                effectiveManglik = false
            )
        }

        val mars = chart.planets.first { it.graha == VedicGraha.MARS }
        val jupiter = chart.planets.first { it.graha == VedicGraha.JUPITER }
        val marsHouseLagna = mars.houseFromLagna
        val marsHouseMoon = ((mars.rashiIndex - chart.moonRashiIndex + 12) % 12) + 1

        val manglikHousesStrict = setOf(1, 4, 7, 8, 12)
        val manglikHousesAll = setOf(1, 2, 4, 7, 8, 12)

        val lagnaManglik = marsHouseLagna in manglikHousesAll
        val moonManglik = marsHouseMoon in manglikHousesStrict

        val cancellations = mutableListOf<String>()
        if (lagnaManglik || moonManglik) {
            // 1. Mars in own sign (Mesha=0, Vrishchika=7) or Exalted (Makara=9)
            if (mars.rashiIndex in setOf(0, 7, 9)) {
                cancellations += "Mars is dignified in ${mars.rashiName.substringBefore(" ")} (Swakshetra/Uccha Bhanga)"
            }
            // 2. Benefic Jupiter conjunct or aspecting Mars (1, 5, 7, 9 house relation)
            val jupToMarsDist = ((mars.rashiIndex - jupiter.rashiIndex + 12) % 12) + 1
            if (jupToMarsDist in setOf(1, 5, 7, 9)) {
                cancellations += "Benefic Guru (Jupiter) aspects/conjoins Mars (Guru Drishti Bhanga)"
            }
            // 3. Classical house-specific sign exemptions (Brihat Parashara / Muhurta Chintamani)
            val houseExempt = when (marsHouseLagna) {
                2 -> mars.rashiIndex in setOf(2, 5) // Mithuna / Kanya
                12 -> mars.rashiIndex in setOf(1, 6) // Vrishabha / Tula
                4 -> mars.rashiIndex in setOf(0, 7) // Mesha / Vrishchika
                7 -> mars.rashiIndex in setOf(3, 9) // Karka / Makara
                8 -> mars.rashiIndex in setOf(8, 11) // Dhanu / Meena
                else -> false
            }
            if (houseExempt) {
                cancellations += "House $marsHouseLagna exemption applies for Mars in ${mars.rashiName.substringBefore(" ")}"
            }
        }

        val rawSeverity = when {
            !lagnaManglik && !moonManglik -> ManglikSeverity.NON_MANGLIK
            marsHouseLagna in setOf(7, 8) || (marsHouseLagna in manglikHousesStrict && moonManglik) ->
                ManglikSeverity.PURNA
            else -> ManglikSeverity.ANSHIK
        }

        val effectiveManglik = rawSeverity != ManglikSeverity.NON_MANGLIK && cancellations.isEmpty()

        return IndividualManglikAnalysis(
            partnerName = partnerName,
            hasBirthChart = true,
            marsHouseFromLagna = marsHouseLagna,
            marsHouseFromMoon = marsHouseMoon,
            marsRashiName = mars.rashiName,
            isManglikFromLagna = lagnaManglik,
            isManglikFromMoon = moonManglik,
            severity = rawSeverity,
            cancellationReasons = cancellations,
            effectiveManglik = effectiveManglik
        )
    }

    private fun evaluateCoupleManglik(
        m1: IndividualManglikAnalysis,
        m2: IndividualManglikAnalysis
    ): CoupleManglikReport {
        if (!m1.hasBirthChart || !m2.hasBirthChart) {
            return CoupleManglikReport(
                partner1 = m1,
                partner2 = m2,
                isMutualCancellation = false,
                isCompatible = true,
                verdictLabel = "Add Birth Time for Full Kuja Check",
                guidance = "Enter both partners' birth dates, times, and cities to compute exact Lagna-based Manglik (Kuja) Dosha and Bhanga cancellations."
            )
        }

        val bothRawManglik = m1.severity != ManglikSeverity.NON_MANGLIK && m2.severity != ManglikSeverity.NON_MANGLIK
        val bothClear = !m1.effectiveManglik && !m2.effectiveManglik

        return when {
            m1.severity == ManglikSeverity.NON_MANGLIK && m2.severity == ManglikSeverity.NON_MANGLIK ->
                CoupleManglikReport(
                    partner1 = m1,
                    partner2 = m2,
                    isMutualCancellation = false,
                    isCompatible = true,
                    verdictLabel = "Both Non-Manglik · Clear",
                    guidance = "Neither chart carries Manglik (Kuja) Dosha from Lagna or Moon — clear Mars harmony."
                )

            bothRawManglik ->
                CoupleManglikReport(
                    partner1 = m1,
                    partner2 = m2,
                    isMutualCancellation = true,
                    isCompatible = true,
                    verdictLabel = "Mutual Manglik Cancellation",
                    guidance = "Both charts share Manglik Mars energy, which classically neutralizes Kuja Dosha and balances passion and drive."
                )

            bothClear ->
                CoupleManglikReport(
                    partner1 = m1,
                    partner2 = m2,
                    isMutualCancellation = false,
                    isCompatible = true,
                    verdictLabel = "Mangal Dosha Cancelled (Bhanga)",
                    guidance = "Classical planetary Bhanga rules (dignified Mars or benefic Jupiter aspect) neutralize Manglik intensity."
                )

            m1.severity == ManglikSeverity.ANSHIK || m2.severity == ManglikSeverity.ANSHIK ->
                CoupleManglikReport(
                    partner1 = m1,
                    partner2 = m2,
                    isMutualCancellation = false,
                    isCompatible = true,
                    verdictLabel = "Mild (Anshik) Manglik · Manageable",
                    guidance = "Only mild Anshik Manglik influence is present; strong Ashtakoota score and Tuesday Hanuman/Mangal prayers harmonize it."
                )

            else ->
                CoupleManglikReport(
                    partner1 = m1,
                    partner2 = m2,
                    isMutualCancellation = false,
                    isCompatible = false,
                    verdictLabel = "Asymmetric Manglik · Review Remedies",
                    guidance = "One chart shows active Purna Manglik placement without full Bhanga. Review Navamsa, Jupiter strength, and traditional Mangal Shanti remedies."
                )
        }
    }

    private fun computeVimshottariDasha(
        chart: BirthChartResult,
        birthYear: Int,
        referenceYear: Int
    ): VimshottariDashaSnapshot {
        val moon = chart.planets.first { it.graha == VedicGraha.MOON }
        val nakSpan = 360.0 / 27.0
        val nakIdx = moon.nakshatraIndex.coerceIn(0, 26)
        val fractionElapsedInNak = ((moon.siderealLongitude % nakSpan) / nakSpan).coerceIn(0.0, 0.9999)

        val startLordIndex = nakIdx % 9
        val birthLord = VIMSHOTTARI_SEQUENCE[startLordIndex]
        val firstBalanceYears = birthLord.years * (1.0 - fractionElapsedInNak)

        val ageYears = (referenceYear - birthYear).coerceAtLeast(0).toDouble()

        var cursorStart = 0.0
        var lordIdx = startLordIndex
        var duration = firstBalanceYears
        var guard = 0
        while (cursorStart + duration < ageYears && guard < 36) {
            cursorStart += duration
            lordIdx = (lordIdx + 1) % 9
            duration = VIMSHOTTARI_SEQUENCE[lordIdx].years
            guard++
        }

        val activeLord = VIMSHOTTARI_SEQUENCE[lordIdx]
        val periodStartYr = birthYear + floor(cursorStart).toInt()
        val periodEndYr = birthYear + floor(cursorStart + duration).toInt()
        val remaining = ((cursorStart + duration) - ageYears).coerceAtLeast(0.1)

        return VimshottariDashaSnapshot(
            birthNakshatraLord = birthLord.name,
            currentMahadashaLord = activeLord.name,
            currentPeriodYears = "$periodStartYr–$periodEndYr",
            remainingYearsInCurrent = remaining
        )
    }

    private fun elementForRashi(rashiIndex: Int): VedicElement = when (rashiIndex.mod(12)) {
        0, 4, 8 -> VedicElement.AGNI
        1, 5, 9 -> VedicElement.PRITHVI
        2, 6, 10 -> VedicElement.VAYU
        else -> VedicElement.JALA
    }

    private fun evaluateElementHarmony(e1: VedicElement, e2: VedicElement): Pair<Int, String> = when {
        e1 == e2 -> 90 to "Shared ${e1.sanskritName} (${e1.englishName}) Tattva creates effortless mutual understanding and natural rhythm."
        (e1 == VedicElement.AGNI && e2 == VedicElement.VAYU) || (e1 == VedicElement.VAYU && e2 == VedicElement.AGNI) ->
            88 to "Agni (Fire) & Vayu (Air) fuel inspiration, lively conversation, and energetic ambition."
        (e1 == VedicElement.PRITHVI && e2 == VedicElement.JALA) || (e1 == VedicElement.JALA && e2 == VedicElement.PRITHVI) ->
            88 to "Prithvi (Earth) & Jala (Water) nourish stability, emotional security, and long-term prosperity."
        (e1 == VedicElement.AGNI && e2 == VedicElement.PRITHVI) || (e1 == VedicElement.PRITHVI && e2 == VedicElement.AGNI) ->
            72 to "Agni sparks vision while Prithvi grounds plans into lasting reality."
        (e1 == VedicElement.VAYU && e2 == VedicElement.JALA) || (e1 == VedicElement.JALA && e2 == VedicElement.VAYU) ->
            70 to "Vayu brings curiosity and Jala brings empathy; mindful listening keeps communication warm."
        else ->
            62 to "Agni (Fire) & Jala (Water) create intense passion and transformative growth when balanced with patience."
    }

    private fun buildPlanetarySynastry(
        c1: ResolvedKundliChart,
        c2: ResolvedKundliChart,
        chart1: BirthChartResult?,
        chart2: BirthChartResult?,
        dasha1: VimshottariDashaSnapshot?,
        dasha2: VimshottariDashaSnapshot?,
        elem1: VedicElement,
        elem2: VedicElement,
        elemScore: Int
    ): List<PlanetarySynastryInsight> {
        val insights = mutableListOf<PlanetarySynastryInsight>()

        // 1. Panch-Tattva Moon Element Harmony
        insights += PlanetarySynastryInsight(
            title = "Panch-Tattva (Elemental Balance)",
            scorePercent = elemScore,
            partner1Value = "${elem1.sanskritName} (${elem1.englishName})",
            partner2Value = "${elem2.sanskritName} (${elem2.englishName})",
            statusLabel = if (elemScore >= 80) "Harmonious" else if (elemScore >= 70) "Complementary" else "Dynamic",
            detail = evaluateElementHarmony(elem1, elem2).second
        )

        // 2. Lagna (Ascendant) Compatibility if birth charts exist
        if (chart1 != null && chart2 != null) {
            val l1Lord = RASHI_LORD_ID[chart1.lagnaRashiIndex]
            val l2Lord = RASHI_LORD_ID[chart2.lagnaRashiIndex]
            val lagnaRelScore = planetaryPairScore(l1Lord, l2Lord)
            val lagnaDist = ((chart2.lagnaRashiIndex - chart1.lagnaRashiIndex + 12) % 12) + 1
            val adjustedLagnaScore = when {
                lagnaDist in setOf(1, 5, 7, 9, 11) -> (lagnaRelScore + 10).coerceAtMost(98)
                lagnaDist in setOf(6, 8) -> (lagnaRelScore - 10).coerceAtLeast(40)
                else -> lagnaRelScore
            }
            insights += PlanetarySynastryInsight(
                title = "Lagna (Ascendant) Synastry",
                scorePercent = adjustedLagnaScore,
                partner1Value = chart1.lagnaRashiName.substringBefore(" "),
                partner2Value = chart2.lagnaRashiName.substringBefore(" "),
                statusLabel = when {
                    adjustedLagnaScore >= 80 -> "Strong Axis ($lagnaDist)"
                    adjustedLagnaScore >= 65 -> "Balanced ($lagnaDist)"
                    else -> "Contrasting ($lagnaDist)"
                },
                detail = "Compares outer personality, life approach, and Ascendant lord friendship across the $lagnaDist-house axis."
            )

            // 3. Venus–Mars Romance & Vitality Synastry
            val venus1 = chart1.planets.first { it.graha == VedicGraha.VENUS }
            val mars2 = chart2.planets.first { it.graha == VedicGraha.MARS }
            val venus2 = chart2.planets.first { it.graha == VedicGraha.VENUS }
            val mars1 = chart1.planets.first { it.graha == VedicGraha.MARS }
            val sep1 = angularSeparationDeg(venus1.siderealLongitude, mars2.siderealLongitude)
            val sep2 = angularSeparationDeg(venus2.siderealLongitude, mars1.siderealLongitude)
            val romanceScore = ((harmonicAngleScore(sep1) + harmonicAngleScore(sep2)) / 2)
            insights += PlanetarySynastryInsight(
                title = "Shukra–Mangala (Venus–Mars) Chemistry",
                scorePercent = romanceScore,
                partner1Value = "Ve ${venus1.rashiName.substringBefore(" ")} / Ma ${mars1.rashiName.substringBefore(" ")}",
                partner2Value = "Ve ${venus2.rashiName.substringBefore(" ")} / Ma ${mars2.rashiName.substringBefore(" ")}",
                statusLabel = if (romanceScore >= 78) "Magnetic" else if (romanceScore >= 62) "Warm" else "Developing",
                detail = "Evaluates cross-chart Venus–Mars sidereal aspects governing romantic warmth, vitality, and mutual spark."
            )

            // 4. Jupiter–Moon Wisdom & Domestic Blessing
            val jup1 = chart1.planets.first { it.graha == VedicGraha.JUPITER }
            val moon2 = chart2.planets.first { it.graha == VedicGraha.MOON }
            val jup2 = chart2.planets.first { it.graha == VedicGraha.JUPITER }
            val moon1 = chart1.planets.first { it.graha == VedicGraha.MOON }
            val wisdomScore = (
                harmonicAngleScore(angularSeparationDeg(jup1.siderealLongitude, moon2.siderealLongitude)) +
                    harmonicAngleScore(angularSeparationDeg(jup2.siderealLongitude, moon1.siderealLongitude))
                ) / 2
            insights += PlanetarySynastryInsight(
                title = "Guru–Chandra (Jupiter–Moon) Blessing",
                scorePercent = wisdomScore,
                partner1Value = "Ju ${jup1.rashiName.substringBefore(" ")}",
                partner2Value = "Ju ${jup2.rashiName.substringBefore(" ")}",
                statusLabel = if (wisdomScore >= 78) "Auspicious" else "Supportive",
                detail = "Measures benefic Jupiter support to each partner's Moon for family wisdom, trust, and emotional protection."
            )
        } else {
            // Moon-Rashi Lord Planetary Synastry fallback when birth time is not entered
            val l1 = RASHI_LORD_ID[c1.rashi.indexZeroBased]
            val l2 = RASHI_LORD_ID[c2.rashi.indexZeroBased]
            val moonLordScore = planetaryPairScore(l1, l2)
            insights += PlanetarySynastryInsight(
                title = "Chandra Adhipati (Moon Lord) Harmony",
                scorePercent = moonLordScore,
                partner1Value = c1.rashiLord,
                partner2Value = c2.rashiLord,
                statusLabel = if (moonLordScore >= 80) "Friendly" else "Adaptive",
                detail = "Enter full birth date & time for both partners to unlock Lagna, Venus–Mars, and Vimshottari Dasha synastry."
            )
        }

        // 5. Vimshottari Mahadasha Synergy
        if (dasha1 != null && dasha2 != null) {
            val d1Id = VIMSHOTTARI_SEQUENCE.firstOrNull { it.name == dasha1.currentMahadashaLord }?.planetId ?: 4
            val d2Id = VIMSHOTTARI_SEQUENCE.firstOrNull { it.name == dasha2.currentMahadashaLord }?.planetId ?: 4
            val dashaScore = planetaryPairScore(d1Id, d2Id)
            insights += PlanetarySynastryInsight(
                title = "Active Vimshottari Mahadasha Synergy",
                scorePercent = dashaScore,
                partner1Value = "${dasha1.currentMahadashaLord} (${dasha1.currentPeriodYears})",
                partner2Value = "${dasha2.currentMahadashaLord} (${dasha2.currentPeriodYears})",
                statusLabel = if (dashaScore >= 80) "Synced Era" else if (dashaScore >= 65) "Supportive" else "Transition Era",
                detail = "Compares both partners' current life-cycle Mahadasha rulers to gauge shared timing and milestone alignment."
            )
        }

        return insights
    }

    private fun computeFiveDimensions(
        ashtakoota: KundliMilanMatchResult,
        dashakoota: DashakootaPoruthamReport,
        manglik: CoupleManglikReport,
        synastry: List<PlanetarySynastryInsight>,
        elemScore: Int,
        relationType: CompatibilityRelationType
    ): List<CompatibilityDimensionScore> {
        fun kootaPct(id: String): Int =
            (ashtakoota.kootas.first { it.id == id }.fraction * 100f).roundToInt()

        val emotional = ((kootaPct("bhakoot") * 0.45 + kootaPct("graha_maitri") * 0.35 + elemScore * 0.20))
            .roundToInt().coerceIn(15, 99)
        val communication = ((kootaPct("graha_maitri") * 0.45 + kootaPct("tara") * 0.30 + kootaPct("gana") * 0.25))
            .roundToInt().coerceIn(15, 99)
        val chemistryBase = (kootaPct("yoni") * 0.50 + kootaPct("vashya") * 0.50)
        val venusMars = synastry.firstOrNull { it.title.contains("Venus") }?.scorePercent
        val chemistry = (if (venusMars != null) chemistryBase * 0.65 + venusMars * 0.35 else chemistryBase)
            .roundToInt().coerceIn(15, 99)

        val rajjuFactor = if (dashakoota.hasRajjuDosha) 45.0 else 95.0
        val manglikFactor = if (manglik.isCompatible) 90.0 else 50.0
        val familyLineage = ((kootaPct("nadi") * 0.40 + rajjuFactor * 0.35 + manglikFactor * 0.25))
            .roundToInt().coerceIn(15, 99)

        val dashaAvg = synastry.firstOrNull { it.title.contains("Dasha") }?.scorePercent ?: elemScore
        val dharmaGrowth = ((kootaPct("varna") * 0.35 + kootaPct("tara") * 0.30 + dashaAvg * 0.35))
            .roundToInt().coerceIn(15, 99)

        val focusHint = when (relationType) {
            CompatibilityRelationType.MARRIAGE -> "lifelong Vivah harmony"
            CompatibilityRelationType.LOVE -> "emotional romance and devotion"
            CompatibilityRelationType.BUSINESS -> "strategic partnership trust"
            CompatibilityRelationType.FRIENDSHIP -> "enduring companionship"
        }

        return listOf(
            CompatibilityDimensionScore(
                id = "emotional",
                label = "Emotional & Lunar Resonance",
                shortAxisLabel = "Emotion",
                scorePercent = emotional,
                insight = "Driven by Bhakoot, Graha Maitri, and Panch-Tattva balance for $focusHint."
            ),
            CompatibilityDimensionScore(
                id = "communication",
                label = "Mindset & Communication",
                shortAxisLabel = "Mindset",
                scorePercent = communication,
                insight = "Reflects planetary friendship, Tara cycle, and Gana temperament alignment."
            ),
            CompatibilityDimensionScore(
                id = "chemistry",
                label = "Chemistry & Attraction",
                shortAxisLabel = "Bond",
                scorePercent = chemistry,
                insight = "Synthesizes Yoni instinct, Vashya magnetism, and Venus–Mars synastry."
            ),
            CompatibilityDimensionScore(
                id = "family",
                label = "Family, Vitality & Longevity",
                shortAxisLabel = "Vitality",
                scorePercent = familyLineage,
                insight = "Combines Nadi Koota, Rajju Porutham, and Manglik Bhanga protection."
            ),
            CompatibilityDimensionScore(
                id = "dharma",
                label = "Dharma & Shared Growth",
                shortAxisLabel = "Dharma",
                scorePercent = dharmaGrowth,
                insight = "Balances Varna ideals, Tara fortune, and active Vimshottari Mahadasha timing."
            )
        )
    }

    private fun buildClassicalRemedies(
        ashtakoota: KundliMilanMatchResult,
        dashakoota: DashakootaPoruthamReport,
        manglik: CoupleManglikReport,
        elem1: VedicElement,
        elem2: VedicElement
    ): List<String> {
        val list = mutableListOf<String>()
        val nadiDosha = ashtakoota.doshaChecks.firstOrNull { it.id == "nadi_dosha" }
        if (nadiDosha?.isPresent == true) {
            list += "Nadi Parihara: Recite Maha Mrityunjaya Mantra and perform traditional Anna-Daan (food charity) & Gau-Seva before Vivah."
        }
        val bhakootDosha = ashtakoota.doshaChecks.firstOrNull { it.id == "bhakoot_dosha" }
        if (bhakootDosha?.isPresent == true) {
            list += "Bhakoot Harmony: Offer yellow flowers to Lord Vishnu / Guru on Thursdays and cultivate transparent financial & family planning."
        }
        if (!manglik.isCompatible) {
            list += "Mangal Shanti: Chant Hanuman Chalisa or Mangal Beej Mantra on Tuesdays and consult a Jyotishi for Kumbh Vivah / Navagraha Shanti."
        }
        if (dashakoota.hasRajjuDosha) {
            list += "Rajju Remedy: Perform Swayamvara Parvati Homam or Rudrabhishekam and choose a highly auspicious Abhijit/Vivah Muhurat."
        }
        if (dashakoota.hasVedhaDosha) {
            list += "Vedha Pacification: Observe Nakshatra Shanti Puja on Janma Nakshatra days to remove subtle obstacles."
        }
        if (list.isEmpty()) {
            list += "Auspicious Alignment: Both North Indian Ashtakoota and South Indian Porutham show strong natural harmony — light a ghee lamp on Fridays and celebrate key milestones during Shubh Muhurat."
        } else if ((elem1 == VedicElement.AGNI && elem2 == VedicElement.JALA) || (elem1 == VedicElement.JALA && elem2 == VedicElement.AGNI)) {
            list += "Tattva Balance: Practice shared meditation or evening Sankalp together to harmonize Fire and Water temperaments."
        }
        return list
    }

    private fun planetaryPairScore(p1: Int, p2: Int): Int {
        val a = p1.coerceIn(0, 8)
        val b = p2.coerceIn(0, 8)
        if (a == b) return 92
        val r1 = EXTENDED_GRAHA_RELATION[a][b]
        val r2 = EXTENDED_GRAHA_RELATION[b][a]
        return when {
            r1 == 2 && r2 == 2 -> 90
            (r1 == 2 && r2 == 1) || (r1 == 1 && r2 == 2) -> 80
            r1 == 1 && r2 == 1 -> 72
            (r1 == 2 && r2 == 0) || (r1 == 0 && r2 == 2) -> 60
            (r1 == 1 && r2 == 0) || (r1 == 0 && r2 == 1) -> 52
            else -> 44
        }
    }

    private fun angularSeparationDeg(a: Double, b: Double): Double {
        val diff = abs(((a - b) % 360.0 + 360.0) % 360.0)
        return if (diff > 180.0) 360.0 - diff else diff
    }

    private fun harmonicAngleScore(sepDeg: Double): Int = when {
        sepDeg <= 15.0 -> 92                  // Conjunction (Yuti)
        abs(sepDeg - 120.0) <= 15.0 -> 90     // Trine (Trikona)
        abs(sepDeg - 60.0) <= 12.0 -> 84      // Sextile (Labha/Sahaja)
        abs(sepDeg - 180.0) <= 14.0 -> 78     // Samasaptaka (Magnetic opposition)
        abs(sepDeg - 90.0) <= 12.0 -> 62      // Kendra dynamic tension
        else -> 72
    }

    private fun stateCoordinates(state: IndianState): Pair<Double, Double> = when (state) {
        IndianState.DELHI -> 28.6139 to 77.2090
        IndianState.MAHARASHTRA -> 19.0760 to 72.8777
        IndianState.UTTAR_PRADESH -> 26.8467 to 80.9462
        IndianState.KARNATAKA -> 12.9716 to 77.5946
        IndianState.TAMIL_NADU -> 13.0827 to 80.2707
        IndianState.WEST_BENGAL -> 22.5726 to 88.3639
        IndianState.GUJARAT -> 23.0225 to 72.5714
        IndianState.RAJASTHAN -> 26.9124 to 75.7873
        IndianState.ODISHA -> 20.2961 to 85.8245
        IndianState.KERALA -> 9.9312 to 76.2673
        IndianState.TELANGANA -> 17.3850 to 78.4867
        IndianState.ANDHRA_PRADESH -> 16.5062 to 80.6480
        IndianState.BIHAR -> 25.5941 to 85.1376
        IndianState.MADHYA_PRADESH -> 23.2599 to 77.4126
        IndianState.PUNJAB -> 30.7333 to 76.7794
        IndianState.ASSAM -> 26.1445 to 91.7362
        else -> 23.1765 to 75.7885 // Ujjain (classical Vedic prime meridian)
    }
}
