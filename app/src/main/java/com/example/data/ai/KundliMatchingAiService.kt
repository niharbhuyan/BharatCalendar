package com.example.data.ai

import android.util.Log
import com.example.data.holidays.IndianState
import com.example.data.panchang.KundliMilanMatchResult
import com.example.data.panchang.classifyTransientAiError
import com.example.localization.IndianLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class AiKundliCompatibilityReport(
    val overallVerdictHeadline: String,
    val executiveSummary: String,
    val emotionalChemistryScore: Int,
    val emotionalInsight: String,
    val communicationScore: Int,
    val communicationInsight: String,
    val longTermHarmonyScore: Int,
    val longTermHarmonyInsight: String,
    val financialFamilyScore: Int,
    val financialFamilyInsight: String,
    val keyStrengths: List<String>,
    val growthAreasAndChallenges: List<String>,
    val doshaAnalysis: String,
    val traditionalRemediesAndVrats: List<String>,
    val recommendedVivahMuhuratGuidance: String,
    val modelUsed: String,
    val languageCode: String,
    val generatedEpochMs: Long = System.currentTimeMillis()
)

/**
 * Firebase AI Logic service powering AI Kundli Matching & Horoscope Compatibility.
 * Follows the Gemini Firebase AI Logic contract:
 * - Primary model: gemini-4-hydrogen with ThinkingLevel.LOW + maxOutputTokens = 4096
 * - Automatic failover model: gemini-3.5-flash-lite with ThinkingLevel.MINIMAL + maxOutputTokens = 4096
 * - Split timeout budget: 25s primary -> 35s fallback (total <= 60s), failing over only on transient errors
 * - Structured JSON via Schema.obj streamed with generateContentStream() and parsed directly with JSONObject
 */
class KundliMatchingAiService {

    private val systemInstructionContent: Content by lazy {
        content {
            text(
                """
                You are Bharat Calendar's Senior Vedic Jyotish & Ashtakoota Kundli Milan Scholar.
                Given two partners' Moon Rashis, Janma Nakshatras, Padas, Rashi Lords, and their exact computed 36-Guna Ashtakoota Milan breakdown (Varna, Vashya, Tara, Yoni, Graha Maitri, Gana, Bhakoot, Nadi) along with Dosha checks, produce a warm, insightful, balanced, and deeply authentic Vedic compatibility reading.
                Guidelines:
                - Ground your interpretation directly in the exact Guna scores, Nakshatras, Rashis, and planetary lords provided.
                - Be encouraging, practical, and respectful — never use fearmongering or fatalistic language about Nadi, Bhakoot, or Gana Doshas; explain classical cancellations (Parihara) and constructive communication or spiritual remedies calmly.
                - Always write every user-facing field in the exact requested Indian language and script while keeping classical Vedic Jyotish terms clear.
                - Keep every field concise and scannable so the structured JSON fits comfortably inside the token budget.
                """.trimIndent()
            )
        }
    }

