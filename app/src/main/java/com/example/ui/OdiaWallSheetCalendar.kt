package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.holidays.PanchangInfo
import com.example.data.odia.OdiaCalendarCatalog
import com.example.data.odia.OdiaFestivalRecord
import com.example.data.odia.OdiaPanjikaEdition
import com.example.data.odia.OdiaYearMetadata
import com.example.data.panchang.LunarD3ScaleEngine
import com.example.data.panchang.LunarMilestoneType
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.PanchangSuiteEngine
import com.example.localization.IndianLanguageRegistry
import com.example.viewmodel.CalendarDate
import java.util.Calendar
import kotlin.math.floor

data class OdiaWallDayCell(
    val year: Int,
    val monthOneBased: Int,
    val dayOfMonth: Int,
    val dayOfWeekZeroSun: Int, // 0=Sun..6=Sat
    val odiaDayNumeral: String,
    val panchang: PanchangInfo,
    val isSunday: Boolean,
    val isHolidayHighlight: Boolean,
    val lunarBadge: String?, // 🌕 Purnima, 🌑 Amavasya, ✨ Ekadashi
    val festivals: List<OdiaFestivalRecord>
) {
    fun dateIso(): String = "%04d-%02d-%02d".format(year, monthOneBased, dayOfMonth)
}

data class OdiaWallWeekdayRow(
    val dayOfWeekZeroSun: Int,
    val odiaLabel: String,
    val englishShort: String,
    val isSunday: Boolean,
    val weekCells: List<OdiaWallDayCell?>
)

data class OdiaWallParbaparbaniEntry(
    val dayOfMonth: Int,
    val odiaDayNumeral: String,
    val titleOdia: String,
    val subtitleEnglish: String,
    val isGazettedOrMajor: Boolean
)

data class OdiaWallSheetMonthData(
    val year: Int,
    val monthOneBased: Int,
    val edition: OdiaPanjikaEdition,
    val mastheadOdiaTitle: String,
    val mastheadInvocation: String,
    val odiaMonthName: String,
    val englishMonthUpper: String,
    val odiaYearNumeral: String,
    val masaSpanLabel: String,
    val metadata: OdiaYearMetadata,
    val weekColumnCount: Int,
    val weekdayRows: List<OdiaWallWeekdayRow>,
    val allCells: List<OdiaWallDayCell>,
    val parbaparbaniEntries: List<OdiaWallParbaparbaniEntry>,
    val shubhaVivahaDaysOdia: List<String>,
    val shubhaGrihaDaysOdia: List<String>
)

/**
 * Builds the authentic Odia Panjika wall-calendar sheet layout (modeled on classic Odisha printed
 * panjikas such as Radharaman Biraja Panjika, Kohinoor, and Shree Jagannath Panjika):
 * - Horizontal weekday rows (`ରବି / SUN` through `ଶନି / SAT`) across 5–6 week columns
 * - Giant Odia numerals with golden-on-crimson Sunday & holiday highlights + Gregorian day badges
 * - Daily Odia Tithi, Nakshatra, Purnima/Amavasya markers, Parbaparbani list & Sunrise/Sunset table
 */
object OdiaWallSheetEngine {

    private val ODIA_WEEKDAYS = listOf(
        "ରବି" to "SUN",
        "ସୋମ" to "MON",
        "ମଙ୍ଗଳ" to "TUE",
        "ବୁଧ" to "WED",
        "ଗୁରୁ" to "THU",
        "ଶୁକ୍ର" to "FRI",
        "ଶନି" to "SAT"
    )

    private val ENGLISH_MONTHS_UPPER = listOf(
        "JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE",
        "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"
    )

    private val ODIA_GREGORIAN_MONTHS = listOf(
        "ଜାନୁଆରୀ", "ଫେବୃଆରୀ", "ମାର୍ଚ୍ଚ", "ଅପ୍ରେଲ", "ମଇ", "ଜୁନ",
        "ଜୁଲାଇ", "ଅଗଷ୍ଟ", "ସେପ୍ଟେମ୍ବର", "ଅକ୍ଟୋବର", "ନଭେମ୍ବର", "ଡିସେମ୍ବର"
    )

