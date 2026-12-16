package com.example

import com.example.data.holidays.IndianState
import com.example.data.panchang.ChoghadiyaHoraEngine
import com.example.data.panchang.ChoghadiyaNature
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChoghadiyaTimingCalculatorTest {

    @Test
    fun allSevenWeekdaysProduceContiguousDayAndNightChoghadiyas() {
        // 2026-04-12 is Sunday through 2026-04-18 Saturday
        for (day in 12..18) {
            val report = ChoghadiyaHoraEngine.computeDayReport(
                year = 2026,
                monthOneBased = 4,
                day = day,
                state = IndianState.DELHI,
                latitude = 28.6139,
                longitude = 77.2090,
                locationLabel = "New Delhi",
                language = IndianLanguageRegistry.byCode("en"),
                nowMinutesFromMidnight = 10 * 60,
                isTodayDate = false
            )

            assertEquals("Expected 8 daytime Choghadiyas for day $day", 8, report.dayChoghadiyas.size)
            assertEquals("Expected 8 nighttime Choghadiyas for day $day", 8, report.nightChoghadiyas.size)
            assertEquals(16, report.allChoghadiyas.size)
            assertEquals(16, report.auspiciousChoghadiyaCount + report.inauspiciousChoghadiyaCount)

            // Contiguous Sunrise -> Sunset -> Next Sunrise coverage
            assertEquals(report.sunriseMinutes, report.dayChoghadiyas.first().startMinutesFromMidnight)
            assertEquals(report.sunsetMinutes, report.dayChoghadiyas.last().endMinutesFromMidnight)
            assertEquals(report.sunsetMinutes, report.nightChoghadiyas.first().startMinutesFromMidnight)
            assertTrue(report.nightChoghadiyas.last().endMinutesFromMidnight > 24 * 60)

            for (i in 0 until 7) {
                assertEquals(
                    report.dayChoghadiyas[i].endMinutesFromMidnight,
                    report.dayChoghadiyas[i + 1].startMinutesFromMidnight
                )
                assertEquals(
                    report.nightChoghadiyas[i].endMinutesFromMidnight,
                    report.nightChoghadiyas[i + 1].startMinutesFromMidnight
                )
            }
        }
    }

    @Test
    fun auspiciousAndInauspiciousDayNightMuhuratsArePopulated() {
        val report = ChoghadiyaHoraEngine.computeDayReport(
            year = 2026,
            monthOneBased = 10,
            day = 20,
            state = IndianState.MAHARASHTRA,
            latitude = 19.0760,
            longitude = 72.8777,
            locationLabel = "Mumbai",
            language = IndianLanguageRegistry.byCode("en"),
            nowMinutesFromMidnight = 11 * 60,
            isTodayDate = false
        )

        val auspiciousIds = report.auspiciousMuhurats.map { it.id }.toSet()
        assertTrue(auspiciousIds.contains("brahma_muhurat"))
        assertTrue(auspiciousIds.contains("abhijit_muhurat"))
        assertTrue(auspiciousIds.contains("godhuli_muhurat"))
        assertTrue(auspiciousIds.contains("nishita_muhurat"))
        assertTrue(report.auspiciousMuhurats.all { it.isAuspicious && it.timeWindowLabel.isNotBlank() })

        val inauspiciousIds = report.inauspiciousMuhurats.map { it.id }.toSet()
        assertTrue(inauspiciousIds.contains("rahu_kaal"))
        assertTrue(inauspiciousIds.contains("yamaganda_kaal"))
        assertTrue(inauspiciousIds.contains("gulika_kaal"))
        assertTrue(inauspiciousIds.contains("kaal_ratri"))
        assertTrue(report.inauspiciousMuhurats.all { !it.isAuspicious && it.timeWindowLabel.isNotBlank() })

        assertTrue(report.brahmaMuhuratLabel.isNotBlank())
        assertTrue(report.abhijitLabel.isNotBlank())
        assertTrue(report.rahuKaalLabel.isNotBlank())
        assertTrue(report.yamagandaLabel.isNotBlank())
        assertTrue(report.gulikaKaalLabel.isNotBlank())
        assertTrue(report.nishitaMuhuratLabel.isNotBlank())
    }

    @Test
    fun lookupAtClockMinuteHandlesDayNightRahuKaalAndPostMidnight() {
        val report = ChoghadiyaHoraEngine.computeDayReport(
            year = 2026,
            monthOneBased = 4,
            day = 12, // Sunday: Day Choghadiya starts with Udveg, Char, Labh, Amrit, Kaal, Shubh, Rog, Udveg
            state = IndianState.DELHI,
            latitude = 28.6139,
            longitude = 77.2090,
            locationLabel = "New Delhi",
            language = IndianLanguageRegistry.byCode("en"),
            nowMinutesFromMidnight = 12 * 60,
            isTodayDate = false
        )

        // Check Rahu Kaal midpoint -> must be marked Inauspicious (not recommended)
        val rahuWindow = report.inauspiciousMuhurats.first { it.id == "rahu_kaal" }
        val rahuMid = ((rahuWindow.startMinutesFromMidnight + rahuWindow.endMinutesFromMidnight) / 2) % (24 * 60)
        val rahuLookup = report.lookupAtClockMinute(rahuMid)
        assertFalse("Rahu Kaal midpoint should not be recommended", rahuLookup.isRecommended)
        assertTrue(rahuLookup.overlappingMuhurats.any { it.id == "rahu_kaal" })
        assertTrue(rahuLookup.isDaytime)

        // Check Amrit daytime slot -> must be recommended unless overlapping an inauspicious Muhurat
        val amritDay = report.dayChoghadiyas.first { it.nature == ChoghadiyaNature.AMRIT }
        val amritMid = (amritDay.startMinutesFromMidnight + amritDay.endMinutesFromMidnight) / 2
        val amritLookup = report.lookupAtClockMinute(amritMid)
        assertEquals(ChoghadiyaNature.AMRIT, amritLookup.choghadiya.nature)
        assertTrue(amritLookup.isDaytime)

        // Check post-midnight time (01:30 AM = 90 min) -> must resolve to a Night Choghadiya slot
        val lateNightLookup = report.lookupAtClockMinute(90)
        assertFalse("01:30 AM must be nighttime", lateNightLookup.isDaytime)
        assertFalse("01:30 AM slot must be a Night Choghadiya", lateNightLookup.choghadiya.isDaytime)
        assertTrue(lateNightLookup.formattedQueryTime.contains("AM"))
    }
}
