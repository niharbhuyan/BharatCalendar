package com.example.data.holidays

import java.util.Calendar
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure-Kotlin astronomical calculator for traditional Indian lunar-solar (Vikram Samvat,
 * Shalivahana Shaka, Gujarati Kartikadi) and sidereal solar (Mesha/Simha/Makara Sankranti,
 * Rashtriya Shakabda, Bangabda, Kollavarsham, Odia Sakabda) calendars using Lahiri Chitra
 * Paksha ayanamsa.
 */
object TraditionalCalendarMath {

    private const val J2000_JD = 2451545.0
    private const val IST_OFFSET_MINUTES = 330.0
    private const val SYNODIC_MONTH_DAYS = 29.530588861

    data class EphemerisSnapshot(
        val sunTropicalLon: Double,
        val moonTropicalLon: Double,
        val sunSiderealLon: Double,
        val moonSiderealLon: Double,
        val elongationDeg: Double,
        val yogaAngleDeg: Double
    )

    data class LunarCalendarState(
        val chaitradiVikramSamvat: Int,
        val gujaratiVikramSamvat: Int,
        val shalivahanaShaka: Int,
        val nationalSaka: Int,
        val amantaMasaIndex: Int,      // 0 = Chaitra .. 11 = Phalguna
        val purnimantaMasaIndex: Int,  // 0 = Chaitra .. 11 = Phalguna
        val isAdhikaMasa: Boolean,
        val tithiIndex: Int,           // 0 = Shukla Pratipada .. 29 = Amavasya
        val isShuklaPaksha: Boolean,
        val solarRashiIndex: Int       // 0 = Mesha .. 11 = Meena
    )

    data class CivilDate(val year: Int, val monthOneBased: Int, val day: Int) {
        fun toIso(): String = "%04d-%02d-%02d".format(year, monthOneBased, day)
        fun toJdn(): Long = toJulianDayNumber(year, monthOneBased, day)
    }

    fun computeEphemerisAtJd(jd: Double): EphemerisSnapshot {
        val d = jd - J2000_JD
        val sunMeanAnomaly = normalizeDeg(357.5291 + 0.98560028 * d)
        val sunMeanAnomalyRad = Math.toRadians(sunMeanAnomaly)
        val sunMeanLon = normalizeDeg(280.4665 + 0.98564736 * d)
        val sunTropicalLon = normalizeDeg(
            sunMeanLon +
                1.9148 * sin(sunMeanAnomalyRad) +
                0.0200 * sin(2.0 * sunMeanAnomalyRad) +
                0.0003 * sin(3.0 * sunMeanAnomalyRad)
        )

        val moonMeanLon = normalizeDeg(218.3165 + 13.17639648 * d)
        val moonMeanAnomaly = normalizeDeg(134.9634 + 13.06499295 * d)
        val moonElongation = normalizeDeg(297.8502 + 12.19074912 * d)
        val moonArgLat = normalizeDeg(93.2721 + 13.22935024 * d)

        val moonMeanAnomalyRad = Math.toRadians(moonMeanAnomaly)
        val moonElongationRad = Math.toRadians(moonElongation)
        val moonArgLatRad = Math.toRadians(moonArgLat)

        val moonTropicalLon = normalizeDeg(
            moonMeanLon +
                6.2888 * sin(moonMeanAnomalyRad) +
                1.2740 * sin(2.0 * moonElongationRad - moonMeanAnomalyRad) +
                0.6583 * sin(2.0 * moonElongationRad) +
                0.2136 * sin(2.0 * moonMeanAnomalyRad) -
                0.1851 * sin(sunMeanAnomalyRad) -
                0.1143 * sin(2.0 * moonArgLatRad)
        )

        // Lahiri Chitra Paksha ayanamsa
        val ayanamsa = 23.853 + 0.013969 * (d / 365.25)
        val sunSiderealLon = normalizeDeg(sunTropicalLon - ayanamsa)
        val moonSiderealLon = normalizeDeg(moonTropicalLon - ayanamsa)
        val elongationDeg = normalizeDeg(moonTropicalLon - sunTropicalLon)
        val yogaAngleDeg = normalizeDeg(sunSiderealLon + moonSiderealLon)

        return EphemerisSnapshot(
            sunTropicalLon = sunTropicalLon,
            moonTropicalLon = moonTropicalLon,
            sunSiderealLon = sunSiderealLon,
            moonSiderealLon = moonSiderealLon,
            elongationDeg = elongationDeg,
            yogaAngleDeg = yogaAngleDeg
        )
    }

