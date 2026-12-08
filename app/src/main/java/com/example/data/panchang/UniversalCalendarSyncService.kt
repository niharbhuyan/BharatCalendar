package com.example.data.panchang

import android.util.Log
import com.example.data.ai.GroundingSource
import com.example.data.holidays.IndianState
import com.example.localization.IndianLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "UniversalCalendarSync"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

/**
 * Fetches daily automatic Panchang, regional calendar, and Panjika updates across
 * all 22 Indian languages + English using Firebase AI Logic, plus real-time Google Search
 * verification with source citations.
 */
class UniversalCalendarSyncService {

    private val dailyPanjikaSchema = Schema.obj(
        properties = mapOf(
            "eraSummary" to Schema.string(
                description = "Active traditional year/Samvat/era and regional lunar/solar month name in the target language"
            ),
            "todayPanjikaSummary" to Schema.string(
                description = "Concise daily Panchang overview (Tithi end time, Nakshatra, Yoga, Vrat/festival highlight) written naturally in the requested language"
            ),
            "auspiciousWindow" to Schema.string(
                description = "Today's Shubh Muhurat / Abhijit / Amrit Kalam / Choghadiya or Nalla Neram note"
            ),
            "observances" to Schema.array(
                description = "4 to 6 upcoming regional festivals, Vratas, Sankrantis, Ekadashis, or state holidays relevant to this language and region",
                items = Schema.obj(
                    properties = mapOf(
                        "dateIso" to Schema.string(description = "YYYY-MM-DD date"),
                        "title" to Schema.string(description = "Festival or observance title localized in the target Indian language"),
                        "almanacEdition" to Schema.string(description = "Primary regional Panjika/calendar confirming this date"),
                        "tithiWindow" to Schema.string(description = "Exact Tithi, Sankranti, or Paksha window in IST"),
                        "significance" to Schema.string(description = "Short ritual or cultural significance note")
                    )
                )
            )
        )
    )

