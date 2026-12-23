package com.example

import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.panchang.DevotionalAartiEngine
import com.example.data.panchang.IcsCalendarExporter
import com.example.data.panchang.PersonalizedDayScoreEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartFeaturesAutoUpdateTest {

    @Test
    fun personalizedDayScoreComputesTarabalaChandrabalaAndBoundsScore() {
        val report = PersonalizedDayScoreEngine.computeForDate(
            year = 2026,
            monthOneBased = 10,
            day = 20,
            userRashi = VedicRashi.MESHA,
            userNakshatraIndex = 2,
            language = IndianLanguageRegistry.byCode("hi"),
            state = IndianState.MAHARASHTRA
        )

        assertTrue("Score should stay bounded in 15..99", report.score in 15..99)
        assertTrue("Tarabala index must be 1..9", report.tarabalaIndex in 1..9)
        assertTrue("Chandrabala house must be 1..12", report.chandrabalaHouse in 1..12)
        assertTrue(report.summaryGuidance.isNotBlank())
    }

    @Test
    fun icsExporterProducesValidRfc5545CalendarAndMonthlyMuhurats() {
        val lang = IndianLanguageRegistry.byCode("en")
        val holidays = HolidayDatabase.holidaysForMonth(2026, 10, IndianState.DELHI).take(5)

        val festivalsIcs = IcsCalendarExporter.buildFestivalsAndVratsIcs(
            year = 2026,
            monthFilterOneBased = null,
            state = IndianState.DELHI,
            language = lang,
            holidays = holidays,
            includeVrats = true
        )

        assertTrue(festivalsIcs.startsWith("BEGIN:VCALENDAR"))
        assertTrue(festivalsIcs.contains("VERSION:2.0"))
        assertTrue(festivalsIcs.contains("BEGIN:VEVENT"))
        assertTrue(festivalsIcs.contains("END:VCALENDAR"))

        val muhuratsIcs = IcsCalendarExporter.buildMonthlyMuhuratsIcs(
            year = 2026,
            monthOneBased = 4,
            state = IndianState.DELHI,
            language = lang,
            latitude = 28.6139,
            longitude = 77.2090,
            locationLabel = "New Delhi"
        )

        assertTrue(muhuratsIcs.contains("Abhijit Muhurat (Shubh)"))
        assertTrue(muhuratsIcs.contains("Rahu Kaal (Avoid New Starts)"))
    }

    @Test
    fun devotionalAartiEngineRecommendsDiwaliOrWeekdayTrackAutomatically() {
        val allTracks = DevotionalAartiEngine.TRACKS
        assertEquals(6, allTracks.size)
        allTracks.forEach { track ->
            assertTrue("Each devotional track must have verses", track.verses.isNotEmpty())
        }

        // Wednesday (2026-04-15 is Wednesday -> Ganesh Aarti recommended by weekday)
        val wednesdayTrack = DevotionalAartiEngine.recommendedTrackForDate(
            year = 2026,
            monthOneBased = 4,
            day = 15,
            todayHolidays = emptyList()
        )
        assertEquals("ganesh_aarti", wednesdayTrack.id)
    }
}
