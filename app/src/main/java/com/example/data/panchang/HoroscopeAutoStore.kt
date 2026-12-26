package com.example.data.panchang

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class LiveAiHoroscopeSnapshot(
    val dateIso: String,
    val rashiIndex: Int,
    val languageCode: String,
    val headline: String,
    val dailyPrediction: String,
    val weeklyOutlook: String,
    val careerAdvice: String,
    val loveAndFamilyAdvice: String,
    val healthAndRemedy: String,
    val luckyTip: String,
    val updatedEpochMs: Long,
    val luckyColorName: String = "",
    val luckyColorHex: String = "",
    val luckyColorReason: String = "",
    val luckyNumber: Int? = null,
    val luckyDirection: String = "",
    val luckyTimeWindow: String = "",
    val moodTag: String = "",
    val modelUsed: String = ""
) {
    fun cacheKey(): String = HoroscopeAutoStore.buildCacheKey(dateIso, rashiIndex, languageCode)
}

data class HoroscopeAutoState(
    val autoUpdateEnabled: Boolean = true,
    val isSyncing: Boolean = false,
    val syncingRashiIndex: Int? = null,
    val streamingChars: Int = 0,
    val streamingPhase: String = "",
    val lastSyncedDateIso: String = "",
    val lastSyncedEpochMs: Long = 0L,
    val statusMessage: String = "Auto-updated daily with live Vedic Moon transit",
    val lastErrorMessage: String? = null,
    val liveSnapshot: LiveAiHoroscopeSnapshot? = null,
    val snapshotsByKey: Map<String, LiveAiHoroscopeSnapshot> = emptyMap()
) {
    fun snapshotFor(dateIso: String, rashiIndex: Int, languageCode: String): LiveAiHoroscopeSnapshot? {
        val key = HoroscopeAutoStore.buildCacheKey(dateIso, rashiIndex, languageCode)
        return snapshotsByKey[key] ?: liveSnapshot?.takeIf {
            it.dateIso == dateIso &&
                it.rashiIndex == rashiIndex &&
                it.languageCode.equals(languageCode, ignoreCase = true)
        }
    }
}

/**
 * Device-local persistence & reactive StateFlow for automatic daily Horoscope / Rashifal updates.
 * Caches AI predictions per (dateIso, rashiIndex, languageCode) so switching between all 12 Rashis
 * keeps each sign's generated prediction and lucky color intact offline for the day.
 */
class HoroscopeAutoStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _stateFlow = MutableStateFlow(loadState())
    val stateFlow: StateFlow<HoroscopeAutoState> = _stateFlow.asStateFlow()

    fun currentState(): HoroscopeAutoState = _stateFlow.value

    fun isSnapshotStale(todayIso: String, rashiIndex: Int, languageCode: String): Boolean =
        _stateFlow.value.snapshotFor(todayIso, rashiIndex, languageCode) == null

    fun setAutoUpdateEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_UPDATE_ENABLED, enabled).apply()
        _stateFlow.value = _stateFlow.value.copy(autoUpdateEnabled = enabled)
    }

    fun setSyncing(syncing: Boolean, rashiIndex: Int? = null) {
        _stateFlow.value = _stateFlow.value.copy(
            isSyncing = syncing,
            syncingRashiIndex = if (syncing) rashiIndex else null,
            streamingChars = if (syncing) 0 else 0,
            streamingPhase = if (syncing) "Consulting sidereal transit & planetary lords…" else "",
            lastErrorMessage = if (syncing) null else _stateFlow.value.lastErrorMessage
        )
    }

    fun setStreamingProgress(charsReceived: Int, phaseLabel: String) {
        _stateFlow.value = _stateFlow.value.copy(
            isSyncing = true,
            streamingChars = charsReceived,
            streamingPhase = phaseLabel
        )
    }

    fun saveSnapshot(snapshot: LiveAiHoroscopeSnapshot, statusMessage: String) {
        val currentMap = _stateFlow.value.snapshotsByKey.toMutableMap()
        // Keep only today's and recent entries (up to MAX_CACHED_SNAPSHOTS)
        currentMap[snapshot.cacheKey()] = snapshot
        val prunedMap = if (currentMap.size > MAX_CACHED_SNAPSHOTS) {
            currentMap.entries
                .sortedByDescending { it.value.updatedEpochMs }
                .take(MAX_CACHED_SNAPSHOTS)
                .associate { it.key to it.value }
        } else {
            currentMap
        }

        val serializedMap = serializeSnapshots(prunedMap.values.toList())
        val latestJson = encodeSnapshot(snapshot).toString()
        prefs.edit()
            .putString(KEY_SNAPSHOT_JSON, latestJson)
            .putString(KEY_SNAPSHOTS_BY_RASHI_JSON, serializedMap)
            .putString(KEY_LAST_SYNCED_DATE, snapshot.dateIso)
            .putLong(KEY_LAST_SYNCED_EPOCH, snapshot.updatedEpochMs)
            .putString(KEY_STATUS_MESSAGE, statusMessage)
            .apply()

        _stateFlow.value = _stateFlow.value.copy(
            isSyncing = false,
            syncingRashiIndex = null,
            streamingChars = 0,
            streamingPhase = "",
            lastSyncedDateIso = snapshot.dateIso,
            lastSyncedEpochMs = snapshot.updatedEpochMs,
            statusMessage = statusMessage,
            lastErrorMessage = null,
            liveSnapshot = snapshot,
            snapshotsByKey = prunedMap
        )
    }

    fun recordSyncStatus(message: String, errorMessage: String? = null) {
        prefs.edit().putString(KEY_STATUS_MESSAGE, message).apply()
        _stateFlow.value = _stateFlow.value.copy(
            isSyncing = false,
            syncingRashiIndex = null,
            streamingChars = 0,
            streamingPhase = "",
            statusMessage = message,
            lastErrorMessage = errorMessage
        )
    }

    private fun loadState(): HoroscopeAutoState {
        val enabled = prefs.getBoolean(KEY_AUTO_UPDATE_ENABLED, true)
        val lastDate = prefs.getString(KEY_LAST_SYNCED_DATE, "") ?: ""
        val lastEpoch = prefs.getLong(KEY_LAST_SYNCED_EPOCH, 0L)
        val status = prefs.getString(
            KEY_STATUS_MESSAGE,
            "Auto-updated daily with live Vedic Moon transit"
        ) ?: "Auto-updated daily with live Vedic Moon transit"
        val singleSnapshot = parseSnapshot(prefs.getString(KEY_SNAPSHOT_JSON, null))
        val cachedMap = deserializeSnapshots(prefs.getString(KEY_SNAPSHOTS_BY_RASHI_JSON, null)).toMutableMap()
        if (singleSnapshot != null && singleSnapshot.cacheKey() !in cachedMap) {
            cachedMap[singleSnapshot.cacheKey()] = singleSnapshot
        }
        return HoroscopeAutoState(
            autoUpdateEnabled = enabled,
            isSyncing = false,
            lastSyncedDateIso = lastDate,
            lastSyncedEpochMs = lastEpoch,
            statusMessage = status,
            liveSnapshot = singleSnapshot ?: cachedMap.values.maxByOrNull { it.updatedEpochMs },
            snapshotsByKey = cachedMap
        )
    }

    companion object {
        private const val PREFS_NAME = "bharat_horoscope_auto_store"
        private const val KEY_AUTO_UPDATE_ENABLED = "horoscope_auto_update_enabled"
        private const val KEY_SNAPSHOT_JSON = "horoscope_live_snapshot_json"
        private const val KEY_SNAPSHOTS_BY_RASHI_JSON = "horoscope_live_snapshots_by_rashi_json"
        private const val KEY_LAST_SYNCED_DATE = "horoscope_last_synced_date"
        private const val KEY_LAST_SYNCED_EPOCH = "horoscope_last_synced_epoch"
        private const val KEY_STATUS_MESSAGE = "horoscope_status_message"
        private const val MAX_CACHED_SNAPSHOTS = 36

        fun buildCacheKey(dateIso: String, rashiIndex: Int, languageCode: String): String =
            "${dateIso.trim()}_${rashiIndex.coerceIn(0, 11)}_${languageCode.trim().lowercase()}"

        fun encodeSnapshot(snapshot: LiveAiHoroscopeSnapshot): JSONObject = JSONObject().apply {
            put("dateIso", snapshot.dateIso)
            put("rashiIndex", snapshot.rashiIndex)
            put("languageCode", snapshot.languageCode)
            put("headline", snapshot.headline)
            put("dailyPrediction", snapshot.dailyPrediction)
            put("weeklyOutlook", snapshot.weeklyOutlook)
            put("careerAdvice", snapshot.careerAdvice)
            put("loveAndFamilyAdvice", snapshot.loveAndFamilyAdvice)
            put("healthAndRemedy", snapshot.healthAndRemedy)
            put("luckyTip", snapshot.luckyTip)
            put("updatedEpochMs", snapshot.updatedEpochMs)
            put("luckyColorName", snapshot.luckyColorName)
            put("luckyColorHex", snapshot.luckyColorHex)
            put("luckyColorReason", snapshot.luckyColorReason)
            if (snapshot.luckyNumber != null) put("luckyNumber", snapshot.luckyNumber)
            put("luckyDirection", snapshot.luckyDirection)
            put("luckyTimeWindow", snapshot.luckyTimeWindow)
            put("moodTag", snapshot.moodTag)
            put("modelUsed", snapshot.modelUsed)
        }

        fun serializeSnapshots(snapshots: List<LiveAiHoroscopeSnapshot>): String {
            val array = JSONArray()
            snapshots.forEach { array.put(encodeSnapshot(it)) }
            return array.toString()
        }

        fun deserializeSnapshots(raw: String?): Map<String, LiveAiHoroscopeSnapshot> {
            if (raw.isNullOrBlank()) return emptyMap()
            return runCatching {
                val arr = JSONArray(raw)
                buildMap {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val snap = parseSnapshotObject(obj) ?: continue
                        put(snap.cacheKey(), snap)
                    }
                }
            }.getOrDefault(emptyMap())
        }

        fun parseSnapshot(raw: String?): LiveAiHoroscopeSnapshot? {
            if (raw.isNullOrBlank()) return null
            return runCatching { parseSnapshotObject(JSONObject(raw)) }.getOrNull()
        }

        private fun parseSnapshotObject(obj: JSONObject): LiveAiHoroscopeSnapshot? {
            val dateIso = obj.optString("dateIso").trim()
            val dailyPred = obj.optString("dailyPrediction").trim()
            if (dateIso.isEmpty() || dailyPred.isEmpty()) return null
            val luckyNum = if (obj.has("luckyNumber") && !obj.isNull("luckyNumber")) {
                obj.optInt("luckyNumber").takeIf { it in 1..99 }
            } else {
                null
            }
            return LiveAiHoroscopeSnapshot(
                dateIso = dateIso,
                rashiIndex = obj.optInt("rashiIndex", 0).coerceIn(0, 11),
                languageCode = obj.optString("languageCode", "en"),
                headline = obj.optString("headline").trim(),
                dailyPrediction = dailyPred,
                weeklyOutlook = obj.optString("weeklyOutlook").trim(),
                careerAdvice = obj.optString("careerAdvice").trim(),
                loveAndFamilyAdvice = obj.optString("loveAndFamilyAdvice").trim(),
                healthAndRemedy = obj.optString("healthAndRemedy").trim(),
                luckyTip = obj.optString("luckyTip").trim(),
                updatedEpochMs = obj.optLong("updatedEpochMs", 0L),
                luckyColorName = obj.optString("luckyColorName").trim(),
                luckyColorHex = obj.optString("luckyColorHex").trim(),
                luckyColorReason = obj.optString("luckyColorReason").trim(),
                luckyNumber = luckyNum,
                luckyDirection = obj.optString("luckyDirection").trim(),
                luckyTimeWindow = obj.optString("luckyTimeWindow").trim(),
                moodTag = obj.optString("moodTag").trim(),
                modelUsed = obj.optString("modelUsed").trim()
            )
        }
    }
}
