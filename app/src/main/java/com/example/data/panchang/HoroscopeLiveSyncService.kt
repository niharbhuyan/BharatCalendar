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
 * Fetches localized daily & weekly Vedic Horoscope (Rashifal) auto-updates via Firebase AI Logic
 * using gemini-4-hydrogen (ThinkingLevel.LOW) with automatic failover to gemini-3.5-flash-lite
 * (ThinkingLevel.MINIMAL) and unary fallback on transient UnknownException stream drops.
 */
class HoroscopeLiveSyncService {

    private val horoscopeSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Short uplifting daily Rashifal headline in the user's language"),
            "dailyPrediction" to Schema.string(description = "2-3 sentence daily Vedic horoscope summary grounded in today's Tithi, Nakshatra, and Chandra Bala"),
            "weeklyOutlook" to Schema.string(description = "Concise 2 sentence weekly Rashifal outlook for the next 7 days"),
            "careerAdvice" to Schema.string(description = "Practical 1-2 sentence career and financial guidance"),
            "loveAndFamilyAdvice" to Schema.string(description = "Warm 1-2 sentence family and relationship guidance"),
            "healthAndRemedy" to Schema.string(description = "1-2 sentence wellness tip and traditional Vedic Upaya / mantra"),
            "luckyTip" to Schema.string(description = "Lucky color, number, and best auspicious time window today")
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
            modelName = "gemini-4-hydrogen",
            generationConfig = buildJsonConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildJsonConfig(ThinkingLevel.MINIMAL)
        )
    }

    private suspend fun collectJsonWithStreamFallback(
        model: GenerativeModel,
        prompt: String
    ): String {
        return try {
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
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

    private suspend fun runWithFallback(prompt: String): String {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                collectJsonWithStreamFallback(primaryModel, prompt)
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
            collectJsonWithStreamFallback(fallbackModel, prompt)
        }
    }

    suspend fun fetchLiveHoroscopeSnapshot(
        report: VedicHoroscopeReport,
        language: IndianLanguage,
        isBackgroundAutoSync: Boolean = false
    ): Result<LiveAiHoroscopeSnapshot> {
        val prompt = """
            Generate an authentic, warm, culturally grounded Vedic Daily & Weekly Horoscope (Rashifal) for:
            Date: ${report.dateIso}
            Rashi (Moon Sign): ${report.rashi.sanskritName} / ${report.rashi.englishName} (${report.odiaRashiName}, ruler: ${report.rashi.rulingPlanet})
            Transit Moon: ${report.transitMoonRashi.sanskritName} (Chandra Bala House ${report.chandraBalaHouse}: ${report.chandraBalaSummary})
            Active Nakshatra: ${report.transitNakshatraName}
            Active Gochar: ${report.activeGocharNote}
            Auspicious Abhijit Window: ${report.auspiciousWindowIst}
            Write ALL JSON string values naturally in ${language.englishName} (${language.nativeName}, script: ${language.scriptName}), keeping tone encouraging, grounded, and culturally authentic.
        """.trimIndent()

        return try {
            val jsonText = runWithFallback(prompt)
            val normalizedJson = jsonText.trim().trimStart('\uFEFF').trim()
            if (normalizedJson.isBlank()) {
                return Result.failure(IllegalStateException("Live Horoscope sync returned empty response."))
            }
            val root = JSONObject(normalizedJson)
            val dailyPred = root.optString("dailyPrediction").trim()
            if (dailyPred.isBlank()) {
                return Result.failure(IllegalStateException("Live Horoscope response missing daily prediction."))
            }
            Result.success(
                LiveAiHoroscopeSnapshot(
                    dateIso = report.dateIso,
                    rashiIndex = report.rashi.indexZeroBased,
                    languageCode = language.code,
                    headline = root.optString("headline").ifBlank { report.headline },
                    dailyPrediction = dailyPred,
                    weeklyOutlook = root.optString("weeklyOutlook").trim(),
                    careerAdvice = root.optString("careerAdvice").trim(),
                    loveAndFamilyAdvice = root.optString("loveAndFamilyAdvice").trim(),
                    healthAndRemedy = root.optString("healthAndRemedy").trim(),
                    luckyTip = root.optString("luckyTip").trim(),
                    updatedEpochMs = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            if (isBackgroundAutoSync) {
                Log.w(TAG, "Background horoscope sync timed out; astronomical Rashifal remains active", e)
            } else {
                Log.e(TAG, "Live horoscope sync timed out", e)
            }
            Result.failure(Exception("Horoscope sync timed out. Astronomical Rashifal remains active."))
        } catch (e: Exception) {
            if (isBackgroundAutoSync) {
                Log.w(TAG, "Background horoscope sync deferred (${e.message}); astronomical Rashifal remains active", e)
            } else {
                Log.e(TAG, "Live horoscope sync failed", e)
            }
            Result.failure(e)
        }
    }
}
