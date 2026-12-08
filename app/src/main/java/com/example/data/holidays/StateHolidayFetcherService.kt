package com.example.data.holidays

import android.util.Log
import com.example.data.panchang.classifyTransientAiError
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

private const val TAG = "StateHolidayFetcher"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

/**
 * Fetches state-specific regional and religious Indian holidays via Firebase AI Logic structured JSON
 * (`gemini-4-hydrogen` with automatic failover to `gemini-3.5-flash-lite` and unary fallback on
 * transient stream drops).
 */
class StateHolidayFetcherService {

    private val holidayItemSchema = Schema.obj(
        properties = mapOf(
            "month" to Schema.integer(description = "Gregorian calendar month 1 to 12"),
            "day" to Schema.integer(description = "Gregorian day of month 1 to 31"),
            "defaultName" to Schema.string(description = "Standard English name of the regional or religious holiday"),
            "localizedName" to Schema.string(description = "Authentic localized holiday name in the user's selected Indian language"),
            "religion" to Schema.string(description = "One of: HINDU, ISLAMIC, SIKH, CHRISTIAN, BUDDHIST, JAIN, PARSI_ZOROASTRIAN, CIVIC_CULTURAL"),
            "significance" to Schema.string(description = "One of: REGIONAL_STATE, RELIGIOUS, HARVEST_SEASONAL, NATIONAL, CULTURAL_HERITAGE"),
            "tradition" to Schema.string(description = "Short regional or religious tradition tag, e.g. Marathi New Year or Tamil Harvest"),
            "description" to Schema.string(description = "1-2 sentence cultural and state significance summary"),
            "gazetted" to Schema.boolean(description = "True if typically an official state public/gazetted holiday, false if restricted/optional")
        )
    )

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Brief 1-line summary of the state's holiday calendar"),
            "holidays" to Schema.array(
                items = holidayItemSchema,
                description = "12 to 20 authentic regional & multi-faith holidays observed in the specified Indian state/UT and year"
            )
        )
    )

    private fun buildJsonConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = this@StateHolidayFetcherService.responseSchema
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
            Log.w(TAG, "State holiday stream hit ${e.javaClass.simpleName}; retrying unary generateContent", e)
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
            Log.w(TAG, "Primary state holiday fetch timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!classifyTransientAiError(e)) throw e
            Log.w(TAG, "Primary state holiday fetch hit transient error (${e.javaClass.simpleName}); failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) {
            collectJsonWithStreamFallback(fallbackModel, prompt)
        }
    }

    suspend fun fetchRegionalHolidays(
        state: IndianState,
        year: Int,
        language: IndianLanguage,
        isBackgroundAutoSync: Boolean = false
    ): Result<List<HolidayRecord>> {
        val stateTarget = if (state == IndianState.ALL_INDIA) {
            "Major Pan-India & Multi-State Regional Festivals across India"
        } else {
            "the Indian state/UT of ${state.displayName} (${state.code})"
        }

        val prompt = """
            Provide an accurate official & cultural holiday list for $stateTarget for calendar year $year.
            Include:
            1. State foundation day / civic regional holidays unique to ${state.displayName}
            2. Major regional Hindu, harvest & temple festivals specific to ${state.displayName}
            3. Major Islamic, Sikh, Christian, Buddhist & Jain holidays officially observed in ${state.displayName} in $year (with accurate Gregorian dates for $year)
            For each item, populate:
            - month (1..12) and day (1..31) in year $year
            - defaultName in clear English
            - localizedName in ${language.englishName} (${language.nativeName}, script: ${language.scriptName})
            - religion strictly from: HINDU, ISLAMIC, SIKH, CHRISTIAN, BUDDHIST, JAIN, CIVIC_CULTURAL
            - significance strictly from: REGIONAL_STATE, RELIGIOUS, HARVEST_SEASONAL, NATIONAL, CULTURAL_HERITAGE
            - concise tradition and 1-2 sentence description
            - gazetted boolean
            Return 14 to 20 high-confidence entries for $year.
        """.trimIndent()

        return try {
            val rawJson = runWithFallback(prompt)
            val parsed = parseFetchedHolidaysJson(
                rawJson = rawJson,
                state = state,
                year = year,
                languageCode = language.code
            )
            if (parsed.isEmpty()) {
                Result.failure(IllegalStateException("No valid regional holidays returned for ${state.displayName} ($year)."))
            } else {
                Result.success(parsed)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            if (isBackgroundAutoSync) {
                Log.w(TAG, "State holiday background fetch timed out for ${state.code} $year; curated catalog active", e)
            } else {
                Log.e(TAG, "State holiday fetch timed out for ${state.code} $year", e)
            }
            Result.failure(Exception("Holiday fetch timed out; showing curated ${state.displayName} catalog."))
        } catch (e: Exception) {
            if (isBackgroundAutoSync) {
                Log.w(TAG, "State holiday background fetch deferred for ${state.code} $year (${e.message}); curated catalog active", e)
            } else {
                Log.e(TAG, "State holiday fetch failed for ${state.code} $year", e)
            }
            Result.failure(e)
        }
    }

    companion object {
        fun parseFetchedHolidaysJson(
            rawJson: String,
            state: IndianState,
            year: Int,
            languageCode: String
        ): List<HolidayRecord> {
            val trimmed = rawJson.trim().trimStart('\uFEFF').trim()
            if (trimmed.isBlank()) return emptyList()

            val parsedRoot = runCatching { MiniJsonReader(trimmed).readValue() }.getOrNull() ?: return emptyList()
            @Suppress("UNCHECKED_CAST")
            val items: List<Map<String, Any?>> = when (parsedRoot) {
                is List<*> -> parsedRoot.mapNotNull { it as? Map<String, Any?> }
                is Map<*, *> -> (parsedRoot["holidays"] as? List<*>)?.mapNotNull { it as? Map<String, Any?> }.orEmpty()
                else -> emptyList()
            }
            if (items.isEmpty()) return emptyList()

            val langKey = languageCode.lowercase().ifBlank { "en" }
            val seenIds = mutableSetOf<String>()
            val results = mutableListOf<HolidayRecord>()

            items.forEachIndexed { idx, obj ->
                val month = (obj["month"] as? Number)?.toInt() ?: -1
                val day = (obj["day"] as? Number)?.toInt() ?: -1
                if (!isValidDate(year, month, day)) return@forEachIndexed

                val defaultName = (obj["defaultName"] as? String)?.trim().orEmpty()
                if (defaultName.isBlank()) return@forEachIndexed

                val localizedName = (obj["localizedName"] as? String)?.trim().orEmpty()
                val tradition = (obj["tradition"] as? String)?.trim().orEmpty()
                    .ifBlank { "${state.displayName} Observance" }
                val description = (obj["description"] as? String)?.trim().orEmpty()
                    .ifBlank { "Regional and cultural observance celebrated in ${state.displayName}." }
                val gazetted = (obj["gazetted"] as? Boolean) ?: false

                val religion = HolidayReligion.fromRaw(
                    raw = obj["religion"] as? String,
                    tradition = tradition,
                    title = defaultName
                )
                val significance = parseSignificance(
                    raw = obj["significance"] as? String,
                    religion = religion,
                    defaultState = state
                )

                val slug = defaultName.lowercase()
                    .replace(Regex("[^a-z0-9]+"), "_")
                    .trim('_')
                    .take(28)
                    .ifBlank { "item_$idx" }
                val id = "live_${state.code.lowercase()}_${year}_${month}_${day}_$slug"
                if (!seenIds.add(id)) return@forEachIndexed

                val localizedMap = buildMap {
                    if (localizedName.isNotBlank() && localizedName != defaultName) {
                        put(langKey, localizedName)
                    }
                }

                results.add(
                    HolidayRecord(
                        id = id,
                        year = year,
                        month = month,
                        day = day,
                        defaultName = defaultName,
                        localizedNames = localizedMap,
                        states = setOf(state),
                        significance = significance,
                        tradition = tradition,
                        description = description,
                        gazetted = gazetted,
                        religion = religion,
                        isLiveFetched = true
                    )
                )
            }

            return results.sortedWith(compareBy({ it.month }, { it.day }, { it.defaultName }))
        }

        private fun parseSignificance(
            raw: String?,
            religion: HolidayReligion,
            defaultState: IndianState
        ): CulturalSignificance {
            val norm = raw?.trim()?.uppercase().orEmpty()
            return when {
                norm == "NATIONAL" -> CulturalSignificance.NATIONAL
                norm == "HARVEST_SEASONAL" || "HARVEST" in norm -> CulturalSignificance.HARVEST_SEASONAL
                norm == "CULTURAL_HERITAGE" || "HERITAGE" in norm -> CulturalSignificance.CULTURAL_HERITAGE
                norm == "REGIONAL_STATE" || "REGIONAL" in norm -> CulturalSignificance.REGIONAL_STATE
                norm == "RELIGIOUS" -> CulturalSignificance.RELIGIOUS
                religion != HolidayReligion.CIVIC_CULTURAL -> CulturalSignificance.RELIGIOUS
                defaultState == IndianState.ALL_INDIA -> CulturalSignificance.CULTURAL_HERITAGE
                else -> CulturalSignificance.REGIONAL_STATE
            }
        }

        private fun isValidDate(year: Int, month: Int, day: Int): Boolean {
            if (month !in 1..12 || day !in 1..31) return false
            val maxDay = when (month) {
                2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
                4, 6, 9, 11 -> 30
                else -> 31
            }
            return day <= maxDay
        }
    }
}

