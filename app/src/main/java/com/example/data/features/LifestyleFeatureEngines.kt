package com.example.data.features

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.provider.CalendarContract
import androidx.core.content.FileProvider
import com.example.data.firebase.CalendarEvent
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.ResolvedLunarAnniversary
import com.example.data.panchang.ShubhMuhuratWindow
import com.example.data.panchang.VedicHoroscopeReport
import com.example.localization.IndianLanguage
import com.example.notifications.PanchangAlarmEngine
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object MuhuratConflictChecker {

    fun parseRangeMinutes(raw: String?): Pair<Int, Int>? {
        if (raw.isNullOrBlank()) return null
        val cleaned = raw
            .replace("–", "-")
            .replace("—", "-")
            .replace("to", "-", ignoreCase = true)
        val parts = cleaned.split("-")
        if (parts.size >= 2) {
            val start = PanchangAlarmEngine.parseSingleTimeToMinutes(parts[0].trim())
            val end = PanchangAlarmEngine.parseSingleTimeToMinutes(parts[1].trim())
            if (start != null && end != null && end > start) return start to end
        }
        val single = PanchangAlarmEngine.parseSingleTimeToMinutes(raw.trim()) ?: return null
        return single to (single + 60).coerceAtMost(24 * 60)
    }

    fun evaluate(
        muhurats: List<ShubhMuhuratWindow>,
        events: List<CalendarEvent>
    ): List<MuhuratConflictReport> {
        return muhurats.map { window ->
            val dayEvents = events.filter { it.dateIso == window.dateIso }
            if (dayEvents.isEmpty()) {
                return@map MuhuratConflictReport(
                    title = window.ceremony.title,
                    dateIso = window.dateIso,
                    timeWindowLabel = window.auspiciousWindowIst,
                    gradeLabel = window.qualityRating,
                    status = MuhuratConflictStatus.FREE,
                    conflictingEventTitles = emptyList(),
                    recommendation = "Completely clear schedule — ideal window to book ${window.ceremony.title}."
                )
            }

            val muhuratRange = parseRangeMinutes(window.auspiciousWindowIst)
            val conflicts = mutableListOf<String>()
            var hasHardOverlap = false
            var hasAllDayEvent = false

            dayEvents.forEach { ev ->
                val evRange = parseRangeMinutes(ev.timeLabel)
                if (evRange == null) {
                    hasAllDayEvent = true
                    conflicts.add(ev.title)
                } else if (muhuratRange != null) {
                    val overlap = minOf(muhuratRange.second, evRange.second) - maxOf(muhuratRange.first, evRange.first)
                    if (overlap > 0) {
                        hasHardOverlap = true
                        conflicts.add(ev.title)
                    }
                }
            }

            val status = when {
                hasHardOverlap -> MuhuratConflictStatus.CONFLICT
                hasAllDayEvent -> MuhuratConflictStatus.PARTIAL_OVERLAP
                else -> MuhuratConflictStatus.FREE
            }

            val recommendation = when (status) {
                MuhuratConflictStatus.FREE -> "Your events on ${window.dateIso} fall outside this Muhurat window."
                MuhuratConflictStatus.PARTIAL_OVERLAP -> "All-day item noted (${conflicts.joinToString(", ")}). Confirm exact timing before booking."
                MuhuratConflictStatus.CONFLICT -> "Overlaps with ${conflicts.joinToString(", ")}. Consider rescheduling or choosing the next free slot."
            }

            MuhuratConflictReport(
                title = window.ceremony.title,
                dateIso = window.dateIso,
                timeWindowLabel = window.auspiciousWindowIst,
                gradeLabel = window.qualityRating,
                status = status,
                conflictingEventTitles = conflicts,
                recommendation = recommendation
            )
        }
    }
}

object DiasporaSolarCalculator {