    private val compatibilitySchema: Schema = Schema.obj(
        properties = mapOf(
            "overallVerdictHeadline" to Schema.string(
                description = "Warm 6-12 word compatibility verdict headline in the requested language"
            ),
            "executiveSummary" to Schema.string(
                description = "3-4 sentence holistic Vedic compatibility summary referencing the Ashtakoota Guna score, Rashis, and Nakshatras"
            ),
            "emotionalChemistryScore" to Schema.integer(
                description = "Emotional & romantic resonance score from 0 to 100"
            ),
            "emotionalInsight" to Schema.string(
                description = "2 sentences on emotional bonding, Moon sign synergy, and Yoni/Vashya harmony"
            ),
            "communicationScore" to Schema.integer(
                description = "Communication & intellectual alignment score from 0 to 100"
            ),
            "communicationInsight" to Schema.string(
                description = "2 sentences on Graha Maitri, mental wavelength, and resolving disagreements"
            ),
            "longTermHarmonyScore" to Schema.integer(
                description = "Long-term commitment, adaptability & life-path harmony score from 0 to 100"
            ),
            "longTermHarmonyInsight" to Schema.string(
                description = "2 sentences on Gana temperament, Tara destiny support, and lifelong stability"
            ),
            "financialFamilyScore" to Schema.integer(
                description = "Family prosperity, values & household harmony score from 0 to 100"
            ),
            "financialFamilyInsight" to Schema.string(
                description = "2 sentences on Bhakoot axis, Varna values, and shared prosperity"
            ),
            "keyStrengths" to Schema.array(
                items = Schema.string(),
                description = "3 to 4 specific relationship strengths drawn from the charts"
            ),
            "growthAreasAndChallenges" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 constructive areas needing mindfulness and mutual patience"
            ),
            "doshaAnalysis" to Schema.string(
                description = "Clear, reassuring analysis of Nadi, Bhakoot, and Gana Dosha status including any classical Parihara cancellations"
            ),
            "traditionalRemediesAndVrats" to Schema.array(
                items = Schema.string(),
                description = "3 practical, positive Vedic remedies (mantras, vrats, charity/daan, or daily harmony practices)"
            ),
            "recommendedVivahMuhuratGuidance" to Schema.string(
                description = "2 sentences on favorable Nakshatras, weekdays, or lunar months aligned with both charts for major milestones or Vivah"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = compatibilitySchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            systemInstruction = systemInstructionContent,
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            systemInstruction = systemInstructionContent,
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    /**
     * Generates a structured AI Kundli Matching & Horoscope Compatibility analysis using
     * streaming JSON output with automatic split-timeout failover.
     */
    suspend fun analyzeCompatibility(
        match: KundliMilanMatchResult,
        language: IndianLanguage,
        state: IndianState,
        customFocusQuestion: String = ""
    ): AiKundliCompatibilityReport {
        val prompt = buildPrompt(
            match = match,
            language = language,
            state = state,
            customFocusQuestion = customFocusQuestion
        )

        val (rawJson, usedModel) = runWithFallback { model, modelName ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val text = chunk.text
                if (!text.isNullOrEmpty()) {
                    buffer.append(text)
                }
            }
            buffer.toString() to modelName
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Gemini returned an empty compatibility response.")
        }

        return parseCompatibilityJson(
            rawJson = rawJson,
            modelUsed = usedModel,
            languageCode = language.code
        )
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel, String) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                block(primaryModel, PRIMARY_MODEL_NAME)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL_NAME", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!classifyTransientAiError(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL_NAME", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) {
            block(fallbackModel, FALLBACK_MODEL_NAME)
        }
    }

    companion object {
        private const val TAG = "KundliMatchingAiService"
        const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
        const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        fun buildPrompt(
            match: KundliMilanMatchResult,
            language: IndianLanguage,
            state: IndianState,
            customFocusQuestion: String = ""
        ): String {
            val kootaSummary = match.kootas.joinToString("\n") { k ->
                "- ${k.name}: ${k.earnedPoints}/${k.maxPoints} (${k.partner1Attribute} vs ${k.partner2Attribute} — ${k.statusLabel})"
            }
            val doshaSummary = match.doshaChecks.joinToString("\n") { d ->
                "- ${d.title}: ${d.severityLabel} (${d.detail})"
            }
            val focusNote = customFocusQuestion.trim().takeIf { it.isNotEmpty() }?.let {
                "\nSpecial User Question to address inside the summary/insights: $it"
            }.orEmpty()

            return """
                Analyze this Vedic Kundli Matching & Horoscope Compatibility profile and respond in ${language.englishName} (${language.nativeName}, script: ${language.scriptName}).
                Regional Tradition Context: ${state.displayName}, India.
                Relationship Purpose: ${match.relationType.label} (${match.relationType.subtitle}).

                Partner 1: ${match.partner1.displayName}
                - Moon Rashi: ${match.partner1.rashi.sanskritName} (${match.partner1.rashi.englishName}), Lord: ${match.partner1.rashiLord}
                - Janma Nakshatra: ${match.partner1.nakshatraName}, Pada ${match.partner1.nakshatraPada}
                - Attributes: Varna=${match.partner1.varna}, Vashya=${match.partner1.vashya}, Yoni=${match.partner1.yoni}, Gana=${match.partner1.gana}, Nadi=${match.partner1.nadi}
                - Chart Source: ${match.partner1.birthSummaryLabel}

                Partner 2: ${match.partner2.displayName}
                - Moon Rashi: ${match.partner2.rashi.sanskritName} (${match.partner2.rashi.englishName}), Lord: ${match.partner2.rashiLord}
                - Janma Nakshatra: ${match.partner2.nakshatraName}, Pada ${match.partner2.nakshatraPada}
                - Attributes: Varna=${match.partner2.varna}, Vashya=${match.partner2.vashya}, Yoni=${match.partner2.yoni}, Gana=${match.partner2.gana}, Nadi=${match.partner2.nadi}
                - Chart Source: ${match.partner2.birthSummaryLabel}

                Computed Ashtakoota Milan Total: ${match.formattedGunaScore()} Gunas (${match.percentage}% · ${match.verdict.label})
                Koota Breakdown:
                $kootaSummary

                Dosha & Parihara Status:
                $doshaSummary
                $focusNote
            """.trimIndent()
        }

        fun parseCompatibilityJson(
            rawJson: String,
            modelUsed: String,
            languageCode: String
        ): AiKundliCompatibilityReport {
            val json = JSONObject(rawJson)
            fun readStringList(key: String): List<String> {
                val arr = json.optJSONArray(key) ?: return emptyList()
                return buildList {
                    for (i in 0 until arr.length()) {
                        val item = arr.optString(i).trim()
                        if (item.isNotEmpty()) add(item)
                    }
                }
            }
            return AiKundliCompatibilityReport(
                overallVerdictHeadline = json.getString("overallVerdictHeadline").trim(),
                executiveSummary = json.getString("executiveSummary").trim(),
                emotionalChemistryScore = json.optInt("emotionalChemistryScore", 75).coerceIn(0, 100),
                emotionalInsight = json.getString("emotionalInsight").trim(),
                communicationScore = json.optInt("communicationScore", 75).coerceIn(0, 100),
                communicationInsight = json.getString("communicationInsight").trim(),
                longTermHarmonyScore = json.optInt("longTermHarmonyScore", 75).coerceIn(0, 100),
                longTermHarmonyInsight = json.getString("longTermHarmonyInsight").trim(),
                financialFamilyScore = json.optInt("financialFamilyScore", 75).coerceIn(0, 100),
                financialFamilyInsight = json.getString("financialFamilyInsight").trim(),
                keyStrengths = readStringList("keyStrengths"),
                growthAreasAndChallenges = readStringList("growthAreasAndChallenges"),
                doshaAnalysis = json.getString("doshaAnalysis").trim(),
                traditionalRemediesAndVrats = readStringList("traditionalRemediesAndVrats"),
                recommendedVivahMuhuratGuidance = json.getString("recommendedVivahMuhuratGuidance").trim(),
                modelUsed = modelUsed,
                languageCode = languageCode
            )
        }
    }
}
