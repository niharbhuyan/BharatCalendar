package com.example.data.holidays

import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguage

/**
 * Vedic Tithi classification (Nanda, Bhadra, Jaya, Rikta, Purna) and ruling Devata.
 */
enum class VedicTithiGroup(val isAuspicious: Boolean) {
    NANDA(true),   // 1, 6, 11 — Joy & celebration
    BHADRA(true),  // 2, 7, 12 — Welfare & travel
    JAYA(true),    // 3, 8, 13 — Victory & enterprise
    RIKTA(false),  // 4, 9, 14 — Avoid major new beginnings; good for spiritual discipline
    PURNA(true)    // 5, 10, 15/30 — Completeness & fulfillment
}

/**
 * Vedic Nakshatra Gana (temperament) classification.
 */
enum class VedicNakshatraGana {
    DEVA,      // Divine, gentle, auspicious
    MANUSHYA,  // Human, balanced, worldly endeavors
    RAKSHASA   // Dynamic, fierce, decisive action
}

/**
 * Vedic Yoga and Karana auspiciousness nature.
 */
enum class VedicLimbNature(val isAuspicious: Boolean) {
    SHUBH(true),
    MADHYAM(true),
    ASHUBH_CAUTION(false)
}

/**
 * Parsed minute window (0..1440 from midnight IST) for drawing the Daylight Auspicious vs
 * Rahu Kalam Visual Timeline Bar.
 */
data class ParsedTimingInterval(
    val kind: PanchangTimingKind,
    val title: String,
    val rawRange: String,
    val startMinute: Int,
    val endMinute: Int,
    val isAuspicious: Boolean
) {
    val durationMinutes: Int
        get() = (endMinute - startMinute).coerceAtLeast(1)
}

/**
 * Rich, fully localized Vedic Panchang detail bundle for any selected date.
 */
data class VedicPanchangDetailBundle(
    val languageCode: String,
    // Tithi details
    val tithiGroup: VedicTithiGroup,
    val tithiGroupLabel: String,
    val tithiDeityLabel: String,
    val tithiGuidance: String,
    // Nakshatra details
    val nakshatraGana: VedicNakshatraGana,
    val nakshatraGanaLabel: String,
    val nakshatraRulerLabel: String,
    val nakshatraGuidance: String,
    // Yoga details
    val yogaNature: VedicLimbNature,
    val yogaNatureLabel: String,
    val yogaGuidance: String,
    // Karana details
    val karanaNature: VedicLimbNature,
    val karanaTypeLabel: String,
    val isVishtiBhadra: Boolean,
    val karanaGuidance: String,
    // Rahu Kalam & Solar Timeline details
    val sunriseMinute: Int,
    val sunsetMinute: Int,
    val rahuKaalSlot: PanchangTimingSlot?,
    val rahuKaalInterval: ParsedTimingInterval?,
    val rahuKaalWeekdayRule: String,
    val parsedAuspiciousIntervals: List<ParsedTimingInterval>,
    val parsedInauspiciousIntervals: List<ParsedTimingInterval>,
    // UI Section Labels
    val uiLabels: VedicPanchangDetailUiLabels
)

/**
 * Localized UI labels for the Daily Vedic Panchang Detail View across all 23 supported languages.
 */
data class VedicPanchangDetailUiLabels(
    val detailViewTitle: String,
    val detailViewSubtitle: String,
    val openDetailViewButton: String,
    val deityLabel: String,
    val rulerPlanetLabel: String,
    val tithiGroupHeading: String,
    val nakshatraGanaHeading: String,
    val yogaNatureHeading: String,
    val karanaTypeHeading: String,
    val rahuKalamSpotlightTitle: String,
    val rahuKalamAvoidNote: String,
    val daylightTimelineTitle: String,
    val daylightTimelineSubtitle: String,
    val durationLabel: String,
    val minutesUnit: String,
    val filterAllTimings: String,
    val filterAuspiciousOnly: String,
    val filterInauspiciousOnly: String,
    val bhadraCautionBadge: String
)

/**
 * Multi-language Vedic Panchang astronomical & shastric detail catalog supporting all 23
 * Indian languages (English + all 22 Constitutional Scheduled Languages).
 */
object VedicPanchangDetailCatalog {

    private fun isDevanagari(code: String): Boolean =
        code in setOf("hi", "mr", "sa", "ne", "mai", "kok", "doi", "brx")

    // 9 Nakshatra planetary lords repeating in cycle (0..26 -> index % 9):
    // 0=Ketu, 1=Shukra (Venus), 2=Surya (Sun), 3=Chandra (Moon), 4=Mangala (Mars),
    // 5=Rahu, 6=Guru (Jupiter), 7=Shani (Saturn), 8=Budha (Mercury)
    private val nakshatraGrahaEn = listOf(
        "Ketu", "Shukra (Venus)", "Surya (Sun)", "Chandra (Moon)", "Mangala (Mars)",
        "Rahu", "Guru (Jupiter)", "Shani (Saturn)", "Budha (Mercury)"
    )
    private val nakshatraGrahaDeva = listOf(
        "केतु", "शुक्र", "सूर्य", "चंद्र", "मंगल", "राहु", "बृहस्पति (गुरु)", "शनि", "बुध"
    )
    private val nakshatraGrahaBn = listOf(
        "কেতু", "শুক্র", "সূর্য", "চন্দ্র", "মঙ্গল", "রাহু", "বৃহস্পতি", "শনি", "বুধ"
    )
    private val nakshatraGrahaAs = listOf(
        "কেতু", "শুক্র", "সূৰ্য", "চন্দ্ৰ", "মংগল", "ৰাহু", "বৃহস্পতি", "শনি", "বুধ"
    )
    private val nakshatraGrahaOr = listOf(
        "କେତୁ", "ଶୁକ୍ର", "ସୂର୍ଯ୍ୟ", "ଚନ୍ଦ୍ର", "ମଙ୍ଗଳ", "ରାହୁ", "ବୃହସ୍ପତି", "ଶନି", "ବୁଧ"
    )
    private val nakshatraGrahaTe = listOf(
        "కేతువు", "శుక్రుడు", "సూర్యుడు", "చంద్రుడు", "కుజుడు", "రాహువు", "గురువు", "శని", "బుధుడు"
    )
    private val nakshatraGrahaTa = listOf(
        "கேது", "சுக்கிரன்", "சூரியன்", "சந்திரன்", "செவ்வாய்", "ராகு", "குரு (வியாழன்)", "சனி", "புதன்"
    )
    private val nakshatraGrahaKn = listOf(
        "ಕೇತು", "ಶುಕ್ರ", "ಸೂರ್ಯ", "ಚಂದ್ರ", "ಮಂಗಳ", "ರಾಹು", "ಗುರು", "ಶನಿ", "ಬುಧ"
    )
    private val nakshatraGrahaMl = listOf(
        "കേതു", "ശുക്രൻ", "സൂര്യൻ", "ചന്ദ്രൻ", "ചൊവ്വ", "രാഹു", "വ്യാഴം", "ശനി", "ബുധൻ"
    )
    private val nakshatraGrahaGu = listOf(
        "કેતુ", "શુક્ર", "સૂર્ય", "ચંદ્ર", "મંગળ", "રાહુ", "ગુરુ", "શનિ", "બુધ"
    )
    private val nakshatraGrahaPa = listOf(
        "ਕੇਤੂ", "ਸ਼ੁੱਕਰ", "ਸੂਰਜ", "ਚੰਦਰਮਾ", "ਮੰਗਲ", "ਰਾਹੂ", "ਗੁਰੂ", "ਸ਼ਨੀ", "ਬੁੱਧ"
    )
    private val nakshatraGrahaUr = listOf(
        "کیتو", "زہرہ (شکر)", "سورج", "چاند", "مریخ (منگل)", "راہو", "مشتری (گرو)", "زحل (شنی)", "عطارد (بدھ)"
    )

    // Gana for each of the 27 Nakshatras (0..26)
    private val nakshatraGanaTable: List<VedicNakshatraGana> = listOf(
        VedicNakshatraGana.DEVA,      // 0 Ashwini
        VedicNakshatraGana.MANUSHYA,  // 1 Bharani
        VedicNakshatraGana.RAKSHASA,  // 2 Krittika
        VedicNakshatraGana.MANUSHYA,  // 3 Rohini
        VedicNakshatraGana.DEVA,      // 4 Mrigashira
        VedicNakshatraGana.MANUSHYA,  // 5 Ardra
        VedicNakshatraGana.DEVA,      // 6 Punarvasu
        VedicNakshatraGana.DEVA,      // 7 Pushya
        VedicNakshatraGana.RAKSHASA,  // 8 Ashlesha
        VedicNakshatraGana.RAKSHASA,  // 9 Magha
        VedicNakshatraGana.MANUSHYA,  // 10 Purva Phalguni
        VedicNakshatraGana.MANUSHYA,  // 11 Uttara Phalguni
        VedicNakshatraGana.DEVA,      // 12 Hasta
        VedicNakshatraGana.RAKSHASA,  // 13 Chitra
        VedicNakshatraGana.DEVA,      // 14 Swati
        VedicNakshatraGana.RAKSHASA,  // 15 Vishakha
        VedicNakshatraGana.DEVA,      // 16 Anuradha
        VedicNakshatraGana.RAKSHASA,  // 17 Jyeshtha
        VedicNakshatraGana.RAKSHASA,  // 18 Mula
        VedicNakshatraGana.MANUSHYA,  // 19 Purva Ashadha
        VedicNakshatraGana.MANUSHYA,  // 20 Uttara Ashadha
        VedicNakshatraGana.DEVA,      // 21 Shravana
        VedicNakshatraGana.RAKSHASA,  // 22 Dhanishta
        VedicNakshatraGana.RAKSHASA,  // 23 Shatabhisha
        VedicNakshatraGana.MANUSHYA,  // 24 Purva Bhadrapada
        VedicNakshatraGana.MANUSHYA,  // 25 Uttara Bhadrapada
        VedicNakshatraGana.DEVA       // 26 Revati
    )

    // Caution Yogas among the 27 Nitya Yogas (0-based indices):
    // 0=Vishkambha, 5=Atiganda, 8=Shula, 9=Ganda, 12=Vyaghata, 14=Vajra, 16=Vyatipata, 18=Parigha, 26=Vaidhriti
    private val cautionYogaIndices = setOf(0, 5, 8, 9, 12, 14, 16, 18, 26)

