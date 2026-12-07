package com.example.data.panchang

import java.util.Calendar

data class NumerologyPlanetProfile(
    val number: Int, // 1..9
    val planetSanskrit: String,
    val planetEnglish: String,
    val archetype: String,
    val luckyColors: List<String>,
    val luckyWeekdays: List<String>,
    val rudrakshaAndGem: String,
    val friendlyNumbers: Set<Int>,
    val dailyMantra: String
)

data class MonthlyLuckyDay(
    val dateIso: String,
    val dayOfMonth: Int,
    val personalDayNumber: Int,
    val harmonyTier: String, // "Power Day", "Supportive", "Balanced"
    val isPowerDay: Boolean,
    val guidance: String
)

data class VedicNumerologyReport(
    val dobIso: String,
    val mulank: Int,
    val bhagyank: Int,
    val mulankProfile: NumerologyPlanetProfile,
    val bhagyankProfile: NumerologyPlanetProfile,
    val activeYearPersonalNumber: Int,
    val todayPersonalNumber: Int,
    val todayHarmonySummary: String,
    val monthLuckyDays: List<MonthlyLuckyDay>
)

/**
 * Pure JVM Vedic Numerology (Anka Jyotish) Engine computing Mulank (Birth Number),
 * Bhagyank (Destiny Number), planetary rulers, lucky colors/days, and personal monthly Power Days.
 */
object VedicNumerologyEngine {

    private val PROFILES: Map<Int, NumerologyPlanetProfile> = mapOf(
        1 to NumerologyPlanetProfile(
            number = 1, planetSanskrit = "Surya", planetEnglish = "Sun",
            archetype = "Leadership, clarity, vitality, and pioneering initiative",
            luckyColors = listOf("Saffron Gold", "Warm Amber", "Ruby"),
            luckyWeekdays = listOf("Sunday", "Monday", "Thursday"),
            rudrakshaAndGem = "1-Mukhi Rudraksha · Manikya (Ruby)",
            friendlyNumbers = setOf(1, 2, 3, 5, 9),
            dailyMantra = "Om Suryaya Namah"
        ),
        2 to NumerologyPlanetProfile(
            number = 2, planetSanskrit = "Chandra", planetEnglish = "Moon",
            archetype = "Intuition, harmony, artistry, and emotional wisdom",
            luckyColors = listOf("Pearl White", "Silver", "Soft Mint"),
            luckyWeekdays = listOf("Monday", "Sunday", "Friday"),
            rudrakshaAndGem = "2-Mukhi Rudraksha · Moti (Pearl)",
            friendlyNumbers = setOf(1, 2, 3, 5),
            dailyMantra = "Om Somaya Namah"
        ),
        3 to NumerologyPlanetProfile(
            number = 3, planetSanskrit = "Brihaspati", planetEnglish = "Jupiter",
            archetype = "Wisdom, teaching, dharma, expansion, and optimism",
            luckyColors = listOf("Turmeric Yellow", "Saffron", "Cream"),
            luckyWeekdays = listOf("Thursday", "Sunday", "Tuesday"),
            rudrakshaAndGem = "5-Mukhi Rudraksha · Pukhraj (Yellow Sapphire)",
            friendlyNumbers = setOf(1, 2, 3, 9),
            dailyMantra = "Om Gurave Namah"
        ),
        4 to NumerologyPlanetProfile(
            number = 4, planetSanskrit = "Rahu", planetEnglish = "North Node",
            archetype = "Original thinking, systems mastery, and resilience",
            luckyColors = listOf("Electric Blue", "Slate", "Soft Grey"),
            luckyWeekdays = listOf("Saturday", "Wednesday", "Friday"),
            rudrakshaAndGem = "8-Mukhi Rudraksha · Gomed (Hessonite)",
            friendlyNumbers = setOf(4, 5, 6, 8),
            dailyMantra = "Om Bhairavaya Namah"
        ),
        5 to NumerologyPlanetProfile(
            number = 5, planetSanskrit = "Budha", planetEnglish = "Mercury",
            archetype = "Intellect, communication, trade, and adaptability",
            luckyColors = listOf("Emerald Green", "Ivory", "Turquoise"),
            luckyWeekdays = listOf("Wednesday", "Friday", "Saturday"),
            rudrakshaAndGem = "4-Mukhi Rudraksha · Panna (Emerald)",
            friendlyNumbers = setOf(1, 2, 5, 6),
            dailyMantra = "Om Budhaya Namah"
        ),
        6 to NumerologyPlanetProfile(
            number = 6, planetSanskrit = "Shukra", planetEnglish = "Venus",
            archetype = "Beauty, family grace, hospitality, and prosperity",
            luckyColors = listOf("Lotus Pink", "Pure White", "Sky Blue"),
            luckyWeekdays = listOf("Friday", "Wednesday", "Saturday"),
            rudrakshaAndGem = "6-Mukhi Rudraksha · Opal / Diamond",
            friendlyNumbers = setOf(4, 5, 6, 8),
            dailyMantra = "Om Shukraya Namah"
        ),
        7 to NumerologyPlanetProfile(
            number = 7, planetSanskrit = "Ketu", planetEnglish = "South Node",
            archetype = "Contemplation, spiritual insight, research, and devotion",
            luckyColors = listOf("Sandalwood Cream", "Sea Green", "Soft Violet"),
            luckyWeekdays = listOf("Monday", "Sunday", "Thursday"),
            rudrakshaAndGem = "9-Mukhi Rudraksha · Lehsunia (Cat's Eye)",
            friendlyNumbers = setOf(1, 2, 3, 7),
            dailyMantra = "Om Gan Ganapataye Namah"
        ),
        8 to NumerologyPlanetProfile(
            number = 8, planetSanskrit = "Shani", planetEnglish = "Saturn",
            archetype = "Discipline, justice, long-term endurance, and karmic reward",
            luckyColors = listOf("Indigo", "Deep Teal", "Royal Blue"),
            luckyWeekdays = listOf("Saturday", "Wednesday", "Friday"),
            rudrakshaAndGem = "7-Mukhi Rudraksha · Neelam (Blue Sapphire)",
            friendlyNumbers = setOf(4, 5, 6, 8),
            dailyMantra = "Om Sham Shanicharaya Namah"
        ),
        9 to NumerologyPlanetProfile(
            number = 9, planetSanskrit = "Mangala", planetEnglish = "Mars",
            archetype = "Courage, protection, service, and decisive action",
            luckyColors = listOf("Vermilion Red", "Coral", "Warm Terracotta"),
            luckyWeekdays = listOf("Tuesday", "Thursday", "Sunday"),
            rudrakshaAndGem = "3-Mukhi Rudraksha · Moonga (Red Coral)",
            friendlyNumbers = setOf(1, 2, 3, 9),
            dailyMantra = "Om Mangalaya Namah"
        )
    )

