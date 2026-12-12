package com.example

import com.example.data.holidays.IndianState
import com.example.data.panchang.MuhuratCeremony
import com.example.notifications.AuspiciousMuhuratReminderEngine
import com.example.notifications.FestivalNotificationHelper
import com.example.notifications.MuhuratAlertScheduler
import com.example.notifications.MuhuratReminderType
import com.example.widget.PanchangAppWidgetProvider
import com.example.widget.PanchangWidgetData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class WidgetAndMuhuratRemindersTest {

    @Test
    fun widgetSnapshotIncludesLocalizedTithiNakshatraAbhijitRahuAndNativeNumerals() {
        val enSnap = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 10,
            day = 20,
            dayOfWeekIndex = 2, // Tuesday
            languageCode = "en",
            stateCode = IndianState.MAHARASHTRA.code,
            useNativeNumerals = false
        )
        assertEquals("2026-10-20", enSnap.dateIso)
        assertTrue(enSnap.tithiValue.isNotBlank())
        assertTrue(enSnap.pakshaValue.isNotBlank())
        assertTrue(enSnap.nakshatraValue.isNotBlank())
        assertTrue(enSnap.yogaKaranaLine.isNotBlank())
        assertTrue(enSnap.abhijitMuhuratLine.contains("Abhijit", ignoreCase = true))
        assertTrue(enSnap.rahuKaalLine.contains("Rahu", ignoreCase = true))

        val hiSnap = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 10,
            day = 20,
            dayOfWeekIndex = 2,
            languageCode = "hi",
            stateCode = IndianState.UTTAR_PRADESH.code,
            useNativeNumerals = true
        )
        assertTrue(hiSnap.abhijitMuhuratLine.any { it in '\u0966'..'\u096F' })
        assertTrue(hiSnap.rahuKaalLine.any { it in '\u0966'..'\u096F' })
        assertTrue(hiSnap.sunTimesLine.any { it in '\u0966'..'\u096F' })

        // Verify major regional scripts & RTL Urdu compute cleanly without blank fields
        listOf("ta", "te", "bn", "mr", "ur", "or").forEach { code ->
            val snap = PanchangWidgetData.buildSnapshotFor(
                year = 2026,
                monthOneBased = 3,
                day = 4,
                dayOfWeekIndex = 3,
                languageCode = code,
                stateCode = IndianState.ALL_INDIA.code,
                useNativeNumerals = false
            )
            assertTrue("Expected non-blank Tithi for $code", snap.tithiValue.isNotBlank())
            assertTrue("Expected non-blank Nakshatra for $code", snap.nakshatraValue.isNotBlank())
            assertTrue("Expected non-blank Abhijit line for $code", snap.abhijitMuhuratLine.isNotBlank())
            assertTrue("Expected non-blank Rahu Kaal line for $code", snap.rahuKaalLine.isNotBlank())
        }
    }

    @Test
    fun widgetResponsiveLayoutVisibilityAdaptsAcrossCompactStandardAndExpandedHeights() {
        val festivalDaySnap = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 1,
            day = 26, // Republic Day
            dayOfWeekIndex = 1,
            languageCode = "en",
            stateCode = IndianState.ALL_INDIA.code,
            useNativeNumerals = false
        )
        assertTrue(festivalDaySnap.isFestivalToday)

        val compactFestival = PanchangAppWidgetProvider.resolveLayoutVisibility(festivalDaySnap, minHeightDp = 105)
        assertTrue(compactFestival.showTimingsRow)
        assertFalse(compactFestival.showYogaKarana)
        assertNotNull(compactFestival.bannerText)

        val expandedFestival = PanchangAppWidgetProvider.resolveLayoutVisibility(festivalDaySnap, minHeightDp = 180)
        assertTrue(expandedFestival.showTimingsRow)
        assertTrue(expandedFestival.showYogaKarana)
        assertNotNull(expandedFestival.bannerText)

        // Regular day with an upcoming festival in next 7 days (Jan 23, 3 days before Republic Day)
        val regularUpcomingSnap = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 1,
            day = 23,
            dayOfWeekIndex = 5,
            languageCode = "en",
            stateCode = IndianState.ALL_INDIA.code,
            useNativeNumerals = false
        )
        if (!regularUpcomingSnap.isFestivalToday) {
            val midSize = PanchangAppWidgetProvider.resolveLayoutVisibility(regularUpcomingSnap, minHeightDp = 130)
            assertTrue(midSize.showYogaKarana)
            assertNull(midSize.bannerText)

            val expandedSize = PanchangAppWidgetProvider.resolveLayoutVisibility(regularUpcomingSnap, minHeightDp = 175)
            assertTrue(expandedSize.showYogaKarana)
            assertNotNull(expandedSize.bannerText)
        }
    }

    @Test
    fun auspiciousMuhuratEngineFindsDailyWindowsAuspiciousDatesAndCeremonyMuhurats() {
        val ref = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 10, 7, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val reminders = AuspiciousMuhuratReminderEngine.findUpcomingAuspiciousMuhurats(
            fromCalendar = ref,
            withinDays = 21,
            languageCode = "hi",
            state = IndianState.MAHARASHTRA,
            useNativeNumerals = true,
            includeDailyWindows = true,
            selectedCeremonies = setOf(MuhuratCeremony.VIVAH, MuhuratCeremony.GRIHA_PRAVESH),
            maxResults = 12
        )

        assertTrue(reminders.isNotEmpty())
        assertTrue(reminders.any { it.type == MuhuratReminderType.DAILY_WINDOW && it.daysUntil == 0 })
        assertTrue(reminders.any { it.type == MuhuratReminderType.AUSPICIOUS_DATE })
        assertTrue(reminders.all { it.timeWindow.isNotBlank() && it.title.isNotBlank() })

        // Verify chronological ordering by daysUntil
        for (i in 1 until reminders.size) {
            assertTrue(reminders[i].daysUntil >= reminders[i - 1].daysUntil)
        }

        // Format notifications across Indian languages
        listOf("en", "hi", "ta", "bn", "mr").forEach { lang ->
            val formatted = FestivalNotificationHelper.formatAuspiciousMuhuratNotificationContent(
                reminder = reminders.first(),
                languageCode = lang,
                useNativeNumerals = lang == "hi"
            )
            assertTrue(formatted.title.contains(reminders.first().title))
            assertTrue(formatted.summaryLine.contains(reminders.first().timeWindow))
            assertTrue(formatted.bigTextBody.isNotBlank())
            assertEquals(reminders.first().dateIso, formatted.dateIso)
        }
    }

    @Test
    fun notificationChannelAndSchedulerConstantsAreDistinctAndWellFormed() {
        val channels = setOf(
            FestivalNotificationHelper.CHANNEL_ID,
            FestivalNotificationHelper.EVENT_CHANNEL_ID,
            FestivalNotificationHelper.DAILY_PANCHANG_CHANNEL_ID,
            FestivalNotificationHelper.AUSPICIOUS_MUHURAT_CHANNEL_ID
        )
        assertEquals(4, channels.size)
        assertTrue(MuhuratAlertScheduler.UNIQUE_PERIODIC_WORK_NAME.isNotBlank())
        assertTrue(MuhuratAlertScheduler.UNIQUE_IMMEDIATE_WORK_NAME.isNotBlank())
        assertEquals("panjika", FestivalNotificationHelper.TAB_PANJIKA)
    }
}