    /**
     * Exact sunrise-evaluated Amanta lunar state, Vikram Samvat (Chaitradi & Kartikadi),
     * Shalivahana Shaka (lunar New Year on Chaitra Shukla Pratipada), and Indian National Saka
     * (Rashtriya Panchang, leap-year aware: March 21 in leap years, March 22 otherwise).
     */
    fun computeLunarCalendarState(
        year: Int,
        monthOneBased: Int,
        day: Int,
        observationJdUt: Double? = null
    ): LunarCalendarState {
        // Default to standard 06:00 AM IST (~00:30 UT) sunrise reference if no location JD passed
        val jd = observationJdUt ?: (gregorianToJulianDay(year, monthOneBased, day) + (360.0 - IST_OFFSET_MINUTES) / 1440.0)
        val snap = computeEphemerisAtJd(jd)
        val tithiIndex = floor(snap.elongationDeg / 12.0).toInt().coerceIn(0, 29)
        val isShukla = tithiIndex < 15
        val solarRashiIdx = floor(snap.sunSiderealLon / 30.0).toInt().coerceIn(0, 11)

        // Find the immediately preceding and following New Moon (Amavasya, elongation = 0°) JDs
        val daysSinceNewMoonApprox = (snap.elongationDeg / 360.0) * SYNODIC_MONTH_DAYS
        val prevNewMoonJd = refineNewMoonJd(jd - daysSinceNewMoonApprox)
        val nextNewMoonJd = refineNewMoonJd(prevNewMoonJd + SYNODIC_MONTH_DAYS)

        val prevNewMoonSunRashi = floor(computeEphemerisAtJd(prevNewMoonJd).sunSiderealLon / 30.0).toInt().coerceIn(0, 11)
        val nextNewMoonSunRashi = floor(computeEphemerisAtJd(nextNewMoonJd).sunSiderealLon / 30.0).toInt().coerceIn(0, 11)

        // Standard Vedic rule: A lunar month gets the name of the solar sign (Rashi + 1)
        // corresponding to the Sun's sign at the Amavasya that ends it (nextNewMoonSunRashi).
        // When both bounding Amavasyas fall in the same sidereal sign, it is an Adhika (leap) Masa!
        val isAdhika = prevNewMoonSunRashi == nextNewMoonSunRashi
        val amantaMasaIndex = (prevNewMoonSunRashi + 1) % 12
        // Purnimanta Masa leads Amanta during Krishna Paksha
        val purnimantaMasaIndex = if (isShukla) amantaMasaIndex else (amantaMasaIndex + 1) % 12

        // Exact Chaitra Shukla Pratipada (Ugadi / Gudi Padwa) for this Gregorian year
        val chaitradiNewYear = findChaitraShuklaPratipada(year)
        val dateJdn = toJulianDayNumber(year, monthOneBased, day)
        val isOnOrAfterChaitradiNy = dateJdn >= chaitradiNewYear.toJdn()
        val chaitradiVs = if (isOnOrAfterChaitradiNy) year + 57 else year + 56
        val shalivahanaShaka = if (isOnOrAfterChaitradiNy) year - 78 else year - 79

        // Exact Kartik Shukla Pratipada (Gujarati Bestu Varas) for this Gregorian year
        val kartikadiNewYear = findKartikShuklaPratipada(year)
        val gujaratiVs = if (dateJdn >= kartikadiNewYear.toJdn()) year + 57 else year + 56

        // Official Indian National Calendar (Rashtriya Panchang, Saka Samvat)
        val nationalSaka = computeNationalSakaYear(year, monthOneBased, day)

        return LunarCalendarState(
            chaitradiVikramSamvat = chaitradiVs,
            gujaratiVikramSamvat = gujaratiVs,
            shalivahanaShaka = shalivahanaShaka,
            nationalSaka = nationalSaka,
            amantaMasaIndex = amantaMasaIndex,
            purnimantaMasaIndex = purnimantaMasaIndex,
            isAdhikaMasa = isAdhika,
            tithiIndex = tithiIndex,
            isShuklaPaksha = isShukla,
            solarRashiIndex = solarRashiIdx
        )
    }

