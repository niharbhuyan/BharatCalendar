package com.example

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.panchang.CompatibilityRelationType
import com.example.data.panchang.DailySankalpResult
import com.example.data.panchang.DevotionalAartiEngine
import com.example.data.panchang.KundliInputMode
import com.example.data.panchang.KundliPartnerProfile
import com.example.data.panchang.PanchangAndKundliPdfExporter
import com.example.data.panchang.PanchangSuiteEngine
import com.example.data.panchang.PersonalizedDayScoreEngine
import com.example.data.panchang.VedicKundliCompatibilityEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartImprovementsTest {

    @Test
    fun devotionalAartiVersesProvideDistinctMultiScriptRegionalLyrics() {
        val supportedScripts = listOf("or", "bn", "gu", "ta", "te", "kn", "ml", "pa", "hi")
        DevotionalAartiEngine.TRACKS.forEach { track ->
            assertTrue("Track ${track.id} must have verses", track.verses.isNotEmpty())
            track.verses.forEach { verse ->
                val scripts = supportedScripts.map { code -> code to verse.scriptTextFor(code) }.toMap()
                scripts.forEach { (code, text) ->
                    assertTrue("Track ${track.id} script for $code must not be blank", text.isNotBlank())
                }
                assertNotEquals(
                    "Odia and Devanagari scripts should be distinct in ${track.id}",
                    scripts["or"],
                    scripts["hi"]
                )
                assertNotEquals(
                    "Tamil and Telugu scripts should be distinct in ${track.id}",
                    scripts["ta"],
                    scripts["te"]
                )
                assertEquals(
                    "Assamese should reuse Bengali script",
                    scripts["bn"],
                    verse.scriptTextFor("as")
                )
                assertEquals(
                    "English should fall back to Devanagari nativeScriptLine for primary line display",
                    verse.nativeScriptLine,
                    verse.scriptTextFor("en")
                )
            }
        }
    }

    @Test
    fun dailyPanchangPdfPlanContainsCorePanchangScoreChoghadiyaAndSankalp() {
        val lang = IndianLanguageRegistry.byCode("hi")
        val state = IndianState.MAHARASHTRA
        val panchang = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 10,
            day = 20,
            language = lang,
            state = state
        )
        val choghadiya = PanchangSuiteEngine.computeChoghadiyaTimeline(2026, 10, 20, 8 * 60)
        val score = PersonalizedDayScoreEngine.computeForDate(
            year = 2026,
            monthOneBased = 10,
            day = 20,
            userRashi = VedicRashi.MESHA,
            userNakshatraIndex = 2,
            language = lang,
            state = state
        )
        val sankalp = DailySankalpResult(
            dateIso = "2026-10-20",
            samvatLine = "Vikram Samvat 2083",
            masaPakshaTithiLine = "Ashwin Shukla Dashami",
            locationLine = "Mumbai, Maharashtra",
            sanskritSankalp = "Om Vishnu Vishnuh...",
            readableSummary = "Sacred morning Sankalp for Shubh Karya"
        )

        val plan = PanchangAndKundliPdfExporter.buildDailyPanchangPlan(
            panchang = panchang,
            choghadiyaSlots = choghadiya,
            personalScore = score,
            dailySankalp = sankalp,
            language = lang,
            state = state,
            almanacName = "Drik Panchang"
        )

        assertTrue(plan.fileName.endsWith(".pdf"))
        assertEquals(4, plan.sections.size)
        assertTrue(plan.sections[0].rows.any { it.contains("Tithi:") })
        assertTrue(plan.sections[1].rows.any { it.contains("Personal Day Score:") })
        assertTrue(plan.sections[2].rows.size >= 8)
        assertTrue(plan.sections[3].rows.contains("Om Vishnu Vishnuh..."))
    }

    @Test
    fun kundliCompatibilityPdfPlanContainsAshtakootaDashakootaAndAdvisorySections() {
        val lang = IndianLanguageRegistry.byCode("en")
        val p1 = KundliPartnerProfile(
            name = "Aarav",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.MESHA,
            selectedNakshatraIndex = 0,
            nakshatraPada = 1
        )
        val p2 = KundliPartnerProfile(
            name = "Ananya",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.VRISHABHA,
            selectedNakshatraIndex = 3,
            nakshatraPada = 2
        )

        val report = VedicKundliCompatibilityEngine.calculateComprehensiveMatch(
            partner1Profile = p1,
            partner2Profile = p2,
            relationType = CompatibilityRelationType.MARRIAGE,
            language = lang
        )
        val plan = PanchangAndKundliPdfExporter.buildKundliMatchPlan(
            report = report,
            relationType = CompatibilityRelationType.MARRIAGE,
            aiSummary = "Harmonious Mars-Venus temperament.",
            language = lang
        )

        assertTrue(plan.fileName.startsWith("Bharat_Kundli_Match_Aarav_Ananya"))
        assertTrue(plan.fileName.endsWith(".pdf"))
        assertEquals(5, plan.sections.size)
        assertEquals(8, plan.sections[2].rows.size)
        assertEquals(10, plan.sections[3].rows.size)
        assertTrue(plan.sections[4].rows.contains("Harmonious Mars-Venus temperament."))
    }
}
