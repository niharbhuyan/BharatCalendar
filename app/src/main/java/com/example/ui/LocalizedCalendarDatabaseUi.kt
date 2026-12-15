package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.AuspiciousDateCategory
import com.example.data.holidays.EnrichedAuspiciousPanchangDate
import com.example.data.holidays.IndianCalendarSystem
import com.example.data.holidays.IndianState
import com.example.data.holidays.LocalizedCalendarItem
import com.example.data.holidays.LocalizedDatabaseUiLabels
import com.example.data.holidays.LocalizedRegionalCalendarDatabase
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.ui.theme.scriptDisplayNameForLanguage
import com.example.ui.theme.scriptFontFamilyForLanguage
import com.example.viewmodel.CalendarDate

private enum class RegionalDatabaseTab {
    NATIONAL,
    REGIONAL,
    AUSPICIOUS_PANCHANG
}

/**
 * Interactive multi-script Localization & Regional Indian Calendar Database Explorer.
 * Dynamically switches Indic script typography, localized festival/holiday names & descriptions,
 * region-prioritized cultural observances, and live Panchang-enriched auspicious dates.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegionalDatabaseExplorerCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    selectedState: IndianState,
    latitude: Double? = null,
    longitude: Double? = null,
    locationLabel: String? = null,
    onSelectLanguage: (String) -> Unit,
    onToggleNativeNumerals: (Boolean) -> Unit,
    onOpenStatePicker: () -> Unit,
    onOpenAllLanguages: () -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    onSaveReminder: (title: String, notes: String, dateIso: String) -> Unit
) {
    val overview = remember(
        displayedYear,
        language.code,
        selectedState,
        useNativeNumerals,
        latitude,
        longitude,
        locationLabel
    ) {
        LocalizedRegionalCalendarDatabase.buildOverview(
            year = displayedYear,
            language = language,
            state = selectedState,
            useNativeNumerals = useNativeNumerals,
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel
        )
    }

    val labels = overview.labels
    val scriptLabel = remember(language.code) { scriptDisplayNameForLanguage(language.code) }
    val flagshipLanguages = remember {
        LocalizedRegionalCalendarDatabase.flagshipLanguageCodes.map { IndianLanguageRegistry.byCode(it) }
    }

    var activeTab by rememberSaveable { mutableStateOf(RegionalDatabaseTab.REGIONAL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedAuspiciousCategory by rememberSaveable { mutableStateOf<AuspiciousDateCategory?>(null) }
    var selectedCalendarSystem by rememberSaveable { mutableStateOf<IndianCalendarSystem?>(null) }
    var expandedList by rememberSaveable(activeTab, language.code, selectedState) { mutableStateOf(false) }

    val availableCalendarSystems = remember(activeTab, overview) {
        val source = if (activeTab == RegionalDatabaseTab.NATIONAL) {
            overview.nationalHolidays
        } else {
            overview.regionalFestivals
        }
        source.map { it.calendarSystem }.distinct().sortedBy { it.ordinal }
    }

    val q = searchQuery.trim().lowercase()
    val filteredNational = remember(overview.nationalHolidays, q, selectedCalendarSystem) {
        overview.nationalHolidays.filter { item ->
            val calOk = selectedCalendarSystem == null || item.calendarSystem == selectedCalendarSystem
            val qOk = q.isEmpty() ||
                item.localizedTitle.lowercase().contains(q) ||
                item.englishTitle.lowercase().contains(q) ||
                item.localizedDescription.lowercase().contains(q) ||
                item.localizedDate.lowercase().contains(q)
            calOk && qOk
        }
    }
    val filteredRegional = remember(overview.regionalFestivals, q, selectedCalendarSystem) {
        overview.regionalFestivals.filter { item ->
            val calOk = selectedCalendarSystem == null || item.calendarSystem == selectedCalendarSystem
            val qOk = q.isEmpty() ||
                item.localizedTitle.lowercase().contains(q) ||
                item.englishTitle.lowercase().contains(q) ||
                item.localizedDescription.lowercase().contains(q) ||
                item.stateBadges.any { s -> s.lowercase().contains(q) } ||
                item.localizedDate.lowercase().contains(q)
            calOk && qOk
        }
    }
    val filteredAuspicious = remember(overview.auspiciousPanchangDates, q, selectedAuspiciousCategory) {
        overview.auspiciousPanchangDates.filter { item ->
            val catOk = selectedAuspiciousCategory == null || item.category == selectedAuspiciousCategory
            val qOk = q.isEmpty() ||
                item.localizedTitle.lowercase().contains(q) ||
                item.englishTitle.lowercase().contains(q) ||
                item.tithiDisplay.lowercase().contains(q) ||
                item.nakshatraDisplay.lowercase().contains(q) ||
                item.categoryLabel.lowercase().contains(q) ||
                item.localizedDate.lowercase().contains(q)
            catOk && qOk
        }
    }

    val yearText = I18nFormatter.formatDigits(displayedYear.toString(), language, useNativeNumerals)
    val natCountText = I18nFormatter.formatDigits(overview.nationalHolidays.size.toString(), language, useNativeNumerals)
    val regCountText = I18nFormatter.formatDigits(overview.regionalFestivals.size.toString(), language, useNativeNumerals)
    val ausCountText = I18nFormatter.formatDigits(overview.auspiciousPanchangDates.size.toString(), language, useNativeNumerals)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("localized_regional_database_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = labels.sectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = labels.sectionSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = yearText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // 1-Tap Multi-Script Language Switcher (Hindi, Tamil, Telugu, Bengali, Marathi, English)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                flagshipLanguages.forEach { lang ->
                    val isSelected = lang.code.equals(language.code, ignoreCase = true)
                    val chipFont = scriptFontFamilyForLanguage(lang.code)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectLanguage(lang.code) },
                        label = {
                            Text(
                                text = lang.nativeName,
                                fontFamily = chipFont,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quick_lang_chip_${lang.code}")
                    )
                }
                AssistChip(
                    onClick = onOpenAllLanguages,
                    label = { Text("+18", maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("quick_lang_all_button")
                )
            }

            // Active Script, Region & Native Numerals Controls
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = useNativeNumerals,
                    onClick = { onToggleNativeNumerals(!useNativeNumerals) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Numbers,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "${labels.nativeNumeralsLabel} (${I18nFormatter.formatDigits("2026", language, true)})",
                            maxLines = 1
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("native_numerals_quick_toggle")
                )

                AssistChip(
                    onClick = onOpenStatePicker,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "${labels.regionPrefix}: ${overview.effectiveRegionState.displayName}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("regional_db_state_picker_chip")
                )
            }

            // Dynamic Script + Regional Calendar System Status Strip
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${labels.scriptPrefix}: $scriptLabel  ·  ${overview.profile.nativeEraLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${labels.calendarSystemPrefix}: ${overview.profile.traditionalCalendarSystem}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 3-Mode Segmented Selector: National Holidays | Regional Festivals | Auspicious & Panchang
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    Triple(RegionalDatabaseTab.NATIONAL, "${labels.tabNational} ($natCountText)", "db_tab_national"),
                    Triple(RegionalDatabaseTab.REGIONAL, "${labels.tabRegional} ($regCountText)", "db_tab_regional"),
                    Triple(RegionalDatabaseTab.AUSPICIOUS_PANCHANG, "${labels.tabAuspiciousPanchang} ($ausCountText)", "db_tab_auspicious")
                )
                tabs.forEachIndexed { idx, (tab, title, tag) ->
                    SegmentedButton(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                        modifier = Modifier.testTag(tag)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = { Text(labels.searchPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("regional_db_search_input")
            )

            // Sub-filter chips: Cultural Calendar Systems (for Holidays/Festivals) or Auspicious Categories
            if (activeTab == RegionalDatabaseTab.AUSPICIOUS_PANCHANG) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedAuspiciousCategory == null,
                        onClick = { selectedAuspiciousCategory = null },
                        label = { Text(labels.tabAuspiciousPanchang, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    AuspiciousDateCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedAuspiciousCategory == cat,
                            onClick = {
                                selectedAuspiciousCategory = if (selectedAuspiciousCategory == cat) null else cat
                            },
                            label = { Text(cat.localizedLabel(language.code), maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            } else if (availableCalendarSystems.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCalendarSystem == null,
                        onClick = { selectedCalendarSystem = null },
                        label = { Text(labels.allCalendarsLabel, maxLines = 1) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("regional_db_cal_filter_all")
                    )
                    availableCalendarSystems.forEach { calSystem ->
                        FilterChip(
                            selected = selectedCalendarSystem == calSystem,
                            onClick = {
                                selectedCalendarSystem = if (selectedCalendarSystem == calSystem) null else calSystem
                            },
                            label = { Text(calSystem.localizedBadge(language.code), maxLines = 1) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("regional_db_cal_filter_${calSystem.name.lowercase()}")
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Active Tab Content List
            val visibleLimit = if (expandedList) Int.MAX_VALUE else 5
            when (activeTab) {
                RegionalDatabaseTab.NATIONAL -> {
                    val items = filteredNational
                    if (items.isEmpty()) {
                        EmptyDatabaseNotice(labels.emptyResultsText)
                    } else {
                        items.take(visibleLimit).forEach { item ->
                            LocalizedHolidayDatabaseRow(
                                item = item,
                                labels = labels,
                                showEnglishSubtitle = language.code != "en" && item.localizedTitle != item.englishTitle,
                                onJumpToDate = { onJumpToDate(CalendarDate(item.year, item.month, item.day)) },
                                onSaveReminder = {
                                    onSaveReminder(item.localizedTitle, item.localizedDescription, item.dateIso)
                                }
                            )
                        }
                        if (items.size > 5) {
                            ExpandToggleRow(
                                expanded = expandedList,
                                totalCount = items.size,
                                language = language,
                                useNativeNumerals = useNativeNumerals,
                                labels = labels,
                                onToggle = { expandedList = !expandedList }
                            )
                        }
                    }
                }

                RegionalDatabaseTab.REGIONAL -> {
                    val items = filteredRegional
                    if (items.isEmpty()) {
                        EmptyDatabaseNotice(labels.emptyResultsText)
                    } else {
                        items.take(visibleLimit).forEach { item ->
                            LocalizedHolidayDatabaseRow(
                                item = item,
                                labels = labels,
                                showEnglishSubtitle = language.code != "en" && item.localizedTitle != item.englishTitle,
                                onJumpToDate = { onJumpToDate(CalendarDate(item.year, item.month, item.day)) },
                                onSaveReminder = {
                                    onSaveReminder(item.localizedTitle, item.localizedDescription, item.dateIso)
                                }
                            )
                        }
                        if (items.size > 5) {
                            ExpandToggleRow(
                                expanded = expandedList,
                                totalCount = items.size,
                                language = language,
                                useNativeNumerals = useNativeNumerals,
                                labels = labels,
                                onToggle = { expandedList = !expandedList }
                            )
                        }
                    }
                }

                RegionalDatabaseTab.AUSPICIOUS_PANCHANG -> {
                    val items = filteredAuspicious
                    if (items.isEmpty()) {
                        EmptyDatabaseNotice(labels.emptyResultsText)
                    } else {
                        items.take(visibleLimit).forEach { item ->
                            EnrichedAuspiciousPanchangRow(
                                item = item,
                                labels = labels,
                                showEnglishSubtitle = language.code != "en" && item.localizedTitle != item.englishTitle,
                                onJumpToDate = { onJumpToDate(CalendarDate(item.year, item.month, item.day)) },
                                onSaveReminder = {
                                    val notes = "${item.tithiDisplay} (${item.pakshaDisplay}) · ${item.nakshatraDisplay} · ${labels.abhijitLabel}: ${item.abhijitMuhuratDisplay}"
                                    onSaveReminder(item.localizedTitle, notes, item.dateIso)
                                }
                            )
                        }
                        if (items.size > 5) {
                            ExpandToggleRow(
                                expanded = expandedList,
                                totalCount = items.size,
                                language = language,
                                useNativeNumerals = useNativeNumerals,
                                labels = labels,
                                onToggle = { expandedList = !expandedList }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LocalizedHolidayDatabaseRow(
    item: LocalizedCalendarItem,
    labels: LocalizedDatabaseUiLabels,
    showEnglishSubtitle: Boolean,
    onJumpToDate: () -> Unit,
    onSaveReminder: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isPrimaryRegionMatch) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier.fillMaxWidth()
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
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = item.localizedDate,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (item.gazetted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = labels.gazettedBadge,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = labels.gazettedBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            Text(
                text = item.localizedTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (showEnglishSubtitle) {
                Text(
                    text = item.englishTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = item.localizedDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SmallMetaBadge(text = item.calendarSystemLabel, icon = Icons.Rounded.Public)
                item.stateBadges.take(2).forEach { stateName ->
                    SmallMetaBadge(text = stateName, icon = Icons.Rounded.LocationOn)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onJumpToDate,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(labels.viewOnCalendarAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onSaveReminder,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.AddAlert, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(labels.remindAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun EnrichedAuspiciousPanchangRow(
    item: EnrichedAuspiciousPanchangDate,
    labels: LocalizedDatabaseUiLabels,
    showEnglishSubtitle: Boolean,
    onJumpToDate: () -> Unit,
    onSaveReminder: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isGoldenSiddhaDay) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                ) {
                    Text(
                        text = item.localizedDate,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = item.categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (item.isGoldenSiddhaDay) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = labels.siddhaBadge,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.localizedTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (showEnglishSubtitle) {
                    Text(
                        text = item.englishTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Live Panchang Details Grid (Tithi, Nakshatra, Yoga, Sunrise/Sunset, Abhijit Muhurat, Rahu Kaal)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PanchangDetailCell(
                            label = labels.tithiLabel,
                            value = "${item.tithiDisplay} · ${item.pakshaDisplay}",
                            modifier = Modifier.weight(1f)
                        )
                        PanchangDetailCell(
                            label = labels.nakshatraLabel,
                            value = item.nakshatraDisplay,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PanchangDetailCell(
                            label = "${labels.sunriseLabel} / ${labels.sunsetLabel}",
                            value = "☀ ${item.sunriseDisplay} · ☾ ${item.sunsetDisplay}",
                            modifier = Modifier.weight(1f)
                        )
                        PanchangDetailCell(
                            label = labels.yogaLabel,
                            value = item.yogaDisplay,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PanchangDetailCell(
                            label = labels.abhijitLabel,
                            value = item.abhijitMuhuratDisplay,
                            highlight = true,
                            modifier = Modifier.weight(1f)
                        )
                        PanchangDetailCell(
                            label = labels.rahuKaalLabel,
                            value = item.rahuKaalDisplay,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onJumpToDate,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(labels.viewOnCalendarAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onSaveReminder,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.AddAlert, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(labels.remindAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun PanchangDetailCell(
    label: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SmallMetaBadge(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpandToggleRow(
    expanded: Boolean,
    totalCount: Int,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    labels: LocalizedDatabaseUiLabels,
    onToggle: () -> Unit
) {
    val countText = I18nFormatter.formatDigits(totalCount.toString(), language, useNativeNumerals)
    TextButton(
        onClick = onToggle,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("regional_db_expand_toggle")
    ) {
        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (expanded) labels.showLessLabel else "${labels.showMoreLabel} ($countText)"
        )
    }
}

@Composable
private fun EmptyDatabaseNotice(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.WbSunny,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
