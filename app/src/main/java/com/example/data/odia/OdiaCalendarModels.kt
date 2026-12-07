package com.example.data.odia

import com.example.data.ai.GroundingSource

/**
 * Represents the major authentic Odia Panjika (Almanac / Calendar) traditions across Odisha.
 */
enum class OdiaPanjikaEdition(
    val id: String,
    val englishName: String,
    val odiaName: String,
    val originCity: String,
    val tradition: String,
    val publisherOrMatha: String,
    val astronomicalSystem: String,
    val heritageEra: String,
    val anchorLat: Double,
    val anchorLon: Double,
    val summary: String,
    val calculationNotes: String,
    val primaryFocus: List<String>
) {
    KOHINOOR(
        id = "kohinoor",
        englishName = "Kohinoor Press Panjika",
        odiaName = "କୋହିନୂର ପଞ୍ଜିକା",
        originCity = "Cuttack",
        tradition = "Surya Siddhanta · Household Almanac",
        publisherOrMatha = "Kohinoor Press, Cuttack",
        astronomicalSystem = "Surya Siddhanta (Cuttack Longitude 85°53'E)",
        heritageEra = "Since 1933 (Choudhury Bazar, Cuttack)",
        anchorLat = 20.4625,
        anchorLon = 85.8830,
        summary = "Odisha's most widely referenced household almanac for Brata, Osha, Sankranti, and Muhurat.",
        calculationNotes = "Computes Udaya Tithi (sunrise-anchored lunar day) using traditional Surya Siddhanta constants adapted for coastal Odisha.",
        primaryFocus = listOf("Household Brata & Osha", "Vivaha & Bratopanayana", "Sankranti & Purnima", "Rashi Phala")
    ),
    JAGANNATH(
        id = "jagannath",
        englishName = "Shree Jagannath Panjika",
        odiaName = "ଶ୍ରୀଜଗନ୍ନାଥ ପଞ୍ଜିକା",
        originCity = "Puri",
        tradition = "Srimandira Mukti Mandap Niti",
        publisherOrMatha = "Shree Jagannath Temple / Mukti Mandap Sabha, Puri",
        astronomicalSystem = "Srimandira Niti & Mukti Mandap Tradition",
        heritageEra = "Puri Srimandira Traditional",
        anchorLat = 19.8135,
        anchorLon = 85.8312,
        summary = "Authoritative Puri almanac governing Snana Purnima, Rath Yatra, Besha, and temple Ekadashi Niti.",
        calculationNotes = "When lunar Tithi transitions occur mid-day, Srimandira ritual observances follow Mukti Mandap Pandit Sabha consensus.",
        primaryFocus = listOf("Srimandira Yatra & Besha", "Puri Ekadashi Niti", "Gajapati Anka Year", "Chandan & Rath Yatra")
    ),
    BIRAJA(
        id = "biraja",
        englishName = "Biraja Panjika",
        odiaName = "ବିରଜା ପଞ୍ଜିକା",
        originCity = "Jajpur",
        tradition = "Biraja Kshetra Shakta Almanac",
        publisherOrMatha = "Biraja Peetha Tradition, Jajpur",
        astronomicalSystem = "Surya Siddhanta (Jajpur / Baitarani Meridian)",
        heritageEra = "Ancient Shakta Peetha Lineage",
        anchorLat = 20.8378,
        anchorLon = 86.3377,
        summary = "Revered Jajpur & North Coastal Odisha Panjika prized for Devi Puja, Durga Ashtami, and Osha dates.",
        calculationNotes = "Calibrated for Baitarani valley sunrise; preferred across Jajpur, Bhadrak, Kendrapara, and Balasore for Shakta & Osha timings.",
        primaryFocus = listOf("Shakti & Durga Puja", "Odisha Coastal Osha", "Khudurukuni & Savitri", "Navaratri Tithi")
    ),
    RADHARAMAN(
        id = "radharaman",
        englishName = "Radharaman Pustakalaya Panjika",
        odiaName = "ରାଧାରମଣ ପଞ୍ଜିକା",
        originCity = "Cuttack",
        tradition = "Radharaman Jyotisha Siddhanta",
        publisherOrMatha = "Radharaman Pustakalaya, Nimchouri, Cuttack",
        astronomicalSystem = "Classical Odisha Surya Siddhanta",
        heritageEra = "Since 1906 (Heritage Cuttack Publisher)",
        anchorLat = 20.4650,
        anchorLon = 85.8790,
        summary = "Century-old Cuttack Panjika renowned for Vivaha Muhurat, Graha transit tables, and Tithi spans.",
        calculationNotes = "Provides granular Danda-Pala conversions alongside IST hours for Graha Sankramana, Tarashuddhi, and Griha Pravesha.",
        primaryFocus = listOf("Vivaha & Griha Pravesha", "Danda-Pala Timings", "Graha Gochara", "Tarashuddhi & Panchaka")
    ),
    BHAGYADEEP(
        id = "bhagyadeep",
        englishName = "Bhagyadeep Panjika",
        odiaName = "ଭାଗ୍ୟଦୀପ ପଞ୍ଜିକା",
        originCity = "Bhubaneswar",
        tradition = "Modern Odia Civic & Vedic Almanac",
        publisherOrMatha = "Bhagyadeep Publications, Bhubaneswar",
        astronomicalSystem = "Modern Drik-Aligned IST Ephemeris",
        heritageEra = "Contemporary Odisha Edition",
        anchorLat = 20.2961,
        anchorLon = 85.8245,
        summary = "Blends Odisha civic holidays with crisp IST Tithi end-times, Rahu Kaal, and daily Panchang.",
        calculationNotes = "Presents exact IST clock end-times for Tithi, Nakshatra, and Yoga alongside modern Drik planetary longitudes.",
        primaryFocus = listOf("IST Tithi End-Times", "Civic & Bank Holidays", "Rahu Kaal & Muhurat", "Daily Panchang")
    ),
    UTKAL_PANCHANGA(
        id = "utkal_panchanga",
        englishName = "Utkal Panchanga (Samanta)",
        odiaName = "ଉତ୍କଳ ପଞ୍ଚାଙ୍ଗ",
        originCity = "Khandapada",
        tradition = "Siddhanta Darpana Astronomical",
        publisherOrMatha = "Pathani Samanta Tradition, Khandapada / Bhubaneswar",
        astronomicalSystem = "Siddhanta Darpana (Samanta Chandrasekhar)",
        heritageEra = "Since 1899 (Siddhanta Darpana)",
        anchorLat = 20.2610,
        anchorLon = 85.1740,
        summary = "Grounded in Mahamahopadhyaya Pathani Samanta's celebrated Siddhanta Darpana sky observations.",
        calculationNotes = "Uses Pathani Samanta's precise naked-eye lunar & solar equation corrections, reducing accumulated eclipse & solstice drift.",
        primaryFocus = listOf("Siddhanta Darpana", "Eclipse & Solstice Accuracy", "Surya-Chandra Siddhanta", "Odisha Astronomy")
    ),
    KHADIRATNA(
        id = "khadiratna",
        englishName = "Khadiratna Panjika",
        odiaName = "ଖଦିରତ୍ନ ପଞ୍ଜିକା",
        originCity = "Puri / Cuttack",
        tradition = "Vedic Karmakanda & Jyotisha",
        publisherOrMatha = "Khadiratna Jyotisha Vidyapitha",
        astronomicalSystem = "Traditional Odisha Jyotisha Ganana",
        heritageEra = "Classical Odisha Brahminical Lineage",
        anchorLat = 20.3200,
        anchorLon = 85.8600,
        summary = "Prized by Odisha priests and families for Sraddha, Ekadashi Parana, Sankalp, and Vedic Samskaras.",
        calculationNotes = "Emphasizes Aparahna Vyapini Tithi for Pitru Paksha / Sraddha and Dashami-Viddha exclusions for Vaishnava & Smarta Ekadashi.",
        primaryFocus = listOf("Ekadashi & Parana", "Sraddha & Pitru Paksha", "Karmakanda Sankalp", "Samskara Muhurat")
    ),
    ODISHA_GOVT(
        id = "odisha_govt",
        englishName = "Odisha Government Calendar",
        odiaName = "ଓଡ଼ିଶା ସରକାରୀ କ୍ୟାଲେଣ୍ଡର",
        originCity = "Bhubaneswar",
        tradition = "Official Odisha State & Bank Gazette",
        publisherOrMatha = "Revenue & Disaster Management Dept, Govt of Odisha",
        astronomicalSystem = "Official State Gazette & NI Act Bank Schedule",
        heritageEra = "Annual State Gazette Notification",
        anchorLat = 20.2961,
        anchorLon = 85.8245,
        summary = "Official Odisha Government public, optional, and bank holidays across all 30 districts.",
        calculationNotes = "Reflects official Revenue & Disaster Management notifications for Utkal Divas, Pana Sankranti, Raja, Rath Yatra, and Nuakhai.",
        primaryFocus = listOf("Govt Public Holidays", "NI Act Bank Holidays", "Optional Holidays", "30-District Civic Dates")
    );

    companion object {
        fun fromId(id: String?): OdiaPanjikaEdition =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: KOHINOOR
    }
}

