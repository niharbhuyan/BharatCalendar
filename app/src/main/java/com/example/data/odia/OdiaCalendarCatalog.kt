package com.example.data.odia

import java.util.Calendar

/**
 * Complete 8-edition Odia Panjika catalog (2025–2027) covering Kohinoor, Shree Jagannath,
 * Biraja, Radharaman, Bhagyadeep, Utkal Panchanga (Samanta), Khadiratna, and Odisha Government
 * Calendar observances, all 12 Sankrantis, Ekadashis, Bratas, Oshas, and Srimandira Yatras.
 */
object OdiaCalendarCatalog {

    private val ALL_EDITIONS = OdiaPanjikaEdition.entries.toSet()
    private val PANJIKA_TRADITIONAL = setOf(
        OdiaPanjikaEdition.KOHINOOR,
        OdiaPanjikaEdition.JAGANNATH,
        OdiaPanjikaEdition.BIRAJA,
        OdiaPanjikaEdition.RADHARAMAN,
        OdiaPanjikaEdition.BHAGYADEEP,
        OdiaPanjikaEdition.UTKAL_PANCHANGA,
        OdiaPanjikaEdition.KHADIRATNA
    )

    val twelveSankrantis: List<OdiaSankrantiMonthInfo> = listOf(
        OdiaSankrantiMonthInfo(1, "Mesha (Aries)", "ମେଷ", "ବୈଶାଖ (Baisakha)", "ପଣା / ମହାବିଷୁବ ସଂକ୍ରାନ୍ତି", "Apr 13–14", "Odia New Year, Bela Pana & new Panjika launch"),
        OdiaSankrantiMonthInfo(2, "Vrishabha (Taurus)", "ବୃଷ", "ଜ୍ୟେଷ୍ଠ (Jyeshtha)", "ବୃଷ ସଂକ୍ରାନ୍ତି", "May 14–15", "Summer solstice buildup & Savitri Brata preparation"),
        OdiaSankrantiMonthInfo(3, "Mithuna (Gemini)", "ମିଥୁନ", "ଆଷାଢ଼ (Ashadha)", "ରଜ ସଂକ୍ରାନ୍ତି", "Jun 14–15", "Raja Parba, monsoon arrival & Basumati Puja"),
        OdiaSankrantiMonthInfo(4, "Karkata (Cancer)", "କର୍କଟ", "ଶ୍ରାବଣ (Shravana)", "କର୍କଟ / ଚିତଉ ସଂକ୍ରାନ୍ତି", "Jul 16–17", "Dakshinayana begins; Srimandira Dakshinayana Niti"),
        OdiaSankrantiMonthInfo(5, "Simha (Leo)", "ସିଂହ", "ଭାଦ୍ରବ (Bhadraba)", "ସିଂହ ସଂକ୍ରାନ୍ତି", "Aug 16–17", "Khudurukuni & agricultural transplantation rituals"),
        OdiaSankrantiMonthInfo(6, "Kanya (Virgo)", "କନ୍ୟା", "ଆଶ୍ୱିନ (Ashwina)", "କନ୍ୟା / ବିଶ୍ୱକର୍ମା ସଂକ୍ରାନ୍ତି", "Sep 16–17", "Biswakarma Puja, Mahalaya & Shakti Aradhana"),
        OdiaSankrantiMonthInfo(7, "Tula (Libra)", "ତୁଳା", "କାର୍ତ୍ତିକ (Kartika)", "ଗର୍ଭଣା ସଂକ୍ରାନ୍ତି", "Oct 17–18", "Garbhana Sankranti paddy-ear worship & Kartika Habisha"),
        OdiaSankrantiMonthInfo(8, "Vrishchika (Scorpio)", "ବିଛା", "ମାର୍ଗଶିର (Margashira)", "ବିଛା ସଂକ୍ରାନ୍ତି", "Nov 16–17", "Margashira Lakshmi Manabasa Gurubara & new harvest"),
        OdiaSankrantiMonthInfo(9, "Dhanu (Sagittarius)", "ଧନୁ", "ପୌଷ (Pausha)", "ଧନୁ ସଂକ୍ରାନ୍ତି", "Dec 15–16", "Pahili Bhoga at Puri Srimandira & Dhanu Muan"),
        OdiaSankrantiMonthInfo(10, "Makara (Capricorn)", "ମକର", "ମାଘ (Magha)", "ମକର ସଂକ୍ରାନ୍ତି", "Jan 14–15", "Uttarayana begins; Makara Chaula & kite flying"),
        OdiaSankrantiMonthInfo(11, "Kumbha (Aquarius)", "କୁମ୍ଭ", "ଫାଲ୍ଗୁନ (Phalguna)", "କୁମ୍ଭ ସଂକ୍ରାନ୍ତି", "Feb 12–13", "Maha Shivaratri Jagar & spring Dola preparations"),
        OdiaSankrantiMonthInfo(12, "Meena (Pisces)", "ମୀନ", "ଚୈତ୍ର (Chaitra)", "ମୀନ ସଂକ୍ରାନ୍ତି", "Mar 14–15", "Chaitra Mangalabara Maa Mangala Puja & Ashokastami")
    )

    private data class OdiaTemplate(
        val key: String,
        val englishName: String,
        val odiaName: String,
        val odiaMasa: String,
        val category: OdiaFestivalCategory,
        val editions: Set<OdiaPanjikaEdition>,
        val ritualNote: String,
        val timingNote: String,
        val gazetted: Boolean,
        val datesByYear: Map<Int, Pair<Int, Int>>
    )

