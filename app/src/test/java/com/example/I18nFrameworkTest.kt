package com.example

import androidx.compose.ui.unit.LayoutDirection
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangLocalization
import com.example.localization.I18nCoreLanguage
import com.example.localization.I18nFormatter
import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalizationFramework
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale

/**
 * Pure JVM unit tests for the Bharat Calendar 12-language Indic Internationalization (i18n)
 * framework covering Hindi, Bengali, Telugu, Marathi, Tamil, Urdu, Gujarati, Kannada, Odia,
 * Malayalam, Punjabi, and Assamese.
 */
class I18nFrameworkTest {

    private val requiredTwelveIsoCodes = listOf(
        "hi", // Hindi
        "bn", // Bengali
        "te", // Telugu
        "mr", // Marathi
        "ta", // Tamil
        "ur", // Urdu
        "gu", // Gujarati
        "kn", // Kannada
        "or", // Odia
        "ml", // Malayalam
        "pa", // Punjabi
        "as"  // Assamese
    )

    @Test
    fun allTwelveCoreLanguagesAreRegisteredWithValidMetadata() {
        assertEquals(12, I18nCoreLanguage.entries.size)
        assertEquals(requiredTwelveIsoCodes.toSet(), I18nCoreLanguage.allIsoCodes)

        requiredTwelveIsoCodes.forEach { code ->
            val core = I18nCoreLanguage.fromCode(code)
            assertNotNull("Missing I18nCoreLanguage for $code", core)
            val lang = IndianLanguageRegistry.byCode(code)
            assertEquals("IndianLanguageRegistry mismatch for $code", code, lang.code)
            assertTrue("Months must have 12 entries for $code", lang.months.size == 12)
            assertTrue("Weekdays short must have 7 entries for $code", lang.weekdaysShort.size == 7)
            assertTrue("Weekdays full must have 7 entries for $code", lang.weekdaysFull.size == 7)
            assertEquals("Digits list must have 10 numerals for $code", 10, lang.digits.size)
        }
    }

    @Test
    fun rtlDirectionIsConfiguredForUrduAndLtrForOtherElevenCoreLanguages() {
        val urduState = I18nLocaleManager.buildState(
            languageCode = "ur",
            useNativeNumerals = true,
            isFollowingSystemLocale = false
        )
        assertTrue("Urdu must be RTL", urduState.isRtl)
        assertEquals(LayoutDirection.Rtl, urduState.layoutDirection)
        assertEquals("ur-IN", urduState.bcp47Tag)

        requiredTwelveIsoCodes.filter { it != "ur" }.forEach { code ->
            val state = I18nLocaleManager.buildState(
                languageCode = code,
                useNativeNumerals = true,
                isFollowingSystemLocale = false
            )
            assertFalse("Language $code should be LTR", state.isRtl)
            assertEquals(LayoutDirection.Ltr, state.layoutDirection)
            assertEquals("$code-IN", state.bcp47Tag)
        }
    }

    @Test
    fun zeroEnglishFallbackLeakageAcrossAllTwelveCoreCalendarStrings() {
        val en = LocalizationFramework.stringsFor("en")
        requiredTwelveIsoCodes.forEach { code ->
            val s = LocalizationFramework.stringsFor(code)
            assertNotEquals("appTitle fell back to English for $code", en.appTitle, s.appTitle)
            assertNotEquals("navCalendar fell back to English for $code", en.navCalendar, s.navCalendar)
            assertNotEquals("navFestivals fell back to English for $code", en.navFestivals, s.navFestivals)
            assertNotEquals("navPanjika fell back to English for $code", en.navPanjika, s.navPanjika)
            assertNotEquals("navSettings fell back to English for $code", en.navSettings, s.navSettings)
            assertNotEquals("panchangTitle fell back to English for $code", en.panchangTitle, s.panchangTitle)
            assertNotEquals("tithiLabel fell back to English for $code", en.tithiLabel, s.tithiLabel)
            assertNotEquals("nakshatraLabel fell back to English for $code", en.nakshatraLabel, s.nakshatraLabel)
            assertNotEquals("yogaLabel fell back to English for $code", en.yogaLabel, s.yogaLabel)
            assertNotEquals("karanaLabel fell back to English for $code", en.karanaLabel, s.karanaLabel)
            assertNotEquals("followSystemLanguageLabel fell back to English for $code", en.followSystemLanguageLabel, s.followSystemLanguageLabel)
            assertNotEquals("changeCityLabel fell back to English for $code", en.changeCityLabel, s.changeCityLabel)
        }
    }

