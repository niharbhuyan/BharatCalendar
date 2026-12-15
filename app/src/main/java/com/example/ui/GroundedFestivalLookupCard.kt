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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.FestivalLookupScope
import com.example.data.ai.GroundedLookupLocalization
import com.example.data.ai.GroundedUpcomingHoliday
import com.example.data.ai.GroundedUpcomingMuhurta
import com.example.data.ai.GroundingSource
import com.example.data.ai.RegionalLookupPresets
import com.example.data.holidays.IndianState
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguage
import com.example.viewmodel.GroundedLookupUiState

/**
 * Interactive real-time Google Search-grounded Regional Festival & Muhurta lookup card.
 * Supports querying up-to-date regional festival dates across any of India's 36 States/UTs or
 * Pan-India side-by-side comparison, custom queries, quick regional presets, year selection,
 * calendar date jumping, greeting card creation, and clickable Google Search web sources.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroundedFestivalLookupCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    selectedState: IndianState,
    activeAlmanacName: String,
    lookupState: GroundedLookupUiState,
    onRunLookup: (FestivalLookupScope, String) -> Unit,
    onJumpToDateIso: (String) -> Unit,
    onOpenSourceUrl: (String) -> Unit,
    onDismissResult: () -> Unit,
    modifier: Modifier = Modifier,
    onRunRegionalLookup: ((FestivalLookupScope, IndianState, Int, String) -> Unit)? = null,
    onCreateGreetingCard: ((GroundedUpcomingHoliday) -> Unit)? = null
) {
    val labels = remember(language.code) { GroundedLookupLocalization.labelsFor(language) }
    var customQuery by rememberSaveable { mutableStateOf("") }
    var lastScope by rememberSaveable { mutableStateOf(FestivalLookupScope.UPCOMING_30_DAYS) }
    var lookupTargetStateCode by rememberSaveable { mutableStateOf(selectedState.code) }
    var lookupTargetYear by rememberSaveable { mutableIntStateOf(displayedYear) }
    var hasUserOverriddenRegion by rememberSaveable { mutableStateOf(false) }
    var showRegionPicker by remember { mutableStateOf(false) }

    LaunchedEffect(selectedState.code) {
        if (!hasUserOverriddenRegion) {
            lookupTargetStateCode = selectedState.code
        }
    }
    LaunchedEffect(displayedYear) {
        lookupTargetYear = displayedYear
    }

    val targetState = remember(lookupTargetStateCode) {
        IndianState.fromCode(lookupTargetStateCode)
    }
    val targetStateLabel = if (targetState == IndianState.ALL_INDIA) {
        labels.allIndiaLabel
    } else {
        targetState.displayName
    }

    val isBusy = lookupState is GroundedLookupUiState.Loading ||
        lookupState is GroundedLookupUiState.Streaming

    fun triggerLookup(scope: FestivalLookupScope, queryText: String, overrideState: IndianState = targetState) {
        lastScope = scope
        if (onRunRegionalLookup != null) {
            onRunRegionalLookup.invoke(scope, overrideState, lookupTargetYear, queryText)
        } else {
            onRunLookup(scope, queryText)
        }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("grounded_festival_lookup_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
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
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TravelExplore,
                            contentDescription = labels.cardTitle,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = labels.cardTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$targetStateLabel · ${language.formatNumber(lookupTargetYear, useNativeNumerals)} · ${language.nativeName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = labels.liveBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            // Inline Region (All India / App State / 36 States & UTs) & Year Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = targetState == IndianState.ALL_INDIA,
                    enabled = !isBusy,
                    onClick = {
                        hasUserOverriddenRegion = true
                        lookupTargetStateCode = IndianState.ALL_INDIA.code
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(15.dp))
                    },
                    label = { Text(labels.allIndiaLabel) },
                    modifier = Modifier.testTag("lookup_region_all_india_chip")
                )

                if (selectedState != IndianState.ALL_INDIA) {
                    FilterChip(
                        selected = targetState == selectedState,
                        enabled = !isBusy,
                        onClick = {
                            hasUserOverriddenRegion = false
                            lookupTargetStateCode = selectedState.code
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp))
                        },
                        label = { Text(selectedState.displayName) },
                        modifier = Modifier.testTag("lookup_region_current_state_chip")
                    )
                }

                AssistChip(
                    onClick = { showRegionPicker = true },
                    enabled = !isBusy,
                    leadingIcon = {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp))
                    },
                    label = {
                        Text(
                            if (targetState != IndianState.ALL_INDIA && targetState != selectedState) {
                                "${targetState.displayName} ▾"
                            } else {
                                labels.changeStateLabel
                            }
                        )
                    },
                    modifier = Modifier.testTag("lookup_region_picker_chip")
                )

                listOf(2025, 2026, 2027).forEach { yr ->
                    FilterChip(
                        selected = lookupTargetYear == yr,
                        enabled = !isBusy,
                        onClick = { lookupTargetYear = yr },
                        label = { Text(language.formatNumber(yr, useNativeNumerals)) },
                        modifier = Modifier.testTag("lookup_year_chip_$yr")
                    )
                }
            }

            // Lookup scope preset chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    FestivalLookupScope.UPCOMING_30_DAYS,
                    FestivalLookupScope.STATE_HOLIDAYS,
                    FestivalLookupScope.PAN_INDIA_COMPARE,
                    FestivalLookupScope.SHUBH_MUHURTAS,
                    FestivalLookupScope.MULTI_FAITH
                ).forEach { scope ->
                    FilterChip(
                        selected = lastScope == scope && lookupState !is GroundedLookupUiState.Idle,
                        enabled = !isBusy,
                        onClick = {
                            val effectiveState = if (scope == FestivalLookupScope.PAN_INDIA_COMPARE) {
                                IndianState.ALL_INDIA
                            } else {
                                targetState
                            }
                            triggerLookup(scope, "", overrideState = effectiveState)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = when (scope) {
                                    FestivalLookupScope.SHUBH_MUHURTAS -> Icons.Rounded.Schedule
                                    FestivalLookupScope.STATE_HOLIDAYS -> Icons.Rounded.EventAvailable
                                    FestivalLookupScope.PAN_INDIA_COMPARE -> Icons.AutoMirrored.Rounded.CompareArrows
                                    FestivalLookupScope.MULTI_FAITH -> Icons.Rounded.AutoAwesome
                                    else -> Icons.Rounded.CalendarMonth
                                },
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = { Text(labels.labelForScope(scope)) },
                        modifier = Modifier.testTag("lookup_scope_chip_${scope.name.lowercase()}")
                    )
                }
            }

            // Custom real-time search bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customQuery,
                    onValueChange = { customQuery = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = {
                        Text(
                            text = "${labels.searchPlaceholderPrefix} ($targetStateLabel)…",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            val trimmed = customQuery.trim()
                            if (trimmed.isNotEmpty() && !isBusy) {
                                triggerLookup(FestivalLookupScope.CUSTOM, trimmed)
                            }
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("grounded_lookup_query_input")
                )
                FilledTonalButton(
                    onClick = {
                        val trimmed = customQuery.trim()
                        if (trimmed.isNotEmpty()) {
                            triggerLookup(FestivalLookupScope.CUSTOM, trimmed)
                        } else {
                            triggerLookup(FestivalLookupScope.UPCOMING_30_DAYS, "")
                        }
                    },
                    enabled = !isBusy,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("grounded_lookup_submit_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text(labels.searchButton, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Quick multi-state festival comparison presets
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = labels.quickIdeasLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RegionalLookupPresets.quickQueries.forEach { preset ->
                        AssistChip(
                            onClick = {
                                val builtQuery = preset.queryForStateAndYear(targetState, lookupTargetYear)
                                customQuery = builtQuery
                                triggerLookup(preset.preferredScope, builtQuery)
                            },
                            enabled = !isBusy,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.TravelExplore,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            label = { Text(preset.chipLabel, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("lookup_quick_preset_${preset.id}")
                        )
                    }
                }
            }

            when (lookupState) {
                is GroundedLookupUiState.Idle -> {
                    Text(
                        text = "$activeAlmanacName · $targetStateLabel (${language.formatNumber(lookupTargetYear, useNativeNumerals)}) — ${labels.searchingSubtitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is GroundedLookupUiState.Loading -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grounded_lookup_loading_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${labels.searchingPrefix}: ${lookupState.queryTitle}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = labels.searchingSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = onDismissResult,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("grounded_lookup_dismiss_button")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Cancel lookup")
                            }
                        }
                    }
                }

                is GroundedLookupUiState.Streaming -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grounded_lookup_streaming_card")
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text(
                                        text = "${labels.streamingPrefix}: ${lookupState.queryTitle}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = onDismissResult,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("grounded_lookup_dismiss_button")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Dismiss lookup")
                                }
                            }
                            Text(
                                text = lookupState.partialPreview,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (lookupState.sources.isNotEmpty()) {
                                GroundedSourceChipRow(
                                    heading = labels.verifiedSourcesLabel,
                                    sources = lookupState.sources,
                                    onOpenSourceUrl = onOpenSourceUrl
                                )
                            }
                        }
                    }
                }

                is GroundedLookupUiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grounded_lookup_error_card")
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
                                    text = "${labels.errorPrefix} · ${lookupState.queryTitle}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onDismissResult,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Dismiss error",
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                            Text(
                                text = lookupState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            OutlinedButton(
                                onClick = {
                                    triggerLookup(lookupState.scope, customQuery.trim())
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("grounded_lookup_retry_button")
                            ) {
                                Text(labels.retryButton)
                            }
                        }
                    }
                }

                is GroundedLookupUiState.Success -> {
                    val result = lookupState.result
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grounded_lookup_result_card")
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = result.queryTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${language.formatNumber(result.upcomingHolidays.size, useNativeNumerals)} ${labels.holidaysCountWord} · ${language.formatNumber(result.upcomingMuhurtas.size, useNativeNumerals)} ${labels.muhurtasCountWord} · ${language.formatNumber(result.sources.size, useNativeNumerals)} ${labels.sourcesCountWord}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = onDismissResult,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("grounded_lookup_dismiss_button")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close lookup results")
                                }
                            }

                            if (result.summary.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = result.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            if (result.upcomingHolidays.isNotEmpty()) {
                                Text(
                                    text = labels.verifiedHolidaysTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    result.upcomingHolidays.forEach { holiday ->
                                        GroundedHolidayItemRow(
                                            holiday = holiday,
                                            language = language,
                                            useNativeNumerals = useNativeNumerals,
                                            jumpLabel = labels.jumpToDateLabel,
                                            createCardLabel = labels.createCardLabel,
                                            onJumpToDateIso = onJumpToDateIso,
                                            onCreateGreetingCard = onCreateGreetingCard
                                        )
                                    }
                                }
                            }

                            if (result.upcomingMuhurtas.isNotEmpty()) {
                                if (result.upcomingHolidays.isNotEmpty()) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                                Text(
                                    text = labels.upcomingMuhurtasTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    result.upcomingMuhurtas.forEach { muhurta ->
                                        GroundedMuhurtaItemRow(
                                            muhurta = muhurta,
                                            language = language,
                                            useNativeNumerals = useNativeNumerals,
                                            jumpLabel = labels.jumpToDateLabel,
                                            onJumpToDateIso = onJumpToDateIso
                                        )
                                    }
                                }
                            }

                            if (result.searchQueries.isNotEmpty()) {
                                Text(
                                    text = "${labels.searchQueriesLabel}: ${result.searchQueries.joinToString(" · ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (result.sources.isNotEmpty()) {
                                GroundedSourceChipRow(
                                    heading = labels.verifiedSourcesLabel,
                                    sources = result.sources,
                                    onOpenSourceUrl = onOpenSourceUrl
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRegionPicker) {
        StatePickerDialog(
            selectedState = targetState,
            onSelectState = { picked ->
                hasUserOverriddenRegion = picked != selectedState
                lookupTargetStateCode = picked.code
                showRegionPicker = false
            },
            onDismiss = { showRegionPicker = false }
        )
    }
}

@Composable
private fun GroundedHolidayItemRow(
    holiday: GroundedUpcomingHoliday,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    jumpLabel: String,
    createCardLabel: String,
    onJumpToDateIso: (String) -> Unit,
    onCreateGreetingCard: ((GroundedUpcomingHoliday) -> Unit)?
) {
    val formattedDate = formatIsoDateLocalized(holiday.dateIso, language, useNativeNumerals)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = holiday.localizedName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (holiday.englishName != holiday.localizedName) {
                        Text(
                            text = holiday.englishName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = "${holiday.religionLabel} · ${holiday.regionLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            if (holiday.muhuratOrTithi.isNotBlank()) {
                Text(
                    text = holiday.muhuratOrTithi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { onJumpToDateIso(holiday.dateIso) },
                    label = { Text(jumpLabel, style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = "Jump to ${holiday.dateIso}",
                            modifier = Modifier.size(15.dp)
                        )
                    }
                )
                if (onCreateGreetingCard != null) {
                    AssistChip(
                        onClick = { onCreateGreetingCard(holiday) },
                        label = { Text(createCardLabel, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Palette,
                                contentDescription = createCardLabel,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GroundedMuhurtaItemRow(
    muhurta: GroundedUpcomingMuhurta,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    jumpLabel: String,
    onJumpToDateIso: (String) -> Unit
) {
    val formattedDate = formatIsoDateLocalized(muhurta.dateIso, language, useNativeNumerals)
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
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
                    text = muhurta.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = { onJumpToDateIso(muhurta.dateIso) },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = jumpLabel,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    label = { Text(formattedDate, style = MaterialTheme.typography.labelSmall) }
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = muhurta.istWindow,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            if (muhurta.tithiNakshatra.isNotBlank()) {
                Text(
                    text = muhurta.tithiNakshatra,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (muhurta.purpose.isNotBlank()) {
                Text(
                    text = muhurta.purpose,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroundedSourceChipRow(
    heading: String,
    sources: List<GroundingSource>,
    onOpenSourceUrl: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            sources.take(6).forEach { source ->
                AssistChip(
                    onClick = { onOpenSourceUrl(source.url) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    label = {
                        Text(
                            text = source.title.ifBlank { source.domain },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }
        }
    }
}

private fun formatIsoDateLocalized(
    dateIso: String,
    language: IndianLanguage,
    useNativeNumerals: Boolean
): String {
    val parts = dateIso.split("-")
    if (parts.size != 3) return dateIso
    val year = parts[0].toIntOrNull() ?: return dateIso
    val month = parts[1].toIntOrNull() ?: return dateIso
    val day = parts[2].toIntOrNull() ?: return dateIso
    return I18nFormatter.formatShortDate(
        year = year,
        monthOneBased = month,
        day = day,
        language = language,
        useNativeNumerals = useNativeNumerals
    )
}
