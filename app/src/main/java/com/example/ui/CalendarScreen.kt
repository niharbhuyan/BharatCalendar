package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Mic
import android.widget.Toast
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.GreetingCardFestival
import com.example.data.firebase.CalendarEvent
import com.example.data.firebase.FamilyCircle
import com.example.data.firebase.FamilyEventCategory
import com.example.data.firebase.FamilySharedEvent
import com.example.data.local.VratTrackerPrefsState
import androidx.compose.material.icons.rounded.Checklist
import com.example.data.panchang.PanchangAndKundliPdfExporter
import com.example.voice.ParsedVoiceEventCommand
import com.example.data.holidays.AuspiciousDatesDatabase
import com.example.data.holidays.CommunityAuspiciousDate
import com.example.data.holidays.HolidayLocalizationCatalog
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.HolidayVisibilityPreferences
import com.example.data.holidays.IndianCommunity
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.StateHolidayFetchState
import com.example.data.holidays.VisibilityPreset
import com.example.data.holidays.calendarSystem
import com.example.data.holidays.mappedIndianLanguages
import com.example.data.panchang.AppAutoSyncState
import com.example.data.panchang.BudgetItemCategory
import com.example.data.panchang.ChoghadiyaSlot
import com.example.data.panchang.DailyDishaShoolInfo
import com.example.data.panchang.DailyPanchangQuizSet
import com.example.data.panchang.DailySankalpResult
import com.example.data.panchang.FestivalPlanProject
import com.example.data.panchang.FestivalRitualGuide
import com.example.data.panchang.GrahanLiveStatus
import com.example.data.panchang.GuestDietaryPref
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
import com.example.data.panchang.PanchakBhadraGandmoolEngine
import com.example.data.panchang.PanchakBhadraGandmoolReport
import com.example.data.panchang.PanchangLocationPreset
import com.example.data.panchang.PanchangQuizEngine
import com.example.data.panchang.PanchangSuiteEngine
import com.example.data.panchang.PanjikaComparisonMode
import com.example.data.panchang.PanjikaComparisonReport
import com.example.data.panchang.PersonalizedDayScoreReport
import com.example.data.panchang.PitruPakshaYearlySchedule
import com.example.data.panchang.PlanetaryTransitEvent
import com.example.data.panchang.QuizLearningProgress
import com.example.data.panchang.RegionalAlmanacEdition
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.data.panchang.RegionalPanjikaProfile
import com.example.data.panchang.ResolvedLunarAnniversary
import com.example.data.panchang.SankalpProfile
import com.example.data.panchang.ShraddhaPitruPakshaEngine
import com.example.data.panchang.ShubhMuhuratWindow
import com.example.data.panchang.SmartFeaturesAutoState
import com.example.data.panchang.TrackedVratWindow
import com.example.data.panchang.VastuDishaShoolEngine
import com.example.data.panchang.VedicHoroscopeEngine
import com.example.data.panchang.VedicHoroscopeReport
import com.example.data.panchang.VedicRashi
import com.example.data.panchang.VratObservanceEntry
import com.example.data.panchang.VratParanaTrackerEngine
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.localization.LocalDynamicAppStrings
import com.example.localization.LocalRegionalCalendarLabels
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.ui.theme.NationalHolidayGold
import com.example.ui.theme.PersonalEventCrimson
import com.example.ui.theme.RegionalHolidayTeal
import com.example.viewmodel.AiDailyPanchangUiState
import com.example.viewmodel.CalendarDate
import com.example.viewmodel.FirestoreUiState
import com.example.viewmodel.MuhuratCalculatorConfig
import java.util.Calendar

private enum class CalendarFocusMode(val label: String) {
    OVERVIEW("Overview"),
    PUJA_VRAT("Puja & Vrat"),
    ASTRO_TOOLS("Astro & Panchang"),
    FAMILY_EVENTS("Family & Events"),
    ALL("All")
}

