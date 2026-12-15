package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangLocalization
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import kotlin.math.abs

enum class CompatibilityRelationType(
    val id: String,
    val label: String,
    val subtitle: String
) {
    MARRIAGE("marriage", "Vivah (Marriage)", "Full 36-Guna Ashtakoota Milan & lifelong harmony"),
    LOVE("love", "Love & Romance", "Emotional resonance, attraction & mutual understanding"),
    BUSINESS("business", "Business Partner", "Financial synergy, trust & complementary leadership"),
    FRIENDSHIP("friendship", "Friendship", "Mental wavelength, loyalty & shared temperament")
}

enum class KundliInputMode(val label: String) {
    BIRTH_DETAILS("Birth Date & Time"),
    RASHI_NAKSHATRA("Rashi & Nakshatra")
}

enum class KundliMatchVerdict(
    val label: String,
    val badgeSummary: String
) {
    UTTAM("Uttam Milan", "Highly Auspicious Match (28–36 Gunas)"),
    SHUBH("Shubh Milan", "Very Good Compatibility (24–27.5 Gunas)"),
    MADHYAM("Madhyam Milan", "Good & Workable Match (18–23.5 Gunas)"),
    NEEDS_REMEDY("Caution / Remedies Advised", "Below 18 Gunas — Consult & Review Remedies")
}

data class KundliPartnerProfile(
    val name: String,
    val inputMode: KundliInputMode = KundliInputMode.BIRTH_DETAILS,
    val birthYear: Int = 1996,
    val birthMonth: Int = 5,
    val birthDay: Int = 14,
    val birthHour24: Int = 9,
    val birthMinute: Int = 30,
    val birthPlace: String = "New Delhi",
    val birthState: IndianState = IndianState.DELHI,
    val selectedRashi: VedicRashi = VedicRashi.MESHA,
    val selectedNakshatraIndex: Int = 0,
    val nakshatraPada: Int = 1
) {
    fun formattedBirthDateIso(): String = "%04d-%02d-%02d".format(birthYear, birthMonth, birthDay)

    fun formattedBirthTime(): String {
        val amPm = if (birthHour24 < 12) "AM" else "PM"
        val h12 = when {
            birthHour24 == 0 -> 12
            birthHour24 > 12 -> birthHour24 - 12
            else -> birthHour24
        }
        return "%02d:%02d %s".format(h12, birthMinute, amPm)
    }
}

data class ResolvedKundliChart(
    val displayName: String,
    val rashi: VedicRashi,
    val nakshatraIndex: Int,
    val nakshatraName: String,
    val nakshatraPada: Int,
    val sunRashiName: String,
    val tithiName: String,
    val varna: String,
    val vashya: String,
    val yoni: String,
    val gana: String,
    val nadi: String,
    val rashiLord: String,
    val derivedFromBirthChart: Boolean,
    val birthSummaryLabel: String
)

data class AshtakootaKootaScore(
    val id: String,
    val name: String,
    val sanskritTitle: String,
    val earnedPoints: Double,
    val maxPoints: Double,
    val partner1Attribute: String,
    val partner2Attribute: String,
    val statusLabel: String,
    val briefExplanation: String
) {
    val fraction: Float
        get() = if (maxPoints <= 0.0) 0f else (earnedPoints / maxPoints).toFloat().coerceIn(0f, 1f)
}

data class KundliDoshaCheck(
    val id: String,
    val title: String,
    val isPresent: Boolean,
    val severityLabel: String,
    val detail: String
)

data class KundliMilanMatchResult(
    val relationType: CompatibilityRelationType,
    val partner1: ResolvedKundliChart,
    val partner2: ResolvedKundliChart,
    val kootas: List<AshtakootaKootaScore>,
    val totalEarnedPoints: Double,
    val totalMaxPoints: Double,
    val percentage: Int,
    val verdict: KundliMatchVerdict,
    val doshaChecks: List<KundliDoshaCheck>
) {
    fun formattedGunaScore(): String {
        val earnedStr = if (totalEarnedPoints % 1.0 == 0.0) {
            totalEarnedPoints.toInt().toString()
        } else {
            "%.1f".format(totalEarnedPoints)
        }
        return "$earnedStr / ${totalMaxPoints.toInt()}"
    }
}

