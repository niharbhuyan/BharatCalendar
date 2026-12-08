package com.example

import com.example.data.ai.CulturalQaDomain
import com.example.data.ai.CulturalQaParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HighThinkingCulturalQaTest {

    @Test
    fun allFourScholarlyDomainsProvideContextualStarterQuestions() {
        assertEquals(
            setOf(
                CulturalQaDomain.INDIAN_TRADITIONS,
                CulturalQaDomain.HINDU_MYTHOLOGY,
                CulturalQaDomain.PANCHANG_RULES,
                CulturalQaDomain.REGIONAL_FESTIVALS
            ),
            CulturalQaDomain.entries.toSet()
        )

        CulturalQaDomain.entries.forEach { domain ->
            assertTrue("Domain title blank for $domain", domain.title.isNotBlank())
            assertTrue("Domain focus blank for $domain", domain.focusDirective.isNotBlank())

            val prompts = CulturalQaParser.buildContextualQuestions(
                domain = domain,
                stateName = "Odisha",
                tithiName = "Shukla Ekadashi",
                nakshatraName = "Rohini"
            )
            assertEquals("Expected 3 contextual prompts for $domain", 3, prompts.size)
            assertTrue("All prompts must be non-blank for $domain", prompts.all { it.isNotBlank() })
        }

        val panchangPrompts = CulturalQaParser.buildContextualQuestions(
            domain = CulturalQaDomain.PANCHANG_RULES,
            stateName = "Maharashtra",
            tithiName = "Krishna Chaturdashi",
            nakshatraName = "Swati"
        )
        assertTrue(
            "Panchang prompts should reference active Tithi & Nakshatra",
            panchangPrompts.any { it.contains("Krishna Chaturdashi") && it.contains("Swati") }
        )
    }

    @Test
    fun parserExtractsStructuredScholarlySectionsAndFollowUpQuestions() {
        val raw = """
            **[ESSENCE]**: Maha Shivaratri is governed by Nishita Kaal Vyapini Chaturdashi rather than Udaya Tithi, because midnight is the sacred hour of Shiva's Lingodbhava manifestation.
            [DEEP_ANALYSIS]
            - In Dharmashastra calendar determination, daytime festivals generally follow Udaya Tithi (sunrise), whereas nocturnal observances require the Tithi to prevail during Nishita Kaal (midnight muhurat).
            - If Chaturdashi spans Nishita Kaal on only one of two consecutive nights, that night is chosen universally across India.
            [REGIONAL_PERSPECTIVE]
            Both North Indian Purnimanta calendars (Phalguna Krishna Chaturdashi) and South/West Indian Amanta calendars (Magha Krishna Chaturdashi) observe the exact same astronomical night.
            [SCRIPTURAL_OR_PANCHANG_RULE]
            Nirnaya Sindhu & Dharma Sindhu: Nishita Kaal Vyapini Chaturdashi overrides sunrise Tithi; Linga Purana recounts the Lingodbhava narrative.
            [FOLLOW_UP] How do Amanta and Purnimanta month names differ for Diwali? | What are the four Prahara Puja timings on Shivaratri? | Why does Ekadashi follow Smarta vs Vaishnava Arunodaya rules? | Extra fourth question ignored
        """.trimIndent()

        val parsed = CulturalQaParser.parse(raw)

        assertTrue(parsed.essence.contains("Nishita Kaal Vyapini Chaturdashi"))
        assertFalse(parsed.essence.contains("**"))
        assertTrue(parsed.deepAnalysis.contains("Udaya Tithi"))
        assertTrue(parsed.deepAnalysis.contains("Dharmashastra"))
        assertTrue(parsed.regionalPerspective.contains("Amanta"))
        assertTrue(parsed.classicalRuleOrReference.contains("Nirnaya Sindhu"))
        assertEquals(3, parsed.followUpQuestions.size)
        assertEquals("How do Amanta and Purnimanta month names differ for Diwali?", parsed.followUpQuestions[0])

        val preview = CulturalQaParser.formatStreamingPreview(raw)
        assertFalse("Streaming preview should strip [ESSENCE] tag", preview.contains("[ESSENCE]"))
        assertFalse("Streaming preview should strip [DEEP_ANALYSIS] tag", preview.contains("[DEEP_ANALYSIS]"))
        assertTrue(preview.contains("Core Essence:"))
        assertTrue(preview.contains("Deep Analysis:"))
    }

    @Test
    fun parserGracefullyHandlesUnstructuredProseResponse() {
        val plain = """
            Samudra Manthan symbolizes the churning of the human mind to attain spiritual clarity.
            Devas and Asuras use Mount Mandara and Vasuki to churn the cosmic ocean, producing both Halahala poison and Amrita nectar.
        """.trimIndent()

        val parsed = CulturalQaParser.parse(plain)

        assertTrue(parsed.essence.contains("Samudra Manthan"))
        assertTrue(parsed.deepAnalysis.contains("Mount Mandara"))
        assertTrue(parsed.followUpQuestions.isEmpty())
    }
}