@Composable
fun CalendarScreen(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    selectedState: IndianState,
    displayedYear: Int,
    displayedMonth: Int,
    selectedDate: CalendarDate,
    panchang: PanchangInfo,
    monthHolidays: List<HolidayRecord>,
    eventsState: FirestoreUiState<List<CalendarEvent>>,
    isSignedIn: Boolean,
    isSigningIn: Boolean,
    isSyncingCloud: Boolean = false,
    onGoogleSignIn: () -> Unit,
    onSyncCloudNow: () -> Unit = {},
    onSelectDate: (CalendarDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestLocationDetect: () -> Unit,
    onAddOrEditEvent: (
        CalendarEvent?,
        String,
        String?,
        String,
        String?,
        com.example.data.firebase.EventCategory,
        Boolean,
        Int
    ) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onLiveSearchDay: (String) -> Unit,
    onAskCulturalWisdom: (String, com.example.data.ai.CulturalWisdomTopic) -> Unit = { _, _ -> },
    onCreateCardForHoliday: (GreetingCardFestival) -> Unit,
    onOpenOdiaCalendars: () -> Unit = {},
    onOpenRegionalPanjika: () -> Unit = {},
    regionalProfile: RegionalPanjikaProfile = RegionalPanjikaCatalog.forLanguage(language.code),
    activeAlmanac: RegionalAlmanacEdition = regionalProfile.almanacs.first(),
    selectedPanjikasByLanguage: Map<String, String> = emptyMap(),
    appAutoSyncState: AppAutoSyncState = AppAutoSyncState(),
    onSelectLanguage: (String) -> Unit = {},
    onOpenOtherLanguages: () -> Unit = {},
    onSelectPanjika: (String, String) -> Unit = { _, _ -> },
    onOpenAllLanguagesPanjikas: () -> Unit = {},
    aiDailyPanchangState: AiDailyPanchangUiState = AiDailyPanchangUiState.Idle,
    onFetchTodayAiPanchang: () -> Unit = {},
    onFetchAiPanchangForDate: ((CalendarDate) -> Unit)? = null,
    choghadiyaTimeline: List<ChoghadiyaSlot> = emptyList(),
    selectedMuhuratCeremony: MuhuratCeremony = MuhuratCeremony.VIVAH,
    upcomingShubhMuhurats: List<ShubhMuhuratWindow> = emptyList(),
    monthVratObservances: List<VratObservanceEntry> = emptyList(),
    kundaliCompatibility: KundaliDailyCompatibility = PanchangSuiteEngine.computeKundaliCompatibility(
        selectedDate.year,
        selectedDate.month,
        selectedDate.day,
        VedicRashi.MESHA,
        0,
        language,
        selectedState
    ),
    checkedSamagriIds: Set<String> = emptySet(),
    onSelectMuhuratCeremony: (MuhuratCeremony) -> Unit = {},
    onUpdateKundaliProfile: (Int, Int) -> Unit = { _, _ -> },
    onToggleSamagriItemChecked: (String) -> Unit = {},
    onExport4kWallCalendar: (WallCalendarExportFormat) -> Unit = {},
    dailyPanchangNotificationsEnabled: Boolean = true,
    dailyPanchangNotificationHour: Int = 6,
    abhijitPushEnabled: Boolean = true,
    auspiciousPushLeadMinutes: Int = 15,
    isSendingAbhijitPush: Boolean = false,
    onToggleAbhijitPush: (Boolean) -> Unit = {},
    onTriggerAbhijitPushNow: () -> Unit = {},
    isSendingDailyPanchangNotification: Boolean = false,
    onToggleDailyPanchangNotifications: (Boolean) -> Unit = {},
    onTriggerDailyPanchangNotificationNow: () -> Unit = {},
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
    allStateHolidays: List<HolidayRecord> = monthHolidays,
    hiddenHolidaysCount: Int = 0,
    stateHolidayFetchState: StateHolidayFetchState = StateHolidayFetchState(),
    holidayVisibilityPrefs: HolidayVisibilityPreferences = HolidayVisibilityPreferences(),
    onStateChange: (IndianState) -> Unit = {},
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
    currentDatePanchang: PanchangInfo = panchang,
    panchangUseLiveMoment: Boolean = false,
    onTogglePanchangLiveMomentMode: (Boolean) -> Unit = {},
    onSelectPanchangLocationPreset: (PanchangLocationPreset) -> Unit = {},
    onSetCustomPanchangLocation: (Double, Double, String, IndianState) -> Unit = { _, _, _, _ -> },
    muhuratCalculatorConfig: MuhuratCalculatorConfig = MuhuratCalculatorConfig(ceremony = selectedMuhuratCeremony, startDate = selectedDate),
    calculatedShubhMuhurats: List<MuhuratCalculationResult> = emptyList(),
    onShiftMuhuratStartDateDays: (Int) -> Unit = {},
    onResetMuhuratStartDateToday: () -> Unit = {},
    onSelectMuhuratScanDays: (Int) -> Unit = {},
    onSelectMuhuratTimePreference: (MuhuratTimePreference) -> Unit = {},
    onToggleMuhuratPersonalMatch: (Boolean) -> Unit = {},
    selectedCommunity: IndianCommunity = IndianCommunity.ALL_COMMUNITIES,
    communityAuspiciousDates: List<CommunityAuspiciousDate> = emptyList(),
    onSaveCommunityAuspiciousReminder: (CommunityAuspiciousDate) -> Unit = {},
    vratWindows: List<TrackedVratWindow> = emptyList(),
    vratTrackerPrefs: VratTrackerPrefsState = VratTrackerPrefsState(),
    onToggleVratCompleted: (String) -> Unit = {},
    onToggleVratRitualStep: (String, Int) -> Unit = { _, _ -> },
    onToggleVratAutoSync: (Boolean) -> Unit = {},
    onScheduleVratParanaReminder: (TrackedVratWindow) -> Unit = {},
    familyCircles: List<FamilyCircle> = emptyList(),
    selectedFamilyCircle: FamilyCircle? = null,
    familyCircleEvents: List<FamilySharedEvent> = emptyList(),
    isFamilyCircleBusy: Boolean = false,
    onSelectFamilyCircle: (String) -> Unit = {},
    onCreateFamilyCircle: (String, String?) -> Unit = { _, _ -> },
    onJoinFamilyCircleByCode: (String) -> Unit = {},
    onAddFamilySharedEvent: (String, String, String?, FamilyEventCategory, String?, String?) -> Unit = { _, _, _, _, _, _ -> },
    onToggleFamilyEventCompleted: (FamilySharedEvent) -> Unit = {},
    onDeleteFamilySharedEvent: (FamilySharedEvent) -> Unit = {},
    onLeaveOrDeleteFamilyCircle: (FamilyCircle) -> Unit = {},
    onSyncFamilyEventToReminders: (FamilySharedEvent) -> Unit = {},
    personalizedDayScore: PersonalizedDayScoreReport? = null,
    smartFeaturesAutoState: SmartFeaturesAutoState = SmartFeaturesAutoState(),
    panchakBhadraReport: PanchakBhadraGandmoolReport = PanchakBhadraGandmoolEngine.computeReport(
        startYear = selectedDate.year,
        startMonthOneBased = selectedDate.month,
        startDay = selectedDate.day,
        daysToScan = 30,
        language = language,
        state = selectedState
    ),
    panchakBhadraAlertsEnabled: Boolean = true,
    onTogglePanchakBhadraAlerts: (Boolean) -> Unit = {},
    pitruScheduleYear: Int = selectedDate.year,
    pitruPakshaSchedule: PitruPakshaYearlySchedule = ShraddhaPitruPakshaEngine.computeScheduleForYear(
        targetYear = selectedDate.year,
        referenceYear = selectedDate.year,
        referenceMonthOneBased = selectedDate.month,
        referenceDay = selectedDate.day,
        language = language,
        state = selectedState
    ),
    checkedTarpanStepIds: Set<String> = emptySet(),
    onSelectPitruScheduleYear: (Int) -> Unit = {},
    onToggleTarpanStep: (String) -> Unit = {},
    festivalPlanProjects: List<FestivalPlanProject> = emptyList(),
    onCreateFestivalPlan: (FestivalPlanProject) -> Unit = {},
    onAddFestivalBudgetItem: (String, String, BudgetItemCategory, Int, String) -> Unit = { _, _, _, _, _ -> },
    onToggleFestivalBudgetItem: (String, String) -> Unit = { _, _ -> },
    onDeleteFestivalBudgetItem: (String, String) -> Unit = { _, _ -> },
    onAddFestivalGuest: (String, String, Int, GuestDietaryPref, String) -> Unit = { _, _, _, _, _ -> },
    onCycleFestivalGuestStatus: (String, String) -> Unit = { _, _ -> },
    onDeleteFestivalGuest: (String, String) -> Unit = { _, _ -> },
    dailyQuizSet: DailyPanchangQuizSet = PanchangQuizEngine.generateDailyQuiz(
        year = selectedDate.year,
        monthOneBased = selectedDate.month,
        day = selectedDate.day,
        panchang = currentDatePanchang,
        upcomingHolidays = allStateHolidays,
        state = selectedState,
        language = language,
        useNativeNumerals = useNativeNumerals
    ),
    quizProgress: QuizLearningProgress = QuizLearningProgress(),
    onSubmitQuizAnswer: (Int, Int, Int, Boolean) -> Unit = { _, _, _, _ -> },
    onOpenChoghadiyaHora: () -> Unit = {},
    onOpenKundliMatching: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalCalendarStrings.current
    val dynamicStrings = LocalDynamicAppStrings.current
    val ultraHd4k = LocalUltraHd4kConfig.current
    val haptics = LocalHapticFeedback.current
    val themePrefs by com.example.ui.theme.ThemePreferenceStore.state.collectAsStateWithLifecycle()
    val mainListState = rememberLazyListState()
    var activeFocus by rememberSaveable { mutableStateOf(CalendarFocusMode.OVERVIEW) }
    var aartiPlayNonce by remember { mutableIntStateOf(0) }
    val isFabExpanded by remember {
        derivedStateOf { mainListState.firstVisibleItemIndex == 0 && mainListState.firstVisibleItemScrollOffset < 80 }
    }

    var showEditor by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var prefilledVoiceCommand by remember { mutableStateOf<ParsedVoiceEventCommand?>(null) }
    var showVisibilitySheet by remember { mutableStateOf(false) }
    var showCalendarStateDialog by remember { mutableStateOf(false) }
    var showIcsExportDialog by remember { mutableStateOf(false) }
    var activeRitualGuide by remember { mutableStateOf<FestivalRitualGuide?>(null) }
    var activeCulturalHoliday by remember { mutableStateOf<HolidayRecord?>(null) }
    var activeSharePayload by remember { mutableStateOf<FestivalSharePayload?>(null) }
    var activeShareCardFestival by remember { mutableStateOf<GreetingCardFestival?>(null) }

    val allEvents = (eventsState as? FirestoreUiState.Success)?.data.orEmpty()
    val selectedDayIso = selectedDate.toIso()
    val dayEvents = remember(allEvents, selectedDayIso) {
        allEvents.filter { it.dateIso == selectedDayIso }
    }
    val dayHolidays = remember(monthHolidays, selectedDate) {
        monthHolidays.filter {
            it.year == selectedDate.year && it.month == selectedDate.month && it.day == selectedDate.day
        }
    }
    val dayAuspiciousDates = remember(selectedDate, language.code) {
        AuspiciousDatesDatabase.auspiciousDatesForDay(
            year = selectedDate.year,
            monthOneBased = selectedDate.month,
            day = selectedDate.day,
            languageCode = language.code
        )
    }
    val dayCommunityAuspiciousDates = remember(communityAuspiciousDates, selectedDate) {
        communityAuspiciousDates.filter {
            it.year == selectedDate.year && it.month == selectedDate.month && it.day == selectedDate.day
        }
    }

    val holidaysByDay = remember(monthHolidays) { monthHolidays.groupBy { it.day } }
    val eventsByDayInMonth = remember(allEvents, displayedYear, displayedMonth) {
        val prefix = "%04d-%02d-".format(displayedYear, displayedMonth)
        allEvents.filter { it.dateIso.startsWith(prefix) }
            .groupBy { it.dateIso.substring(8, 10).toIntOrNull() ?: -1 }
    }

    val monthName = language.months.getOrElse(displayedMonth - 1) { "Month" }
    val formattedYear = language.formatNumber(displayedYear, useNativeNumerals)
    val today = remember { CalendarDate.today() }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingActionButton(
                    onClick = {
                        if (themePrefs.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        showVoiceDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.testTag("voice_add_event_fab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = dynamicStrings.voiceAddEventLabel
                    )
                }

                ExtendedFloatingActionButton(
                    expanded = isFabExpanded,
                    onClick = {
                        if (themePrefs.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        editingEvent = null
                        prefilledVoiceCommand = null
                        showEditor = true
                    },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = strings.addEvent) },
                    text = { Text(strings.addEvent) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_event_fab")
                )
            }
        }
    ) { innerPadding ->
        val bannerSection: @Composable () -> Unit = {
            LiveCelestialHeroCard(
                language = language,
                useNativeNumerals = useNativeNumerals,
                selectedState = selectedState,
                displayedYear = displayedYear,
                displayedMonth = displayedMonth,
                selectedDay = selectedDate.day,
                panchang = panchang,
                regionalProfile = regionalProfile,
                activeAlmanac = activeAlmanac,
                selectedPanjikasByLanguage = selectedPanjikasByLanguage,
                appAutoSyncState = appAutoSyncState,
                onJumpToToday = onJumpToToday,
                onSelectLanguage = onSelectLanguage,
                onOpenOtherLanguages = onOpenOtherLanguages,
                onRequestLocationDetect = onRequestLocationDetect,
                onSelectPanjika = onSelectPanjika,
                onOpenAllLanguagesPanjikas = onOpenAllLanguagesPanjikas,
                onOpenRegionalPanjika = onOpenRegionalPanjika,
                onOpenOdiaCalendars = onOpenOdiaCalendars
            )
        }

        val calendarGridCard: @Composable () -> Unit = {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(displayedYear, displayedMonth, themePrefs.hapticsEnabled) {
                            var accumulatedDrag = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { accumulatedDrag = 0f },
                                onHorizontalDrag = { _, dragAmount -> accumulatedDrag += dragAmount },
                                onDragEnd = {
                                    if (accumulatedDrag > 90f) {
                                        if (themePrefs.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onPreviousMonth()
                                    } else if (accumulatedDrag < -90f) {
                                        if (themePrefs.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onNextMonth()
                                    }
                                    accumulatedDrag = 0f
                                }
                            )
                        }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            FilledTonalIconButton(
                                onClick = {
                                    if (themePrefs.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onPreviousMonth()
                                },
                                modifier = Modifier.testTag("prev_month_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = dynamicStrings.previousMonthDesc
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$monthName $formattedYear",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${panchang.hinduMasaName} · ${strings.vikramSamvatLabel} ${
                                        language.formatNumber(panchang.vikramSamvat, useNativeNumerals)
                                    }",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            FilledTonalIconButton(
                                onClick = {
                                    if (themePrefs.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onNextMonth()
                                },
                                modifier = Modifier.testTag("next_month_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = dynamicStrings.nextMonthDesc
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Weekday Headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            language.weekdaysShort.forEachIndexed { idx, dayName ->
                                Text(
                                    text = dayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (idx == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Animated Month Matrix with Spring Day Selection
                        AnimatedContent(
                            targetState = displayedYear * 100 + displayedMonth,
                            transitionSpec = {
                                val direction = if (targetState >= initialState) 1 else -1
                                (fadeIn(tween(180)) + slideInHorizontally(tween(220)) { it / 6 * direction })
                                    .togetherWith(fadeOut(tween(130)) + slideOutHorizontally(tween(180)) { -it / 6 * direction })
                            },
                            label = "calendar_month_transition"
                        ) { monthKey ->
                            val animYear = monthKey / 100
                            val animMonth = monthKey % 100
                            val cells = remember(animYear, animMonth) {
                                buildMonthCells(animYear, animMonth)
                            }
                            Column {
                                cells.chunked(7).forEach { week ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    ) {
                                        week.forEach { dayNumber ->
                                            if (dayNumber == null) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                )
                                            } else {
                                                val isSelected = selectedDate.year == animYear &&
                                                    selectedDate.month == animMonth &&
                                                    selectedDate.day == dayNumber
                                                val isToday = today.year == animYear &&
                                                    today.month == animMonth &&
                                                    today.day == dayNumber
                                                val dayHolList = holidaysByDay[dayNumber].orEmpty()
                                                val hasPanIndia = dayHolList.any { it.isPanIndia() }
                                                val hasRegional = dayHolList.any { !it.isPanIndia() }
                                                val hasPersonal = !eventsByDayInMonth[dayNumber].isNullOrEmpty()
                                                val tileScale by animateFloatAsState(
                                                    targetValue = if (isSelected) 1.05f else 1f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    ),
                                                    label = "day_tile_scale"
                                                )

                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                        .padding(2.dp)
                                                        .graphicsLayer {
                                                            scaleX = tileScale
                                                            scaleY = tileScale
                                                        }
                                                        .clip(RoundedCornerShape(13.dp))
                                                        .background(
                                                            when {
                                                                isSelected -> MaterialTheme.colorScheme.primary
                                                                isToday -> MaterialTheme.colorScheme.secondaryContainer
                                                                dayHolList.isNotEmpty() -> MaterialTheme.colorScheme.surfaceContainerLow
                                                                else -> Color.Transparent
                                                            }
                                                        )
                                                        .then(
                                                            if (isToday && !isSelected) {
                                                                Modifier.border(
                                                                    1.5.dp,
                                                                    MaterialTheme.colorScheme.secondary,
                                                                    RoundedCornerShape(13.dp)
                                                                )
                                                            } else Modifier
                                                        )
                                                        .clickable {
                                                            if (themePrefs.hapticsEnabled) {
                                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            }
                                                            onSelectDate(CalendarDate(animYear, animMonth, dayNumber))
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center
                                                    ) {
                                                        Text(
                                                            text = language.formatNumber(dayNumber, useNativeNumerals),
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = if (isSelected || isToday || dayHolList.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
                                                            color = when {
                                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                                isToday -> MaterialTheme.colorScheme.onSecondaryContainer
                                                                else -> MaterialTheme.colorScheme.onSurface
                                                            }
                                                        )
                                                        if (hasPanIndia || hasRegional || hasPersonal) {
                                                            Row(
                                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                                modifier = Modifier.padding(top = 2.dp)
                                                            ) {
                                                                if (hasPanIndia) {
                                                                    MarkerDot(if (isSelected) Color.White else NationalHolidayGold)
                                                                }
                                                                if (hasRegional) {
                                                                    MarkerDot(if (isSelected) Color(0xFF99F6E4) else RegionalHolidayTeal)
                                                                }
                                                                if (hasPersonal) {
                                                                    MarkerDot(if (isSelected) Color(0xFFFDE68A) else PersonalEventCrimson)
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

                        Spacer(Modifier.height(10.dp))

                        // Legend Row + Subtle Swipe Discovery Cue
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            LegendItem(color = NationalHolidayGold, label = strings.legendNational)
                            LegendItem(color = RegionalHolidayTeal, label = strings.legendRegional)
                            LegendItem(color = PersonalEventCrimson, label = strings.legendPersonal)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = dynamicStrings.swipeMonthHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${selectedState.displayName} · ${
                                    language.formatNumber(holidayVisibilityPrefs.visibleReligions.size, useNativeNumerals)
                                }/${
                                    language.formatNumber(HolidayReligion.entries.size, useNativeNumerals)
                                } ${dynamicStrings.traditionsWord}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = { showVisibilitySheet = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("calendar_festival_visibility_button")
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (hiddenHolidaysCount > 0) {
                                        "${dynamicStrings.festivalVisibilityLabel} (${
                                            language.formatNumber(hiddenHolidaysCount, useNativeNumerals)
                                        })"
                                    } else {
                                        dynamicStrings.festivalVisibilityLabel
                                    },
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
        }

        val exportTodayPanchangPdf: () -> Unit = {
            PanchangAndKundliPdfExporter.exportAndShareDailyPanchangPdf(
                context = context,
                panchang = panchang,
                choghadiyaSlots = choghadiyaTimeline,
                personalScore = personalizedDayScore,
                dailySankalp = dailySankalp,
                language = language,
                state = selectedState,
                almanacName = activeAlmanac.nativeName
            ).onFailure { err ->
                Toast.makeText(
                    context,
                    "Unable to export Panchang PDF: ${err.localizedMessage ?: "error"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val detailItems: LazyListScope.() -> Unit = {
            if (activeFocus == CalendarFocusMode.OVERVIEW || activeFocus == CalendarFocusMode.ALL) {
                item(key = "home_choghadiya_brahma_countdown_widget") {
                    HomeChoghadiyaBrahmaCountdownWidget(
                        selectedState = selectedState,
                        panchang = panchang,
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        onOpenChoghadiyaPlanner = onOpenChoghadiyaHora
                    )
                }
                item(key = "morning_routine_hub_card") {
                    MorningRoutineHubCard(
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        selectedDate = selectedDate,
                        selectedState = selectedState,
                        panchang = panchang,
                        choghadiyaTimeline = choghadiyaTimeline,
                        personalizedDayScore = personalizedDayScore,
                        holidaysToday = dayHolidays,
                        smartFeaturesAutoState = smartFeaturesAutoState,
                        onPlayMorningAarti = {
                            aartiPlayNonce += 1
                            if (activeFocus != CalendarFocusMode.ALL) {
                                activeFocus = CalendarFocusMode.PUJA_VRAT
                            }
                        },
                        onExportPanchangPdf = exportTodayPanchangPdf,
                        onOpenChoghadiyaPlanner = onOpenChoghadiyaHora
                    )
                }
                item(key = "home_daily_horoscope_card") {
                    HomeDailyHoroscopeCard(
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        report = horoscopeReport,
                        autoState = horoscopeAutoState,
                        onSelectRashi = onSelectHoroscopeRashi,
                        onRefreshNow = onRefreshHoroscopeNow,
                        onOpenFullHoroscope = {
                            if (activeFocus != CalendarFocusMode.ALL) {
                                activeFocus = CalendarFocusMode.ASTRO_TOOLS
                            }
                        },
                        onOpenKundliMatching = onOpenKundliMatching
                    )
                }
                item(key = "home_muhurat_and_reminders_card") {
                    HomeMuhuratAndRemindersCard(
                        selectedDate = selectedDate,
                        selectedState = selectedState,
                        panchang = panchang,
                        language = language,
                        almanacName = activeAlmanac.nativeName,
                        userRashi = kundaliCompatibility.userRashi,
                        userNakshatraIndex = kundaliCompatibility.userNakshatraIndex,
                        muhuratConfig = muhuratCalculatorConfig,
                        calculatedMuhurats = calculatedShubhMuhurats,
                        onSelectMuhuratCeremony = onSelectMuhuratCeremony,
                        onShiftMuhuratStartDateDays = onShiftMuhuratStartDateDays,
                        onResetMuhuratStartDateToday = onResetMuhuratStartDateToday,
                        onSelectMuhuratScanDays = onSelectMuhuratScanDays,
                        onSelectMuhuratTimePreference = onSelectMuhuratTimePreference,
                        onToggleMuhuratPersonalMatch = onToggleMuhuratPersonalMatch,
                        onUpdateKundaliProfile = onUpdateKundaliProfile,
                        onJumpToDateIso = { iso ->
                            val parts = iso.split("-")
                            val y = parts.getOrNull(0)?.toIntOrNull()
                            val m = parts.getOrNull(1)?.toIntOrNull()
                            val d = parts.getOrNull(2)?.toIntOrNull()
                            if (y != null && m != null && d != null) {
                                onSelectDate(CalendarDate(y, m, d))
                            }
                        },
                        onSaveMuhuratReminder = { result ->
                            val category = when (result.ceremony) {
                                MuhuratCeremony.BUSINESS_LAUNCH -> com.example.data.firebase.EventCategory.WORK
                                MuhuratCeremony.VIVAH, MuhuratCeremony.GRIHA_PRAVESH -> com.example.data.firebase.EventCategory.FAMILY
                                else -> com.example.data.firebase.EventCategory.VRAT
                            }
                            val topSlot = result.auspiciousSlots.firstOrNull()?.timeRangeLabel ?: result.abhijitWindow
                            onAddOrEditEvent(
                                null,
                                "${result.ceremony.title} Muhurat (${result.grade.label})",
                                "${result.tithiSummary} · ${result.nakshatraSummary} · Best Window: $topSlot · Avoid Rahu Kaal ${result.avoidRahuKaal}",
                                result.dateIso,
                                topSlot,
                                category,
                                true,
                                1
                            )
                        },
                        onAskAboutMuhurat = { prompt ->
                            onAskCulturalWisdom(prompt, com.example.data.ai.CulturalWisdomTopic.PANCHANG)
                        }
                    )
                }
                item(key = "vrat_fasting_diet_guide_card") {
                    VratFastingDietGuideCard(
                        selectedDate = selectedDate,
                        panchang = panchang,
                        vratWindows = vratWindows,
                        checkedIngredientIds = checkedRecipeIngredientIds,
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        onToggleIngredient = onToggleRecipeIngredient,
                        onJumpToDate = onSelectDate
                    )
                }
                item(key = "vedic_mantra_stotra_player_card") {
                    VedicMantraStotraPlayerCard(
                        selectedDate = selectedDate,
                        panchang = panchang,
                        todayHolidays = dayHolidays,
                        language = language,
                        useNativeNumerals = useNativeNumerals
                    )
                }
                item(key = "temple_heritage_locator_card") {
                    TempleHeritageLocatorCard(
                        panchang = panchang,
                        selectedState = selectedState,
                        language = language,
                        useNativeNumerals = useNativeNumerals
                    )
                }
                item(key = "smart_lifestyle_suite_host") {
                    val userEventsList = (eventsState as? FirestoreUiState.Success)?.data.orEmpty()
                    com.example.ui.features.SmartLifestyleSuiteHost(
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        selectedState = selectedState,
                        selectedDate = selectedDate,
                        panchang = panchang,
                        horoscopeReport = horoscopeReport,
                        todayHolidays = dayHolidays,
                        upcomingHolidays = monthHolidays,
                        upcomingMuhurats = upcomingShubhMuhurats,
                        userEvents = userEventsList,
                        lunarAnniversaries = lunarAnniversaries
                    )
                }
                item(key = "panchang_quiz_card_item") {
                    PanchangQuizCard(
                        quizSet = dailyQuizSet,
                        progress = quizProgress,
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        onSubmitAnswer = onSubmitQuizAnswer
                    )
                }
            }

            item(key = "calendar_focus_pills") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalendarFocusMode.entries.forEach { mode ->
                        FilterChip(
                            selected = activeFocus == mode,
                            onClick = { activeFocus = mode },
                            label = { Text(mode.label, maxLines = 1) },
                            modifier = Modifier.testTag("calendar_focus_pill_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            // Dedicated Daily Panchang Component (Tithi, Nakshatra, Yoga, Karana, Solar timings)
            if (activeFocus == CalendarFocusMode.OVERVIEW ||
                activeFocus == CalendarFocusMode.ASTRO_TOOLS ||
                activeFocus == CalendarFocusMode.ALL
            ) {
                item {
                    DailyPanchangCard(
                    selectedDate = selectedDate,
                    panchang = panchang,
                    currentDatePanchang = currentDatePanchang,
                    selectedState = selectedState,
                    useLiveMomentMode = panchangUseLiveMoment,
                    onToggleLiveMomentMode = onTogglePanchangLiveMomentMode,
                    onSelectLocationPreset = onSelectPanchangLocationPreset,
                    onSetCustomLocation = onSetCustomPanchangLocation,
                    language = language,
                    useNativeNumerals = useNativeNumerals,
                    onRefreshLocation = onRequestLocationDetect,
                    onLiveSearchPanchang = {
                        onLiveSearchDay(
                            "Exact Hindu Panchang (Tithi, Nakshatra, Yoga, Karana, Sunrise/Sunset) and regional Indian holidays for ${selectedDate.toIso()} in ${panchang.locationLabel}"
                        )
                    },
                    regionalProfile = regionalProfile,
                    activeAlmanac = activeAlmanac,
                    appAutoSyncState = appAutoSyncState,
                    onOpenRegionalPanjika = onOpenRegionalPanjika,
                    onAskCulturalWisdom = {
                        onAskCulturalWisdom(
                            "Explain the spiritual, cultural, and astronomical significance of today's Panchang: ${panchang.tithiName} (${panchang.pakshaName}), ${panchang.nakshatraName} Nakshatra, ${panchang.yogaName} Yoga, and ${panchang.karanaName} Karana in ${panchang.hinduMasaName}.",
                            com.example.data.ai.CulturalWisdomTopic.PANCHANG
                        )
                    },
                    aiDailyPanchangState = aiDailyPanchangState,
                    onFetchTodayAiPanchang = onFetchTodayAiPanchang,
                    onFetchAiPanchangForDate = onFetchAiPanchangForDate,
                    dailyPanchangNotificationsEnabled = dailyPanchangNotificationsEnabled,
                    dailyPanchangNotificationHour = dailyPanchangNotificationHour,
                    isSendingDailyPanchangNotification = isSendingDailyPanchangNotification,
                    onToggleDailyPanchangNotifications = onToggleDailyPanchangNotifications,
                    onTriggerDailyPanchangNotificationNow = onTriggerDailyPanchangNotificationNow,
                    onStepDateDays = { deltaDays ->
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.YEAR, selectedDate.year)
                            set(Calendar.MONTH, selectedDate.month - 1)
                            set(Calendar.DAY_OF_MONTH, selectedDate.day)
                            add(Calendar.DAY_OF_MONTH, deltaDays)
                        }
                        onSelectDate(
                            CalendarDate(
                                year = cal.get(Calendar.YEAR),
                                month = cal.get(Calendar.MONTH) + 1,
                                day = cal.get(Calendar.DAY_OF_MONTH)
                            )
                        )
                    },
                    onJumpToToday = onJumpToToday,
                    onSelectLanguage = onSelectLanguage,
                    onOpenAllLanguages = onOpenOtherLanguages,
                    todayFestivals = dayHolidays,
                    activeChoghadiya = choghadiyaTimeline.firstOrNull { it.isCurrentActive },
                    abhijitPushEnabled = abhijitPushEnabled,
                    auspiciousPushLeadMinutes = auspiciousPushLeadMinutes,
                    isSendingAbhijitPush = isSendingAbhijitPush,
                    onToggleAbhijitPush = onToggleAbhijitPush,
                    onTriggerAbhijitPushNow = onTriggerAbhijitPushNow
                    )
                }
            }

            if (personalizedDayScore != null &&
                (activeFocus == CalendarFocusMode.OVERVIEW ||
                    activeFocus == CalendarFocusMode.ASTRO_TOOLS ||
                    activeFocus == CalendarFocusMode.ALL)
            ) {
                item(key = "personalized_day_score_overlay") {
                    PersonalDayScoreCard(report = personalizedDayScore)
                }
            }

            if (lunarAnniversaries.isNotEmpty() &&
                (activeFocus == CalendarFocusMode.OVERVIEW ||
                    activeFocus == CalendarFocusMode.PUJA_VRAT ||
                    activeFocus == CalendarFocusMode.FAMILY_EVENTS ||
                    activeFocus == CalendarFocusMode.ALL)
            ) {
                item(key = "lunar_tithi_upcoming_banner") {
                    LunarTithiUpcomingBanner(
                        anniversaries = lunarAnniversaries,
                        lastSyncedDateIso = smartFeaturesAutoState.lastSyncedDateIso
                    )
                }
            }

            if (activeFocus == CalendarFocusMode.OVERVIEW ||
                activeFocus == CalendarFocusMode.FAMILY_EVENTS ||
                activeFocus == CalendarFocusMode.ALL
            ) {
                item(key = "calendar_quick_ics_export") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { showIcsExportDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("calendar_export_ics_button")
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export .ics", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        FilledTonalButton(
                            onClick = exportTodayPanchangPdf,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("calendar_export_panchang_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Panchang PDF", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Panchak, Bhadra & Gandmool Alert Tracker (shown on Overview, Astro, Puja, and All)
            if (activeFocus == CalendarFocusMode.OVERVIEW ||
                activeFocus == CalendarFocusMode.ASTRO_TOOLS ||
                activeFocus == CalendarFocusMode.PUJA_VRAT ||
                activeFocus == CalendarFocusMode.ALL
            ) {
                item(key = "panchak_bhadra_gandmool_card_item") {
                    PanchakBhadraGandmoolCard(
                        report = panchakBhadraReport,
                        autoAlertsEnabled = panchakBhadraAlertsEnabled,
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        onToggleAutoAlerts = onTogglePanchakBhadraAlerts,
                        onJumpToDate = onSelectDate
                    )
                }
            }

            // D3-Scale Moon Phase & Synodic Lunar Month Calendar Visualizer
            if (activeFocus == CalendarFocusMode.ASTRO_TOOLS || activeFocus == CalendarFocusMode.ALL) {
                item(key = "celestial_sky_compass_card_item") {
                    CelestialSkyCompassCard(
                        selectedDate = selectedDate,
                        latitude = panchang.latitude,
                        longitude = panchang.longitude,
                        locationLabel = panchang.locationLabel,
                        language = language,
                        useNativeNumerals = useNativeNumerals
                    )
                }
                item {
                    LunarPhaseCycleComponent(
                        selectedDate = selectedDate,
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        selectedState = selectedState,
                        onSelectDate = onSelectDate
                    )
                }

                // Comprehensive Auto-Updated Panchang Suite (Choghadiya, Shubh Muhurat, Vrat Parana, Kundali, 4K Wall Print)
                item {
                    PanchangSuiteCard(
                    language = language,
                    selectedDate = selectedDate,
                    choghadiyaSlots = choghadiyaTimeline,
                    selectedCeremony = selectedMuhuratCeremony,
                    upcomingMuhurats = upcomingShubhMuhurats,
                    monthVratObservances = monthVratObservances,
                    kundaliCompatibility = kundaliCompatibility,
                    onSelectCeremony = onSelectMuhuratCeremony,
                    onUpdateKundaliProfile = onUpdateKundaliProfile,
                    onJumpToDate = onSelectDate,
                    onScheduleVratReminder = { vrat ->
                        onAddOrEditEvent(
                            null,
                            vrat.localizedTitle,
                            "${vrat.paranaWindowIst} · ${vrat.vratKathaSummary}",
                            vrat.dateIso,
                            vrat.paranaWindowIst,
                            com.example.data.firebase.EventCategory.VRAT,
                            true,
                            1
                        )
                    },
                    onAskAiAboutItem = { prompt ->
                        onAskCulturalWisdom(prompt, com.example.data.ai.CulturalWisdomTopic.PANCHANG)
                    },
                    onExport4kWallCalendar = onExport4kWallCalendar,
                    lunarAnniversaries = lunarAnniversaries,
                    onAddLunarAnniversary = onAddLunarAnniversary,
                    onDeleteLunarAnniversary = onDeleteLunarAnniversary,
                    onSyncLunarAnniversaryReminder = onSyncLunarAnniversaryReminder,
                    dailySankalp = dailySankalp,
                    sankalpProfile = sankalpProfile,
                    japamalaState = japamalaState,
                    onUpdateSankalpProfile = onUpdateSankalpProfile,
                    onIncrementJapamalaBead = onIncrementJapamalaBead,
                    onResetJapamalaBeads = onResetJapamalaBeads,
                    onSelectJapamalaMantra = onSelectJapamalaMantra,
                    grahanStatuses = grahanStatuses,
                    planetaryTransits = planetaryTransits,
                    panjikaComparisonMode = panjikaComparisonMode,
                    panjikaComparisonReport = panjikaComparisonReport,
                    onSelectPanjikaComparisonMode = onSelectPanjikaComparisonMode,
                    displayedYear = displayedYear,
                    selectedState = selectedState,
                    favoriteBabyNameIds = favoriteBabyNameIds,
                    onToggleFavoriteBabyName = onToggleFavoriteBabyName,
                    liveTempleStatuses = liveTempleStatuses,
                    todayDishaShool = todayDishaShool,
                    numerologyDob = numerologyDob,
                    onUpdateNumerologyDob = onUpdateNumerologyDob,
                    checkedRecipeIngredientIds = checkedRecipeIngredientIds,
                    onToggleRecipeIngredient = onToggleRecipeIngredient,
                    longWeekendOpportunities = longWeekendOpportunities,
                    onSaveLongWeekendToCalendar = onSaveLongWeekendToCalendar,
                    horoscopeReport = horoscopeReport,
                    selectedHoroscopePeriod = selectedHoroscopePeriod,
                    horoscopeAutoState = horoscopeAutoState,
                    onSelectHoroscopeRashi = onSelectHoroscopeRashi,
                    onSelectHoroscopePeriod = onSelectHoroscopePeriod,
                    onToggleHoroscopeAutoUpdate = onToggleHoroscopeAutoUpdate,
                    onRefreshHoroscopeNow = onRefreshHoroscopeNow,
                    muhuratConfig = muhuratCalculatorConfig,
                    calculatedMuhurats = calculatedShubhMuhurats,
                    panchangLocationLabel = panchang.locationLabel,
                    panchangCoordinatesLabel = panchang.coordinatesLabel,
                    panchangAlmanacName = activeAlmanac.nativeName,
                    onShiftMuhuratStartDateDays = onShiftMuhuratStartDateDays,
                    onResetMuhuratStartDateToday = onResetMuhuratStartDateToday,
                    onSelectMuhuratScanDays = onSelectMuhuratScanDays,
                    onSelectMuhuratTimePreference = onSelectMuhuratTimePreference,
                    onToggleMuhuratPersonalMatch = onToggleMuhuratPersonalMatch,
                    onSaveMuhuratReminder = { result ->
                        val category = when (result.ceremony) {
                            MuhuratCeremony.BUSINESS_LAUNCH -> com.example.data.firebase.EventCategory.WORK
                            MuhuratCeremony.VIVAH, MuhuratCeremony.GRIHA_PRAVESH -> com.example.data.firebase.EventCategory.FAMILY
                            else -> com.example.data.firebase.EventCategory.VRAT
                        }
                        val topSlot = result.auspiciousSlots.firstOrNull()?.timeRangeLabel ?: result.abhijitWindow
                        onAddOrEditEvent(
                            null,
                            "${result.ceremony.title} Muhurat (${result.grade.label})",
                            "${result.tithiSummary} · ${result.nakshatraSummary} · Best Window: $topSlot · Avoid Rahu Kaal ${result.avoidRahuKaal}",
                            result.dateIso,
                            topSlot,
                            category,
                            true,
                            1
                        )
                    }
                )
                }
            }

            if (activeFocus == CalendarFocusMode.PUJA_VRAT || activeFocus == CalendarFocusMode.ALL) {
                item(key = "devotional_aarti_player_card") {
                    DevotionalAartiPlayerCard(
                        language = language,
                        selectedDate = selectedDate,
                        holidaysToday = dayHolidays,
                        smartFeaturesAutoState = smartFeaturesAutoState,
                        externalPlayNonce = aartiPlayNonce
                    )
                }

                // Vrat (Fasting) & Parana Live Countdown Tracker
                item(key = "vrat_parana_tracker_card") {
                    VratParanaTrackerCard(
                        vratWindows = vratWindows,
                        trackerState = vratTrackerPrefs,
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        onToggleVratCompleted = onToggleVratCompleted,
                        onToggleRitualStep = onToggleVratRitualStep,
                        onToggleAutoSyncReminders = onToggleVratAutoSync,
                        onScheduleParanaNotification = onScheduleVratParanaReminder,
                        onJumpToDate = onSelectDate
                    )
                }
                if (activeFocus == CalendarFocusMode.PUJA_VRAT) {
                    item(key = "vrat_fasting_diet_guide_card") {
                        VratFastingDietGuideCard(
                            selectedDate = selectedDate,
                            panchang = panchang,
                            vratWindows = vratWindows,
                            checkedIngredientIds = checkedRecipeIngredientIds,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            onToggleIngredient = onToggleRecipeIngredient,
                            onJumpToDate = onSelectDate
                        )
                    }
                    item(key = "vedic_mantra_stotra_player_card") {
                        VedicMantraStotraPlayerCard(
                            selectedDate = selectedDate,
                            panchang = panchang,
                            todayHolidays = dayHolidays,
                            language = language,
                            useNativeNumerals = useNativeNumerals
                        )
                    }
                    item(key = "temple_heritage_locator_card") {
                        TempleHeritageLocatorCard(
                            panchang = panchang,
                            selectedState = selectedState,
                            language = language,
                            useNativeNumerals = useNativeNumerals
                        )
                    }
                }
            }

            // Family Circle & Shared Puja Planner (Cloud-synced when signed in, offline Guest store otherwise)
            if (activeFocus == CalendarFocusMode.FAMILY_EVENTS || activeFocus == CalendarFocusMode.ALL) {
                item(key = "family_circle_puja_card") {
                    FamilyCirclePujaCard(
                        circles = familyCircles,
                        selectedCircle = selectedFamilyCircle,
                        circleEvents = familyCircleEvents,
                        isSignedIn = isSignedIn,
                        isBusy = isFamilyCircleBusy,
                        selectedDate = selectedDate,
                        onSelectCircle = onSelectFamilyCircle,
                        onCreateCircle = onCreateFamilyCircle,
                        onJoinCircleByCode = onJoinFamilyCircleByCode,
                        onAddSharedEvent = onAddFamilySharedEvent,
                        onToggleEventCompleted = onToggleFamilyEventCompleted,
                        onDeleteSharedEvent = onDeleteFamilySharedEvent,
                        onLeaveOrDeleteCircle = onLeaveOrDeleteFamilyCircle,
                        onSyncToPersonalReminders = onSyncFamilyEventToReminders,
                        onSignInWithGoogle = onGoogleSignIn
                    )
                }
                item(key = "festival_budget_rsvp_card_item") {
                    FestivalBudgetRsvpCard(
                        projects = festivalPlanProjects,
                        upcomingHolidays = allStateHolidays,
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        onCreateProject = onCreateFestivalPlan,
                        onAddBudgetItem = onAddFestivalBudgetItem,
                        onToggleBudgetPurchased = onToggleFestivalBudgetItem,
                        onDeleteBudgetItem = onDeleteFestivalBudgetItem,
                        onAddGuest = onAddFestivalGuest,
                        onCycleGuestStatus = onCycleFestivalGuestStatus,
                        onDeleteGuest = onDeleteFestivalGuest
                    )
                }
            }

            if (activeFocus == CalendarFocusMode.PUJA_VRAT ||
                activeFocus == CalendarFocusMode.FAMILY_EVENTS ||
                activeFocus == CalendarFocusMode.ALL
            ) {
                item(key = "shraddha_pitru_paksha_card_item") {
                    ShraddhaPitruPakshaCard(
                        selectedYear = pitruScheduleYear,
                        referenceDate = selectedDate,
                        schedule = pitruPakshaSchedule,
                        checkedTarpanStepIds = checkedTarpanStepIds,
                        savedShraddhaRecords = lunarAnniversaries.filter {
                            it.record.type == LunarAnniversaryType.SHRADDHA_BARSHIKA
                        },
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        selectedState = selectedState,
                        onSelectScheduleYear = onSelectPitruScheduleYear,
                        onToggleTarpanStep = onToggleTarpanStep,
                        onAddFamilyShraddhaTithi = { title, person, masaIdx, isShukla, tithiNum, notes ->
                            onAddLunarAnniversary(
                                title,
                                person,
                                LunarAnniversaryType.SHRADDHA_BARSHIKA,
                                masaIdx,
                                isShukla,
                                tithiNum,
                                notes
                            )
                        },
                        onJumpToDate = onSelectDate
                    )
                }
            }

            // Traditional Auspicious Dates for Selected Day (Ekadashi, Purnima, Amavasya, Sankranti, Muhurat)
            if (dayAuspiciousDates.isNotEmpty() &&
                (activeFocus == CalendarFocusMode.OVERVIEW ||
                    activeFocus == CalendarFocusMode.PUJA_VRAT ||
                    activeFocus == CalendarFocusMode.ALL)
            ) {
                item(key = "day_auspicious_dates_${selectedDate.toIso()}_${language.code}") {
                    DayAuspiciousDatesCard(
                        auspiciousDates = dayAuspiciousDates,
                        language = language,
                        useNativeNumerals = useNativeNumerals
                    )
                }
            }

            // Community-Specific Auspicious & Sacred Dates for Selected Day
            if (dayCommunityAuspiciousDates.isNotEmpty() &&
                (activeFocus == CalendarFocusMode.OVERVIEW ||
                    activeFocus == CalendarFocusMode.PUJA_VRAT ||
                    activeFocus == CalendarFocusMode.ALL)
            ) {
                item(key = "day_community_auspicious_${selectedCommunity.id}_${selectedDate.toIso()}") {
                    DayCommunityAuspiciousCard(
                        community = selectedCommunity,
                        records = dayCommunityAuspiciousDates,
                        language = language,
                        useNativeNumerals = useNativeNumerals,
                        onSaveReminder = onSaveCommunityAuspiciousReminder
                    )
                }
            }

            // Selected Day Holidays
            if (dayHolidays.isNotEmpty() &&
                (activeFocus == CalendarFocusMode.OVERVIEW ||
                    activeFocus == CalendarFocusMode.PUJA_VRAT ||
                    activeFocus == CalendarFocusMode.ALL)
            ) {
                item {
                    Text(
                        text = strings.holidaysForDay,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(dayHolidays, key = { it.id }) { holiday ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (holiday.isPanIndia()) {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeCulturalHoliday = holiday }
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
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Text(
                                            text = HolidayLocalizationCatalog.localizedSignificanceLabel(
                                                significance = holiday.significance,
                                                languageCode = language.code
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            if (holiday.localizedTitle(language.code) != holiday.defaultName) {
                                Text(
                                    text = holiday.defaultName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val dayCalSystem = remember(holiday.id) { holiday.calendarSystem() }
                            val dayLangs = remember(holiday.id) {
                                holiday.mappedIndianLanguages().take(4).joinToString(" · ") { it.nativeName }
                            }
                            Text(
                                text = "${dayCalSystem.localizedBadge(language.code)} · $dayLangs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = holiday.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AssistChip(
                                    onClick = { activeCulturalHoliday = holiday },
                                    label = { Text(LocalRegionalCalendarLabels.current.culturalGuideLabel) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("calendar_holiday_cultural_guide_chip_${holiday.id}")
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
                                    modifier = Modifier.testTag("calendar_holiday_share_chip_${holiday.id}")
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
                                    modifier = Modifier.testTag("calendar_holiday_samagri_chip_${holiday.id}")
                                )
                                AssistChip(
                                    onClick = {
                                        onAskCulturalWisdom(
                                            "Explain the cultural origin, sacred stories, regional rituals in ${selectedState.displayName}, and Panchang significance of ${holiday.defaultName} (${holiday.localizedTitle(language.code)}).",
                                            com.example.data.ai.CulturalWisdomTopic.FESTIVALS
                                        )
                                    },
                                    label = { Text("Cultural Wisdom") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    modifier = Modifier.testTag("calendar_holiday_wisdom_chip_${holiday.id}")
                                )
                                AssistChip(
                                    onClick = {
                                        onCreateCardForHoliday(GreetingCardFestival.fromHoliday(holiday))
                                    },
                                    label = { Text(strings.generateArtButton) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    modifier = Modifier.testTag("calendar_holiday_card_chip_${holiday.id}")
                                )
                                AssistChip(
                                    onClick = {
                                        onLiveSearchDay(
                                            "Verify exact date, rituals, and regional holiday status of ${holiday.defaultName} in ${selectedDate.year} for ${selectedState.displayName}"
                                        )
                                    },
                                    label = { Text(strings.liveSearchButton) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                )
                                AssistChip(
                                    onClick = { onSetIndividualHolidayVisible(holiday, false) },
                                    label = { Text("Hide") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    modifier = Modifier.testTag("calendar_holiday_hide_chip_${holiday.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Personal Events Section (Local in Guest Mode, Cloud-Synced when Signed In)
            if (activeFocus == CalendarFocusMode.OVERVIEW ||
                activeFocus == CalendarFocusMode.FAMILY_EVENTS ||
                activeFocus == CalendarFocusMode.ALL
            ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.personalEvents} (${selectedDate.toIso()})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(
                        onClick = {
                            if (themePrefs.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            showVoiceDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("calendar_voice_event_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Voice Add")
                    }
                }
            }

            if (isSignedIn) {
                item {
                    val reminderCount = allEvents.count { it.reminderEnabled }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = strings.cloudSyncActive,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.cloudSyncActive,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${allEvents.size} synced event(s) · $reminderCount with reminder alerts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = onSyncCloudNow,
                                enabled = !isSyncingCloud,
                                modifier = Modifier.testTag("calendar_sync_cloud_now_button")
                            ) {
                                if (isSyncingCloud) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                Text("Sync")
                            }
                        }
                    }
                }
            } else {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudQueue,
                                contentDescription = strings.guestModeLabel,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.guestModeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onGoogleSignIn,
                                enabled = !isSigningIn,
                                modifier = Modifier.testTag("calendar_google_sign_in_button")
                            ) {
                                if (isSigningIn) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = strings.signInWithGoogle,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (eventsState) {
                is FirestoreUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }
                    }
                }

                is FirestoreUiState.Error -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = eventsState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                is FirestoreUiState.Success -> {
                    if (dayEvents.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Event,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = strings.noEventsHint,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(dayEvents, key = { it.id }) { evt ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        editingEvent = evt
                                        showEditor = true
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(PersonalEventCrimson)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = evt.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val meta = listOfNotNull(
                                            evt.parsedCategory().label,
                                            evt.timeLabel?.takeIf { it.isNotBlank() }
                                        ).joinToString(" · ")
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (!evt.notes.isNullOrBlank()) {
                                            Text(
                                                text = evt.notes,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (evt.reminderEnabled) {
                                            Spacer(Modifier.height(4.dp))
                                            val leadLabel = if (evt.reminderLeadDays <= 0) {
                                                "Same-day reminder"
                                            } else {
                                                "Reminder ${evt.reminderLeadDays}d before"
                                            }
                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.NotificationsActive,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text(
                                                        text = leadLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    IconButton(onClick = { onDeleteEvent(evt.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
            if (activeFocus == CalendarFocusMode.OVERVIEW || activeFocus == CalendarFocusMode.ALL) {
                item(key = "admob_native_calendar_feed") {
                    NativeAdFeedCard()
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val isTwoPane4k = maxWidth >= 1000.dp
            if (isTwoPane4k) {
                Row(
                    modifier = Modifier
                        .widthIn(max = ultraHd4k.maxContentWidth)
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.47f)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(top = 14.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item { bannerSection() }
                        item { calendarGridCard() }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.53f)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(top = 14.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        detailItems()
                    }
                }
            } else {
                LazyColumn(
                    state = mainListState,
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { bannerSection() }
                    item { calendarGridCard() }
                    detailItems()
                }
            }
        }
    }

    if (showVoiceDialog) {
        VoiceCreateEventDialog(
            activeLanguage = language,
            defaultDateIso = selectedDayIso,
            isSignedIn = isSignedIn,
            onDismiss = { showVoiceDialog = false },
            onSaveEvent = { title, notes, dateIso, timeLabel, category, reminderEnabled, reminderLeadDays ->
                onAddOrEditEvent(
                    null,
                    title,
                    notes,
                    dateIso,
                    timeLabel,
                    category,
                    reminderEnabled,
                    reminderLeadDays
                )
                showVoiceDialog = false
            },
            onOpenInFullEditor = { parsedCommand ->
                showVoiceDialog = false
                editingEvent = null
                prefilledVoiceCommand = parsedCommand
                showEditor = true
            }
        )
    }

    if (showEditor) {
        EventEditorDialog(
            defaultDateIso = selectedDayIso,
            existingEvent = editingEvent,
            isSignedIn = isSignedIn,
            initialVoiceCommand = prefilledVoiceCommand,
            activeLanguage = language,
            onDismiss = {
                showEditor = false
                prefilledVoiceCommand = null
            },
            onSave = { title, notes, dateIso, timeLabel, category, reminderEnabled, reminderLeadDays ->
                onAddOrEditEvent(
                    editingEvent,
                    title,
                    notes,
                    dateIso,
                    timeLabel,
                    category,
                    reminderEnabled,
                    reminderLeadDays
                )
                showEditor = false
                prefilledVoiceCommand = null
            },
            onDelete = { id ->
                onDeleteEvent(id)
                showEditor = false
                prefilledVoiceCommand = null
            }
        )
    }

    activeRitualGuide?.let { guide ->
        FestivalRitualSamagriDialog(
            guide = guide,
            checkedItemIds = checkedSamagriIds,
            onToggleSamagriItem = onToggleSamagriItemChecked,
            onAskAiVidhi = { prompt ->
                onAskCulturalWisdom(prompt, com.example.data.ai.CulturalWisdomTopic.TRADITIONS)
            },
            onDismiss = { activeRitualGuide = null }
        )
    }

    activeSharePayload?.let { payload ->
        FestivalShareBottomSheet(
            payload = payload,
            ultraHd4kEnabled = ultraHd4k.enabled,
            onOpenInAiCardStudio = activeShareCardFestival?.let { cardFest ->
                { onCreateCardForHoliday(cardFest) }
            },
            onDismiss = {
                activeSharePayload = null
                activeShareCardFestival = null
            }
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
            onOpenStatePicker = { showCalendarStateDialog = true },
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

    if (showCalendarStateDialog) {
        StatePickerDialog(
            selectedState = selectedState,
            onSelectState = {
                onStateChange(it)
                showCalendarStateDialog = false
            },
            onDismiss = { showCalendarStateDialog = false }
        )
    }

    if (showIcsExportDialog) {
        IcsExportActionDialog(
            language = language,
            selectedState = selectedState,
            displayedYear = displayedYear,
            displayedMonth = displayedMonth,
            holidays = allStateHolidays,
            lunarAnniversaries = lunarAnniversaries,
            personalEvents = allEvents,
            panchangLocationLabel = panchang.locationLabel,
            latitude = panchang.latitude,
            longitude = panchang.longitude,
            onDismiss = { showIcsExportDialog = false }
        )
    }

    activeCulturalHoliday?.let { culturalHoliday ->
        FestivalCulturalDetailSheet(
            holiday = culturalHoliday,
            language = language,
            useNativeNumerals = useNativeNumerals,
            onSelectState = onStateChange,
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
                onCreateCardForHoliday(GreetingCardFestival.fromHoliday(culturalHoliday))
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
}

@Composable
private fun MarkerDot(color: Color) {
    Box(
        modifier = Modifier
            .size(5.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun buildMonthCells(year: Int, monthOneBased: Int): List<Int?> {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthOneBased - 1)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0..6
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val cells = mutableListOf<Int?>()
    repeat(firstDayOfWeek) { cells.add(null) }
    for (d in 1..daysInMonth) cells.add(d)
    while (cells.size % 7 != 0) cells.add(null)
    return cells
}