    // 16 Tithi Deities (1..15 + Amavasya)
    private val tithiDeitiesEn = listOf(
        "Agni (Sacred Fire)", "Brahma (Creator)", "Gauri (Devi Parvati)", "Ganesha (Vighnaharta)",
        "Naga (Serpent Deities)", "Kartikeya (Skanda)", "Surya (Sun God)", "Shiva (Rudra)",
        "Durga (Ambika)", "Yama (Dharma Raja)", "Vishvadevas / Vishnu", "Hari (Lord Vishnu)",
        "Kamadeva / Shiva Pradosh", "Shiva (Kala Bhairava)", "Chandra (Full Moon)", "Pitris (Ancestors)"
    )
    private val tithiDeitiesDeva = listOf(
        "अग्नि", "ब्रह्मा", "गौरी", "गणेश", "नाग देवता", "कार्तिकेय", "सूर्य", "शिव (रुद्र)",
        "दुर्गा", "धर्मराज (यम)", "विश्वेदेव / विष्णु", "श्रीहरि विष्णु", "कामदेव / शिव", "शिव (भैरव)", "चन्द्रमा", "पितृ देवता"
    )
    private val tithiDeitiesBn = listOf(
        "অগ্নি", "ব্রহ্মা", "গৌরী", "গণেশ", "নাগ দেবতা", "কার্তিক", "সূর্য", "শিব (রুদ্র)",
        "দুর্গা", "ধর্মরাজ", "বিশ্বেদেব / বিষ্ণু", "শ্রীহরি বিষ্ণু", "কামদেব / শিব", "শিব (ভৈরব)", "চন্দ্র", "পিতৃপুরুষ"
    )
    private val tithiDeitiesAs = listOf(
        "অগ্নি", "ব্ৰহ্মা", "গৌৰী", "গণেশ", "নাগ দেৱতা", "কাৰ্তিক", "সূৰ্য", "শিৱ",
        "দুৰ্গা", "ধৰ্মৰাজ", "বিষ্ণু", "শ্ৰীহৰি বিষ্ণু", "শিৱ (প্ৰদোষ)", "শিৱ (ভৈৰৱ)", "চন্দ্ৰ", "পিতৃপুৰুষ"
    )
    private val tithiDeitiesOr = listOf(
        "ଅଗ୍ନି", "ବ୍ରହ୍ମା", "ଗୌରୀ", "ଗଣେଶ", "ନାଗ ଦେବତା", "କାର୍ତ୍ତିକେୟ", "ସୂର୍ଯ୍ୟ", "ଶିବ (ରୁଦ୍ର)",
        "ଦୁର୍ଗା", "ଧର୍ମରାଜ", "ବିষ্ণୁ", "ଶ୍ରୀହରି ବିଷ୍ଣୁ", "ଶିବ (ପ୍ରଦୋଷ)", "ଶିବ (ଭୈରବ)", "ଚନ୍ଦ୍ର", "ପିତୃ ଦେବତା"
    )
    private val tithiDeitiesTe = listOf(
        "అగ్ని", "బ్రహ్మ", "గౌరీ దేవి", "వినాయకుడు", "నాగ దేవతలు", "కుమారస్వామి", "సూర్యుడు", "శివుడు",
        "దుర్గా దేవి", "ధర్మరాజు", "విష్ణువు", "శ్రీహరి", "శివుడు (ప్రదోషం)", "కాలభైరవుడు", "చంద్రుడు", "పితృ దేవతలు"
    )
    private val tithiDeitiesTa = listOf(
        "அக்னி", "பிரம்மா", "கௌரி தேவி", "விநாயகர்", "நாக தேவதை", "முருகன் (கார்த்திகேயன்)", "சூரியன்", "சிவன்",
        "துர்க்கை", "தர்மராஜன்", "மகாவிஷ்ணு", "ஸ்ரீஹரி", "சிவன் (பிரதோஷம்)", "பைரவர்", "சந்திரன்", "பித்ருக்கள்"
    )
    private val tithiDeitiesKn = listOf(
        "ಅಗ್ನಿ", "ಬ್ರಹ್ಮ", "ಗೌರಿ", "ಗಣೇಶ", "ನಾಗ ದೇವತೆ", "ಕಾರ್ತಿಕೇಯ", "ಸೂರ್ಯ", "ಶಿವ (ರುದ್ರ)",
        "ದುರ್ಗಾ", "ಧರ್ಮರಾಜ", "ವಿಷ್ಣು", "ಶ್ರೀಹರಿ", "ಶಿವ (ಪ್ರದೋಷ)", "ಕಾಲಭೈರವ", "ಚಂದ್ರ", "ಪಿತೃ ದೇವತೆ"
    )
    private val tithiDeitiesMl = listOf(
        "അഗ്നി", "ബ്രഹ്മാവ്", "ഗൗരി", "ഗണപതി", "നാഗദേവത", "ಸುബ്രഹ്മണ്യൻ", "സൂര്യൻ", "ശിവൻ",
        "ദുർഗ്ഗ", "ധർമ്മരാജാവ്", "മഹാവിഷ്ണു", "ശ്രീഹരി", "ശിവൻ (പ്രദോഷം)", "ഭൈരവൻ", "ചന്ദ്രൻ", "പിതൃക്കൾ"
    )
    private val tithiDeitiesGu = listOf(
        "અગ્નિ", "બ્રહ્મા", "ગૌરી", "ગણેશ", "નાગ દેવતા", "કાર્તિકેય", "સૂર્ય", "શિવ (રુદ્ર)",
        "દુર્ગા", "ધર્મરાજ", "વિષ્ણુ", "શ્રીહરિ વિષ્ણુ", "શિવ (પ્રદોષ)", "ભૈરવ", "ચંદ્ર", "પિતૃ દેવતા"
    )
    private val tithiDeitiesPa = listOf(
        "ਅਗਨੀ", "ਬ੍ਰਹਮਾ", "ਗੌਰੀ", "ਗਣੇਸ਼", "ਨਾਗ ਦੇਵਤਾ", "ਕਾਰ্তিকেਯ", "ਸੂਰਜ", "ਸ਼ਿਵ",
        "ਦੁਰਗਾ", "ਧਰਮਰਾਜ", "ਵਿਸ਼ਨੂੰ", "ਸ਼੍ਰੀ ਹਰੀ", "ਸ਼ਿਵ (ਪ੍ਰਦੋਸ਼)", "ਭੈਰਵ", "ਚੰਦਰਮਾ", "ਪਿੱਤਰ"
    )
    private val tithiDeitiesUr = listOf(
        "اگنی", "برہما", "گوری", "گنیش", "ناگ دیوتا", "کارتکیہ", "سورج", "شیو",
        "درگا", "دھرم راج", "وشنو", "شری ہری", "شیو (پردوش)", "بھیرو", "چاند", "پتر"
    )

    fun resolveFor(panchang: PanchangInfo, language: IndianLanguage): VedicPanchangDetailBundle {
        val code = I18nLocaleManager.normalizeLanguageCode(language.code)
        val ui = uiLabelsFor(code)

        // 1. Tithi classification (tithiIndex 0..29, tithiNumber 1..15)
        val tithiNum = panchang.tithiNumber.coerceIn(1, 15)
        val isAmavasya = panchang.tithiIndex == 29
        val tithiGroup = when (tithiNum % 5) {
            1 -> VedicTithiGroup.NANDA
            2 -> VedicTithiGroup.BHADRA
            3 -> VedicTithiGroup.JAYA
            4 -> VedicTithiGroup.RIKTA
            else -> VedicTithiGroup.PURNA
        }
        val tithiGroupLabel = localizedTithiGroupLabel(code, tithiGroup)
        val deityIdx = if (isAmavasya) 15 else (tithiNum - 1).coerceIn(0, 14)
        val tithiDeity = localizedTithiDeity(code, deityIdx)
        val tithiGuidance = localizedTithiGuidance(code, tithiGroup, isAmavasya)

        // 2. Nakshatra details (0..26)
        val nakIdx = panchang.nakshatraIndex.coerceIn(0, 26)
        val gana = nakshatraGanaTable[nakIdx]
        val ganaLabel = localizedGanaLabel(code, gana)
        val rulerLabel = localizedNakshatraRuler(code, nakIdx % 9)
        val nakGuidance = localizedNakshatraGuidance(code, gana, panchang.nakshatraPada.coerceIn(1, 4))

        // 3. Yoga details (0..26)
        val yogaIdx = panchang.yogaIndex.coerceIn(0, 26)
        val yogaNature = if (yogaIdx in cautionYogaIndices) {
            VedicLimbNature.ASHUBH_CAUTION
        } else {
            VedicLimbNature.SHUBH
        }
        val yogaNatureLabel = localizedYogaNatureLabel(code, yogaNature)
        val yogaGuidance = localizedYogaGuidance(code, yogaNature)

        // 4. Karana details (0..59 half-tithi index)
        val karanaIdx = panchang.karanaIndex.coerceIn(0, 59)
        val isFixedKarana = karanaIdx == 0 || karanaIdx >= 57
        val movableIdx = if (isFixedKarana) -1 else (karanaIdx - 1) % 7
        val isVishtiBhadra = movableIdx == 6 // 7th movable karana is Vishti (Bhadra)
        val karanaNature = if (isVishtiBhadra || (isFixedKarana && karanaIdx != 0)) {
            VedicLimbNature.ASHUBH_CAUTION
        } else {
            VedicLimbNature.SHUBH
        }
        val karanaTypeLabel = localizedKaranaTypeLabel(code, isFixedKarana, isVishtiBhadra)
        val karanaGuidance = localizedKaranaGuidance(code, isFixedKarana, isVishtiBhadra)

        // 5. Parse Sunrise, Sunset & Rahu Kalam / Auspicious Timings for Visual Timeline
        val sunriseMin = parseSingleTimeMinutes(panchang.sunriseTime) ?: 360
        val sunsetMin = parseSingleTimeMinutes(panchang.sunsetTime) ?: 1080
        val rahuSlot = panchang.inauspiciousTimings.firstOrNull { it.kind == PanchangTimingKind.RAHU_KAAL }
        val rahuInterval = rahuSlot?.let { parseSlotInterval(it) }
            ?: parseTimeRangeMinutes(panchang.rahuKaal)?.let { (s, e) ->
                ParsedTimingInterval(
                    kind = PanchangTimingKind.RAHU_KAAL,
                    title = TraditionalPanchangLocalization.timingTitle(code, PanchangTimingKind.RAHU_KAAL),
                    rawRange = panchang.rahuKaal,
                    startMinute = s,
                    endMinute = e,
                    isAuspicious = false
                )
            }

        val auspiciousIntervals = panchang.auspiciousTimings.mapNotNull { parseSlotInterval(it) }
        val inauspiciousIntervals = panchang.inauspiciousTimings.mapNotNull { parseSlotInterval(it) }

        return VedicPanchangDetailBundle(
            languageCode = code,
            tithiGroup = tithiGroup,
            tithiGroupLabel = tithiGroupLabel,
            tithiDeityLabel = tithiDeity,
            tithiGuidance = tithiGuidance,
            nakshatraGana = gana,
            nakshatraGanaLabel = ganaLabel,
            nakshatraRulerLabel = rulerLabel,
            nakshatraGuidance = nakGuidance,
            yogaNature = yogaNature,
            yogaNatureLabel = yogaNatureLabel,
            yogaGuidance = yogaGuidance,
            karanaNature = karanaNature,
            karanaTypeLabel = karanaTypeLabel,
            isVishtiBhadra = isVishtiBhadra,
            karanaGuidance = karanaGuidance,
            sunriseMinute = sunriseMin,
            sunsetMinute = sunsetMin,
            rahuKaalSlot = rahuSlot,
            rahuKaalInterval = rahuInterval,
            rahuKaalWeekdayRule = localizedRahuKaalRuleNote(code),
            parsedAuspiciousIntervals = auspiciousIntervals,
            parsedInauspiciousIntervals = inauspiciousIntervals,
            uiLabels = ui
        )
    }

