package com.example.data.panchang

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.localization.IndianLanguage
import java.io.File
import java.io.FileOutputStream

data class PdfReportSection(
    val heading: String,
    val rows: List<String>
)

data class PdfDocumentPlan(
    val fileName: String,
    val title: String,
    val subtitle: String,
    val sections: List<PdfReportSection>,
    val footerNote: String
)

/**
 * Pure-Android offline A4 PDF report generator & FileProvider share helper for:
 * 1. Daily Vedic Panchang, Choghadiya & Personal Day Score Report
 * 2. Full 36-Guna Ashtakoota, 10-Factor Dashakoota & Manglik Kundli Compatibility Report
 */
object PanchangAndKundliPdfExporter {

    private const val PAGE_WIDTH_PT = 595
    private const val PAGE_HEIGHT_PT = 842
    private const val MARGIN_PT = 36f
    private const val HEADER_BAND_HEIGHT_PT = 92f

    fun buildDailyPanchangPlan(
        panchang: PanchangInfo,
        choghadiyaSlots: List<ChoghadiyaSlot>,
        personalScore: PersonalizedDayScoreReport?,
        dailySankalp: DailySankalpResult?,
        language: IndianLanguage,
        state: IndianState,
        almanacName: String
    ): PdfDocumentPlan {
        val varaLine = listOfNotNull(
            panchang.varaName.takeIf { it.isNotBlank() },
            panchang.varaLordName.takeIf { it.isNotBlank() }?.let { "Lord: $it" }
        ).joinToString(" · ").ifBlank { panchang.locationLabel }
        val panchangRows = listOf(
            "Date: ${panchang.dateIso} · Weekday: $varaLine",
            "Hindu Masa & Paksha: ${panchang.hinduMasaName} · ${panchang.pakshaName}",
            "Vikram Samvat ${panchang.vikramSamvat} · Saka Samvat ${panchang.sakaSamvat}",
            "Tithi: ${panchang.tithiName} (ends ${panchang.tithiEndTimeIst})",
            "Nakshatra: ${panchang.nakshatraName} (Pada ${panchang.nakshatraPada}, ends ${panchang.nakshatraEndTimeIst})",
            "Yoga: ${panchang.yogaName} · Karana: ${panchang.karanaName}",
            "Sunrise / Sunset: ${panchang.sunriseTime} / ${panchang.sunsetTime}",
            "Abhijit Muhurat: ${panchang.abhijitMuhurat} · Rahu Kaal: ${panchang.rahuKaal}"
        )

        val choghadiyaRows = if (choghadiyaSlots.isNotEmpty()) {
            choghadiyaSlots.take(16).map { slot ->
                val part = if (slot.isDaytime) "Day" else "Night"
                val tag = if (slot.nature.isAuspicious) "SHUBH" else "AVOID"
                "[$part] ${slot.name} (${slot.timeWindowLabel}) — $tag · Hora: ${slot.horaPlanet}"
            }
        } else {
            listOf("Choghadiya timeline computed for sunrise ${panchang.sunriseTime} and sunset ${panchang.sunsetTime}.")
        }

        val sections = buildList {
            add(PdfReportSection("1. Core Vedic Panchang (${language.nativeName})", panchangRows))
            if (personalScore != null) {
                add(
                    PdfReportSection(
                        "2. Personalized Tarabala, Chandrabala & Dosha Overlay",
                        listOf(
                            "Janma Rashi: ${personalScore.userRashi.sanskritName} · Janma Nakshatra: ${personalScore.userNakshatraName}",
                            "Personal Day Score: ${personalScore.score}/100 (${personalScore.verdict.label})",
                            "Tarabala: ${personalScore.tarabalaName} · Chandrabala: ${personalScore.chandrabalaHouse}th house",
                            "Panchak: ${personalScore.panchak.panchakType} (${personalScore.panchak.severityLabel})",
                            "Bhadra: ${personalScore.bhadra.lokaName}",
                            personalScore.summaryGuidance
                        )
                    )
                )
            }
            add(PdfReportSection("3. Day & Night Choghadiya Schedule", choghadiyaRows))
            if (dailySankalp != null) {
                add(
                    PdfReportSection(
                        "4. Daily Puja Sankalp Mantra",
                        listOf(
                            dailySankalp.sanskritSankalp,
                            dailySankalp.readableSummary
                        )
                    )
                )
            }
        }

        return PdfDocumentPlan(
            fileName = "Bharat_Panchang_${panchang.dateIso}_${state.code}.pdf",
            title = "Bharat Calendar · Vedic Panchang Report",
            subtitle = "$almanacName · ${state.displayName} (${panchang.locationLabel}) · ${language.nativeName}",
            sections = sections,
            footerNote = "Generated offline by Bharat Calendar · Sidereal Lahiri Panchang"
        )
    }

