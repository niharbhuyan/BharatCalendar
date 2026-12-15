package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.provider.CalendarContract
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.ai.FestivalGreetingCatalog
import com.example.data.ai.GreetingCardFestival
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.odia.OdiaFestivalRecord
import com.example.localization.IndianLanguage
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.min

enum class FestivalShareMode {
    IMAGE_CARD,
    CALENDAR_INVITE
}

enum class FestivalCardColorPalette(
    val label: String,
    val topColorHex: Int,
    val midColorHex: Int,
    val bottomColorHex: Int,
    val accentGoldHex: Int,
    val badgeBgHex: Int
) {
    ROYAL_CRIMSON(
        label = "Royal Crimson",
        topColorHex = 0xFF5C0A1B.toInt(),
        midColorHex = 0xFF8E1B2B.toInt(),
        bottomColorHex = 0xFF330610.toInt(),
        accentGoldHex = 0xFFFFD54F.toInt(),
        badgeBgHex = 0x33FFD54F
    ),
    TANJORE_GOLD(
        label = "Tanjore Gold",
        topColorHex = 0xFF4A2504.toInt(),
        midColorHex = 0xFF7C3F09.toInt(),
        bottomColorHex = 0xFF2B1402.toInt(),
        accentGoldHex = 0xFFFFE082.toInt(),
        badgeBgHex = 0x33FFE082
    ),
    DIYA_INDIGO(
        label = "Diya Indigo",
        topColorHex = 0xFF141B4D.toInt(),
        midColorHex = 0xFF233178.toInt(),
        bottomColorHex = 0xFF0A0E2E.toInt(),
        accentGoldHex = 0xFFFFCA28.toInt(),
        badgeBgHex = 0x33FFCA28
    ),
    HARVEST_EMERALD(
        label = "Harvest Emerald",
        topColorHex = 0xFF0B3B2B.toInt(),
        midColorHex = 0xFF145E44.toInt(),
        bottomColorHex = 0xFF06241A.toInt(),
        accentGoldHex = 0xFFFFE57F.toInt(),
        badgeBgHex = 0x33FFE57F
    )
}

