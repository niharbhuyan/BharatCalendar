package com.example.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.local.GuestCalendarStore
import com.example.data.panchang.MuhuratCalculationResult
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.MuhuratTimePreference
import com.example.data.panchang.ShubhMuhurtaCalculatorEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguage
import com.example.notifications.PanchangAlarmEngine
import com.example.notifications.PanchangAlarmPreferences
import com.example.notifications.PanchangAlarmScheduler
import com.example.notifications.PanchangAlarmType
import com.example.viewmodel.CalendarDate
import com.example.viewmodel.MuhuratCalculatorConfig
import java.util.TimeZone

/**
 * Compact interactive Home Dashboard hub giving 1-tap access to:
 * 1. Interactive Vedic Ephemeris Muhurat Finder (Griha Pravesh, Vehicle Purchase, Marriage)
 * 2. Location & sunrise-calibrated Sandhya Vandanam, Ekadashi & Pradosham push reminders
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeMuhuratAndRemindersCard(
    selectedDate: CalendarDate,
    selectedState: IndianState,
    panchang: PanchangInfo,
    language: IndianLanguage,
    almanacName: String,
    userRashi: VedicRashi,
    userNakshatraIndex: Int,
    muhuratConfig: MuhuratCalculatorConfig,
    calculatedMuhurats: List<MuhuratCalculationResult>,
    onSelectMuhuratCeremony: (MuhuratCeremony) -> Unit,
    onShiftMuhuratStartDateDays: (Int) -> Unit,
    onResetMuhuratStartDateToday: () -> Unit,
    onSelectMuhuratScanDays: (Int) -> Unit,
    onSelectMuhuratTimePreference: (MuhuratTimePreference) -> Unit,
    onToggleMuhuratPersonalMatch: (Boolean) -> Unit,
    onUpdateKundaliProfile: (Int, Int) -> Unit,
    onJumpToDateIso: (String) -> Unit,
    onSaveMuhuratReminder: (MuhuratCalculationResult) -> Unit,
    onAskAboutMuhurat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember(context) { GuestCalendarStore(context) }
    var alarmPrefs by remember { mutableStateOf(store.getPanchangAlarmPreferences()) }
    var showMuhuratSheet by rememberSaveable { mutableStateOf(false) }
    var showRemindersSheet by rememberSaveable { mutableStateOf(false) }
    var quickCeremony by rememberSaveable { mutableStateOf(MuhuratCeremony.GRIHA_PRAVESH.id) }
    var pendingAlarmAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingAlarmAction?.invoke()
        } else {
            Toast.makeText(
                context,
                "Enable notification permission in Android Settings to receive Sandhya & Vrat reminders",
                Toast.LENGTH_SHORT
            ).show()
        }
        pendingAlarmAction = null
    }

    val runWithNotificationPermission: (() -> Unit) -> Unit = { action ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPerm = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                action()
            } else {
                pendingAlarmAction = action
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            action()
        }
    }

    val activeCeremony = remember(quickCeremony) {
        MuhuratCeremony.entries.firstOrNull { it.id == quickCeremony }
            ?: MuhuratCeremony.GRIHA_PRAVESH
    }

    val locationAnchor = remember(selectedState, panchang.dateIso) {
        store.getSavedLocationAnchor()
    }

    val topPreviewMuhurat = remember(
        selectedDate.year,
        selectedDate.month,
        selectedDate.day,
        activeCeremony,
        language.code,
        selectedState,
        locationAnchor
    ) {
        ShubhMuhurtaCalculatorEngine.calculateMuhurats(
            startYear = selectedDate.year,
            startMonth = selectedDate.month,
            startDay = selectedDate.day,
            ceremony = activeCeremony,
            language = language,
            state = selectedState,
            latitude = locationAnchor?.latitude,
            longitude = locationAnchor?.longitude,
            locationLabel = locationAnchor?.locality ?: panchang.locationLabel,
            almanacName = almanacName,
            daysToScan = 45,
            maxResults = 3
        ).firstOrNull()
    }

    val sandhyaAndVrat = remember(
        selectedState,
        language.code,
        locationAnchor,
        panchang.dateIso
    ) {
        PanchangAlarmEngine.computeSandhyaAndVratSchedule(
            nowMillis = System.currentTimeMillis(),
            language = language,
            state = selectedState,
            latitude = locationAnchor?.latitude,
            longitude = locationAnchor?.longitude,
            locationLabel = locationAnchor?.locality ?: panchang.locationLabel,
            timeZone = TimeZone.getDefault()
        )
    }

    val upcomingAlarms = remember(alarmPrefs, selectedState, language.code, locationAnchor) {
        PanchangAlarmEngine.computeUpcomingAlarms(
            nowMillis = System.currentTimeMillis(),
            prefs = alarmPrefs,
            language = language,
            state = selectedState,
            latitude = locationAnchor?.latitude,
            longitude = locationAnchor?.longitude,
            locationLabel = locationAnchor?.locality ?: panchang.locationLabel,
            timeZone = TimeZone.getDefault()
        )
    }

    val applyAlarmPrefs: (PanchangAlarmPreferences) -> Unit = { updated ->
        val enablingAny = updated.dailyPanchangEnabled || updated.sunriseEnabled ||
            updated.sunsetEnabled || updated.vratFastEnabled ||
            updated.hasAnyVedicCustomReminderEnabled
        val commit = {
            alarmPrefs = updated
            store.savePanchangAlarmPreferences(updated)
            PanchangAlarmScheduler.rescheduleAllAlarms(context)
            Unit
        }
        if (enablingAny) {
            runWithNotificationPermission(commit)
        } else {
            commit()
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_muhurat_and_reminders_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section 1: Vedic Ephemeris Muhurat Finder
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Vedic Ephemeris Muhurat Finder",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(9.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Vedic Muhurat Finder",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Griha Pravesh, Vehicle & Marriage · Nirayana ephemeris",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(MuhuratCeremony.GRIHA_PRAVESH, "Griha Pravesh", Icons.Rounded.HomeWork),
                    Triple(MuhuratCeremony.VEHICLE_PURCHASE, "Vehicle Buy", Icons.Rounded.DirectionsCar),
                    Triple(MuhuratCeremony.VIVAH, "Marriage", Icons.Rounded.Favorite)
                ).forEach { (ceremony, shortLabel, icon) ->
                    FilterChip(
                        selected = activeCeremony == ceremony,
                        onClick = {
                            quickCeremony = ceremony.id
                            onSelectMuhuratCeremony(ceremony)
                        },
                        leadingIcon = {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(shortLabel) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_muhurat_chip_${ceremony.id}")
                    )
                }
            }

            if (topPreviewMuhurat != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            onSelectMuhuratCeremony(activeCeremony)
                            showMuhuratSheet = true
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Best Next: ${topPreviewMuhurat.dateIso}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${topPreviewMuhurat.score}/100 · ${topPreviewMuhurat.grade.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        val bestSlot = topPreviewMuhurat.auspiciousSlots.firstOrNull()?.timeRangeLabel
                            ?: topPreviewMuhurat.abhijitWindow
                        Text(
                            text = "Best slot: $bestSlot · ${topPreviewMuhurat.weekdayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (topPreviewMuhurat.ephemerisSummary.isNotBlank()) {
                            Text(
                                text = topPreviewMuhurat.ephemerisSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onSelectMuhuratCeremony(activeCeremony)
                    showMuhuratSheet = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("home_open_muhurat_finder_button")
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open Full Muhurat Finder")
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

            // Section 2: Sandhya Vandanam, Ekadashi & Pradosham Reminders
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = "Sandhya and Vrat Reminders",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(9.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sandhya, Ekadashi & Pradosham Alerts",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Anchored to ${sandhyaAndVrat.locationLabel} · Sunrise ${sandhyaAndVrat.sunriseLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Live Sandhya Vandanam windows strip
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TimingBadgePill(
                    icon = Icons.Rounded.SelfImprovement,
                    title = "Pratah",
                    value = sandhyaAndVrat.pratahSandhyaWindow
                )
                TimingBadgePill(
                    icon = Icons.Rounded.WbSunny,
                    title = "Madhyahna",
                    value = sandhyaAndVrat.madhyahnaSandhyaWindow
                )
                TimingBadgePill(
                    icon = Icons.Rounded.WbTwilight,
                    title = "Sayam",
                    value = sandhyaAndVrat.sayamSandhyaWindow
                )
            }

            // Next Ekadashi & Pradosham summary + quick toggles
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    QuickReminderRow(
                        icon = Icons.Rounded.SelfImprovement,
                        title = "Daily Sandhya Vandanam (3×)",
                        subtitle = "Pratah · Madhyahna · Sayam (${alarmPrefs.sandhyaLeadMinutes}m lead)",
                        checked = alarmPrefs.pratahSandhyaEnabled ||
                            alarmPrefs.madhyahnaSandhyaEnabled ||
                            alarmPrefs.sayamSandhyaEnabled,
                        testTag = "home_toggle_sandhya_reminders",
                        onCheckedChange = { enable ->
                            applyAlarmPrefs(
                                alarmPrefs.copy(
                                    pratahSandhyaEnabled = enable,
                                    madhyahnaSandhyaEnabled = enable,
                                    sayamSandhyaEnabled = enable
                                )
                            )
                        }
                    )
                    QuickReminderRow(
                        icon = Icons.Rounded.Spa,
                        title = sandhyaAndVrat.nextEkadashiTitle ?: "Ekadashi Fast Reminder",
                        subtitle = sandhyaAndVrat.nextEkadashiDateIso?.let { iso ->
                            "Next: $iso (in ${sandhyaAndVrat.nextEkadashiDaysAway ?: 0}d)"
                        } ?: "Shukla & Krishna Ekadashi with Parana window",
                        checked = alarmPrefs.ekadashiReminderEnabled,
                        testTag = "home_toggle_ekadashi_reminder",
                        onCheckedChange = { enable ->
                            applyAlarmPrefs(alarmPrefs.copy(ekadashiReminderEnabled = enable))
                        }
                    )
                    QuickReminderRow(
                        icon = Icons.Rounded.Bedtime,
                        title = sandhyaAndVrat.nextPradoshamTitle ?: "Pradosham Vrat Reminder",
                        subtitle = sandhyaAndVrat.nextPradoshamDateIso?.let { iso ->
                            "Next: $iso · ${sandhyaAndVrat.nextPradoshamPujaWindow.orEmpty()}"
                        } ?: "Anchored to local Sunset Pradosh Kaal",
                        checked = alarmPrefs.pradoshamReminderEnabled,
                        testTag = "home_toggle_pradosham_reminder",
                        onCheckedChange = { enable ->
                            applyAlarmPrefs(alarmPrefs.copy(pradoshamReminderEnabled = enable))
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { showRemindersSheet = true },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("home_customize_reminders_button")
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Customize Lead Times")
                }
                OutlinedButton(
                    onClick = {
                        runWithNotificationPermission {
                            val ok = PanchangAlarmScheduler.sendTestAlarmNotification(
                                context = context,
                                type = PanchangAlarmType.PRATAH_SANDHYA
                            )
                            Toast.makeText(
                                context,
                                if (ok) "Sent Sandhya Vandanam preview alert" else "Notification permission required",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_test_sandhya_button")
                ) {
                    Text("Test")
                }
            }
        }
    }

    if (showMuhuratSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMuhuratSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShubhMuhurtaCalculatorCard(
                    config = muhuratConfig,
                    results = calculatedMuhurats,
                    language = language,
                    locationLabel = panchang.locationLabel,
                    coordinatesLabel = panchang.coordinatesLabel,
                    almanacName = almanacName,
                    userRashi = userRashi,
                    userNakshatraIndex = userNakshatraIndex,
                    onSelectCeremony = onSelectMuhuratCeremony,
                    onShiftStartDateDays = onShiftMuhuratStartDateDays,
                    onResetStartDateToday = onResetMuhuratStartDateToday,
                    onSelectScanDays = onSelectMuhuratScanDays,
                    onSelectTimePreference = onSelectMuhuratTimePreference,
                    onTogglePersonalMatch = onToggleMuhuratPersonalMatch,
                    onUpdateKundaliProfile = onUpdateKundaliProfile,
                    onJumpToDateIso = { iso ->
                        showMuhuratSheet = false
                        onJumpToDateIso(iso)
                    },
                    onSaveMuhuratReminder = { res ->
                        onSaveMuhuratReminder(res)
                        Toast.makeText(context, "Saved Muhurat reminder for ${res.dateIso}", Toast.LENGTH_SHORT).show()
                    },
                    onAskAboutMuhurat = { prompt ->
                        showMuhuratSheet = false
                        onAskAboutMuhurat(prompt)
                    }
                )
                Spacer(Modifier.heightIn(min = 24.dp))
            }
        }
    }

    if (showRemindersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRemindersSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PanchangAlarmManagerCard(
                    alarmPrefs = alarmPrefs,
                    upcomingAlarms = upcomingAlarms,
                    locationLabel = sandhyaAndVrat.locationLabel,
                    languageNativeName = language.nativeName,
                    onUpdatePrefs = applyAlarmPrefs,
                    onTestAlarm = { type ->
                        runWithNotificationPermission {
                            val ok = PanchangAlarmScheduler.sendTestAlarmNotification(context, type)
                            Toast.makeText(
                                context,
                                if (ok) "Sent preview alert for ${type.label}" else "Notification permission required",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
                Spacer(Modifier.heightIn(min = 24.dp))
            }
        }
    }
}

@Composable
private fun TimingBadgePill(
    icon: ImageVector,
    title: String,
    value: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(14.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuickReminderRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
