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

        fun fromGroundedHoliday(
            holiday: GroundedUpcomingHoliday,
            languageCode: String
        ): GreetingCardFestival = GreetingCardFestival(
            id = "grounded_${holiday.dateIso}_${holiday.englishName.lowercase().replace(Regex("[^a-z0-9]+"), "_")}",
            defaultName = holiday.englishName,
            localizedNames = mapOf(
                languageCode.lowercase() to holiday.localizedName,
                "en" to holiday.englishName
            ),
            dateIso = holiday.dateIso,
            tradition = "${holiday.religionLabel} · ${holiday.regionLabel}",
            description = holiday.muhuratOrTithi.ifBlank {
                "${holiday.englishName} observed in ${holiday.regionLabel} on ${holiday.dateIso}."
            }
        )
    }
}

enum class CardOverlayTheme(val label: String) {
    FESTIVE_BANNER("Gold Banner"),
    FROSTED_GLASS("Frosted Footer"),
    TOP_AND_BOTTOM("Top & Bottom"),
    ART_ONLY("Art Only")
}

/**
 * Tone and style for AI-generated and template-based regional festival wishes.
 */
enum class GreetingWishTone(
    val defaultLabel: String,
    val promptDirective: String
) {
    TRADITIONAL_BLESSING(
        defaultLabel = "Traditional Blessing",
        promptDirective = "reverent, auspicious traditional Indian blessing invoking peace, prosperity, good health, and divine grace"
    ),
    POETIC_FESTIVE(
        defaultLabel = "Poetic & Lyrical",
        promptDirective = "lyrical, poetic, evocative imagery of festive lights, harvest abundance, flowers, and joy"
    ),
    FAMILY_WARMTH(
        defaultLabel = "Family & Loved Ones",
        promptDirective = "warm, affectionate, heartfelt family greeting full of togetherness, love, and sweet memories"
    ),
    SPIRITUAL_VEDIC(
        defaultLabel = "Spiritual & Sacred",
        promptDirective = "sacred, devotional, spiritually uplifting message honoring the deeper dharmic or cultural essence of the festival"
    ),
    JOYFUL_CELEBRATION(
        defaultLabel = "Vibrant & Joyful",
        promptDirective = "cheerful, energetic, celebratory festive wish radiating happiness, new beginnings, and success"
    );

    fun localizedLabel(languageCode: String): String {
        val code = languageCode.lowercase()
        return when (this) {
            TRADITIONAL_BLESSING -> when (code) {
                "hi", "mr", "sa", "mai", "kok", "doi", "ne", "brx" -> "पारंपरिक आशीर्वाद"
                "bn", "as" -> "ঐতিহ্যবাহী আশীর্বাদ"
                "or" -> "ପାରମ୍ପରିକ ଆଶୀର୍ବାଦ"
                "ta" -> "பாரம்பரிய வாழ்த்து"
                "te" -> "సంప్రదాయ ఆశీస్సులు"
                "kn" -> "ಸಾಂಪ್ರದಾಯಿಕ ಆಶೀರ್ವಾದ"
                "ml" -> "പരമ്പരാഗത ആശംസ"
                "gu" -> "પરંપરાગત આશીર્વાદ"
                "pa" -> "ਪਰੰਪਰਾਗਤ ਅਸੀਸ"
                "ur", "ks", "sd" -> "روایتی دعا و مبارکباد"
                else -> defaultLabel
            }
            POETIC_FESTIVE -> when (code) {
                "hi", "mr", "sa", "mai", "kok", "doi", "ne", "brx" -> "काव्यात्मक शुभकामना"
                "bn", "as" -> "কাব্যিক শুভেচ্ছা"
                "or" -> "কାବ୍ୟିକ ଶୁଭେଚ୍ଛା".replace("ক", "କ")
                "ta" -> "கவிதை வாழ்த்து"
                "te" -> "కావ్య శుభాకాంక్షలు"
                "kn" -> "ಕಾವ್ಯಾತ್ಮಕ ಶುಭಾಶಯ"
                "ml" -> "കാവ്യാത്മക ആശംസ"
                "gu" -> "કાવ્યાત્મક શુભેચ્છા"
                "pa" -> "ਕਾਵਿਕ ਵਧਾਈ"
                "ur", "ks", "sd" -> "شاعرانہ مبارکباد"
                else -> defaultLabel
            }
            FAMILY_WARMTH -> when (code) {
                "hi", "mr", "sa", "mai", "kok", "doi", "ne", "brx" -> "पारिवारिक स्नेह"
                "bn", "as" -> "পারিবারিক স্নেহ"
                "or" -> "ପାରିବାରିକ ସ୍ନେହ"
                "ta" -> "குடும்ப அன்பு"
                "te" -> "కుటుంబ ఆత్మీయత"
                "kn" -> "ಕುಟುಂಬದ ಪ್ರೀತಿ"
                "ml" -> "കുടുംബ സ്നേഹം"
                "gu" -> "પારિવારિક સ્નેહ"
                "pa" -> "ਪਰਿਵਾਰਕ ਪਿਆਰ"
                "ur", "ks", "sd" -> "خاندانی محبت"
                else -> defaultLabel
            }
            SPIRITUAL_VEDIC -> when (code) {
                "hi", "mr", "sa", "mai", "kok", "doi", "ne", "brx" -> "आध्यात्मिक मंगलकामना"
                "bn", "as" -> "আধ্যাত্মিক মঙ্গলকামনা"
                "or" -> "ଆଧ୍ୟାତ୍ମିକ ମଙ୍ଗଳକାମନା"
                "ta" -> "ஆன்மீக வாழ்த்து"
                "te" -> "ఆధ్యాత్మిక శుభాకాంక్షలు"
                "kn" -> "ಆಧ್ಯಾತ್ಮಿಕ ಶುಭಾಶಯ"
                "ml" -> "ആത്മീയ ആശംസ"
                "gu" -> "આધ્યાત્મિક મંગલકામના"
                "pa" -> "ਅਧਿਆਤਮਿਕ ਸ਼ੁਭਕਾਮਨਾ"
                "ur", "ks", "sd" -> "روحانی دعا"
                else -> defaultLabel
            }
            JOYFUL_CELEBRATION -> when (code) {
                "hi", "mr", "sa", "mai", "kok", "doi", "ne", "brx" -> "उत्सव और उल्लास"
                "bn", "as" -> "উৎসব ও আনন্দ"
                "or" -> "ଉତ୍ସବ ଓ ଆନନ୍ଦ"
                "ta" -> "மகிழ்ச்சி கொண்டாட்டம்"
                "te" -> "ఉత్సాహభరిత వేడుక"
                "kn" -> "ಸಂಭ್ರಮದ ಶುಭಾಶಯ"
                "ml" -> "ആഘോഷ ആശംസ"
                "gu" -> "ઉત્સવ અને આનંદ"
                "pa" -> "ਖੁਸ਼ੀ ਤੇ ਜਸ਼ਨ"
                "ur", "ks", "sd" -> "خوشی اور جشن"
                else -> defaultLabel
            }
        }
    }
}

