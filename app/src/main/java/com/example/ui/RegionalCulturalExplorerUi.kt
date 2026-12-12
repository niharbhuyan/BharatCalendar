package com.example.ui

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.holidays.FestivalCulturalProfile
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayLocalizationCatalog
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.IndianRegionZone
import com.example.data.holidays.IndianState
import com.example.data.holidays.RegionalCulturalGuide
import com.example.data.holidays.calendarSystem
import com.example.data.holidays.mappedIndianLanguages
import com.example.localization.IndianLanguage
import com.example.localization.LocalRegionalCalendarLabels
import com.example.viewmodel.CalendarDate

/**
 * Interactive explorer showcasing regional and cultural holidays across Indian states and
 * traditions (Diwali, Eid, Pongal, Bihu, Durga Puja, Onam, and 100+ state celebrations)
 * with concise descriptions and one-tap deep cultural guides.
 */
@Composable
fun RegionalCulturalHolidaysExplorerCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    selectedState: IndianState,
    onSelectState: (IndianState) -> Unit,
    onOpenFestivalDetail: (HolidayRecord) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val labels = LocalRegionalCalendarLabels.current
    var selectedZone by rememberSaveable { mutableStateOf(IndianRegionZone.ALL) }
    var selectedTradition by rememberSaveable { mutableStateOf<HolidayReligion?>(null) }
    var showAllFiltered by rememberSaveable { mutableStateOf(false) }

    val signatureFestivals = remember(displayedYear) {
        RegionalCulturalGuide.signatureFestivalsForYear(displayedYear)
    }

    val allYearHolidays = remember(displayedYear) {
        RegionalCulturalGuide.allHolidaysForYear(displayedYear)
    }

    val filteredRegionalHolidays = remember(allYearHolidays, selectedZone, selectedTradition) {
        RegionalCulturalGuide.filterByZoneAndTradition(
            holidays = allYearHolidays,
            zone = selectedZone,
            religion = selectedTradition
        )
    }

    val zoneStates = remember(selectedZone) {
        if (selectedZone == IndianRegionZone.ALL || selectedZone == IndianRegionZone.PAN_INDIA) {
            emptyList()
        } else {
            IndianRegionZone.statesInZone(selectedZone)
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
            .testTag("regional_cultural_explorer_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = "Regional and cultural holidays explorer",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = labels.regionalExplorerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = labels.regionalExplorerSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "${language.formatNumber(allYearHolidays.size, useNativeNumerals)}+",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Section 1: Signature Indian Festivals Carousel
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${labels.signatureFestivalsTitle} (${language.formatNumber(displayedYear, useNativeNumerals)})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = labels.tapAnyCardHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 4.dp),
                    modifier = Modifier.testTag("signature_festivals_carousel")
                ) {
                    items(
                        items = signatureFestivals,
                        key = { (holiday, _) -> "sig_${holiday.id}" }
                    ) { (holiday, profile) ->
                        SignatureFestivalSpotlightCard(
                            holiday = holiday,
                            profile = profile,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            onClick = { onOpenFestivalDetail(holiday) }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

            // Section 2: Explore by Indian Region & Tradition
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.exploreByRegionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IndianRegionZone.entries.forEach { zone ->
                        FilterChip(
                            selected = selectedZone == zone,
                            onClick = {
                                selectedZone = zone
                                showAllFiltered = false
                            },
                            label = { Text(zone.shortLabel) },
                            modifier = Modifier.testTag("region_zone_chip_${zone.name.lowercase()}")
                        )
                    }
                }

                Text(
                    text = "${selectedZone.displayName}: ${selectedZone.regionalHighlight}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (zoneStates.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        zoneStates.forEach { state ->
                            val isSelected = state == selectedState
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectState(state) },
                                label = { Text(state.displayName) },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else {
                                    null
                                },
                                modifier = Modifier.testTag("zone_state_chip_${state.code.lowercase()}")
                            )
                        }
                    }
                }

                Text(
                    text = labels.filterByTraditionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTradition == null,
                        onClick = {
                            selectedTradition = null
                            showAllFiltered = false
                        },
                        label = { Text(labels.allTraditionsLabel) },
                        modifier = Modifier.testTag("tradition_filter_chip_all")
                    )
                    HolidayReligion.entries.forEach { religion ->
                        FilterChip(
                            selected = selectedTradition == religion,
                            onClick = {
                                selectedTradition = if (selectedTradition == religion) null else religion
                                showAllFiltered = false
                            },
                            label = {
                                Text(
                                    HolidayLocalizationCatalog.localizedReligionLabel(
                                        religion = religion,
                                        languageCode = language.code
                                    )
                                )
                            },
                            modifier = Modifier.testTag("tradition_filter_chip_${religion.name.lowercase()}")
                        )
                    }
                }
            }

            // Matching regional festival preview cards
            if (filteredRegionalHolidays.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No festivals match ${selectedZone.displayName} with this tradition filter. Try selecting All Traditions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                val previewLimit = 5
                val visibleItems = if (showAllFiltered) {
                    filteredRegionalHolidays
                } else {
                    filteredRegionalHolidays.take(previewLimit)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${language.formatNumber(filteredRegionalHolidays.size, useNativeNumerals)} holidays in ${selectedZone.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (selectedZone != IndianRegionZone.ALL || selectedTradition != null) {
                            TextButton(
                                onClick = {
                                    selectedZone = IndianRegionZone.ALL
                                    selectedTradition = null
                                    showAllFiltered = false
                                }
                            ) {
                                Text(labels.resetLabel)
                            }
                        }
                    }

                    visibleItems.forEach { holiday ->
                        RegionalHolidaySummaryRow(
                            holiday = holiday,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            onOpenDetail = { onOpenFestivalDetail(holiday) },
                            onJumpToDate = {
                                onJumpToDate(CalendarDate(holiday.year, holiday.month, holiday.day))
                            }
                        )
                    }

                    if (filteredRegionalHolidays.size > previewLimit) {
                        FilledTonalButton(
                            onClick = { showAllFiltered = !showAllFiltered },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("regional_explorer_toggle_all_button")
                        ) {
                            Text(
                                text = if (showAllFiltered) {
                                    labels.showFewerLabel
                                } else {
                                    "${labels.regionalExplorerTitle} (${language.formatNumber(filteredRegionalHolidays.size, useNativeNumerals)})"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignatureFestivalSpotlightCard(
    holiday: HolidayRecord,
    profile: FestivalCulturalProfile,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onClick: () -> Unit
) {
    val localizedName = holiday.localizedTitle(language.code)
    val stateSummary = remember(holiday.id) {
        RegionalCulturalGuide.observedStatesSummary(holiday, maxExplicitStates = 2)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(268.dp)
            .clickable(onClick = onClick)
            .testTag("signature_festival_card_${holiday.canonicalPreferenceKey()}")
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
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = profile.regionZone.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = HolidayLocalizationCatalog.localizedReligionLabel(
                            religion = holiday.religion,
                            languageCode = language.code
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = localizedName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (localizedName != holiday.defaultName) {
                    Text(
                        text = holiday.defaultName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${holiday.localizedFormattedDate(language, useNativeNumerals)} · $stateSummary",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = profile.briefDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = profile.spotlightLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = LocalRegionalCalendarLabels.current.detailsLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open cultural details for ${holiday.defaultName}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RegionalHolidaySummaryRow(
    holiday: HolidayRecord,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onOpenDetail: () -> Unit,
    onJumpToDate: () -> Unit
) {
    val profile = remember(holiday.id) { RegionalCulturalGuide.profileFor(holiday) }
    val stateSummary = remember(holiday.id) {
        RegionalCulturalGuide.observedStatesSummary(holiday, maxExplicitStates = 3)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("regional_holiday_row_${holiday.canonicalPreferenceKey()}")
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
                        text = holiday.localizedTitle(language.code),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${holiday.localizedFormattedDate(language, useNativeNumerals)} · $stateSummary",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = HolidayLocalizationCatalog.localizedReligionLabel(
                            religion = holiday.religion,
                            languageCode = language.code
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = profile.briefDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onJumpToDate,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(LocalRegionalCalendarLabels.current.calendarActionLabel, style = MaterialTheme.typography.labelMedium)
                }
                TextButton(
                    onClick = onOpenDetail,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(LocalRegionalCalendarLabels.current.culturalGuideLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

/**
 * Rich cultural guide modal bottom sheet showing the brief description, key celebrations,
 * traditional greeting, festive foods, observed Indian states, and quick calendar/share actions.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FestivalCulturalDetailSheet(
    holiday: HolidayRecord,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onSelectState: ((IndianState) -> Unit)? = null,
    onJumpToDate: ((CalendarDate) -> Unit)? = null,
    onShareFestival: (() -> Unit)? = null,
    onCreateGreetingCard: (() -> Unit)? = null,
    onOpenRitualGuide: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val labels = LocalRegionalCalendarLabels.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val profile = remember(holiday.id) { RegionalCulturalGuide.profileFor(holiday) }
    val localizedName = holiday.localizedTitle(language.code)
    val explicitStates = remember(holiday.id) {
        holiday.states.filter { it != IndianState.ALL_INDIA }.sortedBy { it.displayName }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("festival_cultural_detail_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Header Banner
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = profile.regionZone.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = HolidayLocalizationCatalog.localizedReligionLabel(
                                    religion = holiday.religion,
                                    languageCode = language.code
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = HolidayLocalizationCatalog.localizedSignificanceLabel(
                                    significance = holiday.significance,
                                    languageCode = language.code
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = localizedName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (localizedName != holiday.defaultName) {
                        Text(
                            text = holiday.defaultName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${holiday.localizedFormattedDate(language, useNativeNumerals)} · ${profile.spotlightLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // About / Brief Description
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = labels.aboutFestivalTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = profile.briefDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Key Traditions & Celebrations
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.howCelebratedTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                profile.celebrationHighlights.forEach { highlight ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp)
                        )
                        Text(
                            text = highlight,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Traditional Greeting & Festive Foods
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Celebration,
                            contentDescription = "Traditional greeting",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = labels.traditionalGreetingLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = profile.traditionalGreeting,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restaurant,
                            contentDescription = labels.festiveDelicaciesLabel,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = labels.festiveDelicaciesLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = profile.festiveDelicacies,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Calendar System & Mapped Indian Languages
            val holidayCalSystem = remember(holiday.id) { holiday.calendarSystem() }
            val holidayMappedLanguages = remember(holiday.id) { holiday.mappedIndianLanguages() }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cultural_sheet_calendar_system_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${holidayCalSystem.localizedName(language.code)} · ${holidayCalSystem.primaryEraName}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = holidayCalSystem.calculationBasis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        holidayMappedLanguages.take(8).forEach { mappedLang ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "${mappedLang.nativeName} (${mappedLang.englishName})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Observed States / Regions
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.observedAcrossLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (holiday.isPanIndia()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = labels.nationwideLabel,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        explicitStates.forEach { state ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.clickable(enabled = onSelectState != null) {
                                    onSelectState?.invoke(state)
                                    onDismiss()
                                }
                            ) {
                                Text(
                                    text = state.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onJumpToDate != null) {
                    Button(
                        onClick = {
                            onJumpToDate(CalendarDate(holiday.year, holiday.month, holiday.day))
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("cultural_sheet_jump_calendar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("${labels.viewOnCalendarLabel} (${holiday.localizedFormattedDate(language, useNativeNumerals)})")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onShareFestival != null) {
                        FilledTonalButton(
                            onClick = {
                                onDismiss()
                                onShareFestival()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("cultural_sheet_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(labels.shareLabel)
                        }
                    }
                    if (onCreateGreetingCard != null) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onCreateGreetingCard()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("cultural_sheet_card_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(labels.greetingCardLabel)
                        }
                    }
                }

                if (onOpenRitualGuide != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenRitualGuide()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("cultural_sheet_ritual_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Checklist,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(labels.pujaChecklistLabel)
                    }
                }
            }
        }
    }
}
