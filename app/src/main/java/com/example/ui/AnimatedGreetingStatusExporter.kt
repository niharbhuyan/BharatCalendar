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
import com.example.localization.IndianLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class StatusAnimationEffect(val label: String) {
    GLOWING_DIYAS("Glowing Diyas"),
    MARIGOLD_PETALS("Lotus Petals"),
    COSMIC_NAKSHATRA("Nakshatra Sparkle")
}

enum class StatusFrameAspect(val label: String, val widthPx: Int, val heightPx: Int) {
    REEL_STORY_9_16("Status / Reel (9:16)", 360, 640),
    SQUARE_POST_1_1("Post (1:1)", 432, 432)
}

/**
 * Pure-Kotlin Animated GIF89a Festival Status / Reel Maker & Exporter.
 * Renders looping animated frames (flickering diyas, drifting petals, or twinkling Nakshatra stars)
 * with native-script typography and shares or saves as an animated .gif without external codecs.
 */
object AnimatedGreetingStatusExporter {

    suspend fun renderAndShareAnimatedGif(
        context: Context,
        language: IndianLanguage,
        template: InstantCardTemplate,
        effect: StatusAnimationEffect,
        aspect: StatusFrameAspect,
        title: String,
        message: String,
        senderName: String,
        panchangStamp: String,
        backgroundBitmap: Bitmap? = null,
        saveToGalleryInsteadOfShare: Boolean = false
    ): Result<String> = withContext(Dispatchers.Default) {
        runCatching {
            val typeface = resolveTypeface(context, language)
            val frameCount = 12
            val delayCentiseconds = 12 // ~8.3 fps smooth looping festive animation

            val gifBytes = ByteArrayOutputStream().use { out ->
                val encoder = FastGif89aEncoder(
                    width = aspect.widthPx,
                    height = aspect.heightPx,
                    delayCs = delayCentiseconds,
                    out = out
                )
                encoder.writeHeader()

                val frameBitmap = Bitmap.createBitmap(aspect.widthPx, aspect.heightPx, Bitmap.Config.ARGB_8888)
                try {
                    for (f in 0 until frameCount) {
                        val phase = f.toFloat() / frameCount.toFloat()
                        drawAnimatedFrame(
                            bitmap = frameBitmap,
                            phase = phase,
                            template = template,
                            effect = effect,
                            language = language,
                            typeface = typeface,
                            title = title,
                            message = message,
                            senderName = senderName,
                            panchangStamp = panchangStamp,
                            backgroundBitmap = backgroundBitmap
                        )
                        encoder.writeFrame(frameBitmap)
                    }
                    encoder.finish()
                } finally {
                    frameBitmap.recycle()
                }
                out.toByteArray()
            }

            val fileName = "bharat_status_${System.currentTimeMillis()}.gif"
            if (saveToGalleryInsteadOfShare) {
                saveGifToMediaStore(context, fileName, gifBytes)
                "Saved animated status GIF ($fileName) to Pictures/BharatCalendar"
            } else {
                val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
                val file = File(dir, fileName)
                FileOutputStream(file).use { it.write(gifBytes) }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/gif"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, "$title — $message")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(shareIntent, "Share Animated Festival Status")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
                "Sharing animated GIF status (${gifBytes.size / 1024} KB)"
            }
        }
    }

    private fun resolveTypeface(context: Context, language: IndianLanguage): Typeface {
        val fontRes = GreetingCardBitmapRenderer.fontResIdForLanguage(language.code)
        return fontRes?.let { runCatching { ResourcesCompat.getFont(context, it) }.getOrNull() }
            ?: Typeface.DEFAULT_BOLD
    }

