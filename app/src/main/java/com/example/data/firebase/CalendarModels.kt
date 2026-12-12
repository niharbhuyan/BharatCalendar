package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class EventCategory(val label: String) {
    PERSONAL("Personal"),
    FESTIVAL("Festival"),
    FAMILY("Family"),
    WORK("Work"),
    VRAT("Vrat / Puja");

    companion object {
        fun fromRaw(raw: String?): EventCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PERSONAL
    }
}

enum class FamilyEventCategory(val label: String) {
    PUJA("Family Puja"),
    VIVAH_MUHURAT("Vivah Muhurat"),
    GRIHA_PRAVESH("Griha Pravesh"),
    EKADASHI_VRAT("Ekadashi / Vrat"),
    SHRADDHA_TITHI("Shraddha Tithi"),
    FESTIVAL("Festival Gathering");

    companion object {
        fun fromRaw(raw: String?): FamilyEventCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PUJA
    }
}

@Keep
@IgnoreExtraProperties
data class UserSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String? = null,
    val preferredLanguageCode: String = "hi",
    val selectedStateCode: String = "ALL_INDIA",
    val useNativeNumerals: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CalendarEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val notes: String? = null,
    val dateIso: String = "",
    val timeLabel: String? = null,
    val category: String = EventCategory.PERSONAL.name,
    val stateCode: String? = null,
    val languageCode: String = "en",
    val reminderEnabled: Boolean = false,
    val reminderLeadDays: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedCategory(): EventCategory = EventCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class FamilyCircle(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val joinCode: String = "",
    val inviteEnabled: Boolean = true,
    val traditionNote: String? = null,
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val lastJoinCodeAttempt: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilySharedEvent(
    @DocumentId val id: String = "",
    val circleId: String = "",
    val createdByUid: String = "",
    val createdByName: String? = null,
    val title: String = "",
    val notes: String? = null,
    val dateIso: String = "",
    val timeLabel: String? = null,
    val category: String = FamilyEventCategory.PUJA.name,
    val assignedToName: String? = null,
    val isCompleted: Boolean = false,
    val completedByName: String? = null,
    val reminderEnabled: Boolean = true,
    val reminderLeadDays: Int = 2,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedCategory(): FamilyEventCategory = FamilyEventCategory.fromRaw(category)
}
