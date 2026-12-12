package com.example

import com.example.data.holidays.AuspiciousDatesDatabase
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayLocalizationCatalog
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.IndianCalendarSystem
import com.example.data.holidays.IndianCalendarSystemMapper
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangTimingKind
import com.example.data.holidays.RegionalCulturalGuide
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.data.holidays.calendarSystem
import com.example.data.holidays.mappedIndianLanguages
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies comprehensive mapping of Indian national holidays, regional festivals, and cultural
 * events to Indian calendar systems and all 23 supported languages (English + 22 Scheduled Languages),
 * as well as localized daily Panchang details (Tithi, Nakshatra, sunrise/sunset, auspicious timings).
 */
class RegionalCalendarSystemAndPanchangTest {

    @Test
    fun allHolidaysMapToValidCalendarSystemsAndIndianLanguages() {
        val all2026 = RegionalCulturalGuide.allHolidaysForYear(2026)
        assertTrue("Expected comprehensive multi-year regional database", all2026.size >= 85)

        val summary = IndianCalendarSystemMapper.calendarSystemSummaryForYear(2026)
        assertTrue("Expected Vikram Samvat festivals", summary[IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR].orEmpty().isNotEmpty())
        assertTrue("Expected Hijri Islamic festivals", summary[IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR].orEmpty().isNotEmpty())
        assertTrue("Expected Nanakshahi Sikh observances", summary[IndianCalendarSystem.NANAKSHAHI_SIKH].orEmpty().isNotEmpty())
        assertTrue("Expected Tamil Solar Vakya festivals", summary[IndianCalendarSystem.TAMIL_SOLAR_VAKYA].orEmpty().isNotEmpty())
        assertTrue("Expected Malayalam Kollavarsham festivals", summary[IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM].orEmpty().isNotEmpty())
        assertTrue("Expected Bengali Bangabda festivals", summary[IndianCalendarSystem.BENGALI_BANGABDA].orEmpty().isNotEmpty())
        assertTrue("Expected Odia Panjika festivals", summary[IndianCalendarSystem.ODIA_ANKA_BIRAJA].orEmpty().isNotEmpty())
        assertTrue("Expected Assamese Bhaskarabda festivals", summary[IndianCalendarSystem.ASSAMESE_BHASKARABDA].orEmpty().isNotEmpty())
        assertTrue("Expected National/Civil holidays", summary[IndianCalendarSystem.GREGORIAN_CIVIL].orEmpty().isNotEmpty())
        assertTrue("Expected Jain Vir Nirvana festivals", summary[IndianCalendarSystem.JAIN_VIR_NIRVANA].orEmpty().isNotEmpty())
        assertTrue("Expected Buddhist/Himalayan festivals", summary[IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR].orEmpty().isNotEmpty())
        assertTrue("Expected Parsi Shenshai/Fasli festivals", summary[IndianCalendarSystem.PARSI_SHENSHAI_FASLI].orEmpty().isNotEmpty())

        all2026.forEach { holiday ->
            val system = holiday.calendarSystem()
            val mappedLangs = holiday.mappedIndianLanguages()
            assertTrue("Holiday ${holiday.id} should map to at least one language", mappedLangs.isNotEmpty())
            assertTrue("Calendar system ${system.name} should have non-blank name", system.defaultName.isNotBlank())
        }

        // Verify iconic regional & religious mappings
        val pongal = all2026.first { it.canonicalPreferenceKey() == "pongal" }
        assertEquals(IndianCalendarSystem.TAMIL_SOLAR_VAKYA, pongal.calendarSystem())
        assertTrue(pongal.mappedIndianLanguages().any { it.code == "ta" })

        val onam = all2026.first { it.canonicalPreferenceKey() == "onam" }
        assertEquals(IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM, onam.calendarSystem())
        assertTrue(onam.mappedIndianLanguages().any { it.code == "ml" })

        val eidFitr = all2026.first { it.canonicalPreferenceKey() == "eid_ul_fitr" }
        assertEquals(IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR, eidFitr.calendarSystem())
        assertTrue(eidFitr.mappedIndianLanguages().any { it.code == "ur" })

        val rathYatra = all2026.first { it.canonicalPreferenceKey() == "rath_yatra" }
        assertEquals(IndianCalendarSystem.ODIA_ANKA_BIRAJA, rathYatra.calendarSystem())
        assertTrue(rathYatra.mappedIndianLanguages().any { it.code == "or" })
    }

