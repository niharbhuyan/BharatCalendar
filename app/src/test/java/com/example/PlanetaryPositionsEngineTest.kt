package com.example

import com.example.data.panchang.Navagraha
import com.example.data.panchang.PlanetaryPositionsEngine
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PlanetaryPositionsEngineTest {

    private val english = IndianLanguageRegistry.byCode("en")
    private val hindi = IndianLanguageRegistry.byCode("hi")

    @Test
    fun computeSnapshotReturnsAllNineNavagrahasWithValidSiderealCoordinates() {
        val snapshot = PlanetaryPositionsEngine.computeSnapshot(
            year = 2026,
            monthOneBased = 12,
            day = 12,
            hourIst = 6.0,
            language = english
        )

        assertEquals("2026-12-12", snapshot.dateIso)
        assertEquals(9, snapshot.positions.size)
        assertTrue(snapshot.ayanamsaDeg in 23.5..25.0)

        snapshot.positions.forEach { pos ->
            assertTrue("Longitude out of range for ${pos.graha}", pos.siderealLongitudeDeg in 0.0..360.0)
            assertTrue("Degree in rashi out of range", pos.degreeInRashi in 0.0..30.0)
            assertTrue("Nakshatra out of range", pos.nakshatraIndex in 0..26)
            assertTrue("Pada out of range", pos.nakshatraPada in 1..4)
            assertTrue("Progress fraction out of range", pos.rashiProgressFraction in 0f..1f)
            assertTrue(pos.nakshatraName.isNotBlank())
        }

        // Rahu and Ketu must be exactly 180 degrees apart and always retrograde
        val rahu = snapshot.positionOf(Navagraha.RAHU)
        val ketu = snapshot.positionOf(Navagraha.KETU)
        val diff = abs(rahu.siderealLongitudeDeg - ketu.siderealLongitudeDeg)
        val sep = if (diff > 180.0) 360.0 - diff else diff
        assertEquals(180.0, sep, 0.05)
        assertTrue(rahu.isRetrograde)
        assertTrue(ketu.isRetrograde)
    }

    @Test
    fun sunSiderealLongitudeMatchesMeshaAndMakaraSankrantiSeasons() {
        // April 15 is right after Mesha Sankranti -> Sun enters Mesha (Aries, 0..5 deg)
        val meshaSnapshot = PlanetaryPositionsEngine.computeSnapshot(2026, 4, 15, 6.0, english)
        val sunMesha = meshaSnapshot.positionOf(Navagraha.SURYA)
        assertEquals(VedicRashi.MESHA, sunMesha.rashi)
        assertTrue(sunMesha.degreeInRashi in 0.0..6.0)

        // January 16 is right after Makara Sankranti -> Sun is in Makara (Capricorn, 270..276 deg)
        val makaraSnapshot = PlanetaryPositionsEngine.computeSnapshot(2026, 1, 16, 6.0, hindi)
        val sunMakara = makaraSnapshot.positionOf(Navagraha.SURYA)
        assertEquals(VedicRashi.MAKARA, sunMakara.rashi)
        assertTrue(sunMakara.degreeInRashi in 0.0..6.0)
    }

    @Test
    fun annualTransitSeriesProducesTwelveMonthlySamplesForTrackedGrahas() {
        val seriesList = PlanetaryPositionsEngine.computeAnnualTransitSeries(2026)
        assertEquals(7, seriesList.size)
        seriesList.forEach { series ->
            assertEquals(2026, series.year)
            assertEquals(12, series.monthlyPoints.size)
            assertTrue(series.rashiIngressSummary.isNotBlank())
            series.monthlyPoints.forEachIndexed { idx, pt ->
                assertEquals(idx + 1, pt.monthOneBased)
                assertTrue(pt.siderealLongitudeDeg in 0.0..360.0)
            }
        }
    }
}
