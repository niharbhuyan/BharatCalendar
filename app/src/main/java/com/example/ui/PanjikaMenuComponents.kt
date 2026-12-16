package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.panchang.RegionalAlmanacEdition
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalCalendarStrings

private val QUICK_PANJIKA_LANG_CODES = listOf("hi", "bn", "or", "mr", "ta", "te", "kn", "gu", "ml", "pa", "ur")

private enum class PanjikaTraditionFilter(val label: String) {
    ALL("All (23)"),
    SOLAR("Solar"),
    LUNAR("Lunar"),
    HIJRI_SIKH("Hijri / Sikh")
}

private sealed interface OverflowMenuPage {
    data object Main : OverflowMenuPage
    data object PanjikaLanguages : OverflowMenuPage
    data class PanjikaEditions(val languageCode: String) : OverflowMenuPage
}

/**
 * Top-bar Overflow Menu section featuring a dedicated nested Panjikas menu across all 23
 * respective Indian languages (+ English) plus quick access to Languages, Cloud Sync & Settings.
 */
@Composable
fun AppOverflowMenu(
    expanded: Boolean,
    activeLanguage: IndianLanguage,
    activeAlmanac: RegionalAlmanacEdition,
    selectedPanjikasByLanguage: Map<String, String>,
    isSignedIn: Boolean,
    ultraHd4kEnabled: Boolean = true,
    onDismiss: () -> Unit,
    onSelectPanjika: (languageCode: String, almanacId: String) -> Unit,
    onOpenAllLanguagesPanjikaDialog: () -> Unit,
    onOpenRegionalPanjikaHub: () -> Unit,
    onOpenOtherLanguages: () -> Unit,
    onSyncOrSignIn: () -> Unit,
    onDetectLocation: () -> Unit,
    onToggleUltraHd4k: (Boolean) -> Unit = {},
    onOpenChoghadiyaHora: () -> Unit = {},
    onOpenKundliMatching: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val strings = LocalCalendarStrings.current
    var menuPage by remember { mutableStateOf<OverflowMenuPage>(OverflowMenuPage.Main) }
    val allLanguageProfiles = remember {
        RegionalPanjikaCatalog.allProfilesOrdered(IndianLanguageRegistry.allLanguages)
    }

    LaunchedEffect(expanded) {
        if (!expanded) {
            menuPage = OverflowMenuPage.Main
        }
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("app_overflow_menu")
    ) {
        when (val page = menuPage) {
            is OverflowMenuPage.Main -> {
                DropdownMenuItem(
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = strings.navSettings,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Theme, alerts, cloud sync & preferences",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.navSettings,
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
                        onOpenSettings()
                    },
                    modifier = Modifier.testTag("menu_open_settings_option")
                )

                DropdownMenuItem(
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "Kundli Matching Calculator",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = "36-Guna Ashtakoota, 10-Porutham & Manglik",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Kundli Matching Calculator",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    },
                    onClick = {
                        onDismiss()
                        onOpenKundliMatching()
                    },
                    modifier = Modifier.testTag("menu_open_kundli_matching_option")
                )

                DropdownMenuItem(
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "Daily Chogadiya Calculator",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Day & night Shubh/Ashubh Muhurats & Hora",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Daily Chogadiya Calculator",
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
                        onOpenChoghadiyaHora()
                    },
                    modifier = Modifier.testTag("menu_open_choghadiya_calculator_option")
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                DropdownMenuItem(
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "Panjikas by Language (23)",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${activeLanguage.nativeName} · ${activeAlmanac.nativeName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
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
                    onClick = { menuPage = OverflowMenuPage.PanjikaLanguages },
                    modifier = Modifier.testTag("menu_section_panjikas_submenu")
                )

                DropdownMenuItem(
                    text = { Text("Search All Panjikas") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    },
                    onClick = {
                        onDismiss()
                        onOpenAllLanguagesPanjikaDialog()
                    },
                    modifier = Modifier.testTag("menu_overflow_panjikas_option")
                )

                DropdownMenuItem(
                    text = { Text("Open ${activeLanguage.nativeName} Panjika Hub") },
                    leadingIcon = {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    },
                    onClick = {
                        onDismiss()
                        onOpenRegionalPanjikaHub()
                    },
                    modifier = Modifier.testTag("menu_section_panjika_hub_option")
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                DropdownMenuItem(
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(strings.otherLanguagesOption)
                            Text(
                                text = "${activeLanguage.nativeName} (${activeLanguage.englishName})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Translate, contentDescription = null)
                    },
                    trailingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                    },
                    onClick = {
                        onDismiss()
                        onOpenOtherLanguages()
                    },
                    modifier = Modifier.testTag("menu_other_languages_option")
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            if (isSignedIn) "Sync Cloud Events & Reminders" else strings.signInWithGoogle
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudQueue,
                            contentDescription = null,
                            tint = if (isSignedIn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    onClick = {
                        onDismiss()
                        onSyncOrSignIn()
                    },
                    modifier = Modifier.testTag("menu_section_cloud_sync_option")
                )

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
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "4K Ultra-HD Mode",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (ultraHd4kEnabled) "Active · 3840px cards & 4K layout" else "Standard HD",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ultraHd4kEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.HighQuality,
                            contentDescription = "4K Ultra-HD Mode",
                            tint = if (ultraHd4kEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = if (ultraHd4kEnabled) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "4K Enabled",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    onClick = {
                        onToggleUltraHd4k(!ultraHd4kEnabled)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("menu_4k_mode_toggle")
                )
            }

            is OverflowMenuPage.PanjikaLanguages -> {
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = "Panjikas for All Languages",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Tap a language to choose its Panjika",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to menu",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    onClick = { menuPage = OverflowMenuPage.Main },
                    modifier = Modifier.testTag("menu_section_panjika_back_to_main")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    allLanguageProfiles.forEach { (lang, profile) ->
                        val isActiveLang = lang.code.equals(activeLanguage.code, ignoreCase = true)
                        val selectedAlmanac = RegionalPanjikaCatalog.resolveAlmanac(
                            lang.code,
                            selectedPanjikasByLanguage[lang.code.lowercase()]
                        )
                        DropdownMenuItem(
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "${lang.nativeName} · ${lang.englishName}",
                                        fontWeight = if (isActiveLang) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isActiveLang) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${selectedAlmanac.nativeName} (${profile.almanacs.size} Panjikas)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = { menuPage = OverflowMenuPage.PanjikaEditions(lang.code) },
                            modifier = Modifier.testTag("menu_section_lang_panjika_${lang.code}")
                        )
                    }
                }
            }

            is OverflowMenuPage.PanjikaEditions -> {
                val targetLang = IndianLanguageRegistry.byCode(page.languageCode)
                val targetProfile = RegionalPanjikaCatalog.forLanguage(targetLang.code)
                val currentEdition = RegionalPanjikaCatalog.resolveAlmanac(
                    targetLang.code,
                    selectedPanjikasByLanguage[targetLang.code.lowercase()]
                )

                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = "${targetLang.nativeName} · Panjikas",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${targetProfile.nativeEraName} · ${targetProfile.monthSystem}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "All languages",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    onClick = { menuPage = OverflowMenuPage.PanjikaLanguages },
                    modifier = Modifier.testTag("menu_section_panjika_back_to_langs")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    targetProfile.almanacs.forEach { edition ->
                        val isSelected = edition.id == currentEdition.id
                        val isActiveAndSelected = isSelected &&
                            targetLang.code.equals(activeLanguage.code, ignoreCase = true)
                        DropdownMenuItem(
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = edition.nativeName,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isActiveAndSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${edition.name} · ${edition.origin}",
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
                                        contentDescription = "Selected Panjika",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                onSelectPanjika(targetLang.code, edition.id)
                                onDismiss()
                            },
                            modifier = Modifier.testTag("menu_section_edition_${targetLang.code}_${edition.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PanjikaSwitcherDropdownMenu(
    expanded: Boolean,
    activeLanguage: IndianLanguage,
    activeAlmanac: RegionalAlmanacEdition,
    selectedPanjikasByLanguage: Map<String, String>,
    onDismiss: () -> Unit,
    onSelectPanjika: (languageCode: String, almanacId: String) -> Unit,
    onOpenAllLanguagesPanjikaMenu: () -> Unit,
    onOpenRegionalPanjikaHub: () -> Unit
) {
    val activeProfile = remember(activeLanguage.code) {
        RegionalPanjikaCatalog.forLanguage(activeLanguage.code)
    }
    val quickOtherLanguages = remember(activeLanguage.code) {
        QUICK_PANJIKA_LANG_CODES
            .filterNot { it.equals(activeLanguage.code, ignoreCase = true) }
            .take(6)
            .map { IndianLanguageRegistry.byCode(it) }
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("panjika_dropdown_menu")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = "${activeLanguage.nativeName} · Panjikas (${activeProfile.almanacs.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = activeProfile.nativeEraName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        activeProfile.almanacs.forEach { edition ->
            val isSelected = edition.id == activeAlmanac.id || edition.name == activeAlmanac.name
            DropdownMenuItem(
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = edition.nativeName,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${edition.name} · ${edition.origin}",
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
                            contentDescription = "Active Panjika",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else null,
                onClick = {
                    onSelectPanjika(activeLanguage.code, edition.id)
                    onDismiss()
                },
                modifier = Modifier.testTag("panjika_menu_edition_${activeLanguage.code}_${edition.id}")
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        Text(
            text = "Switch Language + Panjika",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        quickOtherLanguages.forEach { lang ->
            val langAlmanac = RegionalPanjikaCatalog.resolveAlmanac(
                lang.code,
                selectedPanjikasByLanguage[lang.code.lowercase()]
            )
            DropdownMenuItem(
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "${lang.nativeName} · ${langAlmanac.nativeName}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${lang.englishName} · ${langAlmanac.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                onClick = {
                    onSelectPanjika(lang.code, langAlmanac.id)
                    onDismiss()
                },
                modifier = Modifier.testTag("panjika_menu_quick_${lang.code}")
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        DropdownMenuItem(
            text = {
                Text(
                    text = "All 23 Languages' Panjikas",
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
                onOpenAllLanguagesPanjikaMenu()
            },
            modifier = Modifier.testTag("menu_all_languages_panjika_option")
        )

        DropdownMenuItem(
            text = { Text("Open ${activeLanguage.nativeName} Panjika Hub") },
            leadingIcon = {
                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null)
            },
            onClick = {
                onDismiss()
                onOpenRegionalPanjikaHub()
            },
            modifier = Modifier.testTag("menu_open_panjika_hub_option")
        )
    }
}

@Composable
fun AllLanguagesPanjikaDialog(
    activeLanguage: IndianLanguage,
    selectedPanjikasByLanguage: Map<String, String>,
    onSelectPanjika: (languageCode: String, almanacId: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalCalendarStrings.current
    var query by remember { mutableStateOf("") }
    var traditionFilter by remember { mutableStateOf(PanjikaTraditionFilter.ALL) }

    val matchingEntries = remember(query, traditionFilter) {
        val base = RegionalPanjikaCatalog.searchProfiles(
            query = query,
            languages = IndianLanguageRegistry.allLanguages
        )
        when (traditionFilter) {
            PanjikaTraditionFilter.ALL -> base
            PanjikaTraditionFilter.SOLAR -> base.filter { (_, profile) ->
                val ms = profile.monthSystem.lowercase()
                "solar" in ms || "sankranti" in ms || "संक्रांति" in ms || "সংক্রান্তি" in ms || "ରାശി" in ms || "രാശി" in ms || "சூரிய" in ms
            }
            PanjikaTraditionFilter.LUNAR -> base.filter { (_, profile) ->
                val ms = profile.monthSystem.lowercase()
                "amanta" in ms || "purnimanta" in ms || "lunar" in ms || "drik" in ms
            }
            PanjikaTraditionFilter.HIJRI_SIKH -> base.filter { (lang, profile) ->
                val ms = profile.monthSystem.lowercase()
                lang.code in setOf("ur", "pa", "ks", "sd") || "hijri" in ms || "nanakshahi" in profile.eraName.lowercase()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Panjikas for All Languages",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "22 Scheduled Indian Languages + English",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("Search language, Panjika, city, or Samvat…") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("panjika_menu_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PanjikaTraditionFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = traditionFilter == filter,
                            onClick = { traditionFilter = filter },
                            label = { Text(filter.label, maxLines = 1) },
                            modifier = Modifier.testTag("panjika_filter_${filter.name.lowercase()}")
                        )
                    }
                }

                if (matchingEntries.isEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "No matching Panjikas found. Clear search or choose All (23).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(matchingEntries, key = { (lang, _) -> lang.code }) { (lang, profile) ->
                            val isActiveLang = lang.code.equals(activeLanguage.code, ignoreCase = true)
                            val activeAlmanac = RegionalPanjikaCatalog.resolveAlmanac(
                                lang.code,
                                selectedPanjikasByLanguage[lang.code.lowercase()]
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isActiveLang) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(
                                    width = if (isActiveLang) 1.5.dp else 1.dp,
                                    color = if (isActiveLang) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("panjika_lang_group_${lang.code}")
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = lang.nativeName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = lang.englishName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = "${profile.nativeEraName} · ${profile.monthSystem}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (isActiveLang) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "Active",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        profile.almanacs.forEach { edition ->
                                            val isEditionSelected = edition.id == activeAlmanac.id
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isActiveLang && isEditionSelected) {
                                                    MaterialTheme.colorScheme.secondaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.surface
                                                },
                                                border = BorderStroke(
                                                    width = if (isEditionSelected) 1.dp else 0.75.dp,
                                                    color = if (isEditionSelected) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                                    }
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        onSelectPanjika(lang.code, edition.id)
                                                        onDismiss()
                                                    }
                                                    .testTag("all_panjika_item_${lang.code}_${edition.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = edition.nativeName,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = if (isEditionSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = "${edition.name} · ${edition.origin}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = edition.calculationTradition,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(Modifier.width(8.dp))
                                                    if (isActiveLang && isEditionSelected) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.CheckCircle,
                                                            contentDescription = "Selected Panjika",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    } else if (isEditionSelected) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.AutoAwesome,
                                                            contentDescription = "Default Panjika for ${lang.englishName}",
                                                            tint = MaterialTheme.colorScheme.secondary,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_all_panjikas_dialog_button")
            ) {
                Text(strings.cancel)
            }
        }
    )
}
