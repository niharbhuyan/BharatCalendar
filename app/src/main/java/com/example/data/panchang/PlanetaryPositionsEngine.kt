package com.example.data.panchang

import com.example.data.holidays.PanchangLocalization
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

enum class Navagraha(
    val id: String,
    val englishName: String,
    val sanskritName: String,
    val shortCode: String,
    val symbol: String,
    val orbitRingFraction: Float,
    val exaltedRashiIndex: Int,
    val debilitatedRashiIndex: Int,
    val ownRashiIndices: Set<Int>
) {
    SURYA("surya", "Sun", "Surya", "Su", "☉", 0.86f, 0, 6, setOf(4)),
    CHANDRA("chandra", "Moon", "Chandra", "Mo", "☽", 0.78f, 1, 7, setOf(3)),
    MANGALA("mangala", "Mars", "Mangala", "Ma", "♂", 0.70f, 9, 3, setOf(0, 7)),
    BUDHA("budha", "Mercury", "Budha", "Me", "☿", 0.62f, 5, 11, setOf(2, 5)),
    GURU("guru", "Jupiter", "Guru", "Ju", "♃", 0.54f, 3, 9, setOf(8, 11)),
    SHUKRA("shukra", "Venus", "Shukra", "Ve", "♀", 0.46f, 11, 5, setOf(1, 6)),
    SHANI("shani", "Saturn", "Shani", "Sa", "♄", 0.38f, 6, 0, setOf(9, 10)),
    RAHU("rahu", "Rahu", "Rahu", "Ra", "☊", 0.30f, 1, 7, setOf(10)),
    KETU("ketu", "Ketu", "Ketu", "Ke", "☋", 0.30f, 7, 1, setOf(7))
}

enum class PlanetaryDignity(val label: String) {
    EXALTED("Exalted (Uccha)"),
    OWN_SIGN("Own Sign (Swakshetra)"),
    DEBILITATED("Debilitated (Neecha)"),
    NEUTRAL("Transit (Gochar)")
}

data class PlanetaryPosition(
    val graha: Navagraha,
    val siderealLongitudeDeg: Double,
    val rashi: VedicRashi,
    val degreeInRashi: Double,
    val nakshatraIndex: Int,
    val nakshatraName: String,
    val nakshatraPada: Int,
    val dailySpeedDeg: Double,
    val isRetrograde: Boolean,
    val dignity: PlanetaryDignity,
    val rashiProgressFraction: Float
) {
    fun formattedDegree(): String {
        val wholeDeg = floor(degreeInRashi).toInt().coerceIn(0, 29)
        val arcMin = floor((degreeInRashi - wholeDeg) * 60.0).toInt().coerceIn(0, 59)
        return "%02d°%02d'".format(wholeDeg, arcMin)
    }

    fun formattedSpeed(): String {
        val sign = if (isRetrograde) "-" else "+"
        return "$sign%.2f°/d".format(abs(dailySpeedDeg))
    }
}

enum class PlanetaryAspectKind(val label: String, val targetAngleDeg: Double) {
    CONJUNCTION("Yuti (Conjunction)", 0.0),
    OPPOSITION("Samasaptaka (180°)", 180.0),
    TRINE("Trikona (120°)", 120.0),
    SQUARE("Kendra (90°)", 90.0)
}

data class PlanetaryAspectLink(
    val first: Navagraha,
    val second: Navagraha,
    val kind: PlanetaryAspectKind,
    val orbDeg: Double
)

data class MonthlyTransitPoint(
    val monthOneBased: Int,
    val monthShortLabel: String,
    val siderealLongitudeDeg: Double,
    val rashi: VedicRashi,
    val isRetrograde: Boolean
)

data class PlanetaryTransitSeries(
    val graha: Navagraha,
    val year: Int,
    val monthlyPoints: List<MonthlyTransitPoint>,
    val rashiIngressSummary: String
)

data class VedicPlanetarySnapshot(
    val dateIso: String,
    val year: Int,
    val monthOneBased: Int,
    val day: Int,
    val ayanamsaDeg: Double,
    val positions: List<PlanetaryPosition>,
    val aspects: List<PlanetaryAspectLink>,
    val annualTransitSeries: List<PlanetaryTransitSeries>
) {
    fun positionOf(graha: Navagraha): PlanetaryPosition =
        positions.first { it.graha == graha }

    fun planetsInRashi(rashiIndexZeroBased: Int): List<PlanetaryPosition> =
        positions.filter { it.rashi.indexZeroBased == rashiIndexZeroBased }
}

/**
 * Pure-Kotlin astronomical calculator producing Lahiri-sidereal (Nirayana) planetary positions
 * for all 9 Navagrahas, active planetary aspects, and 12-month Gochar transit trajectories.
 */
