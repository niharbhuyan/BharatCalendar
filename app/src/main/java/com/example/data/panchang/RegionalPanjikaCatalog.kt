package com.example.data.panchang

import com.example.data.odia.OdiaPanjikaEdition
import com.example.localization.IndianLanguage

/**
 * Rich metadata describing the traditional calendars, regional Panjikas / Panchangams / Jantris,
 * era numbering systems, New Year traditions, and key observances for each Indian language.
 */
data class RegionalAlmanacEdition(
    val name: String,
    val nativeName: String,
    val origin: String,
    val calculationTradition: String,
    val id: String = name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
)

data class RegionalPanjikaProfile(
    val languageCode: String,
    val calendarTraditionTitle: String,
    val nativeCalendarTitle: String,
    val eraName: String,
    val nativeEraName: String,
    val monthSystem: String, // e.g., Purnimanta, Amanta, Solar Sankranti, Lunar Hijri
    val newYearName: String,
    val almanacs: List<RegionalAlmanacEdition>,
    val signatureObservances: List<String>,
    val overviewNote: String,
    val eraYearForDate: (year: Int, monthOneBased: Int, day: Int) -> Int
)

object RegionalPanjikaCatalog {

    private fun vikramYear(year: Int, month: Int, @Suppress("UNUSED_PARAMETER") startMonth: Int = 4, day: Int = 1): Int =
        com.example.data.holidays.TraditionalCalendarMath.computeLunarCalendarState(year, month, day).chaitradiVikramSamvat

    private fun gujaratiVikramYear(year: Int, month: Int, day: Int): Int =
        com.example.data.holidays.TraditionalCalendarMath.computeLunarCalendarState(year, month, day).gujaratiVikramSamvat

    private fun sakaYear(year: Int, month: Int, day: Int): Int =
        com.example.data.holidays.TraditionalCalendarMath.computeNationalSakaYear(year, month, day)

    private fun bangabdaYear(year: Int, month: Int, day: Int): Int =
        com.example.data.holidays.TraditionalCalendarMath.computeBangabdaYear(year, month, day)

    private fun kollavarshamYear(year: Int, month: Int, day: Int): Int =
        com.example.data.holidays.TraditionalCalendarMath.computeKollavarshamYear(year, month, day)

    private fun nanakshahiYear(year: Int, month: Int, day: Int): Int =
        if (month > 3 || (month == 3 && day >= 14)) year - 1468 else year - 1469

    private fun tiruvalluvarYear(year: Int, month: Int, day: Int): Int =
        com.example.data.holidays.TraditionalCalendarMath.computeTiruvalluvarYear(year, month, day)

    private fun bhaskarabdaYear(year: Int, month: Int, day: Int): Int =
        com.example.data.holidays.TraditionalCalendarMath.computeBhaskarabdaYear(year, month, day)

    private fun saptarishiYear(year: Int, month: Int, day: Int = 15): Int =
        com.example.data.holidays.TraditionalCalendarMath.computeLunarCalendarState(year, month, day).chaitradiVikramSamvat + 3019

    private fun hijriApproxYear(year: Int, month: Int, day: Int = 15): Int =
        com.example.data.holidays.TraditionalCalendarMath.computeHijriYear(year, month, day)

    private fun mariyaphamYear(year: Int, month: Int, day: Int = 15): Int =
        com.example.data.holidays.TraditionalCalendarMath.computeLunarCalendarState(year, month, day).chaitradiVikramSamvat + 1340

