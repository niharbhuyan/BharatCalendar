package com.example.data.holidays

/**
 * Geographic and cultural zones of India grouping all 28 States and 8 Union Territories
 * so users can explore regional holidays and traditions across the country.
 */
enum class IndianRegionZone(
    val displayName: String,
    val shortLabel: String,
    val regionalHighlight: String
) {
    ALL(
        displayName = "All Regions",
        shortLabel = "All",
        regionalHighlight = "Pan-India & all 28 States + 8 UTs"
    ),
    PAN_INDIA(
        displayName = "Pan-India",
        shortLabel = "Pan-India",
        regionalHighlight = "Celebrated nationwide across communities"
    ),
    NORTH(
        displayName = "North India",
        shortLabel = "North",
        regionalHighlight = "Delhi, Punjab, UP, Rajasthan, J&K, Himachal, Ladakh"
    ),
    SOUTH(
        displayName = "South India",
        shortLabel = "South",
        regionalHighlight = "Tamil Nadu, Kerala, Karnataka, Andhra Pradesh, Telangana"
    ),
    EAST(
        displayName = "East India",
        shortLabel = "East",
        regionalHighlight = "West Bengal, Odisha, Bihar, Jharkhand"
    ),
    WEST(
        displayName = "West India",
        shortLabel = "West",
        regionalHighlight = "Maharashtra, Gujarat, Goa, Daman & Diu"
    ),
    CENTRAL(
        displayName = "Central India",
        shortLabel = "Central",
        regionalHighlight = "Madhya Pradesh, Chhattisgarh"
    ),
    NORTH_EAST(
        displayName = "North-East India",
        shortLabel = "North-East",
        regionalHighlight = "Assam, Nagaland, Meghalaya, Manipur, Sikkim, Tripura"
    );

    companion object {
        fun zoneForState(state: IndianState): IndianRegionZone = when (state) {
            IndianState.ALL_INDIA -> PAN_INDIA
            IndianState.DELHI,
            IndianState.PUNJAB,
            IndianState.HARYANA,
            IndianState.HIMACHAL_PRADESH,
            IndianState.UTTAR_PRADESH,
            IndianState.UTTARAKHAND,
            IndianState.RAJASTHAN,
            IndianState.CHANDIGARH,
            IndianState.JAMMU_KASHMIR,
            IndianState.LADAKH -> NORTH
            IndianState.TAMIL_NADU,
            IndianState.KERALA,
            IndianState.KARNATAKA,
            IndianState.ANDHRA_PRADESH,
            IndianState.TELANGANA,
            IndianState.PUDUCHERRY,
            IndianState.LAKSHADWEEP -> SOUTH
            IndianState.WEST_BENGAL,
            IndianState.ODISHA,
            IndianState.BIHAR,
            IndianState.JHARKHAND,
            IndianState.ANDAMAN_NICOBAR -> EAST
            IndianState.MAHARASHTRA,
            IndianState.GUJARAT,
            IndianState.GOA,
            IndianState.DADRA_NAGAR_DAMAN_DIU -> WEST
            IndianState.MADHYA_PRADESH,
            IndianState.CHHATTISGARH -> CENTRAL
            IndianState.ASSAM,
            IndianState.ARUNACHAL_PRADESH,
            IndianState.MANIPUR,
            IndianState.MEGHALAYA,
            IndianState.MIZORAM,
            IndianState.NAGALAND,
            IndianState.SIKKIM,
            IndianState.TRIPURA -> NORTH_EAST
        }

        fun statesInZone(zone: IndianRegionZone): List<IndianState> = when (zone) {
            ALL -> IndianState.entries.filter { it != IndianState.ALL_INDIA }
            PAN_INDIA -> listOf(IndianState.ALL_INDIA)
            else -> IndianState.entries.filter { it != IndianState.ALL_INDIA && zoneForState(it) == zone }
        }

        fun matchesHoliday(zone: IndianRegionZone, holiday: HolidayRecord): Boolean {
            return when (zone) {
                ALL -> true
                PAN_INDIA -> holiday.isPanIndia()
                else -> holiday.states.any { state -> state != IndianState.ALL_INDIA && zoneForState(state) == zone }
            }
        }
    }
}

/**
 * Rich cultural guide metadata for Indian regional and pan-Indian festivals.
 */
data class FestivalCulturalProfile(
    val canonicalKey: String,
    val spotlightLabel: String,
    val regionZone: IndianRegionZone,
    val briefDescription: String,
    val celebrationHighlights: List<String>,
    val traditionalGreeting: String,
    val festiveDelicacies: String,
    val isSignatureSpotlight: Boolean = false
)

/**
 * Curated cultural encyclopedia & regional explorer for major Indian festivals across
 * states, regions, and faith/cultural traditions (Diwali, Eid, Pongal, Bihu, Durga Puja,
 * Onam, and 100+ state-level observances).
 */
object RegionalCulturalGuide {