    fun detectMatchingHub(timeZoneId: String = TimeZone.getDefault().id): DiasporaCityHub {
        val exact = LifestyleFeatureCatalogs.DIASPORA_HUBS.firstOrNull {
            it.timeZoneId.equals(timeZoneId, ignoreCase = true)
        }
        if (exact != null) return exact
        val regionPrefix = timeZoneId.substringBefore("/")
        return when (regionPrefix) {
            "America" -> LifestyleFeatureCatalogs.DIASPORA_HUBS.firstOrNull { it.id == "us_nyc" }
            "Europe" -> LifestyleFeatureCatalogs.DIASPORA_HUBS.firstOrNull { it.id == "uk_london" }
            "Australia" -> LifestyleFeatureCatalogs.DIASPORA_HUBS.firstOrNull { it.id == "au_sydney" }
            "Pacific" -> LifestyleFeatureCatalogs.DIASPORA_HUBS.firstOrNull { it.id == "nz_auckland" }
            else -> LifestyleFeatureCatalogs.DIASPORA_HUBS.firstOrNull { it.id == "india_delhi" }
        } ?: LifestyleFeatureCatalogs.DIASPORA_HUBS.first()
    }

    fun calculateForHub(
        hub: DiasporaCityHub,
        year: Int,
        monthOneBased: Int,
        day: Int
    ): DiasporaSolarSchedule {
        val tz = TimeZone.getTimeZone(hub.timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val offsetHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun..6=Sat

        // NOAA solar approximation
        val gamma = (2.0 * PI / 365.0) * (dayOfYear - 1)
        val eqTime = 229.18 * (
            0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
                0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma)
            )
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)

        val latRad = hub.latitude * PI / 180.0
        val zenithRad = 90.833 * PI / 180.0
        val cosHa = ((cos(zenithRad) / (cos(latRad) * cos(decl))) - tan(latRad) * tan(decl))
            .coerceIn(-0.999, 0.999)
        val haDeg = acos(cosHa) * 180.0 / PI

        val solarNoonMin = (720.0 - 4.0 * hub.longitude - eqTime + offsetHours * 60.0)
        val sunriseMin = (solarNoonMin - 4.0 * haDeg).roundToInt()
        val sunsetMin = (solarNoonMin + 4.0 * haDeg).roundToInt()
        val dayLenMin = (sunsetMin - sunriseMin).coerceAtLeast(60)

        // Vedic Rahu Kaal slot index (0-based eighth of daytime) by weekday Sun..Sat
        val rahuSlotByDow = intArrayOf(7, 1, 6, 4, 5, 3, 2)
        val slotIndex = rahuSlotByDow[dayOfWeek.coerceIn(0, 6)]
        val slotLen = dayLenMin / 8.0
        val rahuStart = (sunriseMin + slotIndex * slotLen).roundToInt()
        val rahuEnd = (sunriseMin + (slotIndex + 1) * slotLen).roundToInt()

        // Abhijit Muhurat = 8th of 15 daytime muhurtas centered on solar noon
        val muhurtaLen = dayLenMin / 15.0
        val abhijitStart = (solarNoonMin - muhurtaLen * 0.5).roundToInt()
        val abhijitEnd = (solarNoonMin + muhurtaLen * 0.5).roundToInt()

        val absOff = kotlin.math.abs(offsetHours)
        val offSign = if (offsetHours >= 0) "+" else "-"
        val offH = floor(absOff).toInt()
        val offM = ((absOff - offH) * 60.0).roundToInt()
        val offsetLabel = if (offM == 0) {
            "UTC$offSign$offH"
        } else {
            String.format(Locale.US, "UTC%s%d:%02d", offSign, offH, offM)
        }

        val hrs = dayLenMin / 60
        val mins = dayLenMin % 60
        val dateIso = String.format(Locale.US, "%04d-%02d-%02d", year, monthOneBased, day)

        return DiasporaSolarSchedule(
            hub = hub,
            dateIso = dateIso,
            utcOffsetLabel = offsetLabel,
            sunriseLocal = formatClockMinutes(sunriseMin),
            solarNoonLocal = formatClockMinutes(solarNoonMin.roundToInt()),
            sunsetLocal = formatClockMinutes(sunsetMin),
            abhijitMuhuratLocal = "${formatClockMinutes(abhijitStart)} – ${formatClockMinutes(abhijitEnd)}",
            rahuKaalLocal = "${formatClockMinutes(rahuStart)} – ${formatClockMinutes(rahuEnd)}",
            dayLengthLabel = "${hrs}h ${mins}m"
        )
    }

    private fun formatClockMinutes(totalMinutes: Int): String {
        val wrapped = ((totalMinutes % 1440) + 1440) % 1440
        val h24 = wrapped / 60
        val m = wrapped % 60
        val period = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, period)
    }
}

