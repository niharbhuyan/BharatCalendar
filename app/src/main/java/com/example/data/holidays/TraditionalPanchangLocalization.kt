package com.example.data.holidays

/**
 * Classification of traditional Indian Panchang auspicious (Shubh) and inauspicious (Ashubh) timing windows.
 */
enum class PanchangTimingKind(val isAuspicious: Boolean) {
    BRAHMA_MUHURTA(true),
    PRATAH_SANDHYA(true),
    ABHIJIT_MUHURAT(true),
    VIJAY_MUHURAT(true),
    AMRIT_KAAL(true),
    GODHULI_MUHURAT(true),
    SAYAHNA_SANDHYA(true),
    NISHITA_MUHURAT(true),
    RAHU_KAAL(false),
    YAMAGANDA_KAAL(false),
    GULIKA_KAAL(false),
    DUR_MUHURAT(false),
    VARJYAM(false)
}

/**
 * Localized timing slot displayed inside the Traditional Indian Panchang View.
 */
data class PanchangTimingSlot(
    val kind: PanchangTimingKind,
    val title: String,
    val timeRange: String,
    val guidanceNote: String,
    val isAuspicious: Boolean = kind.isAuspicious
)

/**
 * Localized headings and micro-labels for the Traditional Indian Panchang View across all 23 supported languages.
 */
data class TraditionalPanchangLabels(
    val traditionalTitle: String,
    val patraSubtitle: String,
    val fiveLimbsTitle: String,
    val varaLabel: String,
    val ayanaLabel: String,
    val rituLabel: String,
    val moonSignLabel: String,
    val sunSignLabel: String,
    val solarNoonLabel: String,
    val dayLengthLabel: String,
    val auspiciousSectionTitle: String,
    val inauspiciousSectionTitle: String,
    val shubhBadge: String,
    val ashubhBadge: String,
    val uptoLabel: String,
    val padaLabel: String,
    val udayaSunriseLabel: String,
    val liveMomentLabel: String,
    val prevDayLabel: String,
    val nextDayLabel: String,
    val openFullViewLabel: String,
    val copyPatraLabel: String
)

/**
 * Complete multi-script regional localization for Traditional Indian Panchang timings,
 * Ayana (Uttarayana/Dakshinayana), Vedic Ritu (6 seasons), Vara ruling planets, and UI labels
 * across all 23 supported languages (English + all 22 Scheduled Languages of India).
 */
object TraditionalPanchangLocalization {

    private fun isDevanagari(code: String): Boolean =
        code in setOf("hi", "mr", "sa", "ne", "mai", "kok", "doi", "brx")

    fun ayanaName(code: String, isUttarayana: Boolean): String {
        val c = code.lowercase()
        return when {
            c == "sa" -> if (isUttarayana) "उत्तरायणम्" else "दक्षिणायनम्"
            isDevanagari(c) -> if (isUttarayana) "उत्तरायण" else "दक्षिणायन"
            c == "or" -> if (isUttarayana) "ଉତ୍ତରାୟଣ" else "ଦକ୍ଷିଣାୟନ"
            c == "bn" -> if (isUttarayana) "উত্তরায়ণ" else "দক্ষিণায়ন"
            c == "as" -> if (isUttarayana) "উত্তৰায়ণ" else "দক্ষিণায়ণ"
            c == "te" -> if (isUttarayana) "ఉత్తరాయణం" else "దక్షిణాయణం"
            c == "ta" -> if (isUttarayana) "உத்தராயணம்" else "தட்சிணாயணம்"
            c == "kn" -> if (isUttarayana) "ಉತ್ತರಾಯಣ" else "ದಕ್ಷಿಣಾಯನ"
            c == "ml" -> if (isUttarayana) "ഉത്തരായനം" else "ദക്ഷിണായനം"
            c == "gu" -> if (isUttarayana) "ઉત્તરાયણ" else "દક્ષિણાયન"
            c == "pa" -> if (isUttarayana) "ਉੱਤਰਾਇਣ" else "ਦੱਖਣਾਇਣ"
            c in setOf("ur", "ks", "sd") -> if (isUttarayana) "اتراین" else "دکشناین"
            c == "sat" -> if (isUttarayana) "ᱩᱛᱚᱨᱟᱭᱚᱱ" else "ᱫᱚᱠᱷᱤᱱᱟᱭᱚᱱ"
            c == "mni" -> if (isUttarayana) "ꯎꯠꯇꯔꯥꯌꯟ" else "ꯗꯛꯁꯤꯅꯥꯌꯟ"
            else -> if (isUttarayana) "Uttarayana" else "Dakshinayana"
        }
    }

    /**
     * Six Vedic Ritus (Seasons): 0=Vasanta, 1=Grishma, 2=Varsha, 3=Sharad, 4=Hemanta, 5=Shishira.
     */
    fun rituName(code: String, rituIndex: Int): String {
        val idx = rituIndex.coerceIn(0, 5)
        val c = code.lowercase()
        val list = when {
            c == "sa" -> listOf("वसन्तः", "ग्रीष्मः", "वर्षा", "शरत्", "हेमन्तः", "शिशिरः")
            isDevanagari(c) -> listOf("वसंत", "ग्रीष्म", "वर्षा", "शरद", "हेमंत", "शिशिर")
            c == "or" -> listOf("ବସନ୍ତ", "ଗ୍ରୀଷ୍ମ", "ବର୍ଷା", "ଶରତ", "ହେମନ୍ତ", "ଶିଶିର")
            c == "bn" -> listOf("বসন্ত", "গ্রীষ্ম", "বর্ষা", "শরৎ", "হেমন্ত", "শীত")
            c == "as" -> listOf("বসন্ত", "গ্ৰীষ্ম", "বৰ্ষা", "শৰৎ", "হেমন্ত", "শীত")
            c == "te" -> listOf("వసంత ఋతువు", "గ్రీష్మ ఋతువు", "వర్ష ఋతువు", "శరద్ ఋతువు", "హేమంత ఋతువు", "శిశిర ఋతువు")
            c == "ta" -> listOf("வசந்த காலம்", "கிரீஷ்மம்", "வர்ஷா காலம்", "சரத் காலம்", "ஹேமந்தம்", "சிசிரம்")
            c == "kn" -> listOf("ವಸಂತ", "ಗ್ರೀಷ್ಮ", "ವರ್ಷ", "ಶರದ್", "ಹೇಮಂತ", "ಶಿಶಿರ")
            c == "ml" -> listOf("വസന്തം", "ഗ്രീഷ്മം", "വർഷം", "ശരത്", "ഹേമന്തം", "ശിശിരം")
            c == "gu" -> listOf("વસંત", "ગ્રીષ્મ", "વર્ષા", "શરદ", "હેમંત", "શિશિર")
            c == "pa" -> listOf("ਬਸੰਤ", "ਗ੍ਰੀਸ਼ਮ", "ਵਰਖਾ", "ਸ਼ਰਦ", "ਹੇਮੰਤ", "ਸ਼ਿਸ਼ਿਰ")
            c in setOf("ur", "ks", "sd") -> listOf("بسنت", "گرما", "برسات", "خزاں", "ہیمنت", "سرما")
            c == "sat" -> listOf("ᱵᱟᱦᱟ ᱨᱤᱛᱩ", "ᱥᱤᱛᱩᱝ ᱨᱤᱛᱩ", "ᱡᱟᱹᱯᱩᱫ ᱨᱤᱛᱩ", "ᱥᱚᱨᱚᱫᱽ ᱨᱤᱛᱩ", "ᱦᱮᱢᱚᱱᱛᱚ ᱨᱤᱛᱩ", "ᱨᱟᱵᱟᱝ ᱨᱤᱛᱩ")
            c == "mni" -> listOf("ꯌꯦꯟꯅꯤꯡꯊꯥ", "ꯀꯥꯂꯦꯟ", "ꯅꯣꯡꯖꯨ", "ꯅꯥꯀꯦꯟꯊꯥ", "ꯃꯦꯔꯥ", "ꯅꯤꯡꯊꯝ")
            else -> listOf("Vasanta (Spring)", "Grishma (Summer)", "Varsha (Monsoon)", "Sharad (Autumn)", "Hemanta (Pre-Winter)", "Shishira (Winter)")
        }
        return list[idx]
    }

    /**
     * Ruling Graha (planet) for each weekday (0=Sunday..6=Saturday) in regional script.
     */
    fun varaGrahaLord(code: String, sundayZeroIndex: Int): String {
        val idx = sundayZeroIndex.coerceIn(0, 6)
        val c = code.lowercase()
        val list = when {
            isDevanagari(c) -> listOf("सूर्य", "चंद्र", "मंगल", "बुध", "बृहस्पति", "शुक्र", "शनि")
            c == "or" -> listOf("ସୂର୍ଯ୍ୟ", "ଚନ୍ଦ୍ର", "ମଙ୍ଗଳ", "ବୁଧ", "ବୃହସ୍ପତି", "ଶୁକ୍ର", "ଶନି")
            c == "bn" -> listOf("সূর্য", "চন্দ্র", "মঙ্গল", "বুধ", "বৃহস্পতি", "শুক্র", "শনি")
            c == "as" -> listOf("সূৰ্য", "চন্দ্ৰ", "মংগল", "বুধ", "বৃহস্পতি", "শুক্র", "শনি")
            c == "te" -> listOf("సూర్యుడు", "చంద్రుడు", "కుజుడు", "బుధుడు", "గురువు", "శుక్రుడు", "శని")
            c == "ta" -> listOf("சூரியன்", "சந்திரன்", "செவ்வாய்", "புதன்", "வியாழன்", "சுக்கிரன்", "சனி")
            c == "kn" -> listOf("ಸೂರ್ಯ", "ಚಂದ್ರ", "ಮಂಗಳ", "ಬುಧ", "ಗುರು", "ಶುಕ್ರ", "ಶನಿ")
            c == "ml" -> listOf("സൂര്യൻ", "ചന്ദ്രൻ", "ചൊവ്വ", "ബുധൻ", "വ്യാഴം", "ശുക്രൻ", "ശനി")
            c == "gu" -> listOf("સૂર્ય", "ચંદ્ર", "મંગળ", "બુધ", "ગુરુ", "શુક્ર", "શનિ")
            c == "pa" -> listOf("ਸੂਰਜ", "ਚੰਦਰਮਾ", "ਮੰਗਲ", "ਬੁੱਧ", "ਗੁਰੂ", "ਸ਼ੁੱਕਰ", "ਸ਼ਨੀ")
            c in setOf("ur", "ks", "sd") -> listOf("سورج", "چاند", "مریخ", "عطارد", "مشتری", "زہرہ", "زحل")
            c == "sat" -> listOf("ᱥᱤᱧ ᱪᱟᱸᱫᱚ", "ᱧᱤᱸᱫᱟᱹ ᱪᱟᱸᱫᱚ", "ᱢᱚᱝᱜᱚᱞ", "ᱵᱩᱫᱷ", "ᱜᱩᱨᱩ", "ᱥᱩᱠᱨᱚ", "ᱥᱚᱱᱤ")
            c == "mni" -> listOf("ꯅꯨꯃꯤꯠ", "ꯊꯥ", "ꯂꯩꯄꯥꯛꯄꯣꯛꯄ", "ꯌꯨꯝꯁꯀꯩꯁ", "ꯁꯒꯣꯜꯁꯦꯟ", "ꯏꯔꯥꯏ", "ꯊꯥꯡꯖ")
            else -> listOf("Surya (Sun)", "Chandra (Moon)", "Mangala (Mars)", "Budha (Mercury)", "Guru (Jupiter)", "Shukra (Venus)", "Shani (Saturn)")
        }
        return list[idx]
    }

