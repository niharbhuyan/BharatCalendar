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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.CommunityAuspiciousDate
import com.example.data.holidays.CommunityCalendarBundle
import com.example.data.holidays.CommunityCalendarFacet
import com.example.data.holidays.CommunityCalendarFetchState
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianCommunity
import com.example.data.holidays.IndianState
import com.example.localization.IndianLanguage
import com.example.ui.theme.HarvestGreen
import com.example.ui.theme.HeritageIndigo
import com.example.ui.theme.NationalHolidayGold
import com.example.ui.theme.RegionalHolidayTeal
import com.example.viewmodel.CalendarDate
import java.text.DateFormat
import java.util.Date

private sealed interface CommunityTimelineEntry {
    val sortMonth: Int
    val sortDay: Int
    val stableKey: String

    data class HolidayItem(
        val holiday: HolidayRecord,
        val facet: CommunityCalendarFacet
    ) : CommunityTimelineEntry {
        override val sortMonth: Int = holiday.month
        override val sortDay: Int = holiday.day
        override val stableKey: String = "h_${facet.name}_${holiday.id}"
    }

    data class AuspiciousItem(
        val record: CommunityAuspiciousDate
    ) : CommunityTimelineEntry {
        override val sortMonth: Int = record.month
        override val sortDay: Int = record.day
        override val stableKey: String = "a_${record.id}"
    }
}

