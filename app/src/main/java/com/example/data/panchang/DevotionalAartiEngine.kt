package com.example.data.panchang

import com.example.data.holidays.HolidayRecord
import java.util.Calendar

data class DevotionalVerse(
    val indexOneBased: Int,
    val nativeScriptLine: String,
    val transliteration: String,
    val meaning: String,
    val localizedScripts: Map<String, String> = emptyMap()
) {
    /**
     * Resolves the verse text in the user's selected regional script.
     * Supports Devanagari (hi/mr/sa/ne/kok/mai/doi), Odia (or), Bengali/Assamese (bn/as),
     * Gujarati (gu), Tamil (ta), Telugu (te), Kannada (kn), Malayalam (ml), Punjabi (pa),
     * and English/Urdu/other fallback to Devanagari + transliteration shown in UI.
     */
    fun scriptTextFor(languageCode: String): String {
        val code = languageCode.lowercase().trim()
        if (code in setOf("hi", "mr", "sa", "ne", "kok", "mai", "doi")) {
            return nativeScriptLine
        }
        val mapped = when (code) {
            "as" -> localizedScripts["bn"] ?: localizedScripts["as"]
            else -> localizedScripts[code]
        }
        return mapped?.takeIf { it.isNotBlank() } ?: nativeScriptLine
    }
}

data class DevotionalAartiTrack(
    val id: String,
    val title: String,
    val nativeTitle: String,
    val deity: String,
    val categoryLabel: String,
    val recommendedWeekdays: Set<Int>, // 0=Sunday..6=Saturday
    val festivalKeywords: List<String>,
    val droneFrequencyHz: Double,
    val verses: List<DevotionalVerse>
)

/**
 * Curated offline-first Aarti, Chalisa & Mantra Stotra catalog with automatic daily
 * recommendation based on weekday deity and active regional festival, plus multi-script
 * verse rendering across major Indian scripts.
 */
object DevotionalAartiEngine {

