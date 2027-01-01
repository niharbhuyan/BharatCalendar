package com.example

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.AyurvedicDosha
import com.example.data.panchang.VratDietType
import com.example.data.panchang.VratFastingDietGuideEngine
import com.example.data.panchang.VratParanaTrackerEngine
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VratFastingDietGuideTest {

    private val english = IndianLanguageRegistry.byCode("en")

    private fun samplePanchang(
        dateIso: String = "2026-12-26",
        tithiName: String = "Dvitiya",
        tithiNumber: Int = 2,
        tithiIndex: Int = 1,
        pakshaName: String = "Krishna Paksha"
    ): PanchangInfo = PanchangInfo(
        dateIso = dateIso,
        locationLabel = "Delhi",
        latitude = 28.6139,
        longitude = 77.2090,
        isGpsLocation = false,
        tithiName = tithiName,
        tithiNumber = tithiNumber,
        pakshaName = pakshaName,
        hinduMasaName = "Pausha",
        nakshatraName = "Pushya",
        yogaName = "Siddha",
        karanaName = "Bava",
        sunriseTime = "07:10 AM",
        sunsetTime = "05:31 PM",
        vikramSamvat = 2083,
        sakaSamvat = 1948,
        abhijitMuhurat = "12:00 PM – 12:42 PM",
        rahuKaal = "09:45 AM – 11:03 AM",
        tithiIndex = tithiIndex
    )

    @Test
    fun allThreeVratTraditionsHaveRecipesProtocolsAndUniqueIngredientIds() {
        val allIngredientIds = mutableSetOf<String>()
        VratDietType.entries.forEach { vratType ->
            val recipes = VratFastingDietGuideEngine.filterRecipes(vratType)
            assertEquals(4, recipes.size)
            recipes.forEach { recipe ->
                assertTrue(recipe.ingredients.isNotEmpty())
                assertTrue(recipe.steps.isNotEmpty())
                assertTrue(recipe.ayurvedicBenefit.isNotBlank())
                assertTrue(recipe.paranaOrOfferingNote.isNotBlank())
                recipe.ingredients.forEach { ing ->
                    assertTrue("Duplicate ingredient id ${ing.id}", allIngredientIds.add(ing.id))
                }
            }

            val protocol = VratFastingDietGuideEngine.protocolFor(vratType)
            assertTrue(protocol.recommendedFoods.size >= 4)
            assertTrue(protocol.strictlyAvoidFoods.size >= 3)
            assertTrue(protocol.hydrationPlan.size >= 4)
            assertTrue(protocol.paranaProtocol.isNotBlank())
            AyurvedicDosha.entries.forEach { dosha ->
                assertNotNull(protocol.doshaGuidance[dosha])
            }
        }
    }

    @Test
    fun doshaFilteringMatchesRequestedDoshaOrTridoshicRecipes() {
        val pittaNavratri = VratFastingDietGuideEngine.filterRecipes(
            vratType = VratDietType.NAVRATRI,
            doshaFilter = AyurvedicDosha.PITTA
        )
        assertTrue(pittaNavratri.isNotEmpty())
        assertTrue(
            pittaNavratri.all {
                it.doshaBenefit == AyurvedicDosha.PITTA || it.doshaBenefit == AyurvedicDosha.TRIDOSHIC
            }
        )

        val vataEkadashi = VratFastingDietGuideEngine.filterRecipes(
            vratType = VratDietType.EKADASHI,
            doshaFilter = AyurvedicDosha.VATA
        )
        assertTrue(vataEkadashi.isNotEmpty())
        assertTrue(
            vataEkadashi.all {
                it.doshaBenefit == AyurvedicDosha.VATA || it.doshaBenefit == AyurvedicDosha.TRIDOSHIC
            }
        )
    }

    @Test
    fun detectsActiveEkadashiAndSankashtiChaturthiFromTithiAndUpcomingWindowFromSchedule() {
        val ekadashiPanchang = samplePanchang(
            dateIso = "2026-12-20",
            tithiName = "Ekadashi",
            tithiNumber = 11,
            tithiIndex = 10,
            pakshaName = "Shukla Paksha"
        )
        val ekadashiMatch = VratFastingDietGuideEngine.detectActiveOrNearestVrat(
            panchang = ekadashiPanchang,
            vratWindows = emptyList(),
            selectedDateIso = "2026-12-20"
        )
        assertEquals(VratDietType.EKADASHI, ekadashiMatch.activeTodayVrat)
        assertEquals(VratDietType.EKADASHI, ekadashiMatch.recommendedVrat)

        val sankashtiPanchang = samplePanchang(
            dateIso = "2026-12-28",
            tithiName = "Chaturthi",
            tithiNumber = 4,
            tithiIndex = 18,
            pakshaName = "Krishna Paksha"
        )
        val sankashtiMatch = VratFastingDietGuideEngine.detectActiveOrNearestVrat(
            panchang = sankashtiPanchang,
            vratWindows = emptyList(),
            selectedDateIso = "2026-12-28"
        )
        assertEquals(VratDietType.SANKASHTI_CHATURTHI, sankashtiMatch.activeTodayVrat)

        val schedule = VratParanaTrackerEngine.buildUpcomingSchedule(
            fromYear = 2026,
            fromMonth = 12,
            fromDay = 26,
            daysToScan = 60,
            language = english,
            state = IndianState.MAHARASHTRA
        )
        val regularPanchang = PanchangEngine.computeForDate(2026, 12, 26, english, IndianState.MAHARASHTRA)
        val upcomingMatch = VratFastingDietGuideEngine.detectActiveOrNearestVrat(
            panchang = regularPanchang,
            vratWindows = schedule,
            selectedDateIso = "2026-12-26"
        )
        if (upcomingMatch.activeTodayVrat == null) {
            assertNotNull(upcomingMatch.matchedWindow)
            assertNull(upcomingMatch.activeTodayVrat)
        }
    }
}
