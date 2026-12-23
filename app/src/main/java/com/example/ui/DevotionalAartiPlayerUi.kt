package com.example.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.HolidayRecord
import com.example.data.panchang.DevotionalAartiEngine
import com.example.data.panchang.DevotionalAartiTrack
import com.example.data.panchang.SmartFeaturesAutoState
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class DevotionalAartiPlayerController(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var isDisposed = false
    private var activeTrack: DevotionalAartiTrack = DevotionalAartiEngine.TRACKS.first()
    var activeLanguageCode: String = "hi"

    var isPlaying by mutableStateOf(false)
        private set

    var loopEnabled by mutableStateOf(true)

    var currentVerseIndex by mutableIntStateOf(0)
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = (status == TextToSpeech.SUCCESS)
        }.apply {
            setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    isPlaying = true
                }

                override fun onDone(utteranceId: String?) {
                    if (isDisposed || !isPlaying) return
                    val total = activeTrack.verses.size
                    if (total == 0) {
                        isPlaying = false
                        return
                    }
                    val nextIdx = currentVerseIndex + 1
                    if (nextIdx < total) {
                        currentVerseIndex = nextIdx
                        speakCurrentVerse()
                    } else if (loopEnabled) {
                        currentVerseIndex = 0
                        speakCurrentVerse()
                    } else {
                        isPlaying = false
                        currentVerseIndex = 0
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    isPlaying = false
                }
            })
        }
    }

    fun selectTrack(track: DevotionalAartiTrack) {
        val wasPlaying = isPlaying
        stop()
        activeTrack = track
        currentVerseIndex = 0
        if (wasPlaying) {
            play(track)
        }
    }

    fun play(track: DevotionalAartiTrack) {
        activeTrack = track
        if (currentVerseIndex !in track.verses.indices) {
            currentVerseIndex = 0
        }
        isPlaying = true
        speakCurrentVerse()
    }

    fun togglePlayPause(track: DevotionalAartiTrack) {
        if (isPlaying) {
            stop()
        } else {
            play(track)
        }
    }

    fun nextVerse(track: DevotionalAartiTrack) {
        activeTrack = track
        if (track.verses.isEmpty()) return
        currentVerseIndex = (currentVerseIndex + 1) % track.verses.size
        if (isPlaying) {
            speakCurrentVerse()
        }
    }

    fun previousVerse(track: DevotionalAartiTrack) {
        activeTrack = track
        if (track.verses.isEmpty()) return
        currentVerseIndex = if (currentVerseIndex <= 0) track.verses.lastIndex else currentVerseIndex - 1
        if (isPlaying) {
            speakCurrentVerse()
        }
    }

    fun jumpToVerse(track: DevotionalAartiTrack, verseIdx: Int) {
        activeTrack = track
        if (verseIdx !in track.verses.indices) return
        currentVerseIndex = verseIdx
        if (isPlaying) {
            speakCurrentVerse()
        }
    }

    private fun isLanguageAvailable(result: Int): Boolean =
        result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED

    private fun speakCurrentVerse() {
        val engine = tts ?: return
        val verse = activeTrack.verses.getOrNull(currentVerseIndex) ?: return
        if (!isReady) return

        val langCode = activeLanguageCode.lowercase().ifBlank { "hi" }
        val preferredLocale = Locale.forLanguageTag("$langCode-IN")
        val speakText: String = if (langCode == "en") {
            engine.language = Locale.forLanguageTag("en-IN")
            verse.transliteration
        } else if (isLanguageAvailable(engine.setLanguage(preferredLocale))) {
            verse.scriptTextFor(langCode)
        } else if (isLanguageAvailable(engine.setLanguage(Locale.forLanguageTag("hi-IN")))) {
            verse.nativeScriptLine
        } else {
            engine.language = Locale.forLanguageTag("en-IN")
            verse.transliteration
        }

        engine.setSpeechRate(0.86f)
        engine.speak(
            speakText,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "aarti_${activeTrack.id}_v${currentVerseIndex}_${System.currentTimeMillis()}"
        )
    }

    fun stop() {
        isPlaying = false
        tts?.stop()
    }

    fun shutdown() {
        isDisposed = true
        isPlaying = false
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

internal suspend fun playTempleBellChime(droneHz: Double) {
    kotlinx.coroutines.withContext(Dispatchers.IO) {
        runCatching {
            val sampleRate = 22050
            val durationSamples = (sampleRate * 0.72).toInt()
            val pcm = ShortArray(durationSamples)
            val bellFreq = 1046.5 // Clear auspicious brass temple bell overtone
            val harmonic2 = bellFreq * 2.01
            val tanpura = droneHz.coerceIn(110.0, 220.0)

            for (i in 0 until durationSamples) {
                val t = i.toDouble() / sampleRate.toDouble()
                val envBell = exp(-t * 4.5)
                val envDrone = exp(-t * 1.4) * (1.0 - exp(-t * 24.0))
                val sample =
                    0.46 * envBell * sin(2.0 * PI * bellFreq * t) +
                        0.18 * envBell * sin(2.0 * PI * harmonic2 * t) +
                        0.22 * envDrone * sin(2.0 * PI * tanpura * t)
                pcm[i] = (sample * Short.MAX_VALUE * 0.7).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            kotlinx.coroutines.delay(750L)
            track.stop()
            track.release()
        }
    }
}

@Composable
fun DevotionalAartiPlayerCard(
    language: IndianLanguage,
    selectedDate: CalendarDate,
    holidaysToday: List<HolidayRecord> = emptyList(),
    smartFeaturesAutoState: SmartFeaturesAutoState = SmartFeaturesAutoState(),
    externalPlayNonce: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val controller = remember(context) { DevotionalAartiPlayerController(context) }

    LaunchedEffect(language.code) {
        controller.activeLanguageCode = language.code
    }

    DisposableEffect(controller) {
        onDispose { controller.shutdown() }
    }

    val autoRecommended = remember(selectedDate, holidaysToday, smartFeaturesAutoState.recommendedAartiId) {
        if (holidaysToday.isNotEmpty()) {
            DevotionalAartiEngine.recommendedTrackForDate(
                year = selectedDate.year,
                monthOneBased = selectedDate.month,
                day = selectedDate.day,
                todayHolidays = holidaysToday
            )
        } else {
            DevotionalAartiEngine.recommendedTrackForDate(
                year = selectedDate.year,
                monthOneBased = selectedDate.month,
                day = selectedDate.day,
                todayHolidays = emptyList()
            )
        }
    }

    var selectedTrackId by remember { mutableStateOf(autoRecommended.id) }
    LaunchedEffect(autoRecommended.id) {
        if (!controller.isPlaying) {
            selectedTrackId = autoRecommended.id
        }
    }

    val activeTrack = remember(selectedTrackId) { DevotionalAartiEngine.trackById(selectedTrackId) }
    LaunchedEffect(externalPlayNonce) {
        if (externalPlayNonce > 0) {
            selectedTrackId = autoRecommended.id
            scope.launch { playTempleBellChime(autoRecommended.droneFrequencyHz) }
            controller.play(autoRecommended)
        }
    }
    val verseIdx = controller.currentVerseIndex.coerceIn(0, (activeTrack.verses.size - 1).coerceAtLeast(0))
    val activeVerse = activeTrack.verses.getOrNull(verseIdx)
    val progress = if (activeTrack.verses.isNotEmpty()) (verseIdx + 1).toFloat() / activeTrack.verses.size.toFloat() else 0f

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("devotional_aarti_player_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Guided Aarti and Chalisa Player",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Guided Aarti, Chalisa & Mantra",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${activeTrack.deity} · ${activeTrack.categoryLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (activeTrack.id == autoRecommended.id) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Auto-Today",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Horizontal track selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DevotionalAartiEngine.TRACKS.forEach { track ->
                    val isAuto = track.id == autoRecommended.id
                    FilterChip(
                        selected = track.id == activeTrack.id,
                        onClick = {
                            selectedTrackId = track.id
                            controller.selectTrack(track)
                        },
                        label = {
                            Text(
                                text = if (isAuto) "★ ${track.deity}" else track.deity,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("aarti_track_${track.id}")
                    )
                }
            }

            if (activeVerse != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeTrack.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Verse ${activeVerse.indexOneBased}/${activeTrack.verses.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        val localizedScriptLine = remember(activeVerse, language.code) {
                            activeVerse.scriptTextFor(language.code)
                        }
                        Text(
                            text = localizedScriptLine,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("aarti_verse_script_text")
                        )
                        Text(
                            text = activeVerse.transliteration,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = activeVerse.meaning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Playback controls (>=48dp touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { controller.previousVerse(activeTrack) },
                    modifier = Modifier.testTag("aarti_prev_verse_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous verse"
                    )
                }

                Button(
                    onClick = {
                        if (!controller.isPlaying) {
                            scope.launch { playTempleBellChime(activeTrack.droneFrequencyHz) }
                        }
                        controller.togglePlayPause(activeTrack)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("aarti_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (controller.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (controller.isPlaying) "Pause Chanting" else "Play Verse & Bell")
                }

                IconButton(
                    onClick = { controller.nextVerse(activeTrack) },
                    modifier = Modifier.testTag("aarti_next_verse_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next verse"
                    )
                }

                FilledTonalButton(
                    onClick = { scope.launch { playTempleBellChime(activeTrack.droneFrequencyHz) } },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("aarti_bell_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = "Ring temple bell chime",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Bell")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Script: ${language.scriptName} · Chants in ${language.nativeName} when supported",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                OutlinedButton(
                    onClick = { controller.loopEnabled = !controller.loopEnabled },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("aarti_loop_toggle_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Repeat,
                        contentDescription = "Toggle verse loop",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (controller.loopEnabled) "Loop On" else "Loop Off")
                }
            }
        }
    }
}
