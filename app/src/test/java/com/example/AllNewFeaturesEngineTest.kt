package com.example

import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PilgrimageYatraCatalog
import com.example.data.holidays.YatraLiveStatus
import com.example.data.holidays.YatraRegion
import com.example.data.panchang.EraCalendarKind
import com.example.data.panchang.MultiEraDateConverterEngine
import com.example.data.panchang.VastuDirection
import com.example.data.panchang.VastuDishaShoolEngine
import com.example.data.panchang.VratCategory
import com.example.data.panchang.VratLiveStatus
import com.example.data.panchang.VratParanaTrackerEngine
import com.example.data.panchang.WatchPanchangCompanionEngine
import com.example.localization.IndianLanguageRegistry
import com.example.ui.DailyPanchangPosterExporter
import com.example.ui.SolarAzimuthCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class AllNewFeaturesEngineTest {

    @Test
    fun multiEraConverter_producesAll10CalendarsAndRoundTripsSolarSakaHijriNanakshahi() {
        val snap = MultiEraDateConverterEngine.convertFromGregorian(
            year = 2026,
            monthOneBased = 4,
            day = 14,
            language = IndianLanguageRegistry.byCode("en"),
            state = IndianState.ODISHA
        )

        assertEquals(EraCalendarKind.entries.size, snap.eras.size)
        assertEquals("2026-04-14", snap.gregorianIso)

        val bangabda = snap.eraEntry(EraCalendarKind.BANGABDA)
        assertEquals(1433, bangabda.year)
        assertEquals(1, bangabda.monthOneBased)

        val roundTripSaka = MultiEraDateConverterEngine.convertToGregorian(
            era = EraCalendarKind.SHAKA_SAMVAT,
            eraYear = snap.eraEntry(EraCalendarKind.SHAKA_SAMVAT).year,
            monthOneBased = snap.eraEntry(EraCalendarKind.SHAKA_SAMVAT).monthOneBased,
            day = snap.eraEntry(EraCalendarKind.SHAKA_SAMVAT).day
        )
        assertEquals(snap.gregorianIso, roundTripSaka.gregorianIso)

        val hijri = snap.eraEntry(EraCalendarKind.HIJRI_QAMARI)
        val roundTripHijri = MultiEraDateConverterEngine.convertToGregorian(
            era = EraCalendarKind.HIJRI_QAMARI,
            eraYear = hijri.year,
            monthOneBased = hijri.monthOneBased,
            day = hijri.day
        )
        assertEquals(snap.gregorianIso, roundTripHijri.gregorianIso)

        val nanakshahi = snap.eraEntry(EraCalendarKind.NANAKSHAHI)
        val roundTripNanakshahi = MultiEraDateConverterEngine.convertToGregorian(
            era = EraCalendarKind.NANAKSHAHI,
            eraYear = nanakshahi.year,
            monthOneBased = nanakshahi.monthOneBased,
            day = nanakshahi.day
        )
        assertEquals(snap.gregorianIso, roundTripNanakshahi.gregorianIso)
    }

    @Test
    fun vratParanaTracker_findsUpcomingVratsAndUpdatesLiveCountdowns() {
        val refCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.JULY)
            set(Calendar.DAY_OF_MONTH, 15)
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val windows = VratParanaTrackerEngine.buildUpcomingSchedule(
            fromYear = 2026,
            fromMonth = 7,
            fromDay = 15,
            daysToScan = 60,
            nowMillis = refCal.timeInMillis,
            language = IndianLanguageRegistry.byCode("hi"),
            state = IndianState.MAHARASHTRA
        )

        assertTrue("Expected upcoming Vrats within 60 days", windows.isNotEmpty())
        assertTrue(windows.any { it.category == VratCategory.EKADASHI })

        val first = windows.first()
        val midpoint = (first.fastStartMillis + first.paranaOrMoonriseMillis) / 2L
        val ticked = VratParanaTrackerEngine.recomputeCountdowns(listOf(first), nowMillis = midpoint).first()
        assertEquals(VratLiveStatus.ACTIVE_FAST_TODAY, ticked.liveStatus)
        assertTrue(ticked.remainingMillis > 0L)
        assertTrue(VratParanaTrackerEngine.formatCountdownDuration(3_725_000L).contains(":"))
    }

    @Test
    fun pilgrimageYatraCatalog_marksPuriRathYatraActiveAndFiltersByRegionAndSearch() {
        val activeJuly = PilgrimageYatraCatalog.resolveAllForDate(
            todayYear = 2026,
            todayMonth = 7,
            todayDay = 16
        )
        val rathYatra = activeJuly.firstOrNull { it.guide.id == "puri_rath_yatra_2026" }
        assertNotNull(rathYatra)
        assertEquals(YatraLiveStatus.ACTIVE_NOW, rathYatra?.liveStatus)

        val eastOnly = PilgrimageYatraCatalog.resolveAllForDate(
            todayYear = 2026,
            todayMonth = 7,
            todayDay = 16,
            regionFilter = YatraRegion.EAST_ODISHA_BENGAL,
            query = "Jagannath"
        )
        assertTrue(eastOnly.all { it.guide.region == YatraRegion.EAST_ODISHA_BENGAL })
        assertEquals("puri_rath_yatra_2026", eastOnly.first().guide.id)
    }

    @Test
    fun solarAzimuthAndVastuEngine_computesValidHorizonBearings() {
        val summerSolstice = SolarAzimuthCalculator.computeForDateAndLatitude(
            year = 2026,
            monthOneBased = 6,
            day = 21,
            latitudeDeg = 20.2961
        )
        assertTrue("Sunrise should be North of East in June", summerSolstice.sunriseAzimuthDeg in 55f..85f)
        assertTrue("Sunset should be in West sector", summerSolstice.sunsetAzimuthDeg in 270f..310f)
        assertEquals(VastuDirection.EAST, VastuDishaShoolEngine.directionForAzimuth(90f))
        assertEquals(VastuDirection.NORTH_EAST, VastuDishaShoolEngine.directionForAzimuth(45f))
    }

    @Test
    fun watchPanchangCompanionAndPosterCaption_produceCompleteLocalizedPayloads() {
        val lang = IndianLanguageRegistry.byCode("hi")
        val state = IndianState.UTTAR_PRADESH
        val snapshot = WatchPanchangCompanionEngine.buildLiveSnapshot(
            year = 2026,
            monthOneBased = 7,
            day = 16,
            nowHour24 = 10,
            nowMinute = 15,
            language = lang,
            state = state
        )
        assertTrue(snapshot.tithiBadge.isNotBlank())
        assertTrue(snapshot.activeChoghadiyaSlot.isNotBlank())
        assertTrue(snapshot.nextMuhuratCountdown.startsWith("in "))
        assertTrue(snapshot.watchTileBody.contains(snapshot.abhijitWindow))

        val panchang = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 7,
            day = 16,
            language = lang,
            state = state
        )
        val caption = DailyPanchangPosterExporter.buildShareCaption(
            panchang = panchang,
            language = lang,
            almanacName = "लाला रामस्वरूप",
            todayFestivals = emptyList<HolidayRecord>()
        )
        assertTrue(caption.contains(panchang.tithiName))
        assertTrue(caption.contains("Vikram Samvat"))
    }
}