private class MiniJsonReader(private val input: String) {
    private var pos = 0

    fun readValue(): Any? {
        skipWhitespace()
        if (pos >= input.length) return null
        return when (val ch = input[pos]) {
            '{' -> readObject()
            '[' -> readArray()
            '"' -> readString()
            't', 'f' -> readBoolean()
            'n' -> readNull()
            '-', in '0'..'9' -> readNumber()
            else -> throw IllegalArgumentException("Unexpected char '$ch' at $pos")
        }
    }

    private fun readObject(): Map<String, Any?> {
        pos++ // '{'
        val map = linkedMapOf<String, Any?>()
        skipWhitespace()
        if (pos < input.length && input[pos] == '}') {
            pos++
            return map
        }
        while (pos < input.length) {
            skipWhitespace()
            val key = readString()
            skipWhitespace()
            if (pos >= input.length || input[pos] != ':') {
                throw IllegalArgumentException("Expected ':' at $pos")
            }
            pos++
            map[key] = readValue()
            skipWhitespace()
            if (pos < input.length && input[pos] == ',') {
                pos++
            } else if (pos < input.length && input[pos] == '}') {
                pos++
                return map
            } else {
                throw IllegalArgumentException("Expected ',' or '}' at $pos")
            }
        }
        return map
    }

