package com.example.data.holidays

import com.example.localization.I18nFormatter
import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

/**
 * Localized UI copy for the multi-script Regional Festivals, National Holidays &
 * Auspicious Panchang Database Explorer across Hindi, Tamil, Telugu, Bengali, Marathi, and English.
 */
data class LocalizedDatabaseUiLabels(
    val sectionTitle: String,
    val sectionSubtitle: String,
    val tabNational: String,
    val tabRegional: String,
    val tabAuspiciousPanchang: String,
    val nativeNumeralsLabel: String,
    val regionPrefix: String,
    val scriptPrefix: String,
    val calendarSystemPrefix: String,
    val gazettedBadge: String,
    val panIndiaBadge: String,
    val siddhaBadge: String,
    val tithiLabel: String,
    val nakshatraLabel: String,
    val yogaLabel: String,
    val sunriseLabel: String,
    val sunsetLabel: String,
    val abhijitLabel: String,
    val rahuKaalLabel: String,
    val viewOnCalendarAction: String,
    val remindAction: String,
    val searchPlaceholder: String,
    val emptyResultsText: String,
    val showMoreLabel: String,
    val showLessLabel: String,
    val allCalendarsLabel: String = "All Calendars"
) {
    companion object {
        fun forLanguage(languageCode: String): LocalizedDatabaseUiLabels {
            val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
            return when (code) {
                "hi" -> LocalizedDatabaseUiLabels(
                    sectionTitle = "क्षेत्रीय पर्व, राष्ट्रीय अवकाश और शुभ पंचांग",
                    sectionSubtitle = "चयनित भाषा और राज्य के अनुसार देवनागरी लिपि, तिथि व मुहूर्त स्वतः अपडेट होते हैं",
                    tabNational = "राष्ट्रीय अवकाश",
                    tabRegional = "क्षेत्रीय पर्व",
                    tabAuspiciousPanchang = "शुभ तिथि व पंचांग",
                    nativeNumeralsLabel = "हिन्दी अंक",
                    regionPrefix = "क्षेत्र",
                    scriptPrefix = "लिपि",
                    calendarSystemPrefix = "पंचांग प्रणाली",
                    gazettedBadge = "राजपत्रित",
                    panIndiaBadge = "अखिल भारतीय",
                    siddhaBadge = "सिद्ध योग",
                    tithiLabel = "तिथि",
                    nakshatraLabel = "नक्षत्र",
                    yogaLabel = "योग",
                    sunriseLabel = "सूर्योदय",
                    sunsetLabel = "सूर्यास्त",
                    abhijitLabel = "अभिजीत मुहूर्त",
                    rahuKaalLabel = "राहु काल",
                    viewOnCalendarAction = "कैलेंडर देखें",
                    remindAction = "रिमाइंडर",
                    searchPlaceholder = "पर्व, अवकाश या तिथि खोजें...",
                    emptyResultsText = "इस फ़िल्टर के लिए कोई पर्व या तिथि नहीं मिली।",
                    showMoreLabel = "और देखें",
                    showLessLabel = "कम दिखाएं",
                    allCalendarsLabel = "सभी पंचांग"
                )
                "ta" -> LocalizedDatabaseUiLabels(
                    sectionTitle = "பிராந்திய விழாக்கள், தேசிய விடுமுறை & பஞ்சாங்கம்",
                    sectionSubtitle = "தேர்ந்தெடுக்கப்பட்ட மொழி மற்றும் மாநிலத்திற்கு ஏற்ப தமிழ் எழுத்து, திதி & முகூர்த்தம் உடனடியாக புதுப்பிக்கப்படும்",
                    tabNational = "தேசிய விடுமுறை",
                    tabRegional = "பிராந்திய விழா",
                    tabAuspiciousPanchang = "சுப நாட்கள்",
                    nativeNumeralsLabel = "தமிழ் எண்கள்",
                    regionPrefix = "மாநிலம்",
                    scriptPrefix = "எழுத்து",
                    calendarSystemPrefix = "பஞ்சாங்க முறை",
                    gazettedBadge = "அரசு விடுமுறை",
                    panIndiaBadge = "இந்தியா முழுவதும்",
                    siddhaBadge = "சித்த யோகம்",
                    tithiLabel = "திதி",
                    nakshatraLabel = "நட்சத்திரம்",
                    yogaLabel = "யோகம்",
                    sunriseLabel = "சூரிய உதயம்",
                    sunsetLabel = "சூரிய அஸ்தமனம்",
                    abhijitLabel = "அபிஜித் முகூர்த்தம்",
                    rahuKaalLabel = "ராகு காலம்",
                    viewOnCalendarAction = "நாட்காட்டி",
                    remindAction = "நினைவூட்டல்",
                    searchPlaceholder = "விழா, விடுமுறை அல்லது திதி தேடுங்கள்...",
                    emptyResultsText = "இந்த வடிகட்டிக்கு பொருந்தும் பதிவுகள் இல்லை.",
                    showMoreLabel = "மேலும் காண்க",
                    showLessLabel = "குறைவாக காண்க",
                    allCalendarsLabel = "அனைத்து நாட்காட்டிகள்"
                )
                "te" -> LocalizedDatabaseUiLabels(
                    sectionTitle = "ప్రాంతీయ పండుగలు, జాతీయ సెలవులు & శుభ పంచాంగం",
                    sectionSubtitle = "ఎంచుకున్న భాష మరియు రాష్ట్రానికి అనుగుణంగా తెలుగు లిపి, తిథి & ముహూర్తాలు తక్షణమే మారుతాయి",
                    tabNational = "జాతీయ సెలవులు",
                    tabRegional = "ప్రాంతీయ పండుగలు",
                    tabAuspiciousPanchang = "శుభ తిథులు",
                    nativeNumeralsLabel = "తెలుగు అంకెలు",
                    regionPrefix = "ప్రాంతం",
                    scriptPrefix = "లిపి",
                    calendarSystemPrefix = "పంచాంగ విధానం",
                    gazettedBadge = "ప్రభుత్వ సెలవు",
                    panIndiaBadge = "భారతదేశం అంతటా",
                    siddhaBadge = "సిద్ధ యోగం",
                    tithiLabel = "తిథి",
                    nakshatraLabel = "నక్షత్రం",
                    yogaLabel = "యోగం",
                    sunriseLabel = "సూర్యోదయం",
                    sunsetLabel = "సూర్యాస్తమయం",
                    abhijitLabel = "అభిజిత్ ముహూర్తం",
                    rahuKaalLabel = "రాహు కాలం",
                    viewOnCalendarAction = "క్యాలెండర్",
                    remindAction = "రిమైండర్",
                    searchPlaceholder = "పండుగ, సెలవు లేదా తిథి వెతకండి...",
                    emptyResultsText = "ఈ ఫిల్టర్‌కు సరిపోలే వివరాలు లేవు.",
                    showMoreLabel = "మరిన్ని చూడండి",
                    showLessLabel = "తక్కువ చూపించు",
                    allCalendarsLabel = "అన్ని క్యాలెండర్లు"
                )
                "bn" -> LocalizedDatabaseUiLabels(
                    sectionTitle = "আঞ্চলিক উৎসব, জাতীয় ছুটি ও শুভ পঞ্জিকা",
                    sectionSubtitle = "নির্বাচিত ভাষা ও রাজ্য অনুযায়ী বাংলা লিপি, তিথি ও শুভ মুহূর্ত স্বয়ংক্রিয়ভাবে আপডেট হয়",
                    tabNational = "জাতীয় ছুটি",
                    tabRegional = "আঞ্চলিক উৎসব",
                    tabAuspiciousPanchang = "শুভ তিথি ও পঞ্জিকা",
                    nativeNumeralsLabel = "বাংলা সংখ্যা",
                    regionPrefix = "অঞ্চল",
                    scriptPrefix = "লিপি",
                    calendarSystemPrefix = "পঞ্জিকা পদ্ধতি",
                    gazettedBadge = "সরকারি ছুটি",
                    panIndiaBadge = "সর্বভারতীয়",
                    siddhaBadge = "সিদ্ধ যোগ",
                    tithiLabel = "তিথি",
                    nakshatraLabel = "নক্ষত্র",
                    yogaLabel = "যোগ",
                    sunriseLabel = "সূর্যোদয়",
                    sunsetLabel = "সূর্যাস্ত",
                    abhijitLabel = "অভিজিৎ মুহূর্ত",
                    rahuKaalLabel = "রাহু কাল",
                    viewOnCalendarAction = "ক্যালেন্ডার",
                    remindAction = "রিমাইন্ডার",
                    searchPlaceholder = "উৎসব, ছুটি বা তিথি খুঁজুন...",
                    emptyResultsText = "এই ফিল্টারে কোনো উৎসব বা তিথি পাওয়া যায়নি।",
                    showMoreLabel = "আরও দেখুন",
                    showLessLabel = "কম দেখুন",
                    allCalendarsLabel = "সকল পঞ্জিকা"
                )
                "mr" -> LocalizedDatabaseUiLabels(
                    sectionTitle = "प्रादेशिक सण, राष्ट्रीय सुट्ट्या आणि शुभ पंचांग",
                    sectionSubtitle = "निवडलेल्या भाषा व राज्यानुसार देवनागरी लिपी, तिथी आणि मुहूर्त आपोआप अद्यतनित होतात",
                    tabNational = "राष्ट्रीय सुट्ट्या",
                    tabRegional = "प्रादेशिक सण",
                    tabAuspiciousPanchang = "शुभ तिथी व पंचांग",
                    nativeNumeralsLabel = "मराठी अंक",
                    regionPrefix = "राज्य",
                    scriptPrefix = "लिपी",
                    calendarSystemPrefix = "पंचांग पद्धत",
                    gazettedBadge = "शासकीय सुट्टी",
                    panIndiaBadge = "संपूर्ण भारत",
                    siddhaBadge = "सिद्ध योग",
                    tithiLabel = "तिथी",
                    nakshatraLabel = "नक्षत्र",
                    yogaLabel = "योग",
                    sunriseLabel = "सूर्योदय",
                    sunsetLabel = "सूर्यास्त",
                    abhijitLabel = "अभिजीत मुहूर्त",
                    rahuKaalLabel = "राहु काळ",
                    viewOnCalendarAction = "दिनदर्शिका",
                    remindAction = "स्मरणपत्र",
                    searchPlaceholder = "सण, सुट्टी किंवा तिथी शोधा...",
                    emptyResultsText = "या फिल्टरसाठी कोणतेही सण किंवा तिथी आढळले नाहीत.",
                    showMoreLabel = "अधिक पहा",
                    showLessLabel = "कमी पहा",
                    allCalendarsLabel = "सर्व पंचांग"
                )
                "gu" -> LocalizedDatabaseUiLabels(
                    sectionTitle = "પ્રાદેશિક તહેવારો, રાષ્ટ્રીય રજાઓ અને શુભ પંચાંગ",
                    sectionSubtitle = "પસંદ કરેલી ભાષા અને રાજ્ય મુજબ ગુજરાતી લિપિ, તિથિ અને મુહૂર્ત આપમેળે અપડેટ થાય છે",
                    tabNational = "રાષ્ટ્રીય રજાઓ",
                    tabRegional = "પ્રાદેશિક તહેવારો",
                    tabAuspiciousPanchang = "શુભ તિથિ અને પંચાંગ",
                    nativeNumeralsLabel = "ગુજરાતી અંકો",
                    regionPrefix = "રાજ્ય",
                    scriptPrefix = "લિપિ",
                    calendarSystemPrefix = "પંચાંગ પદ્ધતિ",
                    gazettedBadge = "જાહેર રજા",
                    panIndiaBadge = "સમગ્ર ભારત",
                    siddhaBadge = "સિદ્ધ યોગ",
                    tithiLabel = "તિથિ",
                    nakshatraLabel = "નક્ષત્ર",
                    yogaLabel = "યોગ",
                    sunriseLabel = "સૂર્યોદય",
                    sunsetLabel = "સૂર્યાસ્ત",
                    abhijitLabel = "અભિજિત મુહૂર્ત",
                    rahuKaalLabel = "રાહુ કાળ",
                    viewOnCalendarAction = "કેલેન્ડર જુઓ",
                    remindAction = "રિમાઇન્ડર",
                    searchPlaceholder = "તહેવાર, રજા અથવા તિથિ શોધો...",
                    emptyResultsText = "આ ફિલ્ટર માટે કોઈ તહેવાર કે તિથિ મળી નથી.",
                    showMoreLabel = "વધુ જુઓ",
                    showLessLabel = "ઓછું જુઓ",
                    allCalendarsLabel = "બધા કેલેન્ડર"
                )
                "kn" -> LocalizedDatabaseUiLabels(
                    sectionTitle = "ಪ್ರಾದೇಶಿಕ ಹಬ್ಬಗಳು, ರಾಷ್ಟ್ರೀಯ ರಜೆಗಳು ಮತ್ತು ಶುಭ ಪಂಚಾಂಗ",
                    sectionSubtitle = "ಆಯ್ಕೆ ಮಾಡಿದ ಭಾಷೆ ಮತ್ತು ರಾಜ್ಯಕ್ಕೆ ಅನುಗುಣವಾಗಿ ಕನ್ನಡ ಲಿಪಿ, ತಿಥಿ ಮತ್ತು ಮುಹೂರ್ತ ತಕ್ಷಣ ನವೀಕರಣಗೊಳ್ಳುತ್ತದೆ",
                    tabNational = "ರಾಷ್ಟ್ರೀಯ ರಜೆಗಳು",
                    tabRegional = "ಪ್ರಾದೇಶಿಕ ಹಬ್ಬಗಳು",
                    tabAuspiciousPanchang = "ಶುಭ ದಿನಗಳು ಮತ್ತು ಪಂಚಾಂಗ",
                    nativeNumeralsLabel = "ಕನ್ನಡ ಅಂಕಿಗಳು",
                    regionPrefix = "ರಾಜ್ಯ",
                    scriptPrefix = "ಲಿಪಿ",
                    calendarSystemPrefix = "ಪಂಚಾಂಗ ಪದ್ಧತಿ",
                    gazettedBadge = "ಸರ್ಕಾರಿ ರಜೆ",
                    panIndiaBadge = "ಅಖಿಲ ಭಾರತ",
                    siddhaBadge = "ಸಿದ್ಧ ಯೋಗ",
                    tithiLabel = "ತಿಥಿ",
                    nakshatraLabel = "ನಕ್ಷತ್ರ",
                    yogaLabel = "ಯೋಗ",
                    sunriseLabel = "ಸೂರ್ಯೋದಯ",
                    sunsetLabel = "ಸೂರ್ಯಾಸ್ತ",
                    abhijitLabel = "ಅಭಿಜಿತ್ ಮುಹೂರ್ತ",
                    rahuKaalLabel = "ರಾಹು ಕಾಲ",
                    viewOnCalendarAction = "ಕ್ಯಾಲೆಂಡರ್ ನೋಡಿ",
                    remindAction = "ಜ್ಞಾಪನೆ",
                    searchPlaceholder = "ಹಬ್ಬ, ರಜೆ ಅಥವಾ ತಿಥಿ ಹುಡುಕಿ...",
                    emptyResultsText = "ಈ ಫಿಲ್ಟರ್‌ಗೆ ಯಾವುದೇ ಹಬ್ಬ ಅಥವಾ ತಿಥಿ ಕಂಡುಬಂದಿಲ್ಲ.",
                    showMoreLabel = "ಹೆಚ್ಚು ನೋಡಿ",
                    showLessLabel = "ಕಡಿಮೆ ತೋರಿಸಿ",
                    allCalendarsLabel = "ಎಲ್ಲಾ ಕ್ಯಾಲೆಂಡರ್‌ಗಳು"
                )
                else -> LocalizedDatabaseUiLabels(
                    sectionTitle = "Regional Festivals, National Holidays & Auspicious Panchang",
                    sectionSubtitle = "Dynamically updates script rendering, festival lists, and live Panchang details for your selected language and region",
                    tabNational = "National Holidays",
                    tabRegional = "Regional Festivals",
                    tabAuspiciousPanchang = "Auspicious & Panchang",
                    nativeNumeralsLabel = "Native Numerals",
                    regionPrefix = "Region",
                    scriptPrefix = "Script",
                    calendarSystemPrefix = "Calendar System",
                    gazettedBadge = "Gazetted",
                    panIndiaBadge = "Pan-India",
                    siddhaBadge = "Siddha Yoga",
                    tithiLabel = "Tithi",
                    nakshatraLabel = "Nakshatra",
                    yogaLabel = "Yoga",
                    sunriseLabel = "Sunrise",
                    sunsetLabel = "Sunset",
                    abhijitLabel = "Abhijit Muhurat",
                    rahuKaalLabel = "Rahu Kaal",
                    viewOnCalendarAction = "Calendar",
                    remindAction = "Remind",
                    searchPlaceholder = "Search festival, holiday, or tithi...",
                    emptyResultsText = "No matching festivals or auspicious dates found.",
                    showMoreLabel = "Show all",
                    showLessLabel = "Show fewer",
                    allCalendarsLabel = "All Calendars"
                )
            }
        }
    }
}

