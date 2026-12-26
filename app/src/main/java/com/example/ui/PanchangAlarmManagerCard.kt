package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.notifications.PanchangAlarmEngine
import com.example.notifications.PanchangAlarmPreferences
import com.example.notifications.PanchangAlarmType
import com.example.notifications.ScheduledPanchangAlarm

/**
 * Material 3 control card for the local AlarmManager scheduler covering:
 * - Daily Vedic Panchang morning briefing
 * - Local Sunrise (Suryodaya) alert
 * - Local Sunset (Suryast / Sandhya) alert with configurable lead time
 * - Festival Fast / Vrat alerts (Ekadashi, Pradosh, Sankashti, Purnima, Amavasya, Navratri)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PanchangAlarmManagerCard(
    alarmPrefs: PanchangAlarmPreferences,
    upcomingAlarms: List<ScheduledPanchangAlarm>,
    locationLabel: String,
    languageNativeName: String,
    onUpdatePrefs: (PanchangAlarmPreferences) -> Unit,
    onTestAlarm: (PanchangAlarmType) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("panchang_alarm_manager_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = "Local Panchang Alarms",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Local Vedic Alarms & Fasting Alerts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "On-device AlarmManager alerts calibrated to $locationLabel in $languageNativeName. Auto-reschedules on reboot & timezone change.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            AlarmToggleRow(
                icon = Icons.Rounded.NotificationsActive,
                iconDescription = "Daily Vedic Panchang Alarm",
                title = "Daily Vedic Panchang Briefing",
                subtitle = "Morning Tithi, Nakshatra, Yoga, Rahu Kaal & Abhijit Muhurat at ${
                    PanchangAlarmEngine.formatHourMinuteLabel(
                        alarmPrefs.dailyPanchangHour,
                        alarmPrefs.dailyPanchangMinute
                    )
                }",
                checked = alarmPrefs.dailyPanchangEnabled,
                switchTestTag = "alarm_daily_panchang_switch",
                onCheckedChange = { enabled ->
                    onUpdatePrefs(alarmPrefs.copy(dailyPanchangEnabled = enabled))
                }
            )

            if (alarmPrefs.dailyPanchangEnabled) {
                Text(
                    text = "Morning Briefing Time",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PanchangAlarmPreferences.ALLOWED_MORNING_HOURS.forEach { hour ->
                        FilterChip(
                            selected = alarmPrefs.dailyPanchangHour == hour,
                            onClick = { onUpdatePrefs(alarmPrefs.copy(dailyPanchangHour = hour)) },
                            label = {
                                Text(PanchangAlarmEngine.formatHourMinuteLabel(hour, alarmPrefs.dailyPanchangMinute))
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("alarm_morning_hour_chip_$hour")
                        )
                    }
                }
            }

            AlarmToggleRow(
                icon = Icons.Rounded.WbSunny,
                iconDescription = "Sunrise Alert",
                title = "Sunrise (Suryodaya) Alert",
                subtitle = "Daily local dawn alert for Surya Arghya & Brahma Muhurta completion",
                checked = alarmPrefs.sunriseEnabled,
                switchTestTag = "alarm_sunrise_switch",
                onCheckedChange = { enabled ->
                    onUpdatePrefs(alarmPrefs.copy(sunriseEnabled = enabled))
                }
            )

            AlarmToggleRow(
                icon = Icons.Rounded.WbTwilight,
                iconDescription = "Sunset Alert",
                title = "Sunset (Suryast / Sandhya) Alert",
                subtitle = "Evening Sandhya Deepam, Godhuli & Aarti timing alert",
                checked = alarmPrefs.sunsetEnabled,
                switchTestTag = "alarm_sunset_switch",
                onCheckedChange = { enabled ->
                    onUpdatePrefs(alarmPrefs.copy(sunsetEnabled = enabled))
                }
            )

            if (alarmPrefs.sunriseEnabled || alarmPrefs.sunsetEnabled) {
                Text(
                    text = "Sunrise / Sunset Heads-Up Lead Time",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PanchangAlarmPreferences.ALLOWED_LEAD_MINUTES.forEach { mins ->
                        FilterChip(
                            selected = alarmPrefs.sunLeadMinutes == mins,
                            onClick = { onUpdatePrefs(alarmPrefs.copy(sunLeadMinutes = mins)) },
                            label = {
                                Text(if (mins == 0) "Exact time" else "$mins min before")
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("alarm_sun_lead_chip_$mins")
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            AlarmToggleRow(
                icon = Icons.Rounded.EventAvailable,
                iconDescription = "Festival Fast Vrat Alerts",
                title = "Festival Fast (Vrat) Alarms",
                subtitle = "Ekadashi, Pradosh, Sankashti, Purnima, Amavasya, Karwa Chauth & Navratri fasting reminders",
                checked = alarmPrefs.vratFastEnabled,
                switchTestTag = "alarm_vrat_fast_switch",
                onCheckedChange = { enabled ->
                    onUpdatePrefs(alarmPrefs.copy(vratFastEnabled = enabled))
                }
            )

            if (alarmPrefs.vratFastEnabled) {
                AlarmToggleRow(
                    icon = Icons.Rounded.Bedtime,
                    iconDescription = "Evening Before Vrat Prep",
                    title = "Evening-Before Prep Reminder",
                    subtitle = "Alerts at ${PanchangAlarmEngine.formatHourMinuteLabel(alarmPrefs.vratEveningHour, 0)} the night before any fast",
                    checked = alarmPrefs.vratEveningBeforeEnabled,
                    switchTestTag = "alarm_vrat_eve_switch",
                    onCheckedChange = { enabled ->
                        onUpdatePrefs(alarmPrefs.copy(vratEveningBeforeEnabled = enabled))
                    }
                )
            }

            if (upcomingAlarms.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Text(
                    text = "Next Scheduled Alarms (${upcomingAlarms.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("panchang_alarm_queue_list")
                ) {
                    upcomingAlarms.forEach { alarm ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = alarm.type.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = alarm.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = alarm.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = alarm.badgeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = { onTestAlarm(PanchangAlarmType.SUNRISE) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("test_sunrise_alarm_button")
                ) {
                    Icon(Icons.Rounded.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Sunrise")
                }
                FilledTonalButton(
                    onClick = { onTestAlarm(PanchangAlarmType.FESTIVAL_FAST) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("test_vrat_alarm_button")
                ) {
                    Icon(Icons.Rounded.EventAvailable, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Vrat Fast")
                }
            }
        }
    }
}

@Composable
private fun AlarmToggleRow(
    icon: ImageVector,
    iconDescription: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    switchTestTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = iconDescription,
                tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(switchTestTag)
        )
    }
}
