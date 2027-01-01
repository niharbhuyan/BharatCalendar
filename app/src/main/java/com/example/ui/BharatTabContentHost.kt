package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.CulturalWisdomTopic
import com.example.data.ai.FestivalLookupScope
import com.example.data.ai.GreetingCardFestival
import com.example.data.firebase.EventCategory
import com.example.data.holidays.PanchangEngine
import com.example.data.panchang.MuhuratCeremony
import com.example.viewmodel.AiQueryMode
import com.example.viewmodel.AiStudioViewModel
import com.example.viewmodel.CalendarDate
import com.example.viewmodel.CalendarViewModel
import java.util.Calendar

@Composable
internal fun BharatTabContentHost(
    currentTab: AppTab,
    calendarViewModel: CalendarViewModel,
    aiViewModel: AiStudioViewModel,
    userEmail: String?,
    userDisplayName: String?,
    isSigningIn: Boolean,
    signInError: String?,
    showOdiaCalendars: Boolean,
    onShowOdiaCalendarsChange: (Boolean) -> Unit,
    onOpenPrimaryTab: (AppTab) -> Unit,
    onOpenChoghadiyaHora: () -> Unit = {},
    onOpenKundliMatching: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onTriggerGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onTriggerLocationDetect: (Boolean) -> Unit,
    onRunWithNotificationPermission: (() -> Unit) -> Unit,
    onOpenOtherLanguages: () -> Unit,
    onOpenAllLanguagesPanjikas: () -> Unit
) {
    when (currentTab) {
        AppTab.CALENDAR -> CalendarTabRoute(
            calendarViewModel = calendarViewModel,
            aiViewModel = aiViewModel,
            isSigningIn = isSigningIn,
            onGoogleSignIn = onTriggerGoogleSignIn,
            onOpenSettings = onOpenSettings,
            onOpenPrimaryTab = onOpenPrimaryTab,
            onOpenChoghadiyaHora = onOpenChoghadiyaHora,
            onOpenKundliMatching = onOpenKundliMatching,
            onShowOdiaCalendarsChange = onShowOdiaCalendarsChange,
            onTriggerLocationDetect = onTriggerLocationDetect,
            onRunWithNotificationPermission = onRunWithNotificationPermission,
            onOpenOtherLanguages = onOpenOtherLanguages,
            onOpenAllLanguagesPanjikas = onOpenAllLanguagesPanjikas
        )

        AppTab.FESTIVALS -> FestivalsTabRoute(
            calendarViewModel = calendarViewModel,
            aiViewModel = aiViewModel,
            showOdiaCalendars = showOdiaCalendars,
            onShowOdiaCalendarsChange = onShowOdiaCalendarsChange,
            onOpenPrimaryTab = onOpenPrimaryTab,
            onTriggerLocationDetect = onTriggerLocationDetect,
            onRunWithNotificationPermission = onRunWithNotificationPermission,
            onOpenOtherLanguages = onOpenOtherLanguages,
            onOpenAllLanguagesPanjikas = onOpenAllLanguagesPanjikas
        )

        AppTab.AI_PANDIT -> AiPanditTabRoute(
            calendarViewModel = calendarViewModel,
            aiViewModel = aiViewModel,
            onOpenKundliMatching = onOpenKundliMatching
        )

        AppTab.CARD_STUDIO -> CardStudioTabRoute(
            calendarViewModel = calendarViewModel,
            aiViewModel = aiViewModel,
            onOpenOtherLanguages = onOpenOtherLanguages
        )

        AppTab.PANJIKA -> PanjikaTabRoute(
            calendarViewModel = calendarViewModel,
            aiViewModel = aiViewModel,
            onOpenPrimaryTab = onOpenPrimaryTab,
            onOpenChoghadiyaHora = onOpenChoghadiyaHora,
            onOpenKundliMatching = onOpenKundliMatching,
            onShowOdiaCalendarsChange = onShowOdiaCalendarsChange,
            onTriggerLocationDetect = onTriggerLocationDetect,
            onRunWithNotificationPermission = onRunWithNotificationPermission,
            onOpenOtherLanguages = onOpenOtherLanguages,
            onOpenAllLanguagesPanjikas = onOpenAllLanguagesPanjikas
        )

        AppTab.CHOGHADIYA_HORA -> ChoghadiyaHoraTabRoute(
            calendarViewModel = calendarViewModel,
            onTriggerLocationDetect = onTriggerLocationDetect,
            onRunWithNotificationPermission = onRunWithNotificationPermission
        )

        AppTab.KUNDLI_MATCHING -> KundliMatchingTabRoute(
            calendarViewModel = calendarViewModel,
            aiViewModel = aiViewModel,
            onOpenPrimaryTab = onOpenPrimaryTab
        )

        AppTab.SETTINGS -> SettingsTabRoute(
            calendarViewModel = calendarViewModel,
            userEmail = userEmail,
            userDisplayName = userDisplayName,
            isSigningIn = isSigningIn,
            signInError = signInError,
            onGoogleSignIn = onTriggerGoogleSignIn,
            onSignOut = onSignOut,
            onTriggerLocationDetect = onTriggerLocationDetect,
            onRunWithNotificationPermission = onRunWithNotificationPermission
        )
    }
}

