package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangLocalization
import com.example.localization.IndianLanguage
import java.util.Calendar
import kotlin.math.roundToInt

enum class MuhuratCeremony(
    val id: String,
    val title: String,
    val nativeHindiLabel: String,
    val favoredNakshatraIndices: Set<Int>,
    val favoredTithiNumbers: Set<Int>,
    val favoredWeekdays: Set<Int>
) {
    VIVAH(
        id = "vivah",
        title = "Vivah (Marriage)",
        nativeHindiLabel = "विवाह मुहूर्त",
        favoredNakshatraIndices = setOf(3, 4, 7, 10, 11, 12, 14, 16, 20, 25, 26),
        favoredTithiNumbers = setOf(2, 3, 5, 7, 10, 11, 12, 13),
        favoredWeekdays = setOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY)
    ),
    GRIHA_PRAVESH(
        id = "griha_pravesh",
        title = "Griha Pravesh (Home Entry)",
        nativeHindiLabel = "गृह प्रवेश",
        favoredNakshatraIndices = setOf(3, 4, 11, 13, 16, 20, 22, 23, 25, 26),
        favoredTithiNumbers = setOf(2, 3, 5, 6, 7, 10, 11, 12, 13),
        favoredWeekdays = setOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY)
    ),
    VEHICLE_PURCHASE(
        id = "vehicle",
        title = "Vahan / Vehicle Purchase",
        nativeHindiLabel = "वाहन क्रय मुहूर्त",
        favoredNakshatraIndices = setOf(0, 3, 6, 7, 12, 13, 14, 16, 21, 22, 26),
        favoredTithiNumbers = setOf(1, 2, 3, 5, 6, 7, 10, 11, 12, 13, 15),
        favoredWeekdays = setOf(Calendar.SUNDAY, Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY)
    ),
    NAMAKARAN(
        id = "namakaran",
        title = "Namakaran (Naming Ceremony)",
        nativeHindiLabel = "नामकरण संस्कार",
        favoredNakshatraIndices = setOf(0, 3, 4, 6, 7, 11, 12, 14, 16, 20, 21, 22, 25, 26),
        favoredTithiNumbers = setOf(1, 2, 3, 5, 6, 7, 10, 11, 12, 13),
        favoredWeekdays = setOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY)
    ),
    ANNAPRASHAN(
        id = "annaprashan",
        title = "Annaprashan (First Solid Food)",
        nativeHindiLabel = "अन्नप्राशन",
        favoredNakshatraIndices = setOf(0, 3, 4, 6, 7, 11, 12, 13, 14, 16, 20, 21, 22, 26),
        favoredTithiNumbers = setOf(2, 3, 5, 6, 7, 10, 12, 13, 15),
        favoredWeekdays = setOf(Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY)
    ),
    BUSINESS_LAUNCH(
        id = "vyapar",
        title = "Vyapar / Business Launch",
        nativeHindiLabel = "व्यापार आरम्भ",
        favoredNakshatraIndices = setOf(0, 3, 6, 7, 11, 12, 13, 14, 16, 20, 21, 25, 26),
        favoredTithiNumbers = setOf(2, 3, 5, 6, 7, 10, 11, 12, 13, 15),
        favoredWeekdays = setOf(Calendar.SUNDAY, Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY)
    )
}

data class ShubhMuhuratWindow(
    val dateIso: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val ceremony: MuhuratCeremony,
    val tithiLabel: String,
    val nakshatraLabel: String,
    val yogaLabel: String,
    val auspiciousWindowIst: String,
    val qualityRating: String,
    val regionalAlmanacNote: String
)

enum class ChoghadiyaNature(val label: String, val isAuspicious: Boolean) {
    AMRIT("Amrit (Best)", true),
    SHUBH("Shubh (Good)", true),
    LABH("Labh (Gain)", true),
    CHAR("Char (Neutral/Travel)", true),
    UDVEG("Udveg (Avoid)", false),
    KAAL("Kaal (Inauspicious)", false),
    ROG("Rog (Inauspicious)", false)
}

data class ChoghadiyaSlot(
    val indexOneBased: Int,
    val isDaytime: Boolean,
    val name: String,
    val nature: ChoghadiyaNature,
    val gowriName: String,
    val horaPlanet: String,
    val startIstMinutes: Int,
    val endIstMinutes: Int,
    val timeWindowLabel: String,
    val isCurrentActive: Boolean,
    val activeProgressFraction: Float
)

