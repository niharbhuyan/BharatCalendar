package com.example.ui.features

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.features.LifestyleFeatureCatalogs
import com.example.data.features.MorningBriefingPayload
import com.example.data.features.MuhuratConflictReport
import com.example.data.features.MuhuratConflictStatus
import com.example.data.features.SystemCalendarSyncHelper
import com.example.data.holidays.HolidayRecord
import com.example.data.panchang.ResolvedLunarAnniversary
import com.example.localization.IndianLanguage
import com.example.ui.rememberPanchangAudioSpeaker
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun SystemCalendarSyncPanel(
    anniversaries: List<ResolvedLunarAnniversary>,
    upcomingHolidays: List<HolidayRecord>,
    language: IndianLanguage
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Export recurring lunar tithi dates and regional festivals straight into your phone's built-in calendar with zero extra permissions.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(
            onClick = {
                val ics = SystemCalendarSyncHelper.buildIcsCalendarText(
                    anniversaries = anniversaries,
                    holidays = upcomingHolidays,
                    languageCode = language.code
                )
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/calendar"
                    putExtra(Intent.EXTRA_SUBJECT, "Bharat Calendar Lunar & Festival Sync (.ics)")
                    putExtra(Intent.EXTRA_TEXT, ics)
                }
                runCatching {
                    context.startActivity(Intent.createChooser(share, "Export .ics to Calendar"))
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("smart_suite_export_ics_button")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Export All (${anniversaries.size} Lunar + ${upcomingHolidays.take(25).size} Festivals)")
        }

        if (anniversaries.isNotEmpty()) {
            Text(
                text = "Your Recurring Lunar Dates",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            anniversaries.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val lunarSummary = "${item.masaLabel} · ${item.pakshaLabel} ${item.tithiLabel}"
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.record.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${item.nextDateIso} · $lunarSummary",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = {
                                val intent = SystemCalendarSyncHelper.buildInsertEventIntent(
                                    title = "${item.record.title} (${item.record.type.label})",
                                    description = lunarSummary,
                                    dateIso = item.nextDateIso
                                )
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                }
            }
        }

        Text(
            text = "Upcoming Regional Festivals",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        upcomingHolidays.take(8).forEach { holiday ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = holiday.localizedTitle(language.code),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = holiday.dateIso(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = SystemCalendarSyncHelper.buildInsertEventIntent(
                                title = holiday.localizedTitle(language.code),
                                description = holiday.description,
                                dateIso = holiday.dateIso()
                            )
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Sync")
                    }
                }
            }
        }
    }
}

