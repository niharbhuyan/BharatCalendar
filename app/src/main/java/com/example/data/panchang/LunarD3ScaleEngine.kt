package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.localization.IndianLanguage
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class LunarPhaseStage(
    val englishLabel: String,
    val hindiLabel: String,
    val symbol: String
) {
    NEW_MOON_AMAVASYA("New Moon (Amavasya)", "अमावस्या (नवचन्द्र)", "🌑"),
    WAXING_CRESCENT("Waxing Crescent (Shukla)", "शुक्ल बालचन्द्र", "🌒"),
    FIRST_QUARTER_ASHTAMI("First Quarter (Shukla Ashtami)", "शुक्ल अष्टमी (अर्धचन्द्र)", "🌓"),
    WAXING_GIBBOUS("Waxing Gibbous (Shukla)", "शुक्ल वृद्धिंगत चन्द्र", "🌔"),
    FULL_MOON_PURNIMA("Full Moon (Purnima)", "पूर्णिमा (पूर्णचन्द्र)", "🌕"),
    WANING_GIBBOUS("Waning Gibbous (Krishna)", "कृष्ण घटता चन्द्र", "🌖"),
    LAST_QUARTER_ASHTAMI("Last Quarter (Krishna Ashtami)", "कृष्ण अष्टमी (अर्धचन्द्र)", "🌗"),
    WANING_CRESCENT("Waning Crescent (Krishna)", "कृष्ण क्षीण चन्द्र", "🌘");

    fun localizedLabel(languageCode: String): String =
        if (languageCode.lowercase() == "hi" || languageCode.lowercase() == "sa" || languageCode.lowercase() == "mr" || languageCode.lowercase() == "ne") {
            hindiLabel
        } else {
            englishLabel
        }
}

enum class LunarMilestoneType(
    val shortBadge: String,
    val englishTitle: String
) {
    PURNIMA("Purnima", "Full Moon (Purnima)"),
    AMAVASYA("Amavasya", "New Moon (Amavasya)"),
    SHUKLA_EKADASHI("Shukla 11", "Shukla Ekadashi"),
    KRISHNA_EKADASHI("Krishna 11", "Krishna Ekadashi"),
    SHUKLA_ASHTAMI("Shukla 8", "First Quarter (Ashtami)"),
    KRISHNA_ASHTAMI("Krishna 8", "Last Quarter (Ashtami)")
}

data class LunarPhaseDayNode(
    val year: Int,
    val monthOneBased: Int,
    val dayOfMonth: Int,
    val dateIso: String,
    val elongationDeg: Double,
    val illuminationFraction: Double,
    val illuminationPercent: Int,
    val synodicProgress: Double,
    val tithiIndexZeroBased: Int,
    val pakshaDayNumber: Int,
    val isShuklaPaksha: Boolean,
    val tithiName: String,
    val pakshaName: String,
    val hinduMasaName: String,
    val nakshatraName: String,
    val phaseStage: LunarPhaseStage,
    val milestoneType: LunarMilestoneType?
)

data class D3Point(
    val x: Float,
    val y: Float
)

data class D3CubicSegment(
    val p0: D3Point,
    val c1: D3Point,
    val c2: D3Point,
    val p1: D3Point
)

data class LunarMonthCycleSeries(
    val year: Int,
    val monthOneBased: Int,
    val daysInMonth: Int,
    val nodes: List<LunarPhaseDayNode>,
    val selectedNode: LunarPhaseDayNode,
    val milestones: List<LunarPhaseDayNode>,
    val svgCurvePathD: String,
    val svgAreaPathD: String,
    val svgMoonTerminatorPathD: String
)

/**
 * Data-Driven Documents (D3) scale, curve interpolation (`d3.scaleLinear`, `d3.curveMonotoneX`),
 * and spherical lunar terminator projection engine that maps lunar month calendar dates (`1..daysInMonth`)
 * to astronomical moon phase angles, illumination percentages, and Tithi milestones.
 */
object LunarD3ScaleEngine {

