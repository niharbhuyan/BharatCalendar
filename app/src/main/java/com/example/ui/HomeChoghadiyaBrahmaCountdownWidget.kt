package com.example.ui

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.local.GuestCalendarStore
import com.example.data.panchang.BrahmaMuhurtaCountdownState
import com.example.data.panchang.BrahmaMuhurtaStatus
import com.example.data.panchang.ChoghadiyaCountdownState
import com.example.data.panchang.LiveMuhuratCountdownEngine
import com.example.localization.IndianLanguage
import com.example.widget.ChoghadiyaCountdownWidgetProvider
import kotlinx.coroutines.delay

/**
 * Real-time second-ticking Home Dashboard widget displaying:
 * 1. Live active Day/Night Choghadiya countdown (`HH:MM:SS`), progress bar, Planetary Hora, and Next Shubh timer.
 * 2. Live Brahma Muhurta countdown (`HH:MM:SS`) calibrated to local sunrise (active pre-dawn or upcoming).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeChoghadiyaBrahmaCountdownWidget(
    selectedState: IndianState,
    panchang: PanchangInfo,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onOpenChoghadiyaPlanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember(context) { GuestCalendarStore(context) }
    val locationAnchor = remember(panchang.locationLabel, selectedState) {
        store.getSavedLocationAnchor()
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(selectedState, locationAnchor, panchang.locationLabel, language.code) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val snapshot = remember(
        nowMillis,
        selectedState,
        locationAnchor,
        panchang.locationLabel,
        language.code
    ) {
        LiveMuhuratCountdownEngine.computeLiveSnapshot(
            nowMillis = nowMillis,
            state = selectedState,
            latitude = locationAnchor?.latitude,
            longitude = locationAnchor?.longitude,
            locationLabel = panchang.locationLabel,
            language = language
        )
    }

    val scheme = MaterialTheme.colorScheme
    val infiniteTransition = rememberInfiniteTransition(label = "live_muhurat_pulse")
    val liveDotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.72f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_choghadiya_brahma_countdown_widget")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with Live Pulse Pill + Location + Live Clock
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
                        shape = RoundedCornerShape(50),
                        color = if (snapshot.brahmaMuhurta.isActiveNow) {
                            scheme.tertiaryContainer
                        } else {
                            scheme.primaryContainer
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .alpha(liveDotAlpha)
                                    .clip(CircleShape)
                                    .background(
                                        if (snapshot.brahmaMuhurta.isActiveNow) {
                                            scheme.tertiary
                                        } else {
                                            scheme.primary
                                        }
                                    )
                            )
                            Text(
                                text = "LIVE MUHURAT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (snapshot.brahmaMuhurta.isActiveNow) {
                                    scheme.onTertiaryContainer
                                } else {
                                    scheme.onPrimaryContainer
                                }
                            )
                        }
                    }

                    Text(
                        text = snapshot.locationLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = scheme.surfaceContainerHigh
                ) {
                    Text(
                        text = language.formatDigitsInText(
                            snapshot.currentClockTimeLabel,
                            useNativeNumerals
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Title + Quick Sunrise / Rahu Reference Chips
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Chogadiya & Brahma Muhurta Countdown",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Sunrise ${
                            language.formatDigitsInText(
                                snapshot.todayCalendarReport.sunriseLabel,
                                useNativeNumerals
                            )
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                    Text(
                        text = "Rahu ${
                            language.formatDigitsInText(snapshot.rahuKaalLabel, useNativeNumerals)
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Adaptive Dual Countdown Tiles
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val useSideBySide = maxWidth >= 460.dp
                if (useSideBySide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiveChoghadiyaCountdownTile(
                            state = snapshot.choghadiya,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            onClick = onOpenChoghadiyaPlanner,
                            modifier = Modifier.weight(1f)
                        )
                        LiveBrahmaMuhurtaCountdownTile(
                            state = snapshot.brahmaMuhurta,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            onClick = onOpenChoghadiyaPlanner,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiveChoghadiyaCountdownTile(
                            state = snapshot.choghadiya,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            onClick = onOpenChoghadiyaPlanner,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LiveBrahmaMuhurtaCountdownTile(
                            state = snapshot.brahmaMuhurta,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            onClick = onOpenChoghadiyaPlanner,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Actions Row (48.dp minimum touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onOpenChoghadiyaPlanner,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("home_choghadiya_planner_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Full Chogadiya & Hora",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }

                OutlinedButton(
                    onClick = {
                        val requested = ChoghadiyaCountdownWidgetProvider.requestPinWidget(context)
                        if (!requested) {
                            Toast.makeText(
                                context,
                                "Long-press your home screen to add the Bharat Calendar Chogadiya widget.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_pin_countdown_widget_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.AddToHomeScreen,
                        contentDescription = "Pin Choghadiya countdown widget to home screen",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Pin Widget",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveChoghadiyaCountdownTile(
    state: ChoghadiyaCountdownState,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val slot = state.activeSlot
    val accentColor = when {
        slot.overlapsRahuKaal -> scheme.error
        state.isShubh -> scheme.primary
        else -> scheme.error
    }
    val containerColor = when {
        slot.overlapsRahuKaal -> scheme.errorContainer.copy(alpha = 0.34f)
        state.isShubh -> scheme.primaryContainer.copy(alpha = 0.36f)
        else -> scheme.surfaceContainerHigh
    }
    val badgeBg = when {
        slot.overlapsRahuKaal -> scheme.errorContainer
        state.isShubh -> scheme.primaryContainer
        else -> scheme.errorContainer
    }
    val badgeFg = when {
        slot.overlapsRahuKaal -> scheme.onErrorContainer
        state.isShubh -> scheme.onPrimaryContainer
        else -> scheme.onErrorContainer
    }
    val animatedProgress by animateFloatAsState(
        targetValue = state.progressFraction,
        animationSpec = tween(durationMillis = 350),
        label = "choghadiya_progress"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("home_live_choghadiya_tile")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (state.isDaytime) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
                        contentDescription = if (state.isDaytime) "Day Choghadiya" else "Night Choghadiya",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (state.isDaytime) "DAY CHOGADIYA #${slot.indexOneBased}" else "NIGHT CHOGADIYA #${slot.indexOneBased}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg
                ) {
                    Text(
                        text = when {
                            slot.overlapsRahuKaal -> "Rahu Caution"
                            state.isShubh -> "Shubh"
                            else -> "Ashubh"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = slot.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.activeHora.planet.symbol} ${state.activeHora.planet.sanskritName} Hora · ${slot.rulingPlanet.sanskritName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = language.formatDigitsInText(state.countdownLabel, useNativeNumerals),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "remaining",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = accentColor,
                trackColor = scheme.surface,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = language.formatDigitsInText(slot.timeWindowLabel, useNativeNumerals),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
                state.nextShubhSlot?.let { nextSlot ->
                    val nextIn = state.nextShubhStartsInLabel.orEmpty()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Next ${nextSlot.name} in ${
                                language.formatDigitsInText(nextIn, useNativeNumerals)
                            }",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveBrahmaMuhurtaCountdownTile(
    state: BrahmaMuhurtaCountdownState,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val accentColor = if (state.isActiveNow) scheme.tertiary else scheme.secondary
    val containerColor = if (state.isActiveNow) {
        scheme.tertiaryContainer.copy(alpha = 0.45f)
    } else {
        scheme.secondaryContainer.copy(alpha = 0.34f)
    }
    val statusBadgeBg = when (state.status) {
        BrahmaMuhurtaStatus.ACTIVE_NOW -> scheme.tertiaryContainer
        BrahmaMuhurtaStatus.UPCOMING_TODAY -> scheme.secondaryContainer
        BrahmaMuhurtaStatus.UPCOMING_TOMORROW -> scheme.surfaceContainerHighest
    }
    val statusBadgeFg = when (state.status) {
        BrahmaMuhurtaStatus.ACTIVE_NOW -> scheme.onTertiaryContainer
        BrahmaMuhurtaStatus.UPCOMING_TODAY -> scheme.onSecondaryContainer
        BrahmaMuhurtaStatus.UPCOMING_TOMORROW -> scheme.onSurfaceVariant
    }
    val statusText = when (state.status) {
        BrahmaMuhurtaStatus.ACTIVE_NOW -> "ACTIVE NOW"
        BrahmaMuhurtaStatus.UPCOMING_TODAY -> "TODAY PRE-DAWN"
        BrahmaMuhurtaStatus.UPCOMING_TOMORROW -> "TOMORROW"
    }

    val animatedProgress by animateFloatAsState(
        targetValue = if (state.isActiveNow) state.progressFraction else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "brahma_muhurta_progress"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("home_live_brahma_muhurta_tile")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (state.isActiveNow) Icons.Rounded.SelfImprovement else Icons.Rounded.WbTwilight,
                        contentDescription = "Brahma Muhurta",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "BRAHMA MUHURTA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusBadgeBg
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusBadgeFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = language.formatDigitsInText(state.timeWindowLabel, useNativeNumerals),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "96–48m before ${
                            language.formatDigitsInText(state.sunriseLabel, useNativeNumerals)
                        } sunrise",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = language.formatDigitsInText(state.countdownLabel, useNativeNumerals),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface
                    )
                    Text(
                        text = if (state.isActiveNow) "ends in" else "starts in",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            if (state.isActiveNow) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = accentColor,
                    trackColor = scheme.surface,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
            } else {
                LinearProgressIndicator(
                    progress = { 1f },
                    color = accentColor.copy(alpha = 0.28f),
                    trackColor = scheme.surface,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
            }

            Text(
                text = if (state.isActiveNow) {
                    "Sacred window live now · Ideal for Dhyana, Gayatri Japa & Sankalp."
                } else {
                    "Sacred 48-min pre-dawn span for meditation, Vedic study & clarity."
                },
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
