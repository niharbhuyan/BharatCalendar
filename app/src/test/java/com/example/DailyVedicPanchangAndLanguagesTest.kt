package com.example

import androidx.compose.ui.unit.LayoutDirection
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangTimingKind
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.data.holidays.VedicPanchangDetailCatalog
import com.example.localization.DynamicStringCatalog
import com.example.localization.I18nFormatter
import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalizationFramework
import com.example.localization.RegionalCalendarLocalization
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification of Daily Vedic Panchang computation (Tithi, Nakshatra, Yoga, Karana,
 * Abhijit Muhurtam, Rahu Kaal) and full UI + Panchang localization across all 22 official
 * Constitutional Scheduled Languages of India plus English (23 languages total).
 */
class DailyVedicPanchangAndLanguagesTest {

    private val all22ScheduledIndianCodes = setOf(
        "hi", "bn", "te", "mr", "ta", "ur", "gu", "kn", "or", "ml", "pa",
        "as", "ks", "mai", "sat", "ne", "kok", "sd", "doi", "mni", "brx", "sa"
    )

    @Test
    fun registryContainsAll22ScheduledLanguagesPlusEnglish() {
        val codes = IndianLanguageRegistry.allLanguages.map { it.code }.toSet()
        assertEquals(23, IndianLanguageRegistry.allLanguages.size)
        assertTrue("English must be included", "en" in codes)
        assertEquals(all22ScheduledIndianCodes + "en", codes)

        IndianLanguageRegistry.allLanguages.forEach { lang ->
            assertTrue("${lang.code} must have 12 months", lang.months.size == 12)
            assertTrue("${lang.code} must have 7 short weekdays", lang.weekdaysShort.size == 7)
            assertTrue("${lang.code} must have 7 full weekdays", lang.weekdaysFull.size == 7)
            assertEquals("${lang.code} must have 10 digits", 10, lang.digits.size)
        }
    }

    @Test
    fun all22IndianLanguagesHaveCompleteUiAndPanchangLabelsWithoutEnglishFallback() {
        val enStrings = LocalizationFramework.stringsFor("en")
        val enRegional = RegionalCalendarLocalization.forLanguage("en")

        all22ScheduledIndianCodes.forEach { code ->
            val s = LocalizationFramework.stringsFor(code)
            assertNotEquals("appTitle fell back to English for $code", enStrings.appTitle, s.appTitle)
            assertNotEquals("navCalendar fell back to English for $code", enStrings.navCalendar, s.navCalendar)
            assertNotEquals("navFestivals fell back to English for $code", enStrings.navFestivals, s.navFestivals)
            assertNotEquals("navSettings fell back to English for $code", enStrings.navSettings, s.navSettings)
            assertNotEquals("today fell back to English for $code", enStrings.today, s.today)
            assertNotEquals("panchangTitle fell back to English for $code", enStrings.panchangTitle, s.panchangTitle)
            assertNotEquals("tithiLabel fell back to English for $code", enStrings.tithiLabel, s.tithiLabel)
            assertNotEquals("pakshaLabel fell back to English for $code", enStrings.pakshaLabel, s.pakshaLabel)
            assertNotEquals("masaLabel fell back to English for $code", enStrings.masaLabel, s.masaLabel)
            assertNotEquals("nakshatraLabel fell back to English for $code", enStrings.nakshatraLabel, s.nakshatraLabel)
            assertNotEquals("yogaLabel fell back to English for $code", enStrings.yogaLabel, s.yogaLabel)
            assertNotEquals("karanaLabel fell back to English for $code", enStrings.karanaLabel, s.karanaLabel)
            assertNotEquals("sunriseLabel fell back to English for $code", enStrings.sunriseLabel, s.sunriseLabel)
            assertNotEquals("sunsetLabel fell back to English for $code", enStrings.sunsetLabel, s.sunsetLabel)
            assertNotEquals("rahuKaalLabel fell back to English for $code", enStrings.rahuKaalLabel, s.rahuKaalLabel)
            assertNotEquals("muhuratLabel fell back to English for $code", enStrings.muhuratLabel, s.muhuratLabel)
            assertNotEquals("switchLanguageLabel fell back to English for $code", enStrings.switchLanguageLabel, s.switchLanguageLabel)
            assertNotEquals("chooseLanguageTitle fell back to English for $code", enStrings.chooseLanguageTitle, s.chooseLanguageTitle)

            val reg = RegionalCalendarLocalization.forLanguage(code)
            assertNotEquals("regionalExplorerTitle fell back to English for $code", enRegional.regionalExplorerTitle, reg.regionalExplorerTitle)

            val lang = IndianLanguageRegistry.byCode(code)
            val holidayCount = I18nFormatter.formatHolidayCount(4, lang, useNativeNumerals = true)
            val tomorrow = I18nFormatter.formatRelativeDays(1, lang, useNativeNumerals = true)
            val future = I18nFormatter.formatRelativeDays(3, lang, useNativeNumerals = true)
            assertFalse("formatHolidayCount fell back to English for $code: $holidayCount", holidayCount.contains("holiday"))
            assertNotEquals("Tomorrow fell back to English for $code", "Tomorrow", tomorrow)
            assertFalse("Future relative days fell back to English for $code: $future", future.contains("days"))
        }
    }