    private const val J2000_JD = 2451545.0
    private const val SYNODIC_MONTH_DAYS = 29.530588853

    /**
     * D3-compatible continuous linear scale (`d3.scaleLinear().domain([d0, d1]).range([r0, r1])`)
     * with bidirectional `.scale(value)` and `.invert(output)` plus `.ticks(count)`.
     */
    class D3LinearScale(
        val domainMin: Double,
        val domainMax: Double,
        val rangeMin: Float,
        val rangeMax: Float,
        private val clamp: Boolean = true
    ) {
        fun scale(domainValue: Double): Float {
            val span = domainMax - domainMin
            if (abs(span) < 1e-9) return rangeMin
            val rawRatio = (domainValue - domainMin) / span
            val ratio = if (clamp) rawRatio.coerceIn(0.0, 1.0) else rawRatio
            return (rangeMin + ratio * (rangeMax - rangeMin)).toFloat()
        }

        fun invert(rangeValue: Float): Double {
            val span = rangeMax - rangeMin
            if (abs(span) < 1e-6f) return domainMin
            val rawRatio = ((rangeValue - rangeMin) / span).toDouble()
            val ratio = if (clamp) rawRatio.coerceIn(0.0, 1.0) else rawRatio
            return domainMin + ratio * (domainMax - domainMin)
        }

        fun ticks(count: Int): List<Double> {
            val safeCount = count.coerceAtLeast(2)
            val step = (domainMax - domainMin) / (safeCount - 1).toDouble()
            return (0 until safeCount).map { idx -> domainMin + idx * step }
        }
    }

    /**
     * Computes the exact sun-moon ecliptic elongation angle (`0°..360°`) at local Indian Standard Time
     * morning sunrise/noon for the given Gregorian calendar date.
     * - `0°` = Amavasya (New Moon, 0% illuminated)
     * - `90°` = Shukla Ashtami / First Quarter (50% illuminated, waxing)
     * - `180°` = Purnima (Full Moon, 100% illuminated)
     * - `270°` = Krishna Ashtami / Last Quarter (50% illuminated, waning)
     */
    fun computeElongationDeg(year: Int, monthOneBased: Int, day: Int): Double {
        val jd = gregorianToJulianDay(year, monthOneBased, day) + 0.02 // ~06:00 IST in UTC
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

        return normalizeDeg(moonTropicalLon - sunTropicalLon)
    }

    /**
     * Converts sun-moon elongation (`0°..360°`) into the illuminated disc fraction (`0.0..1.0`).
     */
    fun illuminationFractionFromElongation(elongationDeg: Double): Double {
        val rad = Math.toRadians(normalizeDeg(elongationDeg))
        return ((1.0 - cos(rad)) / 2.0).coerceIn(0.0, 1.0)
    }

    /**
     * Classifies the lunar phase stage from the sun-moon elongation angle (`0°..360°`) and Tithi index (`0..29`).
     */
    fun classifyPhaseStage(elongationDeg: Double, tithiIndexZeroBased: Int): LunarPhaseStage {
        val norm = normalizeDeg(elongationDeg)
        return when {
            tithiIndexZeroBased == 29 || norm < 12.0 || norm >= 348.0 ->
                LunarPhaseStage.NEW_MOON_AMAVASYA
            tithiIndexZeroBased == 14 || norm in 168.0..192.0 ->
                LunarPhaseStage.FULL_MOON_PURNIMA
            tithiIndexZeroBased in 6..7 || norm in 78.0..102.0 ->
                LunarPhaseStage.FIRST_QUARTER_ASHTAMI
            tithiIndexZeroBased in 21..22 || norm in 258.0..282.0 ->
                LunarPhaseStage.LAST_QUARTER_ASHTAMI
            norm < 90.0 ->
                LunarPhaseStage.WAXING_CRESCENT
            norm < 180.0 ->
                LunarPhaseStage.WAXING_GIBBOUS
            norm < 270.0 ->
                LunarPhaseStage.WANING_GIBBOUS
            else ->
                LunarPhaseStage.WANING_CRESCENT
        }
    }

