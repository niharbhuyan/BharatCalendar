package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TempleHindu
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.holidays.PanchangLocalization
import com.example.data.panchang.BabyNameEntry
import com.example.data.panchang.BabyNameGender
import com.example.data.panchang.LiveTempleNitiStatus
import com.example.data.panchang.NamakaranBabyNameEngine
import com.example.data.panchang.VedicKundaliEngine
import com.example.data.panchang.VedicNumerologyEngine
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate

@Composable
fun NamakaranBabyNameSection(
    language: IndianLanguage,
    selectedDate: CalendarDate,
    favoriteBabyNameIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onAskAi: (String) -> Unit
) {
    var useBirthDateMode by remember { mutableStateOf(true) }
    var birthYearText by remember(selectedDate.year) { mutableStateOf(selectedDate.year.toString()) }
    var birthMonthText by remember(selectedDate.month) { mutableStateOf(selectedDate.month.toString()) }
    var birthDayText by remember(selectedDate.day) { mutableStateOf(selectedDate.day.toString()) }
    var birthHourText by remember { mutableStateOf("08") }
    var birthMinuteText by remember { mutableStateOf("30") }
    var selectedCityIndex by remember { mutableIntStateOf(0) }

    var manualNakshatraIndex by remember { mutableIntStateOf(0) }
    var manualPada by remember { mutableIntStateOf(1) }
    var genderFilter by remember { mutableStateOf(BabyNameGender.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showFavoritesOnly by remember { mutableStateOf(false) }

    val selectedCity = VedicKundaliEngine.CITY_PRESETS[selectedCityIndex.coerceIn(0, VedicKundaliEngine.CITY_PRESETS.lastIndex)]

    val result = remember(
        useBirthDateMode,
        birthYearText,
        birthMonthText,
        birthDayText,
        birthHourText,
        birthMinuteText,
        selectedCityIndex,
        manualNakshatraIndex,
        manualPada,
        language.code,
        genderFilter,
        searchQuery
    ) {
        if (useBirthDateMode) {
            NamakaranBabyNameEngine.computeFromBirthDetails(
                year = birthYearText.toIntOrNull()?.coerceIn(1950, 2035) ?: selectedDate.year,
                monthOneBased = birthMonthText.toIntOrNull()?.coerceIn(1, 12) ?: selectedDate.month,
                day = birthDayText.toIntOrNull()?.coerceIn(1, 31) ?: selectedDate.day,
                hour24 = birthHourText.toIntOrNull()?.coerceIn(0, 23) ?: 8,
                minute = birthMinuteText.toIntOrNull()?.coerceIn(0, 59) ?: 30,
                city = selectedCity,
                language = language,
                genderFilter = genderFilter,
                searchQuery = searchQuery
            )
        } else {
            NamakaranBabyNameEngine.computeFromNakshatraPada(
                nakshatraIndex = manualNakshatraIndex,
                pada = manualPada,
                language = language,
                genderFilter = genderFilter,
                searchQuery = searchQuery
            )
        }
    }

    val displayedNames = remember(result, showFavoritesOnly, favoriteBabyNameIds) {
        val base = if (showFavoritesOnly) {
            NamakaranBabyNameEngine.CURATED_NAMES.filter { it.id in favoriteBabyNameIds }
        } else if (result.matchingNames.isNotEmpty()) {
            (result.matchingNames + result.nakshatraNames).distinctBy { it.id }
        } else {
            result.nakshatraNames
        }
        base
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = useBirthDateMode,
                onClick = { useBirthDateMode = true },
                label = { Text("By Birth Time & City") },
                leadingIcon = { Icon(Icons.Rounded.ChildCare, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("namakaran_mode_birth")
            )
            FilterChip(
                selected = !useBirthDateMode,
                onClick = { useBirthDateMode = false },
                label = { Text("Pick Nakshatra & Pada") },
                modifier = Modifier.testTag("namakaran_mode_manual")
            )
        }

        if (useBirthDateMode) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = birthDayText,
                    onValueChange = { if (it.length <= 2) birthDayText = it.filter(Char::isDigit) },
                    label = { Text("Day") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("namakaran_day_input")
                )
                OutlinedTextField(
                    value = birthMonthText,
                    onValueChange = { if (it.length <= 2) birthMonthText = it.filter(Char::isDigit) },
                    label = { Text("Mon") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("namakaran_month_input")
                )
                OutlinedTextField(
                    value = birthYearText,
                    onValueChange = { if (it.length <= 4) birthYearText = it.filter(Char::isDigit) },
                    label = { Text("Year") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1.3f).testTag("namakaran_year_input")
                )
                OutlinedTextField(
                    value = birthHourText,
                    onValueChange = { if (it.length <= 2) birthHourText = it.filter(Char::isDigit) },
                    label = { Text("Hr") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("namakaran_hour_input")
                )
                OutlinedTextField(
                    value = birthMinuteText,
                    onValueChange = { if (it.length <= 2) birthMinuteText = it.filter(Char::isDigit) },
                    label = { Text("Min") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("namakaran_minute_input")
                )
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VedicKundaliEngine.CITY_PRESETS.take(8).forEachIndexed { idx, preset ->
                    FilterChip(
                        selected = selectedCityIndex == idx,
                        onClick = { selectedCityIndex = idx },
                        label = { Text(preset.name) },
                        modifier = Modifier.testTag("namakaran_city_$idx")
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (0 until 27).forEach { idx ->
                    val label = PanchangLocalization.nakshatraName(language.code, idx)
                    FilterChip(
                        selected = manualNakshatraIndex == idx,
                        onClick = { manualNakshatraIndex = idx },
                        label = { Text(label) },
                        modifier = Modifier.testTag("namakaran_nak_$idx")
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..4).forEach { p ->
                    val syl = NamakaranBabyNameEngine.syllableFor(manualNakshatraIndex, p)
                    FilterChip(
                        selected = manualPada == p,
                        onClick = { manualPada = p },
                        label = { Text("Pada $p ($syl)") },
                        modifier = Modifier.testTag("namakaran_pada_$p")
                    )
                }
            }
        }

        // Auspicious Akshara Banner
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("namakaran_akshara_banner")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${result.nakshatraName} · Pada ${result.pada}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Janma Rashi: ${result.rashiName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "AKSHARA",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = result.recommendedSyllable,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
                Text(
                    text = "All 4 Pada Syllables: ${result.allNakshatraSyllables.joinToString(" · ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = result.sourceSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BabyNameGender.entries.forEach { g ->
                FilterChip(
                    selected = !showFavoritesOnly && genderFilter == g,
                    onClick = {
                        showFavoritesOnly = false
                        genderFilter = g
                    },
                    label = { Text(g.label) },
                    modifier = Modifier.testTag("namakaran_gender_${g.name.lowercase()}")
                )
            }
            FilterChip(
                selected = showFavoritesOnly,
                onClick = { showFavoritesOnly = !showFavoritesOnly },
                label = { Text("Saved (${favoriteBabyNameIds.size})") },
                leadingIcon = { Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("namakaran_favorites_filter")
            )
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search name, syllable, or meaning...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search baby names") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("namakaran_search_input")
        )

        if (displayedNames.isEmpty()) {
            Text(
                text = if (showFavoritesOnly) {
                    "Tap the heart icon on any baby name to save it to your family shortlist."
                } else {
                    "No curated names matched that exact filter — try switching gender or ask Cultural AI below for custom ${result.recommendedSyllable} names."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            displayedNames.take(10).forEach { entry ->
                BabyNameCard(
                    entry = entry,
                    isFavorite = entry.id in favoriteBabyNameIds,
                    isExactPadaSyllable = entry.startingSyllable.equals(result.recommendedSyllable, ignoreCase = true),
                    onToggleFavorite = { onToggleFavorite(entry.id) }
                )
            }
        }

        OutlinedButton(
            onClick = {
                onAskAi(
                    "Suggest 10 auspicious traditional & modern Hindu/Odia/Sanskrit baby names starting with the syllable '${result.recommendedSyllable}' for ${result.nakshatraName} Nakshatra Pada ${result.pada} (${result.rashiName}) with meanings."
                )
            },
            modifier = Modifier.fillMaxWidth().testTag("namakaran_ask_ai_button")
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Ask Cultural AI for More '${result.recommendedSyllable}' Names")
        }
    }
}

@Composable
private fun BabyNameCard(
    entry: BabyNameEntry,
    isFavorite: Boolean,
    isExactPadaSyllable: Boolean,
    onToggleFavorite: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isExactPadaSyllable) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = entry.nativeScript,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${entry.startingSyllable} · ${entry.gender.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = entry.meaning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = entry.tradition,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("favorite_baby_name_${entry.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove ${entry.name} from favorites" else "Save ${entry.name} to favorites",
                    tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LiveTempleNitiSection(
    liveStatuses: List<LiveTempleNitiStatus>,
    onAskAi: (String) -> Unit
) {
    var selectedTempleIndex by remember { mutableIntStateOf(0) }
    val safeStatus = liveStatuses.getOrNull(selectedTempleIndex) ?: liveStatuses.firstOrNull() ?: return

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            liveStatuses.forEachIndexed { idx, status ->
                FilterChip(
                    selected = selectedTempleIndex == idx,
                    onClick = { selectedTempleIndex = idx },
                    label = { Text(status.temple.name.substringBefore(" (")) },
                    leadingIcon = { Icon(Icons.Rounded.TempleHindu, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("temple_select_${status.temple.id}")
                )
            }
        }

        // Live IST Active Niti Hero Card
        Surface(
            color = if (safeStatus.isDarshanOpenNow) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("temple_live_hero_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = safeStatus.temple.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${safeStatus.temple.nativeName} · ${safeStatus.temple.cityAndState}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Surface(
                        color = if (safeStatus.isDarshanOpenNow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (safeStatus.isDarshanOpenNow) "DARSHAN OPEN" else "SEVA / PAHUDA",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (safeStatus.isDarshanOpenNow) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                val active = safeStatus.activeSlot
                Text(
                    text = if (active != null) {
                        "LIVE NOW (${safeStatus.currentIstTimeLabel}): ${active.name}"
                    } else {
                        "Sanctum Resting (${safeStatus.currentIstTimeLabel})"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (active != null) {
                    Text(
                        text = "${active.nativeName} · ${active.timeWindowLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = active.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { safeStatus.activeProgressFraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp)
                    )
                }

                val hrs = safeStatus.minutesUntilNext / 60
                val mins = safeStatus.minutesUntilNext % 60
                val countdown = if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = "Next: ${safeStatus.nextSlot.name} in $countdown (${safeStatus.nextSlot.timeWindowLabel})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Complete Daily Schedule
        Text(
            text = "Daily Niti & Aarti Schedule (IST)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        safeStatus.temple.dailySchedule.forEach { slot ->
            val isActive = safeStatus.activeSlot?.id == slot.id
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = slot.name,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = slot.timeWindowLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "${slot.nativeName} · ${slot.description}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Major Annual Yatras
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            safeStatus.temple.majorYatras.forEach { yatra ->
                AssistChip(
                    onClick = {
                        onAskAi("Share verified dates, rituals, and Darshan tips for $yatra at ${safeStatus.temple.name} (${safeStatus.temple.cityAndState}).")
                    },
                    label = { Text(yatra) },
                    leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
        }
    }
}

@Composable
fun VedicNumerologySection(
    dob: Triple<Int, Int, Int>,
    selectedDate: CalendarDate,
    onUpdateDob: (Int, Int, Int) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit
) {
    var yearText by remember(dob.first) { mutableStateOf(dob.first.toString()) }
    var monthText by remember(dob.second) { mutableStateOf(dob.second.toString()) }
    var dayText by remember(dob.third) { mutableStateOf(dob.third.toString()) }

    val report = remember(dob, selectedDate) {
        VedicNumerologyEngine.computeReport(
            birthYear = dob.first,
            birthMonth = dob.second,
            birthDay = dob.third,
            targetYear = selectedDate.year,
            targetMonth = selectedDate.month,
            selectedDay = selectedDate.day
        )
    }
    val powerDays = remember(report) { report.monthLuckyDays.filter { it.isPowerDay } }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Enter Birth Date (Anka Jyotish)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = dayText,
                onValueChange = {
                    val clean = it.filter(Char::isDigit).take(2)
                    dayText = clean
                    clean.toIntOrNull()?.takeIf { d -> d in 1..31 }?.let { d ->
                        onUpdateDob(dob.first, dob.second, d)
                    }
                },
                label = { Text("Day") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag("numerology_day_input")
            )
            OutlinedTextField(
                value = monthText,
                onValueChange = {
                    val clean = it.filter(Char::isDigit).take(2)
                    monthText = clean
                    clean.toIntOrNull()?.takeIf { m -> m in 1..12 }?.let { m ->
                        onUpdateDob(dob.first, m, dob.third)
                    }
                },
                label = { Text("Month") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag("numerology_month_input")
            )
            OutlinedTextField(
                value = yearText,
                onValueChange = {
                    val clean = it.filter(Char::isDigit).take(4)
                    yearText = clean
                    clean.toIntOrNull()?.takeIf { y -> y in 1920..2035 }?.let { y ->
                        onUpdateDob(y, dob.second, dob.third)
                    }
                },
                label = { Text("Year") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1.3f).testTag("numerology_year_input")
            )
        }

        // Mulank & Bhagyank Cards
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).testTag("numerology_mulank_card")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("MULANK (BIRTH)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("${report.mulank}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("${report.mulankProfile.planetSanskrit} (${report.mulankProfile.planetEnglish})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text(report.mulankProfile.archetype, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).testTag("numerology_bhagyank_card")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("BHAGYANK (DESTINY)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    Text("${report.bhagyank}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text("${report.bhagyankProfile.planetSanskrit} (${report.bhagyankProfile.planetEnglish})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("Personal Year ${selectedDate.year}: #${report.activeYearPersonalNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Selected Date Harmony (${selectedDate.toIso()})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(report.todayHarmonySummary, style = MaterialTheme.typography.bodySmall)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("Lucky Colors: ${report.mulankProfile.luckyColors.joinToString(" · ")}", style = MaterialTheme.typography.bodySmall)
                Text("Favorable Days: ${report.mulankProfile.luckyWeekdays.joinToString(" · ")}", style = MaterialTheme.typography.bodySmall)
                Text("Sacred Remedy: ${report.mulankProfile.rudrakshaAndGem} · ${report.mulankProfile.dailyMantra}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
        }

        Text(
            text = "Personal Power Days This Month (Tap to Jump)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            powerDays.forEach { dayEntry ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (dayEntry.dayOfMonth == selectedDate.day) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    },
                    modifier = Modifier
                        .clickable {
                            onJumpToDate(CalendarDate(selectedDate.year, selectedDate.month, dayEntry.dayOfMonth))
                        }
                        .testTag("numerology_power_day_${dayEntry.dayOfMonth}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${dayEntry.dayOfMonth}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (dayEntry.dayOfMonth == selectedDate.day) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Day #${dayEntry.personalDayNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (dayEntry.dayOfMonth == selectedDate.day) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
