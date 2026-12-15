package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.panchang.Navagraha
import com.example.data.panchang.PlanetaryDignity
import com.example.data.panchang.PlanetaryPosition
import com.example.data.panchang.PlanetaryPositionsEngine
import com.example.data.panchang.VedicPlanetarySnapshot
import com.example.localization.IndianLanguage

private enum class PlanetaryDiagramMode(val label: String) {
    ZODIAC_WHEEL("Wheel"),
    KUNDLI_CHART("Kundli"),
    TRANSIT_CURVE("Transits"),
    DEGREE_BARS("Degrees")
}

/**
 * Interactive Vedic Planetary Positions & Gochar Transit Diagrams card embedded inside
 * the Vedic Panchang view and Grahan/Gochar section.
 */
@Composable
fun VedicPlanetaryDiagramsCard(
    year: Int,
    monthOneBased: Int,
    day: Int,
    language: IndianLanguage,
    modifier: Modifier = Modifier
) {
    val snapshot = remember(year, monthOneBased, day, language.code) {
        PlanetaryPositionsEngine.computeSnapshot(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            hourIst = 6.0,
            language = language
        )
    }

    var diagramMode by rememberSaveable { mutableStateOf(PlanetaryDiagramMode.ZODIAC_WHEEL) }
    var selectedGraha by rememberSaveable { mutableStateOf(Navagraha.CHANDRA) }
    var isNorthIndianKundli by rememberSaveable { mutableStateOf(true) }
    var visibleTransitGrahas by remember {
        mutableStateOf(setOf(Navagraha.SURYA, Navagraha.MANGALA, Navagraha.GURU, Navagraha.SHANI, Navagraha.RAHU))
    }

    val selectedPosition = snapshot.positionOf(selectedGraha)
    val selectedAspects = remember(snapshot, selectedGraha) {
        snapshot.aspects.filter { it.first == selectedGraha || it.second == selectedGraha }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("vedic_planetary_diagrams_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = "Navagraha Planetary Diagrams",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(9.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Navagraha Positions & Transit Charts",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Nirayana Lahiri Sidereal (%.2f°) · ${snapshot.dateIso}".format(snapshot.ayanamsaDeg),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 4-Mode Diagram Switcher
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                PlanetaryDiagramMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = diagramMode == mode,
                        onClick = { diagramMode = mode },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = PlanetaryDiagramMode.entries.size
                        ),
                        icon = {
                            Icon(
                                imageVector = when (mode) {
                                    PlanetaryDiagramMode.ZODIAC_WHEEL -> Icons.Rounded.TrackChanges
                                    PlanetaryDiagramMode.KUNDLI_CHART -> Icons.Rounded.GridView
                                    PlanetaryDiagramMode.TRANSIT_CURVE -> Icons.Rounded.AutoGraph
                                    PlanetaryDiagramMode.DEGREE_BARS -> Icons.Rounded.BarChart
                                },
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        modifier = Modifier.testTag("planetary_diagram_tab_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Main Visual Diagram Area
            when (diagramMode) {
                PlanetaryDiagramMode.ZODIAC_WHEEL -> {
                    ZodiacWheelDiagramCanvas(
                        snapshot = snapshot,
                        selectedGraha = selectedGraha,
                        onSelectGraha = { selectedGraha = it }
                    )
                    Text(
                        text = "Tap any planet badge on the sidereal zodiac wheel to inspect its Nakshatra, Pada, speed, and active aspects (* denotes Vakri / Retrograde).",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PlanetaryDiagramMode.KUNDLI_CHART -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = isNorthIndianKundli,
                            onClick = { isNorthIndianKundli = true },
                            label = { Text("North Indian (Chandra Lagna)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kundli_chart_style_north")
                        )
                        FilterChip(
                            selected = !isNorthIndianKundli,
                            onClick = { isNorthIndianKundli = false },
                            label = { Text("South Indian Grid") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kundli_chart_style_south")
                        )
                    }
                    VedicTransitChartCanvas(
                        snapshot = snapshot,
                        isNorthIndianStyle = isNorthIndianKundli,
                        selectedGraha = selectedGraha,
                        onSelectGraha = { selectedGraha = it }
                    )
                }

                PlanetaryDiagramMode.TRANSIT_CURVE -> {
                    Text(
                        text = "${snapshot.year} Annual Ecliptic Gochar Trajectories (0° Mesha → 360° Meena)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        snapshot.annualTransitSeries.forEach { series ->
                            val active = series.graha in visibleTransitGrahas
                            FilterChip(
                                selected = active,
                                onClick = {
                                    visibleTransitGrahas = if (active && visibleTransitGrahas.size > 1) {
                                        visibleTransitGrahas - series.graha
                                    } else {
                                        visibleTransitGrahas + series.graha
                                    }
                                    selectedGraha = series.graha
                                },
                                label = { Text("${series.graha.symbol} ${series.graha.sanskritName}") },
                                modifier = Modifier.testTag("transit_toggle_${series.graha.id}")
                            )
                        }
                    }

                    PlanetaryTransitChartCanvas(
                        seriesList = snapshot.annualTransitSeries,
                        visibleGrahas = visibleTransitGrahas,
                        currentMonthOneBased = snapshot.monthOneBased,
                        selectedGraha = selectedGraha
                    )

                    // Compact Rashi ingress summaries for visible planets
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        snapshot.annualTransitSeries
                            .filter { it.graha in visibleTransitGrahas }
                            .forEach { series ->
                                Text(
                                    text = "${series.graha.symbol} ${series.graha.sanskritName}: ${series.rashiIngressSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                    }
                }

                PlanetaryDiagramMode.DEGREE_BARS -> {
                    PlanetaryDegreeBarsView(
                        snapshot = snapshot,
                        selectedGraha = selectedGraha,
                        onSelectGraha = { selectedGraha = it }
                    )
                }
            }

            // Quick-Select Navagraha Pill Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                snapshot.positions.forEach { pos ->
                    FilterChip(
                        selected = pos.graha == selectedGraha,
                        onClick = { selectedGraha = pos.graha },
                        label = {
                            val retroTag = if (pos.isRetrograde) " R" else ""
                            Text("${pos.graha.symbol} ${pos.graha.shortCode}$retroTag")
                        },
                        modifier = Modifier.testTag("select_graha_${pos.graha.id}")
                    )
                }
            }

            // Selected Planet Detail Inspector
            SelectedGrahaInspectorPanel(
                position = selectedPosition,
                aspects = selectedAspects.map { link ->
                    val other = if (link.first == selectedGraha) link.second else link.first
                    "${link.kind.label} with ${other.sanskritName} (orb %.1f°)".format(link.orbDeg)
                }
            )
        }
    }
}

@Composable
private fun PlanetaryDegreeBarsView(
    snapshot: VedicPlanetarySnapshot,
    selectedGraha: Navagraha,
    onSelectGraha: (Navagraha) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planetary_degree_bars_view")
    ) {
        snapshot.positions.forEach { pos ->
            val isSelected = pos.graha == selectedGraha
            val barColor = grahaThemeColor(pos.graha, scheme)
            Surface(
                onClick = { onSelectGraha(pos.graha) },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) {
                    scheme.primaryContainer.copy(alpha = 0.42f)
                } else {
                    scheme.surface
                },
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) scheme.primary else scheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${pos.graha.symbol} ${pos.graha.sanskritName} (${pos.graha.englishName})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )
                        Text(
                            text = "${pos.rashi.sanskritName} ${pos.formattedDegree()} · ${pos.formattedSpeed()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (pos.isRetrograde) scheme.error else scheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { pos.rashiProgressFraction },
                        color = barColor,
                        trackColor = scheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${pos.nakshatraName} · Pada ${pos.nakshatraPada}",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                        Text(
                            text = if (pos.isRetrograde) "Vakri · ${pos.dignity.label}" else pos.dignity.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = when (pos.dignity) {
                                PlanetaryDignity.EXALTED -> scheme.primary
                                PlanetaryDignity.DEBILITATED -> scheme.error
                                PlanetaryDignity.OWN_SIGN -> scheme.tertiary
                                PlanetaryDignity.NEUTRAL -> scheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedGrahaInspectorPanel(
    position: PlanetaryPosition,
    aspects: List<String>
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_graha_inspector_panel")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${position.graha.symbol} ${position.graha.sanskritName} (${position.graha.englishName})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (position.isRetrograde) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = if (position.isRetrograde) "Vakri (Retrograde)" else "Margi (Direct)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (position.isRetrograde) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = "Rashi: ${position.rashi.nativeSymbol} ${position.rashi.sanskritName} (${position.rashi.englishName}) at ${position.formattedDegree()} · Total %.1f°".format(
                    position.siderealLongitudeDeg
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Nakshatra: ${position.nakshatraName} (Pada ${position.nakshatraPada}) · Speed: ${position.formattedSpeed()} · ${position.dignity.label}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (aspects.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                aspects.take(3).forEach { aspectLabel ->
                    Text(
                        text = "• $aspectLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}
