package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.AyurvedicDosha
import com.example.data.panchang.TrackedVratWindow
import com.example.data.panchang.VratAyurvedicProtocol
import com.example.data.panchang.VratDietMatchSummary
import com.example.data.panchang.VratDietType
import com.example.data.panchang.VratFastingDietGuideEngine
import com.example.data.panchang.VratFastingRecipe
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate

private enum class VratGuideTab(val label: String) {
    RECIPES("Fasting Recipes"),
    AYURVEDIC_DIET("Ayurvedic Diet & Parana")
}

/**
 * Specialized Fasting Recipe & Ayurvedic Diet Guide for Ekadashi, Navratri,
 * and Sankashti Chaturthi vrat observances.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VratFastingDietGuideCard(
    selectedDate: CalendarDate,
    panchang: PanchangInfo,
    vratWindows: List<TrackedVratWindow>,
    checkedIngredientIds: Set<String>,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onToggleIngredient: (String) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedDateIso = selectedDate.toIso()
    val matchSummary = remember(panchang.tithiIndex, panchang.tithiName, panchang.pakshaName, vratWindows, selectedDateIso) {
        VratFastingDietGuideEngine.detectActiveOrNearestVrat(
            panchang = panchang,
            vratWindows = vratWindows,
            selectedDateIso = selectedDateIso
        )
    }

    var selectedVratId by rememberSaveable { mutableStateOf(matchSummary.recommendedVrat.id) }
    var selectedDoshaId by rememberSaveable { mutableStateOf(AyurvedicDosha.TRIDOSHIC.id) }
    var activeTabName by rememberSaveable { mutableStateOf(VratGuideTab.RECIPES.name) }

    // Automatically pre-select today's detected Vrat when user jumps directly onto an active Vrat date
    LaunchedEffect(matchSummary.activeTodayVrat) {
        matchSummary.activeTodayVrat?.let { active ->
            selectedVratId = active.id
        }
    }

    val selectedVrat = VratDietType.entries.firstOrNull { it.id == selectedVratId } ?: VratDietType.EKADASHI
    val selectedDosha = AyurvedicDosha.entries.firstOrNull { it.id == selectedDoshaId } ?: AyurvedicDosha.TRIDOSHIC
    val activeTab = VratGuideTab.entries.firstOrNull { it.name == activeTabName } ?: VratGuideTab.RECIPES

    val protocol = remember(selectedVrat) {
        VratFastingDietGuideEngine.protocolFor(selectedVrat)
    }
    val recipes = remember(selectedVrat, selectedDosha) {
        VratFastingDietGuideEngine.filterRecipes(
            vratType = selectedVrat,
            doshaFilter = selectedDosha
        )
    }
    var expandedRecipeId by remember(selectedVrat, selectedDosha) {
        mutableStateOf(recipes.firstOrNull()?.id)
    }

    val scheme = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.72f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("vrat_fasting_diet_guide_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Title & Ayurvedic Leaf Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = scheme.tertiaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Spa,
                        contentDescription = "Ayurvedic Vrat Diet Guide",
                        tint = scheme.onTertiaryContainer,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Vrat Fasting Recipes & Ayurvedic Guide",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Text(
                        text = selectedVrat.nativeSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Context Banner (Active today or next Ekadashi / Navratri / Sankashti)
            VratMatchContextBanner(
                summary = matchSummary,
                onJumpToDate = onJumpToDate
            )

            // Vrat Tradition Filter Chips (Ekadashi, Navratri, Sankashti Chaturthi)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Select Vrat Tradition",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VratDietType.entries.forEach { vratType ->
                        val isSelected = selectedVrat == vratType
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedVratId = vratType.id },
                            label = { Text(vratType.title, maxLines = 1) },
                            leadingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("vrat_diet_chip_${vratType.id}")
                        )
                    }
                }
            }

            // Ayurvedic Dosha / Prakruti Filter Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Ayurvedic Dosha Focus",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AyurvedicDosha.entries.forEach { dosha ->
                        FilterChip(
                            selected = selectedDosha == dosha,
                            onClick = { selectedDoshaId = dosha.id },
                            label = { Text(dosha.label, maxLines = 1) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("vrat_dosha_chip_${dosha.id}")
                        )
                    }
                }
            }

            // Selected Dosha Personalization Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = scheme.secondaryContainer.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${selectedDosha.label} · ${selectedDosha.sanskritTitle} (${selectedVrat.tithiBadge})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.secondary
                    )
                    Text(
                        text = protocol.doshaGuidance[selectedDosha] ?: selectedDosha.balancingNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurface
                    )
                }
            }

            // Sub-view Switcher: Fasting Recipes vs Ayurvedic Diet & Parana
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VratGuideTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                        border = BorderStroke(
                            1.dp,
                            if (selected) scheme.primary else scheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { activeTabName = tab.name }
                            .testTag("vrat_guide_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (tab == VratGuideTab.RECIPES) {
                                    Icons.Rounded.RestaurantMenu
                                } else {
                                    Icons.Rounded.SelfImprovement
                                },
                                contentDescription = null,
                                tint = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (activeTab == VratGuideTab.RECIPES) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    recipes.forEach { recipe ->
                        VratRecipeDetailCard(
                            recipe = recipe,
                            isExpanded = expandedRecipeId == recipe.id,
                            checkedIngredientIds = checkedIngredientIds,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            onToggleExpand = {
                                expandedRecipeId = if (expandedRecipeId == recipe.id) null else recipe.id
                            },
                            onToggleIngredient = onToggleIngredient
                        )
                    }
                }
            } else {
                AyurvedicVratProtocolSection(protocol = protocol)
            }
        }
    }
}

@Composable
private fun VratMatchContextBanner(
    summary: VratDietMatchSummary,
    onJumpToDate: (CalendarDate) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isActiveToday = summary.activeTodayVrat != null
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isActiveToday) {
            scheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            scheme.surfaceContainerHigh
        },
        border = BorderStroke(
            1.dp,
            if (isActiveToday) scheme.primary.copy(alpha = 0.5f) else scheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vrat_diet_context_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Today,
                    contentDescription = null,
                    tint = if (isActiveToday) scheme.primary else scheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = summary.statusHeadline,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Text(
                        text = summary.statusDetail,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            val matched = summary.matchedWindow
            if (!isActiveToday && matched != null) {
                TextButton(
                    onClick = {
                        onJumpToDate(CalendarDate(matched.year, matched.month, matched.day))
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vrat_diet_jump_date_button")
                ) {
                    Text("View Day")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VratRecipeDetailCard(
    recipe: VratFastingRecipe,
    isExpanded: Boolean,
    checkedIngredientIds: Set<String>,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onToggleExpand: () -> Unit,
    onToggleIngredient: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val checkedCount = recipe.ingredients.count { it.id in checkedIngredientIds }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = scheme.surface,
        border = BorderStroke(
            1.dp,
            if (isExpanded) scheme.primary.copy(alpha = 0.5f) else scheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("vrat_recipe_card_${recipe.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = scheme.primaryContainer
                        ) {
                            Text(
                                text = recipe.mealTiming.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = scheme.tertiaryContainer
                        ) {
                            Text(
                                text = recipe.doshaBenefit.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "${recipe.nativeTitle} · ${
                            language.formatNumber(recipe.prepTimeMinutes, useNativeNumerals)
                        } min · ${
                            language.formatNumber(recipe.servings, useNativeNumerals)
                        } servings",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse recipe" else "Expand recipe",
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Text(
                text = recipe.summary,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )

            Text(
                text = recipe.ayurvedicGunas,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = scheme.tertiary
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = scheme.tertiaryContainer.copy(alpha = 0.36f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Ayurvedic Benefit",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.tertiary
                            )
                            Text(
                                text = recipe.ayurvedicBenefit,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurface
                            )
                        }
                    }

                    Text(
                        text = "Sattvic Ingredients (${
                            language.formatNumber(checkedCount, useNativeNumerals)
                        }/${
                            language.formatNumber(recipe.ingredients.size, useNativeNumerals)
                        } ready)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )

                    recipe.ingredients.forEach { ingredient ->
                        val checked = ingredient.id in checkedIngredientIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleIngredient(ingredient.id) }
                                .testTag("vrat_ing_${ingredient.id}")
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleIngredient(ingredient.id) }
                            )
                            Text(
                                text = ingredient.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (checked) scheme.onSurfaceVariant else scheme.onSurface,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))

                    Text(
                        text = "Preparation Steps",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )

                    recipe.steps.forEachIndexed { idx, step ->
                        Text(
                            text = "${language.formatNumber(idx + 1, useNativeNumerals)}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = scheme.secondaryContainer.copy(alpha = 0.38f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = scheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = recipe.paranaOrOfferingNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AyurvedicVratProtocolSection(
    protocol: VratAyurvedicProtocol
) {
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.testTag("vrat_ayurvedic_protocol_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Philosophy Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = scheme.surface,
            border = BorderStroke(1.dp, scheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${protocol.vratType.title} Philosophy",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )
                Text(
                    text = protocol.fastingPhilosophy,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurface
                )
            }
        }

        // Allowed vs Avoid Side-by-Side (Responsive)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useTwoColumns = maxWidth >= 460.dp
            if (useTwoColumns) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProtocolChecklistCard(
                        title = "Sattvic Phalahar Allowed",
                        items = protocol.recommendedFoods,
                        isAllowed = true,
                        modifier = Modifier.weight(1f)
                    )
                    ProtocolChecklistCard(
                        title = "Avoid During Vrat",
                        items = protocol.strictlyAvoidFoods,
                        isAllowed = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProtocolChecklistCard(
                        title = "Sattvic Phalahar Allowed",
                        items = protocol.recommendedFoods,
                        isAllowed = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ProtocolChecklistCard(
                        title = "Avoid During Vrat",
                        items = protocol.strictlyAvoidFoods,
                        isAllowed = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Ayurvedic Hydration Timeline
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = scheme.surface,
            border = BorderStroke(1.dp, scheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalDrink,
                        contentDescription = null,
                        tint = scheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Ayurvedic Fasting Hydration Schedule",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                }
                protocol.hydrationPlan.forEach { slot ->
                    Text(
                        text = "• $slot",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        // Parana (Breaking the Fast) Protocol
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = scheme.primaryContainer.copy(alpha = 0.4f),
            border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Parana (Fast-Breaking) Protocol",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )
                Text(
                    text = protocol.paranaProtocol,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ProtocolChecklistCard(
    title: String,
    items: List<String>,
    isAllowed: Boolean,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val containerColor = if (isAllowed) {
        scheme.primaryContainer.copy(alpha = 0.34f)
    } else {
        scheme.errorContainer.copy(alpha = 0.34f)
    }
    val accentColor = if (isAllowed) scheme.primary else scheme.error

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isAllowed) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
            items.forEach { entry ->
                Text(
                    text = "• $entry",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurface
                )
            }
        }
    }
}
