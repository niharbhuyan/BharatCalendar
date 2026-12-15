package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.panchang.Navagraha
import com.example.data.panchang.PlanetaryAspectKind
import com.example.data.panchang.PlanetaryPosition
import com.example.data.panchang.PlanetaryTransitSeries
import com.example.data.panchang.VedicPlanetarySnapshot
import com.example.data.panchang.VedicRashi
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

internal fun grahaThemeColor(graha: Navagraha, scheme: ColorScheme): Color = when (graha) {
    Navagraha.SURYA -> scheme.primary
    Navagraha.CHANDRA -> scheme.secondary
    Navagraha.MANGALA -> scheme.error
    Navagraha.BUDHA -> scheme.tertiary
    Navagraha.GURU -> scheme.primary.copy(alpha = 0.85f)
    Navagraha.SHUKRA -> scheme.tertiary.copy(alpha = 0.85f)
    Navagraha.SHANI -> scheme.onSurfaceVariant
    Navagraha.RAHU -> scheme.secondary.copy(alpha = 0.82f)
    Navagraha.KETU -> scheme.outline
}

/**
 * Interactive radial Sidereal Zodiac Wheel (D3-style polar chart) drawn natively on Compose Canvas.
 * Displays 12 Rashi sectors, 27 Nakshatra ticks, aspect chords, and tappable Navagraha nodes.
 */
