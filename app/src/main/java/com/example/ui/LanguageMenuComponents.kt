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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.localization.DynamicStringCatalog
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalCalendarStrings
import com.example.localization.LocalDynamicAppStrings
import com.example.localization.LocalI18nState
import java.util.Calendar

private enum class LanguageSheetFilter {
    ALL_23,
    FEATURED,
    SCHEDULED_EXTRA,
    RTL_SCRIPTS
}

internal fun filterSupportedLanguages(
    query: String,
    activeLanguage: IndianLanguage
): List<IndianLanguage> {
    val trimmed = query.trim().lowercase()
    val matched = if (trimmed.isEmpty()) {
        IndianLanguageRegistry.allLanguages
    } else {
        IndianLanguageRegistry.allLanguages.filter { lang ->
            lang.englishName.lowercase().contains(trimmed) ||
                lang.nativeName.lowercase().contains(trimmed) ||
                lang.scriptName.lowercase().contains(trimmed) ||
                lang.regionLabel.lowercase().contains(trimmed) ||
                lang.code.lowercase().contains(trimmed)
        }
    }
    return buildList {
        val activeMatch = matched.firstOrNull { it.code.equals(activeLanguage.code, ignoreCase = true) }
        if (activeMatch != null) add(activeMatch)
        matched.forEach { lang ->
            if (!lang.code.equals(activeLanguage.code, ignoreCase = true)) add(lang)
        }
    }
}

/**
 * Dropdown menu listing ALL 22 scheduled Indian languages + English (all 23 languages)
 * ordered with the active language at the top, with an inline live search box so users
 * can instantly filter and switch languages directly in the main UI.
 */
@Composable
fun LanguageSwitcherDropdownMenu(
    expanded: Boolean,
    activeLanguage: IndianLanguage,
    onDismiss: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenOtherLanguages: () -> Unit,
    showOverflowActions: Boolean = false,
    onOpenPanjikasMenu: (() -> Unit)? = null,
    onDetectLocation: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val strings = LocalCalendarStrings.current
    val dynamicStrings = LocalDynamicAppStrings.current
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(expanded) {
        if (!expanded) {
            searchQuery = ""
        }
    }

    val allOrderedLanguages = remember(activeLanguage.code, searchQuery) {
        filterSupportedLanguages(searchQuery, activeLanguage)
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier
            .widthIn(min = 290.dp, max = 340.dp)
            .heightIn(max = 520.dp)
            .testTag("language_dropdown_menu")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${strings.switchLanguageLabel} (${dynamicStrings.all23BadgeLabel})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = dynamicStrings.instantDynamicUpdateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "${allOrderedLanguages.size}/${IndianLanguageRegistry.allLanguages.size}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // Inline live search across all 22 official Indian languages + English
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = dynamicStrings.searchLanguagesPlaceholder,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.cancel,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                null
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .testTag("language_dropdown_search_input")
        )

        DropdownMenuItem(
            text = {
                Text(
                    text = strings.otherLanguagesOption,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            onClick = {
                onDismiss()
                onOpenOtherLanguages()
            },
            modifier = Modifier.testTag("menu_other_languages_option")
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        if (allOrderedLanguages.isEmpty()) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = "No matching language found",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                onClick = { searchQuery = "" },
                modifier = Modifier.testTag("language_dropdown_empty_state")
            )
        }

        allOrderedLanguages.forEach { lang ->
            val isSelected = lang.code == activeLanguage.code
            DropdownMenuItem(
                text = {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = lang.nativeName,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = lang.englishName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (lang.isRtl) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "RTL",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${lang.scriptName} · ${lang.regionLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                trailingIcon = if (isSelected) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else null,
                onClick = {
                    onSelectLanguage(lang.code)
                    onDismiss()
                },
                modifier = Modifier.testTag("menu_lang_${lang.code}")
            )
        }

        if (showOverflowActions) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            if (onOpenPanjikasMenu != null) {
                DropdownMenuItem(
                    text = { Text(dynamicStrings.allLanguagesPanjikasTitle) },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null)
                    },
                    trailingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                    },
                    onClick = {
                        onDismiss()
                        onOpenPanjikasMenu()
                    },
                    modifier = Modifier.testTag("menu_overflow_panjikas_option")
                )
            }
            DropdownMenuItem(
                text = { Text(strings.detectLocation) },
                leadingIcon = {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null)
                },
                onClick = {
                    onDismiss()
                    onDetectLocation()
                },
                modifier = Modifier.testTag("menu_detect_location_option")
            )
            DropdownMenuItem(
                text = { Text(strings.navSettings) },
                leadingIcon = {
                    Icon(Icons.Rounded.Settings, contentDescription = null)
                },
                onClick = {
                    onDismiss()
                    onOpenSettings()
                },
                modifier = Modifier.testTag("menu_open_settings_option")
            )
        }
    }
}

