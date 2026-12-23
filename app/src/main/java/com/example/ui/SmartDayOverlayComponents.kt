package com.example.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.firebase.CalendarEvent
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.panchang.IcsCalendarExporter
import com.example.data.panchang.PersonalDayVerdict
import com.example.data.panchang.PersonalizedDayScoreReport
import com.example.data.panchang.ResolvedLunarAnniversary
import com.example.localization.IndianLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun PersonalDayScoreCard(
    report: PersonalizedDayScoreReport,
    onConfigureProfile: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val badgeContainer = when (report.verdict) {
        PersonalDayVerdict.ATI_UTTAM -> MaterialTheme.colorScheme.primaryContainer
        PersonalDayVerdict.SHUBH -> MaterialTheme.colorScheme.tertiaryContainer
        PersonalDayVerdict.MADHYAM -> MaterialTheme.colorScheme.secondaryContainer
        PersonalDayVerdict.CAUTION -> MaterialTheme.colorScheme.errorContainer
    }
    val badgeContent = when (report.verdict) {
        PersonalDayVerdict.ATI_UTTAM -> MaterialTheme.colorScheme.onPrimaryContainer
        PersonalDayVerdict.SHUBH -> MaterialTheme.colorScheme.onTertiaryContainer
        PersonalDayVerdict.MADHYAM -> MaterialTheme.colorScheme.onSecondaryContainer
        PersonalDayVerdict.CAUTION -> MaterialTheme.colorScheme.onErrorContainer
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("personal_day_score_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "Personal Day Favorability",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Personal Day Score · ${report.userRashi.sanskritName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Janma Nakshatra: ${report.userNakshatraName} → Transit: ${report.transitNakshatraName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeContainer
                ) {
                    Text(
                        text = "${report.score}/100 · ${report.verdict.badgeText}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeContent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Compact 4-factor pills (Tarabala, Chandrabala, Panchak, Bhadra)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (report.isTarabalaFavorable) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = "Tarabala: ${report.tarabalaName.substringBefore(" (")}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (report.isTarabalaFavorable) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (report.isChandrabalaFavorable) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = "Chandrabala: House ${report.chandrabalaHouse}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (report.isChandrabalaFavorable) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (report.panchak.isActive) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = if (report.panchak.isActive) "⚠ ${report.panchak.panchakType}" else "Panchak: Clear",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (report.panchak.isActive) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (report.bhadra.isActive) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = if (report.bhadra.isActive) "⚠ Bhadra (${report.bhadra.lokaName.substringBefore(" ")})" else "Bhadra: Clear",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (report.bhadra.isActive) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("personal_day_score_expand_button")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Hide guidance" else "Show detailed Panchak and Bhadra guidance",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (expanded) "Hide Details" else "Panchak & Bhadra Guidance")
                }
                if (onConfigureProfile != null) {
                    FilledTonalButton(
                        onClick = onConfigureProfile,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("personal_day_score_edit_profile_button")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Rashi")
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = report.summaryGuidance,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "• Panchak: ${report.panchak.guidance}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Bhadra (Vishti): ${report.bhadra.guidance}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun LunarTithiUpcomingBanner(
    anniversaries: List<ResolvedLunarAnniversary>,
    lastSyncedDateIso: String,
    onJumpToDateIso: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val upcoming = remember(anniversaries) {
        anniversaries.filter { it.daysUntil in 0..30 }.take(3)
    }
    if (upcoming.isEmpty() && anniversaries.isEmpty()) return

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("lunar_tithi_upcoming_banner")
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = "Auto Lunar Tithi Alerts",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Lunar Tithi Reminders (${anniversaries.size} tracked)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (lastSyncedDateIso.isNotBlank()) "Auto-alerts active" else "Auto-sync",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (upcoming.isEmpty()) {
                val nextOne = anniversaries.first()
                Text(
                    text = "Next Tithi: ${nextOne.record.title} on ${nextOne.nextDateIso} (${nextOne.tithiLabel} · in ${nextOne.daysUntil} days)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                upcoming.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.record.title} (${item.masaLabel} · ${item.pakshaLabel} ${item.tithiLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (item.daysUntil == 0) "Today (${item.nextDateIso})" else "In ${item.daysUntil}d · ${item.nextDateIso}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (onJumpToDateIso != null) {
                            TextButton(
                                onClick = { onJumpToDateIso(item.nextDateIso) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("View")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedStatusReelSection(
    language: IndianLanguage,
    instantTemplate: InstantCardTemplate,
    title: String,
    message: String,
    senderName: String,
    panchangStamp: String,
    generatedBitmap: Bitmap? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedEffect by remember { mutableStateOf(StatusAnimationEffect.GLOWING_DIYAS) }
    var selectedAspect by remember { mutableStateOf(StatusFrameAspect.REEL_STORY_9_16) }
    var isExporting by remember { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "festival_status_reel_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("animated_status_reel_section")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Movie,
                    contentDescription = "Animated Status Reel Maker",
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Animated Festival Status & Reel (GIF)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live looping ${language.nativeName} greeting animation ready for WhatsApp & Instagram",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Live Compose Canvas animated preview using theme gradient / particle overlay
            val previewHeight = if (selectedAspect == StatusFrameAspect.REEL_STORY_9_16) 220.dp else 180.dp
            val topColor = MaterialTheme.colorScheme.primaryContainer
            val bottomColor = MaterialTheme.colorScheme.tertiaryContainer
            val accentColor = MaterialTheme.colorScheme.primary
            val secondaryAccent = MaterialTheme.colorScheme.tertiary

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(previewHeight)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(topColor, bottomColor))),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val angle = phase * 2.0 * PI
                    when (selectedEffect) {
                        StatusAnimationEffect.GLOWING_DIYAS -> {
                            listOf(0.24f, 0.50f, 0.76f).forEachIndexed { idx, rx ->
                                val cx = w * rx
                                val cy = h * 0.82f
                                val pulse = 0.85f + 0.25f * sin(angle + idx * 1.3).toFloat()
                                drawCircle(
                                    color = secondaryAccent.copy(alpha = 0.30f),
                                    radius = 22f * pulse,
                                    center = Offset(cx, cy - 10f)
                                )
                                drawOval(
                                    color = accentColor,
                                    topLeft = Offset(cx - 6f * pulse, cy - 22f * pulse),
                                    size = Size(12f * pulse, 22f * pulse)
                                )
                            }
                        }
                        StatusAnimationEffect.MARIGOLD_PETALS -> {
                            for (i in 0 until 12) {
                                val t = (phase + i * 0.08f) % 1f
                                val x = ((i * 67) % w.toInt().coerceAtLeast(10)).toFloat() + 12f * sin(angle + i).toFloat()
                                val y = t * h
                                drawCircle(
                                    color = if (i % 2 == 0) accentColor.copy(alpha = 0.65f) else secondaryAccent.copy(alpha = 0.65f),
                                    radius = 7f,
                                    center = Offset(x.coerceIn(8f, w - 8f), y)
                                )
                            }
                        }
                        StatusAnimationEffect.COSMIC_NAKSHATRA -> {
                            for (i in 0 until 16) {
                                val sx = ((i * 89 + 23) % w.toInt().coerceAtLeast(20)).toFloat()
                                val sy = ((i * 53 + 17) % h.toInt().coerceAtLeast(20)).toFloat()
                                val tw = 0.35f + 0.65f * (0.5f + 0.5f * sin(angle + i * 0.7).toFloat())
                                drawCircle(
                                    color = accentColor.copy(alpha = tw),
                                    radius = 4.5f * tw + 2f,
                                    center = Offset(sx, sy)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (panchangStamp.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = panchangStamp.take(36),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = title.ifBlank { "Shubh Utsav" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                    Text(
                        text = message.ifBlank { "Auspicious festive blessings in ${language.nativeName}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Animation effect selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusAnimationEffect.entries.forEach { eff ->
                    FilterChip(
                        selected = selectedEffect == eff,
                        onClick = { selectedEffect = eff },
                        label = { Text(eff.label) },
                        modifier = Modifier.testTag("status_effect_${eff.name.lowercase()}")
                    )
                }
            }

            // Aspect ratio selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusFrameAspect.entries.forEach { asp ->
                    FilterChip(
                        selected = selectedAspect == asp,
                        onClick = { selectedAspect = asp },
                        label = { Text(asp.label) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("status_aspect_${asp.name.lowercase()}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    enabled = !isExporting,
                    onClick = {
                        isExporting = true
                        scope.launch {
                            val res = AnimatedGreetingStatusExporter.renderAndShareAnimatedGif(
                                context = context,
                                language = language,
                                template = instantTemplate,
                                effect = selectedEffect,
                                aspect = selectedAspect,
                                title = title,
                                message = message,
                                senderName = senderName,
                                panchangStamp = panchangStamp,
                                backgroundBitmap = generatedBitmap,
                                saveToGalleryInsteadOfShare = true
                            )
                            isExporting = false
                            Toast.makeText(
                                context,
                                res.getOrElse { it.localizedMessage ?: "GIF save failed" },
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("save_animated_status_gif_button")
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Save GIF")
                }

                Button(
                    enabled = !isExporting,
                    onClick = {
                        isExporting = true
                        scope.launch {
                            val res = AnimatedGreetingStatusExporter.renderAndShareAnimatedGif(
                                context = context,
                                language = language,
                                template = instantTemplate,
                                effect = selectedEffect,
                                aspect = selectedAspect,
                                title = title,
                                message = message,
                                senderName = senderName,
                                panchangStamp = panchangStamp,
                                backgroundBitmap = generatedBitmap,
                                saveToGalleryInsteadOfShare = false
                            )
                            isExporting = false
                            res.onFailure { err ->
                                Toast.makeText(
                                    context,
                                    err.localizedMessage ?: "Unable to share animated GIF",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("share_animated_status_gif_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Status GIF")
                }
            }
        }
    }
}

@Composable
fun IcsExportActionDialog(
    language: IndianLanguage,
    selectedState: IndianState,
    displayedYear: Int,
    displayedMonth: Int,
    holidays: List<HolidayRecord>,
    lunarAnniversaries: List<ResolvedLunarAnniversary>,
    personalEvents: List<CalendarEvent>,
    panchangLocationLabel: String,
    latitude: Double?,
    longitude: Double?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isBuilding by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = "Export Calendar")
        },
        title = {
            Text("Export to Google Calendar (.ics)")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Generate standard iCalendar (.ics) bundles in ${language.nativeName} for ${selectedState.displayName}:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    enabled = !isBuilding,
                    onClick = {
                        isBuilding = true
                        scope.launch {
                            val ics = withContext(Dispatchers.Default) {
                                IcsCalendarExporter.buildFestivalsAndVratsIcs(
                                    year = displayedYear,
                                    monthFilterOneBased = null,
                                    state = selectedState,
                                    language = language,
                                    holidays = holidays,
                                    includeVrats = true,
                                    lunarAnniversaries = lunarAnniversaries,
                                    personalEvents = personalEvents
                                )
                            }
                            isBuilding = false
                            IcsCalendarExporter.exportAndShareIcs(
                                context = context,
                                fileName = "bharat_calendar_${selectedState.code}_$displayedYear.ics",
                                icsContent = ics
                            ).onFailure {
                                Toast.makeText(context, "Unable to export .ics file", Toast.LENGTH_SHORT).show()
                            }
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ics_export_year_button")
                ) {
                    Text("Full $displayedYear Festivals, Vrats & Tithis")
                }

                FilledTonalButton(
                    enabled = !isBuilding,
                    onClick = {
                        isBuilding = true
                        scope.launch {
                            val ics = withContext(Dispatchers.Default) {
                                IcsCalendarExporter.buildFestivalsAndVratsIcs(
                                    year = displayedYear,
                                    monthFilterOneBased = displayedMonth,
                                    state = selectedState,
                                    language = language,
                                    holidays = holidays,
                                    includeVrats = true,
                                    lunarAnniversaries = lunarAnniversaries,
                                    personalEvents = personalEvents
                                )
                            }
                            isBuilding = false
                            IcsCalendarExporter.exportAndShareIcs(
                                context = context,
                                fileName = "bharat_month_${displayedYear}_$displayedMonth.ics",
                                icsContent = ics
                            ).onFailure {
                                Toast.makeText(context, "Unable to export .ics file", Toast.LENGTH_SHORT).show()
                            }
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ics_export_month_button")
                ) {
                    Text("Selected Month Festivals & Personal Events")
                }

                OutlinedButton(
                    enabled = !isBuilding,
                    onClick = {
                        isBuilding = true
                        scope.launch {
                            val ics = withContext(Dispatchers.Default) {
                                IcsCalendarExporter.buildMonthlyMuhuratsIcs(
                                    year = displayedYear,
                                    monthOneBased = displayedMonth,
                                    state = selectedState,
                                    language = language,
                                    latitude = latitude,
                                    longitude = longitude,
                                    locationLabel = panchangLocationLabel
                                )
                            }
                            isBuilding = false
                            IcsCalendarExporter.exportAndShareIcs(
                                context = context,
                                fileName = "bharat_muhurats_${displayedYear}_$displayedMonth.ics",
                                icsContent = ics
                            ).onFailure {
                                Toast.makeText(context, "Unable to export Muhurat .ics file", Toast.LENGTH_SHORT).show()
                            }
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ics_export_muhurats_button")
                ) {
                    Text("Monthly Abhijit Muhurat & Rahu Kaal")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
