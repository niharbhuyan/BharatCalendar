package com.example.data.panchang

import com.example.data.holidays.PanchangLocalization
import com.example.localization.IndianLanguage

enum class BabyNameGender(val label: String) {
    ALL("All"),
    BOY("Boy"),
    GIRL("Girl"),
    UNISEX("Unisex")
}

data class BabyNameEntry(
    val id: String,
    val name: String,
    val nativeScript: String,
    val gender: BabyNameGender,
    val startingSyllable: String,
    val nakshatraIndex: Int, // 0..26
    val rashiIndex: Int, // 0..11
    val meaning: String,
    val tradition: String
)

data class NamakaranGuidanceResult(
    val nakshatraIndex: Int,
    val nakshatraName: String,
    val pada: Int, // 1..4
    val rashiIndex: Int,
    val rashiName: String,
    val recommendedSyllable: String,
    val allNakshatraSyllables: List<String>,
    val matchingNames: List<BabyNameEntry>,
    val nakshatraNames: List<BabyNameEntry>,
    val sourceSummary: String
)

/**
 * Pure JVM Vedic Namakaran (Baby Name) Engine implementing the complete 27 Nakshatras x 4 Padas
 * (108 traditional Akshara syllables) table paired with curated Sanskrit, Odia, and pan-Indian baby names.
 */
object NamakaranBabyNameEngine {

    /**
     * Authentic 27 Nakshatras x 4 Padas traditional starting syllables (Akshara).
     */
    val NAKSHATRA_PADA_SYLLABLES: List<List<String>> = listOf(
        listOf("Chu", "Che", "Cho", "La"),        // 0: Ashwini
        listOf("Li", "Lu", "Le", "Lo"),           // 1: Bharani
        listOf("A", "I", "U", "E"),               // 2: Krittika
        listOf("O", "Va", "Vi", "Vu"),            // 3: Rohini
        listOf("Ve", "Vo", "Ka", "Ki"),           // 4: Mrigashira
        listOf("Ku", "Gha", "Nga", "Chha"),       // 5: Ardra
        listOf("Ke", "Ko", "Ha", "Hi"),           // 6: Punarvasu
        listOf("Hu", "He", "Ho", "Da"),           // 7: Pushya
        listOf("Di", "Du", "De", "Do"),           // 8: Ashlesha
        listOf("Ma", "Mi", "Mu", "Me"),           // 9: Magha
        listOf("Mo", "Ta", "Ti", "Tu"),           // 10: Purva Phalguni
        listOf("Te", "To", "Pa", "Pi"),           // 11: Uttara Phalguni
        listOf("Pu", "Sha", "Na", "Tha"),         // 12: Hasta
        listOf("Pe", "Po", "Ra", "Ri"),           // 13: Chitra
        listOf("Ru", "Re", "Ro", "Ta"),           // 14: Swati
        listOf("Ti", "Tu", "Te", "To"),           // 15: Vishakha
        listOf("Na", "Ni", "Nu", "Ne"),           // 16: Anuradha
        listOf("No", "Ya", "Yi", "Yu"),           // 17: Jyeshtha
        listOf("Ye", "Yo", "Bha", "Bhi"),         // 18: Mula
        listOf("Bhu", "Dha", "Pha", "Dha"),       // 19: Purva Ashadha
        listOf("Bhe", "Bho", "Ja", "Ji"),         // 20: Uttara Ashadha
        listOf("Ju", "Je", "Jo", "Gha"),          // 21: Shravana
        listOf("Ga", "Gi", "Gu", "Ge"),           // 22: Dhanishta
        listOf("Go", "Sa", "Si", "Su"),           // 23: Shatabhisha
        listOf("Se", "So", "Da", "Di"),           // 24: Purva Bhadrapada
        listOf("Du", "Tha", "Jha", "Da"),         // 25: Uttara Bhadrapada
        listOf("De", "Do", "Cha", "Chi")          // 26: Revati
    )

