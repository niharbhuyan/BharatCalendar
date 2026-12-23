package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangLocalization
import com.example.data.panchang.KundliInputMode
import com.example.data.panchang.KundliMatchingEngine
import com.example.data.panchang.KundliPartnerProfile
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguage

private val QUICK_BIRTH_YEARS = listOf(1985, 1990, 1995, 2000, 2005)

private val MONTH_SHORT_LABELS = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

private val COMMON_BIRTH_STATES = listOf(
    IndianState.DELHI,
    IndianState.MAHARASHTRA,
    IndianState.UTTAR_PRADESH,
    IndianState.KARNATAKA,
    IndianState.TAMIL_NADU,
    IndianState.WEST_BENGAL,
    IndianState.GUJARAT,
    IndianState.RAJASTHAN,
    IndianState.ODISHA,
    IndianState.KERALA,
    IndianState.TELANGANA,
    IndianState.ANDHRA_PRADESH,
    IndianState.BIHAR,
    IndianState.MADHYA_PRADESH,
    IndianState.PUNJAB,
    IndianState.ASSAM
)

@Composable
fun KundliPartnerEditorDialog(
    title: String,
    initialProfile: KundliPartnerProfile,
    language: IndianLanguage,
    onDismiss: () -> Unit,
    onSave: (KundliPartnerProfile) -> Unit
) {
    var name by remember(initialProfile) { mutableStateOf(initialProfile.name) }
    var inputMode by remember(initialProfile) { mutableStateOf(initialProfile.inputMode) }
    var birthYear by remember(initialProfile) { mutableIntStateOf(initialProfile.birthYear) }
    var birthMonth by remember(initialProfile) { mutableIntStateOf(initialProfile.birthMonth) }
    var birthDay by remember(initialProfile) { mutableIntStateOf(initialProfile.birthDay) }
    var birthHour24 by remember(initialProfile) { mutableIntStateOf(initialProfile.birthHour24) }
    var birthMinute by remember(initialProfile) { mutableIntStateOf(initialProfile.birthMinute) }
    var birthPlace by remember(initialProfile) { mutableStateOf(initialProfile.birthPlace) }
    var birthState by remember(initialProfile) { mutableStateOf(initialProfile.birthState) }
    var selectedRashi by remember(initialProfile) { mutableStateOf(initialProfile.selectedRashi) }
    var selectedNakshatraIndex by remember(initialProfile) { mutableIntStateOf(initialProfile.selectedNakshatraIndex) }
    var nakshatraPada by remember(initialProfile) { mutableIntStateOf(initialProfile.nakshatraPada) }

    val maxDaysInMonth = when (birthMonth) {
        2 -> if ((birthYear % 4 == 0 && birthYear % 100 != 0) || birthYear % 400 == 0) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
    if (birthDay > maxDaysInMonth) {
        birthDay = maxDaysInMonth
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kundli_partner_name_input")
                )

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    KundliInputMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = inputMode == mode,
                            onClick = { inputMode = mode },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = KundliInputMode.entries.size
                            ),
                            icon = {
                                Icon(
                                    imageVector = if (mode == KundliInputMode.BIRTH_DETAILS) {
                                        Icons.Rounded.CalendarMonth
                                    } else {
                                        Icons.Rounded.Stars
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("kundli_input_mode_${mode.name.lowercase()}")
                        ) {
                            Text(
                                text = if (mode == KundliInputMode.BIRTH_DETAILS) "Birth Chart" else "Rashi & Star",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (inputMode == KundliInputMode.BIRTH_DETAILS) {
                    Text(
                        text = "Birth Date (derives Lahiri Sidereal Moon Rashi & Janma Nakshatra)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactStepperBox(
                            label = "Year",
                            valueText = birthYear.toString(),
                            onDecrement = { birthYear = (birthYear - 1).coerceIn(1940, 2030) },
                            onIncrement = { birthYear = (birthYear + 1).coerceIn(1940, 2030) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactStepperBox(
                            label = "Month",
                            valueText = MONTH_SHORT_LABELS[(birthMonth - 1).coerceIn(0, 11)],
                            onDecrement = { birthMonth = if (birthMonth <= 1) 12 else birthMonth - 1 },
                            onIncrement = { birthMonth = if (birthMonth >= 12) 1 else birthMonth + 1 },
                            modifier = Modifier.weight(1f)
                        )
                        CompactStepperBox(
                            label = "Day",
                            valueText = "%02d".format(birthDay),
                            onDecrement = { birthDay = if (birthDay <= 1) maxDaysInMonth else birthDay - 1 },
                            onIncrement = { birthDay = if (birthDay >= maxDaysInMonth) 1 else birthDay + 1 },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Jump:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        QUICK_BIRTH_YEARS.forEach { presetYear ->
                            FilterChip(
                                selected = birthYear == presetYear,
                                onClick = { birthYear = presetYear },
                                label = { Text(presetYear.toString()) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("kundli_year_chip_$presetYear")
                            )
                        }
                    }

                    Text(
                        text = "Birth Time (IST 24-Hour)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactStepperBox(
                            label = "Hour",
                            valueText = "%02d".format(birthHour24),
                            onDecrement = { birthHour24 = (birthHour24 + 23) % 24 },
                            onIncrement = { birthHour24 = (birthHour24 + 1) % 24 },
                            modifier = Modifier.weight(1f)
                        )
                        CompactStepperBox(
                            label = "Minute",
                            valueText = "%02d".format(birthMinute),
                            onDecrement = { birthMinute = (birthMinute + 55) % 60 },
                            onIncrement = { birthMinute = (birthMinute + 5) % 60 },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = birthPlace,
                        onValueChange = { birthPlace = it },
                        label = { Text("Birth City / Town") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Birth State / Region",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        COMMON_BIRTH_STATES.forEach { stateItem ->
                            FilterChip(
                                selected = birthState == stateItem,
                                onClick = {
                                    birthState = stateItem
                                    if (birthPlace.isBlank() || birthPlace == initialProfile.birthPlace) {
                                        birthPlace = stateItem.displayName
                                    }
                                },
                                label = { Text(stateItem.displayName) }
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Moon Sign (Janma Rashi)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VedicRashi.entries.forEach { rashi ->
                            FilterChip(
                                selected = selectedRashi == rashi,
                                onClick = { selectedRashi = rashi },
                                label = { Text("${rashi.nativeSymbol} · ${rashi.sanskritName} (${rashi.englishName})") }
                            )
                        }
                    }

                    Text(
                        text = "Janma Nakshatra (Birth Star)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (0 until 27).forEach { nakIdx ->
                            val nakName = PanchangLocalization.nakshatraName(language.code, nakIdx)
                            FilterChip(
                                selected = selectedNakshatraIndex == nakIdx,
                                onClick = { selectedNakshatraIndex = nakIdx },
                                label = { Text("${nakIdx + 1}. $nakName") }
                            )
                        }
                    }

                    Text(
                        text = "Nakshatra Pada (Quarter)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..4).forEach { pada ->
                            FilterChip(
                                selected = nakshatraPada == pada,
                                onClick = { nakshatraPada = pada },
                                label = { Text("Pada $pada") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Live Vedic preview reflecting current edits
                val previewChart = remember(
                    name, inputMode, birthYear, birthMonth, birthDay,
                    birthHour24, birthMinute, birthPlace, birthState,
                    selectedRashi, selectedNakshatraIndex, nakshatraPada, language.code
                ) {
                    KundliMatchingEngine.resolveChart(
                        profile = initialProfile.copy(
                            name = name.trim().ifBlank { initialProfile.name },
                            inputMode = inputMode,
                            birthYear = birthYear,
                            birthMonth = birthMonth,
                            birthDay = birthDay,
                            birthHour24 = birthHour24,
                            birthMinute = birthMinute,
                            birthPlace = birthPlace.trim().ifBlank { birthState.displayName },
                            birthState = birthState,
                            selectedRashi = selectedRashi,
                            selectedNakshatraIndex = selectedNakshatraIndex,
                            nakshatraPada = nakshatraPada
                        ),
                        language = language
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kundli_partner_live_preview")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Live Chart Preview",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${previewChart.rashi.nativeSymbol} ${previewChart.rashi.sanskritName} · ${previewChart.nakshatraName} (Pada ${previewChart.nakshatraPada})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Gana: ${previewChart.gana} · Nadi: ${previewChart.nadi} · Lord: ${previewChart.rashiLord}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initialProfile.copy(
                            name = name.trim().ifBlank { initialProfile.name },
                            inputMode = inputMode,
                            birthYear = birthYear,
                            birthMonth = birthMonth,
                            birthDay = birthDay,
                            birthHour24 = birthHour24,
                            birthMinute = birthMinute,
                            birthPlace = birthPlace.trim().ifBlank { birthState.displayName },
                            birthState = birthState,
                            selectedRashi = selectedRashi,
                            selectedNakshatraIndex = selectedNakshatraIndex,
                            nakshatraPada = nakshatraPada
                        )
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_kundli_partner_button")
            ) {
                Text("Save Chart")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CompactStepperBox(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDecrement
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease $label",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onIncrement
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase $label",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