    fun parseSingleTimeMinutes(raw: String): Int? {
        val match = Regex("(\\d{1,2}):(\\d{2})\\s*(AM|PM|am|pm)?").find(raw) ?: return null
        val rawHour = match.groupValues[1].toIntOrNull() ?: return null
        val m = match.groupValues[2].toIntOrNull() ?: return null
        val meridiem = match.groupValues.getOrNull(3)?.uppercase().orEmpty()
        val h = when (meridiem) {
            "PM" -> if (rawHour < 12) rawHour + 12 else rawHour
            "AM" -> if (rawHour == 12) 0 else rawHour
            else -> rawHour
        }
        return (h * 60 + m).coerceIn(0, 1440)
    }

    fun parseTimeRangeMinutes(rawRange: String): Pair<Int, Int>? {
        val matches = Regex("(\\d{1,2}):(\\d{2})\\s*(AM|PM|am|pm)?").findAll(rawRange).toList()
        if (matches.size < 2) return null
        fun toMinutes(match: MatchResult): Int? {
            val rawHour = match.groupValues[1].toIntOrNull() ?: return null
            val m = match.groupValues[2].toIntOrNull() ?: return null
            val meridiem = match.groupValues.getOrNull(3)?.uppercase().orEmpty()
            val h = when (meridiem) {
                "PM" -> if (rawHour < 12) rawHour + 12 else rawHour
                "AM" -> if (rawHour == 12) 0 else rawHour
                else -> rawHour
            }
            return (h * 60 + m).coerceIn(0, 1440)
        }
        val start = toMinutes(matches[0]) ?: return null
        val rawEnd = toMinutes(matches[1]) ?: return null
        val end = if (rawEnd < start) (rawEnd + 1440).coerceAtMost(1440) else rawEnd.coerceIn(0, 1440)
        return start to end
    }

    private fun parseSlotInterval(slot: PanchangTimingSlot): ParsedTimingInterval? {
        val (start, end) = parseTimeRangeMinutes(slot.timeRange) ?: return null
        return ParsedTimingInterval(
            kind = slot.kind,
            title = slot.title,
            rawRange = slot.timeRange,
            startMinute = start,
            endMinute = end,
            isAuspicious = slot.isAuspicious
        )
    }

    private fun localizedTithiDeity(code: String, index: Int): String {
        val idx = index.coerceIn(0, 15)
        return when {
            isDevanagari(code) -> tithiDeitiesDeva[idx]
            code == "bn" -> tithiDeitiesBn[idx]
            code == "as" -> tithiDeitiesAs[idx]
            code == "or" -> tithiDeitiesOr[idx]
            code == "te" -> tithiDeitiesTe[idx]
            code == "ta" -> tithiDeitiesTa[idx]
            code == "kn" -> tithiDeitiesKn[idx]
            code == "ml" -> tithiDeitiesMl[idx]
            code == "gu" -> tithiDeitiesGu[idx]
            code == "pa" -> tithiDeitiesPa[idx]
            code in setOf("ur", "ks", "sd") -> tithiDeitiesUr[idx]
            else -> tithiDeitiesEn[idx]
        }
    }

    private fun localizedNakshatraRuler(code: String, grahaIndex: Int): String {
        val idx = grahaIndex.coerceIn(0, 8)
        return when {
            isDevanagari(code) -> nakshatraGrahaDeva[idx]
            code == "bn" -> nakshatraGrahaBn[idx]
            code == "as" -> nakshatraGrahaAs[idx]
            code == "or" -> nakshatraGrahaOr[idx]
            code == "te" -> nakshatraGrahaTe[idx]
            code == "ta" -> nakshatraGrahaTa[idx]
            code == "kn" -> nakshatraGrahaKn[idx]
            code == "ml" -> nakshatraGrahaMl[idx]
            code == "gu" -> nakshatraGrahaGu[idx]
            code == "pa" -> nakshatraGrahaPa[idx]
            code in setOf("ur", "ks", "sd") -> nakshatraGrahaUr[idx]
            else -> nakshatraGrahaEn[idx]
        }
    }

    private fun localizedTithiGroupLabel(code: String, group: VedicTithiGroup): String {
        return when {
            isDevanagari(code) -> when (group) {
                VedicTithiGroup.NANDA -> "नन्दा (आनंदप्रद)"
                VedicTithiGroup.BHADRA -> "भद्रा (कल्याणकारी)"
                VedicTithiGroup.JAYA -> "जया (विजयप्रद)"
                VedicTithiGroup.RIKTA -> "रिक्ता (सावधानी)"
                VedicTithiGroup.PURNA -> "पूर्णा (पूर्णता)"
            }
            code == "bn" -> when (group) {
                VedicTithiGroup.NANDA -> "নন্দা (আনন্দ)"
                VedicTithiGroup.BHADRA -> "ভদ্রা (কল্যাণ)"
                VedicTithiGroup.JAYA -> "জয়া (বিজয়)"
                VedicTithiGroup.RIKTA -> "রিক্তা (সতর্কতা)"
                VedicTithiGroup.PURNA -> "পূর্ণা (পূর্ণতা)"
            }
            code == "as" -> when (group) {
                VedicTithiGroup.NANDA -> "নন্দা (আনন্দ)"
                VedicTithiGroup.BHADRA -> "ভদ্ৰা (কল্যাণ)"
                VedicTithiGroup.JAYA -> "জয়া (বিজয়)"
                VedicTithiGroup.RIKTA -> "ৰিক্তা (সতৰ্কতা)"
                VedicTithiGroup.PURNA -> "পূৰ্ণা (পূৰ্ণতা)"
            }
            code == "or" -> when (group) {
                VedicTithiGroup.NANDA -> "ନନ୍ଦା (ଆନନ୍ଦ)"
                VedicTithiGroup.BHADRA -> "ଭଦ୍ରା (ମଙ୍ଗଳ)"
                VedicTithiGroup.JAYA -> "ଜୟା (ବିଜୟ)"
                VedicTithiGroup.RIKTA -> "ରିକ୍ତା (ସତର୍କତା)"
                VedicTithiGroup.PURNA -> "ପୂର୍ଣ୍ଣା (ପୂର୍ଣ୍ଣତା)"
            }
            code == "te" -> when (group) {
                VedicTithiGroup.NANDA -> "నందా తిథి (ఆనందం)"
                VedicTithiGroup.BHADRA -> "భద్రా తిథి (శుభం)"
                VedicTithiGroup.JAYA -> "జయా తిథి (విజయం)"
                VedicTithiGroup.RIKTA -> "రిక్తా తిథి (జాగ్రత్త)"
                VedicTithiGroup.PURNA -> "పూర్ణా తిథి (సంపూర్ణం)"
            }
            code == "ta" -> when (group) {
                VedicTithiGroup.NANDA -> "நந்தா திதி (மகிழ்ச்சி)"
                VedicTithiGroup.BHADRA -> "பத்ரா திதி (நலம்)"
                VedicTithiGroup.JAYA -> "ஜயா திதி (வெற்றி)"
                VedicTithiGroup.RIKTA -> "ரிக்தா திதி (கவனம்)"
                VedicTithiGroup.PURNA -> "பூர்ணா திதி (நிறைவு)"
            }
            code == "kn" -> when (group) {
                VedicTithiGroup.NANDA -> "ನಂದಾ ತಿಥಿ (ಆನಂದ)"
                VedicTithiGroup.BHADRA -> "ಭದ್ರಾ ತಿಥಿ (ಶುಭ)"
                VedicTithiGroup.JAYA -> "ಜಯಾ ತಿಥಿ (ವಿಜಯ)"
                VedicTithiGroup.RIKTA -> "ರಿಕ್ತಾ ತಿಥಿ (ಎಚ್ಚರಿಕೆ)"
                VedicTithiGroup.PURNA -> "ಪೂರ್ಣಾ ತಿಥಿ (ಪೂರ್ಣತೆ)"
            }
            code == "ml" -> when (group) {
                VedicTithiGroup.NANDA -> "നന്ദാ തിഥി (സന്തോഷം)"
                VedicTithiGroup.BHADRA -> "ഭദ്രാ തിഥി (മംഗളം)"
                VedicTithiGroup.JAYA -> "ജയാ തിഥി (വിജയം)"
                VedicTithiGroup.RIKTA -> "രിക്താ തിഥി (ശ്രദ്ധ)"
                VedicTithiGroup.PURNA -> "പൂർണ്ണാ തിഥി (പൂർണ്ണത)"
            }
            code == "gu" -> when (group) {
                VedicTithiGroup.NANDA -> "નંદા તિથિ (આનંદ)"
                VedicTithiGroup.BHADRA -> "ભદ્રા તિથિ (કલ્યાણ)"
                VedicTithiGroup.JAYA -> "જયા તિથિ (વિજય)"
                VedicTithiGroup.RIKTA -> "રિક્તા તિથિ (સાવચેતી)"
                VedicTithiGroup.PURNA -> "પૂર્ણા તિથિ (પૂર્ણતા)"
            }
            code == "pa" -> when (group) {
                VedicTithiGroup.NANDA -> "ਨੰਦਾ ਤਿਥੀ (ਆਨੰਦ)"
                VedicTithiGroup.BHADRA -> "ਭਦਰਾ ਤਿਥੀ (ਕਲਿਆਣ)"
                VedicTithiGroup.JAYA -> "ਜਯਾ ਤਿਥੀ (ਜਿੱਤ)"
                VedicTithiGroup.RIKTA -> "ਰਿਕਤਾ ਤਿਥੀ (ਸਾਵਧਾਨੀ)"
                VedicTithiGroup.PURNA -> "ਪੂਰਨਾ ਤਿਥੀ (ਪੂਰਨਤਾ)"
            }
            code in setOf("ur", "ks", "sd") -> when (group) {
                VedicTithiGroup.NANDA -> "نندا تتھی (خوشی)"
                VedicTithiGroup.BHADRA -> "بھدرا تتھی (کلیان)"
                VedicTithiGroup.JAYA -> "جیا تتھی (کامیابی)"
                VedicTithiGroup.RIKTA -> "رکتا تتھی (احتیاط)"
                VedicTithiGroup.PURNA -> "پورنا تتھی (تکمیل)"
            }
            code == "sat" -> when (group) {
                VedicTithiGroup.NANDA -> "ᱱᱚᱱᱫᱟ ᱛᱤᱛᱷᱤ (ᱨᱟᱹᱥᱠᱟᱹ)"
                VedicTithiGroup.BHADRA -> "ᱵᱷᱚᱫᱽᱨᱟ ᱛᱤᱛᱷᱤ (ᱥᱩᱵᱷ)"
                VedicTithiGroup.JAYA -> "ᱡᱚᱭᱟ ᱛᱤᱛᱷᱤ (ᱡᱤᱛᱠᱟᱹᱨ)"
                VedicTithiGroup.RIKTA -> "ᱨᱤᱠᱛᱟ ᱛᱤᱛᱷᱤ (ᱥᱚᱛᱚᱨᱠᱚ)"
                VedicTithiGroup.PURNA -> "ᱯᱩᱨᱱᱟ ᱛᱤᱛᱷᱤ (ᱯᱩᱨᱟᱹᱣ)"
            }
            code == "mni" -> when (group) {
                VedicTithiGroup.NANDA -> "ꯅꯟꯗꯥ ꯇꯤꯊꯤ (ꯅꯨꯡꯉꯥꯏꯕ)"
                VedicTithiGroup.BHADRA -> "ꯚꯗ꯭ꯔꯥ ꯇꯤꯊꯤ (ꯑꯐꯕ)"
                VedicTithiGroup.JAYA -> "ꯖꯌꯥ ꯇꯤꯊꯤ (ꯃꯥꯏꯄꯥꯛꯄ)"
                VedicTithiGroup.RIKTA -> "ꯔꯤꯛꯇꯥ ꯇꯤꯊꯤ (ꯆꯦꯛꯁꯤꯟꯕ)"
                VedicTithiGroup.PURNA -> "ꯄꯨꯔꯅꯥ ꯇꯤꯊꯤ (ꯃꯄꯨꯡ ꯐꯥꯕ)"
            }
            else -> when (group) {
                VedicTithiGroup.NANDA -> "Nanda (Joy & Festivity)"
                VedicTithiGroup.BHADRA -> "Bhadra (Welfare & Health)"
                VedicTithiGroup.JAYA -> "Jaya (Victory & Success)"
                VedicTithiGroup.RIKTA -> "Rikta (Spiritual Focus)"
                VedicTithiGroup.PURNA -> "Purna (Fulfillment)"
            }
        }
    }

