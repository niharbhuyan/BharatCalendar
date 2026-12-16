package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.panchang.ChoghadiyaHoraDayReport
import com.example.data.panchang.ChoghadiyaNature
import com.example.data.panchang.ChoghadiyaTimeLookupResult
import com.example.data.panchang.DetailedChoghadiyaSlot
import com.example.data.panchang.MuhuratTimingWindow

/**
 * Interactive Day (8 slots) & Night (8 slots) Choghadiya Timeline Canvas.
 * Tapping any segment selects that Choghadiya and updates the Exact Time Calculator.
 */
@Composable
fun ChoghadiyaDayNightTimelineCanvas(
    report: ChoghadiyaHoraDayReport,
    selectedClockMinute: Int,
    onSelectSlotMidpoint: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val textMeasurer = rememberTextMeasurer()

    val selectedVedicMinute = if (selectedClockMinute < report.sunriseMinutes) {
        selectedClockMinute + 24 * 60
    } else {
        selectedClockMinute
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("choghadiya_day_night_timeline_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Day & Night Chogadiya Map (Tap Slot)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = scheme.primaryContainer
                ) {
                    Text(
                        text = "${report.auspiciousChoghadiyaCount} Shubh · ${report.inauspiciousChoghadiyaCount} Ashubh",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Daytime 8-slot bar
            ChoghadiyaStripLabelRow(
                title = "Day Chogadiya (${report.sunriseLabel} → ${report.sunsetLabel})",
                isDay = true
            )
            ChoghadiyaSegmentedStripCanvas(
                slots = report.dayChoghadiyas,
                selectedVedicMinute = selectedVedicMinute,
                textMeasurer = textMeasurer,
                testTagName = "choghadiya_day_timeline_canvas",
                onSelectSlot = { slot ->
                    val mid = ((slot.startMinutesFromMidnight + slot.endMinutesFromMidnight) / 2) % (24 * 60)
                    onSelectSlotMidpoint(mid)
                }
            )

            // Nighttime 8-slot bar
            ChoghadiyaStripLabelRow(
                title = "Night Chogadiya (${report.sunsetLabel} → Next Sunrise)",
                isDay = false
            )
            ChoghadiyaSegmentedStripCanvas(
                slots = report.nightChoghadiyas,
                selectedVedicMinute = selectedVedicMinute,
                textMeasurer = textMeasurer,
                testTagName = "choghadiya_night_timeline_canvas",
                onSelectSlot = { slot ->
                    val mid = ((slot.startMinutesFromMidnight + slot.endMinutesFromMidnight) / 2) % (24 * 60)
                    onSelectSlotMidpoint(mid)
                }
            )

            // Legend row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChoghadiyaLegendChip("Amrit (Best)", scheme.primary, scheme.onPrimary)
                ChoghadiyaLegendChip("Shubh / Labh", scheme.tertiary, scheme.onTertiary)
                ChoghadiyaLegendChip("Char (Good)", scheme.secondary, scheme.onSecondary)
                ChoghadiyaLegendChip("Udveg / Kaal / Rog", scheme.error, scheme.onError)
            }
        }
    }
}

