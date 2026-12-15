package com.example.ui

import android.content.ContentValues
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
import android.os.Build
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.ai.CardOverlayTheme
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

enum class InstantCardTemplate(
    val id: String,
    val label: String,
    val topColorHex: Int,
    val midColorHex: Int,
    val bottomColorHex: Int,
    val accentHex: Int,
    val glowHex: Int,
    val isLightSurface: Boolean = false
) {
    SINDOOR_CRIMSON_LOTUS(
        id = "sindoor_crimson",
        label = "Crimson Lotus",
        topColorHex = 0xFF5A0B1C.toInt(),
        midColorHex = 0xFF8B1D2F.toInt(),
        bottomColorHex = 0xFF2D0610.toInt(),
        accentHex = 0xFFFFD54F.toInt(),
        glowHex = 0x33FFE082
    ),
    ROYAL_INDIGO_SILK(
        id = "royal_indigo",
        label = "Royal Indigo",
        topColorHex = 0xFF0E1B4D.toInt(),
        midColorHex = 0xFF1E357A.toInt(),
        bottomColorHex = 0xFF090F2E.toInt(),
        accentHex = 0xFFFFCA28.toInt(),
        glowHex = 0x30FFD54F
    ),
    DIWALI_BRASS_GLOW(
        id = "diwali_brass",
        label = "Tanjore Brass",
        topColorHex = 0xFF4B2304.toInt(),
        midColorHex = 0xFF7D3D0A.toInt(),
        bottomColorHex = 0xFF281102.toInt(),
        accentHex = 0xFFFFE082.toInt(),
        glowHex = 0x38FFCA28
    ),
    TEMPLE_EMERALD_TORAN(
        id = "temple_emerald",
        label = "Sacred Emerald",
        topColorHex = 0xFF093929.toInt(),
        midColorHex = 0xFF135C43.toInt(),
        bottomColorHex = 0xFF052016.toInt(),
        accentHex = 0xFFFFE57F.toInt(),
        glowHex = 0x30FFF59D
    ),
    IVORY_TEMPLE_PARCHMENT(
        id = "ivory_parchment",
        label = "Ivory Gold",
        topColorHex = 0xFFFFF8EB.toInt(),
        midColorHex = 0xFFFAF0D8.toInt(),
        bottomColorHex = 0xFFF2E2BE.toInt(),
        accentHex = 0xFFB87614.toInt(),
        glowHex = 0x26D97706,
        isLightSurface = true
    )
}

/**
 * Renders personalized regional-language greeting text (Supporting all 23 Indian languages & RTL)
 * cleanly onto either AI-generated festival artwork or instant crafted festive templates,
 * using bundled Indic Noto Sans typefaces for crisp native-script PNG export & sharing.
 */
object GreetingCardBitmapRenderer {

    /**
     * Maps an Indian language code to the bundled `res/font/` resource ID so exported greeting
     * card PNGs render Devanagari, Tamil, Telugu, Bengali/Assamese, Gujarati, and Kannada crisply.
     */
    fun fontResIdForLanguage(
        languageCode: String,
        isDisplayTitle: Boolean = false
    ): Int? {
        val primary = languageCode.trim().lowercase().substringBefore('-').substringBefore('_')
        return when (primary) {
            "hi", "mr", "sa", "ne", "kok", "mai", "doi", "brx" -> R.font.noto_sans_devanagari
            "ta" -> R.font.noto_sans_tamil
            "te" -> R.font.noto_sans_telugu
            "bn", "as", "mni" -> R.font.noto_sans_bengali
            "gu" -> R.font.noto_sans_gujarati
            "kn" -> R.font.noto_sans_kannada
            "en" -> if (isDisplayTitle) R.font.playfair_display else R.font.plus_jakarta_sans
            else -> null
        }
    }

    fun resolveScriptTypeface(
        context: Context?,
        languageCode: String,
        isDisplayTitle: Boolean,
        style: Int = Typeface.NORMAL
    ): Typeface {
        val resId = fontResIdForLanguage(languageCode, isDisplayTitle)
        val loaded = if (context != null && resId != null) {
            runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull()
        } else {
            null
        }
        val base = loaded ?: if (isDisplayTitle) Typeface.SERIF else Typeface.SANS_SERIF
        return Typeface.create(base, style)
    }