    private fun localizedGanaLabel(code: String, gana: VedicNakshatraGana): String = when {
        isDevanagari(code) -> when (gana) {
            VedicNakshatraGana.DEVA -> "देव गण (सात्त्विक)"
            VedicNakshatraGana.MANUSHYA -> "मनुष्य गण (संतुलित)"
            VedicNakshatraGana.RAKSHASA -> "राक्षस गण (तेजस्वी)"
        }
        code == "bn" -> when (gana) {
            VedicNakshatraGana.DEVA -> "দেব গণ"
            VedicNakshatraGana.MANUSHYA -> "মনুষ্য গণ"
            VedicNakshatraGana.RAKSHASA -> "রাক্ষস গণ"
        }
        code == "as" -> when (gana) {
            VedicNakshatraGana.DEVA -> "দেৱ গণ"
            VedicNakshatraGana.MANUSHYA -> "মনুষ্য গণ"
            VedicNakshatraGana.RAKSHASA -> "ৰাক্ষস গণ"
        }
        code == "or" -> when (gana) {
            VedicNakshatraGana.DEVA -> "ଦେବ ଗଣ"
            VedicNakshatraGana.MANUSHYA -> "మନୁଷ୍ୟ ଗଣ".replace("మ", "ମ")
            VedicNakshatraGana.RAKSHASA -> "ରାକ୍ଷସ ଗଣ"
        }
        code == "te" -> when (gana) {
            VedicNakshatraGana.DEVA -> "దేవ గణం"
            VedicNakshatraGana.MANUSHYA -> "మనుష్య గణం"
            VedicNakshatraGana.RAKSHASA -> "రాక్షస గణం"
        }
        code == "ta" -> when (gana) {
            VedicNakshatraGana.DEVA -> "தேவ கணம்"
            VedicNakshatraGana.MANUSHYA -> "மனுஷ்ய கணம்"
            VedicNakshatraGana.RAKSHASA -> "ராட்சச கணம்"
        }
        code == "kn" -> when (gana) {
            VedicNakshatraGana.DEVA -> "ದೇವ ಗಣ"
            VedicNakshatraGana.MANUSHYA -> "ಮನುಷ್ಯ ಗಣ"
            VedicNakshatraGana.RAKSHASA -> "ರಾಕ್ಷಸ ಗಣ"
        }
        code == "ml" -> when (gana) {
            VedicNakshatraGana.DEVA -> "ദേവഗണം"
            VedicNakshatraGana.MANUSHYA -> "മനുഷ്യഗണം"
            VedicNakshatraGana.RAKSHASA -> "രാക്ഷസഗണം"
        }
        code == "gu" -> when (gana) {
            VedicNakshatraGana.DEVA -> "દેવ ગણ"
            VedicNakshatraGana.MANUSHYA -> "મનુષ્ય ગણ"
            VedicNakshatraGana.RAKSHASA -> "રાક્ષસ ગણ"
        }
        code == "pa" -> when (gana) {
            VedicNakshatraGana.DEVA -> "ਦੇਵ ਗਣ"
            VedicNakshatraGana.MANUSHYA -> "ਮਨੁੱਖ ਗਣ"
            VedicNakshatraGana.RAKSHASA -> "ਰਾਕਸ਼ਸ ਗਣ"
        }
        code in setOf("ur", "ks", "sd") -> when (gana) {
            VedicNakshatraGana.DEVA -> "دیو گن"
            VedicNakshatraGana.MANUSHYA -> "منشیہ گن"
            VedicNakshatraGana.RAKSHASA -> "راکشرس گن"
        }
        code == "sat" -> when (gana) {
            VedicNakshatraGana.DEVA -> "ᱫᱮᱵᱽ ᱜᱚᱱ"
            VedicNakshatraGana.MANUSHYA -> "ᱢᱟᱹᱱᱢᱤ ᱜᱚᱱ"
            VedicNakshatraGana.RAKSHASA -> "ᱨᱟᱠᱷᱚᱥ ᱜᱚᱱ"
        }
        code == "mni" -> when (gana) {
            VedicNakshatraGana.DEVA -> "ꯗꯦꯚ ꯒꯟ"
            VedicNakshatraGana.MANUSHYA -> "ꯃꯅꯨꯁ꯭ꯌ ꯒꯟ"
            VedicNakshatraGana.RAKSHASA -> "ꯔꯥꯛꯁꯁ ꯒꯟ"
        }
        else -> when (gana) {
            VedicNakshatraGana.DEVA -> "Deva Gana (Divine & Gentle)"
            VedicNakshatraGana.MANUSHYA -> "Manushya Gana (Balanced)"
            VedicNakshatraGana.RAKSHASA -> "Rakshasa Gana (Dynamic)"
        }
    }

    private fun localizedYogaNatureLabel(code: String, nature: VedicLimbNature): String {
        val isShubh = nature.isAuspicious
        return when {
            isDevanagari(code) -> if (isShubh) "शुभ नित्य योग" else "त्याज्य / सावधानी योग"
            code == "bn" -> if (isShubh) "শুভ নিত্য যোগ" else "সতর্কতা যোগ"
            code == "as" -> if (isShubh) "শুভ নিত্য যোগ" else "সতৰ্কতা যোগ"
            code == "or" -> if (isShubh) "ଶୁଭ ନିତ୍ୟ ଯୋଗ" else "ସତର୍କତା ଯୋଗ"
            code == "te" -> if (isShubh) "శుభ నిత్య యోగం" else "వర్జ్య / జాగ్రత్త యోగం"
            code == "ta" -> if (isShubh) "சுப நித்ய யோகம்" else "கவன யோகம்"
            code == "kn" -> if (isShubh) "ಶುಭ ನಿತ್ಯ ಯೋಗ" else "ಎಚ್ಚರಿಕೆ ಯೋಗ"
            code == "ml" -> if (isShubh) "ശുഭ നിത്യയോഗം" else "ശ്രദ്ധായോഗം"
            code == "gu" -> if (isShubh) "શુભ નિત્ય યોગ" else "સાવચેતી યોગ"
            code == "pa" -> if (isShubh) "ਸ਼ੁਭ ਨਿੱਤ ਯੋਗ" else "ਸਾਵਧਾਨੀ ਯੋਗ"
            code in setOf("ur", "ks", "sd") -> if (isShubh) "مبارک یوگ" else "احتیاطی یوگ"
            code == "sat" -> if (isShubh) "ᱥᱩᱵᱷ ᱱᱤᱛᱭᱚ ᱡᱳᱜᱽ" else "ᱥᱚᱛᱚᱨᱠᱚ ᱡᱳᱜᱽ"
            code == "mni" -> if (isShubh) "ꯑꯐꯕ ꯅꯤꯇ꯭ꯌ ꯌꯣꯒ" else "ꯆꯦꯛꯁꯤꯟꯕ ꯌꯣꯒ"
            else -> if (isShubh) "Auspicious Nitya Yoga" else "Caution Nitya Yoga"
        }
    }

    private fun localizedKaranaTypeLabel(code: String, isFixed: Boolean, isBhadra: Boolean): String {
        return when {
            isDevanagari(code) -> when {
                isBhadra -> "चर करण · विष्टि (भद्रा)"
                isFixed -> "स्थिर करण"
                else -> "चर करण (शुभ)"
            }
            code == "bn" -> when {
                isBhadra -> "চর করণ · বিষ্টি (ভদ্রা)"
                isFixed -> "স্থির করণ"
                else -> "চর করণ (শুভ)"
            }
            code == "as" -> when {
                isBhadra -> "চৰ কৰণ · বিষ্টি (ভদ্ৰা)"
                isFixed -> "স্থিৰ কৰণ"
                else -> "চৰ কৰণ (শুভ)"
            }
            code == "or" -> when {
                isBhadra -> "ଚର କରଣ · ବିଷ୍ଟି (ଭଦ୍ରା)"
                isFixed -> "ସ୍ଥିର କରଣ"
                else -> "ଚର କରଣ (ଶୁଭ)"
            }
            code == "te" -> when {
                isBhadra -> "చర కరణం · విష్టి (భద్ర)"
                isFixed -> "స్థిర కరణం"
                else -> "చర కరణం (శుభం)"
            }
            code == "ta" -> when {
                isBhadra -> "சர கரணம் · பத்ரை"
                isFixed -> "ஸ்திர கரணம்"
                else -> "சர கரணம் (சுபம்)"
            }
            code == "kn" -> when {
                isBhadra -> "ಚರ ಕರಣ · ವಿಷ್ಟಿ (ಭದ್ರಾ)"
                isFixed -> "ಸ್ಥಿರ ಕರಣ"
                else -> "ಚರ ಕರಣ (ಶುಭ)"
            }
            code == "ml" -> when {
                isBhadra -> "ചരകരണം · വിഷ്ടി (ഭദ്ര)"
                isFixed -> "സ്ഥിരകരണം"
                else -> "ചരകരണം (ശുഭം)"
            }
            code == "gu" -> when {
                isBhadra -> "ચર કરણ · વિષ્ટિ (ભદ્રા)"
                isFixed -> "સ્થિર કરણ"
                else -> "ચર કરણ (શુભ)"
            }
            code == "pa" -> when {
                isBhadra -> "ਚਰ ਕਰਣ · ਵਿਸ਼ਟੀ (ਭਦਰਾ)"
                isFixed -> "ਸਥਿਰ ਕਰਣ"
                else -> "ਚਰ ਕਰਣ (ਸ਼ੁਭ)"
            }
            code in setOf("ur", "ks", "sd") -> when {
                isBhadra -> "چر کرن · بھدرا"
                isFixed -> "مستقل کرن"
                else -> "چر کرن (مبارک)"
            }
            code == "sat" -> when {
                isBhadra -> "ᱪᱚᱨ ᱠᱚᱨᱚᱱ · ᱵᱷᱚᱫᱽᱨᱟ"
                isFixed -> "ᱛᱷᱤᱨ ᱠᱚᱨᱚᱱ"
                else -> "ᱪᱚᱨ ᱠᱚᱨᱚᱱ (ᱥᱩᱵᱷ)"
            }
            code == "mni" -> when {
                isBhadra -> "ꯆꯔ ꯀꯔꯟ · ꯚꯗ꯭ꯔꯥ"
                isFixed -> "ꯁ꯭ꯊꯤꯔ ꯀꯔꯟ"
                else -> "ꯆꯔ ꯀꯔꯟ (ꯑꯐꯕ)"
            }
            else -> when {
                isBhadra -> "Movable Karana · Vishti (Bhadra)"
                isFixed -> "Fixed (Sthira) Karana"
                else -> "Movable (Chara) Karana · Auspicious"
            }
        }
    }

