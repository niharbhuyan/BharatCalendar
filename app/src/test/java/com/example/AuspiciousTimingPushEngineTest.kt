package com.example

import com.example.data.holidays.IndianState
import com.example.notifications.AuspiciousPushWindow
import com.example.notifications.AuspiciousTimingPushEngine
import com.example.notifications.FestivalNotificationHelper
import com.example.notifications.PushTopicSubscriptionManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class AuspiciousTimingPushEngineTest {

    @Test
    fun parseRangeToMinutes_parsesStandardAndOvernightWindows() {
        val abhijit = AuspiciousTimingPushEngine.parseRangeToMinutes("11:54 AM – 12:42 PM")
        assertNotNull(abhijit)
        assertEquals(11 * 60 + 54, abhijit!!.first)
        assertEquals(12 * 60 + 42, abhijit.second)

        val overnight = AuspiciousTimingPushEngine.parseRangeToMinutes("11:20 PM – 12:56 AM (+1d)")
        assertNotNull(overnight)
        assertEquals(23 * 60 + 20, overnight!!.first)
        assertEquals(24 * 60 + 56, overnight.second)
    }

    @Test
    fun buildUpcomingPushQueue_schedulesTodayBeforeAbhijitAndRollsOverAfterAbhijit() {
        val morningCal = Calendar.getInstance().apply {
            set(2026, Calendar.JULY, 16, 7, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val morningQueue = AuspiciousTimingPushEngine.buildUpcomingPushQueue(
            nowCalendar = morningCal,
            enabledWindows = setOf(
                AuspiciousPushWindow.ABHIJIT_MUHURAT,
                AuspiciousPushWindow.BRAHMA_MUHURTA
            ),
            leadMinutes = 15,
            languageCode = "hi",
            state = IndianState.UTTAR_PRADESH
        )

        val abhijitMorning = morningQueue.first { it.window == AuspiciousPushWindow.ABHIJIT_MUHURAT }
        val brahmaMorning = morningQueue.first { it.window == AuspiciousPushWindow.BRAHMA_MUHURTA }
        assertTrue("Abhijit Muhurat should be scheduled for today at 7:00 AM", abhijitMorning.isToday)
        assertEquals("2026-07-16", abhijitMorning.dateIso)
        assertEquals(15 * 60_000L, abhijitMorning.startEpochMs - abhijitMorning.triggerEpochMs)
        assertFalse("Brahma Muhurta has passed by 7:00 AM and should roll over to tomorrow", brahmaMorning.isToday)
        assertEquals("2026-07-17", brahmaMorning.dateIso)

        val eveningCal = Calendar.getInstance().apply {
            set(2026, Calendar.JULY, 16, 19, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val eveningQueue = AuspiciousTimingPushEngine.buildUpcomingPushQueue(
            nowCalendar = eveningCal,
            enabledWindows = setOf(AuspiciousPushWindow.ABHIJIT_MUHURAT),
            leadMinutes = 10,
            languageCode = "en",
            state = IndianState.ODISHA
        )
        assertEquals(1, eveningQueue.size)
        assertFalse("After sunset, Abhijit Muhurat push should roll over to tomorrow", eveningQueue.first().isToday)
        assertEquals("2026-07-17", eveningQueue.first().dateIso)
    }

    @Test
    fun formatPushNotificationPayload_includesLocalizedTimingAndGuidance() {
        val refCal = Calendar.getInstance().apply {
            set(2026, Calendar.OCTOBER, 20, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val snapshot = AuspiciousTimingPushEngine.buildTodayWindowSnapshot(
            window = AuspiciousPushWindow.ABHIJIT_MUHURAT,
            nowCalendar = refCal,
            leadMinutes = 15,
            languageCode = "hi",
            state = IndianState.MAHARASHTRA,
            useNativeNumerals = false
        )
        val payload = AuspiciousTimingPushEngine.formatPushNotificationPayload(
            scheduled = snapshot,
            languageCode = "hi",
            useNativeNumerals = false,
            isTestTrigger = false
        )

        assertTrue(payload.title.contains(snapshot.localizedTitle))
        assertTrue(payload.title.contains("15 min"))
        assertTrue(payload.bigTextBody.contains(snapshot.timeRangeFormatted))
        assertTrue(payload.bigTextBody.contains("2026-10-20"))
    }

    @Test
    fun pushTopicSubscriptionManager_computesStateLanguageMuhuratFestivalAndDailyPanchangTopics() {
        val topics = PushTopicSubscriptionManager.computeDesiredTopics(
            fcmEnabled = true,
            festivalsEnabled = true,
            muhuratEnabled = true,
            enabledWindows = setOf(
                AuspiciousPushWindow.ABHIJIT_MUHURAT,
                AuspiciousPushWindow.AMRIT_KAAL
            ),
            state = IndianState.ODISHA,
            languageCode = "or",
            dailyPanchangEnabled = true
        )
        assertTrue(PushTopicSubscriptionManager.TOPIC_ABHIJIT_MUHURAT in topics)
        assertTrue(PushTopicSubscriptionManager.TOPIC_AUSPICIOUS_TIMINGS in topics)
        assertTrue(PushTopicSubscriptionManager.TOPIC_FESTIVALS_ALL in topics)
        assertTrue(PushTopicSubscriptionManager.TOPIC_DAILY_PANCHANG in topics)
        assertTrue("bharat_festivals_or" in topics)
        assertTrue("bharat_daily_panchang_or" in topics)
        assertTrue("bharat_state_${IndianState.ODISHA.code.lowercase()}" in topics)
        assertTrue("bharat_lang_or" in topics)

        val panchangOnly = PushTopicSubscriptionManager.computeDesiredTopics(
            fcmEnabled = true,
            festivalsEnabled = false,
            muhuratEnabled = false,
            enabledWindows = emptySet(),
            state = IndianState.TAMIL_NADU,
            languageCode = "ta",
            dailyPanchangEnabled = true
        )
        assertTrue(PushTopicSubscriptionManager.TOPIC_DAILY_PANCHANG in panchangOnly)
        assertTrue("bharat_daily_panchang_ta" in panchangOnly)
        assertFalse(PushTopicSubscriptionManager.TOPIC_FESTIVALS_ALL in panchangOnly)
        assertFalse("bharat_festivals_ta" in panchangOnly)

        val disabled = PushTopicSubscriptionManager.computeDesiredTopics(
            fcmEnabled = false,
            festivalsEnabled = true,
            muhuratEnabled = true,
            enabledWindows = AuspiciousPushWindow.DEFAULT_ENABLED,
            state = IndianState.ODISHA,
            languageCode = "or",
            dailyPanchangEnabled = true
        )
        assertTrue(disabled.isEmpty())
    }

    @Test
    fun resolveFcmChannelAndRoute_routesFestivalAndDailyPanchangPayloadsAccurately() {
        val festivalAliases = listOf("festival", "festival_reminder", "regional_festival", "holiday")
        for (alias in festivalAliases) {
            val res = FestivalNotificationHelper.resolveFcmChannelAndRoute(alias)
            assertEquals("Expected festival channel for $alias", FestivalNotificationHelper.CHANNEL_ID, res.channelId)
            assertEquals(FestivalNotificationHelper.TAB_FESTIVALS, res.openTab)
        }

        val panchangAliases = listOf("daily_panchang", "panchang", "panchang_update", "tithi_update")
        for (alias in panchangAliases) {
            val res = FestivalNotificationHelper.resolveFcmChannelAndRoute(alias)
            assertEquals("Expected daily panchang channel for $alias", FestivalNotificationHelper.DAILY_PANCHANG_CHANNEL_ID, res.channelId)
            assertEquals(FestivalNotificationHelper.TAB_PANJIKA, res.openTab)
        }

        val explicitOverride = FestivalNotificationHelper.resolveFcmChannelAndRoute(
            alertType = "unknown",
            explicitChannelId = FestivalNotificationHelper.DAILY_PANCHANG_CHANNEL_ID
        )
        assertEquals(FestivalNotificationHelper.DAILY_PANCHANG_CHANNEL_ID, explicitOverride.channelId)
        assertEquals(FestivalNotificationHelper.TAB_PANJIKA, explicitOverride.openTab)

        for (lang in listOf("en", "hi", "bn", "te", "mr", "ta", "gu", "kn", "or")) {
            val labels = FestivalNotificationHelper.localizedChannelLabels(lang)
            assertTrue(labels.groupName.isNotBlank())
            assertTrue(labels.festivalChannelName.isNotBlank())
            assertTrue(labels.dailyPanchangChannelName.isNotBlank())
        }
    }
}
