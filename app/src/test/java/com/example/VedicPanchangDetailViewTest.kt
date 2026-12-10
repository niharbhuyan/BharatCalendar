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

    @Test
    fun selectedDateSelection_dynamicallyUpdatesTithiNakshatraYogaAndKarana() {
        val en = IndianLanguageRegistry.byCode("en")
        val dayOne = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 10,
            day = 15,
            language = en,
            state = IndianState.UTTAR_PRADESH,
            latitude = 25.3176,
            longitude = 82.9739,
            locationLabel = "Varanasi"
        )
        val dayTwo = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 10,
            day = 16,
            language = en,
            state = IndianState.UTTAR_PRADESH,
            latitude = 25.3176,
            longitude = 82.9739,
            locationLabel = "Varanasi"
        )

        assertEquals("2026-10-15", dayOne.dateIso)
        assertEquals("2026-10-16", dayTwo.dateIso)
        assertTrue(dayOne.tithiName != dayTwo.tithiName || dayOne.tithiNumber != dayTwo.tithiNumber)
        assertTrue(dayOne.nakshatraName != dayTwo.nakshatraName || dayOne.nakshatraPada != dayTwo.nakshatraPada)
        assertTrue(dayOne.yogaName != dayTwo.yogaName || dayOne.yogaIndex != dayTwo.yogaIndex)
        assertTrue(dayOne.karanaName != dayTwo.karanaName || dayOne.karanaIndex != dayTwo.karanaIndex)

        assertTrue(dayTwo.tithiEndTimeIst.isNotBlank() && dayTwo.nextTithiName.isNotBlank())
        assertTrue(dayTwo.nakshatraEndTimeIst.isNotBlank() && dayTwo.nextNakshatraName.isNotBlank())
        assertTrue(dayTwo.yogaEndTimeIst.isNotBlank() && dayTwo.nextYogaName.isNotBlank())
        assertTrue(dayTwo.karanaEndTimeIst.isNotBlank() && dayTwo.nextKaranaName.isNotBlank())
        assertTrue(dayTwo.nakshatraPada in 1..4)
    }

    @Test
    fun tithiDeityLabels_usePureNativeScriptForMalayalamAndPunjabi() {
        val ml = IndianLanguageRegistry.byCode("ml")
        val pa = IndianLanguageRegistry.byCode("pa")

        for (day in 1..30) {
            val mlPanchang = PanchangEngine.computeForDate(2026, 7, day, ml, IndianState.KERALA)
            val mlDetail = VedicPanchangDetailCatalog.resolveFor(mlPanchang, ml)
            assertFalse(
                "Malayalam deity must not contain Kannada characters: ${mlDetail.tithiDeityLabel}",
                mlDetail.tithiDeityLabel.any { it in '\u0C80'..'\u0CFF' }
            )

            val paPanchang = PanchangEngine.computeForDate(2026, 7, day, pa, IndianState.PUNJAB)
            val paDetail = VedicPanchangDetailCatalog.resolveFor(paPanchang, pa)
            assertFalse(
                "Punjabi deity must not contain Bengali characters: ${paDetail.tithiDeityLabel}",
                paDetail.tithiDeityLabel.any { it in '\u0980'..'\u09FF' }
            )
        }
    }

    @Test
    fun parseDailyPanchangJson_extractsAllFourLimbsForArbitrarySelectedDate() {
        val sampleJson = """
            {
              "tithi": "Shukla Ekadashi upto 08:42 PM",
              "paksha": "Shukla Paksha",
              "nakshatra": "Shravana upto 11:15 PM",
              "yoga": "Siddha Yoga",
              "karana": "Vanija Karana",
              "hinduMasa": "Kartika",
              "sunriseTime": "06:28 AM",
              "sunsetTime": "05:34 PM",
              "abhijitMuhurat": "11:39 AM - 12:23 PM",
              "rahuKaal": "01:28 PM - 02:51 PM",
              "aiInsight": "Auspicious Prabodhini Ekadashi observance."
            }
        """.trimIndent()

        val parsed = com.example.data.ai.BharatAiService.parseDailyPanchangJson(
            jsonText = sampleJson,
            dateIso = "2026-11-20",
            languageCode = "en",
            stateName = "Maharashtra",
            locationLabel = "Pune, Maharashtra",
            almanacName = "Date Panchang"
        )

        assertEquals("2026-11-20", parsed.dateIso)
        assertTrue(parsed.tithi.contains("Ekadashi"))
        assertTrue(parsed.nakshatra.contains("Shravana"))
        assertTrue(parsed.yoga.contains("Siddha"))
        assertTrue(parsed.karana.contains("Vanija"))
        assertEquals("Kartika", parsed.hinduMasa)
    }
}

