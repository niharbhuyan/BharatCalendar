package com.example.data.ai

/**
 * Scope presets for the real-time Google Search-grounded regional festival and Muhurta lookup.
 */
enum class FestivalLookupScope(
    val label: String,
    val subtitle: String,
    val promptDirective: String
) {
    UPCOMING_30_DAYS(
        label = "Upcoming 30 Days",
        subtitle = "Next regional holidays & key Muhurtas",
        promptDirective = "Fetch the most important upcoming regional and pan-India festivals, state public holidays, and key Puja/Abhijit Muhurtas occurring over the next 30 to 45 days from today."
    ),
    STATE_HOLIDAYS(
        label = "State Holidays",
        subtitle = "Official gazetted & cultural dates",
        promptDirective = "Fetch official upcoming state gazetted, restricted, harvest, and regional cultural holidays specific to the user's selected Indian State/UT."
    ),
    SHUBH_MUHURTAS(
        label = "Shubh Muhurtas",
        subtitle = "Vivah, Griha Pravesh, Puja & Parana",
        promptDirective = "Fetch accurate upcoming Shubh Muhurtas (Vivah, Griha Pravesh, Namakaran, Vehicle/Property purchase, Vrat Parana, and Puja Muhurtas) with exact IST start-end windows, Tithi, and Nakshatra."
    ),
    MULTI_FAITH(
        label = "All Religions",
        subtitle = "Hindu, Islamic, Sikh, Christian, Jain, Buddhist & Parsi",
        promptDirective = "Fetch upcoming verified festivals and sacred observances across all major Indian faiths — Hindu, Islamic, Sikh, Christian, Buddhist, Jain, and Parsi/Zoroastrian — with accurate dates and regional names."
    ),
    CUSTOM(
        label = "Custom Search",
        subtitle = "Any regional festival or Muhurta query",
        promptDirective = "Answer the user's specific Indian festival, regional holiday, or Muhurta lookup query with verified real-time dates, IST timings, and regional script names."
    )
}

data class GroundedUpcomingHoliday(
    val dateIso: String,
    val localizedName: String,
    val englishName: String,
    val religionLabel: String,
    val regionLabel: String,
    val muhuratOrTithi: String
)

data class GroundedUpcomingMuhurta(
    val dateIso: String,
    val title: String,
    val istWindow: String,
    val tithiNakshatra: String,
    val purpose: String
)

data class GroundedRegionalLookupResult(
    val queryTitle: String,
    val stateName: String,
    val languageCode: String,
    val scope: FestivalLookupScope,
    val summary: String,
    val upcomingHolidays: List<GroundedUpcomingHoliday>,
    val upcomingMuhurtas: List<GroundedUpcomingMuhurta>,
    val rawGroundedText: String,
    val sources: List<GroundingSource> = emptyList(),
    val searchQueries: List<String> = emptyList(),
    val fetchedEpochMs: Long = System.currentTimeMillis()
)

/**
 * Resilient parser for Google Search-grounded festival & Muhurta lookup responses.
 * Works with tagged plain-text streaming (`[SUMMARY]`, `[FESTIVAL]`, `[MUHURTA]`) so
 * `Tool.googleSearch()` stays fully compatible without JSON-mode + Search tool conflicts.
 */
