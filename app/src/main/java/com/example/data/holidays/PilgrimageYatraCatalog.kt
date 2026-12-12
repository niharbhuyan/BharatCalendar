package com.example.data.holidays

import java.util.Calendar
import java.util.concurrent.TimeUnit

enum class YatraRegion(val label: String) {
    ALL("All India"),
    NORTH_HIMALAYAN("Himalayas & North"),
    EAST_ODISHA_BENGAL("East (Odisha, Bengal, Assam)"),
    WEST_MAHARASHTRA("West (Maharashtra & Gujarat)"),
    SOUTH_KERALA_TN("South (Kerala & Tamil Nadu)")
}

enum class YatraLiveStatus(val label: String) {
    ACTIVE_NOW("Yatra Active Now"),
    STARTING_SOON("Starting Soon"),
    UPCOMING("Upcoming"),
    SEASON_COMPLETED("Season Completed")
}

data class YatraMuhuratHighlight(
    val dateIso: String,
    val title: String,
    val significance: String
)

data class PilgrimageYatraGuide(
    val id: String,
    val title: String,
    val nativeSubtitle: String,
    val state: IndianState,
    val region: YatraRegion,
    val shrineLocation: String,
    val startDateIso: String,
    val endDateIso: String,
    val calendarTradition: String,
    val summary: String,
    val customsAndEtiquette: String,
    val keyDates: List<YatraMuhuratHighlight>,
    val packingChecklist: List<String>
)

data class ResolvedYatraGuide(
    val guide: PilgrimageYatraGuide,
    val liveStatus: YatraLiveStatus,
    val daysUntilStart: Int,
    val daysRemainingIfActive: Int
)

/**
 * Curated 2025–2027 regional Indian Pilgrimage & Yatra Calendar Guides with Snan/Darshan Muhurat
 * dates, regional customs, packing checklists, and live date-based season status auto-updates.
 */
object PilgrimageYatraCatalog {

