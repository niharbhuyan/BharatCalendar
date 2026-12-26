package com.example

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.VedicPanchangDetailCatalog
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalizationFramework
import com.example.ui.filterSupportedLanguages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LanguageDropdownAndVedicPanchangTest {

    @Test
    fun languageRegistry_supportsAll22OfficialIndianLanguagesPlusEnglish() {
        val languages = IndianLanguageRegistry.allLanguages
        assertEquals("Expected 22 scheduled Indian languages + English", 23, languages.size)
        val codes = languages.map { it.code }.toSet()
        assertEquals("All language codes must be unique", 23, codes.size)

        val requiredCodes = setOf(
            "en", "hi", "bn", "te", "mr", "ta", "ur", "gu", "kn", "or",
            "ml", "pa", "as", "ks", "mai", "sat", "ne", "kok", "sd", "doi",
            "mni", "brx", "sa"
        )
        assertEquals(requiredCodes, codes)

        languages.forEach { lang ->
            assertTrue("Native name blank for ${lang.code}", lang.nativeName.isNotBlank())
            assertTrue("English name blank for ${lang.code}", lang.englishName.isNotBlank())
            assertTrue("Script name blank for ${lang.code}", lang.scriptName.isNotBlank())
            assertTrue("Region blank for ${lang.code}", lang.regionLabel.isNotBlank())
            assertEquals("Expected 10 digits for ${lang.code}", 10, lang.digits.size)
            assertEquals("Expected 12 months for ${lang.code}", 12, lang.months.size)
            assertEquals("Expected 7 short weekdays for ${lang.code}", 7, lang.weekdaysShort.size)
            assertEquals("Expected 7 full weekdays for ${lang.code}", 7, lang.weekdaysFull.size)
        }
    }

    @Test
    fun filterSupportedLanguages_pinsActiveFirstAndMatchesByNameScriptRegionAndCode() {
        val tamil = IndianLanguageRegistry.byCode("ta")
        val allOrdered = filterSupportedLanguages("", tamil)
        assertEquals(23, allOrdered.size)
        assertEquals("ta", allOrdered.first().code)

        val byCode = filterSupportedLanguages("sat", tamil)
        assertTrue(byCode.any { it.code == "sat" })

        val byScript = filterSupportedLanguages("ol chiki", tamil)
        assertEquals(listOf("sat"), byScript.map { it.code })

        val byNative = filterSupportedLanguages("संस्कृतम्", tamil)
        assertTrue(byNative.any { it.code == "sa" })

        val byMeitei = filterSupportedLanguages("meitei", tamil)
        assertEquals(listOf("mni"), byMeitei.map { it.code })

        val byRegion = filterSupportedLanguages("manipur", tamil)
        assertTrue(byRegion.any { it.code == "mni" })

        val empty = filterSupportedLanguages("zzzz_no_such_lang", tamil)
        assertTrue(empty.isEmpty())
    }

    @Test
    fun vedicPanchangDetail_returnsAllFiveCoreFieldsAcrossAll23Languages() {
        IndianLanguageRegistry.allLanguages.forEach { lang ->
            val strings = LocalizationFramework.stringsFor(lang.code)
            assertTrue("Missing Tithi label for ${lang.code}", strings.tithiLabel.isNotBlank())
            assertTrue("Missing Nakshatra label for ${lang.code}", strings.nakshatraLabel.isNotBlank())
            assertTrue("Missing Yoga label for ${lang.code}", strings.yogaLabel.isNotBlank())
            assertTrue("Missing Karana label for ${lang.code}", strings.karanaLabel.isNotBlank())

            val panchang = PanchangEngine.computeForDate(
                year = 2026,
                monthOneBased = 12,
                day = 26,
                language = lang,
                state = IndianState.MAHARASHTRA,
                latitude = 19.0760,
                longitude = 72.8777,
                locationLabel = "Mumbai"
            )
            assertTrue("Missing tithiName for ${lang.code}", panchang.tithiName.isNotBlank())
            assertTrue("Missing nakshatraName for ${lang.code}", panchang.nakshatraName.isNotBlank())
            assertTrue("Missing yogaName for ${lang.code}", panchang.yogaName.isNotBlank())
            assertTrue("Missing karanaName for ${lang.code}", panchang.karanaName.isNotBlank())
            assertTrue("Missing rahuKaal for ${lang.code}", panchang.rahuKaal.isNotBlank())

            val detail = VedicPanchangDetailCatalog.resolveFor(panchang, lang)
            assertTrue("Missing deity label for ${lang.code}", detail.tithiDeityLabel.isNotBlank())
            assertTrue("Missing nakshatra ruler for ${lang.code}", detail.nakshatraRulerLabel.isNotBlank())
            assertTrue("Missing yoga nature for ${lang.code}", detail.yogaNatureLabel.isNotBlank())
            assertTrue("Missing karana type for ${lang.code}", detail.karanaTypeLabel.isNotBlank())
            assertTrue("Missing Rahu Kaal title for ${lang.code}", detail.uiLabels.rahuKalamSpotlightTitle.isNotBlank())
        }
    }

    @Test
    fun vedicPanchang_updatesTithiNakshatraYogaKaranaAndRahuKaalForSelectedDates() {
        val en = IndianLanguageRegistry.byCode("en")
        val day1 = PanchangEngine.computeForDate(2026, 12, 26, en, IndianState.DELHI)
        val day2 = PanchangEngine.computeForDate(2026, 12, 27, en, IndianState.DELHI)

        assertNotEquals("Date ISO must update", day1.dateIso, day2.dateIso)
        assertNotEquals("Expected Tithi to advance across consecutive days", day1.tithiName, day2.tithiName)
        assertNotEquals("Expected Nakshatra to advance across consecutive days", day1.nakshatraName, day2.nakshatraName)
        assertNotEquals("Expected Rahu Kaal to change by weekday", day1.rahuKaal, day2.rahuKaal)
    }
}