data class FestivalSharePayload(
    val id: String,
    val localizedTitle: String,
    val englishTitle: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val dateIso: String,
    val formattedDateLine: String,
    val significanceLabel: String,
    val traditionLabel: String,
    val description: String,
    val stateName: String,
    val almanacName: String,
    val tithiAndPaksha: String,
    val nakshatraAndYoga: String,
    val auspiciousMuhurat: String,
    val defaultGreetingWish: String,
    val languageCode: String,
    val isRtl: Boolean
) {
    companion object {
        fun fromHolidayRecord(
            holiday: HolidayRecord,
            language: IndianLanguage,
            useNativeNumerals: Boolean,
            state: IndianState,
            almanacName: String
        ): FestivalSharePayload {
            val localizedTitle = holiday.localizedTitle(language.code)
            val dateIso = "%04d-%02d-%02d".format(holiday.year, holiday.month, holiday.day)
            val monthName = language.months.getOrElse(holiday.month - 1) { "" }
            val formattedDate = "${language.formatNumber(holiday.day, useNativeNumerals)} $monthName ${
                language.formatNumber(holiday.year, useNativeNumerals)
            }"
            val panchang = PanchangEngine.computeForDate(
                year = holiday.year,
                monthOneBased = holiday.month,
                day = holiday.day,
                language = language,
                state = state
            )
            val defaultWish = FestivalGreetingCatalog.defaultWishFor(
                festivalTitle = localizedTitle,
                language = language,
                recipientName = ""
            )
            return FestivalSharePayload(
                id = holiday.id,
                localizedTitle = localizedTitle,
                englishTitle = holiday.defaultName,
                year = holiday.year,
                month = holiday.month,
                day = holiday.day,
                dateIso = dateIso,
                formattedDateLine = formattedDate,
                significanceLabel = holiday.significance.displayName,
                traditionLabel = holiday.tradition,
                description = holiday.description,
                stateName = if (holiday.isPanIndia()) "All India (${state.displayName})" else state.displayName,
                almanacName = almanacName,
                tithiAndPaksha = "${panchang.tithiName} · ${panchang.pakshaName} (${panchang.hinduMasaName})",
                nakshatraAndYoga = "Nakshatra: ${panchang.nakshatraName} · Yoga: ${panchang.yogaName}",
                auspiciousMuhurat = "Abhijit Muhurat: ${panchang.abhijitMuhurat} · Sunrise: ${panchang.sunriseTime}",
                defaultGreetingWish = defaultWish,
                languageCode = language.code,
                isRtl = language.isRtl
            )
        }

        fun fromOdiaFestival(
            festival: OdiaFestivalRecord,
            language: IndianLanguage,
            useNativeNumerals: Boolean,
            almanacName: String
        ): FestivalSharePayload {
            val dateIso = "%04d-%02d-%02d".format(festival.year, festival.month, festival.day)
            val monthName = language.months.getOrElse(festival.month - 1) { "" }
            val formattedDate = "${language.formatNumber(festival.day, useNativeNumerals)} $monthName ${
                language.formatNumber(festival.year, useNativeNumerals)
            }"
            val title = if (language.code == "or") festival.odiaName else "${festival.odiaName} (${festival.englishName})"
            val defaultWish = FestivalGreetingCatalog.defaultWishFor(
                festivalTitle = title,
                language = language,
                recipientName = ""
            )
            return FestivalSharePayload(
                id = festival.id,
                localizedTitle = title,
                englishTitle = festival.englishName,
                year = festival.year,
                month = festival.month,
                day = festival.day,
                dateIso = dateIso,
                formattedDateLine = formattedDate,
                significanceLabel = festival.category.label,
                traditionLabel = "${festival.odiaMasa} · ${festival.timingOrTithiNote}",
                description = festival.ritualNote,
                stateName = "Odisha",
                almanacName = almanacName,
                tithiAndPaksha = "${festival.timingOrTithiNote.ifBlank { festival.category.odiaLabel }} · ${festival.odiaMasa}",
                nakshatraAndYoga = "Odia Panjika Tradition: $almanacName",
                auspiciousMuhurat = "Auspicious Festival Observance ($dateIso)",
                defaultGreetingWish = defaultWish,
                languageCode = language.code,
                isRtl = language.isRtl
            )
        }

        fun fromGreetingCardFestival(
            festival: GreetingCardFestival,
            language: IndianLanguage,
            useNativeNumerals: Boolean,
            state: IndianState,
            almanacName: String,
            customTitle: String = "",
            customWish: String = ""
        ): FestivalSharePayload {
            val parts = festival.dateIso.split("-")
            val y = parts.getOrNull(0)?.toIntOrNull() ?: 2026
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 1
            val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
            val localizedTitle = customTitle.trim().ifEmpty { festival.displayTitle(language.code) }
            val monthName = language.months.getOrElse((m - 1).coerceIn(0, 11)) { "" }
            val formattedDate = "${language.formatNumber(d, useNativeNumerals)} $monthName ${
                language.formatNumber(y, useNativeNumerals)
            }"
            val panchang = PanchangEngine.computeForDate(
                year = y,
                monthOneBased = m,
                day = d,
                language = language,
                state = state
            )
            val wish = customWish.trim().ifEmpty {
                FestivalGreetingCatalog.defaultWishFor(
                    festivalTitle = localizedTitle,
                    language = language,
                    recipientName = ""
                )
            }
            return FestivalSharePayload(
                id = festival.id,
                localizedTitle = localizedTitle,
                englishTitle = festival.defaultName,
                year = y,
                month = m,
                day = d,
                dateIso = festival.dateIso,
                formattedDateLine = formattedDate,
                significanceLabel = "Indian Festival",
                traditionLabel = festival.tradition,
                description = festival.description,
                stateName = state.displayName,
                almanacName = almanacName,
                tithiAndPaksha = "${panchang.tithiName} · ${panchang.pakshaName} (${panchang.hinduMasaName})",
                nakshatraAndYoga = "Nakshatra: ${panchang.nakshatraName} · Yoga: ${panchang.yogaName}",
                auspiciousMuhurat = "Abhijit Muhurat: ${panchang.abhijitMuhurat} · Sunrise: ${panchang.sunriseTime}",
                defaultGreetingWish = wish,
                languageCode = language.code,
                isRtl = language.isRtl
            )
        }
    }
}

/**
 * Generates RFC 5545 (.ics) calendar invites, formatted social invite messages, and high-resolution
 * festival image cards for sharing via social apps (WhatsApp, Instagram, Telegram, Gmail, Calendar, etc.).
 */
object FestivalShareExporter {

    fun escapeIcsText(input: String): String {
        return input
            .replace("\\", "\\\\")
            .replace(";", "\\;")
            .replace(",", "\\,")
            .replace("\r\n", "\\n")
            .replace("\n", "\\n")
    }

