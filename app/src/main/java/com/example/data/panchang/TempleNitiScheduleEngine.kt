package com.example.data.panchang

import java.util.Calendar
import java.util.TimeZone

data class TempleNitiSlot(
    val id: String,
    val name: String,
    val nativeName: String,
    val startMinuteOfDay: Int, // 0..1439 IST
    val endMinuteOfDay: Int,   // 0..1440 IST
    val description: String,
    val isDarshanOpen: Boolean = true
) {
    val timeWindowLabel: String
        get() = "${formatMinutesIst(startMinuteOfDay)} – ${formatMinutesIst(endMinuteOfDay)}"
}

data class TempleProfile(
    val id: String,
    val name: String,
    val nativeName: String,
    val cityAndState: String,
    val presidingDeity: String,
    val traditionNote: String,
    val majorYatras: List<String>,
    val dailySchedule: List<TempleNitiSlot>
)

data class LiveTempleNitiStatus(
    val temple: TempleProfile,
    val currentIstTimeLabel: String,
    val activeSlot: TempleNitiSlot?,
    val nextSlot: TempleNitiSlot,
    val minutesUntilNext: Int,
    val activeProgressFraction: Float,
    val isDarshanOpenNow: Boolean
)

private fun formatMinutesIst(totalMinutes: Int): String {
    val normalized = ((totalMinutes % 1440) + 1440) % 1440
    val hour24 = normalized / 60
    val minute = normalized % 60
    val amPm = if (hour24 < 12) "AM" else "PM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return "%02d:%02d %s".format(hour12, minute, amPm)
}

/**
 * Pure JVM live tracker for daily Niti, Aarti, and Darshan schedules at Puri Srimandira
 * and major Indian Dhams, auto-updating every minute using IST (Asia/Kolkata).
 */
object TempleNitiScheduleEngine {

