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
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.notifications.AuspiciousPushWindow
import com.example.notifications.AuspiciousTimingPushEngine
import com.example.notifications.FestivalNotificationHelper
import com.example.notifications.PushTopicSubscriptionManager
import com.example.notifications.ScheduledAuspiciousPush

/**
 * Modular Settings section configuring timed intraday heads-up push alerts
 * (Abhijit Muhurat, Brahma Muhurta, Amrit Kaal, Vijaya Muhurat, Godhuli Muhurat),
 * advance lead time, live upcoming push queue preview, and Firebase Cloud Messaging
 * notification channels for Festival Reminders & Daily Panchang Updates.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuspiciousTimingPushSettingsSection(
    enabledWindows: Set<AuspiciousPushWindow>,
    leadMinutes: Int,
    fcmPushEnabled: Boolean,
    subscribedFcmTopics: Set<String>,
    scheduledPushQueue: List<ScheduledAuspiciousPush>,
    isTestingAuspiciousPush: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onToggleWindow: (AuspiciousPushWindow) -> Unit,
    onSelectLeadMinutes: (Int) -> Unit,
    onToggleFcmPush: (Boolean) -> Unit,
    onTriggerImmediateAbhijitPush: () -> Unit,
    activeLanguageCode: String = "en",
    festivalsChannelEnabled: Boolean = true,
    dailyPanchangChannelEnabled: Boolean = true,
    onTestFcmFestivalChannel: () -> Unit = {},
    onTestFcmDailyPanchangChannel: () -> Unit = {}
) {
    val context = LocalContext.current
    val hasPermission = FestivalNotificationHelper.hasNotificationPermission(context)
    val channelLabels = FestivalNotificationHelper.localizedChannelLabels(activeLanguageCode)
    val festivalTopics = subscribedFcmTopics.filter {
        it == PushTopicSubscriptionManager.TOPIC_FESTIVALS_ALL ||
            it.startsWith("bharat_festivals_") ||
            it.startsWith("bharat_state_")
    }.sorted()
    val panchangTopics = subscribedFcmTopics.filter {
        it == PushTopicSubscriptionManager.TOPIC_DAILY_PANCHANG ||
            it.startsWith("bharat_daily_panchang_") ||
            it.startsWith("bharat_lang_")
    }.sorted()

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auspicious_timing_push_settings_section")
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Alarm,
                contentDescription = "Timed Auspicious Push Alerts",
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Timed Push Alerts (Abhijit Muhurat & Shubh Windows)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Heads-up notifications right before today's Abhijit Muhurat, Brahma Muhurta & Amrit Kaal begin",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (!hasPermission) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("push_permission_missing_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Notification permission required",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Allow push notifications to receive Abhijit Muhurat, daily Panchang, and festival reminders.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onRequestNotificationPermission,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("grant_push_permission_button")
                    ) {
                        Text("Allow")
                    }
                }
            }
        }

        Text(
            text = "Auspicious Windows for Timed Push Alerts",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AuspiciousPushWindow.entries.forEach { window ->
                val selected = window in enabledWindows
                FilterChip(
                    selected = selected,
                    onClick = { onToggleWindow(window) },
                    label = { Text(window.shortChipLabel) },
                    modifier = Modifier.testTag("auspicious_push_window_chip_${window.id}")
                )
            }
        }

        Text(
            text = "Advance Notice Before Window Starts",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AuspiciousPushWindow.LEAD_MINUTE_OPTIONS.forEach { mins ->
                val label = if (mins == 0) "At Start" else "$mins min before"
                FilterChip(
                    selected = leadMinutes == mins,
                    onClick = { onSelectLeadMinutes(mins) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("auspicious_push_lead_chip_$mins")
                )
            }
        }

        if (scheduledPushQueue.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scheduled_auspicious_push_queue_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Next Scheduled Timed Push Queue",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    scheduledPushQueue.take(3).forEach { item ->
                        val triggerClock = AuspiciousTimingPushEngine.formatTriggerClockLabel(
                            triggerEpochMs = item.triggerEpochMs,
                            isToday = item.isToday
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.localizedTitle} · ${item.timeRangeFormatted}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Alert $triggerClock (${if (item.leadMinutes == 0) "at start" else "${item.leadMinutes}m early"})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }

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
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = "Firebase Cloud Messaging Channels",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = "Firebase Cloud Messaging (FCM) Channels",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (fcmPushEnabled && subscribedFcmTopics.isNotEmpty()) {
                            "Subscribed to ${subscribedFcmTopics.size} topic(s) for festival reminders, daily Panchang & Muhurat"
                        } else if (fcmPushEnabled) {
                            "Ready for Festival Reminders & Daily Panchang FCM channels"
                        } else {
                            "Cloud push paused (on-device scheduled alerts remain active)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = fcmPushEnabled,
                onCheckedChange = onToggleFcmPush,
                modifier = Modifier.testTag("fcm_cloud_push_switch")
            )
        }

        // Dedicated FCM Notification Channels Overview (Festival Reminders & Daily Panchang Updates)
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fcm_channels_overview_card")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = channelLabels.groupName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Channel 1: Festival Reminders FCM Channel
                FcmChannelStatusRow(
                    icon = Icons.Rounded.Celebration,
                    title = channelLabels.festivalChannelName,
                    channelId = FestivalNotificationHelper.CHANNEL_ID,
                    active = fcmPushEnabled && festivalsChannelEnabled,
                    topicsLabel = if (festivalTopics.isNotEmpty()) {
                        "Topics: ${festivalTopics.joinToString(", ")}"
                    } else {
                        "Topics: ${PushTopicSubscriptionManager.TOPIC_FESTIVALS_ALL}"
                    },
                    testButtonTag = "test_fcm_festival_channel_button",
                    settingsButtonTag = "open_fcm_festival_channel_settings_button",
                    onTestChannel = onTestFcmFestivalChannel,
                    onOpenSystemChannelSettings = {
                        FestivalNotificationHelper.openNotificationChannelSettings(
                            context,
                            FestivalNotificationHelper.CHANNEL_ID
                        )
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Channel 2: Daily Panchang Updates FCM Channel
                FcmChannelStatusRow(
                    icon = Icons.Rounded.WbSunny,
                    title = channelLabels.dailyPanchangChannelName,
                    channelId = FestivalNotificationHelper.DAILY_PANCHANG_CHANNEL_ID,
                    active = fcmPushEnabled && dailyPanchangChannelEnabled,
                    topicsLabel = if (panchangTopics.isNotEmpty()) {
                        "Topics: ${panchangTopics.joinToString(", ")}"
                    } else {
                        "Topics: ${PushTopicSubscriptionManager.TOPIC_DAILY_PANCHANG}"
                    },
                    testButtonTag = "test_fcm_daily_panchang_channel_button",
                    settingsButtonTag = "open_fcm_daily_panchang_channel_settings_button",
                    onTestChannel = onTestFcmDailyPanchangChannel,
                    onOpenSystemChannelSettings = {
                        FestivalNotificationHelper.openNotificationChannelSettings(
                            context,
                            FestivalNotificationHelper.DAILY_PANCHANG_CHANNEL_ID
                        )
                    }
                )
            }
        }

        Button(
            onClick = onTriggerImmediateAbhijitPush,
            enabled = !isTestingAuspiciousPush,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("test_abhijit_muhurat_push_button")
        ) {
            if (isTestingAuspiciousPush) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
            } else {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text("Send Abhijit Muhurat Push Now")
        }
    }
}

@Composable
private fun FcmChannelStatusRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    channelId: String,
    active: Boolean,
    topicsLabel: String,
    testButtonTag: String,
    settingsButtonTag: String,
    onTestChannel: () -> Unit,
    onOpenSystemChannelSettings: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Channel: $channelId · ${if (active) "Active" else "Paused"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onOpenSystemChannelSettings,
                modifier = Modifier.testTag(settingsButtonTag)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Open Android notification channel settings for $title",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Text(
            text = topicsLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        OutlinedButton(
            onClick = onTestChannel,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(testButtonTag)
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text("Preview FCM Notification on This Channel", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * Compact 1-tap Abhijit Muhurat push alert strip displayed directly inside DailyPanchangCard
 * so devotees can enable or test Abhijit Muhurat push alerts right beside today's timings.
 */
