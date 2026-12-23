package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.panchang.AuspiciousnessLevel
import com.example.data.panchang.ChoghadiyaHoraEngine
import com.example.data.panchang.DailyPlanningActivity
import com.example.data.panchang.DetailedChoghadiyaSlot
import com.example.data.panchang.HourlyAuspiciousnessSlot
import com.example.data.panchang.IcsCalendarExporter
import com.example.data.panchang.PanchangLocationPreset
import com.example.data.panchang.PersonalizedDayScoreReport
import com.example.data.panchang.PlanetaryHoraSlot
import com.example.localization.IndianLanguage
import com.example.localization.LocalCalendarStrings
import com.example.localization.LocalI18nState
import com.example.ui.theme.LocalUltraHd4kConfig
import com.example.viewmodel.CalendarDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

private enum class ChoghadiyaHoraTabMode(val label: String) {
    CHOGHADIYA("Day & Night"),
    HOURLY_PLANNER("24h Hourly"),
    HORA("Hora (24)")
}

private enum class ChoghadiyaPeriodFilter(val label: String) {
    ALL("All (16)"),
    DAY("Day (8)"),
    NIGHT("Night (8)")
}

private enum class ChoghadiyaQualityFilter(val label: String) {
    ALL("All"),
    AUSPICIOUS("Auspicious"),
    INAUSPICIOUS("Inauspicious")
}

