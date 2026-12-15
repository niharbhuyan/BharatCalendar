package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.panchang.AuspiciousnessLevel
import com.example.data.panchang.ChoghadiyaHoraDayReport
import com.example.data.panchang.HourlyAuspiciousnessSlot

internal fun auspiciousnessColor(level: AuspiciousnessLevel, scheme: ColorScheme): Color = when (level) {
    AuspiciousnessLevel.PEAK_SHUBH -> scheme.primary
    AuspiciousnessLevel.SHUBH -> scheme.tertiary
    AuspiciousnessLevel.NEUTRAL -> scheme.secondary
    AuspiciousnessLevel.ASHUBH -> scheme.error
}

internal fun auspiciousnessContainerColor(level: AuspiciousnessLevel, scheme: ColorScheme): Color = when (level) {
    AuspiciousnessLevel.PEAK_SHUBH -> scheme.primaryContainer
    AuspiciousnessLevel.SHUBH -> scheme.tertiaryContainer
    AuspiciousnessLevel.NEUTRAL -> scheme.secondaryContainer
    AuspiciousnessLevel.ASHUBH -> scheme.errorContainer
}

internal fun auspiciousnessOnContainerColor(level: AuspiciousnessLevel, scheme: ColorScheme): Color = when (level) {
    AuspiciousnessLevel.PEAK_SHUBH -> scheme.onPrimaryContainer
    AuspiciousnessLevel.SHUBH -> scheme.onTertiaryContainer
    AuspiciousnessLevel.NEUTRAL -> scheme.onSecondaryContainer
    AuspiciousnessLevel.ASHUBH -> scheme.onErrorContainer
}

/**
 * Dual Live Spotlight Banner showing the currently running Choghadiya and Planetary Hora
 * (or the day's sunrise opening slots when inspecting a future/past date) plus Next Peak Window.
 */
