package com.example.data.panchang

import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.PanchangInfo
import java.util.Calendar

enum class StotraCategory(val id: String, val label: String) {
    ALL("all", "All Mantras & Stotras"),
    SOLAR_STOTRA("solar", "Solar · Aditya Hrudayam"),
    CHALISA("chalisa", "Hanuman Chalisa"),
    VEDIC_MANTRA("mantra", "Vedic Mantras"),
    SHAKTI_VISHNU_SHIVA("deity_hymn", "Vishnu · Devi · Shiva")
}

data class StotraVerse(
    val indexOneBased: Int,
    val label: String, // e.g., "Shloka 1", "Doha 1", "Chaupai 4"
    val sanskritDevanagari: String,
    val iastTransliteration: String,
    val englishTranslation: String,
    val keyWordsNote: String,
    val localizedScripts: Map<String, String> = emptyMap()
) {
    fun scriptForLanguage(languageCode: String): String {
        val code = languageCode.lowercase().trim()
        if (code in setOf("hi", "mr", "sa", "ne", "kok", "mai", "doi")) {
            return sanskritDevanagari
        }
        val mapped = when (code) {
            "as" -> localizedScripts["bn"] ?: localizedScripts["as"]
            else -> localizedScripts[code]
        }
        return mapped?.takeIf { it.isNotBlank() } ?: sanskritDevanagari
    }
}

data class VedicStotraTrack(
    val id: String,
    val title: String,
    val sanskritTitle: String,
    val deity: String,
    val scriptureSource: String,
    val category: StotraCategory,
    val bestTimeHint: String,
    val recommendedWeekdays: Set<Int>, // Calendar.SUNDAY..SATURDAY (1..7)
    val benefitsSummary: String,
    val droneFrequencyHz: Double,
    val verses: List<StotraVerse>
)

/**
 * Pure JVM catalog of daily Vedic Mantras & Sacred Stotras featuring Aditya Hrudayam,
 * Hanuman Chalisa, Gayatri & Shanti Mantras, Vishnu Sahasranama Dhyana, Shree Suktam,
 * and Shiva Panchakshara Stotram with Sanskrit Devanagari, IAST transliteration,
 * word-key insights, and English translations.
 */
object VedicMantraStotraEngine {