@Composable
private fun CalendarTabRoute(
    calendarViewModel: CalendarViewModel,
    aiViewModel: AiStudioViewModel,
    isSigningIn: Boolean,
    onGoogleSignIn: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPrimaryTab: (AppTab) -> Unit,
    onOpenChoghadiyaHora: () -> Unit,
    onOpenKundliMatching: () -> Unit = {},
    onShowOdiaCalendarsChange: (Boolean) -> Unit,
    onTriggerLocationDetect: (Boolean) -> Unit,
    onRunWithNotificationPermission: (() -> Unit) -> Unit,
    onOpenOtherLanguages: () -> Unit,
    onOpenAllLanguagesPanjikas: () -> Unit
) {
    val language by calendarViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val useNativeNumerals by calendarViewModel.useNativeNumerals.collectAsStateWithLifecycle()
    val selectedState by calendarViewModel.selectedState.collectAsStateWithLifecycle()
    val displayedYear by calendarViewModel.displayedYear.collectAsStateWithLifecycle()
    val displayedMonth by calendarViewModel.displayedMonth.collectAsStateWithLifecycle()
    val selectedDate by calendarViewModel.selectedDate.collectAsStateWithLifecycle()
    val panchang by calendarViewModel.selectedDatePanchang.collectAsStateWithLifecycle()
    val currentDatePanchang by calendarViewModel.currentDatePanchang.collectAsStateWithLifecycle()
    val panchangUseLiveMoment by calendarViewModel.panchangUseLiveMoment.collectAsStateWithLifecycle()
    val monthHolidays by calendarViewModel.monthHolidays.collectAsStateWithLifecycle()
    val allStateHolidaysForYear by calendarViewModel.allStateHolidaysForYear.collectAsStateWithLifecycle()
    val hiddenHolidaysCount by calendarViewModel.hiddenHolidaysCount.collectAsStateWithLifecycle()
    val stateHolidayFetchState by calendarViewModel.stateHolidayFetchState.collectAsStateWithLifecycle()
    val selectedCommunity by calendarViewModel.selectedCommunity.collectAsStateWithLifecycle()
    val communityCalendarBundle by calendarViewModel.communityCalendarBundle.collectAsStateWithLifecycle()
    val holidayVisibilityPrefs by calendarViewModel.holidayVisibilityPrefs.collectAsStateWithLifecycle()
    val eventsState by calendarViewModel.eventsState.collectAsStateWithLifecycle()
    val isSyncingCloud by calendarViewModel.isSyncingCloud.collectAsStateWithLifecycle()
    val dailyPanchangNotificationsEnabled by calendarViewModel.dailyPanchangNotificationsEnabled.collectAsStateWithLifecycle()
    val dailyPanchangNotificationHour by calendarViewModel.dailyPanchangNotificationHour.collectAsStateWithLifecycle()
    val isSendingDailyPanchangNotification by calendarViewModel.isSendingDailyPanchangNotification.collectAsStateWithLifecycle()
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
    val vratTrackerPrefs by calendarViewModel.vratTrackerPrefs.collectAsStateWithLifecycle()
    val vratScheduleWindows by calendarViewModel.vratScheduleWindows.collectAsStateWithLifecycle()
    val familyCircles by calendarViewModel.familyCircles.collectAsStateWithLifecycle()
    val selectedFamilyCircle by calendarViewModel.selectedFamilyCircle.collectAsStateWithLifecycle()
    val familyCircleEvents by calendarViewModel.familyCircleEvents.collectAsStateWithLifecycle()
    val isFamilyCircleBusy by calendarViewModel.isFamilyCircleBusy.collectAsStateWithLifecycle()
    val enabledAuspiciousPushWindows by calendarViewModel.enabledAuspiciousPushWindows.collectAsStateWithLifecycle()
    val auspiciousPushLeadMinutes by calendarViewModel.auspiciousPushLeadMinutes.collectAsStateWithLifecycle()
    val scheduledAuspiciousPushQueue by calendarViewModel.scheduledAuspiciousPushQueue.collectAsStateWithLifecycle()
    val isTestingAuspiciousPush by calendarViewModel.isTestingAuspiciousPush.collectAsStateWithLifecycle()
    val personalizedDayScore by calendarViewModel.personalizedDayScore.collectAsStateWithLifecycle()
    val smartFeaturesAutoState by calendarViewModel.smartFeaturesAutoState.collectAsStateWithLifecycle()
    val panchakBhadraReport by calendarViewModel.panchakBhadraReport.collectAsStateWithLifecycle()
    val panchakBhadraAlertsEnabled by calendarViewModel.panchakBhadraAlertsEnabled.collectAsStateWithLifecycle()
    val pitruScheduleYear by calendarViewModel.pitruScheduleYear.collectAsStateWithLifecycle()
    val pitruPakshaSchedule by calendarViewModel.pitruPakshaSchedule.collectAsStateWithLifecycle()
    val checkedTarpanStepIds by calendarViewModel.checkedTarpanStepIds.collectAsStateWithLifecycle()
    val festivalPlanProjects by calendarViewModel.festivalPlanProjects.collectAsStateWithLifecycle()
    val dailyQuizSet by calendarViewModel.dailyQuizSet.collectAsStateWithLifecycle()
    val quizProgress by calendarViewModel.quizProgress.collectAsStateWithLifecycle()
    val abhijitPushEnabled = com.example.notifications.AuspiciousPushWindow.ABHIJIT_MUHURAT in enabledAuspiciousPushWindows

    CalendarScreen(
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
        onGoogleSignIn = onGoogleSignIn,
        onSyncCloudNow = calendarViewModel::syncCloudEventsAndRemindersNow,
        onSelectDate = calendarViewModel::selectDate,
        onPreviousMonth = calendarViewModel::previousMonth,
        onNextMonth = calendarViewModel::nextMonth,
        onJumpToToday = calendarViewModel::jumpToToday,
        onOpenSettings = onOpenSettings,
        onRequestLocationDetect = { onTriggerLocationDetect(false) },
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
            onOpenPrimaryTab(AppTab.AI_PANDIT)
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
            onOpenPrimaryTab(AppTab.AI_PANDIT)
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
            onOpenPrimaryTab(AppTab.CARD_STUDIO)
            aiViewModel.selectFestivalForCard(festival, language)
        },
        onOpenOdiaCalendars = {
            onShowOdiaCalendarsChange(true)
            onOpenPrimaryTab(AppTab.FESTIVALS)
        },
        onOpenRegionalPanjika = {
            onShowOdiaCalendarsChange(false)
            onOpenPrimaryTab(AppTab.PANJIKA)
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
        onOpenOtherLanguages = onOpenOtherLanguages,
        onSelectPanjika = calendarViewModel::selectPanjikaForLanguage,
        onOpenAllLanguagesPanjikas = onOpenAllLanguagesPanjikas,
        dailyPanchangNotificationsEnabled = dailyPanchangNotificationsEnabled,
        dailyPanchangNotificationHour = dailyPanchangNotificationHour,
        isSendingDailyPanchangNotification = isSendingDailyPanchangNotification,
        onToggleDailyPanchangNotifications = { enabled ->
            if (enabled) {
                onRunWithNotificationPermission {
                    calendarViewModel.updateDailyPanchangNotificationSettings(enabled = true)
                }
            } else {
                calendarViewModel.updateDailyPanchangNotificationSettings(enabled = false)
            }
        },
        onTriggerDailyPanchangNotificationNow = {
            onRunWithNotificationPermission {
                calendarViewModel.triggerImmediateDailyPanchangNotification()
            }
        },
        abhijitPushEnabled = abhijitPushEnabled,
        auspiciousPushLeadMinutes = auspiciousPushLeadMinutes,
        isSendingAbhijitPush = isTestingAuspiciousPush,
        onToggleAbhijitPush = { enable ->
            if (enable) {
                onRunWithNotificationPermission {
                    if (!abhijitPushEnabled) {
                        calendarViewModel.toggleAuspiciousPushWindow(
                            com.example.notifications.AuspiciousPushWindow.ABHIJIT_MUHURAT
                        )
                    }
                }
            } else if (abhijitPushEnabled) {
                calendarViewModel.toggleAuspiciousPushWindow(
                    com.example.notifications.AuspiciousPushWindow.ABHIJIT_MUHURAT
                )
            }
        },
        onTriggerAbhijitPushNow = {
            onRunWithNotificationPermission {
                calendarViewModel.triggerImmediateAuspiciousTimingPush(
                    com.example.notifications.AuspiciousPushWindow.ABHIJIT_MUHURAT
                )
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
        onResetMuhuratStartDateToday = { calendarViewModel.setMuhuratStartDate(CalendarDate.today()) },
        onSelectMuhuratScanDays = calendarViewModel::setMuhuratScanDays,
        onSelectMuhuratTimePreference = calendarViewModel::setMuhuratTimePreference,
        onToggleMuhuratPersonalMatch = calendarViewModel::toggleMuhuratPersonalMatch,
        selectedCommunity = selectedCommunity,
        communityAuspiciousDates = communityCalendarBundle.auspiciousDates,
        onSaveCommunityAuspiciousReminder = calendarViewModel::saveCommunityAuspiciousReminder,
        vratWindows = vratScheduleWindows,
        vratTrackerPrefs = vratTrackerPrefs,
        onToggleVratCompleted = calendarViewModel::toggleVratCompleted,
        onToggleVratRitualStep = calendarViewModel::toggleVratRitualStep,
        onToggleVratAutoSync = { enabled ->
            if (enabled) {
                onRunWithNotificationPermission {
                    calendarViewModel.toggleVratAutoSyncReminders(true)
                }
            } else {
                calendarViewModel.toggleVratAutoSyncReminders(false)
            }
        },
        onScheduleVratParanaReminder = calendarViewModel::scheduleVratParanaReminder,
        familyCircles = familyCircles,
        selectedFamilyCircle = selectedFamilyCircle,
        familyCircleEvents = familyCircleEvents,
        isFamilyCircleBusy = isFamilyCircleBusy,
        onSelectFamilyCircle = calendarViewModel::selectFamilyCircle,
        onCreateFamilyCircle = calendarViewModel::createFamilyCircle,
        onJoinFamilyCircleByCode = calendarViewModel::joinFamilyCircleByCode,
        onAddFamilySharedEvent = calendarViewModel::addFamilySharedEvent,
        onToggleFamilyEventCompleted = calendarViewModel::toggleFamilySharedEventCompleted,
        onDeleteFamilySharedEvent = calendarViewModel::deleteFamilySharedEvent,
        onLeaveOrDeleteFamilyCircle = calendarViewModel::leaveOrDeleteFamilyCircle,
        onSyncFamilyEventToReminders = calendarViewModel::syncFamilyEventToPersonalReminder,
        personalizedDayScore = personalizedDayScore,
        smartFeaturesAutoState = smartFeaturesAutoState,
        panchakBhadraReport = panchakBhadraReport,
        panchakBhadraAlertsEnabled = panchakBhadraAlertsEnabled,
        onTogglePanchakBhadraAlerts = { enabled ->
            if (enabled) {
                onRunWithNotificationPermission {
                    calendarViewModel.togglePanchakBhadraAlerts(true)
                }
            } else {
                calendarViewModel.togglePanchakBhadraAlerts(false)
            }
        },
        pitruScheduleYear = pitruScheduleYear,
        pitruPakshaSchedule = pitruPakshaSchedule,
        checkedTarpanStepIds = checkedTarpanStepIds,
        onSelectPitruScheduleYear = calendarViewModel::selectPitruScheduleYear,
        onToggleTarpanStep = calendarViewModel::toggleTarpanStepChecked,
        festivalPlanProjects = festivalPlanProjects,
        onCreateFestivalPlan = calendarViewModel::createOrUpdateFestivalPlan,
        onAddFestivalBudgetItem = calendarViewModel::addFestivalBudgetItem,
        onToggleFestivalBudgetItem = calendarViewModel::toggleFestivalBudgetItemPurchased,
        onDeleteFestivalBudgetItem = calendarViewModel::deleteFestivalBudgetItem,
        onAddFestivalGuest = calendarViewModel::addFestivalGuestRsvp,
        onCycleFestivalGuestStatus = calendarViewModel::cycleFestivalGuestRsvpStatus,
        onDeleteFestivalGuest = calendarViewModel::deleteFestivalGuestRsvp,
        dailyQuizSet = dailyQuizSet,
        quizProgress = quizProgress,
        onSubmitQuizAnswer = calendarViewModel::submitDailyQuizAnswer,
        onOpenChoghadiyaHora = onOpenChoghadiyaHora,
        onOpenKundliMatching = onOpenKundliMatching
    )
}

@Composable
private fun FestivalsTabRoute(
    calendarViewModel: CalendarViewModel,
    aiViewModel: AiStudioViewModel,
    showOdiaCalendars: Boolean,
    onShowOdiaCalendarsChange: (Boolean) -> Unit,
    onOpenPrimaryTab: (AppTab) -> Unit,
    onTriggerLocationDetect: (Boolean) -> Unit,
    onRunWithNotificationPermission: (() -> Unit) -> Unit,
    onOpenOtherLanguages: () -> Unit,
    onOpenAllLanguagesPanjikas: () -> Unit
) {
    val language by calendarViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val useNativeNumerals by calendarViewModel.useNativeNumerals.collectAsStateWithLifecycle()
    val displayedYear by calendarViewModel.displayedYear.collectAsStateWithLifecycle()
    val selectedState by calendarViewModel.selectedState.collectAsStateWithLifecycle()
    val selectedDate by calendarViewModel.selectedDate.collectAsStateWithLifecycle()
    val panchang by calendarViewModel.selectedDatePanchang.collectAsStateWithLifecycle()
    val significanceFilter by calendarViewModel.holidaySignificanceFilter.collectAsStateWithLifecycle()
    val holidaySearchQuery by calendarViewModel.holidaySearchQuery.collectAsStateWithLifecycle()
    val filteredYearHolidays by calendarViewModel.filteredYearHolidays.collectAsStateWithLifecycle()
    val allStateHolidaysForYear by calendarViewModel.allStateHolidaysForYear.collectAsStateWithLifecycle()
    val hiddenHolidaysCount by calendarViewModel.hiddenHolidaysCount.collectAsStateWithLifecycle()
    val stateHolidayFetchState by calendarViewModel.stateHolidayFetchState.collectAsStateWithLifecycle()
    val holidayVisibilityPrefs by calendarViewModel.holidayVisibilityPrefs.collectAsStateWithLifecycle()
    val locationUiState by calendarViewModel.locationUiState.collectAsStateWithLifecycle()
    val nextUpcomingFestival by calendarViewModel.nextUpcomingFestival.collectAsStateWithLifecycle()
    val odiaAutoUpdateState by calendarViewModel.odiaAutoUpdateState.collectAsStateWithLifecycle()
    val odiaEditionFilter by calendarViewModel.odiaEditionFilter.collectAsStateWithLifecycle()
    val odiaCategoryFilter by calendarViewModel.odiaCategoryFilter.collectAsStateWithLifecycle()
    val odiaSearchQuery by calendarViewModel.odiaSearchQuery.collectAsStateWithLifecycle()
    val filteredOdiaFestivals by calendarViewModel.filteredOdiaFestivals.collectAsStateWithLifecycle()
    val selectedDateOdiaMetadata by calendarViewModel.selectedDateOdiaMetadata.collectAsStateWithLifecycle()
    val selectedEditionPanchang by calendarViewModel.selectedEditionPanchang.collectAsStateWithLifecycle()
    val activeRegionalPanjikaProfile by calendarViewModel.activeRegionalPanjikaProfile.collectAsStateWithLifecycle()
    val activeRegionalAlmanac by calendarViewModel.activeRegionalAlmanac.collectAsStateWithLifecycle()
    val appAutoSyncState by calendarViewModel.appAutoSyncState.collectAsStateWithLifecycle()
    val checkedSamagriIds by calendarViewModel.checkedSamagriIds.collectAsStateWithLifecycle()
    val selectedCommunity by calendarViewModel.selectedCommunity.collectAsStateWithLifecycle()
    val communityCalendarBundle by calendarViewModel.communityCalendarBundle.collectAsStateWithLifecycle()
    val communityCalendarFetchState by calendarViewModel.communityCalendarFetchState.collectAsStateWithLifecycle()
    val yatraGuides by calendarViewModel.yatraGuides.collectAsStateWithLifecycle()
    val yatraRegionFilter by calendarViewModel.yatraRegionFilter.collectAsStateWithLifecycle()
    val yatraSearchQuery by calendarViewModel.yatraSearchQuery.collectAsStateWithLifecycle()
    val yatraCheckedPackingIds by calendarViewModel.yatraCheckedPackingIds.collectAsStateWithLifecycle()
    val groundedFestivalState by aiViewModel.groundedFestivalState.collectAsStateWithLifecycle()
    val groundedLookupState by aiViewModel.groundedLookupState.collectAsStateWithLifecycle()
    val resolvedLunarAnniversaries by calendarViewModel.resolvedLunarAnniversaries.collectAsStateWithLifecycle()
    val eventsState by calendarViewModel.eventsState.collectAsStateWithLifecycle()
    val personalEvents = (eventsState as? com.example.viewmodel.FirestoreUiState.Success)?.data.orEmpty()
    val notificationsEnabled by calendarViewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val notificationLeadDays by calendarViewModel.notificationLeadDays.collectAsStateWithLifecycle()
    val notificationHour by calendarViewModel.notificationHour.collectAsStateWithLifecycle()
    val notificationMinute by calendarViewModel.notificationMinute.collectAsStateWithLifecycle()
    val regionalOnlyAlerts by calendarViewModel.regionalOnlyAlerts.collectAsStateWithLifecycle()
    val notificationReligions by calendarViewModel.notificationReligions.collectAsStateWithLifecycle()
    val notificationSignificances by calendarViewModel.notificationSignificances.collectAsStateWithLifecycle()
    val mutedHolidayAlertKeys by calendarViewModel.mutedHolidayAlertKeys.collectAsStateWithLifecycle()
    val isCheckingAlerts by calendarViewModel.isCheckingAlerts.collectAsStateWithLifecycle()

    FestivalsScreen(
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
        onShowOdiaCalendarsChange = onShowOdiaCalendarsChange,
        onYearChange = calendarViewModel::setDisplayedYear,
        onStateChange = calendarViewModel::selectState,
        onSignificanceChange = calendarViewModel::setHolidaySignificanceFilter,
        onSearchQueryChange = calendarViewModel::setHolidaySearchQuery,
        onRequestLocationDetect = { onTriggerLocationDetect(false) },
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
            onOpenPrimaryTab(AppTab.CALENDAR)
        },
        onVerifyHolidayLive = { prompt ->
            onOpenPrimaryTab(AppTab.AI_PANDIT)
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
            onOpenPrimaryTab(AppTab.AI_PANDIT)
            aiViewModel.submitQuery(
                query = prompt,
                mode = AiQueryMode.CULTURAL_WISDOM,
                languageEnglishName = language.englishName,
                languageNativeName = language.nativeName,
                stateName = selectedState.displayName,
                panchangContext = panchangSummary,
                topicOverride = CulturalWisdomTopic.FESTIVALS
            )
        },
        onGenerateHolidayCard = { festival ->
            onOpenPrimaryTab(AppTab.CARD_STUDIO)
            aiViewModel.selectFestivalForCard(festival, language)
        },
        regionalProfile = activeRegionalPanjikaProfile,
        activeAlmanac = activeRegionalAlmanac,
        appAutoSyncState = appAutoSyncState,
        onSyncDailyPanjikaNow = { calendarViewModel.syncDailyPanjikaNow(force = true) },
        onSearchLanguagePanjikaLive = calendarViewModel::searchActiveLanguagePanjikaLive,
        onJumpToDateIso = { dateIso ->
            calendarViewModel.selectDateIso(dateIso)
            onOpenPrimaryTab(AppTab.CALENDAR)
        },
        onSelectPanjika = calendarViewModel::selectPanjikaForLanguage,
        onOpenAllLanguagesPanjikas = onOpenAllLanguagesPanjikas,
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
            val now = Calendar.getInstance()
            val todayIso = "%04d-%02d-%02d".format(
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH) + 1,
                now.get(Calendar.DAY_OF_MONTH)
            )
            val religionHint = if (
                scope != FestivalLookupScope.MULTI_FAITH &&
                scope != FestivalLookupScope.PAN_INDIA_COMPARE &&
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
            val now = Calendar.getInstance()
            val todayIso = "%04d-%02d-%02d".format(
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH) + 1,
                now.get(Calendar.DAY_OF_MONTH)
            )
            val religionHint = if (
                scope != FestivalLookupScope.MULTI_FAITH &&
                scope != FestivalLookupScope.PAN_INDIA_COMPARE &&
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
            val cardFestival = GreetingCardFestival.fromGroundedHoliday(
                holiday = groundedHoliday,
                languageCode = language.code
            )
            onOpenPrimaryTab(AppTab.CARD_STUDIO)
            aiViewModel.selectFestivalForCard(cardFestival, language)
        },
        onDismissGroundedLookup = aiViewModel::dismissGroundedLookup,
        onOpenLanguageSwitcher = onOpenOtherLanguages,
        selectedCommunity = selectedCommunity,
        communityBundle = communityCalendarBundle,
        communityFetchState = communityCalendarFetchState,
        onSelectCommunity = calendarViewModel::selectCommunity,
        onFetchCommunityNow = { calendarViewModel.fetchCommunityCalendarNow(force = true) },
        onSaveCommunityAuspiciousReminder = calendarViewModel::saveCommunityAuspiciousReminder,
        yatraGuides = yatraGuides,
        selectedYatraRegion = yatraRegionFilter,
        yatraSearchQuery = yatraSearchQuery,
        checkedYatraPackingIds = yatraCheckedPackingIds,
        onSelectYatraRegion = calendarViewModel::selectYatraRegion,
        onYatraSearchQueryChange = calendarViewModel::setYatraSearchQuery,
        onToggleYatraPackingItem = calendarViewModel::toggleYatraPackingItem,
        onSaveYatraReminder = calendarViewModel::saveYatraReminder,
        onSelectLanguage = calendarViewModel::selectLanguage,
        onToggleNativeNumerals = calendarViewModel::toggleNativeNumerals,
        onSaveDatabaseReminder = { title, notes, dateIso ->
            calendarViewModel.addOrUpdateEvent(
                existingEventId = null,
                title = title,
                notes = notes,
                dateIso = dateIso,
                timeLabel = "07:00 AM",
                category = com.example.data.firebase.EventCategory.FESTIVAL,
                reminderEnabled = true,
                reminderLeadDays = 1
            )
        },
        lunarAnniversaries = resolvedLunarAnniversaries,
        personalEvents = personalEvents,
        notificationsEnabled = notificationsEnabled,
        notificationLeadDays = notificationLeadDays,
        notificationHour = notificationHour,
        notificationMinute = notificationMinute,
        regionalOnlyAlerts = regionalOnlyAlerts,
        notificationReligions = notificationReligions,
        notificationSignificances = notificationSignificances,
        mutedHolidayAlertKeys = mutedHolidayAlertKeys,
        isCheckingAlerts = isCheckingAlerts,
        nextUpcomingFestival = nextUpcomingFestival,
        onToggleNotifications = { enabled ->
            if (enabled) {
                onRunWithNotificationPermission {
                    calendarViewModel.updateNotificationSettings(enabled = true)
                }
            } else {
                calendarViewModel.updateNotificationSettings(enabled = false)
            }
        },
        onSelectNotificationLeadDays = { days ->
            calendarViewModel.updateNotificationSettings(leadDays = days)
        },
        onSelectNotificationTime = calendarViewModel::setNotificationTime,
        onToggleRegionalOnlyAlerts = { regionalOnly ->
            calendarViewModel.updateNotificationSettings(regionalOnly = regionalOnly)
        },
        onToggleNotificationReligion = calendarViewModel::toggleNotificationReligion,
        onSetNotificationReligions = calendarViewModel::setNotificationReligions,
        onToggleNotificationSignificance = calendarViewModel::toggleNotificationSignificance,
        onSetNotificationSignificances = calendarViewModel::setNotificationSignificances,
        onToggleMutedHolidayAlert = calendarViewModel::toggleMutedHolidayAlert,
        onUnmuteAllHolidayAlerts = calendarViewModel::unmuteAllHolidayAlerts,
        onCheckAlertsNow = {
            onRunWithNotificationPermission {
                calendarViewModel.triggerImmediateFestivalAlertCheck()
            }
        }
    )
}