    fun reduceToSingleDigit(value: Int): Int {
        var n = kotlin.math.abs(value)
        if (n == 0) return 1
        while (n > 9) {
            var sum = 0
            while (n > 0) {
                sum += n % 10
                n /= 10
            }
            n = sum
        }
        return n.coerceIn(1, 9)
    }

    fun computeReport(
        birthYear: Int,
        birthMonth: Int,
        birthDay: Int,
        targetYear: Int,
        targetMonth: Int,
        selectedDay: Int
    ): VedicNumerologyReport {
        val safeBirthMonth = birthMonth.coerceIn(1, 12)
        val safeBirthDay = birthDay.coerceIn(1, 31)
        val safeTargetMonth = targetMonth.coerceIn(1, 12)

        val mulank = reduceToSingleDigit(safeBirthDay)
        val bhagyank = reduceToSingleDigit(
            digitSum(birthYear) + digitSum(safeBirthMonth) + digitSum(safeBirthDay)
        )
        val mulankProfile = PROFILES.getValue(mulank)
        val bhagyankProfile = PROFILES.getValue(bhagyank)

        val personalYear = reduceToSingleDigit(
            digitSum(safeBirthDay) + digitSum(safeBirthMonth) + digitSum(targetYear)
        )

        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, targetYear)
            set(Calendar.MONTH, safeTargetMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val luckyDays = (1..daysInMonth).map { day ->
            val universalDay = reduceToSingleDigit(digitSum(targetYear) + digitSum(safeTargetMonth) + digitSum(day))
            val personalDay = reduceToSingleDigit(personalYear + safeTargetMonth + day)
            val matchesMulank = personalDay == mulank || universalDay == mulank || day % 9 == mulank % 9
            val inFriendly = personalDay in mulankProfile.friendlyNumbers &&
                universalDay in bhagyankProfile.friendlyNumbers

            val (tier, isPower, guidance) = when {
                matchesMulank && personalDay in mulankProfile.friendlyNumbers -> Triple(
                    "Power Day",
                    true,
                    "Strong ${mulankProfile.planetSanskrit} alignment — ideal for key decisions, launches, and Sankalp."
                )
                inFriendly -> Triple(
                    "Supportive",
                    false,
                    "Harmonious ${PROFILES.getValue(personalDay).planetSanskrit} energy for collaboration and steady progress."
                )
                else -> Triple(
                    "Balanced",
                    false,
                    "Good for routine work, study, and mindful reflection."
                )
            }

            MonthlyLuckyDay(
                dateIso = "%04d-%02d-%02d".format(targetYear, safeTargetMonth, day),
                dayOfMonth = day,
                personalDayNumber = personalDay,
                harmonyTier = tier,
                isPowerDay = isPower,
                guidance = guidance
            )
        }

        val clampedDay = selectedDay.coerceIn(1, daysInMonth)
        val selectedDayEntry = luckyDays[clampedDay - 1]
        val todaySummary = "Personal Day ${selectedDayEntry.personalDayNumber} (${selectedDayEntry.harmonyTier}) · ${selectedDayEntry.guidance}"

        return VedicNumerologyReport(
            dobIso = "%04d-%02d-%02d".format(birthYear, safeBirthMonth, safeBirthDay),
            mulank = mulank,
            bhagyank = bhagyank,
            mulankProfile = mulankProfile,
            bhagyankProfile = bhagyankProfile,
            activeYearPersonalNumber = personalYear,
            todayPersonalNumber = selectedDayEntry.personalDayNumber,
            todayHarmonySummary = todaySummary,
            monthLuckyDays = luckyDays
        )
    }

    private fun digitSum(value: Int): Int {
        var n = kotlin.math.abs(value)
        var s = 0
        while (n > 0) {
            s += n % 10
            n /= 10
        }
        return s
    }
}
