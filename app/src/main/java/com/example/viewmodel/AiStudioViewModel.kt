package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.BharatAiService
import com.example.data.ai.CardOverlayTheme
import com.example.data.ai.CulturalQaDomain
import com.example.data.ai.CulturalQaParser
import com.example.data.ai.CulturalWisdomTopic
import com.example.data.ai.FestivalGreetingCatalog
import com.example.data.ai.FestivalLookupScope
import com.example.data.ai.GreetingCardFestival
import com.example.data.ai.GreetingWishTone
import com.example.data.ai.GroundedFestivalVerification
import com.example.data.ai.GroundedLookupParser
import com.example.data.ai.GroundedRegionalLookupResult
import com.example.data.ai.GroundingSource
import com.example.data.ai.HighThinkingQaTurn
import com.example.data.ai.ImageAspectRatioOption
import com.example.data.ai.ImageQualityTier
import com.example.data.ai.AiKundliCompatibilityReport
import com.example.data.ai.ImageResolutionOption
import com.example.data.ai.KundliMatchingAiService
import com.example.data.holidays.IndianState
import com.example.data.panchang.ComprehensiveVedicCompatibilityReport
import com.example.data.panchang.KundliMilanMatchResult
import com.example.data.panchang.CompatibilityRelationType
import com.example.data.panchang.KundliInputMode
import com.example.data.panchang.KundliPartnerProfile
import com.example.data.panchang.SavedKundliMatchRecord
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguage
import com.example.ui.InstantCardTemplate
import com.google.firebase.ai.type.QuotaExceededException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

enum class AiQueryMode {
    CULTURAL_WISDOM,
    LIVE_SEARCH,
    DEEP_THINKING
}

data class CulturalWisdomQa(
    val id: String = UUID.randomUUID().toString(),
    val question: String,
    val answer: String,
    val topic: CulturalWisdomTopic,
    val mode: AiQueryMode,
    val sources: List<GroundingSource> = emptyList(),
    val searchQueries: List<String> = emptyList()
)

sealed interface AiTextUiState {
    data object Idle : AiTextUiState
    data class Loading(val mode: AiQueryMode) : AiTextUiState
    data class Streaming(
        val mode: AiQueryMode,
        val text: String,
        val sources: List<GroundingSource>,
        val searchQueries: List<String> = emptyList()
    ) : AiTextUiState

    data class Success(
        val mode: AiQueryMode,
        val text: String,
        val sources: List<GroundingSource>,
        val searchQueries: List<String> = emptyList()
    ) : AiTextUiState

    data class Error(val message: String) : AiTextUiState
}

sealed interface GroundedFestivalUiState {
    data object Idle : GroundedFestivalUiState
    data class Loading(val festivalTitle: String, val year: Int, val stateName: String) : GroundedFestivalUiState
    data class Streaming(
        val festivalTitle: String,
        val year: Int,
        val stateName: String,
        val partialText: String,
        val sources: List<GroundingSource>,
        val searchQueries: List<String>
    ) : GroundedFestivalUiState

    data class Success(val verification: GroundedFestivalVerification) : GroundedFestivalUiState
    data class Error(val festivalTitle: String, val message: String) : GroundedFestivalUiState
}

sealed interface GroundedLookupUiState {
    data object Idle : GroundedLookupUiState
    data class Loading(
        val queryTitle: String,
        val stateName: String,
        val scope: FestivalLookupScope
    ) : GroundedLookupUiState

    data class Streaming(
        val queryTitle: String,
        val stateName: String,
        val scope: FestivalLookupScope,
        val partialPreview: String,
        val sources: List<GroundingSource>,
        val searchQueries: List<String>
    ) : GroundedLookupUiState

    data class Success(val result: GroundedRegionalLookupResult) : GroundedLookupUiState
    data class Error(
        val queryTitle: String,
        val scope: FestivalLookupScope,
        val message: String
    ) : GroundedLookupUiState
}

sealed interface HighThinkingQaUiState {
    data object Idle : HighThinkingQaUiState
    data class Reasoning(
        val domain: CulturalQaDomain,
        val question: String
    ) : HighThinkingQaUiState

    data class Streaming(
        val domain: CulturalQaDomain,
        val question: String,
        val previewText: String
    ) : HighThinkingQaUiState

    data class Error(
        val domain: CulturalQaDomain,
        val question: String,
        val message: String
    ) : HighThinkingQaUiState
}

sealed interface ImageStudioUiState {
    data object Idle : ImageStudioUiState
    data class Loading(val modelLabel: String, val sizeLabel: String, val ratioLabel: String) : ImageStudioUiState
    data class Success(
        val bitmap: Bitmap,
        val prompt: String,
        val modelLabel: String,
        val sizeLabel: String,
        val ratioLabel: String
    ) : ImageStudioUiState

    data class Error(val message: String) : ImageStudioUiState
}

sealed interface GreetingWishUiState {
    data object Idle : GreetingWishUiState
    data object Loading : GreetingWishUiState
    data object Success : GreetingWishUiState
    data class Error(val message: String) : GreetingWishUiState
}

sealed interface KundliAiUiState {
    data object Idle : KundliAiUiState
    data object Loading : KundliAiUiState
    data class Streaming(
        val charsReceived: Int,
        val phaseLabel: String
    ) : KundliAiUiState

    data class Success(val report: AiKundliCompatibilityReport) : KundliAiUiState
    data class Error(val message: String) : KundliAiUiState
}