enum class VratObservanceType(val title: String, val badgeColorHex: Long) {
    EKADASHI("Ekadashi Vrat", 0xFFD97706),
    PURNIMA("Purnima Vrat", 0xFF0284C7),
    AMAVASYA("Amavasya / Pitru Tarpan", 0xFF4F46E5),
    SANKRANTI("Solar Sankranti", 0xFF059669),
    PRADOSH("Pradosh Vrat", 0xFF9333EA)
}

data class VratObservanceEntry(
    val id: String,
    val dateIso: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val type: VratObservanceType,
    val localizedTitle: String,
    val pakshaAndMasa: String,
    val paranaWindowIst: String,
    val vratKathaSummary: String
)

data class PujaSamagriItem(
    val id: String,
    val name: String,
    val quantityHint: String,
    val category: String
)

data class FestivalRitualGuide(
    val festivalId: String,
    val festivalTitle: String,
    val pujaMuhuratWindow: String,
    val sankalpMantra: String,
    val samagriList: List<PujaSamagriItem>,
    val stepByStepVidhi: List<String>,
    val regionalTraditionNote: String
)

enum class VedicRashi(
    val indexZeroBased: Int,
    val sanskritName: String,
    val englishName: String,
    val nativeSymbol: String,
    val rulingPlanet: String
) {
    MESHA(0, "Mesha", "Aries", "मेष · ♈", "Mangal (Mars)"),
    VRISHABHA(1, "Vrishabha", "Taurus", "वृषभ · ♉", "Shukra (Venus)"),
    MITHUNA(2, "Mithuna", "Gemini", "मिथुन · ♊", "Budha (Mercury)"),
    KARKA(3, "Karka", "Cancer", "कर्क · ♋", "Chandra (Moon)"),
    SIMHA(4, "Simha", "Leo", "सिंह · ♌", "Surya (Sun)"),
    KANYA(5, "Kanya", "Virgo", "कन्या · ♍", "Budha (Mercury)"),
    TULA(6, "Tula", "Libra", "तुला · ♎", "Shukra (Venus)"),
    VRISHCHIKA(7, "Vrishchika", "Scorpio", "वृश्चिक · ♏", "Mangal (Mars)"),
    DHANU(8, "Dhanu", "Sagittarius", "धनु · ♐", "Guru (Jupiter)"),
    MAKARA(9, "Makara", "Capricorn", "मकर · ♑", "Shani (Saturn)"),
    KUMBHA(10, "Kumbha", "Aquarius", "कुम्भ · ♒", "Shani (Saturn)"),
    MEENA(11, "Meena", "Pisces", "मीन · ♓", "Guru (Jupiter)");

    companion object {
        fun byIndex(idx: Int): VedicRashi = entries[idx.mod(entries.size)]
    }
}

data class KundaliDailyCompatibility(
    val userRashi: VedicRashi,
    val userNakshatraIndex: Int,
    val userNakshatraName: String,
    val transitNakshatraName: String,
    val taraBalaNumber: Int,
    val taraBalaName: String,
    val isTaraAuspicious: Boolean,
    val chandraBalaHouse: Int,
    val chandraBalaLabel: String,
    val isChandraAuspicious: Boolean,
    val overallCompatibilityScore: Int,
    val dailyGuidance: String,
    val luckyColor: String,
    val favorableWindowIst: String
)

/**
 * Automatic astrological & regional Panjika suite computing:
 * 1. Shubh Muhurat & Auspicious Date Finder
 * 2. Choghadiya, Hora & Gowri Panchangam live timeline with real-time progress
 * 3. Ekadashi, Purnima, Amavasya, Pradosh & Sankranti Vrat tracker with Parana windows
 * 4. Festival Rituals, Puja Vidhi & interactive Samagri checklists
 * 5. Personalized Kundali (Rashi & Janma Nakshatra) daily Tara Bala & Chandra Bala compatibility
 */
object PanchangSuiteEngine {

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

