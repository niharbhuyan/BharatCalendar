package com.example.data.panchang

import com.example.data.holidays.PanchangLocalization
import com.example.data.holidays.TraditionalCalendarMath
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.localization.IndianLanguage
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

data class CelestialSkySnapshot(
    val dateIso: String,
    val observationTimeIst: String,
    val moonAzimuthDeg: Float,
    val moonAltitudeDeg: Float,
    val isMoonAboveHorizon: Boolean,
    val moonriseAzimuthDeg: Float,
    val moonsetAzimuthDeg: Float,
    val sunAzimuthDeg: Float,
    val sunAltitudeDeg: Float,
    val isNightOrTwilight: Boolean,
    val moonIlluminationPercent: Int,
    val moonPhaseLabel: String,
    val moonNakshatraLabel: String,
    val sunNakshatraLabel: String,
    val moonRashiLabel: String,
    val sunRashiLabel: String,
    val elongationDeg: Float,
    val compassBearingLabel: String,
    val moonSightingAdvice: String
)

data class TargetAlignmentGuidance(
    val targetName: String,
    val targetAzimuthDeg: Float,
    val deltaDeg: Float, // -180..+180 (+ right, - left)
    val isAligned: Boolean,
    val turnCue: String
)

/**
 * Pure-Kotlin celestial sky dome & Moon Phase AR Compass calculator.
 * Computes real-time horizontal coordinates (Azimuth, Altitude) for Sun & Moon from
 * ecliptic orbital longitude/latitude + GMST + user (latitude, longitude), plus
 * sidereal Nakshatra & Rashi arcs and Hilal / Karwa Chauth Moon-sighting target cues.
 */
object CelestialSkyCompassEngine {

    private const val J2000_JD = 2451545.0
    private const val IST_OFFSET_MINUTES = 330.0
    private const val OBLIQUITY_DEG = 23.4393

    fun computeSkyAtIst(
        year: Int,
        monthOneBased: Int,
        day: Int,
        hour24Ist: Int,
        minuteIst: Int,
        latitudeDeg: Double,
        longitudeDeg: Double,
        language: IndianLanguage
    ): CelestialSkySnapshot {
        val lat = latitudeDeg.coerceIn(-66.0, 66.0)
        val lon = longitudeDeg.coerceIn(-180.0, 180.0)
        val minIstTotal = (hour24Ist.coerceIn(0, 23) * 60 + minuteIst.coerceIn(0, 59)).toDouble()
        val baseJd0 = TraditionalCalendarMath.gregorianToJulianDay(year, monthOneBased, day)
        val jdUt = baseJd0 + (minIstTotal - IST_OFFSET_MINUTES) / 1440.0

        val eph = TraditionalCalendarMath.computeEphemerisAtJd(jdUt)
        val d = jdUt - J2000_JD

        // Sun horizontal coordinates (ecliptic beta = 0)
        val (sunAz, sunAlt, _) = eclipticToHorizontal(
            eclipticLonDeg = eph.sunTropicalLon,
            eclipticLatDeg = 0.0,
            jdUt = jdUt,
            latitudeDeg = lat,
            longitudeDeg = lon
        )

        // Moon ecliptic latitude (~ 5.14 deg * sin(F))
        val moonArgLatDeg = TraditionalCalendarMath.normalizeDeg(93.2721 + 13.22935024 * d)
        val moonEclLatDeg = 5.128 * sin(Math.toRadians(moonArgLatDeg))
        val (moonAz, moonAlt, moonDeclDeg) = eclipticToHorizontal(
            eclipticLonDeg = eph.moonTropicalLon,
            eclipticLatDeg = moonEclLatDeg,
            jdUt = jdUt,
            latitudeDeg = lat,
            longitudeDeg = lon
        )

        // Rising & setting azimuth approximation cos(Az) = sin(decl)/cos(lat)
        val latRad = Math.toRadians(lat)
        val declRad = Math.toRadians(moonDeclDeg)
        val cosRiseAz = (sin(declRad) / cos(latRad)).coerceIn(-1.0, 1.0)
        val moonriseAz = Math.toDegrees(kotlin.math.acos(cosRiseAz)).toFloat().coerceIn(45f, 135f)
        val moonsetAz = (360f - moonriseAz) % 360f

        val nakSpan = 360.0 / 27.0
        val moonNakIdx = floor(eph.moonSiderealLon / nakSpan).toInt().coerceIn(0, 26)
        val sunNakIdx = floor(eph.sunSiderealLon / nakSpan).toInt().coerceIn(0, 26)
        val moonRashiIdx = floor(eph.moonSiderealLon / 30.0).toInt().coerceIn(0, 11)
        val sunRashiIdx = floor(eph.sunSiderealLon / 30.0).toInt().coerceIn(0, 11)

        val illumination = (((1.0 - cos(Math.toRadians(eph.elongationDeg))) / 2.0) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)
        val phaseIdx = floor(((eph.elongationDeg + 22.5) % 360.0) / 45.0).toInt().coerceIn(0, 7)
        val phaseName = TraditionalPanchangLocalization.moonPhaseName(language.code, phaseIdx)

        val cardinal = cardinalLabel(moonAz)
        val altRounded = moonAlt.roundToInt()
        val advice = when {
            moonAlt >= 5f -> "Moon is visible above horizon toward $cardinal (${moonAz.roundToInt()}°) at +${altRounded}° altitude."
            moonAlt in -1f..5f -> "Moon is near the $cardinal horizon (${moonAz.roundToInt()}°) — ideal for Hilal / Chandrodaya Arghya sighting!"
            else -> "Moon is currently below horizon (${altRounded}°); next Chandrodaya rises near ${cardinalLabel(moonriseAz)} (${moonriseAz.roundToInt()}°)."
        }

        return CelestialSkySnapshot(
            dateIso = "%04d-%02d-%02d".format(year, monthOneBased, day),
            observationTimeIst = "%02d:%02d IST".format(hour24Ist, minuteIst),
            moonAzimuthDeg = moonAz,
            moonAltitudeDeg = moonAlt,
            isMoonAboveHorizon = moonAlt > 0f,
            moonriseAzimuthDeg = moonriseAz,
            moonsetAzimuthDeg = moonsetAz,
            sunAzimuthDeg = sunAz,
            sunAltitudeDeg = sunAlt,
            isNightOrTwilight = sunAlt < 6f,
            moonIlluminationPercent = illumination,
            moonPhaseLabel = phaseName,
            moonNakshatraLabel = PanchangLocalization.nakshatraName(language.code, moonNakIdx),
            sunNakshatraLabel = PanchangLocalization.nakshatraName(language.code, sunNakIdx),
            moonRashiLabel = PanchangLocalization.rashiName(language.code, moonRashiIdx),
            sunRashiLabel = PanchangLocalization.rashiName(language.code, sunRashiIdx),
            elongationDeg = eph.elongationDeg.toFloat(),
            compassBearingLabel = "$cardinal (${moonAz.roundToInt()}°)",
            moonSightingAdvice = advice
        )
    }

