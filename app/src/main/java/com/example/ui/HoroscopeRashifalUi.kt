package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stars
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.panchang.HoroscopeAutoState
import com.example.data.panchang.HoroscopePeriod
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
    val liveSnap = autoState.liveSnapshot?.takeIf {
        it.rashiIndex == report.rashi.indexZeroBased &&
            it.languageCode.equals(language.code, ignoreCase = true)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Auto-Update Header Control Strip
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("horoscope_auto_update_bar")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Auto-Updated Daily Rashifal",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = autoState.statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            contentDescription = "Refresh horoscope now",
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

        // 12 Vedic Rashis Selector Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VedicRashi.entries.forEach { rashi ->
                FilterChip(
                    selected = report.rashi == rashi,
                    onClick = { onSelectRashi(rashi.indexZeroBased) },
                    label = { Text("${rashi.nativeSymbol} ${rashi.englishName}") },
                    modifier = Modifier.testTag("horoscope_rashi_${rashi.name.lowercase()}")
                )
            }
        }

        // Period Switcher (Daily / Weekly / Monthly / Yearly)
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
                    modifier = Modifier.testTag("horoscope_period_${period.name.lowercase()}")
                )
            }
        }

        // Main Rashi Fortune Hero Card
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().testTag("horoscope_hero_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${report.rashi.sanskritName} (${report.rashi.englishName}) · ${report.odiaRashiName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${report.periodRangeLabel} · Ruler: ${report.rashi.rulingPlanet}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp)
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

                Text(
                    text = if (selectedPeriod == HoroscopePeriod.DAILY && liveSnap != null) {
                        liveSnap.headline
                    } else {
                        report.headline
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = when {
                        selectedPeriod == HoroscopePeriod.DAILY && liveSnap != null -> liveSnap.dailyPrediction
                        selectedPeriod == HoroscopePeriod.WEEKLY && liveSnap != null && liveSnap.weeklyOutlook.isNotBlank() -> liveSnap.weeklyOutlook
                        else -> report.overview
                    },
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
            }
        }

        // 4 Life-Domain Predictions with Visual Score Bars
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
                        modifier = Modifier.fillMaxWidth().height(6.dp)
                    )
                    Text(
                        text = enrichedText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Lucky Color, Number, Direction & Remedy Grid
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            LuckyMetricPill(
                icon = Icons.Rounded.Palette,
                label = "Lucky Color",
                value = report.luckyColor,
                modifier = Modifier.weight(1f)
            )
            LuckyMetricPill(
                icon = Icons.Rounded.Stars,
                label = "Lucky No.",
                value = "${report.luckyNumber}",
                modifier = Modifier.weight(0.75f)
            )
            LuckyMetricPill(
                icon = Icons.Rounded.Explore,
                label = "Direction",
                value = report.luckyDirection,
                modifier = Modifier.weight(0.9f)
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
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Best Window: ${report.auspiciousWindowIst}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (liveSnap != null && liveSnap.luckyTip.isNotBlank()) {
                    Text(
                        text = "Live Tip: ${liveSnap.luckyTip}",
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

        OutlinedButton(
            onClick = {
                onAskAi(
                    "Give a detailed Vedic ${selectedPeriod.label} Horoscope (Rashifal) for ${report.rashi.sanskritName} (${report.rashi.englishName}) on ${report.dateIso} with Moon in ${report.transitMoonRashi.sanskritName} (${report.transitNakshatraName}), including career, finances, family, health, and auspicious Upaya in ${language.nativeName}."
                )
            },
            modifier = Modifier.fillMaxWidth().testTag("horoscope_ask_ai_button")
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Ask Cultural AI for Detailed ${report.rashi.sanskritName} Reading")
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
        color = MaterialTheme.colorScheme.surface,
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
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}
