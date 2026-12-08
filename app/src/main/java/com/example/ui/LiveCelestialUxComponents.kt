package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.AppAutoSyncState
import com.example.data.panchang.RegionalAlmanacEdition
import com.example.data.panchang.RegionalPanjikaProfile
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.ui.theme.AppDarkModeMode
import com.example.ui.theme.AppPaletteStyle
import com.example.ui.theme.CelestialAtmosphereEngine
import com.example.ui.theme.ThemePreferenceStore
import com.example.ui.theme.VedicDayPhase
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/**
 * Slim animated top sync ribbon shown under the TopAppBar whenever any automatic background
 * sync (Panchang, Horoscope, Odia Panjika, or Cloud Calendar) is actively updating.
 */
@Composable
fun TopAutoSyncProgressRibbon(
    isSyncing: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isSyncing,
        enter = fadeIn(tween(180)) + expandVertically(),
        exit = fadeOut(tween(240)) + shrinkVertically(),
        modifier = modifier.fillMaxWidth()
    ) {
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .testTag("top_auto_sync_ribbon"),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        )
    }
}

/**
 * Upgraded auto-updating Celestial Hero Card for CalendarScreen.
 * Automatically updates every 30 seconds to reflect real-time Sun/Moon sky arc position,
 * Vedic day phase colors, live IST clock, active Abhijit/Rahu Kaal status, and countdowns.
 */