    @Test
    fun dailyVedicPanchangAndTimingsAreLocalizedAcrossAll23Languages() {
        val enLang = IndianLanguageRegistry.byCode("en")
        val enPanchang = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 11,
            day = 8,
            language = enLang,
            state = IndianState.UTTAR_PRADESH,
            latitude = 25.3176,
            longitude = 82.9739,
            locationLabel = "Varanasi"
        )
        assertTrue(enPanchang.abhijitMuhurat.isNotBlank())
        assertTrue(enPanchang.rahuKaal.isNotBlank())
        assertTrue(enPanchang.tithiName.isNotBlank())
        assertTrue(enPanchang.nakshatraName.isNotBlank())
        assertTrue(enPanchang.yogaName.isNotBlank())
        assertTrue(enPanchang.karanaName.isNotBlank())

        val enDetail = VedicPanchangDetailCatalog.resolveFor(enPanchang, enLang)
        val enAbhijitTitle = TraditionalPanchangLocalization.timingTitle("en", PanchangTimingKind.ABHIJIT_MUHURAT)
        val enRahuTitle = TraditionalPanchangLocalization.timingTitle("en", PanchangTimingKind.RAHU_KAAL)
        val enAbhijitNote = TraditionalPanchangLocalization.timingGuidance("en", PanchangTimingKind.ABHIJIT_MUHURAT)
        val enRahuNote = TraditionalPanchangLocalization.timingGuidance("en", PanchangTimingKind.RAHU_KAAL)