    /**
     * Generates a standards-compliant RFC 5545 iCalendar (.ics) file string for the given festival,
     * including all-day date range, Panchang & Muhurat summary, regional greeting, and VALARM reminder.
     */
    fun buildIcsCalendarInvite(
        payload: FestivalSharePayload,
        customGreetingWish: String = payload.defaultGreetingWish,
        senderName: String = "",
        reminderHoursBefore: Int = 24
    ): String {
        val startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.YEAR, payload.year)
            set(Calendar.MONTH, (payload.month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, payload.day.coerceIn(1, 31))
        }
        val endCal = (startCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }

        val dtStart = "%04d%02d%02d".format(
            startCal.get(Calendar.YEAR),
            startCal.get(Calendar.MONTH) + 1,
            startCal.get(Calendar.DAY_OF_MONTH)
        )
        val dtEnd = "%04d%02d%02d".format(
            endCal.get(Calendar.YEAR),
            endCal.get(Calendar.MONTH) + 1,
            endCal.get(Calendar.DAY_OF_MONTH)
        )
        val dtStamp = "%04d%02d%02dT060000Z".format(payload.year, payload.month, payload.day)

        val summaryTitle = if (payload.localizedTitle != payload.englishTitle) {
            "${payload.localizedTitle} (${payload.englishTitle})"
        } else {
            payload.localizedTitle
        }

        val descriptionBody = buildString {
            appendLine("${payload.localizedTitle} · ${payload.formattedDateLine}")
            if (payload.description.isNotBlank()) {
                appendLine(payload.description)
            }
            appendLine("Panchang: ${payload.tithiAndPaksha}")
            appendLine(payload.nakshatraAndYoga)
            appendLine(payload.auspiciousMuhurat)
            appendLine("Almanac / Panjika: ${payload.almanacName} (${payload.stateName})")
            if (customGreetingWish.isNotBlank()) {
                appendLine()
                appendLine("Festival Wish: ${customGreetingWish.trim()}")
            }
            if (senderName.isNotBlank()) {
                appendLine("Shared by: ${senderName.trim()}")
            }
        }.trim()

        val safeTriggerHours = reminderHoursBefore.coerceIn(1, 168)
        val uid = "bharat-calendar-${payload.id}-${payload.dateIso}@bharatcalendar.app"