    private val templates: List<OdiaTemplate> = listOf(
        OdiaTemplate(
            key = "samba_dashami",
            englishName = "Samba Dashami",
            odiaName = "ଶାମ୍ବ ଦଶମୀ",
            odiaMasa = "ପୌଷ (Pausha)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = PANJIKA_TRADITIONAL,
            ritualNote = "Sun worship across Odisha households with sunrise Khichdi, Ghanta Tarkari, Pitha, and Ghadaghadi offering.",
            timingNote = "Pausha Shukla Dashami · Surya Arghya at Arunodaya (sunrise)",
            gazetted = false,
            datesByYear = mapOf(2025 to (1 to 9), 2026 to (1 to 14), 2027 to (1 to 17))
        ),
        OdiaTemplate(
            key = "makar_sankranti_odia",
            englishName = "Makar Sankranti (Uttarayana)",
            odiaName = "ମକର ସଂକ୍ରାନ୍ତି",
            odiaMasa = "ମାଘ (Magha)",
            category = OdiaFestivalCategory.SANKRANTI,
            editions = ALL_EDITIONS,
            ritualNote = "Makara Chaula offering in Srimandira & Odisha homes marking Sun's Makara Rashi transit.",
            timingNote = "Makara Samkramana · Punya Kala sunrise to noon",
            gazetted = true,
            datesByYear = mapOf(2025 to (1 to 14), 2026 to (1 to 14), 2027 to (1 to 14))
        ),
        OdiaTemplate(
            key = "netaji_jayanti_odisha",
            englishName = "Netaji Subhas Chandra Bose Jayanti",
            odiaName = "ନେତାଜୀ ସୁଭାଷ ଚନ୍ଦ୍ର ବୋଷ ଜୟନ୍ତୀ",
            odiaMasa = "ମାଘ (Magha)",
            category = OdiaFestivalCategory.REGIONAL_HARVEST,
            editions = setOf(OdiaPanjikaEdition.ODISHA_GOVT, OdiaPanjikaEdition.BHAGYADEEP, OdiaPanjikaEdition.KOHINOOR),
            ritualNote = "State commemoration at Janakinath Bhawan, Odia Bazar, Cuttack & Veer Surendra Sai Jayanti.",
            timingNote = "23 January · Odisha Govt Public Holiday",
            gazetted = true,
            datesByYear = mapOf(2025 to (1 to 23), 2026 to (1 to 23), 2027 to (1 to 23))
        ),
        OdiaTemplate(
            key = "basanta_panchami_odia",
            englishName = "Basanta Panchami / Saraswati Puja",
            odiaName = "ବସନ୍ତ ପଞ୍ଚମୀ (ସରସ୍ୱତୀ ପୂଜା)",
            odiaMasa = "ମାଘ (Magha)",
            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
            editions = ALL_EDITIONS,
            ritualNote = "Ratha wood consecration (Ratha Katha Anukula) at Puri & Saraswati Puja across Odisha schools.",
            timingNote = "Magha Shukla Panchami · Purvahna Puja Muhurat",
            gazetted = true,
            datesByYear = mapOf(2025 to (2 to 2), 2026 to (1 to 23), 2027 to (2 to 11))
        ),
        OdiaTemplate(
            key = "magha_saptami",
            englishName = "Magha Saptami (Chandrabhaga)",
            odiaName = "ମାଘ ସପ୍ତମୀ (ଚନ୍ଦ୍ରଭାଗା ବୁଡ଼)",
            odiaMasa = "ମାଘ (Magha)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = PANJIKA_TRADITIONAL,
            ritualNote = "Sacred sunrise dip at Chandrabhaga near Konark Sun Temple celebrating Surya Aradhana.",
            timingNote = "Magha Shukla Saptami · Arunodaya Snana",
            gazetted = false,
            datesByYear = mapOf(2025 to (2 to 4), 2026 to (1 to 25), 2027 to (2 to 13))
        ),
        OdiaTemplate(
            key = "agira_purnima",
            englishName = "Agira Purnima (Magha Purnima)",
            odiaName = "ଅଗିରା ପୂର୍ଣ୍ଣିମା (ମାଘ ପୂର୍ଣ୍ଣିମା)",
            odiaMasa = "ମାଘ (Magha)",
            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
            editions = setOf(OdiaPanjikaEdition.KOHINOOR, OdiaPanjikaEdition.BIRAJA, OdiaPanjikaEdition.RADHARAMAN, OdiaPanjikaEdition.KHADIRATNA),
            ritualNote = "Rural Odisha ceremonial bonfires (Agira Poda) predicting monsoon direction & good harvest.",
            timingNote = "Magha Purnima · Evening Agni Puja",
            gazetted = false,
            datesByYear = mapOf(2025 to (2 to 12), 2026 to (2 to 1), 2027 to (2 to 20))
        ),
        OdiaTemplate(
            key = "jagar_maha_shivaratri",
            englishName = "Maha Shivaratri (Jagar)",
            odiaName = "ମହା ଶିବରାତ୍ରି (ଜାଗର)",
            odiaMasa = "ଫାଲ୍ଗୁନ (Phalguna)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = ALL_EDITIONS,
            ritualNote = "Mahadeepa raised atop Lingaraj, Lokanath, Dhabaleswar, and Kapilash Shiva temples at midnight.",
            timingNote = "Phalguna Krishna Chaturdashi · Nishitha Kaal Mahadeepa",
            gazetted = true,
            datesByYear = mapOf(2025 to (2 to 26), 2026 to (2 to 15), 2027 to (3 to 6))
        ),
        OdiaTemplate(
            key = "dola_purnima",
            englishName = "Dola Purnima (Panjika Pathana)",
            odiaName = "ଦୋଳ ପୂର୍ଣ୍ଣିମା",
            odiaMasa = "ଫାଲ୍ଗୁନ (Phalguna)",
            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
            editions = ALL_EDITIONS,
            ritualNote = "Formal reading of the new Odia Panjika before Dolagovinda and vibrant Dola Melana processions.",
            timingNote = "Phalguna Purnima · Chacheri Besha & Melana",
            gazetted = true,
            datesByYear = mapOf(2025 to (3 to 14), 2026 to (3 to 3), 2027 to (3 to 22))
        ),
        OdiaTemplate(
            key = "chaitra_mangalabara",
            englishName = "Chaitra Mangalabara (Maa Mangala Puja)",
            odiaName = "ଚୈତ୍ର ମଙ୍ଗଳବାର ଓଷା",
            odiaMasa = "ଚୈତ୍ର (Chaitra)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = setOf(OdiaPanjikaEdition.KOHINOOR, OdiaPanjikaEdition.BIRAJA, OdiaPanjikaEdition.JAGANNATH, OdiaPanjikaEdition.KHADIRATNA),
            ritualNote = "Tuesdays of Chaitra devoted to Maa Mangala of Kakatpur & Maa Biraja across Odisha.",
            timingNote = "First Chaitra Tuesday · Dawn Kalasha Sthapana",
            gazetted = false,
            datesByYear = mapOf(2025 to (3 to 18), 2026 to (3 to 17), 2027 to (3 to 23))
        ),
        OdiaTemplate(
            key = "utkal_divas",
            englishName = "Utkal Divas (Odisha Foundation Day)",
            odiaName = "ଉତ୍କଳ ଦିବସ",
            odiaMasa = "ଚୈତ୍ର (Chaitra)",
            category = OdiaFestivalCategory.REGIONAL_HARVEST,
            editions = setOf(OdiaPanjikaEdition.ODISHA_GOVT, OdiaPanjikaEdition.BHAGYADEEP, OdiaPanjikaEdition.KOHINOOR, OdiaPanjikaEdition.UTKAL_PANCHANGA),
            ritualNote = "Celebrates formation of Odisha as India's first linguistic state on 1 April 1936.",
            timingNote = "1 April · Official Odisha State Holiday",
            gazetted = true,
            datesByYear = mapOf(2025 to (4 to 1), 2026 to (4 to 1), 2027 to (4 to 1))
        ),
        OdiaTemplate(
            key = "ashokastami",
            englishName = "Ashokastami (Rukuna Rath Yatra)",
            odiaName = "ଅଶୋକାଷ୍ଟମୀ (ରୁକୁଣା ରଥ)",
            odiaMasa = "ଚୈତ୍ର (Chaitra)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = PANJIKA_TRADITIONAL,
            ritualNote = "Lord Lingaraj's Rukuna Rath Yatra in Old Bhubaneswar ('Analeuta' chariot).",
            timingNote = "Chaitra Shukla Ashtami · 8 Ashoka buds ritual & afternoon Ratha",
            gazetted = false,
            datesByYear = mapOf(2025 to (4 to 5), 2026 to (3 to 26), 2027 to (4 to 14))
        ),
        OdiaTemplate(
            key = "shrirama_navami_odia",
            englishName = "Shree Rama Navami",
            odiaName = "ଶ୍ରୀରାମ ନବମୀ",
            odiaMasa = "ଚୈତ୍ର (Chaitra)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = ALL_EDITIONS,
            ritualNote = "Ramajanma Niti in Puri Srimandira and commencement of Sahi Jatra in Puri.",
            timingNote = "Chaitra Shukla Navami · Madhyahna Janma Niti",
            gazetted = true,
            datesByYear = mapOf(2025 to (4 to 6), 2026 to (3 to 27), 2027 to (4 to 15))
        ),
        OdiaTemplate(
            key = "pana_sankranti",
            englishName = "Pana Sankranti / Maha Vishuba Sankranti (Odia New Year)",
            odiaName = "ପଣା ସଂକ୍ରାନ୍ତି (ଓଡ଼ିଆ ନବବର୍ଷ)",
            odiaMasa = "ବୈଶାଖ (Baisakha)",
            category = OdiaFestivalCategory.SANKRANTI,
            editions = ALL_EDITIONS,
            ritualNote = "Odia New Year when every Odia Panjika begins its annual Sakabda cycle; Bela Pana, Chhatua & Hanuman Jayanti.",
            timingNote = "Mesha Samkramana · Basundhara Theki hung over Tulasi",
            gazetted = true,
            datesByYear = mapOf(2025 to (4 to 14), 2026 to (4 to 14), 2027 to (4 to 14))
        ),
        OdiaTemplate(
            key = "akshaya_tritiya_odia",
            englishName = "Akshaya Tritiya (Chandan Yatra & Akhimuthi)",
            odiaName = "ଅକ୍ଷୟ ତୃତୀୟା (ଚନ୍ଦନ ଯାତ୍ରା ଓ ଅଖିମୁଠି)",
            odiaMasa = "ବୈଶାଖ (Baisakha)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = PANJIKA_TRADITIONAL,
            ritualNote = "42-day Chandan Yatra & Ratha construction Anukula in Puri; farmers sow Akhimuthi ceremonial paddy seeds.",
            timingNote = "Baisakha Shukla Tritiya · Sarvadina Shubha Muhurat",
            gazetted = false,
            datesByYear = mapOf(2025 to (4 to 30), 2026 to (4 to 19), 2027 to (5 to 8))
        ),
        OdiaTemplate(
            key = "nrusimha_janma",
            englishName = "Nrusimha Chaturdashi (Baisakha)",
            odiaName = "ନୃସିଂହ ଚତୁର୍ଦଶୀ",
            odiaMasa = "ବୈଶାଖ (Baisakha)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = setOf(OdiaPanjikaEdition.JAGANNATH, OdiaPanjikaEdition.KHADIRATNA, OdiaPanjikaEdition.KOHINOOR),
            ritualNote = "Srimandira Nrusimha Janma ritual & Mukti Mandap observance.",
            timingNote = "Baisakha Shukla Chaturdashi · Sayahna Niti",
            gazetted = false,
            datesByYear = mapOf(2025 to (5 to 11), 2026 to (5 to 1), 2027 to (5 to 20))
        ),
        OdiaTemplate(
            key = "savitri_brata",
            englishName = "Savitri Brata (Jyeshtha Amavasya)",
            odiaName = "ସାବିତ୍ରୀ ବ୍ରତ",
            odiaMasa = "ଜ୍ୟେଷ୍ଠ (Jyeshtha)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = ALL_EDITIONS,
            ritualNote = "Married Odia women observe fasting on Jyeshtha Amavasya with ripe mango, jackfruit, palm fruit & Savitri Katha.",
            timingNote = "Jyeshtha Amavasya · Morning Puja & Savitri Brata Katha",
            gazetted = false,
            datesByYear = mapOf(2025 to (5 to 26), 2026 to (5 to 16), 2027 to (6 to 4))
        ),
        OdiaTemplate(
            key = "shitala_shashthi",
            englishName = "Shitala Shashthi (Sambalpur)",
            odiaName = "ଶୀତଳ ଷଷ୍ଠୀ (ଶିବ ବିବାହ)",
            odiaMasa = "ଜ୍ୟେଷ୍ଠ (Jyeshtha)",
            category = OdiaFestivalCategory.REGIONAL_HARVEST,
            editions = setOf(OdiaPanjikaEdition.KOHINOOR, OdiaPanjikaEdition.BHAGYADEEP, OdiaPanjikaEdition.RADHARAMAN),
            ritualNote = "Iconic divine marriage carnival of Lord Shiva and Maa Parvati in Sambalpur & Western Odisha.",
            timingNote = "Jyeshtha Shukla Shashthi · Night Shiva-Parvati Vivaha",
            gazetted = false,
            datesByYear = mapOf(2025 to (6 to 1), 2026 to (6 to 20), 2027 to (6 to 10))
        ),
        OdiaTemplate(
            key = "snana_purnima",
            englishName = "Debasnana Purnima (Hathi Besha)",
            odiaName = "ସ୍ନାନ ପୂର୍ଣ୍ଣିମା (ହାତୀ ବେଶ)",
            odiaMasa = "ଜ୍ୟେଷ୍ଠ (Jyeshtha)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = ALL_EDITIONS,
            ritualNote = "Sacred 108-pitcher ceremonial bath at Snana Bedi followed by Gajanana (Hathi) Besha & 15-day Anasara.",
            timingNote = "Jyeshtha Purnima · Morning Snana & Afternoon Hathi Besha",
            gazetted = false,
            datesByYear = mapOf(2025 to (6 to 11), 2026 to (5 to 31), 2027 to (6 to 19))
        ),
        OdiaTemplate(
            key = "pahili_raja",
            englishName = "Pahili Raja (Raja Parba Day 1)",
            odiaName = "ପହିଲି ରଜ",
            odiaMasa = "ଆଷାଢ଼ (Ashadha)",
            category = OdiaFestivalCategory.REGIONAL_HARVEST,
            editions = ALL_EDITIONS,
            ritualNote = "Opening day of Odisha's iconic 3-day festival celebrating womanhood, Poda Pitha, Raja Pana & bamboo swings.",
            timingNote = "Day preceding Mithuna Sankranti",
            gazetted = true,
            datesByYear = mapOf(2025 to (6 to 14), 2026 to (6 to 14), 2027 to (6 to 14))
        ),
        OdiaTemplate(
            key = "raja_sankranti",
            englishName = "Raja Sankranti (Mithuna Sankranti)",
            odiaName = "ରଜ ସଂକ୍ରାନ୍ତି (ମିଥୁନ ସଂକ୍ରାନ୍ତି)",
            odiaMasa = "ଆଷାଢ଼ (Ashadha)",
            category = OdiaFestivalCategory.SANKRANTI,
            editions = ALL_EDITIONS,
            ritualNote = "Solar transit into Mithuna Rashi; primary state holiday of Raja Parba followed by Bhuim Dahan & Basumati Snana.",
            timingNote = "Mithuna Samkramana · Day 2 of Raja Parba",
            gazetted = true,
            datesByYear = mapOf(2025 to (6 to 15), 2026 to (6 to 15), 2027 to (6 to 15))
        ),
        OdiaTemplate(
            key = "devashayani_ekadashi_odia",
            englishName = "Harishayana Ekadashi (Bada Ekadashi)",
            odiaName = "ହରିଶୟନ ଏକାଦଶୀ",
            odiaMasa = "ଆଷାଢ଼ (Ashadha)",
            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
            editions = setOf(OdiaPanjikaEdition.JAGANNATH, OdiaPanjikaEdition.KHADIRATNA, OdiaPanjikaEdition.KOHINOOR, OdiaPanjikaEdition.RADHARAMAN),
            ritualNote = "Marks start of Chaturmasya in Odisha Vaishnava & Srimandira tradition (around Bahuda / Suna Besha).",
            timingNote = "Ashadha Shukla Ekadashi · Next-day Dwadashi Parana",
            gazetted = false,
            datesByYear = mapOf(2025 to (7 to 6), 2026 to (7 to 25), 2027 to (7 to 14))
        ),
        OdiaTemplate(
            key = "rath_yatra_odia",
            englishName = "Rath Yatra (Gundicha Jatra)",
            odiaName = "ରଥଯାତ୍ରା (ଗୁଣ୍ଡିଚା ଯାତ୍ରା)",
            odiaMasa = "ଆଷାଢ଼ (Ashadha)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = ALL_EDITIONS,
            ritualNote = "Grand Chariot Festival of Puri Srimandira as Lord Jagannath, Balabhadra & Subhadra journey to Gundicha Temple.",
            timingNote = "Ashadha Shukla Dwitiya · Pahandi, Chhera Pahanra & Ratha Tana",
            gazetted = true,
            datesByYear = mapOf(2025 to (6 to 27), 2026 to (7 to 16), 2027 to (7 to 5))
        ),
        OdiaTemplate(
            key = "hera_panchami",
            englishName = "Hera Panchami (Gundicha)",
            odiaName = "ହେରା ପଞ୍ଚମୀ",
            odiaMasa = "ଆଷାଢ଼ (Ashadha)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = setOf(OdiaPanjikaEdition.JAGANNATH, OdiaPanjikaEdition.KHADIRATNA, OdiaPanjikaEdition.KOHINOOR),
            ritualNote = "Goddess Mahalakshmi visits Gundicha Temple and playfully damages a wheel of Nandighosha chariot.",
            timingNote = "Ashadha Shukla Panchami/Shashthi · Late evening Niti",
            gazetted = false,
            datesByYear = mapOf(2025 to (7 to 1), 2026 to (7 to 20), 2027 to (7 to 9))
        ),
        OdiaTemplate(
            key = "bahuda_yatra",
            englishName = "Bahuda Yatra & Suna Besha",
            odiaName = "ବାହୁଡ଼ା ଯାତ୍ରା ଓ ସୁନାବେଶ",
            odiaMasa = "ଆଷାଢ଼ (Ashadha)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = PANJIKA_TRADITIONAL,
            ritualNote = "Return chariot procession to Singhadwara followed by Suna Besha (Golden Attire) & Adhara Pana.",
            timingNote = "Ashadha Shukla Dashami · Return Ratha & next-day Suna Besha",
            gazetted = false,
            datesByYear = mapOf(2025 to (7 to 5), 2026 to (7 to 24), 2027 to (7 to 13))
        ),
        OdiaTemplate(
            key = "chitalagi_amavasya",
            englishName = "Chitalagi Amavasya (Chitou)",
            odiaName = "ଚିତାଲାଗି ଅମାବାସ୍ୟା",
            odiaMasa = "ଶ୍ରାବଣ (Shravana)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = PANJIKA_TRADITIONAL,
            ritualNote = "Srimandira Chita gem adornment on the Deities & Chitou Pitha prepared across Odia kitchens.",
            timingNote = "Shravana Amavasya · Chita Lagi & Genda Puja",
            gazetted = false,
            datesByYear = mapOf(2025 to (7 to 24), 2026 to (8 to 12), 2027 to (8 to 2))
        ),
        OdiaTemplate(
            key = "gamha_purnima",
            englishName = "Gamha Purnima / Balabhadra Janma",
            odiaName = "ଗହ୍ମା ପୂର୍ଣ୍ଣିମା (ବଳଭଦ୍ର ଜନ୍ମ)",
            odiaMasa = "ଶ୍ରାବଣ (Shravana)",
            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
            editions = ALL_EDITIONS,
            ritualNote = "Lord Balabhadra's birthday, Jhulan Purnima finale, Rakhi tying, and veneration of farm cattle.",
            timingNote = "Shravana Purnima · Afternoon Rakhi & Gamha Manda",
            gazetted = true,
            datesByYear = mapOf(2025 to (8 to 9), 2026 to (8 to 28), 2027 to (8 to 17))
        ),
        OdiaTemplate(
            key = "janmashtami_odia",
            englishName = "Shri Krishna Janmashtami",
            odiaName = "ଜନ୍ମାଷ୍ଟମୀ",
            odiaMasa = "ଭାଦ୍ରବ (Bhadraba)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = ALL_EDITIONS,
            ritualNote = "Midnight Krishna Janma Niti at Srimandira and Nanda Utsav across Odisha temples.",
            timingNote = "Bhadraba Krishna Ashtami · Midnight Nishitha Puja",
            gazetted = true,
            datesByYear = mapOf(2025 to (8 to 16), 2026 to (9 to 4), 2027 to (8 to 25))
        ),
        OdiaTemplate(
            key = "khudurukuni_osha",
            englishName = "Khudurukuni Osha (Bhadraba Sundays)",
            odiaName = "ଖୁଦୁରୁକୁଣୀ ଓଷା",
            odiaMasa = "ଭାଦ୍ରବ (Bhadraba)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = PANJIKA_TRADITIONAL,
            ritualNote = "Maa Mangala worship on all Bhadraba Sundays by young Odia women recalling the maritime Ta'apoi legend.",
            timingNote = "Bhadraba Sundays · Bhalukuni / Khudabhaja offering",
            gazetted = false,
            datesByYear = mapOf(2025 to (8 to 17), 2026 to (9 to 6), 2027 to (8 to 22))
        ),
        OdiaTemplate(
            key = "nuakhai_odia",
            englishName = "Nuakhai (Nabanna Lagna)",
            odiaName = "ନୂଆଖାଇ",
            odiaMasa = "ଭାଦ୍ରବ (Bhadraba)",
            category = OdiaFestivalCategory.REGIONAL_HARVEST,
            editions = ALL_EDITIONS,
            ritualNote = "Western Odisha's grand harvest festival offering Nabanna (new rice) to Maa Samaleswari at the auspicious Lagna.",
            timingNote = "Bhadraba Shukla Panchami · Morning Lagna fixed by Brahmapura Sabha",
            gazetted = true,
            datesByYear = mapOf(2025 to (8 to 28), 2026 to (9 to 15), 2027 to (9 to 5))
        ),
        OdiaTemplate(
            key = "baman_janma_sunia",
            englishName = "Sunia (Baman Janma · Gajapati Anka New Year)",
            odiaName = "ସୁନିଆଁ (ବାମନ ଜନ୍ମ)",
            odiaMasa = "ଭାଦ୍ରବ (Bhadraba)",
            category = OdiaFestivalCategory.SRIMANDIRA,
            editions = setOf(OdiaPanjikaEdition.JAGANNATH, OdiaPanjikaEdition.KOHINOOR, OdiaPanjikaEdition.KHADIRATNA, OdiaPanjikaEdition.UTKAL_PANCHANGA),
            ritualNote = "Day the Gajapati Anka regnal year of Puri Srimandira increments by 1; Sunia Chhau & Baman Janma.",
            timingNote = "Bhadraba Shukla Dwadashi · Gajapati Anka Transition",
            gazetted = false,
            datesByYear = mapOf(2025 to (9 to 4), 2026 to (9 to 22), 2027 to (9 to 12))
        ),
        OdiaTemplate(
            key = "mahalaya_odia",
            englishName = "Mahalaya Amavasya (Pitru Paksha Finale)",
            odiaName = "ମହାଳୟା ଅମାବାସ୍ୟା",
            odiaMasa = "ଆଶ୍ୱିନ (Ashwina)",
            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
            editions = ALL_EDITIONS,
            ritualNote = "Peak Pitru Tarpan at Bindusagar & Puri Mahodadhi; Maa Samaleswari Dhabalamukhi Besha.",
            timingNote = "Ashwina Amavasya · Aparahna Tarpan & Sraddha",
            gazetted = true,
            datesByYear = mapOf(2025 to (9 to 21), 2026 to (10 to 10), 2027 to (9 to 30))
        ),
        OdiaTemplate(
            key = "durga_ashtami_biraja",
            englishName = "Maha Ashtami (Shodasha Upachara & Biraja)",
            odiaName = "ମହାଷ୍ଟମୀ (ଦୁର୍ଗା ପୂଜା)",
            odiaMasa = "ଆଶ୍ୱିନ (Ashwina)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = ALL_EDITIONS,
            ritualNote = "Peak Shakti Puja across Cuttack silver-filigree Chandi Medhas and Maa Biraja Peetha, Jajpur.",
            timingNote = "Ashwina Shukla Ashtami · Sandhi Puja Muhurat",
            gazetted = true,
            datesByYear = mapOf(2025 to (9 to 30), 2026 to (10 to 19), 2027 to (10 to 8))
        ),
        OdiaTemplate(
            key = "bijaya_dashami_odia",
            englishName = "Dussehra / Bijaya Dashami",
            odiaName = "ଦଶହରା (ବିଜୟା ଦଶମୀ)",
            odiaMasa = "ଆଶ୍ୱିନ (Ashwina)",
            category = OdiaFestivalCategory.REGIONAL_HARVEST,
            editions = ALL_EDITIONS,
            ritualNote = "Aparajita Puja, Ayudha Puja, Ravan Podi, and grand Cuttack Bhasani Yatra.",
            timingNote = "Ashwina Shukla Dashami · Aparahna Shravana Nakshatra",
            gazetted = true,
            datesByYear = mapOf(2025 to (10 to 2), 2026 to (10 to 20), 2027 to (10 to 10))
        ),
        OdiaTemplate(
            key = "kumar_purnima",
            englishName = "Kumar Purnima (Gajalakshmi Puja)",
            odiaName = "କୁମାର ପୂର୍ଣ୍ଣିମା",
            odiaMasa = "ଆଶ୍ୱିନ (Ashwina)",
            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
            editions = ALL_EDITIONS,
            ritualNote = "Moonrise Chandachakata & Kanya Anjuli observance, plus Dhenkanal & Kendrapara Gajalakshmi Puja.",
            timingNote = "Ashwina Purnima · Chandrodaya (Moonrise) Anjuli",
            gazetted = true,
            datesByYear = mapOf(2025 to (10 to 6), 2026 to (10 to 25), 2027 to (10 to 15))
        ),
        OdiaTemplate(
            key = "deepavali_kaunria",
            englishName = "Deepavali / Bada Badua Daka",
            odiaName = "ଦୀପାବଳି (ବଡ଼ବଡ଼ୁଆ ଡାକ)",
            odiaMasa = "କାର୍ତ୍ତିକ (Kartika)",
            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
            editions = ALL_EDITIONS,
            ritualNote = "Unique Odia ritual of lighting jute sticks (Kaunria Kathi) welcoming ancestors before Srimandira Singhadwara.",
            timingNote = "Kartika Amavasya · Dusk Kaunria Kathi & Pradosha Lakshmi Puja",
            gazetted = true,
            datesByYear = mapOf(2025 to (10 to 20), 2026 to (11 to 8), 2027 to (10 to 29))
        ),
        OdiaTemplate(
            key = "anla_navami",
            englishName = "Anla Navami (Radha Pada Darshan)",
            odiaName = "ଅଁଳା ନବମୀ",
            odiaMasa = "କାର୍ତ୍ତିକ (Kartika)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = PANJIKA_TRADITIONAL,
            ritualNote = "Sacred once-a-year Radha Pada Darshan at Sakhigopal Temple near Puri & Amla tree worship.",
            timingNote = "Kartika Shukla Navami · Dawn to Evening Darshan",
            gazetted = false,
            datesByYear = mapOf(2025 to (10 to 31), 2026 to (11 to 18), 2027 to (11 to 8))
        ),
        OdiaTemplate(
            key = "bada_ekadashi_panchuka",
            englishName = "Bada Ekadashi (Debotthana · Panchuka Day 1)",
            odiaName = "ବଡ଼ ଏକାଦଶୀ (ପଞ୍ଚୁକ ଆରମ୍ଭ)",
            odiaMasa = "କାର୍ତ୍ତିକ (Kartika)",
            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
            editions = ALL_EDITIONS,
            ritualNote = "Start of the 5 sacred Panchuka days in Puri Srimandira with Lakshminarayan Besha.",
            timingNote = "Kartika Shukla Ekadashi · Habisha & Panchuka Vrata",
            gazetted = false,
            datesByYear = mapOf(2025 to (11 to 1), 2026 to (11 to 20), 2027 to (11 to 10))
        ),
        OdiaTemplate(
            key = "bada_osha",
            englishName = "Bada Osha (Dhabaleswar)",
            odiaName = "ବଡ଼ ଓଷା",
            odiaMasa = "କାର୍ତ୍ତିକ (Kartika)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = PANJIKA_TRADITIONAL,
            ritualNote = "Midnight Gaja Bhoga offering at Baba Dhabaleswar Peetha on Kartika Shukla Chaturdashi.",
            timingNote = "Kartika Shukla Chaturdashi · Midnight Gaja Bhoga",
            gazetted = false,
            datesByYear = mapOf(2025 to (11 to 4), 2026 to (11 to 23), 2027 to (11 to 13))
        ),
        OdiaTemplate(
            key = "kartika_purnima_boita",
            englishName = "Kartika Purnima & Boita Bandana",
            odiaName = "କାର୍ତ୍ତିକ ପୂର୍ଣ୍ଣିମା (ବୋଇତ ବନ୍ଦାଣ)",
            odiaMasa = "କାର୍ତ୍ତିକ (Kartika)",
            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
            editions = ALL_EDITIONS,
            ritualNote = "Dawn ritual floating banana-bark miniature boats ('Aa Ka Ma Boi'), Rajarajeswara Besha, & Bali Jatra opening.",
            timingNote = "Kartika Purnima · Pre-dawn Boita Bandana",
            gazetted = true,
            datesByYear = mapOf(2025 to (11 to 5), 2026 to (11 to 24), 2027 to (11 to 14))
        ),
        OdiaTemplate(
            key = "prathamastami",
            englishName = "Prathamastami (Enduri Pitha)",
            odiaName = "ପ୍ରଥମାଷ୍ଟମୀ",
            odiaMasa = "ମାର୍ଗଶିର (Margashira)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = ALL_EDITIONS,
            ritualNote = "First-born child (Podhuan) honored in every Odia home with turmeric-leaf steamed Enduri Pitha.",
            timingNote = "Margashira Krishna Ashtami · Sasthi Devi Puja",
            gazetted = true,
            datesByYear = mapOf(2025 to (11 to 12), 2026 to (12 to 1), 2027 to (11 to 21))
        ),
        OdiaTemplate(
            key = "manabasa_gurubara_final",
            englishName = "Manabasa Gurubara (Margashira Lakshmi Puja)",
            odiaName = "ମାଣବସା ଗୁରୁବାର",
            odiaMasa = "ମାର୍ଗଶିର (Margashira)",
            category = OdiaFestivalCategory.BRATA_OSHA,
            editions = ALL_EDITIONS,
            ritualNote = "Maa Lakshmi worship on Margashira Thursdays with rice-paste Jhoti Chita footprints & newly harvested paddy mana.",
            timingNote = "Every Thursday of Margashira Masa · Dawn & Evening Arati",
            gazetted = false,
            datesByYear = mapOf(2025 to (11 to 27), 2026 to (12 to 17), 2027 to (12 to 9))
        ),
        OdiaTemplate(
            key = "dhanu_sankranti",
            englishName = "Dhanu Sankranti (Pahili Bhoga)",
            odiaName = "ଧନୁ ସଂକ୍ରାନ୍ତି (ପହିଲି ଭୋଗ)",
            odiaMasa = "ପୌଷ (Pausha)",
            category = OdiaFestivalCategory.SANKRANTI,
            editions = ALL_EDITIONS,
            ritualNote = "Marks Sun's Dhanu Rashi entry, Dhanu Muan offering, and month-long dawn Pahili Bhoga at Srimandira.",
            timingNote = "Dhanu Samkramana · Dawn Pahili Bhoga until Makar",
            gazetted = false,
            datesByYear = mapOf(2025 to (12 to 16), 2026 to (12 to 16), 2027 to (12 to 16))
        )
    )

