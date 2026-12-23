package com.example.data.panchang

import com.example.data.ai.AiKundliCompatibilityReport
import com.example.data.holidays.IndianState
import org.json.JSONArray
import org.json.JSONObject

data class SavedKundliMatchRecord(
    val id: String,
    val partner1: KundliPartnerProfile,
    val partner2: KundliPartnerProfile,
    val relationType: CompatibilityRelationType,
    val earnedGunas: Double,
    val maxGunas: Double = 36.0,
    val matchedPoruthams: Int,
    val totalPoruthams: Int = 10,
    val compositeScorePercent: Int,
    val verdictLabel: String,
    val cachedAiReport: AiKundliCompatibilityReport? = null,
    val savedAtEpochMs: Long = System.currentTimeMillis()
) {
    fun formattedGunaScore(): String {
        val earned = if (earnedGunas % 1.0 == 0.0) {
            earnedGunas.toInt().toString()
        } else {
            "%.1f".format(earnedGunas)
        }
        return "$earned / ${maxGunas.toInt()}"
    }

    fun pairTitle(): String = "${partner1.name.ifBlank { "Partner 1" }} × ${partner2.name.ifBlank { "Partner 2" }}"
}

/**
 * Pure-Kotlin JSON serializer for persisting [SavedKundliMatchRecord] entries offline
 * (including any cached Gemini AI compatibility report) without Android Context dependencies.
 */
object SavedKundliMatchSerializer {

    private const val MAX_SAVED_MATCHES = 20

    fun toJsonArrayString(records: List<SavedKundliMatchRecord>): String {
        val array = JSONArray()
        records.take(MAX_SAVED_MATCHES).forEach { record ->
            array.put(encodeRecord(record))
        }
        return array.toString()
    }

    fun fromJsonArrayString(rawJson: String?): List<SavedKundliMatchRecord> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(rawJson)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val decoded = decodeRecord(obj)
                    if (decoded != null) add(decoded)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeRecord(record: SavedKundliMatchRecord): JSONObject = JSONObject().apply {
        put("id", record.id)
        put("partner1", encodePartner(record.partner1))
        put("partner2", encodePartner(record.partner2))
        put("relationType", record.relationType.name)
        put("earnedGunas", record.earnedGunas)
        put("maxGunas", record.maxGunas)
        put("matchedPoruthams", record.matchedPoruthams)
        put("totalPoruthams", record.totalPoruthams)
        put("compositeScorePercent", record.compositeScorePercent)
        put("verdictLabel", record.verdictLabel)
        put("savedAtEpochMs", record.savedAtEpochMs)
        record.cachedAiReport?.let { ai ->
            put("cachedAiReport", encodeAiReport(ai))
        }
    }

    private fun decodeRecord(obj: JSONObject): SavedKundliMatchRecord? {
        val id = obj.optString("id", "").trim()
        val p1Obj = obj.optJSONObject("partner1") ?: return null
        val p2Obj = obj.optJSONObject("partner2") ?: return null
        if (id.isEmpty()) return null

        val relation = runCatching {
            CompatibilityRelationType.valueOf(obj.optString("relationType", CompatibilityRelationType.MARRIAGE.name))
        }.getOrDefault(CompatibilityRelationType.MARRIAGE)

        val aiReport = obj.optJSONObject("cachedAiReport")?.let { decodeAiReport(it) }

        return SavedKundliMatchRecord(
            id = id,
            partner1 = decodePartner(p1Obj),
            partner2 = decodePartner(p2Obj),
            relationType = relation,
            earnedGunas = obj.optDouble("earnedGunas", 0.0).coerceIn(0.0, 36.0),
            maxGunas = obj.optDouble("maxGunas", 36.0).coerceAtLeast(1.0),
            matchedPoruthams = obj.optInt("matchedPoruthams", 0).coerceIn(0, 10),
            totalPoruthams = obj.optInt("totalPoruthams", 10).coerceAtLeast(1),
            compositeScorePercent = obj.optInt("compositeScorePercent", 0).coerceIn(0, 100),
            verdictLabel = obj.optString("verdictLabel", ""),
            cachedAiReport = aiReport,
            savedAtEpochMs = obj.optLong("savedAtEpochMs", 0L)
        )
    }

    private fun encodePartner(profile: KundliPartnerProfile): JSONObject = JSONObject().apply {
        put("name", profile.name)
        put("inputMode", profile.inputMode.name)
        put("birthYear", profile.birthYear)
        put("birthMonth", profile.birthMonth)
        put("birthDay", profile.birthDay)
        put("birthHour24", profile.birthHour24)
        put("birthMinute", profile.birthMinute)
        put("birthPlace", profile.birthPlace)
        put("birthStateCode", profile.birthState.code)
        put("selectedRashi", profile.selectedRashi.name)
        put("selectedNakshatraIndex", profile.selectedNakshatraIndex)
        put("nakshatraPada", profile.nakshatraPada)
    }

