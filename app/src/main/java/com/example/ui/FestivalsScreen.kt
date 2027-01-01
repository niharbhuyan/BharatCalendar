package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.FestivalLookupScope
import com.example.data.ai.GreetingCardFestival
import com.example.data.ai.GroundedUpcomingHoliday
import com.example.data.ai.GroundingSource
import com.example.data.holidays.CommunityAuspiciousDate
import com.example.data.holidays.CommunityAuspiciousDatesCatalog
import com.example.data.holidays.CommunityCalendarBundle
import com.example.data.holidays.CommunityCalendarFetchState
import com.example.data.holidays.CulturalSignificance
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayLocalizationCatalog
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.HolidayVisibilityPreferences
import com.example.data.holidays.IndianCalendarSystem
import com.example.data.holidays.IndianCalendarSystemMapper
import com.example.data.holidays.IndianCommunity
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.PilgrimageYatraCatalog
import com.example.data.holidays.PilgrimageYatraGuide
import com.example.data.holidays.ResolvedYatraGuide
import com.example.data.holidays.StateHolidayFetchState
import com.example.data.holidays.VisibilityPreset
import com.example.data.holidays.YatraRegion
import com.example.data.holidays.calendarSystem
import com.example.data.holidays.mappedIndianLanguages
import com.example.data.odia.OdiaAutoUpdateState
import com.example.data.odia.OdiaFestivalCategory
import com.example.data.odia.OdiaFestivalRecord
import com.example.data.odia.OdiaPanjikaEdition
import com.example.data.odia.OdiaYearMetadata
import com.example.data.panchang.AppAutoSyncState
import com.example.data.panchang.FestivalRitualGuide
import com.example.data.panchang.PanchangSuiteEngine
import com.example.data.panchang.RegionalAlmanacEdition
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.data.panchang.RegionalPanjikaProfile
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.localization.LocalDynamicAppStrings
import com.example.localization.LocalRegionalCalendarLabels
import com.example.ui.theme.HarvestGreen
import com.example.ui.theme.HeritageIndigo
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.ui.theme.NationalHolidayGold
import com.example.ui.theme.RegionalHolidayTeal
import com.example.viewmodel.CalendarDate
import com.example.viewmodel.GroundedFestivalUiState
import com.example.viewmodel.GroundedLookupUiState
import com.example.viewmodel.LocationUiState

private enum class FestivalsWorkspaceMode(val label: String) {
    FEED("Holidays"),
    COMMUNITY_STATE("Community & Filters"),
    AI_LOOKUP("AI Verifier"),
    YATRA_PANJIKA("Panjika & Yatra"),
    ALL("All Tools")
}

