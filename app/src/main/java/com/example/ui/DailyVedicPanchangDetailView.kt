package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.PanchangTimingKind
import com.example.data.holidays.PanchangTimingSlot
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.data.holidays.VedicLimbNature
import com.example.data.holidays.VedicNakshatraGana
import com.example.data.holidays.VedicPanchangDetailBundle
import com.example.data.holidays.VedicPanchangDetailCatalog
import com.example.data.holidays.VedicTithiGroup
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings

/**
 * Spotlight card for Rahu Kalam + visual Sunrise-to-Sunset daylight timeline spectrum
 * highlighting auspicious Muhurats (green/gold) vs inauspicious Rahu Kalam/Yamaganda/Gulika (crimson).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RahuKalamAndDaylightSpectrumCard(
    panchang: PanchangInfo,
    detail: VedicPanchangDetailBundle,
    language: IndianLanguage,
    useNativeNumerals: Boolean = true,
    modifier: Modifier = Modifier
) {
    val ui = detail.uiLabels
    val rahuSlot = detail.rahuKaalSlot
        ?: panchang.inauspiciousTimings.firstOrNull { it.kind == PanchangTimingKind.RAHU_KAAL }
    val localizedRahuTime = remember(panchang.rahuKaal, language.code, useNativeNumerals) {
        TraditionalPanchangLocalization.localizeTimeText(
            rawTime = panchang.rahuKaal,
            languageCode = language.code,
            useNativeDigits = useNativeNumerals,
            digitsFormatter = language::formatDigitsInText
        )
    }
    val rahuDurationMins = detail.rahuKaalInterval?.durationMinutes ?: 90
    val durationBadge = remember(rahuDurationMins, language.code, useNativeNumerals, ui.durationLabel, ui.minutesUnit) {
        val formattedMins = language.formatNumber(rahuDurationMins, useNativeNumerals)
        "${ui.durationLabel}: $formattedMins ${ui.minutesUnit}"
    }

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("rahu_kalam_spectrum_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rahu Kalam Spotlight Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.52f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = ui.rahuKalamSpotlightTitle,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = ui.rahuKalamSpotlightTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = rahuSlot?.title ?: ui.rahuKalamSpotlightTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ) {
                            Text(
                                text = localizedRahuTime,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("rahu_kalam_time_badge")
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VedicMetaBadge(
                            text = durationBadge,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            contentColor = MaterialTheme.colorScheme.error
                        )
                        VedicMetaBadge(
                            text = detail.rahuKaalWeekdayRule,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = ui.rahuKalamAvoidNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Daylight Visual Timeline Spectrum Header
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = ui.daylightTimelineTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = ui.daylightTimelineTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Text(
                    text = ui.daylightTimelineSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                DaylightMuhuratSpectrumBar(
                    panchang = panchang,
                    detail = detail,
                    language = language,
                    useNativeNumerals = useNativeNumerals
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DaylightMuhuratSpectrumBar(
    panchang: PanchangInfo,
    detail: VedicPanchangDetailBundle,
    language: IndianLanguage,
    useNativeNumerals: Boolean
) {
    val strings = LocalCalendarStrings.current
    val tradLabels = remember(language.code) {
        TraditionalPanchangLocalization.labelsFor(language.code)
    }
    val sunriseMin = detail.sunriseMinute.coerceAtLeast(240)
    val sunsetMin = detail.sunsetMinute.coerceAtLeast(sunriseMin + 360)
    val span = (sunsetMin - sunriseMin).coerceAtLeast(60).toFloat()

    val baseTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val shubhColor = MaterialTheme.colorScheme.primary
    val abhijitGoldColor = MaterialTheme.colorScheme.tertiary
    val rahuColor = MaterialTheme.colorScheme.error
    val otherAshubhColor = MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
    val markerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)

    val sunriseTimeText = remember(panchang.sunriseTime, language.code, useNativeNumerals) {
        TraditionalPanchangLocalization.localizeTimeText(
            rawTime = panchang.sunriseTime,
            languageCode = language.code,
            useNativeDigits = useNativeNumerals,
            digitsFormatter = language::formatDigitsInText
        )
    }
    val solarNoonText = remember(panchang.solarNoonTime, language.code, useNativeNumerals) {
        TraditionalPanchangLocalization.localizeTimeText(
            rawTime = panchang.solarNoonTime,
            languageCode = language.code,
            useNativeDigits = useNativeNumerals,
            digitsFormatter = language::formatDigitsInText
        )
    }
    val sunsetTimeText = remember(panchang.sunsetTime, language.code, useNativeNumerals) {
        TraditionalPanchangLocalization.localizeTimeText(
            rawTime = panchang.sunsetTime,
            languageCode = language.code,
            useNativeDigits = useNativeNumerals,
            digitsFormatter = language::formatDigitsInText
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daylight_spectrum_bar"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .clip(RoundedCornerShape(13.dp))
        ) {
            val w = size.width
            val h = size.height

            // Base daylight bar
            drawRoundRect(
                color = baseTrackColor,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )

            // Draw auspicious windows inside daylight
            detail.parsedAuspiciousIntervals.forEach { interval ->
                val clampedStart = interval.startMinute.coerceIn(sunriseMin, sunsetMin)
                val clampedEnd = interval.endMinute.coerceIn(sunriseMin, sunsetMin)
                if (clampedEnd > clampedStart) {
                    val startX = ((clampedStart - sunriseMin) / span) * w
                    val segW = (((clampedEnd - clampedStart) / span) * w).coerceAtLeast(6f)
                    val color = if (interval.kind == PanchangTimingKind.ABHIJIT_MUHURAT) {
                        abhijitGoldColor
                    } else {
                        shubhColor.copy(alpha = 0.78f)
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(startX, 2f),
                        size = Size(segW, h - 4f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }

            // Draw non-Rahu inauspicious intervals (Yamaganda, Gulika, Dur Muhurat)
            detail.parsedInauspiciousIntervals
                .filter { it.kind != PanchangTimingKind.RAHU_KAAL }
                .forEach { interval ->
                    val clampedStart = interval.startMinute.coerceIn(sunriseMin, sunsetMin)
                    val clampedEnd = interval.endMinute.coerceIn(sunriseMin, sunsetMin)
                    if (clampedEnd > clampedStart) {
                        val startX = ((clampedStart - sunriseMin) / span) * w
                        val segW = (((clampedEnd - clampedStart) / span) * w).coerceAtLeast(5f)
                        drawRoundRect(
                            color = otherAshubhColor,
                            topLeft = Offset(startX, 4f),
                            size = Size(segW, h - 8f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }

            // Draw Rahu Kalam prominently on top
            detail.rahuKaalInterval?.let { rahu ->
                val rahuStart = rahu.startMinute.coerceIn(sunriseMin, sunsetMin)
                val rahuEnd = rahu.endMinute.coerceIn(sunriseMin, sunsetMin)
                if (rahuEnd > rahuStart) {
                    val rahuX = ((rahuStart - sunriseMin) / span) * w
                    val rahuW = (((rahuEnd - rahuStart) / span) * w).coerceAtLeast(10f)
                    drawRoundRect(
                        color = rahuColor,
                        topLeft = Offset(rahuX, 0f),
                        size = Size(rahuW, h),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
            }

            // Solar noon tick mark
            val noonX = w * 0.5f
            drawLine(
                color = markerColor,
                start = Offset(noonX, 0f),
                end = Offset(noonX, h),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )
        }

        // Sunrise / Solar Noon / Sunset time labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "☀ ${strings.sunriseLabel} $sunriseTimeText",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${tradLabels.solarNoonLabel} $solarNoonText",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "🌇 ${strings.sunsetLabel} $sunsetTimeText",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Legend pills
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SpectrumLegendDot(
                color = shubhColor,
                label = tradLabels.shubhBadge
            )
            SpectrumLegendDot(
                color = rahuColor,
                label = detail.uiLabels.rahuKalamSpotlightTitle
            )
            SpectrumLegendDot(
                color = otherAshubhColor,
                label = tradLabels.ashubhBadge
            )
        }
    }
}

@Composable
private fun SpectrumLegendDot(
    color: androidx.compose.ui.graphics.Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Detailed 4-limb Vedic Panchang Breakdown for Tithi, Nakshatra, Yoga, and Karana
 * with classical Jyotish attributes (Deity, Group, Planetary Ruler, Gana, Yoga Nature,
 * Karana Type, Vishti/Bhadra caution detection, Samapti transitions, and guidance).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VedicFourLimbsDetailSection(
    panchang: PanchangInfo,
    detail: VedicPanchangDetailBundle,
    language: IndianLanguage,
    useNativeNumerals: Boolean = true,
    modifier: Modifier = Modifier
) {
    val ui = detail.uiLabels
    val strings = LocalCalendarStrings.current
    val tradLabels = remember(language.code) {
        TraditionalPanchangLocalization.labelsFor(language.code)
    }

    val tithiNumFormatted = remember(panchang.tithiNumber, language.code, useNativeNumerals) {
        language.formatNumber(panchang.tithiNumber, useNativeNumerals)
    }
    val padaFormatted = remember(panchang.nakshatraPada, language.code, useNativeNumerals) {
        language.formatNumber(panchang.nakshatraPada, useNativeNumerals)
    }
    val yogaNumFormatted = remember(panchang.yogaIndex, language.code, useNativeNumerals) {
        language.formatNumber(panchang.yogaIndex + 1, useNativeNumerals)
    }
    val karanaNumFormatted = remember(panchang.karanaIndex, language.code, useNativeNumerals) {
        language.formatNumber(panchang.karanaIndex + 1, useNativeNumerals)
    }

    val tithiNature = if (detail.tithiGroup.isAuspicious) VedicLimbNature.SHUBH else VedicLimbNature.ASHUBH_CAUTION
    val nakshatraNature = when (detail.nakshatraGana) {
        VedicNakshatraGana.DEVA -> VedicLimbNature.SHUBH
        VedicNakshatraGana.MANUSHYA -> VedicLimbNature.MADHYAM
        VedicNakshatraGana.RAKSHASA -> VedicLimbNature.MADHYAM
    }
    val selectedDateFormatted = remember(panchang.dateIso, language.code, useNativeNumerals) {
        language.formatDigitsInText(panchang.dateIso, useNativeNumerals)
    }
    var selectedLimbFilter by rememberSaveable { mutableIntStateOf(0) } // 0=All, 1=Tithi, 2=Nakshatra, 3=Yoga, 4=Karana

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vedic_four_limbs_detail_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Header with Selected Date & Paksha Context Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = ui.detailViewTitle,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = ui.detailViewTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = ui.detailViewSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.testTag("vedic_detail_selected_date_badge")
            ) {
                Text(
                    text = selectedDateFormatted,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Interactive 4-Limb Filter Strip (All | Tithi | Nakshatra | Yoga | Karana)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vedic_limb_filter_row")
        ) {
            val allLabel = remember(language.code, useNativeNumerals) {
                language.formatNumber(4, useNativeNumerals)
            }
            FilterChip(
                selected = selectedLimbFilter == 0,
                onClick = { selectedLimbFilter = 0 },
                label = {
                    Text(
                        text = "${strings.tithiLabel.take(1)}·${strings.nakshatraLabel.take(1)}·${strings.yogaLabel.take(1)}·${strings.karanaLabel.take(1)} ($allLabel)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vedic_limb_filter_all")
            )
            FilterChip(
                selected = selectedLimbFilter == 1,
                onClick = { selectedLimbFilter = if (selectedLimbFilter == 1) 0 else 1 },
                label = {
                    Text(
                        text = strings.tithiLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vedic_limb_filter_tithi")
            )
            FilterChip(
                selected = selectedLimbFilter == 2,
                onClick = { selectedLimbFilter = if (selectedLimbFilter == 2) 0 else 2 },
                label = {
                    Text(
                        text = strings.nakshatraLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vedic_limb_filter_nakshatra")
            )
            FilterChip(
                selected = selectedLimbFilter == 3,
                onClick = { selectedLimbFilter = if (selectedLimbFilter == 3) 0 else 3 },
                label = {
                    Text(
                        text = strings.yogaLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vedic_limb_filter_yoga")
            )
            FilterChip(
                selected = selectedLimbFilter == 4,
                onClick = { selectedLimbFilter = if (selectedLimbFilter == 4) 0 else 4 },
                label = {
                    Text(
                        text = strings.karanaLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vedic_limb_filter_karana")
            )
        }

        // 1. TITHI DETAILED CARD
        if (selectedLimbFilter == 0 || selectedLimbFilter == 1) {
            VedicLimbDetailCard(
                limbTag = "vedic_limb_tithi_card",
                icon = Icons.Default.Brightness2,
                limbCategoryTitle = strings.tithiLabel,
                primaryName = panchang.tithiName,
                numberChip = "${panchang.pakshaName} • #$tithiNumFormatted",
                endTimeText = "${tradLabels.uptoLabel} ${
                    TraditionalPanchangLocalization.localizeTimeText(
                        rawTime = panchang.tithiEndTimeIst,
                        languageCode = language.code,
                        useNativeDigits = useNativeNumerals,
                        digitsFormatter = language::formatDigitsInText
                    )
                }",
                nextLimbText = "→ ${panchang.nextTithiName}",
                progressPercent = panchang.tithiProgressPercent,
                language = language,
                useNativeNumerals = useNativeNumerals,
                nature = tithiNature,
                attributePills = listOf(
                    "${ui.deityLabel}: ${detail.tithiDeityLabel}",
                    "${ui.tithiGroupHeading}: ${detail.tithiGroupLabel}"
                ),
                guidanceText = detail.tithiGuidance
            )
        }

        // 2. NAKSHATRA DETAILED CARD
        if (selectedLimbFilter == 0 || selectedLimbFilter == 2) {
            VedicLimbDetailCard(
                limbTag = "vedic_limb_nakshatra_card",
                icon = Icons.Default.Star,
                limbCategoryTitle = strings.nakshatraLabel,
                primaryName = panchang.nakshatraName,
                numberChip = "${tradLabels.padaLabel} $padaFormatted • ${tradLabels.moonSignLabel}: ${panchang.moonRashiName}",
                endTimeText = "${tradLabels.uptoLabel} ${
                    TraditionalPanchangLocalization.localizeTimeText(
                        rawTime = panchang.nakshatraEndTimeIst,
                        languageCode = language.code,
                        useNativeDigits = useNativeNumerals,
                        digitsFormatter = language::formatDigitsInText
                    )
                }",
                nextLimbText = "→ ${panchang.nextNakshatraName}",
                progressPercent = panchang.nakshatraProgressPercent,
                language = language,
                useNativeNumerals = useNativeNumerals,
                nature = nakshatraNature,
                attributePills = listOf(
                    "${ui.rulerPlanetLabel}: ${detail.nakshatraRulerLabel}",
                    "${ui.nakshatraGanaHeading}: ${detail.nakshatraGanaLabel}"
                ),
                guidanceText = detail.nakshatraGuidance
            )
        }

        // 3. YOGA DETAILED CARD
        if (selectedLimbFilter == 0 || selectedLimbFilter == 3) {
            VedicLimbDetailCard(
                limbTag = "vedic_limb_yoga_card",
                icon = Icons.Default.SelfImprovement,
                limbCategoryTitle = strings.yogaLabel,
                primaryName = panchang.yogaName,
                numberChip = "#$yogaNumFormatted • ${tradLabels.sunSignLabel}: ${panchang.sunRashiName}",
                endTimeText = "${tradLabels.uptoLabel} ${
                    TraditionalPanchangLocalization.localizeTimeText(
                        rawTime = panchang.yogaEndTimeIst,
                        languageCode = language.code,
                        useNativeDigits = useNativeNumerals,
                        digitsFormatter = language::formatDigitsInText
                    )
                }",
                nextLimbText = "→ ${panchang.nextYogaName}",
                progressPercent = panchang.yogaProgressPercent,
                language = language,
                useNativeNumerals = useNativeNumerals,
                nature = detail.yogaNature,
                attributePills = listOf(
                    "${ui.yogaNatureHeading}: ${detail.yogaNatureLabel}"
                ),
                guidanceText = detail.yogaGuidance
            )
        }

        // 4. KARANA DETAILED CARD
        if (selectedLimbFilter == 0 || selectedLimbFilter == 4) {
            val karanaPills = buildList {
                add("${ui.karanaTypeHeading}: ${detail.karanaTypeLabel}")
                if (detail.isVishtiBhadra) {
                    add(ui.bhadraCautionBadge)
                }
            }
            VedicLimbDetailCard(
                limbTag = "vedic_limb_karana_card",
                icon = Icons.Default.WbSunny,
                limbCategoryTitle = strings.karanaLabel,
                primaryName = panchang.karanaName,
                numberChip = "#$karanaNumFormatted • ${strings.tithiLabel}: ${panchang.tithiName}",
                endTimeText = "${tradLabels.uptoLabel} ${
                    TraditionalPanchangLocalization.localizeTimeText(
                        rawTime = panchang.karanaEndTimeIst,
                        languageCode = language.code,
                        useNativeDigits = useNativeNumerals,
                        digitsFormatter = language::formatDigitsInText
                    )
                }",
                nextLimbText = "→ ${panchang.nextKaranaName}",
                progressPercent = panchang.karanaProgressPercent,
                language = language,
                useNativeNumerals = useNativeNumerals,
                nature = detail.karanaNature,
                attributePills = karanaPills,
                guidanceText = detail.karanaGuidance
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VedicLimbDetailCard(
    limbTag: String,
    icon: ImageVector,
    limbCategoryTitle: String,
    primaryName: String,
    numberChip: String,
    endTimeText: String,
    nextLimbText: String,
    progressPercent: Int,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    nature: VedicLimbNature,
    attributePills: List<String>,
    guidanceText: String
) {
    val isCaution = nature == VedicLimbNature.ASHUBH_CAUTION
    val accentColor = when (nature) {
        VedicLimbNature.SHUBH -> MaterialTheme.colorScheme.primary
        VedicLimbNature.MADHYAM -> MaterialTheme.colorScheme.secondary
        VedicLimbNature.ASHUBH_CAUTION -> MaterialTheme.colorScheme.error
    }
    val progressLabel = remember(progressPercent, language.code, useNativeNumerals) {
        language.formatNumber(progressPercent, useNativeNumerals) + "%"
    }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(limbTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCaution) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Row: Category + Name + Number/Sub-context pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.14f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = limbCategoryTitle,
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = limbCategoryTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = primaryName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.12f),
                    contentColor = accentColor
                ) {
                    Text(
                        text = numberChip,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Samapti transition & progress bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$endTimeText • $nextLimbText",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = accentColor,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = progressLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { (progressPercent.coerceIn(0, 100)) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }

            // Vedic Jyotish Attribute Pills (Deity, Group, Ruler, Gana, Yoga Nature, Karana Type)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                attributePills.forEach { pill ->
                    VedicMetaBadge(
                        text = pill,
                        containerColor = if (isCaution) {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        },
                        contentColor = if (isCaution) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )

            // Localized Vedic Guidance
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isCaution) Icons.Default.WarningAmber else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(14.dp)
                )
                Text(
                    text = guidanceText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun VedicMetaBadge(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * Filterable Auspicious Muhurat & Inauspicious Rahu Kalam Timings Ledger
 * allowing users to inspect All Windows, Auspicious Only, or Rahu Kalam & Inauspicious Only
 * with localized titles, native-script numerals, duration badges, and guidance notes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveVedicTimingsLedger(
    panchang: PanchangInfo,
    detail: VedicPanchangDetailBundle,
    language: IndianLanguage,
    useNativeNumerals: Boolean = true,
    modifier: Modifier = Modifier
) {
    val ui = detail.uiLabels
    var selectedFilter by rememberSaveable { mutableIntStateOf(0) } // 0 = All, 1 = Auspicious, 2 = Inauspicious

    val localizedAuspicious = remember(panchang.auspiciousTimings, language.code, useNativeNumerals) {
        panchang.auspiciousTimings.map { slot ->
            val rangePair = VedicPanchangDetailCatalog.parseTimeRangeMinutes(slot.timeRange)
            val duration = rangePair?.let { (s, e) -> (e - s).coerceAtLeast(1) } ?: 48
            Pair(slot, duration)
        }
    }

    val localizedInauspicious = remember(panchang.inauspiciousTimings, language.code, useNativeNumerals) {
        val sorted = panchang.inauspiciousTimings.sortedByDescending { it.kind == PanchangTimingKind.RAHU_KAAL }
        sorted.map { slot ->
            val rangePair = VedicPanchangDetailCatalog.parseTimeRangeMinutes(slot.timeRange)
            val duration = rangePair?.let { (s, e) -> (e - s).coerceAtLeast(1) } ?: 90
            Pair(slot, duration)
        }
    }

    val displayedItems = remember(selectedFilter, localizedAuspicious, localizedInauspicious) {
        when (selectedFilter) {
            1 -> localizedAuspicious
            2 -> localizedInauspicious
            else -> localizedInauspicious.take(1) + localizedAuspicious + localizedInauspicious.drop(1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_vedic_timings_ledger"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedFilter == 0,
                onClick = { selectedFilter = 0 },
                label = {
                    Text(
                        text = language.formatDigitsInText(ui.filterAllTimings, useNativeNumerals),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vedic_timings_filter_all")
            )
            FilterChip(
                selected = selectedFilter == 1,
                onClick = { selectedFilter = 1 },
                label = {
                    Text(
                        text = language.formatDigitsInText(ui.filterAuspiciousOnly, useNativeNumerals),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = ui.filterAuspiciousOnly,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vedic_timings_filter_auspicious")
            )
            FilterChip(
                selected = selectedFilter == 2,
                onClick = { selectedFilter = 2 },
                label = {
                    Text(
                        text = language.formatDigitsInText(ui.filterInauspiciousOnly, useNativeNumerals),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = ui.filterInauspiciousOnly,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vedic_timings_filter_inauspicious")
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            displayedItems.forEach { (slot, durationMinutes) ->
                VedicTimingLedgerRow(
                    slot = slot,
                    durationMinutes = durationMinutes,
                    minutesUnit = ui.minutesUnit,
                    language = language,
                    useNativeNumerals = useNativeNumerals
                )
            }
        }
    }
}

@Composable
private fun VedicTimingLedgerRow(
    slot: PanchangTimingSlot,
    durationMinutes: Int,
    minutesUnit: String,
    language: IndianLanguage,
    useNativeNumerals: Boolean
) {
    val isRahuKalam = slot.kind == PanchangTimingKind.RAHU_KAAL
    val isAuspicious = slot.isAuspicious
    val accentColor = when {
        isRahuKalam -> MaterialTheme.colorScheme.error
        isAuspicious -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
    }
    val containerColor = when {
        isRahuKalam -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f)
        isAuspicious -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        else -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.22f)
    }
    val durationFormatted = remember(durationMinutes, language.code, useNativeNumerals, minutesUnit) {
        val num = language.formatNumber(durationMinutes, useNativeNumerals)
        "$num $minutesUnit"
    }
    val formattedRange = remember(slot.timeRange, language.code, useNativeNumerals) {
        TraditionalPanchangLocalization.localizeTimeText(
            rawTime = slot.timeRange,
            languageCode = language.code,
            useNativeDigits = useNativeNumerals,
            digitsFormatter = language::formatDigitsInText
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vedic_timing_slot_${slot.kind.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(
            width = if (isRahuKalam) 1.5.dp else 1.dp,
            color = accentColor.copy(alpha = if (isRahuKalam) 0.5f else 0.22f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isAuspicious) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                    contentDescription = slot.title,
                    tint = accentColor,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = slot.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isRahuKalam) FontWeight.ExtraBold else FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                        ) {
                            Text(
                                text = durationFormatted,
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = slot.guidanceNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isRahuKalam) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.surface
                },
                contentColor = if (isRahuKalam) {
                    MaterialTheme.colorScheme.onError
                } else {
                    accentColor
                }
            ) {
                Text(
                    text = formattedRange,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }
}

/**
 * Compact, high-contrast summary card displaying Tithi, Nakshatra, Yoga, Karana, and Rahu Kaal
 * for the selected date with Samapti end times and completion bars.
 */
