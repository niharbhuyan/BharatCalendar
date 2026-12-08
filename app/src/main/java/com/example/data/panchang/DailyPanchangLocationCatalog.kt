package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangInfo
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry

/**
 * Curated location preset for Indian cities, capitals, and traditional Vedic Panchang centers.
 * Enables one-tap location switching when GPS is unavailable or when checking Panchang for another city.
 */
data class PanchangLocationPreset(
    val id: String,
    val cityName: String,
    val state: IndianState,
    val latitude: Double,
    val longitude: Double,
    val regionNote: String
) {
    val displayTitle: String
        get() = "$cityName (${state.displayName})"

    val coordinatesBadge: String
        get() = "%05.2f°N, %05.2f°E".format(java.util.Locale.US, latitude, longitude)
}

/**
 * Snapshot comparing Udaya (Local Sunrise) Panchang vs. Tatkalika (Live Current Moment) Panchang
 * for the same date and location.
 */
data class DailyPanchangDualSnapshot(
    val udayaSunrisePanchang: PanchangInfo,
    val liveMomentPanchang: PanchangInfo,
    val observationMinuteIst: Int
)

object PanchangLocationCatalog {

    val allPresets: List<PanchangLocationPreset> = listOf(
        PanchangLocationPreset(
            id = "ujjain_mahakal",
            cityName = "Ujjain (Mahakal Meridian)",
            state = IndianState.MADHYA_PRADESH,
            latitude = 23.1765,
            longitude = 75.7885,
            regionNote = "Classical Siddhantic Prime Meridian of Vedic Astronomy"
        ),
        PanchangLocationPreset(
            id = "varanasi_kashi",
            cityName = "Varanasi (Kashi)",
            state = IndianState.UTTAR_PRADESH,
            latitude = 25.3176,
            longitude = 82.9739,
            regionNote = "Kashi Vishwanath Panchang Anchor"
        ),
        PanchangLocationPreset(
            id = "puri_jagannath",
            cityName = "Puri (Jagannath Dham)",
            state = IndianState.ODISHA,
            latitude = 19.8135,
            longitude = 85.8312,
            regionNote = "Mukti Mandap & Kohinoor/Radharaman Panjika Anchor"
        ),
        PanchangLocationPreset(
            id = "bhubaneswar",
            cityName = "Bhubaneswar",
            state = IndianState.ODISHA,
            latitude = 20.2961,
            longitude = 85.8245,
            regionNote = "Ekamra Kshetra · Odisha Capital"
        ),
        PanchangLocationPreset(
            id = "new_delhi",
            cityName = "New Delhi",
            state = IndianState.DELHI,
            latitude = 28.6139,
            longitude = 77.2090,
            regionNote = "National Capital Region Anchor"
        ),
        PanchangLocationPreset(
            id = "mumbai",
            cityName = "Mumbai",
            state = IndianState.MAHARASHTRA,
            latitude = 19.0760,
            longitude = 72.8777,
            regionNote = "Konkan & Western Coast Nirnaya Sagar Anchor"
        ),
        PanchangLocationPreset(
            id = "pune",
            cityName = "Pune",
            state = IndianState.MAHARASHTRA,
            latitude = 18.5204,
            longitude = 73.8567,
            regionNote = "Date Panchang Maharashtra Reference"
        ),
        PanchangLocationPreset(
            id = "kolkata",
            cityName = "Kolkata",
            state = IndianState.WEST_BENGAL,
            latitude = 22.5726,
            longitude = 88.3639,
            regionNote = "Bishuddha Siddhanta & Gupta Press Panjika Anchor"
        ),
        PanchangLocationPreset(
            id = "chennai",
            cityName = "Chennai",
            state = IndianState.TAMIL_NADU,
            latitude = 13.0827,
            longitude = 80.2707,
            regionNote = "Vakya & Drik Tamil Panchangam Anchor"
        ),
        PanchangLocationPreset(
            id = "madurai",
            cityName = "Madurai",
            state = IndianState.TAMIL_NADU,
            latitude = 9.9252,
            longitude = 78.1198,
            regionNote = "Southern Temple Panchangam Reference"
        ),
        PanchangLocationPreset(
            id = "bengaluru",
            cityName = "Bengaluru",
            state = IndianState.KARNATAKA,
            latitude = 12.9716,
            longitude = 77.5946,
            regionNote = "Ontikoppal & Southern Deccan Anchor"
        ),
        PanchangLocationPreset(
            id = "udupi",
            cityName = "Udupi",
            state = IndianState.KARNATAKA,
            latitude = 13.3409,
            longitude = 74.7421,
            regionNote = "Ashta Matha Coastal Karnataka Panchanga"
        ),
        PanchangLocationPreset(
            id = "hyderabad",
            cityName = "Hyderabad",
            state = IndianState.TELANGANA,
            latitude = 17.3850,
            longitude = 78.4867,
            regionNote = "Telugu & Deccan Panchangam Anchor"
        ),
        PanchangLocationPreset(
            id = "tirupati",
            cityName = "Tirupati",
            state = IndianState.ANDHRA_PRADESH,
            latitude = 13.6288,
            longitude = 79.4192,
            regionNote = "TTD Panchangam Reference Center"
        ),
        PanchangLocationPreset(
            id = "ahmedabad",
            cityName = "Ahmedabad",
            state = IndianState.GUJARAT,
            latitude = 23.0225,
            longitude = 72.5714,
            regionNote = "Gujarati Vikram Samvat Panchang Anchor"
        ),
        PanchangLocationPreset(
            id = "dwarka",
            cityName = "Dwarka",
            state = IndianState.GUJARAT,
            latitude = 22.2442,
            longitude = 68.9685,
            regionNote = "Westernmost Sacred Horizon Anchor"
        ),
        PanchangLocationPreset(
            id = "guwahati",
            cityName = "Guwahati (Kamakhya)",
            state = IndianState.ASSAM,
            latitude = 26.1445,
            longitude = 91.7362,
            regionNote = "Kamrup & Northeast Sunrise Anchor"
        ),
        PanchangLocationPreset(
            id = "kochi",
            cityName = "Kochi",
            state = IndianState.KERALA,
            latitude = 9.9312,
            longitude = 76.2673,
            regionNote = "Kollavarsham & Malayalam Panchangam Anchor"
        ),
        PanchangLocationPreset(
            id = "thiruvananthapuram",
            cityName = "Thiruvananthapuram",
            state = IndianState.KERALA,
            latitude = 8.5241,
            longitude = 76.9366,
            regionNote = "Padmanabhaswamy Southern Anchor"
        ),
        PanchangLocationPreset(
            id = "haridwar",
            cityName = "Haridwar",
            state = IndianState.UTTARAKHAND,
            latitude = 29.9457,
            longitude = 78.1642,
            regionNote = "Himalayan Gateway & Ganga Muhurat Anchor"
        ),
        PanchangLocationPreset(
            id = "amritsar",
            cityName = "Amritsar",
            state = IndianState.PUNJAB,
            latitude = 31.6340,
            longitude = 74.8723,
            regionNote = "Punjab & Northern Plains Anchor"
        ),
        PanchangLocationPreset(
            id = "jaipur",
            cityName = "Jaipur (Jantar Mantar)",
            state = IndianState.RAJASTHAN,
            latitude = 26.9124,
            longitude = 75.7873,
            regionNote = "Sawai Jai Singh Astronomical Observatory Anchor"
        ),
        PanchangLocationPreset(
            id = "lucknow",
            cityName = "Lucknow",
            state = IndianState.UTTAR_PRADESH,
            latitude = 26.8467,
            longitude = 80.9462,
            regionNote = "Awadh & Central Ganga Plains Anchor"
        ),
        PanchangLocationPreset(
            id = "patna",
            cityName = "Patna",
            state = IndianState.BIHAR,
            latitude = 25.5941,
            longitude = 85.1376,
            regionNote = "Mithila & Magadha Panchang Anchor"
        ),
        PanchangLocationPreset(
            id = "bhopal",
            cityName = "Bhopal",
            state = IndianState.MADHYA_PRADESH,
            latitude = 23.2599,
            longitude = 77.4126,
            regionNote = "Central India Tropic of Cancer Reference"
        ),
        PanchangLocationPreset(
            id = "ranchi",
            cityName = "Ranchi",
            state = IndianState.JHARKHAND,
            latitude = 23.3441,
            longitude = 85.3096,
            regionNote = "Chota Nagpur Plateau Sunrise Anchor"
        ),
        PanchangLocationPreset(
            id = "raipur",
            cityName = "Raipur",
            state = IndianState.CHHATTISGARH,
            latitude = 21.2514,
            longitude = 81.6296,
            regionNote = "Dakshina Kosala Panchang Reference"
        ),
        PanchangLocationPreset(
            id = "panaji",
            cityName = "Panaji",
            state = IndianState.GOA,
            latitude = 15.4909,
            longitude = 73.8278,
            regionNote = "Goa & Gomantak Coastal Anchor"
        ),
        PanchangLocationPreset(
            id = "shimla",
            cityName = "Shimla",
            state = IndianState.HIMACHAL_PRADESH,
            latitude = 31.1048,
            longitude = 77.1734,
            regionNote = "Western Himalayan Panchang Reference"
        ),
        PanchangLocationPreset(
            id = "srinagar",
            cityName = "Srinagar",
            state = IndianState.JAMMU_KASHMIR,
            latitude = 34.0837,
            longitude = 74.7973,
            regionNote = "Vitasta & Sapta Rishi Era Anchor"
        )
    )

