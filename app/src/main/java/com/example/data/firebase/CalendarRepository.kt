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
import java.security.SecureRandom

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

    // --- Family Circle & Shared Puja Planner (Zero-Trust Scoped Cloud Sync) ---

    fun observeFamilyCircles(userId: String): Flow<List<FamilyCircle>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "familyCircles"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FamilyCircle::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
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

    fun observeFamilyCircleEvents(circleId: String, userId: String): Flow<List<FamilySharedEvent>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "familyCircles/$circleId/events"
        emitAll(
            db.collection("familyCircles").document(circleId).collection("events")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FamilySharedEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareBy({ it.dateIso }, { it.isCompleted }, { it.title }))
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

    suspend fun createFamilyCircle(
        name: String,
        traditionNote: String?,
        memberDisplayName: String?
    ): Result<FamilyCircle> {
        val code = generateJoinCode()
        val circleId = "fc_${code.lowercase()}"
        val docPath = "familyCircles/$circleId"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Family Circle name is required." }
            val cleanTradition = traditionNote?.trim()?.take(200)?.takeIf { it.isNotEmpty() }
            val displayLabel = memberDisplayName?.trim()?.take(60)?.ifBlank { "Family Host" } ?: "Family Host"

            val payload = mapOf(
                "ownerId" to uid,
                "name" to cleanName,
                "joinCode" to code,
                "inviteEnabled" to true,
                "traditionNote" to cleanTradition,
                "memberUids" to listOf(uid),
                "memberNames" to mapOf(uid to displayLabel),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            db.collection("familyCircles").document(circleId).set(payload).await()
            Result.success(
                FamilyCircle(
                    id = circleId,
                    ownerId = uid,
                    name = cleanName,
                    joinCode = code,
                    inviteEnabled = true,
                    traditionNote = cleanTradition,
                    memberUids = listOf(uid),
                    memberNames = mapOf(uid to displayLabel)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinFamilyCircleByCode(
        rawJoinCode: String,
        memberDisplayName: String?
    ): Result<String> {
        val code = rawJoinCode.trim().uppercase().filter { it.isLetterOrDigit() }.take(10)
        require(code.length in 6..10) { "Enter a valid 6–10 character Family Invite Code." }
        val circleId = "fc_${code.lowercase()}"
        val docPath = "familyCircles/$circleId"
        return try {
            val uid = requireUserId()
            val displayLabel = memberDisplayName?.trim()?.take(60)?.ifBlank { "Family Member" } ?: "Family Member"
            val updates = mapOf(
                "memberUids" to FieldValue.arrayUnion(uid),
                "memberNames.$uid" to displayLabel,
                "lastJoinCodeAttempt" to code,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("familyCircles").document(circleId).update(updates).await()
            Result.success(circleId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addFamilySharedEvent(
        circle: FamilyCircle,
        title: String,
        notes: String?,
        dateIso: String,
        timeLabel: String?,
        category: FamilyEventCategory,
        assignedToName: String?,
        creatorDisplayName: String?,
        reminderEnabled: Boolean = true,
        reminderLeadDays: Int = 2
    ): Result<Unit> {
        val circleId = circle.id
        var docPath = "familyCircles/$circleId/events"
        return try {
            val uid = requireUserId()
            require(circleId.isNotBlank()) { "Family Circle ID must not be blank." }
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Puja / Event title is required." }
            require(DATE_ISO_REGEX.matches(dateIso)) { "Date must use YYYY-MM-DD format." }
            val memberList = (circle.memberUids + uid).distinct().take(20)

            val docRef = db.collection("familyCircles").document(circleId).collection("events").document()
            docPath = docRef.path

            val payload = mapOf(
                "circleId" to circleId,
                "createdByUid" to uid,
                "createdByName" to creatorDisplayName?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
                "title" to cleanTitle,
                "notes" to notes?.trim()?.take(600)?.takeIf { it.isNotEmpty() },
                "dateIso" to dateIso,
                "timeLabel" to timeLabel?.trim()?.take(40)?.takeIf { it.isNotEmpty() },
                "category" to category.name,
                "assignedToName" to assignedToName?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
                "isCompleted" to false,
                "reminderEnabled" to reminderEnabled,
                "reminderLeadDays" to reminderLeadDays.coerceIn(0, 14),
                "memberUids" to memberList,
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

    suspend fun toggleFamilySharedEventCompleted(
        circle: FamilyCircle,
        event: FamilySharedEvent,
        completedByName: String?
    ): Result<Unit> {
        val docPath = "familyCircles/${circle.id}/events/${event.id}"
        return try {
            requireUserId()
            val nextCompleted = !event.isCompleted
            val updates = mutableMapOf<String, Any?>(
                "isCompleted" to nextCompleted,
                "completedByName" to if (nextCompleted) {
                    completedByName?.trim()?.take(80)?.ifBlank { "Family Member" } ?: "Family Member"
                } else {
                    null
                },
                "memberUids" to circle.memberUids.take(20),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(docPath).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFamilySharedEvent(circleId: String, eventId: String): Result<Unit> {
        val docPath = "familyCircles/$circleId/events/$eventId"
        return try {
            requireUserId()
            db.document(docPath).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun leaveOrDeleteFamilyCircle(circle: FamilyCircle): Result<Unit> {
        val docPath = "familyCircles/${circle.id}"
        return try {
            val uid = requireUserId()
            val docRef = db.document(docPath)
            if (circle.ownerId == uid) {
                docRef.delete().await()
            } else {
                val updates = mapOf(
                    "memberUids" to FieldValue.arrayRemove(uid),
                    "memberNames.$uid" to FieldValue.delete(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun generateJoinCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val random = SecureRandom()
        return buildString {
            repeat(7) {
                append(alphabet[random.nextInt(alphabet.length)])
            }
        }
    }

    private companion object {
        val DATE_ISO_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    }
}
