package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.BharatAiService
import com.example.data.ai.CardOverlayTheme
import com.example.data.ai.CulturalWisdomTopic
import com.example.data.ai.FestivalGreetingCatalog
import com.example.data.ai.GreetingCardFestival
import com.example.data.ai.GroundedFestivalVerification
import com.example.data.ai.GroundingSource
import com.example.data.ai.ImageAspectRatioOption
import com.example.data.ai.ImageQualityTier
import com.example.data.ai.ImageResolutionOption
import com.example.localization.IndianLanguage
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

class AiStudioViewModel(
    private val aiService: BharatAiService = BharatAiService()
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

    private var activeTextJob: Job? = null
    private var activeGroundedFestivalJob: Job? = null
    private var activeImageJob: Job? = null
    private var activeWishJob: Job? = null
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
        _greetingMessageText.value = FestivalGreetingCatalog.defaultWishFor(
            festivalTitle = localizedTitle,
            language = language,
            recipientName = _recipientName.value
        )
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
            _greetingMessageText.value = FestivalGreetingCatalog.defaultWishFor(
                festivalTitle = localizedTitle,
                language = language,
                recipientName = _recipientName.value
            )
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

    fun setRecipientName(name: String, language: IndianLanguage) {
        _recipientName.value = name
        if (!hasUserEditedGreetingText) {
            val festival = _selectedCardFestival.value ?: return
            val localizedTitle = festival.displayTitle(language.code)
            _greetingMessageText.value = FestivalGreetingCatalog.defaultWishFor(
                festivalTitle = localizedTitle,
                language = language,
                recipientName = name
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

    fun resetRegionalWishTemplate(language: IndianLanguage) {
        val festival = _selectedCardFestival.value ?: return
        val localizedTitle = festival.displayTitle(language.code)
        _greetingTitleText.value = localizedTitle
        _greetingMessageText.value = FestivalGreetingCatalog.defaultWishFor(
            festivalTitle = localizedTitle,
            language = language,
            recipientName = _recipientName.value
        )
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

        activeWishJob?.cancel()
        activeWishJob = viewModelScope.launch {
            _greetingWishState.value = GreetingWishUiState.Loading
            try {
                val wish = aiService.generateRegionalFestivalGreeting(
                    festivalEnglishName = festivalEnglish,
                    festivalNativeName = festivalNative,
                    tradition = tradition,
                    languageEnglishName = language.englishName,
                    languageNativeName = language.nativeName,
                    recipientName = _recipientName.value,
                    senderName = _senderName.value
                )
                if (wish.isNotBlank()) {
                    _greetingMessageText.value = wish
                    _greetingWishState.value = GreetingWishUiState.Success
                    hasUserEditedGreetingText = true
                } else {
                    _greetingWishState.value = GreetingWishUiState.Error("The AI model returned an empty greeting.")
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

    private companion object {
        const val TAG = "AiStudioViewModel"
    }
}
