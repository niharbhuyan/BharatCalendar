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

private const val TAG = "CommunityCalFetcher"
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 38_000L

data class CommunityFetchPayload(
    val summary: String,
    val holidays: List<HolidayRecord>,
    val auspiciousDates: List<CommunityAuspiciousDate>
)

/**
 * Fetches community-tailored Indian National Holidays, Regional State Holidays,
 * Religious Festivals, and Community Auspicious Dates via Firebase AI Logic structured JSON
 * (`gemini-4-hydrogen` with automatic failover to `gemini-3.5-flash-lite`).
 */
class CommunityCalendarFetcherService {

    private val holidayItemSchema = Schema.obj(
        properties = mapOf(
            "month" to Schema.integer(description = "Gregorian calendar month 1 to 12"),
            "day" to Schema.integer(description = "Gregorian day of month 1 to 31"),
            "defaultName" to Schema.string(description = "Standard English name of the holiday or festival"),
            "localizedName" to Schema.string(description = "Authentic localized name in the user's selected Indian language"),
            "religion" to Schema.string(description = "One of: HINDU, ISLAMIC, SIKH, CHRISTIAN, BUDDHIST, JAIN, PARSI_ZOROASTRIAN, CIVIC_CULTURAL"),
            "significance" to Schema.string(description = "One of: NATIONAL, REGIONAL_STATE, RELIGIOUS, HARVEST_SEASONAL, CULTURAL_HERITAGE"),
            "tradition" to Schema.string(description = "Short community or regional tradition label"),
            "description" to Schema.string(description = "1-2 sentence community and regional significance summary"),
            "gazetted" to Schema.boolean(description = "True if typically an official public/gazetted holiday, false if restricted/community observance"),
            "isPanIndia" to Schema.boolean(description = "True if observed nationwide across India, false if regional/state-specific")
        )
    )