    fun buildKundliMatchPlan(
        report: ComprehensiveVedicCompatibilityReport,
        relationType: CompatibilityRelationType,
        aiSummary: String? = null,
        language: IndianLanguage
    ): PdfDocumentPlan {
        val c1 = report.ashtakoota.partner1
        val c2 = report.ashtakoota.partner2

        val coupleRows = listOf(
            "Relation Mode: ${relationType.label} · Report Language: ${language.nativeName}",
            "Partner 1 (Vadhu): ${c1.displayName} — ${c1.rashi.sanskritName} (${c1.nakshatraName}, Pada ${c1.nakshatraPada}) · Element: ${report.partner1Element.sanskritName}",
            "Partner 2 (Vara): ${c2.displayName} — ${c2.rashi.sanskritName} (${c2.nakshatraName}, Pada ${c2.nakshatraPada}) · Element: ${report.partner2Element.sanskritName}",
            "Composite Verdict: ${report.compositeVerdictHeadline}",
            "North Indian 36-Guna Ashtakoota: ${report.ashtakoota.formattedGunaScore()} — ${report.ashtakoota.verdict.label}",
            "South Indian 10-Porutham Dashakoota: ${report.dashakoota.matchedCount}/${report.dashakoota.totalCount} (${report.dashakoota.verdictLabel})",
            "Manglik / Kuja Dosha Analysis: ${report.manglikReport.verdictLabel}"
        )

        val axesRows = report.dimensions.map { dim ->
            "${dim.label}: ${dim.scorePercent}% — ${dim.insight}"
        }

        val kootaRows = report.ashtakoota.kootas.mapIndexed { idx, k ->
            val pts = if (k.earnedPoints % 1.0 == 0.0) k.earnedPoints.toInt().toString() else "%.1f".format(k.earnedPoints)
            "${idx + 1}. ${k.name} (${k.sanskritTitle}): $pts / ${k.maxPoints.toInt()} · ${k.partner1Attribute} × ${k.partner2Attribute} — ${k.briefExplanation}"
        }

        val poruthamRows = report.dashakoota.factors.map { f ->
            "${f.name}: ${f.status.label} — ${f.explanation}"
        }

        val sections = buildList {
            add(PdfReportSection("1. Couple Vedic Profiles & Verdict", coupleRows))
            add(PdfReportSection("2. 5-Axis Compatibility Scores", axesRows))
            add(PdfReportSection("3. Ashtakoota 8-Koota Detailed Breakdown (36 Gunas)", kootaRows))
            add(PdfReportSection("4. Dashakoota 10-Porutham Checks", poruthamRows))
            if (!aiSummary.isNullOrBlank()) {
                add(
                    PdfReportSection(
                        "5. Jyotish Advisory Note",
                        aiSummary.lines().map { it.trim() }.filter { it.isNotBlank() }.take(18)
                    )
                )
            }
        }

        val cleanP1 = c1.displayName.replace(Regex("[^A-Za-z0-9]"), "_").take(14).ifBlank { "Partner1" }
        val cleanP2 = c2.displayName.replace(Regex("[^A-Za-z0-9]"), "_").take(14).ifBlank { "Partner2" }

        return PdfDocumentPlan(
            fileName = "Bharat_Kundli_Match_${cleanP1}_${cleanP2}.pdf",
            title = "Vedic Kundli & Horoscope Compatibility Report",
            subtitle = "${c1.displayName} (${c1.rashi.sanskritName}) × ${c2.displayName} (${c2.rashi.sanskritName}) · ${report.ashtakoota.formattedGunaScore()}",
            sections = sections,
            footerNote = "Generated offline by Bharat Calendar · 36-Guna Ashtakoota & 10-Porutham Engine"
        )
    }

    fun exportAndShareDailyPanchangPdf(
        context: Context,
        panchang: PanchangInfo,
        choghadiyaSlots: List<ChoghadiyaSlot>,
        personalScore: PersonalizedDayScoreReport?,
        dailySankalp: DailySankalpResult?,
        language: IndianLanguage,
        state: IndianState,
        almanacName: String
    ): Result<String> {
        val plan = buildDailyPanchangPlan(
            panchang = panchang,
            choghadiyaSlots = choghadiyaSlots,
            personalScore = personalScore,
            dailySankalp = dailySankalp,
            language = language,
            state = state,
            almanacName = almanacName
        )
        return renderAndSharePdf(context, plan, language.code, "Share Panchang PDF Report")
    }

    fun exportAndShareKundliMatchPdf(
        context: Context,
        report: ComprehensiveVedicCompatibilityReport,
        relationType: CompatibilityRelationType,
        aiSummary: String? = null,
        language: IndianLanguage
    ): Result<String> {
        val plan = buildKundliMatchPlan(
            report = report,
            relationType = relationType,
            aiSummary = aiSummary,
            language = language
        )
        return renderAndSharePdf(context, plan, language.code, "Share Kundli Matching PDF Report")
    }

