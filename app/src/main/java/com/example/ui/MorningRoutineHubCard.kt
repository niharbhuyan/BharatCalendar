package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.ChoghadiyaSlot
import com.example.data.panchang.DevotionalAartiEngine
import com.example.data.panchang.PersonalDayVerdict
import com.example.data.panchang.PersonalizedDayScoreReport
import com.example.data.panchang.SmartFeaturesAutoState
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate

@Composable
fun MorningRoutineHubCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    selectedDate: CalendarDate,
    selectedState: IndianState,
    panchang: PanchangInfo,
    choghadiyaTimeline: List<ChoghadiyaSlot>,
    personalizedDayScore: PersonalizedDayScoreReport?,
    holidaysToday: List<HolidayRecord>,
    smartFeaturesAutoState: SmartFeaturesAutoState,
    onPlayMorningAarti: () -> Unit,
    onExportPanchangPdf: () -> Unit,
    onOpenChoghadiyaPlanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recommendedAarti = remember(selectedDate, holidaysToday, smartFeaturesAutoState.recommendedAartiId) {
        if (holidaysToday.isNotEmpty()) {
            DevotionalAartiEngine.recommendedTrackForDate(
                year = selectedDate.year,
                monthOneBased = selectedDate.month,
                day = selectedDate.day,
                todayHolidays = holidaysToday
            )
        } else {
            DevotionalAartiEngine.recommendedTrackForDate(
                year = selectedDate.year,
                monthOneBased = selectedDate.month,
                day = selectedDate.day,
                todayHolidays = emptyList()
            )
        }
    }

    val activeSlot = remember(choghadiyaTimeline) {
        choghadiyaTimeline.firstOrNull { it.isCurrentActive } ?: choghadiyaTimeline.firstOrNull()
    }
    val nextShubhSlot = remember(choghadiyaTimeline, activeSlot) {
        if (activeSlot != null && activeSlot.nature.isAuspicious) {
            activeSlot
        } else {
            val activeIdx = choghadiyaTimeline.indexOfFirst { it.isCurrentActive }.coerceAtLeast(0)
            choghadiyaTimeline.drop(activeIdx).firstOrNull { it.nature.isAuspicious }
                ?: choghadiyaTimeline.firstOrNull { it.nature.isAuspicious }
        }
    }

    val formattedDay = language.formatNumber(selectedDate.day, useNativeNumerals)
    val monthName = language.months.getOrElse(selectedDate.month - 1) { "" }
    val nextFestival = holidaysToday.firstOrNull()

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("morning_routine_hub_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = "Morning Panchang Routine",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .padding(9.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Morning Routine · $formattedDay $monthName",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${panchang.tithiName} · ${panchang.nakshatraName} · Sunrise ${panchang.sunriseTime}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (personalizedDayScore != null) {
                    val scoreBg = when (personalizedDayScore.verdict) {
                        PersonalDayVerdict.ATI_UTTAM -> MaterialTheme.colorScheme.primaryContainer
                        PersonalDayVerdict.SHUBH -> MaterialTheme.colorScheme.tertiaryContainer
                        PersonalDayVerdict.MADHYAM -> MaterialTheme.colorScheme.secondaryContainer
                        PersonalDayVerdict.CAUTION -> MaterialTheme.colorScheme.errorContainer
                    }
                    val scoreFg = when (personalizedDayScore.verdict) {
                        PersonalDayVerdict.ATI_UTTAM -> MaterialTheme.colorScheme.onPrimaryContainer
                        PersonalDayVerdict.SHUBH -> MaterialTheme.colorScheme.onTertiaryContainer
                        PersonalDayVerdict.MADHYAM -> MaterialTheme.colorScheme.onSecondaryContainer
                        PersonalDayVerdict.CAUTION -> MaterialTheme.colorScheme.onErrorContainer
                    }
                    Surface(
                        color = scoreBg,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("morning_hub_score_badge")
                    ) {
                        Text(
                            text = "${personalizedDayScore.score}/100 · ${personalizedDayScore.verdict.badgeText}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = scoreFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Live Shubh Choghadiya + Hora + Festival Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (nextShubhSlot != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (nextShubhSlot.isCurrentActive) {
                                    "Now Shubh: ${nextShubhSlot.name} (${nextShubhSlot.timeWindowLabel})"
                                } else {
                                    "Next Shubh: ${nextShubhSlot.name} (${nextShubhSlot.timeWindowLabel})"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (nextFestival != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = nextFestival.localizedTitle(language.code),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${recommendedAarti.deity} (${language.nativeName})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // One-tap Morning Routine Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPlayMorningAarti,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("morning_hub_play_aarti_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Morning Aarti",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalButton(
                    onClick = onExportPanchangPdf,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("morning_hub_panchang_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = "Export Daily Panchang PDF",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("PDF")
                }

                OutlinedButton(
                    onClick = onOpenChoghadiyaPlanner,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("morning_hub_choghadiya_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = "Open Choghadiya and Hora Planner for ${selectedState.displayName}",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
