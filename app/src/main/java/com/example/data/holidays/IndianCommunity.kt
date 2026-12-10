package com.example.data.holidays

import com.example.localization.I18nLocaleManager

/**
 * Distinct Indian cultural, religious, and civic communities supported by Bharat Calendar
 * for tailored fetching and display of national, regional, religious, and auspicious dates.
 */
enum class IndianCommunity(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val sacredCalendarName: String,
    val description: String,
    val religions: Set<HolidayReligion>
) {
    ALL_COMMUNITIES(
        id = "all_communities",
        displayName = "All Indian Communities",
        shortLabel = "All",
        sacredCalendarName = "Multi-Tradition Bharat Almanac",
        description = "Unified national, state-regional, multi-faith festivals & shared auspicious dates across India.",
        religions = HolidayReligion.entries.toSet()
    ),
    HINDU(
        id = "hindu",
        displayName = "Hindu Communities",
        shortLabel = "Hindu",
        sacredCalendarName = "Vikram / Shaka Samvat & Vedic Panchang",
        description = "Regional Sanatana festivals, Vrat Ekadashis, Sankrantis, Purnimas & Shubh Muhurat dates.",
        religions = setOf(HolidayReligion.HINDU)
    ),
    ISLAMIC(
        id = "islamic",
        displayName = "Muslim / Islamic",
        shortLabel = "Islamic",
        sacredCalendarName = "Hijri Lunar Calendar",
        description = "Eid-ul-Fitr, Eid-ul-Adha, Ramadan nights, Laylat al-Qadr, Muharram & blessed Hijri dates.",
        religions = setOf(HolidayReligion.ISLAMIC)
    ),
    SIKH(
        id = "sikh",
        displayName = "Sikh Community",
        shortLabel = "Sikh",
        sacredCalendarName = "Nanakshahi & Bikrami Samvat",
        description = "Gurpurabs, Vaisakhi Khalsa Sajna, Bandi Chhor Divas, Sangrand & Puranmashi observances.",
        religions = setOf(HolidayReligion.SIKH)
    ),
    CHRISTIAN(
        id = "christian",
        displayName = "Christian Communities",
        shortLabel = "Christian",
        sacredCalendarName = "Liturgical & St. Thomas Tradition",
        description = "Christmas, Good Friday, Easter, Dukrana (St. Thomas Day), St. Francis Xavier Feast & Lent.",
        religions = setOf(HolidayReligion.CHRISTIAN)
    ),
    BUDDHIST(
        id = "buddhist",
        displayName = "Buddhist Communities",
        shortLabel = "Buddhist",
        sacredCalendarName = "Buddha Sasana & Himalayan Lunar",
        description = "Buddha Purnima (Vesak), Losar, Saga Dawa, Hemis Tsechu & monthly Uposatha full/new moon days.",
        religions = setOf(HolidayReligion.BUDDHIST)
    ),
    JAIN(
        id = "jain",
        displayName = "Jain Communities",
        shortLabel = "Jain",
        sacredCalendarName = "Vira Nirvana Samvat",
        description = "Mahavir Jayanti, Paryushan, Samvatsari, Ashtahnika Parva, Akshaya Tritiya & Rohini Vrat.",
        religions = setOf(HolidayReligion.JAIN)
    ),
    PARSI_ZOROASTRIAN(
        id = "parsi",
        displayName = "Parsi / Zoroastrian",
        shortLabel = "Parsi",
        sacredCalendarName = "Shenshai & Kadmi Yazdegerdi",
        description = "Pateti, Jamshedi Navroz, Khordad Sal, Zarthost No Diso & auspicious Behram/Adar Roj days.",
        religions = setOf(HolidayReligion.PARSI_ZOROASTRIAN)
    ),
    INDIGENOUS_TRIBAL(
        id = "indigenous_tribal",
        displayName = "Tribal & Folk Heritage",
        shortLabel = "Tribal & Folk",
        sacredCalendarName = "Seasonal Agrarian & Nature Cycles",
        description = "Sarhul, Karma, Hornbill, Wangala, Chapchar Kut, Nuakhai, Nongkrem & regional heritage dates.",
        religions = setOf(HolidayReligion.CIVIC_CULTURAL, HolidayReligion.HINDU)
    );

    fun localizedName(languageCode: String): String {
        val code = I18nLocaleManager.normalizeLanguageCode(languageCode)
        return when (this) {
            ALL_COMMUNITIES -> when (code) {
                "hi", "mr", "ne", "sa", "mai", "kok", "doi" -> "सभी भारतीय समुदाय"
                "bn", "as" -> "সকল ভারতীয় সম্প্রদায়"
                "te" -> "అన్ని భారతీయ సమాజాలు"
                "ta" -> "அனைத்து இந்திய சமூகங்கள்"
                "gu" -> "તમામ ભારતીય સમુદાયો"
                "kn" -> "ಎಲ್ಲಾ ಭಾರತೀಯ ಸಮುದಾಯಗಳು"
                "ml" -> "എല്ലാ ഇന്ത്യൻ സമൂഹങ്ങളും"
                "or" -> "ସମସ୍ତ ଭାରତୀୟ ସମ୍ପ୍ରଦାୟ"
                "pa" -> "ਸਾਰੇ ਭਾਰਤੀ ਭਾਈਚਾਰੇ"
                "ur", "ks", "sd" -> "تمام ہندوستانی برادریاں"
                else -> displayName
            }
            HINDU -> HolidayLocalizationCatalog.localizedReligionLabel(HolidayReligion.HINDU, code)
            ISLAMIC -> HolidayLocalizationCatalog.localizedReligionLabel(HolidayReligion.ISLAMIC, code)
            SIKH -> HolidayLocalizationCatalog.localizedReligionLabel(HolidayReligion.SIKH, code)
            CHRISTIAN -> HolidayLocalizationCatalog.localizedReligionLabel(HolidayReligion.CHRISTIAN, code)
            BUDDHIST -> HolidayLocalizationCatalog.localizedReligionLabel(HolidayReligion.BUDDHIST, code)
            JAIN -> HolidayLocalizationCatalog.localizedReligionLabel(HolidayReligion.JAIN, code)
            PARSI_ZOROASTRIAN -> HolidayLocalizationCatalog.localizedReligionLabel(HolidayReligion.PARSI_ZOROASTRIAN, code)
            INDIGENOUS_TRIBAL -> when (code) {
                "hi", "mr", "ne", "sa", "mai", "kok", "doi" -> "जनजातीय एवं लोक विरासत"
                "bn", "as" -> "আদিবাসী ও লোক ঐতিহ্য"
                "te" -> "గిరిజన & జానపద వారసత్వం"
                "ta" -> "பழங்குடி மற்றும் நாட்டுப்புற மரபு"
                "gu" -> "આદિવાસી અને લોક વારસો"
                "kn" -> "ಬುಡಕಟ್ಟು ಮತ್ತು ಜಾನಪದ ಪರಂಪರೆ"
                "ml" -> "ഗോത്ര-നാടോടി പൈതൃകം"
                "or" -> "ଆଦିବାସୀ ଓ ଲୋକ ପରମ୍ପରା"
                "pa" -> "ਕਬਾਇਲੀ ਅਤੇ ਲੋਕ ਵਿਰਾਸਤ"
                "ur", "ks", "sd" -> "قبائلی اور لوک ورثہ"
                else -> displayName
            }
        }
    }

    fun matchesHoliday(holiday: HolidayRecord, activeState: IndianState): Boolean {
        if (!holiday.isApplicableTo(activeState)) return false
        // National & civic state-regional holidays remain visible across every community view
        // so citizens see civic holidays alongside their community festivals.
        if (holiday.significance == CulturalSignificance.NATIONAL ||
            holiday.religion == HolidayReligion.CIVIC_CULTURAL
        ) {
            return true
        }
        return when (this) {
            ALL_COMMUNITIES -> true
            INDIGENOUS_TRIBAL -> {
                val combined = "${holiday.defaultName} ${holiday.tradition} ${holiday.description}".lowercase()
                holiday.religion in religions && (
                    "sarhul" in combined || "karma" in combined || "hornbill" in combined ||
                        "wangala" in combined || "chapchar" in combined || "nongkrem" in combined ||
                        "nuakhai" in combined || "tribal" in combined || "folk" in combined ||
                        "bihu" in combined || "raja" in combined || "yaoshang" in combined ||
                        "mopin" in combined || "losoong" in combined
                    )
            }
            else -> holiday.religion in religions
        }
    }

    companion object {
        fun fromId(id: String?): IndianCommunity {
            if (id.isNullOrBlank()) return ALL_COMMUNITIES
            return entries.firstOrNull {
                it.id.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true)
            } ?: ALL_COMMUNITIES
        }
    }
}

/**
 * Facet classifying entries within the unified Community Calendar view.
 */
enum class CommunityCalendarFacet(val label: String) {
    ALL("All"),
    NATIONAL("National"),
    REGIONAL("Regional"),
    FESTIVALS("Festivals"),
    AUSPICIOUS("Auspicious")
}