/**
 * Pure-Kotlin classical Vedic Ashtakoota Milan (36-Guna) compatibility engine.
 * Supports deriving exact Lahiri-sidereal Moon Rashi & Janma Nakshatra from birth date/time/state
 * via [PanchangEngine] or direct Rashi/Nakshatra selection, and calculates all 8 traditional Kootas:
 * Varna (1), Vashya (2), Tara (3), Yoni (4), Graha Maitri (5), Gana (6), Bhakoot (7), and Nadi (8).
 */
object KundliMatchingEngine {

    // Traditional Varna rank by Rashi index (0=Mesha .. 11=Meena):
    // 0=Shudra, 1=Vaishya, 2=Kshatriya, 3=Brahmin
    private val RASHI_VARNA_RANK = intArrayOf(
        2, 1, 0, 3, // Mesha(Kshatriya), Vrishabha(Vaishya), Mithuna(Shudra), Karka(Brahmin)
        2, 1, 0, 3, // Simha(Kshatriya), Kanya(Vaishya), Tula(Shudra), Vrishchika(Brahmin)
        2, 1, 0, 3  // Dhanu(Kshatriya), Makara(Vaishya), Kumbha(Shudra), Meena(Brahmin)
    )
    private val VARNA_LABELS = listOf("Shudra", "Vaishya", "Kshatriya", "Brahmin")

    // Traditional Vashya groups by Rashi index:
    // 0=Chatushpada (Quadruped), 1=Manava/Dwipada (Human), 2=Jalachara (Water), 3=Vanachara (Wild/Leo), 4=Keeta (Insect/Scorpio)
    private val RASHI_VASHYA_GROUP = intArrayOf(
        0, 0, 1, 2, // Mesha, Vrishabha, Mithuna, Karka
        3, 1, 1, 4, // Simha, Kanya, Tula, Vrishchika
        0, 2, 1, 2  // Dhanu, Makara, Kumbha, Meena
    )
    private val VASHYA_LABELS = listOf("Chatushpada", "Manava (Human)", "Jalachara (Water)", "Vanachara (Wild)", "Keeta")

    // Symmetric Vashya compatibility matrix (0.0 to 2.0)
    private val VASHYA_MATRIX = arrayOf(
        doubleArrayOf(2.0, 1.0, 1.0, 0.5, 1.0), // Chatushpada
        doubleArrayOf(1.0, 2.0, 1.5, 0.5, 1.0), // Manava
        doubleArrayOf(1.0, 1.5, 2.0, 1.0, 1.0), // Jalachara
        doubleArrayOf(0.5, 0.5, 1.0, 2.0, 0.5), // Vanachara
        doubleArrayOf(1.0, 1.0, 1.0, 0.5, 2.0)  // Keeta
    )

    // 14 Classical Yoni animals for all 27 Nakshatras (0=Ashwini .. 26=Revati)
    // 0=Ashwa(Horse), 1=Gaja(Elephant), 2=Mesha(Sheep), 3=Sarpa(Serpent), 4=Shwana(Dog),
    // 5=Marjara(Cat), 6=Mushaka(Rat), 7=Gau(Cow), 8=Mahisha(Buffalo), 9=Vyaghra(Tiger),
    // 10=Mriga(Deer), 11=Vanara(Monkey), 12=Nakula(Mongoose), 13=Simha(Lion)
    private val NAKSHATRA_YONI = intArrayOf(
        0, 1, 2, 3, 3, 4, 5, 2, 5, // Ashwini..Ashlesha
        6, 6, 7, 8, 9, 8, 9, 10, 10, // Magha..Jyeshtha
        4, 11, 12, 11, 13, 0, 13, 7, 1 // Mula..Revati
    )
    private val YONI_LABELS = listOf(
        "Ashwa (Horse)", "Gaja (Elephant)", "Mesha (Sheep)", "Sarpa (Serpent)",
        "Shwana (Dog)", "Marjara (Cat)", "Mushaka (Rat)", "Gau (Cow)",
        "Mahisha (Buffalo)", "Vyaghra (Tiger)", "Mriga (Deer)", "Vanara (Monkey)",
        "Nakula (Mongoose)", "Simha (Lion)"
    )