@Composable
fun ZodiacWheelDiagramCanvas(
    snapshot: VedicPlanetarySnapshot,
    selectedGraha: Navagraha,
    onSelectGraha: (Navagraha) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val textMeasurer = rememberTextMeasurer()
    var lastNodeCenters by remember { mutableStateOf<Map<Navagraha, Offset>>(emptyMap()) }
    val revealProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550),
        label = "zodiac_wheel_reveal"
    )

    val rashiShortNames = remember {
        listOf("Mes", "Vri", "Mit", "Kar", "Sim", "Kan", "Tul", "Vrs", "Dha", "Mak", "Kum", "Mee")
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("vedic_zodiac_wheel_canvas")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(snapshot.dateIso, lastNodeCenters) {
                    detectTapGestures { tapOffset ->
                        val hit = lastNodeCenters.entries
                            .minByOrNull { (_, center) -> hypot(tapOffset.x - center.x, tapOffset.y - center.y) }
                        if (hit != null && hypot(tapOffset.x - hit.value.x, tapOffset.y - hit.value.y) <= 44.dp.toPx()) {
                            onSelectGraha(hit.key)
                        }
                    }
                }
        ) {
            val minDim = minOf(size.width, size.height)
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = minDim * 0.47f
            val rashiInnerRadius = outerRadius * 0.77f
            val nakshatraTickRadius = rashiInnerRadius * 0.92f
            val planetOrbitRadius = rashiInnerRadius * 0.68f
            val innerCoreRadius = rashiInnerRadius * 0.30f

            // 1. Alternating 12 Rashi sector wedges
            for (rashiIdx in 0 until 12) {
                val startDeg = -90f + rashiIdx * 30f
                val isSelectedRashi = snapshot.positionOf(selectedGraha).rashi.indexZeroBased == rashiIdx
                val wedgeColor = when {
                    isSelectedRashi -> scheme.primaryContainer.copy(alpha = 0.65f)
                    rashiIdx % 2 == 0 -> scheme.surfaceContainerHigh.copy(alpha = 0.55f)
                    else -> scheme.surfaceContainerLow.copy(alpha = 0.55f)
                }
                drawArc(
                    color = wedgeColor,
                    startAngle = startDeg,
                    sweepAngle = 30f * revealProgress,
                    useCenter = true,
                    topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                    size = Size(outerRadius * 2f, outerRadius * 2f)
                )
            }

            // Inner cutout disc so Rashi ring reads as a clean celestial annulus
            drawCircle(
                color = scheme.surface,
                radius = rashiInnerRadius,
                center = center
            )

            // Concentric guide rings
            drawCircle(
                color = scheme.outlineVariant,
                radius = outerRadius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = scheme.outlineVariant,
                radius = rashiInnerRadius,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawCircle(
                color = scheme.outlineVariant.copy(alpha = 0.45f),
                radius = planetOrbitRadius,
                center = center,
                style = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            )
            drawCircle(
                color = scheme.primaryContainer.copy(alpha = 0.35f),
                radius = innerCoreRadius,
                center = center
            )
            drawCircle(
                color = scheme.outlineVariant.copy(alpha = 0.6f),
                radius = innerCoreRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // 2. 12 Rashi boundary spokes + Sanskrit short labels
            val labelRadius = (outerRadius + rashiInnerRadius) / 2f
            for (rashiIdx in 0 until 12) {
                val boundaryRad = ((-90.0 + rashiIdx * 30.0) * PI / 180.0)
                drawLine(
                    color = scheme.outlineVariant.copy(alpha = 0.7f),
                    start = Offset(
                        center.x + (rashiInnerRadius * cos(boundaryRad)).toFloat(),
                        center.y + (rashiInnerRadius * sin(boundaryRad)).toFloat()
                    ),
                    end = Offset(
                        center.x + (outerRadius * cos(boundaryRad)).toFloat(),
                        center.y + (outerRadius * sin(boundaryRad)).toFloat()
                    ),
                    strokeWidth = 1.dp.toPx()
                )

                val midRad = ((-90.0 + rashiIdx * 30.0 + 15.0) * PI / 180.0)
                val labelPos = Offset(
                    center.x + (labelRadius * cos(midRad)).toFloat(),
                    center.y + (labelRadius * sin(midRad)).toFloat()
                )
                val isSelectedRashi = snapshot.positionOf(selectedGraha).rashi.indexZeroBased == rashiIdx
                val measured = textMeasurer.measure(
                    text = rashiShortNames[rashiIdx],
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = if (isSelectedRashi) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isSelectedRashi) scheme.primary else scheme.onSurfaceVariant
                    )
                )
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        labelPos.x - measured.size.width / 2f,
                        labelPos.y - measured.size.height / 2f
                    )
                )
            }

            // 3. 27 Nakshatra subtle radial ticks inside the Rashi ring
            for (nakIdx in 0 until 27) {
                val nakRad = ((-90.0 + nakIdx * (360.0 / 27.0)) * PI / 180.0)
                drawLine(
                    color = scheme.outline.copy(alpha = 0.35f),
                    start = Offset(
                        center.x + (nakshatraTickRadius * cos(nakRad)).toFloat(),
                        center.y + (nakshatraTickRadius * sin(nakRad)).toFloat()
                    ),
                    end = Offset(
                        center.x + (rashiInnerRadius * cos(nakRad)).toFloat(),
                        center.y + (rashiInnerRadius * sin(nakRad)).toFloat()
                    ),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // 4. Compute planet coordinates with radial staggering when planets cluster close together
            val sortedPositions = snapshot.positions.sortedBy { it.siderealLongitudeDeg }
            val computedCenters = mutableMapOf<Navagraha, Offset>()
            val placedAngles = mutableListOf<Pair<Double, Int>>()

            sortedPositions.forEach { pos ->
                val closeCount = placedAngles.count { (prevAngle, _) ->
                    val diff = abs(pos.siderealLongitudeDeg - prevAngle)
                    minOf(diff, 360.0 - diff) < 16.0
                }
                val tier = closeCount % 3
                placedAngles += pos.siderealLongitudeDeg to tier
                val radiusOffset = when (tier) {
                    0 -> planetOrbitRadius
                    1 -> planetOrbitRadius * 0.78f
                    else -> planetOrbitRadius * 1.15f.coerceAtMost(rashiInnerRadius * 0.84f)
                }
                val rad = ((-90.0 + pos.siderealLongitudeDeg) * PI / 180.0)
                computedCenters[pos.graha] = Offset(
                    x = center.x + (radiusOffset * cos(rad)).toFloat(),
                    y = center.y + (radiusOffset * sin(rad)).toFloat()
                )
            }
            lastNodeCenters = computedCenters

            // 5. Draw active planetary aspect chords inside the wheel
            snapshot.aspects.forEach { aspect ->
                val p1 = computedCenters[aspect.first] ?: return@forEach
                val p2 = computedCenters[aspect.second] ?: return@forEach
                val touchesSelected = aspect.first == selectedGraha || aspect.second == selectedGraha
                val chordColor = when (aspect.kind) {
                    PlanetaryAspectKind.CONJUNCTION -> scheme.primary
                    PlanetaryAspectKind.TRINE -> scheme.tertiary
                    PlanetaryAspectKind.OPPOSITION -> scheme.error
                    PlanetaryAspectKind.SQUARE -> scheme.secondary
                }.copy(alpha = if (touchesSelected) 0.72f else 0.22f)

                drawLine(
                    color = chordColor,
                    start = p1,
                    end = p2,
                    strokeWidth = if (touchesSelected) 2.dp.toPx() else 1.dp.toPx(),
                    pathEffect = if (aspect.kind == PlanetaryAspectKind.OPPOSITION || aspect.kind == PlanetaryAspectKind.SQUARE) {
                        PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                    } else {
                        null
                    }
                )
            }

            // 6. Draw planet radial degree pointers & tappable circular badges
            snapshot.positions.forEach { pos ->
                val nodeCenter = computedCenters[pos.graha] ?: return@forEach
                val isSelected = pos.graha == selectedGraha
                val grahaColor = grahaThemeColor(pos.graha, scheme)
                val rad = ((-90.0 + pos.siderealLongitudeDeg) * PI / 180.0)

                // Exact sidereal degree tick on inner zodiac ring
                val ringAnchor = Offset(
                    center.x + (rashiInnerRadius * cos(rad)).toFloat(),
                    center.y + (rashiInnerRadius * sin(rad)).toFloat()
                )
                drawLine(
                    color = grahaColor.copy(alpha = if (isSelected) 0.85f else 0.35f),
                    start = nodeCenter,
                    end = ringAnchor,
                    strokeWidth = if (isSelected) 2.dp.toPx() else 1.dp.toPx()
                )

                val badgeRadius = if (isSelected) 16.dp.toPx() else 13.dp.toPx()
                if (isSelected) {
                    drawCircle(
                        color = grahaColor.copy(alpha = 0.22f),
                        radius = badgeRadius + 6.dp.toPx(),
                        center = nodeCenter
                    )
                }
                drawCircle(
                    color = if (isSelected) grahaColor else scheme.surfaceContainerHighest,
                    radius = badgeRadius,
                    center = nodeCenter
                )
                drawCircle(
                    color = grahaColor,
                    radius = badgeRadius,
                    center = nodeCenter,
                    style = Stroke(width = if (isSelected) 2.2.dp.toPx() else 1.5.dp.toPx())
                )

                val codeText = if (pos.isRetrograde) "${pos.graha.shortCode}*" else pos.graha.shortCode
                val measuredCode = textMeasurer.measure(
                    text = codeText,
                    style = TextStyle(
                        fontSize = if (isSelected) 10.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) scheme.onPrimary else scheme.onSurface
                    )
                )
                drawText(
                    textLayoutResult = measuredCode,
                    topLeft = Offset(
                        nodeCenter.x - measuredCode.size.width / 2f,
                        nodeCenter.y - measuredCode.size.height / 2f
                    )
                )
            }

            // 7. Center readout: selected Graha & degree
            val selPos = snapshot.positionOf(selectedGraha)
            val centerTitle = textMeasurer.measure(
                text = selPos.graha.sanskritName,
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )
            )
            val centerSub = textMeasurer.measure(
                text = selPos.formattedDegree(),
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = scheme.onSurfaceVariant
                )
            )
            drawText(
                textLayoutResult = centerTitle,
                topLeft = Offset(center.x - centerTitle.size.width / 2f, center.y - centerTitle.size.height)
            )
            drawText(
                textLayoutResult = centerSub,
                topLeft = Offset(center.x - centerSub.size.width / 2f, center.y + 1.dp.toPx())
            )
        }
    }
}

