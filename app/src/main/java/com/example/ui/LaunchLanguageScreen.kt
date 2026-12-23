package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.FilterChip
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangLocalization
import com.example.data.panchang.VedicRashi
import com.example.localization.DynamicStringCatalog
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalizationFramework
import com.example.viewmodel.CalendarDate

@Composable
fun LaunchLanguageScreen(
    initialLanguageCode: String,
    initialUseNativeNumerals: Boolean,
    initialState: IndianState = IndianState.ALL_INDIA,
    initialRashiIndex: Int = 0,
    initialNakshatraIndex: Int = 0,
    onRequestLocationDetect: (() -> Unit)? = null,
    onConfirmFullSetup: ((languageCode: String, useNativeNumerals: Boolean, stateCode: String, rashiIndex: Int, nakshatraIndex: Int) -> Unit)? = null,
    onConfirmLanguage: (languageCode: String, useNativeNumerals: Boolean) -> Unit
) {
    var selectedCode by remember { mutableStateOf(initialLanguageCode) }
    var useNativeNumerals by remember { mutableStateOf(initialUseNativeNumerals) }
    var selectedState by remember(initialState) { mutableStateOf(initialState) }
    var selectedRashiIndex by remember { mutableStateOf(initialRashiIndex.coerceIn(0, 11)) }
    var selectedNakshatraIndex by remember { mutableStateOf(initialNakshatraIndex.coerceIn(0, 26)) }
    var setupStep by remember { mutableStateOf(0) } // 0 = Language, 1 = Region & Birth Chart (optional)
    var searchQuery by remember { mutableStateOf("") }
    var showAllScheduled by remember { mutableStateOf(true) }

    val previewLang = remember(selectedCode) { IndianLanguageRegistry.byCode(selectedCode) }
    val previewStrings = remember(selectedCode) { LocalizationFramework.stringsFor(selectedCode) }
    val previewDynamicStrings = remember(selectedCode) { DynamicStringCatalog.forLanguage(selectedCode) }
    val previewDirection = if (previewLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val today = remember { CalendarDate.today() }
    val recommendedStateForLang = remember(selectedCode) {
        IndianState.entries.firstOrNull { it != IndianState.ALL_INDIA && it.primaryLanguageCode.equals(selectedCode, ignoreCase = true) }
            ?: IndianState.ALL_INDIA
    }
    val previewPanchang = remember(selectedCode, today, selectedState) {
        PanchangEngine.computeForDate(
            year = today.year,
            monthOneBased = today.month,
            day = today.day,
            language = previewLang,
            state = selectedState
        )
    }

    val filteredLanguages = remember(searchQuery, showAllScheduled) {
        val base = if (showAllScheduled || searchQuery.isNotBlank()) {
            IndianLanguageRegistry.allLanguages
        } else {
            IndianLanguageRegistry.allLanguages.filter { it.isCoreFeatured }
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base else base.filter {
            it.englishName.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.regionLabel.lowercase().contains(q) ||
                it.scriptName.lowercase().contains(q)
        }
    }

    fun finishOnboarding() {
        if (onConfirmFullSetup != null) {
            onConfirmFullSetup(
                selectedCode,
                useNativeNumerals,
                selectedState.code,
                selectedRashiIndex,
                selectedNakshatraIndex
            )
        } else {
            onConfirmLanguage(selectedCode, useNativeNumerals)
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides previewDirection) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Surface(
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (setupStep == 0) {
                                OutlinedButton(
                                    onClick = {
                                        if (selectedState == IndianState.ALL_INDIA && recommendedStateForLang != IndianState.ALL_INDIA) {
                                            selectedState = recommendedStateForLang
                                        }
                                        setupStep = 1
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .heightIn(min = 52.dp)
                                        .testTag("launch_personalize_chart_button")
                                ) {
                                    Text("State & Rashi", maxLines = 1)
                                }
                                Button(
                                    onClick = { finishOnboarding() },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .testTag("launch_language_continue_button")
                                ) {
                                    Text(
                                        text = "${previewStrings.continueInLanguage} · ${previewLang.nativeName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = previewStrings.continueInLanguage
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { setupStep = 0 },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .heightIn(min = 52.dp)
                                        .testTag("launch_step_back_button")
                                ) {
                                    Text("Back")
                                }
                                Button(
                                    onClick = { finishOnboarding() },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .testTag("launch_language_continue_button")
                                ) {
                                    Text(
                                        text = "Start · ${selectedState.displayName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = previewStrings.continueInLanguage
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                val columns = if (maxWidth >= 660.dp) 3 else 2
                val rows = remember(filteredLanguages, columns) {
                    filteredLanguages.chunked(columns)
                }

                BharatAmbientWatermarkLayer()

                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Editorial Live Preview Hero Card
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_festival_banner_1796584246663),
                                contentDescription = "Indian calendar decorative backdrop",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xE65B0C0C), Color(0xCC7C2D12))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    BharatBrandLogoBadge(
                                        size = 54.dp,
                                        borderWidth = 2.dp,
                                        contentDescription = previewStrings.appTitle
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = previewStrings.appTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFFFFE7C2)
                                        )
                                        Text(
                                            text = previewStrings.chooseLanguageTitle,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }

                                Text(
                                    text = previewStrings.chooseLanguageSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )

                                // Live Sample Preview Pill in Selected Language
                                val previewDay = previewLang.formatNumber(today.day, useNativeNumerals)
                                val previewMonth = previewLang.months.getOrElse(today.month - 1) { "" }
                                val previewYear = previewLang.formatNumber(today.year, useNativeNumerals)
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${previewLang.nativeName} (${previewLang.englishName}) · ${previewDynamicStrings.all23BadgeLabel}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFFFDE68A),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$previewDay $previewMonth $previewYear · ${previewPanchang.hinduMasaName} · ${previewPanchang.tithiName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${previewStrings.navCalendar} · ${previewStrings.navFestivals} · ${previewStrings.navPanjika} · ${previewStrings.panchangTitle}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (setupStep == 0) {
                        // Search + Native Numerals Card
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                    placeholder = { Text(previewDynamicStrings.searchLanguagesPlaceholder) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("launch_language_search")
                                )

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = previewStrings.nativeNumeralsLabel,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "${previewLang.formatNumber(2026, useNativeNumerals)} · ${previewLang.scriptName}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Switch(
                                            checked = useNativeNumerals,
                                            onCheckedChange = { useNativeNumerals = it },
                                            modifier = Modifier.testTag("launch_native_numerals_switch")
                                        )
                                    }
                                }
                            }
                        }

                        // Responsive Grid of Language Selection Cards
                        items(rows) { rowLanguages ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowLanguages.forEach { lang ->
                                    LaunchLanguageCard(
                                        language = lang,
                                        isSelected = lang.code == selectedCode,
                                        useNativeNumerals = useNativeNumerals,
                                        onClick = { selectedCode = lang.code },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowLanguages.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // Toggle All 22 Scheduled Languages
                        if (searchQuery.isBlank()) {
                            item {
                                OutlinedButton(
                                    onClick = { showAllScheduled = !showAllScheduled },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("launch_show_all_languages_button")
                                ) {
                                    Icon(
                                        imageVector = if (showAllScheduled) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (showAllScheduled) {
                                            previewDynamicStrings.featuredFilterLabel
                                        } else {
                                            "${previewStrings.otherLanguagesOption} (${previewDynamicStrings.all23BadgeLabel})"
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        // Step 2: Optional State / Region + Janma Rashi & Nakshatra Personalization
                        item(key = "launch_step_state") {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("launch_state_setup_card")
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocationOn,
                                                contentDescription = "Select State for Holidays & Sunrise",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Column {
                                                Text(
                                                    text = "State & Regional Holidays",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Drives Sunrise/Choghadiya & regional festival alerts",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (onRequestLocationDetect != null) {
                                            OutlinedButton(
                                                onClick = onRequestLocationDetect,
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("launch_gps_detect_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.MyLocation,
                                                    contentDescription = "Detect state using GPS",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text("GPS")
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val featuredStates = buildList {
                                            add(IndianState.ALL_INDIA)
                                            if (recommendedStateForLang != IndianState.ALL_INDIA) {
                                                add(recommendedStateForLang)
                                            }
                                            IndianState.entries.forEach { st ->
                                                if (st !in this) add(st)
                                            }
                                        }
                                        featuredStates.forEach { st ->
                                            FilterChip(
                                                selected = selectedState == st,
                                                onClick = { selectedState = st },
                                                label = { Text(st.displayName) },
                                                modifier = Modifier.testTag("launch_state_chip_${st.code.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "launch_step_kundali") {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("launch_rashi_setup_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = "Janma Rashi and Nakshatra",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Column {
                                            Text(
                                                text = "Janma Rashi & Nakshatra (Optional)",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Personalizes daily Tarabala, Chandrabala, Day Score & Horoscope",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Janma Rashi · ${VedicRashi.byIndex(selectedRashiIndex).sanskritName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        VedicRashi.entries.forEach { rashi ->
                                            FilterChip(
                                                selected = selectedRashiIndex == rashi.indexZeroBased,
                                                onClick = { selectedRashiIndex = rashi.indexZeroBased },
                                                label = { Text("${rashi.nativeSymbol} ${rashi.sanskritName}") },
                                                modifier = Modifier.testTag("launch_rashi_${rashi.indexZeroBased}")
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Janma Nakshatra · ${PanchangLocalization.nakshatraName(selectedCode, selectedNakshatraIndex)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        for (idx in 0 until 27) {
                                            val label = PanchangLocalization.nakshatraName(selectedCode, idx)
                                            FilterChip(
                                                selected = selectedNakshatraIndex == idx,
                                                onClick = { selectedNakshatraIndex = idx },
                                                label = { Text(label) },
                                                modifier = Modifier.testTag("launch_nakshatra_$idx")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LaunchLanguageCard(
    language: IndianLanguage,
    isSelected: Boolean,
    useNativeNumerals: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .heightIn(min = 96.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("launch_lang_${language.code}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = language.nativeName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected ${language.englishName}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = "${language.englishName} · ${language.formatNumber(12, useNativeNumerals)}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = language.regionLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