    /**
     * Generates an ornate, instant heritage Indian festive backdrop bitmap with radial lotus
     * mandala art, warm glow, and filigree gold corners—ready for immediate customization & sharing.
     */
    fun renderInstantTemplateBackdrop(
        width: Int = 1200,
        height: Int = 1500,
        template: InstantCardTemplate = InstantCardTemplate.SINDOOR_CRIMSON_LOTUS,
        logoBitmap: Bitmap? = null
    ): Bitmap {
        val safeW = width.coerceIn(600, 3240)
        val safeH = height.coerceIn(600, 4050)
        val bitmap = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val minDim = min(safeW, safeH).toFloat()

        val bgShader = LinearGradient(
            0f, 0f, safeW.toFloat(), safeH.toFloat(),
            intArrayOf(template.topColorHex, template.midColorHex, template.bottomColorHex),
            floatArrayOf(0f, 0.48f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, safeW.toFloat(), safeH.toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = bgShader
        })

        // Celestial radial glow
        val centerX = safeW * 0.5f
        val centerY = safeH * 0.34f
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.glowHex
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY, minDim * 0.42f, glowPaint)
        canvas.drawCircle(centerX, centerY, minDim * 0.27f, glowPaint)

        // Subtle lotus mandala petals & concentric sacred rings
        val mandalaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.accentHex
            alpha = if (template.isLightSurface) 44 else 52
            style = Paint.Style.STROKE
            strokeWidth = max(2f, minDim * 0.0028f)
        }
        val ringRadii = listOf(0.14f, 0.22f, 0.30f, 0.37f)
        ringRadii.forEach { ratio ->
            canvas.drawCircle(centerX, centerY, minDim * ratio, mandalaPaint)
        }

        val petalCount = 16
        val innerR = minDim * 0.14f
        val outerR = minDim * 0.31f
        for (i in 0 until petalCount) {
            val angle = (2.0 * Math.PI * i) / petalCount
            val x1 = centerX + (innerR * cos(angle)).toFloat()
            val y1 = centerY + (innerR * sin(angle)).toFloat()
            val x2 = centerX + (outerR * cos(angle)).toFloat()
            val y2 = centerY + (outerR * sin(angle)).toFloat()
            canvas.drawLine(x1, y1, x2, y2, mandalaPaint)

            val dotX = centerX + ((outerR + minDim * 0.025f) * cos(angle)).toFloat()
            val dotY = centerY + ((outerR + minDim * 0.025f) * sin(angle)).toFloat()
            canvas.drawCircle(
                dotX,
                dotY,
                max(3f, minDim * 0.0055f),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = template.accentHex
                    alpha = if (template.isLightSurface) 95 else 110
                }
            )
        }

        if (logoBitmap != null) {
            val wmSize = minDim * 0.24f
            val wmLeft = centerX - wmSize / 2f
            val wmTop = centerY - wmSize / 2f
            val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = if (template.isLightSurface) 32 else 46
            }
            canvas.drawBitmap(logoBitmap, null, RectF(wmLeft, wmTop, wmLeft + wmSize, wmTop + wmSize), wmPaint)
        }

        // Double heritage gold border & corner medallions
        val outerInset = minDim * 0.036f
        val innerInset = minDim * 0.052f
        canvas.drawRoundRect(
            RectF(outerInset, outerInset, safeW - outerInset, safeH - outerInset),
            minDim * 0.028f,
            minDim * 0.028f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(3f, minDim * 0.0045f)
                color = template.accentHex
                alpha = 210
            }
        )
        canvas.drawRoundRect(
            RectF(innerInset, innerInset, safeW - innerInset, safeH - innerInset),
            minDim * 0.020f,
            minDim * 0.020f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.5f, minDim * 0.0022f)
                color = template.accentHex
                alpha = 135
            }
        )
        return bitmap
    }

    fun composePersonalizedCardBitmap(
        baseArtwork: Bitmap,
        festivalTitle: String,
        greetingMessage: String,
        signatureLine: String,
        dateSubtitle: String,
        overlayTheme: CardOverlayTheme,
        isRtl: Boolean,
        enable4kUpscale: Boolean = true,
        logoBitmap: Bitmap? = null,
        languageCode: String = "en",
        context: Context? = null,
        panchangBadgeLine: String = ""
    ): Bitmap {
        val workingBitmap = ensure4kResolution(baseArtwork, enabled = enable4kUpscale)
        if (overlayTheme == CardOverlayTheme.ART_ONLY) {
            return workingBitmap
        }
        val cleanTitle = festivalTitle.trim()
        val cleanMsg = greetingMessage.trim()
        val cleanSig = signatureLine.trim()
        val cleanPanchang = panchangBadgeLine.trim()
        if (cleanTitle.isEmpty() && cleanMsg.isEmpty() && cleanSig.isEmpty() && cleanPanchang.isEmpty()) {
            return workingBitmap
        }

        val width = workingBitmap.width
        val height = workingBitmap.height
        val mutable = workingBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(mutable)
        val minDim = min(width, height).toFloat()

        val alignment = when {
            isRtl -> Layout.Alignment.ALIGN_OPPOSITE
            else -> Layout.Alignment.ALIGN_CENTER
        }
        val sidePad = (width * 0.08f).toInt().coerceAtLeast(24)
        val textWidth = max(64, width - sidePad * 2)

        val titleShadowBlur = (minDim * 0.008f).coerceIn(4f, 28f)
        val titleShadowDy = (minDim * 0.003f).coerceIn(2f, 12f)
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = if (overlayTheme == CardOverlayTheme.FROSTED_GLASS) Color.rgb(74, 24, 16) else Color.rgb(255, 224, 130)
            textSize = (minDim * 0.056f).coerceIn(28f, 260f)
            typeface = resolveScriptTypeface(context, languageCode, isDisplayTitle = true, style = Typeface.BOLD)
            if (overlayTheme != CardOverlayTheme.FROSTED_GLASS) {
                setShadowLayer(titleShadowBlur, 0f, titleShadowDy, Color.argb(185, 20, 8, 4))
            }
        }

        val msgShadowBlur = (minDim * 0.006f).coerceIn(3f, 20f)
        val msgShadowDy = (minDim * 0.002f).coerceIn(1.5f, 8f)
        val msgPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = if (overlayTheme == CardOverlayTheme.FROSTED_GLASS) Color.rgb(42, 24, 20) else Color.WHITE
            textSize = (minDim * 0.036f).coerceIn(20f, 180f)
            typeface = resolveScriptTypeface(context, languageCode, isDisplayTitle = false, style = Typeface.NORMAL)
            if (overlayTheme != CardOverlayTheme.FROSTED_GLASS) {
                setShadowLayer(msgShadowBlur, 0f, msgShadowDy, Color.argb(170, 15, 6, 3))
            }
        }

        val sigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = if (overlayTheme == CardOverlayTheme.FROSTED_GLASS) Color.rgb(138, 44, 22) else Color.rgb(255, 236, 179)
            textSize = (minDim * 0.030f).coerceIn(18f, 140f)
            typeface = resolveScriptTypeface(context, languageCode, isDisplayTitle = false, style = Typeface.BOLD_ITALIC)
        }

        val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = if (overlayTheme == CardOverlayTheme.FROSTED_GLASS) Color.rgb(120, 62, 34) else Color.argb(230, 255, 243, 212)
            textSize = (minDim * 0.025f).coerceIn(16f, 110f)
            typeface = resolveScriptTypeface(context, languageCode, isDisplayTitle = false, style = Typeface.BOLD)
        }

        val subtitleWithPanchang = listOfNotNull(
            dateSubtitle.takeIf { it.isNotBlank() },
            cleanPanchang.takeIf { it.isNotBlank() }
        ).joinToString("\n")

        val titleLayout = if (cleanTitle.isNotEmpty()) buildStaticLayout(cleanTitle, titlePaint, textWidth, alignment, isRtl) else null
        val msgLayout = if (cleanMsg.isNotEmpty()) buildStaticLayout(cleanMsg, msgPaint, textWidth, alignment, isRtl) else null
        val sigLayout = if (cleanSig.isNotEmpty()) buildStaticLayout(cleanSig, sigPaint, textWidth, alignment, isRtl) else null
        val dateLayout = if (subtitleWithPanchang.isNotBlank()) buildStaticLayout(subtitleWithPanchang, datePaint, textWidth, alignment, isRtl) else null

        val gapSm = minDim * 0.014f
        val gapMd = minDim * 0.024f

        when (overlayTheme) {
            CardOverlayTheme.TOP_AND_BOTTOM -> {
                // Top festive title ribbon
                val topContentHeight = (titleLayout?.height ?: 0) + (dateLayout?.height ?: 0) + gapSm * 3
                val topBandBottom = (topContentHeight + minDim * 0.09f).coerceAtMost(height * 0.42f)
                val topShader = LinearGradient(
                    0f, 0f, 0f, topBandBottom,
                    intArrayOf(Color.argb(225, 58, 12, 12), Color.argb(175, 86, 20, 12), Color.TRANSPARENT),
                    floatArrayOf(0f, 0.7f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, width.toFloat(), topBandBottom, Paint().apply { shader = topShader })

                var curTopY = minDim * 0.045f
                dateLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), curTopY)
                    it.draw(canvas)
                    canvas.restore()
                    curTopY += it.height + gapSm
                }
                titleLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), curTopY)
                    it.draw(canvas)
                    canvas.restore()
                }

                // Bottom wish gradient banner
                val bottomContentHeight = (msgLayout?.height ?: 0) + (sigLayout?.height ?: 0) + gapMd * 2
                val bottomBandTop = (height - bottomContentHeight - minDim * 0.11f).coerceAtLeast(height * 0.45f)
                val bottomShader = LinearGradient(
                    0f, bottomBandTop, 0f, height.toFloat(),
                    intArrayOf(Color.TRANSPARENT, Color.argb(200, 48, 12, 10), Color.argb(238, 34, 8, 8)),
                    floatArrayOf(0f, 0.35f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, bottomBandTop, width.toFloat(), height.toFloat(), Paint().apply { shader = bottomShader })

                var curBotY = height - minDim * 0.045f - (sigLayout?.height ?: 0)
                sigLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), curBotY)
                    it.draw(canvas)
                    canvas.restore()
                    curBotY -= gapSm
                }
                msgLayout?.let {
                    curBotY -= it.height
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), curBotY)
                    it.draw(canvas)
                    canvas.restore()
                }
                drawGoldFrame(canvas, width, height, minDim)
            }

            CardOverlayTheme.FROSTED_GLASS -> {
                val padY = minDim * 0.03f
                val cardMargin = minDim * 0.045f
                val totalTextHeight =
                    (dateLayout?.height ?: 0) +
                        (titleLayout?.height ?: 0) +
                        (msgLayout?.height ?: 0) +
                        (sigLayout?.height ?: 0) +
                        gapSm * 4 + padY * 2
                val cardTop = (height - cardMargin - totalTextHeight).coerceAtLeast(height * 0.35f)
                val rect = RectF(cardMargin, cardTop, width - cardMargin, height - cardMargin)
                val corner = minDim * 0.032f

                canvas.drawRoundRect(
                    rect,
                    corner,
                    corner,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(228, 255, 249, 240) }
                )
                canvas.drawRoundRect(
                    rect,
                    corner,
                    corner,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = max(2f, minDim * 0.004f)
                        color = Color.argb(220, 206, 152, 54)
                    }
                )

                var y = cardTop + padY
                dateLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), y)
                    it.draw(canvas)
                    canvas.restore()
                    y += it.height + gapSm * 0.7f
                }
                titleLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), y)
                    it.draw(canvas)
                    canvas.restore()
                    y += it.height + gapSm
                }
                msgLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), y)
                    it.draw(canvas)
                    canvas.restore()
                    y += it.height + gapSm
                }
                sigLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), y)
                    it.draw(canvas)
                    canvas.restore()
                }
            }

            CardOverlayTheme.FESTIVE_BANNER -> {
                val totalTextHeight =
                    (dateLayout?.height ?: 0) +
                        (titleLayout?.height ?: 0) +
                        (msgLayout?.height ?: 0) +
                        (sigLayout?.height ?: 0) +
                        gapSm * 4
                val bandTop = (height - totalTextHeight - minDim * 0.14f).coerceAtLeast(height * 0.32f)
                val shader = LinearGradient(
                    0f, bandTop, 0f, height.toFloat(),
                    intArrayOf(Color.TRANSPARENT, Color.argb(190, 64, 14, 10), Color.argb(242, 42, 8, 8)),
                    floatArrayOf(0f, 0.28f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, bandTop, width.toFloat(), height.toFloat(), Paint().apply { this.shader = shader })

                var y = height - minDim * 0.05f - totalTextHeight
                dateLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), y)
                    it.draw(canvas)
                    canvas.restore()
                    y += it.height + gapSm * 0.7f
                }
                titleLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), y)
                    it.draw(canvas)
                    canvas.restore()
                    y += it.height + gapSm
                }
                // Gold accent divider
                val ruleY = y - gapSm * 0.35f
                canvas.drawLine(
                    width * 0.32f,
                    ruleY,
                    width * 0.68f,
                    ruleY,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(215, 255, 213, 79)
                        strokeWidth = max(2f, minDim * 0.0035f)
                    }
                )
                y += gapSm * 0.6f
                msgLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), y)
                    it.draw(canvas)
                    canvas.restore()
                    y += it.height + gapSm
                }
                sigLayout?.let {
                    canvas.save()
                    canvas.translate(sidePad.toFloat(), y)
                    it.draw(canvas)
                    canvas.restore()
                }
                drawGoldFrame(canvas, width, height, minDim)
            }

            CardOverlayTheme.ART_ONLY -> Unit
        }

        drawBrandWatermarkBadge(canvas, width, height, minDim, logoBitmap)

        return mutable
    }

    private fun drawBrandWatermarkBadge(
        canvas: Canvas,
        width: Int,
        height: Int,
        minDim: Float,
        logoBitmap: Bitmap?
    ) {
        val margin = minDim * 0.04f
        val pillHeight = max(34f, minDim * 0.044f)
        val iconSize = pillHeight * 0.78f
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(230, 255, 224, 130)
            textSize = max(14f, minDim * 0.020f)
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val label = "Bharat Calendar"
        val textWidth = textPaint.measureText(label)
        val padX = pillHeight * 0.34f
        val gap = if (logoBitmap != null) pillHeight * 0.22f else 0f
        val pillWidth = padX * 2f + (if (logoBitmap != null) iconSize + gap else 0f) + textWidth

        val right = width - margin
        val top = margin
        val left = right - pillWidth
        val bottom = top + pillHeight
        val pillRect = RectF(left, top, right, bottom)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(165, 1, 33, 84)
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, minDim * 0.0022f)
            color = Color.argb(180, 230, 184, 76)
        }
        canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, bgPaint)
        canvas.drawRoundRect(pillRect, pillHeight / 2f, pillHeight / 2f, strokePaint)

        var cursorX = left + padX
        if (logoBitmap != null) {
            val iconTop = top + (pillHeight - iconSize) / 2f
            canvas.drawBitmap(
                logoBitmap,
                null,
                RectF(cursorX, iconTop, cursorX + iconSize, iconTop + iconSize),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            )
            cursorX += iconSize + gap
        }
        val fm = textPaint.fontMetrics
        val baseline = top + pillHeight / 2f - (fm.ascent + fm.descent) / 2f
        canvas.drawText(label, cursorX, baseline, textPaint)
    }

    private fun drawGoldFrame(canvas: Canvas, width: Int, height: Int, minDim: Float) {
        val inset = minDim * 0.025f
        val rect = RectF(inset, inset, width - inset, height - inset)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2.5f, minDim * 0.0045f)
            color = Color.argb(175, 255, 215, 110)
        }
        canvas.drawRoundRect(rect, minDim * 0.024f, minDim * 0.024f, borderPaint)
    }

    fun ensure4kResolution(
        bitmap: Bitmap,
        enabled: Boolean,
        targetLongEdge: Int = 3840
    ): Bitmap {
        if (!enabled) return bitmap
        val (targetW, targetH) = compute4kTargetDimensions(bitmap.width, bitmap.height, targetLongEdge)
        if (targetW == bitmap.width && targetH == bitmap.height) return bitmap
        return runCatching {
            Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
        }.getOrDefault(bitmap)
    }

    fun compute4kTargetDimensions(
        width: Int,
        height: Int,
        targetLongEdge: Int = 3840
    ): Pair<Int, Int> {
        if (width <= 0 || height <= 0) return width to height
        val currentLong = max(width, height)
        val boundedTarget = targetLongEdge.coerceIn(1024, 4096)
        if (currentLong >= boundedTarget) return width to height
        val scale = boundedTarget.toDouble() / currentLong.toDouble()
        val newW = (width * scale).toInt().coerceIn(width, 4096)
        val newH = (height * scale).toInt().coerceIn(height, 4096)
        return newW to newH
    }

    fun resolutionBadgeFor(bitmap: Bitmap): String =
        resolutionBadgeForDimensions(bitmap.width, bitmap.height)

    fun resolutionBadgeForDimensions(width: Int, height: Int): String {
        val longEdge = max(width, height)
        val tier = when {
            longEdge >= 3840 -> "4K UHD"
            longEdge >= 1920 -> "2K QHD"
            else -> "HD"
        }
        return "${width}×${height} ($tier)"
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
            .setLineSpacing(0f, 1.15f)
            .setIncludePad(false)
            .build()
    }

    fun saveGreetingCardToGallery(context: Context, bitmap: Bitmap): Boolean {
        return try {
            val filename = "BharatCard_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/BharatCalendar")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareGreetingCard(
        context: Context,
        bitmap: Bitmap,
        festivalTitle: String,
        greetingMessage: String
    ): Boolean {
        return try {
            val cacheDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val file = File(cacheDir, "bharat_greeting_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareText = buildString {
                if (festivalTitle.isNotBlank()) append(festivalTitle)
                if (greetingMessage.isNotBlank()) {
                    if (isNotEmpty()) append("\n")
                    append(greetingMessage)
                }
            }
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                if (shareText.isNotBlank()) {
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Greeting Card"))
            true
        } catch (_: Exception) {
            false
        }
    }
}
