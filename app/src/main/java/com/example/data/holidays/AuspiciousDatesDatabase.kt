package com.example.data.holidays

import com.example.localization.I18nFormatter
import com.example.localization.I18nLocaleManager
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.floor

/**
 * Categories of traditional Indian auspicious dates computed astronomically and curated
 * with authentic localized names across all major Indian languages.
 */
enum class AuspiciousDateCategory(val defaultLabel: String) {
    EKADASHI("Ekadashi"),
    PURNIMA("Purnima"),
    AMAVASYA("Amavasya"),
    PRADOSH_VRAT("Pradosh Vrat"),
    SANKASHTI_CHATURTHI("Sankashti Chaturthi"),
    SANKRANTI("Solar Sankranti"),
    SHUBH_MUHURAT_YOGA("Shubh Muhurat");

    fun localizedLabel(languageCode: String): String {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return categoryLabels[this]?.get(code)
            ?: when (code) {
                "mai", "ne", "kok", "doi", "brx", "sa", "sat" -> categoryLabels[this]?.get("hi")
                "mni" -> categoryLabels[this]?.get("bn")
                "sd" -> categoryLabels[this]?.get("ur")
                else -> null
            }
            ?: defaultLabel
    }

    companion object {
        private val categoryLabels: Map<AuspiciousDateCategory, Map<String, String>> = mapOf(
            EKADASHI to mapOf(
                "hi" to "एकादशी", "bn" to "একাদশী", "te" to "ఏకాదశి", "mr" to "एकादशी",
                "ta" to "ஏகாதசி", "ur" to "ایکادشی", "gu" to "એકાદશી", "kn" to "ಏಕಾದಶಿ",
                "or" to "ଏକାଦଶୀ", "ml" to "ഏകാദശി", "pa" to "ਇਕਾਦਸ਼ੀ", "as" to "একাদশী", "ks" to "ایکادشی"
            ),
            PURNIMA to mapOf(
                "hi" to "पूर्णिमा", "bn" to "পূর্ণিমা", "te" to "పౌర్ణమి", "mr" to "पौर्णिमा",
                "ta" to "பௌர்ணமி", "ur" to "پورنیما", "gu" to "પૂનમ", "kn" to "ಹುಣ್ಣಿಮೆ",
                "or" to "ପୂର୍ଣ୍ଣିମା", "ml" to "പൗർണ്ണമി", "pa" to "ਪੂਰਨਮਾਸ਼ੀ", "as" to "পূৰ্ণিমা", "ks" to "پورنیما"
            ),
            AMAVASYA to mapOf(
                "hi" to "अमावस्या", "bn" to "অমাবস্যা", "te" to "అమావాస్య", "mr" to "अमावस्या",
                "ta" to "அமாவாசை", "ur" to "اماوسیا", "gu" to "અમાસ", "kn" to "ಅಮಾವಾಸ್ಯೆ",
                "or" to "ଅମାବାସ୍ୟା", "ml" to "അമാവാസി", "pa" to "ਮੱਸਿਆ", "as" to "অমাৱস্যা", "ks" to "اماوسیا"
            ),
            PRADOSH_VRAT to mapOf(
                "hi" to "प्रदोष व्रत", "bn" to "প্রদোষ ব্রত", "te" to "ప్రదోషం", "mr" to "प्रदोष व्रत",
                "ta" to "பிரதோஷம்", "ur" to "پردوش ورت", "gu" to "પ્રદોષ વ્રત", "kn" to "ಪ್ರದೋಷ",
                "or" to "ପ୍ରଦୋଷ ବ୍ରତ", "ml" to "പ്രദോഷം", "pa" to "ਪ੍ਰਦੋਸ਼ ਵਰਤ", "as" to "প্ৰদোষ ব্ৰত", "ks" to "پردوش"
            ),
            SANKASHTI_CHATURTHI to mapOf(
                "hi" to "संकष्टी चतुर्थी", "bn" to "সঙ্কষ্টী চতুর্থী", "te" to "సంకష్టహర చతుర్థి", "mr" to "संकष्टी चतुर्थी",
                "ta" to "சங்கடஹர சதுர்த்தி", "ur" to "سنکشٹی چترتھی", "gu" to "સંકષ્ટ ચતુર્થી", "kn" to "ಸಂಕಷ್ಟಹರ ಚತುರ್ಥಿ",
                "or" to "ସଙ୍କଷ୍ଟୀ ଚତୁର୍ଥୀ", "ml" to "സങ്കഷ്ടി ചതുർത്ഥി", "pa" to "ਸੰਕਸ਼ਟੀ ਚਤੁਰਥੀ", "as" to "সঙ্কষ্টী চতুৰ্থী", "ks" to "سنکشٹی چترتھی"
            ),
            SANKRANTI to mapOf(
                "hi" to "संक्रांति", "bn" to "সংক্রান্তি", "te" to "సంక్రాంతి", "mr" to "संक्रांत",
                "ta" to "மாதப்பிறப்பு / சங்கராந்தி", "ur" to "سنکرانتی", "gu" to "સંક્રાંતિ", "kn" to "ಸಂಕ್ರಾಂತಿ",
                "or" to "ସଂକ୍ରାନ୍ତି", "ml" to "സംക്രമം", "pa" to "ਸੰਗਰਾਂਦ", "as" to "সংক্ৰান্তি", "ks" to "سنکرانتی"
            ),
            SHUBH_MUHURAT_YOGA to mapOf(
                "hi" to "शुभ मुहूर्त", "bn" to "শুভ মুহূর্ত", "te" to "శుభ ముహూర్తం", "mr" to "शुभ मुहूर्त",
                "ta" to "சுப முகூர்த்தம்", "ur" to "مبارک مہورت", "gu" to "શુભ મુહૂર્ત", "kn" to "ಶುಭ ಮುಹೂರ್ತ",
                "or" to "ଶୁଭ ମୁହୂର୍ତ୍ତ", "ml" to "ശുഭ മുഹൂർത്തം", "pa" to "ਸ਼ੁਭ ਮੁਹੂਰਤ", "as" to "শুভ মুহূৰ্ত", "ks" to "شُبھ مہورت"
            )
        )
    }
}

