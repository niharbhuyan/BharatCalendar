package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalCalendarStrings

/**
 * Dropdown menu listing ALL 22 scheduled Indian languages + English (all 23 languages)
 * ordered with the active language at the top, followed by all remaining languages, plus
 * a quick button to open the full searchable Language Bottom Sheet.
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
    val allOrderedLanguages = remember(activeLanguage.code) {
        buildList {
            add(activeLanguage)
            IndianLanguageRegistry.allLanguages.forEach { lang ->
                if (lang.code != activeLanguage.code) add(lang)
            }
        }
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier
            .heightIn(max = 460.dp)
            .testTag("language_dropdown_menu")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = "${strings.switchLanguageLabel} (22 + English)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Instant dynamic UI update",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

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
                    text = { Text("Panjikas for All Languages") },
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
 * - Includes an anchored DropdownMenu trigger and a "Bottom Sheet (All 23)" button.
 */
@Composable
fun PersistentLanguageBottomBar(
    activeLanguage: IndianLanguage,
    onSelectLanguage: (String) -> Unit,
    onOpenLanguageBottomSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalCalendarStrings.current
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
                        text = "All 23",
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
 * between all 22 scheduled Indian languages and English, while dynamically updating
 * the application's UI strings and native numeral preferences in real time.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSwitcherBottomSheet(
    activeLanguage: IndianLanguage,
    useNativeNumerals: Boolean,
    onSelectLanguage: (String) -> Unit,
    onToggleNativeNumerals: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalCalendarStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filteredLanguages = remember(query) {
        val q = query.trim().lowercase()
        IndianLanguageRegistry.allLanguages.filter {
            q.isEmpty() ||
                it.englishName.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.scriptName.lowercase().contains(q) ||
                it.regionLabel.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                            text = "${strings.chooseLanguageTitle} (22 Indian Languages + English)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Active: ${activeLanguage.nativeName} (${activeLanguage.englishName}) · ${strings.appTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("bottom_sheet_close_button")
                ) {
                    Text(strings.cancel)
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text("Search 22 Indian languages + English by name, script, or state…") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("other_languages_search_input")
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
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
            }

            // Quick-switch strip for major Indian languages (Hindi, Tamil, Telugu, Bengali, Marathi, English, etc.)
            val majorQuickCodes = remember {
                listOf("hi", "ta", "te", "bn", "mr", "en", "gu", "kn", "ml", "pa", "or")
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Major Indian Languages (1-Tap Switch)",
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
                    .heightIn(max = 390.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredLanguages, key = { it.code }) { lang ->
                    val isSelected = lang.code == activeLanguage.code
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
                                    text = "${lang.scriptName} · ${lang.regionLabel}",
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
    onDismiss: () -> Unit
) {
    LanguageSwitcherBottomSheet(
        activeLanguage = activeLanguage,
        useNativeNumerals = useNativeNumerals,
        onSelectLanguage = onSelectLanguage,
        onToggleNativeNumerals = onToggleNativeNumerals,
        onDismiss = onDismiss
    )
}
