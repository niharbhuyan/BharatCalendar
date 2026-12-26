package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.panchang.HoroscopeAutoState
import com.example.data.panchang.HoroscopePeriod
import com.example.data.panchang.RashiElementGroup
import com.example.data.panchang.VedicHoroscopeEngine
import com.example.data.panchang.VedicHoroscopeReport
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguage

@Composable
fun HoroscopeRashifalSection(
    language: IndianLanguage,
    report: VedicHoroscopeReport,
    selectedPeriod: HoroscopePeriod,
    autoState: HoroscopeAutoState,
    onSelectRashi: (Int) -> Unit,
    onSelectPeriod: (HoroscopePeriod) -> Unit,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onRefreshNow: () -> Unit,
    onAskAi: (String) -> Unit
) {
    val context = LocalContext.current
    var elementFilter by rememberSaveable { mutableStateOf(RashiElementGroup.ALL) }

    val dateParts = remember(report.dateIso) {
        val parts = report.dateIso.split("-")
        if (parts.size == 3) {
            Triple(
                parts[0].toIntOrNull() ?: 2026,
                parts[1].toIntOrNull() ?: 1,
                parts[2].toIntOrNull() ?: 1
            )
        } else {
            Triple(2026, 1, 1)
        }
    }

    val allRashisToday = remember(report.dateIso, selectedPeriod, language.code) {
        VedicHoroscopeEngine.computeAllRashis(
            period = selectedPeriod,
            year = dateParts.first,
            monthOneBased = dateParts.second,
            day = dateParts.third,
            language = language
        )
    }

    val filteredRashis = remember(allRashisToday, elementFilter) {
        if (elementFilter == RashiElementGroup.ALL) {
            allRashisToday
        } else {
            allRashisToday.filter { it.elementGroup == elementFilter }
        }
    }

    val liveSnap = autoState.snapshotFor(
        dateIso = report.dateIso,
        rashiIndex = report.rashi.indexZeroBased,
        languageCode = language.code
    )
    val isSyncingThisRashi = autoState.isSyncing &&
        (autoState.syncingRashiIndex == null || autoState.syncingRashiIndex == report.rashi.indexZeroBased)

    val effectiveLuckyColorName = liveSnap?.luckyColorName?.takeIf { it.isNotBlank() } ?: report.luckyColor
    val effectiveLuckyColorHex = liveSnap?.luckyColorHex?.takeIf { it.isNotBlank() } ?: report.luckyColorHex
    val effectiveLuckyColorColor = remember(effectiveLuckyColorHex) {
        parseSwatchColorOrFallback(effectiveLuckyColorHex)
    }
    val effectiveLuckyNumber = liveSnap?.luckyNumber ?: report.luckyNumber
    val effectiveLuckyDirection = liveSnap?.luckyDirection?.takeIf { it.isNotBlank() } ?: report.luckyDirection
    val effectiveLuckyWindow = liveSnap?.luckyTimeWindow?.takeIf { it.isNotBlank() } ?: report.auspiciousWindowIst
    val effectiveHeadline = if (selectedPeriod == HoroscopePeriod.DAILY && liveSnap != null && liveSnap.headline.isNotBlank()) {
        liveSnap.headline
    } else {
        report.headline
    }
    val effectiveOverview = when {
        selectedPeriod == HoroscopePeriod.DAILY && liveSnap != null -> liveSnap.dailyPrediction
        selectedPeriod == HoroscopePeriod.WEEKLY && liveSnap != null && liveSnap.weeklyOutlook.isNotBlank() -> liveSnap.weeklyOutlook
        else -> report.overview
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Auto-Update Control Strip
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("horoscope_auto_update_bar")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "AI Daily Rashifal & Lucky Colors",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = autoState.statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onRefreshNow,
                    enabled = !autoState.isSyncing,
                    modifier = Modifier.testTag("horoscope_refresh_button")
                ) {
                    if (autoState.isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Generate fresh AI prediction",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Switch(
                    checked = autoState.autoUpdateEnabled,
                    onCheckedChange = onToggleAutoUpdate,
                    modifier = Modifier.testTag("horoscope_auto_update_switch")
                )
            }
        }

        // 2. Categorized by Panch-Tattva Element (All 12, Agni, Prithvi, Vayu, Jala)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("horoscope_element_filter_row"),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            RashiElementGroup.entries.forEach { group ->
                val labelText = if (group == RashiElementGroup.ALL) {
                    group.label
                } else {
                    "${group.sanskritLabel} (${group.label})"
                }
                FilterChip(
                    selected = elementFilter == group,
                    onClick = { elementFilter = group },
                    label = { Text(labelText, maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("horoscope_element_${group.name.lowercase()}")
                )
            }
        }

        // 3. Indian Zodiac Sign (Rashi) Cards with Lucky Color Swatch Dot & AI Badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("horoscope_rashi_cards_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filteredRashis.forEach { itemReport ->
                val rashi = itemReport.rashi
                val isSelected = report.rashi == rashi
                val cached = autoState.snapshotFor(
                    dateIso = itemReport.dateIso,
                    rashiIndex = rashi.indexZeroBased,
                    languageCode = language.code
                )
                val dotHex = cached?.luckyColorHex?.takeIf { it.isNotBlank() } ?: itemReport.luckyColorHex
                RashiQuickCard(
                    report = itemReport,
                    isSelected = isSelected,
                    hasAiPrediction = cached != null,
                    luckyDotColor = parseSwatchColorOrFallback(dotHex),
                    onClick = { onSelectRashi(rashi.indexZeroBased) }
                )
            }
        }

        // 4. Period Switcher (Daily / Weekly / Monthly / Yearly)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HoroscopePeriod.entries.forEach { period ->
                FilterChip(
                    selected = selectedPeriod == period,
                    onClick = { onSelectPeriod(period) },
                    label = { Text(period.label) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("horoscope_period_${period.name.lowercase()}")
                )
            }
        }

        // 5. Main Rashi Fortune & AI Prediction Hero Card
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("horoscope_hero_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${report.rashi.nativeSymbol}  ${report.rashi.sanskritName} (${report.rashi.englishName})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${report.odiaRashiName} · ${report.element} · Ruler: ${report.rashi.rulingPlanet}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = report.periodRangeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${report.overallScore}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = "FORTUNE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }

                // Source / Mood Badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (liveSnap != null) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (liveSnap != null) Icons.Rounded.AutoAwesome else Icons.Rounded.NightsStay,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = if (liveSnap != null) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                            Text(
                                text = if (liveSnap != null) "AI Predicted" else "Vedic Transit",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (liveSnap != null) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                    }
                    liveSnap?.moodTag?.takeIf { it.isNotBlank() }?.let { mood ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = mood,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Streaming Progress Banner
                if (isSyncingThisRashi) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("horoscope_ai_streaming_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text(
                                    text = autoState.streamingPhase.ifBlank { "Generating AI Rashifal & lucky color…" },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (autoState.streamingChars > 0) {
                                    Text(
                                        text = "${autoState.streamingChars} chars",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Error Banner on failed manual generation
                val errorText = autoState.lastErrorMessage
                if (!errorText.isNullOrBlank() && !isSyncingThisRashi) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("horoscope_ai_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = errorText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = onRefreshNow,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("horoscope_ai_retry_button")
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }

                Text(
                    text = effectiveHeadline,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = effectiveOverview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Transit Moon: ${report.transitMoonRashi.sanskritName} · ${report.chandraBalaSummary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Active Gochar: ${report.activeGocharNote}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                // Hero Action Row: Generate AI Prediction + Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRefreshNow,
                        enabled = !autoState.isSyncing,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("horoscope_generate_ai_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (liveSnap != null) "Refresh AI" else "Generate AI Reading",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val shareText = buildShareableHoroscopeText(
                                report = report,
                                headline = effectiveHeadline,
                                overview = effectiveOverview,
                                luckyColorName = effectiveLuckyColorName,
                                luckyNumber = effectiveLuckyNumber,
                                luckyDirection = effectiveLuckyDirection,
                                luckyWindow = effectiveLuckyWindow,
                                luckyColorReason = liveSnap?.luckyColorReason.orEmpty()
                            )
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_SUBJECT,
                                    "${report.rashi.sanskritName} (${report.rashi.englishName}) Daily Horoscope"
                                )
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "Share Daily Horoscope"))
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("horoscope_share_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share daily horoscope", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // 6. Visual Lucky Color Swatch & Auspicious Palette Card
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("horoscope_lucky_color_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(effectiveLuckyColorColor)
                            .border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            .testTag("horoscope_lucky_color_swatch")
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "TODAY'S LUCKY COLOR",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = effectiveLuckyColorName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val reasonText = liveSnap?.luckyColorReason?.takeIf { it.isNotBlank() }
                            ?: "Harmonizes with ${report.rashi.rulingPlanet} and ${report.element} energy today."
                        Text(
                            text = reasonText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    LuckyMetricPill(
                        icon = Icons.Rounded.Stars,
                        label = "Lucky No.",
                        value = "$effectiveLuckyNumber",
                        modifier = Modifier.weight(0.75f)
                    )
                    LuckyMetricPill(
                        icon = Icons.Rounded.Explore,
                        label = "Direction",
                        value = effectiveLuckyDirection,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Best Window: $effectiveLuckyWindow",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (liveSnap != null && liveSnap.luckyTip.isNotBlank()) {
                            Text(
                                text = "AI Lucky Tip: ${liveSnap.luckyTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Vedic Upaya: ${report.vedicRemedy}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Daily Mantra: ${report.dailyMantra}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // 7. 4 Life-Domain Predictions with Visual Score Bars
        report.domains.forEachIndexed { idx, domain ->
            val enrichedText = when {
                selectedPeriod == HoroscopePeriod.DAILY && liveSnap != null && idx == 0 && liveSnap.careerAdvice.isNotBlank() ->
                    liveSnap.careerAdvice
                selectedPeriod == HoroscopePeriod.DAILY && liveSnap != null && idx == 1 && liveSnap.loveAndFamilyAdvice.isNotBlank() ->
                    liveSnap.loveAndFamilyAdvice
                selectedPeriod == HoroscopePeriod.DAILY && liveSnap != null && idx == 2 && liveSnap.healthAndRemedy.isNotBlank() ->
                    liveSnap.healthAndRemedy
                else -> domain.guidance
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = domain.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${domain.score}/100",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (domain.score / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = enrichedText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                onAskAi(
                    "Give a detailed Vedic ${selectedPeriod.label} Horoscope (Rashifal) for ${report.rashi.sanskritName} (${report.rashi.englishName}) on ${report.dateIso} with Moon in ${report.transitMoonRashi.sanskritName} (${report.transitNakshatraName}), lucky color $effectiveLuckyColorName, including career, finances, family, health, and auspicious Upaya in ${language.nativeName}."
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("horoscope_ask_ai_button")
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Ask Cultural AI for Detailed ${report.rashi.sanskritName} Reading")
        }
    }
}

@Composable
private fun RashiQuickCard(
    report: VedicHoroscopeReport,
    isSelected: Boolean,
    hasAiPrediction: Boolean,
    luckyDotColor: Color,
    onClick: () -> Unit
) {
    val rashi = report.rashi
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .width(126.dp)
            .heightIn(min = 76.dp)
            .testTag("horoscope_rashi_${rashi.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rashi.nativeSymbol.substringAfter("· ").trim(),
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (hasAiPrediction) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiary,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "AI",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(luckyDotColor)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    )
                }
            }
            Text(
                text = rashi.sanskritName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${rashi.englishName} · ${report.overallScore}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LuckyMetricPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

internal fun parseSwatchColorOrFallback(hexString: String): Color {
    val clean = hexString.trim().removePrefix("#")
    val parsed = if (clean.length == 6) clean.toLongOrNull(16) else null
    return if (parsed != null) Color(0xFF000000L or parsed) else Color(0xFFD97706L)
}

private fun buildShareableHoroscopeText(
    report: VedicHoroscopeReport,
    headline: String,
    overview: String,
    luckyColorName: String,
    luckyNumber: Int,
    luckyDirection: String,
    luckyWindow: String,
    luckyColorReason: String
): String = buildString {
    appendLine("${report.rashi.nativeSymbol} ${report.rashi.sanskritName} (${report.rashi.englishName}) — ${report.period.badge}")
    appendLine("Date: ${report.dateIso} · Score: ${report.overallScore}% · Ruler: ${report.rashi.rulingPlanet}")
    appendLine()
    appendLine(headline)
    appendLine(overview)
    appendLine()
    appendLine("Lucky Color: $luckyColorName" + if (luckyColorReason.isNotBlank()) " ($luckyColorReason)" else "")
    appendLine("Lucky Number: $luckyNumber · Direction: $luckyDirection")
    appendLine("Best Window: $luckyWindow")
    appendLine("Mantra: ${report.dailyMantra}")
}
