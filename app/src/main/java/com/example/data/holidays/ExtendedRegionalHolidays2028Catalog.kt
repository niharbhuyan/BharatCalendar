package com.example.data.holidays

/**
 * Supplemental regional festival, state foundation day, harvest celebration, and 2028
 * multi-year public holiday catalog ensuring rich coverage across all 28 Indian States
 * and 8 Union Territories with native-script localizations for dynamic language switching.
 */
object ExtendedRegionalHolidays2028Catalog {

    private data class RegionalHolidaySeed(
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

    private val seeds: List<RegionalHolidaySeed> = listOf(
        // --- Andhra Pradesh & Telangana ---
        RegionalHolidaySeed(
            key = "ap_kanuma_festival",
            defaultName = "Kanuma Festival",
            localizedNames = mapOf(
                "te" to "కనుమ పండుగ", "ta" to "காணும் பொங்கல்", "hi" to "कनुमा पर्व",
                "kn" to "ಕನುಮ ಹಬ್ಬ", "or" to "କନୁମା ପର୍ବ"
            ),
            states = setOf(IndianState.ANDHRA_PRADESH, IndianState.TELANGANA),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Telugu Sankranti Cattle & Harvest Thanksgiving",
            description = "Third day of the Makar Sankranti harvest festival in Andhra Pradesh and Telangana honoring farm cattle and community feasts.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (1 to 15), 2026 to (1 to 16), 2027 to (1 to 16), 2028 to (1 to 16))
        ),
        RegionalHolidaySeed(
            key = "ap_formation_day",
            defaultName = "Andhra Pradesh Formation Day",
            localizedNames = mapOf(
                "te" to "ఆంధ్రప్రదేశ్ అవతరణ దినోత్సవం", "hi" to "आंध्र प्रदेश स्थापना दिवस",
                "ta" to "ஆந்திரப் பிரதேச உருவாக்க நாள்", "kn" to "ಆಂಧ್ರಪ್ರದೇಶ ಸಂಸ್ಥಾಪನಾ ದಿನ"
            ),
            states = setOf(IndianState.ANDHRA_PRADESH),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "State Foundation Day",
            description = "Commemorates the linguistic formation of Andhra Pradesh with state ceremonies, cultural awards, and Telugu literary honors.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 1), 2026 to (11 to 1), 2027 to (11 to 1), 2028 to (11 to 1))
        ),
        RegionalHolidaySeed(
            key = "tirumala_brahmotsavam_start",
            defaultName = "Srivari Brahmotsavam (Tirumala)",
            localizedNames = mapOf(
                "te" to "తిరుమల శ్రీవారి బ్రహ్మోత్సవాలు", "ta" to "திருமலை பிரம்மோற்சவம்",
                "kn" to "ತಿರುಮಲ ಬ್ರಹ್ಮೋತ್ಸವ", "hi" to "तिरुमला ब्रह्मोत्सवम"
            ),
            states = setOf(IndianState.ANDHRA_PRADESH, IndianState.TELANGANA, IndianState.TAMIL_NADU),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Tirupati Temple Chariot Processions",
            description = "Annual nine-day grand temple festival at Tirumala Venkateswara Temple celebrating Garuda Seva and sacred chariot processions.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (9 to 24), 2026 to (10 to 13), 2027 to (10 to 2), 2028 to (9 to 20))
        ),

        // --- Tamil Nadu & Puducherry ---
        RegionalHolidaySeed(
            key = "tn_thiruvalluvar_day",
            defaultName = "Thiruvalluvar Day",
            localizedNames = mapOf(
                "ta" to "திருவள்ளுவர் தினம்", "hi" to "तिरुवल्लुवर दिवस",
                "te" to "తిరువள்ளువర్ దినోత్సవం", "ml" to "തിരുവള്ളുവർ ദിനം", "kn" to "ತಿರುವಳ್ಳುವರ್ ದಿನ"
            ),
            states = setOf(IndianState.TAMIL_NADU, IndianState.PUDUCHERRY),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Tamil Literary & Ethical Heritage",
            description = "Honors the classical Tamil poet-philosopher Thiruvalluvar, author of the Tirukkural, observed alongside Pongal celebrations.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (1 to 15), 2026 to (1 to 16), 2027 to (1 to 16), 2028 to (1 to 16))
        ),
        RegionalHolidaySeed(
            key = "tn_aadi_perukku",
            defaultName = "Aadi Perukku (Pathinettam Perukku)",
            localizedNames = mapOf(
                "ta" to "ஆடிப்பெருக்கு", "hi" to "आदि पेरुक्कु", "ml" to "ആടി പെരുക്ക്", "te" to "ఆడి పెరుక్కు"
            ),
            states = setOf(IndianState.TAMIL_NADU, IndianState.PUDUCHERRY),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Kaveri Monsoon River Thanksgiving",
            description = "Celebrated on the 18th day of the Tamil month of Aadi thanking sacred rivers and monsoon rains for agricultural abundance.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (8 to 3), 2026 to (8 to 3), 2027 to (8 to 3), 2028 to (8 to 3))
        ),
        RegionalHolidaySeed(
            key = "tn_karthigai_deepam",
            defaultName = "Karthigai Deepam (Thiruvannamalai)",
            localizedNames = mapOf(
                "ta" to "கார்த்திகை தீபம்", "ml" to "കാർത്തിക വിളക്ക്", "te" to "కార్తీక దీపం",
                "hi" to "कार्तिकै दीपम", "kn" to "ಕಾರ್ತಿಕ ದೀಪ"
            ),
            states = setOf(IndianState.TAMIL_NADU, IndianState.PUDUCHERRY, IndianState.KERALA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Tamil Festival of Sacred Oil Lamps",
            description = "Ancient South Indian festival of light marked by lighting the Maha Deepam atop Arunachala Hill in Thiruvannamalai and agal lamps at homes.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (12 to 4), 2026 to (11 to 24), 2027 to (12 to 13), 2028 to (12 to 1))
        ),

        // --- Bihar & Jharkhand ---
        RegionalHolidaySeed(
            key = "br_bihar_diwas",
            defaultName = "Bihar Diwas (Statehood Day)",
            localizedNames = mapOf(
                "hi" to "बिहार दिवस", "mai" to "बिहार दिवस", "bn" to "বিহার দিবস", "ur" to "بہار دیوس"
            ),
            states = setOf(IndianState.BIHAR),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Bihar State Foundation Day",
            description = "Marks the formation of Bihar state on 22 March 1912 with cultural exhibitions, Madhubani art displays, and public holiday observances.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (3 to 22), 2026 to (3 to 22), 2027 to (3 to 22), 2028 to (3 to 22))
        ),
        RegionalHolidaySeed(
            key = "br_sama_chakeva",
            defaultName = "Sama Chakeva (Mithila Festival)",
            localizedNames = mapOf(
                "hi" to "सामा चकेवा", "mai" to "सामा चकेबा", "bn" to "সামা চকেবা"
            ),
            states = setOf(IndianState.BIHAR, IndianState.JHARKHAND),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Mithila Sibling & Nature Folk Celebration",
            description = "Traditional Mithila winter festival celebrated with handmade terracotta bird figures, folk songs, and Kartika Purnima river immersion.",
            gazetted = false,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (11 to 5), 2026 to (11 to 24), 2027 to (11 to 14), 2028 to (11 to 2))
        ),
        RegionalHolidaySeed(
            key = "jh_sohrai_festival",
            defaultName = "Sohrai Harvest & Tribal Art Festival",
            localizedNames = mapOf(
                "hi" to "सोहराय पर्व", "sat" to "ᱥᱚᱦᱨᱟᱭ ᱯᱚᱨᱚᱵᱽ", "bn" to "সোহরাই উৎসব", "or" to "ସୋହରାଇ ପର୍ବ"
            ),
            states = setOf(IndianState.JHARKHAND, IndianState.BIHAR, IndianState.ODISHA, IndianState.WEST_BENGAL),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Santhal, Munda & Oraon Harvest Festival",
            description = "Revered cattle and harvest festival across Jharkhand celebrated with intricate monochrome Sohrai wall murals and traditional drums.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (10 to 21), 2026 to (11 to 9), 2027 to (10 to 30), 2028 to (10 to 18))
        ),
        RegionalHolidaySeed(
            key = "jh_foundation_day",
            defaultName = "Jharkhand Foundation Day (Birsa Munda Jayanti)",
            localizedNames = mapOf(
                "hi" to "झारखंड स्थापना दिवस (बिरसा मुंडा जयंती)", "sat" to "ᱡᱷᱟᱨᱠᱷᱚᱸᱰ ᱛᱷᱟᱯᱚᱱ ᱢᱟᱦᱟ",
                "bn" to "ঝাড়খণ্ড প্রতিষ্ঠা দিবস", "or" to "ଝାଡ଼ଖଣ୍ଡ ପ୍ରତିଷ୍ଠା ଦିବସ"
            ),
            states = setOf(IndianState.JHARKHAND),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Janjatiya Gaurav Diwas & Statehood Day",
            description = "Celebrates the formation of Jharkhand and honors tribal freedom fighter Bhagwan Birsa Munda across the state.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 15), 2026 to (11 to 15), 2027 to (11 to 15), 2028 to (11 to 15))
        ),
        RegionalHolidaySeed(
            key = "jh_karma_puja",
            defaultName = "Karma Puja (Karam Festival)",
            localizedNames = mapOf(
                "hi" to "करमा पूजा", "sat" to "ᱠᱟᱨᱟᱢ ᱯᱚᱨᱚᱵᱽ", "or" to "କରମା ପୂଜା", "bn" to "করম পূজা"
            ),
            states = setOf(IndianState.JHARKHAND, IndianState.CHHATTISGARH, IndianState.ODISHA, IndianState.ASSAM),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Sacred Karam Tree Harvest & Folk Dance",
            description = "Major harvest thanksgiving festival honoring the Karam tree for prosperity, fertility, and good crops with community dance circles.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (9 to 3), 2026 to (9 to 22), 2027 to (9 to 11), 2028 to (8 to 31))
        ),

        // --- Chhattisgarh ---
        RegionalHolidaySeed(
            key = "cg_hareli_festival",
            defaultName = "Hareli (Agricultural New Year)",
            localizedNames = mapOf(
                "hi" to "हरेली तिहार", "or" to "ହରେଲି ପର୍ବ", "mr" to "हरेली सण"
            ),
            states = setOf(IndianState.CHHATTISGARH),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Chhattisgarh Shravana Farmers' Festival",
            description = "First festival of Chhattisgarh's farming season celebrating lush greenery, neem branches, Gedi stilt walks, and worship of farm tools.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (7 to 24), 2026 to (8 to 12), 2027 to (8 to 2), 2028 to (7 to 22))
        ),
        RegionalHolidaySeed(
            key = "cg_rajyotsava",
            defaultName = "Chhattisgarh Rajyotsava (Statehood Day)",
            localizedNames = mapOf(
                "hi" to "छत्तीसगढ़ राज्योत्सव", "or" to "ଛତିଶଗଡ଼ ରାଜ୍ୟୋତ୍ସବ"
            ),
            states = setOf(IndianState.CHHATTISGARH),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "State Foundation Day",
            description = "Commemorates the formation of Chhattisgarh on 1 November 2000 with folk dance showcases, Bastar crafts, and state honors.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 1), 2026 to (11 to 1), 2027 to (11 to 1), 2028 to (11 to 1))
        ),
        RegionalHolidaySeed(
            key = "cg_pola_festival",
            defaultName = "Pola (Bullock Thanksgiving Festival)",
            localizedNames = mapOf(
                "hi" to "पोला पर्व", "mr" to "बैल पोळा", "or" to "ପୋଲା ପର୍ବ"
            ),
            states = setOf(IndianState.CHHATTISGARH, IndianState.MAHARASHTRA, IndianState.MADHYA_PRADESH),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Rural Agrarian Cattle Honor",
            description = "Farmers bathe, decorate, and worship bullocks with floral garlands and festive offerings celebrating their role in the harvest.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2025 to (8 to 23), 2026 to (9 to 11), 2027 to (8 to 31), 2028 to (8 to 20))
        ),

        // --- Chandigarh, Punjab & Haryana ---
        RegionalHolidaySeed(
            key = "ch_rose_festival",
            defaultName = "Chandigarh Rose Festival",
            localizedNames = mapOf(
                "pa" to "ਚੰਡੀਗੜ੍ਹ ਰੋਜ਼ ਫੈਸਟੀਵਲ", "hi" to "चंडीगढ़ रोज़ फेस्टिवल"
            ),
            states = setOf(IndianState.CHANDIGARH),
            significance = CulturalSignificance.CULTURAL_HERITAGE,
            tradition = "Zakir Hussain Rose Garden Cultural Fair",
            description = "Flagship late-winter floral and folk-music festival celebrating over 1,600 varieties of roses in Chandigarh.",
            gazetted = false,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (2 to 21), 2026 to (2 to 20), 2027 to (2 to 19), 2028 to (2 to 25))
        ),
        RegionalHolidaySeed(
            key = "hr_haryana_day",
            defaultName = "Haryana Day (State Formation Day)",
            localizedNames = mapOf(
                "hi" to "हरियाणा दिवस", "pa" to "ਹਰਿਆਣਾ ਦਿਵਸ"
            ),
            states = setOf(IndianState.HARYANA, IndianState.CHANDIGARH),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Statehood Commemoration",
            description = "Celebrates the formation of Haryana on 1 November 1966 with sports events, folk heritage displays, and civic ceremonies.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 1), 2026 to (11 to 1), 2027 to (11 to 1), 2028 to (11 to 1))
        ),

        // --- Lakshadweep & Kerala ---
        RegionalHolidaySeed(
            key = "ld_formation_day",
            defaultName = "Lakshadweep Formation Day",
            localizedNames = mapOf(
                "ml" to "ലക്ഷദ്വീപ് രൂപീകരണ ദിനം", "hi" to "लक्षद्वीप स्थापना दिवस"
            ),
            states = setOf(IndianState.LAKSHADWEEP),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Union Territory Foundation Day",
            description = "Marks the constitution of Lakshadweep as a Union Territory on 1 November 1956 with island folk dances and boat races.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 1), 2026 to (11 to 1), 2027 to (11 to 1), 2028 to (11 to 1))
        ),
        RegionalHolidaySeed(
            key = "kl_kerala_piravi",
            defaultName = "Kerala Piravi (Kerala Day)",
            localizedNames = mapOf(
                "ml" to "കേരളപ്പിറവി", "ta" to "கேரள பிறவி", "hi" to "केरल पिरावी (केरल दिवस)"
            ),
            states = setOf(IndianState.KERALA, IndianState.LAKSHADWEEP),
            significance = CulturalSignificance.REGIONAL_STATE,
            tradition = "Kerala State Foundation Day",
            description = "Marks the birth of Kerala state on 1 November 1956 with traditional Kasavu attire, Malayalam poetry, and cultural pageants.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2025 to (11 to 1), 2026 to (11 to 1), 2027 to (11 to 1), 2028 to (11 to 1))
        ),

        // --- Fixed & Major Pan-India / Multi-State 2028 Coverage ---
        RegionalHolidaySeed(
            key = "new_years_day",
            defaultName = "New Year's Day",
            localizedNames = mapOf(
                "hi" to "नव वर्ष दिवस", "bn" to "ইংরেজি নববর্ষ", "te" to "నూతన సంవత్సర దినోత్సవం",
                "ta" to "புத்தாண்டு தினம்", "mr" to "नवीन वर्ष दिन", "kn" to "ಹೊಸ ವರ್ಷದ ದಿನ",
                "ml" to "പുതുവത്സര ദിനം", "gu" to "નવું વર્ષ દિવસ", "or" to "ନବ ବର୍ଷ ଦିବସ", "pa" to "ਨਵਾਂ ਸਾਲ ਦਿਵਸ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.NATIONAL,
            tradition = "Gregorian Civic Calendar",
            description = "Celebrated across India as the beginning of the Gregorian calendar year.",
            gazetted = false,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2028 to (1 to 1))
        ),
        RegionalHolidaySeed(
            key = "makar_sankranti_2028",
            defaultName = "Makar Sankranti / Pongal / Uttarayan",
            localizedNames = mapOf(
                "hi" to "मकर संक्रांति", "ta" to "தைப் பொங்கல்", "te" to "మకర సంక్రాంతి",
                "gu" to "ઉત્તરાયણ", "bn" to "মকর সংক্রান্তি", "mr" to "मकर संक्रांत",
                "kn" to "ಮಕರ ಸಂಕ್ರಾಂತಿ", "or" to "ମକର ସଂକ୍ରାନ୍ତି", "ml" to "മകര സംക്രാന്തി", "pa" to "ਮਾਘੀ / ਸੰਗਰਾਂਦ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Solar Transit into Capricorn (Makara)",
            description = "Major pan-India harvest festival marking the Sun's northward journey (Uttarayana).",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2028 to (1 to 15))
        ),
        RegionalHolidaySeed(
            key = "republic_day",
            defaultName = "Republic Day",
            localizedNames = mapOf(
                "hi" to "गणतंत्र दिवस", "bn" to "প্রজাতন্ত্র দিবস", "te" to "గణతంత్ర దినోత్సవం",
                "ta" to "குடியரசு தினம்", "mr" to "प्रजासत्ताक दिन", "kn" to "ಗಣರಾಜ್ಯೋತ್ಸವ",
                "ml" to "റിപ്പബ്ലിക് ദിനം", "gu" to "પ્રજાસત્તાક દિવસ", "or" to "ଗଣତନ୍ତ୍ର ଦିବସ", "pa" to "ਗਣਤੰਤਰ ਦਿਵਸ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.NATIONAL,
            tradition = "National Gazetted Holiday",
            description = "Commemorates the adoption of the Constitution of India on 26 January 1950.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2028 to (1 to 26))
        ),
        RegionalHolidaySeed(
            key = "maha_shivaratri_2028",
            defaultName = "Maha Shivaratri",
            localizedNames = mapOf(
                "hi" to "महाशिवरात्रि", "bn" to "মহা শিবরাত্রি", "te" to "మహా శివరాత్రి",
                "ta" to "மகா சிவராத்திரி", "mr" to "महाशिवरात्री", "kn" to "ಮಹಾ ಶಿವರಾತ್ರಿ",
                "ml" to "മഹാശിവരാത്രി", "gu" to "મહાશિવરાત્રી", "or" to "ମହାଶିବରାତ୍ରି", "pa" to "ਮਹਾਂ ਸ਼ਿਵਰਾਤਰੀ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Sacred Night of Lord Shiva",
            description = "Night-long fast, vigil, and Rudrabhishek worshipping Lord Shiva across India.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2028 to (2 to 23))
        ),
        RegionalHolidaySeed(
            key = "holi_2028",
            defaultName = "Holi (Festival of Colors)",
            localizedNames = mapOf(
                "hi" to "होली", "bn" to "দোলযাত্রা / হোলি", "mr" to "होळी", "gu" to "હોળી",
                "pa" to "ਹੋਲੀ", "or" to "ଦୋଳ ପୂର୍ଣ୍ଣିମା / ହୋଲି", "te" to "హోలీ", "kn" to "ಹೋಳಿ", "ta" to "ஹோலி"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Spring Festival of Colors",
            description = "Joyful festival celebrating spring, harmony, and the triumph of devotion over adversity.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2028 to (3 to 11))
        ),
        RegionalHolidaySeed(
            key = "ugadi_gudi_padwa_2028",
            defaultName = "Ugadi / Gudi Padwa (Lunar New Year)",
            localizedNames = mapOf(
                "te" to "ఉగాది", "kn" to "ಯುಗಾದಿ", "mr" to "गुढीपाडवा", "hi" to "गुड़ी पड़वा / उगादि",
                "kok" to "संसार पाडवो"
            ),
            states = setOf(
                IndianState.ANDHRA_PRADESH, IndianState.TELANGANA, IndianState.KARNATAKA,
                IndianState.MAHARASHTRA, IndianState.GOA
            ),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Chaitra Shukla Pratipada New Year",
            description = "Traditional lunar New Year observed with Gudi banners, neem-jaggery Pachadi, and Panchangam Shravanam.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2028 to (3 to 27))
        ),
        RegionalHolidaySeed(
            key = "rama_navami_2028",
            defaultName = "Sri Rama Navami",
            localizedNames = mapOf(
                "hi" to "राम नवमी", "te" to "శ్రీ రామ నవమి", "ta" to "ஸ்ரீ ராம நவமி",
                "kn" to "ಶ್ರೀ ರಾಮ ನವಮಿ", "mr" to "राम नवमी", "bn" to "রাম নবমী", "or" to "ଶ୍ରୀରାମ ନବମୀ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Birth Anniversary of Lord Rama",
            description = "Marks the birth of Sri Rama on Chaitra Shukla Navami with temple recitations and Panakam prasad.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2028 to (4 to 3))
        ),
        RegionalHolidaySeed(
            key = "solar_new_year_2028",
            defaultName = "Pohela Boishakh / Vishu / Puthandu / Vaisakhi",
            localizedNames = mapOf(
                "bn" to "পহেলা বৈশাখ", "ml" to "വിഷു", "ta" to "புத்தாண்டு",
                "pa" to "ਵਿਸਾਖੀ", "or" to "ପଣା ସଂକ୍ରାନ୍ତି", "as" to "ব'হাগ বিহু", "hi" to "वैशाखी / मेष संक्रांति"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Indian Solar New Year (Mesha Sankranti)",
            description = "Pan-India solar New Year and spring harvest celebration across Bengal, Kerala, Tamil Nadu, Punjab, Odisha, and Assam.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2028 to (4 to 14))
        ),
        RegionalHolidaySeed(
            key = "ambedkar_jayanti",
            defaultName = "Dr. B.R. Ambedkar Jayanti",
            localizedNames = mapOf(
                "hi" to "डॉ. आंबेडकर जयंती", "mr" to "आंबेडकर जयंती", "ta" to "அம்பேத்கர் ஜெயந்தி",
                "te" to "అంబేద్కర్ జయంతి", "bn" to "আম্বেদকর জয়ন্তী", "kn" to "ಅಂಬೇಡ್ಕರ್ ಜಯಂತಿ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.NATIONAL,
            tradition = "National Civic Commemoration",
            description = "Honors the chief architect of the Indian Constitution, Bharat Ratna Dr. B.R. Ambedkar.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2028 to (4 to 14))
        ),
        RegionalHolidaySeed(
            key = "good_friday_2028",
            defaultName = "Good Friday",
            localizedNames = mapOf(
                "hi" to "गुड फ्राइडे", "ml" to "ദുഃഖവെള്ളി", "ta" to "புனித வெள்ளி",
                "te" to "గుడ్ ఫ్రైడే", "bn" to "গুড ফ্রাইডে", "mr" to "गुड फ्रायडे"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Christian Holy Week Observance",
            description = "Solemn Christian observance commemorating the crucifixion of Jesus Christ.",
            gazetted = true,
            religion = HolidayReligion.CHRISTIAN,
            datesByYear = mapOf(2028 to (4 to 14))
        ),
        RegionalHolidaySeed(
            key = "may_day",
            defaultName = "International Workers' Day / Maharashtra & Gujarat Day",
            localizedNames = mapOf(
                "mr" to "महाराष्ट्र दिन", "gu" to "ગુજરાત દિવસ", "hi" to "मज़दूर दिवस",
                "ta" to "மே தினம்", "te" to "మే డే", "ml" to "മെയ് ദിനം", "bn" to "মে দিবস"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.NATIONAL,
            tradition = "Labour & Statehood Day",
            description = "Observed nationwide as Labour Day and celebrated as Foundation Day in Maharashtra and Gujarat.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2028 to (5 to 1))
        ),
        RegionalHolidaySeed(
            key = "independence_day",
            defaultName = "Independence Day",
            localizedNames = mapOf(
                "hi" to "स्वतंत्रता दिवस", "bn" to "স্বাধীনতা দিবস", "te" to "స్వాతంత్ర్య దినోత్సవం",
                "ta" to "சுதந்திர தினம்", "mr" to "स्वातंत्र्य दिन", "kn" to "ಸ್ವಾತಂತ್ರ್ಯ ದಿನಾಚರಣೆ",
                "ml" to "സ്വാതന്ത്ര്യ ദിനം", "gu" to "સ્વાતંત્ર્ય દિવસ", "or" to "ସ୍ୱାଧୀନତା ଦିବସ", "pa" to "ਆਜ਼ਾਦੀ ਦਿਵਸ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.NATIONAL,
            tradition = "National Gazetted Holiday",
            description = "Celebrates India's independence on 15 August 1947 with flag hoisting and patriotic ceremonies.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2028 to (8 to 15))
        ),
        RegionalHolidaySeed(
            key = "ganesh_chaturthi_2028",
            defaultName = "Ganesh Chaturthi (Vinayaka Chaturthi)",
            localizedNames = mapOf(
                "mr" to "गणेश चतुर्थी", "hi" to "गणेश चतुर्थी", "te" to "వినాయక చవితి",
                "ta" to "விநாயகர் சதுர்த்தி", "kn" to "ಗಣೇಶ ಚತುರ್ಥಿ", "gu" to "ગણેશ ચતુર્થી", "or" to "ଗଣେଶ ପୂଜା"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Birth of Lord Ganesha",
            description = "Celebrated across India with clay Ganesha idols, modak offerings, and vibrant community pandals.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2028 to (8 to 23))
        ),
        RegionalHolidaySeed(
            key = "onam_2028",
            defaultName = "Thiruvonam (Onam)",
            localizedNames = mapOf(
                "ml" to "തിരുവോണം", "ta" to "ஓணம்", "hi" to "ओणम", "kn" to "ಓಣಂ", "te" to "ఓణం"
            ),
            states = setOf(IndianState.KERALA, IndianState.LAKSHADWEEP, IndianState.TAMIL_NADU, IndianState.PUDUCHERRY),
            significance = CulturalSignificance.HARVEST_SEASONAL,
            tradition = "Kerala State Harvest Festival",
            description = "Kerala's flagship harvest celebration featuring Pookkalam flower carpets, Onasadya feast, and Vallam Kali boat races.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2028 to (9 to 2))
        ),
        RegionalHolidaySeed(
            key = "dussehra_2028",
            defaultName = "Dussehra (Vijaya Dashami)",
            localizedNames = mapOf(
                "hi" to "दशहरा (विजयादशमी)", "bn" to "বিজয়া দশমী", "mr" to "दसरा",
                "kn" to "ಮೈಸೂರು ದಸರಾ", "te" to "దసరా", "ta" to "விஜயதசமி", "or" to "ଦଶହରା"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Victory of Righteousness",
            description = "Culmination of Navratri and Durga Puja celebrating the triumph of good over evil.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2028 to (9 to 27))
        ),
        RegionalHolidaySeed(
            key = "gandhi_jayanti",
            defaultName = "Mahatma Gandhi Jayanti",
            localizedNames = mapOf(
                "hi" to "गांधी जयंती", "gu" to "ગાંધી જયંતિ", "bn" to "গান্ধী জয়ন্তী",
                "te" to "గాంధీ జయంతి", "ta" to "காந்தி ஜெயந்தி", "mr" to "गांधी जयंती",
                "kn" to "ಗಾಂಧಿ ಜಯಂತಿ", "ml" to "ഗാന്ധി ജയന്തി", "or" to "ଗାନ୍ଧୀ ଜୟନ୍ତୀ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.NATIONAL,
            tradition = "National Gazetted Holiday",
            description = "Honors the birth anniversary of Mahatma Gandhi and the International Day of Non-Violence.",
            gazetted = true,
            religion = HolidayReligion.CIVIC_CULTURAL,
            datesByYear = mapOf(2028 to (10 to 2))
        ),
        RegionalHolidaySeed(
            key = "diwali_2028",
            defaultName = "Diwali (Deepavali)",
            localizedNames = mapOf(
                "hi" to "दीपावली", "bn" to "দীপাবলি / কালীপূজা", "te" to "దీపావళి",
                "ta" to "தீபாவளி", "mr" to "दिवाळी", "gu" to "દિવાળી",
                "kn" to "ದೀಪಾವಳಿ", "ml" to "ദീപാവലി", "or" to "ଦୀପାବଳି", "pa" to "ਦੀਵਾਲੀ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Pan-India Festival of Lights",
            description = "India's grand festival of lights celebrated with earthen diyas, rangoli, Lakshmi Puja, and Kali Puja.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2028 to (10 to 17))
        ),
        RegionalHolidaySeed(
            key = "chhath_puja_2028",
            defaultName = "Chhath Puja (Sandhya Arghya)",
            localizedNames = mapOf(
                "hi" to "छठ पूजा", "mai" to "छठि पूजा", "bn" to "ছট পূজা", "ne" to "छठ पर्व"
            ),
            states = setOf(IndianState.BIHAR, IndianState.JHARKHAND, IndianState.UTTAR_PRADESH, IndianState.DELHI, IndianState.WEST_BENGAL),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Vedic Sun God & Chhathi Maiya Worship",
            description = "Four-day austere fast offering Arghya to the setting and rising Sun at sacred riverbanks.",
            gazetted = true,
            religion = HolidayReligion.HINDU,
            datesByYear = mapOf(2028 to (10 to 23))
        ),
        RegionalHolidaySeed(
            key = "guru_nanak_jayanti_2028",
            defaultName = "Guru Nanak Jayanti (Gurpurab)",
            localizedNames = mapOf(
                "pa" to "ਗੁਰੂ ਨਾਨਕ ਦੇਵ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ", "hi" to "गुरु नानक जयंती",
                "bn" to "গুরু নানক জয়ন্তী", "mr" to "गुरु नानक जयंती", "ta" to "குரு நானக் ஜெயந்தி"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Sikh Prakash Purab",
            description = "Celebrates the birth anniversary of Sri Guru Nanak Dev Ji with Nagar Kirtans, Akhand Path, and Langar.",
            gazetted = true,
            religion = HolidayReligion.SIKH,
            datesByYear = mapOf(2028 to (11 to 2))
        ),
        RegionalHolidaySeed(
            key = "christmas",
            defaultName = "Christmas",
            localizedNames = mapOf(
                "hi" to "क्रिसमस", "bn" to "বড়দিন", "te" to "క్రిస్మస్",
                "mr" to "नाताळ", "ta" to "கிறிஸ்துமஸ்", "gu" to "નાતાલ",
                "kn" to "ಕ್ರಿಸ್‌ಮಸ್", "or" to "ବଡ଼ଦିନ", "ml" to "ക്രിസ്മസ്", "pa" to "ਕ੍ਰਿਸਮਸ"
            ),
            states = setOf(IndianState.ALL_INDIA),
            significance = CulturalSignificance.RELIGIOUS,
            tradition = "Christian Festival",
            description = "Celebrated nationwide with midnight church services, carols, stars, and festive gatherings.",
            gazetted = true,
            religion = HolidayReligion.CHRISTIAN,
            datesByYear = mapOf(2028 to (12 to 25))
        )
    )

    val records: List<HolidayRecord> by lazy {
        seeds.flatMap { seed ->
            seed.datesByYear.map { (yr, md) ->
                HolidayRecord(
                    id = "${seed.key}_$yr",
                    year = yr,
                    month = md.first,
                    day = md.second,
                    defaultName = seed.defaultName,
                    localizedNames = seed.localizedNames,
                    states = seed.states,
                    significance = seed.significance,
                    tradition = seed.tradition,
                    description = seed.description,
                    gazetted = seed.gazetted,
                    religion = seed.religion,
                    isLiveFetched = false
                )
            }
        }
    }
}