    val TRACKS: List<VedicStotraTrack> = listOf(
        VedicStotraTrack(
            id = "aditya_hrudayam",
            title = "Aditya Hrudayam Stotram",
            sanskritTitle = "आदित्यहृदयम् स्तोत्रम्",
            deity = "Surya Narayana",
            scriptureSource = "Valmiki Ramayana · Yuddha Kanda (Sarga 105)",
            category = StotraCategory.SOLAR_STOTRA,
            bestTimeHint = "Sunrise (Suryodaya) & Sundays",
            recommendedWeekdays = setOf(Calendar.SUNDAY),
            benefitsSummary = "Taught by Sage Agastya to Lord Rama for inner courage, solar vitality, mental clarity, and victory over adversity.",
            droneFrequencyHz = 130.81, // C3
            verses = listOf(
                StotraVerse(
                    indexOneBased = 1,
                    label = "Shloka 1 · Agastya Upadesha",
                    sanskritDevanagari = "ततो युद्धपरिश्रान्तं समरे चिन्तया स्थितम् । रावणं चाग्रतो दृष्ट्वा युद्धाय समुपस्थितम् ॥",
                    iastTransliteration = "Tato yuddha-parishrantam samare chintaya sthitam | Ravanam chagrato drishtva yuddhaya samupasthitam ||",
                    englishTranslation = "Seeing Lord Rama exhausted from battle and absorbed in deep thought as Ravana stood ready before him, Sage Agastya approached to impart the sacred solar secret.",
                    keyWordsNote = "Yuddha-parishrantam: weary from conflict · Chintaya sthitam: steadfast in reflection",
                    localizedScripts = mapOf(
                        "or" to "ତତୋ ଯୁଦ୍ଧପରିଶ୍ରାନ୍ତଂ ସମରେ ଚିନ୍ତୟା ସ୍ଥିତମ୍ । ରାବଣଂ ଚାଗ୍ରତୋ ଦୃଷ୍ଟ୍ୱା ଯୁଦ୍ଧାୟ ସମୁପସ୍ଥିତମ୍ ॥",
                        "bn" to "ততো যুদ্ধপরিশ্রান্তং সমরে চিন্তয়া স্থিতম্ । রাবণং চাগ্রতো দৃষ্ট্বা যুদ্ধায় সমুপস্থিতম্ ॥",
                        "ta" to "ததோ யுத்தபரிஶ்ராந்தம் ஸமரே சிந்தயா ஸ்திதம் | ராவணம் சாக்ரதோ த்ருஷ்ட்வா யுத்தாய ஸமுபஸ்திதம் ||",
                        "te" to "తతో యుద్ధపరిశ్రాంతం సమరే చింతయా స్థితమ్ । రావణం చాగ్రతో దృష్ట్వా యుద్ధాయ సముపస్థితమ్ ॥"
                    )
                ),
                StotraVerse(
                    indexOneBased = 2,
                    label = "Shloka 2 · Eternal Solar Secret",
                    sanskritDevanagari = "राम राम महाबाहो शृणु गुह्यं सनातनम् । येन सर्वानरीन्वत्स समरे विजयिष्यसि ॥",
                    iastTransliteration = "Rama Rama mahabaho shrinu guhyam sanatanam | Yena sarvan arin vatsa samare vijayishyasi ||",
                    englishTranslation = "O mighty-armed Rama, listen to this eternal sacred hymn, by whose power you shall overcome every obstacle and adversary in life's battle.",
                    keyWordsNote = "Guhyam sanatanam: timeless inner wisdom · Vijayishyasi: you shall prevail"
                ),
                StotraVerse(
                    indexOneBased = 3,
                    label = "Shloka 3 · Auspicious Radiance",
                    sanskritDevanagari = "आदित्यहृदयं पुण्यं सर्वशत्रुविनाशनम् । जयावहं जपेन्नित्यमक्षय्यं परमं शिवम् ॥",
                    iastTransliteration = "Aditya-hridayam punyam sarva-shatru-vinashanam | Jayavaham japen nityam akshayyam paramam shivam ||",
                    englishTranslation = "This pure Aditya Hrudayam brings victory, dissolves inner and outer enemies, and when chanted daily bestows imperishable auspiciousness.",
                    keyWordsNote = "Akshayyam: inexhaustible · Paramam shivam: supreme well-being"
                ),
                StotraVerse(
                    indexOneBased = 4,
                    label = "Shloka 4 · Crowned in Light",
                    sanskritDevanagari = "रश्मिमन्तं समुद्यन्तं देवासुरनमस्कृतम् । पूजयस्व विवस्वन्तं भास्करं भुवनेश्वरम् ॥",
                    iastTransliteration = "Rashmimantam samudyantam devasura-namaskritam | Pujayasva vivasvantam bhaskaram bhuvaneshvaram ||",
                    englishTranslation = "Worship the rising Sun, garlanded in radiant rays, revered by celestials and seekers alike—the luminous Sovereign of all worlds.",
                    keyWordsNote = "Rashmimantam: crowned in rays · Bhaskaram: source of light"
                ),
                StotraVerse(
                    indexOneBased = 5,
                    label = "Shloka 5 · Cosmic Unity",
                    sanskritDevanagari = "एष ब्रह्मा च विष्णुश्च शिवः स्कन्दः प्रजापतिः । महेन्द्रो धनदः कालो यमः सोमो ह्यपां पतिः ॥",
                    iastTransliteration = "Esha Brahma cha Vishnush-cha Shivah Skandah Prajapatih | Mahendro Dhanadah Kalo Yamah Somo hy-apam patih ||",
                    englishTranslation = "He alone manifests as Brahma, Vishnu, Shiva, Skanda, Prajapati, Indra, Kubera, Time, Dharma, the Moon, and the Lord of cosmic waters.",
                    keyWordsNote = "Esha: this luminous Sun embodies every cosmic principle"
                ),
                StotraVerse(
                    indexOneBased = 6,
                    label = "Shloka 6 · Salutations Across Skies",
                    sanskritDevanagari = "नमः पूर्वाय गिरये पश्चिमायाद्रये नमः । ज्योतिर्गणानां पतये दिनाधिपतये नमः ॥",
                    iastTransliteration = "Namah purvaya giraye pashchimayadraye namah | Jyotirgananam pataye dinadhipataye namah ||",
                    englishTranslation = "Salutations to the Sun rising from the eastern peaks and setting behind the western mountains—Lord of all celestial lights and presiding Sovereign of the day.",
                    keyWordsNote = "Jyotirgananam pataye: ruler of stars and luminaries · Dinadhipataye: lord of day"
                ),
                StotraVerse(
                    indexOneBased = 7,
                    label = "Shloka 7 · Fearless Refuge",
                    sanskritDevanagari = "एनमापत्सु कृच्छ्रेषु कान्तारेषु भयेषु च । कीर्तयन् पुरुषः कश्चिन्नावसीदति राघव ॥",
                    iastTransliteration = "Enam apatsu krichchhreshu kantareshu bhayeshu cha | Kirtayan purushah kashchin navasidati Raghava ||",
                    englishTranslation = "Whoever recites this hymn in times of hardship, confusion, wilderness, or fear never sinks into despair, O Rama.",
                    keyWordsNote = "Navasidati: never despairs or falters"
                )
            )
        ),
        VedicStotraTrack(
            id = "hanuman_chalisa",
            title = "Shree Hanuman Chalisa",
            sanskritTitle = "श्री हनुमान चालीसा",
            deity = "Shree Hanuman Ji",
            scriptureSource = "Goswami Tulsidas · Ramcharitmanas Tradition",
            category = StotraCategory.CHALISA,
            bestTimeHint = "Tuesdays, Saturdays & Evening Sandhya",
            recommendedWeekdays = setOf(Calendar.TUESDAY, Calendar.SATURDAY),
            benefitsSummary = "Devotional forty-verse hymn celebrating courage, selfless devotion, intellect, and protection from fear and obstacles.",
            droneFrequencyHz = 146.83, // D3
            verses = listOf(
                StotraVerse(
                    indexOneBased = 1,
                    label = "Opening Doha 1",
                    sanskritDevanagari = "श्रीगुरु चरन सरोज रज निज मनु मुकुरु सुधारि । बरनउँ रघुबर बिमल जसु जो दायकु फल चारि ॥",
                    iastTransliteration = "Shri Guru charana saroja raja nija manu mukuru sudhari | Baranau Raghubara bimala jasu jo dayaku phala chari ||",
                    englishTranslation = "Cleansing the mirror of my mind with the dust of the Guru's lotus feet, I sing the spotless glory of Shree Rama, bestower of Dharma, Artha, Kama, and Moksha.",
                    keyWordsNote = "Manu mukuru: mirror of the mind · Phala chari: the four noble aims of life"
                ),
                StotraVerse(
                    indexOneBased = 2,
                    label = "Opening Doha 2",
                    sanskritDevanagari = "बुद्धिहीन तनु जानिके सुमिरौं पवन-कुमार । बल बुधि बिद्या देहु मोहिं हरहु कलेस बिकार ॥",
                    iastTransliteration = "Buddhihina tanu janike sumirau Pavana-Kumara | Bala budhi bidya dehu mohin harahu kalesa bikara ||",
                    englishTranslation = "Recognizing my finite intellect, I remember You, O Son of the Wind. Grant me strength, clarity, and wisdom, and remove inner distress and impurities.",
                    keyWordsNote = "Bala budhi bidya: strength, discernment, wisdom · Kalesa: suffering"
                ),
                StotraVerse(
                    indexOneBased = 3,
                    label = "Chaupai 1–2 · Ocean of Wisdom",
                    sanskritDevanagari = "जय हनुमान ज्ञान गुन सागर । जय कपीस तिहुँ लोक उजागर ॥ राम दूत अतुलित बल धामा । अंजनि-पुत्र पवनसुत नामा ॥",
                    iastTransliteration = "Jaya Hanumana gyana guna sagara | Jaya Kapisa tihun loka ujagara || Rama duta atulita bala dhama | Anjani-putra Pavanasuta nama ||",
                    englishTranslation = "Victory to Hanuman, ocean of wisdom and virtue, illuminator of the three worlds. Messenger of Rama and abode of matchless strength, beloved son of Anjani and Vayu.",
                    keyWordsNote = "Atulita bala dhama: reservoir of immeasurable power"
                ),
                StotraVerse(
                    indexOneBased = 4,
                    label = "Chaupai 3–4 · Radiant Valour",
                    sanskritDevanagari = "महाबीर बिक्रम बजरंगी । कुमति निवार सुमति के संगी ॥ कंचन बरन बिराज सुबेसा । कानन कुंडल कुंचित केसा ॥",
                    iastTransliteration = "Mahabira bikrama bajarangi | Kumati nivara sumati ke sangi || Kanchana barana biraja subesa | Kanana kundala kunchita kesa ||",
                    englishTranslation = "Mighty hero whose limbs are strong as Indra's thunderbolt, dispeller of confusion and companion to noble wisdom; golden-hued with radiant ear-ornaments and flowing locks.",
                    keyWordsNote = "Kumati nivara: remover of unwise thoughts · Sumati ke sangi: ally of wise discernment"
                ),
                StotraVerse(
                    indexOneBased = 5,
                    label = "Chaupai 15–16 · Friend in Need",
                    sanskritDevanagari = "जम कुबेर दिगपाल जहाँ ते । कबि कोबिद कहि सके कहाँ ते ॥ तुम उपकार सुग्रीवहिं कीन्हा । राम मिलाय राज पद दीन्हा ॥",
                    iastTransliteration = "Jama Kubera digapala jahan te | Kabi kobida kahi sake kahan te || Tuma upakara Sugrivahin kinha | Rama milaya raja pada dinha ||",
                    englishTranslation = "Even Yama, Kubera, the guardians of directions, and sages cannot exhaust Your praise; You uplifted Sugriva and united him with Shree Rama.",
                    keyWordsNote = "Upakara: selfless benevolence"
                ),
                StotraVerse(
                    indexOneBased = 6,
                    label = "Chaupai 24–25 · Dispeller of Fear",
                    sanskritDevanagari = "सब सुख लहै तुम्हारी सरना । तुम रक्षक काहू को डर ना ॥ नासै रोग हरै सब पीरा । जपत निरंतर हनुमत बीरा ॥",
                    iastTransliteration = "Saba sukha lahai tumhari sarana | Tuma rakshaka kahu ko dara na || Nasai roga harai saba pira | Japata nirantara Hanumata bira ||",
                    englishTranslation = "All serenity dwells in Your refuge—with You as protector, why fear anything? Illness subsides and pain dissolves for one who remembers brave Hanuman with steady faith.",
                    keyWordsNote = "Tuma rakshaka: with You guarding, no fear remains"
                ),
                StotraVerse(
                    indexOneBased = 7,
                    label = "Chaupai 26–27 · Deliverer from Crisis",
                    sanskritDevanagari = "संकट तें हनुमान छुड़ावै । मन क्रम बचन ध्यान जो लावै ॥ सब पर राम तपस्वी राजा । तिन के काज सकल तुम साजा ॥",
                    iastTransliteration = "Sankata ten Hanumana chhudavai | Mana krama bachana dhyana jo lavai || Saba para Rama tapasvi raja | Tina ke kaja sakala tuma saja ||",
                    englishTranslation = "Hanuman rescues from every crisis those who hold Him in meditation through thought, deed, and word; You fulfill every noble mission of ascetic King Rama.",
                    keyWordsNote = "Mana krama bachana: harmony of mind, action, and speech"
                ),
                StotraVerse(
                    indexOneBased = 8,
                    label = "Chaupai 37–38 · Four Ages of Grace",
                    sanskritDevanagari = "जै जै जै हनुमान गोसाईं । कृपा करहु गुरु देव की नाईं ॥ जो सत बार पाठ कर कोई । छूटहि बंदि महा सुख होई ॥",
                    iastTransliteration = "Jai jai jai Hanumana gosain | Kripa karahu guru deva ki nain || Jo sata bara patha kara koi | Chhutahi bandi maha sukha hoi ||",
                    englishTranslation = "Victory, victory to Master Hanuman—bestow Your grace just as a compassionate Guru. Whoever recites with sincerity breaks free from bondage and tastes deep joy.",
                    keyWordsNote = "Guru deva ki nain: like the supreme teacher"
                ),
                StotraVerse(
                    indexOneBased = 9,
                    label = "Closing Doha · Eternal Abode",
                    sanskritDevanagari = "पवनतनय संकट हरन मंगल मूरति रूप । राम लखन सीता सहित हृदय बसहु सुर भूप ॥",
                    iastTransliteration = "Pavanatanaya sankata harana mangala murati rupa | Rama Lakhana Sita sahita hridaya basahu sura bhupa ||",
                    englishTranslation = "O Son of the Wind, remover of sorrows and embodiment of auspiciousness, abide forever in my heart together with Shree Rama, Lakshmana, and Maa Sita.",
                    keyWordsNote = "Hridaya basahu: dwell within the heart"
                )
            )
        ),
        VedicStotraTrack(
            id = "gayatri_sandhya_mantras",
            title = "Daily Vedic Gayatri & Shanti Mantras",
            sanskritTitle = "गायत्री एवं शान्ति मन्त्राः",
            deity = "Savitur & Vedic Shanti",
            scriptureSource = "Rigveda (3.62.10) · Brihadaranyaka & Taittiriya Upanishads",
            category = StotraCategory.VEDIC_MANTRA,
            bestTimeHint = "Brahma Muhurta, Dawn & Dusk Sandhya",
            recommendedWeekdays = setOf(Calendar.WEDNESDAY),
            benefitsSummary = "Essential daily Sandhya Vandanam mantras for clarity of intellect, fearlessness, unity, and universal peace.",
            droneFrequencyHz = 138.59, // C#3
            verses = listOf(
                StotraVerse(
                    indexOneBased = 1,
                    label = "Gayatri Mahamantra",
                    sanskritDevanagari = "ॐ भूर्भुवः स्वः तत्सवितुर्वरेण्यं । भर्गो देवस्य धीमहि धियो यो नः प्रचोदयात् ॥",
                    iastTransliteration = "Om Bhur Bhuvah Svah Tat Savitur Varenyam | Bhargo Devasya Dhimahi Dhiyo Yo Nah Prachodayat ||",
                    englishTranslation = "We meditate upon the supreme spiritual effulgence of Divine Savitur, creator of all realms; may That illuminate and inspire our intellect toward truth.",
                    keyWordsNote = "Dhiyo yo nah prachodayat: may That awaken our higher intelligence"
                ),
                StotraVerse(
                    indexOneBased = 2,
                    label = "Pavamana Mantra (Upanishad)",
                    sanskritDevanagari = "ॐ असतो मा सद्गमय । तमसो मा ज्योतिर्गमय । मृत्योर्मा अमृतं गमय । ॐ शान्तिः शान्तिः शान्तिः ॥",
                    iastTransliteration = "Om Asato Ma Sadgamaya | Tamaso Ma Jyotirgamaya | Mrityorma Amritam Gamaya | Om Shantih Shantih Shantih ||",
                    englishTranslation = "Lead us from the unreal to the Real; lead us from darkness into Light; lead us from mortality to Immortality. Peace in body, mind, and spirit.",
                    keyWordsNote = "Asato ma sadgamaya: from illusion to abiding truth"
                ),
                StotraVerse(
                    indexOneBased = 3,
                    label = "Sahana Vavatu (Guru-Shishya)",
                    sanskritDevanagari = "ॐ सह नाववतु । सह नौ भुनक्तु । सह वीर्यं करवावहै । तेजस्वि नावधीतमस्तु मा विद्विषावहै ॥",
                    iastTransliteration = "Om Saha Navavatu | Saha Nau Bhunaktu | Saha Viryam Karavavahai | Tejasvi Navadhitamastu Ma Vidvishavahai ||",
                    englishTranslation = "May the Divine protect us both and nourish us together; may we work with shared vigor, may our study be radiant, and may disharmony never arise between us.",
                    keyWordsNote = "Tejasvi navadhitamastu: let our learning shine brightly"
                ),
                StotraVerse(
                    indexOneBased = 4,
                    label = "Sarve Bhavantu Sukhinah",
                    sanskritDevanagari = "ॐ सर्वे भवन्तु सुखिनः सर्वे सन्तु निरामयाः । सर्वे भद्राणि पश्यन्तु मा कश्चिद्दुःखभाग्भवेत् ॥",
                    iastTransliteration = "Om Sarve Bhavantu Sukhinah Sarve Santu Niramayah | Sarve Bhadrani Pashyantu Ma Kashchid-duhkhabhag-bhavet ||",
                    englishTranslation = "May all beings everywhere abide in joy, may all live free of illness, may all behold auspiciousness, and may no one suffer sorrow.",
                    keyWordsNote = "Niramayah: free from disease · Bhadrani: auspicious goodness"
                )
            )
        ),
        VedicStotraTrack(
            id = "vishnu_sahasranama_dhyana",
            title = "Shree Vishnu Sahasranama Dhyana",
            sanskritTitle = "श्री विष्णुसहस्रनाम ध्यानम्",
            deity = "Shree Mahavishnu",
            scriptureSource = "Mahabharata · Anushasana Parva",
            category = StotraCategory.SHAKTI_VISHNU_SHIVA,
            bestTimeHint = "Ekadashi Vrat & Thursdays",
            recommendedWeekdays = setOf(Calendar.THURSDAY),
            benefitsSummary = "Contemplative opening verses invoking cosmic order, serene poise, and auspicious remembrance on Ekadashi and Guruvara.",
            droneFrequencyHz = 146.83, // D3
            verses = listOf(
                StotraVerse(
                    indexOneBased = 1,
                    label = "Shuklambaradharam",
                    sanskritDevanagari = "शुक्लाम्बरधरं विष्णुं शशिवर्णं चतुर्भुजम् । प्रसन्नवदनं ध्यायेत् सर्वविघ्नोपशान्तये ॥",
                    iastTransliteration = "Shuklambaradharam Vishnum Shashivarnam Chaturbhujam | Prasannavadanam Dhyayet Sarvavighnopashantaye ||",
                    englishTranslation = "For the pacification of all obstacles, meditate upon the all-pervading Lord clad in pure white, serene as the full moon, four-armed and ever-gracious in countenance.",
                    keyWordsNote = "Prasannavadanam: of joyful serene face · Sarva-vighnopashantaye: calming all hindrances"
                ),
                StotraVerse(
                    indexOneBased = 2,
                    label = "Shantakaram Dhyana",
                    sanskritDevanagari = "शान्ताकारं भुजगशयनं पद्मनाभं सुरेशम् । विश्वाधारं गगनसदृशं मेघवर्णं शुभाङ्गम् ॥",
                    iastTransliteration = "Shantakaram Bhujagashayanam Padmanabham Suresham | Vishwadharam Gaganasadrisham Meghavarnam Shubhangam ||",
                    englishTranslation = "I bow to Vishnu of serene form, resting calmly upon Adishesha, lotus-naveled Lord of celestials, foundation of the cosmos, boundless as the sky and auspicious in every limb.",
                    keyWordsNote = "Vishwadharam: support of the entire universe · Gaganasadrisham: infinite like space"
                ),
                StotraVerse(
                    indexOneBased = 3,
                    label = "Opening Nama · Vishwam",
                    sanskritDevanagari = "विश्वं विष्णुर्वषट्कारो भूतभव्यभवत्प्रभुः । भूतकृद्भूतभृद्भावो भूतात्मा भूतभावनः ॥",
                    iastTransliteration = "Vishwam Vishnur-vashatkaro Bhuta-bhavya-bhavat-prabhuh | Bhuta-krid bhuta-bhrid bhavo Bhutatma Bhuta-bhavanah ||",
                    englishTranslation = "He who is the universe itself, who pervades every atom, Sovereign of past, future, and present, creator, sustainer, and indwelling life of all beings.",
                    keyWordsNote = "First Shloka of the 1,000 Sacred Names"
                ),
                StotraVerse(
                    indexOneBased = 4,
                    label = "Phalashruti Essence",
                    sanskritDevanagari = "श्रीराम राम रामेति रमे रामे मनोरमे । सहस्रनाम तत्तुल्यं रामनाम वरानने ॥",
                    iastTransliteration = "Shri Rama Rama Rameti Rame Rame Manorame | Sahasranama Tattulyam Ramanama Varanane ||",
                    englishTranslation = "As Shiva declared to Parvati: chanting the nectarous name of Rama in heartfelt delight equals reciting the entire thousand names of Vishnu.",
                    keyWordsNote = "Sahasranama tattulyam: equal in grace to the thousand names"
                )
            )
        ),
        VedicStotraTrack(
            id = "sri_suktam_lakshmi",
            title = "Shree Suktam (Rigveda)",
            sanskritTitle = "श्री सूक्तम् (ऋग्वेद)",
            deity = "Maa Mahalakshmi",
            scriptureSource = "Rigveda Khilani · Lakshmi Upasana",
            category = StotraCategory.SHAKTI_VISHNU_SHIVA,
            bestTimeHint = "Fridays, Navratri & Purnima Evening",
            recommendedWeekdays = setOf(Calendar.FRIDAY),
            benefitsSummary = "Ancient Vedic hymn invoking spiritual abundance, harmonious prosperity, gratitude, and inner radiance.",
            droneFrequencyHz = 164.81, // E3
            verses = listOf(
                StotraVerse(
                    indexOneBased = 1,
                    label = "Mantra 1 · Golden Grace",
                    sanskritDevanagari = "हिरण्यवर्णां हरिणीं सुवर्णरजतस्रजाम् । चन्द्रां हिरण्मयीं लक्ष्मीं जातवेदो म आवह ॥",
                    iastTransliteration = "Hiranyavarnam Harinim Suvarna-rajata-srajam | Chandram Hiranmayim Lakshmim Jatavedo Ma Avaha ||",
                    englishTranslation = "O Sacred Fire (Jatavedas), invoke for me Goddess Lakshmi—radiant as gold, pure and graceful, adorned with garlands of gold and silver, soothing as the moon.",
                    keyWordsNote = "Hiranyavarnam: golden luminescence · Chandram: gentle moon-like coolness"
                ),
                StotraVerse(
                    indexOneBased = 2,
                    label = "Mantra 2 · Unfailing Abundance",
                    sanskritDevanagari = "तां म आवह जातवेदो लक्ष्मीमनपगामिनीम् । यस्यां हिरण्यं विन्देयं गामश्वं पुरुषानहम् ॥",
                    iastTransliteration = "Tam Ma Avaha Jatavedo Lakshmim Anapagaminim | Yasyam Hiranyam Vindeyam Gam Ashvam Purushan Aham ||",
                    englishTranslation = "Invoke unto me that enduring Lakshmi who never departs, through whose blessing noble wealth, vitality, companionship, and harmony flourish.",
                    keyWordsNote = "Anapagaminim: steady and never-fading prosperity"
                ),
                StotraVerse(
                    indexOneBased = 3,
                    label = "Mantra 4 · Radiant Smile",
                    sanskritDevanagari = "कांसोस्मितां हिरण्यप्राकारामार्द्रां ज्वलन्तीं तृप्तां तर्पयन्तीम् । पद्मे स्थितां पद्मवर्णां तामिहोपह्वये श्रियम् ॥",
                    iastTransliteration = "Kansosmitam Hiranaya-prakaram Ardram Jvalantim Triptam Tarpayantim | Padme Sthitam Padma-varnam Tamihopahvaye Shriyam ||",
                    englishTranslation = "Compassionate, glowing with gentle smile, ever-fulfilled and fulfilling all seekers, seated upon the lotus—that sacred Shree I invoke here.",
                    keyWordsNote = "Triptam tarpayantim: content herself and nourishing all"
                )
            )
        ),
        VedicStotraTrack(
            id = "shiva_panchakshara_stotra",
            title = "Shiva Panchakshara & Mrityunjaya",
            sanskritTitle = "शिवपञ्चाक्षर स्तोत्रम्",
            deity = "Lord Shiva",
            scriptureSource = "Adi Shankaracharya · Rigveda (7.59.12)",
            category = StotraCategory.SHAKTI_VISHNU_SHIVA,
            bestTimeHint = "Mondays & Pradosh Sandhya",
            recommendedWeekdays = setOf(Calendar.MONDAY),
            benefitsSummary = "Meditative invocation of the five sacred syllables (Na-Ma-Shi-Va-Ya) paired with the healing Mahamrityunjaya Mantra.",
            droneFrequencyHz = 123.47, // B2
            verses = listOf(
                StotraVerse(
                    indexOneBased = 1,
                    label = "Na-Kara · Nagendraharaya",
                    sanskritDevanagari = "नागेन्द्रहाराय त्रिलोचनाय भस्माङ्गरागाय महेश्वराय । नित्याय शुद्धाय दिगम्बराय तस्मै नकाराय नमः शिवाय ॥",
                    iastTransliteration = "Nagendra-haraya Trilochanaya Bhasmanga-ragaya Maheshwaraya | Nityaya Shuddhaya Digambaraya Tasmai Na-karaya Namah Shivaya ||",
                    englishTranslation = "To the Great Lord adorned with serpents, three-eyed, anointed in sacred ash, eternal, pure, and sky-clad—salutations to the sacred syllable 'Na'.",
                    keyWordsNote = "Na-kara: first syllable of the Panchakshari mantra"
                ),
                StotraVerse(
                    indexOneBased = 2,
                    label = "Ma-Kara · Mandakini Salila",
                    sanskritDevanagari = "मन्दाकिनीसलिलचन्दनचर्चिताय नन्दीश्वरप्रमथनाथमहेश्वराय । मन्दारपुष्पबहुपुष्पसुपूजिताय तस्मै मकाराय नमः शिवाय ॥",
                    iastTransliteration = "Mandakini-salila-chandana-charchitaya Nandishwara-pramatha-natha-maheshwaraya | Mandara-pushpa-bahupushpa-supujitaya Tasmai Ma-karaya Namah Shivaya ||",
                    englishTranslation = "Bathed in holy Ganga waters and fragrant sandalwood, revered by Nandi and crowned with celestial Mandara blossoms—salutations to the syllable 'Ma'.",
                    keyWordsNote = "Ma-kara: second syllable of Om Namah Shivaya"
                ),
                StotraVerse(
                    indexOneBased = 3,
                    label = "Mahamrityunjaya Mantra",
                    sanskritDevanagari = "ॐ त्र्यम्बकं यजामहे सुगन्धिं पुष्टिवर्धनम् । उर्वारुकमिव बन्धनान्मृत्योर्मुक्षीय मामृतात् ॥",
                    iastTransliteration = "Om Tryambakam Yajamahe Sugandhim Pushti-vardhanam | Urvarukamiva Bandhanan Mrityor-mukshiya Mamritat ||",
                    englishTranslation = "We worship the Three-Eyed One, fragrant with grace and nourisher of all life; as a ripened fruit parts effortlessly from its vine, free us from fear and mortality into immortality.",
                    keyWordsNote = "Pushti-vardhanam: nourishing wholeness and healing"
                )
            )
        )
    )

