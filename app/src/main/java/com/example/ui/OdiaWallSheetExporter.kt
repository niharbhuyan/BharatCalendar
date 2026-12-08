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
import com.example.data.odia.OdiaPanjikaEdition
import com.example.localization.IndianLanguageRegistry
import java.io.File
import java.io.FileOutputStream

enum class OdiaWallExportScope(
    val title: String,
    val subtitle: String,
    val extension: String,
    val mimeType: String
) {
    SINGLE_MONTH_PNG(
        title = "Month Poster (HD PNG)",
        subtitle = "Crisp 2480×1754 print-ready Odia wall-sheet image",
        extension = "png",
        mimeType = "image/png"
    ),
    SINGLE_MONTH_PDF(
        title = "Month Sheet (Print PDF)",
        subtitle = "Single-page A4 landscape Odia Panjika PDF",
        extension = "pdf",
        mimeType = "application/pdf"
    ),
    FULL_YEAR_12_MONTH_PDF(
        title = "Full 12-Month Booklet (PDF)",
        subtitle = "Complete Jan–Dec printable Odia wall calendar booklet",
        extension = "pdf",
        mimeType = "application/pdf"
    )
}

/**
 * Renders and exports the authentic Traditional Odia Panjika Wall-Sheet (Radharaman Biraja /
 * Kohinoor / Shree Jagannath style) as a high-resolution PNG poster, single-month PDF, or
 * 12-month printable booklet PDF with optional custom temple or family header branding.
 */
object OdiaWallSheetExporter {

    const val SHEET_WIDTH = 2480
    const val SHEET_HEIGHT = 1754

