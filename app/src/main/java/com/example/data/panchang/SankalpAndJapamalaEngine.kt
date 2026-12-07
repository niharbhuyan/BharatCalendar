package com.example.data.panchang

import com.example.data.holidays.PanchangInfo
import com.example.localization.IndianLanguage
import java.util.Calendar

data class SankalpProfile(
    val devoteeName: String = "",
    val gotra: String = "Kashyapa",
    val ishtaDevata: String = "Shree Jagannath / Narayana"
)

data class JapamalaState(
    val beadCount: Int = 0, // 0..108
    val completedMalasToday: Int = 0,
    val totalLifetimeMalas: Int = 0,
    val activeMantraId: String = "om_namah_shivaya",
    val lastActiveDateIso: String = ""
)

data class DailySankalpResult(
    val dateIso: String,
    val samvatLine: String,
    val masaPakshaTithiLine: String,
    val locationLine: String,
    val sanskritSankalp: String,
    val readableSummary: String
)

data class MantraPreset(
    val id: String,
    val title: String,
    val nativeText: String,
    val transliteration: String,
    val deity: String
)

data class VratKathaEntry(
    val id: String,
    val title: String,
    val occasion: String,
    val tithiHint: String,
    val summary: String,
    val kathaText: String,
    val closingMantra: String
)

/**
 * Generates dynamic, date- and location-aware daily Puja Sankalp recitals, curated Vrat Kathas,
 * and traditional 108-bead Japamala mantra presets.
 */
object SankalpAndJapamalaEngine {

    val MANTRA_PRESETS: List<MantraPreset> = listOf(
        MantraPreset(
            id = "om_namah_shivaya",
            title = "Panchakshara Mantra",
            nativeText = "ॐ नमः शिवाय",
            transliteration = "Om Namah Shivaya",
            deity = "Lord Shiva"
        ),
        MantraPreset(
            id = "jay_jagannath",
            title = "Shree Jagannath Mahamantra",
            nativeText = "ଜୟ ଜଗନ୍ନାଥ · ॐ नमो भगवते वासुदेवाय",
            transliteration = "Jay Jagannath · Om Namo Bhagavate Vasudevaya",
            deity = "Mahaprabhu Shree Jagannath"
        ),
        MantraPreset(
            id = "gayatri",
            title = "Gayatri Mahamantra",
            nativeText = "ॐ भूर्भुवः स्वः तत्सवितुर्वरेण्यं भर्गो देवस्य धीमहि धियो यो नः प्रचोदयात्",
            transliteration = "Om Bhur Bhuvah Svah Tat Savitur Varenyam Bhargo Devasya Dhimahi Dhiyo Yo Nah Prachodayat",
            deity = "Savitru / Maa Gayatri"
        ),
        MantraPreset(
            id = "mahamrityunjaya",
            title = "Mahamrityunjaya Mantra",
            nativeText = "ॐ त्र्यम्बकं यजामहे सुगन्धिं पुष्टिवर्धनम् उर्वारुकमिव बन्धनान्मृत्योर्मुक्षीय मामृतात्",
            transliteration = "Om Tryambakam Yajamahe Sugandhim Pushtivardhanam Urvarukamiva Bandhanan Mrityor Mukshiya Maamritat",
            deity = "Lord Shiva (Healing & Protection)"
        ),
        MantraPreset(
            id = "hare_krishna",
            title = "Hare Krishna Mahamantra",
            nativeText = "हरे कृष्ण हरे कृष्ण कृष्ण कृष्ण हरे हरे · हरे राम हरे राम राम राम हरे हरे",
            transliteration = "Hare Krishna Hare Krishna Krishna Krishna Hare Hare, Hare Rama Hare Rama Rama Rama Hare Hare",
            deity = "Radha-Krishna"
        ),
        MantraPreset(
            id = "durga_navarna",
            title = "Maa Durga Navarna Mantra",
            nativeText = "ॐ ऐं ह्रीं क्लीं चामुण्डायै विच्चे",
            transliteration = "Om Aim Hreem Kleem Chamundayai Vichche",
            deity = "Maa Durga / Shakti"
        )
    )

