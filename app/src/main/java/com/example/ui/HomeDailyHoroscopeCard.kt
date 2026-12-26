package com.example.ui

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.panchang.HoroscopeAutoState
import com.example.data.panchang.HoroscopePeriod
import com.example.data.panchang.VedicHoroscopeEngine
import com.example.data.panchang.VedicHoroscopeReport
import com.example.localization.IndianLanguage

/**
 * Interactive Daily Horoscope (Rashifal) card displayed directly on the Home Dashboard
 * (`CalendarScreen` OVERVIEW). Lets users switch across all 12 Vedic Rashis, browse
 * personalized domain insights (Overview, Career/Love/Health, Remedy & Mantra), inspect
 * lucky colors/numbers/directions/timings, refresh AI predictions, share, open the full
 * Rashifal view, or jump straight to the Janam Kundli Matching tool.
 */
@Composable
fun HomeDailyHoroscopeCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    report: VedicHoroscopeReport,
    autoState: HoroscopeAutoState,
    onSelectRashi: (Int) -> Unit,
    onRefreshNow: () -> Unit,
    onOpenFullHoroscope: () -> Unit,
    onOpenKundliMatching: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fmt: (String) -> String = remember(language.code, useNativeNumerals) {
        { raw -> language.formatDigitsInText(raw, useNativeNumerals) }
    }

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

    val allRashisToday = remember(report.dateIso, language.code) {
        VedicHoroscopeEngine.computeAllRashis(
            period = HoroscopePeriod.DAILY,
            year = dateParts.first,
            monthOneBased = dateParts.second,
            day = dateParts.third,
            language = language
        )
    }

    val liveSnap = autoState.snapshotFor(
        dateIso = report.dateIso,
        rashiIndex = report.rashi.indexZeroBased,
        languageCode = language.code
    )
    val isSyncingThisRashi = autoState.isSyncing &&
        (autoState.syncingRashiIndex == null || autoState.syncingRashiIndex == report.rashi.indexZeroBased)

    val effectiveHeadline = liveSnap?.headline?.takeIf { it.isNotBlank() } ?: report.headline
    val effectiveOverview = liveSnap?.dailyPrediction?.takeIf { it.isNotBlank() } ?: report.overview
    val effectiveLuckyColorName = liveSnap?.luckyColorName?.takeIf { it.isNotBlank() } ?: report.luckyColor
    val effectiveLuckyColorHex = liveSnap?.luckyColorHex?.takeIf { it.isNotBlank() } ?: report.luckyColorHex
    val luckySwatchColor = remember(effectiveLuckyColorHex) {
        parseSwatchColorOrFallback(effectiveLuckyColorHex)
    }
    val effectiveLuckyNumber = liveSnap?.luckyNumber ?: report.luckyNumber
    val effectiveLuckyDirection = liveSnap?.luckyDirection?.takeIf { it.isNotBlank() } ?: report.luckyDirection
    val effectiveWindow = liveSnap?.luckyTimeWindow?.takeIf { it.isNotBlank() } ?: report.auspiciousWindowIst

    // 0 = Overview, 1..domains.size = domain insight, last = Remedy & Mantra
    var selectedInsightTab by rememberSaveable(report.rashi.indexZeroBased) { mutableIntStateOf(0) }
    val domainList = report.domains
    val remedyTabIndex = domainList.size + 1

    val cardBaseColor = MaterialTheme.colorScheme.surfaceContainerLow
    val glowPrimary = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    val glowTertiary = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.30f)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBaseColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_daily_horoscope_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(glowPrimary, glowTertiary, cardBaseColor),
                            center = Offset(size.width * 0.9f, size.height * 0.08f),
                            radius = size.maxDimension * 0.72f
                        )
                    )
                }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Rashi badge + Personalized title + Cosmic Score pill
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
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = report.rashi.nativeSymbol,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Daily Horoscope",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                color = if (liveSnap != null) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (liveSnap != null) "AI Live" else "Vedic",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (liveSnap != null) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${report.rashi.sanskritName} (${report.rashi.englishName}) · ${report.rashi.rulingPlanet}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("home_horoscope_score_badge")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = fmt("${report.overallScore}%"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "SCORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            // Interactive 12-Rashi Quick Selector Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("home_horoscope_rashi_strip"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                allRashisToday.forEach { item ->
                    val isSelected = item.rashi == report.rashi
                    val cached = autoState.snapshotFor(
                        dateIso = item.dateIso,
                        rashiIndex = item.rashi.indexZeroBased,
                        languageCode = language.code
                    )
                    val dotColor = parseSwatchColorOrFallback(
                        cached?.luckyColorHex?.takeIf { it.isNotBlank() } ?: item.luckyColorHex
                    )
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectRashi(item.rashi.indexZeroBased) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    .border(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), CircleShape)
                            )
                        },
                        label = {
                            Text(
                                text = "${item.rashi.nativeSymbol} ${item.rashi.sanskritName}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_horoscope_rashi_${item.rashi.name.lowercase()}")
                    )
                }
            }

            if (isSyncingThisRashi) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }

            // Interactive Insight Tabs (Overview / Career / Love / Health / Remedy)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("home_horoscope_insight_tabs"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedInsightTab == 0,
                    onClick = { selectedInsightTab = 0 },
                    label = { Text("Overview", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_horoscope_tab_overview")
                )
                domainList.forEachIndexed { idx, domain ->
                    val tabIndex = idx + 1
                    FilterChip(
                        selected = selectedInsightTab == tabIndex,
                        onClick = { selectedInsightTab = tabIndex },
                        label = {
                            Text(
                                text = "${domain.title} (${fmt("${domain.score}%")})",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_horoscope_tab_${domain.title.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                    )
                }
                FilterChip(
                    selected = selectedInsightTab == remedyTabIndex,
                    onClick = { selectedInsightTab = remedyTabIndex },
                    label = { Text("Remedy & Mantra", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_horoscope_tab_remedy")
                )
            }

            // Animated Personalized Insight Surface
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_horoscope_insight_panel")
            ) {
                AnimatedContent(
                    targetState = selectedInsightTab,
                    transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) },
                    label = "home_horoscope_insight_swap"
                ) { activeIdx ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when {
                            activeIdx == 0 -> {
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NightsStay,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${report.chandraBalaSummary} · Transit Moon: ${report.transitMoonRashi.sanskritName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            activeIdx in 1..domainList.size -> {
                                val domain = domainList[activeIdx - 1]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = domain.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = fmt("${domain.score}%"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { domain.score.coerceIn(0, 100) / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    strokeCap = StrokeCap.Round
                                )
                                Text(
                                    text = domain.guidance,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            else -> {
                                Text(
                                    text = "Daily Mantra",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = report.dailyMantra,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                Text(
                                    text = report.vedicRemedy,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Lucky Telemetry Strip (Color swatch, Number, Direction, Auspicious Window)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("home_horoscope_lucky_strip"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(luckySwatchColor)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), CircleShape)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Lucky color",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = effectiveLuckyColorName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stars,
                            contentDescription = "Lucky number",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "No. ${language.formatNumber(effectiveLuckyNumber, useNativeNumerals)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = "Lucky direction",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = effectiveLuckyDirection,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Auspicious time",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = fmt(effectiveWindow),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Bottom Actions: AI Refresh, Share, Full Rashifal & Janam Kundli Matching Shortcut
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onOpenFullHoroscope,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("home_horoscope_full_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Full Rashifal", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                OutlinedButton(
                    onClick = onOpenKundliMatching,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("home_open_kundli_matching_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Kundli Match", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                IconButton(
                    onClick = onRefreshNow,
                    enabled = !autoState.isSyncing,
                    modifier = Modifier.testTag("home_horoscope_refresh_button")
                ) {
                    if (autoState.isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh horoscope prediction",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                IconButton(
                    onClick = {
                        val text = buildString {
                            appendLine("${report.rashi.nativeSymbol} ${report.rashi.sanskritName} (${report.rashi.englishName}) Daily Horoscope · ${report.dateIso}")
                            appendLine("Score: ${report.overallScore}% · $effectiveHeadline")
                            appendLine(effectiveOverview)
                            appendLine("Lucky Color: $effectiveLuckyColorName · Number: $effectiveLuckyNumber · Direction: $effectiveLuckyDirection")
                            appendLine("Auspicious Window: $effectiveWindow")
                            appendLine("Mantra: ${report.dailyMantra}")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "${report.rashi.sanskritName} Daily Horoscope")
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "Share Daily Horoscope"))
                        }
                    },
                    modifier = Modifier.testTag("home_horoscope_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share daily horoscope",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