    /**
     * Builds the complete lunar month series for [year] and [monthOneBased], mapping every calendar
     * date (`1..daysInMonth`) to its moon phase, illumination percentage, Tithi, Paksha, and D3 SVG/Canvas paths.
     */
    fun buildLunarMonthSeries(
        year: Int,
        monthOneBased: Int,
        selectedDayOfMonth: Int,
        language: IndianLanguage,
        state: IndianState = IndianState.ALL_INDIA,
        chartWidthPx: Float = 600f,
        chartHeightPx: Float = 220f
    ): LunarMonthCycleSeries {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceIn(28, 31)

        val nodes = (1..daysInMonth).map { day ->
            val panchang = PanchangEngine.computeForDate(
                year = year,
                monthOneBased = monthOneBased,
                day = day,
                language = language,
                state = state
            )
            val elongation = computeElongationDeg(year, monthOneBased, day)
            val tithiIdx = floor(elongation / 12.0).toInt().coerceIn(0, 29)
            val isShukla = tithiIdx < 15
            val pakshaDay = (tithiIdx % 15) + 1
            val illumFraction = illuminationFractionFromElongation(elongation)
            val illumPercent = (illumFraction * 100.0).roundToInt().coerceIn(0, 100)
            val stage = classifyPhaseStage(elongation, tithiIdx)

            val milestone = when (tithiIdx) {
                14 -> LunarMilestoneType.PURNIMA
                29 -> LunarMilestoneType.AMAVASYA
                10 -> LunarMilestoneType.SHUKLA_EKADASHI
                25 -> LunarMilestoneType.KRISHNA_EKADASHI
                7 -> LunarMilestoneType.SHUKLA_ASHTAMI
                22 -> LunarMilestoneType.KRISHNA_ASHTAMI
                else -> null
            }

            LunarPhaseDayNode(
                year = year,
                monthOneBased = monthOneBased,
                dayOfMonth = day,
                dateIso = panchang.dateIso,
                elongationDeg = elongation,
                illuminationFraction = illumFraction,
                illuminationPercent = illumPercent,
                synodicProgress = (elongation / 360.0).coerceIn(0.0, 1.0),
                tithiIndexZeroBased = tithiIdx,
                pakshaDayNumber = pakshaDay,
                isShuklaPaksha = isShukla,
                tithiName = panchang.tithiName,
                pakshaName = panchang.pakshaName,
                hinduMasaName = panchang.hinduMasaName,
                nakshatraName = panchang.nakshatraName,
                phaseStage = stage,
                milestoneType = milestone
            )
        }

        val clampedDay = selectedDayOfMonth.coerceIn(1, daysInMonth)
        val selectedNode = nodes[clampedDay - 1]

        // Ensure Purnima (peak illumination) and Amavasya (minimum illumination) in each half-cycle
        // are always surfaced in the milestones list even if a fast Tithi skips index 14 or 29 at sunrise
        val explicitMilestones = nodes.filter { it.milestoneType != null }.toMutableList()
        val maxNode = nodes.maxByOrNull { it.illuminationFraction }
        if (maxNode != null && explicitMilestones.none { it.milestoneType == LunarMilestoneType.PURNIMA }) {
            explicitMilestones.add(maxNode.copy(milestoneType = LunarMilestoneType.PURNIMA))
        }
        val minNode = nodes.minByOrNull { it.illuminationFraction }
        if (minNode != null && explicitMilestones.none { it.milestoneType == LunarMilestoneType.AMAVASYA }) {
            explicitMilestones.add(minNode.copy(milestoneType = LunarMilestoneType.AMAVASYA))
        }
        val milestones = explicitMilestones
            .distinctBy { it.dayOfMonth }
            .sortedBy { it.dayOfMonth }

        val xScale = D3LinearScale(
            domainMin = 1.0,
            domainMax = daysInMonth.toDouble(),
            rangeMin = 0f,
            rangeMax = chartWidthPx
        )
        val yScale = D3LinearScale(
            domainMin = 0.0,
            domainMax = 1.0,
            rangeMin = chartHeightPx,
            rangeMax = 0f
        )

        val points = nodes.map { node ->
            D3Point(
                x = xScale.scale(node.dayOfMonth.toDouble()),
                y = yScale.scale(node.illuminationFraction)
            )
        }
        val cubicSegments = buildMonotoneCubicSegments(points)
        val svgCurveD = buildSvgLinePathD(points, cubicSegments)
        val svgAreaD = buildSvgAreaPathD(points, cubicSegments, chartHeightPx)
        val svgTerminatorD = buildSvgMoonTerminatorPathD(
            radius = 100f,
            elongationDeg = selectedNode.elongationDeg
        )

        return LunarMonthCycleSeries(
            year = year,
            monthOneBased = monthOneBased,
            daysInMonth = daysInMonth,
            nodes = nodes,
            selectedNode = selectedNode,
            milestones = milestones,
            svgCurvePathD = svgCurveD,
            svgAreaPathD = svgAreaD,
            svgMoonTerminatorPathD = svgTerminatorD
        )
    }

