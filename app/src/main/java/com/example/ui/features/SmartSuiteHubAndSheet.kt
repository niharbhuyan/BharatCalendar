package com.example.ui.features

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TempleHindu
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.features.DiasporaSolarCalculator
import com.example.data.features.LifestyleFeatureCatalogs
import com.example.data.features.MorningBriefingBuilder
import com.example.data.features.MuhuratConflictChecker
import com.example.data.features.MuhuratConflictStatus
import com.example.data.features.OfflineRegionalPackManager
import com.example.data.features.SmartSuiteAutoConfig
import com.example.data.features.SmartSuiteAutoStore
import com.example.data.features.SmartSuiteFeatureTab
import com.example.data.firebase.CalendarEvent
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.ResolvedLunarAnniversary
import com.example.data.panchang.ShubhMuhuratWindow
import com.example.data.panchang.VedicHoroscopeReport
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate

@Composable
fun SmartLifestyleSuiteHost(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    selectedState: IndianState,
    selectedDate: CalendarDate,
    panchang: PanchangInfo,
    horoscopeReport: VedicHoroscopeReport,
    todayHolidays: List<HolidayRecord>,
    upcomingHolidays: List<HolidayRecord>,
    upcomingMuhurats: List<ShubhMuhuratWindow>,
    userEvents: List<CalendarEvent>,
    lunarAnniversaries: List<ResolvedLunarAnniversary>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember(context) { SmartSuiteAutoStore(context) }
    val todayIso = remember(selectedDate) { selectedDate.toIso() }
    var config by remember(todayIso) { mutableStateOf(store.load(todayIso)) }
    var activeModalTab by remember { mutableStateOf<SmartSuiteFeatureTab?>(null) }

    val updateConfig: (SmartSuiteAutoConfig) -> Unit = { next ->
        config = next
        store.save(next)
    }

    // Automatic background refresh whenever date, state, language, or auto-update toggle changes
    LaunchedEffect(config.autoUpdateEnabled, selectedState.code, language.code, selectedDate.year) {
        if (config.autoUpdateEnabled) {
            runCatching {
                OfflineRegionalPackManager.saveOrUpdatePack(
                    context = context,
                    state = selectedState,
                    languageCode = language.code,
                    year = selectedDate.year
                )
            }
            if (config.autoDetectTimeZone) {
                val detected = DiasporaSolarCalculator.detectMatchingHub().id
                updateConfig(
                    config.copy(
                        selectedDiasporaHubId = detected,
                        lastAutoSyncEpochMs = System.currentTimeMillis()
                    )
                )
            } else {
                updateConfig(config.copy(lastAutoSyncEpochMs = System.currentTimeMillis()))
            }
        }
    }

    val conflictReports = remember(upcomingMuhurats, userEvents) {
        MuhuratConflictChecker.evaluate(upcomingMuhurats, userEvents)
    }
    val freeSlotsCount = conflictReports.count { it.status == MuhuratConflictStatus.FREE }

    val activeHub = remember(config.autoDetectTimeZone, config.selectedDiasporaHubId) {
        if (config.autoDetectTimeZone) {
            DiasporaSolarCalculator.detectMatchingHub()
        } else {
            LifestyleFeatureCatalogs.DIASPORA_HUBS.firstOrNull { it.id == config.selectedDiasporaHubId }
                ?: DiasporaSolarCalculator.detectMatchingHub()
        }
    }
    val diasporaSchedule = remember(activeHub.id, selectedDate) {
        DiasporaSolarCalculator.calculateForHub(
            hub = activeHub,
            year = selectedDate.year,
            monthOneBased = selectedDate.month,
            day = selectedDate.day
        )
    }
    val morningBriefing = remember(panchang, horoscopeReport, todayHolidays, language.code, useNativeNumerals) {
        MorningBriefingBuilder.build(
            panchang = panchang,
            horoscope = horoscopeReport,
            todayHolidays = todayHolidays,
            language = language,
            useNativeNumerals = useNativeNumerals
        )
    }

    // Home Dashboard Compact Suite Card
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_lifestyle_suite_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Smart Lifestyle Suite",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Smart Vedic Suite (10 Tools)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (config.autoUpdateEnabled) "Auto-Updating Live" else "Manual Updates",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Switch(
                    checked = config.autoUpdateEnabled,
                    onCheckedChange = { enabled -> updateConfig(config.copy(autoUpdateEnabled = enabled)) },
                    modifier = Modifier.testTag("smart_suite_auto_update_switch")
                )
            }

            // Live Auto-Updated Highlights Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SuiteStatusChip(label = "$freeSlotsCount Free Muhurats")
                SuiteStatusChip(label = "${activeHub.flagEmoji} Rise ${diasporaSchedule.sunriseLocal}")
                SuiteStatusChip(label = "Water: ${config.hydrationGlassesToday} glasses")
                SuiteStatusChip(label = "Offline: ${selectedState.displayName}")
            }

            // Scrollable Quick-Launch Pills for All 10 New Features
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmartSuiteFeatureTab.entries.forEach { tab ->
                    FilledTonalButton(
                        onClick = { activeModalTab = tab },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("smart_suite_launch_${tab.id}")
                    ) {
                        Icon(
                            imageVector = iconForTab(tab),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(tab.shortTitle, maxLines = 1)
                    }
                }
            }
        }
    }

    activeModalTab?.let { selectedTab ->
        BharatSmartSuiteModalSheet(
            initialTab = selectedTab,
            config = config,
            language = language,
            selectedState = selectedState,
            selectedDate = selectedDate,
            upcomingHolidays = upcomingHolidays,
            lunarAnniversaries = lunarAnniversaries,
            conflictReports = conflictReports,
            morningBriefing = morningBriefing,
            onUpdateConfig = updateConfig,
            onDismiss = { activeModalTab = null }
        )
    }
}

