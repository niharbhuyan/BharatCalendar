package com.example.data.panchang

import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.PanchangLocalization
import com.example.localization.IndianLanguage
import java.util.Calendar

enum class PersonalDayVerdict(val label: String, val badgeText: String) {
    ATI_UTTAM("Ati Uttam · Highly Favorable", "Ati Uttam"),
    SHUBH("Shubh · Favorable Day", "Shubh"),
    MADHYAM("Madhyam · Balanced Day", "Balanced"),
    CAUTION("Savdhani · Observe Caution", "Caution")
}

data class PanchakStatus(
    val isActive: Boolean,
    val panchakType: String,
    val severityLabel: String,
    val guidance: String
)

data class BhadraStatus(
    val isActive: Boolean,
    val lokaName: String,
    val guidance: String
)

data class PersonalizedDayScoreReport(
    val dateIso: String,
    val userRashi: VedicRashi,
    val userNakshatraName: String,
    val transitNakshatraName: String,
    val transitMoonRashi: VedicRashi,
    val tarabalaIndex: Int, // 1..9
    val tarabalaName: String,
    val isTarabalaFavorable: Boolean,
    val chandrabalaHouse: Int, // 1..12
    val isChandrabalaFavorable: Boolean,
    val panchak: PanchakStatus,
    val bhadra: BhadraStatus,
    val score: Int,
    val verdict: PersonalDayVerdict,
    val summaryGuidance: String
)

/**
 * Computes a personalized daily Vedic favorability overlay (0..100) from the user's
 * saved Janma Rashi & Janma Nakshatra against today's Panchang transit, combining
 * Tarabala (9-star cycle), Chandrabala (12-house Moon transit), Panchak, and Bhadra (Vishti Karana).
 */
object PersonalizedDayScoreEngine {

    private val TARABALA_NAMES = listOf(
        "Janma Tara (Self)",
        "Sampat Tara (Prosperity)",
        "Vipat Tara (Obstacles)",
        "Kshema Tara (Well-being)",
        "Pratyak Tara (Hurdles)",
        "Sadhaka Tara (Achievement)",
        "Naidhana Tara (Caution)",
        "Mitra Tara (Friendly)",
        "Parama Mitra Tara (Supreme Ally)"
    )

    private val FAVORABLE_TARABALA = setOf(2, 4, 6, 8, 9)
    private val FAVORABLE_CHANDRABALA_HOUSES = setOf(1, 3, 6, 7, 10, 11)

    // Last 5 Nakshatras (0-based indices): Dhanishta (22), Shatabhisha (23),
    // Purva Bhadrapada (24), Uttara Bhadrapada (25), Revati (26)
    private val PANCHAK_NAKSHATRA_INDICES = setOf(22, 23, 24, 25, 26)