object PlanetaryPositionsEngine {

    private const val DEG2RAD = PI / 180.0
    private const val RAD2DEG = 180.0 / PI

    private val MONTH_LABELS = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    // J2000.0 Keplerian heliocentric orbital elements:
    // (L0 mean longitude deg, n daily motion deg/day, e eccentricity, wBar lon of perihelion deg, a semi-major axis AU)
    private data class OrbitElements(
        val l0Deg: Double,
        val dailyMotionDeg: Double,
        val eccentricity: Double,
        val perihelionDeg: Double,
        val semiMajorAxisAu: Double
    )

    private val EARTH_ORBIT = OrbitElements(100.46435, 0.985609101, 0.01671022, 102.94719, 1.00000011)
    private val MERCURY_ORBIT = OrbitElements(252.25084, 4.0923344368, 0.20563069, 77.45645, 0.38709893)
    private val VENUS_ORBIT = OrbitElements(181.97973, 1.6021302244, 0.00677323, 131.53298, 0.72333199)
    private val MARS_ORBIT = OrbitElements(355.45332, 0.52402068, 0.09341233, 336.04084, 1.52366231)
    private val JUPITER_ORBIT = OrbitElements(34.40438, 0.08308529, 0.04839266, 14.75385, 5.20336301)
    private val SATURN_ORBIT = OrbitElements(49.94432, 0.03344414, 0.05415060, 92.43194, 9.53707032)

    fun computeSnapshot(
        year: Int,
        monthOneBased: Int,
        day: Int,
        hourIst: Double = 6.0,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en")
    ): VedicPlanetarySnapshot {
        val safeYear = year.coerceIn(1900, 2100)
        val safeMonth = monthOneBased.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, 31)
        val jd = julianDayUtc(safeYear, safeMonth, safeDay, hourIst - 5.5)
        val ayanamsa = lahiriAyanamsaDeg(jd)
        val langCode = language.code.lowercase()

        val positions = Navagraha.entries.map { graha ->
            computeSinglePosition(graha, jd, langCode)
        }

        val aspects = computeAspects(positions)
        val annualSeries = computeAnnualTransitSeries(safeYear)