    private fun resolvePdfTypeface(context: Context, languageCode: String): Typeface {
        val resId = when (languageCode.lowercase()) {
            "hi", "mr", "sa", "ne", "kok", "mai", "doi" -> R.font.noto_sans_devanagari
            "bn", "as" -> R.font.noto_sans_bengali
            "gu" -> R.font.noto_sans_gujarati
            "ta" -> R.font.noto_sans_tamil
            "te" -> R.font.noto_sans_telugu
            "kn" -> R.font.noto_sans_kannada
            else -> R.font.plus_jakarta_sans
        }
        return runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull() ?: Typeface.DEFAULT
    }

    private fun renderAndSharePdf(
        context: Context,
        plan: PdfDocumentPlan,
        languageCode: String,
        chooserTitle: String
    ): Result<String> = runCatching {
        val doc = PdfDocument()
        val typeface = resolvePdfTypeface(context, languageCode)
        val contentWidth = (PAGE_WIDTH_PT - MARGIN_PT * 2f).toInt()

        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF7C2D12.toInt() }
        val accentLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD97706.toInt()
            strokeWidth = 2f
        }
        val sectionBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFDF6EE.toInt() }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 17f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFEDD5.toInt()
            textSize = 10.5f
            this.typeface = typeface
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF9A3412.toInt()
            textSize = 12f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1F2937.toInt()
            textSize = 10f
            this.typeface = typeface
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF6B7280.toInt()
            textSize = 8.5f
            this.typeface = typeface
        }

        var pageNumber = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH_PT, PAGE_HEIGHT_PT, pageNumber).create())
        var canvas = page.canvas

        fun drawPageHeader(targetCanvas: Canvas, isContinuation: Boolean) {
            targetCanvas.drawRect(0f, 0f, PAGE_WIDTH_PT.toFloat(), HEADER_BAND_HEIGHT_PT, headerBgPaint)
            targetCanvas.drawLine(0f, HEADER_BAND_HEIGHT_PT, PAGE_WIDTH_PT.toFloat(), HEADER_BAND_HEIGHT_PT, accentLinePaint)
            val headingText = if (isContinuation) "${plan.title} (cont.)" else plan.title
            targetCanvas.drawText(headingText, MARGIN_PT, 40f, titlePaint)
            val subLayout = StaticLayout.Builder
                .obtain(plan.subtitle, 0, plan.subtitle.length, subtitlePaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build()
            targetCanvas.save()
            targetCanvas.translate(MARGIN_PT, 50f)
            subLayout.draw(targetCanvas)
            targetCanvas.restore()
        }

        fun drawPageFooter(targetCanvas: Canvas, num: Int) {
            targetCanvas.drawLine(MARGIN_PT, PAGE_HEIGHT_PT - 34f, PAGE_WIDTH_PT - MARGIN_PT, PAGE_HEIGHT_PT - 34f, accentLinePaint)
            targetCanvas.drawText("${plan.footerNote} · Page $num", MARGIN_PT, PAGE_HEIGHT_PT - 18f, footerPaint)
        }

        drawPageHeader(canvas, isContinuation = false)
        var cursorY = HEADER_BAND_HEIGHT_PT + 20f
        val maxContentBottom = PAGE_HEIGHT_PT - 48f

        fun startNextPage() {
            drawPageFooter(canvas, pageNumber)
            doc.finishPage(page)
            pageNumber += 1
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH_PT, PAGE_HEIGHT_PT, pageNumber).create())
            canvas = page.canvas
            drawPageHeader(canvas, isContinuation = true)
            cursorY = HEADER_BAND_HEIGHT_PT + 20f
        }

        plan.sections.forEach { section ->
            if (cursorY + 34f > maxContentBottom) {
                startNextPage()
            }
            canvas.drawRoundRect(
                MARGIN_PT,
                cursorY - 12f,
                PAGE_WIDTH_PT - MARGIN_PT,
                cursorY + 10f,
                6f,
                6f,
                sectionBgPaint
            )
            canvas.drawText(section.heading, MARGIN_PT + 8f, cursorY + 3f, headingPaint)
            cursorY += 22f

            section.rows.forEach { rowText ->
                val bulletText = "• $rowText"
                val layout = StaticLayout.Builder
                    .obtain(bulletText, 0, bulletText.length, bodyPaint, contentWidth - 12)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1.05f)
                    .build()
                if (cursorY + layout.height > maxContentBottom) {
                    startNextPage()
                }
                canvas.save()
                canvas.translate(MARGIN_PT + 6f, cursorY)
                layout.draw(canvas)
                canvas.restore()
                cursorY += layout.height + 5f
            }
            cursorY += 10f
        }

        drawPageFooter(canvas, pageNumber)
        doc.finishPage(page)

        val dir = File(context.cacheDir, "shared_calendars").apply { mkdirs() }
        val file = File(dir, plan.fileName)
        FileOutputStream(file).use { out ->
            doc.writeTo(out)
        }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_SUBJECT, plan.title)
            putExtra(Intent.EXTRA_TEXT, plan.subtitle)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(shareIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
        "Shared PDF: ${plan.fileName}"
    }
}
