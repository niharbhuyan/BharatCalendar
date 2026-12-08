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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.AppAutoSyncState
import com.example.data.panchang.MuhuratCalculationResult
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.MuhuratTimePreference
import com.example.data.panchang.PanchangLocationPreset
import com.example.data.panchang.PanjikaComparisonMode
import com.example.data.panchang.PanjikaComparisonReport
import com.example.data.panchang.RegionalAlmanacEdition
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.data.panchang.RegionalPanjikaProfile
import com.example.data.panchang.ShubhMuhurtaCalculatorEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalCalendarStrings
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.viewmodel.MuhuratCalculatorConfig

private enum class PanjikaScreenTraditionFilter(val label: String) {
    ALL("All (23)"),
    SOLAR("Solar"),
    LUNAR("Lunar"),
    HIJRI_SIKH("Hijri / Sikh")
}

@Composable
fun PanjikaScreen(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    panchang: PanchangInfo,
    regionalProfile: RegionalPanjikaProfile,
    activeAlmanac: RegionalAlmanacEdition,
    selectedPanjikasByLanguage: Map<String, String>,
    appAutoSyncState: AppAutoSyncState,
    panjikaComparisonMode: PanjikaComparisonMode,
    panjikaComparisonReport: PanjikaComparisonReport,
    onSelectPanjikaComparisonMode: (PanjikaComparisonMode) -> Unit,
    onSyncDailyPanjikaNow: () -> Unit,
    onSearchLanguagePanjikaLive: () -> Unit,
    onSelectPanjika: (languageCode: String, almanacId: String) -> Unit,
    onOpenAllLanguagesPanjikas: () -> Unit,
    onOpenOdiaCalendars: () -> Unit,
    onJumpToDateIso: (String) -> Unit,
    currentDatePanchang: PanchangInfo = panchang,
    selectedState: IndianState = IndianState.ALL_INDIA,
    useLiveMomentMode: Boolean = false,
    onToggleLiveMomentMode: (Boolean) -> Unit = {},
    onRequestLocationDetect: () -> Unit = {},
    onSelectLocationPreset: (PanchangLocationPreset) -> Unit = {},
    onSetCustomLocation: (Double, Double, String, IndianState) -> Unit = { _, _, _, _ -> },
    muhuratConfig: MuhuratCalculatorConfig = MuhuratCalculatorConfig(),
    calculatedMuhurats: List<MuhuratCalculationResult> = emptyList(),
    userRashi: VedicRashi = VedicRashi.MESHA,
    userNakshatraIndex: Int = 0,
    onSelectMuhuratCeremony: (MuhuratCeremony) -> Unit = {},
    onShiftMuhuratStartDateDays: (Int) -> Unit = {},
    onResetMuhuratStartDateToday: () -> Unit = {},
    onSelectMuhuratScanDays: (Int) -> Unit = {},
    onSelectMuhuratTimePreference: (MuhuratTimePreference) -> Unit = {},
    onToggleMuhuratPersonalMatch: (Boolean) -> Unit = {},
    onUpdateKundaliProfile: (Int, Int) -> Unit = { _, _ -> },
    onSaveMuhuratReminder: (MuhuratCalculationResult) -> Unit = {},
    onAskAboutMuhurat: (String) -> Unit = {}
) {
    val strings = LocalCalendarStrings.current
    val ultraHd = LocalUltraHd4kConfig.current
    val maxContentWidth = ultraHd.maxContentWidth

    var searchQuery by remember { mutableStateOf("") }
    var traditionFilter by remember { mutableStateOf(PanjikaScreenTraditionFilter.ALL) }
    var showPanjikaLocationDialog by remember { mutableStateOf(false) }

    val matchingEntries = remember(searchQuery, traditionFilter) {
        val base = RegionalPanjikaCatalog.searchProfiles(
            query = searchQuery,
            languages = IndianLanguageRegistry.allLanguages
        )
        when (traditionFilter) {
            PanjikaScreenTraditionFilter.ALL -> base
            PanjikaScreenTraditionFilter.SOLAR -> base.filter { (_, profile) ->
                val ms = profile.monthSystem.lowercase()
                "solar" in ms || "sankranti" in ms || "संक्रांति" in ms || "সংক্রান্তি" in ms ||
                    "ରାശി" in ms || "രാശി" in ms || "சூரிய" in ms
            }
            PanjikaScreenTraditionFilter.LUNAR -> base.filter { (_, profile) ->
                val ms = profile.monthSystem.lowercase()
                "amanta" in ms || "purnimanta" in ms || "lunar" in ms || "drik" in ms
            }
            PanjikaScreenTraditionFilter.HIJRI_SIKH -> base.filter { (lang, profile) ->
                val ms = profile.monthSystem.lowercase()
                lang.code in setOf("ur", "pa", "ks", "sd") ||
                    "hijri" in ms || "nanakshahi" in profile.eraName.lowercase()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("panjika_screen_root"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = maxContentWidth),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "regional_panjika_hub") {
                RegionalPanjikaHubCard(
                    language = language,
                    useNativeNumerals = useNativeNumerals,
                    displayedYear = displayedYear,
                    profile = regionalProfile,
                    autoSyncState = appAutoSyncState,
                    onSyncDailyNow = onSyncDailyPanjikaNow,
                    onSearchLivePanjika = onSearchLanguagePanjikaLive,
                    onJumpToDateIso = onJumpToDateIso,
                    activeAlmanac = activeAlmanac,
                    onSelectAlmanac = { edition ->
                        onSelectPanjika(language.code, edition.id)
                    },
                    onOpenAllLanguagesPanjikas = onOpenAllLanguagesPanjikas
                )
            }

            item(key = "today_panchang_overview") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("panjika_today_panchang_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(
                                    imageVector = Icons.Rounded.WbSunny,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "${strings.panchangTitle} · ${currentDatePanchang.dateIso} (Today)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${currentDatePanchang.hinduMasaName} · ${currentDatePanchang.pakshaName} · ${currentDatePanchang.locationLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = { onJumpToDateIso(currentDatePanchang.dateIso) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("panjika_open_calendar_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(strings.navCalendar, maxLines = 1)
                            }
                        }

                        // Location & Anchor Mode row inside PanjikaScreen
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPanjikaLocationDialog = true }
                                .testTag("panjika_location_strip")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (currentDatePanchang.isGpsLocation) {
                                            Icons.Rounded.MyLocation
                                        } else {
                                            Icons.Rounded.LocationOn
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${currentDatePanchang.locationLabel} (${currentDatePanchang.coordinatesLabel})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Sunrise ${currentDatePanchang.sunriseTime} · Sunset ${currentDatePanchang.sunsetTime} · ${
                                                if (useLiveMomentMode) "Live IST Anchor" else "Udaya Sunrise Anchor"
                                            }",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                FilledTonalButton(
                                    onClick = { showPanjikaLocationDialog = true },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("panjika_change_city_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EditLocationAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Change City", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        DailyPanchangLimbGrid(
                            panchang = currentDatePanchang,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            tithiLabel = strings.tithiLabel,
                            nakshatraLabel = strings.nakshatraLabel,
                            yogaLabel = strings.yogaLabel,
                            karanaLabel = strings.karanaLabel
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PanjikaMetricTile(
                                label = "Abhijit Muhurat",
                                value = currentDatePanchang.abhijitMuhurat,
                                modifier = Modifier.weight(1f)
                            )
                            PanjikaMetricTile(
                                label = strings.rahuKaalLabel,
                                value = currentDatePanchang.rahuKaal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item(key = "shubh_muhurta_calculator") {
                val effectiveMuhurats = remember(
                    calculatedMuhurats,
                    muhuratConfig,
                    language.code,
                    selectedState,
                    currentDatePanchang.latitude,
                    currentDatePanchang.longitude,
                    activeAlmanac.id,
                    userRashi,
                    userNakshatraIndex
                ) {
                    if (calculatedMuhurats.isNotEmpty()) {
                        calculatedMuhurats
                    } else {
                        ShubhMuhurtaCalculatorEngine.calculateMuhurats(
                            startYear = muhuratConfig.startDate.year,
                            startMonth = muhuratConfig.startDate.month,
                            startDay = muhuratConfig.startDate.day,
                            ceremony = muhuratConfig.ceremony,
                            language = language,
                            state = selectedState,
                            latitude = currentDatePanchang.latitude,
                            longitude = currentDatePanchang.longitude,
                            locationLabel = currentDatePanchang.locationLabel,
                            almanacName = activeAlmanac.nativeName,
                            daysToScan = muhuratConfig.daysToScan,
                            timePreference = muhuratConfig.timePreference,
                            includePersonalMatch = muhuratConfig.includePersonalMatch,
                            userRashi = userRashi,
                            userNakshatraIndex = userNakshatraIndex
                        )
                    }
                }
                ShubhMuhurtaCalculatorCard(
                    config = muhuratConfig,
                    results = effectiveMuhurats,
                    language = language,
                    locationLabel = currentDatePanchang.locationLabel,
                    coordinatesLabel = currentDatePanchang.coordinatesLabel,
                    almanacName = activeAlmanac.nativeName,
                    userRashi = userRashi,
                    userNakshatraIndex = userNakshatraIndex,
                    onSelectCeremony = onSelectMuhuratCeremony,
                    onShiftStartDateDays = onShiftMuhuratStartDateDays,
                    onResetStartDateToday = onResetMuhuratStartDateToday,
                    onSelectScanDays = onSelectMuhuratScanDays,
                    onSelectTimePreference = onSelectMuhuratTimePreference,
                    onTogglePersonalMatch = onToggleMuhuratPersonalMatch,
                    onUpdateKundaliProfile = onUpdateKundaliProfile,
                    onJumpToDateIso = onJumpToDateIso,
                    onSaveMuhuratReminder = onSaveMuhuratReminder,
                    onAskAboutMuhurat = onAskAboutMuhurat
                )
            }

            item(key = "panjika_comparison_card") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("panjika_screen_comparison_card")
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        PanjikaComparisonSection(
                            mode = panjikaComparisonMode,
                            report = panjikaComparisonReport,
                            onSelectMode = onSelectPanjikaComparisonMode
                        )
                    }
                }
            }

            item(key = "odia_panjika_shortcut") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenOdiaCalendars() }
                        .testTag("panjika_open_odia_calendars_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Odia Wall-Sheet Panjikas (ଓଡ଼ିଆ ପାଞ୍ଜି)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Kohinoor, Radharaman, Biraja, Bhagyadeepa & Khadiratna",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open Odia Panjikas",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            item(key = "all_languages_panjikas_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                text = "All 23 Languages' Panjikas",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap any regional Panjika edition to switch language & almanac",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        placeholder = { Text("Search language, Panjika, city, or Samvat…") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("panjika_screen_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PanjikaScreenTraditionFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = traditionFilter == filter,
                                onClick = { traditionFilter = filter },
                                label = { Text(filter.label, maxLines = 1) },
                                modifier = Modifier.testTag("panjika_screen_filter_${filter.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (matchingEntries.isEmpty()) {
                item(key = "panjika_empty_search") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "No matching Panjikas found. Clear search or select All (23).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(matchingEntries, key = { (lang, _) -> "panjika_tab_${lang.code}" }) { (lang, profile) ->
                    val isActiveLang = lang.code.equals(language.code, ignoreCase = true)
                    val selectedEdition = RegionalPanjikaCatalog.resolveAlmanac(
                        lang.code,
                        selectedPanjikasByLanguage[lang.code.lowercase()]
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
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
                            .testTag("panjika_screen_lang_${lang.code}")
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = lang.nativeName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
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
                                    val isEditionSelected = edition.id == selectedEdition.id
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
                                            .clickable { onSelectPanjika(lang.code, edition.id) }
                                            .testTag("panjika_screen_edition_${lang.code}_${edition.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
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

        if (showPanjikaLocationDialog) {
            PanchangLocationPickerDialog(
                currentLocationLabel = currentDatePanchang.locationLabel,
                currentCoordinatesLabel = currentDatePanchang.coordinatesLabel,
                selectedState = selectedState,
                onDismiss = { showPanjikaLocationDialog = false },
                onDetectGpsLocation = {
                    showPanjikaLocationDialog = false
                    onRequestLocationDetect()
                },
                onSelectPreset = { preset ->
                    showPanjikaLocationDialog = false
                    onSelectLocationPreset(preset)
                },
                onApplyCustomCoordinates = { lat, lon, label, state ->
                    showPanjikaLocationDialog = false
                    onSetCustomLocation(lat, lon, label, state)
                }
            )
        }
    }
}

@Composable
private fun PanjikaMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
