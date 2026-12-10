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
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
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
import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.localization.LocalI18nState
import com.example.voice.ParsedVoiceEventCommand
import com.example.voice.VoiceEventCommandParser

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventEditorDialog(
    defaultDateIso: String,
    existingEvent: CalendarEvent?,
    isSignedIn: Boolean = false,
    initialVoiceCommand: ParsedVoiceEventCommand? = null,
    activeLanguage: IndianLanguage = LocalI18nState.current.language,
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
    var title by remember(existingEvent, initialVoiceCommand) {
        mutableStateOf(existingEvent?.title ?: initialVoiceCommand?.title.orEmpty())
    }
    var notes by remember(existingEvent, initialVoiceCommand) {
        mutableStateOf(existingEvent?.notes ?: initialVoiceCommand?.notes.orEmpty())
    }
    var timeLabel by remember(existingEvent, initialVoiceCommand) {
        mutableStateOf(existingEvent?.timeLabel ?: initialVoiceCommand?.timeLabel.orEmpty())
    }
    var dateIso by remember(existingEvent, defaultDateIso, initialVoiceCommand) {
        mutableStateOf(
            existingEvent?.dateIso?.takeIf { it.isNotBlank() }
                ?: initialVoiceCommand?.dateIso?.takeIf { it.isNotBlank() }
                ?: defaultDateIso
        )
    }
    var selectedCategory by remember(existingEvent, initialVoiceCommand) {
        mutableStateOf(existingEvent?.parsedCategory() ?: initialVoiceCommand?.category ?: EventCategory.PERSONAL)
    }
    var reminderEnabled by remember(existingEvent, initialVoiceCommand) {
        mutableStateOf(existingEvent?.reminderEnabled ?: initialVoiceCommand?.reminderEnabled ?: true)
    }
    var reminderLeadDays by remember(existingEvent, initialVoiceCommand) {
        mutableIntStateOf(
            (existingEvent?.reminderLeadDays ?: initialVoiceCommand?.reminderLeadDays ?: 1).coerceIn(0, 14)
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }
    var voiceCaption by remember { mutableStateOf<String?>(null) }

    val speechTag = remember(activeLanguage.code) {
        I18nLocaleManager.buildState(
            languageCode = activeLanguage.code,
            useNativeNumerals = false,
            isFollowingSystemLocale = false
        ).bcp47Tag
    }

    val voiceController = rememberVoiceCommandController { spoken, isFinal ->
        voiceCaption = spoken
        if (isFinal) {
            val parsed = VoiceEventCommandParser.parse(
                rawTranscript = spoken,
                defaultDateIso = dateIso.ifBlank { defaultDateIso },
                languageCode = activeLanguage.code
            )
            title = parsed.title
            dateIso = parsed.dateIso
            parsed.timeLabel?.let { timeLabel = it }
            selectedCategory = parsed.category
            if (!parsed.notes.isNullOrBlank()) {
                notes = parsed.notes
            }
            reminderEnabled = parsed.reminderEnabled
            reminderLeadDays = parsed.reminderLeadDays
            validationError = null
        } else {
            title = spoken.take(120)
        }
    }

    AlertDialog(
        onDismissRequest = {
            voiceController.stopListening()
            onDismiss()
        },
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

                if (voiceController.statusMessage != null || voiceCaption != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = voiceController.statusMessage ?: "Voice: \"${voiceCaption.orEmpty()}\"",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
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
                            .weight(1f)
                            .testTag("event_title_input")
                    )
                    FilledTonalIconButton(
                        onClick = {
                            if (voiceController.isListening) {
                                voiceController.stopListening()
                            } else {
                                voiceController.startListening(speechTag)
                            }
                        },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (voiceController.isListening) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            contentColor = if (voiceController.isListening) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        ),
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(48.dp)
                            .testTag("event_editor_voice_mic_button")
                    ) {
                        Icon(
                            imageVector = if (voiceController.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (voiceController.isListening) "Stop voice input" else "Dictate event by voice"
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = dateIso,
                        onValueChange = {
                            dateIso = it.take(10)
                            validationError = null
                        },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("event_date_input")
                    )
                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it.take(32) },
                        label = { Text("Time (optional)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.95f)
                            .testTag("event_time_input")
                    )
                }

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
                    val cleanDate = dateIso.trim()
                    if (trimmed.isEmpty()) {
                        validationError = "Please enter an event title."
                    } else if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(cleanDate)) {
                        validationError = "Use YYYY-MM-DD format for date."
                    } else {
                        voiceController.stopListening()
                        onSave(
                            trimmed,
                            notes.trim().takeIf { it.isNotEmpty() },
                            cleanDate,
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
                        onClick = {
                            voiceController.stopListening()
                            onDelete(existingEvent.id)
                        },
                        modifier = Modifier.testTag("delete_event_button")
                    ) {
                        Text(strings.delete, color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(
                    onClick = {
                        voiceController.stopListening()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("cancel_event_button")
                ) {
                    Text(strings.cancel)
                }
            }
        }
    )
}
