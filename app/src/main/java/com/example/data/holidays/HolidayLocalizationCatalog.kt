package com.example.data.holidays

import com.example.localization.I18nFormatter
import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguage

/**
 * Complete 12-language Indic localization catalog for holiday names, religious tradition
 * badges, cultural significance labels, and formatted festival dates across Hindi, Bengali,
 * Telugu, Marathi, Tamil, Urdu, Gujarati, Kannada, Odia, Malayalam, Punjabi, and Assamese.
 */
object HolidayLocalizationCatalog {

    private val religionLabels: Map<HolidayReligion, Map<String, String>> = mapOf(
        HolidayReligion.HINDU to mapOf(
            "hi" to "हिन्दू", "bn" to "হিন্দু", "te" to "హిందూ", "mr" to "हिंदू",
            "ta" to "இந்து", "ur" to "ہندو", "gu" to "હિન્દુ", "kn" to "ಹಿಂದೂ",
            "or" to "ହିନ୍ଦୁ", "ml" to "ഹിന്ദു", "pa" to "ਹਿੰਦੂ", "as" to "হিন্দু"
        ),
        HolidayReligion.ISLAMIC to mapOf(
            "hi" to "इस्लामी", "bn" to "ইসলামী", "te" to "ఇస్లామిక్", "mr" to "इस्लामिक",
            "ta" to "இஸ்லாமிய", "ur" to "اسلامی", "gu" to "ઇસ્લામિક", "kn" to "ಇಸ್ಲಾಮಿಕ್",
            "or" to "ଇସଲାମୀୟ", "ml" to "ഇസ്‌ലാമിക", "pa" to "ਇਸਲਾਮੀ", "as" to "ইছলামিক"
        ),
        HolidayReligion.SIKH to mapOf(
            "hi" to "सिख", "bn" to "শিখ", "te" to "సిక్కు", "mr" to "शीख",
            "ta" to "சீக்கிய", "ur" to "سکھ", "gu" to "શીખ", "kn" to "ಸಿಖ್",
            "or" to "ଶିଖ", "ml" to "സിഖ്", "pa" to "ਸਿੱਖ", "as" to "শিখ"
        ),
        HolidayReligion.CHRISTIAN to mapOf(
            "hi" to "ईसाई", "bn" to "খ্রিস্টান", "te" to "క్రైస్తవ", "mr" to "ख्रिश्चन",
            "ta" to "கிறிஸ்தவ", "ur" to "عیسائی", "gu" to "ખ્રિસ્તી", "kn" to "ಕ್ರೈಸ್ತ",
            "or" to "ଖ୍ରୀଷ୍ଟିଆନ", "ml" to "ക്രിസ്ത്യൻ", "pa" to "ਈਸਾਈ", "as" to "খ্ৰীষ্টান"
        ),
        HolidayReligion.BUDDHIST to mapOf(
            "hi" to "बौद्ध", "bn" to "বৌদ্ধ", "te" to "బౌద్ధ", "mr" to "बौद्ध",
            "ta" to "பௌத்த", "ur" to "بدھ مت", "gu" to "બૌદ્ધ", "kn" to "ಬೌದ್ಧ",
            "or" to "ବୌଦ୍ଧ", "ml" to "ബുദ്ധമത", "pa" to "ਬੋਧੀ", "as" to "বৌদ্ধ"
        ),
        HolidayReligion.JAIN to mapOf(
            "hi" to "जैन", "bn" to "জৈন", "te" to "జైన", "mr" to "जैन",
            "ta" to "சமண", "ur" to "جین", "gu" to "જૈન", "kn" to "ಜೈನ",
            "or" to "ଜୈନ", "ml" to "ജൈന", "pa" to "ਜੈਨ", "as" to "জৈন"
        ),
        HolidayReligion.PARSI_ZOROASTRIAN to mapOf(
            "hi" to "पारसी", "bn" to "পার্সি", "te" to "పార్సీ", "mr" to "पारशी",
            "ta" to "பார்சி", "ur" to "پارسی", "gu" to "પારસી", "kn" to "ಪಾರ್ಸಿ",
            "or" to "ପାର୍ସୀ", "ml" to "പാർസി", "pa" to "ਪਾਰਸੀ", "as" to "পাৰ্চী"
        ),
        HolidayReligion.CIVIC_CULTURAL to mapOf(
            "hi" to "राष्ट्रीय / राज्य", "bn" to "জাতীয় / রাজ্য", "te" to "జాతీయ / రాష్ట్ర",
            "mr" to "राष्ट्रीय / राज्य", "ta" to "தேசிய / மாநில", "ur" to "قومی / ریاستی",
            "gu" to "રાષ્ટ્રીય / રાજ્ય", "kn" to "ರಾಷ್ಟ್ರೀಯ / ರಾಜ್ಯ", "or" to "ଜାତୀୟ / ରାଜ୍ୟ",
            "ml" to "ദേശീയ / സംസ്ഥാന", "pa" to "ਰਾਸ਼ਟਰੀ / ਰਾਜ", "as" to "ৰাষ্ট্ৰীয় / ৰাজ্যিক"
        )
    )