@Composable
private fun AiPanditTabRoute(
    calendarViewModel: CalendarViewModel,
    aiViewModel: AiStudioViewModel,
    onOpenKundliMatching: () -> Unit = {}
) {
    val language by calendarViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedState by calendarViewModel.selectedState.collectAsStateWithLifecycle()
    val panchang by calendarViewModel.selectedDatePanchang.collectAsStateWithLifecycle()
    val activeRegionalAlmanac by calendarViewModel.activeRegionalAlmanac.collectAsStateWithLifecycle()
    val aiMode by aiViewModel.queryMode.collectAsStateWithLifecycle()
    val wisdomTopic by aiViewModel.wisdomTopic.collectAsStateWithLifecycle()
    val aiQueryInput by aiViewModel.queryInput.collectAsStateWithLifecycle()
    val aiTextState by aiViewModel.aiTextState.collectAsStateWithLifecycle()
    val wisdomHistory by aiViewModel.wisdomHistory.collectAsStateWithLifecycle()
    val culturalQaDomain by aiViewModel.culturalQaDomain.collectAsStateWithLifecycle()
    val culturalQaInput by aiViewModel.culturalQaInput.collectAsStateWithLifecycle()
    val culturalQaState by aiViewModel.culturalQaState.collectAsStateWithLifecycle()
    val culturalQaThread by aiViewModel.culturalQaThread.collectAsStateWithLifecycle()
    val kundaliDailyCompatibility by calendarViewModel.kundaliDailyCompatibility.collectAsStateWithLifecycle()
    val kundliPartner1 by aiViewModel.kundliPartner1.collectAsStateWithLifecycle()
    val kundliPartner2 by aiViewModel.kundliPartner2.collectAsStateWithLifecycle()
    val kundliRelationType by aiViewModel.kundliRelationType.collectAsStateWithLifecycle()
    val kundliFocusQuestion by aiViewModel.kundliFocusQuestion.collectAsStateWithLifecycle()
    val kundliAiState by aiViewModel.kundliAiState.collectAsStateWithLifecycle()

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
        onClearCulturalQaThread = aiViewModel::clearCulturalQaThread,
        userRashi = kundaliDailyCompatibility.userRashi,
        userNakshatraIndex = kundaliDailyCompatibility.userNakshatraIndex,
        kundliPartner1 = kundliPartner1,
        kundliPartner2 = kundliPartner2,
        kundliRelationType = kundliRelationType,
        kundliFocusQuestion = kundliFocusQuestion,
        kundliAiState = kundliAiState,
        onUpdateKundliPartner1 = aiViewModel::updateKundliPartner1,
        onUpdateKundliPartner2 = aiViewModel::updateKundliPartner2,
        onSwapKundliPartners = aiViewModel::swapKundliPartners,
        onSelectKundliRelationType = aiViewModel::selectKundliRelationType,
        onKundliFocusQuestionChange = aiViewModel::setKundliFocusQuestion,
        onUseMyChartForKundliPartner1 = {
            aiViewModel.applyUserChartToKundliPartner1(
                rashi = kundaliDailyCompatibility.userRashi,
                nakshatraIndex = kundaliDailyCompatibility.userNakshatraIndex
            )
        },
        onAnalyzeKundliWithGemini = { matchResult ->
            aiViewModel.analyzeKundliCompatibility(
                matchResult = matchResult,
                language = language,
                state = selectedState
            )
        },
        onOpenKundliCalculator = onOpenKundliMatching
    )
}

