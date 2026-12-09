package com.example

import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.IndianRegionZone
import com.example.data.holidays.IndianState
import com.example.data.holidays.RegionalCulturalGuide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegionalCulturalHolidaysTest {

    @Test
    fun flagshipFestivalsIncludeDiwaliEidPongalBihuDurgaPujaOnamAcrossYears() {
        val requiredKeys = setOf(
            "diwali",
            "eid_ul_fitr",
            "eid_ul_adha",
            "pongal",
            "bohag_bihu_assam",
            "magh_bihu",
            "durga_puja_ashtami",
            "onam"
        )

        listOf(2025, 2026, 2027).forEach { year ->
            val signatures = RegionalCulturalGuide.signatureFestivalsForYear(year)
            val keys = signatures.map { (holiday, _) -> holiday.canonicalPreferenceKey() }.toSet()
            requiredKeys.forEach { key ->
                assertTrue("Expected flagship festival '$key' in $year", key in keys)
            }
            signatures.forEach { (holiday, profile) ->
                assertTrue("Description blank for ${holiday.defaultName}", profile.briefDescription.isNotBlank())
                assertTrue("Highlights empty for ${holiday.defaultName}", profile.celebrationHighlights.isNotEmpty())
                assertTrue("Greeting blank for ${holiday.defaultName}", profile.traditionalGreeting.isNotBlank())
                assertTrue("Delicacies blank for ${holiday.defaultName}", profile.festiveDelicacies.isNotBlank())
            }
        }
    }

    @Test
    fun regionalZonesMapAllStatesAndFilterSignatureRegionalHolidaysAccurately() {
        // Every Indian state/UT maps to a zone
        IndianState.entries.forEach { state ->
            val zone = IndianRegionZone.zoneForState(state)
            if (state == IndianState.ALL_INDIA) {
                assertEquals(IndianRegionZone.PAN_INDIA, zone)
            } else {
                assertFalse(zone == IndianRegionZone.ALL || zone == IndianRegionZone.PAN_INDIA)
            }
        }

        val all2026 = RegionalCulturalGuide.allHolidaysForYear(2026)

        val southKeys = RegionalCulturalGuide.filterByZoneAndTradition(all2026, IndianRegionZone.SOUTH, null)
            .map { it.canonicalPreferenceKey() }.toSet()
        assertTrue("South India must include Thai Pongal", "pongal" in southKeys)
        assertTrue("South India must include Onam", "onam" in southKeys)

        val eastKeys = RegionalCulturalGuide.filterByZoneAndTradition(all2026, IndianRegionZone.EAST, null)
            .map { it.canonicalPreferenceKey() }.toSet()
        assertTrue("East India must include Durga Puja", "durga_puja_ashtami" in eastKeys)
        assertTrue("East India must include Jagannath Rath Yatra", "rath_yatra" in eastKeys)

        val northEastKeys = RegionalCulturalGuide.filterByZoneAndTradition(all2026, IndianRegionZone.NORTH_EAST, null)
            .map { it.canonicalPreferenceKey() }.toSet()
        assertTrue("North-East India must include Bohag Bihu", "bohag_bihu_assam" in northEastKeys)
        assertTrue("North-East India must include Magh Bihu", "magh_bihu" in northEastKeys)
        assertTrue("North-East India must include Hornbill Festival", "hornbill_festival" in northEastKeys)

        val islamicKeys = RegionalCulturalGuide.filterByZoneAndTradition(
            all2026,
            IndianRegionZone.ALL,
            HolidayReligion.ISLAMIC
        ).map { it.canonicalPreferenceKey() }.toSet()
        assertTrue("Islamic tradition must include Eid-ul-Fitr", "eid_ul_fitr" in islamicKeys)
        assertTrue("Islamic tradition must include Eid-ul-Adha", "eid_ul_adha" in islamicKeys)
    }

    @Test
    fun everyHolidayInDatabaseHasNonBlankDescriptionAndCulturalProfile() {
        val all2026 = RegionalCulturalGuide.allHolidaysForYear(2026)
        assertTrue("Expected comprehensive holiday catalog", all2026.size >= 80)

        all2026.forEach { holiday ->
            assertTrue("Missing base description on ${holiday.id}", holiday.description.isNotBlank())
            val profile = RegionalCulturalGuide.profileFor(holiday)
            assertTrue("Missing cultural briefDescription on ${holiday.id}", profile.briefDescription.isNotBlank())
            assertTrue("Missing cultural highlights on ${holiday.id}", profile.celebrationHighlights.isNotEmpty())
            assertTrue("Missing observedStatesSummary on ${holiday.id}", RegionalCulturalGuide.observedStatesSummary(holiday).isNotBlank())
        }
    }
}
