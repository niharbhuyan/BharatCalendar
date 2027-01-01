package com.example

import com.example.data.holidays.IndianState
import com.example.data.panchang.BrahmaMuhurtaStatus
import com.example.data.panchang.ChoghadiyaHoraEngine
import com.example.data.panchang.LiveMuhuratCountdownEngine
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LiveChoghadiyaBrahmaCountdownTest {

    private val istZone: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")
    private val english = IndianLanguageRegistry.byCode("en")

    private fun istMillis(year: Int, monthOneBased: Int, day: Int, hour: Int, minute: Int, second: Int): Long {
        return Calendar.getInstance(istZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun middaySnapshotComputesSecondLevelChoghadiyaAndTomorrowBrahmaMuhurta() {
        val t0 = istMillis(2026, 12, 26, 11, 15, 20)
        val t1 = t0 + 1_000L

        val snap0 = LiveMuhuratCountdownEngine.computeLiveSnapshot(
            nowMillis = t0,
            state = IndianState.DELHI,
            language = english,
            timeZone = istZone
        )
        val snap1 = LiveMuhuratCountdownEngine.computeLiveSnapshot(
            nowMillis = t1,
            state = IndianState.DELHI,
            language = english,
            timeZone = istZone
        )

        assertTrue(snap0.choghadiya.isDaytime)
        assertTrue(snap0.choghadiya.remainingSeconds > 0)
        assertEquals(snap0.choghadiya.remainingSeconds - 1, snap1.choghadiya.remainingSeconds)
        assertTrue(snap0.choghadiya.progressFraction in 0f..1f)
        assertEquals(8, snap0.choghadiya.countdownLabel.length) // HH:MM:SS
        assertNotNull(snap0.choghadiya.nextShubhSlot)
        assertTrue((snap0.choghadiya.nextShubhStartsInSeconds ?: 0) > 0)

        assertEquals(BrahmaMuhurtaStatus.UPCOMING_TOMORROW, snap0.brahmaMuhurta.status)
        assertFalse(snap0.brahmaMuhurta.isActiveNow)
        assertEquals(
            snap0.brahmaMuhurta.remainingOrUntilSeconds - 1,
            snap1.brahmaMuhurta.remainingOrUntilSeconds
        )
    }

    @Test
    fun activeBrahmaMuhurtaPreDawnUsesPreviousVedicNightChoghadiyaAndActiveProgress() {
        val baseReport = ChoghadiyaHoraEngine.computeDayReport(
            year = 2026,
            monthOneBased = 12,
            day = 26,
            state = IndianState.MAHARASHTRA,
            language = english,
            isTodayDate = false
        )
        val brahmaMidMin = baseReport.sunriseMinutes - 72 // exact midpoint of 96..48m pre-sunrise
        val tActive = istMillis(2026, 12, 26, brahmaMidMin / 60, brahmaMidMin % 60, 15)

        val snap = LiveMuhuratCountdownEngine.computeLiveSnapshot(
            nowMillis = tActive,
            state = IndianState.MAHARASHTRA,
            language = english,
            timeZone = istZone
        )

        assertEquals(BrahmaMuhurtaStatus.ACTIVE_NOW, snap.brahmaMuhurta.status)
        assertTrue(snap.brahmaMuhurta.isActiveNow)
        assertTrue(
            "Expected active progress between 0 and 1, got ${snap.brahmaMuhurta.progressFraction}",
            snap.brahmaMuhurta.progressFraction in 0.25f..0.75f
        )
        assertTrue(snap.brahmaMuhurta.remainingOrUntilSeconds in 1_000..1_800)

        // Pre-sunrise belongs to previous Vedic day's Night Choghadiyas
        assertFalse(snap.choghadiya.isDaytime)
        assertEquals(25, snap.vedicDayReport.day)
        assertNotNull(snap.choghadiya.nextShubhSlot)
    }

    @Test
    fun earlyMorningBeforeBrahmaMuhurtaCountsDownToTodayStart() {
        val tPre = istMillis(2026, 12, 26, 2, 10, 0)
        val snap = LiveMuhuratCountdownEngine.computeLiveSnapshot(
            nowMillis = tPre,
            state = IndianState.DELHI,
            language = english,
            timeZone = istZone
        )

        assertEquals(BrahmaMuhurtaStatus.UPCOMING_TODAY, snap.brahmaMuhurta.status)
        assertFalse(snap.brahmaMuhurta.isActiveNow)
        assertTrue(snap.brahmaMuhurta.remainingOrUntilSeconds in 3_000..18_000)
        assertFalse(snap.choghadiya.isDaytime)
    }

    @Test
    fun regionalCoordinatesShiftBrahmaMuhurtaAndChoghadiyaWindow() {
        val tMorning = istMillis(2026, 12, 26, 4, 45, 0)
        val guwahati = LiveMuhuratCountdownEngine.computeLiveSnapshot(
            nowMillis = tMorning,
            state = IndianState.ASSAM,
            latitude = 26.1445,
            longitude = 91.7362,
            locationLabel = "Guwahati, Assam",
            language = english,
            timeZone = istZone
        )
        val ahmedabad = LiveMuhuratCountdownEngine.computeLiveSnapshot(
            nowMillis = tMorning,
            state = IndianState.GUJARAT,
            latitude = 23.0225,
            longitude = 72.5714,
            locationLabel = "Ahmedabad, Gujarat",
            language = english,
            timeZone = istZone
        )

        assertNotEquals(
            guwahati.brahmaMuhurta.timeWindowLabel,
            ahmedabad.brahmaMuhurta.timeWindowLabel
        )
        assertEquals("Guwahati, Assam", guwahati.locationLabel)
        assertEquals("Ahmedabad, Gujarat", ahmedabad.locationLabel)
    }
}