/**
 * Localized National Holiday or Regional Festival record enriched with native-script title,
 * native-script date, localized description, and region prioritization metadata.
 */
data class LocalizedCalendarItem(
    val id: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val dateIso: String,
    val localizedDate: String,
    val localizedTitle: String,
    val englishTitle: String,
    val localizedDescription: String,
    val traditionLabel: String,
    val calendarSystem: IndianCalendarSystem,
    val calendarSystemLabel: String,
    val stateBadges: List<String>,
    val gazetted: Boolean,
    val isPanIndia: Boolean,
    val isPrimaryRegionMatch: Boolean,
    val significance: CulturalSignificance,
    val sourceHoliday: HolidayRecord
)

/**
 * Auspicious date (Ekadashi, Purnima, Amavasya, Pradosh, Sankashti, Sankranti, Shubh Muhurat)
 * enriched with live astronomical Panchang details computed for the active location & language.
 */
data class EnrichedAuspiciousPanchangDate(
    val id: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val dateIso: String,
    val localizedDate: String,
    val localizedTitle: String,
    val englishTitle: String,
    val category: AuspiciousDateCategory,
    val categoryLabel: String,
    val isGoldenSiddhaDay: Boolean,
    val tithiDisplay: String,
    val pakshaDisplay: String,
    val nakshatraDisplay: String,
    val yogaDisplay: String,
    val hinduMasaDisplay: String,
    val sunriseDisplay: String,
    val sunsetDisplay: String,
    val abhijitMuhuratDisplay: String,
    val rahuKaalDisplay: String,
    val auspiciousFor: String,
    val traditionNote: String
)