        return VedicPlanetarySnapshot(
            dateIso = "%04d-%02d-%02d".format(safeYear, safeMonth, safeDay),
            year = safeYear,
            monthOneBased = safeMonth,
            day = safeDay,
            ayanamsaDeg = ayanamsa,
            positions = positions,
            aspects = aspects,
            annualTransitSeries = annualSeries
        )
    }

    /**
     * Fast single-date sidereal planetary positions (skips the 12-month Gochar curve)
     * ideal for multi-day Vedic ephemeris Muhurat scanning.
     */
    fun computeDailyPositions(
        year: Int,
        monthOneBased: Int,
        day: Int,
        hourIst: Double = 6.0,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en")
    ): List<PlanetaryPosition> {
        val safeYear = year.coerceIn(1900, 2100)
        val safeMonth = monthOneBased.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, 31)
        val jd = julianDayUtc(safeYear, safeMonth, safeDay, hourIst - 5.5)
        val langCode = language.code.lowercase()
        return Navagraha.entries.map { graha ->
            computeSinglePosition(graha, jd, langCode)
        }
    }

    fun computeAnnualTransitSeries(year: Int): List<PlanetaryTransitSeries> {
        val trackedGrahas = listOf(
            Navagraha.SURYA,
            Navagraha.MANGALA,
            Navagraha.BUDHA,
            Navagraha.GURU,
            Navagraha.SHUKRA,
            Navagraha.SHANI,
            Navagraha.RAHU
        )
        return trackedGrahas.map { graha ->
            val points = (1..12).map { month ->
                val jd = julianDayUtc(year, month, 15, 0.5)
                val lon = siderealLongitudeDeg(graha, jd)
                val speed = signedAngleDelta(
                    siderealLongitudeDeg(graha, jd - 0.5),
                    siderealLongitudeDeg(graha, jd + 0.5)
                )
                val rashiIdx = (floor(lon / 30.0).toInt()).coerceIn(0, 11)
                MonthlyTransitPoint(
                    monthOneBased = month,
                    monthShortLabel = MONTH_LABELS[month - 1],
                    siderealLongitudeDeg = lon,
                    rashi = VedicRashi.entries[rashiIdx.coerceIn(0, 11)],
                    isRetrograde = graha == Navagraha.RAHU || graha == Navagraha.KETU || speed < 0.0
                )
            }
            val distinctRashis = points.map { it.rashi.sanskritName }.distinct()
            val summary = when {
                distinctRashis.size == 1 -> "Stays in ${distinctRashis.first()} throughout $year"
                distinctRashis.size <= 3 -> distinctRashis.joinToString(" → ")
                else -> "${distinctRashis.first()} → … → ${distinctRashis.last()} (${distinctRashis.size} Rashis)"
            }
            PlanetaryTransitSeries(
                graha = graha,
                year = year,
                monthlyPoints = points,
                rashiIngressSummary = summary
            )
        }
    }

    private fun computeSinglePosition(
        graha: Navagraha,
        jd: Double,
        langCode: String
    ): PlanetaryPosition {
        val lon = siderealLongitudeDeg(graha, jd)
        val prevLon = siderealLongitudeDeg(graha, jd - 0.5)
        val nextLon = siderealLongitudeDeg(graha, jd + 0.5)
        val dailySpeed = signedAngleDelta(prevLon, nextLon)
        val isRetro = graha == Navagraha.RAHU || graha == Navagraha.KETU || dailySpeed < 0.0

        val rashiIdx = floor(lon / 30.0).toInt().coerceIn(0, 11)
        val rashi = VedicRashi.entries[rashiIdx.coerceIn(0, 11)]
        val degInRashi = lon - (rashiIdx * 30.0)

        val nakWidth = 360.0 / 27.0
        val nakIdx = floor(lon / nakWidth).toInt().coerceIn(0, 26)
        val degInNak = lon - (nakIdx * nakWidth)
        val pada = (floor(degInNak / (nakWidth / 4.0)).toInt() + 1).coerceIn(1, 4)
        val nakName = PanchangLocalization.nakshatraName(langCode, nakIdx)

        val dignity = when {
            rashiIdx == graha.exaltedRashiIndex -> PlanetaryDignity.EXALTED
            rashiIdx == graha.debilitatedRashiIndex -> PlanetaryDignity.DEBILITATED
            rashiIdx in graha.ownRashiIndices -> PlanetaryDignity.OWN_SIGN
            else -> PlanetaryDignity.NEUTRAL
        }

        return PlanetaryPosition(
            graha = graha,
            siderealLongitudeDeg = lon,
            rashi = rashi,
            degreeInRashi = degInRashi,
            nakshatraIndex = nakIdx,
            nakshatraName = nakName,
            nakshatraPada = pada,
            dailySpeedDeg = dailySpeed,
            isRetrograde = isRetro,
            dignity = dignity,
            rashiProgressFraction = (degInRashi / 30.0).toFloat().coerceIn(0f, 1f)
        )
    }

    private fun computeAspects(positions: List<PlanetaryPosition>): List<PlanetaryAspectLink> {
        val links = mutableListOf<PlanetaryAspectLink>()
        for (i in positions.indices) {
            for (j in i + 1 until positions.size) {
                val p1 = positions[i]
                val p2 = positions[j]
                // Skip trivial permanent Rahu-Ketu 180° axis clutter from general aspect list
                if ((p1.graha == Navagraha.RAHU && p2.graha == Navagraha.KETU) ||
                    (p1.graha == Navagraha.KETU && p2.graha == Navagraha.RAHU)
                ) {
                    continue
                }
                val sep = angularSeparationDeg(p1.siderealLongitudeDeg, p2.siderealLongitudeDeg)
                val matchedKind = when {
                    abs(sep - 0.0) <= 9.0 -> PlanetaryAspectKind.CONJUNCTION
                    abs(sep - 180.0) <= 8.0 -> PlanetaryAspectKind.OPPOSITION
                    abs(sep - 120.0) <= 7.0 -> PlanetaryAspectKind.TRINE
                    abs(sep - 90.0) <= 6.0 -> PlanetaryAspectKind.SQUARE
                    else -> null
                }
                if (matchedKind != null) {
                    links += PlanetaryAspectLink(
                        first = p1.graha,
                        second = p2.graha,
                        kind = matchedKind,
                        orbDeg = abs(sep - matchedKind.targetAngleDeg)
                    )
                }
            }
        }
        return links.sortedBy { it.orbDeg }.take(10)
    }

    internal fun siderealLongitudeDeg(graha: Navagraha, jd: Double): Double {
        val d = jd - 2451545.0 // Days since J2000.0
        val ayanamsa = lahiriAyanamsaDeg(jd)
        val tropical = when (graha) {
            Navagraha.SURYA -> tropicalSunLongitudeDeg(d)
            Navagraha.CHANDRA -> tropicalMoonLongitudeDeg(d)
            Navagraha.BUDHA -> geocentricPlanetLongitudeDeg(MERCURY_ORBIT, d)
            Navagraha.SHUKRA -> geocentricPlanetLongitudeDeg(VENUS_ORBIT, d)
            Navagraha.MANGALA -> geocentricPlanetLongitudeDeg(MARS_ORBIT, d)
            Navagraha.GURU -> geocentricPlanetLongitudeDeg(JUPITER_ORBIT, d)
            Navagraha.SHANI -> geocentricPlanetLongitudeDeg(SATURN_ORBIT, d)
            Navagraha.RAHU -> tropicalRahuLongitudeDeg(d)
            Navagraha.KETU -> normalize360(tropicalRahuLongitudeDeg(d) + 180.0)
        }
        return normalize360(tropical - ayanamsa)
    }

    private fun tropicalSunLongitudeDeg(d: Double): Double {
        val g = normalize360(357.5291092 + 0.98560028 * d) * DEG2RAD
        val q = normalize360(280.46646 + 0.98564736 * d)
        return normalize360(q + 1.914602 * sin(g) + 0.019993 * sin(2.0 * g))
    }

    private fun tropicalMoonLongitudeDeg(d: Double): Double {
        val lPrime = normalize360(218.3164477 + 13.17639648 * d)
        val mMoon = normalize360(134.9633964 + 13.06499295 * d) * DEG2RAD
        val mSun = normalize360(357.5291092 + 0.98560028 * d) * DEG2RAD
        val dElong = normalize360(297.8501921 + 12.19074912 * d) * DEG2RAD
        val fArg = normalize360(93.2720950 + 13.22935024 * d) * DEG2RAD
        val correction = 6.288774 * sin(mMoon) +
            1.274027 * sin(2.0 * dElong - mMoon) +
            0.658314 * sin(2.0 * dElong) +
            0.213618 * sin(2.0 * mMoon) -
            0.185116 * sin(mSun) -
            0.114332 * sin(2.0 * fArg)
        return normalize360(lPrime + correction)
    }

    private fun tropicalRahuLongitudeDeg(d: Double): Double {
        // Mean ascending lunar node regresses ~0.05295377 deg/day
        return normalize360(125.04452 - 0.0529537648 * d)
    }

    private fun geocentricPlanetLongitudeDeg(planet: OrbitElements, d: Double): Double {
        val (xe, ye) = heliocentricXy(EARTH_ORBIT, d)
        val (xp, yp) = heliocentricXy(planet, d)
        return normalize360(atan2(yp - ye, xp - xe) * RAD2DEG)
    }

    private fun heliocentricXy(orbit: OrbitElements, d: Double): Pair<Double, Double> {
        val meanLon = normalize360(orbit.l0Deg + orbit.dailyMotionDeg * d)
        val meanAnomalyDeg = normalize360(meanLon - orbit.perihelionDeg)
        val m = meanAnomalyDeg * DEG2RAD
        val e = orbit.eccentricity
        // Two-iteration Kepler equation solver E - e*sin(E) = M
        var eccentric = m + e * sin(m) * (1.0 + e * cos(m))
        repeat(2) {
            val delta = (eccentric - e * sin(eccentric) - m) / (1.0 - e * cos(eccentric))
            eccentric -= delta
        }
        val cosE = cos(eccentric)
        val sinE = sin(eccentric)
        val trueAnomaly = atan2(sqrt(1.0 - e * e) * sinE, cosE - e)
        val radius = orbit.semiMajorAxisAu * (1.0 - e * cosE)
        val helioLonRad = (orbit.perihelionDeg * DEG2RAD) + trueAnomaly
        return (radius * cos(helioLonRad)) to (radius * sin(helioLonRad))
    }

    private fun lahiriAyanamsaDeg(jd: Double): Double {
        val yearsFromJ2000 = (jd - 2451545.0) / 365.25
        return 23.8530556 + 0.013968878 * yearsFromJ2000
    }

    private fun julianDayUtc(year: Int, month: Int, day: Int, hourUtc: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) +
            floor(30.6001 * (m + 1)) +
            day + (hourUtc / 24.0) + b - 1524.5
    }

    private fun normalize360(deg: Double): Double {
        var x = deg % 360.0
        if (x < 0.0) x += 360.0
        return x
    }

    private fun signedAngleDelta(fromDeg: Double, toDeg: Double): Double {
        var diff = (toDeg - fromDeg) % 360.0
        if (diff > 180.0) diff -= 360.0
        if (diff < -180.0) diff += 360.0
        return diff
    }

    private fun angularSeparationDeg(aDeg: Double, bDeg: Double): Double {
        val diff = abs(normalize360(aDeg) - normalize360(bDeg))
        return if (diff > 180.0) 360.0 - diff else diff
    }
}
