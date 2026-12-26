package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.FestivalGreetingCatalog
import com.example.data.holidays.IndianState
import com.example.data.local.GuestCalendarStore
import com.example.localization.IndianLanguageRegistry
import com.example.notifications.PanchangAlarmEngine
import com.example.notifications.PanchangAlarmPreferences
import com.example.notifications.PanchangAlarmType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PanchangAlarmAndCardTest {

    private val istZone: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    @Test
    fun parseSingleTimeToMinutes_handlesStandardAndEdgeCases() {
        assertEquals(6 * 60 + 14, PanchangAlarmEngine.parseSingleTimeToMinutes("06:14 AM"))
        assertEquals(17 * 60 + 48, PanchangAlarmEngine.parseSingleTimeToMinutes("05:48 PM IST"))
        assertEquals(15, PanchangAlarmEngine.parseSingleTimeToMinutes("12:15 AM"))
        assertEquals(12 * 60 + 5, PanchangAlarmEngine.parseSingleTimeToMinutes("12:05 PM"))
        assertNull(PanchangAlarmEngine.parseSingleTimeToMinutes("invalid"))
        assertNull(PanchangAlarmEngine.parseSingleTimeToMinutes("25:99 AM"))
        assertNull(PanchangAlarmEngine.parseSingleTimeToMinutes(""))
    }

    @Test
    fun formatHourMinuteLabel_formatsTwelveHourClock() {
        assertEquals("12:05 AM", PanchangAlarmEngine.formatHourMinuteLabel(0, 5))
        assertEquals("6:30 AM", PanchangAlarmEngine.formatHourMinuteLabel(6, 30))
        assertEquals("12:30 PM", PanchangAlarmEngine.formatHourMinuteLabel(12, 30))
        assertEquals("8:00 PM", PanchangAlarmEngine.formatHourMinuteLabel(20, 0))
    }

    @Test
    fun computeUpcomingAlarms_schedulesAllEnabledCategoriesInFuture() {
        val nowCal = Calendar.getInstance(istZone).apply {
            set(2026, Calendar.DECEMBER, 23, 4, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val prefs = PanchangAlarmPreferences(
            dailyPanchangEnabled = true,
            dailyPanchangHour = 6,
            dailyPanchangMinute = 30,
            sunriseEnabled = true,
            sunsetEnabled = true,
            sunLeadMinutes = 10,
            vratFastEnabled = true,
            vratEveningBeforeEnabled = true,
            vratEveningHour = 20
        )

        val alarms = PanchangAlarmEngine.computeUpcomingAlarms(
            nowMillis = nowCal.timeInMillis,
            prefs = prefs,
            language = IndianLanguageRegistry.byCode("hi"),
            state = IndianState.MAHARASHTRA,
            timeZone = istZone
        )

        assertTrue("Expected alarms to be scheduled", alarms.isNotEmpty())
        assertTrue(alarms.all { it.triggerTimeMillis > nowCal.timeInMillis })
        assertTrue(alarms.any { it.type == PanchangAlarmType.DAILY_PANCHANG })
        assertTrue(alarms.any { it.type == PanchangAlarmType.SUNRISE })
        assertTrue(alarms.any { it.type == PanchangAlarmType.SUNSET })
        assertTrue(alarms.any { it.type == PanchangAlarmType.FESTIVAL_FAST })

        // Verify Hindi title localization is applied
        val sunrise = alarms.first { it.type == PanchangAlarmType.SUNRISE }
        assertTrue(sunrise.title.contains("सूर्योदय"))
    }

    @Test
    fun computeUpcomingAlarms_rollsDailySunAlarmsToTomorrowAfterSunset() {
        val nightCal = Calendar.getInstance(istZone).apply {
            set(2026, Calendar.DECEMBER, 23, 21, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val prefs = PanchangAlarmPreferences(
            dailyPanchangEnabled = true,
            dailyPanchangHour = 6,
            dailyPanchangMinute = 0,
            sunriseEnabled = true,
            sunsetEnabled = true,
            sunLeadMinutes = 15,
            vratFastEnabled = false,
            vratEveningBeforeEnabled = false
        )

        val alarms = PanchangAlarmEngine.computeUpcomingAlarms(
            nowMillis = nightCal.timeInMillis,
            prefs = prefs,
            language = IndianLanguageRegistry.byCode("en"),
            state = IndianState.DELHI,
            timeZone = istZone
        )

        assertEquals(3, alarms.size)
        alarms.forEach { alarm ->
            assertEquals("Tomorrow", alarm.badgeLabel)
            assertEquals("2026-12-24", alarm.dateIso)
            assertTrue(alarm.triggerTimeMillis > nightCal.timeInMillis)
        }
    }

    @Test
    fun computeUpcomingAlarms_returnsEmptyWhenAllCategoriesDisabled() {
        val prefs = PanchangAlarmPreferences(
            dailyPanchangEnabled = false,
            sunriseEnabled = false,
            sunsetEnabled = false,
            vratFastEnabled = false,
            vratEveningBeforeEnabled = false
        )
        val alarms = PanchangAlarmEngine.computeUpcomingAlarms(
            nowMillis = System.currentTimeMillis(),
            prefs = prefs,
            timeZone = istZone
        )
        assertTrue(alarms.isEmpty())
    }

    @Test
    fun guestCalendarStore_persistsPanchangAlarmPreferences() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = GuestCalendarStore(context)
        val updated = PanchangAlarmPreferences(
            dailyPanchangEnabled = false,
            dailyPanchangHour = 7,
            dailyPanchangMinute = 15,
            sunriseEnabled = true,
            sunsetEnabled = false,
            sunLeadMinutes = 30,
            vratFastEnabled = true,
            vratEveningBeforeEnabled = false,
            vratEveningHour = 19
        )
        store.savePanchangAlarmPreferences(updated)
        assertEquals(updated, store.getPanchangAlarmPreferences())
    }

    @Test
    fun greetingCatalog_customOccasionAndMotifs_produceCleanPrompts() {
        assertTrue(FestivalGreetingCatalog.quickArtworkMotifs.isNotEmpty())
        assertTrue(FestivalGreetingCatalog.customOccasionPresets.isNotEmpty())

        val prompt = FestivalGreetingCatalog.buildCustomOccasionPrompt(
            occasionTitle = "Griha Pravesh",
            artStyle = "Tanjore Gold",
            motifHint = "Brass Diyas & Rangoli"
        )
        assertNotNull(prompt)
        assertTrue(prompt.contains("Griha Pravesh"))
        assertTrue(prompt.contains("Tanjore Gold"))
        assertTrue(prompt.contains("Brass Diyas & Rangoli"))
        assertTrue(prompt.contains("no text", ignoreCase = true))
    }
}
