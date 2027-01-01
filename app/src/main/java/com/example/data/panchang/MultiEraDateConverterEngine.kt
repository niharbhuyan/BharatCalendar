package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.TraditionalCalendarMath
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import java.util.Calendar
import kotlin.math.floor

enum class EraCalendarKind(
    val id: String,
    val englishTitle: String,
    val shortBadge: String,
    val yearSuffix: String,
    val description: String
) {
    GREGORIAN(
        id = "gregorian",
        englishTitle = "Gregorian (CE)",
        shortBadge = "CE",
        yearSuffix = "CE",
        description = "International civil calendar (Jan–Dec)"
    ),
    VIKRAM_SAMVAT(
        id = "vikram_samvat",
        englishTitle = "Vikram Samvat (Chaitradi)",
        shortBadge = "VS",
        yearSuffix = "VS",
        description = "North & Central India lunar-solar era starting Chaitra"
    ),
    GUJARATI_VIKRAM_SAMVAT(
        id = "gujarati_vs",
        englishTitle = "Gujarati Vikram Samvat (Kartikadi)",
        shortBadge = "GVS",
        yearSuffix = "VS",
        description = "Western India era starting Kartik Shukla Pratipada (Bestu Varas)"
    ),
    SHAKA_SAMVAT(
        id = "shaka_samvat",
        englishTitle = "Indian National Saka Era",
        shortBadge = "Saka",
        yearSuffix = "Saka",
        description = "Official Indian National Calendar starting Chaitra 1 (Mar 21/22)"
    ),
    BANGABDA(
        id = "bangabda",
        englishTitle = "Bengali Bangabda",
        shortBadge = "BS",
        yearSuffix = "BS",
        description = "Bengal solar calendar starting Pohela Boishakh (Apr 14/15)"
    ),
    KOLLAVARSHAM(
        id = "kollavarsham",
        englishTitle = "Malayalam Kollavarsham",
        shortBadge = "ME",
        yearSuffix = "ME",
        description = "Kerala solar era starting Chingam 1 (Mid-August)"
    ),
    ODIA_ANKA(
        id = "odia_sakabda",
        englishTitle = "Odia Sakabda / Anka",
        shortBadge = "Odia",
        yearSuffix = "Saka",
        description = "Odisha solar-lunar Panjika (Baisakha / Pana Sankranti)"
    ),
    NANAKSHAHI(
        id = "nanakshahi",
        englishTitle = "Sikh Nanakshahi",
        shortBadge = "NS",
        yearSuffix = "NS",
        description = "Punjab Nanakshahi calendar starting Chet 1 (Mar 14)"
    ),
    TAMIL_SOLAR(
        id = "tamil_solar",
        englishTitle = "Tamil Tiruvalluvar / Solar",
        shortBadge = "TV",
        yearSuffix = "TV",
        description = "Tamil Puthandu solar cycle starting Chithirai 1 (Apr 14)"
    ),
    HIJRI_QAMARI(
        id = "hijri_qamari",
        englishTitle = "Hijri Qamari (Tabular)",
        shortBadge = "AH",
        yearSuffix = "AH",
        description = "Islamic lunar calendar (Muharram–Dhul Hijjah)"
    );

    fun monthNames(): List<String> = when (this) {
        GREGORIAN -> listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        VIKRAM_SAMVAT -> listOf(
            "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada",
            "Ashwin", "Kartik", "Margashirsha", "Pausha", "Magha", "Phalguna"
        )
        GUJARATI_VIKRAM_SAMVAT -> listOf(
            "Kartak", "Magshar", "Posh", "Maha", "Fagan", "Chaitra",
            "Vaishakh", "Jeth", "Ashadh", "Shravan", "Bhadarvo", "Aso"
        )
        SHAKA_SAMVAT -> listOf(
            "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadra",
            "Ashwin", "Kartik", "Agrahayana", "Pausha", "Magha", "Phalguna"
        )
        BANGABDA -> listOf(
            "Boishakh (বৈশাখ)", "Joishtho (জ্যৈষ্ঠ)", "Asharh (আষাঢ়)", "Srabon (শ্রাবণ)",
            "Bhadro (ভাদ্র)", "Ashwin (আশ্বিন)", "Kartik (কার্তিক)", "Ogrohayon (অগ্রহায়ণ)",
            "Poush (পৌষ)", "Magh (মাঘ)", "Falgun (ফাল্গুন)", "Chaitro (চৈত্র)"
        )
        KOLLAVARSHAM -> listOf(
            "Chingam (ചിങ്ങം)", "Kanni (കന്നി)", "Thulam (തുലാം)", "Vrischikam (വൃശ്ചികം)",
            "Dhanu (ധനു)", "Makaram (മകരം)", "Kumbham (കുംഭം)", "Meenam (മീനം)",
            "Medam (മേടം)", "Edavam (ഇടവം)", "Mithunam (മിഥുനം)", "Karkidakam (കർക്കടകം)"
        )
        ODIA_ANKA -> listOf(
            "Baisakha (ବୈଶାଖ)", "Jyestha (ଜ୍ୟେଷ୍ଠ)", "Ashadha (ଆଷାଢ଼)", "Srabana (ଶ୍ରାବଣ)",
            "Bhadraba (ଭାଦ୍ରବ)", "Aswina (ଆଶ୍ୱିନ)", "Kartika (କାର୍ତ୍ତିକ)", "Margasira (ମାର୍ଗଶିର)",
            "Pausa (ପୌଷ)", "Magha (ମାଘ)", "Phalguna (ଫାଲ୍‌ଗୁନ)", "Chaitra (ଚୈତ୍ର)"
        )
        NANAKSHAHI -> listOf(
            "Chet (ਚੇਤ)", "Vaisakh (ਵੈਸਾਖ)", "Jeth (ਜੇਠ)", "Harh (ਹਾੜ)",
            "Sawan (ਸਾਉਣ)", "Bhadon (ਭਾਦੋਂ)", "Assu (ਅੱਸੂ)", "Katak (ਕੱਤਕ)",
            "Maghar (ਮੱਘਰ)", "Poh (ਪੋਹ)", "Magh (ਮਾਘ)", "Phaggan (ਫੱਗਣ)"
        )
        TAMIL_SOLAR -> listOf(
            "Chithirai (சித்திரை)", "Vaikasi (வைகாசி)", "Aani (ஆனி)", "Aadi (ஆடி)",
            "Avani (ஆவணி)", "Purattasi (புரட்டாசி)", "Aippasi (ஐப்பசி)", "Karthigai (கார்த்திகை)",
            "Margazhi (மார்கழி)", "Thai (தை)", "Maasi (மாசி)", "Panguni (பங்குனி)"
        )
        HIJRI_QAMARI -> listOf(
            "Muharram (محرم)", "Safar (صفر)", "Rabi al-Awwal", "Rabi al-Thani",
            "Jumada al-Awwal", "Jumada al-Thani", "Rajab (رجب)", "Sha'ban (شعبان)",
            "Ramadan (رمضان)", "Shawwal (شوال)", "Dhul-Qa'dah", "Dhul-Hijjah (ذو الحجة)"
        )
    }
}