    val VRAT_KATHAS: List<VratKathaEntry> = listOf(
        VratKathaEntry(
            id = "ekadashi_katha",
            title = "Ekadashi Vrat Katha",
            occasion = "Shukla & Krishna Ekadashi",
            tithiHint = "Tithi 11 (Ekadashi)",
            summary = "Origin of Devi Ekadashi emerging from Lord Vishnu to vanquish Mura and bless devotees with inner purity.",
            kathaText = "In Satya Yuga, the demon Mura troubled the Devas until Lord Narayana rested in Badrikashrama cave. When Mura attacked, a radiant Shakti emerged from Lord Vishnu's spiritual energy on the eleventh lunar day and defeated Mura. Pleased with her valor, Lord Vishnu named her Ekadashi and declared that whoever observes fasting, restraint, and remembrance of Hari on Ekadashi attains serenity, freedom from past karmic burdens, and auspicious harmony for their household.",
            closingMantra = "ॐ नमो भगवते वासुदेवाय नमः"
        ),
        VratKathaEntry(
            id = "satyanarayan_purnima",
            title = "Shree Satyanarayan Purnima Katha",
            occasion = "Purnima & Sankranti",
            tithiHint = "Shukla Purnima (Tithi 15)",
            summary = "Grace of Lord Satyanarayan taught to Sage Narada for truth, gratitude, and household peace.",
            kathaText = "When Sage Narada asked Lord Vishnu how householders in Kali Yuga could overcome sorrow with simple devotion, the Lord revealed the Shree Satyanarayan Vrat. Performed especially on Purnima or Sankranti with sincere prayer, banana-sooji prasadam (Shinni/Sapada), and truthfulness in speech and action, the stories of Shatananda, the woodcutter, and merchant Sadhu remind devotees never to forget gratitude once prosperity arrives.",
            closingMantra = "श्री सत्यनारायणाय नमः"
        ),
        VratKathaEntry(
            id = "pradosh_katha",
            title = "Pradosh Vrat Katha",
            occasion = "Trayodashi Twilight (Pradosh Kaal)",
            tithiHint = "Tithi 13 (Trayodashi)",
            summary = "Worship of Lord Shiva & Maa Parvati during sunset twilight when Shiva performs the cosmic Ananda Tandava.",
            kathaText = "During the twilight hour of Trayodashi (Pradosh Kaal), the Devas praised Lord Shiva on Mount Kailash for saving creation by holding Halahala poison in his throat. Delighted, Mahadeva danced in cosmic bliss while Maa Saraswati played the Veena and Lord Vishnu played the Mridanga. Observing Pradosh with Bilva leaves, lamp offering, and peaceful evening prayer brings relief from obstacles and enduring calm.",
            closingMantra = "ॐ नमः शिवाय · श्री साम्बसदाशिवाय नमः"
        ),
        VratKathaEntry(
            id = "sankashti_katha",
            title = "Sankashti Chaturthi Katha",
            occasion = "Krishna Chaturthi Moonrise",
            tithiHint = "Krishna Tithi 4 (Chaturthi)",
            summary = "Devotion to Lord Ganesha culminating in Chandrodaya Arghya for wisdom and removal of obstacles.",
            kathaText = "On Krishna Paksha Chaturthi, devotees fast with humility and offer Durva grass, red flowers, and Modak to Vignaharta Ganesha. As taught by Lord Shiva to Maa Parvati, breaking the fast after sighting the moon and offering water (Arghya) honors Ganesha's grace in turning every crisis into a doorway of wisdom and steady progress.",
            closingMantra = "ॐ गं गणपतये नमः"
        ),
        VratKathaEntry(
            id = "manabasa_gurubar",
            title = "Manabasa Gurubara & Lakshmi Purana",
            occasion = "Margashirsha Thursdays (Odisha Tradition)",
            tithiHint = "Margashirsha Gurubara",
            summary = "Odisha's beloved household observance honoring Maa Mahalakshmi with Jhoti Chita rice-paste art and equality.",
            kathaText = "Composed by Balarama Dasa in the 15th century, the Lakshmi Purana narrates how Maa Mahalakshmi visited the spotless home of Shriya Chandaluni, affirming that purity of heart, cleanliness, hospitality, and compassion transcend all social barriers. On every Thursday of Margashirsha, Odia homes adorn thresholds with Jhoti Chita lotus motifs and newly harvested paddy to welcome peace and abundance.",
            closingMantra = "ॐ श्रीं ह्रीं श्रीं कमले कमलालये प्रसीद प्रसीद"
        )
    )

