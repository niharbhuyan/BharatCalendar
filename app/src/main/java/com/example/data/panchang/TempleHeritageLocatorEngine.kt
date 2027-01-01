package com.example.data.panchang

import android.net.Uri
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class TempleHeritageCategory(val id: String, val label: String) {
    ALL("all", "All Sacred Sites"),
    JYOTIRLINGA("jyotirlinga", "Jyotirlingas"),
    SHAKTI_PEETHA("shakti_peetha", "Shakti Peethas"),
    VAISHNAVA_DHAM("vaishnava_dham", "Char Dham & Major"),
    HERITAGE_TEMPLE("heritage", "UNESCO Heritage")
}

enum class TempleRegionFilter(val id: String, val label: String) {
    ALL("all", "Pan-India"),
    NORTH("north", "North"),
    EAST("east", "East"),
    WEST("west", "West"),
    SOUTH("south", "South"),
    CENTRAL("central", "Central")
}

data class TempleFestivalSchedule(
    val festivalName: String,
    val seasonLabel: String,
    val significance: String,
    val darshanAdvisory: String
)

data class TempleHeritageSite(
    val id: String,
    val name: String,
    val nativeName: String,
    val cityState: String,
    val region: TempleRegionFilter,
    val category: TempleHeritageCategory,
    val latitude: Double,
    val longitude: Double,
    val presidingDeity: String,
    val architecturalHeritage: String,
    val darshanTimings: String,
    val liveDarshanUrl: String,
    val liveDarshanLabel: String,
    val nitiProfileId: String? = null,
    val festivalSchedules: List<TempleFestivalSchedule>,
    val mapsPlaceQuery: String
)

data class LocatedTempleSite(
    val site: TempleHeritageSite,
    val distanceKm: Double,
    val bearingDegrees: Double,
    val cardinalDirection: String,
    val formattedDistance: String,
    val liveNitiStatus: LiveTempleNitiStatus?
)

/**
 * Pure JVM GPS proximity & heritage catalog engine for famous Indian temples and UNESCO
 * sacred heritage monuments with festival calendars, official Live Darshan portals,
 * and Google Maps deep-link generators.
 */
object TempleHeritageLocatorEngine {

    private const val EARTH_RADIUS_KM = 6371.0