@Composable
private fun CardStudioTabRoute(
    calendarViewModel: CalendarViewModel,
    aiViewModel: AiStudioViewModel,
    onOpenOtherLanguages: () -> Unit
) {
    val language by calendarViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedState by calendarViewModel.selectedState.collectAsStateWithLifecycle()
    val selectedDatePanchang by calendarViewModel.selectedDatePanchang.collectAsStateWithLifecycle()
    val monthHolidays by calendarViewModel.monthHolidays.collectAsStateWithLifecycle()
    val filteredYearHolidays by calendarViewModel.filteredYearHolidays.collectAsStateWithLifecycle()
    val filteredOdiaFestivals by calendarViewModel.filteredOdiaFestivals.collectAsStateWithLifecycle()
    val allCalendarFestivals = remember(filteredYearHolidays, filteredOdiaFestivals, monthHolidays) {
        val base = (monthHolidays + filteredYearHolidays).map { GreetingCardFestival.fromHoliday(it) }
        val odia = filteredOdiaFestivals.map { GreetingCardFestival.fromOdiaFestival(it) }
        (base + odia).distinctBy { "${it.id}_${it.dateIso}" }
    }
    val selectedCardFestival by aiViewModel.selectedCardFestival.collectAsStateWithLifecycle()
    val greetingTitleText by aiViewModel.greetingTitleText.collectAsStateWithLifecycle()
    val greetingMessageText by aiViewModel.greetingMessageText.collectAsStateWithLifecycle()
    val recipientName by aiViewModel.recipientName.collectAsStateWithLifecycle()
    val senderName by aiViewModel.senderName.collectAsStateWithLifecycle()
    val artStyle by aiViewModel.artStyle.collectAsStateWithLifecycle()
    val cardOverlayTheme by aiViewModel.cardOverlayTheme.collectAsStateWithLifecycle()
    val instantTemplate by aiViewModel.instantTemplate.collectAsStateWithLifecycle()
    val includePanchangStamp by aiViewModel.includePanchangStamp.collectAsStateWithLifecycle()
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

    val panchangBadgeLine = remember(selectedCardFestival?.dateIso, selectedDatePanchang, language.code, selectedState) {
        val festIso = selectedCardFestival?.dateIso
        val info = if (!festIso.isNullOrBlank()) {
            val parts = festIso.split("-")
            val y = parts.getOrNull(0)?.toIntOrNull()
            val m = parts.getOrNull(1)?.toIntOrNull()
            val d = parts.getOrNull(2)?.toIntOrNull()
            if (y != null && m != null && d != null) {
                PanchangEngine.computeForDate(y, m, d, language, selectedState)
            } else {
                selectedDatePanchang
            }
        } else {
            selectedDatePanchang
        }
        "${info.tithiName} (${info.pakshaName}) · ${info.nakshatraName} · Abhijit ${info.abhijitMuhurat}"
    }

    CardStudioScreen(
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
        onSelectFestival = { fest -> aiViewModel.selectFestivalForCard(fest, language) },
        onSyncLanguageDefault = { defaultFest -> aiViewModel.syncCardLanguage(language, defaultFest) },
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
        onOpenAllLanguages = onOpenOtherLanguages,
        instantTemplate = instantTemplate,
        includePanchangStamp = includePanchangStamp,
        panchangBadgeLine = panchangBadgeLine,
        onInstantTemplateChange = aiViewModel::setInstantTemplate,
        onIncludePanchangStampChange = aiViewModel::setIncludePanchangStamp,
        onResetToInstantTemplate = aiViewModel::resetToInstantTemplate
    )
}

