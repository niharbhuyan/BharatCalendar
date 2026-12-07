package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.holidays.PanchangLocalization
import com.example.data.panchang.BirthChartResult
import com.example.data.panchang.KundaliChartStyle
import com.example.data.panchang.LunarAnniversaryEngine
import com.example.data.panchang.LunarAnniversaryType
import com.example.data.panchang.ResolvedLunarAnniversary
import com.example.data.panchang.VedicKundaliEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate
import java.util.Locale

@Composable
fun LunarAnniversaryTrackerSection(
    language: IndianLanguage,
    anniversaries: List<ResolvedLunarAnniversary>,
    onAddAnniversary: (
        title: String,
        personName: String,
        type: LunarAnniversaryType,
        masaIndex: Int,
        isShukla: Boolean,
        tithiNumber: Int,
        notes: String
    ) -> Unit,
    onDeleteAnniversary: (String) -> Unit,
    onSyncReminder: (ResolvedLunarAnniversary) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Janma-Tithi & Shraddha Tracker",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Auto-computes each year's exact Gregorian date from Masa, Paksha & Tithi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_lunar_anniversary_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add lunar anniversary", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Tithi")
            }
        }

        if (anniversaries.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "No family Tithi anniversaries saved yet",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Track family lunar birthdays (Janma-Tithi), ancestral Shraddha / Barshika dates, or Vivah-Tithi anniversaries. Dates roll over automatically every year.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            anniversaries.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lunar_anniversary_${item.record.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.record.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (item.record.personName.isNotBlank()) {
                                    Text(
                                        text = "${item.record.personName} · ${item.record.type.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                } else {
                                    Text(
                                        text = item.record.type.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (item.daysUntil <= 7) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                }
                            ) {
                                Text(
                                    text = when (item.daysUntil) {
                                        0 -> "Today"
                                        1 -> "Tomorrow"
                                        else -> "In ${item.daysUntil}d"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.daysUntil <= 7) {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "${item.masaLabel} · ${item.pakshaLabel} · ${item.tithiLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Next Gregorian Date: ${item.nextDateIso} · Nakshatra: ${item.nakshatraOnDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssistChip(
                                onClick = {
                                    onJumpToDate(CalendarDate(item.nextYear, item.nextMonth, item.nextDay))
                                },
                                label = { Text("View Date") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                            AssistChip(
                                onClick = { onSyncReminder(item) },
                                label = { Text("Sync Reminder") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { onDeleteAnniversary(item.record.id) }) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete lunar anniversary",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddLunarAnniversaryDialog(
            language = language,
            onDismiss = { showAddDialog = false },
            onSave = { title, person, type, masaIdx, isShukla, tithiNum, notes ->
                onAddAnniversary(title, person, type, masaIdx, isShukla, tithiNum, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddLunarAnniversaryDialog(
    language: IndianLanguage,
    onDismiss: () -> Unit,
    onSave: (String, String, LunarAnniversaryType, Int, Boolean, Int, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var personName by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(LunarAnniversaryType.JANMA_TITHI) }
    var masaIndex by remember { mutableIntStateOf(0) }
    var isShukla by remember { mutableStateOf(true) }
    var tithiNumber by remember { mutableIntStateOf(11) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Lunar Tithi Anniversary", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g., Baba's Barshika / Mom's Janma-Tithi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text("Family Member Name (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Observance Type", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LunarAnniversaryType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t.label.substringBefore(" (")) }
                        )
                    }
                }

                Text("Hindu Masa (Lunar Month)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (0..11).forEach { idx ->
                        val label = language.hinduMonths.getOrElse(idx) { IndianLanguage.DEFAULT_HINDU_MONTHS[idx] }
                        FilterChip(
                            selected = masaIndex == idx,
                            onClick = { masaIndex = idx },
                            label = { Text(label) }
                        )
                    }
                }

                Text("Paksha (Fortnight)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isShukla,
                        onClick = { isShukla = true },
                        label = { Text(PanchangLocalization.pakshaName(language.code, true)) }
                    )
                    FilterChip(
                        selected = !isShukla,
                        onClick = { isShukla = false },
                        label = { Text(PanchangLocalization.pakshaName(language.code, false)) }
                    )
                }

                Text("Tithi (1–15)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..15).forEach { num ->
                        val tithiIdx = LunarAnniversaryEngine.tithiIndexFromPakshaAndNumber(isShukla, num)
                        val tLabel = PanchangLocalization.tithiName(language.code, tithiIdx)
                        FilterChip(
                            selected = tithiNumber == num,
                            onClick = { tithiNumber = num },
                            label = { Text("$num · $tLabel") }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Ritual Notes / Temple / Brahmin Bhojana (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(title, personName, type, masaIndex, isShukla, tithiNumber, notes)
                },
                modifier = Modifier.testTag("save_lunar_anniversary_button")
            ) {
                Text("Save & Sync")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun VedicKundaliAndMatchSection(
    language: IndianLanguage,
    onAskAi: (String) -> Unit
) {
    var modeIsMatch by remember { mutableStateOf(false) }

    // Birth chart inputs
    var personName by remember { mutableStateOf("Janma Patrika") }
    var birthYearText by remember { mutableStateOf("1995") }
    var birthMonthText by remember { mutableStateOf("8") }
    var birthDayText by remember { mutableStateOf("15") }
    var birthHourText by remember { mutableStateOf("9") }
    var birthMinuteText by remember { mutableStateOf("30") }
    var selectedCity by remember { mutableStateOf(VedicKundaliEngine.CITY_PRESETS.first()) }
    var chartStyle by remember { mutableStateOf(KundaliChartStyle.EAST_ODIA) }

    // Ashtakoota matching inputs
    var brideRashiIdx by remember { mutableIntStateOf(3) }
    var brideNakIdx by remember { mutableIntStateOf(7) }
    var groomRashiIdx by remember { mutableIntStateOf(0) }
    var groomNakIdx by remember { mutableIntStateOf(0) }

    val birthChart = remember(
        personName, birthYearText, birthMonthText, birthDayText, birthHourText, birthMinuteText, selectedCity, language.code
    ) {
        VedicKundaliEngine.computeBirthChart(
            personName = personName,
            year = birthYearText.toIntOrNull()?.coerceIn(1900, 2100) ?: 1995,
            monthOneBased = birthMonthText.toIntOrNull()?.coerceIn(1, 12) ?: 8,
            day = birthDayText.toIntOrNull()?.coerceIn(1, 31) ?: 15,
            hour24 = birthHourText.toIntOrNull()?.coerceIn(0, 23) ?: 9,
            minute = birthMinuteText.toIntOrNull()?.coerceIn(0, 59) ?: 30,
            city = selectedCity,
            language = language
        )
    }

    val matchResult = remember(brideRashiIdx, brideNakIdx, groomRashiIdx, groomNakIdx, language.code) {
        VedicKundaliEngine.computeAshtakootaMatch(
            brideRashiIndex = brideRashiIdx,
            brideNakshatraIndex = brideNakIdx,
            groomRashiIndex = groomRashiIdx,
            groomNakshatraIndex = groomNakIdx,
            language = language
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !modeIsMatch,
                onClick = { modeIsMatch = false },
                label = { Text("Janma Kundali Chart") },
                leadingIcon = { Icon(Icons.Rounded.Stars, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("kundali_mode_chart")
            )
            FilterChip(
                selected = modeIsMatch,
                onClick = { modeIsMatch = true },
                label = { Text("36-Guna Milan") },
                leadingIcon = { Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("kundali_mode_match")
            )
        }

        if (!modeIsMatch) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = birthYearText,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) birthYearText = it },
                    label = { Text("YYYY") },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f)
                )
                OutlinedTextField(
                    value = birthMonthText,
                    onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) birthMonthText = it },
                    label = { Text("MM") },
                    singleLine = true,
                    modifier = Modifier.weight(0.9f)
                )
                OutlinedTextField(
                    value = birthDayText,
                    onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) birthDayText = it },
                    label = { Text("DD") },
                    singleLine = true,
                    modifier = Modifier.weight(0.9f)
                )
                OutlinedTextField(
                    value = birthHourText,
                    onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) birthHourText = it },
                    label = { Text("Hr") },
                    singleLine = true,
                    modifier = Modifier.weight(0.85f)
                )
                OutlinedTextField(
                    value = birthMinuteText,
                    onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) birthMinuteText = it },
                    label = { Text("Min") },
                    singleLine = true,
                    modifier = Modifier.weight(0.85f)
                )
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VedicKundaliEngine.CITY_PRESETS.forEach { preset ->
                    FilterChip(
                        selected = selectedCity.name == preset.name,
                        onClick = { selectedCity = preset },
                        label = { Text(preset.name) }
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                KundaliChartStyle.entries.forEach { style ->
                    FilterChip(
                        selected = chartStyle == style,
                        onClick = { chartStyle = style },
                        label = { Text(style.title) },
                        modifier = Modifier.testTag("kundali_style_${style.name.lowercase()}")
                    )
                }
            }

            // Key Lagna & Janma Nakshatra summary banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Lagna: ${birthChart.lagnaRashiName} (${String.format(Locale.US, "%.1f°", birthChart.lagnaDegreeInRashi)}) · ${birthChart.city.name}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Janma Rashi: ${birthChart.moonRashiName} · Nakshatra: ${birthChart.moonNakshatraName} (Pada ${birthChart.moonPada})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Traditional Canvas Chart Diagram
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                KundaliChartCanvas(
                    chart = birthChart,
                    style = chartStyle,
                    modifier = Modifier
                        .widthIn(max = 340.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .testTag("kundali_chart_canvas")
                )
            }

            // Navagraha sidereal placement list
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Navagraha Sidereal Positions (Lahiri ${String.format(Locale.US, "%.2f°", birthChart.ayanamsaDeg)})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider()
                    birthChart.planets.forEach { pos ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${pos.graha.shortCode} · ${pos.graha.sanskritName}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${pos.rashiName.substringBefore(" ")} ${String.format(Locale.US, "%.1f°", pos.degreeInRashi)} (H${pos.houseFromLagna})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1.2f)
                            )
                            Text(
                                text = "${pos.nakshatraName} P${pos.pada}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1.1f)
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    onAskAi(
                        "Interpret this Vedic Janma Kundali: Lagna ${birthChart.lagnaRashiName}, Moon Rashi ${birthChart.moonRashiName}, " +
                            "Janma Nakshatra ${birthChart.moonNakshatraName} Pada ${birthChart.moonPada}, born ${birthChart.birthDateIso} at ${birthChart.birthTimeLabel} in ${birthChart.city.name}."
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ask AI Pandit for Full Kundali Reading")
            }
        } else {
            // 36-Point Ashtakoota Guna Milan
            Text("Bride (Vadhu) Rashi & Nakshatra", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VedicRashi.entries.forEach { r ->
                    FilterChip(
                        selected = brideRashiIdx == r.indexZeroBased,
                        onClick = { brideRashiIdx = r.indexZeroBased },
                        label = { Text(r.sanskritName) }
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (0 until 27).forEach { nIdx ->
                    FilterChip(
                        selected = brideNakIdx == nIdx,
                        onClick = { brideNakIdx = nIdx },
                        label = { Text(PanchangLocalization.nakshatraName(language.code, nIdx)) }
                    )
                }
            }

            Text("Groom (Vara) Rashi & Nakshatra", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VedicRashi.entries.forEach { r ->
                    FilterChip(
                        selected = groomRashiIdx == r.indexZeroBased,
                        onClick = { groomRashiIdx = r.indexZeroBased },
                        label = { Text(r.sanskritName) }
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (0 until 27).forEach { nIdx ->
                    FilterChip(
                        selected = groomNakIdx == nIdx,
                        onClick = { groomNakIdx = nIdx },
                        label = { Text(PanchangLocalization.nakshatraName(language.code, nIdx)) }
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = matchResult.verdict,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${String.format(Locale.US, "%.1f", matchResult.totalScore)} / 36",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (matchResult.totalScore / 36.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = matchResult.guidance,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    HorizontalDivider()
                    matchResult.factors.forEach { f ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${f.name} (${f.sanskritName})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = f.summary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${String.format(Locale.US, "%.1f", f.obtained)}/${f.maximum.toInt()}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KundaliChartCanvas(
    chart: BirthChartResult,
    style: KundaliChartStyle,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.surface
    val accentColor = MaterialTheme.colorScheme.tertiary
    val textColor = MaterialTheme.colorScheme.onSurface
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

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 3.5f)
        drawRect(color = bgColor, size = size)
        drawRect(color = lineColor, size = size, style = stroke)

        val labelStyle = TextStyle(color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        val numStyle = TextStyle(color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)

        when (style) {
            KundaliChartStyle.NORTH_INDIAN -> {
                // Classic North Indian diamond chart
                drawLine(lineColor, Offset(0f, 0f), Offset(w, h), 3f)
                drawLine(lineColor, Offset(w, 0f), Offset(0f, h), 3f)
                drawLine(lineColor, Offset(w / 2f, 0f), Offset(w, h / 2f), 3f)
                drawLine(lineColor, Offset(w, h / 2f), Offset(w / 2f, h), 3f)
                drawLine(lineColor, Offset(w / 2f, h), Offset(0f, h / 2f), 3f)
                drawLine(lineColor, Offset(0f, h / 2f), Offset(w / 2f, 0f), 3f)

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
                    val text = planetsByHouse[houseNum].orEmpty()
                    val combined = if (houseNum == 1) "Asc $text".trim() else text
                    val numRes = measurer.measure("$rashiNum", numStyle)
                    drawText(
                        numRes,
                        topLeft = Offset(w * frac.x - numRes.size.width / 2f, h * frac.y - 18f)
                    )
                    if (combined.isNotEmpty()) {
                        val pRes = measurer.measure(combined, labelStyle)
                        drawText(
                            pRes,
                            topLeft = Offset(w * frac.x - pRes.size.width / 2f, h * frac.y)
                        )
                    }
                }
            }

            KundaliChartStyle.SOUTH_INDIAN -> {
                // Classic South Indian 4x4 fixed Rashi grid (center 2x2 open)
                val cellW = w / 4f
                val cellH = h / 4f
                for (i in 1..3) {
                    drawLine(lineColor, Offset(i * cellW, 0f), Offset(i * cellW, h), 2.5f)
                    drawLine(lineColor, Offset(0f, i * cellH), Offset(w, i * cellH), 2.5f)
                }
                drawRect(color = bgColor, topLeft = Offset(cellW, cellH), size = Size(cellW * 2f, cellH * 2f))
                drawRect(color = lineColor, topLeft = Offset(cellW, cellH), size = Size(cellW * 2f, cellH * 2f), style = stroke)

                val centerTitle = measurer.measure("Rashi Chart\n${chart.lagnaRashiName.substringBefore(" ")}", labelStyle)
                drawText(centerTitle, topLeft = Offset(w / 2f - centerTitle.size.width / 2f, h / 2f - centerTitle.size.height / 2f))

                // Rashi 0 (Mesha) starts at col=1, row=0 going clockwise
                val rashiGridCoords = listOf(
                    1 to 0, 2 to 0, 3 to 0,
                    3 to 1, 3 to 2, 3 to 3,
                    2 to 3, 1 to 3, 0 to 3,
                    0 to 2, 0 to 1, 0 to 0
                )
                rashiGridCoords.forEachIndexed { rIdx, (col, row) ->
                    val cx = col * cellW + 8f
                    val cy = row * cellH + 6f
                    val rNum = measurer.measure("${rIdx + 1}", numStyle)
                    drawText(rNum, topLeft = Offset(cx, cy))
                    val pText = planetsByRashi[rIdx].orEmpty()
                    if (pText.isNotEmpty()) {
                        val pRes = measurer.measure(pText, labelStyle)
                        drawText(pRes, topLeft = Offset(cx, cy + 20f))
                    }
                }
            }

            KundaliChartStyle.EAST_ODIA -> {
                // Traditional East Indian / Odia / Bengali 3x3 square with corner diagonals (12 signs counter-clockwise)
                val cW = w / 3f
                val cH = h / 3f
                drawLine(lineColor, Offset(cW, 0f), Offset(cW, h), 2.5f)
                drawLine(lineColor, Offset(2f * cW, 0f), Offset(2f * cW, h), 2.5f)
                drawLine(lineColor, Offset(0f, cH), Offset(w, cH), 2.5f)
                drawLine(lineColor, Offset(0f, 2f * cH), Offset(w, 2f * cH), 2.5f)
                // Corner splits
                drawLine(lineColor, Offset(0f, 0f), Offset(cW, cH), 2.5f)
                drawLine(lineColor, Offset(w, 0f), Offset(2f * cW, cH), 2.5f)
                drawLine(lineColor, Offset(0f, h), Offset(cW, 2f * cH), 2.5f)
                drawLine(lineColor, Offset(w, h), Offset(2f * cW, 2f * cH), 2.5f)

                val centerTitle = measurer.measure("ଓଡ଼ିଆ କୁଣ୍ଡଳୀ\n${chart.lagnaRashiName.substringBefore(" ")}", labelStyle)
                drawText(centerTitle, topLeft = Offset(w / 2f - centerTitle.size.width / 2f, h / 2f - centerTitle.size.height / 2f))

                // 12 Rashi anchors counter-clockwise starting Mesha (top-center)
                val eastAnchors = listOf(
                    Offset(0.50f, 0.16f), // Mesha (1)
                    Offset(0.24f, 0.10f), // Vrishabha (2)
                    Offset(0.10f, 0.24f), // Mithuna (3)
                    Offset(0.16f, 0.50f), // Karka (4)
                    Offset(0.10f, 0.76f), // Simha (5)
                    Offset(0.24f, 0.90f), // Kanya (6)
                    Offset(0.50f, 0.84f), // Tula (7)
                    Offset(0.76f, 0.90f), // Vrishchika (8)
                    Offset(0.90f, 0.76f), // Dhanu (9)
                    Offset(0.84f, 0.50f), // Makara (10)
                    Offset(0.90f, 0.24f), // Kumbha (11)
                    Offset(0.76f, 0.10f)  // Meena (12)
                )
                eastAnchors.forEachIndexed { rIdx, frac ->
                    val rNum = measurer.measure("${rIdx + 1}", numStyle)
                    drawText(rNum, topLeft = Offset(w * frac.x - rNum.size.width / 2f, h * frac.y - 16f))
                    val pText = planetsByRashi[rIdx].orEmpty()
                    if (pText.isNotEmpty()) {
                        val pRes = measurer.measure(pText, labelStyle)
                        drawText(pRes, topLeft = Offset(w * frac.x - pRes.size.width / 2f, h * frac.y + 2f))
                    }
                }
            }
        }
    }
}