/**
 * A traditional Indian auspicious date (Ekadashi, Purnima, Amavasya, Pradosh Vrat, Sankashti
 * Chaturthi, Solar Sankranti, or Siddha/Pushya Shubh Muhurat) localized to the active language.
 */
data class AuspiciousDateRecord(
    val id: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val category: AuspiciousDateCategory,
    val defaultName: String,
    val localizedName: String,
    val tithiSummary: String,
    val nakshatraSummary: String,
    val auspiciousFor: String,
    val traditionNote: String,
    val isGoldenSiddhaDay: Boolean = false
) {
    fun dateIso(): String = "%04d-%02d-%02d".format(year, month, day)

    fun localizedFormattedDate(language: IndianLanguage, useNativeNumerals: Boolean): String =
        I18nFormatter.formatShortDate(year, month, day, language, useNativeNumerals)
}

/**
 * Explicit mapping from every Indian language to its primary & associated states, traditional
 * calendar/era system, and regional holiday emphasis.
 */
data class LanguageCalendarProfile(
    val languageCode: String,
    val primaryState: IndianState,
    val associatedStates: Set<IndianState>,
    val traditionalCalendarSystem: String,
    val nativeEraLabel: String,
    val emphasizedReligions: Set<HolidayReligion>
)

/**
 * Unified calendar bundle mapped dynamically to the user's selected Indian language setting,
 * uniting National Public Holidays, Language-Mapped Regional State Public Holidays, Regional
 * Cultural Festivals, and Traditional Auspicious Dates.
 */
data class LanguageMappedCalendarBundle(
    val language: IndianLanguage,
    val year: Int,
    val profile: LanguageCalendarProfile,
    val nationalPublicHolidays: List<HolidayRecord>,
    val regionalPublicHolidays: List<HolidayRecord>,
    val regionalFestivals: List<HolidayRecord>,
    val auspiciousDates: List<AuspiciousDateRecord>
)

/**
 * Comprehensive database of traditional auspicious dates (Ekadashi, Purnima, Amavasya,
 * Pradosh Vrat, Sankashti Chaturthi, 12 Solar Sankrantis, and Siddha / Guru-Ravi Pushya
 * Shubh Muhurats) dynamically mapped and localized to every supported Indian language.
 */
object AuspiciousDatesDatabase {

    private val yearCache = ConcurrentHashMap<Pair<Int, String>, List<AuspiciousDateRecord>>()

    private val rashiSankrantiNamesEn = listOf(
        "Mesha Sankranti", "Vrishabha Sankranti", "Mithuna Sankranti", "Karka Sankranti",
        "Simha Sankranti", "Kanya Sankranti", "Tula Sankranti", "Vrischika Sankranti",
        "Dhanu Sankranti", "Makara Sankranti", "Kumbha Sankranti", "Meena Sankranti"
    )

    private val tamilSolarMonthNames = listOf(
        "Chithirai Pirappu (சித்திரை)", "Vaikasi (வைகாசி)", "Aani (ஆனி)", "Aadi (ஆடி)",
        "Avani (ஆவணி)", "Purattasi (புரட்டாசி)", "Aippasi (ஐப்பசி)", "Karthigai (கார்த்திகை)",
        "Margazhi (மார்கழி)", "Thai Pongal (தை)", "Maasi (மாசி)", "Panguni (பங்குனி)"
    )

    private val malayalamSolarMonthNames = listOf(
        "Medam / Vishu (മേടം)", "Edavam (ഇടവം)", "Mithunam (മിഥുനം)", "Karkidakam (കർക്കടകം)",
        "Chingam (ചിങ്ങം)", "Kanni (കന്നി)", "Thulam (തുലാം)", "Vrischikam (വൃശ്ചികം)",
        "Dhanu (ധനു)", "Makaram (മകരം)", "Kumbham (കുംഭം)", "Meenam (മീനം)"
    )

    private val punjabiSangrandNames = listOf(
        "Vaisakh Sangrand (ਵੈਸਾਖ ਸੰਗਰਾਂਦ)", "Jeth Sangrand (ਜੇਠ)", "Harh Sangrand (ਹਾੜ)",
        "Sawan Sangrand (ਸਾਉਣ)", "Bhadon Sangrand (ਭਾਦੋਂ)", "Assu Sangrand (ਅੱਸੂ)",
        "Katak Sangrand (ਕੱਤਕ)", "Maghar Sangrand (ਮੱਘਰ)", "Poh Sangrand (ਪੋਹ)",
        "Magh Sangrand (ਮਾਘ)", "Phaggan Sangrand (ਫੱਗਣ)", "Chet Sangrand (ਚੇਤ)"
    )

    private val bengaliSankrantiNames = listOf(
        "পহেলা বৈশাখ / মেষ সংক্রান্তি", "বৃষ সংক্রান্তি", "মিথুন সংক্রান্তি", "কর্কট সংক্রান্তি",
        "সিংহ সংক্রান্তি", "কন্যা সংক্রান্তি", "তুলা সংক্রান্তি", "বৃশ্চিক সংক্রান্তি",
        "ধনু সংক্রান্তি", "মকর সংক্রান্তি / পৌষ পার্বণ", "কুম্ভ সংক্রান্তি", "চৈত্র / মীন সংক্রান্তি"
    )