    fun computeForDate(
        year: Int,
        monthOneBased: Int,
        day: Int,
        userRashi: VedicRashi,
        userNakshatraIndex: Int,
        language: IndianLanguage,
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null,
        panchangOverride: PanchangInfo? = null
    ): PersonalizedDayScoreReport {
        val panchang = panchangOverride ?: PanchangEngine.computeForDate(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude
        )

        val cal = Calendar.getInstance().apply {
            set(year, monthOneBased - 1, day, 6, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val weekdayZeroSun = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)

        val safeUserNakIdx = userNakshatraIndex.coerceIn(0, 26)
        val userNakName = PanchangLocalization.nakshatraName(language.code, safeUserNakIdx)

        // Resolve transit Nakshatra index from Panchnag or fallback astronomical index
        val transitNakIdx = (0..26).firstOrNull { idx ->
            PanchangLocalization.nakshatraName(language.code, idx).equals(panchang.nakshatraName, ignoreCase = true) ||
                PanchangLocalization.nakshatraName("en", idx).equals(panchang.nakshatraName, ignoreCase = true)
        } ?: ((day + monthOneBased * 3 + year) % 27)

        val transitRashiIdx = ((transitNakIdx * 12) / 27).coerceIn(0, 11)
        val transitRashi = VedicRashi.byIndex(transitRashiIdx)

        // 1. Tarabala (1..9)
        val distanceNak = ((transitNakIdx - safeUserNakIdx + 27) % 27)
        val tarabalaIndex = (distanceNak % 9) + 1
        val tarabalaName = TARABALA_NAMES[tarabalaIndex - 1]
        val isTaraFavorable = tarabalaIndex in FAVORABLE_TARABALA

        // 2. Chandrabala (1..12)
        val chandrabalaHouse = ((transitRashiIdx - userRashi.indexZeroBased + 12) % 12) + 1
        val isChandraFavorable = chandrabalaHouse in FAVORABLE_CHANDRABALA_HOUSES

        // 3. Panchak check (Dhanishta..Revati)
        val panchakActive = transitNakIdx in PANCHAK_NAKSHATRA_INDICES
        val panchakStatus = if (!panchakActive) {
            PanchakStatus(
                isActive = false,
                panchakType = "No Panchak",
                severityLabel = "Clear",
                guidance = "Moon is outside Dhanishta–Revati; free of Panchak restrictions."
            )
        } else {
            when (weekdayZeroSun) {
                0 -> PanchakStatus(true, "Rog Panchak", "Caution", "Sunday Panchak: prioritize rest, health care, and avoid physical overexertion.")
                1 -> PanchakStatus(true, "Raj Panchak", "Mild / Good for Work", "Monday Panchak: favorable for administration, career, and property duties.")
                2 -> PanchakStatus(true, "Agni Panchak", "Strict Caution", "Tuesday Panchak: avoid fire rituals, construction starts, and heavy machinery risks.")
                5 -> PanchakStatus(true, "Chor Panchak", "Caution", "Friday Panchak: avoid risky travel, lending cash, or unprotected valuables.")
                6 -> PanchakStatus(true, "Mrityu Panchak", "High Caution", "Saturday Panchak: postpone major new ventures and stick to routine prayer.")
                else -> PanchakStatus(true, "Shubh Panchak", "Mild", "Mid-week Panchak: suitable for devotional and charitable deeds; avoid southern roof/wood work.")
            }
        }

        // 4. Bhadra (Vishti Karana) check
        val isShukla = panchang.tithiIndex in 0..14
        val isVishti = panchang.karanaName.contains("vishti", ignoreCase = true) ||
            panchang.karanaName.contains("विष्टि", ignoreCase = true) ||
            panchang.karanaName.contains("bhadra", ignoreCase = true) ||
            // Classical Vishti occurrences: Shukla 4/8/11/15 & Krishna 3/7/10/14
            (isShukla && panchang.tithiNumber in setOf(4, 8, 11, 15)) ||
            (!isShukla && panchang.tithiNumber in setOf(3, 7, 10, 14))

        val bhadraStatus = if (!isVishti) {
            BhadraStatus(
                isActive = false,
                lokaName = "No Bhadra",
                guidance = "Vishti Karana is absent today — auspicious for normal ceremonies."
            )
        } else {
            val loka = when (transitRashiIdx) {
                0, 1, 2, 7 -> "Swarga Loka (Upper Realm · Mild)"
                3, 4, 10, 11 -> "Prithvi Loka (Earth · Avoid New Starts)"
                else -> "Patala Loka (Nether Realm · Moderate)"
            }
            val guidance = if (loka.startsWith("Prithvi")) {
                "Prithvi-Loka Bhadra active during Vishti Karana: avoid Griha Pravesh, Vivah, or Raksha rituals during Bhadra span."
            } else {
                "Bhadra resides in $loka — gentler impact, though verify exact Karana end time before ceremonies."
            }
            BhadraStatus(isActive = true, lokaName = loka, guidance = guidance)
        }

        // 5. Composite score (0..100)
        var score = 56
        score += when (tarabalaIndex) {
            2, 4, 6, 8, 9 -> 20
            1 -> 6
            else -> -14
        }
        score += when (chandrabalaHouse) {
            1, 3, 6, 7, 10, 11 -> 18
            4, 8, 12 -> -16
            else -> 2
        }
        if (panchakStatus.isActive) {
            score -= when (weekdayZeroSun) {
                2, 6 -> 12
                0, 5 -> 8
                else -> 2
            }
        }
        if (bhadraStatus.isActive) {
            score -= if (bhadraStatus.lokaName.startsWith("Prithvi")) 12 else 5
        }
        val holidaysToday = HolidayDatabase.holidaysForDate(year, monthOneBased, day, state)
        if (holidaysToday.isNotEmpty()) score += 4

        val finalScore = score.coerceIn(15, 99)
        val verdict = when {
            finalScore >= 80 -> PersonalDayVerdict.ATI_UTTAM
            finalScore >= 62 -> PersonalDayVerdict.SHUBH
            finalScore >= 44 -> PersonalDayVerdict.MADHYAM
            else -> PersonalDayVerdict.CAUTION
        }

        val summary = buildString {
            append("${verdict.label} ($finalScore/100) for ${userRashi.sanskritName}. ")
            append("Tarabala: $tarabalaName; Chandrabala: ${chandrabalaHouse}th house. ")
            if (panchakStatus.isActive) append("${panchakStatus.panchakType} active. ")
            if (bhadraStatus.isActive) append("Bhadra (${bhadraStatus.lokaName}).")
        }.trim()

        return PersonalizedDayScoreReport(
            dateIso = panchang.dateIso,
            userRashi = userRashi,
            userNakshatraName = userNakName,
            transitNakshatraName = panchang.nakshatraName,
            transitMoonRashi = transitRashi,
            tarabalaIndex = tarabalaIndex,
            tarabalaName = tarabalaName,
            isTarabalaFavorable = isTaraFavorable,
            chandrabalaHouse = chandrabalaHouse,
            isChandrabalaFavorable = isChandraFavorable,
            panchak = panchakStatus,
            bhadra = bhadraStatus,
            score = finalScore,
            verdict = verdict,
            summaryGuidance = summary
        )
    }
}