@Composable
fun ChoghadiyaHoraScreen(
    selectedDate: CalendarDate,
    panchang: PanchangInfo,
    language: IndianLanguage,
    selectedState: IndianState,
    onStepDateDays: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onRequestLocationDetect: () -> Unit,
    onSelectLocationPreset: (PanchangLocationPreset) -> Unit,
    onSetCustomLocation: (Double, Double, String, IndianState) -> Unit,
    onSavePlanReminder: (title: String, notes: String, dateIso: String, timeLabel: String) -> Unit,
    personalizedDayScore: PersonalizedDayScoreReport? = null
) {
    val context = LocalContext.current
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val ultraHd = LocalUltraHd4kConfig.current
    val i18n = LocalI18nState.current
    val calendarStrings = LocalCalendarStrings.current
    val today = remember { CalendarDate.today() }
    val isTodayDate = selectedDate == today

    // Live 60-second ticker so active Choghadiya & Hora progress bars stay up to date
    var nowClockMin by remember {
        mutableIntStateOf(
            Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }
        )
    }
    LaunchedEffect(isTodayDate) {
        while (isTodayDate) {
            val now = Calendar.getInstance()
            nowClockMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            delay(60_000L)
        }
    }

    val report = remember(
        selectedDate,
        selectedState,
        panchang.latitude,
        panchang.longitude,
        panchang.locationLabel,
        language.code,
        nowClockMin,
        isTodayDate
    ) {
        ChoghadiyaHoraEngine.computeDayReport(
            year = selectedDate.year,
            monthOneBased = selectedDate.month,
            day = selectedDate.day,
            state = selectedState,
            latitude = panchang.latitude,
            longitude = panchang.longitude,
            locationLabel = panchang.locationLabel,
            language = language,
            nowMinutesFromMidnight = nowClockMin,
            isTodayDate = isTodayDate
        )
    }

    val localizedDateTitle = remember(selectedDate, i18n) {
        val cal = Calendar.getInstance().apply {
            set(selectedDate.year, selectedDate.month - 1, selectedDate.day)
        }
        val weekdayZeroSun = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        i18n.formatFullDate(selectedDate.year, selectedDate.month, selectedDate.day, weekdayZeroSun)
    }

    var activeMode by rememberSaveable { mutableStateOf(ChoghadiyaHoraTabMode.CHOGHADIYA) }
    var periodFilter by rememberSaveable { mutableStateOf(ChoghadiyaPeriodFilter.ALL) }
    var qualityFilter by rememberSaveable { mutableStateOf(ChoghadiyaQualityFilter.ALL) }
    var selectedActivity by rememberSaveable { mutableStateOf(DailyPlanningActivity.ALL) }
    var selectedHour24 by rememberSaveable(selectedDate.toIso()) {
        mutableIntStateOf(if (isTodayDate) (nowClockMin / 60).coerceIn(0, 23) else 9)
    }
    var queryMinuteOfDay by rememberSaveable(selectedDate.toIso()) {
        mutableIntStateOf(if (isTodayDate) nowClockMin else report.sunriseMinutes)
    }
    var showOnlyAuspicious by rememberSaveable { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }

    val selectedHourSlot = report.hourlyPlanner[selectedHour24.coerceIn(0, 23)]
    val topActivityWindows = remember(report, selectedActivity) {
        report.topWindowsFor(selectedActivity, limit = 4)
    }

    val visibleHourlySlots = remember(report.hourlyPlanner, showOnlyAuspicious, selectedActivity) {
        report.hourlyPlanner.filter { slot ->
            val passesAuspicious = !showOnlyAuspicious ||
                slot.level == AuspiciousnessLevel.PEAK_SHUBH ||
                slot.level == AuspiciousnessLevel.SHUBH
            val passesActivity = selectedActivity == DailyPlanningActivity.ALL ||
                slot.primaryChoghadiya.nature in selectedActivity.preferredChoghadiyas ||
                slot.primaryHora.planet in selectedActivity.preferredPlanets
            passesAuspicious && passesActivity
        }
    }

    val filteredDayChoghadiyas = remember(report.dayChoghadiyas, qualityFilter) {
        report.dayChoghadiyas.filter { slot ->
            val isShubh = slot.nature.isAuspicious && !slot.overlapsRahuKaal
            when (qualityFilter) {
                ChoghadiyaQualityFilter.ALL -> true
                ChoghadiyaQualityFilter.AUSPICIOUS -> isShubh
                ChoghadiyaQualityFilter.INAUSPICIOUS -> !isShubh
            }
        }
    }
    val filteredNightChoghadiyas = remember(report.nightChoghadiyas, qualityFilter) {
        report.nightChoghadiyas.filter { slot ->
            val isShubh = slot.nature.isAuspicious && !slot.overlapsRahuKaal
            when (qualityFilter) {
                ChoghadiyaQualityFilter.ALL -> true
                ChoghadiyaQualityFilter.AUSPICIOUS -> isShubh
                ChoghadiyaQualityFilter.INAUSPICIOUS -> !isShubh
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("choghadiya_hora_screen_root"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = ultraHd.maxContentWidth),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Date & Location Header Card
            item(key = "choghadiya_date_header") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onStepDateDays(-1) },
                                modifier = Modifier.testTag("choghadiya_prev_day_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous day")
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = localizedDateTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "☀ ${i18n.formatDigits(report.sunriseLabel)}  ·  ☾ ${i18n.formatDigits(report.sunsetLabel)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = { onStepDateDays(1) },
                                modifier = Modifier.testTag("choghadiya_next_day_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next day")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { showLocationDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("choghadiya_location_button")
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = report.locationLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!isTodayDate) {
                                OutlinedButton(
                                    onClick = onJumpToToday,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("choghadiya_today_button")
                                ) {
                                    Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(calendarStrings.today)
                                }
                            }
                            IconButton(
                                onClick = {
                                    val shareText = buildShareableChoghadiyaText(report, localizedDateTitle)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Daily Chogadiya · $localizedDateTitle")
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Daily Chogadiya Timings"))
                                },
                                modifier = Modifier.testTag("choghadiya_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share daily Chogadiya timings",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    coroutineScope.launch {
                                        val ics = withContext(Dispatchers.Default) {
                                            IcsCalendarExporter.buildMonthlyMuhuratsIcs(
                                                year = selectedDate.year,
                                                monthOneBased = selectedDate.month,
                                                state = selectedState,
                                                language = language,
                                                latitude = panchang.latitude,
                                                longitude = panchang.longitude,
                                                locationLabel = report.locationLabel
                                            )
                                        }
                                        IcsCalendarExporter.exportAndShareIcs(
                                            context = context,
                                            fileName = "bharat_muhurats_${selectedDate.year}_${selectedDate.month}.ics",
                                            icsContent = ics
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("choghadiya_export_ics_button")
                            ) {
                                Text(".ics")
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Brahma: ${report.brahmaMuhuratLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Abhijit: ${report.abhijitLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Rahu: ${report.rahuKaalLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Yamaganda: ${report.yamagandaLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (personalizedDayScore != null) {
                item(key = "choghadiya_personal_day_score") {
                    PersonalDayScoreCard(report = personalizedDayScore)
                }
            }

            // 2. Live Choghadiya & Hora Hero Card
            item(key = "choghadiya_live_hero") {
                LiveChoghadiyaHoraHeroCard(
                    report = report,
                    onSelectPeakHour = { hour ->
                        selectedHour24 = hour
                        queryMinuteOfDay = hour * 60 + 30
                    }
                )
            }

            // 3. Interactive Day & Night Chogadiya Timeline Visualizer
            item(key = "day_night_choghadiya_timeline") {
                ChoghadiyaDayNightTimelineCanvas(
                    report = report,
                    selectedClockMinute = queryMinuteOfDay,
                    onSelectSlotMidpoint = { minute ->
                        queryMinuteOfDay = minute
                        selectedHour24 = (minute / 60).coerceIn(0, 23)
                    }
                )
            }

            // 4. Exact Time Day/Night Muhurat Calculator
            item(key = "exact_time_muhurat_calculator") {
                ChoghadiyaTimeCalculatorCard(
                    report = report,
                    queryMinuteOfDay = queryMinuteOfDay,
                    nowClockMin = nowClockMin,
                    onChangeQueryMinute = { minute ->
                        queryMinuteOfDay = minute
                        selectedHour24 = (minute / 60).coerceIn(0, 23)
                    },
                    onSaveReminder = { lookup ->
                        onSavePlanReminder(
                            "${lookup.choghadiya.name} Chogadiya (${lookup.formattedQueryTime})",
                            "${lookup.verdictTitle} · ${lookup.verdictSummary}",
                            report.dateIso,
                            lookup.choghadiya.timeWindowLabel
                        )
                    }
                )
            }

            // 5. Day & Night Auspicious & Inauspicious Muhurats Panel
            item(key = "daily_muhurats_panel") {
                DailyMuhuratsSummaryCard(
                    report = report,
                    onInspectWindow = { window ->
                        val mid = ((window.startMinutesFromMidnight + window.endMinutesFromMidnight) / 2) % (24 * 60)
                        queryMinuteOfDay = mid
                        selectedHour24 = (mid / 60).coerceIn(0, 23)
                    },
                    onSaveReminder = { window ->
                        onSavePlanReminder(
                            "${window.title} (${if (window.isAuspicious) "Shubh" else "Avoid"})",
                            "${window.subtitle} · ${window.guidance}",
                            report.dateIso,
                            window.timeWindowLabel
                        )
                    }
                )
            }

            // 6. 3-Mode Segmented View Switcher
            item(key = "choghadiya_mode_switcher") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ChoghadiyaHoraTabMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = activeMode == mode,
                                onClick = { activeMode = mode },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = idx,
                                    count = ChoghadiyaHoraTabMode.entries.size
                                ),
                                icon = {
                                    Icon(
                                        imageVector = when (mode) {
                                            ChoghadiyaHoraTabMode.CHOGHADIYA -> Icons.Rounded.WbSunny
                                            ChoghadiyaHoraTabMode.HOURLY_PLANNER -> Icons.Rounded.Schedule
                                            ChoghadiyaHoraTabMode.HORA -> Icons.Rounded.Public
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("choghadiya_mode_${mode.name.lowercase()}")
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (activeMode == ChoghadiyaHoraTabMode.CHOGHADIYA) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ChoghadiyaPeriodFilter.entries.forEach { pf ->
                                FilterChip(
                                    selected = periodFilter == pf,
                                    onClick = { periodFilter = pf },
                                    label = { Text(pf.label) },
                                    modifier = Modifier.testTag("chog_period_filter_${pf.name.lowercase()}")
                                )
                            }
                            ChoghadiyaQualityFilter.entries.forEach { qf ->
                                FilterChip(
                                    selected = qualityFilter == qf,
                                    onClick = { qualityFilter = qf },
                                    label = { Text(qf.label) },
                                    modifier = Modifier.testTag("chog_quality_filter_${qf.name.lowercase()}")
                                )
                            }
                        }
                    }

                    if (activeMode == ChoghadiyaHoraTabMode.HOURLY_PLANNER) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Showing ${visibleHourlySlots.size} of 24 hours",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilterChip(
                                selected = showOnlyAuspicious,
                                onClick = { showOnlyAuspicious = !showOnlyAuspicious },
                                label = { Text("Shubh Only") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                },
                                modifier = Modifier.testTag("filter_shubh_hours_only_chip")
                            )
                        }
                    }
                }
            }

            // 7. Active Tab List Content
            when (activeMode) {
                ChoghadiyaHoraTabMode.CHOGHADIYA -> {
                    if (periodFilter == ChoghadiyaPeriodFilter.ALL || periodFilter == ChoghadiyaPeriodFilter.DAY) {
                        item(key = "day_chog_header") {
                            PeriodSectionHeader(
                                title = "Daytime Chogadiya (Sunrise ${report.sunriseLabel} → Sunset ${report.sunsetLabel})",
                                isDay = true
                            )
                        }
                        items(filteredDayChoghadiyas, key = { "day_chog_${it.indexOneBased}" }) { slot ->
                            DetailedChoghadiyaRowCard(
                                slot = slot,
                                onSelectForCalc = {
                                    val mid = ((slot.startMinutesFromMidnight + slot.endMinutesFromMidnight) / 2) % (24 * 60)
                                    queryMinuteOfDay = mid
                                    selectedHour24 = (mid / 60).coerceIn(0, 23)
                                },
                                onSaveReminder = {
                                    onSavePlanReminder(
                                        "${slot.name} Chogadiya (${slot.nature.label})",
                                        "${slot.recommendedFor} · Gowri: ${slot.gowriName}",
                                        report.dateIso,
                                        slot.timeWindowLabel
                                    )
                                }
                            )
                        }
                    }
                    if (periodFilter == ChoghadiyaPeriodFilter.ALL || periodFilter == ChoghadiyaPeriodFilter.NIGHT) {
                        item(key = "night_chog_header") {
                            PeriodSectionHeader(
                                title = "Nighttime Chogadiya (Sunset ${report.sunsetLabel} → Next Sunrise)",
                                isDay = false
                            )
                        }
                        items(filteredNightChoghadiyas, key = { "night_chog_${it.indexOneBased}" }) { slot ->
                            DetailedChoghadiyaRowCard(
                                slot = slot,
                                onSelectForCalc = {
                                    val mid = ((slot.startMinutesFromMidnight + slot.endMinutesFromMidnight) / 2) % (24 * 60)
                                    queryMinuteOfDay = mid
                                    selectedHour24 = (mid / 60).coerceIn(0, 23)
                                },
                                onSaveReminder = {
                                    onSavePlanReminder(
                                        "${slot.name} Night Chogadiya (${slot.nature.label})",
                                        "${slot.recommendedFor} · Gowri: ${slot.gowriName}",
                                        report.dateIso,
                                        slot.timeWindowLabel
                                    )
                                }
                            )
                        }
                    }
                }

                ChoghadiyaHoraTabMode.HOURLY_PLANNER -> {
                    item(key = "hourly_ribbon_card") {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "24-Hour Auspiciousness Chart (Tap Any Hour)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                HourlyAuspiciousnessRibbonCanvas(
                                    hourlySlots = report.hourlyPlanner,
                                    sunriseMinutes = report.sunriseMinutes,
                                    sunsetMinutes = report.sunsetMinutes,
                                    selectedHour24 = selectedHour24,
                                    onSelectHour = { selectedHour24 = it }
                                )
                                SelectedHourInspectorCard(
                                    slot = selectedHourSlot,
                                    onSaveReminder = {
                                        onSavePlanReminder(
                                            "${selectedHourSlot.primaryChoghadiya.name} + ${selectedHourSlot.primaryHora.planet.sanskritName} Hora",
                                            "${selectedHourSlot.level.label} (${selectedHourSlot.score}/100) · ${selectedHourSlot.plannerTip}",
                                            report.dateIso,
                                            selectedHourSlot.hourRangeLabel
                                        )
                                    }
                                )
                            }
                        }
                    }

                    item(key = "activity_planner_filter") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Plan Your Day by Activity Goal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DailyPlanningActivity.entries.forEach { act ->
                                    FilterChip(
                                        selected = selectedActivity == act,
                                        onClick = { selectedActivity = act },
                                        label = { Text(act.label) },
                                        modifier = Modifier.testTag("planner_activity_${act.id}")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                topActivityWindows.forEach { slot ->
                                    Surface(
                                        onClick = { selectedHour24 = slot.hour24 },
                                        shape = RoundedCornerShape(14.dp),
                                        color = auspiciousnessContainerColor(slot.level, MaterialTheme.colorScheme),
                                        modifier = Modifier.testTag("top_window_hour_${slot.hour24}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = slot.hourRangeLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = auspiciousnessOnContainerColor(slot.level, MaterialTheme.colorScheme)
                                            )
                                            Text(
                                                text = "${slot.primaryChoghadiya.name} · ${slot.primaryHora.planet.shortCode} · ${slot.score}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = auspiciousnessOnContainerColor(slot.level, MaterialTheme.colorScheme)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(visibleHourlySlots, key = { "hour_${it.hour24}" }) { slot ->
                        HourlyPlannerRowCard(
                            slot = slot,
                            isSelected = slot.hour24 == selectedHour24,
                            onSelect = { selectedHour24 = slot.hour24 },
                            onSaveReminder = {
                                onSavePlanReminder(
                                    "${slot.primaryChoghadiya.name} + ${slot.primaryHora.planet.sanskritName} Hora",
                                    "${slot.level.label} (${slot.score}/100) · ${slot.plannerTip}",
                                    report.dateIso,
                                    slot.hourRangeLabel
                                )
                            }
                        )
                    }
                }

                ChoghadiyaHoraTabMode.HORA -> {
                    item(key = "day_hora_header") {
                        PeriodSectionHeader(
                            title = "12 Daytime Planetary Horas (Surya Siddhanta Order)",
                            isDay = true
                        )
                    }
                    items(report.dayHoras, key = { "day_hora_${it.hourIndexOneBased}" }) { slot ->
                        PlanetaryHoraRowCard(
                            slot = slot,
                            onSaveReminder = {
                                onSavePlanReminder(
                                    slot.sanskritHoraTitle,
                                    "${slot.auspiciousness.label} · Best for: ${slot.bestActivities}",
                                    report.dateIso,
                                    slot.timeWindowLabel
                                )
                            }
                        )
                    }
                    item(key = "night_hora_header") {
                        PeriodSectionHeader(
                            title = "12 Nighttime Planetary Horas",
                            isDay = false
                        )
                    }
                    items(report.nightHoras, key = { "night_hora_${it.hourIndexOneBased}" }) { slot ->
                        PlanetaryHoraRowCard(
                            slot = slot,
                            onSaveReminder = {
                                onSavePlanReminder(
                                    slot.sanskritHoraTitle,
                                    "${slot.auspiciousness.label} · Best for: ${slot.bestActivities}",
                                    report.dateIso,
                                    slot.timeWindowLabel
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        PanchangLocationPickerDialog(
            currentLocationLabel = report.locationLabel,
            currentCoordinatesLabel = panchang.coordinatesLabel,
            selectedState = selectedState,
            onDismiss = { showLocationDialog = false },
            onDetectGpsLocation = {
                showLocationDialog = false
                onRequestLocationDetect()
            },
            onSelectPreset = { preset ->
                onSelectLocationPreset(preset)
                showLocationDialog = false
            },
            onApplyCustomCoordinates = { lat, lon, label, st ->
                onSetCustomLocation(lat, lon, label, st)
                showLocationDialog = false
            }
        )
    }
}

@Composable
private fun SelectedHourInspectorCard(
    slot: HourlyAuspiciousnessSlot,
    onSaveReminder: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val accent = auspiciousnessColor(slot.level, scheme)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.surface,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_hour_inspector_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = slot.hourRangeLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = auspiciousnessContainerColor(slot.level, scheme)
                ) {
                    Text(
                        text = "${slot.level.shortLabel} · ${slot.score}/100",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = auspiciousnessOnContainerColor(slot.level, scheme),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = "Choghadiya: ${slot.primaryChoghadiya.name} (${slot.primaryChoghadiya.nature.label}) · Hora: ${slot.primaryHora.planet.symbol} ${slot.primaryHora.sanskritHoraTitle}",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurface
            )
            Text(
                text = slot.plannerTip,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
            Button(
                onClick = onSaveReminder,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("save_selected_hour_plan_button")
            ) {
                Icon(Icons.Rounded.AddAlert, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Plan & Set Reminder for ${slot.hourRangeLabel}", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun HourlyPlannerRowCard(
    slot: HourlyAuspiciousnessSlot,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onSaveReminder: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val accent = auspiciousnessColor(slot.level, scheme)
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) scheme.primaryContainer.copy(alpha = 0.3f) else scheme.surfaceContainerLow,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) accent else scheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hourly_planner_row_${slot.hour24}")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (slot.isDaytimeHour) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = slot.hourRangeLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (slot.isCurrentHour) {
                        Surface(shape = RoundedCornerShape(50), color = scheme.primary) {
                            Text(
                                text = "NOW",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = auspiciousnessContainerColor(slot.level, scheme)
                ) {
                    Text(
                        text = "${slot.level.shortLabel} · ${slot.score}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = auspiciousnessOnContainerColor(slot.level, scheme),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${slot.primaryChoghadiya.name} Choghadiya",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary
                )
                Text(
                    text = "· ${slot.primaryHora.planet.symbol} ${slot.primaryHora.planet.sanskritName} Hora",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.secondary
                )
            }

            if (slot.overlapsRahuKaal || slot.overlapsAbhijit) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (slot.overlapsAbhijit) {
                        Surface(shape = RoundedCornerShape(8.dp), color = scheme.tertiaryContainer) {
                            Text(
                                text = "Abhijit Muhurat",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (slot.overlapsRahuKaal) {
                        Surface(shape = RoundedCornerShape(8.dp), color = scheme.errorContainer) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = scheme.onErrorContainer, modifier = Modifier.size(12.dp))
                                Text(
                                    text = "Rahu Kaal Overlap",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = slot.plannerTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onSaveReminder,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.AddAlert, contentDescription = "Set reminder", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remind")
                }
            }
        }
    }
}

@Composable
private fun DetailedChoghadiyaRowCard(
    slot: DetailedChoghadiyaSlot,
    onSelectForCalc: () -> Unit,
    onSaveReminder: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isShubh = slot.nature.isAuspicious && !slot.overlapsRahuKaal
    val level = when {
        slot.overlapsRahuKaal -> AuspiciousnessLevel.ASHUBH
        slot.nature.isAuspicious -> AuspiciousnessLevel.PEAK_SHUBH
        else -> AuspiciousnessLevel.ASHUBH
    }
    Surface(
        onClick = onSelectForCalc,
        shape = RoundedCornerShape(16.dp),
        color = if (slot.isCurrentActive) scheme.primaryContainer.copy(alpha = 0.4f) else scheme.surfaceContainerLow,
        border = BorderStroke(1.dp, if (slot.isCurrentActive) scheme.primary else scheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("choghadiya_slot_${if (slot.isDaytime) "day" else "night"}_${slot.indexOneBased}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    Text(
                        text = "#${slot.indexOneBased} · ${slot.name} (${slot.nature.label})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = auspiciousnessColor(level, scheme),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (slot.isCurrentActive) {
                        Surface(shape = RoundedCornerShape(50), color = scheme.primary) {
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isShubh) scheme.tertiaryContainer else scheme.errorContainer
                ) {
                    Text(
                        text = if (isShubh) "Auspicious" else "Inauspicious",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isShubh) scheme.onTertiaryContainer else scheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = slot.timeWindowLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )
                Text(
                    text = "${slot.durationMinutes} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Text(
                text = "Ruler: ${slot.rulingPlanet.symbol} ${slot.rulingPlanet.sanskritName} · Gowri: ${slot.gowriName}",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant
            )
            if (slot.overlapsRahuKaal || slot.specialCautionTag != null) {
                val cautionLabel = buildList {
                    if (slot.overlapsRahuKaal) add("Rahu Kaal Overlap")
                    slot.specialCautionTag?.let { add(it) }
                }.joinToString(" · ")
                Text(
                    text = "Caution: $cautionLabel",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.error
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = slot.recommendedFor,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onSaveReminder,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.AddAlert, contentDescription = "Remind Chogadiya", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remind")
                }
            }
        }
    }
}

@Composable
private fun PlanetaryHoraRowCard(
    slot: PlanetaryHoraSlot,
    onSaveReminder: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (slot.isCurrentActive) scheme.primaryContainer.copy(alpha = 0.4f) else scheme.surfaceContainerLow,
        border = BorderStroke(1.dp, if (slot.isCurrentActive) scheme.primary else scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "H${slot.hourIndexOneBased} · ${slot.planet.symbol} ${slot.sanskritHoraTitle}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = auspiciousnessContainerColor(slot.auspiciousness, scheme)
                ) {
                    Text(
                        text = slot.auspiciousness.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = auspiciousnessOnContainerColor(slot.auspiciousness, scheme),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = slot.timeWindowLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary
                )
                Text(
                    text = "${slot.durationMinutes} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Best for: ${slot.bestActivities}",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurface
                    )
                    Text(
                        text = slot.cautionNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onSaveReminder,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.AddAlert, contentDescription = "Remind Hora", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remind")
                }
            }
        }
    }
}

@Composable
private fun PeriodSectionHeader(title: String, isDay: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