        return buildString {
            append("BEGIN:VCALENDAR\r\n")
            append("VERSION:2.0\r\n")
            append("PRODID:-//Bharat Calendar//Indian Festival & Panchang Invite//EN\r\n")
            append("CALSCALE:GREGORIAN\r\n")
            append("METHOD:PUBLISH\r\n")
            append("BEGIN:VEVENT\r\n")
            append("UID:$uid\r\n")
            append("DTSTAMP:$dtStamp\r\n")
            append("DTSTART;VALUE=DATE:$dtStart\r\n")
            append("DTEND;VALUE=DATE:$dtEnd\r\n")
            append("SUMMARY:${escapeIcsText(summaryTitle)}\r\n")
            append("DESCRIPTION:${escapeIcsText(descriptionBody)}\r\n")
            append("LOCATION:${escapeIcsText("${payload.stateName}, India")}\r\n")
            append("CATEGORIES:${escapeIcsText(payload.significanceLabel)}\r\n")
            append("STATUS:CONFIRMED\r\n")
            append("BEGIN:VALARM\r\n")
            append("TRIGGER:-PT${safeTriggerHours}H\r\n")
            append("ACTION:DISPLAY\r\n")
            append("DESCRIPTION:${escapeIcsText("Festival Reminder: $summaryTitle")}\r\n")
            append("END:VALARM\r\n")
            append("END:VEVENT\r\n")
            append("END:VCALENDAR\r\n")
        }
    }

    /**
     * Builds a formatted social share message accompanying the calendar invite or festival card.
     */
    fun buildSocialShareCaption(
        payload: FestivalSharePayload,
        customGreetingWish: String,
        senderName: String,
        includePanchang: Boolean
    ): String = buildString {
        val headerTitle = if (payload.localizedTitle != payload.englishTitle) {
            "🪔 ${payload.localizedTitle} (${payload.englishTitle})"
        } else {
            "🪔 ${payload.localizedTitle}"
        }
        appendLine(headerTitle)
        appendLine("📅 ${payload.formattedDateLine} (${payload.dateIso}) · ${payload.stateName}")
        if (includePanchang) {
            appendLine("✨ ${payload.tithiAndPaksha}")
            appendLine("🌟 ${payload.nakshatraAndYoga}")
            appendLine("🕰️ ${payload.auspiciousMuhurat}")
            appendLine("📖 Panjika: ${payload.almanacName}")
        }
        if (customGreetingWish.isNotBlank()) {
            appendLine()
            appendLine(customGreetingWish.trim())
        }
        if (senderName.isNotBlank()) {
            appendLine("— ${senderName.trim()}")
        }
    }.trim()

    /**
     * Renders an ornate, high-resolution image-based festival card with traditional Indian gold borders,
     * festival date badge, regional script festival title, Panchang & Muhurat highlights, and personalized
     * greeting wish.
     */
    fun renderFestivalShareCardBitmap(
        payload: FestivalSharePayload,
        palette: FestivalCardColorPalette,
        customGreetingWish: String,
        senderName: String,
        includePanchangOnCard: Boolean,
        ultraHd4k: Boolean = false,
        logoBitmap: Bitmap? = null,
        context: Context? = null
    ): Bitmap {
        val width = if (ultraHd4k) 2160 else 1200
        val height = if (ultraHd4k) 2700 else 1500
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val minDim = min(width, height).toFloat()

        // 1. Rich silk gradient background
        val bgShader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(palette.topColorHex, palette.midColorHex, palette.bottomColorHex),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = bgShader
        })

        // 2. Subtle festive radial glow & heritage emblem watermark
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(26, 255, 224, 130)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(width * 0.5f, height * 0.22f, minDim * 0.42f, glowPaint)
        canvas.drawCircle(width * 0.5f, height * 0.22f, minDim * 0.28f, glowPaint)
        if (logoBitmap != null) {
            val wmSize = minDim * 0.54f
            val wmLeft = (width - wmSize) / 2f
            val wmTop = (height - wmSize) / 2f
            val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 22 }
            canvas.drawBitmap(logoBitmap, null, RectF(wmLeft, wmTop, wmLeft + wmSize, wmTop + wmSize), wmPaint)
        }

        // 3. Double heritage gold frame
        val outerInset = minDim * 0.038f
        val innerInset = minDim * 0.052f
        val outerRect = RectF(outerInset, outerInset, width - outerInset, height - outerInset)
        val innerRect = RectF(innerInset, innerInset, width - innerInset, height - innerInset)

        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(3f, minDim * 0.0055f)
            color = palette.accentGoldHex
        }
        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, minDim * 0.0025f)
            color = Color.argb(180, 255, 236, 179)
        }
        canvas.drawRoundRect(outerRect, minDim * 0.032f, minDim * 0.032f, outerBorderPaint)
        canvas.drawRoundRect(innerRect, minDim * 0.024f, minDim * 0.024f, innerBorderPaint)

        val sidePad = (width * 0.10f).toInt()
        val contentWidth = max(120, width - sidePad * 2)
        val alignment = if (payload.isRtl) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_CENTER

        // 4. Top Almanac & Date Pill Header
        var curY = innerInset + minDim * 0.055f
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = palette.accentGoldHex
            textSize = minDim * 0.027f
            typeface = GreetingCardBitmapRenderer.resolveScriptTypeface(
                context = context,
                languageCode = payload.languageCode,
                isDisplayTitle = false,
                style = Typeface.BOLD
            )
        }
        val headerLine = "${payload.formattedDateLine}  •  ${payload.almanacName}"
        val headerLayout = buildStaticLayout(headerLine, headerPaint, contentWidth, Layout.Alignment.ALIGN_CENTER, payload.isRtl)
        val pillPadX = minDim * 0.035f
        val pillPadY = minDim * 0.016f
        val pillHeight = headerLayout.height + pillPadY * 2
        val pillRect = RectF(
            width * 0.12f,
            curY,
            width * 0.88f,
            curY + pillHeight
        )
        canvas.drawRoundRect(
            pillRect,
            pillHeight / 2f,
            pillHeight / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.badgeBgHex }
        )
        canvas.drawRoundRect(
            pillRect,
            pillHeight / 2f,
            pillHeight / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.5f, minDim * 0.002f)
                color = palette.accentGoldHex
            }
        )
        canvas.save()
        canvas.translate(sidePad.toFloat(), curY + pillPadY)
        headerLayout.draw(canvas)
        canvas.restore()
        curY += pillHeight + minDim * 0.055f

        // 5. Decorative Diya / Festival Emblem Divider
        val dividerY = curY
        canvas.drawLine(
            width * 0.25f,
            dividerY,
            width * 0.75f,
            dividerY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(180, 255, 224, 130)
                strokeWidth = max(2f, minDim * 0.003f)
            }
        )
        curY += minDim * 0.04f

        // 6. Primary Regional Festival Title
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = palette.accentGoldHex
            textSize = minDim * 0.064f
            typeface = GreetingCardBitmapRenderer.resolveScriptTypeface(
                context = context,
                languageCode = payload.languageCode,
                isDisplayTitle = true,
                style = Typeface.BOLD
            )
            setShadowLayer(minDim * 0.01f, 0f, minDim * 0.004f, Color.argb(190, 12, 4, 4))
        }
        val titleLayout = buildStaticLayout(payload.localizedTitle, titlePaint, contentWidth, alignment, payload.isRtl)
        canvas.save()
        canvas.translate(sidePad.toFloat(), curY)
        titleLayout.draw(canvas)
        canvas.restore()
        curY += titleLayout.height + minDim * 0.018f

        // 7. Subtitle (English title + Tradition + State)
        val subtitleText = buildString {
            if (payload.localizedTitle != payload.englishTitle) {
                append(payload.englishTitle)
                append("  •  ")
            }
            append(payload.significanceLabel)
            append("  •  ")
            append(payload.stateName)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = Color.argb(230, 255, 243, 214)
            textSize = minDim * 0.028f
            typeface = GreetingCardBitmapRenderer.resolveScriptTypeface(
                context = context,
                languageCode = payload.languageCode,
                isDisplayTitle = false,
                style = Typeface.BOLD
            )
        }
        val subtitleLayout = buildStaticLayout(subtitleText, subtitlePaint, contentWidth, alignment, payload.isRtl)
        canvas.save()
        canvas.translate(sidePad.toFloat(), curY)
        subtitleLayout.draw(canvas)
        canvas.restore()
        curY += subtitleLayout.height + minDim * 0.045f

        // 8.Greeting Wish Box
        val wishText = customGreetingWish.trim().ifEmpty { payload.defaultGreetingWish }
        val wishPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = Color.WHITE
            textSize = minDim * 0.039f
            typeface = GreetingCardBitmapRenderer.resolveScriptTypeface(
                context = context,
                languageCode = payload.languageCode,
                isDisplayTitle = false,
                style = Typeface.NORMAL
            )
            setShadowLayer(minDim * 0.006f, 0f, minDim * 0.002f, Color.argb(180, 10, 4, 4))
        }
        val wishLayout = buildStaticLayout(wishText, wishPaint, contentWidth, alignment, payload.isRtl)
        canvas.save()
        canvas.translate(sidePad.toFloat(), curY)
        wishLayout.draw(canvas)
        canvas.restore()
        curY += wishLayout.height + minDim * 0.035f

        if (senderName.isNotBlank()) {
            val sigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                color = palette.accentGoldHex
                textSize = minDim * 0.031f
                typeface = GreetingCardBitmapRenderer.resolveScriptTypeface(
                    context = context,
                    languageCode = payload.languageCode,
                    isDisplayTitle = false,
                    style = Typeface.BOLD_ITALIC
                )
            }
            val sigLayout = buildStaticLayout("— ${senderName.trim()}", sigPaint, contentWidth, alignment, payload.isRtl)
            canvas.save()
            canvas.translate(sidePad.toFloat(), curY)
            sigLayout.draw(canvas)
            canvas.restore()
            curY += sigLayout.height + minDim * 0.04f
        }

        // 9. Panchang & Muhurat Highlight Card at the bottom
        if (includePanchangOnCard) {
            val panchangText = buildString {
                appendLine(payload.tithiAndPaksha)
                appendLine(payload.nakshatraAndYoga)
                append(payload.auspiciousMuhurat)
            }
            val panchangPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                color = Color.argb(245, 255, 248, 225)
                textSize = minDim * 0.025f
                typeface = GreetingCardBitmapRenderer.resolveScriptTypeface(
                    context = context,
                    languageCode = payload.languageCode,
                    isDisplayTitle = false,
                    style = Typeface.NORMAL
                )
            }
            val panchangBoxInnerW = (contentWidth * 0.92f).toInt()
            val panchangLayout = buildStaticLayout(
                panchangText,
                panchangPaint,
                panchangBoxInnerW,
                Layout.Alignment.ALIGN_CENTER,
                payload.isRtl
            )
            val boxPadY = minDim * 0.024f
            val boxH = panchangLayout.height + boxPadY * 2
            val boxTop = (height - innerInset - minDim * 0.085f - boxH).coerceAtLeast(curY)
            val boxLeft = (width - panchangBoxInnerW) / 2f - pillPadX * 0.5f
            val boxRight = (width + panchangBoxInnerW) / 2f + pillPadX * 0.5f
            val boxRect = RectF(boxLeft, boxTop, boxRight, boxTop + boxH)

            canvas.drawRoundRect(
                boxRect,
                minDim * 0.022f,
                minDim * 0.022f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 16, 6, 6) }
            )
            canvas.drawRoundRect(
                boxRect,
                minDim * 0.022f,
                minDim * 0.022f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = max(1.5f, minDim * 0.002f)
                    color = Color.argb(175, 255, 213, 79)
                }
            )
            canvas.save()
            canvas.translate((width - panchangBoxInnerW) / 2f, boxTop + boxPadY)
            panchangLayout.draw(canvas)
            canvas.restore()
        }

        // 10. Footer attribution
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = Color.argb(185, 255, 236, 179)
            textSize = minDim * 0.021f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val footerText = "Bharat Calendar  •  22 Indian Languages & Regional Panjikas"
        val footerLayout = buildStaticLayout(footerText, footerPaint, contentWidth, Layout.Alignment.ALIGN_CENTER, false)
        canvas.save()
        canvas.translate(sidePad.toFloat(), height - innerInset - footerLayout.height - minDim * 0.02f)
        footerLayout.draw(canvas)
        canvas.restore()

        return bitmap
    }

    private fun buildStaticLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        alignment: Layout.Alignment,
        isRtl: Boolean
    ): StaticLayout {
        val dir = if (isRtl) TextDirectionHeuristics.FIRSTSTRONG_RTL else TextDirectionHeuristics.FIRSTSTRONG_LTR
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width)
            .setAlignment(alignment)
            .setTextDirection(dir)
            .setLineSpacing(0f, 1.18f)
            .setIncludePad(false)
            .build()
    }

    /**
     * Shares a generated .ics calendar invite file along with a rich social event description
     * via Android's system share sheet so users can send it to WhatsApp, Telegram, Gmail,
     * Google Calendar, Slack, Messages, etc.
     */
    fun shareCalendarInviteViaSocialApps(
        context: Context,
        payload: FestivalSharePayload,
        customGreetingWish: String,
        senderName: String,
        reminderHoursBefore: Int
    ): Boolean {
        return try {
            val icsContent = buildIcsCalendarInvite(
                payload = payload,
                customGreetingWish = customGreetingWish,
                senderName = senderName,
                reminderHoursBefore = reminderHoursBefore
            )
            val cacheDir = File(context.cacheDir, "shared_calendars").apply { mkdirs() }
            val safeId = payload.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val icsFile = File(cacheDir, "festival_invite_${safeId}_${payload.dateIso}.ics")
            icsFile.writeText(icsContent, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                icsFile
            )
            val socialCaption = buildSocialShareCaption(
                payload = payload,
                customGreetingWish = customGreetingWish,
                senderName = senderName,
                includePanchang = true
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/calendar"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Festival Calendar Invite: ${payload.localizedTitle} (${payload.dateIso})")
                putExtra(Intent.EXTRA_TEXT, socialCaption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(shareIntent, "Share Festival Calendar Invite (.ics)")
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Opens the device's native Calendar app (e.g. Google Calendar) pre-filled with the
     * festival date, localized title, Panchang details, and regional greeting wish.
     */
    fun openNativeCalendarInsertIntent(
        context: Context,
        payload: FestivalSharePayload,
        customGreetingWish: String
    ): Boolean {
        return try {
            val startCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, payload.year)
                set(Calendar.MONTH, (payload.month - 1).coerceIn(0, 11))
                set(Calendar.DAY_OF_MONTH, payload.day.coerceIn(1, 31))
                set(Calendar.HOUR_OF_DAY, 8)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }
            val endCal = (startCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }
            val title = if (payload.localizedTitle != payload.englishTitle) {
                "${payload.localizedTitle} (${payload.englishTitle})"
            } else {
                payload.localizedTitle
            }
            val description = buildSocialShareCaption(
                payload = payload,
                customGreetingWish = customGreetingWish,
                senderName = "",
                includePanchang = true
            )
            val intent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, title)
                putExtra(CalendarContract.Events.DESCRIPTION, description)
                putExtra(CalendarContract.Events.EVENT_LOCATION, "${payload.stateName}, India")
                putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startCal.timeInMillis)
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endCal.timeInMillis)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Shares a rendered image-based festival card PNG along with a formatted festival caption
     * via Android's share sheet to social apps (WhatsApp, Instagram, Telegram, Messages, X, etc.).
     */
    fun shareFestivalImageCardViaSocialApps(
        context: Context,
        bitmap: Bitmap,
        payload: FestivalSharePayload,
        customGreetingWish: String,
        senderName: String,
        includePanchangInCaption: Boolean
    ): Boolean {
        return try {
            val cacheDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val safeId = payload.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(cacheDir, "bharat_festival_card_${safeId}_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val caption = buildSocialShareCaption(
                payload = payload,
                customGreetingWish = customGreetingWish,
                senderName = senderName,
                includePanchang = includePanchangInCaption
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "${payload.localizedTitle} Greeting Card")
                putExtra(Intent.EXTRA_TEXT, caption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(shareIntent, "Share Festival Card via Social Apps")
            )
            true
        } catch (_: Exception) {
            false
        }
    }
}

