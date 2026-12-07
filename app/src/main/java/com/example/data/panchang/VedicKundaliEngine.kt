package com.example.data.panchang

import com.example.data.holidays.PanchangLocalization
import com.example.localization.IndianLanguage
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class KundaliChartStyle(val title: String, val subtitle: String) {
    NORTH_INDIAN("North Indian", "Diamond Lagna Kundali"),
    SOUTH_INDIAN("South Indian", "Fixed Rashi Square"),
    EAST_ODIA("East / Odia", "Traditional Odia-Bengali Chakram")
}

data class VedicCityPreset(
    val name: String,
    val state: String,
    val latitude: Double,
    val longitude: Double
)

enum class VedicGraha(
    val displayName: String,
    val shortCode: String,
    val sanskritName: String
) {
    SUN("Sun", "Su", "Surya"),
    MOON("Moon", "Mo", "Chandra"),
    MARS("Mars", "Ma", "Mangala"),
    MERCURY("Mercury", "Me", "Budha"),
    JUPITER("Jupiter", "Ju", "Guru"),
    VENUS("Venus", "Ve", "Shukra"),
    SATURN("Saturn", "Sa", "Shani"),
    RAHU("Rahu", "Ra", "Rahu"),
    KETU("Ketu", "Ke", "Ketu")
}

data class VedicPlanetPosition(
    val graha: VedicGraha,
    val siderealLongitude: Double,
    val rashiIndex: Int,
    val rashiName: String,
    val degreeInRashi: Double,
    val nakshatraIndex: Int,
    val nakshatraName: String,
    val pada: Int,
    val houseFromLagna: Int
)

data class BirthChartResult(
    val personName: String,
    val birthDateIso: String,
    val birthTimeLabel: String,
    val city: VedicCityPreset,
    val lagnaRashiIndex: Int,
    val lagnaRashiName: String,
    val lagnaDegreeInRashi: Double,
    val moonRashiIndex: Int,
    val moonRashiName: String,
    val moonNakshatraIndex: Int,
    val moonNakshatraName: String,
    val moonPada: Int,
    val ayanamsaDeg: Double,
    val planets: List<VedicPlanetPosition>
)

data class AshtakootaFactor(
    val name: String,
    val sanskritName: String,
    val obtained: Double,
    val maximum: Double,
    val summary: String
)

data class AshtakootaMatchResult(
    val brideRashiName: String,
    val brideNakshatraName: String,
    val groomRashiName: String,
    val groomNakshatraName: String,
    val totalScore: Double,
    val maxScore: Double,
    val verdict: String,
    val guidance: String,
    val factors: List<AshtakootaFactor>
)

/**
 * Computes Lahiri-ayanamsa Sidereal Vedic Kundali (Lagna + Navagraha positions, Rashi, Nakshatra,
 * Pada, and House placements) plus 36-point Ashtakoota Guna Milan compatibility matching.
 */
object VedicKundaliEngine {

    private const val J2000_JD = 2451545.0
    private const val IST_OFFSET_HOURS = 5.5

    val CITY_PRESETS: List<VedicCityPreset> = listOf(
        VedicCityPreset("Bhubaneswar", "Odisha", 20.2961, 85.8245),
        VedicCityPreset("Puri", "Odisha", 19.8135, 85.8312),
        VedicCityPreset("Cuttack", "Odisha", 20.4625, 85.8830),
        VedicCityPreset("New Delhi", "Delhi", 28.6139, 77.2090),
        VedicCityPreset("Mumbai", "Maharashtra", 19.0760, 72.8777),
        VedicCityPreset("Kolkata", "West Bengal", 22.5726, 88.3639),
        VedicCityPreset("Chennai", "Tamil Nadu", 13.0827, 80.2707),
        VedicCityPreset("Bengaluru", "Karnataka", 12.9716, 77.5946),
        VedicCityPreset("Varanasi", "Uttar Pradesh", 25.3176, 82.9739),
        VedicCityPreset("Hyderabad", "Telangana", 17.3850, 78.4867),
        VedicCityPreset("Ahmedabad", "Gujarat", 23.0225, 72.5714),
        VedicCityPreset("Jaipur", "Rajasthan", 26.9124, 75.7873),
        VedicCityPreset("Guwahati", "Assam", 26.1445, 91.7362),
        VedicCityPreset("Kochi", "Kerala", 9.9312, 76.2673)
    )

