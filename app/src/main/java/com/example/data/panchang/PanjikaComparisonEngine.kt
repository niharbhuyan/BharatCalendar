package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.odia.OdiaCalendarCatalog
import com.example.data.odia.OdiaPanjikaEdition
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry

enum class PanjikaComparisonMode(val title: String, val subtitle: String) {
    ODIA_EDITIONS("8 Odia Panjikas", "Biraja · Kohinoor · Jagannath · Khadiratna · Samanta"),
    REGIONAL_TRADITIONS("Regional Calendars", "Purnimanta · Amanta · Odia · Bengali · Tamil · Malayalam")
}

data class PanjikaComparisonRow(
    val id: String,
    val editionName: String,
    val nativeName: String,
    val regionLabel: String,
    val calendarSystem: String,
    val masaName: String,
    val pakshaAndTithi: String,
    val nakshatraName: String,
    val sunriseTime: String,
    val sunsetTime: String,
    val observanceNote: String,
    val differsFromPrimary: Boolean
)

data class PanjikaComparisonReport(
    val dateIso: String,
    val mode: PanjikaComparisonMode,
    val rows: List<PanjikaComparisonRow>,
    val differenceSummary: String,
    val explanationTip: String
)

/**
 * Side-by-side comparison engine contrasting either all 8 Odia Panjika editions
 * (based on local longitude, Surya Siddhanta vs. Drik/Samanta traditions, and Srimandira Niti)
 * or India's major regional calendar traditions (Purnimanta, Amanta, Solar Sankranti).
 */
object PanjikaComparisonEngine {

    private data class RegionalReferenceSpec(
        val id: String,
        val title: String,
        val langCode: String,
        val state: IndianState,
        val cityLabel: String,
        val lat: Double,
        val lon: Double,
        val systemType: String,
        val isAmanta: Boolean
    )

    private val REGIONAL_SPECS = listOf(
        RegionalReferenceSpec(
            id = "north_purnimanta",
            title = "Kashi / North Indian (Purnimanta)",
            langCode = "hi",
            state = IndianState.UTTAR_PRADESH,
            cityLabel = "Varanasi",
            lat = 25.3176,
            lon = 82.9739,
            systemType = "Purnimanta Lunar (Full-Moon End)",
            isAmanta = false
        ),
        RegionalReferenceSpec(
            id = "west_amanta",
            title = "Marathi / Gujarati (Amanta)",
            langCode = "mr",
            state = IndianState.MAHARASHTRA,
            cityLabel = "Pune / Mumbai",
            lat = 18.5204,
            lon = 73.8567,
            systemType = "Amanta Lunar (New-Moon End)",
            isAmanta = true
        ),
        RegionalReferenceSpec(
            id = "odia_panjika",
            title = "Odia Panjika (Biraja / Kohinoor)",
            langCode = "or",
            state = IndianState.ODISHA,
            cityLabel = "Puri / Cuttack",
            lat = 20.2961,
            lon = 85.8245,
            systemType = "Solar Sankranti + Purnimanta Tithi",
            isAmanta = false
        ),
        RegionalReferenceSpec(
            id = "bengali_panjika",
            title = "Bengali Panjika (Vishuddha / Gupta)",
            langCode = "bn",
            state = IndianState.WEST_BENGAL,
            cityLabel = "Kolkata",
            lat = 22.5726,
            lon = 88.3639,
            systemType = "Solar Bangabda + Lunar Tithi",
            isAmanta = false
        ),
        RegionalReferenceSpec(
            id = "tamil_panchangam",
            title = "Tamil Thirukanitha Panchangam",
            langCode = "ta",
            state = IndianState.TAMIL_NADU,
            cityLabel = "Chennai / Kanchipuram",
            lat = 13.0827,
            lon = 80.2707,
            systemType = "Solar Tamil Masa + Drik Tithi",
            isAmanta = true
        ),
        RegionalReferenceSpec(
            id = "malayalam_kollam",
            title = "Malayalam Kollavarsham",
            langCode = "ml",
            state = IndianState.KERALA,
            cityLabel = "Kochi / Thrissur",
            lat = 9.9312,
            lon = 76.2673,
            systemType = "Solar Kollam + Nakshatra Priority",
            isAmanta = true
        ),
        RegionalReferenceSpec(
            id = "telugu_panchangam",
            title = "Telugu / Kannada (Amanta)",
            langCode = "te",
            state = IndianState.TELANGANA,
            cityLabel = "Hyderabad",
            lat = 17.3850,
            lon = 78.4867,
            systemType = "Amanta Lunar (Shalivahana Shaka)",
            isAmanta = true
        )
    )

    fun compareForDate(
        year: Int,
        monthOneBased: Int,
        day: Int,
        mode: PanjikaComparisonMode,
        displayLanguage: IndianLanguage
    ): PanjikaComparisonReport {
        val dateIso = "%04d-%02d-%02d".format(year, monthOneBased, day)
        return when (mode) {
            PanjikaComparisonMode.ODIA_EDITIONS -> buildOdiaEditionsReport(year, monthOneBased, day, dateIso)
            PanjikaComparisonMode.REGIONAL_TRADITIONS -> buildRegionalTraditionsReport(year, monthOneBased, day, dateIso, displayLanguage)
        }
    }