@Composable
private fun ChoghadiyaStripLabelRow(
    title: String,
    isDay: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
            contentDescription = null,
            tint = if (isDay) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChoghadiyaSegmentedStripCanvas(
    slots: List<DetailedChoghadiyaSlot>,
    selectedVedicMinute: Int,
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    testTagName: String,
    onSelectSlot: (DetailedChoghadiyaSlot) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    if (slots.isEmpty()) return

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .pointerInput(slots) {
                detectTapGestures { offset ->
                    val idx = ((offset.x / size.width.coerceAtLeast(1)) * slots.size)
                        .toInt()
                        .coerceIn(0, slots.lastIndex)
                    onSelectSlot(slots[idx])
                }
            }
            .testTag(testTagName)
    ) {
        val count = slots.size
        val gapPx = 4.dp.toPx()
        val totalGaps = gapPx * (count - 1)
        val segWidth = ((size.width - totalGaps) / count).coerceAtLeast(8f)
        val corner = CornerRadius(10.dp.toPx(), 10.dp.toPx())

        slots.forEachIndexed { idx, slot ->
            val left = idx * (segWidth + gapPx)
            val isSelected = selectedVedicMinute in slot.startMinutesFromMidnight until slot.endMinutesFromMidnight

            val bgColor: Color
            val fgColor: Color
            when {
                slot.overlapsRahuKaal || !slot.nature.isAuspicious -> {
                    bgColor = if (isSelected) scheme.error else scheme.errorContainer
                    fgColor = if (isSelected) scheme.onError else scheme.onErrorContainer
                }
                slot.nature == ChoghadiyaNature.AMRIT -> {
                    bgColor = if (isSelected) scheme.primary else scheme.primaryContainer
                    fgColor = if (isSelected) scheme.onPrimary else scheme.onPrimaryContainer
                }
                slot.nature == ChoghadiyaNature.SHUBH || slot.nature == ChoghadiyaNature.LABH -> {
                    bgColor = if (isSelected) scheme.tertiary else scheme.tertiaryContainer
                    fgColor = if (isSelected) scheme.onTertiary else scheme.onTertiaryContainer
                }
                else -> {
                    bgColor = if (isSelected) scheme.secondary else scheme.secondaryContainer
                    fgColor = if (isSelected) scheme.onSecondary else scheme.onSecondaryContainer
                }
            }

            drawRoundRect(
                color = bgColor,
                topLeft = Offset(left, 4.dp.toPx()),
                size = Size(segWidth, size.height - 8.dp.toPx()),
                cornerRadius = corner
            )

            if (isSelected || slot.isCurrentActive) {
                drawRoundRect(
                    color = if (isSelected) scheme.onSurface else scheme.primary,
                    topLeft = Offset(left, 4.dp.toPx()),
                    size = Size(segWidth, size.height - 8.dp.toPx()),
                    cornerRadius = corner,
                    style = Stroke(width = if (isSelected) 2.2.dp.toPx() else 1.4.dp.toPx())
                )
            }

            // Caution dot for Rahu Kaal / Vara Vela / Kaal Ratri
            if (slot.overlapsRahuKaal || slot.specialCautionTag != null) {
                drawCircle(
                    color = scheme.error,
                    radius = 3.dp.toPx(),
                    center = Offset(left + segWidth - 6.dp.toPx(), 10.dp.toPx())
                )
            }

            // Live NOW indicator marker inside active slot
            if (slot.isCurrentActive) {
                val progressX = left + segWidth * slot.activeProgressFraction.coerceIn(0.08f, 0.92f)
                drawLine(
                    color = scheme.onSurface,
                    start = Offset(progressX, 2.dp.toPx()),
                    end = Offset(progressX, size.height - 2.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )
            }

            val shortName = slot.name.take(3)
            val measured = textMeasurer.measure(
                text = shortName,
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = fgColor
                )
            )
            val textX = left + (segWidth - measured.size.width) / 2f
            val textY = (size.height - measured.size.height) / 2f
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(textX.coerceAtLeast(left + 2f), textY.coerceAtLeast(6f))
            )
        }
    }
}

