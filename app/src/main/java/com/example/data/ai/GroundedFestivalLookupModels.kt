package com.example.data.ai

import com.example.data.holidays.IndianState
import com.example.localization.IndianLanguage

/**
 * Scope presets for the real-time Google Search-grounded regional festival and Muhurta lookup.
 */
enum class FestivalLookupScope(
    val label: String,
    val subtitle: String,
    val promptDirective: String
) {
    UPCOMING_30_DAYS(
        label = "Upcoming 30 Days",
        subtitle = "Next regional holidays & key Muhurtas",
        promptDirective = "Fetch the most important upcoming regional and pan-India festivals, state public holidays, and key Puja/Abhijit Muhurtas occurring over the next 30 to 45 days from today."
    ),
    STATE_HOLIDAYS(
        label = "State Holidays",
        subtitle = "Official gazetted & cultural dates",
        promptDirective = "Fetch official upcoming state gazetted, restricted, harvest, and regional cultural holidays specific to the user's selected Indian State/UT (or top state-wise gazetted calendars if All India is selected)."
    ),
    PAN_INDIA_COMPARE(
        label = "Pan-India Compare",
        subtitle = "Compare dates across Indian states",
        promptDirective = "Compare how major Indian festivals, solar/lunar New Years, and harvest celebrations fall across different Indian states and regional Panjikas (Amanta vs. Purnimanta, Solar Sankranti vs. Lunar Tithi, and Udaya Tithi variations), clearly labeling each state/region in the State/Region field."
    ),
    SHUBH_MUHURTAS(
        label = "Shubh Muhurtas",
        subtitle = "Vivah, Griha Pravesh, Puja & Parana",
        promptDirective = "Fetch accurate upcoming Shubh Muhurtas (Vivah, Griha Pravesh, Namakaran, Vehicle/Property purchase, Vrat Parana, and Puja Muhurtas) with exact IST start-end windows, Tithi, and Nakshatra."
    ),
    MULTI_FAITH(
        label = "All Religions",
        subtitle = "Hindu, Islamic, Sikh, Christian, Jain, Buddhist & Parsi",
        promptDirective = "Fetch upcoming verified festivals and sacred observances across all major Indian faiths — Hindu, Islamic, Sikh, Christian, Buddhist, Jain, and Parsi/Zoroastrian — with accurate dates and regional names."
    ),
    CUSTOM(
        label = "Custom Search",
        subtitle = "Any regional festival or Muhurta query",
        promptDirective = "Answer the user's specific Indian festival, regional holiday, or Muhurta lookup query with verified real-time dates, IST timings, and regional script names."
    )
}

/**
 * Quick curated pan-India & regional Search-grounded lookup presets.
 */
data class RegionalLookupPreset(
    val id: String,
    val chipLabel: String,
    val queryForStateAndYear: (IndianState, Int) -> String,
    val preferredScope: FestivalLookupScope
)

object RegionalLookupPresets {
    val quickQueries: List<RegionalLookupPreset> = listOf(
        RegionalLookupPreset(
            id = "harvest_across_india",
            chipLabel = "Pongal / Bihu / Sankranti",
            preferredScope = FestivalLookupScope.PAN_INDIA_COMPARE,
            queryForStateAndYear = { state, year ->
                "Exact $year dates across India for Makar Sankranti, Pongal, Magh Bihu, Lohri, and Uttarayan (highlighting ${state.displayName})"
            }
        ),
        RegionalLookupPreset(
            id = "regional_new_years",
            chipLabel = "Ugadi / Vishu / Baisakhi",
            preferredScope = FestivalLookupScope.PAN_INDIA_COMPARE,
            queryForStateAndYear = { _, year ->
                "Compare $year regional Indian New Year festival dates: Ugadi, Gudi Padwa, Puthandu, Vishu, Pohela Boishakh, Pana Sankranti, Baisakhi, and Cheti Chand across Indian states"
            }
        ),
        RegionalLookupPreset(
            id = "durga_navratri_dussehra",
            chipLabel = "Durga Puja / Navratri",
            preferredScope = FestivalLookupScope.PAN_INDIA_COMPARE,
            queryForStateAndYear = { state, year ->
                "Verified $year dates and IST Sandhi Puja / Vijayadashami Muhurat timings for Sharad Navratri, Durga Puja, Bathukamma, and Dussehra across West Bengal, Gujarat, Telangana, and ${state.displayName}"
            }
        ),
        RegionalLookupPreset(
            id = "diwali_chhath_regional",
            chipLabel = "Diwali / Kali Puja / Chhath",
            preferredScope = FestivalLookupScope.PAN_INDIA_COMPARE,
            queryForStateAndYear = { state, year ->
                "Verified $year dates and IST Lakshmi Puja, Kali Puja Nishita Kaal, Bhai Dooj, and Chhath Puja Arghya timings across North, West, and East India including ${state.displayName}"
            }
        ),
        RegionalLookupPreset(
            id = "eid_islamic_dates",
            chipLabel = "Eid & Ramadan Dates",
            preferredScope = FestivalLookupScope.MULTI_FAITH,
            queryForStateAndYear = { state, year ->
                "Verified $year Indian moon-sighting / Ruet-e-Hilal dates for Ramadan start, Eid-ul-Fitr, Eid-ul-Adha (Bakrid), and Muharram across Indian states including ${state.displayName}"
            }
        ),
        RegionalLookupPreset(
            id = "sikh_gurpurabs",
            chipLabel = "Gurpurabs & Vaisakhi",
            preferredScope = FestivalLookupScope.MULTI_FAITH,
            queryForStateAndYear = { state, year ->
                "Verified $year Nanakshahi calendar dates for Guru Nanak Jayanti, Guru Gobind Singh Jayanti, Vaisakhi, and Hola Mohalla in Punjab and ${state.displayName}"
            }
        )
    )
}

data class GroundedUpcomingHoliday(
    val dateIso: String,
    val localizedName: String,
    val englishName: String,
    val religionLabel: String,
    val regionLabel: String,
    val muhuratOrTithi: String
)

data class GroundedUpcomingMuhurta(
    val dateIso: String,
    val title: String,
    val istWindow: String,
    val tithiNakshatra: String,
    val purpose: String
)

data class GroundedRegionalLookupResult(
    val queryTitle: String,
    val stateName: String,
    val languageCode: String,
    val scope: FestivalLookupScope,
    val summary: String,
    val upcomingHolidays: List<GroundedUpcomingHoliday>,
    val upcomingMuhurtas: List<GroundedUpcomingMuhurta>,
    val rawGroundedText: String,
    val sources: List<GroundingSource> = emptyList(),
    val searchQueries: List<String> = emptyList(),
    val fetchedEpochMs: Long = System.currentTimeMillis()
)

/**
 * Localized UI labels for the Search-grounded regional festival lookup experience
 * across all 23 supported Indian languages.
 */
data class GroundedLookupUiLabels(
    val cardTitle: String,
    val liveBadge: String,
    val regionFilterLabel: String,
    val allIndiaLabel: String,
    val changeStateLabel: String,
    val quickIdeasLabel: String,
    val searchPlaceholderPrefix: String,
    val searchButton: String,
    val searchingPrefix: String,
    val searchingSubtitle: String,
    val streamingPrefix: String,
    val errorPrefix: String,
    val retryButton: String,
    val verifiedHolidaysTitle: String,
    val upcomingMuhurtasTitle: String,
    val searchQueriesLabel: String,
    val verifiedSourcesLabel: String,
    val jumpToDateLabel: String,
    val createCardLabel: String,
    val holidaysCountWord: String,
    val muhurtasCountWord: String,
    val sourcesCountWord: String,
    val scopeUpcoming: String,
    val scopeStateHolidays: String,
    val scopePanIndiaCompare: String,
    val scopeMuhurtas: String,
    val scopeMultiFaith: String
) {
    fun labelForScope(scope: FestivalLookupScope): String = when (scope) {
        FestivalLookupScope.UPCOMING_30_DAYS -> scopeUpcoming
        FestivalLookupScope.STATE_HOLIDAYS -> scopeStateHolidays
        FestivalLookupScope.PAN_INDIA_COMPARE -> scopePanIndiaCompare
        FestivalLookupScope.SHUBH_MUHURTAS -> scopeMuhurtas
        FestivalLookupScope.MULTI_FAITH -> scopeMultiFaith
        FestivalLookupScope.CUSTOM -> searchButton
    }
}

