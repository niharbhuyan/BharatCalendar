package com.example.data.ai

import java.util.UUID

/**
 * Core scholarly knowledge domains for the High-Thinking Cultural Q&A module.
 */
enum class CulturalQaDomain(
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val focusDirective: String
) {
    INDIAN_TRADITIONS(
        title = "Indian Traditions",
        shortLabel = "Traditions",
        subtitle = "Samskaras, Vratas, Pujas, temple customs & dharma",
        focusDirective = "Indian cultural traditions, Shodasha Samskaras, Vrat & Upavasa principles, Grihya rituals, temple etiquette, sacred symbolism (diya, kalasha, rangoli/alpana/kolam, tulsi), and living heritage across India"
    ),
    HINDU_MYTHOLOGY(
        title = "Hindu Mythology",
        shortLabel = "Mythology",
        subtitle = "Puranas, Ramayana, Mahabharata, deities & symbolism",
        focusDirective = "Hindu mythology, Itihasa (Ramayana and Mahabharata), Mahapuranas, Dashavatara, Devi Mahatmyam, Shiva/Vishnu/Shakti narratives, philosophical symbolism, and regional folklore retellings"
    ),
    PANCHANG_RULES(
        title = "Panchang Rules",
        shortLabel = "Panchang Rules",
        subtitle = "Tithi, Udaya rules, Amanta/Purnimanta, Muhurat & astronomy",
        focusDirective = "Vedic Panchang astronomy and Dharmashastra calendar rules — Udaya Tithi vs. Pradosha/Nishita/Madhyahna Vyapini rules, Amanta vs. Purnimanta lunar months, Adhika & Kshaya Masa, Tithi/Nakshatra/Yoga/Karana calculations, Panchaka, Bhadra, Choghadiya, Abhijit Muhurat, and Rahu Kaal"
    ),
    REGIONAL_FESTIVALS(
        title = "Regional Festivals",
        shortLabel = "Regional Festivals",
        subtitle = "State celebrations, Panjika traditions & comparative customs",
        focusDirective = "Regional Indian festivals across all 28 states and 8 Union Territories, local New Year systems (Ugadi, Gudi Padwa, Vishu, Puthandu, Pohela Boishakh, Pana Sankranti, Bohag Bihu, Navreh), harvest celebrations, temple utsavs, and why dates or rituals differ across regional Panjikas"
    )
}

/**
 * Structured multi-section answer extracted from a High-Thinking Cultural Q&A response.
 */
data class CulturalQaStructuredAnswer(
    val essence: String,
    val deepAnalysis: String,
    val regionalPerspective: String,
    val classicalRuleOrReference: String,
    val followUpQuestions: List<String> = emptyList(),
    val rawText: String
)

/**
 * Single conversational turn inside a multi-turn High-Thinking Cultural Q&A thread.
 */
data class HighThinkingQaTurn(
    val id: String = UUID.randomUUID().toString(),
    val domain: CulturalQaDomain,
    val question: String,
    val answer: CulturalQaStructuredAnswer,
    val stateName: String,
    val languageCode: String,
    val timestampMs: Long = System.currentTimeMillis()
)

/**
 * Pure-Kotlin parser and prompt builder for High-Thinking Cultural Q&A responses.
 * Tolerates minor markdown variations from streaming LLM output while extracting
 * structured scholarly sections and clickable follow-up questions.
 */
object CulturalQaParser {