    fun filterTracks(category: StotraCategory): List<VedicStotraTrack> {
        return if (category == StotraCategory.ALL) TRACKS else TRACKS.filter { it.category == category }
    }

    fun trackById(id: String?): VedicStotraTrack {
        return TRACKS.firstOrNull { it.id == id } ?: TRACKS.first()
    }

    fun recommendedTrackForDate(
        year: Int,
        monthOneBased: Int,
        day: Int,
        panchang: PanchangInfo? = null,
        todayHolidays: List<HolidayRecord> = emptyList()
    ): VedicStotraTrack {
        val holidayText = todayHolidays.joinToString(" ") { "${it.defaultName} ${it.description}" }.lowercase()
        val tithiText = panchang?.tithiName?.lowercase().orEmpty()

        return when {
            tithiText.contains("ekadashi") || holidayText.contains("ekadashi") ->
                trackById("vishnu_sahasranama_dhyana")
            holidayText.contains("hanuman") || holidayText.contains("ram navami") ->
                trackById("hanuman_chalisa")
            holidayText.contains("sankranti") || holidayText.contains("surya") || holidayText.contains("chhath") ->
                trackById("aditya_hrudayam")
            holidayText.contains("shivaratri") || holidayText.contains("pradosh") ->
                trackById("shiva_panchakshara_stotra")
            holidayText.contains("lakshmi") || holidayText.contains("navratri") || holidayText.contains("diwali") ->
                trackById("sri_suktam_lakshmi")
            else -> {
                val cal = Calendar.getInstance().apply { set(year, monthOneBased - 1, day) }
                val weekday = cal.get(Calendar.DAY_OF_WEEK)
                TRACKS.firstOrNull { weekday in it.recommendedWeekdays } ?: TRACKS.first()
            }
        }
    }
}
