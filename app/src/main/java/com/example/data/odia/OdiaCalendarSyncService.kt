package com.example.data.odia

import android.util.Log
import com.example.data.ai.GroundingSource
import com.example.data.panchang.classifyTransientAiError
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
import java.util.Calendar

private const val TAG = "OdiaCalendarSyncService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

/**
 * Fetches live structured Odia Panjika monthly updates (Sankranti, Ekadashi, Purnima, Amavasya,
 * Brata/Osha, and Srimandira Niti) across all 8 Odia calendar editions via Firebase AI Logic,
 * and supports real-time Google Search grounded verification of Odia Panjika editions.
 */
class OdiaCalendarSyncService {

    private val odiaUpdateSchema = Schema.obj(
        properties = mapOf(
            "monthSummary" to Schema.string(
                description = "Brief summary of the current Odia lunar-solar month, Sakabda, and Sankranti"
            ),
            "events" to Schema.array(
                description = "Upcoming observances across all 8 Odia Panjika editions",
                items = Schema.obj(
                    properties = mapOf(
                        "dateIso" to Schema.string(description = "YYYY-MM-DD date"),
                        "titleEnglish" to Schema.string(description = "Festival or observance title in English"),
                        "titleOdia" to Schema.string(description = "Festival or observance title in authentic Odia script"),
                        "editionName" to Schema.string(description = "Relevant Odia Panjika editions, e.g. Kohinoor, Jagannath, Biraja, Khadiratna"),
                        "tithiSummary" to Schema.string(description = "Lunar Tithi, Paksha, and Sankranti window in IST"),
                        "detail" to Schema.string(description = "Concise ritual note, Muhurat, or edition difference")
                    )
                )
            )
        )
    )

    private fun buildJsonConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = odiaUpdateSchema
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
            Log.w(TAG, "Primary Odia sync model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary Odia sync hit transient failure (${e.javaClass.simpleName}); failing over", e)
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
            Log.w(TAG, "Odia sync stream hit ${e.javaClass.simpleName}; retrying unary generateContent", e)
            model.generateContent(prompt).text.orEmpty()
        }
    }

    suspend fun fetchLiveOdiaUpdates(
        year: Int,
        monthOneBased: Int,
        activeEdition: OdiaPanjikaEdition,
        isBackgroundAutoSync: Boolean = false
    ): Result<Pair<String, List<OdiaLiveUpdateNote>>> {
        val cal = Calendar.getInstance()
        val todayIso = "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val editionNames = OdiaPanjikaEdition.entries.joinToString(", ") {
            "${it.englishName} (${it.odiaName})"
        }
        val prompt = """
            Generate an accurate Odia Panjika live almanac update for $year-${"%02d".format(monthOneBased)} (today is $todayIso).
            Prioritize ${activeEdition.englishName} (${activeEdition.odiaName} · ${activeEdition.astronomicalSystem}) while comparing dates across all 8 Odia calendars: $editionNames.
            Include 6 to 8 key dates for this month and next month in Odisha: Sankranti, Ekadashi (noting Srimandira vs Smarta if different), Purnima, Amavasya, Srimandira Niti, Odisha Government holidays, and regional Brata/Osha observances.
            Provide authentic Odia script titles in titleOdia, accurate YYYY-MM-DD dates in dateIso, lunar Tithi/Paksha timing in tithiSummary, and concise details in detail.
        """.trimIndent()

        return try {
            val jsonText = runWithFallback(primaryJsonModel, fallbackJsonModel) { model ->
                collectJsonWithStreamFallback(model, prompt)
            }
            val normalizedJson = jsonText.trim().trimStart('\uFEFF').trim()
            if (normalizedJson.isBlank()) {
                return Result.failure(IllegalStateException("Live Odia Panjika sync returned empty response."))
            }

            val root = JSONObject(normalizedJson)
            val summary = root.optString("monthSummary").ifBlank {
                "Auto-updated for ${activeEdition.odiaName}"
            }
            val arr = root.optJSONArray("events")
            val parsedNotes = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val dateIso = item.optString("dateIso").trim()
                        val titleEn = item.optString("titleEnglish").trim()
                        val titleOr = item.optString("titleOdia").trim()
                        val editionName = item.optString("editionName").trim()
                        val detail = item.optString("detail").trim()
                        val tithiSummary = item.optString("tithiSummary").trim()
                        if (dateIso.isNotEmpty() && (titleEn.isNotEmpty() || titleOr.isNotEmpty())) {
                            add(
                                OdiaLiveUpdateNote(
                                    dateIso = dateIso,
                                    titleEnglish = titleEn.ifEmpty { titleOr },
                                    titleOdia = titleOr.ifEmpty { titleEn },
                                    editionName = editionName.ifEmpty { activeEdition.englishName },
                                    detail = detail,
                                    tithiSummary = tithiSummary
                                )
                            )
                        }
                    }
                }
            }
            Result.success(summary to parsedNotes)
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            if (isBackgroundAutoSync) {
                Log.w(TAG, "Odia background sync timed out; built-in Panjika remains active", e)
            } else {
                Log.e(TAG, "Odia live calendar sync timed out", e)
            }
            Result.failure(Exception("Live Odia sync timed out. Built-in Panjika remains active."))
        } catch (e: Exception) {
            if (isBackgroundAutoSync) {
                Log.w(TAG, "Odia background sync deferred (${e.message}); built-in Panjika remains active", e)
            } else {
                Log.e(TAG, "Odia live calendar sync failed", e)
            }
            Result.failure(e)
        }
    }

    /**
     * Performs a real-time Google Search grounded query across all major Odia Panjikas and
     * official Odisha calendar notifications, returning verified details and web sources.
     */
    suspend fun searchLiveOdiaPanjikaDetails(
        year: Int,
        monthOneBased: Int,
        activeEdition: OdiaPanjikaEdition,
        responseLanguageName: String
    ): Result<Pair<String, List<GroundingSource>>> {
        val monthStr = "%04d-%02d".format(year, monthOneBased)
        val editions = OdiaPanjikaEdition.entries.joinToString(", ") { "${it.englishName} (${it.odiaName})" }
        val prompt = """
            Use live Google Search to verify complete $monthStr and full $year Odia Panjika & calendar details for ${activeEdition.englishName} (${activeEdition.odiaName}) alongside all Odisha editions ($editions).
            Cover:
            1. Exact Sankranti, Purnima, Amavasya, and Ekadashi dates & IST timings for $monthStr.
            2. Any date or Tithi differences between Kohinoor, Biraja, Radharaman, Khadiratna, Bhagyadeep, Utkal Panchanga, and Puri Srimandira Mukti Mandap Niti.
            3. Official Odisha Government public & optional holidays and regional Brata/Osha observances.
            4. Auspicious Vivaha / Bratopanayana / Griha Pravesha window highlights if applicable.
            Write concisely in $responseLanguageName with Odia script names preserved.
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
            Log.e(TAG, "Odia live search timed out", e)
            Result.failure(Exception("Live Panjika search timed out. Please try again."))
        } catch (e: Exception) {
            Log.e(TAG, "Odia live search failed", e)
            Result.failure(e)
        }
    }
}
