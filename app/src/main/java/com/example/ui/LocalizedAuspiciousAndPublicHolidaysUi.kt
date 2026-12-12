package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.AuspiciousDateCategory
import com.example.data.holidays.AuspiciousDateRecord
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.LanguageHolidayMapper
import com.example.data.holidays.RegionalCulturalGuide
import com.example.data.holidays.calendarSystem
import com.example.data.holidays.mappedIndianLanguages
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.localization.LocalRegionalCalendarLabels
import com.example.viewmodel.CalendarDate

/**
 * Interactive hub mapping the user's active Indian language setting to:
 * 1. National & Regional Public Holidays
 * 2. Traditional Auspicious Dates (Ekadashi, Purnima, Amavasya, Pradosh, Sankashti, Sankranti, Shubh Muhurat)
 * 3. Language-Mapped Regional Cultural Festivals
 * Includes a one-tap language switch button so UI and calendar text update dynamically on the fly.
 */
@Composable
fun LanguageMappedCalendarHubCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    selectedState: IndianState,
    onSelectState: (IndianState) -> Unit,
    onOpenLanguageSwitcher: () -> Unit,
    onOpenFestivalDetail: (HolidayRecord) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalCalendarStrings.current
    val labels = LocalRegionalCalendarLabels.current

    var activeSection by rememberSaveable { mutableIntStateOf(0) } // 0 = Auspicious, 1 = Public Holidays, 2 = Regional Festivals
    var selectedAuspiciousCategory by rememberSaveable { mutableStateOf<AuspiciousDateCategory?>(null) }
    var expandedList by rememberSaveable { mutableStateOf(false) }

    val mappedBundle = remember(language.code, displayedYear) {
        LanguageHolidayMapper.mappedCalendarSummaryFor(language.code, displayedYear)
    }

    val filteredAuspicious = remember(mappedBundle.auspiciousDates, selectedAuspiciousCategory) {
        if (selectedAuspiciousCategory == null) {
            mappedBundle.auspiciousDates
        } else {
            mappedBundle.auspiciousDates.filter { it.category == selectedAuspiciousCategory }
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("language_mapped_calendar_hub_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with active language & instant dynamic switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = labels.languageCalendarHubTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${language.nativeName} (${language.englishName}) · ${mappedBundle.profile.traditionalCalendarSystem}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onOpenLanguageSwitcher,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hub_switch_language_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = strings.switchLanguageLabel,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = language.nativeName,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }

            // Optional quick sync chip linking language's primary regional state
            if (mappedBundle.profile.primaryState != IndianState.ALL_INDIA &&
                mappedBundle.profile.primaryState != selectedState
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectState(mappedBundle.profile.primaryState) }
                        .testTag("hub_sync_language_state_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${labels.syncStateToLanguageLabel}: ${mappedBundle.profile.primaryState.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = mappedBundle.profile.nativeEraLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 3-way Segmented Selector: Auspicious Dates | Public Holidays | Regional Festivals
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                SegmentedButton(
                    selected = activeSection == 0,
                    onClick = {
                        activeSection = 0
                        expandedList = false
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    modifier = Modifier.testTag("hub_tab_auspicious_dates")
                ) {
                    Text(
                        text = labels.auspiciousDatesTab,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                SegmentedButton(
                    selected = activeSection == 1,
                    onClick = {
                        activeSection = 1
                        expandedList = false
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    modifier = Modifier.testTag("hub_tab_public_holidays")
                ) {
                    Text(
                        text = labels.publicHolidaysTab,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                SegmentedButton(
                    selected = activeSection == 2,
                    onClick = {
                        activeSection = 2
                        expandedList = false
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    modifier = Modifier.testTag("hub_tab_regional_festivals")
                ) {
                    Text(
                        text = labels.regionalFestivalsTab,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            when (activeSection) {
                0 -> {
                    // Auspicious Dates Category Filter Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedAuspiciousCategory == null,
                            onClick = {
                                selectedAuspiciousCategory = null
                                expandedList = false
                            },
                            label = {
                                Text(
                                    "${labels.allAuspiciousLabel} (${language.formatNumber(mappedBundle.auspiciousDates.size, useNativeNumerals)})"
                                )
                            },
                            modifier = Modifier.testTag("auspicious_cat_all")
                        )
                        AuspiciousDateCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedAuspiciousCategory == cat,
                                onClick = {
                                    selectedAuspiciousCategory = if (selectedAuspiciousCategory == cat) null else cat
                                    expandedList = false
                                },
                                label = { Text(cat.localizedLabel(language.code)) },
                                modifier = Modifier.testTag("auspicious_cat_${cat.name.lowercase()}")
                            )
                        }
                    }

                    val previewLimit = 6
                    val itemsToShow = if (expandedList) filteredAuspicious else filteredAuspicious.take(previewLimit)

                    if (itemsToShow.isEmpty()) {
                        Text(
                            text = labels.noMatchesHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsToShow.forEach { record ->
                                AuspiciousDateRow(
                                    record = record,
                                    language = language,
                                    useNativeNumerals = useNativeNumerals,
                                    onJumpToDate = {
                                        onJumpToDate(CalendarDate(record.year, record.month, record.day))
                                    }
                                )
                            }
                            if (filteredAuspicious.size > previewLimit) {
                                FilledTonalButton(
                                    onClick = { expandedList = !expandedList },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("auspicious_toggle_expand_button")
                                ) {
                                    Text(
                                        text = if (expandedList) {
                                            labels.showFewerLabel
                                        } else {
                                            "${labels.auspiciousDatesTab} (${language.formatNumber(filteredAuspicious.size, useNativeNumerals)})"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // National + Language-Mapped Regional Public Holidays
                    val national = mappedBundle.nationalPublicHolidays
                    val regional = mappedBundle.regionalPublicHolidays

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${labels.nationalPublicHolidaysTitle} (${language.formatNumber(national.size, useNativeNumerals)})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val nationalShown = if (expandedList) national else national.take(4)
                        nationalShown.forEach { holiday ->
                            PublicHolidayCompactRow(
                                holiday = holiday,
                                language = language,
                                useNativeNumerals = useNativeNumerals,
                                onOpenDetail = { onOpenFestivalDetail(holiday) },
                                onJumpToDate = {
                                    onJumpToDate(CalendarDate(holiday.year, holiday.month, holiday.day))
                                }
                            )
                        }

                        if (regional.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            Text(
                                text = "${labels.statePublicHolidaysTitle} · ${mappedBundle.profile.primaryState.displayName} (${language.formatNumber(regional.size, useNativeNumerals)})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            val regionalShown = if (expandedList) regional else regional.take(4)
                            regionalShown.forEach { holiday ->
                                PublicHolidayCompactRow(
                                    holiday = holiday,
                                    language = language,
                                    useNativeNumerals = useNativeNumerals,
                                    onOpenDetail = { onOpenFestivalDetail(holiday) },
                                    onJumpToDate = {
                                        onJumpToDate(CalendarDate(holiday.year, holiday.month, holiday.day))
                                    }
                                )
                            }
                        }

                        if (national.size > 4 || regional.size > 4) {
                            FilledTonalButton(
                                onClick = { expandedList = !expandedList },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("public_holidays_toggle_expand_button")
                            ) {
                                Text(
                                    text = if (expandedList) {
                                        labels.showFewerLabel
                                    } else {
                                        "${labels.publicHolidaysTab} (${language.formatNumber(national.size + regional.size, useNativeNumerals)})"
                                    }
                                )
                            }
                        }
                    }
                }

                else -> {
                    // Regional Festivals mapped to the active language's states
                    val regionalFestivals = mappedBundle.regionalFestivals
                    val previewLimit = 6
                    val itemsToShow = if (expandedList) regionalFestivals else regionalFestivals.take(previewLimit)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsToShow.forEach { holiday ->
                            PublicHolidayCompactRow(
                                holiday = holiday,
                                language = language,
                                useNativeNumerals = useNativeNumerals,
                                onOpenDetail = { onOpenFestivalDetail(holiday) },
                                onJumpToDate = {
                                    onJumpToDate(CalendarDate(holiday.year, holiday.month, holiday.day))
                                }
                            )
                        }
                        if (regionalFestivals.size > previewLimit) {
                            FilledTonalButton(
                                onClick = { expandedList = !expandedList },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("regional_mapped_toggle_expand_button")
                            ) {
                                Text(
                                    text = if (expandedList) {
                                        labels.showFewerLabel
                                    } else {
                                        "${labels.regionalFestivalsTab} (${language.formatNumber(regionalFestivals.size, useNativeNumerals)})"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuspiciousDateRow(
    record: AuspiciousDateRecord,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onJumpToDate: () -> Unit
) {
    val labels = LocalRegionalCalendarLabels.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (record.isGoldenSiddhaDay) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (record.isGoldenSiddhaDay) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onJumpToDate)
            .testTag("auspicious_date_row_${record.id}")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (record.isGoldenSiddhaDay) Icons.Rounded.Star else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = record.localizedName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = record.category.localizedLabel(language.code),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "${record.localizedFormattedDate(language, useNativeNumerals)} · ${record.tithiSummary} · ${record.nakshatraSummary}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "${labels.auspiciousForLabel}: ${record.auspiciousFor}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PublicHolidayCompactRow(
    holiday: HolidayRecord,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onOpenDetail: () -> Unit,
    onJumpToDate: () -> Unit
) {
    val labels = LocalRegionalCalendarLabels.current
    val stateSummary = remember(holiday.id) {
        RegionalCulturalGuide.observedStatesSummary(holiday, maxExplicitStates = 2)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("mapped_holiday_row_${holiday.id}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = holiday.localizedTitle(language.code),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val calSystem = remember(holiday.id) { holiday.calendarSystem() }
                    val langTags = remember(holiday.id) {
                        holiday.mappedIndianLanguages().take(3).joinToString(" · ") { it.nativeName }
                    }
                    Text(
                        text = "${holiday.localizedFormattedDate(language, useNativeNumerals)} · $stateSummary",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${calSystem.localizedBadge(language.code)} · ${holiday.religion.localizedLabel(language.code)} · $langTags",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (holiday.gazetted) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = labels.gazettedBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = holiday.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onJumpToDate,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(labels.calendarActionLabel, style = MaterialTheme.typography.labelMedium)
                }
                TextButton(
                    onClick = onOpenDetail,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(labels.culturalGuideLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

/**
 * Compact card rendered on CalendarScreen when the selected date falls on one or more
 * traditional auspicious dates (Ekadashi, Purnima, Amavasya, Pradosh Vrat, Sankashti,
 * Solar Sankranti, or Golden Siddha Muhurat).
 */
@Composable
fun DayAuspiciousDatesCard(
    auspiciousDates: List<AuspiciousDateRecord>,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    modifier: Modifier = Modifier
) {
    if (auspiciousDates.isEmpty()) return
    val labels = LocalRegionalCalendarLabels.current

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("calendar_day_auspicious_dates_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = labels.auspiciousTodayTitle,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = labels.auspiciousTodayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            auspiciousDates.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.localizedName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = item.category.localizedLabel(language.code),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${item.tithiSummary} · ${item.nakshatraSummary}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${labels.auspiciousForLabel}: ${item.auspiciousFor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
