package com.example.data.ai

import com.example.data.holidays.HolidayRecord
import com.example.data.odia.OdiaFestivalRecord
import com.example.localization.IndianLanguage

/**
 * Unified calendar festival item that can be selected from the calendar, holidays directory,
 * Odia Panjikas, or Card Studio festival picker to craft a personalized greeting card.
 */
data class GreetingCardFestival(
    val id: String,
    val defaultName: String,
    val localizedNames: Map<String, String> = emptyMap(),
    val dateIso: String,
    val tradition: String,
    val description: String
) {
    fun displayTitle(languageCode: String): String =
        localizedNames[languageCode.lowercase()]?.takeIf { it.isNotBlank() } ?: defaultName

    companion object {
        fun fromHoliday(holiday: HolidayRecord): GreetingCardFestival = GreetingCardFestival(
            id = holiday.id,
            defaultName = holiday.defaultName,
            localizedNames = holiday.localizedNames,
            dateIso = holiday.dateIso(),
            tradition = holiday.tradition,
            description = holiday.description
        )

        fun fromOdiaFestival(festival: OdiaFestivalRecord): GreetingCardFestival = GreetingCardFestival(
            id = festival.id,
            defaultName = festival.englishName,
            localizedNames = mapOf(
                "or" to festival.odiaName,
                "en" to festival.englishName
            ),
            dateIso = festival.dateIso(),
            tradition = "Odisha ${festival.odiaMasa} · ${festival.category.label}",
            description = festival.ritualNote
        )
    }
}

enum class CardOverlayTheme(val label: String) {
    FESTIVE_BANNER("Gold Banner"),
    FROSTED_GLASS("Frosted Footer"),
    TOP_AND_BOTTOM("Top & Bottom"),
    ART_ONLY("Art Only")
}

object FestivalGreetingCatalog {