    /**
     * D3 `d3.curveMonotoneX` cubic-Hermite interpolation over ordered 2D data points,
     * guaranteeing no overshooting outside [0%, 100%] illumination bounds.
     */
    fun buildMonotoneCubicSegments(points: List<D3Point>): List<D3CubicSegment> {
        if (points.size < 2) return emptyList()
        val n = points.size
        val dx = FloatArray(n - 1)
        val dy = FloatArray(n - 1)
        val slopes = FloatArray(n - 1)

        for (i in 0 until n - 1) {
            dx[i] = (points[i + 1].x - points[i].x).coerceAtLeast(1e-3f)
            dy[i] = points[i + 1].y - points[i].y
            slopes[i] = dy[i] / dx[i]
        }

        val tangents = FloatArray(n)
        tangents[0] = slopes[0]
        tangents[n - 1] = slopes[n - 2]
        for (i in 1 until n - 1) {
            val s0 = slopes[i - 1]
            val s1 = slopes[i]
            tangents[i] = if (s0 * s1 <= 0f) {
                0f
            } else {
                (s0 + s1) / 2f
            }
        }

        return (0 until n - 1).map { i ->
            val p0 = points[i]
            val p1 = points[i + 1]
            val spanX = dx[i] / 3f
            val c1 = D3Point(x = p0.x + spanX, y = p0.y + tangents[i] * spanX)
            val c2 = D3Point(x = p1.x - spanX, y = p1.y - tangents[i + 1] * spanX)
            D3CubicSegment(p0 = p0, c1 = c1, c2 = c2, p1 = p1)
        }
    }

    fun buildSvgLinePathD(points: List<D3Point>, segments: List<D3CubicSegment>): String {
        if (points.isEmpty()) return ""
        return buildString {
            val first = points.first()
            append(String.format(Locale.US, "M %.2f %.2f", first.x, first.y))
            segments.forEach { seg ->
                append(
                    String.format(
                        Locale.US,
                        " C %.2f %.2f, %.2f %.2f, %.2f %.2f",
                        seg.c1.x,
                        seg.c1.y,
                        seg.c2.x,
                        seg.c2.y,
                        seg.p1.x,
                        seg.p1.y
                    )
                )
            }
        }
    }

    fun buildSvgAreaPathD(
        points: List<D3Point>,
        segments: List<D3CubicSegment>,
        baselineY: Float
    ): String {
        if (points.isEmpty()) return ""
        val lineD = buildSvgLinePathD(points, segments)
        val first = points.first()
        val last = points.last()
        return String.format(
            Locale.US,
            "%s L %.2f %.2f L %.2f %.2f Z",
            lineD,
            last.x,
            baselineY,
            first.x,
            baselineY
        )
    }