object MorningBriefingBuilder {

    fun build(
        panchang: PanchangInfo,
        horoscope: VedicHoroscopeReport,
        todayHolidays: List<HolidayRecord>,
        language: IndianLanguage,
        useNativeNumerals: Boolean
    ): MorningBriefingPayload {
        val fmt: (String) -> String = { language.formatDigitsInText(it, useNativeNumerals) }
        val festLine = if (todayHolidays.isNotEmpty()) {
            todayHolidays.joinToString(", ") { it.localizedTitle(language.code) }
        } else {
            null
        }
        val headline = buildString {
            append("Good Morning · ")
            append(panchang.tithiName)
            if (festLine != null) append(" · $festLine")
        }
        val bullets = buildList {
            add("Tithi: ${panchang.tithiName} (${panchang.pakshaName}) · Nakshatra: ${panchang.nakshatraName}")
            add("Sunrise: ${fmt(panchang.sunriseTime)} · Sunset: ${fmt(panchang.sunsetTime)}")
            add("Abhijit Muhurat: ${fmt(panchang.abhijitMuhurat)}")
            add("Avoid Rahu Kaal: ${fmt(panchang.rahuKaal)}")
            if (festLine != null) add("Today's Festival: $festLine")
            add("${horoscope.rashi.sanskritName} Score: ${fmt("${horoscope.overallScore}%")}")
            add("Lucky Color: ${horoscope.luckyColor} · No. ${language.formatNumber(horoscope.luckyNumber, useNativeNumerals)}")
        }
        val spoken = buildString {
            append("Namaste! Here is your Bharat Calendar morning briefing for ")
            append(panchang.locationLabel)
            append(". Today is ")
            append(panchang.varaName)
            append(", ")
            append(panchang.pakshaName)
            append(" ")
            append(panchang.tithiName)
            append(" with ")
            append(panchang.nakshatraName)
            append(" Nakshatra. ")
            if (festLine != null) {
                append("Today marks ")
                append(festLine)
                append(". ")
            }
            append("Sunrise is at ")
            append(panchang.sunriseTime)
            append(" and sunset is at ")
            append(panchang.sunsetTime)
            append(". Your auspicious Abhijit Muhurat is from ")
            append(panchang.abhijitMuhurat)
            append(". Please avoid starting major tasks during Rahu Kaal, from ")
            append(panchang.rahuKaal)
            append(". For ")
            append(horoscope.rashi.englishName)
            append(" Rashi, today's cosmic score is ")
            append(horoscope.overallScore)
            append(" percent. ")
            append(horoscope.headline)
            append(". Lucky color is ")
            append(horoscope.luckyColor)
            append(" and lucky number is ")
            append(horoscope.luckyNumber)
            append(". Wishing you a peaceful and auspicious day!")
        }
        return MorningBriefingPayload(
            headline = headline,
            spokenScript = spoken,
            bulletHighlights = bullets,
            dateIso = panchang.dateIso,
            languageCode = language.code
        )
    }
}

object SystemCalendarSyncHelper {

    fun buildInsertEventIntent(
        title: String,
        description: String,
        dateIso: String
    ): Intent {
        val parts = dateIso.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val month = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val day = parts.getOrNull(2)?.toIntOrNull() ?: 1
        val begin = Calendar.getInstance().apply {
            set(year, month, day, 7, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = begin + 60 * 60 * 1000L
        return Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, begin)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end)
            putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
        }
    }

    fun buildIcsCalendarText(
        anniversaries: List<ResolvedLunarAnniversary>,
        holidays: List<HolidayRecord>,
        languageCode: String
    ): String = buildString {
        appendLine("BEGIN:VCALENDAR")
        appendLine("VERSION:2.0")
        appendLine("PRODID:-//Bharat Calendar//Lunar Sync//EN")
        appendLine("CALSCALE:GREGORIAN")
        anniversaries.forEach { ann ->
            val compactDate = ann.nextDateIso.replace("-", "")
            val lunarSummary = "${ann.masaLabel} · ${ann.pakshaLabel} ${ann.tithiLabel}"
            appendLine("BEGIN:VEVENT")
            appendLine("UID:lunar-${ann.record.id}@bharatcalendar")
            appendLine("DTSTART;VALUE=DATE:$compactDate")
            appendLine("SUMMARY:${escapeIcs(ann.record.title)} (${escapeIcs(ann.record.type.label)})")
            appendLine("DESCRIPTION:${escapeIcs(lunarSummary)}")
            appendLine("END:VEVENT")
        }
        holidays.take(25).forEach { holiday ->
            val compactDate = holiday.dateIso().replace("-", "")
            appendLine("BEGIN:VEVENT")
            appendLine("UID:hol-${holiday.id}@bharatcalendar")
            appendLine("DTSTART;VALUE=DATE:$compactDate")
            appendLine("SUMMARY:${escapeIcs(holiday.localizedTitle(languageCode))}")
            appendLine("DESCRIPTION:${escapeIcs(holiday.description)}")
            appendLine("END:VEVENT")
        }
        appendLine("END:VCALENDAR")
    }

    private fun escapeIcs(text: String): String =
        text.replace("\\", "\\\\").replace(",", "\\,").replace(";", "\\;").replace("\n", "\\n")
}

