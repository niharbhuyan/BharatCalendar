package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.firebase.CalendarEvent
import com.example.data.firebase.EventCategory
import com.example.localization.LocalCalendarStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventEditorDialog(
    defaultDateIso: String,
    existingEvent: CalendarEvent?,
    isSignedIn: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        notes: String?,
        dateIso: String,
        timeLabel: String?,
        category: EventCategory,
        reminderEnabled: Boolean,
        reminderLeadDays: Int
    ) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val strings = LocalCalendarStrings.current
    var title by remember(existingEvent) { mutableStateOf(existingEvent?.title.orEmpty()) }
    var notes by remember(existingEvent) { mutableStateOf(existingEvent?.notes.orEmpty()) }
    var timeLabel by remember(existingEvent) { mutableStateOf(existingEvent?.timeLabel.orEmpty()) }
    var selectedCategory by remember(existingEvent) {
        mutableStateOf(existingEvent?.parsedCategory() ?: EventCategory.PERSONAL)
    }
    var reminderEnabled by remember(existingEvent) {
        mutableStateOf(existingEvent?.reminderEnabled ?: true)
    }
    var reminderLeadDays by remember(existingEvent) {
        mutableIntStateOf(existingEvent?.reminderLeadDays?.coerceIn(0, 14) ?: 1)
    }
    val dateIso = existingEvent?.dateIso?.takeIf { it.isNotBlank() } ?: defaultDateIso
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (existingEvent == null) strings.addEvent else existingEvent.title,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Date: $dateIso",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isSignedIn) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = "Cloud Sync Active",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Firestore Sync",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it.take(120)
                        validationError = null
                    },
                    label = { Text("Event Title *") },
                    singleLine = true,
                    isError = validationError != null,
                    supportingText = validationError?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_title_input")
                )
                OutlinedTextField(
                    value = timeLabel,
                    onValueChange = { timeLabel = it.take(32) },
                    label = { Text("Time (optional, e.g. 07:30 AM)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_time_input")
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(1000) },
                    label = { Text("Notes / Puja Checklist (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_notes_input")
                )
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EventCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = "Event Reminder",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "Event Reminder",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (isSignedIn) {
                                            "Syncs reminder across signed-in devices"
                                        } else {
                                            "Notifies on this device before the event"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = reminderEnabled,
                                onCheckedChange = { reminderEnabled = it },
                                modifier = Modifier.testTag("event_reminder_switch")
                            )
                        }
                        if (reminderEnabled) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    0 to "Same day",
                                    1 to "1d before",
                                    3 to "3d before",
                                    7 to "7d before"
                                ).forEach { (days, label) ->
                                    FilterChip(
                                        selected = reminderLeadDays == days,
                                        onClick = { reminderLeadDays = days },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("event_reminder_lead_$days")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isEmpty()) {
                        validationError = "Please enter an event title."
                    } else {
                        onSave(
                            trimmed,
                            notes.trim().takeIf { it.isNotEmpty() },
                            dateIso,
                            timeLabel.trim().takeIf { it.isNotEmpty() },
                            selectedCategory,
                            reminderEnabled,
                            if (reminderEnabled) reminderLeadDays else 0
                        )
                    }
                },
                modifier = Modifier.testTag("save_event_button")
            ) {
                Text(strings.saveEvent)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (existingEvent != null && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(existingEvent.id) },
                        modifier = Modifier.testTag("delete_event_button")
                    ) {
                        Text(strings.delete, color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cancel_event_button")
                ) {
                    Text(strings.cancel)
                }
            }
        }
    )
}
