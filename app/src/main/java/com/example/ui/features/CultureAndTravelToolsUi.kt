package com.example.ui.features

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.features.DiasporaCityHub
import com.example.data.features.DiasporaSolarCalculator
import com.example.data.features.LifestyleFeatureCatalogs
import com.example.data.features.OfflinePackMetadata
import com.example.data.features.OfflineRegionalPackManager
import com.example.data.features.RangoliBitmapExporter
import com.example.data.features.RangoliPalettePreset
import com.example.data.features.RangoliPatternStyle
import com.example.data.holidays.IndianState
import com.example.viewmodel.CalendarDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun KidsStoriesAndQuizPanel(
    currentMonth: Int
) {
    val defaultStory = remember(currentMonth) { LifestyleFeatureCatalogs.storyForMonth(currentMonth) }
    var selectedStoryId by remember(defaultStory.id) { mutableStateOf(defaultStory.id) }
    val story = remember(selectedStoryId) {
        LifestyleFeatureCatalogs.FESTIVAL_STORIES.firstOrNull { it.id == selectedStoryId } ?: defaultStory
    }
    var selectedAnswers by remember(story.id) { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    val correctScore = story.quiz.indices.count { idx ->
        selectedAnswers[idx] == story.quiz[idx].correctOptionIndex
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LifestyleFeatureCatalogs.FESTIVAL_STORIES.forEach { pack ->
                FilterChip(
                    selected = pack.id == story.id,
                    onClick = { selectedStoryId = pack.id },
                    label = { Text(pack.festivalTitle.substringBefore(" —"), maxLines = 1) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = story.festivalTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${story.regionLabel} · ${story.readingMinutes} min read",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                story.storyParagraphs.forEach { para ->
                    Text(
                        text = para,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Moral: ${story.moralLesson}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Fun Fact: ${story.funFact}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Text(
            text = "Family Trivia Quiz ($correctScore / ${story.quiz.size})",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        story.quiz.forEachIndexed { qIdx, q ->
            val picked = selectedAnswers[qIdx]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Q${qIdx + 1}. ${q.question}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    q.options.forEachIndexed { optIdx, opt ->
                        val isPicked = picked == optIdx
                        val isCorrect = optIdx == q.correctOptionIndex
                        FilterChip(
                            selected = isPicked,
                            onClick = { selectedAnswers = selectedAnswers + (qIdx to optIdx) },
                            label = {
                                Text(
                                    text = opt + if (isPicked && isCorrect) " ✓" else if (isPicked) " ✗" else "",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        )
                    }
                    if (picked != null) {
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (picked == q.correctOptionIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RangoliStudioPanel(
    style: RangoliPatternStyle,
    palette: RangoliPalettePreset,
    petals: Int,
    stencilMode: Boolean,
    onChangeStyle: (RangoliPatternStyle) -> Unit,
    onChangePalette: (RangoliPalettePreset) -> Unit,
    onChangePetals: (Int) -> Unit,
    onToggleStencil: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val strokeOnly = stencilMode || palette == RangoliPalettePreset.STENCIL_OUTLINE
    val parsedColors = remember(palette) {
        palette.hexColors.map { Color(android.graphics.Color.parseColor(it)) }
    }
    val canvasBg = if (strokeOnly) Color.White else MaterialTheme.colorScheme.surfaceContainerLowest
    val outlineColor = MaterialTheme.colorScheme.onSurface

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Live Procedural Canvas Preview
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = canvasBg,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.2f)
                .testTag("rangoli_live_canvas")
        ) {
            Canvas(modifier = Modifier.padding(16.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val maxR = minOf(size.width, size.height) * 0.46f
                val safePetals = petals.coerceIn(6, 16)

                listOf(1.0f, 0.88f, 0.56f, 0.28f).forEachIndexed { idx, frac ->
                    if (strokeOnly || idx == 0) {
                        drawCircle(
                            color = if (strokeOnly) outlineColor else parsedColors[idx % parsedColors.size],
                            radius = maxR * frac,
                            center = Offset(cx, cy),
                            style = Stroke(width = if (idx == 0) 4f else 2.5f)
                        )
                    } else {
                        drawCircle(
                            color = parsedColors[idx % parsedColors.size].copy(alpha = 0.3f),
                            radius = maxR * frac,
                            center = Offset(cx, cy)
                        )
                    }
                }

                for (i in 0 until safePetals) {
                    val angle = (2.0 * PI * i) / safePetals
                    val nextAngle = (2.0 * PI * (i + 0.5)) / safePetals
                    val innerR = when (style) {
                        RangoliPatternStyle.STAR_KOLAM -> maxR * 0.34f
                        RangoliPatternStyle.DIYA_CHAKRA -> maxR * 0.40f
                        else -> maxR * 0.28f
                    }
                    val outerR = maxR * 0.86f
                    val tip = Offset(cx + (outerR * cos(angle)).toFloat(), cy + (outerR * sin(angle)).toFloat())
                    val s1 = Offset(
                        cx + (innerR * 1.45f * cos(angle - PI / safePetals * 0.55)).toFloat(),
                        cy + (innerR * 1.45f * sin(angle - PI / safePetals * 0.55)).toFloat()
                    )
                    val s2 = Offset(
                        cx + (innerR * 1.45f * cos(angle + PI / safePetals * 0.55)).toFloat(),
                        cy + (innerR * 1.45f * sin(angle + PI / safePetals * 0.55)).toFloat()
                    )
                    val base = Offset(cx + (innerR * cos(angle)).toFloat(), cy + (innerR * sin(angle)).toFloat())
                    val path = Path().apply {
                        moveTo(base.x, base.y)
                        quadraticTo(s1.x, s1.y, tip.x, tip.y)
                        quadraticTo(s2.x, s2.y, base.x, base.y)
                        close()
                    }
                    if (strokeOnly) {
                        drawPath(path = path, color = outlineColor, style = Stroke(width = 3f))
                    } else {
                        drawPath(path = path, color = parsedColors[i % parsedColors.size])
                        drawPath(path = path, color = Color.White.copy(alpha = 0.55f), style = Stroke(width = 1.8f))
                    }

                    val dot = Offset(cx + (maxR * 0.94f * cos(nextAngle)).toFloat(), cy + (maxR * 0.94f * sin(nextAngle)).toFloat())
                    drawCircle(
                        color = if (strokeOnly) outlineColor else parsedColors[(i + 1) % parsedColors.size],
                        radius = 5f,
                        center = dot,
                        style = if (strokeOnly) Stroke(width = 2f) else androidx.compose.ui.graphics.drawscope.Fill
                    )
                }

                drawCircle(
                    color = if (strokeOnly) outlineColor else parsedColors.first(),
                    radius = maxR * 0.14f,
                    center = Offset(cx, cy),
                    style = if (strokeOnly) Stroke(width = 3f) else androidx.compose.ui.graphics.drawscope.Fill
                )
            }
        }

        // Pattern Style Picker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RangoliPatternStyle.entries.forEach { s ->
                FilterChip(
                    selected = style == s,
                    onClick = { onChangeStyle(s) },
                    label = { Text(s.label, maxLines = 1) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        // Palette Picker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RangoliPalettePreset.entries.forEach { p ->
                FilterChip(
                    selected = palette == p,
                    onClick = { onChangePalette(p) },
                    label = { Text(p.label, maxLines = 1) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        // Symmetry slider + Stencil Outline switch
        Column {
            Text(
                text = "Petal Symmetry: $petals petals",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = petals.toFloat(),
                onValueChange = { onChangePetals(it.toInt().coerceIn(6, 16)) },
                valueRange = 6f..16f,
                steps = 9
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Printable Outline Stencil", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text("Switch to clean black-and-white lines for tracing", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = stencilMode, onCheckedChange = onToggleStencil)
        }

        Button(
            onClick = {
                RangoliBitmapExporter.renderAndShare(
                    context = context,
                    style = style,
                    palette = palette,
                    petals = petals,
                    stencilMode = stencilMode
                ).onSuccess { intent ->
                    runCatching { context.startActivity(Intent.createChooser(intent, "Share Rangoli Pattern")) }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("rangoli_share_png_button")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (strokeOnly) "Export Printable Stencil PNG" else "Share High-DPI Rangoli PNG")
        }
    }
}

@Composable
fun TempleDirectoryPanel(
    activeState: IndianState
) {
    var query by remember { mutableStateOf("") }
    val allTemples = remember(activeState) {
        LifestyleFeatureCatalogs.templesPrioritizedForState(activeState)
    }
    val filtered = remember(allTemples, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) allTemples
        else allTemples.filter {
            it.name.lowercase().contains(q) ||
                it.city.lowercase().contains(q) ||
                it.state.displayName.lowercase().contains(q) ||
                it.deity.lowercase().contains(q)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search temple, city, state, or deity...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        filtered.forEach { temple ->
            val isLocalState = temple.state == activeState
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isLocalState) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, if (isLocalState) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(temple.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (isLocalState) {
                            Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(50)) {
                                Text("Your State", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("${temple.city}, ${temple.state.displayName} · ${temple.deity}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    Text("Aarti: ${temple.dailyAartiTimings}", style = MaterialTheme.typography.bodySmall)
                    Text("Darshan: ${temple.darshanHours} · Festival: ${temple.majorFestivalHighlight}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(temple.processionOrSpecialNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun VratMealPlannerPanel(
    hydrationGlasses: Int,
    checkedGroceryItems: Set<String>,
    onAdjustHydration: (Int) -> Unit,
    onToggleGrocery: (String) -> Unit
) {
    var selectedPlanId by remember { mutableStateOf(LifestyleFeatureCatalogs.VRAT_PLANS.first().id) }
    val plan = remember(selectedPlanId) {
        LifestyleFeatureCatalogs.VRAT_PLANS.firstOrNull { it.id == selectedPlanId }
            ?: LifestyleFeatureCatalogs.VRAT_PLANS.first()
    }
    val progress = (hydrationGlasses.toFloat() / plan.targetHydrationGlasses.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LifestyleFeatureCatalogs.VRAT_PLANS.forEach { p ->
                FilterChip(
                    selected = p.id == plan.id,
                    onClick = { selectedPlanId = p.id },
                    label = { Text(p.fastName, maxLines = 1) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        // Hydration Tracker Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Hydration: $hydrationGlasses / ${plan.targetHydrationGlasses} glasses", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (hydrationGlasses > 0) onAdjustHydration(hydrationGlasses - 1) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Remove glass")
                        }
                        IconButton(onClick = { onAdjustHydration((hydrationGlasses + 1).coerceAtMost(20)) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add glass")
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Text(plan.rulesSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }

        plan.meals.forEach { meal ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(meal.slotName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(meal.timeHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(meal.dishTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(meal.ingredientsSummary, style = MaterialTheme.typography.bodySmall)
                    Text(meal.nutritionNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Text("Fast-Friendly Grocery Checklist", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        plan.groceryItems.forEach { item ->
            val key = "${plan.id}::$item"
            val checked = key in checkedGroceryItems
            Surface(
                onClick = { onToggleGrocery(key) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked, onCheckedChange = { onToggleGrocery(key) })
                    Text(item, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun OfflineRegionalPacksPanel(
    activeState: IndianState,
    languageCode: String,
    year: Int
) {
    val context = LocalContext.current
    var packs by remember { mutableStateOf(OfflineRegionalPackManager.listInstalledPacks(context)) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Save a complete offline snapshot of your state's festivals, temple aarti timings, and stories on this device for reliable travel and village use.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = {
                OfflineRegionalPackManager.saveOrUpdatePack(
                    context = context,
                    state = activeState,
                    languageCode = languageCode,
                    year = year
                )
                packs = OfflineRegionalPackManager.listInstalledPacks(context)
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("offline_pack_save_button")
        ) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Save/Update ${activeState.displayName} ($year · ${languageCode.uppercase()})")
        }

        if (packs.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No offline packs saved yet. Tap above to save your active region & language.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            packs.forEach { pack: OfflinePackMetadata ->
                val kb = (pack.fileSizeBytes / 1024.0).coerceAtLeast(0.1)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${pack.stateDisplayName} (${pack.languageCode.uppercase()} · ${pack.year})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${pack.holidaysCount} festivals · ${pack.templesCount} temples · ${String.format("%.1f KB", kb)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(
                            onClick = {
                                OfflineRegionalPackManager.deletePack(context, pack.stateCode, pack.languageCode, pack.year)
                                packs = OfflineRegionalPackManager.listInstalledPacks(context)
                            }
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete offline pack", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiasporaTimeZonePanel(
    selectedDate: CalendarDate,
    autoDetectTimeZone: Boolean,
    selectedHubId: String,
    onToggleAutoDetect: (Boolean) -> Unit,
    onSelectHub: (DiasporaCityHub) -> Unit
) {
    val activeHub = remember(autoDetectTimeZone, selectedHubId) {
        if (autoDetectTimeZone) {
            DiasporaSolarCalculator.detectMatchingHub()
        } else {
            LifestyleFeatureCatalogs.DIASPORA_HUBS.firstOrNull { it.id == selectedHubId }
                ?: DiasporaSolarCalculator.detectMatchingHub()
        }
    }
    val schedule = remember(activeHub.id, selectedDate) {
        DiasporaSolarCalculator.calculateForHub(
            hub = activeHub,
            year = selectedDate.year,
            monthOneBased = selectedDate.month,
            day = selectedDate.day
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Auto-Detect Device Time Zone", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text("Recalculates sunrise, sunset & Rahu Kaal while traveling", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = autoDetectTimeZone, onCheckedChange = onToggleAutoDetect)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LifestyleFeatureCatalogs.DIASPORA_HUBS.forEach { hub ->
                FilterChip(
                    selected = hub.id == activeHub.id,
                    onClick = { onSelectHub(hub) },
                    label = { Text("${hub.flagEmoji} ${hub.cityName}", maxLines = 1) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("${activeHub.flagEmoji} ${activeHub.cityName}, ${activeHub.countryLabel}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                        Text("${activeHub.timeZoneId} (${schedule.utcOffsetLabel}) · ${schedule.dateIso}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Text("Sunrise: ${schedule.sunriseLocal} · Solar Noon: ${schedule.solarNoonLocal}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                Text("Sunset: ${schedule.sunsetLocal} · Day Length: ${schedule.dayLengthLabel}", style = MaterialTheme.typography.bodySmall)
                Text("Abhijit Muhurat: ${schedule.abhijitMuhuratLocal}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Avoid Rahu Kaal: ${schedule.rahuKaalLocal}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }
    }
}