object OfflineRegionalPackManager {
    private const val DIR_NAME = "offline_packs"

    private fun packsDir(context: Context): File =
        File(context.filesDir, DIR_NAME).apply { if (!exists()) mkdirs() }

    private fun packFileName(stateCode: String, languageCode: String, year: Int): String =
        "pack_${stateCode.lowercase(Locale.ROOT)}_${languageCode.lowercase(Locale.ROOT)}_$year.json"

    fun saveOrUpdatePack(
        context: Context,
        state: IndianState,
        languageCode: String,
        year: Int
    ): OfflinePackMetadata {
        val holidays = HolidayDatabase.forStateAndYear(state, year)
        val temples = LifestyleFeatureCatalogs.templesPrioritizedForState(state)
        val stories = LifestyleFeatureCatalogs.FESTIVAL_STORIES

        val root = JSONObject().apply {
            put("stateCode", state.code)
            put("stateName", state.displayName)
            put("languageCode", languageCode)
            put("year", year)
            put("updatedAtEpochMs", System.currentTimeMillis())
            put("holidays", JSONArray().apply {
                holidays.forEach { h ->
                    put(JSONObject().apply {
                        put("id", h.id)
                        put("dateIso", h.dateIso())
                        put("title", h.localizedTitle(languageCode))
                        put("isGazetted", h.gazetted)
                    })
                }
            })
            put("temples", JSONArray().apply {
                temples.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("name", t.name)
                        put("city", t.city)
                        put("aarti", t.dailyAartiTimings)
                    })
                }
            })
            put("storiesCount", stories.size)
        }

        val packId = "${state.code}_${languageCode}_$year"
        val file = File(packsDir(context), packFileName(state.code, languageCode, year))
        file.writeText(root.toString())

        return OfflinePackMetadata(
            packId = packId,
            stateCode = state.code,
            stateDisplayName = state.displayName,
            languageCode = languageCode,
            year = year,
            holidaysCount = holidays.size,
            templesCount = temples.size,
            storiesCount = stories.size,
            fileSizeBytes = file.length(),
            updatedAtEpochMs = root.optLong("updatedAtEpochMs", System.currentTimeMillis())
        )
    }

    fun listInstalledPacks(context: Context): List<OfflinePackMetadata> {
        val dir = packsDir(context)
        val files = dir.listFiles { f -> f.extension == "json" } ?: return emptyList()
        return files.mapNotNull { file ->
            runCatching {
                val json = JSONObject(file.readText())
                val stateCode = json.optString("stateCode", "all_india")
                val langCode = json.optString("languageCode", "en")
                val year = json.optInt("year", Calendar.getInstance().get(Calendar.YEAR))
                OfflinePackMetadata(
                    packId = "${stateCode}_${langCode}_$year",
                    stateCode = stateCode,
                    stateDisplayName = json.optString("stateName", stateCode),
                    languageCode = langCode,
                    year = year,
                    holidaysCount = json.optJSONArray("holidays")?.length() ?: 0,
                    templesCount = json.optJSONArray("temples")?.length() ?: 0,
                    storiesCount = json.optInt("storiesCount", 0),
                    fileSizeBytes = file.length(),
                    updatedAtEpochMs = json.optLong("updatedAtEpochMs", file.lastModified())
                )
            }.getOrNull()
        }.sortedByDescending { it.updatedAtEpochMs }
    }

    fun deletePack(context: Context, stateCode: String, languageCode: String, year: Int): Boolean {
        val file = File(packsDir(context), packFileName(stateCode, languageCode, year))
        return if (file.exists()) file.delete() else false
    }
}