/**
 * Region- and language-reactive snapshot uniting National Holidays, Regional Indian Festivals,
 * and Auspicious Dates with full Panchang details.
 */
data class RegionalCalendarOverview(
    val year: Int,
    val language: IndianLanguage,
    val selectedState: IndianState,
    val effectiveRegionState: IndianState,
    val profile: LanguageCalendarProfile,
    val nationalHolidays: List<LocalizedCalendarItem>,
    val regionalFestivals: List<LocalizedCalendarItem>,
    val auspiciousPanchangDates: List<EnrichedAuspiciousPanchangDate>,
    val labels: LocalizedDatabaseUiLabels
) {
    val totalRecords: Int
        get() = nationalHolidays.size + regionalFestivals.size + auspiciousPanchangDates.size
}

/**
 * Comprehensive regional Indian festivals, national holidays, and auspicious Panchang database
 * that dynamically resolves native-script names, descriptions, dates, numerals, and astronomical
 * Panchang timings according to the active Indian language and state/region.
 */
object LocalizedRegionalCalendarDatabase {

    /**
     * Seven flagship Indian regional languages highlighted in the quick-switch localization bar,
     * plus English.
     */
    val flagshipLanguageCodes: List<String> = listOf("hi", "bn", "te", "mr", "ta", "gu", "kn", "en")

    private val panchangEnrichmentCache = ConcurrentHashMap<String, List<EnrichedAuspiciousPanchangDate>>()

    /**
     * Builds the unified, localized, region-aware overview for [year], [language], and [state].
     */
    fun buildOverview(
        year: Int,
        language: IndianLanguage,
        state: IndianState,
        useNativeNumerals: Boolean,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null
    ): RegionalCalendarOverview {
        val code = I18nLocaleManager.normalizeLanguageCode(language.code)
        val profile = LanguageHolidayMapper.profileFor(code)
        val effectiveRegion = if (state != IndianState.ALL_INDIA) state else profile.primaryState
        val labels = LocalizedDatabaseUiLabels.forLanguage(code)
        val allYearHolidays = RegionalCulturalGuide.allHolidaysForYear(year)

        // 1. National Holidays (Pan-India gazetted + major pan-India observances)
        val nationalHolidays = allYearHolidays
            .filter { it.isPanIndia() && (it.gazetted || it.significance == CulturalSignificance.NATIONAL) }
            .distinctBy { "${it.dateIso()}_${it.canonicalPreferenceKey()}" }
            .sortedWith(compareBy({ it.month }, { it.day }, { !it.gazetted }, { it.defaultName }))
            .map { rec ->
                toLocalizedCalendarItem(
                    record = rec,
                    language = language,
                    useNativeNumerals = useNativeNumerals,
                    isPrimaryRegionMatch = true
                )
            }

        // 2. Regional Indian Festivals dynamically prioritized for selected state + language region
        val targetRegionalStates = buildSet {
            if (state != IndianState.ALL_INDIA) add(state)
            addAll(profile.associatedStates)
        }
        val regionalCandidates = allYearHolidays
            .filter { !it.isPanIndia() }
            .filter { rec ->
                if (state != IndianState.ALL_INDIA) {
                    rec.states.contains(state) || rec.states.any { it in profile.associatedStates }
                } else if (profile.primaryState != IndianState.ALL_INDIA) {
                    rec.states.any { it in targetRegionalStates }
                } else {
                    true
                }
            }
            .distinctBy { "${it.dateIso()}_${it.canonicalPreferenceKey()}" }
            .sortedWith(
                compareBy<HolidayRecord>(
                    { rec -> !(state != IndianState.ALL_INDIA && rec.states.contains(state)) },
                    { rec -> !rec.states.any { it in profile.associatedStates } },
                    { it.month },
                    { it.day },
                    { it.defaultName }
                )
            )
            .map { rec ->
                val isPrimary = if (state != IndianState.ALL_INDIA) {
                    rec.states.contains(state)
                } else {
                    rec.states.any { it in profile.associatedStates }
                }
                toLocalizedCalendarItem(
                    record = rec,
                    language = language,
                    useNativeNumerals = useNativeNumerals,
                    isPrimaryRegionMatch = isPrimary
                )
            }

        // 3. Auspicious Dates enriched with live location-aware Panchang details
        val activeLat = latitude ?: effectiveRegion.centerLat
        val activeLon = longitude ?: effectiveRegion.centerLon
        val resolvedLoc = locationLabel?.takeIf { it.isNotBlank() } ?: effectiveRegion.displayName
        val auspiciousDates = computeEnrichedAuspiciousDates(
            year = year,
            language = language,
            state = effectiveRegion,
            useNativeNumerals = useNativeNumerals,
            latitude = activeLat,
            longitude = activeLon,
            locationLabel = resolvedLoc
        )

        return RegionalCalendarOverview(
            year = year,
            language = language,
            selectedState = state,
            effectiveRegionState = effectiveRegion,
            profile = profile,
            nationalHolidays = nationalHolidays,
            regionalFestivals = regionalCandidates,
            auspiciousPanchangDates = auspiciousDates,
            labels = labels
        )
    }

