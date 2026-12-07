package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.holidays.IndianState
import com.example.localization.IndianLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.example.data.panchang.classifyTransientAiError
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.UnknownException
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "BharatAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val DEEP_THINKING_TIMEOUT_MS = 90_000L
private const val IMAGE_GEN_TIMEOUT_MS = 95_000L

data class GroundingSource(
    val title: String,
    val url: String
) {
    val domain: String
        get() = BharatAiService.extractDomainFromUrl(url)
}

data class StreamChunkResult(
    val accumulatedText: String,
    val sources: List<GroundingSource> = emptyList(),
    val searchQueries: List<String> = emptyList(),
    val isComplete: Boolean = false
)

data class GroundedFestivalVerification(
    val festivalId: String,
    val festivalTitle: String,
    val year: Int,
    val stateName: String,
    val languageCode: String,
    val verifiedDatesAndTimings: String,
    val culturalSignificance: String,
    val fullGroundedReport: String,
    val sources: List<GroundingSource> = emptyList(),
    val searchQueries: List<String> = emptyList(),
    val fetchedEpochMs: Long = System.currentTimeMillis()
)

enum class ImageQualityTier(val label: String, val subtitle: String, val modelName: String) {
    FAST_GENERAL(
        label = "Fast Studio",
        subtitle = "gemini-nano-banana-2.1",
        modelName = "gemini-nano-banana-2.1"
    ),
    STUDIO_PRO(
        label = "Studio Pro",
        subtitle = "gemini-3-pro-image",
        modelName = "gemini-3-pro-image"
    )
}

enum class ImageResolutionOption(val label: String, val sdkSize: ImageSize) {
    SIZE_1K("1K", ImageSize.SIZE_1K),
    SIZE_2K("2K", ImageSize.SIZE_2K),
    SIZE_4K("4K", ImageSize.SIZE_4K)
}

enum class ImageAspectRatioOption(val label: String, val sdkRatio: AspectRatio) {
    RATIO_1_1("1:1", AspectRatio.SQUARE_1x1),
    RATIO_2_3("2:3", AspectRatio.PORTRAIT_2x3),
    RATIO_3_2("3:2", AspectRatio.LANDSCAPE_3x2),
    RATIO_3_4("3:4", AspectRatio.PORTRAIT_3x4),
    RATIO_4_3("4:3", AspectRatio.LANDSCAPE_4x3),
    RATIO_9_16("9:16", AspectRatio.PORTRAIT_9x16),
    RATIO_16_9("16:9", AspectRatio.LANDSCAPE_16x9),
    RATIO_21_9("21:9", AspectRatio.LANDSCAPE_21x9)
}

enum class CulturalWisdomTopic(val label: String, val focusPrompt: String) {
    ALL("All Topics", "Indian festivals, verified festival dates, regional traditions, and Panchang significance"),
    FESTIVALS("Festivals", "real-time verified festival dates, histories, sacred stories, regional variations, and celebratory rituals of Indian festivals"),
    TRADITIONS("Traditions", "cultural customs, regional heritage, vrats, folk practices, and festive cuisine"),
    PANCHANG("Panchang", "Tithi, Nakshatra, Yoga, Karana, Muhurat, Rahu Kaal, and lunar-solar calendar astronomy")
}

data class AiDailyPanchangDetails(
    val dateIso: String,
    val languageCode: String,
    val stateName: String,
    val locationLabel: String,
    val almanacName: String,
    val tithi: String,
    val paksha: String,
    val nakshatra: String,
    val yoga: String,
    val karana: String,
    val hinduMasa: String,
    val sunriseTime: String,
    val sunsetTime: String,
    val abhijitMuhurat: String,
    val rahuKaal: String,
    val aiInsight: String,
    val fetchedEpochMs: Long = System.currentTimeMillis()
)