    fun evaluateAlignment(
        deviceAzimuthDeg: Float,
        targetName: String,
        targetAzimuthDeg: Float,
        toleranceDeg: Float = 12f
    ): TargetAlignmentGuidance {
        val rawDiff = ((targetAzimuthDeg - deviceAzimuthDeg + 540f) % 360f) - 180f
        val absDiff = abs(rawDiff)
        val isAligned = absDiff <= toleranceDeg
        val cardinal = cardinalLabel(targetAzimuthDeg)
        val cue = when {
            isAligned -> "Aligned with $targetName ($cardinal ${targetAzimuthDeg.roundToInt()}°)"
            rawDiff > 0f -> "Turn Right ${absDiff.roundToInt()}° -> $cardinal (${targetAzimuthDeg.roundToInt()}°)"
            else -> "Turn Left ${absDiff.roundToInt()}° -> $cardinal (${targetAzimuthDeg.roundToInt()}°)"
        }
        return TargetAlignmentGuidance(
            targetName = targetName,
            targetAzimuthDeg = targetAzimuthDeg,
            deltaDeg = rawDiff,
            isAligned = isAligned,
            turnCue = cue
        )
    }

    fun cardinalLabel(azimuthDeg: Float): String {
        val normalized = ((azimuthDeg % 360f) + 360f) % 360f
        return when (((normalized + 22.5f) / 45f).toInt() % 8) {
            0 -> "N"
            1 -> "NE"
            2 -> "E"
            3 -> "SE"
            4 -> "S"
            5 -> "SW"
            6 -> "W"
            else -> "NW"
        }
    }

    private fun eclipticToHorizontal(
        eclipticLonDeg: Double,
        eclipticLatDeg: Double,
        jdUt: Double,
        latitudeDeg: Double,
        longitudeDeg: Double
    ): Triple<Float, Float, Double> {
        val lam = Math.toRadians(eclipticLonDeg)
        val beta = Math.toRadians(eclipticLatDeg)
        val eps = Math.toRadians(OBLIQUITY_DEG)

        val sinDec = sin(beta) * cos(eps) + cos(beta) * sin(eps) * sin(lam)
        val decRad = asin(sinDec.coerceIn(-1.0, 1.0))

        val yRa = sin(lam) * cos(eps) - kotlin.math.tan(beta) * sin(eps)
        val xRa = cos(lam)
        val raDeg = TraditionalCalendarMath.normalizeDeg(Math.toDegrees(atan2(yRa, xRa)))

        // Greenwich Mean Sidereal Time (deg) + east longitude
        val d = jdUt - J2000_JD
        val gmstDeg = TraditionalCalendarMath.normalizeDeg(280.46061837 + 360.98564736629 * d)
        val lstDeg = TraditionalCalendarMath.normalizeDeg(gmstDeg + longitudeDeg)
        val hourAngleRad = Math.toRadians(TraditionalCalendarMath.normalizeDeg(lstDeg - raDeg))

        val latRad = Math.toRadians(latitudeDeg)
        val sinAlt = sin(latRad) * sin(decRad) + cos(latRad) * cos(decRad) * cos(hourAngleRad)
        val altRad = asin(sinAlt.coerceIn(-1.0, 1.0))

        // Azimuth from North clockwise (0 = North, 90 = East, 180 = South, 270 = West)
        val yAz = -sin(hourAngleRad) * cos(decRad)
        val xAz = sin(decRad) * cos(latRad) - cos(decRad) * sin(latRad) * cos(hourAngleRad)
        val azDeg = TraditionalCalendarMath.normalizeDeg(Math.toDegrees(atan2(yAz, xAz)))

        return Triple(azDeg.toFloat(), Math.toDegrees(altRad).toFloat(), Math.toDegrees(decRad))
    }
}