    private val NAKSHATRA_PADA_RASHI: List<List<Int>> = listOf(
        listOf(0, 0, 0, 0),   // Ashwini -> Mesha
        listOf(0, 0, 0, 0),   // Bharani -> Mesha
        listOf(0, 1, 1, 1),   // Krittika -> Mesha(1), Vrishabha(2-4)
        listOf(1, 1, 1, 1),   // Rohini -> Vrishabha
        listOf(1, 1, 2, 2),   // Mrigashira
        listOf(2, 2, 2, 2),   // Ardra
        listOf(2, 2, 2, 3),   // Punarvasu
        listOf(3, 3, 3, 3),   // Pushya
        listOf(3, 3, 3, 3),   // Ashlesha
        listOf(4, 4, 4, 4),   // Magha
        listOf(4, 4, 4, 4),   // Purva Phalguni
        listOf(4, 5, 5, 5),   // Uttara Phalguni
        listOf(5, 5, 5, 5),   // Hasta
        listOf(5, 5, 6, 6),   // Chitra
        listOf(6, 6, 6, 6),   // Swati
        listOf(6, 6, 6, 7),   // Vishakha
        listOf(7, 7, 7, 7),   // Anuradha
        listOf(7, 7, 7, 7),   // Jyeshtha
        listOf(8, 8, 8, 8),   // Mula
        listOf(8, 8, 8, 8),   // Purva Ashadha
        listOf(8, 9, 9, 9),   // Uttara Ashadha
        listOf(9, 9, 9, 9),   // Shravana
        listOf(9, 9, 10, 10), // Dhanishta
        listOf(10, 10, 10, 10), // Shatabhisha
        listOf(10, 10, 10, 11), // Purva Bhadrapada
        listOf(11, 11, 11, 11), // Uttara Bhadrapada
        listOf(11, 11, 11, 11)  // Revati
    )

