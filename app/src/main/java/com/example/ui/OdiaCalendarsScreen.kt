package com.example.ui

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.GreetingCardFestival
import com.example.data.holidays.PanchangInfo
import com.example.data.odia.OdiaAutoUpdateState
import com.example.data.odia.OdiaCalendarCatalog
import com.example.data.odia.OdiaFestivalCategory
import com.example.data.odia.OdiaFestivalRecord
import com.example.data.odia.OdiaPanjikaEdition
import com.example.data.odia.OdiaYearMetadata
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalCalendarStrings
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.viewmodel.CalendarDate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OdiaCalendarsContent(
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    displayedYear: Int,
    autoUpdateState: OdiaAutoUpdateState,
    editionFilter: OdiaPanjikaEdition?,
    categoryFilter: OdiaFestivalCategory?,
    searchQuery: String,
    festivals: List<OdiaFestivalRecord>,
    odiaMetadata: OdiaYearMetadata,
    editionPanchang: PanchangInfo,
    onYearChange: (Int) -> Unit,
    onSelectEdition: (OdiaPanjikaEdition) -> Unit,
    onEditionFilterChange: (OdiaPanjikaEdition?) -> Unit,
    onCategoryFilterChange: (OdiaFestivalCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onAutoSyncIfNeeded: () -> Unit,
    onSearchWebPanjika: () -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    onVerifyLive: (String) -> Unit,
    onCreateCard: (GreetingCardFestival) -> Unit,
    onExportWallSheet: (OdiaPanjikaEdition, Int, Int, OdiaWallExportScope, String) -> Unit = { _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val strings = LocalCalendarStrings.current
    val ultraHd4k = LocalUltraHd4kConfig.current
    val odiaLang = IndianLanguageRegistry.byCode("or")
    val uriHandler = LocalUriHandler.current
    var showSankrantiCycle by remember { mutableStateOf(false) }
    var activeOdiaSharePayload by remember { mutableStateOf<FestivalSharePayload?>(null) }
    var activeOdiaCardFestival by remember { mutableStateOf<GreetingCardFestival?>(null) }

    LaunchedEffect(Unit) {
        onAutoSyncIfNeeded()
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = if (maxWidth >= 1000.dp) 1180.dp else ultraHd4k.maxContentWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = ultraHd4k.horizontalPadding, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        // Odia Era Metadata & Auto-Update Control Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = "Odia Calendars",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ଓଡ଼ିଆ ପଞ୍ଜିକା · All 8 Odia Calendars",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ଶକାବ୍ଦ ${odiaLang.formatNumber(odiaMetadata.sakabda, true)} · ସାଲ ${
                                    odiaLang.formatNumber(odiaMetadata.odiaSal, true)
                                } · ଅଙ୍କ ${odiaLang.formatNumber(odiaMetadata.gajapatiAnka, true)} · ବିକ୍ରମ ${
                                    odiaLang.formatNumber(odiaMetadata.vikramSamvat, true)
                                }",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(
                        text = "${odiaMetadata.odiaBara} · ${odiaMetadata.odiaMasa} · ${odiaMetadata.odiaRitu} · ${odiaMetadata.ayana}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-Update All Odia Calendars",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            val syncTimeLabel = if (autoUpdateState.lastSyncedEpochMs > 0L) {
                                val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                                "Updated ${fmt.format(Date(autoUpdateState.lastSyncedEpochMs))}"
                            } else {
                                autoUpdateState.lastSyncStatus
                            }
                            Text(
                                text = syncTimeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Switch(
                            checked = autoUpdateState.autoUpdateEnabled,
                            onCheckedChange = onToggleAutoUpdate,
                            modifier = Modifier.testTag("odia_auto_update_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSyncNow,
                            enabled = !autoUpdateState.isSyncing,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("odia_sync_now_button")
                        ) {
                            if (autoUpdateState.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Syncing…", maxLines = 1)
                            } else {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Auto-Update", maxLines = 1)
                            }
                        }

                        OutlinedButton(
                            onClick = onSearchWebPanjika,
                            enabled = !autoUpdateState.isWebSearching,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("odia_live_web_search_button")
                        ) {
                            if (autoUpdateState.isWebSearching) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(6.dp))
                                Text("Searching…", maxLines = 1)
                            } else {
                                Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Search Live", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Live Google Search Grounded Report (when triggered)
        if (autoUpdateState.webSearchReport.isNotBlank() || autoUpdateState.webSearchError != null) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (autoUpdateState.webSearchError != null) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                        }
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (autoUpdateState.webSearchError != null) {
                                "Live Web Search Notice"
                            } else {
                                "Live Google Search · ${autoUpdateState.selectedEdition.odiaName}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = autoUpdateState.webSearchError ?: autoUpdateState.webSearchReport,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (autoUpdateState.webSearchError != null) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        if (autoUpdateState.webSearchSources.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                autoUpdateState.webSearchSources.take(4).forEach { src ->
                                    AssistChip(
                                        onClick = { uriHandler.openUri(src.url) },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(14.dp))
                                        },
                                        label = {
                                            Text(src.title.take(26), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // All 8 Odia Panjika Editions Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "8 Odia Panjika & Calendar Editions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FilterChip(
                        selected = editionFilter == null,
                        onClick = { onEditionFilterChange(null) },
                        label = { Text("All 8") },
                        modifier = Modifier.testTag("odia_edition_all")
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(OdiaPanjikaEdition.entries, key = { it.id }) { edition ->
                        val isActive = edition == autoUpdateState.selectedEdition
                        val isFiltered = editionFilter == edition
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isActive) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                }
                            ),
                            border = BorderStroke(
                                width = if (isActive || isFiltered) 1.5.dp else 1.dp,
                                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .width(226.dp)
                                .clickable {
                                    onSelectEdition(edition)
                                    onEditionFilterChange(if (editionFilter == edition) null else edition)
                                }
                                .testTag("odia_edition_${edition.id}")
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
                                    Text(
                                        text = edition.odiaName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isActive) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "Active edition",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = edition.englishName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${edition.originCity} · ${edition.heritageEra}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = edition.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Authentic Traditional Odia Wall-Calendar Sheet (Radharaman / Biraja / Kohinoor / Jagannath Format)
        item {
            OdiaWallSheetCalendarCard(
                displayedYear = displayedYear,
                activeEdition = autoUpdateState.selectedEdition,
                onYearChange = onYearChange,
                onJumpToDate = onJumpToDate,
                onExportWallSheet = onExportWallSheet,
                onShareCellFestival = { cell ->
                    val firstFest = cell.festivals.firstOrNull()
                    if (firstFest != null) {
                        activeOdiaCardFestival = GreetingCardFestival.fromOdiaFestival(firstFest)
                        activeOdiaSharePayload = FestivalSharePayload.fromOdiaFestival(
                            festival = firstFest,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            almanacName = autoUpdateState.selectedEdition.odiaName
                        )
                    } else {
                        val syntheticRecord = OdiaFestivalRecord(
                            id = "odia_day_${cell.dateIso()}",
                            year = cell.year,
                            month = cell.monthOneBased,
                            day = cell.dayOfMonth,
                            englishName = "${cell.panchang.pakshaName} ${cell.panchang.tithiName}",
                            odiaName = "${cell.panchang.pakshaName} ${cell.panchang.tithiName}",
                            odiaMasa = cell.panchang.hinduMasaName,
                            category = OdiaFestivalCategory.PURNIMA_EKADASHI,
                            editions = setOf(autoUpdateState.selectedEdition),
                            ritualNote = "ନକ୍ଷତ୍ର: ${cell.panchang.nakshatraName} · ଯୋଗ: ${cell.panchang.yogaName} · ସୂର୍ଯ୍ୟୋଦୟ: ${cell.panchang.sunriseTime}",
                            timingOrTithiNote = "${cell.panchang.tithiName} · ଅଭିଜିତ ମୁହୂର୍ତ୍ତ ${cell.panchang.abhijitMuhurat}",
                            isGazettedHoliday = cell.isHolidayHighlight
                        )
                        activeOdiaCardFestival = GreetingCardFestival.fromOdiaFestival(syntheticRecord)
                        activeOdiaSharePayload = FestivalSharePayload.fromOdiaFestival(
                            festival = syntheticRecord,
                            language = language,
                            useNativeNumerals = useNativeNumerals,
                            almanacName = autoUpdateState.selectedEdition.odiaName
                        )
                    }
                }
            )
        }

        // Complete Selected Panjika Profile + Daily Almanac Card
        item {
            val active = autoUpdateState.selectedEdition
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${active.odiaName} · ${active.englishName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = active.publisherOrMatha,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Text(
                        text = "System: ${active.astronomicalSystem}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = active.calculationNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        active.primaryFocus.forEach { focus ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = focus,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.WbSunny,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Daily Panjika (${active.originCity})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${editionPanchang.pakshaName} ${editionPanchang.tithiName} · ନକ୍ଷତ୍ର ${editionPanchang.nakshatraName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "ଯୋଗ ${editionPanchang.yogaName} · କରଣ ${editionPanchang.karanaName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "ସୂର୍ଯ୍ୟୋଦୟ ${editionPanchang.sunriseTime} · ସୂର୍ଯ୍ୟାସ୍ତ ${editionPanchang.sunsetTime} · ରାହୁକାଳ ${editionPanchang.rahuKaal}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "ଅଭିଜିତ୍ ମୁହୂର୍ତ୍ତ ${editionPanchang.abhijitMuhurat} · ${odiaMetadata.shubhaKaryaNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Collapsible 12 Odia Sankrantis & Solar Months Reference
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSankrantiCycle = !showSankrantiCycle }
                            .testTag("odia_sankranti_cycle_toggle"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "୧୨ ମାସ ଓ ସଂକ୍ରାନ୍ତି · 12 Odia Sankrantis",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mesha (Pana Sankranti) through Meena Sankranti solar cycle",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (showSankrantiCycle) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle 12 Sankrantis"
                        )
                    }

                    if (showSankrantiCycle) {
                        Spacer(Modifier.height(10.dp))
                        OdiaCalendarCatalog.twelveSankrantis.forEachIndexed { idx, s ->
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${odiaLang.formatNumber(s.order, true)}. ${s.odiaMasaName} · ${s.sankrantiName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = s.approxGregorianWindow,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "${s.solarSignEnglish} — ${s.keyTradition}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (idx < OdiaCalendarCatalog.twelveSankrantis.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
            }
        }

        // Auto-Updated Live Monthly Highlights (from WorkManager / Firebase AI Logic)
        if (autoUpdateState.liveNotes.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Auto-Updated Panjika Highlights",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    autoUpdateState.liveNotes.forEach { note ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                            ),
                            onClick = {
                                parseCalendarDateOrNull(note.dateIso)?.let(onJumpToDate)
                            }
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
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${note.titleOdia} · ${note.titleEnglish}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Text(
                                            text = note.dateIso,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (note.tithiSummary.isNotBlank()) {
                                    Text(
                                        text = note.tithiSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "${note.editionName} — ${note.detail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Year, Search, and Category Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2025, 2026, 2027).forEach { yr ->
                        FilterChip(
                            selected = displayedYear == yr,
                            onClick = { onYearChange(yr) },
                            label = { Text(language.formatNumber(yr, useNativeNumerals)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("Search Odia festivals, Brata, Ekadashi, Sankranti…") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("odia_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = categoryFilter == null,
                        onClick = { onCategoryFilterChange(null) },
                        label = { Text("All") }
                    )
                    OdiaFestivalCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = categoryFilter == cat,
                            onClick = {
                                onCategoryFilterChange(if (categoryFilter == cat) null else cat)
                            },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }
        }

        // Filtered Odia Almanac Festival List
        items(festivals, key = { it.id }) { festival ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                onClick = {
                    onJumpToDate(CalendarDate(festival.year, festival.month, festival.day))
                }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = odiaLang.formatNumber(festival.day, true),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = IndianLanguageRegistry.byCode("en").months
                                        .getOrElse(festival.month - 1) { "" }.take(3),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = festival.odiaName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = festival.englishName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${festival.odiaMasa} · ${festival.category.odiaLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (festival.timingOrTithiNote.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = festival.timingOrTithiNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Text(
                        text = festival.ritualNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        festival.editions.forEach { ed ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (ed == autoUpdateState.selectedEdition) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                            ) {
                                Text(
                                    text = ed.odiaName,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = {
                                activeOdiaCardFestival = GreetingCardFestival.fromOdiaFestival(festival)
                                activeOdiaSharePayload = FestivalSharePayload.fromOdiaFestival(
                                    festival = festival,
                                    language = language,
                                    useNativeNumerals = useNativeNumerals,
                                    almanacName = "${autoUpdateState.selectedEdition.odiaName} (${autoUpdateState.selectedEdition.englishName})"
                                )
                            },
                            label = { Text("Share Invite / Card") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.testTag("odia_festival_share_chip_${festival.id}")
                        )
                        AssistChip(
                            onClick = {
                                onVerifyLive(
                                    "Verify ${festival.year} Odia Panjika (${autoUpdateState.selectedEdition.englishName}, Kohinoor, Biraja, Jagannath, Khadiratna) exact date and Tithi timings for ${festival.englishName} (${festival.odiaName}) in Odisha"
                                )
                            },
                            label = { Text(strings.liveSearchButton) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                        AssistChip(
                            onClick = {
                                onCreateCard(GreetingCardFestival.fromOdiaFestival(festival))
                            },
                            label = { Text(strings.generateArtButton) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
            }
        }
    }
    }

    activeOdiaSharePayload?.let { payload ->
        FestivalShareBottomSheet(
            payload = payload,
            ultraHd4kEnabled = ultraHd4k.enabled,
            onOpenInAiCardStudio = activeOdiaCardFestival?.let { cardFest ->
                { onCreateCard(cardFest) }
            },
            onDismiss = {
                activeOdiaSharePayload = null
                activeOdiaCardFestival = null
            }
        )
    }
}

private fun parseCalendarDateOrNull(dateIso: String): CalendarDate? {
    val parts = dateIso.split("-")
    if (parts.size != 3) return null
    val y = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    val d = parts[2].toIntOrNull() ?: return null
    return if (y in 2025..2027 && m in 1..12 && d in 1..31) CalendarDate(y, m, d) else null
}