    private val odiaSankrantiNames = listOf(
        "ପଣା / ମେଷ ସଂକ୍ରାନ୍ତି", "ବୃଷ ସଂକ୍ରାନ୍ତି", "ରଜ / ମିଥୁନ ସଂକ୍ରାନ୍ତି", "କର୍କଟ ସଂକ୍ରାନ୍ତି",
        "ସିଂହ ସଂକ୍ରାନ୍ତି", "କନ୍ୟା ସଂକ୍ରାନ୍ତି", "ଗର୍ଭଣା / ତୁଳା ସଂକ୍ରାନ୍ତି", "ବିଛା ସଂକ୍ରାନ୍ତି",
        "ଧନୁ ସଂକ୍ରାନ୍ତି", "ମକର ସଂକ୍ରାନ୍ତି", "କୁମ୍ଭ ସଂକ୍ରାନ୍ତି", "ମୀନ ସଂକ୍ରାନ୍ତି"
    )

    private val assameseSankrantiNames = listOf(
        "ব'হাগ / মেষ সংক্ৰান্তি", "জেঠ / বৃষ সংক্ৰান্তি", "আহাৰ / মিথুন সংক্ৰান্তি", "শাওণ / কৰ্কট সংক্ৰান্তি",
        "ভাদ / সিংহ সংক্ৰান্তি", "আহিন / কন্যা সংক্ৰান্তি", "কাতি / তুলা সংক্ৰান্তি", "আঘোণ / বৃশ্চিক সংক্ৰান্তি",
        "পুহ / ধনু সংক্ৰান্তি", "মাঘ / মকৰ সংক্ৰান্তি", "ফাগুন / কুম্ভ সংক্ৰান্তি", "চ'ত / মীন সংক্ৰান্তি"
    )

    private val goldenSiddhaKeys: Map<String, Pair<String, String>> = mapOf(
        "vasant_panchami" to ("Basant Panchami (Abujha Muhurat)" to "Learning, Vidyarambham, weddings & new beginnings"),
        "ugadi_gudi_padwa" to ("Ugadi / Gudi Padwa (Sade-Teen Muhurat)" to "New ventures, Griha Pravesh & gold purchases"),
        "akshaya_tritiya" to ("Akshaya Tritiya (Eternal Muhurat)" to "Gold, investments, weddings, charity & new businesses"),
        "dussehra" to ("Vijayadashami (Sade-Teen Muhurat)" to "New vehicles, career starts, education & ceremonies"),
        "dhanteras" to ("Dhanteras (Dhanvantari Trayodashi)" to "Prosperity purchases, health prayers & festive lamps")
    )

    fun auspiciousDatesForYear(year: Int, languageCode: String): List<AuspiciousDateRecord> {
        val normalized = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return yearCache.getOrPut(year to normalized) {
            buildYearDatabase(year, normalized)
        }
    }

    fun auspiciousDatesForMonth(year: Int, monthOneBased: Int, languageCode: String): List<AuspiciousDateRecord> =
        auspiciousDatesForYear(year, languageCode).filter { it.month == monthOneBased }

    fun auspiciousDatesForDay(year: Int, monthOneBased: Int, day: Int, languageCode: String): List<AuspiciousDateRecord> =
        auspiciousDatesForYear(year, languageCode).filter { it.month == monthOneBased && it.day == day }

