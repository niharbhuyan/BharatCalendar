package com.example.data.holidays

import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry

/**
 * Traditional and civil calendar systems of India mapped to national holidays,
 * regional festivals, cultural events, and India's 22 Scheduled Languages + English.
 */
enum class IndianCalendarSystem(
    val defaultName: String,
    val shortCode: String,
    val primaryEraName: String,
    val calculationBasis: String
) {
    GREGORIAN_CIVIL(
        defaultName = "Gregorian & National Civil",
        shortCode = "Civil / Saka",
        primaryEraName = "Common Era (CE)",
        calculationBasis = "Solar Civil & Indian National Calendar"
    ),
    VIKRAM_SAMVAT_LUNAR(
        defaultName = "Vikram Samvat Lunar",
        shortCode = "Vikram Samvat",
        primaryEraName = "Vikram Samvat (Purnimanta)",
        calculationBasis = "Lunisolar Tithi & Sidereal Nakshatra"
    ),
    SHAKA_SAMVAT_NATIONAL(
        defaultName = "Shalivahana Shaka (Amanta)",
        shortCode = "Shaka Era",
        primaryEraName = "Shalivahana Shaka",
        calculationBasis = "Amanta Lunisolar & Saka Samvat"
    ),
    TAMIL_SOLAR_VAKYA(
        defaultName = "Tamil Solar Vakya",
        shortCode = "Tamil Solar",
        primaryEraName = "Thiruvalluvar Aandu",
        calculationBasis = "Sidereal Solar Ingress (Vakya / Thirukkanidam)"
    ),
    MALAYALAM_KOLLAVARSHAM(
        defaultName = "Malayalam Kollavarsham",
        shortCode = "Kollavarsham",
        primaryEraName = "Kollam Era (ME)",
        calculationBasis = "Kerala Sidereal Solar & Nakshatra"
    ),
    BENGALI_BANGABDA(
        defaultName = "Bengali Bangabda Panjika",
        shortCode = "Bangabda",
        primaryEraName = "Bangabda",
        calculationBasis = "Surya Siddhanta Solar & Tithi"
    ),
    ODIA_ANKA_BIRAJA(
        defaultName = "Odia Anka & Biraja Panjika",
        shortCode = "Odia Panjika",
        primaryEraName = "Odia Anka / Sakabda",
        calculationBasis = "Puri Suryasiddhanta Solar & Purnimanta"
    ),
    ASSAMESE_BHASKARABDA(
        defaultName = "Assamese Bhaskarabda",
        shortCode = "Bhaskarabda",
        primaryEraName = "Bhaskarabda",
        calculationBasis = "Kamarupa Solar Ingress & Lunar"
    ),
    NANAKSHAHI_SIKH(
        defaultName = "Nanakshahi & Bikrami",
        shortCode = "Nanakshahi",
        primaryEraName = "Nanakshahi Samvat",
        calculationBasis = "Tropical-Solar & Bikrami Lunar"
    ),
    HIJRI_ISLAMIC_LUNAR(
        defaultName = "Hijri Islamic Lunar",
        shortCode = "Hijri Lunar",
        primaryEraName = "Hijri (AH)",
        calculationBasis = "Pure Synodic Crescent Lunar"
    ),
    JAIN_VIR_NIRVANA(
        defaultName = "Jain Vir Nirvana Samvat",
        shortCode = "Vir Nirvana",
        primaryEraName = "Vir Nirvana Samvat",
        calculationBasis = "Lunisolar Tithi (Kalyanak)"
    ),
    BUDDHIST_HIMALAYAN_LUNAR(
        defaultName = "Buddhist & Himalayan Lunar",
        shortCode = "Buddha / Losar",
        primaryEraName = "Buddha Sasana / Bod-Gyalpo",
        calculationBasis = "Lunisolar Full-Moon & Tibetan Phugpa"
    ),
    PARSI_SHENSHAI_FASLI(
        defaultName = "Parsi Shenshai & Fasli",
        shortCode = "Shenshai / Fasli",
        primaryEraName = "Yazdegerdi Era",
        calculationBasis = "365-Day Zoroastrian Solar"
    );

    fun localizedName(languageCode: String): String {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return IndianCalendarSystemMapper.localizedSystemName(this, code)
    }

    fun localizedBadge(languageCode: String): String {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return IndianCalendarSystemMapper.localizedSystemBadge(this, code)
    }

    fun primaryLanguageCodes(): List<String> = when (this) {
        GREGORIAN_CIVIL -> listOf("en", "hi", "ta", "bn", "mr", "te", "kn", "ml", "gu", "or", "pa", "as", "ur")
        VIKRAM_SAMVAT_LUNAR -> listOf("hi", "gu", "mai", "ne", "doi", "sa", "sd", "pa", "sat", "brx", "mni", "en")
        SHAKA_SAMVAT_NATIONAL -> listOf("mr", "te", "kn", "kok", "hi", "sa", "en")
        TAMIL_SOLAR_VAKYA -> listOf("ta", "en")
        MALAYALAM_KOLLAVARSHAM -> listOf("ml", "en")
        BENGALI_BANGABDA -> listOf("bn", "sat", "ne", "mni", "en")
        ODIA_ANKA_BIRAJA -> listOf("or", "sat", "en")
        ASSAMESE_BHASKARABDA -> listOf("as", "brx", "en")
        NANAKSHAHI_SIKH -> listOf("pa", "hi", "doi", "en")
        HIJRI_ISLAMIC_LUNAR -> listOf("ur", "ks", "sd", "hi", "bn", "ml", "ta", "te", "en")
        JAIN_VIR_NIRVANA -> listOf("hi", "gu", "mr", "kn", "sa", "en")
        BUDDHIST_HIMALAYAN_LUNAR -> listOf("ne", "ks", "hi", "mr", "bn", "en")
        PARSI_SHENSHAI_FASLI -> listOf("gu", "mr", "en")
    }
}

