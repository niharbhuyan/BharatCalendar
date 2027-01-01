package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.holidays.HolidayRecord
import com.example.data.panchang.BudgetItemCategory
import com.example.data.panchang.FestivalBudgetRsvpEngine
import com.example.data.panchang.FestivalPlanProject
import com.example.data.panchang.GuestDietaryPref
import com.example.data.panchang.RsvpStatus
import com.example.localization.IndianLanguage
import java.util.UUID

@Composable
fun FestivalBudgetRsvpCard(
    projects: List<FestivalPlanProject>,
    upcomingHolidays: List<HolidayRecord>,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    onCreateProject: (FestivalPlanProject) -> Unit,
    onAddBudgetItem: (String, String, BudgetItemCategory, Int, String) -> Unit,
    onToggleBudgetPurchased: (String, String) -> Unit,
    onDeleteBudgetItem: (String, String) -> Unit,
    onAddGuest: (String, String, Int, GuestDietaryPref, String) -> Unit,
    onCycleGuestStatus: (String, String) -> Unit,
    onDeleteGuest: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedProjectId by rememberSaveable { mutableStateOf(projects.firstOrNull()?.id ?: "") }
    val activeProject = remember(projects, selectedProjectId) {
        projects.firstOrNull { it.id == selectedProjectId } ?: projects.firstOrNull()
    }

    var activeSection by rememberSaveable { mutableIntStateOf(0) } // 0 = Budget & Samagri, 1 = Guest RSVP
    var showNewPlanDialog by remember { mutableStateOf(false) }
    var showAddItemDialog by remember { mutableStateOf(false) }
    var showAddGuestDialog by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("festival_budget_rsvp_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = "Festival Budget and RSVP Organizer",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Festival Budget & RSVP",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Samagri shopping assignments, ₹ expense tracker & family RSVPs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = { showNewPlanDialog = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("budget_new_plan_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Plan", style = MaterialTheme.typography.labelSmall)
                }
            }

            // Project switcher chips + Auto-Sync upcoming holiday shortcut
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                projects.forEach { proj ->
                    FilterChip(
                        selected = activeProject?.id == proj.id,
                        onClick = { selectedProjectId = proj.id },
                        label = { Text(proj.title, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                val nextUnlinked = upcomingHolidays.firstOrNull { h ->
                    projects.none { it.autoLinkedHolidayId == h.id }
                }
                if (nextUnlinked != null) {
                    FilledTonalButton(
                        onClick = {
                            val plan = FestivalBudgetRsvpEngine.buildTemplateForHoliday(nextUnlinked, language)
                            onCreateProject(plan)
                            selectedProjectId = plan.id
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("budget_autolink_holiday_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sync ${nextUnlinked.localizedTitle(language.code)}", maxLines = 1)
                    }
                }
            }

            if (activeProject != null) {
                val spendRatio = if (activeProject.budgetLimitInr > 0) {
                    (activeProject.totalSpentInr.toFloat() / activeProject.budgetLimitInr.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }

                // Summary banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${activeProject.title} (${activeProject.dateIso})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Spent ₹${language.formatNumber(activeProject.totalSpentInr, useNativeNumerals)} / Budget ₹${language.formatNumber(activeProject.budgetLimitInr, useNativeNumerals)} · Planned ₹${language.formatNumber(activeProject.totalPlannedInr, useNativeNumerals)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${language.formatNumber(activeProject.confirmedHeadcount, useNativeNumerals)} Guests",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { spendRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }

                // Section Toggle: Budget/Samagri vs Guest RSVPs
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = activeSection == 0,
                        onClick = { activeSection = 0 },
                        label = { Text("Budget & Samagri (${activeProject.purchasedCount}/${activeProject.budgetItems.size})") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("budget_section_items_chip")
                    )
                    FilterChip(
                        selected = activeSection == 1,
                        onClick = { activeSection = 1 },
                        label = { Text("Guest RSVPs (${activeProject.guests.size})") },
                        leadingIcon = { Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("budget_section_rsvp_chip")
                    )
                }

                if (activeSection == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        activeProject.budgetItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = item.isPurchased,
                                        onCheckedChange = { onToggleBudgetPurchased(activeProject.id, item.id) },
                                        modifier = Modifier.testTag("budget_item_check_${item.id}")
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.category.label} · ₹${item.plannedInr} · Assigned: ${item.assignedTo}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteBudgetItem(activeProject.id, item.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete ${item.name}",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                        FilledTonalButton(
                            onClick = { showAddItemDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("budget_add_item_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Samagri / Budget Expense")
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        activeProject.guests.forEach { guest ->
                            val statusContainer = when (guest.status) {
                                RsvpStatus.CONFIRMED -> MaterialTheme.colorScheme.secondaryContainer
                                RsvpStatus.INVITED -> MaterialTheme.colorScheme.primaryContainer
                                RsvpStatus.DECLINED -> MaterialTheme.colorScheme.errorContainer
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${guest.name} (${guest.guestCount})",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${guest.dietaryPref.label}${guest.contactNote.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = { onCycleGuestStatus(activeProject.id, guest.id) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("rsvp_status_cycle_${guest.id}")
                                    ) {
                                        Text(guest.status.label, style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = { onDeleteGuest(activeProject.id, guest.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove ${guest.name}",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = { showAddGuestDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("rsvp_add_guest_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Guest")
                            }
                            OutlinedButton(
                                onClick = {
                                    val invite = FestivalBudgetRsvpEngine.buildShareableInviteSummary(activeProject)
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "${activeProject.title} Invitation")
                                        putExtra(Intent.EXTRA_TEXT, invite)
                                    }
                                    runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share Puja Invite")) }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("rsvp_share_invite_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Share Invite")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewPlanDialog) {
        var title by remember { mutableStateOf("") }
        var dateIso by remember { mutableStateOf(upcomingHolidays.firstOrNull()?.dateIso() ?: "2026-11-08") }
        var budgetText by remember { mutableStateOf("15000") }
        var venue by remember { mutableStateOf("Home Mandir") }

        AlertDialog(
            onDismissRequest = { showNewPlanDialog = false },
            title = { Text("New Festival / Puja Plan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Event Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = dateIso,
                        onValueChange = { dateIso = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Budget Limit (INR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = venue,
                        onValueChange = { venue = it },
                        label = { Text("Venue / Notes") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = "plan_${UUID.randomUUID().toString().take(8)}"
                        onCreateProject(
                            FestivalPlanProject(
                                id = id,
                                title = title.trim().ifBlank { "Family Puja Plan" },
                                dateIso = dateIso.trim(),
                                ceremonyType = "Custom Puja",
                                budgetLimitInr = budgetText.toIntOrNull() ?: 15000,
                                venueOrLink = venue.trim()
                            )
                        )
                        selectedProjectId = id
                        showNewPlanDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Create Plan") }
            },
            dismissButton = {
                TextButton(onClick = { showNewPlanDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddItemDialog && activeProject != null) {
        var name by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("500") }
        var assignedTo by remember { mutableStateOf("Family") }
        var category by remember { mutableStateOf(BudgetItemCategory.SAMAGRI) }

        AlertDialog(
            onDismissRequest = { showAddItemDialog = false },
            title = { Text("Add Budget / Samagri Item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Item Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BudgetItemCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = cat == category,
                                onClick = { category = cat },
                                label = { Text(cat.label) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Planned Amount (INR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = assignedTo,
                        onValueChange = { assignedTo = it },
                        label = { Text("Assigned Shopper") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddBudgetItem(
                            activeProject.id,
                            name,
                            category,
                            amountText.toIntOrNull() ?: 500,
                            assignedTo
                        )
                        showAddItemDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Add Item") }
            },
            dismissButton = {
                TextButton(onClick = { showAddItemDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddGuestDialog && activeProject != null) {
        var guestName by remember { mutableStateOf("") }
        var countText by remember { mutableStateOf("2") }
        var diet by remember { mutableStateOf(GuestDietaryPref.SATTVIC_VEG) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddGuestDialog = false },
            title = { Text("Invite Guest / Family") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = guestName,
                        onValueChange = { guestName = it },
                        label = { Text("Family or Guest Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = countText,
                        onValueChange = { countText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Headcount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GuestDietaryPref.entries.forEach { d ->
                            FilterChip(
                                selected = d == diet,
                                onClick = { diet = d },
                                label = { Text(d.label) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Arrival / Role Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddGuest(
                            activeProject.id,
                            guestName,
                            countText.toIntOrNull()?.coerceIn(1, 50) ?: 1,
                            diet,
                            note
                        )
                        showAddGuestDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Add Guest") }
            },
            dismissButton = {
                TextButton(onClick = { showAddGuestDialog = false }) { Text("Cancel") }
            }
        )
    }
}