enum class OdiaFestivalCategory(val label: String, val odiaLabel: String) {
    SRIMANDIRA("Srimandira & Yatra", "ଶ୍ରୀମନ୍ଦିର ଓ ଯାତ୍ରା"),
    SANKRANTI("Sankranti & New Year", "ସଂକ୍ରାନ୍ତି ଓ ନବବର୍ଷ"),
    BRATA_OSHA("Brata & Osha", "ବ୍ରତ ଓ ଓଷା"),
    PURNIMA_EKADASHI("Purnima & Ekadashi", "ପୂର୍ଣ୍ଣିମା ଓ ଏକାଦଶୀ"),
    REGIONAL_HARVEST("Harvest & Civic", "କୃଷି ଓ ସରକାରୀ")
}

data class OdiaFestivalRecord(
    val id: String,
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
    val englishName: String,
    val odiaName: String,
    val odiaMasa: String,
    val category: OdiaFestivalCategory,
    val editions: Set<OdiaPanjikaEdition>,
    val ritualNote: String,
    val timingOrTithiNote: String = "",
    val isGazettedHoliday: Boolean = false
) {
    fun dateIso(): String = "%04d-%02d-%02d".format(year, month, day)

    fun matchesEdition(edition: OdiaPanjikaEdition?): Boolean =
        edition == null || editions.contains(edition)
}