    val allGuides: List<PilgrimageYatraGuide> = listOf(
        PilgrimageYatraGuide(
            id = "puri_rath_yatra_2026",
            title = "Shree Jagannath Puri Rath Yatra",
            nativeSubtitle = "ଶ୍ରୀ ଜଗନ୍ନାଥ ରଥଯାତ୍ରା · ପୁରୀ",
            state = IndianState.ODISHA,
            region = YatraRegion.EAST_ODISHA_BENGAL,
            shrineLocation = "Puri, Odisha (Bada Danda to Gundicha Temple)",
            startDateIso = "2026-07-16",
            endDateIso = "2026-07-26",
            calendarTradition = "Odia Panjika · Ashadha Shukla Dwitiya",
            summary = "Grand 9-day chariot procession of Mahaprabhu Jagannath, Balabhadra, and Devi Subhadra from Shrimandir to Gundicha Temple.",
            customsAndEtiquette = "Observe Snana Purnima Anasara, Mahaprasad (Abadha) sharing without hierarchy, and Hera Panchami rituals.",
            keyDates = listOf(
                YatraMuhuratHighlight("2026-06-29", "Snana Purnima (Hathi Besha)", "Sacred bathing on Snana Bedi"),
                YatraMuhuratHighlight("2026-07-15", "Netra Utsav & Naba Jaubana", "First darshan after Anasara"),
                YatraMuhuratHighlight("2026-07-16", "Gundicha / Rath Yatra", "Pahandi Bije & chariot pulling"),
                YatraMuhuratHighlight("2026-07-24", "Bahuda Yatra", "Return chariot journey"),
                YatraMuhuratHighlight("2026-07-25", "Suna Besha", "Golden attire of the Deities on chariots")
            ),
            packingChecklist = listOf(
                "Cotton Odia handloom / light breathable clothing",
                "ORS hydration packets & reusable steel flask",
                "Umbrella / raincoat for July coastal monsoon",
                "Sacred sandal paste / Tulsi mala"
            )
        ),
        PilgrimageYatraGuide(
            id = "pandharpur_ashadhi_wari_2026",
            title = "Pandharpur Ashadhi Wari Palkhi",
            nativeSubtitle = "आषाढी वारी पालखी सोहळा · पंढरपूर",
            state = IndianState.MAHARASHTRA,
            region = YatraRegion.WEST_MAHARASHTRA,
            shrineLocation = "Alandi / Dehu to Vitthal-Rukmini Mandir, Pandharpur",
            startDateIso = "2026-07-05",
            endDateIso = "2026-07-25",
            calendarTradition = "Marathi Amanta · Ashadh Shuddha Ekadashi",
            summary = "Hundreds of Dindis accompany Sant Dnyaneshwar and Sant Tukaram Maharaj Palkhis with Abhang kirtan to Chandrabhaga river.",
            customsAndEtiquette = "Walk in Dindi rhythm singing 'Vitthal Vitthal Jai Hari Vitthal', perform Ringan darshan, and take Chandrabhaga Snan on Ashadhi Ekadashi.",
            keyDates = listOf(
                YatraMuhuratHighlight("2026-07-05", "Sant Tukaram Palkhi Prasthan", "Departure from Dehu"),
                YatraMuhuratHighlight("2026-07-06", "Sant Dnyaneshwar Palkhi Prasthan", "Departure from Alandi"),
                YatraMuhuratHighlight("2026-07-25", "Ashadhi Devshayani Ekadashi", "Mahapuja & Chandrabhaga Snan")
            ),
            packingChecklist = listOf(
                "Broken-in cushioned walking shoes / chappals",
                "Rain poncho for Sahyadri-Solapur stretch",
                "Abhang Gatha pocket booklet & Kartal",
                "Emergency bandage & electral sachets"
            )
        ),
        PilgrimageYatraGuide(
            id = "sabarimala_mandala_2026",
            title = "Sabarimala Mandala-Makaravilakku",
            nativeSubtitle = "ശബരിമല മണ്ഡല-മകരവിളക്ക് · കേരളം",
            state = IndianState.KERALA,
            region = YatraRegion.SOUTH_KERALA_TN,
            shrineLocation = "Pampa to Sabarimala Sannidhanam, Pathanamthitta",
            startDateIso = "2026-11-17",
            endDateIso = "2027-01-14",
            calendarTradition = "Kollavarsham Solar · Vrishchikam 1 to Makaram 1",
            summary = "41-day Vratham pilgrimage culminating in Mandala Puja and Makara Jyothi darshan atop Ponnambalamedu.",
            customsAndEtiquette = "Carry traditional Irumudikettu only after observing 41 days of Mudra Mala austerity; bath in Pampa before ascending Pathinettam Padi.",
            keyDates = listOf(
                YatraMuhuratHighlight("2026-11-17", "Vrishchikam 1 · Nada Opening", "Mandala Kalam begins"),
                YatraMuhuratHighlight("2026-12-27", "Mandala Puja", "Thanka Anki golden attire procession"),
                YatraMuhuratHighlight("2027-01-14", "Makaravilakku / Makara Jyothi", "Thiruvabharanam & sacred horizon flame")
            ),
            packingChecklist = listOf(
                "Black/Blue traditional mundu & dhoti",
                "Prepared Irumudikettu offerings (ghee coconut)",
                "Virtual-Q booking printout & photo ID",
                "Warm shawl for evening Pampa-Sannidhanam trek"
            )
        ),
        PilgrimageYatraGuide(
            id = "char_dham_uttarakhand_2026",
            title = "Uttarakhand Char Dham Yatra",
            nativeSubtitle = "उत्तराखंड चार धाम यात्रा (यमुनोत्री, गंगोत्री, केदारनाथ, बदरीनाथ)",
            state = IndianState.UTTARAKHAND,
            region = YatraRegion.NORTH_HIMALAYAN,
            shrineLocation = "Yamunotri, Gangotri, Kedarnath & Badrinath",
            startDateIso = "2026-04-19",
            endDateIso = "2026-11-10",
            calendarTradition = "Akshaya Tritiya Kapat Opening to Bhai Dooj",
            summary = "Sacred Himalayan circuit beginning on Akshaya Tritiya with Yamunotri & Gangotri portals opening before Kedarnath and Badrinath.",
            customsAndEtiquette = "Complete official Uttarakhand Tourist Care registration, follow West-to-East temple sequence, and respect mountain ecology.",
            keyDates = listOf(
                YatraMuhuratHighlight("2026-04-19", "Akshaya Tritiya Kapat Opening", "Yamunotri & Gangotri portals open"),
                YatraMuhuratHighlight("2026-04-22", "Kedarnath Dham Opening (tentative)", "Panchmukhi Doli arrival from Ukhimath"),
                YatraMuhuratHighlight("2026-11-10", "Winter Kapat Closing", "Bhai Dooj / Kartik Purnima closing")
            ),
            packingChecklist = listOf(
                "Thermal layers, fleece & waterproof windcheater",
                "Trekking shoes with high-ankle grip",
                "Char Dham Yatra registration pass & medical kit",
                "Torch / powerbank for sub-zero mountain evenings"
            )
        ),
        PilgrimageYatraGuide(
            id = "magh_mela_prayagraj_2027",
            title = "Prayagraj Magh Mela & Haridwar Ardh Kumbh 2027",
            nativeSubtitle = "प्रयागराज माघ मेला · हरिद्वार अर्ध कुम्भ स्नान",
            state = IndianState.UTTAR_PRADESH,
            region = YatraRegion.NORTH_HIMALAYAN,
            shrineLocation = "Triveni Sangam, Prayagraj & Har Ki Pauri, Haridwar",
            startDateIso = "2027-01-14",
            endDateIso = "2027-03-06",
            calendarTradition = "Purnimanta · Pausha Purnima to Maha Shivaratri",
            summary = "Sacred Kalpavas and Shahi/Amrit Snan dates aligned with Makara Sankranti, Mauni Amavasya, and Basant Panchami.",
            customsAndEtiquette = "Perform Brahma Muhurta Sangam Snan followed by Sankalp, Annadaan, and evening Ganga Aarti.",
            keyDates = listOf(
                YatraMuhuratHighlight("2027-01-14", "Makara Sankranti Amrit Snan", "First major winter Sun transit dip"),
                YatraMuhuratHighlight("2027-02-06", "Mauni Amavasya", "Silent spiritual bath at Triveni Sangam"),
                YatraMuhuratHighlight("2027-02-11", "Basant Panchami Snan", "Saraswati worship & yellow offerings"),
                YatraMuhuratHighlight("2027-03-06", "Maha Shivaratri Snan", "Closing sacred bathing day")
            ),
            packingChecklist = listOf(
                "Quick-dry cotton gamcha & warm woolen shawl",
                "Copper Kalash for Surya & Ganga Arghya",
                "Rudraksha / Tulsi japamala pouch",
                "Valid photo ID & Sangam Sector camp map"
            )
        ),
        PilgrimageYatraGuide(
            id = "ambubachi_kamakhya_2026",
            title = "Ambubachi Mela · Maa Kamakhya",
            nativeSubtitle = "অম্বুবাচী মেলা · কামাখ্যা ধাম (অসম)",
            state = IndianState.ASSAM,
            region = YatraRegion.EAST_ODISHA_BENGAL,
            shrineLocation = "Nilachal Hill, Guwahati, Assam",
            startDateIso = "2026-06-22",
            endDateIso = "2026-06-26",
            calendarTradition = "Assamese Bhaskaravda · Aahar Mithuna Sankranti",
            summary = "Annual Shakti Peetha festival honoring Mother Earth's fertility cycle atop Nilachal Hill beside the Brahmaputra.",
            customsAndEtiquette = "Observe Pravritti (temple doors close for 3 days of silent meditation) until Nivritti dawn opening for Raktabastra prasad.",
            keyDates = listOf(
                YatraMuhuratHighlight("2026-06-22", "Pravritti Day", "Garbhagriha doors close at dawn"),
                YatraMuhuratHighlight("2026-06-26", "Nivritti Dawn Darshan", "Sanctum reopens after sacred bath")
            ),
            packingChecklist = listOf(
                "Monsoon umbrella & non-slip sandals for hill steps",
                "Light cotton attire & drinking water",
                "Small cloth pouch for Sindoor & Angodak Prasad"
            )
        ),
        PilgrimageYatraGuide(
            id = "gangasagar_snan_2027",
            title = "Ganga Sagar Makar Sankranti Snan",
            nativeSubtitle = "গঙ্গাসাগর স্নান যাত্রা · পশ্চিমবঙ্গ",
            state = IndianState.WEST_BENGAL,
            region = YatraRegion.EAST_ODISHA_BENGAL,
            shrineLocation = "Sagar Island (Bay of Bengal confluence), West Bengal",
            startDateIso = "2027-01-13",
            endDateIso = "2027-01-15",
            calendarTradition = "Bengali Bangabda · Poush Sankranti",
            summary = "Holy dip where the Bhagirathi-Hooghly Ganga meets the ocean at Kapil Muni Ashram on Makar Sankranti.",
            customsAndEtiquette = "Take sunrise dip during Punya Kaal Muhurat, perform Kapil Muni Darshan, and offer Pitru Tarpan.",
            keyDates = listOf(
                YatraMuhuratHighlight("2027-01-14", "Makar Sankranti Punya Kaal", "Main sunrise holy dip & Kapil Muni Puja")
            ),
            packingChecklist = listOf(
                "Ferry ticket & warm windproof winter jacket",
                "Extra dry clothes & towel",
                "Flashlight for 4 AM Brahma Muhurta bath"
            )
        ),
        PilgrimageYatraGuide(
            id = "hemis_tsechu_ladakh_2026",
            title = "Hemis Tsechu & Guru Rinpoche Yatra",
            nativeSubtitle = "हेमिस त्सेचु · लद्दाख (बौद्ध तीर्थ)",
            state = IndianState.LADAKH,
            region = YatraRegion.NORTH_HIMALAYAN,
            shrineLocation = "Hemis Monastery, Leh, Ladakh",
            startDateIso = "2026-06-25",
            endDateIso = "2026-06-26",
            calendarTradition = "Tibetan-Himalayan Lunar · 10th Day of 5th Lunar Month",
            summary = "Sacred celebration honoring Padmasambhava (Guru Rinpoche) with Cham mask dances and monastery courtyard prayers.",
            customsAndEtiquette = "Acclimatize 48 hours in Leh altitude, walk clockwise around Mani walls, and dress modestly inside courtyard.",
            keyDates = listOf(
                YatraMuhuratHighlight("2026-06-25", "Hemis Tsechu Day 1", "Unfurling of sacred Guru Padmasambhava Thangka"),
                YatraMuhuratHighlight("2026-06-26", "Hemis Tsechu Day 2", "Concluding Cham dances & Tsog blessing")
            ),
            packingChecklist = listOf(
                "High-altitude UV sunglasses, sunscreen & lip balm",
                "Layered fleece jacket for mountain winds",
                "Insulated water bottle & altitude acclimatization plan"
            )
        )
    )

