package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangLocalization
import com.example.data.panchang.ChoghadiyaSlot
import com.example.data.panchang.DailyDishaShoolInfo
import com.example.data.panchang.DailySankalpResult
import com.example.data.panchang.FestivalRitualGuide
import com.example.data.panchang.GrahanLiveStatus
import com.example.data.panchang.HoroscopeAutoState
import com.example.data.panchang.HoroscopePeriod
import com.example.data.panchang.JapamalaState
import com.example.data.panchang.KundaliDailyCompatibility
import com.example.data.panchang.LiveTempleNitiStatus
import com.example.data.panchang.LongWeekendOpportunity
import com.example.data.panchang.LunarAnniversaryType
import com.example.data.panchang.MuhuratCalculationResult
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.MuhuratTimePreference
import com.example.data.panchang.PanjikaComparisonMode
import com.example.data.panchang.PanjikaComparisonReport
import com.example.data.panchang.PlanetaryTransitEvent
import com.example.data.panchang.ResolvedLunarAnniversary
import com.example.data.panchang.SankalpProfile
import com.example.data.panchang.ShubhMuhuratWindow
import com.example.data.panchang.ShubhMuhurtaCalculatorEngine
import com.example.data.panchang.VastuDishaShoolEngine
import com.example.data.panchang.VedicHoroscopeEngine
import com.example.data.panchang.VedicHoroscopeReport
import com.example.data.panchang.VedicRashi
import com.example.data.panchang.VratObservanceEntry
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate
import com.example.viewmodel.MuhuratCalculatorConfig

private enum class PanchangSuiteTab(val title: String) {
    HOROSCOPE("Horoscope · Rashifal"),
    CHOGHADIYA("Choghadiya & Hora"),
    TEMPLE_NITI("Temple Live Niti"),
    VASTU_COMPASS("Vastu Compass"),
    NAMAKARAN("Baby Names"),
    NUMEROLOGY("Numerology"),
    PRASAD_RECIPES("Prasad & Pitha"),
    LONG_WEEKENDS("Long Weekends"),
    SHUBH_MUHURAT("Shubh Muhurat"),
    VRAT_TRACKER("Vrat & Parana"),
    TITHI_TRACKER("Janma-Tithi & Shraddha"),
    KUNDALI_CHART("Kundali & 36-Guna"),
    SANKALP_JAPA("Sankalp & Japamala"),
    GRAHAN_GOCHAR("Grahan & Gochar"),
    COMPARE_PANJIKA("Compare Panjikas"),
    KUNDALI("Daily Rashi"),
    EXPORT_4K("4K Wall Print")
}

