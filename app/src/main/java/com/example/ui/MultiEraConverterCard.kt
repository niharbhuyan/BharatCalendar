package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.panchang.ConvertedEraDate
import com.example.data.panchang.EraCalendarKind
import com.example.data.panchang.MultiEraConversionSnapshot
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiEraConverterCard(
    snapshot: MultiEraConversionSnapshot,
    selectedEra: EraCalendarKind,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onSelectEra: (EraCalendarKind) -> Unit,
    onConvertFromEra: (EraCalendarKind, Int, Int, Int) -> Unit,
    onJumpToGregorianDate: (CalendarDate) -> Unit,
    onSaveEraReminder: (ConvertedEraDate, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeEntry = remember(snapshot, selectedEra) { snapshot.eraEntry(selectedEra) }
    var inputYear by remember(selectedEra) { mutableIntStateOf(activeEntry.year) }
    var inputMonth by remember(selectedEra) { mutableIntStateOf(activeEntry.monthOneBased) }
    var inputDay by remember(selectedEra) { mutableIntStateOf(activeEntry.day) }
    var showMonthDropdown by remember { mutableStateOf(false) }
    var reminderTitleNote by remember(snapshot.gregorianIso, selectedEra) {
        mutableStateOf("${activeEntry.era.englishTitle} (${activeEntry.formattedDate})")
    }

    LaunchedEffect(snapshot.gregorianIso, selectedEra) {
        val synced = snapshot.eraEntry(selectedEra)
        inputYear = synced.year
        inputMonth = synced.monthOneBased
        inputDay = synced.day
    }

    val monthList = remember(selectedEra) { selectedEra.monthNames() }
    val activeMonthLabel = monthList.getOrElse(inputMonth - 1) { monthList.first() }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_era_converter_card")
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
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Multi-Era Calendar Date Converter",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Multi-Era Calendar Date Converter",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Bidirectional conversion across Gregorian + 9 Indian & cultural eras",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Source Calendar System Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EraCalendarKind.entries.forEach { era ->
                    FilterChip(
                        selected = era == selectedEra,
                        onClick = { onSelectEra(era) },
                        label = {
                            Text(
                                text = era.shortBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (era == selectedEra) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier.testTag("era_selector_chip_${era.id}")
                    )
                }
            }

            // Interactive Era Date Input Panel
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Input Date in ${selectedEra.englishTitle}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = selectedEra.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Month Selector + Day/Year Steppers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Day Stepper
                        EraStepperTile(
                            label = "Day",
                            valueText = language.formatNumber(inputDay, useNativeNumerals),
                            onDecrement = { inputDay = if (inputDay <= 1) 30 else inputDay - 1 },
                            onIncrement = { inputDay = if (inputDay >= 31) 1 else inputDay + 1 },
                            tagPrefix = "era_day",
                            modifier = Modifier.weight(1f)
                        )
                        // Year Stepper
                        EraStepperTile(
                            label = "Year (${selectedEra.yearSuffix})",
                            valueText = language.formatNumber(inputYear, useNativeNumerals),
                            onDecrement = { inputYear = (inputYear - 1).coerceAtLeast(1) },
                            onIncrement = { inputYear += 1 },
                            tagPrefix = "era_year",
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    // Month Dropdown Picker
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showMonthDropdown = true }
                                .testTag("era_month_picker_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Month ${language.formatNumber(inputMonth, useNativeNumerals)}: $activeMonthLabel",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "Choose Era Month"
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showMonthDropdown,
                            onDismissRequest = { showMonthDropdown = false }
                        ) {
                            monthList.forEachIndexed { idx, name ->
                                DropdownMenuItem(
                                    text = { Text("${idx + 1}. $name") },
                                    onClick = {
                                        inputMonth = idx + 1
                                        showMonthDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onConvertFromEra(selectedEra, inputYear, inputMonth, inputDay)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("convert_era_date_button")
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Convert All Eras", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = {
                                onJumpToGregorianDate(
                                    CalendarDate(
                                        snapshot.gregorianYear,
                                        snapshot.gregorianMonth,
                                        snapshot.gregorianDay
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("era_jump_to_gregorian_button")
                        ) {
                            Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Open Day", maxLines = 1)
                        }
                    }
                }
            }

            // Gregorian & Panchang Anchor Banner
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${snapshot.weekdayName} · ${snapshot.gregorianIso} (JDN ${snapshot.julianDayNumber})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "${snapshot.panchang.tithiName} (${snapshot.panchang.pakshaName}) · ${snapshot.panchang.nakshatraName} · ${snapshot.panchang.hinduMasaName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Text(
                text = "Equivalent Dates Across 10 Calendar Systems",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Converted Cards Grid/List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                snapshot.eras.forEach { entry ->
                    val isSource = entry.era == selectedEra
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSource) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                        border = BorderStroke(
                            width = if (isSource) 1.5.dp else 1.dp,
                            color = if (isSource) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectEra(entry.era) }
                            .testTag("converted_era_row_${entry.era.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = entry.era.shortBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = entry.era.englishTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = language.formatDigitsInText(entry.formattedDate, useNativeNumerals),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = entry.eraDetails,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            FilledTonalIconButton(
                                onClick = { onSaveEraReminder(entry, reminderTitleNote) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("save_era_reminder_${entry.era.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdd,
                                    contentDescription = "Save ${entry.era.englishTitle} reminder"
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { onSaveEraReminder(activeEntry, reminderTitleNote) },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("save_selected_era_event_button")
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save ${activeEntry.era.shortBadge} Anniversary to Calendar")
            }
        }
    }
}

@Composable
private fun EraStepperTile(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FilledTonalIconButton(
                onClick = onDecrement,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${tagPrefix}_dec_button")
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            FilledTonalIconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${tagPrefix}_inc_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label")
            }
        }
    }
}