    fun drawWallSheetPage(
        canvas: Canvas,
        data: OdiaWallSheetMonthData,
        customHeaderTitle: String = "",
        logoBitmap: Bitmap? = null
    ) {
        val w = SHEET_WIDTH.toFloat()
        val h = SHEET_HEIGHT.toFloat()
        val odiaLang = IndianLanguageRegistry.byCode("or")

        // Warm traditional ivory newsprint background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 250, 240)
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Outer decorative crimson & gold double border
        val borderCrimson = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            color = Color.rgb(168, 26, 26)
        }
        val borderGold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.rgb(212, 160, 44)
        }
        canvas.drawRect(22f, 22f, w - 22f, h - 22f, borderCrimson)
        canvas.drawRect(34f, 34f, w - 34f, h - 34f, borderGold)

        // 1. Deep Indigo & Gold Ornate Masthead
        val mastheadTop = 44f
        val mastheadBottom = 212f
        val mastheadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                44f, mastheadTop, w - 44f, mastheadBottom,
                intArrayOf(
                    Color.rgb(20, 32, 86),
                    Color.rgb(34, 52, 126),
                    Color.rgb(20, 32, 86)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(44f, mastheadTop, w - 44f, mastheadBottom, mastheadPaint)

        val invocationPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 224, 130)
            textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val customTrim = customHeaderTitle.trim()
        val topInvocation = if (customTrim.isNotEmpty()) {
            "$customTrim  ·  ${data.mastheadInvocation}"
        } else {
            data.mastheadInvocation
        }
        canvas.drawText(topInvocation, w / 2f, mastheadTop + 42f, invocationPaint)

        val mastheadTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 246, 214)
            textSize = 58f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(data.mastheadOdiaTitle, w / 2f, mastheadTop + 112f, mastheadTitlePaint)

        val publisherPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(214, 226, 255)
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(
            "${data.edition.englishName} · ${data.edition.publisherOrMatha} · ${data.edition.astronomicalSystem}",
            w / 2f,
            mastheadTop + 150f,
            publisherPaint
        )

        if (logoBitmap != null) {
            val crestSize = 136f
            val crestTop = mastheadTop + (mastheadBottom - mastheadTop - crestSize) / 2f
            val crestPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(logoBitmap, null, RectF(74f, crestTop, 74f + crestSize, crestTop + crestSize), crestPaint)
            canvas.drawBitmap(logoBitmap, null, RectF(w - 74f - crestSize, crestTop, w - 74f, crestTop + crestSize), crestPaint)

            val wmSize = 620f
            val wmLeft = (w * 0.72f - wmSize) / 2f
            val wmTop = 360f + (h - 420f - wmSize) / 2f
            val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 16 }
            canvas.drawBitmap(logoBitmap, null, RectF(wmLeft, wmTop, wmLeft + wmSize, wmTop + wmSize), wmPaint)
        }

        // 2. Crimson & Gold Sub-Header Bar
        val subTop = mastheadBottom + 6f
        val subBottom = subTop + 92f
        val crimsonBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                44f, subTop, w - 44f, subBottom,
                intArrayOf(
                    Color.rgb(156, 20, 26),
                    Color.rgb(198, 34, 34),
                    Color.rgb(156, 20, 26)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(44f, subTop, w - 44f, subBottom, crimsonBarPaint)

        val yearBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 218, 92)
            textSize = 54f
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("${data.odiaYearNumeral} (${data.year})", 74f, subTop + 64f, yearBadgePaint)

        val monthMainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(
            "${data.odiaMonthName}  ·  ${data.englishMonthUpper}",
            w / 2f,
            subTop + 48f,
            monthMainPaint
        )

        val masaMetaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 232, 164)
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(
            "ଓଡ଼ିଆ ମାସ: ${data.masaSpanLabel}  |  ଶକାବ୍ଦ ${odiaLang.formatNumber(data.metadata.sakabda, true)}  ·  ସାଲ ${
                odiaLang.formatNumber(data.metadata.odiaSal, true)
            }  ·  ଅଙ୍କ ${odiaLang.formatNumber(data.metadata.gajapatiAnka, true)}",
            w / 2f,
            subTop + 82f,
            masaMetaPaint
        )

        // 3. Main Content Area: Left 7-Row Horizontal Weekday Grid (72%) + Right Parbaparbani & Sunrise Panel (28%)
        val contentTop = subBottom + 16f
        val footerHeight = 96f
        val contentBottom = h - 44f - footerHeight - 12f

        val gridLeft = 52f
        val gridRight = 1810f
        val sideLeft = gridRight + 18f
        val sideRight = w - 52f

        drawHorizontalWeekdayMatrix(
            canvas = canvas,
            data = data,
            left = gridLeft,
            top = contentTop,
            right = gridRight,
            bottom = contentBottom
        )

        drawRightAlmanacSidePanel(
            canvas = canvas,
            data = data,
            left = sideLeft,
            top = contentTop,
            right = sideRight,
            bottom = contentBottom
        )

        // 4. Bottom Auspicious Footer Bar (Vivah & Griha Pravesh Shubha Dina)
        val footerTop = contentBottom + 12f
        val footerBottom = h - 44f
        val footerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(248, 235, 206)
        }
        canvas.drawRect(44f, footerTop, w - 44f, footerBottom, footerBg)
        canvas.drawRect(44f, footerTop, w - 44f, footerBottom, borderGold)

        val footerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(142, 22, 22)
            textSize = 28f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val footerBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(34, 40, 74)
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val vivahaText = if (data.shubhaVivahaDaysOdia.isEmpty()) {
            "ଏହି ମାସରେ ବିଶେଷ ଶୁଭ ବିବାହ ଦିନ ନାହିଁ"
        } else {
            data.shubhaVivahaDaysOdia.joinToString(", ")
        }
        val grihaText = if (data.shubhaGrihaDaysOdia.isEmpty()) {
            "ପଞ୍ଜିକା ପରାମର୍ଶ ଅନୁଯାୟୀ ଶୁଭ ଦିନ ଦେଖନ୍ତୁ"
        } else {
            data.shubhaGrihaDaysOdia.joinToString(", ")
        }

        canvas.drawText("ଶୁଭ ବିବାହ ଦିନ (Vivah): $vivahaText", 72f, footerTop + 40f, footerTitlePaint)
        canvas.drawText("ଗୃହପ୍ରବେଶ ଶୁଭଦିନ (Griha Pravesh): $grihaText", 72f, footerTop + 78f, footerBodyPaint)

        val brandRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(108, 42, 24)
            textSize = 22f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(
            "Bharat Calendar · ${data.edition.odiaName}",
            w - 70f,
            footerTop + 58f,
            brandRightPaint
        )
    }

    private fun drawHorizontalWeekdayMatrix(
        canvas: Canvas,
        data: OdiaWallSheetMonthData,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ) {
        val labelColWidth = 178f
        val weekCols = data.weekColumnCount.coerceIn(5, 6)
        val cellWidth = (right - left - labelColWidth) / weekCols
        val rowHeight = (bottom - top) / 7f

        val gridStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = Color.rgb(176, 146, 108)
        }
        val sundayBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(184, 24, 30) }
        val normalHeaderBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(28, 46, 108) }
        val holidayCellBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(188, 28, 32) }
        val normalCellBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val emptyCellBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(247, 240, 224) }

        val labelOdiaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 232, 134)
            textSize = 44f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val labelEngPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val bigNumNavy = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 38, 102)
            textSize = 72f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val bigNumGold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 228, 102)
            textSize = 72f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val tithiNavy = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(44, 48, 72)
            textSize = 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val tithiLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 244, 214)
            textSize = 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subMetaNavy = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(104, 62, 34)
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val subMetaLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 228, 180)
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val circleBgNormal = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(28, 46, 108) }
        val circleBgHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 224, 112) }
        val circleTextLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val circleTextDark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(140, 18, 22)
            textSize = 22f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        data.weekdayRows.forEachIndexed { rowIndex, row ->
            val rTop = top + rowIndex * rowHeight
            val rBottom = rTop + rowHeight

            // Left weekday header cell
            val headerRect = RectF(left, rTop, left + labelColWidth, rBottom)
            canvas.drawRect(headerRect, if (row.isSunday) sundayBg else normalHeaderBg)
            canvas.drawRect(headerRect, gridStroke)
            val labelCx = left + labelColWidth / 2f
            canvas.drawText(row.odiaLabel, labelCx, rTop + rowHeight * 0.48f, labelOdiaPaint)
            canvas.drawText(row.englishShort, labelCx, rTop + rowHeight * 0.78f, labelEngPaint)

            // Week columns
            for (col in 0 until weekCols) {
                val cLeft = left + labelColWidth + col * cellWidth
                val cRight = cLeft + cellWidth
                val cellRect = RectF(cLeft, rTop, cRight, rBottom)
                val cell = row.weekCells.getOrNull(col)

                if (cell == null) {
                    canvas.drawRect(cellRect, emptyCellBg)
                    canvas.drawRect(cellRect, gridStroke)
                } else {
                    val isCrimson = cell.isSunday || cell.isHolidayHighlight
                    canvas.drawRect(cellRect, if (isCrimson) holidayCellBg else normalCellBg)
                    canvas.drawRect(cellRect, gridStroke)

                    // Big Odia Day Numeral (top-left)
                    canvas.drawText(
                        cell.odiaDayNumeral,
                        cLeft + 14f,
                        rTop + 70f,
                        if (isCrimson) bigNumGold else bigNumNavy
                    )

                    // Top-right lunar marker (Purnima / Amavasya / Ekadashi)
                    cell.lunarBadge?.let { badge ->
                        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            textSize = 26f
                            textAlign = Paint.Align.RIGHT
                            color = if (isCrimson) Color.rgb(255, 240, 160) else Color.rgb(180, 92, 16)
                        }
                        canvas.drawText(badge, cRight - 14f, rTop + 34f, badgePaint)
                    }

                    // Tithi & Nakshatra text
                    val tithiText = ellipsizeText(cell.panchang.tithiName, 17)
                    val nakshatraText = ellipsizeText(cell.panchang.nakshatraName, 17)
                    canvas.drawText(
                        tithiText,
                        cLeft + 14f,
                        rTop + rowHeight * 0.65f,
                        if (isCrimson) tithiLight else tithiNavy
                    )
                    canvas.drawText(
                        nakshatraText,
                        cLeft + 14f,
                        rTop + rowHeight * 0.80f,
                        if (isCrimson) subMetaLight else subMetaNavy
                    )

                    // Festival short badge if present
                    cell.festivals.firstOrNull()?.let { fest ->
                        val festPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = if (isCrimson) Color.rgb(255, 242, 178) else Color.rgb(172, 24, 24)
                            textSize = 17f
                            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        }
                        canvas.drawText(
                            ellipsizeText(fest.odiaName.ifBlank { fest.englishName }, 16),
                            cLeft + 14f,
                            rBottom - 12f,
                            festPaint
                        )
                    }

                    // Bottom-right English Gregorian Day Circle Badge
                    val radius = 22f
                    val cx = cRight - 28f
                    val cy = rBottom - 26f
                    canvas.drawCircle(cx, cy, radius, if (isCrimson) circleBgHighlight else circleBgNormal)
                    canvas.drawText(
                        cell.dayOfMonth.toString(),
                        cx,
                        cy + 8f,
                        if (isCrimson) circleTextDark else circleTextLight
                    )
                }
            }
        }
    }

    private fun drawRightAlmanacSidePanel(
        canvas: Canvas,
        data: OdiaWallSheetMonthData,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ) {
        val midY = top + (bottom - top) * 0.56f
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = Color.rgb(176, 146, 108)
        }
        val panelBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 252, 244) }
        val headerCrimson = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(164, 24, 28) }
        val headerNavy = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(24, 42, 102) }
        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 234, 142)
            textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val entryTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 34, 72)
            textSize = 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val entrySubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(112, 42, 28)
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        // Top Panel: Parbaparbani (ପର୍ବପର୍ବାଣି)
        canvas.drawRect(left, top, right, midY - 8f, panelBg)
        canvas.drawRect(left, top, right, top + 52f, headerCrimson)
        canvas.drawRect(left, top, right, midY - 8f, borderPaint)
        canvas.drawText("ପର୍ବପର୍ବାଣି · PARBAPARBANI", (left + right) / 2f, top + 36f, headerTextPaint)

        var yCursor = top + 84f
        val maxParbaY = midY - 22f
        if (data.parbaparbaniEntries.isEmpty()) {
            canvas.drawText("ଏହି ମାସର ମୁଖ୍ୟ ତିଥି ଓ ବ୍ରତ ପାଳନ କରନ୍ତୁ", left + 16f, yCursor, entrySubPaint)
        } else {
            data.parbaparbaniEntries.take(12).forEach { entry ->
                if (yCursor + 34f > maxParbaY) return@forEach
                canvas.drawText(
                    "${entry.odiaDayNumeral} (${entry.dayOfMonth}) · ${ellipsizeText(entry.titleOdia, 26)}",
                    left + 16f,
                    yCursor,
                    entryTitlePaint
                )
                canvas.drawText(
                    ellipsizeText(entry.subtitleEnglish, 34),
                    left + 16f,
                    yCursor + 22f,
                    entrySubPaint
                )
                yCursor += 52f
            }
        }

        // Bottom Panel: Sunrise / Sunset / Rahu Kaal Sampling (ସୂର୍ଯ୍ୟୋଦୟ ଓ ଅସ୍ତ)
        val sunTop = midY + 8f
        canvas.drawRect(left, sunTop, right, bottom, panelBg)
        canvas.drawRect(left, sunTop, right, sunTop + 52f, headerNavy)
        canvas.drawRect(left, sunTop, right, bottom, borderPaint)
        canvas.drawText("ସୂର୍ଯ୍ୟୋଦୟ / ଅସ୍ତ · SUN TIMINGS", (left + right) / 2f, sunTop + 36f, headerTextPaint)

        var sCursor = sunTop + 86f
        val sampleCells = data.allCells.filter { it.dayOfMonth in listOf(1, 5, 10, 15, 20, 25, data.allCells.size) }.distinctBy { it.dayOfMonth }
        sampleCells.forEach { cell ->
            if (sCursor + 32f > bottom - 12f) return@forEach
            canvas.drawText(
                "${cell.odiaDayNumeral} (${cell.dayOfMonth}): ☀ ${cell.panchang.sunriseTime}  🌇 ${cell.panchang.sunsetTime}",
                left + 16f,
                sCursor,
                entryTitlePaint
            )
            canvas.drawText(
                "Rahu: ${cell.panchang.rahuKaal}",
                left + 16f,
                sCursor + 22f,
                entrySubPaint
            )
            sCursor += 58f
        }
    }

    private fun ellipsizeText(text: String, maxChars: Int): String =
        if (text.length <= maxChars) text else text.take(maxChars - 1) + "…"

    fun exportAndShare(
        context: Context,
        edition: OdiaPanjikaEdition,
        year: Int,
        monthOneBased: Int,
        scope: OdiaWallExportScope,
        customHeaderTitle: String = ""
    ): Result<String> {
        return try {
            val outDir = File(context.cacheDir, "shared_calendars").apply { mkdirs() }
            val safeEdition = edition.id
            val fileBase = when (scope) {
                OdiaWallExportScope.FULL_YEAR_12_MONTH_PDF -> "odia_panjika_${safeEdition}_${year}_12months"
                else -> "odia_panjika_${safeEdition}_${year}_${"%02d".format(monthOneBased)}"
            }
            val outFile = File(outDir, "$fileBase.${scope.extension}")

            val logoBitmap = runCatching {
                BitmapFactory.decodeResource(context.resources, R.drawable.bharat_calendar_emblem_round)
            }.getOrNull()

            try {
                when (scope) {
                    OdiaWallExportScope.SINGLE_MONTH_PNG -> {
                        val monthData = OdiaWallSheetEngine.buildMonthlyWallSheet(year, monthOneBased, edition)
                        val bitmap = Bitmap.createBitmap(SHEET_WIDTH, SHEET_HEIGHT, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bitmap)
                        drawWallSheetPage(canvas, monthData, customHeaderTitle, logoBitmap)
                        FileOutputStream(outFile).use { stream ->
                            bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
                        }
                        bitmap.recycle()
                    }
                    OdiaWallExportScope.SINGLE_MONTH_PDF -> {
                        val monthData = OdiaWallSheetEngine.buildMonthlyWallSheet(year, monthOneBased, edition)
                        val pdf = PdfDocument()
                        val pageInfo = PdfDocument.PageInfo.Builder(SHEET_WIDTH, SHEET_HEIGHT, 1).create()
                        val page = pdf.startPage(pageInfo)
                        drawWallSheetPage(page.canvas, monthData, customHeaderTitle, logoBitmap)
                        pdf.finishPage(page)
                        FileOutputStream(outFile).use { stream -> pdf.writeTo(stream) }
                        pdf.close()
                    }
                    OdiaWallExportScope.FULL_YEAR_12_MONTH_PDF -> {
                        val pdf = PdfDocument()
                        for (m in 1..12) {
                            val monthData = OdiaWallSheetEngine.buildMonthlyWallSheet(year, m, edition)
                            val pageInfo = PdfDocument.PageInfo.Builder(SHEET_WIDTH, SHEET_HEIGHT, m).create()
                            val page = pdf.startPage(pageInfo)
                            drawWallSheetPage(page.canvas, monthData, customHeaderTitle, logoBitmap)
                            pdf.finishPage(page)
                        }
                        FileOutputStream(outFile).use { stream -> pdf.writeTo(stream) }
                        pdf.close()
                    }
                }
            } finally {
                logoBitmap?.recycle()
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = scope.mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "${edition.odiaName} · ${edition.englishName} ($year)"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, scope.title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)

            Result.success("Exported ${scope.title} for ${edition.englishName}")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
