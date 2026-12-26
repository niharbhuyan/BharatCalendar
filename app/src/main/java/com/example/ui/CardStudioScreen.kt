package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.CardOverlayTheme
import com.example.data.ai.FestivalGreetingCatalog
import com.example.data.ai.GreetingCardFestival
import com.example.data.ai.GreetingWishTone
import com.example.data.ai.ImageAspectRatioOption
import com.example.data.ai.ImageQualityTier
import com.example.data.ai.ImageResolutionOption
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalCalendarStrings
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.ui.theme.scriptDisplayNameForLanguage
import com.example.viewmodel.GreetingWishUiState
import com.example.viewmodel.ImageStudioUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardStudioScreen(
    language: IndianLanguage,
    allCalendarFestivals: List<GreetingCardFestival>,
    selectedFestival: GreetingCardFestival?,
    greetingTitleText: String,
    greetingMessageText: String,
    recipientName: String,
    senderName: String,
    artStyle: String,
    overlayTheme: CardOverlayTheme,
    greetingWishState: GreetingWishUiState,
    prompt: String,
    qualityTier: ImageQualityTier,
    resolution: ImageResolutionOption,
    aspectRatio: ImageAspectRatioOption,
    uiState: ImageStudioUiState,
    onSelectFestival: (GreetingCardFestival) -> Unit,
    onSyncLanguageDefault: (GreetingCardFestival?) -> Unit,
    onGreetingTitleChange: (String) -> Unit,
    onGreetingMessageChange: (String) -> Unit,
    onRecipientNameChange: (String) -> Unit,
    onSenderNameChange: (String) -> Unit,
    onArtStyleChange: (String) -> Unit,
    onOverlayThemeChange: (CardOverlayTheme) -> Unit,
    onResetWishTemplate: () -> Unit,
    onGenerateAiWish: () -> Unit,
    onPromptChange: (String) -> Unit,
    onQualityTierChange: (ImageQualityTier) -> Unit,
    onResolutionChange: (ImageResolutionOption) -> Unit,
    onAspectRatioChange: (ImageAspectRatioOption) -> Unit,
    onGenerate: (String) -> Unit,
    wishTone: GreetingWishTone = GreetingWishTone.TRADITIONAL_BLESSING,
    traditionalSalutationText: String = "",
    aiWishSuggestions: List<String> = emptyList(),
    artEditInstruction: String = "",
    onWishToneChange: (GreetingWishTone) -> Unit = {},
    onApplyAiWishSuggestion: (String) -> Unit = {},
    onGenerateCompleteAiCard: () -> Unit = {},
    onArtEditInstructionChange: (String) -> Unit = {},
    onRefineArtwork: (String?) -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    onOpenAllLanguages: () -> Unit = {},
    instantTemplate: InstantCardTemplate = InstantCardTemplate.SINDOOR_CRIMSON_LOTUS,
    includePanchangStamp: Boolean = true,
    panchangBadgeLine: String = "",
    onInstantTemplateChange: (InstantCardTemplate) -> Unit = {},
    onIncludePanchangStampChange: (Boolean) -> Unit = {},
    onResetToInstantTemplate: () -> Unit = {}
) {
    val strings = LocalCalendarStrings.current
    val uiLabels = remember(language.code) {
        FestivalGreetingCatalog.uiLabelsFor(language)
    }
    val context = LocalContext.current
    val ultraHd4k = LocalUltraHd4kConfig.current
    var showFestivalPicker by remember { mutableStateOf(false) }
    var activeSharePayload by remember { mutableStateOf<FestivalSharePayload?>(null) }

    val quickFestivals = remember(allCalendarFestivals) {
        allCalendarFestivals.distinctBy { it.defaultName }.take(8)
    }

    val quickLanguages = remember(language.code) {
        val core = IndianLanguageRegistry.allLanguages.filter { it.isCoreFeatured }
        if (core.any { it.code.equals(language.code, ignoreCase = true) }) {
            core
        } else {
            listOf(language) + core
        }
    }

    LaunchedEffect(language.code, allCalendarFestivals.firstOrNull()?.id) {
        onSyncLanguageDefault(allCalendarFestivals.firstOrNull())
    }

    val artStyles = FestivalGreetingCatalog.artStyles

    val headerSection: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.navCardStudio,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (ultraHd4k.enabled || resolution == ImageResolutionOption.SIZE_4K) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.testTag("card_studio_4k_badge")
                    ) {
                        Text(
                            text = "4K Ultra-HD",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Text(
                text = uiLabels.studioSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Native Script Engine: ${scriptDisplayNameForLanguage(language.code)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.testTag("card_studio_script_badge")
            )

            // Inline 23-Language Switcher Strip for Instant Regional Wish & Card Script Switching
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("card_studio_language_strip"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onOpenAllLanguages,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("card_studio_all_languages_button")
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
                        modifier = Modifier.testTag("card_studio_lang_${itemLang.code}")
                    )
                }
            }
        }
    }

    val festivalPickerCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiLabels.step1FestivalTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = selectedFestival?.let {
                                "${it.displayTitle(language.code)} · ${it.dateIso}"
                            } ?: "Tap a festival below or browse calendar",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalButton(
                        onClick = { showFestivalPicker = true },
                        modifier = Modifier.testTag("pick_calendar_festival_button")
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Browse (${allCalendarFestivals.size})")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickFestivals.forEach { fest ->
                        FilterChip(
                            selected = selectedFestival?.id == fest.id,
                            onClick = { onSelectFestival(fest) },
                            label = {
                                Text(
                                    text = fest.displayTitle(language.code),
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quick_festival_chip_${fest.id}")
                        )
                    }
                }

                Text(
                    text = "Or Personal Occasion Presets",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FestivalGreetingCatalog.customOccasionPresets.forEachIndexed { idx, (occasionTitle, wishText) ->
                        val isActive = greetingTitleText.equals(occasionTitle, ignoreCase = true)
                        FilterChip(
                            selected = isActive,
                            onClick = {
                                onGreetingTitleChange(occasionTitle)
                                onGreetingMessageChange(wishText)
                                onPromptChange(
                                    FestivalGreetingCatalog.buildCustomOccasionPrompt(
                                        occasionTitle = occasionTitle,
                                        artStyle = artStyle
                                    )
                                )
                            },
                            label = { Text(occasionTitle, maxLines = 1) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("custom_occasion_chip_$idx")
                        )
                    }
                }

                // One-Tap Complete Firebase AI Greeting Card Button (Localized Wish + Festive Artwork)
                Button(
                    onClick = onGenerateCompleteAiCard,
                    enabled = uiState !is ImageStudioUiState.Loading && greetingWishState !is GreetingWishUiState.Loading,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("generate_complete_ai_card_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = uiLabels.oneTapFullCardButton,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val targetShareFestival = selectedFestival ?: allCalendarFestivals.firstOrNull()
                if (targetShareFestival != null) {
                    OutlinedButton(
                        onClick = {
                            activeSharePayload = FestivalSharePayload.fromGreetingCardFestival(
                                festival = targetShareFestival,
                                language = language,
                                useNativeNumerals = true,
                                state = com.example.data.holidays.IndianState.ALL_INDIA,
                                almanacName = "Bharat Panchang",
                                customTitle = greetingTitleText,
                                customWish = greetingMessageText
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_studio_share_invite_or_card_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Share Calendar Invite (.ics) or Instant Card")
                    }
                }
            }
        }
    }

    val greetingTextCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiLabels.step2WishTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onResetWishTemplate,
                        modifier = Modifier.testTag("reset_wish_template_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Default Wish")
                    }
                }

                // Greeting Tone Selector Chips
                Text(
                    text = uiLabels.wishToneLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GreetingWishTone.entries.forEach { toneOpt ->
                        FilterChip(
                            selected = wishTone == toneOpt,
                            onClick = { onWishToneChange(toneOpt) },
                            label = {
                                Text(
                                    text = toneOpt.localizedLabel(language.code),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            modifier = Modifier.testTag("wish_tone_chip_${toneOpt.name.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = greetingTitleText,
                    onValueChange = onGreetingTitleChange,
                    label = { Text("Festival Heading (${language.nativeName})") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_title_input")
                )

                OutlinedTextField(
                    value = greetingMessageText,
                    onValueChange = onGreetingMessageChange,
                    label = { Text("Custom Greeting Message (${language.nativeName})") },
                    placeholder = { Text("Write a personalized blessing or festive wish in ${language.nativeName}…") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_message_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = recipientName,
                        onValueChange = onRecipientNameChange,
                        label = { Text("To (Optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_recipient_input")
                    )
                    OutlinedTextField(
                        value = senderName,
                        onValueChange = onSenderNameChange,
                        label = { Text("From (Optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_sender_input")
                    )
                }

                FilledTonalButton(
                    onClick = onGenerateAiWish,
                    enabled = greetingWishState !is GreetingWishUiState.Loading,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ai_write_wish_button")
                ) {
                    if (greetingWishState is GreetingWishUiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(uiLabels.aiComposingWishLabel)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(uiLabels.aiComposeWishButton)
                    }
                }

                // Tappable AI Wish Variations returned by Firebase AI structured package
                if (aiWishSuggestions.size > 1) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("ai_wish_suggestions_section")
                    ) {
                        Text(
                            text = uiLabels.aiAlternativesLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        aiWishSuggestions.forEachIndexed { idx, candidate ->
                            val isSelected = greetingMessageText.trim() == candidate.trim()
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(role = Role.Button) { onApplyAiWishSuggestion(candidate) }
                                    .testTag("ai_wish_variation_chip_$idx")
                            ) {
                                Text(
                                    text = candidate,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                if (greetingWishState is GreetingWishUiState.Error) {
                    Text(
                        text = greetingWishState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Text(
                    text = "Card Text Layout",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CardOverlayTheme.entries.forEach { theme ->
                        FilterChip(
                            selected = overlayTheme == theme,
                            onClick = { onOverlayThemeChange(theme) },
                            label = { Text(theme.label) },
                            modifier = Modifier.testTag("card_overlay_${theme.name.lowercase()}")
                        )
                    }
                }

                Text(
                    text = "Instant Festive Backdrop Template",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InstantCardTemplate.entries.forEach { tmpl ->
                        FilterChip(
                            selected = instantTemplate == tmpl,
                            onClick = { onInstantTemplateChange(tmpl) },
                            label = { Text(tmpl.label) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            modifier = Modifier.testTag("card_template_${tmpl.id}")
                        )
                    }
                }

                if (panchangBadgeLine.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Include Panchang Tithi & Muhurat Stamp",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = panchangBadgeLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = includePanchangStamp,
                                onCheckedChange = onIncludePanchangStampChange,
                                modifier = Modifier.testTag("card_studio_panchang_stamp_switch")
                            )
                        }
                    }
                }
            }
        }
    }

    val artworkControlsCard: @Composable () -> Unit = {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = uiLabels.step3ArtTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = prompt,
                    onValueChange = onPromptChange,
                    label = { Text("Festival Artwork Description") },
                    placeholder = { Text("Describe motifs, festive lights, flowers, and mood…") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("art_prompt_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    artStyles.forEach { style ->
                        FilterChip(
                            selected = artStyle == style,
                            onClick = { onArtStyleChange(style) },
                            label = { Text(style) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Text(
                    text = "Quick Festive Motifs (Tap to Add)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FestivalGreetingCatalog.quickArtworkMotifs.forEachIndexed { idx, motif ->
                        val included = prompt.contains(motif, ignoreCase = true)
                        FilterChip(
                            selected = included,
                            onClick = {
                                val next = if (included) {
                                    prompt
                                        .replace(", $motif", "", ignoreCase = true)
                                        .replace("$motif, ", "", ignoreCase = true)
                                        .replace(motif, "", ignoreCase = true)
                                        .trim()
                                } else {
                                    val base = prompt.trim().trimEnd(',', ';')
                                    if (base.isBlank()) {
                                        FestivalGreetingCatalog.buildCustomOccasionPrompt(
                                            occasionTitle = greetingTitleText.ifBlank { selectedFestival?.defaultName.orEmpty() },
                                            artStyle = artStyle,
                                            motifHint = motif
                                        )
                                    } else {
                                        "$base, $motif"
                                    }
                                }
                                onPromptChange(next)
                            },
                            label = { Text(motif, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("card_motif_chip_$idx")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ImageQualityTier.entries.forEach { tier ->
                        FilterChip(
                            selected = qualityTier == tier,
                            onClick = { onQualityTierChange(tier) },
                            label = {
                                Column(modifier = Modifier.padding(vertical = 2.dp)) {
                                    Text(tier.label, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (tier == ImageQualityTier.STUDIO_PRO) "Studio Quality" else "Fast Default",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("image_model_${tier.name.lowercase()}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ImageResolutionOption.entries.forEach { sizeOpt ->
                        FilterChip(
                            selected = resolution == sizeOpt,
                            onClick = { onResolutionChange(sizeOpt) },
                            label = { Text(sizeOpt.label, fontWeight = FontWeight.Bold) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("image_size_${sizeOpt.label.lowercase()}")
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ImageAspectRatioOption.entries.forEach { ratioOpt ->
                        FilterChip(
                            selected = aspectRatio == ratioOpt,
                            onClick = { onAspectRatioChange(ratioOpt) },
                            label = { Text(ratioOpt.label) },
                            modifier = Modifier.testTag("aspect_ratio_${ratioOpt.label.replace(":", "_")}")
                        )
                    }
                }

                Button(
                    onClick = {
                        val base = prompt.trim().ifBlank {
                            selectedFestival?.let {
                                FestivalGreetingCatalog.buildVisualPrompt(it, artStyle)
                            } ?: "Vibrant Indian festive greeting card with brass diyas and marigold garlands in $artStyle aesthetic; clean space for greeting text; no embedded text"
                        }
                        onGenerate(base)
                    },
                    enabled = uiState !is ImageStudioUiState.Loading,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("generate_art_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.generateArtButton} (${resolution.label} · ${aspectRatio.label})")
                }
            }
        }
    }

    val signatureLine = remember(senderName, language.code) {
        FestivalGreetingCatalog.formatSignatureLine(senderName, language.code)
    }
    val dateSubtitleLine = remember(selectedFestival?.dateIso, traditionalSalutationText) {
        listOfNotNull(
            traditionalSalutationText.takeIf { it.isNotBlank() },
            selectedFestival?.dateIso?.takeIf { it.isNotBlank() }
        ).joinToString(" · ")
    }
    val effectivePanchangStamp = remember(includePanchangStamp, panchangBadgeLine) {
        if (includePanchangStamp) panchangBadgeLine else ""
    }
    val brandLogoBitmap = remember(context) {
        runCatching {
            android.graphics.BitmapFactory.decodeResource(
                context.resources,
                com.example.R.drawable.bharat_calendar_emblem_round
            )
        }.getOrNull()
    }
    val instantBackdropBitmap = remember(instantTemplate, aspectRatio, brandLogoBitmap) {
        val (w, h) = when (aspectRatio) {
            ImageAspectRatioOption.RATIO_1_1 -> 1200 to 1200
            ImageAspectRatioOption.RATIO_2_3 -> 1080 to 1620
            ImageAspectRatioOption.RATIO_3_2 -> 1620 to 1080
            ImageAspectRatioOption.RATIO_3_4 -> 1200 to 1600
            ImageAspectRatioOption.RATIO_4_3 -> 1600 to 1200
            ImageAspectRatioOption.RATIO_9_16 -> 1080 to 1920
            ImageAspectRatioOption.RATIO_16_9 -> 1920 to 1080
            ImageAspectRatioOption.RATIO_21_9 -> 2100 to 900
        }
        GreetingCardBitmapRenderer.renderInstantTemplateBackdrop(
            width = w,
            height = h,
            template = instantTemplate,
            logoBitmap = brandLogoBitmap
        )
    }

    val previewCard: @Composable () -> Unit = {
        when (uiState) {
            is ImageStudioUiState.Loading -> {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Creating ${uiState.sizeLabel} greeting card (${uiState.ratioLabel})…",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "${uiState.modelLabel} synthesis typically takes 20–60 seconds.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is ImageStudioUiState.Idle,
            is ImageStudioUiState.Error -> {
                val composedInstantCardBitmap = remember(
                    instantBackdropBitmap,
                    greetingTitleText,
                    greetingMessageText,
                    signatureLine,
                    dateSubtitleLine,
                    overlayTheme,
                    language.code,
                    language.isRtl,
                    ultraHd4k.enabled,
                    resolution,
                    brandLogoBitmap,
                    effectivePanchangStamp
                ) {
                    GreetingCardBitmapRenderer.composePersonalizedCardBitmap(
                        baseArtwork = instantBackdropBitmap,
                        festivalTitle = greetingTitleText,
                        greetingMessage = greetingMessageText,
                        signatureLine = signatureLine,
                        dateSubtitle = dateSubtitleLine,
                        overlayTheme = if (overlayTheme == CardOverlayTheme.ART_ONLY) CardOverlayTheme.FESTIVE_BANNER else overlayTheme,
                        isRtl = language.isRtl,
                        enable4kUpscale = false, // fast live preview; export upscales when ultraHd4k is enabled
                        logoBitmap = brandLogoBitmap,
                        languageCode = language.code,
                        context = context,
                        panchangBadgeLine = effectivePanchangStamp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (uiState is ImageStudioUiState.Error) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("card_studio_error_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = uiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                OutlinedButton(
                                    onClick = {
                                        val base = prompt.trim().ifBlank {
                                            selectedFestival?.let {
                                                FestivalGreetingCatalog.buildVisualPrompt(it, artStyle)
                                            } ?: "Vibrant Indian festive greeting card with brass diyas"
                                        }
                                        onGenerate(base)
                                    }
                                ) {
                                    Text("Retry AI Art")
                                }
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.testTag("instant_card_preview")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Live ${language.nativeName} Card Preview",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "${instantTemplate.label} · ${aspectRatio.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = composedInstantCardBitmap.asImageBitmap(),
                                    contentDescription = "Instant ${language.nativeName} festival greeting card",
                                    contentScale = ContentScale.Fit,
                                    filterQuality = ultraHd4k.filterQuality,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (ultraHd4k.is4kViewport) 440.dp else 360.dp)
                                )
                            }

                            Text(
                                text = "Ready to export & share in ${language.nativeName} script (${if (ultraHd4k.enabled || resolution == ImageResolutionOption.SIZE_4K) "4K UHD PNG" else "HD PNG"}) — or generate custom AI art on the left.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        val exportBitmap = GreetingCardBitmapRenderer.composePersonalizedCardBitmap(
                                            baseArtwork = instantBackdropBitmap,
                                            festivalTitle = greetingTitleText,
                                            greetingMessage = greetingMessageText,
                                            signatureLine = signatureLine,
                                            dateSubtitle = dateSubtitleLine,
                                            overlayTheme = if (overlayTheme == CardOverlayTheme.ART_ONLY) CardOverlayTheme.FESTIVE_BANNER else overlayTheme,
                                            isRtl = language.isRtl,
                                            enable4kUpscale = ultraHd4k.enabled || resolution == ImageResolutionOption.SIZE_4K,
                                            logoBitmap = brandLogoBitmap,
                                            languageCode = language.code,
                                            context = context,
                                            panchangBadgeLine = effectivePanchangStamp
                                        )
                                        val saved = GreetingCardBitmapRenderer.saveGreetingCardToGallery(context, exportBitmap)
                                        Toast.makeText(
                                            context,
                                            if (saved) "Greeting card saved to Photos gallery" else "Unable to save image",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("save_instant_card_gallery_button")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(uiLabels.saveCardLabel)
                                }

                                Button(
                                    onClick = {
                                        val exportBitmap = GreetingCardBitmapRenderer.composePersonalizedCardBitmap(
                                            baseArtwork = instantBackdropBitmap,
                                            festivalTitle = greetingTitleText,
                                            greetingMessage = greetingMessageText,
                                            signatureLine = signatureLine,
                                            dateSubtitle = dateSubtitleLine,
                                            overlayTheme = if (overlayTheme == CardOverlayTheme.ART_ONLY) CardOverlayTheme.FESTIVE_BANNER else overlayTheme,
                                            isRtl = language.isRtl,
                                            enable4kUpscale = ultraHd4k.enabled || resolution == ImageResolutionOption.SIZE_4K,
                                            logoBitmap = brandLogoBitmap,
                                            languageCode = language.code,
                                            context = context,
                                            panchangBadgeLine = effectivePanchangStamp
                                        )
                                        val ok = GreetingCardBitmapRenderer.shareGreetingCard(
                                            context = context,
                                            bitmap = exportBitmap,
                                            festivalTitle = greetingTitleText,
                                            greetingMessage = greetingMessageText
                                        )
                                        if (!ok) {
                                            Toast.makeText(context, "Unable to open share sheet", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("share_instant_card_button")
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(uiLabels.shareCardLabel)
                                }
                            }
                        }
                    }

                    AnimatedStatusReelSection(
                        language = language,
                        instantTemplate = instantTemplate,
                        title = greetingTitleText,
                        message = greetingMessageText,
                        senderName = senderName,
                        panchangStamp = effectivePanchangStamp,
                        generatedBitmap = null
                    )
                }
            }

            is ImageStudioUiState.Success -> {
                val composedCardBitmap = remember(
                    uiState.bitmap,
                    greetingTitleText,
                    greetingMessageText,
                    signatureLine,
                    dateSubtitleLine,
                    overlayTheme,
                    language.code,
                    language.isRtl,
                    ultraHd4k.enabled,
                    resolution,
                    brandLogoBitmap,
                    effectivePanchangStamp
                ) {
                    GreetingCardBitmapRenderer.composePersonalizedCardBitmap(
                        baseArtwork = uiState.bitmap,
                        festivalTitle = greetingTitleText,
                        greetingMessage = greetingMessageText,
                        signatureLine = signatureLine,
                        dateSubtitle = dateSubtitleLine,
                        overlayTheme = overlayTheme,
                        isRtl = language.isRtl,
                        enable4kUpscale = ultraHd4k.enabled || resolution == ImageResolutionOption.SIZE_4K,
                        logoBitmap = brandLogoBitmap,
                        languageCode = language.code,
                        context = context,
                        panchangBadgeLine = effectivePanchangStamp
                    )
                }
                val renderedDimBadge = remember(composedCardBitmap.width, composedCardBitmap.height) {
                    GreetingCardBitmapRenderer.resolutionBadgeFor(composedCardBitmap)
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.testTag("generated_card_preview")
                    ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = composedCardBitmap.asImageBitmap(),
                                contentDescription = "Personalized ${language.nativeName} festival greeting card",
                                contentScale = ContentScale.Fit,
                                filterQuality = ultraHd4k.filterQuality,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (ultraHd4k.is4kViewport) 480.dp else 360.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${uiState.modelLabel} · $renderedDimBadge · ${uiState.ratioLabel} · ${language.nativeName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onResetToInstantTemplate,
                                modifier = Modifier.testTag("switch_to_instant_template_button")
                            ) {
                                Text("Use Template")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    val saved = GreetingCardBitmapRenderer.saveGreetingCardToGallery(context, composedCardBitmap)
                                    Toast.makeText(
                                        context,
                                        if (saved) "Greeting card saved to Photos gallery" else "Unable to save image",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("save_art_gallery_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(uiLabels.saveCardLabel)
                            }

                            Button(
                                onClick = {
                                    val ok = GreetingCardBitmapRenderer.shareGreetingCard(
                                        context = context,
                                        bitmap = composedCardBitmap,
                                        festivalTitle = greetingTitleText,
                                        greetingMessage = greetingMessageText
                                    )
                                    if (!ok) {
                                        Toast.makeText(context, "Unable to open share sheet", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("share_card_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(uiLabels.shareCardLabel)
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                        // Firebase AI Image-to-Image Festive Artwork Refinement Panel
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("card_studio_refine_artwork_panel")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = uiLabels.refineArtworkLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FestivalGreetingCatalog.quickArtworkRefinements.forEachIndexed { idx, preset ->
                                    FilterChip(
                                        selected = artEditInstruction == preset,
                                        onClick = {
                                            onArtEditInstructionChange(preset)
                                            onRefineArtwork(preset)
                                        },
                                        label = {
                                            Text(
                                                text = preset,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier.testTag("quick_refine_chip_$idx")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = artEditInstruction,
                                    onValueChange = onArtEditInstructionChange,
                                    placeholder = { Text(uiLabels.refineArtworkPlaceholder) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("refine_art_input")
                                )
                                FilledTonalButton(
                                    onClick = { onRefineArtwork(artEditInstruction) },
                                    enabled = artEditInstruction.isNotBlank(),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("refine_art_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(uiLabels.refineArtworkButton)
                                }
                            }
                        }
                    }
                }

                AnimatedStatusReelSection(
                    language = language,
                    instantTemplate = instantTemplate,
                    title = greetingTitleText,
                    message = greetingMessageText,
                    senderName = senderName,
                    panchangStamp = effectivePanchangStamp,
                    generatedBitmap = uiState.bitmap
                )
            }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("card_studio_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        val isTwoPane = maxWidth >= 1000.dp
        if (isTwoPane) {
            Row(
                modifier = Modifier
                    .widthIn(max = ultraHd4k.maxContentWidth)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    headerSection()
                    festivalPickerCard()
                    greetingTextCard()
                    artworkControlsCard()
                }
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    previewCard()
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { headerSection() }
                item { festivalPickerCard() }
                item { greetingTextCard() }
                item { artworkControlsCard() }
                item { previewCard() }
            }
        }
    }

    if (showFestivalPicker) {
        FestivalCardPickerDialog(
            festivals = allCalendarFestivals,
            selectedFestivalId = selectedFestival?.id,
            language = language,
            onSelectFestival = onSelectFestival,
            onDismiss = { showFestivalPicker = false }
        )
    }

    activeSharePayload?.let { payload ->
        FestivalShareBottomSheet(
            payload = payload,
            ultraHd4kEnabled = ultraHd4k.enabled,
            initialMode = FestivalShareMode.CALENDAR_INVITE,
            onDismiss = { activeSharePayload = null }
        )
    }
}