@Composable
fun VedicPanchangOverviewSummaryCard(
    panchang: PanchangInfo,
    detail: VedicPanchangDetailBundle,
    language: IndianLanguage,
    useNativeNumerals: Boolean = true,
    modifier: Modifier = Modifier
) {
    val strings = LocalCalendarStrings.current
    val tradLabels = remember(language.code) {
        TraditionalPanchangLocalization.labelsFor(language.code)
    }
    val ui = detail.uiLabels
    val fmt: (String) -> String = remember(language.code, useNativeNumerals) {
        { raw ->
            TraditionalPanchangLocalization.localizeTimeText(
                rawTime = raw,
                languageCode = language.code,
                useNativeDigits = useNativeNumerals,
                digitsFormatter = language::formatDigitsInText
            )
        }
    }
    val rahuTitle = remember(language.code) {
        TraditionalPanchangLocalization.timingTitle(language.code, PanchangTimingKind.RAHU_KAAL)
    }

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vedic_panchang_overview_summary_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = ui.detailViewTitle,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = ui.detailViewTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${panchang.hinduMasaName} · ${panchang.pakshaName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = fmt(panchang.dateIso),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            VedicSummaryLimbRow(
                label = strings.tithiLabel,
                value = panchang.tithiName,
                subtitle = "${tradLabels.uptoLabel} ${fmt(panchang.tithiEndTimeIst)} · ${detail.tithiDeityLabel}",
                progressPercent = panchang.tithiProgressPercent,
                language = language,
                useNativeNumerals = useNativeNumerals,
                rowTestTag = "vedic_summary_tithi_row"
            )
            VedicSummaryLimbRow(
                label = strings.nakshatraLabel,
                value = "${panchang.nakshatraName} (${tradLabels.padaLabel} ${language.formatNumber(panchang.nakshatraPada, useNativeNumerals)})",
                subtitle = "${tradLabels.uptoLabel} ${fmt(panchang.nakshatraEndTimeIst)} · ${detail.nakshatraRulerLabel}",
                progressPercent = panchang.nakshatraProgressPercent,
                language = language,
                useNativeNumerals = useNativeNumerals,
                rowTestTag = "vedic_summary_nakshatra_row"
            )
            VedicSummaryLimbRow(
                label = strings.yogaLabel,
                value = panchang.yogaName,
                subtitle = "${tradLabels.uptoLabel} ${fmt(panchang.yogaEndTimeIst)} · ${detail.yogaNatureLabel}",
                progressPercent = panchang.yogaProgressPercent,
                language = language,
                useNativeNumerals = useNativeNumerals,
                rowTestTag = "vedic_summary_yoga_row"
            )
            VedicSummaryLimbRow(
                label = strings.karanaLabel,
                value = panchang.karanaName,
                subtitle = "${tradLabels.uptoLabel} ${fmt(panchang.karanaEndTimeIst)} · ${detail.karanaTypeLabel}",
                progressPercent = panchang.karanaProgressPercent,
                language = language,
                useNativeNumerals = useNativeNumerals,
                rowTestTag = "vedic_summary_karana_row"
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vedic_summary_rahu_kaal_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = rahuTitle,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = rahuTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ) {
                        Text(
                            text = fmt(panchang.rahuKaal),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VedicSummaryLimbRow(
    label: String,
    value: String,
    subtitle: String,
    progressPercent: Int,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    rowTestTag: String
) {
    val pctText = remember(progressPercent, language.code, useNativeNumerals) {
        "${language.formatNumber(progressPercent.coerceIn(0, 100), useNativeNumerals)}%"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(rowTestTag),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label: $value",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = pctText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        LinearProgressIndicator(
            progress = { progressPercent.coerceIn(0, 100) / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    }
}

/**
 * Expandable inline Daily Vedic Panchang Detail Panel for embedding directly in
 * DailyPanchangCard on CalendarScreen so users can inspect Tithi, Nakshatra, Yoga, Karana
 * shastric details and the Rahu Kalam daylight spectrum for any selected date without leaving the calendar.
 */
@Composable
fun InlineDailyVedicPanchangDetailSection(
    panchang: PanchangInfo,
    language: IndianLanguage,
    useNativeNumerals: Boolean = true,
    initiallyExpanded: Boolean = true,
    showSummaryBanner: Boolean = true,
    modifier: Modifier = Modifier
) {
    val detail = remember(panchang, language.code) {
        VedicPanchangDetailCatalog.resolveFor(panchang, language)
    }
    val ui = detail.uiLabels
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("inline_vedic_panchang_detail_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showSummaryBanner) {
            VedicPanchangOverviewSummaryCard(
                panchang = panchang,
                detail = detail,
                language = language,
                useNativeNumerals = useNativeNumerals
            )
        }

        // Always show Rahu Kalam & Daylight Auspicious/Inauspicious Spectrum Card
        RahuKalamAndDaylightSpectrumCard(
            panchang = panchang,
            detail = detail,
            language = language,
            useNativeNumerals = useNativeNumerals
        )

        // Expand/Collapse toggle for the 4-limb Vedic detail cards & full timing ledger
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.Button) { expanded = !expanded }
                .testTag("toggle_inline_vedic_panchang_details_button"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = ui.openDetailViewButton,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "${detail.tithiDeityLabel} • ${detail.nakshatraRulerLabel} • ${detail.yogaNatureLabel} • ${detail.karanaTypeLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = ui.openDetailViewButton,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VedicFourLimbsDetailSection(
                    panchang = panchang,
                    detail = detail,
                    language = language,
                    useNativeNumerals = useNativeNumerals
                )
                InteractiveVedicTimingsLedger(
                    panchang = panchang,
                    detail = detail,
                    language = language,
                    useNativeNumerals = useNativeNumerals
                )
            }
        }
    }
}
