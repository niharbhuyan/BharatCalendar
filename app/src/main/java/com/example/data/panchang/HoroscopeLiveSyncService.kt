package com.example.data.panchang

import android.util.Log
import com.example.localization.IndianLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "HoroscopeLiveSync"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

/**
 * Generates localized daily & weekly Vedic Horoscope (Rashifal) predictions with AI-chosen
 * lucky colors (name, hex swatch, planetary rationale), lucky number, direction, and time window
 * via Firebase AI Logic using gemini-4-hydrogen (ThinkingLevel.LOW) with automatic failover to
 * gemini-3.5-flash-lite (ThinkingLevel.MINIMAL).
 */
class HoroscopeLiveSyncService {

    private val horoscopeSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(
                description = "Short uplifting daily Rashifal headline (6-10 words) in the user's language"
            ),
            "moodTag" to Schema.string(
                description = "Single upbeat theme word such as Auspicious, Energized, Harmonious, Reflective, or Prosperous"
            ),
            "dailyPrediction" to Schema.string(
                description = "2-3 sentence daily Vedic horoscope summary grounded in today's Tithi, Nakshatra, Gochar, and Chandra Bala"
            ),
            "weeklyOutlook" to Schema.string(
                description = "Concise 2 sentence weekly Rashifal outlook for the next 7 days"
            ),
            "careerAdvice" to Schema.string(
                description = "Practical 1-2 sentence career and financial guidance"
            ),
            "loveAndFamilyAdvice" to Schema.string(
                description = "Warm 1-2 sentence family and relationship guidance"
            ),
            "healthAndRemedy" to Schema.string(
                description = "1-2 sentence wellness tip and traditional Vedic Upaya / mantra"
            ),
            "luckyTip" to Schema.string(
                description = "Short practical lucky tip for today referencing auspicious timing"
            ),
            "luckyColorName" to Schema.string(
                description = "Specific auspicious lucky color name aligned with the Rashi's ruling planet today (e.g., Saffron Gold, Coral Red, Emerald Green, Pearl White)"
            ),
            "luckyColorHex" to Schema.string(
                description = "6-digit RGB hex code for luckyColorName starting with #, e.g. #E85D4A"
            ),
            "luckyColorReason" to Schema.string(
                description = "1 concise sentence explaining why this color harmonizes with the Rashi's planetary lord and today's Moon transit"
            ),
            "luckyNumber" to Schema.integer(
                description = "Single lucky number from 1 to 9 for today"
            ),
            "luckyDirection" to Schema.string(
                description = "Auspicious compass direction today (e.g., East, Northeast, North, West)"
            ),
            "luckyTimeWindow" to Schema.string(
                description = "Best auspicious IST time window today (e.g., 11:45 AM – 12:35 PM IST)"
            )
        ),
        optionalProperties = listOf(
            "moodTag",
            "luckyColorName",
            "luckyColorHex",
            "luckyColorReason",
            "luckyNumber",
            "luckyDirection",
            "luckyTimeWindow"
        )
    )

    private fun buildJsonConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = horoscopeSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = buildJsonConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = buildJsonConfig(ThinkingLevel.MINIMAL)
        )
    }

    private suspend fun collectJsonWithStreamFallback(
        model: GenerativeModel,
        prompt: String,
        onStreamProgress: ((Int) -> Unit)?
    ): String {
        return try {
            val buffer = StringBuilder()
            onStreamProgress?.invoke(0)
            model.generateContentStream(prompt).collect { chunk ->
                val text = chunk.text
                if (!text.isNullOrEmpty()) {
                    buffer.append(text)
                    onStreamProgress?.invoke(buffer.length)
                }
            }
            buffer.toString()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!classifyTransientAiError(e) || e is QuotaExceededException) throw e
            Log.w(TAG, "Horoscope stream hit ${e.javaClass.simpleName}; retrying unary generateContent", e)
            model.generateContent(prompt).text.orEmpty()
        }
    }

    private suspend fun runWithFallback(
        prompt: String,
        onStreamProgress: ((Int) -> Unit)?
    ): Pair<String, String> {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                collectJsonWithStreamFallback(primaryModel, prompt, onStreamProgress) to PRIMARY_MODEL_NAME
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary horoscope model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!classifyTransientAiError(e)) throw e
            Log.w(TAG, "Primary horoscope model hit transient error (${e.javaClass.simpleName}); failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) {
            collectJsonWithStreamFallback(fallbackModel, prompt, onStreamProgress) to FALLBACK_MODEL_NAME
        }
    }

    suspend fun fetchLiveHoroscopeSnapshot(
        report: VedicHoroscopeReport,
        language: IndianLanguage,
        isBackgroundAutoSync: Boolean = false,
        onStreamProgress: ((charsReceived: Int) -> Unit)? = null
    ): Result<LiveAiHoroscopeSnapshot> {
        val prompt = buildPrompt(report = report, language = language)

        return try {
            val (jsonText, usedModel) = runWithFallback(prompt, onStreamProgress)
            val snapshot = parseHoroscopeSnapshotJson(
                rawJson = jsonText,
                report = report,
                languageCode = language.code,
                modelUsed = usedModel
            )
            Result.success(snapshot)
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            if (isBackgroundAutoSync) {
                Log.w(TAG, "Background horoscope sync timed out; astronomical Rashifal remains active", e)
            } else {
                Log.e(TAG, "Live horoscope sync timed out", e)
            }
            Result.failure(Exception("AI Horoscope generation timed out. Please check your connection and tap Retry."))
        } catch (e: Exception) {
            if (isBackgroundAutoSync) {
                Log.w(TAG, "Background horoscope sync deferred (${e.message}); astronomical Rashifal remains active", e)
            } else {
                Log.e(TAG, "Live horoscope sync failed", e)
            }
            Result.failure(e)
        }
    }

    companion object {
        const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
        const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
        private val HEX_COLOR_REGEX = Regex("^#[0-9A-Fa-f]{6}$")

        fun buildPrompt(
            report: VedicHoroscopeReport,
            language: IndianLanguage
        ): String = """
            Generate an authentic, warm, culturally grounded Vedic Daily & Weekly Horoscope (Rashifal) with a personalized lucky color for:
            Date: ${report.dateIso}
            Indian Zodiac Sign (Rashi): ${report.rashi.sanskritName} / ${report.rashi.englishName} (${report.odiaRashiName})
            Element (Tattva): ${report.element} · Ruling Planet (Graha): ${report.rashi.rulingPlanet}
            Transit Moon: ${report.transitMoonRashi.sanskritName} (Chandra Bala House ${report.chandraBalaHouse}: ${report.chandraBalaSummary})
            Active Nakshatra: ${report.transitNakshatraName}
            Active Gochar: ${report.activeGocharNote}
            Auspicious Abhijit Window: ${report.auspiciousWindowIst}
            Suggested Traditional Lucky Baseline: Color=${report.luckyColor}, Number=${report.luckyNumber}, Direction=${report.luckyDirection}
            Provide a harmonious luckyColorName, valid #RRGGBB luckyColorHex matching that color, and a short luckyColorReason tied to ${report.rashi.rulingPlanet} and today's Moon transit.
            Write ALL descriptive text values naturally in ${language.englishName} (${language.nativeName}, script: ${language.scriptName}), keeping luckyColorHex strictly as a 6-digit hex code like #E85D4A. Keep every field concise and uplifting.
        """.trimIndent()

        fun sanitizeHexColor(rawHex: String?, fallbackColorName: String): String {
            val cleaned = rawHex?.trim().orEmpty()
            val withHash = if (cleaned.length == 6 && cleaned.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
                "#$cleaned"
            } else {
                cleaned
            }
            return if (HEX_COLOR_REGEX.matches(withHash)) {
                withHash.uppercase()
            } else {
                VedicHoroscopeEngine.resolveLuckyColorHex(fallbackColorName)
            }
        }

        fun parseHoroscopeSnapshotJson(
            rawJson: String,
            report: VedicHoroscopeReport,
            languageCode: String,
            modelUsed: String = PRIMARY_MODEL_NAME
        ): LiveAiHoroscopeSnapshot {
            val normalizedJson = rawJson.trim().trimStart('\uFEFF').trim()
            if (normalizedJson.isBlank()) {
                throw IllegalStateException("AI Horoscope returned an empty response.")
            }
            val root = JSONObject(normalizedJson)
            val dailyPred = root.optString("dailyPrediction").trim()
            if (dailyPred.isBlank()) {
                throw IllegalStateException("AI Horoscope response missing daily prediction.")
            }
            val rawColorName = root.optString("luckyColorName").trim().ifBlank { report.luckyColor }
            val safeHex = sanitizeHexColor(root.optString("luckyColorHex"), rawColorName)
            val parsedLuckyNum = if (root.has("luckyNumber") && !root.isNull("luckyNumber")) {
                root.optInt("luckyNumber").takeIf { it in 1..99 }
            } else {
                null
            }
            return LiveAiHoroscopeSnapshot(
                dateIso = report.dateIso,
                rashiIndex = report.rashi.indexZeroBased,
                languageCode = languageCode,
                headline = root.optString("headline").trim().ifBlank { report.headline },
                dailyPrediction = dailyPred,
                weeklyOutlook = root.optString("weeklyOutlook").trim(),
                careerAdvice = root.optString("careerAdvice").trim(),
                loveAndFamilyAdvice = root.optString("loveAndFamilyAdvice").trim(),
                healthAndRemedy = root.optString("healthAndRemedy").trim(),
                luckyTip = root.optString("luckyTip").trim(),
                updatedEpochMs = System.currentTimeMillis(),
                luckyColorName = rawColorName,
                luckyColorHex = safeHex,
                luckyColorReason = root.optString("luckyColorReason").trim(),
                luckyNumber = parsedLuckyNum ?: report.luckyNumber,
                luckyDirection = root.optString("luckyDirection").trim().ifBlank { report.luckyDirection },
                luckyTimeWindow = root.optString("luckyTimeWindow").trim().ifBlank { report.auspiciousWindowIst },
                moodTag = root.optString("moodTag").trim(),
                modelUsed = modelUsed
            )
        }
    }
}
