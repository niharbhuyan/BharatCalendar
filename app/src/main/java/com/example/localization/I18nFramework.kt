package com.example.localization

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

/**
 * First-class registry of the 12 core Indic languages supported by the Bharat Calendar
 * Internationalization (i18n) Framework, backed by both Android XML string/plural resources
 * (`res/values-<lang>/strings.xml`), Android 13+ Per-App Language Preferences (`locales_config.xml`),
 * and reactive Jetpack Compose `CompositionLocal` state.
 */
enum class I18nCoreLanguage(
    val isoCode: String,
    val bcp47Tag: String,
    val scriptIso15924: String,
    val englishName: String,
    val nativeName: String,
    val isRtl: Boolean = false,
    val numeralSample: String
) {
    HINDI("hi", "hi-IN", "Deva", "Hindi", "हिन्दी", false, "०१२३"),
    BENGALI("bn", "bn-IN", "Beng", "Bengali", "বাংলা", false, "০১২৩"),
    TELUGU("te", "te-IN", "Telu", "Telugu", "తెలుగు", false, "౦౧౨౩"),
    MARATHI("mr", "mr-IN", "Deva", "Marathi", "मराठी", false, "०१२३"),
    TAMIL("ta", "ta-IN", "Taml", "Tamil", "தமிழ்", false, "௦௧௨௩"),
    URDU("ur", "ur-IN", "Arab", "Urdu", "اردو", true, "۰۱۲۳"),
    GUJARATI("gu", "gu-IN", "Gujr", "Gujarati", "ગુજરાતી", false, "૦૧૨૩"),
    KANNADA("kn", "kn-IN", "Knda", "Kannada", "ಕನ್ನಡ", false, "೦೧೨೩"),
    ODIA("or", "or-IN", "Orya", "Odia", "ଓଡ଼ିଆ", false, "୦୧୨୩"),
    MALAYALAM("ml", "ml-IN", "Mlym", "Malayalam", "മലയാളം", false, "൦൧൨൩"),
    PUNJABI("pa", "pa-IN", "Guru", "Punjabi", "ਪੰਜਾਬੀ", false, "੦੧੨੩"),
    ASSAMESE("as", "as-IN", "Beng", "Assamese", "অসমীয়া", false, "০১২৩");

    fun toJavaLocale(): Locale = Locale.Builder()
        .setLanguage(isoCode)
        .setRegion("IN")
        .build()

    fun toIndianLanguage(): IndianLanguage = IndianLanguageRegistry.byCode(isoCode)

    companion object {
        val allIsoCodes: Set<String> = entries.map { it.isoCode }.toSet()

        fun fromCode(code: String): I18nCoreLanguage? {
            val normalized = I18nLocaleManager.normalizeLanguageCode(code)
            return entries.firstOrNull { it.isoCode.equals(normalized, ignoreCase = true) }
        }
    }
}

/**
 * Immutable runtime internationalization state exposed across the Compose hierarchy via
 * [LocalI18nState].
 */
data class I18nState(
    val language: IndianLanguage,
    val coreLanguage: I18nCoreLanguage?,
    val locale: Locale,
    val layoutDirection: LayoutDirection,
    val useNativeNumerals: Boolean,
    val isFollowingSystemLocale: Boolean,
    val detectedSystemLanguageCode: String
) {
    val bcp47Tag: String
        get() = coreLanguage?.bcp47Tag ?: "${language.code}-IN"

    val isRtl: Boolean
        get() = layoutDirection == LayoutDirection.Rtl

    fun formatDigits(raw: String): String =
        I18nFormatter.formatDigits(raw, language, useNativeNumerals)

    fun formatNumber(value: Int): String =
        language.formatNumber(value, useNativeNumerals)

    fun formatShortDate(year: Int, monthOneBased: Int, day: Int): String =
        I18nFormatter.formatShortDate(year, monthOneBased, day, language, useNativeNumerals)

    fun formatFullDate(year: Int, monthOneBased: Int, day: Int, weekdayIndexZeroSun: Int): String =
        I18nFormatter.formatFullDate(year, monthOneBased, day, weekdayIndexZeroSun, language, useNativeNumerals)

    fun formatHolidayCount(count: Int): String =
        I18nFormatter.formatHolidayCount(count, language, useNativeNumerals)

    fun formatRelativeDays(daysUntil: Int): String =
        I18nFormatter.formatRelativeDays(daysUntil, language, useNativeNumerals)
}