data class ConvertedEraDate(
    val era: EraCalendarKind,
    val year: Int,
    val monthOneBased: Int,
    val day: Int,
    val monthName: String,
    val formattedDate: String,
    val eraDetails: String
)

data class MultiEraConversionSnapshot(
    val gregorianYear: Int,
    val gregorianMonth: Int,
    val gregorianDay: Int,
    val gregorianIso: String,
    val weekdayName: String,
    val julianDayNumber: Long,
    val panchang: PanchangInfo,
    val eras: List<ConvertedEraDate>
) {
    fun eraEntry(kind: EraCalendarKind): ConvertedEraDate =
        eras.firstOrNull { it.era == kind } ?: eras.first()
}

/**
 * Pure-Kotlin bidirectional converter connecting Gregorian dates with 9 Indian & cultural calendar
 * eras: Vikram Samvat (Chaitradi & Kartikadi), Indian National Saka, Bengali Bangabda,
 * Malayalam Kollavarsham, Odia Sakabda/Anka, Sikh Nanakshahi, Tamil Solar (Tiruvalluvar),
 * and Hijri Qamari.
 */
object MultiEraDateConverterEngine {

    private val gregorianMonthLengths = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
    private val weekdayNames = listOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    fun convertFromGregorian(
        year: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en"),
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null
    ): MultiEraConversionSnapshot {
        val safeYear = year.coerceIn(1900, 2100)
        val safeMonth = monthOneBased.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, daysInGregorianMonth(safeYear, safeMonth))
        val jdn = toJulianDayNumber(safeYear, safeMonth, safeDay)
        val weekdayIdx = (((jdn + 1L) % 7L + 7L) % 7L).toInt()
        val panchang = PanchangEngine.computeForDate(
            year = safeYear,
            monthOneBased = safeMonth,
            day = safeDay,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude
        )