/**
 * Structured Firebase AI greeting card generation result containing localized wishes
 * in the selected Indian language alongside a culturally tailored visual artwork prompt.
 */
data class AiGeneratedGreetingPackage(
    val festivalHeading: String,
    val primaryWish: String,
    val poeticBlessing: String,
    val traditionalSalutation: String,
    val suggestedArtPrompt: String
) {
    fun candidateWishes(): List<String> = buildList {
        if (primaryWish.isNotBlank()) add(primaryWish.trim())
        if (poeticBlessing.isNotBlank() && poeticBlessing.trim() != primaryWish.trim()) {
            add(poeticBlessing.trim())
        }
        if (traditionalSalutation.isNotBlank() && primaryWish.isNotBlank()) {
            val combined = "${traditionalSalutation.trim()}! ${primaryWish.trim()}"
            if (combined !in this) add(combined)
        }
    }
}

/**
 * Localized UI labels for the Festival Greeting Card Studio across all 23 supported languages.
 */
data class GreetingCardStudioUiLabels(
    val studioSubtitle: String,
    val step1FestivalTitle: String,
    val step2WishTitle: String,
    val step3ArtTitle: String,
    val wishToneLabel: String,
    val aiComposeWishButton: String,
    val aiComposingWishLabel: String,
    val aiAlternativesLabel: String,
    val oneTapFullCardButton: String,
    val refineArtworkLabel: String,
    val refineArtworkPlaceholder: String,
    val refineArtworkButton: String,
    val saveCardLabel: String,
    val shareCardLabel: String
)

object FestivalGreetingCatalog {

    val artStyles: List<String> = listOf(
        "Tanjore Gold",
        "Odisha Pattachitra",
        "Madhubani Folk",
        "Marigold Watercolor",
        "Kashmiri Papier-Mache",
        "Warli Tribal Art",
        "Kalamkari Heritage",
        "Rajasthani Pichwai",
        "Kerala Temple Mural",
        "Minimalist Editorial"
    )

    val quickArtworkRefinements: List<String> = listOf(
        "Add glowing brass diyas and floating lotus petals",
        "Enrich with ornate golden marigold & mango-leaf toran border",
        "Add warm festive twilight sparkles and rangoli geometry",
        "Enhance vibrant royal crimson and antique gold contrast"
    )

    val quickArtworkMotifs: List<String> = listOf(
        "Brass Diyas & Rangoli",
        "Temple Bells & Lotus",
        "Royal Gold Mandala",
        "Marigold Toran Border",
        "Starlit Festive Lanterns",
        "Peacock & Jasmine Vines"
    )

    val customOccasionPresets: List<Pair<String, String>> = listOf(
        "Birthday Blessing" to "Wishing you vibrant health, endless joy, and auspicious beginnings in the year ahead.",
        "Wedding Wishes" to "May your sacred union be blessed with lifelong harmony, prosperity, and love.",
        "Griha Pravesh" to "Congratulations on your new home! May warmth, peace, and abundance always dwell within.",
        "Naming Ceremony" to "Warmest blessings to the little one for a radiant, healthy, and joyful life journey.",
        "Thank You" to "Heartfelt gratitude for your kindness, support, and warm presence in our lives."
    )

