package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.localization.IndianLanguage
import java.util.Calendar

enum class HoroscopePeriod(val label: String, val badge: String) {
    DAILY("Daily", "Today's Rashifal"),
    WEEKLY("Weekly", "7-Day Outlook"),
    MONTHLY("Monthly", "Monthly Transit"),
    YEARLY("Yearly", "Annual Gochar")
}

enum class RashiElementGroup(val label: String, val sanskritLabel: String) {
    ALL("All 12", "All Rashis"),
    FIRE("Fire", "Agni"),
    EARTH("Earth", "Prithvi"),
    AIR("Air", "Vayu"),
    WATER("Water", "Jala")
}

data class HoroscopeDomainInsight(
    val title: String,
    val score: Int, // 40..98
    val guidance: String
)

data class VedicHoroscopeReport(
    val rashi: VedicRashi,
    val odiaRashiName: String,
    val element: String,
    val period: HoroscopePeriod,
    val dateIso: String,
    val periodRangeLabel: String,
    val transitMoonRashi: VedicRashi,
    val chandraBalaHouse: Int, // 1..12
    val chandraBalaSummary: String,
    val transitNakshatraName: String,
    val overallScore: Int, // 45..98
    val headline: String,
    val overview: String,
    val domains: List<HoroscopeDomainInsight>,
    val luckyColor: String,
    val luckyNumber: Int,
    val luckyDirection: String,
    val auspiciousWindowIst: String,
    val vedicRemedy: String,
    val dailyMantra: String,
    val activeGocharNote: String,
    val elementGroup: RashiElementGroup = VedicHoroscopeEngine.elementGroupFor(rashi),
    val luckyColorHex: String = VedicHoroscopeEngine.resolveLuckyColorHex(luckyColor)
)

/**
 * Pure JVM Vedic Horoscope (Rashifal) Engine computing Daily, Weekly, Monthly, and Yearly
 * predictions for all 12 Rashis from live sidereal Moon transit (Chandra Bala), Nakshatra,
 * weekday planetary ruler, and major Gochar (Jupiter, Saturn, Rahu/Ketu) transits.
 * Automatically updates whenever the date rolls past midnight or Rashi/language changes.
 */
object VedicHoroscopeEngine {

    private data class RashiMeta(
        val odiaName: String,
        val element: String,
        val luckyColors: List<String>,
        val luckyNumbers: List<Int>,
        val luckyDirection: String,
        val mantra: String,
        val baseRemedy: String
    )

