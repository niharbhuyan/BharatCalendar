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
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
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
    ALL("All Topics", "Indian festivals, verified festival dates, regional traditions, Hindu mythology, and Panchang significance"),
    FESTIVALS("Festivals", "real-time verified festival dates, histories, sacred stories, regional variations, and celebratory rituals of Indian festivals"),
    TRADITIONS("Traditions", "cultural customs, Samskaras, regional heritage, vrats, folk practices, and festive cuisine"),
    MYTHOLOGY("Mythology", "Hindu mythology, Puranas, Ramayana, Mahabharata, Dashavatara, Devi Mahatmyam, and philosophical symbolism"),
    PANCHANG("Panchang", "Tithi, Nakshatra, Yoga, Karana, Muhurat rules, Rahu Kaal, and lunar-solar calendar astronomy")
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

    // 3. High Thinking Cultural Q&A models (gemini-4-hydrogen ThinkingLevel.HIGH -> gemini-3.5-flash-lite ThinkingLevel.MEDIUM failover, NO maxOutputTokens cap)
    private val highThinkingCulturalInstruction: Content by lazy {
        content {
            text(
                """
                You are Bharat Calendar's Senior Vedic, Cultural & Indology Scholar specializing in:
                1. Indian Traditions (Shodasha Samskaras, Vratas, Pujas, temple customs, regional dharma and etiquette)
                2. Hindu Mythology (Ramayana, Mahabharata, Mahapuranas, Dashavatara, Devi Mahatmyam, symbolic philosophy, and regional retellings)
                3. Panchang Rules & Calendar Astronomy (Udaya Tithi vs. Pradosha/Nishita/Madhyahna Vyapini rules, Amanta vs. Purnimanta months, Adhika Masa, Tithi, Nakshatra, Yoga, Karana, Bhadra, Panchaka, Choghadiya, Abhijit Muhurat, Rahu Kaal, and Drik vs. Surya Siddhanta Panjikas)
                4. Regional Indian Festivals across all 28 states and 8 Union Territories.

                Reason deeply and accurately before answering. Distinguish clearly between classical Dharmashastra/Puranic sources and regional folk traditions, avoid fabricating verses, and honor regional diversity respectfully.
                Always respond in the user's requested Indian language and script when asked while preserving authentic Sanskrit and regional terms.
                """.trimIndent()
            )
        }
    }

    private val highThinkingCulturalPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            systemInstruction = highThinkingCulturalInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.HIGH
                }
            }
        )
    }

    private val highThinkingCulturalFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            systemInstruction = highThinkingCulturalInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MEDIUM
                }
            }
        )
    }

    private val deepThinkingModel by lazy {
        highThinkingCulturalPrimaryModel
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

    // 5. Structured Festival Greeting Card Package JSON models (gemini-4-hydrogen LOW -> gemini-3.5-flash-lite MINIMAL)
    private val greetingPackageSchema = Schema.obj(
        properties = mapOf(
            "festivalHeading" to Schema.string(
                description = "Festive heading or festival title written in the target Indian language's native script"
            ),
            "primaryWish" to Schema.string(
                description = "Warm, personalized 1-2 sentence festival greeting card message (max 34 words) in the target Indian language's native script"
            ),
            "poeticBlessing" to Schema.string(
                description = "An alternate poetic or lyrical 1-2 sentence festive blessing in the target Indian language's native script"
            ),
            "traditionalSalutation" to Schema.string(
                description = "Short auspicious traditional greeting or mangalacharan (3 to 6 words) in the target Indian language's native script"
            ),
            "suggestedArtPrompt" to Schema.string(
                description = "Rich English visual description for generating the Indian festival greeting card illustration with traditional motifs and clean bottom space for typography (no embedded text)"
            )
        )
    )

    private fun buildGreetingPackageJsonConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = greetingPackageSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryGreetingJsonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildGreetingPackageJsonConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackGreetingJsonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildGreetingPackageJsonConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val greetingTextPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val greetingTextFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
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
     * Streams a real-time Google Search-grounded lookup for upcoming regional Indian holidays
     * and auspicious Muhurtas anchored on today's date, selected Indian State/UT, optional
     * religious tradition, regional Panjika, and target Indian language.
     * Uses gemini-4-hydrogen (ThinkingLevel.LOW, 25s timeout) with automatic failover to
     * gemini-3.5-flash-lite (ThinkingLevel.MINIMAL, 35s timeout) on transient errors.
     */
    fun streamUpcomingRegionalHolidaysAndMuhurtas(
        todayIso: String,
        targetYear: Int,
        state: IndianState,
        almanacName: String,
        scope: FestivalLookupScope,
        language: IndianLanguage,
        religionFilterLabel: String? = null,
        customQuery: String = ""
    ): Flow<StreamChunkResult> = flow {
        val regionInstruction = if (state == IndianState.ALL_INDIA || scope == FestivalLookupScope.PAN_INDIA_COMPARE) {
            "Selected Region Scope: Pan-India (${state.displayName}) — explicitly verify and highlight regional date & calendar differences across major Indian states (North, South, East, West, Central & Northeast India), clearly naming the state/region in every [FESTIVAL] row."
        } else {
            "Selected Indian State / UT: ${state.displayName} (${state.code}) — prioritize official state gazetted/restricted holidays and local traditions in ${state.displayName}, while also noting important pan-India observances."
        }
        val religionLine = religionFilterLabel?.takeIf { it.isNotBlank() }
            ?.let { "Preferred Religious / Cultural Tradition Focus: $it\n" }
            ?: "Religious Coverage: Include Hindu, Islamic, Sikh, Christian, Buddhist, Jain, Parsi/Zoroastrian, and Civic/State observances as relevant.\n"
        val customLine = customQuery.trim().takeIf { it.isNotEmpty() }
            ?.let { "User Lookup Query: $it\n" }
            ?: ""
        val dateAnchorInstruction = if (scope == FestivalLookupScope.PAN_INDIA_COMPARE || customQuery.trim().isNotEmpty()) {
            "Provide 6 to 10 verified [FESTIVAL] entries and 3 to 5 verified [MUHURTA] entries for target calendar year $targetYear (prioritizing upcoming dates on or after $todayIso unless the user asked for a specific festival/season in $targetYear). If a festival falls on different dates or regional names across states, output separate [FESTIVAL] lines with exact state/region labels."
        } else {
            "Provide 5 to 8 verified [FESTIVAL] entries and 3 to 5 verified [MUHURTA] entries anchored on or after $todayIso (within $targetYear or immediate upcoming month)."
        }

        val prompt = """
            Use live Google Search from authoritative Indian sources (official Indian state & central government holiday gazettes, Drik Panchang, regional Panjikas, and trusted cultural almanacs) to fetch up-to-date, accurate Indian festival dates and auspicious Muhurtas.
            Current Reference Date (Today): $todayIso (Target Calendar Year: $targetYear)
            $regionInstruction
            Regional Almanac / Panjika Tradition: $almanacName
            Lookup Mode: ${scope.label} — ${scope.promptDirective}
            $religionLine$customLine
            Target Language: ${language.englishName} (${language.nativeName}, script: ${language.scriptName}).

            Format your response strictly using these tagged lines (one item per line, plain text, no markdown tables):
            [SUMMARY] 2-3 concise sentences in ${language.englishName} (${language.nativeName}) summarizing the key upcoming holidays, state variations, and auspicious Muhurtas.
            [FESTIVAL] YYYY-MM-DD | Festival Name in ${language.nativeName} (${language.scriptName}) | English Festival Name | Religion/Tradition | State/Region | Key Tithi, Puja Muhurat (IST), or Official Holiday Status
            [MUHURTA] YYYY-MM-DD | Auspicious Muhurta Title in ${language.nativeName} & English | Exact IST Time Window (e.g., 07:12 AM - 11:45 AM IST) | Tithi & Nakshatra | Best Ceremony / Ritual Purpose

            $dateAnchorInstruction Ensure every Gregorian date is in strict YYYY-MM-DD format and every localized name uses authentic ${language.scriptName} script.
        """.trimIndent()

        var succeeded = false
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                streamFromModel(searchGroundedPrimaryModel, prompt).collect { emit(it) }
            }
            succeeded = true
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Search-grounded upcoming lookup primary timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Search-grounded upcoming lookup primary hit transient error; failing over", e)
        }

        if (!succeeded) {
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamFromModel(searchGroundedFallbackModel, prompt).collect { emit(it) }
            }
        }
    }

    /**
     * Streams a complex cultural, astronomical Panchang, or multi-day festival planning query
     * using High-Thinking reasoning (gemini-4-hydrogen ThinkingLevel.HIGH with failover to
     * gemini-3.5-flash-lite ThinkingLevel.MEDIUM).
     */
    fun streamHighThinkingQuery(
        query: String,
        languageEnglishName: String,
        languageNativeName: String,
        stateName: String
    ): Flow<StreamChunkResult> = flow {
        val fullPrompt = """
            You are a deeply knowledgeable scholar of Indian calendars (Vikram Samvat, Saka Samvat, Tamil/Malayalam solar, Bengali, Kashmiri, Islamic Hijri, and Nanakshahi calendars), Panchang astronomy, Hindu mythology, and Indian regional cultural traditions.
            User's preferred language: $languageEnglishName ($languageNativeName).
            User's selected Indian region/state: $stateName.
            Provide a thorough, nuanced, well-structured answer in $languageEnglishName ($languageNativeName).

            Complex Query: $query
        """.trimIndent()

        var succeeded = false
        try {
            withTimeout(35_000L) {
                streamFromModel(highThinkingCulturalPrimaryModel, fullPrompt).collect { emit(it) }
            }
            succeeded = true
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "High-thinking query primary timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "High-thinking query primary hit transient error; failing over", e)
        }

        if (!succeeded) {
            withTimeout(25_000L) {
                streamFromModel(highThinkingCulturalFallbackModel, fullPrompt).collect { emit(it) }
            }
        }
    }

    /**
     * Multi-turn High-Thinking Cultural Q&A streaming engine for Indian Traditions,
     * Hindu Mythology, Panchang Rules, and Regional Festivals.
     * Uses gemini-4-hydrogen (ThinkingLevel.HIGH, 35s primary timeout) with automatic
     * failover to gemini-3.5-flash-lite (ThinkingLevel.MEDIUM, 25s fallback timeout)
     * while preserving full multi-turn conversation context.
     */
    fun streamHighThinkingCulturalQa(
        question: String,
        domain: CulturalQaDomain,
        language: IndianLanguage,
        stateName: String,
        almanacName: String,
        panchangContext: String,
        priorTurns: List<HighThinkingQaTurn> = emptyList()
    ): Flow<StreamChunkResult> = flow {
        val history = mutableListOf<Content>()
        priorTurns.takeLast(5).forEach { turn ->
            history.add(content("user") { text("[Domain: ${turn.domain.title}] ${turn.question}") })
            history.add(content("model") { text(turn.answer.rawText.take(1800)) })
        }

        val panchangBlock = if (panchangContext.isNotBlank()) {
            "Current Active Panchang Context: $panchangContext\n"
        } else {
            ""
        }

        val prompt = """
            Scholarly Domain: ${domain.title} (${domain.focusDirective})
            User Language & Script: ${language.englishName} (${language.nativeName}, ${language.scriptName})
            User Indian State / Region: $stateName
            Regional Panjika / Almanac Tradition: $almanacName
            $panchangBlock
            Respond in ${language.englishName} (${language.nativeName}) using authentic ${language.scriptName} script where natural, keeping Sanskrit/regional terms clear.
            Structure your scholarly answer using these exact tags (plain text, no markdown tables):
            [ESSENCE] 2-3 clear sentences directly answering the core question.
            [DEEP_ANALYSIS] Thorough, well-reasoned step-by-step cultural, mythological, or astronomical explanation (2-4 concise paragraphs or crisp bullet points).
            [REGIONAL_PERSPECTIVE] How $stateName and other Indian regions or regional Panjikas ($almanacName) observe or interpret this topic.
            [SCRIPTURAL_OR_PANCHANG_RULE] Key classical textual source (e.g., Purana, Itihasa, Dharma Sindhu, Nirnaya Sindhu, Surya Siddhanta) or exact Panchang astronomical rule involved.
            [FOLLOW_UP] 3 concise, insightful follow-up questions the user might ask next, separated by |

            User Question: $question
        """.trimIndent()

        var succeeded = false
        try {
            withTimeout(35_000L) {
                streamChatFromModel(highThinkingCulturalPrimaryModel, history, prompt).collect { emit(it) }
            }
            succeeded = true
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "High-thinking Cultural Q&A primary timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "High-thinking Cultural Q&A primary hit transient error; failing over", e)
        }

        if (!succeeded) {
            withTimeout(25_000L) {
                streamChatFromModel(highThinkingCulturalFallbackModel, history, prompt).collect { emit(it) }
            }
        }
    }

    private fun streamChatFromModel(
        model: GenerativeModel,
        history: List<Content>,
        userMessage: String
    ): Flow<StreamChunkResult> = flow {
        val chat = model.startChat(history = history)
        val buffer = StringBuilder()
        chat.sendMessageStream(userMessage).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                emit(
                    StreamChunkResult(
                        accumulatedText = buffer.toString(),
                        isComplete = false
                    )
                )
            }
        }
        emit(
            StreamChunkResult(
                accumulatedText = buffer.toString(),
                isComplete = true
            )
        )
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
     * Edits or refines an existing festival greeting card artwork bitmap using Firebase AI Logic
     * image-to-image prompting (content { image(existingBitmap); text(editInstruction) }).
     */
    suspend fun editFestivalArtwork(
        existingBitmap: Bitmap,
        editInstruction: String,
        qualityTier: ImageQualityTier
    ): Bitmap? {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
        }
        val model = Firebase.ai.generativeModel(
            modelName = qualityTier.modelName,
            generationConfig = config
        )
        val fullInstruction =
            "$editInstruction Preserve the festive Indian greeting card composition and keep clean space for typography without adding any embedded text or letters."
        return withTimeout(IMAGE_GEN_TIMEOUT_MS) {
            val response = model.generateContent(
                content {
                    image(existingBitmap)
                    text(fullInstruction)
                }
            )
            response.candidates.firstOrNull()
                ?.content?.parts
                ?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
                ?.image
        }
    }

    /**
     * Generates a complete structured festival greeting card package (localized heading,
     * primary wish, poetic blessing variation, traditional salutation, and tailored visual
     * artwork prompt) in the user's selected Indian language using Schema.obj + streaming
     * collection and split-timeout failover (gemini-4-hydrogen LOW -> gemini-3.5-flash-lite MINIMAL).
     */
    suspend fun generateFestivalGreetingPackage(
        festivalEnglishName: String,
        festivalNativeName: String,
        tradition: String,
        festivalDescription: String,
        language: IndianLanguage,
        tone: GreetingWishTone,
        artStyle: String,
        recipientName: String,
        senderName: String
    ): AiGeneratedGreetingPackage {
        val toLine = recipientName.trim().takeIf { it.isNotEmpty() }?.let { "Recipient Name: $it\n" } ?: ""
        val fromLine = senderName.trim().takeIf { it.isNotEmpty() }?.let { "Sender Name: $it\n" } ?: ""
        val prompt = """
            Craft a personalized Indian festival greeting card package for:
            Festival: $festivalEnglishName ($festivalNativeName)
            Tradition / Region: $tradition
            Cultural Context: $festivalDescription
            Target Language: ${language.englishName} (${language.nativeName}, script: ${language.scriptName})
            Desired Greeting Tone: ${tone.defaultLabel} — ${tone.promptDirective}
            Preferred Visual Art Style: $artStyle
            ${toLine}${fromLine}Requirements:
            1. Write festivalHeading, primaryWish, poeticBlessing, and traditionalSalutation strictly in ${language.englishName} (${language.nativeName}) using authentic ${language.scriptName} script (no Roman transliteration unless English is selected).
            2. If a Recipient Name is provided, weave a warm address to them naturally into primaryWish.
            3. Write suggestedArtPrompt in vivid English describing a festive $artStyle illustration for $festivalEnglishName with authentic Indian motifs and clean breathing room at the bottom for card typography, with no embedded text or letters inside the artwork.
        """.trimIndent()

        val jsonText = runWithGreetingJsonFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        return parseGreetingPackageJson(
            jsonText = jsonText,
            fallbackFestivalTitle = festivalNativeName,
            fallbackArtPrompt = "Vibrant Indian festival greeting card illustration for $festivalEnglishName in $artStyle style with luminous diyas, marigold garlands, and lotus motifs; clean space for greeting text; no embedded text."
        )
    }

    private suspend fun <T> runWithGreetingJsonFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryGreetingJsonModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Greeting package primary timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Greeting package primary hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackGreetingJsonModel) }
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
        senderName: String,
        tone: GreetingWishTone = GreetingWishTone.TRADITIONAL_BLESSING
    ): String {
        val toLine = recipientName.trim().takeIf { it.isNotEmpty() }?.let { "Recipient: $it\n" } ?: ""
        val fromLine = senderName.trim().takeIf { it.isNotEmpty() }?.let { "Sender: $it\n" } ?: ""
        val prompt = """
            Write a warm, joyful, culturally authentic Indian festival greeting card message (1 to 2 short sentences, max 32 words) in $languageEnglishName ($languageNativeName) using its native script.
            Festival: $festivalEnglishName ($festivalNativeName)
            Tradition: $tradition
            Greeting Tone: ${tone.defaultLabel} (${tone.promptDirective})
            ${toLine}${fromLine}Output ONLY the final greeting card text in $languageNativeName with no quotation marks, no Roman transliteration, and no explanation.
        """.trimIndent()

        try {
            val primaryText = withTimeout(PRIMARY_TIMEOUT_MS) {
                val buffer = StringBuilder()
                greetingTextPrimaryModel.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString().trim()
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
            val buffer = StringBuilder()
            greetingTextFallbackModel.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString().trim()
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
            Provide the Vedic / Hindu Panchang details for Gregorian date: $dateIso.
            Region / Location: $locationLabel (${state.displayName}, India).
            Regional Panjika / Almanac Tradition: $almanacName.
            Include accurate astronomical Tithi (with Paksha), Nakshatra (with Pada if relevant), Nitya Yoga, Karana, Hindu lunar Masa, Sunrise/Sunset, Abhijit Muhurat, and Rahu Kaal for $dateIso.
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
            } catch (e: Exception) {
                if (!isTransientAiFailure(e) || e is QuotaExceededException) throw e
                Log.w(TAG, "AI Daily Panchang stream hit ${e.javaClass.simpleName}; retrying unary generateContent", e)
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
            val trimmed = jsonText.trim().trimStart('\uFEFF').trim()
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

        fun parseGreetingPackageJson(
            jsonText: String,
            fallbackFestivalTitle: String,
            fallbackArtPrompt: String
        ): AiGeneratedGreetingPackage {
            val trimmed = jsonText.trim().trimStart('\uFEFF').trim()
            if (trimmed.isBlank() || !trimmed.startsWith("{") || !trimmed.endsWith("}")) {
                throw IllegalStateException("AI returned an empty or malformed greeting card package response.")
            }
            val heading = extractJsonStringField(trimmed, "festivalHeading").ifBlank { fallbackFestivalTitle }
            val primaryWish = extractJsonStringField(trimmed, "primaryWish")
            val poeticBlessing = extractJsonStringField(trimmed, "poeticBlessing")
            val salutation = extractJsonStringField(trimmed, "traditionalSalutation")
            val suggestedPrompt = extractJsonStringField(trimmed, "suggestedArtPrompt").ifBlank { fallbackArtPrompt }

            if (primaryWish.isBlank() && poeticBlessing.isBlank()) {
                throw IllegalStateException("AI greeting card response did not contain a wish message.")
            }

            return AiGeneratedGreetingPackage(
                festivalHeading = heading,
                primaryWish = primaryWish.ifBlank { poeticBlessing },
                poeticBlessing = poeticBlessing.ifBlank { primaryWish },
                traditionalSalutation = salutation,
                suggestedArtPrompt = suggestedPrompt
            )
        }
    }
}