        all22ScheduledIndianCodes.forEach { code ->
            val lang = IndianLanguageRegistry.byCode(code)
            val panchang = PanchangEngine.computeForDate(
                year = 2026,
                monthOneBased = 11,
                day = 8,
                language = lang,
                state = IndianState.UTTAR_PRADESH,
                latitude = 25.3176,
                longitude = 82.9739,
                locationLabel = "Varanasi"
            )
            assertNotEquals("Tithi localized for $code", enPanchang.tithiName, panchang.tithiName)
            assertNotEquals("Nakshatra localized for $code", enPanchang.nakshatraName, panchang.nakshatraName)
            assertNotEquals("Yoga localized for $code", enPanchang.yogaName, panchang.yogaName)
            assertNotEquals("Karana localized for $code", enPanchang.karanaName, panchang.karanaName)
            assertTrue("Abhijit Muhurat non-empty for $code", panchang.abhijitMuhurat.isNotBlank())
            assertTrue("Rahu Kaal non-empty for $code", panchang.rahuKaal.isNotBlank())

            assertNotEquals(
                "Abhijit title localized for $code",
                enAbhijitTitle,
                TraditionalPanchangLocalization.timingTitle(code, PanchangTimingKind.ABHIJIT_MUHURAT)
            )
            assertNotEquals(
                "Rahu Kaal title localized for $code",
                enRahuTitle,
                TraditionalPanchangLocalization.timingTitle(code, PanchangTimingKind.RAHU_KAAL)
            )
            assertNotEquals(
                "Abhijit guidance localized for $code",
                enAbhijitNote,
                TraditionalPanchangLocalization.timingGuidance(code, PanchangTimingKind.ABHIJIT_MUHURAT)
            )
            assertNotEquals(
                "Rahu Kaal guidance localized for $code",
                enRahuNote,
                TraditionalPanchangLocalization.timingGuidance(code, PanchangTimingKind.RAHU_KAAL)
            )

            val detail = VedicPanchangDetailCatalog.resolveFor(panchang, lang)
            assertNotEquals(
                "Vedic Tithi group localized for $code",
                enDetail.tithiGroupLabel,
                detail.tithiGroupLabel
            )
            assertNotEquals(
                "Vedic Nakshatra Gana localized for $code",
                enDetail.nakshatraGanaLabel,
                detail.nakshatraGanaLabel
            )
            assertNotEquals(
                "Vedic Yoga nature localized for $code",
                enDetail.yogaNatureLabel,
                detail.yogaNatureLabel
            )
            assertNotEquals(
                "Vedic Karana type localized for $code",
                enDetail.karanaTypeLabel,
                detail.karanaTypeLabel
            )
            assertNotEquals(
                "Rahu Kalam spotlight title localized for $code",
                enDetail.uiLabels.rahuKalamSpotlightTitle,
                detail.uiLabels.rahuKalamSpotlightTitle
            )
        }
    }

    @Test
    fun distinctScriptsAndRtlLayoutConfiguredProperlyForScheduledLanguages() {
        val sat = LocalizationFramework.stringsFor("sat")
        assertTrue(
            "Santali tithiLabel must use Ol Chiki script",
            sat.tithiLabel.any { it in '\u1C50'..'\u1C7F' }
        )
        assertTrue(
            "Santali rahuKaalLabel must use Ol Chiki script",
            sat.rahuKaalLabel.any { it in '\u1C50'..'\u1C7F' }
        )

        val mni = LocalizationFramework.stringsFor("mni")
        assertTrue(
            "Manipuri tithiLabel must use Meitei Mayek script",
            mni.tithiLabel.any { it in '\uABC0'..'\uABFF' }
        )
        assertTrue(
            "Manipuri muhuratLabel must use Meitei Mayek script",
            mni.muhuratLabel.any { it in '\uABC0'..'\uABFF' }
        )

        // Ensure Devanagari scheduled languages don't silently reuse Hindi's appTitle / chooseLanguageTitle
        val hi = LocalizationFramework.stringsFor("hi")
        listOf("mai", "ne", "kok", "doi", "brx", "sa").forEach { code ->
            val s = LocalizationFramework.stringsFor(code)
            assertNotEquals(
                "Scheduled language $code should have distinct chooseLanguageTitle from Hindi",
                hi.chooseLanguageTitle,
                s.chooseLanguageTitle
            )
        }

        // RTL check for Urdu, Kashmiri, and Sindhi
        listOf("ur", "ks", "sd").forEach { rtlCode ->
            val state = I18nLocaleManager.buildState(
                languageCode = rtlCode,
                useNativeNumerals = true,
                isFollowingSystemLocale = false
            )
            assertTrue("$rtlCode must use RTL layout direction", state.isRtl)
            assertEquals(LayoutDirection.Rtl, state.layoutDirection)
        }
    }

    @Test
    fun dynamicStringCatalogAndRegionalLabelsCoverAll23LanguagesWithoutFallback() {
        val enDynamic = DynamicStringCatalog.forLanguage("en")
        val hiDynamic = DynamicStringCatalog.forLanguage("hi")
        val enRegional = RegionalCalendarLocalization.forLanguage("en")
        val hiRegional = RegionalCalendarLocalization.forLanguage("hi")
        val urRegional = RegionalCalendarLocalization.forLanguage("ur")

        all22ScheduledIndianCodes.forEach { code ->
            val dyn = DynamicStringCatalog.forLanguage(code)
            assertTrue("all23BadgeLabel must be non-blank for $code", dyn.all23BadgeLabel.isNotBlank())
            assertNotEquals("all23BadgeLabel fell back to English for $code", enDynamic.all23BadgeLabel, dyn.all23BadgeLabel)
            assertNotEquals("instantDynamicUpdateLabel fell back to English for $code", enDynamic.instantDynamicUpdateLabel, dyn.instantDynamicUpdateLabel)
            assertNotEquals("searchLanguagesPlaceholder fell back to English for $code", enDynamic.searchLanguagesPlaceholder, dyn.searchLanguagesPlaceholder)
            assertNotEquals("swipeMonthHint fell back to English for $code", enDynamic.swipeMonthHint, dyn.swipeMonthHint)
            assertNotEquals("festivalVisibilityLabel fell back to English for $code", enDynamic.festivalVisibilityLabel, dyn.festivalVisibilityLabel)
            assertNotEquals("allLanguagesPanjikasTitle fell back to English for $code", enDynamic.allLanguagesPanjikasTitle, dyn.allLanguagesPanjikasTitle)
            assertNotEquals("culturalWisdomTitle fell back to English for $code", enDynamic.culturalWisdomTitle, dyn.culturalWisdomTitle)
            assertNotEquals("upcomingAlertsTitle fell back to English for $code", enDynamic.upcomingAlertsTitle, dyn.upcomingAlertsTitle)
            assertNotEquals("searchFestivalsPlaceholder fell back to English for $code", enDynamic.searchFestivalsPlaceholder, dyn.searchFestivalsPlaceholder)

            val reg = RegionalCalendarLocalization.forLanguage(code)
            assertNotEquals("regionalExplorerTitle fell back to English for $code", enRegional.regionalExplorerTitle, reg.regionalExplorerTitle)
            assertNotEquals("signatureFestivalsTitle fell back to English for $code", enRegional.signatureFestivalsTitle, reg.signatureFestivalsTitle)
            assertNotEquals("publicHolidaysTab fell back to English for $code", enRegional.publicHolidaysTab, reg.publicHolidaysTab)
            assertNotEquals("auspiciousDatesTab fell back to English for $code", enRegional.auspiciousDatesTab, reg.auspiciousDatesTab)
        }

        // Verify the 5 newly separated regional bundles do not silently fall back to Hindi or Urdu
        listOf("mai", "kok", "doi", "brx").forEach { code ->
            val dyn = DynamicStringCatalog.forLanguage(code)
            val reg = RegionalCalendarLocalization.forLanguage(code)
            assertNotEquals("$code DynamicAppStrings should differ from Hindi", hiDynamic.searchLanguagesPlaceholder, dyn.searchLanguagesPlaceholder)
            assertNotEquals("$code RegionalCalendarLabels should differ from Hindi", hiRegional.regionalExplorerTitle, reg.regionalExplorerTitle)
        }
        val sdDyn = DynamicStringCatalog.forLanguage("sd")
        val sdReg = RegionalCalendarLocalization.forLanguage("sd")
        assertNotEquals("Sindhi DynamicAppStrings should differ from Urdu", urRegional.regionalExplorerTitle, sdReg.regionalExplorerTitle)
        assertNotEquals("Sindhi searchLanguagesPlaceholder should differ from Urdu", DynamicStringCatalog.forLanguage("ur").searchLanguagesPlaceholder, sdDyn.searchLanguagesPlaceholder)
    }
}