object GroundedLookupLocalization {
    private val english = GroundedLookupUiLabels(
        cardTitle = "Search-Grounded Festival Lookup",
        liveBadge = "Google Search",
        regionFilterLabel = "Lookup Region",
        allIndiaLabel = "All India",
        changeStateLabel = "36 States & UTs",
        quickIdeasLabel = "Quick Regional Searches",
        searchPlaceholderPrefix = "Search festivals, states or Muhurta",
        searchButton = "Search",
        searchingPrefix = "Searching",
        searchingSubtitle = "Querying live Google Search for regional Indian festival dates & IST Muhurtas",
        streamingPrefix = "Live Results",
        errorPrefix = "Lookup failed",
        retryButton = "Retry Search",
        verifiedHolidaysTitle = "Verified Regional Festivals & Dates",
        upcomingMuhurtasTitle = "Auspicious Muhurtas (IST)",
        searchQueriesLabel = "Google Search Queries",
        verifiedSourcesLabel = "Verified Web Sources",
        jumpToDateLabel = "Open Date",
        createCardLabel = "Greeting Card",
        holidaysCountWord = "festivals",
        muhurtasCountWord = "Muhurtas",
        sourcesCountWord = "sources",
        scopeUpcoming = "Upcoming 30 Days",
        scopeStateHolidays = "State Holidays",
        scopePanIndiaCompare = "Pan-India Compare",
        scopeMuhurtas = "Shubh Muhurtas",
        scopeMultiFaith = "All Faiths"
    )

