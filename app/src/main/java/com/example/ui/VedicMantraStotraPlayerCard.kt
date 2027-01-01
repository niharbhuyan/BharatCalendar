package com.example.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.StotraCategory
import com.example.data.panchang.StotraVerse
import com.example.data.panchang.VedicMantraStotraEngine
import com.example.data.panchang.VedicStotraTrack
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

enum class MantraPlaybackMode(val label: String) {
    SANSKRIT_ONLY("Sanskrit Only"),
    CHANT_AND_TRANSLATION("Sanskrit + Meaning")
}

private enum class UtteranceStage {
    CHANT_SANSKRIT,
    SPEAK_TRANSLATION
}

/**
 * Continuous meditative Sa-Pa-Sa Tanpura Nada Shruti drone synthesizer using AudioTrack.
 */
private class TanpuraDronePlayer {
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var droneJob: Job? = null
    @Volatile
    private var activeTrack: AudioTrack? = null

    fun start(baseHz: Double) {
        stop()
        val safeBaseHz = baseHz.coerceIn(100.0, 220.0)
        droneJob = ioScope.launch {
            val sampleRate = 22050
            val chunkSamples = sampleRate / 5 // 200ms streaming chunk
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(chunkSamples * 2)

            val track = runCatching {
                AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBufBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            activeTrack = track
            val pcm = ShortArray(chunkSamples)
            val paHz = safeBaseHz * 1.5
            val upperSaHz = safeBaseHz * 2.0
            var sampleCursor = 0L

            runCatching {
                track.play()
                while (isActive) {
                    for (i in 0 until chunkSamples) {
                        val idx = sampleCursor + i
                        val t = idx.toDouble() / sampleRate.toDouble()
                        val fadeIn = (t / 0.4).coerceIn(0.0, 1.0)
                        val breath = 0.85 + 0.15 * sin(2.0 * PI * 0.22 * t)
                        val wave = (
                            0.50 * sin(2.0 * PI * safeBaseHz * t) +
                                0.30 * sin(2.0 * PI * paHz * t) +
                                0.15 * sin(2.0 * PI * upperSaHz * t) +
                                0.05 * sin(2.0 * PI * (safeBaseHz * 3.0) * t)
                            ) * fadeIn * breath
                        pcm[i] = (wave * Short.MAX_VALUE * 0.14)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    sampleCursor += chunkSamples
                    val written = track.write(pcm, 0, chunkSamples)
                    if (written < 0) break
                }
            }
            runCatching {
                track.stop()
                track.release()
            }
            if (activeTrack === track) {
                activeTrack = null
            }
        }
    }

    fun stop() {
        droneJob?.cancel()
        droneJob = null
        val track = activeTrack
        activeTrack = null
        if (track != null) {
            runCatching {
                track.pause()
                track.flush()
                track.stop()
                track.release()
            }
        }
    }

    fun shutdown() {
        stop()
        ioScope.cancel()
    }
}

class VedicMantraAudioController(context: Context) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val dronePlayer = TanpuraDronePlayer()
    private val fxScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var isDisposed = false
    private var activeTrack: VedicStotraTrack = VedicMantraStotraEngine.TRACKS.first()
    private var activeUtteranceId: String? = null
    private var utteranceStage = UtteranceStage.CHANT_SANSKRIT

    var activeLanguageCode: String = "sa"

    var isPlaying by mutableStateOf(false)
        private set

    var isDroneActive by mutableStateOf(false)
        private set

    var playbackMode by mutableStateOf(MantraPlaybackMode.SANSKRIT_ONLY)

    var speechRate by mutableFloatStateOf(0.85f)
        private set

    /**
     * Japa repeat goal: 1, 3, 11, or -1 for continuous loop.
     */
    var japaTargetCount by mutableIntStateOf(1)

    var completedRecitations by mutableIntStateOf(0)
        private set

    var currentVerseIndex by mutableIntStateOf(0)
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            mainHandler.post {
                if (!isDisposed) {
                    isTtsReady = (status == TextToSpeech.SUCCESS)
                    if (isTtsReady && isPlaying) {
                        speakCurrentVerse()
                    }
                }
            }
        }.apply {
            setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    // State updates stay on main thread
                }