val LocalI18nState = compositionLocalOf {
    I18nLocaleManager.buildState(
        languageCode = "en",
        useNativeNumerals = false,
        isFollowingSystemLocale = false
    )
}

/**
 * Central manager bridging Android's Per-App Language Preferences (API 33+ [LocaleManager]),
 * localized [Context] creation for Activities/Widgets/Notifications, BCP-47 locale normalization,
 * and Jetpack Compose [I18nState].
 */
object I18nLocaleManager {

    private val legacyAndThreeLetterAliases: Map<String, String> = mapOf(
        "hin" to "hi",
        "ben" to "bn",
        "tel" to "te",
        "mar" to "mr",
        "tam" to "ta",
        "urd" to "ur",
        "guj" to "gu",
        "kan" to "kn",
        "ori" to "or",
        "ory" to "or",
        "mal" to "ml",
        "pan" to "pa",
        "asm" to "as",
        "eng" to "en",
        "kas" to "ks",
        "san" to "sa",
        "nep" to "ne",
        "snd" to "sd",
        "bod" to "brx"
    )

    /**
     * Normalizes any BCP-47 language tag or 3-letter ISO-639-2/3 code (e.g. `hi-IN`, `bn_BD`,
     * `pa-Guru-IN`, `ur-PK`, `ory`, `or-IN`, `as-IN`) to its canonical app language code.
     */
    fun normalizeLanguageCode(rawTag: String?): String {
        val cleaned = rawTag?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (cleaned.isBlank()) return "en"
        val primary = cleaned.substringBefore('-').substringBefore('_')
        val mapped = legacyAndThreeLetterAliases[primary] ?: primary
        return if (IndianLanguageRegistry.allLanguages.any { it.code.equals(mapped, ignoreCase = true) }) {
            mapped
        } else {
            "en"
        }
    }

    /**
     * Resolves the best-matching supported app language code from a system [Locale].
     */
    fun resolveSystemLanguageCode(systemLocale: Locale = Locale.getDefault()): String {
        val normalized = normalizeLanguageCode(systemLocale.toLanguageTag().ifBlank { systemLocale.language })
        return if (IndianLanguageRegistry.allLanguages.any { it.code == normalized }) normalized else "en"
    }

    fun localeFor(languageCode: String): Locale {
        val normalized = normalizeLanguageCode(languageCode)
        return I18nCoreLanguage.fromCode(normalized)?.toJavaLocale()
            ?: Locale.Builder().setLanguage(normalized).setRegion("IN").build()
    }

    fun buildState(
        languageCode: String,
        useNativeNumerals: Boolean,
        isFollowingSystemLocale: Boolean,
        systemLocale: Locale = Locale.getDefault()
    ): I18nState {
        val resolvedCode = normalizeLanguageCode(languageCode)
        val indianLanguage = IndianLanguageRegistry.byCode(resolvedCode)
        val coreLanguage = I18nCoreLanguage.fromCode(resolvedCode)
        val locale = localeFor(resolvedCode)
        return I18nState(
            language = indianLanguage,
            coreLanguage = coreLanguage,
            locale = locale,
            layoutDirection = if (indianLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            useNativeNumerals = useNativeNumerals,
            isFollowingSystemLocale = isFollowingSystemLocale,
            detectedSystemLanguageCode = resolveSystemLanguageCode(systemLocale)
        )
    }

    /**
     * Returns a configuration-wrapped [Context] pinned to [languageCode] with proper RTL/LTR
     * layout direction so Android XML string/plural resources, Home Screen Widgets, and
     * WorkManager notifications always resolve the selected Indian language cleanly.
     */
    fun createLocalizedContext(base: Context, languageCode: String): Context {
        val locale = localeFor(languageCode)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocales(LocaleList(locale))
        }
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }

    /**
     * Synchronizes Android 13+ Per-App Language Preferences ([LocaleManager]) and process default
     * [Locale]. Passing `null` clears any per-app override and reverts to the system language.
     */
    fun syncAndroidAppLocale(context: Context, languageCode: String?) {
        val targetLocale = languageCode?.let { localeFor(it) }
        if (targetLocale != null) {
            Locale.setDefault(targetLocale)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                val localeManager = context.getSystemService(LocaleManager::class.java)
                val targetList = if (languageCode.isNullOrBlank()) {
                    LocaleList.getEmptyLocaleList()
                } else {
                    LocaleList.forLanguageTags(normalizeLanguageCode(languageCode))
                }
                if (localeManager != null && localeManager.applicationLocales != targetList) {
                    localeManager.applicationLocales = targetList
                }
            }
        }
    }

    /**
     * Dynamically resolves a localized Android XML string resource for any [languageCode]
     * without requiring an Activity restart.
     */
    fun resolveString(
        context: Context,
        @StringRes resId: Int,
        languageCode: String,
        vararg formatArgs: Any
    ): String {
        val localized = createLocalizedContext(context, languageCode)
        return if (formatArgs.isEmpty()) {
            localized.getString(resId)
        } else {
            localized.getString(resId, *formatArgs)
        }
    }

    /**
     * Dynamically resolves a localized Android XML plural resource for any [languageCode].
     */
    fun resolveQuantityString(
        context: Context,
        @PluralsRes resId: Int,
        quantity: Int,
        languageCode: String,
        vararg formatArgs: Any
    ): String {
        val localized = createLocalizedContext(context, languageCode)
        return if (formatArgs.isEmpty()) {
            localized.resources.getQuantityString(resId, quantity, quantity)
        } else {
            localized.resources.getQuantityString(resId, quantity, *formatArgs)
        }
    }
}

/**
 * Pure-Kotlin locale-aware formatting utilities for dates, digits, plurals, and relative day labels
 * across all 12 core Indic languages + English, fully unit-testable on the JVM.
 */
object I18nFormatter {