    @Test
    fun holidayAndCalendarSystemLabelsSupportAll23Languages() {
        val allLanguages = IndianLanguageRegistry.allLanguages
        assertEquals("Should support English + 22 Scheduled Indian languages", 23, allLanguages.size)

        allLanguages.forEach { lang ->
            HolidayReligion.entries.forEach { religion ->
                val label = religion.localizedLabel(lang.code)
                assertFalse("Religion label blank for ${lang.code}", label.isBlank())
                if (lang.code != "en") {
                    assertNotEquals(
                        "Religion ${religion.name} fell back to English for ${lang.code}",
                        religion.shortLabel,
                        label
                    )
                }
            }

            IndianCalendarSystem.entries.forEach { sys ->
                val localizedSys = sys.localizedName(lang.code)
                assertFalse("Calendar system name blank for ${lang.code}", localizedSys.isBlank())
                if (lang.code != "en") {
                    assertNotEquals(
                        "Calendar system ${sys.name} fell back to English for ${lang.code}",
                        sys.defaultName,
                        localizedSys
                    )
                }
            }

            val republicTitle = HolidayLocalizationCatalog.localizedFestivalName(
                canonicalKey = "republic_day",
                defaultName = "Republic Day",
                explicitLocalizedNames = emptyMap(),
                languageCode = lang.code
            )
            assertFalse(republicTitle.isBlank())
            if (lang.code != "en" && lang.code in setOf("hi", "sa", "ne", "mai", "kok", "doi", "brx", "ks", "sd", "sat", "mni")) {
                assertNotEquals("Republic Day fell back to English for ${lang.code}", "Republic Day", republicTitle)
            }
        }
    }

    @Test
    fun dailyPanchangAndAuspiciousTimingsAreComputedInAll23RegionalLanguages() {
        val allLanguages = IndianLanguageRegistry.allLanguages
        val sampleState = IndianState.MAHARASHTRA

        allLanguages.forEach { lang ->
            val panchang = PanchangEngine.computeForDate(
                year = 2026,
                monthOneBased = 10,
                day = 20,
                language = lang,
                state = sampleState
            )

            assertTrue("Tithi should not be blank for ${lang.code}", panchang.tithiName.isNotBlank())
            assertTrue("Nakshatra should not be blank for ${lang.code}", panchang.nakshatraName.isNotBlank())
            assertTrue("Yoga should not be blank for ${lang.code}", panchang.yogaName.isNotBlank())
            assertTrue("Karana should not be blank for ${lang.code}", panchang.karanaName.isNotBlank())
            assertTrue("Sunrise should not be blank for ${lang.code}", panchang.sunriseTime.isNotBlank())
            assertTrue("Sunset should not be blank for ${lang.code}", panchang.sunsetTime.isNotBlank())
            assertTrue("Abhijit Muhurat should not be blank for ${lang.code}", panchang.abhijitMuhurat.isNotBlank())
            assertTrue("Amrit Kaal should not be blank for ${lang.code}", panchang.amritKaal.isNotBlank())
            assertTrue("Brahma Muhurta should not be blank for ${lang.code}", panchang.brahmaMuhurta.isNotBlank())
            assertTrue("Rahu Kaal should not be blank for ${lang.code}", panchang.rahuKaal.isNotBlank())

            PanchangTimingKind.entries.forEach { kind ->
                val title = TraditionalPanchangLocalization.timingTitle(lang.code, kind)
                val guidance = TraditionalPanchangLocalization.timingGuidance(lang.code, kind)
                assertFalse("Timing title blank for ${lang.code} / $kind", title.isBlank())
                assertFalse("Timing guidance blank for ${lang.code} / $kind", guidance.isBlank())
            }

            val janDates = AuspiciousDatesDatabase.auspiciousDatesForMonth(2026, 1, lang.code)
            assertTrue("Expected Makara Sankranti / Ekadashi / Purnima in Jan 2026 for ${lang.code}", janDates.isNotEmpty())
        }
    }
}
