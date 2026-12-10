package com.example.data.holidays

import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguage

/**
 * Community-specific auspicious or sacred observance date (spanning Vedic Muhurats, Hijri
 * blessed nights, Nanakshahi Sangrand/Puranmashi, Christian feast/solemnity dates, Jain
 * Paryushan/Rohini Vrat, Buddhist Uposatha/Vesak, Parsi Roj days, and Tribal harvest dates).
 */
data class CommunityAuspiciousDate(
    val id: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val community: IndianCommunity,
    val defaultName: String,
    val localizedName: String,
    val sacredTiming: String,
    val auspiciousFor: String,
    val traditionNote: String,
    val isMajorSacredDay: Boolean = false,
    val isLiveFetched: Boolean = false
) {
    fun dateIso(): String = "%04d-%02d-%02d".format(year, month, day)

    fun localizedFormattedDate(language: IndianLanguage, useNativeNumerals: Boolean): String =
        I18nFormatter.formatShortDate(year, month, day, language, useNativeNumerals)
}

/**
 * Unified snapshot combining all four requested dimensions for an Indian community and region:
 * National Holidays, Regional State Holidays, Religious Festivals, and Auspicious Dates.
 */
data class CommunityCalendarBundle(
    val community: IndianCommunity,
    val state: IndianState,
    val year: Int,
    val language: IndianLanguage,
    val nationalHolidays: List<HolidayRecord>,
    val regionalHolidays: List<HolidayRecord>,
    val religiousFestivals: List<HolidayRecord>,
    val auspiciousDates: List<CommunityAuspiciousDate>
) {
    val totalEntries: Int
        get() = nationalHolidays.size + regionalHolidays.size + religiousFestivals.size + auspiciousDates.size
}

/**
 * Curated & astronomically synchronized community-specific auspicious dates and holiday bundle builder
 * covering all major Indian communities for 2025–2027.
 */
object CommunityAuspiciousDatesCatalog {

    private data class FixedOrYearlyTemplate(
        val key: String,
        val community: IndianCommunity,
        val defaultName: String,
        val localizedNames: Map<String, String> = emptyMap(),
        val sacredTiming: String,
        val auspiciousFor: String,
        val traditionNote: String,
        val isMajorSacredDay: Boolean = true,
        val datesByYear: Map<Int, Pair<Int, Int>>
    )