@Composable
private fun PanjikaTabRoute(
    calendarViewModel: CalendarViewModel,
    aiViewModel: AiStudioViewModel,
    onOpenPrimaryTab: (AppTab) -> Unit,
    onOpenChoghadiyaHora: () -> Unit,
    onOpenKundliMatching: () -> Unit,
    onShowOdiaCalendarsChange: (Boolean) -> Unit,
    onTriggerLocationDetect: (Boolean) -> Unit,
    onRunWithNotificationPermission: (() -> Unit) -> Unit,
    onOpenOtherLanguages: () -> Unit,
    onOpenAllLanguagesPanjikas: () -> Unit
) {
    val language by calendarViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val useNativeNumerals by calendarViewModel.useNativeNumerals.collectAsStateWithLifecycle()
    val displayedYear by calendarViewModel.displayedYear.collectAsStateWithLifecycle()
    val panchang by calendarViewModel.selectedDatePanchang.collectAsStateWithLifecycle()
    val currentDatePanchang by calendarViewModel.currentDatePanchang.collectAsStateWithLifecycle()
    val selectedState by calendarViewModel.selectedState.collectAsStateWithLifecycle()
    val selectedDate by calendarViewModel.selectedDate.collectAsStateWithLifecycle()
    val panchangUseLiveMoment by calendarViewModel.panchangUseLiveMoment.collectAsStateWithLifecycle()
    val activeRegionalPanjikaProfile by calendarViewModel.activeRegionalPanjikaProfile.collectAsStateWithLifecycle()
    val activeRegionalAlmanac by calendarViewModel.activeRegionalAlmanac.collectAsStateWithLifecycle()
    val selectedPanjikasByLanguage by calendarViewModel.selectedPanjikasByLanguage.collectAsStateWithLifecycle()
    val appAutoSyncState by calendarViewModel.appAutoSyncState.collectAsStateWithLifecycle()
    val panjikaComparisonMode by calendarViewModel.panjikaComparisonMode.collectAsStateWithLifecycle()
    val panjikaComparisonReport by calendarViewModel.panjikaComparisonReport.collectAsStateWithLifecycle()
    val muhuratCalculatorConfig by calendarViewModel.muhuratCalculatorConfig.collectAsStateWithLifecycle()
    val calculatedShubhMuhurats by calendarViewModel.calculatedShubhMuhurats.collectAsStateWithLifecycle()
    val kundaliDailyCompatibility by calendarViewModel.kundaliDailyCompatibility.collectAsStateWithLifecycle()
    val eraConverterSnapshot by calendarViewModel.eraConverterSnapshot.collectAsStateWithLifecycle()
    val eraConverterSelectedEra by calendarViewModel.eraConverterSelectedEra.collectAsStateWithLifecycle()
    val todayDishaShool by calendarViewModel.todayDishaShool.collectAsStateWithLifecycle()
    val watchComplicationSnapshot by calendarViewModel.watchComplicationSnapshot.collectAsStateWithLifecycle()
    val watchBridgePrefs by calendarViewModel.watchBridgePrefs.collectAsStateWithLifecycle()
    val kundliPartner1 by aiViewModel.kundliPartner1.collectAsStateWithLifecycle()
    val kundliPartner2 by aiViewModel.kundliPartner2.collectAsStateWithLifecycle()
    val kundliRelationType by aiViewModel.kundliRelationType.collectAsStateWithLifecycle()
    val kundliFocusQuestion by aiViewModel.kundliFocusQuestion.collectAsStateWithLifecycle()
    val kundliAiState by aiViewModel.kundliAiState.collectAsStateWithLifecycle()
    val smartFeaturesAutoState by calendarViewModel.smartFeaturesAutoState.collectAsStateWithLifecycle()

    PanjikaScreen(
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
        onOpenAllLanguagesPanjikas = onOpenAllLanguagesPanjikas,
        onOpenOdiaCalendars = {
            onShowOdiaCalendarsChange(true)
            onOpenPrimaryTab(AppTab.FESTIVALS)
        },
        onJumpToDateIso = { dateIso ->
            calendarViewModel.selectDateIso(dateIso)
            onOpenPrimaryTab(AppTab.CALENDAR)
        },
        currentDatePanchang = currentDatePanchang,
        selectedState = selectedState,
        useLiveMomentMode = panchangUseLiveMoment,
        onToggleLiveMomentMode = calendarViewModel::togglePanchangLiveMomentMode,
        onRequestLocationDetect = { onTriggerLocationDetect(false) },
        onSelectLocationPreset = calendarViewModel::selectPanchangLocationPreset,
        onSetCustomLocation = calendarViewModel::setCustomPanchangLocation,
        muhuratConfig = muhuratCalculatorConfig,
        calculatedMuhurats = calculatedShubhMuhurats,
        userRashi = kundaliDailyCompatibility.userRashi,
        userNakshatraIndex = kundaliDailyCompatibility.userNakshatraIndex,
        onSelectMuhuratCeremony = calendarViewModel::selectMuhuratCeremony,
        onShiftMuhuratStartDateDays = calendarViewModel::shiftMuhuratStartDateDays,
        onResetMuhuratStartDateToday = { calendarViewModel.setMuhuratStartDate(CalendarDate.today()) },
        onSelectMuhuratScanDays = calendarViewModel::setMuhuratScanDays,
        onSelectMuhuratTimePreference = calendarViewModel::setMuhuratTimePreference,
        onToggleMuhuratPersonalMatch = calendarViewModel::toggleMuhuratPersonalMatch,
        onUpdateKundaliProfile = calendarViewModel::updateUserKundaliProfile,
        onSaveMuhuratReminder = { result ->
            val category = when (result.ceremony) {
                MuhuratCeremony.BUSINESS_LAUNCH -> EventCategory.WORK
                MuhuratCeremony.VIVAH, MuhuratCeremony.GRIHA_PRAVESH -> EventCategory.FAMILY
                else -> EventCategory.VRAT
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
            onOpenPrimaryTab(AppTab.AI_PANDIT)
            aiViewModel.submitQuery(
                query = prompt,
                mode = AiQueryMode.CULTURAL_WISDOM,
                languageEnglishName = language.englishName,
                languageNativeName = language.nativeName,
                stateName = selectedState.displayName,
                panchangContext = panchangSummary,
                topicOverride = CulturalWisdomTopic.PANCHANG
            )
        },
        selectedDate = selectedDate,
        onStepDateDays = { deltaDays ->
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, selectedDate.year)
                set(Calendar.MONTH, selectedDate.month - 1)
                set(Calendar.DAY_OF_MONTH, selectedDate.day)
                add(Calendar.DAY_OF_MONTH, deltaDays)
            }
            calendarViewModel.selectDate(
                CalendarDate(
                    year = cal.get(Calendar.YEAR),
                    month = cal.get(Calendar.MONTH) + 1,
                    day = cal.get(Calendar.DAY_OF_MONTH)
                )
            )
        },
        onJumpToToday = calendarViewModel::jumpToToday,
        onSelectLanguage = calendarViewModel::selectLanguage,
        onOpenAllLanguages = onOpenOtherLanguages,
        eraConverterSnapshot = eraConverterSnapshot,
        selectedConverterEra = eraConverterSelectedEra,
        onSelectConverterEra = calendarViewModel::selectConverterSourceEra,
        onConvertFromEra = calendarViewModel::convertEraDateToGregorian,
        onSaveEraReminder = calendarViewModel::saveEraReminder,
        todayDishaShool = todayDishaShool,
        watchSnapshot = watchComplicationSnapshot,
        watchPrefs = watchBridgePrefs,
        onToggleWatchAutoSync = { enabled ->
            if (enabled) {
                onRunWithNotificationPermission {
                    calendarViewModel.toggleWatchAutoSync(true)
                }
            } else {
                calendarViewModel.toggleWatchAutoSync(false)
            }
        },
        onToggleWatchChoghadiyaAlerts = calendarViewModel::toggleWatchChoghadiyaAlerts,
        onPushWatchSyncNow = {
            onRunWithNotificationPermission {
                calendarViewModel.pushWatchBridgeSyncNow(showToastMessage = true)
            }
        },
        kundliPartner1 = kundliPartner1,
        kundliPartner2 = kundliPartner2,
        kundliRelationType = kundliRelationType,
        kundliFocusQuestion = kundliFocusQuestion,
        kundliAiState = kundliAiState,
        onUpdateKundliPartner1 = aiViewModel::updateKundliPartner1,
        onUpdateKundliPartner2 = aiViewModel::updateKundliPartner2,
        onSwapKundliPartners = aiViewModel::swapKundliPartners,
        onSelectKundliRelationType = aiViewModel::selectKundliRelationType,
        onKundliFocusQuestionChange = aiViewModel::setKundliFocusQuestion,
        onUseMyChartForKundliPartner1 = {
            aiViewModel.applyUserChartToKundliPartner1(
                rashi = kundaliDailyCompatibility.userRashi,
                nakshatraIndex = kundaliDailyCompatibility.userNakshatraIndex
            )
        },
        onAnalyzeKundliWithGemini = { matchResult ->
            aiViewModel.analyzeKundliCompatibility(
                matchResult = matchResult,
                language = language,
                state = selectedState
            )
        },
        onOpenChoghadiyaHora = onOpenChoghadiyaHora,
        onOpenKundliMatching = onOpenKundliMatching,
        smartFeaturesAutoState = smartFeaturesAutoState
    )
}