@Composable
fun FestivalsScreen(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    selectedState: IndianState,
    significanceFilter: CulturalSignificance?,
    searchQuery: String,
    holidays: List<HolidayRecord>,
    locationUiState: LocationUiState,
    showOdiaCalendars: Boolean,
    odiaAutoUpdateState: OdiaAutoUpdateState,
    odiaEditionFilter: OdiaPanjikaEdition?,
    odiaCategoryFilter: OdiaFestivalCategory?,
    odiaSearchQuery: String,
    odiaFestivals: List<OdiaFestivalRecord>,
    odiaMetadata: OdiaYearMetadata,
    odiaEditionPanchang: PanchangInfo,
    onShowOdiaCalendarsChange: (Boolean) -> Unit,
    onYearChange: (Int) -> Unit,
    onStateChange: (IndianState) -> Unit,
    onSignificanceChange: (CulturalSignificance?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRequestLocationDetect: () -> Unit,
    onSelectOdiaEdition: (OdiaPanjikaEdition) -> Unit,
    onOdiaEditionFilterChange: (OdiaPanjikaEdition?) -> Unit,
    onOdiaCategoryFilterChange: (OdiaFestivalCategory?) -> Unit,
    onOdiaSearchQueryChange: (String) -> Unit,
    onToggleOdiaAutoUpdate: (Boolean) -> Unit,
    onSyncOdiaNow: () -> Unit,
    onAutoSyncOdiaIfNeeded: () -> Unit,
    onSearchOdiaWeb: () -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    onVerifyHolidayLive: (String) -> Unit,
    onAskHolidayWisdom: (String) -> Unit = {},
    onGenerateHolidayCard: (GreetingCardFestival) -> Unit,
    regionalProfile: RegionalPanjikaProfile = RegionalPanjikaCatalog.forLanguage(language.code),
    activeAlmanac: RegionalAlmanacEdition = regionalProfile.almanacs.first(),
    appAutoSyncState: AppAutoSyncState = AppAutoSyncState(),
    onSyncDailyPanjikaNow: () -> Unit = {},
    onSearchLanguagePanjikaLive: () -> Unit = {},
    onJumpToDateIso: (String) -> Unit = {},
    onSelectPanjika: (String, String) -> Unit = { _, _ -> },
    onOpenAllLanguagesPanjikas: () -> Unit = {},
    checkedSamagriIds: Set<String> = emptySet(),
    onToggleSamagriItemChecked: (String) -> Unit = {},
    groundedFestivalState: GroundedFestivalUiState = GroundedFestivalUiState.Idle,
    onVerifyFestivalGrounded: (HolidayRecord?) -> Unit = {},
    onDismissGroundedVerification: () -> Unit = {},
    onExportOdiaWallSheet: (OdiaPanjikaEdition, Int, Int, OdiaWallExportScope, String) -> Unit = { _, _, _, _, _ -> },
    allStateHolidays: List<HolidayRecord> = holidays,
    hiddenHolidaysCount: Int = 0,
    stateHolidayFetchState: StateHolidayFetchState = StateHolidayFetchState(),
    holidayVisibilityPrefs: HolidayVisibilityPreferences = HolidayVisibilityPreferences(),
    onFetchStateHolidaysNow: () -> Unit = {},
    onToggleReligionVisibility: (HolidayReligion) -> Unit = {},
    onTogglePanIndiaHolidays: (Boolean) -> Unit = {},
    onToggleRegionalStateHolidays: (Boolean) -> Unit = {},
    onToggleGazettedOnlyHolidays: (Boolean) -> Unit = {},
    onSetIndividualHolidayVisible: (HolidayRecord, Boolean) -> Unit = { _, _ -> },
    onTogglePinHoliday: (HolidayRecord) -> Unit = {},
    onApplyVisibilityPreset: (VisibilityPreset) -> Unit = {},
    onRestoreAllHiddenHolidays: () -> Unit = {},
    onResetHolidayVisibilityPreferences: () -> Unit = {},
    groundedLookupState: GroundedLookupUiState = GroundedLookupUiState.Idle,
    onRunGroundedLookup: (FestivalLookupScope, String) -> Unit = { _, _ -> },
    onRunGroundedRegionalLookup: ((FestivalLookupScope, IndianState, Int, String) -> Unit)? = null,
    onCreateGroundedHolidayCard: ((GroundedUpcomingHoliday) -> Unit)? = null,
    onDismissGroundedLookup: () -> Unit = {},
    onOpenLanguageSwitcher: () -> Unit = {},
    selectedCommunity: IndianCommunity = IndianCommunity.ALL_COMMUNITIES,
    communityBundle: CommunityCalendarBundle = CommunityAuspiciousDatesCatalog.buildBundle(
        community = selectedCommunity,
        state = selectedState,
        year = displayedYear,
        language = language,
        stateHolidaysForYear = allStateHolidays
    ),
    communityFetchState: CommunityCalendarFetchState = CommunityCalendarFetchState(),
    onSelectCommunity: (IndianCommunity) -> Unit = {},
    onFetchCommunityNow: () -> Unit = {},
    onSaveCommunityAuspiciousReminder: (CommunityAuspiciousDate) -> Unit = {},
    yatraGuides: List<ResolvedYatraGuide> = PilgrimageYatraCatalog.resolveAllForDate(
        todayYear = displayedYear,
        todayMonth = 1,
        todayDay = 1
    ),
    selectedYatraRegion: YatraRegion = YatraRegion.ALL,
    yatraSearchQuery: String = "",
    checkedYatraPackingIds: Set<String> = emptySet(),
    onSelectYatraRegion: (YatraRegion) -> Unit = {},
    onYatraSearchQueryChange: (String) -> Unit = {},
    onToggleYatraPackingItem: (String, Int) -> Unit = { _, _ -> },
    onSaveYatraReminder: (PilgrimageYatraGuide) -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    onToggleNativeNumerals: (Boolean) -> Unit = {},
    onSaveDatabaseReminder: (title: String, notes: String, dateIso: String) -> Unit = { _, _, _ -> },
    lunarAnniversaries: List<com.example.data.panchang.ResolvedLunarAnniversary> = emptyList(),
    personalEvents: List<com.example.data.firebase.CalendarEvent> = emptyList(),
    notificationsEnabled: Boolean = true,
    notificationLeadDays: Int = 2,
    notificationHour: Int = 7,
    notificationMinute: Int = 30,
    regionalOnlyAlerts: Boolean = false,
    notificationReligions: Set<HolidayReligion> = HolidayReligion.entries.toSet(),
    notificationSignificances: Set<CulturalSignificance> = CulturalSignificance.entries.toSet(),
    mutedHolidayAlertKeys: Set<String> = emptySet(),
    isCheckingAlerts: Boolean = false,
    nextUpcomingFestival: HolidayDatabase.UpcomingHoliday? = null,
    onToggleNotifications: (Boolean) -> Unit = {},
    onSelectNotificationLeadDays: (Int) -> Unit = {},
    onSelectNotificationTime: (Int, Int) -> Unit = { _, _ -> },
    onToggleRegionalOnlyAlerts: (Boolean) -> Unit = {},
    onToggleNotificationReligion: (HolidayReligion) -> Unit = {},
    onSetNotificationReligions: (Set<HolidayReligion>) -> Unit = {},
    onToggleNotificationSignificance: (CulturalSignificance) -> Unit = {},
    onSetNotificationSignificances: (Set<CulturalSignificance>) -> Unit = {},
    onToggleMutedHolidayAlert: (HolidayRecord) -> Unit = {},
    onUnmuteAllHolidayAlerts: () -> Unit = {},
    onCheckAlertsNow: () -> Unit = {}
) {
    val strings = LocalCalendarStrings.current
    val dynamicStrings = LocalDynamicAppStrings.current
    val regionalLabels = LocalRegionalCalendarLabels.current
    val ultraHd4k = LocalUltraHd4kConfig.current
    val uriHandler = LocalUriHandler.current
    var showStateSheet by remember { mutableStateOf(false) }
    var showVisibilitySheet by remember { mutableStateOf(false) }
    var showIcsExportDialog by remember { mutableStateOf(false) }
    var selectedCalendarSystem by remember { mutableStateOf<IndianCalendarSystem?>(null) }
    var workspaceMode by rememberSaveable { mutableStateOf(FestivalsWorkspaceMode.FEED) }
    var activeRitualGuide by remember { mutableStateOf<FestivalRitualGuide?>(null) }
    var activeCulturalHoliday by remember { mutableStateOf<HolidayRecord?>(null) }
    var activeSharePayload by remember { mutableStateOf<FestivalSharePayload?>(null) }
    var activeShareCardFestival by remember { mutableStateOf<GreetingCardFestival?>(null) }

    val availableCalendarSystems = remember(holidays) {
        holidays.map { it.calendarSystem() }.distinct().sortedBy { it.ordinal }
    }
    val displayedHolidays = remember(holidays, selectedCalendarSystem) {
        if (selectedCalendarSystem == null) {
            holidays
        } else {
            holidays.filter { it.calendarSystem() == selectedCalendarSystem }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SegmentedButton(
                selected = !showOdiaCalendars,
                onClick = { onShowOdiaCalendarsChange(false) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("tab_regional_holidays")
            ) {
                Text(strings.navFestivals, maxLines = 1)
            }
            SegmentedButton(
                selected = showOdiaCalendars,
                onClick = { onShowOdiaCalendarsChange(true) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("tab_odia_calendars")
            ) {
                Text("ଓଡ଼ିଆ (8 Panjika)", maxLines = 1)
            }
        }

        if (showOdiaCalendars) {
            OdiaCalendarsContent(
                language = language,
                useNativeNumerals = useNativeNumerals,
                displayedYear = displayedYear,
                autoUpdateState = odiaAutoUpdateState,
                editionFilter = odiaEditionFilter,
                categoryFilter = odiaCategoryFilter,
                searchQuery = odiaSearchQuery,
                festivals = odiaFestivals,
                odiaMetadata = odiaMetadata,
                editionPanchang = odiaEditionPanchang,
                onYearChange = onYearChange,
                onSelectEdition = onSelectOdiaEdition,
                onEditionFilterChange = onOdiaEditionFilterChange,
                onCategoryFilterChange = onOdiaCategoryFilterChange,
                onSearchQueryChange = onOdiaSearchQueryChange,
                onToggleAutoUpdate = onToggleOdiaAutoUpdate,
                onSyncNow = onSyncOdiaNow,
                onAutoSyncIfNeeded = onAutoSyncOdiaIfNeeded,
                onSearchWebPanjika = onSearchOdiaWeb,
                onJumpToDate = onJumpToDate,
                onVerifyLive = onVerifyHolidayLive,
                onCreateCard = onGenerateHolidayCard,
                onExportWallSheet = onExportOdiaWallSheet,
                modifier = Modifier.weight(1f)
            )
            return
        }

        val controlsHeaderBlock: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.navFestivals,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FestivalsWorkspaceMode.entries.forEach { mode ->
                            FilterChip(
                                selected = workspaceMode == mode,
                                onClick = { workspaceMode = mode },
                                label = { Text(mode.label, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festivals_workspace_${mode.name.lowercase()}")
                            )
                        }
                    }

                    if (workspaceMode == FestivalsWorkspaceMode.FEED ||
                        workspaceMode == FestivalsWorkspaceMode.COMMUNITY_STATE ||
                        workspaceMode == FestivalsWorkspaceMode.ALL
                    ) {
                        UpcomingHolidayAlertsCard(
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            selectedState = selectedState,
                            notificationsEnabled = notificationsEnabled,
                            notificationLeadDays = notificationLeadDays,
                            notificationHour = notificationHour,
                            notificationMinute = notificationMinute,
                            regionalOnlyAlerts = regionalOnlyAlerts,
                            notificationReligions = notificationReligions,
                            notificationSignificances = notificationSignificances,
                            mutedHolidaysCount = mutedHolidayAlertKeys.size,
                            isCheckingAlerts = isCheckingAlerts,
                            nextUpcomingFestival = nextUpcomingFestival,
                            onToggleNotifications = onToggleNotifications,
                            onSelectLeadDays = onSelectNotificationLeadDays,
                            onSelectTime = onSelectNotificationTime,
                            onToggleRegionalOnly = onToggleRegionalOnlyAlerts,
                            onToggleReligion = onToggleNotificationReligion,
                            onSetReligions = onSetNotificationReligions,
                            onToggleSignificance = onToggleNotificationSignificance,
                            onSetSignificances = onSetNotificationSignificances,
                            onUnmuteAll = onUnmuteAllHolidayAlerts,
                            onCheckAlertsNow = onCheckAlertsNow,
                            initiallyExpanded = false
                        )
                    }

                    if (workspaceMode == FestivalsWorkspaceMode.COMMUNITY_STATE ||
                        workspaceMode == FestivalsWorkspaceMode.ALL
                    ) {
                        RegionalDatabaseExplorerCard(
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            displayedYear = displayedYear,
                            selectedState = selectedState,
                            latitude = odiaEditionPanchang.latitude,
                            longitude = odiaEditionPanchang.longitude,
                            locationLabel = odiaEditionPanchang.locationLabel,
                            onSelectLanguage = onSelectLanguage,
                            onToggleNativeNumerals = onToggleNativeNumerals,
                            onOpenStatePicker = { showStateSheet = true },
                            onOpenAllLanguages = onOpenLanguageSwitcher,
                            onJumpToDate = onJumpToDate,
                            onSaveReminder = onSaveDatabaseReminder
                        )

                        LanguageMappedCalendarHubCard(
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            displayedYear = displayedYear,
                            selectedState = selectedState,
                            onSelectState = onStateChange,
                            onOpenLanguageSwitcher = onOpenLanguageSwitcher,
                            onOpenFestivalDetail = { activeCulturalHoliday = it },
                            onJumpToDate = onJumpToDate
                        )

                        CommunityCalendarExplorerCard(
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            displayedYear = displayedYear,
                            selectedState = selectedState,
                            selectedCommunity = selectedCommunity,
                            bundle = communityBundle,
                            fetchState = communityFetchState,
                            onSelectCommunity = onSelectCommunity,
                            onFetchCommunityNow = onFetchCommunityNow,
                            onOpenStatePicker = { showStateSheet = true },
                            onJumpToDate = onJumpToDate,
                            onOpenHolidayDetail = { activeCulturalHoliday = it },
                            onSaveAuspiciousReminder = onSaveCommunityAuspiciousReminder
                        )

                        StateAndReligionHolidayControlCard(
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            displayedYear = displayedYear,
                            selectedState = selectedState,
                            visibleCount = holidays.size,
                            totalStateCount = allStateHolidays.size,
                            hiddenCount = hiddenHolidaysCount,
                            fetchState = stateHolidayFetchState,
                            visibilityPrefs = holidayVisibilityPrefs,
                            onFetchStateHolidaysNow = onFetchStateHolidaysNow,
                            onToggleReligion = onToggleReligionVisibility,
                            onTogglePanIndia = onTogglePanIndiaHolidays,
                            onToggleRegionalState = onToggleRegionalStateHolidays,
                            onToggleGazettedOnly = onToggleGazettedOnlyHolidays,
                            onOpenVisibilitySheet = { showVisibilitySheet = true },
                            onOpenStatePicker = { showStateSheet = true }
                        )
                    }

                    if (workspaceMode == FestivalsWorkspaceMode.YATRA_PANJIKA ||
                        workspaceMode == FestivalsWorkspaceMode.ALL
                    ) {
                        RegionalCulturalHolidaysExplorerCard(
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            displayedYear = displayedYear,
                            selectedState = selectedState,
                            onSelectState = onStateChange,
                            onOpenFestivalDetail = { activeCulturalHoliday = it },
                            onJumpToDate = onJumpToDate
                        )

                        PilgrimageYatraGuidesCard(
                            guides = yatraGuides,
                            selectedRegion = selectedYatraRegion,
                            searchQuery = yatraSearchQuery,
                            checkedPackingIds = checkedYatraPackingIds,
                            onSelectRegion = onSelectYatraRegion,
                            onSearchQueryChange = onYatraSearchQueryChange,
                            onTogglePackingItem = onToggleYatraPackingItem,
                            onJumpToDateIso = onJumpToDateIso,
                            onSaveYatraReminder = onSaveYatraReminder
                        )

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
                            onSelectAlmanac = { edition -> onSelectPanjika(language.code, edition.id) },
                            onOpenAllLanguagesPanjikas = onOpenAllLanguagesPanjikas
                        )
                    }

                    if (workspaceMode == FestivalsWorkspaceMode.AI_LOOKUP ||
                        workspaceMode == FestivalsWorkspaceMode.ALL
                    ) {
                        GroundedFestivalLookupCard(
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            displayedYear = displayedYear,
                            selectedState = selectedState,
                            activeAlmanacName = activeAlmanac.nativeName,
                            lookupState = groundedLookupState,
                            onRunLookup = onRunGroundedLookup,
                            onRunRegionalLookup = onRunGroundedRegionalLookup,
                            onCreateGreetingCard = onCreateGroundedHolidayCard,
                            onJumpToDateIso = onJumpToDateIso,
                            onOpenSourceUrl = { url -> runCatching { uriHandler.openUri(url) } },
                            onDismissResult = onDismissGroundedLookup
                        )

                        GroundedFestivalVerifierSection(
                            language = language,
                            displayedYear = displayedYear,
                            selectedState = selectedState,
                            activeAlmanacName = activeAlmanac.nativeName,
                            groundedState = groundedFestivalState,
                            onVerifyUpcomingLive = { onVerifyFestivalGrounded(null) },
                            onOpenSourceUrl = { url -> runCatching { uriHandler.openUri(url) } },
                            onDismissResult = onDismissGroundedVerification
                        )
                    }

                // Location Detection & State Filter Banner
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                    )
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
                                Text(
                                    text = "${strings.regionalFilterLabel}: ${selectedState.displayName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${displayedHolidays.size} holidays in ${language.formatNumber(displayedYear, useNativeNumerals)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilledTonalButton(
                                    onClick = onRequestLocationDetect,
                                    enabled = locationUiState !is LocationUiState.Detecting,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("festivals_detect_location_button")
                                ) {
                                    if (locationUiState is LocationUiState.Detecting) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(dynamicStrings.gpsButtonLabel, style = MaterialTheme.typography.labelMedium)
                                }
                                FilledTonalButton(
                                    onClick = { showStateSheet = true },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("change_state_button")
                                ) {
                                    Text(dynamicStrings.stateButtonLabel, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        when (locationUiState) {
                            is LocationUiState.Detected -> {
                                Text(
                                    text = locationUiState.detail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }

                            is LocationUiState.Notice -> {
                                Text(
                                    text = locationUiState.message,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            else -> Unit
                        }
                    }
                }

                // Year selector chips + Google Calendar (.ics) export
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(2025, 2026, 2027, 2028).forEach { yr ->
                        FilterChip(
                            selected = displayedYear == yr,
                            onClick = { onYearChange(yr) },
                            label = { Text(language.formatNumber(yr, useNativeNumerals)) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("festivals_year_chip_$yr")
                        )
                    }
                    FilledTonalButton(
                        onClick = { showIcsExportDialog = true },
                        modifier = Modifier.testTag("festivals_export_ics_button")
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export .ics")
                    }
                }

                if (showIcsExportDialog) {
                    IcsExportActionDialog(
                        language = language,
                        selectedState = selectedState,
                        displayedYear = displayedYear,
                        displayedMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1,
                        holidays = allStateHolidays,
                        lunarAnniversaries = lunarAnniversaries,
                        personalEvents = personalEvents,
                        panchangLocationLabel = odiaEditionPanchang.locationLabel,
                        latitude = odiaEditionPanchang.latitude,
                        longitude = odiaEditionPanchang.longitude,
                        onDismiss = { showIcsExportDialog = false }
                    )
                }

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text(dynamicStrings.searchFestivalsPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("holiday_search_input")
                )

                // Quick National / Regional / Religious festival count summary strip
                val nationalCount = remember(allStateHolidays) {
                    allStateHolidays.count { it.significance == CulturalSignificance.NATIONAL }
                }
                val regionalCount = remember(allStateHolidays) {
                    allStateHolidays.count { it.significance == CulturalSignificance.REGIONAL_STATE }
                }
                val religiousCount = remember(allStateHolidays) {
                    allStateHolidays.count { it.significance == CulturalSignificance.RELIGIOUS }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("festivals_significance_summary_strip"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(CulturalSignificance.NATIONAL, nationalCount, NationalHolidayGold),
                        Triple(CulturalSignificance.REGIONAL_STATE, regionalCount, RegionalHolidayTeal),
                        Triple(CulturalSignificance.RELIGIOUS, religiousCount, MaterialTheme.colorScheme.primary)
                    ).forEach { (sig, count, tint) ->
                        val isSelected = significanceFilter == sig
                        Surface(
                            onClick = {
                                onSignificanceChange(if (isSelected) null else sig)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) tint.copy(alpha = 0.22f) else tint.copy(alpha = 0.10f),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = tint.copy(alpha = if (isSelected) 0.7f else 0.28f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("festivals_summary_${sig.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = language.formatNumber(count, useNativeNumerals),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = tint
                                )
                                Text(
                                    text = HolidayLocalizationCatalog.localizedSignificanceLabel(sig, language.code),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Cultural Significance Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = significanceFilter == null,
                        onClick = { onSignificanceChange(null) },
                        label = { Text(dynamicStrings.allSignificanceLabel) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    CulturalSignificance.entries.forEach { sig ->
                        FilterChip(
                            selected = significanceFilter == sig,
                            onClick = {
                                onSignificanceChange(if (significanceFilter == sig) null else sig)
                            },
                            label = { Text(HolidayLocalizationCatalog.localizedSignificanceLabel(sig, language.code)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                // Calendar System Filter Strip (Vikram Samvat, Saka, Hijri, Nanakshahi, Tamil Solar, Kollavarsham, etc.)
                if (availableCalendarSystems.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCalendarSystem == null,
                            onClick = { selectedCalendarSystem = null },
                            label = {
                                Text(
                                    "${dynamicStrings.allSignificanceLabel} · ${
                                        language.formatNumber(holidays.size, useNativeNumerals)
                                    }"
                                )
                            },
                            modifier = Modifier.testTag("calendar_system_chip_all")
                        )
                        availableCalendarSystems.forEach { calSystem ->
                            val count = holidays.count { it.calendarSystem() == calSystem }
                            FilterChip(
                                selected = selectedCalendarSystem == calSystem,
                                onClick = {
                                    selectedCalendarSystem = if (selectedCalendarSystem == calSystem) null else calSystem
                                },
                                label = {
                                    Text(
                                        "${calSystem.localizedBadge(language.code)} (${
                                            language.formatNumber(count, useNativeNumerals)
                                        })"
                                    )
                                },
                                modifier = Modifier.testTag("calendar_system_chip_${calSystem.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        val holidayListItems: LazyListScope.() -> Unit = {
        if (displayedHolidays.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No matching holidays found for ${selectedState.displayName} with the active filters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(displayedHolidays, key = { it.id }) { holiday ->
                val accent = when (holiday.significance) {
                    CulturalSignificance.NATIONAL -> NationalHolidayGold
                    CulturalSignificance.HARVEST_SEASONAL -> HarvestGreen
                    CulturalSignificance.REGIONAL_STATE -> RegionalHolidayTeal
                    CulturalSignificance.CULTURAL_HERITAGE -> HeritageIndigo
                    CulturalSignificance.RELIGIOUS -> MaterialTheme.colorScheme.primary
                }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    onClick = { onJumpToDate(CalendarDate(holiday.year, holiday.month, holiday.day)) }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = accent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = language.formatNumber(holiday.day, useNativeNumerals),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = accent
                                    )
                                    Text(
                                        text = language.months.getOrElse(holiday.month - 1) { "" }.take(3),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = holiday.localizedTitle(language.code),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = holiday.religion.localizedLabel(language.code),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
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
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (holiday.localizedTitle(language.code) != holiday.defaultName) {
                                    Text(
                                        text = "${holiday.defaultName} · ${holiday.localizedFormattedDate(language, useNativeNumerals)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = holiday.localizedFormattedDate(language, useNativeNumerals),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                val holidayCalendarSystem = remember(holiday.id) { holiday.calendarSystem() }
                                val mappedLangSummary = remember(holiday.id) {
                                    val langs = holiday.mappedIndianLanguages()
                                    val shown = langs.take(4).joinToString(" · ") { it.nativeName }
                                    if (langs.size > 4) "$shown +${langs.size - 4}" else shown
                                }
                                Text(
                                    text = "${HolidayLocalizationCatalog.localizedSignificanceLabel(holiday.significance, language.code)} · ${holidayCalendarSystem.localizedBadge(language.code)}" +
                                        if (holiday.gazetted) " · Gazetted" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                                Text(
                                    text = mappedLangSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Text(
                            text = holiday.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Applicable states pill line
                        val statesText = if (holiday.isPanIndia()) {
                            strings.allStates
                        } else {
                            holiday.states.take(4).joinToString(", ") { it.displayName } +
                                if (holiday.states.size > 4) " +${holiday.states.size - 4} more" else ""
                        }
                        Text(
                            text = "Observed in: $statesText · ${holiday.tradition}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AssistChip(
                                onClick = { activeCulturalHoliday = holiday },
                                label = { Text(regionalLabels.culturalGuideLabel) },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("festivals_cultural_guide_chip_${holiday.id}")
                            )
                            AssistChip(
                                onClick = {
                                    activeShareCardFestival = GreetingCardFestival.fromHoliday(holiday)
                                    activeSharePayload = FestivalSharePayload.fromHolidayRecord(
                                        holiday = holiday,
                                        language = language,
                                        useNativeNumerals = useNativeNumerals,
                                        state = selectedState,
                                        almanacName = activeAlmanac.nativeName
                                    )
                                },
                                label = { Text(dynamicStrings.shareInviteCardLabel) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.testTag("festivals_share_chip_${holiday.id}")
                            )
                            AssistChip(
                                onClick = {
                                    onVerifyFestivalGrounded(holiday)
                                },
                                label = { Text("Verify Date & Sources") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.testTag("festivals_grounded_verify_chip_${holiday.id}")
                            )
                            AssistChip(
                                onClick = {
                                    activeRitualGuide = PanchangSuiteEngine.buildRitualGuideForFestival(
                                        festivalId = holiday.id,
                                        festivalTitle = holiday.localizedTitle(language.code),
                                        dateIso = "%04d-%02d-%02d".format(holiday.year, holiday.month, holiday.day),
                                        language = language,
                                        state = selectedState,
                                        almanacName = activeAlmanac.nativeName
                                    )
                                },
                                label = { Text("Puja Vidhi & Samagri") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.testTag("festivals_holiday_samagri_chip_${holiday.id}")
                            )
                            AssistChip(
                                onClick = {
                                    onAskHolidayWisdom(
                                        "Share the cultural wisdom, story, regional rituals in ${selectedState.displayName}, and Panchang meaning of ${holiday.defaultName} (${holiday.localizedTitle(language.code)})."
                                    )
                                },
                                label = { Text(dynamicStrings.culturalWisdomTitle) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.testTag("festivals_holiday_wisdom_chip_${holiday.id}")
                            )
                            AssistChip(
                                onClick = {
                                    onVerifyHolidayLive(
                                        "Check latest ${holiday.year} official holiday notification, Muhurat timings, and celebrations for ${holiday.defaultName} in ${selectedState.displayName}"
                                    )
                                },
                                label = { Text(strings.liveSearchButton) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                            AssistChip(
                                onClick = {
                                    onGenerateHolidayCard(GreetingCardFestival.fromHoliday(holiday))
                                },
                                label = { Text(strings.generateArtButton) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.testTag("festivals_holiday_card_chip_${holiday.id}")
                            )
                            val isAlertMuted = holiday.canonicalPreferenceKey() in mutedHolidayAlertKeys
                            AssistChip(
                                onClick = { onToggleMutedHolidayAlert(holiday) },
                                label = { Text(if (isAlertMuted) "Muted" else "Alert") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isAlertMuted) {
                                            Icons.Rounded.NotificationsOff
                                        } else {
                                            Icons.Rounded.NotificationsActive
                                        },
                                        contentDescription = if (isAlertMuted) {
                                            "Unmute push alert for ${holiday.localizedTitle(language.code)}"
                                        } else {
                                            "Mute push alert for ${holiday.localizedTitle(language.code)}"
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festivals_holiday_alert_chip_${holiday.id}")
                            )
                            val isPinned = holiday.canonicalPreferenceKey() in holidayVisibilityPrefs.pinnedHolidayKeys
                            AssistChip(
                                onClick = { onTogglePinHoliday(holiday) },
                                label = { Text(if (isPinned) "Pinned" else "Pin") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isPinned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festivals_holiday_pin_chip_${holiday.id}")
                            )
                            AssistChip(
                                onClick = { onSetIndividualHolidayVisible(holiday, false) },
                                label = { Text("Hide") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festivals_holiday_hide_chip_${holiday.id}")
                            )
                        }
                    }
                }
            }
        }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            if (maxWidth >= 1000.dp) {
                Row(
                    modifier = Modifier
                        .widthIn(max = ultraHd4k.maxContentWidth)
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.43f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        controlsHeaderBlock()
                    }
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.57f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        holidayListItems()
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { controlsHeaderBlock() }
                    holidayListItems()
                }
            }
        }
    }

    if (showStateSheet) {
        StatePickerDialog(
            selectedState = selectedState,
            onSelectState = {
                onStateChange(it)
                showStateSheet = false
            },
            onDismiss = { showStateSheet = false }
        )
    }

    if (showVisibilitySheet) {
        FestivalVisibilityBottomSheet(
            language = language,
            useNativeNumerals = useNativeNumerals,
            displayedYear = displayedYear,
            selectedState = selectedState,
            allStateHolidays = allStateHolidays,
            visibilityPrefs = holidayVisibilityPrefs,
            fetchState = stateHolidayFetchState,
            onFetchStateHolidaysNow = onFetchStateHolidaysNow,
            onOpenStatePicker = { showStateSheet = true },
            onApplyPreset = onApplyVisibilityPreset,
            onTogglePanIndia = onTogglePanIndiaHolidays,
            onToggleRegionalState = onToggleRegionalStateHolidays,
            onToggleGazettedOnly = onToggleGazettedOnlyHolidays,
            onToggleReligion = onToggleReligionVisibility,
            onSetIndividualHolidayVisible = onSetIndividualHolidayVisible,
            onTogglePinHoliday = onTogglePinHoliday,
            onRestoreAllHidden = onRestoreAllHiddenHolidays,
            onResetDefaults = onResetHolidayVisibilityPreferences,
            onDismiss = { showVisibilitySheet = false }
        )
    }

    activeRitualGuide?.let { guide ->
        FestivalRitualSamagriDialog(
            guide = guide,
            checkedItemIds = checkedSamagriIds,
            onToggleSamagriItem = onToggleSamagriItemChecked,
            onAskAiVidhi = { prompt -> onAskHolidayWisdom(prompt) },
            onDismiss = { activeRitualGuide = null }
        )
    }

    activeCulturalHoliday?.let { culturalHoliday ->
        FestivalCulturalDetailSheet(
            holiday = culturalHoliday,
            language = language,
            useNativeNumerals = useNativeNumerals,
            onSelectState = onStateChange,
            onJumpToDate = onJumpToDate,
            onShareFestival = {
                activeShareCardFestival = GreetingCardFestival.fromHoliday(culturalHoliday)
                activeSharePayload = FestivalSharePayload.fromHolidayRecord(
                    holiday = culturalHoliday,
                    language = language,
                    useNativeNumerals = useNativeNumerals,
                    state = selectedState,
                    almanacName = activeAlmanac.nativeName
                )
            },
            onCreateGreetingCard = {
                onGenerateHolidayCard(GreetingCardFestival.fromHoliday(culturalHoliday))
            },
            onOpenRitualGuide = {
                activeRitualGuide = PanchangSuiteEngine.buildRitualGuideForFestival(
                    festivalId = culturalHoliday.id,
                    festivalTitle = culturalHoliday.localizedTitle(language.code),
                    dateIso = culturalHoliday.dateIso(),
                    language = language,
                    state = selectedState,
                    almanacName = activeAlmanac.nativeName
                )
            },
            onDismiss = { activeCulturalHoliday = null }
        )
    }

    activeSharePayload?.let { payload ->
        FestivalShareBottomSheet(
            payload = payload,
            ultraHd4kEnabled = ultraHd4k.enabled,
            onOpenInAiCardStudio = activeShareCardFestival?.let { cardFest ->
                { onGenerateHolidayCard(cardFest) }
            },
            onDismiss = {
                activeSharePayload = null
                activeShareCardFestival = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroundedFestivalVerifierSection(
    language: IndianLanguage,
    displayedYear: Int,
    selectedState: IndianState,
    activeAlmanacName: String,
    groundedState: GroundedFestivalUiState,
    onVerifyUpcomingLive: () -> Unit,
    onOpenSourceUrl: (String) -> Unit,
    onDismissResult: () -> Unit
) {
    val isLoading = groundedState is GroundedFestivalUiState.Loading ||
        groundedState is GroundedFestivalUiState.Streaming

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("grounded_festival_verifier_banner")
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
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Google Search Grounded Verification",
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Google Search Grounding · Festival Verifier",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Real-time festival dates, IST Muhurat timings & cultural sources in ${language.nativeName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                FilledTonalButton(
                    onClick = onVerifyUpcomingLive,
                    enabled = !isLoading,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("verify_upcoming_festivals_grounded_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Verify $displayedYear Live", style = MaterialTheme.typography.labelMedium)
                }
            }

            when (groundedState) {
                is GroundedFestivalUiState.Idle -> {
                    Text(
                        text = "Tap \"Verify Date & Sources\" on any festival below or \"Verify $displayedYear Live\" to fetch real-time Google Search-grounded dates, Tithi/Muhurat windows (${activeAlmanacName}), and cultural significance for ${selectedState.displayName}.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is GroundedFestivalUiState.Loading -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grounded_festival_verification_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Verifying ${groundedState.festivalTitle} (${groundedState.year}) via Google Search…",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Checking reliable almanacs, IST Tithi timings & cultural sources for ${groundedState.stateName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = onDismissResult) {
                                Icon(Icons.Rounded.Close, contentDescription = "Dismiss verification")
                            }
                        }
                    }
                }

                is GroundedFestivalUiState.Streaming -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grounded_festival_verification_card")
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text(
                                        text = "${groundedState.festivalTitle} · ${groundedState.year}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = onDismissResult) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Dismiss verification")
                                }
                            }
                            Text(
                                text = groundedState.partialText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            GroundedSourcesBlock(
                                sources = groundedState.sources,
                                searchQueries = groundedState.searchQueries,
                                onOpenSourceUrl = onOpenSourceUrl
                            )
                        }
                    }
                }

                is GroundedFestivalUiState.Success -> {
                    val v = groundedState.verification
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grounded_festival_verification_card")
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
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.tertiaryContainer,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "Google Search Grounded",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = "${v.stateName} · ${v.year}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = v.festivalTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = onDismissResult,
                                    modifier = Modifier.testTag("dismiss_grounded_festival_button")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close grounded festival details")
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Verified Dates & Muhurat (IST)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = v.verifiedDatesAndTimings,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            if (v.culturalSignificance.isNotBlank() && v.culturalSignificance != v.verifiedDatesAndTimings) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Cultural & Historical Significance",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = v.culturalSignificance,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            GroundedSourcesBlock(
                                sources = v.sources,
                                searchQueries = v.searchQueries,
                                onOpenSourceUrl = onOpenSourceUrl
                            )
                        }
                    }
                }

                is GroundedFestivalUiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grounded_festival_verification_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = groundedState.festivalTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = groundedState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            IconButton(onClick = onDismissResult) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Dismiss error",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroundedSourcesBlock(
    sources: List<GroundingSource>,
    searchQueries: List<String>,
    onOpenSourceUrl: (String) -> Unit
) {
    if (searchQueries.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Google Search Queries",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                searchQueries.take(4).forEach { q ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "🔍 $q",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }

    if (sources.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Reliable Grounded Sources (${sources.size})",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sources.take(6).forEachIndexed { idx, src ->
                    val domainSuffix = src.domain.takeIf { it.isNotBlank() && !src.title.equals(it, ignoreCase = true) }
                    val labelText = if (domainSuffix != null) "${src.title} · $domainSuffix" else src.title
                    AssistChip(
                        onClick = { onOpenSourceUrl(src.url) },
                        label = {
                            Text(
                                text = labelText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        modifier = Modifier.testTag("festival_grounded_source_chip_$idx")
                    )
                }
            }
        }
    }
}