    private val SANSKRIT_WEEKDAYS = listOf(
        "Ravivasare",
        "Somavasare",
        "Mangalavasare",
        "Budhavasare",
        "Guruvasare",
        "Shukravasare",
        "Shanivasare"
    )

    fun buildDailySankalp(
        year: Int,
        monthOneBased: Int,
        day: Int,
        panchang: PanchangInfo,
        profile: SankalpProfile,
        language: IndianLanguage
    ): DailySankalpResult {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val dowIdx = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        val vaarSanskrit = SANSKRIT_WEEKDAYS[dowIdx]
        val ayana = if (monthOneBased in 1..6 && !(monthOneBased == 1 && day < 14) && !(monthOneBased == 6 && day > 21)) {
            "Uttarayane"
        } else {
            "Dakshinayane"
        }
        val ritu = when (monthOneBased) {
            3, 4 -> "Vasanta Ritau"
            5, 6 -> "Grishma Ritau"
            7, 8 -> "Varsha Ritau"
            9, 10 -> "Sharad Ritau"
            11, 12 -> "Hemanta Ritau"
            else -> "Shishira Ritau"
        }

        val devotee = profile.devoteeName.trim().ifBlank { "Aham (Devotee)" }
        val gotra = profile.gotra.trim().ifBlank { "Kashyapa" }
        val ishta = profile.ishtaDevata.trim().ifBlank { "Shree Parameshwara" }
        val cityLabel = panchang.locationLabel.ifBlank { "Bharatavarsha" }

        val samvatLine = "Vikram Samvat ${panchang.vikramSamvat} · Shaka ${panchang.sakaSamvat} · $ayana · $ritu"
        val masaLine = "${panchang.hinduMasaName} · ${panchang.pakshaName} · ${panchang.tithiName} · ${panchang.nakshatraName}"
        val locationLine = "Jambudvipe · Bharatavarshe · $cityLabel"

        val sanskritSankalp = buildString {
            append("ॐ विष्णुर्विष्णुर्विष्णुः । श्रीमद्भगवतो महापुरुषस्य विष्णोराज्ञया प्रवर्तमानस्य ")
            append("अद्य ब्रह्मणो द्वितीयपरार्धे श्रीश्वेतवाराहकल्पे वैवस्वतमन्वन्तरे अष्टाविंशतितमे कलियुगे कलिप्रथमचरणे ")
            append("जम्बूद्वीपे भरतखण्डे भारतवर्षे $cityLabel क्षेत्रे, ")
            append("विक्रम संवत् ${panchang.vikramSamvat}, शक संवत् ${panchang.sakaSamvat}, ")
            append("$ayana, $ritu, ${panchang.hinduMasaName} मासे, ${panchang.pakshaName}, ")
            append("${panchang.tithiName} तिथौ, $vaarSanskrit, ${panchang.nakshatraName} नक्षत्रे, ")
            append("${panchang.yogaName} योगे, ${panchang.karanaName} करणे, ")
            append("अहं $gotra गोत्रोत्पन्नः/गोत्रोत्पन्ना $devotee नामाहं ")
            append("मम सपरिवारस्य क्षेमस्थैर्य-आयुः-आरोग्य-ऐश्वर्याभिवृद्ध्यर्थं ")
            append("$ishta प्रीत्यर्थं अद्य पूजनं / जपसङ्कल्पं करिष्ये ॥")
        }

        val readableSummary = "Today (${panchang.dateIso}, ${language.nativeName}) at $cityLabel: " +
            "${panchang.hinduMasaName} ${panchang.pakshaName} ${panchang.tithiName} in ${panchang.nakshatraName} Nakshatra, " +
            "invoking blessings of $ishta for $devotee ($gotra Gotra) and family."

        return DailySankalpResult(
            dateIso = panchang.dateIso,
            samvatLine = samvatLine,
            masaPakshaTithiLine = masaLine,
            locationLine = locationLine,
            sanskritSankalp = sanskritSankalp,
            readableSummary = readableSummary
        )
    }

    fun mantraById(id: String): MantraPreset =
        MANTRA_PRESETS.firstOrNull { it.id == id } ?: MANTRA_PRESETS.first()
}
