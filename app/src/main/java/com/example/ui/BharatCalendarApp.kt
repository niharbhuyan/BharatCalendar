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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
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

internal enum class AppTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTagName: String
) {
    CALENDAR(Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    FESTIVALS(Icons.Rounded.Celebration, Icons.Outlined.Celebration, "nav_festivals"),
    AI_PANDIT(Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai_pandit"),
    CARD_STUDIO(Icons.Rounded.Palette, Icons.Outlined.Palette, "nav_card_studio"),
    PANJIKA(Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_panjika"),
    CHOGHADIYA_HORA(Icons.Rounded.Schedule, Icons.Outlined.Schedule, "nav_choghadiya_hora"),
    KUNDLI_MATCHING(Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_kundli_matching"),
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
    deepLinkTab: String? = null,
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
            deepLinkTab = deepLinkTab,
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
    deepLinkTab: String?,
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
    val actionMessage by calendarViewModel.actionMessage.collectAsStateWithLifecycle()
    val isSyncingCloud by calendarViewModel.isSyncingCloud.collectAsStateWithLifecycle()
    val odiaAutoUpdateState by calendarViewModel.odiaAutoUpdateState.collectAsStateWithLifecycle()
    val appAutoSyncState by calendarViewModel.appAutoSyncState.collectAsStateWithLifecycle()
    val selectedPanjikasByLanguage by calendarViewModel.selectedPanjikasByLanguage.collectAsStateWithLifecycle()
    val activeRegionalAlmanac by calendarViewModel.activeRegionalAlmanac.collectAsStateWithLifecycle()
    val horoscopeAutoState by calendarViewModel.horoscopeAutoState.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(AppTab.CALENDAR) }
    var lastPrimaryTab by remember { mutableStateOf(AppTab.CALENDAR) }
    var showOdiaCalendars by remember { mutableStateOf(false) }
    var showTopLanguageMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    val openPrimaryTab: (AppTab) -> Unit = { tab ->
        if (tab != AppTab.SETTINGS && tab != AppTab.CHOGHADIYA_HORA && tab != AppTab.KUNDLI_MATCHING) {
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

    LaunchedEffect(deepLinkDateIso, deepLinkTab) {
        if (!deepLinkDateIso.isNullOrBlank() || !deepLinkTab.isNullOrBlank()) {
            if (!deepLinkDateIso.isNullOrBlank()) {
                calendarViewModel.selectDateIso(deepLinkDateIso)
            }
            activeTab = when (deepLinkTab) {
                FestivalNotificationHelper.TAB_PANJIKA -> AppTab.PANJIKA
                FestivalNotificationHelper.TAB_FESTIVALS -> AppTab.FESTIVALS
                FestivalNotificationHelper.TAB_CHOGHADIYA -> AppTab.CHOGHADIYA_HORA
                else -> AppTab.CALENDAR
            }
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

    val selectedState by calendarViewModel.selectedState.collectAsStateWithLifecycle()
    val userRashiIndex by calendarViewModel.userRashiIndex.collectAsStateWithLifecycle()
    val userNakshatraIndex by calendarViewModel.userNakshatraIndex.collectAsStateWithLifecycle()

    if (!hasSelectedLanguage) {
        LaunchLanguageScreen(
            initialLanguageCode = language.code,
            initialUseNativeNumerals = useNativeNumerals,
            initialState = selectedState,
            initialRashiIndex = userRashiIndex,
            initialNakshatraIndex = userNakshatraIndex,
            onRequestLocationDetect = { triggerLocationDetection(true) },
            onConfirmFullSetup = { code, nativeDigits, stateCode, rashiIdx, nakIdx ->
                calendarViewModel.completeLaunchLanguageSelection(
                    languageCode = code,
                    useNativeNumerals = nativeDigits,
                    stateCode = stateCode,
                    rashiIndex = rashiIdx,
                    nakshatraIndex = nakIdx
                )
            },
            onConfirmLanguage = { code, nativeDigits ->
                calendarViewModel.completeLaunchLanguageSelection(code, nativeDigits)
            }
        )
        return
    }

    // Back button from secondary tabs or Odia wall calendar sub-view returns cleanly
    if (activeTab == AppTab.FESTIVALS && showOdiaCalendars) {
        BackHandler {
            showOdiaCalendars = false
        }
    } else if (activeTab != AppTab.CALENDAR) {
        BackHandler {
            activeTab = if (
                activeTab == AppTab.SETTINGS ||
                activeTab == AppTab.CHOGHADIYA_HORA ||
                activeTab == AppTab.KUNDLI_MATCHING
            ) {
                lastPrimaryTab
            } else {
                AppTab.CALENDAR
            }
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

    val dynamicScriptTypography = remember(language.code) {
        com.example.ui.theme.typographyForLanguage(language.code)
    }
    val choghadiyaHoraTitle = remember(language.code) {
        when (language.code) {
            "hi" -> "चौघड़िया और होरा"
            "mr" -> "चौघडिया आणि होरा"
            "ta" -> "சௌகடியா & ஹோரா"
            "te" -> "చౌఘడియా & హోరా"
            "bn" -> "চৌঘড়িয়া ও হোরা"
            "gu" -> "ચોઘડિયા અને હોરા"
            "kn" -> "ಚೌಘಡಿಯಾ ಮತ್ತು ಹೋರಾ"
            "or" -> "ଚୌଘଡ଼ିଆ ଓ ହୋରା"
            "ml" -> "ചൗഘഡിയ & ഹോര"
            "pa" -> "ਚੌਘੜੀਆ ਅਤੇ ਹੋਰਾ"
            "as" -> "চৌঘড়িয়া আৰু হোৰা"
            "ur" -> "چوگھڑیا اور ہورا"
            else -> "Choghadiya & Hora"
        }
    }
    val kundliMatchingTitle = remember(language.code) {
        when (language.code) {
            "hi" -> "कुंडली मिलान"
            "mr" -> "कुंडली जुळणी"
            "ta" -> "ஜாதக பொருத்தம்"
            "te" -> "కుండలి పొంతన"
            "bn" -> "কুণ্ডলী মিলন"
            "gu" -> "કુંડળી મિલાન"
            "kn" -> "ಕುಂಡಲಿ ಹೊಂದಾಣಿಕೆ"
            "or" -> "କୁଣ୍ଡଳୀ ମିଳନ"
            "ml" -> "ജാതക പൊരുത്തം"
            "pa" -> "ਕੁੰਡਲੀ ਮਿਲਾਨ"
            "as" -> "কুণ্ডলী মিলন"
            "ur" -> "کنڈلی میلان"
            else -> "Kundli Matching"
        }
    }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        shapes = MaterialTheme.shapes,
        typography = dynamicScriptTypography
    ) {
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
            AppTab.CHOGHADIYA_HORA to choghadiyaHoraTitle,
            AppTab.KUNDLI_MATCHING to kundliMatchingTitle,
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
                        if (activeTab == AppTab.SETTINGS || activeTab == AppTab.CHOGHADIYA_HORA || activeTab == AppTab.KUNDLI_MATCHING) {
                            IconButton(
                                onClick = { activeTab = lastPrimaryTab },
                                modifier = Modifier.testTag(
                                    when (activeTab) {
                                        AppTab.CHOGHADIYA_HORA -> "choghadiya_hora_back_button"
                                        AppTab.KUNDLI_MATCHING -> "kundli_matching_back_button"
                                        else -> "settings_back_button"
                                    }
                                )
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
                                    text = when (activeTab) {
                                        AppTab.CHOGHADIYA_HORA -> choghadiyaHoraTitle
                                        AppTab.KUNDLI_MATCHING -> kundliMatchingTitle
                                        else -> localizedStrings.appTitle
                                    },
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
                        if (activeTab != AppTab.CHOGHADIYA_HORA) {
                            IconButton(
                                onClick = { activeTab = AppTab.CHOGHADIYA_HORA },
                                modifier = Modifier.testTag("app_bar_choghadiya_hora_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = "Choghadiya & Hora Planner",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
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
                                onOpenChoghadiyaHora = { activeTab = AppTab.CHOGHADIYA_HORA },
                                onOpenKundliMatching = { activeTab = AppTab.KUNDLI_MATCHING },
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
                        BharatTabContentHost(
                            currentTab = currentTab,
                            calendarViewModel = calendarViewModel,
                            aiViewModel = aiViewModel,
                            userEmail = userEmail,
                            userDisplayName = userDisplayName,
                            isSigningIn = isSigningIn,
                            signInError = signInError,
                            showOdiaCalendars = showOdiaCalendars,
                            onShowOdiaCalendarsChange = { showOdiaCalendars = it },
                            onOpenPrimaryTab = openPrimaryTab,
                            onOpenChoghadiyaHora = { activeTab = AppTab.CHOGHADIYA_HORA },
                            onOpenKundliMatching = { activeTab = AppTab.KUNDLI_MATCHING },
                            onOpenSettings = { activeTab = AppTab.SETTINGS },
                            onTriggerGoogleSignIn = ::triggerOptionalGoogleSignIn,
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = onAuthStateUpdated
                                )
                            },
                            onTriggerLocationDetect = { autoSuggest -> triggerLocationDetection(autoSuggest) },
                            onRunWithNotificationPermission = ::runWithNotificationPermission,
                            onOpenOtherLanguages = { showOtherLanguagesDialog = true },
                            onOpenAllLanguagesPanjikas = { showAllLanguagesPanjikaDialog = true }
                        )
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
}
