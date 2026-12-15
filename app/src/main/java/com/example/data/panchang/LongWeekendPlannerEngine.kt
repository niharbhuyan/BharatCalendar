package com.example.data.panchang

import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import java.util.Calendar

data class LongWeekendOpportunity(
    val id: String,
    val title: String,
    val startIso: String,
    val endIso: String,
    val totalDaysOff: Int,
    val leaveDaysNeeded: Int,
    val bridgeLeaveDateIso: String?,
    val bridgeLeaveHint: String,
    val festivalsIncluded: List<String>,
    val monthOneBased: Int,
    val dayOfMonth: Int
)

/**
 * Pure JVM India Long-Weekend & Smart Leave Planner.
 * Automatically scans the selected Indian state's holiday calendar for the displayed year
 * to discover natural 3-to-4-day long weekends and smart 1-day bridge-leave breaks.
 */
object LongWeekendPlannerEngine {

    fun findLongWeekends(
        year: Int,
        state: IndianState,
        languageCode: String = "en"
    ): List<LongWeekendOpportunity> {
        val holidays = HolidayDatabase.filterHolidays(year, state, null, "", languageCode)
        val holidayByDayOfYear = mutableMapOf<Int, MutableList<String>>()

        holidays.forEach { rec ->
            val cal = calendarFor(year, rec.month, rec.day)
            val doy = cal.get(Calendar.DAY_OF_YEAR)
            val name = rec.localizedTitle(languageCode)
            holidayByDayOfYear.getOrPut(doy) { mutableListOf() }.add(name)
        }

        val totalDaysInYear = calendarFor(year, 12, 31).get(Calendar.DAY_OF_YEAR)

        fun isWeekend(doy: Int): Boolean {
            val cal = calendarForDoy(year, doy)
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            return dow == Calendar.SATURDAY || dow == Calendar.SUNDAY
        }

        fun isOffDay(doy: Int): Boolean =
            doy in 1..totalDaysInYear && (isWeekend(doy) || holidayByDayOfYear.containsKey(doy))

        val results = mutableListOf<LongWeekendOpportunity>()
        val coveredHolidayDoys = mutableSetOf<Int>()

        // Pass 1: Natural 3+ day streaks (0 leaves needed)
        var d = 1
        while (d <= totalDaysInYear) {
            if (isOffDay(d)) {
                var end = d
                while (end + 1 <= totalDaysInYear && isOffDay(end + 1)) {
                    end++
                }
                val length = end - d + 1
                val includedHolidays = (d..end).flatMap { holidayByDayOfYear[it].orEmpty() }.distinct()
                if (length >= 3 && includedHolidays.isNotEmpty()) {
                    (d..end).forEach { if (holidayByDayOfYear.containsKey(it)) coveredHolidayDoys.add(it) }
                    val startCal = calendarForDoy(year, d)
                    val endCal = calendarForDoy(year, end)
                    val startIso = formatIso(startCal)
                    val endIso = formatIso(endCal)
                    results.add(
                        LongWeekendOpportunity(
                            id = "lw_natural_${startIso}_${endIso}",
                            title = "${includedHolidays.firstOrNull() ?: "Holiday"} Long Weekend",
                            startIso = startIso,
                            endIso = endIso,
                            totalDaysOff = length,
                            leaveDaysNeeded = 0,
                            bridgeLeaveDateIso = null,
                            bridgeLeaveHint = "Natural $length-day break — 0 leave days needed!",
                            festivalsIncluded = includedHolidays,
                            monthOneBased = startCal.get(Calendar.MONTH) + 1,
                            dayOfMonth = startCal.get(Calendar.DAY_OF_MONTH)
                        )
                    )
                }
                d = end + 1
            } else {
                d++
            }
        }

        // Pass 2: Smart 1-day Bridge Leave opportunities (Tuesday holiday -> take Mon; Thursday holiday -> take Fri)
        val sortedHolidayDoys = holidayByDayOfYear.keys.sorted()
        for (hDoy in sortedHolidayDoys) {
            if (hDoy in coveredHolidayDoys) continue
            val hCal = calendarForDoy(year, hDoy)
            val dow = hCal.get(Calendar.DAY_OF_WEEK)

            val bridgeDoy = when (dow) {
                Calendar.TUESDAY -> hDoy - 1 // Monday bridge
                Calendar.THURSDAY -> hDoy + 1 // Friday bridge
                else -> null
            } ?: continue

            if (bridgeDoy !in 1..totalDaysInYear || isOffDay(bridgeDoy)) continue

            var start = minOf(hDoy, bridgeDoy)
            while (start - 1 >= 1 && isOffDay(start - 1)) start--
            var end = maxOf(hDoy, bridgeDoy)
            while (end + 1 <= totalDaysInYear && isOffDay(end + 1)) end++

            val totalDays = end - start + 1
            if (totalDays >= 4) {
                val includedHolidays = (start..end).flatMap { holidayByDayOfYear[it].orEmpty() }.distinct()
                (start..end).forEach { if (holidayByDayOfYear.containsKey(it)) coveredHolidayDoys.add(it) }
                val startCal = calendarForDoy(year, start)
                val endCal = calendarForDoy(year, end)
                val bridgeCal = calendarForDoy(year, bridgeDoy)
                val bridgeIso = formatIso(bridgeCal)
                val bridgeDayName = if (dow == Calendar.TUESDAY) "Monday" else "Friday"

                results.add(
                    LongWeekendOpportunity(
                        id = "lw_bridge_${formatIso(startCal)}_${formatIso(endCal)}",
                        title = "${includedHolidays.firstOrNull() ?: "Holiday"} Smart $totalDays-Day Break",
                        startIso = formatIso(startCal),
                        endIso = formatIso(endCal),
                        totalDaysOff = totalDays,
                        leaveDaysNeeded = 1,
                        bridgeLeaveDateIso = bridgeIso,
                        bridgeLeaveHint = "Take 1 leave on $bridgeDayName ($bridgeIso) for a $totalDays-day getaway.",
                        festivalsIncluded = includedHolidays,
                        monthOneBased = startCal.get(Calendar.MONTH) + 1,
                        dayOfMonth = startCal.get(Calendar.DAY_OF_MONTH)
                    )
                )
            }
        }

        return results.sortedBy { it.startIso }
    }

    private fun calendarFor(year: Int, monthOneBased: Int, day: Int): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, 31))
        }

    private fun calendarForDoy(year: Int, dayOfYear: Int): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.DAY_OF_YEAR, dayOfYear)
        }

    private fun formatIso(cal: Calendar): String = "%04d-%02d-%02d".format(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )
}