@Composable
fun AbhijitMuhuratQuickPushStrip(
    abhijitWindowFormatted: String,
    abhijitPushEnabled: Boolean,
    leadMinutes: Int,
    isSendingTest: Boolean,
    onToggleAbhijitPush: (Boolean) -> Unit,
    onSendTestPushNow: () -> Unit
) {
    Surface(
        color = if (abhijitPushEnabled) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (abhijitPushEnabled) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("abhijit_muhurat_quick_push_strip")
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
                    imageVector = if (abhijitPushEnabled) Icons.Rounded.WbSunny else Icons.Rounded.NotificationsOff,
                    contentDescription = "Abhijit Muhurat Push Alert",
                    tint = if (abhijitPushEnabled) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = if (abhijitPushEnabled) {
                            "Abhijit Muhurat Push · ${if (leadMinutes == 0) "At Start" else "${leadMinutes}m early"}"
                        } else {
                            "Abhijit Muhurat Push Paused"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = abhijitWindowFormatted,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    onClick = onSendTestPushNow,
                    enabled = !isSendingTest,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("daily_panchang_abhijit_push_now_button")
                ) {
                    if (isSendingTest) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = "Push Now",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Switch(
                    checked = abhijitPushEnabled,
                    onCheckedChange = onToggleAbhijitPush,
                    modifier = Modifier.testTag("daily_panchang_abhijit_push_switch")
                )
            }
        }
    }
}
