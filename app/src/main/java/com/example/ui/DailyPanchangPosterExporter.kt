package com.example.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.ChoghadiyaSlot
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguage
import com.example.localization.LocalizationFramework
import java.io.File
import java.io.FileOutputStream

/**
 * Generates high-DPI localized Daily Panchang Heritage Posters (Standard 1200x1500 or Ultra HD 4K
 * 2160x2700) and shares them cleanly via Android FileProvider to WhatsApp or the system share sheet
 * with zero storage permissions required.
 */
object DailyPanchangPosterExporter {

    fun buildShareCaption(
        panchang: PanchangInfo,
        language: IndianLanguage,
        almanacName: String,
        todayFestivals: List<HolidayRecord>
    ): String {
        val strings = LocalizationFramework.stringsFor(language.code)
        return buildString {
            appendLine("🕉️ ${strings.appTitle} · ${strings.panchangTitle} (${panchang.dateIso})")
            appendLine("📍 ${panchang.locationLabel} · 📖 $almanacName")
            appendLine("🌙 ${strings.tithiLabel}: ${panchang.tithiName} (${panchang.pakshaName}) · ${panchang.hinduMasaName}")
            appendLine("⭐ ${strings.nakshatraLabel}: ${panchang.nakshatraName} · ${strings.yogaLabel}: ${panchang.yogaName} · ${strings.karanaLabel}: ${panchang.karanaName}")
            appendLine("🌅 ${strings.sunriseLabel}: ${panchang.sunriseTime} · 🌇 ${strings.sunsetLabel}: ${panchang.sunsetTime}")
            appendLine("✨ ${strings.muhuratLabel}: ${panchang.abhijitMuhurat} | ⚠️ ${strings.rahuKaalLabel}: ${panchang.rahuKaal}")
            if (todayFestivals.isNotEmpty()) {
                val fest = todayFestivals.take(3).joinToString(" • ") { it.localizedTitle(language.code) }
                appendLine("🪔 Festivals: $fest")
            }
            append("📅 Vikram Samvat ${panchang.vikramSamvat} · Shaka ${panchang.sakaSamvat}")
        }.trim()
    }