    private val significanceLabels: Map<CulturalSignificance, Map<String, String>> = mapOf(
        CulturalSignificance.NATIONAL to mapOf(
            "hi" to "राष्ट्रीय", "bn" to "জাতীয়", "te" to "జాతీయ", "mr" to "राष्ट्रीय",
            "ta" to "தேசிய", "ur" to "قومی", "gu" to "રાષ્ટ્રીય", "kn" to "ರಾಷ್ಟ್ರೀಯ",
            "or" to "ଜାତୀୟ", "ml" to "ദേശീയ", "pa" to "ਰਾਸ਼ਟਰੀ", "as" to "ৰাষ্ট্ৰীয়"
        ),
        CulturalSignificance.RELIGIOUS to mapOf(
            "hi" to "धार्मिक", "bn" to "ধর্মীয়", "te" to "ధార్మిక", "mr" to "धार्मिक",
            "ta" to "சமய", "ur" to "مذہبی", "gu" to "ધાર્મિક", "kn" to "ಧಾರ್ಮಿಕ",
            "or" to "ଧାର୍ମିକ", "ml" to "മതപരം", "pa" to "ਧਾਰਮਿਕ", "as" to "ধৰ্মীয়"
        ),
        CulturalSignificance.HARVEST_SEASONAL to mapOf(
            "hi" to "फ़सल व ऋतु", "bn" to "ফসল ও ঋতু", "te" to "పంటల పండుగ", "mr" to "पीक व ऋतू",
            "ta" to "அறுவடைத் திருவிழா", "ur" to "فصل و موسم", "gu" to "પાક અને ઋતુ", "kn" to "ಸುಗ್ಗಿ ಹಬ್ಬ",
            "or" to "କୃଷି ଓ ଋତୁ", "ml" to "വിളവെടുപ്പ്", "pa" to "ਫ਼ਸਲ ਅਤੇ ਰੁੱਤ", "as" to "শস্য ও ঋতু"
        ),
        CulturalSignificance.REGIONAL_STATE to mapOf(
            "hi" to "राज्य व क्षेत्रीय", "bn" to "রাজ্য ও আঞ্চলিক", "te" to "రాష్ట్ర / ప్రాంతీయ",
            "mr" to "राज्य व प्रादेशिक", "ta" to "மாநில / வட்டார", "ur" to "ریاستی و علاقائی",
            "gu" to "રાજ્ય અને પ્રાદેશિક", "kn" to "ರಾಜ್ಯ ಮತ್ತು ಪ್ರಾದೇಶಿಕ", "or" to "ରାଜ୍ୟ ଓ ଆଞ୍ଚଳିକ",
            "ml" to "സംസ്ഥാന / പ്രാദേശിക", "pa" to "ਰਾਜ ਅਤੇ ਖੇਤਰੀ", "as" to "ৰাজ্যিক ও আঞ্চলিক"
        ),
        CulturalSignificance.CULTURAL_HERITAGE to mapOf(
            "hi" to "सांस्कृतिक धरोहर", "bn" to "সাংস্কৃতিক ঐতিহ্য", "te" to "సాంస్కృతిక వారసత్వం",
            "mr" to "सांस्कृतिक वारसा", "ta" to "கலாச்சார பாரம்பரியம்", "ur" to "ثقافتی ورثہ",
            "gu" to "સાંસ્કૃતિક વારસો", "kn" to "ಸಾಂಸ್ಕೃತಿಕ ಪರಂಪರೆ", "or" to "ସାଂସ୍କୃତିକ ଐତିହ୍ୟ",
            "ml" to "സാംസ്കാരിക പൈതൃകം", "pa" to "ਸੱਭਿਆਚਾਰਕ ਵਿਰਸਾ", "as" to "সাংস্কৃতিক ঐতিহ্য"
        )
    )

