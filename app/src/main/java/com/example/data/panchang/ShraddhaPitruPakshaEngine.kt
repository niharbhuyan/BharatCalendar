package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangLocalization
import com.example.localization.IndianLanguage
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class ShraddhaTithiDay(
    val id: String,
    val tithiIndexZeroBased: Int, // 14 (Bhadrapada Purnima) or 15..29 (Krishna 1..Amavasya)
    val tithiName: String,
    val pakshaLabel: String,
    val dateIso: String,
    val year: Int,
    val monthOneBased: Int,
    val day: Int,
    val daysUntil: Int,
    val nakshatraName: String,
    val aparahnaWindowIst: String,
    val specialObservanceTitle: String,
    val eligibilityNote: String
)

data class TarpanVidhiStep(
    val id: String,
    val order: Int,
    val title: String,
    val mantraOrSankalp: String,
    val itemsNeeded: String
)

data class PitruPakshaYearlySchedule(
    val year: Int,
    val startDateIso: String,
    val endDateIso: String,
    val daysUntilStart: Int,
    val isCurrentlyActive: Boolean,
    val mahalayaDays: List<ShraddhaTithiDay>,
    val nextMonthlyAmavasyaDateIso: String,
    val nextMonthlyAmavasyaDaysUntil: Int
)

/**
 * Astronomical Pitru Paksha (Mahalaya 16-day Shraddha) & Pitru Tarpan Vidhi planner.
 * Computes dates via Aparahna Vyapti rule (noon-to-sunset 3/5th to 4/5th span) using
 * PanchangEngine and coordinates cleanly with LunarAnniversaryEngine & .ics export.
 */
object ShraddhaPitruPakshaEngine {

    val TARPAN_VIDHI_STEPS: List<TarpanVidhiStep> = listOf(
        TarpanVidhiStep(
            id = "tarpan_1_snana_sankalp",
            order = 1,
            title = "Snana, Tilak & Dakshinabhimukha Asana",
            mantraOrSankalp = "Face South on a clean Kusha mat wearing white dhoti/vastra and sacred Pavitra ring of Darbha grass.",
            itemsNeeded = "Kusha grass ring (Pavitra), clean copper lota"
        ),
        TarpanVidhiStep(
            id = "tarpan_2_deva_rishi",
            order = 2,
            title = "Deva & Rishi Tarpan",
            mantraOrSankalp = "Offer pure water with Akshata (unbroken rice) through fingertips facing East (Deva) and North (Rishi).",
            itemsNeeded = "Akshata rice, pure Ganga/clean water"
        ),
        TarpanVidhiStep(
            id = "tarpan_3_pitru_tarpan",
            order = 3,
            title = "Pitru Tarpan with Black Sesame",
            mantraOrSankalp = "Change Yajnopavita to Apasavya (right shoulder), add black sesame (Kala Til) and offer water over the thumb Pitru Tirtha.",
            itemsNeeded = "Black sesame seeds (Til), barley (Jau)"
        ),
        TarpanVidhiStep(
            id = "tarpan_4_pind_daan",
            order = 4,
            title = "Pind Daan Offering (Aparahna Kaal)",
            mantraOrSankalp = "Prepare cooked rice/barley balls mixed with ghee, honey & sesame on Kusha blades during Aparahna.",
            itemsNeeded = "Cooked rice/barley flour, ghee, honey, Kusha grass"
        ),
        TarpanVidhiStep(
            id = "tarpan_5_panchabali",
            order = 5,
            title = "Panchabali (Go, Shwana, Kaka, Devadi)",
            mantraOrSankalp = "Set aside five sacred food portions for Cow, Dog, Crow (Vayasa Bali), Ants, and Guests.",
            itemsNeeded = "Cooked Sattvic Sattvika Prasad on leaf plates"
        ),
        TarpanVidhiStep(
            id = "tarpan_6_bhojan_dakshina",
            order = 6,
            title = "Brahmin / Seeker Bhojan & Anna Daan",
            mantraOrSankalp = "Serve Sattvic meal respectfully with kheer/puri and offer Dakshina, vastra, or food grains to the needy.",
            itemsNeeded = "Sattvic bhojan, Dakshina"
        ),
        TarpanVidhiStep(
            id = "tarpan_7_kshama_prarthana",
            order = 7,
            title = "Pitru Gayatri & Kshama Prarthana",
            mantraOrSankalp = "Chant 'Om Pitribhyah Namah', seek ancestral blessings for family harmony, and conclude with Arghya.",
            itemsNeeded = "Lit ghee diya, incense"
        )
    )

