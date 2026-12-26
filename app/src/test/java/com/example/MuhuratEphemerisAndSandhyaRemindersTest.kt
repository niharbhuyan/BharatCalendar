package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.holidays.IndianState
import com.example.data.local.GuestCalendarStore
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.ShubhMuhurtaCalculatorEngine
import com.example.localization.IndianLanguageRegistry
import com.example.notifications.PanchangAlarmEngine
import com.example.notifications.PanchangAlarmPreferences
import com.example.notifications.PanchangAlarmType
import org.junit.Assert.assertEquals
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
class MuhuratEphemerisAndSandhyaRemindersTest {

    private val istZone: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    @Test
    fun primaryCeremonies_coverGrihaPraveshVehiclePurchaseAndMarriage() {
        val core = ShubhMuhurtaCalculatorEngine.PRIMARY_CEREMONIES
        assertTrue(core.contains(MuhuratCeremony.GRIHA_PRAVESH))
        assertTrue(core.contains(MuhuratCeremony.VEHICLE_PURCHASE))
        assertTrue(core.contains(MuhuratCeremony.VIVAH))
    }

    @Test
    fun muhuratFinder_includesVedicEphemerisGrahaShuddhiAndVehicleGuidance() {
        val en = IndianLanguageRegistry.byCode("en")
        val results = ShubhMuhurtaCalculatorEngine.calculateMuhurats(
            startYear = 2026,
            startMonth = 12,
            startDay = 26,
            ceremony = MuhuratCeremony.VEHICLE_PURCHASE,
            language = en,
            state = IndianState.MAHARASHTRA,
            daysToScan = 30
        )
        assertTrue(results.isNotEmpty())
        val top = results.first()
        assertTrue(top.ephemerisSummary.contains("Su "))
        assertTrue(top.ephemerisSummary.contains("Mo "))
        assertTrue(top.ephemerisSummary.contains("Ju "))
        assertTrue(top.ephemerisSummary.contains("Ve "))
        assertEquals(4, top.grahaHighlights.size)
        assertTrue(top.ruleBreakdowns.any { it.criterion.contains("Vedic Ephemeris") })
        assertTrue(top.ceremonyGuidance.contains("Vahan Puja"))
    }

    @Test
    fun sandhyaVandanamEkadashiAndPradosham_scheduleRelativeToLocationAndSunrise() {
        val nowCal = Calendar.getInstance(istZone).apply {
            set(2026, Calendar.DECEMBER, 26, 3, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val prefs = PanchangAlarmPreferences(
            dailyPanchangEnabled = false,
            sunriseEnabled = false,
            sunsetEnabled = false,
            vratFastEnabled = false,
            vratEveningBeforeEnabled = false,
            pratahSandhyaEnabled = true,
            madhyahnaSandhyaEnabled = true,
            sayamSandhyaEnabled = true,
            sandhyaLeadMinutes = 24,
            ekadashiReminderEnabled = true,
            ekadashiEveningBeforeEnabled = true,
            pradoshamReminderEnabled = true,
            pradoshamLeadMinutes = 30
        )

        val delhiAlarms = PanchangAlarmEngine.computeUpcomingAlarms(
            nowMillis = nowCal.timeInMillis,
            prefs = prefs,
            language = IndianLanguageRegistry.byCode("en"),
            state = IndianState.DELHI,
            latitude = 28.6139,
            longitude = 77.2090,
            locationLabel = "New Delhi",
            timeZone = istZone
        )
        val guwahatiAlarms = PanchangAlarmEngine.computeUpcomingAlarms(
            nowMillis = nowCal.timeInMillis,
            prefs = prefs,
            language = IndianLanguageRegistry.byCode("en"),
            state = IndianState.ASSAM,
            latitude = 26.1445,
            longitude = 91.7362,
            locationLabel = "Guwahati",
            timeZone = istZone
        )

        assertEquals(5, delhiAlarms.size)
        assertTrue(delhiAlarms.any { it.type == PanchangAlarmType.PRATAH_SANDHYA })
        assertTrue(delhiAlarms.any { it.type == PanchangAlarmType.MADHYAHNA_SANDHYA })
        assertTrue(delhiAlarms.any { it.type == PanchangAlarmType.SAYAM_SANDHYA })
        assertTrue(delhiAlarms.any { it.type == PanchangAlarmType.EKADASHI_VRAT })
        assertTrue(delhiAlarms.any { it.type == PanchangAlarmType.PRADOSHAM_VRAT })

        val delhiPratah = delhiAlarms.first { it.type == PanchangAlarmType.PRATAH_SANDHYA }
        val guwahatiPratah = guwahatiAlarms.first { it.type == PanchangAlarmType.PRATAH_SANDHYA }
        assertNotEquals(delhiPratah.triggerTimeMillis, guwahatiPratah.triggerTimeMillis)
        assertTrue(delhiPratah.body.contains("Morning window"))
    }

    @Test
    fun sandhyaAndVratSchedule_andStorePersistenceWorkCorrectly() {
        val schedule = PanchangAlarmEngine.computeSandhyaAndVratSchedule(
            language = IndianLanguageRegistry.byCode("en"),
            state = IndianState.ODISHA,
            locationLabel = "Bhubaneswar",
            timeZone = istZone
        )
        assertTrue(schedule.pratahSandhyaWindow.contains("–"))
        assertTrue(schedule.madhyahnaSandhyaWindow.contains("–"))
        assertTrue(schedule.sayamSandhyaWindow.contains("–"))
        assertNotNull(schedule.nextEkadashiDateIso)
        assertNotNull(schedule.nextPradoshamDateIso)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = GuestCalendarStore(context)
        val updated = PanchangAlarmPreferences(
            pratahSandhyaEnabled = true,
            madhyahnaSandhyaEnabled = true,
            sayamSandhyaEnabled = true,
            sandhyaLeadMinutes = 15,
            ekadashiReminderEnabled = true,
            ekadashiEveningBeforeEnabled = false,
            pradoshamReminderEnabled = true,
            pradoshamLeadMinutes = 60
        )
        store.savePanchangAlarmPreferences(updated)
        assertEquals(updated, store.getPanchangAlarmPreferences())
    }
}