    private fun drawAnimatedFrame(
        bitmap: Bitmap,
        phase: Float,
        template: InstantCardTemplate,
        effect: StatusAnimationEffect,
        language: IndianLanguage,
        typeface: Typeface,
        title: String,
        message: String,
        senderName: String,
        panchangStamp: String,
        backgroundBitmap: Bitmap?
    ) {
        val w = bitmap.width.toFloat()
        val h = bitmap.height.toFloat()
        val canvas = Canvas(bitmap)
        val angleRad = phase * 2.0 * PI

        // 1. Base Gradient or scaled Artwork
        if (backgroundBitmap != null) {
            val scale = maxOf(w / backgroundBitmap.width, h / backgroundBitmap.height)
            val sw = backgroundBitmap.width * scale
            val sh = backgroundBitmap.height * scale
            val dx = (w - sw) / 2f
            val dy = (h - sh) / 2f
            canvas.drawBitmap(backgroundBitmap, null, RectF(dx, dy, dx + sw, dy + sh), null)
            val scrim = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(0xAA120806.toInt(), 0x881A0E0A.toInt(), 0xCC120806.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w, h, scrim)
        } else {
            val grad = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, w * 0.25f, h,
                    intArrayOf(template.topColorHex, template.midColorHex, template.bottomColorHex),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w, h, grad)
        }

        val textPrimary = if (template.isLightSurface && backgroundBitmap == null) 0xFF2B180C.toInt() else Color.WHITE
        val accent = template.accentHex

        // 2. Shimmering ornamental inner frame
        val shimmerAlpha = (145 + (75 * sin(angleRad)).toInt()).coerceIn(90, 235)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = (accent and 0x00FFFFFF) or (shimmerAlpha shl 24)
        }
        canvas.drawRoundRect(RectF(14f, 14f, w - 14f, h - 14f), 22f, 22f, borderPaint)

        // 3. Animated festive particle effect
        val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (effect) {
            StatusAnimationEffect.GLOWING_DIYAS -> {
                val diyaPositions = listOf(w * 0.22f, w * 0.50f, w * 0.78f)
                val baseY = h * 0.84f
                diyaPositions.forEachIndexed { idx, cx ->
                    val pulse = 0.85f + 0.22f * sin(angleRad + idx * 1.4).toFloat()
                    // Outer halo
                    particlePaint.color = 0x44FFCA28
                    canvas.drawCircle(cx, baseY - 14f, 26f * pulse, particlePaint)
                    // Clay diya bowl
                    particlePaint.color = 0xFFB45309.toInt()
                    canvas.drawArc(RectF(cx - 20f, baseY - 6f, cx + 20f, baseY + 14f), 0f, 180f, true, particlePaint)
                    // Flame
                    particlePaint.color = 0xFFFFEB3B.toInt()
                    canvas.drawOval(RectF(cx - 5f * pulse, baseY - 25f * pulse, cx + 5f * pulse, baseY - 4f), particlePaint)
                }
            }
            StatusAnimationEffect.MARIGOLD_PETALS -> {
                for (i in 0 until 14) {
                    val xBase = ((i * 73) % w.toInt()).toFloat()
                    val t = (phase + i * 0.09f) % 1f
                    val y = t * (h + 40f) - 20f
                    val driftX = xBase + 14f * sin(angleRad + i).toFloat()
                    particlePaint.color = if (i % 2 == 0) 0xCCFFB300.toInt() else 0xCCFF6F61.toInt()
                    canvas.save()
                    canvas.translate(driftX, y)
                    canvas.rotate((t * 360f + i * 30f) % 360f)
                    canvas.drawOval(RectF(-7f, -4f, 7f, 4f), particlePaint)
                    canvas.restore()
                }
            }
            StatusAnimationEffect.COSMIC_NAKSHATRA -> {
                for (i in 0 until 20) {
                    val sx = ((i * 97 + 41) % (w.toInt() - 40)) + 20f
                    val sy = ((i * 131 + 29) % (h.toInt() - 60)) + 30f
                    val tw = 0.45f + 0.55f * (0.5f + 0.5f * sin(angleRad + i * 0.8).toFloat())
                    particlePaint.color = (0x00FFF59D) or ((210 * tw).toInt().coerceIn(50, 220) shl 24)
                    val r = 3.5f * tw + 1.5f
                    canvas.drawCircle(sx, sy, r, particlePaint)
                }
            }
        }

        // 4. Panchang Stamp Pill at Top
        val dirHeuristic = if (language.isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.FIRSTSTRONG_LTR
        if (panchangStamp.isNotBlank()) {
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x55000000
            }
            val pillRect = RectF(26f, 28f, w - 26f, 64f)
            canvas.drawRoundRect(pillRect, 18f, 18f, pillPaint)

            val stampPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.typeface = typeface
                color = accent
                textSize = 13f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(panchangStamp.take(46), w / 2f, 51f, stampPaint)
        }

        // 5. Title & Greeting Body with gentle float motion
        val floatOffset = 4f * sin(angleRad).toFloat()
        val contentWidth = (w - 64f).toInt().coerceAtLeast(100)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            color = accent
            textSize = if (w < 400) 26f else 28f
            isFakeBoldText = true
        }
        val titleLayout = StaticLayout.Builder
            .obtain(title.ifBlank { "Shubh Utsav" }, 0, title.ifBlank { "Shubh Utsav" }.length, titlePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(dirHeuristic)
            .setMaxLines(3)
            .build()

        val msgText = message.ifBlank { "Wishing peace, joy, and auspicious blessings." }
        val msgPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            color = textPrimary
            textSize = if (w < 400) 17f else 18f
        }
        val msgLayout = StaticLayout.Builder
            .obtain(msgText, 0, msgText.length, msgPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(dirHeuristic)
            .setLineSpacing(4f, 1.15f)
            .setMaxLines(7)
            .build()

        val totalBlockH = titleLayout.height + 16f + msgLayout.height
        val startY = ((h - totalBlockH) / 2f - 24f + floatOffset).coerceAtLeast(80f)

        canvas.save()
        canvas.translate(32f, startY)
        titleLayout.draw(canvas)
        canvas.translate(0f, titleLayout.height + 16f)
        msgLayout.draw(canvas)
        canvas.restore()

        // 6. Sender signature
        if (senderName.isNotBlank()) {
            val senderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.typeface = typeface
                color = accent
                textSize = 15f
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
            }
            canvas.drawText("— $senderName", w / 2f, h * 0.75f, senderPaint)
        }
    }

    private fun saveGifToMediaStore(context: Context, fileName: String, bytes: ByteArray) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/gif")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/BharatCalendar")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Could not create MediaStore entry for animated status")
        resolver.openOutputStream(uri)?.use { it.write(bytes) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
    }
}

