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
import android.widget.Toast
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.AppAutoSyncState
import com.example.data.panchang.ConvertedEraDate
import com.example.data.panchang.DailyDishaShoolInfo
import com.example.data.panchang.EraCalendarKind
import com.example.data.panchang.MuhuratCalculationResult
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.MuhuratTimePreference
import com.example.data.panchang.MultiEraConversionSnapshot
import com.example.data.panchang.MultiEraDateConverterEngine
import com.example.data.panchang.PanchangLocationPreset
import com.example.data.panchang.PanjikaComparisonMode
import com.example.data.panchang.PanjikaComparisonReport
import com.example.data.panchang.RegionalAlmanacEdition
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.data.panchang.RegionalPanjikaProfile
import com.example.data.panchang.ShubhMuhurtaCalculatorEngine
import com.example.data.panchang.SmartFeaturesAutoState
import com.example.data.panchang.VastuDishaShoolEngine
import com.example.data.panchang.VedicRashi
import com.example.data.panchang.WatchComplicationSnapshot
import com.example.data.panchang.KundliMilanMatchResult
import com.example.data.panchang.CompatibilityRelationType
import com.example.data.panchang.KundliPartnerProfile
import com.example.data.panchang.WatchPanchangCompanionEngine
import com.example.localization.DynamicAppStrings
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalDynamicAppStrings
import com.example.notifications.WatchBridgePrefsState
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.viewmodel.CalendarDate
import com.example.viewmodel.KundliAiUiState
import com.example.viewmodel.MuhuratCalculatorConfig

private enum class PanjikaScreenTraditionFilter {
    ALL,
    SOLAR,
    LUNAR,
    HIJRI_SIKH;

