package com.example.data.holidays

import com.example.localization.I18nFormatter
import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguage

/**
 * Complete 23-language Indic localization catalog (English + all 22 Scheduled Languages of India)
 * for holiday names, religious tradition badges, cultural significance labels, and formatted festival dates.
 */
object HolidayLocalizationCatalog {

    private val religionLabels: Map<HolidayReligion, Map<String, String>> = mapOf(
        HolidayReligion.HINDU to mapOf(
            "hi" to "हिन्दू", "bn" to "হিন্দু", "te" to "హిందూ", "mr" to "हिंदू",
            "ta" to "இந்து", "ur" to "ہندو", "gu" to "હિન્દુ", "kn" to "ಹಿಂದೂ",
            "or" to "ହିନ୍ଦୁ", "ml" to "ഹിന്ദു", "pa" to "ਹਿੰਦੂ", "as" to "হিন্দু",
            "ks" to "ہندو", "sd" to "هندو", "mai" to "हिन्दू", "ne" to "हिन्दू",
            "kok" to "हिंदू", "doi" to "हिन्दू", "brx" to "हिन्दु", "sa" to "हिन्दु",
            "sat" to "ᱦᱤᱱᱫᱩ", "mni" to "ꯍꯤꯟꯗꯨ"
        ),
        HolidayReligion.ISLAMIC to mapOf(
            "hi" to "इस्लामी", "bn" to "ইসলামী", "te" to "ఇస్లామిక్", "mr" to "इस्लामिक",
            "ta" to "இஸ்லாமிய", "ur" to "اسلامی", "gu" to "ઇસ્લામિક", "kn" to "ಇಸ್ಲಾಮಿಕ್",
            "or" to "ଇସଲାମୀୟ", "ml" to "ഇസ്‌ലാമിക", "pa" to "ਇਸਲਾਮੀ", "as" to "ইছলামিক",
            "ks" to "اِسلامی", "sd" to "اسلامي", "mai" to "इस्लामी", "ne" to "इस्लामी",
            "kok" to "इस्लामिक", "doi" to "इस्लामी", "brx" to "इस्लामिक", "sa" to "इस्लामीय",
            "sat" to "ᱤᱥᱞᱟᱢᱤ", "mni" to "ꯏꯁꯂꯥꯃꯤꯛ"
        ),
        HolidayReligion.SIKH to mapOf(
            "hi" to "सिख", "bn" to "শিখ", "te" to "సిక్కు", "mr" to "शीख",
            "ta" to "சீக்கிய", "ur" to "سکھ", "gu" to "શીખ", "kn" to "ಸಿಖ್",
            "or" to "ଶିଖ", "ml" to "സിഖ്", "pa" to "ਸਿੱਖ", "as" to "শিখ",
            "ks" to "سِکھ", "sd" to "سِک", "mai" to "सिख", "ne" to "सिख",
            "kok" to "शीख", "doi" to "सिख", "brx" to "सिख", "sa" to "सिखः",
            "sat" to "ᱥᱤᱠᱷ", "mni" to "ꯁꯤꯈ"
        ),
        HolidayReligion.CHRISTIAN to mapOf(
            "hi" to "ईसाई", "bn" to "খ্রিস্টান", "te" to "క్రైస్తవ", "mr" to "ख्रिश्चन",
            "ta" to "கிறிஸ்தவ", "ur" to "عیسائی", "gu" to "ખ્રિસ્તી", "kn" to "ಕ್ರೈಸ್ತ",
            "or" to "ଖ୍ରୀଷ୍ଟିଆନ", "ml" to "ക്രിസ്ത്യൻ", "pa" to "ਈਸਾਈ", "as" to "খ্ৰীষ্টান",
            "ks" to "عیسٲیی", "sd" to "عيسائي", "mai" to "ईसाई", "ne" to "क्रिश्चियन",
            "kok" to "क्रिस्तांव", "doi" to "ईसाई", "brx" to "ख्रिष्टान", "sa" to "ख्रिस्तधर्मः",
            "sat" to "ᱤᱥᱟᱹᱭ", "mni" to "ꯈ꯭ꯔꯤꯁꯇꯤꯌꯥꯟ"
        ),
        HolidayReligion.BUDDHIST to mapOf(
            "hi" to "बौद्ध", "bn" to "বৌদ্ধ", "te" to "బౌద్ధ", "mr" to "बौद्ध",
            "ta" to "பௌத்த", "ur" to "بدھ مت", "gu" to "બૌદ્ધ", "kn" to "ಬೌದ್ಧ",
            "or" to "ବୌଦ୍ଧ", "ml" to "ബുദ്ധമത", "pa" to "ਬੋਧੀ", "as" to "বৌদ্ধ",
            "ks" to "بُدھ مت", "sd" to "ٻڌمت", "mai" to "बौद्ध", "ne" to "बौद्ध",
            "kok" to "बौद्ध", "doi" to "बौद्ध", "brx" to "बौद्ध", "sa" to "बौद्धः",
            "sat" to "ᱵᱚᱣᱫᱷᱚ", "mni" to "ꯕꯧꯙ"
        ),
        HolidayReligion.JAIN to mapOf(
            "hi" to "जैन", "bn" to "জৈন", "te" to "జైన", "mr" to "जैन",
            "ta" to "சமண", "ur" to "جین", "gu" to "જૈન", "kn" to "ಜೈನ",
            "or" to "ଜୈନ", "ml" to "ജൈന", "pa" to "ਜੈਨ", "as" to "জৈন",
            "ks" to "جین", "sd" to "جين", "mai" to "जैन", "ne" to "जैन",
            "kok" to "जैन", "doi" to "जैन", "brx" to "जैन", "sa" to "जैनः",
            "sat" to "ᱡᱚᱭᱱ", "mni" to "ꯖꯩꯟ"
        ),
        HolidayReligion.PARSI_ZOROASTRIAN to mapOf(
            "hi" to "पारसी", "bn" to "পার্সি", "te" to "పార్సీ", "mr" to "पारशी",
            "ta" to "பார்சி", "ur" to "پارسی", "gu" to "પારસી", "kn" to "ಪಾರ್ಸಿ",
            "or" to "ପାର୍ସୀ", "ml" to "പാർസി", "pa" to "ਪਾਰਸੀ", "as" to "পাৰ্চী",
            "ks" to "پارسی", "sd" to "پارسي", "mai" to "पारसी", "ne" to "पारसी",
            "kok" to "पारशी", "doi" to "पारसी", "brx" to "पारसी", "sa" to "पारसीकः",
            "sat" to "ᱯᱟᱨᱥᱤ", "mni" to "ꯄꯥꯔꯁꯤ"
        ),
        HolidayReligion.CIVIC_CULTURAL to mapOf(
            "hi" to "राष्ट्रीय / राज्य", "bn" to "জাতীয় / রাজ্য", "te" to "జాతీయ / రాష్ట్ర",
            "mr" to "राष्ट्रीय / राज्य", "ta" to "தேசிய / மாநில", "ur" to "قومی / ریاستی",
            "gu" to "રાષ્ટ્રીય / રાજ્ય", "kn" to "ರಾಷ್ಟ್ರೀಯ / ರಾಜ್ಯ", "or" to "ଜାତୀୟ / ରାଜ୍ୟ",
            "ml" to "ദേശീയ / സംസ്ഥാന", "pa" to "ਰਾਸ਼ਟਰੀ / ਰਾਜ", "as" to "ৰাষ্ট্ৰীয় / ৰাজ্যিক",
            "ks" to "قومی / ریاستی", "sd" to "قومي / صوبائي", "mai" to "राष्ट्रीय / राज्य",
            "ne" to "राष्ट्रिय / राज्य", "kok" to "राष्ट्रीय / राज्य", "doi" to "राष्ट्रीय / राज्य",
            "brx" to "हादरारि / राज्यो", "sa" to "राष्ट्रिय / राजकीय",
            "sat" to "ᱡᱟᱹᱛᱤᱭᱟᱹᱨᱤ / ᱯᱚᱱᱚᱛ", "mni" to "ꯂꯩꯕꯥꯛ / ꯁ꯭ꯇꯦꯠ"
        )
    )