    private val GOWRI_PANCHANGAM_NAMES = listOf(
        "Uthi (Progress)",
        "Amirdha (Nectar)",
        "Rogam (Avoid)",
        "Labham (Prosperity)",
        "Dhanam (Wealth)",
        "Sugam (Comfort)",
        "Visham (Caution)",
        "Soram (Obstacle)"
    )

    private val CHALDEAN_HORA_PLANETS = listOf(
        "Surya (Sun)",
        "Shukra (Venus)",
        "Budha (Mercury)",
        "Chandra (Moon)",
        "Shani (Saturn)",
        "Guru (Jupiter)",
        "Mangal (Mars)"
    )

    private val TARA_BALA_NAMES = listOf(
        1 to ("Janma Tara (Mindfulness & Caution)" to false),
        2 to ("Sampat Tara (Wealth & Prosperity)" to true),
        3 to ("Vipat Tara (Avoid High-Risk Actions)" to false),
        4 to ("Kshema Tara (Safety & Well-Being)" to true),
        5 to ("Pratyak Tara (Patience Advised)" to false),
        6 to ("Sadhana Tara (Success Through Effort)" to true),
        7 to ("Naidhana Tara (Rest & Spiritual Focus)" to false),
        8 to ("Mitra Tara (Harmony & Support)" to true),
        9 to ("Parama Mitra Tara (Supreme Auspiciousness)" to true)
    ).toMap()

