package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PlayfairDisplayFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val NotoSansDevanagariFontFamily = FontFamily(
    Font(R.font.noto_sans_devanagari, FontWeight.Normal),
    Font(R.font.noto_sans_devanagari, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari, FontWeight.SemiBold),
    Font(R.font.noto_sans_devanagari, FontWeight.Bold)
)

val NotoSansTamilFontFamily = FontFamily(
    Font(R.font.noto_sans_tamil, FontWeight.Normal),
    Font(R.font.noto_sans_tamil, FontWeight.Medium),
    Font(R.font.noto_sans_tamil, FontWeight.SemiBold),
    Font(R.font.noto_sans_tamil, FontWeight.Bold)
)

val NotoSansTeluguFontFamily = FontFamily(
    Font(R.font.noto_sans_telugu, FontWeight.Normal),
    Font(R.font.noto_sans_telugu, FontWeight.Medium),
    Font(R.font.noto_sans_telugu, FontWeight.SemiBold),
    Font(R.font.noto_sans_telugu, FontWeight.Bold)
)

val NotoSansBengaliFontFamily = FontFamily(
    Font(R.font.noto_sans_bengali, FontWeight.Normal),
    Font(R.font.noto_sans_bengali, FontWeight.Medium),
    Font(R.font.noto_sans_bengali, FontWeight.SemiBold),
    Font(R.font.noto_sans_bengali, FontWeight.Bold)
)

val NotoSansGujaratiFontFamily = FontFamily(
    Font(R.font.noto_sans_gujarati, FontWeight.Normal),
    Font(R.font.noto_sans_gujarati, FontWeight.Medium),
    Font(R.font.noto_sans_gujarati, FontWeight.SemiBold),
    Font(R.font.noto_sans_gujarati, FontWeight.Bold)
)

val NotoSansKannadaFontFamily = FontFamily(
    Font(R.font.noto_sans_kannada, FontWeight.Normal),
    Font(R.font.noto_sans_kannada, FontWeight.Medium),
    Font(R.font.noto_sans_kannada, FontWeight.SemiBold),
    Font(R.font.noto_sans_kannada, FontWeight.Bold)
)

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.25).sp
    ),
    displaySmall = TextStyle(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

/**
 * Resolves the bundled static Indic script [FontFamily] for [languageCode].
 * Returns `null` when the default Latin editorial typography (Playfair Display + Plus Jakarta Sans)
 * or system fallback font should be used.
 */
fun scriptFontFamilyForLanguage(languageCode: String): FontFamily? {
    val primary = languageCode.trim().lowercase().substringBefore('-').substringBefore('_')
    return when (primary) {
        "hi", "mr", "sa", "ne", "kok", "mai", "doi", "brx" -> NotoSansDevanagariFontFamily
        "ta" -> NotoSansTamilFontFamily
        "te" -> NotoSansTeluguFontFamily
        "bn", "as", "mni" -> NotoSansBengaliFontFamily
        "gu" -> NotoSansGujaratiFontFamily
        "kn" -> NotoSansKannadaFontFamily
        else -> null
    }
}

/**
 * Human-readable script badge name for the active language (used in localization headers).
 */
fun scriptDisplayNameForLanguage(languageCode: String): String {
    val primary = languageCode.trim().lowercase().substringBefore('-').substringBefore('_')
    return when (primary) {
        "hi", "mr", "sa", "ne", "kok", "mai", "doi", "brx" -> "Devanagari · Noto Sans"
        "ta" -> "Tamil · Noto Sans Tamil"
        "te" -> "Telugu · Noto Sans Telugu"
        "bn", "as" -> "Bengali · Noto Sans Bengali"
        "gu" -> "Gujarati · Noto Sans Gujarati"
        "kn" -> "Kannada · Noto Sans Kannada"
        "ml" -> "Malayalam Script"
        "or" -> "Odia Script"
        "pa" -> "Gurmukhi Script"
        "ur", "ks", "sd" -> "Perso-Arabic (RTL)"
        else -> "Latin · Playfair & Jakarta"
    }
}

/**
 * Produces a script-tuned Material 3 [Typography] for [languageCode] with bundled Indic Noto Sans
 * fonts and generous line-height headroom so diacritics, matras, and conjuncts never clip.
 */
fun typographyForLanguage(languageCode: String): Typography {
    val indicFamily = scriptFontFamilyForLanguage(languageCode) ?: return Typography
    return Typography(
        displayLarge = Typography.displayLarge.copy(
            fontFamily = indicFamily,
            lineHeight = 48.sp,
            letterSpacing = 0.sp
        ),
        displaySmall = Typography.displaySmall.copy(
            fontFamily = indicFamily,
            lineHeight = 40.sp,
            letterSpacing = 0.sp
        ),
        headlineMedium = Typography.headlineMedium.copy(
            fontFamily = indicFamily,
            lineHeight = 36.sp,
            letterSpacing = 0.sp
        ),
        headlineSmall = Typography.headlineSmall.copy(
            fontFamily = indicFamily,
            lineHeight = 31.sp,
            letterSpacing = 0.sp
        ),
        titleLarge = Typography.titleLarge.copy(
            fontFamily = indicFamily,
            lineHeight = 30.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = Typography.titleMedium.copy(
            fontFamily = indicFamily,
            lineHeight = 25.sp,
            letterSpacing = 0.sp
        ),
        titleSmall = Typography.titleSmall.copy(
            fontFamily = indicFamily,
            lineHeight = 23.sp,
            letterSpacing = 0.sp
        ),
        bodyLarge = Typography.bodyLarge.copy(
            fontFamily = indicFamily,
            lineHeight = 25.sp,
            letterSpacing = 0.sp
        ),
        bodyMedium = Typography.bodyMedium.copy(
            fontFamily = indicFamily,
            lineHeight = 23.sp,
            letterSpacing = 0.sp
        ),
        bodySmall = Typography.bodySmall.copy(
            fontFamily = indicFamily,
            lineHeight = 19.sp,
            letterSpacing = 0.sp
        ),
        labelLarge = Typography.labelLarge.copy(
            fontFamily = indicFamily,
            lineHeight = 22.sp,
            letterSpacing = 0.sp
        ),
        labelMedium = Typography.labelMedium.copy(
            fontFamily = indicFamily,
            lineHeight = 19.sp,
            letterSpacing = 0.sp
        ),
        labelSmall = Typography.labelSmall.copy(
            fontFamily = indicFamily,
            lineHeight = 17.sp,
            letterSpacing = 0.sp
        )
    )
}