    fun mastheadTitleFor(edition: OdiaPanjikaEdition): String = when (edition) {
        OdiaPanjikaEdition.RADHARAMAN -> "ରାଧାରମଣ ସଂକ୍ଷିପ୍ତ ବିରଜା ପଞ୍ଜିକା ଓ ରାଶିଫଳ"
        OdiaPanjikaEdition.BIRAJA -> "ଶ୍ରୀ ବିରଜା ପୀଠ ସଂକ୍ଷିପ୍ତ ପଞ୍ଜିକା ଓ ରାଶିଫଳ"
        OdiaPanjikaEdition.KOHINOOR -> "କୋହିନୂର ପ୍ରେସ୍ ଅସଲି ଓଡ଼ିଆ ପଞ୍ଜିକା ଓ ରାଶିଫଳ"
        OdiaPanjikaEdition.JAGANNATH -> "ଶ୍ରୀଜଗନ୍ନାଥ ଶ୍ରୀମନ୍ଦିର ପଞ୍ଜିକା ଓ ନୀତି"
        OdiaPanjikaEdition.BHAGYADEEP -> "ଭାଗ୍ୟଦୀପ ଓଡ଼ିଆ ପଞ୍ଜିକା ଓ ସରକାରୀ ଛୁଟି"
        OdiaPanjikaEdition.UTKAL_PANCHANGA -> "ଉତ୍କଳ ପଞ୍ଚାଙ୍ଗ (ପଠାଣି ସାମନ୍ତ ସିଦ୍ଧାନ୍ତ)"
        OdiaPanjikaEdition.KHADIRATNA -> "ଖଦିରତ୍ନ ବୈଦିକ ଓଡ଼ିଆ ପଞ୍ଜିକା ଓ କର୍ମକାଣ୍ଡ"
        OdiaPanjikaEdition.ODISHA_GOVT -> "ଓଡ଼ିଶା ସରକାରୀ କ୍ୟାଲେଣ୍ଡର ଓ ପର୍ବପର୍ବାଣି"
    }