    private val signatureOrder = listOf(
        "diwali",
        "eid_ul_fitr",
        "pongal",
        "bohag_bihu_assam",
        "magh_bihu",
        "durga_puja_ashtami",
        "onam",
        "holi",
        "ganesh_chaturthi",
        "eid_ul_adha",
        "chhath_puja",
        "makar_sankranti",
        "ugadi_gudi_padwa",
        "guru_nanak_jayanti",
        "rath_yatra",
        "hornbill_festival",
        "christmas"
    )

    private val curatedProfiles: Map<String, FestivalCulturalProfile> = listOf(
        FestivalCulturalProfile(
            canonicalKey = "diwali",
            spotlightLabel = "Festival of Lights",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "India's grandest festival of lights celebrating the triumph of light over darkness and righteousness over evil. Observed across India with glowing earthen diyas, vibrant rangoli courtyards, Lakshmi-Ganesha Puja, Kali Puja in Bengal, and Bandi Chhor Divas in the Sikh tradition.",
            celebrationHighlights = listOf(
                "Lighting clay diyas and oil lamps at homes, temples, and doorways",
                "Evening Lakshmi Puja, Kali Puja (East India), and Jain Nirvana celebration of Lord Mahavira",
                "Creating colorful Rangoli / Kolam art and exchanging sweets and gifts with family"
            ),
            traditionalGreeting = "Shubh Deepavali! / Happy Diwali",
            festiveDelicacies = "Kaju Katli, Besan Ladoo, Gujiya, Jalebi, Chakli & Mysore Pak",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "eid_ul_fitr",
            spotlightLabel = "Festival of Breaking the Fast",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "Joyous Islamic festival marking the completion of the holy month of Ramadan with the sighting of the Shawwal crescent moon. Families gather in new attire for morning congregational prayers, give Zakat al-Fitr charity to the needy, and share festive meals.",
            celebrationHighlights = listOf(
                "Morning Eidgah and mosque prayers followed by warm embraces and greetings",
                "Giving Zakat al-Fitr charity and distributing Eidi gifts to children",
                "Hosting relatives and neighbors for sweet vermicelli feasts and Biryani"
            ),
            traditionalGreeting = "Eid Mubarak!",
            festiveDelicacies = "Sheer Khurma, Kimami Sewaiyan, Hyderabadi Biryani & Kebabs",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "eid_ul_adha",
            spotlightLabel = "Festival of Sacrifice",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "Sacred Islamic festival commemorating Prophet Ibrahim's devotion and willingness to obey God, coinciding with the culmination of the annual Hajj pilgrimage. Emphasizes compassion, gratitude, and sharing meals generously with family, neighbors, and those in need.",
            celebrationHighlights = listOf(
                "Special congregational Eid morning prayers across India",
                "Acts of charity and sharing festive meals across three parts: family, neighbors, and the poor",
                "Family visits, prayers for peace, and traditional hospitality"
            ),
            traditionalGreeting = "Eid-ul-Adha Mubarak!",
            festiveDelicacies = "Mutton Biryani, Haleem, Galouti Kebab & Shahi Tukda",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "eid_e_milad",
            spotlightLabel = "Milad-un-Nabi",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "Commemorates the birth anniversary of Prophet Muhammad (PBUH) during the Islamic month of Rabi' al-Awwal. Marked by illuminated mosques, recitations of Naat poetry, scholarly gatherings, and charitable community meals.",
            celebrationHighlights = listOf(
                "Recitations of Seerah (life teachings) and devotional Naat gatherings",
                "Illuminating mosques and community streets with green lights",
                "Distributing sweets, Niyaz meals, and charity to the community"
            ),
            traditionalGreeting = "Eid Milad-un-Nabi Mubarak!",
            festiveDelicacies = "Zarda Pulao, Malida, Firni & Sweet Dates",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "pongal",
            spotlightLabel = "Tamil Harvest Festival",
            regionZone = IndianRegionZone.SOUTH,
            briefDescription = "Four-day Tamil harvest thanksgiving festival honoring Surya (the Sun God), nature, and farm cattle at the start of the auspicious Thai month. Families boil freshly harvested rice with milk and jaggery in decorated clay pots until it overflows, symbolizing abundance.",
            celebrationHighlights = listOf(
                "Cooking sweet Sakkarai Pongal outdoors in clay pots while cheering 'Pongalo Pongal!'",
                "Drawing intricate white rice-flour Kolam designs decorated with fresh sugarcane and turmeric",
                "Four-day celebration: Bhogi, Thai Pongal, Mattu Pongal (honoring cattle), and Kaanum Pongal"
            ),
            traditionalGreeting = "Pongalo Pongal! / Thai Pirandhal Vazhi Pirakkum",
            festiveDelicacies = "Sakkarai Pongal, Ven Pongal, Medu Vada, Avial & Fresh Sugarcane",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "bohag_bihu_assam",
            spotlightLabel = "Assamese Spring & New Year",
            regionZone = IndianRegionZone.NORTH_EAST,
            briefDescription = "Assam's most vibrant spring festival (Rongali Bihu) ushering in the Assamese New Year and agricultural planting season. Celebrated over seven joyful days with energetic Bihu folk dances, dhol drumbeats, pepa horn melodies, and gifting handwoven Gamosa textiles.",
            celebrationHighlights = listOf(
                "Goru Bihu (bathing and honoring cattle) followed by Manuh Bihu (seeking elders' blessings)",
                "Gifting traditional red-and-white handwoven Assamese Gamosa scarves",
                "Open-air Mukoli Bihu folk dance, Husori caroling groups, and traditional community games"
            ),
            traditionalGreeting = "Rongali Bihur Hubechha! (Happy Bohag Bihu)",
            festiveDelicacies = "Til Pitha, Ghila Pitha, Coconut Laru, Doi-Chira & Assamese Jolpan",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "magh_bihu",
            spotlightLabel = "Assamese Harvest Feast",
            regionZone = IndianRegionZone.NORTH_EAST,
            briefDescription = "Assam's mid-winter harvest thanksgiving festival (Bhogali Bihu) celebrating bountiful granaries after the paddy harvest. Communities build thatched bamboo Meji pavilions for Uruka feast nights and light ceremonial bonfires at dawn.",
            celebrationHighlights = listOf(
                "Uruka community feast cooked inside temporary bamboo Bhelaghar huts",
                "Lighting towering Meji bonfires at sunrise with prayers to Agni, the Fire God",
                "Traditional rural sports, folk songs, and sharing homemade rice cakes"
            ),
            traditionalGreeting = "Bhogali Bihur Hubechha! (Happy Magh Bihu)",
            festiveDelicacies = "Sungapitha (bamboo rice cake), Til Pitha, Tekeli Pitha & Komol Saul",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "kati_bihu",
            spotlightLabel = "Assamese Autumn Lamp Festival",
            regionZone = IndianRegionZone.NORTH_EAST,
            briefDescription = "Solemn Assamese agricultural festival (Kongali Bihu) observed in mid-October when rice saplings are growing in the fields. Families light earthen lamps near the Tulsi plant and tall bamboo Akash Banti sky-lanterns over paddy fields to pray for a healthy harvest.",
            celebrationHighlights = listOf(
                "Lighting earthen Saki lamps beside the sacred Tulsi plant at dusk",
                "Placing Akash Banti sky lamps atop tall bamboo poles across paddy fields",
                "Offering simple Prasada of soaked gram, fruits, and praying for crop protection"
            ),
            traditionalGreeting = "Kati Bihur Xubhessa!",
            festiveDelicacies = "Mah-Prasad (soaked gram, banana & jaggery) & Rice Pitha",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "durga_puja_ashtami",
            spotlightLabel = "Eastern India's Grand Devi Festival",
            regionZone = IndianRegionZone.EAST,
            briefDescription = "UNESCO-recognized cultural celebration of West Bengal, Assam, Odisha, Tripura, Bihar, and Jharkhand honoring Goddess Durga's victory over Mahishasura. Cities transform into open-air art galleries with architectural pandals, rhythmic Dhak drums, and heartfelt community gatherings.",
            celebrationHighlights = listOf(
                "Morning Pushpanjali floral offerings and Sandhi Puja on Maha Ashtami",
                "Rhythmic Dhak drumming, graceful Dhunuchi incense dance, and Pandal hopping",
                "Sindoor Khela and emotional Visarjan farewell on Bijoya Dashami"
            ),
            traditionalGreeting = "Shubho Sharadiya! / Shubho Bijoya!",
            festiveDelicacies = "Bhog Khichuri, Labra, Luchi-Alur Dom, Sandesh, Rasgulla & Mishti Doi",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "onam",
            spotlightLabel = "Kerala's Royal Harvest Festival",
            regionZone = IndianRegionZone.SOUTH,
            briefDescription = "Kerala's ten-day state harvest festival welcoming the legendary benevolent King Mahabali back to his homeland. Homes glow with intricate floral Pookkalam carpets, backwaters echo with snake-boat races, and families feast together on a lavish banana-leaf Sadya.",
            celebrationHighlights = listOf(
                "Crafting vibrant circular Pookkalam flower carpets at home entrances",
                "Thrilling Vallam Kali (snake-boat races), Pulikali tiger dance, and Thiruvathirakali",
                "Serving the grand 24-to-26-dish vegetarian Onam Sadya on fresh plantain leaves"
            ),
            traditionalGreeting = "Onashamsakal! (Happy Onam)",
            festiveDelicacies = "Onam Sadya, Ada Pradhaman Payasam, Avial, Sambar & Banana Chips",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "holi",
            spotlightLabel = "Festival of Colors & Spring",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "Exuberant spring festival celebrating renewal, forgiveness, and the eternal love of Radha and Krishna. Begins with Holika Dahan bonfires symbolizing the victory of devotion, followed by playful clouds of natural gulal colors and music across India.",
            celebrationHighlights = listOf(
                "Holika Dahan ceremonial bonfires lit on Phalguna Purnima evening",
                "Playing with herbal gulal colors, water splashes, and festive folk songs",
                "Regional traditions like Lathmar Holi in Barsana, Dol Jatra in Bengal, and Shigmo in Goa"
            ),
            traditionalGreeting = "Holi Hai! / Rangon Bhari Shubh Holi",
            festiveDelicacies = "Gujiya, Thandai, Malpua, Dahi Bhalla & Puran Poli",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "ganesh_chaturthi",
            spotlightLabel = "Festival of Lord Ganesha",
            regionZone = IndianRegionZone.WEST,
            briefDescription = "Beloved ten-day festival celebrating the birth of Lord Ganesha, remover of obstacles and patron of arts and wisdom. Especially vibrant in Maharashtra, Goa, Karnataka, Telangana, and Andhra Pradesh with eco-friendly clay idols, devotional Aartis, and joyous Visarjan processions.",
            celebrationHighlights = listOf(
                "Installing handcrafted Ganesha idols at homes and community Sarvajanik pandals",
                "Daily morning and evening Aartis accompanied by dhol-tasha percussion",
                "Offering steamed Ukadiche Modaks and concluding with Anant Chaturdashi immersion"
            ),
            traditionalGreeting = "Ganpati Bappa Morya! / Shubh Ganesh Chaturthi",
            festiveDelicacies = "Ukadiche Modak, Puran Poli, Motichoor Ladoo & Karanji",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "chhath_puja",
            spotlightLabel = "Vedic Sun Worship Festival",
            regionZone = IndianRegionZone.EAST,
            briefDescription = "Ancient four-day eco-friendly festival of Bihar, Jharkhand, Eastern Uttar Pradesh, and Nepal dedicated to Surya Dev (Sun God) and Chhathi Maiya. Devotees observe strict purity and offer Sandhya and Usha Arghya standing in river waters at sunset and dawn.",
            celebrationHighlights = listOf(
                "Four sacred days: Nahay Khay, Kharna, Sandhya Arghya (sunset), and Usha Arghya (sunrise)",
                "Bamboo Soop baskets filled with seasonal fruits, sugarcane, and hand-pressed Thekua",
                "Melodious traditional Chhath folk songs sung collectively along riverbanks"
            ),
            traditionalGreeting = "Chhath Puja ki Hardik Shubhkamnayein!",
            festiveDelicacies = "Thekua, Rasiya Kheer (jaggery rice pudding), Kaddu Bhaat & Seasonal Fruits",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "makar_sankranti",
            spotlightLabel = "Solar Transition & Kite Festival",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "Marks the Sun's northward journey (Uttarayana) into Capricorn and the end of winter solstice. Celebrated across India with vibrant skies full of kites in Gujarat (Uttarayan), sacred river dips, bonfires, and sesame-jaggery sweets symbolizing warmth and harmony.",
            celebrationHighlights = listOf(
                "Flying colorful kites from rooftops across Gujarat, Rajasthan, and North India",
                "Sacred morning dips at Prayagraj Sangam, Ganga Sagar, and holy rivers",
                "Exchanging Til-Gul (sesame-jaggery) sweets while saying 'Til-gul ghya, god god bola'"
            ),
            traditionalGreeting = "Makar Sankranti & Uttarayan ki Shubhkamnayein!",
            festiveDelicacies = "Til-Gul Ladoo, Undhiyu, Chikki, Khichdi & Puran Poli",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "ugadi_gudi_padwa",
            spotlightLabel = "Lunisolar Regional New Year",
            regionZone = IndianRegionZone.SOUTH,
            briefDescription = "Marks the traditional Chaitra New Year across Deccan and Western India — celebrated as Ugadi in Andhra Pradesh, Telangana, and Karnataka, Gudi Padwa in Maharashtra and Goa, Navreh in Kashmir, and Sajibu Cheiraoba in Manipur.",
            celebrationHighlights = listOf(
                "Hoisting the silk-draped Gudi banner with mango leaves and marigold garlands in Maharashtra",
                "Preparing Ugadi Pachadi blending six tastes (sweet, sour, bitter, tangy, salty, spicy) symbolizing life",
                "Reading the new year's Panchanga (Panchanga Shravanam) with family and elders"
            ),
            traditionalGreeting = "Ugadi Shubhakankshalu! / Gudi Padwyachya Hardik Shubhechha!",
            festiveDelicacies = "Ugadi Pachadi, Bobbatlu / Puran Poli, Shrikhand-Puri & Mango Rice",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "guru_nanak_jayanti",
            spotlightLabel = "Gurpurab (Prakash Utsav)",
            regionZone = IndianRegionZone.NORTH,
            briefDescription = "Sacred birth anniversary of Sri Guru Nanak Dev Ji, founder of Sikhism, celebrated on Kartik Purnima with profound devotion across Punjab and India. Highlights universal brotherhood, selfless service (Seva), truthful living, and community Langar.",
            celebrationHighlights = listOf(
                "48-hour continuous recitation of Sri Guru Granth Sahib Ji (Akhand Path)",
                "Early-morning Prabhat Pheri hymns and colorful Nagar Kirtan processions",
                "Serving free community Langar meals to people of all faiths and backgrounds"
            ),
            traditionalGreeting = "Guru Nanak Jayanti / Gurpurab di Lakh Lakh Vadhaiyan!",
            festiveDelicacies = "Kada Prasad, Community Langar Dal-Roti & Pinni",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "rath_yatra",
            spotlightLabel = "Chariot Festival of Puri",
            regionZone = IndianRegionZone.EAST,
            briefDescription = "Odisha's iconic annual chariot procession where Lord Jagannath, Lord Balabhadra, and Devi Subhadra travel in three towering wooden chariots from the Shree Jagannath Temple to Gundicha Temple, pulled by hundreds of thousands of devotees.",
            celebrationHighlights = listOf(
                "Pahandi Bije ceremonial procession and Chhera Pahanra golden-broom sweeping ritual",
                "Pulling the three grand chariots — Nandighosha, Taladhwaja, and Darpadalana",
                "Nine-day sojourn concluding with Bahuda Yatra return journey"
            ),
            traditionalGreeting = "Jai Jagannath! / Shubha Ratha Yatra!",
            festiveDelicacies = "Poda Pitha, Khaja, Mahaprasad Dalma & Rasagola",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "hornbill_festival",
            spotlightLabel = "Festival of Festivals (Nagaland)",
            regionZone = IndianRegionZone.NORTH_EAST,
            briefDescription = "Nagaland's celebrated ten-day cultural showcase at Kisama Heritage Village uniting all major Naga tribes to preserve ancestral music, warrior dances, bamboo crafts, indigenous sports, and rich North-East Indian culinary heritage.",
            celebrationHighlights = listOf(
                "Traditional Morung heritage huts showcasing all Naga tribal traditions",
                "Folk dances, log-drum performances, archery, and Naga wrestling showcases",
                "Artisan weaving exhibitions, evening rock concerts, and indigenous food stalls"
            ),
            traditionalGreeting = "Happy Hornbill Festival & Nagaland Statehood Day!",
            festiveDelicacies = "Bamboo Shoot Curry, Sticky Rice, Smoked Specialties & Millet Brew",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "christmas",
            spotlightLabel = "Feast of the Nativity",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "Warm winter celebration of the birth of Jesus Christ observed across India — especially radiant in Goa, Kerala, Meghalaya, Mizoram, Nagaland, Mumbai, and Kolkata with glowing star lanterns, midnight choir masses, and festive baking.",
            celebrationHighlights = listOf(
                "Illuminated paper stars, decorated Christmas trees, and handcrafted Nativity cribs",
                "Midnight Mass carol singing in historic churches across Goa, Kerala, and the North-East",
                "Sharing plum cakes, Kuswar sweets, and warm family Christmas feasts"
            ),
            traditionalGreeting = "Merry Christmas! / Shubh Bada Din!",
            festiveDelicacies = "Rich Plum Cake, Goan Bebinca, Kalkals, Appam & Stew",
            isSignatureSpotlight = true
        ),
        FestivalCulturalProfile(
            canonicalKey = "baisakhi_vishu_puthandu_bihu",
            spotlightLabel = "Pan-Regional Solar New Year",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "Mid-April solar transition celebrated across India's diverse cultures: Baisakhi (harvest & Khalsa foundation in Punjab), Vishu (auspicious Vishukkani sight in Kerala), Puthandu (Tamil New Year), Pohela Boishakh (Bengali New Year), Pana Sankranti (Odisha), and Bohag Bihu (Assam).",
            celebrationHighlights = listOf(
                "Bhangra & Giddha folk dances and Gurdwara prayers in Punjab for Baisakhi",
                "Viewing the golden Vishukkani arrangement of Konnapoo blossoms and coins in Kerala",
                "Preparing sweet-sour Mango Pachadi for Puthandu and Bela Pana in Odisha"
            ),
            traditionalGreeting = "Happy Baisakhi, Vishu, Puthandu & Pohela Boishakh!",
            festiveDelicacies = "Vishu Sadya, Mango Pachadi, Bela Pana, Payesh & Makki di Roti",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "nuakhai",
            spotlightLabel = "Western Odisha Harvest Thanksgiving",
            regionZone = IndianRegionZone.EAST,
            briefDescription = "Western Odisha's most cherished agricultural thanksgiving festival welcoming the season's newly harvested rice (Nabanna). Families offer the first grain to Goddess Samaleswari and gather for Nuakhai Juhar to seek elders' blessings.",
            celebrationHighlights = listOf(
                "Offering freshly harvested Nabanna rice to Goddess Samaleswari at the auspicious Lagna",
                "Nuakhai Juhar greetings uniting families and resolving past differences",
                "Vibrant Sambalpuri folk music, Dalkhai dances, and festive feasts"
            ),
            traditionalGreeting = "Nuakhai Juhar!",
            festiveDelicacies = "Arisa Pitha, Manda Pitha, Kakra, Dalma & Kheeri",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "losar",
            spotlightLabel = "Himalayan & Tibetan New Year",
            regionZone = IndianRegionZone.NORTH_EAST,
            briefDescription = "Joyful Himalayan New Year celebrated in Ladakh, Sikkim, Arunachal Pradesh, and Himachal Pradesh with fluttering prayer flags, monastery Cham mask dances, butter lamps, and family prayers for harmony and prosperity.",
            celebrationHighlights = listOf(
                "Raising fresh colorful Lungta prayer flags over homes and mountain passes",
                "Traditional monastery Cham dances and lighting auspicious butter lamps",
                "Preparing Guthuk noodle soup and exchanging Khapse festive pastries"
            ),
            traditionalGreeting = "Losar Tashi Delek!",
            festiveDelicacies = "Guthuk Soup, Khapse Pastries, Momos & Butter Tea",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "parsi_new_year_pateti",
            spotlightLabel = "Parsi Zoroastrian New Year",
            regionZone = IndianRegionZone.WEST,
            briefDescription = "Celebrates the Shenshai Zoroastrian New Year among India's Parsi community, particularly in Mumbai, Gujarat, and Pune. Centered on 'Good Thoughts, Good Words, Good Deeds', fire-temple prayers, chalk-art doorsteps, and warm feasts.",
            celebrationHighlights = listOf(
                "Morning prayers at Agiary (Fire Temples) offering sandalwood to the sacred flame",
                "Decorating doorsteps with traditional white chalk motifs and fresh flower Torans",
                "Exchanging 'Navroz Mubarak' greetings and hosting joyful family lunches"
            ),
            traditionalGreeting = "Navroz Mubarak! / Sal Mubarak!",
            festiveDelicacies = "Ravo (sweet semolina), Patra ni Machhi, Dhansak & Falooda",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "buddha_purnima",
            spotlightLabel = "Vesak — Birth & Enlightenment of Buddha",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "Thrice-blessed full-moon day honoring the birth, enlightenment at Bodh Gaya, and Mahaparinirvana of Siddhartha Gautama Buddha. Observed across India with serene meditation, compassion, Bodhi tree offerings, and sutra chanting.",
            celebrationHighlights = listOf(
                "Visiting Buddhist viharas, Bodh Gaya, Sarnath, and lighting lotus lamps",
                "Chanting Triple Gem prayers, meditating, and practicing non-violence and charity",
                "Preparing sweet Kheer remembering Sujata's offering to Lord Buddha"
            ),
            traditionalGreeting = "Buddha Purnima / Vesak Day Blessings!",
            festiveDelicacies = "Sweet Rice Kheer, Fresh Fruits & Vegetarian Prasad",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "mahavir_jayanti",
            spotlightLabel = "Birth Anniversary of Lord Mahavira",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "Most important festival in Jainism commemorating the birth of Lord Mahavira, the 24th Tirthankara, who championed Ahimsa (non-violence), Satya (truth), and compassion toward all living beings.",
            celebrationHighlights = listOf(
                "Ceremonial Abhisheka (anointing) of Lord Mahavira's idol at Jain temples",
                "Peaceful Rath Yatra processions reciting Stavans and spiritual discourses",
                "Charitable drives supporting animal shelters, food distribution, and education"
            ),
            traditionalGreeting = "Mahavir Jayanti ki Hardik Shubhkamnayein!",
            festiveDelicacies = "Sattvic Jain Sweets, Kheer, Dry-Fruit Ladoo & Fresh Fruits",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "dussehra",
            spotlightLabel = "Vijayadashami — Victory of Dharma",
            regionZone = IndianRegionZone.PAN_INDIA,
            briefDescription = "Culmination of nine-night Navratri celebrating Lord Rama's triumph over Ravana and Goddess Durga's victory over Mahishasura. Marked by grand Ramlila dramas in North India, royal Mysuru Dasara processions in Karnataka, and Vidyarambham learning initiations in Kerala.",
            celebrationHighlights = listOf(
                "Evening Ramlila performances and ceremonial burning of Ravana effigies",
                "Grand Mysuru Dasara palace illumination and folk processions in Karnataka",
                "Ayudha Puja (honoring tools & books) and exchanging Shami/Apta leaves in Maharashtra"
            ),
            traditionalGreeting = "Shubh Dussehra / Happy Vijayadashami!",
            festiveDelicacies = "Jalebi-Fafda, Mysore Pak, Ladoo & Sweet Pongal",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "lohri",
            spotlightLabel = "Punjabi Winter Bonfire Festival",
            regionZone = IndianRegionZone.NORTH,
            briefDescription = "Warm mid-winter Punjabi harvest festival celebrating the lengthening days and winter rabi crops. Families gather around crackling evening bonfires tossing sesame seeds, peanuts, and popcorn while dancing Bhangra and singing traditional folk songs.",
            celebrationHighlights = listOf(
                "Lighting evening community bonfires and offering Til, Rewari, and popcorn to the flames",
                "Singing 'Sundar Mundariye' folk songs and dancing energetic Bhangra & Giddha",
                "Celebrating newlyweds and newborns with joyful family gatherings"
            ),
            traditionalGreeting = "Lohri di Lakh Lakh Vadhaiyan!",
            festiveDelicacies = "Sarson da Saag, Makki di Roti, Rewari, Gajak & Roasted Peanuts",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "bathukamma",
            spotlightLabel = "Telangana's Floral Festival",
            regionZone = IndianRegionZone.SOUTH,
            briefDescription = "Telangana's iconic nine-day floral festival celebrating womanhood, nature, and Goddess Maha Gauri. Women craft vibrant conical flower stacks from wild seasonal blooms like Gunuka and Tangedu, singing rhythmic songs in circles before gently immersing them in lakes.",
            celebrationHighlights = listOf(
                "Arranging concentric tiers of colorful seasonal wildflowers on brass plates",
                "Women gathering in festive attire for rhythmic clapping songs and circular dances",
                "Saddula Bathukamma grand finale with serene twilight water immersion"
            ),
            traditionalGreeting = "Bathukamma Subhakankshalu!",
            festiveDelicacies = "Maleeda (roti-jaggery sweet), Tamarind Rice, Sesame & Peanut Prasadam",
            isSignatureSpotlight = false
        ),
        FestivalCulturalProfile(
            canonicalKey = "wangala_festival",
            spotlightLabel = "100 Drums Harvest Festival (Meghalaya)",
            regionZone = IndianRegionZone.NORTH_EAST,
            briefDescription = "Meghalaya's renowned post-harvest thanksgiving festival of the Garo community honoring Misi Saljong, the Sun God of fertility. Features synchronized beats of 100 traditional Dama drums, feathery headgear, and joyous tribal folk dances.",
            celebrationHighlights = listOf(
                "Rugala and Sasat Soa thanksgiving rituals offering fresh harvest grains",
                "Rhythmic 100-drum Dama percussion orchestra with traditional bamboo flutes",
                "Colorful Garo warrior and harvest dances in handwoven traditional attire"
            ),
            traditionalGreeting = "Happy Wangala Festival!",
            festiveDelicacies = "Minil Songa (sticky rice in bamboo), Traditional Garo Harvest Feast",
            isSignatureSpotlight = false
        )
    ).associateBy { it.canonicalKey }