    val CURATED_NAMES: List<BabyNameEntry> = listOf(
        // Ashwini (Chu, Che, Cho, La)
        BabyNameEntry("bn_chetan", "Chetan", "चेतन / ଚେତନ", BabyNameGender.BOY, "Che", 0, 0, "Consciousness, vitality, and awakened spirit", "Sanskrit / Pan-India"),
        BabyNameEntry("bn_lavanya", "Lavanya", "लावण्या / ଲାବଣ୍ୟ", BabyNameGender.GIRL, "La", 0, 0, "Grace, radiance, and timeless beauty", "Sanskrit / Odia"),
        BabyNameEntry("bn_lakshya", "Lakshya", "लक्ष्य", BabyNameGender.BOY, "La", 0, 0, "Noble aim, focus, and purpose", "Sanskrit"),
        BabyNameEntry("bn_chudamani", "Chudamani", "चूडामणि / ଚୂଡ଼ାମଣି", BabyNameGender.UNISEX, "Chu", 0, 0, "Crest jewel of wisdom", "Vedic / Odia"),
        // Bharani (Li, Lu, Le, Lo)
        BabyNameEntry("bn_lipika", "Lipika", "लिपिका / ଲିପିକା", BabyNameGender.GIRL, "Li", 1, 0, "Sacred syllable, poetic script", "Sanskrit / Odia"),
        BabyNameEntry("bn_lokesh", "Lokesh", "लोकेश / ଲୋକେଶ", BabyNameGender.BOY, "Lo", 1, 0, "Lord of the universe, Brahma", "Vedic"),
        BabyNameEntry("bn_lekha", "Lekha", "लेखा", BabyNameGender.GIRL, "Le", 1, 0, "Graceful writing, ray of beauty", "Sanskrit"),
        // Krittika (A, I, U, E)
        BabyNameEntry("bn_aarav", "Aarav", "आरव / ଆରବ", BabyNameGender.BOY, "A", 2, 0, "Peaceful melody, calm wisdom", "Sanskrit / Pan-India"),
        BabyNameEntry("bn_ananya", "Ananya", "अनन्या / ଅନନ୍ୟା", BabyNameGender.GIRL, "A", 2, 0, "Matchless, devoted, unique", "Sanskrit / Odia"),
        BabyNameEntry("bn_ishaan", "Ishaan", "ईशान / ଈଶାନ", BabyNameGender.BOY, "I", 2, 1, "Lord Shiva, guardian of the sacred Northeast", "Vedic"),
        BabyNameEntry("bn_ishita", "Ishita", "इशिता / ଇଶିତା", BabyNameGender.GIRL, "I", 2, 1, "Mastery, desired grace, prosperity", "Sanskrit"),
        BabyNameEntry("bn_utkarsh", "Utkarsh", "उत्कर्ष / ଉତ୍କର୍ଷ", BabyNameGender.BOY, "U", 2, 1, "Elevation, flourishing excellence", "Sanskrit / Odia"),
        BabyNameEntry("bn_ekansh", "Ekansh", "एकांश", BabyNameGender.BOY, "E", 2, 1, "Whole, unified divine essence", "Sanskrit"),
        // Rohini (O, Va, Vi, Vu)
        BabyNameEntry("bn_omkar", "Omkar", "ओमकार / ଓଁକାର", BabyNameGender.BOY, "O", 3, 1, "Primordial sacred sound of Om", "Vedic / Pan-India"),
        BabyNameEntry("bn_vanshika", "Vanshika", "वंशिका", BabyNameGender.GIRL, "Va", 3, 1, "Krishna's flute, melodious lineage", "Sanskrit"),
        BabyNameEntry("bn_vihaan", "Vihaan", "विहान / ବିହାନ", BabyNameGender.BOY, "Vi", 3, 1, "First light of dawn, auspicious new beginning", "Sanskrit / Pan-India"),
        BabyNameEntry("bn_vidya", "Vidya", "विद्या / ବିଦ୍ୟା", BabyNameGender.GIRL, "Vi", 3, 1, "Sacred knowledge and Saraswati's grace", "Vedic / Odia"),
        // Mrigashira (Ve, Vo, Ka, Ki)
        BabyNameEntry("bn_vedant", "Vedant", "वेदांत / ବେଦାନ୍ତ", BabyNameGender.BOY, "Ve", 4, 1, "Crown of Vedic wisdom and philosophy", "Vedic"),
        BabyNameEntry("bn_kavya", "Kavya", "काव्या / କାବ୍ୟା", BabyNameGender.GIRL, "Ka", 4, 2, "Poetry in motion, inspired sage", "Sanskrit / Odia"),
        BabyNameEntry("bn_kartik", "Kartik", "कार्तिक / କାର୍ତ୍ତିକ", BabyNameGender.BOY, "Ka", 4, 2, "Bringer of courage and sacred Kartika light", "Vedic / Odia"),
        BabyNameEntry("bn_kiran", "Kiran", "किरण / କିରଣ", BabyNameGender.UNISEX, "Ki", 4, 2, "Golden ray of sunlight", "Pan-India"),
        // Ardra (Ku, Gha, Nga, Chha)
        BabyNameEntry("bn_kushal", "Kushal", "कुशल / କୁଶଳ", BabyNameGender.BOY, "Ku", 5, 2, "Skilled, auspicious, and well-blessed", "Sanskrit"),
        BabyNameEntry("bn_kumudini", "Kumudini", "कुमुदिनी / କୁମୁଦିନୀ", BabyNameGender.GIRL, "Ku", 5, 2, "Moonlit white lotus", "Sanskrit / Odia"),
        BabyNameEntry("bn_chhaya", "Chhaya", "छाया / ଛାୟା", BabyNameGender.GIRL, "Chha", 5, 2, "Sheltering shade, Surya's consort", "Vedic"),
        // Punarvasu (Ke, Ko, Ha, Hi)
        BabyNameEntry("bn_keshav", "Keshav", "केशव / କେଶବ", BabyNameGender.BOY, "Ke", 6, 2, "Beloved epithet of Lord Krishna & Jagannath", "Vaishnava / Odia"),
        BabyNameEntry("bn_komal", "Komal", "कोमल / କୋମଳ", BabyNameGender.GIRL, "Ko", 6, 2, "Gentle, tender, and compassionate", "Sanskrit"),
        BabyNameEntry("bn_harshit", "Harshit", "हर्षित / ହର୍ଷିତ", BabyNameGender.BOY, "Ha", 6, 2, "Radiating joy and delight", "Sanskrit"),
        BabyNameEntry("bn_himani", "Himani", "हिमानी / ହିମାନୀ", BabyNameGender.GIRL, "Hi", 6, 3, "Goddess Parvati, pure Himalayan snow", "Vedic"),
        // Pushya (Hu, He, Ho, Da)
        BabyNameEntry("bn_hemant", "Hemant", "हेमंत / ହେମନ୍ତ", BabyNameGender.BOY, "He", 7, 3, "Golden winter season, prosperity", "Sanskrit / Odia"),
        BabyNameEntry("bn_hema", "Hema", "हेमा / ହେମା", BabyNameGender.GIRL, "He", 7, 3, "Pure gold, radiant grace", "Sanskrit"),
        BabyNameEntry("bn_darshan", "Darshan", "दर्शन / ଦର୍ଶନ", BabyNameGender.BOY, "Da", 7, 3, "Sacred vision, divine insight", "Vedic / Odia"),
        BabyNameEntry("bn_damini", "Damini", "दामिनी / ଦାମିନୀ", BabyNameGender.GIRL, "Da", 7, 3, "Luminous lightning, victorious grace", "Sanskrit"),
        // Ashlesha (Di, Du, De, Do)
        BabyNameEntry("bn_divya", "Divya", "दिव्या / ଦିବ୍ୟା", BabyNameGender.GIRL, "Di", 8, 3, "Divine brilliance and celestial grace", "Sanskrit / Odia"),
        BabyNameEntry("bn_devansh", "Devansh", "देवांश / ଦେବାଂଶ", BabyNameGender.BOY, "De", 8, 3, "Part of the Divine, blessed soul", "Vedic"),
        BabyNameEntry("bn_durga", "Durga", "दुर्गा / ଦୁର୍ଗା", BabyNameGender.GIRL, "Du", 8, 3, "Invincible Mother Goddess", "Shakta / Pan-India"),
        // Magha (Ma, Mi, Mu, Me)
        BabyNameEntry("bn_madhav", "Madhav", "माधव / ମାଧବ", BabyNameGender.BOY, "Ma", 9, 4, "Sweet as spring honey, Lord Krishna & Nilamadhava", "Vaishnava / Odia"),
        BabyNameEntry("bn_meera", "Meera", "मीरा / ମୀରା", BabyNameGender.GIRL, "Mi", 9, 4, "Devoted saint, boundless ocean of bhakti", "Bhakti / Pan-India"),
        BabyNameEntry("bn_mukul", "Mukul", "मुकुल / ମୁକୁଳ", BabyNameGender.BOY, "Mu", 9, 4, "Blossoming lotus bud", "Sanskrit"),
        BabyNameEntry("bn_meghna", "Meghna", "मेघना / ମେଘନା", BabyNameGender.GIRL, "Me", 9, 4, "Sacred monsoon river", "Pan-India / Eastern"),
        // Purva Phalguni (Mo, Ta, Ti, Tu)
        BabyNameEntry("bn_mohit", "Mohit", "मोहित / ମୋହିତ", BabyNameGender.BOY, "Mo", 10, 4, "Enchanting and deeply beloved", "Sanskrit"),
        BabyNameEntry("bn_tanvi", "Tanvi", "तन्वी / ତନ୍ୱୀ", BabyNameGender.GIRL, "Ta", 10, 4, "Delicate grace, epithet of Maa Durga", "Sanskrit"),
        BabyNameEntry("bn_tushar", "Tushar", "तुषार / ତୁଷାର", BabyNameGender.BOY, "Tu", 10, 4, "Cool morning dew, serene purity", "Sanskrit / Odia"),
        // Uttara Phalguni (Te, To, Pa, Pi)
        BabyNameEntry("bn_tejas", "Tejas", "तेजस / ତେଜସ", BabyNameGender.BOY, "Te", 11, 4, "Spiritual brilliance and fiery energy", "Vedic"),
        BabyNameEntry("bn_parth", "Parth", "पार्थ / ପାର୍ଥ", BabyNameGender.BOY, "Pa", 11, 5, "Arjuna, steadfast hero of Dharma", "Mahabharata / Pan-India"),
        BabyNameEntry("bn_pallavi", "Pallavi", "पल्लवी / ପଲ୍ଲବୀ", BabyNameGender.GIRL, "Pa", 11, 5, "Fresh tender leaves, new bloom", "Sanskrit / Odia"),
        BabyNameEntry("bn_piyush", "Piyush", "पीयूष / ପୀୟୂଷ", BabyNameGender.BOY, "Pi", 11, 5, "Immortal nectar (Amrit)", "Sanskrit"),
        // Hasta (Pu, Sha, Na, Tha)
        BabyNameEntry("bn_purnima", "Purnima", "पूर्णिमा / ପୂର୍ଣ୍ଣିମା", BabyNameGender.GIRL, "Pu", 12, 5, "Luminous full moon night", "Vedic / Odia"),
        BabyNameEntry("bn_shaurya", "Shaurya", "शौर्य / ଶୌର୍ଯ୍ୟ", BabyNameGender.BOY, "Sha", 12, 5, "Valor, noble bravery", "Sanskrit"),
        BabyNameEntry("bn_shambhavi", "Shambhavi", "शांभवी / ଶାମ୍ଭବୀ", BabyNameGender.GIRL, "Sha", 12, 5, "Goddess Parvati, peaceful power", "Vedic"),
        BabyNameEntry("bn_navya", "Navya", "नव्या / ନବ୍ୟା", BabyNameGender.GIRL, "Na", 12, 5, "Fresh, praiseworthy, radiant", "Sanskrit"),
        // Chitra (Pe, Po, Ra, Ri)
        BabyNameEntry("bn_raghav", "Raghav", "राघव / ରାଘବ", BabyNameGender.BOY, "Ra", 13, 6, "Descendant of Raghu, Lord Shri Rama", "Vedic / Pan-India"),
        BabyNameEntry("bn_radhika", "Radhika", "राधिका / ରାଧିକା", BabyNameGender.GIRL, "Ra", 13, 6, "Prosperous, beloved Goddess Radha", "Vaishnava / Odia"),
        BabyNameEntry("bn_rishabh", "Rishabh", "ऋषभ / ଋଷଭ", BabyNameGender.BOY, "Ri", 13, 6, "Noble morality, sacred musical note", "Sanskrit"),
        BabyNameEntry("bn_ritika", "Ritika", "रीतिका / ରିତିକା", BabyNameGender.GIRL, "Ri", 13, 6, "Flowing stream of truth and tradition", "Sanskrit"),
        // Swati (Ru, Re, Ro, Ta)
        BabyNameEntry("bn_rudra", "Rudra", "रुद्र / ରୁଦ୍ର", BabyNameGender.BOY, "Ru", 14, 6, "Fierce protector, Lord Shiva", "Vedic"),
        BabyNameEntry("bn_revati", "Revati", "रेवती / ରେବତୀ", BabyNameGender.GIRL, "Re", 14, 6, "Prosperous star, Balarama's consort", "Vedic / Odia"),
        BabyNameEntry("bn_rohan", "Rohan", "रोहन / ରୋହନ", BabyNameGender.BOY, "Ro", 14, 6, "Ascending towards greatness, healing", "Sanskrit"),
        BabyNameEntry("bn_tarini", "Tarini", "तारिणी / ତାରିଣୀ", BabyNameGender.GIRL, "Ta", 14, 6, "Deliverer Goddess Maa Tarini of Odisha", "Odia / Shakta"),
        // Vishakha (Ti, Tu, Te, To)
        BabyNameEntry("bn_tirtha", "Tirtha", "तीर्थ / ତୀର୍ଥ", BabyNameGender.UNISEX, "Ti", 15, 6, "Sacred pilgrimage crossing", "Vedic"),
        BabyNameEntry("bn_tulsi", "Tulsi", "तुलसी / ତୁଳସୀ", BabyNameGender.GIRL, "Tu", 15, 6, "Sacred basil beloved of Vishnu & Jagannath", "Vaishnava / Odia"),
        BabyNameEntry("bn_tejaswini", "Tejaswini", "तेजस्विनी / ତେଜସ୍ୱିନୀ", BabyNameGender.GIRL, "Te", 15, 6, "Radiant, courageous, and intelligent", "Sanskrit"),
        // Anuradha (Na, Ni, Nu, Ne)
        BabyNameEntry("bn_narayan", "Narayan", "नारायण / ନାରାୟଣ", BabyNameGender.BOY, "Na", 16, 7, "Refuge of all beings, Lord Vishnu", "Vedic / Odia"),
        BabyNameEntry("bn_niladri", "Niladri", "नीलाद्रि / ନୀଳାଦ୍ରି", BabyNameGender.BOY, "Ni", 16, 7, "Sacred Blue Mountain of Puri Jagannath", "Odia / Jagannath"),
        BabyNameEntry("bn_nitya", "Nitya", "नित्या / ନିତ୍ୟା", BabyNameGender.GIRL, "Ni", 16, 7, "Eternal grace, ever-present Shakti", "Sanskrit"),
        BabyNameEntry("bn_neha", "Neha", "नेहा / ନେହା", BabyNameGender.GIRL, "Ne", 16, 7, "Affection, gentle monsoon rain", "Pan-India"),
        // Jyeshtha (No, Ya, Yi, Yu)
        BabyNameEntry("bn_yashasvi", "Yashasvi", "यशस्वी / ଯଶସ୍ୱୀ", BabyNameGender.UNISEX, "Ya", 17, 7, "Crowned with honor and glory", "Sanskrit"),
        BabyNameEntry("bn_yamini", "Yamini", "यामिनी / ଯାମିନୀ", BabyNameGender.GIRL, "Ya", 17, 7, "Starlit serene night", "Sanskrit / Odia"),
        BabyNameEntry("bn_yuvraj", "Yuvraj", "युवराज / ଯୁବରାଜ", BabyNameGender.BOY, "Yu", 17, 7, "Noble crown prince", "Pan-India"),
        // Mula (Ye, Yo, Bha, Bhi)
        BabyNameEntry("bn_yogesh", "Yogesh", "योगेश / ଯୋଗେଶ", BabyNameGender.BOY, "Yo", 18, 8, "Master of Yoga, Lord Shiva & Krishna", "Vedic"),
        BabyNameEntry("bn_bhavya", "Bhavya", "भव्या / ଭବ୍ୟା", BabyNameGender.GIRL, "Bha", 18, 8, "Grand, magnificent, auspicious", "Sanskrit"),
        BabyNameEntry("bn_bhaskar", "Bhaskar", "भास्कर / ଭାସ୍କର", BabyNameGender.BOY, "Bha", 18, 8, "Illuminating Sun God of Konark", "Vedic / Odia"),
        // Purva Ashadha (Bhu, Dha, Pha, Dha)
        BabyNameEntry("bn_bhuvan", "Bhuvan", "भुवन / ଭୁବନ", BabyNameGender.BOY, "Bhu", 19, 8, "The three worlds, palace of creation", "Vedic / Odia"),
        BabyNameEntry("bn_dhanya", "Dhanya", "धन्या / ଧନ୍ୟା", BabyNameGender.GIRL, "Dha", 19, 8, "Blessed, grateful, prosperous", "Sanskrit"),
        BabyNameEntry("bn_dhruv", "Dhruv", "ध्रुव / ଧ୍ରୁବ", BabyNameGender.BOY, "Dha", 19, 8, "Unwavering Pole Star of devotion", "Vedic"),
        // Uttara Ashadha (Bhe, Bho, Ja, Ji)
        BabyNameEntry("bn_jagannath", "Jagannath", "जगन्नाथ / ଜଗନ୍ନାଥ", BabyNameGender.BOY, "Ja", 20, 9, "Lord of the Universe, presiding deity of Puri", "Odia / Pan-India"),
        BabyNameEntry("bn_janhavi", "Janhavi", "जान्हवी / ଜାହ୍ନବୀ", BabyNameGender.GIRL, "Ja", 20, 9, "Sacred river Ganga", "Vedic"),
        BabyNameEntry("bn_jigyasa", "Jigyasa", "जिज्ञासा / ଜିଜ୍ଞାସା", BabyNameGender.GIRL, "Ji", 20, 9, "Quest for higher truth and wisdom", "Sanskrit"),
        // Shravana (Ju, Je, Jo, Gha)
        BabyNameEntry("bn_juhi", "Juhi", "जूही / ଜୁଇ", BabyNameGender.GIRL, "Ju", 21, 9, "Fragrant sacred jasmine blossom", "Pan-India / Odia"),
        BabyNameEntry("bn_jyoti", "Jyoti", "ज्योति / ଜ୍ୟୋତି", BabyNameGender.UNISEX, "Jo", 21, 9, "Auspicious sacred flame", "Vedic"),
        BabyNameEntry("bn_ghanashyam", "Ghanashyam", "घनश्याम / ଘନଶ୍ୟାମ", BabyNameGender.BOY, "Gha", 21, 9, "Raincloud-hued Lord Krishna", "Vaishnava"),
        // Dhanishta (Ga, Gi, Gu, Ge)
        BabyNameEntry("bn_gauri", "Gauri", "गौरी / ଗୌରୀ", BabyNameGender.GIRL, "Ga", 22, 9, "Radiant Mother Parvati", "Vedic / Pan-India"),
        BabyNameEntry("bn_gautam", "Gautam", "गौतम / ଗୌତମ", BabyNameGender.BOY, "Ga", 22, 9, "Dispeller of darkness, enlightened sage", "Vedic / Buddhist"),
        BabyNameEntry("bn_gitanjali", "Gitanjali", "गीतांजलि / ଗୀତାଞ୍ଜଳି", BabyNameGender.GIRL, "Gi", 22, 9, "Devotional offering of songs", "Eastern / Pan-India"),
        // Shatabhisha (Go, Sa, Si, Su)
        BabyNameEntry("bn_govind", "Govind", "गोविंद / ଗୋବିନ୍ଦ", BabyNameGender.BOY, "Go", 23, 10, "Protector of earth and devotees", "Vaishnava / Odia"),
        BabyNameEntry("bn_saanvi", "Saanvi", "सान्वी / ସାନ୍ୱୀ", BabyNameGender.GIRL, "Sa", 23, 10, "Goddess Lakshmi, seeker of knowledge", "Sanskrit / Pan-India"),
        BabyNameEntry("bn_siddharth", "Siddharth", "सिद्धार्थ / ସିଦ୍ଧାର୍ଥ", BabyNameGender.BOY, "Si", 23, 10, "One who has attained sacred purpose", "Vedic / Pan-India"),
        BabyNameEntry("bn_subhadra", "Subhadra", "सुभद्रा / ସୁଭଦ୍ରା", BabyNameGender.GIRL, "Su", 23, 10, "Auspicious Devi of Puri Ratna Singhasana", "Odia / Jagannath"),
        BabyNameEntry("bn_surya", "Surya", "सूर्य / ସୂର୍ଯ୍ୟ", BabyNameGender.BOY, "Su", 23, 10, "Radiant Sun God", "Vedic"),
        // Purva Bhadrapada (Se, So, Da, Di)
        BabyNameEntry("bn_somnath", "Somnath", "सोमनाथ / ସୋମନାଥ", BabyNameGender.BOY, "So", 24, 10, "Lord of the Moon, first Jyotirlinga", "Shaiva"),
        BabyNameEntry("bn_sonali", "Sonali", "सोनाली / ସୋନାଲୀ", BabyNameGender.GIRL, "So", 24, 10, "Golden radiance", "Pan-India / Odia"),
        BabyNameEntry("bn_daksh", "Daksh", "दक्ष / ଦକ୍ଷ", BabyNameGender.BOY, "Da", 24, 10, "Capable, brilliant, precious", "Vedic"),
        BabyNameEntry("bn_diya", "Diya", "दिया / ଦିଆ", BabyNameGender.GIRL, "Di", 24, 11, "Sacred festival lamp of light", "Pan-India"),
        // Uttara Bhadrapada (Du, Tha, Jha, Da)
        BabyNameEntry("bn_dushyant", "Dushyant", "दुष्यंत", BabyNameGender.BOY, "Du", 25, 11, "Noble ancient king, protector of dharma", "Mahabharata"),
        BabyNameEntry("bn_jharna", "Jharna", "झरना / ଝରଣା", BabyNameGender.GIRL, "Jha", 25, 11, "Sparkling mountain spring", "Eastern / Odia"),
        BabyNameEntry("bn_dayanidhi", "Dayanidhi", "दयानिधि / ଦୟାନିଧି", BabyNameGender.BOY, "Da", 25, 11, "Ocean of compassion", "Vaishnava / Odia"),
        // Revati (De, Do, Cha, Chi)
        BabyNameEntry("bn_devika", "Devika", "देविका / ଦେବିକା", BabyNameGender.GIRL, "De", 26, 11, "Little goddess, sacred river", "Sanskrit"),
        BabyNameEntry("bn_chaitanya", "Chaitanya", "चैतन्य / ଚୈତନ୍ୟ", BabyNameGender.BOY, "Cha", 26, 11, "Pure divine consciousness, Mahaprabhu", "Vaishnava / Odia"),
        BabyNameEntry("bn_charvi", "Charvi", "चार्वी / ଚାର୍ବୀ", BabyNameGender.GIRL, "Cha", 26, 11, "Luminous and graceful beauty", "Sanskrit"),
        BabyNameEntry("bn_chinmay", "Chinmay", "चिन्मय / ଚିନ୍ମୟ", BabyNameGender.BOY, "Chi", 26, 11, "Full of supreme wisdom and bliss", "Vedic / Odia")
    )

