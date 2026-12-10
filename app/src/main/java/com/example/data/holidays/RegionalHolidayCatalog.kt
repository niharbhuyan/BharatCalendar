package com.example.data.holidays

/**
 * Extended multi-year (2025–2027) Indian regional, statehood, harvest, and multi-faith
 * holiday catalog merged into [HolidayDatabase.allHolidays]. Ensures every single one of
 * India's 28 States and 8 Union Territories has dedicated regional observances, alongside
 * comprehensive coverage across Hindu, Islamic, Sikh, Christian, Buddhist, Jain,
 * Parsi/Zoroastrian, and Civic traditions.
 */
internal object RegionalHolidayCatalog {

    internal data class ExtendedFestivalTemplate(
        val key: String,
        val defaultName: String,
        val localizedNames: Map<String, String>,
        val states: Set<IndianState>,
        val significance: CulturalSignificance,
        val tradition: String,
        val description: String,
        val gazetted: Boolean,
        val religion: HolidayReligion,
        val datesByYear: Map<Int, Pair<Int, Int>>
    )

    internal val extendedTemplates: List<ExtendedFestivalTemplate> = listOf(
        // --- Christian, National & Regional January–March ---
        ExtendedFestivalTemplate(
            key = "epiphany",
            defaultName = "Epiphany (Three Kings Feast)",
            localizedNames = mapOf(
                "hi" to "एपिफेनी पर्व", "ml" to "ദനഹാ തിരുനാൾ", "ta" to "திருக்காட்சித் திருநாள்",
                "mr" to "थ्री किंग्ज सण (एपिफेनी)"
            ),
            states = setOf(IndianState.GOA, IndianState.KERALA, IndianState.TAMIL_NADU, IndianState.MIZORAM, IndianState.MEGHALAYA, IndianState.NAGALAND),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Christian Feast of Epiphany",
            description = "Celebrated in Goa as the Feast of Three Kings and in Kerala as Denaha (Pindikuthi Perunnal).",
            gazetted = false,
            religion = HolidayReligion.CHRISTIAN,
            datesByYear = mapOf(2025 to (1 to 6), 2026 to (1 to 6), 2027 to (1 to 6))
        ),
        ExtendedFestivalTemplate(
            key = "thiruvalluvar_day",
            defaultName = "Thiruvalluvar Day & Mattu Pongal",
            localizedNames = mapOf("ta" to "திருவள்ளுவர் தினம்", "hi" to "तिरुवल्लुवर दिवस"),
            states = setOf(IndianState.TAMIL_NADU, IndianState.PUDUCHERRY),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Tamil Classical Heritage",
            description = "Honors the Tamil poet-philosopher Thiruvalluvar, author of the Tirukkural, during Pongal festivities.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (1 to 15), 2026 to (1 to 16), 2027 to (1 to 16))
        ),
        ExtendedFestivalTemplate(
            key = "meghalaya_tripura_manipur_day",
            defaultName = "Meghalaya, Tripura & Manipur Statehood Day",
            localizedNames = mapOf(
                "bn" to "ত্রিপুরা রাজ্য দিবস", "hi" to "मेघालय, त्रिपुरा व मणिपुर राज्य दिवस", "as" to "মেঘালয়, ত্ৰিপুৰা ও মণিপুৰ ৰাজ্য দিৱস"
            ),
            states = setOf(IndianState.MEGHALAYA, IndianState.TRIPURA, IndianState.MANIPUR),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "North-East Statehood Day (1972)",
            description = "Commemorates full statehood granted to Meghalaya, Tripura, and Manipur on 21 January 1972.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (1 to 21), 2026 to (1 to 21), 2027 to (1 to 21))
        ),
        ExtendedFestivalTemplate(
            key = "parakram_diwas",
            defaultName = "Parakram Diwas (Netaji Subhas Chandra Bose Jayanti)",
            localizedNames = mapOf(
                "bn" to "নেতাজি জয়ন্তী (পরাক্রম দিবস)", "or" to "ନେତାଜୀ ଜୟନ୍ତୀ", "hi" to "पराक्रम दिवस (नेताजी जयंती)",
                "as" to "পৰাক্ৰম দিৱস (নেতাজী জয়ন্তী)"
            ),
            states = setOf(IndianState.WEST_BENGAL, IndianState.ODISHA, IndianState.TRIPURA, IndianState.ASSAM, IndianState.ANDAMAN_NICOBAR),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Freedom Movement Heritage",
            description = "Birth anniversary of Netaji Subhas Chandra Bose, widely observed in West Bengal, Odisha, Tripura, and Andaman & Nicobar Islands.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (1 to 23), 2026 to (1 to 23), 2027 to (1 to 23))
        ),
        ExtendedFestivalTemplate(
            key = "uttar_pradesh_diwas",
            defaultName = "Uttar Pradesh Diwas",
            localizedNames = mapOf("hi" to "उत्तर प्रदेश दिवस", "ur" to "اتر پردیش دیوس"),
            states = setOf(IndianState.UTTAR_PRADESH),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "UP State Foundation Day",
            description = "Celebrates the renaming and foundation of Uttar Pradesh on 24 January 1950 with cultural fairs across the state.",
            gazetted = false,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (1 to 24), 2026 to (1 to 24), 2027 to (1 to 24))
        ),
        ExtendedFestivalTemplate(
            key = "shab_e_miraj",
            defaultName = "Shab-e-Miraj",
            localizedNames = mapOf("ur" to "شبِ معراج", "ks" to "شبِ معراج", "hi" to "शब-ए-मेराज"),
            states = setOf(IndianState.JAMMU_KASHMIR, IndianState.TELANGANA, IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Islamic Night of Ascension",
            description = "Night prayers and devotional gatherings commemorating Isra and Mi'raj, especially observed in Jammu & Kashmir and Telangana.",
            gazetted = false,
            religion = HolidayReligion.ISLAMIC,
            datesByYear = mapOf(2025 to (1 to 27), 2026 to (1 to 16), 2027 to (1 to 5))
        ),
        ExtendedFestivalTemplate(
            key = "shab_e_barat",
            defaultName = "Shab-e-Barat",
            localizedNames = mapOf(
                "ur" to "شبِ برات", "hi" to "शब-ए-बरात", "bn" to "শবে বরাত", "ks" to "شبِ برات"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Islamic Night of Forgiveness (15 Shaban)",
            description = "Observed with night-long prayers, charity, and remembrance of ancestors across India.",
            gazetted = false,
            religion = HolidayReligion.ISLAMIC,
            datesByYear = mapOf(2025 to (2 to 14), 2026 to (2 to 3), 2027 to (1 to 23))
        ),
        ExtendedFestivalTemplate(
            key = "arunachal_mizoram_statehood",
            defaultName = "Arunachal Pradesh & Mizoram Statehood Day",
            localizedNames = mapOf("hi" to "अरुणाचल प्रदेश व मिज़ोरम राज्य दिवस", "as" to "অৰুণাচল প্ৰদেশ ও মিজোৰাম ৰাজ্য দিৱস"),
            states = setOf(IndianState.ARUNACHAL_PRADESH, IndianState.MIZORAM),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Statehood Foundation Day (1987)",
            description = "Commemorates the attainment of full statehood by Arunachal Pradesh and Mizoram on 20 February 1987.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (2 to 20), 2026 to (2 to 20), 2027 to (2 to 20))
        ),
        ExtendedFestivalTemplate(
            key = "chandigarh_rose_festival",
            defaultName = "Chandigarh Rose Festival",
            localizedNames = mapOf("pa" to "ਚੰਡੀਗੜ੍ਹ ਗੁਲਾਬ ਮੇਲਾ", "hi" to "चंडीगढ़ रोज़ फेस्टिवल"),
            states = setOf(IndianState.CHANDIGARH),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Zakir Hussain Rose Garden Spring Utsav",
            description = "Chandigarh's flagship floral and cultural festival celebrating hundreds of rose varieties, folk music, and crafts.",
            gazetted = false,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (2 to 21), 2026 to (2 to 20), 2027 to (2 to 19))
        ),
        ExtendedFestivalTemplate(
            key = "nyokum_yullo",
            defaultName = "Nyokum Yullo Festival",
            localizedNames = mapOf("hi" to "न्योकुम युलो महोत्सव", "as" to "ন্যোকুম য়ুলো উৎসৱ"),
            states = setOf(IndianState.ARUNACHAL_PRADESH),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Nyishi Agricultural Festival",
            description = "Major festival of the Nyishi community in Arunachal Pradesh invoking harmony, prosperity, and bountiful harvests.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (2 to 26), 2026 to (2 to 26), 2027 to (2 to 26))
        ),
        ExtendedFestivalTemplate(
            key = "ramadan_begins",
            defaultName = "Ramadan Begins (1st Roza)",
            localizedNames = mapOf(
                "ur" to "آغازِ رمضان", "hi" to "रमज़ान प्रारंभ", "bn" to "রমজান শুরু", "ml" to "റമദാൻ ആരംഭം"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Islamic Holy Month of Fasting",
            description = "Beginning of the sacred ninth Hijri month observed with dawn-to-dusk fasting, charity, and Taraweeh prayers.",
            gazetted = false,
            religion = HolidayReligion.ISLAMIC,
            datesByYear = mapOf(2025 to (3 to 2), 2026 to (2 to 19), 2027 to (2 to 8))
        ),
        ExtendedFestivalTemplate(
            key = "masi_magam",
            defaultName = "Masi Magam",
            localizedNames = mapOf("ta" to "மாசி மகம்", "ml" to "മാസി മകം", "hi" to "मासी मगम"),
            states = setOf(IndianState.PUDUCHERRY, IndianState.TAMIL_NADU, IndianState.KERALA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Tamil Sacred Coastal Bathing Festival",
            description = "Auspicious full-moon festival when temple deities are taken in procession to the sea in Puducherry and Tamil Nadu.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (3 to 13), 2026 to (3 to 2), 2027 to (2 to 21))
        ),
        ExtendedFestivalTemplate(
            key = "phool_dei",
            defaultName = "Phool Dei (Uttarakhand Spring Festival)",
            localizedNames = mapOf("hi" to "फूल देई (उत्तराखंड वसंत उत्सव)"),
            states = setOf(IndianState.UTTARAKHAND),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Garhwal & Kumaon Chaitra Sankranti",
            description = "Uttarakhand's floral spring harvest festival where children adorn doorsteps with fresh seasonal blossoms.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (3 to 14), 2026 to (3 to 14), 2027 to (3 to 14))
        ),
        ExtendedFestivalTemplate(
            key = "hola_mohalla",
            defaultName = "Hola Mohalla",
            localizedNames = mapOf("pa" to "ਹੋਲਾ ਮਹੱਲਾ", "hi" to "होला मोहल्ला"),
            states = setOf(IndianState.PUNJAB, IndianState.CHANDIGARH, IndianState.HIMACHAL_PRADESH, IndianState.DELHI),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Sikh Martial & Cultural Gathering (Anandpur Sahib)",
            description = "Three-day Sikh festival initiated by Guru Gobind Singh Ji featuring Gatka displays, kirtan, and community langar.",
            gazetted = true,
            religion = HolidayReligion.SIKH,
            datesByYear = mapOf(2025 to (3 to 15), 2026 to (3 to 5), 2027 to (3 to 23))
        ),
        ExtendedFestivalTemplate(
            key = "shigmo",
            defaultName = "Shigmo (Shigmotsav)",
            localizedNames = mapOf("mr" to "शिगमोत्सव", "hi" to "शिगमो महोत्सव"),
            states = setOf(IndianState.GOA),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Goan Konkani Spring Festival",
            description = "Goa's grand spring cultural festival featuring Ghode Modni folk dances, colorful floats, and temple processions.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (3 to 15), 2026 to (3 to 5), 2027 to (3 to 23))
        ),
        ExtendedFestivalTemplate(
            key = "yaoshang",
            defaultName = "Yaoshang (Manipur Spring Festival)",
            localizedNames = mapOf("hi" to "याओशांग महोत्सव", "bn" to "ইয়াওশাং উৎসব"),
            states = setOf(IndianState.MANIPUR),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Meitei Five-Day Spring Celebration",
            description = "Manipur's premier five-day spring festival featuring Thabal Chongba moonlight folk dance and community sports.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (3 to 14), 2026 to (3 to 4), 2027 to (3 to 22))
        ),
        ExtendedFestivalTemplate(
            key = "rang_panchami",
            defaultName = "Rang Panchami",
            localizedNames = mapOf("hi" to "रंग पंचमी", "mr" to "रंगपंचमी"),
            states = setOf(IndianState.MADHYA_PRADESH, IndianState.MAHARASHTRA, IndianState.RAJASTHAN),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Malwa & Indore Ger Procession",
            description = "Celebrated five days after Holi with iconic Ger color processions in Indore, Ujjain, and across Maharashtra.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (3 to 19), 2026 to (3 to 8), 2027 to (3 to 27))
        ),
        ExtendedFestivalTemplate(
            key = "jamshedi_navroz",
            defaultName = "Jamshedi Navroz",
            localizedNames = mapOf(
                "gu" to "જમશેદી નવરોઝ", "mr" to "जमशेदी नवरोज", "hi" to "जमशेदी नवरोज़", "ur" to "جمشیدی نوروز"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Parsi / Zoroastrian Vernal Equinox New Year",
            description = "Zoroastrian festival welcoming the spring equinox with prayers at Fire Temples (Agiary) and festive Parsi cuisine.",
            gazetted = false,
            religion = HolidayReligion.PARSI_ZOROASTRIAN,
            datesByYear = mapOf(2025 to (3 to 21), 2026 to (3 to 21), 2027 to (3 to 21))
        ),
        ExtendedFestivalTemplate(
            key = "bihar_diwas",
            defaultName = "Bihar Diwas (Bihar Statehood Day)",
            localizedNames = mapOf("hi" to "बिहार दिवस", "ur" to "بہار دیوس"),
            states = setOf(IndianState.BIHAR),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Bihar Formation Day (1912)",
            description = "Marks the formation of Bihar province on 22 March 1912 with heritage celebrations across Patna and districts.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (3 to 22), 2026 to (3 to 22), 2027 to (3 to 22))
        ),
        ExtendedFestivalTemplate(
            key = "jumat_ul_wida",
            defaultName = "Jumat-ul-Wida (Alvida Jumma)",
            localizedNames = mapOf("ur" to "جمعۃ الوداع", "hi" to "जुमात-उल-विदा", "ks" to "جمعۃ الوداع"),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Last Friday of Holy Ramadan",
            description = "Special congregational Friday prayers observed on the final Friday of Ramadan across India.",
            gazetted = false,
            religion = HolidayReligion.ISLAMIC,
            datesByYear = mapOf(2025 to (3 to 28), 2026 to (3 to 13), 2027 to (3 to 5))
        ),
        ExtendedFestivalTemplate(
            key = "rajasthan_day",
            defaultName = "Rajasthan Diwas & Gangaur Festival",
            localizedNames = mapOf("hi" to "राजस्थान दिवस व गणगौर"),
            states = setOf(IndianState.RAJASTHAN),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Rajasthan Statehood (1949) & Gauri Worship",
            description = "Celebrates the formation of Greater Rajasthan on 30 March 1949 alongside the traditional Gangaur spring festival.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (3 to 30), 2026 to (3 to 30), 2027 to (3 to 30))
        ),

        // --- April–June ---
        ExtendedFestivalTemplate(
            key = "hanuman_jayanti",
            defaultName = "Hanuman Jayanti",
            localizedNames = mapOf(
                "hi" to "हनुमान जयंती", "mr" to "हनुमान जयंती", "gu" to "હનુમાન જયંતી",
                "te" to "హనుమాన్ జయంతి", "kn" to "ಹನುಮಾನ್ ಜಯಂತಿ", "bn" to "হনুমান জয়ন্তী"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Chaitra Purnima Devotion",
            description = "Birth anniversary of Lord Hanuman celebrated with Sundarkand recitations, Hanuman Chalisa, and temple processions.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (4 to 12), 2026 to (4 to 2), 2027 to (4 to 20))
        ),
        ExtendedFestivalTemplate(
            key = "shad_suk_mynsiem",
            defaultName = "Shad Suk Mynsiem",
            localizedNames = mapOf("hi" to "शाद सुक माइनसीम"),
            states = setOf(IndianState.MEGHALAYA),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Khasi Thanksgiving Spring Dance",
            description = "Meghalaya's vibrant Khasi thanksgiving festival celebrating the sowing season in Shillong.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (4 to 13), 2026 to (4 to 12), 2027 to (4 to 11))
        ),
        ExtendedFestivalTemplate(
            key = "himachal_day",
            defaultName = "Himachal Day",
            localizedNames = mapOf("hi" to "हिमाचल दिवस"),
            states = setOf(IndianState.HIMACHAL_PRADESH),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Himachal Pradesh Formation Day (1948)",
            description = "Commemorates the creation of Himachal Pradesh as a province on 15 April 1948.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (4 to 15), 2026 to (4 to 15), 2027 to (4 to 15))
        ),
        ExtendedFestivalTemplate(
            key = "bohag_bihu_assam",
            defaultName = "Bohag Bihu (Rongali Bihu)",
            localizedNames = mapOf(
                "as" to "ব'হাগ বিহু (ৰঙালী বিহু)",
                "bn" to "বোহাগ বিহু (রঙালী বিহু)",
                "hi" to "बोहाग बिहू (रोंगाली बिहू)"
            ),
            states = setOf(IndianState.ASSAM, IndianState.ARUNACHAL_PRADESH),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Assamese Spring & New Year Festival",
            description = "Assam's joyous spring New Year festival celebrating the planting season with Bihu folk dances, dhol drums, Pitha sweets, and gifting handwoven Gamosa.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (4 to 15), 2026 to (4 to 15), 2027 to (4 to 15))
        ),
        ExtendedFestivalTemplate(
            key = "easter_sunday",
            defaultName = "Easter Sunday",
            localizedNames = mapOf(
                "hi" to "ईस्टर संडे", "ml" to "ഈസ്റ്റർ", "ta" to "உயிர்ப்பு ஞாயிறு",
                "te" to "ఈస్టర్", "kn" to "ಈಸ್ಟರ್", "bn" to "ইস্টার সানডে"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Christian Resurrection Celebration",
            description = "Joyful Christian celebration of the Resurrection of Jesus Christ with sunrise services and family feasts.",
            gazetted = false,
            religion = HolidayReligion.CHRISTIAN,
            datesByYear = mapOf(2025 to (4 to 20), 2026 to (4 to 5), 2027 to (3 to 28))
        ),
        ExtendedFestivalTemplate(
            key = "garia_puja",
            defaultName = "Garia Puja",
            localizedNames = mapOf("bn" to "গরিয়া পূজা", "hi" to "गरिया पूजा"),
            states = setOf(IndianState.TRIPURA),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Tripuri Sowing & Prosperity Festival",
            description = "Major traditional Tripuri festival honoring Baba Garia for livestock, bountiful crops, and community welfare.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (4 to 21), 2026 to (4 to 21), 2027 to (4 to 21))
        ),
        ExtendedFestivalTemplate(
            key = "akshaya_tritiya",
            defaultName = "Akshaya Tritiya (Akha Teej)",
            localizedNames = mapOf(
                "hi" to "अक्षय तृतीया", "mr" to "अक्षय्य तृतीया", "gu" to "અખાત્રીજ",
                "te" to "అక్షయ తృతీయ", "ta" to "அட்சய திருதியை", "kn" to "ಅಕ್ಷಯ ತೃತೀಯ",
                "or" to "ଅକ୍ଷୟ ତୃତୀୟା", "bn" to "অক্ষয় তৃতীয়া"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Swayamsiddha Abujh Muhurat",
            description = "One of the most auspicious Vedic days for new beginnings, charity, Parashurama Jayanti, and Rath construction in Puri.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (4 to 30), 2026 to (4 to 19), 2027 to (5 to 9))
        ),
        ExtendedFestivalTemplate(
            key = "moatsu_festival",
            defaultName = "Moatsu Festival",
            localizedNames = mapOf("hi" to "मोआत्सु महोत्सव", "as" to "মোআৎসু উৎসৱ"),
            states = setOf(IndianState.NAGALAND),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Ao Naga Post-Sowing Festival",
            description = "Celebrated by the Ao Naga tribe in Nagaland after spring sowing with folk songs, dances, and Sangpangtu bonfires.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (5 to 1), 2026 to (5 to 1), 2027 to (5 to 1))
        ),
        ExtendedFestivalTemplate(
            key = "thrissur_pooram",
            defaultName = "Thrissur Pooram",
            localizedNames = mapOf("ml" to "തൃശ്ശൂർ പൂരം", "ta" to "திருச்சூர் பூரம்", "hi" to "त्रिशूर पूरम"),
            states = setOf(IndianState.KERALA),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Kerala Temple Pageantry",
            description = "Iconic temple festival at Vadakkunnathan Temple featuring caparisoned elephants, Kudamattam parasols, and Ilanjithara Melam percussion.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (5 to 6), 2026 to (4 to 26), 2027 to (5 to 16))
        ),
        ExtendedFestivalTemplate(
            key = "rabindra_jayanti",
            defaultName = "Rabindra Jayanti",
            localizedNames = mapOf("bn" to "রবীন্দ্র জয়ন্তী", "as" to "ৰবীন্দ্ৰ জয়ন্তী", "hi" to "रवींद्र जयंती"),
            states = setOf(IndianState.WEST_BENGAL, IndianState.TRIPURA, IndianState.ASSAM),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "25th Boishakh · Gurudev Rabindranath Tagore",
            description = "Birth anniversary of Nobel laureate Rabindranath Tagore celebrated with Rabindra Sangeet and poetry across Bengal.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (5 to 9), 2026 to (5 to 9), 2027 to (5 to 9))
        ),
        ExtendedFestivalTemplate(
            key = "sikkim_statehood_day",
            defaultName = "Sikkim Statehood Day",
            localizedNames = mapOf("hi" to "सिक्किम राज्य दिवस", "ne" to "सिक्किम राज्य दिवस"),
            states = setOf(IndianState.SIKKIM),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Sikkim Formation Day (1975)",
            description = "Commemorates Sikkim becoming the 22nd state of India on 16 May 1975.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (5 to 16), 2026 to (5 to 16), 2027 to (5 to 16))
        ),
        ExtendedFestivalTemplate(
            key = "guru_arjan_dev_martyrdom",
            defaultName = "Shaheedi Diwas Sri Guru Arjan Dev Ji",
            localizedNames = mapOf("pa" to "ਸ਼ਹੀਦੀ ਦਿਵਸ ਸ੍ਰੀ ਗੁਰੂ ਅਰਜਨ ਦੇਵ ਜੀ", "hi" to "गुरु अर्जन देव शहीदी दिवस"),
            states = setOf(IndianState.PUNJAB, IndianState.CHANDIGARH, IndianState.HARYANA, IndianState.DELHI),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Fifth Sikh Guru Martyrdom Remembrance",
            description = "Observed with Chhabeel (sweet cool milk-water service) and Gurbani recitations honoring Guru Arjan Dev Ji.",
            gazetted = true,
            religion = HolidayReligion.SIKH,
            datesByYear = mapOf(2025 to (5 to 30), 2026 to (6 to 18), 2027 to (6 to 8))
        ),
        ExtendedFestivalTemplate(
            key = "telangana_formation_day",
            defaultName = "Telangana Formation Day",
            localizedNames = mapOf("te" to "తెలంగాణ ఆవిర్భావ దినోత్సవం", "hi" to "तेलंगाना स्थापना दिवस"),
            states = setOf(IndianState.TELANGANA),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Telangana Statehood Day (2014)",
            description = "Marks the formation of Telangana state on 2 June 2014 with parades, cultural awards, and state illuminations.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (6 to 2), 2026 to (6 to 2), 2027 to (6 to 2))
        ),
        ExtendedFestivalTemplate(
            key = "ganga_dussehra",
            defaultName = "Ganga Dussehra",
            localizedNames = mapOf("hi" to "गंगा दशहरा", "bn" to "গঙ্গা দশহরা"),
            states = setOf(IndianState.UTTARAKHAND, IndianState.UTTAR_PRADESH, IndianState.BIHAR, IndianState.WEST_BENGAL),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Descent of Sacred River Ganga",
            description = "Celebrates the descent of Goddess Ganga to Earth with grand evening Aarti at Haridwar, Rishikesh, and Varanasi.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (6 to 5), 2026 to (5 to 26), 2027 to (6 to 14))
        ),
        ExtendedFestivalTemplate(
            key = "saga_dawa",
            defaultName = "Saga Dawa",
            localizedNames = mapOf("hi" to "सागा दावा", "ne" to "सागा दावा"),
            states = setOf(IndianState.SIKKIM, IndianState.LADAKH, IndianState.ARUNACHAL_PRADESH),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Sikkimese Mahayana Buddhist Triple-Blessed Day",
            description = "Sikkim's holiest Buddhist festival marking Buddha's birth, enlightenment, and Parinirvana with butter lamps and scripture processions.",
            gazetted = true,
            religion = HolidayReligion.BUDDHIST,
            datesByYear = mapOf(2025 to (6 to 11), 2026 to (5 to 31), 2027 to (6 to 19))
        ),
        ExtendedFestivalTemplate(
            key = "sindhu_darshan",
            defaultName = "Sindhu Darshan Festival",
            localizedNames = mapOf("hi" to "सिंधु दर्शन महोत्सव"),
            states = setOf(IndianState.LADAKH),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Indus River Heritage Festival (Leh)",
            description = "Celebrates the River Indus (Sindhu) at Shey Manla near Leh with national integration rituals and Ladakhi folk performances.",
            gazetted = false,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (6 to 12), 2026 to (6 to 12), 2027 to (6 to 12))
        ),
        ExtendedFestivalTemplate(
            key = "ambubachi_mela",
            defaultName = "Ambubachi Mela (Kamakhya)",
            localizedNames = mapOf("as" to "অম্বুবাচী মেলা", "bn" to "অম্বুবাচী মেলা", "hi" to "अम्बुबाची मेला"),
            states = setOf(IndianState.ASSAM),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Kamakhya Shakti Peetha Annual Observance",
            description = "Annual monsoon Shakti festival at Maa Kamakhya Temple in Guwahati celebrating fertility and Mother Earth.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (6 to 22), 2026 to (6 to 22), 2027 to (6 to 22))
        ),
        ExtendedFestivalTemplate(
            key = "islamic_new_year",
            defaultName = "Islamic New Year (1st Muharram)",
            localizedNames = mapOf(
                "ur" to "اسلامی نیا سال (یکم محرم)", "hi" to "इस्लामी नव वर्ष", "bn" to "হিজরি নববর্ষ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Hijri Calendar New Year",
            description = "First day of Muharram marking the start of the Islamic Hijri lunar year.",
            gazetted = false,
            religion = HolidayReligion.ISLAMIC,
            datesByYear = mapOf(2025 to (6 to 27), 2026 to (6 to 17), 2027 to (6 to 6))
        ),

        // --- July–September ---
        ExtendedFestivalTemplate(
            key = "kharchi_puja",
            defaultName = "Kharchi Puja",
            localizedNames = mapOf("bn" to "খার্চি পূজা", "hi" to "खारची पूजा"),
            states = setOf(IndianState.TRIPURA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Tripura Fourteen Deities Festival",
            description = "Week-long royal heritage festival in Agartala worshiping the Chaturdasha Devata (fourteen guardian deities).",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (7 to 3), 2026 to (7 to 22), 2027 to (7 to 11))
        ),
        ExtendedFestivalTemplate(
            key = "ashadhi_ekadashi",
            defaultName = "Ashadhi Ekadashi (Pandharpur Wari)",
            localizedNames = mapOf("mr" to "आषाढी एकादशी", "hi" to "देवशयनी आषाढ़ी एकादशी", "kn" to "ಆಷಾಢ ಏಕಾದಶಿ"),
            states = setOf(IndianState.MAHARASHTRA, IndianState.KARNATAKA, IndianState.GOA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Varkari Pilgrimage to Lord Vitthal",
            description = "Sacred culmination of the Pandharpur Wari pilgrimage honoring Lord Vitthal and Rukmini.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (7 to 6), 2026 to (7 to 25), 2027 to (7 to 14))
        ),
        ExtendedFestivalTemplate(
            key = "guru_purnima",
            defaultName = "Guru Purnima / Asalha Puja",
            localizedNames = mapOf(
                "hi" to "गुरु पूर्णिमा", "mr" to "गुरुपौर्णिमा", "gu" to "ગુરુ પૂર્ણિમા",
                "te" to "గురు పూర్ణిమ", "kn" to "ಗುರು ಪೂರ್ಣಿಮಾ", "bn" to "গুরু পূর্ণিমা"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Vyasa Purnima & Buddhist Dharma Chakra Day",
            description = "Honors spiritual and academic teachers across Hindu, Jain, and Buddhist traditions (Dharma Chakra Pravartana).",
            gazetted = false,
            religion = HolidayReligion.BUDDHIST,
            datesByYear = mapOf(2025 to (7 to 10), 2026 to (7 to 29), 2027 to (7 to 18))
        ),
        ExtendedFestivalTemplate(
            key = "harela",
            defaultName = "Harela Festival",
            localizedNames = mapOf("hi" to "हरेला पर्व"),
            states = setOf(IndianState.UTTARAKHAND, IndianState.HIMACHAL_PRADESH),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Kumaon Monsoon & Greenery Festival",
            description = "Uttarakhand's monsoon festival celebrating lush greenery, tree plantation, and seven-grain seedlings.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (7 to 16), 2026 to (7 to 16), 2027 to (7 to 16))
        ),
        ExtendedFestivalTemplate(
            key = "hareli",
            defaultName = "Hareli Festival",
            localizedNames = mapOf("hi" to "हरेली तिहार"),
            states = setOf(IndianState.CHHATTISGARH),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Chhattisgarh Agrarian Festival",
            description = "Chhattisgarh's first major festival of the monsoon celebrating farming tools, crops, and traditional Gedi stilt walking.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (7 to 24), 2026 to (8 to 12), 2027 to (8 to 1))
        ),
        ExtendedFestivalTemplate(
            key = "hariyali_teej",
            defaultName = "Hariyali Teej",
            localizedNames = mapOf("hi" to "हरियाली तीज", "pa" to "ਤੀਆਂ (ਤੀਜ)"),
            states = setOf(IndianState.HARYANA, IndianState.RAJASTHAN, IndianState.UTTAR_PRADESH, IndianState.PUNJAB, IndianState.BIHAR, IndianState.DELHI),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Monsoon Swings & Goddess Parvati Devotion",
            description = "Celebrates monsoon greenery with decorated swings, mehndi, folk songs, and Teej processions in Jaipur and Haryana.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (7 to 27), 2026 to (8 to 15), 2027 to (8 to 5))
        ),
        ExtendedFestivalTemplate(
            key = "nag_panchami",
            defaultName = "Nag Panchami",
            localizedNames = mapOf(
                "hi" to "नाग पंचमी", "mr" to "नागपंचमी", "gu" to "નાગ પંચમી",
                "te" to "నాగుల పంచమి", "kn" to "ನಾಗರ ಪಂಚಮಿ", "bn" to "নাগ পঞ্চমী"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Shravana Shukla Panchami",
            description = "Traditional reverence of Serpent Deities symbolizing ecological balance and protection during the monsoon.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (7 to 29), 2026 to (8 to 17), 2027 to (8 to 7))
        ),
        ExtendedFestivalTemplate(
            key = "dadra_liberation_day",
            defaultName = "Dadra & Nagar Haveli Liberation Day",
            localizedNames = mapOf("gu" to "દાદરા અને નગર હવેલી મુક્તિ દિન", "hi" to "दादरा व नगर हवेली मुक्ति दिवस"),
            states = setOf(IndianState.DADRA_NAGAR_DAMAN_DIU),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Union Territory Liberation Commemoration (1954)",
            description = "Commemorates the liberation of Dadra and Nagar Haveli on 2 August 1954.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (8 to 2), 2026 to (8 to 2), 2027 to (8 to 2))
        ),
        ExtendedFestivalTemplate(
            key = "aadi_perukku",
            defaultName = "Aadi Perukku (Pathinettam Perukku)",
            localizedNames = mapOf("ta" to "ஆடிப்பெருக்கு", "hi" to "आदि पेरुक्कु"),
            states = setOf(IndianState.TAMIL_NADU, IndianState.PUDUCHERRY),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Cauvery River Monsoon Thanksgiving",
            description = "Tamil festival honoring the rising monsoon waters of the Cauvery and water bodies for agricultural fertility.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (8 to 3), 2026 to (8 to 3), 2027 to (8 to 3))
        ),
        ExtendedFestivalTemplate(
            key = "parsi_new_year_pateti",
            defaultName = "Parsi New Year (Pateti / Shenshai Navroz)",
            localizedNames = mapOf(
                "gu" to "પતેતી (પારસી નવું વર્ષ)", "mr" to "पतेती (पारशी नववर्ष)", "hi" to "पारसी नववर्ष (पतेती)"
            ),
            states = setOf(IndianState.MAHARASHTRA, IndianState.GUJARAT, IndianState.DADRA_NAGAR_DAMAN_DIU, IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Zoroastrian Shenshai Calendar New Year",
            description = "Observed by India's Parsi community with prayers, chalk rangoli, and festive Ravo, Falooda, and Dhansak feasts.",
            gazetted = true,
            religion = HolidayReligion.PARSI_ZOROASTRIAN,
            datesByYear = mapOf(2025 to (8 to 15), 2026 to (8 to 15), 2027 to (8 to 15))
        ),
        ExtendedFestivalTemplate(
            key = "puducherry_liberation_day",
            defaultName = "Puducherry De Jure Transfer Day",
            localizedNames = mapOf("ta" to "புதுச்சேரி விடுதலை நாள்", "hi" to "पुदुचेरी मुक्ति दिवस"),
            states = setOf(IndianState.PUDUCHERRY),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Puducherry Union Territory Day (1962)",
            description = "Commemorates the official De Jure transfer of Puducherry into the Indian Union on 16 August 1962.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (8 to 16), 2026 to (8 to 16), 2027 to (8 to 16))
        ),
        ExtendedFestivalTemplate(
            key = "khordad_sal",
            defaultName = "Khordad Sal (Prophet Zarathustra Jayanti)",
            localizedNames = mapOf("gu" to "ખોરદાદ સાલ", "mr" to "खोरदाद साल", "hi" to "खोरदाद साल"),
            states = setOf(IndianState.MAHARASHTRA, IndianState.GUJARAT, IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Zoroastrian Birth Anniversary of Zarathustra",
            description = "Major Zoroastrian festival honoring the birth of Prophet Zarathustra with Jashan thanksgiving ceremonies.",
            gazetted = false,
            religion = HolidayReligion.PARSI_ZOROASTRIAN,
            datesByYear = mapOf(2025 to (8 to 20), 2026 to (8 to 20), 2027 to (8 to 20))
        ),
        ExtendedFestivalTemplate(
            key = "paryushan_samvatsari",
            defaultName = "Paryushan Parva / Samvatsari (Michhami Dukkadam)",
            localizedNames = mapOf(
                "gu" to "પર્યુષણ પર્વ / સંવત્સરી", "hi" to "पर्युषण पर्व / संवत्सरी", "mr" to "पर्युषण पर्व", "kn" to "ಪರ್ಯೂಷಣ ಪರ್ವ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Jain Festival of Forgiveness & Reflection",
            description = "Holiest Jain observance of fasting, scripture study, and seeking universal forgiveness (Michhami Dukkadam / Uttam Kshama).",
            gazetted = false,
            religion = HolidayReligion.JAIN,
            datesByYear = mapOf(2025 to (8 to 27), 2026 to (9 to 15), 2027 to (9 to 5))
        ),
        ExtendedFestivalTemplate(
            key = "solung_festival",
            defaultName = "Solung Festival",
            localizedNames = mapOf("hi" to "सोलुंग महोत्सव", "as" to "ছোলুং উৎসৱ"),
            states = setOf(IndianState.ARUNACHAL_PRADESH),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Adi Tribe Agricultural Festival",
            description = "Popular agricultural festival of the Adi community in Arunachal Pradesh featuring Ponung folk dances and harvest prayers.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (9 to 1), 2026 to (9 to 1), 2027 to (9 to 1))
        ),
        ExtendedFestivalTemplate(
            key = "karma_puja",
            defaultName = "Karma Puja",
            localizedNames = mapOf("hi" to "करमा पूजा", "bn" to "করম পূজা", "or" to "କରମା ପୂଜା"),
            states = setOf(IndianState.JHARKHAND, IndianState.CHHATTISGARH, IndianState.BIHAR, IndianState.ODISHA, IndianState.WEST_BENGAL),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Chotanagpur Harvest & Brotherhood Festival",
            description = "Celebrated across Jharkhand and eastern plateau states with Karma tree branches, Jawa sprouts, and traditional drums.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (9 to 3), 2026 to (9 to 22), 2027 to (9 to 12))
        ),
        ExtendedFestivalTemplate(
            key = "pang_lhabsol",
            defaultName = "Pang Lhabsol",
            localizedNames = mapOf("hi" to "पांग ल्हाबसोल", "ne" to "पाङ ल्हाबसोल"),
            states = setOf(IndianState.SIKKIM),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Guardian Deity Mount Khangchendzonga Festival",
            description = "Unique Sikkimese Buddhist festival honoring Mount Khangchendzonga with warrior Cham dances.",
            gazetted = true,
            religion = HolidayReligion.BUDDHIST,
            datesByYear = mapOf(2025 to (9 to 7), 2026 to (8 to 27), 2027 to (9 to 15))
        ),
        ExtendedFestivalTemplate(
            key = "mim_kut",
            defaultName = "Mim Kut Festival",
            localizedNames = mapOf("hi" to "मिम कुट महोत्सव"),
            states = setOf(IndianState.MIZORAM),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Mizo Maize Harvest Festival",
            description = "Traditional Mizo post-harvest festival celebrating maize crops and honoring departed ancestors.",
            gazetted = false,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (9 to 15), 2026 to (9 to 15), 2027 to (9 to 15))
        ),
        ExtendedFestivalTemplate(
            key = "ladakh_festival",
            defaultName = "Ladakh Festival",
            localizedNames = mapOf("hi" to "लद्दाख महोत्सव"),
            states = setOf(IndianState.LADAKH),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Leh Cultural & Himalayan Heritage",
            description = "Celebrates Ladakh's rich monastic heritage, polo matches, archery, and traditional dances across Leh.",
            gazetted = false,
            religion = HolidayReligion.BUDDHIST,
            datesByYear = mapOf(2025 to (9 to 21), 2026 to (9 to 21), 2027 to (9 to 21))
        ),
        ExtendedFestivalTemplate(
            key = "sharad_navratri_start",
            defaultName = "Sharad Navratri Begins (Ghatasthapana)",
            localizedNames = mapOf(
                "hi" to "शारदीय नवरात्रि प्रारंभ", "gu" to "શારદીય નવરાત્રી", "mr" to "शारदीय नवरात्रौत्सव",
                "bn" to "শারদীয়া নবরাত্রি", "te" to "శరన్నవరాత్రులు", "kn" to "ಶರನ್ನವರಾತ್ರಿ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Nine Nights of Goddess Durga & Garba",
            description = "Commencement of the nine-night festival honoring Navadurga with Ghatasthapana, Garba, Dandiya, and Golu displays.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (9 to 22), 2026 to (10 to 11), 2027 to (9 to 30))
        ),

        // --- October–December ---
        ExtendedFestivalTemplate(
            key = "kati_bihu",
            defaultName = "Kati Bihu (Kongali Bihu)",
            localizedNames = mapOf("as" to "কাতি বিহু (কঙালী বিহু)", "hi" to "काति बिहू"),
            states = setOf(IndianState.ASSAM),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Assamese Autumn Paddy Lamp Festival",
            description = "Observed across Assam by lighting earthen Saki lamps near Tulsi plants and paddy fields for crop protection.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (10 to 18), 2026 to (10 to 18), 2027 to (10 to 18))
        ),
        ExtendedFestivalTemplate(
            key = "dhanteras",
            defaultName = "Dhanteras (Dhanatrayodashi)",
            localizedNames = mapOf(
                "hi" to "धनतेरस", "mr" to "धनत्रयोदशी", "gu" to "ધનતેરસ",
                "bn" to "ধনতেরাস", "or" to "ଧନତେରସ୍", "pa" to "ਧਨਤੇਰਸ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Lakshmi & Lord Dhanvantari Auspicious Day",
            description = "Marks the start of the five-day Diwali celebrations with auspicious evening Puja and lamps.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (10 to 18), 2026 to (11 to 6), 2027 to (10 to 27))
        ),
        ExtendedFestivalTemplate(
            key = "govardhan_bestu_varas",
            defaultName = "Govardhan Puja / Gujarati New Year (Bestu Varas)",
            localizedNames = mapOf(
                "gu" to "બેસતું વર્ષ (ગુજરાતી નવું વર્ષ)", "hi" to "गोवर्धन पूजा / अन्नकूट",
                "mr" to "बलिप्रतिपदा (दिवाळी पाडवा)", "kn" to "ಬಲಿಪಾಡ್ಯಮಿ"
            ),
            states = setOf(IndianState.GUJARAT, IndianState.MAHARASHTRA, IndianState.UTTAR_PRADESH, IndianState.RAJASTHAN, IndianState.KARNATAKA, IndianState.DELHI),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Vikram Samvat Kartik New Year & Annakut",
            description = "Celebrated as Bestu Varas (Gujarati New Year), Diwali Padwa in Maharashtra, Balipadyami in Karnataka, and Govardhan Annakut.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (10 to 22), 2026 to (11 to 10), 2027 to (10 to 30))
        ),
        ExtendedFestivalTemplate(
            key = "bhai_dooj",
            defaultName = "Bhai Dooj / Bhai Phonta / Ningol Chakouba",
            localizedNames = mapOf(
                "hi" to "भाई दूज", "bn" to "ভাইফোঁটা", "mr" to "भाऊबीज",
                "gu" to "ભાઈબીજ", "or" to "ଭାଇ ଜିଉନ୍ତିଆ / ଭାଇ ଦ୍ୱିତୀୟା"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Sibling Festival (Kartik Shukla Dwitiya)",
            description = "Celebrates sibling bonds as Bhai Dooj, Bhai Phonta in Bengal, Bhau Beej in Maharashtra, and Ningol Chakouba in Manipur.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (10 to 23), 2026 to (11 to 11), 2027 to (10 to 31))
        ),
        ExtendedFestivalTemplate(
            key = "lakshadweep_formation_day",
            defaultName = "Lakshadweep Formation Day",
            localizedNames = mapOf("ml" to "ലക്ഷദ്വീപ് ദിനം", "hi" to "लक्षद्वीप स्थापना दिवस"),
            states = setOf(IndianState.LAKSHADWEEP),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Union Territory Formation Day (1956)",
            description = "Commemorates the formation of the Union Territory of Lakshadweep on 1 November 1956.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 1), 2026 to (11 to 1), 2027 to (11 to 1))
        ),
        ExtendedFestivalTemplate(
            key = "dev_deepawali_boita_bandana",
            defaultName = "Kartik Purnima / Dev Deepawali / Boita Bandana",
            localizedNames = mapOf(
                "hi" to "कार्तिक पूर्णिमा / देव दीपावली", "or" to "କାର୍ତ୍ତିକ ପୂର୍ଣ୍ଣିମା (ବୋଇତ ବନ୍ଦାଣ)",
                "bn" to "রাস পূর্ণিমা", "te" to "కార్తీక పౌర్ణమి", "pa" to "ਕੱਤਕ ਪੂਰਨਮਾਸ਼ੀ"
            ),
            states = setOf(IndianState.ODISHA, IndianState.UTTAR_PRADESH, IndianState.RAJASTHAN, IndianState.WEST_BENGAL, IndianState.ANDHRA_PRADESH, IndianState.TELANGANA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Varanasi Dev Deepawali, Pushkar Fair & Odisha Maritime Heritage",
            description = "Sacred full moon marked by millions of lamps on Varanasi ghats, Boita Bandana boats in Odisha, and Pushkar Fair in Rajasthan.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (11 to 5), 2026 to (11 to 24), 2027 to (11 to 14))
        ),
        ExtendedFestivalTemplate(
            key = "uttarakhand_foundation_day",
            defaultName = "Uttarakhand Foundation Day",
            localizedNames = mapOf("hi" to "उत्तराखंड स्थापना दिवस"),
            states = setOf(IndianState.UTTARAKHAND),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Uttarakhand Statehood Day (2000)",
            description = "Celebrates the formation of Uttarakhand as the 27th state of India on 9 November 2000.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 9), 2026 to (11 to 9), 2027 to (11 to 9))
        ),
        ExtendedFestivalTemplate(
            key = "jharkhand_foundation_day",
            defaultName = "Jharkhand Foundation Day (Birsa Munda Jayanti)",
            localizedNames = mapOf("hi" to "झारखंड स्थापना दिवस (बिरसा मुंडा जयंती)"),
            states = setOf(IndianState.JHARKHAND),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Janjatiya Gaurav Diwas (2000)",
            description = "Marks the formation of Jharkhand on 15 November 2000 and honors tribal freedom hero Bhagwan Birsa Munda.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 15), 2026 to (11 to 15), 2027 to (11 to 15))
        ),
        ExtendedFestivalTemplate(
            key = "guru_tegh_bahadur_martyrdom",
            defaultName = "Shaheedi Diwas Sri Guru Tegh Bahadur Ji",
            localizedNames = mapOf("pa" to "ਸ਼ਹੀਦੀ ਦਿਵਸ ਸ੍ਰੀ ਗੁਰੂ ਤੇਗ਼ ਬਹਾਦਰ ਜੀ", "hi" to "गुरु तेग बहादुर शहीदी दिवस"),
            states = setOf(IndianState.DELHI, IndianState.PUNJAB, IndianState.CHANDIGARH, IndianState.HARYANA, IndianState.UTTAR_PRADESH),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Ninth Sikh Guru Martyrdom Remembrance",
            description = "Honors the supreme sacrifice of Sri Guru Tegh Bahadur Ji for religious freedom and human dignity.",
            gazetted = true,
            religion = HolidayReligion.SIKH,
            datesByYear = mapOf(2025 to (11 to 24), 2026 to (11 to 24), 2027 to (11 to 24))
        ),
        ExtendedFestivalTemplate(
            key = "karthigai_deepam",
            defaultName = "Karthigai Deepam",
            localizedNames = mapOf("ta" to "கார்த்திகை தீபம்", "ml" to "തൃക്കാർത്തിക", "te" to "కార్తీక దీపం"),
            states = setOf(IndianState.TAMIL_NADU, IndianState.PUDUCHERRY, IndianState.KERALA, IndianState.ANDHRA_PRADESH),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Tiruvannamalai Sacred Hill Beacon",
            description = "Ancient Tamil festival of lamps highlighted by the Maha Deepam beacon atop Arunachala Hill.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (12 to 4), 2026 to (11 to 24), 2027 to (12 to 12))
        ),
        ExtendedFestivalTemplate(
            key = "feast_st_francis_xavier",
            defaultName = "Feast of St. Francis Xavier",
            localizedNames = mapOf("mr" to "सेंट फ्रान्सिस झेवियर फेस्ट", "hi" to "सेंट फ्रांसिस जेवियर पर्व"),
            states = setOf(IndianState.GOA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Old Goa Basilica of Bom Jesus Feast",
            description = "Goa's grandest Christian feast honoring patron saint St. Francis Xavier at Old Goa.",
            gazetted = true,
            religion = HolidayReligion.CHRISTIAN,
            datesByYear = mapOf(2025 to (12 to 3), 2026 to (12 to 3), 2027 to (12 to 3))
        ),
        ExtendedFestivalTemplate(
            key = "gita_jayanti",
            defaultName = "Gita Jayanti (Mokshada Ekadashi)",
            localizedNames = mapOf(
                "hi" to "गीता जयंती", "gu" to "ગીતા જયંતી", "mr" to "गीता जयंती",
                "te" to "గీతా జయంతి", "kn" to "ಗೀತಾ ಜಯಂತಿ", "ta" to "கீதா ஜெயந்தி"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Sacred Revelation of Bhagavad Gita (Kurukshetra)",
            description = "Marks the sacred day Lord Krishna imparted the Bhagavad Gita on Margashirsha Shukla Ekadashi.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (12 to 1), 2026 to (12 to 20), 2027 to (12 to 9))
        ),
        ExtendedFestivalTemplate(
            key = "losoong_sikkim",
            defaultName = "Losoong / Namsoong Festival",
            localizedNames = mapOf("hi" to "लोसूंग महोत्सव", "ne" to "लोसूङ / नामसूङ"),
            states = setOf(IndianState.SIKKIM),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Sikkimese Bhutia & Lepcha Harvest New Year",
            description = "Marks the end of the harvest season in Sikkim with Black Hat Chaam dances and archery competitions.",
            gazetted = true,
            religion = HolidayReligion.BUDDHIST,
            datesByYear = mapOf(2025 to (12 to 20), 2026 to (12 to 9), 2027 to (12 to 28))
        ),
        ExtendedFestivalTemplate(
            key = "daman_diu_liberation_day",
            defaultName = "Daman & Diu Liberation Day",
            localizedNames = mapOf("gu" to "દમણ અને દીવ મુક્તિ દિન", "hi" to "दमन व दीव मुक्ति दिवस"),
            states = setOf(IndianState.DADRA_NAGAR_DAMAN_DIU),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Union Territory Liberation Commemoration (1961)",
            description = "Marks the liberation of Daman and Diu on 19 December 1961.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (12 to 19), 2026 to (12 to 19), 2027 to (12 to 19))
        ),
        ExtendedFestivalTemplate(
            key = "andaman_island_festival",
            defaultName = "Andaman & Nicobar Island Tourism Festival",
            localizedNames = mapOf("hi" to "अंडमान द्वीप महोत्सव", "bn" to "আন্দামান দ্বীপ উৎসব", "ta" to "அந்தமான் தீவு திருவிழா"),
            states = setOf(IndianState.ANDAMAN_NICOBAR),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Port Blair Cultural & Maritime Celebration",
            description = "Flagship annual festival in Sri Vijaya Puram (Port Blair) celebrating island culture, crafts, and music.",
            gazetted = false,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (12 to 27), 2026 to (12 to 27), 2027 to (12 to 27))
        ),
        ExtendedFestivalTemplate(
            key = "maghi_sikh",
            defaultName = "Maghi (Chali Mukte Remembrance)",
            localizedNames = mapOf(
                "pa" to "ਮਾਘੀ (ਚਾਲੀ ਮੁਕਤੇ)", "hi" to "माघी (चाली मुक्ते स्मृति)",
                "bn" to "মাঘী", "mr" to "माघी", "ta" to "மாகி", "te" to "మాఘి"
            ),
            states = setOf(IndianState.PUNJAB, IndianState.CHANDIGARH, IndianState.HARYANA, IndianState.DELHI),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Sikh Historical Commemoration (Sri Muktsar Sahib)",
            description = "Observed across Punjab and North India honoring the forty liberated martyrs (Chali Mukte) at Sri Muktsar Sahib.",
            gazetted = false,
            religion = HolidayReligion.SIKH,
            datesByYear = mapOf(2025 to (1 to 14), 2026 to (1 to 14), 2027 to (1 to 14))
        ),
        ExtendedFestivalTemplate(
            key = "bandi_chhor_divas",
            defaultName = "Bandi Chhor Divas",
            localizedNames = mapOf(
                "pa" to "ਬੰਦੀ ਛੋੜ ਦਿਵਸ", "hi" to "बंदी छोड़ दिवस",
                "mr" to "बंदी छोड दिवस", "bn" to "বন্দী ছোড় দিবস", "ta" to "பந்தி சோர் திவாஸ்", "te" to "బందీ చోర్ దివస్"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Sikh Festival of Liberation (Sri Harmandir Sahib)",
            description = "Celebrates the release of Guru Hargobind Sahib Ji and 52 rulers with Deepmala illuminations at the Golden Temple, Amritsar.",
            gazetted = false,
            religion = HolidayReligion.SIKH,
            datesByYear = mapOf(2025 to (10 to 21), 2026 to (11 to 8), 2027 to (10 to 29))
        ),
        ExtendedFestivalTemplate(
            key = "palm_sunday",
            defaultName = "Palm Sunday (Hosanna Sunday)",
            localizedNames = mapOf(
                "ml" to "ഓശാന ഞായർ", "ta" to "குருத்தோலை ஞாயிறு", "hi" to "पाम संडे (खजूर रविवार)",
                "mr" to "पाम संडे", "bn" to "পাম সানডে", "te" to "పామ్ సండే"
            ),
            states = setOf(
                IndianState.KERALA, IndianState.GOA, IndianState.TAMIL_NADU,
                IndianState.MIZORAM, IndianState.MEGHALAYA, IndianState.NAGALAND, IndianState.ALL_INDIA
            ),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Christian Holy Week Beginning",
            description = "Marks the beginning of Holy Week with palm-frond processions across churches in Kerala, Goa, Tamil Nadu, and the North-East.",
            gazetted = false,
            religion = HolidayReligion.CHRISTIAN,
            datesByYear = mapOf(2025 to (4 to 13), 2026 to (3 to 29), 2027 to (3 to 21))
        ),
        ExtendedFestivalTemplate(
            key = "christmas_eve",
            defaultName = "Christmas Eve",
            localizedNames = mapOf(
                "hi" to "क्रिसमस की पूर्व संध्या", "ml" to "ക്രിസ്മസ് രാത്രി", "ta" to "கிறிஸ்துமஸ் ஈவ்",
                "mr" to "नाताळ पूर्वसंध्येला", "bn" to "বড়দিনের আগের সন্ধ্যা", "te" to "క్రిస్మస్ ఈవ్"
            ),
            states = setOf(
                IndianState.GOA, IndianState.KERALA, IndianState.MEGHALAYA,
                IndianState.MIZORAM, IndianState.NAGALAND, IndianState.MANIPUR, IndianState.PUDUCHERRY
            ),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Christian Midnight Vigil & Carols",
            description = "Observed with vibrant midnight church services, Crib displays, and star lanterns across Goa, Kerala, and the North-East.",
            gazetted = false,
            religion = HolidayReligion.CHRISTIAN,
            datesByYear = mapOf(2025 to (12 to 24), 2026 to (12 to 24), 2027 to (12 to 24))
        )
    )
}
