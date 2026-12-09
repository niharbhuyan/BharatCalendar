package com.example

import com.example.data.holidays.AuspiciousDateCategory
import com.example.data.holidays.AuspiciousDatesDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.LanguageHolidayMapper
import com.example.localization.I18nFormatter
import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalizationFramework
import com.example.localization.RegionalCalendarLocalization
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizationAndAuspiciousDatabaseTest {

    @Test
    fun allTwentyThreeIndianLanguagesHaveDynamicUiStringsCalendarNamesAndProfiles() {
        assertEquals(23, IndianLanguageRegistry.allLanguages.size)

        IndianLanguageRegistry.allLanguages.forEach { lang ->
            val strings = LocalizationFramework.stringsFor(lang.code)
            val regionalLabels = RegionalCalendarLocalization.forLanguage(lang.code)
            val i18nState = I18nLocaleManager.buildState(
                languageCode = lang.code,
                useNativeNumerals = true,
                isFollowingSystemLocale = false
            )
            val profile = LanguageHolidayMapper.profileFor(lang.code)

            assertTrue("Blank appTitle for ${lang.code}", strings.appTitle.isNotBlank())
            assertTrue("Blank panchangTitle for ${lang.code}", strings.panchangTitle.isNotBlank())
            assertTrue("Blank regionalExplorerTitle for ${lang.code}", regionalLabels.regionalExplorerTitle.isNotBlank())
            assertTrue("Blank auspiciousDatesTab for ${lang.code}", regionalLabels.auspiciousDatesTab.isNotBlank())
            assertTrue("Blank publicHolidaysTab for ${lang.code}", regionalLabels.publicHolidaysTab.isNotBlank())
            assertEquals("Expected 12 months for ${lang.code}", 12, lang.months.size)
            assertEquals("Expected 7 weekdays for ${lang.code}", 7, lang.weekdaysFull.size)
            assertTrue("Expected non-blank calendar system for ${lang.code}", profile.traditionalCalendarSystem.isNotBlank())
            assertTrue("Expected formatted date for ${lang.code}", i18nState.formatShortDate(2026, 10, 19).isNotBlank())
            assertTrue("Expected holiday count for ${lang.code}", I18nFormatter.formatHolidayCount(5, lang, true).isNotBlank())

            val expectedRtl = lang.code in setOf("ur", "ks", "sd")
            assertEquals("Unexpected RTL flag for ${lang.code}", expectedRtl, i18nState.isRtl)
        }
    }

    @Test
    fun auspiciousDatesDatabaseCoversAllCategoriesAcrossMultiYearRange() {
        listOf(2025, 2026, 2027).forEach { year ->
            val datesHi = AuspiciousDatesDatabase.auspiciousDatesForYear(year, "hi")
            assertTrue("Expected comprehensive auspicious dates in $year, got ${datesHi.size}", datesHi.size >= 90)

            val byCategory = datesHi.groupBy { it.category }
            assertTrue("Expected >= 22 Ekadashis in $year", (byCategory[AuspiciousDateCategory.EKADASHI]?.size ?: 0) >= 22)
            assertTrue("Expected >= 11 Purnimas in $year", (byCategory[AuspiciousDateCategory.PURNIMA]?.size ?: 0) >= 11)
            assertTrue("Expected >= 11 Amavasyas in $year", (byCategory[AuspiciousDateCategory.AMAVASYA]?.size ?: 0) >= 11)
            assertTrue("Expected >= 20 Pradosh Vrats in $year", (byCategory[AuspiciousDateCategory.PRADOSH_VRAT]?.size ?: 0) >= 20)
            assertTrue("Expected >= 11 Sankashti Chaturthis in $year", (byCategory[AuspiciousDateCategory.SANKASHTI_CHATURTHI]?.size ?: 0) >= 11)
            assertEquals("Expected exactly 12 Solar Sankrantis in $year", 12, byCategory[AuspiciousDateCategory.SANKRANTI]?.size ?: 0)
            assertTrue("Expected Golden Siddha / Pushya Muhurat dates in $year", (byCategory[AuspiciousDateCategory.SHUBH_MUHURAT_YOGA]?.size ?: 0) >= 5)

            datesHi.forEach { rec ->
                assertTrue("Blank localizedName for ${rec.id}", rec.localizedName.isNotBlank())
                assertTrue("Blank auspiciousFor for ${rec.id}", rec.auspiciousFor.isNotBlank())
            }
        }
    }

    @Test
    fun languageHolidayMapperLinksLanguagesToRegionalPublicHolidaysAndLocalizedTitles() {
        val tamilBundle = LanguageHolidayMapper.mappedCalendarSummaryFor("ta", 2026)
        assertEquals(IndianState.TAMIL_NADU, tamilBundle.profile.primaryState)
        assertTrue(tamilBundle.nationalPublicHolidays.isNotEmpty())
        assertTrue(tamilBundle.regionalPublicHolidays.any { it.canonicalPreferenceKey() == "pongal" })
        assertTrue(tamilBundle.auspiciousDates.any { it.category == AuspiciousDateCategory.SANKRANTI && it.localizedName.contains("தை") })

        val malayalamBundle = LanguageHolidayMapper.mappedCalendarSummaryFor("ml", 2026)
        assertEquals(IndianState.KERALA, malayalamBundle.profile.primaryState)
        assertTrue(malayalamBundle.regionalPublicHolidays.any { it.canonicalPreferenceKey() == "onam" })

        val assameseBundle = LanguageHolidayMapper.mappedCalendarSummaryFor("as", 2026)
        assertEquals(IndianState.ASSAM, assameseBundle.profile.primaryState)
        assertTrue(assameseBundle.regionalPublicHolidays.any { it.canonicalPreferenceKey() == "bohag_bihu_assam" })
        assertTrue(assameseBundle.regionalPublicHolidays.any { it.canonicalPreferenceKey() == "magh_bihu" })

        val bengaliBundle = LanguageHolidayMapper.mappedCalendarSummaryFor("bn", 2026)
        assertEquals(IndianState.WEST_BENGAL, bengaliBundle.profile.primaryState)
        assertTrue(bengaliBundle.regionalPublicHolidays.any { it.canonicalPreferenceKey() == "durga_puja_ashtami" })

        val punjabiBundle = LanguageHolidayMapper.mappedCalendarSummaryFor("pa", 2026)
        assertEquals(IndianState.PUNJAB, punjabiBundle.profile.primaryState)
        assertTrue(punjabiBundle.auspiciousDates.any { it.category == AuspiciousDateCategory.SANKRANTI && it.localizedName.contains("ਸੰਗਰਾਂਦ") })

        val urduBundle = LanguageHolidayMapper.mappedCalendarSummaryFor("ur", 2026)
        assertTrue(urduBundle.nationalPublicHolidays.any { it.canonicalPreferenceKey() == "eid_ul_fitr" })
        assertTrue(urduBundle.nationalPublicHolidays.any { it.canonicalPreferenceKey() == "diwali" })
        assertFalse(urduBundle.auspiciousDates.isEmpty())
    }
}