    private fun buildJsonConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = dailyPanjikaSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun buildSearchConfig(level: ThinkingLevel) = generationConfig {
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryJsonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildJsonConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackJsonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildJsonConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primarySearchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            tools = listOf(Tool.googleSearch()),
            generationConfig = buildSearchConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackSearchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            tools = listOf(Tool.googleSearch()),
            generationConfig = buildSearchConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean = classifyTransientAiError(e)

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary calendar sync timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary calendar sync hit transient failure (${e.javaClass.simpleName}); failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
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
            if (!isTransientAiFailure(e) || e is QuotaExceededException) throw e
            Log.w(TAG, "Stream framing hit ${e.javaClass.simpleName}; retrying unary generateContent", e)
            model.generateContent(prompt).text.orEmpty()
        }
    }

    suspend fun fetchDailyPanjikaSnapshot(
        todayIso: String,
        year: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage,
        state: IndianState,
        selectedAlmanac: RegionalAlmanacEdition? = null,
        isBackgroundAutoSync: Boolean = false
    ): Result<LiveLanguagePanjikaSnapshot> {
        val profile = RegionalPanjikaCatalog.forLanguage(language.code)
        val primaryAlmanac = selectedAlmanac ?: profile.almanacs.first()
        val almanacs = profile.almanacs.joinToString(", ") { "${it.name} (${it.nativeName})" }
        val eraYear = profile.eraYearForDate(year, monthOneBased, day)
        val prompt = """
            Generate an accurate daily Panjika & regional calendar update for $todayIso in ${language.englishName} (${language.nativeName}, script: ${language.scriptName}) for region ${state.displayName}, India.
            Preferred Active Panjika: ${primaryAlmanac.name} (${primaryAlmanac.nativeName} · ${primaryAlmanac.origin} · ${primaryAlmanac.calculationTradition})
            Calendar Tradition: ${profile.calendarTraditionTitle} (${profile.nativeCalendarTitle})
            Era System: ${profile.eraName} $eraYear · Month System: ${profile.monthSystem}
            All Regional Panjikas / Calendars to reference: $almanacs.
            Write eraSummary, todayPanjikaSummary, auspiciousWindow, and observance titles naturally in ${language.nativeName} (${language.englishName}) script.
            Include 4 to 6 upcoming Ekadashi, Sankranti, Purnima, Amavasya, Vrata, or official regional festivals over the next 45 days from $todayIso.
        """.trimIndent()

        return try {
            val jsonText = runWithFallback(primaryJsonModel, fallbackJsonModel) { model ->
                collectJsonWithStreamFallback(model, prompt)
            }
            val normalizedJson = jsonText.trim().trimStart('\uFEFF').trim()
            if (normalizedJson.isBlank()) {
                return Result.failure(IllegalStateException("Daily Panjika auto-update returned empty output."))
            }

            val root = JSONObject(normalizedJson)
            val eraSummary = root.optString("eraSummary").ifBlank {
                "${profile.nativeEraName} $eraYear"
            }
            val summary = root.optString("todayPanjikaSummary").ifBlank {
                profile.overviewNote
            }
            val auspicious = root.optString("auspiciousWindow").ifBlank {
                profile.monthSystem
            }
            val arr = root.optJSONArray("observances")
            val observances = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val obsDate = item.optString("dateIso").trim()
                        val title = item.optString("title").trim()
                        val edition = item.optString("almanacEdition").trim()
                        val tithi = item.optString("tithiWindow").trim()
                        val sig = item.optString("significance").trim()
                        if (obsDate.isNotEmpty() && title.isNotEmpty()) {
                            add(
                                DailyAlmanacNote(
                                    dateIso = obsDate,
                                    title = title,
                                    almanacEdition = edition.ifEmpty {
                                        profile.almanacs.firstOrNull()?.nativeName ?: profile.nativeCalendarTitle
                                    },
                                    tithiWindow = tithi,
                                    significance = sig
                                )
                            )
                        }
                    }
                }
            }

            Result.success(
                LiveLanguagePanjikaSnapshot(
                    languageCode = language.code,
                    dateIso = todayIso,
                    calendarTradition = profile.nativeCalendarTitle,
                    eraSummary = eraSummary,
                    todayPanjikaSummary = summary,
                    auspiciousWindow = auspicious,
                    observances = observances,
                    updatedEpochMs = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            if (isBackgroundAutoSync) {
                Log.w(TAG, "Daily Panjika background sync timed out; using built-in astronomical Panchang", e)
            } else {
                Log.e(TAG, "Daily Panjika sync timed out", e)
            }
            Result.failure(Exception("Daily Panjika sync timed out. Local astronomical Panchang active."))
        } catch (e: Exception) {
            if (isBackgroundAutoSync) {
                Log.w(TAG, "Daily Panjika background sync deferred (${e.message}); using built-in astronomical Panchang", e)
            } else {
                Log.e(TAG, "Daily Panjika sync failed", e)
            }
            Result.failure(e)
        }
    }

    /**
     * Real-time Google Search grounded verification of all traditional calendars, Panjikas,
     * Tithi timings, and regional holidays for the user's active Indian language and state.
     */
    suspend fun searchLiveRegionalPanjikaDetails(
        year: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage,
        state: IndianState,
        selectedAlmanac: RegionalAlmanacEdition? = null
    ): Result<Pair<String, List<GroundingSource>>> {
        val profile = RegionalPanjikaCatalog.forLanguage(language.code)
        val primaryAlmanac = selectedAlmanac ?: profile.almanacs.first()
        val dateIso = "%04d-%02d-%02d".format(year, monthOneBased, day)
        val almanacs = profile.almanacs.joinToString(", ") { "${it.name} (${it.nativeName})" }
        val eraYear = profile.eraYearForDate(year, monthOneBased, day)
        val prompt = """
            Use live Google Search to verify complete regional calendar and Panjika details for $dateIso (and full month $year-${"%02d".format(monthOneBased)}) in ${language.englishName} (${language.nativeName}) for ${state.displayName}, highlighting ${primaryAlmanac.name} (${primaryAlmanac.nativeName}).
            Cover:
            1. Exact Tithi, Nakshatra, Yoga, Karana, Ekadashi, Purnima, Amavasya, and Sankranti IST timings across $almanacs.
            2. Active ${profile.eraName} ($eraYear), month system (${profile.monthSystem}), and New Year (${profile.newYearName}) details.
            3. Official state holidays, cultural Vratas/festivals (${profile.signatureObservances.joinToString(", ")}), and auspicious Muhurat highlights.
            Respond clearly and concisely in ${language.nativeName} (${language.englishName}), preserving traditional terms in ${language.scriptName}.
        """.trimIndent()

        return try {
            val result = runWithFallback(primarySearchModel, fallbackSearchModel) { model ->
                val buffer = StringBuilder()
                val seenUrls = LinkedHashSet<String>()
                val sources = mutableListOf<GroundingSource>()

                model.generateContentStream(prompt).collect { chunk ->
                    chunk.candidates.firstOrNull()?.groundingMetadata?.groundingChunks?.forEach { gChunk ->
                        val web = gChunk.web
                        val url = web?.uri
                        if (!url.isNullOrBlank() && seenUrls.add(url)) {
                            sources.add(
                                GroundingSource(
                                    title = web.title?.takeIf { it.isNotBlank() } ?: url,
                                    url = url
                                )
                            )
                        }
                    }
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString() to sources.toList()
            }
            if (result.first.isBlank()) {
                Result.failure(IllegalStateException("Live Google Search returned an empty Panjika summary."))
            } else {
                Result.success(result)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Live regional Panjika search timed out", e)
            Result.failure(Exception("Live Panjika search timed out. Please try again."))
        } catch (e: Exception) {
            Log.e(TAG, "Live regional Panjika search failed", e)
            Result.failure(e)
        }
    }
}
