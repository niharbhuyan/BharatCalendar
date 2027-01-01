package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.PanchangTimingSlot
import com.example.data.holidays.TraditionalPanchangLabels
import com.example.data.holidays.TraditionalPanchangLocalization
import com.example.data.panchang.PanchangSuiteEngine
import com.example.data.panchang.RegionalAlmanacEdition
import com.example.data.panchang.RegionalPanjikaProfile
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalCalendarStrings
import com.example.viewmodel.CalendarDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Traditional Indian Panchang Patra (पञ्चाङ्ग पत्र) View displaying:
 * - Sacred celestial banner with dynamic lunar phase arc & Samvat/Ayana/Ritu metadata
 * - Date stepping (< Prev | Today | Next >) and inline 23-language switcher
 * - All Five Sacred Limbs (Tithi, Vara, Nakshatra with Pada, Yoga, Karana) with Samapti times & progress
 * - Complete Auspicious Timings (Shubh Muhurat) and Inauspicious Timings (Ashubh Kaal) in native script
 */
@Composable
fun TraditionalPanchangView(
    selectedDate: CalendarDate,
    panchang: PanchangInfo,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    regionalProfile: RegionalPanjikaProfile,
    activeAlmanac: RegionalAlmanacEdition,
    useLiveMomentMode: Boolean,
    onToggleLiveMomentMode: (Boolean) -> Unit,
    onStepDateDays: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenAllLanguages: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onOpenCalendarDay: (() -> Unit)? = null,
    onDismissSheet: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalCalendarStrings.current
    val labels = remember(language.code) {
        TraditionalPanchangLocalization.labelsFor(language.code)
    }
    val vedicDetail = remember(panchang, language.code) {
        com.example.data.holidays.VedicPanchangDetailCatalog.resolveFor(panchang, language)
    }
    var showPatraLanguageDropdown by remember { mutableStateOf(false) }
    val audioSpeaker = rememberPanchangAudioSpeaker()

    val formatText: (String) -> String = remember(language.code, useNativeNumerals) {
        { raw ->
            TraditionalPanchangLocalization.localizeTimeText(
                rawTime = raw,
                languageCode = language.code,
                useNativeDigits = useNativeNumerals,
                digitsFormatter = language::formatDigitsInText
            )
        }
    }

    val dayStr = language.formatNumber(selectedDate.day, useNativeNumerals)
    val monthStr = language.months.getOrElse(selectedDate.month - 1) { "" }
    val yearStr = language.formatNumber(selectedDate.year, useNativeNumerals)
    val vikramStr = language.formatNumber(panchang.vikramSamvat, useNativeNumerals)
    val sakaStr = language.formatNumber(panchang.sakaSamvat, useNativeNumerals)
    val regionalYearStr = language.formatNumber(
        if (panchang.regionalEraYear > 0) panchang.regionalEraYear
        else regionalProfile.eraYearForDate(selectedDate.year, selectedDate.month, selectedDate.day),
        useNativeNumerals
    )

    val quickLanguages = remember(language.code) {
        val core = IndianLanguageRegistry.allLanguages.filter { it.isCoreFeatured }
        if (core.any { it.code.equals(language.code, ignoreCase = true) }) {
            core
        } else {
            listOf(language) + core
        }
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("traditional_panchang_view")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Sacred Atmospheric Panchang Patra Banner with Custom Celestial Canvas
            val lunarState = remember(selectedDate.year, selectedDate.month, selectedDate.day) {
                com.example.data.holidays.TraditionalCalendarMath.computeLunarCalendarState(
                    year = selectedDate.year,
                    monthOneBased = selectedDate.month,
                    day = selectedDate.day
                )
            }
            val shalivahanaStr = language.formatNumber(lunarState.shalivahanaShaka, useNativeNumerals)
            TraditionalPatraHeaderBanner(
                panchang = panchang,
                labels = labels,
                dateLine = "$dayStr $monthStr $yearStr · ${panchang.varaName}",
                eraLine = "${regionalProfile.nativeEraName} $regionalYearStr · ${strings.vikramSamvatLabel} $vikramStr · ${strings.sakaLabel} $sakaStr",
                almanacLine = "${activeAlmanac.nativeName} · ${panchang.hinduMasaName} · ${panchang.pakshaName} · Shaka $shalivahanaStr",
                isSpeakingAudio = audioSpeaker.isSpeakingAudio,
                onToggleAudio = {
                    val speechText = PanchangSuiteEngine.buildAudioPanchangBriefingText(
                        panchang = panchang,
                        language = language,
                        almanacName = activeAlmanac.nativeName
                    )
                    audioSpeaker.toggleSpeak(speechText, language.code)
                },
                onCopyPatra = {
                    val patraText = buildShareablePatraText(
                        panchang = panchang,
                        labels = labels,
                        dateLine = "$dayStr $monthStr $yearStr (${panchang.varaName})",
                        almanacName = activeAlmanac.nativeName,
                        formatText = formatText,
                        tithiLabel = strings.tithiLabel,
                        nakshatraLabel = strings.nakshatraLabel,
                        yogaLabel = strings.yogaLabel,
                        karanaLabel = strings.karanaLabel,
                        sunriseLabel = strings.sunriseLabel,
                        sunsetLabel = strings.sunsetLabel
                    )
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText(labels.traditionalTitle, patraText))
                    Toast.makeText(context, labels.copyPatraLabel, Toast.LENGTH_SHORT).show()
                },
                onDismissSheet = onDismissSheet
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 2. Date Stepping Controls (< Prev Day | Today | Next Day >)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FilledTonalIconButton(
                            onClick = { onStepDateDays(-1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("traditional_panchang_prev_day")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = labels.prevDayLabel
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "$dayStr $monthStr $yearStr",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${panchang.varaName} · ${panchang.hinduMasaName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        TextButton(
                            onClick = onJumpToToday,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("traditional_panchang_today_btn")
                        ) {
                            Text(
                                text = strings.today,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        FilledTonalIconButton(
                            onClick = { onStepDateDays(1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("traditional_panchang_next_day")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = labels.nextDayLabel
                            )
                        }
                    }
                }

                // 3. Inline Regional Language Switcher (Instant Live Script Switching across all 23 Languages)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("traditional_panchang_language_strip"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        FilledTonalButton(
                            onClick = { showPatraLanguageDropdown = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("traditional_panchang_all_languages_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = strings.switchLanguageLabel,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${language.nativeName} (23)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = strings.otherLanguagesOption,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        LanguageSwitcherDropdownMenu(
                            expanded = showPatraLanguageDropdown,
                            activeLanguage = language,
                            onDismiss = { showPatraLanguageDropdown = false },
                            onSelectLanguage = onSelectLanguage,
                            onOpenOtherLanguages = onOpenAllLanguages
                        )
                    }

                    quickLanguages.forEach { itemLang ->
                        val selected = itemLang.code.equals(language.code, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectLanguage(itemLang.code) },
                            label = {
                                Text(
                                    text = itemLang.nativeName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.testTag("traditional_panchang_lang_${itemLang.code}")
                        )
                    }
                }

                // 4. Location, Coordinates & Udaya Sunrise vs Live Moment Anchor Controls
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLocationPicker() }
                        .testTag("traditional_panchang_location_strip")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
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
                                Icon(
                                    imageVector = if (panchang.isGpsLocation) Icons.Rounded.MyLocation else Icons.Rounded.LocationOn,
                                    contentDescription = strings.detectLocation,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = panchang.locationLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${panchang.coordinatesLabel} · ${strings.sunriseLabel} ${formatText(panchang.sunriseTime)} · ${strings.sunsetLabel} ${formatText(panchang.sunsetTime)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = onOpenLocationPicker,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EditLocationAlt,
                                    contentDescription = strings.changeCityLabel,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(strings.changeCityLabel, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !useLiveMomentMode,
                                onClick = { onToggleLiveMomentMode(false) },
                                label = {
                                    Text(
                                        text = "${labels.udayaSunriseLabel} (${formatText(panchang.sunriseTime)})",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.WbTwilight, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            )
                            FilterChip(
                                selected = useLiveMomentMode,
                                onClick = { onToggleLiveMomentMode(true) },
                                label = {
                                    Text(
                                        text = labels.liveMomentLabel,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.CompassCalibration, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            )
                        }
                    }
                }

                // 5. Cosmic Almanac Ribbon: Ayana · Ritu · Solar Noon · Day Length
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PatraMetadataChip(
                        label = labels.ayanaLabel,
                        value = panchang.ayanaName,
                        modifier = Modifier.weight(1f)
                    )
                    PatraMetadataChip(
                        label = labels.rituLabel,
                        value = panchang.rituName,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PatraMetadataChip(
                        label = labels.solarNoonLabel,
                        value = formatText(panchang.solarNoonTime),
                        modifier = Modifier.weight(1f)
                    )
                    PatraMetadataChip(
                        label = labels.dayLengthLabel,
                        value = formatText(panchang.dayLengthLabel),
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // 6. Panchanga — The Five Sacred Limbs (Tithi, Vara, Nakshatra, Yoga, Karana)
                SectionHeaderRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = labels.fiveLimbsTitle,
                    tint = MaterialTheme.colorScheme.primary
                )

                TraditionalFiveLimbsGrid(
                    panchang = panchang,
                    language = language,
                    useNativeNumerals = useNativeNumerals,
                    labels = labels,
                    tithiLabel = strings.tithiLabel,
                    nakshatraLabel = strings.nakshatraLabel,
                    yogaLabel = strings.yogaLabel,
                    karanaLabel = strings.karanaLabel,
                    formatText = formatText
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // 6b. Daily Vedic Panchang Detail View (Tithi Deity/Group, Nakshatra Ruler/Gana, Yoga Nature, Karana Type & Bhadra, Rahu Kalam Spotlight & Daylight Spectrum)
                RahuKalamAndDaylightSpectrumCard(
                    panchang = panchang,
                    detail = vedicDetail,
                    language = language,
                    useNativeNumerals = useNativeNumerals
                )

                VedicFourLimbsDetailSection(
                    panchang = panchang,
                    detail = vedicDetail,
                    language = language,
                    useNativeNumerals = useNativeNumerals
                )

                InteractiveVedicTimingsLedger(
                    panchang = panchang,
                    detail = vedicDetail,
                    language = language,
                    useNativeNumerals = useNativeNumerals
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // 6c. Interactive Planetary Positions (Sidereal Zodiac Wheel, Kundli & Gochar Transit Diagrams)
                VedicPlanetaryDiagramsCard(
                    year = selectedDate.year,
                    monthOneBased = selectedDate.month,
                    day = selectedDate.day,
                    language = language
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // 7. Auspicious Timings (Shubh Muhurat) Ledger
                SectionHeaderRow(
                    icon = Icons.Rounded.WbSunny,
                    title = labels.auspiciousSectionTitle,
                    tint = MaterialTheme.colorScheme.primary
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("traditional_panchang_auspicious_section")
                ) {
                    panchang.auspiciousTimings.forEach { slot ->
                        TimingWindowRow(
                            slot = slot,
                            badgeText = labels.shubhBadge,
                            formattedRange = formatText(slot.timeRange),
                            isAuspicious = true
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // 8. Inauspicious Timings (Ashubh Kaal) Ledger
                SectionHeaderRow(
                    icon = Icons.Rounded.WarningAmber,
                    title = labels.inauspiciousSectionTitle,
                    tint = MaterialTheme.colorScheme.error
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("traditional_panchang_inauspicious_section")
                ) {
                    panchang.inauspiciousTimings.forEach { slot ->
                        TimingWindowRow(
                            slot = slot,
                            badgeText = labels.ashubhBadge,
                            formattedRange = formatText(slot.timeRange),
                            isAuspicious = false
                        )
                    }
                }

                if (onOpenCalendarDay != null) {
                    FilledTonalButton(
                        onClick = onOpenCalendarDay,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("traditional_panchang_open_calendar_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("${strings.navCalendar} · $dayStr $monthStr $yearStr")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TraditionalPanchangBottomSheet(
    selectedDate: CalendarDate,
    panchang: PanchangInfo,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    regionalProfile: RegionalPanjikaProfile,
    activeAlmanac: RegionalAlmanacEdition,
    useLiveMomentMode: Boolean,
    onToggleLiveMomentMode: (Boolean) -> Unit,
    onStepDateDays: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenAllLanguages: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
                .padding(bottom = 28.dp)
        ) {
            TraditionalPanchangView(
                selectedDate = selectedDate,
                panchang = panchang,
                language = language,
                useNativeNumerals = useNativeNumerals,
                regionalProfile = regionalProfile,
                activeAlmanac = activeAlmanac,
                useLiveMomentMode = useLiveMomentMode,
                onToggleLiveMomentMode = onToggleLiveMomentMode,
                onStepDateDays = onStepDateDays,
                onJumpToToday = onJumpToToday,
                onSelectLanguage = onSelectLanguage,
                onOpenAllLanguages = onOpenAllLanguages,
                onOpenLocationPicker = onOpenLocationPicker,
                onDismissSheet = onDismiss
            )
        }
    }
}

@Composable
private fun TraditionalPatraHeaderBanner(
    panchang: PanchangInfo,
    labels: TraditionalPanchangLabels,
    dateLine: String,
    eraLine: String,
    almanacLine: String,
    isSpeakingAudio: Boolean,
    onToggleAudio: () -> Unit,
    onCopyPatra: () -> Unit,
    onDismissSheet: (() -> Unit)?
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val containerStart = MaterialTheme.colorScheme.primaryContainer
    val containerEnd = MaterialTheme.colorScheme.secondaryContainer
    val onContainer = MaterialTheme.colorScheme.onPrimaryContainer

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(containerStart, containerEnd)
                )
            )
    ) {
        // Subtle sacred solar-lunar celestial mandala motif behind the header
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width * 0.86f, size.height * 0.42f)
            val outerRadius = size.height * 0.62f
            drawCircle(
                color = primaryColor.copy(alpha = 0.08f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = tertiaryColor.copy(alpha = 0.12f),
                radius = outerRadius * 0.68f,
                center = center,
                style = Stroke(width = 1.5f)
            )
            // 12 zodiac rays
            for (i in 0 until 12) {
                val angle = (i * 30.0) * PI / 180.0
                val inner = Offset(
                    center.x + (outerRadius * 0.48f) * cos(angle).toFloat(),
                    center.y + (outerRadius * 0.48f) * sin(angle).toFloat()
                )
                val outer = Offset(
                    center.x + (outerRadius * 0.92f) * cos(angle).toFloat(),
                    center.y + (outerRadius * 0.92f) * sin(angle).toFloat()
                )
                drawLine(
                    color = primaryColor.copy(alpha = 0.11f),
                    start = inner,
                    end = outer,
                    strokeWidth = 1.5f
                )
            }
            // Dynamic Moon phase disc reflecting current lunar elongation (0° New .. 180° Full)
            val moonRadius = outerRadius * 0.24f
            val illumination = ((1.0 - cos(Math.toRadians(panchang.elongationDeg))) / 2.0).toFloat()
            drawCircle(
                color = primaryColor.copy(alpha = 0.22f + 0.35f * illumination),
                radius = moonRadius,
                center = center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = labels.traditionalTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = onContainer
                    )
                    Text(
                        text = labels.patraSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = onContainer.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleAudio,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("traditional_panchang_audio_btn")
                    ) {
                        Icon(
                            imageVector = if (isSpeakingAudio) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Listen to Panchang",
                            tint = onContainer
                        )
                    }
                    IconButton(
                        onClick = onCopyPatra,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("traditional_panchang_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = labels.copyPatraLabel,
                            tint = onContainer
                        )
                    }
                    if (onDismissSheet != null) {
                        IconButton(
                            onClick = onDismissSheet,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("traditional_panchang_close_sheet_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = onContainer
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = dateLine,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = almanacLine,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = eraLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun TraditionalFiveLimbsGrid(
    panchang: PanchangInfo,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    labels: TraditionalPanchangLabels,
    tithiLabel: String,
    nakshatraLabel: String,
    yogaLabel: String,
    karanaLabel: String,
    formatText: (String) -> String
) {
    val tithiNumStr = language.formatNumber(panchang.tithiNumber, useNativeNumerals)
    val padaStr = language.formatNumber(panchang.nakshatraPada.coerceIn(1, 4), useNativeNumerals)
    val yogaNumStr = language.formatNumber((panchang.yogaIndex + 1).coerceIn(1, 27), useNativeNumerals)
    val karanaNumStr = language.formatNumber((panchang.karanaIndex + 1).coerceIn(1, 60), useNativeNumerals)

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.testTag("traditional_panchang_five_limbs")
    ) {
        // Limb 1 & 2: Tithi + Vara
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PatraLimbTile(
                icon = Icons.Rounded.Brightness3,
                label = tithiLabel,
                value = panchang.tithiName,
                supporting = "${panchang.pakshaName} ($tithiNumStr)",
                transitionText = "${labels.uptoLabel} ${formatText(panchang.tithiEndTimeIst)} → ${panchang.nextTithiName}",
                progressPercent = panchang.tithiProgressPercent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("traditional_limb_tithi")
            )
            PatraLimbTile(
                icon = Icons.Rounded.WbSunny,
                label = labels.varaLabel,
                value = panchang.varaName,
                supporting = panchang.varaLordName,
                transitionText = "${labels.moonSignLabel}: ${panchang.moonRashiName}",
                progressPercent = null,
                modifier = Modifier
                    .weight(1f)
                    .testTag("traditional_limb_vara")
            )
        }

        // Limb 3 & 4: Nakshatra + Yoga
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PatraLimbTile(
                icon = Icons.Rounded.Stars,
                label = nakshatraLabel,
                value = panchang.nakshatraName,
                supporting = "${labels.padaLabel} $padaStr · ${panchang.moonRashiName}",
                transitionText = "${labels.uptoLabel} ${formatText(panchang.nakshatraEndTimeIst)} → ${panchang.nextNakshatraName}",
                progressPercent = panchang.nakshatraProgressPercent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("traditional_limb_nakshatra")
            )
            PatraLimbTile(
                icon = Icons.Rounded.AutoGraph,
                label = yogaLabel,
                value = panchang.yogaName,
                supporting = "#$yogaNumStr · ${labels.sunSignLabel}: ${panchang.sunRashiName}",
                transitionText = "${labels.uptoLabel} ${formatText(panchang.yogaEndTimeIst)} → ${panchang.nextYogaName}",
                progressPercent = panchang.yogaProgressPercent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("traditional_limb_yoga")
            )
        }

        // Limb 5: Karana (full-width balanced foundation bar)
        PatraLimbTile(
            icon = Icons.Rounded.Schedule,
            label = karanaLabel,
            value = panchang.karanaName,
            supporting = "#$karanaNumStr · ${panchang.hinduMasaName}",
            transitionText = "${labels.uptoLabel} ${formatText(panchang.karanaEndTimeIst)} → ${panchang.nextKaranaName}",
            progressPercent = panchang.karanaProgressPercent,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("traditional_limb_karana")
        )
    }
}

@Composable
private fun PatraLimbTile(
    icon: ImageVector,
    label: String,
    value: String,
    supporting: String,
    transitionText: String,
    progressPercent: Int?,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = supporting,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (progressPercent != null) {
                LinearProgressIndicator(
                    progress = { (progressPercent.coerceIn(0, 100) / 100f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
            Text(
                text = transitionText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TimingWindowRow(
    slot: PanchangTimingSlot,
    badgeText: String,
    formattedRange: String,
    isAuspicious: Boolean
) {
    val containerColor = if (isAuspicious) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.36f)
    } else {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.32f)
    }
    val borderColor = if (isAuspicious) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    } else {
        MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
    }
    val badgeBg = if (isAuspicious) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val badgeFg = if (isAuspicious) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("traditional_timing_${slot.kind.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isAuspicious) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = if (isAuspicious) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = slot.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (slot.guidanceNote.isNotBlank()) {
                    Text(
                        text = slot.guidanceNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formattedRange,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isAuspicious) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    maxLines = 1
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PatraMetadataChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    icon: ImageVector,
    title: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun buildShareablePatraText(
    panchang: PanchangInfo,
    labels: TraditionalPanchangLabels,
    dateLine: String,
    almanacName: String,
    formatText: (String) -> String,
    tithiLabel: String,
    nakshatraLabel: String,
    yogaLabel: String,
    karanaLabel: String,
    sunriseLabel: String,
    sunsetLabel: String
): String = buildString {
    appendLine("${labels.traditionalTitle} — $dateLine")
    appendLine("$almanacName · ${panchang.locationLabel} (${panchang.coordinatesLabel})")
    appendLine("${panchang.hinduMasaName} · ${panchang.pakshaName} · ${panchang.ayanaName} · ${panchang.rituName}")
    appendLine("$tithiLabel: ${panchang.tithiName} (${labels.uptoLabel} ${formatText(panchang.tithiEndTimeIst)})")
    appendLine("$nakshatraLabel: ${panchang.nakshatraName} (${labels.uptoLabel} ${formatText(panchang.nakshatraEndTimeIst)})")
    appendLine("$yogaLabel: ${panchang.yogaName} (${labels.uptoLabel} ${formatText(panchang.yogaEndTimeIst)})")
    appendLine("$karanaLabel: ${panchang.karanaName} (${labels.uptoLabel} ${formatText(panchang.karanaEndTimeIst)})")
    appendLine("$sunriseLabel: ${formatText(panchang.sunriseTime)} · $sunsetLabel: ${formatText(panchang.sunsetTime)}")
    appendLine()
    appendLine(labels.auspiciousSectionTitle)
    panchang.auspiciousTimings.forEach { slot ->
        appendLine("• ${slot.title}: ${formatText(slot.timeRange)}")
    }
    appendLine()
    appendLine(labels.inauspiciousSectionTitle)
    panchang.inauspiciousTimings.forEach { slot ->
        appendLine("• ${slot.title}: ${formatText(slot.timeRange)}")
    }
}.trim()