/**
 * Persistent bottom language bar visible across all screens in the app shell:
 * - Provides a horizontally scrollable strip of all 22 Indian languages + English for 1-tap
 *   instant switching that updates UI strings dynamically without leaving the current screen.
 * - Includes an anchored DropdownMenu trigger and an "All 23" Bottom Sheet button.
 */
@Composable
fun PersistentLanguageBottomBar(
    activeLanguage: IndianLanguage,
    onSelectLanguage: (String) -> Unit,
    onOpenLanguageBottomSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalCalendarStrings.current
    val dynamicStrings = LocalDynamicAppStrings.current
    var showDropdown by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 4.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("persistent_language_bottom_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Anchored 23-language dropdown trigger
            Box {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { showDropdown = true }
                        .testTag("persistent_language_dropdown_trigger")
                ) {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = strings.switchLanguageLabel,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${activeLanguage.nativeName} (${activeLanguage.englishName})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                LanguageSwitcherDropdownMenu(
                    expanded = showDropdown,
                    activeLanguage = activeLanguage,
                    onDismiss = { showDropdown = false },
                    onSelectLanguage = onSelectLanguage,
                    onOpenOtherLanguages = onOpenLanguageBottomSheet
                )
            }

            // Horizontal 1-tap chips for all 22 Indian languages + English
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IndianLanguageRegistry.allLanguages.forEach { lang ->
                    val selected = lang.code == activeLanguage.code
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLanguage(lang.code) },
                        label = {
                            Text(
                                text = "${lang.nativeName} · ${lang.englishName}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("persistent_bar_lang_${lang.code}")
                    )
                }
            }

            // Persistent Bottom Sheet trigger button
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable { onOpenLanguageBottomSheet() }
                    .testTag("persistent_language_sheet_trigger")
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ExpandLess,
                        contentDescription = strings.otherLanguagesOption,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = dynamicStrings.allScheduledFilterLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Interactive Material 3 ModalBottomSheet allowing users to search, filter, and switch
 * between all 22 Constitutional Scheduled Indian languages and English, while previewing
 * live dynamic string translations, native script numerals, and RTL/LTR layout changes.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LanguageSwitcherBottomSheet(
    activeLanguage: IndianLanguage,
    useNativeNumerals: Boolean,
    onSelectLanguage: (String) -> Unit,
    onToggleNativeNumerals: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    followSystemLanguage: Boolean = false,
    onToggleFollowSystemLanguage: ((Boolean) -> Unit)? = null
) {
    val strings = LocalCalendarStrings.current
    val dynamicStrings = LocalDynamicAppStrings.current
    val i18nState = LocalI18nState.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(LanguageSheetFilter.ALL_23) }

    val todayCal = remember { Calendar.getInstance() }
    val liveFormattedDate = remember(i18nState) {
        i18nState.formatFullDate(
            year = todayCal.get(Calendar.YEAR),
            monthOneBased = todayCal.get(Calendar.MONTH) + 1,
            day = todayCal.get(Calendar.DAY_OF_MONTH),
            weekdayIndexZeroSun = todayCal.get(Calendar.DAY_OF_WEEK) - 1
        )
    }

    val filteredLanguages = remember(query, activeFilter) {
        val base = when (activeFilter) {
            LanguageSheetFilter.ALL_23 -> IndianLanguageRegistry.allLanguages
            LanguageSheetFilter.FEATURED -> IndianLanguageRegistry.allLanguages.filter { it.isCoreFeatured }
            LanguageSheetFilter.SCHEDULED_EXTRA -> IndianLanguageRegistry.allLanguages.filter { !it.isCoreFeatured }
            LanguageSheetFilter.RTL_SCRIPTS -> IndianLanguageRegistry.allLanguages.filter { it.isRtl }
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            base
        } else {
            IndianLanguageRegistry.allLanguages.filter {
                it.englishName.lowercase().contains(q) ||
                    it.nativeName.lowercase().contains(q) ||
                    it.scriptName.lowercase().contains(q) ||
                    it.regionLabel.lowercase().contains(q) ||
                    it.code.lowercase().contains(q)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("language_switcher_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "${strings.chooseLanguageTitle} (${dynamicStrings.all23BadgeLabel})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${activeLanguage.nativeName} (${activeLanguage.englishName}) · ${i18nState.bcp47Tag} · ${if (i18nState.isRtl) "RTL" else "LTR"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("bottom_sheet_close_button")
                ) {
                    Text(strings.cancel)
                }
            }

            // Live Dynamic String Translation Preview Card
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("language_switcher_live_preview")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dynamicStrings.liveTranslationPreviewTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = activeLanguage.scriptName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${strings.appTitle} · $liveFormattedDate",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${strings.navCalendar} · ${strings.navFestivals} · ${strings.navPanjika} · ${strings.panchangTitle} (${strings.tithiLabel}, ${strings.nakshatraLabel})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Search input across all 22 official Indian languages + English
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
                        }
                    }
                } else null,
                placeholder = { Text(dynamicStrings.searchLanguagesPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("other_languages_search_input")
            )

            // Native numerals & optional system locale switches
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.nativeNumeralsLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${activeLanguage.nativeName}: ${activeLanguage.formatNumber(2026, useNativeNumerals)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Switch(
                            checked = useNativeNumerals,
                            onCheckedChange = onToggleNativeNumerals,
                            modifier = Modifier.testTag("other_languages_numerals_switch")
                        )
                    }
                    if (onToggleFollowSystemLanguage != null) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 6.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        val detectedLang = remember(i18nState.detectedSystemLanguageCode) {
                            IndianLanguageRegistry.byCode(i18nState.detectedSystemLanguageCode)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.followSystemLanguageLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${dynamicStrings.detectedSystemLocaleLabel}: ${detectedLang.nativeName} (${detectedLang.englishName})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = followSystemLanguage,
                                onCheckedChange = onToggleFollowSystemLanguage,
                                modifier = Modifier.testTag("sheet_follow_system_language_switch")
                            )
                        }
                    }
                }
            }

            // Filter Chips for All 23 / Featured 14 / Scheduled 9 / RTL
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeFilter == LanguageSheetFilter.ALL_23,
                    onClick = { activeFilter = LanguageSheetFilter.ALL_23 },
                    label = { Text(dynamicStrings.allScheduledFilterLabel) },
                    modifier = Modifier.testTag("lang_filter_all")
                )
                FilterChip(
                    selected = activeFilter == LanguageSheetFilter.FEATURED,
                    onClick = { activeFilter = LanguageSheetFilter.FEATURED },
                    label = { Text(dynamicStrings.featuredFilterLabel) },
                    modifier = Modifier.testTag("lang_filter_featured")
                )
                FilterChip(
                    selected = activeFilter == LanguageSheetFilter.SCHEDULED_EXTRA,
                    onClick = { activeFilter = LanguageSheetFilter.SCHEDULED_EXTRA },
                    label = { Text(dynamicStrings.scheduledOtherFilterLabel) },
                    modifier = Modifier.testTag("lang_filter_scheduled")
                )
                FilterChip(
                    selected = activeFilter == LanguageSheetFilter.RTL_SCRIPTS,
                    onClick = { activeFilter = LanguageSheetFilter.RTL_SCRIPTS },
                    label = { Text(dynamicStrings.rtlLanguagesFilterLabel) },
                    modifier = Modifier.testTag("lang_filter_rtl")
                )
            }

            // Quick-switch strip for major Indian languages
            val majorQuickCodes = remember {
                listOf("hi", "ta", "te", "bn", "mr", "en", "gu", "kn", "ml", "pa", "or", "ur")
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = dynamicStrings.majorLanguagesHeader,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    majorQuickCodes.forEach { code ->
                        val lang = IndianLanguageRegistry.byCode(code)
                        val isSelected = lang.code == activeLanguage.code
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectLanguage(lang.code) },
                            label = {
                                Text(
                                    text = "${lang.nativeName} · ${lang.englishName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.testTag("sheet_quick_lang_${lang.code}")
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredLanguages, key = { it.code }) { lang ->
                    val isSelected = lang.code == activeLanguage.code
                    val langDynamicSample = remember(lang.code) {
                        DynamicStringCatalog.forLanguage(lang.code)
                    }
                    Surface(
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectLanguage(lang.code)
                            }
                            .testTag("dialog_lang_${lang.code}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = lang.nativeName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    Text(
                                        text = lang.englishName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = lang.code.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                    if (lang.isRtl) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "RTL",
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${lang.scriptName} · ${lang.regionLabel} · ${langDynamicSample.traditionsWord}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected language",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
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
fun AllLanguagesPickerDialog(
    activeLanguage: IndianLanguage,
    useNativeNumerals: Boolean,
    onSelectLanguage: (String) -> Unit,
    onToggleNativeNumerals: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    followSystemLanguage: Boolean = false,
    onToggleFollowSystemLanguage: ((Boolean) -> Unit)? = null
) {
    LanguageSwitcherBottomSheet(
        activeLanguage = activeLanguage,
        useNativeNumerals = useNativeNumerals,
        onSelectLanguage = onSelectLanguage,
        onToggleNativeNumerals = onToggleNativeNumerals,
        onDismiss = onDismiss,
        followSystemLanguage = followSystemLanguage,
        onToggleFollowSystemLanguage = onToggleFollowSystemLanguage
    )
}