    /**
     * Resolves a localized description for a holiday across Hindi, Tamil, Telugu, Bengali,
     * Marathi, and English, falling back cleanly to the curated record description.
     */
    fun localizedDescriptionFor(record: HolidayRecord, languageCode: String): String {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        val key = record.canonicalPreferenceKey()
        localizedDescriptions[key]?.get(code)?.let { return it }
        if (code == "en") return record.description
        val title = record.localizedTitle(code)
        val regionText = if (record.isPanIndia()) {
            LocalizedDatabaseUiLabels.forLanguage(code).panIndiaBadge
        } else {
            record.states.take(2).joinToString(", ") { it.displayName }
        }
        return when (code) {
            "hi" -> "$title ($regionText) — ${record.tradition} परंपरा का प्रमुख पर्व व सांस्कृतिक उत्सव।"
            "ta" -> "$title ($regionText) — ${record.tradition} பாரம்பரியத்தின் முக்கிய விழா மற்றும் பண்பாட்டு நாள்."
            "te" -> "$title ($regionText) — ${record.tradition} సంప్రదాయానికి చెందిన ముఖ్యమైన పండుగ మరియు సాంస్కృతిక దినం."
            "bn" -> "$title ($regionText) — ${record.tradition} ঐতিহ্যের একটি গুরুত্বপূর্ণ উৎসব ও সাংস্কৃতিক দিন।"
            "mr" -> "$title ($regionText) — ${record.tradition} परंपरेतील प्रमुख सण आणि सांस्कृतिक उत्सव."
            "gu" -> "$title ($regionText) — ${record.tradition} પરંપરાનો મુખ્ય તહેવાર અને સાંસ્કૃતિક ઉત્સવ."
            "kn" -> "$title ($regionText) — ${record.tradition} ಪರಂಪರೆಯ ಪ್ರಮುಖ ಹಬ್ಬ ಮತ್ತು ಸಾಂಸ್ಕೃತಿಕ ದಿನ."
            else -> record.description
        }
    }

    private fun toLocalizedCalendarItem(
        record: HolidayRecord,
        language: IndianLanguage,
        useNativeNumerals: Boolean,
        isPrimaryRegionMatch: Boolean
    ): LocalizedCalendarItem {
        val cal = Calendar.getInstance().apply { set(record.year, record.month - 1, record.day) }
        val weekdayIdx = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        val formattedDate = I18nFormatter.formatFullDate(
            year = record.year,
            monthOneBased = record.month,
            day = record.day,
            weekdayIndexZeroSun = weekdayIdx,
            language = language,
            useNativeNumerals = useNativeNumerals
        )
        val calSys = record.calendarSystem()
        return LocalizedCalendarItem(
            id = record.id,
            year = record.year,
            month = record.month,
            day = record.day,
            dateIso = record.dateIso(),
            localizedDate = formattedDate,
            localizedTitle = record.localizedTitle(language.code),
            englishTitle = record.defaultName,
            localizedDescription = localizedDescriptionFor(record, language.code),
            traditionLabel = record.tradition,
            calendarSystem = calSys,
            calendarSystemLabel = calSys.localizedBadge(language.code),
            stateBadges = if (record.isPanIndia()) {
                listOf(LocalizedDatabaseUiLabels.forLanguage(language.code).panIndiaBadge)
            } else {
                record.states.map { it.displayName }
            },
            gazetted = record.gazetted,
            isPanIndia = record.isPanIndia(),
            isPrimaryRegionMatch = isPrimaryRegionMatch,
            significance = record.significance,
            sourceHoliday = record
        )
    }

    private fun computeEnrichedAuspiciousDates(
        year: Int,
        language: IndianLanguage,
        state: IndianState,
        useNativeNumerals: Boolean,
        latitude: Double,
        longitude: Double,
        locationLabel: String
    ): List<EnrichedAuspiciousPanchangDate> {
        val latBucket = (latitude * 10).toInt()
        val lonBucket = (longitude * 10).toInt()
        val cacheKey = "${year}_${language.code}_${state.code}_${useNativeNumerals}_${latBucket}_${lonBucket}"
        panchangEnrichmentCache[cacheKey]?.let { return it }

        val rawRecords = AuspiciousDatesDatabase.auspiciousDatesForYear(year, language.code)
        // Prioritize key observances per month (Golden Siddha, Ekadashi, Purnima, Amavasya, Sankranti, Pradosh, Sankashti)
        val enriched = rawRecords.map { rec ->
            val panchang = PanchangEngine.computeForDate(
                year = rec.year,
                monthOneBased = rec.month,
                day = rec.day,
                language = language,
                state = state,
                latitude = latitude,
                longitude = longitude,
                locationLabel = locationLabel
            )
            val cal = Calendar.getInstance().apply { set(rec.year, rec.month - 1, rec.day) }
            val weekdayIdx = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
            val formattedDate = I18nFormatter.formatFullDate(
                year = rec.year,
                monthOneBased = rec.month,
                day = rec.day,
                weekdayIndexZeroSun = weekdayIdx,
                language = language,
                useNativeNumerals = useNativeNumerals
            )
            EnrichedAuspiciousPanchangDate(
                id = rec.id,
                year = rec.year,
                month = rec.month,
                day = rec.day,
                dateIso = rec.dateIso(),
                localizedDate = formattedDate,
                localizedTitle = rec.localizedName,
                englishTitle = rec.defaultName,
                category = rec.category,
                categoryLabel = rec.category.localizedLabel(language.code),
                isGoldenSiddhaDay = rec.isGoldenSiddhaDay,
                tithiDisplay = panchang.tithiName,
                pakshaDisplay = panchang.pakshaName,
                nakshatraDisplay = panchang.nakshatraName,
                yogaDisplay = panchang.yogaName,
                hinduMasaDisplay = panchang.hinduMasaName,
                sunriseDisplay = I18nFormatter.formatDigits(panchang.sunriseTime, language, useNativeNumerals),
                sunsetDisplay = I18nFormatter.formatDigits(panchang.sunsetTime, language, useNativeNumerals),
                abhijitMuhuratDisplay = I18nFormatter.formatDigits(panchang.abhijitMuhurat, language, useNativeNumerals),
                rahuKaalDisplay = I18nFormatter.formatDigits(panchang.rahuKaal, language, useNativeNumerals),
                auspiciousFor = rec.auspiciousFor,
                traditionNote = rec.traditionNote
            )
        }
        panchangEnrichmentCache[cacheKey] = enriched
        return enriched
    }