    fun uiLabelsFor(language: IndianLanguage): GreetingCardStudioUiLabels {
        val code = language.code.lowercase()
        val native = language.nativeName
        return when (code) {
            "hi", "sa", "mai", "doi", "brx", "ne" -> GreetingCardStudioUiLabels(
                studioSubtitle = "पंचांग से त्योहार चुनें और Firebase AI द्वारा $native में व्यक्तिगत शुभकामना संदेश व उत्सव कलाकृति वाला ग्रीटिंग कार्ड बनाएं।",
                step1FestivalTitle = "1. कैलेंडर से त्योहार चुनें",
                step2WishTitle = "2. $native शुभकामना संदेश और शैली",
                step3ArtTitle = "3. AI उत्सव कलाकृति और कार्ड निर्माण",
                wishToneLabel = "शुभकामना का भाव (Tone)",
                aiComposeWishButton = "Firebase AI से $native शुभकामना लिखें",
                aiComposingWishLabel = "AI $native शुभकामना रच रहा है…",
                aiAlternativesLabel = "AI द्वारा रचित शुभकामना विकल्प (चुनने के लिए टैप करें):",
                oneTapFullCardButton = "AI से संपूर्ण कार्ड बनाएं ($native संदेश + कलाकृति)",
                refineArtworkLabel = "AI से कलाकृति में बदलाव करें (Image-to-Image)",
                refineArtworkPlaceholder = "जैसे: चमकते दीपक और गेंदे के फूलों की रंगोली जोड़ें…",
                refineArtworkButton = "कलाकृति निखारें",
                saveCardLabel = "गैलरी में सहेजें",
                shareCardLabel = "कार्ड साझा करें"
            )
            "mr", "kok" -> GreetingCardStudioUiLabels(
                studioSubtitle = "दिनदर्शिकेतून सण निवडा आणि Firebase AI द्वारे $native भाषेत वैयक्तिक शुभेच्छा व कलाकृती असलेले ग्रीटिंग कार्ड तयार करा.",
                step1FestivalTitle = "1. दिनदर्शिकेतून सण निवडा",
                step2WishTitle = "2. $native शुभेच्छा संदेश आणि शैली",
                step3ArtTitle = "3. AI उत्सव कलाकृती आणि कार्ड निर्मिती",
                wishToneLabel = "शुभेच्छांचा भाव (Tone)",
                aiComposeWishButton = "Firebase AI ने $native शुभेच्छा लिहा",
                aiComposingWishLabel = "AI $native शुभेच्छा तयार करत आहे…",
                aiAlternativesLabel = "AI शुभेच्छा पर्याय (निवडण्यासाठी टॅप करा):",
                oneTapFullCardButton = "AI ने संपूर्ण कार्ड बनवा ($native संदेश + कलाकृती)",
                refineArtworkLabel = "AI ने कलाकृतीत सुधारणा करा",
                refineArtworkPlaceholder = "उदा. दिव्यांची आरास आणि झेंडूची फुले जोडा…",
                refineArtworkButton = "कलाकृती सुधारा",
                saveCardLabel = "कार्ड जतन करा",
                shareCardLabel = "कार्ड शेअर करा"
            )
            "bn", "as", "mni" -> GreetingCardStudioUiLabels(
                studioSubtitle = "ক্যালেন্ডার থেকে উৎসব বেছে নিন এবং Firebase AI দিয়ে $native ভাষায় শুভেচ্ছা বার্তা ও উৎসবের শিল্পকর্ম সহ গ্রিটিং কার্ড তৈরি করুন।",
                step1FestivalTitle = "১. ক্যালেন্ডার থেকে উৎসব নির্বাচন",
                step2WishTitle = "২. $native শুভেচ্ছা বার্তা ও ধরন",
                step3ArtTitle = "৩. AI উৎসবের শিল্পকর্ম ও কার্ড তৈরি",
                wishToneLabel = "শুভেচ্ছার ভাব (Tone)",
                aiComposeWishButton = "Firebase AI দিয়ে $native শুভেচ্ছা লিখুন",
                aiComposingWishLabel = "AI $native শুভেচ্ছা রচনা করছে…",
                aiAlternativesLabel = "AI শুভেচ্ছা বিকল্প (বেছে নিতে ট্যাপ করুন):",
                oneTapFullCardButton = "AI দিয়ে সম্পূর্ণ কার্ড তৈরি করুন ($native বার্তা + আর্ট)",
                refineArtworkLabel = "AI দিয়ে শিল্পকর্ম পরিমার্জন করুন",
                refineArtworkPlaceholder = "যেমন: প্রদীপের আলো ও আলপনা যোগ করুন…",
                refineArtworkButton = "আর্ট পরিমার্জন করুন",
                saveCardLabel = "কার্ড সেভ করুন",
                shareCardLabel = "কার্ড শেয়ার করুন"
            )
            "or" -> GreetingCardStudioUiLabels(
                studioSubtitle = "କ୍ୟାଲେଣ୍ଡରରୁ ପର୍ବ ବାଛନ୍ତୁ ଏବଂ Firebase AI ଦ୍ୱାରା $native ଭାଷାରେ ଶୁଭେଚ୍ଛା ବାର୍ତ୍ତା ଓ ଉତ୍ସବ କଳାକୃତି ସହିତ ଗ୍ରିଟିଂ କାର୍ଡ ତିଆରି କରନ୍ତୁ।",
                step1FestivalTitle = "୧. କ୍ୟାଲେଣ୍ଡରରୁ ପର୍ବ ଚୟନ",
                step2WishTitle = "୨. $native ଶୁଭେଚ୍ଛା ବାର୍ତ୍ତା ଓ ଶୈଳୀ",
                step3ArtTitle = "୩. AI ଉତ୍ସବ କଳାକୃତି ଓ କାର୍ଡ ନିର୍ମାଣ",
                wishToneLabel = "ଶୁଭେଚ୍ଛାର ଭାବ (Tone)",
                aiComposeWishButton = "Firebase AI ରେ $native ଶୁଭେଚ୍ଛା ଲେଖନ୍ତୁ",
                aiComposingWishLabel = "AI $native ଶୁଭେଚ୍ଛା ପ୍ରସ୍ତୁତ କରୁଛି…",
                aiAlternativesLabel = "AI ଶୁଭେଚ୍ଛା ବିକଳ୍ପ (ବାଛିବା ପାଇଁ ଟ୍ୟାପ୍ କରନ୍ତୁ):",
                oneTapFullCardButton = "AI ଦ୍ୱାରା ସମ୍ପୂର୍ଣ୍ଣ କାର୍ଡ ତିଆରି କରନ୍ତୁ ($native ବାର୍ତ୍ତା + କଳାକୃତି)",
                refineArtworkLabel = "AI ଦ୍ୱାରା କଳାକୃତି ସଜାନ୍ତୁ",
                refineArtworkPlaceholder = "ଯথা: ଦୀପ ଆଲୋକ ଏବଂ ପଦ୍ମ ଫୁଲ ଯୋଡ଼ନ୍ତୁ…".replace("যথা", "যଥା").replace("য", "ଯ"),
                refineArtworkButton = "କଳାକୃତି ସଜାନ୍ତୁ",
                saveCardLabel = "କାର୍ଡ ସେଭ୍ କରନ୍ତୁ",
                shareCardLabel = "କାର୍ଡ ସେୟାର୍ କରନ୍ତୁ"
            )
            "ta" -> GreetingCardStudioUiLabels(
                studioSubtitle = "நாள்காட்டியில் இருந்து பண்டிகையைத் தேர்ந்தெடுத்து Firebase AI மூலம் $native வாழ்த்துச் செய்தி மற்றும் கலைப்படைப்புடன் வாழ்த்து அட்டையை உருவாக்குங்கள்.",
                step1FestivalTitle = "1. நாள்காட்டி பண்டிகையைத் தேர்ந்தெடுக்கவும்",
                step2WishTitle = "2. $native வாழ்த்துச் செய்தி & தொனி",
                step3ArtTitle = "3. AI பண்டிகை கலைப்படைப்பு & அட்டை உருவாக்கம்",
                wishToneLabel = "வாழ்த்து நடை (Tone)",
                aiComposeWishButton = "Firebase AI மூலம் $native வாழ்த்து எழுதுக",
                aiComposingWishLabel = "AI $native வாழ்த்தை உருவாக்குகிறது…",
                aiAlternativesLabel = "AI வாழ்த்து விருப்பங்கள் (தேர்ந்தெடுக்க தட்டவும்):",
                oneTapFullCardButton = "முழு AI வாழ்த்து அட்டையை உருவாக்கு ($native வாழ்த்து + கலை)",
                refineArtworkLabel = "AI மூலம் கலைப்படைப்பை மேம்படுத்துக",
                refineArtworkPlaceholder = "எ.கா: அகல் விளக்குகள் மற்றும் கோலம் சேர்க்கவும்…",
                refineArtworkButton = "கலையை மேம்படுத்து",
                saveCardLabel = "அட்டையைச் சேமி",
                shareCardLabel = "அட்டையைப் பகிர்"
            )
            "te" -> GreetingCardStudioUiLabels(
                studioSubtitle = "క్యాలెండర్ నుండి పండుగను ఎంచుకుని, Firebase AI తో $native శుభాకాంక్షలు మరియు పండుగ కళాకృతితో గ్రీటింగ్ కార్డ్ రూపొందించండి.",
                step1FestivalTitle = "1. క్యాలెండర్ నుండి పండుగ ఎంపిక",
                step2WishTitle = "2. $native శుభాకాంక్షల సందేశం & శైలి",
                step3ArtTitle = "3. AI పండుగ కళాకృతి & కార్డ్ నిర్మాణం",
                wishToneLabel = "శుభాకాంక్షల భావం (Tone)",
                aiComposeWishButton = "Firebase AI తో $native శుభాకాంక్షలు రాయండి",
                aiComposingWishLabel = "AI $native శుభాకాంక్షలు రాస్తోంది…",
                aiAlternativesLabel = "AI శుభాకాంక్షల ఎంపికలు (ఎంచుకోవడానికి నొక్కండి):",
                oneTapFullCardButton = "పూర్తి AI కార్డ్ రూపొందించండి ($native సందేశం + కళాకృతి)",
                refineArtworkLabel = "AI తో కళాకృతిని మెరుగుపరచండి",
                refineArtworkPlaceholder = "ఉదా: దీపాలు మరియు బంతిపూల తోరణం జోడించండి…",
                refineArtworkButton = "కళాకృతిని మెరుగుపరచు",
                saveCardLabel = "కార్డ్ సేవ్ చేయండి",
                shareCardLabel = "కార్డ్ షేర్ చేయండి"
            )
            "kn" -> GreetingCardStudioUiLabels(
                studioSubtitle = "ಕ್ಯಾಲೆಂಡರ್‌ನಿಂದ ಹಬ್ಬವನ್ನು ಆರಿಸಿ ಮತ್ತು Firebase AI ಮೂಲಕ $native ಶುಭಾಶಯ ಸಂದೇಶ ಹಾಗೂ ಕಲಾಕೃತಿಯೊಂದಿಗೆ ಶುಭಾಶಯ ಪತ್ರವನ್ನು ರಚಿಸಿ.",
                step1FestivalTitle = "1. ಕ್ಯಾಲೆಂಡರ್‌ನಿಂದ ಹಬ್ಬವನ್ನು ಆರಿಸಿ",
                step2WishTitle = "2. $native ಶುಭಾಶಯ ಸಂದೇಶ ಮತ್ತು ಶೈಲಿ",
                step3ArtTitle = "3. AI ಹಬ್ಬದ ಕಲಾಕೃತಿ ಮತ್ತು ಕಾರ್ಡ್ ನಿರ್ಮಾಣ",
                wishToneLabel = "ಶುಭಾಶಯದ ಭಾವ (Tone)",
                aiComposeWishButton = "Firebase AI ಮೂಲಕ $native ಶುಭಾಶಯ ಬರೆಯಿರಿ",
                aiComposingWishLabel = "AI $native ಶುಭಾಶಯ ರಚಿಸುತ್ತಿದೆ…",
                aiAlternativesLabel = "AI ಶುಭಾಶಯ ಆಯ್ಕೆಗಳು (ಆರಿಸಲು ಟ್ಯಾಪ್ ಮಾಡಿ):",
                oneTapFullCardButton = "ಸಂಪೂರ್ಣ AI ಕಾರ್ಡ್ ರಚಿಸಿ ($native ಸಂದೇಶ + ಕಲಾಕೃತಿ)",
                refineArtworkLabel = "AI ಮೂಲಕ ಕಲಾಕೃತಿಯನ್ನು ಪರಿಷ್ಕರಿಸಿ",
                refineArtworkPlaceholder = "ಉದಾ: ದೀಪಗಳು ಮತ್ತು ರಂಗೋಲಿ ಸೇರಿಸಿ…",
                refineArtworkButton = "ಕಲಾಕೃತಿ ಪರಿಷ್ಕರಿಸಿ",
                saveCardLabel = "ಕಾರ್ಡ್ ಉಳಿಸಿ",
                shareCardLabel = "ಕಾರ್ಡ್ ಹಂಚಿಕೊಳ್ಳಿ"
            )
            "ml" -> GreetingCardStudioUiLabels(
                studioSubtitle = "കലണ്ടറിൽ നിന്ന് ഉത്സവം തിരഞ്ഞെടുത്ത് Firebase AI ഉപയോഗിച്ച് $native ആശംസകളും കലാസൃഷ്ടിയും അടങ്ങിയ ഗ്രീറ്റിംഗ് കാർഡ് നിർമ്മിക്കുക.",
                step1FestivalTitle = "1. കലണ്ടറിൽ നിന്ന് ഉത്സവം തിരഞ്ഞെടുക്കുക",
                step2WishTitle = "2. $native ആശംസാ സന്ദേശവും ശൈലിയും",
                step3ArtTitle = "3. AI ഉത്സവ കലാസൃഷ്ടിയും കാർഡ് നിർമ്മാണവും",
                wishToneLabel = "ആശംസാ ശൈലി (Tone)",
                aiComposeWishButton = "Firebase AI വഴി $native ആശംസ എഴുതുക",
                aiComposingWishLabel = "AI $native ആശംസ തയ്യാറാക്കുന്നു…",
                aiAlternativesLabel = "AI ആശംസാ ഓപ്ഷനുകൾ (തിരഞ്ഞെടുക്കാൻ ടാപ്പ് ചെയ്യുക):",
                oneTapFullCardButton = "പൂർണ്ണ AI കാർഡ് നിർമ്മിക്കുക ($native ആശംസ + ആർട്ട്)",
                refineArtworkLabel = "AI ഉപയോഗിച്ച് ചിത്രം మెച്ചപ്പെടുത്തുക".replace("మె", "മെ"),
                refineArtworkPlaceholder = "ഉദാ: നിലവിളക്കും പൂക്കളവും ചേർക്കുക…",
                refineArtworkButton = "ചിത്രം മെച്ചപ്പെടുത്തുക",
                saveCardLabel = "കാർഡ് സേവ് ചെയ്യുക",
                shareCardLabel = "കാർഡ് ഷെയർ ചെയ്യുക"
            )
            "gu" -> GreetingCardStudioUiLabels(
                studioSubtitle = "કેલેન્ડરમાંથી તહેવાર પસંદ કરો અને Firebase AI દ્વારા $native ભાષામાં શુભેચ્છા સંદેશ અને ઉત્સવ કલાકૃતિ સાથે ગ્રીટિંગ કાર્ડ બનાવો.",
                step1FestivalTitle = "1. કેલેન્ડરમાંથી તહેવાર પસંદ કરો",
                step2WishTitle = "2. $native શુભેચ્છા સંદેશ અને શૈલી",
                step3ArtTitle = "3. AI ઉત્સવ કલાકૃતિ અને કાર્ડ નિર્માણ",
                wishToneLabel = "શુભેચ્છાનો ભાવ (Tone)",
                aiComposeWishButton = "Firebase AI થી $native શુભેચ્છા લખો",
                aiComposingWishLabel = "AI $native શુભેચ્છા રચી રહ્યું છે…",
                aiAlternativesLabel = "AI શુભેચ્છા વિકલ્પો (પસંદ કરવા ટૅપ કરો):",
                oneTapFullCardButton = "AI થી સંપૂર્ણ કાર્ડ બનાવો ($native સંદેશ + કલાકૃતિ)",
                refineArtworkLabel = "AI દ્વારા કલાકૃતિમાં સુધારો કરો",
                refineArtworkPlaceholder = "દા.ત. દીવડા અને રંગોળી ઉમેરો…",
                refineArtworkButton = "કલાકૃતિ સુધારો",
                saveCardLabel = "કાર્ડ સાચવો",
                shareCardLabel = "કાર્ડ શેર કરો"
            )
            "pa" -> GreetingCardStudioUiLabels(
                studioSubtitle = "ਕੈਲੰਡਰ ਵਿੱਚੋਂ ਤਿਉਹਾਰ ਚੁਣੋ ਅਤੇ Firebase AI ਰਾਹੀਂ $native ਵਿੱਚ ਵਧਾਈ ਸੰਦੇਸ਼ ਅਤੇ ਤਿਉਹਾਰ ਦੀ ਕਲਾਕ੍ਰਿਤੀ ਨਾਲ ਗ੍ਰੀਟਿੰਗ ਕਾਰਡ ਬਣਾਓ।",
                step1FestivalTitle = "1. ਕੈਲੰਡਰ ਵਿੱਚੋਂ ਤਿਉਹਾਰ ਚੁਣੋ",
                step2WishTitle = "2. $native ਵਧਾਈ ਸੰਦੇਸ਼ ਅਤੇ ਸ਼ੈਲੀ",
                step3ArtTitle = "3. AI ਤਿਉਹਾਰ ਕਲਾਕ੍ਰਿਤੀ ਅਤੇ ਕਾਰਡ ਨਿਰਮਾਣ",
                wishToneLabel = "ਵਧਾਈ ਦਾ ਭਾਵ (Tone)",
                aiComposeWishButton = "Firebase AI ਨਾਲ $native ਵਧਾਈ ਲਿਖੋ",
                aiComposingWishLabel = "AI $native ਵਧਾਈ ਤਿਆਰ ਕਰ ਰਿਹਾ ਹੈ…",
                aiAlternativesLabel = "AI ਵਧਾਈ ਵਿਕਲਪ (ਚੁਣਨ ਲਈ ਟੈਪ ਕਰੋ):",
                oneTapFullCardButton = "AI ਨਾਲ ਪੂਰਾ ਕਾਰਡ ਬਣਾਓ ($native ਸੰਦੇਸ਼ + ਕਲਾਕ੍ਰਿਤੀ)",
                refineArtworkLabel = "AI ਨਾਲ ਕਲਾਕ੍ਰਿਤੀ ਨਿਖਾਰੋ",
                refineArtworkPlaceholder = "ਜਿਵੇਂ: ਦੀਵਿਆਂ ਦੀ ਰੌਸ਼ਨੀ ਅਤੇ ਫੁੱਲ ਜੋੜੋ…",
                refineArtworkButton = "ਕਲਾਕ੍ਰਿਤੀ ਨਿਖਾਰੋ",
                saveCardLabel = "ਕਾਰਡ ਸੇਵ ਕਰੋ",
                shareCardLabel = "ਕਾਰਡ ਸ਼ੇਅਰ ਕਰੋ"
            )
            "ur", "ks", "sd" -> GreetingCardStudioUiLabels(
                studioSubtitle = "کیلنڈر سے تہوار منتخب کریں اور Firebase AI کے ذریعے $native میں ذاتی مبارکباد اور تہوار کے آرٹ ورک کے ساتھ گریٹنگ کارڈ بنائیں۔",
                step1FestivalTitle = "1. کیلنڈر سے تہوار منتخب کریں",
                step2WishTitle = "2. $native مبارکباد کا پیغام اور انداز",
                step3ArtTitle = "3. AI تہوار آرٹ ورک اور کارڈ کی تیاری",
                wishToneLabel = "مبارکباد کا انداز (Tone)",
                aiComposeWishButton = "Firebase AI سے $native مبارکباد لکھیں",
                aiComposingWishLabel = "AI $native مبارکباد تیار کر رہا ہے…",
                aiAlternativesLabel = "AI مبارکباد کے متبادل (منتخب کرنے کے لیے ٹیپ کریں):",
                oneTapFullCardButton = "مکمل AI کارڈ بنائیں ($native پیغام + آرٹ ورک)",
                refineArtworkLabel = "AI کے ذریعے آرٹ ورک میں تبدیلی کریں",
                refineArtworkPlaceholder = "مثال: روشن چراغ اور پھولوں کی سجاوٹ شامل کریں…",
                refineArtworkButton = "آرٹ ورک بہتر بنائیں",
                saveCardLabel = "کارڈ محفوظ کریں",
                shareCardLabel = "کارڈ شیئر کریں"
            )
            else -> GreetingCardStudioUiLabels(
                studioSubtitle = "Select any Indian festival and use Firebase AI to craft personalized $native wishes and bespoke festive artwork.",
                step1FestivalTitle = "1. Select Festival from Calendar",
                step2WishTitle = "2. Personalized Wish in $native",
                step3ArtTitle = "3. Firebase AI Festive Artwork & Composition",
                wishToneLabel = "Greeting Tone & Blessing Style",
                aiComposeWishButton = "Write Personalized $native Wish with Firebase AI",
                aiComposingWishLabel = "Composing $native Wish with Firebase AI…",
                aiAlternativesLabel = "Firebase AI Wish Variations (tap to apply):",
                oneTapFullCardButton = "Create Complete AI Card ($native Wish + Artwork)",
                refineArtworkLabel = "Refine Artwork with Firebase AI (Image-to-Image)",
                refineArtworkPlaceholder = "e.g., Add glowing brass diyas, lotus petals, and golden light…",
                refineArtworkButton = "Refine Artwork",
                saveCardLabel = "Save Card",
                shareCardLabel = "Share Card"
            )
        }
    }