data class OdiaSankrantiMonthInfo(
    val order: Int,
    val solarSignEnglish: String,
    val solarSignOdia: String,
    val odiaMasaName: String,
    val sankrantiName: String,
    val approxGregorianWindow: String,
    val keyTradition: String
)

data class OdiaYearMetadata(
    val sakabda: Int,
    val odiaSal: Int,
    val gajapatiAnka: Int,
    val vikramSamvat: Int,
    val odiaMasa: String,
    val odiaRitu: String,
    val odiaBara: String,
    val ayana: String,
    val shubhaKaryaNote: String
)

data class OdiaLiveUpdateNote(
    val dateIso: String,
    val titleEnglish: String,
    val titleOdia: String,
    val editionName: String,
    val detail: String,
    val tithiSummary: String = ""
)

data class OdiaAutoUpdateState(
    val selectedEdition: OdiaPanjikaEdition = OdiaPanjikaEdition.KOHINOOR,
    val autoUpdateEnabled: Boolean = true,
    val lastSyncedEpochMs: Long = 0L,
    val lastSyncStatus: String = "Built-in 2025–2027 8-edition Panjika ready",
    val isSyncing: Boolean = false,
    val liveNotes: List<OdiaLiveUpdateNote> = emptyList(),
    val isWebSearching: Boolean = false,
    val webSearchReport: String = "",
    val webSearchSources: List<GroundingSource> = emptyList(),
    val webSearchError: String? = null
)
