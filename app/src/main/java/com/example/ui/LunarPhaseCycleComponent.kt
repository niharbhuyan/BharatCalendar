package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.IndianState
import com.example.data.panchang.D3Point
import com.example.data.panchang.LunarD3ScaleEngine
import com.example.data.panchang.LunarMilestoneType
import com.example.data.panchang.LunarMonthCycleSeries
import com.example.data.panchang.LunarPhaseDayNode
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.viewmodel.CalendarDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive D3-scale Lunar Phase & Synodic Lunar Month Calendar Visualizer.
 * Displays:
 * 1) Real-time illuminated Moon phase disc with spherical terminator geometry, lunar craters,
 *    and a 360° orbital synodic ring showing the current date's exact sun-moon elongation angle.
 * 2) D3 linear-scale (`d3.scaleLinear`) + monotone cubic (`d3.curveMonotoneX`) lunar illumination
 *    curve across all calendar dates of the active month, with tap & drag scrubbing to jump to any date.
 * 3) Quick-select chips for key lunar milestones (Purnima, Amavasya, Shukla/Krishna Ekadashi, Ashtami).
 */
@Composable
fun LunarPhaseCycleComponent(
    selectedDate: CalendarDate,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    selectedState: IndianState,
    onSelectDate: (CalendarDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalCalendarStrings.current
    val lunarSeries = remember(
        selectedDate.year,
        selectedDate.month,
        selectedDate.day,
        language.code,
        selectedState.code
    ) {
        LunarD3ScaleEngine.buildLunarMonthSeries(
            year = selectedDate.year,
            monthOneBased = selectedDate.month,
            selectedDayOfMonth = selectedDate.day,
            language = language,
            state = selectedState
        )
    }

    val activeNode = lunarSeries.selectedNode
    val (daysToPurnima, daysToAmavasya) = remember(activeNode.elongationDeg) {
        LunarD3ScaleEngine.estimateDaysToNextPurnimaAndAmavasya(activeNode.elongationDeg)
    }
    val monthName = language.months.getOrElse(selectedDate.month - 1) { "" }
    val formattedDay = language.formatNumber(activeNode.dayOfMonth, useNativeNumerals)
    val formattedYear = language.formatNumber(selectedDate.year, useNativeNumerals)
    val formattedIllum = language.formatNumber(activeNode.illuminationPercent, useNativeNumerals)
    val formattedTithiNum = language.formatNumber(activeNode.pakshaDayNumber, useNativeNumerals)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("lunar_phase_cycle_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row: Lunar Phase Title + Illumination & Elongation Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF131B3A),
                        border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = "Lunar Phase & Synodic Month",
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "${activeNode.phaseStage.symbol} ${activeNode.phaseStage.localizedLabel(language.code)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$formattedDay $monthName $formattedYear · ${activeNode.hinduMasaName} · ${activeNode.pakshaName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("lunar_phase_illumination_badge")
                ) {
                    Text(
                        text = "$formattedIllum% Lit · ${activeNode.elongationDeg.roundToInt()}°",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Responsive Layout: Side-by-side on wide/4K screens, stacked on compact screens
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 620.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LunarPhaseDiscPanel(
                            activeNode = activeNode,
                            formattedTithiNum = formattedTithiNum,
                            daysToPurnima = daysToPurnima,
                            daysToAmavasya = daysToAmavasya,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            modifier = Modifier.weight(0.42f)
                        )
                        LunarMonthD3TimelinePanel(
                            series = lunarSeries,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            monthName = monthName,
                            onSelectDay = { day ->
                                onSelectDate(CalendarDate(selectedDate.year, selectedDate.month, day))
                            },
                            modifier = Modifier.weight(0.58f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LunarPhaseDiscPanel(
                            activeNode = activeNode,
                            formattedTithiNum = formattedTithiNum,
                            daysToPurnima = daysToPurnima,
                            daysToAmavasya = daysToAmavasya,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LunarMonthD3TimelinePanel(
                            series = lunarSeries,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            monthName = monthName,
                            onSelectDay = { day ->
                                onSelectDate(CalendarDate(selectedDate.year, selectedDate.month, day))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

            // Interactive Key Lunar Month Milestones Row (Purnima, Amavasya, Ekadashi, Ashtami)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Key Lunar Phase Dates in $monthName $formattedYear",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Tap any phase to jump",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    lunarSeries.milestones.forEach { node ->
                        val isSelected = node.dayOfMonth == activeNode.dayOfMonth
                        val dayNumStr = language.formatNumber(node.dayOfMonth, useNativeNumerals)
                        val badgeLabel = when (node.milestoneType) {
                            LunarMilestoneType.PURNIMA -> "🌕 Purnima ($dayNumStr $monthName)"
                            LunarMilestoneType.AMAVASYA -> "🌑 Amavasya ($dayNumStr $monthName)"
                            LunarMilestoneType.SHUKLA_EKADASHI -> "✨ ${node.tithiName} ($dayNumStr $monthName)"
                            LunarMilestoneType.KRISHNA_EKADASHI -> "✨ ${node.tithiName} ($dayNumStr $monthName)"
                            LunarMilestoneType.SHUKLA_ASHTAMI -> "🌓 ${node.tithiName} ($dayNumStr $monthName)"
                            LunarMilestoneType.KRISHNA_ASHTAMI -> "🌗 ${node.tithiName} ($dayNumStr $monthName)"
                            null -> "${node.phaseStage.symbol} ${node.tithiName} ($dayNumStr $monthName)"
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onSelectDate(CalendarDate(node.year, node.monthOneBased, node.dayOfMonth))
                            },
                            label = {
                                Text(
                                    text = badgeLabel,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("lunar_milestone_chip_${node.dayOfMonth}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LunarPhaseDiscPanel(
    activeNode: LunarPhaseDayNode,
    formattedTithiNum: String,
    daysToPurnima: Int,
    daysToAmavasya: Int,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    modifier: Modifier = Modifier
) {
    val strings = LocalCalendarStrings.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0D132A),
        border = BorderStroke(1.dp, Color(0xFF2D3B6E)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Spherical Moon Terminator & Orbital Ring Canvas
            Box(
                modifier = Modifier
                    .size(134.dp)
                    .testTag("lunar_phase_moon_disc_canvas"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val minDim = min(w, h)
                    val orbitRadius = minDim * 0.44f
                    val moonRadius = minDim * 0.31f

                    // 1. Subtle starfield dots in the cosmic background
                    val starOffsets = listOf(
                        Offset(w * 0.12f, h * 0.16f),
                        Offset(w * 0.85f, h * 0.14f),
                        Offset(w * 0.15f, h * 0.84f),
                        Offset(w * 0.88f, h * 0.82f),
                        Offset(w * 0.24f, h * 0.08f),
                        Offset(w * 0.76f, h * 0.91f)
                    )
                    starOffsets.forEachIndexed { idx, pos ->
                        drawCircle(
                            color = Color.White.copy(alpha = if (idx % 2 == 0) 0.55f else 0.30f),
                            radius = if (idx % 2 == 0) 1.8f else 1.2f,
                            center = pos
                        )
                    }

                    // 2. Soft lunar corona glow proportional to illumination fraction
                    val glowAlpha = (0.16f + 0.32f * activeNode.illuminationFraction.toFloat()).coerceIn(0.15f, 0.50f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFE57F).copy(alpha = glowAlpha),
                                Color(0xFF5C6BC0).copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = orbitRadius * 1.12f
                        ),
                        radius = orbitRadius * 1.12f,
                        center = Offset(cx, cy)
                    )

                    // 3. 360° Synodic orbital ring around the Moon
                    drawCircle(
                        color = Color(0xFF495A96).copy(alpha = 0.55f),
                        radius = orbitRadius,
                        center = Offset(cx, cy),
                        style = Stroke(
                            width = 1.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )
                    )

                    // Cardinal phase ticks on orbital ring (Top = 0° Amavasya, Right = 90° Shukla 8, Bottom = 180° Purnima, Left = 270° Krishna 8)
                    listOf(0.0, 90.0, 180.0, 270.0).forEach { deg ->
                        val angleRad = Math.toRadians(deg - 90.0)
                        val tickPos = Offset(
                            x = cx + (orbitRadius * cos(angleRad)).toFloat(),
                            y = cy + (orbitRadius * sin(angleRad)).toFloat()
                        )
                        drawCircle(
                            color = if (deg == 180.0) Color(0xFFFFD54F) else Color(0xFF90CAF9).copy(alpha = 0.7f),
                            radius = if (deg == 180.0 || deg == 0.0) 3.4f else 2.4f,
                            center = tickPos
                        )
                    }

                    // Active orbital position marker at current sun-moon elongation angle
                    val activeOrbitRad = Math.toRadians(activeNode.elongationDeg - 90.0)
                    val activeOrbitPos = Offset(
                        x = cx + (orbitRadius * cos(activeOrbitRad)).toFloat(),
                        y = cy + (orbitRadius * sin(activeOrbitRad)).toFloat()
                    )
                    drawCircle(
                        color = Color(0xFFFFD54F).copy(alpha = 0.35f),
                        radius = 8.5f,
                        center = activeOrbitPos
                    )
                    drawCircle(
                        color = Color(0xFFFFD54F),
                        radius = 4.6f,
                        center = activeOrbitPos
                    )

                    // 4. Unilluminated (earthshine dark side) lunar sphere
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF283252),
                                Color(0xFF171E36),
                                Color(0xFF0E1324)
                            ),
                            center = Offset(cx - moonRadius * 0.25f, cy - moonRadius * 0.25f),
                            radius = moonRadius * 1.3f
                        ),
                        radius = moonRadius,
                        center = Offset(cx, cy)
                    )

                    // 5. Illuminated lunar hemisphere via D3 spherical terminator projection
                    val polygonVertices = LunarD3ScaleEngine.computeIlluminatedMoonPolygon(
                        centerX = cx,
                        centerY = cy,
                        radius = moonRadius,
                        elongationDeg = activeNode.elongationDeg,
                        steps = 48
                    )
                    if (polygonVertices.isNotEmpty() && activeNode.illuminationPercent > 1) {
                        val moonLitPath = Path().apply {
                            val first = polygonVertices.first()
                            moveTo(first.x, first.y)
                            for (i in 1 until polygonVertices.size) {
                                val pt = polygonVertices[i]
                                lineTo(pt.x, pt.y)
                            }
                            close()
                        }
                        drawPath(
                            path = moonLitPath,
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFFBF0),
                                    Color(0xFFFFE599),
                                    Color(0xFFE6BE6A)
                                ),
                                center = Offset(
                                    x = cx + (if (activeNode.isShuklaPaksha) 1f else -1f) * moonRadius * 0.28f,
                                    y = cy - moonRadius * 0.18f
                                ),
                                radius = moonRadius * 1.25f
                            )
                        )
                    }

                    // 6. Subtle Lunar Maria & Craters overlay
                    val craters = listOf(
                        Triple(-0.28f, -0.22f, 0.22f),
                        Triple(0.24f, -0.14f, 0.18f),
                        Triple(0.12f, 0.30f, 0.16f),
                        Triple(-0.22f, 0.26f, 0.14f),
                        Triple(0.0f, -0.02f, 0.12f)
                    )
                    craters.forEach { (dxRatio, dyRatio, rRatio) ->
                        drawCircle(
                            color = Color(0xFF5D4037).copy(alpha = 0.15f),
                            radius = moonRadius * rRatio,
                            center = Offset(cx + moonRadius * dxRatio, cy + moonRadius * dyRatio)
                        )
                    }

                    // 7. Outer lunar disc rim highlight
                    drawCircle(
                        color = Color(0xFFFFE082).copy(alpha = 0.45f),
                        radius = moonRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.4f)
                    )
                }
            }

            // Right-side Moon Phase Metrics & Tithi Details
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${strings.tithiLabel}: ${activeNode.tithiName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFF8E1)
                )
                Text(
                    text = "${activeNode.pakshaName} · Tithi $formattedTithiNum / ${
                        language.formatNumber(15, useNativeNumerals)
                    }",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFFD54F)
                )
                Text(
                    text = "${strings.nakshatraLabel}: ${activeNode.nakshatraName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD1D9FF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF1E2952)
                    ) {
                        val purnimaLabel = if (daysToPurnima == 0) {
                            "🌕 Purnima Today"
                        } else {
                            "🌕 Purnima in ${language.formatNumber(daysToPurnima, useNativeNumerals)}d"
                        }
                        Text(
                            text = purnimaLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFE082),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF1E2952)
                    ) {
                        val amavasyaLabel = if (daysToAmavasya == 0) {
                            "🌑 Amavasya Today"
                        } else {
                            "🌑 Amavasya in ${language.formatNumber(daysToAmavasya, useNativeNumerals)}d"
                        }
                        Text(
                            text = amavasyaLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFB3E5FC),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LunarMonthD3TimelinePanel(
    series: LunarMonthCycleSeries,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    monthName: String,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var canvasWidthPx by remember { mutableFloatStateOf(1f) }
    val horizontalPadFraction = 0.05f

    fun resolveDayFromTouchX(touchX: Float): Int {
        val w = canvasWidthPx.coerceAtLeast(1f)
        val pad = w * horizontalPadFraction
        val xScale = LunarD3ScaleEngine.D3LinearScale(
            domainMin = 1.0,
            domainMax = series.daysInMonth.toDouble(),
            rangeMin = pad,
            rangeMax = (w - pad).coerceAtLeast(pad + 1f)
        )
        return xScale.invert(touchX).roundToInt().coerceIn(1, series.daysInMonth)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0D132A),
        border = BorderStroke(1.dp, Color(0xFF2D3B6E)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stars,
                        contentDescription = null,
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Lunar Month Illumination Curve (1–${
                            language.formatNumber(series.daysInMonth, useNativeNumerals)
                        } $monthName)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFF8E1)
                    )
                }
                Text(
                    text = "D3 Scale · Tap/Drag Date",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF90CAF9)
                )
            }

            // Interactive D3 Linear-Scale + Monotone-Cubic Lunar Illumination Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .pointerInput(series.year, series.monthOneBased, series.daysInMonth) {
                        detectTapGestures { offset ->
                            onSelectDay(resolveDayFromTouchX(offset.x))
                        }
                    }
                    .pointerInput(series.year, series.monthOneBased, series.daysInMonth) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            onSelectDay(resolveDayFromTouchX(change.position.x))
                        }
                    }
                    .testTag("lunar_phase_timeline_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    canvasWidthPx = w

                    val padX = w * horizontalPadFraction
                    val padTop = h * 0.14f
                    val padBottom = h * 0.16f
                    val plotBottom = h - padBottom

                    val xScale = LunarD3ScaleEngine.D3LinearScale(
                        domainMin = 1.0,
                        domainMax = series.daysInMonth.toDouble(),
                        rangeMin = padX,
                        rangeMax = (w - padX).coerceAtLeast(padX + 1f)
                    )
                    val yScale = LunarD3ScaleEngine.D3LinearScale(
                        domainMin = 0.0,
                        domainMax = 1.0,
                        rangeMin = plotBottom,
                        rangeMax = padTop
                    )

                    // 1. Horizontal reference grid lines (100% Purnima, 50% Quarter Ashtami, 0% Amavasya)
                    listOf(0.0, 0.5, 1.0).forEach { level ->
                        val y = yScale.scale(level)
                        drawLine(
                            color = Color(0xFF3949AB).copy(alpha = if (level == 0.5) 0.35f else 0.50f),
                            start = Offset(padX, y),
                            end = Offset(w - padX, y),
                            strokeWidth = 1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
                        )
                    }

                    // 2. Vertical calendar date ticks every 5 days
                    for (day in 1..series.daysInMonth) {
                        if (day == 1 || day % 5 == 0 || day == series.daysInMonth) {
                            val x = xScale.scale(day.toDouble())
                            drawLine(
                                color = Color(0xFF3949AB).copy(alpha = 0.25f),
                                start = Offset(x, padTop),
                                end = Offset(x, plotBottom),
                                strokeWidth = 1f
                            )
                        }
                    }

                    // 3. Compute D3 data points and monotone cubic segments across calendar dates
                    val points = series.nodes.map { node ->
                        D3Point(
                            x = xScale.scale(node.dayOfMonth.toDouble()),
                            y = yScale.scale(node.illuminationFraction)
                        )
                    }
                    val segments = LunarD3ScaleEngine.buildMonotoneCubicSegments(points)

                    if (points.isNotEmpty()) {
                        val linePath = Path().apply {
                            val first = points.first()
                            moveTo(first.x, first.y)
                            segments.forEach { seg ->
                                cubicTo(
                                    seg.c1.x,
                                    seg.c1.y,
                                    seg.c2.x,
                                    seg.c2.y,
                                    seg.p1.x,
                                    seg.p1.y
                                )
                            }
                        }

                        val areaPath = Path().apply {
                            addPath(linePath)
                            val last = points.last()
                            val first = points.first()
                            lineTo(last.x, plotBottom)
                            lineTo(first.x, plotBottom)
                            close()
                        }

                        // Fill area under D3 lunar illumination curve
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFFFD54F).copy(alpha = 0.42f),
                                    Color(0xFF5C6BC0).copy(alpha = 0.16f),
                                    Color.Transparent
                                ),
                                startY = padTop,
                                endY = plotBottom
                            )
                        )

                        // Stroke D3 lunar illumination curve
                        drawPath(
                            path = linePath,
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF90CAF9),
                                    Color(0xFFFFD54F),
                                    Color(0xFFFFE082),
                                    Color(0xFF90CAF9)
                                )
                            ),
                            style = Stroke(
                                width = 3f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // 4. Plot daily calendar date nodes and highlight Purnima / Amavasya / Ekadashi milestones
                    series.nodes.forEach { node ->
                        val ptX = xScale.scale(node.dayOfMonth.toDouble())
                        val ptY = yScale.scale(node.illuminationFraction)
                        when (node.milestoneType) {
                            LunarMilestoneType.PURNIMA -> {
                                drawCircle(
                                    color = Color(0xFFFFD54F).copy(alpha = 0.35f),
                                    radius = 8f,
                                    center = Offset(ptX, ptY)
                                )
                                drawCircle(
                                    color = Color(0xFFFFD54F),
                                    radius = 4.5f,
                                    center = Offset(ptX, ptY)
                                )
                            }
                            LunarMilestoneType.AMAVASYA -> {
                                drawCircle(
                                    color = Color(0xFF81D4FA),
                                    radius = 5f,
                                    center = Offset(ptX, ptY)
                                )
                                drawCircle(
                                    color = Color(0xFF0D132A),
                                    radius = 2.8f,
                                    center = Offset(ptX, ptY)
                                )
                            }
                            LunarMilestoneType.SHUKLA_EKADASHI,
                            LunarMilestoneType.KRISHNA_EKADASHI -> {
                                drawCircle(
                                    color = Color(0xFFFFAB91),
                                    radius = 3.6f,
                                    center = Offset(ptX, ptY)
                                )
                            }
                            else -> {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.38f),
                                    radius = 1.8f,
                                    center = Offset(ptX, ptY)
                                )
                            }
                        }
                    }

                    // 5. Highlight currently selected calendar date with vertical crosshair & glowing marker
                    val selectedX = xScale.scale(series.selectedNode.dayOfMonth.toDouble())
                    val selectedY = yScale.scale(series.selectedNode.illuminationFraction)

                    drawLine(
                        color = Color(0xFFFFD54F).copy(alpha = 0.85f),
                        start = Offset(selectedX, padTop * 0.5f),
                        end = Offset(selectedX, plotBottom),
                        strokeWidth = 2f
                    )
                    drawCircle(
                        color = Color(0xFFFFD54F).copy(alpha = 0.35f),
                        radius = 11f,
                        center = Offset(selectedX, selectedY)
                    )
                    drawCircle(
                        color = Color(0xFFFFF8E1),
                        radius = 6f,
                        center = Offset(selectedX, selectedY)
                    )
                    drawCircle(
                        color = Color(0xFF0D132A),
                        radius = 2.5f,
                        center = Offset(selectedX, selectedY)
                    )
                }
            }

            // Bottom X-Axis Calendar Date Labels (Day 1 .. Middle Days .. End of Month)
            val tickDays = remember(series.daysInMonth) {
                listOf(
                    1,
                    7,
                    14,
                    21,
                    series.daysInMonth
                ).distinct()
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tickDays.forEach { dayNum ->
                    val isCurrent = dayNum == series.selectedNode.dayOfMonth
                    val labelDay = language.formatNumber(dayNum, useNativeNumerals)
                    Text(
                        text = "$monthName $labelDay",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCurrent) Color(0xFFFFD54F) else Color(0xFFB0BEC5),
                        modifier = Modifier.clickable { onSelectDay(dayNum) }
                    )
                }
            }
        }
    }
}
