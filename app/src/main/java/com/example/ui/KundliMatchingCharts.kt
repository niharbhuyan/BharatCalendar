package com.example.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.panchang.BirthChartResult
import com.example.data.panchang.CompatibilityDimensionScore
import com.example.data.panchang.KundaliChartStyle
import com.example.data.panchang.KundliMatchVerdict
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dual concentric Vedic arc gauge showing 36-Guna Ashtakoota Milan on the outer ring
 * and 10-Factor Dashakoota Porutham progress on the inner ring with 36 subtle dial ticks.
 */
@Composable
fun VedicDualCompatibilityGauge(
    earnedGunas: Double,
    maxGunas: Double,
    matchedPoruthams: Int,
    totalPoruthams: Int,
    verdict: KundliMatchVerdict,
    modifier: Modifier = Modifier
) {
    val outerTarget = if (maxGunas > 0.0) (earnedGunas / maxGunas).toFloat().coerceIn(0f, 1f) else 0f
    val innerTarget = if (totalPoruthams > 0) (matchedPoruthams.toFloat() / totalPoruthams.toFloat()).coerceIn(0f, 1f) else 0f

    val animatedOuter by animateFloatAsState(
        targetValue = outerTarget,
        animationSpec = tween(durationMillis = 750),
        label = "vedic_outer_guna_arc"
    )
    val animatedInner by animateFloatAsState(
        targetValue = innerTarget,
        animationSpec = tween(durationMillis = 850),
        label = "vedic_inner_porutham_arc"
    )

    val outerColor = when (verdict) {
        KundliMatchVerdict.UTTAM -> MaterialTheme.colorScheme.primary
        KundliMatchVerdict.SHUBH -> MaterialTheme.colorScheme.tertiary
        KundliMatchVerdict.MADHYAM -> MaterialTheme.colorScheme.secondary
        KundliMatchVerdict.NEEDS_REMEDY -> MaterialTheme.colorScheme.error
    }
    val innerColor = MaterialTheme.colorScheme.tertiary
    val trackOuter = MaterialTheme.colorScheme.surfaceVariant
    val trackInner = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    val tickColor = MaterialTheme.colorScheme.outlineVariant

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(132.dp)
            .testTag("vedic_dual_compatibility_gauge")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outerStroke = 11.dp.toPx()
            val innerStroke = 6.dp.toPx()
            val minDim = minOf(size.width, size.height)
            val center = Offset(size.width / 2f, size.height / 2f)

            // Subtle 36-Guna dial tick marks around the perimeter
            val outerTickR = minDim / 2f
            val innerTickR = outerTickR - 3.5.dp.toPx()
            for (i in 0 until 36) {
                val angleRad = Math.toRadians(-90.0 + i * 10.0)
                val cosA = cos(angleRad).toFloat()
                val sinA = sin(angleRad).toFloat()
                val tickLen = if (i % 9 == 0) 5.dp.toPx() else 2.5.dp.toPx()
                drawLine(
                    color = tickColor.copy(alpha = if (i % 9 == 0) 0.9f else 0.45f),
                    start = Offset(center.x + (innerTickR - tickLen) * cosA, center.y + (innerTickR - tickLen) * sinA),
                    end = Offset(center.x + outerTickR * cosA, center.y + outerTickR * sinA),
                    strokeWidth = if (i % 9 == 0) 1.8.dp.toPx() else 1.dp.toPx()
                )
            }

            // Outer 36-Guna arc
            val outerDiam = minDim - outerStroke - 12.dp.toPx()
            val outerTopLeft = Offset((size.width - outerDiam) / 2f, (size.height - outerDiam) / 2f)
            val outerSize = Size(outerDiam, outerDiam)
            drawArc(
                color = trackOuter,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = outerTopLeft,
                size = outerSize,
                style = Stroke(width = outerStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = outerColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedOuter,
                useCenter = false,
                topLeft = outerTopLeft,
                size = outerSize,
                style = Stroke(width = outerStroke, cap = StrokeCap.Round)
            )

            // Inner 10-Porutham arc
            val innerDiam = outerDiam - outerStroke - innerStroke - 6.dp.toPx()
            val innerTopLeft = Offset((size.width - innerDiam) / 2f, (size.height - innerDiam) / 2f)
            val innerSize = Size(innerDiam, innerDiam)
            drawArc(
                color = trackInner,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = innerTopLeft,
                size = innerSize,
                style = Stroke(width = innerStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = innerColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedInner,
                useCenter = false,
                topLeft = innerTopLeft,
                size = innerSize,
                style = Stroke(width = innerStroke, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val gunaStr = if (earnedGunas % 1.0 == 0.0) {
                earnedGunas.toInt().toString()
            } else {
                "%.1f".format(earnedGunas)
            }
            Text(
                text = gunaStr,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "/ ${maxGunas.toInt()} Gunas",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$matchedPoruthams/$totalPoruthams Porutham",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = innerColor
            )
        }
    }
}

/**
 * 5-Axis Vedic Horoscope Compatibility Radar Chart rendered natively on Compose Canvas.
 */
@Composable
fun HoroscopeCompatibilityRadarChart(
    dimensions: List<CompatibilityDimensionScore>,
    modifier: Modifier = Modifier
) {
    if (dimensions.size < 3) return

    val animatedFractions = dimensions.mapIndexed { idx, dim ->
        val animated by animateFloatAsState(
            targetValue = (dim.scorePercent / 100f).coerceIn(0.1f, 1f),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "radar_axis_$idx"
        )
        animated
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurface
    val subLabelColor = MaterialTheme.colorScheme.primary
    val measurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(236.dp)
            .testTag("horoscope_compatibility_radar_chart")
    ) {
        val count = dimensions.size
        val center = Offset(size.width / 2f, size.height / 2f + 4.dp.toPx())
        val radius = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(48.dp.toPx())

        fun pointAt(index: Int, fraction: Float): Offset {
            val angle = (-PI / 2.0) + (2.0 * PI * index / count)
            return Offset(
                x = center.x + (radius * fraction * cos(angle)).toFloat(),
                y = center.y + (radius * fraction * sin(angle)).toFloat()
            )
        }

        // Concentric pentagon grid rings (25%, 50%, 75%, 100%)
        val rings = listOf(0.25f, 0.50f, 0.75f, 1.0f)
        rings.forEach { ringFrac ->
            val ringPath = Path()
            for (i in 0 until count) {
                val pt = pointAt(i, ringFrac)
                if (i == 0) ringPath.moveTo(pt.x, pt.y) else ringPath.lineTo(pt.x, pt.y)
            }
            ringPath.close()
            drawPath(
                path = ringPath,
                color = gridColor.copy(alpha = if (ringFrac == 1.0f) 0.85f else 0.45f),
                style = Stroke(width = if (ringFrac == 1.0f) 1.4.dp.toPx() else 1.dp.toPx())
            )
        }

        // Radial axes
        for (i in 0 until count) {
            val outer = pointAt(i, 1.0f)
            drawLine(
                color = gridColor.copy(alpha = 0.55f),
                start = center,
                end = outer,
                strokeWidth = 1.dp.toPx()
            )
        }

        // Compatibility polygon
        val dataPath = Path()
        val dataPoints = mutableListOf<Offset>()
        for (i in 0 until count) {
            val pt = pointAt(i, animatedFractions[i])
            dataPoints += pt
            if (i == 0) dataPath.moveTo(pt.x, pt.y) else dataPath.lineTo(pt.x, pt.y)
        }
        dataPath.close()

        drawPath(
            path = dataPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.42f),
                    tertiaryColor.copy(alpha = 0.22f)
                ),
                center = center,
                radius = radius
            ),
            style = Fill
        )
        drawPath(
            path = dataPath,
            color = primaryColor,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )

        // Vertex nodes & axis labels
        val titleStyle = TextStyle(
            color = labelColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        val pctStyle = TextStyle(
            color = subLabelColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        dataPoints.forEachIndexed { idx, pt ->
            drawCircle(
                color = primaryColor,
                radius = 4.5.dp.toPx(),
                center = pt
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = 2.dp.toPx(),
                center = pt
            )

            val labelAnchor = pointAt(idx, 1.24f)
            val dim = dimensions[idx]
            val titleLayout = measurer.measure(dim.shortAxisLabel, titleStyle)
            val pctLayout = measurer.measure("${dim.scorePercent}%", pctStyle)
            val totalHeight = titleLayout.size.height + pctLayout.size.height

            val clampedX = labelAnchor.x.coerceIn(
                (maxOf(titleLayout.size.width, pctLayout.size.width) / 2f) + 4.dp.toPx(),
                size.width - (maxOf(titleLayout.size.width, pctLayout.size.width) / 2f) - 4.dp.toPx()
            )
            val clampedY = labelAnchor.y.coerceIn(
                totalHeight / 2f + 2.dp.toPx(),
                size.height - totalHeight / 2f - 2.dp.toPx()
            )

            drawText(
                textLayoutResult = titleLayout,
                topLeft = Offset(
                    x = clampedX - titleLayout.size.width / 2f,
                    y = clampedY - totalHeight / 2f
                )
            )
            drawText(
                textLayoutResult = pctLayout,
                topLeft = Offset(
                    x = clampedX - pctLayout.size.width / 2f,
                    y = clampedY - totalHeight / 2f + titleLayout.size.height
                )
            )
        }
    }
}

/**
 * Reusable Vedic Janma Kundali Chart Card supporting North Indian Diamond, South Indian 4x4,
 * and East/Odia 3x3 Chakram layouts for side-by-side couple comparison.
 */
@Composable
fun CoupleKundaliChartCard(
    slotTitle: String,
    chart: BirthChartResult,
    style: KundaliChartStyle,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.surface
    val accentColor = MaterialTheme.colorScheme.tertiary
    val textColor = MaterialTheme.colorScheme.onSurface
    val lagnaHighlight = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    val measurer = rememberTextMeasurer()

    val planetsByHouse = remember(chart) {
        (1..12).associateWith { h ->
            chart.planets.filter { it.houseFromLagna == h }.joinToString(" ") { it.graha.shortCode }
        }
    }
    val planetsByRashi = remember(chart) {
        (0..11).associateWith { r ->
            val list = chart.planets.filter { it.rashiIndex == r }.map { it.graha.shortCode }.toMutableList()
            if (r == chart.lagnaRashiIndex) list.add(0, "Asc")
            list.joinToString(" ")
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$slotTitle · ${chart.personName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Lagna: ${chart.lagnaRashiName.substringBefore(" ")} · Moon: ${chart.moonRashiName.substringBefore(" ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                val w = size.width
                val h = size.height
                val stroke = Stroke(width = 2.dp.toPx())
                drawRect(color = bgColor, size = size)
                drawRect(color = lineColor, size = size, style = stroke)

                val labelStyle = TextStyle(color = textColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                val numStyle = TextStyle(color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)

                when (style) {
                    KundaliChartStyle.NORTH_INDIAN -> {
                        // Highlight House 1 (Lagna diamond)
                        val lagnaDiamond = Path().apply {
                            moveTo(w / 2f, 0f)
                            lineTo(w * 0.75f, h * 0.25f)
                            lineTo(w / 2f, h / 2f)
                            lineTo(w * 0.25f, h * 0.25f)
                            close()
                        }
                        drawPath(lagnaDiamond, color = lagnaHighlight)

                        drawLine(lineColor, Offset(0f, 0f), Offset(w, h), 1.6.dp.toPx())
                        drawLine(lineColor, Offset(w, 0f), Offset(0f, h), 1.6.dp.toPx())
                        drawLine(lineColor, Offset(w / 2f, 0f), Offset(w, h / 2f), 1.6.dp.toPx())
                        drawLine(lineColor, Offset(w, h / 2f), Offset(w / 2f, h), 1.6.dp.toPx())
                        drawLine(lineColor, Offset(w / 2f, h), Offset(0f, h / 2f), 1.6.dp.toPx())
                        drawLine(lineColor, Offset(0f, h / 2f), Offset(w / 2f, 0f), 1.6.dp.toPx())

                        val houseCenters = listOf(
                            Offset(0.50f, 0.25f), // H1
                            Offset(0.25f, 0.11f), // H2
                            Offset(0.11f, 0.25f), // H3
                            Offset(0.25f, 0.50f), // H4
                            Offset(0.11f, 0.75f), // H5
                            Offset(0.25f, 0.89f), // H6
                            Offset(0.50f, 0.75f), // H7
                            Offset(0.75f, 0.89f), // H8
                            Offset(0.89f, 0.75f), // H9
                            Offset(0.75f, 0.50f), // H10
                            Offset(0.89f, 0.25f), // H11
                            Offset(0.75f, 0.11f)  // H12
                        )
                        houseCenters.forEachIndexed { idx, frac ->
                            val houseNum = idx + 1
                            val rashiNum = ((chart.lagnaRashiIndex + idx) % 12) + 1
                            val pStr = planetsByHouse[houseNum].orEmpty()
                            val combined = if (houseNum == 1) "Asc $pStr".trim() else pStr
                            val numRes = measurer.measure("$rashiNum", numStyle)
                            drawText(
                                numRes,
                                topLeft = Offset(w * frac.x - numRes.size.width / 2f, h * frac.y - numRes.size.height - 1f)
                            )
                            if (combined.isNotEmpty()) {
                                val pRes = measurer.measure(combined, labelStyle)
                                drawText(
                                    pRes,
                                    topLeft = Offset(w * frac.x - pRes.size.width / 2f, h * frac.y + 1f)
                                )
                            }
                        }
                    }

                    KundaliChartStyle.SOUTH_INDIAN -> {
                        val cellW = w / 4f
                        val cellH = h / 4f
                        val rashiGridCoords = listOf(
                            1 to 0, 2 to 0, 3 to 0,
                            3 to 1, 3 to 2, 3 to 3,
                            2 to 3, 1 to 3, 0 to 3,
                            0 to 2, 0 to 1, 0 to 0
                        )
                        val (lagnaCol, lagnaRow) = rashiGridCoords[chart.lagnaRashiIndex]
                        drawRect(
                            color = lagnaHighlight,
                            topLeft = Offset(lagnaCol * cellW, lagnaRow * cellH),
                            size = Size(cellW, cellH)
                        )
                        for (i in 1..3) {
                            drawLine(lineColor, Offset(i * cellW, 0f), Offset(i * cellW, h), 1.4.dp.toPx())
                            drawLine(lineColor, Offset(0f, i * cellH), Offset(w, i * cellH), 1.4.dp.toPx())
                        }
                        drawRect(color = bgColor, topLeft = Offset(cellW, cellH), size = Size(cellW * 2f, cellH * 2f))
                        drawRect(color = lineColor, topLeft = Offset(cellW, cellH), size = Size(cellW * 2f, cellH * 2f), style = stroke)

                        val centerLabel = measurer.measure(
                            "${chart.personName.take(10)}\n${chart.lagnaRashiName.substringBefore(" ")}",
                            labelStyle
                        )
                        drawText(
                            centerLabel,
                            topLeft = Offset(w / 2f - centerLabel.size.width / 2f, h / 2f - centerLabel.size.height / 2f)
                        )

                        rashiGridCoords.forEachIndexed { rIdx, (col, row) ->
                            val cx = col * cellW + 5.dp.toPx()
                            val cy = row * cellH + 4.dp.toPx()
                            val rNum = measurer.measure("${rIdx + 1}", numStyle)
                            drawText(rNum, topLeft = Offset(cx, cy))
                            val pText = planetsByRashi[rIdx].orEmpty()
                            if (pText.isNotEmpty()) {
                                val pRes = measurer.measure(pText, labelStyle)
                                drawText(pRes, topLeft = Offset(cx, cy + rNum.size.height + 2.dp.toPx()))
                            }
                        }
                    }

                    KundaliChartStyle.EAST_ODIA -> {
                        val cW = w / 3f
                        val cH = h / 3f
                        drawLine(lineColor, Offset(cW, 0f), Offset(cW, h), 1.4.dp.toPx())
                        drawLine(lineColor, Offset(2f * cW, 0f), Offset(2f * cW, h), 1.4.dp.toPx())
                        drawLine(lineColor, Offset(0f, cH), Offset(w, cH), 1.4.dp.toPx())
                        drawLine(lineColor, Offset(0f, 2f * cH), Offset(w, 2f * cH), 1.4.dp.toPx())
                        drawLine(lineColor, Offset(0f, 0f), Offset(cW, cH), 1.4.dp.toPx())
                        drawLine(lineColor, Offset(w, 0f), Offset(2f * cW, cH), 1.4.dp.toPx())
                        drawLine(lineColor, Offset(0f, h), Offset(cW, 2f * cH), 1.4.dp.toPx())
                        drawLine(lineColor, Offset(w, h), Offset(2f * cW, 2f * cH), 1.4.dp.toPx())

                        val centerTitle = measurer.measure(
                            "${chart.personName.take(10)}\n${chart.lagnaRashiName.substringBefore(" ")}",
                            labelStyle
                        )
                        drawText(
                            centerTitle,
                            topLeft = Offset(w / 2f - centerTitle.size.width / 2f, h / 2f - centerTitle.size.height / 2f)
                        )

                        val eastAnchors = listOf(
                            Offset(0.50f, 0.16f),
                            Offset(0.24f, 0.10f),
                            Offset(0.10f, 0.24f),
                            Offset(0.16f, 0.50f),
                            Offset(0.10f, 0.76f),
                            Offset(0.24f, 0.90f),
                            Offset(0.50f, 0.84f),
                            Offset(0.76f, 0.90f),
                            Offset(0.90f, 0.76f),
                            Offset(0.84f, 0.50f),
                            Offset(0.90f, 0.24f),
                            Offset(0.76f, 0.10f)
                        )
                        eastAnchors.forEachIndexed { rIdx, frac ->
                            val rNum = measurer.measure("${rIdx + 1}", numStyle)
                            drawText(rNum, topLeft = Offset(w * frac.x - rNum.size.width / 2f, h * frac.y - rNum.size.height))
                            val pText = planetsByRashi[rIdx].orEmpty()
                            if (pText.isNotEmpty()) {
                                val pRes = measurer.measure(pText, labelStyle)
                                drawText(pRes, topLeft = Offset(w * frac.x - pRes.size.width / 2f, h * frac.y + 1f))
                            }
                        }
                    }
                }
            }

            Text(
                text = "${chart.birthDateIso} · ${chart.birthTimeLabel} · ${chart.city.name}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