@Composable
fun LiveCelestialHeroCard(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    selectedState: IndianState,
    displayedYear: Int,
    displayedMonth: Int,
    selectedDay: Int,
    panchang: PanchangInfo,
    regionalProfile: RegionalPanjikaProfile,
    activeAlmanac: RegionalAlmanacEdition,
    selectedPanjikasByLanguage: Map<String, String>,
    appAutoSyncState: AppAutoSyncState,
    onJumpToToday: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenOtherLanguages: () -> Unit,
    onRequestLocationDetect: () -> Unit,
    onSelectPanjika: (String, String) -> Unit,
    onOpenAllLanguagesPanjikas: () -> Unit,
    onOpenRegionalPanjika: () -> Unit,
    onOpenOdiaCalendars: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalCalendarStrings.current
    val haptics = LocalHapticFeedback.current
    val themePrefs by ThemePreferenceStore.state.collectAsStateWithLifecycle()

    var showBannerLanguageMenu by remember { mutableStateOf(false) }
    var showBannerPanjikaMenu by remember { mutableStateOf(false) }

    // Auto-updating 30-second live celestial clock & solar-arc ticker
    var istMinuteNow by remember { mutableIntStateOf(CelestialAtmosphereEngine.currentIstMinuteOfDay()) }
    LaunchedEffect(Unit) {
        while (true) {
            istMinuteNow = CelestialAtmosphereEngine.currentIstMinuteOfDay()
            delay(30_000L)
        }
    }

    val celestial = remember(panchang, istMinuteNow) {
        CelestialAtmosphereEngine.computeLiveSnapshot(panchang, istMinuteNow)
    }

    val pulseTransition = rememberInfiniteTransition(label = "celestial_live_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val skyGradientColors = remember(celestial.phase) {
        when (celestial.phase) {
            VedicDayPhase.BRAHMA_MUHURTA -> listOf(Color(0xFF041438), Color(0xFF102A63), Color(0xFF2B2252))
            VedicDayPhase.PRATAH_DAWN -> listOf(Color(0xFF06255B), Color(0xFF19417E), Color(0xFF8C4A1C))
            VedicDayPhase.PURVAHNA_MORNING -> listOf(Color(0xFF032154), Color(0xFF0B3C7D), Color(0xFF1A5294))
            VedicDayPhase.MADHYAHNA_MIDDAY -> listOf(Color(0xFF04275E), Color(0xFF0E448A), Color(0xFF214E8C))
            VedicDayPhase.SANDHYA_DUSK -> listOf(Color(0xFF081B4B), Color(0xFF3E225B), Color(0xFF7D2E29))
            VedicDayPhase.RATRI_NIGHT -> listOf(Color(0xFF021133), Color(0xFF072154), Color(0xFF0B2A66))
        }
    }

    val muhuratBadgeColor = when {
        celestial.isAbhijitActiveNow -> Color(0xFF14532D)
        celestial.isRahuKaalActiveNow -> Color(0xFF7F1D1D)
        else -> Color(0x40E6B84C)
    }

    Surface(
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.2.dp, Color(0x66E6B84C)),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_celestial_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors = skyGradientColors))
        ) {
            // Custom Canvas live Sun/Moon trajectory arc & twinkling constellation backdrop
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                // Subtle celestial constellation stars
                val starCoords = listOf(
                    0.12f to 0.18f, 0.24f to 0.12f, 0.42f to 0.14f,
                    0.68f to 0.11f, 0.84f to 0.18f, 0.91f to 0.36f,
                    0.55f to 0.24f, 0.77f to 0.29f
                )
                val starAlpha = if (celestial.phase.isNightSky) 0.55f else 0.22f
                starCoords.forEachIndexed { idx, (sx, sy) ->
                    val twinkle = if (idx % 2 == 0) pulseAlpha else (1.25f - pulseAlpha).coerceIn(0.3f, 1f)
                    drawCircle(
                        color = Color(0xFFFFE7A8).copy(alpha = starAlpha * twinkle),
                        radius = if (idx % 3 == 0) 2.4f else 1.5f,
                        center = Offset(w * sx, h * sy)
                    )
                }

                // Golden dashed trajectory arc across upper-right sky
                val arcCenterX = w * 0.72f
                val arcBaseY = h * 0.62f
                val arcRx = w * 0.24f
                val arcRy = h * 0.44f

                val arcPath = Path().apply {
                    for (step in 0..36) {
                        val t = step / 36f
                        val angle = PI * (1.0 - t)
                        val px = arcCenterX + (arcRx * cos(angle)).toFloat()
                        val py = arcBaseY - (arcRy * sin(angle)).toFloat()
                        if (step == 0) moveTo(px, py) else lineTo(px, py)
                    }
                }
                drawPath(
                    path = arcPath,
                    color = Color(0x55F6C65B),
                    style = Stroke(
                        width = 2f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    )
                )

                // Live animated Sun or Moon orb positioned by real-time solar/lunar progress
                val orbAngle = PI * (1.0 - celestial.celestialArcProgress.toDouble())
                val orbX = arcCenterX + (arcRx * cos(orbAngle)).toFloat()
                val orbY = arcBaseY - (arcRy * sin(orbAngle)).toFloat()
                val orbColor = if (celestial.isDaylight) Color(0xFFFFC94D) else Color(0xFFFDE68A)

                drawCircle(
                    color = orbColor.copy(alpha = 0.20f * pulseAlpha),
                    radius = 22f,
                    center = Offset(orbX, orbY)
                )
                drawCircle(
                    color = orbColor.copy(alpha = 0.45f),
                    radius = 12f,
                    center = Offset(orbX, orbY)
                )
                drawCircle(
                    color = orbColor,
                    radius = 7f,
                    center = Offset(orbX, orbY)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Row 1: Crest + Masa/Paksha + Phase + Today pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BharatBrandLogoBadge(
                        size = 42.dp,
                        borderWidth = 1.5.dp,
                        contentDescription = null
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${panchang.hinduMasaName} · ${panchang.pakshaName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${celestial.phase.sanskritTitle} · ${panchang.tithiName} · ${panchang.nakshatraName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFE4A3),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0x66FFE4A3)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                if (themePrefs.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onJumpToToday()
                            }
                            .testTag("today_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Today,
                                contentDescription = strings.today,
                                tint = Color(0xFFFFE4A3),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = strings.today,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Row 2: Live Auto-Updating Cosmic Telemetry Strip (Clock + Muhurat + Countdown + Auto-Sync)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = muhuratBadgeColor,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0x66F6C65B))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            celestial.isAbhijitActiveNow -> Color(0xFF4ADE80)
                                            celestial.isRahuKaalActiveNow -> Color(0xFFF87171)
                                            else -> Color(0xFFF6C65B)
                                        }.copy(alpha = pulseAlpha)
                                    )
                            )
                            Text(
                                text = celestial.liveMuhuratPill,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = Color(0xFFFFE4A3),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${celestial.formattedIstClock} · ${celestial.nextTransitionLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.94f),
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = null,
                                tint = Color(0xFF93C5FD),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (appAutoSyncState.isDailySyncing) "Updating…" else "Auto-Live",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDBEAFE),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Row 3: Quick Interactive Context Chips (Language, Region State, Panjika, Odia Panjika)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Surface(
                            color = Color(0xFFFFE7B8),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showBannerLanguageMenu = true }
                                .testTag("language_picker_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Translate,
                                    contentDescription = strings.languageSettingsTitle,
                                    tint = Color(0xFF331B00),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = language.nativeName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF331B00),
                                    maxLines = 1
                                )
                            }
                        }
                        LanguageSwitcherDropdownMenu(
                            expanded = showBannerLanguageMenu,
                            activeLanguage = language,
                            onDismiss = { showBannerLanguageMenu = false },
                            onSelectLanguage = onSelectLanguage,
                            onOpenOtherLanguages = onOpenOtherLanguages
                        )
                    }

                    Surface(
                        color = Color(0xFFCCFBF1),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onRequestLocationDetect() }
                            .testTag("state_picker_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.LocationOn,
                                contentDescription = strings.detectLocation,
                                tint = Color(0xFF042F2E),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = selectedState.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF042F2E),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box {
                        Surface(
                            color = Color(0xFFD8E6FF),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showBannerPanjikaMenu = true }
                                .testTag("open_regional_panjika_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = activeAlmanac.nativeName,
                                    tint = Color(0xFF001A41),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${activeAlmanac.nativeName} · ${
                                        language.formatNumber(
                                            regionalProfile.eraYearForDate(displayedYear, displayedMonth, selectedDay),
                                            useNativeNumerals
                                        )
                                    }",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF001A41),
                                    maxLines = 1
                                )
                                Icon(
                                    Icons.Rounded.ArrowDropDown,
                                    contentDescription = null,
                                    tint = Color(0xFF001A41),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        PanjikaSwitcherDropdownMenu(
                            expanded = showBannerPanjikaMenu,
                            activeLanguage = language,
                            activeAlmanac = activeAlmanac,
                            selectedPanjikasByLanguage = selectedPanjikasByLanguage,
                            onDismiss = { showBannerPanjikaMenu = false },
                            onSelectPanjika = onSelectPanjika,
                            onOpenAllLanguagesPanjikaMenu = onOpenAllLanguagesPanjikas,
                            onOpenRegionalPanjikaHub = onOpenRegionalPanjika
                        )
                    }

                    Surface(
                        color = Color(0xFFFEF08A),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onOpenOdiaCalendars() }
                            .testTag("open_odia_calendars_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = "Open Odia Panjika calendars",
                                tint = Color(0xFF422006),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "ଓଡ଼ିଆ ପଞ୍ଜିକା (8)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF422006),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Settings card allowing instant customization of the app's Palette Style, Auto-Solar / System
 * Dark Mode behavior, and Tactile Haptic feedback.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceAndUxSettingsCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val prefs by ThemePreferenceStore.state.collectAsStateWithLifecycle()

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("appearance_ux_settings_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Appearance & Adaptive UX",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Adaptive Theme & Celestial UX",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Auto-updating sky atmosphere, palette & tactile haptics",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Color Palette",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppPaletteStyle.entries.forEach { style ->
                    FilterChip(
                        selected = prefs.palette == style,
                        onClick = {
                            if (prefs.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            ThemePreferenceStore.selectPalette(context, style)
                        },
                        label = { Text(style.label) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("palette_chip_${style.name.lowercase()}")
                    )
                }
            }

            Text(
                text = "Light / Dark Mode (Supports Auto-Solar Sunrise–Sunset)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppDarkModeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = prefs.darkMode == mode,
                        onClick = {
                            if (prefs.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            ThemePreferenceStore.selectDarkMode(context, mode)
                        },
                        label = { Text(mode.label) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (mode == AppDarkModeMode.AUTO_SOLAR) {
                                    Icons.Rounded.WbSunny
                                } else {
                                    Icons.Rounded.Brightness4
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("dark_mode_chip_${mode.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Tactile Haptic Feedback",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Subtle vibration on calendar swipes, day taps & tabs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = prefs.hapticsEnabled,
                    onCheckedChange = { ThemePreferenceStore.setHapticsEnabled(context, it) },
                    modifier = Modifier.testTag("haptics_toggle_switch")
                )
            }
        }
    }
}