    private val RASHI_META: Map<VedicRashi, RashiMeta> = mapOf(
        VedicRashi.MESHA to RashiMeta("ମେଷ ରାଶି", "Fire (Agni)", listOf("Coral Red", "Saffron", "Gold"), listOf(1, 8, 9), "East", "Om Angarakaya Namah", "Offer red flowers or recite Hanuman Chalisa at sunrise."),
        VedicRashi.VRISHABHA to RashiMeta("ବୃଷ ରାଶି", "Earth (Prithvi)", listOf("Pearl White", "Emerald", "Cream"), listOf(2, 6, 7), "Southeast", "Om Shukraya Namah", "Offer white sweets or sandalwood paste during morning Puja."),
        VedicRashi.MITHUNA to RashiMeta("ମିଥୁନ ରାଶି", "Air (Vayu)", listOf("Emerald Green", "Soft Yellow", "Ivory"), listOf(3, 5, 6), "North", "Om Budhaya Namah", "Offer Durva grass to Lord Ganesha and feed green fodder to cows."),
        VedicRashi.KARKA to RashiMeta("କର୍କଟ ରାଶି", "Water (Jala)", listOf("Moonlight White", "Silver", "Sea Blue"), listOf(2, 4, 7), "Northwest", "Om Somaya Namah", "Offer raw milk or bilva leaves to Shiva Lingam for serene clarity."),
        VedicRashi.SIMHA to RashiMeta("ସିଂହ ରାଶି", "Fire (Agni)", listOf("Saffron Gold", "Ruby", "Amber"), listOf(1, 4, 9), "East", "Om Suryaya Namah", "Offer copper-vessel Surya Arghya at dawn while chanting Gayatri."),
        VedicRashi.KANYA to RashiMeta("କନ୍ୟା ରାଶି", "Earth (Prithvi)", listOf("Forest Green", "Mint", "Sandalwood"), listOf(3, 5, 8), "North", "Om Namo Bhagavate Vasudevaya", "Chant Vishnu Sahasranama or offer Tulsi leaves to Lord Narayana."),
        VedicRashi.TULA to RashiMeta("ତୁଳା ରାଶି", "Air (Vayu)", listOf("Lotus Pink", "Sky Blue", "Pure White"), listOf(2, 6, 7), "West", "Om Mahalakshmyai Namah", "Light a ghee diya before Maa Lakshmi in the evening Sandhya."),
        VedicRashi.VRISHCHIKA to RashiMeta("ବିଛା ରାଶି", "Water (Jala)", listOf("Vermilion", "Maroon", "Warm Copper"), listOf(1, 8, 9), "South", "Om Namah Shivaya", "Offer red hibiscus or jaggery prasad and meditate on inner stillness."),
        VedicRashi.DHANU to RashiMeta("ଧନୁ ରାଶି", "Fire (Agni)", listOf("Turmeric Yellow", "Saffron", "Cream"), listOf(3, 5, 9), "Northeast", "Om Brihaspataye Namah", "Apply saffron-turmeric tilak and honor teachers or elders."),
        VedicRashi.MAKARA to RashiMeta("ମକର ରାଶି", "Earth (Prithvi)", listOf("Royal Blue", "Indigo", "Deep Teal"), listOf(4, 6, 8), "West", "Om Sham Shanicharaya Namah", "Light a sesame-oil diya at dusk and offer humble service to the needy."),
        VedicRashi.KUMBHA to RashiMeta("କୁମ୍ଭ ରାଶି", "Air (Vayu)", listOf("Electric Blue", "Sapphire", "Silver"), listOf(4, 7, 8), "West", "Om Namo Narayanaya", "Donate drinking water or grains and recite Shani Stotra peacefully."),
        VedicRashi.MEENA to RashiMeta("ମୀନ ରାଶି", "Water (Jala)", listOf("Golden Yellow", "Sea Green", "Ivory"), listOf(3, 7, 9), "Northeast", "Om Gurave Namah", "Offer yellow flowers to Shree Jagannath or Vishnu and practice gratitude.")
    )

    fun odiaNameFor(rashi: VedicRashi): String = RASHI_META.getValue(rashi).odiaName

    fun elementGroupFor(rashi: VedicRashi): RashiElementGroup = when (rashi) {
        VedicRashi.MESHA, VedicRashi.SIMHA, VedicRashi.DHANU -> RashiElementGroup.FIRE
        VedicRashi.VRISHABHA, VedicRashi.KANYA, VedicRashi.MAKARA -> RashiElementGroup.EARTH
        VedicRashi.MITHUNA, VedicRashi.TULA, VedicRashi.KUMBHA -> RashiElementGroup.AIR
        VedicRashi.KARKA, VedicRashi.VRISHCHIKA, VedicRashi.MEENA -> RashiElementGroup.WATER
    }

    private val LUCKY_COLOR_HEX_MAP: List<Pair<String, String>> = listOf(
        "coral" to "#E85D4A",
        "vermilion" to "#E34234",
        "crimson" to "#B71C1C",
        "ruby" to "#C62828",
        "maroon" to "#7B1F2E",
        "red" to "#D32F2F",
        "saffron" to "#F57C00",
        "amber" to "#FFB300",
        "orange" to "#EF6C00",
        "copper" to "#B86B43",
        "turmeric" to "#E6A817",
        "golden" to "#D4A017",
        "gold" to "#D4A017",
        "yellow" to "#E0B422",
        "emerald" to "#1F8A5B",
        "forest" to "#2E6F40",
        "mint" to "#4DB69A",
        "sea green" to "#2A9D8F",
        "green" to "#2E7D32",
        "teal" to "#006D77",
        "electric blue" to "#1E6BD6",
        "royal blue" to "#284B9A",
        "sapphire" to "#1D4E89",
        "indigo" to "#3949AB",
        "sky blue" to "#4A90D9",
        "sea blue" to "#2B7A9E",
        "blue" to "#1E65A7",
        "pink" to "#D96C94",
        "lotus" to "#E07A9F",
        "purple" to "#7E57C2",
        "violet" to "#6C5CE7",
        "sandalwood" to "#C8A97E",
        "cream" to "#F2E6CE",
        "ivory" to "#F5EFE0",
        "silver" to "#B0BEC5",
        "pearl" to "#ECEFF1",
        "moonlight" to "#E3EBF3",
        "white" to "#F4F1EA"
    )