    val profilesByLanguage: Map<String, RegionalPanjikaProfile> = mapOf(
        "en" to RegionalPanjikaProfile(
            languageCode = "en",
            calendarTraditionTitle = "Indian National & Drik Panchang",
            nativeCalendarTitle = "Rashtriya Shakabda & Drik Siddhanta",
            eraName = "Saka Samvat / Vikram Samvat",
            nativeEraName = "Shaka Era",
            monthSystem = "Drik Ganita Solar & Lunar",
            newYearName = "1 Chaitra (Vernal Equinox)",
            almanacs = listOf(
                RegionalAlmanacEdition("Rashtriya Panchang", "National Calendar of India", "IMD Positional Astronomy Centre, Kolkata", "Drik Ganita Chitra Paksha"),
                RegionalAlmanacEdition("Drik Panchang", "All-India Astronomical", "Pan-India Digital", "Modern NASA/JPL Drik Ephemeris"),
                RegionalAlmanacEdition("Kashi Vishwa Panchang", "BHU Varanasi", "Varanasi, UP", "Classical Sidereal")
            ),
            signatureObservances = listOf("Ekadashi", "Purnima", "Amavasya", "Sankranti", "Pradosh Vrat"),
            overviewNote = "Combines the official Indian National Saka Calendar with Drik Ganita lunar Tithi, Nakshatra, Yoga, and Karana timings across all states.",
            eraYearForDate = ::sakaYear
        ),
        "hi" to RegionalPanjikaProfile(
            languageCode = "hi",
            calendarTraditionTitle = "हिन्दी पंचांग एवं विक्रम संवत",
            nativeCalendarTitle = "काशी, ऋषिकेश एवं महावीर पंचांग",
            eraName = "Vikram Samvat",
            nativeEraName = "विक्रम संवत",
            monthSystem = "पूर्णिमान्त (Purnimanta Lunar)",
            newYearName = "चैत्र शुक्ल प्रतिपदा (नव संवत्सर)",
            almanacs = listOf(
                RegionalAlmanacEdition("Kashi Vishwa Panchang", "श्री काशी विश्वनाथ पंचांग", "वाराणसी (BHU)", "पूर्णिमान्त दृग्गणित"),
                RegionalAlmanacEdition("Hrishikesh Panchang", "श्री ऋषिकेश पंचांग", "वाराणसी", "सूर्य सिद्धांत एवं दृक्"),
                RegionalAlmanacEdition("Thakur Prasad Panchang", "ठाकुर प्रसाद पंचांग", "वाराणसी / उत्तर भारत", "लोकप्रिय व्रत-त्योहार पंचांग"),
                RegionalAlmanacEdition("Martand Panchang", "मार्तण्ड पंचांग", "उत्तर भारत / कुर्ग क्षेत्र", "ज्योतिष एवं मुहूर्त")
            ),
            signatureObservances = listOf("चैत्र नवरात्रि", "एकादशी व्रत", "करवा चौथ", "दीपावली", "छठ महापर्व"),
            overviewNote = "उत्तर और मध्य भारत की पूर्णिमान्त चंद्र-सौर परंपरा, जिसमें काशी विश्वनाथ, ऋषिकेश और ठाकुर प्रसाद पंचांग के अनुसार व्रत, एकादशी और मुहूर्त देखे जाते हैं।",
            eraYearForDate = { y, m, d -> vikramYear(y, m, 3, d) }
        ),
        "bn" to RegionalPanjikaProfile(
            languageCode = "bn",
            calendarTraditionTitle = "বাংলা পঞ্জিকা ও বঙ্গাব্দ",
            nativeCalendarTitle = "বিশুদ্ধ সিদ্ধান্ত ও গুপ্তপ্রেস পঞ্জিকা",
            eraName = "Bangabda (Bengali Era)",
            nativeEraName = "বঙ্গাব্দ",
            monthSystem = "সৌর সংক্রান্তি (Bengal Solar Months)",
            newYearName = "পহেলা বৈশাখ (১লা বৈশাখ)",
            almanacs = listOf(
                RegionalAlmanacEdition("Bishuddha Siddhanta Panjika", "বিশুদ্ধ সিদ্ধান্ত পঞ্জিকা", "কলকাতা (১৮৯০ থেকে)", "দৃগ্গণিত / আধুনিক সূর্য-সিদ্ধান্ত"),
                RegionalAlmanacEdition("Gupta Press Panjika", "গুপ্তপ্রেস ডাইরেক্টরী পঞ্জিকা", "কলকাতা (১৮৬৯ থেকে)", "প্রাচীন সূর্য সিদ্ধান্ত (বেলুড় মঠ)"),
                RegionalAlmanacEdition("Madan Gupta Panjika", "মদন গুপ্তর পঞ্জিকা", "কলকাতা", "লোকপ্রিয় গার্হস্থ্য পঞ্জিকা"),
                RegionalAlmanacEdition("P.M. Bagchi Panjika", "পি. এম. বাগচী পঞ্জিকা", "চিৎপুর, কলকাতা", "বাঙালি ব্রত ও পুজো নির্ঘণ্ট")
            ),
            signatureObservances = listOf("পহেলা বৈশাখ", "দুর্গাপূজা", "কোজাগরী লক্ষ্মীপূজা", "কালীপূজা", "পৌষ সংক্রান্তি"),
            overviewNote = "বঙ্গাব্দ সৌর বর্ষ গণনায় বৈশাখ থেকে চৈত্র মাস এবং বিশুদ্ধ সিদ্ধান্ত বনাম গুপ্তপ্রেস পঞ্জিকার দুর্গাপূজা ও একাদশী নির্ঘণ্ট অনুসরণ করে।",
            eraYearForDate = ::bangabdaYear
        ),
        "te" to RegionalPanjikaProfile(
            languageCode = "te",
            calendarTraditionTitle = "తెలుగు పంచాంగం & ఉగాది",
            nativeCalendarTitle = "తిరుమల తిరుపతి & గంటల పంచాంగం",
            eraName = "Shalivahana Shaka",
            nativeEraName = "శాలివాహన శకం",
            monthSystem = "అమాంత (Amanta Lunar Months)",
            newYearName = "ఉగాది (చైత్ర శుక్ల పాడ్యమి)",
            almanacs = listOf(
                RegionalAlmanacEdition("TTD Tirumala Panchangam", "తిరుమల తిరుపతి దేవస్థానం పంచాంగం", "తిరుపతి, ఆంధ్రప్రదేశ్", "శ్రీ వైఖానస & దృగ్ధణిత"),
                RegionalAlmanacEdition("Nemani / Gantala Panchangam", "నేమాని / గంటల పంచాంగం", "రాజమండ్రి & విజయవాడ", "అమాంత పూర్వ & దృక్ సిద్ధాంత"),
                RegionalAlmanacEdition("Pidaparthi Siddhanti", "పిడపర్తి సిద్దాంతి పంచాంగం", "తెలంగాణ & ఆంధ్ర", "పూర్వ వాక్య & ముహూర్తాలు")
            ),
            signatureObservances = listOf("ఉగాది", "శ్రీరామ నవమి", "వినాయక చవితి", "బతుకమ్మ", "మకర సంక్రాంతి"),
            overviewNote = "అమాంత చాంద్రమానం మరియు షష్టి సంవత్సర చక్రం ప్రకారం తిరుమల దేవస్థానం (TTD) మరియు గంటల పంచాంగ సమయాలను అందిస్తుంది.",
            eraYearForDate = ::sakaYear
        ),
        "mr" to RegionalPanjikaProfile(
            languageCode = "mr",
            calendarTraditionTitle = "मराठी पंचांग व दिनदर्शिका",
            nativeCalendarTitle = "कालनिर्णय, दाते व महालक्ष्मी पंचांग",
            eraName = "Shalivahana Shaka",
            nativeEraName = "शालिवाहन शके",
            monthSystem = "अमांत (Amanta Lunar Months)",
            newYearName = "गुढीपाडवा (चैत्र शुद्ध प्रतिपदा)",
            almanacs = listOf(
                RegionalAlmanacEdition("Kalnirnay", "कालनिर्णय दिनदर्शिका", "मुंबई, महाराष्ट्र", "दृक् पंचांग व सांस्कृतिक नोंदी"),
                RegionalAlmanacEdition("Date Panchang", "दाते पंचांग", "सोलापूर, महाराष्ट्र", "शास्त्रीय दृग्गणित पंचांग"),
                RegionalAlmanacEdition("Mahalaxmi Calendar", "महालक्ष्मी दिनदर्शिका", "कोल्हापूर", "महाराष्ट्र व्रत-उत्सव व सण"),
                RegionalAlmanacEdition("Ruikar Panchang", "रुईकर पंचांग", "कराड / पुणे", "पारंपरिक मुहूर्त व तिथी")
            ),
            signatureObservances = listOf("गुढीपाडवा", "आषाढी एकादशी", "गणेश चतुर्थी", "दसरा", "मकर संक्रांत"),
            overviewNote = "शालिवाहन शके अमांत पद्धतीवर आधारित कालनिर्णय, दाते आणि महालक्ष्मी पंचांगांनुसार तिथी, संकष्टी चतुर्थी व सणांची माहिती.",
            eraYearForDate = ::sakaYear
        ),
        "ta" to RegionalPanjikaProfile(
            languageCode = "ta",
            calendarTraditionTitle = "தமிழ் பஞ்சாங்கம் & திருவள்ளுவர் ஆண்டு",
            nativeCalendarTitle = "வாக்கிய & திருக்கணித பஞ்சாங்கம்",
            eraName = "Tiruvalluvar Era",
            nativeEraName = "திருவள்ளுவர் ஆண்டு",
            monthSystem = "சூரிய மாதம் (Solar Chithirai–Panguni)",
            newYearName = "தமிழ் புத்தாண்டு (சித்திரை 1)",
            almanacs = listOf(
                RegionalAlmanacEdition("Pambu / Vasantha Vakya Panchangam", "பாம்பு / வசந்த வாக்கிய பஞ்சாங்கம்", "காஞ்சிபுரம் & சென்னை", "பாரம்பரிய வாக்கிய கணிதம்"),
                RegionalAlmanacEdition("Sri Kanchi Kamakoti Panchangam", "ஸ்ரீ காஞ்சி காமகோடி பஞ்சாங்கம்", "காஞ்சிபுரம்", "வேத-ஆகம கோவில் திருவிழா"),
                RegionalAlmanacEdition("Raghavendra / Thirukanitha Panchangam", "திருக்கணித பஞ்சாங்கம்", "தமிழ்நாடு முழுவதும்", "நவீன திருக்கணித கணிப்பு"),
                RegionalAlmanacEdition("Asan / Siva Siddhanta Calendar", "தினசரி தமிழ் நாட்காட்டி", "மதுரை & கோவை", "நல்ல நேரம், ராகு காலம், கரிநாள்")
            ),
            signatureObservances = listOf("தை பொங்கல்", "தமிழ் புத்தாண்டு", "ஆடி பெருக்கு", "கந்த சஷ்டி", "கார்த்திகை தீபம்"),
            overviewNote = "வாக்கிய மற்றும் திருக்கணித பஞ்சாங்க முறைகளில் சித்திரை முதல் பங்குனி வரை தமிழ் மாதங்கள், நல்ல நேரம், கரிநாள் மற்றும் கோவில் உற்சவங்கள்.",
            eraYearForDate = ::tiruvalluvarYear
        ),
        "ur" to RegionalPanjikaProfile(
            languageCode = "ur",
            calendarTraditionTitle = "ہجری قمری اور ہندوستانی جنتری",
            nativeCalendarTitle = "جامع ہجری جنتری اور بکرمی تقویم",
            eraName = "Hijri Qamari",
            nativeEraName = "ہجری قمری",
            monthSystem = "قمری رویتِ ہلال (Hijri + Solar Panchang)",
            newYearName = "یکم محرم الحرام",
            almanacs = listOf(
                RegionalAlmanacEdition("Markazi Ruet-e-Hilal Jantri", "مرکزی رویتِ ہلال جنتری", "دہلی و لکھنؤ", "قمری رویتِ ہلال"),
                RegionalAlmanacEdition("Sunni Rizvi / Deoband Jantri", "سنی / دیوبند جنتری", "بریلی، سہارنپور", "اوقاتِ نماز و سحر و افطار"),
                RegionalAlmanacEdition("Urdu Bikrami Taqweem", "اردو بکرمی تقویم", "شمالی ہند", "موسمی و علاقائی تہوار")
            ),
            signatureObservances = listOf("عید الفطر", "عید الاضحیٰ", "رمضان المبارک", "یومِ عاشورہ", "شبِ برات"),
            overviewNote = "ہجری قمری تاریخوں، رمضان و عیدین کے اوقات کے ساتھ ہندوستان کے بکرمی موسم اور قومی تعطیلات کی ہم آہنگ جنتری۔",
            eraYearForDate = { y, m, d -> hijriApproxYear(y, m, d) }
        ),
        "gu" to RegionalPanjikaProfile(
            languageCode = "gu",
            calendarTraditionTitle = "ગુજરાતી પંચાંગ અને વિક્રમ સંવત",
            nativeCalendarTitle = "જન્મભૂમિ ખગોળસિદ્ધ અને સંદેશ પંચાંગ",
            eraName = "Vikram Samvat (Kartikadi)",
            nativeEraName = "વિક્રમ સંવત",
            monthSystem = "અમાન્ત કાર્તિકાદિ (Amanta)",
            newYearName = "બેસતું વર્ષ (કારતક સુદ એકમ)",
            almanacs = listOf(
                RegionalAlmanacEdition("Janmabhoomi Khagolasiddha Panchang", "જન્મભૂમિ ખગોળસિદ્ધ પંચાંગ", "મુંબઈ / ગુજરાત", "સૂક્ષ્મ ખગોળ-દૃક્ ગણિત"),
                RegionalAlmanacEdition("Sandesh Pratyaksha Panchang", "સંદેશ પ્રત્યક્ષ પંચાંગ", "અમદાવાદ", "અમાન્ત વ્રત-ચોઘડિયા"),
                RegionalAlmanacEdition("Shri Ramvijay Panchang", "શ્રી રામવિજય પંચાંગ", "સૌરાષ્ટ્ર & સુરત", "ચોઘડિયા, પંચક અને વિંછુડો")
            ),
            signatureObservances = listOf("ઉત્તરાયણ", "નવરાત્રી ગરબા", "શરદ પૂર્ણિમા", "દિવાળી", "બેસતું વર્ષ"),
            overviewNote = "ગુજરાતી અમાન્ત કાર્તિકાદિ વિક્રમ સંવત મુજબ જન્મભૂમિ અને સંદેશ પંચાંગના ચોઘડિયા, પંચક, અગિયારસ અને તહેવારો.",
            eraYearForDate = ::gujaratiVikramYear
        ),
        "kn" to RegionalPanjikaProfile(
            languageCode = "kn",
            calendarTraditionTitle = "ಕನ್ನಡ ಪಂಚಾಂಗ ಮತ್ತು ಯುಗಾದಿ",
            nativeCalendarTitle = "ಒಂಟಿಕೊಪ್ಪಲ್, ಶೃಂಗೇರಿ ಮತ್ತು ಉಡುಪಿ ಪಂಚಾಂಗ",
            eraName = "Shalivahana Shaka",
            nativeEraName = "ಶಾಲಿವಾಹನ ಶಕ",
            monthSystem = "ಅಮಾಂತ ಚಾಂದ್ರಮಾನ (Amanta)",
            newYearName = "ಚಾಂದ್ರಮಾನ ಯುಗಾದಿ",
            almanacs = listOf(
                RegionalAlmanacEdition("Vontikoppal Panchanga", "ಶ್ರೀ ಒಂಟಿಕೊಪ್ಪಲ್ ಪಂಚಾಂಗ", "ಮೈಸೂರು, ಕರ್ನಾಟಕ", "ಅಮಾಂತ ದೃಗ್ಗಣಿತ"),
                RegionalAlmanacEdition("Sringeri Sharada Peetham Panchanga", "ಶೃಂಗೇರಿ ಶಾರದಾ ಪೀಠ ಪಂಚಾಂಗ", "ಶೃಂಗೇರಿ", "ಸ್ಮಾರ್ತ ದೃಕ್ ಸಿದ್ಧಾಂತ"),
                RegionalAlmanacEdition("Udupi Ashta Matha Panchanga", "ಉಡುಪಿ ಅಷ್ಟಮಠ ಪಂಚಾಂಗ", "ಉಡುಪಿ", "ಮಾಧ್ವ ಸಿದ್ಧಾಂತ & ಏಕಾದಶಿ"),
                RegionalAlmanacEdition("Basaveshwara / Mallige Calendar", "ಬಸವೇಶ್ವರ & ಮಲ್ಲಿಗೆ ಕ್ಯಾಲೆಂಡರ್", "ಬೆಂಗಳೂರು & ಹುಬ್ಬಳ್ಳಿ", "ಕರ್ನಾಟಕ ರಾಜ್ಯ ರಜೆ & ವ್ರತ")
            ),
            signatureObservances = listOf("ಯುಗಾದಿ", "ಗೌರಿ-ಗಣೇಶ", "ಮೈಸೂರು ದಸರಾ", "ಕರ್ನಾಟಕ ರಾಜ್ಯೋತ್ಸವ", "ಸಂಕ್ರಾಂತಿ"),
            overviewNote = "ಮೈಸೂರಿನ ಒಂಟಿಕೊಪ್ಪಲ್, ಶೃಂಗೇರಿ ಹಾಗೂ ಉಡುಪಿ ಮಠ ಪಂಚಾಂಗಗಳ ಪ್ರಕಾರ ತಿಥಿ, ನಕ್ಷತ್ರ, ರಾಹುಕಾಲ ಮತ್ತು ವ್ರತಗಳ ವಿವರ.",
            eraYearForDate = ::sakaYear
        ),
        "or" to RegionalPanjikaProfile(
            languageCode = "or",
            calendarTraditionTitle = "ଓଡ଼ିଆ ପଞ୍ଜିକା ଓ ଶକାବ୍ଦ (8 Editions)",
            nativeCalendarTitle = "କୋହିନୂର, ଜଗନ୍ନାଥ, ବିରଜା ଓ ରାଧାରମଣ ପଞ୍ଜିକା",
            eraName = "Sakabda & Gajapati Anka",
            nativeEraName = "ଶକାବ୍ଦ / ଅଙ୍କ",
            monthSystem = "ସୌର ସଂକ୍ରାନ୍ତି ଓ ପୂର୍ଣ୍ଣିମାନ୍ତ (Odisha Dual)",
            newYearName = "ପଣା ସଂକ୍ରାନ୍ତି / ମହାବିଷୁବ ସଂକ୍ରାନ୍ତି",
            almanacs = OdiaPanjikaEdition.entries.map { edition ->
                RegionalAlmanacEdition(
                    name = edition.englishName,
                    nativeName = edition.odiaName,
                    origin = edition.originCity,
                    calculationTradition = edition.tradition,
                    id = edition.id
                )
            },
            signatureObservances = listOf("ପଣା ସଂକ୍ରାନ୍ତି", "ରଜ ପର୍ବ", "ରଥଯାତ୍ରା", "ନୂଆଖାଇ", "କାର୍ତ୍ତିକ ପୂର୍ଣ୍ଣିମା"),
            overviewNote = "ଓଡ଼ିଶାର ସମସ୍ତ ୮ଟି ପ୍ରମୁଖ ପଞ୍ଜିକା (କୋହିନୂର, ଜଗନ୍ନାଥ, ବିରଜା, ରାଧାରମଣ, ଖଦିରତ୍ନ, ଭାଗ୍ୟଦୀପ, ଉତ୍କଳ ପଞ୍ଚାଙ୍ଗ, ଭାଗ୍ୟଚକ୍ର) ଏବଂ ଗଜପତି ଅଙ୍କ ବର୍ଷ ସହ ସ୍ୱୟଂଚାଳିତ ଅପଡେଟ୍।",
            eraYearForDate = ::sakaYear
        ),
        "ml" to RegionalPanjikaProfile(
            languageCode = "ml",
            calendarTraditionTitle = "മലയാളം കൊല്ലവർഷം & പഞ്ചാംഗം",
            nativeCalendarTitle = "മനോരമ, മാതൃഭൂമി & ജ്യോതിഷ പഞ്ചാംഗം",
            eraName = "Kollavarsham (Malayalam Era)",
            nativeEraName = "കൊല്ലവർഷം (M.E.)",
            monthSystem = "സൗര രാശിമാസം (Chingam–Karkidakam)",
            newYearName = "ചിങ്ങം 1 (കേരള പുതുവർഷം) & വിഷു",
            almanacs = listOf(
                RegionalAlmanacEdition("Malayala Manorama Calendar", "മലയാള മനോരമ കലണ്ടർ", "കോട്ടയം, കേരളം", "കൊല്ലവർഷം & ക്ഷേത്ര ഉത്സവങ്ങൾ"),
                RegionalAlmanacEdition("Mathrubhumi Panchangam", "മാതൃഭൂമി പഞ്ചാംഗം", "കോഴിക്കോട്", "ജ്യോതിഷ നക്ഷത്രം, ഞാറ്റുവേല"),
                RegionalAlmanacEdition("Sabarimala / Guruvayur Panchangam", "ശബരിമല & ഗുരുവായൂർ പഞ്ചാംഗം", "കേരള ദേവസ്വം", "മണ്ഡലകാലം, ഉത്രം, ഏകാദശി")
            ),
            signatureObservances = listOf("വിഷു", "തിരുവോണം", "തൃശ്ശൂർ പൂരം", "മകരവിളക്ക്", "ആറ്റുകാൽ പൊങ്കാല"),
            overviewNote = "ചിങ്ങം മുതൽ കർക്കടകം വരെയുള്ള കൊല്ലവർഷ രാശിമാസങ്ങൾ, ഞാറ്റുവേല, നക്ഷത്രം, രാഹുകാലം എന്നിവ ഉൾക്കൊള്ളുന്ന കേരള പഞ്ചാംഗം.",
            eraYearForDate = ::kollavarshamYear
        ),
        "pa" to RegionalPanjikaProfile(
            languageCode = "pa",
            calendarTraditionTitle = "ਪੰਜਾਬੀ ਨਾਨਕਸ਼ਾਹੀ ਜੰਤਰੀ ਅਤੇ ਬਿਕਰਮੀ",
            nativeCalendarTitle = "ਨਾਨਕਸ਼ਾਹੀ ਸੰਮਤ ਅਤੇ ਅੰਮ੍ਰਿਤਸਰ ਜੰਤਰੀ",
            eraName = "Nanakshahi Samvat",
            nativeEraName = "ਨਾਨਕਸ਼ਾਹੀ ਸੰਮਤ",
            monthSystem = "ਸੂਰਜੀ ਸੰਗਰਾਂਦ (Chet–Phagan)",
            newYearName = "੧ ਚੇਤ (ਨਾਨਕਸ਼ਾਹੀ ਨਵਾਂ ਸਾਲ) / ਵਿਸਾਖੀ",
            almanacs = listOf(
                RegionalAlmanacEdition("SGPC Nanakshahi Jantri", "ਸ਼੍ਰੋਮਣੀ ਕਮੇਟੀ ਨਾਨਕਸ਼ਾਹੀ ਜੰਤਰੀ", "ਸ੍ਰੀ ਅੰਮ੍ਰਿਤਸਰ ਸਾਹਿਬ", "ਨਾਨਕਸ਼ਾਹੀ ਸੰਗਰਾਂਦ, ਪੂਰਨਮਾਸ਼ੀ, ਗੁਰਪੁਰਬ"),
                RegionalAlmanacEdition("Bikrami Amritsar Jantri", "ਬਿਕਰਮੀ ਅੰਮ੍ਰਿਤਸਰ ਜੰਤਰੀ", "ਪੰਜਾਬ", "ਬਿਕਰਮੀ ਸੰਮਤ ਤੇ ਸੰਗਰਾਂਦ"),
                RegionalAlmanacEdition("Chaman Lal / Mool Nanakshahi", "ਪੰਜਾਬੀ ਦੇਸੀ ਕੈਲੰਡਰ", "ਲੁਧਿਆਣਾ / ਜਲੰਧਰ", "ਲੋਹੜੀ, ਵਿਸਾਖੀ, ਤੀਆਂ ਤੇ ਮੌਸਮ")
            ),
            signatureObservances = listOf("ਵਿਸਾਖੀ", "ਗੁਰੂ ਨਾਨਕ ਗੁਰਪੁਰਬ", "ਲੋਹੜੀ", "ਮਾਘੀ", "ਹੋਲਾ ਮਹੱਲਾ"),
            overviewNote = "ਨਾਨਕਸ਼ਾਹੀ ਸੰਮਤ, ਗੁਰਪੁਰਬ, ਸੰਗਰਾਂਦ, ਮੱਸਿਆ ਅਤੇ ਪੂਰਨਮਾਸ਼ੀ ਸਮੇਤ ਪੰਜਾਬੀ ਦੇਸੀ ਮਹੀਨਿਆਂ (ਚੇਤ ਤੋਂ ਫੱਗਣ) ਦੀ ਪੂਰੀ ਜੰਤਰੀ।",
            eraYearForDate = ::nanakshahiYear
        ),
        "as" to RegionalPanjikaProfile(
            languageCode = "as",
            calendarTraditionTitle = "অসমীয়া কেলেণ্ডাৰ আৰু ভাস্কৰাব্দ",
            nativeCalendarTitle = "কালপুৰুষ, বৰকটকী আৰু পুথিভঁৰাল পঞ্জিকা",
            eraName = "Bhaskarabda (Assamese Era)",
            nativeEraName = "ভাস্কৰাব্দ",
            monthSystem = "সৌৰ সংক্ৰান্তি (ব'হাগ–চ'ত)",
            newYearName = "ব'হাগ বিহু / ৰঙালী বিহু (১ ব'হাগ)",
            almanacs = listOf(
                RegionalAlmanacEdition("Barkataki Asamiya Panjika", "বৰকটকী অসমীয়া পঞ্জিকা", "যোৰহাট, অসম", "ভাস্কৰাব্দ ও সত্ৰীয়া তিথি"),
                RegionalAlmanacEdition("Kalpurush Panjika", "কালপুৰুষ পঞ্জিকা", "গুৱাহাটী, অসম", "শংকৰদেৱ তিথি ও বিহু নিৰ্ঘণ্ট"),
                RegionalAlmanacEdition("Kamakhya / Assam Puthibharal", "কামাখ্যা ও অসমীয়া কেলেণ্ডাৰ", "গুৱাহাটী", "অম্বুবাচী, বিহু ও ৰাজ্যিক বন্ধ")
            ),
            signatureObservances = listOf("ব'হাগ বিহু", "মাঘ বিহু", "কাতি বিহু", "অম্বুবাচী মেলা", "শংকৰদেৱ তিথি"),
            overviewNote = "ভাস্কৰাব্দ বৰ্ষ, ব'হাগৰ পৰা চ'তলৈ অসমীয়া মাহ, তিথি, একাদশী আৰু মহাপুৰুষ শ্ৰীমন্ত শংকৰদেৱৰ তিথিৰ সম্পূৰ্ণ তথ্য।",
            eraYearForDate = ::bhaskarabdaYear
        ),
        "ks" to RegionalPanjikaProfile(
            languageCode = "ks",
            calendarTraditionTitle = "کٲشُر لَوکِک / سپتَرِشی جنتری",
            nativeCalendarTitle = "کٲشُر نوٚو رؠہ، سپتَرِشی تہٕ ہجری",
            eraName = "Saptarishi / Laukika Era",
            nativeEraName = "سپتَرِشی سموت",
            monthSystem = "چاند تہٕ شمسؠ رؠہ (Kashmiri Purnimanta + Hijri)",
            newYearName = "نَو رؠہ (چَیتٕر شُکلہٕ پَرِوَد) تہٕ ہِجری مُحرم",
            almanacs = listOf(
                RegionalAlmanacEdition("Kashmiri Zanana / Navreh Jantri", "نَو رؠہ تہٕ ہیرَتھ جنتری", "سرینگر، کشمیر", "سپتَرِشی لوکِک سنہ"),
                RegionalAlmanacEdition("Kheer Bhawani & Amarnath Panchang", "کھیٖر بھوانی پنچانگ", "تُلَمُلہ، کشمیر", "زؠٹھ اشتھمی و شُبھ تِتھی"),
                RegionalAlmanacEdition("Kashmir Mosque Ruet-e-Hilal Calendar", "کشمیر ہِجری کیلنڈر", "سرینگر", "ہِجری تہوار تہٕ ؤندٕ موسم")
            ),
            signatureObservances = listOf("نَو رؠہ", "ہیرَتھ (مہا شوراتری)", "زؠٹھ اشتھمی", "عید", "شاہِ ہمدان عرس"),
            overviewNote = "کٲشُر سپتَرِشی سموت تہٕ ہِجری تقویمس سٟتؠ نَو رؠہ، ہیرَتھ، کھیٖر بھوانی میلہٕ تہٕ روزانہ پنچانگ۔",
            eraYearForDate = { y, m, d -> saptarishiYear(y, m, d) }
        ),
        "mai" to RegionalPanjikaProfile(
            languageCode = "mai",
            calendarTraditionTitle = "मिथिला पंचांग एवं मैथिली तिथिमाला",
            nativeCalendarTitle = "मिथिला विश्वविद्यालय एवं कामेश्वर पंचांग",
            eraName = "Mithila Saka / Vikram Samvat",
            nativeEraName = "मिथिला संवत",
            monthSystem = "पूर्णिमान्त (Purnimanta Lunar)",
            newYearName = "जुड़ि शीतल (वैशाख संक्रांति)",
            almanacs = listOf(
                RegionalAlmanacEdition("Kameshwar Singh Darbhanga Panchang", "कामेश्वर सिंह मिथिला पंचांग", "दरभंगा, बिहार", "मिथिला पूर्णिमान्त सिद्धांत"),
                RegionalAlmanacEdition("Maithili Vaidehi Panji", "मैथिली वैदेही पंचांग", "मधुबनी / जनकपुर", "विवाह एवं उपनयन शुद्ध दिन")
            ),
            signatureObservances = listOf("जुड़ि शीतल", "छठि महापर्व", "सामा-चकेवा", "जितिया", "जानकी नवमी"),
            overviewNote = "दरभंगा कामेश्वर सिंह मिथिला पंचांग के अनुसार विवाह मुहूर्त, छठि, जुड़ि शीतल एवं मैथिली पर्वों का विवरण।",
            eraYearForDate = { y, m, d -> vikramYear(y, m, 4, d) }
        ),
        "sat" to RegionalPanjikaProfile(
            languageCode = "sat",
            calendarTraditionTitle = "ᱥᱟᱱᱛᱟᱲᱤ ᱵᱚᱸᱜᱟ ᱥᱮᱨᱢᱟ ᱯᱟᱧᱡᱤ",
            nativeCalendarTitle = "ᱢᱟᱜᱷ ᱵᱚᱸᱜᱟ ᱥᱮᱨᱢᱟ ᱠᱟᱞᱮᱱᱰᱟᱨ",
            eraName = "Saka / Ol Chiki Era",
            nativeEraName = "ᱥᱮᱨᱢᱟ (Bonga Year)",
            monthSystem = "ᱵᱚᱸᱜᱟ ᱪᱟᱸᱫᱚ (Santali Lunar-Seasonal)",
            newYearName = "ᱢᱟᱜᱷ ᱥᱤᱢ / ᱵᱟᱦᱟ ᱯᱚᱨᱚᱵᱽ",
            almanacs = listOf(
                RegionalAlmanacEdition("Ol Chiki Bonga Panji", "ᱚᱞ ᱪᱤᱠᱤ ᱵᱚᱸᱜᱟ ᱯᱟᱧᱡᱤ", "ᱡᱷᱟᱲᱠᱷᱚᱸᱰ, ᱳᱰᱤᱥᱟ ᱟᱨ ᱵᱟᱝᱞᱟ", "ᱥᱟᱨᱱᱟ ᱥᱟᱱᱛᱟᱲᱤ ᱵᱚᱸᱜᱟ"),
                RegionalAlmanacEdition("Sohrae & Baha Festival Calendar", "ᱥᱚᱦᱨᱟᱭ ᱟᱨ ᱵᱟᱦᱟ ᱯᱚᱨᱚᱵᱽ", "ᱢᱚᱭᱩᱨᱵᱷᱚᱸᱡᱽ / ᱫᱩᱢᱠᱟ", "ᱪᱟᱥ ᱟᱨ ᱵᱚᱸᱜᱟ ᱯᱚᱨᱚᱵᱽ")
            ),
            signatureObservances = listOf("ᱥᱚᱦᱨᱟᱭ", "ᱵᱟᱦᱟ", "ᱠᱟᱨᱟᱢ", "ᱦᱩᱞ ᱢᱟᱦᱟ", "ᱥᱟᱠᱨᱟᱛ"),
            overviewNote = "ᱥᱟᱱᱛᱟᱲᱤ ᱵᱚᱸᱜᱟ ᱪᱟᱸᱫᱚ ᱟᱨ ᱚᱞ ᱪᱤᱠᱤ ᱞᱮᱠᱟᱛᱮ ᱵᱟᱦᱟ, ᱥᱚᱦᱨᱟᱭ, ᱠᱟᱨᱟᱢ ᱟᱨ ᱢᱟᱜᱷ ᱥᱤᱢ ᱯᱚᱨᱚᱵᱽ ᱨᱮᱭᱟᱜ ᱢᱟᱦᱟ ᱠᱚ।",
            eraYearForDate = ::sakaYear
        ),
        "ne" to RegionalPanjikaProfile(
            languageCode = "ne",
            calendarTraditionTitle = "नेपाली विक्रम संवत पञ्चाङ्ग",
            nativeCalendarTitle = "हिमालयन विक्रम संवत पात्रो",
            eraName = "Bikram Sambat (Solar)",
            nativeEraName = "विक्रम संवत (वि.सं.)",
            monthSystem = "वैशाख–चैत्र सौर संक्रान्ति",
            newYearName = "नयाँ वर्ष १ वैशाख",
            almanacs = listOf(
                RegionalAlmanacEdition("Bikram Sambat Toyanath Patro", "तोयनाथ पञ्चाङ्ग पात्रो", "सिक्किम, दार्जिलिङ व काठमाण्डू", "सूर्य सिद्धान्त संक्रान्ति"),
                RegionalAlmanacEdition("Sikkim Himali Patro", "सिक्किम हिमाली पात्रो", "गान्तोक", "ल्होसार, दशैँ व तिहार")
            ),
            signatureObservances = listOf("दशैँ", "तिहार", "माघे संक्रान्ति", "ल्होसार", "भानु जयन्ती"),
            overviewNote = "वैशाख १ बाट सुरु हुने विक्रम संवत पञ्चाङ्ग, एकादशी, औँसी, पूर्णिमा र सिक्किम-दार्जिलिङका प्रमुख पर्वहरू।",
            eraYearForDate = { y, m, d -> if (m > 4 || (m == 4 && d >= 14)) y + 57 else y + 56 }
        ),
        "kok" to RegionalPanjikaProfile(
            languageCode = "kok",
            calendarTraditionTitle = "कोंकणी पंचांग आनी संवसार पाडवो",
            nativeCalendarTitle = "गोंय आनी कारवार पंचांग",
            eraName = "Shalivahana Shaka",
            nativeEraName = "शालिवाहन शके",
            monthSystem = "अमांत (Amanta Lunar Months)",
            newYearName = "संवसार पाडवो (चैत्र शुद्ध प्रतिपदा)",
            almanacs = listOf(
                RegionalAlmanacEdition("Goa Gomantak Panchang", "गोंय गोमंतक पंचांग", "पणजी / मडगांव, गोंय", "अमांत दृक् पंचांग"),
                RegionalAlmanacEdition("Karwar & Konkan Kalnirnay", "कोंकणी दिनदर्शिका", "गोंय व उत्तर कन्नड", "शिगमो, चवथ आनी जात्रा")
            ),
            signatureObservances = listOf("संवसार पाडवो", "चवथ (गणेशोत्सव)", "शिगमो", "साओ जुआंव", "दिवाळी"),
            overviewNote = "गोंय आनी कोंकण किनारपट्टी खातीर शालिवाहन शके अमांत पंचांग, चवथ, शिगमो आनी देवस्थानांच्यो जात्रा.",
            eraYearForDate = ::sakaYear
        ),
        "sd" to RegionalPanjikaProfile(
            languageCode = "sd",
            calendarTraditionTitle = "سنڌي چيٽي چنڊ تقويم",
            nativeCalendarTitle = "چيٽي چنڊ ۽ وڪرم سنوت سنڌي پتر",
            eraName = "Vikram Samvat (Cheti Era)",
            nativeEraName = "وڪرم سنوت",
            monthSystem = "چاند شمسي سنڌي تقويم (Chet–Phagan)",
            newYearName = "چيٽي چنڊ (چيٽ مهينو)",
            almanacs = listOf(
                RegionalAlmanacEdition("Sindhi Cheti Chand Panjiri", "سنڌي چيٽي چنڊ پنجري", "الهاسنگر، گجرات ۽ راجسٿان", "جھوليلال اتسَو ۽ تٿيون"),
                RegionalAlmanacEdition("Sindhu Sabhyata Calendar", "سنڌو سڀيتا ڪئلينڊر", "سڄي هندستان ۾", "چاليھو، ٿڌڙي ۽ ايڪادشي")
            ),
            signatureObservances = listOf("چيٽي چنڊ", "چاليھو صاحب", "ٿڌڙي", "لال لوئي", "ديوآلي"),
            overviewNote = "ڀڳوان جھوليلال جي چيٽي چنڊ، چاليھي صاحب، ٿڌڙي ۽ روزاني پنچانگ جي سنڌي تقويم.",
            eraYearForDate = { y, m, d -> vikramYear(y, m, 3, d) }
        ),
        "doi" to RegionalPanjikaProfile(
            languageCode = "doi",
            calendarTraditionTitle = "डोगरी संक्रांति एवं डुग्गर पंचांग",
            nativeCalendarTitle = "जम्मू-डुग्गर संक्रांति पंचांग",
            eraName = "Vikram Samvat",
            nativeEraName = "विक्रम संवत",
            monthSystem = "सौर संक्रांति एवं पूर्णिमान्त",
            newYearName = "बैसाखी (बिस्सू संक्रांति)",
            almanacs = listOf(
                RegionalAlmanacEdition("Jammu Dharmarth Trust Panchang", "जम्मू धर्मार्थ ट्रस्ट पंचांग", "रघुनाथ मंदिर, जम्मू", "डुग्गर देसी संक्रांति"),
                RegionalAlmanacEdition("Himachal-Dogra Jyotish Patrika", "डुग्गर ज्योतिष पंचांग", "जम्मू, उधमपुर व कांगड़ा", "लोहड़ी, रली व मकर संक्रांति")
            ),
            signatureObservances = listOf("बैसाखी", "लोहड़ी", "झिड़ी मेला", "शिवरात्रि", "नवरात्रे (माता वैष्णो देवी)"),
            overviewNote = "जम्मू दे रघुनाथ मंदिर ते डुग्गर देसी संक्रांति पंजांग दे अनुसार लोहड़ी, बैसाखी, झिड़ी मेला ते एकादशी तिथियां.",
            eraYearForDate = { y, m, d -> vikramYear(y, m, 4, d) }
        ),
        "mni" to RegionalPanjikaProfile(
            languageCode = "mni",
            calendarTraditionTitle = "ꯃꯩꯇꯩ ꯃꯂꯤꯌꯥꯐꯝ ꯄꯥꯟꯖꯤ",
            nativeCalendarTitle = "ꯁꯅꯥꯃꯍꯤ ꯃꯂꯤꯌꯥꯐꯝ ꯀꯦꯂꯦꯟꯗꯔ",
            eraName = "Mariyapham (Meitei Era)",
            nativeEraName = "ꯃꯂꯤꯌꯥꯐꯝ ꯄꯥꯜꯆꯥ",
            monthSystem = "ꯁꯖꯤꯕꯨ–ꯂꯝꯇꯥ ꯊꯥ (Meitei Lunar)",
            newYearName = "ꯁꯖꯤꯕꯨ ꯆꯩꯔꯥꯑꯣꯕ (1 Sajibu)",
            almanacs = listOf(
                RegionalAlmanacEdition("Mariyapham Palcha Kumshing", "ꯃꯂꯤꯌꯥꯐꯝ ꯄꯥꯜꯆꯥ ꯀꯨꯝꯁꯤꯡ", "ꯏꯝꯐꯥꯜ, ꯃꯅꯤꯄꯨꯔ", "ꯁꯅꯥꯃꯍꯤ ꯂꯥꯏꯅꯤꯡ"),
                RegionalAlmanacEdition("Kang & Yaoshang Manipuri Calendar", "ꯀꯥꯡ ꯑꯃꯁꯨꯡ ꯌꯥꯑꯣꯁꯪ ꯄꯥꯟꯖꯤ", "ꯃꯅꯤꯄꯨꯔ", "ꯆꯩꯔꯥꯑꯣꯕ, ꯅꯤꯡꯉꯣꯜ ꯆꯥꯀꯧꯕ")
            ),
            signatureObservances = listOf("ꯁꯖꯤꯕꯨ ꯆꯩꯔꯥꯑꯣꯕ", "ꯌꯥꯑꯣꯁꯪ", "ꯀꯥꯡ", "ꯅꯤꯡꯉꯣꯜ ꯆꯥꯀꯧꯕ", "ꯃꯦꯔꯥ ꯆꯥꯑꯣꯔꯦꯜ ꯍꯧꯕ"),
            overviewNote = "ꯁꯖꯤꯕꯨꯗꯒꯤ ꯂꯝꯇꯥ ꯐꯥꯎꯕꯒꯤ ꯃꯩꯇꯩ ꯊꯥꯁꯤꯡ, ꯃꯂꯤꯌꯥꯐꯝ ꯄꯥꯜꯆꯥ ꯀꯨꯝꯁꯤꯡ, ꯆꯩꯔꯥꯑꯣꯕ ꯑꯃꯁꯨꯡ ꯅꯤꯡꯉꯣꯜ ꯆꯥꯀꯧꯕ ꯃꯇꯝꯁꯤꯡ।",
            eraYearForDate = { y, m, d -> mariyaphamYear(y, m, d) }
        ),
        "brx" to RegionalPanjikaProfile(
            languageCode = "brx",
            calendarTraditionTitle = "बड़ो बैसागु एवं संक्रांति पंचांग",
            nativeCalendarTitle = "बर' बिसागु आंथि पंचांग",
            eraName = "Bhaskarabda / Saka Samvat",
            nativeEraName = "शक संवत",
            monthSystem = "बैसागु सौर संक्रांति",
            newYearName = "बैसागु (Bwisagu New Year)",
            almanacs = listOf(
                RegionalAlmanacEdition("Bodoland Cultural Almanac", "बड़ोलैण्ड बैसागु पंचांग", "कोकराझार, असम", "बाथौ, खेराइ एवं बैसागु"),
                RegionalAlmanacEdition("Boro Lunar-Solar Patrika", "बर' तिथिमाला", "असम (BTR)", "डोमासि एवं मागो")
            ),
            signatureObservances = listOf("बैसागु", "खेराइ पूजा", "डोमासि", "गरजा पूजा", "बाथौ बरमा"),
            overviewNote = "कोकराझार ते असम के बड़ो समाज के लिए बैसागु, खेराइ, डोमासि एवं दैनिक तिथि-नक्षत्र की जानकारी।",
            eraYearForDate = ::bhaskarabdaYear
        ),
        "sa" to RegionalPanjikaProfile(
            languageCode = "sa",
            calendarTraditionTitle = "संस्कृत-शास्त्रीय दृक्-सिद्धान्त पञ्चाङ्गम्",
            nativeCalendarTitle = "वाराणसी-काञ्ची-शृङ्गेरी पञ्चाङ्गम्",
            eraName = "Vikram & Shalivahana Shaka",
            nativeEraName = "विक्रम संवत्सरः",
            monthSystem = "दृग्गणित चान्द्र-सौरम्",
            newYearName = "युगादिः — चैत्रशुक्लप्रतिपदा",
            almanacs = listOf(
                RegionalAlmanacEdition("Surya Siddhanta & Drik Panchangam", "सूर्यसिद्धान्त दृक्पञ्चाङ्गम्", "काशी एवं सार्वभौमम्", "लाहिड़ी चित्रापक्ष अयनांशः"),
                RegionalAlmanacEdition("Kashi Vidvat Parishad Panchangam", "काशी विद्वत्परिषद् पञ्चाङ्गम्", "वाराणसी", "शास्त्रीय व्रत-पर्व-मुहूर्ताः")
            ),
            signatureObservances = listOf("युगादिः", "गुरु-पूर्णिमा", "संस्कृतदिवसः", "मकरसङ्क्रान्तिः", "महाशिवरात्रिः"),
            overviewNote = "सूर्यसिद्धान्त-चित्रापक्ष-अयनांशम् अनुसरत् शास्त्रीयं पञ्चाङ्गम् — तिथिः, वारः, नक्षत्रम्, योगः, करणम् तथा अभिजिन्मुहूर्तः।",
            eraYearForDate = { y, m, d -> vikramYear(y, m, 3, d) }
        )
    )