@Composable
private fun ChoghadiyaHoraTabRoute(
    calendarViewModel: CalendarViewModel,
    onTriggerLocationDetect: (Boolean) -> Unit,
    onRunWithNotificationPermission: (() -> Unit) -> Unit
) {
    val selectedDate by calendarViewModel.selectedDate.collectAsStateWithLifecycle()
    val panchang by calendarViewModel.selectedDatePanchang.collectAsStateWithLifecycle()
    val language by calendarViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedState by calendarViewModel.selectedState.collectAsStateWithLifecycle()
    val personalizedDayScore by calendarViewModel.personalizedDayScore.collectAsStateWithLifecycle()

    ChoghadiyaHoraScreen(
        selectedDate = selectedDate,
        panchang = panchang,
        language = language,
        selectedState = selectedState,
        personalizedDayScore = personalizedDayScore,
        onStepDateDays = { deltaDays ->
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, selectedDate.year)
                set(Calendar.MONTH, selectedDate.month - 1)
                set(Calendar.DAY_OF_MONTH, selectedDate.day)
                add(Calendar.DAY_OF_MONTH, deltaDays)
            }
            calendarViewModel.selectDate(
                CalendarDate(
                    year = cal.get(Calendar.YEAR),
                    month = cal.get(Calendar.MONTH) + 1,
                    day = cal.get(Calendar.DAY_OF_MONTH)
                )
            )
        },
        onJumpToToday = calendarViewModel::jumpToToday,
        onRequestLocationDetect = { onTriggerLocationDetect(false) },
        onSelectLocationPreset = calendarViewModel::selectPanchangLocationPreset,
        onSetCustomLocation = calendarViewModel::setCustomPanchangLocation,
        onSavePlanReminder = { title, notes, dateIso, timeLabel ->
            onRunWithNotificationPermission {
                calendarViewModel.addOrUpdateEvent(
                    existingEventId = null,
                    title = title,
                    notes = notes,
                    dateIso = dateIso,
                    timeLabel = timeLabel,
                    category = EventCategory.VRAT,
                    reminderEnabled = true,
                    reminderLeadDays = 0
                )
            }
        }
    )
}

