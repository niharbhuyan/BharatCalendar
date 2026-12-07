package com.example.data.holidays

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Structured representation of all 28 Indian States + 8 Union Territories (plus ALL_INDIA)
 * with geographic center coordinates and default language bindings for location-based regional
 * holiday detection.
 */
enum class IndianState(
    val code: String,
    val displayName: String,
    val primaryLanguageCode: String,
    val centerLat: Double,
    val centerLon: Double,
    val aliases: List<String> = emptyList()
) {
    ALL_INDIA("ALL_INDIA", "All India", "en", 22.9734, 78.6569),
    ANDHRA_PRADESH("AP", "Andhra Pradesh", "te", 15.9129, 79.7400),
    ARUNACHAL_PRADESH("AR", "Arunachal Pradesh", "en", 28.2180, 94.7278),
    ASSAM("AS", "Assam", "as", 26.2006, 92.9376),
    BIHAR("BR", "Bihar", "hi", 25.0961, 85.3131),
    CHHATTISGARH("CG", "Chhattisgarh", "hi", 21.2787, 81.8661),
    GOA("GA", "Goa", "kok", 15.2993, 74.1240),
    GUJARAT("GJ", "Gujarat", "gu", 22.2587, 71.1924),
    HARYANA("HR", "Haryana", "hi", 29.0588, 76.0856),
    HIMACHAL_PRADESH("HP", "Himachal Pradesh", "hi", 31.1048, 77.1734),
    JHARKHAND("JH", "Jharkhand", "hi", 23.6102, 85.2799),
    KARNATAKA("KA", "Karnataka", "kn", 15.3173, 75.7139),
    KERALA("KL", "Kerala", "ml", 10.8505, 76.2711),
    MADHYA_PRADESH("MP", "Madhya Pradesh", "hi", 22.9734, 78.6569),
    MAHARASHTRA("MH", "Maharashtra", "mr", 19.7515, 75.7139),
    MANIPUR("MN", "Manipur", "mni", 24.6637, 93.9063),
    MEGHALAYA("ML", "Meghalaya", "en", 25.4670, 91.3662),
    MIZORAM("MZ", "Mizoram", "en", 23.1645, 92.9376),
    NAGALAND("NL", "Nagaland", "en", 26.1584, 94.5624),
    ODISHA("OR", "Odisha", "or", 20.9517, 85.0985, listOf("Orissa")),
    PUNJAB("PB", "Punjab", "pa", 31.1471, 75.3412),
    RAJASTHAN("RJ", "Rajasthan", "hi", 27.0238, 74.2179),
    SIKKIM("SK", "Sikkim", "ne", 27.5330, 88.5122),
    TAMIL_NADU("TN", "Tamil Nadu", "ta", 11.1271, 78.6569),
    TELANGANA("TG", "Telangana", "te", 18.1124, 79.0193),
    TRIPURA("TR", "Tripura", "bn", 23.9408, 91.9882),
    UTTAR_PRADESH("UP", "Uttar Pradesh", "hi", 26.8467, 80.9462),
    UTTARAKHAND("UK", "Uttarakhand", "hi", 30.0668, 79.0193, listOf("Uttaranchal")),
    WEST_BENGAL("WB", "West Bengal", "bn", 22.9868, 87.8550),
    // Union Territories
    ANDAMAN_NICOBAR("AN", "Andaman & Nicobar", "hi", 11.7401, 92.6586, listOf("Andaman and Nicobar Islands")),
    CHANDIGARH("CH", "Chandigarh", "pa", 30.7333, 76.7794),
    DADRA_NAGAR_DAMAN_DIU("DN", "Dadra, Nagar Haveli & Daman Diu", "gu", 20.3974, 72.8328, listOf("Daman and Diu", "Dadra and Nagar Haveli")),
    DELHI("DL", "Delhi (NCT)", "hi", 28.7041, 77.1025, listOf("Delhi", "New Delhi", "National Capital Territory of Delhi")),
    JAMMU_KASHMIR("JK", "Jammu & Kashmir", "ks", 33.7782, 76.5762, listOf("Jammu and Kashmir")),
    LADAKH("LA", "Ladakh", "hi", 34.1526, 77.5771),
    LAKSHADWEEP("LD", "Lakshadweep", "ml", 10.5667, 72.6417),
    PUDUCHERRY("PY", "Puducherry", "ta", 11.9416, 79.8083, listOf("Pondicherry"));

    companion object {
        fun fromCode(code: String): IndianState =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ALL_INDIA

        fun fromAdminArea(adminArea: String?): IndianState? {
            val normalized = adminArea?.trim()?.lowercase() ?: return null
            if (normalized.isBlank()) return null
            return entries.firstOrNull { state ->
                state != ALL_INDIA && (
                    state.displayName.lowercase() == normalized ||
                        normalized.contains(state.displayName.lowercase()) ||
                        state.aliases.any { alias -> normalized.contains(alias.lowercase()) }
                    )
            }
        }

        /**
         * Resolves coordinates within India's approximate geographic bounding box (6.5°N..37.5°N,
         * 68.0°E..97.5°E) to the nearest Indian state/UT when Geocoder adminArea is unavailable.
         * Returns null if coordinates are outside India.
         */
        fun resolveFromIndianCoordinates(lat: Double, lon: Double): IndianState? {
            if (lat !in 6.5..37.5 || lon !in 68.0..97.5) return null
            return entries
                .filter { it != ALL_INDIA }
                .minByOrNull { haversineKm(lat, lon, it.centerLat, it.centerLon) }
        }

        private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
            return 2 * r * atan2(sqrt(a), sqrt(1 - a))
        }
    }
}