    private fun buildYearDatabase(year: Int, languageCode: String): List<AuspiciousDateRecord> {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val profile = LanguageHolidayMapper.profileFor(languageCode)
        val records = mutableListOf<AuspiciousDateRecord>()

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 6)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Previous day's Sun sidereal Rashi to detect exact Solar Sankranti transitions
        val prevDayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -1) }
        val prevPanchang = PanchangEngine.computeForDate(
            year = prevDayCal.get(Calendar.YEAR),
            monthOneBased = prevDayCal.get(Calendar.MONTH) + 1,
            day = prevDayCal.get(Calendar.DAY_OF_MONTH),
            language = language,
            state = profile.primaryState
        )
        var lastSunRashi = floor(((prevPanchang.sunSiderealLonDeg % 360.0) + 360.0) % 360.0 / 30.0).toInt() % 12
        var lastTithiIndex = prevPanchang.tithiIndex

        val daysInYear = if (isLeapYear(year)) 366 else 365
        repeat(daysInYear) {
            val m = cal.get(Calendar.MONTH) + 1
            val d = cal.get(Calendar.DAY_OF_MONTH)
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

            val p = PanchangEngine.computeForDate(
                year = year,
                monthOneBased = m,
                day = d,
                language = language,
                state = profile.primaryState
            )
            val sunRashi = floor(((p.sunSiderealLonDeg % 360.0) + 360.0) % 360.0 / 30.0).toInt() % 12
            val tithiIdx = p.tithiIndex // 0..29 (0..14 Shukla, 15..29 Krishna)
            val masa = p.hinduMasaName
            val tithiChanged = tithiIdx != lastTithiIndex

            // 1. Solar Sankranti (exact zodiac sign ingress of Sun)
            if (sunRashi != lastSunRashi) {
                val enName = rashiSankrantiNamesEn[sunRashi]
                val locName = localizedSankrantiName(sunRashi, languageCode)
                records.add(
                    AuspiciousDateRecord(
                        id = "sankranti_${year}_${sunRashi}",
                        year = year,
                        month = m,
                        day = d,
                        category = AuspiciousDateCategory.SANKRANTI,
                        defaultName = enName,
                        localizedName = locName,
                        tithiSummary = "${p.pakshaName} · ${p.tithiName}",
                        nakshatraSummary = p.nakshatraName,
                        auspiciousFor = "Surya Arghya, charity (Daan), sacred bath & new solar month prayers",
                        traditionNote = "${profile.traditionalCalendarSystem} solar transition",
                        isGoldenSiddhaDay = sunRashi == 9 || sunRashi == 0
                    )
                )
            }

            // 2. Ekadashi (Shukla = 10, Krishna = 25)
            if (tithiChanged && (tithiIdx == 10 || tithiIdx == 25)) {
                val isShukla = tithiIdx == 10
                val enName = "${if (isShukla) "Shukla" else "Krishna"} Ekadashi ($masa)"
                val locName = "$masa ${p.pakshaName} ${AuspiciousDateCategory.EKADASHI.localizedLabel(languageCode)}"
                records.add(
                    AuspiciousDateRecord(
                        id = "ekadashi_${year}_${m}_${d}",
                        year = year,
                        month = m,
                        day = d,
                        category = AuspiciousDateCategory.EKADASHI,
                        defaultName = enName,
                        localizedName = locName,
                        tithiSummary = "${p.pakshaName} · ${p.tithiName}",
                        nakshatraSummary = p.nakshatraName,
                        auspiciousFor = "Vishnu Puja, Ekadashi fasting (Vrat), Tulsi worship & charity",
                        traditionNote = "Bi-monthly sacred Ekadashi observance"
                    )
                )
            }

            // 3. Purnima (Full Moon = 14)
            if (tithiChanged && tithiIdx == 14) {
                val enName = "$masa Purnima"
                val locName = "$masa ${AuspiciousDateCategory.PURNIMA.localizedLabel(languageCode)}"
                records.add(
                    AuspiciousDateRecord(
                        id = "purnima_${year}_${m}_${d}",
                        year = year,
                        month = m,
                        day = d,
                        category = AuspiciousDateCategory.PURNIMA,
                        defaultName = enName,
                        localizedName = locName,
                        tithiSummary = "${p.pakshaName} · ${p.tithiName}",
                        nakshatraSummary = p.nakshatraName,
                        auspiciousFor = "Satyanarayan Katha, sacred river bath, meditation & Lakshmi Puja",
                        traditionNote = "Full Moon sacred observance"
                    )
                )
            }

            // 4. Amavasya (New Moon = 29)
            if (tithiChanged && tithiIdx == 29) {
                val enName = "$masa Amavasya"
                val locName = "$masa ${AuspiciousDateCategory.AMAVASYA.localizedLabel(languageCode)}"
                records.add(
                    AuspiciousDateRecord(
                        id = "amavasya_${year}_${m}_${d}",
                        year = year,
                        month = m,
                        day = d,
                        category = AuspiciousDateCategory.AMAVASYA,
                        defaultName = enName,
                        localizedName = locName,
                        tithiSummary = "${p.pakshaName} · ${p.tithiName}",
                        nakshatraSummary = p.nakshatraName,
                        auspiciousFor = "Pitru Tarpan (ancestral remembrance), charity & quiet spiritual contemplation",
                        traditionNote = "New Moon observance"
                    )
                )
            }

            // 5. Pradosh Vrat (Trayodashi: Shukla = 12, Krishna = 27)
            if (tithiChanged && (tithiIdx == 12 || tithiIdx == 27)) {
                val prefix = when (dayOfWeek) {
                    Calendar.MONDAY -> "Soma"
                    Calendar.TUESDAY -> "Bhauma"
                    Calendar.SATURDAY -> "Shani"
                    else -> if (tithiIdx == 12) "Shukla" else "Krishna"
                }
                val enName = "$prefix Pradosh Vrat"
                val locName = "${p.pakshaName} ${AuspiciousDateCategory.PRADOSH_VRAT.localizedLabel(languageCode)}"
                records.add(
                    AuspiciousDateRecord(
                        id = "pradosh_${year}_${m}_${d}",
                        year = year,
                        month = m,
                        day = d,
                        category = AuspiciousDateCategory.PRADOSH_VRAT,
                        defaultName = enName,
                        localizedName = locName,
                        tithiSummary = "${p.pakshaName} · ${p.tithiName}",
                        nakshatraSummary = p.nakshatraName,
                        auspiciousFor = "Evening twilight Shiva-Parvati worship & Mahamrityunjaya chanting",
                        traditionNote = "Trayodashi evening Pradosh Kaal observance"
                    )
                )
            }

            // 6. Sankashti Chaturthi (Krishna Chaturthi = 18)
            if (tithiChanged && tithiIdx == 18) {
                val enName = "$masa Sankashti Chaturthi"
                val locName = "$masa ${AuspiciousDateCategory.SANKASHTI_CHATURTHI.localizedLabel(languageCode)}"
                records.add(
                    AuspiciousDateRecord(
                        id = "sankashti_${year}_${m}_${d}",
                        year = year,
                        month = m,
                        day = d,
                        category = AuspiciousDateCategory.SANKASHTI_CHATURTHI,
                        defaultName = enName,
                        localizedName = locName,
                        tithiSummary = "${p.pakshaName} · ${p.tithiName}",
                        nakshatraSummary = p.nakshatraName,
                        auspiciousFor = "Lord Ganesha worship, obstacle removal prayers & moonrise Arghya",
                        traditionNote = "Monthly Krishna Chaturthi Ganesha Vrat"
                    )
                )
            }

            // 7. Guru Pushya Yoga & Ravi Pushya Yoga (Pushya Nakshatra = index 7 on Thu/Sun)
            if (p.nakshatraIndex == 7 && (dayOfWeek == Calendar.THURSDAY || dayOfWeek == Calendar.SUNDAY)) {
                val isGuru = dayOfWeek == Calendar.THURSDAY
                val enName = if (isGuru) "Guru Pushya Amrit Yoga" else "Ravi Pushya Siddha Yoga"
                val locName = localizedPushyaYogaName(isGuru, languageCode)
                records.add(
                    AuspiciousDateRecord(
                        id = "pushya_yoga_${year}_${m}_${d}",
                        year = year,
                        month = m,
                        day = d,
                        category = AuspiciousDateCategory.SHUBH_MUHURAT_YOGA,
                        defaultName = enName,
                        localizedName = locName,
                        tithiSummary = "${p.pakshaName} · ${p.tithiName}",
                        nakshatraSummary = p.nakshatraName,
                        auspiciousFor = "Buying gold, starting new ventures, Griha Pravesh, investments & education",
                        traditionNote = "Rare planetary Pushya Nakshatra Siddha alignment",
                        isGoldenSiddhaDay = true
                    )
                )
            }

            lastSunRashi = sunRashi
            lastTithiIndex = tithiIdx
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        // 8. Add India's Golden Abujha / Sade-Teen Muhurat Dates from HolidayDatabase for the year
        val yearHolidaysByKey = RegionalCulturalGuide.allHolidaysForYear(year)
            .associateBy { it.canonicalPreferenceKey() }
        goldenSiddhaKeys.forEach { (key, info) ->
            val h = yearHolidaysByKey[key] ?: return@forEach
            val (defaultTitle, auspiciousFor) = info
            val locFestival = h.localizedTitle(languageCode)
            val muhuratSuffix = AuspiciousDateCategory.SHUBH_MUHURAT_YOGA.localizedLabel(languageCode)
            val p = PanchangEngine.computeForDate(
                year = h.year,
                monthOneBased = h.month,
                day = h.day,
                language = language,
                state = profile.primaryState
            )
            records.add(
                AuspiciousDateRecord(
                    id = "siddha_muhurat_${key}_${h.year}",
                    year = h.year,
                    month = h.month,
                    day = h.day,
                    category = AuspiciousDateCategory.SHUBH_MUHURAT_YOGA,
                    defaultName = defaultTitle,
                    localizedName = "$locFestival · $muhuratSuffix",
                    tithiSummary = "${p.pakshaName} · ${p.tithiName}",
                    nakshatraSummary = p.nakshatraName,
                    auspiciousFor = auspiciousFor,
                    traditionNote = "Self-auspicious Abujha Muhurat across Indian traditions",
                    isGoldenSiddhaDay = true
                )
            )
        }

        return records.sortedWith(compareBy({ it.month }, { it.day }, { !it.isGoldenSiddhaDay }, { it.category.ordinal }))
    }

    private fun localizedSankrantiName(rashiIndex: Int, languageCode: String): String {
        val idx = rashiIndex.coerceIn(0, 11)
        return when (languageCode) {
            "ta" -> tamilSolarMonthNames[idx]
            "ml" -> malayalamSolarMonthNames[idx]
            "pa" -> punjabiSangrandNames[idx]
            "bn" -> bengaliSankrantiNames[idx]
            "or" -> odiaSankrantiNames[idx]
            "as" -> assameseSankrantiNames[idx]
            "hi", "mr", "ne", "mai", "kok", "doi", "brx", "sa" -> {
                val rashis = listOf("मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या", "तुला", "वृश्चिक", "धनु", "मकर", "कुंभ", "मीन")
                "${rashis[idx]} ${AuspiciousDateCategory.SANKRANTI.localizedLabel(languageCode)}"
            }
            "te" -> {
                val rashis = listOf("మేష", "వృషభ", "మిథున", "కర్కాటక", "సింహ", "కన్యా", "తులా", "వృశ్చిక", "ధనుర్", "మకర", "కుంభ", "మీన")
                "${rashis[idx]} సంక్రాంతి"
            }
            "kn" -> {
                val rashis = listOf("ಮೇಷ", "ವೃಷಭ", "ಮಿಥುನ", "ಕರ್ಕಾಟಕ", "ಸಿಂಹ", "ಕನ್ಯಾ", "ತುಲಾ", "ವೃಶ್ಚಿಕ", "ಧನು", "ಮಕರ", "ಕುಂಭ", "ಮೀನ")
                "${rashis[idx]} ಸಂಕ್ರಾಂತಿ"
            }
            "gu" -> {
                val rashis = listOf("મેષ", "વૃષભ", "મિથુન", "કર્ક", "સિંહ", "કન્યા", "તુલા", "વૃશ્ચિક", "ધનુ", "મકર", "કુંભ", "મીન")
                "${rashis[idx]} સંક્રાંતિ"
            }
            "ur", "ks", "sd" -> {
                val rashis = listOf("میش", "ورشبھ", "متھن", "کرک", "سنگھ", "کنیا", "تلا", "ورشچک", "دھنو", "مکر", "کمبھ", "مین")
                "${rashis[idx]} سنکرانتی"
            }
            "sat" -> {
                val rashis = listOf("ᱢᱮᱥ", "ᱵᱨᱤᱥᱚᱵᱷ", "ᱢᱤᱛᱷᱩᱱ", "ᱠᱚᱨᱠᱚᱴ", "ᱥᱤᱝᱦᱚ", "ᱠᱚᱱᱭᱟ", "ᱛᱩᱞᱟ", "ᱵᱨᱤᱥᱪᱤᱠ", "ᱫᱷᱚᱱᱩ", "ᱢᱚᱠᱚᱨ", "ᱠᱩᱢᱵᱷᱚ", "ᱢᱤᱱ")
                "${rashis[idx]} ᱥᱚᱝᱠᱨᱟᱱᱛᱤ"
            }
            "mni" -> {
                val rashis = listOf("ꯃꯦꯁ", "ꯕ꯭ꯔꯤꯁꯚ", "ꯃꯤꯊꯨꯟ", "ꯀꯔꯀ", "ꯁꯤꯡꯍ", "ꯀꯟꯌꯥ", "ꯇꯨꯂꯥ", "ꯕ꯭ꯔꯤꯁꯆꯤꯛ", "ꯙꯅꯨ", "ꯃꯀꯔ", "ꯀꯨꯝꯚ", "ꯃꯤꯟ")
                "${rashis[idx]} ꯁꯪꯀ꯭ꯔꯥꯟꯇꯤ"
            }
            else -> rashiSankrantiNamesEn[idx]
        }
    }

    private fun localizedPushyaYogaName(isGuru: Boolean, languageCode: String): String = when (languageCode) {
        "hi", "mr", "ne", "mai", "kok", "doi", "brx", "sa" -> if (isGuru) "गुरु पुष्य अमृत योग" else "रवि पुष्य सिद्ध योग"
        "bn" -> if (isGuru) "গুরু পুষ্যা অমৃত যোগ" else "রবি পুষ্যা সিদ্ধ যোগ"
        "te" -> if (isGuru) "గురు పుష్య అమృత యోగం" else "రవి పుష్య సిద్ధ యోగం"
        "ta" -> if (isGuru) "குரு புஷ்ய அமிர்த யோகம்" else "ரவி புஷ்ய சித்த யோகம்"
        "gu" -> if (isGuru) "ગુરુ પુષ્ય અમૃત યોગ" else "રવિ પુષ્ય સિદ્ધ યોગ"
        "kn" -> if (isGuru) "ಗುರು ಪುಷ್ಯ ಅಮೃತ ಯೋಗ" else "ರವಿ ಪುಷ್ಯ ಸಿದ್ಧ ಯೋಗ"
        "or" -> if (isGuru) "ଗୁରୁ ପୁଷ୍ୟା ଅମୃତ ଯୋଗ" else "ରବି ପୁଷ୍ୟା ସିଦ୍ଧ ଯୋଗ"
        "ml" -> if (isGuru) "ഗുരു പുഷ്യ അമൃത യോഗം" else "രവി പുഷ്യ സിദ്ധ യോഗം"
        "pa" -> if (isGuru) "ਗੁਰੂ ਪੁਸ਼ਯ ਅੰਮ੍ਰਿਤ ਯੋਗ" else "ਰਵੀ ਪੁਸ਼ਯ ਸਿੱਧ ਯੋਗ"
        "as" -> if (isGuru) "গুৰু পুষ্যা অমৃত যোগ" else "ৰবি পুষ্যা সিদ্ধ যোগ"
        "ur", "ks", "sd" -> if (isGuru) "گرو پشیہ امرت یوگ" else "روی پشیہ سدھ یوگ"
        "sat" -> if (isGuru) "ᱜᱩᱨᱩ ᱯᱩᱥᱭᱚ ᱚᱢᱨᱤᱛ ᱡᱳᱜᱽ" else "ᱨᱚᱵᱤ ᱯᱩᱥᱭᱚ ᱥᱤᱫᱷᱚ ᱡᱳᱜᱽ"
        "mni" -> if (isGuru) "ꯒꯨꯔꯨ ꯄꯨꯁ꯭ꯌ ꯑꯃ꯭ꯔꯤꯠ ꯌꯣꯒ" else "ꯔꯕꯤ ꯄꯨꯁ꯭ꯌ ꯁꯤꯙ ꯌꯣꯒ"
        else -> if (isGuru) "Guru Pushya Amrit Yoga" else "Ravi Pushya Siddha Yoga"
    }

    private fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
}