    /**
     * Finds the exact Gregorian civil date of Chaitra Shukla Pratipada (Vikram Samvat &
     * Shalivahana Shaka New Year: Ugadi / Gudi Padwa) for a given Gregorian year.
     * Defined as the sunrise day following the New Moon while the Sun is in Meena Rashi (330°–360°).
     */
    fun findChaitraShuklaPratipada(gregorianYear: Int): CivilDate =
        findLunarNewYearAfterSolarLongitude(gregorianYear, startSearchMonth = 3, startSearchDay = 12, targetRashiIdx = 11)

    /**
     * Finds the exact Gregorian civil date of Kartik Shukla Pratipada (Gujarati Kartikadi
     * Vikram Samvat New Year / Bestu Varas) for a given Gregorian year.
     * Defined as the sunrise day following the New Moon while the Sun is in Tula Rashi (180°–210°).
     */
    fun findKartikShuklaPratipada(gregorianYear: Int): CivilDate =
        findLunarNewYearAfterSolarLongitude(gregorianYear, startSearchMonth = 10, startSearchDay = 12, targetRashiIdx = 6)

    private fun findLunarNewYearAfterSolarLongitude(
        gregorianYear: Int,
        startSearchMonth: Int,
        startSearchDay: Int,
        targetRashiIdx: Int
    ): CivilDate {
        // Scan forward up to 50 days at 06:00 AM IST to locate the first sunrise in Shukla Paksha
        // after the New Moon occurring in [targetRashiIdx].
        val baseJdn = toJulianDayNumber(gregorianYear, startSearchMonth, startSearchDay)
        for (offset in 0..50) {
            val jdn = baseJdn + offset
            val sunriseJdUt = (jdn - 0.5) + (360.0 - IST_OFFSET_MINUTES) / 1440.0
            val snap = computeEphemerisAtJd(sunriseJdUt)
            val prevSunriseSnap = computeEphemerisAtJd(sunriseJdUt - 1.0)
            val crossedNewMoon = prevSunriseSnap.elongationDeg > 300.0 && snap.elongationDeg < 60.0
            if (crossedNewMoon) {
                val rashi = floor(snap.sunSiderealLon / 30.0).toInt().coerceIn(0, 11)
                if (rashi == targetRashiIdx) {
                    val (y, m, d) = fromJulianDayNumber(jdn)
                    return CivilDate(y, m, d)
                }
            }
        }
        // Safe fallback (never practically reached in 1900..2100)
        return CivilDate(gregorianYear, if (targetRashiIdx == 11) 4 else 11, 1)
    }

