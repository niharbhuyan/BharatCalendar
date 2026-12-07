package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.AppAutoSyncState
import com.example.data.panchang.PanchangSuiteEngine
import com.example.data.panchang.RegionalAlmanacEdition
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.data.panchang.RegionalPanjikaProfile
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.notifications.DailyPanchangNotificationScheduler
import com.example.viewmodel.AiDailyPanchangUiState
import com.example.viewmodel.CalendarDate

@Composable
fun DailyPanchangCard(
    selectedDate: CalendarDate,
    panchang: PanchangInfo,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onRefreshLocation: () -> Unit,
    onLiveSearchPanchang: () -> Unit,
    regionalProfile: RegionalPanjikaProfile = RegionalPanjikaCatalog.forLanguage(language.code),
    activeAlmanac: RegionalAlmanacEdition = regionalProfile.almanacs.first(),
    appAutoSyncState: AppAutoSyncState? = null,
    onOpenRegionalPanjika: (() -> Unit)? = null,
    onAskCulturalWisdom: (() -> Unit)? = null,
    aiDailyPanchangState: AiDailyPanchangUiState = AiDailyPanchangUiState.Idle,
    onFetchTodayAiPanchang: () -> Unit = {},
    dailyPanchangNotificationsEnabled: Boolean = true,
    dailyPanchangNotificationHour: Int = 6,
    isSendingDailyPanchangNotification: Boolean = false,
    onToggleDailyPanchangNotifications: (Boolean) -> Unit = {},
    onTriggerDailyPanchangNotificationNow: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalCalendarStrings.current
    val audioSpeaker = rememberPanchangAudioSpeaker()
    val dayStr = language.formatNumber(selectedDate.day, useNativeNumerals)
    val monthStr = language.months.getOrElse(selectedDate.month - 1) { "" }
    val yearStr = language.formatNumber(selectedDate.year, useNativeNumerals)
    val vikramStr = language.formatNumber(panchang.vikramSamvat, useNativeNumerals)
    val sakaStr = language.formatNumber(panchang.sakaSamvat, useNativeNumerals)
    val regionalYearStr = if (panchang.regionalEraYear > 0) {
        language.formatNumber(panchang.regionalEraYear, useNativeNumerals)
    } else {
        language.formatNumber(
            regionalProfile.eraYearForDate(selectedDate.year, selectedDate.month, selectedDate.day),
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
            // Header row: Panchang title + Live Search button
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
                        Text(
                            text = strings.panchangTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$dayStr $monthStr $yearStr · ${panchang.hinduMasaName}",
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
                                panchang = panchang,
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
                            contentDescription = "Listen to Audio Panchang Briefing",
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
                                contentDescription = "Cultural Wisdom",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Wisdom", style = MaterialTheme.typography.labelMedium)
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

            // Location & Samvat Context Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clickable { onRefreshLocation() }
                        .testTag("panchang_location_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (panchang.isGpsLocation) {
                                Icons.Rounded.MyLocation
                            } else {
                                Icons.Rounded.LocationOn
                            },
                            contentDescription = strings.detectLocation,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = panchang.locationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "${regionalProfile.nativeEraName} $regionalYearStr · ${strings.vikramSamvatLabel} $vikramStr · ${strings.sakaLabel} $sakaStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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

            // AI-Fetched Today's Panchang (Tithi, Nakshatra, Yoga, Karana) for Current Date
            AiTodayPanchangSection(
                state = aiDailyPanchangState,
                tithiLabel = strings.tithiLabel,
                nakshatraLabel = strings.nakshatraLabel,
                yogaLabel = strings.yogaLabel,
                karanaLabel = strings.karanaLabel,
                sunriseLabel = strings.sunriseLabel,
                sunsetLabel = strings.sunsetLabel,
                muhuratLabel = strings.muhuratLabel,
                rahuKaalLabel = strings.rahuKaalLabel,
                onRefresh = onFetchTodayAiPanchang
            )

            // Four Core Panchang Limbs (Astronomical Engine for Selected Date): Tithi, Nakshatra, Yoga, Karana
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PanchangElementTile(
                    icon = Icons.Rounded.Brightness3,
                    label = strings.tithiLabel,
                    value = panchang.tithiName,
                    supporting = "${panchang.pakshaName} (${language.formatNumber(panchang.tithiNumber, useNativeNumerals)})",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("panchang_tithi_tile")
                )
                PanchangElementTile(
                    icon = Icons.Rounded.Stars,
                    label = strings.nakshatraLabel,
                    value = panchang.nakshatraName,
                    supporting = panchang.hinduMasaName,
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
                    label = strings.yogaLabel,
                    value = panchang.yogaName,
                    supporting = null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("panchang_yoga_tile")
                )
                PanchangElementTile(
                    icon = Icons.Rounded.Schedule,
                    label = strings.karanaLabel,
                    value = panchang.karanaName,
                    supporting = null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("panchang_karana_tile")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Solar Timings & Muhurat Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SolarTimingTile(
                    icon = Icons.Rounded.WbTwilight,
                    label = "${strings.sunriseLabel} / ${strings.sunsetLabel}",
                    value = "${panchang.sunriseTime} · ${panchang.sunsetTime}",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SolarTimingTile(
                    icon = Icons.Rounded.WbSunny,
                    label = strings.muhuratLabel,
                    value = panchang.abhijitMuhurat,
                    modifier = Modifier.weight(1f)
                )
                SolarTimingTile(
                    icon = Icons.Rounded.NightsStay,
                    label = strings.rahuKaalLabel,
                    value = panchang.rahuKaal,
                    modifier = Modifier.weight(1f)
                )
            }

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
                                text = "${strings.tithiLabel}: ${panchang.tithiName} · ${strings.nakshatraLabel}: ${panchang.nakshatraName}",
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
        }
    }
}

@Composable
private fun AiTodayPanchangSection(
    state: AiDailyPanchangUiState,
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
                            text = "Today's AI Panchang",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val subtitle = when (state) {
                            is AiDailyPanchangUiState.Success ->
                                "${state.details.dateIso} · ${state.details.hinduMasa.ifBlank { state.details.almanacName }}"
                            is AiDailyPanchangUiState.Loading ->
                                "Fetching live details for today…"
                            is AiDailyPanchangUiState.Error ->
                                "Unable to load AI Panchang"
                            AiDailyPanchangUiState.Idle ->
                                "Tithi · Nakshatra · Yoga · Karana"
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
                        contentDescription = "Refresh Today's AI Panchang",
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
                        Text("Fetch Today's Tithi, Nakshatra, Yoga & Karana")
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
                            text = "Fetching today's Tithi, Nakshatra, Yoga & Karana with AI…",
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
            verticalArrangement = Arrangement.spacedBy(3.dp)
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
        }
    }
}

@Composable
private fun SolarTimingTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
