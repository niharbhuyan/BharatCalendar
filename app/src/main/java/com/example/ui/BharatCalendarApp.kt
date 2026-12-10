package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.ads.BharatAdsManager
import com.example.data.ai.GreetingCardFestival
import com.example.data.firebase.CalendarRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutUser
import com.example.data.holidays.LocationStateDetector
import com.example.data.local.GuestCalendarStore
import com.example.localization.DynamicStringCatalog
import com.example.localization.I18nLocaleManager
import com.example.localization.LocalCalendarStrings
import com.example.localization.LocalDynamicAppStrings
import com.example.localization.LocalI18nState
import com.example.localization.LocalRegionalCalendarLabels
import com.example.localization.LocalizationFramework
import com.example.localization.RegionalCalendarLocalization
import com.example.notifications.FestivalNotificationHelper
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.ui.theme.UltraHd4kConfig
import com.example.viewmodel.AiQueryMode
import com.example.viewmodel.AiStudioViewModel
import com.example.viewmodel.CalendarViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AppTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTagName: String
) {
    CALENDAR(Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    FESTIVALS(Icons.Rounded.Celebration, Icons.Outlined.Celebration, "nav_festivals"),
    AI_PANDIT(Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai_pandit"),
    CARD_STUDIO(Icons.Rounded.Palette, Icons.Outlined.Palette, "nav_card_studio"),
    PANJIKA(Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_panjika"),
    SETTINGS(Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

private val PRIMARY_NAV_TABS = listOf(
    AppTab.CALENDAR,
    AppTab.FESTIVALS,
    AppTab.AI_PANDIT,
    AppTab.CARD_STUDIO,
    AppTab.PANJIKA
)

@Composable
fun BharatCalendarApp(
    deepLinkDateIso: String? = null,
    onDeepLinkHandled: () -> Unit = {}
) {
    val rootContext = LocalContext.current
    val rootCredentialManager = remember(rootContext) { CredentialManager.create(rootContext) }
    val rootScope = rememberCoroutineScope()
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    LaunchedEffect(Unit) {
        delay(250L)
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = rootContext,
                credentialManager = rootCredentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = rootScope
            )
        }
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    // Sign-in is completely optional: launch straight into the calendar in Guest mode when user == null,
    // or cloud-synced mode when user != null. Keying by uid/guest cleanly re-scopes state on auth transitions.
    key(user?.uid ?: "guest") {
        CalendarShell(
            currentUserId = user?.uid,
            userEmail = user?.email,
            userDisplayName = user?.displayName,
            credentialManager = rootCredentialManager,
            deepLinkDateIso = deepLinkDateIso,
            onDeepLinkHandled = onDeepLinkHandled,
            onAuthStateUpdated = { currentUser = Firebase.auth.currentUser }
        )
    }
}

@Composable
private fun CalendarShell(
    currentUserId: String?,
    userEmail: String?,
    userDisplayName: String?,
    credentialManager: CredentialManager,
    deepLinkDateIso: String?,
    onDeepLinkHandled: () -> Unit,
    onAuthStateUpdated: () -> Unit
) {
    val context = LocalContext.current
    val hostActivity = remember(context) { context.findActivity() }
    val haptics = LocalHapticFeedback.current
    val themePrefs by com.example.ui.theme.ThemePreferenceStore.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val shellKey = currentUserId ?: "guest"

    val calendarViewModel: CalendarViewModel = viewModel(
        key = "calendar_$shellKey",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo = if (currentUserId != null) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    CalendarRepository(FirebaseFirestore.getInstance(databaseId))
                } else {
                    null
                }
                CalendarViewModel(
                    appContext = app,
                    repository = repo,
                    guestStore = GuestCalendarStore(app),
                    locationDetector = LocationStateDetector(app),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName
                )
            }
        }
    )

    val aiViewModel: AiStudioViewModel = viewModel(key = "ai_$shellKey")

    val hasSelectedLanguage by calendarViewModel.hasSelectedLanguage.collectAsStateWithLifecycle()
    val followSystemLanguage by calendarViewModel.followSystemLanguage.collectAsStateWithLifecycle()
    val language by calendarViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val useNativeNumerals by calendarViewModel.useNativeNumerals.collectAsStateWithLifecycle()
    val ultraHd4kEnabled by calendarViewModel.ultraHd4kEnabled.collectAsStateWithLifecycle()
    val selectedState by calendarViewModel.selectedState.collectAsStateWithLifecycle()
    val displayedYear by calendarViewModel.displayedYear.collectAsStateWithLifecycle()
    val displayedMonth by calendarViewModel.displayedMonth.collectAsStateWithLifecycle()
    val selectedDate by calendarViewModel.selectedDate.collectAsStateWithLifecycle()
    val panchang by calendarViewModel.selectedDatePanchang.collectAsStateWithLifecycle()
    val currentDatePanchang by calendarViewModel.currentDatePanchang.collectAsStateWithLifecycle()
    val panchangUseLiveMoment by calendarViewModel.panchangUseLiveMoment.collectAsStateWithLifecycle()
    val monthHolidays by calendarViewModel.monthHolidays.collectAsStateWithLifecycle()
    val filteredYearHolidays by calendarViewModel.filteredYearHolidays.collectAsStateWithLifecycle()
    val allStateHolidaysForYear by calendarViewModel.allStateHolidaysForYear.collectAsStateWithLifecycle()
    val hiddenHolidaysCount by calendarViewModel.hiddenHolidaysCount.collectAsStateWithLifecycle()
    val stateHolidayFetchState by calendarViewModel.stateHolidayFetchState.collectAsStateWithLifecycle()
    val selectedCommunity by calendarViewModel.selectedCommunity.collectAsStateWithLifecycle()
    val communityCalendarBundle by calendarViewModel.communityCalendarBundle.collectAsStateWithLifecycle()
    val communityCalendarFetchState by calendarViewModel.communityCalendarFetchState.collectAsStateWithLifecycle()
    val holidayVisibilityPrefs by calendarViewModel.holidayVisibilityPrefs.collectAsStateWithLifecycle()
    val significanceFilter by calendarViewModel.holidaySignificanceFilter.collectAsStateWithLifecycle()
    val holidaySearchQuery by calendarViewModel.holidaySearchQuery.collectAsStateWithLifecycle()
    val eventsState by calendarViewModel.eventsState.collectAsStateWithLifecycle()
    val locationUiState by calendarViewModel.locationUiState.collectAsStateWithLifecycle()
    val actionMessage by calendarViewModel.actionMessage.collectAsStateWithLifecycle()
    val notificationsEnabled by calendarViewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val notificationLeadDays by calendarViewModel.notificationLeadDays.collectAsStateWithLifecycle()
    val regionalOnlyAlerts by calendarViewModel.regionalOnlyAlerts.collectAsStateWithLifecycle()
    val notificationReligions by calendarViewModel.notificationReligions.collectAsStateWithLifecycle()
    val isCheckingAlerts by calendarViewModel.isCheckingAlerts.collectAsStateWithLifecycle()
    val dailyPanchangNotificationsEnabled by calendarViewModel.dailyPanchangNotificationsEnabled.collectAsStateWithLifecycle()
    val dailyPanchangNotificationHour by calendarViewModel.dailyPanchangNotificationHour.collectAsStateWithLifecycle()
    val isSendingDailyPanchangNotification by calendarViewModel.isSendingDailyPanchangNotification.collectAsStateWithLifecycle()
    val isSyncingCloud by calendarViewModel.isSyncingCloud.collectAsStateWithLifecycle()
    val nextUpcomingFestival by calendarViewModel.nextUpcomingFestival.collectAsStateWithLifecycle()
    val syncedEventsCount = (eventsState as? com.example.viewmodel.FirestoreUiState.Success)?.data?.size ?: 0
    val odiaAutoUpdateState by calendarViewModel.odiaAutoUpdateState.collectAsStateWithLifecycle()
    val odiaEditionFilter by calendarViewModel.odiaEditionFilter.collectAsStateWithLifecycle()
    val odiaCategoryFilter by calendarViewModel.odiaCategoryFilter.collectAsStateWithLifecycle()
    val odiaSearchQuery by calendarViewModel.odiaSearchQuery.collectAsStateWithLifecycle()
    val filteredOdiaFestivals by calendarViewModel.filteredOdiaFestivals.collectAsStateWithLifecycle()
    val selectedDateOdiaMetadata by calendarViewModel.selectedDateOdiaMetadata.collectAsStateWithLifecycle()
    val selectedEditionPanchang by calendarViewModel.selectedEditionPanchang.collectAsStateWithLifecycle()
    val appAutoSyncState by calendarViewModel.appAutoSyncState.collectAsStateWithLifecycle()
    val activeRegionalPanjikaProfile by calendarViewModel.activeRegionalPanjikaProfile.collectAsStateWithLifecycle()
    val selectedPanjikasByLanguage by calendarViewModel.selectedPanjikasByLanguage.collectAsStateWithLifecycle()
    val activeRegionalAlmanac by calendarViewModel.activeRegionalAlmanac.collectAsStateWithLifecycle()
    val aiDailyPanchangState by calendarViewModel.aiDailyPanchangState.collectAsStateWithLifecycle()
    val upcomingShubhMuhurats by calendarViewModel.upcomingShubhMuhurats.collectAsStateWithLifecycle()
    val muhuratCalculatorConfig by calendarViewModel.muhuratCalculatorConfig.collectAsStateWithLifecycle()
    val calculatedShubhMuhurats by calendarViewModel.calculatedShubhMuhurats.collectAsStateWithLifecycle()
    val selectedMuhuratCeremony by calendarViewModel.selectedMuhuratCeremony.collectAsStateWithLifecycle()
    val choghadiyaTimeline by calendarViewModel.choghadiyaTimeline.collectAsStateWithLifecycle()
    val monthVratObservances by calendarViewModel.monthVratObservances.collectAsStateWithLifecycle()
    val kundaliDailyCompatibility by calendarViewModel.kundaliDailyCompatibility.collectAsStateWithLifecycle()
    val checkedSamagriIds by calendarViewModel.checkedSamagriIds.collectAsStateWithLifecycle()
    val resolvedLunarAnniversaries by calendarViewModel.resolvedLunarAnniversaries.collectAsStateWithLifecycle()
    val sankalpProfile by calendarViewModel.sankalpProfile.collectAsStateWithLifecycle()
    val dailySankalp by calendarViewModel.dailySankalp.collectAsStateWithLifecycle()
    val japamalaState by calendarViewModel.japamalaState.collectAsStateWithLifecycle()
    val grahanLiveStatuses by calendarViewModel.grahanLiveStatuses.collectAsStateWithLifecycle()
    val planetaryTransits by calendarViewModel.planetaryTransits.collectAsStateWithLifecycle()
    val panjikaComparisonMode by calendarViewModel.panjikaComparisonMode.collectAsStateWithLifecycle()
    val panjikaComparisonReport by calendarViewModel.panjikaComparisonReport.collectAsStateWithLifecycle()
    val favoriteBabyNameIds by calendarViewModel.favoriteBabyNameIds.collectAsStateWithLifecycle()
    val liveTempleStatuses by calendarViewModel.liveTempleStatuses.collectAsStateWithLifecycle()
    val todayDishaShool by calendarViewModel.todayDishaShool.collectAsStateWithLifecycle()
    val numerologyDob by calendarViewModel.numerologyDob.collectAsStateWithLifecycle()
    val checkedRecipeIngredientIds by calendarViewModel.checkedRecipeIngredientIds.collectAsStateWithLifecycle()
    val longWeekendOpportunities by calendarViewModel.longWeekendOpportunities.collectAsStateWithLifecycle()
    val horoscopeReport by calendarViewModel.horoscopeReport.collectAsStateWithLifecycle()
    val selectedHoroscopePeriod by calendarViewModel.selectedHoroscopePeriod.collectAsStateWithLifecycle()
    val horoscopeAutoState by calendarViewModel.horoscopeAutoState.collectAsStateWithLifecycle()

    val aiMode by aiViewModel.queryMode.collectAsStateWithLifecycle()
    val wisdomTopic by aiViewModel.wisdomTopic.collectAsStateWithLifecycle()
    val aiQueryInput by aiViewModel.queryInput.collectAsStateWithLifecycle()
    val aiTextState by aiViewModel.aiTextState.collectAsStateWithLifecycle()
    val wisdomHistory by aiViewModel.wisdomHistory.collectAsStateWithLifecycle()
    val groundedFestivalState by aiViewModel.groundedFestivalState.collectAsStateWithLifecycle()
    val groundedLookupState by aiViewModel.groundedLookupState.collectAsStateWithLifecycle()
    val culturalQaDomain by aiViewModel.culturalQaDomain.collectAsStateWithLifecycle()
    val culturalQaInput by aiViewModel.culturalQaInput.collectAsStateWithLifecycle()
    val culturalQaState by aiViewModel.culturalQaState.collectAsStateWithLifecycle()
    val culturalQaThread by aiViewModel.culturalQaThread.collectAsStateWithLifecycle()
    val selectedCardFestival by aiViewModel.selectedCardFestival.collectAsStateWithLifecycle()
    val greetingTitleText by aiViewModel.greetingTitleText.collectAsStateWithLifecycle()
    val greetingMessageText by aiViewModel.greetingMessageText.collectAsStateWithLifecycle()
    val recipientName by aiViewModel.recipientName.collectAsStateWithLifecycle()
    val senderName by aiViewModel.senderName.collectAsStateWithLifecycle()
    val artStyle by aiViewModel.artStyle.collectAsStateWithLifecycle()
    val cardOverlayTheme by aiViewModel.cardOverlayTheme.collectAsStateWithLifecycle()
    val wishTone by aiViewModel.wishTone.collectAsStateWithLifecycle()
    val traditionalSalutationText by aiViewModel.traditionalSalutationText.collectAsStateWithLifecycle()
    val aiWishSuggestions by aiViewModel.aiWishSuggestions.collectAsStateWithLifecycle()
    val artEditInstruction by aiViewModel.artEditInstruction.collectAsStateWithLifecycle()
    val greetingWishState by aiViewModel.greetingWishState.collectAsStateWithLifecycle()
    val artPrompt by aiViewModel.artPrompt.collectAsStateWithLifecycle()
    val artQualityTier by aiViewModel.qualityTier.collectAsStateWithLifecycle()
    val artResolution by aiViewModel.resolution.collectAsStateWithLifecycle()
    val artAspectRatio by aiViewModel.aspectRatio.collectAsStateWithLifecycle()
    val imageState by aiViewModel.imageState.collectAsStateWithLifecycle()

    val allCalendarFestivals = remember(filteredYearHolidays, filteredOdiaFestivals, monthHolidays) {
        val base = (monthHolidays + filteredYearHolidays).map { GreetingCardFestival.fromHoliday(it) }
        val odia = filteredOdiaFestivals.map { GreetingCardFestival.fromOdiaFestival(it) }
        (base + odia).distinctBy { "${it.id}_${it.dateIso}" }
    }

    var activeTab by remember { mutableStateOf(AppTab.CALENDAR) }
    var lastPrimaryTab by remember { mutableStateOf(AppTab.CALENDAR) }
    var showOdiaCalendars by remember { mutableStateOf(false) }
    var showTopLanguageMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    val openPrimaryTab: (AppTab) -> Unit = { tab ->
        if (tab != AppTab.SETTINGS) {
            lastPrimaryTab = tab
        }
        activeTab = tab
    }
    var showOtherLanguagesDialog by remember { mutableStateOf(false) }
    var showAllLanguagesPanjikaDialog by remember { mutableStateOf(false) }
    var pendingAutoLangSuggest by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }
    var signInError by remember { mutableStateOf<String?>(null) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        var skippedInitialResume = false
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (!skippedInitialResume) {
                    skippedInitialResume = true
                } else {
                    calendarViewModel.onAppForegroundOrDateTick()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(ultraHd4kEnabled) {
        aiViewModel.syncUltraHd4kDefault(ultraHd4kEnabled)
    }

    LaunchedEffect(appAutoSyncState.autoRefreshEnabled, appAutoSyncState.autoUpdateEnabled) {
        delay(200L)
        calendarViewModel.onAppForegroundOrDateTick()
        while (appAutoSyncState.autoRefreshEnabled) {
            delay(60_000L)
            calendarViewModel.onAppForegroundOrDateTick()
        }
    }

    LaunchedEffect(deepLinkDateIso) {
        if (!deepLinkDateIso.isNullOrBlank()) {
            calendarViewModel.selectDateIso(deepLinkDateIso)
            activeTab = AppTab.CALENDAR
            onDeepLinkHandled()
        }
    }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            calendarViewModel.clearActionMessage()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingNotificationAction
        pendingNotificationAction = null
        if (granted) {
            action?.invoke()
        } else {
            calendarViewModel.updateNotificationSettings(enabled = false)
            scope.launch {
                snackbarHostState.showSnackbar("Allow notification permission in system settings to receive festival alerts.")
            }
        }
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (FestivalNotificationHelper.hasNotificationPermission(context)) {
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingNotificationAction = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) {
            calendarViewModel.detectLocationAndSetState(autoSuggestLanguage = pendingAutoLangSuggest)
        } else {
            calendarViewModel.detectLocationAndSetState(autoSuggestLanguage = false)
        }
    }

    fun triggerLocationDetection(autoSuggestLang: Boolean) {
        pendingAutoLangSuggest = autoSuggestLang
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCoarse || hasFine) {
            calendarViewModel.detectLocationAndSetState(autoSuggestLanguage = autoSuggestLang)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    fun triggerOptionalGoogleSignIn() {
        if (isSigningIn) return
        signInError = null
        isSigningIn = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isSigningIn = false
                signInError = null
                onAuthStateUpdated()
            },
            onAuthError = { msg ->
                isSigningIn = false
                signInError = msg
                scope.launch { snackbarHostState.showSnackbar(msg) }
            },
            scope = scope,
            onAuthCancelled = {
                isSigningIn = false
            }
        )
    }

    if (!hasSelectedLanguage) {
        LaunchLanguageScreen(
            initialLanguageCode = language.code,
            initialUseNativeNumerals = useNativeNumerals,
            onConfirmLanguage = { code, nativeDigits ->
                calendarViewModel.completeLaunchLanguageSelection(code, nativeDigits)
            }
        )
        return
    }

    // Back button from secondary tabs returns to Calendar home cleanly
    if (activeTab != AppTab.CALENDAR) {
        BackHandler {
            activeTab = if (activeTab == AppTab.SETTINGS) lastPrimaryTab else AppTab.CALENDAR
        }
    }

    val localizedStrings = remember(language.code) {
        LocalizationFramework.stringsFor(language.code)
    }
    val dynamicAppStrings = remember(language.code) {
        DynamicStringCatalog.forLanguage(language.code)
    }
    val regionalCalendarLabels = remember(language.code) {
        RegionalCalendarLocalization.forLanguage(language.code)
    }
    val i18nState = remember(language.code, useNativeNumerals, followSystemLanguage) {
        I18nLocaleManager.buildState(
            languageCode = language.code,
            useNativeNumerals = useNativeNumerals,
            isFollowingSystemLocale = followSystemLanguage
        )
    }

    CompositionLocalProvider(
        LocalCalendarStrings provides localizedStrings,
        LocalDynamicAppStrings provides dynamicAppStrings,
        LocalRegionalCalendarLabels provides regionalCalendarLabels,
        LocalI18nState provides i18nState,
        LocalLayoutDirection provides i18nState.layoutDirection
    ) {
        val tabLabels = mapOf(
            AppTab.CALENDAR to localizedStrings.navCalendar,
            AppTab.FESTIVALS to localizedStrings.navFestivals,
            AppTab.AI_PANDIT to localizedStrings.navAiPandit,
            AppTab.CARD_STUDIO to localizedStrings.navCardStudio,
            AppTab.PANJIKA to localizedStrings.navPanjika,
            AppTab.SETTINGS to localizedStrings.navSettings
        )

        val isAnyAutoSyncRunning = isSyncingCloud ||
            appAutoSyncState.isDailySyncing ||
            horoscopeAutoState.isSyncing ||
            odiaAutoUpdateState.isSyncing

        @OptIn(ExperimentalMaterial3Api::class)
        val appTopBar: @Composable () -> Unit = {
            androidx.compose.foundation.layout.Column {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    navigationIcon = {
                        if (activeTab == AppTab.SETTINGS) {
                            IconButton(
                                onClick = { activeTab = lastPrimaryTab },
                                modifier = Modifier.testTag("settings_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        } else {
                            Box(modifier = Modifier.padding(start = 6.dp)) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable { showTopLanguageMenu = true }
                                        .testTag("app_bar_language_menu_button")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Translate,
                                            contentDescription = localizedStrings.switchLanguageLabel,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = language.nativeName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 76.dp)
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
                                    expanded = showTopLanguageMenu,
                                    activeLanguage = language,
                                    onDismiss = { showTopLanguageMenu = false },
                                    onSelectLanguage = calendarViewModel::selectLanguage,
                                    onOpenOtherLanguages = { showOtherLanguagesDialog = true }
                                )
                            }
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("app_bar_centered_brand")
                        ) {
                            BharatBrandLogoBadge(
                                size = 34.dp,
                                borderWidth = 1.5.dp,
                                contentDescription = localizedStrings.appTitle
                            )
                            androidx.compose.foundation.layout.Column(
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = localizedStrings.appTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (ultraHd4kEnabled) {
                                    Text(
                                        text = "4K Ultra-HD · ${activeRegionalAlmanac.nativeName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("app_bar_4k_subtitle")
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        Box {
                            IconButton(
                                onClick = { showMoreMenu = true },
                                modifier = Modifier.testTag("app_bar_more_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = localizedStrings.otherLanguagesOption
                                )
                            }
                            AppOverflowMenu(
                                expanded = showMoreMenu,
                                activeLanguage = language,
                                activeAlmanac = activeRegionalAlmanac,
                                selectedPanjikasByLanguage = selectedPanjikasByLanguage,
                                isSignedIn = calendarViewModel.isSignedIn,
                                ultraHd4kEnabled = ultraHd4kEnabled,
                                onDismiss = { showMoreMenu = false },
                                onSelectPanjika = calendarViewModel::selectPanjikaForLanguage,
                                onOpenAllLanguagesPanjikaDialog = { showAllLanguagesPanjikaDialog = true },
                                onOpenRegionalPanjikaHub = {
                                    showOdiaCalendars = false
                                    openPrimaryTab(AppTab.PANJIKA)
                                },
                                onOpenOtherLanguages = { showOtherLanguagesDialog = true },
                                onSyncOrSignIn = {
                                    if (calendarViewModel.isSignedIn) {
                                        calendarViewModel.syncCloudEventsAndRemindersNow()
                                    } else {
                                        triggerOptionalGoogleSignIn()
                                    }
                                },
                                onDetectLocation = { triggerLocationDetection(false) },
                                onToggleUltraHd4k = calendarViewModel::toggleUltraHd4kMode,
                                onOpenSettings = { activeTab = AppTab.SETTINGS }
                            )
                        }
                    }
                )
                TopAutoSyncProgressRibbon(isSyncing = isAnyAutoSyncRunning)
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp
            val is4kViewport = maxWidth >= UltraHd4kConfig.VIEWPORT_4K_THRESHOLD_DP.dp
            val ultraHdConfig = remember(ultraHd4kEnabled, is4kViewport, useRail) {
                UltraHd4kConfig(
                    enabled = ultraHd4kEnabled,
                    is4kViewport = is4kViewport,
                    isExpandedScreen = useRail
                )
            }

            CompositionLocalProvider(LocalUltraHd4kConfig provides ultraHdConfig) {
            val contentSlot: @Composable (Modifier) -> Unit = { contentModifier ->
                Box(modifier = contentModifier) {
                    BharatAmbientWatermarkLayer()
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            (fadeIn(tween(210)) + scaleIn(initialScale = 0.985f, animationSpec = tween(210)))
                                .togetherWith(fadeOut(tween(140)))
                        },
                        label = "bharat_tab_transition"
                    ) { currentTab ->
                    when (currentTab) {
                        AppTab.CALENDAR -> CalendarScreen(
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            selectedState = selectedState,
                            displayedYear = displayedYear,
                            displayedMonth = displayedMonth,
                            selectedDate = selectedDate,
                            panchang = panchang,
                            monthHolidays = monthHolidays,
                            eventsState = eventsState,
                            isSignedIn = calendarViewModel.isSignedIn,
                            isSigningIn = isSigningIn,
                            isSyncingCloud = isSyncingCloud,
                            onGoogleSignIn = ::triggerOptionalGoogleSignIn,
                            onSyncCloudNow = calendarViewModel::syncCloudEventsAndRemindersNow,
                            onSelectDate = calendarViewModel::selectDate,
                            onPreviousMonth = calendarViewModel::previousMonth,
                            onNextMonth = calendarViewModel::nextMonth,
                            onJumpToToday = calendarViewModel::jumpToToday,
                            onOpenSettings = { activeTab = AppTab.SETTINGS },
                            onRequestLocationDetect = { triggerLocationDetection(false) },
                            onAddOrEditEvent = { existing, title, notes, dateIso, timeLabel, category, reminderEnabled, reminderLeadDays ->
                                calendarViewModel.addOrUpdateEvent(
                                    existingEventId = existing?.id,
                                    title = title,
                                    notes = notes,
                                    dateIso = dateIso,
                                    timeLabel = timeLabel,
                                    category = category,
                                    reminderEnabled = reminderEnabled,
                                    reminderLeadDays = reminderLeadDays
                                )
                            },
                            onDeleteEvent = calendarViewModel::deleteEvent,
                            onLiveSearchDay = { prompt ->
                                activeTab = AppTab.AI_PANDIT
                                aiViewModel.submitQuery(
                                    query = prompt,
                                    mode = AiQueryMode.LIVE_SEARCH,
                                    languageEnglishName = language.englishName,
                                    languageNativeName = language.nativeName,
                                    stateName = selectedState.displayName
                                )
                            },
                            onAskCulturalWisdom = { prompt, topic ->
                                val panchangSummary =
                                    "${panchang.dateIso}: ${panchang.hinduMasaName}, Tithi ${panchang.tithiName} (${panchang.pakshaName}), Nakshatra ${panchang.nakshatraName}, Yoga ${panchang.yogaName}, Karana ${panchang.karanaName}"
                                activeTab = AppTab.AI_PANDIT
                                aiViewModel.submitQuery(
                                    query = prompt,
                                    mode = AiQueryMode.CULTURAL_WISDOM,
                                    languageEnglishName = language.englishName,
                                    languageNativeName = language.nativeName,
                                    stateName = selectedState.displayName,
                                    panchangContext = panchangSummary,
                                    topicOverride = topic
                                )
                            },
                            onCreateCardForHoliday = { festival ->
                                activeTab = AppTab.CARD_STUDIO
                                aiViewModel.selectFestivalForCard(festival, language)
                            },
                            onOpenOdiaCalendars = {
                                showOdiaCalendars = true
                                openPrimaryTab(AppTab.FESTIVALS)
                            },
                            onOpenRegionalPanjika = {
                                showOdiaCalendars = false
                                openPrimaryTab(AppTab.PANJIKA)
                            },
                            regionalProfile = activeRegionalPanjikaProfile,
                            activeAlmanac = activeRegionalAlmanac,
                            selectedPanjikasByLanguage = selectedPanjikasByLanguage,
                            appAutoSyncState = appAutoSyncState,
                            aiDailyPanchangState = aiDailyPanchangState,
                            onFetchTodayAiPanchang = { calendarViewModel.fetchAiPanchangForDate(force = true) },
                            onFetchAiPanchangForDate = { date ->
                                calendarViewModel.fetchAiPanchangForDate(targetDate = date, force = true)
                            },
                            choghadiyaTimeline = choghadiyaTimeline,
                            selectedMuhuratCeremony = selectedMuhuratCeremony,
                            upcomingShubhMuhurats = upcomingShubhMuhurats,
                            monthVratObservances = monthVratObservances,
                            kundaliCompatibility = kundaliDailyCompatibility,
                            checkedSamagriIds = checkedSamagriIds,
                            onSelectMuhuratCeremony = calendarViewModel::selectMuhuratCeremony,
                            onUpdateKundaliProfile = calendarViewModel::updateUserKundaliProfile,
                            onToggleSamagriItemChecked = calendarViewModel::toggleSamagriItemChecked,
                            onExport4kWallCalendar = calendarViewModel::exportMonthly4kWallCalendar,
                            onSelectLanguage = calendarViewModel::selectLanguage,
                            onOpenOtherLanguages = { showOtherLanguagesDialog = true },
                            onSelectPanjika = calendarViewModel::selectPanjikaForLanguage,
                            onOpenAllLanguagesPanjikas = { showAllLanguagesPanjikaDialog = true },
                            dailyPanchangNotificationsEnabled = dailyPanchangNotificationsEnabled,
                            dailyPanchangNotificationHour = dailyPanchangNotificationHour,
                            isSendingDailyPanchangNotification = isSendingDailyPanchangNotification,
                            onToggleDailyPanchangNotifications = { enabled ->
                                if (enabled) {
                                    runWithNotificationPermission {
                                        calendarViewModel.updateDailyPanchangNotificationSettings(enabled = true)
                                    }
                                } else {
                                    calendarViewModel.updateDailyPanchangNotificationSettings(enabled = false)
                                }
                            },
                            onTriggerDailyPanchangNotificationNow = {
                                runWithNotificationPermission {
                                    calendarViewModel.triggerImmediateDailyPanchangNotification()
                                }
                            },
                            lunarAnniversaries = resolvedLunarAnniversaries,
                            onAddLunarAnniversary = { title, person, type, masaIdx, isShukla, tithiNum, notes ->
                                calendarViewModel.addLunarAnniversary(
                                    title = title,
                                    personName = person,
                                    type = type,
                                    masaIndex = masaIdx,
                                    isShukla = isShukla,
                                    tithiNumber = tithiNum,
                                    notes = notes
                                )
                            },
                            onDeleteLunarAnniversary = calendarViewModel::deleteLunarAnniversary,
                            onSyncLunarAnniversaryReminder = calendarViewModel::syncLunarAnniversaryToReminder,
                            dailySankalp = dailySankalp,
                            sankalpProfile = sankalpProfile,
                            japamalaState = japamalaState,
                            onUpdateSankalpProfile = calendarViewModel::updateSankalpProfile,
                            onIncrementJapamalaBead = calendarViewModel::incrementJapamalaBead,
                            onResetJapamalaBeads = calendarViewModel::resetJapamalaBeads,
                            onSelectJapamalaMantra = calendarViewModel::selectJapamalaMantra,
                            grahanStatuses = grahanLiveStatuses,
                            planetaryTransits = planetaryTransits,
                            panjikaComparisonMode = panjikaComparisonMode,
                            panjikaComparisonReport = panjikaComparisonReport,
                            onSelectPanjikaComparisonMode = calendarViewModel::setPanjikaComparisonMode,
                            favoriteBabyNameIds = favoriteBabyNameIds,
                            onToggleFavoriteBabyName = calendarViewModel::toggleFavoriteBabyName,
                            liveTempleStatuses = liveTempleStatuses,
                            todayDishaShool = todayDishaShool,
                            numerologyDob = numerologyDob,
                            onUpdateNumerologyDob = calendarViewModel::updateNumerologyDob,
                            checkedRecipeIngredientIds = checkedRecipeIngredientIds,
                            onToggleRecipeIngredient = calendarViewModel::toggleRecipeIngredientChecked,
                            longWeekendOpportunities = longWeekendOpportunities,
                            onSaveLongWeekendToCalendar = calendarViewModel::saveLongWeekendToCalendar,
                            horoscopeReport = horoscopeReport,
                            selectedHoroscopePeriod = selectedHoroscopePeriod,
                            horoscopeAutoState = horoscopeAutoState,
                            onSelectHoroscopeRashi = calendarViewModel::selectHoroscopeRashi,
                            onSelectHoroscopePeriod = calendarViewModel::selectHoroscopePeriod,
                            onToggleHoroscopeAutoUpdate = calendarViewModel::toggleHoroscopeAutoUpdate,
                            onRefreshHoroscopeNow = { calendarViewModel.syncHoroscopeNow(force = true) },
                            allStateHolidays = allStateHolidaysForYear,
                            hiddenHolidaysCount = hiddenHolidaysCount,
                            stateHolidayFetchState = stateHolidayFetchState,
                            holidayVisibilityPrefs = holidayVisibilityPrefs,
                            onStateChange = calendarViewModel::selectState,
                            onFetchStateHolidaysNow = { calendarViewModel.fetchStateHolidaysNow(force = true) },
                            onToggleReligionVisibility = calendarViewModel::toggleHolidayReligionVisibility,
                            onTogglePanIndiaHolidays = calendarViewModel::togglePanIndiaHolidays,
                            onToggleRegionalStateHolidays = calendarViewModel::toggleRegionalStateHolidays,
                            onToggleGazettedOnlyHolidays = calendarViewModel::toggleGazettedOnlyHolidays,
                            onSetIndividualHolidayVisible = calendarViewModel::setIndividualHolidayVisible,
                            onTogglePinHoliday = calendarViewModel::togglePinHoliday,
                            onApplyVisibilityPreset = calendarViewModel::applyHolidayVisibilityPreset,
                            onRestoreAllHiddenHolidays = calendarViewModel::restoreAllHiddenHolidays,
                            onResetHolidayVisibilityPreferences = calendarViewModel::resetHolidayVisibilityPreferences,
                            currentDatePanchang = currentDatePanchang,
                            panchangUseLiveMoment = panchangUseLiveMoment,
                            onTogglePanchangLiveMomentMode = calendarViewModel::togglePanchangLiveMomentMode,
                            onSelectPanchangLocationPreset = calendarViewModel::selectPanchangLocationPreset,
                            onSetCustomPanchangLocation = calendarViewModel::setCustomPanchangLocation,
                            muhuratCalculatorConfig = muhuratCalculatorConfig,
                            calculatedShubhMuhurats = calculatedShubhMuhurats,
                            onShiftMuhuratStartDateDays = calendarViewModel::shiftMuhuratStartDateDays,
                            onResetMuhuratStartDateToday = {
                                calendarViewModel.setMuhuratStartDate(com.example.viewmodel.CalendarDate.today())
                            },
                            onSelectMuhuratScanDays = calendarViewModel::setMuhuratScanDays,
                            onSelectMuhuratTimePreference = calendarViewModel::setMuhuratTimePreference,
                            onToggleMuhuratPersonalMatch = calendarViewModel::toggleMuhuratPersonalMatch,
                            selectedCommunity = selectedCommunity,
                            communityAuspiciousDates = communityCalendarBundle.auspiciousDates,
                            onSaveCommunityAuspiciousReminder = calendarViewModel::saveCommunityAuspiciousReminder
                        )

                        AppTab.FESTIVALS -> FestivalsScreen(
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            displayedYear = displayedYear,
                            selectedState = selectedState,
                            significanceFilter = significanceFilter,
                            searchQuery = holidaySearchQuery,
                            holidays = filteredYearHolidays,
                            locationUiState = locationUiState,
                            showOdiaCalendars = showOdiaCalendars,
                            odiaAutoUpdateState = odiaAutoUpdateState,
                            odiaEditionFilter = odiaEditionFilter,
                            odiaCategoryFilter = odiaCategoryFilter,
                            odiaSearchQuery = odiaSearchQuery,
                            odiaFestivals = filteredOdiaFestivals,
                            odiaMetadata = selectedDateOdiaMetadata,
                            odiaEditionPanchang = selectedEditionPanchang,
                            onShowOdiaCalendarsChange = { showOdiaCalendars = it },
                            onYearChange = calendarViewModel::setDisplayedYear,
                            onStateChange = calendarViewModel::selectState,
                            onSignificanceChange = calendarViewModel::setHolidaySignificanceFilter,
                            onSearchQueryChange = calendarViewModel::setHolidaySearchQuery,
                            onRequestLocationDetect = { triggerLocationDetection(false) },
                            onSelectOdiaEdition = calendarViewModel::selectOdiaEdition,
                            onOdiaEditionFilterChange = calendarViewModel::setOdiaEditionFilter,
                            onOdiaCategoryFilterChange = calendarViewModel::setOdiaCategoryFilter,
                            onOdiaSearchQueryChange = calendarViewModel::setOdiaSearchQuery,
                            onToggleOdiaAutoUpdate = calendarViewModel::toggleOdiaAutoUpdate,
                            onSyncOdiaNow = calendarViewModel::syncOdiaCalendarsNow,
                            onAutoSyncOdiaIfNeeded = calendarViewModel::syncOdiaCalendarsIfNeeded,
                            onSearchOdiaWeb = calendarViewModel::searchOdiaPanjikaDetailsLive,
                            onJumpToDate = { date ->
                                calendarViewModel.selectDate(date)
                                activeTab = AppTab.CALENDAR
                            },
                            onVerifyHolidayLive = { prompt ->
                                activeTab = AppTab.AI_PANDIT
                                aiViewModel.submitQuery(
                                    query = prompt,
                                    mode = AiQueryMode.LIVE_SEARCH,
                                    languageEnglishName = language.englishName,
                                    languageNativeName = language.nativeName,
                                    stateName = selectedState.displayName
                                )
                            },
                            onAskHolidayWisdom = { prompt ->
                                val panchangSummary =
                                    "${panchang.dateIso}: ${panchang.hinduMasaName}, Tithi ${panchang.tithiName} (${panchang.pakshaName}), Nakshatra ${panchang.nakshatraName}"
                                activeTab = AppTab.AI_PANDIT
                                aiViewModel.submitQuery(
                                    query = prompt,
                                    mode = AiQueryMode.CULTURAL_WISDOM,
                                    languageEnglishName = language.englishName,
                                    languageNativeName = language.nativeName,
                                    stateName = selectedState.displayName,
                                    panchangContext = panchangSummary,
                                    topicOverride = com.example.data.ai.CulturalWisdomTopic.FESTIVALS
                                )
                            },
                            onGenerateHolidayCard = { festival ->
                                activeTab = AppTab.CARD_STUDIO
                                aiViewModel.selectFestivalForCard(festival, language)
                            },
                            regionalProfile = activeRegionalPanjikaProfile,
                            activeAlmanac = activeRegionalAlmanac,
                            appAutoSyncState = appAutoSyncState,
                            onSyncDailyPanjikaNow = { calendarViewModel.syncDailyPanjikaNow(force = true) },
                            onSearchLanguagePanjikaLive = calendarViewModel::searchActiveLanguagePanjikaLive,
                            onJumpToDateIso = { dateIso ->
                                calendarViewModel.selectDateIso(dateIso)
                                activeTab = AppTab.CALENDAR
                            },
                            onSelectPanjika = calendarViewModel::selectPanjikaForLanguage,
                            onOpenAllLanguagesPanjikas = { showAllLanguagesPanjikaDialog = true },
                            checkedSamagriIds = checkedSamagriIds,
                            onToggleSamagriItemChecked = calendarViewModel::toggleSamagriItemChecked,
                            groundedFestivalState = groundedFestivalState,
                            onVerifyFestivalGrounded = { targetHoliday ->
                                val target = targetHoliday
                                    ?: nextUpcomingFestival?.holiday
                                    ?: filteredYearHolidays.firstOrNull()
                                if (target != null) {
                                    aiViewModel.verifyFestivalWithGoogleSearch(
                                        festivalId = target.id,
                                        festivalDefaultName = target.defaultName,
                                        festivalLocalizedName = target.localizedTitle(language.code),
                                        year = target.year,
                                        dateIsoHint = "%04d-%02d-%02d".format(target.year, target.month, target.day),
                                        stateName = selectedState.displayName,
                                        almanacName = "${activeRegionalAlmanac.name} (${activeRegionalAlmanac.nativeName})",
                                        languageCode = language.code,
                                        languageEnglishName = language.englishName,
                                        languageNativeName = language.nativeName
                                    )
                                } else {
                                    aiViewModel.verifyFestivalWithGoogleSearch(
                                        festivalId = "year_${displayedYear}_${selectedState.code}",
                                        festivalDefaultName = "Major Upcoming Indian Festivals in $displayedYear",
                                        festivalLocalizedName = "Major Upcoming Indian Festivals in $displayedYear",
                                        year = displayedYear,
                                        dateIsoHint = selectedDate.toIso(),
                                        stateName = selectedState.displayName,
                                        almanacName = "${activeRegionalAlmanac.name} (${activeRegionalAlmanac.nativeName})",
                                        languageCode = language.code,
                                        languageEnglishName = language.englishName,
                                        languageNativeName = language.nativeName
                                    )
                                }
                            },
                            onDismissGroundedVerification = aiViewModel::dismissGroundedFestivalVerification,
                            onExportOdiaWallSheet = calendarViewModel::exportOdiaWallSheet,
                            allStateHolidays = allStateHolidaysForYear,
                            hiddenHolidaysCount = hiddenHolidaysCount,
                            stateHolidayFetchState = stateHolidayFetchState,
                            holidayVisibilityPrefs = holidayVisibilityPrefs,
                            onFetchStateHolidaysNow = { calendarViewModel.fetchStateHolidaysNow(force = true) },
                            onToggleReligionVisibility = calendarViewModel::toggleHolidayReligionVisibility,
                            onTogglePanIndiaHolidays = calendarViewModel::togglePanIndiaHolidays,
                            onToggleRegionalStateHolidays = calendarViewModel::toggleRegionalStateHolidays,
                            onToggleGazettedOnlyHolidays = calendarViewModel::toggleGazettedOnlyHolidays,
                            onSetIndividualHolidayVisible = calendarViewModel::setIndividualHolidayVisible,
                            onTogglePinHoliday = calendarViewModel::togglePinHoliday,
                            onApplyVisibilityPreset = calendarViewModel::applyHolidayVisibilityPreset,
                            onRestoreAllHiddenHolidays = calendarViewModel::restoreAllHiddenHolidays,
                            onResetHolidayVisibilityPreferences = calendarViewModel::resetHolidayVisibilityPreferences,
                            groundedLookupState = groundedLookupState,
                            onRunGroundedLookup = { scope, customQuery ->
                                val now = java.util.Calendar.getInstance()
                                val todayIso = "%04d-%02d-%02d".format(
                                    now.get(java.util.Calendar.YEAR),
                                    now.get(java.util.Calendar.MONTH) + 1,
                                    now.get(java.util.Calendar.DAY_OF_MONTH)
                                )
                                val religionHint = if (
                                    scope != com.example.data.ai.FestivalLookupScope.MULTI_FAITH &&
                                    scope != com.example.data.ai.FestivalLookupScope.PAN_INDIA_COMPARE &&
                                    holidayVisibilityPrefs.visibleReligions.size in 1..2
                                ) {
                                    holidayVisibilityPrefs.visibleReligions.joinToString(", ") { it.displayName }
                                } else {
                                    null
                                }
                                aiViewModel.lookupUpcomingFestivalsAndMuhurtas(
                                    todayIso = todayIso,
                                    targetYear = displayedYear,
                                    state = selectedState,
                                    almanacName = "${activeRegionalAlmanac.name} (${activeRegionalAlmanac.nativeName})",
                                    scope = scope,
                                    language = language,
                                    religionFilterLabel = religionHint,
                                    customQuery = customQuery
                                )
                            },
                            onRunGroundedRegionalLookup = { scope, targetState, targetYear, customQuery ->
                                val now = java.util.Calendar.getInstance()
                                val todayIso = "%04d-%02d-%02d".format(
                                    now.get(java.util.Calendar.YEAR),
                                    now.get(java.util.Calendar.MONTH) + 1,
                                    now.get(java.util.Calendar.DAY_OF_MONTH)
                                )
                                val religionHint = if (
                                    scope != com.example.data.ai.FestivalLookupScope.MULTI_FAITH &&
                                    scope != com.example.data.ai.FestivalLookupScope.PAN_INDIA_COMPARE &&
                                    holidayVisibilityPrefs.visibleReligions.size in 1..2
                                ) {
                                    holidayVisibilityPrefs.visibleReligions.joinToString(", ") { it.displayName }
                                } else {
                                    null
                                }
                                aiViewModel.lookupUpcomingFestivalsAndMuhurtas(
                                    todayIso = todayIso,
                                    targetYear = targetYear,
                                    state = targetState,
                                    almanacName = "${activeRegionalAlmanac.name} (${activeRegionalAlmanac.nativeName})",
                                    scope = scope,
                                    language = language,
                                    religionFilterLabel = religionHint,
                                    customQuery = customQuery
                                )
                            },
                            onCreateGroundedHolidayCard = { groundedHoliday ->
                                val cardFestival = com.example.data.ai.GreetingCardFestival.fromGroundedHoliday(
                                    holiday = groundedHoliday,
                                    languageCode = language.code
                                )
                                activeTab = AppTab.CARD_STUDIO
                                aiViewModel.selectFestivalForCard(cardFestival, language)
                            },
                            onDismissGroundedLookup = aiViewModel::dismissGroundedLookup,
                            onOpenLanguageSwitcher = { showOtherLanguagesDialog = true },
                            selectedCommunity = selectedCommunity,
                            communityBundle = communityCalendarBundle,
                            communityFetchState = communityCalendarFetchState,
                            onSelectCommunity = calendarViewModel::selectCommunity,
                            onFetchCommunityNow = { calendarViewModel.fetchCommunityCalendarNow(force = true) },
                            onSaveCommunityAuspiciousReminder = calendarViewModel::saveCommunityAuspiciousReminder
                        )

                        AppTab.AI_PANDIT -> {
                            val panchangSummary =
                                "${panchang.dateIso}: ${panchang.hinduMasaName}, Tithi ${panchang.tithiName} (${panchang.pakshaName}), Nakshatra ${panchang.nakshatraName}, Yoga ${panchang.yogaName}, Karana ${panchang.karanaName}, Abhijit Muhurat ${panchang.abhijitMuhurat}, Rahu Kaal ${panchang.rahuKaal}"
                            AiPanditScreen(
                                language = language,
                                selectedState = selectedState,
                                panchang = panchang,
                                queryMode = aiMode,
                                wisdomTopic = wisdomTopic,
                                queryInput = aiQueryInput,
                                uiState = aiTextState,
                                wisdomHistory = wisdomHistory,
                                onModeChange = aiViewModel::setQueryMode,
                                onTopicChange = aiViewModel::setWisdomTopic,
                                onQueryChange = aiViewModel::setQueryInput,
                                onSubmit = {
                                    aiViewModel.submitQuery(
                                        query = aiQueryInput,
                                        mode = aiMode,
                                        languageEnglishName = language.englishName,
                                        languageNativeName = language.nativeName,
                                        stateName = selectedState.displayName,
                                        panchangContext = panchangSummary
                                    )
                                },
                                onSelectQuickPrompt = { prompt, mode ->
                                    aiViewModel.submitQuery(
                                        query = prompt,
                                        mode = mode,
                                        languageEnglishName = language.englishName,
                                        languageNativeName = language.nativeName,
                                        stateName = selectedState.displayName,
                                        panchangContext = panchangSummary
                                    )
                                },
                                onClearHistory = aiViewModel::clearWisdomHistory,
                                activeAlmanacName = "${activeRegionalAlmanac.name} (${activeRegionalAlmanac.nativeName})",
                                culturalQaDomain = culturalQaDomain,
                                culturalQaInput = culturalQaInput,
                                culturalQaState = culturalQaState,
                                culturalQaThread = culturalQaThread,
                                onSelectCulturalQaDomain = aiViewModel::selectCulturalQaDomain,
                                onCulturalQaInputChange = aiViewModel::setCulturalQaInput,
                                onAskHighThinkingCulturalQa = { question, domainOverride ->
                                    aiViewModel.askHighThinkingCulturalQa(
                                        question = question,
                                        domainOverride = domainOverride,
                                        language = language,
                                        stateName = selectedState.displayName,
                                        almanacName = "${activeRegionalAlmanac.name} (${activeRegionalAlmanac.nativeName})",
                                        panchangContext = panchangSummary
                                    )
                                },
                                onClearCulturalQaThread = aiViewModel::clearCulturalQaThread
                            )
                        }

                        AppTab.CARD_STUDIO -> CardStudioScreen(
                            language = language,
                            allCalendarFestivals = allCalendarFestivals,
                            selectedFestival = selectedCardFestival,
                            greetingTitleText = greetingTitleText,
                            greetingMessageText = greetingMessageText,
                            recipientName = recipientName,
                            senderName = senderName,
                            artStyle = artStyle,
                            overlayTheme = cardOverlayTheme,
                            greetingWishState = greetingWishState,
                            prompt = artPrompt,
                            qualityTier = artQualityTier,
                            resolution = artResolution,
                            aspectRatio = artAspectRatio,
                            uiState = imageState,
                            onSelectFestival = { fest ->
                                aiViewModel.selectFestivalForCard(fest, language)
                            },
                            onSyncLanguageDefault = { defaultFest ->
                                aiViewModel.syncCardLanguage(language, defaultFest)
                            },
                            onGreetingTitleChange = aiViewModel::setGreetingTitleText,
                            onGreetingMessageChange = aiViewModel::setGreetingMessageText,
                            onRecipientNameChange = { name -> aiViewModel.setRecipientName(name, language) },
                            onSenderNameChange = aiViewModel::setSenderName,
                            onArtStyleChange = aiViewModel::setArtStyle,
                            onOverlayThemeChange = aiViewModel::setCardOverlayTheme,
                            onResetWishTemplate = { aiViewModel.resetRegionalWishTemplate(language) },
                            onGenerateAiWish = { aiViewModel.generateAiRegionalWish(language) },
                            onPromptChange = aiViewModel::setArtPrompt,
                            onQualityTierChange = aiViewModel::setQualityTier,
                            onResolutionChange = aiViewModel::setResolution,
                            onAspectRatioChange = aiViewModel::setAspectRatio,
                            onGenerate = aiViewModel::generateArt,
                            wishTone = wishTone,
                            traditionalSalutationText = traditionalSalutationText,
                            aiWishSuggestions = aiWishSuggestions,
                            artEditInstruction = artEditInstruction,
                            onWishToneChange = { tone -> aiViewModel.setWishTone(tone, language) },
                            onApplyAiWishSuggestion = aiViewModel::applyAiWishSuggestion,
                            onGenerateCompleteAiCard = { aiViewModel.generateCompleteAiGreetingCard(language) },
                            onArtEditInstructionChange = aiViewModel::setArtEditInstruction,
                            onRefineArtwork = aiViewModel::refineGeneratedArtwork,
                            onSelectLanguage = calendarViewModel::selectLanguage,
                            onOpenAllLanguages = { showOtherLanguagesDialog = true }
                        )

                        AppTab.PANJIKA -> PanjikaScreen(
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            displayedYear = displayedYear,
                            panchang = panchang,
                            regionalProfile = activeRegionalPanjikaProfile,
                            activeAlmanac = activeRegionalAlmanac,
                            selectedPanjikasByLanguage = selectedPanjikasByLanguage,
                            appAutoSyncState = appAutoSyncState,
                            panjikaComparisonMode = panjikaComparisonMode,
                            panjikaComparisonReport = panjikaComparisonReport,
                            onSelectPanjikaComparisonMode = calendarViewModel::setPanjikaComparisonMode,
                            onSyncDailyPanjikaNow = { calendarViewModel.syncDailyPanjikaNow(force = true) },
                            onSearchLanguagePanjikaLive = calendarViewModel::searchActiveLanguagePanjikaLive,
                            onSelectPanjika = calendarViewModel::selectPanjikaForLanguage,
                            onOpenAllLanguagesPanjikas = { showAllLanguagesPanjikaDialog = true },
                            onOpenOdiaCalendars = {
                                showOdiaCalendars = true
                                openPrimaryTab(AppTab.FESTIVALS)
                            },
                            onJumpToDateIso = { dateIso ->
                                calendarViewModel.selectDateIso(dateIso)
                                openPrimaryTab(AppTab.CALENDAR)
                            },
                            currentDatePanchang = currentDatePanchang,
                            selectedState = selectedState,
                            useLiveMomentMode = panchangUseLiveMoment,
                            onToggleLiveMomentMode = calendarViewModel::togglePanchangLiveMomentMode,
                            onRequestLocationDetect = { triggerLocationDetection(false) },
                            onSelectLocationPreset = calendarViewModel::selectPanchangLocationPreset,
                            onSetCustomLocation = calendarViewModel::setCustomPanchangLocation,
                            muhuratConfig = muhuratCalculatorConfig,
                            calculatedMuhurats = calculatedShubhMuhurats,
                            userRashi = kundaliDailyCompatibility.userRashi,
                            userNakshatraIndex = kundaliDailyCompatibility.userNakshatraIndex,
                            onSelectMuhuratCeremony = calendarViewModel::selectMuhuratCeremony,
                            onShiftMuhuratStartDateDays = calendarViewModel::shiftMuhuratStartDateDays,
                            onResetMuhuratStartDateToday = {
                                calendarViewModel.setMuhuratStartDate(com.example.viewmodel.CalendarDate.today())
                            },
                            onSelectMuhuratScanDays = calendarViewModel::setMuhuratScanDays,
                            onSelectMuhuratTimePreference = calendarViewModel::setMuhuratTimePreference,
                            onToggleMuhuratPersonalMatch = calendarViewModel::toggleMuhuratPersonalMatch,
                            onUpdateKundaliProfile = calendarViewModel::updateUserKundaliProfile,
                            onSaveMuhuratReminder = { result ->
                                val category = when (result.ceremony) {
                                    com.example.data.panchang.MuhuratCeremony.BUSINESS_LAUNCH ->
                                        com.example.data.firebase.EventCategory.WORK
                                    com.example.data.panchang.MuhuratCeremony.VIVAH,
                                    com.example.data.panchang.MuhuratCeremony.GRIHA_PRAVESH ->
                                        com.example.data.firebase.EventCategory.FAMILY
                                    else -> com.example.data.firebase.EventCategory.VRAT
                                }
                                val topSlot = result.auspiciousSlots.firstOrNull()?.timeRangeLabel ?: result.abhijitWindow
                                calendarViewModel.addOrUpdateEvent(
                                    existingEventId = null,
                                    title = "${result.ceremony.title} Muhurat (${result.grade.label})",
                                    notes = "${result.tithiSummary} · ${result.nakshatraSummary} · Best Window: $topSlot · Avoid Rahu Kaal ${result.avoidRahuKaal}",
                                    dateIso = result.dateIso,
                                    timeLabel = topSlot,
                                    category = category,
                                    reminderEnabled = true,
                                    reminderLeadDays = 1
                                )
                            },
                            onAskAboutMuhurat = { prompt ->
                                val panchangSummary =
                                    "${panchang.dateIso}: ${panchang.hinduMasaName}, Tithi ${panchang.tithiName} (${panchang.pakshaName}), Nakshatra ${panchang.nakshatraName}"
                                openPrimaryTab(AppTab.AI_PANDIT)
                                aiViewModel.submitQuery(
                                    query = prompt,
                                    mode = AiQueryMode.CULTURAL_WISDOM,
                                    languageEnglishName = language.englishName,
                                    languageNativeName = language.nativeName,
                                    stateName = selectedState.displayName,
                                    panchangContext = panchangSummary,
                                    topicOverride = com.example.data.ai.CulturalWisdomTopic.PANCHANG
                                )
                            },
                            selectedDate = selectedDate,
                            onStepDateDays = { deltaDays ->
                                val cal = java.util.Calendar.getInstance().apply {
                                    set(java.util.Calendar.YEAR, selectedDate.year)
                                    set(java.util.Calendar.MONTH, selectedDate.month - 1)
                                    set(java.util.Calendar.DAY_OF_MONTH, selectedDate.day)
                                    add(java.util.Calendar.DAY_OF_MONTH, deltaDays)
                                }
                                calendarViewModel.selectDate(
                                    com.example.viewmodel.CalendarDate(
                                        year = cal.get(java.util.Calendar.YEAR),
                                        month = cal.get(java.util.Calendar.MONTH) + 1,
                                        day = cal.get(java.util.Calendar.DAY_OF_MONTH)
                                    )
                                )
                            },
                            onJumpToToday = calendarViewModel::jumpToToday,
                            onSelectLanguage = calendarViewModel::selectLanguage,
                            onOpenAllLanguages = { showOtherLanguagesDialog = true }
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            activeLanguage = language,
                            useNativeNumerals = useNativeNumerals,
                            followSystemLanguage = followSystemLanguage,
                            selectedState = selectedState,
                            locationUiState = locationUiState,
                            notificationsEnabled = notificationsEnabled,
                            notificationLeadDays = notificationLeadDays,
                            regionalOnlyAlerts = regionalOnlyAlerts,
                            notificationReligions = notificationReligions,
                            isCheckingAlerts = isCheckingAlerts,
                            nextUpcomingFestival = nextUpcomingFestival,
                            isSignedIn = calendarViewModel.isSignedIn,
                            isSigningIn = isSigningIn,
                            isSyncingCloud = isSyncingCloud,
                            syncedEventsCount = syncedEventsCount,
                            signInError = signInError,
                            userEmail = userEmail,
                            userDisplayName = userDisplayName,
                            onSelectLanguage = calendarViewModel::selectLanguage,
                            onToggleNativeNumerals = calendarViewModel::toggleNativeNumerals,
                            onToggleFollowSystemLanguage = calendarViewModel::toggleFollowSystemLanguage,
                            onSelectState = calendarViewModel::selectState,
                            onDetectLocation = { autoSuggest -> triggerLocationDetection(autoSuggest) },
                            onToggleNotifications = { enabled ->
                                if (enabled) {
                                    runWithNotificationPermission {
                                        calendarViewModel.updateNotificationSettings(enabled = true)
                                    }
                                } else {
                                    calendarViewModel.updateNotificationSettings(enabled = false)
                                }
                            },
                            onSelectNotificationLeadDays = { days ->
                                calendarViewModel.updateNotificationSettings(leadDays = days)
                            },
                            onToggleRegionalOnlyAlerts = { regionalOnly ->
                                calendarViewModel.updateNotificationSettings(regionalOnly = regionalOnly)
                            },
                            onToggleNotificationReligion = calendarViewModel::toggleNotificationReligion,
                            onSetNotificationReligions = calendarViewModel::setNotificationReligions,
                            onCheckAlertsNow = {
                                runWithNotificationPermission {
                                    calendarViewModel.triggerImmediateFestivalAlertCheck()
                                }
                            },
                            onSignInWithGoogle = ::triggerOptionalGoogleSignIn,
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = onAuthStateUpdated
                                )
                            },
                            onSyncCloudNow = calendarViewModel::syncCloudEventsAndRemindersNow,
                            appAutoSyncState = appAutoSyncState,
                            onToggleAppAutoUpdate = calendarViewModel::toggleAppAutoUpdate,
                            onToggleAppAutoRefresh = calendarViewModel::toggleAppAutoRefresh,
                            onToggleAppAutoSync = calendarViewModel::toggleAppAutoSync,
                            onSyncFullAppNow = calendarViewModel::syncAndRefreshFullAppNow,
                            ultraHd4kEnabled = ultraHd4kEnabled,
                            onToggleUltraHd4kMode = calendarViewModel::toggleUltraHd4kMode,
                            dailyPanchangNotificationsEnabled = dailyPanchangNotificationsEnabled,
                            dailyPanchangNotificationHour = dailyPanchangNotificationHour,
                            isSendingDailyPanchangNotification = isSendingDailyPanchangNotification,
                            onToggleDailyPanchangNotifications = { enabled ->
                                if (enabled) {
                                    runWithNotificationPermission {
                                        calendarViewModel.updateDailyPanchangNotificationSettings(enabled = true)
                                    }
                                } else {
                                    calendarViewModel.updateDailyPanchangNotificationSettings(enabled = false)
                                }
                            },
                            onSelectDailyPanchangNotificationHour = { hour ->
                                calendarViewModel.updateDailyPanchangNotificationSettings(hourOfDay = hour)
                            },
                            onTriggerDailyPanchangNotificationNow = {
                                runWithNotificationPermission {
                                    calendarViewModel.triggerImmediateDailyPanchangNotification()
                                }
                            },
                            displayedYear = displayedYear,
                            allStateHolidays = allStateHolidaysForYear,
                            hiddenHolidaysCount = hiddenHolidaysCount,
                            stateHolidayFetchState = stateHolidayFetchState,
                            holidayVisibilityPrefs = holidayVisibilityPrefs,
                            onFetchStateHolidaysNow = { calendarViewModel.fetchStateHolidaysNow(force = true) },
                            onToggleReligionVisibility = calendarViewModel::toggleHolidayReligionVisibility,
                            onTogglePanIndiaHolidays = calendarViewModel::togglePanIndiaHolidays,
                            onToggleRegionalStateHolidays = calendarViewModel::toggleRegionalStateHolidays,
                            onToggleGazettedOnlyHolidays = calendarViewModel::toggleGazettedOnlyHolidays,
                            onSetIndividualHolidayVisible = calendarViewModel::setIndividualHolidayVisible,
                            onTogglePinHoliday = calendarViewModel::togglePinHoliday,
                            onApplyVisibilityPreset = calendarViewModel::applyHolidayVisibilityPreset,
                            onRestoreAllHiddenHolidays = calendarViewModel::restoreAllHiddenHolidays,
                            onResetHolidayVisibilityPreferences = calendarViewModel::resetHolidayVisibilityPreferences
                        )
                    }
                    }
                }
            }

            if (useRail) {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = appTopBar,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        androidx.compose.foundation.layout.Column {
                            AdaptiveBannerAdSlot()
                            PersistentLanguageBottomBar(
                                activeLanguage = language,
                                onSelectLanguage = calendarViewModel::selectLanguage,
                                onOpenLanguageBottomSheet = { showOtherLanguagesDialog = true }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavigationRail {
                            PRIMARY_NAV_TABS.forEach { tab ->
                                val selected = activeTab == tab
                                val label = tabLabels[tab].orEmpty()
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (activeTab != tab) {
                                            if (themePrefs.hapticsEnabled) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            openPrimaryTab(tab)
                                            BharatAdsManager.onTabTransition(hostActivity)
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag(tab.testTagName)
                                )
                            }
                        }
                        contentSlot(Modifier.weight(1f).fillMaxSize())
                    }
                }
            } else {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = appTopBar,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        androidx.compose.foundation.layout.Column {
                            AdaptiveBannerAdSlot()
                            PersistentLanguageBottomBar(
                                activeLanguage = language,
                                onSelectLanguage = calendarViewModel::selectLanguage,
                                onOpenLanguageBottomSheet = { showOtherLanguagesDialog = true }
                            )
                            androidx.compose.material3.HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                            )
                            NavigationBar(
                                tonalElevation = 3.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                PRIMARY_NAV_TABS.forEach { tab ->
                                    val selected = activeTab == tab
                                    val label = tabLabels[tab].orEmpty()
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (activeTab != tab) {
                                                if (themePrefs.hapticsEnabled) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                openPrimaryTab(tab)
                                                BharatAdsManager.onTabTransition(hostActivity)
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        modifier = Modifier.testTag(tab.testTagName)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    contentSlot(Modifier.fillMaxSize().padding(innerPadding))
                }
            }
            }
        }

        if (showOtherLanguagesDialog) {
            AllLanguagesPickerDialog(
                activeLanguage = language,
                useNativeNumerals = useNativeNumerals,
                onSelectLanguage = calendarViewModel::selectLanguage,
                onToggleNativeNumerals = calendarViewModel::toggleNativeNumerals,
                onDismiss = { showOtherLanguagesDialog = false },
                followSystemLanguage = followSystemLanguage,
                onToggleFollowSystemLanguage = calendarViewModel::toggleFollowSystemLanguage
            )
        }

        if (showAllLanguagesPanjikaDialog) {
            AllLanguagesPanjikaDialog(
                activeLanguage = language,
                selectedPanjikasByLanguage = selectedPanjikasByLanguage,
                onSelectPanjika = calendarViewModel::selectPanjikaForLanguage,
                onDismiss = { showAllLanguagesPanjikaDialog = false }
            )
        }
    }
}