@Composable
private fun KundliMatchingTabRoute(
    calendarViewModel: CalendarViewModel,
    aiViewModel: AiStudioViewModel,
    onOpenPrimaryTab: (AppTab) -> Unit
) {
    val language by calendarViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedState by calendarViewModel.selectedState.collectAsStateWithLifecycle()
    val panchang by calendarViewModel.selectedDatePanchang.collectAsStateWithLifecycle()
    val kundaliDailyCompatibility by calendarViewModel.kundaliDailyCompatibility.collectAsStateWithLifecycle()
    val kundliPartner1 by aiViewModel.kundliPartner1.collectAsStateWithLifecycle()
    val kundliPartner2 by aiViewModel.kundliPartner2.collectAsStateWithLifecycle()
    val kundliRelationType by aiViewModel.kundliRelationType.collectAsStateWithLifecycle()
    val kundliFocusQuestion by aiViewModel.kundliFocusQuestion.collectAsStateWithLifecycle()
    val kundliAiState by aiViewModel.kundliAiState.collectAsStateWithLifecycle()
    val savedKundliMatches by calendarViewModel.savedKundliMatches.collectAsStateWithLifecycle()

    KundliMatchingScreen(
        partner1 = kundliPartner1,
        partner2 = kundliPartner2,
        relationType = kundliRelationType,
        focusQuestion = kundliFocusQuestion,
        aiUiState = kundliAiState,
        language = language,
        selectedState = selectedState,
        userRashi = kundaliDailyCompatibility.userRashi,
        userNakshatraIndex = kundaliDailyCompatibility.userNakshatraIndex,
        onUpdatePartner1 = aiViewModel::updateKundliPartner1,
        onUpdatePartner2 = aiViewModel::updateKundliPartner2,
        onSwapPartners = aiViewModel::swapKundliPartners,
        onSelectRelationType = aiViewModel::selectKundliRelationType,
        onFocusQuestionChange = aiViewModel::setKundliFocusQuestion,
        onUseMyChartForPartner1 = {
            aiViewModel.applyUserChartToKundliPartner1(
                rashi = kundaliDailyCompatibility.userRashi,
                nakshatraIndex = kundaliDailyCompatibility.userNakshatraIndex
            )
        },
        onAnalyzeWithGemini = { matchResult ->
            aiViewModel.analyzeKundliCompatibility(
                matchResult = matchResult,
                language = language,
                state = selectedState
            )
        },
        onAskFollowUpInPandit = { prompt ->
            val panchangSummary =
                "${panchang.dateIso}: ${panchang.hinduMasaName}, Tithi ${panchang.tithiName} (${panchang.pakshaName}), Nakshatra ${panchang.nakshatraName}"
            onOpenPrimaryTab(AppTab.AI_PANDIT)
            aiViewModel.submitQuery(
                query = prompt,
                mode = AiQueryMode.DEEP_THINKING,
                languageEnglishName = language.englishName,
                languageNativeName = language.nativeName,
                stateName = selectedState.displayName,
                panchangContext = panchangSummary
            )
        },
        savedMatches = savedKundliMatches,
        onAnalyzeComprehensive = { fullReport ->
            aiViewModel.analyzeComprehensiveKundli(
                report = fullReport,
                language = language,
                state = selectedState
            )
        },
        onSaveCurrentMatch = { fullReport, aiReport ->
            calendarViewModel.saveKundliMatchRecord(
                partner1 = kundliPartner1,
                partner2 = kundliPartner2,
                report = fullReport,
                cachedAiReport = aiReport
            )
        },
        onLoadSavedMatch = aiViewModel::restoreSavedKundliMatch,
        onDeleteSavedMatch = calendarViewModel::deleteKundliMatchRecord
    )
}