    fun buildMonthlyWallSheet(
        year: Int,
        monthOneBased: Int,
        edition: OdiaPanjikaEdition
    ): OdiaWallSheetMonthData {
        val safeMonth = monthOneBased.coerceIn(1, 12)
        val odiaLang = IndianLanguageRegistry.byCode("or")

        val firstCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, safeMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = firstCal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceIn(28, 31)
        val firstDayOfWeekZeroSun = (firstCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)

        val monthFestivals = OdiaCalendarCatalog
            .filterFestivals(year = year, edition = edition, category = null, query = "")
            .filter { it.month == safeMonth }
        val festivalsByDay = monthFestivals.groupBy { it.day }

        val allCells = (1..daysInMonth).map { day ->
            val dow = (firstDayOfWeekZeroSun + (day - 1)) % 7
            val panchang = PanchangEngine.computeForDate(
                year = year,
                monthOneBased = safeMonth,
                day = day,
                language = odiaLang,
                state = IndianState.ODISHA,
                latitude = edition.anchorLat,
                longitude = edition.anchorLon,
                locationLabel = "${edition.originCity}, Odisha",
                isGpsLocation = false
            )
            val elongation = LunarD3ScaleEngine.computeElongationDeg(year, safeMonth, day)
            val tithiIdx = floor(elongation / 12.0).toInt().coerceIn(0, 29)
            val lunarBadge = when (tithiIdx) {
                14 -> "🌕"
                29 -> "🌑"
                10, 25 -> "✨"
                else -> null
            }
            val dayFests = festivalsByDay[day].orEmpty()
            val isSunday = dow == 0
            val isHolidayHighlight = isSunday ||
                dayFests.any { it.isGazettedHoliday } ||
                (safeMonth == 12 && day == 25) ||
                (safeMonth == 1 && day == 26) ||
                (safeMonth == 8 && day == 15) ||
                (safeMonth == 10 && day == 2)

            OdiaWallDayCell(
                year = year,
                monthOneBased = safeMonth,
                dayOfMonth = day,
                dayOfWeekZeroSun = dow,
                odiaDayNumeral = odiaLang.formatNumber(day, true),
                panchang = panchang,
                isSunday = isSunday,
                isHolidayHighlight = isHolidayHighlight,
                lunarBadge = lunarBadge,
                festivals = dayFests
            )
        }

        // Traditional Odia wall sheet matrix: 7 rows (Sun..Sat) x N week columns
        val totalSlots = firstDayOfWeekZeroSun + daysInMonth
        val weekCount = ((totalSlots + 6) / 7).coerceIn(4, 6)
        val matrix = Array(7) { arrayOfNulls<OdiaWallDayCell>(weekCount) }
        allCells.forEach { cell ->
            val linearSlot = firstDayOfWeekZeroSun + (cell.dayOfMonth - 1)
            val weekCol = (linearSlot / 7).coerceIn(0, weekCount - 1)
            val rowIdx = cell.dayOfWeekZeroSun.coerceIn(0, 6)
            matrix[rowIdx][weekCol] = cell
        }

        val weekdayRows = (0..6).map { rowIdx ->
            val (odiaName, engShort) = ODIA_WEEKDAYS[rowIdx]
            OdiaWallWeekdayRow(
                dayOfWeekZeroSun = rowIdx,
                odiaLabel = odiaName,
                englishShort = engShort,
                isSunday = rowIdx == 0,
                weekCells = matrix[rowIdx].toList()
            )
        }

        // Parbaparbani sidebar entries: combine edition festivals + lunar milestones (Purnima, Amavasya, Ekadashi)
        val parbaparbaniMap = linkedMapOf<String, OdiaWallParbaparbaniEntry>()
        monthFestivals.sortedBy { it.day }.forEach { f ->
            val key = "${f.day}_${f.odiaName}"
            parbaparbaniMap[key] = OdiaWallParbaparbaniEntry(
                dayOfMonth = f.day,
                odiaDayNumeral = odiaLang.formatNumber(f.day, true),
                titleOdia = f.odiaName,
                subtitleEnglish = f.englishName,
                isGazettedOrMajor = f.isGazettedHoliday
            )
        }
        allCells.forEach { cell ->
            if (cell.lunarBadge == "🌕") {
                val key = "${cell.dayOfMonth}_purnima"
                if (parbaparbaniMap.values.none { it.dayOfMonth == cell.dayOfMonth && it.titleOdia.contains("ପୂର୍ଣ୍ଣିମା") }) {
                    parbaparbaniMap[key] = OdiaWallParbaparbaniEntry(
                        dayOfMonth = cell.dayOfMonth,
                        odiaDayNumeral = cell.odiaDayNumeral,
                        titleOdia = "${cell.panchang.hinduMasaName} ପୂର୍ଣ୍ଣିମା (Purnima)",
                        subtitleEnglish = "Full Moon · ${cell.panchang.nakshatraName}",
                        isGazettedOrMajor = true
                    )
                }
            } else if (cell.lunarBadge == "🌑") {
                val key = "${cell.dayOfMonth}_amavasya"
                if (parbaparbaniMap.values.none { it.dayOfMonth == cell.dayOfMonth && it.titleOdia.contains("ଅମାବାସ୍ୟା") }) {
                    parbaparbaniMap[key] = OdiaWallParbaparbaniEntry(
                        dayOfMonth = cell.dayOfMonth,
                        odiaDayNumeral = cell.odiaDayNumeral,
                        titleOdia = "${cell.panchang.hinduMasaName} ଅମାବାସ୍ୟା (Amavasya)",
                        subtitleEnglish = "New Moon · ${cell.panchang.nakshatraName}",
                        isGazettedOrMajor = false
                    )
                }
            } else if (cell.lunarBadge == "✨") {
                val key = "${cell.dayOfMonth}_ekadashi"
                if (parbaparbaniMap.values.none { it.dayOfMonth == cell.dayOfMonth && it.titleOdia.contains("ଏକାଦଶୀ") }) {
                    parbaparbaniMap[key] = OdiaWallParbaparbaniEntry(
                        dayOfMonth = cell.dayOfMonth,
                        odiaDayNumeral = cell.odiaDayNumeral,
                        titleOdia = "${cell.panchang.pakshaName} ଏକାଦଶୀ ବ୍ରତ",
                        subtitleEnglish = "Ekadashi Vrat · ${cell.panchang.nakshatraName}",
                        isGazettedOrMajor = false
                    )
                }
            }
        }
        val parbaparbaniEntries = parbaparbaniMap.values.sortedBy { it.dayOfMonth }

        val firstMasa = allCells.first().panchang.hinduMasaName
        val lastMasa = allCells.last().panchang.hinduMasaName
        val masaSpanLabel = if (firstMasa == lastMasa) firstMasa else "$firstMasa - $lastMasa"

        val metadata = OdiaCalendarCatalog.yearMetadataForDate(year, safeMonth, 15)

        val vivahaDays = PanchangSuiteEngine.findUpcomingShubhMuhurats(
            startYear = year,
            startMonth = safeMonth,
            startDay = 1,
            ceremony = MuhuratCeremony.VIVAH,
            language = odiaLang,
            state = IndianState.ODISHA,
            almanacName = edition.odiaName
        ).filter { it.month == safeMonth }.map { odiaLang.formatNumber(it.day, true) }.distinct()

        val grihaDays = PanchangSuiteEngine.findUpcomingShubhMuhurats(
            startYear = year,
            startMonth = safeMonth,
            startDay = 1,
            ceremony = MuhuratCeremony.GRIHA_PRAVESH,
            language = odiaLang,
            state = IndianState.ODISHA,
            almanacName = edition.odiaName
        ).filter { it.month == safeMonth }.map { odiaLang.formatNumber(it.day, true) }.distinct()

        return OdiaWallSheetMonthData(
            year = year,
            monthOneBased = safeMonth,
            edition = edition,
            mastheadOdiaTitle = mastheadTitleFor(edition),
            mastheadInvocation = "ଶ୍ରୀ ଶ୍ରୀ ଜଗନ୍ନାଥାୟ ନମଃ · ଶ୍ରୀ ବିରଜା ଦେବ୍ୟୈ ନମଃ · ${edition.originCity} ସିଦ୍ଧାନ୍ତ",
            odiaMonthName = ODIA_GREGORIAN_MONTHS[safeMonth - 1],
            englishMonthUpper = ENGLISH_MONTHS_UPPER[safeMonth - 1],
            odiaYearNumeral = odiaLang.formatNumber(year, true),
            masaSpanLabel = masaSpanLabel,
            metadata = metadata,
            weekColumnCount = weekCount,
            weekdayRows = weekdayRows,
            allCells = allCells,
            parbaparbaniEntries = parbaparbaniEntries,
            shubhaVivahaDaysOdia = vivahaDays,
            shubhaGrihaDaysOdia = grihaDays
        )
    }
}

