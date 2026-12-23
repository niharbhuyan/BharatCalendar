package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import android.widget.Toast
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PersonPin
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.IndianState
import com.example.data.panchang.AshtakootaKootaScore
import com.example.data.panchang.CompatibilityRelationType
import com.example.data.panchang.ComprehensiveVedicCompatibilityReport
import com.example.data.panchang.KundliMilanMatchResult
import com.example.data.panchang.KundliPartnerProfile
import com.example.data.panchang.PanchangAndKundliPdfExporter
import com.example.data.panchang.ResolvedKundliChart
import com.example.data.panchang.SavedKundliMatchRecord
import com.example.data.panchang.VedicElement
import com.example.data.panchang.VedicKundliCompatibilityEngine
import com.example.data.panchang.VedicRashi
import com.example.data.panchang.VimshottariDashaSnapshot
import com.example.localization.IndianLanguage
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.viewmodel.KundliAiUiState

private enum class KundliCalculatorSection(val label: String) {
    ASHTAKOOTA("36-Guna"),
    PORUTHAM("10-Porutham"),
    DOSHA_CHARTS("Dosha & Charts"),
    AI_READING("AI Jyotish")
}

@Composable
fun KundliMatchingScreen(
    partner1: KundliPartnerProfile,
    partner2: KundliPartnerProfile,
    relationType: CompatibilityRelationType,
    focusQuestion: String,
    aiUiState: KundliAiUiState,
    language: IndianLanguage,
    selectedState: IndianState,
    userRashi: VedicRashi,
    userNakshatraIndex: Int,
    onUpdatePartner1: (KundliPartnerProfile) -> Unit,
    onUpdatePartner2: (KundliPartnerProfile) -> Unit,
    onSwapPartners: () -> Unit,
    onSelectRelationType: (CompatibilityRelationType) -> Unit,
    onFocusQuestionChange: (String) -> Unit,
    onUseMyChartForPartner1: () -> Unit,
    onAnalyzeWithGemini: (KundliMilanMatchResult) -> Unit,
    onAskFollowUpInPandit: (String) -> Unit,
    savedMatches: List<SavedKundliMatchRecord> = emptyList(),
    onAnalyzeComprehensive: ((ComprehensiveVedicCompatibilityReport) -> Unit)? = null,
    onSaveCurrentMatch: ((ComprehensiveVedicCompatibilityReport, com.example.data.ai.AiKundliCompatibilityReport?) -> Unit)? = null,
    onLoadSavedMatch: ((SavedKundliMatchRecord) -> Unit)? = null,
    onDeleteSavedMatch: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val ultraHd = LocalUltraHd4kConfig.current
    var activeSection by rememberSaveable { mutableStateOf(KundliCalculatorSection.ASHTAKOOTA) }
    var editingPartnerSlot by remember { mutableStateOf<Int?>(null) }

    val report = remember(partner1, partner2, relationType, language.code) {
        VedicKundliCompatibilityEngine.calculateComprehensiveMatch(
            partner1Profile = partner1,
            partner2Profile = partner2,
            relationType = relationType,
            language = language
        )
    }

    val heroGlowPrimary = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    val heroGlowTertiary = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
    val heroSurface = MaterialTheme.colorScheme.surfaceContainerLow

    val exportPdfAction: () -> Unit = {
        val aiSuccess = (aiUiState as? KundliAiUiState.Success)?.report
        val aiNote = aiSuccess?.let { r ->
            buildString {
                appendLine(r.overallVerdictHeadline)
                appendLine(r.executiveSummary)
                if (r.keyStrengths.isNotEmpty()) {
                    appendLine("Strengths: ${r.keyStrengths.joinToString("; ")}")
                }
                if (r.growthAreasAndChallenges.isNotEmpty()) {
                    appendLine("Growth Areas: ${r.growthAreasAndChallenges.joinToString("; ")}")
                }
                if (r.doshaAnalysis.isNotBlank()) {
                    appendLine("Dosha Analysis: ${r.doshaAnalysis}")
                }
                if (r.dashaTimingInsight.isNotBlank()) {
                    appendLine("Dasha & Timing: ${r.dashaTimingInsight}")
                }
                if (r.traditionalRemediesAndVrats.isNotEmpty()) {
                    appendLine("Remedies: ${r.traditionalRemediesAndVrats.joinToString("; ")}")
                }
                if (r.recommendedVivahMuhuratGuidance.isNotBlank()) {
                    appendLine("Muhurat Guidance: ${r.recommendedVivahMuhuratGuidance}")
                }
            }
        }
        val res = PanchangAndKundliPdfExporter.exportAndShareKundliMatchPdf(
            context = context,
            report = report,
            relationType = relationType,
            aiSummary = aiNote,
            language = language
        )
        res.onFailure {
            Toast.makeText(
                context,
                it.localizedMessage ?: "Unable to export Kundli PDF",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("kundli_matching_calculator_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = ultraHd.maxContentWidth),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Atmospheric Hero Calculator Card
            item(key = "hero_header") {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = heroSurface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(heroGlowPrimary, heroGlowTertiary, heroSurface),
                                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                                        radius = size.maxDimension * 0.85f
                                    )
                                )
                            }
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = "Vedic Kundli Matching",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .padding(11.dp)
                                        .size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Vedic Kundli & Horoscope Compatibility",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "36-Guna Ashtakoota · 10-Porutham · Manglik Bhanga · Lahiri Sidereal Charts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Relationship Mode Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompatibilityRelationType.entries.forEach { type ->
                                FilterChip(
                                    selected = relationType == type,
                                    onClick = { onSelectRelationType(type) },
                                    label = { Text(type.label, fontWeight = FontWeight.SemiBold) },
                                    modifier = Modifier.testTag("screen_kundli_relation_${type.id}")
                                )
                            }
                        }

                        // Quick Actions: Use My Chart + Swap + Share Summary + PDF Export
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onUseMyChartForPartner1,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("screen_kundli_use_my_chart")
                            ) {
                                Icon(Icons.Rounded.PersonPin, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "My Rashi (${userRashi.sanskritName})",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = onSwapPartners,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("screen_kundli_swap_button")
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap partners", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Swap")
                            }
                            if (onSaveCurrentMatch != null) {
                                OutlinedButton(
                                    onClick = {
                                        val aiSuccess = (aiUiState as? KundliAiUiState.Success)?.report
                                        onSaveCurrentMatch(report, aiSuccess)
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("screen_kundli_save_button")
                                ) {
                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save match", modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Save")
                                }
                            }
                            OutlinedButton(
                                onClick = exportPdfAction,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("screen_kundli_pdf_button")
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export Kundli compatibility PDF", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("PDF")
                            }
                            OutlinedButton(
                                onClick = {
                                    val summaryText = buildFullVedicShareReport(report)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Vedic Kundli Matching: ${report.ashtakoota.formattedGunaScore()}")
                                        putExtra(Intent.EXTRA_TEXT, summaryText)
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(intent, "Share Vedic Compatibility Report"))
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("screen_kundli_share_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share compatibility report", modifier = Modifier.size(18.dp))
                            }
                        }

                        // Quick Sample Couples for instant Vedic calculation exploration
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Presets:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            VedicKundliCompatibilityEngine.SAMPLE_COUPLE_PRESETS.forEach { preset ->
                                val isPresetActive = partner1.name == preset.partner1.name &&
                                    partner2.name == preset.partner2.name
                                FilterChip(
                                    selected = isPresetActive,
                                    onClick = {
                                        onUpdatePartner1(preset.partner1)
                                        onUpdatePartner2(preset.partner2)
                                    },
                                    label = { Text(preset.label) },
                                    modifier = Modifier.testTag("kundli_preset_${preset.id}")
                                )
                            }
                        }

                        // Saved Matches strip (offline persisted)
                        if (savedMatches.isNotEmpty() && onLoadSavedMatch != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .testTag("kundli_saved_matches_strip"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Saved:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                savedMatches.forEach { saved ->
                                    Surface(
                                        onClick = { onLoadSavedMatch(saved) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("saved_kundli_match_${saved.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(start = 12.dp, end = if (onDeleteSavedMatch != null) 2.dp else 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Column {
                                                Text(
                                                    text = saved.pairTitle(),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    maxLines = 1
                                                )
                                                val aiTag = if (saved.cachedAiReport != null) " · AI" else ""
                                                Text(
                                                    text = "${saved.formattedGunaScore()}$aiTag",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                            if (onDeleteSavedMatch != null) {
                                                IconButton(
                                                    onClick = { onDeleteSavedMatch(saved.id) },
                                                    modifier = Modifier.testTag("delete_saved_kundli_${saved.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Delete saved match ${saved.pairTitle()}",
                                                        modifier = Modifier.size(16.dp),
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Dual Interactive Partner Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VedicPartnerChartCard(
                                roleLabel = "Partner 1 (Vadhu)",
                                chart = report.ashtakoota.partner1,
                                lagnaLabel = report.partner1BirthChart?.lagnaRashiName?.substringBefore(" "),
                                element = report.partner1Element,
                                dasha = report.partner1Dasha,
                                onEdit = { editingPartnerSlot = 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("screen_edit_partner_1")
                            )
                            VedicPartnerChartCard(
                                roleLabel = "Partner 2 (Vara)",
                                chart = report.ashtakoota.partner2,
                                lagnaLabel = report.partner2BirthChart?.lagnaRashiName?.substringBefore(" "),
                                element = report.partner2Element,
                                dasha = report.partner2Dasha,
                                onEdit = { editingPartnerSlot = 2 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("screen_edit_partner_2")
                            )
                        }

                        // Dual Score Gauge + Composite Vedic Verdict
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                VedicDualCompatibilityGauge(
                                    earnedGunas = report.ashtakoota.totalEarnedPoints,
                                    maxGunas = report.ashtakoota.totalMaxPoints,
                                    matchedPoruthams = report.dashakoota.matchedCount,
                                    totalPoruthams = report.dashakoota.totalCount,
                                    verdict = report.ashtakoota.verdict
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = report.compositeVerdictHeadline,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = report.ashtakoota.verdict.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = report.ashtakoota.verdict.badgeSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Manglik: ${report.manglikReport.verdictLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (report.manglikReport.isCompatible) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Section Switcher Segmented Control
            item(key = "section_tabs") {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kundli_calculator_section_tabs")
                ) {
                    KundliCalculatorSection.entries.forEachIndexed { index, section ->
                        SegmentedButton(
                            selected = activeSection == section,
                            onClick = { activeSection = section },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = KundliCalculatorSection.entries.size
                            ),
                            modifier = Modifier.testTag("kundli_tab_${section.name.lowercase()}")
                        ) {
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. Active Section Body
            when (activeSection) {
                KundliCalculatorSection.ASHTAKOOTA -> {
                    item(key = "radar_dimensions") {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Horoscope Compatibility Matrix (5 Vedic Axes)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                HoroscopeCompatibilityRadarChart(dimensions = report.dimensions)
                                HorizontalDivider()
                                report.dimensions.forEach { dim ->
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = dim.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${dim.scorePercent}%",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = dim.insight,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "ashtakoota_8_kootas") {
                        AshtakootaDetailedListCard(kootas = report.ashtakoota.kootas)
                    }

                    item(key = "planetary_synastry") {
                        PlanetarySynastryListCard(synastry = report.planetarySynastry)
                    }
                }

                KundliCalculatorSection.PORUTHAM -> {
                    item(key = "dashakoota_porutham") {
                        DashakootaPoruthamSection(
                            dashakoota = report.dashakoota,
                            partner1Name = report.ashtakoota.partner1.displayName,
                            partner2Name = report.ashtakoota.partner2.displayName
                        )
                    }
                }

                KundliCalculatorSection.DOSHA_CHARTS -> {
                    item(key = "dosha_and_charts") {
                        ManglikDoshaAndChartsSection(
                            report = report,
                            onEditPartner1 = { editingPartnerSlot = 1 },
                            onEditPartner2 = { editingPartnerSlot = 2 }
                        )
                    }
                }

                KundliCalculatorSection.AI_READING -> {
                    item(key = "ai_jyotish_reading") {
                        KundliAiCommentaryPanel(
                            report = report,
                            focusQuestion = focusQuestion,
                            aiUiState = aiUiState,
                            language = language,
                            selectedState = selectedState,
                            onFocusQuestionChange = onFocusQuestionChange,
                            onAnalyzeComprehensive = { fullReport ->
                                if (onAnalyzeComprehensive != null) {
                                    onAnalyzeComprehensive(fullReport)
                                } else {
                                    onAnalyzeWithGemini(fullReport.ashtakoota)
                                }
                            },
                            onSaveCurrentMatch = {
                                val aiSuccess = (aiUiState as? KundliAiUiState.Success)?.report
                                onSaveCurrentMatch?.invoke(report, aiSuccess)
                            },
                            onExportPdf = exportPdfAction,
                            onAskFollowUpInPandit = onAskFollowUpInPandit
                        )
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (editingPartnerSlot == 1) {
        KundliPartnerEditorDialog(
            title = "Edit Partner 1 Birth Chart",
            initialProfile = partner1,
            language = language,
            onDismiss = { editingPartnerSlot = null },
            onSave = { updated ->
                onUpdatePartner1(updated)
                editingPartnerSlot = null
            }
        )
    } else if (editingPartnerSlot == 2) {
        KundliPartnerEditorDialog(
            title = "Edit Partner 2 Birth Chart",
            initialProfile = partner2,
            language = language,
            onDismiss = { editingPartnerSlot = null },
            onSave = { updated ->
                onUpdatePartner2(updated)
                editingPartnerSlot = null
            }
        )
    }
}

@Composable
private fun VedicPartnerChartCard(
    roleLabel: String,
    chart: ResolvedKundliChart,
    lagnaLabel: String?,
    element: VedicElement,
    dasha: VimshottariDashaSnapshot?,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onEdit,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit $roleLabel",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = chart.displayName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${chart.rashi.nativeSymbol} ${chart.rashi.sanskritName} · ${chart.nakshatraName} (P${chart.nakshatraPada})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (lagnaLabel != null) {
                Text(
                    text = "Lagna: $lagnaLabel · ${element.sanskritName} Tattva",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = "${element.sanskritName} (${element.englishName}) · ${chart.gana.substringBefore(" ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (dasha != null) {
                Text(
                    text = "Dasha: ${dasha.currentMahadashaLord.substringBefore(" ")} (${dasha.currentPeriodYears})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = chart.birthSummaryLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AshtakootaDetailedListCard(kootas: List<AshtakootaKootaScore>) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("screen_ashtakoota_breakdown_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "North Indian Ashtakoota Milan (36 Gunas)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "All 8 classical Vedic compatibility factors & attributes",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            kootas.forEachIndexed { index, koota ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}. ${koota.name} (${koota.sanskritTitle})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        val earnedStr = if (koota.earnedPoints % 1.0 == 0.0) {
                            koota.earnedPoints.toInt().toString()
                        } else {
                            "%.1f".format(koota.earnedPoints)
                        }
                        Text(
                            text = "$earnedStr / ${koota.maxPoints.toInt()} · ${koota.statusLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (koota.fraction >= 0.5f) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        )
                    }
                    LinearProgressIndicator(
                        progress = { koota.fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp),
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = "${koota.partner1Attribute}  ×  ${koota.partner2Attribute}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = koota.briefExplanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun buildFullVedicShareReport(report: ComprehensiveVedicCompatibilityReport): String = buildString {
    val c1 = report.ashtakoota.partner1
    val c2 = report.ashtakoota.partner2
    appendLine("Vedic Kundli Matching & Horoscope Compatibility Report")
    appendLine("${c1.displayName} (${c1.rashi.sanskritName}, ${c1.nakshatraName}) × ${c2.displayName} (${c2.rashi.sanskritName}, ${c2.nakshatraName})")
    appendLine("Overall Vedic Score: ${report.compositeVerdictHeadline}")
    appendLine("Ashtakoota Milan: ${report.ashtakoota.formattedGunaScore()} (${report.ashtakoota.verdict.label})")
    appendLine("Dashakoota Porutham: ${report.dashakoota.matchedCount}/${report.dashakoota.totalCount} (${report.dashakoota.verdictLabel})")
    appendLine("Manglik (Kuja) Status: ${report.manglikReport.verdictLabel}")
    appendLine("Panch-Tattva: ${report.partner1Element.sanskritName} × ${report.partner2Element.sanskritName}")
    appendLine()
    appendLine("5-Axis Horoscope Compatibility:")
    report.dimensions.forEach { d ->
        appendLine("• ${d.label}: ${d.scorePercent}%")
    }
    appendLine()
    appendLine("Ashtakoota 8-Koota Breakdown:")
    report.ashtakoota.kootas.forEach { k ->
        val pts = if (k.earnedPoints % 1.0 == 0.0) k.earnedPoints.toInt().toString() else "%.1f".format(k.earnedPoints)
        appendLine("• ${k.name}: $pts/${k.maxPoints.toInt()} (${k.partner1Attribute} × ${k.partner2Attribute})")
    }
}
