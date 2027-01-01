package com.example.ui

import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.holidays.CulturalSignificance
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayLocalizationCatalog
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.IndianState
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguage
import com.example.localization.LocalDynamicAppStrings
import java.util.Locale

internal fun formatNotificationTimeLocalized(
    hourOfDay: Int,
    minute: Int,
    language: IndianLanguage,
    useNativeNumerals: Boolean
): String {
    val safeHour = hourOfDay.coerceIn(0, 23)
    val safeMin = minute.coerceIn(0, 59)
    val isPm = safeHour >= 12
    val hour12 = when {
        safeHour == 0 -> 12
        safeHour > 12 -> safeHour - 12
        else -> safeHour
    }
    val raw = String.format(Locale.US, "%d:%02d %s", hour12, safeMin, if (isPm) "PM" else "AM")
    return TraditionalPanchangLocalization.localizeTimeText(
        rawTime = raw,
        languageCode = language.code,
        useNativeDigits = useNativeNumerals,
        digitsFormatter = language::formatDigitsInText
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UpcomingHolidayAlertsCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    selectedState: IndianState,
    notificationsEnabled: Boolean,
    notificationLeadDays: Int,
    notificationHour: Int,
    notificationMinute: Int,
    regionalOnlyAlerts: Boolean,
    notificationReligions: Set<HolidayReligion>,
    notificationSignificances: Set<CulturalSignificance>,
    mutedHolidaysCount: Int,
    isCheckingAlerts: Boolean,
    nextUpcomingFestival: HolidayDatabase.UpcomingHoliday?,
    onToggleNotifications: (Boolean) -> Unit,
    onSelectLeadDays: (Int) -> Unit,
    onSelectTime: (Int, Int) -> Unit,
    onToggleRegionalOnly: (Boolean) -> Unit,
    onToggleReligion: (HolidayReligion) -> Unit,
    onSetReligions: (Set<HolidayReligion>) -> Unit,
    onToggleSignificance: (CulturalSignificance) -> Unit,
    onSetSignificances: (Set<CulturalSignificance>) -> Unit,
    onUnmuteAll: () -> Unit,
    onCheckAlertsNow: () -> Unit,
    initiallyExpanded: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dynamicStrings = LocalDynamicAppStrings.current
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }

    val formattedTime = remember(notificationHour, notificationMinute, language.code, useNativeNumerals) {
        formatNotificationTimeLocalized(notificationHour, notificationMinute, language, useNativeNumerals)
    }

    val presetTimes = remember {
        listOf(
            6 to 0,
            7 to 30,
            9 to 0,
            18 to 0,
            20 to 0
        )
    }

    val leadDayOptions = remember { listOf(0, 1, 2, 3, 7, 14) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(
            1.dp,
            if (notificationsEnabled) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("upcoming_holiday_alerts_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .testTag("upcoming_holiday_alerts_header"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (notificationsEnabled) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (notificationsEnabled) {
                                    Icons.Rounded.NotificationsActive
                                } else {
                                    Icons.Rounded.NotificationsOff
                                },
                                contentDescription = dynamicStrings.upcomingAlertsTitle,
                                tint = if (notificationsEnabled) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = dynamicStrings.upcomingAlertsTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val leadStr = language.formatNumber(notificationLeadDays, useNativeNumerals)
                        val scopeLabel = if (regionalOnlyAlerts) selectedState.displayName else "Pan-India & ${selectedState.displayName}"
                        Text(
                            text = if (notificationsEnabled) {
                                "$formattedTime · ${leadStr}d lead · $scopeLabel"
                            } else {
                                "Alerts paused · Tap to customize (${language.nativeName})"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = onToggleNotifications,
                        modifier = Modifier.testTag("festivals_alerts_master_switch")
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Collapse alert settings" else "Expand alert settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }
            }

            if (nextUpcomingFestival != null) {
                val title = nextUpcomingFestival.holiday.localizedTitle(language.code)
                val religionLabel = nextUpcomingFestival.holiday.religion.localizedLabel(language.code)
                val countdown = I18nFormatter.formatRelativeDays(
                    daysUntil = nextUpcomingFestival.daysUntil,
                    language = language,
                    useNativeNumerals = useNativeNumerals
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upcoming_holiday_alert_preview")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Next alert · $religionLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = nextUpcomingFestival.holiday.localizedFormattedDate(language, useNativeNumerals),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = countdown,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    Text(
                        text = dynamicStrings.alertLeadWindowLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        leadDayOptions.forEach { days ->
                            val label = if (days == 0) {
                                "Same day"
                            } else {
                                "${language.formatNumber(days, useNativeNumerals)}d before"
                            }
                            FilterChip(
                                selected = notificationLeadDays == days,
                                onClick = { onSelectLeadDays(days) },
                                label = { Text(label) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festivals_alert_lead_chip_$days")
                            )
                        }
                    }

                    Text(
                        text = "Daily reminder time",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        presetTimes.forEach { (hour, min) ->
                            val isSelected = notificationHour == hour && notificationMinute == min
                            val label = formatNotificationTimeLocalized(hour, min, language, useNativeNumerals)
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectTime(hour, min) },
                                label = { Text(label) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festivals_alert_time_chip_${hour}_$min")
                            )
                        }
                        FilterChip(
                            selected = presetTimes.none { it.first == notificationHour && it.second == notificationMinute },
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, pickedHour, pickedMinute ->
                                        onSelectTime(pickedHour.coerceIn(4, 21), pickedMinute)
                                    },
                                    notificationHour,
                                    notificationMinute,
                                    false
                                ).show()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.AccessTime,
                                    contentDescription = "Pick custom alert time",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Custom ($formattedTime)") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("festivals_alert_custom_time_button")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Regional state holidays only",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedState == IndianState.ALL_INDIA) {
                                    "Pick a specific state to prioritize local festivals."
                                } else {
                                    "Prioritize ${selectedState.displayName} observances."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = regionalOnlyAlerts,
                            onCheckedChange = onToggleRegionalOnly,
                            modifier = Modifier.testTag("festivals_alerts_regional_only_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Holiday categories",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (notificationSignificances.size < CulturalSignificance.entries.size) {
                            TextButton(
                                onClick = { onSetSignificances(CulturalSignificance.entries.toSet()) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festivals_alert_all_categories_button")
                            ) {
                                Text("Select all")
                            }
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CulturalSignificance.entries.forEach { sig ->
                            val selected = sig in notificationSignificances
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleSignificance(sig) },
                                label = {
                                    Text(HolidayLocalizationCatalog.localizedSignificanceLabel(sig, language.code))
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festivals_alert_sig_chip_${sig.name.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Faith & calendar traditions",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (notificationReligions.size < HolidayReligion.entries.size) {
                            TextButton(
                                onClick = { onSetReligions(HolidayReligion.entries.toSet()) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festivals_alert_all_religions_button")
                            ) {
                                Text(dynamicStrings.allCalendarsLabel)
                            }
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        HolidayReligion.entries.forEach { religion ->
                            val selected = religion in notificationReligions
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleReligion(religion) },
                                label = { Text(religion.localizedLabel(language.code)) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("festivals_alert_religion_chip_${religion.name.lowercase()}")
                            )
                        }
                    }

                    if (mutedHolidaysCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${language.formatNumber(mutedHolidaysCount, useNativeNumerals)} holidays muted",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = onUnmuteAll,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("festivals_alert_unmute_all_button")
                                ) {
                                    Text("Unmute all")
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onCheckAlertsNow,
                        enabled = !isCheckingAlerts,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("festivals_check_alerts_now_button")
                    ) {
                        if (isCheckingAlerts) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Check upcoming holiday alerts now")
                    }
                }
            }
        }
    }
}
