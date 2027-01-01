package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.local.GuestCalendarStore
import com.example.data.panchang.BudgetItemCategory
import com.example.data.panchang.CelestialSkyCompassEngine
import com.example.data.panchang.FestivalBudgetRsvpEngine
import com.example.data.panchang.GuestDietaryPref
import com.example.data.panchang.PanchakBhadraGandmoolEngine
import com.example.data.panchang.PanchangQuizEngine
import com.example.data.panchang.RsvpStatus
import com.example.data.panchang.ShraddhaPitruPakshaEngine
import com.example.data.panchang.SmartFeaturesAutoStore
import com.example.localization.IndianLanguageRegistry
import com.example.widget.PanchangWidgetData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AllSixAutoFeaturesTest {

    private lateinit var context: Context
    private lateinit var guestStore: GuestCalendarStore

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(GuestCalendarStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        guestStore = GuestCalendarStore(context)
    }

    @Test
    fun panchakBhadraGandmoolEngine_scansThirtyDaysAndPersistsAlertPref() {
        val report = PanchakBhadraGandmoolEngine.computeReport(
            startYear = 2026,
            startMonthOneBased = 9,
            startDay = 15,
            daysToScan = 30,
            language = IndianLanguageRegistry.byCode("hi"),
            state = IndianState.UTTAR_PRADESH
        )
        assertTrue(report.upcomingPanchak.isNotEmpty())
        assertTrue(report.upcomingBhadra.isNotEmpty())
        assertTrue(report.upcomingGandmool.isNotEmpty())
        assertTrue(report.timeline.isNotEmpty())
        assertTrue(report.todayHeadlineBadge.isNotBlank())

        assertTrue(guestStore.getPanchakBhadraAlertsEnabled())
        guestStore.setPanchakBhadraAlertsEnabled(false)
        assertFalse(guestStore.getPanchakBhadraAlertsEnabled())
    }

    @Test
    fun shraddhaPitruPakshaEngine_computesMahalayaScheduleIcsAndChecklist() {
        val en = IndianLanguageRegistry.byCode("en")
        val schedule = ShraddhaPitruPakshaEngine.computeScheduleForYear(
            targetYear = 2026,
            referenceYear = 2026,
            referenceMonthOneBased = 9,
            referenceDay = 1,
            language = en,
            state = IndianState.MAHARASHTRA
        )
        assertTrue("Mahalaya days should span 15-16 tithis", schedule.mahalayaDays.size in 15..16)
        assertTrue(schedule.startDateIso.startsWith("2026-"))
        assertTrue(schedule.endDateIso.startsWith("2026-"))
        assertTrue(schedule.mahalayaDays.last().specialObservanceTitle.contains("Sarva Pitru", ignoreCase = true))

        val ics = ShraddhaPitruPakshaEngine.buildPitruPakshaIcs(schedule)
        assertTrue(ics.contains("BEGIN:VCALENDAR"))
        assertTrue(ics.contains("BEGIN:VEVENT"))
        assertTrue(ics.contains("END:VCALENDAR"))

        val firstStepId = ShraddhaPitruPakshaEngine.TARPAN_VIDHI_STEPS.first().id
        val toggledOn = guestStore.toggleTarpanStepChecked(firstStepId)
        assertTrue(firstStepId in toggledOn)
        val toggledOff = guestStore.toggleTarpanStepChecked(firstStepId)
        assertFalse(firstStepId in toggledOff)
    }

    @Test
    fun festivalBudgetRsvpOrganizer_tracksBudgetsGuestsAndJsonRoundTrip() {
        val lang = IndianLanguageRegistry.byCode("en")
        val upcoming = HolidayDatabase.forStateAndYear(IndianState.MAHARASHTRA, 2026).take(5)
        val defaults = FestivalBudgetRsvpEngine.createSeededDefaults(upcoming, lang)
        guestStore.seedFestivalPlansIfEmpty(defaults)

        val initial = guestStore.festivalPlanProjectsFlow.value
        assertTrue(initial.size >= 2)
        val pid = initial.first().id
        val initialItems = initial.first().budgetItems.size

        guestStore.addBudgetLineItem(pid, "Brass Diya Set", BudgetItemCategory.SAMAGRI, 950, "Aarav")
        val afterAdd = guestStore.festivalPlanProjectsFlow.value.first { it.id == pid }
        assertEquals(initialItems + 1, afterAdd.budgetItems.size)
        val addedItem = afterAdd.budgetItems.last()
        assertFalse(addedItem.isPurchased)

        guestStore.toggleBudgetItemPurchased(pid, addedItem.id)
        val afterPurchase = guestStore.festivalPlanProjectsFlow.value.first { it.id == pid }
        val purchasedItem = afterPurchase.budgetItems.first { it.id == addedItem.id }
        assertTrue(purchasedItem.isPurchased)
        assertEquals(950, purchasedItem.spentInr)

        guestStore.addGuestRsvp(pid, "Mehta Family", 3, GuestDietaryPref.JAIN, "Evening Aarti")
        val addedGuest = guestStore.festivalPlanProjectsFlow.value.first { it.id == pid }.guests.last()
        assertEquals(RsvpStatus.INVITED, addedGuest.status)
        guestStore.cycleGuestRsvpStatus(pid, addedGuest.id)
        val confirmedGuest = guestStore.festivalPlanProjectsFlow.value.first { it.id == pid }.guests.last()
        assertEquals(RsvpStatus.CONFIRMED, confirmedGuest.status)

        val reloadedStore = GuestCalendarStore(context)
        assertEquals(confirmedGuest.status, reloadedStore.festivalPlanProjectsFlow.value.first { it.id == pid }.guests.last().status)
    }

    @Test
    fun celestialSkyCompassEngine_computesHorizontalMoonSunAndAlignment() {
        val snap = CelestialSkyCompassEngine.computeSkyAtIst(
            year = 2026,
            monthOneBased = 10,
            day = 29,
            hour24Ist = 20,
            minuteIst = 15,
            latitudeDeg = 28.6139,
            longitudeDeg = 77.2090,
            language = IndianLanguageRegistry.byCode("en")
        )
        assertTrue(snap.moonAzimuthDeg in 0f..360f)
        assertTrue(snap.moonAltitudeDeg in -90f..90f)
        assertTrue(snap.moonriseAzimuthDeg in 45f..135f)
        assertTrue(snap.sunAzimuthDeg in 0f..360f)
        assertTrue(snap.moonNakshatraLabel.isNotBlank())
        assertTrue(snap.moonRashiLabel.isNotBlank())

        val aligned = CelestialSkyCompassEngine.evaluateAlignment(
            targetName = "Moon",
            deviceAzimuthDeg = snap.moonAzimuthDeg,
            targetAzimuthDeg = snap.moonAzimuthDeg
        )
        assertTrue(aligned.isAligned)

        val turnRight = CelestialSkyCompassEngine.evaluateAlignment(
            targetName = "Moon",
            deviceAzimuthDeg = 40f,
            targetAzimuthDeg = 90f
        )
        assertFalse(turnRight.isAligned)
        assertTrue(turnRight.turnCue.contains("Right", ignoreCase = true))
    }

    @Test
    fun panchangQuizEngine_generatesMultilingualQuestionsAndUpdatesStreak() {
        val langCodes = listOf("en", "hi", "ta", "bn", "or")
        val stateHolidays = HolidayDatabase.forStateAndYear(IndianState.ODISHA, 2026)

        langCodes.forEach { code ->
            val lang = IndianLanguageRegistry.byCode(code)
            val panchang = PanchangEngine.computeForDate(2026, 11, 8, lang, IndianState.ODISHA)
            val quiz = PanchangQuizEngine.generateDailyQuiz(
                year = 2026,
                monthOneBased = 11,
                day = 8,
                panchang = panchang,
                upcomingHolidays = stateHolidays,
                state = IndianState.ODISHA,
                language = lang,
                useNativeNumerals = true
            )
            assertEquals(3, quiz.questions.size)
            quiz.questions.forEach { q ->
                assertEquals(4, q.options.size)
                assertTrue(q.correctIndex in 0..3)
                assertTrue(q.questionText.isNotBlank())
                assertTrue(q.explanation.isNotBlank())
            }
        }

        val qSet = PanchangQuizEngine.generateDailyQuiz(
            year = 2026,
            monthOneBased = 11,
            day = 8,
            panchang = PanchangEngine.computeForDate(2026, 11, 8, IndianLanguageRegistry.byCode("en"), IndianState.ALL_INDIA),
            upcomingHolidays = stateHolidays,
            state = IndianState.ALL_INDIA,
            language = IndianLanguageRegistry.byCode("en")
        )
        qSet.questions.forEachIndexed { idx, q ->
            guestStore.submitQuizAnswer(
                todayIso = "2026-11-08",
                questionIndex = idx,
                optionIndex = q.correctIndex,
                totalQuestions = qSet.questions.size,
                isCorrect = true
            )
        }
        val progress = guestStore.quizProgressFlow.value
        assertEquals(1, progress.currentStreak)
        assertEquals(65, progress.totalXp) // 3 * 15 + 20 daily bonus
        assertTrue("Tithi Seeker" in progress.badges)
    }

    @Test
    fun panchangWidgetAndSmartAutoStore_populateHoraCautionAndProgress() {
        val snap = PanchangWidgetData.buildSnapshotFor(
            year = 2026,
            monthOneBased = 9,
            day = 25,
            dayOfWeekIndex = 5,
            languageCode = "en",
            stateCode = IndianState.DELHI.code,
            useNativeNumerals = false,
            nowMinutesFromMidnight = 10 * 60 + 45
        )
        assertTrue(snap.horaBadgeText.contains("Hora"))
        assertTrue(snap.panchakBhadraBadgeText.isNotBlank())
        assertTrue(snap.liveProgressPercent in 1..100)
        assertTrue(snap.liveProgressLabel.isNotBlank())

        val smartStore = SmartFeaturesAutoStore(context)
        assertFalse(smartStore.wasCautionAlertDispatchedToday("2026-09-25"))
        smartStore.markCautionAlertDispatched("2026-09-25")
        assertTrue(smartStore.wasCautionAlertDispatchedToday("2026-09-25"))
    }
}
