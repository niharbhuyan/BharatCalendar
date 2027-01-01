package com.example.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiDailyPanchangDetails
import com.example.data.ai.BharatAiService
import com.example.data.firebase.CalendarEvent
import com.example.data.firebase.CalendarRepository
import com.example.data.firebase.EventCategory
import com.example.data.firebase.FamilyCircle
import com.example.data.firebase.FamilyEventCategory
import com.example.data.firebase.FamilySharedEvent
import com.example.data.firebase.UserSettings
import com.example.data.holidays.CommunityAuspiciousDate
import com.example.data.holidays.CommunityAuspiciousDatesCatalog
import com.example.data.holidays.CommunityCalendarBundle
import com.example.data.holidays.CommunityCalendarFetchState
import com.example.data.holidays.CommunityCalendarRepository
import com.example.data.holidays.CulturalSignificance
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.HolidayVisibilityEngine
import com.example.data.holidays.HolidayVisibilityPreferences
import com.example.data.holidays.HolidayVisibilityStore
import com.example.data.holidays.IndianCommunity
import com.example.data.holidays.IndianState
import com.example.data.holidays.LocationDetectionResult
import com.example.data.holidays.LocationStateDetector
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.PilgrimageYatraCatalog
import com.example.data.holidays.PilgrimageYatraGuide
import com.example.data.holidays.ResolvedYatraGuide
import com.example.data.holidays.StateHolidayFetchState
import com.example.data.holidays.StateHolidayRepository
import com.example.data.holidays.VisibilityPreset
import com.example.data.holidays.YatraRegion
import com.example.data.local.FamilyCircleLocalStore
import com.example.data.local.GuestCalendarStore
import com.example.data.local.VratTrackerPrefsState
import com.example.data.local.VratTrackerStore
import com.example.data.local.YatraChecklistStore
import com.example.data.local.room.CachedDailyPanchangEntity
import com.example.data.local.room.OfflinePanchangFestivalRepository
import com.example.data.local.room.OfflineRoomCacheStats
import com.example.data.odia.OdiaAutoUpdateState
import com.example.data.odia.OdiaCalendarCatalog
import com.example.data.odia.OdiaCalendarStore
import com.example.data.odia.OdiaCalendarSyncService
import com.example.data.odia.OdiaFestivalCategory
import com.example.data.odia.OdiaFestivalRecord
import com.example.data.odia.OdiaPanjikaEdition
import com.example.data.odia.OdiaYearMetadata
import com.example.data.panchang.AppAutoSyncState
import com.example.data.panchang.AppAutoSyncStore
import com.example.data.panchang.BudgetItemCategory
import com.example.data.panchang.ChoghadiyaSlot
import com.example.data.panchang.ConvertedEraDate
import com.example.data.panchang.DailyDishaShoolInfo
import com.example.data.panchang.DailyPanchangQuizSet
import com.example.data.panchang.DailySankalpResult
import com.example.data.panchang.EraCalendarKind
import com.example.data.panchang.FestivalBudgetRsvpEngine
import com.example.data.panchang.FestivalPlanProject
import com.example.data.panchang.GrahanGocharEngine
import com.example.data.panchang.GrahanLiveStatus
import com.example.data.panchang.GuestDietaryPref
import com.example.data.panchang.HoroscopeAutoState
import com.example.data.panchang.HoroscopeAutoStore
import com.example.data.panchang.HoroscopeLiveSyncService
import com.example.data.panchang.HoroscopePeriod
import com.example.data.panchang.JapamalaState
import com.example.data.panchang.KundaliDailyCompatibility
import com.example.data.panchang.LiveTempleNitiStatus
import com.example.data.panchang.LongWeekendOpportunity
import com.example.data.panchang.LongWeekendPlannerEngine
import com.example.data.panchang.LunarAnniversaryEngine
import com.example.data.panchang.LunarAnniversaryType
import com.example.data.panchang.MuhuratCalculationResult
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.MuhuratTimePreference
import com.example.data.panchang.MultiEraConversionSnapshot
import com.example.data.panchang.MultiEraDateConverterEngine
import com.example.data.panchang.PanchakBhadraGandmoolEngine
import com.example.data.panchang.PanchakBhadraGandmoolReport
import com.example.data.panchang.PanchangLocationPreset
import com.example.data.panchang.PanchangQuizEngine
import com.example.data.panchang.PanchangSuiteEngine
import com.example.data.panchang.PanjikaComparisonEngine
import com.example.data.panchang.PanjikaComparisonMode
import com.example.data.panchang.PanjikaComparisonReport
import com.example.data.panchang.PersonalizedDayScoreEngine
import com.example.data.panchang.PersonalizedDayScoreReport
import com.example.data.panchang.PitruPakshaYearlySchedule
import com.example.data.panchang.PlanetaryTransitEvent
import com.example.data.panchang.QuizLearningProgress
import com.example.data.panchang.RegionalAlmanacEdition
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.data.panchang.RegionalPanjikaProfile
import com.example.data.panchang.ResolvedLunarAnniversary
import com.example.data.panchang.SankalpAndJapamalaEngine
import com.example.data.panchang.SankalpProfile
import com.example.data.panchang.ShraddhaPitruPakshaEngine
import com.example.data.panchang.ShubhMuhuratWindow
import com.example.data.panchang.SmartFeaturesAutoState
import com.example.data.panchang.SmartFeaturesAutoStore
import com.example.data.panchang.DevotionalAartiEngine
import com.example.data.panchang.ShubhMuhurtaCalculatorEngine
import com.example.data.panchang.TempleNitiScheduleEngine
import com.example.data.panchang.TrackedVratWindow
import com.example.data.panchang.UniversalCalendarSyncService
import com.example.data.panchang.VastuDishaShoolEngine
import com.example.data.panchang.VedicHoroscopeEngine
import com.example.data.panchang.VedicHoroscopeReport
import com.example.data.panchang.VedicRashi
import com.example.data.panchang.VratObservanceEntry
import com.example.data.panchang.VratParanaTrackerEngine
import com.example.data.panchang.WatchComplicationSnapshot
import com.example.data.panchang.WatchPanchangCompanionEngine
import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.notifications.AppDailyAutoSyncScheduler
import com.example.notifications.AuspiciousMuhuratReminderEngine
import com.example.notifications.AuspiciousPushWindow
import com.example.notifications.AuspiciousTimingPushEngine
import com.example.notifications.AuspiciousTimingPushScheduler
import com.example.notifications.DailyPanchangNotificationScheduler
import com.example.notifications.FestivalAlertScheduler
import com.example.notifications.FestivalNotificationHelper
import com.example.notifications.MuhuratAlertScheduler
import com.example.notifications.OdiaCalendarSyncScheduler
import com.example.notifications.PushTopicSubscriptionManager
import com.example.notifications.ScheduledAuspiciousPush
import com.example.notifications.UpcomingMuhuratReminder
import com.example.notifications.WatchBridgeNotificationHelper
import com.example.notifications.WatchBridgePrefsState
import com.example.notifications.WatchSyncStore
import com.example.ui.OdiaWallExportScope
import com.example.ui.OdiaWallSheetExporter
import com.example.ui.WallCalendar4kExporter
import com.example.ui.WallCalendarExportFormat
import com.example.widget.PanchangAppWidgetProvider
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

sealed interface FirestoreUiState<out T> {
    data object Loading : FirestoreUiState<Nothing>
    data class Success<T>(val data: T) : FirestoreUiState<T>
    data class Error(val message: String) : FirestoreUiState<Nothing>
}

data class CalendarDate(val year: Int, val month: Int, val day: Int) {
    fun toIso(): String = "%04d-%02d-%02d".format(year, month, day)

    companion object {
        fun today(): CalendarDate {
            val c = Calendar.getInstance()
            return CalendarDate(
                year = c.get(Calendar.YEAR),
                month = c.get(Calendar.MONTH) + 1,
                day = c.get(Calendar.DAY_OF_MONTH)
            )
        }
    }
}

sealed interface LocationUiState {
    data object Idle : LocationUiState
    data object Detecting : LocationUiState
    data class Detected(val state: IndianState, val detail: String) : LocationUiState
    data class Notice(val message: String) : LocationUiState
}

sealed interface AiDailyPanchangUiState {
    data object Idle : AiDailyPanchangUiState
    data object Loading : AiDailyPanchangUiState
    data class Success(val details: AiDailyPanchangDetails) : AiDailyPanchangUiState
    data class Error(val message: String) : AiDailyPanchangUiState
}

private data class ActiveLocationAnchor(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locality: String? = null,
    val isGpsLocation: Boolean = false
)

data class MuhuratCalculatorConfig(
    val ceremony: MuhuratCeremony = MuhuratCeremony.VIVAH,
    val startDate: CalendarDate = CalendarDate.today(),
    val daysToScan: Int = 30,
    val timePreference: MuhuratTimePreference = MuhuratTimePreference.ANY,
    val includePersonalMatch: Boolean = false
)

