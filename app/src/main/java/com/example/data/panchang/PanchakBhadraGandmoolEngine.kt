package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangLocalization
import com.example.data.holidays.TraditionalCalendarMath
import com.example.localization.IndianLanguage
import java.util.Calendar
import kotlin.math.floor
import kotlin.math.roundToInt

enum class CautionSeverity(val label: String) {
    CLEAR("Clear"),
    MILD("Mild Caution"),
    MODERATE("Moderate Caution"),
    HIGH("High Caution")
}

enum class AlertWindowKind(val label: String) {
    PANCHAK("Panchak"),
    BHADRA("Bhadra"),
    GANDMOOL("Gandmool")
}

data class PanchakWindowEntry(
    val dateIso: String,
    val panchakType: String,
    val severity: CautionSeverity,
    val nakshatraName: String,
    val weekdayName: String,
    val spanSummary: String,
    val allowedActivities: String,
    val avoidActivities: String
)

data class BhadraWindowEntry(
    val dateIso: String,
    val bhadraStartIst: String,
    val bhadraEndIst: String,
    val lokaName: String,
    val isPrithviLoka: Boolean,
    val tithiContext: String,
    val severity: CautionSeverity,
    val guidance: String
)

data class GandmoolWindowEntry(
    val dateIso: String,
    val nakshatraName: String,
    val nakshatraIndex: Int,
    val pada: Int,
    val endTimeIst: String,
    val shantiNote: String
)

data class CombinedCautionTimelineItem(
    val id: String,
    val kind: AlertWindowKind,
    val dateIso: String,
    val title: String,
    val subtitle: String,
    val severity: CautionSeverity,
    val guidance: String
)

data class PanchakBhadraGandmoolReport(
    val selectedDateIso: String,
    val todayPanchak: PanchakWindowEntry?,
    val todayBhadra: BhadraWindowEntry?,
    val todayGandmool: GandmoolWindowEntry?,
    val upcomingPanchak: List<PanchakWindowEntry>,
    val upcomingBhadra: List<BhadraWindowEntry>,
    val upcomingGandmool: List<GandmoolWindowEntry>,
    val timeline: List<CombinedCautionTimelineItem>,
    val todayHeadlineBadge: String
)

/**
 * Pure-Kotlin astronomical tracker computing monthly Panchak windows (Dhanishta 3rd pada to Revati),
 * exact Vishti Karana (Bhadra) IST start/end spans & Vaas Loka (Swarga/Prithvi/Patala),
 * and Gandmool Nakshatra days (Ashwini, Ashlesha, Magha, Jyeshtha, Mula, Revati) with auto-alerting.
 */
object PanchakBhadraGandmoolEngine {

    private const val IST_OFFSET_MINUTES = 330.0
    private val PANCHAK_NAKSHATRA_INDICES = setOf(22, 23, 24, 25, 26)
    private val GANDMOOL_NAKSHATRA_INDICES = setOf(0, 8, 9, 17, 18, 26)

    // Classic Vishti Karana elongation intervals (degrees):
    // Shukla 4 (42..48), Shukla 8 (84..90), Shukla 11 (126..132), Shukla 15 (168..174),
    // Krishna 3 (204..210), Krishna 7 (246..252), Krishna 10 (288..294), Krishna 14 (330..336)
    private val VISHTI_INTERVALS = listOf(
        42.0 to 48.0,
        84.0 to 90.0,
        126.0 to 132.0,
        168.0 to 174.0,
        204.0 to 210.0,
        246.0 to 252.0,
        288.0 to 294.0,
        330.0 to 336.0
    )