                override fun onDone(utteranceId: String?) {
                    mainHandler.post {
                        if (isDisposed || !isPlaying || utteranceId != activeUtteranceId) return@post
                        handleUtteranceCompleted()
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    mainHandler.post {
                        if (utteranceId == activeUtteranceId) {
                            isPlaying = false
                            syncDroneState()
                        }
                    }
                }
            })
        }
    }

    private fun handleUtteranceCompleted() {
        val total = activeTrack.verses.size
        if (total == 0) {
            stop()
            return
        }

        if (playbackMode == MantraPlaybackMode.CHANT_AND_TRANSLATION &&
            utteranceStage == UtteranceStage.CHANT_SANSKRIT
        ) {
            utteranceStage = UtteranceStage.SPEAK_TRANSLATION
            speakCurrentVerse()
            return
        }

        utteranceStage = UtteranceStage.CHANT_SANSKRIT
        val nextIdx = currentVerseIndex + 1
        if (nextIdx < total) {
            currentVerseIndex = nextIdx
            speakCurrentVerse()
        } else {
            completedRecitations += 1
            val reachedTarget = japaTargetCount > 0 && completedRecitations >= japaTargetCount
            if (reachedTarget) {
                currentVerseIndex = 0
                stop()
                fxScope.launch {
                    playTempleBellChime(activeTrack.droneFrequencyHz)
                }
            } else {
                currentVerseIndex = 0
                speakCurrentVerse()
            }
        }
    }

    fun selectTrack(track: VedicStotraTrack) {
        if (activeTrack.id == track.id) return
        val wasPlaying = isPlaying
        stop()
        activeTrack = track
        currentVerseIndex = 0
        completedRecitations = 0
        utteranceStage = UtteranceStage.CHANT_SANSKRIT
        if (wasPlaying) {
            play(track)
        } else if (isDroneActive) {
            dronePlayer.start(track.droneFrequencyHz)
        }
    }

    fun play(track: VedicStotraTrack) {
        activeTrack = track
        if (currentVerseIndex !in track.verses.indices) {
            currentVerseIndex = 0
        }
        utteranceStage = UtteranceStage.CHANT_SANSKRIT
        isPlaying = true
        syncDroneState()
        fxScope.launch {
            playTempleBellChime(track.droneFrequencyHz)
        }
        speakCurrentVerse()
    }

    fun togglePlayPause(track: VedicStotraTrack) {
        if (isPlaying) {
            stop()
        } else {
            play(track)
        }
    }

    fun toggleDrone(track: VedicStotraTrack) {
        activeTrack = track
        isDroneActive = !isDroneActive
        syncDroneState()
    }

    fun setPace(rate: Float) {
        speechRate = rate
        if (isPlaying) {
            speakCurrentVerse()
        }
    }

    fun cycleRepeatTarget() {
        japaTargetCount = when (japaTargetCount) {
            1 -> 3
            3 -> 11
            11 -> -1
            else -> 1
        }
        completedRecitations = 0
    }

    fun nextVerse(track: VedicStotraTrack) {
        activeTrack = track
        if (track.verses.isEmpty()) return
        utteranceStage = UtteranceStage.CHANT_SANSKRIT
        currentVerseIndex = (currentVerseIndex + 1) % track.verses.size
        if (isPlaying) {
            speakCurrentVerse()
        }
    }

    fun previousVerse(track: VedicStotraTrack) {
        activeTrack = track
        if (track.verses.isEmpty()) return
        utteranceStage = UtteranceStage.CHANT_SANSKRIT
        currentVerseIndex = if (currentVerseIndex <= 0) track.verses.lastIndex else currentVerseIndex - 1
        if (isPlaying) {
            speakCurrentVerse()
        }
    }

    fun jumpToVerse(track: VedicStotraTrack, verseIndex: Int) {
        activeTrack = track
        if (verseIndex !in track.verses.indices) return
        utteranceStage = UtteranceStage.CHANT_SANSKRIT
        currentVerseIndex = verseIndex
        if (isPlaying) {
            speakCurrentVerse()
        }
    }

    private fun syncDroneState() {
        if (isDroneActive) {
            dronePlayer.start(activeTrack.droneFrequencyHz)
        } else {
            dronePlayer.stop()
        }
    }

    private fun isLanguageAvailable(result: Int): Boolean =
        result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED

    private fun speakCurrentVerse() {
        val engine = tts ?: return
        val verse = activeTrack.verses.getOrNull(currentVerseIndex) ?: return
        if (!isTtsReady) return

        val speakText: String
        if (utteranceStage == UtteranceStage.SPEAK_TRANSLATION) {
            engine.language = Locale.forLanguageTag("en-IN")
            engine.setSpeechRate((speechRate + 0.08f).coerceAtMost(1.05f))
            speakText = verse.englishTranslation
        } else {
            val langCode = activeLanguageCode.lowercase().ifBlank { "sa" }
            val sanskritLocale = Locale.forLanguageTag("sa-IN")
            val hindiLocale = Locale.forLanguageTag("hi-IN")
            val regionalLocale = Locale.forLanguageTag("$langCode-IN")

            speakText = when {
                langCode == "en" -> {
                    if (isLanguageAvailable(engine.setLanguage(hindiLocale))) {
                        verse.sanskritDevanagari
                    } else {
                        engine.language = Locale.forLanguageTag("en-IN")
                        verse.iastTransliteration
                    }
                }
                isLanguageAvailable(engine.setLanguage(sanskritLocale)) -> verse.sanskritDevanagari
                isLanguageAvailable(engine.setLanguage(regionalLocale)) -> verse.scriptForLanguage(langCode)
                isLanguageAvailable(engine.setLanguage(hindiLocale)) -> verse.sanskritDevanagari
                else -> {
                    engine.language = Locale.forLanguageTag("en-IN")
                    verse.iastTransliteration
                }
            }
            engine.setSpeechRate(speechRate)
        }

        val uid = "stotra_${activeTrack.id}_v${currentVerseIndex}_${utteranceStage.name}_${System.currentTimeMillis()}"
        activeUtteranceId = uid
        engine.speak(speakText, TextToSpeech.QUEUE_FLUSH, null, uid)
    }

    fun stop() {
        isPlaying = false
        activeUtteranceId = null
        utteranceStage = UtteranceStage.CHANT_SANSKRIT
        tts?.stop()
        if (!isDroneActive) {
            dronePlayer.stop()
        }
    }

    fun shutdown() {
        isDisposed = true
        isPlaying = false
        isDroneActive = false
        activeUtteranceId = null
        dronePlayer.shutdown()
        fxScope.cancel()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

/**
 * Daily Vedic Mantra & Sacred Stotra Audio Player featuring Aditya Hrudayam,
 * Shree Hanuman Chalisa, Gayatri & Shanti Mantras, Vishnu Sahasranama Dhyana,
 * Shree Suktam, and Shiva Panchakshara Stotram with Sanskrit script, IAST
 * transliteration, English translations, word notes, Japa counter, and Tanpura Nada drone.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VedicMantraStotraPlayerCard(
    selectedDate: CalendarDate,
    panchang: PanchangInfo,
    todayHolidays: List<HolidayRecord>,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val controller = remember(context) { VedicMantraAudioController(context) }

    LaunchedEffect(language.code) {
        controller.activeLanguageCode = language.code
    }

    DisposableEffect(controller) {
        onDispose { controller.shutdown() }
    }

    val recommendedTrack = remember(selectedDate, panchang.tithiName, todayHolidays) {
        VedicMantraStotraEngine.recommendedTrackForDate(
            year = selectedDate.year,
            monthOneBased = selectedDate.month,
            day = selectedDate.day,
            panchang = panchang,
            todayHolidays = todayHolidays
        )
    }

    var selectedCategoryName by rememberSaveable { mutableStateOf(StotraCategory.ALL.name) }
    var selectedTrackId by rememberSaveable { mutableStateOf(recommendedTrack.id) }
    var userPinnedTrack by rememberSaveable { mutableStateOf(false) }
    var lyricsExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(recommendedTrack.id) {
        if (!userPinnedTrack) {
            selectedTrackId = recommendedTrack.id
            controller.selectTrack(recommendedTrack)
        }
    }

    val selectedCategory = StotraCategory.entries.firstOrNull {
        it.name == selectedCategoryName
    } ?: StotraCategory.ALL

    val filteredTracks = remember(selectedCategory) {
        VedicMantraStotraEngine.filterTracks(selectedCategory)
    }

    val activeTrack = remember(selectedTrackId, filteredTracks) {
        filteredTracks.firstOrNull { it.id == selectedTrackId }
            ?: VedicMantraStotraEngine.trackById(selectedTrackId)
    }

    LaunchedEffect(activeTrack.id) {
        controller.selectTrack(activeTrack)
    }

    val currentVerseIdx = controller.currentVerseIndex.coerceIn(0, activeTrack.verses.lastIndex.coerceAtLeast(0))
    val currentVerse: StotraVerse? = activeTrack.verses.getOrNull(currentVerseIdx)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (controller.isPlaying || controller.isDroneActive) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("vedic_mantra_stotra_player_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Header & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SelfImprovement,
                                contentDescription = "Vedic Mantra and Stotra Audio Player",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Vedic Mantra & Stotra Player",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Aditya Hrudayam · Hanuman Chalisa · Sanskrit & Meanings",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val statusText = when {
                    controller.isPlaying && controller.isDroneActive -> "Chanting + Nada"
                    controller.isPlaying -> "Chanting"
                    controller.isDroneActive -> "Tanpura On"
                    else -> "Ready"
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (controller.isPlaying || controller.isDroneActive) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (controller.isPlaying || controller.isDroneActive) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // 2. Daily Panchang Recommendation Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Recommended stotra for today",
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Today's Pick: ${recommendedTrack.title} (${recommendedTrack.bestTimeHint})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (activeTrack.id != recommendedTrack.id) {
                        TextButton(
                            onClick = {
                                userPinnedTrack = false
                                selectedCategoryName = StotraCategory.ALL.name
                                selectedTrackId = recommendedTrack.id
                                controller.selectTrack(recommendedTrack)
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("mantra_use_daily_pick_button")
                        ) {
                            Text("Select")
                        }
                    }
                }
            }

            // 3. Stotra Category Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StotraCategory.entries.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategoryName = category.name
                            val catTracks = VedicMantraStotraEngine.filterTracks(category)
                            if (catTracks.none { it.id == activeTrack.id } && catTracks.isNotEmpty()) {
                                userPinnedTrack = true
                                selectedTrackId = catTracks.first().id
                            }
                        },
                        label = { Text(category.label, maxLines = 1) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mantra_category_${category.id}")
                    )
                }
            }

            // 4. Sacred Hymn Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredTracks.forEach { track ->
                    val selected = track.id == activeTrack.id
                    val countLabel = language.formatNumber(track.verses.size, useNativeNumerals)
                    FilterChip(
                        selected = selected,
                        onClick = {
                            userPinnedTrack = true
                            selectedTrackId = track.id
                            controller.selectTrack(track)
                        },
                        label = {
                            Text(
                                text = "${track.title} ($countLabel)",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mantra_track_${track.id}")
                    )
                }
            }

            // 5. Active Track Scripture & Benefits Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeTrack.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${activeTrack.sanskritTitle} · ${activeTrack.deity}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "${activeTrack.droneFrequencyHz.toInt()} Hz",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = "Scripture reference",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = activeTrack.scriptureSource,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Best recitation timing",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Best Time: ${activeTrack.bestTimeHint}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = activeTrack.benefitsSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 6. Active Verse Spotlight (Sanskrit + IAST + English Translation + Word Notes)
            if (currentVerse != null) {
                val totalVerses = activeTrack.verses.size.coerceAtLeast(1)
                val progressFraction = (currentVerseIdx + 1).toFloat() / totalVerses.toFloat()
                val verseIndexFormatted = language.formatNumber(currentVerseIdx + 1, useNativeNumerals)
                val totalVersesFormatted = language.formatNumber(totalVerses, useNativeNumerals)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mantra_active_verse_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentVerse.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "$verseIndexFormatted / $totalVersesFormatted",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = currentVerse.scriptForLanguage(language.code),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = currentVerse.iastTransliteration,
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = currentVerse.englishTranslation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currentVerse.keyWordsNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 7. Audio Transport & Sacred Bell Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { controller.previousVerse(activeTrack) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mantra_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous verse"
                    )
                }

                Button(
                    onClick = { controller.togglePlayPause(activeTrack) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("mantra_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (controller.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (controller.isPlaying) "Pause chanting" else "Play chanting",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (controller.isPlaying) "Pause Chant" else "Chant Verse",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalIconButton(
                    onClick = { controller.nextVerse(activeTrack) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mantra_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next verse"
                    )
                }

                FilledTonalIconButton(
                    onClick = {
                        scope.launch {
                            playTempleBellChime(activeTrack.droneFrequencyHz)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mantra_bell_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = "Ring auspicious temple bell"
                    )
                }
            }

            // 8. Tanpura Drone, Mode, Pace & Japa Repeat Bar
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = controller.isDroneActive,
                    onClick = { controller.toggleDrone(activeTrack) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Toggle Tanpura drone",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (controller.isDroneActive) "Tanpura Drone: On" else "Tanpura Drone",
                            maxLines = 1
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("mantra_drone_toggle")
                )

                FilterChip(
                    selected = controller.playbackMode == MantraPlaybackMode.CHANT_AND_TRANSLATION,
                    onClick = {
                        controller.playbackMode = if (controller.playbackMode == MantraPlaybackMode.SANSKRIT_ONLY) {
                            MantraPlaybackMode.CHANT_AND_TRANSLATION
                        } else {
                            MantraPlaybackMode.SANSKRIT_ONLY
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Toggle chant with English meaning",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(controller.playbackMode.label, maxLines = 1)
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("mantra_mode_toggle")
                )

                val paceLabel = when {
                    controller.speechRate <= 0.78f -> "0.75x Slow"
                    controller.speechRate <= 0.90f -> "0.85x Calm"
                    else -> "1.0x Normal"
                }
                FilterChip(
                    selected = controller.speechRate != 0.85f,
                    onClick = {
                        val nextRate = when {
                            controller.speechRate <= 0.78f -> 0.85f
                            controller.speechRate <= 0.90f -> 1.0f
                            else -> 0.75f
                        }
                        controller.setPace(nextRate)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = "Cycle recitation pace",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Pace: $paceLabel", maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("mantra_pace_cycle")
                )

                val goalText = if (controller.japaTargetCount < 0) {
                    "Loop"
                } else {
                    "${language.formatNumber(controller.japaTargetCount, useNativeNumerals)}x"
                }
                val doneText = language.formatNumber(controller.completedRecitations, useNativeNumerals)
                FilterChip(
                    selected = controller.japaTargetCount != 1 || controller.completedRecitations > 0,
                    onClick = { controller.cycleRepeatTarget() },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = "Cycle Japa repeat count",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text("Japa $goalText · Done $doneText", maxLines = 1)
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("mantra_japa_cycle")
                )
            }

            // 9. Expandable Complete Lyrics & Translation Study List
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .heightIn(min = 48.dp)
                    .clickable { lyricsExpanded = !lyricsExpanded }
                    .padding(horizontal = 4.dp, vertical = 8.dp)
                    .testTag("mantra_toggle_lyrics_button"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lyricsExpanded) {
                        "Hide Full Lyrics & Translations (${activeTrack.verses.size})"
                    } else {
                        "View All ${activeTrack.verses.size} Verses, Lyrics & Meanings"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = if (lyricsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (lyricsExpanded) "Collapse verse list" else "Expand verse list",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(
                visible = lyricsExpanded,
                enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeTrack.verses.forEachIndexed { idx, verse ->
                        val isCurrent = idx == currentVerseIdx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f)
                            },
                            border = if (isCurrent) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .heightIn(min = 48.dp)
                                .clickable { controller.jumpToVerse(activeTrack, idx) }
                                .testTag("mantra_verse_item_${activeTrack.id}_${verse.indexOneBased}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = verse.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isCurrent) {
                                        Text(
                                            text = if (controller.isPlaying) "Chanting" else "Selected",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = verse.scriptForLanguage(language.code),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = verse.iastTransliteration,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = verse.englishTranslation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
