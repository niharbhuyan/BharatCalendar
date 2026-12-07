package com.example.data.holidays

import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.localization.IndianLanguage
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class PanchangInfo(
    val dateIso: String,
    val locationLabel: String,
    val latitude: Double,
    val longitude: Double,
    val isGpsLocation: Boolean,
    val tithiName: String,
    val tithiNumber: Int,
    val pakshaName: String,
    val hinduMasaName: String,
    val nakshatraName: String,
    val yogaName: String,
    val karanaName: String,
    val sunriseTime: String,
    val sunsetTime: String,
    val vikramSamvat: Int,
    val sakaSamvat: Int,
    val abhijitMuhurat: String,
    val rahuKaal: String,
    val regionalEraLabel: String = "",
    val regionalEraYear: Int = 0,
    val nakshatraIndex: Int = 0,
    val moonRashiIndex: Int = 0
)

/**
 * Location- and date-aware Hindu lunar-solar Panchang engine computing Tithi, Paksha, Masa,
 * Nakshatra, Nitya Yoga, Karana, Sunrise, Sunset, Abhijit Muhurat, and Rahu Kaal at local sunrise
 * for the active Indian state or GPS coordinates across all supported Indian scripts.
 */
object PanchangEngine {
    private const val J2000_JD = 2451545.0
    private const val IST_OFFSET_MINUTES = 330.0 // UTC+05:30

    fun computeForDate(
        year: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage,
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null,
        isGpsLocation: Boolean = false
    ): PanchangInfo {
        val activeLat = (latitude ?: state.centerLat).coerceIn(-66.0, 66.0)
        val activeLon = longitude ?: state.centerLon
        val resolvedLabel = locationLabel?.takeIf { it.isNotBlank() } ?: state.displayName

        val (sunriseMin, sunsetMin) = computeSunriseSunsetIstMinutes(
            year = year,
            month = monthOneBased,
            day = day,
            latitudeDeg = activeLat,
            longitudeDeg = activeLon
        )

        val dayMidpointMin = (sunriseMin + sunsetMin) / 2.0
        val daytimeDuration = (sunsetMin - sunriseMin).coerceAtLeast(360.0)
        val muhuratHalfSpan = (daytimeDuration / 15.0) / 2.0
        val abhijitStart = (dayMidpointMin - muhuratHalfSpan).roundToInt()
        val abhijitEnd = (dayMidpointMin + muhuratHalfSpan).roundToInt()

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        // Rahu Kaal occupies 1/8th segment of local daytime from sunrise to sunset
        val rahuSegmentIndex = when (dow) {
            Calendar.MONDAY -> 1
            Calendar.SATURDAY -> 2
            Calendar.FRIDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.TUESDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 4
        }
        val segmentMinutes = daytimeDuration / 8.0
        val rahuStart = (sunriseMin + rahuSegmentIndex * segmentMinutes).roundToInt()
        val rahuEnd = (sunriseMin + (rahuSegmentIndex + 1) * segmentMinutes).roundToInt()

        // Anchor lunar-solar calculations to local sunrise in UTC Julian Days
        val utcFractionOfDay = (sunriseMin - IST_OFFSET_MINUTES) / 1440.0
        val jdSunrise = gregorianToJulianDay(year, monthOneBased, day) + utcFractionOfDay
        val d = jdSunrise - J2000_JD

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

        // Lahiri Chitra Paksha Ayanamsa (~23.85° at J2000, precessing ~50.29"/year)
        val ayanamsa = 23.853 + 0.013969 * (d / 365.25)
        val sunSiderealLon = normalizeDeg(sunTropicalLon - ayanamsa)
        val moonSiderealLon = normalizeDeg(moonTropicalLon - ayanamsa)

        val elongationDeg = normalizeDeg(moonTropicalLon - sunTropicalLon)
        val tithiIndex = floor(elongationDeg / 12.0).toInt().coerceIn(0, 29)
        val isShukla = tithiIndex < 15

        val nakshatraSpan = 360.0 / 27.0
        val nakshatraIndex = floor(moonSiderealLon / nakshatraSpan).toInt().coerceIn(0, 26)

        val yogaAngle = normalizeDeg(sunSiderealLon + moonSiderealLon)
        val yogaIndex = floor(yogaAngle / nakshatraSpan).toInt().coerceIn(0, 26)

        val halfTithiIndex = floor(elongationDeg / 6.0).toInt().coerceIn(0, 59)

        // Hindu lunar-solar month derived from Sun's sidereal zodiac sign (Mesha = Chaitra/Vaishakha boundary)
        val hinduMonthIdx = floor(sunSiderealLon / 30.0).toInt().coerceIn(0, 11)
        val masaName = language.hinduMonths.getOrElse(hinduMonthIdx) {
            IndianLanguage.DEFAULT_HINDU_MONTHS[hinduMonthIdx]
        }

        val langCode = language.code.lowercase()
        val tithiName = PanchangLocalization.tithiName(langCode, tithiIndex)
        val pakshaName = PanchangLocalization.pakshaName(langCode, isShukla)
        val nakshatraName = PanchangLocalization.nakshatraName(langCode, nakshatraIndex)
        val yogaName = PanchangLocalization.yogaName(langCode, yogaIndex)
        val karanaName = PanchangLocalization.karanaName(langCode, halfTithiIndex)

        val vikramSamvat = if (monthOneBased >= 4) year + 57 else year + 56
        val sakaSamvat = if (monthOneBased > 3 || (monthOneBased == 3 && day >= 22)) year - 78 else year - 79
        val profile = RegionalPanjikaCatalog.forLanguage(langCode)

        return PanchangInfo(
            dateIso = "%04d-%02d-%02d".format(year, monthOneBased, day),
            locationLabel = resolvedLabel,
            latitude = activeLat,
            longitude = activeLon,
            isGpsLocation = isGpsLocation,
            tithiName = tithiName,
            tithiNumber = (tithiIndex % 15) + 1,
            pakshaName = pakshaName,
            hinduMasaName = masaName,
            nakshatraName = nakshatraName,
            yogaName = yogaName,
            karanaName = karanaName,
            sunriseTime = formatIstMinutes(sunriseMin.roundToInt()),
            sunsetTime = formatIstMinutes(sunsetMin.roundToInt()),
            vikramSamvat = vikramSamvat,
            sakaSamvat = sakaSamvat,
            abhijitMuhurat = "${formatIstMinutes(abhijitStart)} – ${formatIstMinutes(abhijitEnd)}",
            rahuKaal = "${formatIstMinutes(rahuStart)} – ${formatIstMinutes(rahuEnd)}",
            regionalEraLabel = profile.nativeEraName,
            regionalEraYear = profile.eraYearForDate(year, monthOneBased, day),
            nakshatraIndex = nakshatraIndex,
            moonRashiIndex = floor(moonSiderealLon / 30.0).toInt().coerceIn(0, 11)
        )
    }

