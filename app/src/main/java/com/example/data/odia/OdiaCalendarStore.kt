package com.example.data.odia

import android.content.Context
import com.example.data.ai.GroundingSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists user-selected Odia Panjika edition, auto-update toggle, last sync metadata,
 * and locally cached live Odia calendar notes across sessions.
 */
class OdiaCalendarStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _stateFlow = MutableStateFlow(loadState())
    val stateFlow: StateFlow<OdiaAutoUpdateState> = _stateFlow.asStateFlow()

    fun currentState(): OdiaAutoUpdateState = _stateFlow.value

    fun setSelectedEdition(edition: OdiaPanjikaEdition) {
        prefs.edit().putString(KEY_EDITION_ID, edition.id).apply()
        _stateFlow.value = _stateFlow.value.copy(selectedEdition = edition)
    }

    fun setAutoUpdateEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_UPDATE_ENABLED, enabled).apply()
        _stateFlow.value = _stateFlow.value.copy(autoUpdateEnabled = enabled)
    }

    fun setSyncing(syncing: Boolean) {
        _stateFlow.value = _stateFlow.value.copy(isSyncing = syncing)
    }

    fun saveLiveSyncResult(
        notes: List<OdiaLiveUpdateNote>,
        syncedEpochMs: Long,
        statusMessage: String
    ) {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("dateIso", n.dateIso)
                    put("titleEnglish", n.titleEnglish)
                    put("titleOdia", n.titleOdia)
                    put("editionName", n.editionName)
                    put("detail", n.detail)
                    put("tithiSummary", n.tithiSummary)
                }
            )
        }
        prefs.edit()
            .putString(KEY_LIVE_NOTES_JSON, arr.toString())
            .putLong(KEY_LAST_SYNC_MS, syncedEpochMs)
            .putString(KEY_LAST_SYNC_STATUS, statusMessage)
            .apply()

        _stateFlow.value = _stateFlow.value.copy(
            isSyncing = false,
            lastSyncedEpochMs = syncedEpochMs,
            lastSyncStatus = statusMessage,
            liveNotes = notes
        )
    }

    fun recordSyncFailure(errorMessage: String) {
        prefs.edit().putString(KEY_LAST_SYNC_STATUS, errorMessage).apply()
        _stateFlow.value = _stateFlow.value.copy(
            isSyncing = false,
            lastSyncStatus = errorMessage
        )
    }

    fun setWebSearching(searching: Boolean) {
        _stateFlow.value = _stateFlow.value.copy(
            isWebSearching = searching,
            webSearchError = if (searching) null else _stateFlow.value.webSearchError
        )
    }

    fun saveWebSearchResult(report: String, sources: List<GroundingSource>) {
        _stateFlow.value = _stateFlow.value.copy(
            isWebSearching = false,
            webSearchReport = report,
            webSearchSources = sources,
            webSearchError = null
        )
    }

    fun recordWebSearchError(message: String) {
        _stateFlow.value = _stateFlow.value.copy(
            isWebSearching = false,
            webSearchError = message
        )
    }

    fun isSyncStale(maxAgeMs: Long = DEFAULT_STALE_MS): Boolean {
        val last = _stateFlow.value.lastSyncedEpochMs
        return last <= 0L || (System.currentTimeMillis() - last) >= maxAgeMs
    }

    private fun loadState(): OdiaAutoUpdateState {
        val edition = OdiaPanjikaEdition.fromId(prefs.getString(KEY_EDITION_ID, OdiaPanjikaEdition.KOHINOOR.id))
        val autoUpdate = prefs.getBoolean(KEY_AUTO_UPDATE_ENABLED, true)
        val lastSyncMs = prefs.getLong(KEY_LAST_SYNC_MS, 0L)
        val status = prefs.getString(KEY_LAST_SYNC_STATUS, "Built-in 2025–2027 Panjika ready")
            ?: "Built-in 2025–2027 Panjika ready"
        val notes = loadLiveNotes()
        return OdiaAutoUpdateState(
            selectedEdition = edition,
            autoUpdateEnabled = autoUpdate,
            lastSyncedEpochMs = lastSyncMs,
            lastSyncStatus = status,
            isSyncing = false,
            liveNotes = notes
        )
    }

    private fun loadLiveNotes(): List<OdiaLiveUpdateNote> {
        val raw = prefs.getString(KEY_LIVE_NOTES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        OdiaLiveUpdateNote(
                            dateIso = obj.optString("dateIso"),
                            titleEnglish = obj.optString("titleEnglish"),
                            titleOdia = obj.optString("titleOdia"),
                            editionName = obj.optString("editionName"),
                            detail = obj.optString("detail"),
                            tithiSummary = obj.optString("tithiSummary", "")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private companion object {
        const val PREFS_NAME = "bharat_odia_calendar_prefs"
        const val KEY_EDITION_ID = "selected_odia_edition_id"
        const val KEY_AUTO_UPDATE_ENABLED = "odia_auto_update_enabled"
        const val KEY_LAST_SYNC_MS = "odia_last_sync_epoch_ms"
        const val KEY_LAST_SYNC_STATUS = "odia_last_sync_status"
        const val KEY_LIVE_NOTES_JSON = "odia_live_notes_json"
        const val DEFAULT_STALE_MS = 12L * 60L * 60L * 1000L
    }
}