/**
 * Maps every Indian language setting to its primary states, regional public holidays,
 * regional cultural festivals, and localized auspicious dates.
 */
object LanguageHolidayMapper {

    private val profiles: Map<String, LanguageCalendarProfile> = listOf(
        LanguageCalendarProfile(
            languageCode = "en",
            primaryState = IndianState.ALL_INDIA,
            associatedStates = setOf(IndianState.ALL_INDIA, IndianState.DELHI, IndianState.MAHARASHTRA, IndianState.TAMIL_NADU, IndianState.WEST_BENGAL, IndianState.KERALA, IndianState.ASSAM),
            traditionalCalendarSystem = "Pan-India National & Regional Panchang",
            nativeEraLabel = "Vikram Samvat & Saka Era",
            emphasizedReligions = HolidayReligion.entries.toSet()
        ),
        LanguageCalendarProfile(
            languageCode = "hi",
            primaryState = IndianState.UTTAR_PRADESH,
            associatedStates = setOf(IndianState.UTTAR_PRADESH, IndianState.DELHI, IndianState.BIHAR, IndianState.MADHYA_PRADESH, IndianState.RAJASTHAN, IndianState.HARYANA, IndianState.UTTARAKHAND, IndianState.HIMACHAL_PRADESH, IndianState.JHARKHAND, IndianState.CHHATTISGARH),
            traditionalCalendarSystem = "Purnimanta Vikram Samvat Panchang",
            nativeEraLabel = "विक्रम संवत",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.ISLAMIC, HolidayReligion.SIKH, HolidayReligion.JAIN, HolidayReligion.BUDDHIST, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "bn",
            primaryState = IndianState.WEST_BENGAL,
            associatedStates = setOf(IndianState.WEST_BENGAL, IndianState.TRIPURA),
            traditionalCalendarSystem = "Bengali Bangabda Panjika",
            nativeEraLabel = "বঙ্গাব্দ (Bangabda)",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.ISLAMIC, HolidayReligion.CHRISTIAN, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "te",
            primaryState = IndianState.TELANGANA,
            associatedStates = setOf(IndianState.TELANGANA, IndianState.ANDHRA_PRADESH),
            traditionalCalendarSystem = "Telugu Amanta Ugadi Panchangam",
            nativeEraLabel = "శాలివాహన శక (Shaka)",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.ISLAMIC, HolidayReligion.CHRISTIAN, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "mr",
            primaryState = IndianState.MAHARASHTRA,
            associatedStates = setOf(IndianState.MAHARASHTRA, IndianState.GOA),
            traditionalCalendarSystem = "Marathi Shalivahana Shaka Panchang",
            nativeEraLabel = "शालिवाहन शक",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.BUDDHIST, HolidayReligion.JAIN, HolidayReligion.PARSI_ZOROASTRIAN, HolidayReligion.ISLAMIC, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "ta",
            primaryState = IndianState.TAMIL_NADU,
            associatedStates = setOf(IndianState.TAMIL_NADU, IndianState.PUDUCHERRY),
            traditionalCalendarSystem = "Tamil Solar Vakya & Thiruvalluvar Panchangam",
            nativeEraLabel = "திருவள்ளுவர் ஆண்டு",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.ISLAMIC, HolidayReligion.CHRISTIAN, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "ur",
            primaryState = IndianState.JAMMU_KASHMIR,
            associatedStates = setOf(IndianState.JAMMU_KASHMIR, IndianState.UTTAR_PRADESH, IndianState.TELANGANA, IndianState.BIHAR, IndianState.DELHI),
            traditionalCalendarSystem = "Hijri Lunar & Indian Regional Calendar",
            nativeEraLabel = "ہجری اور بھارتی کیلنڈر",
            emphasizedReligions = setOf(HolidayReligion.ISLAMIC, HolidayReligion.HINDU, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "gu",
            primaryState = IndianState.GUJARAT,
            associatedStates = setOf(IndianState.GUJARAT, IndianState.DADRA_NAGAR_DAMAN_DIU),
            traditionalCalendarSystem = "Gujarati Kartikadi Vikram Samvat",
            nativeEraLabel = "વિક્રમ સંવત",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.JAIN, HolidayReligion.PARSI_ZOROASTRIAN, HolidayReligion.ISLAMIC, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "kn",
            primaryState = IndianState.KARNATAKA,
            associatedStates = setOf(IndianState.KARNATAKA),
            traditionalCalendarSystem = "Kannada Chandramana Ugadi Panchanga",
            nativeEraLabel = "ಶಾಲಿವಾಹನ ಶಕ",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.ISLAMIC, HolidayReligion.JAIN, HolidayReligion.CHRISTIAN, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "or",
            primaryState = IndianState.ODISHA,
            associatedStates = setOf(IndianState.ODISHA),
            traditionalCalendarSystem = "Odia Kohinoor & Biraja Panjika",
            nativeEraLabel = "ଓଡ଼ିଆ ଅଙ୍କ / ଶକାବ୍ଦ",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.ISLAMIC, HolidayReligion.CHRISTIAN, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "ml",
            primaryState = IndianState.KERALA,
            associatedStates = setOf(IndianState.KERALA, IndianState.LAKSHADWEEP),
            traditionalCalendarSystem = "Malayalam Kollavarsham (Kollam Era)",
            nativeEraLabel = "കൊല്ലവർഷം (Kollavarsham)",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.CHRISTIAN, HolidayReligion.ISLAMIC, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "pa",
            primaryState = IndianState.PUNJAB,
            associatedStates = setOf(IndianState.PUNJAB, IndianState.CHANDIGARH, IndianState.HARYANA),
            traditionalCalendarSystem = "Punjabi Nanakshahi & Bikrami Jantri",
            nativeEraLabel = "ਨਾਨਕਸ਼ਾਹੀ ਸੰਮਤ",
            emphasizedReligions = setOf(HolidayReligion.SIKH, HolidayReligion.HINDU, HolidayReligion.ISLAMIC, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "as",
            primaryState = IndianState.ASSAM,
            associatedStates = setOf(IndianState.ASSAM, IndianState.ARUNACHAL_PRADESH),
            traditionalCalendarSystem = "Assamese Bhaskarabda Panjika",
            nativeEraLabel = "ভাস্কৰাব্দ (Bhaskarabda)",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.ISLAMIC, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "ks",
            primaryState = IndianState.JAMMU_KASHMIR,
            associatedStates = setOf(IndianState.JAMMU_KASHMIR, IndianState.LADAKH),
            traditionalCalendarSystem = "Kashmiri Saptarshi & Hijri Calendar",
            nativeEraLabel = "سپترشی تہٕ ہجری",
            emphasizedReligions = setOf(HolidayReligion.ISLAMIC, HolidayReligion.HINDU, HolidayReligion.BUDDHIST, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "mai",
            primaryState = IndianState.BIHAR,
            associatedStates = setOf(IndianState.BIHAR, IndianState.JHARKHAND),
            traditionalCalendarSystem = "Maithili Tirhuta Mithila Panchang",
            nativeEraLabel = "लक्ष्मण संवत",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.ISLAMIC, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "sat",
            primaryState = IndianState.JHARKHAND,
            associatedStates = setOf(IndianState.JHARKHAND, IndianState.ODISHA, IndianState.WEST_BENGAL),
            traditionalCalendarSystem = "Santali Regional & Harvest Calendar",
            nativeEraLabel = "ᱥᱟᱱᱛᱟᱲᱤ ᱥᱮᱨᱢᱟ",
            emphasizedReligions = setOf(HolidayReligion.CIVIC_CULTURAL, HolidayReligion.HINDU)
        ),
        LanguageCalendarProfile(
            languageCode = "ne",
            primaryState = IndianState.SIKKIM,
            associatedStates = setOf(IndianState.SIKKIM, IndianState.WEST_BENGAL),
            traditionalCalendarSystem = "Sikkim & Himalayan Bikram Sambat Patro",
            nativeEraLabel = "विक्रम संवत्",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.BUDDHIST, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "kok",
            primaryState = IndianState.GOA,
            associatedStates = setOf(IndianState.GOA, IndianState.KARNATAKA, IndianState.MAHARASHTRA),
            traditionalCalendarSystem = "Goa & Konkan Shaka Panchang",
            nativeEraLabel = "शालिवाहन शक",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.CHRISTIAN, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "sd",
            primaryState = IndianState.GUJARAT,
            associatedStates = setOf(IndianState.GUJARAT, IndianState.RAJASTHAN, IndianState.MAHARASHTRA),
            traditionalCalendarSystem = "Sindhi Cheti Chand & Vikram Calendar",
            nativeEraLabel = "سنڌي ڪئلينڊر",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.ISLAMIC, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "doi",
            primaryState = IndianState.JAMMU_KASHMIR,
            associatedStates = setOf(IndianState.JAMMU_KASHMIR, IndianState.HIMACHAL_PRADESH, IndianState.PUNJAB),
            traditionalCalendarSystem = "Dogra Bikrami Panchang",
            nativeEraLabel = "विक्रम संवत",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.SIKH, HolidayReligion.CIVIC_CULTURAL)
        ),
        LanguageCalendarProfile(
            languageCode = "mni",
            primaryState = IndianState.MANIPUR,
            associatedStates = setOf(IndianState.MANIPUR),
            traditionalCalendarSystem = "Manipuri Maliyapham Palcha Kumshing",
            nativeEraLabel = "ꯃꯩꯇꯩ ꯀꯨꯝꯁꯤꯡ",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.CIVIC_CULTURAL, HolidayReligion.CHRISTIAN)
        ),
        LanguageCalendarProfile(
            languageCode = "brx",
            primaryState = IndianState.ASSAM,
            associatedStates = setOf(IndianState.ASSAM),
            traditionalCalendarSystem = "Bodo Bwisagu & Assam Regional Calendar",
            nativeEraLabel = "बड़ो बोसोर",
            emphasizedReligions = setOf(HolidayReligion.CIVIC_CULTURAL, HolidayReligion.HINDU)
        ),
        LanguageCalendarProfile(
            languageCode = "sa",
            primaryState = IndianState.ALL_INDIA,
            associatedStates = setOf(IndianState.ALL_INDIA, IndianState.UTTARAKHAND, IndianState.UTTAR_PRADESH, IndianState.KARNATAKA),
            traditionalCalendarSystem = "Classical Vedic Sidereal Panchangam",
            nativeEraLabel = "विक्रम संवत्सरः",
            emphasizedReligions = setOf(HolidayReligion.HINDU, HolidayReligion.CIVIC_CULTURAL)
        )
    ).associateBy { it.languageCode }

    fun profileFor(languageCode: String): LanguageCalendarProfile {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return profiles[code] ?: profiles.getValue("en")
    }

    /**
     * Produces the full language-mapped calendar bundle containing National Gazetted Holidays,
     * Regional State Public Holidays, Regional Cultural Festivals, and Traditional Auspicious Dates
     * for [year] and [languageCode].
     */
    fun mappedCalendarSummaryFor(languageCode: String, year: Int): LanguageMappedCalendarBundle {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        val language = IndianLanguageRegistry.byCode(code)
        val profile = profileFor(code)
        val allYearHolidays = RegionalCulturalGuide.allHolidaysForYear(year)

        val nationalPublic = allYearHolidays
            .filter { it.isPanIndia() && it.gazetted }
            .sortedWith(compareBy({ it.month }, { it.day }, { it.defaultName }))

        val regionalPublic = allYearHolidays
            .filter { h ->
                !h.isPanIndia() &&
                    h.gazetted &&
                    (profile.primaryState == IndianState.ALL_INDIA ||
                        h.states.any { it in profile.associatedStates })
            }
            .sortedWith(compareBy({ it.month }, { it.day }, { it.defaultName }))

        val regionalFestivals = allYearHolidays
            .filter { h ->
                !h.isPanIndia() &&
                    (profile.primaryState == IndianState.ALL_INDIA ||
                        h.states.any { it in profile.associatedStates })
            }
            .sortedWith(compareBy({ it.month }, { it.day }, { it.defaultName }))

        val auspiciousDates = AuspiciousDatesDatabase.auspiciousDatesForYear(year, code)

        return LanguageMappedCalendarBundle(
            language = language,
            year = year,
            profile = profile,
            nationalPublicHolidays = nationalPublic,
            regionalPublicHolidays = regionalPublic,
            regionalFestivals = regionalFestivals,
            auspiciousDates = auspiciousDates
        )
    }
}