    @Test
    fun allPanchangLimbsAndRashisLocalizedInNativeScriptForAllTwelveLanguages() {
        requiredTwelveIsoCodes.forEach { code ->
            val lang = IndianLanguageRegistry.byCode(code)
            val enTithi = PanchangLocalization.tithiName("en", 0)
            val enPaksha = PanchangLocalization.pakshaName("en", true)
            val enNakshatra = PanchangLocalization.nakshatraName("en", 0)
            val enYoga = PanchangLocalization.yogaName("en", 0)
            val enKarana = PanchangLocalization.karanaName("en", 0)
            val enRashi = PanchangLocalization.rashiName("en", 0)

            assertNotEquals("Tithi fell back to English for $code", enTithi, PanchangLocalization.tithiName(code, 0))
            assertNotEquals("Paksha fell back to English for $code", enPaksha, PanchangLocalization.pakshaName(code, true))
            assertNotEquals("Nakshatra fell back to English for $code", enNakshatra, PanchangLocalization.nakshatraName(code, 0))
            assertNotEquals("Yoga fell back to English for $code", enYoga, PanchangLocalization.yogaName(code, 0))
            assertNotEquals("Karana fell back to English for $code", enKarana, PanchangLocalization.karanaName(code, 0))
            assertNotEquals("Rashi fell back to English for $code", enRashi, PanchangLocalization.rashiName(code, 0))

            // End-to-end PanchangEngine computation should populate localized limbs & Rashi
            val panchang = PanchangEngine.computeForDate(
                year = 2026,
                monthOneBased = 10,
                day = 20,
                language = lang,
                state = IndianState.MAHARASHTRA
            )
            assertTrue("tithiName blank for $code", panchang.tithiName.isNotBlank())
            assertTrue("nakshatraName blank for $code", panchang.nakshatraName.isNotBlank())
            assertTrue("yogaName blank for $code", panchang.yogaName.isNotBlank())
            assertTrue("karanaName blank for $code", panchang.karanaName.isNotBlank())
            assertTrue("moonRashiName blank for $code", panchang.moonRashiName.isNotBlank())
            assertTrue("sunRashiName blank for $code", panchang.sunRashiName.isNotBlank())
        }

        // Assamese must use authentic Assamese orthography (ৰ/ৱ) rather than Bengali (র/ব)
        val asNakshatra0 = PanchangLocalization.nakshatraName("as", 0) // অশ্বিনী (uses ৱ)
        val bnNakshatra0 = PanchangLocalization.nakshatraName("bn", 0) // অশ্বিনী (uses ব-ফলা)
        val asYoga1 = PanchangLocalization.yogaName("as", 1)           // প্ৰীতি (uses ৰ)
        val bnYoga1 = PanchangLocalization.yogaName("bn", 1)           // প্রীতি (uses র)
        assertTrue("Assamese Yoga should contain Assamese ৰ", asYoga1.contains('ৰ'))
        assertNotEquals("Assamese and Bengali yoga orthography should be distinct", bnYoga1, asYoga1)
        assertTrue(asNakshatra0.isNotBlank() && bnNakshatra0.isNotBlank())
    }

