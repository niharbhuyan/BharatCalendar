package com.example.ui

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.holidays.CulturalSignificance
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayLocalizationCatalog
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.HolidayVisibilityPreferences
import com.example.data.holidays.IndianState
import com.example.data.holidays.StateHolidayFetchState
import com.example.data.holidays.VisibilityPreset
import com.example.data.local.room.OfflineRoomCacheStats
import com.example.data.panchang.AppAutoSyncState
import com.example.localization.I18nCoreLanguage
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.ShubhMuhurtaCalculatorEngine
import com.example.localization.LocalCalendarStrings
import com.example.localization.LocalDynamicAppStrings
import com.example.localization.LocalI18nState
import com.example.notifications.AuspiciousMuhuratReminderEngine
import com.example.notifications.AuspiciousPushWindow
import com.example.notifications.DailyPanchangNotificationScheduler
import com.example.notifications.ScheduledAuspiciousPush
import com.example.notifications.UpcomingMuhuratReminder
import com.example.notifications.WatchBridgePrefsState
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.ui.theme.scriptFontFamilyForLanguage
import com.example.viewmodel.LocationUiState
import com.example.widget.ChoghadiyaCountdownWidgetProvider
import com.example.widget.FestivalMonthWidgetProvider
import com.example.widget.PanchangAppWidgetProvider
import com.example.widget.PanchangWidgetData
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    activeLanguage: IndianLanguage,
    useNativeNumerals: Boolean,
    followSystemLanguage: Boolean = false,
    selectedState: IndianState,
    locationUiState: LocationUiState,
    notificationsEnabled: Boolean,
    notificationLeadDays: Int,
    regionalOnlyAlerts: Boolean,
    notificationReligions: Set<HolidayReligion> = HolidayReligion.entries.toSet(),
    notificationHour: Int = 7,
    notificationMinute: Int = 30,
    notificationSignificances: Set<CulturalSignificance> = CulturalSignificance.entries.toSet(),
    mutedHolidaysCount: Int = 0,
    isCheckingAlerts: Boolean,
    nextUpcomingFestival: HolidayDatabase.UpcomingHoliday?,
    isSignedIn: Boolean,
    isSigningIn: Boolean,
    isSyncingCloud: Boolean = false,
    syncedEventsCount: Int = 0,
    signInError: String?,
    userEmail: String?,
    userDisplayName: String?,
    onSelectLanguage: (String) -> Unit,
    onToggleNativeNumerals: (Boolean) -> Unit,
    onToggleFollowSystemLanguage: (Boolean) -> Unit = {},
    onSelectState: (IndianState) -> Unit,
    onDetectLocation: (autoSuggestLanguage: Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSelectNotificationLeadDays: (Int) -> Unit,
    onSelectNotificationTime: (Int, Int) -> Unit = { _, _ -> },
    onToggleRegionalOnlyAlerts: (Boolean) -> Unit,
    onToggleNotificationReligion: (HolidayReligion) -> Unit = {},
    onSetNotificationReligions: (Set<HolidayReligion>) -> Unit = {},
    onToggleNotificationSignificance: (CulturalSignificance) -> Unit = {},
    onSetNotificationSignificances: (Set<CulturalSignificance>) -> Unit = {},
    onUnmuteAllHolidayAlerts: () -> Unit = {},
    onCheckAlertsNow: () -> Unit,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncCloudNow: () -> Unit = {},
    appAutoSyncState: AppAutoSyncState = AppAutoSyncState(),
    onToggleAppAutoUpdate: (Boolean) -> Unit = {},
    onToggleAppAutoRefresh: (Boolean) -> Unit = {},
    onToggleAppAutoSync: (Boolean) -> Unit = {},
    onSyncFullAppNow: () -> Unit = {},
    ultraHd4kEnabled: Boolean = true,
    onToggleUltraHd4kMode: (Boolean) -> Unit = {},
    dailyPanchangNotificationsEnabled: Boolean = true,
    dailyPanchangNotificationHour: Int = 6,
    isSendingDailyPanchangNotification: Boolean = false,
    onToggleDailyPanchangNotifications: (Boolean) -> Unit = {},
    onSelectDailyPanchangNotificationHour: (Int) -> Unit = {},
    onTriggerDailyPanchangNotificationNow: () -> Unit = {},
    muhuratNotificationsEnabled: Boolean = true,
    muhuratNotificationLeadDays: Int = 3,
    muhuratIncludeDailyWindows: Boolean = true,
    muhuratAlertCeremonies: Set<MuhuratCeremony> = AuspiciousMuhuratReminderEngine.DEFAULT_ALERT_CEREMONIES,
    isCheckingMuhuratAlerts: Boolean = false,
    nextUpcomingMuhuratReminder: UpcomingMuhuratReminder? = null,
    onToggleMuhuratNotifications: (Boolean) -> Unit = {},
    onSelectMuhuratLeadDays: (Int) -> Unit = {},
    onToggleMuhuratDailyWindows: (Boolean) -> Unit = {},
    onToggleMuhuratAlertCeremony: (MuhuratCeremony) -> Unit = {},
    onCheckMuhuratAlertsNow: () -> Unit = {},
    displayedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    allStateHolidays: List<HolidayRecord> = emptyList(),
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
    watchBridgePrefs: WatchBridgePrefsState = WatchBridgePrefsState(),
    onToggleWatchAutoSync: (Boolean) -> Unit = {},
    onPushWatchSyncNow: () -> Unit = {},
    enabledAuspiciousPushWindows: Set<AuspiciousPushWindow> = AuspiciousPushWindow.DEFAULT_ENABLED,
    auspiciousPushLeadMinutes: Int = 15,
    fcmPushEnabled: Boolean = true,
    subscribedFcmTopics: Set<String> = emptySet(),
    scheduledAuspiciousPushQueue: List<ScheduledAuspiciousPush> = emptyList(),
    isTestingAuspiciousPush: Boolean = false,
    onRequestPushPermission: () -> Unit = {},
    onToggleAuspiciousPushWindow: (AuspiciousPushWindow) -> Unit = {},
    onSelectAuspiciousPushLeadMinutes: (Int) -> Unit = {},
    onToggleFcmCloudPush: (Boolean) -> Unit = {},
    onTriggerImmediateAbhijitPush: () -> Unit = {},
    onTestFcmFestivalChannel: () -> Unit = {},
    onTestFcmDailyPanchangChannel: () -> Unit = {},
    offlineRoomCacheStats: OfflineRoomCacheStats = OfflineRoomCacheStats(),
    onWarmOfflineRoomCache: () -> Unit = {},
    onClearOfflineRoomCache: () -> Unit = {},
    panchangAlarmPrefs: com.example.notifications.PanchangAlarmPreferences = com.example.notifications.PanchangAlarmPreferences(),
    upcomingPanchangAlarms: List<com.example.notifications.ScheduledPanchangAlarm> = emptyList(),
    onUpdatePanchangAlarmPrefs: (com.example.notifications.PanchangAlarmPreferences) -> Unit = {},
    onTestPanchangAlarm: (com.example.notifications.PanchangAlarmType) -> Unit = {}
) {
    val strings = LocalCalendarStrings.current
    val dynamicStrings = LocalDynamicAppStrings.current
    val context = LocalContext.current
    val ultraHd4k = LocalUltraHd4kConfig.current
    var langQuery by remember { mutableStateOf("") }
    var showAllScheduled by remember { mutableStateOf(true) }
    var showStateDialog by remember { mutableStateOf(false) }
    var showVisibilitySheet by remember { mutableStateOf(false) }
    var autoMatchStateLanguage by remember { mutableStateOf(false) }

    val filteredLanguages = remember(langQuery, showAllScheduled) {
        val base = if (showAllScheduled || langQuery.isNotBlank()) {
            IndianLanguageRegistry.allLanguages
        } else {
            IndianLanguageRegistry.allLanguages.filter { it.isCoreFeatured }
        }
        val q = langQuery.trim().lowercase()
        if (q.isEmpty()) base else base.filter {
            it.englishName.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.regionLabel.lowercase().contains(q) ||
                it.scriptName.lowercase().contains(q)
        }
    }

    val ultraHd4kCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.testTag("ultra_hd_4k_settings_card")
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
                            imageVector = Icons.Rounded.HighQuality,
                            contentDescription = "4K Ultra-HD Mode",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = dynamicStrings.ultraHd4kTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "4K (3840px) greeting cards, lossless PNG export & adaptive 4K multi-pane UI",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = ultraHd4kEnabled,
                        onCheckedChange = onToggleUltraHd4kMode,
                        modifier = Modifier.testTag("ultra_hd_4k_switch")
                    )
                }

                Surface(
                    color = if (ultraHd4kEnabled) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (ultraHd4kEnabled) {
                            "Active: Card Studio defaults to 4K (3840px+), FilterQuality.High rendering, and responsive 2-pane 4K layouts on tablets/desktop/TV displays."
                        } else {
                            "Standard HD mode active for lighter memory & bandwidth usage."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }

    val locationCard: @Composable () -> Unit = {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Text(
                            text = strings.locationSettingsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Active Region: ${selectedState.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onDetectLocation(autoMatchStateLanguage) },
                            enabled = locationUiState !is LocationUiState.Detecting,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("detect_location_button")
                        ) {
                            if (locationUiState is LocationUiState.Detecting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(strings.detectLocation)
                        }

                        OutlinedButton(
                            onClick = { showStateDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("pick_state_manually_button")
                        ) {
                            Text("Choose State")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-match regional language on GPS detect",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Switch(
                            checked = autoMatchStateLanguage,
                            onCheckedChange = { autoMatchStateLanguage = it }
                        )
                    }

                    when (locationUiState) {
                        is LocationUiState.Detected -> {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = locationUiState.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        is LocationUiState.Notice -> {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = locationUiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        else -> Unit
                    }
                }
            }
    }

    val languageCard: @Composable () -> Unit = {
            val i18nState = LocalI18nState.current
            val todayCal = remember { Calendar.getInstance() }
            val liveFormattedDate = remember(i18nState) {
                i18nState.formatFullDate(
                    year = todayCal.get(Calendar.YEAR),
                    monthOneBased = todayCal.get(Calendar.MONTH) + 1,
                    day = todayCal.get(Calendar.DAY_OF_MONTH),
                    weekdayIndexZeroSun = todayCal.get(Calendar.DAY_OF_WEEK) - 1
                )
            }
            val detectedSystemLang = remember(i18nState.detectedSystemLanguageCode) {
                IndianLanguageRegistry.byCode(i18nState.detectedSystemLanguageCode)
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(
                                    text = strings.languageSettingsTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${dynamicStrings.all23BadgeLabel} · ${dynamicStrings.instantDynamicUpdateLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${i18nState.bcp47Tag} · ${if (i18nState.isRtl) "RTL" else "LTR"}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Live i18n locale, script, date & plural preview strip
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("i18n_framework_status_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${activeLanguage.nativeName} (${activeLanguage.englishName}) · ${activeLanguage.scriptName}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = liveFormattedDate,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "${i18nState.formatHolidayCount(5)} · ${i18nState.formatRelativeDays(1)} · ${activeLanguage.formatNumber(2026, useNativeNumerals)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }

                    // Follow Device System Language Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.followSystemLanguageLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${dynamicStrings.detectedSystemLocaleLabel}: ${detectedSystemLang.nativeName} (${detectedSystemLang.englishName})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = followSystemLanguage,
                            onCheckedChange = onToggleFollowSystemLanguage,
                            modifier = Modifier.testTag("follow_system_language_switch")
                        )
                    }

                    // Native Numerals Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.nativeNumeralsLabel,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Preview: ${activeLanguage.formatNumber(2026, useNativeNumerals)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Switch(
                            checked = useNativeNumerals,
                            onCheckedChange = onToggleNativeNumerals,
                            modifier = Modifier.testTag("native_numerals_switch")
                        )
                    }

                    // 12 Core Indic Languages Quick-Switch Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = dynamicStrings.majorLanguagesHeader,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilterChip(
                                selected = activeLanguage.code.equals("en", ignoreCase = true),
                                onClick = { onSelectLanguage("en") },
                                label = {
                                    Text(
                                        text = "English · 123",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag("i18n_core_chip_en")
                            )
                            I18nCoreLanguage.entries.forEach { core ->
                                val selected = activeLanguage.code.equals(core.isoCode, ignoreCase = true)
                                val chipFont = scriptFontFamilyForLanguage(core.isoCode)
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectLanguage(core.isoCode) },
                                    label = {
                                        Text(
                                            text = "${core.nativeName} · ${core.numeralSample}",
                                            fontFamily = chipFont,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.testTag("i18n_core_chip_${core.isoCode}")
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = langQuery,
                        onValueChange = { langQuery = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        placeholder = { Text(dynamicStrings.searchLanguagesPlaceholder) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("language_search_input")
                    )

                    filteredLanguages.forEachIndexed { idx, lang ->
                        val isSelected = lang.code == activeLanguage.code
                        val rowFont = scriptFontFamilyForLanguage(lang.code)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLanguage(lang.code) }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .testTag("language_option_${lang.code}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = lang.nativeName,
                                        fontFamily = rowFont,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = lang.englishName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (lang.isRtl) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "RTL",
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${lang.scriptName} · ${lang.regionLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected language",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (idx < filteredLanguages.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }

                    if (langQuery.isBlank()) {
                        TextButton(
                            onClick = { showAllScheduled = !showAllScheduled },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                if (showAllScheduled) {
                                    dynamicStrings.featuredFilterLabel
                                } else {
                                    "${strings.otherLanguagesOption} (${dynamicStrings.all23BadgeLabel})"
                                }
                            )
                        }
                    }
                }
            }
    }

    val notificationsCard: @Composable () -> Unit = {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                            Icon(
                                imageVector = if (notificationsEnabled) {
                                    Icons.Rounded.NotificationsActive
                                } else {
                                    Icons.Rounded.NotificationsOff
                                },
                                contentDescription = "Festival Notifications",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = dynamicStrings.upcomingAlertsTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Daily WorkManager alerts for ${selectedState.displayName} in ${activeLanguage.nativeName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = onToggleNotifications,
                            modifier = Modifier.testTag("notifications_enabled_switch")
                        )
                    }

                    Text(
                        text = dynamicStrings.alertLeadWindowLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            0 to "Same Day",
                            1 to "1 Day Before",
                            2 to "2 Days Before",
                            3 to "3 Days Before",
                            7 to "7 Days Before",
                            14 to "14 Days Before"
                        ).forEach { (days, label) ->
                            FilterChip(
                                selected = notificationLeadDays == days,
                                onClick = { onSelectNotificationLeadDays(days) },
                                label = { Text(label) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("lead_days_chip_$days")
                            )
                        }
                    }

                    Text(
                        text = "Daily Festival Alert Time",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val formattedAlertTime = remember(notificationHour, notificationMinute, activeLanguage.code, useNativeNumerals) {
                        formatNotificationTimeLocalized(notificationHour, notificationMinute, activeLanguage, useNativeNumerals)
                    }
                    val alertTimePresets = remember {
                        listOf(6 to 0, 7 to 30, 9 to 0, 18 to 0, 20 to 0)
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        alertTimePresets.forEach { (hour, min) ->
                            FilterChip(
                                selected = notificationHour == hour && notificationMinute == min,
                                onClick = { onSelectNotificationTime(hour, min) },
                                label = {
                                    Text(formatNotificationTimeLocalized(hour, min, activeLanguage, useNativeNumerals))
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festival_alert_time_chip_${hour}_$min")
                            )
                        }
                        FilterChip(
                            selected = alertTimePresets.none { it.first == notificationHour && it.second == notificationMinute },
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, pickedHour, pickedMinute ->
                                        onSelectNotificationTime(pickedHour.coerceIn(4, 21), pickedMinute)
                                    },
                                    notificationHour,
                                    notificationMinute,
                                    false
                                ).show()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.AccessTime,
                                    contentDescription = "Pick custom festival alert time",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Custom ($formattedAlertTime)") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("festival_alert_custom_time_chip")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Focus on regional state festivals only",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedState == IndianState.ALL_INDIA) {
                                    "Select a specific Indian state above to filter out pan-India holidays."
                                } else {
                                    "Only alert for ${selectedState.displayName}-specific regional observances."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = regionalOnlyAlerts,
                            onCheckedChange = onToggleRegionalOnlyAlerts,
                            modifier = Modifier.testTag("regional_only_alerts_switch")
                        )
                    }

                    Text(
                        text = "Cultural & Religious Calendars for Push Alerts",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val coreFour = setOf(
                            HolidayReligion.HINDU,
                            HolidayReligion.ISLAMIC,
                            HolidayReligion.SIKH,
                            HolidayReligion.CHRISTIAN
                        )
                        FilterChip(
                            selected = notificationReligions.size == HolidayReligion.entries.size,
                            onClick = { onSetNotificationReligions(HolidayReligion.entries.toSet()) },
                            label = { Text(dynamicStrings.allCalendarsLabel) },
                            modifier = Modifier.testTag("notification_religions_all_chip")
                        )
                        FilterChip(
                            selected = notificationReligions == coreFour,
                            onClick = { onSetNotificationReligions(coreFour) },
                            label = { Text("Hindu · Islamic · Sikh · Christian") },
                            modifier = Modifier.testTag("notification_religions_core4_chip")
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HolidayReligion.entries.forEach { religion ->
                            val selected = notificationReligions.contains(religion)
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleNotificationReligion(religion) },
                                label = { Text(religion.localizedLabel(activeLanguage.code)) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("notification_religion_chip_${religion.name.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Festival Categories (National, Regional, Religious)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        if (notificationSignificances.size < CulturalSignificance.entries.size) {
                            TextButton(
                                onClick = { onSetNotificationSignificances(CulturalSignificance.entries.toSet()) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("notification_significances_all_button")
                            ) {
                                Text("All")
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CulturalSignificance.entries.forEach { sig ->
                            FilterChip(
                                selected = sig in notificationSignificances,
                                onClick = { onToggleNotificationSignificance(sig) },
                                label = {
                                    Text(HolidayLocalizationCatalog.localizedSignificanceLabel(sig, activeLanguage.code))
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("notification_significance_chip_${sig.name.lowercase()}")
                            )
                        }
                    }

                    if (mutedHolidaysCount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${activeLanguage.formatNumber(mutedHolidaysCount, useNativeNumerals)} holidays individually muted",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = onUnmuteAllHolidayAlerts,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_unmute_all_holidays_button")
                            ) {
                                Text("Unmute all")
                            }
                        }
                    }

                    if (nextUpcomingFestival != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val title = nextUpcomingFestival.holiday.localizedTitle(activeLanguage.code)
                            val religionLabel = nextUpcomingFestival.holiday.religion.localizedLabel(activeLanguage.code)
                            val countdown = I18nFormatter.formatRelativeDays(
                                daysUntil = nextUpcomingFestival.daysUntil,
                                language = activeLanguage,
                                useNativeNumerals = useNativeNumerals
                            )
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Next Upcoming Alert Target · $religionLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "$title · $countdown (${nextUpcomingFestival.holiday.dateIso()})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onCheckAlertsNow,
                        enabled = !isCheckingAlerts,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("check_festival_alerts_button")
                    ) {
                        if (isCheckingAlerts) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Check Upcoming Alerts Now")
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    // Daily Panchang Highlights (Tithi & Nakshatra) WorkManager Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Panchang Highlights (Tithi & Nakshatra)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Daily WorkManager notification with today's Tithi, Nakshatra, Yoga, Karana & Abhijit Muhurat in ${activeLanguage.nativeName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = dailyPanchangNotificationsEnabled,
                            onCheckedChange = onToggleDailyPanchangNotifications,
                            modifier = Modifier.testTag("daily_panchang_notifications_switch")
                        )
                    }

                    Text(
                        text = "Daily Notification Schedule Time",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(6, 7, 8, 9).forEach { hour ->
                            FilterChip(
                                selected = dailyPanchangNotificationHour == hour,
                                onClick = { onSelectDailyPanchangNotificationHour(hour) },
                                label = {
                                    Text(DailyPanchangNotificationScheduler.formatScheduleHourLabel(hour))
                                },
                                modifier = Modifier.testTag("daily_panchang_hour_chip_$hour")
                            )
                        }
                    }

                    Button(
                        onClick = onTriggerDailyPanchangNotificationNow,
                        enabled = !isSendingDailyPanchangNotification,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trigger_daily_panchang_notification_button")
                    ) {
                        if (isSendingDailyPanchangNotification) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Send Today's Panchang Notification Now")
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    PanchangAlarmManagerCard(
                        alarmPrefs = panchangAlarmPrefs,
                        upcomingAlarms = upcomingPanchangAlarms,
                        locationLabel = selectedState.displayName,
                        languageNativeName = activeLanguage.nativeName,
                        onUpdatePrefs = onUpdatePanchangAlarmPrefs,
                        onTestAlarm = onTestPanchangAlarm
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    // Auspicious Muhurat Local Reminders Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auspicious Muhurat Reminders",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Local reminders for Abhijit Muhurat, Amrit Kaal, Ekadashi, Purnima, Siddha Yogas & ceremony Muhurats",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = muhuratNotificationsEnabled,
                            onCheckedChange = onToggleMuhuratNotifications,
                            modifier = Modifier.testTag("muhurat_notifications_switch")
                        )
                    }

                    Text(
                        text = "Muhurat Reminder Lead Window",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            0 to "Same Day",
                            1 to "1 Day Before",
                            3 to "3 Days Before",
                            7 to "7 Days Before"
                        ).forEach { (days, label) ->
                            FilterChip(
                                selected = muhuratNotificationLeadDays == days,
                                onClick = { onSelectMuhuratLeadDays(days) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("muhurat_lead_days_chip_$days")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Include daily Abhijit Muhurat & Amrit Kaal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Location-anchored intraday Shubh windows for ${selectedState.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = muhuratIncludeDailyWindows,
                            onCheckedChange = onToggleMuhuratDailyWindows,
                            modifier = Modifier.testTag("muhurat_daily_windows_switch")
                        )
                    }

                    Text(
                        text = "Ceremony Muhurats to Track",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShubhMuhurtaCalculatorEngine.PRIMARY_CEREMONIES.forEach { ceremony ->
                            val selected = muhuratAlertCeremonies.contains(ceremony)
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleMuhuratAlertCeremony(ceremony) },
                                label = { Text(ceremony.title) },
                                modifier = Modifier.testTag("muhurat_ceremony_chip_${ceremony.id}")
                            )
                        }
                    }

                    if (nextUpcomingMuhuratReminder != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("next_muhurat_preview_card")
                        ) {
                            val countdown = I18nFormatter.formatRelativeDays(
                                daysUntil = nextUpcomingMuhuratReminder.daysUntil,
                                language = activeLanguage,
                                useNativeNumerals = useNativeNumerals
                            )
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Next Auspicious Muhurat · ${nextUpcomingMuhuratReminder.type.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "${nextUpcomingMuhuratReminder.title} · $countdown",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "${nextUpcomingMuhuratReminder.timeWindow} · ${nextUpcomingMuhuratReminder.tithiAndNakshatra}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onCheckMuhuratAlertsNow,
                        enabled = !isCheckingMuhuratAlerts,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("check_muhurat_alerts_button")
                    ) {
                        if (isCheckingMuhuratAlerts) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Send Auspicious Muhurat Reminder Now")
                    }

                    AuspiciousTimingPushSettingsSection(
                        enabledWindows = enabledAuspiciousPushWindows,
                        leadMinutes = auspiciousPushLeadMinutes,
                        fcmPushEnabled = fcmPushEnabled,
                        subscribedFcmTopics = subscribedFcmTopics,
                        scheduledPushQueue = scheduledAuspiciousPushQueue,
                        isTestingAuspiciousPush = isTestingAuspiciousPush,
                        onRequestNotificationPermission = onRequestPushPermission,
                        onToggleWindow = onToggleAuspiciousPushWindow,
                        onSelectLeadMinutes = onSelectAuspiciousPushLeadMinutes,
                        onToggleFcmPush = onToggleFcmCloudPush,
                        onTriggerImmediateAbhijitPush = onTriggerImmediateAbhijitPush,
                        activeLanguageCode = activeLanguage.code,
                        festivalsChannelEnabled = notificationsEnabled,
                        dailyPanchangChannelEnabled = dailyPanchangNotificationsEnabled,
                        onTestFcmFestivalChannel = onTestFcmFestivalChannel,
                        onTestFcmDailyPanchangChannel = onTestFcmDailyPanchangChannel
                    )
                }
            }
    }

    val autoSyncCard: @Composable () -> Unit = {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Full-App Auto-Update & Sync",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Automatic daily Panjika updates across all 22 languages, foreground refresh & sync",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily automatic Panjika & calendar updates", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Updates ${activeLanguage.nativeName} & Odia Panjikas daily via WorkManager",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = appAutoSyncState.autoUpdateEnabled,
                            onCheckedChange = onToggleAppAutoUpdate,
                            modifier = Modifier.testTag("app_auto_update_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-refresh today, Panchang & location", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Automatically rolls over at midnight & refreshes on resume",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = appAutoSyncState.autoRefreshEnabled,
                            onCheckedChange = onToggleAppAutoRefresh,
                            modifier = Modifier.testTag("app_auto_refresh_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-sync alerts, preferences & cloud backup", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Keeps regional festival alerts & Google Cloud in sync",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = appAutoSyncState.autoSyncEnabled,
                            onCheckedChange = onToggleAppAutoSync,
                            modifier = Modifier.testTag("app_auto_sync_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Smartwatch / Wear OS Panchang bridge", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = watchBridgePrefs.lastSyncedSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = watchBridgePrefs.autoSyncEnabled,
                            onCheckedChange = onToggleWatchAutoSync,
                            modifier = Modifier.testTag("settings_watch_auto_sync_switch")
                        )
                    }

                    OutlinedButton(
                        onClick = onPushWatchSyncNow,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_push_watch_sync_button")
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Push Today's Panchang to Smartwatch")
                    }

                    val syncTimeText = if (appAutoSyncState.lastDailySyncEpochMs > 0L) {
                        val stamp = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                            .format(Date(appAutoSyncState.lastDailySyncEpochMs))
                        "${appAutoSyncState.lastSyncStatus} · $stamp"
                    } else {
                        appAutoSyncState.lastSyncStatus
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = syncTimeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Button(
                        onClick = onSyncFullAppNow,
                        enabled = !appAutoSyncState.isDailySyncing,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("full_app_sync_now_button")
                    ) {
                        if (appAutoSyncState.isDailySyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Sync & Refresh Full App Now")
                    }
                }
            }
    }

    val widgetCard: @Composable () -> Unit = {
            val todayPreview = remember(activeLanguage.code, selectedState.code, useNativeNumerals) {
                val cal = Calendar.getInstance()
                PanchangWidgetData.buildSnapshotFor(
                    year = cal.get(Calendar.YEAR),
                    monthOneBased = cal.get(Calendar.MONTH) + 1,
                    day = cal.get(Calendar.DAY_OF_MONTH),
                    dayOfWeekIndex = cal.get(Calendar.DAY_OF_WEEK) - 1,
                    languageCode = activeLanguage.code,
                    stateCode = selectedState.code,
                    useNativeNumerals = useNativeNumerals
                )
            }
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("settings_widget_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = "Home Screen Panchang Widget",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Home Screen Panchang Widget",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Quick-reference Tithi, Nakshatra & timings on your home screen",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_widget_preview_box")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${todayPreview.masaLabel} · ${todayPreview.dateAndLocationLine}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "${todayPreview.tithiLabel}: ${todayPreview.tithiValue} (${todayPreview.pakshaValue})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${todayPreview.nakshatraLabel}: ${todayPreview.nakshatraValue} · ${todayPreview.sunTimesLine}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (todayPreview.abhijitMuhuratLine.isNotBlank() || todayPreview.rahuKaalLine.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = todayPreview.abhijitMuhuratLine,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = todayPreview.rahuKaalLine,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = todayPreview.yogaKaranaLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val highlightBanner = todayPreview.upcomingBannerLine ?: todayPreview.todayFestivalLine
                            if (!highlightBanner.isNullOrBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = highlightBanner,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                PanchangAppWidgetProvider.refreshAllWidgets(context)
                                Toast.makeText(context, "Panchang widgets refreshed", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("refresh_widget_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Refresh Widget")
                        }
                        Button(
                            onClick = {
                                val pinned = PanchangAppWidgetProvider.requestPinWidget(context)
                                if (!pinned) {
                                    Toast.makeText(
                                        context,
                                        "Long-press your home screen -> Widgets -> Bharat Calendar to add Daily Panchang",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pin_widget_button")
                        ) {
                            Text("Add to Home")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val pinned = ChoghadiyaCountdownWidgetProvider.requestPinWidget(context)
                                if (!pinned) {
                                    Toast.makeText(
                                        context,
                                        "Long-press your home screen -> Widgets -> Bharat Calendar to add Chogadiya Countdown",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pin_choghadiya_widget_button")
                        ) {
                            Text("Pin Chogadiya", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val pinned = FestivalMonthWidgetProvider.requestPinWidget(context)
                                if (!pinned) {
                                    Toast.makeText(
                                        context,
                                        "Long-press your home screen -> Widgets -> Bharat Calendar to add Festivals & Score",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pin_festival_widget_button")
                        ) {
                            Text("Pin Festivals", maxLines = 1)
                        }
                    }
                }
            }
    }

    val accountCard: @Composable () -> Unit = {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isSignedIn) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CloudDone,
                                contentDescription = strings.cloudSyncActive,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = userDisplayName?.takeIf { it.isNotBlank() } ?: strings.cloudSyncActive,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${strings.cloudSyncActive} · $syncedEventsCount personal event(s) synced across devices",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Button(
                            onClick = onSyncCloudNow,
                            enabled = !isSyncingCloud,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_sync_cloud_events_button")
                        ) {
                            if (isSyncingCloud) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("Sync Cloud Events & Reminders Now")
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.signOut)
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CloudOff,
                                contentDescription = strings.guestModeLabel,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = strings.guestModeLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "All calendar, Panchang, holiday, and AI features work without signing in. Sign in with Google anytime to back up and sync personal events across devices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!signInError.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = signInError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Button(
                            onClick = onSignInWithGoogle,
                            enabled = !isSigningIn,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(strings.signInWithGoogle)
                        }
                    }
                }
            }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isTwoCol4k = maxWidth >= 1000.dp
        if (isTwoCol4k) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = ultraHd4k.maxContentWidth)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = strings.navSettings,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                item { BharatBrandIdentityCard() }
                item { AppearanceAndUxSettingsCard() }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.weight(1f)) { ultraHd4kCard() }
                        Box(modifier = Modifier.weight(1f)) { locationCard() }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            languageCard()
                            FestivalVisibilityPreferencesCard(
                                language = activeLanguage,
                                useNativeNumerals = useNativeNumerals,
                                displayedYear = displayedYear,
                                selectedState = selectedState,
                                hiddenCount = hiddenHolidaysCount,
                                fetchState = stateHolidayFetchState,
                                visibilityPrefs = holidayVisibilityPrefs,
                                onFetchStateHolidaysNow = onFetchStateHolidaysNow,
                                onTogglePanIndia = onTogglePanIndiaHolidays,
                                onToggleRegionalState = onToggleRegionalStateHolidays,
                                onToggleGazettedOnly = onToggleGazettedOnlyHolidays,
                                onToggleReligion = onToggleReligionVisibility,
                                onApplyPreset = onApplyVisibilityPreset,
                                onOpenVisibilitySheet = { showVisibilitySheet = true }
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            autoSyncCard()
                            OfflineRoomFallbackCard(
                                stats = offlineRoomCacheStats,
                                activeLanguage = activeLanguage,
                                selectedState = selectedState,
                                displayedYear = displayedYear,
                                onWarmOfflineCacheNow = onWarmOfflineRoomCache,
                                onClearOfflineCache = onClearOfflineRoomCache
                            )
                            notificationsCard()
                            widgetCard()
                            accountCard()
                            AdMobSettingsCard()
                            PlayPolicyAndAdMobUrlsCard()
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = strings.navSettings,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                item { BharatBrandIdentityCard() }
                item { languageCard() }
                item { AppearanceAndUxSettingsCard() }
                item { ultraHd4kCard() }
                item { locationCard() }
                item {
                    FestivalVisibilityPreferencesCard(
                        language = activeLanguage,
                        useNativeNumerals = useNativeNumerals,
                        displayedYear = displayedYear,
                        selectedState = selectedState,
                        hiddenCount = hiddenHolidaysCount,
                        fetchState = stateHolidayFetchState,
                        visibilityPrefs = holidayVisibilityPrefs,
                        onFetchStateHolidaysNow = onFetchStateHolidaysNow,
                        onTogglePanIndia = onTogglePanIndiaHolidays,
                        onToggleRegionalState = onToggleRegionalStateHolidays,
                        onToggleGazettedOnly = onToggleGazettedOnlyHolidays,
                        onToggleReligion = onToggleReligionVisibility,
                        onApplyPreset = onApplyVisibilityPreset,
                        onOpenVisibilitySheet = { showVisibilitySheet = true }
                    )
                }
                item { notificationsCard() }
                item { autoSyncCard() }
                item {
                    OfflineRoomFallbackCard(
                        stats = offlineRoomCacheStats,
                        activeLanguage = activeLanguage,
                        selectedState = selectedState,
                        displayedYear = displayedYear,
                        onWarmOfflineCacheNow = onWarmOfflineRoomCache,
                        onClearOfflineCache = onClearOfflineRoomCache
                    )
                }
                item { widgetCard() }
                item { accountCard() }
                item { AdMobSettingsCard() }
                item { PlayPolicyAndAdMobUrlsCard() }
            }
        }
    }

    if (showStateDialog) {
        StatePickerDialog(
            selectedState = selectedState,
            onSelectState = {
                onSelectState(it)
                showStateDialog = false
            },
            onDismiss = { showStateDialog = false }
        )
    }

    if (showVisibilitySheet) {
        FestivalVisibilityBottomSheet(
            language = activeLanguage,
            useNativeNumerals = useNativeNumerals,
            displayedYear = displayedYear,
            selectedState = selectedState,
            allStateHolidays = allStateHolidays,
            visibilityPrefs = holidayVisibilityPrefs,
            fetchState = stateHolidayFetchState,
            onFetchStateHolidaysNow = onFetchStateHolidaysNow,
            onOpenStatePicker = { showStateDialog = true },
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
}

@Composable
fun StatePickerDialog(
    selectedState: IndianState,
    onSelectState: (IndianState) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val states = remember(query) {
        val q = query.trim().lowercase()
        IndianState.entries.filter {
            q.isEmpty() || it.displayName.lowercase().contains(q) || it.code.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Select Indian State / UT", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search state or union territory…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                ) {
                    items(states, key = { it.code }) { state ->
                        val isSel = state == selectedState
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectState(state) }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (isSel) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected state",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