        val lunarState = TraditionalCalendarMath.computeLunarCalendarState(safeYear, safeMonth, safeDay)
        val meshaSankranti = TraditionalCalendarMath.findSolarSankrantiDate(safeYear, 0)
        val simhaSankranti = TraditionalCalendarMath.findSolarSankrantiDate(safeYear, 4)

        val entries = listOf(
            ConvertedEraDate(
                era = EraCalendarKind.GREGORIAN,
                year = safeYear,
                monthOneBased = safeMonth,
                day = safeDay,
                monthName = EraCalendarKind.GREGORIAN.monthNames()[safeMonth - 1],
                formattedDate = "%02d %s %04d CE".format(
                    safeDay,
                    EraCalendarKind.GREGORIAN.monthNames()[safeMonth - 1],
                    safeYear
                ),
                eraDetails = "${weekdayNames[weekdayIdx]} · ISO %04d-%02d-%02d".format(safeYear, safeMonth, safeDay)
            ),
            computeVikramSamvatEntry(lunarState, panchang, language.code),
            computeGujaratiVikramEntry(lunarState, panchang, language.code),
            computeSakaEntry(safeYear, safeMonth, safeDay, lunarState),
            computeSolarOffsetEntry(
                era = EraCalendarKind.BANGABDA,
                gregYear = safeYear,
                gregMonth = safeMonth,
                gregDay = safeDay,
                jdn = jdn,
                newYearMonth = meshaSankranti.monthOneBased,
                newYearDay = meshaSankranti.day,
                yearOffset = -593,
                odiaAnkaExtra = null
            ),
            computeSolarOffsetEntry(
                era = EraCalendarKind.TAMIL_SOLAR,
                gregYear = safeYear,
                gregMonth = safeMonth,
                gregDay = safeDay,
                jdn = jdn,
                newYearMonth = meshaSankranti.monthOneBased,
                newYearDay = meshaSankranti.day,
                yearOffset = 31,
                odiaAnkaExtra = null
            ),
            computeSolarOffsetEntry(
                era = EraCalendarKind.ODIA_ANKA,
                gregYear = safeYear,
                gregMonth = safeMonth,
                gregDay = safeDay,
                jdn = jdn,
                newYearMonth = meshaSankranti.monthOneBased,
                newYearDay = meshaSankranti.day,
                yearOffset = -592,
                odiaAnkaExtra = true
            ),
            computeSolarOffsetEntry(
                era = EraCalendarKind.KOLLAVARSHAM,
                gregYear = safeYear,
                gregMonth = safeMonth,
                gregDay = safeDay,
                jdn = jdn,
                newYearMonth = simhaSankranti.monthOneBased,
                newYearDay = simhaSankranti.day,
                yearOffset = -824,
                odiaAnkaExtra = null
            ),
            computeNanakshahiEntry(safeYear, safeMonth, safeDay, jdn),
            computeHijriEntry(jdn)
        )

