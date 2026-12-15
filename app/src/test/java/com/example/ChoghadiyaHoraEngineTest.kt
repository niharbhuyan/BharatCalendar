package com.example

import com.example.data.holidays.IndianState
import com.example.data.panchang.ChoghadiyaHoraEngine
import com.example.data.panchang.ChoghadiyaNature
import com.example.data.panchang.DailyPlanningActivity
import com.example.data.panchang.Navagraha
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChoghadiyaHoraEngineTest {

    private val english = IndianLanguageRegistry.byCode("en")

    @Test
    fun computeDayReportGenerates16Choghadiyas24HorasAnd24HourlyPlannerSlots() {
        // 2026-12-12 is a Saturday (Shanivara -> Saturn weekday lord)
        val report = ChoghadiyaHoraEngine.computeDayReport(
            year = 2026,
            monthOneBased = 12,
            day = 12,
            state = IndianState.DELHI,
            language = english,
            nowMinutesFromMidnight = 10 * 60 + 15,
            isTodayDate = true
        )

        assertEquals("2026-12-12", report.dateIso)
        assertEquals(Navagraha.SHANI, report.weekdayLord)
        assertEquals(8, report.dayChoghadiyas.size)
        assertEquals(8, report.nightChoghadiyas.size)
        assertEquals(12, report.dayHoras.size)
        assertEquals(12, report.nightHoras.size)
        assertEquals(24, report.hourlyPlanner.size)

        // Saturday's 1st Day Choghadiya is Kaal, 1st Night Choghadiya is Labh
        assertEquals(ChoghadiyaNature.KAAL, report.dayChoghadiyas.first().nature)
        assertEquals(ChoghadiyaNature.LABH, report.nightChoghadiyas.first().nature)

        // Saturday's 1st Day Hora is Saturn, 2nd is Jupiter, 3rd is Mars (Chaldean sequence)
        assertEquals(Navagraha.SHANI, report.dayHoras[0].planet)
        assertEquals(Navagraha.GURU, report.dayHoras[1].planet)
        assertEquals(Navagraha.MANGALA, report.dayHoras[2].planet)
        assertEquals(Navagraha.SURYA, report.dayHoras[3].planet)

        // Live active slots detected at 10:15 AM
        assertNotNull(report.activeChoghadiya)
        assertNotNull(report.activeHora)
        assertTrue(report.hourlyPlanner[10].isCurrentHour)
    }

    @Test
    fun hourlyPlannerScoresAndActivityFiltersProduceValidRankedWindows() {
        // 2026-12-10 is a Thursday (Guruvara -> Jupiter lord, Shubh opening Choghadiya)
        val report = ChoghadiyaHoraEngine.computeDayReport(
            year = 2026,
            monthOneBased = 12,
            day = 10,
            state = IndianState.MAHARASHTRA,
            language = english,
            isTodayDate = false
        )

        assertEquals(Navagraha.GURU, report.weekdayLord)
        assertEquals(ChoghadiyaNature.SHUBH, report.dayChoghadiyas.first().nature)
        assertEquals(Navagraha.GURU, report.dayHoras.first().planet)

        report.hourlyPlanner.forEachIndexed { idx, slot ->
            assertEquals(idx, slot.hour24)
            assertTrue("Score out of range: ${slot.score}", slot.score in 5..100)
            assertTrue(slot.plannerTip.isNotBlank())
        }

        val topFinance = report.topWindowsFor(DailyPlanningActivity.FINANCE, limit = 4)
        assertEquals(4, topFinance.size)
        assertTrue(topFinance.any { it.score >= 60 })
    }

    @Test
    fun timeParserAndFormatterRoundTripCleanly() {
        assertEquals(6 * 60 + 45, ChoghadiyaHoraEngine.parseTimeToMinutes("06:45 AM", 360))
        assertEquals(18 * 60 + 12, ChoghadiyaHoraEngine.parseTimeToMinutes("06:12 PM", 1080))
        assertEquals("06:45 AM", ChoghadiyaHoraEngine.formatClockMinutes(6 * 60 + 45))
        assertEquals("06:12 PM", ChoghadiyaHoraEngine.formatClockMinutes(18 * 60 + 12))
    }
}