    fun syllableFor(nakshatraIndex: Int, pada: Int): String {
        val safeNak = nakshatraIndex.coerceIn(0, 26)
        val safePada = pada.coerceIn(1, 4)
        return NAKSHATRA_PADA_SYLLABLES[safeNak][safePada - 1]
    }

    fun rashiIndexFor(nakshatraIndex: Int, pada: Int): Int {
        val safeNak = nakshatraIndex.coerceIn(0, 26)
        val safePada = pada.coerceIn(1, 4)
        return NAKSHATRA_PADA_RASHI[safeNak][safePada - 1]
    }

    fun computeFromBirthDetails(
        year: Int,
        monthOneBased: Int,
        day: Int,
        hour24: Int,
        minute: Int,
        city: VedicCityPreset,
        language: IndianLanguage,
        genderFilter: BabyNameGender = BabyNameGender.ALL,
        searchQuery: String = ""
    ): NamakaranGuidanceResult {
        val chart = VedicKundaliEngine.computeBirthChart(
            personName = "Newborn",
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            hour24 = hour24,
            minute = minute,
            city = city,
            language = language
        )
        return computeFromNakshatraPada(
            nakshatraIndex = chart.moonNakshatraIndex,
            pada = chart.moonPada,
            language = language,
            genderFilter = genderFilter,
            searchQuery = searchQuery,
            sourceSummary = "Computed from ${chart.birthDateIso} · ${chart.birthTimeLabel} · ${city.name}"
        )
    }