    /**
     * Returns an enriched [FestivalCulturalProfile] for any [HolidayRecord], using the curated
     * cultural encyclopedia when matched or dynamically building a faithful profile from the
     * record's metadata so no festival ever has an empty description.
     */
    fun profileFor(holiday: HolidayRecord): FestivalCulturalProfile {
        val key = holiday.canonicalPreferenceKey()
        curatedProfiles[key]?.let { return it }

        val lowerName = holiday.defaultName.lowercase()
        val matchedByName = when {
            "diwali" in lowerName || "deepavali" in lowerName -> curatedProfiles["diwali"]
            "eid-ul-fitr" in lowerName || "eid ul fitr" in lowerName -> curatedProfiles["eid_ul_fitr"]
            "eid-ul-adha" in lowerName || "bakrid" in lowerName -> curatedProfiles["eid_ul_adha"]
            "milad" in lowerName -> curatedProfiles["eid_e_milad"]
            "pongal" in lowerName -> curatedProfiles["pongal"]
            "bohag bihu" in lowerName || "rongali bihu" in lowerName -> curatedProfiles["bohag_bihu_assam"]
            "magh bihu" in lowerName || "bhogali bihu" in lowerName -> curatedProfiles["magh_bihu"]
            "kati bihu" in lowerName || "kongali bihu" in lowerName -> curatedProfiles["kati_bihu"]
            "durga puja" in lowerName || "maha ashtami" in lowerName -> curatedProfiles["durga_puja_ashtami"]
            "onam" in lowerName || "thiruvonam" in lowerName -> curatedProfiles["onam"]
            "chhath" in lowerName -> curatedProfiles["chhath_puja"]
            "ganesh chaturthi" in lowerName -> curatedProfiles["ganesh_chaturthi"]
            "makar sankranti" in lowerName || "uttarayan" in lowerName -> curatedProfiles["makar_sankranti"]
            "ugadi" in lowerName || "gudi padwa" in lowerName -> curatedProfiles["ugadi_gudi_padwa"]
            "guru nanak" in lowerName -> curatedProfiles["guru_nanak_jayanti"]
            "rath yatra" in lowerName -> curatedProfiles["rath_yatra"]
            "hornbill" in lowerName -> curatedProfiles["hornbill_festival"]
            "christmas" in lowerName -> curatedProfiles["christmas"]
            else -> null
        }
        if (matchedByName != null) return matchedByName

        val primaryZone = if (holiday.isPanIndia()) {
            IndianRegionZone.PAN_INDIA
        } else {
            holiday.states.firstOrNull { it != IndianState.ALL_INDIA }
                ?.let { IndianRegionZone.zoneForState(it) }
                ?: IndianRegionZone.PAN_INDIA
        }

        val stateSummary = observedStatesSummary(holiday)
        val highlights = buildList {
            if (holiday.tradition.isNotBlank()) {
                add("Rooted in ${holiday.tradition}")
            }
            add("Observed across $stateSummary (${holiday.religion.displayName} tradition)")
            add(
                when (holiday.significance) {
                    CulturalSignificance.NATIONAL -> "Commemorated with civic ceremonies, parades, and patriotic gatherings"
                    CulturalSignificance.HARVEST_SEASONAL -> "Celebrates seasonal abundance, nature gratitude, and traditional community feasts"
                    CulturalSignificance.REGIONAL_STATE -> "Honors regional heritage, local language, folk arts, and state pride"
                    CulturalSignificance.CULTURAL_HERITAGE -> "Celebrates regional folk traditions, heritage arts, and community identity"
                    CulturalSignificance.RELIGIOUS -> "Marked by prayers, family gatherings, devotional music, and festive hospitality"
                }
            )
        }

        val defaultDelicacies = when (holiday.religion) {
            HolidayReligion.ISLAMIC -> "Traditional festive sweets, dates, vermicelli & shared family meals"
            HolidayReligion.SIKH -> "Kada Prasad & community Langar"
            HolidayReligion.CHRISTIAN -> "Festive cakes, seasonal bakes & family feast"
            HolidayReligion.PARSI_ZOROASTRIAN -> "Ravo, Falooda & traditional Parsi delicacies"
            HolidayReligion.BUDDHIST, HolidayReligion.JAIN -> "Sattvic vegetarian Prasad, Kheer & seasonal fruits"
            else -> "Regional festive sweets, traditional home-cooked dishes & seasonal Prasad"
        }

        return FestivalCulturalProfile(
            canonicalKey = key,
            spotlightLabel = holiday.tradition.ifBlank { holiday.significance.displayName },
            regionZone = primaryZone,
            briefDescription = holiday.description.ifBlank {
                "${holiday.defaultName} is a ${holiday.significance.displayName.lowercase()} celebration observed in $stateSummary."
            },
            celebrationHighlights = highlights,
            traditionalGreeting = "Warm wishes on ${holiday.defaultName}!",
            festiveDelicacies = defaultDelicacies,
            isSignatureSpotlight = false
        )
    }

