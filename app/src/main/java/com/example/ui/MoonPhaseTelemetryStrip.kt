package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.holidays.PanchangInfo
import kotlin.math.cos
import kotlin.math.roundToInt

/**
 * Compact Material 3 lunar phase telemetry strip rendering an astronomically accurate
 * waxing/waning lunar disc (Canvas), localized phase name, illumination percentage,
 * lunar age, and local Moonrise (Chandrodaya) / Moonset (Chandrast) times.
 */
@Composable
fun MoonPhaseTelemetryStrip(
    panchang: PanchangInfo,
    formatText: (String) -> String,
    modifier: Modifier = Modifier
) {
    if (panchang.moonPhaseName.isBlank() && panchang.moonriseTime.isBlank()) return

    val litColor = MaterialTheme.colorScheme.primary
    val shadowColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val rimColor = MaterialTheme.colorScheme.outlineVariant

    val elongation = panchang.elongationDeg
    val isWaxing = elongation <= 180.0
    val ageText = String.format(java.util.Locale.US, "%.1f", panchang.lunarAgeDays)
    val phaseA11y = "${panchang.moonPhaseName}, ${panchang.moonIlluminationPercent} percent illuminated"

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("panchang_moon_phase_strip")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .size(44.dp)
                    .semantics { contentDescription = phaseA11y }
            ) {
                val radius = size.minDimension * 0.45f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val rect = Rect(cx - radius, cy - radius, cx + radius, cy + radius)

                // Dark lunar disc background
                drawCircle(color = shadowColor, radius = radius, center = Offset(cx, cy))

                // Illuminated crescent/quarter/gibbous/full portion from Sun-Moon elongation
                val phaseFraction = ((1.0 - cos(Math.toRadians(elongation))) / 2.0).toFloat()
                if (phaseFraction > 0.02f) {
                    if (phaseFraction >= 0.98f) {
                        drawCircle(color = litColor, radius = radius, center = Offset(cx, cy))
                    } else {
                        val termHalfWidth = radius * cos(Math.toRadians(elongation)).toFloat()
                        val path = Path().apply {
                            if (isWaxing) {
                                // Lit on the right half
                                arcTo(rect, -90f, 180f, false)
                                val innerRect = Rect(
                                    cx - kotlin.math.abs(termHalfWidth),
                                    cy - radius,
                                    cx + kotlin.math.abs(termHalfWidth),
                                    cy + radius
                                )
                                val sweep = if (termHalfWidth >= 0f) -180f else 180f
                                arcTo(innerRect, 90f, sweep, false)
                            } else {
                                // Lit on the left half
                                arcTo(rect, 90f, 180f, false)
                                val innerRect = Rect(
                                    cx - kotlin.math.abs(termHalfWidth),
                                    cy - radius,
                                    cx + kotlin.math.abs(termHalfWidth),
                                    cy + radius
                                )
                                val sweep = if (termHalfWidth >= 0f) -180f else 180f
                                arcTo(innerRect, -90f, sweep, false)
                            }
                            close()
                        }
                        drawPath(path = path, color = litColor)
                    }
                }

                // Crisp rim outline
                drawCircle(
                    color = rimColor,
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = panchang.moonPhaseName.ifBlank { "Moon Phase" },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = formatText(
                        "${panchang.moonIlluminationPercent}% lit · Age ${ageText}d · ${elongation.roundToInt()}°"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (panchang.moonriseTime.isNotBlank() || panchang.moonsetTime.isNotBlank()) {
                    Text(
                        text = formatText(
                            "Moonrise ${panchang.moonriseTime} · Moonset ${panchang.moonsetTime}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