object GroundedLookupParser {
    private val ISO_DATE_REGEX = Regex("\\b(20\\d{2}-(?:0[1-9]|1[0-2])-(?:0[1-9]|[12]\\d|3[01]))\\b")
    private val LEADING_BULLET_REGEX = Regex("^(?:[-*•]+|\\d+[.)])\\s*")
    private val FESTIVAL_TAG_REGEX = Regex("^\\**\\[FESTIVAL(?:_ITEM)?]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)
    private val MUHURTA_TAG_REGEX = Regex("^\\**\\[MUHURTA(?:_ITEM)?]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)
    private val SUMMARY_TAG_REGEX = Regex("^\\**\\[SUMMARY]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)

    fun parse(
        queryTitle: String,
        stateName: String,
        languageCode: String,
        scope: FestivalLookupScope,
        rawGroundedText: String,
        sources: List<GroundingSource>,
        searchQueries: List<String>,
        fetchedEpochMs: Long = System.currentTimeMillis()
    ): GroundedRegionalLookupResult {
        val holidays = mutableListOf<GroundedUpcomingHoliday>()
        val seenHolidays = LinkedHashSet<String>()
        val muhurtas = mutableListOf<GroundedUpcomingMuhurta>()
        val seenMuhurtas = LinkedHashSet<String>()
        val summaryLines = mutableListOf<String>()
        val fallbackProseLines = mutableListOf<String>()

        var inSummaryBlock = false

        rawGroundedText.lineSequence().forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                return@forEach
            }
            val unbulleted = LEADING_BULLET_REGEX.replaceFirst(trimmed, "").trim()

            when {
                FESTIVAL_TAG_REGEX.containsMatchIn(unbulleted) -> {
                    inSummaryBlock = false
                    val payload = FESTIVAL_TAG_REGEX.replaceFirst(unbulleted, "").trim()
                    val parsed = parseFestivalLine(payload, defaultRegion = stateName)
                    if (parsed != null) {
                        val dedupeKey = "${parsed.dateIso}_${parsed.englishName.lowercase()}"
                        if (seenHolidays.add(dedupeKey)) {
                            holidays.add(parsed)
                        }
                    }
                }

                MUHURTA_TAG_REGEX.containsMatchIn(unbulleted) -> {
                    inSummaryBlock = false
                    val payload = MUHURTA_TAG_REGEX.replaceFirst(unbulleted, "").trim()
                    val parsed = parseMuhurtaLine(payload)
                    if (parsed != null) {
                        val dedupeKey = "${parsed.dateIso}_${parsed.title.lowercase()}_${parsed.istWindow.lowercase()}"
                        if (seenMuhurtas.add(dedupeKey)) {
                            muhurtas.add(parsed)
                        }
                    }
                }

                SUMMARY_TAG_REGEX.containsMatchIn(unbulleted) -> {
                    inSummaryBlock = true
                    val payload = cleanMarkdown(SUMMARY_TAG_REGEX.replaceFirst(unbulleted, "").trim())
                    if (payload.isNotEmpty()) {
                        summaryLines.add(payload)
                    }
                }

                else -> {
                    val cleaned = cleanMarkdown(trimmed)
                    if (inSummaryBlock && cleaned.isNotEmpty()) {
                        summaryLines.add(cleaned)
                    } else if (cleaned.isNotEmpty()) {
                        fallbackProseLines.add(cleaned)
                    }
                }
            }
        }

        val resolvedSummary = when {
            summaryLines.isNotEmpty() -> summaryLines.joinToString("\n")
            fallbackProseLines.isNotEmpty() -> fallbackProseLines.take(4).joinToString("\n")
            else -> formatStreamingPreview(rawGroundedText)
        }

        return GroundedRegionalLookupResult(
            queryTitle = queryTitle,
            stateName = stateName,
            languageCode = languageCode,
            scope = scope,
            summary = resolvedSummary.trim(),
            upcomingHolidays = holidays.sortedBy { it.dateIso },
            upcomingMuhurtas = muhurtas.sortedBy { it.dateIso },
            rawGroundedText = rawGroundedText.trim(),
            sources = BharatAiService.mergeGroundingSources(emptyList(), sources),
            searchQueries = searchQueries.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            fetchedEpochMs = fetchedEpochMs
        )
    }

    fun formatStreamingPreview(rawText: String): String {
        return rawText.lineSequence()
            .map { line ->
                val trimmed = line.trim()
                val unbulleted = LEADING_BULLET_REGEX.replaceFirst(trimmed, "").trim()
                when {
                    SUMMARY_TAG_REGEX.containsMatchIn(unbulleted) ->
                        "Overview: " + cleanMarkdown(SUMMARY_TAG_REGEX.replaceFirst(unbulleted, ""))
                    FESTIVAL_TAG_REGEX.containsMatchIn(unbulleted) ->
                        "Festival · " + cleanMarkdown(FESTIVAL_TAG_REGEX.replaceFirst(unbulleted, ""))
                    MUHURTA_TAG_REGEX.containsMatchIn(unbulleted) ->
                        "Muhurta · " + cleanMarkdown(MUHURTA_TAG_REGEX.replaceFirst(unbulleted, ""))
                    else -> cleanMarkdown(trimmed)
                }
            }
            .filter { it.isNotBlank() }
            .joinToString("\n")
    }

    private fun parseFestivalLine(payload: String, defaultRegion: String): GroundedUpcomingHoliday? {
        val parts = payload.split("|").map { cleanMarkdown(it) }
        if (parts.size < 2) return null
        val dateIso = ISO_DATE_REGEX.find(parts[0])?.groupValues?.getOrNull(1) ?: return null
        val firstTitle = parts.getOrNull(1).orEmpty()
        val secondTitle = parts.getOrNull(2).orEmpty()
        val localizedName = firstTitle.ifBlank { secondTitle }
        val englishName = secondTitle.ifBlank { firstTitle }
        if (localizedName.isBlank()) return null

        val religionLabel = parts.getOrNull(3)?.takeIf { it.isNotBlank() } ?: "Regional / Cultural"
        val regionLabel = parts.getOrNull(4)?.takeIf { it.isNotBlank() } ?: defaultRegion
        val muhuratOrTithi = if (parts.size > 5) {
            parts.drop(5).filter { it.isNotBlank() }.joinToString(" · ")
        } else {
            ""
        }

        return GroundedUpcomingHoliday(
            dateIso = dateIso,
            localizedName = localizedName,
            englishName = englishName,
            religionLabel = religionLabel,
            regionLabel = regionLabel,
            muhuratOrTithi = muhuratOrTithi
        )
    }

    private fun parseMuhurtaLine(payload: String): GroundedUpcomingMuhurta? {
        val parts = payload.split("|").map { cleanMarkdown(it) }
        if (parts.size < 2) return null
        val dateIso = ISO_DATE_REGEX.find(parts[0])?.groupValues?.getOrNull(1) ?: return null
        val title = parts.getOrNull(1).orEmpty()
        if (title.isBlank()) return null

        val istWindow = parts.getOrNull(2)?.takeIf { it.isNotBlank() } ?: "Refer to local sunrise IST"
        val tithiNakshatra = parts.getOrNull(3).orEmpty()
        val purpose = if (parts.size > 4) {
            parts.drop(4).filter { it.isNotBlank() }.joinToString(" · ")
        } else {
            ""
        }

        return GroundedUpcomingMuhurta(
            dateIso = dateIso,
            title = title,
            istWindow = istWindow,
            tithiNakshatra = tithiNakshatra,
            purpose = purpose
        )
    }

    private fun cleanMarkdown(input: String): String {
        return input
            .replace("**", "")
            .replace("__", "")
            .replace("`", "")
            .trim()
    }
}