@Composable
private fun SuiteStatusChip(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BharatSmartSuiteModalSheet(
    initialTab: SmartSuiteFeatureTab,
    config: SmartSuiteAutoConfig,
    language: IndianLanguage,
    selectedState: IndianState,
    selectedDate: CalendarDate,
    upcomingHolidays: List<HolidayRecord>,
    lunarAnniversaries: List<ResolvedLunarAnniversary>,
    conflictReports: List<com.example.data.features.MuhuratConflictReport>,
    morningBriefing: com.example.data.features.MorningBriefingPayload,
    onUpdateConfig: (SmartSuiteAutoConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("smart_suite_modal_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activeTab.fullTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Smart Suite")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SmartSuiteFeatureTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.shortTitle, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    SmartSuiteFeatureTab.CALENDAR_SYNC -> SystemCalendarSyncPanel(
                        anniversaries = lunarAnniversaries,
                        upcomingHolidays = upcomingHolidays,
                        language = language
                    )
                    SmartSuiteFeatureTab.MUHURAT_CHECK -> MuhuratConflictCheckerPanel(
                        reports = conflictReports
                    )
                    SmartSuiteFeatureTab.GUIDED_PUJA -> GuidedPujaModePanel(
                        language = language,
                        checkedSamagriItems = config.checkedSamagriItems,
                        onToggleSamagri = { key ->
                            val next = if (key in config.checkedSamagriItems) {
                                config.checkedSamagriItems - key
                            } else {
                                config.checkedSamagriItems + key
                            }
                            onUpdateConfig(config.copy(checkedSamagriItems = next))
                        }
                    )
                    SmartSuiteFeatureTab.VOICE_BRIEFING -> MorningVoiceBriefingPanel(
                        payload = morningBriefing,
                        briefingHour = config.morningBriefingHour,
                        onSelectBriefingHour = { hr -> onUpdateConfig(config.copy(morningBriefingHour = hr)) }
                    )
                    SmartSuiteFeatureTab.KIDS_STORIES -> KidsStoriesAndQuizPanel(
                        currentMonth = selectedDate.month
                    )
                    SmartSuiteFeatureTab.RANGOLI_STUDIO -> RangoliStudioPanel(
                        style = config.rangoliStyle,
                        palette = config.rangoliPalette,
                        petals = config.rangoliPetals,
                        stencilMode = config.rangoliStencilMode,
                        onChangeStyle = { onUpdateConfig(config.copy(rangoliStyle = it)) },
                        onChangePalette = { onUpdateConfig(config.copy(rangoliPalette = it)) },
                        onChangePetals = { onUpdateConfig(config.copy(rangoliPetals = it)) },
                        onToggleStencil = { onUpdateConfig(config.copy(rangoliStencilMode = it)) }
                    )
                    SmartSuiteFeatureTab.TEMPLE_GUIDE -> TempleDirectoryPanel(
                        activeState = selectedState
                    )
                    SmartSuiteFeatureTab.VRAT_PLANNER -> VratMealPlannerPanel(
                        hydrationGlasses = config.hydrationGlassesToday,
                        checkedGroceryItems = config.checkedGroceryItems,
                        onAdjustHydration = { count -> onUpdateConfig(config.copy(hydrationGlassesToday = count)) },
                        onToggleGrocery = { key ->
                            val next = if (key in config.checkedGroceryItems) {
                                config.checkedGroceryItems - key
                            } else {
                                config.checkedGroceryItems + key
                            }
                            onUpdateConfig(config.copy(checkedGroceryItems = next))
                        }
                    )
                    SmartSuiteFeatureTab.OFFLINE_PACKS -> OfflineRegionalPacksPanel(
                        activeState = selectedState,
                        languageCode = language.code,
                        year = selectedDate.year
                    )
                    SmartSuiteFeatureTab.DIASPORA_TZ -> DiasporaTimeZonePanel(
                        selectedDate = selectedDate,
                        autoDetectTimeZone = config.autoDetectTimeZone,
                        selectedHubId = config.selectedDiasporaHubId,
                        onToggleAutoDetect = { enabled -> onUpdateConfig(config.copy(autoDetectTimeZone = enabled)) },
                        onSelectHub = { hub ->
                            onUpdateConfig(
                                config.copy(
                                    autoDetectTimeZone = false,
                                    selectedDiasporaHubId = hub.id
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}

private fun iconForTab(tab: SmartSuiteFeatureTab): ImageVector = when (tab) {
    SmartSuiteFeatureTab.CALENDAR_SYNC -> Icons.Rounded.CalendarMonth
    SmartSuiteFeatureTab.MUHURAT_CHECK -> Icons.Rounded.EventAvailable
    SmartSuiteFeatureTab.GUIDED_PUJA -> Icons.Rounded.SelfImprovement
    SmartSuiteFeatureTab.VOICE_BRIEFING -> Icons.Rounded.RecordVoiceOver
    SmartSuiteFeatureTab.KIDS_STORIES -> Icons.Rounded.MenuBook
    SmartSuiteFeatureTab.RANGOLI_STUDIO -> Icons.Rounded.Palette
    SmartSuiteFeatureTab.TEMPLE_GUIDE -> Icons.Rounded.TempleHindu
    SmartSuiteFeatureTab.VRAT_PLANNER -> Icons.Rounded.WaterDrop
    SmartSuiteFeatureTab.OFFLINE_PACKS -> Icons.Rounded.Download
    SmartSuiteFeatureTab.DIASPORA_TZ -> Icons.Rounded.Public
}