/**
 * Interactive Community Calendar card to fetch and display National holidays, Regional holidays,
 * Religious festivals, and Community-specific Auspicious dates for India's diverse communities.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommunityCalendarExplorerCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    selectedState: IndianState,
    selectedCommunity: IndianCommunity,
    bundle: CommunityCalendarBundle,
    fetchState: CommunityCalendarFetchState,
    onSelectCommunity: (IndianCommunity) -> Unit,
    onFetchCommunityNow: () -> Unit,
    onOpenStatePicker: () -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    onOpenHolidayDetail: (HolidayRecord) -> Unit,
    onSaveAuspiciousReminder: (CommunityAuspiciousDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFacet by rememberSaveable { mutableStateOf(CommunityCalendarFacet.ALL) }
    var showAllEntries by rememberSaveable(selectedCommunity.id, selectedFacet.name) {
        mutableStateOf(false)
    }

    val cachedEntry = remember(fetchState, selectedCommunity, selectedState, displayedYear, language.code) {
        fetchState.entryFor(selectedCommunity, selectedState, displayedYear, language.code)
    }

    val displayedEntries = remember(bundle, selectedFacet) {
        val list = when (selectedFacet) {
            CommunityCalendarFacet.ALL -> {
                bundle.nationalHolidays.map { CommunityTimelineEntry.HolidayItem(it, CommunityCalendarFacet.NATIONAL) } +
                    bundle.regionalHolidays.map { CommunityTimelineEntry.HolidayItem(it, CommunityCalendarFacet.REGIONAL) } +
                    bundle.religiousFestivals.map { CommunityTimelineEntry.HolidayItem(it, CommunityCalendarFacet.FESTIVALS) } +
                    bundle.auspiciousDates.map { CommunityTimelineEntry.AuspiciousItem(it) }
            }
            CommunityCalendarFacet.NATIONAL ->
                bundle.nationalHolidays.map { CommunityTimelineEntry.HolidayItem(it, CommunityCalendarFacet.NATIONAL) }
            CommunityCalendarFacet.REGIONAL ->
                bundle.regionalHolidays.map { CommunityTimelineEntry.HolidayItem(it, CommunityCalendarFacet.REGIONAL) }
            CommunityCalendarFacet.FESTIVALS ->
                bundle.religiousFestivals.map { CommunityTimelineEntry.HolidayItem(it, CommunityCalendarFacet.FESTIVALS) }
            CommunityCalendarFacet.AUSPICIOUS ->
                bundle.auspiciousDates.map { CommunityTimelineEntry.AuspiciousItem(it) }
        }
        list.sortedWith(compareBy<CommunityTimelineEntry> { it.sortMonth }.thenBy { it.sortDay })
    }

    val previewLimit = 6
    val visibleEntries = if (showAllEntries) displayedEntries else displayedEntries.take(previewLimit)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("community_calendar_explorer_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Live Fetch Trigger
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
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Diversity3,
                            contentDescription = "Indian Communities Calendar Explorer",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Indian Communities Calendar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${selectedCommunity.localizedName(language.code)} · ${selectedCommunity.sacredCalendarName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onFetchCommunityNow,
                    enabled = !fetchState.isFetching,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("fetch_community_calendar_button")
                ) {
                    if (fetchState.isFetching) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = if (cachedEntry != null) Icons.Rounded.CloudDone else Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (fetchState.isFetching) {
                            "Fetching…"
                        } else if (cachedEntry != null) {
                            "Refresh"
                        } else {
                            "Fetch Live"
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Community Selector Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Community Tradition",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedButton(
                        onClick = onOpenStatePicker,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("community_state_picker_button")
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${selectedState.displayName} (${language.formatNumber(displayedYear, useNativeNumerals)})",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IndianCommunity.entries.forEach { community ->
                        FilterChip(
                            selected = selectedCommunity == community,
                            onClick = { onSelectCommunity(community) },
                            label = { Text(community.localizedName(language.code)) },
                            modifier = Modifier.testTag("community_chip_${community.id}")
                        )
                    }
                }

                Text(
                    text = selectedCommunity.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Live Sync / Error Banner
            if (!fetchState.errorMessage.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("community_fetch_error_banner")
                ) {
                    Text(
                        text = "${fetchState.errorMessage} Showing curated ${selectedCommunity.shortLabel} dates below.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val statusText = buildString {
                        append(fetchState.statusMessage)
                        if (cachedEntry != null && cachedEntry.fetchedAtEpochMs > 0L) {
                            val stamp = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                .format(Date(cachedEntry.fetchedAtEpochMs))
                            append(" · Synced ")
                            append(stamp)
                        }
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // 4-Facet Summary & Interactive Filter Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val counts = mapOf(
                    CommunityCalendarFacet.ALL to bundle.totalEntries,
                    CommunityCalendarFacet.NATIONAL to bundle.nationalHolidays.size,
                    CommunityCalendarFacet.REGIONAL to bundle.regionalHolidays.size,
                    CommunityCalendarFacet.FESTIVALS to bundle.religiousFestivals.size,
                    CommunityCalendarFacet.AUSPICIOUS to bundle.auspiciousDates.size
                )
                CommunityCalendarFacet.entries.forEach { facet ->
                    val count = counts[facet] ?: 0
                    FilterChip(
                        selected = selectedFacet == facet,
                        onClick = { selectedFacet = facet },
                        leadingIcon = {
                            val icon = when (facet) {
                                CommunityCalendarFacet.ALL -> Icons.Rounded.EventAvailable
                                CommunityCalendarFacet.NATIONAL -> Icons.Rounded.Flag
                                CommunityCalendarFacet.REGIONAL -> Icons.Rounded.LocationOn
                                CommunityCalendarFacet.FESTIVALS -> Icons.Rounded.Celebration
                                CommunityCalendarFacet.AUSPICIOUS -> Icons.Rounded.AutoAwesome
                            }
                            Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
                        },
                        label = {
                            Text("${facet.label} (${language.formatNumber(count, useNativeNumerals)})")
                        },
                        modifier = Modifier.testTag("community_facet_chip_${facet.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))

            if (visibleEntries.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No ${selectedFacet.label.lowercase()} dates currently listed for ${selectedCommunity.shortLabel} in ${selectedState.displayName}. Tap Fetch Live to query updated dates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    visibleEntries.forEach { entry ->
                        when (entry) {
                            is CommunityTimelineEntry.HolidayItem -> {
                                CommunityHolidayRowCard(
                                    holiday = entry.holiday,
                                    facet = entry.facet,
                                    language = language,
                                    useNativeNumerals = useNativeNumerals,
                                    onJumpToDate = {
                                        onJumpToDate(CalendarDate(entry.holiday.year, entry.holiday.month, entry.holiday.day))
                                    },
                                    onOpenDetail = { onOpenHolidayDetail(entry.holiday) }
                                )
                            }

                            is CommunityTimelineEntry.AuspiciousItem -> {
                                CommunityAuspiciousRowCard(
                                    record = entry.record,
                                    language = language,
                                    useNativeNumerals = useNativeNumerals,
                                    onJumpToDate = {
                                        onJumpToDate(CalendarDate(entry.record.year, entry.record.month, entry.record.day))
                                    },
                                    onSaveReminder = { onSaveAuspiciousReminder(entry.record) }
                                )
                            }
                        }
                    }

                    if (displayedEntries.size > previewLimit) {
                        FilledTonalButton(
                            onClick = { showAllEntries = !showAllEntries },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("community_toggle_show_all_button")
                        ) {
                            Text(
                                text = if (showAllEntries) {
                                    "Show Fewer Dates"
                                } else {
                                    "View All ${language.formatNumber(displayedEntries.size, useNativeNumerals)} ${selectedCommunity.shortLabel} Dates"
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
private fun CommunityHolidayRowCard(
    holiday: HolidayRecord,
    facet: CommunityCalendarFacet,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onJumpToDate: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val badgeColor: Color = when (facet) {
        CommunityCalendarFacet.NATIONAL -> NationalHolidayGold
        CommunityCalendarFacet.REGIONAL -> RegionalHolidayTeal
        CommunityCalendarFacet.FESTIVALS -> HarvestGreen
        else -> HeritageIndigo
    }
    val localizedTitle = holiday.localizedTitle(language.code)
    val dateLabel = holiday.localizedFormattedDate(language, useNativeNumerals)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("community_holiday_row_${holiday.id}")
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
                        text = localizedTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val subtitle = if (localizedTitle != holiday.defaultName) {
                        "${holiday.defaultName} · $dateLabel"
                    } else {
                        dateLabel
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = facet.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (holiday.isLiveFetched) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "Live",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${holiday.religion.localizedLabel(language.code)} · ${holiday.tradition}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onJumpToDate,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("View Day", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun CommunityAuspiciousRowCard(
    record: CommunityAuspiciousDate,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onJumpToDate: () -> Unit,
    onSaveReminder: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (record.isMajorSacredDay) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            1.dp,
            if (record.isMajorSacredDay) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onJumpToDate)
            .testTag("community_auspicious_row_${record.id}")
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
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (record.isMajorSacredDay) Icons.Rounded.Star else Icons.Rounded.AutoAwesome,
                        contentDescription = "Auspicious community date",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = record.localizedName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val dateText = record.localizedFormattedDate(language, useNativeNumerals)
                        val sub = if (record.localizedName != record.defaultName) {
                            "${record.defaultName} · $dateText"
                        } else {
                            dateText
                        }
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Auspicious",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (record.isLiveFetched) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "Live",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = record.sacredTiming,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            Text(
                text = "Auspicious for: ${record.auspiciousFor}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = record.traditionNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onSaveReminder,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remind Me", style = MaterialTheme.typography.labelMedium)
                }
                TextButton(
                    onClick = onJumpToDate,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("View Day", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

/**
 * Compact day-level card rendered inside CalendarScreen whenever the selected day has
 * community-specific sacred or auspicious dates for the active Indian community.
 */
@Composable
fun DayCommunityAuspiciousCard(
    community: IndianCommunity,
    records: List<CommunityAuspiciousDate>,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onSaveReminder: (CommunityAuspiciousDate) -> Unit,
    modifier: Modifier = Modifier
) {
    if (records.isEmpty()) return
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("day_community_auspicious_card")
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
                    imageVector = Icons.Rounded.Diversity3,
                    contentDescription = "Community sacred dates today",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${community.localizedName(language.code)} · Sacred & Auspicious Today",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            records.forEach { rec ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = rec.localizedName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${rec.sacredTiming} · ${rec.localizedFormattedDate(language, useNativeNumerals)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = rec.auspiciousFor,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = { onSaveReminder(rec) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = "Set reminder", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