    /**
     * Computes an SVG path string (`d="M ... L ... Z"`) representing the illuminated portion of a
     * lunar disc of [radius] centered at `(0, 0)` for sun-moon [elongationDeg] (`0°..360°`),
     * matching D3 orthographic solar terminator geometry.
     */
    fun buildSvgMoonTerminatorPathD(
        radius: Float,
        elongationDeg: Double,
        steps: Int = 36
    ): String {
        val points = computeIlluminatedMoonPolygon(
            centerX = 0f,
            centerY = 0f,
            radius = radius,
            elongationDeg = elongationDeg,
            steps = steps
        )
        if (points.isEmpty()) return ""
        return buildString {
            val first = points.first()
            append(String.format(Locale.US, "M %.2f %.2f", first.x, first.y))
            for (i in 1 until points.size) {
                val pt = points[i]
                append(String.format(Locale.US, " L %.2f %.2f", pt.x, pt.y))
            }
            append(" Z")
        }
    }

    /**
     * Generates the closed 2D polygon vertices of the illuminated lunar hemisphere on a disc centered
     * at ([centerX], [centerY]) with [radius] for the given [elongationDeg] (`0°..360°`).
     *
     * - During **Shukla Paksha** (Waxing, `0°..180°`), the right limb is illuminated and the terminator
     *   sweeps from right (`+R`) to left (`-R`) via `x_term(y) = cos(elongation) * sqrt(R^2 - y^2)`.
     * - During **Krishna Paksha** (Waning, `180°..360°`), the left limb is illuminated and the terminator
     *   sweeps from left (`-R`) to right (`+R`) via `x_term(y) = -cos(elongation) * sqrt(R^2 - y^2)`.
     */
    fun computeIlluminatedMoonPolygon(
        centerX: Float,
        centerY: Float,
        radius: Float,
        elongationDeg: Double,
        steps: Int = 48
    ): List<D3Point> {
        val norm = normalizeDeg(elongationDeg)
        val isWaxing = norm <= 180.0
        val terminatorCos = cos(Math.toRadians(norm)).toFloat()
        val safeSteps = steps.coerceAtLeast(16)
        val vertices = ArrayList<D3Point>((safeSteps + 1) * 2)

        // 1. Outer illuminated limb from top pole (-R) to bottom pole (+R)
        for (i in 0..safeSteps) {
            val t = i.toFloat() / safeSteps.toFloat()
            val yLocal = -radius + 2f * radius * t
            val halfChord = sqrt((radius * radius - yLocal * yLocal).coerceAtLeast(0f))
            val xOuter = if (isWaxing) halfChord else -halfChord
            vertices.add(D3Point(x = centerX + xOuter, y = centerY + yLocal))
        }

        // 2. Inner spherical terminator curve from bottom pole (+R) back to top pole (-R)
        for (i in safeSteps downTo 0) {
            val t = i.toFloat() / safeSteps.toFloat()
            val yLocal = -radius + 2f * radius * t
            val halfChord = sqrt((radius * radius - yLocal * yLocal).coerceAtLeast(0f))
            val xTerm = if (isWaxing) {
                terminatorCos * halfChord
            } else {
                -terminatorCos * halfChord
            }
            vertices.add(D3Point(x = centerX + xTerm, y = centerY + yLocal))
        }

        return vertices
    }

    /**
     * Estimates the number of days from [selectedNode] until the next Purnima (Full Moon)
     * and next Amavasya (New Moon) using the 29.53-day synodic lunar cycle.
     */
    fun estimateDaysToNextPurnimaAndAmavasya(elongationDeg: Double): Pair<Int, Int> {
        val norm = normalizeDeg(elongationDeg)
        val degToPurnima = if (norm <= 180.0) 180.0 - norm else 360.0 - norm + 180.0
        val degToAmavasya = (360.0 - norm) % 360.0
        val daysToPurnima = ((degToPurnima / 360.0) * SYNODIC_MONTH_DAYS).roundToInt()
        val daysToAmavasya = ((degToAmavasya / 360.0) * SYNODIC_MONTH_DAYS).roundToInt()
        return daysToPurnima to daysToAmavasya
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
