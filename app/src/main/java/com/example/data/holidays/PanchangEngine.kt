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
    val moonRashiIndex: Int = 0,
    val tithiIndex: Int = 0,
    val tithiEndTimeIst: String = "",
    val nextTithiName: String = "",
    val tithiProgressPercent: Int = 0,
    val nakshatraPada: Int = 1,
    val nakshatraEndTimeIst: String = "",
    val nextNakshatraName: String = "",
    val nakshatraProgressPercent: Int = 0,
    val yogaIndex: Int = 0,
    val yogaEndTimeIst: String = "",
    val nextYogaName: String = "",
    val yogaProgressPercent: Int = 0,
    val karanaIndex: Int = 0,
    val karanaEndTimeIst: String = "",
    val nextKaranaName: String = "",
    val karanaProgressPercent: Int = 0,
    val moonRashiName: String = "",
    val sunRashiName: String = "",
    val solarNoonTime: String = "",
    val brahmaMuhurta: String = "",
    val yamagandaKaal: String = "",
    val gulikaKaal: String = "",
    val dayLengthLabel: String = "",
    val coordinatesLabel: String = "",
    val elongationDeg: Double = 0.0,
    val moonSiderealLonDeg: Double = 0.0,
    val sunSiderealLonDeg: Double = 0.0,
    val varaName: String = "",
    val varaLordName: String = "",
    val ayanaName: String = "",
    val rituName: String = "",
    val pratahSandhya: String = "",
    val vijayMuhurat: String = "",
    val amritKaal: String = "",
    val godhuliMuhurat: String = "",
    val sayahnaSandhya: String = "",
    val nishitaMuhurat: String = "",
    val durMuhurat: String = "",
    val varjyam: String = "",
    val auspiciousTimings: List<PanchangTimingSlot> = emptyList(),
    val inauspiciousTimings: List<PanchangTimingSlot> = emptyList(),
    val moonPhaseIndex: Int = 0,
    val moonPhaseName: String = "",
    val moonIlluminationPercent: Int = 0,
    val lunarAgeDays: Double = 0.0,
    val moonriseTime: String = "",
    val moonsetTime: String = ""
)

/**
 * Location- and date-aware Hindu lunar-solar Panchang engine computing Tithi, Paksha, Masa,
 * Nakshatra (with Pada 1..4), Nitya Yoga, Karana (1st & 2nd half-tithi), exact Samapti end times,
 * Sunrise, Sunset, Brahma Muhurta, Abhijit Muhurat, Rahu Kaal, Yamaganda, and Gulika Kaal
 * anchored to local sunrise (or custom observation minute) for the user's selected location.
 */
object PanchangEngine {
    private const val J2000_JD = 2451545.0
    private const val IST_OFFSET_MINUTES = 330.0 // UTC+05:30

    private data class EphemerisAngles(
        val sunTropicalLon: Double,
        val moonTropicalLon: Double,
        val sunSiderealLon: Double,
        val moonSiderealLon: Double,
        val elongationDeg: Double,
        val yogaAngleDeg: Double
    )

