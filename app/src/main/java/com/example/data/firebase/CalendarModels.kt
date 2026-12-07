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
