package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.PanchangTimingKind
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.data.panchang.AppAutoSyncState
import com.example.data.panchang.ChoghadiyaSlot
import com.example.data.panchang.PanchangLocationCatalog
import com.example.data.panchang.PanchangLocationPreset
import com.example.data.panchang.PanchangSuiteEngine
import com.example.data.panchang.RegionalAlmanacEdition
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.data.panchang.RegionalPanjikaProfile
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.localization.LocalDynamicAppStrings
import com.example.notifications.DailyPanchangNotificationScheduler
import com.example.viewmodel.AiDailyPanchangUiState
import com.example.viewmodel.CalendarDate
import com.example.widget.PanchangAppWidgetProvider

@Composable
fun DailyPanchangCard(
    selectedDate: CalendarDate,
    panchang: PanchangInfo,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onRefreshLocation: () -> Unit,
    onLiveSearchPanchang: () -> Unit,
    currentDatePanchang: PanchangInfo = panchang,
    selectedState: IndianState = IndianState.ALL_INDIA,
    useLiveMomentMode: Boolean = false,
    onToggleLiveMomentMode: (Boolean) -> Unit = {},
    onSelectLocationPreset: (PanchangLocationPreset) -> Unit = {},
    onSetCustomLocation: (Double, Double, String, IndianState) -> Unit = { _, _, _, _ -> },
    regionalProfile: RegionalPanjikaProfile = RegionalPanjikaCatalog.forLanguage(language.code),
    activeAlmanac: RegionalAlmanacEdition = regionalProfile.almanacs.first(),
    appAutoSyncState: AppAutoSyncState? = null,
    onOpenRegionalPanjika: (() -> Unit)? = null,
    onAskCulturalWisdom: (() -> Unit)? = null,
    aiDailyPanchangState: AiDailyPanchangUiState = AiDailyPanchangUiState.Idle,
    onFetchTodayAiPanchang: () -> Unit = {},
    onFetchAiPanchangForDate: ((CalendarDate) -> Unit)? = null,
    dailyPanchangNotificationsEnabled: Boolean = true,
    dailyPanchangNotificationHour: Int = 6,
    isSendingDailyPanchangNotification: Boolean = false,
    onToggleDailyPanchangNotifications: (Boolean) -> Unit = {},
    onTriggerDailyPanchangNotificationNow: () -> Unit = {},
    onStepDateDays: (Int) -> Unit = {},
    onJumpToToday: () -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    onOpenAllLanguages: () -> Unit = {},
    todayFestivals: List<HolidayRecord> = emptyList(),
    activeChoghadiya: ChoghadiyaSlot? = null,
    abhijitPushEnabled: Boolean = true,
    auspiciousPushLeadMinutes: Int = 15,
    isSendingAbhijitPush: Boolean = false,
    onToggleAbhijitPush: (Boolean) -> Unit = {},
    onTriggerAbhijitPushNow: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ultraHd4k = com.example.ui.theme.LocalUltraHd4kConfig.current
    val strings = LocalCalendarStrings.current
    val dynamicStrings = LocalDynamicAppStrings.current
    val traditionalLabels = remember(language.code) {
        TraditionalPanchangLocalization.labelsFor(language.code)
    }
    val formatText: (String) -> String = remember(language.code, useNativeNumerals) {
        { raw ->
            TraditionalPanchangLocalization.localizeTimeText(
                rawTime = raw,
                languageCode = language.code,
                useNativeDigits = useNativeNumerals,
                digitsFormatter = language::formatDigitsInText
            )
        }
    }
    val audioSpeaker = rememberPanchangAudioSpeaker()

    val isSelectedDateSameAsToday = selectedDate.toIso() == currentDatePanchang.dateIso
    var focusCurrentDateOnly by remember(selectedDate.toIso(), currentDatePanchang.dateIso) {
        mutableStateOf(false)
    }
    var showLocationPickerDialog by remember { mutableStateOf(false) }
    var showTraditionalPanchangSheet by remember { mutableStateOf(false) }
    var showCardLanguageDropdown by remember { mutableStateOf(false) }

    val activePanchang = if (focusCurrentDateOnly && !isSelectedDateSameAsToday) {
        currentDatePanchang
    } else {
        panchang
    }
    val activeDateParts = remember(activePanchang.dateIso, selectedDate) {
        val parts = activePanchang.dateIso.split("-")
        if (parts.size == 3) {
            CalendarDate(
                year = parts[0].toIntOrNull() ?: selectedDate.year,
                month = parts[1].toIntOrNull() ?: selectedDate.month,
                day = parts[2].toIntOrNull() ?: selectedDate.day
            )
        } else {
            selectedDate
        }
    }

    val dayStr = language.formatNumber(activeDateParts.day, useNativeNumerals)
    val monthStr = language.months.getOrElse(activeDateParts.month - 1) { "" }
    val yearStr = language.formatNumber(activeDateParts.year, useNativeNumerals)
    val vikramStr = language.formatNumber(activePanchang.vikramSamvat, useNativeNumerals)
    val sakaStr = language.formatNumber(activePanchang.sakaSamvat, useNativeNumerals)
    val regionalYearStr = if (activePanchang.regionalEraYear > 0) {
        language.formatNumber(activePanchang.regionalEraYear, useNativeNumerals)
    } else {
        language.formatNumber(
            regionalProfile.eraYearForDate(activeDateParts.year, activeDateParts.month, activeDateParts.day),
            useNativeNumerals
        )
    }
    val liveSnapshot = appAutoSyncState?.cachedSnapshot?.takeIf {
        it.languageCode.equals(language.code, ignoreCase = true)
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_panchang_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row: Panchang title + Audio Briefing + Wisdom + Live Search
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
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = strings.panchangTitle,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.panchangTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isSelectedDateSameAsToday || focusCurrentDateOnly) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.testTag("panchang_current_date_badge")
                                ) {
                                    Text(
                                        text = strings.today,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "$dayStr $monthStr $yearStr · ${activePanchang.hinduMasaName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val aiInsight = (aiDailyPanchangState as? AiDailyPanchangUiState.Success)?.details?.aiInsight
                            val speechText = PanchangSuiteEngine.buildAudioPanchangBriefingText(
                                panchang = activePanchang,
                                language = language,
                                almanacName = activeAlmanac.nativeName,
                                aiInsight = aiInsight
                            )
                            audioSpeaker.toggleSpeak(speechText, language.code)
                        },
                        modifier = Modifier.testTag("panchang_audio_briefing_button")
                    ) {
                        Icon(
                            imageVector = if (audioSpeaker.isSpeakingAudio) {
                                Icons.Rounded.StopCircle
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = dynamicStrings.audioBriefingDesc,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (onAskCulturalWisdom != null) {
                        TextButton(
                            onClick = onAskCulturalWisdom,
                            modifier = Modifier.testTag("panchang_cultural_wisdom_button")
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = dynamicStrings.culturalWisdomTitle,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(dynamicStrings.wisdomButtonLabel, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    TextButton(
                        onClick = onLiveSearchPanchang,
                        modifier = Modifier.testTag("live_search_day_button")
                    ) {
                        Icon(
                            Icons.Rounded.Public,
                            contentDescription = strings.liveSearchButton,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(strings.liveSearchButton, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Direct Selected-Date Stepper (< Prev Day | Selected Date & Vara | Today | Next Day >)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_panchang_date_stepper")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            focusCurrentDateOnly = false
                            onStepDateDays(-1)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("panchang_prev_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = traditionalLabels.prevDayLabel
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = "$dayStr $monthStr $yearStr",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${activePanchang.varaName} · ${activePanchang.pakshaName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!isSelectedDateSameAsToday || focusCurrentDateOnly) {
                        TextButton(
                            onClick = {
                                focusCurrentDateOnly = false
                                onJumpToToday()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("panchang_jump_today_button")
                        ) {
                            Text(
                                text = strings.today,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    FilledTonalIconButton(
                        onClick = {
                            focusCurrentDateOnly = false
                            onStepDateDays(1)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("panchang_next_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = traditionalLabels.nextDayLabel
                        )
                    }
                }
            }

            // Quick Language Selector (22 Official Indian Languages + English) + Date/Sunrise Mode Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { showCardLanguageDropdown = true }
                            .testTag("panchang_card_language_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = strings.switchLanguageLabel,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${language.nativeName} · ${language.englishName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = strings.otherLanguagesOption,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    LanguageSwitcherDropdownMenu(
                        expanded = showCardLanguageDropdown,
                        activeLanguage = language,
                        onDismiss = { showCardLanguageDropdown = false },
                        onSelectLanguage = onSelectLanguage,
                        onOpenOtherLanguages = onOpenAllLanguages
                    )
                }

                if (!isSelectedDateSameAsToday) {
                    FilterChip(
                        selected = focusCurrentDateOnly,
                        onClick = { focusCurrentDateOnly = true },
                        label = {
                            Text(
                                text = "${strings.today} (${formatText(currentDatePanchang.dateIso)})",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        modifier = Modifier.testTag("panchang_mode_current_date_chip")
                    )
                    FilterChip(
                        selected = !focusCurrentDateOnly,
                        onClick = { focusCurrentDateOnly = false },
                        label = {
                            Text(
                                text = I18nFormatter.formatShortDate(
                                    year = selectedDate.year,
                                    monthOneBased = selectedDate.month,
                                    day = selectedDate.day,
                                    language = language,
                                    useNativeNumerals = useNativeNumerals
                                ),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("panchang_mode_selected_date_chip")
                    )
                }

                FilterChip(
                    selected = !useLiveMomentMode,
                    onClick = { onToggleLiveMomentMode(false) },
                    label = {
                        Text(
                            text = "${traditionalLabels.udayaSunriseLabel} (${formatText(activePanchang.sunriseTime)})",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.WbTwilight,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    modifier = Modifier.testTag("panchang_anchor_udaya_chip")
                )

                FilterChip(
                    selected = useLiveMomentMode,
                    onClick = { onToggleLiveMomentMode(true) },
                    label = {
                        Text(
                            text = traditionalLabels.liveMomentLabel,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.CompassCalibration,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    modifier = Modifier.testTag("panchang_anchor_live_chip")
                )
            }

            // Location Accuracy Banner with Coordinates, GPS Detect & City/Meridian Selector
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLocationPickerDialog = true }
                    .testTag("panchang_location_chip")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                imageVector = if (activePanchang.isGpsLocation) {
                                    Icons.Rounded.MyLocation
                                } else {
                                    Icons.Rounded.LocationOn
                                },
                                contentDescription = strings.detectLocation,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = activePanchang.locationLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatText(activePanchang.coordinatesLabel)} · ${strings.sunriseLabel} ${formatText(activePanchang.sunriseTime)} · ${
                                        if (useLiveMomentMode) traditionalLabels.liveMomentLabel else traditionalLabels.udayaSunriseLabel
                                    }",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TextButton(
                                onClick = onRefreshLocation,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("panchang_gps_detect_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Detect GPS Location",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(dynamicStrings.gpsButtonLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            FilledTonalButton(
                                onClick = { showLocationPickerDialog = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("panchang_change_location_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EditLocationAlt,
                                    contentDescription = strings.changeCityLabel,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(strings.changeCityLabel, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Text(
                        text = "${regionalProfile.nativeEraName} $regionalYearStr · ${strings.vikramSamvatLabel} $vikramStr · ${strings.sakaLabel} $sakaStr",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Regional Almanac Tradition Strip
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (onOpenRegionalPanjika != null) {
                            Modifier.clickable { onOpenRegionalPanjika() }
                        } else {
                            Modifier
                        }
                    )
                    .testTag("panchang_regional_tradition_strip")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${activeAlmanac.nativeName} · ${regionalProfile.nativeCalendarTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (appAutoSyncState?.autoUpdateEnabled == true) {
                            Text(
                                text = if (appAutoSyncState.isDailySyncing) "Syncing…" else "Auto-Updated",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    Text(
                        text = liveSnapshot?.todayPanjikaSummary
                            ?: "${regionalProfile.monthSystem} · ${regionalProfile.almanacs.joinToString(" · ") { it.nativeName }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Four Core Panchang Limbs (Location-Anchored Astronomical Engine): Tithi, Nakshatra, Yoga, Karana
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.tithiLabel} · ${strings.nakshatraLabel} · ${strings.yogaLabel} · ${strings.karanaLabel}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "$dayStr $monthStr $yearStr",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            DailyPanchangLimbGrid(
                panchang = activePanchang,
                language = language,
                useNativeNumerals = useNativeNumerals,
                tithiLabel = strings.tithiLabel,
                nakshatraLabel = strings.nakshatraLabel,
                yogaLabel = strings.yogaLabel,
                karanaLabel = strings.karanaLabel
            )

            // Vedic Vara (Weekday), Ayana & Ritu (Season) Metadata Strip
            val vedicContextParts = listOfNotNull(
                activePanchang.varaName.takeIf { it.isNotBlank() }?.let {
                    if (activePanchang.varaLordName.isNotBlank()) {
                        "${traditionalLabels.varaLabel}: $it (${activePanchang.varaLordName})"
                    } else {
                        "${traditionalLabels.varaLabel}: $it"
                    }
                },
                activePanchang.ayanaName.takeIf { it.isNotBlank() }?.let {
                    "${traditionalLabels.ayanaLabel}: $it"
                },
                activePanchang.rituName.takeIf { it.isNotBlank() }?.let {
                    "${traditionalLabels.rituLabel}: $it"
                }
            )
            if (vedicContextParts.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("panchang_vedic_context_strip")
                ) {
                    Text(
                        text = vedicContextParts.joinToString("  ·  "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Solar Timings & Location-Accurate Localized Muhurat Windows (Abhijit Muhurat + Rahu Kaal highlighted)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SolarTimingTile(
                    icon = Icons.Rounded.WbSunny,
                    label = "${traditionalLabels.shubhBadge} · ${
                        TraditionalPanchangLocalization.timingTitle(language.code, PanchangTimingKind.ABHIJIT_MUHURAT)
                    }",
                    value = formatText(activePanchang.abhijitMuhurat),
                    highlightTone = TimingHighlightTone.AUSPICIOUS,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("panchang_abhijit_muhurat_tile")
                )
                SolarTimingTile(
                    icon = Icons.Rounded.WarningAmber,
                    label = "${traditionalLabels.ashubhBadge} · ${
                        TraditionalPanchangLocalization.timingTitle(language.code, PanchangTimingKind.RAHU_KAAL)
                    }",
                    value = formatText(activePanchang.rahuKaal),
                    highlightTone = TimingHighlightTone.CAUTION,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("panchang_rahu_kaal_tile")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SolarTimingTile(
                    icon = Icons.Rounded.WbTwilight,
                    label = "${strings.sunriseLabel} / ${strings.sunsetLabel}",
                    value = formatText("${activePanchang.sunriseTime} · ${activePanchang.sunsetTime}"),
                    modifier = Modifier.weight(1f)
                )
                SolarTimingTile(
                    icon = Icons.Rounded.WbSunny,
                    label = "${traditionalLabels.solarNoonLabel} · ${traditionalLabels.dayLengthLabel}",
                    value = if (activePanchang.solarNoonTime.isNotBlank() && activePanchang.dayLengthLabel.isNotBlank()) {
                        formatText("${activePanchang.solarNoonTime} · ${activePanchang.dayLengthLabel}")
                    } else {
                        formatText(activePanchang.abhijitMuhurat)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            MoonPhaseTelemetryStrip(
                panchang = activePanchang,
                formatText = formatText
            )

            if (activePanchang.brahmaMuhurta.isNotBlank() || activePanchang.yamagandaKaal.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (activePanchang.brahmaMuhurta.isNotBlank()) {
                        SolarTimingTile(
                            icon = Icons.Rounded.AutoAwesome,
                            label = TraditionalPanchangLocalization.timingTitle(language.code, PanchangTimingKind.BRAHMA_MUHURTA),
                            value = formatText(activePanchang.brahmaMuhurta),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (activePanchang.yamagandaKaal.isNotBlank()) {
                        SolarTimingTile(
                            icon = Icons.Rounded.Schedule,
                            label = TraditionalPanchangLocalization.timingTitle(language.code, PanchangTimingKind.YAMAGANDA_KAAL),
                            value = formatText(activePanchang.yamagandaKaal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (activePanchang.amritKaal.isNotBlank() || activePanchang.vijayMuhurat.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (activePanchang.amritKaal.isNotBlank()) {
                        SolarTimingTile(
                            icon = Icons.Rounded.Stars,
                            label = TraditionalPanchangLocalization.timingTitle(language.code, PanchangTimingKind.AMRIT_KAAL),
                            value = formatText(activePanchang.amritKaal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (activePanchang.vijayMuhurat.isNotBlank()) {
                        SolarTimingTile(
                            icon = Icons.Rounded.AutoGraph,
                            label = TraditionalPanchangLocalization.timingTitle(language.code, PanchangTimingKind.VIJAY_MUHURAT),
                            value = formatText(activePanchang.vijayMuhurat),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Daily Vedic Panchang Detail View (Rahu Kalam Spotlight + Daylight Timeline + Expandable 4-Limb Vedic Analysis)
            InlineDailyVedicPanchangDetailSection(
                panchang = activePanchang,
                language = language,
                useNativeNumerals = useNativeNumerals
            )

            // Launch Full Traditional Indian Panchang Patra View (5 Limbs + All Auspicious/Inauspicious Timings + 23 Languages)
            FilledTonalButton(
                onClick = { showTraditionalPanchangSheet = true },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_traditional_panchang_sheet_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = traditionalLabels.openFullViewLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // One-Tap High-DPI Daily Panchang Poster for WhatsApp & Social Sharing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val res = DailyPanchangPosterExporter.exportAndSharePoster(
                            context = context,
                            year = activeDateParts.year,
                            monthOneBased = activeDateParts.month,
                            day = activeDateParts.day,
                            panchang = activePanchang,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            almanacName = activeAlmanac.nativeName,
                            todayFestivals = todayFestivals,
                            activeChoghadiya = activeChoghadiya,
                            ultraHd4k = ultraHd4k.enabled,
                            preferWhatsApp = true
                        )
                        val toastMsg = res.getOrElse { it.localizedMessage ?: "Unable to prepare WhatsApp poster." }
                        Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("daily_panchang_share_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share Daily Panchang Poster on WhatsApp",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "WhatsApp Poster",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        val res = DailyPanchangPosterExporter.exportAndSharePoster(
                            context = context,
                            year = activeDateParts.year,
                            monthOneBased = activeDateParts.month,
                            day = activeDateParts.day,
                            panchang = activePanchang,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            almanacName = activeAlmanac.nativeName,
                            todayFestivals = todayFestivals,
                            activeChoghadiya = activeChoghadiya,
                            ultraHd4k = ultraHd4k.enabled,
                            preferWhatsApp = false
                        )
                        val toastMsg = res.getOrElse { it.localizedMessage ?: "Unable to prepare Panchang poster." }
                        Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("daily_panchang_share_poster_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share Daily Panchang Image Card",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (ultraHd4k.enabled) "Share 4K Poster" else "Share Poster",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // AI-Fetched Panchang (Tithi, Nakshatra, Yoga, Karana) for Active Selected Date
            AiTodayPanchangSection(
                state = aiDailyPanchangState,
                selectedDateIso = activePanchang.dateIso,
                selectedDateDisplay = "$dayStr $monthStr $yearStr",
                formatText = formatText,
                tithiLabel = strings.tithiLabel,
                nakshatraLabel = strings.nakshatraLabel,
                yogaLabel = strings.yogaLabel,
                karanaLabel = strings.karanaLabel,
                sunriseLabel = strings.sunriseLabel,
                sunsetLabel = strings.sunsetLabel,
                muhuratLabel = strings.muhuratLabel,
                rahuKaalLabel = strings.rahuKaalLabel,
                onRefresh = {
                    if (onFetchAiPanchangForDate != null) {
                        onFetchAiPanchangForDate(activeDateParts)
                    } else {
                        onFetchTodayAiPanchang()
                    }
                }
            )

            // 1-Tap Abhijit Muhurat Timed Push Alert Strip
            AbhijitMuhuratQuickPushStrip(
                abhijitWindowFormatted = formatText(activePanchang.abhijitMuhurat),
                abhijitPushEnabled = abhijitPushEnabled,
                leadMinutes = auspiciousPushLeadMinutes,
                isSendingTest = isSendingAbhijitPush,
                onToggleAbhijitPush = onToggleAbhijitPush,
                onSendTestPushNow = onTriggerAbhijitPushNow
            )

            // Daily WorkManager Panchang Highlights Notification Strip (Tithi & Nakshatra)
            Surface(
                color = if (dailyPanchangNotificationsEnabled) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_panchang_notification_strip")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (dailyPanchangNotificationsEnabled) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Rounded.NotificationsOff
                            },
                            contentDescription = "Daily Panchang Notification",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = if (dailyPanchangNotificationsEnabled) {
                                    "Daily Tithi & Nakshatra Alert · ${
                                        DailyPanchangNotificationScheduler.formatScheduleHourLabel(
                                            dailyPanchangNotificationHour
                                        )
                                    }"
                                } else {
                                    "Daily Tithi & Nakshatra Alert Paused"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${strings.tithiLabel}: ${activePanchang.tithiName} · ${strings.nakshatraLabel}: ${activePanchang.nakshatraName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TextButton(
                            onClick = onTriggerDailyPanchangNotificationNow,
                            enabled = !isSendingDailyPanchangNotification,
                            modifier = Modifier.testTag("daily_panchang_card_notify_now_button")
                        ) {
                            if (isSendingDailyPanchangNotification) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(
                                text = "Notify Now",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Switch(
                            checked = dailyPanchangNotificationsEnabled,
                            onCheckedChange = onToggleDailyPanchangNotifications,
                            modifier = Modifier.testTag("daily_panchang_card_notify_switch")
                        )
                    }
                }
            }

            // Quick 1-Tap Home Screen Panchang Widget Pin Strip
            val widgetContext = LocalContext.current
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_panchang_widget_strip")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = "Home Screen Panchang Widget",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Home Screen Panchang Widget",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pin today's Tithi, Nakshatra & Abhijit Muhurat to your home screen",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = {
                            PanchangAppWidgetProvider.refreshAllWidgets(widgetContext)
                            val pinned = PanchangAppWidgetProvider.requestPinWidget(widgetContext)
                            if (!pinned) {
                                Toast.makeText(
                                    widgetContext,
                                    "Long-press home screen -> Widgets -> Bharat Calendar to add Daily Panchang",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("daily_panchang_pin_widget_button")
                    ) {
                        Text(
                            text = "Add Widget",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showTraditionalPanchangSheet) {
        TraditionalPanchangBottomSheet(
            selectedDate = activeDateParts,
            panchang = activePanchang,
            language = language,
            useNativeNumerals = useNativeNumerals,
            regionalProfile = regionalProfile,
            activeAlmanac = activeAlmanac,
            useLiveMomentMode = useLiveMomentMode,
            onToggleLiveMomentMode = onToggleLiveMomentMode,
            onStepDateDays = { delta ->
                focusCurrentDateOnly = false
                onStepDateDays(delta)
            },
            onJumpToToday = {
                focusCurrentDateOnly = false
                onJumpToToday()
            },
            onSelectLanguage = onSelectLanguage,
            onOpenAllLanguages = onOpenAllLanguages,
            onOpenLocationPicker = { showLocationPickerDialog = true },
            onDismiss = { showTraditionalPanchangSheet = false }
        )
    }

    if (showLocationPickerDialog) {
        PanchangLocationPickerDialog(
            currentLocationLabel = activePanchang.locationLabel,
            currentCoordinatesLabel = activePanchang.coordinatesLabel,
            selectedState = selectedState,
            onDismiss = { showLocationPickerDialog = false },
            onDetectGpsLocation = {
                showLocationPickerDialog = false
                onRefreshLocation()
            },
            onSelectPreset = { preset ->
                showLocationPickerDialog = false
                onSelectLocationPreset(preset)
            },
            onApplyCustomCoordinates = { lat, lon, label, state ->
                showLocationPickerDialog = false
                onSetCustomLocation(lat, lon, label, state)
            }
        )
    }
}

@Composable
fun DailyPanchangLimbGrid(
    panchang: PanchangInfo,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    tithiLabel: String,
    nakshatraLabel: String,
    yogaLabel: String,
    karanaLabel: String,
    modifier: Modifier = Modifier
) {
    val traditionalLabels = remember(language.code) {
        TraditionalPanchangLocalization.labelsFor(language.code)
    }
    val formatText: (String) -> String = { raw ->
        language.formatDigitsInText(raw, useNativeNumerals)
    }
    val tithiNumberStr = language.formatNumber(panchang.tithiNumber, useNativeNumerals)
    val nakshatraPadaStr = language.formatNumber(panchang.nakshatraPada.coerceIn(1, 4), useNativeNumerals)
    val yogaNumStr = language.formatNumber((panchang.yogaIndex + 1).coerceIn(1, 27), useNativeNumerals)
    val karanaNumStr = language.formatNumber((panchang.karanaIndex + 1).coerceIn(1, 60), useNativeNumerals)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PanchangElementTile(
                icon = Icons.Rounded.Brightness3,
                label = tithiLabel,
                value = panchang.tithiName,
                supporting = "${panchang.pakshaName} ($tithiNumberStr)",
                transitionText = buildLimbTransitionLabel(
                    endTimeIst = formatText(panchang.tithiEndTimeIst),
                    nextName = panchang.nextTithiName,
                    uptoLabel = traditionalLabels.uptoLabel
                ),
                progressPercent = panchang.tithiProgressPercent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("panchang_tithi_tile")
            )
            PanchangElementTile(
                icon = Icons.Rounded.Stars,
                label = nakshatraLabel,
                value = panchang.nakshatraName,
                supporting = buildString {
                    append("${traditionalLabels.padaLabel} $nakshatraPadaStr")
                    if (panchang.moonRashiName.isNotBlank()) {
                        append(" · ${panchang.moonRashiName}")
                    } else {
                        append(" · ${panchang.hinduMasaName}")
                    }
                },
                transitionText = buildLimbTransitionLabel(
                    endTimeIst = formatText(panchang.nakshatraEndTimeIst),
                    nextName = panchang.nextNakshatraName,
                    uptoLabel = traditionalLabels.uptoLabel
                ),
                progressPercent = panchang.nakshatraProgressPercent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("panchang_nakshatra_tile")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PanchangElementTile(
                icon = Icons.Rounded.AutoGraph,
                label = yogaLabel,
                value = panchang.yogaName,
                supporting = buildString {
                    append("$yogaLabel #$yogaNumStr")
                    if (panchang.sunRashiName.isNotBlank()) {
                        append(" · ${traditionalLabels.sunSignLabel}: ${panchang.sunRashiName}")
                    }
                },
                transitionText = buildLimbTransitionLabel(
                    endTimeIst = formatText(panchang.yogaEndTimeIst),
                    nextName = panchang.nextYogaName,
                    uptoLabel = traditionalLabels.uptoLabel
                ),
                progressPercent = panchang.yogaProgressPercent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("panchang_yoga_tile")
            )
            PanchangElementTile(
                icon = Icons.Rounded.Schedule,
                label = karanaLabel,
                value = panchang.karanaName,
                supporting = "$karanaLabel #$karanaNumStr · ${panchang.hinduMasaName}",
                transitionText = buildLimbTransitionLabel(
                    endTimeIst = formatText(panchang.karanaEndTimeIst),
                    nextName = panchang.nextKaranaName,
                    uptoLabel = traditionalLabels.uptoLabel
                ),
                progressPercent = panchang.karanaProgressPercent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("panchang_karana_tile")
            )
        }
    }
}

private fun buildLimbTransitionLabel(
    endTimeIst: String,
    nextName: String,
    uptoLabel: String = "upto"
): String? {
    if (endTimeIst.isBlank() && nextName.isBlank()) return null
    return buildString {
        if (endTimeIst.isNotBlank()) {
            append("$uptoLabel $endTimeIst")
        }
        if (nextName.isNotBlank()) {
            if (isNotEmpty()) append(" → ")
            append(nextName)
        }
    }
}

@Composable
fun PanchangLocationPickerDialog(
    currentLocationLabel: String,
    currentCoordinatesLabel: String,
    selectedState: IndianState,
    onDismiss: () -> Unit,
    onDetectGpsLocation: () -> Unit,
    onSelectPreset: (PanchangLocationPreset) -> Unit,
    onApplyCustomCoordinates: (Double, Double, String, IndianState) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterToSelectedState by remember { mutableStateOf(false) }
    var showCustomCoordinateForm by remember { mutableStateOf(false) }
    var customCityLabel by remember { mutableStateOf(selectedState.displayName) }
    var customLatInput by remember { mutableStateOf("%.4f".format(java.util.Locale.US, selectedState.centerLat)) }
    var customLonInput by remember { mutableStateOf("%.4f".format(java.util.Locale.US, selectedState.centerLon)) }
    var customCoordError by remember { mutableStateOf<String?>(null) }

    val matchingPresets = remember(searchQuery, filterToSelectedState, selectedState) {
        val base = if (filterToSelectedState && selectedState != IndianState.ALL_INDIA) {
            PanchangLocationCatalog.presetsForState(selectedState)
        } else {
            PanchangLocationCatalog.allPresets
        }
        if (searchQuery.isBlank()) {
            base
        } else {
            val q = searchQuery.trim()
            base.filter {
                it.cityName.contains(q, ignoreCase = true) ||
                    it.state.displayName.contains(q, ignoreCase = true) ||
                    it.regionNote.contains(q, ignoreCase = true)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Select Panchang Location",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Active: $currentLocationLabel ($currentCoordinatesLabel)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("panchang_location_picker_dialog"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onDetectGpsLocation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("panchang_dialog_gps_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Use Live Device GPS Coordinates")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !filterToSelectedState && !showCustomCoordinateForm,
                        onClick = {
                            filterToSelectedState = false
                            showCustomCoordinateForm = false
                        },
                        label = { Text("All Cities (${PanchangLocationCatalog.allPresets.size})") },
                        modifier = Modifier.testTag("panchang_dialog_all_cities_chip")
                    )
                    if (selectedState != IndianState.ALL_INDIA) {
                        FilterChip(
                            selected = filterToSelectedState && !showCustomCoordinateForm,
                            onClick = {
                                filterToSelectedState = true
                                showCustomCoordinateForm = false
                            },
                            label = { Text(selectedState.displayName) },
                            modifier = Modifier.testTag("panchang_dialog_state_cities_chip")
                        )
                    }
                    FilterChip(
                        selected = showCustomCoordinateForm,
                        onClick = { showCustomCoordinateForm = !showCustomCoordinateForm },
                        label = { Text("Custom Lat / Lon") },
                        modifier = Modifier.testTag("panchang_dialog_custom_coords_chip")
                    )
                }

                if (showCustomCoordinateForm) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = customCityLabel,
                            onValueChange = { customCityLabel = it },
                            label = { Text("City / Locality Label") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("panchang_custom_city_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customLatInput,
                                onValueChange = {
                                    customLatInput = it
                                    customCoordError = null
                                },
                                label = { Text("Latitude (°N)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("panchang_custom_lat_input")
                            )
                            OutlinedTextField(
                                value = customLonInput,
                                onValueChange = {
                                    customLonInput = it
                                    customCoordError = null
                                },
                                label = { Text("Longitude (°E)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("panchang_custom_lon_input")
                            )
                        }
                        if (!customCoordError.isNullOrBlank()) {
                            Text(
                                text = customCoordError.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = {
                                val lat = customLatInput.trim().toDoubleOrNull()
                                val lon = customLonInput.trim().toDoubleOrNull()
                                if (lat == null || lon == null || lat !in 6.0..38.0 || lon !in 67.0..98.0) {
                                    customCoordError = "Enter valid Indian coordinates (Lat 6°..38°N, Lon 67°..98°E)"
                                } else {
                                    onApplyCustomCoordinates(lat, lon, customCityLabel, selectedState)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("panchang_apply_custom_coords_button")
                        ) {
                            Text("Apply Custom Coordinates")
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search city, state, or meridian (e.g. Ujjain, Puri)…") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null)
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("panchang_location_search_input")
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(matchingPresets, key = { it.id }) { preset ->
                            val isSelected = currentLocationLabel.contains(preset.cityName, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectPreset(preset) }
                                    .testTag("panchang_preset_${preset.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${preset.cityName} · ${preset.state.displayName}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${preset.coordinatesBadge} · ${preset.regionNote}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun AiTodayPanchangSection(
    state: AiDailyPanchangUiState,
    selectedDateIso: String,
    selectedDateDisplay: String,
    formatText: (String) -> String,
    tithiLabel: String,
    nakshatraLabel: String,
    yogaLabel: String,
    karanaLabel: String,
    sunriseLabel: String,
    sunsetLabel: String,
    muhuratLabel: String,
    rahuKaalLabel: String,
    onRefresh: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_daily_panchang_section")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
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
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "AI Panchang · $selectedDateDisplay",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitle = when (state) {
                            is AiDailyPanchangUiState.Success ->
                                "${formatText(state.details.dateIso)} · ${state.details.hinduMasa.ifBlank { state.details.almanacName }}"
                            is AiDailyPanchangUiState.Loading ->
                                "Fetching live details for $selectedDateDisplay…"
                            is AiDailyPanchangUiState.Error ->
                                "Unable to load AI Panchang"
                            AiDailyPanchangUiState.Idle ->
                                "$tithiLabel · $nakshatraLabel · $yogaLabel · $karanaLabel"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onRefresh,
                    enabled = state !is AiDailyPanchangUiState.Loading,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("fetch_ai_panchang_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh AI Panchang for $selectedDateDisplay",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            when (state) {
                AiDailyPanchangUiState.Idle -> {
                    OutlinedButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fetch_ai_panchang_cta")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Fetch $tithiLabel, $nakshatraLabel, $yogaLabel & $karanaLabel",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                AiDailyPanchangUiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("ai_daily_panchang_loading"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Fetching $selectedDateDisplay $tithiLabel, $nakshatraLabel, $yogaLabel & $karanaLabel with AI…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is AiDailyPanchangUiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_daily_panchang_error")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onRefresh,
                                modifier = Modifier.testTag("retry_ai_panchang_button")
                            ) {
                                Text("Retry", color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }
                }

                is AiDailyPanchangUiState.Success -> {
                    val details = state.details
                    if (details.dateIso != selectedDateIso) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Showing ${formatText(details.dateIso)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = onRefresh,
                                    modifier = Modifier.testTag("fetch_ai_panchang_selected_date_button")
                                ) {
                                    Text("Load $selectedDateDisplay", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PanchangElementTile(
                            icon = Icons.Rounded.Brightness3,
                            label = tithiLabel,
                            value = details.tithi,
                            supporting = details.paksha.ifBlank { null },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_panchang_tithi_tile")
                        )
                        PanchangElementTile(
                            icon = Icons.Rounded.Stars,
                            label = nakshatraLabel,
                            value = details.nakshatra,
                            supporting = details.hinduMasa.ifBlank { null },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_panchang_nakshatra_tile")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PanchangElementTile(
                            icon = Icons.Rounded.AutoGraph,
                            label = yogaLabel,
                            value = details.yoga,
                            supporting = null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_panchang_yoga_tile")
                        )
                        PanchangElementTile(
                            icon = Icons.Rounded.Schedule,
                            label = karanaLabel,
                            value = details.karana,
                            supporting = null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_panchang_karana_tile")
                        )
                    }

                    val sunLine = listOfNotNull(
                        details.sunriseTime.takeIf { it.isNotBlank() }?.let { "$sunriseLabel: $it" },
                        details.sunsetTime.takeIf { it.isNotBlank() }?.let { "$sunsetLabel: $it" }
                    ).joinToString(" · ")
                    val muhuratLine = listOfNotNull(
                        details.abhijitMuhurat.takeIf { it.isNotBlank() }?.let { "$muhuratLabel: $it" },
                        details.rahuKaal.takeIf { it.isNotBlank() }?.let { "$rahuKaalLabel: $it" }
                    ).joinToString(" · ")

                    if (sunLine.isNotBlank() || muhuratLine.isNotBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (sunLine.isNotBlank()) {
                                Text(
                                    text = sunLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (muhuratLine.isNotBlank()) {
                                Text(
                                    text = muhuratLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (details.aiInsight.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = details.aiInsight,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanchangElementTile(
    icon: ImageVector,
    label: String,
    value: String,
    supporting: String?,
    transitionText: String? = null,
    progressPercent: Int = 0,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = modifier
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (progressPercent > 0) {
                    Text(
                        text = "$progressPercent%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!supporting.isNullOrBlank()) {
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!transitionText.isNullOrBlank()) {
                Text(
                    text = transitionText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (progressPercent > 0) {
                LinearProgressIndicator(
                    progress = { (progressPercent.coerceIn(1, 99)) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
        }
    }
}

private enum class TimingHighlightTone {
    NEUTRAL,
    AUSPICIOUS,
    CAUTION
}

@Composable
private fun SolarTimingTile(
    icon: ImageVector,
    label: String,
    value: String,
    highlightTone: TimingHighlightTone = TimingHighlightTone.NEUTRAL,
    modifier: Modifier = Modifier
) {
    val containerColor = when (highlightTone) {
        TimingHighlightTone.AUSPICIOUS -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        TimingHighlightTone.CAUTION -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f)
        TimingHighlightTone.NEUTRAL -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val borderColor = when (highlightTone) {
        TimingHighlightTone.AUSPICIOUS -> MaterialTheme.colorScheme.primary.copy(alpha = 0.40f)
        TimingHighlightTone.CAUTION -> MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
        TimingHighlightTone.NEUTRAL -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    }
    val iconTint = when (highlightTone) {
        TimingHighlightTone.AUSPICIOUS -> MaterialTheme.colorScheme.primary
        TimingHighlightTone.CAUTION -> MaterialTheme.colorScheme.error
        TimingHighlightTone.NEUTRAL -> MaterialTheme.colorScheme.secondary
    }
    val labelColor = when (highlightTone) {
        TimingHighlightTone.AUSPICIOUS -> MaterialTheme.colorScheme.primary
        TimingHighlightTone.CAUTION -> MaterialTheme.colorScheme.error
        TimingHighlightTone.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(17.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (highlightTone == TimingHighlightTone.NEUTRAL) FontWeight.Normal else FontWeight.SemiBold,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
