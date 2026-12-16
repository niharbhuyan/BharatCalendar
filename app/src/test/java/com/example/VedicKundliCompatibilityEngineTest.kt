package com.example

import com.example.data.holidays.IndianState
import com.example.data.panchang.CompatibilityRelationType
import com.example.data.panchang.KundliInputMode
import com.example.data.panchang.KundliPartnerProfile
import com.example.data.panchang.ManglikSeverity
import com.example.data.panchang.VedicKundliCompatibilityEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VedicKundliCompatibilityEngineTest {

    @Test
    fun comprehensiveMatch_withBirthDetails_computesAshtakootaDashakootaManglikAndDasha() {
        val preset = VedicKundliCompatibilityEngine.SAMPLE_COUPLE_PRESETS.first()
        val report = VedicKundliCompatibilityEngine.calculateComprehensiveMatch(
            partner1Profile = preset.partner1,
            partner2Profile = preset.partner2,
            relationType = CompatibilityRelationType.MARRIAGE,
            language = IndianLanguageRegistry.byCode("en"),
            referenceYear = 2026
        )

        assertEquals(8, report.ashtakoota.kootas.size)
        assertEquals(36.0, report.ashtakoota.totalMaxPoints, 0.001)
        assertTrue(report.ashtakoota.totalEarnedPoints in 0.0..36.0)

        assertEquals(10, report.dashakoota.factors.size)
        assertEquals(10, report.dashakoota.totalCount)
        assertTrue(report.dashakoota.matchedCount in 0..10)

        assertNotNull(report.partner1BirthChart)
        assertNotNull(report.partner2BirthChart)
        assertEquals(9, report.partner1BirthChart!!.planets.size)
        assertEquals(9, report.partner2BirthChart!!.planets.size)

        assertTrue(report.manglikReport.partner1.hasBirthChart)
        assertTrue(report.manglikReport.partner2.hasBirthChart)
        assertNotNull(report.manglikReport.partner1.marsHouseFromLagna)
        assertNotNull(report.manglikReport.partner2.marsHouseFromMoon)

        assertNotNull(report.partner1Dasha)
        assertNotNull(report.partner2Dasha)
        assertEquals(5, report.dimensions.size)
        assertTrue(report.compositeScorePercent in 5..99)
        assertTrue(report.classicalRemedies.isNotEmpty())
    }

    @Test
    fun dashakoota_detectsClassicalVedhaAndRajjuDoshaAccurately() {
        // Ashwini (index 0, Pada Rajju) & Jyeshtha (index 17, Pada Rajju) -> both Vedha pair AND same Pada Rajju
        val p1 = KundliPartnerProfile(
            name = "Partner A",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.MESHA,
            selectedNakshatraIndex = 0,
            nakshatraPada = 1
        )
        val p2 = KundliPartnerProfile(
            name = "Partner B",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.VRISHCHIKA,
            selectedNakshatraIndex = 17,
            nakshatraPada = 2
        )

        val report = VedicKundliCompatibilityEngine.calculateComprehensiveMatch(
            partner1Profile = p1,
            partner2Profile = p2,
            relationType = CompatibilityRelationType.MARRIAGE
        )

        assertTrue("Ashwini & Jyeshtha must trigger classical Vedha Dosha", report.dashakoota.hasVedhaDosha)
        assertTrue("Ashwini & Jyeshtha share Pada Rajju", report.dashakoota.hasRajjuDosha)
        assertNull(report.partner1BirthChart)
        assertEquals(ManglikSeverity.UNAVAILABLE, report.manglikReport.partner1.severity)
    }

    @Test
    fun dashakoota_distinctRajjuAndNonVedhaIsClear() {
        // Rohini (index 3, Kantha Rajju) & Pushya (index 7, Kati Rajju) -> distinct Rajju & non-Vedha
        val p1 = KundliPartnerProfile(
            name = "Meera",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.VRISHABHA,
            selectedNakshatraIndex = 3,
            nakshatraPada = 2
        )
        val p2 = KundliPartnerProfile(
            name = "Rohan",
            inputMode = KundliInputMode.RASHI_NAKSHATRA,
            selectedRashi = VedicRashi.KARKA,
            selectedNakshatraIndex = 7,
            nakshatraPada = 1
        )

        val report = VedicKundliCompatibilityEngine.calculateComprehensiveMatch(
            partner1Profile = p1,
            partner2Profile = p2,
            relationType = CompatibilityRelationType.LOVE
        )

        assertFalse(report.dashakoota.hasRajjuDosha)
        assertFalse(report.dashakoota.hasVedhaDosha)
        assertTrue(report.ashtakoota.totalEarnedPoints >= 20.0)
    }

    @Test
    fun resolveCityPreset_matchesKnownCitiesAndFallsBackToStateCoordinates() {
        val mumbaiProfile = KundliPartnerProfile(
            name = "Test",
            birthPlace = "Mumbai",
            birthState = IndianState.MAHARASHTRA
        )
        val mumbaiCity = VedicKundliCompatibilityEngine.resolveCityPreset(mumbaiProfile)
        assertEquals("Mumbai", mumbaiCity.name)

        val customCityProfile = KundliPartnerProfile(
            name = "Test2",
            birthPlace = "Nashik",
            birthState = IndianState.MAHARASHTRA
        )
        val fallbackCity = VedicKundliCompatibilityEngine.resolveCityPreset(customCityProfile)
        assertEquals("Maharashtra", fallbackCity.state)
    }
}