    private val significanceLabels: Map<CulturalSignificance, Map<String, String>> = mapOf(
        CulturalSignificance.NATIONAL to mapOf(
            "hi" to "राष्ट्रीय", "bn" to "জাতীয়", "te" to "జాతీయ", "mr" to "राष्ट्रीय",
            "ta" to "தேசிய", "ur" to "قومی", "gu" to "રાષ્ટ્રીય", "kn" to "ರಾಷ್ಟ್ರೀಯ",
            "or" to "ଜାତୀୟ", "ml" to "ദേശീയ", "pa" to "ਰਾਸ਼ਟਰੀ", "as" to "ৰাষ্ট্ৰীয়",
            "ks" to "قومی", "sd" to "قومي", "mai" to "राष्ट्रीय", "ne" to "राष्ट्रिय",
            "kok" to "राष्ट्रीय", "doi" to "राष्ट्रीय", "brx" to "हादरारि", "sa" to "राष्ट्रियम्",
            "sat" to "ᱡᱟᱹᱛᱤᱭᱟᱹᱨᱤ", "mni" to "ꯂꯩꯕꯥꯛꯀꯤ"
        ),
        CulturalSignificance.RELIGIOUS to mapOf(
            "hi" to "धार्मिक", "bn" to "ধর্মীয়", "te" to "ధార్మిక", "mr" to "धार्मिक",
            "ta" to "சமய", "ur" to "مذہبی", "gu" to "ધાર્મિક", "kn" to "ಧಾರ್ಮಿಕ",
            "or" to "ଧାର୍ମିକ", "ml" to "മതപരം", "pa" to "ਧਾਰਮਿਕ", "as" to "ধৰ্মীয়",
            "ks" to "مذہبی", "sd" to "مذهبي", "mai" to "धार्मिक", "ne" to "धार्मिक",
            "kok" to "धार्मिक", "doi" to "धार्मिक", "brx" to "धोरोमारि", "sa" to "धार्मिकम्",
            "sat" to "ᱫᱷᱚᱨᱚᱢ", "mni" to "ꯂꯥꯏꯅꯤꯡ"
        ),
        CulturalSignificance.HARVEST_SEASONAL to mapOf(
            "hi" to "फ़सल व ऋतु", "bn" to "ফসল ও ঋতু", "te" to "పంటల పండుగ", "mr" to "पीक व ऋतू",
            "ta" to "அறுவடைத் திருவிழா", "ur" to "فصل و موسم", "gu" to "પાક અને ઋતુ", "kn" to "ಸುಗ್ಗಿ ಹಬ್ಬ",
            "or" to "କୃଷି ଓ ଋତୁ", "ml" to "വിളവെടുപ്പ്", "pa" to "ਫ਼ਸਲ ਅਤੇ ਰੁੱਤ", "as" to "শস্য ও ঋতু",
            "ks" to "فصل تہٕ موسم", "sd" to "فصل ۽ موسم", "mai" to "फसिल ओ ऋतु", "ne" to "बाली र ऋतु",
            "kok" to "शेत आनी ऋतू", "doi" to "फसल ते ऋतु", "brx" to "आबाद आरो बोथोर", "sa" to "सस्य-ऋतु-उत्सवः",
            "sat" to "ᱪᱟᱥ ᱟᱨ ᱨᱤᱛᱩ", "mni" to "ꯂꯧꯔꯣꯛ ꯑꯃꯁꯨꯡ ꯃꯇꯝ"
        ),
        CulturalSignificance.REGIONAL_STATE to mapOf(
            "hi" to "राज्य व क्षेत्रीय", "bn" to "রাজ্য ও আঞ্চলিক", "te" to "రాష్ట్ర / ప్రాంతీయ",
            "mr" to "राज्य व प्रादेशिक", "ta" to "மாநில / வட்டார", "ur" to "ریاستی و علاقائی",
            "gu" to "રાજ્ય અને પ્રાદેશિક", "kn" to "ರಾಜ್ಯ ಮತ್ತು ಪ್ರಾದೇಶಿಕ", "or" to "ରାଜ୍ୟ ଓ ଆଞ୍ଚଳିକ",
            "ml" to "സംസ്ഥാന / പ്രാദേശിക", "pa" to "ਰਾਜ ਅਤੇ ਖੇਤਰੀ", "as" to "ৰাজ্যিক ও আঞ্চলিক",
            "ks" to "ریاستی تہٕ علاقٲیی", "sd" to "صوبائي ۽ علائقائي", "mai" to "राज्य आ क्षेत्रीय",
            "ne" to "राज्य र क्षेत्रीय", "kok" to "राज्य आनी प्रादेशिक", "doi" to "राज्य ते क्षेत्रीय",
            "brx" to "राज्यो आरो ओनसोलारि", "sa" to "प्रादेशिकम्",
            "sat" to "ᱯᱚᱱᱚᱛ ᱟᱨ ᱴᱚᱴᱷᱟ", "mni" to "ꯁ꯭ꯇꯦꯠ ꯑꯃꯁꯨꯡ ꯂꯝꯗꯝ"
        ),
        CulturalSignificance.CULTURAL_HERITAGE to mapOf(
            "hi" to "सांस्कृतिक धरोहर", "bn" to "সাংস্কৃতিক ঐতিহ্য", "te" to "సాంస్కృతిక వారసత్వం",
            "mr" to "सांस्कृतिक वारसा", "ta" to "கலாச்சார பாரம்பரியம்", "ur" to "ثقافتی ورثہ",
            "gu" to "સાંસ્કૃતિક વારસો", "kn" to "ಸಾಂಸ್ಕೃತಿಕ ಪರಂಪರೆ", "or" to "ସାଂସ୍କୃତିକ ଐତିହ୍ୟ",
            "ml" to "സാംസ്കാരിക പൈതൃകം", "pa" to "ਸੱਭਿਆਚਾਰਕ ਵਿਰਸਾ", "as" to "সাংস্কৃতিক ঐতিহ্য",
            "ks" to "ثقافتی ورثہ", "sd" to "ثقافتي ورثو", "mai" to "सांस्कृतिक धरोहरि",
            "ne" to "सांस्कृतिक सम्पदा", "kok" to "सांस्कृतीक दायज", "doi" to "सांस्कृतिक विरासत",
            "brx" to "हारिमुवारि दोहोन", "sa" to "सांस्कृतिक-परम्परा",
            "sat" to "ᱞᱟᱠᱪᱟᱨ ᱫᱷᱚᱨᱚᱦᱚᱨ", "mni" to "ꯆꯠꯅꯕꯤꯒꯤ ꯂꯟ"
        )
    )