/**
 * Compact, dependency-free GIF89a LZW encoder using a fixed 256-entry RGB+Gold quantized palette
 * (6x6x6 color cube = 216 colors + 40 warm festive shades) for fast mobile frame encoding.
 */
internal class FastGif89aEncoder(
    private val width: Int,
    private val height: Int,
    private val delayCs: Int,
    private val out: OutputStream
) {
    private val pixels = IntArray(width * height)
    private val colorIndices = ByteArray(width * height)

    fun writeHeader() {
        // Header + Logical Screen Descriptor
        out.write("GIF89a".toByteArray(Charsets.US_ASCII))
        writeShort(width)
        writeShort(height)
        out.write(0xF7) // Global Color Table Flag=1, Color Res=7, Sort=0, Size=7 (256 colors)
        out.write(0)    // Background Color Index
        out.write(0)    // Pixel Aspect Ratio

        // Global Color Table (256 entries * 3 bytes): 216 (6x6x6 cube) + 40 warm grayscale/gold ramps
        for (r in 0..5) {
            for (g in 0..5) {
                for (b in 0..5) {
                    out.write(r * 51)
                    out.write(g * 51)
                    out.write(b * 51)
                }
            }
        }
        for (i in 0 until 40) {
            val v = (i * 255) / 39
            out.write(v)
            out.write((v * 220) / 255)
            out.write((v * 150) / 255)
        }

        // Netscape 2.0 Application Extension (infinite loop)
        out.write(0x21)
        out.write(0xFF)
        out.write(11)
        out.write("NETSCAPE2.0".toByteArray(Charsets.US_ASCII))
        out.write(3)
        out.write(1)
        writeShort(0) // 0 = loop forever
        out.write(0)
    }

    fun writeFrame(bitmap: Bitmap) {
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            val qr = (r * 5 + 127) / 255
            val qg = (g * 5 + 127) / 255
            val qb = (b * 5 + 127) / 255
            colorIndices[i] = (qr * 36 + qg * 6 + qb).toByte()
        }

        // Graphic Control Extension
        out.write(0x21)
        out.write(0xF9)
        out.write(4)
        out.write(0x04) // disposal=1 (do not dispose)
        writeShort(delayCs)
        out.write(0) // transparent index
        out.write(0)

        // Image Descriptor
        out.write(0x2C)
        writeShort(0)
        writeShort(0)
        writeShort(width)
        writeShort(height)
        out.write(0) // no local color table

        writeLzwImageData()
    }

    fun finish() {
        out.write(0x3B) // GIF Trailer
        out.flush()
    }

    private fun writeLzwImageData() {
        val minCodeSize = 8
        out.write(minCodeSize)

        val clearCode = 1 shl minCodeSize // 256
        val eofCode = clearCode + 1       // 257

        val block = ByteArray(256)
        var blockPos = 0
        var bitBuf = 0
        var bitCount = 0

        fun flushBlock() {
            if (blockPos > 0) {
                out.write(blockPos)
                out.write(block, 0, blockPos)
                blockPos = 0
            }
        }

        fun emitCode(code: Int, codeSize: Int) {
            bitBuf = bitBuf or (code shl bitCount)
            bitCount += codeSize
            while (bitCount >= 8) {
                block[blockPos++] = (bitBuf and 0xFF).toByte()
                if (blockPos == 255) flushBlock()
                bitBuf = bitBuf ushr 8
                bitCount -= 8
            }
        }

        // Fast uncompressed/short-run LZW with periodic clear codes for deterministic O(N) speed
        var currentCodeSize = minCodeSize + 1
        var nextCode = eofCode + 1
        val maxTable = 4096

        val hashTable = IntArray(5003) { -1 }
        val codeTable = IntArray(5003)

        fun resetDictionary() {
            hashTable.fill(-1)
            nextCode = eofCode + 1
            currentCodeSize = minCodeSize + 1
        }

        emitCode(clearCode, currentCodeSize)
        resetDictionary()

        var prefix = colorIndices[0].toInt() and 0xFF
        for (i in 1 until colorIndices.size) {
            val k = colorIndices[i].toInt() and 0xFF
            val key = (prefix shl 8) or k
            var slot = ((prefix shl 4) xor k) % 5003
            if (slot < 0) slot += 5003

            var found = false
            while (hashTable[slot] != -1) {
                if (hashTable[slot] == key) {
                    prefix = codeTable[slot]
                    found = true
                    break
                }
                slot = (slot + 1) % 5003
            }

            if (!found) {
                emitCode(prefix, currentCodeSize)
                if (nextCode < maxTable) {
                    hashTable[slot] = key
                    codeTable[slot] = nextCode++
                    if (nextCode > (1 shl currentCodeSize) && currentCodeSize < 12) {
                        currentCodeSize++
                    }
                } else {
                    emitCode(clearCode, currentCodeSize)
                    resetDictionary()
                }
                prefix = k
            }
        }

        emitCode(prefix, currentCodeSize)
        emitCode(eofCode, currentCodeSize)
        if (bitCount > 0) {
            block[blockPos++] = (bitBuf and 0xFF).toByte()
        }
        flushBlock()
        out.write(0) // Block terminator
    }

    private fun writeShort(value: Int) {
        out.write(value and 0xFF)
        out.write((value ushr 8) and 0xFF)
    }
}
