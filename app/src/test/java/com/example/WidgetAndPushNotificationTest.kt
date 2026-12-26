package com.example

import android.content.Context
import android.view.View
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.data.holidays.IndianState
import com.example.notifications.AuspiciousPushWindow
import com.example.notifications.PanchangAlarmEngine
import com.example.notifications.PushTopicSubscriptionManager
import com.example.widget.PanchangAppWidgetProvider
import com.example.widget.PanchangWidgetData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WidgetAndPushNotificationTest {

    @Test
    fun widgetSnapshot_populatesTithiNakshatraSunriseSunsetAndMoonPhaseInEnglishAndHindi() {
        val enSnapshot = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 12,
            day = 26,
            dayOfWeekIndex = 6,
            languageCode = "en",
            stateCode = IndianState.MAHARASHTRA.code,
            useNativeNumerals = false,
            latitude = 19.0760,
            longitude = 72.8777,
            locality = "Mumbai",
            isGpsLocation = true
        )

        assertTrue("Tithi value must be non-blank", enSnapshot.tithiValue.isNotBlank())
        assertTrue("Nakshatra value must be non-blank", enSnapshot.nakshatraValue.isNotBlank())
        assertTrue("Sunrise line must be non-blank", enSnapshot.sunriseLine.isNotBlank())
        assertTrue("Sunset line must be non-blank", enSnapshot.sunsetLine.isNotBlank())
        assertTrue("Moon phase line must be non-blank", enSnapshot.moonPhaseLine.isNotBlank())
        assertTrue("Abhijit Muhurat line must be non-blank", enSnapshot.abhijitMuhuratLine.isNotBlank())
        assertTrue("Rahu Kaal line must be non-blank", enSnapshot.rahuKaalLine.isNotBlank())
        assertTrue("Location should include locality", enSnapshot.dateAndLocationLine.contains("Mumbai"))

        val hiSnapshot = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 12,
            day = 26,
            dayOfWeekIndex = 6,
            languageCode = "hi",
            stateCode = IndianState.MAHARASHTRA.code,
            useNativeNumerals = true,
            latitude = 19.0760,
            longitude = 72.8777,
            locality = "Mumbai",
            isGpsLocation = true
        )

        assertTrue("Hindi sunrise line must be non-blank", hiSnapshot.sunriseLine.isNotBlank())
        assertTrue("Hindi sunset line must be non-blank", hiSnapshot.sunsetLine.isNotBlank())
        assertNotEquals("Hindi tithi should differ from English", enSnapshot.tithiValue, hiSnapshot.tithiValue)
        assertNotEquals("Hindi sunrise label/digits should differ from English", enSnapshot.sunriseLine, hiSnapshot.sunriseLine)
    }

    @Test
    fun widgetSnapshot_sunriseReflectsLongitudeDifferenceBetweenKolkataAndMumbai() {
        val kolkata = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 12,
            day = 26,
            dayOfWeekIndex = 6,
            languageCode = "en",
            stateCode = IndianState.WEST_BENGAL.code,
            useNativeNumerals = false,
            latitude = 22.5726,
            longitude = 88.3639,
            locality = "Kolkata",
            isGpsLocation = true
        )
        val mumbai = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 12,
            day = 26,
            dayOfWeekIndex = 6,
            languageCode = "en",
            stateCode = IndianState.MAHARASHTRA.code,
            useNativeNumerals = false,
            latitude = 19.0760,
            longitude = 72.8777,
            locality = "Mumbai",
            isGpsLocation = true
        )

        val kolRise = PanchangAlarmEngine.parseSingleTimeToMinutes(kolkata.sunriseLine.substringAfter(": "))
        val mumRise = PanchangAlarmEngine.parseSingleTimeToMinutes(mumbai.sunriseLine.substringAfter(": "))

        assertNotNull("Kolkata sunrise should parse", kolRise)
        assertNotNull("Mumbai sunrise should parse", mumRise)
        assertTrue("Expected Kolkata ($kolRise) < Mumbai ($mumRise)", kolRise!! < mumRise!!)
        assertNotEquals(kolkata.sunriseLine, mumbai.sunriseLine)
    }

    @Test
    fun widgetLayoutVisibility_handlesCompactExpandedAndFestivalBannerPriority() {
        val baseSnapshot = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 12,
            day = 26,
            dayOfWeekIndex = 6,
            languageCode = "en",
            stateCode = IndianState.DELHI.code,
            useNativeNumerals = false
        ).copy(
            todayFestivalLine = null,
            upcomingBannerLine = "🔔 Upcoming Festival · In 2 days"
        )

        val compactNoFestival = PanchangAppWidgetProvider.resolveLayoutVisibility(baseSnapshot, minHeightDp = 100)
        assertTrue("Timings row stays visible on compact", compactNoFestival.showTimingsRow)
        assertFalse("Yoga/Karana hides on compact to prevent clipping", compactNoFestival.showYogaKarana)
        assertNull("Non-today banner hides on compact", compactNoFestival.bannerText)

        val expandedNoFestival = PanchangAppWidgetProvider.resolveLayoutVisibility(baseSnapshot, minHeightDp = 180)
        assertTrue("Yoga/Karana shows on expanded", expandedNoFestival.showYogaKarana)
        assertEquals("🔔 Upcoming Festival · In 2 days", expandedNoFestival.bannerText)

        val todayFestivalSnapshot = baseSnapshot.copy(
            todayFestivalLine = "Makar Sankranti",
            upcomingBannerLine = "🪔 Makar Sankranti",
            isFestivalToday = true
        )
        val compactWithFestival = PanchangAppWidgetProvider.resolveLayoutVisibility(todayFestivalSnapshot, minHeightDp = 100)
        assertEquals("🪔 Makar Sankranti", compactWithFestival.bannerText)
    }

    @Test
    fun widgetBuildRemoteViews_bindsSunriseSunsetMoonPhaseAndTithiWithoutCrashing() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val snapshot = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 12,
            day = 26,
            dayOfWeekIndex = 6,
            languageCode = "en",
            stateCode = IndianState.KARNATAKA.code,
            useNativeNumerals = false,
            latitude = 12.9716,
            longitude = 77.5946,
            locality = "Bengaluru",
            isGpsLocation = true
        )

        val remoteViews = PanchangAppWidgetProvider.buildRemoteViews(
            context = context,
            snapshot = snapshot,
            widgetId = 42,
            minHeightDp = 180
        )

        val inflated = remoteViews.apply(context, null)
        assertEquals(snapshot.tithiValue, inflated.findViewById<TextView>(R.id.widget_tithi_value).text.toString())
        assertEquals(snapshot.nakshatraValue, inflated.findViewById<TextView>(R.id.widget_nakshatra_value).text.toString())
        assertEquals(View.VISIBLE, inflated.findViewById<View>(R.id.widget_sunrise_sunset_row).visibility)
        assertEquals(snapshot.sunriseLine, inflated.findViewById<TextView>(R.id.widget_sunrise_time).text.toString())
        assertEquals(snapshot.sunsetLine, inflated.findViewById<TextView>(R.id.widget_sunset_time).text.toString())
        assertEquals(snapshot.moonPhaseLine, inflated.findViewById<TextView>(R.id.widget_sun_times).text.toString())
    }

    @Test
    fun pushTopicSubscriptionManager_computesExpectedTopicsAndHonorsOptOuts() {
        val allEnabled = PushTopicSubscriptionManager.computeDesiredTopics(
            fcmEnabled = true,
            festivalsEnabled = true,
            muhuratEnabled = true,
            enabledWindows = setOf(AuspiciousPushWindow.ABHIJIT_MUHURAT),
            state = IndianState.TAMIL_NADU,
            languageCode = "ta",
            dailyPanchangEnabled = true
        )
        assertTrue(PushTopicSubscriptionManager.TOPIC_FESTIVALS_ALL in allEnabled)
        assertTrue(PushTopicSubscriptionManager.festivalsLanguageTopic("ta") in allEnabled)
        assertTrue(PushTopicSubscriptionManager.stateTopic(IndianState.TAMIL_NADU) in allEnabled)
        assertTrue(PushTopicSubscriptionManager.TOPIC_DAILY_PANCHANG in allEnabled)
        assertTrue(PushTopicSubscriptionManager.dailyPanchangLanguageTopic("ta") in allEnabled)
        assertTrue(PushTopicSubscriptionManager.TOPIC_AUSPICIOUS_TIMINGS in allEnabled)
        assertTrue(PushTopicSubscriptionManager.TOPIC_ABHIJIT_MUHURAT in allEnabled)
        assertTrue("bharat_lang_ta" in allEnabled)

        val noMuhuratNoFestivals = PushTopicSubscriptionManager.computeDesiredTopics(
            fcmEnabled = true,
            festivalsEnabled = false,
            muhuratEnabled = false,
            enabledWindows = setOf(AuspiciousPushWindow.ABHIJIT_MUHURAT),
            state = IndianState.TAMIL_NADU,
            languageCode = "ta",
            dailyPanchangEnabled = true
        )
        assertFalse(PushTopicSubscriptionManager.TOPIC_FESTIVALS_ALL in noMuhuratNoFestivals)
        assertFalse(PushTopicSubscriptionManager.festivalsLanguageTopic("ta") in noMuhuratNoFestivals)
        assertFalse(PushTopicSubscriptionManager.TOPIC_AUSPICIOUS_TIMINGS in noMuhuratNoFestivals)
        assertFalse(PushTopicSubscriptionManager.TOPIC_ABHIJIT_MUHURAT in noMuhuratNoFestivals)
        assertTrue(PushTopicSubscriptionManager.TOPIC_DAILY_PANCHANG in noMuhuratNoFestivals)

        val fcmDisabled = PushTopicSubscriptionManager.computeDesiredTopics(
            fcmEnabled = false,
            festivalsEnabled = true,
            muhuratEnabled = true,
            enabledWindows = setOf(AuspiciousPushWindow.ABHIJIT_MUHURAT),
            state = IndianState.TAMIL_NADU,
            languageCode = "ta",
            dailyPanchangEnabled = true
        )
        assertTrue("When FCM is disabled, no topics should be subscribed", fcmDisabled.isEmpty())
    }
}