/**
 * Traditional Vedic Transit Kundli Chart supporting both North Indian Diamond layout
 * and South Indian 4x4 fixed-Rashi layout.
 */
@Composable
fun VedicTransitChartCanvas(
    snapshot: VedicPlanetarySnapshot,
    isNorthIndianStyle: Boolean,
    selectedGraha: Navagraha,
    onSelectGraha: (Navagraha) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val textMeasurer = rememberTextMeasurer()
    val highlightedRashiIdx = snapshot.positionOf(selectedGraha).rashi.indexZeroBased

    // South Indian fixed Rashi cell mapping: (col, row) for Rashi 0..11 (Mesha .. Meena)
    val southIndianGrid = remember {
        listOf(
            1 to 0, 2 to 0, 3 to 0, 3 to 1, // Mesha, Vrishabha, Mithuna, Karka
            3 to 2, 3 to 3, 2 to 3, 1 to 3, // Simha, Kanya, Tula, Vrishchika
            0 to 3, 0 to 2, 0 to 1, 0 to 0  // Dhanu, Makara, Kumbha, Meena
        )
    }

    // North Indian diamond 12-house centers (fraction of width, height) starting from Top center (House 1 = Chandra Lagna)
    val northHouseCenters = remember {
        listOf(
            0.50f to 0.25f, // H1 Top Diamond
            0.25f to 0.12f, // H2 Top-Left Upper
            0.12f to 0.25f, // H3 Top-Left Outer
            0.25f to 0.50f, // H4 Left Diamond
            0.12f to 0.75f, // H5 Bottom-Left Outer
            0.25f to 0.88f, // H6 Bottom-Left Lower
            0.50f to 0.75f, // H7 Bottom Diamond
            0.75f to 0.88f, // H8 Bottom-Right Lower
            0.88f to 0.75f, // H9 Bottom-Right Outer
            0.75f to 0.50f, // H10 Right Diamond
            0.88f to 0.25f, // H11 Top-Right Outer
            0.75f to 0.12f  // H12 Top-Right Upper
        )
    }

    val moonRashiIdx = snapshot.positionOf(Navagraha.CHANDRA).rashi.indexZeroBased

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.08f)
            .testTag("vedic_transit_kundli_canvas")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(snapshot.dateIso, isNorthIndianStyle) {
                    detectTapGestures { tap ->
                        if (isNorthIndianStyle) {
                            val nearestHouse = northHouseCenters.indices.minByOrNull { idx ->
                                val (fx, fy) = northHouseCenters[idx]
                                hypot(tap.x - size.width * fx, tap.y - size.height * fy)
                            } ?: return@detectTapGestures
                            val rashiIdx = (moonRashiIdx + nearestHouse) % 12
                            snapshot.planetsInRashi(rashiIdx).firstOrNull()?.let { onSelectGraha(it.graha) }
                        } else {
                            val col = ((tap.x / size.width) * 4f).toInt().coerceIn(0, 3)
                            val row = ((tap.y / size.height) * 4f).toInt().coerceIn(0, 3)
                            val rashiIdx = southIndianGrid.indexOf(col to row)
                            if (rashiIdx >= 0) {
                                snapshot.planetsInRashi(rashiIdx).firstOrNull()?.let { onSelectGraha(it.graha) }
                            }
                        }
                    }
                }
        ) {
            val pad = 8.dp.toPx()
            val w = size.width - pad * 2f
            val h = size.height - pad * 2f
            val left = pad
            val top = pad
            val right = left + w
            val bottom = top + h
            val midX = left + w / 2f
            val midY = top + h / 2f

            // Background frame
            drawRect(
                color = scheme.surface,
                topLeft = Offset(left, top),
                size = Size(w, h)
            )

            if (isNorthIndianStyle) {
                // Highlight selected planet's house softly with circle marker
                val selHouseIdx = (highlightedRashiIdx - moonRashiIdx + 12) % 12
                val (hx, hy) = northHouseCenters[selHouseIdx]
                drawCircle(
                    color = scheme.primaryContainer.copy(alpha = 0.55f),
                    radius = minOf(w, h) * 0.13f,
                    center = Offset(left + w * hx, top + h * hy)
                )

                // Outer border + diagonals + inner diamond
                val borderStroke = Stroke(width = 1.6.dp.toPx())
                drawRect(
                    color = scheme.primary.copy(alpha = 0.75f),
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    style = borderStroke
                )
                drawLine(scheme.outline, Offset(left, top), Offset(right, bottom), 1.2.dp.toPx())
                drawLine(scheme.outline, Offset(right, top), Offset(left, bottom), 1.2.dp.toPx())

                val diamondPath = Path().apply {
                    moveTo(midX, top)
                    lineTo(right, midY)
                    lineTo(midX, bottom)
                    lineTo(left, midY)
                    close()
                }
                drawPath(diamondPath, color = scheme.primary.copy(alpha = 0.75f), style = Stroke(1.4.dp.toPx()))

                // Plot Rashi number & Navagraha codes in each of the 12 houses (Chandra Lagna at House 1)
                for (houseIdx in 0 until 12) {
                    val rashiIdx = (moonRashiIdx + houseIdx) % 12
                    val (fx, fy) = northHouseCenters[houseIdx]
                    val cx = left + w * fx
                    val cy = top + h * fy
                    val planets = snapshot.planetsInRashi(rashiIdx)

                    val signNumLayout = textMeasurer.measure(
                        text = "${rashiIdx + 1}",
                        style = TextStyle(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurfaceVariant
                        )
                    )
                    drawText(
                        textLayoutResult = signNumLayout,
                        topLeft = Offset(cx - signNumLayout.size.width / 2f, cy - 16.dp.toPx())
                    )

                    if (planets.isNotEmpty()) {
                        val text = planets.joinToString(" ") { p ->
                            if (p.isRetrograde) "${p.graha.shortCode}*" else p.graha.shortCode
                        }
                        val planetLayout = textMeasurer.measure(
                            text = text,
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (rashiIdx == highlightedRashiIdx) scheme.primary else scheme.onSurface
                            )
                        )
                        drawText(
                            textLayoutResult = planetLayout,
                            topLeft = Offset(cx - planetLayout.size.width / 2f, cy - 2.dp.toPx())
                        )
                    }
                }
            } else {
                // South Indian 4x4 Fixed Rashi Chart
                val cellW = w / 4f
                val cellH = h / 4f

                southIndianGrid.forEachIndexed { rashiIdx, (col, row) ->
                    val cellLeft = left + col * cellW
                    val cellTop = top + row * cellH
                    val isHighlighted = rashiIdx == highlightedRashiIdx
                    drawRect(
                        color = if (isHighlighted) {
                            scheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            scheme.surfaceContainerLow.copy(alpha = 0.45f)
                        },
                        topLeft = Offset(cellLeft, cellTop),
                        size = Size(cellW, cellH)
                    )
                    drawRect(
                        color = scheme.outlineVariant,
                        topLeft = Offset(cellLeft, cellTop),
                        size = Size(cellW, cellH),
                        style = Stroke(width = 1.2.dp.toPx())
                    )

                    val rashi = VedicRashi.entries[rashiIdx.coerceIn(0, 11)]
                    val titleLayout = textMeasurer.measure(
                        text = rashi.sanskritName.take(3),
                        style = TextStyle(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isHighlighted) scheme.primary else scheme.onSurfaceVariant
                        )
                    )
                    drawText(
                        textLayoutResult = titleLayout,
                        topLeft = Offset(cellLeft + 5.dp.toPx(), cellTop + 4.dp.toPx())
                    )

                    val planets = snapshot.planetsInRashi(rashiIdx)
                    if (planets.isNotEmpty()) {
                        val codes = planets.joinToString("\n") { p ->
                            if (p.isRetrograde) "${p.graha.shortCode} (R)" else p.graha.shortCode
                        }
                        val planetLayout = textMeasurer.measure(
                            text = codes,
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isHighlighted) scheme.primary else scheme.onSurface
                            )
                        )
                        drawText(
                            textLayoutResult = planetLayout,
                            topLeft = Offset(
                                cellLeft + (cellW - planetLayout.size.width) / 2f,
                                cellTop + 18.dp.toPx()
                            )
                        )
                    }
                }

                // Center title box inside South Indian 2x2 center
                drawRect(
                    color = scheme.primaryContainer.copy(alpha = 0.25f),
                    topLeft = Offset(left + cellW, top + cellH),
                    size = Size(cellW * 2f, cellH * 2f)
                )
                drawRect(
                    color = scheme.primary.copy(alpha = 0.7f),
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                val centerLabel = textMeasurer.measure(
                    text = "Gochar Rashi\n${snapshot.dateIso}\nLahiri %.1f°".format(snapshot.ayanamsaDeg),
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                )
                drawText(
                    textLayoutResult = centerLabel,
                    topLeft = Offset(midX - centerLabel.size.width / 2f, midY - centerLabel.size.height / 2f)
                )
            }
        }
    }
}

