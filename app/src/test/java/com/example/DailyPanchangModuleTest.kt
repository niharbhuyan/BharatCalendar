package com.example

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.panchang.PanchangLocationCatalog
import com.example.localization.IndianLanguageRegistry
import com.example.viewmodel.CalendarDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyPanchangModuleTest {

    @Test
    fun computeForCurrentDateReturnsAllFourLimbsWithTimingsAndProgress() {
        val today = CalendarDate.today()
        val lang = IndianLanguageRegistry.byCode("en")
        val panchang = PanchangEngine.computeForDate(
            year = today.year,
            monthOneBased = today.month,
            day = today.day,
            language = lang,
            state = IndianState.ODISHA,
            latitude = 20.2961,
            longitude = 85.8245,
            locationLabel = "Bhubaneswar, Odisha"
        )

        assertEquals(today.toIso(), panchang.dateIso)
        assertTrue("Tithi name must not be blank", panchang.tithiName.isNotBlank())
        assertTrue("Nakshatra name must not be blank", panchang.nakshatraName.isNotBlank())
        assertTrue("Yoga name must not be blank", panchang.yogaName.isNotBlank())
        assertTrue("Karana name must not be blank", panchang.karanaName.isNotBlank())

        assertTrue("Tithi number in 1..15", panchang.tithiNumber in 1..15)
        assertTrue("Nakshatra Pada in 1..4", panchang.nakshatraPada in 1..4)
        assertTrue("Tithi end time present", panchang.tithiEndTimeIst.isNotBlank())
        assertTrue("Nakshatra end time present", panchang.nakshatraEndTimeIst.isNotBlank())
        assertTrue("Yoga end time present", panchang.yogaEndTimeIst.isNotBlank())
        assertTrue("Karana end time present", panchang.karanaEndTimeIst.isNotBlank())

        assertTrue("Next Tithi name present", panchang.nextTithiName.isNotBlank())
        assertTrue("Next Nakshatra name present", panchang.nextNakshatraName.isNotBlank())
        assertTrue("Next Yoga name present", panchang.nextYogaName.isNotBlank())
        assertTrue("Next Karana name present", panchang.nextKaranaName.isNotBlank())

        assertTrue("Tithi progress in 1..99", panchang.tithiProgressPercent in 1..99)
        assertTrue("Nakshatra progress in 1..99", panchang.nakshatraProgressPercent in 1..99)
        assertTrue("Yoga progress in 1..99", panchang.yogaProgressPercent in 1..99)
        assertTrue("Karana progress in 1..99", panchang.karanaProgressPercent in 1..99)

        assertTrue("Moon Rashi present", panchang.moonRashiName.isNotBlank())
        assertTrue("Sun Rashi present", panchang.sunRashiName.isNotBlank())
        assertTrue("Coordinates label formatted", panchang.coordinatesLabel.contains("20.30°N"))
    }

    @Test
    fun locationAccuracyReflectsEastWestAndNorthSouthSolarDifferences() {
        val lang = IndianLanguageRegistry.byCode("en")
        // Guwahati (91.74°E) vs Dwarka (68.97°E) — ~22.7° longitude difference (~91 minutes earlier sunrise in Guwahati)
        val guwahati = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 6,
            day = 21,
            language = lang,
            state = IndianState.ASSAM,
            latitude = 26.1445,
            longitude = 91.7362,
            locationLabel = "Guwahati, Assam"
        )
        val dwarka = PanchangEngine.computeForDate(
            year = 2026,
            monthOneBased = 6,
            day = 21,
            language = lang,
            state = IndianState.GUJARAT,
            latitude = 22.2442,
            longitude = 68.9685,
            locationLabel = "Dwarka, Gujarat"
        )

        assertNotEquals("Sunrise must differ between Guwahati and Dwarka", guwahati.sunriseTime, dwarka.sunriseTime)
        assertNotEquals("Sunset must differ between Guwahati and Dwarka", guwahati.sunsetTime, dwarka.sunsetTime)
        assertNotEquals("Solar noon must differ between Guwahati and Dwarka", guwahati.solarNoonTime, dwarka.solarNoonTime)
        assertNotEquals("Abhijit Muhurat must adjust for local solar noon", guwahati.abhijitMuhurat, dwarka.abhijitMuhurat)
        assertNotEquals("Rahu Kaal must adjust for local sunrise and day length", guwahati.rahuKaal, dwarka.rahuKaal)
        assertNotEquals("Coordinates badge must reflect selected city", guwahati.coordinatesLabel, dwarka.coordinatesLabel)
    }

    @Test
    fun dualSnapshotComputesUdayaSunriseAndLiveObservationMoments() {
        val snapshot = PanchangLocationCatalog.computeDualSnapshot(
            year = 2026,
            monthOneBased = 10,
            day = 20,
            observationMinuteIst = 21 * 60, // 09:00 PM IST (~15 hours after sunrise)
            language = IndianLanguageRegistry.byCode("hi"),
            state = IndianState.UTTAR_PRADESH,
            latitude = 25.3176,
            longitude = 82.9739,
            locationLabel = "Varanasi (Kashi)"
        )

        assertEquals(21 * 60, snapshot.observationMinuteIst)
        // After ~15 hours of lunar motion (~8° elongation), the Tithi progress at 9 PM must differ from sunrise
        assertNotEquals(
            "Tithi progress or index changes between local sunrise and 9:00 PM IST",
            snapshot.udayaSunrisePanchang.tithiIndex * 100 + snapshot.udayaSunrisePanchang.tithiProgressPercent,
            snapshot.liveMomentPanchang.tithiIndex * 100 + snapshot.liveMomentPanchang.tithiProgressPercent
        )
    }

    @Test
    fun locationCatalogProvidesCuratedCitiesAndStateFiltering() {
        assertTrue("Catalog has at least 25 Indian cities", PanchangLocationCatalog.allPresets.size >= 25)

        val ujjainMatches = PanchangLocationCatalog.searchPresets("Ujjain")
        assertFalse("Ujjain meridian preset exists", ujjainMatches.isEmpty())
        assertEquals(IndianState.MADHYA_PRADESH, ujjainMatches.first().state)

        val odishaPresets = PanchangLocationCatalog.presetsForState(IndianState.ODISHA)
        assertTrue(
            "Odisha presets include Puri and Bhubaneswar",
            odishaPresets.any { it.cityName.contains("Puri") } &&
                odishaPresets.any { it.cityName.contains("Bhubaneswar") }
        )
    }
}