    /**
     * Native-script cultural descriptions for National Holidays and major Regional Indian Festivals
     * across Hindi, Tamil, Telugu, Bengali, and Marathi.
     */
    private val localizedDescriptions: Map<String, Map<String, String>> = mapOf(
        "republic_day" to mapOf(
            "hi" to "26 जनवरी 1950 को भारतीय संविधान के लागू होने के उपलक्ष्य में राष्ट्रीय पर्व।",
            "ta" to "1950 ஜனவரி 26 அன்று இந்திய அரசியலமைப்பு நடைமுறைக்கு வந்ததைக் கொண்டாடும் தேசிய தினம்.",
            "te" to "జనవరి 26, 1950న భారత రాజ్యాంగం అమల్లోకి వచ్చిన సందర్భంగా జరుపుకునే జాతీయ దినోత్సవం.",
            "bn" to "২৬ জানুয়ারি ১৯৫০ সালে ভারতের সংবিধান কার্যকর হওয়ার স্মরণে জাতীয় প্রজাতন্ত্র দিবস।",
            "mr" to "२६ जानेवारी १९५० रोजी भारतीय राज्यघटना लागू झाल्याच्या स्मरणार्थ राष्ट्रीय सण.",
            "gu" to "૨૬ જાન્યુઆરી ૧૯૫૦ના રોજ ભારતીય બંધારણ અમલમાં આવ્યાની ઉજવણીનો રાષ્ટ્રીય પ્રજાસત્તાક દિન.",
            "kn" to "೨೬ ಜನವರಿ ೧೯೫೦ ರಂದು ಭಾರತದ ಸಂವಿಧಾನ ಜಾರಿಗೆ ಬಂದ ಸ್ಮರಣಾರ್ಥ ರಾಷ್ಟ್ರೀಯ ಗಣರಾಜ್ಯೋತ್ಸವ."
        ),
        "independence_day" to mapOf(
            "hi" to "15 अगस्त 1947 को भारत की स्वतंत्रता की पावन वर्षगांठ का राष्ट्रीय उत्सव।",
            "ta" to "1947 ஆகஸ்ட் 15 அன்று இந்தியா சுதந்திரம் பெற்றதை நினைவுகூரும் தேசிய சுதந்திர தினம்.",
            "te" to "ఆగస్టు 15, 1947న భారతదేశం స్వాతంత్ర్యం పొందిన శుభదినాన్ని స్మరించే జాతీయ పండుగ.",
            "bn" to "১৫ আগস্ট ১৯৪৭ সালে ভারতের স্বাধীনতা অর্জনের গৌরবময় জাতীয় স্বাধীনতা দিবস।",
            "mr" to "१५ ऑगस्ट १९४७ रोजी भारताला मिळालेल्या स्वातंत्र्याचा राष्ट्रीय उत्सव.",
            "gu" to "૧૫ ઓગસ્ટ ૧૯૪૭ના રોજ ભારતને મળેલી આઝાદીની ઉજવણીનો રાષ્ટ્રીય સ્વતંત્રતા દિવસ.",
            "kn" to "೧೫ ಆಗಸ್ಟ್ ೧೯೪೭ ರಂದು ಭಾರತವು ಸ್ವಾತಂತ್ರ್ಯ ಪಡೆದ ಪವಿತ್ರ ರಾಷ್ಟ್ರೀಯ ಸ್ವಾತಂತ್ರ್ಯ ದಿನಾಚರಣೆ."
        ),
        "gandhi_jayanti" to mapOf(
            "hi" to "राष्ट्रपिता महात्मा गांधी की जयंती एवं सत्य-अहिंसा के आदर्शों का राष्ट्रीय दिवस।",
            "ta" to "தேசத்தந்தை மகாத்மா காந்தியின் பிறந்தநாள் மற்றும் அகிம்சை தினம்.",
            "te" to "జాతిపిత మహాత్మా గాంధీ జయంతి మరియు అహింసా దినోత్సవం.",
            "bn" to "জাতির জনক মহাত্মা গান্ধীর জন্মজয়ন্তী ও অহিংসার জাতীয় দিবস।",
            "mr" to "राष्ट्रपिता महात्मा गांधी यांची जयंती आणि सत्य-अहिंसेचा राष्ट्रीय दिवस.",
            "gu" to "રાષ્ટ્રપિતા મહાત્મા ગાંધીની જન્મજયંતી અને સત્ય-અહિંસાના આદર્શોનો રાષ્ટ્રીય દિવસ.",
            "kn" to "ರಾಷ್ಟ್ರಪಿತ ಮಹಾತ್ಮ ಗಾಂಧಿ ಅವರ ಜಯಂತಿ ಹಾಗೂ ಸತ್ಯ-ಅಹಿಂಸೆಯ ರಾಷ್ಟ್ರೀಯ ದಿನ."
        ),
        "diwali" to mapOf(
            "hi" to "अंधकार पर प्रकाश और धर्म की विजय का महापर्व — लक्ष्मी पूजन एवं दीपदान।",
            "ta" to "இருளை நீக்கி ஒளியையும் நன்மையையும் கொண்டாடும் தீபாவளி திருநாள்.",
            "te" to "చీకటిపై వెలుగు విజయాన్ని చాటే దీపావళి మరియు లక్ష్మీ పూజ పండుగ.",
            "bn" to "অন্ধকারের ওপর আলোর বিজয় — দীপাবলি, আলোকসজ্জা ও শ্যামাপূজার মহোৎসব।",
            "mr" to "अंधारावर प्रकाशाच्या विजयाचा महासण — लक्ष्मीपूजन आणि दीपोत्सव.",
            "gu" to "અંધકાર પર પ્રકાશના વિજયનો મહાપર્વ — લક્ષ્મી પૂજન, ચોપડા પૂજન અને દીપોત્સવ.",
            "kn" to "ಕತ್ತಲೆಯ ಮೇಲೆ ಬೆಳಕಿನ ವಿಜಯದ ಮಹಾಹಬ್ಬ — ಲಕ್ಷ್ಮಿ ಪೂಜೆ ಮತ್ತು ದೀಪೋತ್ಸವ."
        ),
        "holi" to mapOf(
            "hi" to "वसंत ऋतु के आगमन, रंगों, उमंग और सद्भाव का पावन भारतीय पर्व।",
            "ta" to "வசந்த கால வரவேற்பு மற்றும் வண்ணங்களின் மகிழ்ச்சித் திருவிழா.",
            "te" to "వసంత ఋతువు రాకను స్వాగతించే రంగుల మరియు ఆనందాల పండుగ హోలీ.",
            "bn" to "বসন্তের আগমন, দোলযাত্রা ও রঙের আনন্দে ভরা মিলনোৎসব।",
            "mr" to "वसंत ऋतूचे स्वागत करणारा रंगपंचमी आणि आनंदाचा उत्सव.",
            "gu" to "વસંત ઋતુના સ્વાગત, હોલિકા દહન અને રંગોના આનંદનો પવિત્ર ઉત્સવ.",
            "kn" to "ವಸಂತ ಋತುವಿನ ಸ್ವಾಗತ, ಬಣ್ಣಗಳ ಸಂಭ್ರಮ ಮತ್ತು ಸೌಹಾರ್ದತೆಯ ಹೋಳಿ ಹಬ್ಬ."
        ),
        "pongal" to mapOf(
            "hi" to "तमिलनाडु का प्रसिद्ध सूर्य उपासना एवं नई फसल का चार दिवसीय महापर्व।",
            "ta" to "சூரிய பகவானுக்கும் உழவுக்கும் நன்றி செலுத்தும் தமிழர்களின் அறுவடைத் திருநாள்.",
            "te" to "తమిళనాడులో సూర్యభగవానుడికి కృతజ్ఞతలు తెలుపుతూ జరుపుకునే పంటల పండుగ.",
            "bn" to "তামিলনাড়ুর ঐতিহ্যবাহী সূর্য উপাসনা ও নতুন ফসলের মহোৎসব পঙ্গল।",
            "mr" to "तामिळनाडूतील सूर्यदेव आणि नव्या पिकाच्या कृतज्ञतेचा सण पोंगल.",
            "gu" to "તમિલનાડુનો સૂર્ય ઉપાસના અને નવા પાકની કૃતજ્ઞતાનો ચાર દિવસીય પોંગલ ઉત્સવ.",
            "kn" to "ತಮಿಳುನಾಡಿನ ಸೂರ್ಯ ಉಪಾಸನೆ ಹಾಗೂ ಸುಗ್ಗಿಯ ಸಂಭ್ರಮದ ಪವಿತ್ರ ಪೊಂಗಲ್ ಹಬ್ಬ."
        ),
        "makar_sankranti" to mapOf(
            "hi" to "सूर्य के मकर राशि में प्रवेश व उत्तरायण का पुण्य पर्व — स्नान, दान और तिल-गुड़।",
            "ta" to "சூரியன் மகர ராசியில் நுழையும் உத்தராயண புண்ணிய காலம்.",
            "te" to "సూర్యుడు మకర రాశిలోకి ప్రవేశించే ఉత్తరాయణ పుణ్యకాలం — భోగి, సంక్రాంతి, కనుమ.",
            "bn" to "সূর্যের মকর রাশিতে প্রবেশ ও পৌষ সংক্রান্তির পবিত্র স্নান ও পিঠা উৎসব।",
            "mr" to "सूर्याच्या मकर राशीत संक्रमणाचा सण — तिळगूळ घ्या गोड गोड बोला.",
            "gu" to "સૂર્યના મકર રાશિમાં પ્રવેશ અને ઉત્તરાયણનો પવિત્ર પર્વ — પતંગોત્સવ, તલ-ગોળ અને દાન.",
            "kn" to "ಸೂರ್ಯ ಮಕರ ರಾಶಿಗೆ ಪ್ರವೇಶಿಸುವ ಉತ್ತರಾಯಣ ಪುಣ್ಯಕಾಲ — ಎಳ್ಳು-ಬೆಲ್ಲ ಹಂಚುವ ಸುಗ್ಗಿ ಹಬ್ಬ."
        ),
        "ugadi" to mapOf(
            "hi" to "तेलुगु एवं कन्नड़ नव वर्ष का शुभ आरंभ — पंचांग श्रवण और उगादी पचड़ी।",
            "ta" to "தெலுங்கு மற்றும் கன்னட புத்தாண்டு திருநாள் — பஞ்சாங்க படனம்.",
            "te" to "తెలుగు నూతన సంవత్సర ప్రారంభం — షడ్రుచుల ఉగాది పచ్చడి మరియు పంచాంగ శ్రవణం.",
            "bn" to "তেলুগু ও কন্নড় নববর্ষের শুভ সূচনা — উগাদি উৎসব।",
            "mr" to "तेलुगू आणि कन्नड नववर्षाची शुभ सुरुवात — उगादी उत्सव.",
            "gu" to "તેલુગુ અને કન્નડ નવવર્ષનો શુભ આરંભ — ઉગાદી પચડી અને પંચાંગ શ્રવણ.",
            "kn" to "ಕನ್ನಡ ಮತ್ತು ತೆಲುಗು ಹೊಸ ವರ್ಷದ ಶುಭಾರಂಭ — ಬೇವು-ಬೆಲ್ಲ ಸೇವನೆ ಮತ್ತು ಪಂಚಾಂಗ ಶ್ರವಣ."
        ),
        "gudi_padwa" to mapOf(
            "hi" to "चैत्र शुक्ल प्रतिपदा को महाराष्ट्र में नव वर्ष और गुड़ी पूजन का पर्व।",
            "ta" to "மகாராஷ்டிராவில் கொண்டாடப்படும் மராத்தி புத்தாண்டு திருவிழா.",
            "te" to "మహారాష్ట్రలో చైత్ర శుక్ల పాడ్యమి నాడు జరుపుకునే మరాఠీ నూతన సంవత్సరం.",
            "bn" to "মহারাষ্ট্রের ঐতিহ্যবাহী নববর্ষ ও গুড়ি পূজার উৎসব।",
            "mr" to "चैत्र शुद्ध प्रतिपदेला मराठी नववर्षाची सुरुवात — दारी गुढी उभारून स्वागत.",
            "gu" to "ચૈત્ર સુદ એકમના રોજ મહારાષ્ટ્રમાં નવવર્ષ અને ગુડી પૂજનનો શુભ ઉત્સવ.",
            "kn" to "ಚೈತ್ರ ಶುಕ್ಲ ಪಾಡ್ಯಮಿಯಂದು ಮಹಾರಾಷ್ಟ್ರದಲ್ಲಿ ಆಚರಿಸುವ ಯುಗಾದಿ/ಗುಡಿ ಪಾಡ್ವ ಹೊಸ ವರ್ಷ."
        ),
        "durga_puja" to mapOf(
            "hi" to "माँ दुर्गा की आराधना और शक्ति की विजय का बंगाल व पूर्वोत्तर का महापर्व।",
            "ta" to "துர்கா தேவியின் வெற்றியையும் சக்தியையும் கொண்டாடும் சாரதா நவராத்திரி விழா.",
            "te" to "దుర్గాదేవి ఆరాధన మరియు శక్తి విజయాన్ని చాటే శరన్నవరాత్రి మహోత్సవం.",
            "bn" to "বাঙালির শ্রেষ্ঠ উৎসব শারদীয় দুর্গাপূজা — মহাষষ্ঠী থেকে বিজয়া দশমী।",
            "mr" to "माँ दुर्गेच्या आराधनेचा आणि शक्तीच्या विजयाचा महासण दुर्गापूजा.",
            "gu" to "મા દુર્ગાની આરાધના અને શક્તિના વિજયનો બંગાળ અને પૂર્વોત્તર ભારતનો મહાપર્વ.",
            "kn" to "ಶಕ್ತಿ ಸ್ವರೂಪಿಣಿ ದುರ್ಗಾದೇವಿಯ ಆರಾಧನೆಯ ಶರನ್ನವರಾತ್ರಿ ಹಾಗೂ ದುರ್ಗಾ ಪೂಜೆ ಮಹೋತ್ಸವ."
        ),
        "durga_puja_ashtami" to mapOf(
            "hi" to "माँ दुर्गा की आराधना और शक्ति की विजय का बंगाल व पूर्वोत्तर का महापर्व (महाष्टमी)।",
            "ta" to "துர்கா தேவியின் வெற்றியையும் சக்தியையும் கொண்டாடும் சாரதா நவராத்திரி மகா அஷ்டமி விழா.",
            "te" to "దుర్గాదేవి ఆరాధన మరియు శక్తి విజయాన్ని చాటే మహాష్టమి / దుర్గా పూజ ఉత్సవం.",
            "bn" to "শারদীয় দুর্গাপূজার মহাষ্টমী — অঞ্জলি, কুমারী পূজা ও ঢাক-ধুনুচি উৎসব।",
            "mr" to "दुर्गापूजेची महाअष्टमी — शक्तीची उपासना आणि सांस्कृतिक उत्सव.",
            "gu" to "શારદીય દુર્ગાપૂજાની મહાષ્ટમી — મા શક્તિની આરાધના અને સાંસ્કૃતિક ઉત્સવ.",
            "kn" to "ಶಾರದೀಯ ದುರ್ಗಾ ಪೂಜೆಯ ಮಹಾಷ್ಟಮಿ — ದೇವಿ ಆರಾಧನೆ ಮತ್ತು ಸಾಂಸ್ಕೃತಿಕ ಸಂಭ್ರಮ."
        ),
        "pohela_boishakh" to mapOf(
            "hi" to "बंगाली नव वर्ष 'पोइला बैशाख' — हालखाता, मंगल शोभायात्रा और सांस्कृतिक उत्सव।",
            "ta" to "வங்காளப் புத்தாண்டு 'பொஹெலா போய்சாக்' கலாச்சார திருநாள்.",
            "te" to "బెంగాలీ నూతన సంవత్సరం 'పొహెలా బొయిశాఖ్' సాంస్కృతిక వేడుక.",
            "bn" to "শুভ নববর্ষ — বাংলা পঞ্জিকার প্রথম দিন, হালখাতা ও সাংস্কৃতিক আনন্দোৎসব।",
            "mr" to "बंगाली नववर्ष 'पोहेला बैशाख' आणि सांस्कृतिक आनंदोत्सव.",
            "gu" to "બંગાળી નવવર્ષ 'પોહેલા વૈશાખ' — હાલખાતા અને સાંસ્કૃતિક ઉત્સવ.",
            "kn" to "ಬಂಗಾಳಿ ಹೊಸ ವರ್ಷ 'ಪೊಹೆಲಾ ಬೋಯಿಶಾಖ್' ಸಾಂಸ್ಕೃತಿಕ ಹಬ್ಬ."
        ),
        "ganesh_chaturthi" to mapOf(
            "hi" to "विघ्नहर्ता श्री गणेश के जन्मोत्सव पर स्थापना, आरती और मोदक प्रसाद।",
            "ta" to "விநாயகர் சதுர்த்தி — தடைகளை நீக்கும் விநாயகப் பெருமானின் திருவிழா.",
            "te" to "విఘ్నాలను తొలగించే శ్రీ వినాయక చవితి పూజ మరియు ఉత్సవం.",
            "bn" to "বিঘ্নহর্তা শ্রী গণেশের আরাধনা ও গণেশ চতুর্থী উৎসব।",
            "mr" to "विघ्नहर्ता श्री गणरायाचे आगमन, पूजा, आरती आणि मोदकांचा नैवेद्य.",
            "gu" to "વિઘ્નહર્તા શ્રી ગણેશજીની સ્થાપના, પૂજા, આરતી અને મોદક પ્રસાદનો ઉત્સવ.",
            "kn" to "ವಿಘ್ನನಿವಾರಕ ಶ್ರೀ ಗಣೇಶ ಚತುರ್ಥಿ — ಗಣಪತಿ ಪೂಜೆ, ಆರತಿ ಮತ್ತು ಮೋದಕ ಪ್ರಸಾದ."
        ),
        "puthandu" to mapOf(
            "hi" to "तमिल सौर नव वर्ष 'पुत्तांडु' — चिथिरै मास का प्रथम मंगल दिवस।",
            "ta" to "சித்திரை முதல் நாளில் கொண்டாடப்படும் இனிய தமிழ் புத்தாண்டு.",
            "te" to "చిత్తిరై మాసం మొదటి రోజున జరుపుకునే తమిళ నూతన సంవత్సరం పుత్తాండు.",
            "bn" to "তামিল সৌর নববর্ষ 'পুত্তান্ডু' — চিত্তিরাই মাসের প্রথম শুভ দিন।",
            "mr" to "तामिळ सौर नववर्ष 'पुत्तांडू' — चिथिरै महिन्याचा पहिला मंगल दिवस.",
            "gu" to "તમિલ સૌર નવવર્ષ 'પુત્તાંડુ' — ચિત્તિરાઈ માસનો પ્રથમ મંગળ દિવસ.",
            "kn" to "ತಮಿಳು ಸೌರ ಹೊಸ ವರ್ಷ 'ಪುತ್ತಾಂಡು' — ಚಿತ್ತಿರೈ ಮಾಸದ ಮೊದಲ ಶುಭ ದಿನ."
        ),
        "bathukamma" to mapOf(
            "hi" to "तेलंगाना का रंग-बिरंगा पुष्प उत्सव — देवी गौरी की आराधना।",
            "ta" to "தெலங்கானாவின் வண்ணமயமான மலர் திருவிழா பதுகம்மா.",
            "te" to "తెలంగాణ ఆడపడుచుల పూల పండుగ బతుకమ్మ — గౌరమ్మ ఆరాధన.",
            "bn" to "তেলেঙ্গানার ঐতিহ্যবাহী রঙিন পুষ্প উৎসব বথুকাম্মা।",
            "mr" to "तेलंगणातील रंगीबेरंगी फुलांचा उत्सव बथुकम्मा.",
            "gu" to "તેલંગાણાનો રંગબેરંગી પુષ્પ ઉત્સવ બથુકમ્મા — દેવી ગૌરીની આરાધના.",
            "kn" to "ತೆಲಂಗಾಣದ ವರ್ಣರಂಜಿತ ಹೂವಿನ ಹಬ್ಬ ಬತುಕಮ್ಮ — ಗೌರಿ ದೇವಿಯ ಆರಾಧನೆ."
        ),
        "maharashtra_gujarat_day" to mapOf(
            "hi" to "1 मई 1960 को महाराष्ट्र और गुजरात राज्यों के गठन का गौरवशाली स्थापना दिवस।",
            "ta" to "1960 மே 1 அன்று மகாராஷ்டிரா மற்றும் குஜராத் மாநிலங்கள் உருவான தினம்.",
            "te" to "మే 1, 1960న మహారాష్ట్ర మరియు గుజరాత్ రాష్ట్రాల అవతరణ దినోత్సవం.",
            "bn" to "১ মে ১৯৬০ সালে মহারাষ্ট্র ও গুজরাট রাজ্য প্রতিষ্ঠা দিবস।",
            "mr" to "१ मे १९६० रोजी संयुक्त महाराष्ट्र आणि गुजरात राज्यांच्या स्थापनेचा गौरवशाली दिन.",
            "gu" to "૧ મે ૧૯૬૦ના રોજ ગુજરાત અને મહારાષ્ટ્ર રાજ્યોની સ્થાપનાનો ગૌરવશાળી દિવસ.",
            "kn" to "೧ ಮೇ ೧೯೬೦ ರಂದು ಮಹಾರಾಷ್ಟ್ರ ಮತ್ತು ಗುಜರಾತ್ ರಾಜ್ಯಗಳ ಸ್ಥಾಪನಾ ದಿನ."
        ),
        "karnataka_rajyotsava" to mapOf(
            "hi" to "1 नवंबर 1956 को कर्नाटक, केरल और मध्य भारत राज्यों के पुनर्गठन का स्थापना दिवस।",
            "ta" to "நவம்பர் 1 கர்நாடக ராஜ்யோத்சவா மற்றும் கேரளப் பிறவி மாநில உருவாக்க தினம்.",
            "te" to "నవంబర్ 1న కర్ణాటక రాజ్యోత్సవ, కేరళ పిరవి మరియు ఆంధ్ర రాష్ట్ర అవతరణ దినోత్సవం.",
            "bn" to "১ নভেম্বর কর্ণাটক রাজ্যোৎসব ও কেরালা পিরাভি রাজ্য প্রতিষ্ঠা দিবস।",
            "mr" to "१ नोव्हेंबर कर्नाटक राज्योत्सव, केरळ पिरावी आणि राज्य स्थापना दिन.",
            "gu" to "૧ નવેમ્બર કર્ણાટક રાજ્યોત્સવ, કેરળ પિરાવી અને રાજ્ય સ્થાપના દિવસ.",
            "kn" to "ನವೆಂಬರ್ ೧ — ಕನ್ನಡ ನಾಡು ಕರ್ನಾಟಕ ರಾಜ್ಯೋತ್ಸವ ಹಾಗೂ ಭಾಷಾವಾರು ರಾಜ್ಯ ಸ್ಥಾಪನಾ ದಿನ."
        ),
        "utkala_dibasa" to mapOf(
            "hi" to "1 अप्रैल 1936 को ओडिशा राज्य के गठन का ऐतिहासिक उत्कल दिवस।",
            "ta" to "ஏப்ரல் 1 ஒடிசா மாநில உருவாக்க தினம் (உத்கல் திவாஸ்).",
            "te" to "ఏప్రిల్ 1న ఒడిశా రాష్ట్ర అవతరణ దినోత్సవం (ఉత్కళ దివస్).",
            "bn" to "১ এপ্রিল ১৯৩৬ সালে ওড়িশা রাজ্য গঠনের ঐতিহাসিক উৎকল দিবস।",
            "mr" to "१ एप्रिल १९३६ रोजी ओडिशा राज्याच्या स्थापनेचा उत्कल दिवस.",
            "gu" to "૧ એપ્રિલ ૧૯૩૬ના રોજ ઓડિશા રાજ્યની સ્થાપનાનો ઉત્કલ દિવસ.",
            "kn" to "ಏಪ್ರಿಲ್ ೧, ೧೯೩೬ ರಂದು ಒಡಿಶಾ ರಾಜ್ಯ ಸ್ಥಾಪನೆಯಾದ ಐತಿಹಾಸಿಕ ಉತ್ಕಲ ದಿವಸ."
        ),
        "telangana_formation_day" to mapOf(
            "hi" to "2 जून 2014 को तेलंगाना राज्य के गठन का स्थापना दिवस।",
            "ta" to "ஜூன் 2 தெலங்கானா மாநில உருவாக்க தினம்.",
            "te" to "జూన్ 2, 2014న తెలంగాణ రాష్ట్ర అవతరణ జరిగిన గౌరవ దినోత్సవం.",
            "bn" to "২ জুন তেলেঙ্গানা রাজ্য প্রতিষ্ঠা দিবস।",
            "mr" to "२ जून तेलंगणा राज्य स्थापना दिवस.",
            "gu" to "૨ જૂન તેલંગાણા રાજ્ય સ્થાપના દિવસ.",
            "kn" to "ಜೂನ್ ೨ — ತೆಲಂಗಾಣ ರಾಜ್ಯ ಸ್ಥಾಪನಾ ದಿನ."
        ),
        "eid_ul_fitr" to mapOf(
            "hi" to "रमज़ान के पावन माह के समापन पर भाईचारे, दान और उल्लास का पर्व ईद-उल-फ़ितर।",
            "ta" to "ரமலான் நோன்பு நிறைவைக் கொண்டாடும் ஈகைத் திருநாள் ஈத்-உல்-பித்ர்.",
            "te" to "రంజాన్ ఉపవాస మాసం ముగింపులో జరుపుకునే సోదరభావ పండుగ ఈద్-ఉల్-ఫితర్.",
            "bn" to "পবিত্র রমজান মাস শেষে আনন্দ, ভ্রাতৃত্ব ও দানের মহোৎসব ঈদ-উল-ফিতর।",
            "mr" to "रमजान महिन्याच्या समाप्तीनंतर बंधुभाव आणि आनंदाचा सण ईद-उल-फित्र.",
            "gu" to "પવિત્ર રમઝાન માસની પૂર્ણાહુતિ પર ભાઈચારો, દાન અને આનંદનો તહેવાર ઈદ-ઉલ-ફિત્ર.",
            "kn" to "ಪವಿತ್ರ ರಂಜಾನ್ ಮಾಸದ ಸಮಾಪ್ತಿಯ ನಂತರ ಭ್ರಾತೃತ್ವ, ದಾನ ಮತ್ತು ಸಂತೋಷದ ಹಬ್ಬ ಈದ್-ಉಲ್-ಫಿತ್ರ್."
        ),
        "christmas" to mapOf(
            "hi" to "प्रभु यीशु के जन्मदिन पर प्रेम, शांति और करुणा का राष्ट्रीय अवकाश।",
            "ta" to "இயேசு கிறிஸ்துவின் பிறப்பை அன்பு மற்றும் அமைதியுடன் கொண்டாடும் கிறிஸ்துமஸ்.",
            "te" to "యేసుక్రీస్తు జన్మదినాన్ని ప్రేమ మరియు శాంతితో జరుపుకునే క్రిస్మస్ పండుగ.",
            "bn" to "যিশু খ্রিষ্টের জন্মদিনে শান্তি ও ভালোবাসার বড়দিন উৎসব।",
            "mr" to "प्रभू येशू ख्रिस्तांच्या जन्मोत्सवानिमित्त प्रेम व शांतीचा नाताळ सण.",
            "gu" to "પ્રભુ ઈસુ ખ્રિસ્તના જન્મદિન નિમિત્તે પ્રેમ, શાંતિ અને કરુણાનો નાતાલ તહેવાર.",
            "kn" to "ಯೇಸು ಕ್ರಿಸ್ತರ ಜನ್ಮದಿನದಂದು ಪ್ರೀತಿ, ಶಾಂತಿ ಮತ್ತು ಕರುಣೆಯ ಕ್ರಿಸ್‌ಮಸ್ ಹಬ್ಬ."
        ),
        "guru_nanak_jayanti" to mapOf(
            "hi" to "सिख धर्म के प्रथम गुरु श्री गुरु नानक देव जी का पावन प्रकाश पर्व।",
            "ta" to "சீக்கிய மத நிறுவனர் குரு நானக் தேவ் ஜியின் பிறந்தநாள் பிரகாஷ் பர்வ்.",
            "te" to "సిక్కు మత స్థాపకులు గురు నానక్ దేవ్ జీ ప్రకాశ పర్వం.",
            "bn" to "শিখ ধর্মের প্রবর্তক গুরু নানক দেবজির পবিত্র জন্মজয়ন্তী।",
            "mr" to "शीख धर्माचे प्रथम गुरू श्री गुरू नानक देव यांची पावन जयंती.",
            "gu" to "શીખ ધર્મના પ્રથમ ગુરુ શ્રી ગુરુ નાનક દેવજીનો પાવન પ્રકાશ પર્વ.",
            "kn" to "ಸಿಖ್ ಧರ್ಮದ ಸ್ಥಾಪಕ ಗುರು ನಾನಕ್ ದೇವ್ ಜೀ ಅವರ ಪವಿತ್ರ ಜಯಂತಿ."
        )
    )
}