/**
 * Authentic Traditional Odia Panjika Wall-Calendar Sheet UI inspired by classic printed Odisha
 * wall calendars (Radharaman Biraja Panjika, Kohinoor, Shree Jagannath Panjika):
 * - Deep indigo masthead with golden Odia calligraphy & red-gold era/month strip
 * - 7-Row horizontal weekday grid (SUN..SAT) with giant Odia numerals, crimson/gold holiday blocks,
 *   Gregorian English date circles, lunar badges, and daily Tithi/Nakshatra text
 * - Parbaparbani (ପର୍ବପର୍ବାଣି) & Daily Sunrise/Sunset/Rahu Kaal reference tables
 */
@Composable
fun OdiaWallSheetCalendarCard(
    displayedYear: Int,
    activeEdition: OdiaPanjikaEdition,
    onYearChange: (Int) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    onShareCellFestival: (OdiaWallDayCell) -> Unit,
    onExportWallSheet: (OdiaPanjikaEdition, Int, Int, OdiaWallExportScope, String) -> Unit = { _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val todayCal = remember { Calendar.getInstance() }
    var sheetMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH) + 1) }
    var showExportDialog by remember { mutableStateOf(false) }
    var selectedExportScope by remember { mutableStateOf(OdiaWallExportScope.SINGLE_MONTH_PNG) }
    var customHeaderInput by remember { mutableStateOf("") }
    var selectedDay by remember(displayedYear, sheetMonth) {
        val initial = if (
            displayedYear == todayCal.get(Calendar.YEAR) &&
            sheetMonth == todayCal.get(Calendar.MONTH) + 1
        ) {
            todayCal.get(Calendar.DAY_OF_MONTH)
        } else {
            1
        }
        mutableIntStateOf(initial)
    }
    var sidebarTab by remember { mutableIntStateOf(0) } // 0 = Parbaparbani, 1 = Sunrise/Sunset Table

    val sheetData = remember(displayedYear, sheetMonth, activeEdition.id) {
        OdiaWallSheetEngine.buildMonthlyWallSheet(
            year = displayedYear,
            monthOneBased = sheetMonth,
            edition = activeEdition
        )
    }
    val odiaLang = remember { IndianLanguageRegistry.byCode("or") }
    val selectedCell = sheetData.allCells.getOrElse(selectedDay - 1) { sheetData.allCells.first() }

    val sheetBorderBrown = Color(0xFF4A2511)
    val mastheadIndigo = Color(0xFF172755)
    val mastheadGold = Color(0xFFFFD54F)
    val crimsonRed = Color(0xFFB71C1C)
    val parchmentCream = Color(0xFFFFFBF0)
    val parbaYellow = Color(0xFFFFF8D6)
    val navyText = Color(0xFF15224B)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = parchmentCream),
        border = BorderStroke(2.5.dp, sheetBorderBrown),
        modifier = modifier
            .fillMaxWidth()
            .testTag("odia_wall_sheet_calendar_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Ornate Traditional Odia Masthead Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF23163D), mastheadIndigo, Color(0xFF101D42))
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = sheetData.mastheadInvocation,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFE082),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = sheetData.mastheadOdiaTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = mastheadGold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${activeEdition.publisherOrMatha} · ${activeEdition.heritageEra}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCFD8FF),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 2. Crimson & Gold Month / Era Navigation Sub-Header (mirrors attached sample)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(crimsonRed)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        if (sheetMonth == 1) {
                            if (displayedYear > 2025) {
                                onYearChange(displayedYear - 1)
                                sheetMonth = 12
                            }
                        } else {
                            sheetMonth -= 1
                        }
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("odia_wall_prev_month_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous Odia Month",
                        tint = mastheadGold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFF7F0000),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, mastheadGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "${sheetData.odiaYearNumeral} (${sheetData.year})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = mastheadGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${sheetData.odiaMonthName} · ${sheetData.englishMonthUpper}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "ମାସ: ${sheetData.masaSpanLabel} · ଶକାବ୍ଦ ${
                            odiaLang.formatNumber(sheetData.metadata.sakabda, true)
                        } · ସାଲ ${odiaLang.formatNumber(sheetData.metadata.odiaSal, true)} · ଅଙ୍କ ${
                            odiaLang.formatNumber(sheetData.metadata.gajapatiAnka, true)
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFECB3),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = {
                        if (sheetMonth == 12) {
                            if (displayedYear < 2027) {
                                onYearChange(displayedYear + 1)
                                sheetMonth = 1
                            }
                        } else {
                            sheetMonth += 1
                        }
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("odia_wall_next_month_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next Odia Month",
                        tint = mastheadGold
                    )
                }
            }

            // 3. Responsive Main Sheet Body: Wall Grid + Parbaparbani/Timings Companion
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                val isSideBySide = maxWidth >= 780.dp

                val wallGridPanel: @Composable (Modifier) -> Unit = { panelMod ->
                    val scrollState = rememberScrollState()
                    val cellWidth = if (isSideBySide) 96.dp else 78.dp
                    Column(
                        modifier = panelMod
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, sheetBorderBrown, RoundedCornerShape(10.dp))
                            .horizontalScroll(scrollState)
                            .testTag("odia_wall_grid_matrix")
                    ) {
                        sheetData.weekdayRows.forEachIndexed { rowIdx, row ->
                            Row(
                                modifier = Modifier
                                    .background(if (row.isSunday) Color(0xFFFFF0EE) else parchmentCream),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left-hand Vertical Weekday Header Band (ରବି SUN .. ଶନି SAT)
                                Box(
                                    modifier = Modifier
                                        .width(64.dp)
                                        .height(68.dp)
                                        .background(if (row.isSunday) crimsonRed else mastheadIndigo)
                                        .border(0.5.dp, sheetBorderBrown.copy(alpha = 0.6f))
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = row.odiaLabel,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (row.isSunday) mastheadGold else Color.White,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = row.englishShort,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (row.isSunday) Color(0xFFFFF8E1) else Color(0xFFFFD54F),
                                            maxLines = 1
                                        )
                                    }
                                }

                                // Week columns for this weekday row
                                row.weekCells.forEach { cell ->
                                    if (cell == null) {
                                        Box(
                                            modifier = Modifier
                                                .width(cellWidth)
                                                .height(68.dp)
                                                .background(Color(0xFFF3EFE4))
                                                .border(0.5.dp, sheetBorderBrown.copy(alpha = 0.35f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "ॐ",
                                                fontSize = 14.sp,
                                                color = Color(0xFFBCAAA4)
                                            )
                                        }
                                    } else {
                                        val isSelected = cell.dayOfMonth == selectedCell.dayOfMonth
                                        val cellBg = when {
                                            cell.isHolidayHighlight -> crimsonRed
                                            else -> parchmentCream
                                        }
                                        val numeralColor = when {
                                            cell.isHolidayHighlight -> mastheadGold
                                            else -> navyText
                                        }
                                        val subTextColor = when {
                                            cell.isHolidayHighlight -> Color(0xFFFFF3E0)
                                            else -> Color(0xFF3E2723)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .width(cellWidth)
                                                .height(68.dp)
                                                .background(cellBg)
                                                .border(
                                                    width = if (isSelected) 2.5.dp else 0.5.dp,
                                                    color = if (isSelected) Color(0xFFFFA000) else sheetBorderBrown.copy(alpha = 0.45f)
                                                )
                                                .clickable { selectedDay = cell.dayOfMonth }
                                                .padding(horizontal = 4.dp, vertical = 3.dp)
                                                .testTag("odia_wall_cell_${cell.dayOfMonth}")
                                        ) {
                                            // Top-left lunar phase marker if Purnima/Amavasya/Ekadashi
                                            if (cell.lunarBadge != null) {
                                                Text(
                                                    text = cell.lunarBadge,
                                                    fontSize = 10.sp,
                                                    modifier = Modifier.align(Alignment.TopStart)
                                                )
                                            }

                                            // Giant Authentic Odia Day Numeral centered-top
                                            Text(
                                                text = cell.odiaDayNumeral,
                                                fontSize = 23.sp,
                                                lineHeight = 25.sp,
                                                fontWeight = FontWeight.Black,
                                                color = numeralColor,
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .padding(top = 1.dp)
                                            )

                                            // Bottom-left Odia Tithi + Nakshatra snippet
                                            val shortTithi = cell.panchang.tithiName.take(10)
                                            val shortNak = cell.panchang.nakshatraName.take(8)
                                            Text(
                                                text = "$shortTithi\n$shortNak",
                                                fontSize = 8.5.sp,
                                                lineHeight = 10.sp,
                                                color = subTextColor,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(end = 20.dp)
                                            )

                                            // Bottom-right Gregorian English Date Circle Badge (like the attached sheet!)
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (cell.isHolidayHighlight) Color.White else crimsonRed
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = cell.dayOfMonth.toString(),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (cell.isHolidayHighlight) crimsonRed else Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (rowIdx < 6) {
                                HorizontalDivider(color = sheetBorderBrown.copy(alpha = 0.25f), thickness = 0.5.dp)
                            }
                        }
                    }
                }

                val companionSidebarPanel: @Composable (Modifier) -> Unit = { sideMod ->
                    Column(
                        modifier = sideMod
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, sheetBorderBrown.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                            .background(parbaYellow),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp)
                        ) {
                            SegmentedButton(
                                selected = sidebarTab == 0,
                                onClick = { sidebarTab = 0 },
                                shape = SegmentedButtonDefaults.itemShape(0, 2),
                                modifier = Modifier.testTag("odia_wall_tab_parbaparbani")
                            ) {
                                Text("ପର୍ବପର୍ବାଣି (${sheetData.parbaparbaniEntries.size})", maxLines = 1, fontSize = 11.sp)
                            }
                            SegmentedButton(
                                selected = sidebarTab == 1,
                                onClick = { sidebarTab = 1 },
                                shape = SegmentedButtonDefaults.itemShape(1, 2),
                                modifier = Modifier.testTag("odia_wall_tab_solar_table")
                            ) {
                                Text("ସୂର୍ଯ୍ୟୋଦୟ / ଅସ୍ତ", maxLines = 1, fontSize = 11.sp)
                            }
                        }

                        if (sidebarTab == 0) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (sheetData.parbaparbaniEntries.isEmpty()) {
                                    Text(
                                        text = "ଏହି ମାସର ସମସ୍ତ ତିଥି ଓ ବ୍ରତ ଉପରେ ଦିଆଯାଇଛି",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = navyText
                                    )
                                } else {
                                    sheetData.parbaparbaniEntries.forEach { entry ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { selectedDay = entry.dayOfMonth }
                                                .background(
                                                    if (selectedCell.dayOfMonth == entry.dayOfMonth) {
                                                        Color(0xFFFFE082)
                                                    } else {
                                                        Color.Transparent
                                                    }
                                                )
                                                .padding(horizontal = 6.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                color = if (entry.isGazettedOrMajor) crimsonRed else mastheadIndigo,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "${entry.odiaDayNumeral} (${entry.dayOfMonth})",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = mastheadGold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = entry.titleOdia,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (entry.isGazettedOrMajor) crimsonRed else navyText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = entry.subtitleEnglish,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFF4E342E),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Daily Sunrise / Sunset / Rahu Kaal compact table (mirrors bottom-right of attached sheet)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(crimsonRed, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("ତାରିଖ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = mastheadGold)
                                    Text("ସୂର୍ଯ୍ୟୋଦୟ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("ସୂର୍ଯ୍ୟାସ୍ତ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("ରାହୁକାଳ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = mastheadGold)
                                }
                                // Show key dates around selected day + weekly anchors for scannable reference
                                val displayCells = remember(sheetData, selectedCell.dayOfMonth) {
                                    val aroundSelected = (selectedCell.dayOfMonth - 3..selectedCell.dayOfMonth + 4)
                                        .mapNotNull { d -> sheetData.allCells.getOrNull(d - 1) }
                                    aroundSelected.ifEmpty { sheetData.allCells.take(8) }
                                }
                                displayCells.forEach { cell ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                if (cell.dayOfMonth == selectedCell.dayOfMonth) {
                                                    Color(0xFFFFE082)
                                                } else {
                                                    Color.Transparent
                                                }
                                            )
                                            .clickable { selectedDay = cell.dayOfMonth }
                                            .padding(horizontal = 6.dp, vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${cell.odiaDayNumeral} (${cell.dayOfMonth})",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (cell.isHolidayHighlight) crimsonRed else navyText
                                        )
                                        Text(
                                            text = cell.panchang.sunriseTime,
                                            fontSize = 10.sp,
                                            color = navyText
                                        )
                                        Text(
                                            text = cell.panchang.sunsetTime,
                                            fontSize = 10.sp,
                                            color = navyText
                                        )
                                        Text(
                                            text = cell.panchang.rahuKaal.substringBefore("–").trim(),
                                            fontSize = 10.sp,
                                            color = Color(0xFF6D4C41)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isSideBySide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        wallGridPanel(Modifier.weight(0.64f))
                        companionSidebarPanel(Modifier.weight(0.36f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        wallGridPanel(Modifier.fillMaxWidth())
                        companionSidebarPanel(Modifier.fillMaxWidth())
                    }
                }
            }

            // 4. Interactive Selected-Day Odia Panchang Detail Strip
            Surface(
                color = Color(0xFFFFF3E0),
                border = BorderStroke(1.dp, sheetBorderBrown.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("odia_wall_selected_day_detail")
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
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
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = crimsonRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${selectedCell.odiaDayNumeral} ${sheetData.odiaMonthName} ${sheetData.odiaYearNumeral} (${selectedCell.dateIso()}) · ${selectedCell.panchang.pakshaName} ${selectedCell.panchang.tithiName}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = navyText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = "ନକ୍ଷତ୍ର: ${selectedCell.panchang.nakshatraName} · ଯୋଗ: ${selectedCell.panchang.yogaName} · କରଣ: ${selectedCell.panchang.karanaName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF3E2723)
                    )
                    Text(
                        text = "ସୂର୍ଯ୍ୟୋଦୟ: ${selectedCell.panchang.sunriseTime} · ସୂର୍ଯ୍ୟାସ୍ତ: ${selectedCell.panchang.sunsetTime} · ଅଭିଜିତ ମୁହୂର୍ତ୍ତ: ${selectedCell.panchang.abhijitMuhurat}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF5D4037)
                    )
                    if (selectedCell.festivals.isNotEmpty()) {
                        Text(
                            text = "🪔 ପର୍ବ: ${selectedCell.festivals.joinToString(" · ") { "${it.odiaName} (${it.englishName})" }}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = crimsonRed
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        AssistChip(
                            onClick = {
                                onJumpToDate(CalendarDate(selectedCell.year, selectedCell.monthOneBased, selectedCell.dayOfMonth))
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Open in Main Calendar") },
                            modifier = Modifier.testTag("odia_wall_open_in_calendar_chip")
                        )
                        AssistChip(
                            onClick = { onShareCellFestival(selectedCell) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Share Date Invite / Card") },
                            modifier = Modifier.testTag("odia_wall_share_day_chip")
                        )
                        AssistChip(
                            onClick = { showExportDialog = true },
                            leadingIcon = {
                                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Export PNG / 12-Month PDF") },
                            modifier = Modifier.testTag("odia_wall_export_poster_chip")
                        )
                    }
                }
            }

            // 5. Traditional Bottom Almanac Footer Band (Shubha Karya Dates — mirrors bottom section of sample)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEEE4CE))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val vivahaText = if (sheetData.shubhaVivahaDaysOdia.isEmpty()) {
                    "ପଞ୍ଜିକା ଅନୁସାରେ ଶୁଭ ଦିନ ଯାଞ୍ଚ କରନ୍ତୁ"
                } else {
                    "ତାରିଖ ${sheetData.shubhaVivahaDaysOdia.joinToString(", ")}"
                }
                val grihaText = if (sheetData.shubhaGrihaDaysOdia.isEmpty()) {
                    "ସ୍ଥାନୀୟ ପଣ୍ଡିତ ପରାମର୍ଶ କରନ୍ତୁ"
                } else {
                    "ତାରିଖ ${sheetData.shubhaGrihaDaysOdia.joinToString(", ")}"
                }
                Text(
                    text = "ବିବାହ ଶୁଭଦିନ: $vivahaText  |  ଗୃହପ୍ରବେଶ ଶୁଭଦିନ: $grihaText",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = crimsonRed
                )
                Text(
                    text = "${activeEdition.odiaName} (${activeEdition.originCity}) · 🌕 ପୂର୍ଣ୍ଣିମା · 🌑 ଅମାବାସ୍ୟା · ✨ ଏକାଦଶୀ · ଲାଲ ଘର: ରବିବାର ଓ ସରକାରୀ ଛୁଟି",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF4E342E)
                )
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = {
                Text(
                    text = "Export ${activeEdition.odiaName} Poster / PDF",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Generate a crisp, print-ready Odia wall-sheet calendar with traditional masthead, 7-row weekday matrix, Parbaparbani & Sunrise table.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = customHeaderInput,
                        onValueChange = { if (it.length <= 64) customHeaderInput = it },
                        label = { Text("Custom Family / Temple Header (Optional)") },
                        placeholder = { Text("e.g., ଶ୍ରୀ ଜଗନ୍ନାଥ ପରିବାର · Bhubaneswar") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OdiaWallExportScope.entries.forEach { scope ->
                            FilterChip(
                                selected = selectedExportScope == scope,
                                onClick = { selectedExportScope = scope },
                                label = {
                                    Column {
                                        Text(scope.title, fontWeight = FontWeight.SemiBold)
                                        Text(scope.subtitle, style = MaterialTheme.typography.labelSmall)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("odia_export_scope_${scope.name.lowercase()}")
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExportDialog = false
                        onExportWallSheet(
                            activeEdition,
                            displayedYear,
                            sheetMonth,
                            selectedExportScope,
                            customHeaderInput
                        )
                    },
                    modifier = Modifier.testTag("confirm_odia_wall_export_button")
                ) {
                    Text("Export & Share")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("Cancel") }
            }
        )
    }
}