    private val curatedTemplates: List<FixedOrYearlyTemplate> = listOf(
        // --- ISLAMIC COMMUNITY SACRED & AUSPICIOUS DATES ---
        FixedOrYearlyTemplate(
            key = "islamic_shab_e_miraj",
            community = IndianCommunity.ISLAMIC,
            defaultName = "Shab-e-Miraj (27 Rajab)",
            localizedNames = mapOf("ur" to "شبِ معراج", "hi" to "शब-ए-मेराज", "bn" to "শবে মিরাজ"),
            sacredTiming = "After Maghrib through Fajr",
            auspiciousFor = "Night prayers (Nawafil), Quran recitation & gratitude",
            traditionNote = "Hijri Night Journey & Ascension observance",
            datesByYear = mapOf(2025 to (1 to 27), 2026 to (1 to 16), 2027 to (1 to 6))
        ),
        FixedOrYearlyTemplate(
            key = "islamic_shab_e_barat",
            community = IndianCommunity.ISLAMIC,
            defaultName = "Shab-e-Barat (15 Sha'ban)",
            localizedNames = mapOf("ur" to "شبِ برات", "hi" to "शब-ए-बरात", "bn" to "শবে বরাত"),
            sacredTiming = "Sunset to Dawn (14–15 Sha'ban)",
            auspiciousFor = "Seeking forgiveness, charity (Sadaqah) & family remembrance",
            traditionNote = "Blessed Mid-Sha'ban Night across India",
            datesByYear = mapOf(2025 to (2 to 14), 2026 to (2 to 3), 2027 to (1 to 23))
        ),
        FixedOrYearlyTemplate(
            key = "islamic_ramadan_start",
            community = IndianCommunity.ISLAMIC,
            defaultName = "First Day of Ramadan (1 Ramadan)",
            localizedNames = mapOf("ur" to "آغازِ رمضان المبارک", "hi" to "रमज़ान का पहला रोज़ा", "bn" to "রমজান শুরু"),
            sacredTiming = "Suhoor before Fajr & Iftar at Maghrib",
            auspiciousFor = "Fasting (Sawm), Taraweeh & heightened charitable giving",
            traditionNote = "Subject to Indian moon-sighting (Hilal committee)",
            datesByYear = mapOf(2025 to (3 to 2), 2026 to (2 to 19), 2027 to (2 to 8))
        ),
        FixedOrYearlyTemplate(
            key = "islamic_laylat_al_qadr",
            community = IndianCommunity.ISLAMIC,
            defaultName = "Shab-e-Qadr / Laylat al-Qadr (27 Ramadan)",
            localizedNames = mapOf("ur" to "شبِ قدر", "hi" to "शब-ए-क़द्र", "bn" to "শবে কদর"),
            sacredTiming = "Odd nights of last 10 days (Sunset to Fajr)",
            auspiciousFor = "Deep prayer, Dua, Quran study & charitable deeds",
            traditionNote = "Night of Decree honored as better than a thousand months",
            datesByYear = mapOf(2025 to (3 to 27), 2026 to (3 to 16), 2027 to (3 to 6))
        ),
        FixedOrYearlyTemplate(
            key = "islamic_jumaat_ul_wida",
            community = IndianCommunity.ISLAMIC,
            defaultName = "Jumat-ul-Wida (Last Friday of Ramadan)",
            localizedNames = mapOf("ur" to "جمعۃ الوداع", "hi" to "जुमात-उल-विदा", "bn" to "জুমাতুল বিদা"),
            sacredTiming = "Jumu'ah Congregational Prayer (~12:30–14:00 IST)",
            auspiciousFor = "Congregational prayer, Zakat-ul-Fitr & unity",
            traditionNote = "Revered final Friday of Ramadan across Indian mosques",
            datesByYear = mapOf(2025 to (3 to 28), 2026 to (3 to 20), 2027 to (3 to 5))
        ),
        FixedOrYearlyTemplate(
            key = "islamic_day_of_arafah",
            community = IndianCommunity.ISLAMIC,
            defaultName = "Day of Arafah (9 Dhul Hijjah)",
            localizedNames = mapOf("ur" to "یومِ عرفہ", "hi" to "यौम-ए-अराफ़ा"),
            sacredTiming = "Dawn to Maghrib (9th Dhul Hijjah)",
            auspiciousFor = "Voluntary fasting, heartfelt Dua & preparation for Eid-ul-Adha",
            traditionNote = "Most sacred day of Hajj pilgrimage",
            datesByYear = mapOf(2025 to (6 to 6), 2026 to (5 to 26), 2027 to (5 to 16))
        ),
        FixedOrYearlyTemplate(
            key = "islamic_new_year",
            community = IndianCommunity.ISLAMIC,
            defaultName = "Islamic New Year (1 Muharram)",
            localizedNames = mapOf("ur" to "یکم محرم / اسلامی نیا سال", "hi" to "इस्लामी नव वर्ष (मुहर्रम)"),
            sacredTiming = "All Day from Sunset Eve",
            auspiciousFor = "Reflection, peaceful resolutions & Hijri year commencement",
            traditionNote = "First day of the Hijri lunar calendar",
            datesByYear = mapOf(2025 to (6 to 27), 2026 to (6 to 17), 2027 to (6 to 6))
        ),

        // --- CHRISTIAN COMMUNITY SACRED & AUSPICIOUS DATES ---
        FixedOrYearlyTemplate(
            key = "christian_epiphany",
            community = IndianCommunity.CHRISTIAN,
            defaultName = "Feast of the Epiphany (Three Kings / Denaha)",
            localizedNames = mapOf("ml" to "ദനഹാ തിരുനാൾ", "ta" to "மூன்று அரசர் திருவிழா", "hi" to "एपिफेनी पर्व"),
            sacredTiming = "Morning Mass & Blessing of Homes",
            auspiciousFor = "House blessings, charitable outreach & Goa/Kerala feasts",
            traditionNote = "Known as Three Kings Feast in Goa & Pindi Perunnal (Denaha) in Kerala",
            datesByYear = mapOf(2025 to (1 to 6), 2026 to (1 to 6), 2027 to (1 to 6))
        ),
        FixedOrYearlyTemplate(
            key = "christian_ash_wednesday",
            community = IndianCommunity.CHRISTIAN,
            defaultName = "Ash Wednesday (Beginning of Lent)",
            localizedNames = mapOf("ml" to "വിഭൂതി ബുധൻ", "ta" to "சாம்பல் புதன்", "hi" to "भस्म बुधवार"),
            sacredTiming = "Morning & Evening Imposition of Ashes Service",
            auspiciousFor = "40-day Lenten fasting, almsgiving & spiritual renewal",
            traditionNote = "Marks commencement of the Lenten season",
            datesByYear = mapOf(2025 to (3 to 5), 2026 to (2 to 18), 2027 to (2 to 10))
        ),
        FixedOrYearlyTemplate(
            key = "christian_palm_sunday",
            community = IndianCommunity.CHRISTIAN,
            defaultName = "Palm Sunday (Hosanna Sunday)",
            localizedNames = mapOf("ml" to "ഓശാന ഞായർ", "ta" to "குருத்தோலை ஞாயிறு", "hi" to "खजूर रविवार"),
            sacredTiming = "Morning Palm Procession & Liturgy",
            auspiciousFor = "Holy Week entry, church processions & blessing of palm fronds",
            traditionNote = "Observed as Oshana Njayar in Kerala and Hosanna Sunday across India",
            datesByYear = mapOf(2025 to (4 to 13), 2026 to (3 to 29), 2027 to (3 to 21))
        ),
        FixedOrYearlyTemplate(
            key = "christian_st_thomas_dukrana",
            community = IndianCommunity.CHRISTIAN,
            defaultName = "Feast of St. Thomas (Dukrana)",
            localizedNames = mapOf("ml" to "ദുക്രാന (തോമാശ്ലീഹാ തിരുനാൾ)", "ta" to "புனித தோமையார் திருநாൾ"),
            sacredTiming = "Morning Qurbana & Family Feast",
            auspiciousFor = "Indian Christian heritage celebrations, weddings & community meals",
            traditionNote = "Honors St. Thomas the Apostle in Kerala, Chennai (Mylapore) & across India",
            datesByYear = mapOf(2025 to (7 to 3), 2026 to (7 to 3), 2027 to (7 to 3))
        ),
        FixedOrYearlyTemplate(
            key = "christian_assumption",
            community = IndianCommunity.CHRISTIAN,
            defaultName = "Feast of the Assumption of Mary",
            localizedNames = mapOf("ml" to "സ്വർഗ്ഗാരോപണ തിരുനാൾ", "ta" to "அன்னை மரியா விண்ணேற்பு விழா"),
            sacredTiming = "Morning & Evening Festive Mass",
            auspiciousFor = "Marian shrine pilgrimages (Velankanni, Bandra, Goa)",
            traditionNote = "Major Christian solemnity coinciding with India's Independence Day",
            datesByYear = mapOf(2025 to (8 to 15), 2026 to (8 to 15), 2027 to (8 to 15))
        ),
        FixedOrYearlyTemplate(
            key = "christian_st_francis_xavier",
            community = IndianCommunity.CHRISTIAN,
            defaultName = "Feast of St. Francis Xavier (Goa)",
            localizedNames = mapOf("kok" to "सांत फ्रान्सिस शावьераचे फेस्त", "mr" to "सेंट फ्रान्सिस झेवियर पर्व"),
            sacredTiming = "Morning High Mass at Old Goa Bom Jesus Basilica",
            auspiciousFor = "Pilgrimage, thanksgiving & regional Goa observance",
            traditionNote = "Major Goan Christian feast and state holiday",
            datesByYear = mapOf(2025 to (12 to 3), 2026 to (12 to 3), 2027 to (12 to 3))
        ),

        // --- JAIN COMMUNITY SACRED & AUSPICIOUS DATES ---
        FixedOrYearlyTemplate(
            key = "jain_akshaya_tritiya_varshitap",
            community = IndianCommunity.JAIN,
            defaultName = "Jain Akshaya Tritiya (Varshitap Parna)",
            localizedNames = mapOf("hi" to "अक्षय तृतीया (वर्षीतप पारणा)", "gu" to "અક્ષય તૃતીયા (વર્ષીતપ પારણાં)"),
            sacredTiming = "Morning Ikhshu-Ras (Sugarcane Juice) Parna",
            auspiciousFor = "Breaking year-long Varshitap penance, charity & temple worship",
            traditionNote = "Commemorates Bhagwan Rishabhdev's first Parna at Hastinapur",
            datesByYear = mapOf(2025 to (4 to 30), 2026 to (4 to 19), 2027 to (5 to 9))
        ),
        FixedOrYearlyTemplate(
            key = "jain_paryushan_start",
            community = IndianCommunity.JAIN,
            defaultName = "Paryushan Parva Begins (Shwetambara)",
            localizedNames = mapOf("hi" to "पर्युषण महापर्व आरंभ", "gu" to "પર્યુષણ મહાપર્વ પ્રારંભ"),
            sacredTiming = "Pratikraman & Samayik Morning-Evening",
            auspiciousFor = "Ahimsa, fasting, scripture listening (Kalpasutra) & introspection",
            traditionNote = "8-day Shwetambara sacred festival followed by Das Lakshana",
            datesByYear = mapOf(2025 to (8 to 20), 2026 to (9 to 8), 2027 to (8 to 29))
        ),
        FixedOrYearlyTemplate(
            key = "jain_das_lakshana_anant_chaturdashi",
            community = IndianCommunity.JAIN,
            defaultName = "Das Lakshana / Anant Chaturdashi (Digambara)",
            localizedNames = mapOf("hi" to "दशलक्षण महापर्व समापन", "gu" to "દશલક્ષણ મહાપર્વ"),
            sacredTiming = "Morning Abhishek & Vidhan",
            auspiciousFor = "Uttam Kshama (forgiveness), contemplation & community Seva",
            traditionNote = "Culmination of 10-day Digambara Das Lakshana Parva",
            datesByYear = mapOf(2025 to (9 to 6), 2026 to (9 to 25), 2027 to (9 to 15))
        ),
        FixedOrYearlyTemplate(
            key = "jain_jnan_panchami",
            community = IndianCommunity.JAIN,
            defaultName = "Jnan Panchami / Labh Panchami",
            localizedNames = mapOf("hi" to "ज्ञान पंचमी", "gu" to "જ્ઞાન પંચમી / લાભ પાંચમ"),
            sacredTiming = "Morning Saraswati & Agam Scripture Puja",
            auspiciousFor = "Revering sacred Jain scriptures, education & new ethical ventures",
            traditionNote = "Fifth day of Kartik Shukla celebrated across Gujarat & Rajasthan",
            datesByYear = mapOf(2025 to (10 to 26), 2026 to (11 to 14), 2027 to (11 to 3))
        ),
        FixedOrYearlyTemplate(
            key = "jain_mahavir_nirvana",
            community = IndianCommunity.JAIN,
            defaultName = "Mahavir Nirvana & Vira Samvat New Year",
            localizedNames = mapOf("hi" to "महावीर निर्वाण / वीर निर्वाण संवत्", "gu" to "મહાવીર નિર્વાણ દિવસ"),
            sacredTiming = "Brahma Muhurta Laddoo Offering & Gautam Swami Kevalgyan",
            auspiciousFor = "Nirvana Laddoo offering, meditation & spiritual new year",
            traditionNote = "Observed on Diwali morning across Jain temples (Pavapuri)",
            datesByYear = mapOf(2025 to (10 to 20), 2026 to (11 to 8), 2027 to (10 to 29))
        ),

        // --- PARSI / ZOROASTRIAN COMMUNITY SACRED & AUSPICIOUS DATES ---
        FixedOrYearlyTemplate(
            key = "parsi_jamshedi_navroz_spring",
            community = IndianCommunity.PARSI_ZOROASTRIAN,
            defaultName = "Jamshedi Navroz (Vernal Equinox)",
            localizedNames = mapOf("gu" to "જમશેદી નવરોઝ", "hi" to "जमशेदी नवरोज़"),
            sacredTiming = "Equinox Hour & Morning Atash Behram Prayer",
            auspiciousFor = "Haft-Seen table, thanksgiving & visiting Fire Temple",
            traditionNote = "Spring equinox festival celebrated by Fasli & Indian Parsis",
            datesByYear = mapOf(2025 to (3 to 21), 2026 to (3 to 21), 2027 to (3 to 21))
        ),
        FixedOrYearlyTemplate(
            key = "parsi_zarthost_no_diso",
            community = IndianCommunity.PARSI_ZOROASTRIAN,
            defaultName = "Zarthost No Diso (Shenshai)",
            localizedNames = mapOf("gu" to "ઝરથોસ્ત નો દિસો", "hi" to "ज़रथोस्त नो दिसो"),
            sacredTiming = "Morning Jashan & Prayer at Agiary",
            auspiciousFor = "Honoring Prophet Zarathustra's wisdom of Good Thoughts, Words & Deeds",
            traditionNote = "Remembrance of Prophet Zarathustra (Khorshed Roj, Dae Mahino)",
            datesByYear = mapOf(2025 to (5 to 26), 2026 to (5 to 26), 2027 to (5 to 26))
        ),
        FixedOrYearlyTemplate(
            key = "parsi_kadmi_navroz",
            community = IndianCommunity.PARSI_ZOROASTRIAN,
            defaultName = "Kadmi Parsi New Year (Fravardin Mahino)",
            localizedNames = mapOf("gu" to "કદમી નવરોઝ", "hi" to "कदमी नवरोज़"),
            sacredTiming = "Morning Jashan & Sweet Ravo Feast",
            auspiciousFor = "Kadmi New Year beginnings, charity & community prayer",
            traditionNote = "Observed by Kadmi Zoroastrians 30 days ahead of Shenshai calendar",
            datesByYear = mapOf(2025 to (7 to 16), 2026 to (7 to 16), 2027 to (7 to 16))
        ),
        FixedOrYearlyTemplate(
            key = "parsi_shenshai_pateti_navroz",
            community = IndianCommunity.PARSI_ZOROASTRIAN,
            defaultName = "Shenshai Navroz & Khordad Sal Season",
            localizedNames = mapOf("gu" to "શહેનશાહી નવરોઝ", "hi" to "शहंशाही नवरोज़"),
            sacredTiming = "Morning Agiary Visit & Sandalwood Sukhad Offering",
            auspiciousFor = "New Year blessings, family feasting & community charity",
            traditionNote = "Main Shenshai Parsi New Year celebrated in Maharashtra & Gujarat",
            datesByYear = mapOf(2025 to (8 to 15), 2026 to (8 to 15), 2027 to (8 to 15))
        ),
        FixedOrYearlyTemplate(
            key = "parsi_khordad_sal",
            community = IndianCommunity.PARSI_ZOROASTRIAN,
            defaultName = "Khordad Sal (Birth of Prophet Zarathustra)",
            localizedNames = mapOf("gu" to "ખોરદાદ સાલ", "hi" to "खोरदाद साल"),
            sacredTiming = "Morning Khordad Roj Jashan",
            auspiciousFor = "Sacred prayers, feasts & community harmony",
            traditionNote = "6th day after Shenshai Navroz (Khordad Roj, Fravardin Mahino)",
            datesByYear = mapOf(2025 to (8 to 20), 2026 to (8 to 20), 2027 to (8 to 20))
        ),

        // --- BUDDHIST COMMUNITY EXTRA SACRED DATES ---
        FixedOrYearlyTemplate(
            key = "buddhist_magha_puja",
            community = IndianCommunity.BUDDHIST,
            defaultName = "Magha Puja (Sangha Day Full Moon)",
            localizedNames = mapOf("hi" to "माघ पूजा", "bn" to "মাঘী পূর্ণিমা"),
            sacredTiming = "Full Moon Evening Lamp Lighting & Chanting",
            auspiciousFor = "Sila observance, monastery offerings & Metta meditation",
            traditionNote = "Honors the spontaneous gathering of 1,250 enlightened Arhats",
            datesByYear = mapOf(2025 to (2 to 12), 2026 to (2 to 1), 2027 to (2 to 20))
        ),
        FixedOrYearlyTemplate(
            key = "buddhist_asalha_puja",
            community = IndianCommunity.BUDDHIST,
            defaultName = "Asalha Puja / Dharma Chakra Day (Sarnath)",
            localizedNames = mapOf("hi" to "धर्मचक्र प्रवर्तन दिवस (आषाढ़ पूर्णिमा)"),
            sacredTiming = "Evening Sutta Chanting & Rain Retreat (Vassa) Vow",
            auspiciousFor = "Reflecting on the First Sermon at Sarnath & mindful living",
            traditionNote = "Ashadha Purnima sacred to Theravada & Indian Buddhists",
            datesByYear = mapOf(2025 to (7 to 10), 2026 to (7 to 29), 2027 to (7 to 18))
        ),
        FixedOrYearlyTemplate(
            key = "buddhist_lhabab_duchen",
            community = IndianCommunity.BUDDHIST,
            defaultName = "Lhabab Duchen (Buddha's Descent Day)",
            localizedNames = mapOf("hi" to "ल्हाबाब दुचेन"),
            sacredTiming = "All Day (Virtuous Deeds Multiplied 10 Million Times)",
            auspiciousFor = "Compassion, generosity, prayer flags & butter lamp offerings",
            traditionNote = "One of the four great Himalayan Buddhist festivals (Ladakh, Sikkim, Arunachal)",
            datesByYear = mapOf(2025 to (11 to 11), 2026 to (11 to 1), 2027 to (11 to 20))
        ),

        // --- INDIGENOUS / TRIBAL & FOLK HERITAGE SACRED DATES ---
        FixedOrYearlyTemplate(
            key = "tribal_sarhul_spring",
            community = IndianCommunity.INDIGENOUS_TRIBAL,
            defaultName = "Sarhul Nature & Sal Blossom Sacred Day",
            localizedNames = mapOf("hi" to "सरहुल पर्व", "or" to "ସରହୁଲ ପର୍ବ", "bn" to "সরহুল"),
            sacredTiming = "Morning Sarna Grove Worship (Pahan)",
            auspiciousFor = "Honoring Mother Earth, Sal tree blossoms & spring sowing",
            traditionNote = "Prime Chota Nagpur festival (Oraon, Munda, Ho & Santal communities)",
            datesByYear = mapOf(2025 to (4 to 1), 2026 to (3 to 22), 2027 to (4 to 10))
        ),
        FixedOrYearlyTemplate(
            key = "tribal_karma_puja",
            community = IndianCommunity.INDIGENOUS_TRIBAL,
            defaultName = "Karma / Karam Ekadashi Harvest Ritual",
            localizedNames = mapOf("hi" to "करमा पूजा", "or" to "କରମା ପର୍ବ"),
            sacredTiming = "Evening Karam Tree Branch Installation & Folk Dance",
            auspiciousFor = "Community solidarity, good harvest & protection of youth",
            traditionNote = "Celebrated across Jharkhand, Chhattisgarh, Odisha, West Bengal & Assam",
            datesByYear = mapOf(2025 to (9 to 3), 2026 to (9 to 22), 2027 to (9 to 11))
        ),
        FixedOrYearlyTemplate(
            key = "tribal_wangala_100_drums",
            community = IndianCommunity.INDIGENOUS_TRIBAL,
            defaultName = "Wangala (100 Drums Harvest Thanksgiving)",
            localizedNames = mapOf("hi" to "वांगला महोत्सव (मेघालय)"),
            sacredTiming = "Rugala & Sasat So'a Fire Ceremony",
            auspiciousFor = "Offering first harvest to Misi Saljong (Sun God)",
            traditionNote = "Garo post-harvest sacred thanksgiving in Meghalaya",
            datesByYear = mapOf(2025 to (11 to 7), 2026 to (11 to 6), 2027 to (11 to 5))
        ),
        FixedOrYearlyTemplate(
            key = "tribal_hornbill_inauguration",
            community = IndianCommunity.INDIGENOUS_TRIBAL,
            defaultName = "Nagaland Heritage & Hornbill Opening Day",
            localizedNames = mapOf("hi" to "हॉर्नबिल महोत्सव आरंभ"),
            sacredTiming = "Morning Heritage Ceremony at Kisama",
            auspiciousFor = "Inter-tribal cultural unity, folk music & indigenous crafts",
            traditionNote = "Coincides with Nagaland Statehood Day (Dec 1)",
            datesByYear = mapOf(2025 to (12 to 1), 2026 to (12 to 1), 2027 to (12 to 1))
        )
    )