/**
 * Complete bidirectional mapping connecting every Indian festival, national holiday,
 * and cultural event to its governing Calendar System and primary Indian Languages.
 */
object IndianCalendarSystemMapper {

    private fun isDevanagariGroup(code: String): Boolean =
        code in setOf("hi", "mr", "sa", "ne", "mai", "kok", "doi", "brx")

    private val systemNamesDevanagari = mapOf(
        IndianCalendarSystem.GREGORIAN_CIVIL to "ग्रेगोरियन एवं राष्ट्रीय शक संवत",
        IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "विक्रम संवत (पूर्णिमांत/अमांत पंचांग)",
        IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "शालिवाहन शक एवं राष्ट्रीय संवत",
        IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "तमिल सौर (तिरुवल्लुवर) पंचांग",
        IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "मलयालम कोल्लवर्षम् (सौर)",
        IndianCalendarSystem.BENGALI_BANGABDA to "बांग्ला बंगाब्द पंजिका",
        IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ओड़िया अंक एवं बिरजा पंजिका",
        IndianCalendarSystem.ASSAMESE_BHASKARABDA to "असमिया भास्कराब्द पंजिका",
        IndianCalendarSystem.NANAKSHAHI_SIKH to "सिख नानकशाही एवं बिक्रमी संवत",
        IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "हिजरी इस्लामी चंद्र कैलेंडर",
        IndianCalendarSystem.JAIN_VIR_NIRVANA to "जैन वीर निर्वाण संवत",
        IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "बौद्ध एवं हिमालयी चंद्र (लोसर)",
        IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "पारसी शहंशाही / फसली कैलेंडर"
    )

