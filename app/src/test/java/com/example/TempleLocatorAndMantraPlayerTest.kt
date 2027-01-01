package com.example

import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.StotraCategory
import com.example.data.panchang.TempleHeritageCategory
import com.example.data.panchang.TempleHeritageLocatorEngine
import com.example.data.panchang.TempleRegionFilter
import com.example.data.panchang.VedicMantraStotraEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TempleLocatorAndMantraPlayerTest {

    private fun samplePanchang(tithiName: String = "Dvitiya"): PanchangInfo = PanchangInfo(
        dateIso = "2026-12-27",
        locationLabel = "Delhi",
        latitude = 28.6139,
        longitude = 77.2090,
        isGpsLocation = false,
        tithiName = tithiName,
        tithiNumber = 2,
        pakshaName = "Krishna Paksha",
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
        tithiIndex = 1
    )

    @Test
    fun templeCatalogContainsPanIndiaSitesWithValidLinksAndFestivals() {
        val sites = TempleHeritageLocatorEngine.SITES
        assertTrue(sites.size >= 15)
        val ids = sites.map { it.id }.toSet()
        assertEquals(sites.size, ids.size)

        sites.forEach { site ->
            assertTrue("${site.id} lat out of India bounds", site.latitude in 6.0..36.0)
            assertTrue("${site.id} lon out of India bounds", site.longitude in 68.0..98.0)
            assertTrue("${site.id} missing https darshan URL", site.liveDarshanUrl.startsWith("https://"))
            assertTrue("${site.id} missing festival schedules", site.festivalSchedules.isNotEmpty())

            val geoUri = TempleHeritageLocatorEngine.googleMapsGeoUri(site)
            val searchUrl = TempleHeritageLocatorEngine.googleMapsSearchUrl(site)
            val directionsUrl = TempleHeritageLocatorEngine.googleMapsDirectionsUrl(site)
            assertTrue(geoUri.startsWith("geo:${site.latitude},${site.longitude}"))
            assertTrue(searchUrl.startsWith("https://www.google.com/maps/search/?api=1&query="))
            assertTrue(directionsUrl.startsWith("https://www.google.com/maps/dir/?api=1&destination=${site.latitude},${site.longitude}"))
        }
    }

    @Test
    fun gpsProximitySortingReturnsNearestSitesForUserCoordinates() {
        // Bhubaneswar coordinates -> Puri Srimandira & Konark Sun Temple should be nearest (< 70 km)
        val nearBhubaneswar = TempleHeritageLocatorEngine.locateSites(
            userLat = 20.2961,
            userLon = 85.8245
        )
        assertTrue(nearBhubaneswar.isNotEmpty())
        val topThreeIds = nearBhubaneswar.take(3).map { it.site.id }.toSet()
        assertTrue(topThreeIds.contains("puri_srimandira") || topThreeIds.contains("konark_sun_temple"))
        assertTrue(nearBhubaneswar.first().distanceKm < 80.0)
        assertTrue(nearBhubaneswar.first().cardinalDirection in setOf("N", "NE", "E", "SE", "S", "SW", "W", "NW"))

        // Verify ascending sort order
        for (i in 0 until nearBhubaneswar.lastIndex) {
            assertTrue(nearBhubaneswar[i].distanceKm <= nearBhubaneswar[i + 1].distanceKm)
        }

        // Mumbai coordinates -> Siddhivinayak Mumbai should be #1 within 15 km
        val nearMumbai = TempleHeritageLocatorEngine.locateSites(
            userLat = 19.0760,
            userLon = 72.8777
        )
        assertEquals("siddhivinayak_mumbai", nearMumbai.first().site.id)
        assertTrue(nearMumbai.first().distanceKm < 15.0)
    }

    @Test
    fun categoryRegionAndFestivalSearchFiltersWorkCorrectly() {
        val unescoSites = TempleHeritageLocatorEngine.locateSites(
            userLat = 28.6139,
            userLon = 77.2090,
            category = TempleHeritageCategory.HERITAGE_TEMPLE
        )
        val unescoIds = unescoSites.map { it.site.id }.toSet()
        assertTrue(unescoIds.contains("konark_sun_temple"))
        assertTrue(unescoIds.contains("ellora_kailasa"))
        assertTrue(unescoIds.contains("hampi_virupaksha"))

        val southOnly = TempleHeritageLocatorEngine.locateSites(
            userLat = 28.6139,
            userLon = 77.2090,
            region = TempleRegionFilter.SOUTH
        )
        assertTrue(southOnly.isNotEmpty())
        assertTrue(southOnly.all { it.site.region == TempleRegionFilter.SOUTH })

        val rathYatraSearch = TempleHeritageLocatorEngine.locateSites(
            userLat = 28.6139,
            userLon = 77.2090,
            query = "Rath Yatra"
        )
        assertTrue(rathYatraSearch.any { it.site.id == "puri_srimandira" })
    }

    @Test
    fun vedicMantraCatalogIncludesAdityaHrudayamAndHanumanChalisa() {
        val allTracks = VedicMantraStotraEngine.filterTracks(StotraCategory.ALL)
        assertEquals(6, allTracks.size)

        val aditya = VedicMantraStotraEngine.trackById("aditya_hrudayam")
        assertEquals("aditya_hrudayam", aditya.id)
        assertEquals(7, aditya.verses.size)
        aditya.verses.forEach { v ->
            assertTrue(v.sanskritDevanagari.isNotBlank())
            assertTrue(v.iastTransliteration.isNotBlank())
            assertTrue(v.englishTranslation.isNotBlank())
            assertTrue(v.keyWordsNote.isNotBlank())
        }
        assertNotEquals(
            aditya.verses.first().sanskritDevanagari,
            aditya.verses.first().scriptForLanguage("ta")
        )
        assertEquals(
            aditya.verses.first().sanskritDevanagari,
            aditya.verses.first().scriptForLanguage("hi")
        )

        val hanuman = VedicMantraStotraEngine.trackById("hanuman_chalisa")
        assertEquals("hanuman_chalisa", hanuman.id)
        assertEquals(9, hanuman.verses.size)
        hanuman.verses.forEach { v ->
            assertTrue(v.sanskritDevanagari.isNotBlank())
            assertTrue(v.iastTransliteration.isNotBlank())
            assertTrue(v.englishTranslation.isNotBlank())
            assertTrue(v.keyWordsNote.isNotBlank())
        }

        StotraCategory.entries.forEach { cat ->
            assertTrue(VedicMantraStotraEngine.filterTracks(cat).isNotEmpty())
        }
    }

    @Test
    fun recommendedTrackAdaptsToWeekdayAndEkadashiTithi() {
        // Sunday 2026-12-27 -> Aditya Hrudayam
        val sundayPick = VedicMantraStotraEngine.recommendedTrackForDate(
            year = 2026,
            monthOneBased = 12,
            day = 27,
            panchang = samplePanchang("Chaturthi")
        )
        assertEquals("aditya_hrudayam", sundayPick.id)

        // Tuesday 2026-12-22 -> Hanuman Chalisa
        val tuesdayPick = VedicMantraStotraEngine.recommendedTrackForDate(
            year = 2026,
            monthOneBased = 12,
            day = 22,
            panchang = samplePanchang("Trayodashi")
        )
        assertEquals("hanuman_chalisa", tuesdayPick.id)

        // Ekadashi priority -> Shree Vishnu Sahasranama Dhyana
        val ekadashiPick = VedicMantraStotraEngine.recommendedTrackForDate(
            year = 2026,
            monthOneBased = 12,
            day = 27,
            panchang = samplePanchang("Shukla Ekadashi")
        )
        assertEquals("vishnu_sahasranama_dhyana", ekadashiPick.id)
    }
}
