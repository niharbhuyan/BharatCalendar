package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.firebase.EventCategory
import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.voice.ParsedVoiceEventCommand
import com.example.voice.VoiceEventCommandParser

class VoiceCommandSpeechController(
    val isListening: Boolean,
    val rmsNormalized: Float,
    val statusMessage: String?,
    val startListening: (bcp47LanguageTag: String) -> Unit,
    val stopListening: () -> Unit
)

@Composable
fun rememberVoiceCommandController(
    onTranscriptReceived: (String, Boolean) -> Unit
): VoiceCommandSpeechController {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    var rmsNormalized by remember { mutableFloatStateOf(0f) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var pendingTag by remember { mutableStateOf("en-IN") }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else {
            null
        }
    }

    val intentFallbackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        rmsNormalized = 0f
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                statusMessage = null
                onTranscriptReceived(spoken, true)
            } else {
                statusMessage = "No speech detected. Try speaking again or type a command below."
            }
        } else {
            statusMessage = null
        }
    }

    fun launchSystemSpeechIntent(bcp47Tag: String) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, bcp47Tag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, bcp47Tag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak event & date (e.g. Tomorrow 7 AM Diwali Puja)")
        }
        runCatching {
            isListening = true
            intentFallbackLauncher.launch(intent)
        }.onFailure {
            isListening = false
            statusMessage = "Speech recognition service unavailable on this device. You can type or tap a voice command below."
        }
    }

    DisposableEffect(speechRecognizer) {
        if (speechRecognizer != null) {
            speechRecognizer.setRecognitionListener(
                object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        isListening = true
                        statusMessage = "Listening…"
                    }

                    override fun onBeginningOfSpeech() {
                        isListening = true
                        statusMessage = "Listening to your voice command…"
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        rmsNormalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    }

                    override fun onBufferReceived(buffer: ByteArray?) = Unit

                    override fun onEndOfSpeech() {
                        rmsNormalized = 0f
                        statusMessage = "Processing speech…"
                    }

                    override fun onError(error: Int) {
                        isListening = false
                        rmsNormalized = 0f
                        when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH,
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                                statusMessage = "Didn't catch that. Tap the mic to retry or type below."
                            }
                            SpeechRecognizer.ERROR_AUDIO,
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                            SpeechRecognizer.ERROR_CLIENT -> {
                                launchSystemSpeechIntent(pendingTag)
                            }
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                                statusMessage = "Microphone permission is needed for voice commands."
                            }
                            else -> {
                                statusMessage = "Voice recognition unavailable right now. You can type or select a command below."
                            }
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        isListening = false
                        rmsNormalized = 0f
                        statusMessage = null
                        val spoken = results
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                        if (!spoken.isNullOrBlank()) {
                            onTranscriptReceived(spoken, true)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                        if (!partial.isNullOrBlank()) {
                            onTranscriptReceived(partial, false)
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                }
            )
        }
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    fun startWithRecognizer(bcp47Tag: String) {
        pendingTag = bcp47Tag
        if (speechRecognizer != null) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, bcp47Tag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, bcp47Tag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            runCatching {
                isListening = true
                statusMessage = "Starting microphone ($bcp47Tag)…"
                speechRecognizer.startListening(intent)
            }.onFailure {
                launchSystemSpeechIntent(bcp47Tag)
            }
        } else {
            launchSystemSpeechIntent(bcp47Tag)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startWithRecognizer(pendingTag)
        } else {
            isListening = false
            statusMessage = "Allow Microphone permission in Android settings to dictate voice events."
        }
    }

    val startListeningAction: (String) -> Unit = { bcp47Tag ->
        pendingTag = bcp47Tag
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startWithRecognizer(bcp47Tag)
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val stopListeningAction: () -> Unit = {
        runCatching { speechRecognizer?.stopListening() }
        isListening = false
        rmsNormalized = 0f
        statusMessage = null
    }

    return remember(isListening, rmsNormalized, statusMessage) {
        VoiceCommandSpeechController(
            isListening = isListening,
            rmsNormalized = rmsNormalized,
            statusMessage = statusMessage,
            startListening = startListeningAction,
            stopListening = stopListeningAction
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceCreateEventDialog(
    activeLanguage: IndianLanguage,
    defaultDateIso: String,
    isSignedIn: Boolean,
    onDismiss: () -> Unit,
    onSaveEvent: (
        title: String,
        notes: String?,
        dateIso: String,
        timeLabel: String?,
        category: EventCategory,
        reminderEnabled: Boolean,
        reminderLeadDays: Int
    ) -> Unit,
    onOpenInFullEditor: (ParsedVoiceEventCommand) -> Unit
) {
    val strings = LocalCalendarStrings.current
    var transcript by remember { mutableStateOf("") }
    var useAppLanguageForSpeech by remember(activeLanguage.code) { mutableStateOf(true) }
    val activeSpeechTag = remember(activeLanguage.code, useAppLanguageForSpeech) {
        if (useAppLanguageForSpeech) {
            I18nLocaleManager.buildState(
                languageCode = activeLanguage.code,
                useNativeNumerals = false,
                isFollowingSystemLocale = false
            ).bcp47Tag
        } else {
            "en-IN"
        }
    }
    val speechLangCode = if (useAppLanguageForSpeech) activeLanguage.code else "en"

    val parsed = remember(transcript, defaultDateIso, speechLangCode) {
        VoiceEventCommandParser.parse(
            rawTranscript = transcript,
            defaultDateIso = defaultDateIso,
            languageCode = speechLangCode
        )
    }

    var editableTitle by remember(transcript, speechLangCode) { mutableStateOf(parsed.title) }
    var editableDateIso by remember(transcript, defaultDateIso) { mutableStateOf(parsed.dateIso) }
    var editableTime by remember(transcript) { mutableStateOf(parsed.timeLabel.orEmpty()) }
    var editableCategory by remember(transcript) { mutableStateOf(parsed.category) }
    var reminderEnabled by remember(transcript) { mutableStateOf(parsed.reminderEnabled) }
    var reminderLeadDays by remember(transcript) { mutableStateOf(parsed.reminderLeadDays) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val controller = rememberVoiceCommandController { spoken, _ ->
        transcript = spoken
        validationError = null
    }

    val infiniteTransition = rememberInfiniteTransition(label = "voice_orb_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val samplePrompts = remember(activeLanguage.code) {
        VoiceEventCommandParser.samplePromptsForLanguage(activeLanguage.code)
    }

    AlertDialog(
        onDismissRequest = {
            controller.stopListening()
            onDismiss()
        },
        shape = RoundedCornerShape(26.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Voice Event Creator",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Voice Calendar Command",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Speak naturally in ${activeLanguage.nativeName} or English",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Spoken language switcher for speech recognizer
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = useAppLanguageForSpeech,
                        onClick = { useAppLanguageForSpeech = true },
                        label = { Text("${activeLanguage.nativeName} (${activeLanguage.englishName})") },
                        modifier = Modifier.testTag("voice_lang_active_chip")
                    )
                    if (activeLanguage.code != "en") {
                        FilterChip(
                            selected = !useAppLanguageForSpeech,
                            onClick = { useAppLanguageForSpeech = false },
                            label = { Text("English (India)") },
                            modifier = Modifier.testTag("voice_lang_en_chip")
                        )
                    }
                }

                // Animated Voice Orb Trigger
                Surface(
                    color = if (controller.isListening) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (controller.isListening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .scale(if (controller.isListening) pulseScale else 1f)
                                .clip(CircleShape)
                                .background(
                                    if (controller.isListening) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                                .clickable {
                                    if (controller.isListening) {
                                        controller.stopListening()
                                    } else {
                                        controller.startListening(activeSpeechTag)
                                    }
                                }
                                .testTag("voice_mic_orb_button")
                        ) {
                            Icon(
                                imageVector = if (controller.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (controller.isListening) "Stop Listening" else "Tap to Speak Event",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (controller.isListening) Icons.Rounded.GraphicEq else Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = controller.statusMessage ?: if (controller.isListening) {
                                    "Listening ($activeSpeechTag)…"
                                } else {
                                    "Tap microphone & speak event, date & time"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = transcript,
                    onValueChange = {
                        transcript = it.take(240)
                        validationError = null
                    },
                    label = { Text("Spoken Command Transcript") },
                    placeholder = { Text("e.g. Tomorrow 7 AM Morning Puja or कल सुबह 8 बजे पूजा") },
                    minLines = 2,
                    maxLines = 3,
                    isError = validationError != null,
                    supportingText = validationError?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_transcript_input")
                )

                // Quick tappable voice command examples
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Try a natural voice command:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        samplePrompts.forEachIndexed { idx, prompt ->
                            AssistChip(
                                onClick = {
                                    transcript = prompt.commandText
                                    validationError = null
                                },
                                label = { Text(prompt.label) },
                                modifier = Modifier.testTag("voice_sample_chip_$idx")
                            )
                        }
                    }
                }

                // Live Parsed Event Card
                AnimatedVisibility(visible = transcript.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_parsed_preview_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Parsed Event Details",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            OutlinedTextField(
                                value = editableTitle,
                                onValueChange = { editableTitle = it.take(120) },
                                label = { Text("Event Title") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("voice_parsed_title_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = editableDateIso,
                                    onValueChange = { editableDateIso = it.take(10) },
                                    label = { Text("Date") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("voice_parsed_date_input")
                                )
                                OutlinedTextField(
                                    value = editableTime,
                                    onValueChange = { editableTime = it.take(32) },
                                    label = { Text("Time") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .testTag("voice_parsed_time_input")
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                EventCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = editableCategory == cat,
                                        onClick = { editableCategory = cat },
                                        label = { Text(cat.label) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (reminderEnabled) {
                                            if (reminderLeadDays == 0) "Same-day alert" else "Alert ${reminderLeadDays}d before"
                                        } else {
                                            "No reminder"
                                        },
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                Switch(
                                    checked = reminderEnabled,
                                    onCheckedChange = { reminderEnabled = it }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = editableTitle.trim()
                    if (transcript.isBlank() || cleanTitle.isEmpty()) {
                        validationError = "Speak or enter a voice command first."
                    } else if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(editableDateIso.trim())) {
                        validationError = "Use YYYY-MM-DD format for date."
                    } else {
                        controller.stopListening()
                        onSaveEvent(
                            cleanTitle,
                            parsed.notes,
                            editableDateIso.trim(),
                            editableTime.trim().takeIf { it.isNotEmpty() },
                            editableCategory,
                            reminderEnabled,
                            if (reminderEnabled) reminderLeadDays else 0
                        )
                    }
                },
                modifier = Modifier.testTag("voice_save_event_button")
            ) {
                Text(strings.saveEvent)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (transcript.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            controller.stopListening()
                            onOpenInFullEditor(
                                parsed.copy(
                                    title = editableTitle.trim().ifBlank { parsed.title },
                                    dateIso = editableDateIso.trim().ifBlank { parsed.dateIso },
                                    timeLabel = editableTime.trim().takeIf { it.isNotEmpty() },
                                    category = editableCategory,
                                    reminderEnabled = reminderEnabled,
                                    reminderLeadDays = if (reminderEnabled) reminderLeadDays else 0
                                )
                            )
                        },
                        modifier = Modifier.testTag("voice_open_full_editor_button")
                    ) {
                        Text("Edit")
                    }
                }
                TextButton(
                    onClick = {
                        controller.stopListening()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("voice_cancel_button")
                ) {
                    Text(strings.cancel)
                }
            }
        }
    )
}