@Composable
private fun SettingsTabRoute(
    calendarViewModel: CalendarViewModel,
    userEmail: String?,
    userDisplayName: String?,
    isSigningIn: Boolean,
    signInError: String?,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onTriggerLocationDetect: (Boolean) -> Unit,
    onRunWithNotificationPermission: (() -> Unit) -> Unit
) {
    val language by calendarViewModel.selectedLanguage.collectAsStateWithLifecycle()
    val useNativeNumerals by calendarViewModel.useNativeNumerals.collectAsStateWithLifecycle()
    val followSystemLanguage by calendarViewModel.followSystemLanguage.collectAsStateWithLifecycle()
    val ultraHd4kEnabled by calendarViewModel.ultraHd4kEnabled.collectAsStateWithLifecycle()
    val selectedState by calendarViewModel.selectedState.collectAsStateWithLifecycle()
    val displayedYear by calendarViewModel.displayedYear.collectAsStateWithLifecycle()
    val allStateHolidaysForYear by calendarViewModel.allStateHolidaysForYear.collectAsStateWithLifecycle()
    val hiddenHolidaysCount by calendarViewModel.hiddenHolidaysCount.collectAsStateWithLifecycle()
    val stateHolidayFetchState by calendarViewModel.stateHolidayFetchState.collectAsStateWithLifecycle()
    val holidayVisibilityPrefs by calendarViewModel.holidayVisibilityPrefs.collectAsStateWithLifecycle()
    val locationUiState by calendarViewModel.locationUiState.collectAsStateWithLifecycle()
    val eventsState by calendarViewModel.eventsState.collectAsStateWithLifecycle()
    val syncedEventsCount = (eventsState as? com.example.viewmodel.FirestoreUiState.Success)?.data?.size ?: 0
    val notificationsEnabled by calendarViewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val notificationLeadDays by calendarViewModel.notificationLeadDays.collectAsStateWithLifecycle()
    val regionalOnlyAlerts by calendarViewModel.regionalOnlyAlerts.collectAsStateWithLifecycle()
    val notificationReligions by calendarViewModel.notificationReligions.collectAsStateWithLifecycle()
    val notificationHour by calendarViewModel.notificationHour.collectAsStateWithLifecycle()
    val notificationMinute by calendarViewModel.notificationMinute.collectAsStateWithLifecycle()
    val notificationSignificances by calendarViewModel.notificationSignificances.collectAsStateWithLifecycle()
    val mutedHolidayAlertKeys by calendarViewModel.mutedHolidayAlertKeys.collectAsStateWithLifecycle()
    val isCheckingAlerts by calendarViewModel.isCheckingAlerts.collectAsStateWithLifecycle()
    val nextUpcomingFestival by calendarViewModel.nextUpcomingFestival.collectAsStateWithLifecycle()
    val isSyncingCloud by calendarViewModel.isSyncingCloud.collectAsStateWithLifecycle()
    val appAutoSyncState by calendarViewModel.appAutoSyncState.collectAsStateWithLifecycle()
    val dailyPanchangNotificationsEnabled by calendarViewModel.dailyPanchangNotificationsEnabled.collectAsStateWithLifecycle()
    val dailyPanchangNotificationHour by calendarViewModel.dailyPanchangNotificationHour.collectAsStateWithLifecycle()
    val isSendingDailyPanchangNotification by calendarViewModel.isSendingDailyPanchangNotification.collectAsStateWithLifecycle()
    val muhuratNotificationsEnabled by calendarViewModel.muhuratNotificationsEnabled.collectAsStateWithLifecycle()
    val muhuratNotificationLeadDays by calendarViewModel.muhuratNotificationLeadDays.collectAsStateWithLifecycle()
    val muhuratIncludeDailyWindows by calendarViewModel.muhuratIncludeDailyWindows.collectAsStateWithLifecycle()
    val muhuratAlertCeremonies by calendarViewModel.muhuratAlertCeremonies.collectAsStateWithLifecycle()
    val isCheckingMuhuratAlerts by calendarViewModel.isCheckingMuhuratAlerts.collectAsStateWithLifecycle()
    val nextUpcomingMuhuratReminder by calendarViewModel.nextUpcomingMuhuratReminder.collectAsStateWithLifecycle()
    val watchBridgePrefs by calendarViewModel.watchBridgePrefs.collectAsStateWithLifecycle()
    val enabledAuspiciousPushWindows by calendarViewModel.enabledAuspiciousPushWindows.collectAsStateWithLifecycle()
    val auspiciousPushLeadMinutes by calendarViewModel.auspiciousPushLeadMinutes.collectAsStateWithLifecycle()
    val fcmPushEnabled by calendarViewModel.fcmPushEnabled.collectAsStateWithLifecycle()
    val subscribedFcmTopics by calendarViewModel.subscribedFcmTopics.collectAsStateWithLifecycle()
    val scheduledAuspiciousPushQueue by calendarViewModel.scheduledAuspiciousPushQueue.collectAsStateWithLifecycle()
    val isTestingAuspiciousPush by calendarViewModel.isTestingAuspiciousPush.collectAsStateWithLifecycle()
    val offlineRoomCacheStats by calendarViewModel.offlineRoomCacheStats.collectAsStateWithLifecycle()
    val panchangAlarmPrefs by calendarViewModel.panchangAlarmPrefs.collectAsStateWithLifecycle()
    val upcomingPanchangAlarms by calendarViewModel.upcomingPanchangAlarms.collectAsStateWithLifecycle()

    SettingsScreen(
        activeLanguage = language,
        useNativeNumerals = useNativeNumerals,
        followSystemLanguage = followSystemLanguage,
        selectedState = selectedState,
        locationUiState = locationUiState,
        notificationsEnabled = notificationsEnabled,
        notificationLeadDays = notificationLeadDays,
        regionalOnlyAlerts = regionalOnlyAlerts,
        notificationReligions = notificationReligions,
        notificationHour = notificationHour,
        notificationMinute = notificationMinute,
        notificationSignificances = notificationSignificances,
        mutedHolidaysCount = mutedHolidayAlertKeys.size,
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
        onDetectLocation = onTriggerLocationDetect,
        onToggleNotifications = { enabled ->
            if (enabled) {
                onRunWithNotificationPermission {
                    calendarViewModel.updateNotificationSettings(enabled = true)
                }
            } else {
                calendarViewModel.updateNotificationSettings(enabled = false)
            }
        },
        onSelectNotificationLeadDays = { days ->
            calendarViewModel.updateNotificationSettings(leadDays = days)
        },
        onSelectNotificationTime = calendarViewModel::setNotificationTime,
        onToggleRegionalOnlyAlerts = { regionalOnly ->
            calendarViewModel.updateNotificationSettings(regionalOnly = regionalOnly)
        },
        onToggleNotificationReligion = calendarViewModel::toggleNotificationReligion,
        onSetNotificationReligions = calendarViewModel::setNotificationReligions,
        onToggleNotificationSignificance = calendarViewModel::toggleNotificationSignificance,
        onSetNotificationSignificances = calendarViewModel::setNotificationSignificances,
        onUnmuteAllHolidayAlerts = calendarViewModel::unmuteAllHolidayAlerts,
        onCheckAlertsNow = {
            onRunWithNotificationPermission {
                calendarViewModel.triggerImmediateFestivalAlertCheck()
            }
        },
        onSignInWithGoogle = onGoogleSignIn,
        onSignOut = onSignOut,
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
                onRunWithNotificationPermission {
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
            onRunWithNotificationPermission {
                calendarViewModel.triggerImmediateDailyPanchangNotification()
            }
        },
        muhuratNotificationsEnabled = muhuratNotificationsEnabled,
        muhuratNotificationLeadDays = muhuratNotificationLeadDays,
        muhuratIncludeDailyWindows = muhuratIncludeDailyWindows,
        muhuratAlertCeremonies = muhuratAlertCeremonies,
        isCheckingMuhuratAlerts = isCheckingMuhuratAlerts,
        nextUpcomingMuhuratReminder = nextUpcomingMuhuratReminder,
        onToggleMuhuratNotifications = { enabled ->
            if (enabled) {
                onRunWithNotificationPermission {
                    calendarViewModel.updateMuhuratNotificationSettings(enabled = true)
                }
            } else {
                calendarViewModel.updateMuhuratNotificationSettings(enabled = false)
            }
        },
        onSelectMuhuratLeadDays = { days ->
            calendarViewModel.updateMuhuratNotificationSettings(leadDays = days)
        },
        onToggleMuhuratDailyWindows = { includeDaily ->
            calendarViewModel.updateMuhuratNotificationSettings(includeDailyWindows = includeDaily)
        },
        onToggleMuhuratAlertCeremony = calendarViewModel::toggleMuhuratAlertCeremony,
        onCheckMuhuratAlertsNow = {
            onRunWithNotificationPermission {
                calendarViewModel.triggerImmediateMuhuratAlertCheck()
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
        onResetHolidayVisibilityPreferences = calendarViewModel::resetHolidayVisibilityPreferences,
        watchBridgePrefs = watchBridgePrefs,
        onToggleWatchAutoSync = { enabled ->
            if (enabled) {
                onRunWithNotificationPermission {
                    calendarViewModel.toggleWatchAutoSync(true)
                }
            } else {
                calendarViewModel.toggleWatchAutoSync(false)
            }
        },
        onPushWatchSyncNow = {
            onRunWithNotificationPermission {
                calendarViewModel.pushWatchBridgeSyncNow(showToastMessage = true)
            }
        },
        enabledAuspiciousPushWindows = enabledAuspiciousPushWindows,
        auspiciousPushLeadMinutes = auspiciousPushLeadMinutes,
        fcmPushEnabled = fcmPushEnabled,
        subscribedFcmTopics = subscribedFcmTopics,
        scheduledAuspiciousPushQueue = scheduledAuspiciousPushQueue,
        isTestingAuspiciousPush = isTestingAuspiciousPush,
        onRequestPushPermission = {
            onRunWithNotificationPermission {
                calendarViewModel.syncTimedAuspiciousPushesAndTopics()
            }
        },
        onToggleAuspiciousPushWindow = { window ->
            if (window !in enabledAuspiciousPushWindows) {
                onRunWithNotificationPermission {
                    calendarViewModel.toggleAuspiciousPushWindow(window)
                }
            } else {
                calendarViewModel.toggleAuspiciousPushWindow(window)
            }
        },
        onSelectAuspiciousPushLeadMinutes = { mins ->
            onRunWithNotificationPermission {
                calendarViewModel.selectAuspiciousPushLeadMinutes(mins)
            }
        },
        onToggleFcmCloudPush = { enabled ->
            if (enabled) {
                onRunWithNotificationPermission {
                    calendarViewModel.toggleFcmCloudPush(true)
                }
            } else {
                calendarViewModel.toggleFcmCloudPush(false)
            }
        },
        onTriggerImmediateAbhijitPush = {
            onRunWithNotificationPermission {
                calendarViewModel.triggerImmediateAuspiciousTimingPush(
                    com.example.notifications.AuspiciousPushWindow.ABHIJIT_MUHURAT
                )
            }
        },
        onTestFcmFestivalChannel = {
            onRunWithNotificationPermission {
                calendarViewModel.triggerFcmFestivalReminderChannelPreview()
            }
        },
        onTestFcmDailyPanchangChannel = {
            onRunWithNotificationPermission {
                calendarViewModel.triggerFcmDailyPanchangChannelPreview()
            }
        },
        offlineRoomCacheStats = offlineRoomCacheStats,
        onWarmOfflineRoomCache = calendarViewModel::warmOfflineRoomDatabaseNow,
        onClearOfflineRoomCache = calendarViewModel::clearOfflineRoomCacheNow,
        panchangAlarmPrefs = panchangAlarmPrefs,
        upcomingPanchangAlarms = upcomingPanchangAlarms,
        onUpdatePanchangAlarmPrefs = { updated ->
            val enablingAny = updated.dailyPanchangEnabled || updated.sunriseEnabled ||
                updated.sunsetEnabled || updated.vratFastEnabled ||
                updated.hasAnyVedicCustomReminderEnabled
            if (enablingAny) {
                onRunWithNotificationPermission {
                    calendarViewModel.updatePanchangAlarmPreferences(updated)
                }
            } else {
                calendarViewModel.updatePanchangAlarmPreferences(updated)
            }
        },
        onTestPanchangAlarm = { type ->
            onRunWithNotificationPermission {
                calendarViewModel.triggerTestPanchangAlarm(type)
            }
        }
    )
}