    private val systemNamesByScript: Map<String, Map<IndianCalendarSystem, String>> = mapOf(
        "bn" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "গ্রেগরিয়ান ও জাতীয় শকাব্দ",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "বিক্রম সংবৎ চান্দ্র পঞ্জিকা",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "শালিবাहन শকাব্দ পঞ্জিকা",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "তামিল সৌর (তিরুভল্লুবর) পঞ্জিকা",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "মালয়ালম কোল্লবর্ষম্",
            IndianCalendarSystem.BENGALI_BANGABDA to "বাংলা বঙ্গাব্দ পঞ্জিকা",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ওড়িয়া অঙ্ক ও বিরজা পঞ্জিকা",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "অসমীয়া ভাস্করাব্দ পঞ্জিকা",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "শিখ নানকশাহী জন্ত্রী",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "হিজরি ইসলামি চান্দ্র বর্ষপঞ্জি",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "জৈন বীর নির্বাণ সংবৎ",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "বৌদ্ধ ও হিমালয়ী চান্দ্র বর্ষপঞ্জি",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "পার্সি শাহেনশাহী / ফসলি বর্ষপঞ্জি"
        ),
        "te" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "గ్రెగోరియన్ & జాతీయ శక క్యాలెండర్",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "విక్రమ సంవత్ చంద్ర పంచాంగం",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "శాలివాహన శక (అమాంత) పంచాంగం",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "తమిళ సౌర (తిరువళ్ళువర్) పంచాంగం",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "మలయాళ కొల్లవర్షం",
            IndianCalendarSystem.BENGALI_BANGABDA to "బెంగాలీ బంగాబ్ద పంజిక",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ఒడియా అంక & బిరజ పంజిక",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "అస్సామీ భాస్కరాబ్ద పంజిక",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "సిక్కు నానక్‌షాహి క్యాలెండర్",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "హిజ్రీ ఇస్లామిక్ చంద్ర క్యాలెండర్",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "జైన వీర నిర్వాణ సంవత్",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "బౌద్ధ & హిమాలయ చంద్ర క్యాలెండర్",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "పార్సీ షెహెన్‌షాహి క్యాలెండర్"
        ),
        "ta" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "கிரிகோரியன் & தேசிய சக ஆண்டு",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "விக்ரம சம்வத் சந்திர பஞ்சாங்கம்",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "சாலிவாகன சக பஞ்சாங்கம்",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "தமிழ் சூரிய வாக்கிய & திருவள்ளுவர் ஆண்டு",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "மலையாள கொல்லவருடம்",
            IndianCalendarSystem.BENGALI_BANGABDA to "வங்காள பங்காப்த பஞ்சாங்கம்",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ஒடியா அங்க பஞ்சிகா",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "அசாமிய பாஸ்கராப்த நாட்காட்டி",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "சீக்கிய நானக்ஷாஹி நாட்காட்டி",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "ஹிஜ்ரி இஸ்லாமிய சந்திர நாட்காட்டி",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "சமண வீர நிர்வாண சம்வத்",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "பௌத்த & இமயமலை சந்திர நாட்காட்டி",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "பார்சி ஷெஹென்ஷாஹி நாட்காட்டி"
        ),
        "ur" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "عیسوی اور بھارتی قومی شکا کیلنڈر",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "بکرمی سموت قمری پنچانگ",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "شالیواہن شکا پنچانگ",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "تمل شمسی کیلنڈر",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "ملیالم کولا ورشم",
            IndianCalendarSystem.BENGALI_BANGABDA to "بنگالی بنگابدا کیلنڈر",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "اڑیہ انکا پنچانگ",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "آسامی بھاسکرابدا",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "سکھ نانک شاہی کیلنڈر",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "ہجری اسلامی قمری کیلنڈر",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "جین ویر نروان سموت",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "بدھ مت اور ہمالیائی قمری کیلنڈر",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "پارسی شہنشاہی / فصلی کیلنڈر"
        ),
        "gu" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "ગ્રેગોરિયન અને રાષ્ટ્રીય શક સંવત",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "ગુજરાતી વિક્રમ સંવત પંચાંગ",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "શાલિવાહન શક પંચાંગ",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "તમિલ સૌર વાક્ય પંચાંગ",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "મલયાલમ કોલ્લવર્ષમ્",
            IndianCalendarSystem.BENGALI_BANGABDA to "બંગાળી બંગાબ્દ પંજિકા",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ઓડિયા અંક પંજિકા",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "આસામી ભાસ્કરાબ્દ",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "શીખ નાનકશાહી કેલેન્ડર",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "હિજરી ઇસ્લામિક ચંદ્ર કેલેન્ડર",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "જૈન વીર નિર્વાણ સંવત",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "બૌદ્ધ અને હિમાલયી ચંદ્ર કેલેન્ડર",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "પારસી શહેનશાહી / ફસલી કેલેન્ડર"
        ),
        "kn" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "ಗ್ರೆಗೋರಿಯನ್ ಮತ್ತು ರಾಷ್ಟ್ರೀಯ ಶಕ ಕ್ಯಾಲೆಂಡರ್",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "ವಿಕ್ರಮ ಸಂವತ್ ಚಂದ್ರ ಪಂಚಾಂಗ",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "ಶಾಲಿವಾಹನ ಶಕ (ಚಾಂದ್ರಮಾನ) ಪಂಚಾಂಗ",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "ತಮಿಳು ಸೌರ ಪಂಚಾಂಗ",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "ಮಲಯಾಳಂ ಕೊಲ್ಲವರ್ಷ",
            IndianCalendarSystem.BENGALI_BANGABDA to "ಬಂಗಾಳಿ ಬಂಗಾಬ್ದ ಪಂಜಿಕಾ",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ಒಡಿಯಾ ಅಂಕ ಪಂಜಿಕಾ",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "ಅಸ್ಸಾಮಿ ಭಾಸ್ಕರಾಬ್ದ",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "ಸಿಖ್ ನಾನಕ್‌ಶಾಹಿ ಕ್ಯಾಲೆಂಡರ್",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "ಹಿಜರಿ ಇಸ್ಲಾಮಿಕ್ ಚಂದ್ರ ಕ್ಯಾಲೆಂಡರ್",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "ಜೈನ ವೀರ ನಿರ್ವಾಣ ಸಂವತ್",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "ಬೌದ್ಧ ಮತ್ತು ಹಿಮಾಲಯ ಚಂದ್ರ ಕ್ಯಾಲೆಂಡರ್",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "ಪಾರ್ಸಿ ಶೆಹೆನ್‌ಶಾಹಿ ಕ್ಯಾಲೆಂಡರ್"
        ),
        "or" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "ଗ୍ରେଗୋରିଆନ୍ ଓ ଜାତୀୟ ଶକାବ୍ଦ",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "ବିକ୍ରମ ସମ୍ବତ୍ ଚାନ୍ଦ୍ର ପଞ୍ଚାଙ୍ଗ",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "ଶାଳିବାହନ ଶକାବ୍ଦ ପଞ୍ଚାଙ୍ଗ",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "ତାମିଲ ସୌର ପଞ୍ଚାଙ୍ଗ",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "ମାଲାୟାଲମ୍ କୋଲ୍ଲବର୍ଷମ୍",
            IndianCalendarSystem.BENGALI_BANGABDA to "ବଙ୍ଗଳା ବଙ୍ଗାବ୍ଦ ପାଞ୍ଜି",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ଓଡ଼ିଆ ଅଙ୍କ (କୋହିନୂର ଓ ବିରଜା) ପାଞ୍ଜି",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "ଅସମୀୟା ଭାସ୍କରାବ୍ଦ ପାଞ୍ଜି",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "ଶିଖ ନାନକଶାହୀ କ୍ୟାଲେଣ୍ଡର",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "ହିଜରୀ ଇସଲାମୀୟ ଚାନ୍ଦ୍ର କ୍ୟାଲେଣ୍ଡର",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "ଜୈନ ବୀର ନିର୍ବାଣ ସମ୍ବତ୍",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "ବୌଦ୍ଧ ଓ ହିମାଳୟ ଚାନ୍ଦ୍ର କ୍ୟାଲେଣ୍ଡର",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "ପାର୍ସୀ ଶହନଶାହୀ କ୍ୟାଲେଣ୍ଡର"
        ),
        "ml" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "ഗ്രിഗോറിയൻ & ദേശീയ ശക കലണ്ടർ",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "വിക്രമ സംവത് ചാന്ദ്ര പഞ്ചാംഗം",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "ശാലിവാഹന ശക പഞ്ചാംഗം",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "തമിഴ് സൗര വാക്യ പഞ്ചാംഗം",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "മലയാളം കൊല്ലവർഷം (സൗര)",
            IndianCalendarSystem.BENGALI_BANGABDA to "ബംഗാളി ബംഗാബ്ദ പഞ്ചിക",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ഒഡിയ അങ്ക പഞ്ചിക",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "ആസാമീസ് ഭാസ്കരാബ്ദ",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "സിഖ് നാനക്‌ഷാഹി കലണ്ടർ",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "ഹിജ്റ ഇസ്‌ലാമിക ചാന്ദ്ര കലണ്ടർ",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "ജൈന വീര നിർവാണ സംവത്",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "ബുദ്ധമത & ഹിമാലയൻ ചാന്ദ്ര കലണ്ടർ",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "പാർസി ഷെഹൻഷാഹി കലണ്ടർ"
        ),
        "pa" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "ਗ੍ਰੇਗੋਰੀਅਨ ਅਤੇ ਰਾਸ਼ਟਰੀ ਸ਼ਕ ਕੈਲੰਡਰ",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "ਬਿਕ੍ਰਮੀ ਸੰਮਤ ਚੰਦਰ ਪੰਚਾਂਗ",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "ਸ਼ਾਲੀਵਾਹਨ ਸ਼ਕ ਪੰਚਾਂਗ",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "ਤਮਿਲ ਸੂਰਜੀ ਪੰਚਾਂਗ",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "ਮਲਿਆਲਮ ਕੋਲਾਵਰਸ਼ਮ",
            IndianCalendarSystem.BENGALI_BANGABDA to "ਬੰਗਾਲੀ ਬੰਗਾਬਦਾ ਪੰਜਿਕਾ",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ਓਡੀਆ ਅੰਕ ਪੰਜਿਕਾ",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "ਅਸਾਮੀ ਭਾਸਕਰਾਬਦਾ",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "ਨਾਨਕਸ਼ਾਹੀ ਸਿੱਖ ਅਤੇ ਬਿਕ੍ਰਮੀ ਜੰਤਰੀ",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "ਹਿਜਰੀ ਇਸਲਾਮੀ ਚੰਦਰ ਕੈਲੰਡਰ",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "ਜੈਨ ਵੀਰ ਨਿਰਵਾਣ ਸੰਮਤ",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "ਬੋਧੀ ਅਤੇ ਹਿਮਾਲੀਅਨ ਚੰਦਰ ਕੈਲੰਡਰ",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "ਪਾਰਸੀ ਸ਼ਹਿਨਸ਼ਾਹੀ ਕੈਲੰਡਰ"
        ),
        "as" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "গ্ৰেগৰিয়ান আৰু ৰাষ্ট্ৰীয় শকাব্দ",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "বিক্ৰম সংৱৎ চন্দ্ৰ পঞ্জিকা",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "শালিৱাহন শকাব্দ পঞ্জিকা",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "তামিল সৌৰ পঞ্জিকা",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "মালয়ালম কোল্লবৰ্ষম্",
            IndianCalendarSystem.BENGALI_BANGABDA to "বঙালী বঙ্গাব্দ পঞ্জিকা",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ওড়িয়া অংক পঞ্জিকা",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "অসমীয়া ভাস্কৰাব্দ পঞ্জিকা",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "শিখ নানকশাহী জন্ত্ৰী",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "হিজৰী ইছলামিক চন্দ্ৰ বৰ্ষপঞ্জী",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "জৈন বীৰ নিৰ্বাণ সংৱৎ",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "বৌদ্ধ আৰু হিমালয় চন্দ্ৰ বৰ্ষপঞ্জী",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "পাৰ্চী শ্বহনশ্বাহী বৰ্ষপঞ্জী"
        ),
        "sat" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "ᱤᱝᱨᱟᱹᱡᱤ ᱟᱨ ᱡᱟᱹᱛᱤᱭᱟᱹᱨᱤ ᱥᱚᱠ ᱯᱟᱸᱡᱤ",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "ᱵᱤᱠᱨᱚᱢ ᱥᱚᱢᱵᱚᱛ ᱪᱟᱸᱫᱚ ᱯᱟᱸᱡᱤ",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "ᱥᱟᱞᱤᱵᱟᱦᱚᱱ ᱥᱚᱠ ᱯᱟᱸᱡᱤ",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "ᱛᱟᱢᱤᱞ ᱥᱤᱧ ᱪᱟᱸᱫᱚ ᱯᱟᱸᱡᱤ",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "ᱢᱚᱞᱚᱭᱟᱞᱚᱢ ᱠᱚᱞᱞᱚᱵᱚᱨᱥᱚᱢ",
            IndianCalendarSystem.BENGALI_BANGABDA to "ᱵᱟᱝᱞᱟ ᱵᱚᱝᱜᱟᱵᱫᱚ ᱯᱟᱸᱡᱤ",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ᱳᱰᱤᱭᱟ ᱚᱝᱠᱚ ᱯᱟᱸᱡᱤ",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "ᱚᱥᱚᱢᱤᱭᱟ ᱵᱷᱟᱥᱠᱚᱨᱟᱵᱫᱚ",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "ᱥᱤᱠᱷ ᱱᱟᱱᱚᱠᱥᱟᱦᱤ ᱯᱟᱸᱡᱤ",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "ᱦᱤᱡᱽᱨᱤ ᱤᱥᱞᱟᱢᱤ ᱪᱟᱸᱫᱚ ᱯᱟᱸᱡᱤ",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "ᱡᱚᱭᱱ ᱵᱤᱨ ᱱᱤᱨᱵᱟᱱ ᱥᱚᱢᱵᱚᱛ",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "ᱵᱚᱣᱫᱷᱚ ᱪᱟᱸᱫᱚ ᱯᱟᱸᱡᱤ",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "ᱯᱟᱨᱥᱤ ᱥᱚᱦᱚᱱᱥᱟᱦᱤ ᱯᱟᱸᱡᱤ"
        ),
        "mni" to mapOf(
            IndianCalendarSystem.GREGORIAN_CIVIL to "ꯒ꯭ꯔꯦꯒꯣꯔꯤꯌꯥꯟ ꯑꯃꯁꯨꯡ ꯁꯀꯥ ꯊꯥꯄꯥꯜ",
            IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "ꯕꯤꯀ꯭ꯔꯝ ꯁꯝꯕꯠ ꯊꯥꯄꯥꯜ",
            IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "ꯁꯥꯂꯤꯕꯥꯍꯟ ꯁꯀꯥ ꯄꯟꯆꯥꯡ",
            IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "ꯇꯃꯤꯜ ꯅꯨꯃꯤꯠ ꯄꯟꯆꯥꯡ",
            IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "ꯃꯂꯌꯥꯂꯝ ꯀꯣꯜꯂꯕꯔꯁꯝ",
            IndianCalendarSystem.BENGALI_BANGABDA to "ꯕꯦꯡꯒꯂꯤ ꯕꯡꯒꯥꯕꯗ ꯄꯟꯖꯤꯀꯥ",
            IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ꯑꯣꯗꯤꯌꯥ ꯑꯡꯀ ꯄꯟꯖꯤꯀꯥ",
            IndianCalendarSystem.ASSAMESE_BHASKARABDA to "ꯑꯁꯥꯃꯤꯁ ꯚꯥꯁ꯭ꯀꯔꯥꯕꯗ",
            IndianCalendarSystem.NANAKSHAHI_SIKH to "ꯁꯤꯈ ꯅꯥꯅꯛꯁꯥꯍꯤ ꯊꯥꯄꯥꯜ",
            IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "ꯍꯤꯖꯔꯤ ꯏꯁꯂꯥꯃꯤꯛ ꯊꯥꯄꯥꯜ",
            IndianCalendarSystem.JAIN_VIR_NIRVANA to "ꯖꯩꯟ ꯕꯤꯔ ꯅꯤꯔꯚꯥꯟ ꯁꯝꯕꯠ",
            IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "ꯕꯧꯙ ꯂꯣꯁꯔ ꯊꯥꯄꯥꯜ",
            IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "ꯄꯥꯔꯁꯤ ꯁꯍꯦꯟꯁꯥꯍꯤ ꯊꯥꯄꯥꯜ"
        )
    )

    private val shortBadgesDevanagari = mapOf(
        IndianCalendarSystem.GREGORIAN_CIVIL to "राष्ट्रीय / सिविल",
        IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR to "विक्रम संवत",
        IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL to "शालिवाहन शक",
        IndianCalendarSystem.TAMIL_SOLAR_VAKYA to "तमिल सौर",
        IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM to "कोल्लवर्षम्",
        IndianCalendarSystem.BENGALI_BANGABDA to "बंगाब्द",
        IndianCalendarSystem.ODIA_ANKA_BIRAJA to "ओड़िया पंजिका",
        IndianCalendarSystem.ASSAMESE_BHASKARABDA to "भास्कराब्द",
        IndianCalendarSystem.NANAKSHAHI_SIKH to "नानकशाही",
        IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR to "हिजरी चंद्र",
        IndianCalendarSystem.JAIN_VIR_NIRVANA to "वीर निर्वाण",
        IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR to "बौद्ध / लोसर",
        IndianCalendarSystem.PARSI_SHENSHAI_FASLI to "शहंशाही / फसली"
    )

    fun localizedSystemName(system: IndianCalendarSystem, languageCode: String): String {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return when {
            code == "en" -> system.defaultName
            isDevanagariGroup(code) -> systemNamesDevanagari[system] ?: system.defaultName
            code in setOf("ur", "ks", "sd") -> systemNamesByScript["ur"]?.get(system) ?: system.defaultName
            else -> systemNamesByScript[code]?.get(system) ?: system.defaultName
        }
    }

    fun localizedSystemBadge(system: IndianCalendarSystem, languageCode: String): String {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return when {
            code == "en" -> system.shortCode
            isDevanagariGroup(code) -> shortBadgesDevanagari[system] ?: system.shortCode
            else -> localizedSystemName(system, code)
        }
    }

    /**
     * Deterministically maps each Indian festival, national holiday, or cultural observance
     * to its governing traditional or civil Indian calendar system.
     */
    fun calendarSystemFor(holiday: HolidayRecord): IndianCalendarSystem {
        val key = holiday.canonicalPreferenceKey()
        val combined = "${holiday.tradition} ${holiday.defaultName}".lowercase()

        when (holiday.religion) {
            HolidayReligion.ISLAMIC -> return IndianCalendarSystem.HIJRI_ISLAMIC_LUNAR
            HolidayReligion.SIKH -> return IndianCalendarSystem.NANAKSHAHI_SIKH
            HolidayReligion.JAIN -> return IndianCalendarSystem.JAIN_VIR_NIRVANA
            HolidayReligion.BUDDHIST -> return IndianCalendarSystem.BUDDHIST_HIMALAYAN_LUNAR
            HolidayReligion.PARSI_ZOROASTRIAN -> return IndianCalendarSystem.PARSI_SHENSHAI_FASLI
            HolidayReligion.CHRISTIAN -> return IndianCalendarSystem.GREGORIAN_CIVIL
            HolidayReligion.CIVIC_CULTURAL -> {
                return when {
                    key in setOf("bohag_bihu_assam", "magh_bihu", "kati_bihu", "ali_aye_ligang") ->
                        IndianCalendarSystem.ASSAMESE_BHASKARABDA
                    key in setOf("sarhul", "karma_puja") ->
                        IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR
                    "saka" in combined || "chaitra" in combined ->
                        IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL
                    else -> IndianCalendarSystem.GREGORIAN_CIVIL
                }
            }
            HolidayReligion.HINDU -> {
                return when {
                    key in setOf("pongal", "thaipusam", "masi_magam", "aadi_perukku", "karthigai_deepam") ||
                        (holiday.states.isNotEmpty() && holiday.states.all { it in setOf(IndianState.TAMIL_NADU, IndianState.PUDUCHERRY) }) ->
                        IndianCalendarSystem.TAMIL_SOLAR_VAKYA

                    key in setOf("onam", "thrissur_pooram") ||
                        (holiday.states.isNotEmpty() && holiday.states.all { it in setOf(IndianState.KERALA, IndianState.LAKSHADWEEP) }) ->
                        IndianCalendarSystem.MALAYALAM_KOLLAVARSHAM

                    key in setOf("durga_puja_ashtami", "rabindra_jayanti") ||
                        (holiday.states.isNotEmpty() && holiday.states.all { it in setOf(IndianState.WEST_BENGAL, IndianState.TRIPURA) }) ->
                        IndianCalendarSystem.BENGALI_BANGABDA

                    key in setOf("rath_yatra", "raja_parba", "nuakhai", "dev_deepawali_boita_bandana") ||
                        (holiday.states.isNotEmpty() && holiday.states.all { it == IndianState.ODISHA }) ->
                        IndianCalendarSystem.ODIA_ANKA_BIRAJA

                    key in setOf("magh_bihu", "bohag_bihu_assam", "ambubachi_mela", "kati_bihu") ||
                        (holiday.states.isNotEmpty() && holiday.states.all { it == IndianState.ASSAM }) ->
                        IndianCalendarSystem.ASSAMESE_BHASKARABDA

                    key in setOf("ugadi_gudi_padwa", "ganesh_chaturthi", "bathukamma", "bonalu", "ashadhi_ekadashi", "shigmo") ->
                        IndianCalendarSystem.SHAKA_SAMVAT_NATIONAL

                    else -> IndianCalendarSystem.VIKRAM_SAMVAT_LUNAR
                }
            }
        }
    }

    /**
     * Resolves the ordered list of Indian languages most directly associated with [holiday],
     * uniting its calendar system, states of observance, and cultural tradition.
     */
    fun associatedLanguagesFor(holiday: HolidayRecord): List<IndianLanguage> {
        val codes = linkedSetOf<String>()
        val key = holiday.canonicalPreferenceKey()

        // 1. State-specific primary language mappings across all 28 States + 8 UTs
        if (!holiday.isPanIndia()) {
            holiday.states.forEach { state ->
                codes.addAll(stateLanguageCodes(state))
            }
        }

        // 2. Festival/community-specific linguistic heritage overrides
        when (key) {
            "chhath_puja" -> codes.addAll(listOf("hi", "mai", "ne", "sa"))
            "baisakhi_vishu_puthandu_bihu" -> codes.addAll(listOf("pa", "ml", "ta", "as", "bn", "or"))
            "ugadi_gudi_padwa" -> codes.addAll(listOf("te", "kn", "mr", "kok", "sd"))
            "lohri", "maghi_sikh", "hola_mohalla" -> codes.addAll(listOf("pa", "hi", "doi"))
            "sarhul", "karma_puja" -> codes.addAll(listOf("sat", "hi", "or", "bn"))
            "yaoshang" -> codes.addAll(listOf("mni", "en"))
            "losar", "saga_dawa", "pang_lhabsol", "losoong_sikkim" -> codes.addAll(listOf("ne", "hi", "ks"))
            "shigmo", "feast_st_francis_xavier", "goa_liberation_day" -> codes.addAll(listOf("kok", "mr"))
            "bihu", "magh_bihu", "bohag_bihu_assam", "kati_bihu" -> codes.addAll(listOf("as", "brx"))
            "vasant_panchami", "ram_navami", "janmashtami", "diwali", "holi", "gita_jayanti" ->
                codes.addAll(listOf("hi", "sa", "gu", "mr", "bn", "te", "kn", "ta", "or", "ml", "pa"))
        }

        // 3. Calendar system & religion fallback/expansion
        val sys = calendarSystemFor(holiday)
        if (holiday.isPanIndia() || codes.isEmpty()) {
            codes.addAll(sys.primaryLanguageCodes())
        } else {
            codes.add("en")
        }

        return codes.map { IndianLanguageRegistry.byCode(it) }.distinctBy { it.code }
    }

    private fun stateLanguageCodes(state: IndianState): List<String> = when (state) {
        IndianState.ALL_INDIA -> listOf("en", "hi")
        IndianState.ANDHRA_PRADESH, IndianState.TELANGANA -> listOf("te", "ur", "hi")
        IndianState.ARUNACHAL_PRADESH -> listOf("en", "as", "hi")
        IndianState.ASSAM -> listOf("as", "brx", "bn")
        IndianState.BIHAR -> listOf("hi", "mai", "ur")
        IndianState.CHHATTISGARH -> listOf("hi", "sat")
        IndianState.GOA -> listOf("kok", "mr", "en")
        IndianState.GUJARAT -> listOf("gu", "sd")
        IndianState.HARYANA -> listOf("hi", "pa")
        IndianState.HIMACHAL_PRADESH -> listOf("hi", "doi", "pa")
        IndianState.JHARKHAND -> listOf("hi", "sat", "mai", "bn")
        IndianState.KARNATAKA -> listOf("kn", "kok", "ur")
        IndianState.KERALA, IndianState.LAKSHADWEEP -> listOf("ml", "en")
        IndianState.MADHYA_PRADESH, IndianState.RAJASTHAN, IndianState.UTTARAKHAND -> listOf("hi", "sa")
        IndianState.MAHARASHTRA -> listOf("mr", "kok", "gu", "hi")
        IndianState.MANIPUR -> listOf("mni", "en")
        IndianState.MEGHALAYA, IndianState.MIZORAM, IndianState.NAGALAND -> listOf("en", "hi")
        IndianState.ODISHA -> listOf("or", "sat")
        IndianState.PUNJAB, IndianState.CHANDIGARH -> listOf("pa", "hi", "doi")
        IndianState.SIKKIM -> listOf("ne", "en", "hi")
        IndianState.TAMIL_NADU, IndianState.PUDUCHERRY -> listOf("ta", "en")
        IndianState.TRIPURA -> listOf("bn", "kok", "en")
        IndianState.UTTAR_PRADESH, IndianState.DELHI -> listOf("hi", "ur", "sa")
        IndianState.WEST_BENGAL -> listOf("bn", "ne", "sat")
        IndianState.JAMMU_KASHMIR -> listOf("ks", "doi", "ur")
        IndianState.LADAKH -> listOf("ks", "hi", "en")
        IndianState.ANDAMAN_NICOBAR -> listOf("hi", "bn", "ta", "en")
        IndianState.DADRA_NAGAR_DAMAN_DIU -> listOf("gu", "mr", "hi")
    }

    /**
     * Groups all holidays for [year] by their governing [IndianCalendarSystem].
     */
    fun calendarSystemSummaryForYear(year: Int): Map<IndianCalendarSystem, List<HolidayRecord>> {
        val allYear = RegionalCulturalGuide.allHolidaysForYear(year)
        return allYear.groupBy { calendarSystemFor(it) }
    }
}

fun HolidayRecord.calendarSystem(): IndianCalendarSystem =
    IndianCalendarSystemMapper.calendarSystemFor(this)

fun HolidayRecord.mappedIndianLanguages(): List<IndianLanguage> =
    IndianCalendarSystemMapper.associatedLanguagesFor(this)