    /**
     * Resolves curated & astronomically derived auspicious dates for a given [community],
     * [year], and [language].
     */
    fun getAuspiciousDates(
        community: IndianCommunity,
        year: Int,
        language: IndianLanguage
    ): List<CommunityAuspiciousDate> {
        val safeYear = year.coerceIn(2025, 2027)
        val langCode = language.code

        val results = mutableListOf<CommunityAuspiciousDate>()
        val vedicYearDates by lazy { AuspiciousDatesDatabase.auspiciousDatesForYear(safeYear, langCode) }

        when (community) {
            IndianCommunity.HINDU -> {
                vedicYearDates.forEach { rec ->
                    results += CommunityAuspiciousDate(
                        id = "aus_${community.id}_${rec.id}",
                        year = rec.year,
                        month = rec.month,
                        day = rec.day,
                        community = IndianCommunity.HINDU,
                        defaultName = rec.defaultName,
                        localizedName = rec.localizedName,
                        sacredTiming = "${rec.tithiSummary} · ${rec.nakshatraSummary}",
                        auspiciousFor = rec.auspiciousFor,
                        traditionNote = rec.traditionNote,
                        isMajorSacredDay = rec.isGoldenSiddhaDay ||
                            rec.category == AuspiciousDateCategory.SHUBH_MUHURAT_YOGA ||
                            rec.category == AuspiciousDateCategory.PURNIMA
                    )
                }
            }

            IndianCommunity.SIKH -> {
                // 12 Nanakshahi Sangrands align with Solar Sankrantis, plus Purnimas (Puranmashi) & Amavasyas (Massya)
                vedicYearDates
                    .filter {
                        it.category == AuspiciousDateCategory.SANKRANTI ||
                            it.category == AuspiciousDateCategory.PURNIMA ||
                            it.category == AuspiciousDateCategory.AMAVASYA
                    }
                    .forEach { rec ->
                        val sikhLabel = when (rec.category) {
                            AuspiciousDateCategory.SANKRANTI -> "Sangrand (${rec.defaultName})"
                            AuspiciousDateCategory.PURNIMA -> "Puranmashi (${rec.defaultName})"
                            AuspiciousDateCategory.AMAVASYA -> "Massya (${rec.defaultName})"
                            else -> rec.defaultName
                        }
                        val note = when (rec.category) {
                            AuspiciousDateCategory.SANKRANTI -> "Start of new Nanakshahi solar month · Barah Maha recitation at Gurdwara"
                            AuspiciousDateCategory.PURNIMA -> "Full Moon Puranmashi · Kirtan, Path & Langar Seva"
                            else -> "New Moon Massya observance · Early morning Amritvela Simran"
                        }
                        results += CommunityAuspiciousDate(
                            id = "aus_sikh_${rec.id}",
                            year = rec.year,
                            month = rec.month,
                            day = rec.day,
                            community = IndianCommunity.SIKH,
                            defaultName = sikhLabel,
                            localizedName = if (langCode == "pa") sikhLabel else rec.localizedName,
                            sacredTiming = "Amritvela (03:30–06:00) & Morning Asa Di Var",
                            auspiciousFor = "Gurdwara Darshan, Barah Maha / Sukhmani Sahib Path & Langar",
                            traditionNote = note,
                            isMajorSacredDay = rec.category == AuspiciousDateCategory.SANKRANTI
                        )
                    }
            }

            IndianCommunity.BUDDHIST -> {
                results += templatesForCommunity(IndianCommunity.BUDDHIST, safeYear, langCode)
                vedicYearDates
                    .filter {
                        it.category == AuspiciousDateCategory.PURNIMA ||
                            it.category == AuspiciousDateCategory.AMAVASYA
                    }
                    .forEach { rec ->
                        val uposathaName = if (rec.category == AuspiciousDateCategory.PURNIMA) {
                            "Full Moon Uposatha (${rec.defaultName})"
                        } else {
                            "New Moon Uposatha (${rec.defaultName})"
                        }
                        results += CommunityAuspiciousDate(
                            id = "aus_buddhist_${rec.id}",
                            year = rec.year,
                            month = rec.month,
                            day = rec.day,
                            community = IndianCommunity.BUDDHIST,
                            defaultName = uposathaName,
                            localizedName = rec.localizedName,
                            sacredTiming = "Morning to Sunset (Eight Precepts Day)",
                            auspiciousFor = "Vipassana meditation, Eight Precepts & Dhamma study",
                            traditionNote = "Lunar Uposatha observance day across Indian Buddhist Viharas",
                            isMajorSacredDay = rec.month == 5 && rec.category == AuspiciousDateCategory.PURNIMA
                        )
                    }
            }

            IndianCommunity.ALL_COMMUNITIES -> {
                results += curatedTemplates.mapNotNull { it.toRecord(safeYear, langCode) }
                vedicYearDates
                    .filter {
                        it.isGoldenSiddhaDay ||
                            it.category == AuspiciousDateCategory.SHUBH_MUHURAT_YOGA ||
                            it.category == AuspiciousDateCategory.SANKRANTI
                    }
                    .forEach { rec ->
                        results += CommunityAuspiciousDate(
                            id = "aus_all_${rec.id}",
                            year = rec.year,
                            month = rec.month,
                            day = rec.day,
                            community = IndianCommunity.HINDU,
                            defaultName = rec.defaultName,
                            localizedName = rec.localizedName,
                            sacredTiming = "${rec.tithiSummary} · ${rec.nakshatraSummary}",
                            auspiciousFor = rec.auspiciousFor,
                            traditionNote = rec.traditionNote,
                            isMajorSacredDay = true
                        )
                    }
            }

            else -> {
                results += templatesForCommunity(community, safeYear, langCode)
            }
        }

        return results
            .distinctBy { "${it.year}-${it.month}-${it.day}-${it.defaultName.lowercase()}" }
            .sortedWith(compareBy<CommunityAuspiciousDate> { it.year }.thenBy { it.month }.thenBy { it.day })
    }