    /**
     * Localized name of each auspicious & inauspicious Panchang timing across all 23 supported languages.
     */
    fun timingTitle(code: String, kind: PanchangTimingKind): String {
        val c = code.lowercase()
        val dev = mapOf(
            PanchangTimingKind.BRAHMA_MUHURTA to "ब्रह्म मुहूर्त",
            PanchangTimingKind.PRATAH_SANDHYA to "प्रातः सन्ध्या",
            PanchangTimingKind.ABHIJIT_MUHURAT to "अभिजीत मुहूर्त",
            PanchangTimingKind.VIJAY_MUHURAT to "विजय मुहूर्त",
            PanchangTimingKind.AMRIT_KAAL to "अमृत काल",
            PanchangTimingKind.GODHULI_MUHURAT to "गोधूलि मुहूर्त",
            PanchangTimingKind.SAYAHNA_SANDHYA to "सायाह्न सन्ध्या",
            PanchangTimingKind.NISHITA_MUHURAT to "निशिता मुहूर्त",
            PanchangTimingKind.RAHU_KAAL to "राहुकाल",
            PanchangTimingKind.YAMAGANDA_KAAL to "यमगण्ड काल",
            PanchangTimingKind.GULIKA_KAAL to "गुलिक काल",
            PanchangTimingKind.DUR_MUHURAT to "दुर्मुहूर्त",
            PanchangTimingKind.VARJYAM to "वर्ज्यम्"
        )
        val table = when {
            isDevanagari(c) -> dev
            c == "or" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ବ୍ରହ୍ମ ମୁହୂର୍ତ୍ତ",
                PanchangTimingKind.PRATAH_SANDHYA to "ପ୍ରାତଃ ସନ୍ଧ୍ୟା",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ଅଭିଜିତ୍ ମୁହୂର୍ତ୍ତ",
                PanchangTimingKind.VIJAY_MUHURAT to "ବିଜୟ ମୁହୂର୍ତ୍ତ",
                PanchangTimingKind.AMRIT_KAAL to "ଅମୃତ ବେଳା",
                PanchangTimingKind.GODHULI_MUHURAT to "ଗୋଧୂଳି ମୁହୂର୍ତ୍ତ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "ସାଯାହ୍ନ ସନ୍ଧ୍ୟା",
                PanchangTimingKind.NISHITA_MUHURAT to "ନିଶିଥା ମୁହୂର୍ତ୍ତ",
                PanchangTimingKind.RAHU_KAAL to "ରାହୁକାଳ",
                PanchangTimingKind.YAMAGANDA_KAAL to "ଯମଗଣ୍ଡ କାଳ",
                PanchangTimingKind.GULIKA_KAAL to "ଗୁଳିକ କାଳ",
                PanchangTimingKind.DUR_MUHURAT to "ଦୁର୍ମୁହୂର୍ତ୍ତ",
                PanchangTimingKind.VARJYAM to "ବର୍ଜ୍ୟମ୍ (ବାରବେଳା)"
            )
            c == "bn" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ব্রাহ্ম মুহূর্ত",
                PanchangTimingKind.PRATAH_SANDHYA to "প্রাতঃ সন্ধ্যা",
                PanchangTimingKind.ABHIJIT_MUHURAT to "অভিজিৎ মুহূর্ত",
                PanchangTimingKind.VIJAY_MUHURAT to "বিজয় মুহূর্ত",
                PanchangTimingKind.AMRIT_KAAL to "অমৃত যোগ",
                PanchangTimingKind.GODHULI_MUHURAT to "গোধূলি লগ্ন",
                PanchangTimingKind.SAYAHNA_SANDHYA to "সায়াহ্ন সন্ধ্যা",
                PanchangTimingKind.NISHITA_MUHURAT to "নিশীথ মুহূর্ত",
                PanchangTimingKind.RAHU_KAAL to "রাহুকাল",
                PanchangTimingKind.YAMAGANDA_KAAL to "যমগণ্ড কাল",
                PanchangTimingKind.GULIKA_KAAL to "গুলিক কাল",
                PanchangTimingKind.DUR_MUHURAT to "দুর্মুহূর্ত",
                PanchangTimingKind.VARJYAM to "বর্জ্যকাল"
            )
            c == "as" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ব্ৰহ্ম মুহূৰ্ত",
                PanchangTimingKind.PRATAH_SANDHYA to "প্ৰাতঃ সন্ধ্যা",
                PanchangTimingKind.ABHIJIT_MUHURAT to "অভিজিৎ মুহূৰ্ত",
                PanchangTimingKind.VIJAY_MUHURAT to "বিজয় মুহূৰ্ত",
                PanchangTimingKind.AMRIT_KAAL to "অমৃত যোগ",
                PanchangTimingKind.GODHULI_MUHURAT to "গধূলি মুহূৰ্ত",
                PanchangTimingKind.SAYAHNA_SANDHYA to "সন্ধিয়া সন্ধ্যা",
                PanchangTimingKind.NISHITA_MUHURAT to "নিশীথ মুহূৰ্ত",
                PanchangTimingKind.RAHU_KAAL to "ৰাহুকাল",
                PanchangTimingKind.YAMAGANDA_KAAL to "যমগণ্ড কাল",
                PanchangTimingKind.GULIKA_KAAL to "গুলিক কাল",
                PanchangTimingKind.DUR_MUHURAT to "দুৰ্মুহূৰ্ত",
                PanchangTimingKind.VARJYAM to "বৰ্জ্যকাল"
            )
            c == "te" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "బ్రహ్మ ముహూర్తం",
                PanchangTimingKind.PRATAH_SANDHYA to "ప్రాతః సంధ్య",
                PanchangTimingKind.ABHIJIT_MUHURAT to "అభిజిత్ ముహూర్తం",
                PanchangTimingKind.VIJAY_MUHURAT to "విజయ ముహూర్తం",
                PanchangTimingKind.AMRIT_KAAL to "అమృత ఘడియలు",
                PanchangTimingKind.GODHULI_MUHURAT to "గోధూళి ముహూర్తం",
                PanchangTimingKind.SAYAHNA_SANDHYA to "సాయం సంధ్య",
                PanchangTimingKind.NISHITA_MUHURAT to "నిశిత ముహూర్తం",
                PanchangTimingKind.RAHU_KAAL to "రాహుకాలం",
                PanchangTimingKind.YAMAGANDA_KAAL to "యమగండం",
                PanchangTimingKind.GULIKA_KAAL to "గుళిక కాలం",
                PanchangTimingKind.DUR_MUHURAT to "దుర్ముహూర్తం",
                PanchangTimingKind.VARJYAM to "వర్జ్యం"
            )
            c == "ta" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "பிரம்ம முகூர்த்தம்",
                PanchangTimingKind.PRATAH_SANDHYA to "காலை சந்தியா",
                PanchangTimingKind.ABHIJIT_MUHURAT to "அபிஜித் முகூர்த்தம்",
                PanchangTimingKind.VIJAY_MUHURAT to "விஜய முகூர்த்தம்",
                PanchangTimingKind.AMRIT_KAAL to "அமிர்த காலம்",
                PanchangTimingKind.GODHULI_MUHURAT to "கோதூளி முகூர்த்தம்",
                PanchangTimingKind.SAYAHNA_SANDHYA to "மாலை சந்தியா",
                PanchangTimingKind.NISHITA_MUHURAT to "நிஷித முகூர்த்தம்",
                PanchangTimingKind.RAHU_KAAL to "ராகு காலம்",
                PanchangTimingKind.YAMAGANDA_KAAL to "எமகண்டம்",
                PanchangTimingKind.GULIKA_KAAL to "குளிகை காலம்",
                PanchangTimingKind.DUR_MUHURAT to "துர்முகூர்த்தம்",
                PanchangTimingKind.VARJYAM to "வர்ஜ்யம்"
            )
            c == "kn" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ಬ್ರಹ್ಮ ಮುಹೂರ್ತ",
                PanchangTimingKind.PRATAH_SANDHYA to "ಪ್ರಾತಃ ಸಂಧ್ಯಾ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ಅಭಿಜಿತ್ ಮುಹೂರ್ತ",
                PanchangTimingKind.VIJAY_MUHURAT to "ವಿಜಯ ಮುಹೂರ್ತ",
                PanchangTimingKind.AMRIT_KAAL to "ಅಮೃತ ಕಾಲ",
                PanchangTimingKind.GODHULI_MUHURAT to "ಗೋಧೂಳಿ ಮುಹೂರ್ತ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "ಸಾಯಂ ಸಂಧ್ಯಾ",
                PanchangTimingKind.NISHITA_MUHURAT to "ನಿಶಿತಾ ಮುಹೂರ್ತ",
                PanchangTimingKind.RAHU_KAAL to "ರಾಹುಕಾಲ",
                PanchangTimingKind.YAMAGANDA_KAAL to "ಯಮಗಂಡ ಕಾಲ",
                PanchangTimingKind.GULIKA_KAAL to "ಗುಳಿಕ ಕಾಲ",
                PanchangTimingKind.DUR_MUHURAT to "ದುರ್ಮುಹೂರ್ತ",
                PanchangTimingKind.VARJYAM to "ವರ್ಜ್ಯಂ"
            )
            c == "ml" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ബ്രഹ്മമുഹൂർത്തം",
                PanchangTimingKind.PRATAH_SANDHYA to "പ്രാതഃസന്ധ്യ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "അഭിജിത്ത് മുഹൂർത്തം",
                PanchangTimingKind.VIJAY_MUHURAT to "വിജയ മുഹൂർത്തം",
                PanchangTimingKind.AMRIT_KAAL to "അമൃതകാലം",
                PanchangTimingKind.GODHULI_MUHURAT to "ഗോധൂളി മുഹൂർത്തം",
                PanchangTimingKind.SAYAHNA_SANDHYA to "സായംസന്ധ്യ",
                PanchangTimingKind.NISHITA_MUHURAT to "നിശിത മുഹൂർത്തം",
                PanchangTimingKind.RAHU_KAAL to "രാഹുകാലം",
                PanchangTimingKind.YAMAGANDA_KAAL to "യമഗണ്ഡം",
                PanchangTimingKind.GULIKA_KAAL to "ഗുളികകാലം",
                PanchangTimingKind.DUR_MUHURAT to "ദുർമുഹൂർത്തം",
                PanchangTimingKind.VARJYAM to "വർജ്യം"
            )
            c == "gu" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "બ્રહ્મ મુહૂર્ત",
                PanchangTimingKind.PRATAH_SANDHYA to "પ્રાતઃ સંધ્યા",
                PanchangTimingKind.ABHIJIT_MUHURAT to "અભિજીત મુહૂર્ત",
                PanchangTimingKind.VIJAY_MUHURAT to "વિજય મુહૂર્ત",
                PanchangTimingKind.AMRIT_KAAL to "અમૃત કાળ",
                PanchangTimingKind.GODHULI_MUHURAT to "ગોધૂળિ મુહૂર્ત",
                PanchangTimingKind.SAYAHNA_SANDHYA to "સાયં સંધ્યા",
                PanchangTimingKind.NISHITA_MUHURAT to "નિશિતા મુહૂર્ત",
                PanchangTimingKind.RAHU_KAAL to "રાહુકાળ",
                PanchangTimingKind.YAMAGANDA_KAAL to "યમગંડ કાળ",
                PanchangTimingKind.GULIKA_KAAL to "ગુલિક કાળ",
                PanchangTimingKind.DUR_MUHURAT to "દુર્મુહૂર્ત",
                PanchangTimingKind.VARJYAM to "વર્જ્યમ્"
            )
            c == "pa" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ਅੰਮ੍ਰਿਤ ਵੇਲਾ (ਬ੍ਰਹਮ ਮੁਹੂਰਤ)",
                PanchangTimingKind.PRATAH_SANDHYA to "ਸਵੇਰ ਸੰਧਿਆ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ਅਭਿਜੀਤ ਮੁਹੂਰਤ",
                PanchangTimingKind.VIJAY_MUHURAT to "ਵਿਜੈ ਮੁਹੂਰਤ",
                PanchangTimingKind.AMRIT_KAAL to "ਅੰਮ੍ਰਿਤ ਕਾਲ",
                PanchangTimingKind.GODHULI_MUHURAT to "ਗੋਧੂਲੀ ਮੁਹੂਰਤ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "ਸ਼ਾਮ ਸੰਧਿਆ",
                PanchangTimingKind.NISHITA_MUHURAT to "ਨਿਸ਼ਿਤਾ ਮੁਹੂਰਤ",
                PanchangTimingKind.RAHU_KAAL to "ਰਾਹੂਕਾਲ",
                PanchangTimingKind.YAMAGANDA_KAAL to "ਯਮਗੰਡ ਕਾਲ",
                PanchangTimingKind.GULIKA_KAAL to "ਗੁਲਿਕ ਕਾਲ",
                PanchangTimingKind.DUR_MUHURAT to "ਦੁਰਮੁਹੂਰਤ",
                PanchangTimingKind.VARJYAM to "ਵਰਜਿਤ ਸਮਾਂ"
            )
            c in setOf("ur", "ks", "sd") -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "برہم مہورت",
                PanchangTimingKind.PRATAH_SANDHYA to "صبح سندھیا",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ابھیجیت مہورت",
                PanchangTimingKind.VIJAY_MUHURAT to "وجے مہورت",
                PanchangTimingKind.AMRIT_KAAL to "امرت کال",
                PanchangTimingKind.GODHULI_MUHURAT to "گودھولی مہورت",
                PanchangTimingKind.SAYAHNA_SANDHYA to "شام سندھیا",
                PanchangTimingKind.NISHITA_MUHURAT to "نشیتا مہورت",
                PanchangTimingKind.RAHU_KAAL to "راہو کال",
                PanchangTimingKind.YAMAGANDA_KAAL to "یم گنڈ کال",
                PanchangTimingKind.GULIKA_KAAL to "گلک کال",
                PanchangTimingKind.DUR_MUHURAT to "درمہورت",
                PanchangTimingKind.VARJYAM to "ورجیم (ممنوع وقت)"
            )
            c == "sat" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ᱵᱽᱨᱚᱦᱢᱚ ᱢᱩᱦᱩᱨᱛᱚ",
                PanchangTimingKind.PRATAH_SANDHYA to "ᱥᱮᱛᱟᱜ ᱥᱚᱸᱫᱷᱭᱟ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ᱚᱵᱷᱤᱡᱤᱛ ᱢᱩᱦᱩᱨᱛᱚ",
                PanchangTimingKind.VIJAY_MUHURAT to "ᱵᱤᱡᱚᱭ ᱢᱩᱦᱩᱨᱛᱚ",
                PanchangTimingKind.AMRIT_KAAL to "ᱚᱢᱨᱤᱛ ᱚᱠᱛᱚ",
                PanchangTimingKind.GODHULI_MUHURAT to "ᱜᱚᱫᱷᱩᱞᱤ ᱚᱠᱛᱚ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "ᱟᱹᱭᱩᱵ ᱥᱚᱸᱫᱷᱭᱟ",
                PanchangTimingKind.NISHITA_MUHURAT to "ᱱᱤᱥᱤᱛᱟ ᱢᱩᱦᱩᱨᱛᱚ",
                PanchangTimingKind.RAHU_KAAL to "ᱨᱟᱦᱩ ᱠᱟᱲ",
                PanchangTimingKind.YAMAGANDA_KAAL to "ᱡᱚᱢᱚᱜᱚᱸᱰ ᱠᱟᱲ",
                PanchangTimingKind.GULIKA_KAAL to "ᱜᱩᱞᱤᱠ ᱠᱟᱲ",
                PanchangTimingKind.DUR_MUHURAT to "ᱫᱩᱨᱢᱩᱦᱩᱨᱛᱚ",
                PanchangTimingKind.VARJYAM to "ᱵᱚᱨᱡᱚᱢ ᱚᱠᱛᱚ"
            )
            c == "mni" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ꯕ꯭ꯔꯍ꯭ꯃ ꯃꯨꯍꯨꯔꯇ",
                PanchangTimingKind.PRATAH_SANDHYA to "ꯑꯌꯨꯛ ꯁꯟꯙ꯭ꯌꯥ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ꯑꯚꯤꯖꯤꯠ ꯃꯨꯍꯨꯔꯇ",
                PanchangTimingKind.VIJAY_MUHURAT to "ꯕꯤꯖꯌ ꯃꯨꯍꯨꯔꯇ",
                PanchangTimingKind.AMRIT_KAAL to "ꯑꯃ꯭ꯔꯤꯠ ꯀꯥꯜ",
                PanchangTimingKind.GODHULI_MUHURAT to "ꯒꯣꯙꯨꯂꯤ ꯃꯨꯍꯨꯔꯇ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "ꯅꯨꯃꯤꯗꯥꯡꯋꯥꯏꯔꯝ ꯁꯟꯙ꯭ꯌꯥ",
                PanchangTimingKind.NISHITA_MUHURAT to "ꯅꯤꯁꯤꯇ ꯃꯨꯍꯨꯔꯇ",
                PanchangTimingKind.RAHU_KAAL to "ꯔꯥꯍꯨ ꯀꯥꯜ",
                PanchangTimingKind.YAMAGANDA_KAAL to "ꯌꯃꯒꯟꯗ ꯀꯥꯜ",
                PanchangTimingKind.GULIKA_KAAL to "ꯒꯨꯂꯤꯀ ꯀꯥꯜ",
                PanchangTimingKind.DUR_MUHURAT to "ꯗꯨꯔꯃꯨꯍꯨꯔꯇ",
                PanchangTimingKind.VARJYAM to "ꯕꯔꯖ꯭ꯌꯝ"
            )
            else -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "Brahma Muhurta",
                PanchangTimingKind.PRATAH_SANDHYA to "Pratah Sandhya",
                PanchangTimingKind.ABHIJIT_MUHURAT to "Abhijit Muhurat",
                PanchangTimingKind.VIJAY_MUHURAT to "Vijay Muhurat",
                PanchangTimingKind.AMRIT_KAAL to "Amrit Kaal",
                PanchangTimingKind.GODHULI_MUHURAT to "Godhuli Muhurat",
                PanchangTimingKind.SAYAHNA_SANDHYA to "Sayahna Sandhya",
                PanchangTimingKind.NISHITA_MUHURAT to "Nishita Muhurat",
                PanchangTimingKind.RAHU_KAAL to "Rahu Kaal",
                PanchangTimingKind.YAMAGANDA_KAAL to "Yamaganda Kaal",
                PanchangTimingKind.GULIKA_KAAL to "Gulika Kaal",
                PanchangTimingKind.DUR_MUHURAT to "Dur Muhurat",
                PanchangTimingKind.VARJYAM to "Varjyam"
            )
        }
        return table[kind] ?: kind.name
    }

    fun timingGuidance(code: String, kind: PanchangTimingKind): String {
        val c = code.lowercase()
        val dev = mapOf(
            PanchangTimingKind.BRAHMA_MUHURTA to "ध्यान, योग एवं प्रातः साधना हेतु सर्वश्रेष्ठ",
            PanchangTimingKind.PRATAH_SANDHYA to "प्रातः संध्या वंदन एवं सूर्य अर्घ्य",
            PanchangTimingKind.ABHIJIT_MUHURAT to "मध्याह्न का सर्वकार्य सिद्धि शुभ मुहूर्त",
            PanchangTimingKind.VIJAY_MUHURAT to "नए कार्य, यात्रा एवं सफलता हेतु शुभ",
            PanchangTimingKind.AMRIT_KAAL to "नक्षत्र आधारित अत्यंत शुभ अमृत वेला",
            PanchangTimingKind.GODHULI_MUHURAT to "संध्या दीपदान, विवाह एवं पूजन हेतु शुभ",
            PanchangTimingKind.SAYAHNA_SANDHYA to "सायं आरती एवं संध्या उपासना",
            PanchangTimingKind.NISHITA_MUHURAT to "अर्धरात्रि ध्यान एवं विशेष मंत्र साधना",
            PanchangTimingKind.RAHU_KAAL to "नए शुभ कार्य का आरंभ टालें",
            PanchangTimingKind.YAMAGANDA_KAAL to "महत्वपूर्ण यात्रा व शुभारंभ से बचें",
            PanchangTimingKind.GULIKA_KAAL to "नए अनुबंधों के लिए सावधानी रखें",
            PanchangTimingKind.DUR_MUHURAT to "अशुभ दिन मुहूर्त — शुभ संकल्प टालें",
            PanchangTimingKind.VARJYAM to "नक्षत्र वर्ज्य काल — नवीन आरंभ से बचें"
        )
        val table = when {
            isDevanagari(c) -> dev
            c == "or" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ଧ୍ୟାନ, ଯୋଗ ଓ ପ୍ରାତଃ ସାଧନା ପାଇଁ ଶ୍ରେଷ୍ଠ",
                PanchangTimingKind.PRATAH_SANDHYA to "ପ୍ରାତଃ ସନ୍ଧ୍ୟା ଓ ସୂର୍ଯ୍ୟ ଅର୍ଘ୍ୟ ସମୟ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ସମସ୍ତ ଶୁଭ କାର୍ଯ୍ୟ ପାଇଁ ମଧ୍ୟାହ୍ନ ମୁହୂର୍ତ୍ତ",
                PanchangTimingKind.VIJAY_MUHURAT to "ନୂତନ କାର୍ଯ୍ୟ ଓ ଯାତ୍ରା ପାଇଁ ଶୁଭ",
                PanchangTimingKind.AMRIT_KAAL to "ନକ୍ଷତ୍ର ଆଧାରିତ ଅତ୍ୟନ୍ତ ଶୁଭ ଅମୃତ ବେଳା",
                PanchangTimingKind.GODHULI_MUHURAT to "ସନ୍ଧ୍ୟା ଦୀପଦାନ ଓ ପୂଜନ ପାଇଁ ଶୁଭ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "ସନ୍ଧ୍ୟା ଆଳତି ଓ ଉପାସନା ସମୟ",
                PanchangTimingKind.NISHITA_MUHURAT to "ମଧ୍ୟରାତ୍ରି ଧ୍ୟାନ ଓ ମନ୍ତ୍ର ସାଧନା",
                PanchangTimingKind.RAHU_KAAL to "ନୂତନ ଶୁଭ କାର୍ଯ୍ୟ ଆରମ୍ଭ କରନ୍ତୁ ନାହିଁ",
                PanchangTimingKind.YAMAGANDA_KAAL to "ଗୁରୁତ୍ୱପୂର୍ଣ୍ଣ ଯାତ୍ରା ଓ ଶୁଭାରମ୍ଭ ବର୍ଜନୀୟ",
                PanchangTimingKind.GULIKA_KAAL to "ନୂତନ ଶୁଭ କର୍ମରେ ସତର୍କ ରୁହନ୍ତୁ",
                PanchangTimingKind.DUR_MUHURAT to "ଅଶୁଭ ମୁହୂର୍ତ୍ତ — ଶୁଭ କାର୍ଯ୍ୟ ଟାଳନ୍ତୁ",
                PanchangTimingKind.VARJYAM to "ନକ୍ଷତ୍ର ବର୍ଜ୍ୟ ସମୟ — ନୂତନ ଆରମ୍ଭ ବର୍ଜନୀୟ"
            )
            c == "bn" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ধ্যান, যোগ ও প্রাতঃ সাধনার শ্রেষ্ঠ সময়",
                PanchangTimingKind.PRATAH_SANDHYA to "প্রাতঃ সন্ধ্যা ও সূর্য অর্ঘ্য",
                PanchangTimingKind.ABHIJIT_MUHURAT to "সর্বকার্য সিদ্ধির মধ্যাহ্ন শুভ মুহূর্ত",
                PanchangTimingKind.VIJAY_MUHURAT to "নতুন উদ্যোগ ও যাত্রার জন্য শুভ",
                PanchangTimingKind.AMRIT_KAAL to "নক্ষত্রভিত্তিক অতি শুভ অমৃত বেলা",
                PanchangTimingKind.GODHULI_MUHURAT to "সন্ধ্যা প্রদীপ ও পূজার শুভ লগ্ন",
                PanchangTimingKind.SAYAHNA_SANDHYA to "সায়াহ্ন আরতি ও প্রার্থনা",
                PanchangTimingKind.NISHITA_MUHURAT to "মধ্যরাত্রি ধ্যান ও সাধনা",
                PanchangTimingKind.RAHU_KAAL to "নতুন শুভ কাজ শুরু এড়িয়ে চলুন",
                PanchangTimingKind.YAMAGANDA_KAAL to "গুরুত্বপূর্ণ সূচনা ও যাত্রা পরিহার করুন",
                PanchangTimingKind.GULIKA_KAAL to "নতুন চুক্তিতে সতর্ক থাকুন",
                PanchangTimingKind.DUR_MUHURAT to "অশুভ মুহূর্ত — শুভ কাজ স্থগিত রাখুন",
                PanchangTimingKind.VARJYAM to "নক্ষত্র বর্জ্য সময় — নতুন কাজ এড়িয়ে চলুন"
            )
            c == "te" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ధ్యానం, యోగా మరియు ఉదయ పూజకు శ్రేష్ఠం",
                PanchangTimingKind.PRATAH_SANDHYA to "ఉదయ సంధ్యా వందనం మరియు సూర్య అర్ఘ్యం",
                PanchangTimingKind.ABHIJIT_MUHURAT to "అన్ని శుభ కార్యాలకు మధ్యాహ్న శుభ సమయం",
                PanchangTimingKind.VIJAY_MUHURAT to "కొత్త పనులు మరియు ప్రయాణాలకు శుభప్రదం",
                PanchangTimingKind.AMRIT_KAAL to "నక్షత్ర ఆధారిత అత్యంత శుభ అమృత సమయం",
                PanchangTimingKind.GODHULI_MUHURAT to "సాయంత్రం దీపారాధన మరియు పూజకు శుభం",
                PanchangTimingKind.SAYAHNA_SANDHYA to "సాయంత్రం హారతి మరియు ధ్యానం",
                PanchangTimingKind.NISHITA_MUHURAT to "అర్ధరాత్రి ధ్యానం మరియు మంత్ర జపం",
                PanchangTimingKind.RAHU_KAAL to "కొత్త శుభ కార్యాలు ప్రారంభించవద్దు",
                PanchangTimingKind.YAMAGANDA_KAAL to "ముఖ్యమైన ప్రయాణాలు, ఆరంభాలు వద్దు",
                PanchangTimingKind.GULIKA_KAAL to "కొత్త ఒప్పందాలలో జాగ్రత్త వహించండి",
                PanchangTimingKind.DUR_MUHURAT to "అశుభ సమయం — శుభ పనులు వాయిదా వేయండి",
                PanchangTimingKind.VARJYAM to "నక్షత్ర వర్జ్య సమయం — శుభారంభం వద్దు"
            )
            c == "ta" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "தியானம், யோகா மற்றும் காலை வழிபாட்டிற்கு சிறந்தது",
                PanchangTimingKind.PRATAH_SANDHYA to "காலை சந்தியாவந்தனம் மற்றும் சூரிய வழிபாடு",
                PanchangTimingKind.ABHIJIT_MUHURAT to "அனைத்து சுப காரியங்களுக்கும் மதிய நல்ல நேரம்",
                PanchangTimingKind.VIJAY_MUHURAT to "புதிய முயற்சி மற்றும் பயணத்திற்கு உகந்தது",
                PanchangTimingKind.AMRIT_KAAL to "நட்சத்திர அடிப்படையிலான மிகவும் சுப அமிர்த வேளை",
                PanchangTimingKind.GODHULI_MUHURAT to "மாலை விளக்கேற்றுதல் மற்றும் பூஜைக்கு சுபம்",
                PanchangTimingKind.SAYAHNA_SANDHYA to "மாலை ஆரத்தி மற்றும் வழிபாட்டு நேரம்",
                PanchangTimingKind.NISHITA_MUHURAT to "நள்ளிரவு தியானம் மற்றும் மந்திர ஜபம்",
                PanchangTimingKind.RAHU_KAAL to "புதிய சுப காரியங்களைத் தவிர்க்கவும்",
                PanchangTimingKind.YAMAGANDA_KAAL to "முக்கிய தொடக்கங்கள் மற்றும் பயணத்தைத் தவிர்க்கவும்",
                PanchangTimingKind.GULIKA_KAAL to "கூடுதல் கவனத்துடன் செயல்படவும்",
                PanchangTimingKind.DUR_MUHURAT to "அசுப நேரம் — சுப முயற்சிகளைத் தவிர்க்கவும்",
                PanchangTimingKind.VARJYAM to "நட்சத்திர வர்ஜ்ய நேரம் — புதிய தொடக்கம் வேண்டாம்"
            )
            c == "as" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ধ্যান, যোগ আৰু পুৱাৰ সাধনাৰ বাবে শ্ৰেষ্ঠ সময়",
                PanchangTimingKind.PRATAH_SANDHYA to "প্ৰাতঃ সন্ধ্যা আৰু সূৰ্য অৰ্ঘ্য",
                PanchangTimingKind.ABHIJIT_MUHURAT to "সকলো শুভ কাৰ্যৰ বাবে দুপৰীয়াৰ শ্ৰেষ্ঠ মুহূৰ্ত",
                PanchangTimingKind.VIJAY_MUHURAT to "নতুন কাম আৰু যাত্ৰাৰ বাবে অনুকূল",
                PanchangTimingKind.AMRIT_KAAL to "নক্ষত্ৰভিত্তিক অতি শুভ অমৃত বেলা",
                PanchangTimingKind.GODHULI_MUHURAT to "সন্ধিয়া বন্তি জ্বলোৱা আৰু পূজাৰ শুভ সময়",
                PanchangTimingKind.SAYAHNA_SANDHYA to "সন্ধিয়া আৰতি আৰু উপাসনা",
                PanchangTimingKind.NISHITA_MUHURAT to "মাজনিশা ধ্যান আৰু মন্ত্ৰ সাধনা",
                PanchangTimingKind.RAHU_KAAL to "নতুন শুভ কাম আৰম্ভ নকৰিব",
                PanchangTimingKind.YAMAGANDA_KAAL to "গুৰুত্বপূৰ্ণ যাত্ৰা আৰু শুভাৰম্ভ পৰিহাৰ কৰক",
                PanchangTimingKind.GULIKA_KAAL to "নতুন চুক্তিত সতৰ্ক থাকক",
                PanchangTimingKind.DUR_MUHURAT to "অশুভ মুহূৰ্ত — শুভ আৰম্ভ স্থগিত ৰাখক",
                PanchangTimingKind.VARJYAM to "নক্ষত্ৰ বৰ্জ্য সময় — নতুন কাম নকৰিব"
            )
            c == "kn" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ಧ್ಯಾನ, ಯೋಗ ಮತ್ತು ಬೆಳಗಿನ ಸಾಧನೆಗೆ ಅತ್ಯುತ್ತಮ",
                PanchangTimingKind.PRATAH_SANDHYA to "ಪ್ರಾತಃ ಸಂಧ್ಯಾವಂದನೆ ಮತ್ತು ಸೂರ್ಯಾರ್ಘ್ಯ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ಎಲ್ಲಾ ಶುಭ ಕಾರ್ಯಗಳಿಗೆ ಮಧ್ಯಾಹ್ನದ ಶುಭ ಮುಹೂರ್ತ",
                PanchangTimingKind.VIJAY_MUHURAT to "ಹೊಸ ಪ್ರಯತ್ನ ಮತ್ತು ಪ್ರಯಾಣಕ್ಕೆ ಶುಭಕರ",
                PanchangTimingKind.AMRIT_KAAL to "ನಕ್ಷತ್ರ ಆಧಾರಿತ ಅತ್ಯಂತ ಶುಭ ಅಮೃತ ಕಾಲ",
                PanchangTimingKind.GODHULI_MUHURAT to "ಸಂಜೆ ದೀಪಾರಾಧನೆ ಮತ್ತು ಪೂಜೆಗೆ ಶುಭ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "ಸಂಜೆ ಆರತಿ ಮತ್ತು ಪ್ರಾರ್ಥನಾ ಸಮಯ",
                PanchangTimingKind.NISHITA_MUHURAT to "ಮಧ್ಯರಾತ್ರಿ ಧ್ಯಾನ ಮತ್ತು ಮಂತ್ರ ಜಪ",
                PanchangTimingKind.RAHU_KAAL to "ಹೊಸ ಶುಭ ಕಾರ್ಯಗಳನ್ನು ಆರಂಭಿಸಬೇಡಿ",
                PanchangTimingKind.YAMAGANDA_KAAL to "ಪ್ರಮುಖ ಪ್ರಯಾಣ ಮತ್ತು ಆರಂಭವನ್ನು ತಪ್ಪಿಸಿ",
                PanchangTimingKind.GULIKA_KAAL to "ಹೊಸ ಒಪ್ಪಂದಗಳಲ್ಲಿ ಎಚ್ಚರಿಕೆ ವಹಿಸಿ",
                PanchangTimingKind.DUR_MUHURAT to "ಅಶುಭ ಮುಹೂರ್ತ — ಶುಭ ಕಾರ್ಯ ಮುಂದೂಡಿ",
                PanchangTimingKind.VARJYAM to "ನಕ್ಷತ್ರ ವರ್ಜ್ಯ ಕಾಲ — ಹೊಸ ಆರಂಭ ಬೇಡ"
            )
            c == "ml" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ധ്യാനം, യോഗ, പ്രഭാത പ്രാർത്ഥന എന്നിവയ്ക്ക് ഉത്തമം",
                PanchangTimingKind.PRATAH_SANDHYA to "പ്രഭാത സന്ധ്യാവന്ദനവും സൂര്യാർഘ്യവും",
                PanchangTimingKind.ABHIJIT_MUHURAT to "എല്ലാ ശുഭകാര്യങ്ങൾക്കും മധ്യാഹ്ന ശുഭമുഹൂർത്തം",
                PanchangTimingKind.VIJAY_MUHURAT to "പുതിയ സംരംഭങ്ങൾക്കും യാത്രയ്ക്കും ശുഭം",
                PanchangTimingKind.AMRIT_KAAL to "നക്ഷത്രാധിഷ്ഠിത അതിശ്രേഷ്ഠ അമൃതകാലം",
                PanchangTimingKind.GODHULI_MUHURAT to "സന്ധ്യാദീപവും പൂജയും നടത്താൻ ഉത്തമം",
                PanchangTimingKind.SAYAHNA_SANDHYA to "സായംസന്ധ്യാ ആരതിയും ഭക്തിയും",
                PanchangTimingKind.NISHITA_MUHURAT to "അർദ്ധരാത്രി ധ്യാനത്തിനും ജപത്തിനും വിശേഷം",
                PanchangTimingKind.RAHU_KAAL to "പുതിയ ശുഭകാര്യങ്ങൾ ആരംഭിക്കരുത്",
                PanchangTimingKind.YAMAGANDA_KAAL to "പ്രധാന യാത്രകളും തുടക്കങ്ങളും ഒഴിവാക്കുക",
                PanchangTimingKind.GULIKA_KAAL to "പുതിയ കരാറുകളിൽ ജാഗ്രത പാലിക്കുക",
                PanchangTimingKind.DUR_MUHURAT to "അശുഭ മുഹൂർത്തം — ശുഭാരംഭം മാറ്റിവയ്ക്കുക",
                PanchangTimingKind.VARJYAM to "നക്ഷത്ര വർജ്യസമയം — ശുഭാരംഭം ഒഴിവാക്കുക"
            )
            c == "gu" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ધ્યાન, યોગ અને પ્રાતઃ સાધના માટે શ્રેષ્ઠ સમય",
                PanchangTimingKind.PRATAH_SANDHYA to "પ્રાતઃ સંધ્યા વંદન અને સૂર્ય અર્ઘ્ય",
                PanchangTimingKind.ABHIJIT_MUHURAT to "સર્વ શુભ કાર્યો માટે મધ્યાહ્નનો શ્રેષ્ઠ મુહૂર્ત",
                PanchangTimingKind.VIJAY_MUHURAT to "નવા કાર્ય, મુસાફરી અને સફળતા માટે શુભ",
                PanchangTimingKind.AMRIT_KAAL to "નક્ષત્ર આધારિત અત્યંત શુભ અમૃત કાળ",
                PanchangTimingKind.GODHULI_MUHURAT to "સંધ્યા દીપદાન અને પૂજન માટે શુભ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "સાયં આરતી અને સંધ્યા ઉપાસના",
                PanchangTimingKind.NISHITA_MUHURAT to "અર્ધરાત્રિ ધ્યાન અને વિશેષ મંત્ર સાધના",
                PanchangTimingKind.RAHU_KAAL to "નવા શુભ કાર્યની શરૂઆત ટાળો",
                PanchangTimingKind.YAMAGANDA_KAAL to "મહત્વપૂર્ણ મુસાફરી અને શુભારંભ ટાળો",
                PanchangTimingKind.GULIKA_KAAL to "નવા કરારોમાં સાવચેતી રાખો",
                PanchangTimingKind.DUR_MUHURAT to "અશુભ મુહૂર્ત — શુભ સંકલ્પ ટાળો",
                PanchangTimingKind.VARJYAM to "નક્ષત્ર વર્જ્ય કાળ — નવી શરૂઆત ટાળો"
            )
            c == "pa" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ਸਿਮਰਨ, ਯੋਗ ਅਤੇ ਸਵੇਰ ਦੀ ਸਾਧਨਾ ਲਈ ਸਰਵੋਤਮ",
                PanchangTimingKind.PRATAH_SANDHYA to "ਸਵੇਰ ਦੀ ਅਰਦਾਸ ਅਤੇ ਸੂਰਜ ਅਰਘ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ਸਭ ਸ਼ੁਭ ਕਾਰਜਾਂ ਲਈ ਦੁਪਹਿਰ ਦਾ ਉੱਤਮ ਮੁਹੂਰਤ",
                PanchangTimingKind.VIJAY_MUHURAT to "ਨਵੇਂ ਕੰਮ ਅਤੇ ਯਾਤਰਾ ਲਈ ਸ਼ੁਭ ਸਮਾਂ",
                PanchangTimingKind.AMRIT_KAAL to "ਨਕਸ਼ਤਰ ਅਧਾਰਤ ਅਤਿ ਸ਼ੁਭ ਅੰਮ੍ਰਿਤ ਵੇਲਾ",
                PanchangTimingKind.GODHULI_MUHURAT to "ਸ਼ਾਮ ਦੀ ਪੂਜਾ ਅਤੇ ਦੀਪਦਾਨ ਲਈ ਸ਼ੁਭ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "ਸ਼ਾਮ ਦੀ ਆਰਤੀ ਅਤੇ ਅਰਦਾਸ ਦਾ ਸਮਾਂ",
                PanchangTimingKind.NISHITA_MUHURAT to "ਅੱਧੀ ਰਾਤ ਸਿਮਰਨ ਅਤੇ ਨਾਮ ਜਾਪ ਲਈ ਉੱਤਮ",
                PanchangTimingKind.RAHU_KAAL to "ਨਵੇਂ ਸ਼ੁਭ ਕਾਰਜ ਸ਼ੁਰੂ ਕਰਨ ਤੋਂ ਬਚੋ",
                PanchangTimingKind.YAMAGANDA_KAAL to "ਮਹੱਤਵਪੂਰਨ ਯਾਤਰਾ ਅਤੇ ਸ਼ੁਰੂਆਤ ਟਾਲੋ",
                PanchangTimingKind.GULIKA_KAAL to "ਨਵੇਂ ਫੈਸਲਿਆਂ ਵਿੱਚ ਸਾਵਧਾਨੀ ਵਰਤੋ",
                PanchangTimingKind.DUR_MUHURAT to "ਅਸ਼ੁਭ ਮੁਹੂਰਤ — ਸ਼ੁਭ ਸ਼ੁਰੂਆਤ ਮੁਲਤਵੀ ਕਰੋ",
                PanchangTimingKind.VARJYAM to "ਵਰਜਿਤ ਸਮਾਂ — ਨਵੇਂ ਸ਼ੁਭ ਕਾਰਜ ਨਾ ਕਰੋ"
            )
            c in setOf("ur", "ks", "sd") -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "مراقبہ، یوگا اور صبح کی عبادت کے لیے بہترین وقت",
                PanchangTimingKind.PRATAH_SANDHYA to "صبح صادق کی دعا اور سورج کو ارغیہ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "تمام نیک کاموں کے لیے دوپہر کا مبارک وقت",
                PanchangTimingKind.VIJAY_MUHURAT to "نئے منصوبوں اور سفر کے لیے سازگار وقت",
                PanchangTimingKind.AMRIT_KAAL to "نکشتر پر مبنی نہایت بابرکت امرت کال",
                PanchangTimingKind.GODHULI_MUHURAT to "شام کی پوجا اور چراغ روشن کرنے کے لیے مبارک",
                PanchangTimingKind.SAYAHNA_SANDHYA to "شام کی آرتی اور دعا کا وقت",
                PanchangTimingKind.NISHITA_MUHURAT to "نصف شب کے مراقبے اور منتر جاپ کے لیے خاص",
                PanchangTimingKind.RAHU_KAAL to "نئے مبارک کام شروع کرنے سے پرہیز کریں",
                PanchangTimingKind.YAMAGANDA_KAAL to "اہم سفر اور نئے آغاز سے بچیں",
                PanchangTimingKind.GULIKA_KAAL to "نئے معاہدوں میں احتیاط برتیں",
                PanchangTimingKind.DUR_MUHURAT to "نامبارک گھڑی — نئے کام موخر کریں",
                PanchangTimingKind.VARJYAM to "نکشتر ممنوع وقت — نیک آغاز سے بچیں"
            )
            c == "sat" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ᱫᱷᱭᱟᱱ, ᱡᱳᱜᱽ ᱟᱨ ᱥᱮᱛᱟᱜ ᱥᱟᱫᱷᱱᱟ ᱞᱟᱹᱜᱤᱫ ᱥᱚᱨᱮᱥ",
                PanchangTimingKind.PRATAH_SANDHYA to "ᱥᱮᱛᱟᱜ ᱵᱚᱸᱜᱟ ᱵᱩᱨᱩ ᱟᱨ ᱥᱤᱧ ᱪᱟᱸᱫᱚ ᱥᱮᱵᱟ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ᱡᱚᱛᱚ ᱱᱟᱯᱟᱭ ᱠᱟᱹᱢᱤ ᱞᱟᱹᱜᱤᱫ ᱛᱤᱠᱤᱱ ᱥᱩᱵᱷ ᱚᱠᱛᱚ",
                PanchangTimingKind.VIJAY_MUHURAT to "ᱱᱟᱣᱟ ᱠᱟᱹᱢᱤ ᱟᱨ ᱥᱟᱸᱜᱷᱟᱨ ᱞᱟᱹᱜᱤᱫ ᱱᱟᱯᱟᱭ",
                PanchangTimingKind.AMRIT_KAAL to "ᱱᱚᱠᱷᱭᱚᱛᱨᱚ ᱞᱮᱠᱟᱛᱮ ᱟᱹᱰᱤ ᱱᱟᱯᱟᱭ ᱚᱢᱨᱤᱛ ᱚᱠᱛᱚ",
                PanchangTimingKind.GODHULI_MUHURAT to "ᱟᱹᱭᱩᱵ ᱫᱤᱭᱟᱹ ᱡᱩᱞ ᱟᱨ ᱯᱩᱡᱟᱹ ᱞᱟᱹᱜᱤᱫ ᱥᱩᱵᱷ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "ᱟᱹᱭᱩᱵ ᱵᱚᱸᱜᱟ ᱵᱩᱨᱩ ᱚᱠᱛᱚ",
                PanchangTimingKind.NISHITA_MUHURAT to "ᱛᱟᱞᱟ ᱧᱤᱫᱟᱹ ᱫᱷᱭᱟᱱ ᱞᱟᱹᱜᱤᱫ ᱥᱚᱨᱮᱥ",
                PanchangTimingKind.RAHU_KAAL to "ᱱᱟᱣᱟ ᱥᱩᱵᱷ ᱠᱟᱹᱢᱤ ᱮᱦᱚᱵ ᱟᱞᱚᱯᱮ",
                PanchangTimingKind.YAMAGANDA_KAAL to "ᱞᱟᱹᱠᱛᱤᱭᱟᱱ ᱥᱟᱸᱜᱷᱟᱨ ᱟᱨ ᱮᱦᱚᱵ ᱵᱟᱹᱜᱤᱭᱟᱜ ᱢᱮ",
                PanchangTimingKind.GULIKA_KAAL to "ᱱᱟᱣᱟ ᱠᱟᱹᱢᱤ ᱨᱮ ᱥᱚᱛᱚᱨᱠᱚ ᱛᱟᱦᱮᱸᱱ ᱢᱮ",
                PanchangTimingKind.DUR_MUHURAT to "ᱚᱥᱩᱵᱷ ᱚᱠᱛᱚ — ᱱᱟᱣᱟ ᱠᱟᱹᱢᱤ ᱛᱷᱩᱠᱟᱹᱢ ᱢᱮ",
                PanchangTimingKind.VARJYAM to "ᱱᱚᱠᱷᱭᱚᱛᱨᱚ ᱵᱚᱨᱡᱚᱢ ᱚᱠᱛᱚ — ᱱᱟᱣᱟ ᱮᱦᱚᱵ ᱵᱟᱝ"
            )
            c == "mni" -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "ꯙ꯭ꯌꯥꯟ, ꯌꯣꯒ ꯑꯃꯁꯨꯡ ꯑꯌꯨꯛꯀꯤ ꯂꯥꯏꯅꯤꯡꯒꯤꯗꯃꯛ ꯈ꯭ꯋꯥꯏꯗꯒꯤ ꯐꯕ",
                PanchangTimingKind.PRATAH_SANDHYA to "ꯑꯌꯨꯛꯀꯤ ꯁꯟꯙ꯭ꯌꯥ ꯑꯃꯁꯨꯡ ꯅꯨꯃꯤꯠ ꯈꯨꯔꯨꯝꯕ",
                PanchangTimingKind.ABHIJIT_MUHURAT to "ꯑꯐꯕ ꯊꯕꯛ ꯄꯨꯝꯅꯃꯛꯀꯤ ꯅꯨꯡꯊꯤꯜꯒꯤ ꯃꯨꯍꯨꯔꯇ",
                PanchangTimingKind.VIJAY_MUHURAT to "ꯑꯅꯧꯕ ꯊꯕꯛ ꯑꯃꯁꯨꯡ ꯈꯣꯡꯆꯠꯀꯤꯗꯃꯛ ꯑꯐꯕ",
                PanchangTimingKind.AMRIT_KAAL to "ꯅꯛꯁꯇ꯭ꯔ ꯌꯨꯝꯐꯝ ꯑꯣꯏꯕ ꯑꯃ꯭ꯔꯤꯠ ꯃꯇꯝ",
                PanchangTimingKind.GODHULI_MUHURAT to "ꯅꯨꯃꯤꯗꯥꯡ ꯊꯥꯎꯃꯩ ꯊꯥꯟꯕ ꯑꯃꯁꯨꯡ ꯄꯨꯖꯥꯒꯤ ꯑꯐꯕ ꯃꯇꯝ",
                PanchangTimingKind.SAYAHNA_SANDHYA to "ꯅꯨꯃꯤꯗꯥꯡ ꯑꯥꯔꯇꯤ ꯑꯃꯁꯨꯡ ꯊꯧꯅꯤꯖꯕ",
                PanchangTimingKind.NISHITA_MUHURAT to "ꯑꯍꯤꯡ ꯅꯣꯡꯌꯥꯏ ꯙ꯭ꯌꯥꯟ ꯑꯃꯁꯨꯡ ꯃꯟꯇ꯭ꯔ ꯖꯞ",
                PanchangTimingKind.RAHU_KAAL to "ꯑꯅꯧꯕ ꯑꯐꯕ ꯊꯕꯛ ꯍꯧꯕ ꯂꯦꯞꯄꯤꯌꯨ",
                PanchangTimingKind.YAMAGANDA_KAAL to "ꯃꯔꯨꯑꯣꯏꯕ ꯈꯣꯡꯆꯠ ꯑꯃꯁꯨꯡ ꯍꯧꯗꯣꯛꯄ ꯉꯥꯛꯊꯣꯛꯎ",
                PanchangTimingKind.GULIKA_KAAL to "ꯑꯅꯧꯕ ꯋꯥꯔꯦꯞꯁꯤꯡꯗ ꯆꯦꯛꯁꯤꯟꯅ ꯂꯩꯌꯨ",
                PanchangTimingKind.DUR_MUHURAT to "ꯐꯠꯇꯕ ꯃꯇꯝ — ꯑꯐꯕ ꯊꯕꯛ ꯌꯥꯡꯁꯤꯟꯅ ꯍꯧꯗꯣꯛꯀꯅꯨ",
                PanchangTimingKind.VARJYAM to "ꯅꯛꯁꯇ꯭ꯔ ꯕꯔꯖ꯭ꯌ ꯃꯇꯝ — ꯑꯅꯧꯕ ꯍꯧꯕ ꯉꯥꯛꯊꯣꯛꯎ"
            )
            else -> mapOf(
                PanchangTimingKind.BRAHMA_MUHURTA to "Best pre-dawn window for meditation, yoga & study",
                PanchangTimingKind.PRATAH_SANDHYA to "Sacred morning twilight for prayer & Surya Arghya",
                PanchangTimingKind.ABHIJIT_MUHURAT to "Midday victorious window auspicious for key tasks",
                PanchangTimingKind.VIJAY_MUHURAT to "Favorable afternoon window for initiatives & travel",
                PanchangTimingKind.AMRIT_KAAL to "Nakshatra-derived nectar window of high auspiciousness",
                PanchangTimingKind.GODHULI_MUHURAT to "Sacred dusk window for evening puja & lamp lighting",
                PanchangTimingKind.SAYAHNA_SANDHYA to "Evening twilight window for Aarti & devotion",
                PanchangTimingKind.NISHITA_MUHURAT to "Sacred midnight window for deep contemplation",
                PanchangTimingKind.RAHU_KAAL to "Avoid starting new auspicious ventures",
                PanchangTimingKind.YAMAGANDA_KAAL to "Avoid major launches & important departures",
                PanchangTimingKind.GULIKA_KAAL to "Exercise mindfulness with new commitments",
                PanchangTimingKind.DUR_MUHURAT to "Inauspicious daytime Muhurta — defer new starts",
                PanchangTimingKind.VARJYAM to "Nakshatra Tyajya window — avoid auspicious beginnings"
            )
        }
        return table[kind] ?: ""
    }

    fun labelsFor(code: String): TraditionalPanchangLabels {
        val c = code.lowercase()
        val hi = TraditionalPanchangLabels(
            traditionalTitle = "पारंपरिक भारतीय पंचांग",
            patraSubtitle = "पंचांग पत्र · तिथि, वार, नक्षत्र, योग, करण एवं मुहूर्त",
            fiveLimbsTitle = "पंचांग के पाँच अंग",
            varaLabel = "वार",
            ayanaLabel = "अयन",
            rituLabel = "ऋतु",
            moonSignLabel = "चंद्र राशि",
            sunSignLabel = "सूर्य राशि",
            solarNoonLabel = "मध्याह्न",
            dayLengthLabel = "दिनमान",
            auspiciousSectionTitle = "शुभ मुहूर्त एवं अनुकूल समय",
            inauspiciousSectionTitle = "अशुभ काल (वर्ज्य समय)",
            shubhBadge = "शुभ",
            ashubhBadge = "अशुभ",
            uptoLabel = "तक",
            padaLabel = "चरण",
            udayaSunriseLabel = "उदया सूर्योदय",
            liveMomentLabel = "तात्कालिक समय",
            prevDayLabel = "पिछला दिन",
            nextDayLabel = "अगला दिन",
            openFullViewLabel = "पारंपरिक पंचांग देखें",
            copyPatraLabel = "पंचांग कॉपी करें"
        )
        return when (c) {
            "hi", "mai", "doi", "brx" -> hi
            "mr", "kok" -> hi.copy(
                traditionalTitle = "पारंपरिक भारतीय पंचांग",
                patraSubtitle = "तिथी, वार, नक्षत्र, योग, करण आणि शुभ मुहूर्त",
                fiveLimbsTitle = "पंचांगाची पाच अंगे",
                auspiciousSectionTitle = "शुभ मुहूर्त व अनुकूल वेळा",
                inauspiciousSectionTitle = "अशुभ काळ (टाळावयाच्या वेळा)",
                uptoLabel = "पर्यंत",
                prevDayLabel = "मागील दिवस",
                nextDayLabel = "पुढील दिवस",
                openFullViewLabel = "पारंपरिक पंचांग पहा",
                copyPatraLabel = "पंचांग कॉपी करा"
            )
            "ne" -> hi.copy(
                traditionalTitle = "परम्परागत भारतीय पञ्चाङ्ग",
                patraSubtitle = "तिथि, वार, नक्षत्र, योग, करण र शुभ मुहूर्त",
                fiveLimbsTitle = "पञ्चाङ्गका पाँच अङ्ग",
                auspiciousSectionTitle = "शुभ मुहूर्त र अनुकूल समय",
                inauspiciousSectionTitle = "अशुभ काल (वर्जित समय)",
                prevDayLabel = "अघिल्लो दिन",
                nextDayLabel = "अर्को दिन",
                openFullViewLabel = "पञ्चाङ्ग हेर्नुहोस्",
                copyPatraLabel = "पञ्चाङ्ग प्रतिलिपि"
            )
            "sa" -> hi.copy(
                traditionalTitle = "पारम्परिकं भारतीयं पञ्चाङ्गम्",
                patraSubtitle = "तिथिः · वासरः · नक्षत्रम् · योगः · करणम् · मुहूर्ताः",
                fiveLimbsTitle = "पञ्चाङ्गस्य पञ्च अङ्गानि",
                varaLabel = "वासरः",
                ayanaLabel = "अयनम्",
                rituLabel = "ऋतुः",
                moonSignLabel = "चन्द्रराशिः",
                sunSignLabel = "सूर्यराशिः",
                solarNoonLabel = "मध्याह्नः",
                dayLengthLabel = "दिनमानम्",
                auspiciousSectionTitle = "शुभमुहूर्ताः",
                inauspiciousSectionTitle = "अशुभकालाः (वर्ज्याः)",
                shubhBadge = "शुभम्",
                ashubhBadge = "वर्ज्यम्",
                uptoLabel = "पर्यन्तम्",
                padaLabel = "पादः",
                openFullViewLabel = "संपूर्ण पञ्चाङ्गम्",
                copyPatraLabel = "प्रतिलिपिः"
            )
            "or" -> TraditionalPanchangLabels(
                traditionalTitle = "ପାରମ୍ପରିକ ଭାରତୀୟ ପାଞ୍ଜି",
                patraSubtitle = "ତିଥି, ବାର, ନକ୍ଷତ୍ର, ଯୋଗ, କରଣ ଓ ଶୁଭ ମୁହୂର୍ତ୍ତ",
                fiveLimbsTitle = "ପଞ୍ଚାଙ୍ଗର ପାଞ୍ଚ ଅଙ୍ଗ",
                varaLabel = "ବାର",
                ayanaLabel = "ଅୟନ",
                rituLabel = "ଋତୁ",
                moonSignLabel = "ଚନ୍ଦ୍ର ରାଶି",
                sunSignLabel = "ସୂର୍ଯ୍ୟ ରାଶି",
                solarNoonLabel = "ମଧ୍ୟାହ୍ନ",
                dayLengthLabel = "ଦିନମାନ",
                auspiciousSectionTitle = "ଶୁଭ ମୁହୂର୍ତ୍ତ ଓ ଅନୁକୂଳ ବେଳା",
                inauspiciousSectionTitle = "ଅଶୁଭ କାଳ (ବର୍ଜ୍ୟ ସମୟ)",
                shubhBadge = "ଶୁଭ",
                ashubhBadge = "ଅଶୁଭ",
                uptoLabel = "ପର୍ଯ୍ୟନ୍ତ",
                padaLabel = "ପାଦ",
                udayaSunriseLabel = "ଉଦୟା ସୂର୍ଯ୍ୟୋଦୟ",
                liveMomentLabel = "ତାৎକାଳିକ ସମୟ",
                prevDayLabel = "ପୂର୍ବ ଦିନ",
                nextDayLabel = "ପର ଦିନ",
                openFullViewLabel = "ପାରମ୍ପରିକ ପାଞ୍ଜି ଦେଖନ୍ତୁ",
                copyPatraLabel = "ପାଞ୍ଜି କପି କରନ୍ତୁ"
            )
            "bn" -> TraditionalPanchangLabels(
                traditionalTitle = "ঐতিহ্যবাহী ভারতীয় পঞ্জিকা",
                patraSubtitle = "তিথি, বার, নক্ষত্র, যোগ, করণ ও শুভ মুহূর্ত",
                fiveLimbsTitle = "পঞ্চাঙ্গের পাঁচ অঙ্গ",
                varaLabel = "বার",
                ayanaLabel = "অয়ন",
                rituLabel = "ঋতু",
                moonSignLabel = "চন্দ্র রাশি",
                sunSignLabel = "সূর্য রাশি",
                solarNoonLabel = "মধ্যাহ্ন",
                dayLengthLabel = "দিনমান",
                auspiciousSectionTitle = "শুভ মুহূর্ত ও অনুকূল সময়",
                inauspiciousSectionTitle = "অশুভ কাল (বর্জ্য সময়)",
                shubhBadge = "শুভ",
                ashubhBadge = "অশুভ",
                uptoLabel = "পর্যন্ত",
                padaLabel = "পাদ",
                udayaSunriseLabel = "উদয়া সূর্যোদয়",
                liveMomentLabel = "তাৎক্ষণিক সময়",
                prevDayLabel = "আগের দিন",
                nextDayLabel = "পরের দিন",
                openFullViewLabel = "সম্পূর্ণ পঞ্জিকা দেখুন",
                copyPatraLabel = "পঞ্জিকা কপি করুন"
            )
            "as" -> TraditionalPanchangLabels(
                traditionalTitle = "পৰম্পৰাগত ভাৰতীয় পঞ্জিকা",
                patraSubtitle = "তিথি, বাৰ, নক্ষত্ৰ, যোগ, কৰণ আৰু শুভ মুহূৰ্ত",
                fiveLimbsTitle = "পঞ্চাঙ্গৰ পাঁচ অংগ",
                varaLabel = "বাৰ",
                ayanaLabel = "অয়ন",
                rituLabel = "ঋতু",
                moonSignLabel = "চন্দ্ৰ ৰাশি",
                sunSignLabel = "সূৰ্য ৰাশি",
                solarNoonLabel = "মধ্যাহ্ন",
                dayLengthLabel = "দিনমান",
                auspiciousSectionTitle = "শুভ মুহূৰ্ত আৰু অনুকূল সময়",
                inauspiciousSectionTitle = "অশুভ কাল (বৰ্জ্য সময়)",
                shubhBadge = "শুভ",
                ashubhBadge = "অশুভ",
                uptoLabel = "পৰ্যন্ত",
                padaLabel = "পাদ",
                udayaSunriseLabel = "উদয়া সূৰ্যোদয়",
                liveMomentLabel = "তাৎক্ষণিক সময়",
                prevDayLabel = "আগৰ দিন",
                nextDayLabel = "পিছৰ দিন",
                openFullViewLabel = "পৰম্পৰাগত পঞ্জিকা চাওক",
                copyPatraLabel = "পঞ্জিকা কপি কৰক"
            )
            "te" -> TraditionalPanchangLabels(
                traditionalTitle = "సంప్రదాయ భారతీయ పంచాంగం",
                patraSubtitle = "తిథి, వారం, నక్షత్రం, యోగం, కరణం & శుభ సమయాలు",
                fiveLimbsTitle = "పంచాంగ ఐదు అంగాలు",
                varaLabel = "వారం",
                ayanaLabel = "అయనం",
                rituLabel = "ఋతువు",
                moonSignLabel = "చంద్ర రాశి",
                sunSignLabel = "సూర్య రాశి",
                solarNoonLabel = "మధ్యాహ్నం",
                dayLengthLabel = "దినమానం",
                auspiciousSectionTitle = "శుభ ముహూర్తాలు & అనుకూల సమయాలు",
                inauspiciousSectionTitle = "అశుభ కాలాలు (వర్జ్య సమయాలు)",
                shubhBadge = "శుభం",
                ashubhBadge = "అశుభం",
                uptoLabel = "వరకు",
                padaLabel = "పాదం",
                udayaSunriseLabel = "ఉదయ సూర్యోదయం",
                liveMomentLabel = "ప్రస్తుత క్షణం",
                prevDayLabel = "మునుపటి రోజు",
                nextDayLabel = "తదుపరి రోజు",
                openFullViewLabel = "సంప్రదాయ పంచాంగం",
                copyPatraLabel = "పంచాంగం కాపీ"
            )
            "ta" -> TraditionalPanchangLabels(
                traditionalTitle = "பாரம்பரிய இந்திய பஞ்சாங்கம்",
                patraSubtitle = "திதி, வாரம், நட்சத்திரம், யோகம், கரணம் & நல்ல நேரம்",
                fiveLimbsTitle = "பஞ்சாங்கத்தின் ஐந்து அங்கங்கள்",
                varaLabel = "கிழமை",
                ayanaLabel = "அயனம்",
                rituLabel = "பருவம்",
                moonSignLabel = "ராசி (சந்திரன்)",
                sunSignLabel = "சூரிய ராசி",
                solarNoonLabel = "மதிய உச்சி",
                dayLengthLabel = "பகல் நேரம்",
                auspiciousSectionTitle = "சுப முகூர்த்தம் & நல்ல நேரங்கள்",
                inauspiciousSectionTitle = "அசுப காலங்கள் (தவிர்க்க வேண்டியவை)",
                shubhBadge = "சுபம்",
                ashubhBadge = "அசுபம்",
                uptoLabel = "வரை",
                padaLabel = "பாதம்",
                udayaSunriseLabel = "உதய சூரியன்",
                liveMomentLabel = "தற்போதைய நேரம்",
                prevDayLabel = "முந்தைய நாள்",
                nextDayLabel = "அடுத்த நாள்",
                openFullViewLabel = "முழு பஞ்சாங்கம்",
                copyPatraLabel = "பஞ்சாங்கம் நகலெடு"
            )
            "kn" -> TraditionalPanchangLabels(
                traditionalTitle = "ಸಾಂಪ್ರದಾಯಿಕ ಭಾರತೀಯ ಪಂಚಾಂಗ",
                patraSubtitle = "ತಿಥಿ, ವಾರ, ನಕ್ಷತ್ರ, ಯೋಗ, ಕರಣ ಮತ್ತು ಶುಭ ಸಮಯಗಳು",
                fiveLimbsTitle = "ಪಂಚಾಂಗದ ಐದು ಅಂಗಗಳು",
                varaLabel = "ವಾರ",
                ayanaLabel = "ಅಯನ",
                rituLabel = "ಋತು",
                moonSignLabel = "ಚಂದ್ರ ರಾಶಿ",
                sunSignLabel = "ಸೂರ್ಯ ರಾಶಿ",
                solarNoonLabel = "ಮಧ್ಯಾಹ್ನ",
                dayLengthLabel = "ದಿನಮಾನ",
                auspiciousSectionTitle = "ಶುಭ ಮುಹೂರ್ತ ಮತ್ತು ಅನುಕೂಲ ಸಮಯ",
                inauspiciousSectionTitle = "ಅಶುಭ ಕಾಲಗಳು (ವರ್ಜ್ಯ ಸಮಯ)",
                shubhBadge = "ಶುಭ",
                ashubhBadge = "ಅಶುಭ",
                uptoLabel = "ವರೆಗೆ",
                padaLabel = "ಪಾದ",
                udayaSunriseLabel = "ಉದಯ ಸೂರ್ಯೋದಯ",
                liveMomentLabel = "ಪ್ರಸ್ತುತ ಸಮಯ",
                prevDayLabel = "ಹಿಂದಿನ ದಿನ",
                nextDayLabel = "ಮುಂದಿನ ದಿನ",
                openFullViewLabel = "ಸಾಂಪ್ರದಾಯಿಕ ಪಂಚಾಂಗ",
                copyPatraLabel = "ಪಂಚಾಂಗ ನಕಲಿಸಿ"
            )
            "ml" -> TraditionalPanchangLabels(
                traditionalTitle = "പരമ്പരാഗത ഭാരതീയ പഞ്ചാംഗം",
                patraSubtitle = "തിഥി, വാരം, നക്ഷത്രം, യോഗം, കരണം & ശുഭമുഹൂർത്തങ്ങൾ",
                fiveLimbsTitle = "പഞ്ചാംഗത്തിന്റെ അഞ്ച് അംഗങ്ങൾ",
                varaLabel = "ആഴ്ച",
                ayanaLabel = "അയനം",
                rituLabel = "ഋതു",
                moonSignLabel = "ചന്ദ്രരാശി",
                sunSignLabel = "സൂര്യരാശി",
                solarNoonLabel = "മധ്യാഹ്നം",
                dayLengthLabel = "പകൽ ദൈർഘ്യം",
                auspiciousSectionTitle = "ശുഭമുഹൂർത്തങ്ങളും നല്ല സമയവും",
                inauspiciousSectionTitle = "അശുഭ കാലങ്ങൾ (ഒഴിവാക്കേണ്ടവ)",
                shubhBadge = "ശുഭം",
                ashubhBadge = "അശുഭം",
                uptoLabel = "വരെ",
                padaLabel = "പാദം",
                udayaSunriseLabel = "ഉദയ സൂര്യോദയം",
                liveMomentLabel = "തത്സമയ നിമിഷം",
                prevDayLabel = "മുൻ ദിവസം",
                nextDayLabel = "അടുത്ത ദിവസം",
                openFullViewLabel = "പൂർണ്ണ പഞ്ചാംഗം",
                copyPatraLabel = "പഞ്ചാംഗം പകർത്തുക"
            )
            "gu" -> TraditionalPanchangLabels(
                traditionalTitle = "પરંપરાગત ભારતીય પંચાંગ",
                patraSubtitle = "તિથિ, વાર, નક્ષત્ર, યોગ, કરણ અને શુભ મુહૂર્ત",
                fiveLimbsTitle = "પંચાંગના પાંચ અંગો",
                varaLabel = "વાર",
                ayanaLabel = "અયન",
                rituLabel = "ઋતુ",
                moonSignLabel = "ચંદ્ર રાશિ",
                sunSignLabel = "સૂર્ય રાશિ",
                solarNoonLabel = "મધ્યાહ્ન",
                dayLengthLabel = "દિનમાન",
                auspiciousSectionTitle = "શુભ મુહૂર્ત અને અનુકૂળ સમય",
                inauspiciousSectionTitle = "અશુભ કાળ (વર્જ્ય સમય)",
                shubhBadge = "શુભ",
                ashubhBadge = "અશુભ",
                uptoLabel = "સુધી",
                padaLabel = "ચરણ",
                udayaSunriseLabel = "ઉદયા સૂર્યોદય",
                liveMomentLabel = "તાત્કાલિક સમય",
                prevDayLabel = "પાછલો દિવસ",
                nextDayLabel = "આગલો દિવસ",
                openFullViewLabel = "પરંપરાગત પંચાંગ જુઓ",
                copyPatraLabel = "પંચાંગ કોપી કરો"
            )
            "pa" -> TraditionalPanchangLabels(
                traditionalTitle = "ਰਵਾਇਤੀ ਭਾਰਤੀ ਪੰਚਾਂਗ",
                patraSubtitle = "ਤਿਥੀ, ਵਾਰ, ਨਕਸ਼ਤਰ, ਯੋਗ, ਕਰਣ ਅਤੇ ਸ਼ੁਭ ਮੁਹੂਰਤ",
                fiveLimbsTitle = "ਪੰਚਾਂਗ ਦੇ ਪੰਜ ਅੰਗ",
                varaLabel = "ਵਾਰ",
                ayanaLabel = "ਅਯਨ",
                rituLabel = "ਰੁੱਤ",
                moonSignLabel = "ਚੰਦਰ ਰਾਸ਼ੀ",
                sunSignLabel = "ਸੂਰਜ ਰਾਸ਼ੀ",
                solarNoonLabel = "ਦੁਪਹਿਰ",
                dayLengthLabel = "ਦਿਨ ਦੀ ਲੰਬਾਈ",
                auspiciousSectionTitle = "ਸ਼ੁਭ ਮੁਹੂਰਤ ਅਤੇ ਅਨੁਕੂਲ ਸਮਾਂ",
                inauspiciousSectionTitle = "ਅਸ਼ੁਭ ਕਾਲ (ਵਰਜਿਤ ਸਮਾਂ)",
                shubhBadge = "ਸ਼ੁਭ",
                ashubhBadge = "ਅਸ਼ੁਭ",
                uptoLabel = "ਤੱਕ",
                padaLabel = "ਚਰਨ",
                udayaSunriseLabel = "ਉਦੈ ਸੂਰਜ",
                liveMomentLabel = "ਮੌਜੂਦਾ ਸਮਾਂ",
                prevDayLabel = "ਪਿਛਲਾ ਦਿਨ",
                nextDayLabel = "ਅਗਲਾ ਦਿਨ",
                openFullViewLabel = "ਰਵਾਇਤੀ ਪੰਚਾਂਗ ਦੇਖੋ",
                copyPatraLabel = "ਪੰਚਾਂਗ ਕਾਪੀ ਕਰੋ"
            )
            "ur", "ks", "sd" -> TraditionalPanchangLabels(
                traditionalTitle = "روایتی بھارتی پنچانگ",
                patraSubtitle = "تتھی، وار، نکشتر، یوگ، کرن اور مبارک اوقات",
                fiveLimbsTitle = "پنچانگ کے پانچ اجزاء",
                varaLabel = "دن",
                ayanaLabel = "این",
                rituLabel = "موسم",
                moonSignLabel = "چندر راشی",
                sunSignLabel = "سوریہ راشی",
                solarNoonLabel = "دوپہر",
                dayLengthLabel = "دن کی لمبائی",
                auspiciousSectionTitle = "مبارک اوقات (شبھ مہورت)",
                inauspiciousSectionTitle = "ممنوع اوقات (اشبھ کال)",
                shubhBadge = "مبارک",
                ashubhBadge = "پرہیز",
                uptoLabel = "تک",
                padaLabel = "پاد",
                udayaSunriseLabel = "طلوع آفتاب",
                liveMomentLabel = "موجودہ وقت",
                prevDayLabel = "پچھلا دن",
                nextDayLabel = "اگلا دن",
                openFullViewLabel = "مکمل پنچانگ دیکھیں",
                copyPatraLabel = "پنچانگ کاپی کریں"
            )
            "sat" -> TraditionalPanchangLabels(
                traditionalTitle = "ᱥᱮᱫᱟᱭ ᱵᱷᱟᱨᱚᱛᱤᱭᱚ ᱯᱟᱸᱡᱤᱠᱟ",
                patraSubtitle = "ᱛᱤᱛᱷᱤ, ᱢᱟᱦᱟ, ᱱᱚᱠᱷᱭᱚᱛᱨᱚ, ᱡᱚᱜᱽ, ᱠᱚᱨᱚᱱ ᱟᱨ ᱥᱩᱵᱷ ᱚᱠᱛᱚ",
                fiveLimbsTitle = "ᱯᱚᱸᱪᱟᱝ ᱨᱮᱱᱟᱜ ᱢᱚᱬᱮ ᱦᱟᱹᱴᱤᱧ",
                varaLabel = "ᱢᱟᱦᱟ",
                ayanaLabel = "ᱚᱭᱚᱱ",
                rituLabel = "ᱨᱤᱛᱩ",
                moonSignLabel = "ᱪᱟᱸᱫᱚ ᱨᱟᱥᱤ",
                sunSignLabel = "ᱥᱤᱧ ᱪᱟᱸᱫᱚ ᱨᱟᱥᱤ",
                solarNoonLabel = "ᱛᱤᱠᱤᱱ",
                dayLengthLabel = "ᱥᱤᱧ ᱡᱤᱞᱤᱧ",
                auspiciousSectionTitle = "ᱥᱩᱵᱷ ᱢᱩᱦᱩᱨᱛᱚ ᱟᱨ ᱱᱟᱯᱟᱭ ᱚᱠᱛᱚ",
                inauspiciousSectionTitle = "ᱚᱥᱩᱵᱷ ᱚᱠᱛᱚ",
                shubhBadge = "ᱥᱩᱵᱷ",
                ashubhBadge = "ᱵᱚᱨᱡᱚᱢ",
                uptoLabel = "ᱦᱟᱹᱵᱤᱡ",
                padaLabel = "ᱯᱟᱫᱽ",
                udayaSunriseLabel = "ᱥᱤᱧ ᱨᱟᱠᱟᱵ",
                liveMomentLabel = "ᱱᱤᱛᱚᱜ ᱚᱠᱛᱚ",
                prevDayLabel = "ᱢᱟᱲᱟᱝ ᱢᱟᱦᱟ",
                nextDayLabel = "ᱛᱟᱭᱚᱢ ᱢᱟᱦᱟ",
                openFullViewLabel = "ᱯᱩᱨᱟᱹ ᱯᱟᱸᱡᱤᱠᱟ ᱧᱮᱞ",
                copyPatraLabel = "ᱯᱟᱸᱡᱤᱠᱟ ᱠᱚᱯᱤ"
            )
            "mni" -> TraditionalPanchangLabels(
                traditionalTitle = "ꯆꯠꯅꯕꯤ ꯚꯥꯔꯠ ꯄꯟꯆꯥꯡ",
                patraSubtitle = "ꯇꯤꯊꯤ, ꯅꯨꯃꯤꯠ, ꯅꯛꯁꯇ꯭ꯔ, ꯌꯣꯒ, ꯀꯔꯟ ꯑꯃꯁꯨꯡ ꯑꯐꯕ ꯃꯇꯝ",
                fiveLimbsTitle = "ꯄꯟꯆꯥꯡꯒꯤ ꯃꯉꯥ ꯁꯔꯨꯛ",
                varaLabel = "ꯅꯨꯃꯤꯠ",
                ayanaLabel = "ꯑꯌꯟ",
                rituLabel = "ꯔꯤꯇꯨ",
                moonSignLabel = "ꯊꯥ ꯔꯥꯁꯤ",
                sunSignLabel = "ꯅꯨꯃꯤꯠ ꯔꯥꯁꯤ",
                solarNoonLabel = "ꯅꯨꯃꯤꯠ ꯌꯨꯡꯕ",
                dayLengthLabel = "ꯅꯨꯃꯤꯠ ꯁꯥꯡꯕ",
                auspiciousSectionTitle = "ꯑꯐꯕ ꯃꯨꯍꯨꯔꯇ ꯃꯇꯝꯁꯤꯡ",
                inauspiciousSectionTitle = "ꯉꯥꯛꯊꯣꯛꯀꯗꯕ ꯃꯇꯝꯁꯤꯡ",
                shubhBadge = "ꯑꯐꯕ",
                ashubhBadge = "ꯉꯥꯛꯊꯣꯛꯎ",
                uptoLabel = "ꯐꯥꯎꯕ",
                padaLabel = "ꯄꯥꯗ",
                udayaSunriseLabel = "ꯅꯨꯃꯤꯠ ꯊꯣꯛꯄ",
                liveMomentLabel = "ꯍꯧꯖꯤꯛ ꯃꯇꯝ",
                prevDayLabel = "ꯃꯃꯥꯡ ꯅꯨꯃꯤꯠ",
                nextDayLabel = "ꯃꯊꯪ ꯅꯨꯃꯤꯠ",
                openFullViewLabel = "ꯄꯨꯝꯅꯃꯛ ꯄꯟꯆꯥꯡ",
                copyPatraLabel = "ꯄꯟꯆꯥꯡ ꯀꯣꯄꯤ"
            )
            else -> TraditionalPanchangLabels(
                traditionalTitle = "Traditional Indian Panchang",
                patraSubtitle = "Panchang Patra · Tithi, Vara, Nakshatra, Yoga, Karana & Muhurta",
                fiveLimbsTitle = "Panchanga — Five Sacred Limbs",
                varaLabel = "Vara (Day)",
                ayanaLabel = "Ayana",
                rituLabel = "Ritu (Season)",
                moonSignLabel = "Chandra Rashi",
                sunSignLabel = "Surya Rashi",
                solarNoonLabel = "Madhyahna",
                dayLengthLabel = "Day Length",
                auspiciousSectionTitle = "Shubh Muhurat (Auspicious Timings)",
                inauspiciousSectionTitle = "Ashubh Kaal (Inauspicious Timings)",
                shubhBadge = "Shubh",
                ashubhBadge = "Avoid",
                uptoLabel = "upto",
                padaLabel = "Pada",
                udayaSunriseLabel = "Udaya Sunrise",
                liveMomentLabel = "Live Moment",
                prevDayLabel = "Prev Day",
                nextDayLabel = "Next Day",
                openFullViewLabel = "Traditional Panchang",
                copyPatraLabel = "Copy Patra"
            )
        }
    }

    /**
     * Returns a localized traditional Moon Phase name for phaseIndex 0..7:
     * 0=New Moon (Amavasya), 1=Waxing Crescent, 2=First Quarter, 3=Waxing Gibbous,
     * 4=Full Moon (Purnima), 5=Waning Gibbous, 6=Last Quarter, 7=Waning Crescent.
     */
    fun moonPhaseName(languageCode: String, phaseIndex: Int): String {
        val idx = ((phaseIndex % 8) + 8) % 8
        val code = languageCode.trim().lowercase().substringBefore('-').substringBefore('_')
        return when (code) {
            "hi", "mr", "sa", "mai", "ne", "kok", "doi", "brx" -> listOf(
                "अमावस्या", "शुक्ल बालचंद्र", "शुक्ल अष्टमी",
                "शुक्ल वर्धमान चंद्र", "पूर्णिमा", "कृष्ण क्षयमान चंद्र",
                "कृष्ण अष्टमी", "कृष्ण बालचंद्र"
            )[idx]
            "ur", "ks", "sd" -> listOf(
                "اماوسیا (نیا چاند)", "ہلال (بڑھتا چاند)", "پہلی تہائی (شکل اشٹمی)",
                "بڑھتا ہوا چاند", "پورنماشی (پورا چاند)", "گھٹتا ہوا چاند",
                "آخری تہائی (کرشن اشٹمی)", "باریک ہلال (گھٹتا چاند)"
            )[idx]
            "sat" -> listOf(
                "ᱟᱢᱟᱵᱟᱥᱭᱟ (ᱱᱟᱣᱟ ᱪᱟᱸᱫᱚ)", "ᱥᱩᱠᱞᱚ ᱦᱟᱨᱟᱜ ᱪᱟᱸᱫᱚ", "ᱯᱩᱭᱞᱩ ᱟᱫᱷᱟ ᱪᱟᱸᱫᱚ",
                "ᱥᱩᱠᱞᱚ ᱯᱚᱠᱷᱭᱚ ᱪᱟᱸᱫᱚ", "ᱠᱩᱱᱟᱹᱢᱤ (ᱯᱩᱨᱟᱹ ᱪᱟᱸᱫᱚ)", "ᱠᱨᱤᱥᱱᱚ ᱯᱚᱠᱷᱭᱚ ᱪᱟᱸᱫᱚ",
                "ᱢᱩᱪᱟᱹᱫ ᱟᱫᱷᱟ ᱪᱟᱸᱫᱚ", "ᱠᱚᱢᱚᱜ ᱪᱟᱸᱫᱚ"
            )[idx]
            "mni" -> listOf(
                "ꯑꯃꯥꯕꯁ꯭ꯌꯥ (ꯑꯅꯧꯕ ꯊꯥ)", "ꯁꯨꯛꯂ ꯍꯦꯟꯒꯠꯂꯛꯄ ꯊꯥ", "ꯑꯍꯥꯟꯕ ꯇꯪꯈꯥꯏ ꯊꯥ",
                "ꯁꯨꯛꯂ ꯄꯛꯁ ꯊꯥ", "ꯄꯨꯔꯅꯤꯃꯥ (ꯃꯄꯨꯡ ꯊꯥ)", "ꯀ꯭ꯔꯤꯁ꯭ꯅ ꯄꯛꯁ ꯊꯥ",
                "ꯑꯔꯣꯏꯕ ꯇꯪꯈꯥꯏ ꯊꯥ", "ꯍꯟꯊꯔꯛꯄ ꯊꯥ"
            )[idx]
            "bn", "as" -> listOf(
                "অমাবস্যা", "শুক্ল দ্বিতীয়া-তৃতীয়া", "শুক্ল অষ্টমী",
                "শুক্ল পক্ষের উজ্জ্বল চাঁদ", "পূর্ণিমা", "কৃষ্ণ পক্ষের চাঁদ",
                "কৃষ্ণ অষ্টমী", "কৃষ্ণ ক্ষয়িষ্ণু চাঁদ"
            )[idx]
            "te" -> listOf(
                "అమావాస్య", "శుక్ల పక్ష బాలచంద్రుడు", "శుక్ల అష్టమి",
                "శుక్ల పక్ష చంద్రుడు", "పూర్ణిమ", "కృష్ణ పక్ష చంద్రుడు",
                "కృష్ణ అష్టమి", "క్షీణ చంద్రుడు"
            )[idx]
            "ta" -> listOf(
                "அமாவாசை", "வளர்பிறை பிறை", "வளர்பிறை அஷ்டமி",
                "வளர்பிறை நிலவு", "பௌர்ணமி", "தேய்பிறை நிலவு",
                "தேய்பிறை அஷ்டமி", "தேய்பிறை பிறை"
            )[idx]
            "gu" -> listOf(
                "અમાસ", "શુક્લ પક્ષ બીજનો ચંદ્ર", "શુક્લ આઠમ",
                "શુક્લ પક્ષ વધતો ચંદ્ર", "પૂનમ", "કૃષ્ણ પક્ષ ઘટતો ચંદ્ર",
                "કૃષ્ણ આઠમ", "ક્ષીણ ચંદ્ર"
            )[idx]
            "kn" -> listOf(
                "ಅಮಾವಾಸ್ಯೆ", "ಶುಕ್ಲ ಬಾಲಚಂದ್ರ", "ಶುಕ್ಲ ಅಷ್ಟಮಿ",
                "ಶುಕ್ಲ ಪಕ್ಷ ಚಂದ್ರ", "ಹುಣ್ಣಿಮೆ", "ಕೃಷ್ಣ ಪಕ್ಷ ಚಂದ್ರ",
                "ಕೃಷ್ಣ ಅಷ್ಟಮಿ", "ಕ್ಷೀಣ ಚಂದ್ರ"
            )[idx]
            "ml" -> listOf(
                "അമാവാസി (കറുത്തവാവ്)", "വളരും ചന്ദ്രക്കല", "ശുക്ല അഷ്ടമി",
                "വളരും പൂർണ്ണ ചന്ദ്രൻ", "പൗർണ്ണമി (വെളുത്തവാവ്)", "ക്ഷയിക്കും ചന്ദ്രൻ",
                "കൃഷ്ണ അഷ്ടമി", "ക്ഷയിക്കും ചന്ദ്രക്കല"
            )[idx]
            "or" -> listOf(
                "ଅମାବାସ୍ୟା", "ଶୁକ୍ଳ ବାଳଚନ୍ଦ୍ର", "ଶୁକ୍ଳ ଅଷ୍ଟମୀ",
                "ଶୁକ୍ଳ ପକ୍ଷ ବର୍ଦ୍ଧମାନ ଚନ୍ଦ୍ର", "ପୂର୍ଣ୍ଣିମା", "କୃଷ୍ଣ ପକ୍ଷ ଚନ୍ଦ୍ର",
                "କୃଷ୍ଣ ଅଷ୍ଟମୀ", "କ୍ଷୀଣ ଚନ୍ଦ୍ର"
            )[idx]
            "pa" -> listOf(
                "ਮੱਸਿਆ (Amavasya)", "ਵਧਦਾ ਚੰਨ", "ਸ਼ੁਕਲ ਅਸ਼ਟਮੀ",
                "ਵਧਦਾ ਗੋਲ ਚੰਨ", "ਪੂਰਨਮਾਸ਼ੀ (Purnima)", "ਘਟਦਾ ਚੰਨ",
                "ਕ੍ਰਿਸ਼ਨ ਅਸ਼ਟਮੀ", "ਘਟਦਾ ਚੰਨ-ਤਾਰਾ"
            )[idx]
            else -> listOf(
                "Amavasya (New Moon)",
                "Waxing Crescent",
                "First Quarter (Shukla Ashtami)",
                "Waxing Gibbous",
                "Purnima (Full Moon)",
                "Waning Gibbous",
                "Last Quarter (Krishna Ashtami)",
                "Waning Crescent"
            )[idx]
        }
    }

    /**
     * Localizes "AM", "PM", and "(+1d)" carry suffixes inside formatted Panchang timing strings
     * across all 23 supported Indian languages (English + all 22 Scheduled Languages).
     */
    fun localizeTimeText(
        rawTime: String,
        languageCode: String,
        useNativeDigits: Boolean,
        digitsFormatter: (String, Boolean) -> String = { text, _ -> text }
    ): String {
        val code = languageCode.trim().lowercase().substringBefore('-').substringBefore('_')
        val (amToken, pmToken, nextDayToken) = when (code) {
            "hi", "mr", "sa", "ne", "mai", "kok", "doi", "brx" -> Triple("प्रातः", "अप./रात्रि", "(अगला दिन)")
            "bn", "as" -> Triple("পূর্বাহ্ণ", "অপরাহ্ণ", "(পরদিন)")
            "te" -> Triple("ఉ.", "మ./రా.", "(తరువాతి రోజు)")
            "ta" -> Triple("கா.", "மா./இர.", "(அடுத்த நாள்)")
            "kn" -> Triple("ಬೆ.", "ಮ./ರಾ.", "(ಮರುದಿನ)")
            "ml" -> Triple("രാ.", "വൈ./രാ.", "(അടുത്ത ദിവസം)")
            "gu" -> Triple("સ.", "બ./રા.", "(બીજો દિવસ)")
            "or" -> Triple("ପ୍ରା.", "ଅପ./ରା.", "(ପରଦିନ)")
            "pa" -> Triple("ਸਵੇ.", "ਸ਼ਾਮ/ਰਾ.", "(ਅਗਲਾ ਦਿਨ)")
            "ur", "ks", "sd" -> Triple("صبح", "شام/رات", "(اگلا دن)")
            "sat" -> Triple("ᱥᱮ.", "ᱟ.", "(ᱫᱚᱥᱟᱨ ᱢᱟᱦᱟ)")
            "mni" -> Triple("ꯑ.", "ꯅꯨ.", "(ꯃꯊꯪꯒꯤ ꯅꯨꯃꯤꯠ)")
            else -> Triple("AM", "PM", "(+1d)")
        }
        val replaced = rawTime
            .replace("(+1d)", nextDayToken)
            .replace(Regex("\\bAM\\b"), amToken)
            .replace(Regex("\\bPM\\b"), pmToken)
        return digitsFormatter(replaced, useNativeDigits)
    }

    fun formatLocalizedDayLength(
        hours: Int,
        minutes: Int,
        languageCode: String,
        useNativeDigits: Boolean,
        digitsFormatter: (String, Boolean) -> String = { text, _ -> text }
    ): String {
        val code = languageCode.trim().lowercase().substringBefore('-').substringBefore('_')
        val (hUnit, mUnit) = when (code) {
            "hi", "mr", "sa", "ne", "mai", "kok", "doi", "brx" -> "घं" to "मि"
            "bn", "as" -> "ঘ." to "মি."
            "te" -> "గం." to "ని."
            "ta" -> "மணி" to "நிமி"
            "kn" -> "ಗಂ." to "ನಿ."
            "ml" -> "മ." to "മി."
            "gu" -> "ક." to "મિ."
            "or" -> "ଘ." to "ମି."
            "pa" -> "ਘੰ." to "ਮਿੰ."
            "ur", "ks", "sd" -> "گھنٹے" to "منٹ"
            "sat" -> "ᱴᱟ." to "ᱴᱤ."
            "mni" -> "ꯄꯨ." to "ꯃꯤ."
            else -> "h" to "m"
        }
        val raw = "$hours$hUnit $minutes$mUnit"
        return digitsFormatter(raw, useNativeDigits)
    }

    fun noMoonriseLabel(languageCode: String): String = when (languageCode.trim().lowercase()) {
        "hi", "mr", "sa", "ne", "mai", "kok", "doi", "brx" -> "चंद्रोदय नहीं"
        "bn", "as" -> "চন্দ্রোদয় নেই"
        "te" -> "చంద్రోదయం లేదు"
        "ta" -> "சந்திர உதயம் இல்லை"
        "kn" -> "ಚಂದ್ರೋದಯ ಇಲ್ಲ"
        "ml" -> "ചന്ദ്രോദയമില്ല"
        "gu" -> "ચંદ્રોદય નથી"
        "or" -> "ଚନ୍ଦ୍ରୋଦୟ ନାହିଁ"
        "pa" -> "ਚੰਦਰਮਾ ਚੜ੍ਹਨਾ ਨਹੀਂ"
        "ur", "ks", "sd" -> "طلوعِ ماہتاب نہیں"
        "sat" -> "ᱪᱟᱸᱫᱚ ᱨᱟᱠᱟᱵ ᱵᱟᱹᱱᱩᱜᱼᱟ"
        "mni" -> "ꯊꯥ ꯊꯣꯛꯄ ꯂꯩꯇꯦ"
        else -> "No Moonrise"
    }

    fun noMoonsetLabel(languageCode: String): String = when (languageCode.trim().lowercase()) {
        "hi", "mr", "sa", "ne", "mai", "kok", "doi", "brx" -> "चंद्रास्त नहीं"
        "bn", "as" -> "চন্দ্রাস্ত নেই"
        "te" -> "చంద్రాస్తమయం లేదు"
        "ta" -> "சந்திர அஸ்தமனம் இல்லை"
        "kn" -> "ಚಂದ್ರಾಸ್ತ ಇಲ್ಲ"
        "ml" -> "ചന്ദ്രാസ്തമയമില്ല"
        "gu" -> "ચંદ્રાસ્ત નથી"
        "or" -> "ଚନ୍ଦ୍ରାସ୍ତ ନାହିଁ"
        "pa" -> "ਚੰਦਰਮਾ ਡੁੱਬਣਾ ਨਹੀਂ"
        "ur", "ks", "sd" -> "غروبِ ماہتاب نہیں"
        "sat" -> "ᱪᱟᱸᱫᱚ ᱦᱟᱹᱥᱩᱨ ᱵᱟᱹᱱᱩᱜᱼᱟ"
        "mni" -> "ꯊꯥ ꯇꯥꯕ ꯂꯩꯇꯦ"
        else -> "No Moonset"
    }
}
