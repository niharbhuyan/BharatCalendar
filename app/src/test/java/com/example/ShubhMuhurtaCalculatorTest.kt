package com.example

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.MuhuratGrade
import com.example.data.panchang.MuhuratTimePreference
import com.example.data.panchang.ShubhMuhurtaCalculatorEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ShubhMuhurtaCalculatorTest {

    @Test
    fun calculatesRankedMuhuratsForWeddingHousewarmingAndBusinessOpenings() {
        val lang = IndianLanguageRegistry.byCode("en")
        ShubhMuhurtaCalculatorEngine.PRIMARY_CEREMONIES.forEach { ceremony ->
            val results = ShubhMuhurtaCalculatorEngine.calculateMuhurats(
                startYear = 2026,
                startMonth = 12,
                startDay = 8,
                ceremony = ceremony,
                language = lang,
                state = IndianState.MAHARASHTRA,
                daysToScan = 45,
                maxResults = 8
            )
            assertTrue("Expected non-empty Muhurat results for $ceremony", results.isNotEmpty())
            results.forEach { r ->
                assertEquals(ceremony, r.ceremony)
                assertTrue(r.score in 15..99)
                assertEquals(MuhuratGrade.fromScore(r.score), r.grade)
                assertTrue("Expected intraday auspicious slots for ${r.dateIso}", r.auspiciousSlots.isNotEmpty())
                assertTrue(r.ruleBreakdowns.size >= 5)
            }
            // Verify descending score ordering
            for (i in 0 until results.lastIndex) {
                assertTrue(results[i].score >= results[i + 1].score)
            }
        }
    }

    @Test
    fun intradayAuspiciousSlotsStrictlyExcludeRahuYamagandaAndGulikaKaal() {
        val lang = IndianLanguageRegistry.byCode("en")
        for (day in 8..18) {
            val panchang = PanchangEngine.computeForDate(
                year = 2026,
                monthOneBased = 12,
                day = day,
                language = lang,
                state = IndianState.DELHI
            )
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, 2026)
                set(Calendar.MONTH, Calendar.DECEMBER)
                set(Calendar.DAY_OF_MONTH, day)
            }
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            val avoidIntervals = listOfNotNull(
                ShubhMuhurtaCalculatorEngine.parseRangeIstMinutes(panchang.rahuKaal),
                ShubhMuhurtaCalculatorEngine.parseRangeIstMinutes(panchang.yamagandaKaal),
                ShubhMuhurtaCalculatorEngine.parseRangeIstMinutes(panchang.gulikaKaal)
            )
            assertEquals(3, avoidIntervals.size)

            val slots = ShubhMuhurtaCalculatorEngine.computeAuspiciousIntradaySlots(
                panchang = panchang,
                dayOfWeek = dow,
                ceremony = MuhuratCeremony.GRIHA_PRAVESH,
                timePreference = MuhuratTimePreference.ANY
            )
            slots.filter { it.timeBucket != MuhuratTimePreference.NIGHT }.forEach { slot ->
                avoidIntervals.forEach { (aStart, aEnd) ->
                    val overlaps = slot.startMinIst < aEnd && slot.endMinIst > aStart
                    assertFalse(
                        "Slot ${slot.timeRangeLabel} overlapped Kaal [$aStart, $aEnd) on day $day",
                        overlaps
                    )
                }
            }
        }
    }

    @Test
    fun intervalSubtractionSplitsAroundInauspiciousBlockCleanly() {
        val remaining = ShubhMuhurtaCalculatorEngine.subtractIntervals(
            start = 540, // 09:00 AM
            end = 720,   // 12:00 PM
            avoidList = listOf(600 to 645) // 10:00 AM - 10:45 AM
        )
        assertEquals(listOf(540 to 600, 645 to 720), remaining)
    }

    @Test
    fun locationCoordinatesShiftSunriseAndAuspiciousSlotTimings() {
        val lang = IndianLanguageRegistry.byCode("en")
        val mumbai = ShubhMuhurtaCalculatorEngine.calculateMuhurats(
            startYear = 2026,
            startMonth = 12,
            startDay = 10,
            ceremony = MuhuratCeremony.BUSINESS_LAUNCH,
            language = lang,
            state = IndianState.MAHARASHTRA,
            latitude = 19.0760,
            longitude = 72.8777,
            locationLabel = "Mumbai",
            daysToScan = 14
        ).first()

        val guwahati = ShubhMuhurtaCalculatorEngine.calculateMuhurats(
            startYear = 2026,
            startMonth = 12,
            startDay = 10,
            ceremony = MuhuratCeremony.BUSINESS_LAUNCH,
            language = lang,
            state = IndianState.ASSAM,
            latitude = 26.1445,
            longitude = 91.7362,
            locationLabel = "Guwahati",
            daysToScan = 14
        ).first()

        assertNotEquals(mumbai.sunriseTime, guwahati.sunriseTime)
        assertNotEquals(mumbai.avoidRahuKaal, guwahati.avoidRahuKaal)
        assertTrue(mumbai.regionalAlmanacNote.contains("Mumbai"))
        assertTrue(guwahati.regionalAlmanacNote.contains("Guwahati"))
    }

    @Test
    fun personalMatchIncludesTaraAndChandraBalaBreakdown() {
        val lang = IndianLanguageRegistry.byCode("hi")
        val withoutMatch = ShubhMuhurtaCalculatorEngine.calculateMuhurats(
            startYear = 2026,
            startMonth = 12,
            startDay = 8,
            ceremony = MuhuratCeremony.GRIHA_PRAVESH,
            language = lang,
            state = IndianState.UTTAR_PRADESH,
            includePersonalMatch = false
        ).first()
        assertNull(withoutMatch.personalAlignmentNote)

        val withMatch = ShubhMuhurtaCalculatorEngine.calculateMuhurats(
            startYear = 2026,
            startMonth = 12,
            startDay = 8,
            ceremony = MuhuratCeremony.GRIHA_PRAVESH,
            language = lang,
            state = IndianState.UTTAR_PRADESH,
            includePersonalMatch = true,
            userRashi = VedicRashi.VRISHABHA,
            userNakshatraIndex = 3
        ).first()
        assertNotNull(withMatch.personalAlignmentNote)
        assertTrue(withMatch.ruleBreakdowns.any { it.criterion == "Personal Tara & Chandra Bala" })
    }

    @Test
    fun timePreferenceFilterRestrictsIntradayBuckets() {
        val lang = IndianLanguageRegistry.byCode("en")
        val morningResults = ShubhMuhurtaCalculatorEngine.calculateMuhurats(
            startYear = 2026,
            startMonth = 12,
            startDay = 8,
            ceremony = MuhuratCeremony.GRIHA_PRAVESH,
            language = lang,
            state = IndianState.ODISHA,
            timePreference = MuhuratTimePreference.MORNING,
            daysToScan = 30
        )
        assertTrue(morningResults.isNotEmpty())
        morningResults.forEach { result ->
            assertTrue(result.auspiciousSlots.all { it.timeBucket == MuhuratTimePreference.MORNING })
        }
    }
}