    private val byLanguage: Map<String, GroundedLookupUiLabels> = mapOf(
        "en" to english,
        "hi" to GroundedLookupUiLabels(
            cardTitle = "लाइव क्षेत्रीय पर्व खोज (Google Search)",
            liveBadge = "लाइव सर्च",
            regionFilterLabel = "खोज क्षेत्र",
            allIndiaLabel = "संपूर्ण भारत",
            changeStateLabel = "राज्य / UT चुनें",
            quickIdeasLabel = "त्वरित क्षेत्रीय खोज",
            searchPlaceholderPrefix = "पर्व, राज्य या मुहूर्त खोजें",
            searchButton = "खोजें",
            searchingPrefix = "खोज जारी",
            searchingSubtitle = "Google Search द्वारा सटीक भारतीय पर्व तिथियाँ व IST मुहूर्त प्राप्त किए जा रहे हैं",
            streamingPrefix = "लाइव परिणाम",
            errorPrefix = "खोज विफल",
            retryButton = "पुनः प्रयास करें",
            verifiedHolidaysTitle = "सत्यापित क्षेत्रीय पर्व एवं तिथियाँ",
            upcomingMuhurtasTitle = "शुभ मुहूर्त (IST)",
            searchQueriesLabel = "Google Search क्वेरी",
            verifiedSourcesLabel = "सत्यापित वेब स्रोत",
            jumpToDateLabel = "तिथि देखें",
            createCardLabel = "शुभकामना कार्ड",
            holidaysCountWord = "पर्व",
            muhurtasCountWord = "मुहूर्त",
            sourcesCountWord = "स्रोत",
            scopeUpcoming = "आगामी 30 दिन",
            scopeStateHolidays = "राज्य अवकाश",
            scopePanIndiaCompare = "अखिल भारतीय तुलना",
            scopeMuhurtas = "शुभ मुहूर्त",
            scopeMultiFaith = "सर्व धर्म"
        ),
        "bn" to GroundedLookupUiLabels(
            cardTitle = "লাইভ আঞ্চলিক উৎসব অনুসন্ধান (Google Search)",
            liveBadge = "লাইভ সার্চ",
            regionFilterLabel = "অঞ্চল নির্বাচন",
            allIndiaLabel = "সমগ্র ভারত",
            changeStateLabel = "রাজ্য ও অঞ্চল",
            quickIdeasLabel = "দ্রুত আঞ্চলিক অনুসন্ধান",
            searchPlaceholderPrefix = "উৎসব, রাজ্য বা মুহূর্ত খুঁজুন",
            searchButton = "খুঁজুন",
            searchingPrefix = "অনুসন্ধান চলছে",
            searchingSubtitle = "Google Search থেকে যাচাইকৃত আঞ্চলিক উৎসবের তারিখ ও মুহূর্ত আনা হচ্ছে",
            streamingPrefix = "সরাসরি ফলাফল",
            errorPrefix = "অনুসন্ধান ব্যর্থ",
            retryButton = "আবার চেষ্টা করুন",
            verifiedHolidaysTitle = "যাচাইকৃত আঞ্চলিক উৎসব ও তারিখ",
            upcomingMuhurtasTitle = "শুভ মুহূর্ত (IST)",
            searchQueriesLabel = "Google Search কোয়েরি",
            verifiedSourcesLabel = "যাচাইকৃত ওয়েব উৎস",
            jumpToDateLabel = "তারিখ দেখুন",
            createCardLabel = "শুভেচ্ছা কার্ড",
            holidaysCountWord = "উৎসব",
            muhurtasCountWord = "মুহূর্ত",
            sourcesCountWord = "উৎস",
            scopeUpcoming = "আগামী ৩০ দিন",
            scopeStateHolidays = "রাজ্য ছুটি",
            scopePanIndiaCompare = "সর্বভারতীয় তুলনা",
            scopeMuhurtas = "শুভ মুহূর্ত",
            scopeMultiFaith = "সব ধর্ম"
        ),
        "te" to GroundedLookupUiLabels(
            cardTitle = "లైవ్ ప్రాంతీయ పండుగ శోధన (Google Search)",
            liveBadge = "లైవ్ శోధన",
            regionFilterLabel = "ప్రాంతం",
            allIndiaLabel = "భారతదేశం అంతటా",
            changeStateLabel = "రాష్ట్రం ఎంచుకోండి",
            quickIdeasLabel = "త్వరిత ప్రాంతీయ శోధనలు",
            searchPlaceholderPrefix = "పండుగలు, రాష్ట్రాలు లేదా ముహూర్తం వెతకండి",
            searchButton = "వెతకండి",
            searchingPrefix = "శోధిస్తోంది",
            searchingSubtitle = "Google Search ద్వారా ఖచ్చితమైన ప్రాంతీయ పండుగ తేదీలు & ముహూర్తాలు పొందుతోంది",
            streamingPrefix = "లైవ్ ఫలితాలు",
            errorPrefix = "శోధన విఫలమైంది",
            retryButton = "మళ్లీ ప్రయత్నించండి",
            verifiedHolidaysTitle = "ధృవీకరించబడిన ప్రాంతీయ పండుగలు & తేదీలు",
            upcomingMuhurtasTitle = "శుభ ముహూర్తాలు (IST)",
            searchQueriesLabel = "Google Search ప్రశ్నలు",
            verifiedSourcesLabel = "ధృవీకరించబడిన వెబ్ వనరులు",
            jumpToDateLabel = "తేదీ చూడండి",
            createCardLabel = "శుభాకాంక్ష కార్డ్",
            holidaysCountWord = "పండుగలు",
            muhurtasCountWord = "ముహూర్తాలు",
            sourcesCountWord = "వనరులు",
            scopeUpcoming = "రాబోయే 30 రోజులు",
            scopeStateHolidays = "రాష్ట్ర సెలవులు",
            scopePanIndiaCompare = "భారత తులనాత్మక",
            scopeMuhurtas = "శుభ ముహూర్తాలు",
            scopeMultiFaith = "అన్ని మతాలు"
        ),
        "mr" to GroundedLookupUiLabels(
            cardTitle = "थेट प्रादेशिक सण शोध (Google Search)",
            liveBadge = "थेट शोध",
            regionFilterLabel = "शोध प्रदेश",
            allIndiaLabel = "संपूर्ण भारत",
            changeStateLabel = "राज्य / UT निवडा",
            quickIdeasLabel = "त्वरित प्रादेशिक शोध",
            searchPlaceholderPrefix = "सण, राज्य किंवा मुहूर्त शोधा",
            searchButton = "शोधा",
            searchingPrefix = "शोध सुरू आहे",
            searchingSubtitle = "Google Search वरून अचूक प्रादेशिक सणांच्या तारखा व IST मुहूर्त आणत आहे",
            streamingPrefix = "थेट निकाल",
            errorPrefix = "शोध अयशस्वी",
            retryButton = "पुन्हा प्रयत्न करा",
            verifiedHolidaysTitle = "पडताळलेले प्रादेशिक सण व तारखा",
            upcomingMuhurtasTitle = "शुभ मुहूर्त (IST)",
            searchQueriesLabel = "Google Search प्रश्न",
            verifiedSourcesLabel = "अधिकृत वेब स्रोत",
            jumpToDateLabel = "तारीख पहा",
            createCardLabel = "शुभेच्छा कार्ड",
            holidaysCountWord = "सण",
            muhurtasCountWord = "मुहूर्त",
            sourcesCountWord = "स्रोत",
            scopeUpcoming = "पुढील ३० दिवस",
            scopeStateHolidays = "राज्य सुट्ट्या",
            scopePanIndiaCompare = "अखिल भारतीय तुलना",
            scopeMuhurtas = "शुभ मुहूर्त",
            scopeMultiFaith = "सर्व धर्म"
        ),
        "ta" to GroundedLookupUiLabels(
            cardTitle = "நேரடி பிராந்திய விழா தேடல் (Google Search)",
            liveBadge = "நேரடி தேடல்",
            regionFilterLabel = "தேடும் பகுதி",
            allIndiaLabel = "இந்தியா முழுவதும்",
            changeStateLabel = "மாநிலம் தேர்வு",
            quickIdeasLabel = "விரைவு பிராந்திய தேடல்கள்",
            searchPlaceholderPrefix = "விழாக்கள், மாநிலம் அல்லது முகூர்த்தம் தேடுக",
            searchButton = "தேடு",
            searchingPrefix = "தேடுகிறது",
            searchingSubtitle = "Google Search மூலம் சரியான பிராந்திய விழா தேதிகள் & முகூர்த்தங்கள் பெறப்படுகிறது",
            streamingPrefix = "நேரடி முடிவுகள்",
            errorPrefix = "தேடல் தோல்வி",
            retryButton = "மீண்டும் முயற்சி",
            verifiedHolidaysTitle = "உறுதிப்படுத்தப்பட்ட பிராந்திய விழா தேதிகள்",
            upcomingMuhurtasTitle = "சுப முகூர்த்தங்கள் (IST)",
            searchQueriesLabel = "Google Search வினவல்கள்",
            verifiedSourcesLabel = "நம்பகமான இணைய ஆதாரங்கள்",
            jumpToDateLabel = "தேதி காண்க",
            createCardLabel = "வாழ்த்து அட்டை",
            holidaysCountWord = "விழாக்கள்",
            muhurtasCountWord = "முகூர்த்தங்கள்",
            sourcesCountWord = "ஆதாரங்கள்",
            scopeUpcoming = "அடுத்த 30 நாட்கள்",
            scopeStateHolidays = "மாநில விடுமுறை",
            scopePanIndiaCompare = "இந்திய ஒப்பீடு",
            scopeMuhurtas = "சுப முகூர்த்தம்",
            scopeMultiFaith = "அனைத்து மதங்கள்"
        ),
        "ur" to GroundedLookupUiLabels(
            cardTitle = "لائیو علاقائی تہوار تلاش (Google Search)",
            liveBadge = "لائیو سرچ",
            regionFilterLabel = "تلاش کا علاقہ",
            allIndiaLabel = "پورا بھارت",
            changeStateLabel = "ریاست منتخب کریں",
            quickIdeasLabel = "فوری علاقائی تلاش",
            searchPlaceholderPrefix = "تہوار، ریاست یا مہورت تلاش کریں",
            searchButton = "تلاش کریں",
            searchingPrefix = "تلاش جاری ہے",
            searchingSubtitle = "Google Search سے تازہ ترین علاقائی تہواروں کی تاریخیں اور اوقات حاصل کیے جا رہے ہیں",
            streamingPrefix = "لائیو نتائج",
            errorPrefix = "تلاش ناکام",
            retryButton = "دوبارہ کوشش کریں",
            verifiedHolidaysTitle = "تصدیق شدہ علاقائی تہوار اور تاریخیں",
            upcomingMuhurtasTitle = "شبھ مہورت (IST)",
            searchQueriesLabel = "Google Search سوالات",
            verifiedSourcesLabel = "مستند ویب ذرائع",
            jumpToDateLabel = "تاریخ کھولیں",
            createCardLabel = "مبارکباد کارڈ",
            holidaysCountWord = "تہوار",
            muhurtasCountWord = "مہورت",
            sourcesCountWord = "ذرائع",
            scopeUpcoming = "آئندہ 30 دن",
            scopeStateHolidays = "ریاستی تعطیلات",
            scopePanIndiaCompare = "کل ہند موازنہ",
            scopeMuhurtas = "شبھ مہورت",
            scopeMultiFaith = "تمام مذاہب"
        ),
        "gu" to GroundedLookupUiLabels(
            cardTitle = "લાઇવ પ્રાદેશિક તહેવાર શોધ (Google Search)",
            liveBadge = "લાઇવ સર્ચ",
            regionFilterLabel = "શોધ પ્રદેશ",
            allIndiaLabel = "સમગ્ર ભારત",
            changeStateLabel = "રાજ્ય પસંદ કરો",
            quickIdeasLabel = "ઝડપી પ્રાદેશિક શોધ",
            searchPlaceholderPrefix = "તહેવાર, રાજ્ય કે મુહૂર્ત શોધો",
            searchButton = "શોધો",
            searchingPrefix = "શોધ ચાલુ છે",
            searchingSubtitle = "Google Search પરથી ચોક્કસ પ્રાદેશિક તહેવારની તારીખો અને IST મુહૂર્ત મેળવાઈ રહ્યા છે",
            streamingPrefix = "લાઇવ પરિણામો",
            errorPrefix = "શોધ નિષ્ફળ",
            retryButton = "ફરી પ્રયાસ કરો",
            verifiedHolidaysTitle = "ચકાસાયેલ પ્રાદેશિક તહેવારો અને તારીખો",
            upcomingMuhurtasTitle = "શુભ મુહૂર્ત (IST)",
            searchQueriesLabel = "Google Search પ્રશ્નો",
            verifiedSourcesLabel = "અધિકૃત વેબ સ્ત્રોતો",
            jumpToDateLabel = "તારીખ જુઓ",
            createCardLabel = "શુભેચ્છા કાર્ડ",
            holidaysCountWord = "તહેવારો",
            muhurtasCountWord = "મુહૂર્ત",
            sourcesCountWord = "સ્ત્રોતો",
            scopeUpcoming = "આગામી ૩૦ દિવસ",
            scopeStateHolidays = "રાજ્ય રજાઓ",
            scopePanIndiaCompare = "સમગ્ર ભારત તુલના",
            scopeMuhurtas = "શુભ મુહૂર્ત",
            scopeMultiFaith = "સર્વ ધર્મ"
        ),
        "kn" to GroundedLookupUiLabels(
            cardTitle = "ಲೈವ್ ಪ್ರಾದೇಶಿಕ ಹಬ್ಬದ ಹುಡುಕಾಟ (Google Search)",
            liveBadge = "ಲೈವ್ ಹುಡುಕಾಟ",
            regionFilterLabel = "ಹುಡುಕಾಟ ಪ್ರದೇಶ",
            allIndiaLabel = "ಸಂಪೂರ್ಣ ಭಾರತ",
            changeStateLabel = "ರಾಜ್ಯ ಆಯ್ಕೆ",
            quickIdeasLabel = "ತ್ವರಿತ ಪ್ರಾದೇಶಿಕ ಹುಡುಕಾಟಗಳು",
            searchPlaceholderPrefix = "ಹಬ್ಬಗಳು, ರಾಜ್ಯ ಅಥವಾ ಮುಹೂರ್ತ ಹುಡುಕಿ",
            searchButton = "ಹುಡುಕಿ",
            searchingPrefix = "ಹುಡುಕಲಾಗುತ್ತಿದೆ",
            searchingSubtitle = "Google Search ಮೂಲಕ ನಿಖರ ಪ್ರಾದೇಶಿಕ ಹಬ್ಬದ ದಿನಾಂಕಗಳು ಮತ್ತು IST ಮುಹೂರ್ತ ಪಡೆಯಲಾಗುತ್ತಿದೆ",
            streamingPrefix = "ಲೈವ್ ಫಲಿತಾಂಶಗಳು",
            errorPrefix = "ಹುಡುಕಾಟ ವಿಫಲವಾಗಿದೆ",
            retryButton = "ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ",
            verifiedHolidaysTitle = "ಪರಿಶೀಲಿಸಿದ ಪ್ರಾದೇಶಿಕ ಹಬ್ಬಗಳು ಮತ್ತು ದಿನಾಂಕಗಳು",
            upcomingMuhurtasTitle = "ಶುಭ ಮುಹೂರ್ತಗಳು (IST)",
            searchQueriesLabel = "Google Search ಪ್ರಶ್ನೆಗಳು",
            verifiedSourcesLabel = "ಅಧಿಕೃತ ವೆಬ್ ಮೂಲಗಳು",
            jumpToDateLabel = "ದಿನಾಂಕ ತೆರೆಯಿರಿ",
            createCardLabel = "ಶುಭಾಶಯ ಕಾರ್ಡ್",
            holidaysCountWord = "ಹಬ್ಬಗಳು",
            muhurtasCountWord = "ಮುಹೂರ್ತಗಳು",
            sourcesCountWord = "ಮೂಲಗಳು",
            scopeUpcoming = "ಮುಂದಿನ 30 ದಿನಗಳು",
            scopeStateHolidays = "ರಾಜ್ಯ ರಜೆಗಳು",
            scopePanIndiaCompare = "ಅಖಿಲ ಭಾರತ ಹೋಲಿಕೆ",
            scopeMuhurtas = "ಶುಭ ಮುಹೂರ್ತಗಳು",
            scopeMultiFaith = "ಎಲ್ಲಾ ಧರ್ಮಗಳು"
        ),
        "or" to GroundedLookupUiLabels(
            cardTitle = "ଲାଇଭ୍ ଆଞ୍ଚଳିକ ପର୍ବ ସନ୍ଧାନ (Google Search)",
            liveBadge = "ଲାଇଭ୍ ସର୍ଚ୍ଚ",
            regionFilterLabel = "ଅଞ୍ଚଳ ବାଛନ୍ତୁ",
            allIndiaLabel = "ସମଗ୍ର ଭାରତ",
            changeStateLabel = "ରାଜ୍ୟ / UT",
            quickIdeasLabel = "ତ୍ୱରିତ ଆଞ୍ଚଳିକ ସନ୍ଧାନ",
            searchPlaceholderPrefix = "ପର୍ବ, ରାଜ୍ୟ କିମ୍ବା ମୁହୂର୍ତ୍ତ ଖୋଜନ୍ତୁ",
            searchButton = "ଖୋଜନ୍ତୁ",
            searchingPrefix = "ସନ୍ଧାନ ଚାଲିଛି",
            searchingSubtitle = "Google Search ରୁ ସଠିକ୍ ଆଞ୍ଚଳିକ ପର୍ବ ତାରିଖ ଓ IST ମୁହୂର୍ତ୍ତ ଅଣାଯାଉଛି",
            streamingPrefix = "ଲାଇଭ୍ ଫଳାଫଳ",
            errorPrefix = "ସନ୍ଧାନ ବିଫଳ",
            retryButton = "ପୁଣି ଚେଷ୍ଟା କରନ୍ତୁ",
            verifiedHolidaysTitle = "ଯାଞ୍ଚ ହୋଇଥିବା ଆଞ୍ଚଳିକ ପର୍ବ ଓ ତାରିଖ",
            upcomingMuhurtasTitle = "ଶୁଭ ମୁହୂର୍ତ୍ତ (IST)",
            searchQueriesLabel = "Google Search ପ୍ରଶ୍ନ",
            verifiedSourcesLabel = "ବିଶ୍ୱସ୍ତ ୱେବ୍ ଉତ୍ସ",
            jumpToDateLabel = "ତାରିଖ ଦେଖନ୍ତୁ",
            createCardLabel = "ଶୁଭେଚ୍ଛା କାର୍ଡ",
            holidaysCountWord = "ପର୍ବ",
            muhurtasCountWord = "ମୁହୂର୍ତ୍ତ",
            sourcesCountWord = "ଉତ୍ସ",
            scopeUpcoming = "ଆଗାମୀ ୩୦ ଦିନ",
            scopeStateHolidays = "ରାଜ୍ୟ ଛୁଟି",
            scopePanIndiaCompare = "ସର୍ବଭାରତୀୟ ତୁଳନା",
            scopeMuhurtas = "ଶୁଭ ମୁହୂର୍ତ୍ତ",
            scopeMultiFaith = "ସମସ୍ତ ଧର୍ମ"
        ),
        "ml" to GroundedLookupUiLabels(
            cardTitle = "തത്സമയ പ്രാദേശിക ഉത്സവ തിരയൽ (Google Search)",
            liveBadge = "തത്സമയ തിരയൽ",
            regionFilterLabel = "തിരയുന്ന മേഖല",
            allIndiaLabel = "ഇന്ത്യ മുഴുവൻ",
            changeStateLabel = "സംസ്ഥാനം മാറ്റുക",
            quickIdeasLabel = "വേഗത്തിലുള്ള പ്രാദേശിക തിരയലുകൾ",
            searchPlaceholderPrefix = "ഉത്സവങ്ങൾ, സംസ്ഥാനം അല്ലെങ്കിൽ മുഹൂർത്തം തിരയുക",
            searchButton = "തിരയുക",
            searchingPrefix = "തിരയുന്നു",
            searchingSubtitle = "Google Search വഴി കൃത്യമായ പ്രാദേശിക ഉത്സവ തീയതികളും IST മുഹൂർത്തങ്ങളും ശേഖരിക്കുന്നു",
            streamingPrefix = "തത്സമയ ഫലങ്ങൾ",
            errorPrefix = "തിരയൽ പരാജയപ്പെട്ടു",
            retryButton = "വീണ്ടും ശ്രമിക്കുക",
            verifiedHolidaysTitle = "സ്ഥിരീകരിച്ച പ്രാദേശിക ഉത്സവങ്ങളും തീയതികളും",
            upcomingMuhurtasTitle = "ശുഭ മുഹൂർത്തങ്ങൾ (IST)",
            searchQueriesLabel = "Google Search ചോദ്യങ്ങൾ",
            verifiedSourcesLabel = "ആധികാരിക വെബ് സ്രോതസ്സുകൾ",
            jumpToDateLabel = "തീയതി തുറക്കുക",
            createCardLabel = "ആശംസാ കാർഡ്",
            holidaysCountWord = "ഉത്സവങ്ങൾ",
            muhurtasCountWord = "മുഹൂർത്തങ്ങൾ",
            sourcesCountWord = "സ്രോതസ്സുകൾ",
            scopeUpcoming = "അടുത്ത 30 ദിവസം",
            scopeStateHolidays = "സംസ്ഥാന അവധികൾ",
            scopePanIndiaCompare = "ഇന്ത്യൻ താരതമ്യം",
            scopeMuhurtas = "ശുഭ മുഹൂർത്തം",
            scopeMultiFaith = "എല്ലാ മതങ്ങളും"
        ),
        "pa" to GroundedLookupUiLabels(
            cardTitle = "ਲਾਈਵ ਖੇਤਰੀ ਤਿਉਹਾਰ ਖੋਜ (Google Search)",
            liveBadge = "ਲਾਈਵ ਖੋਜ",
            regionFilterLabel = "ਖੇਤਰ ਚੁਣੋ",
            allIndiaLabel = "ਪੂਰਾ ਭਾਰਤ",
            changeStateLabel = "ਰਾਜ / UT ਚੁਣੋ",
            quickIdeasLabel = "ਤੇਜ਼ ਖੇਤਰੀ ਖੋਜਾਂ",
            searchPlaceholderPrefix = "ਤਿਉਹਾਰ, ਰਾਜ ਜਾਂ ਮੁਹੂਰਤ ਖੋਜੋ",
            searchButton = "ਖੋਜੋ",
            searchingPrefix = "ਖੋਜ ਜਾਰੀ ਹੈ",
            searchingSubtitle = "Google Search ਰਾਹੀਂ ਸਹੀ ਖੇਤਰੀ ਤਿਉਹਾਰ ਤਾਰੀਖਾਂ ਤੇ IST ਮੁਹੂਰਤ ਲਿਆਂਦੇ ਜਾ ਰਹੇ ਹਨ",
            streamingPrefix = "ਲਾਈਵ ਨਤੀਜੇ",
            errorPrefix = "ਖੋਜ ਅਸਫਲ",
            retryButton = "ਮੁੜ ਕੋਸ਼ਿਸ਼ ਕਰੋ",
            verifiedHolidaysTitle = "ਪ੍ਰਮਾਣਿਤ ਖੇਤਰੀ ਤਿਉਹਾਰ ਅਤੇ ਤਾਰੀਖਾਂ",
            upcomingMuhurtasTitle = "ਸ਼ੁਭ ਮੁਹੂਰਤ (IST)",
            searchQueriesLabel = "Google Search ਸਵਾਲ",
            verifiedSourcesLabel = "ਭਰੋਸੇਯੋਗ ਵੈੱਬ ਸਰੋਤ",
            jumpToDateLabel = "ਤਾਰੀਖ ਵੇਖੋ",
            createCardLabel = "ਸ਼ੁਭਕਾਮਨਾ ਕਾਰਡ",
            holidaysCountWord = "ਤਿਉਹਾਰ",
            muhurtasCountWord = "ਮੁਹੂਰਤ",
            sourcesCountWord = "ਸਰੋਤ",
            scopeUpcoming = "ਅਗਲੇ 30 ਦਿਨ",
            scopeStateHolidays = "ਰਾਜ ਛੁੱਟੀਆਂ",
            scopePanIndiaCompare = "ਭਾਰਤ ਤੁਲਨਾ",
            scopeMuhurtas = "ਸ਼ੁਭ ਮੁਹੂਰਤ",
            scopeMultiFaith = "ਸਾਰੇ ਧਰਮ"
        ),
        "as" to GroundedLookupUiLabels(
            cardTitle = "লাইভ আঞ্চলিক উৎসৱ অনুসন্ধান (Google Search)",
            liveBadge = "লাইভ চাৰ্চ",
            regionFilterLabel = "অঞ্চল বাছনি",
            allIndiaLabel = "সমগ্ৰ ভাৰত",
            changeStateLabel = "ৰাজ্য / UT বাছক",
            quickIdeasLabel = "দ্ৰুত আঞ্চলিক অনুসন্ধান",
            searchPlaceholderPrefix = "উৎসৱ, ৰাজ্য বা মুহূৰ্ত বিচাৰক",
            searchButton = "বিচাৰক",
            searchingPrefix = "অনুসন্ধান চলি আছে",
            searchingSubtitle = "Google Search-ৰ পৰা শুদ্ধ আঞ্চলিক উৎসৱৰ তাৰিখ আৰু IST মুহূৰ্ত অনা হৈছে",
            streamingPrefix = "লাইভ ফলাফল",
            errorPrefix = "অনুসন্ধান বিফল",
            retryButton = "পুনৰ চেষ্টা কৰক",
            verifiedHolidaysTitle = "পৰীক্ষিত আঞ্চলিক উৎসৱ আৰু তাৰিখ",
            upcomingMuhurtasTitle = "শুভ মুহূৰ্ত (IST)",
            searchQueriesLabel = "Google Search প্ৰশ্ন",
            verifiedSourcesLabel = "প্ৰামাণিক ৱেব উৎস",
            jumpToDateLabel = "তাৰিখ চাওক",
            createCardLabel = "শুভেচ্ছা কাৰ্ড",
            holidaysCountWord = "উৎসৱ",
            muhurtasCountWord = "মুহূৰ্ত",
            sourcesCountWord = "উৎস",
            scopeUpcoming = "আগন্তুক ৩০ দিন",
            scopeStateHolidays = "ৰাজ্যিক বন্ধ",
            scopePanIndiaCompare = "সৰ্বভাৰতীয় তুলনা",
            scopeMuhurtas = "শুভ মুহূৰ্ত",
            scopeMultiFaith = "সকলো ধৰ্ম"
        ),
        "ks" to GroundedLookupUiLabels(
            cardTitle = "لائیو علاقائی تہوار تلاش (Google Search)",
            liveBadge = "لائیو سرچ",
            regionFilterLabel = "علاقہ ژٲرِو",
            allIndiaLabel = "سٲری ہندوستان",
            changeStateLabel = "ریاست ژٲرِو",
            quickIdeasLabel = "فوری علاقائی تلاش",
            searchPlaceholderPrefix = "تہوار، ریاست یا مہورت تلاش کٔرِو",
            searchButton = "تلاش کٔرِو",
            searchingPrefix = "تلاش جاری",
            searchingSubtitle = "Google Search پؠٹھ علاقائی تہوارن ہٕنٛز تاریخہٕ تہٕ اوقات اننہٕ یِوان چھِ",
            streamingPrefix = "لائیو نٔتیجہٕ",
            errorPrefix = "تلاش ناکام",
            retryButton = "دوبارٕ کوشش کٔرِو",
            verifiedHolidaysTitle = "تصدیق شدہ علاقائی تہوار تہٕ تاریخہٕ",
            upcomingMuhurtasTitle = "شبھ مہورت (IST)",
            searchQueriesLabel = "Google Search سوال",
            verifiedSourcesLabel = "مستند ویب ذرائع",
            jumpToDateLabel = "تاریخ وُچھِو",
            createCardLabel = "مبارکباد کارڈ",
            holidaysCountWord = "تہوار",
            muhurtasCountWord = "مہورت",
            sourcesCountWord = "ذرائع",
            scopeUpcoming = "برٛونٛٹھ 30 دۄہ",
            scopeStateHolidays = "ریاستی چُھٹی",
            scopePanIndiaCompare = "ہندوستان موازنہٕ",
            scopeMuhurtas = "شبھ مہورت",
            scopeMultiFaith = "سٲری مذہب"
        ),
        "mai" to GroundedLookupUiLabels(
            cardTitle = "लाइव क्षेत्रीय पाबनि खोज (Google Search)",
            liveBadge = "लाइव खोज",
            regionFilterLabel = "खोज क्षेत्र",
            allIndiaLabel = "संपूर्ण भारत",
            changeStateLabel = "राज्य चुनू",
            quickIdeasLabel = "त्वरित क्षेत्रीय खोज",
            searchPlaceholderPrefix = "पाबनि, राज्य वा मुहूर्त खोजू",
            searchButton = "खोजू",
            searchingPrefix = "खोज जारी अछि",
            searchingSubtitle = "Google Search सँ सटीक क्षेत्रीय पाबनि तिथि आ IST मुहूर्त लाओल जा रहल अछि",
            streamingPrefix = "लाइव परिणाम",
            errorPrefix = "खोज विफल",
            retryButton = "पुनः प्रयास करू",
            verifiedHolidaysTitle = "सत्यापित क्षेत्रीय पाबनि आ तिथि",
            upcomingMuhurtasTitle = "शुभ मुहूर्त (IST)",
            searchQueriesLabel = "Google Search प्रश्न",
            verifiedSourcesLabel = "विश्वसनीय वेब स्रोत",
            jumpToDateLabel = "तिथि देखू",
            createCardLabel = "शुभकामना कार्ड",
            holidaysCountWord = "पाबनि",
            muhurtasCountWord = "मुहूर्त",
            sourcesCountWord = "स्रोत",
            scopeUpcoming = "आगामी ३० दिन",
            scopeStateHolidays = "राज्य छुट्टी",
            scopePanIndiaCompare = "अखिल भारतीय तुलना",
            scopeMuhurtas = "शुभ मुहूर्त",
            scopeMultiFaith = "सभ धर्म"
        ),
        "sat" to GroundedLookupUiLabels(
            cardTitle = "ᱞᱟᱭᱤᱵᱷ ᱴᱚᱴᱷᱟᱠᱤᱭᱟᱹ ᱯᱚᱨᱚᱵᱽ ᱥᱮᱸᱫᱽᱨᱟ (Google Search)",
            liveBadge = "ᱞᱟᱭᱤᱵᱷ ᱥᱮᱸᱫᱽᱨᱟ",
            regionFilterLabel = "ᱴᱚᱴᱷᱟ ᱵᱟᱪᱷᱟᱣ",
            allIndiaLabel = "ᱥᱟᱱᱟᱢ ᱥᱤᱧᱚᱛ",
            changeStateLabel = "ᱯᱚᱱᱚᱛ ᱵᱟᱪᱷᱟᱣ",
            quickIdeasLabel = "ᱞᱚᱜᱚᱱ ᱴᱚᱴᱷᱟᱠᱤᱭᱟᱹ ᱥᱮᱸᱫᱽᱨᱟ",
            searchPlaceholderPrefix = "ᱯᱚᱨᱚᱵᱽ, ᱯᱚᱱᱚᱛ ᱥᱮ ᱢᱩᱦᱩᱨᱛ ᱥᱮᱸᱫᱽᱨᱟᱭ ᱢᱮ",
            searchButton = "ᱥᱮᱸᱫᱽᱨᱟ",
            searchingPrefix = "ᱥᱮᱸᱫᱽᱨᱟ ᱪᱟᱹᱞᱩ ᱟᱠᱟᱱᱟ",
            searchingSubtitle = "Google Search ᱠᱷᱚᱱ ᱥᱟᱹᱨᱤ ᱯᱚᱨᱚᱵᱽ ᱢᱟᱹᱦᱤᱛ ᱟᱨ ᱢᱩᱦᱩᱨᱛ ᱟᱹᱜᱩᱭᱮᱫᱟ",
            streamingPrefix = "ᱞᱟᱭᱤᱵᱷ ᱚᱨᱡᱚ",
            errorPrefix = "ᱥᱮᱸᱫᱽᱨᱟ ᱵᱟᱝ ᱦᱩᱭ ᱞᱮᱱᱟ",
            retryButton = "ᱟᱨᱦᱚᱸ ᱨᱤᱠᱟᱹᱭ ᱢᱮ",
            verifiedHolidaysTitle = "ᱯᱟᱹᱛᱭᱟᱹᱣᱟᱱ ᱴᱚᱴᱷᱟᱠᱤᱭᱟᱹ ᱯᱚᱨᱚᱵᱽ ᱢᱟᱹᱦᱤᱛ",
            upcomingMuhurtasTitle = "ᱥᱩᱵᱷ ᱢᱩᱦᱩᱨᱛ (IST)",
            searchQueriesLabel = "Google Search ᱠᱩᱠᱞᱤ",
            verifiedSourcesLabel = "ᱯᱟᱹᱛᱭᱟᱹᱣᱟᱱ ᱣᱮᱵᱽ ᱥᱨᱚᱛ",
            jumpToDateLabel = "ᱢᱟᱹᱦᱤᱛ ᱧᱮᱞ",
            createCardLabel = "ᱥᱟᱨᱦᱟᱣ ᱠᱟᱨᱰ",
            holidaysCountWord = "ᱯᱚᱨᱚᱵᱽ",
            muhurtasCountWord = "ᱢᱩᱦᱩᱨᱛ",
            sourcesCountWord = "ᱥᱨᱚᱛ",
            scopeUpcoming = "ᱦᱤᱡᱩᱜ ᱓᱐ ᱢᱟᱦᱟᱸ",
            scopeStateHolidays = "ᱯᱚᱱᱚᱛ ᱪᱷᱩᱴᱤ",
            scopePanIndiaCompare = "ᱥᱟᱱᱟᱢ ᱥᱤᱧᱚᱛ ᱛᱩᱞᱟᱹᱡᱚᱠᱷᱟ",
            scopeMuhurtas = "ᱥᱩᱵᱷ ᱢᱩᱦᱩᱨᱛ",
            scopeMultiFaith = "ᱥᱟᱱᱟᱢ ᱫᱷᱚᱨᱚᱢ"
        ),
        "ne" to GroundedLookupUiLabels(
            cardTitle = "प्रत्यक्ष क्षेत्रीय चाडपर्व खोज (Google Search)",
            liveBadge = "प्रत्यक्ष खोज",
            regionFilterLabel = "खोज क्षेत्र",
            allIndiaLabel = "सम्पूर्ण भारत",
            changeStateLabel = "राज्य छान्नुहोस्",
            quickIdeasLabel = "द्रुत क्षेत्रीय खोज",
            searchPlaceholderPrefix = "चाडपर्व, राज्य वा मुहूर्त खोज्नुहोस्",
            searchButton = "खोज्नुहोस्",
            searchingPrefix = "खोज हुँदैछ",
            searchingSubtitle = "Google Search बाट प्रमाणित क्षेत्रीय पर्व मिति र IST मुहूर्त ल्याइँदैछ",
            streamingPrefix = "प्रत्यक्ष नतिजा",
            errorPrefix = "खोज असफल",
            retryButton = "फेरि प्रयास गर्नुहोस्",
            verifiedHolidaysTitle = "प्रमाणित क्षेत्रीय चाडपर्व र मितिहरू",
            upcomingMuhurtasTitle = "शुभ मुहूर्तहरू (IST)",
            searchQueriesLabel = "Google Search प्रश्नहरू",
            verifiedSourcesLabel = "प्रमाणित वेब स्रोतहरू",
            jumpToDateLabel = "मिति हेर्नुहोस्",
            createCardLabel = "शुभकामना कार्ड",
            holidaysCountWord = "चाडपर्व",
            muhurtasCountWord = "मुहूर्त",
            sourcesCountWord = "स्रोत",
            scopeUpcoming = "आगामी ३० दिन",
            scopeStateHolidays = "राज्य बिदा",
            scopePanIndiaCompare = "भारतभर तुलना",
            scopeMuhurtas = "शुभ मुहूर्त",
            scopeMultiFaith = "सबै धर्म"
        ),
        "kok" to GroundedLookupUiLabels(
            cardTitle = "थेट प्रादेशिक सण सोद (Google Search)",
            liveBadge = "थेट सोद",
            regionFilterLabel = "सोद प्रदेश",
            allIndiaLabel = "सगळो भारत",
            changeStateLabel = "राज्य निवडात",
            quickIdeasLabel = "झटपट प्रादेशिक सोद",
            searchPlaceholderPrefix = "सण, राज्य वा मुहूर्त सोदात",
            searchButton = "सोदात",
            searchingPrefix = "सोद चलता",
            searchingSubtitle = "Google Search वरवीं अचूक प्रादेशिक सणांच्यो तारखो आनी IST मुहूर्त मेळटात",
            streamingPrefix = "थेट निकाल",
            errorPrefix = "सोद अपेशी",
            retryButton = "परतून यत्न करात",
            verifiedHolidaysTitle = "पडताळिल्ले प्रादेशिक सण आनी तारखो",
            upcomingMuhurtasTitle = "शुभ मुहूर्त (IST)",
            searchQueriesLabel = "Google Search प्रस्न",
            verifiedSourcesLabel = "अधिकृत वेब स्रोत",
            jumpToDateLabel = "तारीख पळयात",
            createCardLabel = "शुभेच्छा कार्ड",
            holidaysCountWord = "सण",
            muhurtasCountWord = "मुहूर्त",
            sourcesCountWord = "स्रोत",
            scopeUpcoming = "फुडले ३० दीस",
            scopeStateHolidays = "राज्य सुट्ट्यो",
            scopePanIndiaCompare = "सगळ्या भारताची तुळा",
            scopeMuhurtas = "शुभ मुहूर्त",
            scopeMultiFaith = "सगळे धर्म"
        ),
        "sd" to GroundedLookupUiLabels(
            cardTitle = "لائيو علائقائي تهوار ڳولا (Google Search)",
            liveBadge = "لائيو سرچ",
            regionFilterLabel = "علائقو چونڊيو",
            allIndiaLabel = "سمورو ڀارت",
            changeStateLabel = "رياست چونڊيو",
            quickIdeasLabel = "تڪڙي علائقائي ڳولا",
            searchPlaceholderPrefix = "تهوار، رياست يا مهورت ڳوليو",
            searchButton = "ڳوليو",
            searchingPrefix = "ڳولا جاري آهي",
            searchingSubtitle = "Google Search ذريعي تصديق ٿيل علائقائي تهوارن جون تاريخون ۽ IST مهورت حاصل ڪيا پيا وڃن",
            streamingPrefix = "لائيو نتيجا",
            errorPrefix = "ڳولا ناڪام",
            retryButton = "ٻيهر ڪوشش ڪريو",
            verifiedHolidaysTitle = "تصديق ٿيل علائقائي تهوار ۽ تاريخون",
            upcomingMuhurtasTitle = "شڀ مهورت (IST)",
            searchQueriesLabel = "Google Search سوال",
            verifiedSourcesLabel = "مستند ويب ذريعا",
            jumpToDateLabel = "تاريخ ڏسو",
            createCardLabel = "مبارڪباد ڪارڊ",
            holidaysCountWord = "تهوار",
            muhurtasCountWord = "مهورت",
            sourcesCountWord = "ذريعا",
            scopeUpcoming = "ايندڙ 30 ڏينهن",
            scopeStateHolidays = "رياستي موڪلون",
            scopePanIndiaCompare = "ڀارت ڀيٽا",
            scopeMuhurtas = "شڀ مهورت",
            scopeMultiFaith = "سڀ مذهب"
        ),
        "doi" to GroundedLookupUiLabels(
            cardTitle = "लाइव क्षेत्रीय त्योहार खोज (Google Search)",
            liveBadge = "लाइव खोज",
            regionFilterLabel = "खोज इलाका",
            allIndiaLabel = "पूरा भारत",
            changeStateLabel = "राज्य चुनो",
            quickIdeasLabel = "फौरन क्षेत्रीय खोज",
            searchPlaceholderPrefix = "त्योहार, राज्य जां मुहूर्त खोजो",
            searchButton = "खोजो",
            searchingPrefix = "खोज जारी ऐ",
            searchingSubtitle = "Google Search थमां सटीक क्षेत्रीय त्योहार तरीखां ते IST मुहूर्त हासल कीते जा करदे न",
            streamingPrefix = "लाइव नतीजे",
            errorPrefix = "खोज नाकाम",
            retryButton = "परतियै कोशिश करो",
            verifiedHolidaysTitle = "तसदीकशुदा क्षेत्रीय त्योहार ते तरीखां",
            upcomingMuhurtasTitle = "शुभ मुहूर्त (IST)",
            searchQueriesLabel = "Google Search सवाल",
            verifiedSourcesLabel = "भरोसेमंद वेब स्रोत",
            jumpToDateLabel = "तरीख दिक्खो",
            createCardLabel = "मुबारक कार्ड",
            holidaysCountWord = "त्योहार",
            muhurtasCountWord = "मुहूर्त",
            sourcesCountWord = "स्रोत",
            scopeUpcoming = "औंदे ३० दिन",
            scopeStateHolidays = "रियासती छुट्टियां",
            scopePanIndiaCompare = "पूरे भारत दी तुलना",
            scopeMuhurtas = "शुभ मुहूर्त",
            scopeMultiFaith = "सभ धर्म"
        ),
        "mni" to GroundedLookupUiLabels(
            cardTitle = "ꯂꯥꯏꯚ ꯂꯝꯗꯝꯒꯤ ꯀꯨꯝꯍꯩ ꯊꯤꯕ (Google Search)",
            liveBadge = "ꯂꯥꯏꯚ ꯊꯤꯕ",
            regionFilterLabel = "ꯂꯝꯗꯝ ꯈꯟꯕ",
            allIndiaLabel = "ꯏꯟꯗꯤꯌꯥ ꯄꯨꯝꯕ",
            changeStateLabel = "ꯔꯥꯖ꯭ꯌ ꯈꯟꯕ",
            quickIdeasLabel = "ꯊꯨꯅ ꯂꯝꯗꯝ ꯊꯤꯕꯁꯤꯡ",
            searchPlaceholderPrefix = "ꯀꯨꯝꯍꯩ, ꯔꯥꯖ꯭ꯌ ꯅꯠꯇ꯭ꯔꯒ ꯃꯨꯍꯨꯔꯠ ꯊꯤꯕ",
            searchButton = "ꯊꯤꯕ",
            searchingPrefix = "ꯊꯤꯔꯤ",
            searchingSubtitle = "Google Search ꯗꯒꯤ ꯆꯨꯝꯕ ꯂꯝꯗꯝꯒꯤ ꯀꯨꯝꯍꯩ ꯇꯥꯡ ꯑꯃꯁꯨꯡ IST ꯃꯨꯍꯨꯔꯠ ꯂꯧꯔꯤ",
            streamingPrefix = "ꯂꯥꯏꯚ ꯐꯜ",
            errorPrefix = "ꯊꯤꯕ ꯃꯥꯏꯄꯥꯛꯈꯤꯗꯦ",
            retryButton = "ꯑꯃꯨꯛ ꯍꯣꯠꯅꯕ",
            verifiedHolidaysTitle = "ꯆꯨꯝꯂꯕ ꯂꯝꯗꯝꯒꯤ ꯀꯨꯝꯍꯩ ꯇꯥꯡꯁꯤꯡ",
            upcomingMuhurtasTitle = "ꯑꯐꯕ ꯃꯨꯍꯨꯔꯠ (IST)",
            searchQueriesLabel = "Google Search ꯋꯥꯍꯪ",
            verifiedSourcesLabel = "ꯊꯥꯖꯕ ꯌꯥꯕ ꯋꯦꯕ ꯍꯧꯔꯛꯐꯝ",
            jumpToDateLabel = "ꯇꯥꯡ ꯌꯦꯡꯕ",
            createCardLabel = "ꯅꯨꯡꯉꯥꯏꯕ ꯀꯥꯔꯗ",
            holidaysCountWord = "ꯀꯨꯝꯍꯩ",
            muhurtasCountWord = "ꯃꯨꯍꯨꯔꯠ",
            sourcesCountWord = "ꯍꯧꯔꯛꯐꯝ",
            scopeUpcoming = "ꯂꯥꯛꯀꯗꯕ ꯳꯰ ꯅꯤ",
            scopeStateHolidays = "ꯔꯥꯖ꯭ꯌ ꯁꯨꯇꯤ",
            scopePanIndiaCompare = "ꯏꯟꯗꯤꯌꯥ ꯆꯥꯡꯗꯝꯅꯕ",
            scopeMuhurtas = "ꯑꯐꯕ ꯃꯨꯍꯨꯔꯠ",
            scopeMultiFaith = "ꯂꯥꯏꯅꯤꯡ ꯄꯨꯝꯕ"
        ),
        "brx" to GroundedLookupUiLabels(
            cardTitle = "लाइभ ओनसोलारि फोरबो नागिरनाय (Google Search)",
            liveBadge = "लाइभ नागिर",
            regionFilterLabel = "ओनसोल सायख'",
            allIndiaLabel = "गासै भारत",
            changeStateLabel = "रायजो सायख'",
            quickIdeasLabel = "गोख्रै ओनसोलारि नागिरनाय",
            searchPlaceholderPrefix = "फोरबो, रायजो एबा मुहूर्त नागिर",
            searchButton = "नागिर",
            searchingPrefix = "नागिरगासिनो",
            searchingSubtitle = "Google Search निफ्राय थार ओनसोलारि फोरबो खालार आरो IST मुहूर्त लाबोगासिनो दं",
            streamingPrefix = "लाइभ फिथाइ",
            errorPrefix = "नागिरनाया जायाखै",
            retryButton = "फिन नाजा",
            verifiedHolidaysTitle = "थार ओनसोलारि फोरबो आरो खालार",
            upcomingMuhurtasTitle = "मोजां मुहूर्त (IST)",
            searchQueriesLabel = "Google Search सोंलु",
            verifiedSourcesLabel = "फोथायथाव वेब फुंखा",
            jumpToDateLabel = "खालार नाय",
            createCardLabel = "हामब्लायथि कार्ड",
            holidaysCountWord = "फोरबो",
            muhurtasCountWord = "मुहूर्त",
            sourcesCountWord = "फुंखा",
            scopeUpcoming = "फैगौ ३० सान",
            scopeStateHolidays = "रायजो बन्ध'",
            scopePanIndiaCompare = "भारत रुजुनाय",
            scopeMuhurtas = "मोजां मुहूर्त",
            scopeMultiFaith = "गासै धोरोम"
        ),
        "sa" to GroundedLookupUiLabels(
            cardTitle = "प्रत्यक्ष-क्षेत्रीय-पर्वाणि अन्वेषणम् (Google Search)",
            liveBadge = "प्रत्यक्षम्",
            regionFilterLabel = "अन्वेषण-प्रदेशः",
            allIndiaLabel = "समग्र-भारतम्",
            changeStateLabel = "राज्यं चिनुत",
            quickIdeasLabel = "त्वरित-क्षेत्रीय-अन्वेषणानि",
            searchPlaceholderPrefix = "पर्व, राज्यं वा मुहूर्तम् अन्विष्यताम्",
            searchButton = "अन्विष",
            searchingPrefix = "अन्वेषणं प्रचलति",
            searchingSubtitle = "Google Search द्वारा सत्यापिताः क्षेत्रीय-पर्व-तिथयः IST मुहूर्ताश्च प्राप्यन्ते",
            streamingPrefix = "प्रत्यक्ष-फलानि",
            errorPrefix = "अन्वेषणं विफलम्",
            retryButton = "पुनः प्रयतस्व",
            verifiedHolidaysTitle = "सत्यापितानि क्षेत्रीय-पर्वाणि तिथयश्च",
            upcomingMuhurtasTitle = "शुभ-मुहूर्ताः (IST)",
            searchQueriesLabel = "Google Search प्रश्नाः",
            verifiedSourcesLabel = "सत्यापित-जाल-स्रोतांसि",
            jumpToDateLabel = "दिनाङ्कं पश्य",
            createCardLabel = "शुभकामना-पत्रम्",
            holidaysCountWord = "पर्वाणि",
            muhurtasCountWord = "मुहूर्ताः",
            sourcesCountWord = "स्रोतांसि",
            scopeUpcoming = "आगामि-३०-दिनानि",
            scopeStateHolidays = "राज्यावकाशाः",
            scopePanIndiaCompare = "अखिल-भारतीय-तुलना",
            scopeMuhurtas = "शुभ-मुहूर्ताः",
            scopeMultiFaith = "सर्व-धर्माः"
        )
    )

