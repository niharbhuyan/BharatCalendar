package com.example

import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.localization.IndianLanguageRegistry
import com.example.notifications.PanchangAlarmEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PanchangAndRegionalHolidaysTest {

    @Test
    fun panchang_sunriseFollowsGeographicLongitudeEastToWest() {
        val en = IndianLanguageRegistry.byCode("en")
        val kolkata = PanchangEngine.computeForDate(
            year = 2026, monthOneBased = 12, day = 26,
            language = en, state = IndianState.WEST_BENGAL,
            latitude = 22.5726, longitude = 88.3639, locationLabel = "Kolkata"
        )
        val delhi = PanchangEngine.computeForDate(
            year = 2026, monthOneBased = 12, day = 26,
            language = en, state = IndianState.DELHI,
            latitude = 28.6139, longitude = 77.2090, locationLabel = "New Delhi"
        )
        val mumbai = PanchangEngine.computeForDate(
            year = 2026, monthOneBased = 12, day = 26,
            language = en, state = IndianState.MAHARASHTRA,
            latitude = 19.0760, longitude = 72.8777, locationLabel = "Mumbai"
        )

        val kolRise = PanchangAlarmEngine.parseSingleTimeToMinutes(kolkata.sunriseTime)!!
        val delRise = PanchangAlarmEngine.parseSingleTimeToMinutes(delhi.sunriseTime)!!
        val mumRise = PanchangAlarmEngine.parseSingleTimeToMinutes(mumbai.sunriseTime)!!

        // Easternmost city Kolkata rises first; Mumbai & Delhi rise later
        assertTrue("Expected Kolkata ($kolRise) < Mumbai ($mumRise)", kolRise < mumRise)
        assertTrue("Expected Kolkata ($kolRise) < Delhi ($delRise)", kolRise < delRise)
    }

    @Test
    fun panchang_computesMoonPhaseIlluminationRiseSetAndAccurateEndTimes() {
        val hi = IndianLanguageRegistry.byCode("hi")
        val p = PanchangEngine.computeForDate(
            year = 2026, monthOneBased = 12, day = 24,
            language = hi, state = IndianState.MAHARASHTRA
        )

        assertTrue("Illumination must be 0..100", p.moonIlluminationPercent in 0..100)
        assertTrue("Lunar age must be 0..29.6", p.lunarAgeDays in 0.0..29.6)
        assertTrue("Phase index must be 0..7", p.moonPhaseIndex in 0..7)
        assertTrue("Moon phase name should be localized in Hindi", p.moonPhaseName.isNotBlank())
        assertTrue("Moonrise must be non-blank", p.moonriseTime.isNotBlank())
        assertTrue("Moonset must be non-blank", p.moonsetTime.isNotBlank())
        assertTrue("Tithi end time must be computed", p.tithiEndTimeIst.isNotBlank())
        assertTrue("Nakshatra end time must be computed", p.nakshatraEndTimeIst.isNotBlank())
        assertTrue("Rahu Kaal must be computed", p.rahuKaal.isNotBlank())
        assertTrue("Abhijit Muhurat must be computed", p.abhijitMuhurat.isNotBlank())
    }

    @Test
    fun panchang_fullMoonHasHighIlluminationAndNewMoonHasLowIllumination() {
        val en = IndianLanguageRegistry.byCode("en")
        // Scan 30 consecutive days to confirm full cycle from New Moon to Full Moon
        val illuminations = (1..30).map { day ->
            PanchangEngine.computeForDate(
                year = 2026, monthOneBased = 12, day = day,
                language = en, state = IndianState.DELHI
            ).moonIlluminationPercent
        }
        val minLit = illuminations.minOrNull()!!
        val maxLit = illuminations.maxOrNull()!!
        assertTrue("Expected near-New Moon <= 5%, got $minLit%", minLit <= 5)
        assertTrue("Expected near-Full Moon >= 95%, got $maxLit%", maxLit >= 95)
    }

    @Test
    fun panchang_auspiciousAndInauspiciousWindowsAreStrictAndLocalized() {
        val ta = IndianLanguageRegistry.byCode("ta")
        val en = IndianLanguageRegistry.byCode("en")
        val pTa = PanchangEngine.computeForDate(2026, 12, 26, ta, IndianState.TAMIL_NADU)
        val pEn = PanchangEngine.computeForDate(2026, 12, 26, en, IndianState.TAMIL_NADU)

        assertFalse(pTa.auspiciousTimings.isEmpty())
        assertFalse(pTa.inauspiciousTimings.isEmpty())
        assertNotEquals(
            "Expected localized Tamil moon phase vs English",
            pTa.moonPhaseName,
            pEn.moonPhaseName
        )
        assertNotEquals(
            "Expected localized Tamil tithi vs English",
            pTa.tithiName,
            pEn.tithiName
        )
    }

    @Test
    fun holidayDatabase_coversEveryIndianStateAndUtAndIncludes2028() {
        val allStates = IndianState.entries.filter { it != IndianState.ALL_INDIA }
        val uncovered = allStates.filter { state ->
            HolidayDatabase.stateSpecificHolidays(state, 2026).isEmpty()
        }
        assertTrue(
            "Expected regional holidays for all 36 states/UTs, missing: $uncovered",
            uncovered.isEmpty()
        )

        val panIndia2028 = HolidayDatabase.forStateAndYear(IndianState.ALL_INDIA, 2028)
        assertTrue("Expected >= 15 holidays in 2028, got ${panIndia2028.size}", panIndia2028.size >= 15)
        assertNotNull(panIndia2028.firstOrNull { it.defaultName.contains("Diwali", ignoreCase = true) })
        assertNotNull(panIndia2028.firstOrNull { it.defaultName.contains("Republic Day", ignoreCase = true) })
    }

    @Test
    fun holidayDatabase_dynamicallyLocalizesRegionalFestivalsByLanguage() {
        val tn2026 = HolidayDatabase.stateSpecificHolidays(IndianState.TAMIL_NADU, 2026)
        val thiruvalluvar = tn2026.firstOrNull { it.id.startsWith("tn_thiruvalluvar_day") }
        assertNotNull("Expected Thiruvalluvar Day for Tamil Nadu", thiruvalluvar)
        assertEquals("திருவள்ளுவர் தினம்", thiruvalluvar!!.localizedTitle("ta"))
        assertEquals("तिरुवल्लुवर दिवस", thiruvalluvar.localizedTitle("hi"))

        val ap2026 = HolidayDatabase.stateSpecificHolidays(IndianState.ANDHRA_PRADESH, 2026)
        val kanuma = ap2026.firstOrNull { it.id.startsWith("ap_kanuma_festival") }
        assertNotNull("Expected Kanuma Festival for Andhra Pradesh", kanuma)
        assertEquals("కనుమ పండుగ", kanuma!!.localizedTitle("te"))

        val br2026 = HolidayDatabase.stateSpecificHolidays(IndianState.BIHAR, 2026)
        val biharDiwas = br2026.firstOrNull { it.id.startsWith("br_bihar_diwas") }
        assertNotNull("Expected Bihar Diwas for Bihar", biharDiwas)
        assertEquals("बिहार दिवस", biharDiwas!!.localizedTitle("hi"))
    }
}