    val TEMPLES: List<TempleProfile> = listOf(
        TempleProfile(
            id = "puri_srimandira",
            name = "Shree Jagannath Temple (Srimandira)",
            nativeName = "ଶ୍ରୀମନ୍ଦିର, ପୁରୀ",
            cityAndState = "Puri, Odisha",
            presidingDeity = "Shree Jagannath, Balabhadra & Devi Subhadra",
            traditionNote = "Follows the ancient Srimandira Mukti Mandap Niti & Mahaprasad (Chhappan Bhoga) schedule.",
            majorYatras = listOf(
                "Akshaya Tritiya & Chandan Yatra",
                "Devasnana Purnima",
                "Rath Yatra & Bahuda Yatra",
                "Kartika Purnima & Nagarjuna / Suna Besha"
            ),
            dailySchedule = listOf(
                TempleNitiSlot("puri_mangala", "Dwara Phita & Mangala Alati", "ଦ୍ୱାର ଫିଟା ଓ ମଙ୍ଗଳ ଆଳତି", 5 * 60, 6 * 60 + 15, "Opening of Lion's Gate & auspicious dawn lamp offering to the Holy Trinity."),
                TempleNitiSlot("puri_mailam", "Mailam, Tadap Lagi & Abakasha", "ମଇଲମ ଓ ଅବକାଶ ନୀତି", 6 * 60 + 15, 7 * 60 + 30, "Morning floral dressing, sacred mirror bathing, and Surya & Dwarapala Puja."),
                TempleNitiSlot("puri_gopala", "Gopala Ballabha & Sakala Dhupa", "ଗୋପାଳ ବଲ୍ଲଭ ଓ ସକାଳ ଧୂପ", 7 * 60 + 30, 10 * 60 + 30, "Morning Khai-Kora breakfast & Kotha Bhoga Mahaprasad offering.", isDarshanOpen = false),
                TempleNitiSlot("puri_madhyahna", "Bhoga Mandap & Madhyahna Dhupa", "ଭୋଗ ମଣ୍ଡପ ଓ ମଧ୍ୟାହ୍ନ ଧୂପ", 10 * 60 + 30, 14 * 60, "Main midday Mahaprasad (Abhada) offering and Sahanamela Darshan."),
                TempleNitiSlot("puri_pahu_day", "Madhyahna Pahuda (Midday Rest)", "ମଧ୍ୟାହ୍ନ ପହୁଡ଼", 14 * 60, 16 * 60 + 30, "Afternoon rest of the Deities; temple sanctum briefly closed.", isDarshanOpen = false),
                TempleNitiSlot("puri_sandhya", "Sandhya Alati & Sandhya Dhupa", "ସନ୍ଧ୍ୟା ଆଳତି ଓ ସନ୍ଧ୍ୟା ଧୂପ", 16 * 60 + 30, 20 * 60 + 30, "Evening lamp arati, Mailam, and evening Mahaprasad offering."),
                TempleNitiSlot("puri_badasinghara", "Chandanalagi & Badasinghara Besha", "ବଡ଼ସିଂହାର ବେଶ ଓ ଧୂପ", 20 * 60 + 30, 22 * 60 + 45, "Sandalwood paste, Geeta Govinda recitation, and floral night adornment."),
                TempleNitiSlot("puri_pahuda", "Khata Seja Lagi & Ratri Pahuda", "ରାତ୍ରି ପହୁଡ଼", 22 * 60 + 45, 24 * 60, "Night repose of Shree Jagannath until next morning's Dwara Phita.", isDarshanOpen = false)
            )
        ),
        TempleProfile(
            id = "lingaraj_bbsr",
            name = "Shree Lingaraj Temple",
            nativeName = "ଶ୍ରୀ ଲିଙ୍ଗରାଜ ମନ୍ଦିର",
            cityAndState = "Bhubaneswar, Odisha",
            presidingDeity = "Harihara (Shree Tribhubaneswar)",
            traditionNote = "Celebrates both Shaiva and Vaishnava rituals daily in Ekamra Kshetra.",
            majorYatras = listOf("Maha Shivaratri (Mahadeepa)", "Ashokastami Rukuna Rath Yatra", "Shravana Bol Bom"),
            dailySchedule = listOf(
                TempleNitiSlot("ling_mangala", "Mangala Alati & Abakasha", "ମଙ୍ଗଳ ଆଳତି", 5 * 60 + 30, 7 * 60 + 30, "Dawn lamp offering and Panchamrita Snana."),
                TempleNitiSlot("ling_sakala", "Rosha Homa & Sakala Dhupa", "ସକାଳ ଧୂପ", 7 * 60 + 30, 12 * 60, "Morning bhoga offering and general Darshan."),
                TempleNitiSlot("ling_madhyahna", "Madhyahna Dhupa & Pahuda", "ମଧ୍ୟାହ୍ନ ଧୂପ", 12 * 60, 15 * 60 + 30, "Midday offering followed by brief afternoon rest.", isDarshanOpen = false),
                TempleNitiSlot("ling_sandhya", "Sandhya Alati & Bada Singhar", "ସନ୍ଧ୍ୟା ଆଳତି ଓ ବଡ଼ସିଂହାର", 15 * 60 + 30, 21 * 60 + 30, "Evening Arati, floral shringar, and closing Pahuda.")
            )
        ),
        TempleProfile(
            id = "kashi_vishwanath",
            name = "Shree Kashi Vishwanath Dham",
            nativeName = "श्री काशी विश्वनाथ",
            cityAndState = "Varanasi, Uttar Pradesh",
            presidingDeity = "Baba Vishwanath (Jyotirlinga)",
            traditionNote = "One of the twelve Jyotirlingas on the sacred banks of the Ganga.",
            majorYatras = listOf("Maha Shivaratri", "Shravan Somvar", "Dev Deepawali", "Rangbhari Ekadashi"),
            dailySchedule = listOf(
                TempleNitiSlot("kashi_mangala", "Mangala Aarti", "मंगला आरती", 3 * 60, 4 * 60, "Pre-dawn sacred awakening Aarti of Baba Vishwanath."),
                TempleNitiSlot("kashi_darshan_am", "Morning Sparsh & Sugam Darshan", "प्रातः दर्शन", 4 * 60, 11 * 60 + 15, "Continuous Rudrabhishek and devotee darshan."),
                TempleNitiSlot("kashi_bhog", "Midday Bhog Aarti", "भोग आरती", 11 * 60 + 15, 12 * 60 + 20, "Sacred midday Prasad offering and chanting."),
                TempleNitiSlot("kashi_saptarishi", "Saptarishi Aarti", "सप्तर्षि आरती", 19 * 60, 20 * 60 + 15, "Vedic Aarti performed jointly by seven priests representing the Saptarishis."),
                TempleNitiSlot("kashi_shringar", "Shringar Bhog & Shayan Aarti", "शृंगार एवं शयन आरती", 21 * 60, 23 * 60, "Night floral shringar and peaceful closing Shayan Aarti.")
            )
        ),
        TempleProfile(
            id = "tirupati_balaji",
            name = "Tirumala Venkateswara Temple",
            nativeName = "తిరుమల శ్రీ వేంకటేశ్వర స్వామి",
            cityAndState = "Tirumala, Andhra Pradesh",
            presidingDeity = "Sri Venkateswara Swamy (Balaji)",
            traditionNote = "Vaikhanasa Agama rituals conducted on the Seven Hills of Tirumala.",
            majorYatras = listOf("Srivari Brahmotsavam", "Vaikunta Ekadashi", "Ratha Saptami"),
            dailySchedule = listOf(
                TempleNitiSlot("ttd_suprabhatam", "Suprabhatam & Thomala Seva", "సుప్రభాత సేవ", 3 * 60, 5 * 60 + 30, "Sacred Venkatesa Suprabhatam awakening hymn and floral garland seva."),
                TempleNitiSlot("ttd_sarva", "Sarva Darshan & Kalyanotsavam", "సర్వ దర్శనం", 5 * 60 + 30, 17 * 60 + 30, "Continuous darshan, Arjitha Sevas, and Naivedyam bells."),
                TempleNitiSlot("ttd_deepa", "Sahasra Deepalankara Seva", "సహస్ర దీపాలంకార సేవ", 17 * 60 + 30, 19 * 60, "Procession of Utsava Murti illuminated by a thousand oil lamps."),
                TempleNitiSlot("ttd_ekanta", "Ratri Kainkaryam & Ekanta Seva", "ఏకాంత సేవ", 19 * 60, 23 * 60 + 30, "Evening darshan concluding with Annamacharya lullaby Ekanta Seva.")
            )
        ),
        TempleProfile(
            id = "somnath_jyotirlinga",
            name = "Shree Somnath Mahadev",
            nativeName = "શ્રી સોમનાથ મહાદેવ",
            cityAndState = "Prabhas Patan, Gujarat",
            presidingDeity = "Shree Somnath (Adi Jyotirlinga)",
            traditionNote = "First among the twelve Adi Jyotirlingas overlooking the Arabian Sea.",
            majorYatras = listOf("Maha Shivaratri", "Kartik Purnima Fair", "Shravan Maas"),
            dailySchedule = listOf(
                TempleNitiSlot("som_pratah", "Pratah Aarti & Darshan", "પ્રભાત આરતી", 6 * 60, 11 * 60 + 45, "Morning temple opening and 7:00 AM Pratah Aarti."),
                TempleNitiSlot("som_madhyahna", "Madhyahna Aarti", "મધ્યાહ્ન આરતી", 11 * 60 + 45, 13 * 60, "Noon Mahapuja and conch-blowing Aarti."),
                TempleNitiSlot("som_afternoon", "Afternoon Darshan", "દર્શન", 13 * 60, 18 * 60 + 45, "Open darshan and Bilva Patra offering."),
                TempleNitiSlot("som_sandhya", "Sandhya Aarti & Sound Show", "સંધ્યા આરતી", 18 * 60 + 45, 22 * 60, "7:00 PM coastal Sandhya Aarti followed by Jay Somnath light show.")
            )
        ),
        TempleProfile(
            id = "kamakhya_assam",
            name = "Maa Kamakhya Shakti Peetha",
            nativeName = "মা কামাখ্যা মন্দিৰ",
            cityAndState = "Guwahati, Assam",
            presidingDeity = "Maa Kamakhya Devi",
            traditionNote = "Venerated Shakti Peetha atop Nilachal Hill overlooking the Brahmaputra.",
            majorYatras = listOf("Ambubachi Mela", "Sharadiya Durga Puja", "Manasha Puja"),
            dailySchedule = listOf(
                TempleNitiSlot("kam_snana", "Snana & Nitya Puja", "নিত্য পূজা", 5 * 60 + 30, 8 * 60, "Morning sanctum purification and daily Devi rituals.", isDarshanOpen = false),
                TempleNitiSlot("kam_darshan_am", "Morning Sarva Darshan", "প্ৰাতঃ দৰ্শন", 8 * 60, 13 * 60, "Open garbhagriha darshan for devotees."),
                TempleNitiSlot("kam_bhog", "Madhyahna Bhog Break", "মধ্যাহ্ন ভোগ", 13 * 60, 14 * 60 + 30, "Afternoon Devi Prasad offering.", isDarshanOpen = false),
                TempleNitiSlot("kam_evening", "Afternoon Darshan & Sandhya Aarti", "সন্ধ্যা আৰতি", 14 * 60 + 30, 17 * 60 + 30, "Afternoon darshan closing with sunset Sandhya Aarti.")
            )
        ),
        TempleProfile(
            id = "meenakshi_madurai",
            name = "Arulmigu Meenakshi Sundareswarar",
            nativeName = "மீனாட்சி அம்மன் கோவில்",
            cityAndState = "Madurai, Tamil Nadu",
            presidingDeity = "Goddess Meenakshi & Lord Sundareswarar",
            traditionNote = "Six classical Agamic Kala Pujas performed daily in the temple city of Madurai.",
            majorYatras = listOf("Chithirai Thiruvizha", "Aadi Mulaikottu", "Thai Poosam"),
            dailySchedule = listOf(
                TempleNitiSlot("mad_morning", "Thiruvanandal & Kala Sandhi", "திருவனந்தல் & கால சந்தி", 5 * 60, 12 * 60 + 30, "Morning awakening puja, Uchikala abhishekam, and open darshan."),
                TempleNitiSlot("mad_break", "Midday Closing", "மதிய இடைவேளை", 12 * 60 + 30, 16 * 60, "Sanctum closed between Uchikala and Sayarakshai.", isDarshanOpen = false),
                TempleNitiSlot("mad_evening", "Sayarakshai & Ardhajama", "சாயரட்சை & அர்த்தஜாமம்", 16 * 60, 21 * 60, "Evening deeparadhana and open corridor darshan."),
                TempleNitiSlot("mad_palliarai", "Palliarai Procession Puja", "பள்ளியறை பூஜை", 21 * 60, 22 * 60, "Sacred silver palanquin night procession of Sundareswarar to Meenakshi's shrine.")
            )
        )
    )

