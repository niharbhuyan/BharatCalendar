package com.example.data.panchang

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.firebase.CalendarEvent
import com.example.data.holidays.AuspiciousDatesDatabase
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.localization.IndianLanguage
import java.io.File
import java.util.Calendar
import java.util.UUID

/**
 * Generates RFC 5545 (.ics) iCalendar files for one-tap import into Google Calendar,
 * Outlook, or Apple Calendar, supporting Festivals, Ekadashi/Vrats, Monthly Muhurats,
 * Lunar Tithi Anniversaries, and Personal Events.
 */
object IcsCalendarExporter {

    private fun escapeIcsText(raw: String): String = raw
        .replace("\\", "\\\\")
        .replace(";", "\\;")
        .replace(",", "\\,")
        .replace("\r\n", "\\n")
        .replace("\n", "\\n")

    private fun formatAllDayDate(year: Int, monthOneBased: Int, day: Int): String =
        "%04d%02d%02d".format(year, monthOneBased, day)

    private fun nextDayAllDayDate(year: Int, monthOneBased: Int, day: Int): String {
        val cal = Calendar.getInstance().apply {
            set(year, monthOneBased - 1, day)
            add(Calendar.DAY_OF_MONTH, 1)
        }
        return formatAllDayDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun formatLocalDateTime(year: Int, monthOneBased: Int, day: Int, minutesFromMidnight: Int): String {
        val clamped = minutesFromMidnight.coerceIn(0, 23 * 60 + 59)
        val hh = clamped / 60
        val mm = clamped % 60
        return "%04d%02d%02dT%02d%02d00".format(year, monthOneBased, day, hh, mm)
    }

    private fun appendAllDayEvent(
        sb: StringBuilder,
        uid: String,
        year: Int,
        monthOneBased: Int,
        day: Int,
        summary: String,
        description: String,
        category: String
    ) {
        val start = formatAllDayDate(year, monthOneBased, day)
        val end = nextDayAllDayDate(year, monthOneBased, day)
        sb.appendLine("BEGIN:VEVENT")
        sb.appendLine("UID:$uid@bharatcalendar.app")
        sb.appendLine("DTSTART;VALUE=DATE:$start")
        sb.appendLine("DTEND;VALUE=DATE:$end")
        sb.appendLine("SUMMARY:${escapeIcsText(summary)}")
        sb.appendLine("DESCRIPTION:${escapeIcsText(description)}")
        sb.appendLine("CATEGORIES:${escapeIcsText(category)}")
        sb.appendLine("END:VEVENT")
    }

    private fun appendTimedEvent(
        sb: StringBuilder,
        uid: String,
        year: Int,
        monthOneBased: Int,
        day: Int,
        startMinutes: Int,
        endMinutes: Int,
        summary: String,
        description: String,
        category: String
    ) {
        val dtStart = formatLocalDateTime(year, monthOneBased, day, startMinutes)
        val dtEnd = formatLocalDateTime(year, monthOneBased, day, endMinutes.coerceAtLeast(startMinutes + 15))
        sb.appendLine("BEGIN:VEVENT")
        sb.appendLine("UID:$uid@bharatcalendar.app")
        sb.appendLine("DTSTART:$dtStart")
        sb.appendLine("DTEND:$dtEnd")
        sb.appendLine("SUMMARY:${escapeIcsText(summary)}")
        sb.appendLine("DESCRIPTION:${escapeIcsText(description)}")
        sb.appendLine("CATEGORIES:${escapeIcsText(category)}")
        sb.appendLine("END:VEVENT")
    }

    fun buildFestivalsAndVratsIcs(
        year: Int,
        monthFilterOneBased: Int? = null,
        state: IndianState,
        language: IndianLanguage,
        holidays: List<HolidayRecord>,
        includeVrats: Boolean = true,
        lunarAnniversaries: List<ResolvedLunarAnniversary> = emptyList(),
        personalEvents: List<CalendarEvent> = emptyList()
    ): String {
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCALENDAR")
        sb.appendLine("VERSION:2.0")
        sb.appendLine("PRODID:-//Bharat Calendar//Vedic Panchang & Holidays//EN")
        sb.appendLine("CALSCALE:GREGORIAN")
        sb.appendLine("METHOD:PUBLISH")
        sb.appendLine("X-WR-CALNAME:${escapeIcsText("Bharat Calendar (${state.displayName} · $year)")}")

        // 1. Holidays & Regional Festivals
        holidays
            .filter { monthFilterOneBased == null || it.month == monthFilterOneBased }
            .forEachIndexed { idx, rec ->
                val title = rec.localizedTitle(language.code)
                val panchang = PanchangEngine.computeForDate(rec.year, rec.month, rec.day, language, state)
                val desc = "${rec.description}\nTithi: ${panchang.tithiName} (${panchang.pakshaName}), ${panchang.hinduMasaName}"
                appendAllDayEvent(
                    sb = sb,
                    uid = "holiday_${rec.year}_${rec.month}_${rec.day}_$idx",
                    year = rec.year,
                    monthOneBased = rec.month,
                    day = rec.day,
                    summary = title,
                    description = desc,
                    category = rec.significance.name
                )
            }

        // 2. Ekadashi, Purnima, Amavasya & Pradosh Vrats
        if (includeVrats) {
            val months = if (monthFilterOneBased != null) listOf(monthFilterOneBased) else (1..12).toList()
            months.forEach { m ->
                val cal = Calendar.getInstance().apply { set(year, m - 1, 1) }
                val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                for (d in 1..daysInMonth) {
                    val panchang = PanchangEngine.computeForDate(year, m, d, language, state)
                    val isSpecialVrat = panchang.tithiNumber in setOf(11, 13, 15)
                    val auspiciousList = AuspiciousDatesDatabase.auspiciousDatesForDay(year, m, d, language.code)
                    val isShukla = panchang.tithiIndex in 0..14
                    if (isSpecialVrat || auspiciousList.isNotEmpty()) {
                        val label = when {
                            auspiciousList.isNotEmpty() -> auspiciousList.joinToString(" · ") { it.localizedName }
                            panchang.tithiNumber == 11 -> "Ekadashi Vrat (${panchang.pakshaName})"
                            panchang.tithiNumber == 13 -> "Pradosh Vrat (${panchang.pakshaName})"
                            isShukla && panchang.tithiNumber == 15 -> "Purnima Vrat (${panchang.hinduMasaName})"
                            !isShukla && panchang.tithiNumber == 15 -> "Amavasya (${panchang.hinduMasaName})"
                            else -> ""
                        }
                        if (label.isNotBlank()) {
                            appendAllDayEvent(
                                sb = sb,
                                uid = "vrat_${year}_${m}_$d",
                                year = year,
                                monthOneBased = m,
                                day = d,
                                summary = label,
                                description = "Nakshatra: ${panchang.nakshatraName} · Sunrise ${panchang.sunriseTime} · Abhijit ${panchang.abhijitMuhurat}",
                                category = "VRAT_PANCHANG"
                            )
                        }
                    }
                }
            }
        }

        // 3. Lunar Tithi-Based Anniversaries
        lunarAnniversaries.forEach { ann ->
            appendAllDayEvent(
                sb = sb,
                uid = "lunar_ann_${ann.record.id}_${ann.nextDateIso}",
                year = ann.nextYear,
                monthOneBased = ann.nextMonth,
                day = ann.nextDay,
                summary = "${ann.record.title} (${ann.record.personName.ifBlank { ann.record.type.label }})",
                description = "${ann.record.type.label}: ${ann.masaLabel} · ${ann.pakshaLabel} ${ann.tithiLabel}. ${ann.record.notes}",
                category = "LUNAR_TITHI_REMINDER"
            )
        }

        // 4. User Personal Events
        personalEvents.forEach { evt ->
            val parts = evt.dateIso.split("-")
            if (parts.size == 3) {
                val ey = parts[0].toIntOrNull() ?: year
                val em = parts[1].toIntOrNull() ?: 1
                val ed = parts[2].toIntOrNull() ?: 1
                if (monthFilterOneBased == null || em == monthFilterOneBased) {
                    appendAllDayEvent(
                        sb = sb,
                        uid = "user_evt_${evt.id}",
                        year = ey,
                        monthOneBased = em,
                        day = ed,
                        summary = evt.title,
                        description = evt.notes ?: evt.timeLabel.orEmpty(),
                        category = evt.category
                    )
                }
            }
        }

        sb.appendLine("END:VCALENDAR")
        return sb.toString()
    }

    fun buildMonthlyMuhuratsIcs(
        year: Int,
        monthOneBased: Int,
        state: IndianState,
        language: IndianLanguage,
        latitude: Double?,
        longitude: Double?,
        locationLabel: String
    ): String {
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCALENDAR")
        sb.appendLine("VERSION:2.0")
        sb.appendLine("PRODID:-//Bharat Calendar//Daily Muhurats//EN")
        sb.appendLine("CALSCALE:GREGORIAN")
        sb.appendLine("METHOD:PUBLISH")
        sb.appendLine("X-WR-CALNAME:${escapeIcsText("Shubh Muhurat & Rahu Kaal ($locationLabel)")}")

        val cal = Calendar.getInstance().apply { set(year, monthOneBased - 1, 1) }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (d in 1..daysInMonth) {
            val report = ChoghadiyaHoraEngine.computeDayReport(
                year = year,
                monthOneBased = monthOneBased,
                day = d,
                state = state,
                latitude = latitude,
                longitude = longitude,
                locationLabel = locationLabel,
                language = language,
                isTodayDate = false
            )
            report.auspiciousMuhurats.firstOrNull { it.id == "abhijit_muhurat" }?.let { abhijit ->
                appendTimedEvent(
                    sb = sb,
                    uid = "abhijit_${year}_${monthOneBased}_$d",
                    year = year,
                    monthOneBased = monthOneBased,
                    day = d,
                    startMinutes = abhijit.startMinutesFromMidnight % (24 * 60),
                    endMinutes = abhijit.endMinutesFromMidnight % (24 * 60),
                    summary = "Abhijit Muhurat (Shubh)",
                    description = "${abhijit.guidance} · Location: $locationLabel",
                    category = "SHUBH_MUHURAT"
                )
            }
            report.inauspiciousMuhurats.firstOrNull { it.id == "rahu_kaal" }?.let { rahu ->
                appendTimedEvent(
                    sb = sb,
                    uid = "rahu_${year}_${monthOneBased}_$d",
                    year = year,
                    monthOneBased = monthOneBased,
                    day = d,
                    startMinutes = rahu.startMinutesFromMidnight % (24 * 60),
                    endMinutes = rahu.endMinutesFromMidnight % (24 * 60),
                    summary = "Rahu Kaal (Avoid New Starts)",
                    description = "${rahu.guidance} · Location: $locationLabel",
                    category = "RAHU_KAAL"
                )
            }
        }

        sb.appendLine("END:VCALENDAR")
        return sb.toString()
    }

    fun exportAndShareIcs(
        context: Context,
        fileName: String,
        icsContent: String,
        chooserTitle: String = "Import into Google Calendar"
    ): Result<File> {
        return runCatching {
            val dir = File(context.cacheDir, "shared_calendars").apply { mkdirs() }
            val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val file = File(dir, if (safeName.endsWith(".ics")) safeName else "$safeName.ics")
            file.writeText(icsContent, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/calendar"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, safeName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            file
        }
    }
}
