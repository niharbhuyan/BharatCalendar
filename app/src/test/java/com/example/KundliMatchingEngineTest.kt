package com.example

import com.example.data.ai.KundliMatchingAiService
import com.example.data.holidays.IndianState
import com.example.data.panchang.CompatibilityRelationType
import com.example.data.panchang.KundliInputMode
import com.example.data.panchang.KundliMatchVerdict
import com.example.data.panchang.KundliMatchingEngine
import com.example.data.panchang.KundliPartnerProfile
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KundliMatchingEngineTest {

    private val english = IndianLanguageRegistry.byCode("en")
    private val hindi = IndianLanguageRegistry.byCode("hi")

    @Test
    fun resolveChartFromBirthDetailsProducesValidMoonRashiAndNakshatra() {
        val profile = KundliPartnerProfile(
            name = "Aarav",
            inputMode = KundliInputMode.BIRTH_DETAILS,
            birthYear = 1996,
            birthMonth = 5,
            birthDay = 14,
            birthHour24 = 9,
            birthMinute = 30,
            birthPlace = "New Delhi",
            birthState = IndianState.DELHI
        )

        val resolved = KundliMatchingEngine.resolveChart(profile, english)
        assertEquals("Aarav", resolved.displayName)
        assertTrue(resolved.derivedFromBirthChart)
        assertTrue(resolved.nakshatraIndex in 0..26)
        assertTrue(resolved.nakshatraPada in 1..4)
        assertTrue(resolved.nakshatraName.isNotBlank())
        assertTrue(resolved.nadi in setOf("Adi (Vata)", "Madhya (Pitta)", "Antya (Kapha)"))
        assertTrue(resolved.gana in setOf("Deva (Divine)", "Manushya (Human)", "Rakshasa (Fierce)"))
        assertTrue(resolved.birthSummaryLabel.contains("1996-05-14"))
    }

    @Test
    fun ashtakootaMatchComputesAllEightKootasAndAccurateTotal() {
        val p1 = KundliPartnerProfile(
            name = "Partner 1",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.MESHA,
            selectedNakshatraIndex = 0, // Ashwini (Adi Nadi, Deva Gana)
            nakshatraPada = 1
        )
        val p2 = KundliPartnerProfile(
            name = "Partner 2",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.SIMHA,
            selectedNakshatraIndex = 10, // Purva Phalguni (Madhya Nadi, Manushya Gana)
            nakshatraPada = 2
        )

        val result = KundliMatchingEngine.calculateAshtakootaMatch(
            partner1Profile = p1,
            partner2Profile = p2,
            relationType = CompatibilityRelationType.MARRIAGE,
            language = english
        )

        assertEquals(8, result.kootas.size)
        assertEquals(36.0, result.totalMaxPoints, 0.001)
        val sumOfKootas = result.kootas.sumOf { it.earnedPoints }
        assertEquals(sumOfKootas, result.totalEarnedPoints, 0.001)
        assertTrue(result.totalEarnedPoints in 0.0..36.0)
        assertTrue(result.percentage in 0..100)
        assertEquals(3, result.doshaChecks.size)

        // Different Nadi (Adi vs Madhya) must award full 8/8 points and no Nadi Dosha
        val nadiKoota = result.kootas.first { it.id == "nadi" }
        assertEquals(8.0, nadiKoota.earnedPoints, 0.001)
        val nadiDosha = result.doshaChecks.first { it.id == "nadi_dosha" }
        assertFalse(nadiDosha.isPresent)
    }

    @Test
    fun sameNadiTriggersNadiDoshaWithZeroPoints() {
        // Ashwini (0) and Ardra (5) are both Adi Nadi (different Rashis Mesha vs Mithuna)
        val p1 = KundliPartnerProfile(
            name = "A",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.MESHA,
            selectedNakshatraIndex = 0
        )
        val p2 = KundliPartnerProfile(
            name = "B",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.MITHUNA,
            selectedNakshatraIndex = 5
        )

        val result = KundliMatchingEngine.calculateAshtakootaMatch(
            partner1Profile = p1,
            partner2Profile = p2,
            relationType = CompatibilityRelationType.MARRIAGE,
            language = english
        )

        val nadiKoota = result.kootas.first { it.id == "nadi" }
        assertEquals(0.0, nadiKoota.earnedPoints, 0.001)
        val nadiDosha = result.doshaChecks.first { it.id == "nadi_dosha" }
        assertTrue(nadiDosha.isPresent)
    }

    @Test
    fun identicalAuspiciousChartPairScoresHighAndBuildsLocalizedGeminiPrompt() {
        // Mesha/Ashwini (Adi, Deva) with Dhanu/Mula? Let's use Vrishabha/Rohini (Antya, Manushya) & Kanya/Hasta (Adi, Deva)
        val p1 = KundliPartnerProfile(
            name = "Rohan",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.VRISHABHA,
            selectedNakshatraIndex = 3 // Rohini (Antya Nadi)
        )
        val p2 = KundliPartnerProfile(
            name = "Meera",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.KANYA,
            selectedNakshatraIndex = 12 // Hasta (Adi Nadi)
        )

        val result = KundliMatchingEngine.calculateAshtakootaMatch(
            partner1Profile = p1,
            partner2Profile = p2,
            relationType = CompatibilityRelationType.MARRIAGE,
            language = hindi
        )

        assertTrue(result.totalEarnedPoints >= 24.0)
        assertTrue(result.verdict == KundliMatchVerdict.UTTAM || result.verdict == KundliMatchVerdict.SHUBH)

        val prompt = KundliMatchingAiService.buildPrompt(
            match = result,
            language = hindi,
            state = IndianState.MAHARASHTRA,
            customFocusQuestion = "Family harmony and Vivah months"
        )
        assertTrue(prompt.contains("Rohan"))
        assertTrue(prompt.contains("Meera"))
        assertTrue(prompt.contains("Vrishabha"))
        assertTrue(prompt.contains("Kanya"))
        assertTrue(prompt.contains(hindi.nativeName))
        assertTrue(prompt.contains("Family harmony and Vivah months"))
        assertTrue(prompt.contains("/ 36"))
    }
}