    private fun buildOdiaEditionsReport(
        year: Int,
        monthOneBased: Int,
        day: Int,
        dateIso: String
    ): PanjikaComparisonReport {
        val odiaLang = IndianLanguageRegistry.byCode("or")
        val meta = OdiaCalendarCatalog.yearMetadataForDate(year, monthOneBased, day)
        val primaryInfo = PanchangEngine.computeForDate(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            language = odiaLang,
            state = IndianState.ODISHA,
            latitude = OdiaPanjikaEdition.KOHINOOR.anchorLat,
            longitude = OdiaPanjikaEdition.KOHINOOR.anchorLon,
            locationLabel = OdiaPanjikaEdition.KOHINOOR.originCity
        )

        val rows = OdiaPanjikaEdition.entries.map { edition ->
            val info = PanchangEngine.computeForDate(
                year = year,
                monthOneBased = monthOneBased,
                day = day,
                language = odiaLang,
                state = IndianState.ODISHA,
                latitude = edition.anchorLat,
                longitude = edition.anchorLon,
                locationLabel = edition.originCity
            )
            val differs = info.tithiNumber != primaryInfo.tithiNumber ||
                info.nakshatraName != primaryInfo.nakshatraName ||
                info.sunriseTime != primaryInfo.sunriseTime
            val note = when (edition) {
                OdiaPanjikaEdition.JAGANNATH -> "Srimandira Mukti Mandap Niti · Puri sunrise (${info.sunriseTime})"
                OdiaPanjikaEdition.RADHARAMAN -> "Traditional Jajpur Biraja Siddhanta · ${edition.tradition}"
                OdiaPanjikaEdition.KHADIRATNA -> "Classical Jyotisha Ganana · Aparahna & Ekadashi Viddha check"
                else -> "${edition.originCity} Udaya Tithi · ${edition.tradition}"
            }
            PanjikaComparisonRow(
                id = edition.id,
                editionName = edition.englishName,
                nativeName = edition.odiaName,
                regionLabel = edition.originCity,
                calendarSystem = edition.astronomicalSystem,
                masaName = meta.odiaMasa,
                pakshaAndTithi = "${info.pakshaName} · ${info.tithiName}",
                nakshatraName = info.nakshatraName,
                sunriseTime = info.sunriseTime,
                sunsetTime = info.sunsetTime,
                observanceNote = note,
                differsFromPrimary = differs
            )
        }

        val uniqueTithis = rows.map { it.pakshaAndTithi }.distinct().size
        val uniqueSunrises = rows.map { it.sunriseTime }.distinct().size
        val summary = if (uniqueTithis > 1) {
            "Tithi boundary transition detected! $uniqueTithis distinct Udaya Tithis appear across Odisha longitudes today."
        } else {
            "All 8 Odia Panjikas agree on ${primaryInfo.pakshaName} ${primaryInfo.tithiName} today ($uniqueSunrises local sunrise variations across Puri, Cuttack, Jajpur & Berhampur)."
        }

        return PanjikaComparisonReport(
            dateIso = dateIso,
            mode = PanjikaComparisonMode.ODIA_EDITIONS,
            rows = rows,
            differenceSummary = summary,
            explanationTip = "When a Tithi ends close to 05:30–06:20 AM IST, coastal Puri/Jajpur and western Odisha longitudes can register different Udaya Tithis—explaining 1-day differences between Kohinoor, Biraja, and Jagannath Panjikas."
        )
    }

    private fun buildRegionalTraditionsReport(
        year: Int,
        monthOneBased: Int,
        day: Int,
        dateIso: String,
        displayLanguage: IndianLanguage
    ): PanjikaComparisonReport {
        val baseInfo = PanchangEngine.computeForDate(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            language = displayLanguage,
            state = IndianState.UTTAR_PRADESH,
            latitude = 25.3176,
            longitude = 82.9739,
            locationLabel = "Varanasi"
        )
        val isKrishna = baseInfo.pakshaName != com.example.data.holidays.PanchangLocalization.pakshaName(displayLanguage.code, true)

        val rows = REGIONAL_SPECS.map { spec ->
            val regionLang = IndianLanguageRegistry.byCode(spec.langCode)
            val info = PanchangEngine.computeForDate(
                year = year,
                monthOneBased = monthOneBased,
                day = day,
                language = regionLang,
                state = spec.state,
                latitude = spec.lat,
                longitude = spec.lon,
                locationLabel = spec.cityLabel
            )
            val profile = RegionalPanjikaCatalog.forLanguage(spec.langCode)
            val amantaShiftNote = if (spec.isAmanta && isKrishna) {
                "Krishna Paksha belongs to previous lunar month under Amanta system"
            } else {
                "Aligned lunar-solar month · Era: ${profile.eraName} ${profile.eraYearForDate(year, monthOneBased, day)}"
            }
            val differs = (spec.isAmanta && isKrishna) || info.tithiNumber != baseInfo.tithiNumber
            PanjikaComparisonRow(
                id = spec.id,
                editionName = spec.title,
                nativeName = profile.nativeCalendarTitle,
                regionLabel = spec.cityLabel,
                calendarSystem = spec.systemType,
                masaName = info.hinduMasaName,
                pakshaAndTithi = "${info.pakshaName} · ${info.tithiName}",
                nakshatraName = info.nakshatraName,
                sunriseTime = info.sunriseTime,
                sunsetTime = info.sunsetTime,
                observanceNote = amantaShiftNote,
                differsFromPrimary = differs
            )
        }

        val summary = if (isKrishna) {
            "Krishna Paksha active: North Indian Purnimanta calendars advance the Masa name 15 days ahead of South/West Indian Amanta calendars."
        } else {
            "Shukla Paksha active: Purnimanta and Amanta lunar month names align across India; local sunrise shifts Tithi timing by ~35–60 min from East to West."
        }

        return PanjikaComparisonReport(
            dateIso = dateIso,
            mode = PanjikaComparisonMode.REGIONAL_TRADITIONS,
            rows = rows,
            differenceSummary = summary,
            explanationTip = "Sunrise occurs ~55 minutes earlier in Kolkata/Puri than in Mumbai/Ahmedabad, so Ekadashi, Pradosh, and Sankranti can shift by one calendar date across Indian regions."
        )
    }
}