@Composable
fun PanchangSuiteCard(
    language: IndianLanguage,
    selectedDate: CalendarDate,
    choghadiyaSlots: List<ChoghadiyaSlot>,
    selectedCeremony: MuhuratCeremony,
    upcomingMuhurats: List<ShubhMuhuratWindow>,
    monthVratObservances: List<VratObservanceEntry>,
    kundaliCompatibility: KundaliDailyCompatibility,
    onSelectCeremony: (MuhuratCeremony) -> Unit,
    onUpdateKundaliProfile: (Int, Int) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    onScheduleVratReminder: (VratObservanceEntry) -> Unit,
    onAskAiAboutItem: (String) -> Unit,
    onExport4kWallCalendar: (WallCalendarExportFormat) -> Unit,
    lunarAnniversaries: List<ResolvedLunarAnniversary> = emptyList(),
    onAddLunarAnniversary: (String, String, LunarAnniversaryType, Int, Boolean, Int, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteLunarAnniversary: (String) -> Unit = {},
    onSyncLunarAnniversaryReminder: (ResolvedLunarAnniversary) -> Unit = {},
    dailySankalp: DailySankalpResult? = null,
    sankalpProfile: SankalpProfile = SankalpProfile(),
    japamalaState: JapamalaState = JapamalaState(),
    onUpdateSankalpProfile: (String, String, String) -> Unit = { _, _, _ -> },
    onIncrementJapamalaBead: () -> Unit = {},
    onResetJapamalaBeads: () -> Unit = {},
    onSelectJapamalaMantra: (String) -> Unit = {},
    grahanStatuses: List<GrahanLiveStatus> = emptyList(),
    planetaryTransits: List<PlanetaryTransitEvent> = emptyList(),
    panjikaComparisonMode: PanjikaComparisonMode = PanjikaComparisonMode.ODIA_EDITIONS,
    panjikaComparisonReport: PanjikaComparisonReport? = null,
    onSelectPanjikaComparisonMode: (PanjikaComparisonMode) -> Unit = {},
    displayedYear: Int = selectedDate.year,
    selectedState: IndianState = IndianState.ALL_INDIA,
    favoriteBabyNameIds: Set<String> = emptySet(),
    onToggleFavoriteBabyName: (String) -> Unit = {},
    liveTempleStatuses: List<LiveTempleNitiStatus> = emptyList(),
    todayDishaShool: DailyDishaShoolInfo = VastuDishaShoolEngine.computeDishaShoolForDate(
        selectedDate.year,
        selectedDate.month,
        selectedDate.day
    ),
    numerologyDob: Triple<Int, Int, Int> = Triple(1996, 8, 15),
    onUpdateNumerologyDob: (Int, Int, Int) -> Unit = { _, _, _ -> },
    checkedRecipeIngredientIds: Set<String> = emptySet(),
    onToggleRecipeIngredient: (String) -> Unit = {},
    longWeekendOpportunities: List<LongWeekendOpportunity> = emptyList(),
    onSaveLongWeekendToCalendar: (LongWeekendOpportunity) -> Unit = {},
    horoscopeReport: VedicHoroscopeReport = VedicHoroscopeEngine.computeHoroscope(
        rashi = VedicRashi.MESHA,
        period = HoroscopePeriod.DAILY,
        year = selectedDate.year,
        monthOneBased = selectedDate.month,
        day = selectedDate.day,
        language = language,
        state = selectedState
    ),
    selectedHoroscopePeriod: HoroscopePeriod = HoroscopePeriod.DAILY,
    horoscopeAutoState: HoroscopeAutoState = HoroscopeAutoState(),
    onSelectHoroscopeRashi: (Int) -> Unit = {},
    onSelectHoroscopePeriod: (HoroscopePeriod) -> Unit = {},
    onToggleHoroscopeAutoUpdate: (Boolean) -> Unit = {},
    onRefreshHoroscopeNow: () -> Unit = {},
    muhuratConfig: MuhuratCalculatorConfig = MuhuratCalculatorConfig(ceremony = selectedCeremony, startDate = selectedDate),
    calculatedMuhurats: List<MuhuratCalculationResult> = emptyList(),
    panchangLocationLabel: String = selectedState.displayName,
    panchangCoordinatesLabel: String = "",
    panchangAlmanacName: String = "Drik Siddhanta",
    onShiftMuhuratStartDateDays: (Int) -> Unit = {},
    onResetMuhuratStartDateToday: () -> Unit = {},
    onSelectMuhuratScanDays: (Int) -> Unit = {},
    onSelectMuhuratTimePreference: (MuhuratTimePreference) -> Unit = {},
    onToggleMuhuratPersonalMatch: (Boolean) -> Unit = {},
    onSaveMuhuratReminder: (MuhuratCalculationResult) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(PanchangSuiteTab.HOROSCOPE) }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("panchang_suite_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Vedic Panchang Suite · Live Auto-Updated",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Horoscope · Choghadiya · Temple Niti · Vastu · Baby Names · Numerology · Pitha · Weekends",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PanchangSuiteTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.title) },
                        modifier = Modifier.testTag("suite_tab_${tab.name.lowercase()}")
                    )
                }
            }

            when (activeTab) {
                PanchangSuiteTab.HOROSCOPE -> HoroscopeRashifalSection(
                    language = language,
                    report = horoscopeReport,
                    selectedPeriod = selectedHoroscopePeriod,
                    autoState = horoscopeAutoState,
                    onSelectRashi = onSelectHoroscopeRashi,
                    onSelectPeriod = onSelectHoroscopePeriod,
                    onToggleAutoUpdate = onToggleHoroscopeAutoUpdate,
                    onRefreshNow = onRefreshHoroscopeNow,
                    onAskAi = onAskAiAboutItem
                )
                PanchangSuiteTab.CHOGHADIYA -> ChoghadiyaTimelineSection(
                    slots = choghadiyaSlots
                )
                PanchangSuiteTab.TEMPLE_NITI -> LiveTempleNitiSection(
                    liveStatuses = liveTempleStatuses,
                    onAskAi = onAskAiAboutItem
                )
                PanchangSuiteTab.VASTU_COMPASS -> HardwareVastuCompassSection(
                    todayDishaShool = todayDishaShool
                )
                PanchangSuiteTab.NAMAKARAN -> NamakaranBabyNameSection(
                    language = language,
                    selectedDate = selectedDate,
                    favoriteBabyNameIds = favoriteBabyNameIds,
                    onToggleFavorite = onToggleFavoriteBabyName,
                    onAskAi = onAskAiAboutItem
                )
                PanchangSuiteTab.NUMEROLOGY -> VedicNumerologySection(
                    dob = numerologyDob,
                    selectedDate = selectedDate,
                    onUpdateDob = onUpdateNumerologyDob,
                    onJumpToDate = onJumpToDate
                )
                PanchangSuiteTab.PRASAD_RECIPES -> FestivalPrasadRecipeSection(
                    checkedIngredientIds = checkedRecipeIngredientIds,
                    onToggleIngredient = onToggleRecipeIngredient
                )
                PanchangSuiteTab.LONG_WEEKENDS -> LongWeekendPlannerSection(
                    displayedYear = displayedYear,
                    selectedState = selectedState,
                    opportunities = longWeekendOpportunities,
                    onJumpToDate = onJumpToDate,
                    onSaveToCalendar = onSaveLongWeekendToCalendar
                )
                PanchangSuiteTab.SHUBH_MUHURAT -> {
                    val effectiveResults = remember(
                        calculatedMuhurats,
                        muhuratConfig,
                        language.code,
                        selectedState,
                        panchangLocationLabel,
                        panchangAlmanacName,
                        kundaliCompatibility.userRashi,
                        kundaliCompatibility.userNakshatraIndex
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
                                locationLabel = panchangLocationLabel,
                                almanacName = panchangAlmanacName,
                                daysToScan = muhuratConfig.daysToScan,
                                timePreference = muhuratConfig.timePreference,
                                includePersonalMatch = muhuratConfig.includePersonalMatch,
                                userRashi = kundaliCompatibility.userRashi,
                                userNakshatraIndex = kundaliCompatibility.userNakshatraIndex
                            )
                        }
                    }
                    if (effectiveResults.isNotEmpty() || upcomingMuhurats.isEmpty()) {
                        ShubhMuhurtaCalculatorCard(
                            config = muhuratConfig,
                            results = effectiveResults,
                            language = language,
                            locationLabel = panchangLocationLabel,
                            coordinatesLabel = panchangCoordinatesLabel.ifBlank { "%.2f°N, %.2f°E".format(selectedState.centerLat, selectedState.centerLon) },
                            almanacName = panchangAlmanacName,
                            userRashi = kundaliCompatibility.userRashi,
                            userNakshatraIndex = kundaliCompatibility.userNakshatraIndex,
                            onSelectCeremony = onSelectCeremony,
                            onShiftStartDateDays = onShiftMuhuratStartDateDays,
                            onResetStartDateToday = onResetMuhuratStartDateToday,
                            onSelectScanDays = onSelectMuhuratScanDays,
                            onSelectTimePreference = onSelectMuhuratTimePreference,
                            onTogglePersonalMatch = onToggleMuhuratPersonalMatch,
                            onUpdateKundaliProfile = onUpdateKundaliProfile,
                            onJumpToDateIso = { iso ->
                                val parts = iso.split("-")
                                val y = parts.getOrNull(0)?.toIntOrNull()
                                val m = parts.getOrNull(1)?.toIntOrNull()
                                val d = parts.getOrNull(2)?.toIntOrNull()
                                if (y != null && m != null && d != null) {
                                    onJumpToDate(CalendarDate(y, m, d))
                                }
                            },
                            onSaveMuhuratReminder = onSaveMuhuratReminder,
                            onAskAboutMuhurat = onAskAiAboutItem
                        )
                    } else {
                        ShubhMuhuratFinderSection(
                            selectedCeremony = selectedCeremony,
                            muhurats = upcomingMuhurats,
                            onSelectCeremony = onSelectCeremony,
                            onJumpToDate = onJumpToDate,
                            onAskAi = onAskAiAboutItem
                        )
                    }
                }
                PanchangSuiteTab.VRAT_TRACKER -> VratParanaTrackerSection(
                    observances = monthVratObservances,
                    onJumpToDate = onJumpToDate,
                    onScheduleReminder = onScheduleVratReminder,
                    onAskAi = onAskAiAboutItem
                )
                PanchangSuiteTab.TITHI_TRACKER -> LunarAnniversaryTrackerSection(
                    language = language,
                    anniversaries = lunarAnniversaries,
                    onAddAnniversary = onAddLunarAnniversary,
                    onDeleteAnniversary = onDeleteLunarAnniversary,
                    onSyncReminder = onSyncLunarAnniversaryReminder,
                    onJumpToDate = onJumpToDate
                )
                PanchangSuiteTab.KUNDALI_CHART -> VedicKundaliAndMatchSection(
                    language = language,
                    onAskAi = onAskAiAboutItem
                )
                PanchangSuiteTab.SANKALP_JAPA -> {
                    if (dailySankalp != null) {
                        SankalpAndJapamalaSection(
                            sankalp = dailySankalp,
                            profile = sankalpProfile,
                            japamalaState = japamalaState,
                            onUpdateProfile = onUpdateSankalpProfile,
                            onIncrementBead = onIncrementJapamalaBead,
                            onResetBeads = onResetJapamalaBeads,
                            onSelectMantra = onSelectJapamalaMantra
                        )
                    }
                }
                PanchangSuiteTab.GRAHAN_GOCHAR -> GrahanGocharSection(
                    grahanStatuses = grahanStatuses,
                    transits = planetaryTransits,
                    selectedDate = selectedDate,
                    language = language
                )
                PanchangSuiteTab.COMPARE_PANJIKA -> {
                    if (panjikaComparisonReport != null) {
                        PanjikaComparisonSection(
                            mode = panjikaComparisonMode,
                            report = panjikaComparisonReport,
                            onSelectMode = onSelectPanjikaComparisonMode
                        )
                    }
                }
                PanchangSuiteTab.KUNDALI -> KundaliPersonalizationSection(
                    language = language,
                    compatibility = kundaliCompatibility,
                    onUpdateProfile = onUpdateKundaliProfile,
                    onAskAi = onAskAiAboutItem
                )
                PanchangSuiteTab.EXPORT_4K -> WallCalendar4kExportSection(
                    selectedDate = selectedDate,
                    language = language,
                    onExport = onExport4kWallCalendar
                )
            }
        }
    }
}

