package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.firebase.FamilyCircle
import com.example.data.firebase.FamilyEventCategory
import com.example.data.firebase.FamilySharedEvent
import com.example.viewmodel.CalendarDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyCirclePujaCard(
    circles: List<FamilyCircle>,
    selectedCircle: FamilyCircle?,
    circleEvents: List<FamilySharedEvent>,
    isSignedIn: Boolean,
    isBusy: Boolean,
    selectedDate: CalendarDate,
    onSelectCircle: (String) -> Unit,
    onCreateCircle: (name: String, tradition: String?) -> Unit,
    onJoinCircleByCode: (code: String) -> Unit,
    onAddSharedEvent: (
        title: String,
        dateIso: String,
        timeLabel: String?,
        category: FamilyEventCategory,
        assignedTo: String?,
        notes: String?
    ) -> Unit,
    onToggleEventCompleted: (FamilySharedEvent) -> Unit,
    onDeleteSharedEvent: (FamilySharedEvent) -> Unit,
    onLeaveOrDeleteCircle: (FamilyCircle) -> Unit,
    onSyncToPersonalReminders: (FamilySharedEvent) -> Unit,
    onSignInWithGoogle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCreateCircleDialog by remember { mutableStateOf(false) }
    var showJoinCircleDialog by remember { mutableStateOf(false) }
    var showAddPujaDialog by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("family_circle_puja_card")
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
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = "Family Circle and Shared Puja Planner",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Family Circle & Shared Puja Planner",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isSignedIn) {
                            "Cloud-synced family calendar with live invite codes"
                        } else {
                            "Local Guest Planner · Sign in with Google to invite & sync family"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                }
            }

            // Auth/Cloud status strip
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSignedIn) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = if (isSignedIn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isSignedIn) {
                            "Real-time Firestore Circle Sync active"
                        } else {
                            "Saved locally on device (Guest mode)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isSignedIn) {
                        TextButton(
                            onClick = onSignInWithGoogle,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("family_circle_google_signin_button")
                        ) {
                            Text("Sign In", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Create / Join Circle Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { showCreateCircleDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("family_create_circle_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New Circle", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        if (isSignedIn) {
                            showJoinCircleDialog = true
                        } else {
                            onSignInWithGoogle()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("family_join_circle_button")
                ) {
                    Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isSignedIn) "Join by Code" else "Sign In to Join", maxLines = 1)
                }
            }

            if (circles.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Create a Family Circle to organize Griha Pravesh, Ekadashi Vrat, Satyanarayan Puja, and Shraddha Tithi tasks together.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                // Circle Selector Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    circles.forEach { circle ->
                        FilterChip(
                            selected = circle.id == selectedCircle?.id,
                            onClick = { onSelectCircle(circle.id) },
                            label = { Text(circle.name, maxLines = 1) },
                            modifier = Modifier.testTag("family_circle_chip_${circle.id}")
                        )
                    }
                }

                if (selectedCircle != null) {
                    // Active Circle Summary + Invite Code Share
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedCircle.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val membersStr = selectedCircle.memberNames.values.take(4).joinToString(", ")
                                    Text(
                                        text = "${selectedCircle.memberUids.size} member(s): $membersStr",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSignedIn) {
                                    FilledTonalButton(
                                        onClick = {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "Join our Bharat Calendar Family Circle \"${selectedCircle.name}\" using Invite Code: ${selectedCircle.joinCode}"
                                                )
                                            }
                                            context.startActivity(
                                                Intent.createChooser(shareIntent, "Share Family Circle Code")
                                            )
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("family_share_invite_code_button")
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(selectedCircle.joinCode, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (!selectedCircle.traditionNote.isNullOrBlank()) {
                                Text(
                                    text = "Tradition: ${selectedCircle.traditionNote}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FilledTonalButton(
                                    onClick = { showAddPujaDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("family_add_shared_puja_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Plan Shared Puja / Event")
                                }
                                Spacer(Modifier.width(8.dp))
                                TextButton(
                                    onClick = { onLeaveOrDeleteCircle(selectedCircle) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("family_leave_delete_circle_button")
                                ) {
                                    Text("Leave / Remove", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    if (circleEvents.isEmpty()) {
                        Text(
                            text = "No shared Pujas scheduled yet in ${selectedCircle.name}. Tap \"Plan Shared Puja / Event\" above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            circleEvents.forEach { evt ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("family_shared_event_${evt.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = evt.isCompleted,
                                            onCheckedChange = { onToggleEventCompleted(evt) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        )
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onToggleEventCompleted(evt) }
                                        ) {
                                            Text(
                                                text = evt.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                textDecoration = if (evt.isCompleted) TextDecoration.LineThrough else null
                                            )
                                            Text(
                                                text = listOfNotNull(
                                                    evt.parsedCategory().label,
                                                    evt.dateIso,
                                                    evt.timeLabel
                                                ).joinToString(" · "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            val metaParts = listOfNotNull(
                                                evt.assignedToName?.let { "Assigned: $it" },
                                                evt.completedByName?.let { "Done by $it" }
                                            )
                                            if (metaParts.isNotEmpty()) {
                                                Text(
                                                    text = metaParts.joinToString(" · "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { onSyncToPersonalReminders(evt) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsActive,
                                                contentDescription = "Add reminder for ${evt.title}",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteSharedEvent(evt) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete ${evt.title}",
                                                tint = MaterialTheme.colorScheme.error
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

    if (showCreateCircleDialog) {
        var nameInput by remember { mutableStateOf("") }
        var traditionInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateCircleDialog = false },
            title = { Text("Create Family Circle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Family Circle Name") },
                        placeholder = { Text("e.g., Sharma Family Parivar") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = traditionInput,
                        onValueChange = { traditionInput = it },
                        label = { Text("Regional Tradition / Gotra (Optional)") },
                        placeholder = { Text("e.g., Purnimanta · Maithil / Odia") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateCircle(nameInput, traditionInput.takeIf { it.isNotBlank() })
                        showCreateCircleDialog = false
                    },
                    enabled = nameInput.trim().isNotEmpty()
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateCircleDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showJoinCircleDialog) {
        var codeInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJoinCircleDialog = false },
            title = { Text("Join Family Circle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter the 6–10 character invite code shared by a family host.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it.uppercase().take(10) },
                        label = { Text("Invite Code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onJoinCircleByCode(codeInput)
                        showJoinCircleDialog = false
                    },
                    enabled = codeInput.trim().length in 6..10
                ) {
                    Text("Join Circle")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJoinCircleDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddPujaDialog) {
        var titleInput by remember { mutableStateOf("") }
        var dateIsoInput by remember { mutableStateOf(selectedDate.toIso()) }
        var timeInput by remember { mutableStateOf("07:30 AM") }
        var assignedInput by remember { mutableStateOf("") }
        var notesInput by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(FamilyEventCategory.PUJA) }

        AlertDialog(
            onDismissRequest = { showAddPujaDialog = false },
            title = { Text("Plan Shared Family Puja") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Puja / Ceremony Title") },
                        placeholder = { Text("e.g., Satyanarayan Katha & Prasad") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FamilyEventCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = cat == category,
                                onClick = { category = cat },
                                label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = dateIsoInput,
                        onValueChange = { dateIsoInput = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = timeInput,
                        onValueChange = { timeInput = it },
                        label = { Text("Muhurat / Time") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = assignedInput,
                        onValueChange = { assignedInput = it },
                        label = { Text("Assigned Member (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Samagri / Notes (Optional)") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddSharedEvent(
                            titleInput,
                            dateIsoInput,
                            timeInput.takeIf { it.isNotBlank() },
                            category,
                            assignedInput.takeIf { it.isNotBlank() },
                            notesInput.takeIf { it.isNotBlank() }
                        )
                        showAddPujaDialog = false
                    },
                    enabled = titleInput.trim().isNotEmpty() && Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateIsoInput.trim())
                ) {
                    Text("Save Shared Puja")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPujaDialog = false }) { Text("Cancel") }
            }
        )
    }
}
