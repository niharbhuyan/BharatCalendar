package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.panchang.AlertWindowKind
import com.example.data.panchang.CautionSeverity
import com.example.data.panchang.PanchakBhadraGandmoolReport
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate

@Composable
fun PanchakBhadraGandmoolCard(
    report: PanchakBhadraGandmoolReport,
    autoAlertsEnabled: Boolean,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onToggleAutoAlerts: (Boolean) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by rememberSaveable { mutableStateOf<AlertWindowKind?>(null) }

    val filteredTimeline = remember(report.timeline, selectedFilter) {
        val base = if (selectedFilter == null) {
            report.timeline
        } else {
            report.timeline.filter { it.kind == selectedFilter }
        }
        base.take(10)
    }

    val isTodayClear = report.todayPanchak == null && report.todayBhadra == null && report.todayGandmool == null
    val headerContainer = if (isTodayClear) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
    }
    val headerTint = if (isTodayClear) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("panchak_bhadra_gandmool_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = headerContainer
                ) {
                    Icon(
                        imageVector = if (isTodayClear) Icons.Rounded.Shield else Icons.Rounded.WarningAmber,
                        contentDescription = "Panchak, Bhadra and Gandmool Tracker",
                        tint = headerTint,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Panchak, Bhadra & Gandmool",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${report.selectedDateIso} · ${report.todayHeadlineBadge}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isTodayClear) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Switch(
                    checked = autoAlertsEnabled,
                    onCheckedChange = onToggleAutoAlerts,
                    modifier = Modifier.testTag("panchak_bhadra_auto_alert_switch")
                )
            }

            // Today's 3-pillar status pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPillChip(
                    label = report.todayPanchak?.panchakType ?: "Panchak Clear",
                    isCaution = report.todayPanchak != null
                )
                StatusPillChip(
                    label = report.todayBhadra?.let { "Bhadra ${it.bhadraStartIst}–${it.bhadraEndIst}" } ?: "Bhadra Clear",
                    isCaution = report.todayBhadra != null
                )
                StatusPillChip(
                    label = report.todayGandmool?.let { "Gandmool: ${it.nakshatraName}" } ?: "Gandmool Clear",
                    isCaution = report.todayGandmool != null
                )
            }

            // Auto-alert caption
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (autoAlertsEnabled) {
                        "Auto-alerts active for Agni/Mrityu Panchak, Prithvi Bhadra & Gandmool transitions."
                    } else {
                        "Daily caution notifications paused (30-day astronomical scan remains active)."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("All (${language.formatNumber(report.timeline.size, useNativeNumerals)})") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                AlertWindowKind.entries.forEach { kind ->
                    val count = report.timeline.count { it.kind == kind }
                    FilterChip(
                        selected = selectedFilter == kind,
                        onClick = { selectedFilter = kind },
                        label = { Text("${kind.label} (${language.formatNumber(count, useNativeNumerals)})") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("panchak_filter_${kind.name.lowercase()}")
                    )
                }
            }

            // 30-day upcoming timeline entries
            if (filteredTimeline.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "No caution windows matching filter in the scanned range.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredTimeline.forEach { item ->
                        val itemBg = when (item.severity) {
                            CautionSeverity.HIGH -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                            CautionSeverity.MODERATE -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = itemBg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${item.dateIso} · ${item.title}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = {
                                            parseDateIsoOrNull(item.dateIso)?.let(onJumpToDate)
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Inspect", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Text(
                                    text = item.guidance,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPillChip(label: String, isCaution: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isCaution) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isCaution) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            },
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

private fun parseDateIsoOrNull(iso: String): CalendarDate? {
    val parts = iso.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val m = parts.getOrNull(1)?.toIntOrNull() ?: return null
    val d = parts.getOrNull(2)?.toIntOrNull() ?: return null
    return CalendarDate(y, m, d)
}
