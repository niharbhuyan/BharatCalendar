package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CalendarRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeUserSettings(userId: String): Flow<UserSettings?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserSettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveUserSettings(
        preferredLanguageCode: String,
        selectedStateCode: String,
        useNativeNumerals: Boolean,
        displayName: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanLang = preferredLanguageCode.trim().take(8).ifBlank { "en" }
            val cleanState = selectedStateCode.trim().take(32).ifBlank { "ALL_INDIA" }
            val cleanDisplayName = displayName?.trim()?.take(100)?.takeIf { it.isNotEmpty() }

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existingSnap = docRef.get().await()

            if (existingSnap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "preferredLanguageCode" to cleanLang,
                    "selectedStateCode" to cleanState,
                    "useNativeNumerals" to useNativeNumerals,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanDisplayName != null) {
                    updates["displayName"] = cleanDisplayName
                }
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanDisplayName,
                    "preferredLanguageCode" to cleanLang,
                    "selectedStateCode" to cleanState,
                    "useNativeNumerals" to useNativeNumerals,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeEvents(userId: String): Flow<List<CalendarEvent>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/events"
        emitAll(
            db.collection("users").document(uid).collection("events")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CalendarEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareBy({ it.dateIso }, { it.timeLabel.orEmpty() }, { it.title }))
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun fetchEventsOnce(userId: String): Result<List<CalendarEvent>> {
        val path = "users/$userId/events"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val snapshot = db.collection("users").document(uid).collection("events")
                .get()
                .await()
            val list = snapshot.toObjects(
                CalendarEvent::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedWith(compareBy({ it.dateIso }, { it.timeLabel.orEmpty() }, { it.title }))
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun addEvent(
        title: String,
        notes: String?,
        dateIso: String,
        timeLabel: String?,
        category: EventCategory,
        stateCode: String?,
        languageCode: String,
        reminderEnabled: Boolean = false,
        reminderLeadDays: Int = 0
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/events"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty() && cleanTitle.length <= 120) {
                "Event title must be between 1 and 120 characters."
            }
            require(DATE_ISO_REGEX.matches(dateIso)) {
                "Date must use YYYY-MM-DD format."
            }
            val cleanNotes = notes?.trim()?.take(1000)?.takeIf { it.isNotEmpty() }
            val cleanTime = timeLabel?.trim()?.take(32)?.takeIf { it.isNotEmpty() }
            val cleanState = stateCode?.trim()?.take(32)?.takeIf { it.isNotEmpty() }
            val cleanLang = languageCode.trim().take(8).ifBlank { "en" }
            val cleanLeadDays = reminderLeadDays.coerceIn(0, 14)

            val docRef = db.collection("users").document(uid).collection("events").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "notes" to cleanNotes,
                "dateIso" to dateIso,
                "timeLabel" to cleanTime,
                "category" to category.name,
                "stateCode" to cleanState,
                "languageCode" to cleanLang,
                "reminderEnabled" to reminderEnabled,
                "reminderLeadDays" to cleanLeadDays,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateEvent(
        eventId: String,
        title: String,
        notes: String?,
        dateIso: String,
        timeLabel: String?,
        category: EventCategory,
        stateCode: String?,
        languageCode: String,
        reminderEnabled: Boolean = false,
        reminderLeadDays: Int = 0
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/events/$eventId"
        return try {
            val uid = requireUserId()
            require(eventId.isNotBlank()) { "Event ID must not be blank." }
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty() && cleanTitle.length <= 120) {
                "Event title must be between 1 and 120 characters."
            }
            require(DATE_ISO_REGEX.matches(dateIso)) {
                "Date must use YYYY-MM-DD format."
            }
            val cleanLeadDays = reminderLeadDays.coerceIn(0, 14)

            val docRef = db.collection("users").document(uid).collection("events").document(eventId)
            docPath = docRef.path

            val updates = mutableMapOf<String, Any?>(
                "title" to cleanTitle,
                "notes" to notes?.trim()?.take(1000)?.takeIf { it.isNotEmpty() },
                "dateIso" to dateIso,
                "timeLabel" to timeLabel?.trim()?.take(32)?.takeIf { it.isNotEmpty() },
                "category" to category.name,
                "stateCode" to stateCode?.trim()?.take(32)?.takeIf { it.isNotEmpty() },
                "languageCode" to languageCode.trim().take(8).ifBlank { "en" },
                "reminderEnabled" to reminderEnabled,
                "reminderLeadDays" to cleanLeadDays,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEvent(eventId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/events/$eventId"
        return try {
            val uid = requireUserId()
            require(eventId.isNotBlank()) { "Event ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("events").document(eventId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private companion object {
        val DATE_ISO_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    }
}