    fun computeReport(
        startYear: Int,
        startMonthOneBased: Int,
        startDay: Int,
        daysToScan: Int = 30,
        language: IndianLanguage,
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null
    ): PanchakBhadraGandmoolReport {
        val scanDays = daysToScan.coerceIn(7, 45)
        val probe = Calendar.getInstance().apply {
            set(Calendar.YEAR, startYear)
            set(Calendar.MONTH, startMonthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, startDay)
            set(Calendar.HOUR_OF_DAY, 6)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val panchakList = mutableListOf<PanchakWindowEntry>()
        val bhadraList = mutableListOf<BhadraWindowEntry>()
        val gandmoolList = mutableListOf<GandmoolWindowEntry>()

        for (offset in 0 until scanDays) {
            val y = probe.get(Calendar.YEAR)
            val m = probe.get(Calendar.MONTH) + 1
            val d = probe.get(Calendar.DAY_OF_MONTH)
            val dowZeroSun = (probe.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
            val panchang = PanchangEngine.computeForDate(
                year = y,
                monthOneBased = m,
                day = d,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude
            )

            evaluatePanchakForDay(
                dateIso = panchang.dateIso,
                nakshatraIndex = panchang.nakshatraIndex,
                nakshatraPada = panchang.nakshatraPada,
                nakshatraName = panchang.nakshatraName,
                nakshatraEndIst = panchang.nakshatraEndTimeIst,
                weekdayName = panchang.varaName.ifBlank {
                    language.weekdaysFull.getOrElse(dowZeroSun) { "Day" }
                },
                weekdayZeroSun = dowZeroSun
            )?.let { panchakList.add(it) }

            evaluateBhadraForDay(
                year = y,
                monthOneBased = m,
                day = d,
                dateIso = panchang.dateIso,
                tithiContext = "${panchang.pakshaName} ${panchang.tithiName}",
                moonRashiIndex = panchang.moonRashiIndex
            )?.let { bhadraList.add(it) }

            evaluateGandmoolForDay(
                dateIso = panchang.dateIso,
                nakshatraIndex = panchang.nakshatraIndex,
                nakshatraPada = panchang.nakshatraPada,
                nakshatraName = panchang.nakshatraName,
                endTimeIst = panchang.nakshatraEndTimeIst
            )?.let { gandmoolList.add(it) }

            probe.add(Calendar.DAY_OF_MONTH, 1)
        }

        val todayIso = "%04d-%02d-%02d".format(startYear, startMonthOneBased, startDay)
        val todayPanchak = panchakList.firstOrNull { it.dateIso == todayIso }
        val todayBhadra = bhadraList.firstOrNull { it.dateIso == todayIso }
        val todayGandmool = gandmoolList.firstOrNull { it.dateIso == todayIso }

        val timeline = buildList {
            panchakList.forEach { p ->
                add(
                    CombinedCautionTimelineItem(
                        id = "panchak_${p.dateIso}",
                        kind = AlertWindowKind.PANCHAK,
                        dateIso = p.dateIso,
                        title = "${p.panchakType} (${p.nakshatraName})",
                        subtitle = "${p.weekdayName} · ${p.spanSummary}",
                        severity = p.severity,
                        guidance = "Avoid: ${p.avoidActivities} · Allowed: ${p.allowedActivities}"
                    )
                )
            }
            bhadraList.forEach { b ->
                add(
                    CombinedCautionTimelineItem(
                        id = "bhadra_${b.dateIso}",
                        kind = AlertWindowKind.BHADRA,
                        dateIso = b.dateIso,
                        title = "Bhadra (${b.lokaName})",
                        subtitle = "${b.bhadraStartIst} – ${b.bhadraEndIst} · ${b.tithiContext}",
                        severity = b.severity,
                        guidance = b.guidance
                    )
                )
            }
            gandmoolList.forEach { g ->
                add(
                    CombinedCautionTimelineItem(
                        id = "gandmool_${g.dateIso}",
                        kind = AlertWindowKind.GANDMOOL,
                        dateIso = g.dateIso,
                        title = "Gandmool: ${g.nakshatraName} (Pada ${g.pada})",
                        subtitle = "Active until ${g.endTimeIst}",
                        severity = CautionSeverity.MODERATE,
                        guidance = g.shantiNote
                    )
                )
            }
        }.sortedWith(compareBy({ it.dateIso }, { it.kind.ordinal }))

        val activeTags = buildList {
            if (todayPanchak != null) add(todayPanchak.panchakType)
            if (todayBhadra != null) add(if (todayBhadra.isPrithviLoka) "Prithvi Bhadra" else "Bhadra")
            if (todayGandmool != null) add("Gandmool (${todayGandmool.nakshatraName})")
        }
        val headline = if (activeTags.isEmpty()) {
            "Clear · No Panchak/Bhadra/Gandmool"
        } else {
            activeTags.joinToString(" · ")
        }

        return PanchakBhadraGandmoolReport(
            selectedDateIso = todayIso,
            todayPanchak = todayPanchak,
            todayBhadra = todayBhadra,
            todayGandmool = todayGandmool,
            upcomingPanchak = panchakList,
            upcomingBhadra = bhadraList,
            upcomingGandmool = gandmoolList,
            timeline = timeline,
            todayHeadlineBadge = headline
        )
    }

    private fun evaluatePanchakForDay(
        dateIso: String,
        nakshatraIndex: Int,
        nakshatraPada: Int,
        nakshatraName: String,
        nakshatraEndIst: String,
        weekdayName: String,
        weekdayZeroSun: Int
    ): PanchakWindowEntry? {
        if (nakshatraIndex !in PANCHAK_NAKSHATRA_INDICES) return null
        // Dhanishta starts Panchak in its 3rd Pada (though full day is marked for conservative awareness)
        if (nakshatraIndex == 22 && nakshatraPada < 2) return null

        val (type, severity, allowed, avoid) = when (weekdayZeroSun) {
            0 -> Quad(
                "Rog Panchak",
                CautionSeverity.MODERATE,
                "Daily puja, rest, Ayurvedic healing, charity",
                "Long strenuous travel, major new vows or physical overwork"
            )
            1 -> Quad(
                "Raj Panchak",
                CautionSeverity.MILD,
                "Government, career, administrative, & property paperwork",
                "Roof beams, south-facing travel without Sankalp"
            )
            2 -> Quad(
                "Agni Panchak",
                CautionSeverity.HIGH,
                "Routine prayers, study, meditation",
                "Fire-risk machinery, construction starts, purchasing combustibles"
            )
            5 -> Quad(
                "Chor Panchak",
                CautionSeverity.MODERATE,
                "Home meditation, devotional chanting",
                "Risky journeys, lending large cash, leaving valuables unattended"
            )
            6 -> Quad(
                "Mrityu Panchak",
                CautionSeverity.HIGH,
                "Maha Mrityunjaya mantra, quiet charity, routine duties",
                "Griha Pravesh, Vivah, new business launches, major repairs"
            )
            else -> Quad(
                "Shubh Panchak",
                CautionSeverity.MILD,
                "Charity, Bhajan, charitable feasts, education",
                "Roof construction, wood cutting, south-direction journey"
            )
        }
        return PanchakWindowEntry(
            dateIso = dateIso,
            panchakType = type,
            severity = severity,
            nakshatraName = nakshatraName,
            weekdayName = weekdayName,
            spanSummary = "$nakshatraName Pada $nakshatraPada · ends $nakshatraEndIst",
            allowedActivities = allowed,
            avoidActivities = avoid
        )
    }

    private fun evaluateBhadraForDay(
        year: Int,
        monthOneBased: Int,
        day: Int,
        dateIso: String,
        tithiContext: String,
        moonRashiIndex: Int
    ): BhadraWindowEntry? {
        val baseJd0 = TraditionalCalendarMath.gregorianToJulianDay(year, monthOneBased, day)
        // Scan 00:00 IST to 23:45 IST in 15-minute intervals (96 samples)
        var firstInsideMin: Int? = null
        var lastInsideMin: Int? = null
        var sampleMoonRashi = moonRashiIndex
        for (minIst in 0 until 1440 step 15) {
            val jd = baseJd0 + (minIst - IST_OFFSET_MINUTES) / 1440.0
            val eph = TraditionalCalendarMath.computeEphemerisAtJd(jd)
            val inVishti = VISHTI_INTERVALS.any { (startDeg, endDeg) ->
                eph.elongationDeg >= startDeg && eph.elongationDeg < endDeg
            }
            if (inVishti) {
                if (firstInsideMin == null) {
                    firstInsideMin = minIst
                    sampleMoonRashi = floor(eph.moonSiderealLon / 30.0).toInt().coerceIn(0, 11)
                }
                lastInsideMin = minIst + 15
            }
        }
        if (firstInsideMin == null || lastInsideMin == null) return null

        val startLabel = formatMinutesIst(firstInsideMin)
        val endLabel = if (lastInsideMin >= 1440) {
            "23:59 IST"
        } else {
            formatMinutesIst(lastInsideMin)
        }
        val (lokaName, isPrithvi, severity, guidance) = when (sampleMoonRashi) {
            3, 4, 10, 11 -> Quad(
                "Prithvi Loka (Earth)",
                true,
                CautionSeverity.HIGH,
                "Prithvi-Loka Bhadra (Karka/Simha/Kumbha/Meena Moon): strictly avoid Vivah, Griha Pravesh, and Raksha Bandhan until Bhadra concludes."
            )
            0, 1, 2, 7 -> Quad(
                "Swarga Loka (Celestial)",
                false,
                CautionSeverity.MILD,
                "Swarga-Loka Bhadra: mild effect; good for spiritual reflection, await conclusion for major Sanskars."
            )
            else -> Quad(
                "Patala Loka (Subterranean)",
                false,
                CautionSeverity.MODERATE,
                "Patala-Loka Bhadra: moderate impact; delay auspicious ceremonies during the active Vishti Karana span."
            )
        }
        return BhadraWindowEntry(
            dateIso = dateIso,
            bhadraStartIst = startLabel,
            bhadraEndIst = endLabel,
            lokaName = lokaName,
            isPrithviLoka = isPrithvi,
            tithiContext = tithiContext,
            severity = severity,
            guidance = guidance
        )
    }

    private fun evaluateGandmoolForDay(
        dateIso: String,
        nakshatraIndex: Int,
        nakshatraPada: Int,
        nakshatraName: String,
        endTimeIst: String
    ): GandmoolWindowEntry? {
        if (nakshatraIndex !in GANDMOOL_NAKSHATRA_INDICES) return null
        val shanti = when (nakshatraIndex) {
            0 -> "Ashwini (Ketu-ruled): Pada 1 calls for 27th-day Nakshatra Shanti if childbirth occurs; favorable for medical healing."
            8 -> "Ashlesha (Budha-ruled): Observe caution in partnerships; recommended Gandmool Shanti Puja after 27 days."
            9 -> "Magha (Ketu-ruled): Ancestral Tarpan & charity blessed; perform Gandmool Shanti for newborns."
            17 -> "Jyeshtha (Budha-ruled): Avoid risky disputes; perform Havan & Nakshatra Shanti for auspicious milestones."
            18 -> "Mula (Ketu-ruled): Spiritual tapas & research strong; traditional Mula Shanti advised before major beginnings."
            else -> "Revati (Budha-ruled): Gentle completion Nakshatra; Pada 4 requires Abhijit/Revati Shanti for newborn naming."
        }
        return GandmoolWindowEntry(
            dateIso = dateIso,
            nakshatraName = nakshatraName,
            nakshatraIndex = nakshatraIndex,
            pada = nakshatraPada,
            endTimeIst = endTimeIst,
            shantiNote = shanti
        )
    }

    private fun formatMinutesIst(totalMinutes: Int): String {
        val m = totalMinutes.coerceIn(0, 1439)
        val h24 = m / 60
        val min = m % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "%02d:%02d %s".format(h12, min, amPm)
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