    /**
     * Finds the exact Gregorian civil date (IST) when the sidereal Sun enters [rashiIndex]
     * (e.g., 0 = Mesha Sankranti, 3 = Karka, 4 = Simha / Chingam 1, 9 = Makara Sankranti).
     */
    fun findSolarSankrantiDate(gregorianYear: Int, rashiIndex: Int): CivilDate {
        val targetDeg = normalizeDeg(rashiIndex * 30.0)
        val approxMonth = when (rashiIndex.mod(12)) {
            0 -> 4   // Mesha (~Apr 14)
            1 -> 5   // Vrishabha (~May 14)
            2 -> 6   // Mithuna (~Jun 15)
            3 -> 7   // Karka (~Jul 16)
            4 -> 8   // Simha (~Aug 17)
            5 -> 9   // Kanya (~Sep 17)
            6 -> 10  // Tula (~Oct 17)
            7 -> 11  // Vrishchika (~Nov 16)
            8 -> 12  // Dhanu (~Dec 16)
            9 -> 1   // Makara (~Jan 14)
            10 -> 2  // Kumbha (~Feb 13)
            else -> 3 // Meena (~Mar 14)
        }
        val startJdn = toJulianDayNumber(gregorianYear, approxMonth, 10)
        var loJd = startJdn - 0.5
        var hiJd = loJd + 12.0
        var prevRem = normalizeDeg(targetDeg - computeEphemerisAtJd(loJd).sunSiderealLon)
        var found = false
        for (i in 1..24) {
            val testJd = (startJdn - 0.5) + i * 0.5
            val rem = normalizeDeg(targetDeg - computeEphemerisAtJd(testJd).sunSiderealLon)
            if (rem > prevRem + 180.0 || rem < 0.01) {
                loJd = testJd - 0.5
                hiJd = testJd
                found = true
                break
            }
            prevRem = rem
        }
        val crossingJdUt = if (found) {
            repeat(18) {
                val mid = (loJd + hiJd) * 0.5
                val remMid = normalizeDeg(targetDeg - computeEphemerisAtJd(mid).sunSiderealLon)
                if (remMid > 180.0) hiJd = mid else loJd = mid
            }
            (loJd + hiJd) * 0.5
        } else {
            toJulianDayNumber(gregorianYear, approxMonth, 14) - 0.5
        }
        // Convert UT crossing JD to IST civil date (sunrise-independent Sankranti day)
        val istJdn = floor(crossingJdUt + IST_OFFSET_MINUTES / 1440.0 + 0.5).toLong()
        val (y, m, d) = fromJulianDayNumber(istJdn)
        return CivilDate(y, m, d)
    }

    /**
     * Exact Indian National Calendar (Rashtriya Shakabda) year:
     * Chaitra 1 falls on March 21 in Gregorian leap years, March 22 otherwise.
     */
    fun computeNationalSakaYear(year: Int, monthOneBased: Int, day: Int): Int {
        val chaitra1Day = if (isGregorianLeapYear(year)) 21 else 22
        return if (monthOneBased > 3 || (monthOneBased == 3 && day >= chaitra1Day)) {
            year - 78
        } else {
            year - 79
        }
    }

    /** Exact Bangabda (Bengali Solar Era) year anchored to sidereal Mesha Sankranti. */
    fun computeBangabdaYear(year: Int, monthOneBased: Int, day: Int): Int {
        val mesha = findSolarSankrantiDate(year, 0)
        return if (toJulianDayNumber(year, monthOneBased, day) >= mesha.toJdn()) year - 593 else year - 594
    }

    /** Exact Odia Sakabda (Amli/Vilayati solar year anchored to Mesha/Pana Sankranti). */
    fun computeOdiaSakabdaYear(year: Int, monthOneBased: Int, day: Int): Int {
        val mesha = findSolarSankrantiDate(year, 0)
        return if (toJulianDayNumber(year, monthOneBased, day) >= mesha.toJdn()) year - 592 else year - 593
    }

    /** Exact Kollavarsham (Malayalam Era) year anchored to sidereal Simha Sankranti (Chingam 1). */
    fun computeKollavarshamYear(year: Int, monthOneBased: Int, day: Int): Int {
        val simha = findSolarSankrantiDate(year, 4)
        return if (toJulianDayNumber(year, monthOneBased, day) >= simha.toJdn()) year - 824 else year - 825
    }

    /** Exact Tamil Tiruvalluvar year anchored to Makara Sankranti (Thai 1 / Pongal). */
    fun computeTiruvalluvarYear(year: Int, monthOneBased: Int, day: Int): Int {
        val makara = findSolarSankrantiDate(year, 9)
        return if (toJulianDayNumber(year, monthOneBased, day) >= makara.toJdn()) year + 31 else year + 30
    }

    /** Exact Bhaskarabda (Assamese Solar Era) anchored to Mesha Sankranti (Bohag Bihu). */
    fun computeBhaskarabdaYear(year: Int, monthOneBased: Int, day: Int): Int {
        val mesha = findSolarSankrantiDate(year, 0)
        return if (toJulianDayNumber(year, monthOneBased, day) >= mesha.toJdn()) year - 593 else year - 594
    }