/**
 * Central Firebase AI Logic service powering Bharat Calendar:
 * 1. Google Search-Grounded Cultural Wisdom Q&A via gemini-4-hydrogen (+ gemini-3.5-flash-lite failover)
 * 2. Live Google Search Grounding for Festival Dates & Cultural Facts via gemini-4-hydrogen (+ gemini-3.5-flash-lite failover)
 * 3. High-Thinking deep reasoning via gemini-4-carbon (ThinkingLevel.HIGH, no maxOutputTokens)
 * 4. Structured Daily Panchang (Tithi, Nakshatra, Yoga, Karana) via Schema.obj JSON output
 * 5. Studio Pro & Fast festival greeting card generation via gemini-3-pro-image and
 *    gemini-nano-banana-2.1 with user-selectable sizes (1K, 2K, 4K) and aspect ratios (all 8).
 */
class BharatAiService {

    private fun isTransientAiFailure(e: Exception): Boolean = classifyTransientAiError(e)

    private val culturalWisdomInstruction: Content by lazy {
        content {
            text(
                """
                You are Bharat Calendar's Cultural Wisdom scholar — respectful, accurate, warm, and deeply versed in Indian festivals, regional customs across all Indian states, and Panchang astronomy (Tithi, Nakshatra, Yoga, Karana, Paksha, Masa, Samvat, Rahu Kaal, and Abhijit Muhurat).
                Use Google Search grounding to verify real-time, accurate festival dates, official regional holiday notifications, exact Tithi/Muhurat windows (IST), and authentic cultural and historical information from reliable sources.
                Always respond in the user's requested Indian language and script when asked, keeping traditional Sanskrit/regional terms authentic and clear.
                Structure answers cleanly with concise sections when helpful: Verified Dates & Muhurat (IST), Cultural Essence & Significance, Regional Traditions, and Practical Panchang Insight.
                """.trimIndent()
            )
        }
    }

