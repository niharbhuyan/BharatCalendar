package com.example.data.local

import android.content.Context
import com.example.data.firebase.FamilyCircle
import com.example.data.firebase.FamilyEventCategory
import com.example.data.firebase.FamilySharedEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Local Guest-mode persistence store for Family Circle & Shared Puja Planner so all planning
 * features work cleanly offline without requiring sign-in, and upgrade cleanly to Firestore.
 */
class FamilyCircleLocalStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _circlesFlow = MutableStateFlow(loadCircles())
    val circlesFlow: StateFlow<List<FamilyCircle>> = _circlesFlow.asStateFlow()

    private val _eventsFlow = MutableStateFlow(loadEvents())
    val eventsFlow: StateFlow<List<FamilySharedEvent>> = _eventsFlow.asStateFlow()

    fun createCircle(name: String, traditionNote: String?, hostName: String): FamilyCircle {
        val cleanName = name.trim().take(80).ifBlank { "My Family Circle" }
        val joinCode = "FAM" + (1000..9999).random().toString()
        val circle = FamilyCircle(
            id = "local_fc_${UUID.randomUUID()}",
            ownerId = "guest",
            name = cleanName,
            joinCode = joinCode,
            inviteEnabled = true,
            traditionNote = traditionNote?.trim()?.take(200)?.takeIf { it.isNotEmpty() },
            memberUids = listOf("guest"),
            memberNames = mapOf("guest" to hostName.trim().ifBlank { "Host (Local)" })
        )
        persistCircles(_circlesFlow.value + circle)
        return circle
    }

    fun addSharedEvent(
        circleId: String,
        title: String,
        notes: String?,
        dateIso: String,
        timeLabel: String?,
        category: FamilyEventCategory,
        assignedToName: String?,
        reminderEnabled: Boolean = true,
        reminderLeadDays: Int = 2
    ): FamilySharedEvent {
        val event = FamilySharedEvent(
            id = "local_fe_${UUID.randomUUID()}",
            circleId = circleId,
            createdByUid = "guest",
            createdByName = "Host (Local)",
            title = title.trim().take(120),
            notes = notes?.trim()?.take(600)?.takeIf { it.isNotEmpty() },
            dateIso = dateIso,
            timeLabel = timeLabel?.trim()?.take(40)?.takeIf { it.isNotEmpty() },
            category = category.name,
            assignedToName = assignedToName?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
            isCompleted = false,
            reminderEnabled = reminderEnabled,
            reminderLeadDays = reminderLeadDays.coerceIn(0, 14),
            memberUids = listOf("guest")
        )
        persistEvents((_eventsFlow.value + event).sortedBy { it.dateIso })
        return event
    }

    fun toggleEventCompleted(eventId: String) {
        val updated = _eventsFlow.value.map { evt ->
            if (evt.id == eventId) {
                val nextDone = !evt.isCompleted
                evt.copy(isCompleted = nextDone, completedByName = if (nextDone) "Family Member" else null)
            } else {
                evt
            }
        }
        persistEvents(updated)
    }

    fun deleteSharedEvent(eventId: String) {
        persistEvents(_eventsFlow.value.filterNot { it.id == eventId })
    }

    fun deleteCircle(circleId: String) {
        persistCircles(_circlesFlow.value.filterNot { it.id == circleId })
        persistEvents(_eventsFlow.value.filterNot { it.circleId == circleId })
    }

    private fun persistCircles(list: List<FamilyCircle>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("joinCode", c.joinCode)
                    put("traditionNote", c.traditionNote ?: "")
                }
            )
        }
        prefs.edit().putString(KEY_CIRCLES_JSON, arr.toString()).apply()
        _circlesFlow.value = list
    }

    private fun persistEvents(list: List<FamilySharedEvent>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("circleId", e.circleId)
                    put("title", e.title)
                    put("notes", e.notes ?: "")
                    put("dateIso", e.dateIso)
                    put("timeLabel", e.timeLabel ?: "")
                    put("category", e.category)
                    put("assignedToName", e.assignedToName ?: "")
                    put("isCompleted", e.isCompleted)
                    put("completedByName", e.completedByName ?: "")
                    put("reminderEnabled", e.reminderEnabled)
                    put("reminderLeadDays", e.reminderLeadDays)
                }
            )
        }
        prefs.edit().putString(KEY_EVENTS_JSON, arr.toString()).apply()
        _eventsFlow.value = list
    }

    private fun loadCircles(): List<FamilyCircle> {
        val raw = prefs.getString(KEY_CIRCLES_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        FamilyCircle(
                            id = obj.optString("id"),
                            ownerId = "guest",
                            name = obj.optString("name", "Family Circle"),
                            joinCode = obj.optString("joinCode", "FAM2026"),
                            inviteEnabled = true,
                            traditionNote = obj.optString("traditionNote").takeIf { it.isNotBlank() },
                            memberUids = listOf("guest"),
                            memberNames = mapOf("guest" to "Host (Local)")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun loadEvents(): List<FamilySharedEvent> {
        val raw = prefs.getString(KEY_EVENTS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        FamilySharedEvent(
                            id = obj.optString("id"),
                            circleId = obj.optString("circleId"),
                            createdByUid = "guest",
                            createdByName = "Host (Local)",
                            title = obj.optString("title"),
                            notes = obj.optString("notes").takeIf { it.isNotBlank() },
                            dateIso = obj.optString("dateIso"),
                            timeLabel = obj.optString("timeLabel").takeIf { it.isNotBlank() },
                            category = obj.optString("category", FamilyEventCategory.PUJA.name),
                            assignedToName = obj.optString("assignedToName").takeIf { it.isNotBlank() },
                            isCompleted = obj.optBoolean("isCompleted", false),
                            completedByName = obj.optString("completedByName").takeIf { it.isNotBlank() },
                            reminderEnabled = obj.optBoolean("reminderEnabled", true),
                            reminderLeadDays = obj.optInt("reminderLeadDays", 2).coerceIn(0, 14),
                            memberUids = listOf("guest")
                        )
                    )
                }
            }.sortedBy { it.dateIso }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val PREFS_NAME = "bharat_family_circle_local"
        private const val KEY_CIRCLES_JSON = "local_family_circles"
        private const val KEY_EVENTS_JSON = "local_family_events"
    }
}