    fun forLanguage(languageCode: String): RegionalPanjikaProfile =
        profilesByLanguage[languageCode.lowercase()] ?: profilesByLanguage.getValue("en")

    fun defaultAlmanacFor(languageCode: String): RegionalAlmanacEdition =
        forLanguage(languageCode).almanacs.first()

    fun resolveAlmanac(languageCode: String, almanacNameOrId: String?): RegionalAlmanacEdition {
        val profile = forLanguage(languageCode)
        if (almanacNameOrId.isNullOrBlank()) return profile.almanacs.first()
        return profile.almanacs.firstOrNull { edition ->
            edition.id.equals(almanacNameOrId, ignoreCase = true) ||
                edition.name.equals(almanacNameOrId, ignoreCase = true) ||
                edition.nativeName.equals(almanacNameOrId, ignoreCase = true)
        } ?: profile.almanacs.first()
    }

    fun allProfilesOrdered(languages: List<IndianLanguage>): List<Pair<IndianLanguage, RegionalPanjikaProfile>> =
        languages.map { lang -> lang to forLanguage(lang.code) }

    fun searchProfiles(
        query: String,
        languages: List<IndianLanguage>
    ): List<Pair<IndianLanguage, RegionalPanjikaProfile>> {
        val trimmed = query.trim().lowercase()
        val ordered = allProfilesOrdered(languages)
        if (trimmed.isEmpty()) return ordered
        return ordered.filter { (lang, profile) ->
            lang.englishName.lowercase().contains(trimmed) ||
                lang.nativeName.lowercase().contains(trimmed) ||
                lang.scriptName.lowercase().contains(trimmed) ||
                lang.regionLabel.lowercase().contains(trimmed) ||
                profile.calendarTraditionTitle.lowercase().contains(trimmed) ||
                profile.nativeCalendarTitle.lowercase().contains(trimmed) ||
                profile.eraName.lowercase().contains(trimmed) ||
                profile.nativeEraName.lowercase().contains(trimmed) ||
                profile.monthSystem.lowercase().contains(trimmed) ||
                profile.almanacs.any { almanac ->
                    almanac.name.lowercase().contains(trimmed) ||
                        almanac.nativeName.lowercase().contains(trimmed) ||
                        almanac.origin.lowercase().contains(trimmed) ||
                        almanac.calculationTradition.lowercase().contains(trimmed)
                }
        }
    }
}
