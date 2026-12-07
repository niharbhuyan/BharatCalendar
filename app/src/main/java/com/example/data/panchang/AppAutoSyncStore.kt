package com.example.data.panchang

import android.content.Context
import com.example.data.ai.GroundingSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class DailyAlmanacNote(
    val dateIso: String,
    val title: String,
    val almanacEdition: String,
    val tithiWindow: String,
    val significance: String
)

data class LiveLanguagePanjikaSnapshot(
    val languageCode: String,
    val dateIso: String,
    val calendarTradition: String,
    val eraSummary: String,
    val todayPanjikaSummary: String,
    val auspiciousWindow: String,
    val observances: List<DailyAlmanacNote>,
    val updatedEpochMs: Long
)

data class AppAutoSyncState(
    val autoUpdateEnabled: Boolean = true,
    val autoRefreshEnabled: Boolean = true,
    val autoSyncEnabled: Boolean = true,
    val isDailySyncing: Boolean = false,
    val lastDailySyncEpochMs: Long = 0L,
    val lastSyncedDateIso: String = "",
    val lastSyncedLanguageCode: String = "",
    val lastSyncStatus: String = "Daily automatic calendar & Panjika sync active",
    val cachedSnapshot: LiveLanguagePanjikaSnapshot? = null,
    val isLiveSearching: Boolean = false,
    val liveSearchReport: String? = null,
    val liveSearchSources: List<GroundingSource> = emptyList(),
    val liveSearchError: String? = null
)

/**
 * Persists full-app daily automatic update, auto-refresh, and auto-sync preferences,
 * timestamps, daily regional Panjika live snapshots, and Google Search grounded reports.
 * All three automation switches default to ON for zero-friction daily updates across all languages.
 */
class AppAutoSyncStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _stateFlow = MutableStateFlow(loadState())
    val stateFlow: StateFlow<AppAutoSyncState> = _stateFlow.asStateFlow()

    fun currentState(): AppAutoSyncState = _stateFlow.value

    fun setAutoUpdateEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_UPDATE, enabled).apply()
        _stateFlow.value = _stateFlow.value.copy(autoUpdateEnabled = enabled)
    }

    fun setAutoRefreshEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_REFRESH, enabled).apply()
        _stateFlow.value = _stateFlow.value.copy(autoRefreshEnabled = enabled)
    }

    fun setAutoSyncEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SYNC, enabled).apply()
        _stateFlow.value = _stateFlow.value.copy(autoSyncEnabled = enabled)
    }

    fun setDailySyncing(syncing: Boolean) {
        _stateFlow.value = _stateFlow.value.copy(isDailySyncing = syncing)
    }

    fun saveDailySnapshot(
        snapshot: LiveLanguagePanjikaSnapshot,
        statusMessage: String
    ) {
        val notesJson = JSONArray()
        snapshot.observances.forEach { obs ->
            notesJson.put(
                JSONObject().apply {
                    put("dateIso", obs.dateIso)
                    put("title", obs.title)
                    put("almanacEdition", obs.almanacEdition)
                    put("tithiWindow", obs.tithiWindow)
                    put("significance", obs.significance)
                }
            )
        }
        val snapshotJson = JSONObject().apply {
            put("languageCode", snapshot.languageCode)
            put("dateIso", snapshot.dateIso)
            put("calendarTradition", snapshot.calendarTradition)
            put("eraSummary", snapshot.eraSummary)
            put("todayPanjikaSummary", snapshot.todayPanjikaSummary)
            put("auspiciousWindow", snapshot.auspiciousWindow)
            put("observances", notesJson)
            put("updatedEpochMs", snapshot.updatedEpochMs)
        }

        prefs.edit()
            .putString(KEY_SNAPSHOT_JSON, snapshotJson.toString())
            .putLong(KEY_LAST_SYNC_MS, snapshot.updatedEpochMs)
            .putString(KEY_LAST_SYNC_DATE, snapshot.dateIso)
            .putString(KEY_LAST_SYNC_LANG, snapshot.languageCode)
            .putString(KEY_LAST_SYNC_STATUS, statusMessage)
            .apply()

        _stateFlow.value = _stateFlow.value.copy(
            isDailySyncing = false,
            lastDailySyncEpochMs = snapshot.updatedEpochMs,
            lastSyncedDateIso = snapshot.dateIso,
            lastSyncedLanguageCode = snapshot.languageCode,
            lastSyncStatus = statusMessage,
            cachedSnapshot = snapshot
        )
    }

    fun recordDailySyncStatus(statusMessage: String) {
        prefs.edit().putString(KEY_LAST_SYNC_STATUS, statusMessage).apply()
        _stateFlow.value = _stateFlow.value.copy(
            isDailySyncing = false,
            lastSyncStatus = statusMessage
        )
    }

    fun isDailySyncStale(todayIso: String, languageCode: String): Boolean {
        val current = _stateFlow.value
        if (current.lastDailySyncEpochMs <= 0L) return true
        if (current.lastSyncedDateIso != todayIso) return true
        if (!current.lastSyncedLanguageCode.equals(languageCode, ignoreCase = true)) return true
        return (System.currentTimeMillis() - current.lastDailySyncEpochMs) >= STALE_WINDOW_MS
    }

    fun setLiveSearching(searching: Boolean) {
        _stateFlow.value = _stateFlow.value.copy(
            isLiveSearching = searching,
            liveSearchError = if (searching) null else _stateFlow.value.liveSearchError
        )
    }

    fun saveLiveSearchResult(report: String, sources: List<GroundingSource>) {
        _stateFlow.value = _stateFlow.value.copy(
            isLiveSearching = false,
            liveSearchReport = report,
            liveSearchSources = sources,
            liveSearchError = null
        )
    }

    fun recordLiveSearchError(message: String) {
        _stateFlow.value = _stateFlow.value.copy(
            isLiveSearching = false,
            liveSearchError = message
        )
    }

    private fun loadState(): AppAutoSyncState {
        val autoUpdate = prefs.getBoolean(KEY_AUTO_UPDATE, true)
        val autoRefresh = prefs.getBoolean(KEY_AUTO_REFRESH, true)
        val autoSync = prefs.getBoolean(KEY_AUTO_SYNC, true)
        val lastMs = prefs.getLong(KEY_LAST_SYNC_MS, 0L)
        val lastDate = prefs.getString(KEY_LAST_SYNC_DATE, "").orEmpty()
        val lastLang = prefs.getString(KEY_LAST_SYNC_LANG, "").orEmpty()
        val lastStatus = prefs.getString(
            KEY_LAST_SYNC_STATUS,
            "Daily automatic calendar & Panjika sync active"
        ).orEmpty()
        val snapshot = parseSnapshot(prefs.getString(KEY_SNAPSHOT_JSON, null))
        return AppAutoSyncState(
            autoUpdateEnabled = autoUpdate,
            autoRefreshEnabled = autoRefresh,
            autoSyncEnabled = autoSync,
            isDailySyncing = false,
            lastDailySyncEpochMs = lastMs,
            lastSyncedDateIso = lastDate,
            lastSyncedLanguageCode = lastLang,
            lastSyncStatus = lastStatus,
            cachedSnapshot = snapshot
        )
    }

    private fun parseSnapshot(raw: String?): LiveLanguagePanjikaSnapshot? {
        if (raw.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray("observances")
            val obs = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        add(
                            DailyAlmanacNote(
                                dateIso = item.optString("dateIso"),
                                title = item.optString("title"),
                                almanacEdition = item.optString("almanacEdition"),
                                tithiWindow = item.optString("tithiWindow"),
                                significance = item.optString("significance")
                            )
                        )
                    }
                }
            }
            LiveLanguagePanjikaSnapshot(
                languageCode = obj.optString("languageCode"),
                dateIso = obj.optString("dateIso"),
                calendarTradition = obj.optString("calendarTradition"),
                eraSummary = obj.optString("eraSummary"),
                todayPanjikaSummary = obj.optString("todayPanjikaSummary"),
                auspiciousWindow = obj.optString("auspiciousWindow"),
                observances = obs,
                updatedEpochMs = obj.optLong("updatedEpochMs")
            )
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        const val PREFS_NAME = "bharat_app_auto_sync_prefs"
        const val KEY_AUTO_UPDATE = "auto_update_enabled"
        const val KEY_AUTO_REFRESH = "auto_refresh_enabled"
        const val KEY_AUTO_SYNC = "auto_sync_enabled"
        const val KEY_LAST_SYNC_MS = "last_daily_sync_epoch_ms"
        const val KEY_LAST_SYNC_DATE = "last_synced_date_iso"
        const val KEY_LAST_SYNC_LANG = "last_synced_language_code"
        const val KEY_LAST_SYNC_STATUS = "last_sync_status"
        const val KEY_SNAPSHOT_JSON = "cached_live_snapshot_json"
        const val STALE_WINDOW_MS = 12L * 60L * 60L * 1000L
    }
}