    private fun templatesForCommunity(
        community: IndianCommunity,
        year: Int,
        languageCode: String
    ): List<CommunityAuspiciousDate> {
        return curatedTemplates
            .filter { it.community == community }
            .mapNotNull { it.toRecord(year, languageCode) }
    }

    private fun FixedOrYearlyTemplate.toRecord(
        year: Int,
        languageCode: String
    ): CommunityAuspiciousDate? {
        val md = datesByYear[year] ?: return null
        val localized = localizedNames[languageCode] ?: defaultName
        return CommunityAuspiciousDate(
            id = "aus_${community.id}_${key}_$year",
            year = year,
            month = md.first,
            day = md.second,
            community = community,
            defaultName = defaultName,
            localizedName = localized,
            sacredTiming = sacredTiming,
            auspiciousFor = auspiciousFor,
            traditionNote = traditionNote,
            isMajorSacredDay = isMajorSacredDay
        )
    }

    /**
     * Merges curated + live-fetched holidays and auspicious dates into a complete 4-facet
     * [CommunityCalendarBundle] for any selected community, state, year, and language.
     */
    fun buildBundle(
        community: IndianCommunity,
        state: IndianState,
        year: Int,
        language: IndianLanguage,
        stateHolidaysForYear: List<HolidayRecord>,
        fetchedCommunityHolidays: List<HolidayRecord> = emptyList(),
        fetchedAuspiciousDates: List<CommunityAuspiciousDate> = emptyList()
    ): CommunityCalendarBundle {
        val mergedHolidays = HolidayDatabase.mergeCuratedAndFetchedHolidays(
            curated = stateHolidaysForYear,
            fetched = fetchedCommunityHolidays,
            state = state,
            year = year
        ).filter { community.matchesHoliday(it, state) }

        val national = mergedHolidays.filter { it.significance == CulturalSignificance.NATIONAL }
        val regional = mergedHolidays.filter {
            it.significance == CulturalSignificance.REGIONAL_STATE ||
                it.significance == CulturalSignificance.CULTURAL_HERITAGE ||
                (!it.isPanIndia() && it.significance != CulturalSignificance.NATIONAL && it.significance != CulturalSignificance.RELIGIOUS)
        }
        val festivals = mergedHolidays.filter {
            it.significance == CulturalSignificance.RELIGIOUS ||
                it.significance == CulturalSignificance.HARVEST_SEASONAL
        }

        val curatedAuspicious = getAuspiciousDates(community, year, language)
        val combinedAuspicious = (fetchedAuspiciousDates + curatedAuspicious)
            .distinctBy {
                val normalized = it.defaultName.lowercase().replace(Regex("[^a-z0-9]+"), "")
                "${it.year}_${it.month}_${it.day}_$normalized"
            }
            .sortedWith(compareBy<CommunityAuspiciousDate> { it.year }.thenBy { it.month }.thenBy { it.day })

        return CommunityCalendarBundle(
            community = community,
            state = state,
            year = year,
            language = language,
            nationalHolidays = national,
            regionalHolidays = regional,
            religiousFestivals = festivals,
            auspiciousDates = combinedAuspicious
        )
    }
}
