package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.PanchangLocalization
import com.example.data.panchang.MuhuratCalculationResult
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.MuhuratGrade
import com.example.data.panchang.MuhuratTimePreference
import com.example.data.panchang.ShubhMuhurtaCalculatorEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate
import com.example.viewmodel.MuhuratCalculatorConfig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShubhMuhurtaCalculatorCard(
    config: MuhuratCalculatorConfig,
    results: List<MuhuratCalculationResult>,
    language: IndianLanguage,
    locationLabel: String,
    coordinatesLabel: String,
    almanacName: String,
    userRashi: VedicRashi,
    userNakshatraIndex: Int,
    onSelectCeremony: (MuhuratCeremony) -> Unit,
    onShiftStartDateDays: (Int) -> Unit,
    onResetStartDateToday: () -> Unit,
    onSelectScanDays: (Int) -> Unit,
    onSelectTimePreference: (MuhuratTimePreference) -> Unit,
    onTogglePersonalMatch: (Boolean) -> Unit,
    onUpdateKundaliProfile: (Int, Int) -> Unit,
    onJumpToDateIso: (String) -> Unit,
    onSaveMuhuratReminder: (MuhuratCalculationResult) -> Unit,
    onAskAboutMuhurat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSecondaryCeremonies by rememberSaveable { mutableStateOf(false) }
    var showRashiMenu by remember { mutableStateOf(false) }
    var showNakshatraMenu by remember { mutableStateOf(false) }
    var expandedResultIso by rememberSaveable(config.ceremony.id) { mutableStateOf<String?>(null) }

    val secondaryCeremonies = remember {
        MuhuratCeremony.entries.filterNot { it in ShubhMuhurtaCalculatorEngine.PRIMARY_CEREMONIES }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("shubh_muhurta_calculator_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stars,
                        contentDescription = "Shubh Muhurta Calculator",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Shubh Muhurta Calculator",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Griha Pravesh, Vehicle Purchase & Marriage · $almanacName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Active solar location banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Local Timings for $locationLabel ($coordinatesLabel) · Auto-excludes Rahu, Yamaganda & Gulika Kaal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Primary 3 Ceremonies (Wedding, Housewarming, Business Opening)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "1. Select Ceremony",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = { showSecondaryCeremonies = !showSecondaryCeremonies },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("muhurat_more_ceremonies_toggle")
                    ) {
                        Text(if (showSecondaryCeremonies) "Core 3 Only" else "More Sanskars")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShubhMuhurtaCalculatorEngine.PRIMARY_CEREMONIES.forEach { ceremony ->
                        CeremonySelectorTile(
                            ceremony = ceremony,
                            icon = ceremonyIcon(ceremony),
                            selected = config.ceremony == ceremony,
                            onClick = { onSelectCeremony(ceremony) }
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showSecondaryCeremonies,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        secondaryCeremonies.forEach { ceremony ->
                            FilterChip(
                                selected = config.ceremony == ceremony,
                                onClick = { onSelectCeremony(ceremony) },
                                label = { Text("${ceremony.title} · ${ceremony.nativeHindiLabel}") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("muhurat_calc_ceremony_${ceremony.id}")
                            )
                        }
                    }
                }
            }

            // Calculator Parameters (Start Date, Horizon, Time-of-Day, Personal Match)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "2. Calculation Window & Filters",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Start Date Stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Search Starting From",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = config.startDate.toIso(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("muhurat_start_date_text")
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = { onShiftStartDateDays(-7) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("muhurat_prev_week_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = "Previous 7 days"
                                )
                            }
                            OutlinedButton(
                                onClick = onResetStartDateToday,
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("muhurat_today_start_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Today,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Today")
                            }
                            IconButton(
                                onClick = { onShiftStartDateDays(7) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("muhurat_next_week_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Next 7 days"
                                )
                            }
                        }
                    }

                    // Scan Horizon Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Horizon:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        listOf(15, 30, 60, 90).forEach { days ->
                            FilterChip(
                                selected = config.daysToScan == days,
                                onClick = { onSelectScanDays(days) },
                                label = { Text("$days Days") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("muhurat_horizon_${days}_chip")
                            )
                        }
                    }

                    // Time of Day Filter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Slot:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        MuhuratTimePreference.entries.forEach { pref ->
                            FilterChip(
                                selected = config.timePreference == pref,
                                onClick = { onSelectTimePreference(pref) },
                                label = { Text(pref.label) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("muhurat_time_${pref.id}_chip")
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Optional Janma Nakshatra & Rashi Personal Alignment Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Match Personal Tara & Chandra Bala",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${userRashi.sanskritName} Rashi · ${
                                    PanchangLocalization.nakshatraName(language.code, userNakshatraIndex)
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = config.includePersonalMatch,
                            onCheckedChange = onTogglePersonalMatch,
                            modifier = Modifier.testTag("muhurat_personal_match_switch")
                        )
                    }

                    AnimatedVisibility(visible = config.includePersonalMatch) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable { showRashiMenu = true }
                                    .testTag("muhurat_rashi_picker")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Janma Rashi",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = userRashi.sanskritName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ExpandMore,
                                        contentDescription = "Select Rashi",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = showRashiMenu,
                                    onDismissRequest = { showRashiMenu = false }
                                ) {
                                    VedicRashi.entries.forEach { rashi ->
                                        DropdownMenuItem(
                                            text = { Text("${rashi.sanskritName} (${rashi.englishName})") },
                                            onClick = {
                                                onUpdateKundaliProfile(rashi.indexZeroBased, userNakshatraIndex)
                                                showRashiMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable { showNakshatraMenu = true }
                                    .testTag("muhurat_nakshatra_picker")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Janma Nakshatra",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = PanchangLocalization.nakshatraName(
                                                language.code,
                                                userNakshatraIndex
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ExpandMore,
                                        contentDescription = "Select Nakshatra",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = showNakshatraMenu,
                                    onDismissRequest = { showNakshatraMenu = false }
                                ) {
                                    (0 until 27).forEach { idx ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "${idx + 1}. ${
                                                        PanchangLocalization.nakshatraName(
                                                            language.code,
                                                            idx
                                                        )
                                                    }"
                                                )
                                            },
                                            onClick = {
                                                onUpdateKundaliProfile(userRashi.indexZeroBased, idx)
                                                showNakshatraMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Results Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "3. Auspicious Windows (${results.size} Ranked)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = config.ceremony.nativeHindiLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (results.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "No matching slots in this narrow filter. Try switching Slot to All Day or extending the scan horizon.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    results.take(6).forEach { result ->
                        val isExpanded = expandedResultIso == result.dateIso
                        MuhuratResultCard(
                            result = result,
                            isExpanded = isExpanded,
                            onToggleExpand = {
                                expandedResultIso = if (isExpanded) null else result.dateIso
                            },
                            onJumpToDateIso = onJumpToDateIso,
                            onSaveMuhuratReminder = onSaveMuhuratReminder,
                            onCopySummary = {
                                val summary = buildString {
                                    appendLine("${result.ceremony.title} · ${result.dateIso} (${result.weekdayName})")
                                    appendLine("Score: ${result.score}/100 (${result.grade.label})")
                                    appendLine("${result.masaAndPaksha} · Tithi: ${result.tithiSummary}")
                                    appendLine("Nakshatra: ${result.nakshatraSummary} · Yoga: ${result.yogaSummary}")
                                    result.auspiciousSlots.firstOrNull()?.let { slot ->
                                        appendLine("Best Window: ${slot.timeRangeLabel} (${slot.label})")
                                    }
                                    appendLine("Avoid Rahu Kaal: ${result.avoidRahuKaal} | Yamaganda: ${result.avoidYamagandaKaal}")
                                    append(result.regionalAlmanacNote)
                                }
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(
                                    ClipData.newPlainText("Shubh Muhurat", summary)
                                )
                                Toast.makeText(context, "Copied Muhurat details", Toast.LENGTH_SHORT).show()
                            },
                            onAskAboutMuhurat = onAskAboutMuhurat
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CeremonySelectorTile(
    ceremony: MuhuratCeremony,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("muhurat_calc_ceremony_${ceremony.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = ceremony.title,
                tint = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = when (ceremony) {
                        MuhuratCeremony.GRIHA_PRAVESH -> "Griha Pravesh"
                        MuhuratCeremony.VEHICLE_PURCHASE -> "Vehicle Buy"
                        MuhuratCeremony.VIVAH -> "Marriage"
                        MuhuratCeremony.BUSINESS_LAUNCH -> "Business Open"
                        else -> ceremony.title
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = ceremony.nativeHindiLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MuhuratResultCard(
    result: MuhuratCalculationResult,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onJumpToDateIso: (String) -> Unit,
    onSaveMuhuratReminder: (MuhuratCalculationResult) -> Unit,
    onCopySummary: () -> Unit,
    onAskAboutMuhurat: (String) -> Unit
) {
    val gradeBadgeContainer = when (result.grade) {
        MuhuratGrade.SARVARTHA_UTTAM -> MaterialTheme.colorScheme.primaryContainer
        MuhuratGrade.UTTAM -> MaterialTheme.colorScheme.secondaryContainer
        MuhuratGrade.SHUBH -> MaterialTheme.colorScheme.tertiaryContainer
        MuhuratGrade.MADHYAM -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val gradeBadgeContent = when (result.grade) {
        MuhuratGrade.SARVARTHA_UTTAM -> MaterialTheme.colorScheme.onPrimaryContainer
        MuhuratGrade.UTTAM -> MaterialTheme.colorScheme.onSecondaryContainer
        MuhuratGrade.SHUBH -> MaterialTheme.colorScheme.onTertiaryContainer
        MuhuratGrade.MADHYAM -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("muhurat_result_card_${result.dateIso}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Date + Grade Score Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${result.dateIso} · ${result.weekdayName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = result.masaAndPaksha,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = gradeBadgeContainer
                ) {
                    Text(
                        text = "${result.score}/100 · ${result.grade.label}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = gradeBadgeContent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Panchang Summary
            Text(
                text = "Tithi: ${result.tithiSummary}\nNakshatra: ${result.nakshatraSummary}\nYoga: ${result.yogaSummary} · Karana: ${result.karanaSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (result.ephemerisSummary.isNotBlank()) {
                val hasCombustion = result.isGuruCombust || result.isShukraCombust
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (hasCombustion) {
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("muhurat_ephemeris_strip_${result.dateIso}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (hasCombustion) {
                                "Vedic Ephemeris · Tara Asta Caution"
                            } else {
                                "Vedic Ephemeris · Nirayana Graha Shuddhi Clear"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (hasCombustion) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                        Text(
                            text = result.ephemerisSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            result.personalAlignmentNote?.let { note ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Personal Match: $note",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Safe Intraday Windows (Strictly avoiding Rahu/Yamaganda/Gulika Kaal)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Recommended Shubh Time Slots",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                result.auspiciousSlots.take(3).forEach { slot ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            0.75.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = slot.timeRangeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${slot.label} · Hora: ${slot.horaPlanet}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = slot.lagnaHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Verified safe from Rahu Kaal",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Inauspicious Periods Warning Bar
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Avoid: Rahu ${result.avoidRahuKaal} · Yamaganda ${result.avoidYamagandaKaal} · Gulika ${result.avoidGulikaKaal}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Expandable Panchang Shuddhi Scorecard
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isExpanded) "Hide Panchang Scorecard" else "View Panchang Shuddhi Breakdown",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse breakdown" else "Expand breakdown",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    result.ruleBreakdowns.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.criterion,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.detail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (item.scoreDelta >= 0) "+${item.scoreDelta}" else "${item.scoreDelta}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isFavorable) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }
                    Text(
                        text = result.ceremonyGuidance,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Actions Row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = { onSaveMuhuratReminder(result) },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("muhurat_save_reminder_${result.dateIso}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventAvailable,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Save Reminder")
                }

                FilledTonalButton(
                    onClick = { onJumpToDateIso(result.dateIso) },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Open Day")
                }

                AssistChip(
                    onClick = onCopySummary,
                    label = { Text("Copy") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy Muhurat",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                )

                AssistChip(
                    onClick = {
                        val topSlot = result.auspiciousSlots.firstOrNull()?.timeRangeLabel ?: result.abhijitWindow
                        onAskAboutMuhurat(
                            "Provide traditional Vidhi, Lagna Puja steps, and regional customs for ${result.ceremony.title} on ${result.dateIso} (${result.tithiSummary}, ${result.nakshatraSummary}) during $topSlot."
                        )
                    },
                    label = { Text("Ask AI") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Ask Cultural Q&A",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
}

private fun ceremonyIcon(ceremony: MuhuratCeremony): ImageVector = when (ceremony) {
    MuhuratCeremony.VIVAH -> Icons.Rounded.Favorite
    MuhuratCeremony.GRIHA_PRAVESH -> Icons.Rounded.HomeWork
    MuhuratCeremony.VEHICLE_PURCHASE -> Icons.Rounded.DirectionsCar
    MuhuratCeremony.BUSINESS_LAUNCH -> Icons.Rounded.Storefront
    else -> Icons.Rounded.Stars
}