    @Test
    fun bcp47AndIso639NormalizationResolvesAllVariants() {
        assertEquals("hi", I18nLocaleManager.normalizeLanguageCode("hi-IN"))
        assertEquals("bn", I18nLocaleManager.normalizeLanguageCode("bn_BD"))
        assertEquals("te", I18nLocaleManager.normalizeLanguageCode("tel"))
        assertEquals("mr", I18nLocaleManager.normalizeLanguageCode("MR-in"))
        assertEquals("ta", I18nLocaleManager.normalizeLanguageCode("ta-SG"))
        assertEquals("ur", I18nLocaleManager.normalizeLanguageCode("ur-PK"))
        assertEquals("gu", I18nLocaleManager.normalizeLanguageCode("guj"))
        assertEquals("kn", I18nLocaleManager.normalizeLanguageCode("kn_IN"))
        assertEquals("or", I18nLocaleManager.normalizeLanguageCode("ory"))
        assertEquals("or", I18nLocaleManager.normalizeLanguageCode("or-IN"))
        assertEquals("ml", I18nLocaleManager.normalizeLanguageCode("mal"))
        assertEquals("pa", I18nLocaleManager.normalizeLanguageCode("pa-Guru-IN"))
        assertEquals("as", I18nLocaleManager.normalizeLanguageCode("as-IN"))
        assertEquals("en", I18nLocaleManager.normalizeLanguageCode("fr-FR"))
        assertEquals("en", I18nLocaleManager.normalizeLanguageCode(""))

        assertEquals("ta", I18nLocaleManager.resolveSystemLanguageCode(Locale.forLanguageTag("ta-IN")))
        assertEquals("ur", I18nLocaleManager.resolveSystemLanguageCode(Locale.forLanguageTag("ur-IN")))
        assertEquals("as", I18nLocaleManager.resolveSystemLanguageCode(Locale.forLanguageTag("as-IN")))
    }

    @Test
    fun formatterProducesLocalizedDigitsDatesPluralsAndRelativeDaysForAllTwelveLanguages() {
        requiredTwelveIsoCodes.forEach { code ->
            val lang = IndianLanguageRegistry.byCode(code)
            val nativeYear = I18nFormatter.formatDigits("2026", lang, useNativeNumerals = true)
            val latinYear = I18nFormatter.formatDigits("2026", lang, useNativeNumerals = false)
            assertEquals("2026", latinYear)
            assertNotEquals("Expected native numerals for $code", "2026", nativeYear)

            val fullDate = I18nFormatter.formatFullDate(
                year = 2026,
                monthOneBased = 8,
                day = 15,
                weekdayIndexZeroSun = 6,
                language = lang,
                useNativeNumerals = true
            )
            assertTrue("Full date should include native year for $code: $fullDate", fullDate.contains(nativeYear))

            val singular = I18nFormatter.formatHolidayCount(1, lang, useNativeNumerals = true)
            val plural = I18nFormatter.formatHolidayCount(5, lang, useNativeNumerals = true)
            assertFalse("Singular holiday count fell back to English for $code", singular.contains("holiday"))
            assertFalse("Plural holiday count fell back to English for $code", plural.contains("holidays"))

            val today = I18nFormatter.formatRelativeDays(0, lang, useNativeNumerals = true)
            val tomorrow = I18nFormatter.formatRelativeDays(1, lang, useNativeNumerals = true)
            val inThreeDays = I18nFormatter.formatRelativeDays(3, lang, useNativeNumerals = true)
            val twoDaysAgo = I18nFormatter.formatRelativeDays(-2, lang, useNativeNumerals = true)
            assertNotEquals("Today fell back to English for $code", "Today", today)
            assertNotEquals("Tomorrow fell back to English for $code", "Tomorrow", tomorrow)
            assertFalse("Future relative days fell back to English for $code", inThreeDays.contains("days"))
            assertFalse("Past relative days fell back to English for $code", twoDaysAgo.contains("ago"))
        }
    }

    @Test
    fun androidXmlResourceBundlesAndLocalesConfigExistForAllTwelveLanguages() {
        val projectRoot = listOf(File("."), File("..")).firstOrNull {
            File(it, "app/src/main/res/xml/locales_config.xml").exists()
        }
        val resDir = if (projectRoot != null) {
            File(projectRoot, "app/src/main/res")
        } else {
            File("src/main/res")
        }

        val localesConfig = File(resDir, "xml/locales_config.xml")
        assertTrue("locales_config.xml must exist", localesConfig.exists())
        val configXml = localesConfig.readText()
        requiredTwelveIsoCodes.forEach { code ->
            assertTrue(
                "locales_config.xml missing android:name=\"$code\"",
                configXml.contains("android:name=\"$code\"")
            )
            val stringsXml = File(resDir, "values-$code/strings.xml")
            assertTrue("Missing res/values-$code/strings.xml", stringsXml.exists())
            val content = stringsXml.readText()
            assertTrue("values-$code missing nav_calendar", content.contains("name=\"nav_calendar\""))
            assertTrue("values-$code missing panchang_tithi", content.contains("name=\"panchang_tithi\""))
            assertTrue("values-$code missing holidays_count plural", content.contains("name=\"holidays_count\""))
        }
    }
}
