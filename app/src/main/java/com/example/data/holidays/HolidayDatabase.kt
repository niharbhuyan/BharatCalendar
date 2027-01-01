package com.example.data.holidays

/**
 * Categorization of Indian holidays and observances by cultural and civic significance.
 */
enum class CulturalSignificance(val displayName: String) {
    NATIONAL("National"),
    RELIGIOUS("Religious"),
    HARVEST_SEASONAL("Harvest & Seasonal"),
    REGIONAL_STATE("State & Regional"),
    CULTURAL_HERITAGE("Cultural Heritage")
}

/**
 * Religious, cultural, and civic tradition classification for festival visibility preferences.
 */
enum class HolidayReligion(val displayName: String, val shortLabel: String) {
    HINDU("Hindu", "Hindu"),
    ISLAMIC("Islamic", "Islamic"),
    SIKH("Sikh", "Sikh"),
    CHRISTIAN("Christian", "Christian"),
    BUDDHIST("Buddhist", "Buddhist"),
    JAIN("Jain", "Jain"),
    PARSI_ZOROASTRIAN("Parsi / Zoroastrian", "Parsi"),
    CIVIC_CULTURAL("Civic, State & Heritage", "Civic / State");

    fun localizedLabel(languageCode: String): String =
        HolidayLocalizationCatalog.localizedReligionLabel(this, languageCode)

    companion object {
        fun fromRaw(raw: String?, tradition: String = "", title: String = ""): HolidayReligion {
            val combined = listOfNotNull(raw, tradition, title).joinToString(" ").lowercase()
            return when {
                "parsi" in combined || "zoroast" in combined || "navroz" in combined ||
                    "pateti" in combined || "khordad" in combined -> PARSI_ZOROASTRIAN
                "islam" in combined || "eid" in combined || "muharram" in combined ||
                    "ramadan" in combined || "bakrid" in combined || "milad" in combined ||
                    "shab-e" in combined || "jumat" in combined -> ISLAMIC
                "sikh" in combined || "guru nanak" in combined || "guru gobind" in combined ||
                    "guru arjan" in combined || "guru tegh" in combined || "hola mohalla" in combined ||
                    "gurpurab" in combined || "bandi chhor" in combined || "vaishakhi" in combined -> SIKH
                "christ" in combined || "good friday" in combined || "easter" in combined ||
                    "epiphany" in combined || "francis xavier" in combined -> CHRISTIAN
                "buddh" in combined || "vesak" in combined || "losar" in combined ||
                    "saga dawa" in combined || "hemis" in combined || "pang lhabsol" in combined ||
                    "losoong" in combined || "asalha" in combined -> BUDDHIST
                "jain" in combined || "mahavir" in combined || "paryushan" in combined ||
                    "samvatsari" in combined -> JAIN
                "national" in combined || "republic" in combined || "independence" in combined ||
                    "gandhi" in combined || "ambedkar" in combined || "statehood" in combined ||
                    "foundation" in combined || "liberation" in combined || "gregorian" in combined ||
                    "hornbill" in combined || "chapchar" in combined || "rajyotsava" in combined ||
                    "diwas" in combined || "dibasa" in combined -> CIVIC_CULTURAL
                "hindu" in combined || "puja" in combined || "shiv" in combined ||
                    "krishna" in combined || "rama" in combined || "ganesh" in combined ||
                    "diwali" in combined || "holi" in combined || "navratri" in combined ||
                    "dussehra" in combined || "sankranti" in combined || "pongal" in combined ||
                    "onam" in combined || "bihu" in combined || "ugadi" in combined ||
                    "chhath" in combined || "rath yatra" in combined || "raksha" in combined ||
                    "vishu" in combined || "nuakhai" in combined || "lohri" in combined ||
                    "karwa" in combined || "teej" in combined || "thaipusam" in combined ||
                    "sarhul" in combined || "hanuman" in combined || "ekadashi" in combined ||
                    "dhanteras" in combined || "purnima" in combined || "gita" in combined -> HINDU
                else -> CIVIC_CULTURAL
            }
        }
    }
}

/**
 * Structured Holiday record categorized by state applicability, cultural significance,
 * religious tradition, multi-language native names, and observance metadata.
 */
data class HolidayRecord(
    val id: String,
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
    val defaultName: String,
    val localizedNames: Map<String, String> = emptyMap(),
    val states: Set<IndianState>, // IndianState.ALL_INDIA means pan-India
    val significance: CulturalSignificance,
    val tradition: String,
    val description: String,
    val gazetted: Boolean = false,
    val religion: HolidayReligion = HolidayReligion.CIVIC_CULTURAL,
    val isLiveFetched: Boolean = false
) {
    fun localizedTitle(languageCode: String): String =
        HolidayLocalizationCatalog.localizedFestivalName(
            canonicalKey = canonicalPreferenceKey(),
            defaultName = defaultName,
            explicitLocalizedNames = localizedNames,
            languageCode = languageCode
        )

    fun localizedFormattedDate(
        language: com.example.localization.IndianLanguage,
        useNativeNumerals: Boolean
    ): String = HolidayLocalizationCatalog.formatLocalizedDate(this, language, useNativeNumerals)

    fun isApplicableTo(state: IndianState): Boolean =
        state == IndianState.ALL_INDIA ||
            states.contains(IndianState.ALL_INDIA) ||
            states.contains(state)

    fun isPanIndia(): Boolean = states.contains(IndianState.ALL_INDIA)

    fun dateIso(): String = "%04d-%02d-%02d".format(year, month, day)

    /**
     * Stable key independent of year so hiding/pinning a festival persists across calendar years.
     */
    fun canonicalPreferenceKey(): String {
        val withoutYear = id.replace(Regex("_\\d{4}$"), "")
        return if (withoutYear.isNotBlank() && !isLiveFetched) {
            withoutYear.lowercase()
        } else {
            defaultName.lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { id.lowercase() }
        }
    }
}

/**
 * Curated multi-year Indian Holiday Database (2025–2027) covering National holidays,
 * pan-India religious festivals, harvest festivals, and state-specific regional observances
 * across all major regions of India.
 */
object HolidayDatabase {

    private data class FestivalTemplate(
        val key: String,
        val defaultName: String,
        val localizedNames: Map<String, String>,
        val states: Set<IndianState>,
        val significance: CulturalSignificance,
        val tradition: String,
        val description: String,
        val gazetted: Boolean,
        val religion: HolidayReligion,
        val datesByYear: Map<Int, Pair<Int, Int>> // year -> (month, day)
    )

