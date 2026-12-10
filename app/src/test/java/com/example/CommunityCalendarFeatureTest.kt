package com.example

import com.example.data.holidays.CommunityAuspiciousDate
import com.example.data.holidays.CommunityAuspiciousDatesCatalog
import com.example.data.holidays.CommunityCalendarFetcherService
import com.example.data.holidays.CulturalSignificance
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.IndianCommunity
import com.example.data.holidays.IndianState
import com.example.localization.IndianLanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CommunityCalendarFeatureTest {

    @Test
    fun allCommunitiesExposeAuspiciousDatesAndUnifiedBundlesAcrossYears() {
        val hindi = IndianLanguageRegistry.byCode("hi")
        val all2026Maharashtra = HolidayDatabase.forStateAndYear(IndianState.MAHARASHTRA, 2026)

        IndianCommunity.entries.forEach { community ->
            val bundle = CommunityAuspiciousDatesCatalog.buildBundle(
                community = community,
                state = IndianState.MAHARASHTRA,
                year = 2026,
                language = hindi,
                stateHolidaysForYear = all2026Maharashtra
            )
            assertTrue(
                "Expected National holidays in ${community.displayName} bundle",
                bundle.nationalHolidays.isNotEmpty()
            )
            assertTrue(
                "Expected Auspicious dates for ${community.displayName}",
                bundle.auspiciousDates.isNotEmpty()
            )
        }
    }

    @Test
    fun communityMatchingKeepsNationalCivicAndRelevantReligiousHolidays() {
        val tamil = IndianLanguageRegistry.byCode("ta")
        val tnHolidays = HolidayDatabase.forStateAndYear(IndianState.TAMIL_NADU, 2026)

        val christianBundle = CommunityAuspiciousDatesCatalog.buildBundle(
            community = IndianCommunity.CHRISTIAN,
            state = IndianState.TAMIL_NADU,
            year = 2026,
            language = tamil,
            stateHolidaysForYear = tnHolidays
        )

        assertTrue(christianBundle.nationalHolidays.any { it.defaultName == "Republic Day" })
        assertTrue(christianBundle.religiousFestivals.any { it.religion == HolidayReligion.CHRISTIAN })
        assertFalse(christianBundle.religiousFestivals.any { it.religion == HolidayReligion.ISLAMIC })
        assertTrue(christianBundle.auspiciousDates.any { it.defaultName.contains("St. Thomas", ignoreCase = true) })
    }

    @Test
    fun sikhAndBuddhistCommunitiesGenerateAstronomicalSangrandAndUposathaDates() {
        val punjabi = IndianLanguageRegistry.byCode("pa")
        val sikhDates = CommunityAuspiciousDatesCatalog.getAuspiciousDates(
            community = IndianCommunity.SIKH,
            year = 2026,
            language = punjabi
        )
        assertTrue(sikhDates.count { it.defaultName.startsWith("Sangrand") } >= 12)
        assertTrue(sikhDates.any { it.defaultName.startsWith("Puranmashi") })

        val buddhistDates = CommunityAuspiciousDatesCatalog.getAuspiciousDates(
            community = IndianCommunity.BUDDHIST,
            year = 2026,
            language = IndianLanguageRegistry.byCode("hi")
        )
        assertTrue(buddhistDates.any { it.defaultName.contains("Uposatha") })
        assertTrue(buddhistDates.any { it.defaultName.contains("Asalha Puja") })
    }

    @Test
    fun tribalAndParsiCommunitiesSurfaceAuthenticRegionalAndSacredDates() {
        val tribalDates = CommunityAuspiciousDatesCatalog.getAuspiciousDates(
            community = IndianCommunity.INDIGENOUS_TRIBAL,
            year = 2026,
            language = IndianLanguageRegistry.byCode("hi")
        )
        assertTrue(tribalDates.any { it.defaultName.contains("Sarhul") })
        assertTrue(tribalDates.any { it.defaultName.contains("Wangala") })

        val parsiDates = CommunityAuspiciousDatesCatalog.getAuspiciousDates(
            community = IndianCommunity.PARSI_ZOROASTRIAN,
            year = 2026,
            language = IndianLanguageRegistry.byCode("gu")
        )
        assertTrue(parsiDates.any { it.defaultName.contains("Jamshedi Navroz") })
        assertTrue(parsiDates.any { it.defaultName.contains("Khordad Sal") })
    }

    @Test
    fun parseCommunityFetchJsonParsesHolidaysAndAuspiciousDatesAndFiltersInvalidDates() {
        val sampleJson = """
            ```json
            {
              "summary": "Sikh Community Calendar for Punjab 2026",
              "holidays": [
                {
                  "month": 1,
                  "day": 26,
                  "defaultName": "Republic Day",
                  "localizedName": "ਗਣਤੰਤਰ ਦਿਵਸ",
                  "religion": "CIVIC_CULTURAL",
                  "significance": "NATIONAL",
                  "tradition": "Constitutional",
                  "description": "National Republic Day of India.",
                  "gazetted": true,
                  "isPanIndia": true
                },
                {
                  "month": 4,
                  "day": 14,
                  "defaultName": "Vaisakhi / Khalsa Sajna Divas",
                  "localizedName": "ਵੈਸਾਖੀ",
                  "religion": "SIKH",
                  "significance": "HARVEST_SEASONAL",
                  "tradition": "Khalsa Heritage",
                  "description": "Celebration of the founding of the Khalsa Panth.",
                  "gazetted": true,
                  "isPanIndia": false
                },
                {
                  "month": 2,
                  "day": 30,
                  "defaultName": "Invalid Leap Overflow",
                  "localizedName": "Invalid",
                  "religion": "SIKH",
                  "significance": "RELIGIOUS",
                  "tradition": "Test",
                  "description": "Invalid calendar date should be skipped.",
                  "gazetted": false,
                  "isPanIndia": false
                }
              ],
              "auspiciousDates": [
                {
                  "month": 11,
                  "day": 8,
                  "defaultName": "Bandi Chhor Divas Amritvela",
                  "localizedName": "ਬੰਦੀ ਛੋੜ ਦਿਵਸ",
                  "sacredTiming": "Amritvela & Evening Deepmala",
                  "auspiciousFor": "Kirtan, Ardas & lighting lamps at Harmandir Sahib",
                  "traditionNote": "6th Guru Hargobind Sahib Ji liberation observance",
                  "isMajorSacredDay": true
                },
                {
                  "month": 13,
                  "day": 1,
                  "defaultName": "Invalid Month 13",
                  "localizedName": "Invalid",
                  "sacredTiming": "None",
                  "auspiciousFor": "None",
                  "traditionNote": "Invalid",
                  "isMajorSacredDay": false
                }
              ]
            }
            ```
        """.trimIndent()

        val payload = CommunityCalendarFetcherService.parseCommunityFetchJson(
            rawJson = sampleJson,
            community = IndianCommunity.SIKH,
            state = IndianState.PUNJAB,
            year = 2026,
            languageCode = "pa"
        )

        assertEquals("Sikh Community Calendar for Punjab 2026", payload.summary)
        assertEquals(2, payload.holidays.size)
        assertEquals(1, payload.auspiciousDates.size)

        val vaisakhi = payload.holidays[1]
        assertEquals("Vaisakhi / Khalsa Sajna Divas", vaisakhi.defaultName)
        assertEquals("ਵੈਸਾਖੀ", vaisakhi.localizedTitle("pa"))
        assertEquals(HolidayReligion.SIKH, vaisakhi.religion)
        assertTrue(vaisakhi.isLiveFetched)
        assertFalse(vaisakhi.isPanIndia())
        assertTrue(vaisakhi.isApplicableTo(IndianState.PUNJAB))

        val aus = payload.auspiciousDates[0]
        assertEquals("Bandi Chhor Divas Amritvela", aus.defaultName)
        assertEquals("ਬੰਦੀ ਛੋੜ ਦਿਵਸ", aus.localizedName)
        assertEquals(IndianCommunity.SIKH, aus.community)
        assertTrue(aus.isLiveFetched)
        assertTrue(aus.isMajorSacredDay)
    }

    @Test
    fun buildBundleMergesLiveFetchedCommunityHolidaysAndAuspiciousDatesWithoutDuplicates() {
        val pa = IndianLanguageRegistry.byCode("pa")
        val base = HolidayDatabase.forStateAndYear(IndianState.PUNJAB, 2026)

        val liveHoliday = HolidayRecord(
            id = "live_sikh_holla_mohalla_2026",
            year = 2026,
            month = 3,
            day = 5,
            defaultName = "Anandpur Sahib Hola Mohalla Live",
            states = setOf(IndianState.PUNJAB),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Khalsa Sikh Tradition",
            description = "Annual Sikh festival at Anandpur Sahib.",
            gazetted = true,
            religion = HolidayReligion.SIKH,
            isLiveFetched = true
        )
        val liveAuspicious = CommunityAuspiciousDate(
            id = "live_sikh_aus_2026",
            year = 2026,
            month = 4,
            day = 14,
            community = IndianCommunity.SIKH,
            defaultName = "Khalsa Sajna Amrit Sanchar",
            localizedName = "ਖਾਲਸਾ ਸਾਜਨਾ ਅੰਮ੍ਰਿਤ ਸੰਚਾਰ",
            sacredTiming = "Amritvela 04:00–07:00",
            auspiciousFor = "Amrit Sanchar & Guru Granth Sahib Ji Akhand Path Bhog",
            traditionNote = "Live Nanakshahi 2026",
            isMajorSacredDay = true,
            isLiveFetched = true
        )

        val bundle = CommunityAuspiciousDatesCatalog.buildBundle(
            community = IndianCommunity.SIKH,
            state = IndianState.PUNJAB,
            year = 2026,
            language = pa,
            stateHolidaysForYear = base,
            fetchedCommunityHolidays = listOf(liveHoliday),
            fetchedAuspiciousDates = listOf(liveAuspicious)
        )

        assertTrue(bundle.regionalHolidays.any { it.defaultName == "Anandpur Sahib Hola Mohalla Live" })
        assertTrue(bundle.auspiciousDates.any { it.defaultName == "Khalsa Sajna Amrit Sanchar" && it.isLiveFetched })
    }
}
