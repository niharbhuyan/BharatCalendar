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
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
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

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sandhya Vandanam, Ekadashi & Pradosham",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Location & sunrise-calibrated daily Gayatri & vrat reminders",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                val allEnabled = alarmPrefs.pratahSandhyaEnabled &&
                    alarmPrefs.madhyahnaSandhyaEnabled &&
                    alarmPrefs.sayamSandhyaEnabled &&
                    alarmPrefs.ekadashiReminderEnabled &&
                    alarmPrefs.pradoshamReminderEnabled
                FilterChip(
                    selected = allEnabled,
                    onClick = {
                        val next = !allEnabled
                        onUpdatePrefs(
                            alarmPrefs.copy(
                                pratahSandhyaEnabled = next,
                                madhyahnaSandhyaEnabled = next,
                                sayamSandhyaEnabled = next,
                                ekadashiReminderEnabled = next,
                                pradoshamReminderEnabled = next
                            )
                        )
                    },
                    label = { Text(if (allEnabled) "All On" else "Enable All") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("alarm_enable_all_sandhya_vrat_chip")
                )
            }

            AlarmToggleRow(
                icon = Icons.Rounded.SelfImprovement,
                iconDescription = "Pratah Sandhya Vandanam",
                title = "Pratah Sandhya (Morning)",
                subtitle = "Triggered relative to local sunrise (Suryodaya) for morning Gayatri Japa & Arghya",
                checked = alarmPrefs.pratahSandhyaEnabled,
                switchTestTag = "alarm_pratah_sandhya_switch",
                onCheckedChange = { enabled ->
                    onUpdatePrefs(alarmPrefs.copy(pratahSandhyaEnabled = enabled))
                }
            )

            AlarmToggleRow(
                icon = Icons.Rounded.WbSunny,
                iconDescription = "Madhyahna Sandhya Vandanam",
                title = "Madhyahna Sandhya (Midday)",
                subtitle = "Anchored to local solar noon midpoint between sunrise & sunset",
                checked = alarmPrefs.madhyahnaSandhyaEnabled,
                switchTestTag = "alarm_madhyahna_sandhya_switch",
                onCheckedChange = { enabled ->
                    onUpdatePrefs(alarmPrefs.copy(madhyahnaSandhyaEnabled = enabled))
                }
            )

            AlarmToggleRow(
                icon = Icons.Rounded.WbTwilight,
                iconDescription = "Sayam Sandhya Vandanam",
                title = "Sayam Sandhya (Evening)",
                subtitle = "Triggered relative to local sunset (Suryast) for evening Gayatri & Deepam",
                checked = alarmPrefs.sayamSandhyaEnabled,
                switchTestTag = "alarm_sayam_sandhya_switch",
                onCheckedChange = { enabled ->
                    onUpdatePrefs(alarmPrefs.copy(sayamSandhyaEnabled = enabled))
                }
            )

            if (alarmPrefs.pratahSandhyaEnabled || alarmPrefs.madhyahnaSandhyaEnabled || alarmPrefs.sayamSandhyaEnabled) {
                Text(
                    text = "Sandhya Lead Time (1 Ghatika = 24 min)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PanchangAlarmPreferences.ALLOWED_SANDHYA_LEAD_MINUTES.forEach { mins ->
                        FilterChip(
                            selected = alarmPrefs.sandhyaLeadMinutes == mins,
                            onClick = { onUpdatePrefs(alarmPrefs.copy(sandhyaLeadMinutes = mins)) },
                            label = {
                                Text(if (mins == 0) "Exact" else "${mins}m before")
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("alarm_sandhya_lead_chip_$mins")
                        )
                    }
                }
            }

            AlarmToggleRow(
                icon = Icons.Rounded.Spa,
                iconDescription = "Ekadashi Fast Reminder",
                title = "Ekadashi Fast Reminder",
                subtitle = "Dedicated alert for Shukla & Krishna Ekadashi with exact local Dwadashi Parana window",
                checked = alarmPrefs.ekadashiReminderEnabled,
                switchTestTag = "alarm_ekadashi_switch",
                onCheckedChange = { enabled ->
                    onUpdatePrefs(alarmPrefs.copy(ekadashiReminderEnabled = enabled))
                }
            )

            if (alarmPrefs.ekadashiReminderEnabled) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = alarmPrefs.ekadashiEveningBeforeEnabled,
                        onClick = { onUpdatePrefs(alarmPrefs.copy(ekadashiEveningBeforeEnabled = true)) },
                        label = { Text("Eve Before (${PanchangAlarmEngine.formatHourMinuteLabel(alarmPrefs.vratEveningHour, 0)})") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("alarm_ekadashi_eve_chip")
                    )
                    FilterChip(
                        selected = !alarmPrefs.ekadashiEveningBeforeEnabled,
                        onClick = { onUpdatePrefs(alarmPrefs.copy(ekadashiEveningBeforeEnabled = false)) },
                        label = { Text("Morning Of (5:45 AM)") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("alarm_ekadashi_morning_chip")
                    )
                }
            }

            AlarmToggleRow(
                icon = Icons.Rounded.Bedtime,
                iconDescription = "Pradosham Vrat Reminder",
                title = "Pradosham Vrat & Shiva Puja",
                subtitle = "Anchored to local Pradosh Kaal (sunset to ~2h 24m after sunset) on Trayodashi",
                checked = alarmPrefs.pradoshamReminderEnabled,
                switchTestTag = "alarm_pradosham_switch",
                onCheckedChange = { enabled ->
                    onUpdatePrefs(alarmPrefs.copy(pradoshamReminderEnabled = enabled))
                }
            )

            if (alarmPrefs.pradoshamReminderEnabled) {
                Text(
                    text = "Pradosh Kaal Lead Time",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PanchangAlarmPreferences.ALLOWED_PRADOSHAM_LEAD_MINUTES.forEach { mins ->
                        FilterChip(
                            selected = alarmPrefs.pradoshamLeadMinutes == mins,
                            onClick = { onUpdatePrefs(alarmPrefs.copy(pradoshamLeadMinutes = mins)) },
                            label = { Text(if (mins == 0) "At Sunset" else "${mins}m before") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("alarm_pradosham_lead_chip_$mins")
                        )
                    }
                }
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
                FilledTonalButton(
                    onClick = { onTestAlarm(PanchangAlarmType.PRATAH_SANDHYA) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("test_sandhya_alarm_button")
                ) {
                    Icon(Icons.Rounded.SelfImprovement, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Sandhya")
                }
                FilledTonalButton(
                    onClick = { onTestAlarm(PanchangAlarmType.EKADASHI_VRAT) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("test_ekadashi_alarm_button")
                ) {
                    Icon(Icons.Rounded.Spa, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Ekadashi")
                }
                FilledTonalButton(
                    onClick = { onTestAlarm(PanchangAlarmType.PRADOSHAM_VRAT) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("test_pradosham_alarm_button")
                ) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Pradosham")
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
