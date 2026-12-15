package com.example

import com.example.data.holidays.IndianCalendarSystem
import com.example.data.holidays.IndianState
import com.example.data.holidays.LocalizedDatabaseUiLabels
import com.example.data.holidays.LocalizedRegionalCalendarDatabase
import com.example.localization.IndianLanguageRegistry
import com.example.ui.theme.scriptDisplayNameForLanguage
import com.example.ui.theme.scriptFontFamilyForLanguage
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizedRegionalCalendarDatabaseTest {

    @Test
    fun flagshipSevenIndicLanguagesHaveBundledFontsAndLocalizedUiLabels() {
        val indicCodes = listOf("hi", "bn", "te", "mr", "ta", "gu", "kn")
        indicCodes.forEach { code ->
            assertNotNull("Expected bundled font family for $code", scriptFontFamilyForLanguage(code))
            assertTrue(
                "Expected Noto Sans script label for $code",
                scriptDisplayNameForLanguage(code).contains("Noto Sans")
            )
            val labels = LocalizedDatabaseUiLabels.forLanguage(code)
            assertTrue("Expected localized section title for $code", labels.sectionTitle.isNotBlank())
            assertTrue("Expected localized national tab for $code", labels.tabNational.isNotBlank())
            assertTrue("Expected localized regional tab for $code", labels.tabRegional.isNotBlank())
            assertTrue("Expected localized auspicious tab for $code", labels.tabAuspiciousPanchang.isNotBlank())
            assertFalse(
                "Expected non-English script label for $code",
                labels.tabNational == "National Holidays"
            )
            assertFalse(
                "Expected non-English all-calendars label for $code",
                labels.allCalendarsLabel == "All Calendars"
            )
        }
    }

    @Test
    fun buildOverviewDynamicallyUpdatesForAllSevenIndianLanguagesAndNativeNumerals() {
        val testMatrix = listOf(
            Triple("hi", IndianState.UTTAR_PRADESH, '०'),
            Triple("bn", IndianState.WEST_BENGAL, '০'),
            Triple("te", IndianState.TELANGANA, '౦'),
            Triple("mr", IndianState.MAHARASHTRA, '०'),
            Triple("ta", IndianState.TAMIL_NADU, '௦'),
            Triple("gu", IndianState.GUJARAT, '૦'),
            Triple("kn", IndianState.KARNATAKA, '೦')
        )

        testMatrix.forEach { (code, state, zeroChar) ->
            val language = IndianLanguageRegistry.byCode(code)
            val overview = LocalizedRegionalCalendarDatabase.buildOverview(
                year = 2026,
                language = language,
                state = state,
                useNativeNumerals = true
            )

            assertTrue("Expected national holidays for $code", overview.nationalHolidays.isNotEmpty())
            assertTrue("Expected regional festivals for $code / ${state.displayName}", overview.regionalFestivals.isNotEmpty())
            assertTrue("Expected auspicious Panchang dates for $code", overview.auspiciousPanchangDates.size >= 40)

            // Verify native script rendering in titles & descriptions
            val republicDay = overview.nationalHolidays.firstOrNull {
                it.englishTitle.contains("Republic Day", ignoreCase = true)
            }
            assertNotNull("Republic Day should be present for $code", republicDay)
            assertFalse(
                "Republic Day title should be localized for $code",
                republicDay!!.localizedTitle == "Republic Day"
            )
            assertTrue(
                "Republic Day description should be localized for $code",
                republicDay.localizedDescription.isNotBlank() &&
                    !republicDay.localizedDescription.startsWith("Commemorates")
            )

            // Verify Diwali and Eid-ul-Fitr exist in Pan-India / overview holidays with localized titles
            val diwali = overview.nationalHolidays.firstOrNull {
                it.englishTitle.contains("Diwali", ignoreCase = true)
            }
            assertNotNull("Diwali should be present for $code", diwali)
            assertFalse("Diwali title should be localized for $code", diwali!!.localizedTitle == "Diwali (Deepavali)")

            val eid = overview.nationalHolidays.firstOrNull {
                it.englishTitle.contains("Eid-ul-Fitr", ignoreCase = true)
            }
            assertNotNull("Eid-ul-Fitr should be present for $code", eid)
            assertTrue("Eid should map to Hijri cultural calendar", eid!!.calendarSystem == IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR)

            // Verify native script numerals appear in formatted dates and Panchang timings
            val firstAuspicious = overview.auspiciousPanchangDates.first()
            assertTrue("Expected non-blank Tithi for $code", firstAuspicious.tithiDisplay.isNotBlank())
            assertTrue("Expected non-blank Nakshatra for $code", firstAuspicious.nakshatraDisplay.isNotBlank())
            assertTrue("Expected non-blank Abhijit Muhurat for $code", firstAuspicious.abhijitMuhuratDisplay.isNotBlank())
            assertTrue("Expected non-blank Sunrise for $code", firstAuspicious.sunriseDisplay.isNotBlank())
            assertTrue("Expected non-blank Sunset for $code", firstAuspicious.sunsetDisplay.isNotBlank())
            assertTrue("Expected non-blank Rahu Kaal for $code", firstAuspicious.rahuKaalDisplay.isNotBlank())

            val nativeDigitsRange = zeroChar..(zeroChar + 9)
            assertTrue(
                "Expected native numerals ($zeroChar..${zeroChar + 9}) in localized date '${firstAuspicious.localizedDate}' for $code",
                firstAuspicious.localizedDate.any { it in nativeDigitsRange }
            )
            assertTrue(
                "Expected native numerals in sunrise '${firstAuspicious.sunriseDisplay}' for $code",
                firstAuspicious.sunriseDisplay.any { it in nativeDigitsRange }
            )
        }
    }

    @Test
    fun regionalFestivalsAndStateFoundationDaysFilterByStateAndCulturalCalendar() {
        val tamilOverview = LocalizedRegionalCalendarDatabase.buildOverview(
            year = 2026,
            language = IndianLanguageRegistry.byCode("ta"),
            state = IndianState.TAMIL_NADU,
            useNativeNumerals = false
        )
        assertTrue(
            "Tamil Nadu overview should include Pongal or Puthandu",
            tamilOverview.regionalFestivals.any {
                it.englishTitle.contains("Pongal", ignoreCase = true) ||
                    it.englishTitle.contains("Puthandu", ignoreCase = true)
            }
        )

        val bengaliOverview = LocalizedRegionalCalendarDatabase.buildOverview(
            year = 2026,
            language = IndianLanguageRegistry.byCode("bn"),
            state = IndianState.WEST_BENGAL,
            useNativeNumerals = false
        )
        assertTrue(
            "West Bengal overview should include Durga Puja or Pohela Boishakh",
            bengaliOverview.regionalFestivals.any {
                it.englishTitle.contains("Durga", ignoreCase = true) ||
                    it.englishTitle.contains("Pohela", ignoreCase = true)
            }
        )

        val gujaratOverview = LocalizedRegionalCalendarDatabase.buildOverview(
            year = 2026,
            language = IndianLanguageRegistry.byCode("gu"),
            state = IndianState.GUJARAT,
            useNativeNumerals = true
        )
        assertTrue(
            "Gujarat overview should include Gujarat Day foundation day",
            gujaratOverview.regionalFestivals.any {
                it.englishTitle.contains("Gujarat", ignoreCase = true)
            }
        )

        val karnatakaOverview = LocalizedRegionalCalendarDatabase.buildOverview(
            year = 2026,
            language = IndianLanguageRegistry.byCode("kn"),
            state = IndianState.KARNATAKA,
            useNativeNumerals = true
        )
        assertTrue(
            "Karnataka overview should include Karnataka Rajyotsava foundation day",
            karnatakaOverview.regionalFestivals.any {
                it.englishTitle.contains("Rajyotsava", ignoreCase = true)
            }
        )

        // Verify multiple cultural calendar systems are filterable across the holiday database
        val allOverview = LocalizedRegionalCalendarDatabase.buildOverview(
            year = 2026,
            language = IndianLanguageRegistry.byCode("en"),
            state = IndianState.ALL_INDIA,
            useNativeNumerals = false
        )
        val distinctSystems = (allOverview.nationalHolidays + allOverview.regionalFestivals)
            .map { it.calendarSystem }
            .distinct()
        assertTrue("Expected at least 5 distinct cultural calendar systems", distinctSystems.size >= 5)
    }
}