    fun labelsFor(languageCode: String): GroundedLookupUiLabels {
        val base = languageCode.trim().lowercase().substringBefore('-').substringBefore('_')
        return byLanguage[base] ?: english
    }

    fun labelsFor(language: IndianLanguage): GroundedLookupUiLabels = labelsFor(language.code)
}

/**
 * Resilient parser for Google Search-grounded festival & Muhurta lookup responses.
 * Works with tagged plain-text streaming (`[SUMMARY]`, `[FESTIVAL]`, `[COMPARE]`, `[MUHURTA]`) so
 * `Tool.googleSearch()` stays fully compatible without JSON-mode + Search tool conflicts.
 */
object GroundedLookupParser {
    private val ISO_DATE_REGEX = Regex("\\b(20\\d{2}-(?:0[1-9]|1[0-2])-(?:0[1-9]|[12]\\d|3[01]))\\b")
    private val LEADING_BULLET_REGEX = Regex("^(?:[-*•]+|\\d+[.)])\\s*")
    private val FESTIVAL_TAG_REGEX = Regex("^\\**\\[(?:FESTIVAL(?:_ITEM)?|COMPARE|REGIONAL)]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)
    private val MUHURTA_TAG_REGEX = Regex("^\\**\\[MUHURTA(?:_ITEM)?]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)
    private val SUMMARY_TAG_REGEX = Regex("^\\**\\[SUMMARY]\\**\\s*:?\\s*", RegexOption.IGNORE_CASE)

    fun parse(
        queryTitle: String,
        stateName: String,
        languageCode: String,
        scope: FestivalLookupScope,
        rawGroundedText: String,
        sources: List<GroundingSource>,
        searchQueries: List<String>,
        fetchedEpochMs: Long = System.currentTimeMillis()
    ): GroundedRegionalLookupResult {
        val holidays = mutableListOf<GroundedUpcomingHoliday>()
        val seenHolidays = LinkedHashSet<String>()
        val muhurtas = mutableListOf<GroundedUpcomingMuhurta>()
        val seenMuhurtas = LinkedHashSet<String>()
        val summaryLines = mutableListOf<String>()
        val fallbackProseLines = mutableListOf<String>()

        var inSummaryBlock = false

        rawGroundedText.lineSequence().forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                return@forEach
            }
            val unbulleted = LEADING_BULLET_REGEX.replaceFirst(trimmed, "").trim()

            when {
                FESTIVAL_TAG_REGEX.containsMatchIn(unbulleted) -> {
                    inSummaryBlock = false
                    val payload = FESTIVAL_TAG_REGEX.replaceFirst(unbulleted, "").trim()
                    val parsed = parseFestivalLine(payload, defaultRegion = stateName)
                    if (parsed != null) {
                        val dedupeKey = "${parsed.dateIso}_${parsed.englishName.lowercase()}_${parsed.regionLabel.lowercase()}"
                        if (seenHolidays.add(dedupeKey)) {
                            holidays.add(parsed)
                        }
                    }
                }

                MUHURTA_TAG_REGEX.containsMatchIn(unbulleted) -> {
                    inSummaryBlock = false
                    val payload = MUHURTA_TAG_REGEX.replaceFirst(unbulleted, "").trim()
                    val parsed = parseMuhurtaLine(payload)
                    if (parsed != null) {
                        val dedupeKey = "${parsed.dateIso}_${parsed.title.lowercase()}_${parsed.istWindow.lowercase()}"
                        if (seenMuhurtas.add(dedupeKey)) {
                            muhurtas.add(parsed)
                        }
                    }
                }

                SUMMARY_TAG_REGEX.containsMatchIn(unbulleted) -> {
                    inSummaryBlock = true
                    val payload = cleanMarkdown(SUMMARY_TAG_REGEX.replaceFirst(unbulleted, "").trim())
                    if (payload.isNotEmpty()) {
                        summaryLines.add(payload)
                    }
                }

                else -> {
                    val cleaned = cleanMarkdown(trimmed)
                    if (inSummaryBlock && cleaned.isNotEmpty()) {
                        summaryLines.add(cleaned)
                    } else if (cleaned.isNotEmpty()) {
                        fallbackProseLines.add(cleaned)
                    }
                }
            }
        }

        // Graceful fallback: if Google Search model returned pipe-delimited or bulleted ISO date lines
        // without the [FESTIVAL] tag prefix, extract them without inventing data.
        if (holidays.isEmpty() && muhurtas.isEmpty()) {
            fallbackProseLines.forEach { line ->
                val unbulleted = LEADING_BULLET_REGEX.replaceFirst(line, "").trim()
                val parsed = parseFestivalLine(unbulleted, defaultRegion = stateName)
                if (parsed != null) {
                    val dedupeKey = "${parsed.dateIso}_${parsed.englishName.lowercase()}_${parsed.regionLabel.lowercase()}"
                    if (seenHolidays.add(dedupeKey)) {
                        holidays.add(parsed)
                    }
                }
            }
        }

        val resolvedSummary = when {
            summaryLines.isNotEmpty() -> summaryLines.joinToString("\n")
            fallbackProseLines.isNotEmpty() -> fallbackProseLines.take(4).joinToString("\n")
            else -> formatStreamingPreview(rawGroundedText)
        }

        return GroundedRegionalLookupResult(
            queryTitle = queryTitle,
            stateName = stateName,
            languageCode = languageCode,
            scope = scope,
            summary = resolvedSummary.trim(),
            upcomingHolidays = holidays.sortedBy { it.dateIso },
            upcomingMuhurtas = muhurtas.sortedBy { it.dateIso },
            rawGroundedText = rawGroundedText.trim(),
            sources = BharatAiService.mergeGroundingSources(emptyList(), sources),
            searchQueries = searchQueries.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            fetchedEpochMs = fetchedEpochMs
        )
    }