    /**
     * Supplemental 12-language native-script translations keyed by canonical festival key
     * (without year suffix), filling in any missing scripts across all major Indian festivals.
     */
    private val festivalKeyTranslations: Map<String, Map<String, String>> = mapOf(
        "makar_sankranti" to mapOf(
            "ta" to "மகர சங்கராந்தி", "ur" to "مکر سنکرانتی", "ml" to "മകരസംക്രാന്തി"
        ),
        "pongal" to mapOf(
            "bn" to "পোঙ্গল", "mr" to "पोंगल", "ur" to "پونگل", "gu" to "પોંગલ",
            "or" to "ପୋଙ୍ଗଲ", "pa" to "ਪੋਂਗਲ", "as" to "পোংগল"
        ),
        "vasant_panchami" to mapOf(
            "ta" to "வசந்த பஞ்சமி", "ur" to "بسنت پنچمی", "kn" to "ವಸಂತ ಪಂಚಮಿ", "ml" to "വസന്ത പഞ്ചമി"
        ),
        "good_friday" to mapOf(
            "ur" to "گڈ فرائیڈے", "gu" to "ગુડ ફ્રાઇડે", "pa" to "ਗੁੱਡ ਫ੍ਰਾਈਡੇ", "as" to "গুড ফ্ৰাইডে"
        ),
        "ram_navami" to mapOf(
            "ur" to "رام نومی", "as" to "ৰাম নৱমী"
        ),
        "mahavir_jayanti" to mapOf(
            "te" to "మహావీర్ జయంతి", "ur" to "مہاویر جینتی", "or" to "ମହାବୀର ଜୟନ୍ତୀ",
            "ml" to "മഹാവീർ ജയന്തി", "pa" to "ਮਹਾਵੀਰ ਜਯੰਤੀ", "as" to "মহাবীৰ জয়ন্তী"
        ),
        "baisakhi_vishu_puthandu_bihu" to mapOf(
            "te" to "వైశాఖి / విషు", "mr" to "बैसाखी", "ur" to "بیساکھی",
            "gu" to "બૈસાખી", "kn" to "ಬೈಸಾಖಿ / ವಿಷು"
        ),
        "ambedkar_jayanti" to mapOf(
            "ur" to "امبیڈکر جینتی", "gu" to "આંબેડકર જયંતી", "kn" to "ಅಂಬೇಡ್ಕರ್ ಜಯಂತಿ",
            "or" to "ଆମ୍ବେଦକର ଜୟନ୍ତୀ", "ml" to "അംബേദ്കർ ജയന്തി", "pa" to "ਅੰਬੇਡਕਰ ਜਯੰਤੀ", "as" to "আম্বেদকাৰ জয়ন্তী"
        ),
        "buddha_purnima" to mapOf(
            "ur" to "بدھ پورنیما", "gu" to "બુદ્ધ પૂર્ણિમા", "ml" to "ബുദ്ധ പൂർണിമ", "pa" to "ਬੁੱਧ ਪੂਰਨਿਮਾ"
        ),
        "eid_ul_adha" to mapOf(
            "mr" to "ईद-उल-अधा (बकरी ईद)", "or" to "ଇଦ୍-ଉଲ୍-ଆଜାହା", "pa" to "ਈਦ-ਉਲ-ਅਜ਼ਹਾ", "as" to "ঈদ-উল-আজহা"
        ),
        "muharram" to mapOf(
            "mr" to "मोहरम", "gu" to "મોહરમ", "kn" to "ಮೊಹರಂ", "or" to "ମହରମ",
            "ml" to "മുഹറം", "pa" to "ਮੁਹੱਰਮ", "as" to "মহৰম"
        ),
        "raksha_bandhan" to mapOf(
            "ta" to "ரக்ஷா பந்தன்", "ur" to "رکشا بندھن", "ml" to "രക്ഷാബന്ധൻ", "as" to "ৰাখী বন্ধন"
        ),
        "janmashtami" to mapOf(
            "ur" to "کرشن جنم اشٹمی"
        ),
        "onam" to mapOf(
            "bn" to "ওনাম", "te" to "ఓణం", "mr" to "ओणम", "ur" to "اونم",
            "gu" to "ઓણમ", "or" to "ଓଣମ", "pa" to "ਓਣਮ", "as" to "ওনাম"
        ),
        "eid_e_milad" to mapOf(
            "te" to "మిలాద్-ఉన్-నబీ", "mr" to "ईद-ए-मिलाद", "gu" to "ઈદ-એ-મિલાદ",
            "kn" to "ಈದ್ ಮಿಲಾದ್", "or" to "ଇଦ୍-ଏ-ମିଲାଦ", "pa" to "ਈਦ-ਏ-ਮਿਲਾਦ", "as" to "ঈদ-এ-মিলাদ"
        ),
        "ganesh_chaturthi" to mapOf(
            "bn" to "গণেশ চতুর্থী", "ur" to "گنیش چترتھی", "pa" to "ਗਣੇਸ਼ ਚਤੁਰਥੀ", "as" to "গণেশ চতুৰ্থী"
        ),
        "durga_puja_ashtami" to mapOf(
            "mr" to "दुर्गा अष्टमी", "ta" to "துர்கா அஷ்டமி", "ur" to "درگا پوجا",
            "gu" to "દુર્ગા અષ્ટમી", "kn" to "ದುರ್ಗಾಷ್ಟಮಿ", "ml" to "ദുർഗ്ഗാഷ്ടമി", "pa" to "ਦੁਰਗਾ ਅਸ਼ਟਮੀ"
        ),
        "guru_nanak_jayanti" to mapOf(
            "te" to "గురు నానక్ జయంతి", "ta" to "குரு நானக் ஜெயந்தி", "kn" to "ಗುರು ನಾನಕ್ ಜಯಂತಿ",
            "or" to "ଗୁରୁ ନାନକ ଜୟନ୍ତୀ", "ml" to "ഗുരു നാനാക്ക് ജയന്തി", "as" to "গুৰু নানক জয়ন্তী"
        ),
        "chhath_puja" to mapOf(
            "te" to "ఛఠ్ పూజ", "mr" to "छठ पूजा", "ta" to "சத் பூஜை", "gu" to "છઠ પૂજા",
            "kn" to "ಛಠ್ ಪೂಜೆ", "or" to "ଛଠ୍ ପୂଜା", "ml" to "ഛഠ് പൂജ", "pa" to "ਛੱਠ ਪੂਜਾ", "as" to "ছঠ পূজা"
        ),
        "hanuman_jayanti" to mapOf(
            "ta" to "அனுமன் ஜெயந்தி", "ur" to "ہنومان جینتی", "or" to "ହନୁମାନ ଜୟନ୍ତୀ",
            "ml" to "ഹനുമാൻ ജയന്തി", "pa" to "ਹਨੂੰਮਾਨ ਜਯੰਤੀ", "as" to "হনুমান জয়ন্তী"
        ),
        "akshaya_tritiya" to mapOf(
            "ur" to "اکشے ترتیا", "ml" to "അക്ഷയ തൃതീയ", "pa" to "ਅਕਸ਼ੈ ਤ੍ਰਿਤੀਆ", "as" to "অক্ষয় তৃতীয়া"
        ),
        "guru_purnima" to mapOf(
            "ta" to "குரு பூர்ணிமா", "ur" to "گرو پورنیما", "or" to "ଗୁରୁ ପୂର୍ଣ୍ଣିମା",
            "ml" to "ഗുരു പൂർണിമ", "pa" to "ਗੁਰੂ ਪੂਰਨਿਮਾ", "as" to "গুৰু পূৰ্ণিমা"
        ),
        "sharad_navratri_start" to mapOf(
            "ta" to "நவராத்திரி ஆரம்பம்", "ur" to "نوراتری", "or" to "ଶାରଦୀୟ ନବରାତ୍ରୀ",
            "ml" to "നവരാത്രി", "pa" to "ਨਵਰਾਤਰੀ", "as" to "শৰদীয়া নৱৰাত্ৰি"
        ),
        "dhanteras" to mapOf(
            "te" to "ధన త్రయోదశి", "ta" to "தனத்திரயோதசி", "ur" to "دھنتیرس",
            "kn" to "ಧನತ್ರಯೋದಶಿ", "ml" to "ധൻതേരസ്", "as" to "ধনতেৰাচ"
        ),
        "bhai_dooj" to mapOf(
            "te" to "భగినీ హస్త భోజనం", "ta" to "பாய் தூஜ்", "ur" to "بھائی دوج",
            "kn" to "ಭಾಯಿ ದೂಜ್", "ml" to "ഭായ് ദൂജ്", "pa" to "ਭਾਈ ਦੂਜ", "as" to "ভাতৃ দ্বিতীয়া"
        ),
        "parsi_new_year_pateti" to mapOf(
            "bn" to "পার্সি নববর্ষ (নওরোজ)", "te" to "పార్సీ నూతన సంవత్సరం", "ta" to "பார்சி புத்தாண்டு",
            "ur" to "پارسی نیا سال (نوروز)", "kn" to "ಪಾರ್ಸಿ ಹೊಸ ವರ್ಷ", "or" to "ପାର୍ସୀ ନବ ବର୍ଷ",
            "ml" to "പാർസി പുതുവർഷം", "pa" to "ਪਾਰਸੀ ਨਵਾਂ ਸਾਲ", "as" to "পাৰ্চী নৱবৰ্ষ"
        ),
        "jamshedi_navroz" to mapOf(
            "bn" to "জামশেদি নওরোজ", "te" to "నవరోజ్", "ta" to "நவ்ரோஸ்",
            "kn" to "ನವರೋಜ್", "or" to "ନବରୋଜ", "ml" to "നവ്റോസ്", "pa" to "ਨਵਰੋਜ਼", "as" to "নৱৰোজ"
        ),
        "easter_sunday" to mapOf(
            "mr" to "इस्टर संडे", "ur" to "ایسٹر", "gu" to "ઇસ્ટર સન્ડે",
            "or" to "ଇଷ୍ଟର ରବିବାର", "pa" to "ਈਸਟਰ", "as" to "ইষ্টাৰ দেওবাৰ"
        ),
        "paryushan_samvatsari" to mapOf(
            "bn" to "পর্যুষণ পর্ব", "te" to "పర్యుషణ పర్వం", "ta" to "பர்யுஷண் பர்வம்",
            "ur" to "پریوشن پرو", "or" to "ପର୍ଯ୍ୟୁଷଣ ପର୍ବ", "ml" to "പര്യൂഷൺ പർവ്വം",
            "pa" to "ਪਰਯੂਸ਼ਣ ਪਰਵ", "as" to "পৰ্যুষণ পৰ্ব"
        ),
        "gita_jayanti" to mapOf(
            "bn" to "গীতা জয়ন্তী", "ur" to "گیتا جینتی", "or" to "ଗୀତା ଜୟନ୍ତୀ",
            "ml" to "ഗീതാ ജയന്തി", "pa" to "ਗੀਤਾ ਜਯੰਤੀ", "as" to "গীতা জয়ন্তী"
        ),
        "ramadan_begins" to mapOf(
            "te" to "రంజాన్ ప్రారంభం", "mr" to "रमजान प्रारंभ", "ta" to "ரமலான் ஆரம்பம்",
            "gu" to "રમઝાન પ્રારંભ", "kn" to "ರಂಜಾನ್ ಆರಂಭ", "or" to "ରମଜାନ ଆରମ୍ଭ",
            "pa" to "ਰਮਜ਼ਾਨ ਸ਼ੁਰੂ", "as" to "ৰমজান আৰম্ভ"
        ),
        "islamic_new_year" to mapOf(
            "te" to "ఇస్లామిక్ నూతన సంవత్సరం", "mr" to "इस्लामिक नववर्ष", "ta" to "இஸ்லாமிய புத்தாண்டு",
            "gu" to "ઇસ્લામિક નવું વર્ષ", "kn" to "ಇಸ್ಲಾಮಿಕ್ ಹೊಸ ವರ್ಷ", "or" to "ଇସଲାମୀୟ ନବ ବର୍ଷ",
            "ml" to "ഹിജ്റ പുതുവർഷം", "pa" to "ਇਸਲਾਮੀ ਨਵਾਂ ਸਾਲ", "as" to "ইছলামিক নৱবৰ্ষ"
        )
    )

    fun localizedReligionLabel(religion: HolidayReligion, languageCode: String): String {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return religionLabels[religion]?.get(code) ?: religion.shortLabel
    }

    fun localizedSignificanceLabel(significance: CulturalSignificance, languageCode: String): String {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return significanceLabels[significance]?.get(code) ?: significance.displayName
    }

    fun localizedFestivalName(
        canonicalKey: String,
        defaultName: String,
        explicitLocalizedNames: Map<String, String>,
        languageCode: String
    ): String {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        if (code == "en") return defaultName
        explicitLocalizedNames[code]?.takeIf { it.isNotBlank() }?.let { return it }
        festivalKeyTranslations[canonicalKey]?.get(code)?.takeIf { it.isNotBlank() }?.let { return it }
        return defaultName
    }

    fun formatLocalizedDate(
        holiday: HolidayRecord,
        language: IndianLanguage,
        useNativeNumerals: Boolean
    ): String = I18nFormatter.formatShortDate(
        year = holiday.year,
        monthOneBased = holiday.month,
        day = holiday.day,
        language = language,
        useNativeNumerals = useNativeNumerals
    )
}