    fun renderPosterBitmap(
        year: Int,
        monthOneBased: Int,
        day: Int,
        panchang: PanchangInfo,
        language: IndianLanguage,
        useNativeNumerals: Boolean,
        almanacName: String,
        todayFestivals: List<HolidayRecord>,
        activeChoghadiya: ChoghadiyaSlot?,
        ultraHd4k: Boolean
    ): Bitmap {
        val width = if (ultraHd4k) 2160 else 1200
        val height = if (ultraHd4k) 2700 else 1500
        val scale = width / 1200f
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val strings = LocalizationFramework.stringsFor(language.code)

        // Warm saffron-ivory heritage gradient canvas
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFFFFF8EC.toInt(), 0xFFFFE8C2.toInt(), 0xFFFCE2B0.toInt()),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Ornate outer gold & saffron border
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xFFC25E00.toInt()
            strokeWidth = 10f * scale
        }
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xFFD49B35.toInt()
            strokeWidth = 3f * scale
        }
        canvas.drawRoundRect(
            RectF(24f * scale, 24f * scale, width - 24f * scale, height - 24f * scale),
            34f * scale, 34f * scale, outerBorder
        )
        canvas.drawRoundRect(
            RectF(42f * scale, 42f * scale, width - 42f * scale, height - 42f * scale),
            24f * scale, 24f * scale, innerBorder
        )

        // Header Ribbon
        val headerRect = RectF(64f * scale, 64f * scale, width - 64f * scale, 310f * scale)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                headerRect.left, headerRect.top, headerRect.right, headerRect.bottom,
                intArrayOf(0xFF9C2E00.toInt(), 0xFFD96400.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(headerRect, 26f * scale, 26f * scale, headerPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 46f * scale
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFEBC8.toInt()
            textSize = 27f * scale
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.YEAR, year)
            set(java.util.Calendar.MONTH, monthOneBased - 1)
            set(java.util.Calendar.DAY_OF_MONTH, day)
        }
        val weekdayIdx = (cal.get(java.util.Calendar.DAY_OF_WEEK) - java.util.Calendar.SUNDAY).coerceIn(0, 6)
        val dateHeadline = I18nFormatter.formatFullDate(year, monthOneBased, day, weekdayIdx, language, useNativeNumerals)
        canvas.drawText("🕉️  ${strings.appTitle} · ${strings.panchangTitle}", 98f * scale, 138f * scale, titlePaint)
        canvas.drawText(dateHeadline, 98f * scale, 200f * scale, subHeaderPaint)
        canvas.drawText(
            "📍 ${panchang.locationLabel}  |  📖 $almanacName  |  VS ${panchang.vikramSamvat} · Shaka ${panchang.sakaSamvat}",
            98f * scale,
            258f * scale,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFF4DC.toInt()
                textSize = 22f * scale
            }
        )

        // 4 Core Panchang Limb Tiles (2x2 Grid)
        val gridTop = 342f * scale
        val colGap = 24f * scale
        val tileW = (width - 128f * scale - colGap) / 2f
        val tileH = 224f * scale
        val tiles = listOf(
            Triple(strings.tithiLabel.uppercase(), panchang.tithiName, "${panchang.pakshaName} · ${panchang.hinduMasaName}"),
            Triple(strings.nakshatraLabel.uppercase(), panchang.nakshatraName, "Pada ${panchang.nakshatraPada} · ${panchang.moonRashiName.ifBlank { panchang.varaName }}"),
            Triple(strings.yogaLabel.uppercase(), panchang.yogaName, "Vedic Nitya Yoga"),
            Triple(strings.karanaLabel.uppercase(), panchang.karanaName, "Half-Tithi Karanam")
        )

        tiles.forEachIndexed { idx, (label, value, sub) ->
            val col = idx % 2
            val row = idx / 2
            val left = 64f * scale + col * (tileW + colGap)
            val top = gridTop + row * (tileH + 22f * scale)
            val rect = RectF(left, top, left + tileW, top + tileH)
            canvas.drawRoundRect(
                rect, 22f * scale, 22f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFCF6.toInt() }
            )
            canvas.drawRoundRect(
                rect, 22f * scale, 22f * scale,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = 0xFFE6C288.toInt()
                    strokeWidth = 2.5f * scale
                }
            )
            canvas.drawText(
                label, left + 26f * scale, top + 52f * scale,
                TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFB85400.toInt()
                    textSize = 21f * scale
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
            )
            drawWrappedText(
                canvas = canvas,
                text = value,
                left = left + 26f * scale,
                top = top + 72f * scale,
                maxWidth = (tileW - 52f * scale).toInt(),
                paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF2B1808.toInt()
                    textSize = 33f * scale
                    typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                },
                maxLines = 2
            )
            canvas.drawText(
                sub.take(36), left + 26f * scale, top + tileH - 28f * scale,
                TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF6B4C35.toInt()
                    textSize = 21f * scale
                }
            )
        }

        // Solar & Muhurat Band
        val muhuratTop = gridTop + 2 * tileH + 54f * scale
        val muhuratRect = RectF(64f * scale, muhuratTop, width - 64f * scale, muhuratTop + 258f * scale)
        canvas.drawRoundRect(
            muhuratRect, 24f * scale, 24f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFF3DC.toInt() }
        )
        canvas.drawRoundRect(
            muhuratRect, 24f * scale, 24f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = 0xFFD98B2B.toInt()
                strokeWidth = 2.5f * scale
            }
        )
        val solarRowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF3E2208.toInt()
            textSize = 27f * scale
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(
            "🌅 ${strings.sunriseLabel}: ${panchang.sunriseTime}     🌇 ${strings.sunsetLabel}: ${panchang.sunsetTime}",
            94f * scale, muhuratTop + 58f * scale, solarRowPaint
        )
        canvas.drawText(
            "✨ ${strings.muhuratLabel}: ${panchang.abhijitMuhurat}     🧘 Brahma: ${panchang.brahmaMuhurta.ifBlank { "Dawn -96m" }}",
            94f * scale, muhuratTop + 114f * scale,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF0E6B47.toInt()
                textSize = 25f * scale
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
        )
        canvas.drawText(
            "⚠️ ${strings.rahuKaalLabel}: ${panchang.rahuKaal}     🕰️ Yamaganda: ${panchang.yamagandaKaal}",
            94f * scale, muhuratTop + 170f * scale,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFA4261E.toInt()
                textSize = 24f * scale
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
        )
        val chogText = if (activeChoghadiya != null) {
            "⚡ Active Choghadiya: ${activeChoghadiya.name} (${activeChoghadiya.timeWindowLabel}) · Hora: ${activeChoghadiya.horaPlanet}"
        } else {
            "🪐 Masa: ${panchang.hinduMasaName} · Vara: ${panchang.varaName}"
        }
        canvas.drawText(
            chogText.take(66),
            94f * scale, muhuratTop + 224f * scale,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF5A3918.toInt()
                textSize = 22f * scale
            }
        )

        // Festivals & Regional Highlights Section
        val festTop = muhuratRect.bottom + 28f * scale
        val festRect = RectF(64f * scale, festTop, width - 64f * scale, height - 134f * scale)
        canvas.drawRoundRect(
            festRect, 24f * scale, 24f * scale,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFBF2.toInt() }
        )
        val festBody = if (todayFestivals.isNotEmpty()) {
            todayFestivals.take(4).joinToString("\n") { h ->
                "🪔 ${h.localizedTitle(language.code)} — ${h.description.take(78)}"
            }
        } else {
            "🙏 Auspicious daily Sankalp: ${panchang.hinduMasaName} ${panchang.pakshaName} ${panchang.tithiName} · ${panchang.nakshatraName}.\n" +
                "May this sacred day bring peace, wisdom, and harmony to your family."
        }
        drawWrappedText(
            canvas = canvas,
            text = festBody,
            left = 94f * scale,
            top = festTop + 32f * scale,
            maxWidth = (festRect.width() - 60f * scale).toInt(),
            paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF3E2208.toInt()
                textSize = 25f * scale
            },
            maxLines = 5
        )

        // Brand Footer Crest
        canvas.drawText(
            "Shared via ${strings.appTitle} · Authentic 22-Language Vedic Panchang",
            width / 2f,
            height - 62f * scale,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF9C3E00.toInt()
                textSize = 22f * scale
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
        )
        return bitmap
    }

    fun exportAndSharePoster(
        context: Context,
        year: Int,
        monthOneBased: Int,
        day: Int,
        panchang: PanchangInfo,
        language: IndianLanguage,
        useNativeNumerals: Boolean,
        almanacName: String,
        todayFestivals: List<HolidayRecord>,
        activeChoghadiya: ChoghadiyaSlot?,
        ultraHd4k: Boolean,
        preferWhatsApp: Boolean
    ): Result<String> = runCatching {
        val bitmap = renderPosterBitmap(
            year = year,
            monthOneBased = monthOneBased,
            day = day,
            panchang = panchang,
            language = language,
            useNativeNumerals = useNativeNumerals,
            almanacName = almanacName,
            todayFestivals = todayFestivals,
            activeChoghadiya = activeChoghadiya,
            ultraHd4k = ultraHd4k
        )
        val cacheDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val fileName = "bharat_panchang_${panchang.dateIso}_${language.code.lowercase()}.png"
        val outFile = File(cacheDir, fileName)
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }
        bitmap.recycle()

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        val caption = buildShareCaption(
            panchang = panchang,
            language = language,
            almanacName = almanacName,
            todayFestivals = todayFestivals
        )

        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            putExtra(Intent.EXTRA_SUBJECT, "Daily Panchang · ${panchang.dateIso}")
            clipData = ClipData.newUri(context.contentResolver, "Daily Panchang Poster", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        if (preferWhatsApp) {
            val waIntent = Intent(baseIntent).apply {
                setPackage("com.whatsapp")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (waIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(waIntent)
                return@runCatching "Opened WhatsApp with Daily Panchang poster!"
            }
        }

        val chooser = Intent.createChooser(baseIntent, "Share Daily Panchang Poster").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        "Panchang poster ready to share!"
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        left: Float,
        top: Float,
        maxWidth: Int,
        paint: TextPaint,
        maxLines: Int
    ) {
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, maxWidth.coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(maxLines)
            .build()
        canvas.save()
        canvas.translate(left, top)
        layout.draw(canvas)
        canvas.restore()
    }
}