/**
 * Interactive Material 3 ModalBottomSheet allowing users to share any festival either as:
 * 1. An Image-Based Festival Card (with live preview, 4 heritage color palettes, editable regional wish,
 *    and Panchang & Muhurat overlay), or
 * 2. A Calendar Invite (.ics file + rich social event invite or direct Device Calendar export).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FestivalShareBottomSheet(
    payload: FestivalSharePayload,
    ultraHd4kEnabled: Boolean = false,
    initialMode: FestivalShareMode = FestivalShareMode.IMAGE_CARD,
    onOpenInAiCardStudio: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var shareMode by remember(payload.id) { mutableStateOf(initialMode) }
    var selectedPalette by remember(payload.id) { mutableStateOf(FestivalCardColorPalette.ROYAL_CRIMSON) }
    var customWishText by remember(payload.id, payload.languageCode) {
        mutableStateOf(payload.defaultGreetingWish)
    }
    var senderName by remember(payload.id) { mutableStateOf("") }
    var includePanchangOnCard by remember(payload.id) { mutableStateOf(true) }
    var reminderHoursBefore by remember(payload.id) { mutableIntStateOf(24) }

    val brandLogoBitmap = remember(context) {
        runCatching {
            android.graphics.BitmapFactory.decodeResource(
                context.resources,
                com.example.R.drawable.bharat_calendar_emblem_round
            )
        }.getOrNull()
    }
    val previewBitmap = remember(
        payload,
        selectedPalette,
        customWishText,
        senderName,
        includePanchangOnCard,
        brandLogoBitmap
    ) {
        FestivalShareExporter.renderFestivalShareCardBitmap(
            payload = payload,
            palette = selectedPalette,
            customGreetingWish = customWishText,
            senderName = senderName,
            includePanchangOnCard = includePanchangOnCard,
            ultraHd4k = false, // fast preview; export uses ultraHd4kEnabled
            logoBitmap = brandLogoBitmap,
            context = context
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("festival_share_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share Festival",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Share Festival Event & Card",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${payload.localizedTitle} · ${payload.formattedDateLine}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("festival_share_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close share sheet")
                }
            }

            // Segmented Switcher: Image-Based Card vs Calendar Invite (.ics)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = shareMode == FestivalShareMode.IMAGE_CARD,
                    onClick = { shareMode = FestivalShareMode.IMAGE_CARD },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("share_mode_image_card_tab")
                ) {
                    Text("Image Card", maxLines = 1)
                }
                SegmentedButton(
                    selected = shareMode == FestivalShareMode.CALENDAR_INVITE,
                    onClick = { shareMode = FestivalShareMode.CALENDAR_INVITE },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("share_mode_calendar_invite_tab")
                ) {
                    Text("Calendar Invite (.ics)", maxLines = 1)
                }
            }

            if (shareMode == FestivalShareMode.IMAGE_CARD) {
                // Live Image Card Preview
                Card(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("festival_share_image_preview_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            bitmap = previewBitmap.asImageBitmap(),
                            contentDescription = "Festival Share Card Preview for ${payload.localizedTitle}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth(0.78f)
                                .aspectRatio(4f / 5f)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Text(
                            text = if (ultraHd4kEnabled) {
                                "Exports at 4K Ultra-HD (2160×2700 PNG) for WhatsApp, Instagram & Social Apps"
                            } else {
                                "High-Resolution (1200×1500 PNG) for WhatsApp, Instagram & Social Apps"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Palette Selector Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Card Theme Palette",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FestivalCardColorPalette.entries.forEach { palette ->
                            FilterChip(
                                selected = selectedPalette == palette,
                                onClick = { selectedPalette = palette },
                                label = { Text(palette.label) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(15.dp))
                                },
                                modifier = Modifier.testTag("share_palette_chip_${palette.name.lowercase()}")
                            )
                        }
                    }
                }

                // Include Panchang & Muhurat toggle
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Include Panchang & Muhurat Badge",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = payload.tithiAndPaksha,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Switch(
                            checked = includePanchangOnCard,
                            onCheckedChange = { includePanchangOnCard = it },
                            modifier = Modifier.testTag("share_card_include_panchang_switch")
                        )
                    }
                }

                // Custom Greeting Wish & Sender Inputs
                OutlinedTextField(
                    value = customWishText,
                    onValueChange = { customWishText = it },
                    label = { Text("Festival Greeting Message") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_card_wish_input")
                )

                OutlinedTextField(
                    value = senderName,
                    onValueChange = { senderName = it },
                    label = { Text("Your Name / Family Signature (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_card_sender_input")
                )

                Button(
                    onClick = {
                        val exportBitmap = if (ultraHd4kEnabled) {
                            FestivalShareExporter.renderFestivalShareCardBitmap(
                                payload = payload,
                                palette = selectedPalette,
                                customGreetingWish = customWishText,
                                senderName = senderName,
                                includePanchangOnCard = includePanchangOnCard,
                                ultraHd4k = true,
                                logoBitmap = brandLogoBitmap,
                                context = context
                            )
                        } else {
                            previewBitmap
                        }
                        val ok = FestivalShareExporter.shareFestivalImageCardViaSocialApps(
                            context = context,
                            bitmap = exportBitmap,
                            payload = payload,
                            customGreetingWish = customWishText,
                            senderName = senderName,
                            includePanchangInCaption = includePanchangOnCard
                        )
                        if (!ok) {
                            Toast.makeText(context, "Unable to open share chooser.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_festival_image_card_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share Image Card via Social Apps", fontWeight = FontWeight.Bold)
                }

                if (onOpenInAiCardStudio != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenInAiCardStudio()
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_in_ai_card_studio_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Customize with 4K AI Artwork in Card Studio")
                    }
                }
            } else {
                // Calendar Invite (.ics) Preview & Social Sharing
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("festival_share_ics_preview_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "RFC 5545 .ICS CALENDAR INVITE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = payload.dateIso,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = if (payload.localizedTitle != payload.englishTitle) {
                                "${payload.localizedTitle} (${payload.englishTitle})"
                            } else {
                                payload.localizedTitle
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "${payload.formattedDateLine} · ${payload.stateName} · ${payload.almanacName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HorizontalDivider()

                        Text(
                            text = "• ${payload.tithiAndPaksha}\n• ${payload.nakshatraAndYoga}\n• ${payload.auspiciousMuhurat}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Reminder Alert Lead Time Chips for VALARM
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Invite Reminder Alert (VALARM)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            6 to "Morning of Festival (6h)",
                            24 to "1 Day Before (24h)",
                            72 to "3 Days Before (72h)"
                        ).forEach { (hours, label) ->
                            FilterChip(
                                selected = reminderHoursBefore == hours,
                                onClick = { reminderHoursBefore = hours },
                                label = { Text(label) },
                                modifier = Modifier.testTag("ics_reminder_hours_$hours")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customWishText,
                    onValueChange = { customWishText = it },
                    label = { Text("Personal Note / Festival Greeting in Invite") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_ics_wish_input")
                )

                Button(
                    onClick = {
                        val ok = FestivalShareExporter.shareCalendarInviteViaSocialApps(
                            context = context,
                            payload = payload,
                            customGreetingWish = customWishText,
                            senderName = senderName,
                            reminderHoursBefore = reminderHoursBefore
                        )
                        if (!ok) {
                            Toast.makeText(context, "Unable to share calendar invite.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_festival_ics_invite_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share Calendar Invite (.ics) via Social Apps", fontWeight = FontWeight.Bold)
                }

                FilledTonalButton(
                    onClick = {
                        val ok = FestivalShareExporter.openNativeCalendarInsertIntent(
                            context = context,
                            payload = payload,
                            customGreetingWish = customWishText
                        )
                        if (!ok) {
                            Toast.makeText(
                                context,
                                "No calendar app found; use Share Calendar Invite (.ics) above.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_festival_native_calendar_button")
                ) {
                    Icon(Icons.Rounded.EventAvailable, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add / Send via Device Calendar App")
                }
            }
        }
    }
}