@Composable
private fun ChoghadiyaLegendChip(
    label: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor.copy(alpha = 0.88f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

/**
 * Interactive Exact-Time Muhurat Calculator: lets the user check any clock time
 * (Day or Night) to see whether it is Auspicious or Inauspicious with full Choghadiya,
 * Planetary Hora, and Muhurat breakdown.
 */
@Composable
fun ChoghadiyaTimeCalculatorCard(
    report: ChoghadiyaHoraDayReport,
    queryMinuteOfDay: Int,
    nowClockMin: Int,
    onChangeQueryMinute: (Int) -> Unit,
    onSaveReminder: (ChoghadiyaTimeLookupResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val lookup = report.lookupAtClockMinute(queryMinuteOfDay)
    val isPm = queryMinuteOfDay >= 12 * 60

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (lookup.isRecommended) scheme.primary.copy(alpha = 0.55f) else scheme.error.copy(alpha = 0.55f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("choghadiya_time_calculator_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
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
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Check Any Day / Night Timing",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Instant Shubh vs Ashubh Muhurat Calculator",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (lookup.isDaytime) scheme.primaryContainer else scheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (lookup.isDaytime) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
                            contentDescription = null,
                            tint = if (lookup.isDaytime) scheme.onPrimaryContainer else scheme.onSecondaryContainer,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (lookup.isDaytime) "Daytime" else "Nighttime",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (lookup.isDaytime) scheme.onPrimaryContainer else scheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Interactive Time Stepper Row
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = scheme.surface,
                border = BorderStroke(1.dp, scheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val next = (queryMinuteOfDay - 60 + 24 * 60) % (24 * 60)
                                onChangeQueryMinute(next)
                            },
                            modifier = Modifier.testTag("calc_minus_hour_button")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Subtract 1 hour")
                        }
                        TextButton(
                            onClick = {
                                val next = (queryMinuteOfDay - 15 + 24 * 60) % (24 * 60)
                                onChangeQueryMinute(next)
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("calc_minus_15m_button")
                        ) {
                            Text("-15m", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = lookup.formattedQueryTime,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = scheme.primary,
                            modifier = Modifier.testTag("calc_selected_time_text")
                        )
                        TextButton(
                            onClick = {
                                val toggled = (queryMinuteOfDay + 12 * 60) % (24 * 60)
                                onChangeQueryMinute(toggled)
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("calc_toggle_ampm_button")
                        ) {
                            Text(
                                text = if (isPm) "Switch to AM" else "Switch to PM",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = {
                                val next = (queryMinuteOfDay + 15) % (24 * 60)
                                onChangeQueryMinute(next)
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("calc_plus_15m_button")
                        ) {
                            Text("+15m", fontWeight = FontWeight.SemiBold)
                        }
                        IconButton(
                            onClick = {
                                val next = (queryMinuteOfDay + 60) % (24 * 60)
                                onChangeQueryMinute(next)
                            },
                            modifier = Modifier.testTag("calc_plus_hour_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add 1 hour")
                        }
                    }
                }
            }

            // Quick Time Jump Chips
            val quickTimes = listOf(
                "Now" to nowClockMin,
                "Brahma" to (report.sunriseMinutes - 72 + 24 * 60) % (24 * 60),
                "Sunrise" to report.sunriseMinutes,
                "Noon" to ((report.sunriseMinutes + report.sunsetMinutes) / 2),
                "Sunset" to report.sunsetMinutes,
                "Midnight" to 0
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickTimes.forEach { (label, min) ->
                    val isNear = kotlin.math.abs(queryMinuteOfDay - min) <= 5
                    FilterChip(
                        selected = isNear,
                        onClick = { onChangeQueryMinute(min) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("calc_preset_${label.lowercase()}")
                    )
                }
            }

            // Live Verdict Banner
            val bannerBg = if (lookup.isRecommended) scheme.primaryContainer.copy(alpha = 0.52f)
                else scheme.errorContainer.copy(alpha = 0.6f)
            val bannerFg = if (lookup.isRecommended) scheme.onPrimaryContainer else scheme.onErrorContainer

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bannerBg,
                border = BorderStroke(
                    1.dp,
                    if (lookup.isRecommended) scheme.primary.copy(alpha = 0.45f) else scheme.error.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_verdict_banner")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (lookup.isRecommended) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = bannerFg,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = lookup.verdictTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = bannerFg,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = lookup.verdictSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = bannerFg
                    )

                    if (lookup.overlappingMuhurats.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            lookup.overlappingMuhurats.forEach { m ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (m.isAuspicious) scheme.tertiaryContainer else scheme.error
                                ) {
                                    Text(
                                        text = "${m.title} (${m.timeWindowLabel})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (m.isAuspicious) scheme.onTertiaryContainer else scheme.onError,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onSaveReminder(lookup) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("calc_save_reminder_button")
                    ) {
                        Icon(Icons.Rounded.AddAlert, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Set Reminder for ${lookup.formattedQueryTime} (${lookup.choghadiya.name})",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private enum class MuhuratFilterTab(val label: String) {
    AUSPICIOUS("Auspicious (Shubh)"),
    INAUSPICIOUS("Inauspicious (Avoid)")
}

/**
 * Dedicated Auspicious (Brahma, Abhijit, Godhuli, Nishita) & Inauspicious
 * (Rahu Kaal, Yamaganda, Gulika, Vara Vela, Kaal Vela, Kaal Ratri) Muhurat table.
 */
@Composable
fun DailyMuhuratsSummaryCard(
    report: ChoghadiyaHoraDayReport,
    onInspectWindow: (MuhuratTimingWindow) -> Unit,
    onSaveReminder: (MuhuratTimingWindow) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    var selectedTab by rememberSaveable { mutableStateOf(MuhuratFilterTab.AUSPICIOUS) }
    val activeList = if (selectedTab == MuhuratFilterTab.AUSPICIOUS) {
        report.auspiciousMuhurats
    } else {
        report.inauspiciousMuhurats
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_muhurats_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Day & Night Muhurats (Shubh & Ashubh Kaal)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                MuhuratFilterTab.entries.forEachIndexed { idx, tab ->
                    SegmentedButton(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = MuhuratFilterTab.entries.size
                        ),
                        icon = {
                            Icon(
                                imageVector = if (tab == MuhuratFilterTab.AUSPICIOUS) {
                                    Icons.Rounded.AutoAwesome
                                } else {
                                    Icons.Rounded.WarningAmber
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("muhurat_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            activeList.forEachIndexed { idx, window ->
                if (idx > 0) {
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))
                }
                MuhuratWindowRow(
                    window = window,
                    onInspect = { onInspectWindow(window) },
                    onSaveReminder = { onSaveReminder(window) }
                )
            }
        }
    }
}

@Composable
private fun MuhuratWindowRow(
    window: MuhuratTimingWindow,
    onInspect: () -> Unit,
    onSaveReminder: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val pillBg = if (window.isAuspicious) scheme.tertiaryContainer else scheme.errorContainer
    val pillFg = if (window.isAuspicious) scheme.onTertiaryContainer else scheme.onErrorContainer

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("muhurat_window_${window.id}"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (window.isDaytime) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
                    contentDescription = if (window.isDaytime) "Daytime Muhurat" else "Nighttime Muhurat",
                    tint = if (window.isAuspicious) scheme.tertiary else scheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Column {
                    Text(
                        text = window.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (window.isAuspicious) scheme.onSurface else scheme.error
                    )
                    Text(
                        text = window.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = pillBg
            ) {
                Text(
                    text = window.timeWindowLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = pillFg,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Text(
            text = window.guidance,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onInspect,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("inspect_muhurat_${window.id}")
            ) {
                Text("Check in Calc", style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.width(8.dp))
            TextButton(
                onClick = onSaveReminder,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("remind_muhurat_${window.id}")
            ) {
                Icon(Icons.Rounded.AddAlert, contentDescription = "Set Muhurat reminder", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Remind", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

/**
 * Formats the complete Day & Night Choghadiya + Muhurats report for sharing via Android's share sheet.
 */
fun buildShareableChoghadiyaText(
    report: ChoghadiyaHoraDayReport,
    localizedDateTitle: String
): String = buildString {
    appendLine("Daily Chogadiya & Muhurat Timings")
    appendLine("$localizedDateTitle · ${report.locationLabel}")
    appendLine("Sunrise: ${report.sunriseLabel} | Sunset: ${report.sunsetLabel}")
    appendLine()
    appendLine("Auspicious Muhurats (Shubh):")
    report.auspiciousMuhurats.forEach { m ->
        appendLine("• ${m.title}: ${m.timeWindowLabel}")
    }
    appendLine()
    appendLine("Inauspicious Timings (Avoid):")
    report.inauspiciousMuhurats.forEach { m ->
        appendLine("• ${m.title}: ${m.timeWindowLabel}")
    }
    appendLine()
    appendLine("Daytime Chogadiya (8):")
    report.dayChoghadiyas.forEach { s ->
        val tag = if (s.nature.isAuspicious && !s.overlapsRahuKaal) "Shubh" else "Ashubh"
        appendLine("${s.indexOneBased}. ${s.name} [$tag]: ${s.timeWindowLabel}")
    }
    appendLine()
    appendLine("Nighttime Chogadiya (8):")
    report.nightChoghadiyas.forEach { s ->
        val tag = if (s.nature.isAuspicious && !s.overlapsRahuKaal) "Shubh" else "Ashubh"
        appendLine("${s.indexOneBased}. ${s.name} [$tag]: ${s.timeWindowLabel}")
    }
}