    fun computeBirthChart(
        personName: String,
        year: Int,
        monthOneBased: Int,
        day: Int,
        hour24: Int,
        minute: Int,
        city: VedicCityPreset,
        language: IndianLanguage
    ): BirthChartResult {
        val safeMonth = monthOneBased.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, 31)
        val safeHour = hour24.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)

        val utcHours = (safeHour + safeMinute / 60.0) - IST_OFFSET_HOURS
        val jd = gregorianToJulianDay(year, safeMonth, safeDay) + (utcHours / 24.0)
        val d = jd - J2000_JD
        val tCenturies = d / 36525.0

        // Lahiri Chitra Paksha Ayanamsa
        val ayanamsa = 23.853 + 0.013969 * (d / 365.25)

        // Obliquity of the ecliptic
        val obliquityDeg = 23.439291 - 0.0130042 * tCenturies
        val oblRad = Math.toRadians(obliquityDeg)

        // Greenwich Mean Sidereal Time & Local Sidereal Time
        val gmstDeg = normalizeDeg(280.46061837 + 360.98564736629 * d + 0.000387933 * tCenturies * tCenturies)
        val lstDeg = normalizeDeg(gmstDeg + city.longitude)
        val lstRad = Math.toRadians(lstDeg)
        val latRad = Math.toRadians(city.latitude)

        // Tropical Ascendant (Lagna) formula: tan(asc) = cos(LST) / -(sin(LST)*cos(eps) + tan(lat)*sin(eps))
        val ascRad = atan2(
            cos(lstRad),
            -(sin(lstRad) * cos(oblRad) + tan(latRad) * sin(oblRad))
        )
        val ascTropicalDeg = normalizeDeg(Math.toDegrees(ascRad))
        val lagnaSidereal = normalizeDeg(ascTropicalDeg - ayanamsa)
        val lagnaRashiIdx = floor(lagnaSidereal / 30.0).toInt().coerceIn(0, 11)
        val lagnaDegree = lagnaSidereal % 30.0

        // Sun tropical longitude
        val sunM = normalizeDeg(357.5291 + 0.98560028 * d)
        val sunMRad = Math.toRadians(sunM)
        val sunL0 = normalizeDeg(280.4665 + 0.98564736 * d)
        val sunTropical = normalizeDeg(
            sunL0 + 1.9148 * sin(sunMRad) + 0.0200 * sin(2.0 * sunMRad) + 0.0003 * sin(3.0 * sunMRad)
        )

        // Moon tropical longitude
        val moonL = normalizeDeg(218.3165 + 13.17639648 * d)
        val moonM = normalizeDeg(134.9634 + 13.06499295 * d)
        val moonD = normalizeDeg(297.8502 + 12.19074912 * d)
        val moonF = normalizeDeg(93.2721 + 13.22935024 * d)
        val moonTropical = normalizeDeg(
            moonL +
                6.2888 * sin(Math.toRadians(moonM)) +
                1.2740 * sin(Math.toRadians(2.0 * moonD - moonM)) +
                0.6583 * sin(Math.toRadians(2.0 * moonD)) +
                0.2136 * sin(Math.toRadians(2.0 * moonM)) -
                0.1851 * sin(sunMRad) -
                0.1143 * sin(Math.toRadians(2.0 * moonF))
        )

        // Geocentric ecliptic longitudes for classical Grahas (Keplerian heliocentric -> geocentric projection)
        val earthLonRad = Math.toRadians(normalizeDeg(sunTropical + 180.0))
        val marsTropical = geocentricLongitude(
            meanLon0 = 355.4533, dailyMotion = 0.52402068, perihelionLon = 336.0408, ecc = 0.0934, semiMajor = 1.5237, d = d, earthLonRad = earthLonRad
        )
        val mercuryTropical = geocentricLongitude(
            meanLon0 = 252.2509, dailyMotion = 4.09233445, perihelionLon = 77.4561, ecc = 0.2056, semiMajor = 0.3871, d = d, earthLonRad = earthLonRad
        )
        val jupiterTropical = geocentricLongitude(
            meanLon0 = 34.4044, dailyMotion = 0.08308529, perihelionLon = 14.7539, ecc = 0.0484, semiMajor = 5.2026, d = d, earthLonRad = earthLonRad
        )
        val venusTropical = geocentricLongitude(
            meanLon0 = 181.9798, dailyMotion = 1.60213034, perihelionLon = 131.5329, ecc = 0.0068, semiMajor = 0.7233, d = d, earthLonRad = earthLonRad
        )
        val saturnTropical = geocentricLongitude(
            meanLon0 = 49.9443, dailyMotion = 0.03344414, perihelionLon = 92.4319, ecc = 0.0542, semiMajor = 9.5549, d = d, earthLonRad = earthLonRad
        )
        // Mean lunar ascending node (Rahu) and descending node (Ketu)
        val rahuTropical = normalizeDeg(125.04452 - 0.05295376 * d)
        val ketuTropical = normalizeDeg(rahuTropical + 180.0)

        val tropicalMap = listOf(
            VedicGraha.SUN to sunTropical,
            VedicGraha.MOON to moonTropical,
            VedicGraha.MARS to marsTropical,
            VedicGraha.MERCURY to mercuryTropical,
            VedicGraha.JUPITER to jupiterTropical,
            VedicGraha.VENUS to venusTropical,
            VedicGraha.SATURN to saturnTropical,
            VedicGraha.RAHU to rahuTropical,
            VedicGraha.KETU to ketuTropical
        )

        val nakshatraSpan = 360.0 / 27.0
        val padaSpan = nakshatraSpan / 4.0

        val planetPositions = tropicalMap.map { (graha, tropLon) ->
            val sidLon = normalizeDeg(tropLon - ayanamsa)
            val rashiIdx = floor(sidLon / 30.0).toInt().coerceIn(0, 11)
            val degInRashi = sidLon % 30.0
            val nakIdx = floor(sidLon / nakshatraSpan).toInt().coerceIn(0, 26)
            val pada = (floor((sidLon % nakshatraSpan) / padaSpan).toInt() + 1).coerceIn(1, 4)
            val house = ((rashiIdx - lagnaRashiIdx + 12) % 12) + 1
            VedicPlanetPosition(
                graha = graha,
                siderealLongitude = sidLon,
                rashiIndex = rashiIdx,
                rashiName = "${VedicRashi.entries[rashiIdx].sanskritName} (${VedicRashi.entries[rashiIdx].englishName})",
                degreeInRashi = degInRashi,
                nakshatraIndex = nakIdx,
                nakshatraName = PanchangLocalization.nakshatraName(language.code, nakIdx),
                pada = pada,
                houseFromLagna = house
            )
        }

        val moonPos = planetPositions.first { it.graha == VedicGraha.MOON }
        return BirthChartResult(
            personName = personName.ifBlank { "Janma Patrika" },
            birthDateIso = "%04d-%02d-%02d".format(year, safeMonth, safeDay),
            birthTimeLabel = "%02d:%02d IST".format(safeHour, safeMinute),
            city = city,
            lagnaRashiIndex = lagnaRashiIdx,
            lagnaRashiName = "${VedicRashi.entries[lagnaRashiIdx].sanskritName} (${VedicRashi.entries[lagnaRashiIdx].englishName})",
            lagnaDegreeInRashi = lagnaDegree,
            moonRashiIndex = moonPos.rashiIndex,
            moonRashiName = moonPos.rashiName,
            moonNakshatraIndex = moonPos.nakshatraIndex,
            moonNakshatraName = moonPos.nakshatraName,
            moonPada = moonPos.pada,
            ayanamsaDeg = ayanamsa,
            planets = planetPositions
        )
    }

    /**
     * Computes traditional 36-point Ashtakoota Guna Milan compatibility from Bride & Groom Rashi & Nakshatra.
     */
    fun computeAshtakootaMatch(
        brideRashiIndex: Int,
        brideNakshatraIndex: Int,
        groomRashiIndex: Int,
        groomNakshatraIndex: Int,
        language: IndianLanguage
    ): AshtakootaMatchResult {
        val bRashi = brideRashiIndex.coerceIn(0, 11)
        val gRashi = groomRashiIndex.coerceIn(0, 11)
        val bNak = brideNakshatraIndex.coerceIn(0, 26)
        val gNak = groomNakshatraIndex.coerceIn(0, 26)

        // 1. Varna (Max 1): Brahmin(3) > Kshatriya(2) > Vaishya(1) > Shudra(0)
        val varnaRank = intArrayOf(2, 1, 0, 3, 2, 1, 0, 3, 2, 1, 0, 3)
        val varnaScore = if (varnaRank[gRashi] >= varnaRank[bRashi]) 1.0 else 0.0

        // 2. Vashya (Max 2): 0=Chatushpada, 1=Manava, 2=Jalachara, 3=Vanachara, 4=Keeta
        val vashyaGroup = intArrayOf(0, 0, 1, 2, 3, 1, 1, 4, 0, 2, 1, 2)
        val vashyaScore = when {
            vashyaGroup[bRashi] == vashyaGroup[gRashi] -> 2.0
            (vashyaGroup[bRashi] == 1 && vashyaGroup[gRashi] in setOf(0, 2)) ||
                (vashyaGroup[gRashi] == 1 && vashyaGroup[bRashi] in setOf(0, 2)) -> 1.0
            else -> 0.5
        }

        // 3. Tara (Max 3): Remainder of count from Bride to Groom & Groom to Bride mod 9
        val taraFromBride = ((gNak - bNak + 27) % 27) % 9
        val taraFromGroom = ((bNak - gNak + 27) % 27) % 9
        val badTaras = setOf(2, 4, 6) // Vipat, Pratyak, Naidhana (0-indexed: 2, 4, 6)
        val taraScore = when {
            taraFromBride !in badTaras && taraFromGroom !in badTaras -> 3.0
            taraFromBride !in badTaras || taraFromGroom !in badTaras -> 1.5
            else -> 0.0
        }

        // 4. Yoni (Max 4): 14 animal archetypes across 27 Nakshatras
        val yoniAnimals = intArrayOf(
            0, 1, 2, 3, 3, 4, 5, 2, 5, 6, 6, 7, 8, 9, 8, 9, 10, 10, 4, 11, 12, 11, 13, 0, 13, 7, 1
        )
        val enemyPairs = setOf(0 to 8, 1 to 13, 2 to 11, 3 to 12, 4 to 10, 5 to 6, 7 to 9)
        val bYoni = yoniAnimals[bNak]
        val gYoni = yoniAnimals[gNak]
        val isEnemyYoni = enemyPairs.any { (a, b) -> (bYoni == a && gYoni == b) || (bYoni == b && gYoni == a) }
        val yoniScore = when {
            bYoni == gYoni -> 4.0
            isEnemyYoni -> 0.0
            (bYoni + gYoni) % 3 == 0 -> 3.0
            else -> 2.0
        }

        // 5. Graha Maitri (Max 5): Rashi lords 0=Mars,1=Venus,2=Mercury,3=Moon,4=Sun,5=Jupiter,6=Saturn
        val rashiLord = intArrayOf(0, 1, 2, 3, 4, 2, 1, 0, 5, 6, 6, 5)
        val friends = mapOf(
            0 to setOf(4, 3, 5),
            1 to setOf(2, 6),
            2 to setOf(4, 1),
            3 to setOf(4, 2),
            4 to setOf(3, 0, 5),
            5 to setOf(4, 3, 0),
            6 to setOf(2, 1)
        )
        val bLord = rashiLord[bRashi]
        val gLord = rashiLord[gRashi]
        val bLikesG = gLord in (friends[bLord] ?: emptySet())
        val gLikesB = bLord in (friends[gLord] ?: emptySet())
        val maitriScore = when {
            bLord == gLord -> 5.0
            bLikesG && gLikesB -> 5.0
            bLikesG || gLikesB -> 4.0
            else -> 1.0
        }

        // 6. Gana (Max 6): 0=Deva, 1=Manushya, 2=Rakshasa
        val ganaTable = intArrayOf(
            0, 1, 2, 1, 0, 1, 0, 0, 2, 2, 1, 1, 0, 2, 0, 2, 0, 2, 2, 1, 1, 0, 2, 2, 1, 1, 0
        )
        val bGana = ganaTable[bNak]
        val gGana = ganaTable[gNak]
        val ganaScore = when {
            bGana == gGana -> 6.0
            (bGana == 0 && gGana == 1) || (bGana == 1 && gGana == 0) -> 5.0
            bGana == 0 && gGana == 2 -> 1.0
            else -> 0.0
        }

        // 7. Bhakoot (Max 7): Relative Rashi distance (1-based)
        val rashiDist = ((gRashi - bRashi + 12) % 12) + 1
        val doshaDistances = setOf(2, 12, 5, 9, 6, 8)
        val bhakootScore = if (rashiDist !in doshaDistances) 7.0 else 0.0

        // 8. Nadi (Max 8): 0=Adi, 1=Madhya, 2=Antya (same Nadi = 0, different Nadi = 8)
        val nadiTable = intArrayOf(
            0, 1, 2, 2, 1, 0, 0, 1, 2, 2, 1, 0, 0, 1, 2, 2, 1, 0, 0, 1, 2, 2, 1, 0, 0, 1, 2
        )
        val nadiScore = if (nadiTable[bNak] != nadiTable[gNak]) 8.0 else 0.0

        val factors = listOf(
            AshtakootaFactor("Varna", "वर्ण", varnaScore, 1.0, "Spiritual & temperament harmony"),
            AshtakootaFactor("Vashya", "वश्य", vashyaScore, 2.0, "Mutual attraction & influence"),
            AshtakootaFactor("Tara", "तारा", taraScore, 3.0, "Health, longevity & fortune"),
            AshtakootaFactor("Yoni", "योनि", yoniScore, 4.0, "Emotional & instinctive bond"),
            AshtakootaFactor("Graha Maitri", "ग्रह मैत्री", maitriScore, 5.0, "Mental friendship of Rashi lords"),
            AshtakootaFactor("Gana", "गण", ganaScore, 6.0, "Nature & lifestyle alignment"),
            AshtakootaFactor("Bhakoot", "भकूट", bhakootScore, 7.0, "Family prosperity & continuity"),
            AshtakootaFactor("Nadi", "नाड़ी", nadiScore, 8.0, if (nadiScore == 0.0) "Same Nadi — consult Pandit for exception" else "Distinct Nadi — excellent vitality")
        )
        val total = factors.sumOf { it.obtained }
        val (verdict, guidance) = when {
            total >= 28.0 -> "Uttam Milan (Excellent)" to "Strong auspicious alignment across emotional, planetary, and family dimensions."
            total >= 21.0 -> "Shubh Milan (Very Good)" to "Well-balanced traditional match suitable for marriage after confirming Lagna & Manglik balance."
            total >= 18.0 -> "Madhyam Milan (Acceptable)" to "Meets the traditional 18-point threshold; review Bhakoot/Nadi nuances with a local Pandit."
            else -> "Low Guna Score" to "Below the classical 18-Guna threshold; detailed full-chart Kundali review is recommended."
        }

        return AshtakootaMatchResult(
            brideRashiName = "${VedicRashi.entries[bRashi].sanskritName} (${VedicRashi.entries[bRashi].englishName})",
            brideNakshatraName = PanchangLocalization.nakshatraName(language.code, bNak),
            groomRashiName = "${VedicRashi.entries[gRashi].sanskritName} (${VedicRashi.entries[gRashi].englishName})",
            groomNakshatraName = PanchangLocalization.nakshatraName(language.code, gNak),
            totalScore = total,
            maxScore = 36.0,
            verdict = verdict,
            guidance = guidance,
            factors = factors
        )
    }

    private fun geocentricLongitude(
        meanLon0: Double,
        dailyMotion: Double,
        perihelionLon: Double,
        ecc: Double,
        semiMajor: Double,
        d: Double,
        earthLonRad: Double
    ): Double {
        val meanLon = normalizeDeg(meanLon0 + dailyMotion * d)
        val meanAnomRad = Math.toRadians(normalizeDeg(meanLon - perihelionLon))
        val eqCenterDeg = Math.toDegrees(2.0 * ecc * sin(meanAnomRad) + 1.25 * ecc * ecc * sin(2.0 * meanAnomRad))
        val helioLonRad = Math.toRadians(normalizeDeg(meanLon + eqCenterDeg))
        val r = semiMajor * (1.0 - ecc * cos(meanAnomRad))
        val x = r * cos(helioLonRad) - cos(earthLonRad)
        val y = r * sin(helioLonRad) - sin(earthLonRad)
        return normalizeDeg(Math.toDegrees(atan2(y, x)))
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
        return floor(365.25 * (y + 4716)) +
            floor(30.6001 * (m + 1)) +
            day + b - 1524.5
    }

    private fun normalizeDeg(angle: Double): Double {
        val m = angle % 360.0
        return if (m < 0.0) m + 360.0 else m
    }
}