    // Traditional sworn-enemy Yoni pairs (score = 0)
    private val ENEMY_YONI_PAIRS = setOf(
        0 to 8, 8 to 0,   // Horse - Buffalo
        1 to 13, 13 to 1, // Elephant - Lion
        2 to 11, 11 to 2, // Sheep - Monkey
        3 to 12, 12 to 3, // Serpent - Mongoose
        4 to 10, 10 to 4, // Dog - Deer
        5 to 6, 6 to 5,   // Cat - Rat
        7 to 9, 9 to 7    // Cow - Tiger
    )

    // Classical friendly Yoni groups (score = 3)
    private val FRIENDLY_YONI_PAIRS = setOf(
        0 to 10, 10 to 0, 1 to 7, 7 to 1, 2 to 7, 7 to 2,
        4 to 11, 11 to 4, 7 to 8, 8 to 7, 9 to 13, 13 to 9
    )

    // Planetary Rashi Lord IDs: 0=Sun, 1=Moon, 2=Mars, 3=Mercury, 4=Jupiter, 5=Venus, 6=Saturn
    private val RASHI_LORD_ID = intArrayOf(
        2, 5, 3, 1, // Mesha(Mars), Vrishabha(Venus), Mithuna(Mercury), Karka(Moon)
        0, 3, 5, 2, // Simha(Sun), Kanya(Mercury), Tula(Venus), Vrishchika(Mars)
        4, 6, 6, 4  // Dhanu(Jupiter), Makara(Saturn), Kumbha(Saturn), Meena(Jupiter)
    )

    // Natural planetary friendship matrix (2=Friend, 1=Neutral, 0=Enemy) per Parashara Hora Shastra
    // Order: 0=Sun, 1=Moon, 2=Mars, 3=Mercury, 4=Jupiter, 5=Venus, 6=Saturn
    private val GRAHA_RELATION = arrayOf(
        intArrayOf(2, 2, 2, 1, 2, 0, 0), // Sun
        intArrayOf(2, 2, 1, 2, 1, 1, 1), // Moon
        intArrayOf(2, 2, 2, 0, 2, 1, 1), // Mars
        intArrayOf(2, 0, 1, 2, 1, 2, 1), // Mercury
        intArrayOf(2, 2, 2, 0, 2, 0, 1), // Jupiter
        intArrayOf(0, 0, 1, 2, 1, 2, 2), // Venus
        intArrayOf(0, 0, 0, 2, 1, 2, 2)  // Saturn
    )

    // Gana by Nakshatra (0=Deva, 1=Manushya, 2=Rakshasa)
    private val NAKSHATRA_GANA = intArrayOf(
        0, 1, 2, 1, 0, 1, 0, 0, 2, // Ashwini..Ashlesha
        2, 1, 1, 0, 2, 0, 2, 0, 2, // Magha..Jyeshtha
        2, 1, 1, 0, 2, 2, 1, 1, 0  // Mula..Revati
    )
    private val GANA_LABELS = listOf("Deva (Divine)", "Manushya (Human)", "Rakshasa (Fierce)")

    // Nadi by Nakshatra (0=Adi/Vata, 1=Madhya/Pitta, 2=Antya/Kapha)
    // Classical snake sequence: 0,1,2, 2,1,0, 0,1,2, 2,1,0, ...
    private val NAKSHATRA_NADI = intArrayOf(
        0, 1, 2, 2, 1, 0, 0, 1, 2,
        2, 1, 0, 0, 1, 2, 2, 1, 0,
        0, 1, 2, 2, 1, 0, 0, 1, 2
    )
    private val NADI_LABELS = listOf("Adi (Vata)", "Madhya (Pitta)", "Antya (Kapha)")