    fun currentIstMinuteOfDay(): Int {
        val istCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
        return istCal.get(Calendar.HOUR_OF_DAY) * 60 + istCal.get(Calendar.MINUTE)
    }

    fun computeLiveStatuses(istMinuteOfDay: Int = currentIstMinuteOfDay()): List<LiveTempleNitiStatus> {
        val safeMinute = ((istMinuteOfDay % 1440) + 1440) % 1440
        val currentLabel = "${formatMinutesIst(safeMinute)} IST"

        return TEMPLES.map { temple ->
            val slots = temple.dailySchedule.sortedBy { it.startMinuteOfDay }
            val active = slots.firstOrNull { safeMinute in it.startMinuteOfDay until it.endMinuteOfDay }
            val next = slots.firstOrNull { it.startMinuteOfDay > safeMinute } ?: slots.first()
            val minutesUntilNext = if (next.startMinuteOfDay > safeMinute) {
                next.startMinuteOfDay - safeMinute
            } else {
                (1440 - safeMinute) + next.startMinuteOfDay
            }
            val progress = if (active != null && active.endMinuteOfDay > active.startMinuteOfDay) {
                ((safeMinute - active.startMinuteOfDay).toFloat() /
                    (active.endMinuteOfDay - active.startMinuteOfDay).toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }

            LiveTempleNitiStatus(
                temple = temple,
                currentIstTimeLabel = currentLabel,
                activeSlot = active,
                nextSlot = next,
                minutesUntilNext = minutesUntilNext,
                activeProgressFraction = progress,
                isDarshanOpenNow = active?.isDarshanOpen == true
            )
        }
    }
}
