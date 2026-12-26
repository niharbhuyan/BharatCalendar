package com.example

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.data.features.DiasporaSolarCalculator
import com.example.data.features.LifestyleFeatureCatalogs
import com.example.data.features.MorningBriefingBuilder
import com.example.data.features.MuhuratConflictChecker
import com.example.data.features.MuhuratConflictStatus
import com.example.data.features.OfflineRegionalPackManager
import com.example.data.features.SmartSuiteAutoStore
import com.example.data.features.SystemCalendarSyncHelper
import com.example.data.firebase.CalendarEvent
import com.example.data.firebase.EventCategory
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.panchang.HoroscopePeriod
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.ShubhMuhuratWindow
import com.example.data.panchang.VedicHoroscopeEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SmartLifestyleSuiteTest {

    @Test
    fun muhuratConflictChecker_detectsFreePartialAndHardConflict() {
        val window = ShubhMuhuratWindow(
            dateIso = "2026-12-26",
            year = 2026,
            month = 12,
            day = 26,
            ceremony = MuhuratCeremony.GRIHA_PRAVESH,
            tithiLabel = "Saptami",
            nakshatraLabel = "Rohini",
            yogaLabel = "Siddha",
            auspiciousWindowIst = "10:00 AM - 12:00 PM",
            qualityRating = "Uttam (92%)",
            regionalAlmanacNote = "Drik Siddhanta"
        )
        val freeRes = MuhuratConflictChecker.evaluate(listOf(window), emptyList())
        assertEquals(MuhuratConflictStatus.FREE, freeRes.single().status)

        val partialEvent = CalendarEvent(
            id = "e1",
            title = "Family Travel",
            dateIso = "2026-12-26",
            timeLabel = null,
            category = EventCategory.PERSONAL.name
        )
        val partialRes = MuhuratConflictChecker.evaluate(listOf(window), listOf(partialEvent))
        assertEquals(MuhuratConflictStatus.PARTIAL_OVERLAP, partialRes.single().status)

        val clashEvent = CalendarEvent(
            id = "e2",
            title = "Doctor Visit",
            dateIso = "2026-12-26",
            timeLabel = "11:00 AM - 12:30 PM",
            category = EventCategory.PERSONAL.name
        )
        val clashRes = MuhuratConflictChecker.evaluate(listOf(window), listOf(clashEvent))
        assertEquals(MuhuratConflictStatus.CONFLICT, clashRes.single().status)
        assertTrue(clashRes.single().conflictingEventTitles.contains("Doctor Visit"))
    }

    @Test
    fun diasporaSolarCalculator_computesValidSolarSchedulesAcrossGlobalHubs() {
        val delhi = LifestyleFeatureCatalogs.DIASPORA_HUBS.first { it.id == "india_delhi" }
        val london = LifestyleFeatureCatalogs.DIASPORA_HUBS.first { it.id == "uk_london" }
        val nyc = LifestyleFeatureCatalogs.DIASPORA_HUBS.first { it.id == "us_nyc" }

        val dSch = DiasporaSolarCalculator.calculateForHub(delhi, 2026, 12, 26)
        val lSch = DiasporaSolarCalculator.calculateForHub(london, 2026, 12, 26)
        val nSch = DiasporaSolarCalculator.calculateForHub(nyc, 2026, 12, 26)

        assertEquals("UTC+5:30", dSch.utcOffsetLabel)
        assertTrue(lSch.sunriseLocal.contains("AM"))
        assertTrue(nSch.sunsetLocal.contains("PM"))
        assertTrue(dSch.abhijitMuhuratLocal.isNotBlank())
        assertTrue(dSch.rahuKaalLocal.isNotBlank())
        assertNotEquals(dSch.sunriseLocal, lSch.sunriseLocal)
        assertEquals("uk_london", DiasporaSolarCalculator.detectMatchingHub("Europe/London").id)
    }

    @Test
    fun morningBriefingBuilder_generatesCompleteSpokenAndBulletSummary() {
        val en = IndianLanguageRegistry.byCode("en")
        val panchang = PanchangEngine.computeForDate(2026, 12, 26, en, IndianState.MAHARASHTRA)
        val horoscope = VedicHoroscopeEngine.computeHoroscope(
            rashi = VedicRashi.MESHA,
            period = HoroscopePeriod.DAILY,
            year = 2026,
            monthOneBased = 12,
            day = 26,
            language = en
        )
        val payload = MorningBriefingBuilder.build(
            panchang = panchang,
            horoscope = horoscope,
            todayHolidays = emptyList(),
            language = en,
            useNativeNumerals = false
        )
        assertTrue(payload.headline.contains(panchang.tithiName))
        assertTrue(payload.spokenScript.contains(panchang.rahuKaal))
        assertTrue(payload.spokenScript.contains(horoscope.luckyColor))
        assertTrue(payload.bulletHighlights.size >= 5)
    }

    @Test
    fun systemCalendarSyncHelper_buildsValidIcsAndZeroPermissionInsertIntent() {
        val holidays = HolidayDatabase.forStateAndYear(IndianState.ODISHA, 2026)
        val ics = SystemCalendarSyncHelper.buildIcsCalendarText(
            anniversaries = emptyList(),
            holidays = holidays,
            languageCode = "en"
        )
        assertTrue(ics.contains("BEGIN:VCALENDAR"))
        assertTrue(ics.contains("BEGIN:VEVENT"))
        assertTrue(ics.contains("END:VCALENDAR"))

        val intent = SystemCalendarSyncHelper.buildInsertEventIntent("Rath Yatra", "Puri", "2026-07-16")
        assertEquals(Intent.ACTION_INSERT, intent.action)
    }

    @Test
    fun offlineRegionalPacks_andHydrationDailyAutoResetWorkOnDevice() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val meta = OfflineRegionalPackManager.saveOrUpdatePack(context, IndianState.ODISHA, "or", 2026)
        assertTrue(meta.holidaysCount > 0)
        assertTrue(meta.fileSizeBytes > 0)
        val list = OfflineRegionalPackManager.listInstalledPacks(context)
        assertTrue(list.any { it.packId == meta.packId })
        assertTrue(OfflineRegionalPackManager.deletePack(context, IndianState.ODISHA.code, "or", 2026))
        assertFalse(OfflineRegionalPackManager.listInstalledPacks(context).any { it.packId == meta.packId })

        val store = SmartSuiteAutoStore(context)
        val day1 = store.load("2026-12-26").copy(hydrationGlassesToday = 6)
        store.save(day1)
        assertEquals(6, store.load("2026-12-26").hydrationGlassesToday)
        // Next calendar day auto-resets hydration to 0
        assertEquals(0, store.load("2026-12-27").hydrationGlassesToday)
    }

    @Test
    fun catalogs_haveValidPujasStoriesQuizzesTemplesAndVratPlans() {
        assertTrue(LifestyleFeatureCatalogs.GUIDED_PUJAS.size >= 4)
        LifestyleFeatureCatalogs.GUIDED_PUJAS.forEach { p ->
            assertTrue(p.steps.isNotEmpty())
            assertTrue(p.steps.all { it.durationSeconds > 0 && it.mantra.isNotBlank() })
        }
        LifestyleFeatureCatalogs.FESTIVAL_STORIES.forEach { s ->
            assertTrue(s.storyParagraphs.isNotEmpty())
            s.quiz.forEach { q ->
                assertTrue(q.correctOptionIndex in q.options.indices)
            }
        }
        val prioritized = LifestyleFeatureCatalogs.templesPrioritizedForState(IndianState.ODISHA)
        assertEquals(IndianState.ODISHA, prioritized.first().state)
        assertTrue(LifestyleFeatureCatalogs.VRAT_PLANS.all { it.targetHydrationGlasses >= 6 })
    }
}
