package com.example.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PersonPin
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiKundliCompatibilityReport
import com.example.data.holidays.IndianState
import com.example.data.panchang.AshtakootaKootaScore
import com.example.data.panchang.KundliMilanMatchResult
import com.example.data.panchang.CompatibilityRelationType
import com.example.data.panchang.KundliDoshaCheck
import com.example.data.panchang.KundliMatchVerdict
import com.example.data.panchang.KundliMatchingEngine
import com.example.data.panchang.KundliPartnerProfile
import com.example.data.panchang.ResolvedKundliChart
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguage
import com.example.viewmodel.KundliAiUiState

@Composable
fun AiKundliMatchingCard(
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
    onOpenFullCalculator: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var editingPartnerSlot by remember { mutableStateOf<Int?>(null) }
    var showKootaBreakdown by rememberSaveable { mutableStateOf(true) }

    val matchResult = remember(partner1, partner2, relationType, language.code) {
        KundliMatchingEngine.calculateAshtakootaMatch(
            partner1Profile = partner1,
            partner2Profile = partner2,
            relationType = relationType,
            language = language
        )
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_kundli_matching_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "AI Kundli Matching",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(11.dp)
                            .size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Kundli Matching & Compatibility",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "36-Guna Vedic Ashtakoota Milan + Gemini Jyotish AI (${language.nativeName})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (onOpenFullCalculator != null) {
                OutlinedButton(
                    onClick = onOpenFullCalculator,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_full_kundli_calculator_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Open Full Vedic Calculator (Porutham, Manglik & Dual Charts)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Relationship Type Selector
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
                        modifier = Modifier.testTag("kundli_relation_${type.id}")
                    )
                }
            }

            // Quick Action Row: Use My Kundli + Swap Partners
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onUseMyChartForPartner1,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("kundli_use_my_chart_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonPin,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Use My Rashi (${userRashi.sanskritName})",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onSwapPartners,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("kundli_swap_partners_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Swap partners",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Swap")
                }
            }

            // Dual Partner Chart Summary Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PartnerSummaryTile(
                    slotLabel = "Partner 1",
                    chart = matchResult.partner1,
                    onEditClick = { editingPartnerSlot = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_kundli_partner_1_card")
                )
                PartnerSummaryTile(
                    slotLabel = "Partner 2",
                    chart = matchResult.partner2,
                    onEditClick = { editingPartnerSlot = 2 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_kundli_partner_2_card")
                )
            }

            // 36-Guna Ashtakoota Circular Gauge + Verdict Summary
            AshtakootaHeroScoreBanner(matchResult = matchResult)

            // Dosha & Parihara Status Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                matchResult.doshaChecks.forEach { dosha ->
                    DoshaStatusChip(dosha = dosha)
                }
            }

            // Expandable 8-Koota Ashtakoota Breakdown
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ashtakoota 8-Factor Breakdown (36 Gunas)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = { showKootaBreakdown = !showKootaBreakdown },
                            modifier = Modifier.testTag("toggle_koota_breakdown_button")
                        ) {
                            Text(if (showKootaBreakdown) "Hide" else "Show")
                            Icon(
                                imageVector = if (showKootaBreakdown) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = showKootaBreakdown) {
                        Column(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            matchResult.kootas.forEach { koota ->
                                KootaScoreRow(koota = koota)
                            }
                        }
                    }
                }
            }

            // Optional Focus Question + Gemini AI Trigger Button
            OutlinedTextField(
                value = focusQuestion,
                onValueChange = onFocusQuestionChange,
                label = { Text("Optional Focus Question for Gemini Jyotish AI") },
                placeholder = { Text("e.g., Career synergy, family harmony, or auspicious Vivah months…") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kundli_focus_question_input")
            )

            Button(
                onClick = { onAnalyzeWithGemini(matchResult) },
                enabled = aiUiState !is KundliAiUiState.Loading && aiUiState !is KundliAiUiState.Streaming,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("run_ai_kundli_matching_button")
            ) {
                if (aiUiState is KundliAiUiState.Loading || aiUiState is KundliAiUiState.Streaming) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Consulting Gemini Jyotish AI…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (aiUiState is KundliAiUiState.Success) {
                            "Refresh Gemini Compatibility Reading"
                        } else {
                            "Analyze Compatibility with Gemini AI"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Gemini AI Structured Output States
            when (aiUiState) {
                KundliAiUiState.Idle -> {
                    Text(
                        text = "Tap above to receive an AI-powered Vedic horoscope interpretation in ${language.nativeName} covering emotional chemistry, communication, Dosha Parihara cancellations, traditional remedies, and Vivah Muhurat guidance.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                KundliAiUiState.Loading -> {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kundli_ai_loading_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Column {
                                Text(
                                    text = "Synthesizing 36-Guna Vedic Reading…",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Evaluating ${matchResult.partner1.rashi.sanskritName} × ${matchResult.partner2.rashi.sanskritName} (${matchResult.formattedGunaScore()}) for ${selectedState.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                is KundliAiUiState.Streaming -> {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kundli_ai_loading_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Column {
                                Text(
                                    text = aiUiState.phaseLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Received ${aiUiState.charsReceived} chars · ${selectedState.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                is KundliAiUiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kundli_ai_error_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = aiUiState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            OutlinedButton(
                                onClick = { onAnalyzeWithGemini(matchResult) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("retry_ai_kundli_matching_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Retry Gemini Analysis")
                            }
                        }
                    }
                }

                is KundliAiUiState.Success -> {
                    AiKundliReportView(
                        report = aiUiState.report,
                        matchResult = matchResult,
                        onAskFollowUp = {
                            val prompt =
                                "Based on our Kundli Milan (${matchResult.partner1.displayName}: ${matchResult.partner1.rashi.sanskritName}/${matchResult.partner1.nakshatraName} and ${matchResult.partner2.displayName}: ${matchResult.partner2.rashi.sanskritName}/${matchResult.partner2.nakshatraName}, Ashtakoota score ${matchResult.formattedGunaScore()}), suggest auspicious Vivah Muhurat months and practical Vedic rituals for lasting harmony."
                            onAskFollowUpInPandit(prompt)
                        },
                        onShareReport = {
                            val shareText = buildShareableKundliSummary(matchResult, aiUiState.report)
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Kundli Matching Report (${matchResult.formattedGunaScore()})")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Share Kundli Compatibility Report"))
                            }
                        }
                    )
                }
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
private fun PartnerSummaryTile(
    slotLabel: String,
    chart: ResolvedKundliChart,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onEditClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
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
                    text = slotLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit $slotLabel",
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
                text = "${chart.rashi.nativeSymbol} (${chart.rashi.sanskritName}) · ${chart.nakshatraName} (P${chart.nakshatraPada})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${chart.gana} Gana · ${chart.nadi} Nadi",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = chart.birthSummaryLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AshtakootaHeroScoreBanner(matchResult: KundliMilanMatchResult) {
    val targetSweep = (matchResult.totalEarnedPoints / matchResult.totalMaxPoints).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 650),
        label = "ashtakoota_guna_progress"
    )
    val ringColor = when (matchResult.verdict) {
        KundliMatchVerdict.UTTAM -> MaterialTheme.colorScheme.primary
        KundliMatchVerdict.SHUBH -> MaterialTheme.colorScheme.tertiary
        KundliMatchVerdict.MADHYAM -> MaterialTheme.colorScheme.secondary
        KundliMatchVerdict.NEEDS_REMEDY -> MaterialTheme.colorScheme.error
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ashtakoota_guna_score_banner")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(88.dp)
            ) {
                Canvas(modifier = Modifier.size(88.dp)) {
                    val strokeWidth = 9.dp.toPx()
                    val diameter = minOf(size.width, size.height) - strokeWidth
                    val topLeft = Offset(
                        x = (size.width - diameter) / 2f,
                        y = (size.height - diameter) / 2f
                    )
                    val arcSize = Size(diameter, diameter)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (matchResult.totalEarnedPoints % 1.0 == 0.0) {
                            matchResult.totalEarnedPoints.toInt().toString()
                        } else {
                            "%.1f".format(matchResult.totalEarnedPoints)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "/ 36",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = ringColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${matchResult.verdict.label} · ${matchResult.percentage}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ringColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = matchResult.verdict.badgeSummary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${matchResult.partner1.displayName} (${matchResult.partner1.rashi.sanskritName}) × ${matchResult.partner2.displayName} (${matchResult.partner2.rashi.sanskritName})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DoshaStatusChip(dosha: KundliDoshaCheck) {
    val containerColor = if (dosha.isPresent) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = if (dosha.isPresent) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (dosha.isPresent) Icons.Rounded.WarningAmber else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "${dosha.title}: ${dosha.severityLabel}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun KootaScoreRow(koota: AshtakootaKootaScore) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${koota.name} (${koota.sanskritTitle})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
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
                .height(6.dp),
            strokeCap = StrokeCap.Round
        )
        Text(
            text = "${koota.partner1Attribute} × ${koota.partner2Attribute} — ${koota.briefExplanation}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AiKundliReportView(
    report: AiKundliCompatibilityReport,
    matchResult: KundliMilanMatchResult,
    onAskFollowUp: () -> Unit,
    onShareReport: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kundli_ai_report_card")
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
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Gemini AI Verified Reading",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = report.overallVerdictHeadline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = report.executiveSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider()

            Text(
                text = "Horoscope Compatibility Dimensions",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            DimensionScoreBlock("Emotional Chemistry", report.emotionalChemistryScore, report.emotionalInsight)
            DimensionScoreBlock("Communication & Mindset", report.communicationScore, report.communicationInsight)
            DimensionScoreBlock("Long-Term Harmony", report.longTermHarmonyScore, report.longTermHarmonyInsight)
            DimensionScoreBlock("Financial & Family Synergy", report.financialFamilyScore, report.financialFamilyInsight)

            if (report.keyStrengths.isNotEmpty()) {
                HorizontalDivider()
                Text(
                    text = "Key Strengths",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                report.keyStrengths.forEach { item ->
                    Text(
                        text = "• $item",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (report.growthAreasAndChallenges.isNotEmpty()) {
                Text(
                    text = "Areas for Mutual Mindfulness",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                report.growthAreasAndChallenges.forEach { item ->
                    Text(
                        text = "• $item",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (report.doshaAnalysis.isNotBlank()) {
                HorizontalDivider()
                Text(
                    text = "Dosha & Parihara Analysis",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = report.doshaAnalysis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (report.traditionalRemediesAndVrats.isNotEmpty()) {
                Text(
                    text = "Traditional Remedies & Harmony Practices",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
                report.traditionalRemediesAndVrats.forEach { remedy ->
                    Text(
                        text = "• $remedy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (report.recommendedVivahMuhuratGuidance.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Auspicious Muhurat & Milestone Guidance",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = report.recommendedVivahMuhuratGuidance,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAskFollowUp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("kundli_ask_followup_pandit_button")
                ) {
                    Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ask AI Pandit", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onShareReport,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("kundli_share_report_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Report", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Text(
                text = "Generated by Gemini (${report.modelUsed}) · Ashtakoota ${matchResult.formattedGunaScore()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DimensionScoreBlock(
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
                fontWeight = FontWeight.SemiBold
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

private fun buildShareableKundliSummary(
    match: KundliMilanMatchResult,
    report: AiKundliCompatibilityReport
): String = buildString {
    appendLine("AI Kundli Matching & Compatibility Report")
    appendLine("${match.partner1.displayName} (${match.partner1.rashi.sanskritName}, ${match.partner1.nakshatraName}) × ${match.partner2.displayName} (${match.partner2.rashi.sanskritName}, ${match.partner2.nakshatraName})")
    appendLine("Ashtakoota Score: ${match.formattedGunaScore()} (${match.verdict.label} · ${match.percentage}%)")
    appendLine()
    appendLine(report.overallVerdictHeadline)
    appendLine(report.executiveSummary)
    appendLine()
    appendLine("Emotional: ${report.emotionalChemistryScore}% | Communication: ${report.communicationScore}% | Harmony: ${report.longTermHarmonyScore}% | Family/Finance: ${report.financialFamilyScore}%")
    if (report.doshaAnalysis.isNotBlank()) {
        appendLine()
        appendLine("Dosha Analysis: ${report.doshaAnalysis}")
    }
    if (report.recommendedVivahMuhuratGuidance.isNotBlank()) {
        appendLine()
        appendLine("Muhurat Guidance: ${report.recommendedVivahMuhuratGuidance}")
    }
}
