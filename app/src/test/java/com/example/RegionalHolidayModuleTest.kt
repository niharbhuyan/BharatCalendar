package com.example

import com.example.data.holidays.CulturalSignificance
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.HolidayVisibilityEngine
import com.example.data.holidays.HolidayVisibilityPreferences
import com.example.data.holidays.IndianState
import com.example.data.holidays.StateHolidayFetcherService
import com.example.data.holidays.VisibilityPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegionalHolidayModuleTest {

    @Test
    fun religionClassificationMapsMultiFaithAndCivicHolidaysAccurately() {
        assertEquals(
            HolidayReligion.ISLAMIC,
            HolidayReligion.fromRaw("ISLAMIC", "Hijri Lunar", "Eid-ul-Fitr")
        )
        assertEquals(
            HolidayReligion.SIKH,
            HolidayReligion.fromRaw("SIKH", "Sikh Gurpurab", "Guru Gobind Singh Jayanti")
        )
        assertEquals(
            HolidayReligion.CHRISTIAN,
            HolidayReligion.fromRaw("CHRISTIAN", "Christian", "Good Friday")
        )
        assertEquals(
            HolidayReligion.BUDDHIST,
            HolidayReligion.fromRaw("BUDDHIST", "Tibetan & Monpa", "Losar")
        )
        assertEquals(
            HolidayReligion.JAIN,
            HolidayReligion.fromRaw("JAIN", "Jain Heritage", "Mahavir Jayanti")
        )
        assertEquals(
            HolidayReligion.HINDU,
            HolidayReligion.fromRaw("HINDU", "Tamil Harvest", "Thai Pongal")
        )
        assertEquals(
            HolidayReligion.CIVIC_CULTURAL,
            HolidayReligion.fromRaw("CIVIC_CULTURAL", "Constitutional", "Republic Day")
        )
    }

    @Test
    fun parseFetchedHolidaysJsonFiltersInvalidDatesAndMapsMetadata() {
        val sampleJson = """
            {
              "summary": "Tamil Nadu 2026 Holidays",
              "holidays": [
                {
                  "month": 1,
                  "day": 15,
                  "defaultName": "Thai Pongal",
                  "localizedName": "தைப் பொங்கல்",
                  "religion": "HINDU",
                  "significance": "HARVEST_SEASONAL",
                  "tradition": "Tamil Harvest",
                  "description": "Sun harvest festival in Tamil Nadu.",
                  "gazetted": true
                },
                {
                  "month": 4,
                  "day": 3,
                  "defaultName": "Good Friday",
                  "localizedName": "புனித வெள்ளி",
                  "religion": "CHRISTIAN",
                  "significance": "RELIGIOUS",
                  "tradition": "Christian",
                  "description": "Observed across Tamil Nadu.",
                  "gazetted": true
                },
                {
                  "month": 2,
                  "day": 30,
                  "defaultName": "Invalid Date Holiday",
                  "localizedName": "Invalid",
                  "religion": "CIVIC_CULTURAL",
                  "significance": "REGIONAL_STATE",
                  "tradition": "Test",
                  "description": "Should be ignored",
                  "gazetted": false
                }
              ]
            }
        """.trimIndent()

        val parsed = StateHolidayFetcherService.parseFetchedHolidaysJson(
            rawJson = sampleJson,
            state = IndianState.TAMIL_NADU,
            year = 2026,
            languageCode = "ta"
        )

        assertEquals(2, parsed.size)
        assertEquals("Thai Pongal", parsed[0].defaultName)
        assertEquals("தைப் பொங்கல்", parsed[0].localizedTitle("ta"))
        assertEquals(HolidayReligion.HINDU, parsed[0].religion)
        assertEquals(CulturalSignificance.HARVEST_SEASONAL, parsed[0].significance)
        assertTrue(parsed[0].gazetted)
        assertTrue(parsed[0].isLiveFetched)
        assertTrue(parsed[0].isApplicableTo(IndianState.TAMIL_NADU))
        assertFalse(parsed[0].isApplicableTo(IndianState.PUNJAB))

        assertEquals("Good Friday", parsed[1].defaultName)
        assertEquals(HolidayReligion.CHRISTIAN, parsed[1].religion)
    }

    @Test
    fun mergeCuratedAndFetchedHolidaysDeduplicatesByDateAndTitle() {
        val curated = HolidayDatabase.allHolidays
        val liveDuplicatesAndUnique = listOf(
            HolidayRecord(
                id = "live_tn_2026_1_15_thai_pongal",
                year = 2026,
                month = 1,
                day = 15,
                defaultName = "Thai Pongal",
                states = setOf(IndianState.TAMIL_NADU),
                significance = CulturalSignificance.HARVEST_SEASONAL,
                tradition = "Tamil Harvest",
                description = "Live duplicate of curated Pongal",
                gazetted = true,
                religion = HolidayReligion.HINDU,
                isLiveFetched = true
            ),
            HolidayRecord(
                id = "live_tn_2026_1_17_uzhavar_thirunal",
                year = 2026,
                month = 1,
                day = 17,
                defaultName = "Uzhavar Thirunal",
                localizedNames = mapOf("ta" to "உழவர் திருநாள்"),
                states = setOf(IndianState.TAMIL_NADU),
                significance = CulturalSignificance.REGIONAL_STATE,
                tradition = "Tamil Farmers' Harvest Day",
                description = "Celebrated in Tamil Nadu to honor farmers and agriculture.",
                gazetted = true,
                religion = HolidayReligion.CIVIC_CULTURAL,
                isLiveFetched = true
            )
        )

        val merged = HolidayDatabase.mergeCuratedAndFetchedHolidays(
            curated = curated,
            fetched = liveDuplicatesAndUnique,
            state = IndianState.TAMIL_NADU,
            year = 2026
        )

        assertEquals(1, merged.count { it.month == 1 && it.day == 15 && it.defaultName == "Thai Pongal" })
        assertTrue(merged.any { it.defaultName == "Uzhavar Thirunal" && it.isLiveFetched })
    }

    @Test
    fun visibilityEngineFiltersByStateReligionScopeGazettedAndIndividualPreferences() {
        val odishaCatalog2026 = HolidayDatabase.mergeCuratedAndFetchedHolidays(
            curated = HolidayDatabase.allHolidays,
            fetched = emptyList(),
            state = IndianState.ODISHA,
            year = 2026
        )

        // 1. Default preferences show Pan-India + Odisha regional across all religions
        val allPrefs = HolidayVisibilityPreferences()
        val defaultVisible = HolidayVisibilityEngine.filterVisibleHolidays(
            holidays = odishaCatalog2026,
            activeState = IndianState.ODISHA,
            prefs = allPrefs
        )
        assertEquals(odishaCatalog2026.size, defaultVisible.size)
        assertTrue(defaultVisible.any { it.id.startsWith("raja_parba") })
        assertTrue(defaultVisible.any { it.id.startsWith("republic_day") })

        // 2. State Regional Only preset hides Pan-India festivals and keeps state regional holidays
        val regionalOnlyPrefs = HolidayVisibilityEngine.applyPreset(allPrefs, VisibilityPreset.STATE_REGIONAL_ONLY)
        val regionalVisible = HolidayVisibilityEngine.filterVisibleHolidays(
            holidays = odishaCatalog2026,
            activeState = IndianState.ODISHA,
            prefs = regionalOnlyPrefs
        )
        assertTrue(regionalVisible.isNotEmpty())
        assertTrue(regionalVisible.none { it.isPanIndia() })
        assertTrue(regionalVisible.any { it.id.startsWith("raja_parba") })

        // 3. Islamic + Civic preset hides Hindu/Christian/Sikh festivals
        val islamicCivicPrefs = HolidayVisibilityEngine.applyPreset(allPrefs, VisibilityPreset.ISLAMIC_CIVIC)
        val islamicVisible = HolidayVisibilityEngine.filterVisibleHolidays(
            holidays = odishaCatalog2026,
            activeState = IndianState.ODISHA,
            prefs = islamicCivicPrefs
        )
        assertTrue(islamicVisible.any { it.religion == HolidayReligion.ISLAMIC })
        assertTrue(islamicVisible.any { it.religion == HolidayReligion.CIVIC_CULTURAL })
        assertTrue(islamicVisible.none { it.religion == HolidayReligion.HINDU })

        // 4. Gazetted Only filters out non-gazetted holidays
        val gazettedPrefs = allPrefs.copy(gazettedOnly = true)
        val gazettedVisible = HolidayVisibilityEngine.filterVisibleHolidays(
            holidays = odishaCatalog2026,
            activeState = IndianState.ODISHA,
            prefs = gazettedPrefs
        )
        assertTrue(gazettedVisible.isNotEmpty())
        assertTrue(gazettedVisible.all { it.gazetted })

        // 5. Individual festival hide persists canonically across years
        val diwali2025 = HolidayDatabase.allHolidays.first { it.id == "diwali_2025" }
        val diwali2026 = HolidayDatabase.allHolidays.first { it.id == "diwali_2026" }
        assertEquals(diwali2025.canonicalPreferenceKey(), diwali2026.canonicalPreferenceKey())

        val hideDiwaliPrefs = allPrefs.copy(hiddenHolidayKeys = setOf(diwali2025.canonicalPreferenceKey()))
        assertFalse(HolidayVisibilityEngine.isHolidayVisible(diwali2026, IndianState.ODISHA, hideDiwaliPrefs))
        assertEquals(1, HolidayVisibilityEngine.countHiddenByPreferences(odishaCatalog2026, IndianState.ODISHA, hideDiwaliPrefs))

        // 6. Pinning places a chosen festival first
        val raja = odishaCatalog2026.first { it.id.startsWith("raja_parba") }
        val pinnedPrefs = allPrefs.copy(pinnedHolidayKeys = setOf(raja.canonicalPreferenceKey()))
        val pinnedSorted = HolidayVisibilityEngine.filterVisibleHolidays(
            holidays = odishaCatalog2026,
            activeState = IndianState.ODISHA,
            prefs = pinnedPrefs
        )
        assertEquals(raja.id, pinnedSorted.first().id)
    }
}