class CalendarViewModel(
    private val appContext: Context,
    private val repository: CalendarRepository?,
    private val guestStore: GuestCalendarStore,
    private val locationDetector: LocationStateDetector,
    private val currentUserId: String?,
    private val userDisplayName: String?,
    private val bharatAiService: BharatAiService = BharatAiService()
) : ViewModel() {

    val isSignedIn: Boolean = currentUserId != null && repository != null

    private val _hasSelectedLanguage = MutableStateFlow(guestStore.hasSelectedLanguage())
    val hasSelectedLanguage: StateFlow<Boolean> = _hasSelectedLanguage.asStateFlow()

    private val _followSystemLanguage = MutableStateFlow(guestStore.getFollowSystemLanguage())
    val followSystemLanguage: StateFlow<Boolean> = _followSystemLanguage.asStateFlow()

    private val _selectedLanguageCode = MutableStateFlow(guestStore.getLanguageCode())
    val selectedLanguage: StateFlow<IndianLanguage> = _selectedLanguageCode
        .map { IndianLanguageRegistry.byCode(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            IndianLanguageRegistry.byCode(guestStore.getLanguageCode())
        )

    private val _selectedState = MutableStateFlow(IndianState.fromCode(guestStore.getStateCode()))
    val selectedState: StateFlow<IndianState> = _selectedState.asStateFlow()

    private val _useNativeNumerals = MutableStateFlow(guestStore.getUseNativeNumerals())
    val useNativeNumerals: StateFlow<Boolean> = _useNativeNumerals.asStateFlow()

    private val _ultraHd4kEnabled = MutableStateFlow(guestStore.getUltraHd4kEnabled())
    val ultraHd4kEnabled: StateFlow<Boolean> = _ultraHd4kEnabled.asStateFlow()

    private val _userRashiIndex = MutableStateFlow(guestStore.getUserRashiIndex())
    val userRashiIndex: StateFlow<Int> = _userRashiIndex.asStateFlow()

    private val _userNakshatraIndex = MutableStateFlow(guestStore.getUserNakshatraIndex())
    val userNakshatraIndex: StateFlow<Int> = _userNakshatraIndex.asStateFlow()

    private val _selectedMuhuratCeremony = MutableStateFlow(MuhuratCeremony.VIVAH)
    val selectedMuhuratCeremony: StateFlow<MuhuratCeremony> = _selectedMuhuratCeremony.asStateFlow()

    private val _checkedSamagriIds = MutableStateFlow(guestStore.getCheckedSamagriIds())
    val checkedSamagriIds: StateFlow<Set<String>> = _checkedSamagriIds.asStateFlow()

    private val _currentMinuteTick = MutableStateFlow(
        Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }
    )

    private val savedAnchor = guestStore.getSavedLocationAnchor()
    private val _locationAnchor = MutableStateFlow(
        if (savedAnchor != null) {
            ActiveLocationAnchor(
                latitude = savedAnchor.latitude,
                longitude = savedAnchor.longitude,
                locality = savedAnchor.locality,
                isGpsLocation = true
            )
        } else {
            ActiveLocationAnchor()
        }
    )

    private val today = CalendarDate.today()
    private val _displayedYear = MutableStateFlow(today.year)
    val displayedYear: StateFlow<Int> = _displayedYear.asStateFlow()

    private val _displayedMonth = MutableStateFlow(today.month) // 1..12
    val displayedMonth: StateFlow<Int> = _displayedMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow(today)
    val selectedDate: StateFlow<CalendarDate> = _selectedDate.asStateFlow()

    private val _locationUiState = MutableStateFlow<LocationUiState>(
        if (savedAnchor != null) {
            val state = IndianState.fromCode(guestStore.getStateCode())
            val place = savedAnchor.locality?.let { "$it, ${state.displayName}" } ?: state.displayName
            LocationUiState.Detected(
                state = state,
                detail = "Location: $place (%.2f°N, %.2f°E)".format(savedAnchor.latitude, savedAnchor.longitude)
            )
        } else {
            LocationUiState.Idle
        }
    )
    val locationUiState: StateFlow<LocationUiState> = _locationUiState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _holidaySignificanceFilter = MutableStateFlow<CulturalSignificance?>(null)
    val holidaySignificanceFilter: StateFlow<CulturalSignificance?> = _holidaySignificanceFilter.asStateFlow()

    private val _holidaySearchQuery = MutableStateFlow("")
    val holidaySearchQuery: StateFlow<String> = _holidaySearchQuery.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(guestStore.getNotificationsEnabled())
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _notificationLeadDays = MutableStateFlow(guestStore.getNotificationLeadDays())
    val notificationLeadDays: StateFlow<Int> = _notificationLeadDays.asStateFlow()

    private val _regionalOnlyAlerts = MutableStateFlow(guestStore.getRegionalOnlyAlerts())
    val regionalOnlyAlerts: StateFlow<Boolean> = _regionalOnlyAlerts.asStateFlow()

    private val _notificationReligions = MutableStateFlow(guestStore.getNotificationReligions())
    val notificationReligions: StateFlow<Set<HolidayReligion>> = _notificationReligions.asStateFlow()

    private val _notificationHour = MutableStateFlow(guestStore.getNotificationHour())
    val notificationHour: StateFlow<Int> = _notificationHour.asStateFlow()

    private val _notificationMinute = MutableStateFlow(guestStore.getNotificationMinute())
    val notificationMinute: StateFlow<Int> = _notificationMinute.asStateFlow()

    private val _notificationSignificances = MutableStateFlow(guestStore.getNotificationSignificances())
    val notificationSignificances: StateFlow<Set<CulturalSignificance>> = _notificationSignificances.asStateFlow()

    private val _mutedHolidayAlertKeys = MutableStateFlow(guestStore.getMutedHolidayAlertKeys())
    val mutedHolidayAlertKeys: StateFlow<Set<String>> = _mutedHolidayAlertKeys.asStateFlow()

    private val _isCheckingAlerts = MutableStateFlow(false)
    val isCheckingAlerts: StateFlow<Boolean> = _isCheckingAlerts.asStateFlow()

    private val _dailyPanchangNotificationsEnabled = MutableStateFlow(
        guestStore.getDailyPanchangNotificationsEnabled()
    )
    val dailyPanchangNotificationsEnabled: StateFlow<Boolean> =
        _dailyPanchangNotificationsEnabled.asStateFlow()

    private val _dailyPanchangNotificationHour = MutableStateFlow(
        guestStore.getDailyPanchangNotificationHour()
    )
    val dailyPanchangNotificationHour: StateFlow<Int> =
        _dailyPanchangNotificationHour.asStateFlow()

    private val _isSendingDailyPanchangNotification = MutableStateFlow(false)
    val isSendingDailyPanchangNotification: StateFlow<Boolean> =
        _isSendingDailyPanchangNotification.asStateFlow()

    private val _panchangAlarmPrefs = MutableStateFlow(guestStore.getPanchangAlarmPreferences())
    val panchangAlarmPrefs: StateFlow<com.example.notifications.PanchangAlarmPreferences> =
        _panchangAlarmPrefs.asStateFlow()

    private val _upcomingPanchangAlarms = MutableStateFlow<List<com.example.notifications.ScheduledPanchangAlarm>>(emptyList())
    val upcomingPanchangAlarms: StateFlow<List<com.example.notifications.ScheduledPanchangAlarm>> =
        _upcomingPanchangAlarms.asStateFlow()

    private val _muhuratNotificationsEnabled = MutableStateFlow(
        guestStore.getMuhuratNotificationsEnabled()
    )
    val muhuratNotificationsEnabled: StateFlow<Boolean> =
        _muhuratNotificationsEnabled.asStateFlow()

    private val _muhuratNotificationLeadDays = MutableStateFlow(
        guestStore.getMuhuratNotificationLeadDays()
    )
    val muhuratNotificationLeadDays: StateFlow<Int> =
        _muhuratNotificationLeadDays.asStateFlow()

    private val _muhuratIncludeDailyWindows = MutableStateFlow(
        guestStore.getMuhuratIncludeDailyWindows()
    )
    val muhuratIncludeDailyWindows: StateFlow<Boolean> =
        _muhuratIncludeDailyWindows.asStateFlow()

    private val _muhuratAlertCeremonies = MutableStateFlow(
        guestStore.getMuhuratAlertCeremonies()
    )
    val muhuratAlertCeremonies: StateFlow<Set<MuhuratCeremony>> =
        _muhuratAlertCeremonies.asStateFlow()

    private val _isCheckingMuhuratAlerts = MutableStateFlow(false)
    val isCheckingMuhuratAlerts: StateFlow<Boolean> =
        _isCheckingMuhuratAlerts.asStateFlow()

    private val _enabledAuspiciousPushWindows = MutableStateFlow(
        guestStore.getEnabledAuspiciousPushWindows()
    )
    val enabledAuspiciousPushWindows: StateFlow<Set<AuspiciousPushWindow>> =
        _enabledAuspiciousPushWindows.asStateFlow()

    private val _auspiciousPushLeadMinutes = MutableStateFlow(
        guestStore.getAuspiciousPushLeadMinutes()
    )
    val auspiciousPushLeadMinutes: StateFlow<Int> =
        _auspiciousPushLeadMinutes.asStateFlow()

    private val _fcmPushEnabled = MutableStateFlow(
        guestStore.getFcmPushEnabled()
    )
    val fcmPushEnabled: StateFlow<Boolean> =
        _fcmPushEnabled.asStateFlow()

    private val _subscribedFcmTopics = MutableStateFlow(
        guestStore.getSubscribedFcmTopics()
    )
    val subscribedFcmTopics: StateFlow<Set<String>> =
        _subscribedFcmTopics.asStateFlow()

    private val _scheduledAuspiciousPushQueue = MutableStateFlow<List<ScheduledAuspiciousPush>>(emptyList())
    val scheduledAuspiciousPushQueue: StateFlow<List<ScheduledAuspiciousPush>> =
        _scheduledAuspiciousPushQueue.asStateFlow()

    private val _isTestingAuspiciousPush = MutableStateFlow(false)
    val isTestingAuspiciousPush: StateFlow<Boolean> =
        _isTestingAuspiciousPush.asStateFlow()

    private val _lastCloudSyncEpochMs = MutableStateFlow(0L)
    val lastCloudSyncEpochMs: StateFlow<Long> = _lastCloudSyncEpochMs.asStateFlow()

    private val _isSyncingCloud = MutableStateFlow(false)
    val isSyncingCloud: StateFlow<Boolean> = _isSyncingCloud.asStateFlow()

    private val stateHolidayRepository = StateHolidayRepository(appContext)
    private val communityCalendarRepository = CommunityCalendarRepository(appContext)
    private val holidayVisibilityStore = HolidayVisibilityStore(appContext)
    private val smartFeaturesAutoStore = SmartFeaturesAutoStore(appContext)

    val smartFeaturesAutoState: StateFlow<SmartFeaturesAutoState> = smartFeaturesAutoStore.state
    val stateHolidayFetchState: StateFlow<StateHolidayFetchState> = stateHolidayRepository.stateFlow
    val communityCalendarFetchState: StateFlow<CommunityCalendarFetchState> = communityCalendarRepository.stateFlow
    val selectedCommunity: StateFlow<IndianCommunity> = communityCalendarFetchState
        .map { it.activeCommunity }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            communityCalendarRepository.readSelectedCommunity()
        )
    val holidayVisibilityPrefs: StateFlow<HolidayVisibilityPreferences> = holidayVisibilityStore.stateFlow

    private val initialLanguage = IndianLanguageRegistry.byCode(guestStore.getLanguageCode())
    private val initialState = IndianState.fromCode(guestStore.getStateCode())
    private val initialTodayPanchang: PanchangInfo by lazy {
        PanchangEngine.computeForDate(
            year = today.year,
            monthOneBased = today.month,
            day = today.day,
            language = initialLanguage,
            state = initialState,
            latitude = savedAnchor?.latitude,
            longitude = savedAnchor?.longitude,
            locationLabel = savedAnchor?.locality ?: initialState.displayName,
            isGpsLocation = savedAnchor != null
        )
    }

    val nextUpcomingFestival: StateFlow<HolidayDatabase.UpcomingHoliday?> =
        combine(
            _selectedState,
            _regionalOnlyAlerts,
            combine(_notificationReligions, _notificationSignificances) { religions, sigs ->
                religions to sigs
            },
            _mutedHolidayAlertKeys,
            holidayVisibilityPrefs
        ) { state, regionalOnly, (enabledReligions, enabledSignificances), mutedKeys, prefs ->
            HolidayDatabase.upcomingHolidaysWithinDays(
                fromCalendar = Calendar.getInstance(),
                withinDays = 365,
                state = state,
                regionalOnly = regionalOnly,
                enabledReligions = enabledReligions,
                enabledSignificances = enabledSignificances,
                mutedHolidayKeys = mutedKeys
            ).firstOrNull {
                it.holiday.canonicalPreferenceKey() !in prefs.hiddenHolidayKeys
            }
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                null
            )

    val nextUpcomingMuhuratReminder: StateFlow<UpcomingMuhuratReminder?> =
        combine(
            _selectedLanguageCode,
            _selectedState,
            _useNativeNumerals,
            _muhuratIncludeDailyWindows,
            _muhuratAlertCeremonies
        ) { langCode, state, useNative, includeDaily, ceremonies ->
            val anchor = _locationAnchor.value
            AuspiciousMuhuratReminderEngine.findUpcomingAuspiciousMuhurats(
                fromCalendar = Calendar.getInstance(),
                withinDays = 30,
                languageCode = langCode,
                state = state,
                useNativeNumerals = useNative,
                latitude = anchor.latitude,
                longitude = anchor.longitude,
                locality = anchor.locality,
                includeDailyWindows = includeDaily,
                selectedCeremonies = ceremonies,
                maxResults = 1
            ).firstOrNull()
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                null
            )

    // Two-tier Flow unwrapping: Firestore real-time personal events when signed in, or local GuestStore when unauthenticated
    val eventsState: StateFlow<FirestoreUiState<List<CalendarEvent>>> =
        if (currentUserId != null && repository != null) {
            repository.observeEvents(currentUserId)
                .map<List<CalendarEvent>, FirestoreUiState<List<CalendarEvent>>> { FirestoreUiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing calendar events", rootError)
                    emit(FirestoreUiState.Error(rootError.message ?: "Failed to sync calendar events."))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = FirestoreUiState.Loading
                )
        } else {
            guestStore.eventsFlow
                .map<List<CalendarEvent>, FirestoreUiState<List<CalendarEvent>>> { FirestoreUiState.Success(it) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = FirestoreUiState.Success(guestStore.getGuestEvents())
                )
        }

    // Real-time synced user settings when signed in; no Firestore queries issued in Guest mode
    val settingsState: StateFlow<FirestoreUiState<UserSettings?>> =
        if (currentUserId != null && repository != null) {
            repository.observeUserSettings(currentUserId)
                .map<UserSettings?, FirestoreUiState<UserSettings?>> { FirestoreUiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing user settings", rootError)
                    emit(FirestoreUiState.Error(rootError.message ?: "Failed to sync settings."))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = FirestoreUiState.Loading
                )
        } else {
            MutableStateFlow<FirestoreUiState<UserSettings?>>(FirestoreUiState.Success(null)).asStateFlow()
        }

    private val _panchangUseLiveMoment = MutableStateFlow(false)
    val panchangUseLiveMoment: StateFlow<Boolean> = _panchangUseLiveMoment.asStateFlow()

    val selectedDatePanchang: StateFlow<PanchangInfo> =
        combine(
            _selectedDate,
            selectedLanguage,
            _selectedState,
            _locationAnchor,
            _panchangUseLiveMoment,
            _currentMinuteTick
        ) { args ->
            val date = args[0] as CalendarDate
            val lang = args[1] as IndianLanguage
            val state = args[2] as IndianState
            val anchor = args[3] as ActiveLocationAnchor
            val useLive = args[4] as Boolean
            val minuteTick = args[5] as Int
            val label = if (!anchor.locality.isNullOrBlank()) {
                if (anchor.locality.contains(state.displayName, ignoreCase = true)) {
                    anchor.locality
                } else {
                    "${anchor.locality}, ${state.displayName}"
                }
            } else {
                state.displayName
            }
            PanchangEngine.computeForDate(
                year = date.year,
                monthOneBased = date.month,
                day = date.day,
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude,
                locationLabel = label,
                isGpsLocation = anchor.isGpsLocation,
                observationMinuteIst = if (useLive) minuteTick else null
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialTodayPanchang
            )

    val personalizedDayScore: StateFlow<PersonalizedDayScoreReport> =
        combine(
            _selectedDate,
            _userRashiIndex,
            _userNakshatraIndex,
            selectedLanguage,
            _selectedState,
            selectedDatePanchang
        ) { args ->
            val date = args[0] as CalendarDate
            val rashiIdx = args[1] as Int
            val nakIdx = args[2] as Int
            val lang = args[3] as IndianLanguage
            val state = args[4] as IndianState
            val panchang = args[5] as PanchangInfo
            val anchor = _locationAnchor.value
            PersonalizedDayScoreEngine.computeForDate(
                year = date.year,
                monthOneBased = date.month,
                day = date.day,
                userRashi = VedicRashi.byIndex(rashiIdx),
                userNakshatraIndex = nakIdx,
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude,
                panchangOverride = panchang
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                PersonalizedDayScoreEngine.computeForDate(
                    year = today.year,
                    monthOneBased = today.month,
                    day = today.day,
                    userRashi = VedicRashi.byIndex(guestStore.getUserRashiIndex()),
                    userNakshatraIndex = guestStore.getUserNakshatraIndex(),
                    language = initialLanguage,
                    state = initialState,
                    latitude = savedAnchor?.latitude,
                    longitude = savedAnchor?.longitude,
                    panchangOverride = initialTodayPanchang
                )
            )

    private val offlineRoomRepository = OfflinePanchangFestivalRepository.getInstance(appContext)

    val offlineRoomCacheStats: StateFlow<OfflineRoomCacheStats> =
        offlineRoomRepository.observeCacheStats()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                OfflineRoomCacheStats()
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    private val roomCachedFestivalsForYear: StateFlow<List<HolidayRecord>> =
        combine(_selectedState, _displayedYear) { state, year -> state to year }
            .flatMapLatest { (state, year) ->
                offlineRoomRepository.observeCachedFestivals(state, year)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                emptyList()
            )

    val allStateHolidaysForYear: StateFlow<List<HolidayRecord>> =
        combine(
            _displayedYear,
            _selectedState,
            selectedLanguage,
            stateHolidayFetchState,
            communityCalendarFetchState,
            roomCachedFestivalsForYear
        ) { args ->
            @Suppress("UNCHECKED_CAST")
            val year = args[0] as Int
            val state = args[1] as IndianState
            val lang = args[2] as IndianLanguage
            val fetchState = args[3] as StateHolidayFetchState
            val commState = args[4] as CommunityCalendarFetchState
            @Suppress("UNCHECKED_CAST")
            val roomCached = args[5] as List<HolidayRecord>

            val fetchedAndRoom = (fetchState.holidaysFor(state, year) + roomCached).distinctBy { it.id }
            val stateMerged = HolidayDatabase.mergeCuratedAndFetchedHolidays(
                curated = HolidayDatabase.allHolidays,
                fetched = fetchedAndRoom,
                state = state,
                year = year
            )
            val commFetched = commState.entryFor(commState.activeCommunity, state, year, lang.code)?.holidays.orEmpty()
            HolidayDatabase.mergeCuratedAndFetchedHolidays(
                curated = stateMerged,
                fetched = commFetched,
                state = state,
                year = year
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val communityCalendarBundle: StateFlow<CommunityCalendarBundle> =
        combine(
            allStateHolidaysForYear,
            _selectedState,
            _displayedYear,
            selectedLanguage,
            communityCalendarFetchState
        ) { stateHolidays, state, year, lang, commState ->
            val comm = commState.activeCommunity
            val cachedEntry = commState.entryFor(comm, state, year, lang.code)
            CommunityAuspiciousDatesCatalog.buildBundle(
                community = comm,
                state = state,
                year = year,
                language = lang,
                stateHolidaysForYear = stateHolidays,
                fetchedCommunityHolidays = cachedEntry?.holidays.orEmpty(),
                fetchedAuspiciousDates = cachedEntry?.auspiciousDates.orEmpty()
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                CommunityAuspiciousDatesCatalog.buildBundle(
                    community = communityCalendarRepository.readSelectedCommunity(),
                    state = initialState,
                    year = today.year,
                    language = initialLanguage,
                    stateHolidaysForYear = HolidayDatabase.forStateAndYear(initialState, today.year)
                )
            )

    val hiddenHolidaysCount: StateFlow<Int> =
        combine(allStateHolidaysForYear, _selectedState, holidayVisibilityPrefs) { allForYear, state, prefs ->
            HolidayVisibilityEngine.countHiddenByPreferences(allForYear, state, prefs)
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val monthHolidays: StateFlow<List<HolidayRecord>> =
        combine(
            allStateHolidaysForYear,
            _displayedMonth,
            _selectedState,
            holidayVisibilityPrefs
        ) { allForYear, month, state, prefs ->
            val monthMatches = allForYear.filter { it.month == month }
            HolidayVisibilityEngine.filterVisibleHolidays(
                holidays = monthMatches,
                activeState = state,
                prefs = prefs
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val filteredYearHolidays: StateFlow<List<HolidayRecord>> =
        combine(
            allStateHolidaysForYear,
            _selectedState,
            _holidaySignificanceFilter,
            _holidaySearchQuery,
            _selectedLanguageCode,
            holidayVisibilityPrefs
        ) { args ->
            @Suppress("UNCHECKED_CAST")
            val allForYear = args[0] as List<HolidayRecord>
            val state = args[1] as IndianState
            val sig = args[2] as CulturalSignificance?
            val query = args[3] as String
            val langCode = args[4] as String
            val prefs = args[5] as HolidayVisibilityPreferences
            HolidayVisibilityEngine.filterVisibleHolidays(
                holidays = allForYear,
                activeState = state,
                prefs = prefs,
                significanceFilter = sig,
                searchQuery = query,
                languageCode = langCode
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    // --- All Odia Calendars & Auto-Update State ---
    private val odiaStore = OdiaCalendarStore(appContext)
    private val odiaSyncService = OdiaCalendarSyncService()

    val odiaAutoUpdateState: StateFlow<OdiaAutoUpdateState> = odiaStore.stateFlow

    private val _odiaEditionFilter = MutableStateFlow<OdiaPanjikaEdition?>(null)
    val odiaEditionFilter: StateFlow<OdiaPanjikaEdition?> = _odiaEditionFilter.asStateFlow()

    private val _odiaCategoryFilter = MutableStateFlow<OdiaFestivalCategory?>(null)
    val odiaCategoryFilter: StateFlow<OdiaFestivalCategory?> = _odiaCategoryFilter.asStateFlow()

    private val _odiaSearchQuery = MutableStateFlow("")
    val odiaSearchQuery: StateFlow<String> = _odiaSearchQuery.asStateFlow()

    val filteredOdiaFestivals: StateFlow<List<OdiaFestivalRecord>> =
        combine(
            _displayedYear,
            _odiaEditionFilter,
            _odiaCategoryFilter,
            _odiaSearchQuery
        ) { year, edition, category, query ->
            OdiaCalendarCatalog.filterFestivals(year, edition, category, query)
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val selectedDateOdiaMetadata: StateFlow<OdiaYearMetadata> =
        _selectedDate
            .map { OdiaCalendarCatalog.yearMetadataForDate(it.year, it.month, it.day) }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                OdiaCalendarCatalog.yearMetadataForDate(today.year, today.month, today.day)
            )

    val selectedEditionPanchang: StateFlow<PanchangInfo> =
        combine(_selectedDate, odiaStore.stateFlow) { date, odiaState ->
            val edition = odiaState.selectedEdition
            PanchangEngine.computeForDate(
                year = date.year,
                monthOneBased = date.month,
                day = date.day,
                language = IndianLanguageRegistry.byCode("or"),
                state = IndianState.ODISHA,
                latitude = edition.anchorLat,
                longitude = edition.anchorLon,
                locationLabel = "${edition.odiaName} · ${edition.originCity}",
                isGpsLocation = false
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialTodayPanchang
            )

    // --- Full-App Daily Auto-Update, Auto-Refresh & Auto-Sync State ---
    private val appAutoSyncStore = AppAutoSyncStore(appContext)
    private val universalSyncService = UniversalCalendarSyncService()

    val appAutoSyncState: StateFlow<AppAutoSyncState> = appAutoSyncStore.stateFlow

    val activeRegionalPanjikaProfile: StateFlow<RegionalPanjikaProfile> =
        selectedLanguage
            .map { RegionalPanjikaCatalog.forLanguage(it.code) }
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                RegionalPanjikaCatalog.forLanguage(guestStore.getLanguageCode())
            )

    private val _selectedPanjikasByLanguage = MutableStateFlow(guestStore.getAllSelectedPanjikas())
    val selectedPanjikasByLanguage: StateFlow<Map<String, String>> = _selectedPanjikasByLanguage.asStateFlow()

    val activeRegionalAlmanac: StateFlow<RegionalAlmanacEdition> =
        combine(selectedLanguage, _selectedPanjikasByLanguage) { lang, selectedMap ->
            RegionalPanjikaCatalog.resolveAlmanac(lang.code, selectedMap[lang.code.lowercase()])
        }.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            RegionalPanjikaCatalog.resolveAlmanac(
                guestStore.getLanguageCode(),
                guestStore.getSelectedPanjika(guestStore.getLanguageCode())
            )
        )

    private val _aiDailyPanchangState = MutableStateFlow<AiDailyPanchangUiState>(AiDailyPanchangUiState.Idle)
    val aiDailyPanchangState: StateFlow<AiDailyPanchangUiState> = _aiDailyPanchangState.asStateFlow()

    private val _muhuratCalculatorConfig = MutableStateFlow(
        MuhuratCalculatorConfig(
            ceremony = MuhuratCeremony.VIVAH,
            startDate = today
        )
    )
    val muhuratCalculatorConfig: StateFlow<MuhuratCalculatorConfig> = _muhuratCalculatorConfig.asStateFlow()

    val calculatedShubhMuhurats: StateFlow<List<MuhuratCalculationResult>> =
        combine(
            _muhuratCalculatorConfig,
            selectedLanguage,
            _selectedState,
            _locationAnchor,
            activeRegionalAlmanac,
            _userRashiIndex,
            _userNakshatraIndex
        ) { args ->
            val config = args[0] as MuhuratCalculatorConfig
            val lang = args[1] as IndianLanguage
            val state = args[2] as IndianState
            val anchor = args[3] as ActiveLocationAnchor
            val almanac = args[4] as RegionalAlmanacEdition
            val rashiIdx = args[5] as Int
            val nakIdx = args[6] as Int
            val resolvedLoc = if (!anchor.locality.isNullOrBlank()) {
                if (anchor.locality.contains(state.displayName, ignoreCase = true)) {
                    anchor.locality
                } else {
                    "${anchor.locality}, ${state.displayName}"
                }
            } else {
                state.displayName
            }
            ShubhMuhurtaCalculatorEngine.calculateMuhurats(
                startYear = config.startDate.year,
                startMonth = config.startDate.month,
                startDay = config.startDate.day,
                ceremony = config.ceremony,
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude,
                locationLabel = resolvedLoc,
                almanacName = almanac.nativeName,
                daysToScan = config.daysToScan,
                timePreference = config.timePreference,
                includePersonalMatch = config.includePersonalMatch,
                userRashi = VedicRashi.byIndex(rashiIdx),
                userNakshatraIndex = nakIdx
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val upcomingShubhMuhurats: StateFlow<List<ShubhMuhuratWindow>> =
        combine(
            _selectedDate,
            _selectedMuhuratCeremony,
            selectedLanguage,
            _selectedState,
            activeRegionalAlmanac
        ) { date, ceremony, lang, state, almanac ->
            PanchangSuiteEngine.findUpcomingShubhMuhurats(
                startYear = date.year,
                startMonth = date.month,
                startDay = date.day,
                ceremony = ceremony,
                language = lang,
                state = state,
                almanacName = almanac.nativeName
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val choghadiyaTimeline: StateFlow<List<ChoghadiyaSlot>> =
        combine(_selectedDate, _currentMinuteTick) { date, minuteTick ->
            PanchangSuiteEngine.computeChoghadiyaTimeline(
                year = date.year,
                monthOneBased = date.month,
                day = date.day,
                currentMinutesOfDay = minuteTick
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val monthVratObservances: StateFlow<List<VratObservanceEntry>> =
        combine(_displayedYear, _displayedMonth, selectedLanguage, _selectedState) { year, month, lang, state ->
            PanchangSuiteEngine.computeVratObservancesForMonth(
                year = year,
                monthOneBased = month,
                language = lang,
                state = state
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val kundaliDailyCompatibility: StateFlow<KundaliDailyCompatibility> =
        combine(
            _selectedDate,
            _userRashiIndex,
            _userNakshatraIndex,
            selectedLanguage,
            _selectedState
        ) { date, rashiIdx, nakIdx, lang, state ->
            PanchangSuiteEngine.computeKundaliCompatibility(
                year = date.year,
                monthOneBased = date.month,
                day = date.day,
                userRashi = VedicRashi.byIndex(rashiIdx),
                userNakshatraIndex = nakIdx,
                language = lang,
                state = state
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                PanchangSuiteEngine.computeKundaliCompatibility(
                    year = today.year,
                    monthOneBased = today.month,
                    day = today.day,
                    userRashi = VedicRashi.byIndex(guestStore.getUserRashiIndex()),
                    userNakshatraIndex = guestStore.getUserNakshatraIndex(),
                    language = initialLanguage,
                    state = initialState
                )
            )

    // --- Lunar Anniversaries, Daily Sankalp, Japamala, Grahan/Gochar & Panjika Comparison (Auto-Updating) ---
    private val _systemDateTick = MutableStateFlow(today)

    val currentDatePanchang: StateFlow<PanchangInfo> =
        combine(
            _systemDateTick,
            selectedLanguage,
            _selectedState,
            _locationAnchor,
            _panchangUseLiveMoment,
            _currentMinuteTick
        ) { args ->
            val sysDate = args[0] as CalendarDate
            val lang = args[1] as IndianLanguage
            val state = args[2] as IndianState
            val anchor = args[3] as ActiveLocationAnchor
            val useLive = args[4] as Boolean
            val minuteTick = args[5] as Int
            val label = if (!anchor.locality.isNullOrBlank()) {
                if (anchor.locality.contains(state.displayName, ignoreCase = true)) {
                    anchor.locality
                } else {
                    "${anchor.locality}, ${state.displayName}"
                }
            } else {
                state.displayName
            }
            PanchangEngine.computeForDate(
                year = sysDate.year,
                monthOneBased = sysDate.month,
                day = sysDate.day,
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude,
                locationLabel = label,
                isGpsLocation = anchor.isGpsLocation,
                observationMinuteIst = if (useLive) minuteTick else null
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialTodayPanchang
            )

    val resolvedLunarAnniversaries: StateFlow<List<ResolvedLunarAnniversary>> =
        combine(
            guestStore.lunarAnniversariesFlow,
            _systemDateTick,
            selectedLanguage,
            _selectedState,
            _locationAnchor
        ) { records, refDate, lang, state, anchor ->
            LunarAnniversaryEngine.resolveAllSorted(
                records = records,
                fromYear = refDate.year,
                fromMonth = refDate.month,
                fromDay = refDate.day,
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val sankalpProfile: StateFlow<SankalpProfile> = guestStore.sankalpProfileFlow

    val dailySankalp: StateFlow<DailySankalpResult> =
        combine(
            _selectedDate,
            selectedDatePanchang,
            sankalpProfile,
            selectedLanguage
        ) { date, panchangInfo, profile, lang ->
            SankalpAndJapamalaEngine.buildDailySankalp(
                year = date.year,
                monthOneBased = date.month,
                day = date.day,
                panchang = panchangInfo,
                profile = profile,
                language = lang
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                SankalpAndJapamalaEngine.buildDailySankalp(
                    year = today.year,
                    monthOneBased = today.month,
                    day = today.day,
                    panchang = initialTodayPanchang,
                    profile = guestStore.sankalpProfileFlow.value,
                    language = initialLanguage
                )
            )

    val japamalaState: StateFlow<JapamalaState> = guestStore.japamalaStateFlow

    val grahanLiveStatuses: StateFlow<List<GrahanLiveStatus>> =
        _currentMinuteTick
            .map { GrahanGocharEngine.evaluateLiveGrahanStatuses(System.currentTimeMillis()) }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                emptyList()
            )

    val planetaryTransits: StateFlow<List<PlanetaryTransitEvent>> =
        _selectedDate
            .map { date -> GrahanGocharEngine.evaluatePlanetaryTransits(date.toIso()) }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                emptyList()
            )

    private val _panjikaComparisonMode = MutableStateFlow(PanjikaComparisonMode.ODIA_EDITIONS)
    val panjikaComparisonMode: StateFlow<PanjikaComparisonMode> = _panjikaComparisonMode.asStateFlow()

    val panjikaComparisonReport: StateFlow<PanjikaComparisonReport> =
        combine(_selectedDate, _panjikaComparisonMode, selectedLanguage) { date, mode, lang ->
            PanjikaComparisonEngine.compareForDate(
                year = date.year,
                monthOneBased = date.month,
                day = date.day,
                mode = mode,
                displayLanguage = lang
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                PanjikaComparisonEngine.compareForDate(
                    year = today.year,
                    monthOneBased = today.month,
                    day = today.day,
                    mode = PanjikaComparisonMode.ODIA_EDITIONS,
                    displayLanguage = initialLanguage
                )
            )

    // --- Namakaran, Live Temple Niti, Vastu Disha Shool, Numerology, Prasad Recipes & Long Weekends ---
    private val _favoriteBabyNameIds = MutableStateFlow(guestStore.getFavoriteBabyNameIds())
    val favoriteBabyNameIds: StateFlow<Set<String>> = _favoriteBabyNameIds.asStateFlow()

    private val _checkedRecipeIngredientIds = MutableStateFlow(guestStore.getCheckedRecipeIngredientIds())
    val checkedRecipeIngredientIds: StateFlow<Set<String>> = _checkedRecipeIngredientIds.asStateFlow()

    private val _numerologyDob = MutableStateFlow(guestStore.getNumerologyDob())
    val numerologyDob: StateFlow<Triple<Int, Int, Int>> = _numerologyDob.asStateFlow()

    val savedKundliMatches: StateFlow<List<com.example.data.panchang.SavedKundliMatchRecord>> =
        guestStore.savedKundliMatchesFlow

    val liveTempleStatuses: StateFlow<List<LiveTempleNitiStatus>> =
        _currentMinuteTick
            .map { TempleNitiScheduleEngine.computeLiveStatuses() }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                emptyList()
            )

    val todayDishaShool: StateFlow<DailyDishaShoolInfo> =
        _selectedDate
            .map { date -> VastuDishaShoolEngine.computeDishaShoolForDate(date.year, date.month, date.day) }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                VastuDishaShoolEngine.computeDishaShoolForDate(today.year, today.month, today.day)
            )

    val longWeekendOpportunities: StateFlow<List<LongWeekendOpportunity>> =
        combine(_displayedYear, _selectedState, _selectedLanguageCode) { year, state, langCode ->
            LongWeekendPlannerEngine.findLongWeekends(year, state, langCode)
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                emptyList()
            )

    // --- Daily / Weekly / Monthly / Yearly Vedic Horoscope (Rashifal) with Auto-Updates ---
    private val horoscopeAutoStore = HoroscopeAutoStore(appContext)
    private val horoscopeSyncService = HoroscopeLiveSyncService()

    val horoscopeAutoState: StateFlow<HoroscopeAutoState> = horoscopeAutoStore.stateFlow

    private val _selectedHoroscopePeriod = MutableStateFlow(HoroscopePeriod.DAILY)
    val selectedHoroscopePeriod: StateFlow<HoroscopePeriod> = _selectedHoroscopePeriod.asStateFlow()

    val horoscopeReport: StateFlow<VedicHoroscopeReport> =
        combine(
            _selectedDate,
            _userRashiIndex,
            _selectedHoroscopePeriod,
            selectedLanguage,
            _selectedState
        ) { date, rashiIdx, period, lang, state ->
            VedicHoroscopeEngine.computeHoroscope(
                rashi = VedicRashi.byIndex(rashiIdx),
                period = period,
                year = date.year,
                monthOneBased = date.month,
                day = date.day,
                language = lang,
                state = state
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                VedicHoroscopeEngine.computeHoroscope(
                    rashi = VedicRashi.byIndex(guestStore.getUserRashiIndex()),
                    period = HoroscopePeriod.DAILY,
                    year = today.year,
                    monthOneBased = today.month,
                    day = today.day,
                    language = initialLanguage,
                    state = initialState
                )
            )

    // --- 7 New Integrated Bharat Calendar Features (Auto-Updated & Cloud/Local Synced) ---
    private val vratTrackerStore = VratTrackerStore(appContext)
    private val yatraChecklistStore = YatraChecklistStore(appContext)
    private val familyCircleLocalStore = FamilyCircleLocalStore(appContext)
    private val watchSyncStore = WatchSyncStore(appContext)

    // 1. Multi-Era Bidirectional Date Converter
    private val _eraConverterSelectedEra = MutableStateFlow(EraCalendarKind.VIKRAM_SAMVAT)
    val eraConverterSelectedEra: StateFlow<EraCalendarKind> = _eraConverterSelectedEra.asStateFlow()

    private val _eraManualOverrideSnapshot = MutableStateFlow<MultiEraConversionSnapshot?>(null)

    val eraConverterSnapshot: StateFlow<MultiEraConversionSnapshot> =
        combine(
            _selectedDate,
            selectedLanguage,
            _selectedState,
            _locationAnchor,
            _eraManualOverrideSnapshot
        ) { date, lang, state, anchor, overrideSnap ->
            overrideSnap ?: MultiEraDateConverterEngine.convertFromGregorian(
                year = date.year,
                monthOneBased = date.month,
                day = date.day,
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                MultiEraDateConverterEngine.convertFromGregorian(
                    year = today.year,
                    monthOneBased = today.month,
                    day = today.day,
                    language = initialLanguage,
                    state = initialState
                )
            )

    // 2. Vrat & Parana Countdown Tracker
    val vratTrackerPrefs: StateFlow<VratTrackerPrefsState> = vratTrackerStore.stateFlow

    val vratScheduleWindows: StateFlow<List<TrackedVratWindow>> =
        combine(
            _systemDateTick,
            selectedLanguage,
            _selectedState,
            _locationAnchor
        ) { refDate, lang, state, anchor ->
            VratParanaTrackerEngine.buildUpcomingSchedule(
                fromYear = refDate.year,
                fromMonth = refDate.month,
                fromDay = refDate.day,
                daysToScan = 75,
                nowMillis = System.currentTimeMillis(),
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                emptyList()
            )

    // 3. Pilgrimage & Yatra Calendar Guides
    private val _yatraRegionFilter = MutableStateFlow(YatraRegion.ALL)
    val yatraRegionFilter: StateFlow<YatraRegion> = _yatraRegionFilter.asStateFlow()

    private val _yatraSearchQuery = MutableStateFlow("")
    val yatraSearchQuery: StateFlow<String> = _yatraSearchQuery.asStateFlow()

    val yatraCheckedPackingIds: StateFlow<Set<String>> = yatraChecklistStore.checkedItemIds

    val yatraGuides: StateFlow<List<ResolvedYatraGuide>> =
        combine(
            _systemDateTick,
            _yatraRegionFilter,
            _yatraSearchQuery
        ) { refDate, region, query ->
            PilgrimageYatraCatalog.resolveAllForDate(
                todayYear = refDate.year,
                todayMonth = refDate.month,
                todayDay = refDate.day,
                regionFilter = region,
                query = query
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                PilgrimageYatraCatalog.resolveAllForDate(
                    todayYear = today.year,
                    todayMonth = today.month,
                    todayDay = today.day
                )
            )

    // 4. Family Circle & Shared Puja Planner
    private val _selectedFamilyCircleId = MutableStateFlow<String?>(null)
    private val _isFamilyCircleBusy = MutableStateFlow(false)
    val isFamilyCircleBusy: StateFlow<Boolean> = _isFamilyCircleBusy.asStateFlow()

    val familyCircles: StateFlow<List<FamilyCircle>> =
        if (currentUserId != null && repository != null) {
            repository.observeFamilyCircles(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing family circles", firestoreError ?: error)
                    emit(emptyList())
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = emptyList()
                )
        } else {
            familyCircleLocalStore.circlesFlow
        }

    val selectedFamilyCircle: StateFlow<FamilyCircle?> =
        combine(familyCircles, _selectedFamilyCircleId) { circles, chosenId ->
            circles.firstOrNull { it.id == chosenId } ?: circles.firstOrNull()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = null
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val familyCircleEvents: StateFlow<List<FamilySharedEvent>> =
        selectedFamilyCircle
            .flatMapLatest { circle ->
                when {
                    circle == null -> flowOf(emptyList())
                    currentUserId != null && repository != null ->
                        repository.observeFamilyCircleEvents(circle.id, currentUserId)
                            .catch { error ->
                                val firestoreError = generateSequence(error) { it.cause }
                                    .filterIsInstance<FirebaseFirestoreException>()
                                    .firstOrNull()
                                if (firestoreError == null && error is CancellationException) throw error
                                Log.w(TAG, "Error observing family circle events", firestoreError ?: error)
                                emit(emptyList())
                            }
                    else -> familyCircleLocalStore.eventsFlow.map { all ->
                        all.filter { it.circleId == circle.id }
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    // 5. Smartwatch / Wear OS Companion & Live Watch Complication Bridge
    val watchBridgePrefs: StateFlow<WatchBridgePrefsState> = watchSyncStore.stateFlow

    val watchComplicationSnapshot: StateFlow<WatchComplicationSnapshot> =
        combine(
            _systemDateTick,
            _currentMinuteTick,
            selectedLanguage,
            _selectedState,
            _locationAnchor
        ) { refDate, minuteTick, lang, state, anchor ->
            val hour = (minuteTick / 60).coerceIn(0, 23)
            val minute = (minuteTick % 60).coerceIn(0, 59)
            WatchPanchangCompanionEngine.buildLiveSnapshot(
                year = refDate.year,
                monthOneBased = refDate.month,
                day = refDate.day,
                nowHour24 = hour,
                nowMinute = minute,
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude,
                nowEpochMs = System.currentTimeMillis()
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                WatchPanchangCompanionEngine.buildLiveSnapshot(
                    year = today.year,
                    monthOneBased = today.month,
                    day = today.day,
                    nowHour24 = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
                    nowMinute = Calendar.getInstance().get(Calendar.MINUTE),
                    language = initialLanguage,
                    state = initialState
                )
            )

    // 6. Panchak, Bhadra & Gandmool Alert Tracker
    val panchakBhadraAlertsEnabled: StateFlow<Boolean> = guestStore.panchakBhadraAlertsEnabledFlow

    val panchakBhadraReport: StateFlow<PanchakBhadraGandmoolReport> =
        combine(
            _selectedDate,
            selectedLanguage,
            _selectedState,
            _locationAnchor
        ) { date, lang, state, anchor ->
            PanchakBhadraGandmoolEngine.computeReport(
                startYear = date.year,
                startMonthOneBased = date.month,
                startDay = date.day,
                daysToScan = 30,
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                PanchakBhadraGandmoolEngine.computeReport(
                    startYear = today.year,
                    startMonthOneBased = today.month,
                    startDay = today.day,
                    daysToScan = 30,
                    language = initialLanguage,
                    state = initialState
                )
            )

    // 7. Shraddha, Pitru Paksha & Tarpan Vidhi Planner
    private val _pitruScheduleYear = MutableStateFlow(today.year)
    val pitruScheduleYear: StateFlow<Int> = _pitruScheduleYear.asStateFlow()
    val checkedTarpanStepIds: StateFlow<Set<String>> = guestStore.checkedTarpanStepIdsFlow

    val pitruPakshaSchedule: StateFlow<PitruPakshaYearlySchedule> =
        combine(
            _pitruScheduleYear,
            _systemDateTick,
            selectedLanguage,
            _selectedState,
            _locationAnchor
        ) { targetYear, refDate, lang, state, anchor ->
            ShraddhaPitruPakshaEngine.computeScheduleForYear(
                targetYear = targetYear,
                referenceYear = refDate.year,
                referenceMonthOneBased = refDate.month,
                referenceDay = refDate.day,
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                ShraddhaPitruPakshaEngine.computeScheduleForYear(
                    targetYear = today.year,
                    referenceYear = today.year,
                    referenceMonthOneBased = today.month,
                    referenceDay = today.day,
                    language = initialLanguage,
                    state = initialState
                )
            )

    // 8. Festival & Samagri Budget + Guest RSVP Organizer
    val festivalPlanProjects: StateFlow<List<FestivalPlanProject>> = guestStore.festivalPlanProjectsFlow

    // 9. Interactive Daily Sankalp & Panchang Quiz
    val quizProgress: StateFlow<QuizLearningProgress> = guestStore.quizProgressFlow

    val dailyQuizSet: StateFlow<DailyPanchangQuizSet> =
        combine(
            _systemDateTick,
            currentDatePanchang,
            allStateHolidaysForYear,
            _selectedState,
            selectedLanguage,
            _useNativeNumerals
        ) { args ->
            val refDate = args[0] as CalendarDate
            val curPanchang = args[1] as PanchangInfo
            @Suppress("UNCHECKED_CAST")
            val stateHolidays = args[2] as List<HolidayRecord>
            val state = args[3] as IndianState
            val lang = args[4] as IndianLanguage
            val nativeNum = args[5] as Boolean
            PanchangQuizEngine.generateDailyQuiz(
                year = refDate.year,
                monthOneBased = refDate.month,
                day = refDate.day,
                panchang = curPanchang,
                upcomingHolidays = stateHolidays,
                state = state,
                language = lang,
                useNativeNumerals = nativeNum
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                PanchangQuizEngine.generateDailyQuiz(
                    year = today.year,
                    monthOneBased = today.month,
                    day = today.day,
                    panchang = initialTodayPanchang,
                    upcomingHolidays = HolidayDatabase.forStateAndYear(initialState, today.year),
                    state = initialState,
                    language = initialLanguage,
                    useNativeNumerals = guestStore.getUseNativeNumerals()
                )
            )

    private var aiPanchangJob: Job? = null
    private var startupAutoSyncJob: Job? = null
    private var lastAiPanchangKey: String? = null
    private var lastObservedSystemDateIso: String = today.toIso()
    private var hasSyncedInitialSettings = false
    private var lastDailySyncFailureMs: Long = 0L
    private var lastOdiaSyncFailureMs: Long = 0L
    private var lastHoroscopeSyncFailureMs: Long = 0L
    private var lastStateHolidayFailureMs: Long = 0L

    private fun isNetworkAvailable(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val active = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(active) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } catch (_: Exception) {
            true
        }
    }

    private fun isCooldownElapsed(lastFailureMs: Long): Boolean {
        if (lastFailureMs <= 0L) return true
        return (System.currentTimeMillis() - lastFailureMs) >= BACKGROUND_RETRY_COOLDOWN_MS
    }

    init {
        val autoSyncCfg = appAutoSyncStore.currentState()
        val alertsEnabled = _notificationsEnabled.value && autoSyncCfg.autoSyncEnabled
        val muhuratAlertsEnabled = _muhuratNotificationsEnabled.value && autoSyncCfg.autoSyncEnabled
        val dailyEnabled = _dailyPanchangNotificationsEnabled.value
        val dailyHour = _dailyPanchangNotificationHour.value
        val odiaEnabled = odiaStore.currentState().autoUpdateEnabled && autoSyncCfg.autoUpdateEnabled
        val appAutoUpdate = autoSyncCfg.autoUpdateEnabled

        guestStore.rolloverQuizDateIfNeeded(today.toIso())
        viewModelScope.launch(Dispatchers.IO) {
            val upcomingForSeed = HolidayDatabase.upcomingHolidaysWithinDays(
                fromCalendar = Calendar.getInstance(),
                withinDays = 120,
                state = initialState
            ).map { it.holiday }
            guestStore.seedFestivalPlansIfEmpty(
                FestivalBudgetRsvpEngine.createSeededDefaults(upcomingForSeed, initialLanguage)
            )
            FestivalNotificationHelper.createNotificationChannel(appContext)
            FestivalAlertScheduler.syncPeriodicSchedule(appContext, alertsEnabled)
            MuhuratAlertScheduler.syncPeriodicSchedule(appContext, muhuratAlertsEnabled)
            DailyPanchangNotificationScheduler.syncDailySchedule(
                context = appContext,
                enabled = dailyEnabled,
                targetHourOfDay = dailyHour
            )
            OdiaCalendarSyncScheduler.syncSchedule(appContext, odiaEnabled)
            AppDailyAutoSyncScheduler.syncDailySchedule(appContext, appAutoUpdate)
            val queue = AuspiciousTimingPushScheduler.syncAllTimedPushes(appContext)
            val topics = PushTopicSubscriptionManager.syncSubscriptions(appContext)
            _scheduledAuspiciousPushQueue.value = queue
            _subscribedFcmTopics.value = topics

            // Seed local Room SQLite fallback cache with rolling Daily Panchang + current year festivals
            runCatching {
                val anchor = _locationAnchor.value
                offlineRoomRepository.warmOfflineWindow(
                    centerYear = today.year,
                    centerMonth = today.month,
                    centerDay = today.day,
                    language = selectedLanguage.value,
                    state = _selectedState.value,
                    latitude = anchor.latitude,
                    longitude = anchor.longitude,
                    locationLabel = anchor.locality ?: _selectedState.value.displayName,
                    isGpsLocation = anchor.isGpsLocation,
                    daysBefore = 7,
                    daysAfter = 23
                )
            }.onFailure { err ->
                Log.w(TAG, "Background Room cache warm skipped", err)
            }
        }

        // Persist every viewed Daily Panchang calculation into the local Room fallback cache
        viewModelScope.launch(Dispatchers.IO) {
            selectedDatePanchang.collect { info ->
                runCatching {
                    offlineRoomRepository.cacheCalculatedPanchang(
                        panchang = info,
                        languageCode = _selectedLanguageCode.value,
                        state = _selectedState.value,
                        sourceTag = CachedDailyPanchangEntity.SOURCE_OFFLINE_CALC
                    )
                }
            }
        }

        if (currentUserId != null && repository != null) {
            migrateGuestEventsIfAny(repository)
            viewModelScope.launch {
                eventsState.collect { state ->
                    if (state is FirestoreUiState.Success) {
                        guestStore.cacheSyncedEventsForReminders(state.data)
                        _lastCloudSyncEpochMs.value = System.currentTimeMillis()
                    }
                }
            }
            viewModelScope.launch {
                settingsState.collect { state ->
                    if (state is FirestoreUiState.Success && !hasSyncedInitialSettings) {
                        hasSyncedInitialSettings = true
                        val cloudSettings = state.data
                        if (cloudSettings != null) {
                            _selectedLanguageCode.value = cloudSettings.preferredLanguageCode
                            _selectedState.value = IndianState.fromCode(cloudSettings.selectedStateCode)
                            _useNativeNumerals.value = cloudSettings.useNativeNumerals
                            guestStore.saveSettings(
                                cloudSettings.preferredLanguageCode,
                                cloudSettings.selectedStateCode,
                                cloudSettings.useNativeNumerals
                            )
                            FestivalAlertScheduler.syncPeriodicSchedule(appContext, _notificationsEnabled.value)
                        } else {
                            // Seed cloud settings from the guest preferences on first sign-in
                            persistSettings()
                        }
                    }
                }
            }
        }
    }

    private fun migrateGuestEventsIfAny(repo: CalendarRepository) {
        val pending = guestStore.getGuestEvents()
        if (pending.isEmpty()) return
        viewModelScope.launch {
            val migratedIds = mutableSetOf<String>()
            pending.forEach { evt ->
                val res = repo.addEvent(
                    title = evt.title,
                    notes = evt.notes,
                    dateIso = evt.dateIso,
                    timeLabel = evt.timeLabel,
                    category = evt.parsedCategory(),
                    stateCode = evt.stateCode,
                    languageCode = evt.languageCode,
                    reminderEnabled = evt.reminderEnabled,
                    reminderLeadDays = evt.reminderLeadDays.coerceIn(0, 14)
                )
                if (res.isSuccess) {
                    migratedIds.add(evt.id)
                }
            }
            if (migratedIds.isNotEmpty()) {
                guestStore.removeEventsByIds(migratedIds)
                _actionMessage.value = "Synced ${migratedIds.size} local event(s) to Google Cloud"
            }
        }
    }

    fun selectDate(date: CalendarDate) {
        _eraManualOverrideSnapshot.value = null
        _selectedDate.value = date
        _displayedYear.value = date.year
        _displayedMonth.value = date.month
    }

    fun selectDateIso(dateIso: String) {
        val parts = dateIso.split("-")
        if (parts.size != 3) return
        val y = parts[0].toIntOrNull() ?: return
        val m = parts[1].toIntOrNull() ?: return
        val d = parts[2].toIntOrNull() ?: return
        if (m in 1..12 && d in 1..31) {
            selectDate(CalendarDate(y.coerceIn(2025, 2027), m, d))
        }
    }

    fun jumpToToday() {
        _eraManualOverrideSnapshot.value = null
        val now = CalendarDate.today()
        _selectedDate.value = now
        _displayedYear.value = now.year
        _displayedMonth.value = now.month
    }

    fun previousMonth() {
        val m = _displayedMonth.value
        val y = _displayedYear.value
        if (m == 1) {
            _displayedMonth.value = 12
            _displayedYear.value = (y - 1).coerceAtLeast(2025)
        } else {
            _displayedMonth.value = m - 1
        }
    }

    fun nextMonth() {
        val m = _displayedMonth.value
        val y = _displayedYear.value
        if (m == 12) {
            _displayedMonth.value = 1
            _displayedYear.value = (y + 1).coerceAtMost(2027)
        } else {
            _displayedMonth.value = m + 1
        }
    }

    fun setDisplayedYear(year: Int) {
        val safeYear = year.coerceIn(2025, 2027)
        _displayedYear.value = safeYear
        if (appAutoSyncStore.currentState().autoUpdateEnabled) {
            fetchStateHolidaysNow(state = _selectedState.value, year = safeYear, force = false)
        }
    }

    fun completeLaunchLanguageSelection(
        languageCode: String,
        useNativeNumerals: Boolean = _useNativeNumerals.value,
        stateCode: String? = null,
        rashiIndex: Int? = null,
        nakshatraIndex: Int? = null
    ) {
        val normalized = I18nLocaleManager.normalizeLanguageCode(languageCode)
        _selectedLanguageCode.value = normalized
        _useNativeNumerals.value = useNativeNumerals
        _followSystemLanguage.value = false
        if (!stateCode.isNullOrBlank()) {
            val chosenState = IndianState.fromCode(stateCode)
            if (_selectedState.value != chosenState) {
                _selectedState.value = chosenState
                guestStore.clearLocationAnchor()
                _locationAnchor.value = ActiveLocationAnchor(
                    latitude = chosenState.centerLat,
                    longitude = chosenState.centerLon,
                    locality = null,
                    isGpsLocation = false
                )
            }
        }
        if (rashiIndex != null || nakshatraIndex != null) {
            val safeRashi = (rashiIndex ?: _userRashiIndex.value).coerceIn(0, 11)
            val safeNak = (nakshatraIndex ?: _userNakshatraIndex.value).coerceIn(0, 26)
            _userRashiIndex.value = safeRashi
            _userNakshatraIndex.value = safeNak
            guestStore.saveUserKundaliProfile(safeRashi, safeNak)
        }
        guestStore.markLanguageSelected(normalized)
        _hasSelectedLanguage.value = true
        I18nLocaleManager.syncAndroidAppLocale(appContext, normalized)
        persistSettings()
        syncSmartFeaturesSnapshotNow(force = true)
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
        onAppForegroundOrDateTick()
    }

    fun selectLanguage(languageCode: String) {
        val normalized = I18nLocaleManager.normalizeLanguageCode(languageCode)
        _selectedLanguageCode.value = normalized
        _followSystemLanguage.value = false
        guestStore.markLanguageSelected(normalized)
        _hasSelectedLanguage.value = true
        I18nLocaleManager.syncAndroidAppLocale(appContext, normalized)
        persistSettings()
        FestivalNotificationHelper.createNotificationChannel(appContext, normalized)
        syncTimedAuspiciousPushesAndTopics()
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
        syncWatchBridgeIfStaleOrForced(force = false)
        val resolvedLang = IndianLanguageRegistry.byCode(normalized)
        val profile = com.example.data.holidays.LanguageHolidayMapper.profileFor(normalized)
        _actionMessage.value = "${resolvedLang.nativeName} (${resolvedLang.englishName}) · ${profile.traditionalCalendarSystem}"
        if (appAutoSyncStore.currentState().autoUpdateEnabled) {
            syncDailyPanjikaNow(force = false)
        }
    }

    fun toggleFollowSystemLanguage(enabled: Boolean) {
        guestStore.setFollowSystemLanguage(enabled)
        _followSystemLanguage.value = enabled
        if (enabled) {
            val systemCode = I18nLocaleManager.resolveSystemLanguageCode()
            _selectedLanguageCode.value = systemCode
            I18nLocaleManager.syncAndroidAppLocale(appContext, null)
            val resolvedLang = IndianLanguageRegistry.byCode(systemCode)
            _actionMessage.value = "Following device language: ${resolvedLang.nativeName} (${resolvedLang.englishName})"
        } else {
            val activeCode = I18nLocaleManager.normalizeLanguageCode(_selectedLanguageCode.value)
            I18nLocaleManager.syncAndroidAppLocale(appContext, activeCode)
            val resolvedLang = IndianLanguageRegistry.byCode(activeCode)
            _actionMessage.value = "App language pinned to ${resolvedLang.nativeName} (${resolvedLang.englishName})"
        }
        persistSettings()
        FestivalNotificationHelper.createNotificationChannel(appContext, _selectedLanguageCode.value)
        syncTimedAuspiciousPushesAndTopics()
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
        if (appAutoSyncStore.currentState().autoUpdateEnabled) {
            syncDailyPanjikaNow(force = false)
        }
    }

    fun selectPanjikaForLanguage(languageCode: String, almanacIdOrName: String) {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        val lang = IndianLanguageRegistry.byCode(code)
        val resolved = RegionalPanjikaCatalog.resolveAlmanac(lang.code, almanacIdOrName)
        guestStore.saveSelectedPanjika(lang.code, resolved.id)
        _selectedPanjikasByLanguage.value = guestStore.getAllSelectedPanjikas()

        if (lang.code == "or") {
            val odiaMatch = OdiaPanjikaEdition.entries.firstOrNull {
                it.id.equals(resolved.id, ignoreCase = true) ||
                    it.englishName.equals(resolved.name, ignoreCase = true)
            }
            if (odiaMatch != null) {
                odiaStore.setSelectedEdition(odiaMatch)
                if (_odiaEditionFilter.value != null) {
                    _odiaEditionFilter.value = odiaMatch
                }
            }
        }

        val languageChanged = !_selectedLanguageCode.value.equals(lang.code, ignoreCase = true)
        if (languageChanged) {
            _selectedLanguageCode.value = lang.code
            _followSystemLanguage.value = false
            guestStore.markLanguageSelected(lang.code)
            _hasSelectedLanguage.value = true
            I18nLocaleManager.syncAndroidAppLocale(appContext, lang.code)
            persistSettings()
        } else {
            PanchangAppWidgetProvider.refreshAllWidgets(appContext)
        }

        _actionMessage.value = "${lang.nativeName} · ${resolved.nativeName}"
        if (appAutoSyncStore.currentState().autoUpdateEnabled) {
            syncDailyPanjikaNow(force = languageChanged)
        }
    }

    fun selectState(state: IndianState) {
        _selectedState.value = state
        // Manual region pick resets custom GPS coordinates so Panchang reflects the chosen state's coordinates
        guestStore.clearLocationAnchor()
        _locationAnchor.value = ActiveLocationAnchor(
            latitude = state.centerLat,
            longitude = state.centerLon,
            locality = null,
            isGpsLocation = false
        )
        _locationUiState.value = LocationUiState.Detected(
            state = state,
            detail = "Region: ${state.displayName} (%.2f°N, %.2f°E)".format(state.centerLat, state.centerLon)
        )
        persistSettings()
        syncWatchBridgeIfStaleOrForced(force = false)
        FestivalAlertScheduler.syncPeriodicSchedule(
            appContext,
            _notificationsEnabled.value && appAutoSyncStore.currentState().autoSyncEnabled
        )
        syncTimedAuspiciousPushesAndTopics()
        if (appAutoSyncStore.currentState().autoUpdateEnabled) {
            syncDailyPanjikaNow(force = false)
            fetchStateHolidaysNow(state = state, year = _displayedYear.value, force = false)
        }
    }

    fun togglePanchangLiveMomentMode(useLive: Boolean) {
        _panchangUseLiveMoment.value = useLive
        _currentMinuteTick.value = Calendar.getInstance().let {
            it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE)
        }
        _actionMessage.value = if (useLive) {
            "Panchang set to Live Instantaneous Moment (Tatkalika)"
        } else {
            "Panchang set to Local Sunrise Anchor (Udaya)"
        }
    }

    fun selectPanchangLocationPreset(preset: PanchangLocationPreset) {
        _selectedState.value = preset.state
        guestStore.saveLocationAnchor(
            latitude = preset.latitude,
            longitude = preset.longitude,
            locality = preset.cityName
        )
        _locationAnchor.value = ActiveLocationAnchor(
            latitude = preset.latitude,
            longitude = preset.longitude,
            locality = preset.cityName,
            isGpsLocation = false
        )
        _locationUiState.value = LocationUiState.Detected(
            state = preset.state,
            detail = "Location: ${preset.cityName}, ${preset.state.displayName} (${preset.coordinatesBadge})"
        )
        persistSettings()
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
        _actionMessage.value = "Panchang location set to ${preset.cityName} (${preset.coordinatesBadge})"
        if (_hasSelectedLanguage.value) {
            fetchTodayAiPanchang(force = false)
        }
        if (appAutoSyncStore.currentState().autoUpdateEnabled) {
            fetchStateHolidaysNow(state = preset.state, year = _displayedYear.value, force = false)
        }
    }

    fun setCustomPanchangLocation(
        latitude: Double,
        longitude: Double,
        localityLabel: String,
        state: IndianState = _selectedState.value
    ) {
        val safeLat = latitude.coerceIn(6.0, 38.0)
        val safeLon = longitude.coerceIn(67.0, 98.0)
        val cleanLabel = localityLabel.trim().ifBlank {
            "Custom (${"%.2f".format(safeLat)}°N, ${"%.2f".format(safeLon)}°E)"
        }
        _selectedState.value = state
        guestStore.saveLocationAnchor(
            latitude = safeLat,
            longitude = safeLon,
            locality = cleanLabel
        )
        _locationAnchor.value = ActiveLocationAnchor(
            latitude = safeLat,
            longitude = safeLon,
            locality = cleanLabel,
            isGpsLocation = false
        )
        _locationUiState.value = LocationUiState.Detected(
            state = state,
            detail = "Location: $cleanLabel, ${state.displayName} (%.2f°N, %.2f°E)".format(safeLat, safeLon)
        )
        persistSettings()
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
        _actionMessage.value = "Panchang location updated to $cleanLabel (%.2f°N, %.2f°E)".format(safeLat, safeLon)
        if (_hasSelectedLanguage.value) {
            fetchTodayAiPanchang(force = false)
        }
    }

    fun updateNotificationSettings(
        enabled: Boolean = _notificationsEnabled.value,
        leadDays: Int = _notificationLeadDays.value,
        regionalOnly: Boolean = _regionalOnlyAlerts.value
    ) {
        _notificationsEnabled.value = enabled
        _notificationLeadDays.value = leadDays.coerceIn(0, 14)
        _regionalOnlyAlerts.value = regionalOnly
        guestStore.saveNotificationPreferences(
            enabled = _notificationsEnabled.value,
            leadDays = _notificationLeadDays.value,
            regionalOnly = _regionalOnlyAlerts.value
        )
        FestivalAlertScheduler.syncPeriodicSchedule(
            context = appContext,
            enabled = _notificationsEnabled.value,
            targetHourOfDay = _notificationHour.value,
            targetMinute = _notificationMinute.value
        )
        syncTimedAuspiciousPushesAndTopics()
    }

    fun setNotificationTime(hourOfDay: Int, minute: Int) {
        val safeHour = hourOfDay.coerceIn(4, 21)
        val safeMinute = minute.coerceIn(0, 59)
        _notificationHour.value = safeHour
        _notificationMinute.value = safeMinute
        guestStore.saveNotificationTime(safeHour, safeMinute)
        FestivalAlertScheduler.syncPeriodicSchedule(
            context = appContext,
            enabled = _notificationsEnabled.value,
            targetHourOfDay = safeHour,
            targetMinute = safeMinute
        )
    }

    fun toggleNotificationSignificance(significance: CulturalSignificance) {
        val updated = _notificationSignificances.value.toMutableSet().apply {
            if (!add(significance)) remove(significance)
        }
        setNotificationSignificances(updated)
    }

    fun setNotificationSignificances(significances: Set<CulturalSignificance>) {
        val nonEmpty = if (significances.isEmpty()) CulturalSignificance.entries.toSet() else significances
        _notificationSignificances.value = nonEmpty
        guestStore.saveNotificationSignificances(nonEmpty)
        FestivalAlertScheduler.syncPeriodicSchedule(
            context = appContext,
            enabled = _notificationsEnabled.value,
            targetHourOfDay = _notificationHour.value,
            targetMinute = _notificationMinute.value
        )
    }

    fun toggleMutedHolidayAlert(holiday: HolidayRecord) {
        val key = holiday.canonicalPreferenceKey()
        val updated = _mutedHolidayAlertKeys.value.toMutableSet().apply {
            if (!add(key)) remove(key)
        }
        _mutedHolidayAlertKeys.value = updated
        guestStore.saveMutedHolidayAlertKeys(updated)
        FestivalAlertScheduler.syncPeriodicSchedule(
            context = appContext,
            enabled = _notificationsEnabled.value,
            targetHourOfDay = _notificationHour.value,
            targetMinute = _notificationMinute.value
        )
    }

    fun unmuteAllHolidayAlerts() {
        _mutedHolidayAlertKeys.value = emptySet()
        guestStore.saveMutedHolidayAlertKeys(emptySet())
        FestivalAlertScheduler.syncPeriodicSchedule(
            context = appContext,
            enabled = _notificationsEnabled.value,
            targetHourOfDay = _notificationHour.value,
            targetMinute = _notificationMinute.value
        )
    }

    fun toggleNotificationReligion(religion: HolidayReligion) {
        val updated = _notificationReligions.value.toMutableSet().apply {
            if (!add(religion)) remove(religion)
        }
        setNotificationReligions(updated)
    }

    fun setNotificationReligions(religions: Set<HolidayReligion>) {
        _notificationReligions.value = religions
        guestStore.saveNotificationReligions(religions)
        FestivalAlertScheduler.syncPeriodicSchedule(
            context = appContext,
            enabled = _notificationsEnabled.value,
            targetHourOfDay = _notificationHour.value,
            targetMinute = _notificationMinute.value
        )
    }

    fun triggerImmediateFestivalAlertCheck() {
        val workId = FestivalAlertScheduler.triggerImmediateCheck(appContext)
        viewModelScope.launch {
            _isCheckingAlerts.value = true
            try {
                FestivalAlertScheduler.observeImmediateWorkInfo(appContext, workId).collect { info ->
                    val summary = FestivalAlertScheduler.workSummaryFrom(info)
                    if (summary != null) {
                        _actionMessage.value = summary
                        _isCheckingAlerts.value = false
                        return@collect
                    }
                }
            } finally {
                _isCheckingAlerts.value = false
            }
        }
    }

    fun updateDailyPanchangNotificationSettings(
        enabled: Boolean = _dailyPanchangNotificationsEnabled.value,
        hourOfDay: Int = _dailyPanchangNotificationHour.value
    ) {
        val safeHour = hourOfDay.coerceIn(4, 21)
        _dailyPanchangNotificationsEnabled.value = enabled
        _dailyPanchangNotificationHour.value = safeHour
        guestStore.saveDailyPanchangNotificationPreferences(
            enabled = enabled,
            hourOfDay = safeHour
        )
        DailyPanchangNotificationScheduler.syncDailySchedule(
            context = appContext,
            enabled = enabled,
            targetHourOfDay = safeHour
        )
        syncTimedAuspiciousPushesAndTopics()
    }

    fun triggerImmediateDailyPanchangNotification() {
        val workId = DailyPanchangNotificationScheduler.triggerImmediatePanchangNotification(appContext)
        viewModelScope.launch {
            _isSendingDailyPanchangNotification.value = true
            try {
                DailyPanchangNotificationScheduler.observeImmediateWorkInfo(appContext, workId).collect { info ->
                    val summary = DailyPanchangNotificationScheduler.workSummaryFrom(info)
                    if (summary != null) {
                        _actionMessage.value = summary
                        _isSendingDailyPanchangNotification.value = false
                        return@collect
                    }
                }
            } finally {
                _isSendingDailyPanchangNotification.value = false
            }
        }
    }

    fun updateMuhuratNotificationSettings(
        enabled: Boolean = _muhuratNotificationsEnabled.value,
        leadDays: Int = _muhuratNotificationLeadDays.value,
        includeDailyWindows: Boolean = _muhuratIncludeDailyWindows.value
    ) {
        val safeLead = leadDays.coerceIn(0, 14)
        _muhuratNotificationsEnabled.value = enabled
        _muhuratNotificationLeadDays.value = safeLead
        _muhuratIncludeDailyWindows.value = includeDailyWindows
        guestStore.saveMuhuratNotificationPreferences(
            enabled = enabled,
            leadDays = safeLead,
            includeDailyWindows = includeDailyWindows,
            ceremonies = _muhuratAlertCeremonies.value
        )
        MuhuratAlertScheduler.syncPeriodicSchedule(appContext, enabled)
        syncTimedAuspiciousPushesAndTopics()
    }

    fun toggleMuhuratAlertCeremony(ceremony: MuhuratCeremony) {
        val updated = _muhuratAlertCeremonies.value.toMutableSet().apply {
            if (!add(ceremony)) remove(ceremony)
        }
        _muhuratAlertCeremonies.value = updated
        guestStore.saveMuhuratNotificationPreferences(
            enabled = _muhuratNotificationsEnabled.value,
            leadDays = _muhuratNotificationLeadDays.value,
            includeDailyWindows = _muhuratIncludeDailyWindows.value,
            ceremonies = updated
        )
        MuhuratAlertScheduler.syncPeriodicSchedule(appContext, _muhuratNotificationsEnabled.value)
    }

    fun toggleAuspiciousPushWindow(window: AuspiciousPushWindow) {
        val updated = _enabledAuspiciousPushWindows.value.toMutableSet().apply {
            if (!add(window)) remove(window)
        }
        _enabledAuspiciousPushWindows.value = updated
        guestStore.saveEnabledAuspiciousPushWindows(updated)
        if (updated.isNotEmpty() && (!_muhuratNotificationsEnabled.value || !_muhuratIncludeDailyWindows.value)) {
            _muhuratNotificationsEnabled.value = true
            _muhuratIncludeDailyWindows.value = true
            guestStore.saveMuhuratNotificationPreferences(
                enabled = true,
                leadDays = _muhuratNotificationLeadDays.value,
                includeDailyWindows = true,
                ceremonies = _muhuratAlertCeremonies.value
            )
        }
        syncTimedAuspiciousPushesAndTopics()
        _actionMessage.value = if (window in updated) {
            "${window.englishTitle} push alerts enabled (${_auspiciousPushLeadMinutes.value} min before)"
        } else {
            "${window.englishTitle} push alerts paused"
        }
    }

    fun selectAuspiciousPushLeadMinutes(leadMinutes: Int) {
        val safe = leadMinutes.coerceIn(0, 60)
        _auspiciousPushLeadMinutes.value = safe
        guestStore.saveAuspiciousPushLeadMinutes(safe)
        syncTimedAuspiciousPushesAndTopics()
        _actionMessage.value = if (safe == 0) {
            "Auspicious timing push alerts set for exact start time"
        } else {
            "Auspicious timing push alerts set for $safe min before start"
        }
    }

    fun toggleFcmCloudPush(enabled: Boolean) {
        _fcmPushEnabled.value = enabled
        guestStore.saveFcmPushEnabled(enabled)
        syncTimedAuspiciousPushesAndTopics()
        _actionMessage.value = if (enabled) {
            "FCM push channels active for festival reminders, daily Panchang updates & Abhijit Muhurat"
        } else {
            "FCM push topics paused (on-device scheduled alerts stay active)"
        }
    }

    fun triggerImmediateAuspiciousTimingPush(
        window: AuspiciousPushWindow = AuspiciousPushWindow.ABHIJIT_MUHURAT
    ) {
        val workId = AuspiciousTimingPushScheduler.triggerImmediateWindowPush(appContext, window)
        viewModelScope.launch {
            _isTestingAuspiciousPush.value = true
            try {
                AuspiciousTimingPushScheduler.observeImmediateWorkInfo(appContext, workId).collect { info ->
                    val summary = AuspiciousTimingPushScheduler.workSummaryFrom(info)
                    if (summary != null) {
                        _actionMessage.value = summary
                        _isTestingAuspiciousPush.value = false
                        return@collect
                    }
                }
            } finally {
                _isTestingAuspiciousPush.value = false
            }
        }
    }

    fun triggerFcmFestivalReminderChannelPreview() {
        viewModelScope.launch(Dispatchers.Default) {
            val lang = selectedLanguage.value
            val state = _selectedState.value
            val upcoming = HolidayDatabase.upcomingHolidaysWithinDays(
                fromCalendar = Calendar.getInstance(),
                withinDays = 90,
                state = state,
                regionalOnly = _regionalOnlyAlerts.value,
                enabledReligions = _notificationReligions.value
            ).firstOrNull()
            val (title, body, dateIso) = if (upcoming != null) {
                val formatted = FestivalNotificationHelper.formatFestivalNotificationContent(
                    holiday = upcoming.holiday,
                    languageCode = lang.code,
                    useNativeNumerals = _useNativeNumerals.value,
                    state = state,
                    daysUntil = upcoming.daysUntil
                )
                Triple("🪔 ${formatted.title}", formatted.bigTextBody, upcoming.holiday.dateIso())
            } else {
                Triple(
                    "🪔 Festival Reminders Channel (${lang.nativeName})",
                    "FCM Festival Reminders channel is ready for ${state.displayName} observances and national holidays.",
                    CalendarDate.today().toIso()
                )
            }
            val posted = FestivalNotificationHelper.postRemotePushNotification(
                context = appContext,
                title = title,
                body = body,
                channelId = FestivalNotificationHelper.CHANNEL_ID,
                dateIso = dateIso,
                openTab = FestivalNotificationHelper.TAB_FESTIVALS
            )
            _actionMessage.value = if (posted) {
                "Test push sent to Festival Reminders FCM channel (${lang.nativeName})"
            } else {
                "Enable notification permission to preview Festival Reminders FCM channel"
            }
        }
    }

    fun triggerFcmDailyPanchangChannelPreview() {
        viewModelScope.launch(Dispatchers.Default) {
            val now = Calendar.getInstance()
            val year = now.get(Calendar.YEAR)
            val month = now.get(Calendar.MONTH) + 1
            val day = now.get(Calendar.DAY_OF_MONTH)
            val lang = selectedLanguage.value
            val state = _selectedState.value
            val anchor = _locationAnchor.value
            val panchang = PanchangEngine.computeForDate(
                year = year,
                monthOneBased = month,
                day = day,
                language = lang,
                state = state,
                latitude = anchor.latitude,
                longitude = anchor.longitude,
                locationLabel = anchor.locality ?: state.displayName,
                isGpsLocation = anchor.isGpsLocation
            )
            val almanac = RegionalPanjikaCatalog.resolveAlmanac(
                lang.code,
                guestStore.getSelectedPanjika(lang.code)
            )
            val todayHolidays = HolidayDatabase.holidaysForDate(year, month, day, state)
            val formatted = FestivalNotificationHelper.formatDailyPanchangNotificationContent(
                year = year,
                monthOneBased = month,
                day = day,
                panchang = panchang,
                languageCode = lang.code,
                useNativeNumerals = _useNativeNumerals.value,
                almanacName = almanac.nativeName,
                todayFestivals = todayHolidays
            )
            val posted = FestivalNotificationHelper.postRemotePushNotification(
                context = appContext,
                title = formatted.title,
                body = formatted.bigTextBody,
                channelId = FestivalNotificationHelper.DAILY_PANCHANG_CHANNEL_ID,
                dateIso = formatted.dateIso,
                openTab = FestivalNotificationHelper.TAB_PANJIKA
            )
            _actionMessage.value = if (posted) {
                "Test push sent to Daily Panchang FCM channel (${lang.nativeName})"
            } else {
                "Enable notification permission to preview Daily Panchang FCM channel"
            }
        }
    }

    fun syncTimedAuspiciousPushesAndTopics() {
        viewModelScope.launch(Dispatchers.IO) {
            val queue = AuspiciousTimingPushScheduler.syncAllTimedPushes(appContext)
            val fallbackPreview = if (queue.isNotEmpty()) {
                queue
            } else if (_enabledAuspiciousPushWindows.value.isNotEmpty()) {
                val anchor = guestStore.getSavedLocationAnchor()
                AuspiciousTimingPushEngine.buildUpcomingPushQueue(
                    enabledWindows = _enabledAuspiciousPushWindows.value,
                    leadMinutes = _auspiciousPushLeadMinutes.value,
                    languageCode = _selectedLanguageCode.value,
                    state = _selectedState.value,
                    useNativeNumerals = _useNativeNumerals.value,
                    latitude = anchor?.latitude,
                    longitude = anchor?.longitude,
                    locality = anchor?.locality
                )
            } else {
                emptyList()
            }
            val topics = PushTopicSubscriptionManager.syncSubscriptions(appContext)
            val scheduledAlarms = com.example.notifications.PanchangAlarmScheduler.rescheduleAllAlarms(appContext)
            _scheduledAuspiciousPushQueue.value = fallbackPreview
            _subscribedFcmTopics.value = topics
            _upcomingPanchangAlarms.value = scheduledAlarms
        }
    }

    fun updatePanchangAlarmPreferences(
        updated: com.example.notifications.PanchangAlarmPreferences
    ) {
        _panchangAlarmPrefs.value = updated
        guestStore.savePanchangAlarmPreferences(updated)
        viewModelScope.launch(Dispatchers.IO) {
            val scheduled = com.example.notifications.PanchangAlarmScheduler.rescheduleAllAlarms(appContext)
            _upcomingPanchangAlarms.value = scheduled
        }
    }

    fun triggerTestPanchangAlarm(type: com.example.notifications.PanchangAlarmType) {
        viewModelScope.launch(Dispatchers.IO) {
            val posted = com.example.notifications.PanchangAlarmScheduler.sendTestAlarmNotification(
                context = appContext,
                type = type
            )
            _actionMessage.value = if (posted) {
                "Sent preview alert for ${type.label}"
            } else {
                "Enable notification permission to preview ${type.label}"
            }
        }
    }

    fun triggerImmediateMuhuratAlertCheck() {
        val workId = MuhuratAlertScheduler.triggerImmediateCheck(appContext)
        viewModelScope.launch {
            _isCheckingMuhuratAlerts.value = true
            try {
                MuhuratAlertScheduler.observeImmediateWorkInfo(appContext, workId).collect { info ->
                    val summary = MuhuratAlertScheduler.workSummaryFrom(info)
                    if (summary != null) {
                        _actionMessage.value = summary
                        _isCheckingMuhuratAlerts.value = false
                        return@collect
                    }
                }
            } finally {
                _isCheckingMuhuratAlerts.value = false
            }
        }
    }

    fun toggleNativeNumerals(enabled: Boolean) {
        _useNativeNumerals.value = enabled
        persistSettings()
    }

    fun toggleUltraHd4kMode(enabled: Boolean) {
        _ultraHd4kEnabled.value = enabled
        guestStore.setUltraHd4kEnabled(enabled)
        _actionMessage.value = if (enabled) {
            "4K Ultra-HD mode enabled across full app"
        } else {
            "Standard HD mode enabled"
        }
    }

    fun selectMuhuratCeremony(ceremony: MuhuratCeremony) {
        _selectedMuhuratCeremony.value = ceremony
        _muhuratCalculatorConfig.value = _muhuratCalculatorConfig.value.copy(ceremony = ceremony)
    }

    fun setMuhuratStartDate(date: CalendarDate) {
        _muhuratCalculatorConfig.value = _muhuratCalculatorConfig.value.copy(startDate = date)
    }

    fun shiftMuhuratStartDateDays(deltaDays: Int) {
        val cur = _muhuratCalculatorConfig.value.startDate
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, cur.year)
            set(Calendar.MONTH, cur.month - 1)
            set(Calendar.DAY_OF_MONTH, cur.day)
            add(Calendar.DAY_OF_MONTH, deltaDays)
        }
        val next = CalendarDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
        _muhuratCalculatorConfig.value = _muhuratCalculatorConfig.value.copy(startDate = next)
    }

    fun setMuhuratScanDays(days: Int) {
        _muhuratCalculatorConfig.value = _muhuratCalculatorConfig.value.copy(
            daysToScan = days.coerceIn(7, 120)
        )
    }

    fun setMuhuratTimePreference(preference: MuhuratTimePreference) {
        _muhuratCalculatorConfig.value = _muhuratCalculatorConfig.value.copy(timePreference = preference)
    }

    fun toggleMuhuratPersonalMatch(enabled: Boolean) {
        _muhuratCalculatorConfig.value = _muhuratCalculatorConfig.value.copy(includePersonalMatch = enabled)
    }

    fun updateUserKundaliProfile(rashiIndex: Int, nakshatraIndex: Int) {
        val safeRashi = rashiIndex.coerceIn(0, 11)
        val safeNak = nakshatraIndex.coerceIn(0, 26)
        _userRashiIndex.value = safeRashi
        _userNakshatraIndex.value = safeNak
        guestStore.saveUserKundaliProfile(safeRashi, safeNak)
        syncSmartFeaturesSnapshotNow(force = true)
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
    }

    fun toggleSamagriItemChecked(itemId: String) {
        _checkedSamagriIds.value = guestStore.toggleSamagriChecked(itemId)
    }

    fun exportMonthly4kWallCalendar(format: WallCalendarExportFormat) {
        viewModelScope.launch {
            val allEvents = (eventsState.value as? FirestoreUiState.Success)?.data.orEmpty()
            val result = WallCalendar4kExporter.exportAndShareWallCalendar(
                context = appContext,
                format = format,
                year = _displayedYear.value,
                monthOneBased = _displayedMonth.value,
                language = selectedLanguage.value,
                useNativeNumerals = _useNativeNumerals.value,
                state = _selectedState.value,
                almanacName = "${activeRegionalAlmanac.value.nativeName} · ${activeRegionalPanjikaProfile.value.nativeCalendarTitle}",
                holidays = monthHolidays.value,
                personalEvents = allEvents
            )
            _actionMessage.value = result.fold(
                onSuccess = { it },
                onFailure = { it.localizedMessage ?: "Failed to export 4K wall calendar." }
            )
        }
    }

    fun exportOdiaWallSheet(
        edition: OdiaPanjikaEdition,
        year: Int,
        monthOneBased: Int,
        scope: OdiaWallExportScope,
        customHeaderTitle: String = ""
    ) {
        viewModelScope.launch {
            _actionMessage.value = "Preparing ${scope.title}…"
            val result = withContext(Dispatchers.IO) {
                OdiaWallSheetExporter.exportAndShare(
                    context = appContext,
                    edition = edition,
                    year = year,
                    monthOneBased = monthOneBased,
                    scope = scope,
                    customHeaderTitle = customHeaderTitle
                )
            }
            _actionMessage.value = result.fold(
                onSuccess = { it },
                onFailure = { it.localizedMessage ?: "Could not export Odia wall-sheet." }
            )
        }
    }

    fun addLunarAnniversary(
        title: String,
        personName: String,
        type: LunarAnniversaryType,
        masaIndex: Int,
        isShukla: Boolean,
        tithiNumber: Int,
        notes: String = "",
        reminderLeadDays: Int = 2,
        autoCreateReminderEvent: Boolean = true
    ) {
        val saved = guestStore.addLunarAnniversary(
            title = title,
            personName = personName,
            type = type,
            masaIndex = masaIndex,
            isShukla = isShukla,
            tithiNumber = tithiNumber,
            notes = notes,
            reminderLeadDays = reminderLeadDays
        )
        val ref = CalendarDate.today()
        val resolved = LunarAnniversaryEngine.resolveUpcoming(
            record = saved,
            fromYear = ref.year,
            fromMonth = ref.month,
            fromDay = ref.day,
            language = selectedLanguage.value,
            state = _selectedState.value,
            latitude = _locationAnchor.value.latitude,
            longitude = _locationAnchor.value.longitude
        )
        if (autoCreateReminderEvent) {
            syncLunarAnniversaryToReminder(resolved)
        } else {
            _actionMessage.value = "${saved.title} saved — next observance on ${resolved.nextDateIso}"
        }
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
    }

    fun deleteLunarAnniversary(id: String) {
        guestStore.deleteLunarAnniversary(id)
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
        _actionMessage.value = "Lunar anniversary removed."
    }

    fun syncLunarAnniversaryToReminder(resolved: ResolvedLunarAnniversary) {
        val label = buildString {
            append(resolved.record.title)
            if (resolved.record.personName.isNotBlank()) {
                append(" · ")
                append(resolved.record.personName)
            }
        }
        val notes = buildString {
            append("${resolved.record.type.label} (${resolved.masaLabel} · ${resolved.pakshaLabel} ${resolved.tithiLabel})")
            if (resolved.record.notes.isNotBlank()) {
                append("\n")
                append(resolved.record.notes)
            }
        }
        addOrUpdateEvent(
            existingEventId = null,
            title = label.take(120),
            notes = notes.take(900),
            dateIso = resolved.nextDateIso,
            timeLabel = "Sunrise Tithi",
            category = EventCategory.FAMILY,
            reminderEnabled = true,
            reminderLeadDays = resolved.record.reminderLeadDays
        )
    }

    fun updateSankalpProfile(devoteeName: String, gotra: String, ishtaDevata: String) {
        guestStore.saveSankalpProfile(devoteeName, gotra, ishtaDevata)
        _actionMessage.value = "Daily Sankalp profile updated."
    }

    fun incrementJapamalaBead() {
        val completedMala = guestStore.incrementJapamalaBead(CalendarDate.today().toIso())
        if (completedMala) {
            _actionMessage.value = "108 beads complete! 1 full Mala added to today's count."
        }
    }

    fun resetJapamalaBeads() {
        guestStore.resetJapamalaBeads(CalendarDate.today().toIso())
    }

    fun selectJapamalaMantra(mantraId: String) {
        guestStore.selectJapamalaMantra(mantraId)
    }

    fun setPanjikaComparisonMode(mode: PanjikaComparisonMode) {
        _panjikaComparisonMode.value = mode
    }

    fun setHolidaySignificanceFilter(significance: CulturalSignificance?) {
        _holidaySignificanceFilter.value = significance
    }

    fun setHolidaySearchQuery(query: String) {
        _holidaySearchQuery.value = query
    }

    fun fetchStateHolidaysNow(
        state: IndianState = _selectedState.value,
        year: Int = _displayedYear.value,
        force: Boolean = true
    ) {
        viewModelScope.launch {
            runStateHolidaySync(state = state, year = year, force = force)
        }
    }

    private suspend fun runStateHolidaySync(
        state: IndianState,
        year: Int,
        force: Boolean
    ) {
        if (!force && (!isNetworkAvailable() || !isCooldownElapsed(lastStateHolidayFailureMs))) {
            runCatching { offlineRoomRepository.getOrSeedFestivalsForStateAndYear(state, year) }
            return
        }
        val result = stateHolidayRepository.fetchOrRefresh(
            state = state,
            year = year,
            language = selectedLanguage.value,
            force = force
        )
        result.fold(
            onSuccess = { list ->
                lastStateHolidayFailureMs = 0L
                runCatching {
                    offlineRoomRepository.cacheFestivalsForBucket(state, year, list)
                }
                if (force) {
                    _actionMessage.value = "Loaded ${list.size} ${state.displayName} holidays ($year) & cached offline in Room"
                }
            },
            onFailure = { err ->
                lastStateHolidayFailureMs = System.currentTimeMillis()
                val offlineRecords = runCatching {
                    offlineRoomRepository.getOrSeedFestivalsForStateAndYear(state, year)
                }.getOrDefault(emptyList())
                if (force) {
                    _actionMessage.value = if (offlineRecords.isNotEmpty()) {
                        "Offline Room fallback active: ${offlineRecords.size} ${state.displayName} holidays ($year)"
                    } else {
                        err.localizedMessage?.takeIf { it.isNotBlank() }
                            ?: "Showing curated holidays for ${state.displayName}"
                    }
                }
            }
        )
    }

    fun warmOfflineRoomDatabaseNow() {
        viewModelScope.launch {
            val lang = selectedLanguage.value
            val state = _selectedState.value
            val anchor = _locationAnchor.value
            val date = _selectedDate.value
            val res = runCatching {
                offlineRoomRepository.warmOfflineWindow(
                    centerYear = _displayedYear.value,
                    centerMonth = date.month,
                    centerDay = date.day,
                    language = lang,
                    state = state,
                    latitude = anchor.latitude,
                    longitude = anchor.longitude,
                    locationLabel = anchor.locality ?: state.displayName,
                    isGpsLocation = anchor.isGpsLocation,
                    daysBefore = 15,
                    daysAfter = 30
                )
            }
            res.fold(
                onSuccess = { summary ->
                    _actionMessage.value =
                        "Saved ${summary.cachedPanchangCount} Panchang days (${summary.languageNativeName}) & ${summary.cachedFestivalCount} festivals to Room offline DB"
                },
                onFailure = { err ->
                    _actionMessage.value = err.localizedMessage ?: "Unable to pre-cache offline Room data"
                }
            )
        }
    }

    fun clearOfflineRoomCacheNow() {
        viewModelScope.launch {
            runCatching { offlineRoomRepository.clearAllCache() }
            _actionMessage.value = "Cleared local Room offline cache"
        }
    }

    fun selectCommunity(community: IndianCommunity) {
        communityCalendarRepository.selectCommunity(community)
        _actionMessage.value = "${community.localizedName(selectedLanguage.value.code)} · ${community.sacredCalendarName}"
        if (appAutoSyncStore.currentState().autoUpdateEnabled && isNetworkAvailable()) {
            fetchCommunityCalendarNow(community = community, force = false)
        }
    }

    fun fetchCommunityCalendarNow(
        community: IndianCommunity = communityCalendarRepository.readSelectedCommunity(),
        state: IndianState = _selectedState.value,
        year: Int = _displayedYear.value,
        force: Boolean = true
    ) {
        viewModelScope.launch {
            runCommunityCalendarSync(community = community, state = state, year = year, force = force)
        }
    }

    private suspend fun runCommunityCalendarSync(
        community: IndianCommunity,
        state: IndianState,
        year: Int,
        force: Boolean
    ) {
        if (!force && (!isNetworkAvailable() || !isCooldownElapsed(lastStateHolidayFailureMs))) {
            return
        }
        val result = communityCalendarRepository.fetchOrRefresh(
            community = community,
            state = state,
            year = year,
            language = selectedLanguage.value,
            force = force
        )
        result.fold(
            onSuccess = { payload ->
                if (force) {
                    _actionMessage.value =
                        "Fetched ${payload.holidays.size} holidays & ${payload.auspiciousDates.size} auspicious dates for ${community.shortLabel}"
                }
            },
            onFailure = { err ->
                if (force) {
                    _actionMessage.value = err.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Showing curated ${community.shortLabel} holidays & auspicious dates"
                }
            }
        )
    }

    fun saveCommunityAuspiciousReminder(record: CommunityAuspiciousDate) {
        addOrUpdateEvent(
            existingEventId = null,
            title = record.localizedName.take(120),
            notes = "${record.community.displayName} · ${record.sacredTiming} · Auspicious for: ${record.auspiciousFor}".take(900),
            dateIso = record.dateIso(),
            timeLabel = record.sacredTiming.take(40),
            category = EventCategory.FESTIVAL,
            reminderEnabled = true,
            reminderLeadDays = 1
        )
    }

    fun togglePanIndiaHolidays(enabled: Boolean) {
        holidayVisibilityStore.setShowPanIndia(enabled)
    }

    fun toggleRegionalStateHolidays(enabled: Boolean) {
        holidayVisibilityStore.setShowRegionalState(enabled)
    }

    fun toggleGazettedOnlyHolidays(enabled: Boolean) {
        holidayVisibilityStore.setGazettedOnly(enabled)
    }

    fun toggleHolidayReligionVisibility(religion: HolidayReligion) {
        holidayVisibilityStore.toggleReligion(religion)
    }

    fun toggleHolidaySignificanceVisibility(significance: CulturalSignificance) {
        holidayVisibilityStore.toggleSignificance(significance)
    }

    fun toggleIndividualHolidayVisibility(holiday: HolidayRecord) {
        val wasVisible = HolidayVisibilityEngine.isHolidayVisible(
            holiday = holiday,
            activeState = _selectedState.value,
            prefs = holidayVisibilityPrefs.value
        )
        holidayVisibilityStore.toggleIndividualHolidayHidden(holiday)
        val label = holiday.localizedTitle(_selectedLanguageCode.value)
        _actionMessage.value = if (wasVisible) {
            "Hidden \"$label\" from calendar"
        } else {
            "Restored \"$label\" to calendar"
        }
    }

    fun setIndividualHolidayVisible(holiday: HolidayRecord, visible: Boolean) {
        holidayVisibilityStore.setIndividualHolidayVisible(holiday, visible)
    }

    fun togglePinHoliday(holiday: HolidayRecord) {
        holidayVisibilityStore.togglePinHoliday(holiday)
    }

    fun applyHolidayVisibilityPreset(preset: VisibilityPreset) {
        holidayVisibilityStore.applyPreset(preset)
        _actionMessage.value = "Visibility set to ${preset.label}"
    }

    fun restoreAllHiddenHolidays() {
        holidayVisibilityStore.restoreAllHiddenFestivals()
        _actionMessage.value = "Restored all hidden festivals"
    }

    fun resetHolidayVisibilityPreferences() {
        holidayVisibilityStore.resetDefaults()
        _actionMessage.value = "Reset festival visibility to show all traditions"
    }

    fun detectLocationAndSetState(autoSuggestLanguage: Boolean = false) {
        viewModelScope.launch {
            _locationUiState.value = LocationUiState.Detecting
            when (val result = locationDetector.detectUserState()) {
                is LocationDetectionResult.DetectedInIndia -> {
                    _selectedState.value = result.state
                    if (autoSuggestLanguage) {
                        _selectedLanguageCode.value = result.state.primaryLanguageCode
                    }
                    guestStore.saveLocationAnchor(
                        latitude = result.latitude,
                        longitude = result.longitude,
                        locality = result.locality
                    )
                    _locationAnchor.value = ActiveLocationAnchor(
                        latitude = result.latitude,
                        longitude = result.longitude,
                        locality = result.locality,
                        isGpsLocation = true
                    )
                    persistSettings()
                    FestivalAlertScheduler.syncPeriodicSchedule(appContext, _notificationsEnabled.value)
                    val place = result.locality?.let { "$it, ${result.state.displayName}" }
                        ?: result.state.displayName
                    _locationUiState.value = LocationUiState.Detected(
                        state = result.state,
                        detail = "Detected $place (%.2f°N, %.2f°E)".format(result.latitude, result.longitude)
                    )
                    if (_hasSelectedLanguage.value) {
                        fetchTodayAiPanchang(force = false)
                    }
                    if (appAutoSyncStore.currentState().autoUpdateEnabled) {
                        fetchStateHolidaysNow(state = result.state, year = _displayedYear.value, force = false)
                    }
                }

                is LocationDetectionResult.OutsideIndia -> {
                    val where = listOfNotNull(result.locality, result.countryName)
                        .joinToString(", ")
                        .ifBlank { "%.2f, %.2f".format(result.latitude, result.longitude) }
                    guestStore.saveLocationAnchor(
                        latitude = result.latitude,
                        longitude = result.longitude,
                        locality = result.locality ?: result.countryName
                    )
                    PanchangAppWidgetProvider.refreshAllWidgets(appContext)
                    _locationAnchor.value = ActiveLocationAnchor(
                        latitude = result.latitude,
                        longitude = result.longitude,
                        locality = result.locality ?: result.countryName,
                        isGpsLocation = true
                    )
                    _locationUiState.value = LocationUiState.Notice(
                        "GPS detected outside India ($where). Panchang adjusted to coordinates; showing ${_selectedState.value.displayName} holidays."
                    )
                    if (_hasSelectedLanguage.value) {
                        fetchTodayAiPanchang(force = false)
                    }
                }

                is LocationDetectionResult.Unavailable -> {
                    _locationUiState.value = LocationUiState.Notice(result.reason)
                }
            }
        }
    }

    fun addOrUpdateEvent(
        existingEventId: String?,
        title: String,
        notes: String?,
        dateIso: String,
        timeLabel: String?,
        category: EventCategory,
        reminderEnabled: Boolean = false,
        reminderLeadDays: Int = 0
    ) {
        val safeLeadDays = reminderLeadDays.coerceIn(0, 14)
        viewModelScope.launch {
            if (currentUserId != null && repository != null) {
                val result = if (existingEventId.isNullOrBlank()) {
                    repository.addEvent(
                        title = title,
                        notes = notes,
                        dateIso = dateIso,
                        timeLabel = timeLabel,
                        category = category,
                        stateCode = _selectedState.value.code,
                        languageCode = _selectedLanguageCode.value,
                        reminderEnabled = reminderEnabled,
                        reminderLeadDays = safeLeadDays
                    )
                } else {
                    repository.updateEvent(
                        eventId = existingEventId,
                        title = title,
                        notes = notes,
                        dateIso = dateIso,
                        timeLabel = timeLabel,
                        category = category,
                        stateCode = _selectedState.value.code,
                        languageCode = _selectedLanguageCode.value,
                        reminderEnabled = reminderEnabled,
                        reminderLeadDays = safeLeadDays
                    )
                }
                _actionMessage.value = result.fold(
                    onSuccess = {
                        if (reminderEnabled && _notificationsEnabled.value) {
                            FestivalAlertScheduler.triggerImmediateCheck(appContext)
                        }
                        if (existingEventId == null) "Event saved to Firestore cloud" else "Event updated in cloud"
                    },
                    onFailure = { it.localizedMessage ?: "Failed to save event" }
                )
            } else {
                try {
                    if (existingEventId.isNullOrBlank()) {
                        guestStore.addEvent(
                            title = title,
                            notes = notes,
                            dateIso = dateIso,
                            timeLabel = timeLabel,
                            category = category,
                            stateCode = _selectedState.value.code,
                            languageCode = _selectedLanguageCode.value,
                            reminderEnabled = reminderEnabled,
                            reminderLeadDays = safeLeadDays
                        )
                        _actionMessage.value = "Event saved locally"
                    } else {
                        guestStore.updateEvent(
                            eventId = existingEventId,
                            title = title,
                            notes = notes,
                            dateIso = dateIso,
                            timeLabel = timeLabel,
                            category = category,
                            stateCode = _selectedState.value.code,
                            languageCode = _selectedLanguageCode.value,
                            reminderEnabled = reminderEnabled,
                            reminderLeadDays = safeLeadDays
                        )
                        _actionMessage.value = "Event updated locally"
                    }
                    if (reminderEnabled && _notificationsEnabled.value) {
                        FestivalAlertScheduler.triggerImmediateCheck(appContext)
                    }
                } catch (e: Exception) {
                    _actionMessage.value = e.localizedMessage ?: "Failed to save event"
                }
            }
        }
    }

    fun syncCloudEventsAndRemindersNow() {
        val uid = currentUserId
        val repo = repository
        if (uid == null || repo == null) {
            triggerImmediateFestivalAlertCheck()
            return
        }
        if (_isSyncingCloud.value) return
        viewModelScope.launch {
            _isSyncingCloud.value = true
            try {
                migrateGuestEventsIfAny(repo)
                val result = repo.fetchEventsOnce(uid)
                result.fold(
                    onSuccess = { cloudEvents ->
                        guestStore.cacheSyncedEventsForReminders(cloudEvents)
                        _lastCloudSyncEpochMs.value = System.currentTimeMillis()
                        val reminderCount = cloudEvents.count { it.reminderEnabled }
                        FestivalAlertScheduler.triggerImmediateCheck(appContext)
                        _actionMessage.value =
                            "Synced ${cloudEvents.size} cloud event(s) ($reminderCount with reminders)"
                    },
                    onFailure = { err ->
                        _actionMessage.value = err.localizedMessage ?: "Cloud sync unavailable offline."
                    }
                )
            } finally {
                _isSyncingCloud.value = false
            }
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            if (currentUserId != null && repository != null) {
                val result = repository.deleteEvent(eventId)
                _actionMessage.value = result.fold(
                    onSuccess = { "Event deleted" },
                    onFailure = { it.localizedMessage ?: "Failed to delete event" }
                )
            } else {
                guestStore.deleteEvent(eventId)
                _actionMessage.value = "Event deleted"
            }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun selectOdiaEdition(edition: OdiaPanjikaEdition) {
        odiaStore.setSelectedEdition(edition)
        guestStore.saveSelectedPanjika("or", edition.id)
        _selectedPanjikasByLanguage.value = guestStore.getAllSelectedPanjikas()
        if (_odiaEditionFilter.value != null) {
            _odiaEditionFilter.value = edition
        }
    }

    fun setOdiaEditionFilter(edition: OdiaPanjikaEdition?) {
        _odiaEditionFilter.value = edition
        if (edition != null) {
            odiaStore.setSelectedEdition(edition)
            guestStore.saveSelectedPanjika("or", edition.id)
            _selectedPanjikasByLanguage.value = guestStore.getAllSelectedPanjikas()
        }
    }

    fun setOdiaCategoryFilter(category: OdiaFestivalCategory?) {
        _odiaCategoryFilter.value = category
    }

    fun setOdiaSearchQuery(query: String) {
        _odiaSearchQuery.value = query
    }

    fun toggleOdiaAutoUpdate(enabled: Boolean) {
        odiaStore.setAutoUpdateEnabled(enabled)
        OdiaCalendarSyncScheduler.syncSchedule(appContext, enabled)
        if (enabled && odiaStore.isSyncStale()) {
            syncOdiaCalendarsNow(force = false)
        }
    }

    fun syncOdiaCalendarsIfNeeded() {
        val current = odiaStore.currentState()
        if (current.autoUpdateEnabled && !current.isSyncing && odiaStore.isSyncStale()) {
            syncOdiaCalendarsNow(force = false)
        }
    }

    fun syncOdiaCalendarsNow(force: Boolean = true) {
        viewModelScope.launch {
            runOdiaCalendarSync(force = force)
        }
    }

    private suspend fun runOdiaCalendarSync(force: Boolean) {
        val current = odiaStore.currentState()
        if (current.isSyncing) return
        if (!force && (!current.autoUpdateEnabled || !odiaStore.isSyncStale())) return
        if (!force && (!isNetworkAvailable() || !isCooldownElapsed(lastOdiaSyncFailureMs))) return

        odiaStore.setSyncing(true)
        val result = odiaSyncService.fetchLiveOdiaUpdates(
            year = _displayedYear.value,
            monthOneBased = _displayedMonth.value,
            activeEdition = odiaStore.currentState().selectedEdition,
            isBackgroundAutoSync = !force
        )
        result.fold(
            onSuccess = { (summary, notes) ->
                lastOdiaSyncFailureMs = 0L
                val statusMsg = "Auto-updated (${odiaStore.currentState().selectedEdition.odiaName}): $summary"
                odiaStore.saveLiveSyncResult(
                    notes = notes,
                    syncedEpochMs = System.currentTimeMillis(),
                    statusMessage = statusMsg
                )
                if (force) {
                    _actionMessage.value = "Odia calendars updated (${notes.size} live highlights)"
                }
            },
            onFailure = { err ->
                lastOdiaSyncFailureMs = System.currentTimeMillis()
                val errMsg = if (force) {
                    err.localizedMessage ?: "Live sync unavailable; built-in Odia Panjika active."
                } else {
                    "Built-in Odia Panjika active"
                }
                odiaStore.recordSyncFailure(errMsg)
                if (force) {
                    _actionMessage.value = errMsg
                }
            }
        )
    }

    fun searchOdiaPanjikaDetailsLive() {
        val current = odiaStore.currentState()
        if (current.isWebSearching) return
        viewModelScope.launch {
            odiaStore.setWebSearching(true)
            val lang = selectedLanguage.value
            val result = odiaSyncService.searchLiveOdiaPanjikaDetails(
                year = _displayedYear.value,
                monthOneBased = _displayedMonth.value,
                activeEdition = current.selectedEdition,
                responseLanguageName = "${lang.englishName} (${lang.nativeName})"
            )
            result.fold(
                onSuccess = { (report, sources) ->
                    odiaStore.saveWebSearchResult(report, sources)
                },
                onFailure = { err ->
                    odiaStore.recordWebSearchError(
                        err.localizedMessage ?: "Live Google Search unavailable."
                    )
                }
            )
        }
    }

    // --- Full-App Daily Auto-Update, Auto-Refresh & Auto-Sync Actions ---

    /**
     * Called on app start, ON_RESUME lifecycle events, and periodic foreground ticks:
     * - Rolls calendar selection & Panchang forward when midnight passes (auto-refresh)
     * - Triggers daily Panjika & Odia updates automatically when stale (auto-update)
     * - Keeps festival alerts & cloud settings synchronized (auto-sync)
     */
    fun onAppForegroundOrDateTick() {
        val autoState = appAutoSyncStore.currentState()
        val nowDate = CalendarDate.today()
        val nowIso = nowDate.toIso()
        _currentMinuteTick.value = Calendar.getInstance().let {
            it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE)
        }
        guestStore.rolloverJapamalaDateIfNeeded(nowIso)
        guestStore.rolloverQuizDateIfNeeded(nowIso)

        syncSmartFeaturesSnapshotNow(force = false)

        if (autoState.autoRefreshEnabled) {
            if (nowIso != lastObservedSystemDateIso) {
                val wasViewingPreviousToday = _selectedDate.value.toIso() == lastObservedSystemDateIso
                lastObservedSystemDateIso = nowIso
                _systemDateTick.value = nowDate
                if (wasViewingPreviousToday) {
                    _selectedDate.value = nowDate
                    _displayedYear.value = nowDate.year
                    _displayedMonth.value = nowDate.month
                }
                PanchangAppWidgetProvider.refreshAllWidgets(appContext)
            }
            refreshLocationSilentlyIfPermitted()
        }

        if (autoState.autoSyncEnabled) {
            val alertsEnabled = _notificationsEnabled.value
            val dailyEnabled = _dailyPanchangNotificationsEnabled.value
            val dailyHour = _dailyPanchangNotificationHour.value
            viewModelScope.launch(Dispatchers.IO) {
                FestivalAlertScheduler.syncPeriodicSchedule(appContext, alertsEnabled)
                DailyPanchangNotificationScheduler.syncDailySchedule(
                    context = appContext,
                    enabled = dailyEnabled,
                    targetHourOfDay = dailyHour
                )
                val queue = AuspiciousTimingPushScheduler.syncAllTimedPushes(appContext)
                val topics = PushTopicSubscriptionManager.syncSubscriptions(appContext)
                if (queue.isNotEmpty()) {
                    _scheduledAuspiciousPushQueue.value = queue
                }
                _subscribedFcmTopics.value = topics
            }
            syncWatchBridgeIfStaleOrForced(force = false)
            if (currentUserId != null && repository != null) {
                migrateGuestEventsIfAny(repository)
            }
        }

        // Run background Firebase AI auto-updates sequentially after initial language onboarding
        // and only when internet is reachable, with per-service backoff cooldowns.
        if (_hasSelectedLanguage.value && isNetworkAvailable() && startupAutoSyncJob?.isActive != true) {
            startupAutoSyncJob = viewModelScope.launch {
                delay(1_200L)
                if (!isNetworkAvailable()) return@launch
                if (autoState.autoUpdateEnabled) {
                    runDailyPanjikaSync(force = false)
                    val isOdiaRelevant = _selectedLanguageCode.value.equals("or", ignoreCase = true) ||
                        _selectedState.value == IndianState.ODISHA ||
                        odiaStore.currentState().liveNotes.isNotEmpty()
                    if (isOdiaRelevant) {
                        delay(800L)
                        runOdiaCalendarSync(force = false)
                    }
                }
                delay(600L)
                fetchTodayAiPanchang(force = false)
                if (horoscopeAutoStore.currentState().autoUpdateEnabled) {
                    delay(800L)
                    runHoroscopeSync(force = false)
                }
                if (autoState.autoUpdateEnabled) {
                    delay(800L)
                    runStateHolidaySync(state = _selectedState.value, year = _displayedYear.value, force = false)
                }
            }
        }
    }

    fun selectHoroscopePeriod(period: HoroscopePeriod) {
        _selectedHoroscopePeriod.value = period
    }

    private fun syncSmartFeaturesSnapshotNow(force: Boolean) {
        val nowDate = CalendarDate.today()
        val nowIso = nowDate.toIso()
        if (!force && smartFeaturesAutoStore.currentState().lastSyncedDateIso == nowIso) return
        val lang = selectedLanguage.value
        val state = _selectedState.value
        val anchor = _locationAnchor.value
        val holidaysToday = HolidayDatabase.holidaysForDate(nowDate.year, nowDate.month, nowDate.day, state)
        val todayPersonalReport = PersonalizedDayScoreEngine.computeForDate(
            year = nowDate.year,
            monthOneBased = nowDate.month,
            day = nowDate.day,
            userRashi = VedicRashi.byIndex(_userRashiIndex.value),
            userNakshatraIndex = _userNakshatraIndex.value,
            language = lang,
            state = state,
            latitude = anchor.latitude,
            longitude = anchor.longitude
        )
        val todayTrack = DevotionalAartiEngine.recommendedTrackForDate(
            year = nowDate.year,
            monthOneBased = nowDate.month,
            day = nowDate.day,
            todayHolidays = holidaysToday
        )
        smartFeaturesAutoStore.saveDailyAutoUpdate(
            dateIso = nowIso,
            personalScoreReport = todayPersonalReport,
            recommendedTrack = todayTrack
        )
    }

    fun selectHoroscopeRashi(rashiIndex: Int) {
        val safeIdx = rashiIndex.coerceIn(0, 11)
        _userRashiIndex.value = safeIdx
        guestStore.saveUserKundaliProfile(safeIdx, _userNakshatraIndex.value)
        syncSmartFeaturesSnapshotNow(force = true)
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
        if (horoscopeAutoStore.currentState().autoUpdateEnabled) {
            syncHoroscopeNow(force = false)
        }
    }

    fun toggleHoroscopeAutoUpdate(enabled: Boolean) {
        horoscopeAutoStore.setAutoUpdateEnabled(enabled)
        if (enabled) {
            syncHoroscopeNow(force = false)
        }
    }

    fun syncHoroscopeNow(force: Boolean = true) {
        viewModelScope.launch {
            runHoroscopeSync(force = force)
        }
    }

    private suspend fun runHoroscopeSync(force: Boolean) {
        val current = horoscopeAutoStore.currentState()
        if (current.isSyncing) return
        val nowDate = CalendarDate.today()
        val todayIso = nowDate.toIso()
        val rashiIdx = _userRashiIndex.value.coerceIn(0, 11)
        val lang = selectedLanguage.value
        val state = _selectedState.value
        if (!force && (!current.autoUpdateEnabled || !horoscopeAutoStore.isSnapshotStale(todayIso, rashiIdx, lang.code))) {
            return
        }
        if (!force && (!isNetworkAvailable() || !isCooldownElapsed(lastHoroscopeSyncFailureMs))) {
            return
        }

        horoscopeAutoStore.setSyncing(true, rashiIndex = rashiIdx)
        val dailyReport = VedicHoroscopeEngine.computeHoroscope(
            rashi = VedicRashi.byIndex(rashiIdx),
            period = HoroscopePeriod.DAILY,
            year = nowDate.year,
            monthOneBased = nowDate.month,
            day = nowDate.day,
            language = lang,
            state = state
        )
        var lastEmittedChars = -1
        val result = horoscopeSyncService.fetchLiveHoroscopeSnapshot(
            report = dailyReport,
            language = lang,
            isBackgroundAutoSync = !force,
            onStreamProgress = { chars ->
                if (chars == 0 || chars - lastEmittedChars >= 48) {
                    lastEmittedChars = chars
                    val phase = when {
                        chars < 160 -> "Reading Chandra Bala & Nakshatra…"
                        chars < 420 -> "Selecting lucky color & timing…"
                        else -> "Writing ${dailyReport.rashi.sanskritName} AI prediction…"
                    }
                    horoscopeAutoStore.setStreamingProgress(chars, phase)
                }
            }
        )
        result.fold(
            onSuccess = { snapshot ->
                lastHoroscopeSyncFailureMs = 0L
                val statusMsg = "AI updated (${dailyReport.rashi.sanskritName} · ${lang.nativeName} · $todayIso)"
                horoscopeAutoStore.saveSnapshot(snapshot, statusMsg)
                if (force) {
                    _actionMessage.value = "Updated ${dailyReport.rashi.sanskritName} AI Horoscope & Lucky Color"
                }
            },
            onFailure = { err ->
                lastHoroscopeSyncFailureMs = System.currentTimeMillis()
                val errDetail = err.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Live AI prediction unavailable right now. Astronomical Rashifal remains active."
                val fallbackMsg = if (force) {
                    errDetail
                } else {
                    "Astronomical Vedic Rashifal active"
                }
                horoscopeAutoStore.recordSyncStatus(
                    message = fallbackMsg,
                    errorMessage = if (force) errDetail else null
                )
                if (force) {
                    _actionMessage.value = fallbackMsg
                }
            }
        )
    }

    fun toggleFavoriteBabyName(nameId: String) {
        _favoriteBabyNameIds.value = guestStore.toggleFavoriteBabyName(nameId)
    }

    fun toggleRecipeIngredientChecked(ingredientId: String) {
        _checkedRecipeIngredientIds.value = guestStore.toggleRecipeIngredientChecked(ingredientId)
    }

    fun updateNumerologyDob(year: Int, month: Int, day: Int) {
        guestStore.saveNumerologyDob(year, month, day)
        _numerologyDob.value = Triple(year.coerceIn(1920, 2035), month.coerceIn(1, 12), day.coerceIn(1, 31))
    }

    fun saveKundliMatchRecord(
        partner1: com.example.data.panchang.KundliPartnerProfile,
        partner2: com.example.data.panchang.KundliPartnerProfile,
        report: com.example.data.panchang.ComprehensiveVedicCompatibilityReport,
        cachedAiReport: com.example.data.ai.AiKundliCompatibilityReport?
    ) {
        val stableKey = "${partner1.name.trim().lowercase()}_${partner2.name.trim().lowercase()}_${report.ashtakoota.relationType.id}"
            .replace(Regex("[^a-z0-9_]"), "_")
        val record = com.example.data.panchang.SavedKundliMatchRecord(
            id = stableKey,
            partner1 = partner1,
            partner2 = partner2,
            relationType = report.ashtakoota.relationType,
            earnedGunas = report.ashtakoota.totalEarnedPoints,
            maxGunas = report.ashtakoota.totalMaxPoints,
            matchedPoruthams = report.dashakoota.matchedCount,
            totalPoruthams = report.dashakoota.totalCount,
            compositeScorePercent = report.compositeScorePercent,
            verdictLabel = report.ashtakoota.verdict.label,
            cachedAiReport = cachedAiReport,
            savedAtEpochMs = System.currentTimeMillis()
        )
        guestStore.saveKundliMatch(record)
        _actionMessage.value = "Saved match: ${record.pairTitle()}"
    }

    fun deleteKundliMatchRecord(id: String) {
        guestStore.deleteKundliMatch(id)
    }

    fun saveLongWeekendToCalendar(opportunity: LongWeekendOpportunity) {
        val targetDateIso = opportunity.bridgeLeaveDateIso ?: opportunity.startIso
        val noteLines = buildString {
            append("${opportunity.totalDaysOff}-day break (${opportunity.startIso} to ${opportunity.endIso}). ")
            append(opportunity.bridgeLeaveHint)
            if (opportunity.festivalsIncluded.isNotEmpty()) {
                append(" Festivals: ${opportunity.festivalsIncluded.joinToString(", ")}.")
            }
        }
        addOrUpdateEvent(
            existingEventId = null,
            title = opportunity.title,
            notes = noteLines,
            dateIso = targetDateIso,
            timeLabel = if (opportunity.leaveDaysNeeded > 0) "Apply 1-Day Leave" else "Long Weekend",
            category = EventCategory.FESTIVAL,
            reminderEnabled = true,
            reminderLeadDays = 5
        )
        _actionMessage.value = "Saved \"${opportunity.title}\" to calendar with 5-day reminder!"
    }

    private fun refreshLocationSilentlyIfPermitted() {
        val hasCoarse = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasFine = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if ((hasCoarse || hasFine) && !_locationAnchor.value.isGpsLocation) {
            detectLocationAndSetState(autoSuggestLanguage = false)
        }
    }

    fun toggleAppAutoUpdate(enabled: Boolean) {
        appAutoSyncStore.setAutoUpdateEnabled(enabled)
        AppDailyAutoSyncScheduler.syncDailySchedule(appContext, enabled)
        odiaStore.setAutoUpdateEnabled(enabled)
        OdiaCalendarSyncScheduler.syncSchedule(appContext, enabled)
        if (enabled) {
            syncDailyPanjikaNow(force = false)
            syncOdiaCalendarsIfNeeded()
        }
    }

    fun toggleAppAutoRefresh(enabled: Boolean) {
        appAutoSyncStore.setAutoRefreshEnabled(enabled)
        if (enabled) {
            jumpToToday()
            onAppForegroundOrDateTick()
        }
    }

    fun toggleAppAutoSync(enabled: Boolean) {
        appAutoSyncStore.setAutoSyncEnabled(enabled)
        FestivalAlertScheduler.syncPeriodicSchedule(appContext, enabled && _notificationsEnabled.value)
        if (enabled) {
            persistSettings()
            if (currentUserId != null && repository != null) {
                migrateGuestEventsIfAny(repository)
            }
        }
    }

    fun syncDailyPanjikaNow(force: Boolean = true) {
        viewModelScope.launch {
            runDailyPanjikaSync(force = force)
        }
    }

    private suspend fun runDailyPanjikaSync(force: Boolean) {
        val current = appAutoSyncStore.currentState()
        if (current.isDailySyncing) return
        val nowDate = CalendarDate.today()
        val todayIso = nowDate.toIso()
        val lang = selectedLanguage.value
        val state = _selectedState.value
        if (!force && (!current.autoUpdateEnabled || !appAutoSyncStore.isDailySyncStale(todayIso, lang.code))) {
            return
        }
        if (!force && (!isNetworkAvailable() || !isCooldownElapsed(lastDailySyncFailureMs))) {
            return
        }

        appAutoSyncStore.setDailySyncing(true)
        val chosenAlmanac = RegionalPanjikaCatalog.resolveAlmanac(
            lang.code,
            _selectedPanjikasByLanguage.value[lang.code.lowercase()]
        )
        val result = universalSyncService.fetchDailyPanjikaSnapshot(
            todayIso = todayIso,
            year = nowDate.year,
            monthOneBased = nowDate.month,
            day = nowDate.day,
            language = lang,
            state = state,
            selectedAlmanac = chosenAlmanac,
            isBackgroundAutoSync = !force
        )
        result.fold(
            onSuccess = { snapshot ->
                lastDailySyncFailureMs = 0L
                appAutoSyncStore.saveDailySnapshot(
                    snapshot = snapshot,
                    statusMessage = "Auto-updated (${lang.nativeName} · ${snapshot.dateIso})"
                )
                if (force) {
                    _actionMessage.value = "Updated ${lang.nativeName} Panjika & full app"
                }
            },
            onFailure = { err ->
                lastDailySyncFailureMs = System.currentTimeMillis()
                val msg = if (force) {
                    err.localizedMessage ?: "Local astronomical Panchang active."
                } else {
                    "Built-in astronomical Panchang active"
                }
                appAutoSyncStore.recordDailySyncStatus(msg)
                if (force) {
                    _actionMessage.value = msg
                }
            }
        )
    }

    fun syncAndRefreshFullAppNow() {
        val autoState = appAutoSyncStore.currentState()
        if (autoState.autoRefreshEnabled) {
            jumpToToday()
            refreshLocationSilentlyIfPermitted()
        }
        AppDailyAutoSyncScheduler.syncDailySchedule(appContext, autoState.autoUpdateEnabled)
        AppDailyAutoSyncScheduler.triggerImmediateSync(appContext)
        FestivalAlertScheduler.syncPeriodicSchedule(appContext, autoState.autoSyncEnabled && _notificationsEnabled.value)
        if (autoState.autoSyncEnabled) {
            persistSettings()
            if (currentUserId != null && repository != null) {
                migrateGuestEventsIfAny(repository)
            }
        }
        syncDailyPanjikaNow(force = true)
        syncOdiaCalendarsNow(force = false)
        fetchTodayAiPanchang(force = true)
        syncHoroscopeNow(force = true)
        fetchStateHolidaysNow(state = _selectedState.value, year = _displayedYear.value, force = true)
        syncWatchBridgeIfStaleOrForced(force = true)
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
    }

    // --- Actions for New Bharat Calendar Features ---

    fun selectConverterSourceEra(era: EraCalendarKind) {
        _eraConverterSelectedEra.value = era
    }

    fun convertEraDateToGregorian(era: EraCalendarKind, eraYear: Int, monthOneBased: Int, day: Int) {
        viewModelScope.launch(Dispatchers.Default) {
            val anchor = _locationAnchor.value
            val snapshot = MultiEraDateConverterEngine.convertToGregorian(
                era = era,
                eraYear = eraYear,
                monthOneBased = monthOneBased,
                day = day,
                language = selectedLanguage.value,
                state = _selectedState.value,
                latitude = anchor.latitude,
                longitude = anchor.longitude
            )
            _eraManualOverrideSnapshot.value = snapshot
            if (snapshot.gregorianYear in 2025..2027) {
                _selectedDate.value = CalendarDate(snapshot.gregorianYear, snapshot.gregorianMonth, snapshot.gregorianDay)
                _displayedYear.value = snapshot.gregorianYear
                _displayedMonth.value = snapshot.gregorianMonth
            }
            _actionMessage.value = "${era.shortBadge}: ${snapshot.gregorianIso} (${snapshot.weekdayName})"
        }
    }

    fun saveEraReminder(entry: ConvertedEraDate, titleNote: String) {
        val snap = eraConverterSnapshot.value
        val targetDateIso = if (snap.gregorianYear in 2025..2027) {
            snap.gregorianIso
        } else {
            _selectedDate.value.toIso()
        }
        addOrUpdateEvent(
            existingEventId = null,
            title = titleNote.trim().ifBlank { "${entry.era.englishTitle}: ${entry.formattedDate}" }.take(120),
            notes = "${entry.era.englishTitle} (${entry.formattedDate}) · ${entry.eraDetails} · Gregorian ${snap.gregorianIso}",
            dateIso = targetDateIso,
            timeLabel = snap.panchang.abhijitMuhurat,
            category = EventCategory.FESTIVAL,
            reminderEnabled = true,
            reminderLeadDays = 1
        )
        _actionMessage.value = "Saved ${entry.era.shortBadge} observance on $targetDateIso"
    }

    fun toggleVratCompleted(trackerKey: String) {
        vratTrackerStore.toggleVratCompleted(trackerKey)
    }

    fun toggleVratRitualStep(vratTrackerKey: String, stepIndex: Int) {
        vratTrackerStore.toggleRitualStep(vratTrackerKey, stepIndex)
    }

    fun toggleVratAutoSyncReminders(enabled: Boolean) {
        vratTrackerStore.setAutoSyncReminders(enabled)
        if (enabled) {
            viewModelScope.launch(Dispatchers.IO) {
                MuhuratAlertScheduler.syncPeriodicSchedule(appContext, true)
            }
            _actionMessage.value = "Vrat & Parana auto-sync reminders enabled"
        } else {
            _actionMessage.value = "Vrat auto-sync reminders paused"
        }
    }

    fun scheduleVratParanaReminder(vrat: TrackedVratWindow) {
        addOrUpdateEvent(
            existingEventId = null,
            title = "${vrat.title} · Parana",
            notes = "${vrat.paranaWindowLabel} · ${vrat.category.sattvicAaharaHint}",
            dateIso = vrat.dateIso,
            timeLabel = vrat.moonriseOrSunsetLabel,
            category = EventCategory.VRAT,
            reminderEnabled = true,
            reminderLeadDays = 1
        )
        _actionMessage.value = "Added Vrat & Parana reminder for ${vrat.title} (${vrat.dateIso})"
    }

    fun selectYatraRegion(region: YatraRegion) {
        _yatraRegionFilter.value = region
    }

    fun setYatraSearchQuery(query: String) {
        _yatraSearchQuery.value = query
    }

    fun toggleYatraPackingItem(yatraId: String, itemIndex: Int) {
        yatraChecklistStore.togglePackingItem(yatraId, itemIndex)
    }

    fun saveYatraReminder(guide: PilgrimageYatraGuide) {
        val nextHighlight = guide.keyDates.firstOrNull()
        val dateIso = nextHighlight?.dateIso ?: guide.startDateIso
        addOrUpdateEvent(
            existingEventId = null,
            title = guide.title,
            notes = "${guide.shrineLocation} · ${nextHighlight?.title ?: guide.calendarTradition} · ${guide.summary}",
            dateIso = dateIso,
            timeLabel = "Brahma Muhurta Snan",
            category = EventCategory.FESTIVAL,
            reminderEnabled = true,
            reminderLeadDays = 5
        )
        _actionMessage.value = "Saved Yatra milestone (${guide.title}) with 5-day reminder!"
    }

    fun selectFamilyCircle(circleId: String) {
        _selectedFamilyCircleId.value = circleId
    }

    fun createFamilyCircle(name: String, traditionNote: String?) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            _actionMessage.value = "Please enter a Family Circle name."
            return
        }
        viewModelScope.launch {
            _isFamilyCircleBusy.value = true
            try {
                if (currentUserId != null && repository != null) {
                    repository.createFamilyCircle(cleanName, traditionNote, userDisplayName).fold(
                        onSuccess = { circle ->
                            _selectedFamilyCircleId.value = circle.id
                            _actionMessage.value = "Family Circle \"${circle.name}\" created (Code: ${circle.joinCode})"
                        },
                        onFailure = { err ->
                            _actionMessage.value = err.localizedMessage ?: "Failed to create Family Circle."
                        }
                    )
                } else {
                    val created = familyCircleLocalStore.createCircle(
                        name = cleanName,
                        traditionNote = traditionNote,
                        hostName = userDisplayName ?: "Host (Local)"
                    )
                    _selectedFamilyCircleId.value = created.id
                    _actionMessage.value = "Local Family Circle \"${created.name}\" created"
                }
            } finally {
                _isFamilyCircleBusy.value = false
            }
        }
    }

    fun joinFamilyCircleByCode(code: String) {
        if (currentUserId == null || repository == null) {
            _actionMessage.value = "Sign in with Google to join a shared Family Circle by invite code."
            return
        }
        viewModelScope.launch {
            _isFamilyCircleBusy.value = true
            try {
                repository.joinFamilyCircleByCode(code, userDisplayName).fold(
                    onSuccess = { circleId ->
                        _selectedFamilyCircleId.value = circleId
                        _actionMessage.value = "Joined Family Circle successfully!"
                    },
                    onFailure = { err ->
                        _actionMessage.value = err.localizedMessage ?: "Invite code not found or disabled."
                    }
                )
            } finally {
                _isFamilyCircleBusy.value = false
            }
        }
    }

    fun addFamilySharedEvent(
        title: String,
        dateIso: String,
        timeLabel: String?,
        category: FamilyEventCategory,
        assignedToName: String?,
        notes: String?
    ) {
        val circle = selectedFamilyCircle.value ?: run {
            _actionMessage.value = "Create or select a Family Circle first."
            return
        }
        viewModelScope.launch {
            _isFamilyCircleBusy.value = true
            try {
                if (currentUserId != null && repository != null) {
                    repository.addFamilySharedEvent(
                        circle = circle,
                        title = title,
                        notes = notes,
                        dateIso = dateIso,
                        timeLabel = timeLabel,
                        category = category,
                        assignedToName = assignedToName,
                        creatorDisplayName = userDisplayName
                    ).fold(
                        onSuccess = { _actionMessage.value = "Added \"${title.trim()}\" to ${circle.name}" },
                        onFailure = { err -> _actionMessage.value = err.localizedMessage ?: "Unable to add family ritual." }
                    )
                } else {
                    familyCircleLocalStore.addSharedEvent(
                        circleId = circle.id,
                        title = title,
                        notes = notes,
                        dateIso = dateIso,
                        timeLabel = timeLabel,
                        category = category,
                        assignedToName = assignedToName
                    )
                    _actionMessage.value = "Added \"${title.trim()}\" to local Family Planner"
                }
            } finally {
                _isFamilyCircleBusy.value = false
            }
        }
    }

    fun toggleFamilySharedEventCompleted(event: FamilySharedEvent) {
        val circle = selectedFamilyCircle.value ?: return
        viewModelScope.launch {
            if (currentUserId != null && repository != null) {
                repository.toggleFamilySharedEventCompleted(circle, event, userDisplayName).onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "Failed to update family task."
                }
            } else {
                familyCircleLocalStore.toggleEventCompleted(event.id)
            }
        }
    }

    fun deleteFamilySharedEvent(event: FamilySharedEvent) {
        val circle = selectedFamilyCircle.value ?: return
        viewModelScope.launch {
            if (currentUserId != null && repository != null) {
                repository.deleteFamilySharedEvent(circle.id, event.id).fold(
                    onSuccess = { _actionMessage.value = "Removed \"${event.title}\"" },
                    onFailure = { err -> _actionMessage.value = err.localizedMessage ?: "Failed to delete shared item." }
                )
            } else {
                familyCircleLocalStore.deleteSharedEvent(event.id)
                _actionMessage.value = "Removed \"${event.title}\""
            }
        }
    }

    fun leaveOrDeleteFamilyCircle(circle: FamilyCircle) {
        viewModelScope.launch {
            _isFamilyCircleBusy.value = true
            try {
                if (currentUserId != null && repository != null) {
                    repository.leaveOrDeleteFamilyCircle(circle).fold(
                        onSuccess = {
                            if (_selectedFamilyCircleId.value == circle.id) {
                                _selectedFamilyCircleId.value = null
                            }
                            _actionMessage.value = if (circle.ownerId == currentUserId) {
                                "Deleted Family Circle \"${circle.name}\""
                            } else {
                                "Left Family Circle \"${circle.name}\""
                            }
                        },
                        onFailure = { err ->
                            _actionMessage.value = err.localizedMessage ?: "Action failed."
                        }
                    )
                } else {
                    familyCircleLocalStore.deleteCircle(circle.id)
                    if (_selectedFamilyCircleId.value == circle.id) {
                        _selectedFamilyCircleId.value = null
                    }
                    _actionMessage.value = "Deleted local Family Circle \"${circle.name}\""
                }
            } finally {
                _isFamilyCircleBusy.value = false
            }
        }
    }

    fun syncFamilyEventToPersonalReminder(event: FamilySharedEvent) {
        val mappedCat = when (event.parsedCategory()) {
            FamilyEventCategory.EKADASHI_VRAT -> EventCategory.VRAT
            FamilyEventCategory.FESTIVAL -> EventCategory.FESTIVAL
            FamilyEventCategory.PUJA, FamilyEventCategory.SHRADDHA_TITHI -> EventCategory.VRAT
            else -> EventCategory.FAMILY
        }
        val assignedSuffix = event.assignedToName?.takeIf { it.isNotBlank() }?.let { " · Assigned: $it" }.orEmpty()
        addOrUpdateEvent(
            existingEventId = null,
            title = event.title,
            notes = "${event.notes.orEmpty()}$assignedSuffix".trim().ifBlank { null },
            dateIso = event.dateIso,
            timeLabel = event.timeLabel,
            category = mappedCat,
            reminderEnabled = true,
            reminderLeadDays = event.reminderLeadDays.coerceIn(0, 14)
        )
        _actionMessage.value = "Synced \"${event.title}\" to personal alerts!"
    }

    fun toggleWatchAutoSync(enabled: Boolean) {
        watchSyncStore.setAutoSyncEnabled(enabled)
        if (enabled) {
            pushWatchBridgeSyncNow(showToastMessage = false)
            _actionMessage.value = "Smartwatch Panchang auto-sync enabled"
        } else {
            _actionMessage.value = "Smartwatch Panchang auto-sync paused"
        }
    }

    fun toggleWatchChoghadiyaAlerts(enabled: Boolean) {
        watchSyncStore.setIncludeChoghadiyaAlerts(enabled)
        if (watchSyncStore.currentState().autoSyncEnabled) {
            pushWatchBridgeSyncNow(showToastMessage = false)
        }
    }

    fun pushWatchBridgeSyncNow(showToastMessage: Boolean = true) {
        viewModelScope.launch(Dispatchers.IO) {
            val now = Calendar.getInstance()
            val anchor = _locationAnchor.value
            val snap = WatchPanchangCompanionEngine.buildLiveSnapshot(
                year = now.get(Calendar.YEAR),
                monthOneBased = now.get(Calendar.MONTH) + 1,
                day = now.get(Calendar.DAY_OF_MONTH),
                nowHour24 = now.get(Calendar.HOUR_OF_DAY),
                nowMinute = now.get(Calendar.MINUTE),
                language = selectedLanguage.value,
                state = _selectedState.value,
                latitude = anchor.latitude,
                longitude = anchor.longitude,
                nowEpochMs = System.currentTimeMillis()
            )
            val posted = WatchBridgeNotificationHelper.pushWatchComplicationNotification(appContext, snap)
            watchSyncStore.recordSynced(snap, pushedToWearableNotification = posted)
            if (showToastMessage) {
                _actionMessage.value = if (posted) {
                    "Watch complication & Tile pushed: ${snap.tithiBadge}"
                } else {
                    "Watch Tile updated locally (enable notifications to push to wearable)"
                }
            }
        }
    }

    private fun syncWatchBridgeIfStaleOrForced(force: Boolean) {
        val prefs = watchSyncStore.currentState()
        if (!prefs.autoSyncEnabled && !force) return
        val todayIso = CalendarDate.today().toIso()
        if (!force && prefs.lastSyncedDateIso == todayIso && prefs.lastWatchSyncEpochMs > 0L) {
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val anchor = _locationAnchor.value
            WatchBridgeNotificationHelper.syncForTodayInBackground(
                context = appContext,
                languageCode = _selectedLanguageCode.value,
                stateCode = _selectedState.value.code,
                latitude = anchor.latitude,
                longitude = anchor.longitude
            )
        }
    }

    // --- Panchak, Bhadra & Gandmool Alert Actions ---

    fun togglePanchakBhadraAlerts(enabled: Boolean) {
        guestStore.setPanchakBhadraAlertsEnabled(enabled)
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
        _actionMessage.value = if (enabled) {
            "Panchak, Bhadra & Gandmool caution auto-alerts enabled"
        } else {
            "Panchak & Bhadra caution notifications paused"
        }
    }

    // --- Shraddha & Pitru Paksha Actions ---

    fun selectPitruScheduleYear(year: Int) {
        _pitruScheduleYear.value = year.coerceIn(2024, 2030)
    }

    fun toggleTarpanStepChecked(stepId: String) {
        guestStore.toggleTarpanStepChecked(stepId)
    }

    // --- Festival & Samagri Budget + Guest RSVP Actions ---

    fun createOrUpdateFestivalPlan(project: FestivalPlanProject) {
        guestStore.addOrUpdateFestivalPlan(project)
        _actionMessage.value = "Saved festival plan: ${project.title}"
    }

    fun addFestivalBudgetItem(
        projectId: String,
        name: String,
        category: BudgetItemCategory,
        plannedInr: Int,
        assignedTo: String
    ) {
        guestStore.addBudgetLineItem(projectId, name, category, plannedInr, assignedTo)
    }

    fun toggleFestivalBudgetItemPurchased(projectId: String, itemId: String) {
        guestStore.toggleBudgetItemPurchased(projectId, itemId)
    }

    fun deleteFestivalBudgetItem(projectId: String, itemId: String) {
        guestStore.deleteBudgetItem(projectId, itemId)
    }

    fun addFestivalGuestRsvp(
        projectId: String,
        name: String,
        guestCount: Int,
        dietaryPref: GuestDietaryPref,
        note: String = ""
    ) {
        guestStore.addGuestRsvp(projectId, name, guestCount, dietaryPref, note)
    }

    fun cycleFestivalGuestRsvpStatus(projectId: String, guestId: String) {
        guestStore.cycleGuestRsvpStatus(projectId, guestId)
    }

    fun deleteFestivalGuestRsvp(projectId: String, guestId: String) {
        guestStore.deleteGuestRsvp(projectId, guestId)
    }

    // --- Interactive Daily Panchang Quiz Actions ---

    fun submitDailyQuizAnswer(
        questionIndex: Int,
        optionIndex: Int,
        totalQuestions: Int,
        isCorrect: Boolean
    ) {
        val todayIso = CalendarDate.today().toIso()
        guestStore.submitQuizAnswer(
            todayIso = todayIso,
            questionIndex = questionIndex,
            optionIndex = optionIndex,
            totalQuestions = totalQuestions,
            isCorrect = isCorrect
        )
    }

    /**
     * Fetches structured Panchang details (Tithi, Nakshatra, Yoga, Karana, Paksha, Masa,
     * timings, and insight) via Firebase AI Logic for the given calendar date (defaults to today).
     */
    fun fetchTodayAiPanchang(force: Boolean = false) {
        fetchAiPanchangForDate(targetDate = CalendarDate.today(), force = force)
    }

    /**
     * Fetches structured Panchang details (Tithi, Nakshatra, Yoga, Karana, Paksha, Masa,
     * timings, and insight) via Firebase AI Logic for any selected calendar date.
     */
    fun fetchAiPanchangForDate(
        targetDate: CalendarDate = _selectedDate.value,
        force: Boolean = false
    ) {
        val targetIso = targetDate.toIso()
        val lang = IndianLanguageRegistry.byCode(_selectedLanguageCode.value)
        val state = _selectedState.value
        val anchor = _locationAnchor.value
        val locationLabel = if (anchor.isGpsLocation && !anchor.locality.isNullOrBlank()) {
            "${anchor.locality}, ${state.displayName}"
        } else {
            state.displayName
        }
        val chosenAlmanac = RegionalPanjikaCatalog.resolveAlmanac(
            lang.code,
            _selectedPanjikasByLanguage.value[lang.code.lowercase()]
        )
        val requestKey = "${targetIso}_${lang.code}_${locationLabel}_${chosenAlmanac.id}"

        if (!force) {
            if (!isNetworkAvailable()) {
                viewModelScope.launch {
                    val offlineFallback = offlineRoomRepository.getOrBuildOfflineAiPanchangFallback(
                        year = targetDate.year,
                        monthOneBased = targetDate.month,
                        day = targetDate.day,
                        language = lang,
                        state = state,
                        locationLabel = locationLabel,
                        almanacName = "${chosenAlmanac.name} (${chosenAlmanac.nativeName})",
                        latitude = anchor.latitude,
                        longitude = anchor.longitude,
                        isGpsLocation = anchor.isGpsLocation
                    )
                    lastAiPanchangKey = requestKey
                    _aiDailyPanchangState.value = AiDailyPanchangUiState.Success(offlineFallback)
                }
                return
            }
            if (_aiDailyPanchangState.value is AiDailyPanchangUiState.Loading) return
            if (lastAiPanchangKey == requestKey && _aiDailyPanchangState.value is AiDailyPanchangUiState.Success) {
                return
            }
        }

        aiPanchangJob?.cancel()
        aiPanchangJob = viewModelScope.launch {
            _aiDailyPanchangState.value = AiDailyPanchangUiState.Loading
            if (!isNetworkAvailable()) {
                val offlineFallback = offlineRoomRepository.getOrBuildOfflineAiPanchangFallback(
                    year = targetDate.year,
                    monthOneBased = targetDate.month,
                    day = targetDate.day,
                    language = lang,
                    state = state,
                    locationLabel = locationLabel,
                    almanacName = "${chosenAlmanac.name} (${chosenAlmanac.nativeName})",
                    latitude = anchor.latitude,
                    longitude = anchor.longitude,
                    isGpsLocation = anchor.isGpsLocation
                )
                lastAiPanchangKey = requestKey
                _aiDailyPanchangState.value = AiDailyPanchangUiState.Success(offlineFallback)
                return@launch
            }
            try {
                val details = bharatAiService.fetchDailyPanchangDetails(
                    dateIso = targetIso,
                    language = lang,
                    state = state,
                    locationLabel = locationLabel,
                    almanacName = "${chosenAlmanac.name} (${chosenAlmanac.nativeName})"
                )
                lastAiPanchangKey = requestKey
                _aiDailyPanchangState.value = AiDailyPanchangUiState.Success(details)
                runCatching {
                    val base = PanchangEngine.computeForDate(
                        year = targetDate.year,
                        monthOneBased = targetDate.month,
                        day = targetDate.day,
                        language = lang,
                        state = state,
                        latitude = anchor.latitude,
                        longitude = anchor.longitude,
                        locationLabel = locationLabel,
                        isGpsLocation = anchor.isGpsLocation
                    )
                    offlineRoomRepository.cacheAiPanchangDetails(
                        details = details,
                        basePanchang = base,
                        state = state
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Online AI Panchang unavailable for $targetIso; serving Room offline fallback", e)
                val offlineFallback = runCatching {
                    offlineRoomRepository.getOrBuildOfflineAiPanchangFallback(
                        year = targetDate.year,
                        monthOneBased = targetDate.month,
                        day = targetDate.day,
                        language = lang,
                        state = state,
                        locationLabel = locationLabel,
                        almanacName = "${chosenAlmanac.name} (${chosenAlmanac.nativeName})",
                        latitude = anchor.latitude,
                        longitude = anchor.longitude,
                        isGpsLocation = anchor.isGpsLocation
                    )
                }.getOrNull()
                if (offlineFallback != null) {
                    lastAiPanchangKey = requestKey
                    _aiDailyPanchangState.value = AiDailyPanchangUiState.Success(offlineFallback)
                } else {
                    val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Unable to fetch AI Panchang details for $targetIso."
                    _aiDailyPanchangState.value = AiDailyPanchangUiState.Error(msg)
                }
            }
        }
    }

    fun searchActiveLanguagePanjikaLive() {
        val current = appAutoSyncStore.currentState()
        if (current.isLiveSearching) return
        viewModelScope.launch {
            appAutoSyncStore.setLiveSearching(true)
            val date = _selectedDate.value
            val lang = selectedLanguage.value
            val state = _selectedState.value
            val chosenAlmanac = RegionalPanjikaCatalog.resolveAlmanac(
                lang.code,
                _selectedPanjikasByLanguage.value[lang.code.lowercase()]
            )
            val result = universalSyncService.searchLiveRegionalPanjikaDetails(
                year = date.year,
                monthOneBased = date.month,
                day = date.day,
                language = lang,
                state = state,
                selectedAlmanac = chosenAlmanac
            )
            result.fold(
                onSuccess = { (report, sources) ->
                    appAutoSyncStore.saveLiveSearchResult(report, sources)
                },
                onFailure = { err ->
                    appAutoSyncStore.recordLiveSearchError(
                        err.localizedMessage ?: "Live Panjika search unavailable."
                    )
                }
            )
        }
    }

    private fun persistSettings() {
        guestStore.saveSettings(
            languageCode = _selectedLanguageCode.value,
            stateCode = _selectedState.value.code,
            useNativeNumerals = _useNativeNumerals.value
        )
        PanchangAppWidgetProvider.refreshAllWidgets(appContext)
        syncTimedAuspiciousPushesAndTopics()
        if (currentUserId != null && repository != null && appAutoSyncStore.currentState().autoSyncEnabled) {
            viewModelScope.launch {
                val res = repository.saveUserSettings(
                    preferredLanguageCode = _selectedLanguageCode.value,
                    selectedStateCode = _selectedState.value.code,
                    useNativeNumerals = _useNativeNumerals.value,
                    displayName = userDisplayName
                )
                if (res.isFailure) {
                    Log.w(TAG, "Settings sync failed", res.exceptionOrNull())
                }
            }
        }
    }

    private companion object {
        const val TAG = "CalendarViewModel"
        const val STOP_TIMEOUT_MS = 5000L
        const val BACKGROUND_RETRY_COOLDOWN_MS = 15L * 60L * 1000L
    }
}