    private val auspiciousItemSchema = Schema.obj(
        properties = mapOf(
            "month" to Schema.integer(description = "Gregorian calendar month 1 to 12"),
            "day" to Schema.integer(description = "Gregorian day of month 1 to 31"),
            "defaultName" to Schema.string(description = "Standard English name of the auspicious or sacred date"),
            "localizedName" to Schema.string(description = "Authentic localized name in the selected Indian language"),
            "sacredTiming" to Schema.string(description = "Sacred window or observance timing, e.g. Amritvela, Brahma Muhurta, Maghrib to Fajr"),
            "auspiciousFor" to Schema.string(description = "Practices, ceremonies, prayers, or blessings this date is auspicious for"),
            "traditionNote" to Schema.string(description = "Concise calendar note (Tithi, Hijri day, Nanakshahi month, or community tradition)"),
            "isMajorSacredDay" to Schema.boolean(description = "True for premier sacred/auspicious days of the year")
        )
    )

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "1-line summary of the community's calendar highlights for the state & year"),
            "holidays" to Schema.array(
                items = holidayItemSchema,
                description = "10 to 16 authentic national, regional state, and religious holidays/festivals relevant to this community"
            ),
            "auspiciousDates" to Schema.array(
                items = auspiciousItemSchema,
                description = "8 to 14 auspicious & sacred observance dates specific to this community's traditional calendar"
            )
        )
    )

    private fun buildJsonConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = this@CommunityCalendarFetcherService.responseSchema
        maxOutputTokens = 6144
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
            Log.w(TAG, "Stream hit ${e.javaClass.simpleName}; retrying unary generateContent", e)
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
            Log.w(TAG, "Primary community fetch timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!classifyTransientAiError(e)) throw e
            Log.w(TAG, "Primary community fetch hit transient error (${e.javaClass.simpleName}); failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) {
            collectJsonWithStreamFallback(fallbackModel, prompt)
        }
    }

    suspend fun fetchCommunityCalendar(
        community: IndianCommunity,
        state: IndianState,
        year: Int,
        language: IndianLanguage
    ): Result<CommunityFetchPayload> {
        val stateScope = if (state == IndianState.ALL_INDIA) {
            "Pan-India (major states & Union Territories)"
        } else {
            "${state.displayName}, India"
        }

        val prompt = """
            Build an authentic $year calendar dataset for the ${community.displayName} in $stateScope using their ${community.sacredCalendarName} alongside Indian National and State holidays.
            Localize names into ${language.englishName} (${language.nativeName}, script code: ${language.code}).

            Include in `holidays` (12-16 items):
            1. Major National holidays of India (Republic Day Jan 26, Independence Day Aug 15, Gandhi Jayanti Oct 2).
            2. Regional / state-specific public & cultural holidays of $stateScope observed by or important to ${community.displayName}.
            3. Key religious & cultural festivals specific to ${community.displayName} in $year with accurate Gregorian dates.

            Include in `auspiciousDates` (8-12 items):
            - Authentic sacred, fasting, prayer, or auspicious muhurat dates specific to ${community.displayName} in $year (for example: Vedic Ekadashi/Purnima/Abujha Muhurats for Hindu; Laylat al-Qadr/Ramadan/Shab-e-Barat/Arafah for Islamic; Sangrand/Puranmashi/Amritvela dates for Sikh; Epiphany/Palm Sunday/Feast days for Christian; Uposatha/Asalha/Lhabab Duchen for Buddhist; Paryushan/Ashtahnika/Akshaya Tritiya Parna for Jain; Jamshedi & Shenshai Navroz/Adar Roj/Khordad Sal for Parsi; Sarhul/Karma/Wangala/Hornbill sacred dates for Tribal & Folk communities).

            Requirements:
            - All dates must be strictly valid Gregorian dates within year $year.
            - Set `significance` to NATIONAL, REGIONAL_STATE, RELIGIOUS, HARVEST_SEASONAL, or CULTURAL_HERITAGE.
            - Set `religion` to one of HINDU, ISLAMIC, SIKH, CHRISTIAN, BUDDHIST, JAIN, PARSI_ZOROASTRIAN, CIVIC_CULTURAL.
            - Keep `description` and `traditionNote` accurate, respectful, and concise.
        """.trimIndent()

        return try {
            val raw = runWithFallback(prompt)
            val parsed = parseCommunityFetchJson(
                rawJson = raw,
                community = community,
                state = state,
                year = year,
                languageCode = language.code
            )
            if (parsed.holidays.isEmpty() && parsed.auspiciousDates.isEmpty()) {
                Result.failure(IllegalStateException("Received empty community calendar payload for ${community.shortLabel} ($year)."))
            } else {
                Result.success(parsed)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Community fetch failed for ${community.id} / ${state.code} ($year)", e)
            Result.failure(e)
        }
    }

    companion object {
        fun stripJsonFence(raw: String): String {
            var trimmed = raw.trim()
            if (trimmed.startsWith("```")) {
                trimmed = trimmed
                    .removePrefix("```json")
                    .removePrefix("```JSON")
                    .removePrefix("```")
                    .trim()
                if (trimmed.endsWith("```")) {
                    trimmed = trimmed.removeSuffix("```").trim()
                }
            }
            val start = trimmed.indexOf('{')
            val end = trimmed.lastIndexOf('}')
            return if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
        }

        private fun parseSignificance(raw: String?): CulturalSignificance {
            return when (raw?.trim()?.uppercase()) {
                "NATIONAL" -> CulturalSignificance.NATIONAL
                "RELIGIOUS" -> CulturalSignificance.RELIGIOUS
                "HARVEST_SEASONAL", "HARVEST" -> CulturalSignificance.HARVEST_SEASONAL
                "CULTURAL_HERITAGE", "CULTURAL" -> CulturalSignificance.CULTURAL_HERITAGE
                else -> CulturalSignificance.REGIONAL_STATE
            }
        }

        private fun isValidMonthDay(year: Int, month: Int, day: Int): Boolean {
            if (month !in 1..12 || day !in 1..31) return false
            val maxDay = when (month) {
                2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
                4, 6, 9, 11 -> 30
                else -> 31
            }
            return day <= maxDay
        }

        @Suppress("UNCHECKED_CAST")
        fun parseCommunityFetchJson(
            rawJson: String,
            community: IndianCommunity,
            state: IndianState,
            year: Int,
            languageCode: String
        ): CommunityFetchPayload {
            val cleaned = stripJsonFence(rawJson)
            if (cleaned.isBlank()) {
                return CommunityFetchPayload("", emptyList(), emptyList())
            }
            val root = runCatching {
                CommunityJsonReader(cleaned).readValue() as? Map<String, Any?>
            }.getOrNull() ?: return CommunityFetchPayload("", emptyList(), emptyList())

            val summary = (root["summary"] as? String).orEmpty().trim()
            val holidaysArray = (root["holidays"] as? List<Any?>).orEmpty()
            val auspiciousArray = (root["auspiciousDates"] as? List<Any?>).orEmpty()

            val seenHolidayKeys = HashSet<String>()
            val holidays = mutableListOf<HolidayRecord>()

            holidaysArray.forEach { rawItem ->
                val obj = rawItem as? Map<String, Any?> ?: return@forEach
                val month = (obj["month"] as? Number)?.toInt() ?: -1
                val day = (obj["day"] as? Number)?.toInt() ?: -1
                if (!isValidMonthDay(year, month, day)) return@forEach

                val defaultName = (obj["defaultName"] as? String).orEmpty().trim()
                if (defaultName.isBlank()) return@forEach
                val localizedName = (obj["localizedName"] as? String).orEmpty().trim()
                    .ifBlank { defaultName }
                val significance = parseSignificance(obj["significance"] as? String)
                val tradition = (obj["tradition"] as? String).orEmpty().trim()
                    .ifBlank { community.shortLabel }
                val description = (obj["description"] as? String).orEmpty().trim()
                    .ifBlank { "Observed by ${community.displayName} in ${state.displayName}." }
                val gazetted = (obj["gazetted"] as? Boolean)
                    ?: (significance == CulturalSignificance.NATIONAL)
                val isPanIndia = (obj["isPanIndia"] as? Boolean)
                    ?: (significance == CulturalSignificance.NATIONAL)
                val religion = HolidayReligion.fromRaw(
                    raw = obj["religion"] as? String,
                    tradition = tradition,
                    title = defaultName
                )

                val slug = defaultName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                val dedupKey = "${year}_${month}_${day}_$slug"
                if (!seenHolidayKeys.add(dedupKey)) return@forEach

                val localizedMap = if (localizedName != defaultName && languageCode.isNotBlank()) {
                    mapOf(languageCode to localizedName)
                } else {
                    emptyMap()
                }

                holidays += HolidayRecord(
                    id = "comm_${community.id}_${state.code.lowercase()}_$dedupKey",
                    year = year,
                    month = month,
                    day = day,
                    defaultName = defaultName,
                    localizedNames = localizedMap,
                    states = if (isPanIndia) setOf(IndianState.ALL_INDIA) else setOf(state),
                    significance = significance,
                    tradition = tradition,
                    description = description,
                    gazetted = gazetted,
                    religion = religion,
                    isLiveFetched = true
                )
            }

            val seenAuspiciousKeys = HashSet<String>()
            val auspiciousDates = mutableListOf<CommunityAuspiciousDate>()

            auspiciousArray.forEach { rawItem ->
                val obj = rawItem as? Map<String, Any?> ?: return@forEach
                val month = (obj["month"] as? Number)?.toInt() ?: -1
                val day = (obj["day"] as? Number)?.toInt() ?: -1
                if (!isValidMonthDay(year, month, day)) return@forEach

                val defaultName = (obj["defaultName"] as? String).orEmpty().trim()
                if (defaultName.isBlank()) return@forEach
                val localizedName = (obj["localizedName"] as? String).orEmpty().trim()
                    .ifBlank { defaultName }
                val sacredTiming = (obj["sacredTiming"] as? String).orEmpty().trim()
                    .ifBlank { "Morning & Traditional Observance" }
                val auspiciousFor = (obj["auspiciousFor"] as? String).orEmpty().trim()
                    .ifBlank { "Prayers, blessings & community observance" }
                val traditionNote = (obj["traditionNote"] as? String).orEmpty().trim()
                    .ifBlank { community.sacredCalendarName }
                val isMajor = (obj["isMajorSacredDay"] as? Boolean) ?: true

                val slug = defaultName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                val dedupKey = "${year}_${month}_${day}_$slug"
                if (!seenAuspiciousKeys.add(dedupKey)) return@forEach

                auspiciousDates += CommunityAuspiciousDate(
                    id = "comm_aus_${community.id}_${state.code.lowercase()}_$dedupKey",
                    year = year,
                    month = month,
                    day = day,
                    community = community,
                    defaultName = defaultName,
                    localizedName = localizedName,
                    sacredTiming = sacredTiming,
                    auspiciousFor = auspiciousFor,
                    traditionNote = traditionNote,
                    isMajorSacredDay = isMajor,
                    isLiveFetched = true
                )
            }

            return CommunityFetchPayload(
                summary = summary,
                holidays = holidays.sortedWith(compareBy<HolidayRecord> { it.month }.thenBy { it.day }),
                auspiciousDates = auspiciousDates.sortedWith(compareBy<CommunityAuspiciousDate> { it.month }.thenBy { it.day })
            )
        }
    }
}

private class CommunityJsonReader(private val input: String) {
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
        pos++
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
        pos++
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
