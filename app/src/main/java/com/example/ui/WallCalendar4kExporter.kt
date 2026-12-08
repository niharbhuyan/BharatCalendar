package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.firebase.CalendarEvent
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.localization.IndianLanguage
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

enum class WallCalendarExportFormat(val label: String, val extension: String, val mimeType: String) {
    PNG_4K("4K Ultra-HD Wall Image (PNG)", "png", "image/png"),
    PDF_PRINT("Printable Panjika Sheet (PDF)", "pdf", "application/pdf")
}

/**
 * Generates print-ready 4K Monthly Wall Calendar & Panjika sheets (3840x2160 Landscape 4K UHD)
 * containing localized month headers, active regional Panjika tradition, daily Tithi & Nakshatra,
 * regional festivals, and personal events, exported as 4K PNG or printable PDF.
 */
object WallCalendar4kExporter {

    const val WALL_WIDTH_4K = 3840
    const val WALL_HEIGHT_4K = 2160

    fun render4kWallCalendarBitmap(
        year: Int,
        monthOneBased: Int,
        language: IndianLanguage,
        useNativeNumerals: Boolean,
        state: IndianState,
        almanacName: String,
        holidays: List<HolidayRecord>,
        personalEvents: List<CalendarEvent>,
        logoBitmap: Bitmap? = null
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(WALL_WIDTH_4K, WALL_HEIGHT_4K, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Warm royal ivory & saffron-gold header background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, WALL_HEIGHT_4K.toFloat(),
                intArrayOf(
                    Color.rgb(255, 250, 240),
                    Color.rgb(252, 244, 228),
                    Color.rgb(248, 237, 216)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, WALL_WIDTH_4K.toFloat(), WALL_HEIGHT_4K.toFloat(), bgPaint)

        // Top ornamental banner
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, WALL_WIDTH_4K.toFloat(), 260f,
                intArrayOf(
                    Color.rgb(154, 42, 42),
                    Color.rgb(188, 68, 24),
                    Color.rgb(154, 42, 42)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, WALL_WIDTH_4K.toFloat(), 250f, headerPaint)

        val goldStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.rgb(238, 190, 92)
        }
        canvas.drawLine(0f, 250f, WALL_WIDTH_4K.toFloat(), 250f, goldStrokePaint)

        val monthName = language.months.getOrElse(monthOneBased - 1) { "" }
        val yearLabel = language.formatNumber(year, useNativeNumerals)
        val samplePanchang = PanchangEngine.computeForDate(year, monthOneBased, 15, language, state)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 246, 224)
            textSize = 92f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("$monthName $yearLabel · ${language.nativeName}", 96f, 122f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(250, 218, 148)
            textSize = 44f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(
            "$almanacName · ${samplePanchang.hinduMasaName} · Vikram Samvat ${samplePanchang.vikramSamvat} · ${state.displayName} · 4K UHD",
            96f,
            198f,
            subtitlePaint
        )

        // Official Bharat Calendar crest in top-right header & subtle background watermark
        if (logoBitmap != null) {
            val crestSize = 192f
            val crestRect = RectF(
                WALL_WIDTH_4K - 96f - crestSize,
                28f,
                WALL_WIDTH_4K - 96f,
                28f + crestSize
            )
            canvas.drawBitmap(logoBitmap, null, crestRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))

            val wmSize = 860f
            val wmLeft = (WALL_WIDTH_4K - wmSize) / 2f
            val wmTop = 340f + (WALL_HEIGHT_4K - 540f - wmSize) / 2f
            val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 18 }
            canvas.drawBitmap(logoBitmap, null, RectF(wmLeft, wmTop, wmLeft + wmSize, wmTop + wmSize), wmPaint)
        }

        // Weekday header bar
        val gridLeft = 80f
        val gridRight = WALL_WIDTH_4K - 80f
        val gridTop = 290f
        val gridBottom = WALL_HEIGHT_4K - 180f
        val colWidth = (gridRight - gridLeft) / 7f

        val weekdayHeaderHeight = 84f
        val weekdayBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(238, 222, 192)
        }
        canvas.drawRoundRect(
            RectF(gridLeft, gridTop, gridRight, gridTop + weekdayHeaderHeight),
            20f,
            20f,
            weekdayBgPaint
        )

        val weekdayTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(112, 34, 24)
            textSize = 38f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        for (col in 0 until 7) {
            val dayLabel = language.weekdaysShort.getOrElse(col) { "" }
            val cx = gridLeft + col * colWidth + colWidth / 2f
            canvas.drawText(dayLabel, cx, gridTop + 56f, weekdayTextPaint)
        }

        // Compute calendar cells
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayOffset = cal.get(Calendar.DAY_OF_WEEK) - 1
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val totalRows = if (firstDayOffset + daysInMonth > 35) 6 else 5
        val cellsTop = gridTop + weekdayHeaderHeight + 16f
        val rowHeight = (gridBottom - cellsTop) / totalRows

        val cellBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val holidayCellBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 247, 230)
            style = Paint.Style.FILL
        }
        val cellStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(218, 198, 166)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val dayNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(42, 28, 22)
            textSize = 54f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sundayDayNumPaint = Paint(dayNumPaint).apply {
            color = Color.rgb(176, 36, 28)
        }
        val panchangCellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(92, 74, 56)
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val holidayLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(168, 52, 20)
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val eventLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(22, 108, 92)
            textSize = 25f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        for (day in 1..daysInMonth) {
            val cellIndex = firstDayOffset + (day - 1)
            val row = cellIndex / 7
            val col = cellIndex % 7

            val left = gridLeft + col * colWidth + 6f
            val top = cellsTop + row * rowHeight + 6f
            val right = left + colWidth - 12f
            val bottom = top + rowHeight - 12f
            val rect = RectF(left, top, right, bottom)

            val dayHolidays = holidays.filter { it.year == year && it.month == monthOneBased && it.day == day }
            val dateIso = "%04d-%02d-%02d".format(year, monthOneBased, day)
            val dayEvents = personalEvents.filter { it.dateIso == dateIso }
            val dayPanchang = PanchangEngine.computeForDate(year, monthOneBased, day, language, state)

            canvas.drawRoundRect(
                rect,
                18f,
                18f,
                if (dayHolidays.isNotEmpty()) holidayCellBgPaint else cellBgPaint
            )
            canvas.drawRoundRect(rect, 18f, 18f, cellStrokePaint)

            val dayStr = language.formatNumber(day, useNativeNumerals)
            canvas.drawText(
                dayStr,
                left + 22f,
                top + 62f,
                if (col == 0 || dayHolidays.isNotEmpty()) sundayDayNumPaint else dayNumPaint
            )

            // Tithi & Nakshatra summary in cell
            val tithiLine = "${dayPanchang.tithiName} · ${dayPanchang.nakshatraName}".take(28)
            canvas.drawText(tithiLine, left + 22f, top + 102f, panchangCellPaint)

            var extraY = top + 140f
            dayHolidays.take(2).forEach { h ->
                val hTitle = "• ${h.localizedTitle(language.code)}".take(26)
                if (extraY < bottom - 14f) {
                    canvas.drawText(hTitle, left + 22f, extraY, holidayLabelPaint)
                    extraY += 34f
                }
            }
            dayEvents.take(1).forEach { e ->
                val eTitle = "★ ${e.title}".take(26)
                if (extraY < bottom - 14f) {
                    canvas.drawText(eTitle, left + 22f, extraY, eventLabelPaint)
                }
            }
        }

        // Bottom footer summary bar
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(104, 44, 28)
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val monthHolidaySummary = holidays
            .filter { it.year == year && it.month == monthOneBased }
            .take(6)
            .joinToString("   |   ") { "${it.day}: ${it.localizedTitle(language.code)}" }
            .ifBlank { "Bharat Calendar 4K Ultra-HD Panjika Sheet" }

        canvas.drawText(
            monthHolidaySummary,
            96f,
            WALL_HEIGHT_4K - 64f,
            footerPaint
        )

        val brandFooterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(190, 104, 44, 28)
            textSize = 30f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(
            "Bharat Calendar · Daily Vedic Panchang",
            WALL_WIDTH_4K - 96f,
            WALL_HEIGHT_4K - 64f,
            brandFooterPaint
        )

        return bitmap
    }

    fun exportAndShareWallCalendar(
        context: Context,
        format: WallCalendarExportFormat,
        year: Int,
        monthOneBased: Int,
        language: IndianLanguage,
        useNativeNumerals: Boolean,
        state: IndianState,
        almanacName: String,
        holidays: List<HolidayRecord>,
        personalEvents: List<CalendarEvent>
    ): Result<String> {
        return try {
            val logoBitmap = runCatching {
                BitmapFactory.decodeResource(context.resources, R.drawable.bharat_calendar_emblem_round)
            }.getOrNull()
            val bitmap = render4kWallCalendarBitmap(
                year = year,
                monthOneBased = monthOneBased,
                language = language,
                useNativeNumerals = useNativeNumerals,
                state = state,
                almanacName = almanacName,
                holidays = holidays,
                personalEvents = personalEvents,
                logoBitmap = logoBitmap
            )
            logoBitmap?.recycle()

            val outDir = File(context.cacheDir, "shared_calendars").apply { mkdirs() }
            val safeFileBase = "bharat_panjika_4k_${year}_${"%02d".format(monthOneBased)}_${language.code}"
            val outFile = File(outDir, "$safeFileBase.${format.extension}")

            when (format) {
                WallCalendarExportFormat.PNG_4K -> {
                    FileOutputStream(outFile).use { stream ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    }
                }
                WallCalendarExportFormat.PDF_PRINT -> {
                    val pdf = PdfDocument()
                    val pageInfo = PdfDocument.PageInfo.Builder(WALL_WIDTH_4K, WALL_HEIGHT_4K, 1).create()
                    val page = pdf.startPage(pageInfo)
                    page.canvas.drawBitmap(bitmap, 0f, 0f, null)
                    pdf.finishPage(page)
                    FileOutputStream(outFile).use { stream ->
                        pdf.writeTo(stream)
                    }
                    pdf.close()
                }
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = format.mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "Bharat Calendar 4K Panjika ($year-${"%02d".format(monthOneBased)})"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, format.label).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success("Exported ${format.label} (${WALL_WIDTH_4K}×${WALL_HEIGHT_4K})")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