    /**
     * Supplemental multi-script translations keyed by canonical festival key
     * (without year suffix), covering all 22 Scheduled Languages + English.
     */
    private val festivalKeyTranslations: Map<String, Map<String, String>> = mapOf(
        "republic_day" to mapOf(
            "hi" to "गणतंत्र दिवस", "sa" to "गणतन्त्रदिवसः", "ne" to "गणतन्त्र दिवस",
            "mai" to "गणतंत्र दिवस", "kok" to "गणराज्य दीस", "doi" to "गणतंत्र दिवस",
            "brx" to "सुबुंथाइ सान", "ks" to "یومِ جمہوریہ", "sd" to "جمهوريه جو ڏينهن",
            "sat" to "ᱟᱹᱯᱱᱟᱹᱛ ᱢᱟᱦᱟ", "mni" to "ꯔꯤꯄꯕ꯭ꯂꯤꯛ ꯗꯦ"
        ),
        "independence_day" to mapOf(
            "hi" to "स्वतंत्रता दिवस", "sa" to "स्वतन्त्रतादिवसः", "ne" to "स्वतन्त्रता दिवस",
            "mai" to "स्वतंत्रता दिवस", "kok" to "स्वातंत्र्य दीस", "doi" to "स्वतंत्रता दिवस",
            "brx" to "उदांस्रि सान", "ks" to "یومِ آزادی", "sd" to "آزاديءَ جو ڏينهن",
            "sat" to "ᱯᱷᱩᱨᱜᱟᱹᱞ ᱢᱟᱦᱟ", "mni" to "ꯏꯟꯗꯤꯄꯦꯟꯗꯦꯟꯁ ꯗꯦ"
        ),
        "gandhi_jayanti" to mapOf(
            "hi" to "गांधी जयंती", "sa" to "गान्धीजयन्ती", "ne" to "गान्धी जयन्ती",
            "mai" to "गाँधी जयंती", "kok" to "गांधी जयंती", "doi" to "गांधी जयंती",
            "brx" to "गान्धी जयन्ती", "ks" to "گاندھی جینتی", "sd" to "گانڌي جينتي",
            "sat" to "ᱜᱟᱱᱫᱷᱤ ᱡᱚᱭᱚᱱᱛᱤ", "mni" to "ꯒꯥꯟꯙꯤ ꯖꯌꯟꯇꯤ"
        ),
        "makar_sankranti" to mapOf(
            "ta" to "மகர சங்கராந்தி", "ur" to "مکر سنکرانتی", "ml" to "മകരസംക്രാന്തി",
            "sa" to "मकरसङ्क्रान्तिः", "mai" to "तिला संक्राइत", "ne" to "माघे संक्रान्ति",
            "sat" to "ᱥᱟᱠᱨᱟᱛ", "mni" to "ꯃꯀꯔ ꯁꯪꯀ꯭ꯔꯥꯟꯇꯤ", "ks" to "مکر سنکرانتی", "sd" to "مڪر سنڪرانتي"
        ),
        "pongal" to mapOf(
            "bn" to "পোঙ্গল", "mr" to "पोंगल", "ur" to "پونگل", "gu" to "પોંગલ",
            "or" to "ପୋଙ୍ଗଲ", "pa" to "ਪੋਂਗਲ", "as" to "পোংগল", "sa" to "पोङ्गल-उत्सवः",
            "sat" to "ᱯᱚᱝᱜᱚᱞ", "mni" to "ꯄꯣꯡꯒꯜ"
        ),
        "vasant_panchami" to mapOf(
            "ta" to "வசந்த பஞ்சமி", "ur" to "بسنت پنچمی", "kn" to "ವಸಂತ ಪಂಚಮಿ",
            "ml" to "വസന്ത പഞ്ചമി", "sa" to "वसन्तपञ्चमी", "mai" to "सरस्वती पूजा (वसंत पंचमी)",
            "ne" to "श्रीपञ्चमी (वसन्त पञ्चमी)", "sat" to "ᱵᱚᱥᱚᱱᱛᱚ ᱯᱚᱸᱪᱚᱢᱤ", "mni" to "ꯕꯁꯟꯇ ꯄꯟꯆꯃꯤ"
        ),
        "maha_shivaratri" to mapOf(
            "sa" to "महाशिवरात्रिः", "ks" to "ہیراتھ (مہا شیوراتری)", "sd" to "مها شِوراتري",
            "sat" to "ᱥᱤᱵᱽᱨᱟᱛᱨᱤ", "mni" to "ꯃꯍꯥ ꯁꯤꯚꯔꯥꯇ꯭ꯔꯤ", "mai" to "महाशिवरात्रि", "ne" to "महाशिवरात्रि"
        ),
        "holi" to mapOf(
            "sa" to "होलिकोत्सवः", "mni" to "ꯌꯥꯑꯣꯁꯪ (ꯍꯣꯂꯤ)", "sat" to "ᱵᱟᱦᱟ / ᱦᱳᱞᱤ",
            "ks" to "ہولی", "sd" to "هولي", "mai" to "फगुआ (होली)", "ne" to "फागु पूर्णिमा (होली)"
        ),
        "ugadi_gudi_padwa" to mapOf(
            "sa" to "चैत्रशुक्लप्रतिपदा (युगादिः)", "sd" to "چيٽي چنڊ / گُڙي پڊوا",
            "kok" to "संसार पाडवो (गुढी पाडवा)", "mai" to "जुड़शीतल / नववर्ष",
            "sat" to "ᱥᱤᱨᱡᱚᱱ ᱱᱟᱣᱟ ᱥᱮᱨᱢᱟ", "mni" to "ꯆꯩꯔꯥꯎꯕ (ꯁꯥꯖꯤꯕꯨ)"
        ),
        "eid_ul_fitr" to mapOf(
            "ks" to "عیدُ الفِطر", "sd" to "عيد الفطر", "sa" to "ईद-उल-फितर",
            "sat" to "ᱤᱫᱽ-ᱩᱞ-ᱯᱷᱤᱛᱚᱨ", "mni" to "ꯏꯗ-ꯎꯜ-ꯐꯤꯇꯔ"
        ),
        "good_friday" to mapOf(
            "ur" to "گڈ فرائیڈے", "gu" to "ગુડ ફ્રાઇડે", "pa" to "ਗੁੱਡ ਫ੍ਰਾਈਡੇ", "as" to "গুড ফ্ৰাইডে",
            "kok" to "बरो शुक्रार (गुड फ्रायडे)", "ks" to "گُڈ فرائیڈے", "sd" to "گڊ فرائيڊي",
            "sat" to "ᱜᱩᱰ ᱯᱷᱨᱟᱭᱰᱮ", "mni" to "ꯒꯨꯗ ꯐ꯭ꯔꯥꯏꯗꯦ"
        ),
        "ram_navami" to mapOf(
            "ur" to "رام نومی", "as" to "ৰাম নৱমী", "sa" to "रामनवमी",
            "ks" to "رام نومی", "sd" to "رام نومي", "sat" to "ᱨᱟᱢ ᱱᱚᱵᱚᱢᱤ", "mni" to "ꯔꯥꯝ ꯅꯕꯃꯤ"
        ),
        "mahavir_jayanti" to mapOf(
            "te" to "మహావీర్ జయంతి", "ur" to "مہاویر جینتی", "or" to "ମହାବୀର ଜୟନ୍ତୀ",
            "ml" to "മഹാവീർ ജയന്തി", "pa" to "ਮਹਾਵੀਰ ਜਯੰਤੀ", "as" to "মহাবীৰ জয়ন্তী",
            "sa" to "महावीरजयन्ती", "sat" to "ᱢᱚᱦᱟᱵᱤᱨ ᱡᱚᱭᱚᱱᱛᱤ", "mni" to "ꯃꯍꯥꯕꯤꯔ ꯖꯌꯟꯇꯤ"
        ),
        "baisakhi_vishu_puthandu_bihu" to mapOf(
            "te" to "వైశాఖి / విషు", "mr" to "बैसाखी", "ur" to "بیساکھی",
            "gu" to "બૈસાખી", "kn" to "ಬೈಸಾಖಿ / ವಿಷು", "brx" to "बैसागु / ब'हाग बिहु",
            "doi" to "बैसाखी", "sa" to "वैशाखी / विषु", "sat" to "ᱵᱟᱹᱭᱥᱟᱹᱠᱷᱤ / ᱵᱤᱦᱩ", "mni" to "ꯆꯩꯔꯥꯎꯕ / ꯕꯩꯁꯥꯈꯤ"
        ),
        "ambedkar_jayanti" to mapOf(
            "ur" to "امبیڈکر جینتی", "gu" to "આંબેડકર જયંતી", "kn" to "ಅಂಬೇಡ್ಕರ್ ಜಯಂತಿ",
            "or" to "ଆମ୍ବେଦକର ଜୟନ୍ତୀ", "ml" to "അംബേദ്കർ ജയന്തി", "pa" to "ਅੰਬੇਡਕਰ ਜਯੰਤੀ",
            "as" to "আম্বেদকাৰ জয়ন্তী", "sa" to "अम्बेडकरजयन्ती",
            "sat" to "ᱟᱢᱵᱮᱫᱠᱚᱨ ᱡᱚᱭᱚᱱᱛᱤ", "mni" to "ꯑꯝꯕꯦꯗꯀꯔ ꯖꯌꯟꯇꯤ"
        ),
        "buddha_purnima" to mapOf(
            "ur" to "بدھ پورنیما", "gu" to "બુદ્ધ પૂર્ણિમા", "ml" to "ബുദ്ധ പൂർണിമ", "pa" to "ਬੁੱਧ ਪੂਰਨਿਮਾ",
            "sa" to "बुद्धपूर्णिमा", "ne" to "बुद्ध जयन्ती", "sat" to "ᱵᱩᱫᱷᱚ ᱯᱩᱨᱱᱤᱢᱟ", "mni" to "ꯕꯨꯙ ꯄꯨꯔꯅꯤꯃꯥ"
        ),
        "eid_ul_adha" to mapOf(
            "mr" to "ईद-उल-अधा (बकरी ईद)", "or" to "ଇଦ୍-ଉଲ୍-ଆଜାହା", "pa" to "ਈਦ-ਉਲ-ਅਜ਼ਹਾ",
            "as" to "ঈদ-উল-আজহা", "ks" to "عیدُ الاضحیٰ", "sd" to "عيد الاضحيٰ",
            "sat" to "ᱤᱫᱽ-ᱩᱞ-ᱟᱡᱽᱦᱟ", "mni" to "ꯏꯗ-ꯎꯜ-ꯑꯖꯍꯥ"
        ),
        "muharram" to mapOf(
            "mr" to "मोहरम", "gu" to "મોહરમ", "kn" to "ಮೊಹರಂ", "or" to "ମହରମ",
            "ml" to "മുഹറം", "pa" to "ਮੁਹੱਰਮ", "as" to "মহৰম",
            "ks" to "مُحرم", "sd" to "محرم", "sat" to "ᱢᱚᱦᱚᱨᱚᱢ", "mni" to "ꯃꯨꯍꯔꯔꯝ"
        ),
        "raksha_bandhan" to mapOf(
            "ta" to "ரக்ஷா பந்தன்", "ur" to "رکشا بندھن", "ml" to "രക്ഷാബന്ധൻ", "as" to "ৰাখী বন্ধন",
            "sa" to "रक्षाबन्धनम्", "ne" to "जनै पूर्णिमा (रक्षाबन्धन)", "mai" to "राखी (रक्षाबन्धन)",
            "ks" to "رکشا بندھن", "sd" to "رکشا بنڌن", "sat" to "ᱨᱟᱹᱠᱷᱤ ᱯᱩᱨᱱᱤᱢᱟ", "mni" to "ꯔꯛꯁꯥ ꯕꯟꯙꯟ"
        ),
        "janmashtami" to mapOf(
            "ur" to "کرشن جنم اشٹمی", "sa" to "श्रीकृष्णजन्माष्टमी", "kok" to "गोकुळाष्टमी",
            "ks" to "زرمہ ساتم (جنم اشٹمی)", "sd" to "شري ڪرشن جنم اشٽمي",
            "sat" to "ᱡᱚᱱᱢᱟᱥᱴᱚᱢᱤ", "mni" to "ꯀ꯭ꯔꯤꯁꯅ ꯖꯟꯃ"
        ),
        "onam" to mapOf(
            "bn" to "ওনাম", "te" to "ఓణం", "mr" to "ओणम", "ur" to "اونم",
            "gu" to "ઓણમ", "or" to "ଓଣମ", "pa" to "ਓਣਮ", "as" to "ওনাম",
            "sa" to "ओणम्-पर्वः", "sat" to "ᱳᱱᱚᱢ", "mni" to "ꯑꯣꯅꯝ"
        ),
        "eid_e_milad" to mapOf(
            "te" to "మిలాద్-ఉన్-నబీ", "mr" to "ईद-ए-मिलाद", "gu" to "ઈદ-એ-મિલાદ",
            "kn" to "ಈದ್ ಮಿಲಾದ್", "or" to "ଇଦ୍-ଏ-ମିଲାଦ", "pa" to "ਈਦ-ਏ-ਮਿਲਾਦ", "as" to "ঈদ-এ-মিলাদ",
            "ks" to "عید میلاد النبی", "sd" to "عيد ميلاد النبي", "sat" to "ᱤᱫᱽ-ᱮ-ᱢᱤᱞᱟᱫᱽ", "mni" to "ꯏꯗ-ꯑꯦ-ꯃꯤꯂꯥꯗ"
        ),
        "ganesh_chaturthi" to mapOf(
            "bn" to "গণেশ চতুর্থী", "ur" to "گنیش چترتھی", "pa" to "ਗਣੇਸ਼ ਚਤੁਰਥੀ", "as" to "গণেশ চতুৰ্থী",
            "sa" to "गणेशचतुर्थी", "kok" to "चवथ (गणेश चतुर्थी)",
            "sat" to "ᱜᱚᱱᱮᱥ ᱪᱚᱛᱩᱨᱛᱷᱤ", "mni" to "ꯒꯅꯦꯁ ꯆꯇꯨꯔꯊꯤ"
        ),
        "durga_puja_ashtami" to mapOf(
            "mr" to "दुर्गा अष्टमी", "ta" to "துர்கா அஷ்டமி", "ur" to "درگا پوجا",
            "gu" to "દુર્ગા અષ્ટમી", "kn" to "ದುರ್ಗಾಷ್ಟಮಿ", "ml" to "ദുർഗ്ഗാഷ്ടമി", "pa" to "ਦੁਰਗਾ ਅਸ਼ਟਮੀ",
            "sa" to "दुर्गाष्टमी", "ne" to "बडा दशैं (अष्टमी)", "mai" to "दुर्गा अष्टमी",
            "sat" to "ᱫᱟᱥᱟᱸᱭ / ᱫᱩᱨᱜᱟᱹ ᱯᱩᱡᱟᱹ", "mni" to "ꯗꯨꯔꯒꯥ ꯄꯨꯖꯥ"
        ),
        "dussehra" to mapOf(
            "sa" to "विजयादशमी", "ne" to "विजया दशमी (दशैं)", "sat" to "ᱫᱚᱥᱚᱦᱚᱨᱟ", "mni" to "ꯕꯤꯖꯌꯥ ꯗꯁꯃꯤ"
        ),
        "diwali" to mapOf(
            "sa" to "दीपावलिः", "ne" to "तिहार / दीपावली", "ks" to "دیوالی", "sd" to "ڏياري (ديوالي)",
            "sat" to "ᱥᱚᱦᱨᱟᱭ / ᱫᱤᱯᱟᱵᱚᱞᱤ", "mni" to "ꯀ꯭ꯋꯥꯛ ꯇꯥꯟꯕ / ꯗꯤꯋꯥꯂꯤ"
        ),
        "guru_nanak_jayanti" to mapOf(
            "te" to "గురు నానక్ జయంతి", "ta" to "குரு நானக் ஜெயந்தி", "kn" to "ಗುರು ನಾನಕ್ ಜಯಂತಿ",
            "or" to "ଗୁରୁ ନାନକ ଜୟନ୍ତୀ", "ml" to "ഗുരു നാനാക്ക് ജയന്തി", "as" to "গুৰু নানক জয়ন্তী",
            "sa" to "गुरुनानकजयन्ती", "sd" to "گرو نانڪ جينتي", "sat" to "ᱜᱩᱨᱩ ᱱᱟᱱᱚᱠ ᱡᱚᱭᱚᱱᱛᱤ", "mni" to "ꯒꯨꯔꯨ ꯅꯥꯅꯛ ꯖꯌꯟꯇꯤ"
        ),
        "chhath_puja" to mapOf(
            "te" to "ఛఠ్ పూజ", "mr" to "छठ पूजा", "ta" to "சத் பூஜை", "gu" to "છઠ પૂજા",
            "kn" to "ಛಠ್ ಪೂಜೆ", "or" to "ଛଠ୍ ପୂଜା", "ml" to "ഛഠ് പൂജ", "pa" to "ਛੱਠ ਪੂਜਾ", "as" to "ছঠ পূজা",
            "mai" to "छठि महापर्व", "ne" to "छठ पर्व", "sa" to "षष्ठीसूर्यपूजा",
            "sat" to "ᱪᱷᱚᱴ ᱯᱩᱡᱟᱹ", "mni" to "ꯆᱷꯠ ꯄꯨꯖꯥ"
        ),
        "christmas" to mapOf(
            "sa" to "बड़दिनः (क्रिसमस)", "kok" to "नाताळ", "ks" to "کرسمس", "sd" to "ڪرسمس",
            "sat" to "ᱠᱨᱤᱥᱢᱚᱥ", "mni" to "ꯀ꯭ꯔꯤꯁꯃꯁ"
        ),
        "hanuman_jayanti" to mapOf(
            "ta" to "அனுமன் ஜெயந்தி", "ur" to "ہنومان جینتی", "or" to "ହନୁମାନ ଜୟନ୍ତୀ",
            "ml" to "ഹനുമാൻ ജയന്തി", "pa" to "ਹਨੂੰਮਾਨ ਜਯੰਤੀ", "as" to "হনুমান জয়ন্তী",
            "sa" to "हनुमज्जयन्ती", "sat" to "ᱦᱚᱱᱩᱢᱟᱱ ᱡᱚᱭᱚᱱᱛᱤ", "mni" to "ꯍꯅꯨꯃꯥꯟ ꯖꯌꯟꯇꯤ"
        ),
        "akshaya_tritiya" to mapOf(
            "ur" to "اکشے ترتیا", "ml" to "അക്ഷയ തൃതീയ", "pa" to "ਅਕਸ਼ੈ ਤ੍ਰਿਤੀਆ", "as" to "অক্ষয় তৃতীয়া",
            "sa" to "अक्षयतृतीया", "sat" to "ᱚᱠᱷᱭᱚ ᱛᱨᱤᱛᱤᱭᱟ", "mni" to "ꯑꯛꯁꯌ ꯇ꯭ꯔꯤꯇꯤꯌꯥ"
        ),
        "guru_purnima" to mapOf(
            "ta" to "குரு பூர்ணிமா", "ur" to "گرو پورنیما", "or" to "ଗୁରୁ ପୂର୍ଣ୍ଣିମା",
            "ml" to "ഗുരു പൂർണിമ", "pa" to "ਗੁਰੂ ਪੂਰਨਿਮਾ", "as" to "গুৰু পূৰ্ণিমা",
            "sa" to "गुरुपूर्णिमा", "sat" to "ᱜᱩᱨᱩ ᱯᱩᱨᱱᱤᱢᱟ", "mni" to "ꯒꯨꯔꯨ ꯄꯨꯔꯅꯤꯃꯥ"
        ),
        "sharad_navratri_start" to mapOf(
            "ta" to "நவராத்திரி ஆரம்பம்", "ur" to "نوراتری", "or" to "ଶାରଦୀୟ ନବରାତ୍ରୀ",
            "ml" to "നവരാത്രി", "pa" to "ਨਵਰਾਤਰੀ", "as" to "শৰদীয়া নৱৰাত্ৰি",
            "sa" to "शारदीयनवरात्रम्", "ne" to "घटस्थापना (नवरात्र)", "sat" to "ᱱᱚᱵᱚᱨᱟᱛᱨᱤ", "mni" to "ꯅꯕꯔꯥꯇ꯭ꯔꯤ"
        ),
        "dhanteras" to mapOf(
            "te" to "ధన త్రయోదశి", "ta" to "தனத்திரயோதசி", "ur" to "دھنتیرس",
            "kn" to "ಧನತ್ರಯೋದಶಿ", "ml" to "ധൻതേരസ്", "as" to "ধনতেৰাচ",
            "sa" to "धनत्रयोदशी", "ne" to "धनतेरस (यमदीपदान)", "sat" to "ᱫᱷᱚᱱᱛᱮᱨᱚᱥ", "mni" to "ꯙꯟꯇꯦꯔꯁ"
        ),
        "bhai_dooj" to mapOf(
            "te" to "భగినీ హస్త భోజనం", "ta" to "பாய் தூஜ்", "ur" to "بھائی دوج",
            "kn" to "ಭಾಯಿ ದೂಜ್", "ml" to "ഭായ് ദൂജ്", "pa" to "ਭਾਈ ਦੂਜ", "as" to "ভাতৃ দ্বিতীয়া",
            "sa" to "भ्रातृद्वितीया", "ne" to "भाइटीका", "mai" to "भरदुतिया (भैया दूज)",
            "sat" to "ᱵᱷᱟᱭ ᱯᱷᱚᱸᱴᱟ", "mni" to "ꯅꯤꯡꯑꯣꯜ ꯆꯥꯀꯧꯕ"
        ),
        "parsi_new_year_pateti" to mapOf(
            "bn" to "পার্সি নববর্ষ (নওরোজ)", "te" to "పార్సీ నూతన సంవత్సరం", "ta" to "பார்சி புத்தாண்டு",
            "ur" to "پارسی نیا سال (نوروز)", "kn" to "ಪಾರ್ಸಿ ಹೊಸ ವರ್ಷ", "or" to "ପାର୍ସୀ ନବ ବର୍ଷ",
            "ml" to "പാർസി പുതുവർഷം", "pa" to "ਪਾਰਸੀ ਨਵਾਂ ਸਾਲ", "as" to "পাৰ্চী নৱবৰ্ষ",
            "sa" to "पारसीकनववर्षम्", "sat" to "ᱯᱟᱨᱥᱤ ᱱᱟᱣᱟ ᱥᱮᱨᱢᱟ", "mni" to "ꯄꯥꯔꯁꯤ ꯅꯧꯕ ꯆꯍꯤ"
        ),
        "jamshedi_navroz" to mapOf(
            "bn" to "জামশেদি নওরোজ", "te" to "నవరోజ్", "ta" to "நவ்ரோஸ்",
            "kn" to "ನವರೋಜ್", "or" to "ନବରୋଜ", "ml" to "നവ്റോസ്", "pa" to "ਨਵਰੋਜ਼", "as" to "নৱৰোজ",
            "ks" to "نوروز", "sd" to "نوروز", "sat" to "ᱱᱚᱵᱽᱨᱳᱡᱽ", "mni" to "ꯅꯕꯔꯣꯖ"
        ),
        "easter_sunday" to mapOf(
            "mr" to "इस्टर संडे", "ur" to "ایسٹر", "gu" to "ઇસ્ટર સન્ડે",
            "or" to "ଇଷ୍ଟର ରବିବାର", "pa" to "ਈਸਟਰ", "as" to "ইষ্টাৰ দেওবাৰ",
            "kok" to "पास्कां आयतार (ईस्टर)", "sat" to "ᱤᱥᱴᱚᱨ", "mni" to "ꯏꯁꯇꯔ"
        ),
        "paryushan_samvatsari" to mapOf(
            "bn" to "পর্যুষণ পর্ব", "te" to "పర్యుషణ పర్వం", "ta" to "பர்யுஷண் பர்வம்",
            "ur" to "پریوشن پرو", "or" to "ପର୍ଯ୍ୟୁଷଣ ପର୍ବ", "ml" to "പര്യൂഷൺ പർവ്വം",
            "pa" to "ਪਰਯੂਸ਼ਣ ਪਰਵ", "as" to "পৰ্যুষণ পৰ্ব", "sa" to "पर्युषणपर्वः",
            "sat" to "ᱯᱚᱨᱭᱩᱥᱚᱱ", "mni" to "ꯄꯔꯌꯨꯁꯟ"
        ),
        "gita_jayanti" to mapOf(
            "bn" to "গীতা জয়ন্তী", "ur" to "گیتا جینتی", "or" to "ଗୀତା ଜୟନ୍ତୀ",
            "ml" to "ഗീതാ ജയന്തി", "pa" to "ਗੀਤਾ ਜਯੰਤੀ", "as" to "গীতা জয়ন্তী",
            "sa" to "गीताजयन्ती", "sat" to "ᱜᱤᱛᱟ ᱡᱚᱭᱚᱱᱛᱤ", "mni" to "ꯒꯤꯇꯥ ꯖꯌꯟꯇꯤ"
        ),
        "ramadan_begins" to mapOf(
            "te" to "రంజాన్ ప్రారంభం", "mr" to "रमजान प्रारंभ", "ta" to "ரமலான் ஆரம்பம்",
            "gu" to "રમઝાન પ્રારંભ", "kn" to "ರಂಜಾನ್ ಆರಂಭ", "or" to "ରମଜାନ ଆରମ୍ଭ",
            "pa" to "ਰਮਜ਼ਾਨ ਸ਼ੁਰੂ", "as" to "ৰমজান আৰম্ভ", "ks" to "رمضان مُبارک آغاز",
            "sd" to "رمضان شريف شروع", "sat" to "ᱨᱚᱢᱡᱟᱱ ᱮᱦᱚᱵ", "mni" to "ꯔꯃꯖꯥꯟ ꯍꯧꯕ"
        ),
        "islamic_new_year" to mapOf(
            "te" to "ఇస్లామిక్ నూతన సంవత్సరం", "mr" to "इस्लामिक नववर्ष", "ta" to "இஸ்லாமிய புத்தாண்டு",
            "gu" to "ઇસ્લામિક નવું વર્ષ", "kn" to "ಇಸ್ಲಾಮಿಕ್ ಹೊಸ ವರ್ಷ", "or" to "ଇସଲାମୀୟ ନବ ବର୍ଷ",
            "ml" to "ഹിജ്റ പുതുവർഷം", "pa" to "ਇਸਲਾਮੀ ਨਵਾਂ ਸਾਲ", "as" to "ইছলামিক নৱবৰ্ষ",
            "ks" to "ہجری نو وریہ", "sd" to "هجري نئون سال", "sat" to "ᱦᱤᱡᱽᱨᱤ ᱱᱟᱣᱟ ᱥᱮᱨᱢᱟ", "mni" to "ꯍꯤꯖꯔꯤ ꯅꯧꯕ ꯆꯍꯤ"
        ),
        "new_year" to mapOf(
            "sa" to "आङ्ग्लनववर्षम्", "mai" to "नव वर्ष", "ne" to "नयाँ वर्ष", "kok" to "नवें वर्स",
            "doi" to "नवां साल", "brx" to "गोदान बोसोर", "sd" to "نئون سال",
            "sat" to "ᱱᱟᱣᱟ ᱥᱮᱨᱢᱟ", "mni" to "ꯑꯅꯧꯕ ꯆꯍꯤ"
        ),
        "guru_gobind_singh_jayanti" to mapOf(
            "hi" to "गुरु गोबिंद सिंह जयंती", "pa" to "ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜਯੰਤੀ", "ur" to "گرو گوبند سنگھ جینتی",
            "bn" to "গুরু গোবিন্দ সিং জয়ন্তী", "mr" to "गुरु गोविंद सिंह जयंती", "te" to "గురు గోవింద్ సింగ్ జయంతి",
            "ta" to "குரு கோவிந்த் சிங் ஜெயந்தி", "gu" to "ગુરુ ગોબિંદ સિંહ જયંતી", "kn" to "ಗುರು ಗೋಬಿಂದ್ ಸಿಂಗ್ ಜಯಂತಿ",
            "or" to "ଗୁରୁ ଗୋବିନ୍ଦ ସିଂହ ଜୟନ୍ତୀ", "ml" to "ഗുരു ഗോബിന്ദ് സിംഗ് ജയന്തി", "as" to "গুৰু গোবিন্দ সিং জয়ন্তী",
            "sa" to "गुरुगोविन्दसिंहजयन्ती", "sat" to "ᱜᱩᱨᱩ ᱜᱚᱵᱤᱸᱫᱽ ᱥᱤᱝ ᱡᱚᱭᱚᱱᱛᱤ", "mni" to "ꯒꯨꯔꯨ ꯒꯣꯕꯤꯟꯗ ꯁꯤꯡꯍ ꯖꯌꯟꯇꯤ"
        ),
        "lohri" to mapOf(
            "hi" to "लोहड़ी", "pa" to "ਲੋਹੜੀ", "ur" to "لوہڑی", "bn" to "লোহড়ি",
            "mr" to "लोहरी", "gu" to "લોહરી", "te" to "లోహ్రీ", "ta" to "லோஹ்ரி",
            "kn" to "ಲೋಹ್ರಿ", "or" to "ଲୋହରୀ", "ml" to "ലോഹ്രി", "as" to "লোহৰী",
            "doi" to "लोहड़ी", "ks" to "لوہڑی", "sd" to "لوهڙي", "sa" to "लोहड़ी-उत्सवः",
            "sat" to "ᱞᱚᱦᱲᱤ", "mni" to "ꯂꯣꯍꯔꯤ"
        ),
        "magh_bihu" to mapOf(
            "as" to "মাঘ বিহু (ভোগালী)", "bn" to "মাঘ বিহু", "hi" to "माघ बिहू (भोगाली बिहू)",
            "brx" to "दोमाशी / माग बिहु", "mni" to "ꯃꯥꯘ ꯕꯤꯍꯨ", "or" to "ମାଘ ବିହୁ",
            "ta" to "மாக பிஹு", "te" to "మాఘ బిహు", "ur" to "ماگھ بیہو", "sat" to "ᱢᱟᱜᱷ ᱵᱤᱦᱩ"
        ),
        "thaipusam" to mapOf(
            "ta" to "தைப்பூசம்", "ml" to "തൈപ്പൂയം", "te" to "తైపూసం", "kn" to "ತೈಪೂಸಂ",
            "hi" to "थाईपुसम", "bn" to "থাইপুসম", "mr" to "थाईपुसम", "gu" to "થાઈપુસમ",
            "or" to "ଥାଇପୁସମ", "ur" to "تھائی پوسم", "sa" to "तैपुसम", "sat" to "ᱛᱷᱟᱭᱯᱩᱥᱚᱢ", "mni" to "ꯊꯥꯏꯄꯨꯁꯝ"
        ),
        "losar" to mapOf(
            "hi" to "लोसर (तिब्बती नववर्ष)", "bn" to "লোসার", "as" to "লোচাৰ", "ne" to "ल्होसार",
            "ur" to "لوسر", "ks" to "لوسر", "ta" to "லோசர்", "te" to "లోసర్",
            "sat" to "ᱞᱚᱥᱟᱨ", "mni" to "ꯂꯣꯁꯥꯔ"
        ),
        "chapchar_kut" to mapOf(
            "hi" to "चपचार कुट", "bn" to "চাপচার কুট", "as" to "চাপচাৰ কুট", "mni" to "ꯆꯥꯞꯆꯥꯔ ꯀꯨꯠ",
            "ta" to "சப்சார் குட்", "te" to "చప్చార్ కుట్", "or" to "ଚାପଚାର କୁଟ", "ur" to "چپچار کٹ"
        ),
        "chhatrapati_shivaji_jayanti" to mapOf(
            "mr" to "छत्रपती शिवाजी महाराज जयंती", "hi" to "छत्रपति शिवाजी जयंती", "kok" to "शिवाजी महाराज जयंती",
            "gu" to "શિવાજી જયંતી", "kn" to "ಶಿವಾಜಿ ಜಯಂತಿ", "te" to "శివాజీ జయంతి",
            "ta" to "சிவாஜி ஜெயந்தி", "bn" to "শিবাজী জয়ন্তী", "or" to "ଶିବାଜୀ ଜୟନ୍ତୀ",
            "ur" to "شیواجی جینتی", "sa" to "शिवाजीजयन्ती"
        ),
        "sarhul" to mapOf(
            "sat" to "ᱵᱟᱦᱟ / ᱥᱚᱨᱦᱩᱞ", "hi" to "सरहुल", "bn" to "সরহুল", "or" to "ସରହୁଲ",
            "mai" to "सरहुल", "ur" to "سرہول", "ta" to "சர்ஹுல்", "te" to "సర్హుల్"
        ),
        "utkala_dibasa" to mapOf(
            "or" to "ଉତ୍କଳ ଦିବସ", "hi" to "उत्कल दिवस (ओडिशा दिवस)", "bn" to "উৎকল দিবস",
            "sa" to "उत्कलदिवसः", "sat" to "ᱩᱛᱠᱚᱲ ᱢᱟᱦᱟ", "te" to "ఉత్కళ దినోత్సవం",
            "ta" to "உத்கல் தினம்", "ur" to "اتکل دیوس"
        ),
        "maharashtra_gujarat_day" to mapOf(
            "mr" to "महाराष्ट्र दिन", "gu" to "ગુજરાત દિવસ", "hi" to "महाराष्ट्र / गुजरात दिवस",
            "kok" to "महाराष्ट्र दीस", "bn" to "মহারাষ্ট্র / গুজরাট দিবস", "ur" to "مہاراشٹر / گجرات ڈے"
        ),
        "raja_parba" to mapOf(
            "or" to "ରଜ ପର୍ବ", "hi" to "रज पर्व", "bn" to "রজ পর্ব", "sat" to "ᱨᱚᱡᱚ ᱯᱚᱨᱚᱵᱽ",
            "as" to "ৰজ পৰ্ব", "te" to "రజ పర్వం", "ur" to "رج پرب"
        ),
        "hemis_festival" to mapOf(
            "hi" to "हेमिस महोत्सव", "ur" to "ہیمس فیسٹیول", "ks" to "ہیمس میلہ",
            "bn" to "হেমিস উৎসব", "ne" to "हेमिस महोत्सव", "pa" to "ਹੇਮਿਸ ਮੇਲਾ"
        ),
        "bonalu" to mapOf(
            "te" to "బోనాలు", "hi" to "बोनालू", "ur" to "بونالو", "ta" to "போனாலு",
            "kn" to "ಬೋನಾಲು", "mr" to "बोनालू", "bn" to "বোনালু", "or" to "ବୋନାଲୁ"
        ),
        "rath_yatra" to mapOf(
            "or" to "ରଥ ଯାତ୍ରା (ଶ୍ରୀଗୁଣ୍ଡିଚା)", "hi" to "रथ यात्रा", "bn" to "রথযাত্রা",
            "as" to "ৰথ যাত্ৰা", "te" to "రథయాత్ర", "ta" to "ரத யாத்திரை",
            "kn" to "ರಥಯಾತ್ರೆ", "ml" to "രഥയാത്ര", "gu" to "રથયાત્રા",
            "mr" to "रथयात्रा", "pa" to "ਰੱਥ ਯਾਤਰਾ", "ur" to "رتھ یاترا",
            "sa" to "रथयात्रा", "sat" to "ᱨᱚᱛᱷ ᱡᱟᱛᱨᱟ", "mni" to "ꯀꯥꯡ ꯆꯤꯡꯕ (ꯔꯊ ꯌꯥꯇ꯭ꯔꯥ)"
        ),
        "nuakhai" to mapOf(
            "or" to "ନୂଆଖାଇ", "hi" to "नुआखाई", "bn" to "নুয়াখাই", "sat" to "ᱱᱩᱣᱟᱠᱷᱟᱭ",
            "te" to "నువాఖాయ్", "sa" to "नवान्नपर्वः (नुआखाई)", "ur" to "نواکھائی"
        ),
        "bathukamma" to mapOf(
            "te" to "బతుకమ్మ", "hi" to "बतुकम्मा", "ur" to "بتوکما", "ta" to "பதுகம்மா",
            "kn" to "ಬತುಕಮ್ಮ", "mr" to "बतुकम्मा", "bn" to "বাতুকাম্মা", "or" to "ବତୁକମ୍ମା"
        ),
        "karwa_chauth" to mapOf(
            "hi" to "करवा चौथ", "pa" to "ਕਰਵਾ ਚੌਥ", "ur" to "کروا چوتھ", "doi" to "करवा चौथ",
            "gu" to "કરવા ચોથ", "mr" to "करवा चौथ", "bn" to "করবা চৌথ", "or" to "କରବା ଚୌଥ",
            "te" to "కర్వా చౌత్", "ta" to "கர்வா சௌத்", "sa" to "करकचतुर्थी"
        ),
        "karnataka_rajyotsava" to mapOf(
            "kn" to "ಕರ್ನಾಟಕ ರಾಜ್ಯೋತ್ಸವ", "hi" to "कर्नाटक राज्योत्सव", "ta" to "கர்நாடக மாநில தினம்",
            "te" to "కర్ణాటక రాజ్యోత్సవం", "ml" to "കർണാടക രാജ്യോത്സവം", "mr" to "कर्नाटक राज्योत्सव",
            "ur" to "کرناٹک راجیوتسو", "sa" to "कर्नाटकराज्योत्सवः"
        ),
        "wangala_festival" to mapOf(
            "hi" to "वांगला महोत्सव", "bn" to "ওয়াংলা উৎসব", "as" to "ৱাংলা উৎসৱ",
            "ur" to "وانگلا فیسٹیول", "mni" to "ꯋꯥꯡꯒꯂꯥ ꯀꯨꯝꯍꯩ"
        ),
        "hornbill_festival" to mapOf(
            "hi" to "हॉर्नबिल महोत्सव", "as" to "হৰ্ণবিল উৎসৱ", "bn" to "হর্নবিল উৎসব",
            "mni" to "ꯍꯣꯔꯟꯕꯤꯜ ꯐꯦꯁꯇꯤꯕꯦꯜ", "ur" to "ہارن بل فیسٹیول"
        ),
        "goa_liberation_day" to mapOf(
            "kok" to "गोंय मुक्ती दीस", "mr" to "गोवा मुक्ती दिन", "hi" to "गोवा मुक्ति दिवस",
            "kn" to "ಗೋವಾ ವಿಮೋಚನಾ ದಿನ", "bn" to "গোয়া মুক্তি দিবস", "ur" to "گوا یومِ آزادی"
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

        // Script-cluster fallback so Devanagari & Perso-Arabic Scheduled Languages never fall back to English
        // when a regional festival already provides an adjacent-script translation.
        val fallbackCodes = when (code) {
            "kok" -> listOf("mr", "hi")
            "mai", "ne", "doi", "brx", "sa" -> listOf("hi", "mr")
            "ks", "sd" -> listOf("ur")
            else -> emptyList()
        }
        for (fb in fallbackCodes) {
            explicitLocalizedNames[fb]?.takeIf { it.isNotBlank() }?.let { return it }
            festivalKeyTranslations[canonicalKey]?.get(fb)?.takeIf { it.isNotBlank() }?.let { return it }
        }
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