    fun resolveChart(
        profile: KundliPartnerProfile,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en")
    ): ResolvedKundliChart {
        val cleanName = profile.name.trim().ifBlank { "Partner" }
        val langCode = language.code.lowercase()

        val rashi: VedicRashi
        val nakIdx: Int
        val pada: Int
        val sunRashiName: String
        val tithiName: String
        val derived: Boolean
        val birthSummary: String

        if (profile.inputMode == KundliInputMode.BIRTH_DETAILS) {
            val minuteOfDay = (profile.birthHour24.coerceIn(0, 23) * 60) + profile.birthMinute.coerceIn(0, 59)
            val panchang = PanchangEngine.computeForDate(
                year = profile.birthYear.coerceIn(1930, 2026),
                monthOneBased = profile.birthMonth.coerceIn(1, 12),
                day = profile.birthDay.coerceIn(1, 31),
                language = language,
                state = profile.birthState,
                locationLabel = profile.birthPlace.ifBlank { profile.birthState.displayName },
                observationMinuteIst = minuteOfDay
            )
            rashi = VedicRashi.byIndex(panchang.moonRashiIndex)
            nakIdx = panchang.nakshatraIndex.coerceIn(0, 26)
            pada = panchang.nakshatraPada.coerceIn(1, 4)
            sunRashiName = panchang.sunRashiName.ifBlank { rashi.sanskritName }
            tithiName = "${panchang.pakshaName} ${panchang.tithiName}"
            derived = true
            birthSummary = "${profile.formattedBirthDateIso()} · ${profile.formattedBirthTime()} · ${profile.birthPlace.ifBlank { profile.birthState.displayName }}"
        } else {
            rashi = profile.selectedRashi
            nakIdx = profile.selectedNakshatraIndex.coerceIn(0, 26)
            pada = profile.nakshatraPada.coerceIn(1, 4)
            sunRashiName = rashi.sanskritName
            tithiName = "Selected Directly"
            derived = false
            birthSummary = "${rashi.sanskritName} (${rashi.englishName}) · Pada $pada"
        }

        val nakName = PanchangLocalization.nakshatraName(langCode, nakIdx)
        val varnaLabel = VARNA_LABELS[RASHI_VARNA_RANK[rashi.indexZeroBased]]
        val vashyaLabel = VASHYA_LABELS[RASHI_VASHYA_GROUP[rashi.indexZeroBased]]
        val yoniLabel = YONI_LABELS[NAKSHATRA_YONI[nakIdx]]
        val ganaLabel = GANA_LABELS[NAKSHATRA_GANA[nakIdx]]
        val nadiLabel = NADI_LABELS[NAKSHATRA_NADI[nakIdx]]

        return ResolvedKundliChart(
            displayName = cleanName,
            rashi = rashi,
            nakshatraIndex = nakIdx,
            nakshatraName = nakName,
            nakshatraPada = pada,
            sunRashiName = sunRashiName,
            tithiName = tithiName,
            varna = varnaLabel,
            vashya = vashyaLabel,
            yoni = yoniLabel,
            gana = ganaLabel,
            nadi = nadiLabel,
            rashiLord = rashi.rulingPlanet,
            derivedFromBirthChart = derived,
            birthSummaryLabel = birthSummary
        )
    }