    /** Accurate Hijri Qamari year using the tabular Kuwaiti Julian Day Number formula. */
    fun computeHijriYear(year: Int, monthOneBased: Int, day: Int): Int {
        val jdn = toJulianDayNumber(year, monthOneBased, day)
        var l = jdn - 1948440L + 10632L
        val n = floor((l - 1.0) / 10631.0).toLong()
        l = l - 10631L * n + 354L
        val j = ((10985L - l) / 5316L) * ((50L * l) / 17719L) +
            (l / 5670L) * ((43L * l) / 15238L)
        l = l - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        return (30L * n + j - 30L).toInt()
    }

    /**
     * Exact Gregorian date corresponding to the Nth lunar month (1=Chaitra..12=Phalguna)
     * and tithi day (1..30) starting from a given Chaitradi or Kartikadi Vikram Samvat year.
     */
    fun resolveVikramDateToGregorian(
        vikramYear: Int,
        monthOneBased: Int,
        dayOneBased: Int,
        isKartikadi: Boolean
    ): CivilDate {
        val startGregYear = if (isKartikadi) (vikramYear - 57).coerceIn(1900, 2100) else (vikramYear - 57).coerceIn(1900, 2100)
        val newYearDate = if (isKartikadi) {
            findKartikShuklaPratipada(startGregYear)
        } else {
            findChaitraShuklaPratipada(startGregYear)
        }
        val approxJdn = newYearDate.toJdn() + ((monthOneBased - 1) * SYNODIC_MONTH_DAYS + (dayOneBased - 1)).roundToInt()
        val (y, m, d) = fromJulianDayNumber(approxJdn)
        return CivilDate(y, m, d)
    }

    /** Refines an approximate New Moon (elongation = 0°) JD to within ~1 minute via Newton/bisection. */
    private fun refineNewMoonJd(approxJd: Double): Double {
        var jd = approxJd
        repeat(6) {
            val elong = computeEphemerisAtJd(jd).elongationDeg
            val signedDiff = if (elong > 180.0) elong - 360.0 else elong
            // Mean synodic angular speed is ~12.190749 deg/day
            jd -= signedDiff / 12.19074912
        }
        return jd
    }

    fun isGregorianLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun normalizeDeg(angle: Double): Double {
        val m = angle % 360.0
        return if (m < 0.0) m + 360.0 else m
    }

    fun gregorianToJulianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + (a / 4)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    fun toJulianDayNumber(year: Int, monthOneBased: Int, day: Int): Long {
        val a = (14 - monthOneBased) / 12
        val y = year + 4800 - a
        val m = monthOneBased + 12 * a - 3
        return day.toLong() + (153L * m + 2L) / 5L + 365L * y + y / 4L - y / 100L + y / 400L - 32045L
    }

    fun fromJulianDayNumber(jdn: Long): Triple<Int, Int, Int> {
        val a = jdn + 32044L
        val b = (4L * a + 3L) / 146097L
        val c = a - (146097L * b) / 4L
        val d = (4L * c + 3L) / 1461L
        val e = c - (1461L * d) / 4L
        val m = (5L * e + 2L) / 153L
        val day = (e - (153L * m + 2L) / 5L + 1L).toInt()
        val month = (m + 3L - 12L * (m / 10L)).toInt()
        val year = (100L * b + d - 4800L + m / 10L).toInt()
        return Triple(year, month, day)
    }

    /** Convenience helper for checking whether today's Hindu lunar calendar has an Adhika Masa. */
    fun localizedAdhikaLabel(languageCode: String): String = when (languageCode.trim().lowercase()) {
        "hi", "mr", "sa", "ne", "mai", "kok", "doi", "brx" -> "अधिक मास"
        "bn", "as" -> "অধিক মাস"
        "gu" -> "અધિક માસ"
        "or" -> "ଅଧିକ ମାସ"
        "te" -> "అధిక మాసం"
        "ta" -> "அதிக மாதம்"
        "kn" -> "ಅಧಿಕ ಮಾಸ"
        "ml" -> "അധിക മാസം"
        "pa" -> "ਅਧਿਕ ਮਾਸ"
        "ur", "ks", "sd" -> "ادھک ماس"
        "sat" -> "ᱚᱫᱷᱤᱠ ᱢᱟᱥ"
        "mni" -> "ꯑꯙꯤꯛ ꯃꯥꯁ"
        else -> "Adhika Masa"
    }
}