@Composable
fun MuhuratConflictCheckerPanel(
    reports: List<MuhuratConflictReport>
) {
    val freeCount = reports.count { it.status == MuhuratConflictStatus.FREE }
    val conflictCount = reports.count { it.status == MuhuratConflictStatus.CONFLICT }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Free & Auspicious: $freeCount / ${reports.size}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (conflictCount > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "$conflictCount Conflicts",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        if (reports.isEmpty()) {
            Text(
                text = "No upcoming Shubh Muhurat windows found for the current filter.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            reports.forEach { report ->
                val isConflict = report.status == MuhuratConflictStatus.CONFLICT
                val isPartial = report.status == MuhuratConflictStatus.PARTIAL_OVERLAP
                val badgeBg = when {
                    isConflict -> MaterialTheme.colorScheme.errorContainer
                    isPartial -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.secondaryContainer
                }
                val badgeFg = when {
                    isConflict -> MaterialTheme.colorScheme.onErrorContainer
                    isPartial -> MaterialTheme.colorScheme.onTertiaryContainer
                    else -> MaterialTheme.colorScheme.onSecondaryContainer
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (isConflict) MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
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
                                text = report.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(color = badgeBg, shape = RoundedCornerShape(50)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isConflict || isPartial) Icons.Rounded.WarningAmber else Icons.Rounded.EventAvailable,
                                        contentDescription = null,
                                        tint = badgeFg,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = report.status.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeFg
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${report.dateIso} · ${report.timeWindowLabel} · ${report.gradeLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = report.recommendation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GuidedPujaModePanel(
    language: IndianLanguage,
    checkedSamagriItems: Set<String>,
    onToggleSamagri: (String) -> Unit
) {
    val audioSpeaker = rememberPanchangAudioSpeaker()
    var selectedPujaId by remember { mutableStateOf(LifestyleFeatureCatalogs.GUIDED_PUJAS.first().id) }
    val protocol = remember(selectedPujaId) {
        LifestyleFeatureCatalogs.GUIDED_PUJAS.firstOrNull { it.id == selectedPujaId }
            ?: LifestyleFeatureCatalogs.GUIDED_PUJAS.first()
    }
    var stepIndex by remember(protocol.id) { mutableIntStateOf(0) }
    val step = protocol.steps[stepIndex.coerceIn(0, protocol.steps.lastIndex)]
    var remainingSeconds by remember(protocol.id, stepIndex) { mutableIntStateOf(step.durationSeconds) }
    var isTimerRunning by remember(protocol.id, stepIndex) { mutableStateOf(false) }

    LaunchedEffect(isTimerRunning, remainingSeconds) {
        if (isTimerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        } else if (isTimerRunning && remainingSeconds == 0) {
            isTimerRunning = false
        }
    }

    val mm = remainingSeconds / 60
    val ss = remainingSeconds % 60
    val timerText = String.format(Locale.US, "%02d:%02d", mm, ss)
    val progress = 1f - (remainingSeconds.toFloat() / step.durationSeconds.coerceAtLeast(1))

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Protocol selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LifestyleFeatureCatalogs.GUIDED_PUJAS.forEach { p ->
                FilterChip(
                    selected = p.id == protocol.id,
                    onClick = { selectedPujaId = p.id },
                    label = { Text(p.title, maxLines = 1) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        // Active Step Companion Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Step ${step.stepNumber} of ${protocol.steps.size} · ${step.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = timerText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Text(
                    text = step.instruction,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = step.mantra,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = step.meaning,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { isTimerRunning = !isTimerRunning },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("guided_puja_timer_toggle")
                    ) {
                        Icon(
                            imageVector = if (isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isTimerRunning) "Pause" else "Start")
                    }
                    FilledTonalButton(
                        onClick = {
                            audioSpeaker.toggleSpeak("${step.title}. ${step.instruction} ${step.mantra}", language.code)
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (audioSpeaker.isSpeakingAudio) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Read mantra aloud",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            isTimerRunning = false
                            remainingSeconds = step.durationSeconds
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset step timer", modifier = Modifier.size(18.dp))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { if (stepIndex > 0) stepIndex -= 1 },
                        enabled = stepIndex > 0,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Previous")
                    }
                    FilledTonalButton(
                        onClick = { if (stepIndex < protocol.steps.lastIndex) stepIndex += 1 },
                        enabled = stepIndex < protocol.steps.lastIndex,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Next Step")
                    }
                }
            }
        }

        // Samagri Checklist
        Text(
            text = "Samagri Checklist (${protocol.title})",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        protocol.samagriItems.forEach { item ->
            val key = "${protocol.id}::$item"
            val checked = key in checkedSamagriItems
            Surface(
                onClick = { onToggleSamagri(key) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = checked, onCheckedChange = { onToggleSamagri(key) })
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun MorningVoiceBriefingPanel(
    payload: MorningBriefingPayload,
    briefingHour: Int,
    onSelectBriefingHour: (Int) -> Unit
) {
    val audioSpeaker = rememberPanchangAudioSpeaker()
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = payload.headline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                payload.bulletHighlights.forEach { bullet ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { audioSpeaker.toggleSpeak(payload.spokenScript, payload.languageCode) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("morning_briefing_speak_button")
            ) {
                Icon(
                    imageVector = if (audioSpeaker.isSpeakingAudio) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (audioSpeaker.isSpeakingAudio) "Stop Briefing" else "Play Voice Briefing")
            }
            OutlinedButton(
                onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, payload.headline)
                        putExtra(Intent.EXTRA_TEXT, payload.spokenScript)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(share, "Share Morning Briefing"))
                    }
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "Share briefing", modifier = Modifier.size(18.dp))
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        Text(
            text = "Auto-Briefing Schedule Hour",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(5, 6, 7, 8, 9).forEach { hr ->
                FilterChip(
                    selected = briefingHour == hr,
                    onClick = { onSelectBriefingHour(hr) },
                    label = { Text("$hr:00 AM") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
        Text(
            text = "Refreshes automatically each morning with today's Tithi, Rahu Kaal, Abhijit Muhurat, festival, and horoscope.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
