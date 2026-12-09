package com.example.data.holidays

/**
 * Multi-script Panchang terminology covering Tithi (30 lunar phases), Paksha,
 * Nakshatra (27 lunar mansions), Nitya Yoga (27), and Karana (11) across India's
 * writing systems so Daily Panchang displays natively for every supported language.
 */
object PanchangLocalization {

    private val tithisEn = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima",
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Amavasya"
    )

    private val tithisDevanagari = listOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी",
        "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
        "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी", "पूर्णिमा",
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी",
        "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
        "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी", "अमावस्या"
    )

    private val tithisOdia = listOf(
        "ପ୍ରତିପଦା", "ଦ୍ୱିତୀୟା", "ତୃତୀୟା", "ଚତୁର୍ଥୀ", "ପଞ୍ଚମୀ",
        "ଷଷ୍ଠୀ", "ସପ୍ତମୀ", "ଅଷ୍ଟମୀ", "ନବମୀ", "ଦଶମୀ",
        "ଏକାଦଶୀ", "ଦ୍ୱାଦଶୀ", "ତ୍ରୟୋଦଶୀ", "ଚତୁର୍ଦ୍ଦଶୀ", "ପୂର୍ଣ୍ଣିମା",
        "ପ୍ରତିପଦା", "ଦ୍ୱିତୀୟା", "ତୃତୀୟା", "ଚତୁର୍ଥୀ", "ପଞ୍ଚମୀ",
        "ଷଷ୍ଠୀ", "ସପ୍ତମୀ", "ଅଷ୍ଟମୀ", "ନବମୀ", "ଦଶମୀ",
        "ଏକାଦଶୀ", "ଦ୍ୱାଦଶୀ", "ତ୍ରୟୋଦଶୀ", "ଚତୁର୍ଦ୍ଦଶୀ", "ଅମାବାସ୍ୟା"
    )

    private val tithisBengali = listOf(
        "প্রতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী",
        "ষষ্ঠী", "সপ্তমী", "অষ্টমী", "নবমী", "দশমী",
        "একাদশী", "দ্বাদশী", "ত্রয়োদশী", "চতুর্দশী", "পূর্ণিমা",
        "প্রতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী",
        "ষষ্ঠী", "সপ্তমী", "অষ্টমী", "নবমী", "দশমী",
        "একাদশী", "দ্বাদশী", "ত্রয়োদশী", "চতুর্দশী", "অমাবস্যা"
    )

    private val tithisTelugu = listOf(
        "పాడ్యమి", "విదియ", "తదియ", "చవితి", "పంచమి",
        "షష్ఠి", "సప్తమి", "అష్టమి", "నవమి", "దశమి",
        "ఏకాదశి", "ద్వాదశి", "త్రయోదశి", "చతుర్దశి", "పూర్ణిమ",
        "పాడ్యమి", "విదియ", "తదియ", "చవితి", "పంచమి",
        "షష్ఠి", "సప్తమి", "అష్టమి", "నవమి", "దశమి",
        "ఏకాదశి", "ద్వాదశి", "త్రయోదశి", "చతుర్దశి", "అమావాస్య"
    )

    private val tithisTamil = listOf(
        "பிரதமை", "துவிதியை", "திருதியை", "சதுர்த்தி", "பஞ்சமி",
        "சஷ்டி", "சப்தமி", "அஷ்டமி", "நவமி", "தசமி",
        "ஏகாதசி", "துவாதசி", "திரயோதசி", "சதுர்தசி", "பௌர்ணமி",
        "பிரதமை", "துவிதியை", "திருதியை", "சதுர்த்தி", "பஞ்சமி",
        "சஷ்டி", "சப்தமி", "அஷ்டமி", "நவமி", "தசமி",
        "ஏகாதசி", "துவாதசி", "திரயோதசி", "சதுர்தசி", "அமாவாசை"
    )

    private val tithisKannada = listOf(
        "ಪಾಡ್ಯ", "ಬಿದಿಗೆ", "ತದಿಗೆ", "ಚೌತಿ", "ಪಂಚಮಿ",
        "ಷಷ್ಠಿ", "ಸಪ್ತಮಿ", "ಅಷ್ಟಮಿ", "ನವಮಿ", "ದಶಮಿ",
        "ಏಕಾದಶಿ", "ದ್ವಾದಶಿ", "ತ್ರಯೋದಶಿ", "ಚತುರ್ದಶಿ", "ಹುಣ್ಣಿಮೆ",
        "ಪಾಡ್ಯ", "ಬಿದಿಗೆ", "ತದಿಗೆ", "ಚೌತಿ", "ಪಂಚಮಿ",
        "ಷಷ್ಠಿ", "ಸಪ್ತಮಿ", "ಅಷ್ಟಮಿ", "ನವಮಿ", "ದಶಮಿ",
        "ಏಕಾದಶಿ", "ದ್ವಾದಶಿ", "ತ್ರಯೋದಶಿ", "ಚತುರ್ದಶಿ", "ಅಮಾವಾಸ್ಯೆ"
    )

    private val tithisMalayalam = listOf(
        "പ്രഥമ", "ദ്വിതീയ", "തൃതീയ", "ചതുർത്ഥി", "പഞ്ചമി",
        "ഷഷ്ഠി", "സപ്തമി", "അഷ്ടമി", "നവമി", "ദശമി",
        "ഏകാദശി", "ദ്വാദശി", "ത്രയോദശി", "ചതുർദശി", "പൗർണമി",
        "പ്രഥമ", "ദ്വിതീയ", "തൃതീയ", "ചതുർത്ഥി", "പഞ്ചമി",
        "ഷഷ്ഠി", "സപ്തമി", "അഷ്ടമി", "നവമി", "ദശമി",
        "ഏകാദശി", "ദ്വാദശി", "ത്രയോദശി", "ചതുർദശി", "അമാവാസി"
    )

    private val tithisGujarati = listOf(
        "પડવો", "બીજ", "ત્રીજ", "ચોથ", "પાંચમ",
        "છઠ્ઠ", "સાતમ", "આઠમ", "નોમ", "દશમ",
        "અગિયારસ", "બારસ", "તેરસ", "ચૌદશ", "પૂનમ",
        "પડવો", "બીજ", "ત્રીજ", "ચોથ", "પાંચમ",
        "છઠ્ઠ", "સાતમ", "આઠમ", "નોમ", "દશમ",
        "અગિયારસ", "બારસ", "તેરસ", "ચૌદશ", "અમાસ"
    )

    private val tithisPunjabi = listOf(
        "ਪ੍ਰਤਿਪਦਾ", "ਦੁਤੀਆ", "ਤ੍ਰਿਤੀਆ", "ਚਤੁਰਥੀ", "ਪੰਚਮੀ",
        "ਸ਼ਸ਼ਠੀ", "ਸਪਤਮੀ", "ਅਸ਼ਟਮੀ", "ਨਵਮੀ", "ਦਸ਼ਮੀ",
        "ਇਕਾਦਸ਼ੀ", "ਦੁਆਦਸ਼ੀ", "ਤ੍ਰਯੋਦਸ਼ੀ", "ਚਤੁਰਦਸ਼ੀ", "ਪੂਰਨਮਾਸ਼ੀ",
        "ਪ੍ਰਤਿਪਦਾ", "ਦੁਤੀਆ", "ਤ੍ਰਿਤੀਆ", "ਚਤੁਰਥੀ", "ਪੰਚਮੀ",
        "ਸ਼ਸ਼ਠੀ", "ਸਪਤਮੀ", "ਅਸ਼ਟਮੀ", "ਨਵਮੀ", "ਦਸ਼ਮੀ",
        "ਇਕਾਦਸ਼ੀ", "ਦੁਆਦਸ਼ੀ", "ਤ੍ਰਯੋਦਸ਼ੀ", "ਚਤੁਰਦਸ਼ੀ", "ਮੱਸਿਆ"
    )

    private val tithisUrdu = listOf(
        "پڑوا", "دوج", "تیج", "چوتھ", "پنچمی",
        "چھٹ", "ستمی", "اشٹمی", "نومی", "دسمی",
        "اکادشی", "دوادشی", "تیرس", "چودس", "پورنماشی",
        "پڑوا", "دوج", "تیج", "چوتھ", "پنچمی",
        "چھٹ", "ستمی", "اشٹمی", "نومی", "دسمی",
        "اکادشی", "دوادشی", "تیرس", "چودس", "اماوسیا"
    )

    private val tithisAssamese = listOf(
        "প্ৰতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুৰ্থী", "পঞ্চমী",
        "ষষ্ঠী", "সপ্তমী", "অষ্টমী", "নৱমী", "দশমী",
        "একাদশী", "দ্বাদশী", "ত্ৰয়োদশী", "চতুৰ্দশী", "পূৰ্ণিমা",
        "প্ৰতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুৰ্থী", "পঞ্চমী",
        "ষষ্ঠী", "সপ্তমী", "অষ্টমী", "নৱমী", "দশমী",
        "একাদশী", "দ্বাদশী", "ত্ৰয়োদশী", "চতুৰ্দশী", "অমাৱস্যা"
    )

    private val tithisSantali = listOf(
        "ᱯᱨᱚᱛᱤᱯᱚᱫᱟ", "ᱫᱽᱣᱤᱛᱤᱭᱟ", "ᱛᱨᱤᱛᱤᱭᱟ", "ᱪᱚᱛᱩᱨᱛᱷᱤ", "ᱯᱚᱸᱪᱚᱢᱤ",
        "ᱥᱚᱥᱴᱷᱤ", "ᱥᱚᱯᱛᱚᱢᱤ", "ᱚᱥᱴᱚᱢᱤ", "ᱱᱚᱵᱚᱢᱤ", "ᱫᱚᱥᱚᱢᱤ",
        "ᱮᱠᱟᱫᱚᱥᱤ", "ᱫᱽᱣᱟᱫᱚᱥᱤ", "ᱛᱨᱚᱭᱚᱫᱚᱥᱤ", "ᱪᱚᱛᱩᱨᱫᱚᱥᱤ", "ᱠᱩᱱᱟᱹᱢᱤ",
        "ᱯᱨᱚᱛᱤᱯᱚᱫᱟ", "ᱫᱽᱣᱤᱛᱤᱭᱟ", "ᱛᱨᱤᱛᱤᱭᱟ", "ᱪᱚᱛᱩᱨᱛᱷᱤ", "ᱯᱚᱸᱪᱚᱢᱤ",
        "ᱥᱚᱥᱴᱷᱤ", "ᱥᱚᱯᱛᱚᱢᱤ", "ᱚᱥᱴᱚᱢᱤ", "ᱱᱚᱵᱚᱢᱤ", "ᱫᱚᱥᱚᱢᱤ",
        "ᱮᱠᱟᱫᱚᱥᱤ", "ᱫᱽᱣᱟᱫᱚᱥᱤ", "ᱛᱨᱚᱭᱚᱫᱚᱥᱤ", "ᱪᱚᱛᱩᱨᱫᱚᱥᱤ", "ᱟᱢᱟᱵᱟᱥᱭᱟ"
    )

    private val tithisManipuri = listOf(
        "ꯄ꯭ꯔꯇꯤꯄꯗ", "ꯗ꯭ꯋꯤꯇꯤꯌꯥ", "ꯇ꯭ꯔꯤꯇꯤꯌꯥ", "ꯆꯇꯨꯔꯊꯤ", "ꯄꯟꯆꯃꯤ",
        "ꯁꯁꯊꯤ", "ꯁꯞꯇꯃꯤ", "ꯑꯁꯇꯃꯤ", "ꯅꯕꯃꯤ", "ꯗꯁꯃꯤ",
        "ꯑꯦꯀꯥꯗꯁꯤ", "ꯗ꯭ꯋꯥꯗꯁꯤ", "ꯇ꯭ꯔꯌꯣꯗꯁꯤ", "ꯆꯇꯨꯔꯗꯁꯤ", "ꯄꯨꯔꯅꯤꯃꯥ",
        "ꯄ꯭ꯔꯇꯤꯄꯗ", "ꯗ꯭ꯋꯤꯇꯤꯌꯥ", "ꯇ꯭ꯔꯤꯇꯤꯌꯥ", "ꯆꯇꯨꯔꯊꯤ", "ꯄꯟꯆꯃꯤ",
        "ꯁꯁꯊꯤ", "ꯁꯞꯇꯃꯤ", "ꯑꯁꯇꯃꯤ", "ꯅꯕꯃꯤ", "ꯗꯁꯃꯤ",
        "ꯑꯦꯀꯥꯗꯁꯤ", "ꯗ꯭ꯋꯥꯗꯁꯤ", "ꯇ꯭ꯔꯌꯣꯗꯁꯤ", "ꯆꯇꯨꯔꯗꯁꯤ", "ꯑꯃꯥꯕꯁ꯭ꯌꯥ"
    )

    private val nakshatrasEn = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta",
        "Shatabhisha", "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    private val nakshatrasDevanagari = listOf(
        "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा",
        "पुनर्वसु", "पुष्य", "अश्लेषा", "मघा", "पूर्व फाल्गुनी", "उत्तर फाल्गुनी",
        "हस्त", "चित्रा", "स्वाती", "विशाखा", "अनुराधा", "ज्येष्ठा",
        "मूल", "पूर्वाषाढ़ा", "उत्तराषाढ़ा", "श्रवण", "धनिष्ठा",
        "शतभिषा", "पूर्व भाद्रपद", "उत्तर भाद्रपद", "रेवती"
    )

    private val nakshatrasOdia = listOf(
        "ଅଶ୍ୱିନୀ", "ଦ୍ୱିଜା", "କୃତ୍ତିକା", "ରୋହିଣୀ", "ମୃଗଶିରା", "ଆର୍ଦ୍ରା",
        "ପୁନର୍ବସୁ", "ପୁଷ୍ୟା", "ଅଶ୍ଳେଷା", "ମଘା", "ପୂର୍ବାଫାଲ୍‌ଗୁନୀ", "ଉତ୍ତରାଫାଲ୍‌ଗୁନୀ",
        "ହସ୍ତା", "ଚିତ୍ରା", "ସ୍ୱାତୀ", "ବିଶାଖା", "ଅନୁରାଧା", "ଜ୍ୟେଷ୍ଠା",
        "ମୂଳା", "ପୂର୍ବାଷାଢ଼ା", "ଉତ୍ତରାଷାଢ଼ା", "ଶ୍ରବଣା", "ଧନିଷ୍ଠା",
        "ଶତଭିଷା", "ପୂର୍ବଭାଦ୍ରପଦ", "ଉତ୍ତରଭାଦ୍ରପଦ", "ରେବତୀ"
    )

    private val nakshatrasBengali = listOf(
        "অশ্বিনী", "ভরণী", "কৃত্তিকা", "রোহিণী", "মৃগশিরা", "আর্দ্রা",
        "পুনর্বসু", "পুষ্যা", "অশ্লেষা", "মঘা", "পূর্বফল্গুনী", "উত্তরফল্গুনী",
        "হস্তা", "চিত্রা", "স্বাতী", "বিশাখা", "অনুরাধা", "জ্যেষ্ঠা",
        "মূলা", "পূর্বাষাঢ়া", "উত্তরাষাঢ়া", "শ্রবণা", "ধনিষ্ঠা",
        "শতভিষা", "পূর্বভাদ্রপদ", "উত্তরভাদ্রপদ", "রেবতী"
    )

    private val nakshatrasTelugu = listOf(
        "అశ్విని", "భరణి", "కృత్తిక", "రోహిణి", "మృగశిర", "ఆర్ద్ర",
        "పునర్వసు", "పుష్యమి", "ఆశ్లేష", "మఘ", "పూర్వ ఫల్గుణి", "ఉత్తర ఫల్గుణి",
        "హస్త", "చిత్త", "స్వాతి", "విశాఖ", "అనురాధ", "జ్యేష్ఠ",
        "మూల", "పూర్వాషాఢ", "ఉత్తరాషాఢ", "శ్రవణం", "ధనిష్ఠ",
        "శతభిషం", "పూర్వాభాద్ర", "ఉత్తరాభాద్ర", "రేవతి"
    )

    private val nakshatrasTamil = listOf(
        "அஸ்வினி", "பரணி", "கார்த்திகை", "ரோகிணி", "மிருகசீரிடம்", "திருவாதிரை",
        "புனர்பூசம்", "பூசம்", "ஆயில்யம்", "மகம்", "பூரம்", "உத்திரம்",
        "ஹஸ்தம்", "சித்திரை", "சுவாதி", "விசாகம்", "அனுஷம்", "கேட்டை",
        "மூலம்", "பூராடம்", "உத்திராடம்", "திருவோணம்", "அவிட்டம்",
        "சதயம்", "பூரட்டாதி", "உத்திரட்டாதி", "ரேவதி"
    )

    private val nakshatrasKannada = listOf(
        "ಅಶ್ವಿನಿ", "ಭರಣಿ", "ಕೃತ್ತಿಕಾ", "ರೋಹಿಣಿ", "ಮೃಗಶಿರ", "ಆರ್ದ್ರಾ",
        "ಪುನರ್ವಸು", "ಪುಷ್ಯ", "ಆಶ್ಲೇಷ", "ಮಘ", "ಪೂರ್ವ ಫಲ್ಗುಣಿ", "ಉತ್ತರ ಫಲ್ಗುಣಿ",
        "ಹಸ್ತ", "ಚಿತ್ರಾ", "ಸ್ವಾತಿ", "ವಿಶಾಖಾ", "ಅನುರಾಧ", "ಜ್ಯೇಷ್ಠ",
        "ಮೂಲ", "ಪೂರ್ವಾಷಾಢ", "ಉತ್ತರಾಷಾಢ", "ಶ್ರವಣ", "ಧನಿಷ್ಠಾ",
        "ಶತಭಿಷ", "ಪೂರ್ವಾಭಾದ್ರ", "ಉತ್ತರಾಭಾದ್ರ", "ರೇವತಿ"
    )

    private val nakshatrasMalayalam = listOf(
        "അശ്വതി", "ഭരണി", "കാർത്തിക", "രോഹിണി", "മകയിരം", "തിരുവാതിര",
        "പുണർതം", "പൂയം", "ആയില്യം", "മകം", "പൂരം", "ഉത്രം",
        "അത്തം", "ചിത്തിര", "ചോതി", "വിശാഖം", "അനിഴം", "തൃക്കേട്ട",
        "മൂലം", "പൂരാടം", "ഉത്രാടം", "തിരുവോണം", "അവിട്ടം",
        "ചതയം", "പൂരുരുട്ടാതി", "ഉത്രട്ടാതി", "രേവതി"
    )

    private val nakshatrasGujarati = listOf(
        "અશ્વિની", "ભરણી", "કૃત્તિકા", "રોહિણી", "મૃગશિરા", "આર્દ્રા",
        "પુનર્વસુ", "પુષ્ય", "આશ્લેષા", "મઘા", "પૂર્વા ફાલ્ગુની", "ઉત્તરા ફાલ્ગુની",
        "હસ્ત", "ચિત્રા", "સ્વાતિ", "વિશાખા", "અનુરાધા", "જ્યેષ્ઠા",
        "મૂળ", "પૂર્વાષાઢા", "ઉત્તરાષાઢા", "શ્રવણ", "ધનિષ્ઠા",
        "શતભિષા", "પૂર્વ ભાદ્રપદ", "ઉત્તર ભાદ્રપદ", "રેવતી"
    )

    private val nakshatrasPunjabi = listOf(
        "ਅਸ਼ਵਨੀ", "ਭਰਨੀ", "ਕ੍ਰਿਤਿਕਾ", "ਰੋਹਿਣੀ", "ਮ੍ਰਿਗਸ਼ਿਰਾ", "ਆਰਦਰਾ",
        "ਪੁਨਰਵਸੂ", "ਪੁਸ਼ਯ", "ਅਸ਼ਲੇਸ਼ਾ", "ਮਘਾ", "ਪੂਰਵਾ ਫਾਲਗੁਨੀ", "ਉੱਤਰਾ ਫਾਲਗੁਨੀ",
        "ਹਸਤ", "ਚਿਤਰਾ", "ਸਵਾਤੀ", "ਵਿਸ਼ਾਖਾ", "ਅਨੁਰਾਧਾ", "ਜਯੇਸ਼ਠਾ",
        "ਮੂਲ", "ਪੂਰਵਾਸ਼ਾਢਾ", "ਉੱਤਰਾਸ਼ਾਢਾ", "ਸ਼੍ਰਵਣ", "ਧਨਿਸ਼ਠਾ",
        "ਸ਼ਤਭਿਸ਼ਾ", "ਪੂਰਵ ਭਾਦਰਪਦ", "ਉੱਤਰ ਭਾਦਰਪਦ", "ਰੇਵਤੀ"
    )

    private val nakshatrasUrdu = listOf(
        "اشونی", "بھرنی", "کرتیکا", "روہنی", "مرگشرا", "آردرا",
        "پنروسو", "پشیہ", "اشلیشا", "مگھا", "پوروا پھالگنی", "اترا پھالگنی",
        "ہست", "چترا", "سواتی", "وشاکھا", "انورادھا", "جیشٹھا",
        "مول", "پوروا اشاڑھا", "اترا اشاڑھا", "شرون", "دھنشٹھا",
        "شتبھشا", "پوروا بھادرپد", "اترا بھادرپد", "ریوتی"
    )

    private val nakshatrasAssamese = listOf(
        "অশ্বিনী", "ভৰণী", "কৃত্তিকা", "ৰোহিণী", "মৃগশিৰা", "আৰ্দ্ৰা",
        "পুনৰ্বসু", "পুষ্যা", "অশ্লেষা", "মঘা", "পূৰ্বফল্গুনী", "উত্তৰফল্গুনী",
        "হস্তা", "চিত্ৰা", "স্বাতী", "বিশাখা", "অনুৰাধা", "জ্যেষ্ঠা",
        "মূলা", "পূৰ্বাষাঢ়া", "উত্তৰাষাঢ়া", "শ্ৰৱণা", "ধনিষ্ঠা",
        "শতভিষা", "পূৰ্বভাদ্ৰপদ", "উত্তৰভাদ্ৰপদ", "ৰেৱতী"
    )

    private val nakshatrasSantali = listOf(
        "ᱚᱥᱣᱤᱱᱤ", "ᱵᱷᱚᱨᱚᱱᱤ", "ᱠᱨᱤᱛᱤᱠᱟ", "ᱨᱚᱦᱤᱱᱤ", "ᱢᱨᱤᱜᱚᱥᱤᱨᱟ", "ᱟᱨᱫᱽᱨᱟ",
        "ᱯᱩᱱᱚᱨᱵᱚᱥᱩ", "ᱯᱩᱥᱭᱚ", "ᱚᱥᱞᱮᱥᱟ", "ᱢᱚᱜᱷᱟ", "ᱯᱩᱨᱵᱚ ᱯᱷᱟᱞᱜᱩᱱᱤ", "ᱩᱛᱚᱨ ᱯᱷᱟᱞᱜᱩᱱᱤ",
        "ᱦᱚᱥᱛᱚ", "ᱪᱤᱛᱨᱟ", "ᱥᱣᱟᱛᱤ", "ᱵᱤᱥᱟᱠᱷᱟ", "ᱚᱱᱩᱨᱟᱫᱷᱟ", "ᱡᱭᱮᱥᱴᱷᱟ",
        "ᱢᱩᱞᱚ", "ᱯᱩᱨᱵᱟᱥᱟᱲᱟ", "ᱩᱛᱚᱨᱟᱥᱟᱲᱟ", "ᱥᱨᱚᱵᱚᱱ", "ᱫᱷᱚᱱᱤᱥᱴᱷᱟ",
        "ᱥᱚᱛᱚᱵᱷᱤᱥᱟ", "ᱯᱩᱨᱵᱚ ᱵᱷᱟᱫᱨᱚᱯᱚᱫ", "ᱩᱛᱚᱨ ᱵᱷᱟᱫᱨᱚᱯᱚᱫ", "ᱨᱮᱵᱚᱛᱤ"
    )

    private val nakshatrasManipuri = listOf(
        "ꯑꯁ꯭ꯋꯤꯅꯤ", "ꯚꯔꯅꯤ", "ꯀ꯭ꯔꯤꯇꯤꯀꯥ", "ꯔꯣꯍꯤꯅꯤ", "ꯃ꯭ꯔꯤꯒꯁꯤꯔꯥ", "ꯑꯥꯔꯗ꯭ꯔꯥ",
        "ꯄꯨꯅꯔꯕꯁꯨ", "ꯄꯨꯁ꯭ꯌ", "ꯑꯁ꯭ꯂꯦꯁꯥ", "ꯃꯘꯥ", "ꯄꯨꯔꯕ ꯐꯥꯜꯒꯨꯅꯤ", "ꯎꯠꯇꯔ ꯐꯥꯜꯒꯨꯅꯤ",
        "ꯍꯁ꯭ꯇ", "ꯆꯤꯇ꯭ꯔꯥ", "ꯁ꯭ꯋꯥꯇꯤ", "ꯕꯤꯁꯥꯈꯥ", "ꯑꯅꯨꯔꯥꯙꯥ", "ꯖ꯭ꯌꯦꯁꯊꯥ",
        "ꯃꯨꯂ", "ꯄꯨꯔꯕꯥꯁꯥꯙꯥ", "ꯎꯠꯇꯔꯥꯁꯥꯙꯥ", "ꯁ꯭ꯔꯕꯅ", "ꯙꯅꯤꯁꯊꯥ",
        "ꯁꯇꯚꯤꯁꯥ", "ꯄꯨꯔꯕ ꯚꯥꯗ꯭ꯔꯄꯗ", "ꯎꯠꯇꯔ ꯚꯥꯗ꯭ꯔꯄꯗ", "ꯔꯦꯕꯇꯤ"
    )

    private val yogasEn = listOf(
        "Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana",
        "Atiganda", "Sukarma", "Dhriti", "Shula", "Ganda",
        "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra",
        "Siddhi", "Vyatipata", "Variyan", "Parigha", "Shiva",
        "Siddha", "Sadhya", "Shubha", "Shukla", "Brahma",
        "Indra", "Vaidhriti"
    )

    private val yogasDevanagari = listOf(
        "विष्कम्भ", "प्रीति", "आयुष्मान", "सौभाग्य", "शोभन",
        "अतिगण्ड", "सुकर्मा", "धृति", "शूल", "गण्ड",
        "वृद्धि", "ध्रुव", "व्याघात", "हर्षण", "वज्र",
        "सिद्धि", "व्यतीपात", "वरीयान", "परिघ", "शिव",
        "सिद्ध", "साध्य", "शुभ", "शुक्ल", "ब्रह्म",
        "इन्द्र", "वैधृति"
    )

    private val yogasOdia = listOf(
        "ବିଷ୍କମ୍ଭ", "ପ୍ରୀତି", "ଆୟୁଷ୍ମାନ", "ସୌଭାଗ୍ୟ", "ଶୋଭନ",
        "ଅତିଗଣ୍ଡ", "ସୁକର୍ମା", "ଧୃତି", "ଶୂଳ", "ଗଣ୍ଡ",
        "ବୃଦ୍ଧି", "ଧ୍ରୁବ", "ବ୍ୟାଘାତ", "ହର୍ଷଣ", "ବଜ୍ର",
        "ସିଦ୍ଧି", "ବ୍ୟତୀପାତ", "ବରୀୟାନ", "ପରିଘ", "ଶିବ",
        "ସିଦ୍ଧ", "ସାଧ୍ୟ", "ଶୁଭ", "ଶୁକ୍ଳ", "ବ୍ରହ୍ମ",
        "ଇନ୍ଦ୍ର", "ବୈଧୃତି"
    )

    private val yogasBengali = listOf(
        "বিষ্কম্ভ", "প্রীতি", "আয়ুষ্মান", "সৌভাগ্য", "শোভন",
        "অতিগণ্ড", "সুকর্মা", "ধৃতি", "শূল", "গণ্ড",
        "বৃদ্ধি", "ধ্রুব", "ব্যাঘাত", "হর্ষণ", "বজ্র",
        "সিদ্ধি", "ব্যতীপাত", "বরীয়ান", "পরিঘ", "শিব",
        "সিদ্ধ", "সাধ্য", "শুভ", "শুক্ল", "ব্রহ্ম",
        "ইন্দ্র", "বৈধৃতি"
    )

    private val yogasTelugu = listOf(
        "విష్కంభ", "ప్రీతి", "ఆయుష్మాన్", "సౌభాగ్య", "శోభన",
        "అతిగండ", "సుకర్మ", "ధృతి", "శూల", "గండ",
        "వృద్ధి", "ధ్రువ", "వ్యాఘాత", "హర్షణ", "వజ్ర",
        "సిద్ధి", "వ్యతీపాత", "వరీయాన్", "పరిఘ", "శివ",
        "సిద్ధ", "సాధ్య", "శుభ", "శుక్ల", "బ్రహ్మ",
        "ఇంద్ర", "వైధృతి"
    )

    private val yogasTamil = listOf(
        "விஷ்கம்பம்", "பிரீதி", "ஆயுஷ்மான்", "சௌபாக்கியம்", "சோபனம்",
        "அதிகண்டம்", "சுகர்மம்", "திருதி", "சூலம்", "கண்டம்",
        "விருத்தி", "துருவம்", "வியாகாதம்", "ஹர்ஷணம்", "வஜ்ரம்",
        "சித்தி", "வியதீபாதம்", "வரியான்", "பரிகம்", "சிவம்",
        "சித்தம்", "சாத்தியம்", "சுபம்", "சுக்லம்", "பிரம்மம்",
        "இந்திரம்", "வைதிருதி"
    )

    private val yogasKannada = listOf(
        "ವಿಷ್ಕಂಭ", "ಪ್ರೀತಿ", "ಆಯುಷ್ಮಾನ್", "ಸೌಭಾಗ್ಯ", "ಶೋಭನ",
        "ಅತಿಗಂಡ", "ಸುಕರ್ಮ", "ಧೃತಿ", "ಶೂಲ", "ಗಂಡ",
        "ವೃದ್ಧಿ", "ಧ್ರುವ", "ವ್ಯಾಘಾತ", "ಹರ್ಷಣ", "ವಜ್ರ",
        "ಸಿದ್ಧಿ", "ವ್ಯತೀಪಾತ", "ವರೀಯಾನ್", "ಪರಿಘ", "ಶಿವ",
        "ಸಿದ್ಧ", "ಸಾಧ್ಯ", "ಶುಭ", "ಶುಕ್ಲ", "ಬ್ರಹ್ಮ",
        "ಇಂದ್ರ", "ವೈಧೃತಿ"
    )

    private val yogasMalayalam = listOf(
        "വിഷ്കംഭം", "പ്രീതി", "ആയുഷ്മാൻ", "സൗഭാഗ്യം", "ശോഭനം",
        "അതിഗണ്ഡം", "സുകർമ്മം", "ധൃതി", "ശൂലം", "ഗണ്ഡം",
        "വൃദ്ധി", "ധ്രുവം", "വ്യാഘാതം", "ഹർഷണം", "വജ്രം",
        "സിദ്ധി", "വ്യതീപാതം", "വരീയാൻ", "പരിഘം", "ശിവം",
        "സിദ്ധം", "സാധ്യം", "ശുഭം", "ശുക്ലം", "ബ്രഹ്മം",
        "ഇന്ദ്രം", "വൈധൃതി"
    )

    private val yogasGujarati = listOf(
        "વિષ્કંભ", "પ્રીતિ", "આયુષ્માન", "સૌભાગ્ય", "શોભન",
        "અતિગંડ", "સુકર્મા", "ધૃતિ", "શૂલ", "ગંડ",
        "વૃદ્ધિ", "ધ્રુવ", "વ્યાઘાત", "હર્ષણ", "વજ્ર",
        "સિદ્ધિ", "વ્યતીપાત", "વરીયાન", "પરિઘ", "શિવ",
        "સિદ્ધ", "સાધ્ય", "શુભ", "શુક્લ", "બ્રહ્મ",
        "ઇન્દ્ર", "વૈધૃતિ"
    )

    private val yogasPunjabi = listOf(
        "ਵਿਸ਼ਕੰਭ", "ਪ੍ਰੀਤੀ", "ਆਯੁਸ਼ਮਾਨ", "ਸੌਭਾਗਯ", "ਸ਼ੋਭਨ",
        "ਅਤਿਗੰਡ", "ਸੁਕਰਮਾ", "ਧ੍ਰਿਤੀ", "ਸ਼ੂਲ", "ਗੰਡ",
        "ਵ੍ਰਿੱਧੀ", "ਧਰੁਵ", "ਵਿਆਘਾਤ", "ਹਰਸ਼ਣ", "ਵਜਰ",
        "ਸਿੱਧੀ", "ਵਿਅਤੀਪਾਤ", "ਵਰੀਯਾਨ", "ਪਰਿਘ", "ਸ਼ਿਵ",
        "ਸਿੱਧ", "ਸਾਧਯ", "ਸ਼ੁਭ", "ਸ਼ੁਕਲ", "ਬ੍ਰਹਮ",
        "ਇੰਦਰ", "ਵੈਧ੍ਰਿਤੀ"
    )

    private val yogasUrdu = listOf(
        "وشکمبھ", "پریتی", "آیوشمان", "سوبھاگیہ", "شوبھن",
        "اتی گنڈ", "سکرما", "دھرتی", "شول", "گنڈ",
        "وردھی", "دھرو", "ویاگھات", "ہرشن", "وجر",
        "سدھی", "ویتپات", "وریان", "پریگھ", "شیو",
        "سدھ", "سادھیہ", "شبھ", "شکل", "برہم",
        "اندر", "ویدھرتی"
    )

    private val yogasAssamese = listOf(
        "বিষ্কম্ভ", "প্ৰীতি", "আয়ুষ্মান", "সৌভাগ্য", "শোভন",
        "অতিগণ্ড", "সুকৰ্মা", "ধৃতি", "শূল", "গণ্ড",
        "বৃদ্ধি", "ধ্ৰুৱ", "ব্যাঘাত", "হৰ্ষণ", "বজ্ৰ",
        "সিদ্ধি", "ব্যতীপাত", "বৰীয়ান", "পৰিঘ", "শিৱ",
        "সিদ্ধ", "সাধ্য", "শুভ", "শুক্ল", "ব্ৰহ্ম",
        "ইন্দ্ৰ", "বৈধৃতি"
    )

    private val yogasSantali = listOf(
        "ᱵᱤᱥᱠᱚᱢᱵᱷᱚ", "ᱯᱨᱤᱛᱤ", "ᱟᱭᱩᱥᱢᱟᱱ", "ᱥᱚᱣᱵᱷᱟᱜᱭᱚ", "ᱥᱚᱵᱷᱚᱱ",
        "ᱚᱛᱤᱜᱚᱸᱰ", "ᱥᱩᱠᱚᱨᱢᱟ", "ᱫᱷᱨᱤᱛᱤ", "ᱥᱩᱞ", "ᱜᱚᱸᱰ",
        "ᱵᱨᱤᱫᱷᱤ", "ᱫᱷᱨᱩᱵᱚ", "ᱵᱭᱟᱜᱷᱟᱛ", "ᱦᱚᱨᱥᱚᱱ", "ᱵᱚᱡᱨᱚ",
        "ᱥᱤᱫᱷᱤ", "ᱵᱭᱚᱛᱤᱯᱟᱛ", "ᱵᱚᱨᱤᱭᱟᱱ", "ᱯᱚᱨᱤᱜᱷᱚ", "ᱥᱤᱵᱚ",
        "ᱥᱤᱫᱷᱚ", "ᱥᱟᱫᱷᱭᱚ", "ᱥᱩᱵᱷᱚ", "ᱥᱩᱠᱞᱚ", "ᱵᱨᱚᱦᱢᱚ",
        "ᱤᱱᱫᱨᱚ", "ᱵᱚᱭᱫᱷᱨᱤᱛᱤ"
    )

    private val yogasManipuri = listOf(
        "ꯕꯤꯁ꯭ꯀꯝꯚ", "ꯄ꯭ꯔꯤꯇꯤ", "ꯑꯥꯌꯨꯁ꯭ꯃꯥꯟ", "ꯁꯧꯚꯥꯒ꯭ꯌ", "ꯁꯣꯚꯟ",
        "ꯑꯇꯤꯒꯟꯗ", "ꯁꯨꯀꯔꯃꯥ", "ꯙ꯭ꯔꯤꯇꯤ", "ꯁꯨꯂ", "ꯒꯟꯗ",
        "ꯕ꯭ꯔꯤꯗꯙꯤ", "ꯙ꯭ꯔꯨꯕ", "ꯕ꯭ꯌꯥꯘꯥꯠ", "ꯍꯔꯁꯟ", "ꯕꯖ꯭ꯔ",
        "ꯁꯤꯗꯙꯤ", "ꯕ꯭ꯌꯇꯤꯄꯥꯠ", "ꯕꯔꯤꯌꯥꯟ", "ꯄꯔꯤꯘ", "ꯁꯤꯕ",
        "ꯁꯤꯗꯙ", "ꯁꯥꯙ꯭ꯌ", "ꯁꯨꯚ", "ꯁꯨꯛꯂ", "ꯕ꯭ꯔꯍ꯭ꯃ",
        "ꯏꯟꯗ꯭ꯔ", "ꯕꯩꯙ꯭ꯔꯤꯇꯤ"
    )

    private val movableKaranasEn = listOf("Bava", "Balava", "Kaulava", "Taitila", "Garaja", "Vanija", "Vishti (Bhadra)")
    private val movableKaranasDevanagari = listOf("बव", "बालव", "कौलव", "तैतिल", "गर", "वणिज", "विष्टि (भद्रा)")
    private val movableKaranasOdia = listOf("ବବ", "ବାଳବ", "କୌଳବ", "ତୈତିଳ", "ଗର", "ବଣିଜ", "ବିଷ୍ଟି (ଭଦ୍ରା)")
    private val movableKaranasBengali = listOf("বব", "বালব", "কৌলব", "তৈতিল", "গর", "বণিজ", "বিষ্টি (ভদ্রা)")
    private val movableKaranasTelugu = listOf("బవ", "బాలవ", "కౌలవ", "తైతుల", "గరజి", "వణిజ", "విష్టి (భద్ర)")
    private val movableKaranasTamil = listOf("பவம்", "பாலவம்", "கௌலவம்", "தைதுலம்", "கரசை", "வணிசை", "பத்திரை (விஷ்டி)")
    private val movableKaranasKannada = listOf("ಬವ", "ಬಾಲವ", "ಕೌಲವ", "ತೈತಿಲ", "ಗರಜ", "ವಣಿಜ", "ವಿಷ್ಟಿ (ಭದ್ರ)")
    private val movableKaranasMalayalam = listOf("ബവം", "ബാലവം", "കൗലവം", "തൈതുലം", "ഗരജം", "വണിജം", "വിഷ്ടി (ഭദ്ര)")
    private val movableKaranasGujarati = listOf("બવ", "બાલવ", "કૌલવ", "તૈતિલ", "ગરજ", "વણિજ", "વિષ્ટિ (ભદ્રા)")
    private val movableKaranasPunjabi = listOf("ਬਵ", "ਬਾਲਵ", "ਕੌਲਵ", "ਤੈਤਿਲ", "ਗਰ", "ਵਣਿਜ", "ਵਿਸ਼ਟੀ (ਭਦਰਾ)")
    private val movableKaranasUrdu = listOf("بو", "بالو", "کولو", "تیتل", "گرج", "ونج", "وشتی (بھدرا)")
    private val movableKaranasAssamese = listOf("বৱ", "বালৱ", "কৌলৱ", "তৈতিল", "গৰ", "বণিজ", "বিষ্টি (ভদ্ৰা)")
    private val movableKaranasSantali = listOf("ᱵᱚᱵᱚ", "ᱵᱟᱞᱚᱵᱚ", "ᱠᱚᱣᱞᱚᱵᱚ", "ᱛᱚᱭᱛᱤᱞᱚ", "ᱜᱚᱨᱚᱡᱚ", "ᱵᱚᱱᱤᱡᱚ", "ᱵᱤᱥᱴᱤ (ᱵᱷᱚᱫᱨᱟ)")
    private val movableKaranasManipuri = listOf("ꯕꯕ", "ꯕꯥꯂꯕ", "ꯀꯧꯂꯕ", "ꯇꯩꯇꯤꯂ", "ꯒꯔꯖ", "ꯕꯅꯤꯖ", "ꯕꯤꯁ꯭ꯇꯤ (ꯚꯗ꯭ꯔꯥ)")

    private val rashisEn = listOf(
        "Mesha", "Vrishabha", "Mithuna", "Karka", "Simha", "Kanya",
        "Tula", "Vrishchika", "Dhanu", "Makara", "Kumbha", "Meena"
    )
    private val rashisDevanagari = listOf(
        "मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या",
        "तुला", "वृश्चिक", "धनु", "मकर", "कुंभ", "मीन"
    )
    private val rashisBengali = listOf(
        "মেষ", "বৃষ", "মিথুন", "কর্কট", "সিংহ", "কন্যা",
        "তুলা", "বৃশ্চিক", "ধনু", "মকর", "কুম্ভ", "মীন"
    )
    private val rashisAssamese = listOf(
        "মেষ", "বৃষ", "মিথুন", "কৰ্কট", "সিংহ", "কন্যা",
        "তুলা", "বৃশ্চিক", "ধনু", "মকৰ", "কুম্ভ", "মীন"
    )
    private val rashisTelugu = listOf(
        "మేషం", "వృషభం", "మిథునం", "కర్కాటకం", "సింహం", "కన్య",
        "తుల", "వృశ్చికం", "ధనుస్సు", "మకరం", "కుంభం", "మీనం"
    )
    private val rashisTamil = listOf(
        "மேஷம்", "ரிஷபம்", "மிதுனம்", "கடகம்", "சிம்மம்", "கன்னி",
        "துலாம்", "விருச்சிகம்", "தனுசு", "மகரம்", "கும்பம்", "மீனம்"
    )
    private val rashisUrdu = listOf(
        "میش", "ورشبھ", "متھن", "کرک", "سنگھ", "کنیا",
        "تلا", "ورشچک", "دھنو", "مکر", "کمبھ", "مین"
    )
    private val rashisGujarati = listOf(
        "મેષ", "વૃષભ", "મિથુન", "કર્ક", "સિંહ", "કન્યા",
        "તુલા", "વૃશ્ચિક", "ધનુ", "મકર", "કુંભ", "મીન"
    )
    private val rashisKannada = listOf(
        "ಮೇಷ", "ವೃಷಭ", "ಮಿಥುನ", "ಕರ್ಕಾಟಕ", "ಸಿಂಹ", "ಕನ್ಯಾ",
        "ತುಲಾ", "ವೃಶ್ಚಿಕ", "ಧನು", "ಮಕರ", "ಕುಂಭ", "ಮೀನ"
    )
    private val rashisOdia = listOf(
        "ମେଷ", "ବୃଷ", "ମିଥୁନ", "କର୍କଟ", "ସିଂହ", "କନ୍ୟା",
        "ତୁଳା", "ବିଛା", "ଧନୁ", "ମକର", "କୁମ୍ଭ", "ମୀନ"
    )
    private val rashisMalayalam = listOf(
        "മേടം", "ഇടവം", "മിഥുനം", "കർക്കടകം", "ചിങ്ങം", "കന്നി",
        "തുലാം", "വൃശ്ചികം", "ധനു", "മകരം", "കുംഭം", "മീനം"
    )
    private val rashisPunjabi = listOf(
        "ਮੇਖ", "ਬ੍ਰਿਖ", "ਮਿਥੁਨ", "ਕਰਕ", "ਸਿੰਘ", "ਕੰਨਿਆ",
        "ਤੁਲਾ", "ਬ੍ਰਿਸ਼ਚਕ", "ਧਨੁ", "ਮਕਰ", "ਕੁੰਭ", "ਮੀਨ"
    )
    private val rashisSantali = listOf(
        "ᱢᱮᱥ", "ᱵᱨᱤᱥᱚᱵᱷ", "ᱢᱤᱛᱷᱩᱱ", "ᱠᱚᱨᱠᱚᱴ", "ᱥᱤᱝᱦᱚ", "ᱠᱚᱱᱭᱟ",
        "ᱛᱩᱞᱟ", "ᱵᱨᱤᱥᱪᱤᱠ", "ᱫᱷᱚᱱᱩ", "ᱢᱚᱠᱚᱨ", "ᱠᱩᱢᱵᱷᱚ", "ᱢᱤᱱ"
    )
    private val rashisManipuri = listOf(
        "ꯃꯦꯁ", "ꯕ꯭ꯔꯤꯁꯚ", "ꯃꯤꯊꯨꯟ", "ꯀꯔꯀ", "ꯁꯤꯡꯍ", "ꯀꯟꯌꯥ",
        "ꯇꯨꯂꯥ", "ꯕ꯭ꯔꯤꯁꯆꯤꯛ", "ꯙꯅꯨ", "ꯃꯀꯔ", "ꯀꯨꯝꯚ", "ꯃꯤꯟ"
    )

    private fun isDevanagari(code: String): Boolean =
        code in setOf("hi", "mr", "sa", "ne", "mai", "kok", "doi", "brx")

    fun tithiName(code: String, index: Int): String = when {
        isDevanagari(code) -> tithisDevanagari[index]
        code == "or" -> tithisOdia[index]
        code == "bn" -> tithisBengali[index]
        code == "as" -> tithisAssamese[index]
        code == "te" -> tithisTelugu[index]
        code == "ta" -> tithisTamil[index]
        code == "kn" -> tithisKannada[index]
        code == "ml" -> tithisMalayalam[index]
        code == "gu" -> tithisGujarati[index]
        code == "pa" -> tithisPunjabi[index]
        code in setOf("ur", "ks", "sd") -> tithisUrdu[index]
        code == "sat" -> tithisSantali[index]
        code == "mni" -> tithisManipuri[index]
        else -> tithisEn[index]
    }

    fun pakshaName(code: String, isShukla: Boolean): String = when {
        isDevanagari(code) -> if (isShukla) "शुक्ल पक्ष" else "कृष्ण पक्ष"
        code == "or" -> if (isShukla) "ଶୁକ୍ଳ ପକ୍ଷ" else "କୃଷ୍ଣ ପକ୍ଷ"
        code == "bn" -> if (isShukla) "শুক্লপক্ষ" else "কৃষ্ণপক্ষ"
        code == "as" -> if (isShukla) "শুক্ল পক্ষ" else "কৃষ্ণ পক্ষ"
        code == "te" -> if (isShukla) "శుక్ల పక్షం" else "కృష్ణ పక్షం"
        code == "ta" -> if (isShukla) "சுக்ல பக்ஷம் (வளர்பிறை)" else "கிருஷ்ண பக்ஷம் (தேய்பிறை)"
        code == "kn" -> if (isShukla) "ಶುಕ್ಲ ಪಕ್ಷ" else "ಕೃಷ್ಣ ಪಕ್ಷ"
        code == "ml" -> if (isShukla) "ശുക്ലപക്ഷം" else "കൃഷ്ണപക്ഷം"
        code == "gu" -> if (isShukla) "શુક્લ પક્ષ (સુદ)" else "કૃષ્ણ પક્ષ (વદ)"
        code == "pa" -> if (isShukla) "ਸ਼ੁਕਲ ਪੱਖ" else "ਕ੍ਰਿਸ਼ਨ ਪੱਖ"
        code in setOf("ur", "ks", "sd") -> if (isShukla) "شکل پکش" else "کرشن پکش"
        code == "sat" -> if (isShukla) "ᱥᱩᱠᱞᱚ ᱯᱚᱠᱷᱭᱚ" else "ᱠᱨᱤᱥᱱᱚ ᱯᱚᱠᱷᱭᱚ"
        code == "mni" -> if (isShukla) "ꯁꯨꯛꯂ ꯄꯛꯁ" else "ꯀ꯭ꯔꯤꯁ꯭ꯅ ꯄꯛꯁ"
        else -> if (isShukla) "Shukla Paksha" else "Krishna Paksha"
    }

    fun nakshatraName(code: String, index: Int): String = when {
        isDevanagari(code) -> nakshatrasDevanagari[index]
        code == "or" -> nakshatrasOdia[index]
        code == "bn" -> nakshatrasBengali[index]
        code == "as" -> nakshatrasAssamese[index]
        code == "te" -> nakshatrasTelugu[index]
        code == "ta" -> nakshatrasTamil[index]
        code == "kn" -> nakshatrasKannada[index]
        code == "ml" -> nakshatrasMalayalam[index]
        code == "gu" -> nakshatrasGujarati[index]
        code == "pa" -> nakshatrasPunjabi[index]
        code in setOf("ur", "ks", "sd") -> nakshatrasUrdu[index]
        code == "sat" -> nakshatrasSantali[index]
        code == "mni" -> nakshatrasManipuri[index]
        else -> nakshatrasEn[index]
    }

    fun yogaName(code: String, index: Int): String = when {
        isDevanagari(code) -> yogasDevanagari[index]
        code == "or" -> yogasOdia[index]
        code == "bn" -> yogasBengali[index]
        code == "as" -> yogasAssamese[index]
        code == "te" -> yogasTelugu[index]
        code == "ta" -> yogasTamil[index]
        code == "kn" -> yogasKannada[index]
        code == "ml" -> yogasMalayalam[index]
        code == "gu" -> yogasGujarati[index]
        code == "pa" -> yogasPunjabi[index]
        code in setOf("ur", "ks", "sd") -> yogasUrdu[index]
        code == "sat" -> yogasSantali[index]
        code == "mni" -> yogasManipuri[index]
        else -> yogasEn[index]
    }

    fun rashiName(code: String, index: Int): String {
        val safeIdx = index.coerceIn(0, 11)
        return when {
            isDevanagari(code) -> rashisDevanagari[safeIdx]
            code == "or" -> rashisOdia[safeIdx]
            code == "bn" -> rashisBengali[safeIdx]
            code == "as" -> rashisAssamese[safeIdx]
            code == "te" -> rashisTelugu[safeIdx]
            code == "ta" -> rashisTamil[safeIdx]
            code == "kn" -> rashisKannada[safeIdx]
            code == "ml" -> rashisMalayalam[safeIdx]
            code == "gu" -> rashisGujarati[safeIdx]
            code == "pa" -> rashisPunjabi[safeIdx]
            code in setOf("ur", "ks", "sd") -> rashisUrdu[safeIdx]
            code == "sat" -> rashisSantali[safeIdx]
            code == "mni" -> rashisManipuri[safeIdx]
            else -> rashisEn[safeIdx]
        }
    }

    fun karanaName(code: String, halfTithiIndex: Int): String {
        val fixedKey = when (halfTithiIndex) {
            0 -> 0
            57 -> 1
            58 -> 2
            59 -> 3
            else -> -1
        }
        if (fixedKey >= 0) {
            val en = listOf("Kimstughna", "Shakuni", "Chatushpada", "Naga")
            val dev = listOf("किंस्तुघ्न", "शकुनि", "चतुष्पद", "नाग")
            val oria = listOf("କିଂସ୍ତୁଘ୍ନ", "ଶକୁନି", "ଚତୁଷ୍ପଦ", "ନାଗ")
            val bn = listOf("কিংস্তুঘ্ন", "শকুনি", "চতুষ্পদ", "নাগ")
            val asList = listOf("কিংস্তুঘ্ন", "শকুনি", "চতুষ্পদ", "নাগ")
            val te = listOf("కింస్తుఘ్న", "శకుని", "చతుష్పాద", "నాగ")
            val ta = listOf("கிம்ஸ்துக்னம்", "சகுனி", "சதுஷ்பாதம்", "நாகவம்")
            val kn = listOf("ಕಿಂಸ್ತುಘ್ನ", "ಶಕುನಿ", "ಚತುಷ್ಪಾದ", "ನಾಗ")
            val ml = listOf("കിംസ്തുഘ്നം", "ശകുനി", "ചതുഷ്പാദം", "നാഗം")
            val gu = listOf("કિંસ્તુઘ્ન", "શકુનિ", "ચતુષ્પદ", "નાગ")
            val pa = listOf("ਕਿੰਸਤੁਘਨ", "ਸ਼ਕੁਨੀ", "ਚਤੁਸ਼ਪਦ", "ਨਾਗ")
            val ur = listOf("کنستگھن", "شکنی", "چتشپد", "ناگ")
            val sat = listOf("ᱠᱤᱸᱥᱛᱩᱜᱷᱱᱚ", "ᱥᱚᱠᱩᱱᱤ", "ᱪᱚᱛᱩᱥᱯᱚᱫ", "ᱱᱟᱜᱽ")
            val mni = listOf("ꯀꯤꯡꯁ꯭ꯇꯨꯘ꯭ꯅ", "ꯁꯀꯨꯅꯤ", "ꯆꯇꯨꯁ꯭ꯄꯗ", "ꯅꯥꯒ")
            return when {
                isDevanagari(code) -> dev[fixedKey]
                code == "or" -> oria[fixedKey]
                code == "bn" -> bn[fixedKey]
                code == "as" -> asList[fixedKey]
                code == "te" -> te[fixedKey]
                code == "ta" -> ta[fixedKey]
                code == "kn" -> kn[fixedKey]
                code == "ml" -> ml[fixedKey]
                code == "gu" -> gu[fixedKey]
                code == "pa" -> pa[fixedKey]
                code in setOf("ur", "ks", "sd") -> ur[fixedKey]
                code == "sat" -> sat[fixedKey]
                code == "mni" -> mni[fixedKey]
                else -> en[fixedKey]
            }
        }
        val idx = (halfTithiIndex - 1) % 7
        return when {
            isDevanagari(code) -> movableKaranasDevanagari[idx]
            code == "or" -> movableKaranasOdia[idx]
            code == "bn" -> movableKaranasBengali[idx]
            code == "as" -> movableKaranasAssamese[idx]
            code == "te" -> movableKaranasTelugu[idx]
            code == "ta" -> movableKaranasTamil[idx]
            code == "kn" -> movableKaranasKannada[idx]
            code == "ml" -> movableKaranasMalayalam[idx]
            code == "gu" -> movableKaranasGujarati[idx]
            code == "pa" -> movableKaranasPunjabi[idx]
            code in setOf("ur", "ks", "sd") -> movableKaranasUrdu[idx]
            code == "sat" -> movableKaranasSantali[idx]
            code == "mni" -> movableKaranasManipuri[idx]
            else -> movableKaranasEn[idx]
        }
    }
}