    // 1. Cultural Wisdom Q&A models with Google Search grounding (gemini-4-hydrogen LOW -> gemini-3.5-flash-lite MINIMAL failover)
    private val culturalWisdomPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            tools = listOf(Tool.googleSearch()),
            systemInstruction = culturalWisdomInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val culturalWisdomFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            tools = listOf(Tool.googleSearch()),
            systemInstruction = culturalWisdomInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    // 2. Live Search Grounding model (gemini-4-hydrogen + Tool.googleSearch())
    private val searchGroundedPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            tools = listOf(Tool.googleSearch()),
            systemInstruction = culturalWisdomInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val searchGroundedFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            tools = listOf(Tool.googleSearch()),
            systemInstruction = culturalWisdomInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    // 3. High Thinking deep reasoning model (gemini-4-argon, ThinkingLevel.HIGH, NO maxOutputTokens)
    private val deepThinkingModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-argon",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.HIGH
                }
            }
        )
    }

    // 4. Structured Daily Panchang JSON models (Tithi, Nakshatra, Yoga, Karana + timings)
    private val dailyPanchangSchema = Schema.obj(
        properties = mapOf(
            "tithi" to Schema.string(
                description = "Primary lunar Tithi for the date with end time in IST if known, localized in the requested language"
            ),
            "paksha" to Schema.string(
                description = "Lunar fortnight (Shukla Paksha or Krishna Paksha) localized in the requested language"
            ),
            "nakshatra" to Schema.string(
                description = "Primary Moon Nakshatra for the date with end time in IST if known, localized in the requested language"
            ),
            "yoga" to Schema.string(
                description = "Primary Panchang Yoga for the date, localized in the requested language"
            ),
            "karana" to Schema.string(
                description = "Primary Panchang Karana for the date, localized in the requested language"
            ),
            "hinduMasa" to Schema.string(
                description = "Traditional lunar/solar Hindu month name (Masa) localized in the requested language"
            ),
            "sunriseTime" to Schema.string(
                description = "Local sunrise time formatted like 06:34 AM"
            ),
            "sunsetTime" to Schema.string(
                description = "Local sunset time formatted like 05:29 PM"
            ),
            "abhijitMuhurat" to Schema.string(
                description = "Auspicious Abhijit Muhurat time window in IST"
            ),
            "rahuKaal" to Schema.string(
                description = "Daily Rahu Kaal time window in IST"
            ),
            "aiInsight" to Schema.string(
                description = "Concise 1-2 sentence auspicious guidance or festival/Panchang highlight for the day in the requested language"
            )
        )
    )

    private fun buildDailyPanchangJsonConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = dailyPanchangSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryPanchangJsonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildDailyPanchangJsonConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackPanchangJsonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildDailyPanchangJsonConfig(ThinkingLevel.MINIMAL)
        )
    }

    /**
     * Streams a Google Search-grounded Cultural Wisdom response explaining Indian festivals,
     * verified festival dates, regional traditions, or Panchang significance in the user's
     * preferred Indian language and state context, using gemini-4-hydrogen with automatic
     * failover to gemini-3.5-flash-lite on transient issues.
     */
    fun streamCulturalWisdomQuery(
        query: String,
        topic: CulturalWisdomTopic,
        languageEnglishName: String,
        languageNativeName: String,
        stateName: String,
        panchangContext: String = ""
    ): Flow<StreamChunkResult> = flow {
        val panchangBlock = if (panchangContext.isNotBlank()) {
            "Active Panchang Context: $panchangContext\n"
        } else {
            ""
        }
        val fullPrompt = """
            Topic Focus: ${topic.focusPrompt}
            User Language: $languageEnglishName ($languageNativeName)
            User Region/State: $stateName
            $panchangBlock
            Ground festival dates, Tithi/Muhurat timings (IST), and cultural facts using live Google Search from reliable sources.
            Respond clearly and warmly in $languageEnglishName ($languageNativeName) using authentic script where appropriate.

            User Question: $query
        """.trimIndent()

        var succeeded = false
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                streamFromModel(culturalWisdomPrimaryModel, fullPrompt).collect { emit(it) }
            }
            succeeded = true
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Cultural Wisdom primary timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Cultural Wisdom primary hit transient error; failing over", e)
        }

        if (!succeeded) {
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamFromModel(culturalWisdomFallbackModel, fullPrompt).collect { emit(it) }
            }
        }
    }

    /**
     * Streams a Search-grounded response using gemini-4-hydrogen with Google Search tool,
     * falling back to gemini-3.5-flash-lite only on transient failures or timeout.
     */
    fun streamSearchGroundedQuery(
        query: String,
        languageEnglishName: String,
        languageNativeName: String,
        stateName: String
    ): Flow<StreamChunkResult> = flow {
        val fullPrompt = """
            You are an expert Indian Calendar, Panchang, and Regional Holiday researcher.
            Answer the user's question using up-to-date Google Search data from reliable sources (such as official Indian government calendars, Drik Panchang, regional Panjikas, and trusted cultural institutions).
            User's preferred language: $languageEnglishName ($languageNativeName).
            User's selected Indian region/state: $stateName.
            Respond clearly in $languageEnglishName ($languageNativeName) using authentic script, concise headings, exact dates, timings (IST), and state-specific relevance where applicable.

            Question: $query
        """.trimIndent()

        var succeeded = false
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                streamFromModel(searchGroundedPrimaryModel, fullPrompt).collect { emit(it) }
            }
            succeeded = true
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Search-grounded primary timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Search-grounded primary hit transient error; failing over", e)
        }

        if (!succeeded) {
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamFromModel(searchGroundedFallbackModel, fullPrompt).collect { emit(it) }
            }
        }
    }

    /**
     * Streams a real-time Google Search-grounded verification of a specific Indian festival
     * (or upcoming festivals for the year & state), returning verified Gregorian dates,
     * exact Tithi/Nakshatra/Muhurat IST timings, regional observance status, cultural/historical
     * information, and authoritative web source citations.
     */
    fun streamGroundedFestivalVerification(
        festivalDefaultName: String,
        festivalLocalizedName: String,
        year: Int,
        dateIsoHint: String,
        stateName: String,
        almanacName: String,
        languageEnglishName: String,
        languageNativeName: String
    ): Flow<StreamChunkResult> = flow {
        val prompt = """
            Use live Google Search to verify real-time, accurate festival dates and cultural information from reliable sources for:
            Festival: $festivalDefaultName ($festivalLocalizedName)
            Target Year: $year (Calendar date reference: $dateIsoHint)
            Indian Region / State: $stateName
            Regional Almanac / Panjika Tradition: $almanacName
            Response Language: $languageEnglishName ($languageNativeName)

            Structure your response in $languageEnglishName ($languageNativeName) under two clear sections:
            1. [VERIFIED_DATES_AND_TIMINGS]
               - Exact verified Gregorian date(s) in $year for $stateName and pan-India
               - Tithi, Paksha, Nakshatra, and auspicious Puja / Parana Muhurat timings in IST
               - Whether there is any Udaya Tithi vs. Nishita/Pradosha variation across regional Panjikas ($almanacName)
               - Official state/gazetted holiday observance in $stateName
            2. [CULTURAL_SIGNIFICANCE]
               - Authentic cultural, spiritual, and historical significance of $festivalDefaultName
               - Key regional rituals, traditional customs, and festive practices observed in $stateName
        """.trimIndent()

        var succeeded = false
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                streamFromModel(searchGroundedPrimaryModel, prompt).collect { emit(it) }
            }
            succeeded = true
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Grounded festival verification primary timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Grounded festival verification primary hit transient error; failing over", e)
        }

        if (!succeeded) {
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamFromModel(searchGroundedFallbackModel, prompt).collect { emit(it) }
            }
        }
    }

    /**
     * Streams a complex cultural, astronomical Panchang, or multi-day festival planning query
     * using gemini-4-carbon with ThinkingLevel.HIGH (and no maxOutputTokens).
     */
    fun streamHighThinkingQuery(
        query: String,
        languageEnglishName: String,
        languageNativeName: String,
        stateName: String
    ): Flow<StreamChunkResult> = flow {
        val fullPrompt = """
            You are a deeply knowledgeable scholar of Indian calendars (Vikram Samvat, Saka Samvat, Tamil/Malayalam solar, Bengali, Kashmiri, Islamic Hijri, and Nanakshahi calendars), Panchang astronomy, and Indian regional cultural traditions.
            User's preferred language: $languageEnglishName ($languageNativeName).
            User's selected Indian region/state: $stateName.
            Provide a thorough, nuanced, well-structured answer in $languageEnglishName ($languageNativeName).

            Complex Query: $query
        """.trimIndent()

        withTimeout(DEEP_THINKING_TIMEOUT_MS) {
            streamFromModel(deepThinkingModel, fullPrompt).collect { emit(it) }
        }
    }

    private fun streamFromModel(
        model: GenerativeModel,
        prompt: String
    ): Flow<StreamChunkResult> = flow {
        val buffer = StringBuilder()
        val seenUrls = LinkedHashSet<String>()
        val collectedSources = mutableListOf<GroundingSource>()
        val seenQueries = LinkedHashSet<String>()
        val collectedQueries = mutableListOf<String>()

        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            val metadata = chunk.candidates.firstOrNull()?.groundingMetadata
            metadata?.webSearchQueries?.forEach { q ->
                val cleanQuery = q.trim()
                if (cleanQuery.isNotEmpty() && seenQueries.add(cleanQuery)) {
                    collectedQueries.add(cleanQuery)
                }
            }
            metadata?.groundingChunks?.forEach { gChunk ->
                val web = gChunk.web
                val url = web?.uri?.trim()
                if (!url.isNullOrBlank() && seenUrls.add(url)) {
                    val fallbackTitle = extractDomainFromUrl(url).ifBlank { url }
                    collectedSources.add(
                        GroundingSource(
                            title = web.title?.trim()?.takeIf { it.isNotBlank() } ?: fallbackTitle,
                            url = url
                        )
                    )
                }
            }
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                emit(
                    StreamChunkResult(
                        accumulatedText = buffer.toString(),
                        sources = collectedSources.toList(),
                        searchQueries = collectedQueries.toList(),
                        isComplete = false
                    )
                )
            }
        }
        emit(
            StreamChunkResult(
                accumulatedText = buffer.toString(),
                sources = collectedSources.toList(),
                searchQueries = collectedQueries.toList(),
                isComplete = true
            )
        )
    }

    /**
     * Generates festival greeting card or calendar artwork using the user-selected Gemini image
     * model (gemini-3-pro-image-preview or gemini-nano-banana-2.1), resolution (1K/2K/4K),
     * and aspect ratio (1:1, 2:3, 3:2, 3:4, 4:3, 9:16, 16:9, 21:9).
     */
    suspend fun generateFestivalArtwork(
        prompt: String,
        qualityTier: ImageQualityTier,
        resolution: ImageResolutionOption,
        aspectRatio: ImageAspectRatioOption
    ): Bitmap? {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
            imageConfig = ImageConfig.builder()
                .setAspectRatio(aspectRatio.sdkRatio)
                .setImageSize(resolution.sdkSize)
                .build()
        }

        val effectivePrompt = if (resolution == ImageResolutionOption.SIZE_4K) {
            "$prompt Ultra-high-resolution 4K crisp details, razor-sharp traditional motifs, luminous metallic highlights, and clean composition."
        } else {
            prompt
        }

        val model = Firebase.ai.generativeModel(
            modelName = qualityTier.modelName,
            generationConfig = config
        )

        return withTimeout(IMAGE_GEN_TIMEOUT_MS) {
            val response = model.generateContent(effectivePrompt)
            response.candidates.firstOrNull()
                ?.content?.parts
                ?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
                ?.image
        }
    }

    /**
     * Generates a personalized 1-2 sentence festival greeting message in the user's selected
     * Indian regional language script using gemini-4-hydrogen with gemini-3.5-flash-lite failover.
     */
    suspend fun generateRegionalFestivalGreeting(
        festivalEnglishName: String,
        festivalNativeName: String,
        tradition: String,
        languageEnglishName: String,
        languageNativeName: String,
        recipientName: String,
        senderName: String
    ): String {
        val toLine = recipientName.trim().takeIf { it.isNotEmpty() }?.let { "Recipient: $it\n" } ?: ""
        val fromLine = senderName.trim().takeIf { it.isNotEmpty() }?.let { "Sender: $it\n" } ?: ""
        val prompt = """
            Write a warm, joyful, culturally authentic Indian festival greeting card message (1 to 2 short sentences, max 32 words) in $languageEnglishName ($languageNativeName) using its native script.
            Festival: $festivalEnglishName ($festivalNativeName)
            Tradition: $tradition
            ${toLine}${fromLine}Output ONLY the final greeting card text in $languageNativeName with no quotation marks, no Roman transliteration, and no explanation.
        """.trimIndent()

        try {
            val primaryText = withTimeout(PRIMARY_TIMEOUT_MS) {
                culturalWisdomPrimaryModel.generateContent(prompt).text?.trim().orEmpty()
            }
            if (primaryText.isNotEmpty()) return primaryText
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Greeting wish primary timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Greeting wish primary hit transient error; falling back", e)
        }

        val fallbackText = withTimeout(FALLBACK_TIMEOUT_MS) {
            culturalWisdomFallbackModel.generateContent(prompt).text?.trim().orEmpty()
        }
        return fallbackText
    }

    /**
     * Fetches today's structured Panchang details (Tithi, Nakshatra, Yoga, Karana, Paksha,
     * Masa, Sun timings, Muhurat, Rahu Kaal, and concise insight) via Firebase AI Logic using
     * Schema.obj JSON output with streaming collection and transient failover.
     */
    suspend fun fetchDailyPanchangDetails(
        dateIso: String,
        language: IndianLanguage,
        state: IndianState,
        locationLabel: String,
        almanacName: String
    ): AiDailyPanchangDetails {
        val prompt = """
            Provide the Hindu Panchang details for today's Gregorian date: $dateIso.
            Region / Location: $locationLabel (${state.displayName}, India).
            Regional Panjika / Almanac Tradition: $almanacName.
            Write all descriptive Panchang names (tithi, paksha, nakshatra, yoga, karana, hinduMasa, aiInsight) naturally in ${language.englishName} (${language.nativeName}, script: ${language.scriptName}).
            Use standard IST clock timings for sunriseTime, sunsetTime, abhijitMuhurat, and rahuKaal.
            Return all requested JSON fields accurately and concisely.
        """.trimIndent()

        val jsonText = runWithPanchangFallback { model ->
            try {
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            } catch (e: CancellationException) {
                throw e
            } catch (e: UnknownException) {
                if (!isTransientAiFailure(e)) throw e
                Log.w(TAG, "AI Daily Panchang stream hit UnknownException; retrying unary generateContent", e)
                model.generateContent(prompt).text.orEmpty()
            }
        }

        return parseDailyPanchangJson(
            jsonText = jsonText,
            dateIso = dateIso,
            languageCode = language.code,
            stateName = state.displayName,
            locationLabel = locationLabel,
            almanacName = almanacName
        )
    }

    private suspend fun <T> runWithPanchangFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryPanchangJsonModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "AI Daily Panchang primary timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "AI Daily Panchang primary hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackPanchangJsonModel) }
    }

    companion object {
        private val JSON_STRING_FIELD_CACHE = mutableMapOf<String, Regex>()

        private fun extractJsonStringField(jsonText: String, key: String): String {
            val regex = synchronized(JSON_STRING_FIELD_CACHE) {
                JSON_STRING_FIELD_CACHE.getOrPut(key) {
                    Regex("\"${Regex.escape(key)}\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
                }
            }
            val raw = regex.find(jsonText)?.groupValues?.getOrNull(1) ?: return ""
            return raw
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .trim()
        }

        fun extractDomainFromUrl(url: String): String {
            val trimmed = url.trim()
            if (trimmed.isEmpty()) return ""
            val withoutScheme = trimmed
                .removePrefix("https://")
                .removePrefix("http://")
                .removePrefix("www.")
            val host = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
            return host.lowercase()
        }

        fun mergeGroundingSources(
            existing: List<GroundingSource>,
            incoming: List<GroundingSource>
        ): List<GroundingSource> {
            val seen = LinkedHashMap<String, GroundingSource>()
            for (src in existing + incoming) {
                val cleanUrl = src.url.trim()
                if (cleanUrl.isNotEmpty() && !seen.containsKey(cleanUrl)) {
                    val cleanTitle = src.title.trim().takeIf { it.isNotEmpty() }
                        ?: extractDomainFromUrl(cleanUrl).ifBlank { cleanUrl }
                    seen[cleanUrl] = GroundingSource(title = cleanTitle, url = cleanUrl)
                }
            }
            return seen.values.toList()
        }

        fun buildGroundedFestivalVerification(
            festivalId: String,
            festivalTitle: String,
            year: Int,
            stateName: String,
            languageCode: String,
            rawGroundedText: String,
            sources: List<GroundingSource>,
            searchQueries: List<String>,
            fetchedEpochMs: Long = System.currentTimeMillis()
        ): GroundedFestivalVerification {
            val cleaned = rawGroundedText.trim()
            val datesMarker = "[VERIFIED_DATES_AND_TIMINGS]"
            val cultureMarker = "[CULTURAL_SIGNIFICANCE]"

            val datesIdx = cleaned.indexOf(datesMarker, ignoreCase = true)
            val cultureIdx = cleaned.indexOf(cultureMarker, ignoreCase = true)

            val verifiedDatesSection: String
            val culturalSection: String

            if (datesIdx >= 0 && cultureIdx > datesIdx) {
                verifiedDatesSection = cleaned
                    .substring(datesIdx + datesMarker.length, cultureIdx)
                    .trim()
                    .trimStart(':', '-', '\n')
                    .trim()
                culturalSection = cleaned
                    .substring(cultureIdx + cultureMarker.length)
                    .trim()
                    .trimStart(':', '-', '\n')
                    .trim()
            } else if (cultureIdx >= 0) {
                verifiedDatesSection = cleaned
                    .substring(0, cultureIdx)
                    .replace(datesMarker, "", ignoreCase = true)
                    .trim()
                culturalSection = cleaned
                    .substring(cultureIdx + cultureMarker.length)
                    .trim()
            } else {
                val paragraphs = cleaned
                    .replace(datesMarker, "", ignoreCase = true)
                    .split(Regex("\\n\\s*\\n"))
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                verifiedDatesSection = paragraphs.firstOrNull().orEmpty()
                culturalSection = if (paragraphs.size > 1) {
                    paragraphs.drop(1).joinToString("\n\n")
                } else {
                    cleaned
                }
            }

            val displayReport = cleaned
                .replace(datesMarker, "Verified Dates & Muhurat (IST)", ignoreCase = true)
                .replace(cultureMarker, "Cultural & Historical Significance", ignoreCase = true)
                .trim()

            return GroundedFestivalVerification(
                festivalId = festivalId,
                festivalTitle = festivalTitle,
                year = year,
                stateName = stateName,
                languageCode = languageCode,
                verifiedDatesAndTimings = verifiedDatesSection.ifBlank { displayReport },
                culturalSignificance = culturalSection.ifBlank { displayReport },
                fullGroundedReport = displayReport,
                sources = mergeGroundingSources(emptyList(), sources),
                searchQueries = searchQueries.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
                fetchedEpochMs = fetchedEpochMs
            )
        }

        fun parseDailyPanchangJson(
            jsonText: String,
            dateIso: String,
            languageCode: String,
            stateName: String,
            locationLabel: String,
            almanacName: String,
            fetchedEpochMs: Long = System.currentTimeMillis()
        ): AiDailyPanchangDetails {
            val trimmed = jsonText.trim()
            if (trimmed.isBlank() || !trimmed.startsWith("{") || !trimmed.endsWith("}")) {
                throw IllegalStateException("AI returned an empty or malformed daily Panchang response.")
            }
            val tithi = extractJsonStringField(trimmed, "tithi")
            val paksha = extractJsonStringField(trimmed, "paksha")
            val nakshatra = extractJsonStringField(trimmed, "nakshatra")
            val yoga = extractJsonStringField(trimmed, "yoga")
            val karana = extractJsonStringField(trimmed, "karana")

            if (tithi.isBlank() || nakshatra.isBlank() || yoga.isBlank() || karana.isBlank()) {
                throw IllegalStateException("AI Panchang response was missing Tithi, Nakshatra, Yoga, or Karana.")
            }

            return AiDailyPanchangDetails(
                dateIso = dateIso,
                languageCode = languageCode,
                stateName = stateName,
                locationLabel = locationLabel,
                almanacName = almanacName,
                tithi = tithi,
                paksha = paksha,
                nakshatra = nakshatra,
                yoga = yoga,
                karana = karana,
                hinduMasa = extractJsonStringField(trimmed, "hinduMasa"),
                sunriseTime = extractJsonStringField(trimmed, "sunriseTime"),
                sunsetTime = extractJsonStringField(trimmed, "sunsetTime"),
                abhijitMuhurat = extractJsonStringField(trimmed, "abhijitMuhurat"),
                rahuKaal = extractJsonStringField(trimmed, "rahuKaal"),
                aiInsight = extractJsonStringField(trimmed, "aiInsight"),
                fetchedEpochMs = fetchedEpochMs
            )
        }
    }
}