    fun localizedLabel(strings: DynamicAppStrings): String = when (this) {
        ALL -> strings.allScheduledFilterLabel
        SOLAR -> strings.panjikaFilterSolar
        LUNAR -> strings.panjikaFilterLunar
        HIJRI_SIKH -> strings.panjikaFilterHijriSikh
    }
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
    onAskAboutMuhurat: (String) -> Unit = {},
    selectedDate: CalendarDate = CalendarDate.today(),
    onStepDateDays: (Int) -> Unit = {},
    onJumpToToday: () -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    onOpenAllLanguages: () -> Unit = {},
    eraConverterSnapshot: MultiEraConversionSnapshot = MultiEraDateConverterEngine.convertFromGregorian(
        year = selectedDate.year,
        monthOneBased = selectedDate.month,
        day = selectedDate.day,
        language = language,
        state = selectedState
    ),
    selectedConverterEra: EraCalendarKind = EraCalendarKind.VIKRAM_SAMVAT,
    onSelectConverterEra: (EraCalendarKind) -> Unit = {},
    onConvertFromEra: (EraCalendarKind, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onSaveEraReminder: (ConvertedEraDate, String) -> Unit = { _, _ -> },
    todayDishaShool: DailyDishaShoolInfo = VastuDishaShoolEngine.computeDishaShoolForDate(
        selectedDate.year,
        selectedDate.month,
        selectedDate.day
    ),
    watchSnapshot: WatchComplicationSnapshot = WatchPanchangCompanionEngine.buildLiveSnapshot(
        year = currentDatePanchang.dateIso.substring(0, 4).toIntOrNull() ?: selectedDate.year,
        monthOneBased = currentDatePanchang.dateIso.substring(5, 7).toIntOrNull() ?: selectedDate.month,
        day = currentDatePanchang.dateIso.substring(8, 10).toIntOrNull() ?: selectedDate.day,
        nowHour24 = 9,
        nowMinute = 0,
        language = language,
        state = selectedState
    ),
    watchPrefs: WatchBridgePrefsState = WatchBridgePrefsState(),
    onToggleWatchAutoSync: (Boolean) -> Unit = {},
    onToggleWatchChoghadiyaAlerts: (Boolean) -> Unit = {},
    onPushWatchSyncNow: () -> Unit = {},
    kundliPartner1: KundliPartnerProfile = KundliPartnerProfile(name = "Partner 1"),
    kundliPartner2: KundliPartnerProfile = KundliPartnerProfile(name = "Partner 2", selectedRashi = VedicRashi.SIMHA, selectedNakshatraIndex = 10),
    kundliRelationType: CompatibilityRelationType = CompatibilityRelationType.MARRIAGE,
    kundliFocusQuestion: String = "",
    kundliAiState: KundliAiUiState = KundliAiUiState.Idle,
    onUpdateKundliPartner1: (KundliPartnerProfile) -> Unit = {},
    onUpdateKundliPartner2: (KundliPartnerProfile) -> Unit = {},
    onSwapKundliPartners: () -> Unit = {},
    onSelectKundliRelationType: (CompatibilityRelationType) -> Unit = {},
    onKundliFocusQuestionChange: (String) -> Unit = {},
    onUseMyChartForKundliPartner1: () -> Unit = {},
    onAnalyzeKundliWithGemini: (KundliMilanMatchResult) -> Unit = {},
    onOpenChoghadiyaHora: () -> Unit = {},
    onOpenKundliMatching: () -> Unit = {},
    smartFeaturesAutoState: SmartFeaturesAutoState = SmartFeaturesAutoState()
) {
    val context = LocalContext.current
    val ultraHd = LocalUltraHd4kConfig.current
    val dynamicStrings = LocalDynamicAppStrings.current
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

            item(key = "traditional_indian_panchang_view") {
                TraditionalPanchangView(
                    selectedDate = selectedDate,
                    panchang = panchang,
                    language = language,
                    useNativeNumerals = useNativeNumerals,
                    regionalProfile = regionalProfile,
                    activeAlmanac = activeAlmanac,
                    useLiveMomentMode = useLiveMomentMode,
                    onToggleLiveMomentMode = onToggleLiveMomentMode,
                    onStepDateDays = onStepDateDays,
                    onJumpToToday = onJumpToToday,
                    onSelectLanguage = onSelectLanguage,
                    onOpenAllLanguages = onOpenAllLanguages,
                    onOpenLocationPicker = { showPanjikaLocationDialog = true },
                    onOpenCalendarDay = { onJumpToDateIso(panchang.dateIso) },
                    modifier = Modifier.testTag("panjika_today_panchang_card")
                )
            }

            item(key = "panjika_export_pdf_row") {
                FilledTonalButton(
                    onClick = {
                        val slots = com.example.data.panchang.PanchangSuiteEngine.computeChoghadiyaTimeline(
                            year = selectedDate.year,
                            monthOneBased = selectedDate.month,
                            day = selectedDate.day
                        )
                        val score = com.example.data.panchang.PersonalizedDayScoreEngine.computeForDate(
                            year = selectedDate.year,
                            monthOneBased = selectedDate.month,
                            day = selectedDate.day,
                            userRashi = userRashi,
                            userNakshatraIndex = userNakshatraIndex,
                            language = language,
                            state = selectedState,
                            panchangOverride = panchang
                        )
                        com.example.data.panchang.PanchangAndKundliPdfExporter
                            .exportAndShareDailyPanchangPdf(
                                context = context,
                                panchang = panchang,
                                choghadiyaSlots = slots,
                                personalScore = score,
                                dailySankalp = null,
                                language = language,
                                state = selectedState,
                                almanacName = activeAlmanac.nativeName
                            )
                            .onFailure {
                                Toast.makeText(
                                    context,
                                    it.localizedMessage ?: "Unable to export Panchang PDF",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("panjika_export_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = "Export Daily Panchang PDF",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Export & Share Daily Panchang PDF")
                }
            }

            item(key = "panjika_devotional_aarti_player") {
                DevotionalAartiPlayerCard(
                    language = language,
                    selectedDate = selectedDate,
                    smartFeaturesAutoState = smartFeaturesAutoState
                )
            }

            item(key = "choghadiya_hora_quick_launch") {
                Card(
                    onClick = onOpenChoghadiyaHora,
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("panjika_open_choghadiya_hora_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Choghadiya & Hora Planner",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Choghadiya & Planetary Hora Planner",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Open dedicated 24-hour auspiciousness chart, 16 Choghadiyas & 24 Chaldean Horas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            item(key = "kundli_matching_quick_launch") {
                Card(
                    onClick = onOpenKundliMatching,
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("panjika_open_kundli_matching_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Vedic Kundli Matching Calculator",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vedic Kundli Matching & Compatibility",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "Full 36-Guna Ashtakoota, 10-Factor Dashakoota Porutham, Manglik Bhanga & Dual Lagna Charts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open",
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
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

            item(key = "ai_kundli_matching") {
                AiKundliMatchingCard(
                    partner1 = kundliPartner1,
                    partner2 = kundliPartner2,
                    relationType = kundliRelationType,
                    focusQuestion = kundliFocusQuestion,
                    aiUiState = kundliAiState,
                    language = language,
                    selectedState = selectedState,
                    userRashi = userRashi,
                    userNakshatraIndex = userNakshatraIndex,
                    onUpdatePartner1 = onUpdateKundliPartner1,
                    onUpdatePartner2 = onUpdateKundliPartner2,
                    onSwapPartners = onSwapKundliPartners,
                    onSelectRelationType = onSelectKundliRelationType,
                    onFocusQuestionChange = onKundliFocusQuestionChange,
                    onUseMyChartForPartner1 = onUseMyChartForKundliPartner1,
                    onAnalyzeWithGemini = onAnalyzeKundliWithGemini,
                    onAskFollowUpInPandit = onAskAboutMuhurat,
                    onOpenFullCalculator = onOpenKundliMatching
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

            item(key = "multi_era_converter_card") {
                MultiEraConverterCard(
                    snapshot = eraConverterSnapshot,
                    selectedEra = selectedConverterEra,
                    language = language,
                    useNativeNumerals = useNativeNumerals,
                    onSelectEra = onSelectConverterEra,
                    onConvertFromEra = onConvertFromEra,
                    onJumpToGregorianDate = { gDate -> onJumpToDateIso(gDate.toIso()) },
                    onSaveEraReminder = onSaveEraReminder
                )
            }

            item(key = "solar_vastu_compass_card") {
                SolarVastuCompassCard(
                    year = selectedDate.year,
                    monthOneBased = selectedDate.month,
                    day = selectedDate.day,
                    latitude = panchang.latitude,
                    locationLabel = panchang.locationLabel,
                    sunriseTime = panchang.sunriseTime,
                    sunsetTime = panchang.sunsetTime,
                    todayDishaShool = todayDishaShool
                )
            }

            item(key = "watch_companion_bridge_card") {
                WatchCompanionBridgeCard(
                    snapshot = watchSnapshot,
                    prefs = watchPrefs,
                    onToggleAutoSync = onToggleWatchAutoSync,
                    onToggleChoghadiyaAlerts = onToggleWatchChoghadiyaAlerts,
                    onPushWatchTestSync = onPushWatchSyncNow
                )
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
                                text = dynamicStrings.allLanguagesPanjikasTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = dynamicStrings.tapPanjikaSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        placeholder = { Text(dynamicStrings.searchPanjikaPlaceholder) },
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
                                label = { Text(filter.localizedLabel(dynamicStrings), maxLines = 1) },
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
                                text = dynamicStrings.noMatchingPanjikasHint,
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
