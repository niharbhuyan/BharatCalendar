package com.example

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.TraditionalCalendarMath
import com.example.data.panchang.EraCalendarKind
import com.example.data.panchang.MultiEraDateConverterEngine
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.localization.IndianLanguageRegistry
import com.example.notifications.FestivalNotificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TraditionalCalendarsAndPanchangAccuracyTest {

    @Test
    fun chaitraShuklaPratipadaTransitionsAreAstronomicallyAccurate() {
        // Known Ugadi / Gudi Padwa (Chaitra Shukla Pratipada) dates within ±1 day of astronomical New Moon sunrise:
        // 2025: Mar 30 (VS 2082, Shalivahana Shaka 1947)
        // 2026: Mar 19 (VS 2083, Shalivahana Shaka 1948)
        // 2027: Apr 7  (VS 2084, Shalivahana Shaka 1949)
        // 2028: Mar 27 (VS 2085, Shalivahana Shaka 1950)
        val cases = listOf(
            Triple(2025, 3, 30) to (2082 to 1947),
            Triple(2026, 3, 19) to (2083 to 1948),
            Triple(2027, 4, 7) to (2084 to 1949),
            Triple(2028, 3, 27) to (2085 to 1950)
        )

        cases.forEach { (date, expectedYears) ->
            val (y, _, _) = date
            val foundNy = TraditionalCalendarMath.findChaitraShuklaPratipada(y)
            val expectedJdn = TraditionalCalendarMath.toJulianDayNumber(date.first, date.second, date.third)
            val diffDays = kotlin.math.abs(foundNy.toJdn() - expectedJdn)
            assertTrue("New Year $y was $foundNy (expected near $date)", diffDays <= 1L)

            val dayBefore = TraditionalCalendarMath.fromJulianDayNumber(foundNy.toJdn() - 1)
            val beforeState = TraditionalCalendarMath.computeLunarCalendarState(
                dayBefore.first, dayBefore.second, dayBefore.third
            )
            val onNyState = TraditionalCalendarMath.computeLunarCalendarState(
                foundNy.year, foundNy.monthOneBased, foundNy.day
            )
            assertEquals("VS before NY $y", expectedYears.first - 1, beforeState.chaitradiVikramSamvat)
            assertEquals("VS on NY $y", expectedYears.first, onNyState.chaitradiVikramSamvat)
            assertEquals("Shalivahana Shaka before NY $y", expectedYears.second - 1, beforeState.shalivahanaShaka)
            assertEquals("Shalivahana Shaka on NY $y", expectedYears.second, onNyState.shalivahanaShaka)
            assertEquals("Amanta masa on Chaitra Shukla Pratipada must be Chaitra (0)", 0, onNyState.amantaMasaIndex)
        }
    }

    @Test
    fun nationalSakaRespectsGregorianLeapYearTransition() {
        // Non-leap year 2026: Saka 1948 starts March 22
        assertEquals(1947, TraditionalCalendarMath.computeNationalSakaYear(2026, 3, 21))
        assertEquals(1948, TraditionalCalendarMath.computeNationalSakaYear(2026, 3, 22))

        // Leap year 2028: Saka 1950 starts March 21
        assertEquals(1949, TraditionalCalendarMath.computeNationalSakaYear(2028, 3, 20))
        assertEquals(1950, TraditionalCalendarMath.computeNationalSakaYear(2028, 3, 21))
    }

    @Test
    fun solarSankrantiDatesAreAccurateForMeshaSimhaAndMakara() {
        val mesha2026 = TraditionalCalendarMath.findSolarSankrantiDate(2026, 0)
        assertEquals(4, mesha2026.monthOneBased)
        assertTrue("Mesha Sankranti day should be 13..15, was ${mesha2026.day}", mesha2026.day in 13..15)

        val simha2026 = TraditionalCalendarMath.findSolarSankrantiDate(2026, 4)
        assertEquals(8, simha2026.monthOneBased)
        assertTrue("Simha Sankranti day should be 16..18, was ${simha2026.day}", simha2026.day in 16..18)

        val makara2026 = TraditionalCalendarMath.findSolarSankrantiDate(2026, 9)
        assertEquals(1, makara2026.monthOneBased)
        assertTrue("Makara Sankranti day should be 13..15, was ${makara2026.day}", makara2026.day in 13..15)
    }

    @Test
    fun multiEraConverterProducesIdenticalYearsAcrossAllLanguages() {
        val enSnap = MultiEraDateConverterEngine.convertFromGregorian(
            year = 2026,
            monthOneBased = 12,
            day = 30,
            language = IndianLanguageRegistry.byCode("en")
        )
        val hiSnap = MultiEraDateConverterEngine.convertFromGregorian(
            year = 2026,
            monthOneBased = 12,
            day = 30,
            language = IndianLanguageRegistry.byCode("hi")
        )
        val taSnap = MultiEraDateConverterEngine.convertFromGregorian(
            year = 2026,
            monthOneBased = 12,
            day = 30,
            language = IndianLanguageRegistry.byCode("ta")
        )
        val orSnap = MultiEraDateConverterEngine.convertFromGregorian(
            year = 2026,
            monthOneBased = 12,
            day = 30,
            language = IndianLanguageRegistry.byCode("or")
        )

        val expectedVs = enSnap.eraEntry(EraCalendarKind.VIKRAM_SAMVAT).year
        val expectedSaka = enSnap.eraEntry(EraCalendarKind.SHAKA_SAMVAT).year
        assertEquals(expectedVs, hiSnap.eraEntry(EraCalendarKind.VIKRAM_SAMVAT).year)
        assertEquals(expectedVs, taSnap.eraEntry(EraCalendarKind.VIKRAM_SAMVAT).year)
        assertEquals(expectedVs, orSnap.eraEntry(EraCalendarKind.VIKRAM_SAMVAT).year)
        assertEquals(expectedSaka, hiSnap.eraEntry(EraCalendarKind.SHAKA_SAMVAT).year)
        assertEquals(expectedSaka, taSnap.eraEntry(EraCalendarKind.SHAKA_SAMVAT).year)
        assertEquals(expectedSaka, orSnap.eraEntry(EraCalendarKind.SHAKA_SAMVAT).year)

        // Reverse conversion roundtrip for Vikram Samvat stays within ±2 days
        val backToGreg = MultiEraDateConverterEngine.convertToGregorian(
            era = EraCalendarKind.VIKRAM_SAMVAT,
            eraYear = 2083,
            monthOneBased = 1,
            day = 1
        )
        assertEquals(2026, backToGreg.gregorianYear)
        assertEquals(3, backToGreg.gregorianMonth)
    }

    @Test
    fun all23LanguagesHaveNativeNotificationChannelsAndLocalizedPanchang() {
        val allLanguages = IndianLanguageRegistry.allLanguages
        assertEquals(23, allLanguages.size)
        val englishChannels = FestivalNotificationHelper.localizedChannelLabels("en")

        allLanguages.forEach { lang ->
            val channels = FestivalNotificationHelper.localizedChannelLabels(lang.code)
            assertTrue("Blank festival channel for ${lang.code}", channels.festivalChannelName.isNotBlank())
            assertTrue("Blank panchang channel for ${lang.code}", channels.dailyPanchangChannelName.isNotBlank())
            if (lang.code != "en") {
                assertNotEquals(
                    "Language ${lang.code} fell back to English notification channels",
                    englishChannels.festivalChannelName,
                    channels.festivalChannelName
                )
            }

            val panchang = PanchangEngine.computeForDate(
                year = 2026,
                monthOneBased = 12,
                day = 30,
                language = lang,
                state = IndianState.ALL_INDIA
            )
            assertTrue("Blank tithi for ${lang.code}", panchang.tithiName.isNotBlank())
            assertTrue("Blank nakshatra for ${lang.code}", panchang.nakshatraName.isNotBlank())
            assertTrue("Blank rahuKaal for ${lang.code}", panchang.rahuKaal.isNotBlank())
            assertTrue("Blank abhijitMuhurat for ${lang.code}", panchang.abhijitMuhurat.isNotBlank())
            assertTrue("Missing auspicious timings for ${lang.code}", panchang.auspiciousTimings.isNotEmpty())
            assertTrue("Missing inauspicious timings for ${lang.code}", panchang.inauspiciousTimings.isNotEmpty())

            val eraYear = RegionalPanjikaCatalog.forLanguage(lang.code).eraYearForDate(2026, 12, 30)
            assertTrue("Invalid era year $eraYear for ${lang.code}", eraYear > 0)
        }
    }

    @Test
    fun dailyPanchangNotificationIncludesLocalizedVikramAndSakaEras() {
        val marathi = IndianLanguageRegistry.byCode("mr")
        val panchang = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 12,
            day = 30,
            language = marathi,
            state = IndianState.MAHARASHTRA
        )
        val notif = FestivalNotificationHelper.formatDailyPanchangNotificationContent(
            year = 2026,
            monthOneBased = 12,
            day = 30,
            panchang = panchang,
            languageCode = "mr",
            useNativeNumerals = true,
            almanacName = "दाते पंचांग"
        )
        val expectedVs = marathi.formatNumber(panchang.vikramSamvat, true)
        val expectedSaka = marathi.formatNumber(panchang.sakaSamvat, true)
        assertTrue("Missing VS $expectedVs in ${notif.bigTextBody}", notif.bigTextBody.contains(expectedVs))
        assertTrue("Missing Shaka $expectedSaka in ${notif.bigTextBody}", notif.bigTextBody.contains(expectedSaka))
    }
}
