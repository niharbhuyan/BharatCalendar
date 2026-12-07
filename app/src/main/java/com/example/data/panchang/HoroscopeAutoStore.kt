package com.example.data.panchang

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    val updatedEpochMs: Long
)

data class HoroscopeAutoState(
    val autoUpdateEnabled: Boolean = true,
    val isSyncing: Boolean = false,
    val lastSyncedDateIso: String = "",
    val lastSyncedEpochMs: Long = 0L,
    val statusMessage: String = "Auto-updated daily with live Vedic Moon transit",
    val liveSnapshot: LiveAiHoroscopeSnapshot? = null
)

/**
 * Device-local persistence & reactive StateFlow for automatic daily Horoscope / Rashifal updates.
 */
class HoroscopeAutoStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _stateFlow = MutableStateFlow(loadState())
    val stateFlow: StateFlow<HoroscopeAutoState> = _stateFlow.asStateFlow()

    fun currentState(): HoroscopeAutoState = _stateFlow.value

    fun isSnapshotStale(todayIso: String, rashiIndex: Int, languageCode: String): Boolean {
        val snap = _stateFlow.value.liveSnapshot ?: return true
        return snap.dateIso != todayIso ||
            snap.rashiIndex != rashiIndex ||
            !snap.languageCode.equals(languageCode, ignoreCase = true)
    }

    fun setAutoUpdateEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_UPDATE_ENABLED, enabled).apply()
        _stateFlow.value = _stateFlow.value.copy(autoUpdateEnabled = enabled)
    }

    fun setSyncing(syncing: Boolean) {
        _stateFlow.value = _stateFlow.value.copy(isSyncing = syncing)
    }

    fun saveSnapshot(snapshot: LiveAiHoroscopeSnapshot, statusMessage: String) {
        val json = JSONObject().apply {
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
        }
        prefs.edit()
            .putString(KEY_SNAPSHOT_JSON, json.toString())
            .putString(KEY_LAST_SYNCED_DATE, snapshot.dateIso)
            .putLong(KEY_LAST_SYNCED_EPOCH, snapshot.updatedEpochMs)
            .putString(KEY_STATUS_MESSAGE, statusMessage)
            .apply()

        _stateFlow.value = _stateFlow.value.copy(
            isSyncing = false,
            lastSyncedDateIso = snapshot.dateIso,
            lastSyncedEpochMs = snapshot.updatedEpochMs,
            statusMessage = statusMessage,
            liveSnapshot = snapshot
        )
    }

    fun recordSyncStatus(message: String) {
        prefs.edit().putString(KEY_STATUS_MESSAGE, message).apply()
        _stateFlow.value = _stateFlow.value.copy(
            isSyncing = false,
            statusMessage = message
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
        val snapshot = parseSnapshot(prefs.getString(KEY_SNAPSHOT_JSON, null))
        return HoroscopeAutoState(
            autoUpdateEnabled = enabled,
            isSyncing = false,
            lastSyncedDateIso = lastDate,
            lastSyncedEpochMs = lastEpoch,
            statusMessage = status,
            liveSnapshot = snapshot
        )
    }

    private fun parseSnapshot(raw: String?): LiveAiHoroscopeSnapshot? {
        if (raw.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(raw)
            LiveAiHoroscopeSnapshot(
                dateIso = obj.optString("dateIso"),
                rashiIndex = obj.optInt("rashiIndex", 0).coerceIn(0, 11),
                languageCode = obj.optString("languageCode", "en"),
                headline = obj.optString("headline"),
                dailyPrediction = obj.optString("dailyPrediction"),
                weeklyOutlook = obj.optString("weeklyOutlook"),
                careerAdvice = obj.optString("careerAdvice"),
                loveAndFamilyAdvice = obj.optString("loveAndFamilyAdvice"),
                healthAndRemedy = obj.optString("healthAndRemedy"),
                luckyTip = obj.optString("luckyTip"),
                updatedEpochMs = obj.optLong("updatedEpochMs", 0L)
            ).takeIf { it.dateIso.isNotBlank() && it.dailyPrediction.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        const val PREFS_NAME = "bharat_horoscope_auto_store"
        const val KEY_AUTO_UPDATE_ENABLED = "horoscope_auto_update_enabled"
        const val KEY_SNAPSHOT_JSON = "horoscope_live_snapshot_json"
        const val KEY_LAST_SYNCED_DATE = "horoscope_last_synced_date"
        const val KEY_LAST_SYNCED_EPOCH = "horoscope_last_synced_epoch"
        const val KEY_STATUS_MESSAGE = "horoscope_status_message"
    }
}
