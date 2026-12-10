package com.example

import com.example.data.ai.FestivalLookupScope
import com.example.data.ai.GreetingCardFestival
import com.example.data.ai.GroundedLookupLocalization
import com.example.data.ai.GroundedLookupParser
import com.example.data.ai.GroundedUpcomingHoliday
import com.example.data.ai.GroundingSource
import com.example.data.ai.RegionalLookupPresets
import com.example.data.holidays.IndianState
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GroundedFestivalLookupTest {

    @Test
    fun allTwentyThreeIndianLanguagesHaveLocalizedSearchGroundedLookupLabels() {
        assertEquals(23, IndianLanguageRegistry.allLanguages.size)
        val englishLabels = GroundedLookupLocalization.labelsFor("en")

        IndianLanguageRegistry.allLanguages.forEach { lang ->
            val labels = GroundedLookupLocalization.labelsFor(lang)
            assertTrue("cardTitle blank for ${lang.code}", labels.cardTitle.isNotBlank())
            assertTrue("liveBadge blank for ${lang.code}", labels.liveBadge.isNotBlank())
            assertTrue("allIndiaLabel blank for ${lang.code}", labels.allIndiaLabel.isNotBlank())
            assertTrue("searchButton blank for ${lang.code}", labels.searchButton.isNotBlank())
            assertTrue("verifiedHolidaysTitle blank for ${lang.code}", labels.verifiedHolidaysTitle.isNotBlank())
            assertTrue("upcomingMuhurtasTitle blank for ${lang.code}", labels.upcomingMuhurtasTitle.isNotBlank())
            assertTrue("jumpToDateLabel blank for ${lang.code}", labels.jumpToDateLabel.isNotBlank())
            assertTrue("createCardLabel blank for ${lang.code}", labels.createCardLabel.isNotBlank())

            FestivalLookupScope.entries.forEach { scope ->
                assertTrue(
                    "Scope $scope label blank for ${lang.code}",
                    labels.labelForScope(scope).isNotBlank()
                )
            }

            if (lang.code != "en") {
                assertNotEquals(
                    "cardTitle for ${lang.code} should be localized",
                    englishLabels.cardTitle,
                    labels.cardTitle
                )
                assertNotEquals(
                    "searchButton for ${lang.code} should be localized",
                    englishLabels.searchButton,
                    labels.searchButton
                )
                assertNotEquals(
                    "allIndiaLabel for ${lang.code} should be localized",
                    englishLabels.allIndiaLabel,
                    labels.allIndiaLabel
                )
            }
        }

        // Locale normalization check (e.g. ta-IN -> ta)
        assertEquals(
            GroundedLookupLocalization.labelsFor("ta").cardTitle,
            GroundedLookupLocalization.labelsFor("ta-IN").cardTitle
        )
    }

    @Test
    fun groundedLookupParserSupportsPanIndiaComparisonAndMultipleStatesOnSameDate() {
        val rawResponse = """
            [SUMMARY] 2026 harvest festivals span January 13 to January 15 across India with regional names.
            - [COMPARE] 2026-01-13 | लोहड़ी | Lohri | Sikh & Hindu | Punjab & Haryana | Bonfire Evening Muhurat 05:45 PM - 08:20 PM IST
            - [COMPARE] 2026-01-14 | தை பொங்கல் | Thai Pongal | Hindu | Tamil Nadu | Thai Pongal Puja Window 07:15 AM - 09:05 AM IST
            - [FESTIVAL] 2026-01-14 | मकर संक्रांति / उत्तरायण | Makar Sankranti / Uttarayan | Hindu | Gujarat & North India | Punya Kaal 07:15 AM - 12:30 PM IST
            - [REGIONAL] 2026-01-15 | মাঘ বিহু | Magh Bihu (Bhogali Bihu) | Harvest & Cultural | Assam | Uruka Feast & Meji Lighting at Dawn
            - [MUHURTA] 2026-01-14 | मकर संक्रांति महा पुण्य काल (Maha Punya Kaal) | 07:15 AM - 09:00 AM IST | Makara Sankramana | Holy Bath & Charity
        """.trimIndent()

        val result = GroundedLookupParser.parse(
            queryTitle = "Pan-India Compare · All India (2026)",
            stateName = "All India",
            languageCode = "en",
            scope = FestivalLookupScope.PAN_INDIA_COMPARE,
            rawGroundedText = rawResponse,
            sources = listOf(
                GroundingSource("Drik Panchang", "https://www.drikpanchang.com/sankranti"),
                GroundingSource("India.gov.in", "https://www.india.gov.in/calendar")
            ),
            searchQueries = listOf("Pongal Makar Sankranti Magh Bihu 2026 dates India")
        )

        assertEquals(4, result.upcomingHolidays.size)
        assertEquals("Punjab & Haryana", result.upcomingHolidays[0].regionLabel)
        assertEquals("Tamil Nadu", result.upcomingHolidays[1].regionLabel)
        assertEquals("Gujarat & North India", result.upcomingHolidays[2].regionLabel)
        assertEquals("Assam", result.upcomingHolidays[3].regionLabel)
        assertEquals(1, result.upcomingMuhurtas.size)
        assertEquals(2, result.sources.size)

        val preview = GroundedLookupParser.formatStreamingPreview(rawResponse)
        assertFalse(preview.contains("[COMPARE]"))
        assertFalse(preview.contains("[REGIONAL]"))
        assertTrue(preview.contains("Festival ·"))
    }

    @Test
    fun quickRegionalPresetsAndGreetingCardFactoryPreserveStateYearAndTradition() {
        assertTrue(RegionalLookupPresets.quickQueries.size >= 5)
        RegionalLookupPresets.quickQueries.forEach { preset ->
            val query = preset.queryForStateAndYear(IndianState.KERALA, 2026)
            assertTrue(query.contains("2026"))
        }

        val groundedHoliday = GroundedUpcomingHoliday(
            dateIso = "2026-08-26",
            localizedName = "തിരുവോണം",
            englishName = "Thiruvonam (Onam)",
            religionLabel = "Cultural & Harvest",
            regionLabel = "Kerala",
            muhuratOrTithi = "Shravana Nakshatra · 06:10 AM - 04:30 PM IST"
        )
        val cardFestival = GreetingCardFestival.fromGroundedHoliday(groundedHoliday, "ml")
        assertEquals("തിരുവോണം", cardFestival.displayTitle("ml"))
        assertEquals("Thiruvonam (Onam)", cardFestival.displayTitle("en"))
        assertEquals("2026-08-26", cardFestival.dateIso)
        assertTrue(cardFestival.tradition.contains("Kerala"))
    }
}
