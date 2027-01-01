package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.holidays.CulturalSignificance
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayLocalizationCatalog
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.data.local.GuestCalendarStore
import com.example.localization.IndianLanguageRegistry
import com.example.notifications.FestivalNotificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FestivalAlertsAndPanchangI18nTest {

    @Test
    fun all23LanguagesHaveCompleteFestivalAndSignificanceTranslations() {
        val languages = IndianLanguageRegistry.allLanguages
        assertEquals(23, languages.size)

        languages.forEach { lang ->
            HolidayReligion.entries.forEach { religion ->
                val label = religion.localizedLabel(lang.code)
                assertTrue("Blank religion $religion for ${lang.code}", label.isNotBlank())
            }
            CulturalSignificance.entries.forEach { sig ->
                val label = HolidayLocalizationCatalog.localizedSignificanceLabel(sig, lang.code)
                assertTrue("Blank significance $sig for ${lang.code}", label.isNotBlank())
            }
        }

        // Verify Manipuri (mni) Sikh label uses Meitei Mayek script cleanly (no Ol Chiki typo)
        val mniSikh = HolidayReligion.SIKH.localizedLabel("mni")
        assertEquals("ꯁꯤꯈ", mniSikh)
    }

    @Test
    fun holidayDatabaseSupports2025Through2028AndFiltersAlertsBySignificanceAndMuteKeys() {
        for (year in 2025..2028) {
            val all = HolidayDatabase.forStateAndYear(IndianState.ALL_INDIA, year)
            assertTrue("Expected holidays for $year", all.isNotEmpty())
            assertTrue(
                "Expected national holidays in $year",
                all.any { it.significance == CulturalSignificance.NATIONAL }
            )
            assertTrue(
                "Expected religious holidays in $year",
                all.any { it.significance == CulturalSignificance.RELIGIOUS }
            )
            assertTrue(
                "Expected regional holidays in $year",
                all.any { it.significance == CulturalSignificance.REGIONAL_STATE }
            )
        }

        val jan1 = Calendar.getInstance().apply {
            set(2026, Calendar.JANUARY, 1, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nationalOnly = HolidayDatabase.upcomingHolidaysWithinDays(
            fromCalendar = jan1,
            withinDays = 365,
            state = IndianState.ALL_INDIA,
            enabledSignificances = setOf(CulturalSignificance.NATIONAL)
        )
        assertTrue(nationalOnly.isNotEmpty())
        assertTrue(nationalOnly.all { it.holiday.significance == CulturalSignificance.NATIONAL })

        val religiousOnly = HolidayDatabase.upcomingHolidaysWithinDays(
            fromCalendar = jan1,
            withinDays = 365,
            state = IndianState.ODISHA,
            enabledSignificances = setOf(CulturalSignificance.RELIGIOUS)
        )
        assertTrue(religiousOnly.isNotEmpty())
        assertTrue(religiousOnly.all { it.holiday.significance == CulturalSignificance.RELIGIOUS })

        val firstKey = nationalOnly.first().holiday.canonicalPreferenceKey()
        val afterMute = HolidayDatabase.upcomingHolidaysWithinDays(
            fromCalendar = jan1,
            withinDays = 365,
            state = IndianState.ALL_INDIA,
            enabledSignificances = setOf(CulturalSignificance.NATIONAL),
            mutedHolidayKeys = setOf(firstKey)
        )
        assertTrue(afterMute.none { it.holiday.canonicalPreferenceKey() == firstKey })
    }

    @Test
    fun traditionalPanchangLocalizationCoversAll23Languages() {
        val languages = IndianLanguageRegistry.allLanguages
        assertEquals(23, languages.size)

        languages.forEach { lang ->
            val phase = TraditionalPanchangLocalization.moonPhaseName(lang.code, 1)
            assertTrue("Blank moon phase for ${lang.code}", phase.isNotBlank())

            val localizedMorning = TraditionalPanchangLocalization.localizeTimeText(
                rawTime = "06:15 AM - 07:45 AM (+1d)",
                languageCode = lang.code,
                useNativeDigits = true,
                digitsFormatter = lang::formatDigitsInText
            )
            assertTrue("Blank morning time for ${lang.code}", localizedMorning.isNotBlank())
            if (lang.code != "en") {
                assertFalse(
                    "Unlocalized AM leaked for ${lang.code}: $localizedMorning",
                    localizedMorning.contains("AM")
                )
            }

            val localizedEvening = TraditionalPanchangLocalization.localizeTimeText(
                rawTime = "05:45 PM",
                languageCode = lang.code,
                useNativeDigits = true,
                digitsFormatter = lang::formatDigitsInText
            )
            if (lang.code != "en") {
                assertFalse(
                    "Unlocalized PM leaked for ${lang.code}: $localizedEvening",
                    localizedEvening.contains("PM")
                )
            }

            val dayLen = TraditionalPanchangLocalization.formatLocalizedDayLength(
                hours = 11,
                minutes = 34,
                languageCode = lang.code,
                useNativeDigits = true,
                digitsFormatter = lang::formatDigitsInText
            )
            assertTrue("Blank day length for ${lang.code}", dayLen.isNotBlank())
            assertTrue("Blank noMoonrise for ${lang.code}", TraditionalPanchangLocalization.noMoonriseLabel(lang.code).isNotBlank())
            assertTrue("Blank noMoonset for ${lang.code}", TraditionalPanchangLocalization.noMoonsetLabel(lang.code).isNotBlank())
        }
    }

    @Test
    fun panchangEngineComputesDistinctLocationTimingsAndLocalizesAcrossLanguages() {
        val hindi = IndianLanguageRegistry.byCode("hi")
        val delhi = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 12,
            day = 30,
            language = hindi,
            state = IndianState.DELHI,
            latitude = 28.6139,
            longitude = 77.2090,
            locationLabel = "New Delhi"
        )
        val chennai = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 12,
            day = 30,
            language = hindi,
            state = IndianState.TAMIL_NADU,
            latitude = 13.0827,
            longitude = 80.2707,
            locationLabel = "Chennai"
        )

        assertNotEquals(delhi.sunriseTime, chennai.sunriseTime)
        assertNotEquals(delhi.sunsetTime, chennai.sunsetTime)
        assertTrue(delhi.tithiName.isNotBlank())
        assertTrue(delhi.rahuKaal.isNotBlank())

        // Verify raw PanchangInfo keeps parseable AM/PM for downstream engines
        assertTrue(delhi.sunriseTime.contains("AM"))
        assertTrue(delhi.sunsetTime.contains("PM"))

        // Verify notification formatter localizes sunrise, sunset, rahukalam, and tithi without AM/PM leak
        val notif = FestivalNotificationHelper.formatDailyPanchangNotificationContent(
            year = 2026,
            monthOneBased = 12,
            day = 30,
            panchang = delhi,
            languageCode = "hi",
            useNativeNumerals = true,
            almanacName = "दृक पंचांग"
        )
        assertTrue(notif.summaryLine.contains(delhi.tithiName))
        assertFalse("Summary leaked AM: ${notif.summaryLine}", notif.summaryLine.contains("AM"))
        assertFalse("Summary leaked PM: ${notif.summaryLine}", notif.summaryLine.contains("PM"))
        assertFalse("Body leaked AM: ${notif.bigTextBody}", notif.bigTextBody.contains("AM"))
        assertFalse("Body leaked PM: ${notif.bigTextBody}", notif.bigTextBody.contains("PM"))
    }

    @Test
    fun guestCalendarStorePersistsCustomHolidayAlertPreferences() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = GuestCalendarStore(context)

        store.saveNotificationTime(18, 45)
        assertEquals(18, store.getNotificationHour())
        assertEquals(45, store.getNotificationMinute())

        val sigs = setOf(CulturalSignificance.NATIONAL, CulturalSignificance.REGIONAL_STATE)
        store.saveNotificationSignificances(sigs)
        assertEquals(sigs, store.getNotificationSignificances())

        val muted = setOf("diwali", "holi")
        store.saveMutedHolidayAlertKeys(muted)
        assertEquals(muted, store.getMutedHolidayAlertKeys())

        // Out-of-bounds hour gets safely clamped
        store.saveNotificationTime(23, 99)
        assertEquals(21, store.getNotificationHour())
        assertEquals(59, store.getNotificationMinute())
    }
}