object RangoliBitmapExporter {

    fun renderAndShare(
        context: Context,
        style: RangoliPatternStyle,
        palette: RangoliPalettePreset,
        petals: Int,
        stencilMode: Boolean
    ): Result<Intent> = runCatching {
        val sizePx = 1024
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val maxR = sizePx * 0.44f

        val bg = if (stencilMode || palette == RangoliPalettePreset.STENCIL_OUTLINE) {
            Color.WHITE
        } else {
            Color.parseColor("#FFF9F2")
        }
        canvas.drawColor(bg)

        val colors = palette.hexColors.map { Color.parseColor(it) }
        val strokeOnly = stencilMode || palette == RangoliPalettePreset.STENCIL_OUTLINE
        val safePetals = petals.coerceIn(6, 16)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        // Outer concentric rings
        listOf(1.0f, 0.88f, 0.56f, 0.28f).forEachIndexed { idx, frac ->
            paint.style = if (strokeOnly || idx == 0) Paint.Style.STROKE else Paint.Style.FILL
            paint.strokeWidth = if (idx == 0) 6f else 4f
            paint.color = if (strokeOnly) Color.DKGRAY else colors[idx % colors.size]
            canvas.drawCircle(cx, cy, maxR * frac, paint)
        }

        // Procedural petals
        for (i in 0 until safePetals) {
            val angleRad = (2.0 * PI * i) / safePetals
            val nextAngle = (2.0 * PI * (i + 0.5)) / safePetals
            val innerR = when (style) {
                RangoliPatternStyle.STAR_KOLAM -> maxR * 0.34f
                RangoliPatternStyle.DIYA_CHAKRA -> maxR * 0.40f
                else -> maxR * 0.28f
            }
            val outerR = maxR * 0.86f
            val tipX = cx + (outerR * cos(angleRad)).toFloat()
            val tipY = cy + (outerR * sin(angleRad)).toFloat()
            val side1X = cx + (innerR * 1.45f * cos(angleRad - PI / safePetals * 0.55)).toFloat()
            val side1Y = cy + (innerR * 1.45f * sin(angleRad - PI / safePetals * 0.55)).toFloat()
            val side2X = cx + (innerR * 1.45f * cos(angleRad + PI / safePetals * 0.55)).toFloat()
            val side2Y = cy + (innerR * 1.45f * sin(angleRad + PI / safePetals * 0.55)).toFloat()
            val baseX = cx + (innerR * cos(angleRad)).toFloat()
            val baseY = cy + (innerR * sin(angleRad)).toFloat()

            val path = Path().apply {
                moveTo(baseX, baseY)
                quadTo(side1X, side1Y, tipX, tipY)
                quadTo(side2X, side2Y, baseX, baseY)
                close()
            }
            paint.style = if (strokeOnly) Paint.Style.STROKE else Paint.Style.FILL_AND_STROKE
            paint.strokeWidth = if (strokeOnly) 5f else 3f
            paint.color = if (strokeOnly) Color.BLACK else colors[i % colors.size]
            canvas.drawPath(path, paint)

            // Outer dot bead
            val dotX = cx + (maxR * 0.94f * cos(nextAngle)).toFloat()
            val dotY = cy + (maxR * 0.94f * sin(nextAngle)).toFloat()
            paint.style = if (strokeOnly) Paint.Style.STROKE else Paint.Style.FILL
            paint.color = if (strokeOnly) Color.BLACK else colors[(i + 1) % colors.size]
            canvas.drawCircle(dotX, dotY, 10f, paint)
        }

        // Center star
        paint.style = if (strokeOnly) Paint.Style.STROKE else Paint.Style.FILL
        paint.color = if (strokeOnly) Color.BLACK else colors.first()
        canvas.drawCircle(cx, cy, maxR * 0.14f, paint)

        val outDir = File(context.cacheDir, "shared_rangoli").apply { if (!exists()) mkdirs() }
        val outFile = File(outDir, "bharat_rangoli_${style.name.lowercase(Locale.ROOT)}.png")
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Festive ${style.label} Rangoli created in Bharat Calendar")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