@Composable
fun LiveChoghadiyaHoraHeroCard(
    report: ChoghadiyaHoraDayReport,
    onSelectPeakHour: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val displayChog = report.activeChoghadiya ?: report.dayChoghadiyas.first()
    val displayHora = report.activeHora ?: report.dayHoras.first()
    val isLiveNow = report.activeChoghadiya != null

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = scheme.primaryContainer.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("choghadiya_hora_live_hero_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (displayChog.isDaytime) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isLiveNow) "Live Auspiciousness Now" else "Sunrise Opening Windows",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = scheme.surface
                ) {
                    Text(
                        text = "${report.weekdayLord.symbol} ${report.weekdayLord.sanskritName} Day",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Active Choghadiya Mini Gauge
                val chogLevel = when {
                    displayChog.overlapsRahuKaal -> AuspiciousnessLevel.ASHUBH
                    displayChog.nature.isAuspicious -> AuspiciousnessLevel.PEAK_SHUBH
                    else -> AuspiciousnessLevel.ASHUBH
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = scheme.surface,
                    border = BorderStroke(1.dp, auspiciousnessColor(chogLevel, scheme).copy(alpha = 0.4f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "CHOGHADIYA",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${displayChog.name} (${if (displayChog.isDaytime) "Day" else "Night"})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = auspiciousnessColor(chogLevel, scheme),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = displayChog.timeWindowLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isLiveNow) {
                            LinearProgressIndicator(
                                progress = { displayChog.activeProgressFraction },
                                color = auspiciousnessColor(chogLevel, scheme),
                                trackColor = scheme.surfaceVariant,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                            )
                            Text(
                                text = "${displayChog.remainingMinutes} min remaining",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "${displayChog.durationMinutes} min · ${displayChog.rulingPlanet.sanskritName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Active Planetary Hora Mini Gauge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = scheme.surface,
                    border = BorderStroke(1.dp, auspiciousnessColor(displayHora.auspiciousness, scheme).copy(alpha = 0.4f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "PLANETARY HORA",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${displayHora.planet.symbol} ${displayHora.planet.sanskritName} Hora",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = auspiciousnessColor(displayHora.auspiciousness, scheme),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = displayHora.timeWindowLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isLiveNow) {
                            LinearProgressIndicator(
                                progress = { displayHora.activeProgressFraction },
                                color = auspiciousnessColor(displayHora.auspiciousness, scheme),
                                trackColor = scheme.surfaceVariant,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                            )
                            Text(
                                text = "${displayHora.remainingMinutes} min remaining",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = displayHora.auspiciousness.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Next Peak Auspicious Window Pill
            report.nextPeakWindow?.let { peak ->
                Surface(
                    onClick = { onSelectPeakHour(peak.hour24) },
                    shape = RoundedCornerShape(14.dp),
                    color = scheme.tertiaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("choghadiya_next_peak_window_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = scheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Best Upcoming Window: ${peak.hourRangeLabel} (${peak.score}/100)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onTertiaryContainer
                            )
                            Text(
                                text = "${peak.primaryChoghadiya.name} Choghadiya + ${peak.primaryHora.planet.sanskritName} Hora",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Inspect peak hour",
                            tint = scheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive 24-Hour Auspiciousness Ribbon Bar Chart drawn natively on Compose Canvas.
 * Displays composite hourly auspiciousness (0–100), Sunrise/Sunset markers, Rahu Kaal warnings,
 * and allows tapping any hour bar (00h–23h) to inspect its Choghadiya + Hora alignment.
 */
@Composable
fun HourlyAuspiciousnessRibbonCanvas(
    hourlySlots: List<HourlyAuspiciousnessSlot>,
    sunriseMinutes: Int,
    sunsetMinutes: Int,
    selectedHour24: Int,
    onSelectHour: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
                .testTag("hourly_auspiciousness_ribbon_canvas")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(hourlySlots) {
                        detectTapGestures { tap ->
                            val leftPad = 10.dp.toPx()
                            val rightPad = 10.dp.toPx()
                            val usableW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                            val frac = ((tap.x - leftPad) / usableW).coerceIn(0f, 0.999f)
                            val tappedHour = (frac * 24f).toInt().coerceIn(0, 23)
                            onSelectHour(tappedHour)
                        }
                    }
            ) {
                val leftPad = 10.dp.toPx()
                val rightPad = 10.dp.toPx()
                val topPad = 18.dp.toPx()
                val bottomPad = 26.dp.toPx()
                val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                val slotW = chartW / 24f
                val barGap = 2.dp.toPx()

                // Horizontal 50% and 80% threshold guides
                listOf(0.5f, 0.8f).forEach { levelFrac ->
                    val y = topPad + chartH * (1f - levelFrac)
                    drawLine(
                        color = scheme.outlineVariant.copy(alpha = 0.55f),
                        start = Offset(leftPad, y),
                        end = Offset(leftPad + chartW, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    )
                }

                // Draw 24 hourly bars
                hourlySlots.forEach { slot ->
                    val x = leftPad + slot.hour24 * slotW + barGap / 2f
                    val barW = (slotW - barGap).coerceAtLeast(3f)
                    val barH = ((slot.score / 100f) * chartH).coerceAtLeast(6.dp.toPx())
                    val y = topPad + chartH - barH
                    val isSelected = slot.hour24 == selectedHour24
                    val baseColor = auspiciousnessColor(slot.level, scheme)

                    if (isSelected) {
                        drawRoundRect(
                            color = scheme.primaryContainer.copy(alpha = 0.45f),
                            topLeft = Offset(x - 1.5.dp.toPx(), topPad),
                            size = Size(barW + 3.dp.toPx(), chartH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }

                    drawRoundRect(
                        color = if (isSelected) baseColor else baseColor.copy(alpha = 0.78f),
                        topLeft = Offset(x, y),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    if (slot.isCurrentHour) {
                        drawCircle(
                            color = scheme.onSurface,
                            radius = 3.5.dp.toPx(),
                            center = Offset(x + barW / 2f, topPad - 7.dp.toPx())
                        )
                    }
                }

                // Sunrise & Sunset vertical markers
                val sunriseX = leftPad + (sunriseMinutes / (24f * 60f)) * chartW
                val sunsetX = leftPad + (sunsetMinutes / (24f * 60f)) * chartW
                listOf(sunriseX to "☀", sunsetX to "☾").forEach { (mx, icon) ->
                    drawLine(
                        color = scheme.primary.copy(alpha = 0.55f),
                        start = Offset(mx, topPad),
                        end = Offset(mx, topPad + chartH),
                        strokeWidth = 1.2.dp.toPx()
                    )
                    val m = textMeasurer.measure(
                        text = icon,
                        style = TextStyle(fontSize = 10.sp, color = scheme.primary)
                    )
                    drawText(m, topLeft = Offset(mx - m.size.width / 2f, 2.dp.toPx()))
                }

                // X-axis labels every 3 hours
                listOf(0 to "12a", 3 to "3a", 6 to "6a", 9 to "9a", 12 to "12p", 15 to "3p", 18 to "6p", 21 to "9p").forEach { (h, label) ->
                    val lx = leftPad + h * slotW + slotW / 2f
                    val m = textMeasurer.measure(
                        text = label,
                        style = TextStyle(fontSize = 9.sp, color = scheme.onSurfaceVariant)
                    )
                    drawText(m, topLeft = Offset((lx - m.size.width / 2f).coerceIn(0f, size.width - m.size.width), topPad + chartH + 6.dp.toPx()))
                }
            }
        }

        // Compact legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegendDotLabel("Peak", scheme.primary)
            LegendDotLabel("Shubh", scheme.tertiary)
            LegendDotLabel("Moderate", scheme.secondary)
            LegendDotLabel("Caution/Rahu", scheme.error)
        }
    }
}

@Composable
private fun LegendDotLabel(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            color = color,
            shape = RoundedCornerShape(50),
            modifier = Modifier.size(8.dp)
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