    fun computeFromNakshatraPada(
        nakshatraIndex: Int,
        pada: Int,
        language: IndianLanguage,
        genderFilter: BabyNameGender = BabyNameGender.ALL,
        searchQuery: String = "",
        sourceSummary: String = "Selected Nakshatra & Pada"
    ): NamakaranGuidanceResult {
        val safeNak = nakshatraIndex.coerceIn(0, 26)
        val safePada = pada.coerceIn(1, 4)
        val syllables = NAKSHATRA_PADA_SYLLABLES[safeNak]
        val recommended = syllables[safePada - 1]
        val rashiIdx = rashiIndexFor(safeNak, safePada)
        val rashi = VedicRashi.entries[rashiIdx]
        val nakName = PanchangLocalization.nakshatraName(language.code, safeNak)
        val cleanQuery = searchQuery.trim().lowercase()

        fun matchesGenderAndQuery(entry: BabyNameEntry): Boolean {
            val genderOk = when (genderFilter) {
                BabyNameGender.ALL -> true
                BabyNameGender.BOY -> entry.gender == BabyNameGender.BOY || entry.gender == BabyNameGender.UNISEX
                BabyNameGender.GIRL -> entry.gender == BabyNameGender.GIRL || entry.gender == BabyNameGender.UNISEX
                BabyNameGender.UNISEX -> entry.gender == BabyNameGender.UNISEX
            }
            if (!genderOk) return false
            if (cleanQuery.isEmpty()) return true
            return entry.name.lowercase().contains(cleanQuery) ||
                entry.meaning.lowercase().contains(cleanQuery) ||
                entry.startingSyllable.lowercase().contains(cleanQuery) ||
                entry.tradition.lowercase().contains(cleanQuery)
        }

        val exactSyllableMatches = CURATED_NAMES.filter { entry ->
            matchesGenderAndQuery(entry) &&
                (entry.startingSyllable.equals(recommended, ignoreCase = true) ||
                    entry.name.startsWith(recommended, ignoreCase = true))
        }

        val nakshatraMatches = CURATED_NAMES.filter { entry ->
            matchesGenderAndQuery(entry) &&
                (entry.nakshatraIndex == safeNak ||
                    syllables.any { syl -> entry.startingSyllable.equals(syl, ignoreCase = true) })
        }

        return NamakaranGuidanceResult(
            nakshatraIndex = safeNak,
            nakshatraName = nakName,
            pada = safePada,
            rashiIndex = rashiIdx,
            rashiName = "${rashi.sanskritName} (${rashi.englishName})",
            recommendedSyllable = recommended,
            allNakshatraSyllables = syllables,
            matchingNames = exactSyllableMatches,
            nakshatraNames = nakshatraMatches,
            sourceSummary = sourceSummary
        )
    }
}