    val SITES: List<TempleHeritageSite> = listOf(
        TempleHeritageSite(
            id = "puri_srimandira",
            name = "Shree Jagannath Temple (Srimandira)",
            nativeName = "ଶ୍ରୀମନ୍ଦିର, ପୁରୀ",
            cityState = "Puri, Odisha",
            region = TempleRegionFilter.EAST,
            category = TempleHeritageCategory.VAISHNAVA_DHAM,
            latitude = 19.8049,
            longitude = 85.8179,
            presidingDeity = "Shree Jagannath, Balabhadra & Devi Subhadra",
            architecturalHeritage = "12th-century Kalinga Nagara Shikhar (Char Dham East)",
            darshanTimings = "5:00 AM – 11:00 PM IST (Pahuda break 2:00 PM – 4:30 PM)",
            liveDarshanUrl = "https://www.shreejagannatha.in/",
            liveDarshanLabel = "Shree Jagannatha Portal & Niti Stream",
            nitiProfileId = "puri_srimandira",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Rath Yatra & Bahuda Yatra",
                    seasonLabel = "Ashadha Shukla Dwitiya (Jun–Jul)",
                    significance = "Grand chariot procession of the Holy Trinity along Bada Danda.",
                    darshanAdvisory = "Sahanamela & Gundicha Temple Pahandi access starts at dawn."
                ),
                TempleFestivalSchedule(
                    festivalName = "Devasnana Purnima & Chandan Yatra",
                    seasonLabel = "Vaishakha – Jyeshtha (May–Jun)",
                    significance = "42-day Chandan Yatra & 108-pitcher ceremonial bath at Snana Bedi.",
                    darshanAdvisory = "Hati Besha darshan draws highest crowds midday."
                ),
                TempleFestivalSchedule(
                    festivalName = "Kartika Purnima & Suna Besha",
                    seasonLabel = "Kartika Month (Oct–Nov)",
                    significance = "Golden attire adornment & Panchuka sacred week.",
                    darshanAdvisory = "Arrive before Mangala Alati (5:00 AM) for smooth Singhadwara entry."
                )
            ),
            mapsPlaceQuery = "Shree Jagannath Temple Puri"
        ),
        TempleHeritageSite(
            id = "konark_sun_temple",
            name = "Konark Sun Temple (Surya Deula)",
            nativeName = "କୋଣାର୍କ ସୂର୍ଯ୍ୟ ମନ୍ଦିର",
            cityState = "Konark, Odisha",
            region = TempleRegionFilter.EAST,
            category = TempleHeritageCategory.HERITAGE_TEMPLE,
            latitude = 19.8876,
            longitude = 86.0945,
            presidingDeity = "Surya Narayana (Cosmic Sun Chariot)",
            architecturalHeritage = "13th-century UNESCO World Heritage 24-Wheel Stone Chariot",
            darshanTimings = "6:00 AM – 8:00 PM IST · Sunrise alignment at Natamandira",
            liveDarshanUrl = "https://asi.nic.in/",
            liveDarshanLabel = "ASI Heritage Info & Light Show Portal",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Magha Saptami & Chandrabhaga Snan",
                    seasonLabel = "Magha Shukla Saptami (Jan–Feb)",
                    significance = "Sacred dawn sea-bath at Chandrabhaga followed by Sunrise Darshan.",
                    darshanAdvisory = "Sunrise gathers thousands before 6:00 AM on Chandrabhaga coast."
                ),
                TempleFestivalSchedule(
                    festivalName = "Konark Dance & International Sand Festival",
                    seasonLabel = "December 1 – December 5",
                    significance = "Classical Odissi, Bharatanatyam, and Kathak tribute in open-air Natamandira backdrop.",
                    darshanAdvisory = "Evening heritage illumination 6:30 PM – 8:00 PM IST."
                )
            ),
            mapsPlaceQuery = "Konark Sun Temple Odisha"
        ),
        TempleHeritageSite(
            id = "lingaraj_bhubaneswar",
            name = "Shree Lingaraj Temple",
            nativeName = "ଶ୍ରୀ ଲିଙ୍ଗରାଜ ମନ୍ଦିର",
            cityState = "Bhubaneswar, Odisha",
            region = TempleRegionFilter.EAST,
            category = TempleHeritageCategory.HERITAGE_TEMPLE,
            latitude = 20.2382,
            longitude = 85.8338,
            presidingDeity = "Lord Harihara (Tribhubaneswar)",
            architecturalHeritage = "11th-century Somavamsi Kalinga Temple Architecture (55m Deula)",
            darshanTimings = "5:30 AM – 9:30 PM IST (Midday Pahuda 12:00 PM – 3:30 PM)",
            liveDarshanUrl = "https://odishatourism.gov.in/",
            liveDarshanLabel = "Ekamra Kshetra Heritage Portal",
            nitiProfileId = "lingaraj_bbsr",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Maha Shivaratri (Mahadeepa)",
                    seasonLabel = "Phalguna Krishna Chaturdashi (Feb–Mar)",
                    significance = "Night-long Jagara culminating in the sacred Mahadeepa atop the 55m spire.",
                    darshanAdvisory = "Mahadeepa typically ascends at ~10:00 PM IST."
                ),
                TempleFestivalSchedule(
                    festivalName = "Ashokastami Rukuna Rath Yatra",
                    seasonLabel = "Chaitra Shukla Ashtami (Mar–Apr)",
                    significance = "Unique non-reversing chariot procession of Lord Lingaraj.",
                    darshanAdvisory = "Chariot moves from Lingaraj to Mausima Temple afternoon."
                )
            ),
            mapsPlaceQuery = "Lingaraj Temple Bhubaneswar"
        ),
        TempleHeritageSite(
            id = "kashi_vishwanath",
            name = "Shree Kashi Vishwanath Dham",
            nativeName = "श्री काशी विश्वनाथ धाम",
            cityState = "Varanasi, Uttar Pradesh",
            region = TempleRegionFilter.NORTH,
            category = TempleHeritageCategory.JYOTIRLINGA,
            latitude = 25.3109,
            longitude = 83.0107,
            presidingDeity = "Baba Vishwanath (Jyotirlinga)",
            architecturalHeritage = "Ancient Jyotirlinga & 18th-century Gold-Plated Spire on Ganga Corridor",
            darshanTimings = "3:00 AM – 11:00 PM IST · 5 Daily Aartis",
            liveDarshanUrl = "https://www.shrikashivishwanath.org/online/live_darshan",
            liveDarshanLabel = "Official Kashi Vishwanath Live Darshan",
            nitiProfileId = "kashi_vishwanath",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Dev Deepawali & Ganga Mahotsav",
                    seasonLabel = "Kartika Purnima (Nov)",
                    significance = "Over a million earthen diyas illuminate all 84 Ganga ghats and Dham corridor.",
                    darshanAdvisory = "Ganga Ghat Aarti begins 5:30 PM IST; pre-book Sugam Darshan."
                ),
                TempleFestivalSchedule(
                    festivalName = "Maha Shivaratri & Rangbhari Ekadashi",
                    seasonLabel = "Phalguna Month (Feb–Mar)",
                    significance = "All-night Chatur Prahara Rudrabhishek and Gauna celebration.",
                    darshanAdvisory = "Continuous darshan for 36+ hours with queue regulation."
                )
            ),
            mapsPlaceQuery = "Shri Kashi Vishwanath Temple Varanasi"
        ),
        TempleHeritageSite(
            id = "ram_mandir_ayodhya",
            name = "Shree Ram Janmabhoomi Mandir",
            nativeName = "श्री राम जन्मभूमि मंदिर",
            cityState = "Ayodhya, Uttar Pradesh",
            region = TempleRegionFilter.NORTH,
            category = TempleHeritageCategory.VAISHNAVA_DHAM,
            latitude = 26.7956,
            longitude = 82.1944,
            presidingDeity = "Shree Balak Ram Lalla",
            architecturalHeritage = "Traditional Nagara Pink Bansi Paharpur Sandstone Architecture",
            darshanTimings = "6:30 AM – 10:00 PM IST · Shringar, Bhog & Shayan Aartis",
            liveDarshanUrl = "https://srjbtkshetra.org/",
            liveDarshanLabel = "SRJBT Kshetra Live Aarti & Passes",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Shree Ram Navami Surya Tilak",
                    seasonLabel = "Chaitra Shukla Navami (Mar–Apr)",
                    significance = "Midday optical Surya Tilak crowns Ram Lalla's forehead at 12:00 Noon.",
                    darshanAdvisory = "Extended 19-hour darshan; online Sugam passes open weeks prior."
                ),
                TempleFestivalSchedule(
                    festivalName = "Ayodhya Deepotsav",
                    seasonLabel = "Kartika Amavasya (Diwali · Oct–Nov)",
                    significance = "Record millions of lamps lit along Saryu Ram Ki Paidi.",
                    darshanAdvisory = "Saryu Aarti and evening Ram Darbar darshan peak around 6:00 PM."
                )
            ),
            mapsPlaceQuery = "Shri Ram Janmabhoomi Mandir Ayodhya"
        ),
        TempleHeritageSite(
            id = "kedarnath_dham",
            name = "Shree Kedarnath Jyotirlinga",
            nativeName = "श्री केदारनाथ धाम",
            cityState = "Rudraprayag, Uttarakhand",
            region = TempleRegionFilter.NORTH,
            category = TempleHeritageCategory.JYOTIRLINGA,
            latitude = 30.7352,
            longitude = 79.0669,
            presidingDeity = "Lord Kedarnath (Himalayan Jyotirlinga)",
            architecturalHeritage = "8th-century Adi Shankaracharya Stone Sanctum at 3,583m Altitude",
            darshanTimings = "4:00 AM – 9:00 PM IST (May–Nov Yatra Season)",
            liveDarshanUrl = "https://badrinath-kedarnath.gov.in/",
            liveDarshanLabel = "BKTC Official Yatra & Puja Portal",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Kapat Opening (Akshaya Tritiya) & Bhai Dooj Closing",
                    seasonLabel = "May – November",
                    significance = "Seasonal opening and winter Doli procession down to Ukhimath.",
                    darshanAdvisory = "Biometric Char Dham Yatra registration mandatory prior to Gaurikund trek."
                ),
                TempleFestivalSchedule(
                    festivalName = "Shravan & Annakut Bhathotsav",
                    seasonLabel = "Jul – Oct",
                    significance = "Sacred mountain monsoon Rudrabhishek and autumn Annakut.",
                    darshanAdvisory = "Morning Kakad & Shringar Aarti 4:00 AM – 6:30 AM IST."
                )
            ),
            mapsPlaceQuery = "Kedarnath Temple Uttarakhand"
        ),
        TempleHeritageSite(
            id = "badrinath_dham",
            name = "Shree Badrinath Dham",
            nativeName = "श्री बद्रीनाथ धाम",
            cityState = "Chamoli, Uttarakhand",
            region = TempleRegionFilter.NORTH,
            category = TempleHeritageCategory.VAISHNAVA_DHAM,
            latitude = 30.7447,
            longitude = 79.4912,
            presidingDeity = "Shree Badrinarayan (Char Dham North)",
            architecturalHeritage = "Garhwal Painted Facade & Tapt Kund Geothermal Springs",
            darshanTimings = "4:30 AM – 9:00 PM IST (May–Nov Yatra Season)",
            liveDarshanUrl = "https://badrinath-kedarnath.gov.in/",
            liveDarshanLabel = "BKTC Badrinath Aarti & Status",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Mata Murti Ka Mela & Badri-Kedar Utsav",
                    seasonLabel = "August – September",
                    significance = "Celebration of Lord Badrinath's mother and Himalayan cultural heritage.",
                    darshanAdvisory = "Take sacred Tapt Kund hot-spring bath prior to Abhishek Darshan."
                )
            ),
            mapsPlaceQuery = "Badrinath Temple Uttarakhand"
        ),
        TempleHeritageSite(
            id = "vaishno_devi",
            name = "Shree Mata Vaishno Devi Bhawan",
            nativeName = "श्री माता वैष्णो देवी भवन",
            cityState = "Katra, Jammu & Kashmir",
            region = TempleRegionFilter.NORTH,
            category = TempleHeritageCategory.SHAKTI_PEETHA,
            latitude = 33.0308,
            longitude = 74.9490,
            presidingDeity = "Maa Vaishnavi (Maha Kali, Mahalakshmi, Maha Saraswati)",
            architecturalHeritage = "Sacred Trikuta Mountain Holy Cave Pindi Darshan (5,200 ft)",
            darshanTimings = "24 Hours Open (Atka Aarti pauses 6:20 AM – 8:00 AM & 7:20 PM – 8:30 PM)",
            liveDarshanUrl = "https://www.maavaishnodevi.org/",
            liveDarshanLabel = "SMVDSB Official Atka Aarti & Yatra",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Chaitra & Sharadiya Navratri Mahotsav",
                    seasonLabel = "Mar–Apr & Sep–Oct",
                    significance = "Grand floral Bhawan decor, Sahasra Chandi Yagya & Bhajan Sandhya in Katra.",
                    darshanAdvisory = "Generate RFID Yatra Parchi online or at Katra counter before Banganga."
                )
            ),
            mapsPlaceQuery = "Shri Mata Vaishno Devi Temple Katra"
        ),
        TempleHeritageSite(
            id = "golden_temple_amritsar",
            name = "Sri Harmandir Sahib (Golden Temple)",
            nativeName = "ਸ੍ਰੀ ਹਰਿਮੰਦਰ ਸਾਹਿਬ",
            cityState = "Amritsar, Punjab",
            region = TempleRegionFilter.NORTH,
            category = TempleHeritageCategory.HERITAGE_TEMPLE,
            latitude = 31.6200,
            longitude = 74.8765,
            presidingDeity = "Sri Guru Granth Sahib Ji (Sanctum in Amrit Sarovar)",
            architecturalHeritage = "16th-century Marble & 24K Gold-Plated Sarovar Shrine",
            darshanTimings = "Open 24 Hours · Palki Sahib 4:00 AM & 10:00 PM IST",
            liveDarshanUrl = "https://sgpc.net/",
            liveDarshanLabel = "SGPC Live Gurbani Kirtan Stream",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Vaisakhi & Bandi Chhor Divas (Diwali)",
                    seasonLabel = "April 13/14 & Oct–Nov",
                    significance = "Illuminated Amrit Sarovar with fireworks, Kirtan, and Guru Ka Langar.",
                    darshanAdvisory = "Palki Sahib & Hukamnama at Amrit Vela (~4:00 AM) offers tranquil darshan."
                ),
                TempleFestivalSchedule(
                    festivalName = "Guru Nanak Gurpurab",
                    seasonLabel = "Kartika Purnima (Nov)",
                    significance = "Deepmala illumination and Akhand Path culmination.",
                    darshanAdvisory = "Cover head respectfully and walk barefoot around the Parikrama."
                )
            ),
            mapsPlaceQuery = "Sri Harmandir Sahib Golden Temple Amritsar"
        ),
        TempleHeritageSite(
            id = "kamakhya_guwahati",
            name = "Maa Kamakhya Shakti Peetha",
            nativeName = "মা কামাখ্যা মন্দিৰ",
            cityState = "Guwahati, Assam",
            region = TempleRegionFilter.EAST,
            category = TempleHeritageCategory.SHAKTI_PEETHA,
            latitude = 26.1665,
            longitude = 91.7055,
            presidingDeity = "Maa Kamakhya Devi",
            architecturalHeritage = "Nilachal Architecture Bee-Hive Shikhara (Adi Shakti Peetha)",
            darshanTimings = "8:00 AM – 1:00 PM & 2:30 PM – 5:30 PM IST",
            liveDarshanUrl = "https://www.maakamakhya.org/",
            liveDarshanLabel = "Kamakhya Devalaya Portal",
            nitiProfileId = "kamakhya_assam",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Ambubachi Mela",
                    seasonLabel = "June (Aashadh / Mithuna Sankranti)",
                    significance = "Major Tantric Shakti confluence celebrating Goddess Earth's annual cycle.",
                    darshanAdvisory = "Garbhagriha closes for 3 days before reopening on Nivritti morning."
                ),
                TempleFestivalSchedule(
                    festivalName = "Sharadiya Durga & Manasha Puja",
                    seasonLabel = "Sep–Oct & Jul–Aug",
                    significance = "16-day Kumari Puja and traditional Kamakhya Devi rituals.",
                    darshanAdvisory = "Sunrise VIP / General queue passes open at Nilachal gate."
                )
            ),
            mapsPlaceQuery = "Kamakhya Temple Guwahati Assam"
        ),
        TempleHeritageSite(
            id = "kalighat_kolkata",
            name = "Kalighat Kali Shakti Peetha",
            nativeName = "কালীঘাট কালী মন্দির",
            cityState = "Kolkata, West Bengal",
            region = TempleRegionFilter.EAST,
            category = TempleHeritageCategory.SHAKTI_PEETHA,
            latitude = 22.5204,
            longitude = 88.3420,
            presidingDeity = "Maa Dakshina Kali",
            architecturalHeritage = "1809 Aatchala Bengal Temple Architecture (51 Shakti Peethas)",
            darshanTimings = "5:00 AM – 2:00 PM & 5:00 PM – 10:30 PM IST",
            liveDarshanUrl = "https://kalighattemple.com/",
            liveDarshanLabel = "Kalighat Temple Seva & Timings",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Poila Boishakh & Kali Puja (Deepanwita Amavasya)",
                    seasonLabel = "Mid-April & Oct–Nov",
                    significance = "Midnight Shyama Puja and Bengali New Year Halkhata blessings.",
                    darshanAdvisory = "Early morning Mangala Arati avoids peak queue wait."
                )
            ),
            mapsPlaceQuery = "Kalighat Kali Temple Kolkata"
        ),
        TempleHeritageSite(
            id = "somnath_veraval",
            name = "Shree Somnath Jyotirlinga",
            nativeName = "શ્રી સોમનાથ મહાદેવ",
            cityState = "Prabhas Patan, Gujarat",
            region = TempleRegionFilter.WEST,
            category = TempleHeritageCategory.JYOTIRLINGA,
            latitude = 20.8880,
            longitude = 70.4012,
            presidingDeity = "Shree Somnath Mahadev (First Jyotirlinga)",
            architecturalHeritage = "Chalukya Kailash Mahameru Prasad Facing the Arabian Sea",
            darshanTimings = "6:00 AM – 10:00 PM IST · Aartis at 7 AM, 12 PM & 7 PM",
            liveDarshanUrl = "https://somnath.org/",
            liveDarshanLabel = "Shree Somnath Trust Live Darshan",
            nitiProfileId = "somnath_jyotirlinga",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Kartik Purnima Fair & Maha Shivaratri",
                    seasonLabel = "Nov & Feb–Mar",
                    significance = "Moonlight darshan over the sea during Kartik Purnima & 42-hr Shivaratri.",
                    darshanAdvisory = "Stay for 7:00 PM Sandhya Aarti & Jay Somnath Light-Sound Show."
                )
            ),
            mapsPlaceQuery = "Somnath Temple Gujarat"
        ),
        TempleHeritageSite(
            id = "siddhivinayak_mumbai",
            name = "Shree Siddhivinayak Ganapati",
            nativeName = "श्री सिद्धिविनायक गणपती",
            cityState = "Prabhadevi, Mumbai, Maharashtra",
            region = TempleRegionFilter.WEST,
            category = TempleHeritageCategory.VAISHNAVA_DHAM,
            latitude = 19.0169,
            longitude = 72.8304,
            presidingDeity = "Shree Siddhivinayak Ganesha",
            architecturalHeritage = "1801 Heritage Sanctum with Gold-Plated Inner Dome",
            darshanTimings = "5:30 AM – 9:50 PM IST (Extended Tuesdays)",
            liveDarshanUrl = "https://www.siddhivinayak.org/live-darshan/",
            liveDarshanLabel = "Siddhivinayak Live Darshan Stream",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Angaraki Sankashti & Ganesh Chaturthi",
                    seasonLabel = "Tuesday Krishna Chaturthi & Aug–Sep",
                    significance = "Auspicious Tuesday Sankashti & 10-day Ganeshotsav Aartis.",
                    darshanAdvisory = "Kakad Aarti at 5:30 AM and Shej Aarti at 9:50 PM IST."
                )
            ),
            mapsPlaceQuery = "Siddhivinayak Temple Mumbai"
        ),
        TempleHeritageSite(
            id = "ellora_kailasa",
            name = "Ellora Kailasa Rock-Cut Temple",
            nativeName = "कैलास लेणी, वेरूळ",
            cityState = "Chhatrapati Sambhajinagar, Maharashtra",
            region = TempleRegionFilter.WEST,
            category = TempleHeritageCategory.HERITAGE_TEMPLE,
            latitude = 20.0238,
            longitude = 75.1790,
            presidingDeity = "Lord Shiva (Cave 16 Mount Kailash Monolith)",
            architecturalHeritage = "8th-century Rashtrakuta UNESCO World Heritage Single-Rock Carve",
            darshanTimings = "6:00 AM – 6:00 PM IST (Closed Tuesdays)",
            liveDarshanUrl = "https://asi.nic.in/",
            liveDarshanLabel = "UNESCO & ASI Ellora Cave 16 Guide",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Ellora-Ajanta Cultural Festival & Maha Shivaratri",
                    seasonLabel = "Feb–Mar",
                    significance = "Classical music & dance near nearby Grishneshwar Jyotirlinga (1 km away).",
                    darshanAdvisory = "Combine Cave 16 morning visit with Grishneshwar Jyotirlinga Sandhya Aarti."
                )
            ),
            mapsPlaceQuery = "Kailasa Temple Ellora Caves"
        ),
        TempleHeritageSite(
            id = "mahakaleshwar_ujjain",
            name = "Shree Mahakaleshwar Jyotirlinga",
            nativeName = "श्री महाकालेश्वर ज्योतिर्लिंग",
            cityState = "Ujjain, Madhya Pradesh",
            region = TempleRegionFilter.CENTRAL,
            category = TempleHeritageCategory.JYOTIRLINGA,
            latitude = 23.1828,
            longitude = 75.7682,
            presidingDeity = "Baba Mahakal (Dakshinamukhi Jyotirlinga)",
            architecturalHeritage = "5-Level Maratha-Bhumija Complex & Mahakal Lok Corridor",
            darshanTimings = "4:00 AM – 11:00 PM IST · Bhasma Aarti 4:00 AM",
            liveDarshanUrl = "https://shrimahakaleshwar.com/",
            liveDarshanLabel = "Mahakaleshwar Live Bhasma Aarti & Bookings",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Shravan Sawari & Maha Shivaratri",
                    seasonLabel = "Jul–Aug & Feb–Mar",
                    significance = "Royal palanquin Sawari every Shravan Somvar and Navaratri of Shiva.",
                    darshanAdvisory = "Book Bhasma Aarti online days ahead; Mahakal Lok open until 10:00 PM."
                )
            ),
            mapsPlaceQuery = "Mahakaleshwar Jyotirlinga Ujjain"
        ),
        TempleHeritageSite(
            id = "khajuraho_kandariya",
            name = "Khajuraho Kandariya Mahadeva Complex",
            nativeName = "कंदरिया महादेव मंदिर, खजुराहो",
            cityState = "Khajuraho, Madhya Pradesh",
            region = TempleRegionFilter.CENTRAL,
            category = TempleHeritageCategory.HERITAGE_TEMPLE,
            latitude = 24.8529,
            longitude = 79.9196,
            presidingDeity = "Lord Shiva (Chandela UNESCO Monument)",
            architecturalHeritage = "11th-century UNESCO World Heritage Nagara Sandstone Masterpiece",
            darshanTimings = "6:00 AM – 6:00 PM IST · Western Group Temples",
            liveDarshanUrl = "https://asi.nic.in/",
            liveDarshanLabel = "UNESCO Khajuraho Heritage Info",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Khajuraho Dance Festival & Shivaratri",
                    seasonLabel = "February 20 – February 26",
                    significance = "Week-long classical dance showcase against floodlit sandstone Shikharas.",
                    darshanAdvisory = "Visit at golden sunrise (6:30 AM) or sunset sound show."
                )
            ),
            mapsPlaceQuery = "Kandariya Mahadeva Temple Khajuraho"
        ),
        TempleHeritageSite(
            id = "tirupati_tirumala",
            name = "Tirumala Sri Venkateswara Temple",
            nativeName = "తిరుమల శ్రీ వేంకటేశ్వర స్వామి",
            cityState = "Tirumala, Andhra Pradesh",
            region = TempleRegionFilter.SOUTH,
            category = TempleHeritageCategory.VAISHNAVA_DHAM,
            latitude = 13.6833,
            longitude = 79.3472,
            presidingDeity = "Sri Venkateswara Swamy (Balaji)",
            architecturalHeritage = "Dravidian Ananda Nilayam Gold Vimana atop Seshachalam Hills",
            darshanTimings = "3:00 AM – 11:30 PM IST · Suprabhatam to Ekanta Seva",
            liveDarshanUrl = "https://www.tirumala.org/",
            liveDarshanLabel = "TTD Official Portal & SVBC Live Darshan",
            nitiProfileId = "tirupati_balaji",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Srivari Salakatla Brahmotsavam",
                    seasonLabel = "Ashwin Month (Sep–Oct)",
                    significance = "9-day Vahana Sevas including Garuda Vahana & Chakra Snanam.",
                    darshanAdvisory = "Reserve Special Entry / Sarva Darshan tokens via TTD app."
                ),
                TempleFestivalSchedule(
                    festivalName = "Vaikunta Ekadashi",
                    seasonLabel = "Margashirsha / Pausha Shukla Ekadashi",
                    significance = "10-day Vaikunta Dwara Darshan opening the sacred northern passage.",
                    darshanAdvisory = "Book Vaikunta Dwara tickets well in advance on tirumala.org."
                )
            ),
            mapsPlaceQuery = "Sri Venkateswara Swamy Temple Tirumala"
        ),
        TempleHeritageSite(
            id = "meenakshi_madurai",
            name = "Arulmigu Meenakshi Sundareswarar",
            nativeName = "மீனாட்சி அம்மன் கோவில்",
            cityState = "Madurai, Tamil Nadu",
            region = TempleRegionFilter.SOUTH,
            category = TempleHeritageCategory.SHAKTI_PEETHA,
            latitude = 9.9195,
            longitude = 78.1193,
            presidingDeity = "Goddess Meenakshi & Lord Sundareswarar",
            architecturalHeritage = "14 Towering Painted Gopurams & Thousand-Pillar Hall (Pandya-Nayak)",
            darshanTimings = "5:00 AM – 12:30 PM & 4:00 PM – 10:00 PM IST",
            liveDarshanUrl = "https://maduraimeenakshi.hrce.tn.gov.in/",
            liveDarshanLabel = "HRCE Official Meenakshi Temple Portal",
            nitiProfileId = "meenakshi_madurai",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Chithirai Thiruvizha (Meenakshi Tirukkalyanam)",
                    seasonLabel = "Chaitra / April–May",
                    significance = "Celestial wedding of Meenakshi-Sundareswarar and Ther Chariot Festival.",
                    darshanAdvisory = "Morning Thiruvanandal & night Palliarai Puja (9:00 PM) are deeply serene."
                )
            ),
            mapsPlaceQuery = "Meenakshi Amman Temple Madurai"
        ),
        TempleHeritageSite(
            id = "brihadisvara_thanjavur",
            name = "Brihadisvara Big Temple (Peruvudaiyar)",
            nativeName = "பெருவுடையார் கோவில்",
            cityState = "Thanjavur, Tamil Nadu",
            region = TempleRegionFilter.SOUTH,
            category = TempleHeritageCategory.HERITAGE_TEMPLE,
            latitude = 10.7828,
            longitude = 79.1318,
            presidingDeity = "Lord Brihadisvara (Rajarajeswaram)",
            architecturalHeritage = "1010 CE Chola UNESCO World Heritage 66m Granite Vimana",
            darshanTimings = "6:00 AM – 12:30 PM & 4:00 PM – 8:30 PM IST",
            liveDarshanUrl = "https://hrce.tn.gov.in/",
            liveDarshanLabel = "Great Living Chola Temples HRCE Portal",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Aippasi Annabhishekam & Rajarajan Sadhayam",
                    seasonLabel = "Oct–Nov & Satabhisha Nakshatra",
                    significance = "Sacred cooked-rice Abhishekam of the 13-ft Shiva Lingam.",
                    darshanAdvisory = "Visit late afternoon to watch golden sunlight glow on the granite Vimana."
                )
            ),
            mapsPlaceQuery = "Brihadeeswara Temple Thanjavur"
        ),
        TempleHeritageSite(
            id = "hampi_virupaksha",
            name = "Hampi Sri Virupaksha Temple",
            nativeName = "ಹಂಪಿ ಶ್ರೀ ವಿರೂಪಾಕ್ಷ ದೇವಸ್ಥಾನ",
            cityState = "Hampi, Vijayanagara, Karnataka",
            region = TempleRegionFilter.SOUTH,
            category = TempleHeritageCategory.HERITAGE_TEMPLE,
            latitude = 15.3350,
            longitude = 76.4600,
            presidingDeity = "Lord Virupaksha & Goddess Pampa",
            architecturalHeritage = "7th–16th Century Vijayanagara UNESCO Sacred Pinhole-Shadow Gopuram",
            darshanTimings = "6:00 AM – 1:00 PM & 5:00 PM – 9:00 PM IST",
            liveDarshanUrl = "https://karnatakatourism.org/",
            liveDarshanLabel = "UNESCO Hampi Heritage Portal",
            festivalSchedules = listOf(
                TempleFestivalSchedule(
                    festivalName = "Phalapuja (Virupaksha Car Festival) & Hampi Utsav",
                    seasonLabel = "Feb & Nov",
                    significance = "Grand Hampi Bazaar chariot procession and temple light heritage.",
                    darshanAdvisory = "Check inverted pinhole shadow of the East Gopuram inside Ranga Mandapa."
                )
            ),
            mapsPlaceQuery = "Virupaksha Temple Hampi"
        )
    )

    fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)
        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(rLat1) * cos(rLat2) * sin(dLon / 2.0) * sin(dLon / 2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        return EARTH_RADIUS_KM * c
    }

    fun initialBearingDegrees(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)
        val dLon = Math.toRadians(lon2 - lon1)
        val y = sin(dLon) * cos(rLat2)
        val x = cos(rLat1) * sin(rLat2) - sin(rLat1) * cos(rLat2) * cos(dLon)
        val deg = Math.toDegrees(atan2(y, x))
        return (deg + 360.0) % 360.0
    }

    fun cardinalDirectionFor(bearingDeg: Double): String {
        val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val idx = (((bearingDeg % 360.0) + 360.0) % 360.0 / 45.0).roundToInt() % 8
        return dirs[idx]
    }

    fun formatDistanceKm(distanceKm: Double): String {
        return when {
            distanceKm < 1.0 -> "${(distanceKm * 1000).roundToInt()} m"
            distanceKm < 25.0 -> "${((distanceKm * 10.0).roundToInt() / 10.0)} km"
            else -> "${distanceKm.roundToInt()} km"
        }
    }

    fun locateSites(
        userLat: Double,
        userLon: Double,
        category: TempleHeritageCategory = TempleHeritageCategory.ALL,
        region: TempleRegionFilter = TempleRegionFilter.ALL,
        query: String = "",
        sortNearestFirst: Boolean = true,
        liveStatuses: List<LiveTempleNitiStatus> = TempleNitiScheduleEngine.computeLiveStatuses()
    ): List<LocatedTempleSite> {
        val statusById = liveStatuses.associateBy { it.temple.id }
        val normalizedQuery = query.trim().lowercase()

        val mapped = SITES
            .filter { site ->
                val catOk = category == TempleHeritageCategory.ALL || site.category == category
                val regOk = region == TempleRegionFilter.ALL || site.region == region
                val queryOk = normalizedQuery.isBlank() ||
                    site.name.lowercase().contains(normalizedQuery) ||
                    site.cityState.lowercase().contains(normalizedQuery) ||
                    site.presidingDeity.lowercase().contains(normalizedQuery) ||
                    site.architecturalHeritage.lowercase().contains(normalizedQuery) ||
                    site.festivalSchedules.any { it.festivalName.lowercase().contains(normalizedQuery) }
                catOk && regOk && queryOk
            }
            .map { site ->
                val distKm = haversineDistanceKm(userLat, userLon, site.latitude, site.longitude)
                val bearing = initialBearingDegrees(userLat, userLon, site.latitude, site.longitude)
                LocatedTempleSite(
                    site = site,
                    distanceKm = distKm,
                    bearingDegrees = bearing,
                    cardinalDirection = cardinalDirectionFor(bearing),
                    formattedDistance = formatDistanceKm(distKm),
                    liveNitiStatus = site.nitiProfileId?.let { statusById[it] }
                )
            }

        return if (sortNearestFirst) {
            mapped.sortedBy { it.distanceKm }
        } else {
            mapped
        }
    }

    fun googleMapsGeoUri(site: TempleHeritageSite): String {
        val encoded = Uri.encode("${site.name}, ${site.cityState}")
        return "geo:${site.latitude},${site.longitude}?q=${site.latitude},${site.longitude}($encoded)"
    }

    fun googleMapsSearchUrl(site: TempleHeritageSite): String {
        val encoded = Uri.encode(site.mapsPlaceQuery)
        return "https://www.google.com/maps/search/?api=1&query=$encoded"
    }

    fun googleMapsDirectionsUrl(site: TempleHeritageSite): String {
        return "https://www.google.com/maps/dir/?api=1&destination=${site.latitude},${site.longitude}&travelmode=driving"
    }

    fun googleMapsNearbyTemplesGeoUri(userLat: Double, userLon: Double): String {
        return "geo:$userLat,$userLon?q=Hindu+Temple"
    }

    fun googleMapsNearbyTemplesWebUrl(userLat: Double, userLon: Double): String {
        return "https://www.google.com/maps/search/?api=1&query=Hindu+Temple+near+$userLat,$userLon"
    }
}
