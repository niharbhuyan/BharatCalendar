package com.example

import com.example.data.ai.AiKundliCompatibilityReport
import com.example.data.ai.KundliMatchingAiService
import com.example.data.holidays.IndianState
import com.example.data.panchang.CompatibilityRelationType
import com.example.data.panchang.KundliInputMode
import com.example.data.panchang.KundliPartnerProfile
import com.example.data.panchang.SavedKundliMatchRecord
import com.example.data.panchang.SavedKundliMatchSerializer
import com.example.data.panchang.VedicKundliCompatibilityEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KundaliMilanFeatureTest {

    @Test
    fun buildComprehensivePrompt_includesAllAstrologicalSections() {
        val language = IndianLanguageRegistry.byCode("hi")
        val preset = VedicKundliCompatibilityEngine.SAMPLE_COUPLE_PRESETS.first()
        val report = VedicKundliCompatibilityEngine.calculateComprehensiveMatch(
            partner1Profile = preset.partner1,
            partner2Profile = preset.partner2,
            relationType = CompatibilityRelationType.MARRIAGE,
            language = language
        )

        val prompt = KundliMatchingAiService.buildComprehensivePrompt(
            report = report,
            language = language,
            state = IndianState.RAJASTHAN,
            customFocusQuestion = "Vivah timing & Muhurat"
        )

        assertTrue("Prompt should include Ashtakoota total", prompt.contains("Computed Ashtakoota Milan Total"))
        assertTrue("Prompt should include 10-Porutham Dashakoota", prompt.contains("Dashakoota 10-Porutham"))
        assertTrue("Prompt should include Rajju & Vedha", prompt.contains("Rajju:") && prompt.contains("Vedha Dosha:"))
        assertTrue("Prompt should include Manglik analysis", prompt.contains("Manglik (Kuja) Dosha Analysis"))
        assertTrue("Prompt should include Panch-Tattva elements", prompt.contains("Panch-Tattva Elements"))
        assertTrue("Prompt should include Lagna placements", prompt.contains("Lagna (Ascendant) Placements"))
        assertTrue("Prompt should include Vimshottari Mahadasha", prompt.contains("Active Vimshottari Mahadasha Timing"))
        assertTrue("Prompt should include Planetary Synastry", prompt.contains("Planetary Synastry:"))
        assertTrue("Prompt should include custom focus question", prompt.contains("Vivah timing & Muhurat"))
        assertTrue("Prompt should request dashaTimingInsight", prompt.contains("dashaTimingInsight"))
    }

    @Test
    fun parseCompatibilityJson_parsesDashaTimingAndClampsScores() {
        val rawJson = """
            {
              "overallVerdictHeadline": "Shubh & Harmonious Lifelong Union",
              "executiveSummary": "Strong Graha Maitri and supportive Tara alignment create balanced understanding.",
              "emotionalChemistryScore": 140,
              "emotionalInsight": "Moon signs resonate warmly.",
              "communicationScore": -12,
              "communicationInsight": "Clear open dialogue resolves friction quickly.",
              "longTermHarmonyScore": 84,
              "longTermHarmonyInsight": "Durable mutual adaptability.",
              "financialFamilyScore": 79,
              "financialFamilyInsight": "Supportive family values and growth.",
              "keyStrengths": ["Shared values", "Warm emotional tone"],
              "growthAreasAndChallenges": ["Avoid rushing major decisions"],
              "doshaAnalysis": "Classical cancellations soften minor differences.",
              "traditionalRemediesAndVrats": ["Recite Vishnu Sahasranama together"],
              "recommendedVivahMuhuratGuidance": "Prefer Rohini or Mrigashira on Thursdays.",
              "dashaTimingInsight": "Active Guru and Shukra periods bless family stability."
            }
        """.trimIndent()

        val parsed = KundliMatchingAiService.parseCompatibilityJson(
            rawJson = rawJson,
            modelUsed = KundliMatchingAiService.PRIMARY_MODEL_NAME,
            languageCode = "en"
        )

        assertEquals("Shubh & Harmonious Lifelong Union", parsed.overallVerdictHeadline)
        assertEquals(100, parsed.emotionalChemistryScore)
        assertEquals(0, parsed.communicationScore)
        assertEquals(84, parsed.longTermHarmonyScore)
        assertEquals(79, parsed.financialFamilyScore)
        assertEquals(2, parsed.keyStrengths.size)
        assertEquals(1, parsed.growthAreasAndChallenges.size)
        assertEquals("Active Guru and Shukra periods bless family stability.", parsed.dashaTimingInsight)
    }

    @Test
    fun savedKundliMatchSerializer_roundTripsRecordWithCachedAiReport() {
        val partner1 = KundliPartnerProfile(
            name = "Ananya",
            inputMode = KundliInputMode.BIRTH_DETAILS,
            birthYear = 1996,
            birthMonth = 5,
            birthDay = 14,
            birthHour24 = 9,
            birthMinute = 30,
            birthPlace = "Jaipur",
            birthState = IndianState.RAJASTHAN,
            selectedRashi = VedicRashi.VRISHABHA,
            selectedNakshatraIndex = 3,
            nakshatraPada = 2
        )
        val partner2 = KundliPartnerProfile(
            name = "Aarav",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            birthYear = 1994,
            birthMonth = 8,
            birthDay = 19,
            birthHour24 = 11,
            birthMinute = 15,
            birthPlace = "Pune",
            birthState = IndianState.MAHARASHTRA,
            selectedRashi = VedicRashi.KANYA,
            selectedNakshatraIndex = 12,
            nakshatraPada = 3
        )
        val aiReport = AiKundliCompatibilityReport(
            overallVerdictHeadline = "Balanced & Prosperous Match",
            executiveSummary = "Both charts support steady household progress.",
            emotionalChemistryScore = 88,
            emotionalInsight = "Deep emotional security.",
            communicationScore = 82,
            communicationInsight = "Practical communication.",
            longTermHarmonyScore = 90,
            longTermHarmonyInsight = "Strong lifelong resilience.",
            financialFamilyScore = 85,
            financialFamilyInsight = "Steady prosperity.",
            keyStrengths = listOf("High Guna score", "No Rajju Dosha"),
            growthAreasAndChallenges = listOf("Practice patience during busy months"),
            doshaAnalysis = "No major Doshas remain uncancelled.",
            traditionalRemediesAndVrats = listOf("Light a diya on Fridays"),
            recommendedVivahMuhuratGuidance = "Choose Shukla Paksha Thursdays.",
            modelUsed = KundliMatchingAiService.PRIMARY_MODEL_NAME,
            languageCode = "en",
            generatedEpochMs = 1735000000000L,
            dashaTimingInsight = "Supportive Earth-element synergy."
        )
        val record = SavedKundliMatchRecord(
            id = "ananya_aarav_marriage",
            partner1 = partner1,
            partner2 = partner2,
            relationType = CompatibilityRelationType.MARRIAGE,
            earnedGunas = 28.5,
            maxGunas = 36.0,
            matchedPoruthams = 8,
            totalPoruthams = 10,
            compositeScorePercent = 84,
            verdictLabel = "Uttam Milan",
            cachedAiReport = aiReport,
            savedAtEpochMs = 1735000001000L
        )

        val encoded = SavedKundliMatchSerializer.toJsonArrayString(listOf(record))
        val decodedList = SavedKundliMatchSerializer.fromJsonArrayString(encoded)

        assertEquals(1, decodedList.size)
        val restored = decodedList.first()
        assertEquals(record.id, restored.id)
        assertEquals(partner1.name, restored.partner1.name)
        assertEquals(partner2.selectedRashi, restored.partner2.selectedRashi)
        assertEquals(28.5, restored.earnedGunas, 0.001)
        assertEquals("28.5 / 36", restored.formattedGunaScore())
        assertEquals(8, restored.matchedPoruthams)
        assertNotNull(restored.cachedAiReport)
        assertEquals("Supportive Earth-element synergy.", restored.cachedAiReport?.dashaTimingInsight)
        assertEquals(listOf("High Guna score", "No Rajju Dosha"), restored.cachedAiReport?.keyStrengths)
    }

    @Test
    fun savedKundliMatchSerializer_handlesCorruptOrEmptyInputGracefully() {
        assertTrue(SavedKundliMatchSerializer.fromJsonArrayString(null).isEmpty())
        assertTrue(SavedKundliMatchSerializer.fromJsonArrayString("").isEmpty())
        assertTrue(SavedKundliMatchSerializer.fromJsonArrayString("{not-valid-json").isEmpty())
    }
}