    fun formatStreamingPreview(rawText: String): String {
        return rawText.lineSequence()
            .map { line ->
                val trimmed = line.trim()
                val unbulleted = LEADING_BULLET_REGEX.replaceFirst(trimmed, "").trim()
                when {
                    SUMMARY_TAG_REGEX.containsMatchIn(unbulleted) ->
                        "Overview: " + cleanMarkdown(SUMMARY_TAG_REGEX.replaceFirst(unbulleted, ""))
                    FESTIVAL_TAG_REGEX.containsMatchIn(unbulleted) ->
                        "Festival · " + cleanMarkdown(FESTIVAL_TAG_REGEX.replaceFirst(unbulleted, ""))
                    MUHURTA_TAG_REGEX.containsMatchIn(unbulleted) ->
                        "Muhurta · " + cleanMarkdown(MUHURTA_TAG_REGEX.replaceFirst(unbulleted, ""))
                    else -> cleanMarkdown(trimmed)
                }
            }
            .filter { it.isNotBlank() }
            .joinToString("\n")
    }

    private fun parseFestivalLine(payload: String, defaultRegion: String): GroundedUpcomingHoliday? {
        val parts = payload.split("|").map { cleanMarkdown(it) }
        if (parts.size < 2) return null
        val dateIso = ISO_DATE_REGEX.find(parts[0])?.groupValues?.getOrNull(1) ?: return null
        val firstTitle = parts.getOrNull(1).orEmpty()
        val secondTitle = parts.getOrNull(2).orEmpty()
        val localizedName = firstTitle.ifBlank { secondTitle }
        val englishName = secondTitle.ifBlank { firstTitle }
        if (localizedName.isBlank()) return null

        val religionLabel = parts.getOrNull(3)?.takeIf { it.isNotBlank() } ?: "Regional / Cultural"
        val regionLabel = parts.getOrNull(4)?.takeIf { it.isNotBlank() } ?: defaultRegion
        val muhuratOrTithi = if (parts.size > 5) {
            parts.drop(5).filter { it.isNotBlank() }.joinToString(" · ")
        } else {
            ""
        }

        return GroundedUpcomingHoliday(
            dateIso = dateIso,
            localizedName = localizedName,
            englishName = englishName,
            religionLabel = religionLabel,
            regionLabel = regionLabel,
            muhuratOrTithi = muhuratOrTithi
        )
    }

    private fun parseMuhurtaLine(payload: String): GroundedUpcomingMuhurta? {
        val parts = payload.split("|").map { cleanMarkdown(it) }
        if (parts.size < 2) return null
        val dateIso = ISO_DATE_REGEX.find(parts[0])?.groupValues?.getOrNull(1) ?: return null
        val title = parts.getOrNull(1).orEmpty()
        if (title.isBlank()) return null

        val istWindow = parts.getOrNull(2)?.takeIf { it.isNotBlank() } ?: "Refer to local sunrise IST"
        val tithiNakshatra = parts.getOrNull(3).orEmpty()
        val purpose = if (parts.size > 4) {
            parts.drop(4).filter { it.isNotBlank() }.joinToString(" · ")
        } else {
            ""
        }

        return GroundedUpcomingMuhurta(
            dateIso = dateIso,
            title = title,
            istWindow = istWindow,
            tithiNakshatra = tithiNakshatra,
            purpose = purpose
        )
    }

    private fun cleanMarkdown(input: String): String {
        return input
            .replace("**", "")
            .replace("__", "")
            .replace("`", "")
            .trim()
    }
}