    /**
     * Generates an authentic default greeting message in the native script of the selected
     * Indian language for any calendar festival.
     */
    fun defaultWishFor(
        festivalTitle: String,
        language: IndianLanguage,
        recipientName: String = ""
    ): String {
        val cleanRecipient = recipientName.trim()
        val code = language.code.lowercase()
        val baseWish = when (code) {
            "hi" -> "${festivalTitle} की हार्दिक शुभकामनाएँ! आपके जीवन में सुख, शांति और समृद्धि आए।"
            "bn" -> "${festivalTitle}-এর আন্তরিক শুভেচ্ছা ও ভালোবাসা! আপনার জীবন আনন্দ ও শান্তিতে ভরে উঠুক।"
            "te" -> "${festivalTitle} శుభాకాంക്ഷలు! మీ కుటుంబానికి ఆయురారోగ్యాలు, సుఖసంతోషాలు కలగాలని కోరుకుంటున్నాము."
            "mr" -> "${festivalTitle} च्या मनःपूर्वक हार्दिक शुभेच्छा! हे सण तुमच्या आयुष्यात सुख, समृद्धी आणि आनंद घेऊन येवो."
            "ta" -> "இனிய ${festivalTitle} நல்வாழ்த்துக்கள்! உங்கள் வாழ்வில் மகிழ்ச்சியும் வளமும் பெருகட்டும்."
            "ur" -> "${festivalTitle} کی دلی مبارکباد! دعا ہے کہ یہ تہوار آپ کی زندگی میں خوشیاں اور سکون لائے۔"
            "gu" -> "${festivalTitle}ની હાર્દિક શુભેચ્છાઓ! આ શુભ પર્વ આપના જીવનમાં સુખ, શાંતિ અને સમૃદ્ધિ લાવે."
            "kn" -> "${festivalTitle} ಹಬ್ಬದ ಹಾರ್ದಿಕ ಶುಭಾಶಯಗಳು! ನಿಮ್ಮ ಬಾಳಿನಲ್ಲಿ ಸುಖ, ಶಾಂತಿ ಮತ್ತು ಸಮೃದ್ಧಿ ತುಂಬಿರಲಿ."
            "or" -> "${festivalTitle}ର ହାର୍ଦ୍ଦିକ ଶୁଭେଚ୍ଛା ଓ ଅଭିନନ୍ଦନ! ଏହି ପବିତ୍ର ପର୍ବ ଆପଣଙ୍କ ଜୀବନରେ ସୁଖ ଓ ସମୃଦ୍ଧି ଆଣୁ।"
            "ml" -> "ഏവർക്കും ഹൃദയം നിറഞ്ഞ ${festivalTitle} ആശംസകൾ! സന്തോഷവും സമാധാനവും ഐശ്വര്യവും നിറയട്ടെ."
            "pa" -> "${festivalTitle} ਦੀਆਂ ਲੱਖ-ਲੱਖ ਵਧਾਈਆਂ! ਇਹ ਪਵਿੱਤਰ ਦਿਹਾੜਾ ਤੁਹਾਡੇ ਪਰਿਵਾਰ ਲਈ ਖੁਸ਼ੀਆਂ ਅਤੇ ਬਰਕਤਾਂ ਲਿਆਵੇ।"
            "as" -> "${festivalTitle}ৰ আন্তৰিক শুভেচ্ছা জনালোঁ! আপোনাৰ জীৱন সুখ, শান্তি আৰু সমৃদ্ধিৰে ভৰি পৰক।"
            "ks" -> "${festivalTitle} ہُنٛد دِلی مُبارَکباد! خُشیی تہٕ اَمُن روزِ تۄہِندِ زِندگی مَنٛز۔"
            "sa" -> "${festivalTitle}स्य शुभाशयाः! भवतः जीवनं सुखशान्तिसमृद्धिभिः पूर्णं भवतु।"
            "mai" -> "${festivalTitle} केर हार्दिक शुभकामना! अहाँक जीवन मे सुख, शांति आ समृद्धि बनल रहय।"
            "kok" -> "${festivalTitle} चीं मनापासून शुभेच्छा! तुमच्या जिवितांत सुख आनी समृद्धी येवं."
            "mni" -> "${festivalTitle} গী হরাও তয়াম্বা পাউজেল পীরি! নুংঙাই-য়াইফবা ওইরসনু।"
            "brx" -> "${festivalTitle} नि गोसो गोरबोनिफ्राय हामब्लायनाय! नोंथांनि जिउआव सुख आरो गोजोन फैथों।"
            "doi" -> "${festivalTitle} दी लख-लख बधाइयाँ! तुंदे जीवन च सुख, शांति ते खुशहाली आए।"
            "ne" -> "${festivalTitle} को हार्दिक मंगलमय शुभकामना! तपाईंको जीवनमा सुख, शान्ति र समृद्धि छाओस्।"
            "sat" -> "${festivalTitle} ᱨᱮᱱᱟᱜ ᱥᱟᱹᱜᱩᱱ ᱡᱚᱦᱟᱨ! ᱟᱯᱮᱭᱟᱜ ᱡᱤᱭᱚᱱ ᱨᱮ ᱥᱩᱠᱷ ᱟᱨ ᱨᱟᱹᱥᱠᱟᱹ ᱛᱟᱦᱮᱸᱱ ᱢᱟ᱾"
            "sd" -> "${festivalTitle} جون دلي مبارڪون! هي عيد اوهان جي زندگيءَ ۾ خوشيون ۽ امن آڻي."
            else -> "Warm wishes on ${festivalTitle}! May this auspicious occasion bring joy, peace, and prosperity to you and your family."
        }
        return if (cleanRecipient.isEmpty()) {
            baseWish
        } else {
            val salutation = when (code) {
                "hi", "mr", "sa", "mai", "kok", "doi", "ne" -> "प्रिय $cleanRecipient,"
                "bn", "as" -> "প্রিয় $cleanRecipient,"
                "or" -> "ପ୍ରିୟ $cleanRecipient,"
                "te" -> "ప్రియమైన $cleanRecipient,"
                "ta" -> "அன்புள்ள $cleanRecipient,"
                "kn" -> "ಪ್ರಿಯ $cleanRecipient,"
                "ml" -> "പ്രിയപ്പെട്ട $cleanRecipient,"
                "gu" -> "પ્રિય $cleanRecipient,"
                "pa" -> "ਪਿਆਰੇ $cleanRecipient,"
                "ur", "ks", "sd" -> "عزیز $cleanRecipient،"
                else -> "Dear $cleanRecipient,"
            }
            "$salutation\n$baseWish"
        }
    }

    fun formatSignatureLine(
        senderName: String,
        languageCode: String
    ): String {
        val clean = senderName.trim()
        if (clean.isEmpty()) return ""
        return when (languageCode.lowercase()) {
            "hi", "mr", "mai", "kok", "ne" -> "— $clean की ओर से / $clean"
            "bn", "as" -> "— শুভেচ্ছান্তে, $clean"
            "or" -> "— ଶୁଭେଚ୍ଛା ସହ, $clean"
            "ta" -> "— அன்புடன், $clean"
            "te" -> "— శుభాకాంక్షలతో, $clean"
            "kn" -> "— ಪ್ರೀತಿಯಿಂದ, $clean"
            "ml" -> "— സ്നേഹത്തോടെ, $clean"
            "gu" -> "— શુભેચ્છા સહ, $clean"
            "pa" -> "— ਪਿਆਰ ਸਹਿਤ, $clean"
            "ur", "ks", "sd" -> "— منجانب: $clean"
            else -> "— Warmly, $clean"
        }
    }

    fun buildVisualPrompt(
        festival: GreetingCardFestival,
        artStyle: String
    ): String {
        return "Vibrant Indian festival greeting card illustration for ${festival.defaultName} celebrating ${festival.tradition}, painted in ornate $artStyle style with luminous diyas, marigold garlands, lotus motifs, and rich festive warmth; leave clean breathing space near the bottom for greeting typography; no text or letters inside the artwork."
    }
}
