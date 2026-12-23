package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiKundliCompatibilityReport
import com.example.data.holidays.IndianState
import com.example.data.panchang.ComprehensiveVedicCompatibilityReport
import com.example.localization.IndianLanguage
import com.example.viewmodel.KundliAiUiState

private val KUNDLI_FOCUS_SUGGESTIONS = listOf(
    "Vivah timing & Muhurat",
    "Dosha & Parihara",
    "Family & career",
    "Daily remedies"
)

/**
 * Focused Gemini AI Jyotish commentary panel for the AI Jyotish tab of [KundliMatchingScreen].
 * Deliberately avoids duplicating partner cards, relationship chips, or the 36-Guna gauge
 * already presented in the hero card above it.
 */
@Composable
fun KundliAiCommentaryPanel(
    report: ComprehensiveVedicCompatibilityReport,
    focusQuestion: String,
    aiUiState: KundliAiUiState,
    language: IndianLanguage,
    selectedState: IndianState,
    onFocusQuestionChange: (String) -> Unit,
    onAnalyzeComprehensive: (ComprehensiveVedicCompatibilityReport) -> Unit,
    onSaveCurrentMatch: () -> Unit,
    onExportPdf: () -> Unit,
    onAskFollowUpInPandit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isBusy = aiUiState is KundliAiUiState.Loading || aiUiState is KundliAiUiState.Streaming

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("kundli_ai_commentary_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Gemini Jyotish AI Commentary",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Jyotish Commentary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Reads 36-Guna, 10-Porutham, Manglik, Lagna & Dasha in ${language.nativeName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Grounding context badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AiContextPill("${report.ashtakoota.formattedGunaScore()} Gunas")
                AiContextPill("${report.dashakoota.matchedCount}/${report.dashakoota.totalCount} Porutham")
                AiContextPill(
                    if (report.manglikReport.isCompatible) "Manglik OK" else "Manglik Caution"
                )
                if (report.partner1BirthChart != null || report.partner2BirthChart != null) {
                    AiContextPill("Lagna Included")
                }
                if (report.partner1Dasha != null || report.partner2Dasha != null) {
                    AiContextPill("Mahadasha Timing")
                }
                AiContextPill("${report.partner1Element.sanskritName} × ${report.partner2Element.sanskritName}")
            }

            // Quick focus chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                KUNDLI_FOCUS_SUGGESTIONS.forEach { suggestion ->
                    val isSelected = focusQuestion.trim().equals(suggestion, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onFocusQuestionChange(suggestion) },
                        label = { Text(suggestion, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("kundli_ai_focus_${suggestion.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                    )
                }
            }

            // Custom focus question field
            OutlinedTextField(
                value = focusQuestion,
                onValueChange = onFocusQuestionChange,
                label = { Text("Focus question (optional)") },
                placeholder = { Text("e.g., Auspicious Vivah months, Dosha cancellations, or career balance…") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kundli_ai_focus_input")
            )

            // Primary generate / refresh CTA
            Button(
                onClick = { onAnalyzeComprehensive(report) },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("run_ai_kundli_commentary_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Generating Vedic Commentary…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = if (aiUiState is KundliAiUiState.Success) {
                            Icons.Rounded.Refresh
                        } else {
                            Icons.Rounded.AutoAwesome
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (aiUiState is KundliAiUiState.Success) {
                            "Regenerate AI Jyotish Reading"
                        } else {
                            "Generate AI Jyotish Commentary"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // State rendering
            when (aiUiState) {
                KundliAiUiState.Idle -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Tap Generate to interpret the full Ashtakoota, 10-Porutham, Manglik Bhanga, Lagna, Panch-Tattva, and Vimshottari Mahadasha charts for ${report.ashtakoota.partner1.displayName} & ${report.ashtakoota.partner2.displayName} (${selectedState.displayName} tradition).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                KundliAiUiState.Loading -> {
                    StreamingProgressCard(
                        phaseLabel = "Preparing Vedic chart synthesis…",
                        charsReceived = 0,
                        subtitle = "${report.ashtakoota.partner1.rashi.sanskritName} × ${report.ashtakoota.partner2.rashi.sanskritName} · ${selectedState.displayName}"
                    )
                }

                is KundliAiUiState.Streaming -> {
                    StreamingProgressCard(
                        phaseLabel = aiUiState.phaseLabel,
                        charsReceived = aiUiState.charsReceived,
                        subtitle = "Streaming structured Jyotish commentary in ${language.nativeName}…"
                    )
                }

                is KundliAiUiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kundli_ai_commentary_error")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = "Error",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "Unable to complete AI reading",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Text(
                                text = aiUiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            OutlinedButton(
                                onClick = { onAnalyzeComprehensive(report) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("kundli_ai_retry_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Retry")
                            }
                        }
                    }
                }

                is KundliAiUiState.Success -> {
                    AiCommentarySuccessContent(
                        report = report,
                        aiReport = aiUiState.report,
                        onSaveCurrentMatch = onSaveCurrentMatch,
                        onExportPdf = onExportPdf,
                        onShare = {
                            val shareText = buildComprehensiveShareText(report, aiUiState.report)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_SUBJECT,
                                    "Kundali Milan AI Reading: ${report.ashtakoota.formattedGunaScore()}"
                                )
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "Share AI Kundali Milan Reading"))
                            }
                        },
                        onAskFollowUpInPandit = {
                            val c1 = report.ashtakoota.partner1
                            val c2 = report.ashtakoota.partner2
                            val followUp = "Based on Kundali Milan between ${c1.displayName} (${c1.rashi.sanskritName}, ${c1.nakshatraName}) and ${c2.displayName} (${c2.rashi.sanskritName}, ${c2.nakshatraName}) scoring ${report.ashtakoota.formattedGunaScore()} Gunas and ${report.dashakoota.matchedCount}/${report.dashakoota.totalCount} Porutham with Manglik status '${report.manglikReport.verdictLabel}', share practical guidance for ${focusQuestion.ifBlank { "a harmonious Vivah and shared prosperity" }}."
                            onAskFollowUpInPandit(followUp)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AiContextPill(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun StreamingProgressCard(
    phaseLabel: String,
    charsReceived: Int,
    subtitle: String
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kundli_ai_streaming_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = phaseLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (charsReceived > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${charsReceived} chars",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun AiCommentarySuccessContent(
    report: ComprehensiveVedicCompatibilityReport,
    aiReport: AiKundliCompatibilityReport,
    onSaveCurrentMatch: () -> Unit,
    onExportPdf: () -> Unit,
    onShare: () -> Unit,
    onAskFollowUpInPandit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kundli_ai_success_content"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Verdict headline & executive summary
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = aiReport.overallVerdictHeadline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = aiReport.executiveSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 4 Compatibility dimension bars
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Relationship Harmony Dimensions",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                DimensionMeterRow("Emotional Chemistry", aiReport.emotionalChemistryScore, aiReport.emotionalInsight)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                DimensionMeterRow("Communication & Mindset", aiReport.communicationScore, aiReport.communicationInsight)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                DimensionMeterRow("Long-Term Harmony", aiReport.longTermHarmonyScore, aiReport.longTermHarmonyInsight)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                DimensionMeterRow("Family & Prosperity", aiReport.financialFamilyScore, aiReport.financialFamilyInsight)
            }
        }

        // Key Strengths & Growth Areas
        if (aiReport.keyStrengths.isNotEmpty()) {
            AiBulletSectionCard(
                title = "Key Strengths",
                icon = Icons.Rounded.CheckCircle,
                items = aiReport.keyStrengths,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                iconTint = MaterialTheme.colorScheme.tertiary
            )
        }
        if (aiReport.growthAreasAndChallenges.isNotEmpty()) {
            AiBulletSectionCard(
                title = "Growth Areas & Mindfulness",
                icon = Icons.Rounded.Lightbulb,
                items = aiReport.growthAreasAndChallenges,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                iconTint = MaterialTheme.colorScheme.secondary
            )
        }

        // Dosha & Parihara Analysis
        if (aiReport.doshaAnalysis.isNotBlank()) {
            AiTextSectionCard(
                title = "Dosha & Parihara Analysis",
                icon = Icons.Rounded.Shield,
                body = aiReport.doshaAnalysis
            )
        }

        // Dasha & Planetary Timing
        if (aiReport.dashaTimingInsight.isNotBlank()) {
            AiTextSectionCard(
                title = "Dasha & Planetary Timing",
                icon = Icons.Rounded.Schedule,
                body = aiReport.dashaTimingInsight
            )
        }

        // Remedies & Vrats
        if (aiReport.traditionalRemediesAndVrats.isNotEmpty()) {
            AiBulletSectionCard(
                title = "Traditional Remedies & Vrats",
                icon = Icons.Rounded.Spa,
                items = aiReport.traditionalRemediesAndVrats,
                containerColor = MaterialTheme.colorScheme.surface,
                iconTint = MaterialTheme.colorScheme.primary
            )
        }

        // Muhurat Guidance
        if (aiReport.recommendedVivahMuhuratGuidance.isNotBlank()) {
            AiTextSectionCard(
                title = "Auspicious Vivah & Muhurat Guidance",
                icon = Icons.Rounded.EventAvailable,
                body = aiReport.recommendedVivahMuhuratGuidance
            )
        }

        // Quick Actions Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onSaveCurrentMatch,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("ai_commentary_save_match_button")
            ) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save match", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Match")
            }
            OutlinedButton(
                onClick = onAskFollowUpInPandit,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("ai_commentary_ask_pandit_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "Ask AI Pandit", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ask AI Pandit")
            }
            OutlinedButton(
                onClick = onShare,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("ai_commentary_share_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "Share AI reading", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share")
            }
            OutlinedButton(
                onClick = onExportPdf,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("ai_commentary_pdf_button")
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export PDF report", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("PDF")
            }
        }
        Text(
            text = "Match: ${report.ashtakoota.partner1.displayName} × ${report.ashtakoota.partner2.displayName} · Guidance is for cultural & spiritual reflection.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DimensionMeterRow(
    label: String,
    score: Int,
    insight: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$score%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            strokeCap = StrokeCap.Round
        )
        if (insight.isNotBlank()) {
            Text(
                text = insight,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AiTextSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    body: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AiBulletSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    items: List<String>,
    containerColor: androidx.compose.ui.graphics.Color,
    iconTint: androidx.compose.ui.graphics.Color
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            items.forEach { item ->
                Text(
                    text = "• $item",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun buildComprehensiveShareText(
    report: ComprehensiveVedicCompatibilityReport,
    ai: AiKundliCompatibilityReport
): String = buildString {
    val c1 = report.ashtakoota.partner1
    val c2 = report.ashtakoota.partner2
    appendLine("Kundali Milan — AI Jyotish Compatibility Reading")
    appendLine("${c1.displayName} (${c1.rashi.sanskritName}, ${c1.nakshatraName}) × ${c2.displayName} (${c2.rashi.sanskritName}, ${c2.nakshatraName})")
    appendLine("Ashtakoota: ${report.ashtakoota.formattedGunaScore()} | 10-Porutham: ${report.dashakoota.matchedCount}/${report.dashakoota.totalCount} | Manglik: ${report.manglikReport.verdictLabel}")
    appendLine()
    appendLine(ai.overallVerdictHeadline)
    appendLine(ai.executiveSummary)
    appendLine()
    appendLine("Emotional: ${ai.emotionalChemistryScore}% | Communication: ${ai.communicationScore}% | Harmony: ${ai.longTermHarmonyScore}% | Family/Prosperity: ${ai.financialFamilyScore}%")
    if (ai.keyStrengths.isNotEmpty()) {
        appendLine("\nStrengths:\n${ai.keyStrengths.joinToString("\n") { "• $it" }}")
    }
    if (ai.growthAreasAndChallenges.isNotEmpty()) {
        appendLine("\nGrowth Areas:\n${ai.growthAreasAndChallenges.joinToString("\n") { "• $it" }}")
    }
    if (ai.doshaAnalysis.isNotBlank()) {
        appendLine("\nDosha & Parihara: ${ai.doshaAnalysis}")
    }
    if (ai.dashaTimingInsight.isNotBlank()) {
        appendLine("\nDasha & Timing: ${ai.dashaTimingInsight}")
    }
    if (ai.traditionalRemediesAndVrats.isNotEmpty()) {
        appendLine("\nRemedies:\n${ai.traditionalRemediesAndVrats.joinToString("\n") { "• $it" }}")
    }
    if (ai.recommendedVivahMuhuratGuidance.isNotBlank()) {
        appendLine("\nMuhurat Guidance: ${ai.recommendedVivahMuhuratGuidance}")
    }
}