    /**
     * Returns India's curated signature cultural festivals (Diwali, Eid, Pongal, Bihu, Durga Puja,
     * Onam, Holi, Ganesh Chaturthi, Chhath Puja, etc.) paired with their exact date record for [year].
     */
    fun allHolidaysForYear(year: Int): List<HolidayRecord> =
        HolidayDatabase.filterHolidays(
            year = year,
            state = IndianState.ALL_INDIA,
            significance = null,
            query = "",
            languageCode = "en"
        )

    fun signatureFestivalsForYear(year: Int): List<Pair<HolidayRecord, FestivalCulturalProfile>> {
        val allForYear = allHolidaysForYear(year)
        val byKey = allForYear.associateBy { it.canonicalPreferenceKey() }
        return signatureOrder.mapNotNull { key ->
            val holiday = byKey[key] ?: return@mapNotNull null
            val profile = curatedProfiles[key] ?: profileFor(holiday)
            holiday to profile
        }
    }

    /**
     * Filters holidays by geographic [IndianRegionZone] and optional [HolidayReligion] tradition.
     */
    fun filterByZoneAndTradition(
        holidays: List<HolidayRecord>,
        zone: IndianRegionZone,
        religion: HolidayReligion?
    ): List<HolidayRecord> {
        return holidays.filter { holiday ->
            IndianRegionZone.matchesHoliday(zone, holiday) &&
                (religion == null || holiday.religion == religion)
        }
    }

    /**
     * Concise human-readable summary of where a holiday is observed.
     */
    fun observedStatesSummary(holiday: HolidayRecord, maxExplicitStates: Int = 4): String {
        if (holiday.isPanIndia()) return "All India (Pan-India)"
        val ordered = holiday.states
            .filter { it != IndianState.ALL_INDIA }
            .sortedBy { it.displayName }
        if (ordered.isEmpty()) return "India"
        return if (ordered.size <= maxExplicitStates) {
            ordered.joinToString(", ") { it.displayName }
        } else {
            val head = ordered.take(maxExplicitStates).joinToString(", ") { it.displayName }
            "$head + ${ordered.size - maxExplicitStates} more"
        }
    }
}
