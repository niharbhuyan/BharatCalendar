package com.example.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.CulturalQaDomain
import com.example.data.ai.CulturalWisdomTopic
import com.example.data.ai.GroundingSource
import com.example.data.ai.HighThinkingQaTurn
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.KundliMilanMatchResult
import com.example.data.panchang.CompatibilityRelationType
import com.example.data.panchang.KundliPartnerProfile
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.localization.LocalDynamicAppStrings
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.viewmodel.AiQueryMode
import com.example.viewmodel.AiTextUiState
import com.example.viewmodel.CulturalWisdomQa
import com.example.viewmodel.HighThinkingQaUiState
import com.example.viewmodel.KundliAiUiState

private enum class AiPanditSubTab {
    CULTURAL_QA,
    KUNDLI_MATCH,
    LIVE_WISDOM
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiPanditScreen(
    language: IndianLanguage,
    selectedState: IndianState,
    panchang: PanchangInfo,
    queryMode: AiQueryMode,
    wisdomTopic: CulturalWisdomTopic,
    queryInput: String,
    uiState: AiTextUiState,
    wisdomHistory: List<CulturalWisdomQa>,
    onModeChange: (AiQueryMode) -> Unit,
    onTopicChange: (CulturalWisdomTopic) -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSelectQuickPrompt: (String, AiQueryMode) -> Unit,
    onClearHistory: () -> Unit,
    activeAlmanacName: String = "Drik Panchang",
    culturalQaDomain: CulturalQaDomain = CulturalQaDomain.INDIAN_TRADITIONS,
    culturalQaInput: String = "",
    culturalQaState: HighThinkingQaUiState = HighThinkingQaUiState.Idle,
    culturalQaThread: List<HighThinkingQaTurn> = emptyList(),
    onSelectCulturalQaDomain: (CulturalQaDomain) -> Unit = {},
    onCulturalQaInputChange: (String) -> Unit = {},
    onAskHighThinkingCulturalQa: (String, CulturalQaDomain?) -> Unit = { _, _ -> },
    onClearCulturalQaThread: () -> Unit = {},
    userRashi: VedicRashi = VedicRashi.MESHA,
    userNakshatraIndex: Int = 0,
    kundliPartner1: KundliPartnerProfile = KundliPartnerProfile(name = "Partner 1"),
    kundliPartner2: KundliPartnerProfile = KundliPartnerProfile(name = "Partner 2", selectedRashi = VedicRashi.SIMHA, selectedNakshatraIndex = 10),
    kundliRelationType: CompatibilityRelationType = CompatibilityRelationType.MARRIAGE,
    kundliFocusQuestion: String = "",
    kundliAiState: KundliAiUiState = KundliAiUiState.Idle,
    onUpdateKundliPartner1: (KundliPartnerProfile) -> Unit = {},
    onUpdateKundliPartner2: (KundliPartnerProfile) -> Unit = {},
    onSwapKundliPartners: () -> Unit = {},
    onSelectKundliRelationType: (CompatibilityRelationType) -> Unit = {},
    onKundliFocusQuestionChange: (String) -> Unit = {},
    onUseMyChartForKundliPartner1: () -> Unit = {},
    onAnalyzeKundliWithGemini: (KundliMilanMatchResult) -> Unit = {},
    onOpenKundliCalculator: (() -> Unit)? = null
) {
    val strings = LocalCalendarStrings.current
    val dynamicStrings = LocalDynamicAppStrings.current
    val uriHandler = LocalUriHandler.current
    val ultraHd4k = LocalUltraHd4kConfig.current
    val audioSpeaker = rememberPanchangAudioSpeaker()
    var activeSubTab by rememberSaveable { mutableStateOf(AiPanditSubTab.CULTURAL_QA) }

    // If an external tab (Calendar/Festivals) launches a Live Search or Cultural Wisdom query,
    // automatically reveal the Live Search / Wisdom panel so the streaming answer is visible immediately.
    LaunchedEffect(uiState) {
        if (uiState is AiTextUiState.Loading || uiState is AiTextUiState.Streaming) {
            activeSubTab = AiPanditSubTab.LIVE_WISDOM
        }
    }

    val voiceInputLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = matches?.firstOrNull()?.trim().orEmpty()
            if (spokenText.isNotEmpty()) {
                onQueryChange(spokenText)
                onSubmit()
            }
        }
    }

    val starters = buildStarters(
        mode = queryMode,
        topic = wisdomTopic,
        state = selectedState,
        panchang = panchang
    )

    val controlsBlock: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = dynamicStrings.culturalWisdomTitle,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${dynamicStrings.culturalWisdomTitle} · ${strings.navAiPandit}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${dynamicStrings.askAboutSubtitle} (${language.nativeName}) · ${selectedState.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Today's Panchang Awareness Card with 1-tap Ask
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = strings.panchangTitle,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${panchang.hinduMasaName} · ${panchang.tithiName} (${panchang.pakshaName})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${strings.nakshatraLabel}: ${panchang.nakshatraName} · ${strings.yogaLabel}: ${panchang.yogaName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = {
                                onTopicChange(CulturalWisdomTopic.PANCHANG)
                                onSelectQuickPrompt(
                                    "Explain the spiritual, cultural, and practical significance of today's Panchang: ${panchang.tithiName} (${panchang.pakshaName}), ${panchang.nakshatraName} Nakshatra, ${panchang.yogaName} Yoga, and ${panchang.karanaName} Karana in ${panchang.hinduMasaName} for ${selectedState.displayName}.",
                                    AiQueryMode.CULTURAL_WISDOM
                                )
                            },
                            modifier = Modifier.testTag("ask_today_panchang_wisdom_button")
                        ) {
                            Text("Ask Today", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Mode Switcher: Cultural Wisdom, Live Search, Deep Thinking
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = queryMode == AiQueryMode.CULTURAL_WISDOM,
                        onClick = { onModeChange(AiQueryMode.CULTURAL_WISDOM) },
                        label = { Text(dynamicStrings.culturalWisdomTitle, fontWeight = FontWeight.SemiBold) },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("ai_mode_cultural_wisdom_chip")
                    )
                    FilterChip(
                        selected = queryMode == AiQueryMode.LIVE_SEARCH,
                        onClick = { onModeChange(AiQueryMode.LIVE_SEARCH) },
                        label = { Text(strings.liveSearchLabel, fontWeight = FontWeight.SemiBold) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("ai_mode_search_chip")
                    )
                    FilterChip(
                        selected = queryMode == AiQueryMode.DEEP_THINKING,
                        onClick = { onModeChange(AiQueryMode.DEEP_THINKING) },
                        label = { Text(strings.deepThinkingLabel, fontWeight = FontWeight.SemiBold) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("ai_mode_thinking_chip")
                    )
                }

                // Topic Filter Chips when in Cultural Wisdom mode
                if (queryMode == AiQueryMode.CULTURAL_WISDOM) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CulturalWisdomTopic.entries.forEach { topic ->
                            FilterChip(
                                selected = wisdomTopic == topic,
                                onClick = { onTopicChange(topic) },
                                label = { Text(topic.label) },
                                modifier = Modifier.testTag("wisdom_topic_${topic.name.lowercase()}")
                            )
                        }
                    }
                }

                // Question Input Field with Voice Dictation Button
                OutlinedTextField(
                    value = queryInput,
                    onValueChange = onQueryChange,
                    label = {
                        Text(
                            when (queryMode) {
                                AiQueryMode.CULTURAL_WISDOM -> "Ask Cultural Wisdom"
                                AiQueryMode.LIVE_SEARCH -> strings.liveSearchLabel
                                AiQueryMode.DEEP_THINKING -> strings.deepThinkingLabel
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            when (queryMode) {
                                AiQueryMode.CULTURAL_WISDOM ->
                                    "Ask about a festival story, regional custom, Vrat ritual, or Tithi/Nakshatra meaning…"
                                AiQueryMode.LIVE_SEARCH ->
                                    "Ask for live holiday dates, IST Muhurat timings, or state notifications…"
                                AiQueryMode.DEEP_THINKING ->
                                    "Ask a deep astronomical, historical, or multi-day cultural planning question…"
                            }
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                runCatching {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(
                                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                        )
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "${language.code}-IN")
                                        putExtra(
                                            RecognizerIntent.EXTRA_PROMPT,
                                            "Speak your question in ${language.nativeName}"
                                        )
                                    }
                                    voiceInputLauncher.launch(intent)
                                }
                            },
                            modifier = Modifier.testTag("ai_voice_input_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "Voice Input Question",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_query_input")
                )

                Button(
                    onClick = onSubmit,
                    enabled = queryInput.isNotBlank() && uiState !is AiTextUiState.Loading,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ai_submit_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when (queryMode) {
                            AiQueryMode.CULTURAL_WISDOM -> "Ask Cultural Wisdom in ${language.nativeName}"
                            AiQueryMode.LIVE_SEARCH -> "Search Live Web in ${language.nativeName}"
                            AiQueryMode.DEEP_THINKING -> "Analyze Deeply in ${language.nativeName}"
                        }
                    )
                }
            }
    }

    val responseBlock: @Composable () -> Unit = {
            when (uiState) {
                is AiTextUiState.Idle -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Explore Indian Cultural Wisdom in ${language.nativeName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Ask any question about regional festivals, rituals, Vrat significance, or today's Panchang limbs. Tap any curated topic prompt below or type your own question.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is AiTextUiState.Loading -> {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 3.dp)
                            Column {
                                Text(
                                    text = when (uiState.mode) {
                                        AiQueryMode.CULTURAL_WISDOM -> "Gathering Cultural Wisdom…"
                                        AiQueryMode.LIVE_SEARCH -> "Searching live web data…"
                                        AiQueryMode.DEEP_THINKING -> "Reasoning deeply (High Thinking)…"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Preparing answer in ${language.nativeName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                is AiTextUiState.Streaming -> {
                    ResponseResultCard(
                        mode = uiState.mode,
                        text = uiState.text,
                        sources = uiState.sources,
                        searchQueries = uiState.searchQueries,
                        isStreaming = true,
                        isSpeaking = audioSpeaker.isSpeakingAudio,
                        onToggleSpeak = { audioSpeaker.toggleSpeak(uiState.text, language.code) },
                        onOpenSource = { url -> runCatching { uriHandler.openUri(url) } },
                        onCrossModeAction = null
                    )
                }

                is AiTextUiState.Success -> {
                    ResponseResultCard(
                        mode = uiState.mode,
                        text = uiState.text,
                        sources = uiState.sources,
                        searchQueries = uiState.searchQueries,
                        isStreaming = false,
                        isSpeaking = audioSpeaker.isSpeakingAudio,
                        onToggleSpeak = { audioSpeaker.toggleSpeak(uiState.text, language.code) },
                        onOpenSource = { url -> runCatching { uriHandler.openUri(url) } },
                        onCrossModeAction = { targetMode ->
                            onSelectQuickPrompt(queryInput, targetMode)
                        }
                    )
                }

                is AiTextUiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cultural_wisdom_error_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = uiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            OutlinedButton(onClick = onSubmit) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }
    }

    val startersBlock: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = when (queryMode) {
                        AiQueryMode.CULTURAL_WISDOM -> "Suggested ${wisdomTopic.label} Questions"
                        AiQueryMode.LIVE_SEARCH -> "Live Search Prompts"
                        AiQueryMode.DEEP_THINKING -> "Deep Thinking Prompts"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                starters.forEachIndexed { idx, prompt ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectQuickPrompt(prompt, queryMode) }
                            .testTag("wisdom_starter_$idx")
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
    }

    val historyItems: LazyListScope.() -> Unit = {
        // Session Q&A History
        if (wisdomHistory.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Cultural Wisdom Q&A (${wisdomHistory.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onClearHistory) {
                        Icon(
                            Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear Cultural Wisdom history"
                        )
                    }
                }
            }

            items(wisdomHistory, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onModeChange(item.mode)
                            onQueryChange(item.question)
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = item.topic.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            if (item.sources.isNotEmpty()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "${item.sources.size} Sources",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = item.question,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = item.answer,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cultural_wisdom_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SegmentedButton(
                selected = activeSubTab == AiPanditSubTab.CULTURAL_QA,
                onClick = { activeSubTab = AiPanditSubTab.CULTURAL_QA },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                icon = {
                    Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("tab_high_thinking_cultural_qa")
            ) {
                Text("Cultural Q&A", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = activeSubTab == AiPanditSubTab.KUNDLI_MATCH,
                onClick = { activeSubTab = AiPanditSubTab.KUNDLI_MATCH },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                icon = {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("tab_ai_kundli_matching")
            ) {
                Text("Kundli Match", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = activeSubTab == AiPanditSubTab.LIVE_WISDOM,
                onClick = { activeSubTab = AiPanditSubTab.LIVE_WISDOM },
                shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                icon = {
                    Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("tab_live_search_wisdom")
            ) {
                Text("Live Search", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        if (activeSubTab == AiPanditSubTab.CULTURAL_QA) {
            HighThinkingCulturalQaContent(
                language = language,
                selectedState = selectedState,
                activeAlmanacName = activeAlmanacName,
                panchang = panchang,
                selectedDomain = culturalQaDomain,
                questionInput = culturalQaInput,
                qaState = culturalQaState,
                qaThread = culturalQaThread,
                onSelectDomain = onSelectCulturalQaDomain,
                onQuestionInputChange = onCulturalQaInputChange,
                onSubmitQuestion = onAskHighThinkingCulturalQa,
                onClearThread = onClearCulturalQaThread,
                onVerifyLiveDates = { q ->
                    activeSubTab = AiPanditSubTab.LIVE_WISDOM
                    onSelectQuickPrompt(q, AiQueryMode.LIVE_SEARCH)
                },
                modifier = Modifier.weight(1f)
            )
            return
        }

        if (activeSubTab == AiPanditSubTab.KUNDLI_MATCH) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = ultraHd4k.maxContentWidth)
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "ai_pandit_kundli_matching_card") {
                    AiKundliMatchingCard(
                        partner1 = kundliPartner1,
                        partner2 = kundliPartner2,
                        relationType = kundliRelationType,
                        focusQuestion = kundliFocusQuestion,
                        aiUiState = kundliAiState,
                        language = language,
                        selectedState = selectedState,
                        userRashi = userRashi,
                        userNakshatraIndex = userNakshatraIndex,
                        onUpdatePartner1 = onUpdateKundliPartner1,
                        onUpdatePartner2 = onUpdateKundliPartner2,
                        onSwapPartners = onSwapKundliPartners,
                        onSelectRelationType = onSelectKundliRelationType,
                        onFocusQuestionChange = onKundliFocusQuestionChange,
                        onUseMyChartForPartner1 = onUseMyChartForKundliPartner1,
                        onAnalyzeWithGemini = onAnalyzeKundliWithGemini,
                        onAskFollowUpInPandit = { prompt ->
                            activeSubTab = AiPanditSubTab.LIVE_WISDOM
                            onSelectQuickPrompt(prompt, AiQueryMode.DEEP_THINKING)
                        },
                        onOpenFullCalculator = onOpenKundliCalculator
                    )
                }
            }
            return
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
        if (maxWidth >= 1000.dp) {
            Row(
                modifier = Modifier
                    .widthIn(max = ultraHd4k.maxContentWidth)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.44f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    controlsBlock()
                    startersBlock()
                }
                LazyColumn(
                    modifier = Modifier
                        .weight(0.56f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item { responseBlock() }
                    historyItems()
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { controlsBlock() }
                item { responseBlock() }
                item { startersBlock() }
                historyItems()
            }
        }
        }
    }
}

private fun buildStarters(
    mode: AiQueryMode,
    topic: CulturalWisdomTopic,
    state: IndianState,
    panchang: PanchangInfo
): List<String> = when (mode) {
    AiQueryMode.LIVE_SEARCH -> listOf(
        "Official ${state.displayName} public and bank holidays in 2026",
        "Exact Diwali 2026 Lakshmi Puja Muhurat timings in IST",
        "Upcoming Purnima and Ekadashi dates this month"
    )

    AiQueryMode.DEEP_THINKING -> listOf(
        "Explain how Adhik Maas reconciles lunar & solar Indian calendars across Vikram Samvat, Tamil, and Bengali traditions",
        "Compare harvest festival astronomy and customs of Pongal, Makar Sankranti, Lohri, and Magh Bihu",
        "Design a 5-day regional Diwali celebration plan with traditional rituals and significance for ${state.displayName}"
    )

    AiQueryMode.CULTURAL_WISDOM -> when (topic) {
        CulturalWisdomTopic.ALL -> listOf(
            "What is the cultural and spiritual significance of ${panchang.tithiName} Tithi and ${panchang.nakshatraName} Nakshatra?",
            "Tell me about iconic traditional festivals and customs celebrated in ${state.displayName}",
            "Why do Ekadashi, Purnima, and Amavasya hold special Vrat significance in Indian traditions?"
        )

        CulturalWisdomTopic.FESTIVALS -> listOf(
            "What stories and symbols unite Diwali, Navratri, and Holi across different states of India?",
            "How are regional New Year festivals like Ugadi, Gudi Padwa, Pohela Boishakh, Vishu, and Pana Sankranti celebrated?",
            "Explain the major regional harvest festivals celebrated in ${state.displayName}"
        )

        CulturalWisdomTopic.TRADITIONS -> listOf(
            "Why are lamps (diyas), rangoli/alpana/kolam, and mango leaves used in Indian auspicious rituals?",
            "Explain traditional Vrat fasting etiquette, Sankalpa, and Parana customs",
            "Describe traditional festive foods and temple customs unique to ${state.displayName}"
        )

        CulturalWisdomTopic.MYTHOLOGY -> listOf(
            "Explain the philosophical symbolism of Samudra Manthan and the emergence of Lakshmi and Dhanvantari",
            "How are the Dashavatara narratives connected to major Indian festivals throughout the year?",
            "Share regional Ramayana, Mahabharata, and Devi legends celebrated in ${state.displayName}"
        )

        CulturalWisdomTopic.PANCHANG -> listOf(
            "What do the 5 limbs of Panchang (Tithi, Vara, Nakshatra, Yoga, Karana) represent spiritually and astronomically?",
            "Explain the significance of today's ${panchang.tithiName} (${panchang.pakshaName}) and ${panchang.nakshatraName} Nakshatra",
            "How are Abhijit Muhurat (${panchang.abhijitMuhurat}) and Rahu Kaal (${panchang.rahuKaal}) understood in daily life?"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResponseResultCard(
    mode: AiQueryMode,
    text: String,
    sources: List<GroundingSource>,
    searchQueries: List<String>,
    isStreaming: Boolean,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onOpenSource: (String) -> Unit,
    onCrossModeAction: ((AiQueryMode) -> Unit)?
) {
    val dynamicStrings = LocalDynamicAppStrings.current
    val isSearchGrounded = mode == AiQueryMode.LIVE_SEARCH || sources.isNotEmpty() || searchQueries.isNotEmpty()
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cultural_wisdom_response_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = when (mode) {
                            AiQueryMode.CULTURAL_WISDOM -> MaterialTheme.colorScheme.primaryContainer
                            AiQueryMode.LIVE_SEARCH -> MaterialTheme.colorScheme.tertiaryContainer
                            AiQueryMode.DEEP_THINKING -> MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = when (mode) {
                                AiQueryMode.CULTURAL_WISDOM -> dynamicStrings.culturalWisdomTitle
                                AiQueryMode.LIVE_SEARCH -> "Google Search Grounded"
                                AiQueryMode.DEEP_THINKING -> "High Thinking Analysis"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (isSearchGrounded && mode != AiQueryMode.LIVE_SEARCH) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Google Search Grounded",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (isStreaming) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    }
                }
                IconButton(
                    onClick = onToggleSpeak,
                    modifier = Modifier.testTag("wisdom_tts_listen_button")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen to Cultural Wisdom Answer",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!isStreaming && onCrossModeAction != null) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (mode != AiQueryMode.LIVE_SEARCH) {
                        AssistChip(
                            onClick = { onCrossModeAction(AiQueryMode.LIVE_SEARCH) },
                            label = { Text("Verify Live Dates") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(15.dp))
                            }
                        )
                    }
                    if (mode != AiQueryMode.DEEP_THINKING) {
                        AssistChip(
                            onClick = { onCrossModeAction(AiQueryMode.DEEP_THINKING) },
                            label = { Text("Deepen Analysis") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(15.dp))
                            }
                        )
                    }
                }
            }

            if (searchQueries.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Google Search Queries",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        searchQueries.take(4).forEach { q ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "🔍 $q",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (sources.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Verified Web Sources (${sources.size})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.tertiary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sources.take(6).forEachIndexed { idx, src ->
                        val domainSuffix = src.domain.takeIf { it.isNotBlank() && !src.title.equals(it, ignoreCase = true) }
                        val chipLabel = if (domainSuffix != null) "${src.title} · $domainSuffix" else src.title
                        AssistChip(
                            onClick = { onOpenSource(src.url) },
                            label = {
                                Text(
                                    text = chipLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            modifier = Modifier.testTag("grounded_source_chip_$idx")
                        )
                    }
                }
            }
        }
    }
}