    private val LEADING_BULLET_REGEX = Regex("^(?:[-*•]+|\\d+[.)])\\s*")
    private val ESSENCE_TAG = Regex("^\\**\\[ESSENCE]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)
    private val DEEP_ANALYSIS_TAG = Regex("^\\**\\[DEEP_ANALYSIS]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)
    private val REGIONAL_TAG = Regex("^\\**\\[REGIONAL_PERSPECTIVE]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)
    private val RULE_TAG = Regex("^\\**\\[SCRIPTURAL_OR_PANCHANG_RULE]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)
    private val FOLLOW_UP_TAG = Regex("^\\**\\[FOLLOW_UP]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)

    private enum class Section {
        NONE, ESSENCE, DEEP_ANALYSIS, REGIONAL, RULE, FOLLOW_UP
    }

    fun parse(rawText: String): CulturalQaStructuredAnswer {
        val essenceLines = mutableListOf<String>()
        val analysisLines = mutableListOf<String>()
        val regionalLines = mutableListOf<String>()
        val ruleLines = mutableListOf<String>()
        val followUps = mutableListOf<String>()
        val untaggedLines = mutableListOf<String>()

        var activeSection = Section.NONE

        rawText.lineSequence().forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                when (activeSection) {
                    Section.DEEP_ANALYSIS -> if (analysisLines.isNotEmpty() && analysisLines.last().isNotEmpty()) analysisLines.add("")
                    Section.REGIONAL -> if (regionalLines.isNotEmpty() && regionalLines.last().isNotEmpty()) regionalLines.add("")
                    else -> Unit
                }
                return@forEach
            }

            val unbulleted = LEADING_BULLET_REGEX.replaceFirst(trimmed, "").trim()

            when {
                ESSENCE_TAG.containsMatchIn(unbulleted) -> {
                    activeSection = Section.ESSENCE
                    val rest = cleanInline(ESSENCE_TAG.replaceFirst(unbulleted, ""))
                    if (rest.isNotEmpty()) essenceLines.add(rest)
                }

                DEEP_ANALYSIS_TAG.containsMatchIn(unbulleted) -> {
                    activeSection = Section.DEEP_ANALYSIS
                    val rest = cleanInline(DEEP_ANALYSIS_TAG.replaceFirst(unbulleted, ""))
                    if (rest.isNotEmpty()) analysisLines.add(rest)
                }

                REGIONAL_TAG.containsMatchIn(unbulleted) -> {
                    activeSection = Section.REGIONAL
                    val rest = cleanInline(REGIONAL_TAG.replaceFirst(unbulleted, ""))
                    if (rest.isNotEmpty()) regionalLines.add(rest)
                }

                RULE_TAG.containsMatchIn(unbulleted) -> {
                    activeSection = Section.RULE
                    val rest = cleanInline(RULE_TAG.replaceFirst(unbulleted, ""))
                    if (rest.isNotEmpty()) ruleLines.add(rest)
                }

                FOLLOW_UP_TAG.containsMatchIn(unbulleted) -> {
                    activeSection = Section.FOLLOW_UP
                    val rest = cleanInline(FOLLOW_UP_TAG.replaceFirst(unbulleted, ""))
                    extractFollowUpsFromLine(rest, followUps)
                }

                else -> {
                    when (activeSection) {
                        Section.ESSENCE -> essenceLines.add(cleanInline(trimmed))
                        Section.DEEP_ANALYSIS -> analysisLines.add(cleanBodyLine(trimmed))
                        Section.REGIONAL -> regionalLines.add(cleanBodyLine(trimmed))
                        Section.RULE -> ruleLines.add(cleanBodyLine(trimmed))
                        Section.FOLLOW_UP -> extractFollowUpsFromLine(cleanInline(unbulleted), followUps)
                        Section.NONE -> untaggedLines.add(cleanBodyLine(trimmed))
                    }
                }
            }
        }

        val cleanedRaw = rawText.trim()
        val essence = essenceLines.joinToString(" ").trim()
        val deepAnalysis = analysisLines.joinToString("\n").trim()
        val regional = regionalLines.joinToString("\n").trim()
        val rule = ruleLines.joinToString("\n").trim()

        // Graceful fallback when model outputs unstructured prose
        val resolvedEssence = if (essence.isNotEmpty()) {
            essence
        } else {
            untaggedLines.firstOrNull().orEmpty()
        }
        val resolvedAnalysis = when {
            deepAnalysis.isNotEmpty() -> deepAnalysis
            untaggedLines.size > 1 -> untaggedLines.drop(1).joinToString("\n").trim()
            essence.isEmpty() -> cleanedRaw
            else -> ""
        }

        return CulturalQaStructuredAnswer(
            essence = resolvedEssence,
            deepAnalysis = resolvedAnalysis,
            regionalPerspective = regional,
            classicalRuleOrReference = rule,
            followUpQuestions = followUps.distinct().take(3),
            rawText = cleanedRaw
        )
    }

    fun formatStreamingPreview(rawText: String): String {
        return rawText.lineSequence()
            .map { line ->
                val trimmed = line.trim()
                val unbulleted = LEADING_BULLET_REGEX.replaceFirst(trimmed, "").trim()
                when {
                    ESSENCE_TAG.containsMatchIn(unbulleted) ->
                        "Core Essence: " + cleanInline(ESSENCE_TAG.replaceFirst(unbulleted, ""))
                    DEEP_ANALYSIS_TAG.containsMatchIn(unbulleted) ->
                        "\nDeep Analysis:\n" + cleanInline(DEEP_ANALYSIS_TAG.replaceFirst(unbulleted, ""))
                    REGIONAL_TAG.containsMatchIn(unbulleted) ->
                        "\nRegional Perspective:\n" + cleanInline(REGIONAL_TAG.replaceFirst(unbulleted, ""))
                    RULE_TAG.containsMatchIn(unbulleted) ->
                        "\nClassical & Panchang Rule:\n" + cleanInline(RULE_TAG.replaceFirst(unbulleted, ""))
                    FOLLOW_UP_TAG.containsMatchIn(unbulleted) ->
                        "• " + cleanInline(FOLLOW_UP_TAG.replaceFirst(unbulleted, ""))
                    else -> cleanBodyLine(trimmed)
                }
            }
            .joinToString("\n")
            .trim()
    }

    fun buildContextualQuestions(
        domain: CulturalQaDomain,
        stateName: String,
        tithiName: String,
        nakshatraName: String
    ): List<String> = when (domain) {
        CulturalQaDomain.INDIAN_TRADITIONS -> listOf(
            "Why are the 16 Samskaras structured across life stages, and how are Namakaran and Griha Pravesh traditionally observed in $stateName?",
            "What is the spiritual and practical rationale behind Vrat fasting, Sankalpa, and Parana etiquette?",
            "Why do Indian homes light sesame/ghee diyas, hang mango-leaf torans, and draw kolam/rangoli/alpana before sunrise?"
        )

        CulturalQaDomain.HINDU_MYTHOLOGY -> listOf(
            "Explain the philosophical symbolism of the Samudra Manthan (churning of the cosmic ocean) and why Dhanvantari, Lakshmi, and Halahala emerge in sequence",
            "How do the Dashavatara narratives in the Puranas illustrate the evolution of dharma across Yugas?",
            "Compare the regional retellings of Durga/Navratri and Ramayana traditions celebrated in $stateName"
        )

        CulturalQaDomain.PANCHANG_RULES -> listOf(
            "When does a festival follow Udaya Tithi versus Pradosha Vyapini or Nishita Kaal rules (like Shivaratri, Diwali, and Janmashtami)?",
            "How do Amanta and Purnimanta lunar months differ, and how is an Adhika Masa (leap month) astronomically determined?",
            "Explain the Panchang rules governing today's $tithiName Tithi and $nakshatraName Nakshatra, plus how Bhadra and Panchaka affect Muhurat selection"
        )

        CulturalQaDomain.REGIONAL_FESTIVALS -> listOf(
            "Why do Ugadi, Gudi Padwa, Vishu, Puthandu, Pohela Boishakh, Pana Sankranti, and Bohag Bihu fall within weeks of each other yet follow different solar/lunar rules?",
            "Trace the historical origins, temple customs, and culinary traditions of iconic regional festivals in $stateName",
            "Why do Drik Siddhanta and traditional Surya Siddhanta regional Panjikas sometimes assign a festival to two consecutive days?"
        )
    }

    private fun extractFollowUpsFromLine(line: String, out: MutableList<String>) {
        if (line.isBlank()) return
        line.split("|")
            .map { cleanInline(LEADING_BULLET_REGEX.replaceFirst(it.trim(), "")) }
            .filter { it.length >= 8 }
            .forEach { out.add(it) }
    }

    private fun cleanInline(text: String): String = text
        .replace("**", "")
        .replace("__", "")
        .replace("`", "")
        .trim()

    private fun cleanBodyLine(text: String): String = text
        .replace("**", "")
        .replace("__", "")
        .replace("`", "")
        .trim()
}