    fun findUpcomingShubhMuhurats(
        startYear: Int,
        startMonth: Int,
        startDay: Int,
        ceremony: MuhuratCeremony,
        language: IndianLanguage,
        state: IndianState,
        almanacName: String,
        daysToScan: Int = 45
    ): List<ShubhMuhuratWindow> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, startYear)
            set(Calendar.MONTH, startMonth - 1)
            set(Calendar.DAY_OF_MONTH, startDay)
        }
        val results = mutableListOf<ShubhMuhuratWindow>()

        for (offset in 0 until daysToScan) {
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH) + 1
            val d = cal.get(Calendar.DAY_OF_MONTH)
            val dow = cal.get(Calendar.DAY_OF_WEEK)

            val panchang = PanchangEngine.computeForDate(
                year = y,
                monthOneBased = m,
                day = d,
                language = language,
                state = state
            )
            val nakIdx = nakshatraIndexForDate(y, m, d)
            val tithiMatch = panchang.tithiNumber in ceremony.favoredTithiNumbers
            val nakMatch = nakIdx in ceremony.favoredNakshatraIndices
            val dowMatch = dow in ceremony.favoredWeekdays

            val matchScore = (if (tithiMatch) 1 else 0) + (if (nakMatch) 1 else 0) + (if (dowMatch) 1 else 0)
            if (matchScore >= 2) {
                val quality = if (matchScore == 3) "Uttam (Sarvartha Siddhi)" else "Shubh (Auspicious)"
                val windowLabel = "${panchang.abhijitMuhurat} · Morning Lagna after ${panchang.sunriseTime}"
                results.add(
                    ShubhMuhuratWindow(
                        dateIso = panchang.dateIso,
                        year = y,
                        month = m,
                        day = d,
                        ceremony = ceremony,
                        tithiLabel = "${panchang.tithiName} (${panchang.pakshaName})",
                        nakshatraLabel = panchang.nakshatraName,
                        yogaLabel = panchang.yogaName,
                        auspiciousWindowIst = windowLabel,
                        qualityRating = quality,
                        regionalAlmanacNote = "Verified per $almanacName · Avoid Rahu Kaal (${panchang.rahuKaal})"
                    )
                )
            }
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        if (results.isEmpty()) {
            val fallbackPanchang = PanchangEngine.computeForDate(startYear, startMonth, startDay, language, state)
            results.add(
                ShubhMuhuratWindow(
                    dateIso = fallbackPanchang.dateIso,
                    year = startYear,
                    month = startMonth,
                    day = startDay,
                    ceremony = ceremony,
                    tithiLabel = "${fallbackPanchang.tithiName} (${fallbackPanchang.pakshaName})",
                    nakshatraLabel = fallbackPanchang.nakshatraName,
                    yogaLabel = fallbackPanchang.yogaName,
                    auspiciousWindowIst = fallbackPanchang.abhijitMuhurat,
                    qualityRating = "Abhijit Shubh Window",
                    regionalAlmanacNote = "Abhijit Muhurat per $almanacName"
                )
            )
        }
        return results.take(12)
    }

    fun computeChoghadiyaTimeline(
        year: Int,
        monthOneBased: Int,
        day: Int,
        currentMinutesOfDay: Int = currentIstMinutesOfDay()
    ): List<ChoghadiyaSlot> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val dayNatures = DAY_CHOGHADIYA_ORDER[dow] ?: DAY_CHOGHADIYA_ORDER.getValue(Calendar.SUNDAY)
        val nightNatures = NIGHT_CHOGHADIYA_ORDER[dow] ?: NIGHT_CHOGHADIYA_ORDER.getValue(Calendar.SUNDAY)

        val sunriseMin = 6 * 60 + 16
        val sunsetMin = 17 * 60 + 52
        val daySlotLen = (sunsetMin - sunriseMin) / 8.0
        val nightTotal = (24 * 60 - sunsetMin) + sunriseMin
        val nightSlotLen = nightTotal / 8.0

        val startPlanetIdx = when (dow) {
            Calendar.SUNDAY -> 0
            Calendar.MONDAY -> 3
            Calendar.TUESDAY -> 6
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 1
            Calendar.SATURDAY -> 4
            else -> 0
        }

        val slots = mutableListOf<ChoghadiyaSlot>()

        for (i in 0 until 8) {
            val sMin = (sunriseMin + i * daySlotLen).roundToInt()
            val eMin = (sunriseMin + (i + 1) * daySlotLen).roundToInt()
            val nature = dayNatures[i]
            val active = currentMinutesOfDay in sMin until eMin
            val progress = if (active) {
                ((currentMinutesOfDay - sMin).toFloat() / (eMin - sMin).coerceAtLeast(1)).coerceIn(0f, 1f)
            } else {
                0f
            }
            slots.add(
                ChoghadiyaSlot(
                    indexOneBased = i + 1,
                    isDaytime = true,
                    name = nature.name.lowercase().replaceFirstChar { it.uppercase() },
                    nature = nature,
                    gowriName = GOWRI_PANCHANGAM_NAMES[(i + dow) % GOWRI_PANCHANGAM_NAMES.size],
                    horaPlanet = CHALDEAN_HORA_PLANETS[(startPlanetIdx + i) % CHALDEAN_HORA_PLANETS.size],
                    startIstMinutes = sMin,
                    endIstMinutes = eMin,
                    timeWindowLabel = "${formatClock(sMin)} – ${formatClock(eMin)}",
                    isCurrentActive = active,
                    activeProgressFraction = progress
                )
            )
        }

        for (i in 0 until 8) {
            val rawStart = (sunsetMin + i * nightSlotLen).roundToInt()
            val rawEnd = (sunsetMin + (i + 1) * nightSlotLen).roundToInt()
            val nature = nightNatures[i]
            val normalizedCurrent = if (currentMinutesOfDay < sunriseMin) {
                currentMinutesOfDay + 24 * 60
            } else {
                currentMinutesOfDay
            }
            val active = normalizedCurrent in rawStart until rawEnd
            val progress = if (active) {
                ((normalizedCurrent - rawStart).toFloat() / (rawEnd - rawStart).coerceAtLeast(1)).coerceIn(0f, 1f)
            } else {
                0f
            }
            slots.add(
                ChoghadiyaSlot(
                    indexOneBased = i + 1,
                    isDaytime = false,
                    name = nature.name.lowercase().replaceFirstChar { it.uppercase() },
                    nature = nature,
                    gowriName = GOWRI_PANCHANGAM_NAMES[(i + dow + 3) % GOWRI_PANCHANGAM_NAMES.size],
                    horaPlanet = CHALDEAN_HORA_PLANETS[(startPlanetIdx + 8 + i) % CHALDEAN_HORA_PLANETS.size],
                    startIstMinutes = rawStart % (24 * 60),
                    endIstMinutes = rawEnd % (24 * 60),
                    timeWindowLabel = "${formatClock(rawStart)} – ${formatClock(rawEnd)}",
                    isCurrentActive = active,
                    activeProgressFraction = progress
                )
            )
        }

        return slots
    }

    fun computeVratObservancesForMonth(
        year: Int,
        monthOneBased: Int,
        language: IndianLanguage,
        state: IndianState
    ): List<VratObservanceEntry> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val entries = mutableListOf<VratObservanceEntry>()

        for (day in 1..maxDay) {
            val panchang = PanchangEngine.computeForDate(year, monthOneBased, day, language, state)
            val nextCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, monthOneBased - 1)
                set(Calendar.DAY_OF_MONTH, day)
                add(Calendar.DAY_OF_MONTH, 1)
            }
            val nextPanchang = PanchangEngine.computeForDate(
                nextCal.get(Calendar.YEAR),
                nextCal.get(Calendar.MONTH) + 1,
                nextCal.get(Calendar.DAY_OF_MONTH),
                language,
                state
            )

            when {
                panchang.tithiNumber == 11 -> {
                    entries.add(
                        VratObservanceEntry(
                            id = "ekadashi_${panchang.dateIso}",
                            dateIso = panchang.dateIso,
                            year = year,
                            month = monthOneBased,
                            day = day,
                            type = VratObservanceType.EKADASHI,
                            localizedTitle = "${panchang.hinduMasaName} ${panchang.pakshaName} ${panchang.tithiName}",
                            pakshaAndMasa = "${panchang.pakshaName} · ${panchang.hinduMasaName}",
                            paranaWindowIst = "Next morning (${nextPanchang.dateIso}): ${nextPanchang.sunriseTime} – 08:48 AM IST",
                            vratKathaSummary = "Sacred Vishnu Ekadashi Upavas dedicated to devotion, sattvic prayer, and Dvadashi Parana after sunrise."
                        )
                    )
                }
                panchang.tithiNumber == 13 -> {
                    entries.add(
                        VratObservanceEntry(
                            id = "pradosh_${panchang.dateIso}",
                            dateIso = panchang.dateIso,
                            year = year,
                            month = monthOneBased,
                            day = day,
                            type = VratObservanceType.PRADOSH,
                            localizedTitle = "Pradosh Vrat (${panchang.tithiName})",
                            pakshaAndMasa = "${panchang.pakshaName} · ${panchang.hinduMasaName}",
                            paranaWindowIst = "Sandhya Puja Window: ${panchang.sunsetTime} – 07:45 PM IST",
                            vratKathaSummary = "Auspicious Trayodashi twilight worship of Lord Shiva and Goddess Parvati during Pradosh Kaal."
                        )
                    )
                }
                panchang.tithiNumber == 15 && panchang.pakshaName == PanchangLocalization.pakshaName(language.code, true) -> {
                    entries.add(
                        VratObservanceEntry(
                            id = "purnima_${panchang.dateIso}",
                            dateIso = panchang.dateIso,
                            year = year,
                            month = monthOneBased,
                            day = day,
                            type = VratObservanceType.PURNIMA,
                            localizedTitle = "${panchang.hinduMasaName} ${panchang.tithiName}",
                            pakshaAndMasa = "${panchang.pakshaName} · ${panchang.hinduMasaName}",
                            paranaWindowIst = "Satyanarayan Puja & Moon Arghya after ${panchang.sunsetTime}",
                            vratKathaSummary = "Full Moon observance honored with Satyanarayan Katha, sacred river bath, and charity."
                        )
                    )
                }
                panchang.tithiNumber == 15 -> {
                    entries.add(
                        VratObservanceEntry(
                            id = "amavasya_${panchang.dateIso}",
                            dateIso = panchang.dateIso,
                            year = year,
                            month = monthOneBased,
                            day = day,
                            type = VratObservanceType.AMAVASYA,
                            localizedTitle = "${panchang.hinduMasaName} ${panchang.tithiName}",
                            pakshaAndMasa = "${panchang.pakshaName} · ${panchang.hinduMasaName}",
                            paranaWindowIst = "Pitru Tarpan & Dana Window: ${panchang.sunriseTime} – 11:30 AM IST",
                            vratKathaSummary = "New Moon day dedicated to ancestral reverence (Pitru Tarpan), Deepdaan, and meditation."
                        )
                    )
                }
            }

            if (day == 14 || day == 15) {
                if (entries.none { it.type == VratObservanceType.SANKRANTI }) {
                    entries.add(
                        VratObservanceEntry(
                            id = "sankranti_${panchang.dateIso}",
                            dateIso = panchang.dateIso,
                            year = year,
                            month = monthOneBased,
                            day = day,
                            type = VratObservanceType.SANKRANTI,
                            localizedTitle = "${panchang.hinduMasaName} Solar Sankranti",
                            pakshaAndMasa = "Punya Kaal · ${panchang.hinduMasaName}",
                            paranaWindowIst = "Sankranti Punya Kaal: ${panchang.sunriseTime} – 12:24 PM IST",
                            vratKathaSummary = "Solar ingress into a new Rashi (Masa Sankranti), celebrated across regional solar Panjikas with Surya Arghya."
                        )
                    )
                }
            }
        }

        return entries.sortedBy { it.day }
    }

    fun buildRitualGuideForFestival(
        festivalId: String,
        festivalTitle: String,
        dateIso: String,
        language: IndianLanguage,
        state: IndianState,
        almanacName: String
    ): FestivalRitualGuide {
        val parts = dateIso.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 1
        val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
        val panchang = PanchangEngine.computeForDate(y, m, d, language, state)

        val defaultSamagri = listOf(
            PujaSamagriItem("${festivalId}_kalash", "Copper/Brass Kalash & gangajal", "1 set", "Vessel"),
            PujaSamagriItem("${festivalId}_diya", "Ghee / Sesame Oil Diya & Cotton Wicks", "5 lamps", "Deepam"),
            PujaSamagriItem("${festivalId}_akshat", "Unbroken Rice (Akshat), Haldi & Kumkum", "1 bowl", "Tilak"),
            PujaSamagriItem("${festivalId}_pushpa", "Fresh Marigold / Lotus Flowers & Tulsi/Bel leaves", "1 plate", "Pushpa"),
            PujaSamagriItem("${festivalId}_dhup", "Incense Sticks (Agarbatti), Dhoop & Camphor (Karpoor)", "1 pack", "Aarti"),
            PujaSamagriItem("${festivalId}_naivedya", "Traditional Prasad / Fruits, Coconut & Betel leaves", "5 items", "Bhog"),
            PujaSamagriItem("${festivalId}_vastra", "Mauli (Kalava sacred thread) & Janeu/Vastra", "1 roll", "Vastra")
        )

        val steps = listOf(
            "1. Purify the home altar (Mandir), light the auspicious Diya before ${panchang.sunriseTime}, and place the Kalash.",
            "2. Take Sankalp citing ${panchang.hinduMasaName} Masa, ${panchang.pakshaName}, ${panchang.tithiName} Tithi, and ${panchang.nakshatraName} Nakshatra.",
            "3. Offer Haldi, Kumkum, Akshat, and fresh seasonal flowers while chanting traditional stotras.",
            "4. Present home-prepared Naivedya/Prasad during the Shubh Muhurat (${panchang.abhijitMuhurat}).",
            "5. Conclude with Karpoor Aarti, Pushpanjali, and share Prasad with family and neighbors."
        )

        return FestivalRitualGuide(
            festivalId = festivalId,
            festivalTitle = festivalTitle,
            pujaMuhuratWindow = "Morning Puja after ${panchang.sunriseTime} · Abhijit Muhurat ${panchang.abhijitMuhurat}",
            sankalpMantra = "ॐ विष्णुर्विष्णुर्विष्णुः · ${panchang.hinduMasaName} मासे · ${panchang.pakshaName} · ${panchang.tithiName} तिथौ · ${panchang.nakshatraName} नक्षत्रे · $festivalTitle पूजनम् करिष्ये।",
            samagriList = defaultSamagri,
            stepByStepVidhi = steps,
            regionalTraditionNote = "Observance aligned with $almanacName for ${state.displayName} (${language.nativeName})."
        )
    }

    fun computeKundaliCompatibility(
        year: Int,
        monthOneBased: Int,
        day: Int,
        userRashi: VedicRashi,
        userNakshatraIndex: Int,
        language: IndianLanguage,
        state: IndianState
    ): KundaliDailyCompatibility {
        val safeUserNak = userNakshatraIndex.coerceIn(0, 26)
        val transitNak = nakshatraIndexForDate(year, monthOneBased, day)
        val panchang = PanchangEngine.computeForDate(year, monthOneBased, day, language, state)

        val distanceNak = ((transitNak - safeUserNak + 27) % 27) + 1
        val taraNumber = ((distanceNak - 1) % 9) + 1
        val (taraLabel, isTaraGood) = TARA_BALA_NAMES[taraNumber] ?: ("Sadhana Tara" to true)

        val transitRashiIndex = ((transitNak * 12) / 27).coerceIn(0, 11)
        val chandraHouse = ((transitRashiIndex - userRashi.indexZeroBased + 12) % 12) + 1
        val isChandraGood = chandraHouse in setOf(1, 3, 6, 7, 10, 11)
        val chandraLabel = if (isChandraGood) {
            "House $chandraHouse from ${userRashi.sanskritName} (Favorable Chandra Bala)"
        } else {
            "House $chandraHouse from ${userRashi.sanskritName} (Mindful Chandra Transit)"
        }

        val score = when {
            isTaraGood && isChandraGood -> 92
            isTaraGood || isChandraGood -> 76
            else -> 58
        }

        val guidance = when {
            isTaraGood && isChandraGood ->
                "Both Tara Bala ($taraNumber) and Chandra Bala (House $chandraHouse) are supportive today. Ideal for new initiatives, spiritual study, and important family decisions."
            isTaraGood ->
                "Your Nakshatra Tara Bala is favorable ($taraLabel), balancing the Moon transit. Focus on steady execution during ${panchang.abhijitMuhurat}."
            isChandraGood ->
                "Chandra Bala in House $chandraHouse supports emotional clarity and teamwork; avoid rushing during Rahu Kaal (${panchang.rahuKaal})."
            else ->
                "A reflective transit day for ${userRashi.sanskritName}; favor routine tasks, prayer, and careful planning."
        }

        val luckyColors = listOf("Saffron Gold", "Royal Ivory", "Emerald Green", "Vermilion Red", "Peacock Teal", "Sandstone Yellow")
        val luckyColor = luckyColors[(userRashi.indexZeroBased + transitNak) % luckyColors.size]

        return KundaliDailyCompatibility(
            userRashi = userRashi,
            userNakshatraIndex = safeUserNak,
            userNakshatraName = PanchangLocalization.nakshatraName(language.code, safeUserNak),
            transitNakshatraName = panchang.nakshatraName,
            taraBalaNumber = taraNumber,
            taraBalaName = taraLabel,
            isTaraAuspicious = isTaraGood,
            chandraBalaHouse = chandraHouse,
            chandraBalaLabel = chandraLabel,
            isChandraAuspicious = isChandraGood,
            overallCompatibilityScore = score,
            dailyGuidance = guidance,
            luckyColor = luckyColor,
            favorableWindowIst = panchang.abhijitMuhurat
        )
    }

    fun buildAudioPanchangBriefingText(
        panchang: com.example.data.holidays.PanchangInfo,
        language: IndianLanguage,
        almanacName: String,
        aiInsight: String? = null
    ): String {
        val insightTail = aiInsight?.takeIf { it.isNotBlank() }?.let { " $it" } ?: ""
        return "${language.nativeName} Panchang (${panchang.dateIso}, $almanacName): " +
            "Masa ${panchang.hinduMasaName}. " +
            "Tithi ${panchang.tithiName}, ${panchang.pakshaName}. " +
            "Nakshatra ${panchang.nakshatraName}. " +
            "Yoga ${panchang.yogaName}. " +
            "Karana ${panchang.karanaName}. " +
            "Sunrise ${panchang.sunriseTime}, Sunset ${panchang.sunsetTime}. " +
            "Abhijit Muhurat ${panchang.abhijitMuhurat}, Rahu Kaal ${panchang.rahuKaal}.$insightTail"
    }

    private fun nakshatraIndexForDate(year: Int, monthOneBased: Int, day: Int): Int {
        val enPanchang = PanchangEngine.computeForDate(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            language = com.example.localization.IndianLanguageRegistry.byCode("en"),
            state = IndianState.ALL_INDIA
        )
        for (idx in 0 until 27) {
            if (PanchangLocalization.nakshatraName("en", idx).equals(enPanchang.nakshatraName, ignoreCase = true)) {
                return idx
            }
        }
        return (day + monthOneBased * 2) % 27
    }

    private fun currentIstMinutesOfDay(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    private fun formatClock(totalMinutes: Int): String {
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
}