    private fun localizedTithiGuidance(code: String, group: VedicTithiGroup, isAmavasya: Boolean): String {
        if (isAmavasya) {
            return when {
                isDevanagari(code) -> "पितृ तर्पण, दान, ध्यान और आत्मचिंतन के लिए श्रेष्ठ।"
                code == "bn" -> "পিতৃতর্পণ, দান ও আধ্যাত্মিক সাধনার জন্য উপযুক্ত।"
                code == "ta" -> "முன்னோர் வழிபாடு, தானம் மற்றும் தியானத்திற்கு ஏற்றது."
                code == "te" -> "పితృ తర్పణం, దానం మరియు ధ్యానానికి అనుకూలం."
                else -> "Favorable for ancestral remembrance (Pitru Tarpan), charity, and spiritual meditation."
            }
        }
        return when (group) {
            VedicTithiGroup.NANDA -> when {
                isDevanagari(code) -> "उत्सव, कला, वस्त्र, संगीत एवं नए संबंधों के लिए शुभ।"
                code == "ta" -> "விழாக்கள், கலை, இசை மற்றும் சுப நிகழ்ச்சிகளுக்கு உகந்தது."
                code == "te" -> "వేడుకలు, కళలు మరియు శుభకార్యాలకు అనుకూలం."
                else -> "Favorable for celebrations, arts, music, home decor, and joyful gatherings."
            }
            VedicTithiGroup.BHADRA -> when {
                isDevanagari(code) -> "यात्रा, शिक्षा, स्वास्थ्य, व्यापार एवं वाहन कार्य हेतु उत्तम।"
                code == "ta" -> "பயணம், கல்வி, வணிகம் மற்றும் ஆரோக்கிய பணிகளுக்கு சிறந்தது."
                code == "te" -> "ప్రయాణం, విద్య, వ్యాపారం మరియు ఆరోగ్య కార్యక్రమాలకు ఉత్తమం."
                else -> "Favorable for travel, education, learning, wellness, and commercial agreements."
            }
            VedicTithiGroup.JAYA -> when {
                isDevanagari(code) -> "विजय, साहसिक कार्य, नेतृत्व और महत्वपूर्ण निर्णयों के लिए शुभ।"
                code == "ta" -> "வெற்றி, தலைமைத்துவம் மற்றும் முக்கிய முயற்சிகளுக்கு உகந்தது."
                code == "te" -> "విజయం, కొత్త ప్రయత్నాలు మరియు ముఖ్య నిర్ణయాలకు శుభప్రదం."
                else -> "Favorable for competitive success, leadership initiatives, and decisive milestones."
            }
            VedicTithiGroup.RIKTA -> when {
                isDevanagari(code) -> "नए मांगलिक आरंभ टालें; मंत्र जप, शोध व ऋण मुक्ति के लिए उपयुक्त।"
                code == "ta" -> "புதிய சுப தொடக்கங்களை தவிர்த்து தியானம் மற்றும் வழிபாடு செய்யலாம்."
                code == "te" -> "కొత్త శుభకార్యాలను వాయిదా వేసి, జపం మరియు ఆధ్యాత్మిక సాధన చేయండి."
                else -> "Avoid major new ceremonies; well-suited for spiritual sadhana, clearing tasks, and research."
            }
            VedicTithiGroup.PURNA -> when {
                isDevanagari(code) -> "संकल्प पूर्ति, पूजा, गृहकार्य एवं महत्वपूर्ण शुभ कार्यों के लिए श्रेष्ठ।"
                code == "ta" -> "பூஜை, விரதம் மற்றும் அனைத்து முக்கிய சுப காரியங்களுக்கும் சிறந்தது."
                code == "te" -> "వ్రతాలు, పూజలు మరియు ముఖ్యమైన శుభకార్యాల ముగింపుకు శ్రేష్ఠం."
                else -> "Favorable for completing major vows, sacred pujas, and family ceremonies."
            }
        }
    }