/**
 * Recharts-style 12-Month Planetary Longitude & Gochar Transit Line Chart.
 * X-axis: Jan–Dec of the selected year; Y-axis: 12 Sidereal Rashis (0°–360°).
 */
@Composable
fun PlanetaryTransitChartCanvas(
    seriesList: List<PlanetaryTransitSeries>,
    visibleGrahas: Set<Navagraha>,
    currentMonthOneBased: Int,
    selectedGraha: Navagraha,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val textMeasurer = rememberTextMeasurer()
    val yAxisLabels = remember {
        listOf(
            0f to "Mes 0°",
            90f to "Kar 90°",
            180f to "Tul 180°",
            270f to "Mak 270°",
            360f to "Mee 360°"
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(235.dp)
            .testTag("planetary_transit_line_chart_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val leftPad = 50.dp.toPx()
            val rightPad = 14.dp.toPx()
            val topPad = 14.dp.toPx()
            val bottomPad = 26.dp.toPx()

            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            fun xForMonth(monthOneBased: Int): Float =
                leftPad + ((monthOneBased - 1) / 11f) * chartW

            fun yForDeg(deg: Double): Float =
                topPad + chartH - ((deg.toFloat().coerceIn(0f, 360f) / 360f) * chartH)

            // Horizontal Rashi gridlines & Y-axis labels
            yAxisLabels.forEach { (deg, label) ->
                val y = yForDeg(deg.toDouble())
                drawLine(
                    color = scheme.outlineVariant.copy(alpha = 0.6f),
                    start = Offset(leftPad, y),
                    end = Offset(leftPad + chartW, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (deg > 0f && deg < 360f) {
                        PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    } else {
                        null
                    }
                )
                val measured = textMeasurer.measure(
                    text = label,
                    style = TextStyle(fontSize = 9.sp, color = scheme.onSurfaceVariant)
                )
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(2.dp.toPx(), y - measured.size.height / 2f)
                )
            }

            // Vertical Month ticks (Jan, Mar, May, Jul, Sep, Nov, Dec) + X-axis labels
            val monthLabels = listOf(1 to "Jan", 3 to "Mar", 5 to "May", 7 to "Jul", 9 to "Sep", 11 to "Nov", 12 to "Dec")
            monthLabels.forEach { (m, label) ->
                val x = xForMonth(m)
                drawLine(
                    color = scheme.outlineVariant.copy(alpha = 0.35f),
                    start = Offset(x, topPad),
                    end = Offset(x, topPad + chartH),
                    strokeWidth = 0.8.dp.toPx()
                )
                val measured = textMeasurer.measure(
                    text = label,
                    style = TextStyle(fontSize = 9.sp, color = scheme.onSurfaceVariant)
                )
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(x - measured.size.width / 2f, topPad + chartH + 6.dp.toPx())
                )
            }

            // Active month vertical indicator hairline
            val currentX = xForMonth(currentMonthOneBased.coerceIn(1, 12))
            drawLine(
                color = scheme.primary.copy(alpha = 0.45f),
                start = Offset(currentX, topPad),
                end = Offset(currentX, topPad + chartH),
                strokeWidth = 2.dp.toPx()
            )

            // Draw multi-planet longitude transit trajectories (skipping 360->0 wrap jumps cleanly)
            seriesList.filter { it.graha in visibleGrahas }.forEach { series ->
                val lineColor = grahaThemeColor(series.graha, scheme)
                val isHighlighted = series.graha == selectedGraha
                val strokeWidth = if (isHighlighted) 3.dp.toPx() else 2.dp.toPx()

                val pts = series.monthlyPoints
                for (i in 0 until pts.size - 1) {
                    val a = pts[i]
                    val b = pts[i + 1]
                    // Break segment cleanly across 360° -> 0° Aries wrap-around
                    if (abs(b.siderealLongitudeDeg - a.siderealLongitudeDeg) < 170.0) {
                        drawLine(
                            color = lineColor,
                            start = Offset(xForMonth(a.monthOneBased), yForDeg(a.siderealLongitudeDeg)),
                            end = Offset(xForMonth(b.monthOneBased), yForDeg(b.siderealLongitudeDeg)),
                            strokeWidth = strokeWidth,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Plot current-month highlight dot
                pts.firstOrNull { it.monthOneBased == currentMonthOneBased.coerceIn(1, 12) }?.let { activePt ->
                    val dotOffset = Offset(xForMonth(activePt.monthOneBased), yForDeg(activePt.siderealLongitudeDeg))
                    drawCircle(
                        color = scheme.surface,
                        radius = if (isHighlighted) 6.dp.toPx() else 4.5.dp.toPx(),
                        center = dotOffset
                    )
                    drawCircle(
                        color = lineColor,
                        radius = if (isHighlighted) 4.5.dp.toPx() else 3.2.dp.toPx(),
                        center = dotOffset
                    )
                }
            }
        }
    }
}