    val TRACKS: List<DevotionalAartiTrack> = listOf(
        DevotionalAartiTrack(
            id = "ganesh_aarti",
            title = "Ganesh Aarti · Sukhkarta Dukhharta",
            nativeTitle = "सुखकर्ता दुःखहर्ता वार्ता विघ्नाची",
            deity = "Lord Ganesha",
            categoryLabel = "Morning Aarti",
            recommendedWeekdays = setOf(3), // Wednesday
            festivalKeywords = listOf("ganesh", "chaturthi", "vinayaka", "diwali"),
            droneFrequencyHz = 130.81, // C3
            verses = listOf(
                DevotionalVerse(
                    indexOneBased = 1,
                    nativeScriptLine = "सुखकर्ता दुःखहर्ता वार्ता विघ्नाची । नुरवी पुरवी प्रेम कृपा जयाची ॥",
                    transliteration = "Sukhakarta Dukhaharta Varta Vighnachi, Nuravi Puravi Prema Kripa Jayachi",
                    meaning = "Remover of sorrow and bestower of joy, may Lord Ganesha's grace keep love abundant.",
                    localizedScripts = mapOf(
                        "or" to "ସୁଖକର୍ତ୍ତା ଦୁଃଖହର୍ତ୍ତା ବାର୍ତ୍ତା ବିଘ୍ନାଚୀ । ନୁରବୀ ପୁରବୀ ପ୍ରେମ କୃପା ଜୟାଚୀ ॥",
                        "bn" to "সুখকর্তা দুঃখহর্তা বার্তা বিঘ্নাচী । নুরবী পুরবী প্রেম কৃপা জয়াচী ॥",
                        "gu" to "સુખકર્તા દુઃખહર્તા વાર્તા વિઘ્નાચી । નુરવી પુરવી પ્રેમ કૃપા જયાચી ॥",
                        "ta" to "ஸுககர்த்தா துக்கஹர்த்தா வார்த்தா விக்நாசீ । நுரவீ புரவீ ப்ரேம க்ருபா ஜயாசீ ॥",
                        "te" to "సుఖకర్తా దుఃఖహర్తా వార్తా విఘ్నాచీ । నురవీ పురవీ ప్రేమ కృపా జయాచీ ॥",
                        "kn" to "ಸುಖಕರ್ತಾ ದುಃಖಹರ್ತಾ ವಾರ್ತಾ ವಿಘ್ನಾಚೀ । ನುರವೀ ಪುರವೀ ಪ್ರೇಮ ಕೃಪಾ ಜಯಾಚೀ ॥",
                        "ml" to "സുഖകർത്താ ദുഃഖഹർത്താ വാർത്താ വിഘ്നാചീ । നുരവീ പുരവീ പ്രേമ കൃപാ ജയാചീ ॥",
                        "pa" to "ਸੁਖਕਰਤਾ ਦੁੱਖਹਰਤਾ ਵਾਰਤਾ ਵਿਘਨਾਚੀ । ਨੁਰਵੀ ਪੁਰਵੀ ਪ੍ਰੇਮ ਕ੍ਰਿਪਾ ਜਯਾਚੀ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 2,
                    nativeScriptLine = "सर्वांगी सुन्दर उटी शेंदुराची । कंठी झळके माळ मुक्ताफळांची ॥",
                    transliteration = "Sarvangi Sundara Uti Shendurachi, Kanthi Jhalake Mala Muktaphalanchi",
                    meaning = "Adorned with auspicious vermilion and radiant pearl garlands.",
                    localizedScripts = mapOf(
                        "or" to "ସର୍ବାଙ୍ଗୀ ସୁନ୍ଦର ଉଟୀ ଶେନ୍ଦୁରାଚୀ । କଣ୍ଠୀ ଝଳକେ ମାଳ ମୁକ୍ତାଫଳାଞ୍ଚୀ ॥",
                        "bn" to "সর্বাঙ্গী সুন্দর উটি শেন্দুরাচী । কণ্ঠী ঝলকে মাল মুক্তাফলাঞ্চী ॥",
                        "gu" to "સર્વાંગી સુંદર ઉટી શેંદુરાચી । કંઠી ઝળકે માળ મુક્તાફળાંચી ॥",
                        "ta" to "ஸர்வாங்கீ ஸுந்தர உடீ ஸேந்துராசீ । கண்டீ ஜலகே மாள முக்தாபளாஞ்சீ ॥",
                        "te" to "సర్వాంగీ సుందర ఉటీ శేందురాచీ । కంఠీ ఝళకే మాళ ముక్తాఫళాంచీ ॥",
                        "kn" to "ಸರ್ವಾಂಗೀ ಸುಂದರ ಉಟೀ ಶೇಂದುರಾಚೀ । ಕಂಠೀ ಝಳಕೇ ಮಾಳ ಮುಕ್ತಾಫಳಾಂಚೀ ॥",
                        "ml" to "സർവാംഗീ സുന്ദര ഉടീ ശേന്ദുരാചീ । കണ്ഠീ ഝളകേ മാള മുക്താഫളാഞ്ചീ ॥",
                        "pa" to "ਸਰਵਾਂਗੀ ਸੁੰਦਰ ਉਟੀ ਸ਼ੇਂਦੁਰਾਚੀ । ਕੰਠੀ ਝਲਕੇ ਮਾਲ ਮੁਕਤਾਫਲਾਂਚੀ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 3,
                    nativeScriptLine = "जय देव जय देव जय मंगलमूर्ती । दर्शनमात्रे मन कामना पुरती ॥",
                    transliteration = "Jaya Deva Jaya Deva Jaya Mangalamurti, Darshanamatre Mana Kamana Purati",
                    meaning = "Glory to the auspicious form whose mere darshan fulfills pure heartfelt wishes.",
                    localizedScripts = mapOf(
                        "or" to "ଜୟ ଦେବ ଜୟ ଦେବ ଜୟ ମଙ୍ଗଳମୂର୍ତ୍ତୀ । ଦର୍ଶନମାତ୍ରେ ମନ କାମନା ପୁରତୀ ॥",
                        "bn" to "জয় দেব জয় দেব জয় মঙ্গলমূর্তী । দর্শনমাত্রে মন কামনা পুরতী ॥",
                        "gu" to "જય દેવ જય દેવ જય મંગલમૂર્તી । દર્શનમાત્રે મન કામના પુરતી ॥",
                        "ta" to "ஜய தேவ ஜய தேவ ஜய மங்கலமூர்த்தீ । தர்சநமாத்ரே மந காமநா புரதீ ॥",
                        "te" to "జయ దేవ జయ దేవ జయ మంగళమూర్తీ । దర్శనమాత్రే మన కామనా పురతీ ॥",
                        "kn" to "ಜಯ ದೇವ ಜಯ ದೇವ ಜಯ ಮಂಗಳಮೂರ್ತೀ । ದರ್ಶನಮಾತ್ರೇ ಮನ ಕಾಮನಾ ಪುರತೀ ॥",
                        "ml" to "ജയ ദേവ ജയ ദേവ ജയ മംഗളമൂർത്തീ । ദർശനമാത്രേ മന കാമനാ പുരതീ ॥",
                        "pa" to "ਜਯ ਦੇਵ ਜਯ ਦੇਵ ਜਯ ਮੰਗਲਮੂਰਤੀ । ਦਰਸ਼ਨਮਾਤ੍ਰੇ ਮਨ ਕਾਮਨਾ ਪੁਰਤੀ ॥"
                    )
                )
            )
        ),
        DevotionalAartiTrack(
            id = "hanuman_chalisa_opening",
            title = "Shree Hanuman Chalisa (Core Verses)",
            nativeTitle = "श्री गुरु चरन सरोज रज निज मनु मुकुरु सुधारि",
            deity = "Shree Hanuman Ji",
            categoryLabel = "Chalisa",
            recommendedWeekdays = setOf(2, 6), // Tuesday & Saturday
            festivalKeywords = listOf("hanuman", "ram navami", "navami", "diwali"),
            droneFrequencyHz = 146.83, // D3
            verses = listOf(
                DevotionalVerse(
                    indexOneBased = 1,
                    nativeScriptLine = "श्रीगुरु चरन सरोज रज निज मनु मुकुरु सुधारि । बरनउँ रघुबर बिमल जसु जो दायकु फल चारि ॥",
                    transliteration = "Shri Guru Charana Saroja Raja, Nija Manu Mukuru Sudhari",
                    meaning = "Cleansing the mirror of the mind with the sacred dust of the Guru's lotus feet.",
                    localizedScripts = mapOf(
                        "or" to "ଶ୍ରୀଗୁରୁ ଚରନ ସରୋଜ ରଜ ନିଜ ମନୁ ମୁକୁରୁ ସୁଧାରି । ବରନଉଁ ରଘୁବର ବିମଳ ଜସୁ ଯୋ ଦାୟକୁ ଫଳ ଚାରି ॥",
                        "bn" to "শ্রীগুরু চরন সরোজ রজ নিজ মনু মুকুরু সুধারি । বরনউঁ রঘুবর বিমল জসু জো দায়কু ফল চারি ॥",
                        "gu" to "શ્રીગુરુ ચરન સરોજ રજ નિજ મનુ મુકુરુ સુધારિ । બરનઉં રઘુબર બિમલ જસુ જો દાયકુ ફલ ચારિ ॥",
                        "ta" to "ஸ்ரீகுரு சரந ஸரோஜ ரஜ நிஜ மநு முகுரு ஸுதாரி । பரநஉம் ரகுபர பிமல ஜஸு ஜோ தாயகு பல சாரி ॥",
                        "te" to "శ్రీగురు చరన సరోజ రజ నిజ మను ముకురు సుధారి । బరనఉఁ రఘుబర బిమల జసు జో దాయకు ఫల చారి ॥",
                        "kn" to "ಶ್ರೀಗುರು ಚರನ ಸರೋಜ ರಜ ನಿಜ ಮನು ಮುಕುರು ಸುಧಾರಿ । ಬರನಉಂ ರಘುಬರ ಬಿಮಲ ಜಸು ಜೋ ದಾಯಕು ಫಲ ಚಾರಿ ॥",
                        "ml" to "ശ്രീഗുരു ചരന സരോജ രജ നിജ മനു മുകുരു സുധാരി । ബരനഉം രഘുബര ബിമല ജസു ജോ ദായകു ഫല ചാരി ॥",
                        "pa" to "ਸ਼੍ਰੀਗੁਰੂ ਚਰਨ ਸਰੋਜ ਰਜ ਨਿਜ ਮਨੁ ਮੁਕੁਰੁ ਸੁਧਾਰਿ । ਬਰਨਉਂ ਰਘੁਬਰ ਬਿਮਲ ਜਸੁ ਜੋ ਦਾਯਕੁ ਫਲ ਚਾਰਿ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 2,
                    nativeScriptLine = "जय हनुमान ज्ञान गुन सागर । जय कपीस तिहुँ लोक उजागर ॥",
                    transliteration = "Jaya Hanumana Gyana Guna Sagara, Jaya Kapisa Tihun Loka Ujagara",
                    meaning = "Victory to Hanuman, ocean of wisdom and virtue, illuminator of the three realms.",
                    localizedScripts = mapOf(
                        "or" to "ଜୟ ହନୁମାନ ଜ୍ଞାନ ଗୁଣ ସାଗର । ଜୟ କପୀଶ ତିହୁଁ ଲୋକ ଉଜାଗର ॥",
                        "bn" to "জয় হনুমান জ্ঞান গুন সাগর । জয় কপীস তিহুঁ লোক উজাগর ॥",
                        "gu" to "જય હનુમાન જ્ઞાન ગુન સાગર । જય કપીસ તિહું લોક ઉજાગર ॥",
                        "ta" to "ஜய ஹநுமாந ஜ்ஞாந குந ஸாகர । ஜய கபீஸ திஹும் லோக உஜாகர ॥",
                        "te" to "జయ హనుమాన జ్ఞాన గున సాగర । జయ కపీస తిహుఁ లోక ఉజాగర ॥",
                        "kn" to "ಜಯ ಹನುಮಾನ ಜ್ಞಾನ ಗುನ ಸಾಗರ । ಜಯ ಕಪೀಸ ತಿಹುಂ ಲೋಕ ಉಜಾಗರ ॥",
                        "ml" to "ജയ ഹനുമാന ജ്ഞാന ഗുന സാഗര । ജയ കപീസ തിഹും ലോക ഉജാഗര ॥",
                        "pa" to "ਜਯ ਹਨੁਮਾਨ ਗਿਆਨ ਗੁਨ ਸਾਗਰ । ਜਯ ਕਪੀਸ ਤਿਹੁੰ ਲੋਕ ਉਜਾਗਰ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 3,
                    nativeScriptLine = "बुद्धिहीन तनु जानिके सुमिरौं पवन-कुमार । बल बुधि बिद्या देहु मोहिं हरहु कलेस बिकार ॥",
                    transliteration = "Buddhihina Tanu Janike, Sumirau Pavana-Kumara; Bala Budhi Bidya Dehu Mohin, Harahu Kalesa Bikara",
                    meaning = "Grant strength, clarity, and wisdom, and remove inner distress and turmoil.",
                    localizedScripts = mapOf(
                        "or" to "ବୁଦ୍ଧିହୀନ ତନୁ ଜାନିକେ ସୁମିରୌଂ ପବନ-କୁମାର । ବଳ ବୁଧି ବିଦ୍ୟା ଦେହୁ ମୋହିଂ ହରହୁ କଳେସ ବିକାର ॥",
                        "bn" to "বুদ্ধিহীন তনু জানিকে সুমিরৌঁ পবন-কুমার । বল বুধি বিদ্যা দেহু মোহিং হরহু কলেস বিকার ॥",
                        "gu" to "બુદ્ધિહીન તનુ જાનિકે સુમિરૌં પવન-કુમાર । બલ બુધિ બિદ્યા દેહુ મોહિં હરહુ કલેસ બિકાર ॥",
                        "ta" to "புத்திஹீந தநு ஜாநிகே ஸுமிரௌம் பவந-குமார । பல புதி பித்யா தேஹு மோஹிம் ஹரஹு கலேஸ பிகார ॥",
                        "te" to "బుద్ధిహీన తను జానికె సుమిరౌం పవన-కుమార । బల బుధి బిద్యా దేహు మోహిం హరహు కలేస బికార ॥",
                        "kn" to "ಬುದ್ಧಿಹೀನ ತನು ಜಾನಿಕೆ ಸುಮಿರೌಂ ಪವನ-ಕುಮಾರ । ಬಲ ಬುಧಿ ಬಿದ್ಯಾ ದೇಹು ಮೋಹಿಂ ಹರಹು ಕಲೇಸ ಬಿಕಾರ ॥",
                        "ml" to "ബുദ്ധിഹീന തനു ജാനികെ സുമിരൗം പവന-കുമാര । ബല ബുധി ബിദ്യാ ദേഹു മോഹിം ഹരഹു കലേസ ബികാര ॥",
                        "pa" to "ਬੁੱਧਿਹੀਨ ਤਨੁ ਜਾਨਿਕੇ ਸੁਮਿਰੌਂ ਪਵਨ-ਕੁਮਾਰ । ਬਲ ਬੁਧਿ ਬਿਦਿਆ ਦੇਹੁ ਮੋਹਿੰ ਹਰਹੁ ਕਲੇਸ ਬਿਕਾਰ ॥"
                    )
                )
            )
        ),
        DevotionalAartiTrack(
            id = "jagannath_aarti",
            title = "Shree Jagannath & Vishnu Aarti · Om Jai Jagdish",
            nativeTitle = "ॐ जय जगदीश हरे स्वामी जय जगदीश हरे",
            deity = "Lord Vishnu / Jagannath",
            categoryLabel = "Evening Aarti",
            recommendedWeekdays = setOf(4), // Thursday
            festivalKeywords = listOf("ekadashi", "rath", "jagannath", "janmashtami", "purnima"),
            droneFrequencyHz = 138.59, // C#3
            verses = listOf(
                DevotionalVerse(
                    indexOneBased = 1,
                    nativeScriptLine = "ॐ जय जगदीश हरे स्वामी जय जगदीश हरे । भक्त जनों के संकट क्षण में दूर करे ॥",
                    transliteration = "Om Jaya Jagadisha Hare, Swami Jaya Jagadisha Hare; Bhakta Janon Ke Sankata Kshana Mein Dura Kare",
                    meaning = "Glory to the Lord of the Universe, who dispels devotees' hardships in an instant.",
                    localizedScripts = mapOf(
                        "or" to "ଓଁ ଜୟ ଜଗଦୀଶ ହରେ ସ୍ୱାମୀ ଜୟ ଜଗଦୀଶ ହରେ । ଭକ୍ତ ଜନଙ୍କ ସଙ୍କଟ କ୍ଷଣରେ ଦୂର କରେ ॥",
                        "bn" to "ওঁ জয় জগদীশ হরে স্বামী জয় জগদীশ হরে । ভক্ত জনের সঙ্কট ক্ষণে দূর করে ॥",
                        "gu" to "ૐ જય જગદીશ હરે સ્વામી જય જગદીશ હરે । ભક્ત જનોં કે સંકટ ક્ષણ મેં દૂર કરે ॥",
                        "ta" to "ஓம் ஜய ஜகதீச ஹரே ஸ்வாமி ஜய ஜகதீச ஹரே । பக்த ஜநோங்க கே ஸங்கட க்ஷண மேம் தூர கரே ॥",
                        "te" to "ఓం జయ జగదీశ హరే స్వామీ జయ జగదీశ హరే । భక్త జనుల సంకటము క్షణములో దూరము చేయును ॥",
                        "kn" to "ಓಂ ಜಯ ಜಗದೀಶ ಹರೇ ಸ್ವಾಮೀ ಜಯ ಜಗದೀಶ ಹರೇ । ಭಕ್ತ ಜನರ ಸಂಕಟ ಕ್ಷಣದಲಿ ದೂರ ಮಾಡುವೆ ॥",
                        "ml" to "ഓം ജയ ജഗദീശ ഹരേ സ്വാമീ ജയ ജഗദീശ ഹരേ । ഭക്ത ജനങ്ങളുടെ സങ്കടം ക്ഷണത്തിൽ ദൂരീകരിക്കും ॥",
                        "pa" to "ੴ ਜਯ ਜਗਦੀਸ਼ ਹਰੇ ਸੁਆਮੀ ਜਯ ਜਗਦੀਸ਼ ਹਰੇ । ਭਗਤ ਜਨਾਂ ਦੇ ਸੰਕਟ ਛਿਨ ਵਿੱਚ ਦੂਰ ਕਰੇ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 2,
                    nativeScriptLine = "जो ध्यावे फल पावे दुःख बिनसे मन का । सुख सम्पति घर आवे कष्ट मिटे तन का ॥",
                    transliteration = "Jo Dhyave Phala Pave, Dukh Binase Mana Ka; Sukha Sampati Ghara Aave, Kashta Mite Tana Ka",
                    meaning = "Whoever meditates with sincerity finds inner peace and household harmony.",
                    localizedScripts = mapOf(
                        "or" to "ଯେ ଧ୍ୟାଏ ଫଳ ପାଏ ଦୁଃଖ ବିନଶେ ମନର । ସୁଖ ସମ୍ପତ୍ତି ଘରେ ଆସେ କଷ୍ଟ ମିଟେ ତନୁର ॥",
                        "bn" to "যে ধ্যায়ে ফল পায়ে দুঃখ বিনাশে মনের । সুখ সম্পত্তি ঘরে আসে কষ্ট মেটে তনুর ॥",
                        "gu" to "જો ધ્યાવે ફળ પાવે દુઃખ બિનસે મન કા । સુખ સંપતિ ઘર આવે કષ્ટ મિટે તન કા ॥",
                        "ta" to "ஜோ த்யாவே பல பாவே துக்க பிநஸே மந கா । ஸுக ஸம்பதி கர ஆவே கஷ்ட மிடே தந கா ॥",
                        "te" to "జో ధ్యావే ఫల పావే దుఃఖ బినసే మన కా । సుఖ సంపతి ఘర ఆవే కష్ట మిటే తన కా ॥",
                        "kn" to "ಜೋ ಧ್ಯಾವೇ ಫಲ ಪಾವೇ ದುಃಖ ಬಿನಸೇ ಮನ ಕಾ । ಸುಖ ಸಂಪತಿ ಘರ ಆವೇ ಕಷ್ಟ ಮಿಟೇ ತನ ಕಾ ॥",
                        "ml" to "ജോ ധ്യാവേ ഫല പാവേ ദുഃഖ ബിനസേ മന കാ । സുഖ സമ്പതി ഘര ആവേ കഷ്ട മിടേ തന കാ ॥",
                        "pa" to "ਜੋ ਧਿਆਵੇ ਫਲ ਪਾਵੇ ਦੁੱਖ ਬਿਨਸੇ ਮਨ ਕਾ । ਸੁਖ ਸੰਪਤਿ ਘਰ ਆਵੇ ਕਸ਼ਟ ਮਿਟੇ ਤਨ ਕਾ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 3,
                    nativeScriptLine = "तुम करुणा के सागर तुम पालनकर्ता । मैं मूरख खलकामी कृपा करो भर्ता ॥",
                    transliteration = "Tuma Karuna Ke Sagara Tuma Palanakarta, Mai Murakha Khalakami Kripa Karo Bharta",
                    meaning = "O Ocean of Compassion and Sustainer of all, shower Your grace upon us.",
                    localizedScripts = mapOf(
                        "or" to "ତୁମେ କରୁଣାର ସାଗର ତୁମେ ପାଳନକର୍ତ୍ତା । କୃପା କର ପ୍ରଭୁ ଜଗନ୍ନାଥ ଆମ ପାଳନହର୍ତ୍ତା ॥",
                        "bn" to "তুমি করুণার সাগর তুমি পালনকর্তা । কৃপা করো প্রভু মোদের ত্রাণকর্তা ॥",
                        "gu" to "તુમ કરુણા કે સાગર તુમ પાલનકર્તા । મૈં મૂરખ ખલકામી કૃપા કરો ભર્તા ॥",
                        "ta" to "தும் கருணா கே ஸாகர தும் பாலநகர்த்தா । க்ருபா கரோ பர்தா ॥",
                        "te" to "తుమ కరుణా కే సాగర తుమ పాలనకర్తా । కృపా కరో భర్తా ॥",
                        "kn" to "ತುಮ ಕರುಣಾ ಕೇ ಸಾಗರ ತುಮ ಪಾಲನಕರ್ತಾ । ಕೃಪಾ ಕರೋ ಭರ್ತಾ ॥",
                        "ml" to "തുമ കരുണാ കേ സാഗര തുമ പാലനകർത്താ । കൃപാ കരോ ഭർത്താ ॥",
                        "pa" to "ਤੁਮ ਕਰੁਣਾ ਕੇ ਸਾਗਰ ਤੁਮ ਪਾਲਨਕਰਤਾ । ਕ੍ਰਿਪਾ ਕਰੋ ਭਰਤਾ ॥"
                    )
                )
            )
        ),
        DevotionalAartiTrack(
            id = "durga_aarti",
            title = "Maa Durga Aarti · Ambe Tu Hai Jagdambe",
            nativeTitle = "अम्बे तू है जगदम्बे काली जय दुर्गे खप्पर वाली",
            deity = "Maa Durga / Mahalakshmi",
            categoryLabel = "Shakti Aarti",
            recommendedWeekdays = setOf(5), // Friday
            festivalKeywords = listOf("durga", "navratri", "dussehra", "lakshmi", "kali", "saraswati"),
            droneFrequencyHz = 164.81, // E3
            verses = listOf(
                DevotionalVerse(
                    indexOneBased = 1,
                    nativeScriptLine = "अम्बे तू है जगदम्बे काली, जय दुर्गे खप्पर वाली । तेरे ही गुण गाये भारती, ओ मैया हम सब उतारें तेरी आरती ॥",
                    transliteration = "Ambe Tu Hai Jagadambe Kali, Jaya Durge Khappara Wali; Tere Hi Guna Gaye Bharati",
                    meaning = "Salutation to Mother Jagadamba, protector of righteousness; we offer Aarti to You.",
                    localizedScripts = mapOf(
                        "or" to "ଅମ୍ବେ ତୁ ହେ ଜଗଦମ୍ବେ କାଳୀ, ଜୟ ଦୁର୍ଗେ ଖପ୍ପର ବାଳୀ । ତୋହରି ଗୁଣ ଗାଏ ଭାରତୀ, ହେ ମାଆ ଆମେ ସବୁ ଉତାରୁ ତୋ ଆରତୀ ॥",
                        "bn" to "অম্বে তু হ্যায় জগদম্বে কালী, জয় দুর্গে খপ্পর ওয়ালী । তেরেই গুণ গায় ভারতী, ও মૈয়া আমরা সবাই করি তোমার আরতি ॥",
                        "gu" to "અંબે તુ હૈ જગદંબે કાલી, જય દુર્ગે ખપ્પર વાલી । તેરે હી ગુણ ગાયે ભારતી, ઓ મૈયા હમ સબ ઉતારેં તેરી આરતી ॥",
                        "ta" to "அம்பே தூ ஹை ஜகதம்பே காளீ, ஜய துர்கே கப்பர வாளீ । தேரே ஹீ குண காயே பாரதீ, ஓ மைய்யா ஹம் ஸப் உதாரேம் தேரீ ஆரதீ ॥",
                        "te" to "అంబే తూ హై జగదంబే కాళీ, జయ దుర్గే ఖప్పర వాలీ । తేరే హీ గుణ గాయే భారతీ, ఓ మైయా హమ సబ ఉతారేం తేరీ ఆరతీ ॥",
                        "kn" to "ಅಂಬೇ ತೂ ಹೈ ಜಗದಂಬೇ ಕಾಳೀ, ಜಯ ದುರ್ಗೇ ಖಪ್ಪರ ವಾಲೀ । ತೇರೇ ಹೀ ಗುಣ ಗಾಯೇ ಭಾರತೀ, ಓ ಮೈಯಾ ಹಮ ಸಬ ಉತಾರೇಂ ತೇರೀ ಆರತೀ ॥",
                        "ml" to "അംബേ തൂ ഹൈ ജഗദംബേ കാളീ, ജയ ദുർഗേ ഖപ്പര വാലീ । തേരേ ഹീ ഗുണ ഗായേ ഭാരതീ, ഓ മൈയാ ഹമ സബ ഉതാരേം തേരീ ആരതീ ॥",
                        "pa" to "ਅੰਬੇ ਤੂ ਹੈ ਜਗਦੰਬੇ ਕਾਲੀ, ਜਯ ਦੁਰਗੇ ਖੱਪਰ ਵਾਲੀ । ਤੇਰੇ ਹੀ ਗੁਣ ਗਾਏ ਭਾਰਤੀ, ਓ ਮਈਆ ਅਸੀਂ ਸਭ ਉਤਾਰੀਏ ਤੇਰੀ ਆਰਤੀ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 2,
                    nativeScriptLine = "तेरे भक्त जनों पर माता भीड़ पड़ी है भारी । दानव दल पर टूट पड़ो माँ करके सिंह सवारी ॥",
                    transliteration = "Tere Bhakta Janon Para Mata Bhid Padi Hai Bhari",
                    meaning = "Protect devotees from fear and adversity with fearless maternal grace.",
                    localizedScripts = mapOf(
                        "or" to "ତୋ ଭକ୍ତ ଜନଙ୍କ ଉପରେ ମାତା ସଙ୍କଟ ପଡ଼ିଛି ଭାରି । ସିଂହ ସବାରୀ କରି ମାଆ ଦୁର୍ଗେ କର ଆମ ରକ୍ଷାକାରୀ ॥",
                        "bn" to "তোর ভক্ত জনে মাতা সংকট পড়েছে ভারী । সিংহ সওয়ারী হয়ে মা দুর্গে করিস রক্ষা আমাদেরি ॥",
                        "gu" to "તેરે ભક્ત જનોં પર માતા ભીડ પડી હૈ ભારી । દાનવ દલ પર ટૂટ પડો માઁ કરકે સિંહ સવારી ॥",
                        "ta" to "தேரே பக்த ஜநோம் பர மாதா பீட படீ ஹை பாரீ । ஸிம்ஹ ஸவாரீ மாதா கரோ ரக்ஷா ॥",
                        "te" to "తేరే భక్త జనోం పర మాతా భీడ పడీ హై భారీ । దానవ దల పర టూట పడో మాఁ కరకే సింహ సవారీ ॥",
                        "kn" to "ತೇರೇ ಭಕ್ತ ಜನೋಂ ಪರ ಮಾತಾ ಭೀಡ ಪಡೀ ಹೈ ಭಾರೀ । ದಾನವ ದಲ ಪರ ಟೂಟ ಪಡೋ ಮಾಂ ಕರಕೇ ಸಿಂಹ ಸವಾರೀ ॥",
                        "ml" to "തേരേ ഭക്ത ജനോം പര മാതാ ഭീഡ പഡീ ഹൈ ഭാരീ । സിംഹ സവാരീ കരകേ മാതാ രക്ഷാ കരോ ॥",
                        "pa" to "ਤੇਰੇ ਭਗਤ ਜਨਾਂ ਉੱਤੇ ਮਾਤਾ ਭੀੜ ਪਈ ਹੈ ਭਾਰੀ । ਦਾਨਵ ਦਲ ਤੇ ਟੁੱਟ ਪਵੋ ਮਾਂ ਕਰਕੇ ਸਿੰਘ ਸਵਾਰੀ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 3,
                    nativeScriptLine = "माँ बेटे का है इस जग में बड़ा ही निर्मल नाता । पूत कपूत सुने है पर न माता सुनी कुमाता ॥",
                    transliteration = "Maa Bete Ka Hai Is Jaga Mein Bada Hi Nirmala Nata",
                    meaning = "Purest is the bond between Mother Divine and her children.",
                    localizedScripts = mapOf(
                        "or" to "ମାଆ ପୁଅର ଏ ଜଗତରେ ଅତି ନିର୍ମଳ ନାଆଁ । ପୁତ୍ର କୁପୁତ୍ର ହୁଏ କିନ୍ତୁ ମାତା ନ ହୁଏ କୁମାତା ॥",
                        "bn" to "মা ও সন্তানের এই জগতে বড়ই নির্মল নাता । কুপুত্র যদি বা হয় কখনো, কুমাতা হয় না কভু মাতা ॥",
                        "gu" to "માઁ બેટે કા હૈ ઇસ જગ મેં બડા હી નિર્મલ નાતા । પૂત કપૂત સુને હૈ પર ન માતા સુની કુમાતા ॥",
                        "ta" to "தாய் சேய் உறவு இவ்வுலகில் மிகத் தூயது । தாயின் கருணை என்றும் குறையாது ॥",
                        "te" to "మాఁ బేటే కా హై ఇస జగ మేం బడా హీ నిర్మల నాతా । పూత కపూత సునే హై పర న మాతా సునీ కుమాతా ॥",
                        "kn" to "ಮಾಂ ಬೇಟೇ ಕಾ ಹೈ ಇಸ ಜಗ ಮೇಂ ಬಡಾ ಹೀ ನಿರ್ಮಲ ನಾತಾ । ಪೂತ ಕಪೂತ ಸುನೇ ಹೈ ಪರ ನ ಮಾತಾ ಸುನೀ ಕುಮಾತಾ ॥",
                        "ml" to "മാതാ പുത്ര ബന്ധം ഈ ലോകത്തിൽ ഏറ്റവും നിർമ്മലമാണ് ॥",
                        "pa" to "ਮਾਂ ਪੁੱਤਰ ਦਾ ਇਸ ਜੱਗ ਵਿੱਚ ਬੜਾ ਹੀ ਨਿਰਮਲ ਨਾਤਾ । ਪੁੱਤ ਕਪੁੱਤ ਸੁਣੇ ਨੇ ਪਰ ਨਾ ਮਾਤਾ ਸੁਣੀ ਕੁਮਾਤਾ ॥"
                    )
                )
            )
        ),
        DevotionalAartiTrack(
            id = "shiva_aarti",
            title = "Shiva Stuti · Karpur Gauram & Om Namah Shivaya",
            nativeTitle = "कर्पूरगौरं करुणावतारं संसारसारं भुजगेन्द्रहारम्",
            deity = "Lord Shiva",
            categoryLabel = "Stotra",
            recommendedWeekdays = setOf(1), // Monday
            festivalKeywords = listOf("shivaratri", "pradosh", "shravan", "somvar"),
            droneFrequencyHz = 123.47, // B2
            verses = listOf(
                DevotionalVerse(
                    indexOneBased = 1,
                    nativeScriptLine = "कर्पूरगौरं करुणावतारं संसारसारं भुजगेन्द्रहारम् । सदा वसन्तं हृदयारविन्दे भवं भवानीसहितं नमामि ॥",
                    transliteration = "Karpuragauram Karunavataram Sansarasaram Bhujagendraharaam",
                    meaning = "I bow to Lord Shiva, pure as camphor and embodiment of compassion, dwelling in the lotus of the heart.",
                    localizedScripts = mapOf(
                        "or" to "କର୍ପୂରଗୌରଂ କରୁଣାବତାରଂ ସଂସାରସାରଂ ଭୁଜଗେନ୍ଦ୍ରହାରମ୍ । ସଦା ବସନ୍ତଂ ହୃଦୟାରବିନ୍ଦେ ଭବଂ ଭବାନୀସହିତଂ ନମାମି ॥",
                        "bn" to "কর্পূরগৌরং করুণাবতারং সংসারসারং ভুজগেন্দ্রহারম্ । সদা বসন্তং হৃদয়ারবিন্দে ভবং ভবানীসহিতং নমামি ॥",
                        "gu" to "કર્પૂરગૌરં કરુણાવતારં સંસારસારં ભુજગેન્દ્રહારમ્ । સદા વસન્તં હૃદયારવિન્દે ભવં ભવાનીસહિતં નમામિ ॥",
                        "ta" to "கர்பூரகௌரம் கருணாவதாரம் ஸம்ஸாரஸாரம் புஜகேந்த்ரஹாரம் । ஸதா வஸந்தம் ஹ்ருதயாரவிந்தே பவம் பவாநீஸஹிதம் நமாமி ॥",
                        "te" to "కర్పూర గౌరం కరుణావతారం సంసారసారం భుజగేంద్రహారమ్ । సదా వసంతం హృదయారవిందే భవం భవానీసహితం నమామి ॥",
                        "kn" to "ಕರ್ಪೂರಗೌರಂ ಕರುಣಾವತಾರಂ ಸಂಸಾರಸಾರಂ ಭುಜಗೇಂದ್ರಹಾರಮ್ । ಸದಾ ವಸಂತಂ ಹೃದಯಾರವಿಂದೇ ಭವಂ ಭವಾನೀಸಹಿತಂ ನಮಾಮಿ ॥",
                        "ml" to "കർപ്പൂരഗൗരം കരുണാവതാരം സംസാരസാരം ഭുജഗേന്ദ്രഹാരം । സദാ വസന്തം ഹൃദയാരവിന്ദേ ഭവം ഭവാനീസഹിതം നമാമി ॥",
                        "pa" to "ਕਰਪੂਰਗੌਰੰ ਕਰੁਣਾਵਤਾਰੰ ਸੰਸਾਰਸਾਰੰ ਭੁਜਗੇਂਦ੍ਰਹਾਰਮ੍ । ਸਦਾ ਵਸੰਤੰ ਹ੍ਰਿਦਯਾਰਵਿੰਦੇ ਭਵੰ ਭਵਾਨੀਸਹਿਤੰ ਨਮਾਮਿ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 2,
                    nativeScriptLine = "ॐ नमः शिवाय शान्तं शाश्वतम् अप्रमेयम् । सर्वमंगलमांगल्ये शिवे सर्वार्थसाधिके ॥",
                    transliteration = "Om Namah Shivaya Shantam Shashvatam Aprameyam",
                    meaning = "Salutations to the serene, eternal, boundless Shiva-Shakti presence.",
                    localizedScripts = mapOf(
                        "or" to "ଓଁ ନମଃ ଶିବାୟ ଶାନ୍ତଂ ଶାଶ୍ୱତମ୍ ଅପ୍ରମେୟମ୍ । ସର୍ବମଙ୍ଗଳମାଙ୍ଗଲ୍ୟେ ଶିବେ ସର୍ବାର୍ଥସାଧିକେ ॥",
                        "bn" to "ওঁ নমঃ শিবায় শান্তং শাশ্বতম্ অপ্রমেয়ম্ । সর্বমঙ্গলমাঙ্গল্যে শিবে সর্বার্থসাধিকে ॥",
                        "gu" to "ૐ નમઃ શિવાય શાન્તં શાશ્વતમ્ અપ્રમેયમ્ । સર્વમંગલમાંગલ્યે શિવે સર્વાર્થસાધિકે ॥",
                        "ta" to "ஓம் நமஃ சிவாய சாந்தம் சாச்வதம் அப்ரமேயம் । ஸர்வமங்கலமாங்கல்யே சிவே ஸர்வார்த்தஸாதிகே ॥",
                        "te" to "ఓం నమః శివాయ శాంతం శాశ్వతమ్ అప్రమేయమ్ । సర్వమంగళమాంగళ్యే శివే సర్వార్థసాధికే ॥",
                        "kn" to "ಓಂ ನಮಃ ಶಿವಾಯ ಶಾಂತಂ ಶಾಶ್ವತಮ್ ಅಪ್ರಮೇಯಮ್ । ಸರ್ವಮಂಗಳಮಾಂಗಲ್ಯೇ ಶಿವೇ ಸರ್ವಾರ್ಥಸಾಧಿಕೇ ॥",
                        "ml" to "ഓം നമഃ ശിവായ ശാന്തം ശാശ്വതം അപ്രമേയം । സർവ്വമംഗളമാംഗല്യേ ശിവേ സർവ്വാർത്ഥസാധികേ ॥",
                        "pa" to "ੴ ਨਮਃ ਸ਼ਿਵਾਯ ਸ਼ਾਂਤੰ ਸ਼ਾਸ਼ਵਤਮ੍ ਅਪ੍ਰਮੇਯਮ੍ । ਸਰਵਮੰਗਲਮਾਂਗਲਯੇ ਸ਼ਿਵੇ ਸਰਵਾਰਥਸਾਧਿਕੇ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 3,
                    nativeScriptLine = "ॐ त्र्यम्बकं यजामहे सुगन्धिं पुष्टिवर्धनम् । उर्वारुकमिव बन्धनान्मृत्योर्मुक्षीय मामृतात् ॥",
                    transliteration = "Om Tryambakam Yajamahe Sugandhim Pushtivardhanam",
                    meaning = "May we be nourished in vitality, fearlessness, and spiritual liberation.",
                    localizedScripts = mapOf(
                        "or" to "ଓଁ ତ୍ର୍ୟମ୍ବକଂ ଯଜାମହେ ସୁଗନ୍ଧିଂ ପୁଷ୍ଟିବର୍ଦ୍ଧନମ୍ । ଉର୍ବାରୁକମିବ ବନ୍ଧନାନ୍ମୃତ୍ୟୋର୍ମୁକ୍ଷୀୟ ମାମୃତାତ୍ ॥",
                        "bn" to "ওঁ ত্র্যম্বকং যজামহে সুগন্ধিং পুষ্টিবর্ধনম্ । উর্বারুকমিব বন্ধনান্মৃত্যোর্মুক্ষীয় মামৃতাৎ ॥",
                        "gu" to "ૐ ત્ર્યમ્બકં યજામહે સુગન્ધિં પુષ્ટિવર્ધનમ્ । ઉર્વારુકમિવ બન્ધનાન્મૃત્યોર્મુક્ષીય મામૃતાત્ ॥",
                        "ta" to "ஓம் த்ர்யம்பகம் யஜாமஹே ஸுகந்திம் புஷ்டிவர்தநம் । உர்வாருகமிவ பந்தநாந்ம்ருத்யோர்முக்ஷீய மாம்ருதாத் ॥",
                        "te" to "ఓం త్ర్యంబకం యజామహే సుగంధిం పుష్టివర్ధనమ్ । ఉర్వారుకమివ బంధనాన్మృత్యోర్ముక్షీయ మామృతాత్ ॥",
                        "kn" to "ಓಂ ತ್ರ್ಯಂಬಕಂ ಯಜಾಮಹೇ ಸುಗಂಧಿಂ ಪುಷ್ಟಿವರ್ಧನಮ್ । ಉರ್ವಾರುಕಮಿವ ಬಂಧನಾನ್ಮೃತ್ಯೋರ್ಮುಕ್ಷೀಯ ಮಾಮೃತಾತ್ ॥",
                        "ml" to "ഓം ത്ര്യംബകം യജാമഹേ സുഗന്ധിം പുഷ്ടിവർദ്ധനം । ഉർവ്വാരുകമിവ ബന്ധനാന്മൃത്യോർമുക്ഷീയ മാമൃതാത് ॥",
                        "pa" to "ੴ ਤ੍ਰ੍ਯੰਬਕੰ ਯਜਾਮਹੇ ਸੁਗੰਧਿੰ ਪੁਸ਼ਟਿਵਰਧਨਮ੍ । ਉਰਵਾਰੁਕਮਿਵ ਬੰਧਨਾਨ੍ਮ੍ਰਿਤ੍ਯੋਰ੍ਮੁਕ੍ਸ਼ੀਯ ਮਾਮ੍ਰਿਤਾਤ੍ ॥"
                    )
                )
            )
        ),
        DevotionalAartiTrack(
            id = "surya_gayatri",
            title = "Surya Arghya & Gayatri Mahamantra",
            nativeTitle = "ॐ भूर्भुवः स्वः तत्सवितुर्वरेण्यम्",
            deity = "Surya Deva & Maa Gayatri",
            categoryLabel = "Sunrise Prayer",
            recommendedWeekdays = setOf(0), // Sunday
            festivalKeywords = listOf("makar", "pongal", "chhath", "surya", "rath saptami"),
            droneFrequencyHz = 130.81, // C3
            verses = listOf(
                DevotionalVerse(
                    indexOneBased = 1,
                    nativeScriptLine = "आदिदेव नमस्तुभ्यं प्रसीद मम भास्कर । दिवाकर नमस्तुभ्यं प्रभाकर नमोऽस्तुते ॥",
                    transliteration = "Adideva Namastubhyam Prasida Mama Bhaskara, Divakara Namastubhyam Prabhakara Namostute",
                    meaning = "Salutations to the radiant Sun, source of light, warmth, and daily rhythm.",
                    localizedScripts = mapOf(
                        "or" to "ଆଦିଦେବ ନମସ୍ତୁଭ୍ୟଂ ପ୍ରସୀଦ ମମ ଭାସ୍କର । ଦିବାକର ନମସ୍ତୁଭ୍ୟଂ ପ୍ରଭାକର ନମୋଽସ୍ତୁତେ ॥",
                        "bn" to "আদিদেব নমস্তুভ্যং প্রসীদ মম ভাস্কর । দিবাকর নমস্তুভ্যং প্রভাকর নমোঽস্তুতে ॥",
                        "gu" to "આદિદેવ નમસ્તુભ્યં પ્રસીદ મમ ભાસ્કર । દિવાકર નમસ્તુભ્યં પ્રભાકર નમોઽસ્તુતે ॥",
                        "ta" to "ஆதிதேவ நமஸ்துப்யம் ப்ரஸீத மம பாஸ்கர । திவாகர நமஸ்துப்யம் ப்ரபாகர நமோஸ்துதே ॥",
                        "te" to "ఆదిదేవ నమస్తుభ్యం ప్రసీద మమ భాస్కర । దివాకర నమస్తుభ్యం ప్రభాకర నమోఽస్తుతే ॥",
                        "kn" to "ಆದಿದೇವ ನಮಸ್ತುಭ್ಯಂ ಪ್ರಸೀದ ಮಮ ಭಾಸ್ಕರ । ದಿವಾಕರ ನಮಸ್ತುಭ್ಯಂ ಪ್ರಭಾಕರ ನಮೋಽಸ್ತುತೇ ॥",
                        "ml" to "ആദിദേവ നമസ്തുഭ്യം പ്രസീദ മമ ഭാസ്കര । ദിവാകര നമസ്തുഭ്യം പ്രഭാകര നമോഽസ്തുതേ ॥",
                        "pa" to "ਆਦਿਦੇਵ ਨਮਸਤੁਭ੍ਯੰ ਪ੍ਰਸੀਦ ਮਮ ਭਾਸਕਰ । ਦਿਵਾਕਰ ਨਮਸਤੁਭ੍ਯੰ ਪ੍ਰਭਾਕਰ ਨਮੋਸਤੁਤੇ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 2,
                    nativeScriptLine = "ॐ भूर्भुवः स्वः तत्सवितुर्वरेण्यं भर्गो देवस्य धीमहि धियो यो नः प्रचोदयात् ॥",
                    transliteration = "Om Bhur Bhuvah Svah Tat Savitur Varenyam Bhargo Devasya Dhimahi Dhiyo Yo Nah Prachodayat",
                    meaning = "We meditate upon the divine radiance of Savitur; may it illuminate our intellect.",
                    localizedScripts = mapOf(
                        "or" to "ଓଁ ଭୂର୍ଭୁବଃ ସ୍ୱଃ ତତ୍ସବିତୁର୍ବରେଣ୍ୟଂ ଭର୍ଗୋ ଦେବସ୍ୟ ଧୀମହି ଧିୟୋ ଯୋ ନଃ ପ୍ରଚୋଦୟାତ୍ ॥",
                        "bn" to "ওঁ ভূর্ভুবঃ স্বঃ তৎসবিতুর্বরেণ্যং ভর্গো দেবস্য ধীমহি ধিয়ো যো নঃ প্রচোদয়াৎ ॥",
                        "gu" to "ૐ ભૂર્ભુવઃ સ્વઃ તત્સવિતુર્વરેણ્યં ભર્ગો દેવસ્ય ધીમહિ ધિયો યો નઃ પ્રચોદયાત્ ॥",
                        "ta" to "ஓம் பூர் புவஃ ஸ்வஃ தத்ஸவிதுர்வரேண்யம் பர்கோ தேவஸ்ய தீமஹி தியோ யோ நஃ ப்ரசோதயாத் ॥",
                        "te" to "ఓం భూర్భువః స్వః తత్సవితుర్వరేణ్యం భర్గో దేవస్య ధీమహి ధియో యో నః ప్రచోదయాత్ ॥",
                        "kn" to "ಓಂ ಭೂರ್ಭುವಃ ಸ್ವಃ ತತ್ಸವಿತುರ್ವರೇಣ್ಯಂ ಭರ್ಗೋ ದೇವಸ್ಯ ಧೀಮಹಿ ಧಿಯೋ ಯೋ ನಃ ಪ್ರಚೋದಯಾತ್ ॥",
                        "ml" to "ഓം ഭൂർഭുവഃ സ്വഃ തത്സവിതുർവരേണ്യം ഭർഗോ ദേവസ്യ ധീമഹി ധിയോ യോ നഃ പ്രചോദയാത് ॥",
                        "pa" to "ੴ ਭੂਰਭੁਵਃ ਸ੍ਵਃ ਤਤ੍ਸਵਿਤੁਰ੍ਵਰੇਣ੍ਯੰ ਭਰ੍ਗੋ ਦੇਵਸ੍ਯ ਧੀਮਹਿ ਧਿਯੋ ਯੋ ਨਃ ਪ੍ਰਚੋਦਯਾਤ੍ ॥"
                    )
                ),
                DevotionalVerse(
                    indexOneBased = 3,
                    nativeScriptLine = "ॐ सर्वे भवन्तु सुखिनः सर्वे सन्तु निरामयाः । सर्वे भद्राणि पश्यन्तु मा कश्चिद्दुःखभाग्भवेत् ॥",
                    transliteration = "Om Sarve Bhavantu Sukhinah Sarve Santu Niramayah",
                    meaning = "May all beings everywhere live in peace, health, and auspicious harmony.",
                    localizedScripts = mapOf(
                        "or" to "ଓଁ ସର୍ବେ ଭବନ୍ତୁ ସୁଖିନଃ ସର୍ବେ ସନ୍ତୁ ନିରାମୟାଃ । ସର୍ବେ ଭଦ୍ରାଣି ପଶ୍ୟନ୍ତୁ ମା କଶ୍ଚିଦ୍ଦୁଃଖଭାଗ୍ଭବେତ୍ ॥",
                        "bn" to "ওঁ সর্বে ভবন্তু সুখিনঃ সর্বে সন্তু নিরাময়াঃ । সর্বে ভদ্রাণি পশ্যন্তু মা কশ্চিদ্দুঃখভাগ্ভবেৎ ॥",
                        "gu" to "ૐ સર્વે ભવન્તુ સુખિનઃ સર્વે સન્તુ નિરામયાઃ । સર્વે ભદ્રાણિ પશ્યન્તુ મા કશ્ચિદ્દુઃખભાગ્ભવેત્ ॥",
                        "ta" to "ஓம் ஸர்வே பவந்து ஸுகிநஃ ஸர்வே ஸந்து நிராமயாஃ । ஸர்வே பத்ராணி பச்யந்து மா கச்சித்துஃகபாக்பவேத் ॥",
                        "te" to "ఓం సర్వే భవంతు సుఖినః సర్వే సంతు నిరామయాః । సర్వే భద్రాణి పశ్యంతు మా కశ్చిద్దుఃఖభాగ్భవేత్ ॥",
                        "kn" to "ಓಂ ಸರ್ವೇ ಭವಂತು ಸುಖಿನಃ ಸರ್ವೇ ಸಂತು ನಿರಾಮಯಾಃ । ಸರ್ವೇ ಭದ್ರಾಣಿ ಪಶ್ಯಂತು ಮಾ ಕಶ್ಚಿದ್ದುಃಖಭಾಗ್ಭವೇತ್ ॥",
                        "ml" to "ഓം സർവേ ഭവന്തു സുഖിനഃ സർവേ സന്തു നിരാമയാഃ । സർവേ ഭദ്രാണി പശ്യന്തു മാ കശ്ചിദ്ദുഃഖഭാഗ്ഭവേത് ॥",
                        "pa" to "ੴ ਸਰਵੇ ਭਵੰਤੁ ਸੁਖਿਨਃ ਸਰਵੇ ਸੰਤੁ ਨਿਰਾਮਯਾਃ । ਸਰਵੇ ਭਦ੍ਰਾਣਿ ਪਸ਼੍ਯੰਤੁ ਮਾ ਕਸ਼੍ਚਿਦ੍ਦੁਃਖਭਾਗ੍ਭਵੇਤ੍ ॥"
                    )
                )
            )
        )
    )

    fun recommendedTrackForDate(
        year: Int,
        monthOneBased: Int,
        day: Int,
        todayHolidays: List<HolidayRecord> = emptyList()
    ): DevotionalAartiTrack {
        val joined = todayHolidays.joinToString(" ") {
            "${it.defaultName} ${it.description}"
        }.lowercase()

        if (joined.isNotBlank()) {
            val festMatch = TRACKS.firstOrNull { track ->
                track.festivalKeywords.any { kw -> joined.contains(kw) }
            }
            if (festMatch != null) return festMatch
        }

        val cal = Calendar.getInstance().apply { set(year, monthOneBased - 1, day) }
        val weekdayZeroSun = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        return TRACKS.firstOrNull { weekdayZeroSun in it.recommendedWeekdays } ?: TRACKS.first()
    }

    fun trackById(id: String?): DevotionalAartiTrack =
        TRACKS.firstOrNull { it.id == id } ?: TRACKS.first()
}