    private fun localizedNakshatraGuidance(code: String, gana: VedicNakshatraGana, pada: Int): String = when {
        isDevanagari(code) -> "चरण $pada सक्रिय · ${
            when (gana) {
                VedicNakshatraGana.DEVA -> "सात्त्विक कार्यों, पूजा, विद्या एवं शुभ संस्कारों के लिए अनुकूल।"
                VedicNakshatraGana.MANUSHYA -> "व्यापार, गृहस्थ कार्य, समाज सेवा एवं निर्माण के लिए अनुकूल।"
                VedicNakshatraGana.RAKSHASA -> "साहसिक निर्णय, तकनीक, सुरक्षा व कठिन कार्यों के समाधान हेतु अनुकूल।"
            }
        }"
        code == "ta" -> "பாதம் $pada · வழிபாடு, கல்வி மற்றும் திட்டமிட்ட செயல்களுக்கு ஏற்ற நட்சத்திர கணம்."
        code == "te" -> "పాదం $pada · దైవ ఆరాధన, విద్య మరియు ముఖ్య కార్యక్రమాలకు అనుకూల నక్షత్ర గణం."
        else -> "Pada $pada active · ${
            when (gana) {
                VedicNakshatraGana.DEVA -> "Harmonious for sacred ceremonies, learning, healing, and gentle beginnings."
                VedicNakshatraGana.MANUSHYA -> "Well-balanced for commerce, civic affairs, partnerships, and construction."
                VedicNakshatraGana.RAKSHASA -> "Strong energy for bold decisions, technical breakthroughs, and overcoming obstacles."
            }
        }"
    }

    private fun localizedYogaGuidance(code: String, nature: VedicLimbNature): String =
        if (nature.isAuspicious) {
            when {
                isDevanagari(code) -> "सूर्य-चंद्र का यह योग शुभ कार्यों, यात्रा और नए संकल्पों के लिए अनुकूल है।"
                code == "ta" -> "சூரிய-சந்திர இணைவின் இந்த யோகம் சுப காரியங்களுக்கு உகந்தது."
                code == "te" -> "సూర్య-చంద్రుల ఈ యోగం శుభకార్యాలు మరియు కొత్త పనులకు అనుకూలం."
                else -> "Solar-lunar longitudinal harmony supporting auspicious undertakings and positive outcomes."
            }
        } else {
            when {
                isDevanagari(code) -> "इस योग में महत्वपूर्ण शुभ आरंभ से बचें; अभिजीत मुहूर्त या नियमित कार्यों को प्राथमिकता दें।"
                code == "ta" -> "முக்கிய புதிய தொடக்கங்களைத் தவிர்த்து வழக்கமான பணிகளில் கவனம் செலுத்தவும்."
                code == "te" -> "ముఖ్యమైన కొత్త ప్రారంభాలను నివారించి, అభిజిత్ ముహూర్తాన్ని ఉపయోగించండి."
                else -> "Exercise caution with major new launches; rely on Abhijit Muhurat or routine spiritual practice."
            }
        }

    private fun localizedKaranaGuidance(code: String, isFixed: Boolean, isBhadra: Boolean): String = when {
        isBhadra -> when {
            isDevanagari(code) -> "विष्टि (भद्रा) करण सक्रिय: भद्रा काल में नए मांगलिक कार्य स्थगित रखें।"
            code == "ta" -> "பத்ரை கரணம்: புதிய சுப காரியங்களைத் தொடங்குவதைத் தவிர்க்கவும்."
            code == "te" -> "విష్టి (భద్ర) కరణం: కొత్త శుభకార్యాల ప్రారంభాన్ని వాయిదా వేయడం మంచిది."
            else -> "Vishti (Bhadra) Karana active: traditionally avoid initiating new ceremonies during Bhadra."
        }
        isFixed -> when {
            isDevanagari(code) -> "स्थिर करण: ध्यान, पितृ स्मरण और दीर्घकालिक योजना के लिए उपयुक्त।"
            else -> "Fixed (Sthira) Karana: suited for contemplation, ancestral prayers, and steady planning."
        }
        else -> when {
            isDevanagari(code) -> "शुभ चर करण: दैनिक व्यवसाय, यात्रा और मांगलिक कार्यों के लिए अनुकूल।"
            else -> "Auspicious movable (Chara) Karana supporting daily work, travel, and constructive actions."
        }
    }

    private fun localizedRahuKaalRuleNote(code: String): String = when {
        isDevanagari(code) -> "सूर्योदय से सूर्यास्त के दिनमान को 8 समान भागों में बाँटकर वार के अनुसार राहुकाल की गणना की जाती है।"
        code == "bn" -> "সূর্যোদয় থেকে সূর্যাস্তের দিনমানকে ৮টি সমান ভাগে ভাগ করে বারের ক্রম অনুযায়ী রাহুকাল নির্ণয় করা হয়।"
        code == "as" -> "সূৰ্যোদয়ৰ পৰা সূৰ্যাস্তৰ দিনমানক ৮টা সমান ভাগত ভাগ কৰি বাৰ অনুসৰি ৰাহুকাল গণনা কৰা হয়।"
        code == "or" -> "ସୂର୍ଯ୍ୟୋଦୟରୁ ସୂର୍ଯ୍ୟାସ୍ତ ପର୍ଯ୍ୟନ୍ତ ଦିନমানକୁ ୮ ଭାଗ କରି ବାର ଅନୁସାରେ ରାହୁକାଳ ଗଣନା କରାଯାଏ।"
        code == "te" -> "సూర్యోదయం నుండి సూర్యాస్తమయం వరకు ఉన్న పగటి కాలాన్ని 8 భాగాలుగా విభజించి వారం ప్రకారం రాహుకాలం గణిస్తారు."
        code == "ta" -> "சூரிய உதயம் முதல் அஸ்தமனம் வரையிலான பகல் நேரத்தை 8 சம பாகங்களாகப் பிரித்து கிழமைக்கேற்ப ராகு காலம் கணக்கிடப்படுகிறது."
        code == "kn" -> "ಸೂರ್ಯೋದಯದಿಂದ ಸೂರ್ಯಾಸ್ತದವರೆಗಿನ ಹಗಲನ್ನು 8 ಸಮಾನ ಭಾಗಗಳಾಗಿ ವಿಂಗಡಿಸಿ ವಾರಕ್ಕೆ ಅನುಗುಣವಾಗಿ ರಾಹುಕಾಲವನ್ನು ಲೆಕ್ಕಹಾಕಲಾಗುತ್ತದೆ."
        code == "ml" -> "സൂര്യോദയം മുതൽ സൂര്യാസ്തമയം വരെയുള്ള പകൽ സമയത്തെ 8 തുല്യ ഭാഗങ്ങളായി തിരിച്ചാണ് രാഹുകാലം കണക്കാക്കുന്നത്."
        code == "gu" -> "સૂર્યોદયથી સૂર્યાસ્ત સુધીના દિનમાનને 8 સમાન ભાગમાં વહેંચીને વાર પ્રમાણે રાહુકાળ ગણવામાં આવે છે."
        code == "pa" -> "ਸੂਰਜ ਚੜ੍ਹਨ ਤੋਂ ਸੂਰਜ ڈੁੱਬਣ ਤੱਕ ਦੇ ਸਮੇਂ ਨੂੰ 8 ਬਰਾਬਰ ਭਾਗਾਂ ਵਿੱਚ ਵੰਡ ਕੇ ਵਾਰ ਅਨੁਸਾਰ ਰਾਹੂਕਾਲ ਕੱਢਿਆ ਜਾਂਦਾ ਹੈ।"
        code in setOf("ur", "ks", "sd") -> "طلوع آفتاب سے غروب آفتاب تک کے وقت کو 8 برابر حصوں میں تقسیم کر کے دن کے مطابق راہو کال شمار کیا جاتا ہے۔"
        code == "sat" -> "ᱥᱤᱧ ᱨᱟᱠᱟᱵ ᱠᱷᱚᱱ ᱥᱤᱧ ᱦᱟᱹᱥᱩᱨ ᱫᱷᱟᱹᱵᱤᱡ ᱥᱤᱧ ᱵᱮᱲᱟ ᱘ ᱥᱚᱢᱟᱱ ᱦᱟᱹᱴᱤᱧ ᱠᱟᱛᱮ ᱨᱟᱦᱩ ᱠᱟᱲ ᱦᱤᱥᱟᱹᱵᱽ ᱦᱩᱭᱩᱜᱼᱟ ᱾"
        code == "mni" -> "ꯅꯨꯃꯤꯠ ꯊꯣꯛꯄꯗꯒꯤ ꯅꯨꯃꯤꯠ ꯇꯥꯕ ꯐꯥꯎꯕꯒꯤ ꯃꯇꯝ ꯸ ꯊꯣꯛꯅꯥ ꯈꯥꯏꯗꯣꯛꯇꯨꯅꯥ ꯔꯥꯍꯨ ꯀꯥꯜ ꯂꯦꯞꯄꯤ ꯫"
        else -> "Computed by dividing local daylight (Sunrise to Sunset) into 8 equal segments (Ashtama Bhaga) governed by the weekday rule."
    }

    fun uiLabelsFor(languageCode: String): VedicPanchangDetailUiLabels {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return when {
            isDevanagari(code) -> VedicPanchangDetailUiLabels(
                detailViewTitle = "दैनिक वैदिक पंचांग विवरण",
                detailViewSubtitle = "तिथि, नक्षत्र, योग, करण एवं राहुकाल / शुभ मुहूर्त विश्लेषण",
                openDetailViewButton = "वैदिक पंचांग व राहुकाल विवरण",
                deityLabel = "अधिष्ठाता देवता",
                rulerPlanetLabel = "स्वामी ग्रह",
                tithiGroupHeading = "तिथि वर्ग",
                nakshatraGanaHeading = "नक्षत्र गण",
                yogaNatureHeading = "योग स्वभाव",
                karanaTypeHeading = "करण प्रकार",
                rahuKalamSpotlightTitle = "राहुकाल (अशुभ वर्ज्य काल)",
                rahuKalamAvoidNote = "राहुकाल में नया व्यवसाय, विवाह, गृह प्रवेश या यात्रा आरंभ न करें; चल रहे कार्य जारी रख सकते हैं।",
                daylightTimelineTitle = "दिनमान शुभ मुहूर्त व राहुकाल समय-रेखा",
                daylightTimelineSubtitle = "सूर्योदय से सूर्यास्त तक शुभ (हरा) एवं राहुकाल/अशुभ (लाल) कालखंड",
                durationLabel = "अवधि",
                minutesUnit = "मिनट",
                filterAllTimings = "सभी काल (13)",
                filterAuspiciousOnly = "शुभ मुहूर्त (8)",
                filterInauspiciousOnly = "राहुकाल व अशुभ (5)",
                bhadraCautionBadge = "भद्रा सावधानी"
            )
            code == "bn" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "দৈনিক বৈদিক পঞ্জিকা বিবরণ",
                detailViewSubtitle = "তিথি, নক্ষত্র, যোগ, করণ ও রাহুকাল / শুভ মুহূর্ত বিশ্লেষণ",
                openDetailViewButton = "বৈদিক পঞ্জিকা ও রাহুকাল বিবরণ",
                deityLabel = "অধিষ্ঠাতা দেবতা",
                rulerPlanetLabel = "অধিপতি গ্রহ",
                tithiGroupHeading = "তিথি বর্গ",
                nakshatraGanaHeading = "নক্ষত্র গণ",
                yogaNatureHeading = "যোগ প্রকৃতি",
                karanaTypeHeading = "করণ প্রকার",
                rahuKalamSpotlightTitle = "রাহুকাল (অশুভ বর্জ্য সময়)",
                rahuKalamAvoidNote = "রাহুকালে নতুন শুভ কাজ, যাত্রা বা চুক্তি শুরু করবেন না।",
                daylightTimelineTitle = "দিনমান শুভ মুহূর্ত ও রাহুকাল সময়রেখা",
                daylightTimelineSubtitle = "সূর্যোদয় থেকে সূর্যাস্ত পর্যন্ত শুভ ও রাহুকাল সময়সূচি",
                durationLabel = "সময়কাল",
                minutesUnit = "মিনিট",
                filterAllTimings = "সব সময় (১৩)",
                filterAuspiciousOnly = "শুভ মুহূর্ত (৮)",
                filterInauspiciousOnly = "রাহুকাল ও অশুভ (৫)",
                bhadraCautionBadge = "ভদ্রা সতর্কতা"
            )
            code == "as" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "দৈনিক বৈদিক পঞ্জিকা বিৱৰণ",
                detailViewSubtitle = "তিথি, নক্ষত্ৰ, যোগ, কৰণ আৰু ৰাহুকাল / শুভ মুহূৰ্ত বিশ্লেষণ",
                openDetailViewButton = "বৈদিক পঞ্জিকা আৰু ৰাহুকাল বিৱৰণ",
                deityLabel = "অধিষ্ঠাতা দেৱতা",
                rulerPlanetLabel = "অধিপতি গ্ৰহ",
                tithiGroupHeading = "তিথি বৰ্গ",
                nakshatraGanaHeading = "নক্ষত্ৰ গণ",
                yogaNatureHeading = "যোগ প্ৰকৃতি",
                karanaTypeHeading = "কৰণ প্ৰকাৰ",
                rahuKalamSpotlightTitle = "ৰাহুকাল (অশুভ বৰ্জ্য সময়)",
                rahuKalamAvoidNote = "ৰাহুকালত নতুন শুভ কাৰ্য বা যাত্ৰা আৰম্ভ নকৰিব।",
                daylightTimelineTitle = "দিনমান শুভ মুহূৰ্ত আৰু ৰাহুকাল সময়ৰেখা",
                daylightTimelineSubtitle = "সূৰ্যোদয়ৰ পৰা সূৰ্যাস্তলৈ শুভ আৰু ৰাহুকাল সময়সূচী",
                durationLabel = "সময়সীমা",
                minutesUnit = "মিনিট",
                filterAllTimings = "সকলো সময় (১৩)",
                filterAuspiciousOnly = "শুভ মুহূৰ্ত (৮)",
                filterInauspiciousOnly = "ৰাহুকাল ও অশুভ (৫)",
                bhadraCautionBadge = "ভদ্ৰা সতৰ্কতা"
            )
            code == "or" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "ଦୈନିକ ବୈଦିକ ପଞ୍ଜିକା ବିବରଣୀ",
                detailViewSubtitle = "ତିଥି, ନକ୍ଷତ୍ର, ଯୋଗ, କରଣ ଓ ରାହୁକାଳ / ଶୁଭ ମୁହୂର୍ତ୍ତ ବିଶ୍ଳେଷଣ",
                openDetailViewButton = "ବୈଦିକ ପଞ୍ଜିକା ଓ ରାହୁକାଳ ବିବରଣୀ",
                deityLabel = "ଅଧିଷ୍ଠାତା ଦେବତା",
                rulerPlanetLabel = "ଅଧିପତି ଗ୍ରହ",
                tithiGroupHeading = "ତିଥି ବର୍ଗ",
                nakshatraGanaHeading = "ନକ୍ଷତ୍ର ଗଣ",
                yogaNatureHeading = "ଯୋଗ ପ୍ରକୃତି",
                karanaTypeHeading = "କରଣ ପ୍ରକାର",
                rahuKalamSpotlightTitle = "ରାହୁକାଳ (ଅଶୁଭ ବର୍ଜ୍ୟ ସମୟ)",
                rahuKalamAvoidNote = "ରାହୁକାଳରେ ନୂତନ ଶୁଭ କାର୍ଯ୍ୟ କିମ୍ବା ଯାତ୍ରା ଆରମ୍ଭ କରନ୍ତୁ ନାହିଁ।",
                daylightTimelineTitle = "ଦିନମାନ ଶୁଭ ମୁହୂର୍ତ୍ତ ଓ ରାହୁକାଳ ସମୟ-রেଖା",
                daylightTimelineSubtitle = "ସୂର୍ଯ୍ୟୋଦୟରୁ ସୂର୍ଯ୍ୟାସ୍ତ ପର୍ଯ୍ୟନ୍ତ ଶୁଭ ଓ ରାହୁକାଳ ସମୟ",
                durationLabel = "ଅବଧି",
                minutesUnit = "ମିନିଟ୍",
                filterAllTimings = "ସମସ୍ତ ସମୟ (୧୩)",
                filterAuspiciousOnly = "ଶୁଭ ମୁହୂର୍ତ୍ତ (୮)",
                filterInauspiciousOnly = "ରାହୁକାଳ ଓ ଅଶୁଭ (୫)",
                bhadraCautionBadge = "ଭଦ୍ରା ସତର୍କତା"
            )
            code == "te" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "రోజువారీ వైదిక పంచాంగ వివరాలు",
                detailViewSubtitle = "తిథి, నక్షత్రం, యోగం, కరణం & రాహుకాలం / శుభ ముహూర్త విశ్లేషణ",
                openDetailViewButton = "వైదిక పంచాంగం & రాహుకాల వివరాలు",
                deityLabel = "అధిష్టాన దేవత",
                rulerPlanetLabel = "అధిపతి గ్రహం",
                tithiGroupHeading = "తిథి వర్గం",
                nakshatraGanaHeading = "నక్షత్ర గణం",
                yogaNatureHeading = "యోగ స్వభావం",
                karanaTypeHeading = "కరణ రకం",
                rahuKalamSpotlightTitle = "రాహుకాలం (వర్జ్య సమయం)",
                rahuKalamAvoidNote = "రాహుకాలంలో కొత్త శుభకార్యాలు, ప్రయాణాలు లేదా ఒప్పందాలు ప్రారంభించవద్దు.",
                daylightTimelineTitle = "పగటి శుభ ముహూర్తాలు & రాహుకాలం కాలరేఖ",
                daylightTimelineSubtitle = "సూర్యోదయం నుండి సూర్యాస్తమయం వరకు శుభ మరియు రాహుకాల విభాగాలు",
                durationLabel = "వ్యవధి",
                minutesUnit = "నిమిషాలు",
                filterAllTimings = "అన్ని సమయాలు (13)",
                filterAuspiciousOnly = "శుభ ముహూర్తాలు (8)",
                filterInauspiciousOnly = "రాహుకాలం & అశుభం (5)",
                bhadraCautionBadge = "భద్ర హెచ్చరిక"
            )
            code == "ta" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "தினசரி வேத பஞ்சாங்க விவரம்",
                detailViewSubtitle = "திதி, நட்சத்திரம், யோகம், கரணம் & ராகு காலம் / சுப முகூர்த்தம்",
                openDetailViewButton = "வேத பஞ்சாங்கம் & ராகு கால விவரம்",
                deityLabel = "அதிதேவதை",
                rulerPlanetLabel = "அதிபதி கிரகம்",
                tithiGroupHeading = "திதி வகை",
                nakshatraGanaHeading = "நட்சத்திர கணம்",
                yogaNatureHeading = "யோக தன்மை",
                karanaTypeHeading = "கரண வகை",
                rahuKalamSpotlightTitle = "ராகு காலம் (தவிர்க்க வேண்டிய நேரம்)",
                rahuKalamAvoidNote = "ராகு காலத்தில் புதிய சுப காரியங்கள், ஒப்பந்தங்கள் அல்லது பயணங்களைத் தொடங்க வேண்டாம்.",
                daylightTimelineTitle = "பகல் நேர சுப முகூர்த்தம் & ராகு கால வரைபடம்",
                daylightTimelineSubtitle = "சூரிய உதயம் முதல் அஸ்தமனம் வரை நல்ல நேரம் மற்றும் ராகு காலம்",
                durationLabel = "கால அளவு",
                minutesUnit = "நிமிடங்கள்",
                filterAllTimings = "அனைத்து நேரங்கள் (13)",
                filterAuspiciousOnly = "சுப முகூர்த்தம் (8)",
                filterInauspiciousOnly = "ராகு காலம் & அசுபம் (5)",
                bhadraCautionBadge = "பத்ரை கவனம்"
            )
            code == "kn" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "ದೈನಂದಿನ ವೈದಿಕ ಪಂಚಾಂಗ ವಿವರ",
                detailViewSubtitle = "ತಿಥಿ, ನಕ್ಷತ್ರ, ಯೋಗ, ಕರಣ ಮತ್ತು ರಾಹುಕಾಲ / ಶುಭ ಮುಹೂರ್ತ ವಿಶ್ಲೇಷಣೆ",
                openDetailViewButton = "ವೈದಿಕ ಪಂಚಾಂಗ ಮತ್ತು ರಾಹುಕಾಲ ವಿವರ",
                deityLabel = "ಅಧಿದೇವತೆ",
                rulerPlanetLabel = "ಅಧಿಪತಿ ಗ್ರಹ",
                tithiGroupHeading = "ತಿಥಿ ವರ್ಗ",
                nakshatraGanaHeading = "ನಕ್ಷತ್ರ ಗಣ",
                yogaNatureHeading = "ಯೋಗ స్వಭಾವ".replace("స్వ", "ಸ್ವ"),
                karanaTypeHeading = "ಕರಣ ಪ್ರಕಾರ",
                rahuKalamSpotlightTitle = "ರಾಹುಕಾಲ (ವರ್ಜ್ಯ ಸಮಯ)",
                rahuKalamAvoidNote = "ರಾಹುಕಾಲದಲ್ಲಿ ಹೊಸ ಶುಭ ಕಾರ್ಯ, ಪ್ರಯಾಣ ಅಥವಾ ಒಪ್ಪಂದಗಳನ್ನು ಪ್ರಾರಂಭಿಸಬೇಡಿ.",
                daylightTimelineTitle = "ಹಗಲಿನ ಶುಭ ಮುಹೂರ್ತ ಮತ್ತು ರಾಹುಕಾಲ ಸಮಯರೇಖೆ",
                daylightTimelineSubtitle = "ಸೂರ್ಯೋದಯದಿಂದ ಸೂರ್ಯಾಸ್ತದವರೆಗೆ ಶುಭ ಮತ್ತು ರಾಹುಕಾಲ ಸಮಯ",
                durationLabel = "ಅವಧಿ",
                minutesUnit = "ನಿಮಿಷ",
                filterAllTimings = "ಎಲ್ಲಾ ಸಮಯಗಳು (13)",
                filterAuspiciousOnly = "ಶುಭ ಮುಹೂರ್ತ (8)",
                filterInauspiciousOnly = "ರಾಹುಕಾಲ & ಅಶುಭ (5)",
                bhadraCautionBadge = "ಭದ್ರಾ ಎಚ್ಚರಿಕೆ"
            )
            code == "ml" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "ദൈനംദിന വൈദിക പഞ്ചാംഗ വിവരണം",
                detailViewSubtitle = "തിഥി, നക്ഷത്രം, യോഗം, കരണം & രാഹുകാലം / ശുഭമുഹൂർത്തം",
                openDetailViewButton = "വൈദിക പഞ്ചാംഗം & രാഹുകാല വിവരണം",
                deityLabel = "അധിദേവത",
                rulerPlanetLabel = "അധിപ ഗ്രഹം",
                tithiGroupHeading = "തിഥി വിഭാഗം",
                nakshatraGanaHeading = "നക്ഷത്ര গണം".replace("গ", "ഗ"),
                yogaNatureHeading = "യോഗ സ്വഭാവം",
                karanaTypeHeading = "കരണ വിഭാഗം",
                rahuKalamSpotlightTitle = "രാഹുകാലം (ഒഴിവാക്കേണ്ട സമയം)",
                rahuKalamAvoidNote = "രാഹുകാലത്ത് പുതിയ ശുഭകാര്യങ്ങളോ യാത്രകളോ ആരംഭിക്കരുത്.",
                daylightTimelineTitle = "പകൽ ശുഭമുഹൂർത്തം & രാഹുകാല സമയരേഖ",
                daylightTimelineSubtitle = "സൂര്യോദയം മുതൽ സൂര്യാസ്തമയം വരെയുള്ള ശുഭ-അശുഭ സമയങ്ങൾ",
                durationLabel = "ദൈർഘ്യം",
                minutesUnit = "മിനിറ്റ്",
                filterAllTimings = "എല്ലാ സമയങ്ങളും (13)",
                filterAuspiciousOnly = "ശുഭമുഹൂർത്തം (8)",
                filterInauspiciousOnly = "രാഹുകാലം & അശുഭം (5)",
                bhadraCautionBadge = "ഭദ്രാ ശ്രദ്ധ"
            )
            code == "gu" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "દૈનિક વૈદિક પંચાંગ વિગત",
                detailViewSubtitle = "તિથિ, નક્ષત્ર, યોગ, કરણ અને રાહુકાળ / શુભ મુહૂર્ત વિશ્લેષણ",
                openDetailViewButton = "વૈદિક પંચાંગ અને રાહુકાળ વિગત",
                deityLabel = "અધિષ્ઠાતા દેવતા",
                rulerPlanetLabel = "સ્વામી ગ્રહ",
                tithiGroupHeading = "તિથિ વર્ગ",
                nakshatraGanaHeading = "નક્ષત્ર ગણ",
                yogaNatureHeading = "યોગ સ્વભાવ",
                karanaTypeHeading = "કરણ પ્રકાર",
                rahuKalamSpotlightTitle = "રાહુકાળ (અશુભ વર્જ્ય સમય)",
                rahuKalamAvoidNote = "રાહુકાળ દરમિયાન નવા શુભ કાર્યો કે મુસાફરી શરૂ કરવાનું ટાળો.",
                daylightTimelineTitle = "દિનમાન શુભ મુહૂર્ત અને રાહુકાળ સમયરેખા",
                daylightTimelineSubtitle = "સૂર્યોદયથી સૂર્યાસ્ત સુધી શુભ અને રાહુકાળ સમયગાળો",
                durationLabel = "સમયગાળો",
                minutesUnit = "મિનિટ",
                filterAllTimings = "બધા સમય (13)",
                filterAuspiciousOnly = "શુભ મુહૂર્ત (8)",
                filterInauspiciousOnly = "રાહુકાળ અને અશુભ (5)",
                bhadraCautionBadge = "ભદ્રા સાવચેતી"
            )
            code == "pa" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "ਰੋਜ਼ਾਨਾ ਵੈਦਿਕ ਪੰਚਾਂਗ ਵੇਰਵਾ",
                detailViewSubtitle = "ਤਿਥੀ, ਨਕਸ਼ਤਰ, ਯੋਗ, ਕਰਣ ਅਤੇ ਰਾਹੂਕਾਲ / ਸ਼ੁਭ ਮੁਹੂਰਤ",
                openDetailViewButton = "ਵੈਦਿਕ ਪੰਚਾਂਗ ਅਤੇ ਰਾਹੂਕਾਲ ਵੇਰਵਾ",
                deityLabel = "ਅਧਿਸ਼ਠਾਤਾ ਦੇਵਤਾ",
                rulerPlanetLabel = "ਸੁਆਮੀ ਗ੍ਰਹਿ",
                tithiGroupHeading = "ਤਿਥੀ ਵਰਗ",
                nakshatraGanaHeading = "ਨਕਸ਼ਤਰ ਗਣ",
                yogaNatureHeading = "ਯੋਗ ਸੁਭਾਅ",
                karanaTypeHeading = "ਕਰਣ ਕਿਸਮ",
                rahuKalamSpotlightTitle = "ਰਾਹੂਕਾਲ (ਵਰਜਿਤ ਸਮਾਂ)",
                rahuKalamAvoidNote = "ਰਾਹੂਕਾਲ ਵਿੱਚ ਨਵੇਂ ਸ਼ੁਭ ਕਾਰਜ ਜਾਂ ਯਾਤਰਾ ਸ਼ੁਰੂ ਨਾ ਕਰੋ।",
                daylightTimelineTitle = "ਦਿਨ ਦੇ ਸ਼ੁਭ ਮੁਹੂਰਤ ਅਤੇ ਰਾਹੂਕਾਲ ਸਮਾਂ-ਰੇਖਾ",
                daylightTimelineSubtitle = "ਸੂਰਜ ਚੜ੍ਹਨ ਤੋਂ ਸੂਰਜ ڈੁੱਬਣ ਤੱਕ ਸ਼ੁਭ ਅਤੇ ਰਾਹੂਕਾਲ ਸਮਾਂ",
                durationLabel = "ਮਿਆਦ",
                minutesUnit = "ਮਿੰਟ",
                filterAllTimings = "ਸਾਰੇ ਸਮੇਂ (13)",
                filterAuspiciousOnly = "ਸ਼ੁਭ ਮੁਹੂਰਤ (8)",
                filterInauspiciousOnly = "ਰਾਹੂਕਾਲ ਤੇ ਅਸ਼ੁਭ (5)",
                bhadraCautionBadge = "ਭਦਰਾ ਸਾਵਧਾਨੀ"
            )
            code in setOf("ur", "ks", "sd") -> VedicPanchangDetailUiLabels(
                detailViewTitle = "روزانہ ویدک پنچانگ تفصیل",
                detailViewSubtitle = "تتھی، نکشتر، یوگ، کرن اور راہو کال / مبارک اوقات",
                openDetailViewButton = "ویدک پنچانگ اور راہو کال تفصیل",
                deityLabel = "دیوتا",
                rulerPlanetLabel = "حاکم سیارہ",
                tithiGroupHeading = "تتھی درجہ",
                nakshatraGanaHeading = "نکشتر گن",
                yogaNatureHeading = "یوگ نوعیت",
                karanaTypeHeading = "کرن قسم",
                rahuKalamSpotlightTitle = "راہو کال (احتیاطی وقت)",
                rahuKalamAvoidNote = "راہو کال کے دوران نئے اہم کام یا سفر کا آغاز نہ کریں۔",
                daylightTimelineTitle = "دن کے مبارک اوقات اور راہو کال ٹائم لائن",
                daylightTimelineSubtitle = "طلوع آفتاب سے غروب آفتاب تک مبارک اور راہو کال کے اوقات",
                durationLabel = "دورانیہ",
                minutesUnit = "منٹ",
                filterAllTimings = "تمام اوقات (13)",
                filterAuspiciousOnly = "مبارک اوقات (8)",
                filterInauspiciousOnly = "راہو کال و احتیاط (5)",
                bhadraCautionBadge = "بھدرا احتیاط"
            )
            code == "sat" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "ᱫᱤᱱᱟᱹᱢ ᱵᱮᱫᱤᱠ ᱯᱟᱸᱡᱤᱠᱟ ᱵᱤᱵᱽᱨᱚᱱ",
                detailViewSubtitle = "ᱛᱤᱛᱷᱤ, ᱱᱚᱠᱷᱭᱚᱛᱨᱚ, ᱡᱳᱜᱽ, ᱠᱚᱨᱚᱱ ᱟᱨ ᱨᱟᱦᱩ ᱠᱟᱲ / ᱥᱩᱵᱷ ᱢᱩᱦᱩᱨᱛᱚ",
                openDetailViewButton = "ᱵᱮᱫᱤᱠ ᱯᱟᱸᱡᱤᱠᱟ ᱟᱨ ᱨᱟᱦᱩ ᱠᱟᱲ",
                deityLabel = "ᱫᱮᱵᱽᱛᱟ",
                rulerPlanetLabel = "ᱜᱽᱨᱚᱦᱚ",
                tithiGroupHeading = "ᱛᱤᱛᱷᱤ ᱦᱟᱹᱴᱤᱧ",
                nakshatraGanaHeading = "ᱱᱚᱠᱷᱭᱚᱛᱨᱚ ᱜᱚᱱ",
                yogaNatureHeading = "ᱡᱳᱜᱽ ᱥᱚᱵᱷᱟᱵᱽ",
                karanaTypeHeading = "ᱠᱚᱨᱚᱱ ᱨᱚᱠᱚᱢ",
                rahuKalamSpotlightTitle = "ᱨᱟᱦᱩ ᱠᱟᱲ (ᱵᱚᱨᱡᱚᱢ ᱚᱠᱛᱚ)",
                rahuKalamAvoidNote = "ᱨᱟᱦᱩ ᱠᱟᱲ ᱚᱠᱛᱚ ᱨᱮ ᱱᱟᱣᱟ ᱥᱩᱵᱷ ᱠᱟᱹᱢᱤ ᱟᱨ ᱥᱟᱸᱜᱷᱟᱨ ᱟᱞᱚᱯᱮ ᱮᱦᱚᱵᱟ ᱾",
                daylightTimelineTitle = "ᱥᱤᱧ ᱵᱮᱲᱟ ᱥᱩᱵᱷ ᱢᱩᱦᱩᱨᱛᱚ ᱟᱨ ᱨᱟᱦᱩ ᱠᱟᱲ",
                daylightTimelineSubtitle = "ᱥᱤᱧ ᱨᱟᱠᱟᱵ ᱠᱷᱚᱱ ᱥᱤᱧ ᱦᱟᱹᱥᱩᱨ ᱫᱷᱟᱹᱵᱤᱡ ᱥᱩᱵᱷ ᱟᱨ ᱨᱟᱦᱩ ᱠᱟᱲ",
                durationLabel = "ᱚᱠᱛᱚ",
                minutesUnit = "ᱴᱤᱯᱤᱡ",
                filterAllTimings = "ᱡᱚᱛᱚ ᱚᱠᱛᱚ (᱑᱓)",
                filterAuspiciousOnly = "ᱥᱩᱵᱷ ᱢᱩᱦᱩᱨᱛᱚ (᱘)",
                filterInauspiciousOnly = "ᱨᱟᱦᱩ ᱠᱟᱲ (᱕)",
                bhadraCautionBadge = "ᱵᱷᱚᱫᱽᱨᱟ ᱥᱚᱛᱚᱨᱠᱚ"
            )
            code == "mni" -> VedicPanchangDetailUiLabels(
                detailViewTitle = "ꯅꯣꯡꯃꯒꯤ ꯕꯩꯗꯤꯛ ꯄꯟꯆꯥꯡ ꯋꯥꯔꯣꯜ",
                detailViewSubtitle = "ꯇꯤꯊꯤ, ꯅꯛꯁꯇ꯭ꯔ, ꯌꯣꯒ, ꯀꯔꯟ ꯑꯃꯁꯨꯡ ꯔꯥꯍꯨ ꯀꯥꯜ / ꯑꯐꯕ ꯃꯇꯝ",
                openDetailViewButton = "ꯕꯩꯗꯤꯛ ꯄꯟꯆꯥꯡ ꯑꯃꯁꯨꯡ ꯔꯥꯍꯨ ꯀꯥꯜ",
                deityLabel = "ꯂꯥꯏ",
                rulerPlanetLabel = "ꯒ꯭ꯔꯍ",
                tithiGroupHeading = "ꯇꯤꯊꯤ ꯀꯥꯡꯂꯨꯞ",
                nakshatraGanaHeading = "ꯅꯛꯁꯇ꯭ꯔ ꯒꯟ",
                yogaNatureHeading = "ꯌꯣꯒ ꯃꯑꯣꯡ",
                karanaTypeHeading = "ꯀꯔꯟ ꯃꯈꯜ",
                rahuKalamSpotlightTitle = "ꯔꯥꯍꯨ ꯀꯥꯜ (ꯉꯥꯛꯊꯣꯛꯀꯗꯕ ꯃꯇꯝ)",
                rahuKalamAvoidNote = "ꯔꯥꯍꯨ ꯀꯥꯜ ꯃꯇꯝꯗ ꯑꯅꯧꯕ ꯑꯐꯕ ꯊꯕꯛ ꯍꯧꯕ ꯂꯦꯞꯄꯤꯌꯨ ꯫",
                daylightTimelineTitle = "ꯅꯨꯃꯤꯠꯀꯤ ꯑꯐꯕ ꯃꯨꯍꯨꯔꯇ ꯑꯃꯁꯨꯡ ꯔꯥꯍꯨ ꯀꯥꯜ",
                daylightTimelineSubtitle = "ꯅꯨꯃꯤꯠ ꯊꯣꯛꯄꯗꯒꯤ ꯇꯥꯕ ꯐꯥꯎꯕꯒꯤ ꯑꯐꯕ ꯑꯃꯁꯨꯡ ꯔꯥꯍꯨ ꯀꯥꯜ",
                durationLabel = "ꯃꯇꯝ",
                minutesUnit = "ꯃꯤꯅꯤꯠ",
                filterAllTimings = "ꯃꯇꯝ ꯄꯨꯝꯅꯃꯛ (꯱꯳)",
                filterAuspiciousOnly = "ꯑꯐꯕ ꯃꯨꯍꯨꯔꯇ (꯸)",
                filterInauspiciousOnly = "ꯔꯥꯍꯨ ꯀꯥꯜ (꯵)",
                bhadraCautionBadge = "ꯚꯗ꯭ꯔꯥ ꯆꯦꯛꯁꯤꯟꯕ"
            )
            else -> VedicPanchangDetailUiLabels(
                detailViewTitle = "Daily Vedic Panchang Detail View",
                detailViewSubtitle = "Tithi, Nakshatra, Yoga, Karana & Rahu Kalam / Shubh Muhurat Analysis",
                openDetailViewButton = "Vedic Panchang & Rahu Kalam Details",
                deityLabel = "Presiding Deity",
                rulerPlanetLabel = "Ruling Planet",
                tithiGroupHeading = "Tithi Group",
                nakshatraGanaHeading = "Nakshatra Gana",
                yogaNatureHeading = "Yoga Nature",
                karanaTypeHeading = "Karana Type",
                rahuKalamSpotlightTitle = "Rahu Kalam (Inauspicious Caution Window)",
                rahuKalamAvoidNote = "Avoid initiating new ventures, ceremonies, contracts, or journeys during Rahu Kalam; ongoing routine work may continue.",
                daylightTimelineTitle = "Daylight Auspicious & Rahu Kalam Spectrum",
                daylightTimelineSubtitle = "Sunrise-to-sunset visual timeline of Shubh Muhurats (Green) and Rahu Kalam / Ashubh windows (Crimson)",
                durationLabel = "Duration",
                minutesUnit = "min",
                filterAllTimings = "All Windows (13)",
                filterAuspiciousOnly = "Auspicious (8)",
                filterInauspiciousOnly = "Rahu Kalam & Ashubh (5)",
                bhadraCautionBadge = "Bhadra Caution"
            )
        }
    }
}