        return MultiEraConversionSnapshot(
            gregorianYear = safeYear,
            gregorianMonth = safeMonth,
            gregorianDay = safeDay,
            gregorianIso = "%04d-%02d-%02d".format(safeYear, safeMonth, safeDay),
            weekdayName = weekdayNames[weekdayIdx],
            julianDayNumber = jdn,
            panchang = panchang,
            eras = entries
        )
    }

    /**
     * Converts any target calendar's (era, year, monthOneBased, day) back to a Gregorian date Triple(year, month, day)
     * and generates its full MultiEraConversionSnapshot.
     */
    fun convertToGregorian(
        era: EraCalendarKind,
        eraYear: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en"),
        state: IndianState = IndianState.ALL_INDIA,
        latitude: Double? = null,
        longitude: Double? = null
    ): MultiEraConversionSnapshot {
        val safeMonth = monthOneBased.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, 31)
        val (gYear, gMonth, gDay) = when (era) {
            EraCalendarKind.GREGORIAN -> {
                val y = eraYear.coerceIn(1900, 2100)
                val d = safeDay.coerceIn(1, daysInGregorianMonth(y, safeMonth))
                Triple(y, safeMonth, d)
            }
            EraCalendarKind.SHAKA_SAMVAT -> {
                val gregStartYear = (eraYear + 78).coerceIn(1900, 2100)
                val chaitraStartDay = if (isGregorianLeapYear(gregStartYear + 1)) 21 else 22
                val chaitraDays = if (isGregorianLeapYear(gregStartYear + 1)) 31 else 30
                var offset = 0
                for (m in 1 until safeMonth) {
                    offset += when (m) {
                        1 -> chaitraDays
                        in 2..6 -> 31
                        else -> 30
                    }
                }
                offset += (safeDay - 1).coerceIn(0, 30)
                fromJulianDayNumber(toJulianDayNumber(gregStartYear, 3, chaitraStartDay) + offset)
            }
            EraCalendarKind.HIJRI_QAMARI -> {
                val jdn = hijriToJulianDayNumber(eraYear.coerceIn(1300, 1550), safeMonth, safeDay.coerceIn(1, 30))
                fromJulianDayNumber(jdn)
            }
            EraCalendarKind.NANAKSHAHI -> {
                val gStartYear = (eraYear + 1468).coerceIn(1900, 2100)
                val monthLengths = intArrayOf(31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 30, if (isGregorianLeapYear(gStartYear + 1)) 31 else 30)
                var offset = 0
                for (m in 1 until safeMonth) offset += monthLengths[m - 1]
                offset += (safeDay - 1).coerceIn(0, monthLengths[safeMonth - 1] - 1)
                fromJulianDayNumber(toJulianDayNumber(gStartYear, 3, 14) + offset)
            }
            EraCalendarKind.BANGABDA -> {
                val startGregYear = (eraYear - (-593)).coerceIn(1900, 2100)
                val mesha = TraditionalCalendarMath.findSolarSankrantiDate(startGregYear, 0)
                solarOffsetToGregorian(startGregYear, mesha.monthOneBased, mesha.day, safeMonth, safeDay)
            }
            EraCalendarKind.TAMIL_SOLAR -> {
                val startGregYear = (eraYear - 31).coerceIn(1900, 2100)
                val mesha = TraditionalCalendarMath.findSolarSankrantiDate(startGregYear, 0)
                solarOffsetToGregorian(startGregYear, mesha.monthOneBased, mesha.day, safeMonth, safeDay)
            }
            EraCalendarKind.ODIA_ANKA -> {
                val startGregYear = (eraYear - (-592)).coerceIn(1900, 2100)
                val mesha = TraditionalCalendarMath.findSolarSankrantiDate(startGregYear, 0)
                solarOffsetToGregorian(startGregYear, mesha.monthOneBased, mesha.day, safeMonth, safeDay)
            }
            EraCalendarKind.KOLLAVARSHAM -> {
                val startGregYear = (eraYear - (-824)).coerceIn(1900, 2100)
                val simha = TraditionalCalendarMath.findSolarSankrantiDate(startGregYear, 4)
                solarOffsetToGregorian(startGregYear, simha.monthOneBased, simha.day, safeMonth, safeDay)
            }
            EraCalendarKind.VIKRAM_SAMVAT -> {
                val resolved = TraditionalCalendarMath.resolveVikramDateToGregorian(
                    vikramYear = eraYear.coerceIn(1957, 2157),
                    monthOneBased = safeMonth,
                    dayOneBased = safeDay,
                    isKartikadi = false
                )
                Triple(resolved.year, resolved.monthOneBased, resolved.day)
            }
            EraCalendarKind.GUJARATI_VIKRAM_SAMVAT -> {
                val resolved = TraditionalCalendarMath.resolveVikramDateToGregorian(
                    vikramYear = eraYear.coerceIn(1957, 2157),
                    monthOneBased = safeMonth,
                    dayOneBased = safeDay,
                    isKartikadi = true
                )
                Triple(resolved.year, resolved.monthOneBased, resolved.day)
            }
        }
        return convertFromGregorian(
            year = gYear,
            monthOneBased = gMonth,
            day = gDay,
            language = language,
            state = state,
            latitude = latitude,
            longitude = longitude
        )
    }

    private fun lunarApproxToGregorian(
        approxStartGregYear: Int,
        startGregMonth: Int,
        startGregDay: Int,
        monthOneBased: Int,
        day: Int
    ): Triple<Int, Int, Int> {
        val offsetDays = ((monthOneBased - 1) * 29.530588 + (day - 1)).toLong()
        val startJdn = toJulianDayNumber(approxStartGregYear, startGregMonth, startGregDay)
        return fromJulianDayNumber(startJdn + offsetDays)
    }

    private fun computeVikramSamvatEntry(
        lunarState: TraditionalCalendarMath.LunarCalendarState,
        panchang: PanchangInfo,
        languageCode: String
    ): ConvertedEraDate {
        val vsMonth = (lunarState.purnimantaMasaIndex + 1).coerceIn(1, 12)
        val baseMonthName = EraCalendarKind.VIKRAM_SAMVAT.monthNames()[vsMonth - 1]
        val monthName = if (lunarState.isAdhikaMasa) {
            "${TraditionalCalendarMath.localizedAdhikaLabel(languageCode)} $baseMonthName"
        } else {
            baseMonthName
        }
        val vsYear = lunarState.chaitradiVikramSamvat
        val formatted = "$vsYear VS · $monthName ${panchang.pakshaName} ${panchang.tithiName}"
        return ConvertedEraDate(
            era = EraCalendarKind.VIKRAM_SAMVAT,
            year = vsYear,
            monthOneBased = vsMonth,
            day = panchang.tithiNumber.coerceIn(1, 15),
            monthName = monthName,
            formattedDate = formatted,
            eraDetails = "Purnimanta · Shalivahana Shaka ${lunarState.shalivahanaShaka} · ${panchang.nakshatraName}"
        )
    }

    private fun computeGujaratiVikramEntry(
        lunarState: TraditionalCalendarMath.LunarCalendarState,
        panchang: PanchangInfo,
        languageCode: String
    ): ConvertedEraDate {
        val gujMonthOneBased = ((lunarState.amantaMasaIndex - 7 + 12) % 12) + 1 // 1=Kartak
        val baseMonthName = EraCalendarKind.GUJARATI_VIKRAM_SAMVAT.monthNames()[gujMonthOneBased - 1]
        val monthName = if (lunarState.isAdhikaMasa) {
            "${TraditionalCalendarMath.localizedAdhikaLabel(languageCode)} $baseMonthName"
        } else {
            baseMonthName
        }
        val gujVsYear = lunarState.gujaratiVikramSamvat
        return ConvertedEraDate(
            era = EraCalendarKind.GUJARATI_VIKRAM_SAMVAT,
            year = gujVsYear,
            monthOneBased = gujMonthOneBased,
            day = panchang.tithiNumber.coerceIn(1, 15),
            monthName = monthName,
            formattedDate = "$gujVsYear VS · $monthName ${panchang.pakshaName} ${panchang.tithiName}",
            eraDetails = "Kartikadi Amanta · New Year on Kartak Sud 1"
        )
    }

    private fun computeSakaEntry(
        year: Int,
        month: Int,
        day: Int,
        lunarState: TraditionalCalendarMath.LunarCalendarState
    ): ConvertedEraDate {
        val startDay = if (isGregorianLeapYear(year)) 21 else 22
        val onOrAfterChaitra1 = (month > 3) || (month == 3 && day >= startDay)
        val sakaYear = lunarState.nationalSaka
        val chaitraYearGreg = if (onOrAfterChaitra1) year else year - 1
        val chaitraStartDay = if (isGregorianLeapYear(chaitraYearGreg + 1)) 21 else 22
        val chaitraLength = if (isGregorianLeapYear(chaitraYearGreg + 1)) 31 else 30
        val startJdn = toJulianDayNumber(chaitraYearGreg, 3, chaitraStartDay)
        val currentJdn = toJulianDayNumber(year, month, day)
        var rem = (currentJdn - startJdn).toInt().coerceAtLeast(0)
        val monthLengths = intArrayOf(chaitraLength, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 30)
        var mIdx = 0
        while (mIdx < 11 && rem >= monthLengths[mIdx]) {
            rem -= monthLengths[mIdx]
            mIdx++
        }
        val sakaMonth = mIdx + 1
        val sakaDay = rem + 1
        val monthName = EraCalendarKind.SHAKA_SAMVAT.monthNames()[mIdx]
        return ConvertedEraDate(
            era = EraCalendarKind.SHAKA_SAMVAT,
            year = sakaYear,
            monthOneBased = sakaMonth,
            day = sakaDay,
            monthName = monthName,
            formattedDate = "%02d %s %d Saka".format(sakaDay, monthName, sakaYear),
            eraDetails = "Rashtriya Shakabda · Shalivahana Lunar Shaka ${lunarState.shalivahanaShaka}"
        )
    }

    private fun computeSolarOffsetEntry(
        era: EraCalendarKind,
        gregYear: Int,
        gregMonth: Int,
        gregDay: Int,
        jdn: Long,
        newYearMonth: Int,
        newYearDay: Int,
        yearOffset: Int,
        odiaAnkaExtra: Boolean?
    ): ConvertedEraDate {
        val afterNewYear = (gregMonth > newYearMonth) || (gregMonth == newYearMonth && gregDay >= newYearDay)
        val startGregYear = if (afterNewYear) gregYear else gregYear - 1
        val eraYear = startGregYear + yearOffset
        val startJdn = toJulianDayNumber(startGregYear, newYearMonth, newYearDay)
        val dayOfYear = (jdn - startJdn).toInt().coerceAtLeast(0)

        // Traditional solar Sankranti civil month durations (longer in summer, 29-32 days)
        val lengths = if (newYearMonth == 8) {
            intArrayOf(31, 31, 30, 30, 29, 30, 30, 30, 31, 31, 31, 31)
        } else {
            intArrayOf(31, 31, 31, 31, 31, 30, 30, 30, 29, 30, 30, if (isGregorianLeapYear(startGregYear + 1)) 31 else 30)
        }
        var rem = dayOfYear
        var mIdx = 0
        while (mIdx < 11 && rem >= lengths[mIdx]) {
            rem -= lengths[mIdx]
            mIdx++
        }
        val eraMonth = mIdx + 1
        val eraDay = rem + 1
        val monthName = era.monthNames()[mIdx]
        val ankaSuffix = if (odiaAnkaExtra == true) {
            val ankaNum = computeGajapatiAnkaNumber(eraYear)
            " · Gajapati Anka $ankaNum"
        } else {
            ""
        }
        return ConvertedEraDate(
            era = era,
            year = eraYear,
            monthOneBased = eraMonth,
            day = eraDay,
            monthName = monthName,
            formattedDate = "$eraDay $monthName $eraYear ${era.shortBadge}",
            eraDetails = "${era.description}$ankaSuffix"
        )
    }

    private fun solarOffsetToGregorian(
        startGregYear: Int,
        newYearMonth: Int,
        newYearDay: Int,
        eraMonthOneBased: Int,
        eraDay: Int
    ): Triple<Int, Int, Int> {
        val safeStartYear = startGregYear.coerceIn(1900, 2100)
        val lengths = if (newYearMonth == 8) {
            intArrayOf(31, 31, 30, 30, 29, 30, 30, 30, 31, 31, 31, 31)
        } else {
            intArrayOf(31, 31, 31, 31, 31, 30, 30, 30, 29, 30, 30, if (isGregorianLeapYear(safeStartYear + 1)) 31 else 30)
        }
        var offset = 0
        for (m in 1 until eraMonthOneBased) {
            offset += lengths[m - 1]
        }
        offset += (eraDay - 1).coerceIn(0, lengths[eraMonthOneBased - 1] - 1)
        return fromJulianDayNumber(toJulianDayNumber(safeStartYear, newYearMonth, newYearDay) + offset)
    }

    private fun computeNanakshahiEntry(year: Int, month: Int, day: Int, jdn: Long): ConvertedEraDate {
        val afterChet1 = (month > 3) || (month == 3 && day >= 14)
        val startGregYear = if (afterChet1) year else year - 1
        val nanakYear = startGregYear - 1468
        val startJdn = toJulianDayNumber(startGregYear, 3, 14)
        val lengths = intArrayOf(31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 30, if (isGregorianLeapYear(startGregYear + 1)) 31 else 30)
        var rem = (jdn - startJdn).toInt().coerceAtLeast(0)
        var mIdx = 0
        while (mIdx < 11 && rem >= lengths[mIdx]) {
            rem -= lengths[mIdx]
            mIdx++
        }
        val mOne = mIdx + 1
        val dOne = rem + 1
        val monthName = EraCalendarKind.NANAKSHAHI.monthNames()[mIdx]
        return ConvertedEraDate(
            era = EraCalendarKind.NANAKSHAHI,
            year = nanakYear,
            monthOneBased = mOne,
            day = dOne,
            monthName = monthName,
            formattedDate = "$dOne $monthName $nanakYear NS",
            eraDetails = "New Year starts Chet 1 (March 14 CE · Guru Nanak Dev Ji 1469 CE)"
        )
    }

    private fun computeHijriEntry(jdn: Long): ConvertedEraDate {
        // Kuwaite / tabular civil Islamic algorithm
        var l = jdn - 1948440L + 10632L
        val n = floor((l - 1.0) / 10631.0).toLong()
        l = l - 10631L * n + 354L
        val j = ((10985L - l) / 5316L) * ((50L * l) / 17719L) +
            (l / 5670L) * ((43L * l) / 15238L)
        l = l - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        val month = ((24L * l) / 709L).toInt().coerceIn(1, 12)
        val day = (l - (709L * month) / 24L).toInt().coerceIn(1, 30)
        val year = (30L * n + j - 30L).toInt()
        val monthName = EraCalendarKind.HIJRI_QAMARI.monthNames()[month - 1]
        return ConvertedEraDate(
            era = EraCalendarKind.HIJRI_QAMARI,
            year = year,
            monthOneBased = month,
            day = day,
            monthName = monthName,
            formattedDate = "$day $monthName $year AH",
            eraDetails = "Civil tabular Qamari (±1 day subject to regional Hilal moon sighting)"
        )
    }

    private fun hijriToJulianDayNumber(year: Int, month: Int, day: Int): Long {
        val y = year.toLong()
        val m = month.toLong()
        val d = day.toLong()
        return ((11L * y + 3L) / 30L) + 354L * y + 30L * m - ((m - 1L) / 2L) + d + 1948440L - 385L
    }

    private fun computeGajapatiAnkaNumber(sakabdaYear: Int): Int {
        // Anka skips numbers ending in 0 and 6 (except 10); provide standard Puri Anka label
        var base = ((sakabdaYear - 1924) % 50) + 50
        while (base % 10 == 6 || (base > 10 && base % 10 == 0)) {
            base++
        }
        return base
    }

    private fun hinduMasaIndexFromName(masaName: String, year: Int, month: Int): Int {
        val defaults = IndianLanguage.DEFAULT_HINDU_MONTHS
        val idx = defaults.indexOfFirst { masaName.contains(it, ignoreCase = true) }
        if (idx >= 0) return idx
        return when (month) {
            4 -> 0
            5 -> 1
            6 -> 2
            7 -> 3
            8 -> 4
            9 -> 5
            10 -> 6
            11 -> 7
            12 -> 8
            1 -> 9
            2 -> 10
            else -> 11
        }
    }

    fun daysInGregorianMonth(year: Int, monthOneBased: Int): Int = when (monthOneBased) {
        2 -> if (isGregorianLeapYear(year)) 29 else 28
        else -> gregorianMonthLengths.getOrElse(monthOneBased - 1) { 30 }
    }

    fun isGregorianLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun toJulianDayNumber(year: Int, monthOneBased: Int, day: Int): Long {
        val a = (14 - monthOneBased) / 12
        val y = year + 4800 - a
        val m = monthOneBased + 12 * a - 3
        return day.toLong() + (153L * m + 2L) / 5L + 365L * y + y / 4L - y / 100L + y / 400L - 32045L
    }

    fun fromJulianDayNumber(jdn: Long): Triple<Int, Int, Int> {
        val a = jdn + 32044L
        val b = (4L * a + 3L) / 146097L
        val c = a - (146097L * b) / 4L
        val d = (4L * c + 3L) / 1461L
        val e = c - (1461L * d) / 4L
        val m = (5L * e + 2L) / 153L
        val day = (e - (153L * m + 2L) / 5L + 1L).toInt()
        val month = (m + 3L - 12L * (m / 10L)).toInt()
        val year = (100L * b + d - 4800L + m / 10L).toInt()
        return Triple(year, month, day)
    }
}