@Composable
private fun ChoghadiyaTimelineSection(
    slots: List<ChoghadiyaSlot>
) {
    var showNight by remember { mutableStateOf(false) }
    val filtered = remember(slots, showNight) {
        slots.filter { it.isDaytime == !showNight }
    }
    val activeSlot = remember(slots) { slots.firstOrNull { it.isCurrentActive } }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (activeSlot != null) {
            Surface(
                color = if (activeSlot.nature.isAuspicious) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("choghadiya_live_active_banner")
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
                        Text(
                            text = "LIVE NOW: ${activeSlot.nature.label}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = activeSlot.timeWindowLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "Hora: ${activeSlot.horaPlanet} · Gowri: ${activeSlot.gowriName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { activeSlot.activeProgressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !showNight,
                onClick = { showNight = false },
                label = { Text("Day Choghadiya (8)") },
                leadingIcon = {
                    Icon(Icons.Rounded.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("choghadiya_day_toggle")
            )
            FilterChip(
                selected = showNight,
                onClick = { showNight = true },
                label = { Text("Night Choghadiya (8)") },
                leadingIcon = {
                    Icon(Icons.Rounded.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("choghadiya_night_toggle")
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            filtered.forEach { slot ->
                Surface(
                    color = if (slot.isCurrentActive) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (slot.nature.isAuspicious) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${slot.indexOneBased}. ${slot.nature.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (slot.nature.isAuspicious) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                                if (slot.isCurrentActive) {
                                    Text(
                                        text = "• ACTIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Text(
                                text = "Hora: ${slot.horaPlanet} · Gowri: ${slot.gowriName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = slot.timeWindowLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShubhMuhuratFinderSection(
    selectedCeremony: MuhuratCeremony,
    muhurats: List<ShubhMuhuratWindow>,
    onSelectCeremony: (MuhuratCeremony) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    onAskAi: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MuhuratCeremony.entries.forEach { ceremony ->
                FilterChip(
                    selected = selectedCeremony == ceremony,
                    onClick = { onSelectCeremony(ceremony) },
                    label = { Text("${ceremony.title} · ${ceremony.nativeHindiLabel}") },
                    modifier = Modifier.testTag("muhurat_ceremony_${ceremony.id}")
                )
            }
        }

        muhurats.take(6).forEach { window ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onJumpToDate(CalendarDate(window.year, window.month, window.day)) }
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${window.dateIso} · ${window.qualityRating}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        AssistChip(
                            onClick = {
                                onAskAi(
                                    "What are the auspicious rituals, Lagna considerations, and regional customs for ${window.ceremony.title} on ${window.dateIso} (${window.tithiLabel}, ${window.nakshatraLabel} Nakshatra)?"
                                )
                            },
                            label = { Text("Ask AI") },
                            leadingIcon = {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        )
                    }
                    Text(
                        text = "Tithi: ${window.tithiLabel} · Nakshatra: ${window.nakshatraLabel} · Yoga: ${window.yogaLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Shubh Window: ${window.auspiciousWindowIst}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = window.regionalAlmanacNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun VratParanaTrackerSection(
    observances: List<VratObservanceEntry>,
    onJumpToDate: (CalendarDate) -> Unit,
    onScheduleReminder: (VratObservanceEntry) -> Unit,
    onAskAi: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (observances.isEmpty()) {
            Text(
                text = "No Vrat observances found for this month.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            observances.forEach { vrat ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onJumpToDate(CalendarDate(vrat.year, vrat.month, vrat.day)) }
                        .testTag("vrat_entry_${vrat.id}")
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
                                    text = "${vrat.dateIso} · ${vrat.type.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(vrat.type.badgeColorHex)
                                )
                                Text(
                                    text = vrat.localizedTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                AssistChip(
                                    onClick = { onScheduleReminder(vrat) },
                                    label = { Text("Remind") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.NotificationsActive,
                                            contentDescription = "Remind Vrat",
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                )
                                AssistChip(
                                    onClick = {
                                        onAskAi("Tell me the traditional Vrat Katha, fasting rules, and Parana vidhi for ${vrat.localizedTitle} (${vrat.type.title}).")
                                    },
                                    label = { Text("Katha") }
                                )
                            }
                        }
                        Text(
                            text = "Parana / Puja Window: ${vrat.paranaWindowIst}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = vrat.vratKathaSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KundaliPersonalizationSection(
    language: IndianLanguage,
    compatibility: KundaliDailyCompatibility,
    onUpdateProfile: (Int, Int) -> Unit,
    onAskAi: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Select Your Birth Rashi (Moon Sign):",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VedicRashi.entries.forEach { rashi ->
                FilterChip(
                    selected = compatibility.userRashi == rashi,
                    onClick = { onUpdateProfile(rashi.indexZeroBased, compatibility.userNakshatraIndex) },
                    label = { Text("${rashi.sanskritName} (${rashi.nativeSymbol})") },
                    modifier = Modifier.testTag("rashi_chip_${rashi.sanskritName.lowercase()}")
                )
            }
        }

        Text(
            text = "Select Your Janma Nakshatra (Birth Star):",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (nakIdx in 0 until 27) {
                val nakName = PanchangLocalization.nakshatraName(language.code, nakIdx)
                FilterChip(
                    selected = compatibility.userNakshatraIndex == nakIdx,
                    onClick = { onUpdateProfile(compatibility.userRashi.indexZeroBased, nakIdx) },
                    label = { Text("${nakIdx + 1}. $nakName") },
                    modifier = Modifier.testTag("nakshatra_chip_$nakIdx")
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("kundali_compatibility_summary_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${compatibility.userRashi.sanskritName} · ${compatibility.userNakshatraName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Harmony Score: ${compatibility.overallCompatibilityScore}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "Tara Bala #${compatibility.taraBalaNumber}: ${compatibility.taraBalaName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (compatibility.isTaraAuspicious) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
                Text(
                    text = "Chandra Bala: ${compatibility.chandraBalaLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Lucky Color: ${compatibility.luckyColor} · Best Window: ${compatibility.favorableWindowIst}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = compatibility.dailyGuidance,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedButton(
                    onClick = {
                        onAskAi(
                            "Provide a personalized Vedic Panchang & spiritual guidance reading for ${compatibility.userRashi.sanskritName} Rashi and ${compatibility.userNakshatraName} Janma Nakshatra when today's transit Nakshatra is ${compatibility.transitNakshatraName} (${compatibility.taraBalaName})."
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ask AI Pandit for Detailed Rashi Reading")
                }
            }
        }
    }
}

@Composable
private fun WallCalendar4kExportSection(
    selectedDate: CalendarDate,
    language: IndianLanguage,
    onExport: (WallCalendarExportFormat) -> Unit
) {
    val monthStr = language.months.getOrElse(selectedDate.month - 1) { "" }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Printable 4K Monthly Wall Calendar & Panjika ($monthStr ${selectedDate.year})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Exports a 3840×2160 4K Ultra-HD regional wall calendar sheet in ${language.nativeName} with daily Tithi, Nakshatra, regional holidays, and your saved family events.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onExport(WallCalendarExportFormat.PNG_4K) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_4k_wall_png_button")
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("4K Wall Image")
                }
                OutlinedButton(
                    onClick = { onExport(WallCalendarExportFormat.PDF_PRINT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_4k_wall_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Print PDF Sheet")
                }
            }
        }
    }
}

@Composable
fun FestivalRitualSamagriDialog(
    guide: FestivalRitualGuide,
    checkedItemIds: Set<String>,
    onToggleSamagriItem: (String) -> Unit,
    onAskAiVidhi: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "${guide.festivalTitle} · Puja Vidhi & Samagri",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = guide.pujaMuhuratWindow,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Sankalp Mantra",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = guide.sankalpMantra,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                val completedCount = guide.samagriList.count { it.id in checkedItemIds }
                Text(
                    text = "Puja Samagri Checklist ($completedCount/${guide.samagriList.size} ready)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                guide.samagriList.forEach { item ->
                    val isChecked = item.id in checkedItemIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleSamagriItem(item.id) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { onToggleSamagriItem(item.id) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${item.category} · ${item.quantityHint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = "Step-by-Step Puja Vidhi",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                guide.stepByStepVidhi.forEach { step ->
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = guide.regionalTraditionNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onAskAiVidhi(
                        "Provide detailed regional Puja Vidhi, mantras, and significance for ${guide.festivalTitle} (${guide.regionalTraditionNote})."
                    )
                }
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ask AI Pandit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