    val allOdiaFestivals: List<OdiaFestivalRecord> by lazy {
        templates.flatMap { tpl ->
            tpl.datesByYear.map { (yr, md) ->
                OdiaFestivalRecord(
                    id = "odia_${tpl.key}_$yr",
                    year = yr,
                    month = md.first,
                    day = md.second,
                    englishName = tpl.englishName,
                    odiaName = tpl.odiaName,
                    odiaMasa = tpl.odiaMasa,
                    category = tpl.category,
                    editions = tpl.editions,
                    ritualNote = tpl.ritualNote,
                    timingOrTithiNote = tpl.timingNote,
                    isGazettedHoliday = tpl.gazetted
                )
            }
        }.sortedWith(compareBy({ it.year }, { it.month }, { it.day }))
    }

    fun filterFestivals(
        year: Int,
        edition: OdiaPanjikaEdition?,
        category: OdiaFestivalCategory?,
        query: String
    ): List<OdiaFestivalRecord> {
        val q = query.trim().lowercase()
        return allOdiaFestivals.filter { rec ->
            rec.year == year &&
                rec.matchesEdition(edition) &&
                (category == null || rec.category == category) &&
                (q.isEmpty() ||
                    rec.englishName.lowercase().contains(q) ||
                    rec.odiaName.lowercase().contains(q) ||
                    rec.odiaMasa.lowercase().contains(q) ||
                    rec.timingOrTithiNote.lowercase().contains(q) ||
                    rec.ritualNote.lowercase().contains(q))
        }
    }

