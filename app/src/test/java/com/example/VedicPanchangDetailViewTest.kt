package com.example

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangTimingKind
import com.example.data.holidays.VedicLimbNature
import com.example.data.holidays.VedicPanchangDetailCatalog
import com.example.data.holidays.VedicTithiGroup
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VedicPanchangDetailViewTest {

    @Test
    fun resolveFor_all23SupportedLanguages_returnsCompleteLocalizedVedicDetails() {
        val allLanguages = IndianLanguageRegistry.allLanguages
        assertEquals(23, allLanguages.size)

        val testDates = listOf(
            Triple(2026, 1, 14),  // Makar Sankranti / Pongal
            Triple(2026, 4, 19),  // Akshaya Tritiya
            Triple(2026, 8, 28),  // Onam / Shravana Purnima window
            Triple(2026, 11, 8)   // Diwali Amavasya window
        )

        for ((year, month, day) in testDates) {
            for (language in allLanguages) {
                val panchang = PanchangEngine.computeForDate(
                    year = year,
                    monthOneBased = month,
                    day = day,
                    language = language,
                    state = IndianState.ALL_INDIA
                )
                val detail = VedicPanchangDetailCatalog.resolveFor(panchang, language)

                assertEquals(language.code, detail.languageCode)
                assertTrue("Tithi group label blank for ${language.code}", detail.tithiGroupLabel.isNotBlank())
                assertTrue("Tithi deity blank for ${language.code}", detail.tithiDeityLabel.isNotBlank())
                assertTrue("Tithi guidance blank for ${language.code}", detail.tithiGuidance.isNotBlank())

                assertTrue("Nakshatra Gana label blank for ${language.code}", detail.nakshatraGanaLabel.isNotBlank())
                assertTrue("Nakshatra ruler blank for ${language.code}", detail.nakshatraRulerLabel.isNotBlank())
                assertTrue("Nakshatra guidance blank for ${language.code}", detail.nakshatraGuidance.isNotBlank())

                assertTrue("Yoga nature label blank for ${language.code}", detail.yogaNatureLabel.isNotBlank())
                assertTrue("Yoga guidance blank for ${language.code}", detail.yogaGuidance.isNotBlank())

                assertTrue("Karana type label blank for ${language.code}", detail.karanaTypeLabel.isNotBlank())
                assertTrue("Karana guidance blank for ${language.code}", detail.karanaGuidance.isNotBlank())

                assertNotNull("Rahu Kalam slot missing for ${language.code}", detail.rahuKaalSlot)
                assertNotNull("Rahu Kalam interval missing for ${language.code}", detail.rahuKaalInterval)
                val rahuInterval = detail.rahuKaalInterval!!
                assertEquals(PanchangTimingKind.RAHU_KAAL, rahuInterval.kind)
                assertFalse(rahuInterval.isAuspicious)
                assertTrue("Rahu Kalam duration should be positive", rahuInterval.durationMinutes > 30)
                assertTrue(
                    "Rahu Kalam should fall within sunrise..sunset",
                    rahuInterval.startMinute >= detail.sunriseMinute - 5 &&
                        rahuInterval.endMinute <= detail.sunsetMinute + 5
                )
                assertTrue("Rahu Kalam weekday rule blank for ${language.code}", detail.rahuKaalWeekdayRule.isNotBlank())

                assertEquals(8, detail.parsedAuspiciousIntervals.size)
                assertEquals(5, detail.parsedInauspiciousIntervals.size)

                val ui = detail.uiLabels
                assertTrue(ui.detailViewTitle.isNotBlank())
                assertTrue(ui.rahuKalamSpotlightTitle.isNotBlank())
                assertTrue(ui.rahuKalamAvoidNote.isNotBlank())
                assertTrue(ui.daylightTimelineTitle.isNotBlank())
                assertTrue(ui.filterAllTimings.isNotBlank())
                assertTrue(ui.filterAuspiciousOnly.isNotBlank())
                assertTrue(ui.filterInauspiciousOnly.isNotBlank())
            }
        }
    }

    @Test
    fun resolveFor_acrossFullLunarMonth_coversTithiGroupsVishtiBhadraAndCautionYogas() {
        val hindi = IndianLanguageRegistry.allLanguages.first { it.code == "hi" }
        val observedTithiGroups = mutableSetOf<VedicTithiGroup>()
        val observedYogaNatures = mutableSetOf<VedicLimbNature>()
        var observedVishtiBhadra = false

        for (day in 1..30) {
            val panchang = PanchangEngine.computeForDate(
                year = 2026,
                monthOneBased = 5,
                day = day,
                language = hindi,
                state = IndianState.UTTAR_PRADESH
            )
            val detail = VedicPanchangDetailCatalog.resolveFor(panchang, hindi)
            observedTithiGroups.add(detail.tithiGroup)
            observedYogaNatures.add(detail.yogaNature)
            if (detail.isVishtiBhadra) {
                observedVishtiBhadra = true
                assertEquals(VedicLimbNature.ASHUBH_CAUTION, detail.karanaNature)
            }
        }

        assertEquals(5, observedTithiGroups.size)
        assertTrue(observedYogaNatures.contains(VedicLimbNature.SHUBH))
        assertTrue(observedYogaNatures.contains(VedicLimbNature.ASHUBH_CAUTION))
        assertTrue("Expected Vishti (Bhadra) Karana at least once in a 30-day lunar cycle", observedVishtiBhadra)
    }
}