    private fun readArray(): List<Any?> {
        pos++ // '['
        val list = mutableListOf<Any?>()
        skipWhitespace()
        if (pos < input.length && input[pos] == ']') {
            pos++
            return list
        }
        while (pos < input.length) {
            list.add(readValue())
            skipWhitespace()
            if (pos < input.length && input[pos] == ',') {
                pos++
            } else if (pos < input.length && input[pos] == ']') {
                pos++
                return list
            } else {
                throw IllegalArgumentException("Expected ',' or ']' at $pos")
            }
        }
        return list
    }

    private fun readString(): String {
        if (pos >= input.length || input[pos] != '"') {
            throw IllegalArgumentException("Expected '\"' at $pos")
        }
        pos++
        val sb = StringBuilder()
        while (pos < input.length) {
            val ch = input[pos++]
            when (ch) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (pos >= input.length) break
                    when (val esc = input[pos++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (pos + 4 <= input.length) {
                                val hex = input.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                        }
                        else -> sb.append(esc)
                    }
                }
                else -> sb.append(ch)
            }
        }
        throw IllegalArgumentException("Unterminated string")
    }

    private fun readBoolean(): Boolean {
        return if (input.startsWith("true", pos)) {
            pos += 4
            true
        } else if (input.startsWith("false", pos)) {
            pos += 5
            false
        } else {
            throw IllegalArgumentException("Invalid boolean at $pos")
        }
    }

    private fun readNull(): Any? {
        if (input.startsWith("null", pos)) {
            pos += 4
            return null
        }
        throw IllegalArgumentException("Invalid null at $pos")
    }

    private fun readNumber(): Number {
        val start = pos
        if (input[pos] == '-') pos++
        while (pos < input.length && (input[pos].isDigit() || input[pos] in ".eE+-")) {
            pos++
        }
        val token = input.substring(start, pos)
        return token.toLongOrNull() ?: token.toDouble()
    }

    private fun skipWhitespace() {
        while (pos < input.length && input[pos].isWhitespace()) pos++
    }
}