    /**
     * Computes Odia Sakabda, Odia Sal (Amli San), Gajapati Anka (skipping 0 & 6), Vikram Samvat,
     * Odia Masa, Ritu, Bara, Ayana, and ceremony suitability for a Gregorian date.
     */
    fun yearMetadataForDate(year: Int, monthOneBased: Int, day: Int): OdiaYearMetadata {
        val afterPanaSankranti = monthOneBased > 4 || (monthOneBased == 4 && day >= 14)
        val sakabda = if (afterPanaSankranti) year - 78 else year - 79
        val odiaSal = if (monthOneBased > 9 || (monthOneBased == 9 && day >= 15)) year - 592 else year - 593
        val vikramSamvat = if (monthOneBased > 3 || (monthOneBased == 3 && day >= 22)) year + 57 else year + 56

        // Sunia (approx mid-Sept) increments Gajapati Anka; Puri Anka convention skips digits ending in 0 or 6
        val suniaPassed = monthOneBased > 9 || (monthOneBased == 9 && day >= 18)
        val ankaCounter = (if (suniaPassed) year - 1958 else year - 1959)
        var validAnka = 1
        var steps = 0
        var candidate = 1
        while (steps < ankaCounter.coerceAtLeast(1)) {
            if (candidate % 10 != 0 && candidate % 10 != 6) {
                validAnka = candidate
                steps++
            }
            candidate++
        }

        val (masa, ritu) = when (monthOneBased) {
            4 -> if (day >= 14) "ବୈଶାଖ (Baisakha)" to "ଗ୍ରୀଷ୍ମ (Grishma)" else "ଚୈତ୍ର (Chaitra)" to "ବସନ୍ତ (Basanta)"
            5 -> "ଜ୍ୟେଷ୍ଠ (Jyeshtha)" to "ଗ୍ରୀଷ୍ମ (Grishma)"
            6 -> "ଆଷାଢ଼ (Ashadha)" to "ବର୍ଷା (Barsha)"
            7 -> "ଶ୍ରାବଣ (Shravana)" to "ବର୍ଷା (Barsha)"
            8 -> "ଭାଦ୍ରବ (Bhadraba)" to "ଶରତ (Sharata)"
            9 -> "ଆଶ୍ୱିନ (Ashwina)" to "ଶରତ (Sharata)"
            10 -> "କାର୍ତ୍ତିକ (Kartika)" to "ହେମନ୍ତ (Hemanta)"
            11 -> "ମାର୍ଗଶିର (Margashira)" to "ହେମନ୍ତ (Hemanta)"
            12 -> "ପୌଷ (Pausha)" to "ଶୀତ (Shita)"
            1 -> "ମାଘ (Magha)" to "ଶୀତ (Shita)"
            2 -> "ଫାଲ୍ଗୁନ (Phalguna)" to "ବସନ୍ତ (Basanta)"
            else -> "ଚୈତ୍ର (Chaitra)" to "ବସନ୍ତ (Basanta)"
        }

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val odiaBaras = listOf(
            "ରବିବାର (Rabibara)",
            "ସୋମବାର (Somabara)",
            "ମଙ୍ଗଳବାର (Mangalabara)",
            "ବୁଧବାର (Budhabara)",
            "ଗୁରୁବାର (Gurubara)",
            "ଶୁକ୍ରବାର (Shukrabara)",
            "ଶନିବାର (Shanibara)"
        )
        val odiaBara = odiaBaras.getOrElse(cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY) { odiaBaras.first() }

        val isUttarayana = (monthOneBased == 1 && day >= 14) || monthOneBased in 2..6 || (monthOneBased == 7 && day < 16)
        val ayana = if (isUttarayana) "ଉତ୍ତରାୟଣ (Uttarayana)" else "ଦକ୍ଷିଣାୟନ (Dakshinayana)"

        val shubhaKaryaNote = when (monthOneBased) {
            4, 5, 6, 11 -> "ଶୁଭ ବିବାହ, ବ୍ରତୋପନୟନ ଓ ଗୃହପ୍ରବେଶ ଯୋଗ (Check Panjika Tarashuddhi)"
            12 -> "ପୌଷ ମାସ (Pahili Bhoga) · Advised for Puja/Niti; consult Panjika for Vivaha"
            7, 8, 9 -> "ଚାତୁର୍ମାସ୍ୟା (Chaturmasya) · Vrata, Brata & Deva Puja period"
            else -> "ସାଧାରଣ ଶୁଭ କାର୍ଯ୍ୟ ଓ ଦେବାର୍ଚ୍ଚନା ଉପଯୋଗୀ"
        }

        return OdiaYearMetadata(
            sakabda = sakabda,
            odiaSal = odiaSal,
            gajapatiAnka = validAnka,
            vikramSamvat = vikramSamvat,
            odiaMasa = masa,
            odiaRitu = ritu,
            odiaBara = odiaBara,
            ayana = ayana,
            shubhaKaryaNote = shubhaKaryaNote
        )
    }

    fun upcomingForMonth(year: Int, monthOneBased: Int, edition: OdiaPanjikaEdition): List<OdiaFestivalRecord> {
        val targetNextMonth = if (monthOneBased == 12) 1 else monthOneBased + 1
        val targetNextYear = if (monthOneBased == 12) year + 1 else year
        return allOdiaFestivals.filter {
            it.matchesEdition(edition) &&
                ((it.year == year && it.month == monthOneBased) ||
                    (it.year == targetNextYear && it.month == targetNextMonth))
        }
    }

    fun todayOdiaSummary(edition: OdiaPanjikaEdition): List<OdiaFestivalRecord> {
        val cal = Calendar.getInstance()
        return upcomingForMonth(
            year = cal.get(Calendar.YEAR),
            monthOneBased = cal.get(Calendar.MONTH) + 1,
            edition = edition
        )
    }
}