    fun computeScheduleForYear(
        targetYear: Int,
        referenceYear: Int,
        referenceMonthOneBased: Int,
        referenceDay: Int,
        language: IndianLanguage,
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null
    ): PitruPakshaYearlySchedule {
        val refCal = Calendar.getInstance().apply {
            set(referenceYear, referenceMonthOneBased - 1, referenceDay, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val refMillis = refCal.timeInMillis

        // Scan Aug 25 .. Oct 25 of targetYear at Aparahna (~14:00 IST = 840 min) to locate
        // Bhadrapada Shukla Purnima + Ashwin Krishna Pratipada..Amavasya (Amanta Bhadrapada Krishna)
        val probe = Calendar.getInstance().apply {
            set(targetYear, Calendar.AUGUST, 25, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val mahalayaMap = LinkedHashMap<Int, ShraddhaTithiDay>()
        val targetTithiOrder = listOf(14) + (15..29).toList()

        for (offset in 0..65) {
            val y = probe.get(Calendar.YEAR)
            val m = probe.get(Calendar.MONTH) + 1
            val d = probe.get(Calendar.DAY_OF_MONTH)

            // Check sunrise Masa first, then evaluate Tithi at Aparahna (approx 13:45 IST = 825m)
            val sunrisePanchang = PanchangEngine.computeForDate(
                year = y,
                monthOneBased = m,
                day = d,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude
            )
            val aparahnaMin = computeAparahnaMidpointMinutes(sunrisePanchang.sunriseTime, sunrisePanchang.sunsetTime)
            val aparahnaPanchang = PanchangEngine.computeForDate(
                year = y,
                monthOneBased = m,
                day = d,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude,
                observationMinuteIst = aparahnaMin
            )

            // Bhadrapada/Ashwin window (Sep..Oct): Bhadrapada Purnima (tithiIndex 14) starts Shraddha Paksha,
            // followed by Krishna 1..Amavasya (tithiIndex 15..29) before Ashwin Shukla (Navratri).
            val amantaIdx = com.example.data.holidays.TraditionalCalendarMath.computeLunarCalendarState(
                y, m, d
            ).amantaMasaIndex
            // In Amanta system, Bhadrapada = index 5 (Chaitra=0..Bhadrapada=5).
            // Thus Bhadrapada Purnima (14) and Bhadrapada Krishna 1..15 (15..29) belong to Pitru Paksha!
            if (amantaIdx == 5 && aparahnaPanchang.tithiIndex in targetTithiOrder &&
                !mahalayaMap.containsKey(aparahnaPanchang.tithiIndex)
            ) {
                val dayCal = Calendar.getInstance().apply {
                    set(y, m - 1, d, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val daysUntil = TimeUnit.MILLISECONDS.toDays(dayCal.timeInMillis - refMillis).toInt()
                val aparahnaStart = formatIstMinutes(aparahnaMin - 48)
                val aparahnaEnd = formatIstMinutes(aparahnaMin + 48)
                val (specialTitle, note) = describeMahalayaTithi(aparahnaPanchang.tithiIndex)

                mahalayaMap[aparahnaPanchang.tithiIndex] = ShraddhaTithiDay(
                    id = "pitru_${targetYear}_${aparahnaPanchang.tithiIndex}",
                    tithiIndexZeroBased = aparahnaPanchang.tithiIndex,
                    tithiName = aparahnaPanchang.tithiName,
                    pakshaLabel = aparahnaPanchang.pakshaName,
                    dateIso = aparahnaPanchang.dateIso,
                    year = y,
                    monthOneBased = m,
                    day = d,
                    daysUntil = daysUntil,
                    nakshatraName = aparahnaPanchang.nakshatraName,
                    aparahnaWindowIst = "$aparahnaStart – $aparahnaEnd",
                    specialObservanceTitle = specialTitle,
                    eligibilityNote = note
                )
            }
            probe.add(Calendar.DAY_OF_MONTH, 1)
        }

        val sortedMahalaya = mahalayaMap.values.sortedBy { it.dateIso }
        val startDay = sortedMahalaya.firstOrNull()
        val endDay = sortedMahalaya.lastOrNull()
        val todayIso = "%04d-%02d-%02d".format(referenceYear, referenceMonthOneBased, referenceDay)
        val isActiveNow = startDay != null && endDay != null && todayIso >= startDay.dateIso && todayIso <= endDay.dateIso

        // Find next monthly Amavasya from reference date
        var nextAmavasyaIso = todayIso
        var nextAmavasyaDays = 0
        val amaProbe = refCal.clone() as Calendar
        for (i in 0..32) {
            val ay = amaProbe.get(Calendar.YEAR)
            val am = amaProbe.get(Calendar.MONTH) + 1
            val ad = amaProbe.get(Calendar.DAY_OF_MONTH)
            val ap = PanchangEngine.computeForDate(ay, am, ad, language, state, latitude, longitude)
            if (ap.tithiIndex == 29) {
                nextAmavasyaIso = ap.dateIso
                nextAmavasyaDays = i
                break
            }
            amaProbe.add(Calendar.DAY_OF_MONTH, 1)
        }

        return PitruPakshaYearlySchedule(
            year = targetYear,
            startDateIso = startDay?.dateIso ?: "$targetYear-09-15",
            endDateIso = endDay?.dateIso ?: "$targetYear-09-30",
            daysUntilStart = startDay?.daysUntil ?: 0,
            isCurrentlyActive = isActiveNow,
            mahalayaDays = sortedMahalaya,
            nextMonthlyAmavasyaDateIso = nextAmavasyaIso,
            nextMonthlyAmavasyaDaysUntil = nextAmavasyaDays
        )
    }

    fun buildPitruPakshaIcs(schedule: PitruPakshaYearlySchedule): String {
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCALENDAR")
        sb.appendLine("VERSION:2.0")
        sb.appendLine("PRODID:-//Bharat Calendar//Pitru Paksha Planner//EN")
        schedule.mahalayaDays.forEach { day ->
            val compactDate = day.dateIso.replace("-", "")
            sb.appendLine("BEGIN:VEVENT")
            sb.appendLine("UID:${day.id}@bharatcalendar.app")
            sb.appendLine("DTSTART;VALUE=DATE:$compactDate")
            sb.appendLine("SUMMARY:${day.specialObservanceTitle} (${day.tithiName})")
            sb.appendLine("DESCRIPTION:Aparahna Shraddha Kaal: ${day.aparahnaWindowIst} | ${day.eligibilityNote}")
            sb.appendLine("END:VEVENT")
        }
        sb.appendLine("END:VCALENDAR")
        return sb.toString()
    }

    private fun describeMahalayaTithi(tithiIndex: Int): Pair<String, String> = when (tithiIndex) {
        14 -> "Purnima Shraddha (Pratipada Eve)" to "For ancestors who departed on any Shukla or Krishna Purnima."
        15 -> "Pratipada Shraddha (Day 1)" to "Opening day of Pitru Paksha; Maternal grandparent Shraddha & Pratipada Tithi ancestors."
        16 -> "Dwitiya Shraddha" to "For departed ancestors on Dwitiya Tithi."
        17 -> "Tritiya Shraddha" to "For departed ancestors on Tritiya Tithi."
        18 -> "Chaturthi & Bharani Shraddha" to "Chaturthi Shraddha + Mahabharni offering for those departed within the year."
        19 -> "Panchami Shraddha (Kunwara Panchami)" to "For unmarried departed souls and Panchami Tithi ancestors."
        20 -> "Shashthi Shraddha" to "For departed ancestors on Shashthi Tithi."
        21 -> "Saptami Shraddha" to "For departed ancestors on Saptami Tithi."
        22 -> "Ashtami Shraddha" to "For departed ancestors on Ashtami Tithi."
        23 -> "Matru Navami (Avidhava Navami)" to "Dedicated to departed mothers, grandmothers, and married women."
        24 -> "Dashami Shraddha" to "For departed ancestors on Dashami Tithi."
        25 -> "Ekadashi Shraddha (Indira Ekadashi)" to "Also observed as Indira Ekadashi vrat + Sanyasi/Ekadashi Shraddha."
        26 -> "Dwadashi / Sanyasi Shraddha" to "Reserved for Sanyasis, Yatis, ascetics, and Dwadashi Tithi ancestors."
        27 -> "Trayodashi & Magha Shraddha" to "For children & ancestors on Trayodashi or Magha Nakshatra."
        28 -> "Chaturdashi (Shastrahata) Shraddha" to "For those who met sudden or accidental departure."
        else -> "Sarva Pitru Amavasya (Mahalaya)" to "Concluding Amavasya for all known and unknown Pitris across generations."
    }

    private fun computeAparahnaMidpointMinutes(sunriseLabel: String, sunsetLabel: String): Int {
        val sr = parseTimeMinutes(sunriseLabel) ?: (6 * 60 + 5)
        val ss = parseTimeMinutes(sunsetLabel) ?: (18 * 60 + 15)
        val dayLen = (ss - sr).coerceAtLeast(540)
        // Aparahna is the 4th fifth of daytime (60%..80% of day, midpoint 70%)
        return (sr + dayLen * 0.70).roundToInt()
    }

    private fun parseTimeMinutes(label: String): Int? {
        val match = Regex("(\\d{1,2}):(\\d{2})\\s*(AM|PM)?", RegexOption.IGNORE_CASE).find(label) ?: return null
        val hRaw = match.groupValues[1].toIntOrNull() ?: return null
        val min = match.groupValues[2].toIntOrNull() ?: return null
        val meridiem = match.groupValues[3].uppercase()
        val h24 = when {
            meridiem == "PM" && hRaw < 12 -> hRaw + 12
            meridiem == "AM" && hRaw == 12 -> 0
            else -> hRaw
        }
        return h24 * 60 + min
    }

    private fun formatIstMinutes(totalMinutes: Int): String {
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
}