    private val templates: List<FestivalTemplate> = listOf(
        FestivalTemplate(
            key = "new_year",
            defaultName = "New Year's Day",
            localizedNames = mapOf(
                "hi" to "नव वर्ष", "bn" to "নববর্ষ", "te" to "నూతన సంవత్సరం",
                "mr" to "नवीन वर्ष", "ta" to "புத்தாண்டு", "ur" to "نیا سال",
                "gu" to "નવું વર્ષ", "kn" to "ಹೊಸ ವರ್ಷ", "or" to "ନବ ବର୍ଷ",
                "ml" to "പുതുവർഷം", "pa" to "ਨਵਾਂ ਸਾਲ", "as" to "নৱবৰ্ষ", "ks" to "نۆو ؤری"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Gregorian Calendar",
            description = "First day of the Gregorian calendar year celebrated nationwide.",
            gazetted = false,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (1 to 1), 2026 to (1 to 1), 2027 to (1 to 1))
        ),
        FestivalTemplate(
            key = "guru_gobind_singh_jayanti",
            defaultName = "Guru Gobind Singh Jayanti",
            localizedNames = mapOf("pa" to "ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜਯੰਤੀ", "hi" to "गुरु गोबिंद सिंह जयंती"),
            states = setOf(IndianState.PUNJAB, IndianState.CHANDIGARH, IndianState.HARYANA, IndianState.HIMACHAL_PRADESH, IndianState.DELHI, IndianState.BIHAR),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Sikh Gurpurab",
            description = "Birth anniversary of Guru Gobind Singh Ji, the tenth Sikh Guru and founder of the Khalsa.",
            gazetted = true,
            religion = HolidayReligion.SIKH,
            datesByYear = mapOf(2025 to (1 to 6), 2026 to (1 to 26), 2027 to (1 to 15))
        ),
        FestivalTemplate(
            key = "lohri",
            defaultName = "Lohri",
            localizedNames = mapOf(
                "hi" to "लोहड़ी", "pa" to "ਲੋਹੜੀ", "ur" to "لوہڑی", "ks" to "لوہری"
            ),
            states = setOf(IndianState.PUNJAB, IndianState.HARYANA, IndianState.HIMACHAL_PRADESH, IndianState.CHANDIGARH, IndianState.DELHI, IndianState.JAMMU_KASHMIR),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Punjabi & North Indian Winter Harvest",
            description = "Bonfire festival marking the passing of the winter solstice and sugarcane harvest.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (1 to 13), 2026 to (1 to 13), 2027 to (1 to 13))
        ),
        FestivalTemplate(
            key = "makar_sankranti",
            defaultName = "Makar Sankranti / Uttarayan",
            localizedNames = mapOf(
                "hi" to "मकर संक्रांति", "bn" to "মকর সংক্রান্তি", "te" to "మకర సంక్రాంతి",
                "mr" to "मकर संक्रांत", "gu" to "ઉત્તરાયણ / મકરસંક્રાંતિ", "kn" to "ಮಕರ ಸಂಕ್ರಾಂತಿ",
                "or" to "ମକର ସଂକ୍ରାନ୍ତି", "pa" to "ਮਾਘੀ", "as" to "মকৰ সংক্ৰান্তি"
            ),
            states = setOf(
                IndianState.GUJARAT, IndianState.MAHARASHTRA, IndianState.KARNATAKA,
                IndianState.ANDHRA_PRADESH, IndianState.TELANGANA, IndianState.UTTAR_PRADESH,
                IndianState.BIHAR, IndianState.RAJASTHAN, IndianState.MADHYA_PRADESH,
                IndianState.ODISHA, IndianState.WEST_BENGAL, IndianState.UTTARAKHAND
            ),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Solar Transit (Capricorn)",
            description = "Celebrates the sun's northward journey (Uttarayan), kite flying, and winter harvest.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (1 to 14), 2026 to (1 to 14), 2027 to (1 to 14))
        ),
        FestivalTemplate(
            key = "pongal",
            defaultName = "Thai Pongal",
            localizedNames = mapOf(
                "ta" to "தைப் பொங்கல்", "te" to "పొంగల్", "kn" to "ಪೊಂಗಲ್",
                "ml" to "പൊങ്കൽ", "hi" to "पोंगल"
            ),
            states = setOf(IndianState.TAMIL_NADU, IndianState.PUDUCHERRY, IndianState.ANDHRA_PRADESH),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Tamil Harvest Thanksgiving",
            description = "Four-day Tamil harvest festival thanking the Sun God (Surya) with freshly cooked sweet Pongal.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (1 to 14), 2026 to (1 to 15), 2027 to (1 to 15))
        ),
        FestivalTemplate(
            key = "magh_bihu",
            defaultName = "Magh Bihu (Bhogali Bihu)",
            localizedNames = mapOf(
                "as" to "মাঘ বিহু (ভোগালী বিহু)", "bn" to "মাঘ বিহু", "hi" to "माघ बिहू"
            ),
            states = setOf(IndianState.ASSAM, IndianState.ARUNACHAL_PRADESH, IndianState.MEGHALAYA),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Assamese Harvest Festival",
            description = "Assamese harvest feast marked by Uruka community feasts and Meji bonfires.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (1 to 15), 2026 to (1 to 15), 2027 to (1 to 15))
        ),
        FestivalTemplate(
            key = "thaipusam",
            defaultName = "Thaipusam",
            localizedNames = mapOf("ta" to "தைப்பூசம்", "ml" to "തൈപ്പൂയം", "hi" to "थाईपुसम"),
            states = setOf(IndianState.TAMIL_NADU, IndianState.PUDUCHERRY, IndianState.KERALA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Lord Murugan Devotion",
            description = "Major Tamil religious festival celebrating Lord Murugan's divine Vel spear victory.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (2 to 11), 2026 to (2 to 1), 2027 to (1 to 22))
        ),
        FestivalTemplate(
            key = "republic_day",
            defaultName = "Republic Day",
            localizedNames = mapOf(
                "hi" to "गणतंत्र दिवस", "bn" to "প্রজাতন্ত্র দিবস", "te" to "గణతంత్ర దినోత్సవం",
                "mr" to "प्रजासत्ताक दिन", "ta" to "குடியரசு தினம்", "ur" to "یوم جمہوریہ",
                "gu" to "પ્રજાસત્તાક દિન", "kn" to "ಗಣರಾಜ್ಯೋತ್ಸವ", "or" to "ସାଧାରଣତନ୍ତ୍ର ଦିବସ",
                "ml" to "റിപ്പബ്ലിക് ദിനം", "pa" to "ਗਣਤੰਤਰ ਦਿਵਸ", "as" to "গণতন্ত্ৰ দিৱস", "ks" to "یومِ جمہوریہ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.NATIONAL,
            tradition = "Constitutional National Holiday",
            description = "Commemorates the adoption of the Constitution of India on 26 January 1950.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (1 to 26), 2026 to (1 to 26), 2027 to (1 to 26))
        ),
        FestivalTemplate(
            key = "vasant_panchami",
            defaultName = "Vasant Panchami / Saraswati Puja",
            localizedNames = mapOf(
                "hi" to "वसंत पंचमी", "bn" to "সরস্বতী পূজা", "or" to "ସରସ୍ୱତୀ ପୂଜା",
                "as" to "সৰস্বতী পূজা", "pa" to "ਬਸੰਤ ਪੰਚਮੀ", "gu" to "વસંત પંચમી",
                "mr" to "वसंत पंचमी", "te" to "వసంత పంచమి"
            ),
            states = setOf(IndianState.WEST_BENGAL, IndianState.ODISHA, IndianState.ASSAM, IndianState.BIHAR, IndianState.UTTAR_PRADESH, IndianState.HARYANA, IndianState.PUNJAB, IndianState.TRIPURA, IndianState.JHARKHAND),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Spring & Goddess Saraswati",
            description = "Welcomes spring and honors Goddess Saraswati, patron of learning, music, and arts.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (2 to 2), 2026 to (1 to 23), 2027 to (2 to 11))
        ),
        FestivalTemplate(
            key = "losar",
            defaultName = "Losar (Tibetan & Himalayan New Year)",
            localizedNames = mapOf("hi" to "लोसर नववर्ष", "ne" to "लोसार"),
            states = setOf(IndianState.SIKKIM, IndianState.LADAKH, IndianState.ARUNACHAL_PRADESH, IndianState.HIMACHAL_PRADESH),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Buddhist Himalayan New Year",
            description = "Vibrant Buddhist New Year festival marked by monastery Cham dances, prayer flags, and family feasts.",
            gazetted = true,
            religion = HolidayReligion.BUDDHIST,
            datesByYear = mapOf(2025 to (2 to 28), 2026 to (2 to 18), 2027 to (2 to 7))
        ),
        FestivalTemplate(
            key = "chapchar_kut",
            defaultName = "Chapchar Kut",
            localizedNames = mapOf("hi" to "चपचार कुट"),
            states = setOf(IndianState.MIZORAM),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Mizo Spring Festival",
            description = "Grand spring cultural festival of Mizoram featuring Cheraw bamboo dance and traditional feasts.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (3 to 7), 2026 to (3 to 6), 2027 to (3 to 5))
        ),
        FestivalTemplate(
            key = "chhatrapati_shivaji_jayanti",
            defaultName = "Chhatrapati Shivaji Maharaj Jayanti",
            localizedNames = mapOf("mr" to "छत्रपती शिवाजी महाराज जयंती", "hi" to "छत्रपति शिवाजी जयंती"),
            states = setOf(IndianState.MAHARASHTRA, IndianState.GOA),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Maratha Heritage",
            description = "Birth anniversary of Chhatrapati Shivaji Maharaj, founder of the Maratha Empire.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (2 to 19), 2026 to (2 to 19), 2027 to (2 to 19))
        ),
        FestivalTemplate(
            key = "maha_shivaratri",
            defaultName = "Maha Shivaratri / Herath",
            localizedNames = mapOf(
                "hi" to "महाशिवरात्रि", "bn" to "মহাশিবরাত্রি", "te" to "మహా శివరాత్రి",
                "mr" to "महाशिवरात्री", "ta" to "மகா சிவராத்திரி", "ur" to "مہا شیوراتری",
                "gu" to "મહાશિવરાત્રી", "kn" to "ಮಹಾ ಶಿವರಾತ್ರಿ", "or" to "ମହାଶିବରାତ୍ରୀ",
                "ml" to "മഹാശിവരാത്രി", "pa" to "ਮਹਾ ਸ਼ਿਵਰਾਤਰੀ", "as" to "মহাশিৱৰাত্ৰি", "ks" to "ہیرتھ (مہا شوراتری)"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Shaivite Night Vigil (Herath in Kashmir)",
            description = "Sacred night dedicated to Lord Shiva, observed across India and celebrated as Herath in Jammu & Kashmir.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (2 to 26), 2026 to (2 to 15), 2027 to (3 to 6))
        ),
        FestivalTemplate(
            key = "holi",
            defaultName = "Holi / Doljatra",
            localizedNames = mapOf(
                "hi" to "होली", "bn" to "দোলযাত্রা / হোলি", "te" to "హోలీ",
                "mr" to "होळी / धुलीवंदन", "ta" to "ஹோலி", "ur" to "ہولی",
                "gu" to "હોળી / ધુળેટી", "kn" to "ಹೋಳಿ", "or" to "ଦୋଳ ପୂର୍ଣ୍ଣିମା / ହୋଲି",
                "ml" to "ഹോളി", "pa" to "ਹੋਲੀ", "as" to "ফাকুৱা / দৌল উৎসৱ", "ks" to "ہولی"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Festival of Colors & Spring",
            description = "Joyous festival of colors celebrating the arrival of spring and triumph of good over evil.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (3 to 14), 2026 to (3 to 4), 2027 to (3 to 22))
        ),
        FestivalTemplate(
            key = "ugadi_gudi_padwa",
            defaultName = "Ugadi / Gudi Padwa / Navreh",
            localizedNames = mapOf(
                "te" to "ఉగాది", "kn" to "ಯುಗಾದಿ", "mr" to "गुढीपाडवा",
                "hi" to "गुड़ी पड़वा / चैत्र नववर्ष", "ks" to "نورٮ۪ہ (نو سال)", "gu" to "ગુડી પડવો"
            ),
            states = setOf(IndianState.ANDHRA_PRADESH, IndianState.TELANGANA, IndianState.KARNATAKA, IndianState.MAHARASHTRA, IndianState.GOA, IndianState.JAMMU_KASHMIR, IndianState.MANIPUR),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Lunisolar New Year (Chaitra Shukla Pratipada)",
            description = "Traditional New Year celebrated as Ugadi in Deccan states, Gudi Padwa in Maharashtra, Navreh in Kashmir, and Sajibu Cheiraoba in Manipur.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (3 to 30), 2026 to (3 to 19), 2027 to (4 to 7))
        ),
        FestivalTemplate(
            key = "eid_ul_fitr",
            defaultName = "Eid-ul-Fitr",
            localizedNames = mapOf(
                "hi" to "ईद-उल-फ़ितर", "bn" to "ঈদ-উল-ফিতর", "te" to "ఈద్-ఉల్-ఫితర్",
                "mr" to "ईद-उल-फितर", "ta" to "ரம்ஜான் பண்டிகை", "ur" to "عید الفطر",
                "gu" to "ઈદ-ઉલ-ફિત્ર", "kn" to "ಈದ್-ಉಲ್-ಫಿತರ್", "or" to "ଇଦ୍-ଉଲ୍-ଫିତର",
                "ml" to "ഈദുൽ ഫിത്തർ", "pa" to "ਈਦ-ਉਲ-ਫ਼ਿਤਰ", "as" to "ঈদ-উল-ফিতৰ", "ks" to "عیدُ الفطر"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Islamic Festival (End of Ramadan)",
            description = "Festive celebration marking the conclusion of the holy month of Ramadan with prayers and feasts.",
            gazetted = true,
            religion = HolidayReligion.ISLAMIC,
            datesByYear = mapOf(2025 to (3 to 31), 2026 to (3 to 20), 2027 to (3 to 10))
        ),
        FestivalTemplate(
            key = "sarhul",
            defaultName = "Sarhul Festival",
            localizedNames = mapOf("hi" to "सरहुल पर्व"),
            states = setOf(IndianState.JHARKHAND, IndianState.CHHATTISGARH, IndianState.ODISHA),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Tribal Spring Nature Worship",
            description = "Sacred Chotanagpur spring festival honoring Sal blossoms, Mother Earth, and ecological harmony.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (4 to 1), 2026 to (3 to 22), 2027 to (4 to 10))
        ),
        FestivalTemplate(
            key = "utkala_dibasa",
            defaultName = "Utkala Dibasa (Odisha Day)",
            localizedNames = mapOf("or" to "ଉତ୍କଳ ଦିବସ", "hi" to "उत्कल दिवस"),
            states = setOf(IndianState.ODISHA),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Odisha Statehood Day",
            description = "Commemorates the formation of Odisha as an independent linguistic province on 1 April 1936.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (4 to 1), 2026 to (4 to 1), 2027 to (4 to 1))
        ),
        FestivalTemplate(
            key = "good_friday",
            defaultName = "Good Friday",
            localizedNames = mapOf(
                "hi" to "गुड फ्राइडे", "ml" to "ദുഃഖവെള്ളി", "ta" to "புனித வெள்ளி",
                "te" to "గుడ్ ఫ్రైడే", "kn" to "ಗುಡ್ ಫ್ರೈಡೇ", "bn" to "গুড ফ্রাইডে",
                "mr" to "गुड फ्रायडे", "or" to "ଗୁଡ୍ ଫ୍ରାଇଡେ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Christian Holy Week",
            description = "Solemn Christian observance commemorating the crucifixion of Jesus Christ, widely observed across Kerala, Goa, North-East, and pan-India.",
            gazetted = true,
            religion = HolidayReligion.CHRISTIAN,
            datesByYear = mapOf(2025 to (4 to 18), 2026 to (4 to 3), 2027 to (3 to 26))
        ),
        FestivalTemplate(
            key = "ram_navami",
            defaultName = "Ram Navami",
            localizedNames = mapOf(
                "hi" to "राम नवमी", "bn" to "রাম নবমী", "te" to "శ్రీ రామ నవమి",
                "mr" to "राम नवमी", "ta" to "ராம நவமி", "gu" to "રામ નવમી",
                "kn" to "ರಾಮ ನವಮಿ", "or" to "ରାମ ନବମୀ", "ml" to "രാമനവമി", "pa" to "ਰਾਮ ਨੌਮੀ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Vaishnavite Festival",
            description = "Celebrates the birth of Lord Rama on the ninth day of Chaitra Navratri.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (4 to 6), 2026 to (3 to 27), 2027 to (4 to 15))
        ),
        FestivalTemplate(
            key = "mahavir_jayanti",
            defaultName = "Mahavir Jayanti",
            localizedNames = mapOf(
                "hi" to "महावीर जयंती", "gu" to "મહાવીર જયંતી", "mr" to "महावीर जयंती",
                "kn" to "ಮಹಾವೀರ ಜಯಂತಿ", "ta" to "மகாவீர் ஜெயந்தி", "bn" to "মহাবীর জয়ন্তী"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Jain Heritage",
            description = "Birth anniversary of Lord Mahavira, the 24th Tirthankara of Jainism.",
            gazetted = true,
            religion = HolidayReligion.JAIN,
            datesByYear = mapOf(2025 to (4 to 10), 2026 to (3 to 31), 2027 to (4 to 19))
        ),
        FestivalTemplate(
            key = "baisakhi_vishu_puthandu_bihu",
            defaultName = "Baisakhi / Vishu / Puthandu / Bohag Bihu",
            localizedNames = mapOf(
                "pa" to "ਵੈਸਾਖੀ", "ml" to "വിഷു", "ta" to "தமிழ் புத்தாண்டு",
                "as" to "ব'হাগ বিহু (ৰঙালী বিহু)", "bn" to "পহেলা বৈশাখ", "or" to "ପଣା ସଂକ୍ରାନ୍ତି",
                "hi" to "बैसाखी / मेष संक्रांति"
            ),
            states = setOf(
                IndianState.PUNJAB, IndianState.CHANDIGARH, IndianState.KERALA,
                IndianState.TAMIL_NADU, IndianState.PUDUCHERRY, IndianState.ASSAM,
                IndianState.WEST_BENGAL, IndianState.TRIPURA, IndianState.ODISHA, IndianState.HARYANA
            ),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Solar New Year & Spring Harvest",
            description = "Pan-regional Solar New Year celebrated as Baisakhi in Punjab, Vishu in Kerala, Puthandu in Tamil Nadu, Bohag Bihu in Assam, Pana Sankranti in Odisha, and Pohela Boishakh in Bengal.",
            gazetted = true,
            religion = HolidayReligion.SIKH,
            datesByYear = mapOf(2025 to (4 to 14), 2026 to (4 to 14), 2027 to (4 to 14))
        ),
        FestivalTemplate(
            key = "ambedkar_jayanti",
            defaultName = "Dr. B.R. Ambedkar Jayanti",
            localizedNames = mapOf(
                "hi" to "डॉ. आंबेडकर जयंती", "mr" to "डॉ. बाबासाहेब आंबेडकर जयंती",
                "ta" to "அம்பேத்கர் பிறந்தநாள்", "te" to "అంబేద్కర్ జయంతి", "bn" to "আম্বেদকর জয়ন্তী"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.NATIONAL,
            tradition = "Constitutional Architect Commemoration",
            description = "Honors the birth anniversary of Dr. Bhimrao Ramji Ambedkar, chief architect of the Indian Constitution.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (4 to 14), 2026 to (4 to 14), 2027 to (4 to 14))
        ),
        FestivalTemplate(
            key = "maharashtra_gujarat_day",
            defaultName = "Maharashtra Day & Gujarat Day",
            localizedNames = mapOf(
                "mr" to "महाराष्ट्र दिन", "gu" to "ગુજરાત સ્થાપના દિન", "hi" to "महाराष्ट्र और गुजरात दिवस"
            ),
            states = setOf(IndianState.MAHARASHTRA, IndianState.GUJARAT),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Statehood Foundation Day",
            description = "Marks the linguistic formation of Maharashtra and Gujarat states on 1 May 1960.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (5 to 1), 2026 to (5 to 1), 2027 to (5 to 1))
        ),
        FestivalTemplate(
            key = "buddha_purnima",
            defaultName = "Buddha Purnima (Vesak)",
            localizedNames = mapOf(
                "hi" to "बुद्ध पूर्णिमा", "bn" to "বুদ্ধ পূর্ণিমা", "mr" to "बुद्ध पौर्णिमा",
                "te" to "బుద్ధ పూర్ణిమ", "ta" to "புத்த பூர்ணிமா", "kn" to "ಬುದ್ಧ ಪೂರ್ಣಿಮಾ",
                "or" to "ବୁଦ୍ଧ ପୂର୍ଣ୍ଣିମା", "as" to "বুদ্ধ পূৰ্ণিমা"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Buddhist Heritage",
            description = "Commemorates the birth, enlightenment, and Mahaparinirvana of Gautama Buddha.",
            gazetted = true,
            religion = HolidayReligion.BUDDHIST,
            datesByYear = mapOf(2025 to (5 to 12), 2026 to (5 to 1), 2027 to (5 to 20))
        ),
        FestivalTemplate(
            key = "eid_ul_adha",
            defaultName = "Eid-ul-Adha (Bakrid)",
            localizedNames = mapOf(
                "hi" to "ईद-उल-अज़हा (बकरीद)", "ur" to "عید الاضحیٰ", "ks" to "عیدُ الاضحیٰ",
                "bn" to "ঈদ-উল-আযহা", "ta" to "பக்ரீத்", "ml" to "ബക്രീദ്",
                "te" to "బక్రీద్", "kn" to "ಬಕ್ರೀದ್", "gu" to "બકરી ઈદ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Islamic Festival of Sacrifice",
            description = "Major Islamic holiday honoring devotion, charity, and community sharing.",
            gazetted = true,
            religion = HolidayReligion.ISLAMIC,
            datesByYear = mapOf(2025 to (6 to 7), 2026 to (5 to 27), 2027 to (5 to 17))
        ),
        FestivalTemplate(
            key = "raja_parba",
            defaultName = "Raja Parba",
            localizedNames = mapOf("or" to "ରଜ ପର୍ବ", "hi" to "रज पर्व"),
            states = setOf(IndianState.ODISHA),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Odisha Monsoon & Womanhood Festival",
            description = "Three-day Odia festival celebrating Earth's fertility, monsoon arrival, swings, and traditional Pitha sweets.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (6 to 15), 2026 to (6 to 15), 2027 to (6 to 15))
        ),
        FestivalTemplate(
            key = "muharram",
            defaultName = "Muharram (Ashura)",
            localizedNames = mapOf(
                "hi" to "मुहर्रम", "ur" to "محرم الحرام", "ks" to "محرم",
                "bn" to "মহরম", "te" to "మొహర్రం", "ta" to "மொஹரம்"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Islamic Hijri Remembrance",
            description = "Day of Ashura observed across India with solemn remembrance, Tazias, and community service.",
            gazetted = true,
            religion = HolidayReligion.ISLAMIC,
            datesByYear = mapOf(2025 to (7 to 6), 2026 to (6 to 26), 2027 to (6 to 15))
        ),
        FestivalTemplate(
            key = "hemis_festival",
            defaultName = "Hemis Tsechu Festival",
            localizedNames = mapOf("hi" to "हेमिस महोत्सव"),
            states = setOf(IndianState.LADAKH),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Ladakh Buddhist Monastery Festival",
            description = "Two-day Ladakh Buddhist festival at Hemis Monastery honoring Guru Padmasambhava with sacred mask dances.",
            gazetted = true,
            religion = HolidayReligion.BUDDHIST,
            datesByYear = mapOf(2025 to (7 to 5), 2026 to (6 to 24), 2027 to (7 to 13))
        ),
        FestivalTemplate(
            key = "bonalu",
            defaultName = "Bonalu Festival",
            localizedNames = mapOf("te" to "బోనాలు", "hi" to "बोनालु"),
            states = setOf(IndianState.TELANGANA),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Telangana State Festival (Mahakali)",
            description = "Telangana's vibrant state festival offering sacred Bonam pots to Goddess Mahakali in Hyderabad & Secunderabad.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (7 to 20), 2026 to (7 to 19), 2027 to (7 to 18))
        ),
        FestivalTemplate(
            key = "rath_yatra",
            defaultName = "Jagannath Rath Yatra",
            localizedNames = mapOf(
                "or" to "ରଥ ଯାତ୍ରା", "hi" to "जगन्नाथ रथ यात्रा", "bn" to "রথযাত্রা",
                "gu" to "રથયાત્રા", "as" to "ৰথযাত্ৰা"
            ),
            states = setOf(IndianState.ODISHA, IndianState.WEST_BENGAL, IndianState.GUJARAT, IndianState.JHARKHAND, IndianState.MANIPUR),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Puri Chariot Procession",
            description = "Grand chariot festival of Lord Jagannath, Balabhadra, and Subhadra originating in Puri, Odisha.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (6 to 27), 2026 to (7 to 16), 2027 to (7 to 5))
        ),
        FestivalTemplate(
            key = "independence_day",
            defaultName = "Independence Day",
            localizedNames = mapOf(
                "hi" to "स्वतंत्रता दिवस", "bn" to "স্বাধীনতা দিবস", "te" to "స్వాతంత్ర్య దినోత్సవం",
                "mr" to "स्वातंत्र्य दिन", "ta" to "சுதந்திர தினம்", "ur" to "یوم آزادی",
                "gu" to "સ્વાતંત્ર્ય દિન", "kn" to "ಸ್ವಾತಂತ್ರ್ಯ ದಿನಾಚರಣೆ", "or" to "ସ୍ୱାଧୀନତା ଦିବସ",
                "ml" to "സ്വാതന്ത്ര്യ ദിനം", "pa" to "ਆਜ਼ਾਦੀ ਦਿਵਸ", "as" to "স্বাধীনতা দিৱস", "ks" to "یومِ آزادی"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.NATIONAL,
            tradition = "National Independence Holiday",
            description = "Celebrates India's independence on 15 August 1947 with flag-hoisting ceremonies nationwide.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (8 to 15), 2026 to (8 to 15), 2027 to (8 to 15))
        ),
        FestivalTemplate(
            key = "raksha_bandhan",
            defaultName = "Raksha Bandhan",
            localizedNames = mapOf(
                "hi" to "रक्षा बंधन", "mr" to "रक्षाबंधन", "gu" to "રક્ષાબંધન",
                "bn" to "রাখী পূর্ণিমা", "or" to "ଗହ୍ମା ପୂର୍ଣ୍ଣିମା / ରାକ୍ଷୀ", "pa" to "ਰੱਖੜੀ",
                "te" to "రాఖీ పౌర్ణమి", "kn" to "ರಕ್ಷಾ ಬಂಧನ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Shravana Purnima Sibling Bond",
            description = "Celebrates the cherished bond of protection and affection between siblings.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (8 to 9), 2026 to (8 to 28), 2027 to (8 to 17))
        ),
        FestivalTemplate(
            key = "janmashtami",
            defaultName = "Krishna Janmashtami",
            localizedNames = mapOf(
                "hi" to "कृष्ण जन्माष्टमी", "bn" to "জন্মাষ্টমী", "te" to "కృష్ణాష్టమి",
                "mr" to "गोकुळाष्टमी", "ta" to "கிருஷ்ண ஜெயந்தி", "gu" to "જન્માષ્ટમી",
                "kn" to "ಕೃಷ್ಣ ಜನ್ಮಾಷ್ಟಮಿ", "or" to "ଜନ୍ମାଷ୍ଟମୀ", "ml" to "അഷ്ടമിരോഹിണി",
                "pa" to "ਜਨਮ ਅਸ਼ਟਮੀ", "as" to "জন্মাষ্টমী", "ks" to "زرمہ ستم"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Birth of Lord Krishna",
            description = "Midnight celebration of Lord Krishna's birth with devotional songs, Dahi Handi, and Raslila.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (8 to 16), 2026 to (9 to 4), 2027 to (8 to 25))
        ),
        FestivalTemplate(
            key = "onam",
            defaultName = "Thiruvonam (Onam)",
            localizedNames = mapOf("ml" to "തിരുവോണം (ഓണം)", "ta" to "ஓணம்", "hi" to "ओणम", "kn" to "ಓಣಂ"),
            states = setOf(IndianState.KERALA, IndianState.LAKSHADWEEP, IndianState.TAMIL_NADU),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Kerala State Harvest Festival",
            description = "Kerala's grand harvest celebration featuring Pookkalam floral carpets, Vallam Kali boat races, and Onam Sadya feast.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (9 to 5), 2026 to (8 to 26), 2027 to (9 to 12))
        ),
        FestivalTemplate(
            key = "eid_e_milad",
            defaultName = "Eid-e-Milad-un-Nabi",
            localizedNames = mapOf(
                "hi" to "ईद-ए-मिलाद", "ur" to "عید میلاد النبی", "ks" to "عیدِ میلادُ النبی",
                "bn" to "ঈদে মিলাদুন্নবী", "ml" to "നബിദിനം", "ta" to "மிலாடி நபி"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Islamic Birth Anniversary of Prophet Muhammad",
            description = "Observed across Indian states with Milad gatherings, prayers, and charity.",
            gazetted = true,
            religion = HolidayReligion.ISLAMIC,
            datesByYear = mapOf(2025 to (9 to 5), 2026 to (8 to 25), 2027 to (8 to 14))
        ),
        FestivalTemplate(
            key = "ganesh_chaturthi",
            defaultName = "Ganesh Chaturthi",
            localizedNames = mapOf(
                "mr" to "गणेश चतुर्थी", "hi" to "गणेश चतुर्थी", "te" to "వినాయక చవితి",
                "kn" to "ಗಣೇಶ ಚತುರ್ಥಿ", "ta" to "விநாயகர் சதுர்த்தி", "gu" to "ગણેશ ચતુર્થી",
                "or" to "ଗଣେଶ ପୂଜା", "ml" to "വിനായക ചതുർത്ഥി"
            ),
            states = setOf(
                IndianState.MAHARASHTRA, IndianState.GOA, IndianState.KARNATAKA,
                IndianState.ANDHRA_PRADESH, IndianState.TELANGANA, IndianState.TAMIL_NADU,
                IndianState.GUJARAT, IndianState.ODISHA, IndianState.MADHYA_PRADESH
            ),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Vinayaka Chaturthi",
            description = "Ten-day festival honoring Lord Ganesha, remover of obstacles, with clay idols, Modak sweets, and community processions.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (8 to 27), 2026 to (9 to 14), 2027 to (9 to 4))
        ),
        FestivalTemplate(
            key = "nuakhai",
            defaultName = "Nuakhai",
            localizedNames = mapOf("or" to "ନୂଆଖାଇ", "hi" to "नुआखाई"),
            states = setOf(IndianState.ODISHA, IndianState.CHHATTISGARH),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Western Odisha Harvest Thanksgiving",
            description = "Agricultural festival welcoming the new rice harvest of the season with family gatherings.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (8 to 28), 2026 to (9 to 15), 2027 to (9 to 5))
        ),
        FestivalTemplate(
            key = "gandhi_jayanti",
            defaultName = "Gandhi Jayanti",
            localizedNames = mapOf(
                "hi" to "गांधी जयंती", "bn" to "গান্ধী জয়ন্তী", "te" to "గాంధీ జయంతి",
                "mr" to "गांधी जयंती", "ta" to "காந்தி ஜெயந்தி", "ur" to "گاندھی جینتی",
                "gu" to "ગાંધી જયંતી", "kn" to "ಗಾಂಧಿ ಜಯಂತಿ", "or" to "ଗାନ୍ଧୀ ଜୟନ୍ତୀ",
                "ml" to "ഗാന്ധി ജയന്തി", "pa" to "ਗਾਂਧੀ ਜਯੰਤੀ", "as" to "গান্ধী জয়ন্তী", "ks" to "گاندھی جینتی"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.NATIONAL,
            tradition = "National Holiday (Mahatma Gandhi)",
            description = "Birth anniversary of Mahatma Gandhi, observed across India and internationally as the Day of Non-Violence.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (10 to 2), 2026 to (10 to 2), 2027 to (10 to 2))
        ),
        FestivalTemplate(
            key = "bathukamma",
            defaultName = "Bathukamma",
            localizedNames = mapOf("te" to "బతుకమ్మ", "hi" to "बतुकम्मा"),
            states = setOf(IndianState.TELANGANA),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Telangana Floral State Festival",
            description = "Nine-day Telangana floral festival honoring Goddess Gauri with concentric stacks of seasonal blooms.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (9 to 29), 2026 to (10 to 18), 2027 to (10 to 7))
        ),
        FestivalTemplate(
            key = "durga_puja_ashtami",
            defaultName = "Maha Ashtami / Durga Puja",
            localizedNames = mapOf(
                "bn" to "মহাষ্টমী / দুর্গাপূজা", "as" to "দুৰ্গা পূজা (মহাষ্টমী)",
                "or" to "ଦୁର୍ଗା ପୂଜା (ମହାଷ୍ଟମୀ)", "hi" to "दुर्गा अष्टमी", "te" to "దుర్గాష్టమి"
            ),
            states = setOf(IndianState.WEST_BENGAL, IndianState.ASSAM, IndianState.TRIPURA, IndianState.ODISHA, IndianState.BIHAR, IndianState.JHARKHAND, IndianState.SIKKIM),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Sharadiya Durga Puja",
            description = "Climax of Eastern India's grand Durga Puja celebrations with Pushpanjali, Dhunuchi dance, and artistic pandals.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (9 to 30), 2026 to (10 to 19), 2027 to (10 to 8))
        ),
        FestivalTemplate(
            key = "dussehra",
            defaultName = "Dussehra (Vijayadashami)",
            localizedNames = mapOf(
                "hi" to "दशहरा / विजयादशमी", "bn" to "বিজয়া দশমী", "te" to "దసరా",
                "mr" to "दसरा", "ta" to "விஜயதசமி", "ur" to "دسہرہ",
                "gu" to "દશેરા", "kn" to "ದಸರಾ / ವಿಜಯದಶಮಿ", "or" to "ଦଶହରା",
                "ml" to "വിജയദശമി", "pa" to "ਦੁਸਹਿਰਾ", "as" to "বিজয়া দশমী", "ks" to "دسہرہ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Triumph of Dharma (Mysuru Dasara & Ramlila)",
            description = "Celebrates Lord Rama's victory over Ravana and Goddess Durga's triumph over Mahishasura.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (10 to 2), 2026 to (10 to 20), 2027 to (10 to 10))
        ),
        FestivalTemplate(
            key = "karwa_chauth",
            defaultName = "Karwa Chauth",
            localizedNames = mapOf("hi" to "करवा चौथ", "pa" to "ਕਰਵਾ ਚੌਥ"),
            states = setOf(IndianState.DELHI, IndianState.PUNJAB, IndianState.HARYANA, IndianState.UTTAR_PRADESH, IndianState.RAJASTHAN, IndianState.HIMACHAL_PRADESH, IndianState.UTTARAKHAND, IndianState.MADHYA_PRADESH),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Kartik Krishna Chaturthi Fast",
            description = "Traditional sunrise-to-moonrise fast observed in North and Northwest India with Arghya offered to the rising moon.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (10 to 10), 2026 to (10 to 29), 2027 to (10 to 18))
        ),
        FestivalTemplate(
            key = "karnataka_rajyotsava",
            defaultName = "Karnataka Rajyotsava & Kerala Piravi",
            localizedNames = mapOf(
                "kn" to "ಕರ್ನಾಟಕ ರಾಜ್ಯೋತ್ಸವ", "ml" to "കേരളപ്പിറവി",
                "te" to "ఆంధ్రప్రదేశ్ అవతరణ దినోత్సవం", "hi" to "राज्य स्थापना दिवस"
            ),
            states = setOf(IndianState.KARNATAKA, IndianState.KERALA, IndianState.ANDHRA_PRADESH, IndianState.MADHYA_PRADESH, IndianState.CHHATTISGARH, IndianState.HARYANA, IndianState.PUNJAB),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "State Formation Day (1956)",
            description = "Celebrates the linguistic reorganization and formation of Karnataka, Kerala, Madhya Pradesh, and sibling states.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 1), 2026 to (11 to 1), 2027 to (11 to 1))
        ),
        FestivalTemplate(
            key = "diwali",
            defaultName = "Diwali (Deepavali)",
            localizedNames = mapOf(
                "hi" to "दीपावली (दिवाली)", "bn" to "দীপাবলি / কালীপূজা", "te" to "దీపావళి",
                "mr" to "दिवाळी", "ta" to "தீபாவளி", "ur" to "دیوالی",
                "gu" to "દિવાળી", "kn" to "ದೀಪಾವಳಿ", "or" to "ଦୀପାବଳି",
                "ml" to "ദീപാവലി", "pa" to "ਦੀਵਾਲੀ / ਬੰਦੀ ਛੋੜ ਦਿਵਸ", "as" to "দীপাৱলী", "ks" to "دیوالی"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Festival of Lights (Kartik Amavasya)",
            description = "India's grandest festival of lights symbolizing illumination over darkness, Lakshmi Puja, Kali Puja, and Bandi Chhor Divas.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (10 to 20), 2026 to (11 to 8), 2027 to (10 to 29))
        ),
        FestivalTemplate(
            key = "wangala_festival",
            defaultName = "Wangala (100 Drums Harvest Festival)",
            localizedNames = mapOf("hi" to "वांगला महोत्सव"),
            states = setOf(IndianState.MEGHALAYA),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Garo Harvest Thanksgiving",
            description = "Meghalaya's celebrated post-harvest thanksgiving festival of the Garo community featuring 100 traditional drums.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 7), 2026 to (11 to 6), 2027 to (11 to 5))
        ),
        FestivalTemplate(
            key = "chhath_puja",
            defaultName = "Chhath Puja",
            localizedNames = mapOf("hi" to "छठ पूजा", "bn" to "ছট পূজা", "ur" to "چھٹھ پوجا"),
            states = setOf(IndianState.BIHAR, IndianState.JHARKHAND, IndianState.UTTAR_PRADESH, IndianState.DELHI, IndianState.WEST_BENGAL),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Ancient Solar Thanksgiving (Surya Shashthi)",
            description = "Four-day Vedic devotion to Surya Dev and Chhathi Maiya offering Arghya at riverbanks at sunset and sunrise.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (10 to 27), 2026 to (11 to 15), 2027 to (11 to 5))
        ),
        FestivalTemplate(
            key = "guru_nanak_jayanti",
            defaultName = "Guru Nanak Jayanti (Gurpurab)",
            localizedNames = mapOf(
                "pa" to "ਗੁਰੂ ਨਾਨਕ ਜਯੰਤੀ", "hi" to "गुरु नानक जयंती", "ur" to "گرو نانک جینتی",
                "bn" to "গুরু নানক জয়ন্তী", "mr" to "गुरु नानक जयंती", "gu" to "ગુરુ નાનક જયંતી"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Sikh Heritage (Kartik Purnima)",
            description = "Birth anniversary of Guru Nanak Dev Ji, founder of Sikhism, observed with Akhand Path and community Langar.",
            gazetted = true,
            religion = HolidayReligion.SIKH,
            datesByYear = mapOf(2025 to (11 to 5), 2026 to (11 to 24), 2027 to (11 to 14))
        ),
        FestivalTemplate(
            key = "hornbill_festival",
            defaultName = "Hornbill Festival & Nagaland Statehood Day",
            localizedNames = mapOf("hi" to "हॉर्नबिल महोत्सव", "as" to "হৰ্ণবিল উৎসৱ"),
            states = setOf(IndianState.NAGALAND),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Festival of Festivals (Naga Heritage)",
            description = "Vibrant showcase of Naga tribal music, dance, crafts, and cuisine beginning on Nagaland Statehood Day.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (12 to 1), 2026 to (12 to 1), 2027 to (12 to 1))
        ),
        FestivalTemplate(
            key = "goa_liberation_day",
            defaultName = "Goa Liberation Day",
            localizedNames = mapOf("mr" to "गोवा मुक्ती दिन", "hi" to "गोवा मुक्ति दिवस"),
            states = setOf(IndianState.GOA),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Goa State Commemoration",
            description = "Commemorates the liberation of Goa on 19 December 1961.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (12 to 19), 2026 to (12 to 19), 2027 to (12 to 19))
        ),
        FestivalTemplate(
            key = "christmas",
            defaultName = "Christmas",
            localizedNames = mapOf(
                "hi" to "क्रिसमस", "bn" to "বড়দিন", "te" to "క్రిస్మస్",
                "mr" to "नाताळ", "ta" to "கிறிஸ்துமஸ்", "ur" to "کرسمس",
                "gu" to "નાતાલ", "kn" to "ಕ್ರಿಸ್‌ಮಸ್", "or" to "ବଡ଼ଦିନ",
                "ml" to "ക്രിസ്മസ്", "pa" to "ਕ੍ਰਿਸਮਸ", "as" to "বৰদিন", "ks" to "کرسمس"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Christian Festival",
            description = "Celebrated across India with midnight masses, carols, stars, and festive plum cakes.",
            gazetted = true,
            religion = HolidayReligion.CHRISTIAN,
            datesByYear = mapOf(2025 to (12 to 25), 2026 to (12 to 25), 2027 to (12 to 25))
        )
    )

    val allHolidays: List<HolidayRecord> by lazy {
        val primary = templates.flatMap { tpl ->
            tpl.datesByYear.map { (yr, md) ->
                HolidayRecord(
                    id = "${tpl.key}_$yr",
                    year = yr,
                    month = md.first,
                    day = md.second,
                    defaultName = tpl.defaultName,
                    localizedNames = tpl.localizedNames,
                    states = tpl.states,
                    significance = tpl.significance,
                    tradition = tpl.tradition,
                    description = tpl.description,
                    gazetted = tpl.gazetted,
                    religion = tpl.religion,
                    isLiveFetched = false
                )
            }
        }
        val extended = RegionalHolidayCatalog.extendedTemplates.flatMap { tpl ->
            tpl.datesByYear.map { (yr, md) ->
                HolidayRecord(
                    id = "${tpl.key}_$yr",
                    year = yr,
                    month = md.first,
                    day = md.second,
                    defaultName = tpl.defaultName,
                    localizedNames = tpl.localizedNames,
                    states = tpl.states,
                    significance = tpl.significance,
                    tradition = tpl.tradition,
                    description = tpl.description,
                    gazetted = tpl.gazetted,
                    religion = tpl.religion,
                    isLiveFetched = false
                )
            }
        }
        (primary + extended + ExtendedRegionalHolidays2028Catalog.records)
            .distinctBy { it.id }
            .sortedWith(compareBy({ it.year }, { it.month }, { it.day }, { it.defaultName }))
    }

    fun forStateAndYear(state: IndianState, year: Int): List<HolidayRecord> =
        allHolidays.filter { it.year == year && it.isApplicableTo(state) }

    /**
     * Returns state-specific (non-pan-India) holidays for a given [IndianState] and [year].
     */
    fun stateSpecificHolidays(state: IndianState, year: Int): List<HolidayRecord> =
        allHolidays.filter { it.year == year && !it.isPanIndia() && it.states.contains(state) }

    /**
     * Returns all holidays matching a specific [HolidayReligion] for a [year].
     */
    fun holidaysByReligion(religion: HolidayReligion, year: Int): List<HolidayRecord> =
        allHolidays.filter { it.year == year && it.religion == religion }

    /**
     * Merges curated holidays with state-specific live-fetched holidays for the target year/state,
     * preserving curated multi-language metadata while appending unique state/religious holidays.
     */
    fun mergeCuratedAndFetchedHolidays(
        curated: List<HolidayRecord>,
        fetched: List<HolidayRecord>,
        state: IndianState,
        year: Int
    ): List<HolidayRecord> {
        val base = curated.filter { it.year == year && it.isApplicableTo(state) }
        if (fetched.isEmpty()) return base

        val seenKeys = base.mapTo(mutableSetOf()) { rec ->
            "${rec.dateIso()}_${rec.defaultName.lowercase().replace(Regex("[^a-z0-9]"), "").take(12)}"
        }
        val extra = fetched.filter { rec ->
            rec.year == year && rec.isApplicableTo(state)
        }.filter { rec ->
            val fp = "${rec.dateIso()}_${rec.defaultName.lowercase().replace(Regex("[^a-z0-9]"), "").take(12)}"
            seenKeys.add(fp)
        }
        return (base + extra).sortedWith(compareBy({ it.year }, { it.month }, { it.day }, { it.defaultName }))
    }

    fun holidaysForDate(
        year: Int,
        month: Int,
        day: Int,
        state: IndianState
    ): List<HolidayRecord> = allHolidays.filter {
        it.year == year && it.month == month && it.day == day && it.isApplicableTo(state)
    }

    fun holidaysForMonth(
        year: Int,
        month: Int,
        state: IndianState
    ): List<HolidayRecord> = allHolidays.filter {
        it.year == year && it.month == month && it.isApplicableTo(state)
    }

    fun filterHolidays(
        year: Int,
        state: IndianState,
        significance: CulturalSignificance?,
        query: String,
        languageCode: String
    ): List<HolidayRecord> {
        val q = query.trim().lowercase()
        return allHolidays.filter { h ->
            h.year == year &&
                h.isApplicableTo(state) &&
                (significance == null || h.significance == significance) &&
                (q.isEmpty() ||
                    h.defaultName.lowercase().contains(q) ||
                    h.localizedTitle(languageCode).lowercase().contains(q) ||
                    h.tradition.lowercase().contains(q) ||
                    h.description.lowercase().contains(q) ||
                    h.states.any { it.displayName.lowercase().contains(q) })
        }
    }

    data class UpcomingHoliday(
        val holiday: HolidayRecord,
        val daysUntil: Int
    )

    fun upcomingHolidaysWithinDays(
        fromCalendar: java.util.Calendar,
        withinDays: Int,
        state: IndianState,
        regionalOnly: Boolean = false,
        enabledReligions: Set<HolidayReligion> = HolidayReligion.entries.toSet(),
        enabledSignificances: Set<CulturalSignificance> = CulturalSignificance.entries.toSet(),
        mutedHolidayKeys: Set<String> = emptySet()
    ): List<UpcomingHoliday> {
        if (enabledReligions.isEmpty() || enabledSignificances.isEmpty()) return emptyList()
        val safeDays = withinDays.coerceIn(0, 365)
        val cursor = (fromCalendar.clone() as java.util.Calendar).apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val offsetByDateKey = HashMap<Int, Int>(safeDays + 1)
        var minYear = Int.MAX_VALUE
        var maxYear = Int.MIN_VALUE
        for (offset in 0..safeDays) {
            val y = cursor.get(java.util.Calendar.YEAR)
            val m = cursor.get(java.util.Calendar.MONTH) + 1
            val d = cursor.get(java.util.Calendar.DAY_OF_MONTH)
            if (y < minYear) minYear = y
            if (y > maxYear) maxYear = y
            offsetByDateKey[y * 10000 + m * 100 + d] = offset
            cursor.add(java.util.Calendar.DAY_OF_MONTH, 1)
        }
        val results = mutableListOf<UpcomingHoliday>()
        for (holiday in allHolidays) {
            if (holiday.year !in minYear..maxYear) continue
            if (holiday.religion !in enabledReligions) continue
            if (holiday.significance !in enabledSignificances) continue
            if (holiday.canonicalPreferenceKey() in mutedHolidayKeys) continue
            if (!holiday.isApplicableTo(state)) continue
            if (regionalOnly && state != IndianState.ALL_INDIA && holiday.isPanIndia()) continue
            val offset = offsetByDateKey[holiday.year * 10000 + holiday.month * 100 + holiday.day]
                ?: continue
            results.add(UpcomingHoliday(holiday = holiday, daysUntil = offset))
        }
        results.sortWith(compareBy({ it.daysUntil }, { it.holiday.defaultName }))
        return results
    }

    fun nextUpcomingHoliday(
        fromCalendar: java.util.Calendar,
        state: IndianState,
        regionalOnly: Boolean = false,
        enabledReligions: Set<HolidayReligion> = HolidayReligion.entries.toSet(),
        enabledSignificances: Set<CulturalSignificance> = CulturalSignificance.entries.toSet(),
        mutedHolidayKeys: Set<String> = emptySet()
    ): UpcomingHoliday? = upcomingHolidaysWithinDays(
        fromCalendar = fromCalendar,
        withinDays = 365,
        state = state,
        regionalOnly = regionalOnly,
        enabledReligions = enabledReligions,
        enabledSignificances = enabledSignificances,
        mutedHolidayKeys = mutedHolidayKeys
    ).firstOrNull()
}
