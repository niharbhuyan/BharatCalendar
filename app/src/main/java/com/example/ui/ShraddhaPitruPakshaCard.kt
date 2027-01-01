package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangLocalization
import com.example.data.panchang.LunarAnniversaryType
import com.example.data.panchang.PitruPakshaYearlySchedule
import com.example.data.panchang.ResolvedLunarAnniversary
import com.example.data.panchang.ShraddhaPitruPakshaEngine
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate

@Composable
fun ShraddhaPitruPakshaCard(
    selectedYear: Int,
    referenceDate: CalendarDate,
    schedule: PitruPakshaYearlySchedule,
    checkedTarpanStepIds: Set<String>,
    savedShraddhaRecords: List<ResolvedLunarAnniversary>,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    selectedState: IndianState,
    onSelectScheduleYear: (Int) -> Unit,
    onToggleTarpanStep: (String) -> Unit,
    onAddFamilyShraddhaTithi: (String, String, Int, Boolean, Int, String) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showChecklist by rememberSaveable { mutableStateOf(false) }
    var showAddShraddhaDialog by remember { mutableStateOf(false) }

    val availableYears = remember(referenceDate.year) {
        listOf(referenceDate.year - 1, referenceDate.year, referenceDate.year + 1, referenceDate.year + 2)
    }
    val completedStepsCount = ShraddhaPitruPakshaEngine.TARPAN_VIDHI_STEPS.count { it.id in checkedTarpanStepIds }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("shraddha_pitru_paksha_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HistoryEdu,
                        contentDescription = "Shraddha and Pitru Paksha Planner",
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Shraddha & Pitru Paksha",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (schedule.isCurrentlyActive) {
                            "Mahalaya Active Now · ${schedule.startDateIso} to ${schedule.endDateIso}"
                        } else {
                            "Mahalaya ${language.formatNumber(selectedYear, useNativeNumerals)}: ${schedule.startDateIso} – ${schedule.endDateIso}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = if (schedule.daysUntilStart >= 0) {
                            "In ${language.formatNumber(schedule.daysUntilStart, useNativeNumerals)}d"
                        } else {
                            "Done"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Year chips + Monthly Amavasya badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                availableYears.forEach { yr ->
                    FilterChip(
                        selected = yr == selectedYear,
                        onClick = { onSelectScheduleYear(yr) },
                        label = { Text(language.formatNumber(yr, useNativeNumerals)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pitru_year_chip_$yr")
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "Next Amavasya: ${schedule.nextMonthlyAmavasyaDateIso} (${schedule.nextMonthlyAmavasyaDaysUntil}d)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Action strip: Tarpan Vidhi toggle, Add Family Shraddha, Export .ics
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { showChecklist = !showChecklist },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pitru_toggle_tarpan_checklist_button")
                ) {
                    Icon(Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tarpan Vidhi ($completedStepsCount/${ShraddhaPitruPakshaEngine.TARPAN_VIDHI_STEPS.size})")
                }
                FilledTonalButton(
                    onClick = { showAddShraddhaDialog = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pitru_add_family_shraddha_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Family Shraddha")
                }
                OutlinedButton(
                    onClick = {
                        val ics = ShraddhaPitruPakshaEngine.buildPitruPakshaIcs(schedule)
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/calendar"
                            putExtra(Intent.EXTRA_SUBJECT, "Pitru Paksha ${schedule.year} Shraddha Schedule (.ics)")
                            putExtra(Intent.EXTRA_TEXT, ics)
                        }
                        runCatching { context.startActivity(Intent.createChooser(share, "Export Pitru Paksha (.ics)")) }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pitru_export_ics_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export .ics")
                }
            }

            if (savedShraddhaRecords.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Saved Family Barshika / Shraddha Tithis (Auto-Synced)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        savedShraddhaRecords.take(3).forEach { item ->
                            Text(
                                text = "• ${item.record.title} (${item.record.personName.ifBlank { "Family" }}) — ${item.nextDateIso} (${item.daysUntil}d) · ${item.masaLabel} ${item.tithiLabel}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            if (showChecklist) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Pind Daan & Tarpan Vidhi Checklist (Aparahna Kaal)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    ShraddhaPitruPakshaEngine.TARPAN_VIDHI_STEPS.forEach { step ->
                        val checked = step.id in checkedTarpanStepIds
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleTarpanStep(step.id) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${step.order}. ${step.title}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${step.mantraOrSankalp} Items: ${step.itemsNeeded}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Scrollable 16-day Mahalaya Schedule Pills
            Text(
                text = "16-Day Mahalaya Schedule (${selectedState.displayName} Aparahna Vyapti)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                schedule.mahalayaDays.take(6).forEach { day ->
                    MahalayaDayRow(day = day, onJumpToDate = onJumpToDate)
                }
                if (schedule.mahalayaDays.size > 6) {
                    var expandedAll by rememberSaveable { mutableStateOf(false) }
                    if (expandedAll) {
                        schedule.mahalayaDays.drop(6).forEach { day ->
                            MahalayaDayRow(day = day, onJumpToDate = onJumpToDate)
                        }
                    }
                    OutlinedButton(
                        onClick = { expandedAll = !expandedAll },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("pitru_expand_schedule_button")
                    ) {
                        Text(
                            if (expandedAll) "Show First 6 Days" else "View All ${schedule.mahalayaDays.size} Mahalaya Days"
                        )
                    }
                }
            }
        }
    }

    if (showAddShraddhaDialog) {
        var title by remember { mutableStateOf("Barshika Shraddha") }
        var ancestorName by remember { mutableStateOf("") }
        var masaIdx by remember { mutableIntStateOf(5) } // Bhadrapada default
        var isShukla by remember { mutableStateOf(false) } // Krishna default
        var tithiNum by remember { mutableIntStateOf(15) } // Amavasya default

        AlertDialog(
            onDismissRequest = { showAddShraddhaDialog = false },
            title = { Text("Add Family Shraddha Tithi") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Observance Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ancestorName,
                        onValueChange = { ancestorName = it },
                        label = { Text("Ancestor / Elder Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Masa: ${language.hinduMonths.getOrElse(masaIdx) { "Bhadrapada" }}", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        language.hinduMonths.forEachIndexed { idx, name ->
                            FilterChip(
                                selected = idx == masaIdx,
                                onClick = { masaIdx = idx },
                                label = { Text(name, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isShukla,
                            onClick = { isShukla = false },
                            label = { Text("Krishna") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = isShukla,
                            onClick = { isShukla = true },
                            label = { Text("Shukla") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    Text(
                        "Tithi: ${PanchangLocalization.tithiName(language.code, if (isShukla) tithiNum - 1 else 14 + tithiNum)} (#$tithiNum)",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..15).forEach { num ->
                            FilterChip(
                                selected = num == tithiNum,
                                onClick = { tithiNum = num },
                                label = { Text("$num") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddFamilyShraddhaTithi(
                            title.ifBlank { "Barshika Shraddha" },
                            ancestorName,
                            masaIdx,
                            isShukla,
                            tithiNum,
                            "Aparahna Tarpan & Pind Daan"
                        )
                        showAddShraddhaDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Save Auto-Reminder")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddShraddhaDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MahalayaDayRow(
    day: com.example.data.panchang.ShraddhaTithiDay,
    onJumpToDate: (CalendarDate) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${day.dateIso} · ${day.specialObservanceTitle}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${day.pakshaLabel} ${day.tithiName} · ${day.nakshatraName} · Aparahna ${day.aparahnaWindowIst}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = day.eligibilityNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(
                onClick = { onJumpToDate(CalendarDate(day.year, day.monthOneBased, day.day)) },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("View", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
