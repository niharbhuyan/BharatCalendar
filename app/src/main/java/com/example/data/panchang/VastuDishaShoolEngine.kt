package com.example.data.panchang

import java.util.Calendar

enum class VastuDirection(
    val shortCode: String,
    val englishName: String,
    val vedicName: String,
    val centerAzimuthDeg: Float,
    val rulingDeity: String,
    val element: String,
    val idealUse: String,
    val pujaTip: String
) {
    NORTH(
        shortCode = "N",
        englishName = "North",
        vedicName = "Uttar (Kuber)",
        centerAzimuthDeg = 0f,
        rulingDeity = "Lord Kubera & Budha",
        element = "Water / Prosperity",
        idealUse = "Treasury, study desk, wealth altar, open entrance",
        pujaTip = "Facing North while reciting Lakshmi or Kubera mantras invites abundance."
    ),
    NORTH_EAST(
        shortCode = "NE",
        englishName = "Northeast",
        vedicName = "Ishan Kon",
        centerAzimuthDeg = 45f,
        rulingDeity = "Lord Shiva (Ishana) & Brihaspati",
        element = "Water + Ether (Most Sacred)",
        idealUse = "Puja Mandir, meditation corner, Kalash & sacred water",
        pujaTip = "Highest Vastu zone for home temple, lighting daily Diya, and morning Sankalp."
    ),
    EAST(
        shortCode = "E",
        englishName = "East",
        vedicName = "Purva (Indra)",
        centerAzimuthDeg = 90f,
        rulingDeity = "Lord Surya & Indra",
        element = "Air / Dawn Light",
        idealUse = "Morning Surya Arghya, main entrance, living room, study",
        pujaTip = "Facing East during morning Puja & Gayatri Japa aligns with rising solar vitality."
    ),
    SOUTH_EAST(
        shortCode = "SE",
        englishName = "Southeast",
        vedicName = "Agneya Kon",
        centerAzimuthDeg = 135f,
        rulingDeity = "Agni Dev & Shukra",
        element = "Fire (Agni)",
        idealUse = "Kitchen, Prasad cooking stove, Havan Kunda, electric appliances",
        pujaTip = "Ideal corner for preparing festive Naivedyam, Pitha, and sacred Homa fire."
    ),
    SOUTH(
        shortCode = "S",
        englishName = "South",
        vedicName = "Dakshin (Yama)",
        centerAzimuthDeg = 180f,
        rulingDeity = "Yama & Mangala",
        element = "Earth / Stability",
        idealUse = "Heavy storage, restful sleep (head pointing South)",
        pujaTip = "Sleeping with head towards South aligns with geomagnetic balance; avoid placing Mandir facing South."
    ),
    SOUTH_WEST(
        shortCode = "SW",
        englishName = "Southwest",
        vedicName = "Nairutya Kon",
        centerAzimuthDeg = 225f,
        rulingDeity = "Nairuti & Rahu",
        element = "Earth (Prithvi)",
        idealUse = "Master bedroom, ancestral photo shelf, heirloom safe",
        pujaTip = "Keep Southwest grounded, clutter-free, and structurally heavy for family stability."
    ),
    WEST(
        shortCode = "W",
        englishName = "West",
        vedicName = "Paschim (Varuna)",
        centerAzimuthDeg = 270f,
        rulingDeity = "Lord Varuna & Shani",
        element = "Space / Water",
        idealUse = "Dining hall, children's study room, evening reflection",
        pujaTip = "Auspicious for evening Sandhya Vandana and disciplined long-term planning."
    ),
    NORTH_WEST(
        shortCode = "NW",
        englishName = "Northwest",
        vedicName = "Vayavya Kon",
        centerAzimuthDeg = 315f,
        rulingDeity = "Vayu Dev & Chandra",
        element = "Air (Vayu)",
        idealUse = "Guest room, Tulsi courtyard breeze, grain storage",
        pujaTip = "Supports harmonious travel, social grace, and positive movement."
    )
}

data class DailyDishaShoolInfo(
    val dateIso: String,
    val weekdayName: String,
    val shoolDirection: VastuDirection,
    val shoolTitle: String,
    val traditionalRemedy: String,
    val favorableTravelDirections: List<VastuDirection>,
    val pujaFacingRecommendation: String
)

/**
 * Pure JVM Vedic Vastu & Daily Disha Shool engine mapping real magnetometer/rotation-vector
 * compass headings to the 8 classical Vastu zones and computing daily Disha Shool travel guidance.
 */
object VastuDishaShoolEngine {

    fun directionForAzimuth(azimuthDegrees: Float): VastuDirection {
        val normalized = ((azimuthDegrees % 360f) + 360f) % 360f
        return when {
            normalized >= 337.5f || normalized < 22.5f -> VastuDirection.NORTH
            normalized < 67.5f -> VastuDirection.NORTH_EAST
            normalized < 112.5f -> VastuDirection.EAST
            normalized < 157.5f -> VastuDirection.SOUTH_EAST
            normalized < 202.5f -> VastuDirection.SOUTH
            normalized < 247.5f -> VastuDirection.SOUTH_WEST
            normalized < 292.5f -> VastuDirection.WEST
            else -> VastuDirection.NORTH_WEST
        }
    }