    private fun decodePartner(obj: JSONObject): KundliPartnerProfile {
        val mode = runCatching {
            KundliInputMode.valueOf(obj.optString("inputMode", KundliInputMode.BIRTH_DETAILS.name))
        }.getOrDefault(KundliInputMode.BIRTH_DETAILS)

        val state = IndianState.fromCode(obj.optString("birthStateCode", IndianState.DELHI.code))
        val rashi = runCatching {
            VedicRashi.valueOf(obj.optString("selectedRashi", VedicRashi.MESHA.name))
        }.getOrDefault(VedicRashi.MESHA)

        return KundliPartnerProfile(
            name = obj.optString("name", "Partner"),
            inputMode = mode,
            birthYear = obj.optInt("birthYear", 1996).coerceIn(1930, 2030),
            birthMonth = obj.optInt("birthMonth", 5).coerceIn(1, 12),
            birthDay = obj.optInt("birthDay", 14).coerceIn(1, 31),
            birthHour24 = obj.optInt("birthHour24", 9).coerceIn(0, 23),
            birthMinute = obj.optInt("birthMinute", 30).coerceIn(0, 59),
            birthPlace = obj.optString("birthPlace", state.displayName),
            birthState = state,
            selectedRashi = rashi,
            selectedNakshatraIndex = obj.optInt("selectedNakshatraIndex", 0).coerceIn(0, 26),
            nakshatraPada = obj.optInt("nakshatraPada", 1).coerceIn(1, 4)
        )
    }

    private fun encodeAiReport(report: AiKundliCompatibilityReport): JSONObject = JSONObject().apply {
        put("overallVerdictHeadline", report.overallVerdictHeadline)
        put("executiveSummary", report.executiveSummary)
        put("emotionalChemistryScore", report.emotionalChemistryScore)
        put("emotionalInsight", report.emotionalInsight)
        put("communicationScore", report.communicationScore)
        put("communicationInsight", report.communicationInsight)
        put("longTermHarmonyScore", report.longTermHarmonyScore)
        put("longTermHarmonyInsight", report.longTermHarmonyInsight)
        put("financialFamilyScore", report.financialFamilyScore)
        put("financialFamilyInsight", report.financialFamilyInsight)
        put("keyStrengths", JSONArray(report.keyStrengths))
        put("growthAreasAndChallenges", JSONArray(report.growthAreasAndChallenges))
        put("doshaAnalysis", report.doshaAnalysis)
        put("dashaTimingInsight", report.dashaTimingInsight)
        put("traditionalRemediesAndVrats", JSONArray(report.traditionalRemediesAndVrats))
        put("recommendedVivahMuhuratGuidance", report.recommendedVivahMuhuratGuidance)
        put("modelUsed", report.modelUsed)
        put("languageCode", report.languageCode)
        put("generatedEpochMs", report.generatedEpochMs)
    }

    private fun decodeAiReport(obj: JSONObject): AiKundliCompatibilityReport? = runCatching {
        fun readList(key: String): List<String> {
            val arr = obj.optJSONArray(key) ?: return emptyList()
            return buildList {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i).trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        }
        val headline = obj.optString("overallVerdictHeadline", "").trim()
        val summary = obj.optString("executiveSummary", "").trim()
        if (headline.isEmpty() && summary.isEmpty()) return null

        AiKundliCompatibilityReport(
            overallVerdictHeadline = headline,
            executiveSummary = summary,
            emotionalChemistryScore = obj.optInt("emotionalChemistryScore", 75).coerceIn(0, 100),
            emotionalInsight = obj.optString("emotionalInsight", "").trim(),
            communicationScore = obj.optInt("communicationScore", 75).coerceIn(0, 100),
            communicationInsight = obj.optString("communicationInsight", "").trim(),
            longTermHarmonyScore = obj.optInt("longTermHarmonyScore", 75).coerceIn(0, 100),
            longTermHarmonyInsight = obj.optString("longTermHarmonyInsight", "").trim(),
            financialFamilyScore = obj.optInt("financialFamilyScore", 75).coerceIn(0, 100),
            financialFamilyInsight = obj.optString("financialFamilyInsight", "").trim(),
            keyStrengths = readList("keyStrengths"),
            growthAreasAndChallenges = readList("growthAreasAndChallenges"),
            doshaAnalysis = obj.optString("doshaAnalysis", "").trim(),
            traditionalRemediesAndVrats = readList("traditionalRemediesAndVrats"),
            recommendedVivahMuhuratGuidance = obj.optString("recommendedVivahMuhuratGuidance", "").trim(),
            modelUsed = obj.optString("modelUsed", ""),
            languageCode = obj.optString("languageCode", "en"),
            generatedEpochMs = obj.optLong("generatedEpochMs", 0L),
            dashaTimingInsight = obj.optString("dashaTimingInsight", "").trim()
        )
    }.getOrNull()
}
