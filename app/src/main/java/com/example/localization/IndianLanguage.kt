package com.example.localization

/**
 * Comprehensive descriptor for every supported Indian language (all 22 Constitutional Scheduled
 * Languages plus English), including native script names, RTL metadata, native numeral maps,
 * localized Gregorian month/weekday names, and traditional lunar Masa names.
 */
data class IndianLanguage(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val scriptName: String,
    val regionLabel: String,
    val isRtl: Boolean = false,
    val isCoreFeatured: Boolean = true,
    val digits: List<String> = listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9"),
    val months: List<String>,
    val weekdaysShort: List<String>, // Sun..Sat
    val weekdaysFull: List<String>,  // Sun..Sat
    val hinduMonths: List<String> = DEFAULT_HINDU_MONTHS
) {
    fun formatNumber(value: Int, useNativeDigits: Boolean): String =
        formatDigitsInText(value.toString(), useNativeDigits)

    fun formatDigitsInText(text: String, useNativeDigits: Boolean): String {
        if (!useNativeDigits || digits == LATIN_DIGITS) return text
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(digits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    companion object {
        val LATIN_DIGITS = listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9")
        val DEVANAGARI_DIGITS = listOf("०", "१", "२", "३", "४", "५", "६", "७", "८", "९")
        val BENGALI_DIGITS = listOf("০", "১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯")
        val TELUGU_DIGITS = listOf("౦", "౧", "౨", "౩", "౪", "౫", "౬", "౭", "౮", "౯")
        val TAMIL_DIGITS = listOf("௦", "௧", "௨", "௩", "௪", "௫", "௬", "௭", "௮", "௯")
        val URDU_DIGITS = listOf("۰", "۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹")
        val GUJARATI_DIGITS = listOf("૦", "૧", "૨", "૩", "૪", "૫", "૬", "૭", "૮", "૯")
        val KANNADA_DIGITS = listOf("೦", "೧", "೨", "೩", "೪", "೫", "೬", "೭", "೮", "೯")
        val ODIA_DIGITS = listOf("୦", "୧", "୨", "୩", "୪", "୫", "୬", "୭", "୮", "୯")
        val MALAYALAM_DIGITS = listOf("൦", "൧", "൨", "൩", "൪", "൫", "൬", "൭", "൮", "൯")
        val GURMUKHI_DIGITS = listOf("੦", "੧", "੨", "੩", "੪", "੫", "੬", "੭", "੮", "੯")
        val OL_CHIKI_DIGITS = listOf("᱐", "᱑", "᱒", "᱓", "᱔", "᱕", "᱖", "᱗", "᱘", "᱙")
        val MEITEI_DIGITS = listOf("꯰", "꯱", "꯲", "꯳", "꯴", "꯵", "꯶", "꯷", "꯸", "꯹")

        val DEFAULT_HINDU_MONTHS = listOf(
            "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha",
            "Shravana", "Bhadrapada", "Ashwin", "Kartik",
            "Margashirsha", "Pausha", "Magha", "Phalguna"
        )
    }
}

object IndianLanguageRegistry {
    val allLanguages: List<IndianLanguage> = listOf(
        // 13 Primary Featured Indian Languages + English
        IndianLanguage(
            code = "en",
            englishName = "English",
            nativeName = "English",
            scriptName = "Latin",
            regionLabel = "Pan-India",
            digits = IndianLanguage.LATIN_DIGITS,
            months = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
            weekdaysShort = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
            weekdaysFull = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        ),
        IndianLanguage(
            code = "hi",
            englishName = "Hindi",
            nativeName = "हिन्दी",
            scriptName = "Devanagari",
            regionLabel = "North & Central India",
            digits = IndianLanguage.DEVANAGARI_DIGITS,
            months = listOf("जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"),
            weekdaysShort = listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि"),
            weekdaysFull = listOf("रविवार", "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"),
            hinduMonths = listOf("चैत्र", "वैशाख", "ज्येष्ठ", "आषाढ़", "श्रावण", "भाद्रपद", "आश्विन", "कार्तिक", "मार्गशीर्ष", "पौष", "माघ", "फाल्गुन")
        ),
        IndianLanguage(
            code = "bn",
            englishName = "Bengali",
            nativeName = "বাংলা",
            scriptName = "Bengali-Assamese",
            regionLabel = "West Bengal & Tripura",
            digits = IndianLanguage.BENGALI_DIGITS,
            months = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"),
            weekdaysShort = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি"),
            weekdaysFull = listOf("রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"),
            hinduMonths = listOf("বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন", "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র")
        ),
        IndianLanguage(
            code = "te",
            englishName = "Telugu",
            nativeName = "తెలుగు",
            scriptName = "Telugu",
            regionLabel = "Andhra Pradesh & Telangana",
            digits = IndianLanguage.TELUGU_DIGITS,
            months = listOf("జనవరి", "ఫిబ్రవరి", "మార్చి", "ఏప్రిల్", "మే", "జూన్", "జూలై", "ఆగస్టు", "సెప్టెంబర్", "అక్టోబర్", "నవంబర్", "డిసెంబర్"),
            weekdaysShort = listOf("ఆది", "సోమ", "మంగళ", "బుధ", "గురు", "శుక్ర", "శని"),
            weekdaysFull = listOf("ఆదివారం", "సోమవారం", "మంగళవారం", "బుధవారం", "గురువారం", "శుక్రవారం", "శనివారం"),
            hinduMonths = listOf("చైత్రం", "వైశాఖం", "జ్యేష్ఠం", "ఆషాఢం", "శ్రావణం", "భాద్రపదం", "ఆశ్వయుజం", "కార్తీకం", "మార్గశిరం", "పుష్యం", "మాఘం", "ఫాల్గుణం")
        ),
        IndianLanguage(
            code = "mr",
            englishName = "Marathi",
            nativeName = "मराठी",
            scriptName = "Devanagari",
            regionLabel = "Maharashtra & Goa",
            digits = IndianLanguage.DEVANAGARI_DIGITS,
            months = listOf("जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून", "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"),
            weekdaysShort = listOf("रवि", "सोम", "मंगळ", "बुध", "गुरु", "शुक्र", "शनि"),
            weekdaysFull = listOf("रविवार", "सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"),
            hinduMonths = listOf("चैत्र", "वैशाख", "ज्येष्ठ", "आषाढ", "श्रावण", "भाद्रपद", "आश्विन", "कार्तिक", "मार्गशीर्ष", "पौष", "माघ", "फाल्गुन")
        ),
        IndianLanguage(
            code = "ta",
            englishName = "Tamil",
            nativeName = "தமிழ்",
            scriptName = "Tamil",
            regionLabel = "Tamil Nadu & Puducherry",
            digits = IndianLanguage.TAMIL_DIGITS,
            months = listOf("ஜனவரி", "பிப்ரவரி", "மார்ச்", "ஏப்ரல்", "மே", "ஜூன்", "ஜூலை", "ஆகஸ்ட்", "செப்டம்பர்", "அக்டோபர்", "நவம்பர்", "டிசம்பர்"),
            weekdaysShort = listOf("ஞாயி", "திங்", "செவ்", "புத", "வியா", "வெள்", "சனி"),
            weekdaysFull = listOf("ஞாயிற்றுக்கிழமை", "திங்கட்கிழமை", "செவ்வாய்க்கிழமை", "புதன்கிழமை", "வியாழக்கிழமை", "வெள்ளிக்கிழமை", "சனிக்கிழமை"),
            hinduMonths = listOf("சித்திரை", "வைகாசி", "ஆனி", "ஆடி", "ஆவணி", "புரட்டாசி", "ஐப்பசி", "கார்த்திகை", "மார்கழி", "தை", "மாசி", "பங்குனி")
        ),
        IndianLanguage(
            code = "ur",
            englishName = "Urdu",
            nativeName = "اردو",
            scriptName = "Perso-Arabic (RTL)",
            regionLabel = "J&K, UP, Telangana & Bihar",
            isRtl = true,
            digits = IndianLanguage.URDU_DIGITS,
            months = listOf("جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون", "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"),
            weekdaysShort = listOf("اتوار", "پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ"),
            weekdaysFull = listOf("اتوار", "پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ"),
            hinduMonths = listOf("چیتر", "بیساکھ", "جیٹھ", "اساڑھ", "ساون", "بھادوں", "اسوج", "کاتک", "اگہن", "پوس", "ماگھ", "پھاگن")
        ),
        IndianLanguage(
            code = "gu",
            englishName = "Gujarati",
            nativeName = "ગુજરાતી",
            scriptName = "Gujarati",
            regionLabel = "Gujarat & Daman-Diu",
            digits = IndianLanguage.GUJARATI_DIGITS,
            months = listOf("જાન્યુઆરી", "ફેબ્રુઆરી", "માર્ચ", "એપ્રિલ", "મે", "જૂન", "જુલાઈ", "ઑગસ્ટ", "સપ્ટેમ્બર", "ઑક્ટોબર", "નવેમ્બર", "ડિસેમ્બર"),
            weekdaysShort = listOf("રવિ", "સોમ", "મંગળ", "બુધ", "ગુરુ", "શુક્ર", "શનિ"),
            weekdaysFull = listOf("રવિવાર", "સોમવાર", "મંગળવાર", "બુધવાર", "ગુરુવાર", "શુક્રવાર", "શનિવાર"),
            hinduMonths = listOf("ચૈત્ર", "વૈશાખ", "જેઠ", "અષાઢ", "શ્રાવણ", "ભાદરવો", "આસો", "કારતક", "માગશર", "પોષ", "મહા", "ફાગણ")
        ),
        IndianLanguage(
            code = "kn",
            englishName = "Kannada",
            nativeName = "ಕನ್ನಡ",
            scriptName = "Kannada",
            regionLabel = "Karnataka",
            digits = IndianLanguage.KANNADA_DIGITS,
            months = listOf("ಜನವರಿ", "ಫೆಬ್ರವರಿ", "ಮಾರ್ಚ್", "ಏಪ್ರಿಲ್", "ಮೇ", "ಜೂನ್", "ಜುಲೈ", "ಆಗಸ್ಟ್", "ಸೆಪ್ಟೆಂಬರ್", "ಅಕ್ಟೋಬರ್", "ನವೆಂಬರ್", "ಡಿಸೆಂಬರ್"),
            weekdaysShort = listOf("ಭಾನು", "ಸೋಮ", "ಮಂಗಳ", "ಬುಧ", "ಗುರು", "ಶುಕ್ರ", "ಶನಿ"),
            weekdaysFull = listOf("ಭಾನುವಾರ", "ಸೋಮವಾರ", "ಮಂಗಳವಾರ", "ಬುಧವಾರ", "ಗುರುವಾರ", "ಶುಕ್ರವಾರ", "ಶನಿವಾರ"),
            hinduMonths = listOf("ಚೈತ್ರ", "ವೈಶಾಖ", "ಜ್ಯೇಷ್ಠ", "ಆಷಾಢ", "ಶ್ರಾವಣ", "ಭಾದ್ರಪದ", "ಆಶ್ವಯುಜ", "ಕಾರ್ತಿಕ", "ಮಾರ್ಗಶಿರ", "ಪುಷ್ಯ", "ಮಾಘ", "ಫಾಲ್ಗುಣ")
        ),
        IndianLanguage(
            code = "or",
            englishName = "Odia",
            nativeName = "ଓଡ଼ିଆ",
            scriptName = "Odia",
            regionLabel = "Odisha",
            digits = IndianLanguage.ODIA_DIGITS,
            months = listOf("ଜାନୁଆରୀ", "ଫେବୃଆରୀ", "ମାର୍ଚ୍ଚ", "ଅପ୍ରେଲ", "ମଇ", "ଜୁନ", "ଜୁଲାଇ", "ଅଗଷ୍ଟ", "ସେପ୍ଟେମ୍ବର", "ଅକ୍ଟୋବର", "ନଭେମ୍ବର", "ଡିସେମ୍ବର"),
            weekdaysShort = listOf("ରବି", "ସୋମ", "ମଙ୍ଗଳ", "ବୁଧ", "ଗୁରୁ", "ଶୁକ୍ର", "ଶନି"),
            weekdaysFull = listOf("ରବିବାର", "ସୋମବାର", "ମଙ୍ଗଳବାର", "ବୁଧବାର", "ଗୁରୁବାର", "ଶୁକ୍ରବାର", "ଶନିବାର"),
            hinduMonths = listOf("ଚୈତ୍ର", "ବୈଶାଖ", "ଜ୍ୟେଷ୍ଠ", "ଆଷାଢ଼", "ଶ୍ରାବଣ", "ଭାଦ୍ରବ", "ଆଶ୍ୱିନ", "କାର୍ତ୍ତିକ", "ମାର୍ଗଶିର", "ପୌଷ", "ମାଘ", "ଫାଲ୍ଗୁନ")
        ),
        IndianLanguage(
            code = "ml",
            englishName = "Malayalam",
            nativeName = "മലയാളം",
            scriptName = "Malayalam",
            regionLabel = "Kerala & Lakshadweep",
            digits = IndianLanguage.MALAYALAM_DIGITS,
            months = listOf("ജനുവരി", "ഫെബ്രുവരി", "മാർച്ച്", "ഏപ്രിൽ", "മേയ്", "ജൂൺ", "ജൂലൈ", "ഓഗസ്റ്റ്", "സെപ്റ്റംബർ", "ഒക്ടോബർ", "നവംബർ", "ഡിസംബർ"),
            weekdaysShort = listOf("ഞായ", "തിങ്ക", "ചൊവ്വ", "ബുധ", "വ്യാഴ", "വെള്ളി", "ശനി"),
            weekdaysFull = listOf("ഞായറാഴ്ച", "തിങ്കളാഴ്ച", "ചൊവ്വാഴ്ച", "ബുധനാഴ്ച", "വ്യാഴാഴ്ച", "വെള്ളിയാഴ്ച", "ശനിയാഴ്ച"),
            hinduMonths = listOf("മേടം", "ഇടവം", "മിഥുനം", "കർക്കടകം", "ചിങ്ങം", "കന്നി", "തുലാം", "വൃശ്ചികം", "ധനു", "മകരം", "കുംഭം", "മീനം")
        ),
        IndianLanguage(
            code = "pa",
            englishName = "Punjabi",
            nativeName = "ਪੰਜਾਬੀ",
            scriptName = "Gurmukhi",
            regionLabel = "Punjab & Chandigarh",
            digits = IndianLanguage.GURMUKHI_DIGITS,
            months = listOf("ਜਨਵਰੀ", "ਫ਼ਰਵਰੀ", "ਮਾਰਚ", "ਅਪ੍ਰੈਲ", "ਮਈ", "ਜੂਨ", "ਜੁਲਾਈ", "ਅਗਸਤ", "ਸਤੰਬਰ", "ਅਕਤੂਬਰ", "ਨਵੰਬਰ", "ਦਸੰਬਰ"),
            weekdaysShort = listOf("ਐਤ", "ਸੋਮ", "ਮੰਗਲ", "ਬੁੱਧ", "ਵੀਰ", "ਸ਼ੁੱਕਰ", "ਸ਼ਨੀ"),
            weekdaysFull = listOf("ਐਤਵਾਰ", "ਸੋਮਵਾਰ", "ਮੰਗਲਵਾਰ", "ਬੁੱਧਵਾਰ", "ਵੀਰਵਾਰ", "ਸ਼ੁੱਕਰਵਾਰ", "ਸ਼ਨੀਵਾਰ"),
            hinduMonths = listOf("ਚੇਤ", "ਵੈਸਾਖ", "ਜੇਠ", "ਹਾੜ", "ਸਾਉਣ", "ਭਾਦੋਂ", "ਅੱਸੂ", "ਕੱਤਕ", "ਮੱਘਰ", "ਪੋਹ", "ਮਾਘ", "ਫੱਗਣ")
        ),
        IndianLanguage(
            code = "as",
            englishName = "Assamese",
            nativeName = "অসমীয়া",
            scriptName = "Assamese",
            regionLabel = "Assam & Northeast",
            digits = IndianLanguage.BENGALI_DIGITS,
            months = listOf("জানুৱাৰী", "ফেব্ৰুৱাৰী", "মাৰ্চ", "এপ্ৰিল", "মে'", "জুন", "জুলাই", "আগষ্ট", "ছেপ্টেম্বৰ", "অক্টোবৰ", "নৱেম্বৰ", "ডিচেম্বৰ"),
            weekdaysShort = listOf("দেও", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি"),
            weekdaysFull = listOf("দেওবাৰ", "সোমবাৰ", "মঙ্গলবাৰ", "বুধবাৰ", "বৃহস্পতিবাৰ", "শুক্রবাৰ", "শনিবাৰ"),
            hinduMonths = listOf("ব'হাগ", "জেঠ", "আহাৰ", "শাওণ", "ভাদ", "আহিন", "কাতি", "আঘোণ", "পুহ", "মাঘ", "ফাগুন", "চ'ত")
        ),
        IndianLanguage(
            code = "ks",
            englishName = "Kashmiri",
            nativeName = "کٲشُر",
            scriptName = "Perso-Arabic (RTL)",
            regionLabel = "Jammu & Kashmir",
            isRtl = true,
            digits = IndianLanguage.URDU_DIGITS,
            months = listOf("جنؤری", "فرؤری", "مارٕچ", "اپریل", "مئی", "جوٗن", "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"),
            weekdaysShort = listOf("آتھ", "ژٔند", "بوم", "بود", "برس", "جمعہ", "بٹہٕ"),
            weekdaysFull = listOf("آتھوار", "ژٔندٕروار", "بوموار", "بودوار", "برسوار", "جمعہ", "بٹہٕ وار"),
            hinduMonths = listOf("ژتھٕر", "وہیکھ", "زیٹھ", "ہار", "شراوُن", "بٲدٕر", "آشُد", "کارتِکھ", "مۄنجھور", "پوہ", "ماگ", "پھاگُن")
        ),
        // Remaining 9 Constitutional Scheduled Languages of India
        IndianLanguage(
            code = "mai",
            englishName = "Maithili",
            nativeName = "मैथिली",
            scriptName = "Devanagari",
            regionLabel = "Bihar & Jharkhand",
            isCoreFeatured = false,
            digits = IndianLanguage.DEVANAGARI_DIGITS,
            months = listOf("जनवरी", "फरवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"),
            weekdaysShort = listOf("रवि", "सोम", "मंगल", "बुध", "बृह", "शुक्र", "शनि"),
            weekdaysFull = listOf("रविदिन", "सोमदिन", "मंगलदिन", "बुधदिन", "बृहस्पतिदिन", "शुक्रदिन", "शनिदिन")
        ),
        IndianLanguage(
            code = "sat",
            englishName = "Santali",
            nativeName = "ᱥᱟᱱᱛᱟᱲᱤ",
            scriptName = "Ol Chiki",
            regionLabel = "Jharkhand, Odisha & WB",
            isCoreFeatured = false,
            digits = IndianLanguage.OL_CHIKI_DIGITS,
            months = listOf("ᱡᱟᱱᱩᱣᱟᱨᱤ", "ᱯᱷᱮᱵᱽᱨᱩᱣᱟᱨᱤ", "ᱢᱟᱨᱪ", "ᱟᱯᱨᱤᱞ", "ᱢᱮ", "ᱡᱩᱱ", "ᱡᱩᱞᱟᱭ", "ᱟᱜᱚᱥᱴ", "ᱥᱮᱯᱴᱮᱢᱵᱚᱨ", "ᱚᱠᱴᱚᱵᱚᱨ", "ᱱᱚᱵᱷᱮᱢᱵᱚᱨ", "ᱰᱤᱥᱮᱢᱵᱚᱨ"),
            weekdaysShort = listOf("ᱥᱤᱸᱜᱮ", "ᱚᱛᱮ", "ᱵᱟᱞᱮ", "ᱥᱟᱹᱜᱩᱱ", "ᱥᱟᱹᱨᱫᱤ", "ᱡᱟᱹᱨᱩᱢ", "ᱧᱩᱦᱩᱢ"),
            weekdaysFull = listOf("ᱥᱤᱸᱜᱮ ᱢᱟᱦᱟ", "ᱚᱛᱮ ᱢᱟᱦᱟ", "ᱵᱟᱞᱮ ᱢᱟᱦᱟ", "ᱥᱟᱹᱜᱩᱱ ᱢᱟᱦᱟ", "ᱥᱟᱹᱨᱫᱤ ᱢᱟᱦᱟ", "ᱡᱟᱹᱨᱩᱢ ᱢᱟᱦᱟ", "ᱧᱩᱦᱩᱢ ᱢᱟᱦᱟ")
        ),
        IndianLanguage(
            code = "ne",
            englishName = "Nepali",
            nativeName = "नेपाली",
            scriptName = "Devanagari",
            regionLabel = "Sikkim & Darjeeling",
            isCoreFeatured = false,
            digits = IndianLanguage.DEVANAGARI_DIGITS,
            months = listOf("जनवरी", "फेब्रुअरी", "मार्च", "अप्रिल", "मे", "जुन", "जुलाई", "अगस्ट", "सेप्टेम्बर", "अक्टोबर", "नोभेम्बर", "डिसेम्बर"),
            weekdaysShort = listOf("आइत", "सोम", "मंगल", "बुध", "बिही", "शुक्र", "शनि"),
            weekdaysFull = listOf("आइतबार", "सोमबार", "मंगलबार", "बुधबार", "बिहीबार", "शुक्रबार", "शनिबार")
        ),
        IndianLanguage(
            code = "kok",
            englishName = "Konkani",
            nativeName = "कोंकणी",
            scriptName = "Devanagari",
            regionLabel = "Goa & Coastal Karnataka",
            isCoreFeatured = false,
            digits = IndianLanguage.DEVANAGARI_DIGITS,
            months = listOf("जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून", "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"),
            weekdaysShort = listOf("आयत", "सोम", "मंगळ", "बुध", "बिरे", "शुक्र", "शेन"),
            weekdaysFull = listOf("आयतार", "सोमार", "मंगळार", "बुधवार", "बिरेस्तार", "शुक्रार", "शेनवार")
        ),
        IndianLanguage(
            code = "sd",
            englishName = "Sindhi",
            nativeName = "سنڌي",
            scriptName = "Perso-Arabic (RTL)",
            regionLabel = "Gujarat, Rajasthan & MH",
            isRtl = true,
            isCoreFeatured = false,
            digits = IndianLanguage.URDU_DIGITS,
            months = listOf("جنوري", "فيبروري", "مارچ", "اپريل", "مئي", "جون", "جولاءِ", "آگسٽ", "سيپٽمبر", "آڪٽوبر", "نومبر", "ڊسمبر"),
            weekdaysShort = listOf("آچر", "سومر", "اڱارو", "اربع", "خميس", "جمعو", "ڇنڇر"),
            weekdaysFull = listOf("آچر", "سومر", "اڱارو", "اربع", "خميس", "جمعو", "ڇنڇر")
        ),
        IndianLanguage(
            code = "doi",
            englishName = "Dogri",
            nativeName = "डोगरी",
            scriptName = "Devanagari",
            regionLabel = "Jammu & Himachal",
            isCoreFeatured = false,
            digits = IndianLanguage.DEVANAGARI_DIGITS,
            months = listOf("जनवरी", "फरवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"),
            weekdaysShort = listOf("ऐत", "सोम", "मंगल", "बुध", "वीर", "शुक्र", "शनी"),
            weekdaysFull = listOf("ऐतवार", "सोमवार", "मंगलवार", "बुधवार", "वीरवार", "शुक्रवार", "शनीवार")
        ),
        IndianLanguage(
            code = "mni",
            englishName = "Manipuri",
            nativeName = "ꯃꯩꯇꯩꯂꯣꯟ",
            scriptName = "Meitei Mayek",
            regionLabel = "Manipur",
            isCoreFeatured = false,
            digits = IndianLanguage.MEITEI_DIGITS,
            months = listOf("ꯖꯥꯅꯨꯋꯥꯔꯤ", "ꯐꯦꯕ꯭ꯔꯨꯋꯥꯔꯤ", "ꯃꯥꯔꯆ", "ꯑꯦꯄ꯭ꯔꯤꯜ", "ꯃꯦ", "ꯖꯨꯟ", "ꯖꯨꯂꯥꯏ", "ꯑꯒꯁ꯭ꯠ", "ꯁꯦꯞꯇꯦꯝꯕꯔ", "ꯑꯣꯛꯇꯣꯕꯔ", "ꯅꯣꯚꯦꯝꯕꯔ", "ꯗꯤꯁꯦꯝꯕꯔ"),
            weekdaysShort = listOf("ꯅꯣꯡ", "ꯅꯤꯡ", "ꯂꯩ", "ꯌꯨꯝ", "ꯁꯒ", "ꯏꯔ", "ꯊꯥꯡ"),
            weekdaysFull = listOf("ꯅꯣꯡꯃꯥꯏꯖꯤꯡ", "ꯅꯤꯡꯊꯧꯀꯥꯕ", "ꯂꯩꯕꯥꯛꯄꯣꯛꯄ", "ꯌꯨꯝꯁꯀꯩꯁ", "ꯁꯒꯣꯜꯁꯦꯟ", "ꯏꯔꯥꯏ", "ꯊꯥꯡꯖ")
        ),
        IndianLanguage(
            code = "brx",
            englishName = "Bodo",
            nativeName = "बड़ो",
            scriptName = "Devanagari",
            regionLabel = "Assam (Bodoland)",
            isCoreFeatured = false,
            digits = IndianLanguage.DEVANAGARI_DIGITS,
            months = listOf("जानुवारी", "फेब्रुवारी", "मार्स", "एप्रिल", "मे", "जुन", "जुलाइ", "आगस्ट", "सेप्टेम्बर", "अक्टबर", "नभेम्बर", "डिसेम्बर"),
            weekdaysShort = listOf("रबि", "सम", "मंगल", "बुद", "बिस्थि", "सुखुर", "सुनि"),
            weekdaysFull = listOf("रबिबार", "समबार", "मंगलबार", "बुदबार", "बिस्थिबार", "सुखुरबार", "सुनिबार")
        ),
        IndianLanguage(
            code = "sa",
            englishName = "Sanskrit",
            nativeName = "संस्कृतम्",
            scriptName = "Devanagari",
            regionLabel = "Classical Pan-India",
            isCoreFeatured = false,
            digits = IndianLanguage.DEVANAGARI_DIGITS,
            months = listOf("जनवरी", "फरवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितम्बर", "अक्तूबर", "नवम्बर", "दिसम्बर"),
            weekdaysShort = listOf("रवि", "सोम", "भौम", "बुध", "गुरु", "शुक्र", "शनि"),
            weekdaysFull = listOf("रविवासरः", "सोमवासरः", "मङ्गलवासरः", "बुधवासरः", "गुरुवासरः", "शुक्रवासरः", "शनिवासरः"),
            hinduMonths = listOf("चैत्रः", "वैशाखः", "ज्येष्ठः", "आषाढः", "श्रावणः", "भाद्रपदः", "आश्विनः", "कार्तिकः", "मार्गशीर्षः", "पौषः", "माघः", "फाल्गुनः")
        )
    )

    fun byCode(code: String): IndianLanguage =
        allLanguages.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: allLanguages.first()
}