    fun resolveAllForDate(
        todayYear: Int,
        todayMonth: Int,
        todayDay: Int,
        regionFilter: YatraRegion = YatraRegion.ALL,
        query: String = ""
    ): List<ResolvedYatraGuide> {
        val todayMillis = isoToEpochDays("%04d-%02d-%02d".format(todayYear, todayMonth, todayDay))
        val q = query.trim().lowercase()
        return allGuides
            .filter { regionFilter == YatraRegion.ALL || it.region == regionFilter }
            .filter {
                q.isEmpty() ||
                    it.title.lowercase().contains(q) ||
                    it.state.displayName.lowercase().contains(q) ||
                    it.shrineLocation.lowercase().contains(q) ||
                    it.summary.lowercase().contains(q)
            }
            .map { guide ->
                val startDays = isoToEpochDays(guide.startDateIso)
                val endDays = isoToEpochDays(guide.endDateIso)
                val status = when {
                    todayMillis in startDays..endDays -> YatraLiveStatus.ACTIVE_NOW
                    todayMillis < startDays && (startDays - todayMillis) <= 30 -> YatraLiveStatus.STARTING_SOON
                    todayMillis < startDays -> YatraLiveStatus.UPCOMING
                    else -> YatraLiveStatus.SEASON_COMPLETED
                }
                ResolvedYatraGuide(
                    guide = guide,
                    liveStatus = status,
                    daysUntilStart = (startDays - todayMillis).toInt(),
                    daysRemainingIfActive = if (status == YatraLiveStatus.ACTIVE_NOW) (endDays - todayMillis).toInt() else 0
                )
            }
            .sortedWith(
                compareBy<ResolvedYatraGuide> {
                    when (it.liveStatus) {
                        YatraLiveStatus.ACTIVE_NOW -> 0
                        YatraLiveStatus.STARTING_SOON -> 1
                        YatraLiveStatus.UPCOMING -> 2
                        YatraLiveStatus.SEASON_COMPLETED -> 3
                    }
                }.thenBy { kotlin.math.abs(it.daysUntilStart) }
            )
    }

    private fun isoToEpochDays(iso: String): Long {
        val parts = iso.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 1
        val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m - 1)
            set(Calendar.DAY_OF_MONTH, d)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return TimeUnit.MILLISECONDS.toDays(cal.timeInMillis)
    }
}