    /**
     * Generates an authentic default greeting message in the native script of the selected
     * Indian language for any calendar festival and greeting tone.
     */
    fun defaultWishFor(
        festivalTitle: String,
        language: IndianLanguage,
        recipientName: String = "",
        tone: GreetingWishTone = GreetingWishTone.TRADITIONAL_BLESSING
    ): String {
        val cleanRecipient = recipientName.trim()
        val code = language.code.lowercase()
        val baseWish = when (code) {
            "hi" -> when (tone) {
                GreetingWishTone.POETIC_FESTIVE -> "दीपों की ज्योति और उत्सव की मधुर उमंग से ${festivalTitle} आपका हर पल आलोकित करे!"
                GreetingWishTone.FAMILY_WARMTH -> "${festivalTitle} के इस पावन पर्व पर आपको और आपके पूरे परिवार को स्नेहभरी शुभकामनाएँ!"
                GreetingWishTone.SPIRITUAL_VEDIC -> "${festivalTitle} का दिव्य आशीर्वाद आपके जीवन में धर्म, आरोग्य, शांति और मंगलमय समृद्धि प्रदान करे।"
                GreetingWishTone.JOYFUL_CELEBRATION -> "उल्लास, नई ऊर्जा और अनंत खुशियों के साथ ${festivalTitle} की ढेर सारी बधाइयाँ!"
                else -> "${festivalTitle} की हार्दिक शुभकामनाएँ! आपके जीवन में सुख, शांति और समृद्धि आए।"
            }
            "bn" -> when (tone) {
                GreetingWishTone.POETIC_FESTIVE -> "উৎসবের আলো ও আনন্দধারায় ${festivalTitle} আপনার জীবনকে রাঙিয়ে তুলুক!"
                GreetingWishTone.FAMILY_WARMTH -> "${festivalTitle} উপলক্ষে আপনাকে ও আপনার পরিবারকে জানাই আন্তরিক প্রীতি ও শুভেচ্ছা!"
                GreetingWishTone.SPIRITUAL_VEDIC -> "${festivalTitle}-এর পবিত্র আশীর্বাদে আপনার জীবনে শান্তি, কল্যাণ ও মঙ্গল নেমে আসুক।"
                GreetingWishTone.JOYFUL_CELEBRATION -> "আনন্দ, উচ্ছ্বাস ও নতুন আশায় ভরে উঠুক ${festivalTitle}-এর প্রতিটি মুহূর্ত!"
                else -> "${festivalTitle}-এর আন্তরিক শুভেচ্ছা ও ভালোবাসা! আপনার জীবন আনন্দ ও শান্তিতে ভরে উঠুক।"
            }
            "te" -> when (tone) {
                GreetingWishTone.POETIC_FESTIVE -> "కాంతుల వెలుగులు, ఆనందాల హరివిల్లుతో ${festivalTitle} మీ ఇంట సిరులు కురిపించాలి!"
                GreetingWishTone.FAMILY_WARMTH -> "${festivalTitle} పర్వదినాన మీకు, మీ కుటుంబ సభ్యులందరికీ హృదయపూర్వక శుభాకాంక్షలు!"
                GreetingWishTone.SPIRITUAL_VEDIC -> "${festivalTitle} దివ్య ఆశీస్సులతో మీ ఇంట ఆయురారోగ్యాలు, సకల శుభాలు వెల్లివిరియాలని ప్రార్థిస్తున్నాము."
                GreetingWishTone.JOYFUL_CELEBRATION -> "సంతోషం, ఉత్సాహం, నూతన విజయాలతో ${festivalTitle} వేడుకలు జరుపుకోండి!"
                else -> "${festivalTitle} శుభాకాంక్షలు! మీ కుటుంబానికి ఆయురారోగ్యాలు, సుఖసంతోషాలు కలగాలని కోరుకుంటున్నాము."
            }
            "mr" -> when (tone) {
                GreetingWishTone.POETIC_FESTIVE -> "चैतन्याचा प्रकाश आणि आनंदाची उधळण घेऊन येणारा ${festivalTitle} तुमचे जीवन उजळून टाको!"
                GreetingWishTone.FAMILY_WARMTH -> "${festivalTitle} निमित्त तुम्हाला आणि तुमच्या संपूर्ण कुटुंबाला स्नेहपूर्ण हार्दिक शुभेच्छा!"
                GreetingWishTone.SPIRITUAL_VEDIC -> "${festivalTitle} च्या पावन पर्वावर आरोग्य, शांती, ऐश्वर्य आणि मांगल्य लाभो हीच सदिच्छा."
                GreetingWishTone.JOYFUL_CELEBRATION -> "नवा उत्साह, आनंद आणि भरभराटीसह ${festivalTitle} च्या मनःपूर्वक शुभेच्छा!"
                else -> "${festivalTitle} च्या मनःपूर्वक हार्दिक शुभेच्छा! हे सण तुमच्या आयुष्यात सुख, समृद्धी आणि आनंद घेऊन येवो."
            }
            "ta" -> when (tone) {
                GreetingWishTone.POETIC_FESTIVE -> "ஒளியும் மகிழ்ச்சியும் பொங்கும் ${festivalTitle} திருநாள் உங்கள் வாழ்வில் வசந்தத்தை மலரச் செய்யட்டும்!"
                GreetingWishTone.FAMILY_WARMTH -> "${festivalTitle} நன்னாளில் உங்களுக்கும் உங்கள் குடும்பத்தினருக்கும் என் இதயம் கனிந்த நல்வாழ்த்துக்கள்!"
                GreetingWishTone.SPIRITUAL_VEDIC -> "${festivalTitle} நன்னாளின் தெய்வீக அருளால் அமைதி, ஆரோக்கியம் மற்றும் சகல செல்வங்களும் பெருகட்டும்."
                GreetingWishTone.JOYFUL_CELEBRATION -> "புது உற்சாகமும் எல்லையில்லா மகிழ்ச்சியும் நிறையும் இனிய ${festivalTitle} நல்வாழ்த்துக்கள்!"
                else -> "இனிய ${festivalTitle} நல்வாழ்த்துக்கள்! உங்கள் வாழ்வில் மகிழ்ச்சியும் வளமும் பெருகட்டும்."
            }
            "ur" -> "${festivalTitle} کی دلی مبارکباد! دعا ہے کہ یہ تہوار آپ کی زندگی میں خوشیاں اور سکون لائے۔"
            "gu" -> when (tone) {
                GreetingWishTone.POETIC_FESTIVE -> "ઉમંગના અજવાળા અને આનંદની સુવાસ સાથે ${festivalTitle} આપના જીવનને ઝળહળતું કરે!"
                GreetingWishTone.FAMILY_WARMTH -> "${festivalTitle} ના પાવન પર્વે આપને અને આપના સમગ્ર પરિવારને સ્નેહભરી શુભકામનાઓ!"
                GreetingWishTone.SPIRITUAL_VEDIC -> "${festivalTitle} ના દિવ્ય આશીર્વાદ આપના જીવનમાં ધર્મ, આરોગ્ય, શાંતિ અને મંગલ સમૃદ્ધિ અર્પે."
                GreetingWishTone.JOYFUL_CELEBRATION -> "નવી ઊર્જા, આનંદ અને અપાર ખુશીઓ સાથે ${festivalTitle} ની હાર્દિક વધાઈઓ!"
                else -> "${festivalTitle}ની હાર્દિક શુભેચ્છાઓ! આ શુભ પર્વ આપના જીવનમાં સુખ, શાંતિ અને સમૃદ્ધિ લાવે."
            }
            "kn" -> when (tone) {
                GreetingWishTone.POETIC_FESTIVE -> "ಬೆಳಕಿನ ಸೊಬಗು ಮತ್ತು ಹರ್ಷದ ಹೊನಲಿನೊಂದಿಗೆ ${festivalTitle} ನಿಮ್ಮ ಬಾಳನ್ನು ಬೆಳಗಲಿ!"
                GreetingWishTone.FAMILY_WARMTH -> "${festivalTitle} ಹಬ್ಬದ ಈ ಶುಭ ಸಂದರ್ಭದಲ್ಲಿ ನಿಮಗೂ ಹಾಗೂ ನಿಮ್ಮ ಕುಟುಂಬದವರಿಗೂ ಹೃದಯಪೂರ್ವಕ ಶುಭಾಶಯಗಳು!"
                GreetingWishTone.SPIRITUAL_VEDIC -> "${festivalTitle} ಹಬ್ಬದ ದಿವ್ಯ ಅನುಗ್ರಹವು ನಿಮ್ಮ ಬಾಳಿನಲ್ಲಿ ನೆಮ್ಮದಿ, ಆರೋಗ್ಯ ಮತ್ತು ಸಕಲ ಐಶ್ವರ್ಯವನ್ನು ತರಲಿ."
                GreetingWishTone.JOYFUL_CELEBRATION -> "ಹೊಸ ಉತ್ಸಾಹ ಮತ್ತು ಸಂಭ್ರಮದೊಂದಿಗೆ ${festivalTitle} ಹಬ್ಬದ ಹಾರ್ದಿಕ ಶುಭಕಾಮನೆಗಳು!"
                else -> "${festivalTitle} ಹಬ್ಬದ ಹಾರ್ದಿಕ ಶುಭಾಶಯಗಳು! ನಿಮ್ಮ ಬಾಳಿನಲ್ಲಿ ಸುಖ, ಶಾಂತಿ ಮತ್ತು ಸಮೃದ್ಧಿ ತುಂಬಿರಲಿ."
            }
            "or" -> when (tone) {
                GreetingWishTone.POETIC_FESTIVE -> "ଉତ୍ସବର ଆଲୋକ ଓ ଆନନ୍ଦର ମହକରେ ${festivalTitle} ଆପଣଙ୍କ ଜୀବନକୁ ଉজ্জ୍ୱଳ କରୁ!"
                GreetingWishTone.FAMILY_WARMTH -> "${festivalTitle} ଅବସରରେ ଆପଣଙ୍କୁ ଓ ଆପଣଙ୍କ ପରିବାରକୁ ଆন্তରିକ ଶୁଭେଚ୍ଛା ଓ ଅଭିନନ୍ଦନ!".replace("ন্ত", "ନ୍ତ")
                else -> "${festivalTitle}ର ହାର୍ଦ୍ଦିକ ଶୁଭେଚ୍ଛା ଓ ଅଭିନନ୍ଦନ! ଏହି ପବିତ୍ର ପର୍ବ ଆପଣଙ୍କ ଜୀବନରେ ସୁଖ ଓ ସମୃଦ୍ଧି ଆଣୁ।"
            }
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
            else -> when (tone) {
                GreetingWishTone.POETIC_FESTIVE -> "May the golden glow of festive lights and timeless traditions make this ${festivalTitle} truly magical for you!"
                GreetingWishTone.FAMILY_WARMTH -> "Sending warm hugs and heartfelt ${festivalTitle} wishes to you and your loved ones for a season of togetherness and joy!"
                GreetingWishTone.SPIRITUAL_VEDIC -> "May the sacred blessings of ${festivalTitle} bestow inner peace, noble wisdom, good health, and auspicious beginnings."
                GreetingWishTone.JOYFUL_CELEBRATION -> "Wishing you a vibrant, joyous, and unforgettable ${festivalTitle} filled with celebration and bright new milestones!"
                else -> "Warm wishes on ${festivalTitle}! May this auspicious occasion bring joy, peace, and prosperity to you and your family."
            }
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

    fun defaultSalutationFor(
        festivalTitle: String,
        languageCode: String
    ): String {
        return when (languageCode.lowercase()) {
            "hi", "mr", "sa", "mai", "kok", "doi", "ne", "brx" -> "॥ शुभ $festivalTitle ॥"
            "bn", "as", "mni" -> "শুভ $festivalTitle"
            "or" -> "ଶୁଭ $festivalTitle"
            "ta" -> "இனிய $festivalTitle வாழ்த்துக்கள்"
            "te" -> "శుభ $festivalTitle"
            "kn" -> "ಶುಭ $festivalTitle"
            "ml" -> "ശുഭ $festivalTitle"
            "gu" -> "શુભ $festivalTitle"
            "pa" -> "ਸ਼ੁਭ $festivalTitle"
            "ur", "ks", "sd" -> "$festivalTitle مبارک"
            else -> "Auspicious $festivalTitle"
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

    /**
     * Builds a culturally tailored visual prompt for Firebase AI image generation (`gemini-nano-banana-2.1`
     * or `gemini-3-pro-image`) matching the festival's specific motifs and the chosen Indian art style.
     */
    fun buildVisualPrompt(
        festival: GreetingCardFestival,
        artStyle: String
    ): String {
        val nameLower = festival.defaultName.lowercase()
        val motifDescriptor = when {
            "diwali" in nameLower || "deepavali" in nameLower || "kali" in nameLower || "dhanteras" in nameLower ->
                "glowing brass diyas, ornate floral rangoli, marigold garlands, lotus blossoms, and warm golden lantern light"
            "pongal" in nameLower || "sankranti" in nameLower || "lohri" in nameLower || "bhogali" in nameLower ->
                "decorated clay Pongal harvest pot overflowing with milk, fresh sugarcane stalks, golden sun rays, and colorful kolam patterns"
            "eid" in nameLower || "ramadan" in nameLower || "milad" in nameLower ->
                "luminous crescent moon, intricate Indo-Islamic archways, glowing brass fanoos lanterns, starry twilight sky, and floral arabesque borders"
            "durga" in nameLower || "navratri" in nameLower || "dussehra" in nameLower || "vijaya" in nameLower ->
                "majestic festive pandal arches, sacred lotus blooms, dhunuchi incense glow, white kash flowers, and crimson-and-gold celebratory motifs"
            "onam" in nameLower || "vishu" in nameLower ->
                "concentric floral pookkalam carpet of marigolds and jasmine, traditional nilavilakku brass lamp, Kerala vallam snake boat, and golden kasavu border"
            "bihu" in nameLower ->
                "Assamese gamosa woven red-and-white border motifs, blooming kopou phool orchids, dhol drum, and lush golden paddy fields"
            "rath" in nameLower || "jagannath" in nameLower || "raja" in nameLower || "boita" in nameLower ->
                "ornate temple chariot canopies with applique Pipili chandua patterns, sacred lotus medallions, and traditional Odisha Pattachitra borders"
            "holi" in nameLower || "dol" in nameLower ->
                "clouds of vibrant gulal powders in magenta, saffron, and turquoise, brass pichkari, spring blossoms, and joyful festive energy"
            "ganesh" in nameLower || "vinayaka" in nameLower ->
                "auspicious modak offerings, hibiscus flowers, glowing brass aarti lamps, and ornate temple archways"
            "guru" in nameLower || "vaisakhi" in nameLower || "baisakhi" in nameLower || "gurpurab" in nameLower ->
                "serene golden gurdwara dome reflections on sacred sarovar waters, golden wheat harvest sheaves, and warm illuminated lamps"
            "christmas" in nameLower || "easter" in nameLower || "good friday" in nameLower ->
                "warm starlit Indian festive lanterns, poinsettia garlands, glowing candles, and ornate stained-glass warmth"
            "buddha" in nameLower || "mahavir" in nameLower || "vesak" in nameLower ->
                "serene Bodhi tree leaves, glowing lotus lamps on tranquil water, and peaceful golden mandala halo"
            else ->
                "luminous brass diyas, marigold garlands, sacred lotus motifs, and ornate traditional toran archways"
        }

        val styleDescriptor = when (artStyle) {
            "Tanjore Gold" -> "classic South Indian Tanjore painting aesthetic with embossed 24k gold foil accents, jewel-toned crimson and emerald, and temple arches"
            "Odisha Pattachitra" -> "intricate Odisha Pattachitra scroll art style with fine calligraphic linework, floral borders, conch and lotus motifs, and rich natural mineral pigments"
            "Madhubani Folk" -> "authentic Mithila Madhubani folk art with double-line geometric borders, peacocks, lotus ponds, and vibrant natural earthy colors"
            "Marigold Watercolor" -> "soft luminous botanical watercolor illustration with marigold garlands, brass lamps, warm bokeh glow, and delicate gold ink splatters"
            "Kashmiri Papier-Mache" -> "ornate Kashmiri papier-mache naqashi miniature art with chinar leaves, Persian-inspired floral vines, and finely gilded lacquer details"
            "Warli Tribal Art" -> "rhythmic Maharashtra Warli folk art motifs in warm terracotta ochre and ivory with celebratory harvest circle patterns and festive lamps"
            "Kalamkari Heritage" -> "hand-crafted Andhra Srikalahasti Kalamkari textile art with intricate floral creepers, temple borders, and indigo, madder red, and mustard yellow dyes"
            "Rajasthani Pichwai" -> "opulent Nathdwara Pichwai painting aesthetic with blooming pink lotuses, ornate golden archways, and starlit indigo backdrop"
            "Kerala Temple Mural" -> "traditional Kerala temple mural painting style in panchavarna ochre, vermilion, viridian green, and warm golden shading"
            else -> "refined contemporary Indian festive editorial illustration with rich gradients, clean composition, and metallic gold highlights"
        }

        return "Vibrant Indian festival greeting card illustration for ${festival.defaultName} celebrating ${festival.tradition}, featuring $motifDescriptor, rendered in $styleDescriptor; leave clean, harmonious breathing space near the bottom for greeting card typography; strictly no text, letters, or watermarks embedded inside the artwork."
    }

    /**
     * Builds a rich visual prompt for custom occasions (birthdays, weddings, Griha Pravesh, etc.)
     * or user-chosen decorative motifs.
     */
    fun buildCustomOccasionPrompt(
        occasionTitle: String,
        artStyle: String,
        motifHint: String = ""
    ): String {
        val cleanTitle = occasionTitle.trim().ifBlank { "Indian Celebration" }
        val cleanMotif = motifHint.trim().ifBlank {
            "glowing brass diyas, marigold garlands, sacred lotus blooms, and ornate golden festive borders"
        }
        return "Vibrant Indian celebratory greeting card illustration for $cleanTitle, featuring $cleanMotif, rendered in authentic $artStyle aesthetic; leave clean harmonious breathing space near the bottom for native language greeting text; strictly no text, letters, or watermarks embedded inside the artwork."
    }
}
