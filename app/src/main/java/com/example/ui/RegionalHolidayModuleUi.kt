package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.HolidayVisibilityEngine
import com.example.data.holidays.HolidayVisibilityPreferences
import com.example.data.holidays.IndianState
import com.example.data.holidays.StateHolidayFetchState
import com.example.data.holidays.VisibilityPreset
import com.example.localization.IndianLanguage
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StateAndReligionHolidayControlCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    selectedState: IndianState,
    visibleCount: Int,
    totalStateCount: Int,
    hiddenCount: Int,
    fetchState: StateHolidayFetchState,
    visibilityPrefs: HolidayVisibilityPreferences,
    onFetchStateHolidaysNow: () -> Unit,
    onToggleReligion: (HolidayReligion) -> Unit,
    onTogglePanIndia: (Boolean) -> Unit,
    onToggleRegionalState: (Boolean) -> Unit,
    onToggleGazettedOnly: (Boolean) -> Unit,
    onOpenVisibilitySheet: () -> Unit,
    onOpenStatePicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val liveCount = fetchState.holidaysFor(selectedState, displayedYear).size
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("state_religion_holiday_control_card")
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
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = "State & Religious Holiday Engine",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "State & Religious Holidays · ${selectedState.displayName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$visibleCount of $totalStateCount visible" +
                                if (liveCount > 0) " ($liveCount live-fetched)" else " (curated + state sync)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                FilledTonalButton(
                    onClick = onFetchStateHolidaysNow,
                    enabled = !fetchState.isFetching,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("fetch_state_holidays_button")
                ) {
                    if (fetchState.isFetching) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (liveCount > 0) "Refresh ${selectedState.code}" else "Fetch ${selectedState.code}",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Status / timestamp pill
            val statusLine = buildString {
                append(fetchState.statusMessage)
                if (fetchState.lastUpdatedEpochMs > 0L && fetchState.activeState == selectedState) {
                    val stamp = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                        .format(Date(fetchState.lastUpdatedEpochMs))
                    append(" · ")
                    append(stamp)
                }
                if (!fetchState.errorMessage.isNullOrBlank()) {
                    append(" · ")
                    append(fetchState.errorMessage)
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            // Religious tradition quick filter chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Religious & Cultural Visibility (${visibilityPrefs.visibleReligions.size}/${HolidayReligion.entries.size})",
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
                    HolidayReligion.entries.forEach { religion ->
                        val selected = religion in visibilityPrefs.visibleReligions
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleReligion(religion) },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            } else {
                                {
                                    Icon(
                                        Icons.Rounded.VisibilityOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            },
                            label = { Text(religion.shortLabel) },
                            modifier = Modifier.testTag("religion_toggle_chip_${religion.name.lowercase()}")
                        )
                    }
                }
            }

            // State Scope + Preferences Sheet triggers
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = visibilityPrefs.showRegionalStateHolidays,
                    onClick = { onToggleRegionalState(!visibilityPrefs.showRegionalStateHolidays) },
                    label = { Text("${selectedState.displayName} Regional") },
                    modifier = Modifier.testTag("scope_regional_chip")
                )
                FilterChip(
                    selected = visibilityPrefs.showPanIndiaHolidays,
                    onClick = { onTogglePanIndia(!visibilityPrefs.showPanIndiaHolidays) },
                    label = { Text("Pan-India Holidays") },
                    modifier = Modifier.testTag("scope_pan_india_chip")
                )
                FilterChip(
                    selected = visibilityPrefs.gazettedOnly,
                    onClick = { onToggleGazettedOnly(!visibilityPrefs.gazettedOnly) },
                    label = { Text("Gazetted Only") },
                    modifier = Modifier.testTag("scope_gazetted_chip")
                )
                OutlinedButton(
                    onClick = onOpenStatePicker,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("module_change_state_button")
                ) {
                    Text(
                        text = "${selectedState.displayName} (${language.formatNumber(displayedYear, useNativeNumerals)})",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                FilledTonalButton(
                    onClick = onOpenVisibilitySheet,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (hiddenCount > 0 || visibilityPrefs.isCustomized()) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("open_festival_visibility_sheet_button")
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (hiddenCount > 0) "Preferences ($hiddenCount hidden)" else "Visibility Preferences",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FestivalVisibilityBottomSheet(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    selectedState: IndianState,
    allStateHolidays: List<HolidayRecord>,
    visibilityPrefs: HolidayVisibilityPreferences,
    fetchState: StateHolidayFetchState,
    onFetchStateHolidaysNow: () -> Unit,
    onOpenStatePicker: () -> Unit,
    onApplyPreset: (VisibilityPreset) -> Unit,
    onTogglePanIndia: (Boolean) -> Unit,
    onToggleRegionalState: (Boolean) -> Unit,
    onToggleGazettedOnly: (Boolean) -> Unit,
    onToggleReligion: (HolidayReligion) -> Unit,
    onSetIndividualHolidayVisible: (HolidayRecord, Boolean) -> Unit,
    onTogglePinHoliday: (HolidayRecord) -> Unit,
    onRestoreAllHidden: () -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sheetSearch by remember { mutableStateOf("") }

    val religionCounts = remember(allStateHolidays) {
        HolidayReligion.entries.associateWith { rel ->
            allStateHolidays.count { it.religion == rel }
        }
    }

    val filteredCatalog = remember(allStateHolidays, sheetSearch, language.code) {
        val q = sheetSearch.trim().lowercase()
        if (q.isEmpty()) {
            allStateHolidays
        } else {
            allStateHolidays.filter { h ->
                h.defaultName.lowercase().contains(q) ||
                    h.localizedTitle(language.code).lowercase().contains(q) ||
                    h.religion.displayName.lowercase().contains(q) ||
                    h.tradition.lowercase().contains(q)
            }
        }
    }

    val hiddenByKeyCount = visibilityPrefs.hiddenHolidayKeys.size

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("festival_visibility_bottom_sheet"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Festival Visibility & Preferences",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedState.displayName} · ${language.formatNumber(displayedYear, useNativeNumerals)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = onResetDefaults,
                            modifier = Modifier.testTag("visibility_reset_all_button")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset")
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("visibility_close_sheet_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close visibility preferences")
                        }
                    }
                }
            }

            // State & Live Fetch Banner
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Active State: ${selectedState.displayName}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = fetchState.statusMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = onOpenStatePicker,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("State", style = MaterialTheme.typography.labelMedium)
                            }
                            FilledTonalButton(
                                onClick = onFetchStateHolidaysNow,
                                enabled = !fetchState.isFetching,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                if (fetchState.isFetching) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                                Spacer(Modifier.width(4.dp))
                                Text("Fetch", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Quick Personal Presets
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Quick Personal Presets",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VisibilityPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = false,
                                onClick = { onApplyPreset(preset) },
                                label = { Text(preset.label) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.FilterList, contentDescription = null, modifier = Modifier.size(15.dp))
                                },
                                modifier = Modifier.testTag("visibility_preset_${preset.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Scope Switches
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "State & Holiday Scope",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        VisibilitySwitchRow(
                            title = "Show ${selectedState.displayName} Regional Festivals",
                            subtitle = "State-specific cultural, harvest & public observances",
                            checked = visibilityPrefs.showRegionalStateHolidays,
                            onCheckedChange = onToggleRegionalState,
                            testTag = "sheet_switch_regional"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        VisibilitySwitchRow(
                            title = "Show Pan-India National & Common Holidays",
                            subtitle = "Republic Day, Independence Day, Diwali, Eid, Christmas, etc.",
                            checked = visibilityPrefs.showPanIndiaHolidays,
                            onCheckedChange = onTogglePanIndia,
                            testTag = "sheet_switch_pan_india"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        VisibilitySwitchRow(
                            title = "Official Gazetted Holidays Only",
                            subtitle = "Hide optional/restricted regional observances",
                            checked = visibilityPrefs.gazettedOnly,
                            onCheckedChange = onToggleGazettedOnly,
                            testTag = "sheet_switch_gazetted"
                        )
                    }
                }
            }

            // Religious Traditions Toggles
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Religious & Cultural Traditions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HolidayReligion.entries.forEach { religion ->
                            val enabled = religion in visibilityPrefs.visibleReligions
                            val count = religionCounts[religion] ?: 0
                            FilterChip(
                                selected = enabled,
                                onClick = { onToggleReligion(religion) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (enabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("${religion.shortLabel} ($count)") },
                                modifier = Modifier.testTag("sheet_religion_chip_${religion.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Individual Festival Toggles Header + Search
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Individual Festivals (${filteredCatalog.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (hiddenByKeyCount > 0) {
                            TextButton(
                                onClick = onRestoreAllHidden,
                                modifier = Modifier.testTag("restore_all_hidden_festivals_button")
                            ) {
                                Text("Unhide All ($hiddenByKeyCount)")
                            }
                        }
                    }
                    OutlinedTextField(
                        value = sheetSearch,
                        onValueChange = { sheetSearch = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        placeholder = { Text("Find festival to show, hide, or pin…") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("visibility_sheet_search_input")
                    )
                }
            }

            items(filteredCatalog, key = { it.id }) { holiday ->
                val prefKey = holiday.canonicalPreferenceKey()
                val isManuallyHidden = prefKey in visibilityPrefs.hiddenHolidayKeys
                val isEffectiveVisible = HolidayVisibilityEngine.isHolidayVisible(
                    holiday = holiday,
                    activeState = selectedState,
                    prefs = visibilityPrefs
                )
                val isPinned = prefKey in visibilityPrefs.pinnedHolidayKeys
                val dateLabel = "${language.formatNumber(holiday.day, useNativeNumerals)} " +
                    language.months.getOrElse(holiday.month - 1) { "" }.take(3)

                Surface(
                    color = if (isEffectiveVisible) {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f)
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { onTogglePinHoliday(holiday) },
                            modifier = Modifier.testTag("pin_holiday_button_${holiday.id}")
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = if (isPinned) "Unpin ${holiday.defaultName}" else "Pin ${holiday.defaultName}",
                                tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = holiday.localizedTitle(language.code),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append(dateLabel)
                                    append(" · ")
                                    append(holiday.religion.shortLabel)
                                    if (holiday.gazetted) append(" · Gazetted")
                                    if (holiday.isLiveFetched) append(" · Live")
                                    if (!isEffectiveVisible && !isManuallyHidden) append(" · Filtered by category")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Switch(
                            checked = !isManuallyHidden,
                            onCheckedChange = { checked -> onSetIndividualHolidayVisible(holiday, checked) },
                            modifier = Modifier.testTag("holiday_visibility_switch_${holiday.id}")
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FestivalVisibilityPreferencesCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    selectedState: IndianState,
    hiddenCount: Int,
    fetchState: StateHolidayFetchState,
    visibilityPrefs: HolidayVisibilityPreferences,
    onFetchStateHolidaysNow: () -> Unit,
    onTogglePanIndia: (Boolean) -> Unit,
    onToggleRegionalState: (Boolean) -> Unit,
    onToggleGazettedOnly: (Boolean) -> Unit,
    onToggleReligion: (HolidayReligion) -> Unit,
    onApplyPreset: (VisibilityPreset) -> Unit,
    onOpenVisibilitySheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.testTag("settings_festival_visibility_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Regional & Religious Festival Visibility",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Choose which traditions, state holidays & festivals appear for ${selectedState.displayName} (${language.formatNumber(displayedYear, useNativeNumerals)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HolidayReligion.entries.forEach { religion ->
                    val enabled = religion in visibilityPrefs.visibleReligions
                    FilterChip(
                        selected = enabled,
                        onClick = { onToggleReligion(religion) },
                        leadingIcon = if (enabled) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(15.dp)) }
                        } else {
                            { Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(15.dp)) }
                        },
                        label = { Text(religion.shortLabel) },
                        modifier = Modifier.testTag("settings_religion_chip_${religion.name.lowercase()}")
                    )
                }
            }

            VisibilitySwitchRow(
                title = "Show ${selectedState.displayName} Regional Holidays",
                subtitle = "State harvest, temple & cultural observances",
                checked = visibilityPrefs.showRegionalStateHolidays,
                onCheckedChange = onToggleRegionalState,
                testTag = "settings_visibility_regional_switch"
            )
            VisibilitySwitchRow(
                title = "Show Pan-India Holidays",
                subtitle = "Republic Day, Independence Day & nationwide observances",
                checked = visibilityPrefs.showPanIndiaHolidays,
                onCheckedChange = onTogglePanIndia,
                testTag = "settings_visibility_pan_india_switch"
            )
            VisibilitySwitchRow(
                title = "Gazetted Public Holidays Only",
                subtitle = "Show official gazetted holidays and hide optional observances",
                checked = visibilityPrefs.gazettedOnly,
                onCheckedChange = onToggleGazettedOnly,
                testTag = "settings_visibility_gazetted_switch"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    VisibilityPreset.ALL_TRADITIONS,
                    VisibilityPreset.STATE_REGIONAL_ONLY,
                    VisibilityPreset.HINDU_CIVIC,
                    VisibilityPreset.ISLAMIC_CIVIC,
                    VisibilityPreset.SIKH_CIVIC,
                    VisibilityPreset.CHRISTIAN_CIVIC
                ).forEach { preset ->
                    FilterChip(
                        selected = false,
                        onClick = { onApplyPreset(preset) },
                        label = { Text(preset.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onFetchStateHolidaysNow,
                    enabled = !fetchState.isFetching,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_fetch_state_holidays_button")
                ) {
                    if (fetchState.isFetching) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Fetch ${selectedState.code}")
                }
                FilledTonalButton(
                    onClick = onOpenVisibilitySheet,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_manage_visibility_button")
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (hiddenCount > 0) "Customize ($hiddenCount)" else "Customize All")
                }
            }
        }
    }
}

@Composable
private fun VisibilitySwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