class AiStudioViewModel(
    private val aiService: BharatAiService = BharatAiService(),
    private val kundliAiService: KundliMatchingAiService = KundliMatchingAiService()
) : ViewModel() {

    private val _queryMode = MutableStateFlow(AiQueryMode.CULTURAL_WISDOM)
    val queryMode: StateFlow<AiQueryMode> = _queryMode.asStateFlow()

    private val _wisdomTopic = MutableStateFlow(CulturalWisdomTopic.ALL)
    val wisdomTopic: StateFlow<CulturalWisdomTopic> = _wisdomTopic.asStateFlow()

    private val _queryInput = MutableStateFlow("")
    val queryInput: StateFlow<String> = _queryInput.asStateFlow()

    private val _aiTextState = MutableStateFlow<AiTextUiState>(AiTextUiState.Idle)
    val aiTextState: StateFlow<AiTextUiState> = _aiTextState.asStateFlow()

    private val _wisdomHistory = MutableStateFlow<List<CulturalWisdomQa>>(emptyList())
    val wisdomHistory: StateFlow<List<CulturalWisdomQa>> = _wisdomHistory.asStateFlow()

    private val _groundedFestivalState = MutableStateFlow<GroundedFestivalUiState>(GroundedFestivalUiState.Idle)
    val groundedFestivalState: StateFlow<GroundedFestivalUiState> = _groundedFestivalState.asStateFlow()

    private val _groundedLookupState = MutableStateFlow<GroundedLookupUiState>(GroundedLookupUiState.Idle)
    val groundedLookupState: StateFlow<GroundedLookupUiState> = _groundedLookupState.asStateFlow()

    // High-Thinking Cultural Q&A (Indian Traditions, Hindu Mythology, Panchang Rules, Regional Festivals)
    private val _culturalQaDomain = MutableStateFlow(CulturalQaDomain.INDIAN_TRADITIONS)
    val culturalQaDomain: StateFlow<CulturalQaDomain> = _culturalQaDomain.asStateFlow()

    private val _culturalQaInput = MutableStateFlow("")
    val culturalQaInput: StateFlow<String> = _culturalQaInput.asStateFlow()

    private val _culturalQaState = MutableStateFlow<HighThinkingQaUiState>(HighThinkingQaUiState.Idle)
    val culturalQaState: StateFlow<HighThinkingQaUiState> = _culturalQaState.asStateFlow()

    private val _culturalQaThread = MutableStateFlow<List<HighThinkingQaTurn>>(emptyList())
    val culturalQaThread: StateFlow<List<HighThinkingQaTurn>> = _culturalQaThread.asStateFlow()

    // Personalized Festival Greeting Card Studio state
    private val _selectedCardFestival = MutableStateFlow<GreetingCardFestival?>(null)
    val selectedCardFestival: StateFlow<GreetingCardFestival?> = _selectedCardFestival.asStateFlow()

    private val _greetingTitleText = MutableStateFlow("")
    val greetingTitleText: StateFlow<String> = _greetingTitleText.asStateFlow()

    private val _greetingMessageText = MutableStateFlow("")
    val greetingMessageText: StateFlow<String> = _greetingMessageText.asStateFlow()

    private val _recipientName = MutableStateFlow("")
    val recipientName: StateFlow<String> = _recipientName.asStateFlow()

    private val _senderName = MutableStateFlow("")
    val senderName: StateFlow<String> = _senderName.asStateFlow()

    private val _artStyle = MutableStateFlow("Tanjore Gold")
    val artStyle: StateFlow<String> = _artStyle.asStateFlow()

    private val _cardOverlayTheme = MutableStateFlow(CardOverlayTheme.FESTIVE_BANNER)
    val cardOverlayTheme: StateFlow<CardOverlayTheme> = _cardOverlayTheme.asStateFlow()

    private val _instantTemplate = MutableStateFlow(InstantCardTemplate.SINDOOR_CRIMSON_LOTUS)
    val instantTemplate: StateFlow<InstantCardTemplate> = _instantTemplate.asStateFlow()

    private val _includePanchangStamp = MutableStateFlow(true)
    val includePanchangStamp: StateFlow<Boolean> = _includePanchangStamp.asStateFlow()

    private val _wishTone = MutableStateFlow(GreetingWishTone.TRADITIONAL_BLESSING)
    val wishTone: StateFlow<GreetingWishTone> = _wishTone.asStateFlow()

    private val _traditionalSalutationText = MutableStateFlow("")
    val traditionalSalutationText: StateFlow<String> = _traditionalSalutationText.asStateFlow()

    private val _aiWishSuggestions = MutableStateFlow<List<String>>(emptyList())
    val aiWishSuggestions: StateFlow<List<String>> = _aiWishSuggestions.asStateFlow()

    private val _artEditInstruction = MutableStateFlow("")
    val artEditInstruction: StateFlow<String> = _artEditInstruction.asStateFlow()

    private val _greetingWishState = MutableStateFlow<GreetingWishUiState>(GreetingWishUiState.Idle)
    val greetingWishState: StateFlow<GreetingWishUiState> = _greetingWishState.asStateFlow()

    private val _artPrompt = MutableStateFlow("")
    val artPrompt: StateFlow<String> = _artPrompt.asStateFlow()

    private val _qualityTier = MutableStateFlow(ImageQualityTier.FAST_GENERAL)
    val qualityTier: StateFlow<ImageQualityTier> = _qualityTier.asStateFlow()

    private val _resolution = MutableStateFlow(ImageResolutionOption.SIZE_4K)
    val resolution: StateFlow<ImageResolutionOption> = _resolution.asStateFlow()

    private val _aspectRatio = MutableStateFlow(ImageAspectRatioOption.RATIO_3_4)
    val aspectRatio: StateFlow<ImageAspectRatioOption> = _aspectRatio.asStateFlow()

    private val _imageState = MutableStateFlow<ImageStudioUiState>(ImageStudioUiState.Idle)
    val imageState: StateFlow<ImageStudioUiState> = _imageState.asStateFlow()

    // AI Kundli Matching & Horoscope Compatibility state
    private val _kundliPartner1 = MutableStateFlow(
        KundliPartnerProfile(
            name = "Aarav",
            inputMode = KundliInputMode.BIRTH_DETAILS,
            birthYear = 1996,
            birthMonth = 5,
            birthDay = 14,
            birthHour24 = 9,
            birthMinute = 30,
            birthPlace = "New Delhi",
            birthState = IndianState.DELHI,
            selectedRashi = VedicRashi.MESHA,
            selectedNakshatraIndex = 0,
            nakshatraPada = 1
        )
    )
    val kundliPartner1: StateFlow<KundliPartnerProfile> = _kundliPartner1.asStateFlow()

    private val _kundliPartner2 = MutableStateFlow(
        KundliPartnerProfile(
            name = "Ananya",
            inputMode = KundliInputMode.BIRTH_DETAILS,
            birthYear = 1997,
            birthMonth = 11,
            birthDay = 22,
            birthHour24 = 14,
            birthMinute = 15,
            birthPlace = "Mumbai",
            birthState = IndianState.MAHARASHTRA,
            selectedRashi = VedicRashi.SIMHA,
            selectedNakshatraIndex = 10,
            nakshatraPada = 2
        )
    )
    val kundliPartner2: StateFlow<KundliPartnerProfile> = _kundliPartner2.asStateFlow()

    private val _kundliRelationType = MutableStateFlow(CompatibilityRelationType.MARRIAGE)
    val kundliRelationType: StateFlow<CompatibilityRelationType> = _kundliRelationType.asStateFlow()

    private val _kundliFocusQuestion = MutableStateFlow("")
    val kundliFocusQuestion: StateFlow<String> = _kundliFocusQuestion.asStateFlow()

    private val _kundliAiState = MutableStateFlow<KundliAiUiState>(KundliAiUiState.Idle)
    val kundliAiState: StateFlow<KundliAiUiState> = _kundliAiState.asStateFlow()

    private var activeTextJob: Job? = null
    private var activeGroundedFestivalJob: Job? = null
    private var activeGroundedLookupJob: Job? = null
    private var activeHighThinkingQaJob: Job? = null
    private var activeImageJob: Job? = null
    private var activeWishJob: Job? = null
    private var activeKundliAiJob: Job? = null
    private var lastAutoLanguageCode: String? = null
    private var hasUserEditedGreetingText: Boolean = false
    private var hasUserPickedResolution: Boolean = false

    fun setQueryMode(mode: AiQueryMode) {
        _queryMode.value = mode
    }

    fun setWisdomTopic(topic: CulturalWisdomTopic) {
        _wisdomTopic.value = topic
    }

    fun setQueryInput(text: String) {
        _queryInput.value = text
    }

    fun submitQuery(
        query: String,
        mode: AiQueryMode = _queryMode.value,
        languageEnglishName: String,
        languageNativeName: String,
        stateName: String,
        panchangContext: String = "",
        topicOverride: CulturalWisdomTopic? = null
    ) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        val activeTopic = topicOverride ?: _wisdomTopic.value
        _queryMode.value = mode
        _wisdomTopic.value = activeTopic
        _queryInput.value = clean

        activeTextJob?.cancel()
        activeTextJob = viewModelScope.launch {
            _aiTextState.value = AiTextUiState.Loading(mode)
            try {
                val flow = when (mode) {
                    AiQueryMode.CULTURAL_WISDOM -> aiService.streamCulturalWisdomQuery(
                        query = clean,
                        topic = activeTopic,
                        languageEnglishName = languageEnglishName,
                        languageNativeName = languageNativeName,
                        stateName = stateName,
                        panchangContext = panchangContext
                    )

                    AiQueryMode.LIVE_SEARCH -> aiService.streamSearchGroundedQuery(
                        query = clean,
                        languageEnglishName = languageEnglishName,
                        languageNativeName = languageNativeName,
                        stateName = stateName
                    )

                    AiQueryMode.DEEP_THINKING -> aiService.streamHighThinkingQuery(
                        query = clean,
                        languageEnglishName = languageEnglishName,
                        languageNativeName = languageNativeName,
                        stateName = stateName
                    )
                }

                var finalText = ""
                var finalSources = emptyList<GroundingSource>()
                var finalQueries = emptyList<String>()

                flow.collect { chunk ->
                    finalText = chunk.accumulatedText
                    finalSources = chunk.sources
                    finalQueries = chunk.searchQueries
                    if (finalText.isNotEmpty() && !chunk.isComplete) {
                        _aiTextState.value = AiTextUiState.Streaming(
                            mode = mode,
                            text = finalText,
                            sources = finalSources,
                            searchQueries = finalQueries
                        )
                    }
                }

                if (finalText.isNotBlank()) {
                    _aiTextState.value = AiTextUiState.Success(
                        mode = mode,
                        text = finalText,
                        sources = finalSources,
                        searchQueries = finalQueries
                    )
                    val entry = CulturalWisdomQa(
                        question = clean,
                        answer = finalText,
                        topic = activeTopic,
                        mode = mode,
                        sources = finalSources,
                        searchQueries = finalQueries
                    )
                    _wisdomHistory.value = (listOf(entry) + _wisdomHistory.value).take(8)
                } else {
                    _aiTextState.value = AiTextUiState.Error("The AI model returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI query timed out", e)
                _aiTextState.value = AiTextUiState.Error("Request timed out. Please try a shorter query or retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI query failed", e)
                _aiTextState.value = AiTextUiState.Error(e.localizedMessage ?: "AI request failed.")
            }
        }
    }

    fun verifyFestivalWithGoogleSearch(
        festivalId: String,
        festivalDefaultName: String,
        festivalLocalizedName: String,
        year: Int,
        dateIsoHint: String,
        stateName: String,
        almanacName: String,
        languageCode: String,
        languageEnglishName: String,
        languageNativeName: String
    ) {
        val displayTitle = if (festivalLocalizedName != festivalDefaultName) {
            "$festivalLocalizedName ($festivalDefaultName)"
        } else {
            festivalDefaultName
        }

        activeGroundedFestivalJob?.cancel()
        activeGroundedFestivalJob = viewModelScope.launch {
            _groundedFestivalState.value = GroundedFestivalUiState.Loading(
                festivalTitle = displayTitle,
                year = year,
                stateName = stateName
            )
            try {
                var finalText = ""
                var finalSources = emptyList<GroundingSource>()
                var finalQueries = emptyList<String>()

                aiService.streamGroundedFestivalVerification(
                    festivalDefaultName = festivalDefaultName,
                    festivalLocalizedName = festivalLocalizedName,
                    year = year,
                    dateIsoHint = dateIsoHint,
                    stateName = stateName,
                    almanacName = almanacName,
                    languageEnglishName = languageEnglishName,
                    languageNativeName = languageNativeName
                ).collect { chunk ->
                    finalText = chunk.accumulatedText
                    finalSources = chunk.sources
                    finalQueries = chunk.searchQueries
                    if (finalText.isNotEmpty() && !chunk.isComplete) {
                        val cleanedPartial = finalText
                            .replace("[VERIFIED_DATES_AND_TIMINGS]", "Verified Dates & Muhurat (IST)")
                            .replace("[CULTURAL_SIGNIFICANCE]", "Cultural & Historical Significance")
                        _groundedFestivalState.value = GroundedFestivalUiState.Streaming(
                            festivalTitle = displayTitle,
                            year = year,
                            stateName = stateName,
                            partialText = cleanedPartial,
                            sources = finalSources,
                            searchQueries = finalQueries
                        )
                    }
                }

                if (finalText.isNotBlank()) {
                    val verification = BharatAiService.buildGroundedFestivalVerification(
                        festivalId = festivalId,
                        festivalTitle = displayTitle,
                        year = year,
                        stateName = stateName,
                        languageCode = languageCode,
                        rawGroundedText = finalText,
                        sources = finalSources,
                        searchQueries = finalQueries
                    )
                    _groundedFestivalState.value = GroundedFestivalUiState.Success(verification)
                } else {
                    _groundedFestivalState.value = GroundedFestivalUiState.Error(
                        festivalTitle = displayTitle,
                        message = "Google Search grounding returned an empty response. Please try again."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Grounded festival verification timed out", e)
                _groundedFestivalState.value = GroundedFestivalUiState.Error(
                    festivalTitle = displayTitle,
                    message = "Google Search verification timed out. Please retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Grounded festival verification failed", e)
                _groundedFestivalState.value = GroundedFestivalUiState.Error(
                    festivalTitle = displayTitle,
                    message = e.localizedMessage ?: "Google Search verification failed."
                )
            }
        }
    }

    fun dismissGroundedFestivalVerification() {
        activeGroundedFestivalJob?.cancel()
        _groundedFestivalState.value = GroundedFestivalUiState.Idle
    }

    fun lookupUpcomingFestivalsAndMuhurtas(
        todayIso: String,
        targetYear: Int,
        state: IndianState,
        almanacName: String,
        scope: FestivalLookupScope,
        language: IndianLanguage,
        religionFilterLabel: String? = null,
        customQuery: String = ""
    ) {
        val cleanCustom = customQuery.trim()
        val effectiveScope = if (cleanCustom.isNotEmpty() && scope == FestivalLookupScope.CUSTOM) {
            FestivalLookupScope.CUSTOM
        } else {
            scope
        }
        val labels = com.example.data.ai.GroundedLookupLocalization.labelsFor(language)
        val scopeDisplay = labels.labelForScope(effectiveScope)
        val regionDisplay = if (state == IndianState.ALL_INDIA) labels.allIndiaLabel else state.displayName
        val effectiveReligionHint = if (effectiveScope == FestivalLookupScope.PAN_INDIA_COMPARE) null else religionFilterLabel
        val queryTitle = when {
            cleanCustom.isNotEmpty() -> "$cleanCustom · $regionDisplay ($targetYear)"
            !effectiveReligionHint.isNullOrBlank() -> "$scopeDisplay · $effectiveReligionHint ($regionDisplay · $targetYear)"
            else -> "$scopeDisplay · $regionDisplay ($targetYear)"
        }

        activeGroundedLookupJob?.cancel()
        activeGroundedLookupJob = viewModelScope.launch {
            _groundedLookupState.value = GroundedLookupUiState.Loading(
                queryTitle = queryTitle,
                stateName = state.displayName,
                scope = effectiveScope
            )
            try {
                var finalText = ""
                var finalSources = emptyList<GroundingSource>()
                var finalQueries = emptyList<String>()

                aiService.streamUpcomingRegionalHolidaysAndMuhurtas(
                    todayIso = todayIso,
                    targetYear = targetYear,
                    state = state,
                    almanacName = almanacName,
                    scope = effectiveScope,
                    language = language,
                    religionFilterLabel = religionFilterLabel,
                    customQuery = cleanCustom
                ).collect { chunk ->
                    finalText = chunk.accumulatedText
                    finalSources = chunk.sources
                    finalQueries = chunk.searchQueries
                    if (finalText.isNotEmpty() && !chunk.isComplete) {
                        _groundedLookupState.value = GroundedLookupUiState.Streaming(
                            queryTitle = queryTitle,
                            stateName = state.displayName,
                            scope = effectiveScope,
                            partialPreview = GroundedLookupParser.formatStreamingPreview(finalText),
                            sources = finalSources,
                            searchQueries = finalQueries
                        )
                    }
                }

                if (finalText.isNotBlank()) {
                    val parsed = GroundedLookupParser.parse(
                        queryTitle = queryTitle,
                        stateName = state.displayName,
                        languageCode = language.code,
                        scope = effectiveScope,
                        rawGroundedText = finalText,
                        sources = finalSources,
                        searchQueries = finalQueries
                    )
                    _groundedLookupState.value = GroundedLookupUiState.Success(parsed)
                } else {
                    _groundedLookupState.value = GroundedLookupUiState.Error(
                        queryTitle = queryTitle,
                        scope = effectiveScope,
                        message = "Google Search grounding returned an empty response. Please try again."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Search-grounded upcoming lookup timed out", e)
                _groundedLookupState.value = GroundedLookupUiState.Error(
                    queryTitle = queryTitle,
                    scope = effectiveScope,
                    message = "Live lookup timed out. Please retry in a moment."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Search-grounded upcoming lookup failed", e)
                _groundedLookupState.value = GroundedLookupUiState.Error(
                    queryTitle = queryTitle,
                    scope = effectiveScope,
                    message = e.localizedMessage ?: "Real-time festival & Muhurta lookup failed."
                )
            }
        }
    }

    fun dismissGroundedLookup() {
        activeGroundedLookupJob?.cancel()
        _groundedLookupState.value = GroundedLookupUiState.Idle
    }

    fun selectCulturalQaDomain(domain: CulturalQaDomain) {
        _culturalQaDomain.value = domain
    }

    fun setCulturalQaInput(text: String) {
        _culturalQaInput.value = text
    }

    fun askHighThinkingCulturalQa(
        question: String,
        domainOverride: CulturalQaDomain? = null,
        language: IndianLanguage,
        stateName: String,
        almanacName: String,
        panchangContext: String = ""
    ) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty()) return
        val domain = domainOverride ?: _culturalQaDomain.value
        _culturalQaDomain.value = domain
        _culturalQaInput.value = ""

        val priorTurnsSnapshot = _culturalQaThread.value

        activeHighThinkingQaJob?.cancel()
        activeHighThinkingQaJob = viewModelScope.launch {
            _culturalQaState.value = HighThinkingQaUiState.Reasoning(
                domain = domain,
                question = cleanQuestion
            )
            try {
                var finalText = ""
                aiService.streamHighThinkingCulturalQa(
                    question = cleanQuestion,
                    domain = domain,
                    language = language,
                    stateName = stateName,
                    almanacName = almanacName,
                    panchangContext = panchangContext,
                    priorTurns = priorTurnsSnapshot
                ).collect { chunk ->
                    finalText = chunk.accumulatedText
                    if (finalText.isNotEmpty() && !chunk.isComplete) {
                        _culturalQaState.value = HighThinkingQaUiState.Streaming(
                            domain = domain,
                            question = cleanQuestion,
                            previewText = CulturalQaParser.formatStreamingPreview(finalText)
                        )
                    }
                }

                if (finalText.isNotBlank()) {
                    val structured = CulturalQaParser.parse(finalText)
                    val newTurn = HighThinkingQaTurn(
                        domain = domain,
                        question = cleanQuestion,
                        answer = structured,
                        stateName = stateName,
                        languageCode = language.code
                    )
                    _culturalQaThread.value = (_culturalQaThread.value + newTurn).takeLast(12)
                    _culturalQaState.value = HighThinkingQaUiState.Idle
                } else {
                    _culturalQaState.value = HighThinkingQaUiState.Error(
                        domain = domain,
                        question = cleanQuestion,
                        message = "The AI scholar returned an empty response. Please try again."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "High-thinking Cultural Q&A timed out", e)
                _culturalQaState.value = HighThinkingQaUiState.Error(
                    domain = domain,
                    question = cleanQuestion,
                    message = "Deep reasoning timed out. Tap Retry or ask a more focused question."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "High-thinking Cultural Q&A failed", e)
                _culturalQaState.value = HighThinkingQaUiState.Error(
                    domain = domain,
                    question = cleanQuestion,
                    message = e.localizedMessage ?: "High-thinking Cultural Q&A failed."
                )
            }
        }
    }

    fun clearCulturalQaThread() {
        activeHighThinkingQaJob?.cancel()
        _culturalQaThread.value = emptyList()
        _culturalQaState.value = HighThinkingQaUiState.Idle
    }

    fun clearWisdomHistory() {
        _wisdomHistory.value = emptyList()
    }

    fun selectFestivalForCard(
        festival: GreetingCardFestival,
        language: IndianLanguage
    ) {
        _selectedCardFestival.value = festival
        val localizedTitle = festival.displayTitle(language.code)
        _greetingTitleText.value = localizedTitle
        _traditionalSalutationText.value = FestivalGreetingCatalog.defaultSalutationFor(
            festivalTitle = localizedTitle,
            languageCode = language.code
        )
        _greetingMessageText.value = FestivalGreetingCatalog.defaultWishFor(
            festivalTitle = localizedTitle,
            language = language,
            recipientName = _recipientName.value,
            tone = _wishTone.value
        )
        _aiWishSuggestions.value = emptyList()
        _artPrompt.value = FestivalGreetingCatalog.buildVisualPrompt(festival, _artStyle.value)
        _greetingWishState.value = GreetingWishUiState.Idle
        hasUserEditedGreetingText = false
        lastAutoLanguageCode = language.code
    }

    fun syncCardLanguage(language: IndianLanguage, defaultFestival: GreetingCardFestival?) {
        val currentFestival = _selectedCardFestival.value ?: defaultFestival
        if (_selectedCardFestival.value == null && currentFestival != null) {
            selectFestivalForCard(currentFestival, language)
            return
        }
        if (lastAutoLanguageCode != language.code && currentFestival != null && !hasUserEditedGreetingText) {
            val localizedTitle = currentFestival.displayTitle(language.code)
            _greetingTitleText.value = localizedTitle
            _traditionalSalutationText.value = FestivalGreetingCatalog.defaultSalutationFor(
                festivalTitle = localizedTitle,
                languageCode = language.code
            )
            _greetingMessageText.value = FestivalGreetingCatalog.defaultWishFor(
                festivalTitle = localizedTitle,
                language = language,
                recipientName = _recipientName.value,
                tone = _wishTone.value
            )
            _aiWishSuggestions.value = emptyList()
            lastAutoLanguageCode = language.code
        }
    }

    fun setGreetingTitleText(text: String) {
        _greetingTitleText.value = text
        hasUserEditedGreetingText = true
    }

    fun setGreetingMessageText(text: String) {
        _greetingMessageText.value = text
        hasUserEditedGreetingText = true
    }

    fun setWishTone(tone: GreetingWishTone, language: IndianLanguage) {
        _wishTone.value = tone
        if (!hasUserEditedGreetingText) {
            val festival = _selectedCardFestival.value ?: return
            val localizedTitle = festival.displayTitle(language.code)
            _greetingMessageText.value = FestivalGreetingCatalog.defaultWishFor(
                festivalTitle = localizedTitle,
                language = language,
                recipientName = _recipientName.value,
                tone = tone
            )
        }
    }

    fun applyAiWishSuggestion(suggestion: String) {
        if (suggestion.isNotBlank()) {
            _greetingMessageText.value = suggestion.trim()
            hasUserEditedGreetingText = true
        }
    }

    fun setArtEditInstruction(instruction: String) {
        _artEditInstruction.value = instruction
    }

    fun setRecipientName(name: String, language: IndianLanguage) {
        _recipientName.value = name
        if (!hasUserEditedGreetingText) {
            val festival = _selectedCardFestival.value ?: return
            val localizedTitle = festival.displayTitle(language.code)
            _greetingMessageText.value = FestivalGreetingCatalog.defaultWishFor(
                festivalTitle = localizedTitle,
                language = language,
                recipientName = name,
                tone = _wishTone.value
            )
        }
    }

    fun setSenderName(name: String) {
        _senderName.value = name
    }

    fun setArtStyle(style: String) {
        _artStyle.value = style
        val festival = _selectedCardFestival.value
        if (festival != null) {
            _artPrompt.value = FestivalGreetingCatalog.buildVisualPrompt(festival, style)
        }
    }

    fun setCardOverlayTheme(theme: CardOverlayTheme) {
        _cardOverlayTheme.value = theme
    }

    fun setInstantTemplate(template: InstantCardTemplate) {
        _instantTemplate.value = template
    }

    fun setIncludePanchangStamp(enabled: Boolean) {
        _includePanchangStamp.value = enabled
    }

    fun resetToInstantTemplate() {
        activeImageJob?.cancel()
        _imageState.value = ImageStudioUiState.Idle
    }

    fun resetRegionalWishTemplate(language: IndianLanguage) {
        val festival = _selectedCardFestival.value ?: return
        val localizedTitle = festival.displayTitle(language.code)
        _greetingTitleText.value = localizedTitle
        _traditionalSalutationText.value = FestivalGreetingCatalog.defaultSalutationFor(
            festivalTitle = localizedTitle,
            languageCode = language.code
        )
        _greetingMessageText.value = FestivalGreetingCatalog.defaultWishFor(
            festivalTitle = localizedTitle,
            language = language,
            recipientName = _recipientName.value,
            tone = _wishTone.value
        )
        _aiWishSuggestions.value = emptyList()
        _greetingWishState.value = GreetingWishUiState.Idle
        hasUserEditedGreetingText = false
        lastAutoLanguageCode = language.code
    }

    fun generateAiRegionalWish(language: IndianLanguage) {
        val festival = _selectedCardFestival.value
        val festivalNative = _greetingTitleText.value.trim()
            .ifBlank { festival?.displayTitle(language.code) ?: "Festival Celebration" }
        val festivalEnglish = festival?.defaultName ?: festivalNative
        val tradition = festival?.tradition ?: "Indian cultural celebration"
        val description = festival?.description ?: "Auspicious Indian festival celebration"

        activeWishJob?.cancel()
        activeWishJob = viewModelScope.launch {
            _greetingWishState.value = GreetingWishUiState.Loading
            try {
                val pkg = runCatching {
                    aiService.generateFestivalGreetingPackage(
                        festivalEnglishName = festivalEnglish,
                        festivalNativeName = festivalNative,
                        tradition = tradition,
                        festivalDescription = description,
                        language = language,
                        tone = _wishTone.value,
                        artStyle = _artStyle.value,
                        recipientName = _recipientName.value,
                        senderName = _senderName.value
                    )
                }.getOrNull()

                if (pkg != null && pkg.primaryWish.isNotBlank()) {
                    _greetingMessageText.value = pkg.primaryWish
                    if (pkg.festivalHeading.isNotBlank() && !hasUserEditedGreetingText) {
                        _greetingTitleText.value = pkg.festivalHeading
                    }
                    if (pkg.traditionalSalutation.isNotBlank()) {
                        _traditionalSalutationText.value = pkg.traditionalSalutation
                    }
                    _aiWishSuggestions.value = pkg.candidateWishes()
                    if (pkg.suggestedArtPrompt.isNotBlank()) {
                        _artPrompt.value = pkg.suggestedArtPrompt
                    }
                    _greetingWishState.value = GreetingWishUiState.Success
                    hasUserEditedGreetingText = true
                } else {
                    val wish = aiService.generateRegionalFestivalGreeting(
                        festivalEnglishName = festivalEnglish,
                        festivalNativeName = festivalNative,
                        tradition = tradition,
                        languageEnglishName = language.englishName,
                        languageNativeName = language.nativeName,
                        recipientName = _recipientName.value,
                        senderName = _senderName.value,
                        tone = _wishTone.value
                    )
                    if (wish.isNotBlank()) {
                        _greetingMessageText.value = wish
                        _aiWishSuggestions.value = listOf(wish)
                        _greetingWishState.value = GreetingWishUiState.Success
                        hasUserEditedGreetingText = true
                    } else {
                        _greetingWishState.value = GreetingWishUiState.Error("The AI model returned an empty greeting.")
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Greeting wish timed out", e)
                _greetingWishState.value = GreetingWishUiState.Error("Greeting generation timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Greeting wish failed", e)
                _greetingWishState.value = GreetingWishUiState.Error(e.localizedMessage ?: "Failed to craft AI wish.")
            }
        }
    }

    /**
     * One-tap Firebase AI workflow that crafts both the personalized regional-language wish
     * (and tailored visual prompt) AND synthesizes the festive artwork bitmap for the card.
     */
    fun generateCompleteAiGreetingCard(language: IndianLanguage) {
        val festival = _selectedCardFestival.value
        val festivalNative = _greetingTitleText.value.trim()
            .ifBlank { festival?.displayTitle(language.code) ?: "Festival Celebration" }
        val festivalEnglish = festival?.defaultName ?: festivalNative
        val tradition = festival?.tradition ?: "Indian cultural celebration"
        val description = festival?.description ?: "Auspicious Indian festival celebration"

        val tier = _qualityTier.value
        val size = _resolution.value
        val ratio = _aspectRatio.value

        activeWishJob?.cancel()
        activeImageJob?.cancel()
        activeImageJob = viewModelScope.launch {
            _greetingWishState.value = GreetingWishUiState.Loading
            _imageState.value = ImageStudioUiState.Loading(tier.label, size.label, ratio.label)

            var effectiveArtPrompt = _artPrompt.value.trim().ifBlank {
                festival?.let { FestivalGreetingCatalog.buildVisualPrompt(it, _artStyle.value) }
                    ?: "Vibrant Indian festive greeting card with brass diyas and marigold garlands in ${_artStyle.value} style; clean space for greeting text; no embedded text."
            }

            try {
                val pkg = aiService.generateFestivalGreetingPackage(
                    festivalEnglishName = festivalEnglish,
                    festivalNativeName = festivalNative,
                    tradition = tradition,
                    festivalDescription = description,
                    language = language,
                    tone = _wishTone.value,
                    artStyle = _artStyle.value,
                    recipientName = _recipientName.value,
                    senderName = _senderName.value
                )
                if (pkg.primaryWish.isNotBlank()) {
                    _greetingMessageText.value = pkg.primaryWish
                    if (pkg.festivalHeading.isNotBlank() && !hasUserEditedGreetingText) {
                        _greetingTitleText.value = pkg.festivalHeading
                    }
                    if (pkg.traditionalSalutation.isNotBlank()) {
                        _traditionalSalutationText.value = pkg.traditionalSalutation
                    }
                    _aiWishSuggestions.value = pkg.candidateWishes()
                    if (pkg.suggestedArtPrompt.isNotBlank()) {
                        effectiveArtPrompt = pkg.suggestedArtPrompt
                        _artPrompt.value = effectiveArtPrompt
                    }
                    _greetingWishState.value = GreetingWishUiState.Success
                    hasUserEditedGreetingText = true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "AI wish step inside complete card flow failed; continuing to artwork generation", e)
                _greetingWishState.value = GreetingWishUiState.Error(e.localizedMessage ?: "Failed to craft AI wish.")
            }

            try {
                val bitmap = aiService.generateFestivalArtwork(
                    prompt = effectiveArtPrompt,
                    qualityTier = tier,
                    resolution = size,
                    aspectRatio = ratio
                )
                if (bitmap != null) {
                    _imageState.value = ImageStudioUiState.Success(
                        bitmap = bitmap,
                        prompt = effectiveArtPrompt,
                        modelLabel = tier.label,
                        sizeLabel = size.label,
                        ratioLabel = ratio.label
                    )
                } else {
                    _imageState.value = ImageStudioUiState.Error("No artwork image was returned by the model.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image generation timed out", e)
                _imageState.value = ImageStudioUiState.Error("Image generation timed out. Try 2K/1K resolution or retry.")
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Image generation quota exceeded", e)
                _imageState.value = ImageStudioUiState.Error("Rate limit or quota exceeded. Please try again later.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                _imageState.value = ImageStudioUiState.Error(e.localizedMessage ?: "Artwork generation failed.")
            }
        }
    }

    /**
     * Refines the currently generated festival artwork bitmap using Firebase AI Logic
     * image-to-image editing (`content { image(currentBitmap); text(editInstruction) }`).
     */
    fun refineGeneratedArtwork(customInstruction: String? = null) {
        val currentSuccess = _imageState.value as? ImageStudioUiState.Success ?: return
        val instruction = (customInstruction ?: _artEditInstruction.value).trim()
        if (instruction.isEmpty()) return
        _artEditInstruction.value = instruction

        val tier = _qualityTier.value
        val size = _resolution.value
        val ratio = _aspectRatio.value

        activeImageJob?.cancel()
        activeImageJob = viewModelScope.launch {
            _imageState.value = ImageStudioUiState.Loading(tier.label, size.label, ratio.label)
            try {
                val editedBitmap = aiService.editFestivalArtwork(
                    existingBitmap = currentSuccess.bitmap,
                    editInstruction = instruction,
                    qualityTier = tier
                )
                if (editedBitmap != null) {
                    _imageState.value = ImageStudioUiState.Success(
                        bitmap = editedBitmap,
                        prompt = "${currentSuccess.prompt} | Refined: $instruction",
                        modelLabel = tier.label,
                        sizeLabel = size.label,
                        ratioLabel = ratio.label
                    )
                } else {
                    _imageState.value = ImageStudioUiState.Error("No refined artwork image was returned by the model.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image refinement timed out", e)
                _imageState.value = ImageStudioUiState.Error("Artwork refinement timed out after 95 seconds. Please retry.")
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Image refinement quota exceeded", e)
                _imageState.value = ImageStudioUiState.Error("Rate limit or quota exceeded. Please try again later.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image refinement failed", e)
                _imageState.value = ImageStudioUiState.Error(e.localizedMessage ?: "Artwork refinement failed.")
            }
        }
    }

    fun setArtPrompt(prompt: String) {
        _artPrompt.value = prompt
    }

    fun setQualityTier(tier: ImageQualityTier) {
        _qualityTier.value = tier
    }

    fun setResolution(option: ImageResolutionOption) {
        hasUserPickedResolution = true
        _resolution.value = option
    }

    fun syncUltraHd4kDefault(enabled: Boolean) {
        if (!hasUserPickedResolution) {
            _resolution.value = if (enabled) {
                ImageResolutionOption.SIZE_4K
            } else {
                ImageResolutionOption.SIZE_1K
            }
        }
    }

    fun setAspectRatio(option: ImageAspectRatioOption) {
        _aspectRatio.value = option
    }

    fun generateArt(customPrompt: String? = null) {
        val rawPrompt = (customPrompt ?: _artPrompt.value).trim()
        if (rawPrompt.isEmpty()) return
        _artPrompt.value = rawPrompt

        val tier = _qualityTier.value
        val size = _resolution.value
        val ratio = _aspectRatio.value

        activeImageJob?.cancel()
        activeImageJob = viewModelScope.launch {
            _imageState.value = ImageStudioUiState.Loading(tier.label, size.label, ratio.label)
            try {
                val bitmap = aiService.generateFestivalArtwork(
                    prompt = rawPrompt,
                    qualityTier = tier,
                    resolution = size,
                    aspectRatio = ratio
                )
                if (bitmap != null) {
                    _imageState.value = ImageStudioUiState.Success(
                        bitmap = bitmap,
                        prompt = rawPrompt,
                        modelLabel = tier.label,
                        sizeLabel = size.label,
                        ratioLabel = ratio.label
                    )
                } else {
                    _imageState.value = ImageStudioUiState.Error("No artwork image was returned by the model.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image generation timed out", e)
                _imageState.value = ImageStudioUiState.Error("Image generation timed out. Try 2K/1K resolution or retry.")
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Image generation quota exceeded", e)
                _imageState.value = ImageStudioUiState.Error("Rate limit or quota exceeded. Please try again later.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                _imageState.value = ImageStudioUiState.Error(e.localizedMessage ?: "Artwork generation failed.")
            }
        }
    }

    fun updateKundliPartner1(profile: KundliPartnerProfile) {
        _kundliPartner1.value = profile
        if (_kundliAiState.value !is KundliAiUiState.Idle) {
            _kundliAiState.value = KundliAiUiState.Idle
        }
    }

    fun updateKundliPartner2(profile: KundliPartnerProfile) {
        _kundliPartner2.value = profile
        if (_kundliAiState.value !is KundliAiUiState.Idle) {
            _kundliAiState.value = KundliAiUiState.Idle
        }
    }

    fun swapKundliPartners() {
        val first = _kundliPartner1.value
        val second = _kundliPartner2.value
        _kundliPartner1.value = second
        _kundliPartner2.value = first
        if (_kundliAiState.value !is KundliAiUiState.Idle) {
            _kundliAiState.value = KundliAiUiState.Idle
        }
    }

    fun selectKundliRelationType(type: CompatibilityRelationType) {
        _kundliRelationType.value = type
        if (_kundliAiState.value !is KundliAiUiState.Idle) {
            _kundliAiState.value = KundliAiUiState.Idle
        }
    }

    fun setKundliFocusQuestion(question: String) {
        _kundliFocusQuestion.value = question
    }

    fun applyUserChartToKundliPartner1(
        rashi: VedicRashi,
        nakshatraIndex: Int,
        displayName: String = "My Kundli"
    ) {
        _kundliPartner1.value = _kundliPartner1.value.copy(
            name = displayName.ifBlank { "My Kundli" },
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = rashi,
            selectedNakshatraIndex = nakshatraIndex.coerceIn(0, 26),
            nakshatraPada = 1
        )
        if (_kundliAiState.value !is KundliAiUiState.Idle) {
            _kundliAiState.value = KundliAiUiState.Idle
        }
    }

    fun analyzeKundliCompatibility(
        matchResult: KundliMilanMatchResult,
        language: IndianLanguage,
        state: IndianState
    ) {
        activeKundliAiJob?.cancel()
        val focusQuestion = _kundliFocusQuestion.value
        activeKundliAiJob = viewModelScope.launch {
            _kundliAiState.value = KundliAiUiState.Loading
            try {
                val report = kundliAiService.analyzeCompatibility(
                    match = matchResult,
                    language = language,
                    state = state,
                    customFocusQuestion = focusQuestion
                )
                _kundliAiState.value = KundliAiUiState.Success(report)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Kundli matching timed out", e)
                _kundliAiState.value = KundliAiUiState.Error(
                    "Gemini Jyotish analysis timed out. Please check your connection and tap Retry."
                )
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "AI Kundli matching quota exceeded", e)
                _kundliAiState.value = KundliAiUiState.Error(
                    "AI service rate limit reached. Please wait a moment and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Kundli matching failed", e)
                _kundliAiState.value = KundliAiUiState.Error(
                    e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Unable to generate Gemini Kundli compatibility reading right now."
                )
            }
        }
    }

    fun analyzeComprehensiveKundli(
        report: ComprehensiveVedicCompatibilityReport,
        language: IndianLanguage,
        state: IndianState
    ) {
        activeKundliAiJob?.cancel()
        val focusQuestion = _kundliFocusQuestion.value
        activeKundliAiJob = viewModelScope.launch {
            _kundliAiState.value = KundliAiUiState.Loading
            var lastEmittedChars = -1
            try {
                val aiReport = kundliAiService.analyzeComprehensiveCompatibility(
                    report = report,
                    language = language,
                    state = state,
                    customFocusQuestion = focusQuestion,
                    onStreamProgress = { chars ->
                        if (chars == 0 || chars - lastEmittedChars >= 64) {
                            lastEmittedChars = chars
                            val phase = when {
                                chars < 220 -> "Weighing Ashtakoota & 10-Porutham…"
                                chars < 620 -> "Reviewing Manglik Bhanga & Lagna…"
                                chars < 1100 -> "Interpreting Mahadasha & Tattva timing…"
                                else -> "Composing remedies & Muhurat guidance…"
                            }
                            _kundliAiState.value = KundliAiUiState.Streaming(
                                charsReceived = chars,
                                phaseLabel = phase
                            )
                        }
                    }
                )
                _kundliAiState.value = KundliAiUiState.Success(aiReport)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Comprehensive AI Kundli matching timed out", e)
                _kundliAiState.value = KundliAiUiState.Error(
                    "Gemini Jyotish analysis timed out. Please check your connection and tap Retry."
                )
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Comprehensive AI Kundli matching quota exceeded", e)
                _kundliAiState.value = KundliAiUiState.Error(
                    "AI service rate limit reached. Please wait a moment and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Comprehensive AI Kundli matching failed", e)
                _kundliAiState.value = KundliAiUiState.Error(
                    e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Unable to generate Gemini Kundli commentary right now."
                )
            }
        }
    }

    fun restoreSavedKundliMatch(record: SavedKundliMatchRecord) {
        activeKundliAiJob?.cancel()
        _kundliPartner1.value = record.partner1
        _kundliPartner2.value = record.partner2
        _kundliRelationType.value = record.relationType
        _kundliAiState.value = record.cachedAiReport?.let { KundliAiUiState.Success(it) } ?: KundliAiUiState.Idle
    }

    private companion object {
        const val TAG = "AiStudioViewModel"
    }
}