    fun computeDishaShoolForDate(year: Int, monthOneBased: Int, day: Int): DailyDishaShoolInfo {
        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, 31))
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val dateIso = "%04d-%02d-%02d".format(year, monthOneBased, day)

        return when (dow) {
            Calendar.MONDAY -> DailyDishaShoolInfo(
                dateIso = dateIso,
                weekdayName = "Monday (Somavara)",
                shoolDirection = VastuDirection.EAST,
                shoolTitle = "East (Purva) Disha Shool",
                traditionalRemedy = "Look into a mirror or take a sip of milk before starting an essential Eastward journey.",
                favorableTravelDirections = listOf(VastuDirection.WEST, VastuDirection.SOUTH, VastuDirection.NORTH),
                pujaFacingRecommendation = "Face Northeast (Ishan) or East for Monday Shiva Abhishekam."
            )
            Calendar.TUESDAY -> DailyDishaShoolInfo(
                dateIso = dateIso,
                weekdayName = "Tuesday (Mangalavara)",
                shoolDirection = VastuDirection.NORTH,
                shoolTitle = "North (Uttar) Disha Shool",
                traditionalRemedy = "Eat a pinch of jaggery (Gur) or coriander seeds before traveling North.",
                favorableTravelDirections = listOf(VastuDirection.SOUTH, VastuDirection.EAST, VastuDirection.WEST),
                pujaFacingRecommendation = "Face East or Northeast for Hanuman Chalisa & Mangal Puja."
            )
            Calendar.WEDNESDAY -> DailyDishaShoolInfo(
                dateIso = dateIso,
                weekdayName = "Wednesday (Budhavara)",
                shoolDirection = VastuDirection.NORTH,
                shoolTitle = "North (Uttar) Disha Shool",
                traditionalRemedy = "Chew sesame seeds (Til) or green coriander leaves before an urgent Northward trip.",
                favorableTravelDirections = listOf(VastuDirection.SOUTH, VastuDirection.EAST, VastuDirection.WEST),
                pujaFacingRecommendation = "Face North or Northeast for Ganesh Vandana & study Sankalp."
            )
            Calendar.THURSDAY -> DailyDishaShoolInfo(
                dateIso = dateIso,
                weekdayName = "Thursday (Guruvara)",
                shoolDirection = VastuDirection.SOUTH,
                shoolTitle = "South (Dakshin) Disha Shool",
                traditionalRemedy = "Take a spoon of sweet curd (Dahi) or cumin (Jeera) before departing South.",
                favorableTravelDirections = listOf(VastuDirection.NORTH, VastuDirection.EAST, VastuDirection.WEST),
                pujaFacingRecommendation = "Face Northeast (Ishan) for Vishnu, Jagannath & Guruvara Lakshmi Puja."
            )
            Calendar.FRIDAY -> DailyDishaShoolInfo(
                dateIso = dateIso,
                weekdayName = "Friday (Shukravara)",
                shoolDirection = VastuDirection.WEST,
                shoolTitle = "West (Paschim) Disha Shool",
                traditionalRemedy = "Take a small spoon of curd (Dahi) or barley before essential Westward travel.",
                favorableTravelDirections = listOf(VastuDirection.EAST, VastuDirection.NORTH, VastuDirection.SOUTH),
                pujaFacingRecommendation = "Face East or North for Devi & Mahalakshmi Aradhana."
            )
            Calendar.SATURDAY -> DailyDishaShoolInfo(
                dateIso = dateIso,
                weekdayName = "Saturday (Shanivara)",
                shoolDirection = VastuDirection.EAST,
                shoolTitle = "East (Purva) Disha Shool",
                traditionalRemedy = "Eat a tiny piece of ginger (Adrak) or urad grain before starting an Eastward journey.",
                favorableTravelDirections = listOf(VastuDirection.WEST, VastuDirection.NORTH, VastuDirection.SOUTH),
                pujaFacingRecommendation = "Face East or West during Shani Stotra & evening Deepa Daan."
            )
            else -> DailyDishaShoolInfo(
                dateIso = dateIso,
                weekdayName = "Sunday (Ravivara)",
                shoolDirection = VastuDirection.WEST,
                shoolTitle = "West (Paschim) Disha Shool",
                traditionalRemedy = "Take a spoon of ghee or betel leaf (Paan) before urgent Westward travel.",
                favorableTravelDirections = listOf(VastuDirection.EAST, VastuDirection.NORTH, VastuDirection.SOUTH),
                pujaFacingRecommendation = "Face East directly towards sunrise for Surya Arghya & Aditya Hridayam."
            )
        }
    }
}