    fun resolveLuckyColorHex(colorName: String): String {
        val normalized = colorName.trim().lowercase()
        if (normalized.isEmpty()) return "#D97706"
        return LUCKY_COLOR_HEX_MAP.firstOrNull { (key, _) -> normalized.contains(key) }?.second
            ?: "#D97706"
    }

    fun computeAllRashis(
        period: HoroscopePeriod,
        year: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage,
        state: IndianState = IndianState.ALL_INDIA
    ): List<VedicHoroscopeReport> = VedicRashi.entries.map { rashi ->
        computeHoroscope(
            rashi = rashi,
            period = period,
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            language = language,
            state = state
        )
    }

    fun computeHoroscope(
        rashi: VedicRashi,
        period: HoroscopePeriod,
        year: Int,
        monthOneBased: Int,
        day: Int,
        language: IndianLanguage,
        state: IndianState = IndianState.ALL_INDIA
    ): VedicHoroscopeReport {
        val safeMonth = monthOneBased.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, 31)
        val dateIso = "%04d-%02d-%02d".format(year, safeMonth, safeDay)
        val panchang = PanchangEngine.computeForDate(year, safeMonth, safeDay, language, state)
        val meta = RASHI_META.getValue(rashi)

        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, safeMonth - 1)
            set(Calendar.DAY_OF_MONTH, safeDay)
        }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)

        // Exact Lahiri sidereal Moon Rashi from PanchangEngine astronomical computation
        val transitMoonRashiIndex = panchang.moonRashiIndex.coerceIn(0, 11)
        val transitMoonRashi = VedicRashi.byIndex(transitMoonRashiIndex)
        val chandraHouse = ((transitMoonRashiIndex - rashi.indexZeroBased + 12) % 12) + 1

        val chandraBaseScore = when (chandraHouse) {
            1, 3, 6, 10, 11 -> 88
            2, 5, 7, 9 -> 80
            4 -> 72
            12 -> 66
            else -> 62 // 8th Ashtama Chandra — calls for patience and calm planning
        }

        val chandraLabel = when (chandraHouse) {
            1 -> "1st House (Janma Chandra) — High vitality, magnetism & fresh personal initiative"
            2 -> "2nd House (Dhana Bhava) — Family harmony, sweet speech & steady financial inflow"
            3 -> "3rd House (Parakrama) — Courage, productive short travels & strong communication"
            4 -> "4th House (Sukha Bhava) — Home comforts, domestic care & emotional grounding"
            5 -> "5th House (Vidya & Mantra) — Creative spark, learning & joyful blessings"
            6 -> "6th House (Vijaya Bhava) — Overcoming obstacles, sharp discipline & work wins"
            7 -> "7th House (Sahayoga) — Fruitful partnerships, warmth & social grace"
            8 -> "8th House (Ashtama Chandra) — Move mindfully, avoid rushed risks & favor quiet Japa"
            9 -> "9th House (Bhagya Bhava) — Auspicious fortune, spiritual insight & mentor support"
            10 -> "10th House (Karma Bhava) — Career visibility, leadership & milestone progress"
            11 -> "11th House (Labha Bhava) — Peak gains, community support & fulfilled intentions"
            else -> "12th House (Vyaya & Dhyana) — Restful reflection, mindful spending & charity"
        }

        // Deterministic harmonic modulation per period so Daily / Weekly / Monthly / Yearly stay rich & distinct
        val periodOffset = when (period) {
            HoroscopePeriod.DAILY -> dayOfYear + rashi.indexZeroBased * 3
            HoroscopePeriod.WEEKLY -> (dayOfYear / 7) + rashi.indexZeroBased * 5
            HoroscopePeriod.MONTHLY -> safeMonth * 7 + rashi.indexZeroBased * 4 + year
            HoroscopePeriod.YEARLY -> year * 11 + rashi.indexZeroBased * 7
        }

        fun boundedScore(shift: Int): Int {
            val wave = ((periodOffset + shift * 5) % 15) - 6
            return (chandraBaseScore + wave).coerceIn(54, 97)
        }

        val careerScore = boundedScore(1)
        val loveScore = boundedScore(2)
        val healthScore = boundedScore(3)
        val spiritScore = boundedScore(4)
        val overallScore = ((careerScore + loveScore + healthScore + spiritScore) / 4).coerceIn(55, 97)

        val transits = GrahanGocharEngine.evaluatePlanetaryTransits(dateIso)
        val activeTransit = transits.firstOrNull { it.statusBadge.startsWith("Active Now") } ?: transits.firstOrNull()
        val gocharNote = activeTransit?.let {
            "${it.planetName}: ${it.fromRashi} → ${it.toRashi} (${it.statusBadge})"
        } ?: "Balanced Navagraha alignment"

        val periodRangeLabel = when (period) {
            HoroscopePeriod.DAILY -> "$dateIso · ${panchang.tithiName} · ${panchang.nakshatraName}"
            HoroscopePeriod.WEEKLY -> {
                val endCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 6) }
                val endIso = "%04d-%02d-%02d".format(
                    endCal.get(Calendar.YEAR),
                    endCal.get(Calendar.MONTH) + 1,
                    endCal.get(Calendar.DAY_OF_MONTH)
                )
                "Week: $dateIso to $endIso"
            }
            HoroscopePeriod.MONTHLY -> "Month: ${monthName(safeMonth)} $year · ${panchang.hinduMasaName}"
            HoroscopePeriod.YEARLY -> "Annual Rashifal $year · Vikram Samvat ${year + 57}"
        }

        val headline = buildHeadline(rashi, period, overallScore, chandraHouse)
        val overview = buildOverview(rashi, period, chandraHouse, panchang.tithiName, panchang.nakshatraName, gocharNote)

        val domains = listOf(
            HoroscopeDomainInsight(
                title = "Career & Finance",
                score = careerScore,
                guidance = buildCareerGuidance(period, careerScore, chandraHouse, rashi)
            ),
            HoroscopeDomainInsight(
                title = "Love & Family",
                score = loveScore,
                guidance = buildLoveGuidance(period, loveScore, chandraHouse)
            ),
            HoroscopeDomainInsight(
                title = "Health & Vitality",
                score = healthScore,
                guidance = buildHealthGuidance(period, healthScore, meta.element)
            ),
            HoroscopeDomainInsight(
                title = "Spiritual & Fortune",
                score = spiritScore,
                guidance = buildSpiritualGuidance(period, panchang.tithiName, meta.mantra)
            )
        )

        val luckyColor = meta.luckyColors[periodOffset.mod(meta.luckyColors.size)]
        val luckyNumber = meta.luckyNumbers[(periodOffset + dayOfWeek).mod(meta.luckyNumbers.size)]

        return VedicHoroscopeReport(
            rashi = rashi,
            odiaRashiName = meta.odiaName,
            element = meta.element,
            period = period,
            dateIso = dateIso,
            periodRangeLabel = periodRangeLabel,
            transitMoonRashi = transitMoonRashi,
            chandraBalaHouse = chandraHouse,
            chandraBalaSummary = chandraLabel,
            transitNakshatraName = panchang.nakshatraName,
            overallScore = overallScore,
            headline = headline,
            overview = overview,
            domains = domains,
            luckyColor = luckyColor,
            luckyNumber = luckyNumber,
            luckyDirection = meta.luckyDirection,
            auspiciousWindowIst = panchang.abhijitMuhurat,
            vedicRemedy = meta.baseRemedy,
            dailyMantra = meta.mantra,
            activeGocharNote = gocharNote
        )
    }

    private fun buildHeadline(rashi: VedicRashi, period: HoroscopePeriod, score: Int, chandraHouse: Int): String {
        val horizonWord = when (period) {
            HoroscopePeriod.DAILY -> "Today"
            HoroscopePeriod.WEEKLY -> "This Week"
            HoroscopePeriod.MONTHLY -> "This Month"
            HoroscopePeriod.YEARLY -> "This Year"
        }
        return when {
            chandraHouse == 8 && period == HoroscopePeriod.DAILY -> "$horizonWord Calls for Calm Strategy & Inner Focus"
            score >= 86 -> "$horizonWord Shines with Peak ${rashi.sanskritName} Momentum"
            score >= 76 -> "$horizonWord Brings Steady Growth & Warm Harmony"
            else -> "$horizonWord Favors Patient Planning & Grounded Steps"
        }
    }

    private fun buildOverview(
        rashi: VedicRashi,
        period: HoroscopePeriod,
        chandraHouse: Int,
        tithiName: String,
        nakshatraName: String,
        gocharNote: String
    ): String {
        return when (period) {
            HoroscopePeriod.DAILY ->
                "With Moon transiting House $chandraHouse from ${rashi.sanskritName} under $tithiName and $nakshatraName Nakshatra, prioritize clear conversations and align important commitments with Abhijit Muhurat."
            HoroscopePeriod.WEEKLY ->
                "Across the next 7 days, ${rashi.rulingPlanet} supports disciplined follow-through for ${rashi.sanskritName}. Early-week planning matures into visible progress by the weekend under $gocharNote."
            HoroscopePeriod.MONTHLY ->
                "This lunar-solar month highlights steady consolidation in work, family celebrations, and mindful budgeting for ${rashi.sanskritName}. Leverage Shukla Paksha days for launches and Krishna Paksha for completion."
            HoroscopePeriod.YEARLY ->
                "Guided by $gocharNote, this year invites ${rashi.sanskritName} natives to expand skills, strengthen long-term savings, and deepen family and spiritual roots with steady patience."
        }
    }

    private fun buildCareerGuidance(period: HoroscopePeriod, score: Int, chandraHouse: Int, rashi: VedicRashi): String {
        return when {
            score >= 84 -> "Strong recognition and financial clarity for ${rashi.sanskritName}. Ideal ${period.label.lowercase()} window for pitching ideas, closing pending milestones, and negotiating terms."
            chandraHouse == 8 && period == HoroscopePeriod.DAILY -> "Double-check financial details and avoid impulsive commitments; quiet research and behind-the-scenes work pay off best."
            else -> "Consistent effort and collaboration with trusted peers yield dependable returns. Focus on finishing existing tasks before starting new ventures."
        }
    }

    private fun buildLoveGuidance(period: HoroscopePeriod, score: Int, chandraHouse: Int): String {
        return when {
            score >= 84 || chandraHouse in setOf(2, 5, 7, 11) -> "Warm, uplifting conversations strengthen bonds with spouse, elders, and close friends. Share a festive meal or thoughtful gesture."
            else -> "Practice patient listening and gentle speech to keep home harmony glowing throughout this ${period.label.lowercase()} cycle."
        }
    }

    private fun buildHealthGuidance(period: HoroscopePeriod, score: Int, element: String): String {
        return when {
            score >= 82 -> "Vibrant stamina and clear focus. Morning sunlight, hydration, and light pranayama amplify your natural $element vitality."
            else -> "Prioritize restorative sleep, Satvik warm meals, and brief evening walks to keep your $element energy balanced through this ${period.label.lowercase()} phase."
        }
    }

    private fun buildSpiritualGuidance(period: HoroscopePeriod, tithiName: String, mantra: String): String {
        return "Under $tithiName, reciting \"$mantra\" 11 or 108 times brings serene intuition and auspicious momentum throughout this ${period.label.lowercase()} period."
    }

    private fun monthName(month: Int): String = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )[(month - 1).coerceIn(0, 11)]
}