    fun formatDigits(
        raw: String,
        language: IndianLanguage,
        useNativeNumerals: Boolean
    ): String {
        if (!useNativeNumerals || language.digits == IndianLanguage.LATIN_DIGITS) return raw
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch in '0'..'9') {
                sb.append(language.digits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatShortDate(
        year: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage,
        useNativeNumerals: Boolean
    ): String {
        val dayStr = language.formatNumber(day, useNativeNumerals)
        val monthStr = language.months.getOrElse((monthOneBased - 1).coerceIn(0, 11)) { "" }
        val yearStr = language.formatNumber(year, useNativeNumerals)
        return "$dayStr $monthStr $yearStr"
    }

    fun formatFullDate(
        year: Int,
        monthOneBased: Int,
        day: Int,
        weekdayIndexZeroSun: Int,
        language: IndianLanguage,
        useNativeNumerals: Boolean
    ): String {
        val weekday = language.weekdaysFull.getOrElse(weekdayIndexZeroSun.coerceIn(0, 6)) { "" }
        val shortDate = formatShortDate(year, monthOneBased, day, language, useNativeNumerals)
        return if (weekday.isNotBlank()) "$weekday, $shortDate" else shortDate
    }

    fun formatHolidayCount(
        count: Int,
        language: IndianLanguage,
        useNativeNumerals: Boolean
    ): String {
        val n = language.formatNumber(count, useNativeNumerals)
        return when (language.code.lowercase(Locale.ROOT)) {
            "hi", "mai", "doi" -> "$n त्योहार"
            "brx" -> "$n फोरबो"
            "ne" -> "$n चाडपर्व"
            "sa" -> "$n पर्वाणि"
            "kok" -> "$n परब"
            "bn" -> "${n}টি উৎসব"
            "te" -> if (count == 1) "$n పండుగ" else "$n పండుగలు"
            "mr" -> "$n सण"
            "ta" -> if (count == 1) "$n விழா" else "$n விழாக்கள்"
            "ur", "ks" -> "$n تہوار"
            "sd" -> "$n ڏڻ"
            "gu" -> if (count == 1) "$n તહેવાર" else "$n તહેવારો"
            "kn" -> if (count == 1) "$n ಹಬ್ಬ" else "$n ಹಬ್ಬಗಳು"
            "or" -> "${n}ଟି ପର୍ବ"
            "ml" -> if (count == 1) "$n ഉത്സവം" else "$n ഉത്സവങ്ങൾ"
            "pa" -> "$n ਤਿਉਹਾਰ"
            "as" -> "${n}টা উৎসৱ"
            "sat" -> "$n ᱯᱚᱨᱚᱵᱽ"
            "mni" -> "$n ꯀꯨꯝꯃꯩ"
            else -> if (count == 1) "$n holiday" else "$n holidays"
        }
    }

    fun formatRelativeDays(
        daysUntil: Int,
        language: IndianLanguage,
        useNativeNumerals: Boolean
    ): String {
        val code = language.code.lowercase(Locale.ROOT)
        if (daysUntil == 0) {
            return LocalizationFramework.stringsFor(code).today
        }
        val n = language.formatNumber(kotlin.math.abs(daysUntil), useNativeNumerals)
        if (daysUntil == 1) {
            return when (code) {
                "hi", "mai", "doi" -> "कल"
                "brx" -> "गाबोन"
                "ne" -> "भोलि"
                "sa" -> "श्वः"
                "kok" -> "फाल्यां"
                "bn" -> "আগামীকাল"
                "te" -> "రేపు"
                "mr" -> "उद्या"
                "ta" -> "நாளை"
                "ur", "ks" -> "کل"
                "sd" -> "سڀاڻي"
                "gu" -> "આવતીકાલે"
                "kn" -> "ನಾಳೆ"
                "or" -> "ଆସନ୍ତାକାଲି"
                "ml" -> "നാളെ"
                "pa" -> "ਕੱਲ੍ਹ"
                "as" -> "কাইলৈ"
                "sat" -> "ᱜᱟᱯᱟ"
                "mni" -> "ꯍꯌꯦꯡ"
                else -> "Tomorrow"
            }
        }
        if (daysUntil > 1) {
            return when (code) {
                "hi", "mai", "doi" -> "$n दिन में"
                "brx" -> "$n सान उनाव"
                "ne" -> "$n दिनमा"
                "sa" -> "$n दिनेषु"
                "kok" -> "$n दिसांनी"
                "bn" -> "$n দিন পর"
                "te" -> "$n రోజుల్లో"
                "mr" -> "$n दिवसांत"
                "ta" -> "$n நாட்களில்"
                "ur", "ks" -> "$n دنوں میں"
                "sd" -> "$n ڏينهن ۾"
                "gu" -> "$n દિવસમાં"
                "kn" -> "$n ದಿನಗಳಲ್ಲಿ"
                "or" -> "$n ଦିନ ପରେ"
                "ml" -> "$n ദിവസത്തിനുള്ളിൽ"
                "pa" -> "$n ਦਿਨਾਂ ਵਿੱਚ"
                "as" -> "$n দিনৰ পিছত"
                "sat" -> "$n ᱢᱟᱦᱟ ᱛᱟᱭᱚᱢ"
                "mni" -> "$n ꯅꯨꯃꯤꯠ ꯇꯨꯡꯗ"
                else -> "In $n days"
            }
        }
        return when (code) {
            "hi", "mai", "doi" -> "$n दिन पहले"
            "brx" -> "$n सान सिगां"
            "ne" -> "$n दिन अघि"
            "sa" -> "$n दिनपूर्वम्"
            "kok" -> "$n दिसां आदीं"
            "bn" -> "$n দিন আগে"
            "te" -> "$n రోజుల క్రితం"
            "mr" -> "$n दिवसांपूर्वी"
            "ta" -> "$n நாட்களுக்கு முன்"
            "ur", "ks" -> "$n دن پہلے"
            "sd" -> "$n ڏينهن اڳ"
            "gu" -> "$n દિવસ પહેલાં"
            "kn" -> "$n ದಿನಗಳ ಹಿಂದೆ"
            "or" -> "$n ଦିନ ପୂର୍ବେ"
            "ml" -> "$n ദിവസം മുമ്പ്"
            "pa" -> "$n ਦਿਨ ਪਹਿਲਾਂ"
            "as" -> "$n দিন আগতে"
            "sat" -> "$n ᱢᱟᱦᱟ ᱞᱟᱦᱟ"
            "mni" -> "$n ꯅꯨꯃꯤꯠ ꯃꯃꯥꯡꯗ"
            else -> "$n days ago"
        }
    }
}
