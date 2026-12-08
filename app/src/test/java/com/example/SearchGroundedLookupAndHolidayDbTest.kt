package com.example

import com.example.data.ai.FestivalLookupScope
import com.example.data.ai.GroundedLookupParser
import com.example.data.ai.GroundingSource
import com.example.data.holidays.CulturalSignificance
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayLocalizationCatalog
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.IndianState
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchGroundedLookupAndHolidayDbTest {

    private val twelveIndicLanguageCodes = listOf(
        "hi", "bn", "te", "mr", "ta", "ur", "gu", "kn", "or", "ml", "pa", "as"
    )

    @Test
    fun allThirtySixStatesAndUnionTerritoriesHaveDedicatedRegionalHolidaysAcrossYears() {
        val regionalStates = IndianState.entries.filter { it != IndianState.ALL_INDIA }
        assertEquals("Expected all 28 states + 8 UTs", 36, regionalStates.size)

        listOf(2025, 2026, 2027).forEach { year ->
            regionalStates.forEach { state ->
                val stateSpecific = HolidayDatabase.stateSpecificHolidays(state, year)
                assertTrue(
                    "Expected at least one state-specific holiday for ${state.displayName} in $year",
                    stateSpecific.isNotEmpty()
                )
                assertTrue(
                    "State-specific holidays for ${state.displayName} must not be pan-India",
                    stateSpecific.none { it.isPanIndia() }
                )
                val allApplicable = HolidayDatabase.filterHolidays(
                    year = year,
                    state = state,
                    significance = null,
                    query = "",
                    languageCode = "en"
                )
                assertTrue(
                    "Expected comprehensive holiday count (>= 20) for ${state.displayName} in $year, got ${allApplicable.size}",
                    allApplicable.size >= 20
                )
            }
        }
    }

    @Test
    fun allEightReligionsAndCivicTraditionsAreCoveredAcross2025To2027() {
        assertEquals(8, HolidayReligion.entries.size)
        listOf(2025, 2026, 2027).forEach { year ->
            HolidayReligion.entries.forEach { religion ->
                val matches = HolidayDatabase.holidaysByReligion(religion, year)
                assertTrue(
                    "Expected holidays for religion ${religion.displayName} in $year",
                    matches.isNotEmpty()
                )
            }
        }
    }

    @Test
    fun allTwelveIndicLanguagesLocalizeReligionsSignificanceAndMajorFestivals() {
        val majorFestivalKeys = listOf(
            "republic_day",
            "independence_day",
            "diwali",
            "holi",
            "eid_ul_fitr",
            "eid_ul_adha",
            "christmas",
            "buddha_purnima",
            "mahavir_jayanti",
            "guru_nanak_jayanti",
            "parsi_new_year_pateti",
            "gandhi_jayanti"
        )
        val holidays2026 = HolidayDatabase.allHolidays.filter { it.year == 2026 }

        twelveIndicLanguageCodes.forEach { langCode ->
            val language = IndianLanguageRegistry.byCode(langCode)

            HolidayReligion.entries.forEach { religion ->
                val localized = religion.localizedLabel(langCode)
                assertTrue("Religion $religion label blank for $langCode", localized.isNotBlank())
                assertNotEquals(
                    "Religion $religion should be localized into $langCode instead of English fallback",
                    religion.shortLabel,
                    localized
                )
            }

            CulturalSignificance.entries.forEach { sig ->
                val localizedSig = HolidayLocalizationCatalog.localizedSignificanceLabel(sig, langCode)
                assertTrue("Significance $sig label blank for $langCode", localizedSig.isNotBlank())
                assertNotEquals(
                    "Significance $sig should be localized into $langCode",
                    sig.displayName,
                    localizedSig
                )
            }

            majorFestivalKeys.forEach { key ->
                val record = holidays2026.firstOrNull { it.canonicalPreferenceKey() == key }
                assertTrue("Expected 2026 holiday for key $key", record != null)
                val localizedTitle = record!!.localizedTitle(langCode)
                assertNotEquals(
                    "Festival $key should have native script name in $langCode",
                    record.defaultName,
                    localizedTitle
                )
                val localizedDate = record.localizedFormattedDate(language, useNativeNumerals = true)
                assertTrue("Formatted date blank for $key in $langCode", localizedDate.isNotBlank())
            }
        }

        // Verify BCP-47 locale tag normalization
        assertEquals(
            HolidayReligion.PARSI_ZOROASTRIAN.localizedLabel("hi"),
            HolidayReligion.PARSI_ZOROASTRIAN.localizedLabel("hi-IN")
        )
        assertEquals(
            HolidayReligion.ISLAMIC.localizedLabel("ur"),
            HolidayReligion.ISLAMIC.localizedLabel("ur-PK")
        )
    }

    @Test
    fun groundedLookupParserExtractsHolidaysMuhurtasSummaryAndDeduplicatesSources() {
        val rawResponse = """
            [SUMMARY] आगामी 30 दिनों में महाराष्ट्र और भारत के प्रमुख त्योहार और शुभ मुहूर्त नीचे दिए गए हैं।
            - **[FESTIVAL]** 2026-11-08 | दीपावली (लक्ष्मी पूजा) | Diwali (Lakshmi Puja) | Hindu | Maharashtra & Pan-India | Pradosh Kaal 05:39 PM - 08:14 PM IST
            * [FESTIVAL] 2026-10-20 | दशहरा (विजयादशमी) | Dussehra (Vijayadashami) | Hindu | All India | Vijay Muhurat 01:59 PM - 02:45 PM IST
            - [FESTIVAL] 2026-10-20 | दशहरा | Dussehra (Vijayadashami) | Hindu | All India | Duplicate should be ignored
            - [FESTIVAL] invalid-date | Bad Entry | Bad Entry | Hindu | India | Should be skipped
            1. [MUHURTA] 2026-11-08 | लक्ष्मी पूजा मुहूर्त (Lakshmi Puja) | 06:02 PM - 07:58 PM IST | Amavasya · Swati Nakshatra | Diwali Lakshmi-Ganesh Puja
            2. [MUHURTA] 2026-10-25 | गृह प्रवेश मुहूर्त (Griha Pravesh) | 07:14 AM - 11:22 AM IST | Shukla Purnima · Rohini Nakshatra | New Home Entry
        """.trimIndent()

        val result = GroundedLookupParser.parse(
            queryTitle = "Upcoming 30 Days · Maharashtra",
            stateName = "Maharashtra",
            languageCode = "hi",
            scope = FestivalLookupScope.UPCOMING_30_DAYS,
            rawGroundedText = rawResponse,
            sources = listOf(
                GroundingSource("Drik Panchang", "https://www.drikpanchang.com/diwali"),
                GroundingSource("Drik Panchang Dup", "https://www.drikpanchang.com/diwali"),
                GroundingSource("Maharashtra Gazette", "https://maharashtra.gov.in/holidays")
            ),
            searchQueries = listOf("Maharashtra holidays 2026", "Maharashtra holidays 2026", "Diwali Muhurat 2026 IST")
        )

        assertTrue(result.summary.contains("महाराष्ट्र"))
        assertEquals(2, result.upcomingHolidays.size)
        // Sorted chronologically: Oct 20 before Nov 8
        assertEquals("2026-10-20", result.upcomingHolidays[0].dateIso)
        assertEquals("Dussehra (Vijayadashami)", result.upcomingHolidays[0].englishName)
        assertEquals("2026-11-08", result.upcomingHolidays[1].dateIso)
        assertEquals("दीपावली (लक्ष्मी पूजा)", result.upcomingHolidays[1].localizedName)

        assertEquals(2, result.upcomingMuhurtas.size)
        assertEquals("2026-10-25", result.upcomingMuhurtas[0].dateIso)
        assertEquals("07:14 AM - 11:22 AM IST", result.upcomingMuhurtas[0].istWindow)
        assertEquals("2026-11-08", result.upcomingMuhurtas[1].dateIso)
        assertTrue(result.upcomingMuhurtas[1].tithiNakshatra.contains("Swati"))

        assertEquals(2, result.sources.size)
        assertEquals(2, result.searchQueries.size)

        val preview = GroundedLookupParser.formatStreamingPreview(rawResponse)
        assertFalse("Preview should not expose raw [FESTIVAL] tag", preview.contains("[FESTIVAL]"))
        assertFalse("Preview should not expose raw [MUHURTA] tag", preview.contains("[MUHURTA]"))
        assertTrue(preview.contains("Festival ·"))
        assertTrue(preview.contains("Muhurta ·"))
    }
}