    fun calculateAshtakootaMatch(
        partner1Profile: KundliPartnerProfile,
        partner2Profile: KundliPartnerProfile,
        relationType: CompatibilityRelationType = CompatibilityRelationType.MARRIAGE,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en")
    ): KundliMilanMatchResult {
        val c1 = resolveChart(partner1Profile, language)
        val c2 = resolveChart(partner2Profile, language)

        val r1 = c1.rashi.indexZeroBased
        val r2 = c2.rashi.indexZeroBased
        val n1 = c1.nakshatraIndex
        val n2 = c2.nakshatraIndex

        // 1. Varna (max 1)
        val varnaRank1 = RASHI_VARNA_RANK[r1]
        val varnaRank2 = RASHI_VARNA_RANK[r2]
        val varnaScore = if (varnaRank2 >= varnaRank1 || abs(varnaRank1 - varnaRank2) <= 1) 1.0 else 0.5

        // 2. Vashya (max 2)
        val vashyaScore = VASHYA_MATRIX[RASHI_VASHYA_GROUP[r1]][RASHI_VASHYA_GROUP[r2]]

        // 3. Tara (max 3) — 9-star cycle checked mutually
        val tara12 = (((n2 - n1) + 27) % 27) % 9 + 1
        val tara21 = (((n1 - n2) + 27) % 27) % 9 + 1
        val auspiciousTaras = setOf(1, 2, 4, 6, 8, 9)
        val taraGood1 = tara12 in auspiciousTaras
        val taraGood2 = tara21 in auspiciousTaras
        val taraScore = when {
            taraGood1 && taraGood2 -> 3.0
            taraGood1 || taraGood2 -> 1.5
            else -> 0.0
        }

        // 4. Yoni (max 4)
        val y1 = NAKSHATRA_YONI[n1]
        val y2 = NAKSHATRA_YONI[n2]
        val yoniScore = when {
            y1 == y2 -> 4.0
            (y1 to y2) in ENEMY_YONI_PAIRS -> 0.0
            (y1 to y2) in FRIENDLY_YONI_PAIRS -> 3.0
            abs(y1 - y2) <= 3 -> 2.0
            else -> 1.0
        }

        // 5. Graha Maitri (max 5)
        val lord1 = RASHI_LORD_ID[r1]
        val lord2 = RASHI_LORD_ID[r2]
        val rel12 = GRAHA_RELATION[lord1][lord2]
        val rel21 = GRAHA_RELATION[lord2][lord1]
        val maitriScore = when {
            lord1 == lord2 || (rel12 == 2 && rel21 == 2) -> 5.0
            (rel12 == 2 && rel21 == 1) || (rel12 == 1 && rel21 == 2) -> 4.0
            rel12 == 1 && rel21 == 1 -> 3.0
            (rel12 == 2 && rel21 == 0) || (rel12 == 0 && rel21 == 2) -> 1.0
            (rel12 == 1 && rel21 == 0) || (rel12 == 0 && rel21 == 1) -> 0.5
            else -> 0.0
        }

        // 6. Gana (max 6)
        val g1 = NAKSHATRA_GANA[n1]
        val g2 = NAKSHATRA_GANA[n2]
        val ganaScore = when {
            g1 == g2 -> 6.0
            (g1 == 0 && g2 == 1) || (g1 == 1 && g2 == 0) -> 5.5
            (g1 == 0 && g2 == 2) || (g1 == 2 && g2 == 0) -> 1.0
            else -> 0.0 // Manushya + Rakshasa classical Gana clash
        }

        // 7. Bhakoot (max 7) — relative Rashi house count (1..12)
        val houseOffset = ((r2 - r1) + 12) % 12 + 1
        val bhakootDoshaAxis = houseOffset in setOf(2, 12, 5, 9, 6, 8)
        val bhakootCancelledByLord = lord1 == lord2 || (rel12 == 2 && rel21 == 2)
        val bhakootScore = if (!bhakootDoshaAxis) 7.0 else 0.0

        // 8. Nadi (max 8) — Adi / Madhya / Antya
        val nadi1 = NAKSHATRA_NADI[n1]
        val nadi2 = NAKSHATRA_NADI[n2]
        val nadiDoshaPresent = nadi1 == nadi2
        val nadiException = nadiDoshaPresent && (r1 == r2 && n1 != n2 || n1 == n2 && c1.nakshatraPada != c2.nakshatraPada)
        val nadiScore = if (!nadiDoshaPresent) 8.0 else 0.0

        val kootas = listOf(
            AshtakootaKootaScore(
                id = "varna",
                name = "Varna",
                sanskritTitle = "वर्ण (Spiritual & Ego)",
                earnedPoints = varnaScore,
                maxPoints = 1.0,
                partner1Attribute = c1.varna,
                partner2Attribute = c2.varna,
                statusLabel = if (varnaScore >= 1.0) "Harmonious" else "Moderate",
                briefExplanation = "Measures shared values, work ethic, and spiritual growth compatibility."
            ),
            AshtakootaKootaScore(
                id = "vashya",
                name = "Vashya",
                sanskritTitle = "वश्य (Mutual Attraction)",
                earnedPoints = vashyaScore,
                maxPoints = 2.0,
                partner1Attribute = c1.vashya,
                partner2Attribute = c2.vashya,
                statusLabel = when {
                    vashyaScore >= 1.5 -> "Strong"
                    vashyaScore >= 1.0 -> "Balanced"
                    else -> "Needs Patience"
                },
                briefExplanation = "Indicates natural magnetism, mutual influence, and emotional receptivity."
            ),
            AshtakootaKootaScore(
                id = "tara",
                name = "Tara",
                sanskritTitle = "तारा (Destiny & Health)",
                earnedPoints = taraScore,
                maxPoints = 3.0,
                partner1Attribute = "Tara #$tara12",
                partner2Attribute = "Tara #$tara21",
                statusLabel = when {
                    taraScore >= 3.0 -> "Auspicious"
                    taraScore >= 1.5 -> "Mixed"
                    else -> "Sensitive"
                },
                briefExplanation = "Evaluates mutual fortune, longevity, and star-cycle support between Janma Nakshatras."
            ),
            AshtakootaKootaScore(
                id = "yoni",
                name = "Yoni",
                sanskritTitle = "योनि (Intimacy & Instinct)",
                earnedPoints = yoniScore,
                maxPoints = 4.0,
                partner1Attribute = c1.yoni,
                partner2Attribute = c2.yoni,
                statusLabel = when {
                    yoniScore >= 3.0 -> "Excellent"
                    yoniScore >= 2.0 -> "Good"
                    else -> "Contrasting"
                },
                briefExplanation = "Reflects physical comfort, affectionate warmth, and instinctive understanding."
            ),
            AshtakootaKootaScore(
                id = "graha_maitri",
                name = "Graha Maitri",
                sanskritTitle = "ग्रह मैत्री (Mental Chemistry)",
                earnedPoints = maitriScore,
                maxPoints = 5.0,
                partner1Attribute = c1.rashiLord,
                partner2Attribute = c2.rashiLord,
                statusLabel = when {
                    maitriScore >= 4.0 -> "Deep Friendship"
                    maitriScore >= 3.0 -> "Friendly"
                    else -> "Different Styles"
                },
                briefExplanation = "Planetary lord harmony governing daily communication, intellectual bond, and peace."
            ),
            AshtakootaKootaScore(
                id = "gana",
                name = "Gana",
                sanskritTitle = "गण (Temperament)",
                earnedPoints = ganaScore,
                maxPoints = 6.0,
                partner1Attribute = c1.gana,
                partner2Attribute = c2.gana,
                statusLabel = when {
                    ganaScore >= 5.0 -> "Aligned"
                    ganaScore >= 1.0 -> "Complementary"
                    else -> "Gana Contrast"
                },
                briefExplanation = "Compares core temperament (Deva, Manushya, Rakshasa) in everyday life."
            ),
            AshtakootaKootaScore(
                id = "bhakoot",
                name = "Bhakoot",
                sanskritTitle = "भकूट (Prosperity & Family)",
                earnedPoints = bhakootScore,
                maxPoints = 7.0,
                partner1Attribute = "${c1.rashi.sanskritName} (1)",
                partner2Attribute = "${c2.rashi.sanskritName} ($houseOffset)",
                statusLabel = when {
                    !bhakootDoshaAxis -> "Auspicious"
                    bhakootCancelledByLord -> "Parihara (Cancelled)"
                    else -> "Bhakoot Axis ($houseOffset-${14 - houseOffset})"
                },
                briefExplanation = "Moon-sign house distance influencing family prosperity, emotional rhythm, and stability."
            ),
            AshtakootaKootaScore(
                id = "nadi",
                name = "Nadi",
                sanskritTitle = "नाड़ी (Vitality & Lineage)",
                earnedPoints = nadiScore,
                maxPoints = 8.0,
                partner1Attribute = c1.nadi,
                partner2Attribute = c2.nadi,
                statusLabel = when {
                    !nadiDoshaPresent -> "Excellent (8/8)"
                    nadiException -> "Nadi Exception"
                    else -> "Same Nadi"
                },
                briefExplanation = "Highest-weight Koota representing physiological balance, vitality, and generational wellness."
            )
        )

        val totalEarned = kootas.sumOf { it.earnedPoints }
        val totalMax = 36.0
        val pct = ((totalEarned / totalMax) * 100.0).toInt().coerceIn(0, 100)
        val verdict = when {
            totalEarned >= 28.0 -> KundliMatchVerdict.UTTAM
            totalEarned >= 24.0 -> KundliMatchVerdict.SHUBH
            totalEarned >= 18.0 -> KundliMatchVerdict.MADHYAM
            else -> KundliMatchVerdict.NEEDS_REMEDY
        }

        val doshas = listOf(
            KundliDoshaCheck(
                id = "nadi_dosha",
                title = "Nadi Dosha",
                isPresent = nadiDoshaPresent,
                severityLabel = when {
                    !nadiDoshaPresent -> "Clear (No Dosha)"
                    nadiException -> "Mitigated (Nadi Parihara)"
                    else -> "Present (Same ${c1.nadi})"
                },
                detail = when {
                    !nadiDoshaPresent -> "Distinct Nadis (${c1.nadi} & ${c2.nadi}) give full 8/8 points for vitality."
                    nadiException -> "Classical exception applies due to different Nakshatra/Pada; review remedies with Gemini AI."
                    else -> "Both charts share ${c1.nadi}; Maha Mrityunjaya Jap and charity remedies are traditionally suggested."
                }
            ),
            KundliDoshaCheck(
                id = "bhakoot_dosha",
                title = "Bhakoot Dosha",
                isPresent = bhakootDoshaAxis,
                severityLabel = when {
                    !bhakootDoshaAxis -> "Clear (7/7 Gunas)"
                    bhakootCancelledByLord -> "Cancelled by Graha Maitri"
                    else -> "Present ($houseOffset-${14 - houseOffset} Axis)"
                },
                detail = when {
                    !bhakootDoshaAxis -> "Favorable Moon-sign relationship supporting domestic joy and financial growth."
                    bhakootCancelledByLord -> "Friendly Rashi Lords (${c1.rashiLord} & ${c2.rashiLord}) classically cancel Bhakoot Dosha."
                    else -> "Moon signs sit in a sensitive house axis; mindful communication and Venus/Jupiter remedies help."
                }
            ),
            KundliDoshaCheck(
                id = "gana_dosha",
                title = "Gana Alignment",
                isPresent = ganaScore <= 1.0,
                severityLabel = if (ganaScore > 1.0) "Balanced (${ganaScore}/6)" else "Temperament Contrast",
                detail = if (ganaScore > 1.0) {
                    "${c1.gana} & ${c2.gana} temperaments complement each other smoothly."
                } else {
                    "${c1.gana} & ${c2.gana} approach conflict differently; strong Graha Maitri helps bridge differences."
                }
            )
        )

        return KundliMilanMatchResult(
            relationType = relationType,
            partner1 = c1,
            partner2 = c2,
            kootas = kootas,
            totalEarnedPoints = totalEarned,
            totalMaxPoints = totalMax,
            percentage = pct,
            verdict = verdict,
            doshaChecks = doshas
        )
    }
}