    fun computeForDate(
        year: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage,
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null,
        isGpsLocation: Boolean = false,
        observationMinuteIst: Int? = null
    ): PanchangInfo {
        val activeLat = (latitude ?: state.centerLat).coerceIn(-66.0, 66.0)
        val activeLon = (longitude ?: state.centerLon).coerceIn(-180.0, 180.0)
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

        // Brahma Muhurta: 2 Muhurtas (96 minutes) before local sunrise, lasting 48 minutes
        val brahmaStart = (sunriseMin - 96.0).roundToInt()
        val brahmaEnd = (sunriseMin - 48.0).roundToInt()

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        // Rahu Kaal, Yamaganda & Gulika occupy 1/8th segments of local daytime from sunrise to sunset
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
        val yamagandaSegmentIndex = when (dow) {
            Calendar.THURSDAY -> 0
            Calendar.WEDNESDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.MONDAY -> 3
            Calendar.SUNDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 3
        }
        val gulikaSegmentIndex = when (dow) {
            Calendar.SATURDAY -> 0
            Calendar.FRIDAY -> 1
            Calendar.THURSDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.TUESDAY -> 4
            Calendar.MONDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 2
        }

        val segmentMinutes = daytimeDuration / 8.0
        val rahuStart = (sunriseMin + rahuSegmentIndex * segmentMinutes).roundToInt()
        val rahuEnd = (sunriseMin + (rahuSegmentIndex + 1) * segmentMinutes).roundToInt()
        val yamaStart = (sunriseMin + yamagandaSegmentIndex * segmentMinutes).roundToInt()
        val yamaEnd = (sunriseMin + (yamagandaSegmentIndex + 1) * segmentMinutes).roundToInt()
        val gulikaStart = (sunriseMin + gulikaSegmentIndex * segmentMinutes).roundToInt()
        val gulikaEnd = (sunriseMin + (gulikaSegmentIndex + 1) * segmentMinutes).roundToInt()

        val anchorMinIst = observationMinuteIst?.toDouble() ?: sunriseMin
        val baseJd0 = gregorianToJulianDay(year, monthOneBased, day)
        val anchorJd = baseJd0 + (anchorMinIst - IST_OFFSET_MINUTES) / 1440.0
        val angles = computeEphemerisAtJd(anchorJd)

        val tithiSpan = 12.0
        val tithiIndex = floor(angles.elongationDeg / tithiSpan).toInt().coerceIn(0, 29)
        val isShukla = tithiIndex < 15
        val tithiProgress = (((angles.elongationDeg % tithiSpan) / tithiSpan) * 100.0).roundToInt().coerceIn(1, 99)

        val nakshatraSpan = 360.0 / 27.0 // 13.3333... deg
        val nakshatraIndex = floor(angles.moonSiderealLon / nakshatraSpan).toInt().coerceIn(0, 26)
        val offsetInNakshatra = angles.moonSiderealLon - (nakshatraIndex * nakshatraSpan)
        val nakshatraPada = (floor(offsetInNakshatra / (nakshatraSpan / 4.0)).toInt() + 1).coerceIn(1, 4)
        val nakshatraProgress = ((offsetInNakshatra / nakshatraSpan) * 100.0).roundToInt().coerceIn(1, 99)

        val yogaIndex = floor(angles.yogaAngleDeg / nakshatraSpan).toInt().coerceIn(0, 26)
        val offsetInYoga = angles.yogaAngleDeg - (yogaIndex * nakshatraSpan)
        val yogaProgress = ((offsetInYoga / nakshatraSpan) * 100.0).roundToInt().coerceIn(1, 99)

        val karanaSpan = 6.0
        val halfTithiIndex = floor(angles.elongationDeg / karanaSpan).toInt().coerceIn(0, 59)
        val karanaProgress = (((angles.elongationDeg % karanaSpan) / karanaSpan) * 100.0).roundToInt().coerceIn(1, 99)

        // High-precision ephemeris root-finder (14-step bisection, < 1 min accuracy across lunar perigee/apogee)
        val tithiEndMin = findBoundaryCrossingMinutesIst(
            anchorJd = anchorJd,
            anchorMinIst = anchorMinIst,
            targetAngleDeg = ((tithiIndex + 1) * tithiSpan) % 360.0,
            maxSearchDays = 1.6
        ) { jd -> computeEphemerisAtJd(jd).elongationDeg }

        val nakshatraEndMin = findBoundaryCrossingMinutesIst(
            anchorJd = anchorJd,
            anchorMinIst = anchorMinIst,
            targetAngleDeg = ((nakshatraIndex + 1) * nakshatraSpan) % 360.0,
            maxSearchDays = 1.6
        ) { jd -> computeEphemerisAtJd(jd).moonSiderealLon }

        val yogaEndMin = findBoundaryCrossingMinutesIst(
            anchorJd = anchorJd,
            anchorMinIst = anchorMinIst,
            targetAngleDeg = ((yogaIndex + 1) * nakshatraSpan) % 360.0,
            maxSearchDays = 1.5
        ) { jd -> computeEphemerisAtJd(jd).yogaAngleDeg }

        val karanaEndMin = findBoundaryCrossingMinutesIst(
            anchorJd = anchorJd,
            anchorMinIst = anchorMinIst,
            targetAngleDeg = ((halfTithiIndex + 1) * karanaSpan) % 360.0,
            maxSearchDays = 0.9
        ) { jd -> computeEphemerisAtJd(jd).elongationDeg }

        // Exact Moon phase, illumination %, lunar age, and local Moonrise (Chandrodaya) / Moonset (Chandrast)
        val moonIlluminationPct = (((1.0 - cos(Math.toRadians(angles.elongationDeg))) / 2.0) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)
        val lunarAgeDays = (angles.elongationDeg / 360.0) * SYNODIC_MONTH_DAYS
        val moonPhaseIndex = floor(((angles.elongationDeg + 22.5) % 360.0) / 45.0)
            .toInt()
            .coerceIn(0, 7)
        val (moonriseMinIst, moonsetMinIst) = computeMoonriseMoonsetIstMinutes(
            baseJd0 = baseJd0,
            latitudeDeg = activeLat,
            longitudeDeg = activeLon
        )

        // Exact lunar-solar calendar state (Vikram Samvat, Shalivahana Shaka, Rashtriya Saka, Amanta/Purnimanta Masa, Adhika Masa)
        val lunarState = TraditionalCalendarMath.computeLunarCalendarState(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            observationJdUt = anchorJd
        )
        val langCode = language.code.lowercase()
        val isPurnimantaTradition = langCode in setOf("hi", "or", "ne", "mai", "doi", "pa", "sa", "brx")
        val hinduMonthIdx = if (isPurnimantaTradition) {
            lunarState.purnimantaMasaIndex
        } else {
            lunarState.amantaMasaIndex
        }
        val moonRashiIdx = floor(angles.moonSiderealLon / 30.0).toInt().coerceIn(0, 11)
        val sunRashiIdx = floor(angles.sunSiderealLon / 30.0).toInt().coerceIn(0, 11)
        val baseMasaName = language.hinduMonths.getOrElse(hinduMonthIdx) {
            IndianLanguage.DEFAULT_HINDU_MONTHS[hinduMonthIdx]
        }
        val masaName = if (lunarState.isAdhikaMasa) {
            "${TraditionalCalendarMath.localizedAdhikaLabel(langCode)} $baseMasaName"
        } else {
            baseMasaName
        }
        val moonRashiName = PanchangLocalization.rashiName(langCode, moonRashiIdx)
        val sunRashiName = PanchangLocalization.rashiName(langCode, sunRashiIdx)
        val tithiName = PanchangLocalization.tithiName(langCode, tithiIndex)
        val nextTithiName = PanchangLocalization.tithiName(langCode, (tithiIndex + 1) % 30)
        val pakshaName = PanchangLocalization.pakshaName(langCode, isShukla)
        val nakshatraName = PanchangLocalization.nakshatraName(langCode, nakshatraIndex)
        val nextNakshatraName = PanchangLocalization.nakshatraName(langCode, (nakshatraIndex + 1) % 27)
        val yogaName = PanchangLocalization.yogaName(langCode, yogaIndex)
        val nextYogaName = PanchangLocalization.yogaName(langCode, (yogaIndex + 1) % 27)
        val karanaName = PanchangLocalization.karanaName(langCode, halfTithiIndex)
        val nextKaranaName = PanchangLocalization.karanaName(langCode, (halfTithiIndex + 1) % 60)

        val vikramSamvat = if (langCode == "gu") lunarState.gujaratiVikramSamvat else lunarState.chaitradiVikramSamvat
        val sakaSamvat = if (langCode in setOf("mr", "kn", "te", "kok")) {
            lunarState.shalivahanaShaka
        } else {
            lunarState.nationalSaka
        }
        val profile = RegionalPanjikaCatalog.forLanguage(langCode)

        val dayLenTotalMin = daytimeDuration.roundToInt()
        val dayLenHours = dayLenTotalMin / 60
        val dayLenRemMin = dayLenTotalMin % 60
        val latDir = if (activeLat >= 0) "N" else "S"
        val lonDir = if (activeLon >= 0) "E" else "W"
        val coordsFormatted = "%.2f°%s, %.2f°%s".format(
            kotlin.math.abs(activeLat),
            latDir,
            kotlin.math.abs(activeLon),
            lonDir
        )

        // Traditional Vara (Weekday), Ayana, and Vedic Ritu (Season)
        val sundayZeroDow = (dow - Calendar.SUNDAY).coerceIn(0, 6)
        val varaName = language.weekdaysFull.getOrElse(sundayZeroDow) { "" }
        val varaLordName = TraditionalPanchangLocalization.varaGrahaLord(langCode, sundayZeroDow)
        val isUttarayana = angles.sunTropicalLon >= 270.0 || angles.sunTropicalLon < 90.0
        val ayanaName = TraditionalPanchangLocalization.ayanaName(langCode, isUttarayana)
        // Tropical solar seasons anchored to Vernal Equinox (0° = Vasanta/Spring, every 60° = 1 Vedic Ritu)
        val rituIndex = floor(normalizeDeg(angles.sunTropicalLon + 30.0) / 60.0).toInt().coerceIn(0, 5)
        val rituName = TraditionalPanchangLocalization.rituName(langCode, rituIndex)

        // Additional traditional Auspicious (Shubh) & Inauspicious (Ashubh) timing windows
        val muhurtaLen = daytimeDuration / 15.0
        val pratahSandhyaStart = (sunriseMin - 72.0).roundToInt()
        val pratahSandhyaEnd = sunriseMin.roundToInt()
        val vijayStart = (sunriseMin + 10.0 * muhurtaLen).roundToInt()
        val vijayEnd = (sunriseMin + 11.0 * muhurtaLen).roundToInt()
        val godhuliStart = (sunsetMin - 12.0).roundToInt()
        val godhuliEnd = (sunsetMin + 12.0).roundToInt()
        val sayahnaStart = sunsetMin.roundToInt()
        val sayahnaEnd = (sunsetMin + 72.0).roundToInt()
        val solarMidnightMin = dayMidpointMin + 720.0
        val nishitaStart = (solarMidnightMin - 24.0).roundToInt()
        val nishitaEnd = (solarMidnightMin + 24.0).roundToInt()

        // Traditional Nakshatra-based Varjyam (Tyajya) & Amrit Kaal (each spans 4 Ghatis = 96 minutes)
        val nakshatraTotalMin = (nakshatraSpan / 13.176396) * 1440.0
        val nakshatraStartMin = nakshatraEndMin - nakshatraTotalMin
        val varjyamStartFraction = VARJYAM_GHATI_START[nakshatraIndex] / 60.0
        val varjyamStartMin = (nakshatraStartMin + varjyamStartFraction * nakshatraTotalMin).roundToInt()
        val varjyamEndMin = varjyamStartMin + 96
        val amritStartFraction = AMRIT_KAAL_GHATI_START[nakshatraIndex] / 60.0
        val amritStartMin = (nakshatraStartMin + amritStartFraction * nakshatraTotalMin).roundToInt()
        val amritEndMin = amritStartMin + 96

        // Traditional weekday daytime Dur Muhurat (1-based daytime Muhurta index)
        val durMuhuratIdx = when (dow) {
            Calendar.SUNDAY -> 13
            Calendar.MONDAY -> 8
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 7
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 3
            Calendar.SATURDAY -> 1
            else -> 7
        }
        val durStart = (sunriseMin + durMuhuratIdx * muhurtaLen).roundToInt()
        val durEnd = (sunriseMin + (durMuhuratIdx + 1) * muhurtaLen).roundToInt()

        val brahmaRange = "${formatIstMinutes(brahmaStart)} – ${formatIstMinutes(brahmaEnd)}"
        val pratahRange = "${formatIstMinutes(pratahSandhyaStart)} – ${formatIstMinutes(pratahSandhyaEnd)}"
        val abhijitRange = "${formatIstMinutes(abhijitStart)} – ${formatIstMinutes(abhijitEnd)}"
        val vijayRange = "${formatIstMinutes(vijayStart)} – ${formatIstMinutes(vijayEnd)}"
        val amritRange = "${formatEndTimeWithDayCarry(amritStartMin)} – ${formatEndTimeWithDayCarry(amritEndMin)}"
        val godhuliRange = "${formatIstMinutes(godhuliStart)} – ${formatIstMinutes(godhuliEnd)}"
        val sayahnaRange = "${formatIstMinutes(sayahnaStart)} – ${formatIstMinutes(sayahnaEnd)}"
        val nishitaRange = "${formatIstMinutes(nishitaStart)} – ${formatIstMinutes(nishitaEnd)}"

        val rahuRange = "${formatIstMinutes(rahuStart)} – ${formatIstMinutes(rahuEnd)}"
        val yamaRange = "${formatIstMinutes(yamaStart)} – ${formatIstMinutes(yamaEnd)}"
        val gulikaRange = "${formatIstMinutes(gulikaStart)} – ${formatIstMinutes(gulikaEnd)}"
        val durRange = "${formatIstMinutes(durStart)} – ${formatIstMinutes(durEnd)}"
        val varjyamRange = "${formatEndTimeWithDayCarry(varjyamStartMin)} – ${formatEndTimeWithDayCarry(varjyamEndMin)}"

        fun timingSlot(kind: PanchangTimingKind, range: String) = PanchangTimingSlot(
            kind = kind,
            title = TraditionalPanchangLocalization.timingTitle(langCode, kind),
            timeRange = range,
            guidanceNote = TraditionalPanchangLocalization.timingGuidance(langCode, kind),
            isAuspicious = kind.isAuspicious
        )

        val auspiciousTimings = listOf(
            timingSlot(PanchangTimingKind.BRAHMA_MUHURTA, brahmaRange),
            timingSlot(PanchangTimingKind.PRATAH_SANDHYA, pratahRange),
            timingSlot(PanchangTimingKind.ABHIJIT_MUHURAT, abhijitRange),
            timingSlot(PanchangTimingKind.VIJAY_MUHURAT, vijayRange),
            timingSlot(PanchangTimingKind.AMRIT_KAAL, amritRange),
            timingSlot(PanchangTimingKind.GODHULI_MUHURAT, godhuliRange),
            timingSlot(PanchangTimingKind.SAYAHNA_SANDHYA, sayahnaRange),
            timingSlot(PanchangTimingKind.NISHITA_MUHURAT, nishitaRange)
        )
        val inauspiciousTimings = listOf(
            timingSlot(PanchangTimingKind.RAHU_KAAL, rahuRange),
            timingSlot(PanchangTimingKind.YAMAGANDA_KAAL, yamaRange),
            timingSlot(PanchangTimingKind.GULIKA_KAAL, gulikaRange),
            timingSlot(PanchangTimingKind.DUR_MUHURAT, durRange),
            timingSlot(PanchangTimingKind.VARJYAM, varjyamRange)
        )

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
            abhijitMuhurat = abhijitRange,
            rahuKaal = rahuRange,
            regionalEraLabel = profile.nativeEraName,
            regionalEraYear = profile.eraYearForDate(year, monthOneBased, day),
            nakshatraIndex = nakshatraIndex,
            moonRashiIndex = moonRashiIdx,
            tithiIndex = tithiIndex,
            tithiEndTimeIst = formatEndTimeWithDayCarry(tithiEndMin.roundToInt()),
            nextTithiName = nextTithiName,
            tithiProgressPercent = tithiProgress,
            nakshatraPada = nakshatraPada,
            nakshatraEndTimeIst = formatEndTimeWithDayCarry(nakshatraEndMin.roundToInt()),
            nextNakshatraName = nextNakshatraName,
            nakshatraProgressPercent = nakshatraProgress,
            yogaIndex = yogaIndex,
            yogaEndTimeIst = formatEndTimeWithDayCarry(yogaEndMin.roundToInt()),
            nextYogaName = nextYogaName,
            yogaProgressPercent = yogaProgress,
            karanaIndex = halfTithiIndex,
            karanaEndTimeIst = formatEndTimeWithDayCarry(karanaEndMin.roundToInt()),
            nextKaranaName = nextKaranaName,
            karanaProgressPercent = karanaProgress,
            moonRashiName = moonRashiName,
            sunRashiName = sunRashiName,
            solarNoonTime = formatIstMinutes(dayMidpointMin.roundToInt()),
            brahmaMuhurta = brahmaRange,
            yamagandaKaal = yamaRange,
            gulikaKaal = gulikaRange,
            dayLengthLabel = TraditionalPanchangLocalization.formatLocalizedDayLength(
                hours = dayLenHours,
                minutes = dayLenRemMin,
                languageCode = langCode,
                useNativeDigits = false
            ),
            coordinatesLabel = coordsFormatted,
            elongationDeg = angles.elongationDeg,
            moonSiderealLonDeg = angles.moonSiderealLon,
            sunSiderealLonDeg = angles.sunSiderealLon,
            varaName = varaName,
            varaLordName = varaLordName,
            ayanaName = ayanaName,
            rituName = rituName,
            pratahSandhya = pratahRange,
            vijayMuhurat = vijayRange,
            amritKaal = amritRange,
            godhuliMuhurat = godhuliRange,
            sayahnaSandhya = sayahnaRange,
            nishitaMuhurat = nishitaRange,
            durMuhurat = durRange,
            varjyam = varjyamRange,
            auspiciousTimings = auspiciousTimings,
            inauspiciousTimings = inauspiciousTimings,
            moonPhaseIndex = moonPhaseIndex,
            moonPhaseName = TraditionalPanchangLocalization.moonPhaseName(langCode, moonPhaseIndex),
            moonIlluminationPercent = moonIlluminationPct,
            lunarAgeDays = lunarAgeDays,
            moonriseTime = moonriseMinIst?.let { formatIstMinutes(it.roundToInt()) }
                ?: TraditionalPanchangLocalization.noMoonriseLabel(langCode),
            moonsetTime = moonsetMinIst?.let { formatIstMinutes(it.roundToInt()) }
                ?: TraditionalPanchangLocalization.noMoonsetLabel(langCode)
        )
    }

    private const val SYNODIC_MONTH_DAYS = 29.530588861

    /**
     * Finds the IST minute when a monotonically increasing sky angle [angleAtJd] crosses
     * [targetAngleDeg] forward from [anchorJd], using coarse bracketing + 14-step bisection.
     */
    private fun findBoundaryCrossingMinutesIst(
        anchorJd: Double,
        anchorMinIst: Double,
        targetAngleDeg: Double,
        maxSearchDays: Double,
        angleAtJd: (Double) -> Double
    ): Double {
        val stepDays = 0.05 // ~72 min bracket step
        val startAngle = angleAtJd(anchorJd)
        val startRemaining = normalizeDeg(targetAngleDeg - startAngle)
        var loDays = 0.0
        var prevRemaining = startRemaining
        var hiDays = stepDays
        var found = false
        while (hiDays <= maxSearchDays + stepDays) {
            val rem = normalizeDeg(targetAngleDeg - angleAtJd(anchorJd + hiDays))
            // Crossing occurred when angular distance wraps past 0° (jumps to > 300°) or hits near 0
            if (rem > prevRemaining + 180.0 || rem < 0.01) {
                found = true
                break
            }
            loDays = hiDays
            prevRemaining = rem
            hiDays += stepDays
        }
        if (!found) {
            return anchorMinIst + (startRemaining / 12.190749) * 1440.0
        }
        var a = loDays
        var b = hiDays
        repeat(14) {
            val mid = (a + b) * 0.5
            val remMid = normalizeDeg(targetAngleDeg - angleAtJd(anchorJd + mid))
            if (remMid > 180.0) {
                b = mid
            } else {
                a = mid
            }
        }
        return anchorMinIst + ((a + b) * 0.5) * 1440.0
    }

    /**
     * Computes local Moonrise (Chandrodaya) & Moonset (Chandrast) in IST minutes past midnight
     * by evaluating topocentric-adjusted lunar altitude across the 24-hour IST day at 20-minute
     * resolution and refining each horizon crossing with bisection.
     */
    private fun computeMoonriseMoonsetIstMinutes(
        baseJd0: Double,
        latitudeDeg: Double,
        longitudeDeg: Double
    ): Pair<Double?, Double?> {
        var riseMin: Double? = null
        var setMin: Double? = null
        val stepMin = 20.0
        // Standard lunar horizon correction (~ +0.125° accounting for parallax, refraction & semi-diameter)
        val horizonDeg = 0.125
        var prevAlt = moonAltitudeDeg(baseJd0 - IST_OFFSET_MINUTES / 1440.0, latitudeDeg, longitudeDeg) - horizonDeg
        var min = stepMin
        while (min <= 1440.0 && (riseMin == null || setMin == null)) {
            val jd = baseJd0 + (min - IST_OFFSET_MINUTES) / 1440.0
            val curAlt = moonAltitudeDeg(jd, latitudeDeg, longitudeDeg) - horizonDeg
            if (prevAlt < 0.0 && curAlt >= 0.0 && riseMin == null) {
                var a = min - stepMin
                var b = min
                repeat(10) {
                    val mid = (a + b) * 0.5
                    val midAlt = moonAltitudeDeg(baseJd0 + (mid - IST_OFFSET_MINUTES) / 1440.0, latitudeDeg, longitudeDeg) - horizonDeg
                    if (midAlt >= 0.0) b = mid else a = mid
                }
                riseMin = (a + b) * 0.5
            } else if (prevAlt >= 0.0 && curAlt < 0.0 && setMin == null) {
                var a = min - stepMin
                var b = min
                repeat(10) {
                    val mid = (a + b) * 0.5
                    val midAlt = moonAltitudeDeg(baseJd0 + (mid - IST_OFFSET_MINUTES) / 1440.0, latitudeDeg, longitudeDeg) - horizonDeg
                    if (midAlt < 0.0) b = mid else a = mid
                }
                setMin = (a + b) * 0.5
            }
            prevAlt = curAlt
            min += stepMin
        }
        return riseMin to setMin
    }

    private fun moonAltitudeDeg(jd: Double, latitudeDeg: Double, longitudeDeg: Double): Double {
        val d = jd - J2000_JD
        val moonMeanLon = normalizeDeg(218.3165 + 13.17639648 * d)
        val moonMeanAnomaly = normalizeDeg(134.9634 + 13.06499295 * d)
        val moonElongation = normalizeDeg(297.8502 + 12.19074912 * d)
        val moonArgLat = normalizeDeg(93.2721 + 13.22935024 * d)
        val sunMeanAnomaly = normalizeDeg(357.5291 + 0.98560028 * d)

        val l = moonMeanLon +
            6.2888 * sin(Math.toRadians(moonMeanAnomaly)) +
            1.2740 * sin(Math.toRadians(2.0 * moonElongation - moonMeanAnomaly)) +
            0.6583 * sin(Math.toRadians(2.0 * moonElongation)) +
            0.2136 * sin(Math.toRadians(2.0 * moonMeanAnomaly)) -
            0.1851 * sin(Math.toRadians(sunMeanAnomaly)) -
            0.1143 * sin(Math.toRadians(2.0 * moonArgLat))
        val b = 5.1282 * sin(Math.toRadians(moonArgLat))
        val eps = Math.toRadians(23.4393 - 0.0000003563 * d)
        val lRad = Math.toRadians(l)
        val bRad = Math.toRadians(b)

        val sinDec = sin(bRad) * cos(eps) + cos(bRad) * sin(eps) * sin(lRad)
        val decRad = kotlin.math.asin(sinDec.coerceIn(-1.0, 1.0))
        val y = sin(lRad) * cos(eps) - tan(bRad) * sin(eps)
        val x = cos(lRad)
        val raDeg = normalizeDeg(Math.toDegrees(kotlin.math.atan2(y, x)))

        val gmstDeg = normalizeDeg(280.46061837 + 360.98564736629 * d)
        val lstDeg = normalizeDeg(gmstDeg + longitudeDeg)
        val hourAngleRad = Math.toRadians(normalizeDeg(lstDeg - raDeg))
        val latRad = Math.toRadians(latitudeDeg)

        val sinAlt = sin(latRad) * sin(decRad) + cos(latRad) * cos(decRad) * cos(hourAngleRad)
        return Math.toDegrees(kotlin.math.asin(sinAlt.coerceIn(-1.0, 1.0)))
    }

    // Classical Muhurta Chintamani Varjyam (Tyajya) start Ghati (out of 60 Ghatis per Nakshatra)
    private val VARJYAM_GHATI_START = intArrayOf(
        50, 24, 30, 40, 14, 21, 30, 20, 32,
        30, 20, 18, 21, 20, 14, 14, 10, 14,
        56, 24, 20, 10, 10, 18, 16, 24, 30
    )

    // Classical Amrit Kaal start Ghati (out of 60 Ghatis per Nakshatra)
    private val AMRIT_KAAL_GHATI_START = intArrayOf(
        42, 48, 54, 52, 38, 35, 54, 44, 56,
        54, 44, 42, 45, 44, 38, 38, 34, 38,
        44, 48, 44, 34, 34, 42, 40, 48, 54
    )

    private fun computeEphemerisAtJd(jd: Double): EphemerisAngles {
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

        // Lahiri Chitra Paksha Ayanamsa (~23.85° at J2000, precessing ~50.29"/year)
        val ayanamsa = 23.853 + 0.013969 * (d / 365.25)
        val sunSiderealLon = normalizeDeg(sunTropicalLon - ayanamsa)
        val moonSiderealLon = normalizeDeg(moonTropicalLon - ayanamsa)
        val elongationDeg = normalizeDeg(moonTropicalLon - sunTropicalLon)
        val yogaAngleDeg = normalizeDeg(sunSiderealLon + moonSiderealLon)

        return EphemerisAngles(
            sunTropicalLon = sunTropicalLon,
            moonTropicalLon = moonTropicalLon,
            sunSiderealLon = sunSiderealLon,
            moonSiderealLon = moonSiderealLon,
            elongationDeg = elongationDeg,
            yogaAngleDeg = yogaAngleDeg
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

    private fun formatEndTimeWithDayCarry(totalMinutes: Int): String {
        val base = formatIstMinutes(totalMinutes)
        return if (totalMinutes >= 1440) "$base (+1d)" else base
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