    fun searchPresets(query: String): List<PanchangLocationPreset> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return allPresets
        return allPresets.filter { preset ->
            preset.cityName.contains(trimmed, ignoreCase = true) ||
                preset.state.displayName.contains(trimmed, ignoreCase = true) ||
                preset.state.code.contains(trimmed, ignoreCase = true) ||
                preset.regionNote.contains(trimmed, ignoreCase = true)
        }
    }

    fun presetsForState(state: IndianState): List<PanchangLocationPreset> {
        if (state == IndianState.ALL_INDIA) return allPresets
        val matching = allPresets.filter { it.state == state }
        return if (matching.isNotEmpty()) {
            matching
        } else {
            listOf(
                PanchangLocationPreset(
                    id = "state_${state.name.lowercase()}",
                    cityName = state.displayName,
                    state = state,
                    latitude = state.centerLat,
                    longitude = state.centerLon,
                    regionNote = "${state.displayName} Regional Capital Reference"
                )
            )
        }
    }

    fun computeDualSnapshot(
        year: Int,
        monthOneBased: Int,
        day: Int,
        observationMinuteIst: Int,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en"),
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null,
        isGpsLocation: Boolean = false
    ): DailyPanchangDualSnapshot {
        val udaya = PanchangEngine.computeForDate(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel,
            isGpsLocation = isGpsLocation,
            observationMinuteIst = null
        )
        val live = PanchangEngine.computeForDate(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel,
            isGpsLocation = isGpsLocation,
            observationMinuteIst = observationMinuteIst.coerceIn(0, 1439)
        )
        return DailyPanchangDualSnapshot(
            udayaSunrisePanchang = udaya,
            liveMomentPanchang = live,
            observationMinuteIst = observationMinuteIst.coerceIn(0, 1439)
        )
    }
}