    /**
     * NOAA solar calculation returning (sunriseMinutesIst, sunsetMinutesIst) since midnight IST.
     */
    private fun computeSunriseSunsetIstMinutes(
        year: Int,
        month: Int,
        day: Int,
        latitudeDeg: Double,
        longitudeDeg: Double
    ): Pair<Double, Double> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val daysInYear = if (cal.getActualMaximum(Calendar.DAY_OF_YEAR) > 365) 366.0 else 365.0
        val gamma = (2.0 * PI / daysInYear) * (dayOfYear - 1)

        val eqTime = 229.18 * (
            0.000075 +
                0.001868 * cos(gamma) -
                0.032077 * sin(gamma) -
                0.014615 * cos(2.0 * gamma) -
                0.040849 * sin(2.0 * gamma)
            )
        val decl = 0.006918 -
            0.399912 * cos(gamma) +
            0.070257 * sin(gamma) -
            0.006758 * cos(2.0 * gamma) +
            0.000907 * sin(2.0 * gamma) -
            0.002697 * cos(3.0 * gamma) +
            0.001480 * sin(3.0 * gamma)

        val latRad = Math.toRadians(latitudeDeg)
        val zenithRad = Math.toRadians(90.833)
        val cosHa = (
            (cos(zenithRad) / (cos(latRad) * cos(decl))) -
                tan(latRad) * tan(decl)
            ).coerceIn(-0.999, 0.999)
        val haDeg = Math.toDegrees(acos(cosHa))

        val solarNoonIst = 720.0 - 4.0 * longitudeDeg - eqTime + IST_OFFSET_MINUTES
        val sunriseIst = solarNoonIst - 4.0 * haDeg
        val sunsetIst = solarNoonIst + 4.0 * haDeg
        return sunriseIst to sunsetIst
    }

    private fun formatIstMinutes(totalMinutes: Int): String {
        val wrapped = ((totalMinutes % 1440) + 1440) % 1440
        val hour24 = wrapped / 60
        val minute = wrapped % 60
        val amPm = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return "%02d:%02d %s".format(hour12, minute, amPm)
    }

    private fun normalizeDeg(angle: Double): Double {
        val m = angle % 360.0
        return if (m < 0) m + 360.0 else m
    }

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Double {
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
}
